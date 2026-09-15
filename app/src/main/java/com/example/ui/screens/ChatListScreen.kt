package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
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
import com.example.model.ChatConversation
import com.example.model.RelationshipLevel
import com.example.model.User
import com.example.ui.theme.NaturalBackground
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalOnPrimary
import com.example.ui.theme.NaturalOnSurfaceVariant
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalSecondaryContainer
import com.example.ui.theme.NaturalSurfaceContainerHigh
import com.example.ui.theme.OlivePrimary
import com.example.ui.theme.OlivePrimaryContainer

/**
 * Chat List Screen (PRD Part 5 - Section 15, 16, 17).
 * - Real-time 1-to-1 conversations sorted by most recently active
 * - Search by display name or username
 * - New Chat picker dialog limited strictly to accepted friends
 * - Unread message badges, online presence indicators, and typing indicators
 */
@Composable
fun ChatListScreen(
  conversations: List<ChatConversation>,
  availableFriends: List<User>,
  onOpenConversation: (User) -> Unit,
  onOpenCallHistory: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  var searchQuery by remember { mutableStateOf("") }
  var showNewChatDialog by remember { mutableStateOf(false) }

  val filteredConversations = remember(conversations, searchQuery) {
    if (searchQuery.isBlank()) {
      conversations
    } else {
      val query = searchQuery.trim().lowercase().removePrefix("@")
      conversations.filter { conv ->
        conv.otherUser.name.lowercase().contains(query) ||
          conv.otherUser.username.lowercase().removePrefix("@").contains(query) ||
          conv.lastMessageText.lowercase().contains(query)
      }
    }
  }

  // New Chat Dialog (PRD Section 17)
  if (showNewChatDialog) {
    NewChatSelectionDialog(
      friends = availableFriends,
      onDismiss = { showNewChatDialog = false },
      onFriendSelected = { friend ->
        showNewChatDialog = false
        onOpenConversation(friend)
      },
    )
  }

  Box(modifier = modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .testTag("chat_list_lazy_column"),
      contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Screen Title & Security Subtitle (PRD Section 19)
      item {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Chats 💬",
              style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold,
                color = NaturalPrimary,
              ),
              modifier = Modifier.testTag("chat_title"),
            )

            // Call History action button (PRD Part 6 Section 9)
            Surface(
              shape = RoundedCornerShape(percent = 50),
              color = NaturalSecondaryContainer,
              border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
              modifier = Modifier.clickable { onOpenCallHistory() },
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  Icons.Filled.Call,
                  contentDescription = "Call History",
                  tint = NaturalPrimary,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "Call History",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = NaturalPrimary,
                )
              }
            }
          }
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              Icons.Filled.Lock,
              contentDescription = null,
              modifier = Modifier.size(12.dp),
              tint = NaturalOnSurfaceVariant,
            )
            Text(
              text = "End-to-end encrypted private messaging",
              style = MaterialTheme.typography.bodySmall.copy(color = NaturalOnSurfaceVariant),
            )
          }
        }
      }

      // Search Bar (PRD Section 16)
      item {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text("Search chats by name or @username...", fontSize = 13.sp) },
          leadingIcon = {
            Icon(Icons.Filled.Search, contentDescription = "Search", tint = NaturalPrimary)
          },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(Icons.Filled.Clear, contentDescription = "Clear", tint = NaturalOnSurfaceVariant)
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = com.example.ui.theme.DarkOlivePrimary,
            unfocusedBorderColor = com.example.ui.theme.DarkOliveCardBorder,
            focusedContainerColor = com.example.ui.theme.DarkOliveSurfaceVariant,
            unfocusedContainerColor = com.example.ui.theme.DarkOliveSurfaceVariant,
            focusedTextColor = com.example.ui.theme.DarkOliveText,
            unfocusedTextColor = com.example.ui.theme.DarkOliveText,
            focusedPlaceholderColor = com.example.ui.theme.DarkOliveTextSecondary,
            unfocusedPlaceholderColor = com.example.ui.theme.DarkOliveTextSecondary,
            cursorColor = com.example.ui.theme.DarkOlivePrimary,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("chat_search_bar"),
        )
      }

      // Conversation Section Header
      item {
        Text(
          text = if (searchQuery.isNotBlank()) "SEARCH RESULTS" else "RECENT CONVERSATIONS",
          style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.1.sp,
            color = NaturalPrimary,
          ),
        )
      }

      // Active Conversations List
      if (filteredConversations.isEmpty()) {
        item {
          EmptyChatStateCard(
            hasSearch = searchQuery.isNotBlank(),
            onStartNewChat = { showNewChatDialog = true },
          )
        }
      } else {
        items(filteredConversations, key = { it.chatId }) { conversation ->
          ConversationItemCard(
            conversation = conversation,
            onClick = { onOpenConversation(conversation.otherUser) },
          )
        }
      }
    }

    // Floating Action Button to Start New Chat (PRD Section 17)
    FloatingActionButton(
      onClick = { showNewChatDialog = true },
      containerColor = NaturalPrimary,
      contentColor = NaturalOnPrimary,
      shape = CircleShape,
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(end = 20.dp, bottom = 80.dp)
        .testTag("fab_new_chat"),
    ) {
      Icon(Icons.Filled.Add, contentDescription = "New Chat", modifier = Modifier.size(24.dp))
    }
  }
}

/**
 * Individual Conversation Card in Chat List.
 */
@Composable
fun ConversationItemCard(
  conversation: ChatConversation,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val user = conversation.otherUser

  Card(
    modifier = modifier
      .fillMaxWidth()
      .clickable { onClick() }
      .shadow(2.dp, RoundedCornerShape(18.dp), ambientColor = NaturalPrimary.copy(alpha = 0.08f))
      .testTag("chat_thread_${user.id}"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.DarkOliveSecondary),
    border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.DarkOliveCardBorder),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Avatar with Online Status Dot (PRD Section 9)
      Box(modifier = Modifier.size(52.dp), contentAlignment = Alignment.Center) {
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
              .border(2.dp, com.example.ui.theme.DarkOliveSecondary, CircleShape),
          )
        }
      }

      // Information & Last Message
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = user.name,
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = NaturalPrimary,
              ),
              maxLines = 1,
            )
            // Relationship badge (PRD Section 3)
            when (user.relationshipLevel) {
              RelationshipLevel.BESTIE -> {
                Text("⭐", fontSize = 12.sp)
              }
              RelationshipLevel.CLOSE_FRIEND -> {
                Text("💚", fontSize = 12.sp)
              }
              else -> {}
            }
          }

          Text(
            text = conversation.formattedTime,
            style = MaterialTheme.typography.labelSmall.copy(color = NaturalOnSurfaceVariant),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (conversation.isOtherUserTyping) {
            // Typing indicator in list (PRD Section 8)
            Text(
              text = "typing•••",
              style = MaterialTheme.typography.bodyMedium.copy(
                color = Color(0xFF2A9D8F),
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.SemiBold,
              ),
              maxLines = 1,
            )
          } else {
            Text(
              text = if (conversation.lastMessageText.isNotBlank()) conversation.lastMessageText else "Tap to start conversation",
              style = MaterialTheme.typography.bodyMedium.copy(
                color = if (conversation.unreadCount > 0) NaturalPrimary else NaturalOnSurfaceVariant,
                fontWeight = if (conversation.unreadCount > 0) FontWeight.SemiBold else FontWeight.Normal,
              ),
              maxLines = 1,
              modifier = Modifier.weight(1f),
            )
          }

          // Unread Message Counter Badge (PRD Section 11)
          if (conversation.unreadCount > 0) {
            Spacer(modifier = Modifier.width(6.dp))
            Surface(
              shape = CircleShape,
              color = NaturalPrimary,
              modifier = Modifier.size(20.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = "${conversation.unreadCount}",
                  color = Color.White,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }
    }
  }
}

/**
 * Empty Chat State Card.
 */
@Composable
private fun EmptyChatStateCard(
  hasSearch: Boolean,
  onStartNewChat: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.DarkOliveSecondary),
    border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.DarkOliveCardBorder),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(60.dp)
          .clip(CircleShape)
          .background(NaturalSecondaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          Icons.Filled.ChatBubbleOutline,
          contentDescription = null,
          tint = NaturalPrimary,
          modifier = Modifier.size(30.dp),
        )
      }

      Text(
        text = if (hasSearch) "No chats match your search" else "No conversations yet",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = NaturalPrimary),
      )

      Text(
        text = if (hasSearch) "Try searching for another friend or clear your search." else "Connect and chat privately with your accepted friends.",
        style = MaterialTheme.typography.bodySmall.copy(color = NaturalOnSurfaceVariant),
      )

      if (!hasSearch) {
        OutlinedButton(
          onClick = onStartNewChat,
          shape = RoundedCornerShape(percent = 50),
          modifier = Modifier.padding(top = 6.dp),
        ) {
          Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("New Chat", color = NaturalPrimary, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

/**
 * New Chat Friend Selection Dialog (PRD Section 17).
 * Strictly shows only accepted friends.
 */
@Composable
fun NewChatSelectionDialog(
  friends: List<User>,
  onDismiss: () -> Unit,
  onFriendSelected: (User) -> Unit,
) {
  var friendSearchQuery by remember { mutableStateOf("") }

  val filteredFriends = remember(friends, friendSearchQuery) {
    if (friendSearchQuery.isBlank()) {
      friends
    } else {
      val q = friendSearchQuery.trim().lowercase().removePrefix("@")
      friends.filter {
        it.name.lowercase().contains(q) || it.username.lowercase().removePrefix("@").contains(q)
      }
    }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(24.dp),
    containerColor = com.example.ui.theme.DarkOliveSecondary,
    title = {
      Text(
        text = "Start New Chat",
        fontWeight = FontWeight.Bold,
        color = NaturalPrimary,
        fontSize = 18.sp,
      )
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .height(360.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = friendSearchQuery,
          onValueChange = { friendSearchQuery = it },
          placeholder = { Text("Search friends...", fontSize = 12.sp) },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        )

        if (filteredFriends.isEmpty()) {
          Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = if (friends.isEmpty()) "No accepted friends yet.\nAdd friends from Contacts or Search." else "No matching friends found.",
              color = NaturalOnSurfaceVariant,
              fontSize = 13.sp,
              textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            items(filteredFriends) { friend ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { onFriendSelected(friend) }
                  .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Box(
                  modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(NaturalSecondaryContainer),
                  contentAlignment = Alignment.Center,
                ) {
                  AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                      .data(friend.avatarUrl)
                      .crossfade(true)
                      .build(),
                    contentDescription = friend.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                  )
                }

                Column(modifier = Modifier.weight(1f)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(friend.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    when (friend.relationshipLevel) {
                      RelationshipLevel.BESTIE -> Text("⭐", fontSize = 11.sp)
                      RelationshipLevel.CLOSE_FRIEND -> Text("💚", fontSize = 11.sp)
                      else -> {}
                    }
                  }
                  Text(friend.username, fontSize = 12.sp, color = NaturalOnSurfaceVariant)
                }
              }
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
