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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallMade
import androidx.compose.material.icons.filled.CallMissed
import androidx.compose.material.icons.filled.CallReceived
import androidx.compose.material.icons.filled.PhoneMissed
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.model.CallHistoryItem
import com.example.model.CallSessionStatus
import com.example.model.CallType
import com.example.model.RelationshipLevel
import com.example.model.User
import com.example.ui.theme.DarkOliveSecondary
import com.example.ui.theme.DarkOliveSurfaceVariantStatic
import com.example.ui.theme.isOliveDark
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalOnSurfaceVariant
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalSecondaryContainer

/**
 * Call History Dialog / Sheet (PRD Part 6 Section 9 & 18).
 * Shows:
 * - Caller/receiver
 * - Voice / video
 * - Incoming / outgoing / missed
 * - Date/time & Duration
 * - Callback action
 */
@Composable
fun CallHistoryDialog(
  history: List<CallHistoryItem>,
  onDismiss: () -> Unit,
  onCallback: (User, CallType) -> Unit,
) {
  val context = LocalContext.current

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(24.dp),
    containerColor = DarkOliveSecondary,
    title = {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.Filled.Call, contentDescription = null, tint = NaturalPrimary)
        Text(
          text = "Call History",
          fontWeight = FontWeight.Bold,
          color = NaturalPrimary,
          fontSize = 18.sp,
        )
      }
    },
    text = {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(380.dp),
      ) {
        if (history.isEmpty()) {
          Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Box(
              modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(NaturalSecondaryContainer),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Filled.Call, contentDescription = null, tint = NaturalPrimary, modifier = Modifier.size(26.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              "No calls yet",
              fontWeight = FontWeight.Bold,
              color = NaturalPrimary,
              fontSize = 15.sp,
            )
            Text(
              "Calls with your accepted friends will appear here.",
              fontSize = 12.sp,
              color = NaturalOnSurfaceVariant,
              textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
          }
        } else {
          LazyColumn(
            modifier = Modifier
              .fillMaxSize()
              .testTag("call_history_list"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(history, key = { it.id }) { item ->
              CallHistoryCard(
                item = item,
                onCallback = { onCallback(item.otherUser, item.type) },
              )
            }
          }
        }
      }
    },
    confirmButton = {
      OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(percent = 50)) {
        Text("Close")
      }
    },
  )
}

@Composable
fun CallHistoryCard(
  item: CallHistoryItem,
  onCallback: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val isMissed = item.status == CallSessionStatus.MISSED || item.status == CallSessionStatus.REJECTED

  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (isOliveDark()) DarkOliveSurfaceVariantStatic else Color(0xFFF7FAF2).copy(alpha = 0.90f),
    ),
    border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Avatar
      Box(
        modifier = Modifier
          .size(42.dp)
          .clip(CircleShape)
          .background(NaturalSecondaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        AsyncImage(
          model = ImageRequest.Builder(context)
            .data(item.otherUser.avatarUrl)
            .crossfade(true)
            .build(),
          contentDescription = item.otherUser.name,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }

      // Name & Status
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = item.otherUser.name,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = if (isMissed) Color(0xFFBA1A1A) else NaturalPrimary,
          )
          when (item.otherUser.relationshipLevel) {
            RelationshipLevel.BESTIE -> Text("⭐", fontSize = 11.sp)
            RelationshipLevel.CLOSE_FRIEND -> Text("💚", fontSize = 11.sp)
            else -> {}
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          // Direction icon
          Icon(
            imageVector = when {
              isMissed -> Icons.Filled.PhoneMissed
              item.isIncoming -> Icons.Filled.CallReceived
              else -> Icons.Filled.CallMade
            },
            contentDescription = null,
            tint = if (isMissed) Color(0xFFBA1A1A) else Color(0xFF2A9D8F),
            modifier = Modifier.size(13.dp),
          )

          Text(
            text = if (isMissed) "Missed" else "${item.type.label} (${item.durationFormatted})",
            fontSize = 11.sp,
            color = if (isMissed) Color(0xFFBA1A1A) else NaturalOnSurfaceVariant,
          )

          Text("•", fontSize = 11.sp, color = NaturalOnSurfaceVariant)

          Text(
            text = item.formattedTime,
            fontSize = 11.sp,
            color = NaturalOnSurfaceVariant,
          )
        }
      }

      // Callback Action button (📞 or 🎥)
      IconButton(
        onClick = onCallback,
        modifier = Modifier
          .size(36.dp)
          .clip(CircleShape)
          .background(NaturalSecondaryContainer),
      ) {
        Icon(
          imageVector = if (item.type == CallType.VIDEO) Icons.Filled.Videocam else Icons.Filled.Call,
          contentDescription = "Callback",
          tint = NaturalPrimary,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}
