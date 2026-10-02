package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsEsports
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
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.model.GameRoom
import com.example.model.GameType
import com.example.model.User
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalSecondaryContainer
import com.example.ui.theme.oliveDialogBackground
import com.example.ui.theme.oliveGlassBackground
import com.example.ui.theme.oliveGlassBorder

/**
 * 🎮 Game Lobby & 6-Digit Code System per PRD Sections 9-13
 */

@Composable
fun CreateGameSelectionDialog(
  targetFriend: User?,
  onDismiss: () -> Unit,
  onSelectGame: (GameType) -> Unit,
  modifier: Modifier = Modifier,
) {
  val supportedGames = listOf(
    GameType.CHESS,
    GameType.LUDO_2P,
    GameType.TIC_TAC_TOE,
    GameType.LUDO_4P,
    GameType.SNAKE,
  )

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(26.dp),
    containerColor = oliveDialogBackground(),
    modifier = modifier.testTag("create_game_selection_dialog"),
    title = {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = if (targetFriend != null) "Play with ${targetFriend.name} 🎮" else "Play Together 🎮",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = NaturalPrimary),
          )
          Text(
            text = "Generate temporary 6-digit game room",
            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Filled.Close, contentDescription = "Close", tint = NaturalPrimary)
        }
      }
    },
    text = {
      val glassBg = oliveGlassBackground()
      val glassBorder = oliveGlassBorder()

      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        supportedGames.forEach { game ->
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = glassBg),
            border = androidx.compose.foundation.BorderStroke(1.dp, glassBorder),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("game_choice_${game.name}"),
            onClick = {
              onSelectGame(game)
              onDismiss()
            },
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Text(game.icon, fontSize = 28.sp)
              Column(modifier = Modifier.weight(1f)) {
                Text(game.title, fontWeight = FontWeight.Bold, color = NaturalPrimary)
                Text("${game.category} • ${game.players}", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
              }
              Button(
                onClick = {
                  onSelectGame(game)
                  onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
                shape = RoundedCornerShape(10.dp),
              ) {
                Text("Host", fontSize = 12.sp)
              }
            }
          }
        }
      }
    },
    confirmButton = {},
    dismissButton = {
      OutlinedButton(onClick = onDismiss) {
        Text("Cancel", color = NaturalPrimary)
      }
    },
  )
}

@Composable
fun GameLobbyDialog(
  gameRoom: GameRoom,
  currentUserId: String,
  onDismiss: () -> Unit,
  onStartGame: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val isHost = gameRoom.hostUser.id == currentUserId
  val canStart = isHost && (gameRoom.players.size >= 2 || gameRoom.gameType == GameType.SNAKE)

  val formattedCode = gameRoom.roomCode.chunked(1).joinToString(" ")

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(26.dp),
    containerColor = oliveDialogBackground(),
    modifier = modifier.testTag("game_lobby_dialog"),
    title = {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "${gameRoom.gameType.icon} ${gameRoom.gameType.title} Lobby",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = NaturalPrimary),
          )
          Text(
            text = "Temporary Room (15m expiry)",
            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Filled.Close, contentDescription = "Close", tint = NaturalPrimary)
        }
      }
    },
    text = {
      val glassBg = oliveGlassBackground()
      val glassBorder = oliveGlassBorder()

      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // 6-digit Code Box
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = glassBg),
          border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF2A9D8F)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text("ROOM CODE", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF2A9D8F), fontWeight = FontWeight.Bold, letterSpacing = 2.sp))
            Text(
              text = formattedCode,
              style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                color = NaturalPrimary,
                letterSpacing = 4.sp,
              ),
              modifier = Modifier.testTag("lobby_room_code_text"),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              OutlinedButton(
                onClick = {
                  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                  clipboard.setPrimaryClip(ClipData.newPlainText("Room Code", gameRoom.roomCode))
                  Toast.makeText(context, "Code ${gameRoom.roomCode} copied!", Toast.LENGTH_SHORT).show()
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("copy_room_code_button"),
              ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Copy Code", fontSize = 11.sp)
              }

              OutlinedButton(
                onClick = {
                  Toast.makeText(context, "Invite link sent to friends!", Toast.LENGTH_SHORT).show()
                },
                shape = RoundedCornerShape(10.dp),
              ) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Share", fontSize = 11.sp)
              }
            }
          }
        }

        // Players List
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "Players Joined (${gameRoom.players.size}/${gameRoom.maxPlayers})",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = NaturalPrimary),
          )

          val ludoColors = listOf("🔴", "🟢", "🟡", "🔵")
          val isLudo = gameRoom.gameType == GameType.LUDO_4P || gameRoom.gameType == GameType.LUDO_2P

          for (slotIndex in 0 until gameRoom.maxPlayers) {
            val player = gameRoom.players.getOrNull(slotIndex)
            val colorEmoji = if (isLudo) ludoColors.getOrElse(slotIndex) { "⚪" } + " " else ""

            if (player != null) {
              Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = glassBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, glassBorder),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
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
                        .data(player.avatarUrl)
                        .crossfade(true)
                        .build(),
                      contentDescription = player.name,
                      contentScale = ContentScale.Crop,
                      modifier = Modifier.fillMaxSize(),
                    )
                  }

                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "$colorEmoji${player.name}" + if (player.id == gameRoom.hostUser.id) " 👑 (Host)" else "",
                      style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = NaturalPrimary),
                    )
                    Text("🟢 Connected to room", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF2A9D8F)))
                  }
                }
              }
            } else {
              Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = glassBg.copy(alpha = 0.5f)),
                border = androidx.compose.foundation.BorderStroke(1.dp, glassBorder.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Box(
                    modifier = Modifier
                      .size(36.dp)
                      .clip(CircleShape)
                      .background(glassBorder.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(if (isLudo) ludoColors.getOrElse(slotIndex) { "⏳" } else "⏳", fontSize = 16.sp)
                  }
                  Text(
                    text = if (isLudo) "${ludoColors.getOrElse(slotIndex) { "" }} Waiting for Player ${slotIndex + 1} to join..." else "Waiting for friend to join with code...",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                  )
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      if (isHost) {
        Button(
          onClick = onStartGame,
          enabled = canStart,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A9D8F)),
          modifier = Modifier.testTag("start_game_lobby_button"),
        ) {
          Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (canStart) "START GAME" else "Waiting for Friend...", fontWeight = FontWeight.Bold)
        }
      } else {
        Button(
          onClick = onStartGame,
          enabled = gameRoom.isStarted,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A9D8F)),
        ) {
          Text(if (gameRoom.isStarted) "ENTER GAME" else "Waiting for Host...")
        }
      }
    },
    dismissButton = {
      OutlinedButton(onClick = onDismiss) {
        Text("Leave Lobby", color = Color(0xFFBA1A1A))
      }
    },
  )
}

@Composable
fun JoinGameCodeDialog(
  onDismiss: () -> Unit,
  onJoinWithCode: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var codeInput by remember { mutableStateOf("") }
  var errorMessage by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(26.dp),
    containerColor = oliveDialogBackground(),
    modifier = modifier.testTag("join_game_code_dialog"),
    title = {
      Text(
        text = "Join Game Room 🎮",
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = NaturalPrimary),
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "Enter the 6-digit room code shared by your verified friend:",
          style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF5E605B)),
        )

        OutlinedTextField(
          value = codeInput,
          onValueChange = {
            if (it.length <= 6 && it.all { char -> char.isDigit() }) {
              codeInput = it
              errorMessage = null
            }
          },
          label = { Text("6-Digit Code") },
          placeholder = { Text("e.g. 648219") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NaturalPrimary,
            unfocusedBorderColor = NaturalCardBorder,
          ),
          textStyle = MaterialTheme.typography.headlineSmall.copy(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            letterSpacing = 4.sp,
            textAlign = TextAlign.Center,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("join_game_code_input"),
        )

        errorMessage?.let { err ->
          Text(err, color = Color(0xFFBA1A1A), style = MaterialTheme.typography.bodySmall)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (codeInput.length == 6) {
            onJoinWithCode(codeInput)
          } else {
            errorMessage = "Please enter all 6 digits."
          }
        },
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
        modifier = Modifier.testTag("confirm_join_game_button"),
      ) {
        Text("JOIN GAME", fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      OutlinedButton(onClick = onDismiss) {
        Text("Cancel", color = NaturalPrimary)
      }
    },
  )
}
