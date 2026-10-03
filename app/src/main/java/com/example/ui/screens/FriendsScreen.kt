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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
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
import kotlinx.coroutines.launch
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
import com.example.data.ContactsManager
import com.example.data.RealBackendRepository
import com.example.model.ContactRelationshipStatus
import com.example.model.DeviceContact
import com.example.model.OliveMatchedContact
import com.example.model.RelationshipLevel
import com.example.model.User
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalOnBackground
import com.example.ui.theme.NaturalOnPrimary
import com.example.ui.theme.DarkOliveSecondary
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
  currentUser: User? = null,
  registeredAccounts: List<User> = emptyList(),
  closeFriends: List<User> = emptyList(),
  besties: List<User> = emptyList(),
  pendingContacts: List<User> = emptyList(),
  pendingRequests: List<User> = emptyList(),
  sentPendingRequests: List<User> = emptyList(),
  onOliveContacts: List<OliveMatchedContact> = emptyList(),
  inviteContacts: List<DeviceContact> = emptyList(),
  isDiscoveringContacts: Boolean = false,
  contactsDiscoveryError: String? = null,
  isContactsPermissionGranted: Boolean = false,
  onToggleContactsPermission: (Boolean) -> Unit = {},
  onDiscoverContacts: () -> Unit = {},
  onSendFriendRequest: (User) -> Unit = {},
  onCancelSentFriendRequest: (User) -> Unit = {},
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
  onViewUserProfile: (User) -> Unit = {},
  userSearchResults: List<User> = emptyList(),
  isUserSearching: Boolean = false,
  onSearchUsersQuery: (String) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  var searchQuery by remember { mutableStateOf("") }
  var friendCategoryFilter by remember { mutableStateOf("ALL") } // "ALL", "CLOSE_FRIEND", "BESTIE"
  var userToRemoveFriend by remember { mutableStateOf<User?>(null) }
  var userToBlock by remember { mutableStateOf<User?>(null) }
  var showAddFriendDialog by remember { mutableStateOf(false) }
  var showPermissionRationaleDialog by remember { mutableStateOf(false) }
  var permissionDeniedByUser by remember { mutableStateOf(false) }

  // Confirmation Dialog: Remove Friend (PRD Part 4 Section 7)
  if (userToRemoveFriend != null) {
    AlertDialog(
      onDismissRequest = { userToRemoveFriend = null },
      title = { Text("Remove Friend", fontWeight = FontWeight.Bold, color = NaturalPrimary) },
      text = {
        Text(
          "Are you sure you want to remove ${userToRemoveFriend?.name} from your friends?",
          color = NaturalOnSurfaceVariant,
          fontSize = 13.sp,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            userToRemoveFriend?.let { onRemoveFriend(it) }
            userToRemoveFriend = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBA1A1A)),
          shape = RoundedCornerShape(10.dp),
        ) {
          Text("Remove Friend", fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        OutlinedButton(
          onClick = { userToRemoveFriend = null },
          shape = RoundedCornerShape(10.dp),
        ) {
          Text("Cancel")
        }
      },
      containerColor = com.example.ui.theme.DarkOliveSecondary,
      shape = RoundedCornerShape(20.dp),
    )
  }

  // Confirmation Dialog: Block User (PRD Part 4 Section 18)
  if (userToBlock != null) {
    AlertDialog(
      onDismissRequest = { userToBlock = null },
      title = { Text("Block User", fontWeight = FontWeight.Bold, color = Color(0xFFBA1A1A)) },
      text = {
        Text(
          "Are you sure you want to block ${userToBlock?.name}? They will not be able to message, voice call, or interact with you.",
          color = NaturalOnSurfaceVariant,
          fontSize = 13.sp,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            userToBlock?.let { onBlockUser(it) }
            userToBlock = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBA1A1A)),
          shape = RoundedCornerShape(10.dp),
        ) {
          Text("Block", fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        OutlinedButton(
          onClick = { userToBlock = null },
          shape = RoundedCornerShape(10.dp),
        ) {
          Text("Cancel")
        }
      },
      containerColor = com.example.ui.theme.DarkOliveSecondary,
      shape = RoundedCornerShape(20.dp),
    )
  }

  // Native Android runtime permission launcher
  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { isGranted ->
    onToggleContactsPermission(isGranted)
    permissionDeniedByUser = !isGranted
    if (isGranted) {
      onDiscoverContacts()
    }
  }

  // Auto-discover contacts on launch ONLY if permission is already granted (do NOT request on launch!)
  LaunchedEffect(isContactsPermissionGranted) {
    if (isContactsPermissionGranted) {
      onDiscoverContacts()
    }
  }

  // Pre-permission explanation dialog (PRD Part 3 Section 1)
  if (showPermissionRationaleDialog) {
    AlertDialog(
      onDismissRequest = { showPermissionRationaleDialog = false },
      title = {
        Text("Find Friends from Contacts", fontWeight = FontWeight.Bold, color = NaturalPrimary)
      },
      text = {
        Text(
          "Allow access to your contacts to find friends who are already using the app.",
          color = NaturalOnSurfaceVariant,
          fontSize = 13.sp,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showPermissionRationaleDialog = false
            permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
          },
          colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
          shape = RoundedCornerShape(10.dp),
        ) {
          Text("Continue", fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        OutlinedButton(
          onClick = { showPermissionRationaleDialog = false },
          shape = RoundedCornerShape(10.dp),
        ) {
          Text("Not Now")
        }
      },
      containerColor = com.example.ui.theme.DarkOliveSecondary,
      shape = RoundedCornerShape(20.dp),
    )
  }

  val allDiscoverUsers = (registeredAccounts + userSearchResults)
    .filter { it.id != currentUser?.id && it.id.isNotBlank() }
    .distinctBy { it.id }

  val filteredDiscoverUsers = allDiscoverUsers.filter { user ->
    searchQuery.isBlank() ||
      user.name.contains(searchQuery, ignoreCase = true) ||
      user.username.contains(searchQuery, ignoreCase = true) ||
      user.phone.contains(searchQuery)
  }

  val tabs = listOf(
    "My Friends (${friends.size})",
    "Discover (${filteredDiscoverUsers.size})",
    "Requests (${pendingRequests.size + sentPendingRequests.size})",
    "From Contacts (${onOliveContacts.size})",
    "Invite (${inviteContacts.size})",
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

  val friendsByCategory = when (friendCategoryFilter) {
    "BESTIE" -> friends.filter { it.relationshipLevel == RelationshipLevel.BESTIE }
    "CLOSE_FRIEND" -> friends.filter { it.relationshipLevel == RelationshipLevel.CLOSE_FRIEND }
    else -> friends
  }

  val filteredFriends = friendsByCategory.filter { friend ->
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
      // Header: Friends & Action Icons
      item {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Friends",
                style = MaterialTheme.typography.headlineLarge.copy(
                  fontWeight = FontWeight.Bold,
                  color = NaturalPrimary,
                ),
                modifier = Modifier.testTag("friends_title"),
              )
              Text(
                text = "Real OLIVE network & friend discovery 🌿",
                style = MaterialTheme.typography.bodyMedium.copy(color = NaturalOnSurfaceVariant),
              )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
              IconButton(
                onClick = onRefreshContactsClick,
                modifier = Modifier
                  .size(44.dp)
                  .testTag("friends_refresh_button"),
              ) {
                Icon(Icons.Filled.Refresh, contentDescription = "Refresh Contacts", tint = com.example.ui.theme.DarkOliveText)
              }

              IconButton(
                onClick = onOpenMyQr,
                modifier = Modifier
                  .size(44.dp)
                  .testTag("friends_my_qr_button"),
              ) {
                Icon(Icons.Filled.QrCode, contentDescription = "My QR Code", tint = com.example.ui.theme.DarkOliveText)
              }
            }
          }

          // Quick Action Buttons (PRD Section 2, 8 & 12)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Button(
              onClick = onRefreshContactsClick,
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF384A22),
                contentColor = Color(0xFFF1F4E8),
              ),
              border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF8FAF45).copy(alpha = 0.5f)),
              modifier = Modifier
                .weight(1.1f)
                .height(44.dp)
                .testTag("friends_sync_contacts_button"),
            ) {
              Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFFBAC7A7))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Sync Contacts", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }

            Button(
              onClick = { showAddFriendDialog = true },
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xB31E2A15),
                contentColor = Color(0xFFF1F4E8),
              ),
              border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x666B8349)),
              modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .testTag("friends_find_friend_button"),
            ) {
              Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFFBAC7A7))
              Spacer(modifier = Modifier.width(6.dp))
              Text("＋ Find Friend", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }

            IconButton(
              onClick = onInviteFriendsClick,
              modifier = Modifier
                .size(44.dp)
                .background(Color(0xB31E2A15), RoundedCornerShape(14.dp))
                .border(1.dp, Color(0x666B8349), RoundedCornerShape(14.dp))
                .testTag("friends_invite_prominent_button"),
            ) {
              Icon(Icons.Filled.Share, contentDescription = "Invite Friends to OLIVE", tint = Color(0xFFBAC7A7), modifier = Modifier.size(18.dp))
            }
          }
        }
      }

      // Runtime Contacts Permission Card (When permission is not granted) - Olive botanical aesthetic!
      if (!isContactsPermissionGranted) {
        item {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xB31E2A15)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x666B8349)),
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
                Icon(Icons.Filled.Security, contentDescription = null, tint = Color(0xFFBAC7A7))
                Text(
                  if (permissionDeniedByUser) "Contacts Permission Required" else "Find Friends from Contacts",
                  fontWeight = FontWeight.Bold,
                  fontSize = 15.sp,
                  color = Color(0xFFF1F4E8),
                )
              }
              Text(
                if (permissionDeniedByUser)
                  "Contacts permission is required to find friends from your phone contacts."
                else
                  "Allow access to your contacts to find friends who are already using the app.",
                style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFBAC7A7)),
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Button(
                  onClick = { showPermissionRationaleDialog = true },
                  shape = RoundedCornerShape(12.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF384A22), contentColor = Color(0xFFF1F4E8)),
                  border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF8FAF45).copy(alpha = 0.5f)),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("allow_contacts_button"),
                ) {
                  Text(if (permissionDeniedByUser) "Allow Contacts Access" else "Find Friends from Contacts", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                OutlinedButton(
                  onClick = { selectedTab = 1 },
                  shape = RoundedCornerShape(12.dp),
                  border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x666B8349)),
                  colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFBAC7A7)),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("not_now_contacts_button"),
                ) {
                  Text("Discover Users", fontSize = 12.sp)
                }
              }
            }
          }
        }
      } else {
        item {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0x332A381D),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x666B8349)),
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
                Icon(Icons.Filled.Verified, contentDescription = null, tint = Color(0xFF8FAF45), modifier = Modifier.size(16.dp))
                Text(
                  "Phone Contacts Synced • Real matching active",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = Color(0xFFDFE6C8),
                )
              }
              Text(
                "Sync",
                fontSize = 12.sp,
                color = Color(0xFFDFE6C8),
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                  .clickable { onRefreshContactsClick() }
                  .padding(4.dp),
              )
            }
          }
        }
      }

      // Real-time Discovery Progress Indicator (Section 19)
      if (isDiscoveringContacts) {
        item {
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.DarkOliveSecondary),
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
                  "Finding your friends...",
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

      // Search Bar (Section 22)
      item {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = {
            searchQuery = it
            onSearchUsersQuery(it)
          },
          placeholder = { Text("Search username or name") },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = NaturalPrimary) },
          trailingIcon = {
            if (searchQuery.isNotBlank()) {
              IconButton(onClick = {
                searchQuery = ""
                onSearchUsersQuery("")
              }) {
                Icon(Icons.Filled.Close, contentDescription = "Clear", tint = NaturalOnSurfaceVariant)
              }
            }
          },
          shape = RoundedCornerShape(16.dp),
          singleLine = true,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NaturalPrimary,
            unfocusedBorderColor = NaturalCardBorder,
            focusedContainerColor = com.example.ui.theme.DarkOliveSecondary,
            unfocusedContainerColor = com.example.ui.theme.DarkOliveSecondary,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("friends_search_input"),
        )
      }

      // Filter Tabs
      item {
        ScrollableTabRow(
          selectedTabIndex = selectedTab,
          containerColor = Color.Transparent,
          divider = {},
          indicator = {},
          edgePadding = 0.dp,
        ) {
          tabs.forEachIndexed { index, title ->
            val isSelected = selectedTab == index
            Surface(
              shape = RoundedCornerShape(percent = 50),
              color = if (isSelected) com.example.ui.theme.DarkOliveAccent else com.example.ui.theme.DarkOliveSecondary,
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
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
              )
            }
          }
        }
      }

      // =====================================================================
      // SECTION 0: FRIENDS LIST TAB (PRD Part 4 Sections 5, 8, 10, 12, 13)
      // =====================================================================
      if (selectedTab == 0) {
        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            FilterChip(
              selected = friendCategoryFilter == "ALL",
              onClick = { friendCategoryFilter = "ALL" },
              label = { Text("All (${friends.size})") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = NaturalPrimary,
                selectedLabelColor = Color.White,
              ),
            )
            FilterChip(
              selected = friendCategoryFilter == "CLOSE_FRIEND",
              onClick = { friendCategoryFilter = "CLOSE_FRIEND" },
              label = { Text("Close Friends (${closeFriends.size}) 💚") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = NaturalPrimary,
                selectedLabelColor = Color.White,
              ),
            )
            FilterChip(
              selected = friendCategoryFilter == "BESTIE",
              onClick = { friendCategoryFilter = "BESTIE" },
              label = { Text("Besties (${besties.size}) ⭐") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = NaturalPrimary,
                selectedLabelColor = Color.White,
              ),
            )
          }
        }

        if (filteredFriends.isEmpty()) {
          item {
            Card(
              shape = RoundedCornerShape(20.dp),
              colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.DarkOliveSecondary),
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
                Text(if (friends.isEmpty()) "👥" else "🔍", fontSize = 36.sp)
                Text(
                  text = if (friends.isEmpty()) "No friends added yet"
                  else "No friends match your filter",
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = NaturalPrimary,
                  ),
                )
                Text(
                  text = if (friends.isEmpty())
                    "Add contacts from 'Discover' or search registered users to chat, voice call, and play games together."
                  else
                    "Try selecting a different filter chip or adjusting your search query.",
                  style = MaterialTheme.typography.bodySmall.copy(
                    color = NaturalOnSurfaceVariant,
                    textAlign = TextAlign.Center,
                  ),
                )
                if (friends.isEmpty()) {
                  Button(
                    onClick = { selectedTab = 1 },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
                    modifier = Modifier.padding(top = 6.dp),
                  ) {
                    Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Discover People on OLIVE")
                  }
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
              onRemoveFriend = { userToRemoveFriend = friend },
              onBlock = { userToBlock = friend },
              onViewProfile = { onViewUserProfile(friend) },
            )
          }
        }
      }

      // =====================================================================
      // SECTION 1: DISCOVER REGISTERED OLIVE USERS (PRD Section 1 & 2)
      // =====================================================================
      if (selectedTab == 1) {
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
                text = "ON OLIVE (${filteredDiscoverUsers.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = NaturalPrimary,
              )
              Surface(
                shape = RoundedCornerShape(percent = 50),
                color = Color(0xFFE8F5E9),
              ) {
                Text(
                  "Real Members",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF2E7D32),
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            }
            IconButton(onClick = onRefreshContactsClick, modifier = Modifier.size(32.dp)) {
              Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = NaturalPrimary, modifier = Modifier.size(18.dp))
            }
          }
        }

        if (isUserSearching) {
          item {
            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = DarkOliveSecondary),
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
                Text(
                  "Searching registered users...",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = NaturalPrimary,
                )
              }
            }
          }
        }

        if (filteredDiscoverUsers.isEmpty() && !isUserSearching) {
          item {
            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.DarkOliveSecondary),
              border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text("🌿", fontSize = 32.sp)
                Text(
                  text = if (searchQuery.isNotBlank()) "No users found matching \"$searchQuery\""
                  else "No other registered members found yet",
                  fontWeight = FontWeight.Bold,
                  fontSize = 14.sp,
                  color = NaturalPrimary,
                  textAlign = TextAlign.Center,
                )
                Text(
                  text = if (searchQuery.isNotBlank()) "Try searching by exact phone number or username."
                  else "Invite your friends to OLIVE using their phone number!",
                  fontSize = 11.sp,
                  color = NaturalOnSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Button(
                    onClick = { showAddFriendDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
                  ) {
                    Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Search by Phone", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                  }
                  OutlinedButton(
                    onClick = onInviteFriendsClick,
                    shape = RoundedCornerShape(10.dp),
                  ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Invite to OLIVE", fontSize = 11.sp)
                  }
                }
              }
            }
          }
        } else {
          items(filteredDiscoverUsers, key = { "discover_" + it.id }) { user ->
            val isFriend = friends.any { it.id == user.id }
            val hasSent = sentPendingRequests.any { it.id == user.id }
            val hasReceived = pendingRequests.any { it.id == user.id }

            DiscoverUserCard(
              user = user,
              isFriend = isFriend,
              hasSentRequest = hasSent,
              hasReceivedRequest = hasReceived,
              onSendFriendRequest = { onSendFriendRequest(user) },
              onCancelSentRequest = { onCancelSentFriendRequest(user) },
              onAcceptRequest = { onAcceptRequest(user) },
              onDeclineRequest = { onRejectRequest(user) },
              onChatClick = { onChatWithFriend(user) },
              onViewProfile = { onViewUserProfile(user) },
              onBlockUser = { userToBlock = user },
            )
          }
        }
      }

      // =====================================================================
      // SECTION 2: FRIEND REQUESTS TAB (PRD Section 7)
      // =====================================================================
      if (selectedTab == 2) {
        // Incoming Requests Sub-Header
        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "INCOMING REQUESTS (${pendingRequests.size})",
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
              color = NaturalPrimary,
            )
            if (pendingRequests.isNotEmpty()) {
              Surface(
                shape = RoundedCornerShape(percent = 50),
                color = Color(0xFFE8F5E9),
              ) {
                Text(
                  "Action Required",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF2E7D32),
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            }
          }
        }

        if (pendingRequests.isEmpty()) {
          item {
            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.DarkOliveSecondary),
              border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text("📬", fontSize = 28.sp)
                Text(
                  "No pending incoming requests",
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                  color = NaturalPrimary,
                )
                Text(
                  "When someone sends you a friend request, it will appear here for you to accept or decline.",
                  fontSize = 11.sp,
                  color = NaturalOnSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }
        } else {
          items(pendingRequests, key = { "incoming_" + it.id }) { user ->
            FriendRequestCard(
              user = user,
              onAccept = { onAcceptRequest(user) },
              onDecline = { onRejectRequest(user) },
              onViewProfile = { onViewUserProfile(user) },
            )
          }
        }

        // Outgoing Requests Sub-Header
        item {
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "SENT REQUESTS (${sentPendingRequests.size})",
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
              color = NaturalPrimary,
            )
          }
        }

        if (sentPendingRequests.isEmpty()) {
          item {
            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.DarkOliveSecondary),
              border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                "You have no outgoing friend requests waiting for response.",
                fontSize = 11.sp,
                color = NaturalOnSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(16.dp),
              )
            }
          }
        } else {
          items(sentPendingRequests, key = { "sent_" + it.id }) { user ->
            SentFriendRequestCard(
              user = user,
              onCancel = { onCancelSentFriendRequest(user) },
            )
          }
        }
      }

      // =====================================================================
      // SECTION 3: FROM YOUR CONTACTS (PRD Section 4)
      // =====================================================================
      if (selectedTab == 3) {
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
                text = "FROM YOUR CONTACTS (${filteredOnOlive.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = NaturalPrimary,
              )
              Surface(
                shape = RoundedCornerShape(percent = 50),
                color = Color(0xFFE8F5E9),
              ) {
                Text(
                  "On OLIVE",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF2E7D32),
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            }
            Text(
              "Verified Users",
              fontSize = 11.sp,
              color = NaturalOnSurfaceVariant,
            )
          }
        }

        if (filteredOnOlive.isEmpty() && !isDiscoveringContacts) {
          item {
            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.DarkOliveSecondary),
              border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text("🌿", fontSize = 30.sp)
                Text(
                  if (!isContactsPermissionGranted)
                    "Contacts permission is required to find friends from your phone contacts."
                  else if (searchQuery.isNotBlank())
                    "No matching contacts found for \"$searchQuery\""
                  else
                    "No friends from your contacts on OLIVE yet.",
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                  color = NaturalPrimary,
                  textAlign = TextAlign.Center,
                )
                if (isContactsPermissionGranted && searchQuery.isBlank()) {
                  Text(
                    "You can discover other registered users or invite your contacts.",
                    fontSize = 11.sp,
                    color = NaturalOnSurfaceVariant,
                    textAlign = TextAlign.Center,
                  )
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                      onClick = { selectedTab = 1 },
                      shape = RoundedCornerShape(10.dp),
                      colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
                    ) {
                      Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(14.dp))
                      Spacer(modifier = Modifier.width(4.dp))
                      Text("Discover Users", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                      onClick = { selectedTab = 4 },
                      shape = RoundedCornerShape(10.dp),
                    ) {
                      Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                      Spacer(modifier = Modifier.width(4.dp))
                      Text("Invite Contacts", fontSize = 11.sp)
                    }
                  }
                } else if (!isContactsPermissionGranted) {
                  Button(
                    onClick = { showPermissionRationaleDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
                  ) {
                    Text("Allow Contacts Access", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                  }
                }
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
      // SECTION 4: INVITE TO OLIVE (Unregistered Contacts, PRD Section 5)
      // =====================================================================
      if (selectedTab == 4) {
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
                  "Not on OLIVE",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF475569),
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            }
            Text(
              "Native Share Sheet",
              fontSize = 11.sp,
              color = NaturalOnSurfaceVariant,
            )
          }
        }

        if (filteredInvite.isEmpty()) {
          item {
            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.DarkOliveSecondary),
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
                  else "All your contacts are already registered!",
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

  // Dialog for direct phone addition / user search with full verification flow
  if (showAddFriendDialog) {
    AddFriendDialog(
      currentUser = currentUser,
      onDismiss = { showAddFriendDialog = false },
      onSubmit = { phone ->
        onAddFriendSubmit(phone)
      },
      onChatWithFriend = { friendUser ->
        showAddFriendDialog = false
        onChatWithFriend(friendUser)
      },
      onFriendAdded = {
        onRefreshContactsClick()
      },
      onScanQr = {
        showAddFriendDialog = false
        onOpenScanner()
      },
      onViewUserProfile = { user ->
        showAddFriendDialog = false
        onViewUserProfile(user)
      },
      onInviteFriends = {
        showAddFriendDialog = false
        onInviteFriendsClick()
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
    colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.DarkOliveSecondary),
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
                text = user.name,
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
              text = if (user.username.startsWith("@")) user.username else "@${user.username}",
              style = MaterialTheme.typography.bodySmall.copy(
                color = NaturalOnSurfaceVariant,
                fontSize = 12.sp,
              ),
            )

            // Country display
            Text(
              text = "${user.countryFlag.ifBlank { "🇵🇰" }} ${user.country.ifBlank { "Pakistan" }}",
              style = MaterialTheme.typography.bodySmall.copy(
                color = Color(0xFF475569),
                fontSize = 11.sp,
              ),
            )

            // Contact book name label & privacy-masked phone number
            Text(
              text = "In contacts as: ${contact.displayName} • ${ContactsManager.maskPhoneNumber(contact.normalizedPhoneNumber)}",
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
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.DarkOliveAccent),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            modifier = Modifier
              .height(38.dp)
              .testTag("olive_contact_add_friend_${user.id}"),
          ) {
            Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("＋ Add Friend", fontWeight = FontWeight.Bold, fontSize = 12.sp)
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
    colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.DarkOliveSecondary),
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
            text = "Your friend isn't using the app yet.",
            fontSize = 11.sp,
            color = NaturalOnSurfaceVariant,
          )
          Text(
            text = ContactsManager.maskPhoneNumber(contact.normalizedPhoneNumber),
            fontSize = 10.sp,
            color = Color(0xFF64748B),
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

/**
 * Card displaying real registered OLIVE user in Discover tab (PRD Section 1 & 2)
 */
@Composable
fun DiscoverUserCard(
  user: User,
  isFriend: Boolean,
  hasSentRequest: Boolean,
  hasReceivedRequest: Boolean,
  onSendFriendRequest: () -> Unit,
  onCancelSentRequest: () -> Unit = {},
  onAcceptRequest: () -> Unit = {},
  onDeclineRequest: () -> Unit = {},
  onChatClick: () -> Unit,
  onViewProfile: () -> Unit,
  onBlockUser: () -> Unit = {},
) {
  var menuExpanded by remember { mutableStateOf(false) }

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.DarkOliveSecondary),
    border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
    modifier = Modifier
      .fillMaxWidth()
      .shadow(1.dp, RoundedCornerShape(18.dp), ambientColor = NaturalPrimary.copy(alpha = 0.05f))
      .testTag("discover_user_card_${user.id}"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier
            .weight(1f)
            .clickable { onViewProfile() },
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
                text = user.name,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = NaturalPrimary,
              )
              Surface(
                shape = RoundedCornerShape(percent = 50),
                color = Color(0xFFE8F5E9),
              ) {
                Text(
                  "OLIVE member",
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF2E7D32),
                  modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                )
              }
            }

            Text(
              text = if (user.username.startsWith("@")) user.username else "@${user.username}",
              fontSize = 12.sp,
              color = NaturalOnSurfaceVariant,
            )

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "${user.countryFlag.ifBlank { "🇵🇰" }} ${user.country.ifBlank { "Pakistan" }}",
                fontSize = 11.sp,
                color = Color(0xFF64748B),
              )
              Text("•", fontSize = 11.sp, color = Color(0xFF94A3B8))
              Text(
                text = if (user.isOnline) "● Online" else user.lastSeen.ifBlank { "Recently active" },
                fontSize = 11.sp,
                fontWeight = if (user.isOnline) FontWeight.SemiBold else FontWeight.Normal,
                color = if (user.isOnline) Color(0xFF2E7D32) else Color(0xFF64748B),
              )
            }
          }
        }

        Box {
          IconButton(onClick = { menuExpanded = true }) {
            Icon(Icons.Filled.MoreVert, contentDescription = "Options", tint = NaturalOnSurfaceVariant)
          }

          DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
          ) {
            DropdownMenuItem(
              text = { Text("👤 View Profile") },
              onClick = {
                onViewProfile()
                menuExpanded = false
              },
            )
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

      // Contextual Action Button based on Relationship State
      when {
        isFriend -> {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = Color(0xFFE8F5E9),
              border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC8E6C9)),
            ) {
              Text(
                "Friends 🌿",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2E7D32),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }

            Button(
              onClick = onChatClick,
              shape = RoundedCornerShape(10.dp),
              colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
              contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
              modifier = Modifier.testTag("discover_chat_${user.id}"),
            ) {
              Icon(Icons.Filled.ChatBubble, contentDescription = null, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Message", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
        hasReceivedRequest -> {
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
                .testTag("discover_accept_${user.id}"),
            ) {
              Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(15.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Accept", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            OutlinedButton(
              onClick = onDeclineRequest,
              shape = RoundedCornerShape(10.dp),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFBA1A1A)),
              modifier = Modifier
                .weight(1f)
                .testTag("discover_decline_${user.id}"),
            ) {
              Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(15.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Decline", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
          }
        }
        hasSentRequest -> {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = Color(0xFFF1F5F9),
              border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
            ) {
              Text(
                "Request Sent",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF64748B),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }

            OutlinedButton(
              onClick = onCancelSentRequest,
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            ) {
              Text("Cancel", fontSize = 11.sp)
            }
          }
        }
        else -> {
          Button(
            onClick = onSendFriendRequest,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("discover_add_${user.id}"),
          ) {
            Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("＋ Add Friend", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

/**
 * Card for displaying registered users discovered through username/name search.
 */
@Composable
fun UserSearchResultCard(
  user: User,
  isFriend: Boolean,
  hasSentRequest: Boolean,
  onSendFriendRequest: () -> Unit,
  onChatClick: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.DarkOliveSecondary),
    border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
    modifier = Modifier
      .fillMaxWidth()
      .shadow(1.dp, RoundedCornerShape(18.dp), ambientColor = NaturalPrimary.copy(alpha = 0.05f))
      .testTag("user_search_card_${user.id}"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(modifier = Modifier.size(48.dp)) {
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
                .size(12.dp)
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
              text = user.name,
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp,
              color = NaturalPrimary,
            )
            Icon(
              Icons.Filled.Verified,
              contentDescription = "Verified Olive Account",
              tint = Color(0xFF2E7D32),
              modifier = Modifier.size(14.dp),
            )
          }
          Text(
            text = if (user.username.startsWith("@")) user.username else "@${user.username}",
            fontSize = 12.sp,
            color = NaturalOnSurfaceVariant,
          )
          Text(
            text = "${user.countryFlag.ifBlank { "🇵🇰" }} ${user.country.ifBlank { "Pakistan" }}",
            fontSize = 11.sp,
            color = Color(0xFF64748B),
          )
        }
      }

      when {
        isFriend -> {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFE8F5E9),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC8E6C9)),
          ) {
            Text(
              "Friends",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF2E7D32),
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
          }
        }
        hasSentRequest -> {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFF1F5F9),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
          ) {
            Text(
              "Request Sent",
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFF64748B),
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
          }
        }
        else -> {
          Button(
            onClick = onSendFriendRequest,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier.testTag("user_search_add_${user.id}"),
          ) {
            Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Add Friend", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }
        }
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
  onRemoveFriend: () -> Unit,
  onBlock: () -> Unit,
  onViewProfile: () -> Unit = {},
) {
  var menuExpanded by remember { mutableStateOf(false) }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.DarkOliveSecondary),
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
          modifier = Modifier.clickable { onViewProfile() },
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
                      "⭐ Bestie 💚",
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
                      "💚 Close Friend",
                      fontSize = 9.sp,
                      fontWeight = FontWeight.Bold,
                      color = Color(0xFF1B4332),
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                  }
                }
                else -> {
                  Surface(shape = RoundedCornerShape(percent = 50), color = Color(0xFFF1F5F9)) {
                    Text(
                      "👤 Friend",
                      fontSize = 9.sp,
                      fontWeight = FontWeight.Bold,
                      color = NaturalOnSurfaceVariant,
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                  }
                }
              }
            }

            Text(
              text = if (friend.username.startsWith("@")) friend.username else "@${friend.username}",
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
            if (friend.relationshipLevel == RelationshipLevel.BESTIE) {
              DropdownMenuItem(
                text = { Text("Remove Bestie ⭐") },
                onClick = {
                  onUpdateTier(RelationshipLevel.FRIEND)
                  menuExpanded = false
                },
              )
            } else {
              DropdownMenuItem(
                text = { Text("⭐ Mark as Bestie 💚") },
                onClick = {
                  onUpdateTier(RelationshipLevel.BESTIE)
                  menuExpanded = false
                },
              )
            }

            if (friend.relationshipLevel == RelationshipLevel.CLOSE_FRIEND) {
              DropdownMenuItem(
                text = { Text("Remove Close Friend 💚") },
                onClick = {
                  onUpdateTier(RelationshipLevel.FRIEND)
                  menuExpanded = false
                },
              )
            } else if (friend.relationshipLevel != RelationshipLevel.BESTIE) {
              DropdownMenuItem(
                text = { Text("💚 Mark as Close Friend") },
                onClick = {
                  onUpdateTier(RelationshipLevel.CLOSE_FRIEND)
                  menuExpanded = false
                },
              )
            }

            DropdownMenuItem(
              text = { Text("👤 View Profile") },
              onClick = {
                onViewProfile()
                menuExpanded = false
              },
            )

            DropdownMenuItem(
              text = { Text("Remove Friend", color = Color(0xFFBA1A1A)) },
              onClick = {
                onRemoveFriend()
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
  currentUser: User? = null,
  onDismiss: () -> Unit,
  onSubmit: (String) -> Unit = {},
  onChatWithFriend: (User) -> Unit = {},
  onFriendAdded: () -> Unit = {},
  onScanQr: () -> Unit = {},
  onViewUserProfile: (User) -> Unit = {},
  onInviteFriends: () -> Unit = {},
) {
  var selectedCountry by remember { mutableStateOf(RealBackendRepository.countries.first()) }
  var showCountryDropdown by remember { mutableStateOf(false) }
  var phoneInput by remember { mutableStateOf("") }
  var foundUser by remember { mutableStateOf<User?>(null) }
  var isSearching by remember { mutableStateOf(false) }
  var searchError by remember { mutableStateOf<String?>(null) }
  var isFriendAdded by remember { mutableStateOf(false) }
  val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(24.dp),
    containerColor = com.example.ui.theme.DarkOliveSecondary,
    title = {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.Filled.PersonAdd, contentDescription = null, tint = NaturalPrimary)
        Text(if (foundUser == null) "Add Friend" else "Friend Found", fontWeight = FontWeight.Bold, color = NaturalPrimary)
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (foundUser == null) {
          Text(
            "Enter friend's registered phone number to find their OLIVE profile.",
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
                searchError = null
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

          if (searchError != null) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Text(
                  searchError ?: "",
                  fontSize = 12.sp,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                  lineHeight = 16.sp,
                )
              }
            }
          }
        } else {
          // Display found user's real profile with selected anime PFP
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFF7F8F0),
            border = androidx.compose.foundation.BorderStroke(1.dp, NaturalPrimaryContainer),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(80.dp)
                  .clip(CircleShape)
                  .border(2.dp, NaturalPrimary, CircleShape),
              ) {
                AsyncImage(
                  model = foundUser?.avatarUrl,
                  contentDescription = foundUser?.profilePfpName,
                  modifier = Modifier.fillMaxSize(),
                  contentScale = ContentScale.Crop,
                )
              }

              Text(
                foundUser?.name ?: "User",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = NaturalPrimary,
              )

              Text(
                foundUser?.username ?: "@user",
                fontSize = 13.sp,
                color = NaturalOnSurfaceVariant,
              )

              if (!foundUser?.profilePfpName.isNullOrBlank()) {
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = NaturalPrimaryContainer,
                  contentColor = NaturalPrimary,
                ) {
                  Text(
                    "PFP: ${foundUser?.profilePfpName} • ${foundUser?.animeAvatarCategory}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  )
                }
              }

              if (isFriendAdded) {
                Text(
                  "🎉 You and ${foundUser?.name} are now friends!",
                  color = NaturalPrimary,
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }
        }
      }
    },
    confirmButton = {
      if (foundUser == null) {
        Button(
          onClick = {
            val rawFull = "${selectedCountry.dialCode}${phoneInput.trim()}"
            val normalized = RealBackendRepository.normalizePhone(rawFull)
            isSearching = true
            searchError = null
            coroutineScope.launch {
              try {
                android.util.Log.i("OLIVE_NETWORK", "[API_BASE_URL] Target backend: ${com.example.data.api.BackendConfig.getBaseUrl()}")
                android.util.Log.i("OLIVE_NETWORK", "[FRIEND_SEARCH_REQUEST] Searching phone='$rawFull', normalized='$normalized'")
                val currentId = currentUser?.id ?: ""
                val matched = RealBackendRepository.searchByPhone(currentId, normalized)
                  ?: RealBackendRepository.findAccountByPhone(normalized)

                if (matched != null) {
                  android.util.Log.i("OLIVE_NETWORK", "[FRIEND_SEARCH_SUCCESS] Found registered user: id=${matched.id}, name='${matched.name}', username='${matched.username}'")
                  foundUser = matched
                  searchError = null
                } else {
                  android.util.Log.w("OLIVE_NETWORK", "[FRIEND_SEARCH_FAILED] User not found for phone: '$rawFull'")
                  searchError = "Account not found. Make sure your friend has registered with OLIVE."
                  foundUser = null
                }
              } catch (e: java.net.UnknownHostException) {
                android.util.Log.e("OLIVE_NETWORK", "[DNS_ERROR] Failed resolving host: ${e.message}")
                searchError = "OLIVE server is unavailable. Please try again."
              } catch (e: java.net.ConnectException) {
                android.util.Log.e("OLIVE_NETWORK", "[BACKEND_UNAVAILABLE] Failed connecting to backend: ${e.message}")
                searchError = "OLIVE server is unavailable. Please try again."
              } catch (e: Exception) {
                android.util.Log.e("OLIVE_NETWORK", "[NETWORK_ERROR] Failure during search: ${e.message}")
                searchError = "OLIVE server is unavailable. Please try again."
              } finally {
                isSearching = false
              }
            }
          },
          enabled = phoneInput.isNotBlank() && !isSearching,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
          modifier = Modifier.testTag("add_contact_search_button"),
        ) {
          if (isSearching) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
          } else {
            Text("SEARCH FRIEND", fontWeight = FontWeight.Bold)
          }
        }
      } else if (!isFriendAdded) {
        Button(
          onClick = {
            foundUser?.let { target ->
              val myId = currentUser?.id ?: ""
              RealBackendRepository.addFriendDirect(myId, target.id)
              isFriendAdded = true
              onFriendAdded()
            }
          },
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
          modifier = Modifier.testTag("add_friend_confirm_button"),
        ) {
          Text("ADD FRIEND 🌿", fontWeight = FontWeight.Bold)
        }
      } else {
        Button(
          onClick = {
            foundUser?.let { onChatWithFriend(it) }
            onDismiss()
          },
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
          modifier = Modifier.testTag("start_chat_after_add_button"),
        ) {
          Text("START CHAT 💬", fontWeight = FontWeight.Bold)
        }
      }
    },
    dismissButton = {
      OutlinedButton(
        onClick = onDismiss,
        shape = RoundedCornerShape(12.dp),
      ) {
        Text(if (isFriendAdded) "CLOSE" else "CANCEL")
      }
    },
  )
}

/**
 * Card displaying an incoming friend request with Accept & Decline buttons (PRD Part 4 Section 15)
 */
@Composable
fun FriendRequestCard(
  user: User,
  onAccept: () -> Unit,
  onDecline: () -> Unit,
  onViewProfile: () -> Unit = {},
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.DarkOliveSecondary),
    border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
    modifier = Modifier
      .fillMaxWidth()
      .shadow(1.dp, RoundedCornerShape(18.dp), ambientColor = NaturalPrimary.copy(alpha = 0.06f))
      .testTag("friend_request_card_${user.id}"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onViewProfile() },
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
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = user.name,
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
              color = NaturalPrimary,
            )
            Text(user.countryFlag, fontSize = 14.sp)
          }
          Text(
            text = if (user.username.startsWith("@")) user.username else "@${user.username}",
            fontSize = 12.sp,
            color = NaturalOnSurfaceVariant,
          )
          if (user.country.isNotBlank()) {
            Text(
              text = user.country,
              fontSize = 11.sp,
              color = Color(0xFF64748B),
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = onAccept,
          shape = RoundedCornerShape(10.dp),
          colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
          modifier = Modifier
            .weight(1f)
            .testTag("accept_friend_request_${user.id}"),
        ) {
          Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(15.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Accept", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }

        OutlinedButton(
          onClick = onDecline,
          shape = RoundedCornerShape(10.dp),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFBA1A1A)),
          modifier = Modifier
            .weight(1f)
            .testTag("decline_friend_request_${user.id}"),
        ) {
          Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(15.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Decline", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
      }
    }
  }
}

/**
 * Card displaying an outgoing sent friend request with Cancel button (PRD Part 4 Section 15)
 */
@Composable
fun SentFriendRequestCard(
  user: User,
  onCancel: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.DarkOliveSecondary),
    border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("sent_friend_request_card_${user.id}"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier = Modifier
            .size(46.dp)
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
            fontSize = 14.sp,
            color = NaturalPrimary,
          )
          Text(
            text = if (user.username.startsWith("@")) user.username else "@${user.username}",
            fontSize = 12.sp,
            color = NaturalOnSurfaceVariant,
          )
          Surface(
            shape = RoundedCornerShape(percent = 50),
            color = Color(0xFFF1F5F9),
            modifier = Modifier.padding(top = 2.dp),
          ) {
            Text(
              "Pending Response",
              fontSize = 10.sp,
              color = NaturalOnSurfaceVariant,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
        }
      }

      OutlinedButton(
        onClick = onCancel,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFBA1A1A)),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        modifier = Modifier.testTag("cancel_sent_request_${user.id}"),
      ) {
        Text("Cancel", fontSize = 11.sp, fontWeight = FontWeight.Bold)
      }
    }
  }
}
