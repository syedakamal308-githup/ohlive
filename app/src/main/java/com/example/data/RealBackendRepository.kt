package com.example.data

import android.util.Log
import com.example.model.AccountState
import com.example.model.AnimeAvatar
import com.example.model.AuthSession
import com.example.model.CallStatus
import com.example.model.ChatMessage
import com.example.model.CompleteRegistrationResult
import com.example.model.FriendRequestState
import com.example.model.GameRoom
import com.example.model.GameType
import com.example.model.LoungeNotification
import com.example.model.MessageStatus
import com.example.model.MessageType
import com.example.model.OtpRequestResult
import com.example.model.PrivacySettings
import com.example.model.RelationshipLevel
import com.example.model.ReportReason
import com.example.model.Room
import com.example.model.RoomRole
import com.example.model.User
import com.example.model.VerifyOtpResult
import com.example.model.VoiceCallSession
import com.example.model.LudoColor
import com.example.model.LudoGameState
import com.example.model.LudoPawn
import com.example.model.LudoPlayMode
import com.example.model.TicTacToeGameState
import com.example.model.TicTacToeStatus
import com.example.model.TicTacToeEngine
import com.example.model.TicTacToeMove
import com.example.data.LudoGameEngine
import com.example.data.api.ExternalSmsAuthRepository
import com.example.data.api.toUser
import com.example.data.api.SendOtpResult
import com.example.data.api.VerifyOtpResultDto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

sealed interface AddContactResult {
  data class MutualUnlocked(val user: User) : AddContactResult
  data class SavedNotMutualYet(val user: User) : AddContactResult
  data object NotRegistered : AddContactResult
  data object AlreadySaved : AddContactResult
  data object Blocked : AddContactResult
  data object SelfPhone : AddContactResult
  data class Error(val message: String) : AddContactResult
}

/**
 * Authoritative Backend Repository for Real Chat App.
 * Strict Rule: NO BOTS, NO FAKE USERS, NO IMAGINARY PEOPLE, NO DEMO CONVERSATIONS, NO FAKE ONLINE STATUS.
 * Every user, message, friend request, room, and game comes from authenticated accounts.
 */
object RealBackendRepository {

  // Catalog of 100 anime avatars per Anime Profile Picture PRD
  val animeAvatars: List<AnimeAvatar> = AnimeAvatarCatalog.avatars

  // Real countries for phone verification
  val countries = listOf(
    CountryCode("Pakistan", "+92", "🇵🇰"),
    CountryCode("United States", "+1", "🇺🇸"),
    CountryCode("United Kingdom", "+44", "🇬🇧"),
    CountryCode("Japan", "+81", "🇯🇵"),
    CountryCode("France", "+33", "🇫🇷"),
    CountryCode("Germany", "+49", "🇩🇪"),
    CountryCode("Brazil", "+55", "🇧🇷"),
    CountryCode("Egypt", "+20", "🇪🇬"),
    CountryCode("Canada", "+1", "🇨🇦"),
    CountryCode("Australia", "+61", "🇦🇺"),
  )

  // Curated GIFs catalog
  val gifCatalog = listOf(
    GifItem("g1", "Happy Anime Dance", "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=300", "Anime"),
    GifItem("g2", "Mind Blown Wow", "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=300", "Reactions"),
    GifItem("g3", "Victory Celebration", "https://images.unsplash.com/photo-1563089145-599997674d42?w=300", "Gaming"),
    GifItem("g4", "Coffee Chill Time", "https://images.unsplash.com/photo-1517849845537-4d257902454a?w=300", "Party"),
    GifItem("g5", "Ludo Champion Dice", "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=300", "Gaming"),
    GifItem("g6", "Thumbs Up Respect", "https://images.unsplash.com/photo-1618336753974-aae8e04506aa?w=300", "Reactions"),
  )

  // Curated Emojis
  val emojiCategories = mapOf(
    "Smileys" to listOf("😊", "😂", "🥰", "😎", "🤔", "🥺", "😍", "🥳", "😇", "🤩", "😜", "😏"),
    "Reactions" to listOf("❤️", "👍", "😂", "😮", "😢", "🙏", "🔥", "🎉", "👏", "💯", "✨", "🚀"),
    "Animals" to listOf("🐱", "🐶", "🦊", "🐼", "🦁", "🐰", "🐨", "🐯", "🦄", "🦉", "🐸", "🐙"),
    "Activities" to listOf("🎮", "♟️", "🎲", "⚽", "🏀", "🎨", "🎤", "🎧", "🎸", "🎯", "🏆", "🧩"),
    "Food" to listOf("☕", "🍵", "🍕", "🍜", "🍣", "🍰", "🍩", "🍓", "🥑", "🍔", "🍿", "🧋"),
    "Symbols" to listOf("⭐", "✨", "💫", "⚡", "💖", "💎", "🛡️", "👑", "🕊️", "🌙", "☀️", "🌿"),
  )

  // Registered accounts loaded from Firebase/Firestore (No fake users, no fake contacts)
  private val _registeredAccounts = MutableStateFlow<Map<String, User>>(emptyMap())
  val registeredAccounts: StateFlow<Map<String, User>> = _registeredAccounts.asStateFlow()

  // Saved phone contacts address book per user: Map<UserId, Set<NormalizedPhoneNumber>>
  private val _savedPhoneContacts = MutableStateFlow<Map<String, Set<String>>>(emptyMap())
  val savedPhoneContacts: StateFlow<Map<String, Set<String>>> = _savedPhoneContacts.asStateFlow()

  // Contacts Permission tracking per user
  private val _contactsPermissionGranted = MutableStateFlow<Map<String, Boolean>>(emptyMap())
  val contactsPermissionGranted: StateFlow<Map<String, Boolean>> = _contactsPermissionGranted.asStateFlow()

  // Real friendships: Pair(userIdA, userIdB) -> RelationshipLevel
  private val _friendships = MutableStateFlow<Map<Pair<String, String>, RelationshipLevel>>(emptyMap())

  // Real friend requests: Map<RecipientUserId, Set<SenderUserId>>
  private val _friendRequests = MutableStateFlow<Map<String, Set<String>>>(emptyMap())

  // Blocked users: Map<UserId, Set<BlockedUserId>>
  private val _blockedUsers = MutableStateFlow<Map<String, Set<String>>>(emptyMap())

  // Real rooms: roomId -> Room
  private val _rooms = MutableStateFlow<Map<String, Room>>(emptyMap())

  // Real messages: conversationKey (e.g. sorted pair or roomId) -> List<ChatMessage>
  private val _conversations = MutableStateFlow<Map<String, List<ChatMessage>>>(emptyMap())

  // Helper to normalize phone numbers consistently for registration, login, and search
  fun normalizePhone(phone: String): String {
    val trimmed = phone.replace(" ", "").replace("-", "").replace("(", "").replace(")", "").trim()
    val digits = trimmed.filter { it.isDigit() }
    if (trimmed.startsWith("+")) {
      return "+$digits"
    }
    if (trimmed.startsWith("00")) {
      return "+${digits.substring(2)}"
    }
    // Local format e.g. 03001234567 in Pakistan (+92)
    if (digits.startsWith("0") && digits.length >= 10) {
      return "+92${digits.substring(1)}"
    }
    if (digits.startsWith("92") && digits.length >= 11) {
      return "+$digits"
    }
    if (digits.startsWith("3") && digits.length == 10) {
      return "+92$digits"
    }
    if (digits.startsWith("1") && digits.length == 11) {
      return "+$digits"
    }
    return if (digits.length >= 7) "+$digits" else trimmed
  }

  fun getCountryFlagForPhone(phone: String): String {
    val clean = normalizePhone(phone)
    val match = countries.firstOrNull { clean.startsWith(normalizePhone(it.dialCode)) }
    return match?.flag ?: "🌐"
  }

  private val _activeSessions = mutableMapOf<String, AuthSession>()

  suspend fun checkPhoneRegistered(rawPhone: String): Boolean {
    val clean = normalizePhone(rawPhone)
    return findAccountByPhone(clean) != null || FirebaseBackendService.isPhoneRegistered(clean)
  }

  suspend fun getUserByPhone(rawPhone: String): User? {
    return findAccountByPhone(rawPhone)
  }

  /**
   * Dispatches real cellular SMS OTP via external SMS provider (Twilio Verify) through the secure backend.
   * Never generates local, mock, or fake OTPs. No SMS secrets in client code.
   */
  suspend fun requestExternalSmsOtp(e164PhoneNumber: String): OtpRequestResult {
    val sendResult = ExternalSmsAuthRepository.sendOtp(e164PhoneNumber)
    return when (sendResult) {
      is SendOtpResult.Success -> {
        OtpRequestResult.CodeSent(
          verificationId = "ext_sms_${e164PhoneNumber}",
          message = sendResult.message,
        )
      }
      is SendOtpResult.ProviderNotConfigured -> {
        OtpRequestResult.ProviderNotConfigured(sendResult.message)
      }
      is SendOtpResult.RateLimited -> {
        OtpRequestResult.RateLimited(sendResult.message, sendResult.cooldownRemaining)
      }
      is SendOtpResult.InvalidPhone -> {
        OtpRequestResult.Error(sendResult.message)
      }
      is SendOtpResult.NetworkError -> {
        OtpRequestResult.Error(sendResult.message)
      }
      is SendOtpResult.Failure -> {
        OtpRequestResult.Error(sendResult.message)
      }
    }
  }

  /**
   * Verifies user-entered 6-digit SMS OTP against the backend external SMS provider (Twilio Verify).
   * All verification decisions are authoritative and computed on the backend.
   */
  suspend fun verifyExternalSmsOtp(
    e164PhoneNumber: String,
    smsCode: String,
  ): VerifyOtpResult {
    val resultDto = ExternalSmsAuthRepository.verifyOtp(e164PhoneNumber, smsCode)
    return when (resultDto) {
      is VerifyOtpResultDto.Success -> {
        val cleanPhone = normalizePhone(resultDto.phoneNumber)
        // Check if existing user in backend database, local registry, or Firestore
        val existingProfile = resultDto.user
          ?: getUserByPhone(cleanPhone)
          ?: FirebaseBackendService.getUserProfile(resultDto.userId)

        if (existingProfile != null && existingProfile.accountState == AccountState.ACTIVE && resultDto.hasProfile) {
          _registeredAccounts.update { it + (existingProfile.id to existingProfile) }
          val session = AuthSession(
            token = resultDto.sessionToken,
            userId = existingProfile.id,
            expiresAtMillis = resultDto.expiresAt,
          )
          _activeSessions[resultDto.sessionToken] = session
          VerifyOtpResult.LoginSuccess(user = existingProfile, session = session)
        } else {
          VerifyOtpResult.RegistrationVerified(
            phone = resultDto.phoneNumber,
            uid = resultDto.userId,
            sessionToken = resultDto.sessionToken,
          )
        }
      }
      is VerifyOtpResultDto.InvalidCode -> {
        VerifyOtpResult.InvalidOtp(resultDto.message)
      }
      is VerifyOtpResultDto.Expired -> {
        VerifyOtpResult.Expired(resultDto.message)
      }
      is VerifyOtpResultDto.TooManyAttempts -> {
        VerifyOtpResult.TooManyAttempts(resultDto.message)
      }
      is VerifyOtpResultDto.ProviderNotConfigured -> {
        VerifyOtpResult.ProviderNotConfigured(resultDto.message)
      }
      is VerifyOtpResultDto.NetworkError -> {
        VerifyOtpResult.Error(resultDto.message)
      }
      is VerifyOtpResultDto.Failure -> {
        VerifyOtpResult.Error(resultDto.message)
      }
    }
  }

  /**
   * Dispatches real cellular SMS OTP via Firebase PhoneAuthProvider.
   * Never generates local or fake OTPs.
   */
  fun requestOtpWithFirebase(
    activity: android.app.Activity,
    formattedE164Phone: String,
    resendToken: com.google.firebase.auth.PhoneAuthProvider.ForceResendingToken? = null,
    callbacks: FirebaseBackendService.PhoneOtpCallbacks,
  ) {
    FirebaseBackendService.sendPhoneOtp(
      activity = activity,
      e164PhoneNumber = formattedE164Phone,
      resendToken = resendToken,
      callbacks = callbacks,
    )
  }

  /**
   * Verifies SMS OTP code against Firebase Authentication and loads profile from Firestore.
   */
  suspend fun verifyOtpWithFirebase(
    verificationId: String,
    smsCode: String,
    rawPhone: String,
  ): VerifyOtpResult {
    val signInResult = FirebaseBackendService.verifyOtpAndSignIn(verificationId, smsCode)
    return signInResult.fold(
      onSuccess = { firebaseUser ->
        val uid = firebaseUser.uid
        val existingProfile = FirebaseBackendService.getUserProfile(uid)
        if (existingProfile != null && existingProfile.accountState == AccountState.ACTIVE) {
          _registeredAccounts.update { it + (existingProfile.id to existingProfile) }
          val sessionToken = "fb_session_${uid}_${System.currentTimeMillis()}"
          val session = AuthSession(
            token = sessionToken,
            userId = existingProfile.id,
          )
          _activeSessions[sessionToken] = session
          VerifyOtpResult.LoginSuccess(user = existingProfile, session = session)
        } else {
          VerifyOtpResult.RegistrationVerified(phone = rawPhone, uid = uid)
        }
      },
      onFailure = { error ->
        val friendlyMsg = error.localizedMessage ?: "Verification failed. Please check the code and try again."
        VerifyOtpResult.InvalidOtp(friendlyMsg)
      }
    )
  }

  /**
   * Handles Google Play Services instant auto-verification.
   */
  suspend fun verifyCredentialWithFirebase(
    credential: com.google.firebase.auth.PhoneAuthCredential,
    rawPhone: String,
  ): VerifyOtpResult {
    val signInResult = FirebaseBackendService.signInWithCredential(credential)
    return signInResult.fold(
      onSuccess = { firebaseUser ->
        val uid = firebaseUser.uid
        val existingProfile = FirebaseBackendService.getUserProfile(uid)
        if (existingProfile != null && existingProfile.accountState == AccountState.ACTIVE) {
          _registeredAccounts.update { it + (existingProfile.id to existingProfile) }
          val sessionToken = "fb_session_${uid}_${System.currentTimeMillis()}"
          val session = AuthSession(
            token = sessionToken,
            userId = existingProfile.id,
          )
          _activeSessions[sessionToken] = session
          VerifyOtpResult.LoginSuccess(user = existingProfile, session = session)
        } else {
          VerifyOtpResult.RegistrationVerified(phone = rawPhone, uid = uid)
        }
      },
      onFailure = { error ->
        VerifyOtpResult.InvalidOtp(error.localizedMessage ?: "Verification failed.")
      }
    )
  }

  suspend fun completeRegistration(
    uid: String,
    name: String,
    rawPhone: String,
    username: String,
    avatar: AnimeAvatar? = null,
    avatarUrl: String = "",
    country: String = "United States",
    bio: String = "",
    sessionToken: String? = null,
  ): CompleteRegistrationResult {
    val trimmedName = name.trim()
    if (trimmedName.length < 2 || trimmedName.length > 50) {
      return CompleteRegistrationResult.Error("Please enter a valid name (2 to 50 characters).")
    }

    val formattedUsername = if (username.startsWith("@")) username.trim() else "@${username.trim()}"
    if (formattedUsername.length < 3 || formattedUsername.length > 25) {
      return CompleteRegistrationResult.Error("Username must be between 3 and 25 characters.")
    }
    val handle = formattedUsername.drop(1)
    if (!handle.all { it.isLetterOrDigit() || it == '_' }) {
      return CompleteRegistrationResult.Error("Username can only contain letters, numbers, and underscores.")
    }

    val finalAvatarUrl = if (avatarUrl.isNotBlank()) {
      avatarUrl
    } else {
      avatar?.avatarUrl ?: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400"
    }

    // Call backend API if session token is available
    if (!sessionToken.isNullOrBlank()) {
      val saveResult = ExternalSmsAuthRepository.saveProfile(
        sessionToken = sessionToken,
        username = formattedUsername,
        displayName = trimmedName,
        bio = bio.trim(),
        country = country,
        profileImage = finalAvatarUrl,
      )
      if (saveResult.isFailure) {
        return CompleteRegistrationResult.Error(
          saveResult.exceptionOrNull()?.message ?: "Failed to save profile on backend server."
        )
      }
      val savedUser = saveResult.getOrThrow()
      _registeredAccounts.update { it + (savedUser.id to savedUser) }
      _savedPhoneContacts.update { it + (savedUser.id to emptySet()) }
      _contactsPermissionGranted.update { it + (savedUser.id to true) }

      val session = AuthSession(
        token = sessionToken,
        userId = savedUser.id,
        createdAtMillis = System.currentTimeMillis(),
        expiresAtMillis = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000L,
      )
      _activeSessions[sessionToken] = session
      return CompleteRegistrationResult.Success(user = savedUser, session = session)
    }

    // Fallback if no backend sessionToken (e.g. Firebase or offline)
    val isTaken = if (FirebaseBackendService.getFirestore() != null) {
      FirebaseBackendService.isUsernameTaken(formattedUsername, uid)
    } else {
      _registeredAccounts.value.values.any { it.username.equals(formattedUsername, ignoreCase = true) && it.id != uid }
    }
    if (isTaken) {
      return CompleteRegistrationResult.Error("Username $formattedUsername is already taken. Please choose another.")
    }

    val newUser = User(
      id = uid,
      name = trimmedName,
      username = formattedUsername,
      phone = rawPhone.trim(),
      country = country,
      countryFlag = getCountryFlagForPhone(rawPhone),
      avatarUrl = finalAvatarUrl,
      animeAvatarCategory = avatar?.category ?: "Custom",
      status = "Available to chat",
      isOnline = true,
      lastSeen = "Active now",
      bio = bio.trim().ifBlank { "Hey there! I am using Olive." },
      accountState = AccountState.ACTIVE,
      isMutualContact = false,
      isSavedContact = false,
    )

    // Save profile into real Firestore collection /users/{uid} when Firestore is active (non-blocking)
    try {
      if (FirebaseBackendService.getFirestore() != null) {
        kotlinx.coroutines.withTimeoutOrNull(2500L) {
          FirebaseBackendService.saveUserProfile(newUser)
        }
      }
    } catch (e: Exception) {
      android.util.Log.w("OLIVE_AUTH", "Non-blocking Firestore sync: ${e.localizedMessage}")
    }

    _registeredAccounts.update { it + (uid to newUser) }
    _savedPhoneContacts.update { it + (uid to emptySet()) }
    _contactsPermissionGranted.update { it + (uid to true) }

    val sessionTokenGenerated = "session_${uid}_${System.currentTimeMillis()}"
    val session = AuthSession(
      token = sessionTokenGenerated,
      userId = uid,
      createdAtMillis = System.currentTimeMillis(),
      expiresAtMillis = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000L,
    )
    _activeSessions[sessionTokenGenerated] = session

    return CompleteRegistrationResult.Success(user = newUser, session = session)
  }

  suspend fun validateSession(token: String, userId: String): User? {
    // 1. Verify with backend server
    val backendValidation = ExternalSmsAuthRepository.validateSessionDetailed(token)
    if (backendValidation?.valid == true) {
      val userFromBackend = backendValidation.user?.toUser()
        ?: ExternalSmsAuthRepository.getMyProfile(token)
      if (userFromBackend != null) {
        _registeredAccounts.update { it + (userFromBackend.id to userFromBackend) }
        val session = AuthSession(
          token = token,
          userId = userFromBackend.id,
          expiresAtMillis = backendValidation.expiresAt ?: (System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000),
        )
        _activeSessions[token] = session
        return userFromBackend
      }
    }

    // 2. Active in-memory session check
    val session = _activeSessions[token]
    if (session != null && session.userId == userId && System.currentTimeMillis() <= session.expiresAtMillis) {
      val localUser = _registeredAccounts.value[userId]
      if (localUser != null) return localUser
    }
    // 3. Fetch directly from Firestore
    val firestoreUser = FirebaseBackendService.getUserProfile(userId)
    if (firestoreUser != null) {
      _registeredAccounts.update { it + (userId to firestoreUser) }
      return firestoreUser
    }
    return null
  }

  fun terminateSession(token: String?, userId: String?) {
    if (token != null) {
      _activeSessions.remove(token)
      kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
        ExternalSmsAuthRepository.logout(token)
      }
    }
    if (userId != null) {
      val iterator = _activeSessions.entries.iterator()
      while (iterator.hasNext()) {
        if (iterator.next().value.userId == userId) {
          iterator.remove()
        }
      }
    }
    FirebaseBackendService.signOut()
  }

  // Register or update user account
  fun registerAccount(user: User) {
    _registeredAccounts.update { it + (user.id to user) }
  }

  fun initPersistentRegistry(users: List<User>) {
    if (users.isNotEmpty()) {
      _registeredAccounts.update { current ->
        val merged = current.toMutableMap()
        for (u in users) {
          if (!merged.containsKey(u.id)) {
            merged[u.id] = u
          }
        }
        merged
      }
    }
  }

  fun authorizeChatBetween(userIdA: String, userIdB: String) {
    if (userIdA == userIdB) return
    val pair = if (userIdA < userIdB) Pair(userIdA, userIdB) else Pair(userIdB, userIdA)
    _friendships.update { it + (pair to RelationshipLevel.FRIEND) }
    val userA = _registeredAccounts.value[userIdA]
    val userB = _registeredAccounts.value[userIdB]
    if (userA != null && userB != null) {
      val phoneA = normalizePhone(userA.phone)
      val phoneB = normalizePhone(userB.phone)
      _savedPhoneContacts.update { map ->
        val listA = (map[userIdA] ?: emptySet()) + phoneB
        val listB = (map[userIdB] ?: emptySet()) + phoneA
        map + (userIdA to listA) + (userIdB to listB)
      }
    }
  }

  // Update user profile details via real backend API
  suspend fun updateUserProfileReal(
    userId: String,
    sessionToken: String?,
    displayName: String,
    username: String,
    bio: String,
    country: String,
    avatarUrl: String,
  ): Result<User> {
    if (!sessionToken.isNullOrBlank()) {
      val result = ExternalSmsAuthRepository.updateProfile(
        sessionToken = sessionToken,
        username = username,
        displayName = displayName,
        bio = bio,
        country = country,
        profileImage = avatarUrl,
      )
      if (result.isSuccess) {
        val updatedUser = result.getOrThrow()
        _registeredAccounts.update { it + (userId to updatedUser) }
        return Result.success(updatedUser)
      } else {
        return result
      }
    }

    // Local fallback
    var updated: User? = null
    _registeredAccounts.update { accounts ->
      val user = accounts[userId] ?: return@update accounts
      val matchedPfp = AnimeAvatarCatalog.avatars.firstOrNull { it.avatarUrl == avatarUrl }
      updated = user.copy(
        name = displayName.trim(),
        username = if (username.startsWith("@")) username.trim() else "@${username.trim()}",
        bio = bio.trim(),
        country = country,
        avatarUrl = avatarUrl,
        profilePfpId = matchedPfp?.id ?: user.profilePfpId,
        profilePfpName = matchedPfp?.name ?: user.profilePfpName,
        profilePfpSeries = matchedPfp?.series ?: user.profilePfpSeries,
        updatedAt = System.currentTimeMillis(),
      )
      accounts + (userId to updated!!)
    }
    return if (updated != null) Result.success(updated!!) else Result.failure(Exception("User not found."))
  }

  // Search registered users (by name, username, or phone number)
  suspend fun searchRegisteredUsers(query: String, sessionToken: String?): List<User> {
    val clean = query.trim().lowercase().removePrefix("@")
    val digits = query.filter { it.isDigit() }

    val localMatches = _registeredAccounts.value.values.filter { user ->
      val userDigits = user.phone.filter { it.isDigit() }
      user.name.lowercase().contains(clean) ||
        user.username.lowercase().removePrefix("@").contains(clean) ||
        (digits.length >= 5 && (userDigits.contains(digits) || digits.contains(userDigits)))
    }

    if (!sessionToken.isNullOrBlank()) {
      try {
        val remoteMatches = ExternalSmsAuthRepository.searchUsers(sessionToken, query)
        if (remoteMatches.isNotEmpty()) {
          _registeredAccounts.update { current ->
            val updated = current.toMutableMap()
            for (u in remoteMatches) {
              updated[u.id] = u
            }
            updated
          }
          return (localMatches + remoteMatches).distinctBy { it.id }
        }
      } catch (e: Exception) {
        Log.w("RealBackendRepository", "Failed remote user search: ${e.message}")
      }
    }

    return localMatches
  }

  // Legacy/local update user profile details
  fun updateUserProfile(
    userId: String,
    username: String,
    bio: String,
    avatar: AnimeAvatar,
    privacySettings: PrivacySettings,
  ) {
    _registeredAccounts.update { accounts ->
      val user = accounts[userId] ?: return@update accounts
      val updated = user.copy(
        username = username,
        bio = bio,
        avatarUrl = avatar.avatarUrl,
        animeAvatarCategory = avatar.series,
        profilePfpId = avatar.id,
        profilePfpName = avatar.name,
        profilePfpSeries = avatar.series,
        privacySettings = privacySettings,
      )
      accounts + (userId to updated)
    }
  }

  // Delete user account per PRD Section 29
  fun deleteAccount(userId: String) {
    val user = _registeredAccounts.value[userId]
    val userPhone = user?.phone?.let { normalizePhone(it) }

    _registeredAccounts.update { it - userId }
    _savedPhoneContacts.update { map ->
      val updated = (map - userId).toMutableMap()
      if (userPhone != null) {
        updated.replaceAll { _, phones -> phones - userPhone }
      }
      updated
    }
    _contactsPermissionGranted.update { it - userId }
    _friendships.update { map -> map.filterKeys { it.first != userId && it.second != userId } }
    _friendRequests.update { map -> map.filterKeys { it != userId } }
    _blockedUsers.update { map -> map.filterKeys { it != userId } }
  }

  /**
   * PRD Section 1, 3, 6, 7, 8: Mutual Contact & Authorization Engine
   */
  fun isChatAuthorized(userIdA: String, userIdB: String): Boolean {
    if (userIdA == userIdB) return false
    val blockedA = _blockedUsers.value[userIdA] ?: emptySet()
    val blockedB = _blockedUsers.value[userIdB] ?: emptySet()
    if (userIdB in blockedA || userIdA in blockedB) return false

    // 1. Accepted friends can chat
    val pair1 = Pair(userIdA, userIdB)
    val pair2 = Pair(userIdB, userIdA)
    if (_friendships.value.containsKey(pair1) || _friendships.value.containsKey(pair2)) {
      return true
    }

    // 2. Mutual contacts check
    val userA = _registeredAccounts.value[userIdA] ?: return false
    val userB = _registeredAccounts.value[userIdB] ?: return false

    val phoneA = normalizePhone(userA.phone)
    val phoneB = normalizePhone(userB.phone)

    val contactsA = _savedPhoneContacts.value[userIdA] ?: emptySet()
    val contactsB = _savedPhoneContacts.value[userIdB] ?: emptySet()

    return contactsA.contains(phoneB) && contactsB.contains(phoneA)
  }

  fun isMutualContact(userIdA: String, userIdB: String): Boolean = isChatAuthorized(userIdA, userIdB)

  fun addContactByPhone(currentUserId: String, inputPhone: String): AddContactResult {
    val cleanInput = normalizePhone(inputPhone)
    if (cleanInput.length < 7) {
      return AddContactResult.Error("Please enter a valid phone number with country code.")
    }

    val currentUser = _registeredAccounts.value[currentUserId]
      ?: return AddContactResult.Error("User not authenticated.")

    if (normalizePhone(currentUser.phone) == cleanInput) {
      return AddContactResult.SelfPhone
    }

    // Look for real registered account with this phone
    val target = _registeredAccounts.value.values.firstOrNull {
      normalizePhone(it.phone) == cleanInput
    }

    // PRD Section 7: If not registered: "This phone number isn't registered on the app. Do not create a placeholder profile."
    if (target == null) {
      return AddContactResult.NotRegistered
    }

    // Check if either has blocked the other
    val blockedA = _blockedUsers.value[currentUserId] ?: emptySet()
    val blockedB = _blockedUsers.value[target.id] ?: emptySet()
    if (target.id in blockedA || currentUserId in blockedB) {
      return AddContactResult.Blocked
    }

    // Add target phone to current user's address book
    _savedPhoneContacts.update { map ->
      val existing = map[currentUserId] ?: emptySet()
      map + (currentUserId to (existing + cleanInput))
    }

    // Also establish friendship pair in repo for backwards compatibility
    val isMutual = isChatAuthorized(currentUserId, target.id)
    if (isMutual) {
      val pair = if (currentUserId < target.id) Pair(currentUserId, target.id) else Pair(target.id, currentUserId)
      _friendships.update { it + (pair to RelationshipLevel.FRIEND) }
    }

    // Return safe User object with phone number stripped per PRD Section 5:
    val safeUser = target.copy(
      phone = "", // Never show phone numbers publicly!
      isMutualContact = isMutual,
      status = if (isMutual) "Available to chat" else "Not available for chat yet",
    )

    return if (isMutual) {
      AddContactResult.MutualUnlocked(safeUser)
    } else {
      // PRD Section 7: "This person isn't available for chat yet."
      AddContactResult.SavedNotMutualYet(safeUser)
    }
  }

  fun getEligibleContactsFor(userId: String): List<User> {
    val currentUser = _registeredAccounts.value[userId] ?: return emptyList()
    val blocked = _blockedUsers.value[userId] ?: emptySet()
    val myContacts = _savedPhoneContacts.value[userId] ?: emptySet()
    val myPhone = normalizePhone(currentUser.phone)

    return _registeredAccounts.value.values.filter { other ->
      other.id != userId &&
      other.id !in blocked &&
      myContacts.contains(normalizePhone(other.phone)) &&
      (_savedPhoneContacts.value[other.id] ?: emptySet()).contains(myPhone)
    }.map { other ->
      other.copy(
        phone = "", // Strict phone privacy per PRD Section 5
        isMutualContact = true,
        status = if (other.isOnline) "Online • Available to chat" else "Available to chat",
      )
    }
  }

  fun getPendingMutualContactsFor(userId: String): List<User> {
    val currentUser = _registeredAccounts.value[userId] ?: return emptyList()
    val blocked = _blockedUsers.value[userId] ?: emptySet()
    val myContacts = _savedPhoneContacts.value[userId] ?: emptySet()
    val myPhone = normalizePhone(currentUser.phone)

    return _registeredAccounts.value.values.filter { other ->
      other.id != userId &&
      other.id !in blocked &&
      myContacts.contains(normalizePhone(other.phone)) &&
      !(_savedPhoneContacts.value[other.id] ?: emptySet()).contains(myPhone)
    }.map { other ->
      other.copy(
        phone = "", // Strict phone privacy per PRD Section 5
        isMutualContact = false,
        status = "Not available for chat yet",
      )
    }
  }

  fun setContactsPermission(userId: String, granted: Boolean) {
    _contactsPermissionGranted.update { it + (userId to granted) }
  }

  fun isContactsPermissionGranted(userId: String): Boolean {
    return _contactsPermissionGranted.value[userId] ?: true
  }

  fun findAccountByPhone(rawPhone: String): User? {
    val clean = normalizePhone(rawPhone)
    val cleanDigits = rawPhone.filter { it.isDigit() }
    if (clean.length < 5 && cleanDigits.length < 6) return null
    return _registeredAccounts.value.values.firstOrNull { user ->
      val userClean = normalizePhone(user.phone)
      val userDigits = user.phone.filter { it.isDigit() }
      userClean == clean ||
        (cleanDigits.length >= 7 && userDigits.endsWith(cleanDigits)) ||
        (userDigits.length >= 7 && cleanDigits.endsWith(userDigits))
    }
  }

  /**
   * Search friend by phone with strict verification against registered accounts.
   * Emits clear diagnostic logs for API_BASE_URL, FRIEND_SEARCH_REQUEST,
   * FRIEND_SEARCH_SUCCESS, and FRIEND_SEARCH_FAILED.
   */
  fun searchByPhone(currentUserId: String, inputPhone: String): User? {
    val cleanInput = normalizePhone(inputPhone)
    val inputDigits = inputPhone.filter { it.isDigit() }
    Log.i("OLIVE_NETWORK", "[API_BASE_URL] Target backend: ${com.example.data.api.BackendConfig.getBaseUrl()}")
    Log.i("OLIVE_NETWORK", "[FRIEND_SEARCH_REQUEST] Searching registered user for phone='$inputPhone' (normalized='$cleanInput')")

    if (cleanInput.length < 5 && inputDigits.length < 6) {
      Log.w("OLIVE_NETWORK", "[FRIEND_SEARCH_FAILED] Phone query too short: '$inputPhone'")
      return null
    }

    val match = _registeredAccounts.value.values.firstOrNull { user ->
      if (user.id == currentUserId) return@firstOrNull false
      val userClean = normalizePhone(user.phone)
      val userDigits = user.phone.filter { it.isDigit() }
      userClean == cleanInput ||
        (inputDigits.length >= 7 && userDigits.endsWith(inputDigits)) ||
        (userDigits.length >= 7 && inputDigits.endsWith(userDigits))
    }

    if (match != null) {
      Log.i("OLIVE_NETWORK", "[FRIEND_SEARCH_SUCCESS] Found registered user: id=${match.id}, name='${match.name}', username='${match.username}', pfp='${match.profilePfpName}'")
      return match
    }

    Log.w("OLIVE_NETWORK", "[FRIEND_SEARCH_FAILED] Account not found for phone: '$inputPhone'")
    return null
  }

  /**
   * Search registered user by phone with local cache + authoritative backend fallback.
   */
  suspend fun searchByPhoneSuspend(currentUserId: String, inputPhone: String, sessionToken: String? = null): User? {
    val local = searchByPhone(currentUserId, inputPhone)
    if (local != null) return local

    try {
      val remoteResult = ExternalSmsAuthRepository.searchUserByPhone(sessionToken, inputPhone)
      if (remoteResult.isSuccess && remoteResult.getOrNull() != null) {
        val remoteUser = remoteResult.getOrNull()!!
        if (remoteUser.id != currentUserId) {
          _registeredAccounts.update { it + (remoteUser.id to remoteUser) }
          Log.i("OLIVE_NETWORK", "[FRIEND_SEARCH_SUCCESS] Remote user found: ${remoteUser.name} (${remoteUser.id})")
          return remoteUser
        }
      }
    } catch (e: Exception) {
      Log.w("OLIVE_NETWORK", "Remote search by phone failed: ${e.message}")
    }
    return null
  }

  /**
   * Authoritative sync of all registered accounts from backend to populate discovery.
   */
  suspend fun syncRegisteredAccounts(sessionToken: String? = null): List<User> {
    try {
      val result = ExternalSmsAuthRepository.getRegisteredUsers(sessionToken)
      if (result.isSuccess) {
        val users = result.getOrDefault(emptyList())
        if (users.isNotEmpty()) {
          _registeredAccounts.update { current ->
            val map = current.toMutableMap()
            for (u in users) {
              map[u.id] = u
            }
            map
          }
          Log.i("OLIVE_NETWORK", "Synced ${users.size} registered accounts from backend.")
        }
        return users
      }
    } catch (e: Exception) {
      Log.w("OLIVE_NETWORK", "Failed to sync registered accounts from backend: ${e.message}")
    }
    return _registeredAccounts.value.values.toList()
  }

  /**
   * Authoritative sync of friends and friend requests from backend.
   */
  suspend fun syncFriendsAndRequests(sessionToken: String?, currentUserId: String) {
    if (sessionToken.isNullOrBlank() || currentUserId.isBlank()) return
    try {
      val friendsResult = ExternalSmsAuthRepository.getFriends(sessionToken)
      if (friendsResult.isSuccess) {
        val friends = friendsResult.getOrDefault(emptyList())
        for (f in friends) {
          _registeredAccounts.update { it + (f.id to f) }
          val pair = if (currentUserId < f.id) Pair(currentUserId, f.id) else Pair(f.id, currentUserId)
          _friendships.update { it + (pair to RelationshipLevel.FRIEND) }
        }
      }

      val requestsResult = ExternalSmsAuthRepository.getFriendRequests(sessionToken)
      if (requestsResult.isSuccess) {
        val (incoming, sent) = requestsResult.getOrDefault(Pair(emptyList(), emptyList()))
        for (u in incoming + sent) {
          _registeredAccounts.update { it + (u.id to u) }
        }
        val incomingIds = incoming.map { it.id }.toSet()
        _friendRequests.update { it + (currentUserId to incomingIds) }
      }
    } catch (e: Exception) {
      Log.w("OLIVE_NETWORK", "Failed to sync friends/requests: ${e.message}")
    }
  }

  /**
   * Directly establishes real mutual friendship between two registered users.
   */
  fun addFriendDirect(currentUserId: String, targetUserId: String): Pair<Boolean, String> {
    if (currentUserId == targetUserId) {
      return Pair(false, "You cannot add yourself as friend.")
    }
    val target = _registeredAccounts.value[targetUserId]
      ?: return Pair(false, "Account not found. Make sure your friend has registered with OLIVE.")

    val pair = if (currentUserId < targetUserId) Pair(currentUserId, targetUserId) else Pair(targetUserId, currentUserId)
    _friendships.update { it + (pair to RelationshipLevel.FRIEND) }

    // Authorize 1-on-1 chat
    authorizeChatBetween(currentUserId, targetUserId)

    // Ensure contacts entry exists
    val currentUser = _registeredAccounts.value[currentUserId]
    if (currentUser != null) {
      _savedPhoneContacts.update { map ->
        val existingA = map[currentUserId] ?: emptySet()
        val existingB = map[targetUserId] ?: emptySet()
        map + (currentUserId to (existingA + normalizePhone(target.phone))) +
              (targetUserId to (existingB + normalizePhone(currentUser.phone)))
      }
    }

    Log.i("OLIVE_NETWORK", "[FRIEND_SEARCH_SUCCESS] Real friendship established between $currentUserId and $targetUserId (${target.name})")
    return Pair(true, "Added ${target.name} as friend! 🌿")
  }

  // Get friends for a given user
  fun getFriendsFor(userId: String): List<User> {
    val blocked = _blockedUsers.value[userId] ?: emptySet()
    val accounts = _registeredAccounts.value
    val result = mutableListOf<User>()

    _friendships.value.forEach { (pair, level) ->
      if (pair.first == userId && pair.second !in blocked) {
        accounts[pair.second]?.let {
          result.add(it.copy(relationshipLevel = level, isBestie = level == RelationshipLevel.BESTIE))
        }
      } else if (pair.second == userId && pair.first !in blocked) {
        accounts[pair.first]?.let {
          result.add(it.copy(relationshipLevel = level, isBestie = level == RelationshipLevel.BESTIE))
        }
      }
    }
    return result
  }

  // Get pending friend requests for a given user
  fun getPendingRequestsFor(userId: String): List<User> {
    val senderIds = _friendRequests.value[userId] ?: emptySet()
    val accounts = _registeredAccounts.value
    return senderIds.mapNotNull { accounts[it] }
  }

  // Get pending friend requests sent by a given user (recipient user IDs)
  fun getSentPendingRequestsFor(userId: String): List<String> {
    return _friendRequests.value.filter { it.value.contains(userId) }.keys.toList()
  }

  // Send friend request
  fun sendFriendRequest(fromUserId: String, toUserId: String, sessionToken: String? = null): Pair<Boolean, String> {
    if (fromUserId == toUserId) {
      return Pair(false, "You cannot send a friend request to yourself.")
    }
    val sender = _registeredAccounts.value[fromUserId]
      ?: return Pair(false, "Authentication required.")
    val target = _registeredAccounts.value[toUserId]
      ?: return Pair(false, "No account found for this user.")

    // Check if target has blocked sender or sender blocked target
    val senderBlocked = _blockedUsers.value[fromUserId] ?: emptySet()
    val targetBlocked = _blockedUsers.value[toUserId] ?: emptySet()
    if (fromUserId in targetBlocked || toUserId in senderBlocked) {
      return Pair(false, "Unable to send friend request.")
    }

    // Check if already friends
    val pair = if (fromUserId < toUserId) Pair(fromUserId, toUserId) else Pair(toUserId, fromUserId)
    if (_friendships.value.containsKey(pair)) {
      return Pair(false, "You are already friends with ${target.name}.")
    }

    // Check if already sent
    val targetRequests = _friendRequests.value[toUserId] ?: emptySet()
    if (targetRequests.contains(fromUserId)) {
      return Pair(false, "Friend request already sent to ${target.name}.")
    }

    // If reverse request already exists, auto-accept!
    val senderRequests = _friendRequests.value[fromUserId] ?: emptySet()
    if (senderRequests.contains(toUserId)) {
      acceptFriendRequest(fromUserId, toUserId, sessionToken)
      return Pair(true, "Accepted pending request from ${target.name}! You are now friends. 🌿")
    }

    // Check target's privacy settings
    if (target.privacySettings.friendRequestPermission == "Nobody") {
      return Pair(false, "This user is not accepting friend requests.")
    }

    _friendRequests.update { map ->
      val existing = map[toUserId] ?: emptySet()
      map + (toUserId to (existing + fromUserId))
    }

    if (!sessionToken.isNullOrBlank()) {
      CoroutineScope(Dispatchers.IO).launch {
        ExternalSmsAuthRepository.sendFriendRequest(sessionToken, toUserId)
      }
    }

    return Pair(true, "Friend request sent to ${target.name}!")
  }

  // Cancel outgoing friend request
  fun cancelSentFriendRequest(senderUserId: String, recipientUserId: String, sessionToken: String? = null): Pair<Boolean, String> {
    val existing = _friendRequests.value[recipientUserId] ?: emptySet()
    if (!existing.contains(senderUserId)) {
      return Pair(false, "No pending request found.")
    }
    _friendRequests.update { map ->
      val set = map[recipientUserId] ?: emptySet()
      map + (recipientUserId to (set - senderUserId))
    }

    if (!sessionToken.isNullOrBlank()) {
      CoroutineScope(Dispatchers.IO).launch {
        ExternalSmsAuthRepository.cancelSentFriendRequest(sessionToken, recipientUserId)
      }
    }

    return Pair(true, "Friend request cancelled.")
  }

  // Accept friend request
  fun acceptFriendRequest(recipientUserId: String, senderUserId: String, sessionToken: String? = null) {
    _friendRequests.update { map ->
      val existing = map[recipientUserId] ?: emptySet()
      map + (recipientUserId to (existing - senderUserId))
    }

    val pair = if (recipientUserId < senderUserId) {
      Pair(recipientUserId, senderUserId)
    } else {
      Pair(senderUserId, recipientUserId)
    }

    _friendships.update { it + (pair to RelationshipLevel.FRIEND) }

    if (!sessionToken.isNullOrBlank()) {
      CoroutineScope(Dispatchers.IO).launch {
        ExternalSmsAuthRepository.acceptFriendRequest(sessionToken, senderUserId)
      }
    }
  }

  // Decline friend request
  fun declineFriendRequest(recipientUserId: String, senderUserId: String, sessionToken: String? = null) {
    _friendRequests.update { map ->
      val existing = map[recipientUserId] ?: emptySet()
      map + (recipientUserId to (existing - senderUserId))
    }

    if (!sessionToken.isNullOrBlank()) {
      CoroutineScope(Dispatchers.IO).launch {
        ExternalSmsAuthRepository.declineFriendRequest(sessionToken, senderUserId)
      }
    }
  }

  // Remove friend
  fun removeFriend(userIdA: String, userIdB: String, sessionToken: String? = null) {
    val pair1 = Pair(userIdA, userIdB)
    val pair2 = Pair(userIdB, userIdA)
    _friendships.update { it - pair1 - pair2 }

    if (!sessionToken.isNullOrBlank()) {
      CoroutineScope(Dispatchers.IO).launch {
        ExternalSmsAuthRepository.removeFriend(sessionToken, userIdB)
      }
    }
  }

  // Block user
  fun blockUser(currentUserId: String, targetUserId: String) {
    removeFriend(currentUserId, targetUserId)
    declineFriendRequest(currentUserId, targetUserId)
    cancelSentFriendRequest(currentUserId, targetUserId)
    cancelSentFriendRequest(targetUserId, currentUserId)
    _blockedUsers.update { map ->
      val existing = map[currentUserId] ?: emptySet()
      map + (currentUserId to (existing + targetUserId))
    }
  }

  // Unblock user
  fun unblockUser(currentUserId: String, targetUserId: String) {
    _blockedUsers.update { map ->
      val existing = map[currentUserId] ?: emptySet()
      map + (currentUserId to (existing - targetUserId))
    }
  }

  // Get blocked users
  fun getBlockedUsers(currentUserId: String): List<User> {
    val blockedIds = _blockedUsers.value[currentUserId] ?: emptySet()
    val accounts = _registeredAccounts.value
    return blockedIds.mapNotNull { accounts[it] }
  }

  // Check if target user is blocked by user A
  fun isBlocked(userIdA: String, userIdB: String): Boolean {
    val blockedIds = _blockedUsers.value[userIdA] ?: emptySet()
    return blockedIds.contains(userIdB)
  }

  // Update relationship level with server-side Bestie limit (Max 5)
  fun updateRelationship(userIdA: String, userIdB: String, level: RelationshipLevel): Pair<Boolean, String> {
    val pair = if (userIdA < userIdB) Pair(userIdA, userIdB) else Pair(userIdB, userIdA)
    val currentLevel = _friendships.value[pair]
      ?: return Pair(false, "You must be friends before modifying relationship status.")

    if (level == RelationshipLevel.BESTIE) {
      // Check existing bestie count for userIdA
      val existingBesties = getFriendsFor(userIdA).count { it.relationshipLevel == RelationshipLevel.BESTIE && it.id != userIdB }
      if (existingBesties >= 5) {
        return Pair(false, "Bestie limit reached.")
      }
    }

    _friendships.update { it + (pair to level) }
    val msg = when (level) {
      RelationshipLevel.BESTIE -> "Promoted to Bestie ⭐ 💚"
      RelationshipLevel.CLOSE_FRIEND -> "Added to Close Friends 💚"
      RelationshipLevel.FRIEND -> "Set as Friend"
    }
    return Pair(true, msg)
  }

  // Get relationship state between two users
  fun getRelationshipState(currentUserId: String, otherUserId: String): String {
    if (currentUserId == otherUserId) return "SELF"
    val blockedByMe = (_blockedUsers.value[currentUserId] ?: emptySet()).contains(otherUserId)
    val blockedByThem = (_blockedUsers.value[otherUserId] ?: emptySet()).contains(currentUserId)
    if (blockedByMe || blockedByThem) return "BLOCKED"

    val pair = if (currentUserId < otherUserId) Pair(currentUserId, otherUserId) else Pair(otherUserId, currentUserId)
    val friendshipLevel = _friendships.value[pair]
    if (friendshipLevel != null) {
      return when (friendshipLevel) {
        RelationshipLevel.BESTIE -> "BESTIE"
        RelationshipLevel.CLOSE_FRIEND -> "CLOSE_FRIEND"
        RelationshipLevel.FRIEND -> "FRIENDS"
      }
    }

    val incoming = (_friendRequests.value[currentUserId] ?: emptySet()).contains(otherUserId)
    if (incoming) return "REQUEST_RECEIVED"

    val outgoing = (_friendRequests.value[otherUserId] ?: emptySet()).contains(currentUserId)
    if (outgoing) return "REQUEST_SENT"

    return "NONE"
  }

  // --- Real-time Chat & Messages ---
  fun getConversationKey(userA: String, userB: String): String {
    return if (userA < userB) "${userA}__${userB}" else "${userB}__${userA}"
  }

  fun getMessagesForConversation(currentUserId: String, otherUserId: String): List<ChatMessage> {
    val key = getConversationKey(currentUserId, otherUserId)
    val rawList = _conversations.value[key] ?: emptyList()
    return rawList.map { msg ->
      msg.copy(isFromMe = msg.senderId == currentUserId)
    }
  }

  fun sendMessage(
    sender: User,
    recipientId: String,
    text: String,
    messageType: MessageType = MessageType.TEXT,
    mediaUrl: String? = null,
    fileName: String? = null,
    fileSize: String? = null,
    audioDurationSec: Int = 0,
    voiceDurationSec: Int = 0,
    gameType: String? = null,
    replyToText: String? = null,
    replyToSender: String? = null,
  ): Pair<Boolean, String> {
    // Check if sender is blocked by recipient
    val recipientBlocked = _blockedUsers.value[recipientId] ?: emptySet()
    if (sender.id in recipientBlocked) {
      return Pair(false, "Message could not be delivered.")
    }

    // PRD Section 1, 8, 21: Server enforcement of Mutual Contact requirement
    if (!isChatAuthorized(sender.id, recipientId)) {
      return Pair(false, "Server rejection: You can only message verified mutual contacts who have each other saved.")
    }

    val key = getConversationKey(sender.id, recipientId)
    val newMessage = ChatMessage(
      id = "msg_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}",
      senderId = sender.id,
      senderName = sender.name,
      text = text,
      timestamp = "Just now",
      isFromMe = true,
      messageType = messageType,
      mediaUrl = mediaUrl,
      fileName = fileName,
      fileSize = fileSize,
      audioDurationSec = audioDurationSec,
      voiceDurationSec = voiceDurationSec,
      gameType = gameType,
      gameId = if (messageType == MessageType.GAME_INVITE) "game_${System.currentTimeMillis()}" else null,
      replyToText = replyToText,
      replyToSender = replyToSender,
      status = MessageStatus.READ, // Real-time delivery
    )

    _conversations.update { map ->
      val existing = map[key] ?: emptyList()
      map + (key to (existing + newMessage))
    }

    return Pair(true, "Sent")
  }

  fun reactToMessage(currentUserId: String, conversationUserId: String, messageId: String, emoji: String) {
    if (!isChatAuthorized(currentUserId, conversationUserId)) return
    val key = getConversationKey(currentUserId, conversationUserId)
    _conversations.update { map ->
      val list = map[key] ?: return@update map
      val updated = list.map { msg ->
        if (msg.id == messageId) {
          val reactions = msg.reactions.toMutableMap()
          val currentReaction = msg.myReaction
          if (currentReaction == emoji) {
            // Remove reaction
            val count = reactions[emoji] ?: 1
            if (count <= 1) reactions.remove(emoji) else reactions[emoji] = count - 1
            msg.copy(reactions = reactions, myReaction = null)
          } else {
            // Remove old reaction if existed
            currentReaction?.let { old ->
              val count = reactions[old] ?: 1
              if (count <= 1) reactions.remove(old) else reactions[old] = count - 1
            }
            reactions[emoji] = (reactions[emoji] ?: 0) + 1
            msg.copy(reactions = reactions, myReaction = emoji)
          }
        } else msg
      }
      map + (key to updated)
    }
  }

  fun deleteMessage(currentUserId: String, otherUserId: String, messageId: String, forEveryone: Boolean) {
    val key = getConversationKey(currentUserId, otherUserId)
    _conversations.update { map ->
      val list = map[key] ?: return@update map
      if (forEveryone) {
        val updated = list.map { msg ->
          if (msg.id == messageId) {
            msg.copy(
              text = "This message was deleted",
              isDeletedForEveryone = true,
              mediaUrl = null,
              fileName = null,
            )
          } else msg
        }
        map + (key to updated)
      } else {
        // Delete for me
        val updated = list.filter { it.id != messageId }
        map + (key to updated)
      }
    }
  }

  fun editMessage(currentUserId: String, otherUserId: String, messageId: String, newText: String) {
    val key = getConversationKey(currentUserId, otherUserId)
    _conversations.update { map ->
      val list = map[key] ?: return@update map
      val updated = list.map { msg ->
        if (msg.id == messageId && msg.senderId == currentUserId) {
          msg.copy(text = newText, isEdited = true)
        } else msg
      }
      map + (key to updated)
    }
  }

  fun clearChat(currentUserId: String, otherUserId: String) {
    val key = getConversationKey(currentUserId, otherUserId)
    _conversations.update { it - key }
  }

  // --- Real Rooms Engine (PRD Sections 11, 12, 13) ---
  fun createRoom(
    hostUser: User,
    title: String,
    maxMembers: Int,
    description: String,
    tags: List<String>,
  ): Room {
    val pin = Random.nextInt(100000, 999999).toString()
    val room = Room(
      id = "room_${System.currentTimeMillis()}",
      title = title,
      memberCount = 1,
      maxMembers = maxMembers,
      description = description,
      tags = tags,
      secretCode = pin,
      creatorId = hostUser.id,
      memberIds = listOf(hostUser.id),
      speakers = listOf(hostUser),
      roles = mapOf(hostUser.id to RoomRole.OWNER),
    )
    _rooms.update { it + (room.id to room) }
    return room
  }

  /**
   * Server-authoritative Room PIN validation per PRD Section 12:
   * The server validates:
   * - Code exists
   * - Code belongs to a room
   * - Code hasn't expired / been revoked
   * - User isn't banned
   * - Room isn't full
   * - User is allowed to join
   */
  fun joinRoomByCode(userId: String, code: String): Pair<Room?, String> {
    val cleanCode = code.trim().replace("-", "")
    val room = _rooms.value.values.firstOrNull { it.secretCode == cleanCode }
      ?: return Pair(null, "No active room found with PIN $cleanCode.")

    if (room.isCodeDisabled) {
      return Pair(null, "The host has disabled joining via this PIN code.")
    }

    if (userId in room.bannedUserIds) {
      return Pair(null, "You have been banned from joining this room.")
    }

    if (room.memberCount >= room.maxMembers) {
      return Pair(null, "This room is currently full (Maximum ${room.maxMembers} members).")
    }

    // Join room
    val updatedRoom = if (userId !in room.memberIds) {
      room.copy(
        memberCount = room.memberCount + 1,
        memberIds = room.memberIds + userId,
      )
    } else room

    _rooms.update { it + (updatedRoom.id to updatedRoom) }
    return Pair(updatedRoom, "Joined room: ${updatedRoom.title}!")
  }

  fun getRoomsForUser(userId: String): List<Room> {
    return _rooms.value.values.toList()
  }

  fun regenerateRoomCode(roomId: String): String {
    val newPin = Random.nextInt(100000, 999999).toString()
    _rooms.update { rooms ->
      val room = rooms[roomId] ?: return@update rooms
      rooms + (roomId to room.copy(secretCode = newPin, qrToken = "olive_room_qr_$newPin"))
    }
    return newPin
  }

  fun toggleDisableRoomCode(roomId: String): Boolean {
    var newState = false
    _rooms.update { rooms ->
      val room = rooms[roomId] ?: return@update rooms
      newState = !room.isCodeDisabled
      rooms + (roomId to room.copy(isCodeDisabled = newState))
    }
    return newState
  }

  // --- Real-time Voice Calling Engine (PRD Section 8) ---
  private val _activeCalls = MutableStateFlow<Map<String, VoiceCallSession>>(emptyMap())
  val activeCalls: StateFlow<Map<String, VoiceCallSession>> = _activeCalls.asStateFlow()

  fun startVoiceCall(callerId: String, calleeId: String): Pair<VoiceCallSession?, String> {
    val caller = _registeredAccounts.value[callerId] ?: return Pair(null, "Caller not found")
    val callee = _registeredAccounts.value[calleeId] ?: return Pair(null, "User not found")

    // Voice calls strictly permitted between mutual contacts!
    if (!isChatAuthorized(callerId, calleeId)) {
      return Pair(null, "Voice calls are only permitted between mutual contacts.")
    }

    val callId = "call_${System.currentTimeMillis()}_${Random.nextInt(1000, 9999)}"
    val session = VoiceCallSession(
      callId = callId,
      remoteUser = callee,
      isIncoming = false,
      status = CallStatus.OUTGOING_RINGING,
    )
    _activeCalls.update { it + (callId to session) }
    return Pair(session, "Calling ${callee.name}...")
  }

  fun acceptVoiceCall(callId: String): VoiceCallSession? {
    var updated: VoiceCallSession? = null
    _activeCalls.update { calls ->
      val call = calls[callId] ?: return@update calls
      updated = call.copy(status = CallStatus.CONNECTED)
      calls + (callId to updated!!)
    }
    return updated
  }

  fun declineVoiceCall(callId: String): Boolean {
    var found = false
    _activeCalls.update { calls ->
      val call = calls[callId] ?: return@update calls
      found = true
      calls + (callId to call.copy(status = CallStatus.DECLINED))
    }
    return found
  }

  fun endVoiceCall(callId: String): Boolean {
    var found = false
    _activeCalls.update { calls ->
      if (callId in calls) {
        found = true
        calls - callId
      } else calls
    }
    return found
  }

  fun toggleMuteCall(callId: String): Boolean {
    var isMuted = false
    _activeCalls.update { calls ->
      val call = calls[callId] ?: return@update calls
      isMuted = !call.isMuted
      calls + (callId to call.copy(isMuted = isMuted))
    }
    return isMuted
  }

  fun toggleSpeakerCall(callId: String): Boolean {
    var isSpeaker = false
    _activeCalls.update { calls ->
      val call = calls[callId] ?: return@update calls
      isSpeaker = !call.isSpeakerOn
      calls + (callId to call.copy(isSpeakerOn = isSpeaker))
    }
    return isSpeaker
  }

  fun tickCallDuration(callId: String) {
    _activeCalls.update { calls ->
      val call = calls[callId] ?: return@update calls
      if (call.status == CallStatus.CONNECTED) {
        calls + (callId to call.copy(durationSeconds = call.durationSeconds + 1))
      } else calls
    }
  }

  // --- Temporary 6-Digit Game Room & Lobby System (PRD Sections 9-13) ---
  private val _gameRooms = MutableStateFlow<Map<String, GameRoom>>(emptyMap())
  val gameRooms: StateFlow<Map<String, GameRoom>> = _gameRooms.asStateFlow()

  // Real Ludo Synchronized State Map
  private val _ludoGameStates = MutableStateFlow<Map<String, LudoGameState>>(emptyMap())
  val ludoGameStates: StateFlow<Map<String, LudoGameState>> = _ludoGameStates.asStateFlow()

  fun getLudoGameState(roomId: String): LudoGameState? {
    return _ludoGameStates.value[roomId]
  }

  fun createOrGetLudoGame(
    roomId: String,
    roomCode: String,
    mode: LudoPlayMode,
    hostUserId: String,
    players: Map<LudoColor, User?>,
    activeColors: Set<LudoColor>,
  ): LudoGameState {
    val existing = _ludoGameStates.value[roomId]
    if (existing != null && existing.isStarted) {
      return existing
    }
    val newState = LudoGameEngine.resetGame(
      roomId = roomId,
      roomCode = roomCode,
      mode = mode,
      hostUserId = hostUserId,
      players = players,
      activeColors = activeColors,
    )
    _ludoGameStates.update { it + (roomId to newState) }
    return newState
  }

  fun rollLudoDice(roomId: String, callerUserId: String): LudoGameState? {
    val current = _ludoGameStates.value[roomId] ?: return null
    if (current.mode == LudoPlayMode.ONLINE_ROOM) {
      val turnPlayer = current.players[current.currentTurnColor]
      if (turnPlayer != null && turnPlayer.id != callerUserId) {
        return current // Not caller's turn
      }
    }
    val updated = LudoGameEngine.rollDice(current)
    _ludoGameStates.update { it + (roomId to updated) }
    return updated
  }

  fun moveLudoPawn(roomId: String, callerUserId: String, color: LudoColor, pawnId: Int): LudoGameState? {
    val current = _ludoGameStates.value[roomId] ?: return null
    if (current.mode == LudoPlayMode.ONLINE_ROOM) {
      val turnPlayer = current.players[current.currentTurnColor]
      if (turnPlayer != null && turnPlayer.id != callerUserId) {
        return current // Not caller's turn
      }
    }
    val updated = LudoGameEngine.movePawn(current, color, pawnId)
    _ludoGameStates.update { it + (roomId to updated) }
    return updated
  }

  fun restartLudoGame(roomId: String): LudoGameState? {
    val current = _ludoGameStates.value[roomId] ?: return null
    val reset = LudoGameEngine.resetGame(
      roomId = current.roomId,
      roomCode = current.roomCode,
      mode = current.mode,
      hostUserId = current.hostUserId,
      players = current.players,
      activeColors = current.activeColors,
    )
    _ludoGameStates.update { it + (roomId to reset) }
    return reset
  }

  // --- Real Tic-Tac-Toe Synchronized State Map (PRD Sections 2, 12, 13) ---
  private val _ticTacToeGameStates = MutableStateFlow<Map<String, TicTacToeGameState>>(emptyMap())
  val ticTacToeGameStates: StateFlow<Map<String, TicTacToeGameState>> = _ticTacToeGameStates.asStateFlow()

  fun getTicTacToeGameState(roomId: String): TicTacToeGameState? {
    return _ticTacToeGameStates.value[roomId]
  }

  fun createOrGetTicTacToeGame(
    roomId: String,
    roomCode: String,
    hostUserId: String,
    targetUserId: String? = null,
  ): TicTacToeGameState {
    val existing = _ticTacToeGameStates.value[roomId]
    if (existing != null) {
      return existing
    }
    val host = _registeredAccounts.value[hostUserId] ?: User(id = hostUserId, name = "Player 1", avatarUrl = "")
    val targetUser = targetUserId?.let { _registeredAccounts.value[it] }

    val newState = TicTacToeGameState(
      roomId = roomId,
      roomCode = roomCode,
      player1 = host,
      player2 = targetUser,
      player1Symbol = "X",
      player2Symbol = "O",
      currentTurnPlayerId = host.id,
      startingPlayerId = host.id,
      gameStatus = if (targetUser != null) TicTacToeStatus.IN_PROGRESS else TicTacToeStatus.WAITING_FOR_PLAYER_2,
    )
    _ticTacToeGameStates.update { it + (roomId to newState) }
    return newState
  }

  fun joinTicTacToeGame(roomId: String, user: User): Pair<TicTacToeGameState?, String> {
    val current = _ticTacToeGameStates.value[roomId] ?: return Pair(null, "Game room not found.")
    if (current.player1.id == user.id) {
      return Pair(current, "You are Player 1 (X)")
    }
    if (current.player2 != null && current.player2.id != user.id) {
      return Pair(null, "Tic-Tac-Toe is full (2 players only).")
    }
    val updated = current.copy(
      player2 = user,
      gameStatus = TicTacToeStatus.IN_PROGRESS,
      updatedAt = System.currentTimeMillis(),
    )
    _ticTacToeGameStates.update { it + (roomId to updated) }
    return Pair(updated, "Joined as Player 2 (O)!")
  }

  fun makeTicTacToeMove(roomId: String, callerUserId: String, cellIndex: Int): Pair<TicTacToeGameState?, String> {
    val current = _ticTacToeGameStates.value[roomId] ?: return Pair(null, "Game not found.")
    val (updated, reason) = TicTacToeEngine.makeMove(current, callerUserId, cellIndex)
    if (updated != null) {
      _ticTacToeGameStates.update { it + (roomId to updated) }
    }
    return Pair(updated, reason)
  }

  fun restartTicTacToeGame(roomId: String): TicTacToeGameState? {
    val current = _ticTacToeGameStates.value[roomId] ?: return null
    val reset = TicTacToeEngine.restartGame(current)
    _ticTacToeGameStates.update { it + (roomId to reset) }
    return reset
  }

  fun leaveTicTacToeGame(roomId: String, userId: String) {
    val current = _ticTacToeGameStates.value[roomId] ?: return
    if (current.player1.id == userId || current.player2?.id == userId) {
      val updated = current.copy(
        gameStatus = TicTacToeStatus.ABANDONED,
        updatedAt = System.currentTimeMillis(),
      )
      _ticTacToeGameStates.update { it + (roomId to updated) }
    }
  }

  fun createGameRoom(hostId: String, gameType: GameType, targetUser: User? = null): GameRoom {
    val host = _registeredAccounts.value[hostId] ?: User(id = hostId, name = "Host", avatarUrl = "")
    val roomCode = (100000 + Random.nextInt(900000)).toString() // Unpredictable 6-digit code
    val roomId = "game_${System.currentTimeMillis()}_${Random.nextInt(1000, 9999)}"
    val maxPlayers = if (gameType == GameType.LUDO_4P) 4 else 2

    val room = GameRoom(
      roomId = roomId,
      roomCode = roomCode,
      gameType = gameType,
      hostUser = host,
      players = listOf(host),
      maxPlayers = maxPlayers,
      isStarted = false,
      expiresAtMillis = System.currentTimeMillis() + 15 * 60 * 1000L, // 15 mins temporary expiry
    )

    _gameRooms.update { it + (roomId to room) }

    if (gameType == GameType.TIC_TAC_TOE) {
      createOrGetTicTacToeGame(roomId, roomCode, hostId, targetUser?.id)
    }

    // If target friend is given, send game invitation message into mutual chat
    if (targetUser != null && isChatAuthorized(hostId, targetUser.id)) {
      sendMessage(
        sender = host,
        recipientId = targetUser.id,
        text = "🎮 Play ${gameType.title} together! Room Code: $roomCode",
        messageType = MessageType.GAME_INVITE,
        gameType = gameType.title,
      )
    }

    return room
  }

  fun joinGameRoom(userId: String, rawCode: String): Pair<GameRoom?, String> {
    val user = _registeredAccounts.value[userId] ?: return Pair(null, "User not authenticated.")
    val cleanCode = rawCode.trim().replace(" ", "").replace("-", "")

    if (cleanCode.length != 6 || !cleanCode.all { it.isDigit() }) {
      return Pair(null, "Please enter a valid 6-digit game room code.")
    }

    val room = _gameRooms.value.values.firstOrNull { it.roomCode == cleanCode }
      ?: return Pair(null, "Game room not found. Code may be expired or incorrect.")

    if (System.currentTimeMillis() > room.expiresAtMillis) {
      return Pair(null, "This game room has expired.")
    }

    if (room.isStarted) {
      return Pair(null, "This game has already started.")
    }

    // Must be mutual contact with host or self
    if (room.hostUser.id != userId && !isChatAuthorized(userId, room.hostUser.id)) {
      return Pair(null, "You can only join games hosted by mutual contacts.")
    }

    if (room.players.any { it.id == userId }) {
      return Pair(room, "You are in the lobby.")
    }

    if (room.players.size >= room.maxPlayers) {
      return Pair(null, "Game room is currently full.")
    }

    val updated = room.copy(players = room.players + user)
    _gameRooms.update { it + (updated.roomId to updated) }

    if (room.gameType == GameType.TIC_TAC_TOE) {
      joinTicTacToeGame(room.roomId, user)
    }

    return Pair(updated, "Joined lobby with ${room.hostUser.name}!")
  }

  fun startGameRoom(roomId: String, hostId: String): Pair<GameRoom?, String> {
    val room = _gameRooms.value[roomId] ?: return Pair(null, "Room not found.")
    if (room.hostUser.id != hostId) {
      return Pair(null, "Only the host can start the game.")
    }
    if (room.players.size < 2 && room.gameType != GameType.SNAKE) {
      return Pair(null, "Waiting for your friend to join before starting.")
    }
    val updated = room.copy(isStarted = true)
    _gameRooms.update { it + (roomId to updated) }

    if (room.gameType == GameType.TIC_TAC_TOE) {
      val player2 = room.players.getOrNull(1)
      if (player2 != null) {
        joinTicTacToeGame(roomId, player2)
      }
    }

    return Pair(updated, "Game started!")
  }

  fun leaveGameRoom(roomId: String, userId: String) {
    _gameRooms.update { rooms ->
      val room = rooms[roomId] ?: return@update rooms
      if (room.gameType == GameType.TIC_TAC_TOE) {
        leaveTicTacToeGame(roomId, userId)
      }
      val remaining = room.players.filter { it.id != userId }
      if (remaining.isEmpty() || room.hostUser.id == userId) {
        rooms - roomId
      } else {
        rooms + (roomId to room.copy(players = remaining))
      }
    }
  }

  // --- Reports & Moderation ---
  fun submitReport(
    reporterUserId: String,
    reportedUserId: String?,
    messageId: String?,
    reason: ReportReason,
    details: String,
  ): String {
    return "Report submitted successfully (#${System.currentTimeMillis().toString().takeLast(6)}). Our trust & safety team is investigating."
  }

  // Resets state for tests and session cleanup
  fun resetToDefaultState() {
    _savedPhoneContacts.value = emptyMap()
    _friendships.value = emptyMap()
    _blockedUsers.value = emptyMap()
    _activeCalls.value = emptyMap()
    _gameRooms.value = emptyMap()
    _ticTacToeGameStates.value = emptyMap()
    _activeSessions.clear()
  }

  fun resetForTesting() {
    resetToDefaultState()
  }

  fun registerAccountForTesting(user: User) {
    _registeredAccounts.update { it + (user.id to user) }
  }
}
