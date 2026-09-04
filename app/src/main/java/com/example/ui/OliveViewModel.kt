package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SampleData
import com.example.model.ChatMessage
import com.example.model.LoungeNotification
import com.example.model.Room
import com.example.model.User
import com.example.ui.components.OliveTab
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OliveUiState(
  val currentTab: OliveTab = OliveTab.HOME,
  val activeLiveRoom: Room? = null,
  val activeChatUser: User? = null,
  val selectedUserDetail: User? = null,
  val onlineUsers: List<User> = SampleData.onlineUsers,
  val besties: List<User> = SampleData.besties,
  val rooms: List<Room> = SampleData.rooms,
  val chats: Map<String, List<ChatMessage>> = SampleData.initialChats,
  val notifications: List<LoungeNotification> = SampleData.initialNotifications,
  val isCreateRoomDialogOpen: Boolean = false,
  val isJoinRoomDialogOpen: Boolean = false,
  val isEcoDialogOpen: Boolean = false,
  val isNotificationsSheetOpen: Boolean = false,
  val isDarkTheme: Boolean = false,
  val snackbarMessage: String? = null,
)

class OliveViewModel : ViewModel() {
  private val _uiState = MutableStateFlow(OliveUiState())
  val uiState: StateFlow<OliveUiState> = _uiState.asStateFlow()

  fun selectTab(tab: OliveTab) {
    _uiState.update {
      it.copy(
        currentTab = tab,
        activeLiveRoom = null,
        activeChatUser = null,
      )
    }
  }

  fun openRoom(room: Room) {
    _uiState.update { it.copy(activeLiveRoom = room) }
  }

  fun leaveRoom() {
    _uiState.update { it.copy(activeLiveRoom = null) }
  }

  fun openChat(user: User) {
    _uiState.update {
      it.copy(
        activeChatUser = user,
        currentTab = OliveTab.CHAT,
        selectedUserDetail = null,
      )
    }
  }

  fun closeChat() {
    _uiState.update { it.copy(activeChatUser = null) }
  }

  fun selectUserDetail(user: User?) {
    _uiState.update { it.copy(selectedUserDetail = user) }
  }

  fun sendMessage(user: User, text: String) {
    val newMessage = ChatMessage(
      id = "msg_${System.currentTimeMillis()}",
      senderId = "me",
      senderName = "You",
      text = text,
      timestamp = "Just now",
      isFromMe = true,
    )
    val currentMessages = _uiState.value.chats[user.id] ?: emptyList()
    val updatedList = currentMessages + newMessage

    _uiState.update { state ->
      val updatedChats = state.chats.toMutableMap()
      updatedChats[user.id] = updatedList
      state.copy(chats = updatedChats)
    }
  }

  fun waveToUser(user: User) {
    _uiState.update {
      it.copy(
        snackbarMessage = "Waved to ${user.name}! 👋",
        selectedUserDetail = null,
      )
    }
  }

  fun setCreateRoomDialogOpen(isOpen: Boolean) {
    _uiState.update { it.copy(isCreateRoomDialogOpen = isOpen) }
  }

  fun setJoinRoomDialogOpen(isOpen: Boolean) {
    _uiState.update { it.copy(isJoinRoomDialogOpen = isOpen) }
  }

  fun setEcoDialogOpen(isOpen: Boolean) {
    _uiState.update { it.copy(isEcoDialogOpen = isOpen) }
  }

  fun setNotificationsSheetOpen(isOpen: Boolean) {
    _uiState.update { it.copy(isNotificationsSheetOpen = isOpen) }
  }

  fun createRoom(newRoom: Room) {
    _uiState.update { state ->
      state.copy(
        rooms = listOf(newRoom) + state.rooms,
        activeLiveRoom = newRoom,
        isCreateRoomDialogOpen = false,
        snackbarMessage = "Created lounge: ${newRoom.title}! 🎙️",
      )
    }
  }

  fun joinRoomWithCode(code: String) {
    val targetRoom = _uiState.value.rooms.firstOrNull() ?: SampleData.globalLounge
    _uiState.update { state ->
      state.copy(
        activeLiveRoom = targetRoom,
        isJoinRoomDialogOpen = false,
        snackbarMessage = "Joined room with PIN: $code",
      )
    }
  }

  fun clearNotifications() {
    _uiState.update { state ->
      state.copy(
        notifications = state.notifications.map { it.copy(isUnread = false) },
      )
    }
  }

  fun toggleTheme(isDark: Boolean) {
    _uiState.update { it.copy(isDarkTheme = isDark) }
  }

  fun dismissSnackbar() {
    _uiState.update { it.copy(snackbarMessage = null) }
  }
}
