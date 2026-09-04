package com.example.model

data class User(
  val id: String,
  val name: String,
  val countryFlag: String,
  val avatarUrl: String,
  val status: String,
  val isOnline: Boolean = false,
  val isBestie: Boolean = false,
  val bio: String = "",
  val location: String = "",
  val currentRoom: String? = null,
)

data class Room(
  val id: String,
  val title: String,
  val iconType: String, // "public", "gaming", "tech", "music", "art"
  val memberCount: Int,
  val description: String,
  val tags: List<String>,
  val speakers: List<User> = emptyList(),
  val isLive: Boolean = true,
  val language: String = "English",
)

data class ChatMessage(
  val id: String,
  val senderId: String,
  val senderName: String,
  val text: String,
  val timestamp: String,
  val isFromMe: Boolean = false,
)

data class LoungeNotification(
  val id: String,
  val title: String,
  val message: String,
  val timeAgo: String,
  val isUnread: Boolean = true,
  val userAvatar: String? = null,
)
