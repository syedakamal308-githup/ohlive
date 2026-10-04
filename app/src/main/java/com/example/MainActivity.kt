package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.SessionManager
import com.example.model.GameType
import com.example.model.MessageType
import com.example.model.CallType
import com.example.ui.OliveUiState
import com.example.ui.OliveViewModel
import com.example.ui.components.AnimeAvatarGalleryDialog
import com.example.ui.components.CreateGameSelectionDialog
import com.example.ui.components.CreateRoomDialog
import com.example.ui.components.EcoDialog
import com.example.ui.components.FriendRequestDialog
import com.example.ui.components.GameLobbyDialog
import com.example.ui.components.InviteFriendsDialog
import com.example.ui.components.JoinGameCodeDialog
import com.example.ui.components.JoinRoomDialog
import com.example.ui.components.MyQrCodeDialog
import com.example.ui.components.NotificationsBottomSheet
import com.example.ui.components.OliveBottomNav
import com.example.ui.components.OliveTab
import com.example.ui.components.OliveTopAppBar
import com.example.ui.components.QrScannerDialog
import com.example.ui.components.RoomQrCodeDialog
import com.example.ui.components.UserDetailDialog
import com.example.ui.components.UserSearchDialog
import com.example.ui.components.VoiceCallOverlay
import com.example.ui.screens.CallHistoryDialog
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.ConversationDetailView
import com.example.ui.screens.FriendsScreen
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.IncomingCallScreen
import com.example.ui.screens.LiveRoomScreen
import com.example.ui.screens.LoginAndAuthScreen
import com.example.ui.screens.PlayableChessGame
import com.example.ui.screens.PlayableLudoGame
import com.example.ui.screens.PlayableSnakeGame
import com.example.ui.screens.RealLudoScreen
import com.example.ui.screens.RealTicTacToeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RoomsScreen
import com.example.ui.screens.VideoCallScreen
import com.example.ui.screens.VoiceCallScreen
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import com.example.companion.OliveCompanionManager
import com.example.companion.OliveCompanionOverlay
import com.example.ui.components.OliveBubbleBackground
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NaturalBackground

class MainActivity : ComponentActivity() {
  private val viewModel: OliveViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = androidx.activity.SystemBarStyle.dark(
        android.graphics.Color.parseColor("#17210F")
      ),
      navigationBarStyle = androidx.activity.SystemBarStyle.dark(
        android.graphics.Color.parseColor("#17210F")
      ),
    )
    com.example.data.api.BackendConfig.init(applicationContext)
    com.example.data.FirebaseBackendService.initialize(applicationContext)
    viewModel.initializeSession(SessionManager(this))
    handleIncomingIntent(intent)
    setContent {
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()
      val companionManager = remember { com.example.companion.OliveCompanionManager.getInstance() }

      MyApplicationTheme(darkTheme = uiState.isDarkTheme) {
        val isDark = uiState.isDarkTheme
        androidx.compose.runtime.SideEffect {
          val window = this@MainActivity.window
          val insetsController = androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)
          insetsController.isAppearanceLightStatusBars = !isDark
          insetsController.isAppearanceLightNavigationBars = !isDark
        }

        Box(
          modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
              awaitPointerEventScope {
                while (true) {
                  val event = awaitPointerEvent(PointerEventPass.Initial)
                  if (event.changes.any { it.pressed || it.previousPressed != it.pressed }) {
                    companionManager.recordUserActivity()
                  }
                }
              }
            },
        ) {
          OliveBubbleBackground(modifier = Modifier.fillMaxSize()) {
            OliveApp(
              uiState = uiState,
              viewModel = viewModel,
            )
          }

          // 🫒 OLIVE 3D COMPANION (PRD Section 1, 2, 16, 17: Persistent interactive mascot overlay)
          if (uiState.isLoggedIn &&
            uiState.activeCallSession == null &&
            uiState.incomingCallSession == null &&
            !(uiState.activeGameRoom != null && uiState.activeGameType != null)
          ) {
            OliveCompanionOverlay(
              manager = companionManager,
              onOpenAiStudio = { viewModel.openAiStudio() },
            )
          }
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    handleIncomingIntent(intent)
  }

  /**
   * Processes incoming friend request deep links & web app links (PRD Section 3 & 4).
   * Supports:
   * - olive://friend-request/<token>
   * - olive://join?id=<id> or olive://join/<id>
   * - olive://friend/<token>
   * - https://.../friend-request/<token>
   * - https://.../join?id=<id> or https://.../join/<id>
   */
  private fun handleIncomingIntent(intent: Intent?) {
    val uri = intent?.data ?: return
    android.util.Log.i("OLIVE_DEEP_LINK", "Incoming intent URI: $uri")
    val pathSegments = uri.pathSegments
    val token = when {
      !uri.getQueryParameter("id").isNullOrBlank() -> {
        uri.getQueryParameter("id")
      }
      !uri.getQueryParameter("token").isNullOrBlank() -> {
        uri.getQueryParameter("token")
      }
      !uri.getQueryParameter("code").isNullOrBlank() -> {
        uri.getQueryParameter("code")
      }
      uri.scheme.equals("olive", ignoreCase = true) &&
        (uri.host.equals("friend-request", ignoreCase = true) ||
         uri.host.equals("friend", ignoreCase = true) ||
         uri.host.equals("join", ignoreCase = true)) -> {
        pathSegments.firstOrNull() ?: uri.lastPathSegment
      }
      uri.path?.contains("/friend-request/", ignoreCase = true) == true -> {
        pathSegments.lastOrNull()
      }
      uri.path?.contains("/join", ignoreCase = true) == true -> {
        uri.getQueryParameter("id") ?: pathSegments.lastOrNull()
      }
      uri.path?.contains("/friend/", ignoreCase = true) == true -> {
        pathSegments.lastOrNull()
      }
      else -> null
    }
    if (!token.isNullOrBlank()) {
      viewModel.handleFriendInviteToken(token)
    }
  }
}

@Composable
fun OliveApp(
  uiState: OliveUiState,
  viewModel: OliveViewModel,
) {
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(uiState.snackbarMessage) {
    uiState.snackbarMessage?.let { msg ->
      snackbarHostState.showSnackbar(
        message = msg,
        duration = SnackbarDuration.Short,
      )
      viewModel.dismissSnackbar()
    }
  }

  // Strict Authentication Gate (PRD: Unauthenticated users CANNOT enter application)
  if (!uiState.isLoggedIn) {
    LoginAndAuthScreen(
      onLoginSuccess = { user, session -> viewModel.handleLoginSuccess(user, session) },
    )
  } else if (uiState.isAiStudioOpen) {
    // 🌟 Fullscreen OLIVE AI Studio (All 9 Gemini & Lyria Features)
    com.example.ui.screens.OliveAiStudioScreen(
      onBack = { viewModel.closeAiStudio() },
      onShareToChat = {
        viewModel.closeAiStudio()
        viewModel.selectTab(OliveTab.CHATS)
      },
    )
  } else if (uiState.activeLiveRoom != null) {
    // Fullscreen view when inside a live audio/discussion room
    LiveRoomScreen(
      room = uiState.activeLiveRoom,
      listenerUsers = uiState.onlineUsers,
      onLeaveRoom = { viewModel.leaveRoom() },
    )
  } else if (uiState.activeGameType != null) {
    // Fullscreen interactive games engine
    when (uiState.activeGameType) {
      GameType.SNAKE -> {
        PlayableSnakeGame(
          onBack = { viewModel.exitGame() },
          onSendGameReaction = { emoji -> viewModel.sendGameReaction(emoji) },
        )
      }
      GameType.CHESS -> {
        PlayableChessGame(
          onBack = { viewModel.exitGame() },
          opponentName = "Tatsuya",
          onSendReaction = { emoji -> viewModel.sendGameReaction(emoji) },
        )
      }
      GameType.LUDO_2P -> {
        RealLudoScreen(
          currentUserId = uiState.currentUser.id,
          activeGameRoom = uiState.activeGameRoom,
          isFourPlayer = false,
          onBack = { viewModel.exitGame() },
          onSendReaction = { emoji -> viewModel.sendGameReaction(emoji) },
        )
      }
      GameType.LUDO_4P -> {
        RealLudoScreen(
          currentUserId = uiState.currentUser.id,
          activeGameRoom = uiState.activeGameRoom,
          isFourPlayer = true,
          onBack = { viewModel.exitGame() },
          onSendReaction = { emoji -> viewModel.sendGameReaction(emoji) },
        )
      }
      GameType.TIC_TAC_TOE -> {
        RealTicTacToeScreen(
          currentUserId = uiState.currentUser.id,
          activeGameRoom = uiState.activeGameRoom,
          onBack = { viewModel.exitGame() },
          onSendReaction = { emoji -> viewModel.sendGameReaction(emoji) },
        )
      }
      else -> {
        PlayableSnakeGame(
          onBack = { viewModel.exitGame() },
          onSendGameReaction = { emoji -> viewModel.sendGameReaction(emoji) },
        )
      }
    }
  } else if (uiState.activeChatUser != null) {
    // Fullscreen 1-on-1 direct conversation with WhatsApp-style reactions & media
    val user = uiState.activeChatUser
    val messages = uiState.chats[user.id] ?: emptyList()
    ConversationDetailView(
      user = user,
      messages = messages,
      onSendMessage = { text -> viewModel.sendMessage(user, text) },
      onSendMedia = { type, text, mediaUrl ->
        viewModel.sendMediaMessage(user, type, text, mediaUrl)
      },
      onReactToMessage = { messageId, emoji ->
        viewModel.reactToMessage(user.id, messageId, emoji)
      },
      onVoiceCallClick = { viewModel.startCall(user, CallType.VOICE) },
      onVideoCallClick = { viewModel.startCall(user, CallType.VIDEO) },
      onAcceptGameInvite = { gameName ->
        when {
          gameName.contains("chess", ignoreCase = true) -> viewModel.launchGame(GameType.CHESS)
          gameName.contains("tic", ignoreCase = true) -> viewModel.launchGame(GameType.TIC_TAC_TOE)
          gameName.contains("snake", ignoreCase = true) -> viewModel.launchGame(GameType.SNAKE)
          gameName.contains("4p", ignoreCase = true) -> viewModel.launchGame(GameType.LUDO_4P)
          else -> viewModel.launchGame(GameType.LUDO_2P)
        }
      },
      onBackClick = { viewModel.closeChat() },
    )
  } else {
    // Standard dashboard layout with Natural Tones, TopAppBar, and BottomNav
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      containerColor = Color.Transparent,
      topBar = {
        OliveTopAppBar(
          hasUnreadNotifications = uiState.notifications.any { it.isUnread },
          onSettingsClick = { viewModel.selectTab(OliveTab.PROFILE) },
          onSearchClick = { viewModel.selectTab(OliveTab.FRIENDS) },
          onAiStudioClick = { viewModel.openAiStudio() },
          onEcoClick = { viewModel.setEcoDialogOpen(true) },
          onNotificationsClick = { viewModel.setNotificationsSheetOpen(true) },
        )
      },
      bottomBar = {
        OliveBottomNav(
          currentTab = uiState.currentTab,
          onTabSelected = { viewModel.selectTab(it) },
        )
      },
      snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        when (uiState.currentTab) {
          OliveTab.CHATS -> {
            ChatScreen(
              conversations = uiState.chatConversations,
              besties = uiState.friends,
              chats = uiState.chats,
              onOpenConversation = { viewModel.openChat(it) },
              onOpenCallHistory = { viewModel.openCallHistory() },
            )
          }

          OliveTab.FRIENDS -> {
            val context = LocalContext.current
            FriendsScreen(
              friends = uiState.friends,
              currentUser = uiState.currentUser,
              registeredAccounts = uiState.registeredAccounts,
              closeFriends = uiState.closeFriends,
              besties = uiState.besties,
              pendingContacts = uiState.pendingContacts,
              pendingRequests = uiState.pendingRequests,
              sentPendingRequests = uiState.sentPendingRequests,
              onOliveContacts = uiState.onOliveContacts,
              inviteContacts = uiState.inviteContacts,
              isDiscoveringContacts = uiState.isDiscoveringContacts,
              contactsDiscoveryError = uiState.contactsDiscoveryError,
              isContactsPermissionGranted = uiState.isContactsPermissionGranted,
              onToggleContactsPermission = { viewModel.setContactsPermission(it) },
              onDiscoverContacts = { viewModel.discoverContacts(context) },
              onSendFriendRequest = { user -> viewModel.sendFriendRequestToUser(user, context) },
              onCancelSentFriendRequest = { user -> viewModel.cancelSentFriendRequest(user, context) },
              onInviteContact = { contact -> viewModel.inviteContact(context, contact) },
              onChatWithFriend = { viewModel.openChat(it) },
              onChallengeFriend = { user -> viewModel.openCreateGameDialog(user) },
              onVoiceCallFriend = { user -> viewModel.startCall(user, CallType.VOICE) },
              onPlayGameFriend = { user -> viewModel.openCreateGameDialog(user) },
              onInviteFriendsClick = { viewModel.openGeneralInvite(context) },
              onRefreshContactsClick = { viewModel.discoverContacts(context, isManualRefresh = true) },
              onAcceptRequest = { viewModel.acceptFriendRequest(it, context) },
              onRejectRequest = { viewModel.rejectFriendRequest(it, context) },
              onRemoveFriend = { viewModel.removeFriend(it, context) },
              onUpdateRelationshipLevel = { user, level ->
                viewModel.updateRelationshipLevel(user, level)
              },
              onBlockUser = { viewModel.blockUser(it, context) },
              onOpenMyQr = { viewModel.openMyQrCode() },
              onOpenScanner = { viewModel.openQrScanner() },
              onAddFriendSubmit = { viewModel.addContactByPhone(it) },
              onViewUserProfile = { user -> viewModel.selectUserDetail(user) },
              userSearchResults = uiState.userSearchResults,
              isUserSearching = uiState.isUserSearching,
              onSearchUsersQuery = { viewModel.searchUsers(it) },
            )
          }

          OliveTab.ROOMS -> {
            RoomsScreen(
              rooms = uiState.rooms,
              onRoomClick = { viewModel.openRoom(it) },
              onCreateRoomClick = { viewModel.setCreateRoomDialogOpen(true) },
              onJoinRoomClick = { viewModel.setJoinRoomDialogOpen(true) },
              onShowRoomQr = { room -> viewModel.openRoomQr(room) },
            )
          }

          OliveTab.GAMES -> {
            GamesScreen(
              onLaunchGame = { gameType -> viewModel.launchGame(gameType) },
              onInviteFriendToGame = { gameType ->
                viewModel.selectTab(OliveTab.CHATS)
              },
              onCreateRoomWithCode = { viewModel.openCreateGameDialog(null) },
              onJoinWithCode = { viewModel.openJoinGameDialog() },
            )
          }

          OliveTab.PROFILE -> {
            ProfileScreen(
              user = uiState.currentUser,
              privacySettings = uiState.privacySettings,
              isDarkTheme = uiState.isDarkTheme,
              onToggleTheme = { viewModel.toggleTheme(it) },
              onUpdateAvatar = { avatar -> viewModel.updateAvatar(avatar) },
              onUpdatePrivacy = { privacy -> viewModel.updatePrivacySettings(privacy) },
              onOpenMyQrCode = { viewModel.openMyQrCode() },
              onLogout = { viewModel.logout() },
              registeredAccounts = uiState.registeredAccounts,
              blockedUsers = uiState.blockedUsers,
              onSwitchAccount = { viewModel.switchAccount(it) },
              onUnblockUser = { viewModel.unblockUser(it) },
              onDeleteAccount = { viewModel.deleteAccount() },
              onUpdateProfileReal = { name, username, bio, country, avatarUrl, callback ->
                viewModel.updateUserProfileReal(name, username, bio, country, avatarUrl, callback)
              },
              sessionToken = viewModel.getSessionToken(),
              onOpenUserSearch = { viewModel.setUserSearchDialogOpen(true) },
              onOpenAiStudio = { viewModel.openAiStudio() },
            )
          }
        }
      }
    }
  }

  // Dialogs & Overlays
  if (uiState.isCreateRoomDialogOpen) {
    CreateRoomDialog(
      onDismiss = { viewModel.setCreateRoomDialogOpen(false) },
      onCreateRoom = { newRoom -> viewModel.createRoom(newRoom) },
    )
  }

  if (uiState.isJoinRoomDialogOpen) {
    JoinRoomDialog(
      onDismiss = { viewModel.setJoinRoomDialogOpen(false) },
      onJoinWithCode = { code -> viewModel.joinRoomWithCode(code) },
      onScanQrCode = {
        viewModel.setJoinRoomDialogOpen(false)
        viewModel.openQrScanner()
      },
    )
  }

  if (uiState.isQrScannerOpen) {
    QrScannerDialog(
      onDismiss = { viewModel.closeQrScanner() },
      onScanResult = { result -> viewModel.handleQrScanResult(result) },
    )
  }

  if (uiState.isMyQrCodeOpen) {
    MyQrCodeDialog(
      user = uiState.currentUser,
      onDismiss = { viewModel.closeMyQrCode() },
    )
  }

  uiState.activeRoomForQr?.let { room ->
    RoomQrCodeDialog(
      room = room,
      onDismiss = { viewModel.closeRoomQr() },
      onRegenerateCode = { viewModel.regenerateRoomCode(room) },
      onToggleDisableCode = { viewModel.toggleRoomCodeDisable(room) },
      onCopyCode = {
        // Handled in dialog
      },
    )
  }

  if (uiState.isEcoDialogOpen) {
    EcoDialog(
      onDismiss = { viewModel.setEcoDialogOpen(false) },
    )
  }

  if (uiState.isNotificationsSheetOpen) {
    NotificationsBottomSheet(
      notifications = uiState.notifications,
      onDismiss = { viewModel.setNotificationsSheetOpen(false) },
      onClearAll = { viewModel.clearNotifications() },
    )
  }

  uiState.selectedUserDetail?.let { user ->
    val context = LocalContext.current
    val isFriend = uiState.friends.any { it.id == user.id }
    val isCloseFriend = uiState.closeFriends.any { it.id == user.id }
    val isBestie = uiState.besties.any { it.id == user.id }
    val hasPendingIncoming = uiState.pendingRequests.any { it.id == user.id }
    val hasSentPending = uiState.sentPendingRequests.any { it.id == user.id }

    UserDetailDialog(
      user = user,
      isFriend = isFriend,
      isCloseFriend = isCloseFriend,
      isBestie = isBestie,
      hasPendingIncoming = hasPendingIncoming,
      hasSentPending = hasSentPending,
      onDismiss = { viewModel.selectUserDetail(null) },
      onStartChat = { viewModel.openChat(it) },
      onWave = { viewModel.waveToUser(it) },
      onVoiceCall = { viewModel.startCall(it, CallType.VOICE) },
      onPlayGame = { viewModel.openCreateGameDialog(it) },
      onSendFriendRequest = { viewModel.sendFriendRequestToUser(it, context) },
      onAcceptRequest = { viewModel.acceptFriendRequest(it, context) },
      onDeclineRequest = { viewModel.rejectFriendRequest(it, context) },
      onRemoveFriend = { viewModel.removeFriend(it, context) },
      onUpdateRelationship = { targetUser, level -> viewModel.updateRelationshipLevel(targetUser, level) },
      onBlock = { viewModel.blockUser(it, context) },
      onShareFriendInvite = { targetUser -> viewModel.openInviteFriendsDialog(targetUser) },
    )
  }

  // Registered User Search Dialog (PRD Part 2)
  if (uiState.isUserSearchDialogOpen) {
    UserSearchDialog(
      searchResults = uiState.userSearchResults,
      isSearching = uiState.isUserSearching,
      onSearchQueryChange = { viewModel.searchUsers(it) },
      onDismiss = { viewModel.setUserSearchDialogOpen(false) },
      onSelectUser = { user ->
        viewModel.setUserSearchDialogOpen(false)
        viewModel.selectUserDetail(user)
      },
      onStartChatWithUser = { user ->
        viewModel.setUserSearchDialogOpen(false)
        viewModel.openChat(user)
      },
    )
  }

  // Real Incoming Call Fullscreen Screen (PRD Part 6 Section 4)
  uiState.incomingCallSession?.let { incomingSession ->
    IncomingCallScreen(
      session = incomingSession,
      onAccept = { viewModel.acceptIncomingCall() },
      onDecline = { viewModel.rejectIncomingCall() },
    )
  }

  // Real Active Voice / Video Call Screen (PRD Part 6 Section 2 & 3)
  uiState.activeCallSession?.let { activeSession ->
    if (activeSession.type == CallType.VIDEO) {
      VideoCallScreen(
        session = activeSession,
        currentUserAvatarUrl = uiState.currentUser.avatarUrl,
        onEndCall = { durationSec -> viewModel.endActiveCall(durationSec) },
      )
    } else {
      VoiceCallScreen(
        session = activeSession,
        onEndCall = { durationSec -> viewModel.endActiveCall(durationSec) },
      )
    }
  }

  // Call History Dialog (PRD Part 6 Section 9)
  if (uiState.isCallHistoryOpen) {
    CallHistoryDialog(
      history = uiState.callHistory,
      onDismiss = { viewModel.closeCallHistory() },
      onCallback = { user, type ->
        viewModel.closeCallHistory()
        viewModel.startCall(user, type)
      },
    )
  }

  // Active Voice Call Legacy Overlay fallback
  uiState.activeVoiceCall?.let { callSession ->
    VoiceCallOverlay(
      callSession = callSession,
      onAccept = { viewModel.acceptVoiceCall() },
      onDecline = { viewModel.declineVoiceCall() },
      onEndCall = { viewModel.endVoiceCall() },
      onToggleMute = { viewModel.toggleCallMute() },
      onToggleSpeaker = { viewModel.toggleCallSpeaker() },
    )
  }

  // 100 Anime Character Avatar Gallery Modal (PRD Anime Avatar Gallery)
  if (uiState.isAvatarGalleryOpen) {
    AnimeAvatarGalleryDialog(
      currentAvatar = null,
      onDismiss = { viewModel.closeAvatarGallery() },
      onAvatarSelected = { avatar ->
        viewModel.updateAvatar(avatar)
        viewModel.closeAvatarGallery()
      },
    )
  }

  // Create Game Room Dialog (PRD Section 11 - 6-Digit Temporary PIN Code)
  if (uiState.isCreateGameDialogOpen) {
    CreateGameSelectionDialog(
      targetFriend = uiState.gameTargetUser,
      onDismiss = { viewModel.closeCreateGameDialog() },
      onSelectGame = { gameType ->
        viewModel.createGameRoom(gameType, uiState.gameTargetUser)
      },
    )
  }

  // Join Game Room with 6-Digit Code (PRD Section 11 & 12)
  if (uiState.isJoinGameDialogOpen) {
    JoinGameCodeDialog(
      onDismiss = { viewModel.closeJoinGameDialog() },
      onJoinWithCode = { code -> viewModel.joinGameRoomWithCode(code) },
    )
  }

  // Interactive Game Room Lobby with 6-Digit Code & Expiration Countdown
  uiState.activeGameRoom?.let { room ->
    if (uiState.isGameLobbyOpen) {
      GameLobbyDialog(
        gameRoom = room,
        currentUserId = uiState.currentUser.id,
        onDismiss = { viewModel.exitGameLobby() },
        onStartGame = { viewModel.startGameFromLobby() },
      )
    }
  }

  // Invite Friends Modal (PRD Section 1, 10, 11, 12 - Real Link / WhatsApp / SMS / Native Share)
  if (uiState.isInviteFriendsDialogOpen) {
    InviteFriendsDialog(
      currentUser = uiState.currentUser,
      sessionToken = viewModel.getSessionToken() ?: "",
      targetUserId = uiState.targetUserForInviteShare?.id,
      targetPhoneNumber = uiState.targetUserForInviteShare?.phone,
      onDismiss = { viewModel.closeInviteFriendsDialog() },
    )
  }

  // Real Friend Request Link & Token Dialog (PRD Section 5, 6, 14, 15, 16, 17, 18, 19)
  uiState.incomingFriendInvite?.let { inviteDetails ->
    FriendRequestDialog(
      inviteDetails = inviteDetails,
      isAccepting = uiState.isAcceptingFriendInvite,
      successMessage = uiState.inviteAcceptSuccessMessage,
      errorMessage = uiState.inviteErrorMessage,
      onAccept = { token -> viewModel.acceptFriendInvite(token) },
      onDecline = { token -> viewModel.declineFriendInvite(token) },
      onOpenChat = { targetUser ->
        viewModel.dismissFriendInviteDialog()
        viewModel.openChat(targetUser)
      },
      onEnterFriendCode = {
        viewModel.dismissFriendInviteDialog()
        viewModel.selectTab(OliveTab.FRIENDS)
      },
      onDismiss = { viewModel.dismissFriendInviteDialog() },
    )
  }
}
