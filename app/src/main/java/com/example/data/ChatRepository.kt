package com.example.data

import android.content.Context
import android.util.Log
import com.example.model.ChatConversation
import com.example.model.ChatMessage
import com.example.model.MessageStatus
import com.example.model.MessageType
import com.example.model.User
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Production Real-Time Chat Repository for Olive Messenger (PRD Part 5).
 * - Real Firestore 1-to-1 chat storage with deterministic IDs
 * - Real-time snapshot listeners for immediate message delivery without refresh
 * - Real-time typing indicators & online presence
 * - Real-time message reactions (❤️, 😂, 😮, 😢, 👍, 🔥)
 * - Read receipts (Sent ✓, Delivered ✓✓, Read ✓✓)
 * - Message actions: Reply, Copy, Delete for me, Delete for everyone (15-min window)
 * - Image & GIF message support
 * - Strict block & friend access enforcement (bi-directional)
 * - Zero dummy / fake chat behavior
 */
object ChatRepository {
  private const val TAG = "ChatRepository"
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  private val _conversationsFlow = MutableStateFlow<List<ChatConversation>>(emptyList())
  val conversationsFlow: StateFlow<List<ChatConversation>> = _conversationsFlow.asStateFlow()

  /**
   * Deterministic Chat ID generator (PRD Section 14).
   * min(uid1, uid2) + "_" + max(uid1, uid2)
   */
  fun getChatId(uid1: String, uid2: String): String {
    return if (uid1 < uid2) "${uid1}_${uid2}" else "${uid2}_${uid1}"
  }

  /**
   * Validates if chat is allowed between two users (PRD Section 2 & 20).
   * Only accepted Friends, Close Friends, and Besties can chat.
   * If either user has blocked the other, chat access is strictly rejected.
   */
  fun canChat(currentUserId: String, targetUserId: String): Pair<Boolean, String> {
    if (currentUserId == targetUserId) {
      return Pair(false, "You cannot chat with yourself.")
    }

    val blockedUsers = RealBackendRepository.getBlockedUsers(currentUserId)
    if (blockedUsers.any { it.id == targetUserId }) {
      return Pair(false, "Chat unavailable. You have blocked this user.")
    }

    val blockedByThem = RealBackendRepository.isBlocked(targetUserId, currentUserId)
    if (blockedByThem) {
      return Pair(false, "Chat unavailable. User is not reachable.")
    }

    val isAuthorized = RealBackendRepository.isChatAuthorized(currentUserId, targetUserId)
    if (!isAuthorized) {
      return Pair(false, "Only accepted friends can start a private chat.")
    }

    return Pair(true, "")
  }

  /**
   * Real-time Firestore message listener for an active conversation (PRD Section 4).
   * Triggers whenever new messages, reactions, edits, or deletes occur in Firestore.
   */
  fun listenToMessages(
    chatId: String,
    currentUserId: String,
    onMessagesUpdated: (List<ChatMessage>) -> Unit,
  ): ListenerRegistration? {
    val firestore = FirebaseBackendService.getFirestore() ?: return null

    return try {
      firestore.collection("chats")
        .document(chatId)
        .collection("messages")
        .orderBy("createdAt", Query.Direction.ASCENDING)
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            Log.e(TAG, "Firestore message listener error for chat $chatId", error)
            return@addSnapshotListener
          }

          if (snapshot != null) {
            val messages = mutableListOf<ChatMessage>()
            val unreadMessageIdsToMark = mutableListOf<String>()

            for (doc in snapshot.documents) {
              val msg = documentToChatMessage(doc, currentUserId)
              if (msg != null) {
                // Check if deleted for me
                val deletedForUserIds = doc.get("deletedForUserIds") as? List<*> ?: emptyList<Any>()
                if (!deletedForUserIds.contains(currentUserId)) {
                  messages.add(msg)
                }

                // Check for unread messages sent to me
                if (!msg.isFromMe && msg.status != MessageStatus.READ) {
                  unreadMessageIdsToMark.add(msg.id)
                }
              }
            }

            // Real-time update to UI
            onMessagesUpdated(messages)

            // Auto-mark incoming messages as READ (PRD Section 10)
            if (unreadMessageIdsToMark.isNotEmpty()) {
              markMessagesAsRead(chatId, unreadMessageIdsToMark)
            }
          }
        }
    } catch (e: Exception) {
      Log.e(TAG, "Failed to attach Firestore message listener", e)
      null
    }
  }

  /**
   * Real-time listener for user's conversation threads (PRD Section 15).
   * Sorted by most recently active chat first.
   */
  fun listenToConversations(
    currentUserId: String,
    onConversationsUpdated: (List<ChatConversation>) -> Unit,
  ): ListenerRegistration? {
    val firestore = FirebaseBackendService.getFirestore() ?: return null

    return try {
      firestore.collection("chats")
        .whereArrayContains("participantIds", currentUserId)
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            Log.e(TAG, "Firestore conversations listener error", error)
            return@addSnapshotListener
          }

          if (snapshot != null) {
            scope.launch {
              val registeredAccounts = RealBackendRepository.registeredAccounts.value
              val blockedList = RealBackendRepository.getBlockedUsers(currentUserId).map { it.id }.toSet()
              val conversations = mutableListOf<ChatConversation>()

              for (doc in snapshot.documents) {
                val participantIds = doc.get("participantIds") as? List<*> ?: continue
                val otherId = participantIds.filterIsInstance<String>().firstOrNull { it != currentUserId } ?: continue

                // PRD Section 2: If either user blocked the other, hide/disable conversation
                if (blockedList.contains(otherId) || RealBackendRepository.isBlocked(otherId, currentUserId)) {
                  continue
                }

                val otherUser = registeredAccounts[otherId]
                  ?: FirebaseBackendService.getUserProfile(otherId)
                  ?: continue

                val lastMsgData = doc.get("lastMessage") as? Map<*, *>
                val updatedAt = (doc.getLong("updatedAt") ?: (lastMsgData?.get("createdAt") as? Long)) ?: 0L
                val createdAt = doc.getLong("createdAt") ?: updatedAt

                val lastText = (lastMsgData?.get("text") as? String) ?: ""
                val lastSenderId = (lastMsgData?.get("senderId") as? String) ?: ""
                val lastTypeStr = (lastMsgData?.get("type") as? String) ?: "TEXT"
                val isLastMsgRead = (lastMsgData?.get("isRead") as? Boolean) ?: true
                val unreadCount = if (lastSenderId.isNotEmpty() && lastSenderId != currentUserId && !isLastMsgRead) 1 else 0

                val typingMap = doc.get("typing") as? Map<*, *>
                val otherTypingTime = (typingMap?.get(otherId) as? Long) ?: 0L
                val isTyping = System.currentTimeMillis() - otherTypingTime < 4000L

                val displayTime = formatTimeAgo(updatedAt)

                conversations.add(
                  ChatConversation(
                    chatId = doc.id,
                    participantIds = listOf(currentUserId, otherId),
                    otherUser = otherUser,
                    lastMessageText = when (lastTypeStr) {
                      "IMAGE" -> "📷 Photo"
                      "GIF" -> "👾 GIF"
                      "EMOJI" -> "😊 Emoji"
                      else -> lastText
                    },
                    lastMessageTimestamp = updatedAt,
                    formattedTime = displayTime,
                    unreadCount = unreadCount,
                    isOtherUserTyping = isTyping,
                    createdAt = createdAt,
                    updatedAt = updatedAt,
                  )
                )
              }

              // Sort by most recently active chat first
              conversations.sortByDescending { it.updatedAt }
              _conversationsFlow.value = conversations
              withContext(Dispatchers.Main) {
                onConversationsUpdated(conversations)
              }
            }
          }
        }
    } catch (e: Exception) {
      Log.e(TAG, "Failed to listen to conversations", e)
      null
    }
  }

  /**
   * Sends a real-time message to Firestore (PRD Section 4 & 5).
   * Enforces message length limit of 2,000 characters (PRD Section 22).
   */
  suspend fun sendMessage(
    sender: User,
    receiver: User,
    text: String,
    messageType: MessageType = MessageType.TEXT,
    mediaUrl: String? = null,
    replyToText: String? = null,
    replyToSender: String? = null,
  ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
    // 1. Validate block & chat authorization
    val (canSend, reason) = canChat(sender.id, receiver.id)
    if (!canSend) {
      return@withContext Pair(false, reason)
    }

    // 2. Validate content limits (PRD Section 22)
    val trimmedText = text.trim()
    if (trimmedText.isEmpty() && mediaUrl.isNullOrEmpty()) {
      return@withContext Pair(false, "Cannot send empty message.")
    }
    if (trimmedText.length > 2000) {
      return@withContext Pair(false, "Message exceeds 2,000 character limit.")
    }

    val firestore = FirebaseBackendService.getFirestore()
      ?: return@withContext Pair(false, "Database connection unavailable.")

    val chatId = getChatId(sender.id, receiver.id)
    val messageId = "msg_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
    val now = System.currentTimeMillis()

    val messageData = hashMapOf(
      "id" to messageId,
      "senderId" to sender.id,
      "receiverId" to receiver.id,
      "senderName" to sender.name,
      "text" to trimmedText,
      "type" to messageType.name,
      "mediaUrl" to (mediaUrl ?: ""),
      "replyToText" to (replyToText ?: ""),
      "replyToSender" to (replyToSender ?: ""),
      "reactions" to emptyMap<String, List<String>>(),
      "status" to MessageStatus.SENT.name,
      "createdAt" to now,
      "editedAt" to null,
      "isDeletedForEveryone" to false,
      "deletedForUserIds" to emptyList<String>(),
    )

    val lastMessageData = hashMapOf(
      "text" to trimmedText,
      "senderId" to sender.id,
      "type" to messageType.name,
      "createdAt" to now,
      "isRead" to false,
    )

    try {
      // Write message into /chats/{chatId}/messages/{messageId}
      firestore.collection("chats")
        .document(chatId)
        .collection("messages")
        .document(messageId)
        .set(messageData)
        .await()

      // Update parent chat document /chats/{chatId}
      firestore.collection("chats")
        .document(chatId)
        .set(
          mapOf(
            "participantIds" to listOf(sender.id, receiver.id),
            "updatedAt" to now,
            "lastMessage" to lastMessageData,
          ),
          SetOptions.merge()
        )
        .await()

      // Also sync to local repository cache
      RealBackendRepository.sendMessage(
        sender = sender,
        recipientId = receiver.id,
        text = trimmedText,
        messageType = messageType,
        mediaUrl = mediaUrl,
        replyToText = replyToText,
        replyToSender = replyToSender,
      )

      Log.i(TAG, "Message $messageId sent in chat $chatId")
      Pair(true, "Sent")
    } catch (e: Exception) {
      Log.e(TAG, "Failed to send message", e)
      Pair(false, e.localizedMessage ?: "Failed to deliver message")
    }
  }

  /**
   * Adds or updates a real-time emoji reaction on a message (PRD Section 7).
   */
  suspend fun reactToMessage(
    chatId: String,
    messageId: String,
    userId: String,
    emoji: String,
  ): Result<Unit> = withContext(Dispatchers.IO) {
    val firestore = FirebaseBackendService.getFirestore()
      ?: return@withContext Result.failure(IllegalStateException("Database unavailable"))

    try {
      val msgDocRef = firestore.collection("chats")
        .document(chatId)
        .collection("messages")
        .document(messageId)

      firestore.runTransaction { transaction ->
        val snapshot = transaction.get(msgDocRef)
        val reactions = (snapshot.get("reactions") as? Map<*, *>)?.toMutableMap() ?: mutableMapOf<Any?, Any?>()

        // Toggle reaction
        val currentUsers = (reactions[emoji] as? List<*>)?.filterIsInstance<String>()?.toMutableList() ?: mutableListOf()
        if (currentUsers.contains(userId)) {
          currentUsers.remove(userId)
        } else {
          // Remove from other emojis first
          reactions.keys.forEach { key ->
            val uList = (reactions[key] as? List<*>)?.filterIsInstance<String>()?.toMutableList()
            if (uList != null && uList.remove(userId)) {
              reactions[key] = uList
            }
          }
          currentUsers.add(userId)
        }

        if (currentUsers.isEmpty()) {
          reactions.remove(emoji)
        } else {
          reactions[emoji] = currentUsers
        }

        transaction.update(msgDocRef, "reactions", reactions)
      }.await()

      Result.success(Unit)
    } catch (e: Exception) {
      Log.e(TAG, "Error updating reaction", e)
      Result.failure(e)
    }
  }

  /**
   * Real-time typing status update in Firestore (PRD Section 8).
   */
  fun updateTypingStatus(chatId: String, userId: String, isTyping: Boolean) {
    val firestore = FirebaseBackendService.getFirestore() ?: return
    scope.launch {
      try {
        val timestamp = if (isTyping) System.currentTimeMillis() else 0L
        firestore.collection("chats")
          .document(chatId)
          .set(
            mapOf("typing" to mapOf(userId to timestamp)),
            SetOptions.merge()
          )
      } catch (e: Exception) {
        Log.w(TAG, "Failed to update typing status", e)
      }
    }
  }

  /**
   * Marks unread messages as READ in Firestore (PRD Section 10).
   */
  fun markMessagesAsRead(chatId: String, messageIds: List<String>) {
    val firestore = FirebaseBackendService.getFirestore() ?: return
    scope.launch {
      try {
        val batch = firestore.batch()
        for (id in messageIds) {
          val ref = firestore.collection("chats").document(chatId).collection("messages").document(id)
          batch.update(ref, "status", MessageStatus.READ.name)
        }
        batch.commit().await()

        // Also update parent chat lastMessage read status
        firestore.collection("chats").document(chatId).set(
          mapOf("lastMessage" to mapOf("isRead" to true)),
          SetOptions.merge()
        )
      } catch (e: Exception) {
        Log.w(TAG, "Failed to mark messages as read", e)
      }
    }
  }

  /**
   * Delete message for current user ("Delete for me").
   */
  suspend fun deleteMessageForMe(chatId: String, messageId: String, currentUserId: String): Result<Unit> = withContext(Dispatchers.IO) {
    val firestore = FirebaseBackendService.getFirestore()
      ?: return@withContext Result.failure(IllegalStateException("Database unavailable"))

    try {
      val docRef = firestore.collection("chats").document(chatId).collection("messages").document(messageId)
      docRef.update("deletedForUserIds", FieldValue.arrayUnion(currentUserId)).await()
      Result.success(Unit)
    } catch (e: Exception) {
      Log.e(TAG, "Failed to delete message for user", e)
      Result.failure(e)
    }
  }

  /**
   * Delete message for everyone (PRD Section 6).
   * Strictly limited to 15 minutes after message creation.
   */
  suspend fun deleteMessageForEveryone(
    chatId: String,
    messageId: String,
    senderId: String,
    createdAt: Long,
  ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
    val firestore = FirebaseBackendService.getFirestore()
      ?: return@withContext Pair(false, "Database unavailable")

    // Enforce 15-minute window
    val now = System.currentTimeMillis()
    val fifteenMinutesMillis = 15 * 60 * 1000L
    if (now - createdAt > fifteenMinutesMillis) {
      return@withContext Pair(false, "Delete for everyone is only allowed within 15 minutes of sending.")
    }

    try {
      val docRef = firestore.collection("chats").document(chatId).collection("messages").document(messageId)
      val updates = mapOf(
        "isDeletedForEveryone" to true,
        "text" to "This message was deleted",
        "mediaUrl" to "",
        "editedAt" to now,
      )
      docRef.update(updates).await()

      // Also update parent lastMessage if it matches
      firestore.collection("chats").document(chatId).set(
        mapOf("lastMessage" to mapOf("text" to "This message was deleted")),
        SetOptions.merge()
      )

      Pair(true, "Message deleted for everyone")
    } catch (e: Exception) {
      Log.e(TAG, "Failed to delete message for everyone", e)
      Pair(false, e.localizedMessage ?: "Failed to delete message")
    }
  }

  /**
   * Helper to convert Firestore DocumentSnapshot to ChatMessage.
   */
  private fun documentToChatMessage(doc: DocumentSnapshot, currentUserId: String): ChatMessage? {
    val id = doc.getString("id") ?: doc.id
    val senderId = doc.getString("senderId") ?: return null
    val receiverId = doc.getString("receiverId") ?: ""
    val senderName = doc.getString("senderName") ?: "User"
    val isDeletedForEveryone = doc.getBoolean("isDeletedForEveryone") ?: false
    val rawText = doc.getString("text") ?: ""
    val text = if (isDeletedForEveryone) "This message was deleted" else rawText
    val typeStr = doc.getString("type") ?: "TEXT"
    val mediaUrl = if (isDeletedForEveryone) null else doc.getString("mediaUrl")?.takeIf { it.isNotEmpty() }
    val replyToText = doc.getString("replyToText")?.takeIf { it.isNotEmpty() }
    val replyToSender = doc.getString("replyToSender")?.takeIf { it.isNotEmpty() }
    val createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
    val statusStr = doc.getString("status") ?: "SENT"

    val status = when (statusStr) {
      "READ" -> MessageStatus.READ
      "DELIVERED" -> MessageStatus.DELIVERED
      else -> MessageStatus.SENT
    }

    val type = try {
      MessageType.valueOf(typeStr)
    } catch (e: Exception) {
      MessageType.TEXT
    }

    // Parse reactions map: emoji -> list of userIds
    val rawReactions = doc.get("reactions") as? Map<*, *> ?: emptyMap<Any, Any>()
    val reactionsMap = mutableMapOf<String, Int>()
    var myReaction: String? = null

    rawReactions.forEach { (emojiKey, usersList) ->
      if (emojiKey is String && usersList is List<*>) {
        val count = usersList.size
        if (count > 0) {
          reactionsMap[emojiKey] = count
          if (usersList.contains(currentUserId)) {
            myReaction = emojiKey
          }
        }
      }
    }

    val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
    val timestamp = timeFormat.format(Date(createdAt))

    return ChatMessage(
      id = id,
      senderId = senderId,
      senderName = senderName,
      text = text,
      timestamp = timestamp,
      isFromMe = senderId == currentUserId,
      messageType = type,
      mediaUrl = mediaUrl,
      replyToText = replyToText,
      replyToSender = replyToSender,
      reactions = reactionsMap,
      myReaction = myReaction,
      status = status,
      isDeletedForEveryone = isDeletedForEveryone,
      createdAtMillis = createdAt,
    )
  }

  private fun formatTimeAgo(timestampMillis: Long): String {
    if (timestampMillis <= 0L) return "Now"
    val diff = System.currentTimeMillis() - timestampMillis
    return when {
      diff < 60_000L -> "Now"
      diff < 3600_000L -> "${diff / 60_000L}m"
      diff < 86400_000L -> "${diff / 3600_000L}h"
      diff < 7 * 86400_000L -> "${diff / 86400_000L}d"
      else -> {
        val sdf = SimpleDateFormat("MMM d", Locale.getDefault())
        sdf.format(Date(timestampMillis))
      }
    }
  }
}
