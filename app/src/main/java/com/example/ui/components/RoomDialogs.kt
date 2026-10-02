package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Room
import com.example.model.RoomRole
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalOnBackground
import com.example.ui.theme.NaturalOnPrimary
import com.example.ui.theme.NaturalOnSurfaceVariant
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalPrimaryContainer
import com.example.ui.theme.NaturalSecondaryContainer
import com.example.ui.theme.NaturalSurface
import com.example.ui.theme.oliveDialogBackground
import kotlin.random.Random

@Composable
fun CreateRoomDialog(
  onDismiss: () -> Unit,
  onCreateRoom: (Room) -> Unit,
) {
  var title by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }
  var selectedTag by remember { mutableStateOf("Casual") }
  var generatedPin by remember { mutableStateOf(Random.nextInt(100000, 999999).toString()) }
  var maxCapacity by remember { mutableIntStateOf(30) }
  val tags = listOf("Casual", "Gaming", "Tech", "Music", "Art", "Chess")

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(26.dp),
    containerColor = oliveDialogBackground(),
    title = {
      Text(
        text = "Create Room 🏠",
        style = MaterialTheme.typography.titleLarge.copy(
          fontWeight = FontWeight.Bold,
          color = NaturalPrimary,
        ),
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Room Topic / Name") },
          placeholder = { Text("e.g. Chill Chess & Coffee") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NaturalPrimary,
            unfocusedBorderColor = NaturalCardBorder,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("create_room_title_input"),
        )

        OutlinedTextField(
          value = description,
          onValueChange = { description = it },
          label = { Text("Short Description") },
          placeholder = { Text("What will you discuss?") },
          maxLines = 2,
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NaturalPrimary,
            unfocusedBorderColor = NaturalCardBorder,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("create_room_description_input"),
        )

        // 6-Digit Secret Room Code
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = NaturalPrimaryContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(
                "SECRET 6-DIGIT PIN",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = NaturalPrimary,
              )
              Text(
                generatedPin,
                fontFamily = FontFamily.Monospace,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = NaturalPrimary,
              )
            }
            IconButton(onClick = {
              generatedPin = Random.nextInt(100000, 999999).toString()
            }) {
              Icon(Icons.Filled.Refresh, contentDescription = "Regenerate", tint = NaturalPrimary)
            }
          }
        }

        Text(
          text = "Choose Main Tag",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            color = NaturalOnSurfaceVariant,
          ),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          tags.take(3).forEach { tag ->
            val isSelected = tag == selectedTag
            FilterChip(
              selected = isSelected,
              onClick = { selectedTag = tag },
              label = { Text(tag) },
              shape = RoundedCornerShape(percent = 50),
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = NaturalPrimary,
                selectedLabelColor = NaturalOnPrimary,
                containerColor = NaturalSecondaryContainer,
                labelColor = NaturalOnBackground,
              ),
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (title.isNotBlank()) {
            val newRoom = Room(
              id = "room_${System.currentTimeMillis()}",
              title = title.trim(),
              iconType = when (selectedTag) {
                "Gaming" -> "sports_esports"
                "Tech" -> "code"
                "Music" -> "music_note"
                else -> "public"
              },
              memberCount = 1,
              maxMembers = maxCapacity,
              description = if (description.isNotBlank()) description.trim() else "Open discussion lounge.",
              tags = listOf(selectedTag, "Live"),
              secretCode = generatedPin,
              qrToken = "olive_room_qr_$generatedPin",
              roles = mapOf("me" to RoomRole.OWNER),
            )
            onCreateRoom(newRoom)
          }
        },
        enabled = title.isNotBlank(),
        shape = RoundedCornerShape(percent = 50),
        colors = ButtonDefaults.buttonColors(
          containerColor = NaturalPrimary,
          contentColor = NaturalOnPrimary,
        ),
        modifier = Modifier.testTag("create_room_submit_button"),
      ) {
        Text("Create Room", fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      OutlinedButton(
        onClick = onDismiss,
        shape = RoundedCornerShape(percent = 50),
      ) {
        Text("Cancel", color = NaturalPrimary)
      }
    },
  )
}

@Composable
fun JoinRoomDialog(
  onDismiss: () -> Unit,
  onJoinWithCode: (String) -> Unit,
  onScanQrCode: () -> Unit = {},
) {
  var roomCode by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(26.dp),
    containerColor = oliveDialogBackground(),
    title = {
      Text(
        text = "Join Room by PIN",
        style = MaterialTheme.typography.titleLarge.copy(
          fontWeight = FontWeight.Bold,
          color = NaturalPrimary,
        ),
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Text(
          text = "Enter the 6-digit room secret PIN or scan a QR invitation code:",
          style = MaterialTheme.typography.bodyMedium.copy(color = NaturalOnSurfaceVariant),
        )

        OutlinedTextField(
          value = roomCode,
          onValueChange = {
            if (it.length <= 6) roomCode = it
          },
          placeholder = { Text("482913") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          textStyle = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 6.sp,
            textAlign = TextAlign.Center,
            color = NaturalPrimary,
          ),
          shape = RoundedCornerShape(16.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NaturalPrimary,
            unfocusedBorderColor = NaturalCardBorder,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("join_room_code_input"),
        )

        OutlinedButton(
          onClick = onScanQrCode,
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = NaturalPrimary),
          border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("scan_room_qr_button"),
        ) {
          Icon(Icons.Filled.QrCodeScanner, contentDescription = null)
          Spacer(modifier = Modifier.width(8.dp))
          Text("Scan Room QR Code")
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (roomCode.isNotBlank()) {
            onJoinWithCode(roomCode.trim())
          }
        },
        enabled = roomCode.length >= 4,
        shape = RoundedCornerShape(percent = 50),
        colors = ButtonDefaults.buttonColors(
          containerColor = NaturalPrimary,
          contentColor = NaturalOnPrimary,
        ),
        modifier = Modifier.testTag("join_room_submit_button"),
      ) {
        Text("Join Room", fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      OutlinedButton(
        onClick = onDismiss,
        shape = RoundedCornerShape(percent = 50),
      ) {
        Text("Cancel", color = NaturalPrimary)
      }
    },
  )
}
