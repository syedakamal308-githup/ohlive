package com.example.data

import com.example.model.AnimeAvatar
import com.example.model.ChatMessage
import com.example.model.LoungeNotification
import com.example.model.Room
import com.example.model.User

data class CountryCode(
  val name: String,
  val dialCode: String,
  val flag: String,
)

data class GifItem(
  val id: String,
  val title: String,
  val url: String,
  val category: String,
)

/**
 * Clean catalog assets. No fake users, no fake chats, no bots.
 * Real state is held in RealBackendRepository.
 */
object SampleData {

  val animeAvatars: List<AnimeAvatar> = RealBackendRepository.animeAvatars
  val countries: List<CountryCode> = RealBackendRepository.countries
  val sampleGifs: List<GifItem> = RealBackendRepository.gifCatalog
  val gifs: List<GifItem> get() = sampleGifs
  val emojiCategories: Map<String, List<String>> = RealBackendRepository.emojiCategories

  // Default fallback user only for unauthenticated state initialization
  val defaultUser: User = User(
    id = "unauthenticated",
    name = "New User",
    username = "@user",
    avatarUrl = animeAvatars.first().avatarUrl,
    animeAvatarCategory = animeAvatars.first().category,
    status = "Offline",
    isOnline = false,
  )

  val currentUser: User get() = defaultUser

  // Empty collections adhering strictly to "NO FAKE DATA" requirement
  val onlineUsers: List<User> = emptyList()
  val besties: List<User> = emptyList()
  val allFriends: List<User> = emptyList()
  val pendingRequests: List<User> = emptyList()
  val rooms: List<Room> = emptyList()
  val initialChats: Map<String, List<ChatMessage>> = emptyMap()
  val initialNotifications: List<LoungeNotification> = emptyList()
}
