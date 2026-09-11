package com.example.model

/**
 * Model definitions for real-time 1-to-1 Firestore Chat (PRD Part 5).
 */

data class ChatConversation(
  val chatId: String,
  val participantIds: List<String>,
  val otherUser: User,
  val lastMessage: ChatMessage? = null,
  val lastMessageText: String = "",
  val lastMessageTimestamp: Long = System.currentTimeMillis(),
  val formattedTime: String = "",
  val unreadCount: Int = 0,
  val isOtherUserTyping: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
)

data class ChatPresenceState(
  val userId: String,
  val isTyping: Boolean = false,
  val lastActiveMillis: Long = System.currentTimeMillis(),
)
