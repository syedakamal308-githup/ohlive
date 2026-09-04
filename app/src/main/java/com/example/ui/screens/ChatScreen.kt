package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.model.ChatMessage
import com.example.model.User
import com.example.ui.theme.OliveBackground
import com.example.ui.theme.OliveOnPrimary
import com.example.ui.theme.OliveOnSurface
import com.example.ui.theme.OliveOnSurfaceVariant
import com.example.ui.theme.OliveOutline
import com.example.ui.theme.OliveOutlineVariant
import com.example.ui.theme.OlivePrimary
import com.example.ui.theme.OlivePrimaryContainer
import com.example.ui.theme.OliveSecondaryContainer
import com.example.ui.theme.OliveSecondaryFixed
import com.example.ui.theme.OliveSurfaceContainerLow
import com.example.ui.theme.OliveSurfaceContainerLowest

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
    contentPadding = PaddingValues(
      start = 20.dp,
      end = 20.dp,
      top = 16.dp,
      bottom = 96.dp,
    ),
    verticalArrangement = Arrangement.spacedBy(20.dp),
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "Direct Messages",
          style = MaterialTheme.typography.headlineLarge.copy(
            fontWeight = FontWeight.Bold,
            color = OlivePrimary,
          ),
          modifier = Modifier.testTag("chat_title"),
        )
        Text(
          text = "Catch up with your lounge besties and shared rooms.",
          style = MaterialTheme.typography.bodyMedium.copy(
            color = OliveOnSurfaceVariant,
          ),
        )
      }
    }

    item {
      Text(
        text = "ACTIVE BESTIES",
        style = MaterialTheme.typography.labelMedium.copy(
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.2.sp,
          color = OliveOutline,
        ),
      )
    }

    items(besties) { user ->
      val thread = chats[user.id] ?: emptyList()
      val lastMessage = thread.lastOrNull()?.text ?: "Start a conversation..."
      val timestamp = thread.lastOrNull()?.timestamp ?: "Now"

      Card(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onOpenConversation(user) }
          .shadow(
            elevation = 3.dp,
            shape = RoundedCornerShape(18.dp),
            ambientColor = OlivePrimary.copy(alpha = 0.10f),
          )
          .testTag("chat_thread_${user.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
          containerColor = OliveSurfaceContainerLowest,
        ),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          // Avatar with online status
          Box(
            modifier = Modifier.size(52.dp),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(OliveSecondaryContainer),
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
                  .size(14.dp)
                  .align(Alignment.BottomEnd)
                  .clip(CircleShape)
                  .background(OlivePrimary),
              )
            }
          }

          // Name and last message
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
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
                  color = OliveOnSurface,
                ),
              )
              Text(
                text = timestamp,
                style = MaterialTheme.typography.labelSmall.copy(
                  color = OliveOutline,
                ),
              )
            }

            Text(
              text = lastMessage,
              style = MaterialTheme.typography.bodyMedium.copy(
                color = OliveOnSurfaceVariant,
              ),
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
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var textInput by remember { mutableStateOf("") }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(OliveBackground)
      .testTag("conversation_detail_view"),
  ) {
    // Conversation Top Header
    Surface(
      modifier = Modifier.fillMaxWidth(),
      color = OliveSurfaceContainerLowest,
      shadowElevation = 4.dp,
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        IconButton(
          onClick = onBackClick,
          modifier = Modifier.testTag("chat_back_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.ChatBubbleOutline,
            contentDescription = "Back",
            tint = OlivePrimary,
          )
        }

        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(OliveSecondaryContainer),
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

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "${user.name} ${user.countryFlag}",
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Bold,
              color = OlivePrimary,
            ),
          )
          Text(
            text = user.status,
            style = MaterialTheme.typography.labelSmall.copy(
              color = if (user.isOnline) OlivePrimary else OliveOutline,
            ),
          )
        }
      }
    }

    // Message list
    LazyColumn(
      modifier = Modifier
        .weight(1f)
        .padding(horizontal = 16.dp),
      contentPadding = PaddingValues(vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      items(messages) { message ->
        val isMe = message.isFromMe
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start,
        ) {
          Surface(
            shape = RoundedCornerShape(
              topStart = 18.dp,
              topEnd = 18.dp,
              bottomStart = if (isMe) 18.dp else 4.dp,
              bottomEnd = if (isMe) 4.dp else 18.dp,
            ),
            color = if (isMe) OlivePrimary else OliveSurfaceContainerLowest,
            shadowElevation = 2.dp,
            modifier = Modifier.widthIn(max = 280.dp),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = message.text,
                style = MaterialTheme.typography.bodyMedium.copy(
                  color = if (isMe) OliveOnPrimary else OliveOnSurface,
                ),
              )
              Text(
                text = message.timestamp,
                style = MaterialTheme.typography.labelSmall.copy(
                  color = if (isMe) OliveOnPrimary.copy(alpha = 0.7f) else OliveOutline,
                  fontSize = 10.sp,
                ),
                modifier = Modifier.align(Alignment.End),
              )
            }
          }
        }
      }
    }

    // Input Bar
    Surface(
      modifier = Modifier.fillMaxWidth(),
      color = OliveSurfaceContainerLowest,
      shadowElevation = 8.dp,
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = textInput,
          onValueChange = { textInput = it },
          placeholder = { Text("Message ${user.name}...") },
          shape = RoundedCornerShape(percent = 50),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = OlivePrimary,
            unfocusedBorderColor = OliveOutlineVariant,
            focusedContainerColor = OliveSurfaceContainerLow,
            unfocusedContainerColor = OliveSurfaceContainerLow,
          ),
          modifier = Modifier
            .weight(1f)
            .testTag("chat_message_input"),
          singleLine = true,
        )

        IconButton(
          onClick = {
            if (textInput.isNotBlank()) {
              onSendMessage(textInput.trim())
              textInput = ""
            }
          },
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(OlivePrimary)
            .testTag("chat_send_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Send,
            contentDescription = "Send",
            tint = OliveOnPrimary,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
  }
}
