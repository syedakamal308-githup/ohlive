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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.Room
import com.example.ui.theme.OliveOnPrimary
import com.example.ui.theme.OliveOnSurface
import com.example.ui.theme.OliveOnSurfaceVariant
import com.example.ui.theme.OliveOutlineVariant
import com.example.ui.theme.OlivePrimary
import com.example.ui.theme.OliveSecondaryFixed
import com.example.ui.theme.OliveSurfaceContainerLow
import com.example.ui.theme.OliveSurfaceContainerLowest

@Composable
fun CreateRoomDialog(
  onDismiss: () -> Unit,
  onCreateRoom: (Room) -> Unit,
) {
  var title by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }
  var selectedTag by remember { mutableStateOf("Casual") }
  val tags = listOf("Casual", "Gaming", "Tech", "Music", "Art", "Philosophy")

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(24.dp),
    containerColor = OliveSurfaceContainerLowest,
    title = {
      Text(
        text = "Start a Lounge Room",
        style = MaterialTheme.typography.titleLarge.copy(
          fontWeight = FontWeight.Bold,
          color = OlivePrimary,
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
          placeholder = { Text("e.g. Late Night Indie Music") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = OlivePrimary,
            unfocusedBorderColor = OliveOutlineVariant,
            focusedContainerColor = OliveSurfaceContainerLow,
            unfocusedContainerColor = OliveSurfaceContainerLow,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("create_room_title_input"),
        )

        OutlinedTextField(
          value = description,
          onValueChange = { description = it },
          label = { Text("Short Description") },
          placeholder = { Text("What will you talk about?") },
          maxLines = 2,
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = OlivePrimary,
            unfocusedBorderColor = OliveOutlineVariant,
            focusedContainerColor = OliveSurfaceContainerLow,
            unfocusedContainerColor = OliveSurfaceContainerLow,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("create_room_description_input"),
        )

        Text(
          text = "Choose Main Tag",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            color = OliveOnSurfaceVariant,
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
                selectedContainerColor = OlivePrimary,
                selectedLabelColor = OliveOnPrimary,
                containerColor = OliveSurfaceContainerLow,
                labelColor = OliveOnSurface,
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
              description = if (description.isNotBlank()) description.trim() else "Open discussion lounge.",
              tags = listOf(selectedTag, "Live"),
            )
            onCreateRoom(newRoom)
          }
        },
        enabled = title.isNotBlank(),
        shape = RoundedCornerShape(percent = 50),
        colors = ButtonDefaults.buttonColors(
          containerColor = OlivePrimary,
          contentColor = OliveOnPrimary,
        ),
        modifier = Modifier.testTag("create_room_submit_button"),
      ) {
        Text("Start Lounge", fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      OutlinedButton(
        onClick = onDismiss,
        shape = RoundedCornerShape(percent = 50),
      ) {
        Text("Cancel", color = OlivePrimary)
      }
    },
  )
}

@Composable
fun JoinRoomDialog(
  onDismiss: () -> Unit,
  onJoinWithCode: (String) -> Unit,
) {
  var roomCode by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(24.dp),
    containerColor = OliveSurfaceContainerLowest,
    title = {
      Text(
        text = "Join Room by PIN",
        style = MaterialTheme.typography.titleLarge.copy(
          fontWeight = FontWeight.Bold,
          color = OlivePrimary,
        ),
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Enter a 6-digit room PIN or paste an invitation code:",
          style = MaterialTheme.typography.bodyMedium.copy(
            color = OliveOnSurfaceVariant,
          ),
        )

        OutlinedTextField(
          value = roomCode,
          onValueChange = { roomCode = it },
          placeholder = { Text("e.g. 482-910") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = OlivePrimary,
            unfocusedBorderColor = OliveOutlineVariant,
            focusedContainerColor = OliveSurfaceContainerLow,
            unfocusedContainerColor = OliveSurfaceContainerLow,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("join_room_code_input"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (roomCode.isNotBlank()) {
            onJoinWithCode(roomCode.trim())
          }
        },
        enabled = roomCode.isNotBlank(),
        shape = RoundedCornerShape(percent = 50),
        colors = ButtonDefaults.buttonColors(
          containerColor = OlivePrimary,
          contentColor = OliveOnPrimary,
        ),
        modifier = Modifier.testTag("join_room_submit_button"),
      ) {
        Text("Join", fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      OutlinedButton(
        onClick = onDismiss,
        shape = RoundedCornerShape(percent = 50),
      ) {
        Text("Cancel", color = OlivePrimary)
      }
    },
  )
}
