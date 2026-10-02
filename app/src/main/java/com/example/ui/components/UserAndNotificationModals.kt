package com.example.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WavingHand
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.model.LoungeNotification
import com.example.model.RelationshipLevel
import com.example.model.User
import com.example.ui.theme.DarkOliveSecondary
import com.example.ui.theme.OliveError
import com.example.ui.theme.OliveOnPrimary
import com.example.ui.theme.OliveOnSurface
import com.example.ui.theme.OliveOnSurfaceVariant
import com.example.ui.theme.OliveOutline
import com.example.ui.theme.OliveOutlineVariant
import com.example.ui.theme.OlivePrimary
import com.example.ui.theme.OlivePrimaryContainer
import com.example.ui.theme.OliveSecondaryContainer
import com.example.ui.theme.OliveSecondaryFixed
import com.example.ui.theme.OliveSurfaceContainer
import com.example.ui.theme.OliveSurfaceContainerLow
import com.example.ui.theme.OliveSurfaceContainerLowest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsBottomSheet(
  notifications: List<LoungeNotification>,
  onDismiss: () -> Unit,
  onClearAll: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = OliveSurfaceContainerLowest,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    modifier = Modifier.testTag("notifications_bottom_sheet"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Notifications,
            contentDescription = null,
            tint = OlivePrimary,
          )
          Text(
            text = "Lounge Activity",
            style = MaterialTheme.typography.titleLarge.copy(
              fontWeight = FontWeight.Bold,
              color = OlivePrimary,
            ),
          )
        }

        OutlinedButton(
          onClick = onClearAll,
          shape = RoundedCornerShape(percent = 50),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
          modifier = Modifier.height(32.dp),
        ) {
          Text(
            text = "Mark read",
            style = MaterialTheme.typography.labelSmall.copy(color = OlivePrimary),
          )
        }
      }

      LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        items(notifications) { item ->
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
              containerColor = if (item.isUnread) OliveSecondaryFixed.copy(alpha = 0.25f)
              else OliveSurfaceContainerLow,
            ),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(42.dp)
                  .clip(CircleShape)
                  .background(OliveSecondaryContainer),
                contentAlignment = Alignment.Center,
              ) {
                if (item.userAvatar != null) {
                  AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                      .data(item.userAvatar)
                      .crossfade(true)
                      .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                  )
                } else {
                  Icon(
                    imageVector = Icons.Filled.Notifications,
                    contentDescription = null,
                    tint = OlivePrimary,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }

              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                Text(
                  text = item.title,
                  style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = OliveOnSurface,
                  ),
                )
                Text(
                  text = item.message,
                  style = MaterialTheme.typography.bodySmall.copy(
                    color = OliveOnSurfaceVariant,
                  ),
                )
              }

              Text(
                text = item.timeAgo,
                style = MaterialTheme.typography.labelSmall.copy(
                  color = OliveOutline,
                  fontSize = 11.sp,
                ),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun UserDetailDialog(
  user: User,
  isFriend: Boolean = false,
  isCloseFriend: Boolean = false,
  isBestie: Boolean = false,
  hasPendingIncoming: Boolean = false,
  hasSentPending: Boolean = false,
  onDismiss: () -> Unit,
  onStartChat: (User) -> Unit,
  onWave: (User) -> Unit,
  onVoiceCall: (User) -> Unit = {},
  onPlayGame: (User) -> Unit = {},
  onSendFriendRequest: (User) -> Unit = {},
  onAcceptRequest: (User) -> Unit = {},
  onDeclineRequest: (User) -> Unit = {},
  onRemoveFriend: (User) -> Unit = {},
  onUpdateRelationship: (User, RelationshipLevel) -> Unit = { _, _ -> },
  onBlock: (User) -> Unit = {},
  onShareFriendInvite: (User) -> Unit = {},
) {
  var showBlockConfirmation by remember { mutableStateOf(false) }
  var showRemoveConfirmation by remember { mutableStateOf(false) }

  if (showBlockConfirmation) {
    AlertDialog(
      onDismissRequest = { showBlockConfirmation = false },
      shape = RoundedCornerShape(20.dp),
      containerColor = DarkOliveSecondary,
      title = { Text("Block ${user.name}?", fontWeight = FontWeight.Bold, color = Color(0xFFBA1A1A)) },
      text = {
        Text("They won't be able to find you, send friend requests, message you, or see your profile. Existing friendship will be severed.")
      },
      confirmButton = {
        Button(
          onClick = {
            showBlockConfirmation = false
            onBlock(user)
            onDismiss()
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBA1A1A)),
        ) {
          Text("Block User")
        }
      },
      dismissButton = {
        OutlinedButton(onClick = { showBlockConfirmation = false }) {
          Text("Cancel")
        }
      },
    )
  }

  if (showRemoveConfirmation) {
    AlertDialog(
      onDismissRequest = { showRemoveConfirmation = false },
      shape = RoundedCornerShape(20.dp),
      containerColor = DarkOliveSecondary,
      title = { Text("Remove Friend?", fontWeight = FontWeight.Bold, color = Color(0xFFBA1A1A)) },
      text = {
        Text("Are you sure you want to remove ${user.name} from your friends list?")
      },
      confirmButton = {
        Button(
          onClick = {
            showRemoveConfirmation = false
            onRemoveFriend(user)
            onDismiss()
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBA1A1A)),
        ) {
          Text("Remove")
        }
      },
      dismissButton = {
        OutlinedButton(onClick = { showRemoveConfirmation = false }) {
          Text("Cancel")
        }
      },
    )
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(24.dp),
    containerColor = OliveSurfaceContainerLowest,
    title = null,
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(OlivePrimaryContainer),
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

        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = "${user.name} ${user.countryFlag}",
            style = MaterialTheme.typography.titleLarge.copy(
              fontWeight = FontWeight.Bold,
              color = OlivePrimary,
            ),
          )
          Text(
            text = if (user.username.startsWith("@")) user.username else "@${user.username}",
            style = MaterialTheme.typography.bodySmall.copy(color = OliveOutline),
          )
          Text(
            text = user.status,
            style = MaterialTheme.typography.labelMedium.copy(
              color = if (user.isOnline) OlivePrimary else OliveOutline,
              fontWeight = FontWeight.SemiBold,
            ),
          )
        }

        // Relationship Status Badge
        when {
          isBestie -> {
            Surface(
              shape = RoundedCornerShape(percent = 50),
              color = Color(0xFFFFF8E1),
              border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFD54F)),
            ) {
              Text(
                "⭐ Best Friend",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF57F17),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
              )
            }
          }
          isCloseFriend -> {
            Surface(
              shape = RoundedCornerShape(percent = 50),
              color = Color(0xFFE8F5E9),
              border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFA5D6A7)),
            ) {
              Text(
                "💚 Close Friend",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2E7D32),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
              )
            }
          }
          isFriend -> {
            Surface(
              shape = RoundedCornerShape(percent = 50),
              color = Color(0xFFE0F2FE),
            ) {
              Text(
                "👥 Friend",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0369A1),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
              )
            }
          }
          hasPendingIncoming -> {
            Surface(
              shape = RoundedCornerShape(percent = 50),
              color = Color(0xFFFEF3C7),
            ) {
              Text(
                "📬 Sent You a Request",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFB45309),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
              )
            }
          }
          hasSentPending -> {
            Surface(
              shape = RoundedCornerShape(percent = 50),
              color = Color(0xFFF1F5F9),
            ) {
              Text(
                "⏳ Friend Request Pending",
                fontSize = 11.sp,
                color = Color(0xFF64748B),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
              )
            }
          }
        }

        if (user.bio.isNotBlank()) {
          Text(
            text = user.bio,
            style = MaterialTheme.typography.bodyMedium.copy(
              color = OliveOnSurfaceVariant,
            ),
          )
        }

        // Primary Action Buttons
        when {
          hasPendingIncoming -> {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = {
                  onAcceptRequest(user)
                  onDismiss()
                },
                shape = RoundedCornerShape(percent = 50),
                colors = ButtonDefaults.buttonColors(containerColor = OlivePrimary),
                modifier = Modifier.weight(1f),
              ) {
                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Accept", fontWeight = FontWeight.Bold)
              }
              OutlinedButton(
                onClick = {
                  onDeclineRequest(user)
                  onDismiss()
                },
                shape = RoundedCornerShape(percent = 50),
                modifier = Modifier.weight(1f),
              ) {
                Text("Decline")
              }
            }
          }
          isFriend -> {
            // Friend relationship level switcher
            Column(
              modifier = Modifier.fillMaxWidth(),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                "Relationship Tier:",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF64748B),
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                OutlinedButton(
                  onClick = { onUpdateRelationship(user, RelationshipLevel.FRIEND) },
                  shape = RoundedCornerShape(10.dp),
                  colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (!isCloseFriend && !isBestie) OlivePrimary.copy(alpha = 0.1f) else Color.Transparent,
                  ),
                  modifier = Modifier.weight(1f),
                  contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                ) {
                  Text("Regular", fontSize = 10.sp)
                }
                OutlinedButton(
                  onClick = { onUpdateRelationship(user, RelationshipLevel.CLOSE_FRIEND) },
                  shape = RoundedCornerShape(10.dp),
                  colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (isCloseFriend) Color(0xFFE8F5E9) else Color.Transparent,
                  ),
                  modifier = Modifier.weight(1f),
                  contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                ) {
                  Text("Close 💚", fontSize = 10.sp)
                }
                OutlinedButton(
                  onClick = { onUpdateRelationship(user, RelationshipLevel.BESTIE) },
                  shape = RoundedCornerShape(10.dp),
                  colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (isBestie) Color(0xFFFFF8E1) else Color.Transparent,
                  ),
                  modifier = Modifier.weight(1f),
                  contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                ) {
                  Text("Bestie ⭐", fontSize = 10.sp)
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = {
                  onDismiss()
                  onStartChat(user)
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = OlivePrimary,
                  contentColor = OliveOnPrimary,
                ),
                modifier = Modifier.weight(1f),
              ) {
                Icon(Icons.Filled.ChatBubble, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Chat", fontWeight = FontWeight.Bold, fontSize = 12.sp)
              }
              Button(
                onClick = {
                  onDismiss()
                  onVoiceCall(user)
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = Color(0xFF2E7D32),
                  contentColor = Color.White,
                ),
                modifier = Modifier.weight(1f),
              ) {
                Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Call", fontWeight = FontWeight.Bold, fontSize = 12.sp)
              }
              Button(
                onClick = {
                  onDismiss()
                  onPlayGame(user)
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = OlivePrimaryContainer,
                  contentColor = OlivePrimary,
                ),
                modifier = Modifier.weight(1f),
              ) {
                Icon(Icons.Filled.SportsEsports, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Play", fontWeight = FontWeight.Bold, fontSize = 12.sp)
              }
            }
          }
          !hasSentPending -> {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = {
                  onSendFriendRequest(user)
                  onDismiss()
                },
                shape = RoundedCornerShape(percent = 50),
                colors = ButtonDefaults.buttonColors(containerColor = OlivePrimary),
                modifier = Modifier.weight(1f),
              ) {
                Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Friend", fontWeight = FontWeight.Bold, fontSize = 12.sp)
              }
              OutlinedButton(
                onClick = {
                  onShareFriendInvite(user)
                },
                shape = RoundedCornerShape(percent = 50),
                modifier = Modifier.weight(1f),
              ) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Share Link", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
              }
            }
          }
        }

        // Secondary destructive actions: Remove Friend / Block User
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          if (isFriend) {
            Button(
              onClick = { showRemoveConfirmation = true },
              colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color(0xFFBA1A1A)),
              contentPadding = PaddingValues(0.dp),
            ) {
              Icon(Icons.Filled.PersonRemove, contentDescription = null, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Remove Friend", fontSize = 11.sp)
            }
          } else {
            Spacer(modifier = Modifier.width(1.dp))
          }

          Button(
            onClick = { showBlockConfirmation = true },
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color(0xFFBA1A1A)),
            contentPadding = PaddingValues(0.dp),
          ) {
            Icon(Icons.Filled.Block, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Block User", fontSize = 11.sp)
          }
        }
      }
    },
    confirmButton = {
      OutlinedButton(
        onClick = onDismiss,
        shape = RoundedCornerShape(percent = 50),
      ) {
        Text("Close", color = OlivePrimary)
      }
    },
  )
}
