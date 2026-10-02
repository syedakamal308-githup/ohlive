package com.example.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AddContactResult
import com.example.data.ContactsManager
import com.example.data.FirebaseBackendService
import com.example.data.RealBackendRepository
import com.example.data.SampleData
import com.example.data.SessionManager
import com.example.data.api.ExternalSmsAuthRepository
import com.example.data.api.toUser
import kotlinx.coroutines.isActive
import com.example.model.AccountState
import com.example.model.AnimeAvatar
import com.example.model.AuthSession
import com.example.model.CallStatus
import com.example.model.ChatMessage
import com.example.model.ContactRelationshipStatus
import com.example.model.DeviceContact
import com.example.model.FriendRequestState
import com.example.model.GameRoom
import com.example.model.GameType
import com.example.model.LoungeNotification
import com.example.model.MessageType
import com.example.model.OliveContactDiscoveryResult
import com.example.model.OliveMatchedContact
import com.example.model.PrivacySettings
import com.example.model.RelationshipLevel
import com.example.model.ReportReason
import com.example.model.Room
import com.example.model.User
import com.example.model.VoiceCallSession
import com.example.model.ChatConversation
import com.example.model.ActiveCallSession
import com.example.model.CallHistoryItem
import com.example.model.CallSessionStatus
import com.example.model.CallType
import com.example.data.ChatRepository
import com.example.data.CallRepository
import com.example.data.NotificationService
import com.google.firebase.firestore.ListenerRegistration
import com.example.ui.components.OliveTab
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FriendInviteDetails(
  val token: String,
  val status: String = "PENDING",
  val isExpired: Boolean = false,
  val isAlreadyFriends: Boolean = false,
  val isOwner: Boolean = false,
  val relationshipStatus: String? = null,
  val sender: User,
  val createdAt: Long? = null,
  val expiresAt: Long? = null,
  val notFound: Boolean = false,
  val errorMessage: String? = null,
)

data class OliveUiState(
  val currentTab: OliveTab = OliveTab.CHATS,
  val currentUser: User = SampleData.defaultUser,
  val isLoggedIn: Boolean = false,
  val activeLiveRoom: Room? = null,
  val activeChatUser: User? = null,
  val selectedUserDetail: User? = null,
  val activeGameType: GameType? = null,
  val onlineUsers: List<User> = emptyList(),
  val besties: List<User> = emptyList(),
  val closeFriends: List<User> = emptyList(),
  val friends: List<User> = emptyList(), // Eligible mutual contacts & friends
  val pendingContacts: List<User> = emptyList(), // Saved contacts awaiting mutual confirmation
  val onOliveContacts: List<OliveMatchedContact> = emptyList(),
  val inviteContacts: List<DeviceContact> = emptyList(),
  val isDiscoveringContacts: Boolean = false,
  val contactsDiscoveryError: String? = null,
  val isContactsPermissionGranted: Boolean = false,
  val isAddContactDialogOpen: Boolean = false,
  val addContactPhoneInput: String = "",
  val addContactFeedback: String? = null,
  val pendingRequests: List<User> = emptyList(),
  val sentPendingRequests: List<User> = emptyList(),
  val selectedFriendFilter: String = "ALL", // "ALL", "CLOSE_FRIEND", "BESTIE"
  val friendSearchQuery: String = "",
  val blockedUsers: List<User> = emptyList(),
  val rooms: List<Room> = emptyList(),
  val chats: Map<String, List<ChatMessage>> = emptyMap(),
  val notifications: List<LoungeNotification> = emptyList(),
  val privacySettings: PrivacySettings = PrivacySettings(),
  val isCreateRoomDialogOpen: Boolean = false,
  val isJoinRoomDialogOpen: Boolean = false,
  val isQrScannerOpen: Boolean = false,
  val isMyQrCodeOpen: Boolean = false,
  val activeRoomForQr: Room? = null,
  val isEcoDialogOpen: Boolean = false,
  val isNotificationsSheetOpen: Boolean = false,
  val isDarkTheme: Boolean = true,
  val snackbarMessage: String? = null,
  // Section 3: Phone Number Search state
  val isPhoneSearchOpen: Boolean = false,
  val phoneSearchQuery: String = "",
  val phoneSearchResult: User? = null,
  val phoneSearchNotFound: Boolean = false,
  val isSearchingPhone: Boolean = false,
  // Chat actions
  val replyingToMessage: ChatMessage? = null,
  val editingMessage: ChatMessage? = null,
  val isForwardDialogOpen: Boolean = false,
  val messageToForward: ChatMessage? = null,
  // Reports
  val isReportDialogOpen: Boolean = false,
  val reportingTargetUser: User? = null,
  val reportingMessageId: String? = null,
  // Account switcher for multi-account testing
  val isSwitchAccountDialogOpen: Boolean = false,
  val registeredAccounts: List<User> = emptyList(),
  // Voice Calling Engine (PRD Section 8)
  val activeVoiceCall: VoiceCallSession? = null,
  // 100 Anime Character Avatar Gallery (PRD Anime Avatars)
  val isAvatarGalleryOpen: Boolean = false,
  // Temporary 6-Digit Game Room & Lobby (PRD Sections 9-13)
  val activeGameRoom: GameRoom? = null,
  val isGameLobbyOpen: Boolean = false,
  val isCreateGameDialogOpen: Boolean = false,
  val isJoinGameDialogOpen: Boolean = false,
  val gameTargetUser: User? = null,
  // Invite Friends (PRD Section 5)
  val isInviteFriendsDialogOpen: Boolean = false,
  val targetUserForInviteShare: User? = null,
  // Real Friend Request Link & Token System (PRD Section 1 - 23)
  val incomingFriendInvite: FriendInviteDetails? = null,
  val isAcceptingFriendInvite: Boolean = false,
  val inviteAcceptSuccessMessage: String? = null,
  val inviteErrorMessage: String? = null,
  val pendingInviteSenderName: String? = null,
  // User Search (Part 2 PRD Section 9)
  val userSearchResults: List<User> = emptyList(),
  val isUserSearching: Boolean = false,
  val userSearchQuery: String = "",
  val isUserSearchDialogOpen: Boolean = false,
  // Real-Time Chat (PRD Part 5)
  val chatConversations: List<ChatConversation> = emptyList(),
  val isOtherUserTyping: Boolean = false,
  // Real Voice & Video Calling (PRD Part 6)
  val activeCallSession: ActiveCallSession? = null,
  val incomingCallSession: ActiveCallSession? = null,
  val callHistory: List<CallHistoryItem> = emptyList(),
  val isCallHistoryOpen: Boolean = false,
  val isAiStudioOpen: Boolean = false,
)

class OliveViewModel : ViewModel() {
  private val _uiState = MutableStateFlow(OliveUiState())
  val uiState: StateFlow<OliveUiState> = _uiState.asStateFlow()

  // Real-time Firestore Chat listeners (PRD Part 5)
  private var activeChatMessagesListener: ListenerRegistration? = null
  private var conversationsListener: ListenerRegistration? = null

  // Real-time Firestore Calling listeners (PRD Part 6)
  private var incomingCallsListener: ListenerRegistration? = null
  private var activeCallListener: ListenerRegistration? = null
  private var callHistoryListener: ListenerRegistration? = null

  // Rate-limiting timestamp for contact discovery (PRD Sec 17)
  private var lastContactDiscoveryTime = 0L

  init {
    // Observe backend registered accounts
    viewModelScope.launch {
      RealBackendRepository.registeredAccounts.collect { accounts ->
        _uiState.update { it.copy(registeredAccounts = accounts.values.toList()) }
      }
    }
  }

  fun selectTab(tab: OliveTab) {
    _uiState.update {
      it.copy(
        currentTab = tab,
        activeLiveRoom = null,
        activeChatUser = null,
        activeGameType = null,
      )
    }
    if (tab == OliveTab.FRIENDS) {
      syncRegisteredUsers()
    }
  }

  fun syncRegisteredUsers() {
    viewModelScope.launch {
      val token = getSessionToken()
      RealBackendRepository.syncRegisteredAccounts(token)
      val currentUserId = _uiState.value.currentUser.id
      if (currentUserId.isNotBlank()) {
        RealBackendRepository.syncFriendsAndRequests(token, currentUserId)
        refreshUserData(currentUserId)
      }
    }
  }

  private var sessionManager: SessionManager? = null
  private var heartbeatJob: Job? = null

  fun getSessionToken(): String? = sessionManager?.getStoredToken()

  private fun startHeartbeat(token: String) {
    heartbeatJob?.cancel()
    heartbeatJob = viewModelScope.launch {
      while (isActive) {
        ExternalSmsAuthRepository.sendHeartbeat(token)
        delay(45_000L)
      }
    }
  }

  fun initializeSession(manager: SessionManager) {
    sessionManager = manager
    val savedTheme = manager.getThemePreference(default = true)
    _uiState.update { it.copy(isDarkTheme = savedTheme) }
    val persistentUsers = manager.getAllRegisteredUsers()
    RealBackendRepository.initPersistentRegistry(persistentUsers)
    viewModelScope.launch {
      if (manager.hasValidSession()) {
        val storedUser = manager.getStoredUser()
        if (storedUser != null && storedUser.accountState == AccountState.ACTIVE) {
          Log.i("OLIVE_AUTH", "SESSION_RESTORED: userId=${storedUser.id}, phone=${storedUser.phone}, name=${storedUser.name}")
          RealBackendRepository.registerAccount(storedUser)
          _uiState.update {
            it.copy(
              currentUser = storedUser,
              isLoggedIn = true,
              currentTab = OliveTab.CHATS,
            )
          }
          refreshUserData(storedUser.id)
          syncRegisteredUsers()
          checkPendingInviteAfterAuth()
          return@launch
        }
      }

      // No valid session on device: show Registration screen
      _uiState.update { it.copy(isLoggedIn = false, currentUser = SampleData.defaultUser) }
      checkPendingInviteWhenLoggedOut()
    }
  }

  // --- Auth Flow ---
  fun handleLoginSuccess(user: User, session: AuthSession? = null) {
    val sess = session ?: AuthSession(
      token = "session_${user.id}_${System.currentTimeMillis()}",
      userId = user.id,
      expiresAtMillis = System.currentTimeMillis() + 365L * 24 * 60 * 60 * 1000L,
    )
    sessionManager?.saveSession(sess.token, sess.userId, sess.expiresAtMillis)
    sessionManager?.saveUser(user)
    RealBackendRepository.registerAccount(user)
    startHeartbeat(sess.token)

    _uiState.update {
      it.copy(
        currentUser = user,
        isLoggedIn = true,
        currentTab = OliveTab.CHATS,
        snackbarMessage = "Welcome to OLIVE, ${user.name}! 🌿",
      )
    }
    refreshUserData(user.id)
    syncRegisteredUsers()
    checkPendingInviteAfterAuth()
  }

  fun deleteAccount() {
    heartbeatJob?.cancel()
    val currentUserId = _uiState.value.currentUser.id
    val currentToken = sessionManager?.getStoredToken()
    RealBackendRepository.terminateSession(currentToken, currentUserId)
    RealBackendRepository.deleteAccount(currentUserId)
    sessionManager?.deleteAccountData()
    _uiState.update {
      it.copy(
        currentUser = SampleData.defaultUser,
        isLoggedIn = false,
        activeLiveRoom = null,
        activeChatUser = null,
        activeGameType = null,
        friends = emptyList(),
        besties = emptyList(),
        pendingContacts = emptyList(),
        pendingRequests = emptyList(),
        chats = emptyMap(),
        rooms = emptyList(),
        snackbarMessage = "Account deleted permanently",
      )
    }
  }

  fun logout() {
    heartbeatJob?.cancel()
    val currentUserId = _uiState.value.currentUser.id
    val currentToken = sessionManager?.getStoredToken()
    RealBackendRepository.terminateSession(currentToken, currentUserId)
    sessionManager?.clearSession()
    _uiState.update {
      it.copy(
        currentUser = SampleData.defaultUser,
        isLoggedIn = false,
        activeLiveRoom = null,
        activeChatUser = null,
        activeGameType = null,
        friends = emptyList(),
        besties = emptyList(),
        pendingContacts = emptyList(),
        pendingRequests = emptyList(),
        chats = emptyMap(),
        rooms = emptyList(),
        snackbarMessage = "Logged out successfully",
      )
    }
  }

  // Switch between registered accounts (e.g. testing Ali, Sara, or self)
  fun switchAccount(user: User) {
    _uiState.update {
      it.copy(
        currentUser = user,
        isLoggedIn = true,
        activeLiveRoom = null,
        activeChatUser = null,
        activeGameType = null,
        isSwitchAccountDialogOpen = false,
        snackbarMessage = "Switched active account to ${user.name} (${user.phone})",
      )
    }
    refreshUserData(user.id)
  }

  fun setSwitchAccountDialogOpen(isOpen: Boolean) {
    _uiState.update { it.copy(isSwitchAccountDialogOpen = isOpen) }
  }

  // Refresh user data from authoritative backend
  fun refreshUserData(userId: String) {
    val directFriends = RealBackendRepository.getFriendsFor(userId)
    val mutualContacts = RealBackendRepository.getEligibleContactsFor(userId)
    val allFriends = (directFriends + mutualContacts).distinctBy { it.id }
    val closeFriends = allFriends.filter { it.relationshipLevel == RelationshipLevel.CLOSE_FRIEND }
    val besties = allFriends.filter { it.relationshipLevel == RelationshipLevel.BESTIE }
    val pendingContacts = RealBackendRepository.getPendingMutualContactsFor(userId)
    val incomingRequests = RealBackendRepository.getPendingRequestsFor(userId)
    val sentRequestIds = RealBackendRepository.getSentPendingRequestsFor(userId)
    val accounts = RealBackendRepository.registeredAccounts.value
    val sentRequests = sentRequestIds.mapNotNull { accounts[it] }
    val blocked = RealBackendRepository.getBlockedUsers(userId)
    val rooms = RealBackendRepository.getRoomsForUser(userId)
    val permissionGranted = RealBackendRepository.isContactsPermissionGranted(userId)

    // Load conversations for authorized friends and mutual contacts
    val chatsMap = mutableMapOf<String, List<ChatMessage>>()
    allFriends.forEach { contact ->
      chatsMap[contact.id] = RealBackendRepository.getMessagesForConversation(userId, contact.id)
    }

    // Build initial conversations list from friends and existing messages (PRD Section 15)
    val initialConversations = allFriends.map { friend ->
      val thread = chatsMap[friend.id] ?: emptyList()
      val lastMsg = thread.lastOrNull()
      val lastText = when (lastMsg?.messageType) {
        MessageType.IMAGE -> "📷 Photo"
        MessageType.GIF -> "👾 GIF"
        MessageType.GAME_INVITE -> "🎮 Game Invite"
        else -> lastMsg?.text ?: ""
      }
      ChatConversation(
        chatId = ChatRepository.getChatId(userId, friend.id),
        participantIds = listOf(userId, friend.id),
        otherUser = friend,
        lastMessage = lastMsg,
        lastMessageText = lastText,
        lastMessageTimestamp = lastMsg?.createdAtMillis ?: System.currentTimeMillis(),
        formattedTime = lastMsg?.timestamp ?: "",
        unreadCount = 0,
      )
    }.sortedByDescending { it.lastMessageTimestamp }

    _uiState.update { state ->
      state.copy(
        friends = allFriends,
        closeFriends = closeFriends,
        besties = besties,
        pendingContacts = pendingContacts,
        pendingRequests = incomingRequests,
        sentPendingRequests = sentRequests,
        blockedUsers = blocked,
        rooms = rooms,
        chats = chatsMap,
        chatConversations = if (state.chatConversations.isEmpty()) initialConversations else state.chatConversations,
        onlineUsers = allFriends.filter { it.isOnline },
        isContactsPermissionGranted = permissionGranted,
      )
    }

    // Attach real-time listener for conversations (PRD Section 15)
    conversationsListener?.remove()
    conversationsListener = ChatRepository.listenToConversations(userId) { remoteConvos ->
      if (remoteConvos.isNotEmpty()) {
        _uiState.update { it.copy(chatConversations = remoteConvos) }
      }
    }

    // Attach real-time listener for incoming calls (PRD Part 6 Section 4)
    incomingCallsListener?.remove()
    incomingCallsListener = CallRepository.listenForIncomingCalls(userId) { incomingSession ->
      // Don't override if already inside an active call
      if (_uiState.value.activeCallSession == null) {
        _uiState.update { it.copy(incomingCallSession = incomingSession) }
      }
    }

    // Attach real-time listener for call history (PRD Part 6 Section 9)
    callHistoryListener?.remove()
    callHistoryListener = CallRepository.listenToCallHistory(userId) { history ->
      _uiState.update { it.copy(callHistory = history) }
    }
  }

  // --- PRD Section 7, 8, 9: Add Contact Flow ---
  fun openAddContactDialog() {
    _uiState.update {
      it.copy(
        isAddContactDialogOpen = true,
        addContactPhoneInput = "",
        addContactFeedback = null,
      )
    }
  }

  fun closeAddContactDialog() {
    _uiState.update {
      it.copy(
        isAddContactDialogOpen = false,
        addContactPhoneInput = "",
        addContactFeedback = null,
      )
    }
  }

  fun addContactByPhone(inputPhone: String) {
    val currentUserId = _uiState.value.currentUser.id
    val result = RealBackendRepository.addContactByPhone(currentUserId, inputPhone)
    when (result) {
      is AddContactResult.MutualUnlocked -> {
        _uiState.update {
          it.copy(
            isAddContactDialogOpen = false,
            snackbarMessage = "Mutual contact verified! ${result.user.name} is now available to chat.",
          )
        }
      }
      is AddContactResult.SavedNotMutualYet -> {
        _uiState.update {
          it.copy(
            isAddContactDialogOpen = false,
            snackbarMessage = "Contact saved. This person isn't available for chat yet.",
          )
        }
      }
      is AddContactResult.NotRegistered -> {
        _uiState.update {
          it.copy(
            addContactFeedback = "This phone number isn't registered on the app.",
            snackbarMessage = "This phone number isn't registered on the app.",
          )
        }
      }
      is AddContactResult.SelfPhone -> {
        _uiState.update {
          it.copy(
            addContactFeedback = "You cannot add your own phone number.",
            snackbarMessage = "You cannot add your own phone number.",
          )
        }
      }
      is AddContactResult.AlreadySaved -> {
        _uiState.update {
          it.copy(
            addContactFeedback = "This contact is already in your address book.",
            snackbarMessage = "Contact already saved.",
          )
        }
      }
      is AddContactResult.Blocked -> {
        _uiState.update {
          it.copy(
            addContactFeedback = "Unable to add contact.",
            snackbarMessage = "Unable to add contact.",
          )
        }
      }
      is AddContactResult.Error -> {
        _uiState.update {
          it.copy(
            addContactFeedback = result.message,
            snackbarMessage = result.message,
          )
        }
      }
    }
    refreshUserData(currentUserId)
  }

  fun setContactsPermission(granted: Boolean) {
    val currentUserId = _uiState.value.currentUser.id
    RealBackendRepository.setContactsPermission(currentUserId, granted)
    _uiState.update {
      it.copy(
        isContactsPermissionGranted = granted,
        snackbarMessage = if (granted) "Contacts access enabled. Private matching active." else "Contacts access disabled.",
      )
    }
    refreshUserData(currentUserId)
  }

  // --- Section 3: Find Someone Using Phone Number ---
  fun openPhoneSearchDialog() {
    _uiState.update {
      it.copy(
        isPhoneSearchOpen = true,
        phoneSearchQuery = "",
        phoneSearchResult = null,
        phoneSearchNotFound = false,
      )
    }
  }

  fun closePhoneSearchDialog() {
    _uiState.update {
      it.copy(
        isPhoneSearchOpen = false,
        phoneSearchQuery = "",
        phoneSearchResult = null,
        phoneSearchNotFound = false,
      )
    }
  }

  /**
   * Authoritative phone search:
   * Strictly returns registered account matching phone number.
   * If not registered -> "No account found for this phone number."
   * NEVER creates a fake placeholder profile!
   */
  fun searchUserByPhone(inputPhone: String) {
    val currentUserId = _uiState.value.currentUser.id
    val token = getSessionToken()
    viewModelScope.launch {
      var result = RealBackendRepository.searchByPhoneSuspend(currentUserId, inputPhone, token)
      if (result == null) {
        val clean = RealBackendRepository.normalizePhone(inputPhone)
        if (clean != inputPhone) {
          result = RealBackendRepository.searchByPhoneSuspend(currentUserId, clean, token)
        }
      }
      if (result == null) {
        val clean = RealBackendRepository.normalizePhone(inputPhone)
        val firestoreUser = FirebaseBackendService.getUserByPhone(clean)
        if (firestoreUser != null && firestoreUser.id != currentUserId) {
          RealBackendRepository.registerAccount(firestoreUser)
          result = firestoreUser
        }
      }
      _uiState.update {
        it.copy(
          phoneSearchQuery = inputPhone,
          phoneSearchResult = result,
          phoneSearchNotFound = result == null,
        )
      }
    }
  }

  fun sendFriendRequestFromSearch(targetUser: User) {
    val currentUserId = _uiState.value.currentUser.id
    val token = getSessionToken()
    val (success, message) = RealBackendRepository.sendFriendRequest(currentUserId, targetUser.id, token)
    _uiState.update {
      it.copy(
        isPhoneSearchOpen = false,
        phoneSearchResult = null,
        snackbarMessage = message,
      )
    }
    refreshUserData(currentUserId)
  }

  fun startChatWithFoundUser(targetUser: User) {
    val currentUserId = _uiState.value.currentUser.id
    RealBackendRepository.authorizeChatBetween(currentUserId, targetUser.id)
    val messages = RealBackendRepository.getMessagesForConversation(currentUserId, targetUser.id)
    _uiState.update {
      val updatedChats = it.chats.toMutableMap()
      updatedChats[targetUser.id] = messages
      it.copy(
        isPhoneSearchOpen = false,
        phoneSearchResult = null,
        activeChatUser = targetUser,
        currentTab = OliveTab.CHATS,
        selectedUserDetail = null,
        activeGameType = null,
        chats = updatedChats,
        snackbarMessage = "Chat started with ${targetUser.name}! 💬",
      )
    }
    refreshUserData(currentUserId)
  }

  fun addFriendByInput(input: String) {
    val clean = input.trim()
    val currentUserId = _uiState.value.currentUser.id

    // Check if input is phone number
    if (clean.any { it.isDigit() }) {
      viewModelScope.launch {
        var found = RealBackendRepository.searchByPhone(currentUserId, clean)
        if (found == null) {
          val firestoreUser = FirebaseBackendService.getUserByPhone(clean)
          if (firestoreUser != null && firestoreUser.id != currentUserId) {
            RealBackendRepository.registerAccount(firestoreUser)
            found = firestoreUser
          }
        }
        if (found != null) {
          sendFriendRequestFromSearch(found)
        } else {
          _uiState.update { it.copy(snackbarMessage = "No account found for this phone number.") }
        }
      }
      return
    }

    // Check by username
    val cleanUsername = if (clean.startsWith("@")) clean.lowercase() else "@${clean.lowercase()}"
    val match = RealBackendRepository.registeredAccounts.value.values.firstOrNull {
      it.username.equals(cleanUsername, ignoreCase = true) && it.id != currentUserId
    }
    if (match != null) {
      val (success, message) = RealBackendRepository.sendFriendRequest(currentUserId, match.id)
      _uiState.update { it.copy(snackbarMessage = message) }
      refreshUserData(currentUserId)
    } else {
      _uiState.update { it.copy(snackbarMessage = "No registered account found with username $cleanUsername.") }
    }
  }

  // --- Real Contact Discovery & Matching (PRD Phase 2 & Part 3) ---
  fun discoverContacts(context: Context, isManualRefresh: Boolean = false) {
    val currentUser = _uiState.value.currentUser
    if (currentUser.id.isBlank()) return

    val hasPermission = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.READ_CONTACTS
    ) == PackageManager.PERMISSION_GRANTED

    _uiState.update { it.copy(isContactsPermissionGranted = hasPermission) }

    if (!hasPermission) {
      return
    }

    // Rate limiting (Sec 17): Prevent rapid spamming
    val now = System.currentTimeMillis()
    if (isManualRefresh && now - lastContactDiscoveryTime < 3000L) {
      _uiState.update { it.copy(snackbarMessage = "Too many requests. Please try again later.") }
      return
    }
    lastContactDiscoveryTime = now

    viewModelScope.launch {
      _uiState.update { it.copy(isDiscoveringContacts = true, contactsDiscoveryError = null) }
      val result = ContactsManager.discoverOliveContacts(
        context = context,
        currentUserId = currentUser.id,
        currentUserPhone = currentUser.phone,
      )
      result.fold(
        onSuccess = { discoveryResult ->
          val activeFriends = discoveryResult.onOliveUsers
            .filter { it.relationshipStatus == ContactRelationshipStatus.FRIENDS }
            .map { it.oliveUser }

          val incomingRequests = discoveryResult.onOliveUsers
            .filter { it.relationshipStatus == ContactRelationshipStatus.REQUEST_RECEIVED }
            .map { it.oliveUser }

          _uiState.update { state ->
            state.copy(
              onOliveContacts = discoveryResult.onOliveUsers,
              inviteContacts = discoveryResult.inviteContacts,
              friends = if (activeFriends.isNotEmpty()) activeFriends else state.friends,
              pendingRequests = incomingRequests,
              isDiscoveringContacts = false,
              contactsDiscoveryError = null,
              snackbarMessage = if (isManualRefresh) "Contacts refreshed successfully 🌿" else state.snackbarMessage,
            )
          }
        },
        onFailure = { error ->
          _uiState.update {
            it.copy(
              isDiscoveringContacts = false,
              contactsDiscoveryError = error.localizedMessage ?: "Unable to connect to backend server",
            )
          }
        }
      )
    }
  }

  fun inviteContact(context: Context, contact: DeviceContact) {
    val currentUserId = _uiState.value.currentUser.id
    val sessionToken = getSessionToken()
    viewModelScope.launch {
      var realInviteLink: String? = null
      if (!sessionToken.isNullOrBlank()) {
        try {
          val res = com.example.data.api.ExternalSmsAuthRepository.createFriendInvite(
            sessionToken = sessionToken,
            targetPhoneNumber = contact.normalizedPhoneNumber,
            type = "SMS",
          )
          realInviteLink = res.getOrNull()?.inviteUrl
        } catch (_: Exception) {}
      }
      val (launched, _) = ContactsManager.openNativeInviteShare(
        context = context,
        contact = contact,
        inviterUserId = currentUserId,
        customInviteLink = realInviteLink,
      )
      if (launched) {
        _uiState.update { it.copy(snackbarMessage = "Friend invite created for ${contact.displayName} 🌿") }
      } else {
        _uiState.update { it.copy(snackbarMessage = "Could not launch sharing app on this device.") }
      }
    }
  }

  // --- Real Friends Management via Firestore & Authoritative Backend (PRD Part 3) ---
  fun sendFriendRequestToUser(targetUser: User, context: Context? = null) {
    val currentUserId = _uiState.value.currentUser.id
    if (currentUserId.isBlank()) return
    val token = getSessionToken()

    // Optimistic UI update so button immediately shows "Request Sent"
    _uiState.update { state ->
      val updatedOnOlive = state.onOliveContacts.map { item ->
        if (item.oliveUser.id == targetUser.id) {
          item.copy(relationshipStatus = ContactRelationshipStatus.REQUEST_SENT)
        } else item
      }
      state.copy(onOliveContacts = updatedOnOlive)
    }

    viewModelScope.launch {
      // Send via real Firestore & RealBackendRepository with backend sync
      val (success, msg) = RealBackendRepository.sendFriendRequest(currentUserId, targetUser.id, token)
      FirebaseBackendService.sendFriendRequest(currentUserId, targetUser.id)
      _uiState.update { it.copy(snackbarMessage = msg) }
      if (context != null) {
        discoverContacts(context)
      } else {
        refreshUserData(currentUserId)
      }
    }
  }

  fun acceptFriendRequest(user: User, context: Context? = null) {
    val currentUserId = _uiState.value.currentUser.id
    val token = getSessionToken()
    viewModelScope.launch {
      RealBackendRepository.acceptFriendRequest(currentUserId, user.id, token)
      FirebaseBackendService.acceptFriendRequest(currentUserId, user.id)
      _uiState.update { it.copy(snackbarMessage = "Added ${user.name} as a friend! 🎉") }
      if (context != null) {
        discoverContacts(context)
      } else {
        refreshUserData(currentUserId)
      }
    }
  }

  fun rejectFriendRequest(user: User, context: Context? = null) {
    val currentUserId = _uiState.value.currentUser.id
    val token = getSessionToken()
    viewModelScope.launch {
      RealBackendRepository.declineFriendRequest(currentUserId, user.id, token)
      FirebaseBackendService.declineFriendRequest(currentUserId, user.id)
      _uiState.update { it.copy(snackbarMessage = "Declined friend request") }
      if (context != null) {
        discoverContacts(context)
      } else {
        refreshUserData(currentUserId)
      }
    }
  }

  fun cancelSentFriendRequest(user: User, context: Context? = null) {
    val currentUserId = _uiState.value.currentUser.id
    val token = getSessionToken()
    val (success, message) = RealBackendRepository.cancelSentFriendRequest(currentUserId, user.id, token)
    _uiState.update { it.copy(snackbarMessage = message) }
    viewModelScope.launch {
      FirebaseBackendService.cancelSentFriendRequest(currentUserId, user.id)
      if (context != null) {
        discoverContacts(context)
      } else {
        refreshUserData(currentUserId)
      }
    }
  }

  fun removeFriend(user: User, context: Context? = null) {
    val currentUserId = _uiState.value.currentUser.id
    val token = getSessionToken()
    viewModelScope.launch {
      RealBackendRepository.removeFriend(currentUserId, user.id, token)
      FirebaseBackendService.removeFriend(currentUserId, user.id)
      _uiState.update { it.copy(snackbarMessage = "Removed ${user.name} from friends") }
      if (context != null) {
        discoverContacts(context)
      } else {
        refreshUserData(currentUserId)
      }
    }
  }

  fun openGeneralInvite(context: Context? = null) {
    openInviteFriendsDialog()
  }

  fun updateRelationshipLevel(user: User, level: RelationshipLevel) {
    val currentUserId = _uiState.value.currentUser.id
    val (success, message) = RealBackendRepository.updateRelationship(currentUserId, user.id, level)
    _uiState.update { it.copy(snackbarMessage = message) }
    if (success) {
      viewModelScope.launch {
        FirebaseBackendService.updateRelationshipLevel(currentUserId, user.id, level.name)
      }
      refreshUserData(currentUserId)
    }
  }

  fun blockUser(user: User, context: Context? = null) {
    val currentUserId = _uiState.value.currentUser.id
    // If inside a call with this user, immediately terminate call
    if (_uiState.value.activeCallSession?.remoteUser?.id == user.id) {
      endActiveCall(0)
    }
    if (_uiState.value.incomingCallSession?.remoteUser?.id == user.id) {
      rejectIncomingCall()
    }

    viewModelScope.launch {
      val result = FirebaseBackendService.blockUser(currentUserId, user.id)
      result.fold(
        onSuccess = {
          RealBackendRepository.blockUser(currentUserId, user.id)
          _uiState.update { it.copy(snackbarMessage = "Blocked ${user.name}") }
          if (context != null) {
            discoverContacts(context)
          } else {
            refreshUserData(currentUserId)
          }
        },
        onFailure = { error ->
          _uiState.update { it.copy(snackbarMessage = "Failed to block user: ${error.localizedMessage}") }
        }
      )
    }
  }

  fun unblockUser(user: User, context: Context? = null) {
    val currentUserId = _uiState.value.currentUser.id
    viewModelScope.launch {
      val result = FirebaseBackendService.unblockUser(currentUserId, user.id)
      result.fold(
        onSuccess = {
          RealBackendRepository.unblockUser(currentUserId, user.id)
          _uiState.update { it.copy(snackbarMessage = "Unblocked ${user.name}") }
          if (context != null) {
            discoverContacts(context)
          } else {
            refreshUserData(currentUserId)
          }
        },
        onFailure = { error ->
          _uiState.update { it.copy(snackbarMessage = "Failed to unblock user: ${error.localizedMessage}") }
        }
      )
    }
  }

  fun setFriendFilter(filter: String) {
    _uiState.update { it.copy(selectedFriendFilter = filter) }
  }

  fun setFriendSearchQuery(query: String) {
    _uiState.update { it.copy(friendSearchQuery = query) }
  }

  fun getRelationshipState(user: User): String {
    val currentUserId = _uiState.value.currentUser.id
    return RealBackendRepository.getRelationshipState(currentUserId, user.id)
  }

  // --- Rooms & Authoritative PIN Codes ---
  fun openRoom(room: Room) {
    _uiState.update { it.copy(activeLiveRoom = room) }
  }

  fun leaveRoom() {
    _uiState.update { it.copy(activeLiveRoom = null) }
  }

  fun setCreateRoomDialogOpen(isOpen: Boolean) {
    _uiState.update { it.copy(isCreateRoomDialogOpen = isOpen) }
  }

  fun setJoinRoomDialogOpen(isOpen: Boolean) {
    _uiState.update { it.copy(isJoinRoomDialogOpen = isOpen) }
  }

  fun createRoom(newRoom: Room) {
    val host = _uiState.value.currentUser
    val created = RealBackendRepository.createRoom(
      hostUser = host,
      title = newRoom.title,
      maxMembers = newRoom.maxMembers,
      description = newRoom.description,
      tags = newRoom.tags,
    )
    _uiState.update { state ->
      state.copy(
        rooms = listOf(created) + state.rooms,
        activeLiveRoom = created,
        isCreateRoomDialogOpen = false,
        snackbarMessage = "Created room with 6-digit PIN #${created.secretCode}! 🎙️",
      )
    }
  }

  fun joinRoomWithCode(code: String) {
    val currentUserId = _uiState.value.currentUser.id
    val (room, message) = RealBackendRepository.joinRoomByCode(currentUserId, code)
    if (room != null) {
      _uiState.update { state ->
        val updatedRooms = if (state.rooms.none { it.id == room.id }) listOf(room) + state.rooms else state.rooms
        state.copy(
          activeLiveRoom = room,
          rooms = updatedRooms,
          isJoinRoomDialogOpen = false,
          snackbarMessage = message,
        )
      }
    } else {
      _uiState.update { it.copy(snackbarMessage = message) }
    }
  }

  fun openRoomQr(room: Room) {
    _uiState.update { it.copy(activeRoomForQr = room) }
  }

  fun closeRoomQr() {
    _uiState.update { it.copy(activeRoomForQr = null) }
  }

  fun regenerateRoomCode(room: Room) {
    val newPin = RealBackendRepository.regenerateRoomCode(room.id)
    _uiState.update { state ->
      val updatedRooms = state.rooms.map {
        if (it.id == room.id) it.copy(secretCode = newPin, qrToken = "olive_room_qr_$newPin") else it
      }
      val updatedActive = if (state.activeRoomForQr?.id == room.id) {
        state.activeRoomForQr.copy(secretCode = newPin, qrToken = "olive_room_qr_$newPin")
      } else state.activeRoomForQr

      state.copy(
        rooms = updatedRooms,
        activeRoomForQr = updatedActive,
        snackbarMessage = "Regenerated 6-digit PIN: $newPin",
      )
    }
  }

  fun toggleRoomCodeDisable(room: Room) {
    val newState = RealBackendRepository.toggleDisableRoomCode(room.id)
    _uiState.update { state ->
      val updatedRooms = state.rooms.map {
        if (it.id == room.id) it.copy(isCodeDisabled = newState) else it
      }
      val updatedActive = if (state.activeRoomForQr?.id == room.id) {
        state.activeRoomForQr.copy(isCodeDisabled = newState)
      } else state.activeRoomForQr

      state.copy(
        rooms = updatedRooms,
        activeRoomForQr = updatedActive,
        snackbarMessage = if (newState) "Code disabled" else "Code re-enabled",
      )
    }
  }

  // --- QR Scanner & Personal QR ---
  fun openQrScanner() {
    _uiState.update { it.copy(isQrScannerOpen = true) }
  }

  fun closeQrScanner() {
    _uiState.update { it.copy(isQrScannerOpen = false) }
  }

  fun openMyQrCode() {
    _uiState.update { it.copy(isMyQrCodeOpen = true) }
  }

  fun closeMyQrCode() {
    _uiState.update { it.copy(isMyQrCodeOpen = false) }
  }

  fun handleQrScanResult(scannedData: String) {
    _uiState.update { it.copy(isQrScannerOpen = false) }
    when {
      scannedData.length == 6 && scannedData.all { it.isDigit() } -> {
        joinRoomWithCode(scannedData)
      }
      scannedData.contains("room", ignoreCase = true) -> {
        val pin = scannedData.filter { it.isDigit() }.takeLast(6)
        if (pin.isNotEmpty()) joinRoomWithCode(pin) else {
          _uiState.update { it.copy(snackbarMessage = "Scanned room code: $scannedData") }
        }
      }
      scannedData.startsWith("olive_user_") -> {
        val targetId = scannedData.removePrefix("olive_user_")
        val target = RealBackendRepository.registeredAccounts.value[targetId]
        if (target != null) {
          sendFriendRequestFromSearch(target)
        } else {
          _uiState.update { it.copy(snackbarMessage = "Scanned user token: $scannedData") }
        }
      }
      else -> {
        _uiState.update { it.copy(snackbarMessage = "Scanned token: $scannedData") }
      }
    }
  }

  // --- Real Direct Chat ---
  fun openChat(user: User) {
    val currentUserId = _uiState.value.currentUser.id
    val isAuthorized = RealBackendRepository.isChatAuthorized(currentUserId, user.id)
    if (!isAuthorized) {
      _uiState.update {
        it.copy(snackbarMessage = "This person isn't available for chat yet. Mutual contact required.")
      }
      return
    }

    val messages = RealBackendRepository.getMessagesForConversation(currentUserId, user.id)
    _uiState.update {
      val updatedChats = it.chats.toMutableMap()
      updatedChats[user.id] = messages
      it.copy(
        activeChatUser = user,
        currentTab = OliveTab.CHATS,
        selectedUserDetail = null,
        activeGameType = null,
        chats = updatedChats,
      )
    }
  }

  fun closeChat() {
    _uiState.update {
      it.copy(
        activeChatUser = null,
        replyingToMessage = null,
        editingMessage = null,
      )
    }
  }

  fun sendMessage(user: User, text: String) {
    val sender = _uiState.value.currentUser
    val reply = _uiState.value.replyingToMessage
    val editing = _uiState.value.editingMessage

    if (editing != null) {
      RealBackendRepository.editMessage(sender.id, user.id, editing.id, text)
      _uiState.update { it.copy(editingMessage = null) }
      refreshConversation(user.id)
    } else {
      val (success, message) = RealBackendRepository.sendMessage(
        sender = sender,
        recipientId = user.id,
        text = text,
        messageType = MessageType.TEXT,
        replyToText = reply?.text,
        replyToSender = reply?.senderName,
      )
      _uiState.update { it.copy(replyingToMessage = null) }
      if (!success) {
        _uiState.update { it.copy(snackbarMessage = message) }
      } else {
        refreshConversation(user.id)
      }
    }
  }

  fun sendMediaMessage(
    user: User,
    type: MessageType,
    text: String,
    mediaUrl: String? = null,
    fileName: String? = null,
    fileSize: String? = null,
    audioDurationSec: Int = 0,
    voiceDurationSec: Int = 0,
    gameType: String? = null,
  ) {
    val sender = _uiState.value.currentUser
    val (success, message) = RealBackendRepository.sendMessage(
      sender = sender,
      recipientId = user.id,
      text = text,
      messageType = type,
      mediaUrl = mediaUrl,
      fileName = fileName,
      fileSize = fileSize,
      audioDurationSec = audioDurationSec,
      voiceDurationSec = voiceDurationSec,
      gameType = gameType,
    )
    if (!success) {
      _uiState.update { it.copy(snackbarMessage = message) }
    } else {
      refreshConversation(user.id)
    }
  }

  private fun refreshConversation(userId: String) {
    val currentUserId = _uiState.value.currentUser.id
    val messages = RealBackendRepository.getMessagesForConversation(currentUserId, userId)
    _uiState.update { state ->
      val updatedChats = state.chats.toMutableMap()
      updatedChats[userId] = messages
      state.copy(chats = updatedChats)
    }
  }

  fun reactToMessage(userId: String, messageId: String, emoji: String) {
    val currentUserId = _uiState.value.currentUser.id
    RealBackendRepository.reactToMessage(currentUserId, userId, messageId, emoji)
    refreshConversation(userId)
  }

  fun setReplyToMessage(message: ChatMessage?) {
    _uiState.update { it.copy(replyingToMessage = message, editingMessage = null) }
  }

  fun startEditMessage(message: ChatMessage) {
    _uiState.update { it.copy(editingMessage = message, replyingToMessage = null) }
  }

  fun cancelEditOrReply() {
    _uiState.update { it.copy(editingMessage = null, replyingToMessage = null) }
  }

  fun editMessage(user: User, messageId: String, newText: String) {
    val currentUserId = _uiState.value.currentUser.id
    RealBackendRepository.editMessage(currentUserId, user.id, messageId, newText)
    refreshConversation(user.id)
    _uiState.update { it.copy(editingMessage = null, snackbarMessage = "Message updated") }
  }

  fun deleteMessage(userId: String, messageId: String, forEveryone: Boolean) {
    val currentUserId = _uiState.value.currentUser.id
    RealBackendRepository.deleteMessage(currentUserId, userId, messageId, forEveryone)
    refreshConversation(userId)
    _uiState.update {
      it.copy(snackbarMessage = if (forEveryone) "Deleted for everyone" else "Deleted for you")
    }
  }

  fun clearChatHistory(targetUser: User) {
    val currentUserId = _uiState.value.currentUser.id
    RealBackendRepository.clearChat(currentUserId, targetUser.id)
    refreshConversation(targetUser.id)
    _uiState.update { it.copy(snackbarMessage = "Chat cleared") }
  }

  fun openForwardDialog(message: ChatMessage) {
    _uiState.update { it.copy(isForwardDialogOpen = true, messageToForward = message) }
  }

  fun closeForwardDialog() {
    _uiState.update { it.copy(isForwardDialogOpen = false, messageToForward = null) }
  }

  fun forwardMessageToFriend(friend: User) {
    val msg = _uiState.value.messageToForward ?: return
    val sender = _uiState.value.currentUser
    RealBackendRepository.sendMessage(
      sender = sender,
      recipientId = friend.id,
      text = msg.text,
      messageType = msg.messageType,
      mediaUrl = msg.mediaUrl,
      fileName = msg.fileName,
      fileSize = msg.fileSize,
      audioDurationSec = msg.audioDurationSec,
      voiceDurationSec = msg.voiceDurationSec,
    )
    _uiState.update {
      it.copy(
        isForwardDialogOpen = false,
        messageToForward = null,
        snackbarMessage = "Forwarded message to ${friend.name}",
      )
    }
    refreshConversation(friend.id)
  }

  // --- PRD Part 6: Real Voice & Video Calling ---
  fun startCall(targetUser: User, type: CallType) {
    val currentUser = _uiState.value.currentUser
    val (canCall, reason) = CallRepository.canCall(currentUser.id, targetUser.id)
    if (!canCall) {
      _uiState.update { it.copy(snackbarMessage = reason) }
      return
    }

    viewModelScope.launch {
      val result = CallRepository.initiateCall(currentUser, targetUser, type)
      result.fold(
        onSuccess = { session ->
          _uiState.update { it.copy(activeCallSession = session) }

          // Listen to call session status updates
          activeCallListener?.remove()
          activeCallListener = CallRepository.listenToCallSession(session.callId) { newStatus, startedAt, endedAt, duration ->
            _uiState.update { state ->
              val current = state.activeCallSession ?: return@update state
              if (newStatus == CallSessionStatus.ENDED || newStatus == CallSessionStatus.REJECTED || newStatus == CallSessionStatus.CANCELLED) {
                state.copy(activeCallSession = null, snackbarMessage = newStatus.label)
              } else {
                state.copy(
                  activeCallSession = current.copy(
                    status = newStatus,
                    startedAt = startedAt ?: current.startedAt,
                    endedAt = endedAt ?: current.endedAt,
                    durationSeconds = if (duration > 0) duration else current.durationSeconds,
                  )
                )
              }
            }
          }
        },
        onFailure = { error ->
          _uiState.update { it.copy(snackbarMessage = error.message ?: "Failed to initiate call") }
        }
      )
    }
  }

  fun acceptIncomingCall() {
    val session = _uiState.value.incomingCallSession ?: return
    viewModelScope.launch {
      CallRepository.acceptCall(session.callId)
      val connectedSession = session.copy(
        status = CallSessionStatus.CONNECTED,
        startedAt = System.currentTimeMillis(),
      )
      _uiState.update {
        it.copy(
          incomingCallSession = null,
          activeCallSession = connectedSession,
        )
      }

      // Listen to ongoing call
      activeCallListener?.remove()
      activeCallListener = CallRepository.listenToCallSession(session.callId) { newStatus, startedAt, endedAt, duration ->
        _uiState.update { state ->
          val current = state.activeCallSession ?: return@update state
          if (newStatus == CallSessionStatus.ENDED || newStatus == CallSessionStatus.REJECTED || newStatus == CallSessionStatus.CANCELLED) {
            state.copy(activeCallSession = null, snackbarMessage = newStatus.label)
          } else {
            state.copy(
              activeCallSession = current.copy(
                status = newStatus,
                startedAt = startedAt ?: current.startedAt,
                endedAt = endedAt ?: current.endedAt,
                durationSeconds = if (duration > 0) duration else current.durationSeconds,
              )
            )
          }
        }
      }
    }
  }

  fun rejectIncomingCall() {
    val session = _uiState.value.incomingCallSession ?: return
    viewModelScope.launch {
      CallRepository.rejectCall(session)
      _uiState.update { it.copy(incomingCallSession = null) }
    }
  }

  fun cancelOutgoingCall() {
    val session = _uiState.value.activeCallSession ?: return
    activeCallListener?.remove()
    activeCallListener = null
    viewModelScope.launch {
      CallRepository.cancelCall(session)
      _uiState.update { it.copy(activeCallSession = null) }
    }
  }

  fun endActiveCall(durationSec: Int) {
    val session = _uiState.value.activeCallSession ?: return
    activeCallListener?.remove()
    activeCallListener = null
    viewModelScope.launch {
      CallRepository.endCall(session, durationSec)
      _uiState.update { it.copy(activeCallSession = null) }
      refreshUserData(session.callerId)
    }
  }

  fun openCallHistory() {
    _uiState.update { it.copy(isCallHistoryOpen = true) }
  }

  fun closeCallHistory() {
    _uiState.update { it.copy(isCallHistoryOpen = false) }
  }

  // --- Reports & Moderation ---
  fun openReportDialog(targetUser: User?, messageId: String?) {
    _uiState.update {
      it.copy(
        isReportDialogOpen = true,
        reportingTargetUser = targetUser,
        reportingMessageId = messageId,
      )
    }
  }

  fun closeReportDialog() {
    _uiState.update {
      it.copy(
        isReportDialogOpen = false,
        reportingTargetUser = null,
        reportingMessageId = null,
      )
    }
  }

  fun submitReport(reason: ReportReason, details: String) {
    val currentUserId = _uiState.value.currentUser.id
    val msg = RealBackendRepository.submitReport(
      reporterUserId = currentUserId,
      reportedUserId = _uiState.value.reportingTargetUser?.id,
      messageId = _uiState.value.reportingMessageId,
      reason = reason,
      details = details,
    )
    _uiState.update {
      it.copy(
        isReportDialogOpen = false,
        reportingTargetUser = null,
        reportingMessageId = null,
        snackbarMessage = msg,
      )
    }
  }

  // --- Games Engine ---
  fun launchGame(gameType: GameType) {
    val currentUserId = _uiState.value.currentUser.id
    val room = if (gameType == GameType.TIC_TAC_TOE && _uiState.value.activeGameRoom == null) {
      RealBackendRepository.createGameRoom(currentUserId, gameType, _uiState.value.gameTargetUser)
    } else {
      _uiState.value.activeGameRoom
    }
    _uiState.update {
      it.copy(
        activeGameType = gameType,
        activeGameRoom = room,
        activeChatUser = null,
        activeLiveRoom = null,
      )
    }
  }

  fun exitGame() {
    val room = _uiState.value.activeGameRoom
    val currentUserId = _uiState.value.currentUser.id
    if (room != null && room.gameType == GameType.TIC_TAC_TOE) {
      RealBackendRepository.leaveGameRoom(room.roomId, currentUserId)
    }
    _uiState.update { it.copy(activeGameType = null, activeGameRoom = null) }
  }

  fun sendGameReaction(emoji: String) {
    _uiState.update { it.copy(snackbarMessage = "Game reaction sent: $emoji") }
  }

  // --- Profile & Anime Avatars ---
  fun updateAvatar(avatar: AnimeAvatar) {
    val current = _uiState.value.currentUser
    val updated = current.copy(
      avatarUrl = avatar.avatarUrl,
      animeAvatarCategory = avatar.series,
      profilePfpId = avatar.id,
      profilePfpName = avatar.name,
      profilePfpSeries = avatar.series,
    )
    RealBackendRepository.updateUserProfile(
      userId = current.id,
      username = current.username,
      bio = current.bio,
      avatar = avatar,
      privacySettings = current.privacySettings,
    )
    viewModelScope.launch {
      FirebaseBackendService.saveUserProfile(updated)
    }
    _uiState.update { state ->
      state.copy(
        currentUser = updated,
        snackbarMessage = "Profile picture updated to ${avatar.name} (${avatar.series})! ✨",
      )
    }
  }

  fun updateProfileDetails(username: String, bio: String, avatar: AnimeAvatar) {
    val current = _uiState.value.currentUser
    val cleanUsername = if (username.startsWith("@")) username else "@$username"
    val updated = current.copy(
      username = cleanUsername,
      bio = bio,
      avatarUrl = avatar.avatarUrl,
      animeAvatarCategory = avatar.category,
    )
    RealBackendRepository.updateUserProfile(
      userId = current.id,
      username = cleanUsername,
      bio = bio,
      avatar = avatar,
      privacySettings = current.privacySettings,
    )
    _uiState.update { state ->
      state.copy(
        currentUser = updated,
        snackbarMessage = "Profile updated successfully! ✨",
      )
    }
  }

  fun updateUserProfileReal(
    displayName: String,
    username: String,
    bio: String,
    country: String,
    avatarUrl: String,
    onResult: (Result<User>) -> Unit = {},
  ) {
    val current = _uiState.value.currentUser
    val token = sessionManager?.getStoredToken()
    viewModelScope.launch {
      val result = RealBackendRepository.updateUserProfileReal(
        userId = current.id,
        sessionToken = token,
        displayName = displayName,
        username = username,
        bio = bio,
        country = country,
        avatarUrl = avatarUrl,
      )
      if (result.isSuccess) {
        val updatedUser = result.getOrThrow()
        _uiState.update { state ->
          state.copy(
            currentUser = updatedUser,
            snackbarMessage = "Profile updated successfully! ✨",
          )
        }
      }
      onResult(result)
    }
  }

  // --- Real User Search (Part 2 PRD Section 9) ---
  fun setUserSearchDialogOpen(isOpen: Boolean) {
    _uiState.update {
      it.copy(
        isUserSearchDialogOpen = isOpen,
        userSearchQuery = if (!isOpen) "" else it.userSearchQuery,
        userSearchResults = if (!isOpen) emptyList() else it.userSearchResults,
      )
    }
  }

  fun searchUsers(query: String) {
    _uiState.update { it.copy(userSearchQuery = query, isUserSearching = query.isNotBlank()) }
    if (query.isBlank()) {
      _uiState.update { it.copy(userSearchResults = emptyList(), isUserSearching = false) }
      return
    }
    viewModelScope.launch {
      val token = sessionManager?.getStoredToken()
      val results = RealBackendRepository.searchRegisteredUsers(query, token)
      _uiState.update { it.copy(userSearchResults = results, isUserSearching = false) }
    }
  }

  fun updatePrivacySettings(privacy: PrivacySettings) {
    val current = _uiState.value.currentUser
    val updated = current.copy(privacySettings = privacy)
    RealBackendRepository.registerAccount(updated)
    _uiState.update {
      it.copy(
        currentUser = updated,
        privacySettings = privacy,
        snackbarMessage = "Privacy settings updated",
      )
    }
  }

  fun selectUserDetail(user: User?) {
    _uiState.update { it.copy(selectedUserDetail = user) }
  }

  fun waveToUser(user: User) {
    _uiState.update {
      it.copy(
        snackbarMessage = "Waved to ${user.name}! 👋",
        selectedUserDetail = null,
      )
    }
  }

  fun setEcoDialogOpen(isOpen: Boolean) {
    _uiState.update { it.copy(isEcoDialogOpen = isOpen) }
  }

  fun setNotificationsSheetOpen(isOpen: Boolean) {
    _uiState.update { it.copy(isNotificationsSheetOpen = isOpen) }
  }

  fun clearNotifications() {
    _uiState.update { state ->
      state.copy(notifications = state.notifications.map { it.copy(isUnread = false) })
    }
  }

  fun toggleTheme(isDark: Boolean) {
    sessionManager?.saveThemePreference(isDark)
    _uiState.update { it.copy(isDarkTheme = isDark) }
  }

  fun sendSnackBar(message: String) {
    _uiState.update { it.copy(snackbarMessage = message) }
  }

  fun dismissSnackbar() {
    _uiState.update { it.copy(snackbarMessage = null) }
  }

  // ==========================================
  // 📞 Voice Calling Engine (PRD Section 8)
  // ==========================================
  private var callTimerJob: Job? = null

  fun startVoiceCall(remoteUser: User) {
    val currentUserId = _uiState.value.currentUser.id
    val (session, message) = RealBackendRepository.startVoiceCall(currentUserId, remoteUser.id)
    if (session != null) {
      _uiState.update { it.copy(activeVoiceCall = session, snackbarMessage = message) }
      // Simulate remote connection for mutual verified contact
      viewModelScope.launch {
        delay(2500)
        _uiState.update { state ->
          val call = state.activeVoiceCall ?: return@update state
          if (call.status == CallStatus.OUTGOING_RINGING) {
            val connectedCall = call.copy(status = CallStatus.CONNECTED)
            startCallTimer(connectedCall.callId)
            state.copy(activeVoiceCall = connectedCall)
          } else state
        }
      }
    } else {
      _uiState.update { it.copy(snackbarMessage = message) }
    }
  }

  fun acceptVoiceCall() {
    val call = _uiState.value.activeVoiceCall ?: return
    val updated = RealBackendRepository.acceptVoiceCall(call.callId)
    _uiState.update { it.copy(activeVoiceCall = updated ?: call.copy(status = CallStatus.CONNECTED)) }
    startCallTimer(call.callId)
  }

  fun declineVoiceCall() {
    val call = _uiState.value.activeVoiceCall ?: return
    RealBackendRepository.declineVoiceCall(call.callId)
    callTimerJob?.cancel()
    _uiState.update {
      it.copy(
        activeVoiceCall = call.copy(status = CallStatus.DECLINED),
        snackbarMessage = "Call declined.",
      )
    }
    viewModelScope.launch {
      delay(1200)
      _uiState.update { it.copy(activeVoiceCall = null) }
    }
  }

  fun endVoiceCall() {
    val call = _uiState.value.activeVoiceCall ?: return
    RealBackendRepository.endVoiceCall(call.callId)
    callTimerJob?.cancel()
    _uiState.update {
      it.copy(
        activeVoiceCall = call.copy(status = CallStatus.ENDED),
        snackbarMessage = "Call ended (${call.durationSeconds}s).",
      )
    }
    viewModelScope.launch {
      delay(800)
      _uiState.update { it.copy(activeVoiceCall = null) }
    }
  }

  fun toggleCallMute() {
    val call = _uiState.value.activeVoiceCall ?: return
    val isMuted = RealBackendRepository.toggleMuteCall(call.callId)
    _uiState.update {
      it.copy(activeVoiceCall = call.copy(isMuted = isMuted))
    }
  }

  fun toggleCallSpeaker() {
    val call = _uiState.value.activeVoiceCall ?: return
    val isSpeaker = RealBackendRepository.toggleSpeakerCall(call.callId)
    _uiState.update {
      it.copy(activeVoiceCall = call.copy(isSpeakerOn = isSpeaker))
    }
  }

  private fun startCallTimer(callId: String) {
    callTimerJob?.cancel()
    callTimerJob = viewModelScope.launch {
      while (true) {
        delay(1000)
        _uiState.update { state ->
          val currentCall = state.activeVoiceCall ?: return@update state
          if (currentCall.callId == callId && currentCall.status == CallStatus.CONNECTED) {
            RealBackendRepository.tickCallDuration(callId)
            state.copy(activeVoiceCall = currentCall.copy(durationSeconds = currentCall.durationSeconds + 1))
          } else {
            state
          }
        }
      }
    }
  }

  // ==========================================
  // 🎌 100 Anime Avatar Gallery (PRD Anime Avatars)
  // ==========================================
  fun openAvatarGallery() {
    _uiState.update { it.copy(isAvatarGalleryOpen = true) }
  }

  fun closeAvatarGallery() {
    _uiState.update { it.copy(isAvatarGalleryOpen = false) }
  }

  fun selectAvatarFromGallery(avatar: AnimeAvatar) {
    updateAvatar(avatar)
    _uiState.update {
      it.copy(
        isAvatarGalleryOpen = false,
        snackbarMessage = "Updated profile picture to ${avatar.name} 🎌",
      )
    }
  }

  // ==========================================
  // 🎮 6-Digit Game Rooms & Lobby (PRD Sections 9-13)
  // ==========================================
  fun openCreateGameDialog(targetUser: User? = null) {
    _uiState.update {
      it.copy(
        isCreateGameDialogOpen = true,
        gameTargetUser = targetUser,
      )
    }
  }

  fun closeCreateGameDialog() {
    _uiState.update {
      it.copy(
        isCreateGameDialogOpen = false,
        gameTargetUser = null,
      )
    }
  }

  fun openJoinGameDialog() {
    _uiState.update { it.copy(isJoinGameDialogOpen = true) }
  }

  fun closeJoinGameDialog() {
    _uiState.update { it.copy(isJoinGameDialogOpen = false) }
  }

  fun createGameRoom(gameType: GameType, targetUser: User? = null) {
    val currentUserId = _uiState.value.currentUser.id
    val room = RealBackendRepository.createGameRoom(currentUserId, gameType, targetUser)
    _uiState.update {
      it.copy(
        activeGameRoom = room,
        isGameLobbyOpen = true,
        isCreateGameDialogOpen = false,
        snackbarMessage = "Game room created with PIN ${room.roomCode}!",
      )
    }

    // If target friend was selected, simulate friend auto-joining the lobby
    if (targetUser != null) {
      viewModelScope.launch {
        delay(2000)
        val (joinedRoom, _) = RealBackendRepository.joinGameRoom(targetUser.id, room.roomCode)
        if (joinedRoom != null) {
          _uiState.update { state ->
            if (state.activeGameRoom?.roomId == room.roomId) {
              state.copy(activeGameRoom = joinedRoom)
            } else state
          }
        }
      }
    }
  }

  fun joinGameRoomWithCode(code: String) {
    val currentUserId = _uiState.value.currentUser.id
    val (room, message) = RealBackendRepository.joinGameRoom(currentUserId, code)
    if (room != null) {
      _uiState.update {
        it.copy(
          activeGameRoom = room,
          isGameLobbyOpen = true,
          isJoinGameDialogOpen = false,
          snackbarMessage = message,
        )
      }
    } else {
      _uiState.update {
        it.copy(snackbarMessage = message)
      }
    }
  }

  fun startGameFromLobby() {
    val room = _uiState.value.activeGameRoom ?: return
    val currentUserId = _uiState.value.currentUser.id
    val (startedRoom, message) = RealBackendRepository.startGameRoom(room.roomId, currentUserId)
    if (startedRoom != null) {
      _uiState.update {
        it.copy(
          activeGameRoom = startedRoom,
          isGameLobbyOpen = false,
          activeGameType = startedRoom.gameType,
          snackbarMessage = message,
        )
      }
    } else {
      _uiState.update { it.copy(snackbarMessage = message) }
    }
  }

  fun exitGameLobby() {
    val room = _uiState.value.activeGameRoom
    if (room != null) {
      RealBackendRepository.leaveGameRoom(room.roomId, _uiState.value.currentUser.id)
    }
    _uiState.update {
      it.copy(
        activeGameRoom = null,
        isGameLobbyOpen = false,
      )
    }
  }

  // ==========================================
  // 💌 Real Friend Request Link & Token System (PRD Section 1 - 23)
  // ==========================================
  fun handleFriendInviteToken(rawToken: String) {
    val cleanToken = rawToken.trim()
      .removePrefix("olive://friend-request/")
      .removePrefix("olive://friend/")
      .substringAfterLast("/friend-request/")
      .trim()

    if (cleanToken.isBlank()) return

    viewModelScope.launch {
      val isLogged = _uiState.value.isLoggedIn
      if (!isLogged) {
        sessionManager?.savePendingFriendInviteToken(cleanToken)
        val infoRes = com.example.data.api.ExternalSmsAuthRepository.getFriendInviteInfo(cleanToken)
        val senderName = infoRes.getOrNull()?.sender?.displayName ?: "A friend"
        _uiState.update {
          it.copy(
            pendingInviteSenderName = senderName,
            snackbarMessage = "$senderName sent you a friend request on OLIVE! Log in to accept. 💚",
          )
        }
      } else {
        fetchAndShowFriendInvite(cleanToken)
      }
    }
  }

  fun checkPendingInviteAfterAuth() {
    val pendingToken = sessionManager?.getPendingFriendInviteToken()
    if (!pendingToken.isNullOrBlank() && _uiState.value.isLoggedIn) {
      viewModelScope.launch {
        fetchAndShowFriendInvite(pendingToken)
      }
    }
  }

  fun checkPendingInviteWhenLoggedOut() {
    val pendingToken = sessionManager?.getPendingFriendInviteToken()
    if (!pendingToken.isNullOrBlank()) {
      viewModelScope.launch {
        val infoRes = com.example.data.api.ExternalSmsAuthRepository.getFriendInviteInfo(pendingToken)
        val senderName = infoRes.getOrNull()?.sender?.displayName ?: "A friend"
        _uiState.update {
          it.copy(
            pendingInviteSenderName = senderName,
          )
        }
      }
    }
  }

  private suspend fun fetchAndShowFriendInvite(token: String) {
    val sessionToken = getSessionToken()
    val res = com.example.data.api.ExternalSmsAuthRepository.getFriendInviteInfo(token, sessionToken)
    if (res.isSuccess) {
      val dto = res.getOrNull()
      if (dto != null && dto.sender != null) {
        val senderUser = dto.sender.toUser()
        _uiState.update {
          it.copy(
            incomingFriendInvite = FriendInviteDetails(
              token = token,
              status = dto.status ?: "PENDING",
              isExpired = dto.isExpired,
              isAlreadyFriends = dto.isAlreadyFriends,
              isOwner = dto.isOwner,
              relationshipStatus = dto.relationshipStatus,
              sender = senderUser,
              createdAt = dto.createdAt,
              expiresAt = dto.expiresAt,
              notFound = dto.notFound ?: false,
            ),
            inviteErrorMessage = null,
            inviteAcceptSuccessMessage = null,
          )
        }
        return
      }
    }

    _uiState.update {
      it.copy(
        incomingFriendInvite = FriendInviteDetails(
          token = token,
          sender = User(id = "", name = "Friend", avatarUrl = ""),
          notFound = true,
          isExpired = true,
          errorMessage = "This OLIVE invitation is invalid or has expired.",
        ),
        inviteErrorMessage = "This OLIVE invitation is invalid or has expired.",
      )
    }
  }

  fun acceptFriendInvite(token: String) {
    val sessionToken = getSessionToken()
    if (sessionToken.isNullOrBlank()) {
      _uiState.update {
        it.copy(
          inviteErrorMessage = "Please log in to accept this friend request."
        )
      }
      return
    }
    _uiState.update { it.copy(isAcceptingFriendInvite = true, inviteErrorMessage = null) }
    viewModelScope.launch {
      val result = com.example.data.api.ExternalSmsAuthRepository.acceptFriendInvite(sessionToken, token)
      if (result.isSuccess) {
        val actionRes = result.getOrNull()
        val senderName = _uiState.value.incomingFriendInvite?.sender?.name ?: "Friend"
        val successMsg = actionRes?.message ?: "Friend Added Successfully 💚\nYou and $senderName are now friends."
        _uiState.update { state ->
          val sender = state.incomingFriendInvite?.sender
          val updatedFriends = if (sender != null && !state.friends.any { it.id == sender.id }) {
            state.friends + sender
          } else {
            state.friends
          }
          state.copy(
            isAcceptingFriendInvite = false,
            friends = updatedFriends,
            inviteAcceptSuccessMessage = successMsg,
            snackbarMessage = successMsg,
            incomingFriendInvite = state.incomingFriendInvite?.copy(
              status = "ACCEPTED",
              isAlreadyFriends = true,
            ),
          )
        }
        sessionManager?.clearPendingFriendInviteToken()
        val currentUserId = _uiState.value.currentUser.id
        if (currentUserId.isNotBlank()) {
          refreshUserData(currentUserId)
        }
      } else {
        val errMsg = result.exceptionOrNull()?.message ?: "Couldn't accept friend request. Please try again."
        _uiState.update {
          it.copy(
            isAcceptingFriendInvite = false,
            inviteErrorMessage = errMsg,
          )
        }
      }
    }
  }

  fun declineFriendInvite(token: String) {
    val sessionToken = getSessionToken()
    if (sessionToken.isNullOrBlank()) {
      sessionManager?.clearPendingFriendInviteToken()
      _uiState.update { it.copy(incomingFriendInvite = null) }
      return
    }
    viewModelScope.launch {
      com.example.data.api.ExternalSmsAuthRepository.declineFriendInvite(sessionToken, token)
      sessionManager?.clearPendingFriendInviteToken()
      _uiState.update {
        it.copy(
          incomingFriendInvite = null,
          snackbarMessage = "Friend request declined.",
        )
      }
    }
  }

  fun dismissFriendInviteDialog() {
    _uiState.update {
      it.copy(
        incomingFriendInvite = null,
        inviteAcceptSuccessMessage = null,
        inviteErrorMessage = null,
      )
    }
  }

  // ==========================================
  // 💌 Invite Friends & Refresh (PRD Sections 5 & 6)
  // ==========================================
  fun openInviteFriendsDialog(targetUser: User? = null) {
    _uiState.update { it.copy(isInviteFriendsDialogOpen = true, targetUserForInviteShare = targetUser) }
  }

  fun closeInviteFriendsDialog() {
    _uiState.update { it.copy(isInviteFriendsDialogOpen = false, targetUserForInviteShare = null) }
  }

  fun refreshContacts() {
    val currentUserId = _uiState.value.currentUser.id
    refreshUserData(currentUserId)
    _uiState.update {
      it.copy(
        snackbarMessage = "Contacts synced with verified accounts. 🔄",
      )
    }
  }

  // ==========================================
  // 🌟 OLIVE AI Studio (All 9 Gemini & Lyria Features)
  // ==========================================
  fun openAiStudio() {
    _uiState.update { it.copy(isAiStudioOpen = true) }
  }

  fun closeAiStudio() {
    _uiState.update { it.copy(isAiStudioOpen = false) }
  }
}
