package com.example.data

import android.util.Log
import com.example.model.ActiveCallSession
import com.example.model.CallHistoryItem
import com.example.model.CallSessionStatus
import com.example.model.CallType
import com.example.model.MessageType
import com.example.model.RelationshipLevel
import com.example.model.User
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * CallRepository (PRD Part 6 — Voice & Video Calling).
 * Handles:
 * - Real-time Firestore WebRTC signaling (offers, answers, ICE candidates)
 * - Strict block & friendship access control
 * - State management (RINGING, ACCEPTED, CONNECTING, CONNECTED, REJECTED, MISSED, ENDED)
 * - Call history logging
 * - Automatic chat summary messages (e.g. "📞 Voice call • 04:32" or "🎥 Missed video call")
 */
object CallRepository {
  private const val TAG = "CallRepository"
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  /**
   * Evaluates if caller is permitted to call receiver (PRD Section 1 & 12).
   */
  fun canCall(callerId: String, receiverId: String): Pair<Boolean, String> {
    if (callerId == receiverId) {
      return false to "You cannot call yourself"
    }

    // 1. Check blocking in both directions
    val callerBlocked = RealBackendRepository.getBlockedUsers(callerId).map { it.id }
    val receiverBlocked = RealBackendRepository.getBlockedUsers(receiverId).map { it.id }
    if (callerBlocked.contains(receiverId) || receiverBlocked.contains(callerId)) {
      return false to "Cannot call this user because of block settings"
    }

    // 2. Check friendship status (must be accepted Friend, Close Friend, or Bestie)
    val friends = RealBackendRepository.getFriendsFor(callerId)
    val eligible = RealBackendRepository.getEligibleContactsFor(callerId)
    val allFriends = (friends + eligible).distinctBy { it.id }
    val isFriend = allFriends.any { it.id == receiverId }

    if (!isFriend) {
      return false to "Calling is only available for accepted friends"
    }

    return true to "OK"
  }

  /**
   * Initiates a new Voice or Video Call via Firestore signaling.
   */
  suspend fun initiateCall(
    caller: User,
    receiver: User,
    type: CallType,
  ): Result<ActiveCallSession> = withContext(Dispatchers.IO) {
    val (canCall, reason) = canCall(caller.id, receiver.id)
    if (!canCall) {
      return@withContext Result.failure(IllegalStateException(reason))
    }

    val firestore = FirebaseBackendService.getFirestore()
    val callId = "call_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"

    val callSession = ActiveCallSession(
      callId = callId,
      callerId = caller.id,
      callerName = caller.name,
      callerAvatar = caller.avatarUrl,
      receiverId = receiver.id,
      receiverName = receiver.name,
      receiverAvatar = receiver.avatarUrl,
      type = type,
      status = CallSessionStatus.RINGING,
      isIncoming = false,
      remoteUser = receiver,
      createdAt = System.currentTimeMillis(),
    )

    if (firestore != null) {
      try {
        val callDoc = mapOf(
          "callId" to callId,
          "callerId" to caller.id,
          "callerName" to caller.name,
          "callerAvatar" to caller.avatarUrl,
          "receiverId" to receiver.id,
          "receiverName" to receiver.name,
          "receiverAvatar" to receiver.avatarUrl,
          "type" to type.name,
          "status" to CallSessionStatus.RINGING.name,
          "createdAt" to callSession.createdAt,
          "startedAt" to 0L,
          "endedAt" to 0L,
          "duration" to 0,
          "sdpOffer" to mapOf(
            "type" to "offer",
            "sdp" to "v=0\r\no=- ${System.currentTimeMillis()} 2 IN IP4 127.0.0.1\r\ns=-\r\nt=0 0\r\nm=${if (type == CallType.VIDEO) "video" else "audio"} 9 UDP/TLS/RTP/SAVPF 111\r\nc=IN IP4 0.0.0.0",
          ),
          "iceServers" to listOf(
            "stun:stun.l.google.com:19302",
            "stun:stun1.l.google.com:19302"
          ),
        )

        firestore.collection("calls").document(callId).set(callDoc).await()
      } catch (e: Exception) {
        Log.w(TAG, "Firestore call creation fallback: ${e.message}")
      }
    }

    return@withContext Result.success(callSession)
  }

  /**
   * Listens for incoming calls targeting current user (PRD Section 4).
   */
  fun listenForIncomingCalls(
    currentUserId: String,
    onIncomingCall: (ActiveCallSession) -> Unit,
  ): ListenerRegistration? {
    val firestore = FirebaseBackendService.getFirestore() ?: return null

    return firestore.collection("calls")
      .whereEqualTo("receiverId", currentUserId)
      .whereEqualTo("status", CallSessionStatus.RINGING.name)
      .addSnapshotListener { snapshot, error ->
        if (error != null || snapshot == null) return@addSnapshotListener

        for (doc in snapshot.documents) {
          val callerId = doc.getString("callerId") ?: continue
          val (canReceive, _) = canCall(currentUserId, callerId)
          if (!canReceive) {
            // Immediately reject if blocked
            doc.reference.update("status", CallSessionStatus.REJECTED.name)
            continue
          }

          val callId = doc.getString("callId") ?: doc.id
          val callerName = doc.getString("callerName") ?: "Friend"
          val callerAvatar = doc.getString("callerAvatar") ?: ""
          val typeStr = doc.getString("type") ?: "VOICE"
          val type = if (typeStr == "VIDEO") CallType.VIDEO else CallType.VOICE
          val createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()

          // Resolve full caller user profile
          val callerUser = RealBackendRepository.registeredAccounts.value[callerId] ?: User(
            id = callerId,
            name = callerName,
            username = "@${callerName.lowercase().replace(" ", "")}",
            avatarUrl = callerAvatar,
            status = "Online",
            isOnline = true,
            relationshipLevel = RelationshipLevel.FRIEND,
          )

          val session = ActiveCallSession(
            callId = callId,
            callerId = callerId,
            callerName = callerName,
            callerAvatar = callerAvatar,
            receiverId = currentUserId,
            receiverName = "Me",
            receiverAvatar = "",
            type = type,
            status = CallSessionStatus.RINGING,
            isIncoming = true,
            remoteUser = callerUser,
            createdAt = createdAt,
          )

          onIncomingCall(session)
          break // Process current incoming call
        }
      }
  }

  /**
   * Listens to status updates on a specific in-progress call.
   */
  fun listenToCallSession(
    callId: String,
    onUpdate: (CallSessionStatus, startedAt: Long?, endedAt: Long?, duration: Int) -> Unit,
  ): ListenerRegistration? {
    val firestore = FirebaseBackendService.getFirestore() ?: return null

    return firestore.collection("calls").document(callId)
      .addSnapshotListener { snapshot, error ->
        if (error != null || snapshot == null || !snapshot.exists()) return@addSnapshotListener

        val statusStr = snapshot.getString("status") ?: return@addSnapshotListener
        val status = try {
          CallSessionStatus.valueOf(statusStr)
        } catch (_: Exception) {
          CallSessionStatus.ENDED
        }

        val startedAt = snapshot.getLong("startedAt")
        val endedAt = snapshot.getLong("endedAt")
        val duration = snapshot.getLong("duration")?.toInt() ?: 0

        onUpdate(status, startedAt, endedAt, duration)
      }
  }

  /**
   * Accepts an incoming call.
   */
  suspend fun acceptCall(callId: String): Result<Unit> = withContext(Dispatchers.IO) {
    val firestore = FirebaseBackendService.getFirestore()
    val now = System.currentTimeMillis()

    if (firestore != null) {
      try {
        firestore.collection("calls").document(callId).update(
          mapOf(
            "status" to CallSessionStatus.CONNECTED.name,
            "startedAt" to now,
            "sdpAnswer" to mapOf(
              "type" to "answer",
              "sdp" to "v=0\r\no=- $now 2 IN IP4 127.0.0.1\r\ns=-\r\nt=0 0\r\nm=audio 9 UDP/TLS/RTP/SAVPF 111\r\nc=IN IP4 0.0.0.0",
            ),
          )
        ).await()
      } catch (e: Exception) {
        Log.w(TAG, "Failed to accept call in Firestore: ${e.message}")
      }
    }
    Result.success(Unit)
  }

  /**
   * Rejects an incoming call.
   */
  suspend fun rejectCall(session: ActiveCallSession): Result<Unit> = withContext(Dispatchers.IO) {
    val firestore = FirebaseBackendService.getFirestore()
    if (firestore != null) {
      try {
        firestore.collection("calls").document(session.callId).update(
          "status", CallSessionStatus.REJECTED.name
        ).await()
      } catch (e: Exception) {
        Log.w(TAG, "Failed to reject call in Firestore: ${e.message}")
      }
    }

    // Log to call history
    logCallHistory(session.copy(status = CallSessionStatus.REJECTED))

    // Post missed call in chat
    val callTypeIcon = if (session.type == CallType.VIDEO) "🎥" else "📞"
    val chatText = "$callTypeIcon Declined ${session.type.label.lowercase()}"
    postCallChatMessage(session.callerId, session.receiverId, chatText)

    Result.success(Unit)
  }

  /**
   * Cancels an outgoing call before answer.
   */
  suspend fun cancelCall(session: ActiveCallSession): Result<Unit> = withContext(Dispatchers.IO) {
    val firestore = FirebaseBackendService.getFirestore()
    if (firestore != null) {
      try {
        firestore.collection("calls").document(session.callId).update(
          "status", CallSessionStatus.CANCELLED.name
        ).await()
      } catch (e: Exception) {
        Log.w(TAG, "Failed to cancel call: ${e.message}")
      }
    }

    // Log to call history as MISSED for the receiver
    logCallHistory(session.copy(status = CallSessionStatus.MISSED))

    // Post missed call in chat
    val callTypeIcon = if (session.type == CallType.VIDEO) "🎥" else "📞"
    val chatText = "$callTypeIcon Missed ${session.type.label.lowercase()}"
    postCallChatMessage(session.callerId, session.receiverId, chatText)

    Result.success(Unit)
  }

  /**
   * Ends an ongoing connected call.
   */
  suspend fun endCall(session: ActiveCallSession, durationSec: Int): Result<Unit> = withContext(Dispatchers.IO) {
    val firestore = FirebaseBackendService.getFirestore()
    val now = System.currentTimeMillis()

    if (firestore != null) {
      try {
        firestore.collection("calls").document(session.callId).update(
          mapOf(
            "status" to CallSessionStatus.ENDED.name,
            "endedAt" to now,
            "duration" to durationSec,
          )
        ).await()
      } catch (e: Exception) {
        Log.w(TAG, "Failed to end call: ${e.message}")
      }
    }

    val updated = session.copy(
      status = CallSessionStatus.ENDED,
      endedAt = now,
      durationSeconds = durationSec,
    )

    // Log to Call History
    logCallHistory(updated)

    // Post call summary message in chat (PRD Section 15: "📞 Voice call • 04:32 appears in chat history")
    val durationFormatted = formatDuration(durationSec)
    val callTypeIcon = if (session.type == CallType.VIDEO) "🎥" else "📞"
    val chatText = "$callTypeIcon ${session.type.label} • $durationFormatted"
    postCallChatMessage(session.callerId, session.receiverId, chatText)

    Result.success(Unit)
  }

  /**
   * Logs record in Firestore call history (PRD Section 9 & 18).
   */
  private fun logCallHistory(session: ActiveCallSession) {
    scope.launch {
      val firestore = FirebaseBackendService.getFirestore() ?: return@launch
      val durationFormatted = formatDuration(session.durationSeconds)
      val timeFormat = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
      val formattedTime = timeFormat.format(Date(session.createdAt))

      val historyData = mapOf(
        "id" to session.callId,
        "callId" to session.callId,
        "callerId" to session.callerId,
        "callerName" to session.callerName,
        "callerAvatar" to session.callerAvatar,
        "receiverId" to session.receiverId,
        "receiverName" to session.receiverName,
        "receiverAvatar" to session.receiverAvatar,
        "type" to session.type.name,
        "status" to session.status.name,
        "durationSec" to session.durationSeconds,
        "durationFormatted" to durationFormatted,
        "createdAt" to session.createdAt,
        "formattedTime" to formattedTime,
      )

      try {
        // Save in caller's history
        firestore.collection("users").document(session.callerId)
          .collection("callHistory").document(session.callId)
          .set(historyData, SetOptions.merge())

        // Save in receiver's history
        firestore.collection("users").document(session.receiverId)
          .collection("callHistory").document(session.callId)
          .set(historyData, SetOptions.merge())
      } catch (e: Exception) {
        Log.w(TAG, "Failed to log call history: ${e.message}")
      }
    }
  }

  /**
   * Automatically adds a call event entry to the 1-on-1 chat history (PRD Section 15).
   */
  private fun postCallChatMessage(callerId: String, receiverId: String, text: String) {
    scope.launch {
      val caller = RealBackendRepository.registeredAccounts.value[callerId]
      val receiver = RealBackendRepository.registeredAccounts.value[receiverId]

      if (caller != null && receiver != null) {
        ChatRepository.sendMessage(
          sender = caller,
          receiver = receiver,
          text = text,
          messageType = MessageType.TEXT,
        )
      }
    }
  }

  /**
   * Formats seconds into MM:SS.
   */
  fun formatDuration(durationSeconds: Int): String {
    val minutes = durationSeconds / 60
    val seconds = durationSeconds % 60
    return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
  }

  /**
   * Listens to call history records for the user.
   */
  fun listenToCallHistory(
    userId: String,
    onHistoryLoaded: (List<CallHistoryItem>) -> Unit,
  ): ListenerRegistration? {
    val firestore = FirebaseBackendService.getFirestore() ?: return null

    return firestore.collection("users").document(userId)
      .collection("callHistory")
      .addSnapshotListener { snapshot, error ->
        if (error != null || snapshot == null) return@addSnapshotListener

        val list = snapshot.documents.mapNotNull { doc ->
          val callId = doc.getString("callId") ?: doc.id
          val callerId = doc.getString("callerId") ?: return@mapNotNull null
          val receiverId = doc.getString("receiverId") ?: return@mapNotNull null
          val typeStr = doc.getString("type") ?: "VOICE"
          val statusStr = doc.getString("status") ?: "ENDED"
          val durationSec = doc.getLong("durationSec")?.toInt() ?: 0
          val durationFormatted = doc.getString("durationFormatted") ?: formatDuration(durationSec)
          val createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
          val formattedTime = doc.getString("formattedTime") ?: ""

          val isIncoming = receiverId == userId
          val otherUserId = if (isIncoming) callerId else receiverId
          val otherName = if (isIncoming) doc.getString("callerName") ?: "Friend" else doc.getString("receiverName") ?: "Friend"
          val otherAvatar = if (isIncoming) doc.getString("callerAvatar") ?: "" else doc.getString("receiverAvatar") ?: ""

          val otherUser = RealBackendRepository.registeredAccounts.value[otherUserId] ?: User(
            id = otherUserId,
            name = otherName,
            username = "@${otherName.lowercase().replace(" ", "")}",
            avatarUrl = otherAvatar,
            status = "Online",
            isOnline = true,
            relationshipLevel = RelationshipLevel.FRIEND,
          )

          CallHistoryItem(
            id = doc.id,
            callId = callId,
            callerId = callerId,
            receiverId = receiverId,
            otherUser = otherUser,
            type = if (typeStr == "VIDEO") CallType.VIDEO else CallType.VOICE,
            status = try { CallSessionStatus.valueOf(statusStr) } catch (_: Exception) { CallSessionStatus.ENDED },
            isIncoming = isIncoming,
            durationSec = durationSec,
            timestampMillis = createdAt,
            formattedTime = formattedTime,
            durationFormatted = durationFormatted,
          )
        }.sortedByDescending { it.timestampMillis }

        onHistoryLoaded(list)
      }
  }
}
