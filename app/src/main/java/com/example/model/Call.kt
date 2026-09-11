package com.example.model

/**
 * Call types supported in Olive (PRD Part 6).
 */
enum class CallType(val label: String, val icon: String) {
  VOICE("Voice Call", "📞"),
  VIDEO("Video Call", "🎥"),
}

/**
 * Authoritative Call States (PRD Part 6 Section 7).
 */
enum class CallSessionStatus(val label: String) {
  RINGING("Ringing..."),
  ACCEPTED("Accepted"),
  CONNECTING("Connecting..."),
  CONNECTED("Connected"),
  REJECTED("Declined"),
  MISSED("Missed Call"),
  ENDED("Call Ended"),
  CANCELLED("Cancelled"),
  FAILED("Call Failed"),
}

/**
 * Active in-flight call session.
 */
data class ActiveCallSession(
  val callId: String,
  val callerId: String,
  val callerName: String,
  val callerAvatar: String,
  val receiverId: String,
  val receiverName: String,
  val receiverAvatar: String,
  val type: CallType,
  val status: CallSessionStatus,
  val isIncoming: Boolean,
  val remoteUser: User,
  val createdAt: Long = System.currentTimeMillis(),
  val startedAt: Long? = null,
  val endedAt: Long? = null,
  val durationSeconds: Int = 0,
  val isMicMuted: Boolean = false,
  val isCameraOff: Boolean = false,
  val isSpeakerOn: Boolean = false,
  val isFrontCamera: Boolean = true,
)

/**
 * Record stored in Call History (PRD Part 6 Section 9 & 18).
 */
data class CallHistoryItem(
  val id: String,
  val callId: String,
  val callerId: String,
  val receiverId: String,
  val otherUser: User,
  val type: CallType,
  val status: CallSessionStatus,
  val isIncoming: Boolean,
  val durationSec: Int,
  val timestampMillis: Long,
  val formattedTime: String,
  val durationFormatted: String,
)
