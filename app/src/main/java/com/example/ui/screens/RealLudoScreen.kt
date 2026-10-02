package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RealBackendRepository
import com.example.model.GameRoom
import com.example.model.LudoColor
import com.example.model.LudoGameState
import com.example.model.LudoPlayMode
import com.example.model.User
import com.example.ui.components.LudoDiceView
import com.example.ui.theme.DarkOliveAccent
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.oliveDialogBackground
import com.example.ui.theme.oliveGlassBackground
import com.example.ui.theme.oliveGlassBorder
import com.example.ui.theme.isOliveDark

/**
 * Complete, Production-Ready Real 4-Player Ludo Game Screen.
 * Replaces dummy/broken Ludo with full traditional Ludo rules:
 * - 4 distinct gotiyan per player
 * - Strict turn order (RED -> GREEN -> YELLOW -> BLUE)
 * - Animated 3D dice (rolls 1..6)
 * - 6 to bring goti out of yard or move active goti
 * - Consecutive sixes logic (max 2, 3rd six forfeits turn)
 * - Captures with bonus turns & sending opponent back to yard
 * - 8 safe spots marked with ★
 * - Exact finish rule to reach central HOME
 * - Winner declared only when all 4 gotiyan reach HOME
 * - Real-time state synchronization via RealBackendRepository
 */
@Composable
fun RealLudoScreen(
  currentUserId: String,
  activeGameRoom: GameRoom?,
  isFourPlayer: Boolean = true,
  onBack: () -> Unit,
  onSendReaction: (String) -> Unit = {},
) {
  val context = LocalContext.current
  val ludoStates by RealBackendRepository.ludoGameStates.collectAsState()

  // Determine room id and game mode
  val effectiveRoomId = activeGameRoom?.roomId ?: "local_ludo_${if (isFourPlayer) "4p" else "2p"}"
  val effectiveRoomCode = activeGameRoom?.roomCode ?: "849201"
  val isOnlineRoom = activeGameRoom != null

  // Ensure game state exists
  val activeColors = if (isFourPlayer) {
    setOf(LudoColor.RED, LudoColor.GREEN, LudoColor.YELLOW, LudoColor.BLUE)
  } else {
    setOf(LudoColor.RED, LudoColor.YELLOW) // 2-player opposite colors
  }

  val playersMap = remember(activeGameRoom, isFourPlayer) {
    if (activeGameRoom != null) {
      val list = activeGameRoom.players
      if (isFourPlayer) {
        mapOf(
          LudoColor.RED to list.getOrNull(0),
          LudoColor.GREEN to list.getOrNull(1),
          LudoColor.YELLOW to list.getOrNull(2),
          LudoColor.BLUE to list.getOrNull(3),
        )
      } else {
        mapOf(
          LudoColor.RED to list.getOrNull(0),
          LudoColor.YELLOW to list.getOrNull(1),
          LudoColor.GREEN to null,
          LudoColor.BLUE to null,
        )
      }
    } else {
      // Local Pass & Play mode: 4 local human players
      mapOf(
        LudoColor.RED to User(id = "local_1", name = "Player 1 (Red)", avatarUrl = ""),
        LudoColor.GREEN to (if (isFourPlayer) User(id = "local_2", name = "Player 2 (Green)", avatarUrl = "") else null),
        LudoColor.YELLOW to User(id = "local_3", name = if (isFourPlayer) "Player 3 (Yellow)" else "Player 2 (Yellow)", avatarUrl = ""),
        LudoColor.BLUE to (if (isFourPlayer) User(id = "local_4", name = "Player 4 (Blue)", avatarUrl = "") else null),
      )
    }
  }

  // Initialize or fetch the current game state
  var localState by remember(effectiveRoomId) {
    mutableStateOf(
      RealBackendRepository.createOrGetLudoGame(
        roomId = effectiveRoomId,
        roomCode = effectiveRoomCode,
        mode = if (isOnlineRoom) LudoPlayMode.ONLINE_ROOM else LudoPlayMode.LOCAL_PASS_AND_PLAY,
        hostUserId = activeGameRoom?.hostUser?.id ?: currentUserId,
        players = playersMap,
        activeColors = activeColors,
      ),
    )
  }

  val synchronizedState = ludoStates[effectiveRoomId] ?: localState

  // Check if it's the current caller's turn
  val isMyTurn = remember(synchronizedState.currentTurnColor, isOnlineRoom, currentUserId) {
    if (!isOnlineRoom) {
      true // In Pass & Play, players take turns on the same device
    } else {
      val assignedUser = synchronizedState.players[synchronizedState.currentTurnColor]
      assignedUser?.id == currentUserId
    }
  }

  val scrollState = rememberScrollState()
  val ludoGlassBg = oliveGlassBackground()
  val ludoGlassBorder = oliveGlassBorder()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .verticalScroll(scrollState)
      .padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // 1. Top Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onBack, modifier = Modifier.testTag("ludo_back_button")) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NaturalPrimary)
      }

      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = if (isFourPlayer) "Ludo 4-Player 🎲" else "Ludo 2-Player 🎲",
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.ExtraBold,
            color = NaturalPrimary,
          ),
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Box(
            modifier = Modifier
              .size(8.dp)
              .clip(CircleShape)
              .background(if (isOnlineRoom) Color(0xFF2E7D32) else DarkOliveAccent),
          )
          Text(
            text = if (isOnlineRoom) "Room Code: $effectiveRoomCode" else "Pass & Play (Local)",
            style = MaterialTheme.typography.labelSmall.copy(
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              fontWeight = FontWeight.SemiBold,
              fontFamily = if (isOnlineRoom) FontFamily.Monospace else FontFamily.Default,
            ),
          )
        }
      }

      IconButton(
        onClick = {
          RealBackendRepository.restartLudoGame(effectiveRoomId)
        },
        modifier = Modifier.testTag("ludo_restart_button"),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = "Restart", tint = NaturalPrimary)
      }
    }

    // 2. Compact 4-Player Status Panel (PRD Section 26)
    LudoPlayerStatusPanel(
      gameState = synchronizedState,
      currentUserId = currentUserId,
      isFourPlayer = isFourPlayer,
    )

    // 3. Status & Capture Announcement Banner
    if (synchronizedState.lastCaptureMessage != null) {
      Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE).copy(alpha = 0.9f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEF5350)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text("⚔️", fontSize = 16.sp)
          Text(
            text = synchronizedState.lastCaptureMessage ?: "",
            style = MaterialTheme.typography.bodySmall.copy(
              fontWeight = FontWeight.Bold,
              color = Color(0xFFC62828),
            ),
          )
        }
      }
    } else {
      Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = ludoGlassBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, ludoGlassBorder),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = synchronizedState.statusMessage,
          style = MaterialTheme.typography.bodySmall.copy(
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        )
      }
    }

    // 4. Polished Classic Ludo Board
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 4.dp),
      contentAlignment = Alignment.Center,
    ) {
      LudoBoardView(
        gameState = synchronizedState,
        onPawnClick = { color, pawnId ->
          RealBackendRepository.moveLudoPawn(
            roomId = effectiveRoomId,
            callerUserId = currentUserId,
            color = color,
            pawnId = pawnId,
          )
        },
      )
    }

    // 5. Interactive 3D Dice Controls (PRD Section 27)
    LudoDiceView(
      diceValue = synchronizedState.diceValue,
      currentColor = synchronizedState.currentTurnColor,
      isMyTurn = isMyTurn,
      hasRolled = synchronizedState.hasRolled,
      onRollClick = {
        RealBackendRepository.rollLudoDice(
          roomId = effectiveRoomId,
          callerUserId = currentUserId,
        )
      },
    )

    // 6. Quick Game Reactions
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      listOf("🎲", "🔥", "👏", "😱", "🎉").forEach { emoji ->
        Card(
          shape = CircleShape,
          colors = CardDefaults.cardColors(containerColor = ludoGlassBg),
          border = androidx.compose.foundation.BorderStroke(1.dp, ludoGlassBorder),
          modifier = Modifier
            .size(42.dp)
            .clickable { onSendReaction(emoji) },
        ) {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(emoji, fontSize = 20.sp)
          }
        }
      }
    }
  }

  // 7. Winner Celebration Dialog (PRD Section 21 & 22)
  if (synchronizedState.winner != null) {
    val winnerColor = synchronizedState.winner!!
    AlertDialog(
      onDismissRequest = { /* Require button click */ },
      shape = RoundedCornerShape(26.dp),
      containerColor = oliveDialogBackground(),
      title = {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text("🏆", fontSize = 48.sp)
          Text(
            text = "${winnerColor.displayName.uppercase()} WINS!",
            style = MaterialTheme.typography.headlineSmall.copy(
              fontWeight = FontWeight.ExtraBold,
              color = winnerColor.primaryColor,
            ),
          )
        }
      },
      text = {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "Congratulations! All 4 gotiyan reached HOME.",
            style = MaterialTheme.typography.bodyMedium.copy(
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.Center,
            ),
          )
          Text(
            text = "Clean match completed without bots or auto-moves.",
            style = MaterialTheme.typography.labelSmall.copy(
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            ),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            RealBackendRepository.restartLudoGame(effectiveRoomId)
          },
          colors = ButtonDefaults.buttonColors(containerColor = winnerColor.primaryColor),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.testTag("ludo_play_again_button"),
        ) {
          Text("PLAY AGAIN", fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        OutlinedButton(
          onClick = onBack,
          shape = RoundedCornerShape(12.dp),
        ) {
          Text("RETURN TO ROOM", color = NaturalPrimary)
        }
      },
    )
  }
}

/**
 * Compact Player Status Bar showing 4 players and Home counts (PRD Section 26)
 */
@Composable
fun LudoPlayerStatusPanel(
  gameState: LudoGameState,
  currentUserId: String,
  isFourPlayer: Boolean,
  modifier: Modifier = Modifier,
) {
  val colorsToDisplay = if (isFourPlayer) {
    listOf(LudoColor.RED, LudoColor.GREEN, LudoColor.YELLOW, LudoColor.BLUE)
  } else {
    listOf(LudoColor.RED, LudoColor.YELLOW)
  }
  val glassBg = oliveGlassBackground()
  val glassBorder = oliveGlassBorder()

  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    colorsToDisplay.forEach { color ->
      val isTurn = gameState.currentTurnColor == color
      val homeCount = gameState.getPawnsHomeCount(color)
      val player = gameState.players[color]
      val displayName = player?.name?.split(" ")?.firstOrNull() ?: color.displayName

      Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
          containerColor = if (isTurn) color.lightColor else glassBg,
        ),
        border = androidx.compose.foundation.BorderStroke(
          width = if (isTurn) 2.dp else 1.dp,
          color = if (isTurn) color.primaryColor else glassBorder,
        ),
        modifier = Modifier
          .weight(1f)
          .testTag("player_status_${color.name.lowercase()}"),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp, horizontal = 4.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Box(
              modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color.primaryColor),
            )
            Text(
              text = displayName,
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isTurn) FontWeight.Bold else FontWeight.Medium,
                color = if (isTurn) color.darkColor else MaterialTheme.colorScheme.onSurface,
              ),
              maxLines = 1,
            )
          }

          Text(
            text = "$homeCount/4 Home",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.ExtraBold,
              color = color.primaryColor,
              fontSize = 10.sp,
            ),
          )
        }
      }
    }
  }
}
