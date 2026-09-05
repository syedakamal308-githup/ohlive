package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Gif
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Reply
import androidx.compose.material.icons.filled.Report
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.GifItem
import com.example.data.SampleData
import com.example.model.ChatMessage
import com.example.model.GameType
import com.example.model.MessageType
import com.example.model.User
import com.example.ui.theme.NaturalBackground
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalOnBackground
import com.example.ui.theme.NaturalOnPrimary
import com.example.ui.theme.NaturalOnSurfaceVariant
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalPrimaryContainer
import com.example.ui.theme.NaturalSecondaryContainer
import com.example.ui.theme.NaturalSurface

@Composable
fun ChatScreen(
  besties: List<User>,
  chats: Map<String, List<ChatMessage>>,
  onOpenConversation: (User) -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("chat_screen_lazy_column"),
    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(20.dp),
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "Direct Messages 💬",
          style = MaterialTheme.typography.headlineLarge.copy(
            fontWeight = FontWeight.Bold,
            color = NaturalPrimary,
          ),
          modifier = Modifier.testTag("chat_title"),
        )
        Text(
          text = "End-to-end encrypted private chats with reactions & games.",
          style = MaterialTheme.typography.bodyMedium.copy(color = NaturalOnSurfaceVariant),
        )
      }
    }

    item {
      Text(
        text = "ACTIVE CONVERSATIONS",
        style = MaterialTheme.typography.labelMedium.copy(
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.2.sp,
          color = NaturalPrimary,
        ),
      )
    }

    items(besties) { user ->
      val thread = chats[user.id] ?: emptyList()
      val lastMsg = thread.lastOrNull()
      val lastText = when (lastMsg?.messageType) {
        MessageType.GAME_INVITE -> "🎮 Invited you to play ${lastMsg.gameType ?: "Game"}"
        MessageType.IMAGE -> "📷 Photo"
        MessageType.GIF -> "👾 GIF"
        MessageType.VOICE -> "🎙️ Voice Message"
        else -> lastMsg?.text ?: "Start a conversation..."
      }
      val timestamp = lastMsg?.timestamp ?: "Now"

      Card(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onOpenConversation(user) }
          .shadow(2.dp, RoundedCornerShape(18.dp), ambientColor = NaturalPrimary.copy(alpha = 0.08f))
          .testTag("chat_thread_${user.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          // Anime Avatar with Online Badge
          Box(modifier = Modifier.size(54.dp), contentAlignment = Alignment.Center) {
            Box(
              modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(NaturalSecondaryContainer),
              contentAlignment = Alignment.Center,
            ) {
              AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                  .data(user.avatarUrl)
                  .crossfade(true)
                  .build(),
                contentDescription = user.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
            }

            if (user.isOnline) {
              Box(
                modifier = Modifier
                  .size(13.dp)
                  .align(Alignment.BottomEnd)
                  .clip(CircleShape)
                  .background(Color(0xFF2A9D8F))
                  .border(2.dp, Color.White, CircleShape),
              )
            }
          }

          // Content
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "${user.name} ${user.countryFlag}",
                style = MaterialTheme.typography.titleMedium.copy(
                  fontWeight = FontWeight.Bold,
                  color = NaturalPrimary,
                ),
              )
              Text(
                text = timestamp,
                style = MaterialTheme.typography.labelSmall.copy(color = NaturalOnSurfaceVariant),
              )
            }

            Text(
              text = lastText,
              style = MaterialTheme.typography.bodyMedium.copy(color = NaturalOnSurfaceVariant),
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
fun ConversationDetailView(
  user: User,
  messages: List<ChatMessage>,
  onSendMessage: (String) -> Unit,
  onSendMedia: (MessageType, String, String?) -> Unit,
  onReactToMessage: (String, String) -> Unit,
  onAcceptGameInvite: (String) -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var textInput by remember { mutableStateOf("") }
  var showEmojiTray by remember { mutableStateOf(false) }
  var showGifPicker by remember { mutableStateOf(false) }
  var showAttachmentMenu by remember { mutableStateOf(false) }
  var selectedMessageForAction by remember { mutableStateOf<ChatMessage?>(null) }
  var activeReactionMsgId by remember { mutableStateOf<String?>(null) }

  val whatsappReactions = listOf("❤️", "👍", "😂", "😮", "😢", "🙏")

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(NaturalBackground)
      .testTag("conversation_detail_view"),
  ) {
    // Header
    Surface(
      modifier = Modifier.fillMaxWidth(),
      color = Color.White,
      shadowElevation = 3.dp,
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        IconButton(onClick = onBackClick, modifier = Modifier.testTag("chat_back_button")) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NaturalPrimary)
        }

        Box(
          modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(NaturalSecondaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
              .data(user.avatarUrl)
              .crossfade(true)
              .build(),
            contentDescription = user.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "${user.name} ${user.countryFlag}",
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Bold,
              color = NaturalPrimary,
            ),
          )
          Text(
            text = if (user.isOnline) "Active Now • E2EE Encrypted 🔒" else user.status,
            style = MaterialTheme.typography.labelSmall.copy(
              color = if (user.isOnline) Color(0xFF2A9D8F) else NaturalOnSurfaceVariant,
              fontSize = 10.sp,
            ),
          )
        }

        IconButton(
          onClick = {
            // Quick Send Game Invite
            onSendMedia(MessageType.GAME_INVITE, "Let's play Ludo 2P! 🎲", "Ludo")
          },
          modifier = Modifier.testTag("chat_quick_game_invite"),
        ) {
          Icon(Icons.Filled.SportsEsports, contentDescription = "Invite Game", tint = NaturalPrimary)
        }
      }
    }

    // Message List
    LazyColumn(
      modifier = Modifier
        .weight(1f)
        .padding(horizontal = 16.dp),
      contentPadding = PaddingValues(vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      items(messages) { message ->
        val isMe = message.isFromMe

        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = if (isMe) Alignment.End else Alignment.Start,
        ) {
          // Floating WhatsApp Reaction Bar if active
          AnimatedVisibility(visible = activeReactionMsgId == message.id) {
            Surface(
              shape = RoundedCornerShape(percent = 50),
              color = Color.White,
              shadowElevation = 6.dp,
              border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
              modifier = Modifier.padding(bottom = 6.dp),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                whatsappReactions.forEach { emoji ->
                  Text(
                    text = emoji,
                    fontSize = 22.sp,
                    modifier = Modifier
                      .clickable {
                        onReactToMessage(message.id, emoji)
                        activeReactionMsgId = null
                      }
                      .padding(4.dp),
                  )
                }
              }
            }
          }

          // Message Bubble
          Surface(
            shape = RoundedCornerShape(
              topStart = 18.dp,
              topEnd = 18.dp,
              bottomStart = if (isMe) 18.dp else 4.dp,
              bottomEnd = if (isMe) 4.dp else 18.dp,
            ),
            color = if (isMe) NaturalPrimary else Color.White,
            border = if (!isMe) androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder) else null,
            shadowElevation = 2.dp,
            modifier = Modifier
              .widthIn(max = 290.dp)
              .clickable {
                // Toggle WhatsApp reactions bar
                activeReactionMsgId = if (activeReactionMsgId == message.id) null else message.id
              }
              .testTag("chat_bubble_${message.id}"),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              when (message.messageType) {
                MessageType.IMAGE -> {
                  AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                      .data(message.mediaUrl ?: message.text)
                      .crossfade(true)
                      .build(),
                    contentDescription = "Image attachment",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(160.dp)
                      .clip(RoundedCornerShape(12.dp)),
                  )
                }

                MessageType.GIF -> {
                  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AsyncImage(
                      model = ImageRequest.Builder(LocalContext.current)
                        .data(message.mediaUrl ?: message.text)
                        .crossfade(true)
                        .build(),
                      contentDescription = "GIF",
                      contentScale = ContentScale.Crop,
                      modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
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

                MessageType.VOICE -> {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Surface(
                      shape = CircleShape,
                      color = if (isMe) NaturalOnPrimary.copy(alpha = 0.2f) else NaturalPrimaryContainer,
                      modifier = Modifier.size(36.dp),
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Icon(
                          Icons.Filled.PlayArrow,
                          contentDescription = "Play",
                          tint = if (isMe) NaturalOnPrimary else NaturalPrimary,
                        )
                      }
                    }
                    Column {
                      Text(
                        "Voice Note (${if (message.voiceDurationSec > 0) message.voiceDurationSec else 8}s)",
                        style = MaterialTheme.typography.bodySmall.copy(
                          fontWeight = FontWeight.Bold,
                          color = if (isMe) NaturalOnPrimary else NaturalPrimary,
                        ),
                      )
                      Text(
                        "|||||||||||||||||||||||||||||||||||",
                        fontSize = 10.sp,
                        color = if (isMe) NaturalOnPrimary.copy(alpha = 0.7f) else NaturalOnSurfaceVariant,
                      )
                    }
                  }
                }

                MessageType.GAME_INVITE -> {
                  Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 4.dp),
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Text("🎮", fontSize = 24.sp)
                      Column {
                        Text(
                          text = "${message.gameType ?: "Game"} Challenge!",
                          fontWeight = FontWeight.Bold,
                          color = if (isMe) NaturalOnPrimary else NaturalPrimary,
                        )
                        Text(
                          text = message.text,
                          fontSize = 12.sp,
                          color = if (isMe) NaturalOnPrimary.copy(alpha = 0.85f) else NaturalOnSurfaceVariant,
                        )
                      }
                    }

                    if (!isMe) {
                      Button(
                        onClick = { onAcceptGameInvite(message.gameType ?: "Ludo") },
                        shape = RoundedCornerShape(percent = 50),
                        colors = ButtonDefaults.buttonColors(
                          containerColor = NaturalPrimary,
                          contentColor = NaturalOnPrimary,
                        ),
                        modifier = Modifier
                          .fillMaxWidth()
                          .testTag("accept_game_invite_button"),
                      ) {
                        Text("Accept & Play Now", fontWeight = FontWeight.Bold)
                      }
                    }
                  }
                }

                else -> {
                  Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium.copy(
                      color = if (isMe) NaturalOnPrimary else NaturalOnBackground,
                    ),
                  )
                }
              }

              // Timestamp & status
              Row(
                modifier = Modifier.align(Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = message.timestamp,
                  style = MaterialTheme.typography.labelSmall.copy(
                    color = if (isMe) NaturalOnPrimary.copy(alpha = 0.75f) else NaturalOnSurfaceVariant,
                    fontSize = 10.sp,
                  ),
                )
                if (isMe) {
                  Text(
                    text = "✓✓",
                    fontSize = 10.sp,
                    color = NaturalOnPrimary.copy(alpha = 0.9f),
                  )
                }
              }
            }
          }

          // Reaction count pill chips below message
          if (message.reactions.isNotEmpty()) {
            Row(
              modifier = Modifier
                .padding(top = 2.dp)
                .clickable {
                  activeReactionMsgId = message.id
                },
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              message.reactions.forEach { (emoji, count) ->
                Surface(
                  shape = RoundedCornerShape(percent = 50),
                  color = Color.White,
                  border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
                  shadowElevation = 1.dp,
                ) {
                  Text(
                    text = "$emoji $count",
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                  )
                }
              }
            }
          }
        }
      }
    }

    // Emoji Picker Drawer Tray
    AnimatedVisibility(visible = showEmojiTray) {
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .height(200.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
      ) {
        Column(modifier = Modifier.padding(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              "EMOJIS & REACTIONS",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = NaturalPrimary,
              ),
            )
            IconButton(onClick = { showEmojiTray = false }) {
              Icon(Icons.Filled.Close, contentDescription = "Close", tint = NaturalOnSurfaceVariant)
            }
          }

          LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            items(SampleData.emojiCategories.values.flatten().distinct()) { emoji ->
              Text(
                text = emoji,
                fontSize = 24.sp,
                modifier = Modifier
                  .clickable {
                    textInput += emoji
                  }
                  .padding(4.dp),
              )
            }
          }
        }
      }
    }

    // GIF Picker Drawer
    AnimatedVisibility(visible = showGifPicker) {
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .height(210.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
      ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              "TRENDING ANIME & REACTION GIFS",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = NaturalPrimary,
              ),
            )
            IconButton(onClick = { showGifPicker = false }) {
              Icon(Icons.Filled.Close, contentDescription = "Close")
            }
          }

          LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(SampleData.sampleGifs) { gif ->
              Card(
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .width(130.dp)
                  .height(130.dp)
                  .clickable {
                    onSendMedia(MessageType.GIF, gif.title, gif.url)
                    showGifPicker = false
                  },
              ) {
                Box {
                  AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                      .data(gif.url)
                      .crossfade(true)
                      .build(),
                    contentDescription = gif.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                  )
                  Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = Color.Black.copy(alpha = 0.6f),
                    modifier = Modifier
                      .align(Alignment.BottomStart)
                      .padding(4.dp),
                  ) {
                    Text(
                      gif.title,
                      color = Color.White,
                      fontSize = 8.sp,
                      modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                      maxLines = 1,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    // Rich Composer Bar
    Surface(
      modifier = Modifier.fillMaxWidth(),
      color = Color.White,
      shadowElevation = 6.dp,
    ) {
      Column {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          // Emoji Button
          IconButton(
            onClick = {
              showEmojiTray = !showEmojiTray
              showGifPicker = false
            },
            modifier = Modifier.size(38.dp),
          ) {
            Icon(Icons.Filled.EmojiEmotions, contentDescription = "Emoji", tint = NaturalPrimary)
          }

          // GIF Button
          IconButton(
            onClick = {
              showGifPicker = !showGifPicker
              showEmojiTray = false
            },
            modifier = Modifier.size(38.dp),
          ) {
            Icon(Icons.Filled.Gif, contentDescription = "GIF", tint = NaturalPrimary)
          }

          // Attachment Button
          Box {
            IconButton(
              onClick = { showAttachmentMenu = true },
              modifier = Modifier.size(38.dp),
            ) {
              Icon(Icons.Filled.AttachFile, contentDescription = "Attach", tint = NaturalPrimary)
            }

            DropdownMenu(
              expanded = showAttachmentMenu,
              onDismissRequest = { showAttachmentMenu = false },
            ) {
              DropdownMenuItem(
                text = { Text("📷 Send Image") },
                onClick = {
                  onSendMedia(
                    MessageType.IMAGE,
                    "https://images.unsplash.com/photo-1517849845537-4d257902454a?w=400",
                    "https://images.unsplash.com/photo-1517849845537-4d257902454a?w=400",
                  )
                  showAttachmentMenu = false
                },
              )
              DropdownMenuItem(
                text = { Text("♟️ Challenge to Chess (1v1)") },
                onClick = {
                  onSendMedia(MessageType.GAME_INVITE, "Ready for a 1v1 Chess duel?", "Chess")
                  showAttachmentMenu = false
                },
              )
              DropdownMenuItem(
                text = { Text("🎲 Challenge to Ludo (2P)") },
                onClick = {
                  onSendMedia(MessageType.GAME_INVITE, "Join my 2P Ludo game! 🎲", "Ludo")
                  showAttachmentMenu = false
                },
              )
              DropdownMenuItem(
                text = { Text("⭕❌ Challenge to Tic-Tac-Toe") },
                onClick = {
                  onSendMedia(MessageType.GAME_INVITE, "Ready for a Tic-Tac-Toe duel? ⭕❌", "Tic-Tac-Toe")
                  showAttachmentMenu = false
                },
              )
              DropdownMenuItem(
                text = { Text("🎙️ Send Audio Waveform") },
                onClick = {
                  onSendMedia(MessageType.VOICE, "Audio note (0:12)", null)
                  showAttachmentMenu = false
                },
              )
            }
          }

          // Text Field
          OutlinedTextField(
            value = textInput,
            onValueChange = { textInput = it },
            placeholder = { Text("Message...") },
            shape = RoundedCornerShape(percent = 50),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NaturalPrimary,
              unfocusedBorderColor = NaturalCardBorder,
              focusedContainerColor = NaturalSecondaryContainer,
              unfocusedContainerColor = NaturalSecondaryContainer,
            ),
            modifier = Modifier
              .weight(1f)
              .testTag("chat_message_input"),
            singleLine = true,
          )

          // Send / Voice button
          if (textInput.isNotBlank()) {
            IconButton(
              onClick = {
                onSendMessage(textInput.trim())
                textInput = ""
              },
              modifier = Modifier
                .size(42.dp)
                .background(NaturalPrimary, CircleShape)
                .testTag("chat_send_button"),
            ) {
              Icon(Icons.Filled.Send, contentDescription = "Send", tint = NaturalOnPrimary, modifier = Modifier.size(18.dp))
            }
          } else {
            IconButton(
              onClick = {
                onSendMedia(MessageType.VOICE, "Voice memo (0:09)", null)
              },
              modifier = Modifier
                .size(42.dp)
                .background(NaturalPrimaryContainer, CircleShape)
                .testTag("chat_voice_button"),
            ) {
              Icon(Icons.Filled.Mic, contentDescription = "Voice note", tint = NaturalPrimary, modifier = Modifier.size(20.dp))
            }
          }
        }
      }
    }
  }
}
