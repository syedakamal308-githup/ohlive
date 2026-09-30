package com.example.model

data class UserRelationships(
  val friendUids: Set<String> = emptySet(),
  val sentRequestUids: Set<String> = emptySet(),
  val receivedRequestUids: Set<String> = emptySet(),
  val blockedUids: Set<String> = emptySet(),
  val levels: Map<String, RelationshipLevel> = emptyMap(),
)

data class FriendRequestItem(
  val requestId: String,
  val user: User,
  val createdAt: Long = System.currentTimeMillis(),
  val isOutgoing: Boolean = false,
)

data class DeviceContact(
  val id: String,
  val displayName: String,
  val rawPhoneNumber: String,
  val normalizedPhoneNumber: String,
)

enum class ContactRelationshipStatus {
  NONE,
  REQUEST_SENT,
  REQUEST_RECEIVED,
  FRIENDS,
  BLOCKED,
}

data class OliveMatchedContact(
  val contact: DeviceContact,
  val oliveUser: User,
  val relationshipStatus: ContactRelationshipStatus = ContactRelationshipStatus.NONE,
)

data class OliveContactDiscoveryResult(
  val onOliveUsers: List<OliveMatchedContact> = emptyList(),
  val inviteContacts: List<DeviceContact> = emptyList(),
)

data class InvitationRecord(
  val id: String,
  val inviterUserId: String,
  val recipientContactName: String,
  val inviteLink: String,
  val createdAt: Long = System.currentTimeMillis(),
  val status: String = "Sent", // "Sent", "Opened", "Registered"
)

enum class RelationshipLevel(val label: String, val badge: String) {
  FRIEND("Friend", "👤"),
  CLOSE_FRIEND("Close Friend", "💚"),
  BESTIE("Bestie", "⭐"),
}

enum class FriendRequestState {
  NONE,
  PENDING_INCOMING,
  PENDING_OUTGOING,
  ACCEPTED,
  BLOCKED,
}

enum class RoomRole(val label: String, val badge: String) {
  OWNER("Owner", "👑"),
  ADMIN("Admin", "🛡️"),
  MODERATOR("Moderator", "⭐"),
  MEMBER("Member", "👤"),
}

enum class MessageType {
  TEXT,
  EMOJI,
  IMAGE,
  AUDIO,
  FILE,
  VOICE,
  GIF,
  GAME_INVITE,
}

enum class MessageStatus(val label: String, val symbol: String) {
  SENDING("Sending", "◌"),
  SENT("Sent", "✓"),
  DELIVERED("Delivered", "✓✓"),
  READ("Read", "✓✓"),
}

data class AnimeAvatar(
  val id: String, // avatar_id
  val name: String, // character_name
  val series: String = "Anime", // series_name
  val category: String = series, // category
  val emoji: String,
  val avatarUrl: String, // image_url
  val accentColorHex: Long = 0xFF5C612D,
  val thumbnailUrl: String = avatarUrl, // thumbnail_url
  val isAvailable: Boolean = true, // is_available
  val licenseStatus: String = "licensed", // license_status: "licensed" | "original"
  val createdAt: Long = 1718000000000L, // created_at
)

enum class AccountState {
  PENDING_VERIFICATION,
  VERIFIED,
  ACTIVE,
}

data class AuthSession(
  val token: String,
  val userId: String,
  val createdAtMillis: Long = System.currentTimeMillis(),
  val expiresAtMillis: Long = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000L,
)

sealed interface OtpRequestResult {
  data class CodeSent(val verificationId: String, val message: String = "Verification code sent via SMS.") : OtpRequestResult
  data class InstantVerified(val user: User, val session: AuthSession) : OtpRequestResult
  data class AccountNotFound(val message: String) : OtpRequestResult
  data class PhoneAlreadyRegistered(val message: String) : OtpRequestResult
  data class ProviderNotConfigured(val message: String) : OtpRequestResult
  data class RateLimited(val message: String, val cooldownRemaining: Int? = null) : OtpRequestResult
  data class Error(val message: String) : OtpRequestResult
}

sealed interface VerifyOtpResult {
  data class LoginSuccess(val user: User, val session: AuthSession) : VerifyOtpResult
  data class RegistrationVerified(val phone: String, val uid: String, val sessionToken: String? = null) : VerifyOtpResult
  data class InvalidOtp(val message: String) : VerifyOtpResult
  data class AccountNotFound(val message: String) : VerifyOtpResult
  data class ProviderNotConfigured(val message: String) : VerifyOtpResult
  data class TooManyAttempts(val message: String) : VerifyOtpResult
  data class Expired(val message: String) : VerifyOtpResult
  data class Error(val message: String) : VerifyOtpResult
}

sealed interface CompleteRegistrationResult {
  data class Success(val user: User, val session: AuthSession) : CompleteRegistrationResult
  data class Error(val message: String) : CompleteRegistrationResult
}

data class PrivacySettings(
  val contactDiscovery: String = "Mutual contacts", // "My saved contacts", "Mutual contacts", "Nobody"
  val showPhoneNumber: String = "Nobody", // Default: "Nobody" - Strictly private per PRD Section 5 & 20
  val profileVisibility: String = "Contacts", // "Contacts", "Nobody"
  val lastSeenVisibility: String = "Contacts", // "Contacts", "Nobody"
  val onlineStatusVisibility: String = "Contacts", // "Contacts", "Nobody"
  val readReceiptsEnabled: Boolean = true,
  val typingIndicatorEnabled: Boolean = true,
  val endToEndEncryptionEnabled: Boolean = true,
  // Backward compatibility aliases
  val phoneDiscovery: String = contactDiscovery,
  val messagePermission: String = "Contacts",
  val friendRequestPermission: String = "Mutual contacts",
)

fun generateDefaultFriendCode(id: String): String {
  val clean = id.filter { it.isLetterOrDigit() }.uppercase()
  val suffix = if (clean.length >= 6) clean.takeLast(6) else (clean + "7K4P9Q").take(6)
  return "OLV-$suffix"
}

data class User(
  val id: String,
  val name: String,
  val username: String = "@user",
  val phone: String = "",
  val normalizedPhone: String = "",
  val friendCode: String = generateDefaultFriendCode(id),
  val countryFlag: String = "🌐",
  val country: String = "United States",
  val avatarUrl: String,
  val animeAvatarCategory: String = "Anime",
  val profilePfpId: String = "naruto",
  val profilePfpName: String = "Naruto Uzumaki",
  val profilePfpSeries: String = "Naruto",
  val status: String = "Available to chat",
  val isOnline: Boolean = false,
  val lastSeen: String = "Active just now",
  val lastSeenTimestamp: Long = System.currentTimeMillis(),
  val membership: String = "BASIC", // PRD Section 13: "BASIC", "PRO", "ELITE"
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
  val onlineStatus: String = "ONLINE", // PRD Section 11: "ONLINE", "OFFLINE"
  val relationshipStatus: String = "Add Friend", // PRD Section 10: "Add Friend", "Request Sent", "Accept Request", "Friends", "Close Friend", "Bestie", "Blocked"
  val isBestie: Boolean = false,
  val relationshipLevel: RelationshipLevel = RelationshipLevel.FRIEND,
  val friendRequestState: FriendRequestState = FriendRequestState.ACCEPTED,
  val isMutualContact: Boolean = true,
  val isSavedContact: Boolean = true,
  val bio: String = "",
  val location: String = "",
  val currentRoom: String? = null,
  val gamesWon: Int = 0,
  val gamesPlayed: Int = 0,
  val joinedRoomsCount: Int = 0,
  val qrToken: String = "olive_user_${id}",
  val isBlocked: Boolean = false,
  val isMuted: Boolean = false,
  val accountState: AccountState = AccountState.ACTIVE,
  val privacySettings: PrivacySettings = PrivacySettings(),
)

data class Room(
  val id: String,
  val title: String,
  val iconType: String = "public", // "public", "gaming", "tech", "music", "art"
  val memberCount: Int = 1,
  val maxMembers: Int = 50,
  val description: String = "",
  val tags: List<String> = emptyList(),
  val speakers: List<User> = emptyList(),
  val isLive: Boolean = true,
  val isPrivate: Boolean = true,
  val secretCode: String = "739421", // 6-digit secret room code
  val qrToken: String = "olive_room_${id}",
  val language: String = "English",
  val creatorId: String = "me",
  val memberIds: List<String> = listOf("me"),
  val bannedUserIds: List<String> = emptyList(),
  val roles: Map<String, RoomRole> = mapOf("me" to RoomRole.OWNER),
  val isCodeDisabled: Boolean = false,
)

data class ChatReaction(
  val emoji: String,
  val count: Int,
  val reactedByMe: Boolean = false,
)

data class ChatMessage(
  val id: String,
  val senderId: String,
  val senderName: String,
  val text: String,
  val timestamp: String,
  val isFromMe: Boolean = false,
  val messageType: MessageType = MessageType.TEXT,
  val mediaUrl: String? = null,
  val fileName: String? = null,
  val fileSize: String? = null,
  val audioDurationSec: Int = 0,
  val voiceDurationSec: Int = 0,
  val gameType: String? = null, // "Ludo", "Chess", "Snake", "Tic-Tac-Toe"
  val gameId: String? = null,
  val reactions: Map<String, Int> = emptyMap(), // emoji -> count (e.g. "❤️" to 3)
  val myReaction: String? = null,
  val isPinned: Boolean = false,
  val replyToText: String? = null,
  val replyToSender: String? = null,
  val status: MessageStatus = MessageStatus.READ,
  val isDeletedForEveryone: Boolean = false,
  val isEdited: Boolean = false,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

data class LoungeNotification(
  val id: String,
  val title: String,
  val message: String,
  val timeAgo: String,
  val isUnread: Boolean = true,
  val userAvatar: String? = null,
  val type: String = "general", // "message", "friend_request", "room_invite", "game_invite"
  val targetId: String? = null,
)

enum class GameType(val title: String, val icon: String, val category: String, val players: String) {
  CHESS("Chess 1v1", "♟️", "2 Players", "1 vs 1"),
  LUDO_2P("Ludo 2P", "🎲", "2 Players", "2 Players"),
  TIC_TAC_TOE("Tic-Tac-Toe", "❌", "2 Players", "1 vs 1"),
  LUDO_4P("Ludo 4P", "🎲", "4 Players", "4 Players"),
  SNAKE("Snake Arcade", "🐍", "Single Player", "Solo"),
}

enum class ReportReason(val title: String, val description: String) {
  SPAM("Spam", "Repeated unwanted commercial or repetitive messages"),
  HARASSMENT("Harassment or Bullying", "Threatening, insulting, or abusive behavior"),
  SCAMS("Scams or Fraud", "Phishing, deceptive claims, or money scams"),
  INAPPROPRIATE_CONTENT("Inappropriate Content", "Offensive or harmful media"),
  IMPERSONATION("Fake / Impersonation Account", "Pretending to be another person or entity"),
  OTHER("Other Concern", "Any other community guidelines violation"),
}

enum class CallStatus {
  IDLE,
  OUTGOING_RINGING,
  INCOMING_RINGING,
  CONNECTED,
  DECLINED,
  NO_ANSWER,
  ENDED,
}

data class VoiceCallSession(
  val callId: String,
  val remoteUser: User,
  val isIncoming: Boolean,
  val status: CallStatus,
  val durationSeconds: Int = 0,
  val isMuted: Boolean = false,
  val isSpeakerOn: Boolean = false,
)

data class GameRoom(
  val roomId: String,
  val roomCode: String, // 6-digit code e.g. "648219"
  val gameType: GameType,
  val hostUser: User,
  val players: List<User>,
  val maxPlayers: Int = 2,
  val isStarted: Boolean = false,
  val isEnded: Boolean = false,
  val createdAtMillis: Long = System.currentTimeMillis(),
  val expiresAtMillis: Long = System.currentTimeMillis() + 15 * 60 * 1000L, // 15 mins temporary room
)
