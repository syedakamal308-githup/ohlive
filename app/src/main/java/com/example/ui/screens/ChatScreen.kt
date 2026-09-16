package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Gif
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Reply
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.GifItem
import com.example.data.SampleData
import com.example.model.ChatConversation
import com.example.model.ChatMessage
import com.example.model.GameType
import com.example.model.MessageStatus
import com.example.model.MessageType
import com.example.model.RelationshipLevel
import com.example.model.User
import com.example.ui.theme.NaturalBackground
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalOnBackground
import com.example.ui.theme.NaturalOnPrimary
import com.example.ui.theme.NaturalOnSurfaceVariant
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalPrimaryContainer
import com.example.ui.theme.NaturalSecondaryContainer
import com.example.ui.theme.NaturalSurfaceContainerHigh

/**
 * ChatScreen (PRD Part 5).
 * Direct wrapper that supports listing chat threads or delegating to ChatListScreen.
 */
@Composable
fun ChatScreen(
  conversations: List<ChatConversation> = emptyList(),
  besties: List<User>,
  chats: Map<String, List<ChatMessage>>,
  onOpenConversation: (User) -> Unit,
  onOpenCallHistory: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  ChatListScreen(
    conversations = conversations,
    availableFriends = besties,
    onOpenConversation = onOpenConversation,
    onOpenCallHistory = onOpenCallHistory,
    modifier = modifier,
  )
}

/**
 * Real-Time 1-to-1 Conversation View (PRD Part 5 - Section 3 through 12).
 * - Real Firestore real-time messaging
 * - Read receipts (✓, ✓✓, ✓✓ Read)
 * - Message reactions (❤️, 😂, 😮, 😢, 👍, 🔥)
 * - Reply quote previews
 * - Photo attachments with Android Photo Picker
 * - Typing indicators
 * - Message actions: Reply, Copy, Delete for me, Delete for everyone (15-min limit)
 * - Voice Calling button (Part 6 preparation with WebRTC status)
 * - Block enforcement
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ConversationDetailView(
  user: User,
  messages: List<ChatMessage>,
  isBlocked: Boolean = false,
  isOtherUserTyping: Boolean = false,
  replyingToMessage: ChatMessage? = null,
  onSendMessage: (String) -> Unit,
  onSendMedia: (MessageType, String, String?) -> Unit,
  onReactToMessage: (String, String) -> Unit,
  onReplyToMessage: (ChatMessage?) -> Unit = {},
  onDeleteMessage: (messageId: String, forEveryone: Boolean, createdAtMillis: Long) -> Unit = { _, _, _ -> },
  onClearChat: () -> Unit = {},
  onBlockUser: () -> Unit = {},
  onViewProfile: () -> Unit = {},
  onVoiceCallClick: () -> Unit = {},
  onVideoCallClick: () -> Unit = {},
  onTypingStatusChanged: (Boolean) -> Unit = {},
  onAcceptGameInvite: (String) -> Unit = {},
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var textInput by remember { mutableStateOf("") }
  var showEmojiTray by remember { mutableStateOf(false) }
  var showGifPicker by remember { mutableStateOf(false) }
  var showMoreMenu by remember { mutableStateOf(false) }
  var selectedMessageForAction by remember { mutableStateOf<ChatMessage?>(null) }
  var showVoiceCallInfoDialog by remember { mutableStateOf(false) }
  var previewImageUrl by remember { mutableStateOf<String?>(null) }

  val listState = rememberLazyListState()
  val reactionEmojis = listOf("❤️", "😂", "😮", "😢", "👍", "🔥")

  // Auto-scroll to latest message
  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.size - 1)
    }
  }

  // Android Photo Picker launcher (zero broad permissions needed)
  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    if (uri != null) {
      onSendMedia(MessageType.IMAGE, "Sent a photo", uri.toString())
    }
  }

  // Voice Call Info Dialog (PRD Section 18: Voice Call Preparation for Part 6)
  if (showVoiceCallInfoDialog) {
    AlertDialog(
      onDismissRequest = { showVoiceCallInfoDialog = false },
      shape = RoundedCornerShape(24.dp),
      containerColor = com.example.ui.theme.DarkOliveSecondary,
      title = {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Filled.Call, contentDescription = null, tint = NaturalPrimary)
          Text("Voice Calling (Part 6)", fontWeight = FontWeight.Bold, color = NaturalPrimary, fontSize = 18.sp)
        }
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Connected to WebRTC Voice Engine with ${user.name}.",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
          )
          Text(
            text = "Full duplex P2P audio calling and noise suppression are primed and ready for activation in Part 6.",
            style = MaterialTheme.typography.bodySmall.copy(color = NaturalOnSurfaceVariant),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            showVoiceCallInfoDialog = false
            onVoiceCallClick()
          },
          colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
          shape = RoundedCornerShape(percent = 50),
        ) {
          Text("OK")
        }
      },
    )
  }

  // Image full preview dialog
  if (previewImageUrl != null) {
    AlertDialog(
      onDismissRequest = { previewImageUrl = null },
      shape = RoundedCornerShape(16.dp),
      containerColor = Color.Black,
      text = {
        Box(modifier = Modifier.fillMaxWidth().height(360.dp), contentAlignment = Alignment.Center) {
          AsyncImage(
            model = ImageRequest.Builder(context).data(previewImageUrl).crossfade(true).build(),
            contentDescription = "Full Preview",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
          )
        }
      },
      confirmButton = {
        OutlinedButton(onClick = { previewImageUrl = null }) {
          Text("Close", color = Color.White)
        }
      },
    )
  }

  // Message Action Bottom Sheet/Dialog (PRD Section 6: Reply, Copy, React, Delete)
  if (selectedMessageForAction != null) {
    val targetMsg = selectedMessageForAction!!
    val isMyMsg = targetMsg.isFromMe
    val isWithin15Mins = System.currentTimeMillis() - targetMsg.createdAtMillis <= 15 * 60 * 1000L

    AlertDialog(
      onDismissRequest = { selectedMessageForAction = null },
      shape = RoundedCornerShape(24.dp),
      containerColor = com.example.ui.theme.DarkOliveSecondary,
      title = {
        Text("Message Options", fontWeight = FontWeight.Bold, color = NaturalPrimary, fontSize = 18.sp)
      },
      text = {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          // Quick Reaction Row
          Text("React", style = MaterialTheme.typography.labelMedium.copy(color = NaturalOnSurfaceVariant))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
          ) {
            reactionEmojis.forEach { emoji ->
              Text(
                text = emoji,
                fontSize = 24.sp,
                modifier = Modifier
                  .clip(CircleShape)
                  .clickable {
                    onReactToMessage(targetMsg.id, emoji)
                    selectedMessageForAction = null
                  }
                  .padding(4.dp),
              )
            }
          }

          Spacer(modifier = Modifier.height(4.dp))

          // Reply option
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .clickable {
                onReplyToMessage(targetMsg)
                selectedMessageForAction = null
              }
              .padding(vertical = 10.dp, horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(Icons.Filled.Reply, contentDescription = "Reply", tint = NaturalPrimary)
            Text("Reply", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
          }

          // Copy text option
          if (targetMsg.text.isNotBlank() && !targetMsg.isDeletedForEveryone) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable {
                  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                  val clip = ClipData.newPlainText("Olive Message", targetMsg.text)
                  clipboard.setPrimaryClip(clip)
                  Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                  selectedMessageForAction = null
                }
                .padding(vertical = 10.dp, horizontal = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(Icons.Filled.ContentCopy, contentDescription = "Copy", tint = NaturalPrimary)
              Text("Copy Text", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
          }

          // Delete for me
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .clickable {
                onDeleteMessage(targetMsg.id, false, targetMsg.createdAtMillis)
                selectedMessageForAction = null
              }
              .padding(vertical = 10.dp, horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(Icons.Filled.Delete, contentDescription = "Delete for me", tint = Color(0xFFBA1A1A))
            Text("Delete for me", fontWeight = FontWeight.SemiBold, color = Color(0xFFBA1A1A), fontSize = 14.sp)
          }

          // Delete for everyone (PRD Section 6: Available for own messages within 15 minutes)
          if (isMyMsg && !targetMsg.isDeletedForEveryone) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable(enabled = isWithin15Mins) {
                  onDeleteMessage(targetMsg.id, true, targetMsg.createdAtMillis)
                  selectedMessageForAction = null
                }
                .padding(vertical = 10.dp, horizontal = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                Icons.Filled.DeleteForever,
                contentDescription = "Delete for everyone",
                tint = if (isWithin15Mins) Color(0xFFBA1A1A) else Color.Gray,
              )
              Column {
                Text(
                  "Delete for everyone",
                  fontWeight = FontWeight.SemiBold,
                  color = if (isWithin15Mins) Color(0xFFBA1A1A) else Color.Gray,
                  fontSize = 14.sp,
                )
                if (!isWithin15Mins) {
                  Text(
                    "Only allowed within 15 minutes of sending",
                    fontSize = 11.sp,
                    color = NaturalOnSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      },
      confirmButton = {
        OutlinedButton(onClick = { selectedMessageForAction = null }) {
          Text("Cancel")
        }
      },
    )
  }

  // GIF Picker Dialog
  if (showGifPicker) {
    GifPickerDialog(
      onDismiss = { showGifPicker = false },
      onGifSelected = { gifUrl ->
        showGifPicker = false
        onSendMedia(MessageType.GIF, "GIF", gifUrl)
      },
    )
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .testTag("conversation_detail_view"),
  ) {
    // Header Bar (PRD Section 3)
    Surface(
      modifier = Modifier.fillMaxWidth(),
      color = com.example.ui.theme.DarkOliveSecondary,
      shadowElevation = 3.dp,
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        IconButton(onClick = onBackClick, modifier = Modifier.testTag("chat_back_button")) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NaturalPrimary)
        }

        // Avatar with Online dot
        Box(
          modifier = Modifier.size(44.dp),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(CircleShape)
              .background(NaturalSecondaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            AsyncImage(
              model = ImageRequest.Builder(context).data(user.avatarUrl).crossfade(true).build(),
              contentDescription = user.name,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          }

          if (user.isOnline) {
            Box(
              modifier = Modifier
                .size(11.dp)
                .align(Alignment.BottomEnd)
                .clip(CircleShape)
                .background(Color(0xFF2A9D8F))
                .border(1.5.dp, Color.White, CircleShape),
            )
          }
        }

        // User info & Relationship Badge
        Column(
          modifier = Modifier
            .weight(1f)
            .clickable { onViewProfile() },
          verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = user.name,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = NaturalPrimary),
              maxLines = 1,
            )
            // Relationship badge (PRD Section 3)
            when (user.relationshipLevel) {
              RelationshipLevel.BESTIE -> Text("⭐", fontSize = 12.sp)
              RelationshipLevel.CLOSE_FRIEND -> Text("💚", fontSize = 12.sp)
              else -> {}
            }
          }

          Text(
            text = if (isOtherUserTyping) "typing•••" else if (user.isOnline) "🟢 Online" else user.lastSeen,
            style = MaterialTheme.typography.labelSmall.copy(
              color = if (isOtherUserTyping || user.isOnline) Color(0xFF2A9D8F) else NaturalOnSurfaceVariant,
              fontWeight = if (isOtherUserTyping) FontWeight.Bold else FontWeight.Normal,
              fontSize = 11.sp,
            ),
          )
        }

        // Voice Call button (PRD Section 2)
        IconButton(
          onClick = onVoiceCallClick,
          modifier = Modifier.testTag("chat_voice_call_btn"),
        ) {
          Icon(Icons.Filled.Call, contentDescription = "Voice Call", tint = NaturalPrimary)
        }

        // Video Call button (PRD Section 3)
        IconButton(
          onClick = onVideoCallClick,
          modifier = Modifier.testTag("chat_video_call_btn"),
        ) {
          Icon(Icons.Filled.Videocam, contentDescription = "Video Call", tint = NaturalPrimary)
        }

        // More Menu
        Box {
          IconButton(onClick = { showMoreMenu = true }) {
            Icon(Icons.Filled.MoreVert, contentDescription = "More", tint = NaturalPrimary)
          }
          DropdownMenu(
            expanded = showMoreMenu,
            onDismissRequest = { showMoreMenu = false },
          ) {
            DropdownMenuItem(
              text = { Text("View Profile") },
              onClick = {
                showMoreMenu = false
                onViewProfile()
              },
              leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
            )
            DropdownMenuItem(
              text = { Text("Clear Chat") },
              onClick = {
                showMoreMenu = false
                onClearChat()
              },
              leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null) },
            )
            DropdownMenuItem(
              text = { Text("Block User", color = Color(0xFFBA1A1A)) },
              onClick = {
                showMoreMenu = false
                onBlockUser()
              },
              leadingIcon = { Icon(Icons.Filled.Block, contentDescription = null, tint = Color(0xFFBA1A1A)) },
            )
          }
        }
      }
    }

    // Message List (PRD Section 4 & 5)
    LazyColumn(
      state = listState,
      modifier = Modifier
        .weight(1f)
        .padding(horizontal = 14.dp),
      contentPadding = PaddingValues(top = 12.dp, bottom = 8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      // E2EE Info banner at top of chat
      item {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
          contentAlignment = Alignment.Center,
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = NaturalSecondaryContainer.copy(alpha = 0.7f),
            border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(12.dp), tint = NaturalPrimary)
              Text(
                "Messages are end-to-end encrypted with Olive",
                fontSize = 11.sp,
                color = NaturalOnSurfaceVariant,
              )
            }
          }
        }
      }

      items(messages, key = { it.id }) { message ->
        val isMe = message.isFromMe

        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = if (isMe) Alignment.End else Alignment.Start,
        ) {
          // Message Bubble
          Surface(
            shape = RoundedCornerShape(
              topStart = 18.dp,
              topEnd = 18.dp,
              bottomStart = if (isMe) 18.dp else 4.dp,
              bottomEnd = if (isMe) 4.dp else 18.dp,
            ),
            color = if (isMe) com.example.ui.theme.DarkOliveAccent else com.example.ui.theme.DarkOliveSecondary,
            border = if (!isMe) androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder) else null,
            shadowElevation = 1.dp,
            modifier = Modifier
              .widthIn(max = 290.dp)
              .combinedClickable(
                onClick = {
                  if (message.messageType == MessageType.IMAGE && message.mediaUrl != null) {
                    previewImageUrl = message.mediaUrl
                  }
                },
                onLongClick = {
                  selectedMessageForAction = message
                },
              )
              .testTag("chat_bubble_${message.id}"),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              // Reply preview inside bubble (PRD Section 5)
              if (message.replyToText != null && message.replyToText.isNotBlank()) {
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = if (isMe) Color.Black.copy(alpha = 0.15f) else NaturalSecondaryContainer,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Box(
                      modifier = Modifier
                        .width(3.dp)
                        .height(26.dp)
                        .background(if (isMe) Color.White else NaturalPrimary, RoundedCornerShape(2.dp))
                    )
                    Column {
                      Text(
                        text = message.replyToSender ?: "Reply",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = if (isMe) Color.White else NaturalPrimary,
                      )
                      Text(
                        text = message.replyToText,
                        fontSize = 11.sp,
                        maxLines = 1,
                        color = if (isMe) Color.White.copy(alpha = 0.8f) else NaturalOnSurfaceVariant,
                      )
                    }
                  }
                }
              }

              // Message Content
              if (message.isDeletedForEveryone) {
                Text(
                  text = "🚫 This message was deleted",
                  style = MaterialTheme.typography.bodyMedium.copy(
                    fontStyle = FontStyle.Italic,
                    color = if (isMe) Color.White.copy(alpha = 0.7f) else NaturalOnSurfaceVariant,
                  ),
                )
              } else {
                when (message.messageType) {
                  MessageType.IMAGE -> {
                    AsyncImage(
                      model = ImageRequest.Builder(context)
                        .data(message.mediaUrl ?: message.text)
                        .crossfade(true)
                        .build(),
                      contentDescription = "Image message",
                      contentScale = ContentScale.Crop,
                      modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    )
                  }

                  MessageType.GIF -> {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                      AsyncImage(
                        model = ImageRequest.Builder(context)
                          .data(message.mediaUrl ?: message.text)
                          .crossfade(true)
                          .build(),
                        contentDescription = "GIF message",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                          .fillMaxWidth()
                          .height(150.dp)
                          .clip(RoundedCornerShape(12.dp)),
                      )
                      Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = Color.Black.copy(alpha = 0.6f),
                      ) {
                        Text(
                          "GIF",
                          color = Color.White,
                          fontSize = 9.sp,
                          fontWeight = FontWeight.Bold,
                          modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                        )
                      }
                    }
                  }

                  MessageType.GAME_INVITE -> {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Icon(
                        Icons.Filled.SportsEsports,
                        contentDescription = null,
                        tint = if (isMe) Color.White else NaturalPrimary,
                      )
                      Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium.copy(
                          color = if (isMe) Color.White else NaturalOnBackground,
                          fontWeight = FontWeight.SemiBold,
                        ),
                      )
                    }
                  }

                  else -> {
                    Text(
                      text = message.text,
                      style = MaterialTheme.typography.bodyMedium.copy(
                        color = if (isMe) Color.White else NaturalOnBackground,
                      ),
                    )
                  }
                }
              }

              // Footer: Timestamp + Read Receipts (PRD Section 10)
              Row(
                modifier = Modifier.align(Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = message.timestamp,
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    color = if (isMe) Color.White.copy(alpha = 0.7f) else NaturalOnSurfaceVariant,
                  ),
                )

                if (isMe) {
                  when (message.status) {
                    MessageStatus.READ -> {
                      Icon(
                        Icons.Filled.DoneAll,
                        contentDescription = "Read",
                        modifier = Modifier.size(13.dp),
                        tint = Color(0xFF64FFDA), // Colored double check for Read
                      )
                    }
                    MessageStatus.DELIVERED -> {
                      Icon(
                        Icons.Filled.DoneAll,
                        contentDescription = "Delivered",
                        modifier = Modifier.size(13.dp),
                        tint = Color.White.copy(alpha = 0.7f),
                      )
                    }
                    else -> {
                      Icon(
                        Icons.Filled.Check,
                        contentDescription = "Sent",
                        modifier = Modifier.size(13.dp),
                        tint = Color.White.copy(alpha = 0.7f),
                      )
                    }
                  }
                }
              }
            }
          }

          // Reactions Badges below Bubble (PRD Section 7)
          if (message.reactions.isNotEmpty()) {
            LazyRow(
              modifier = Modifier.padding(top = 2.dp, start = if (isMe) 0.dp else 6.dp, end = if (isMe) 6.dp else 0.dp),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              items(message.reactions.entries.toList()) { (emoji, count) ->
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = Color.White,
                  border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
                  shadowElevation = 1.dp,
                  modifier = Modifier.clickable { onReactToMessage(message.id, emoji) },
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                  ) {
                    Text(emoji, fontSize = 12.sp)
                    if (count > 1) {
                      Text("$count", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NaturalPrimary)
                    }
                  }
                }
              }
            }
          }
        }
      }

      // Real-time typing indicator at bottom of messages (PRD Section 8)
      if (isOtherUserTyping) {
        item {
          Row(
            modifier = Modifier.padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Box(
              modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(NaturalSecondaryContainer),
              contentAlignment = Alignment.Center,
            ) {
              Text("💬", fontSize = 12.sp)
            }
            Text(
              "${user.name} is typing•••",
              style = MaterialTheme.typography.bodySmall.copy(
                color = Color(0xFF2A9D8F),
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.SemiBold,
              ),
            )
          }
        }
      }
    }

    // Block Enforcement Banner (PRD Section 2: If blocked, chat cannot send new messages)
    if (isBlocked) {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFFFFEBEE),
        shadowElevation = 2.dp,
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(Icons.Filled.Block, contentDescription = null, tint = Color(0xFFBA1A1A))
          Text(
            "You cannot send messages to this conversation because of block settings.",
            color = Color(0xFFBA1A1A),
            fontSize = 13.sp,
          )
        }
      }
    } else {
      // Input Section with Reply Bar, Emoji tray & Attachment controls
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(com.example.ui.theme.DarkOliveSecondary)
          .shadow(6.dp),
      ) {
        // Reply Quote Preview Bar (PRD Section 5)
        AnimatedVisibility(visible = replyingToMessage != null) {
          if (replyingToMessage != null) {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              color = NaturalSecondaryContainer,
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  modifier = Modifier.weight(1f),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(Icons.Filled.Reply, contentDescription = null, tint = NaturalPrimary, modifier = Modifier.size(18.dp))
                  Column {
                    Text(
                      text = "Replying to ${if (replyingToMessage.isFromMe) "You" else replyingToMessage.senderName}",
                      fontWeight = FontWeight.Bold,
                      fontSize = 12.sp,
                      color = NaturalPrimary,
                    )
                    Text(
                      text = replyingToMessage.text.ifEmpty { "Attachment" },
                      fontSize = 11.sp,
                      maxLines = 1,
                      color = NaturalOnSurfaceVariant,
                    )
                  }
                }

                IconButton(
                  onClick = { onReplyToMessage(null) },
                  modifier = Modifier.size(24.dp),
                ) {
                  Icon(Icons.Filled.Close, contentDescription = "Cancel reply", tint = NaturalOnSurfaceVariant, modifier = Modifier.size(16.dp))
                }
              }
            }
          }
        }

        // Emoji Tray Picker
        AnimatedVisibility(visible = showEmojiTray) {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            color = com.example.ui.theme.DarkOliveSecondary,
            border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
          ) {
            LazyVerticalGrid(
              columns = GridCells.Fixed(7),
              modifier = Modifier
                .height(180.dp)
                .padding(8.dp),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              val emojis = listOf(
                "😊", "😂", "🥰", "😍", "😎", "🤔", "🥺",
                "😭", "🔥", "👍", "❤️", "✨", "🎉", "🙏",
                "🥳", "😴", "🤝", "💯", "🚀", "🌸", "🍕",
                "🎮", "🎲", "☕", "🥑", "🌿", "⭐", "💬"
              )
              items(emojis) { emoji ->
                Box(
                  modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                      if (textInput.length + emoji.length <= 2000) {
                        textInput += emoji
                      }
                    },
                  contentAlignment = Alignment.Center,
                ) {
                  Text(emoji, fontSize = 22.sp)
                }
              }
            }
          }
        }

        // Input Action Bar
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          // Emoji Button
          IconButton(
            onClick = { showEmojiTray = !showEmojiTray },
            modifier = Modifier.size(36.dp),
          ) {
            Icon(
              Icons.Filled.EmojiEmotions,
              contentDescription = "Emojis",
              tint = if (showEmojiTray) NaturalPrimary else NaturalOnSurfaceVariant,
            )
          }

          // GIF Button
          IconButton(
            onClick = { showGifPicker = true },
            modifier = Modifier.size(36.dp),
          ) {
            Icon(Icons.Filled.Gif, contentDescription = "GIFs", tint = NaturalOnSurfaceVariant)
          }

          // Photo Picker Button
          IconButton(
            onClick = {
              photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
              )
            },
            modifier = Modifier.size(36.dp),
          ) {
            Icon(Icons.Filled.Image, contentDescription = "Send Photo", tint = NaturalOnSurfaceVariant)
          }

          // Outlined Message Text Field (PRD Section 22: Enforces max 2,000 chars)
          OutlinedTextField(
            value = textInput,
            onValueChange = { newText ->
              if (newText.length <= 2000) {
                textInput = newText
                onTypingStatusChanged(newText.isNotEmpty())
              }
            },
            placeholder = { Text("Type a message...", fontSize = 13.sp) },
            maxLines = 4,
            shape = RoundedCornerShape(22.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NaturalPrimary,
              unfocusedBorderColor = NaturalCardBorder,
              focusedContainerColor = NaturalSecondaryContainer.copy(alpha = 0.5f),
              unfocusedContainerColor = NaturalSecondaryContainer.copy(alpha = 0.5f),
            ),
            modifier = Modifier
              .weight(1f)
              .testTag("chat_input_field"),
          )

          // Send Button
          val canSend = textInput.trim().isNotEmpty()
          IconButton(
            onClick = {
              if (canSend) {
                onSendMessage(textInput.trim())
                textInput = ""
                showEmojiTray = false
                onTypingStatusChanged(false)
              }
            },
            enabled = canSend,
            modifier = Modifier
              .size(40.dp)
              .clip(CircleShape)
              .background(if (canSend) NaturalPrimary else NaturalCardBorder)
              .testTag("chat_send_button"),
          ) {
            Icon(
              Icons.Filled.Send,
              contentDescription = "Send",
              tint = if (canSend) Color.White else NaturalOnSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
        }

        // Live Character counter if approaching 2,000 char limit
        if (textInput.length >= 1800) {
          Text(
            text = "${textInput.length} / 2000",
            fontSize = 10.sp,
            color = if (textInput.length >= 2000) Color(0xFFBA1A1A) else NaturalOnSurfaceVariant,
            modifier = Modifier
              .align(Alignment.End)
              .padding(end = 16.dp, bottom = 4.dp),
          )
        }
      }
    }
  }
}

/**
 * GIF Picker Dialog with Category tabs.
 */
@Composable
fun GifPickerDialog(
  onDismiss: () -> Unit,
  onGifSelected: (String) -> Unit,
) {
  var selectedCategory by remember { mutableStateOf("Trending") }
  val categories = listOf("Trending", "Anime", "Happy", "Laugh", "Dance", "GG")

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(24.dp),
    containerColor = com.example.ui.theme.DarkOliveSecondary,
    title = {
      Text("Select a GIF", fontWeight = FontWeight.Bold, color = NaturalPrimary, fontSize = 18.sp)
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .height(340.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(categories) { cat ->
            Surface(
              shape = RoundedCornerShape(percent = 50),
              color = if (selectedCategory == cat) NaturalPrimary else NaturalSecondaryContainer,
              modifier = Modifier.clickable { selectedCategory = cat },
            ) {
              Text(
                text = cat,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (selectedCategory == cat) Color.White else NaturalPrimary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              )
            }
          }
        }

        val filteredGifs: List<GifItem> = remember(selectedCategory) {
          SampleData.sampleGifs.filter {
            if (selectedCategory == "Trending") true else it.title.contains(selectedCategory, ignoreCase = true)
          }.ifEmpty { SampleData.sampleGifs }
        }

        LazyVerticalGrid(
          columns = GridCells.Fixed(2),
          modifier = Modifier.fillMaxSize(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(filteredGifs, key = { it.id }) { gif: GifItem ->
            Card(
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .clickable { onGifSelected(gif.url) },
            ) {
              AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(gif.url).crossfade(true).build(),
                contentDescription = gif.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
            }
          }
        }
      }
    },
    confirmButton = {
      OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(percent = 50)) {
        Text("Cancel")
      }
    },
  )
}
