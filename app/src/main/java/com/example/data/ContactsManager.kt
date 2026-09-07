package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import android.util.Log
import com.example.model.ContactRelationshipStatus
import com.example.model.DeviceContact
import com.example.model.OliveContactDiscoveryResult
import com.example.model.OliveMatchedContact
import com.example.model.User
import com.example.model.UserRelationships
import com.google.i18n.phonenumbers.PhoneNumberUtil
import com.google.i18n.phonenumbers.PhoneNumberUtil.PhoneNumberFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.UUID

/**
 * Production Contacts Management & Discovery Service for Olive Messenger.
 * Responsibilities:
 * 1. Reads real device contacts using Android ContactsContract provider.
 * 2. Normalizes phone numbers to standard E.164 international format via Google libphonenumber.
 * 3. Securely matches contacts against registered Olive users in Firestore using chunked batch queries.
 * 4. NEVER downloads the complete Olive user database to the device.
 * 5. Handles native OS invite sharing via SMS / system share sheet.
 */
object ContactsManager {
  private const val TAG = "ContactsManager"
  private val phoneUtil by lazy { PhoneNumberUtil.getInstance() }

  /**
   * Normalizes a raw phone number into standard E.164 format (e.g. "+923001234567" or "+15551234567").
   * Returns null if the number is unparseable or invalid.
   */
  fun normalizePhoneNumber(rawNumber: String, defaultRegion: String = "US"): String? {
    val clean = rawNumber.trim()
    if (clean.isBlank()) return null

    return try {
      val region = defaultRegion.ifBlank { "US" }.uppercase(Locale.ROOT)
      val parsedNumber = phoneUtil.parse(clean, region)
      if (phoneUtil.isValidNumber(parsedNumber)) {
        phoneUtil.format(parsedNumber, PhoneNumberFormat.E164)
      } else {
        // Attempt formatting even if marked possible/fallback
        val formatted = phoneUtil.format(parsedNumber, PhoneNumberFormat.E164)
        if (formatted.startsWith("+") && formatted.length >= 8) formatted else null
      }
    } catch (e: Exception) {
      // Fallback for manually dialed international numbers with '+'
      val digitsAndPlus = clean.filter { it.isDigit() || it == '+' }
      if (digitsAndPlus.startsWith("+") && digitsAndPlus.length in 8..18) {
        digitsAndPlus
      } else {
        null
      }
    }
  }

  /**
   * Extracts region/country ISO from an existing E.164 phone number.
   * e.g., "+92300..." -> "PK", "+1555..." -> "US".
   */
  fun getRegionFromE164(e164Phone: String, fallback: String = "US"): String {
    return try {
      val parsed = phoneUtil.parse(e164Phone, "")
      val region = phoneUtil.getRegionCodeForCountryCode(parsed.countryCode)
      if (!region.isNullOrBlank()) region else fallback
    } catch (e: Exception) {
      fallback
    }
  }

  /**
   * Reads the real contacts from the device's Contacts Provider.
   * Requires READ_CONTACTS permission.
   */
  fun readDeviceContacts(context: Context, defaultRegion: String = "US"): List<DeviceContact> {
    val contactsList = mutableListOf<DeviceContact>()
    val seenNormalized = mutableSetOf<String>()

    val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
    val projection = arrayOf(
      ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
      ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
      ContactsContract.CommonDataKinds.Phone.NUMBER,
    )

    try {
      context.contentResolver.query(
        uri,
        projection,
        null,
        null,
        "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
      )?.use { cursor ->
        val idIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
        val nameIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
        val numberIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)

        while (cursor.moveToNext()) {
          val id = if (idIndex != -1) cursor.getString(idIndex) ?: UUID.randomUUID().toString() else UUID.randomUUID().toString()
          val rawName = if (nameIndex != -1) cursor.getString(nameIndex) ?: "Contact" else "Contact"
          val rawNumber = if (numberIndex != -1) cursor.getString(numberIndex) ?: "" else ""

          if (rawNumber.isNotBlank()) {
            val normalized = normalizePhoneNumber(rawNumber, defaultRegion)
            if (normalized != null && !seenNormalized.contains(normalized)) {
              seenNormalized.add(normalized)
              contactsList.add(
                DeviceContact(
                  id = id,
                  displayName = rawName.trim().ifEmpty { "Contact" },
                  rawPhoneNumber = rawNumber.trim(),
                  normalizedPhoneNumber = normalized,
                )
              )
            }
          }
        }
      }
      Log.i(TAG, "Read ${contactsList.size} unique normalized contacts from device")
    } catch (e: SecurityException) {
      Log.e(TAG, "READ_CONTACTS permission not granted", e)
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "Error querying Android Contacts Provider", e)
    }

    return contactsList
  }

  /**
   * Discovers which device contacts are registered on Olive by securely querying Firestore.
   * NEVER downloads the complete user database — only queries Firestore for the normalized numbers in the contact list.
   */
  suspend fun discoverOliveContacts(
    context: Context,
    currentUserId: String,
    currentUserPhone: String,
  ): Result<OliveContactDiscoveryResult> = withContext(Dispatchers.IO) {
    try {
      // 1. Determine local region from current user's phone or locale
      val defaultRegion = if (currentUserPhone.isNotBlank()) {
        getRegionFromE164(currentUserPhone, Locale.getDefault().country)
      } else {
        Locale.getDefault().country.ifBlank { "US" }
      }

      // 2. Read real contacts from device
      val allDeviceContacts = readDeviceContacts(context, defaultRegion)

      // 3. Normalize current user's phone to filter self
      val currentNormalizedSelf = normalizePhoneNumber(currentUserPhone, defaultRegion) ?: currentUserPhone

      // Exclude self from device contacts
      val filteredDeviceContacts = allDeviceContacts.filter {
        it.normalizedPhoneNumber != currentNormalizedSelf
      }

      if (filteredDeviceContacts.isEmpty()) {
        return@withContext Result.success(OliveContactDiscoveryResult(emptyList(), emptyList()))
      }

      // 4. Securely query Firestore ONLY for the numbers in the user's address book
      val contactPhoneNumbers = filteredDeviceContacts.map { it.normalizedPhoneNumber }
      val findUsersResult = FirebaseBackendService.findUsersByPhoneNumbers(contactPhoneNumbers)
      if (findUsersResult.isFailure) {
        val error = findUsersResult.exceptionOrNull() ?: Exception("Backend unreachable")
        return@withContext Result.failure(error)
      }

      val matchedOliveUsers = findUsersResult.getOrDefault(emptyList())
        .filter { it.id != currentUserId } // Ensure self is excluded

      // 5. Fetch friendship/request status for the current user from Firestore
      val relationshipsResult = FirebaseBackendService.getRelationshipsForUser(currentUserId)
      val relationships = relationshipsResult.getOrDefault(com.example.model.UserRelationships())

      // Map phone -> DeviceContact
      val phoneToDeviceContact = filteredDeviceContacts.associateBy { it.normalizedPhoneNumber }

      // Build ON OLIVE list
      val onOliveList = mutableListOf<OliveMatchedContact>()
      val matchedPhoneSet = mutableSetOf<String>()

      for (oliveUser in matchedOliveUsers) {
        val contact = phoneToDeviceContact[oliveUser.phone] ?: DeviceContact(
          id = oliveUser.id,
          displayName = oliveUser.name,
          rawPhoneNumber = oliveUser.phone,
          normalizedPhoneNumber = oliveUser.phone,
        )
        matchedPhoneSet.add(oliveUser.phone)

        val status = when {
          relationships.blockedUids.contains(oliveUser.id) -> ContactRelationshipStatus.BLOCKED
          relationships.friendUids.contains(oliveUser.id) -> ContactRelationshipStatus.FRIENDS
          relationships.sentRequestUids.contains(oliveUser.id) -> ContactRelationshipStatus.REQUEST_SENT
          relationships.receivedRequestUids.contains(oliveUser.id) -> ContactRelationshipStatus.REQUEST_RECEIVED
          else -> ContactRelationshipStatus.NONE
        }

        onOliveList.add(
          OliveMatchedContact(
            contact = contact,
            oliveUser = oliveUser,
            relationshipStatus = status,
          )
        )
      }

      // Sort ON OLIVE: Friends first, then incoming requests, then outgoing, then others, alphabetically by name
      onOliveList.sortBy {
        when (it.relationshipStatus) {
          ContactRelationshipStatus.REQUEST_RECEIVED -> 0
          ContactRelationshipStatus.FRIENDS -> 1
          ContactRelationshipStatus.REQUEST_SENT -> 2
          ContactRelationshipStatus.NONE -> 3
          ContactRelationshipStatus.BLOCKED -> 4
        }
      }

      // Build INVITE TO OLIVE list (contacts not registered on Olive)
      val inviteList = filteredDeviceContacts.filter { !matchedPhoneSet.contains(it.normalizedPhoneNumber) }
        .sortedBy { it.displayName.lowercase(Locale.ROOT) }

      Log.i(TAG, "Discovery finished: ${onOliveList.size} on Olive, ${inviteList.size} to invite")

      Result.success(
        OliveContactDiscoveryResult(
          onOliveUsers = onOliveList,
          inviteContacts = inviteList,
        )
      )
    } catch (e: Exception) {
      Log.e(TAG, "Failed during contact discovery", e)
      Result.failure(e)
    }
  }

  /**
   * Opens Android native SMS/share mechanism to invite an unregistered contact.
   * Returns true ONLY if the operating system actually launched the sharing mechanism successfully.
   */
  fun openNativeInviteShare(
    context: Context,
    contact: DeviceContact,
  ): Boolean {
    val inviteMessage = "Hey ${contact.displayName}, let's chat and play games on Olive! Download here: https://olive.chat/download"

    // 1. Attempt targeted SMS intent directly to contact's phone
    val smsUri = Uri.parse("smsto:${contact.normalizedPhoneNumber}")
    val smsIntent = Intent(Intent.ACTION_SENDTO, smsUri).apply {
      putExtra("sms_body", inviteMessage)
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    try {
      if (smsIntent.resolveActivity(context.packageManager) != null) {
        context.startActivity(smsIntent)
        Log.i(TAG, "Opened native SMS app for ${contact.normalizedPhoneNumber}")
        return true
      }
    } catch (e: Exception) {
      Log.w(TAG, "Direct SMS intent failed, falling back to share chooser", e)
    }

    // 2. Fallback to generic ACTION_SEND share sheet
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_TEXT, inviteMessage)
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    return try {
      val chooser = Intent.createChooser(shareIntent, "Invite ${contact.displayName} to Olive").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(chooser)
      Log.i(TAG, "Opened system share sheet for ${contact.displayName}")
      true
    } catch (e: Exception) {
      Log.e(TAG, "Could not open system share sheet", e)
      false
    }
  }
}
