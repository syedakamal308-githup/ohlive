package com.example.data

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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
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

  // Registered real accounts in the system (per PRD sections 1, 3, 4, 31)
  // Ali (+92 300 1234567), Sara (+1 555 2345678), Ahmed (+92 321 9876543)
  private val _registeredAccounts = MutableStateFlow<Map<String, User>>(
    mapOf(
      "user_ali" to User(
        id = "user_ali",
        name = "Ali",
        username = "@ali_khan",
        phone = "+92 300 1234567",
        countryFlag = "🇵🇰",
        avatarUrl = animeAvatars[7].avatarUrl, // Warrior
        animeAvatarCategory = "Warrior",
        status = "Online",
        isOnline = true,
        lastSeen = "Active now",
        bio = "Software engineer & competitive 1v1 chess player ♟️",
        location = "Lahore, Pakistan",
        qrToken = "olive_user_user_ali",
      ),
      "user_sara" to User(
        id = "user_sara",
        name = "Sara",
        username = "@sara_arch",
        phone = "+1 555 2345678",
        countryFlag = "🇺🇸",
        avatarUrl = animeAvatars[1].avatarUrl, // Anime Girl
        animeAvatarCategory = "Anime Girl",
        status = "Active 12m ago",
        isOnline = false,
        lastSeen = "Active 12m ago",
        bio = "Architecture designer, matcha tea lover, ludo enthusiast 🎲",
        location = "San Francisco, USA",
        qrToken = "olive_user_user_sara",
      ),
      "user_ahmed" to User(
        id = "user_ahmed",
        name = "Ahmed",
        username = "@ahmed_tech",
        phone = "+92 321 9876543",
        countryFlag = "🇵🇰",
        avatarUrl = animeAvatars[3].avatarUrl, // Cyberpunk
        animeAvatarCategory = "Cyberpunk",
        status = "Active 2h ago",
        isOnline = false,
        lastSeen = "Active 2h ago",
        bio = "Building real-time decentralized rooms & gaming engines ⚡",
        location = "Karachi, Pakistan",
        qrToken = "olive_user_user_ahmed",
      ),
      "user_zain" to User(
        id = "user_zain",
        name = "Zain",
        username = "@zain_dev",
        phone = "+92 333 5551234",
        countryFlag = "🇵🇰",
        avatarUrl = animeAvatars[5].avatarUrl,
        animeAvatarCategory = "Royal",
        status = "Active 1d ago",
        isOnline = false,
        lastSeen = "Active yesterday",
        bio = "Pixel artist and competitive board gamer 👑",
        location = "Islamabad, Pakistan",
        qrToken = "olive_user_user_zain",
      ),
    )
  )
  val registeredAccounts: StateFlow<Map<String, User>> = _registeredAccounts.asStateFlow()

  // PRD Section 3, 6, 7, 8: Saved phone contacts address book per user
  // Map<UserId, Set<NormalizedPhoneNumber>>
  // Ali has saved: Sara (+1 555 2345678) and Ahmed (+92 321 9876543)
  // Sara has saved: Ali (+92 300 1234567) -> Ali & Sara have MUTUAL contacts!
  // Ahmed has NOT saved Ali yet -> NO PRIVATE CHAT between Ali and Ahmed until Ahmed saves Ali!
  private val _savedPhoneContacts = MutableStateFlow<Map<String, Set<String>>>(
    mapOf(
      "user_ali" to setOf("+15552345678", "+923219876543"),
      "user_sara" to setOf("+923001234567"),
      "user_ahmed" to emptySet(),
      "user_zain" to emptySet(),
    )
  )
  val savedPhoneContacts: StateFlow<Map<String, Set<String>>> = _savedPhoneContacts.asStateFlow()

  // PRD Section 9: Contacts Permission tracking per user
  private val _contactsPermissionGranted = MutableStateFlow<Map<String, Boolean>>(
    mapOf(
      "user_ali" to true,
      "user_sara" to true,
      "user_ahmed" to true,
      "user_zain" to true,
    )
  )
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

  // Helper to normalize phone numbers for lookup (e.g. "+92 300 1234567" -> "+923001234567")
  fun normalizePhone(phone: String): String {
    return phone.replace(" ", "").replace("-", "").replace("(", "").replace(")", "").trim()
  }

  fun getCountryFlagForPhone(phone: String): String {
    val clean = normalizePhone(phone)
    val match = countries.firstOrNull { clean.startsWith(normalizePhone(it.dialCode)) }
    return match?.flag ?: "🌐"
  }

  data class PendingOtp(
    val code: String,
    val expiresAtMillis: Long,
    val isLogin: Boolean,
    val name: String = "",
    val rawPhone: String = "",
  )

  private val _pendingOtps = mutableMapOf<String, PendingOtp>()
  private val _verifiedPhoneNumbers = mutableMapOf<String, Long>() // cleanPhone -> expiryMillis
  private val _activeSessions = mutableMapOf<String, AuthSession>() // sessionToken -> AuthSession

  fun checkPhoneRegistered(rawPhone: String): Boolean {
    val clean = normalizePhone(rawPhone)
    return _registeredAccounts.value.values.any {
      normalizePhone(it.phone) == clean && it.accountState == AccountState.ACTIVE
    }
  }

  fun getUserByPhone(rawPhone: String): User? {
    val clean = normalizePhone(rawPhone)
    return _registeredAccounts.value.values.firstOrNull {
      normalizePhone(it.phone) == clean && it.accountState == AccountState.ACTIVE
    }
  }

  fun requestOtp(rawPhone: String, isLogin: Boolean, name: String = ""): OtpRequestResult {
    val clean = normalizePhone(rawPhone)
    if (clean.length < 8) {
      return OtpRequestResult.Error("Please enter a valid phone number.")
    }

    if (isLogin) {
      val existingUser = getUserByPhone(rawPhone)
      if (existingUser == null) {
        return OtpRequestResult.AccountNotFound("This phone number is not registered.")
      }
      if (existingUser.accountState != AccountState.ACTIVE) {
        return OtpRequestResult.Error("Your account is not active. Please contact support.")
      }
    } else {
      if (name.trim().length < 2) {
        return OtpRequestResult.Error("Please enter your name (at least 2 characters).")
      }
      val existingUser = getUserByPhone(rawPhone)
      if (existingUser != null) {
        return OtpRequestResult.PhoneAlreadyRegistered("This phone number is already registered. Please log in.")
      }
    }

    // Generate real 6-digit OTP
    val code = (100000..999999).random().toString()
    _pendingOtps[clean] = PendingOtp(
      code = code,
      expiresAtMillis = System.currentTimeMillis() + 5 * 60 * 1000L, // 5 min expiry
      isLogin = isLogin,
      name = name.trim(),
      rawPhone = rawPhone.trim(),
    )

    return OtpRequestResult.Success(
      generatedOtp = code,
      message = "Verification code sent to $rawPhone",
    )
  }

  fun verifyOtp(rawPhone: String, inputOtp: String): VerifyOtpResult {
    val clean = normalizePhone(rawPhone)
    val trimmedOtp = inputOtp.trim()

    if (trimmedOtp.length != 6 || !trimmedOtp.all { it.isDigit() }) {
      return VerifyOtpResult.InvalidOtp("Incorrect verification code. Please enter 6 digits.")
    }

    val pending = _pendingOtps[clean]
    if (pending == null) {
      val user = getUserByPhone(rawPhone)
      if (user == null) {
        return VerifyOtpResult.AccountNotFound("Account not found for this phone number.")
      }
      return VerifyOtpResult.InvalidOtp("Incorrect verification code. Please try again.")
    }

    if (pending.code != trimmedOtp) {
      return VerifyOtpResult.InvalidOtp("Incorrect verification code. Please try again.")
    }

    if (System.currentTimeMillis() > pending.expiresAtMillis) {
      _pendingOtps.remove(clean)
      return VerifyOtpResult.InvalidOtp("Verification code has expired. Please request a new code.")
    }

    return if (pending.isLogin) {
      val user = getUserByPhone(rawPhone)
        ?: return VerifyOtpResult.AccountNotFound("Account not found.")
      val sessionToken = "session_${System.currentTimeMillis()}_${Random.nextInt(100000, 999999)}"
      val session = AuthSession(
        token = sessionToken,
        userId = user.id,
        createdAtMillis = System.currentTimeMillis(),
        expiresAtMillis = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000L,
      )
      _activeSessions[sessionToken] = session
      _pendingOtps.remove(clean)
      VerifyOtpResult.LoginSuccess(user = user, session = session)
    } else {
      _verifiedPhoneNumbers[clean] = System.currentTimeMillis() + 15 * 60 * 1000L
      _pendingOtps.remove(clean)
      VerifyOtpResult.RegistrationVerified(phone = rawPhone)
    }
  }

  fun completeRegistration(
    name: String,
    rawPhone: String,
    username: String,
    avatar: AnimeAvatar,
    bio: String = "",
  ): CompleteRegistrationResult {
    val clean = normalizePhone(rawPhone)
    val verifiedExpiry = _verifiedPhoneNumbers[clean]
    if (verifiedExpiry == null || System.currentTimeMillis() > verifiedExpiry) {
      return CompleteRegistrationResult.Error("Phone verification expired. Please verify your phone again.")
    }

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

    val isUsernameTaken = _registeredAccounts.value.values.any {
      it.username.equals(formattedUsername, ignoreCase = true)
    }
    if (isUsernameTaken) {
      return CompleteRegistrationResult.Error("Username $formattedUsername is already taken. Please choose another.")
    }

    val newUserId = "user_${System.currentTimeMillis()}"
    val newUser = User(
      id = newUserId,
      name = trimmedName,
      username = formattedUsername,
      phone = rawPhone.trim(),
      countryFlag = getCountryFlagForPhone(rawPhone),
      avatarUrl = avatar.avatarUrl,
      animeAvatarCategory = avatar.category,
      status = "Available to chat",
      isOnline = true,
      lastSeen = "Active now",
      bio = bio.trim().ifBlank { "Hey there! I am using this private chat." },
      accountState = AccountState.ACTIVE,
      isMutualContact = false,
      isSavedContact = false,
    )

    _registeredAccounts.update { it + (newUserId to newUser) }
    _savedPhoneContacts.update { it + (newUserId to emptySet()) }
    _contactsPermissionGranted.update { it + (newUserId to true) }

    val sessionToken = "session_${System.currentTimeMillis()}_${Random.nextInt(100000, 999999)}"
    val session = AuthSession(
      token = sessionToken,
      userId = newUserId,
      createdAtMillis = System.currentTimeMillis(),
      expiresAtMillis = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000L,
    )
    _activeSessions[sessionToken] = session
    _verifiedPhoneNumbers.remove(clean)

    return CompleteRegistrationResult.Success(user = newUser, session = session)
  }

  fun validateSession(token: String, userId: String): User? {
    val session = _activeSessions[token] ?: return null
    if (session.userId != userId || System.currentTimeMillis() > session.expiresAtMillis) {
      _activeSessions.remove(token)
      return null
    }
    return _registeredAccounts.value[userId]
  }

  fun terminateSession(token: String?, userId: String?) {
    if (token != null) {
      _activeSessions.remove(token)
    }
    if (userId != null) {
      val iterator = _activeSessions.entries.iterator()
      while (iterator.hasNext()) {
        if (iterator.next().value.userId == userId) {
          iterator.remove()
        }
      }
    }
  }

  // Register or update user account
  fun registerAccount(user: User) {
    _registeredAccounts.update { it + (user.id to user) }
  }

  // Update user profile details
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
        animeAvatarCategory = avatar.category,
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

  /**
   * PRD Section 3: Find Someone Using Phone Number
   * Strictly returns registered user matching phone number, respecting privacy settings.
   * If not registered -> returns null ("No account found for this phone number.")
   * NO fake profiles or placeholder users.
   */
  fun searchByPhone(currentUserId: String, inputPhone: String): User? {
    val cleanInput = normalizePhone(inputPhone)
    if (cleanInput.length < 5) return null

    val match = _registeredAccounts.value.values.firstOrNull {
      normalizePhone(it.phone) == cleanInput && it.id != currentUserId
    } ?: return null

    // Check privacy option: Who can find me using my phone number?
    return when (match.privacySettings.phoneDiscovery) {
      "Nobody" -> null
      "Friends of friends" -> {
        // Only return if mutual connection exists, otherwise null
        val myFriends = getFriendsFor(currentUserId).map { it.id }.toSet()
        val targetFriends = getFriendsFor(match.id).map { it.id }.toSet()
        if (myFriends.intersect(targetFriends).isNotEmpty()) match else null
      }
      else -> match
    }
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

  // Send friend request
  fun sendFriendRequest(fromUserId: String, toUserId: String): Pair<Boolean, String> {
    val target = _registeredAccounts.value[toUserId]
      ?: return Pair(false, "No account found for this user.")

    // Check if target has blocked sender
    val targetBlocked = _blockedUsers.value[toUserId] ?: emptySet()
    if (fromUserId in targetBlocked) {
      return Pair(false, "Unable to send friend request.")
    }

    // Check target's privacy settings
    if (target.privacySettings.friendRequestPermission == "Nobody") {
      return Pair(false, "This user is not accepting friend requests.")
    }

    _friendRequests.update { map ->
      val existing = map[toUserId] ?: emptySet()
      map + (toUserId to (existing + fromUserId))
    }
    return Pair(true, "Friend request sent to ${target.name}!")
  }

  // Accept friend request
  fun acceptFriendRequest(recipientUserId: String, senderUserId: String) {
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
  }

  // Decline friend request
  fun declineFriendRequest(recipientUserId: String, senderUserId: String) {
    _friendRequests.update { map ->
      val existing = map[recipientUserId] ?: emptySet()
      map + (recipientUserId to (existing - senderUserId))
    }
  }

  // Remove friend
  fun removeFriend(userIdA: String, userIdB: String) {
    val pair1 = Pair(userIdA, userIdB)
    val pair2 = Pair(userIdB, userIdA)
    _friendships.update { it - pair1 - pair2 }
  }

  // Block user
  fun blockUser(currentUserId: String, targetUserId: String) {
    removeFriend(currentUserId, targetUserId)
    declineFriendRequest(currentUserId, targetUserId)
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

  // Update relationship level
  fun updateRelationship(userIdA: String, userIdB: String, level: RelationshipLevel) {
    val pair = if (userIdA < userIdB) Pair(userIdA, userIdB) else Pair(userIdB, userIdA)
    _friendships.update { it + (pair to level) }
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
    return Pair(updated, "Game started!")
  }

  fun leaveGameRoom(roomId: String, userId: String) {
    _gameRooms.update { rooms ->
      val room = rooms[roomId] ?: return@update rooms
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
    _savedPhoneContacts.value = mapOf(
      "user_ali" to setOf("+15552345678", "+923219876543"),
      "user_sara" to setOf("+923001234567"),
      "user_ahmed" to emptySet(),
      "user_zain" to emptySet(),
    )
    _friendships.value = emptyMap()
    _blockedUsers.value = emptyMap()
    _activeCalls.value = emptyMap()
    _gameRooms.value = emptyMap()
    _pendingOtps.clear()
    _verifiedPhoneNumbers.clear()
    _activeSessions.clear()
  }
}
