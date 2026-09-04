package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.OliveUiState
import com.example.ui.OliveViewModel
import com.example.ui.components.CreateRoomDialog
import com.example.ui.components.EcoDialog
import com.example.ui.components.JoinRoomDialog
import com.example.ui.components.NotificationsBottomSheet
import com.example.ui.components.OliveBottomNav
import com.example.ui.components.OliveTab
import com.example.ui.components.OliveTopAppBar
import com.example.ui.components.UserDetailDialog
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.ConversationDetailView
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveRoomScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RoomsScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OliveBackground

class MainActivity : ComponentActivity() {
  private val viewModel: OliveViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()
      MyApplicationTheme(darkTheme = uiState.isDarkTheme) {
        OliveApp(
          uiState = uiState,
          viewModel = viewModel,
        )
      }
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

  // Fullscreen view when inside a live room
  if (uiState.activeLiveRoom != null) {
    LiveRoomScreen(
      room = uiState.activeLiveRoom,
      listenerUsers = uiState.onlineUsers,
      onLeaveRoom = { viewModel.leaveRoom() },
    )
  } else if (uiState.activeChatUser != null) {
    // Fullscreen 1-on-1 direct conversation
    val user = uiState.activeChatUser
    val messages = uiState.chats[user.id] ?: emptyList()
    ConversationDetailView(
      user = user,
      messages = messages,
      onSendMessage = { text -> viewModel.sendMessage(user, text) },
      onBackClick = { viewModel.closeChat() },
    )
  } else {
    // Standard dashboard layout with TopAppBar and BottomNav
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      containerColor = OliveBackground,
      topBar = {
        OliveTopAppBar(
          hasUnreadNotifications = uiState.notifications.any { it.isUnread },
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
          OliveTab.HOME -> {
            HomeScreen(
              onlineUsers = uiState.onlineUsers,
              besties = uiState.besties,
              popularRooms = uiState.rooms,
              onDiscoverPeopleClick = { viewModel.selectTab(OliveTab.EXPLORE) },
              onUserClick = { viewModel.selectUserDetail(it) },
              onRoomClick = { viewModel.openRoom(it) },
              onViewAllRoomsClick = { viewModel.selectTab(OliveTab.ROOMS) },
              onCreateRoomClick = { viewModel.setCreateRoomDialogOpen(true) },
              onJoinRoomClick = { viewModel.setJoinRoomDialogOpen(true) },
            )
          }

          OliveTab.EXPLORE -> {
            ExploreScreen(
              rooms = uiState.rooms,
              creators = uiState.onlineUsers + uiState.besties,
              onRoomClick = { viewModel.openRoom(it) },
              onUserClick = { viewModel.selectUserDetail(it) },
              onWaveToUser = { viewModel.waveToUser(it) },
            )
          }

          OliveTab.CHAT -> {
            ChatScreen(
              besties = uiState.besties,
              chats = uiState.chats,
              onOpenConversation = { viewModel.openChat(it) },
            )
          }

          OliveTab.ROOMS -> {
            RoomsScreen(
              rooms = uiState.rooms,
              onRoomClick = { viewModel.openRoom(it) },
              onCreateRoomClick = { viewModel.setCreateRoomDialogOpen(true) },
              onJoinRoomClick = { viewModel.setJoinRoomDialogOpen(true) },
            )
          }

          OliveTab.PROFILE -> {
            ProfileScreen(
              isDarkTheme = uiState.isDarkTheme,
              onToggleTheme = { viewModel.toggleTheme(it) },
            )
          }
        }
      }
    }
  }

  // Dialogs & Sheets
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
    UserDetailDialog(
      user = user,
      onDismiss = { viewModel.selectUserDetail(null) },
      onStartChat = { viewModel.openChat(it) },
      onWave = { viewModel.waveToUser(it) },
    )
  }
}

