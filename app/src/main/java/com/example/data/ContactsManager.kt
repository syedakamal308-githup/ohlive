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
   * Handles Pakistan numbers specifically (03001234567 -> +923001234567), spaces, dashes, parentheses, dots.
   * Returns null if the number is unparseable or invalid.
   */
  fun normalizePhoneNumber(rawNumber: String, defaultRegion: String = "PK"): String? {
    val clean = rawNumber.replace(Regex("[\\s\\-\\(\\)\\.]"), "").trim()
    if (clean.isBlank()) return null

    // 1. Direct international format starting with '+'
    if (clean.startsWith("+")) {
      return try {
        val parsed = phoneUtil.parse(clean, "")
        phoneUtil.format(parsed, PhoneNumberFormat.E164)
      } catch (e: Exception) {
        val digits = clean.filter { it.isDigit() || it == '+' }
        if (digits.length in 8..18) digits else null
      }
    }

    // 2. Starts with "00" (international call prefix) -> convert to '+'
    if (clean.startsWith("00")) {
      val withPlus = "+" + clean.substring(2)
      return try {
        val parsed = phoneUtil.parse(withPlus, "")
        phoneUtil.format(parsed, PhoneNumberFormat.E164)
      } catch (e: Exception) {
        val digits = withPlus.filter { it.isDigit() || it == '+' }
        if (digits.length in 8..18) digits else null
      }
    }

    // 3. Local Pakistani mobile number starting with 03xx (e.g. 03001234567 -> +923001234567)
    if (clean.startsWith("03") && clean.length == 11 && clean.all { it.isDigit() }) {
      return "+92" + clean.substring(1)
    }

    // 4. Pakistani number dialed without leading 0 or + (e.g. 923001234567 -> +923001234567)
    if (clean.startsWith("923") && clean.length == 12 && clean.all { it.isDigit() }) {
      return "+$clean"
    }

    // 5. Pakistani 10-digit number dialed without 0 or 92 (e.g. 3001234567 -> +923001234567)
    if (clean.startsWith("3") && clean.length == 10 && clean.all { it.isDigit() }) {
      return "+92$clean"
    }

    // 5. Attempt libphonenumber with user or detected defaultRegion (fallback PK)
    return try {
      val region = defaultRegion.ifBlank { "PK" }.uppercase(Locale.ROOT)
      val parsedNumber = phoneUtil.parse(clean, region)
      if (phoneUtil.isValidNumber(parsedNumber) || phoneUtil.isPossibleNumber(parsedNumber)) {
        phoneUtil.format(parsedNumber, PhoneNumberFormat.E164)
      } else {
        // Fallback for Pakistan if starting with 0 and length 11
        if (clean.startsWith("0") && clean.length == 11 && clean.all { it.isDigit() }) {
          "+92" + clean.substring(1)
        } else null
      }
    } catch (e: Exception) {
      if (clean.startsWith("03") && clean.length == 11 && clean.all { it.isDigit() }) {
        "+92" + clean.substring(1)
      } else if (clean.startsWith("+") && clean.length in 8..18) {
        clean
      } else {
        null
      }
    }
  }

  /**
   * Masks a phone number for privacy display so raw complete phone numbers are never leaked.
   * e.g. "+923001234567" -> "+92 300 ••••567"
   */
  fun maskPhoneNumber(phoneNumber: String): String {
    val clean = phoneNumber.trim()
    if (clean.length < 7) return clean
    val prefix = clean.take(6)
    val suffix = clean.takeLast(3)
    return "$prefix •••• $suffix"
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

      // 4. Securely query backend and local registry for the numbers in the user's address book
      val contactPhoneNumbers = filteredDeviceContacts.map { it.normalizedPhoneNumber }
      
      // Query backend if available
      var backendMatched: List<User> = emptyList()
      try {
        val backendResult = com.example.data.api.ExternalSmsAuthRepository.matchContacts(null, contactPhoneNumbers)
        if (backendResult.isSuccess) {
          backendMatched = backendResult.getOrDefault(Pair(emptyList(), emptyList())).first
        }
      } catch (e: Exception) {
        Log.w(TAG, "Backend contact match failed: ${e.message}")
      }

      val findUsersResult = FirebaseBackendService.findUsersByPhoneNumbers(contactPhoneNumbers)
      val remoteMatched = if (findUsersResult.isSuccess) findUsersResult.getOrDefault(emptyList()) else emptyList()
      
      // Match against local RealBackendRepository registered accounts with robust normalization!
      val localMatched = RealBackendRepository.registeredAccounts.value.values.filter { user ->
        if (user.phone.isBlank() || user.id == currentUserId) return@filter false
        val userNorm = RealBackendRepository.normalizePhone(user.phone)
        val userDigits = user.phone.filter { it.isDigit() }
        contactPhoneNumbers.any { cp ->
          cp == userNorm ||
            cp == user.phone ||
            (userDigits.length >= 7 && cp.endsWith(userDigits)) ||
            (userDigits.length >= 7 && userDigits.endsWith(cp.filter { it.isDigit() }))
        }
      }

      val matchedOliveUsers = (backendMatched + remoteMatched + localMatched).distinctBy { it.id }
        .filter { it.id != currentUserId } // Ensure self is excluded

      // 5. Fetch friendship/request status for the current user
      val relationshipsResult = FirebaseBackendService.getRelationshipsForUser(currentUserId)
      val remoteRel = relationshipsResult.getOrDefault(com.example.model.UserRelationships())
      val localFriends = RealBackendRepository.getFriendsFor(currentUserId).map { it.id }.toSet()
      val localIncoming = RealBackendRepository.getPendingRequestsFor(currentUserId).map { it.id }.toSet()
      val localSent = RealBackendRepository.getSentPendingRequestsFor(currentUserId).toSet()

      val allFriendIds = remoteRel.friendUids + localFriends
      val allSentIds = remoteRel.sentRequestUids + localSent
      val allReceivedIds = remoteRel.receivedRequestUids + localIncoming
      val allBlockedIds = remoteRel.blockedUids

      // Map phone -> DeviceContact
      val phoneToDeviceContact = filteredDeviceContacts.associateBy { it.normalizedPhoneNumber }

      // Build ON OLIVE list
      val onOliveList = mutableListOf<OliveMatchedContact>()
      val matchedPhoneSet = mutableSetOf<String>()

      for (oliveUser in matchedOliveUsers) {
        val contact = filteredDeviceContacts.firstOrNull { devContact ->
          val devPhone = devContact.normalizedPhoneNumber
          val devDigits = devPhone.filter { it.isDigit() }
          val userNorm = RealBackendRepository.normalizePhone(oliveUser.phone)
          val userDigits = oliveUser.phone.filter { it.isDigit() }
          devPhone == userNorm ||
            devPhone == oliveUser.phone ||
            (devDigits.length >= 7 && userDigits.endsWith(devDigits)) ||
            (devDigits.length >= 7 && devDigits.endsWith(userDigits))
        } ?: DeviceContact(
          id = oliveUser.id,
          displayName = oliveUser.name,
          rawPhoneNumber = oliveUser.phone,
          normalizedPhoneNumber = oliveUser.phone,
        )
        matchedPhoneSet.add(contact.normalizedPhoneNumber)
        matchedPhoneSet.add(oliveUser.phone)

        val status = when {
          allBlockedIds.contains(oliveUser.id) -> ContactRelationshipStatus.BLOCKED
          allFriendIds.contains(oliveUser.id) -> ContactRelationshipStatus.FRIENDS
          allSentIds.contains(oliveUser.id) -> ContactRelationshipStatus.REQUEST_SENT
          allReceivedIds.contains(oliveUser.id) -> ContactRelationshipStatus.REQUEST_RECEIVED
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
   * Opens the Android native share sheet for general OLIVE invitation.
   */
  fun openGeneralInviteShare(context: Context, customInviteLink: String? = null) {
    val realLink = customInviteLink ?: com.example.data.api.BackendConfig.buildFriendInviteLink("general")
    val inviteMessage = "💚 You've been invited to connect with me on OLIVE!\n\nI want to add you as a friend on OLIVE.\n\n[Open OLIVE & Accept Friend Request]\n$realLink"
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_SUBJECT, "Join me on OLIVE")
      putExtra(Intent.EXTRA_TEXT, inviteMessage)
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
      val chooser = Intent.createChooser(shareIntent, "Invite Friends to OLIVE").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(chooser)
    } catch (e: Exception) {
      Log.e(TAG, "Failed to open general invite share", e)
    }
  }

  /**
   * Opens Android native SMS/share mechanism to invite an unregistered contact.
   * Generates application deep link and tracks invitation state.
   */
  fun openNativeInviteShare(
    context: Context,
    contact: DeviceContact,
    inviterUserId: String = "",
    customInviteLink: String? = null,
  ): Pair<Boolean, com.example.model.InvitationRecord?> {
    val invitationId = UUID.randomUUID().toString().take(8)
    val realLink = customInviteLink ?: com.example.data.api.BackendConfig.buildFriendInviteLink("req_${inviterUserId.take(8)}")
    val inviteMessage = "💚 You've been invited to connect with me on OLIVE!\n\nI want to add you as a friend on OLIVE.\n\n[Open OLIVE & Accept Friend Request]\n$realLink"

    val record = com.example.model.InvitationRecord(
      id = invitationId,
      inviterUserId = inviterUserId,
      recipientContactName = contact.displayName,
      inviteLink = realLink,
      createdAt = System.currentTimeMillis(),
      status = "Sent",
    )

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
        return Pair(true, record)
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
      val chooser = Intent.createChooser(shareIntent, "Invite ${contact.displayName}").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(chooser)
      Log.i(TAG, "Opened system share sheet for ${contact.displayName}")
      Pair(true, record)
    } catch (e: Exception) {
      Log.e(TAG, "Could not open system share sheet", e)
      Pair(false, null)
    }
  }
}
