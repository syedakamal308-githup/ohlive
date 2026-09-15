package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Room
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalOnBackground
import com.example.ui.theme.NaturalOnPrimary
import com.example.ui.theme.NaturalOnSurfaceVariant
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalPrimaryContainer
import com.example.ui.theme.NaturalSecondaryContainer

@Composable
fun RoomsScreen(
  rooms: List<Room>,
  onRoomClick: (Room) -> Unit,
  onCreateRoomClick: () -> Unit,
  onJoinRoomClick: () -> Unit,
  onShowRoomQr: (Room) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxSize()
      .testTag("rooms_screen"),
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 100.dp),
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Chat Rooms & Lounges 🏠",
            style = MaterialTheme.typography.headlineLarge.copy(
              fontWeight = FontWeight.Bold,
              color = NaturalPrimary,
            ),
            modifier = Modifier.testTag("rooms_title"),
          )
          Text(
            text = "Join with a 6-digit secret PIN or scan an invitation QR code.",
            style = MaterialTheme.typography.bodyMedium.copy(color = NaturalOnSurfaceVariant),
          )
        }
      }

      // Quick Actions Row
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          OutlinedButton(
            onClick = onCreateRoomClick,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, NaturalCardBorder),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = com.example.ui.theme.DarkOliveSurfaceVariant),
            modifier = Modifier
              .weight(1f)
              .height(68.dp)
              .testTag("rooms_create_room_btn"),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Filled.Add, contentDescription = null, tint = NaturalPrimary)
              Column {
                Text("Create Room", fontWeight = FontWeight.Bold, color = NaturalPrimary, fontSize = 14.sp)
                Text("Get 6-digit PIN", fontSize = 11.sp, color = NaturalOnSurfaceVariant)
              }
            }
          }

          OutlinedButton(
            onClick = onJoinRoomClick,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, NaturalCardBorder),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = com.example.ui.theme.DarkOliveSurfaceVariant),
            modifier = Modifier
              .weight(1f)
              .height(68.dp)
              .testTag("rooms_join_room_btn"),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Filled.Lock, contentDescription = null, tint = NaturalPrimary)
              Column {
                Text("Join by Code", fontWeight = FontWeight.Bold, color = NaturalPrimary, fontSize = 14.sp)
                Text("PIN or Scan QR", fontSize = 11.sp, color = NaturalOnSurfaceVariant)
              }
            }
          }
        }
      }

      item {
        Text(
          text = "ACTIVE ROOMS (${rooms.size})",
          style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
            color = NaturalPrimary,
          ),
        )
      }

      items(rooms) { room ->
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onRoomClick(room) }
            .shadow(2.dp, RoundedCornerShape(22.dp), ambientColor = NaturalPrimary.copy(alpha = 0.08f))
            .border(1.dp, NaturalCardBorder, RoundedCornerShape(22.dp))
            .testTag("room_item_${room.id}"),
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.DarkOliveSecondary),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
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
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(NaturalSecondaryContainer),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = when (room.iconType) {
                      "sports_esports" -> Icons.Filled.SportsEsports
                      "music_note" -> Icons.Filled.MusicNote
                      "code" -> Icons.Filled.Code
                      else -> Icons.Filled.Public
                    },
                    contentDescription = null,
                    tint = NaturalPrimary,
                  )
                }

                Column {
                  Text(
                    text = room.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                      fontWeight = FontWeight.Bold,
                      color = NaturalOnBackground,
                    ),
                  )
                  Text(
                    text = "${room.memberCount}/${room.maxMembers} members • Audio & Text",
                    style = MaterialTheme.typography.labelSmall.copy(color = NaturalOnSurfaceVariant),
                  )
                }
              }

              // QR Code Button
              IconButton(
                onClick = { onShowRoomQr(room) },
                modifier = Modifier
                  .size(36.dp)
                  .clip(CircleShape)
                  .background(NaturalSecondaryContainer)
                  .testTag("room_qr_btn_${room.id}"),
              ) {
                Icon(Icons.Filled.QrCode, contentDescription = "Room QR", tint = NaturalPrimary, modifier = Modifier.size(18.dp))
              }
            }

            Text(
              text = room.description,
              style = MaterialTheme.typography.bodyMedium.copy(color = NaturalOnSurfaceVariant),
              maxLines = 2,
            )

            // Secret Code Pill + Tags
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = RoundedCornerShape(percent = 50),
                color = NaturalPrimaryContainer,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(Icons.Filled.Lock, contentDescription = null, tint = NaturalPrimary, modifier = Modifier.size(12.dp))
                  Text(
                    text = "PIN: ${room.secretCode}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = NaturalPrimary,
                  )
                }
              }

              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                room.tags.forEach { tag ->
                  Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = NaturalSecondaryContainer,
                  ) {
                    Text(
                      text = tag,
                      fontSize = 10.sp,
                      fontWeight = FontWeight.SemiBold,
                      color = NaturalPrimary,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    // FAB
    FloatingActionButton(
      onClick = onCreateRoomClick,
      containerColor = NaturalPrimary,
      contentColor = NaturalOnPrimary,
      shape = RoundedCornerShape(20.dp),
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(end = 24.dp, bottom = 88.dp)
        .testTag("rooms_fab_create_room"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.Filled.Add, contentDescription = "Create Room")
        Text("Host Room", fontWeight = FontWeight.Bold)
      }
    }
  }
}
