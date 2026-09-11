package com.example.data

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.model.ChatMessage
import com.example.model.User

/**
 * System Notification Service for Olive Messenger (PRD Part 5 - Section 12).
 * Posts notifications when new messages are received from accepted friends.
 * Strictly guarantees that blocked users NEVER trigger notifications.
 */
object NotificationService {
  private const val TAG = "NotificationService"
  private const val CHANNEL_ID = "olive_messages_channel"
  private const val CHANNEL_NAME = "Olive Chat Messages"
  private const val CHANNEL_DESC = "Notifications for private incoming messages from friends"

  fun createNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val importance = NotificationManager.IMPORTANCE_HIGH
      val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
        description = CHANNEL_DESC
        enableLights(true)
        enableVibration(true)
      }
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
      manager?.createNotificationChannel(channel)
    }
  }

  fun showMessageNotification(
    context: Context,
    sender: User,
    message: ChatMessage,
    isBlocked: Boolean,
  ) {
    // PRD Section 12: Blocked users ki notifications kabhi show na hon.
    if (isBlocked) {
      Log.d(TAG, "Suppressed notification: sender ${sender.id} is blocked")
      return
    }

    try {
      createNotificationChannel(context)

      val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra("target_chat_user_id", sender.id)
      }

      val pendingIntent = PendingIntent.getActivity(
        context,
        sender.id.hashCode(),
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
      )

      val contentText = when {
        message.replyToText != null -> "Replied: ${message.text}"
        message.text.isNotBlank() -> message.text
        message.mediaUrl != null -> "📷 Sent a photo"
        else -> "New message"
      }

      val builder = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle(sender.name)
        .setContentText(contentText)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .setContentIntent(pendingIntent)

      val notificationManager = NotificationManagerCompat.from(context)
      try {
        notificationManager.notify(sender.id.hashCode(), builder.build())
      } catch (se: SecurityException) {
        Log.w(TAG, "Notification permission not granted", se)
      }
    } catch (e: Exception) {
      Log.e(TAG, "Failed to display notification", e)
    }
  }

  fun cancelNotification(context: Context, senderId: String) {
    try {
      val notificationManager = NotificationManagerCompat.from(context)
      notificationManager.cancel(senderId.hashCode())
    } catch (e: Exception) {
      Log.e(TAG, "Failed to cancel notification", e)
    }
  }
}
