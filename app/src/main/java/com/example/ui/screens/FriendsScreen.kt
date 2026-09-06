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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.RealBackendRepository
import com.example.model.FriendRequestState
import com.example.model.RelationshipLevel
import com.example.model.User
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalOnBackground
import com.example.ui.theme.NaturalOnPrimary
import com.example.ui.theme.NaturalOnSurfaceVariant
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalPrimaryContainer
import com.example.ui.theme.NaturalSecondaryContainer
import com.example.ui.theme.NaturalSurface

import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import com.example.data.AddContactResult

@Composable
fun FriendsScreen(
  friends: List<User>,
  pendingContacts: List<User> = emptyList(),
  pendingRequests: List<User> = emptyList(),
  isContactsPermissionGranted: Boolean = true,
  onToggleContactsPermission: (Boolean) -> Unit = {},
  onChatWithFriend: (User) -> Unit,
  onChallengeFriend: (User) -> Unit,
  onVoiceCallFriend: (User) -> Unit = {},
  onPlayGameFriend: (User) -> Unit = {},
  onInviteFriendsClick: () -> Unit = {},
  onRefreshContactsClick: () -> Unit = {},
  onAcceptRequest: (User) -> Unit = {},
  onRejectRequest: (User) -> Unit = {},
  onUpdateRelationshipLevel: (User, RelationshipLevel) -> Unit,
  onBlockUser: (User) -> Unit,
  onOpenMyQr: () -> Unit,
  onOpenScanner: () -> Unit,
  onAddFriendSubmit: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  var searchQuery by remember { mutableStateOf("") }
  var showAddFriendDialog by remember { mutableStateOf(false) }

  val tabs = listOf(
    "Mutual (${friends.size})",
    "Awaiting Mutual (${pendingContacts.size})",
    "⭐ Besties",
    "💚 Close",
  )

  val filteredFriends = friends.filter { friend ->
    val matchesSearch = friend.name.contains(searchQuery, ignoreCase = true) ||
      friend.username.contains(searchQuery, ignoreCase = true)
    when (selectedTab) {
      0 -> matchesSearch
      2 -> matchesSearch && friend.relationshipLevel == RelationshipLevel.BESTIE
      3 -> matchesSearch && friend.relationshipLevel == RelationshipLevel.CLOSE_FRIEND
      else -> true
    }
  }

  val filteredPendingContacts = pendingContacts.filter { contact ->
    contact.name.contains(searchQuery, ignoreCase = true) ||
      contact.username.contains(searchQuery, ignoreCase = true)
  }

  Box(modifier = modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .testTag("friends_screen_lazy_column"),
      contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Header & Quick Action tools (Invite, Refresh, QR)
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Contacts 👥",
              style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold,
                color = NaturalPrimary,
              ),
              modifier = Modifier.testTag("friends_title"),
            )
            Text(
              text = "Secure private chat with verified mutual contacts only 🔒",
              style = MaterialTheme.typography.bodyMedium.copy(color = NaturalOnSurfaceVariant),
            )
          }

          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            IconButton(
              onClick = onRefreshContactsClick,
              modifier = Modifier
                .background(NaturalSecondaryContainer, CircleShape)
                .testTag("friends_refresh_button"),
            ) {
              Icon(Icons.Filled.Refresh, contentDescription = "Refresh Contacts", tint = NaturalPrimary)
            }

            IconButton(
              onClick = onInviteFriendsClick,
              modifier = Modifier
                .background(NaturalSecondaryContainer, CircleShape)
                .testTag("friends_invite_button"),
            ) {
              Icon(Icons.Filled.Share, contentDescription = "Invite Friends", tint = NaturalPrimary)
            }

            IconButton(
              onClick = onOpenMyQr,
              modifier = Modifier
                .background(NaturalPrimaryContainer, CircleShape)
                .testTag("friends_my_qr_button"),
            ) {
              Icon(Icons.Filled.QrCode, contentDescription = "My QR Code", tint = NaturalPrimary)
            }
          }
        }
      }

      // PRD Section 9: Contact Permission Flow
      if (!isContactsPermissionGranted) {
        item {
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("contacts_permission_card"),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Filled.Security, contentDescription = null, tint = NaturalPrimary)
                Text(
                  "Allow access to contacts?",
                  fontWeight = FontWeight.Bold,
                  fontSize = 15.sp,
                  color = NaturalPrimary,
                )
              }
              Text(
                "Your contacts help us find people you already know who use this app. We don't display their phone numbers publicly.",
                style = MaterialTheme.typography.bodyMedium.copy(color = NaturalOnSurfaceVariant),
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Button(
                  onClick = { onToggleContactsPermission(true) },
                  shape = RoundedCornerShape(12.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("allow_contacts_button"),
                ) {
                  Text("Allow Contacts", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                  onClick = { onToggleContactsPermission(false) },
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("not_now_contacts_button"),
                ) {
                  Text("Not Now")
                }
              }
            }
          }
        }
      } else {
        item {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFE8F5E9),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC8E6C9)),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("contacts_permission_active_badge"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  Icons.Filled.Check,
                  contentDescription = null,
                  tint = Color(0xFF2E7D32),
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  "Private Matching Active • Zero Number Leaks",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = Color(0xFF2E7D32),
                )
              }
              Text(
                "Change",
                fontSize = 12.sp,
                color = Color(0xFF1B5E20),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onToggleContactsPermission(false) },
              )
            }
          }
        }
      }

      // Search Bar
      item {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text("Search verified contacts by name...") },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = NaturalPrimary) },
          shape = RoundedCornerShape(16.dp),
          singleLine = true,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NaturalPrimary,
            unfocusedBorderColor = NaturalCardBorder,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("friends_search_input"),
        )
      }

      // Filter Tabs
      item {
        TabRow(
          selectedTabIndex = selectedTab,
          containerColor = Color.Transparent,
          divider = {},
          indicator = {},
        ) {
          tabs.forEachIndexed { index, title ->
            val isSelected = selectedTab == index
            Surface(
              shape = RoundedCornerShape(percent = 50),
              color = if (isSelected) NaturalPrimary else Color.White,
              border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
              modifier = Modifier
                .padding(end = 6.dp)
                .clickable { selectedTab = index }
                .testTag("friends_tab_$index"),
            ) {
              Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) NaturalOnPrimary else NaturalOnBackground,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              )
            }
          }
        }
      }

      // Tab 1: Awaiting Mutual Contacts
      if (selectedTab == 1) {
        if (filteredPendingContacts.isEmpty()) {
          item {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp),
              contentAlignment = Alignment.Center,
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text("🔒", fontSize = 32.sp)
                Text(
                  text = "No pending mutual contacts",
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = NaturalPrimary,
                  ),
                )
                Text(
                  text = "When you save someone who hasn't saved your number yet, they will appear here.",
                  style = MaterialTheme.typography.bodySmall.copy(
                    color = NaturalOnSurfaceVariant,
                    textAlign = TextAlign.Center,
                  ),
                  modifier = Modifier.padding(horizontal = 24.dp),
                )
              }
            }
          }
        } else {
          items(filteredPendingContacts) { user ->
            PendingContactCard(user = user)
          }
        }
      } else {
        // Mutual Contacts List (Tab 0, 2, 3)
        if (filteredFriends.isEmpty()) {
          item {
            Card(
              shape = RoundedCornerShape(20.dp),
              colors = CardDefaults.cardColors(containerColor = Color.White),
              border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text("👥", fontSize = 36.sp)
                Text(
                  text = "No mutual contacts available",
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = NaturalPrimary,
                  ),
                )
                Text(
                  text = "Chat unlocks only when both you and your contact have saved each other's phone numbers.",
                  style = MaterialTheme.typography.bodySmall.copy(
                    color = NaturalOnSurfaceVariant,
                    textAlign = TextAlign.Center,
                  ),
                )
                Button(
                  onClick = { showAddFriendDialog = true },
                  shape = RoundedCornerShape(12.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
                  modifier = Modifier.padding(top = 6.dp),
                ) {
                  Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Add Contact by Phone")
                }
              }
            }
          }
        } else {
          items(filteredFriends) { friend ->
            FriendItemCard(
              friend = friend,
              onChatClick = { onChatWithFriend(friend) },
              onVoiceCallClick = { onVoiceCallFriend(friend) },
              onPlayClick = { onPlayGameFriend(friend) },
              onUpdateTier = { level -> onUpdateRelationshipLevel(friend, level) },
              onBlock = { onBlockUser(friend) },
            )
          }
        }
      }
    }

    // Floating Action Button: Add Contact
    FloatingActionButton(
      onClick = { showAddFriendDialog = true },
      containerColor = NaturalPrimary,
      contentColor = NaturalOnPrimary,
      shape = CircleShape,
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(end = 24.dp, bottom = 100.dp)
        .testTag("add_friend_fab"),
    ) {
      Icon(Icons.Filled.PersonAdd, contentDescription = "Add Contact")
    }

    // Add Contact Modal Dialog (PRD Section 7)
    if (showAddFriendDialog) {
      AddFriendDialog(
        onDismiss = { showAddFriendDialog = false },
        onSubmit = { input ->
          onAddFriendSubmit(input)
          showAddFriendDialog = false
        },
        onScanQr = {
          showAddFriendDialog = false
          onOpenScanner()
        },
      )
    }
  }
}

@Composable
fun PendingContactCard(
  user: User,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
    modifier = modifier
      .fillMaxWidth()
      .testTag("pending_contact_${user.id}"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
        modifier = Modifier
          .size(50.dp)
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

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "${user.name} ${user.countryFlag}",
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Bold,
              color = NaturalPrimary,
            ),
          )
        }
        Text(
          text = user.username,
          style = MaterialTheme.typography.bodySmall.copy(color = NaturalOnSurfaceVariant),
        )
        Surface(
          shape = RoundedCornerShape(percent = 50),
          color = Color(0xFFFFF3E0),
        ) {
          Text(
            text = "🔒 Awaiting mutual save",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFE65100),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
          )
        }
        Text(
          text = "Not available for chat yet. Once this person saves your number, private chat unlocks.",
          fontSize = 11.sp,
          color = NaturalOnSurfaceVariant,
        )
      }
    }
  }
}

@Composable
fun FriendItemCard(
  friend: User,
  onChatClick: () -> Unit,
  onVoiceCallClick: () -> Unit,
  onPlayClick: () -> Unit,
  onUpdateTier: (RelationshipLevel) -> Unit,
  onBlock: () -> Unit,
) {
  var menuExpanded by remember { mutableStateOf(false) }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
    modifier = Modifier
      .fillMaxWidth()
      .shadow(2.dp, RoundedCornerShape(20.dp), ambientColor = NaturalPrimary.copy(alpha = 0.08f))
      .testTag("friend_card_${friend.id}"),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Avatar + Info
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(modifier = Modifier.size(54.dp)) {
            Box(
              modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(NaturalSecondaryContainer),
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
            if (friend.isOnline) {
              Box(
                modifier = Modifier
                  .size(14.dp)
                  .clip(CircleShape)
                  .background(Color(0xFF2A9D8F))
                  .border(2.dp, Color.White, CircleShape)
                  .align(Alignment.BottomEnd),
              )
            }
          }

          Column {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "${friend.name} ${friend.countryFlag}",
                style = MaterialTheme.typography.titleMedium.copy(
                  fontWeight = FontWeight.Bold,
                  color = NaturalPrimary,
                ),
              )

              // Relationship tier chip
              when (friend.relationshipLevel) {
                RelationshipLevel.BESTIE -> {
                  Surface(shape = RoundedCornerShape(percent = 50), color = Color(0xFFFFECC4)) {
                    Text(
                      "⭐ Bestie",
                      fontSize = 9.sp,
                      fontWeight = FontWeight.Bold,
                      color = Color(0xFFB57400),
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                  }
                }
                RelationshipLevel.CLOSE_FRIEND -> {
                  Surface(shape = RoundedCornerShape(percent = 50), color = Color(0xFFD8F3DC)) {
                    Text(
                      "💚 Close",
                      fontSize = 9.sp,
                      fontWeight = FontWeight.Bold,
                      color = Color(0xFF1B4332),
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                  }
                }
                else -> {}
              }
            }

            Text(
              text = friend.username,
              style = MaterialTheme.typography.bodySmall.copy(color = NaturalOnSurfaceVariant),
            )

            Text(
              text = friend.status,
              style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                color = if (friend.isOnline) Color(0xFF2A9D8F) else NaturalOnSurfaceVariant,
              ),
            )
          }
        }

        // More options dropdown
        Box {
          IconButton(onClick = { menuExpanded = true }) {
            Icon(Icons.Filled.MoreVert, contentDescription = "Options", tint = NaturalOnSurfaceVariant)
          }

          DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
          ) {
            DropdownMenuItem(
              text = { Text("⭐ Set as Bestie") },
              onClick = {
                onUpdateTier(RelationshipLevel.BESTIE)
                menuExpanded = false
              },
            )
            DropdownMenuItem(
              text = { Text("💚 Set as Close Friend") },
              onClick = {
                onUpdateTier(RelationshipLevel.CLOSE_FRIEND)
                menuExpanded = false
              },
            )
            DropdownMenuItem(
              text = { Text("👤 Set as Regular Friend") },
              onClick = {
                onUpdateTier(RelationshipLevel.FRIEND)
                menuExpanded = false
              },
            )
            DropdownMenuItem(
              text = { Text("🚫 Block User", color = Color(0xFFBA1A1A)) },
              onClick = {
                onBlock()
                menuExpanded = false
              },
            )
          }
        }
      }

      // Quick Actions per PRD Section 2: [Chat] [📞 Voice] [🎮 Play]
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Button(
          onClick = onChatClick,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = NaturalPrimaryContainer,
            contentColor = NaturalPrimary,
          ),
          modifier = Modifier
            .weight(1f)
            .testTag("friend_chat_button_${friend.id}"),
        ) {
          Icon(Icons.Filled.ChatBubble, contentDescription = null, modifier = Modifier.size(15.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Chat", fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }

        Button(
          onClick = onVoiceCallClick,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFE8F5E9),
            contentColor = Color(0xFF1B5E20),
          ),
          modifier = Modifier
            .weight(1.05f)
            .testTag("friend_voice_call_button_${friend.id}"),
        ) {
          Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(15.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Voice", fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }

        Button(
          onClick = onPlayClick,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = NaturalSecondaryContainer,
            contentColor = NaturalPrimary,
          ),
          modifier = Modifier
            .weight(1f)
            .testTag("friend_challenge_button_${friend.id}"),
        ) {
          Icon(Icons.Filled.SportsEsports, contentDescription = null, modifier = Modifier.size(15.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Play", fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }
      }
    }
  }
}

@Composable
fun FriendRequestCard(
  user: User,
  onAccept: () -> Unit,
  onReject: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(NaturalSecondaryContainer),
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
        Column {
          Text(
            text = "${user.name} ${user.countryFlag}",
            fontWeight = FontWeight.Bold,
            color = NaturalPrimary,
          )
          Text(
            text = user.username,
            style = MaterialTheme.typography.bodySmall.copy(color = NaturalOnSurfaceVariant),
          )
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        IconButton(
          onClick = onAccept,
          modifier = Modifier
            .size(38.dp)
            .background(NaturalPrimary, CircleShape)
            .testTag("accept_friend_request_button"),
        ) {
          Icon(Icons.Filled.Check, contentDescription = "Accept", tint = NaturalOnPrimary)
        }

        IconButton(
          onClick = onReject,
          modifier = Modifier
            .size(38.dp)
            .background(Color(0xFFFFD6D6), CircleShape)
            .testTag("reject_friend_request_button"),
        ) {
          Icon(Icons.Filled.Close, contentDescription = "Reject", tint = Color(0xFFBA1A1A))
        }
      }
    }
  }
}

@Composable
fun AddFriendDialog(
  onDismiss: () -> Unit,
  onSubmit: (String) -> Unit,
  onScanQr: () -> Unit,
) {
  var selectedCountry by remember { mutableStateOf(RealBackendRepository.countries.first()) }
  var showCountryDropdown by remember { mutableStateOf(false) }
  var phoneInput by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(24.dp),
    containerColor = Color.White,
    title = {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.Filled.PersonAdd, contentDescription = null, tint = NaturalPrimary)
        Text("Add Contact", fontWeight = FontWeight.Bold, color = NaturalPrimary)
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
          "Enter phone number. Chat unlocks only when both of you have saved each other's phone numbers.",
          style = MaterialTheme.typography.bodySmall.copy(color = NaturalOnSurfaceVariant),
        )

        Text(
          "Phone Number",
          fontWeight = FontWeight.SemiBold,
          fontSize = 12.sp,
          color = NaturalPrimary,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box {
            OutlinedButton(
              onClick = { showCountryDropdown = true },
              shape = RoundedCornerShape(14.dp),
              border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
            ) {
              Text("${selectedCountry.flag} ${selectedCountry.dialCode}")
            }

            DropdownMenu(
              expanded = showCountryDropdown,
              onDismissRequest = { showCountryDropdown = false },
            ) {
              RealBackendRepository.countries.forEach { country ->
                DropdownMenuItem(
                  text = { Text("${country.flag} ${country.name} (${country.dialCode})") },
                  onClick = {
                    selectedCountry = country
                    showCountryDropdown = false
                  },
                )
              }
            }
          }

          OutlinedTextField(
            value = phoneInput,
            onValueChange = {
              phoneInput = it.filter { char -> char.isDigit() }
            },
            placeholder = { Text("300 1234567") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NaturalPrimary,
              unfocusedBorderColor = NaturalCardBorder,
            ),
            modifier = Modifier
              .weight(1f)
              .testTag("add_contact_phone_input"),
          )
        }

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color(0xFFF8F9FA),
          border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              "🔒 Privacy & Matching Rule:",
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp,
              color = NaturalPrimary,
            )
            Text(
              "• If not registered: 'This phone number isn't registered on the app.'\n• If registered: Contact saved. Unlocks as soon as they have your number saved too.\n• No public directory or stranger lookup.",
              fontSize = 11.sp,
              color = NaturalOnSurfaceVariant,
              lineHeight = 15.sp,
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val fullNumber = "${selectedCountry.dialCode}${phoneInput.trim()}"
          onSubmit(fullNumber)
        },
        enabled = phoneInput.isNotBlank(),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
        modifier = Modifier.testTag("add_contact_continue_button"),
      ) {
        Text("CONTINUE", fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      OutlinedButton(
        onClick = onDismiss,
        shape = RoundedCornerShape(12.dp),
      ) {
        Text("CANCEL")
      }
    },
  )
}
