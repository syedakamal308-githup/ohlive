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
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.SampleData
import com.example.model.AnimeAvatar
import com.example.model.PrivacySettings
import com.example.model.User
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalOnBackground
import com.example.ui.theme.NaturalOnPrimary
import com.example.ui.theme.NaturalOnSurfaceVariant
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalPrimaryContainer
import com.example.ui.theme.NaturalSecondaryContainer
import com.example.ui.theme.NaturalSurface

@Composable
fun ProfileScreen(
  user: User,
  privacySettings: PrivacySettings,
  isDarkTheme: Boolean,
  onToggleTheme: (Boolean) -> Unit,
  onUpdateAvatar: (AnimeAvatar) -> Unit,
  onUpdatePrivacy: (PrivacySettings) -> Unit,
  onOpenMyQrCode: () -> Unit,
  onLogout: () -> Unit,
  registeredAccounts: List<User> = emptyList(),
  blockedUsers: List<User> = emptyList(),
  onSwitchAccount: (User) -> Unit = {},
  onUnblockUser: (User) -> Unit = {},
  onDeleteAccount: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  var showAvatarPicker by remember { mutableStateOf(false) }
  var showPrivacyModal by remember { mutableStateOf(false) }
  var showClearHistoryDialog by remember { mutableStateOf(false) }
  var showBlockedModal by remember { mutableStateOf(false) }
  var showSwitchAccountDialog by remember { mutableStateOf(false) }
  var showDeleteAccountDialog by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("profile_screen_lazy_column"),
    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(20.dp),
  ) {
    // Profile Header Card with Anime Avatar
    item {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .shadow(3.dp, RoundedCornerShape(26.dp), ambientColor = NaturalPrimary.copy(alpha = 0.10f)),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          // Anime Avatar with Edit Button
          Box(modifier = Modifier.size(96.dp), contentAlignment = Alignment.Center) {
            Box(
              modifier = Modifier
                .size(90.dp)
                .clip(CircleShape)
                .border(3.dp, NaturalPrimary, CircleShape)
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

            IconButton(
              onClick = { showAvatarPicker = true },
              modifier = Modifier
                .size(30.dp)
                .align(Alignment.BottomEnd)
                .background(NaturalPrimary, CircleShape)
                .testTag("profile_edit_avatar_button"),
            ) {
              Icon(Icons.Filled.Edit, contentDescription = "Edit Avatar", tint = NaturalOnPrimary, modifier = Modifier.size(16.dp))
            }
          }

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Text(
              text = "${user.name} ${user.countryFlag}",
              style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = NaturalPrimary,
              ),
            )

            Text(
              text = "${user.username} • 🔒 Private Account",
              style = MaterialTheme.typography.labelMedium.copy(color = NaturalOnSurfaceVariant),
            )

            Surface(
              shape = RoundedCornerShape(percent = 50),
              color = NaturalPrimaryContainer,
              modifier = Modifier.padding(top = 4.dp),
            ) {
              Text(
                text = "Persona: ${user.animeAvatarCategory} Anime Style",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = NaturalPrimary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
              )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
              text = user.bio,
              style = MaterialTheme.typography.bodyMedium.copy(color = NaturalOnSurfaceVariant),
              modifier = Modifier.padding(horizontal = 12.dp),
            )
          }

          // Games & Room Statistics (PRD Section 18)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .background(NaturalSecondaryContainer)
              .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            ProfileStatItem(count = "${user.gamesWon}", label = "Games Won")
            Box(
              modifier = Modifier
                .height(26.dp)
                .width(1.dp)
                .background(NaturalCardBorder),
            )
            ProfileStatItem(count = "${user.gamesPlayed}", label = "Matches Played")
            Box(
              modifier = Modifier
                .height(26.dp)
                .width(1.dp)
                .background(NaturalCardBorder),
            )
            ProfileStatItem(count = "${user.joinedRoomsCount}", label = "Rooms Joined")
          }

          // Personal QR Button
          OutlinedButton(
            onClick = onOpenMyQrCode,
            shape = RoundedCornerShape(14.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("profile_view_qr_button"),
          ) {
            Icon(Icons.Filled.QrCode, contentDescription = null, tint = NaturalPrimary)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Show My QR Code Card", color = NaturalPrimary, fontWeight = FontWeight.Bold)
          }
        }
      }
    }

    // Privacy & Security Controls (PRD Section 19 & 20)
    item {
      Text(
        text = "PRIVACY & SECURITY",
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.2.sp,
          color = NaturalPrimary,
        ),
      )
    }

    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
          // E2EE Status Indicator
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Surface(
                shape = CircleShape,
                color = NaturalPrimaryContainer,
                modifier = Modifier.size(36.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(Icons.Filled.Shield, contentDescription = null, tint = NaturalPrimary, modifier = Modifier.size(20.dp))
                }
              }
              Column {
                Text("End-to-End Encryption", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Chats & keys verified securely", fontSize = 11.sp, color = NaturalOnSurfaceVariant)
              }
            }
            Surface(shape = RoundedCornerShape(percent = 50), color = Color(0xFFD8F3DC)) {
              Text("ACTIVE 🔒", color = Color(0xFF1B4332), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
            }
          }

          // Read Receipts Toggle
          PreferenceToggleRow(
            icon = Icons.Filled.Visibility,
            title = "Read Receipts",
            subtitle = "Send blue double-checks on read messages",
            checked = privacySettings.readReceiptsEnabled,
            onCheckedChange = { onUpdatePrivacy(privacySettings.copy(readReceiptsEnabled = it)) },
            testTag = "pref_read_receipts",
          )

          // Typing Indicator Toggle
          PreferenceToggleRow(
            icon = Icons.Filled.Mic,
            title = "Typing Indicator",
            subtitle = "Show typing status in private chats",
            checked = privacySettings.typingIndicatorEnabled,
            onCheckedChange = { onUpdatePrivacy(privacySettings.copy(typingIndicatorEnabled = it)) },
            testTag = "pref_typing_indicator",
          )

          // Dark Theme Toggle
          PreferenceToggleRow(
            icon = Icons.Filled.DarkMode,
            title = "Dark Theme",
            subtitle = "Comfortable natural twilight palette",
            checked = isDarkTheme,
            onCheckedChange = onToggleTheme,
            testTag = "pref_dark_theme",
          )

          // Granular Permissions & Visibility (PRD Section 26)
          OutlinedButton(
            onClick = { showPrivacyModal = true },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Icon(Icons.Filled.Security, contentDescription = null, tint = NaturalPrimary)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Granular Privacy & Visibility (PRD §26)")
          }

          // Blocked Accounts
          OutlinedButton(
            onClick = { showBlockedModal = true },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Icon(Icons.Filled.Block, contentDescription = null, tint = NaturalPrimary)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Blocked Accounts (${blockedUsers.size})")
          }
        }
      }
    }

    // Account Actions
    item {
      Text(
        text = "ACCOUNT ACTIONS",
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.2.sp,
          color = NaturalPrimary,
        ),
      )
    }

    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          // Switch Account between Real Registered Accounts
          Button(
            onClick = { showSwitchAccountDialog = true },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = NaturalPrimaryContainer,
              contentColor = NaturalPrimary,
            ),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Icon(Icons.Filled.Casino, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Switch Account (Real Users)", fontWeight = FontWeight.Bold)
          }

          // My Personal QR Code
          OutlinedButton(
            onClick = onOpenMyQrCode,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Icon(Icons.Filled.QrCode, contentDescription = null, tint = NaturalPrimary)
            Spacer(modifier = Modifier.width(8.dp))
            Text("My Personal QR Code")
          }

          // Clear History
          OutlinedButton(
            onClick = { showClearHistoryDialog = true },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Icon(Icons.Filled.Delete, contentDescription = null, tint = Color(0xFFBA1A1A))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Clear Chat History", color = Color(0xFFBA1A1A))
          }

          // Log Out
          OutlinedButton(
            onClick = onLogout,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("profile_logout_button"),
          ) {
            Icon(Icons.Filled.Logout, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Sign Out")
          }

          // Delete Account (PRD Section 29)
          Button(
            onClick = { showDeleteAccountDialog = true },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = Color(0xFFBA1A1A),
              contentColor = Color.White,
            ),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Icon(Icons.Filled.Delete, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Delete Account (Permanent)", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }

  // Anime Avatar Picker Modal (PRD Section 11)
  if (showAvatarPicker) {
    AlertDialog(
      onDismissRequest = { showAvatarPicker = false },
      shape = RoundedCornerShape(24.dp),
      containerColor = Color.White,
      title = {
        Text("Choose Anime Avatar 🎨", fontWeight = FontWeight.Bold, color = NaturalPrimary)
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            "Select from our curated anime avatars. Human photos are strictly prohibited per sanctuary rules.",
            style = MaterialTheme.typography.bodySmall.copy(color = NaturalOnSurfaceVariant),
          )

          LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(SampleData.animeAvatars) { avatar ->
              Card(
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
                modifier = Modifier
                  .width(88.dp)
                  .clickable {
                    onUpdateAvatar(avatar)
                    showAvatarPicker = false
                  },
              ) {
                Column(
                  modifier = Modifier.padding(8.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Box(
                    modifier = Modifier
                      .size(54.dp)
                      .clip(CircleShape)
                      .background(NaturalSecondaryContainer),
                  ) {
                    AsyncImage(
                      model = ImageRequest.Builder(LocalContext.current)
                        .data(avatar.avatarUrl)
                        .crossfade(true)
                        .build(),
                      contentDescription = avatar.name,
                      contentScale = ContentScale.Crop,
                      modifier = Modifier.fillMaxSize(),
                    )
                  }
                  Text(avatar.name, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                  Text(avatar.category, fontSize = 8.sp, color = NaturalOnSurfaceVariant)
                }
              }
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = { showAvatarPicker = false },
          colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
        ) {
          Text("Done")
        }
      },
    )
  }

  // Clear History Confirmation Dialog
  if (showClearHistoryDialog) {
    AlertDialog(
      onDismissRequest = { showClearHistoryDialog = false },
      shape = RoundedCornerShape(22.dp),
      containerColor = Color.White,
      title = { Text("Clear Chat History?") },
      text = { Text("This will remove local chat messages on this device. This action cannot be undone.") },
      confirmButton = {
        Button(
          onClick = { showClearHistoryDialog = false },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBA1A1A)),
        ) {
          Text("Clear All")
        }
      },
      dismissButton = {
        OutlinedButton(onClick = { showClearHistoryDialog = false }) {
          Text("Cancel")
        }
      },
    )
  }

  // Granular Privacy Modal (PRD Section 26)
  if (showPrivacyModal) {
    var phoneDisc by remember { mutableStateOf(privacySettings.phoneDiscovery) }
    var msgPerm by remember { mutableStateOf(privacySettings.messagePermission) }
    var friendPerm by remember { mutableStateOf(privacySettings.friendRequestPermission) }
    var lastSeen by remember { mutableStateOf(privacySettings.lastSeenVisibility) }
    var onlineStatus by remember { mutableStateOf(privacySettings.onlineStatusVisibility) }

    AlertDialog(
      onDismissRequest = { showPrivacyModal = false },
      shape = RoundedCornerShape(24.dp),
      containerColor = Color.White,
      title = {
        Text("Privacy & Visibility Controls 🛡️", fontWeight = FontWeight.Bold, color = NaturalPrimary)
      },
      text = {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          PrivacySelectorOption(
            title = "Who can find me by phone",
            selected = phoneDisc,
            options = listOf("Everyone", "Friends of friends", "Nobody"),
            onSelect = { phoneDisc = it },
          )
          PrivacySelectorOption(
            title = "Who can message me",
            selected = msgPerm,
            options = listOf("Everyone", "Friends", "Nobody"),
            onSelect = { msgPerm = it },
          )
          PrivacySelectorOption(
            title = "Who can add me as friend",
            selected = friendPerm,
            options = listOf("Everyone", "Friends of friends", "Nobody"),
            onSelect = { friendPerm = it },
          )
          PrivacySelectorOption(
            title = "Last seen visibility",
            selected = lastSeen,
            options = listOf("Everyone", "Friends", "Nobody"),
            onSelect = { lastSeen = it },
          )
          PrivacySelectorOption(
            title = "Online status visibility",
            selected = onlineStatus,
            options = listOf("Everyone", "Friends", "Nobody"),
            onSelect = { onlineStatus = it },
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onUpdatePrivacy(
              privacySettings.copy(
                phoneDiscovery = phoneDisc,
                messagePermission = msgPerm,
                friendRequestPermission = friendPerm,
                lastSeenVisibility = lastSeen,
                onlineStatusVisibility = onlineStatus,
              )
            )
            showPrivacyModal = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
        ) {
          Text("Save Settings")
        }
      },
      dismissButton = {
        OutlinedButton(onClick = { showPrivacyModal = false }) {
          Text("Cancel")
        }
      },
    )
  }

  // Blocked Accounts Modal
  if (showBlockedModal) {
    AlertDialog(
      onDismissRequest = { showBlockedModal = false },
      shape = RoundedCornerShape(24.dp),
      containerColor = Color.White,
      title = {
        Text("Blocked Accounts 🚫", fontWeight = FontWeight.Bold, color = NaturalPrimary)
      },
      text = {
        if (blockedUsers.isEmpty()) {
          Text(
            "You haven't blocked any accounts. When you block someone, they cannot find you, message you, or join your private rooms.",
            style = MaterialTheme.typography.bodySmall.copy(color = NaturalOnSurfaceVariant),
          )
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            blockedUsers.forEach { blockedUser ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Box(
                    modifier = Modifier
                      .size(36.dp)
                      .clip(CircleShape)
                      .background(NaturalSecondaryContainer),
                  ) {
                    AsyncImage(
                      model = ImageRequest.Builder(LocalContext.current)
                        .data(blockedUser.avatarUrl)
                        .crossfade(true)
                        .build(),
                      contentDescription = blockedUser.name,
                      modifier = Modifier.fillMaxSize(),
                      contentScale = ContentScale.Crop,
                    )
                  }
                  Column {
                    Text(blockedUser.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(blockedUser.username, fontSize = 11.sp, color = NaturalOnSurfaceVariant)
                  }
                }
                Button(
                  onClick = { onUnblockUser(blockedUser) },
                  colors = ButtonDefaults.buttonColors(
                    containerColor = NaturalSecondaryContainer,
                    contentColor = NaturalPrimary,
                  ),
                  shape = RoundedCornerShape(percent = 50),
                ) {
                  Text("Unblock", fontSize = 12.sp)
                }
              }
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = { showBlockedModal = false },
          colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
        ) {
          Text("Close")
        }
      },
    )
  }

  // Switch Account Dialog
  if (showSwitchAccountDialog) {
    AlertDialog(
      onDismissRequest = { showSwitchAccountDialog = false },
      shape = RoundedCornerShape(24.dp),
      containerColor = Color.White,
      title = {
        Text("Switch User Account 👥", fontWeight = FontWeight.Bold, color = NaturalPrimary)
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            "Test multi-user communication by switching active profile instantly:",
            style = MaterialTheme.typography.bodySmall.copy(color = NaturalOnSurfaceVariant),
          )
          registeredAccounts.forEach { acc ->
            val isCurrent = acc.id == user.id
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (isCurrent) NaturalPrimaryContainer else NaturalSecondaryContainer.copy(alpha = 0.5f),
              border = androidx.compose.foundation.BorderStroke(
                1.dp,
                if (isCurrent) NaturalPrimary else NaturalCardBorder,
              ),
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  if (!isCurrent) {
                    onSwitchAccount(acc)
                    showSwitchAccountDialog = false
                  }
                },
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Box(
                    modifier = Modifier
                      .size(40.dp)
                      .clip(CircleShape)
                      .background(NaturalSecondaryContainer),
                  ) {
                    AsyncImage(
                      model = ImageRequest.Builder(LocalContext.current)
                        .data(acc.avatarUrl)
                        .crossfade(true)
                        .build(),
                      contentDescription = acc.name,
                      modifier = Modifier.fillMaxSize(),
                      contentScale = ContentScale.Crop,
                    )
                  }
                  Column {
                    Text(
                      text = "${acc.name} ${acc.countryFlag}",
                      fontWeight = FontWeight.Bold,
                      fontSize = 14.sp,
                      color = NaturalPrimary,
                    )
                    Text(
                      text = acc.username,
                      fontSize = 11.sp,
                      color = NaturalOnSurfaceVariant,
                    )
                  }
                }
                if (isCurrent) {
                  Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = NaturalPrimary,
                  ) {
                    Text(
                      "ACTIVE",
                      color = Color.White,
                      fontSize = 9.sp,
                      fontWeight = FontWeight.Bold,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                  }
                } else {
                  Text(
                    "Switch →",
                    color = NaturalPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                  )
                }
              }
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = { showSwitchAccountDialog = false },
          colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
        ) {
          Text("Cancel")
        }
      },
    )
  }

  // Delete Account Confirmation Dialog (PRD Section 29)
  if (showDeleteAccountDialog) {
    AlertDialog(
      onDismissRequest = { showDeleteAccountDialog = false },
      shape = RoundedCornerShape(24.dp),
      containerColor = Color.White,
      title = {
        Text("Permanent Account Deletion ⚠️", fontWeight = FontWeight.Bold, color = Color(0xFFBA1A1A))
      },
      text = {
        Text(
          "Are you sure you want to permanently delete your account?\n\nPer PRD Section 29:\n• All profile data will be permanently purged\n• Your phone number will be unregistered from the directory\n• All private chats, active room memberships, and friend connections will be deleted permanently.\n\nThis action cannot be undone.",
          style = MaterialTheme.typography.bodySmall.copy(color = NaturalOnBackground),
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showDeleteAccountDialog = false
            onDeleteAccount()
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBA1A1A)),
        ) {
          Text("Delete Forever")
        }
      },
      dismissButton = {
        OutlinedButton(onClick = { showDeleteAccountDialog = false }) {
          Text("Cancel")
        }
      },
    )
  }
}

@Composable
fun ProfileStatItem(
  count: String,
  label: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Text(
      text = count,
      style = MaterialTheme.typography.titleMedium.copy(
        fontWeight = FontWeight.Bold,
        color = NaturalPrimary,
      ),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(
        color = NaturalOnSurfaceVariant,
        fontWeight = FontWeight.Medium,
      ),
    )
  }
}

@Composable
fun PreferenceToggleRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.weight(1f),
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(NaturalSecondaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = NaturalPrimary,
          modifier = Modifier.size(22.dp),
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall.copy(
            fontWeight = FontWeight.Bold,
            color = NaturalOnBackground,
          ),
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall.copy(
            color = NaturalOnSurfaceVariant,
          ),
        )
      }
    }

    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors = SwitchDefaults.colors(
        checkedThumbColor = Color.White,
        checkedTrackColor = NaturalPrimary,
        uncheckedThumbColor = NaturalCardBorder,
        uncheckedTrackColor = NaturalSecondaryContainer,
      ),
      modifier = Modifier.testTag(testTag),
    )
  }
}

@Composable
fun PrivacySelectorOption(
  title: String,
  selected: String,
  options: List<String>,
  onSelect: (String) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.labelMedium.copy(
        fontWeight = FontWeight.Bold,
        color = NaturalPrimary,
      ),
    )
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      options.forEach { opt ->
        val isSelected = selected.equals(opt, ignoreCase = true)
        Surface(
          shape = RoundedCornerShape(percent = 50),
          color = if (isSelected) NaturalPrimary else NaturalSecondaryContainer,
          modifier = Modifier
            .weight(1f)
            .clickable { onSelect(opt) },
        ) {
          Text(
            text = opt,
            color = if (isSelected) Color.White else NaturalOnSurfaceVariant,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
          )
        }
      }
    }
  }
}


