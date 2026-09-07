package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.model.ContactRelationshipStatus
import com.example.model.DeviceContact
import com.example.model.OliveMatchedContact
import com.example.model.RelationshipLevel
import com.example.model.User
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalOnBackground
import com.example.ui.theme.NaturalOnPrimary
import com.example.ui.theme.NaturalOnSurfaceVariant
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalPrimaryContainer
import com.example.ui.theme.NaturalSecondaryContainer

/**
 * Production Contacts & Friend Discovery Screen (Olive Phase 2)
 * Features:
 * - Real Android Contacts Provider reading with runtime READ_CONTACTS permission.
 * - E.164 phone number normalization using libphonenumber.
 * - Real-time Firestore matching (NEVER downloads complete user database).
 * - Distinct ON OLIVE and INVITE TO OLIVE sections.
 * - Real friend requests (Add Friend, Request Sent, Accept, Decline, Remove, Block) stored in Firestore.
 * - Native OS SMS/Share sheet integration for inviting contacts.
 * - Real error states when backend is unreachable (no fake contacts).
 */
@Composable
fun FriendsScreen(
  friends: List<User>,
  pendingContacts: List<User> = emptyList(),
  pendingRequests: List<User> = emptyList(),
  onOliveContacts: List<OliveMatchedContact> = emptyList(),
  inviteContacts: List<DeviceContact> = emptyList(),
  isDiscoveringContacts: Boolean = false,
  contactsDiscoveryError: String? = null,
  isContactsPermissionGranted: Boolean = false,
  onToggleContactsPermission: (Boolean) -> Unit = {},
  onDiscoverContacts: () -> Unit = {},
  onSendFriendRequest: (User) -> Unit = {},
  onInviteContact: (DeviceContact) -> Unit = {},
  onChatWithFriend: (User) -> Unit,
  onChallengeFriend: (User) -> Unit,
  onVoiceCallFriend: (User) -> Unit = {},
  onPlayGameFriend: (User) -> Unit = {},
  onInviteFriendsClick: () -> Unit = {},
  onRefreshContactsClick: () -> Unit = {},
  onAcceptRequest: (User) -> Unit = {},
  onRejectRequest: (User) -> Unit = {},
  onRemoveFriend: (User) -> Unit = {},
  onUpdateRelationshipLevel: (User, RelationshipLevel) -> Unit = { _, _ -> },
  onBlockUser: (User) -> Unit = {},
  onOpenMyQr: () -> Unit = {},
  onOpenScanner: () -> Unit = {},
  onAddFriendSubmit: (String) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  var searchQuery by remember { mutableStateOf("") }
  var showAddFriendDialog by remember { mutableStateOf(false) }

  // Native Android runtime permission launcher
  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { isGranted ->
    onToggleContactsPermission(isGranted)
    if (isGranted) {
      onDiscoverContacts()
    }
  }

  // Auto-discover contacts on launch if permission is granted
  LaunchedEffect(isContactsPermissionGranted) {
    if (isContactsPermissionGranted) {
      onDiscoverContacts()
    }
  }

  val tabs = listOf(
    "All (${onOliveContacts.size + inviteContacts.size})",
    "On Olive (${onOliveContacts.size})",
    "Invite (${inviteContacts.size})",
    "Friends (${friends.size})",
  )

  // Filtered lists based on search query
  val filteredOnOlive = onOliveContacts.filter { matched ->
    searchQuery.isBlank() ||
      matched.oliveUser.name.contains(searchQuery, ignoreCase = true) ||
      matched.oliveUser.username.contains(searchQuery, ignoreCase = true) ||
      matched.contact.displayName.contains(searchQuery, ignoreCase = true) ||
      matched.contact.normalizedPhoneNumber.contains(searchQuery)
  }

  val filteredInvite = inviteContacts.filter { contact ->
    searchQuery.isBlank() ||
      contact.displayName.contains(searchQuery, ignoreCase = true) ||
      contact.normalizedPhoneNumber.contains(searchQuery)
  }

  val filteredFriends = friends.filter { friend ->
    searchQuery.isBlank() ||
      friend.name.contains(searchQuery, ignoreCase = true) ||
      friend.username.contains(searchQuery, ignoreCase = true)
  }

  Box(modifier = modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .testTag("friends_screen_lazy_column"),
      contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Header: Contacts & Action Icons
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
              text = "Real phone contacts & friend discovery 🌿",
              style = MaterialTheme.typography.bodyMedium.copy(color = NaturalOnSurfaceVariant),
            )
          }

          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            IconButton(
              onClick = onRefreshContactsClick,
              modifier = Modifier
                .size(40.dp)
                .background(Color.White, CircleShape)
                .border(1.dp, NaturalCardBorder, CircleShape)
                .testTag("friends_refresh_button"),
            ) {
              Icon(Icons.Filled.Refresh, contentDescription = "Refresh Contacts", tint = NaturalPrimary)
            }

            IconButton(
              onClick = onInviteFriendsClick,
              modifier = Modifier
                .size(40.dp)
                .background(Color.White, CircleShape)
                .border(1.dp, NaturalCardBorder, CircleShape)
                .testTag("friends_invite_button"),
            ) {
              Icon(Icons.Filled.Share, contentDescription = "Invite Friends", tint = NaturalPrimary)
            }

            IconButton(
              onClick = onOpenMyQr,
              modifier = Modifier
                .size(40.dp)
                .background(Color.White, CircleShape)
                .border(1.dp, NaturalCardBorder, CircleShape)
                .testTag("friends_my_qr_button"),
            ) {
              Icon(Icons.Filled.QrCode, contentDescription = "My QR Code", tint = NaturalPrimary)
            }
          }
        }
      }

      // Runtime Contacts Permission Card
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
                "Olive reads your phone contacts to discover friends who have registered an Olive account. Unregistered contacts can be invited directly via SMS. No contact database is downloaded to other devices.",
                style = MaterialTheme.typography.bodyMedium.copy(color = NaturalOnSurfaceVariant),
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Button(
                  onClick = { permissionLauncher.launch(Manifest.permission.READ_CONTACTS) },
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
                  "Real Contact Discovery Active • Secure Batch Matching",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = Color(0xFF2E7D32),
                )
              }
              Text(
                "Rescan",
                fontSize = 12.sp,
                color = Color(0xFF1B5E20),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onDiscoverContacts() },
              )
            }
          }
        }
      }

      // Real-time Discovery Progress Indicator
      if (isDiscoveringContacts) {
        item {
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = NaturalPrimary,
                strokeWidth = 2.5.dp,
              )
              Column {
                Text(
                  "Discovering Contacts on Olive...",
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                  color = NaturalPrimary,
                )
                Text(
                  "Matching phone numbers securely with registered accounts",
                  fontSize = 11.sp,
                  color = NaturalOnSurfaceVariant,
                )
              }
            }
          }
        }
      }

      // Real Backend Error State (No fake contacts!)
      if (contactsDiscoveryError != null && !isDiscoveringContacts) {
        item {
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF0F0)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFCDD2)),
            modifier = Modifier.fillMaxWidth().testTag("contacts_discovery_error_card"),
          ) {
            Row(
              modifier = Modifier.padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(Icons.Filled.Warning, contentDescription = null, tint = Color(0xFFD32F2F))
                Column {
                  Text(
                    "Backend Connection Error",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color(0xFFB71C1C),
                  )
                  Text(
                    contactsDiscoveryError,
                    fontSize = 11.sp,
                    color = Color(0xFFC62828),
                  )
                }
              }
              Button(
                onClick = onRefreshContactsClick,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
              ) {
                Text("Retry", fontSize = 11.sp, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }

      // Search Bar
      item {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text("Search by name, username, or phone...") },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = NaturalPrimary) },
          trailingIcon = {
            if (searchQuery.isNotBlank()) {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(Icons.Filled.Close, contentDescription = "Clear", tint = NaturalOnSurfaceVariant)
              }
            }
          },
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

      // =====================================================================
      // SECTION 1: ON OLIVE (Contacts registered with verified Olive accounts)
      // =====================================================================
      if (selectedTab == 0 || selectedTab == 1) {
        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "ON OLIVE (${filteredOnOlive.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = NaturalPrimary,
              )
              Surface(
                shape = RoundedCornerShape(percent = 50),
                color = Color(0xFFE8F5E9),
              ) {
                Text(
                  "Verified",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF2E7D32),
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            }
            Text(
              "Registered Users",
              fontSize = 11.sp,
              color = NaturalOnSurfaceVariant,
            )
          }
        }

        if (filteredOnOlive.isEmpty()) {
          item {
            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = Color.White),
              border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text("🌿", fontSize = 28.sp)
                Text(
                  if (!isContactsPermissionGranted) "Grant contacts permission to see who is on Olive"
                  else if (searchQuery.isNotBlank()) "No matching Olive users for \"$searchQuery\""
                  else "None of your contacts are on Olive yet",
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                  color = NaturalPrimary,
                )
                Text(
                  "Invite them below so you can chat and play games together!",
                  fontSize = 11.sp,
                  color = NaturalOnSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }
        } else {
          items(filteredOnOlive, key = { it.oliveUser.id }) { matched ->
            OliveContactCard(
              matchedContact = matched,
              onChatClick = { onChatWithFriend(matched.oliveUser) },
              onVoiceCallClick = { onVoiceCallFriend(matched.oliveUser) },
              onPlayClick = { onPlayGameFriend(matched.oliveUser) },
              onSendFriendRequest = { onSendFriendRequest(matched.oliveUser) },
              onAcceptRequest = { onAcceptRequest(matched.oliveUser) },
              onDeclineRequest = { onRejectRequest(matched.oliveUser) },
              onRemoveFriend = { onRemoveFriend(matched.oliveUser) },
              onBlockUser = { onBlockUser(matched.oliveUser) },
            )
          }
        }
      }

      // =====================================================================
      // SECTION 2: INVITE TO OLIVE (Contacts not registered on Olive)
      // =====================================================================
      if (selectedTab == 0 || selectedTab == 2) {
        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "INVITE TO OLIVE (${filteredInvite.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = NaturalPrimary,
              )
              Surface(
                shape = RoundedCornerShape(percent = 50),
                color = Color(0xFFF1F5F9),
              ) {
                Text(
                  "Not Registered",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF475569),
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            }
            Text(
              "Native SMS/Share",
              fontSize = 11.sp,
              color = NaturalOnSurfaceVariant,
            )
          }
        }

        if (filteredInvite.isEmpty()) {
          item {
            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = Color.White),
              border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text("🎉", fontSize = 28.sp)
                Text(
                  if (!isContactsPermissionGranted) "Grant contacts permission to invite friends"
                  else if (searchQuery.isNotBlank()) "No unregistered contacts match \"$searchQuery\""
                  else "All your contacts are already on Olive!",
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                  color = NaturalPrimary,
                )
              }
            }
          }
        } else {
          items(filteredInvite, key = { it.id }) { contact ->
            InviteContactCard(
              contact = contact,
              onInviteClick = { onInviteContact(contact) },
            )
          }
        }
      }

      // =====================================================================
      // SECTION 3: ACCEPTED FRIENDS TAB
      // =====================================================================
      if (selectedTab == 3) {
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
                  text = "No friends added yet",
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = NaturalPrimary,
                  ),
                )
                Text(
                  text = "Add contacts from 'On Olive' to chat, voice call, and play games together.",
                  style = MaterialTheme.typography.bodySmall.copy(
                    color = NaturalOnSurfaceVariant,
                    textAlign = TextAlign.Center,
                  ),
                )
                Button(
                  onClick = { selectedTab = 1 },
                  shape = RoundedCornerShape(12.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
                  modifier = Modifier.padding(top = 6.dp),
                ) {
                  Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Find Friends on Olive")
                }
              }
            }
          }
        } else {
          items(filteredFriends, key = { it.id }) { friend ->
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

    // Floating Action Button: Add Contact Directly
    FloatingActionButton(
      onClick = { showAddFriendDialog = true },
      containerColor = NaturalPrimary,
      contentColor = NaturalOnPrimary,
      shape = CircleShape,
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(end = 20.dp, bottom = 100.dp)
        .testTag("add_friend_fab"),
    ) {
      Icon(Icons.Filled.PersonAdd, contentDescription = "Add Contact")
    }
  }

  // Dialog for direct phone addition / username search
  if (showAddFriendDialog) {
    AddFriendDialog(
      onDismiss = { showAddFriendDialog = false },
      onSubmit = { phone ->
        onAddFriendSubmit(phone)
        showAddFriendDialog = false
      },
      onScanQr = {
        showAddFriendDialog = false
        onOpenScanner()
      },
    )
  }
}

/**
 * Card for contacts discovered on Olive.
 * Shows Olive profile, relationship state, and permitted actions.
 */
@Composable
fun OliveContactCard(
  matchedContact: OliveMatchedContact,
  onChatClick: () -> Unit,
  onVoiceCallClick: () -> Unit,
  onPlayClick: () -> Unit,
  onSendFriendRequest: () -> Unit,
  onAcceptRequest: () -> Unit,
  onDeclineRequest: () -> Unit,
  onRemoveFriend: () -> Unit,
  onBlockUser: () -> Unit,
) {
  val user = matchedContact.oliveUser
  val contact = matchedContact.contact
  val status = matchedContact.relationshipStatus
  var menuExpanded by remember { mutableStateOf(false) }

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
    modifier = Modifier
      .fillMaxWidth()
      .shadow(1.dp, RoundedCornerShape(18.dp), ambientColor = NaturalPrimary.copy(alpha = 0.05f))
      .testTag("olive_contact_card_${user.id}"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Avatar + User Details
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(modifier = Modifier.size(50.dp)) {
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
            if (user.isOnline) {
              Box(
                modifier = Modifier
                  .size(13.dp)
                  .clip(CircleShape)
                  .background(Color(0xFF2A9D8F))
                  .border(2.dp, Color.White, CircleShape)
                  .align(Alignment.BottomEnd),
              )
            }
          }

          Column(modifier = Modifier.weight(1f)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = "${user.name} ${user.countryFlag}",
                style = MaterialTheme.typography.titleMedium.copy(
                  fontWeight = FontWeight.Bold,
                  fontSize = 15.sp,
                  color = NaturalPrimary,
                ),
              )
              Icon(
                Icons.Filled.Verified,
                contentDescription = "Verified Olive Account",
                tint = Color(0xFF2E7D32),
                modifier = Modifier.size(15.dp),
              )
            }

            Text(
              text = user.username,
              style = MaterialTheme.typography.bodySmall.copy(
                color = NaturalOnSurfaceVariant,
                fontSize = 12.sp,
              ),
            )

            // Contact book name label
            Text(
              text = "Saved as: ${contact.displayName} • ${contact.normalizedPhoneNumber}",
              style = MaterialTheme.typography.labelSmall.copy(
                color = Color(0xFF64748B),
                fontSize = 10.sp,
              ),
            )
          }
        }

        // Relationship options menu (only if friends or has options)
        if (status == ContactRelationshipStatus.FRIENDS || status == ContactRelationshipStatus.NONE) {
          Box {
            IconButton(onClick = { menuExpanded = true }) {
              Icon(Icons.Filled.MoreVert, contentDescription = "Options", tint = NaturalOnSurfaceVariant)
            }

            DropdownMenu(
              expanded = menuExpanded,
              onDismissRequest = { menuExpanded = false },
            ) {
              if (status == ContactRelationshipStatus.FRIENDS) {
                DropdownMenuItem(
                  text = { Text("Remove Friend", color = Color(0xFFBA1A1A)) },
                  onClick = {
                    onRemoveFriend()
                    menuExpanded = false
                  },
                )
              }
              DropdownMenuItem(
                text = { Text("🚫 Block User", color = Color(0xFFBA1A1A)) },
                onClick = {
                  onBlockUser()
                  menuExpanded = false
                },
              )
            }
          }
        }
      }

      // Contextual Action Buttons based on Relationship State
      when (status) {
        ContactRelationshipStatus.FRIENDS -> {
          // Permitted actions: Message / Call / Play
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Button(
              onClick = onChatClick,
              shape = RoundedCornerShape(10.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = NaturalPrimaryContainer,
                contentColor = NaturalPrimary,
              ),
              modifier = Modifier
                .weight(1f)
                .testTag("olive_contact_chat_${user.id}"),
            ) {
              Icon(Icons.Filled.ChatBubble, contentDescription = null, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Chat", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }

            Button(
              onClick = onVoiceCallClick,
              shape = RoundedCornerShape(10.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFE8F5E9),
                contentColor = Color(0xFF1B5E20),
              ),
              modifier = Modifier
                .weight(1f)
                .testTag("olive_contact_call_${user.id}"),
            ) {
              Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Voice", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }

            Button(
              onClick = onPlayClick,
              shape = RoundedCornerShape(10.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = NaturalSecondaryContainer,
                contentColor = NaturalPrimary,
              ),
              modifier = Modifier
                .weight(1f)
                .testTag("olive_contact_play_${user.id}"),
            ) {
              Icon(Icons.Filled.SportsEsports, contentDescription = null, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Play", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
          }
        }

        ContactRelationshipStatus.REQUEST_SENT -> {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFF1F5F9),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                Icons.Filled.HourglassTop,
                contentDescription = null,
                tint = NaturalOnSurfaceVariant,
                modifier = Modifier.size(14.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                "Friend Request Sent • Pending Confirmation",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = NaturalOnSurfaceVariant,
              )
            }
          }
        }

        ContactRelationshipStatus.REQUEST_RECEIVED -> {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Button(
              onClick = onAcceptRequest,
              shape = RoundedCornerShape(10.dp),
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
              modifier = Modifier
                .weight(1f)
                .testTag("olive_contact_accept_${user.id}"),
            ) {
              Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(15.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Accept", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }

            OutlinedButton(
              onClick = onDeclineRequest,
              shape = RoundedCornerShape(10.dp),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFBA1A1A)),
              modifier = Modifier
                .weight(1f)
                .testTag("olive_contact_decline_${user.id}"),
            ) {
              Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(15.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Decline", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
          }
        }

        ContactRelationshipStatus.NONE -> {
          Button(
            onClick = onSendFriendRequest,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("olive_contact_add_friend_${user.id}"),
          ) {
            Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add Friend", fontWeight = FontWeight.Bold, fontSize = 12.sp)
          }
        }

        ContactRelationshipStatus.BLOCKED -> {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFFFEBEE),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              "🚫 Blocked",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFFC62828),
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(vertical = 8.dp),
            )
          }
        }
      }
    }
  }
}

/**
 * Card for contacts who are not registered on Olive.
 * Offers native OS SMS/Share sheet integration.
 */
@Composable
fun InviteContactCard(
  contact: DeviceContact,
  onInviteClick: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("invite_contact_card_${contact.id}"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Initials avatar
        Box(
          modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Color(0xFFE2E8F0)),
          contentAlignment = Alignment.Center,
        ) {
          val initials = contact.displayName.trim().take(1).uppercase()
          Text(
            text = if (initials.isNotBlank()) initials else "👤",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = NaturalPrimary,
          )
        }

        Column {
          Text(
            text = contact.displayName,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = NaturalPrimary,
          )
          Text(
            text = contact.normalizedPhoneNumber,
            fontSize = 12.sp,
            color = NaturalOnSurfaceVariant,
          )
        }
      }

      Button(
        onClick = onInviteClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = NaturalSecondaryContainer,
          contentColor = NaturalPrimary,
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        modifier = Modifier.testTag("invite_contact_button_${contact.id}"),
      ) {
        Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Invite", fontWeight = FontWeight.Bold, fontSize = 12.sp)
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
