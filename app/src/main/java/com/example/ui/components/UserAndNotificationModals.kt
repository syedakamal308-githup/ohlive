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
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.model.LoungeNotification
import com.example.model.User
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
  onDismiss: () -> Unit,
  onStartChat: (User) -> Unit,
  onWave: (User) -> Unit,
) {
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
        verticalArrangement = Arrangement.spacedBy(14.dp),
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
            text = user.status,
            style = MaterialTheme.typography.labelMedium.copy(
              color = if (user.isOnline) OlivePrimary else OliveOutline,
              fontWeight = FontWeight.SemiBold,
            ),
          )
          if (user.location.isNotBlank()) {
            Text(
              text = user.location,
              style = MaterialTheme.typography.bodySmall.copy(color = OliveOutline),
            )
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

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = { onWave(user) },
            shape = RoundedCornerShape(percent = 50),
            colors = ButtonDefaults.buttonColors(
              containerColor = OliveSecondaryFixed.copy(alpha = 0.5f),
              contentColor = OlivePrimary,
            ),
            modifier = Modifier.weight(1f),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.WavingHand,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Text("Wave 👋", fontWeight = FontWeight.Bold)
            }
          }

          Button(
            onClick = { onStartChat(user) },
            shape = RoundedCornerShape(percent = 50),
            colors = ButtonDefaults.buttonColors(
              containerColor = OlivePrimary,
              contentColor = OliveOnPrimary,
            ),
            modifier = Modifier.weight(1f),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.ChatBubble,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Text("Message", fontWeight = FontWeight.Bold)
            }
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
