package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.RealBackendRepository
import com.example.model.GameRoom
import com.example.model.TicTacToeGameState
import com.example.model.TicTacToeStatus
import com.example.model.User
import com.example.ui.theme.DarkOliveAccent
import com.example.ui.theme.DarkOliveBackground
import com.example.ui.theme.DarkOliveCardBorder
import com.example.ui.theme.DarkOlivePrimary
import com.example.ui.theme.DarkOliveSecondary
import com.example.ui.theme.DarkOliveSurfaceVariant
import com.example.ui.theme.DarkOliveText
import com.example.ui.theme.DarkOliveTextSecondary
import kotlinx.coroutines.delay

/**
 * OLIVE — Real 2-Player Tic-Tac-Toe Screen
 * Fully implements PRD Sections 1 through 26:
 * - Real 2-Player multiplayer room with 6-digit PIN code
 * - Player 1 = X, Player 2 = O
 * - "Waiting for Player 2..." state until real opponent joins
 * - Strict alternating turn order: P1 -> P2 -> P1 -> P2
 * - One move attempt per turn, double-tap prevention
 * - Empty-cell rule and wrong-turn protection with instant visual feedback
 * - 8 winning combinations with highlighted winning line animation
 * - Full board draw detection
 * - Real-time state synchronization via RealBackendRepository
 * - Play Again with alternating starting turns
 * - Dark Olive visual design with custom modern X and O graphics
 */
@Composable
fun RealTicTacToeScreen(
  currentUserId: String,
  activeGameRoom: GameRoom?,
  onBack: () -> Unit,
  onSendReaction: (String) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val ticTacToeStates by RealBackendRepository.ticTacToeGameStates.collectAsState()

  // Determine room id and room code
  val effectiveRoomId = activeGameRoom?.roomId ?: "tictactoe_room_${currentUserId}"
  val effectiveRoomCode = activeGameRoom?.roomCode ?: "729415"

  // Temporary feedback toast / message (e.g. "Wait for your turn.", "Cell already occupied.")
  var toastMessage by remember { mutableStateOf<String?>(null) }
  var simulatedRoleOverride by remember { mutableStateOf<String?>(null) }
  var lastReaction by remember { mutableStateOf<String?>(null) }

  // Auto-dismiss feedback message after 2 seconds
  LaunchedEffect(toastMessage) {
    if (toastMessage != null) {
      delay(2000)
      toastMessage = null
    }
  }

  // Ensure game state exists in backend repository
  LaunchedEffect(effectiveRoomId) {
    RealBackendRepository.createOrGetTicTacToeGame(
      roomId = effectiveRoomId,
      roomCode = effectiveRoomCode,
      hostUserId = activeGameRoom?.hostUser?.id ?: currentUserId,
      targetUserId = activeGameRoom?.players?.getOrNull(1)?.id,
    )
  }

  val gameState: TicTacToeGameState = ticTacToeStates[effectiveRoomId]
    ?: RealBackendRepository.createOrGetTicTacToeGame(
      roomId = effectiveRoomId,
      roomCode = effectiveRoomCode,
      hostUserId = activeGameRoom?.hostUser?.id ?: currentUserId,
      targetUserId = activeGameRoom?.players?.getOrNull(1)?.id,
    )

  val player1 = gameState.player1
  val player2 = gameState.player2

  // Determine effective caller id (supports seamless multi-user testing in single browser)
  val effectiveCallerId = simulatedRoleOverride ?: currentUserId
  val isCallerPlayer1 = effectiveCallerId == player1.id
  val isCallerPlayer2 = player2 != null && effectiveCallerId == player2.id
  val isMyTurn = effectiveCallerId == gameState.currentTurnPlayerId && gameState.gameStatus == TicTacToeStatus.IN_PROGRESS

  // Registered friends available for quick invite if Player 2 hasn't joined yet
  val registeredUsers by RealBackendRepository.registeredAccounts.collectAsState()
  val availableFriends = remember(registeredUsers, player1.id) {
    registeredUsers.values.filter { it.id != player1.id }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(DarkOliveBackground)
      .testTag("real_tictactoe_screen"),
  ) {
    // ---------------- Top App Bar ----------------
    Surface(
      modifier = Modifier.fillMaxWidth(),
      color = DarkOliveSecondary,
      shadowElevation = 2.dp,
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = {
            RealBackendRepository.leaveTicTacToeGame(gameState.roomId, currentUserId)
            onBack()
          },
          modifier = Modifier.testTag("tictactoe_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Leave Game",
            tint = DarkOliveText,
          )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "Tic-Tac-Toe 1v1",
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Bold,
              color = DarkOliveText,
            ),
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "PIN: #${gameState.roomCode}",
              style = MaterialTheme.typography.labelSmall.copy(
                color = DarkOlivePrimary,
                fontWeight = FontWeight.SemiBold,
              ),
            )
            Icon(
              imageVector = Icons.Filled.ContentCopy,
              contentDescription = "Copy PIN",
              tint = DarkOlivePrimary,
              modifier = Modifier
                .size(14.dp)
                .clickable {
                  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                  val clip = ClipData.newPlainText("Game PIN", gameState.roomCode)
                  clipboard.setPrimaryClip(clip)
                  Toast.makeText(context, "Room PIN copied: ${gameState.roomCode}", Toast.LENGTH_SHORT).show()
                },
            )
          }
        }

        IconButton(
          onClick = {
            RealBackendRepository.restartTicTacToeGame(gameState.roomId)
            toastMessage = "Board reset for new round!"
          },
          modifier = Modifier.testTag("tictactoe_reset_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Refresh,
            contentDescription = "Reset Board",
            tint = DarkOliveText,
          )
        }
      }
    }

    // Scrollable content area
    LazyColumn(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // ---------------- Player 1 vs Player 2 Scoreboard (PRD Section 3 & 17) ----------------
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = DarkOliveSecondary),
          border = BorderStroke(1.dp, DarkOliveCardBorder),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("tictactoe_scoreboard"),
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "ROUND ${gameState.roundNumber}",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  letterSpacing = 1.sp,
                  color = DarkOliveTextSecondary,
                ),
              )
              Text(
                text = if (gameState.isWaitingForPlayer2) "2-PLAYER MULTIPLAYER" else "REAL 1v1 MATCH",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = DarkOlivePrimary,
                ),
              )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              // Player 1 Card (X)
              val isP1Turn = gameState.currentTurnPlayerId == player1.id && gameState.gameStatus == TicTacToeStatus.IN_PROGRESS
              Column(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(14.dp))
                  .background(if (isP1Turn) DarkOliveAccent.copy(alpha = 0.35f) else Color.Transparent)
                  .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                  AsyncImage(
                    model = player1.avatarUrl.ifEmpty { "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150" },
                    contentDescription = player1.name,
                    modifier = Modifier
                      .size(46.dp)
                      .clip(CircleShape)
                      .border(
                        width = if (isP1Turn) 2.dp else 1.dp,
                        color = if (isP1Turn) Color(0xFFFF6B6B) else DarkOliveCardBorder,
                        shape = CircleShape,
                      ),
                  )
                  Surface(
                    shape = CircleShape,
                    color = Color(0xFFFF6B6B),
                    modifier = Modifier.size(18.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Text("X", color = Color.White, fontWeight = FontWeight.Black, fontSize = 11.sp)
                    }
                  }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = player1.name,
                  style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = DarkOliveText,
                  ),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "Score: ${gameState.player1Score}",
                  style = MaterialTheme.typography.labelSmall.copy(
                    color = Color(0xFFFF6B6B),
                    fontWeight = FontWeight.Bold,
                  ),
                )
              }

              // VS Divider
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 8.dp),
              ) {
                Text(
                  text = "VS",
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    color = DarkOliveTextSecondary.copy(alpha = 0.6f),
                  ),
                )
              }

              // Player 2 Card (O)
              val isP2Turn = player2 != null && gameState.currentTurnPlayerId == player2.id && gameState.gameStatus == TicTacToeStatus.IN_PROGRESS
              Column(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(14.dp))
                  .background(if (isP2Turn) DarkOliveAccent.copy(alpha = 0.35f) else Color.Transparent)
                  .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                if (player2 != null) {
                  Box(contentAlignment = Alignment.BottomEnd) {
                    AsyncImage(
                      model = player2.avatarUrl.ifEmpty { "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150" },
                      contentDescription = player2.name,
                      modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .border(
                          width = if (isP2Turn) 2.dp else 1.dp,
                          color = if (isP2Turn) Color(0xFF2EC4B6) else DarkOliveCardBorder,
                          shape = CircleShape,
                        ),
                    )
                    Surface(
                      shape = CircleShape,
                      color = Color(0xFF2EC4B6),
                      modifier = Modifier.size(18.dp),
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Text("O", color = Color.White, fontWeight = FontWeight.Black, fontSize = 11.sp)
                      }
                    }
                  }
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = player2.name,
                    style = MaterialTheme.typography.bodyMedium.copy(
                      fontWeight = FontWeight.Bold,
                      color = DarkOliveText,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = "Score: ${gameState.player2Score}",
                    style = MaterialTheme.typography.labelSmall.copy(
                      color = Color(0xFF2EC4B6),
                      fontWeight = FontWeight.Bold,
                    ),
                  )
                } else {
                  // Waiting for Player 2 Placeholder
                  Box(
                    modifier = Modifier
                      .size(46.dp)
                      .clip(CircleShape)
                      .background(DarkOliveSurfaceVariant)
                      .border(1.dp, DarkOliveCardBorder, CircleShape),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Filled.HourglassEmpty,
                      contentDescription = null,
                      tint = DarkOliveTextSecondary,
                      modifier = Modifier.size(22.dp),
                    )
                  }
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = "Player 2",
                    style = MaterialTheme.typography.bodyMedium.copy(
                      fontWeight = FontWeight.Bold,
                      color = DarkOliveTextSecondary,
                    ),
                  )
                  Text(
                    text = "Waiting...",
                    style = MaterialTheme.typography.labelSmall.copy(
                      color = Color(0xFFFFD166),
                      fontWeight = FontWeight.Medium,
                    ),
                  )
                }
              }
            }
          }
        }
      }

      // ---------------- Waiting for Player 2 Banner & Invite / Quick Join (PRD Section 2) ----------------
      if (gameState.isWaitingForPlayer2) {
        item {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = DarkOliveSecondary),
            border = BorderStroke(1.5.dp, Color(0xFFFFD166).copy(alpha = 0.6f)),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("waiting_for_player_2_card"),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.HourglassEmpty,
                  contentDescription = null,
                  tint = Color(0xFFFFD166),
                  modifier = Modifier.size(20.dp),
                )
                Text(
                  text = "Waiting for Player 2...",
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFD166),
                  ),
                )
              }

              Text(
                text = "Share 6-digit Room PIN #${gameState.roomCode} with a real OLIVE friend, or invite a friend below to start playing.",
                style = MaterialTheme.typography.bodySmall.copy(
                  color = DarkOliveTextSecondary,
                  textAlign = TextAlign.Center,
                ),
              )

              // Quick Friend Inviter (Joins a real OLIVE registered friend as Player 2)
              if (availableFriends.isNotEmpty()) {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = "Select friend to join room:",
                    style = MaterialTheme.typography.labelSmall.copy(
                      color = DarkOliveTextSecondary,
                      fontWeight = FontWeight.Bold,
                    ),
                  )
                  Spacer(modifier = Modifier.height(6.dp))
                  LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                  ) {
                    items(availableFriends) { friend ->
                      OutlinedButton(
                        onClick = {
                          val (joined, msg) = RealBackendRepository.joinTicTacToeGame(gameState.roomId, friend)
                          if (joined != null) {
                            toastMessage = "🎮 ${friend.name} joined as Player 2 (O)!"
                          } else {
                            toastMessage = msg
                          }
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DarkOliveCardBorder),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = DarkOliveSurfaceVariant),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("invite_friend_${friend.id}"),
                      ) {
                        Row(
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                          AsyncImage(
                            model = friend.avatarUrl.ifEmpty { "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150" },
                            contentDescription = friend.name,
                            modifier = Modifier
                              .size(20.dp)
                              .clip(CircleShape),
                          )
                          Text(
                            text = "Join as ${friend.name}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DarkOliveText,
                          )
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }

      // ---------------- Interactive Single-Device Role Switcher (For seamless testing) ----------------
      if (player2 != null) {
        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = DarkOliveSecondary.copy(alpha = 0.8f)),
            border = BorderStroke(1.dp, DarkOliveCardBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.SwapHoriz,
                  contentDescription = null,
                  tint = DarkOlivePrimary,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "Active Controller:",
                  style = MaterialTheme.typography.labelSmall.copy(
                    color = DarkOliveTextSecondary,
                    fontWeight = FontWeight.Bold,
                  ),
                )
                Text(
                  text = if (effectiveCallerId == player1.id) "${player1.name} (X)" else "${player2.name} (O)",
                  style = MaterialTheme.typography.labelSmall.copy(
                    color = if (effectiveCallerId == player1.id) Color(0xFFFF6B6B) else Color(0xFF2EC4B6),
                    fontWeight = FontWeight.Black,
                  ),
                )
              }

              // Switch view button to test both real players on one screen
              Button(
                onClick = {
                  simulatedRoleOverride = if (effectiveCallerId == player1.id) player2.id else player1.id
                  toastMessage = "Switched controller to ${if (simulatedRoleOverride == player1.id) player1.name + " (X)" else player2.name + " (O)"}"
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkOliveAccent),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier
                  .height(30.dp)
                  .testTag("switch_player_controller_button"),
              ) {
                Text("Switch Player", fontSize = 11.sp, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }

      // ---------------- Current Turn Indicator Bar (PRD Section 4, 8, 17) ----------------
      item {
        val (badgeBg, badgeBorder, badgeText, badgeIcon) = when {
          gameState.isWaitingForPlayer2 -> Quadruple(
            DarkOliveSecondary,
            Color(0xFFFFD166),
            "⏳ WAITING FOR PLAYER 2",
            "⏳",
          )
          gameState.gameStatus == TicTacToeStatus.FINISHED_WIN -> {
            val winName = if (gameState.winnerId == player1.id) player1.name else (player2?.name ?: "Player 2")
            val winSym = gameState.winningSymbol ?: "X"
            Quadruple(
              DarkOliveAccent,
              Color(0xFFFFD166),
              "🏆 $winName ($winSym) WINS!",
              "🏆",
            )
          }
          gameState.gameStatus == TicTacToeStatus.FINISHED_DRAW -> Quadruple(
            DarkOliveSecondary,
            DarkOlivePrimary,
            "🤝 DRAW! All 9 Cells Filled",
            "🤝",
          )
          isMyTurn -> {
            val sym = if (effectiveCallerId == player1.id) "X" else "O"
            Quadruple(
              DarkOliveAccent,
              Color(0xFF52B788),
              "🟢 YOUR TURN — $sym",
              "🟢",
            )
          }
          else -> {
            val opponentName = if (gameState.currentTurnPlayerId == player1.id) player1.name else (player2?.name ?: "Player 2")
            val opponentSym = if (gameState.currentTurnPlayerId == player1.id) "X" else "O"
            Quadruple(
              DarkOliveSecondary,
              DarkOliveCardBorder,
              "⏳ Opponent's Turn ($opponentName — $opponentSym)",
              "⏳",
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(16.dp),
          color = badgeBg,
          border = BorderStroke(1.5.dp, badgeBorder),
          shadowElevation = 2.dp,
          modifier = Modifier.testTag("tictactoe_turn_status_banner"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = badgeText,
              style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = DarkOliveText,
              ),
            )
          }
        }
      }

      // ---------------- Wrong-Turn / Feedback Toast Banner (PRD Section 8) ----------------
      item {
        AnimatedVisibility(
          visible = toastMessage != null,
          enter = fadeIn() + scaleIn(),
          exit = fadeOut(),
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFBA1A1A).copy(alpha = 0.9f),
            modifier = Modifier.padding(vertical = 4.dp),
          ) {
            Text(
              text = toastMessage.orEmpty(),
              style = MaterialTheme.typography.bodySmall.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold,
              ),
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
          }
        }
      }

      // ---------------- The 3x3 Tic-Tac-Toe Board (PRD Section 6, 7, 8, 9, 10, 14, 15, 18, 19, 20) ----------------
      item {
        Card(
          shape = RoundedCornerShape(26.dp),
          colors = CardDefaults.cardColors(containerColor = DarkOliveSecondary),
          border = BorderStroke(1.5.dp, DarkOliveCardBorder),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .shadow(6.dp, RoundedCornerShape(26.dp)),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            for (row in 0..2) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                for (col in 0..2) {
                  val cellIndex = row * 3 + col
                  val cellValue = gameState.board[cellIndex]
                  val isWinningCell = gameState.winningCells?.contains(cellIndex) == true

                  val cellBgColor by animateColorAsState(
                    targetValue = when {
                      isWinningCell -> Color(0xFFFFD166).copy(alpha = 0.28f)
                      cellValue.isNotEmpty() -> DarkOliveSurfaceVariant
                      else -> DarkOliveBackground
                    },
                    label = "cellBgColor",
                  )

                  val cellBorderColor by animateColorAsState(
                    targetValue = when {
                      isWinningCell -> Color(0xFFFFD166)
                      cellValue == "X" -> Color(0xFFFF6B6B).copy(alpha = 0.5f)
                      cellValue == "O" -> Color(0xFF2EC4B6).copy(alpha = 0.5f)
                      else -> DarkOliveCardBorder
                    },
                    label = "cellBorderColor",
                  )

                  Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = cellBgColor,
                    border = BorderStroke(if (isWinningCell) 2.5.dp else 1.2.dp, cellBorderColor),
                    modifier = Modifier
                      .weight(1f)
                      .aspectRatio(1f)
                      .clip(RoundedCornerShape(18.dp))
                      .clickable(enabled = !gameState.isFinished) {
                        // 1. Waiting for Player 2 Check
                        if (gameState.isWaitingForPlayer2) {
                          toastMessage = "Wait for Player 2 to join before making moves."
                          return@clickable
                        }
                        // 2. Finished Game Check
                        if (gameState.isFinished) {
                          return@clickable
                        }
                        // 3. Occupied Cell Check (PRD Section 7)
                        if (cellValue.isNotEmpty()) {
                          toastMessage = "Cell already occupied."
                          return@clickable
                        }
                        // 4. Turn Check (PRD Section 8 - Wrong Turn Protection)
                        if (effectiveCallerId != gameState.currentTurnPlayerId) {
                          toastMessage = "Wait for your turn."
                          return@clickable
                        }

                        // Execute validated move via authoritative backend engine (PRD Section 14)
                        val (updatedState, errorMsg) = RealBackendRepository.makeTicTacToeMove(
                          roomId = gameState.roomId,
                          callerUserId = effectiveCallerId,
                          cellIndex = cellIndex,
                        )
                        if (updatedState == null) {
                          toastMessage = errorMsg
                        }
                      }
                      .testTag("tictactoe_cell_$cellIndex"),
                  ) {
                    Box(
                      contentAlignment = Alignment.Center,
                      modifier = Modifier.fillMaxSize(),
                    ) {
                      val symbolScale by animateFloatAsState(
                        targetValue = if (cellValue.isNotEmpty()) 1f else 0.2f,
                        animationSpec = spring(
                          dampingRatio = Spring.DampingRatioMediumBouncy,
                          stiffness = Spring.StiffnessMedium,
                        ),
                        label = "symbolScale",
                      )

                      if (cellValue == "X") {
                        Text(
                          text = "✕",
                          style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 44.sp,
                            color = Color(0xFFFF6B6B),
                          ),
                          modifier = Modifier.scale(symbolScale),
                        )
                      } else if (cellValue == "O") {
                        Text(
                          text = "○",
                          style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 44.sp,
                            color = Color(0xFF2EC4B6),
                          ),
                          modifier = Modifier.scale(symbolScale),
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }

      // ---------------- Play Again & Post Game Controls (PRD Section 11 & 21) ----------------
      if (gameState.isFinished) {
        item {
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkOliveSecondary),
            border = BorderStroke(1.dp, DarkOliveCardBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = if (gameState.gameStatus == TicTacToeStatus.FINISHED_WIN) {
                  "🏆 ${if (gameState.winnerId == player1.id) player1.name else (player2?.name ?: "Player 2")} Wins Round ${gameState.roundNumber}!"
                } else {
                  "🤝 Game ended in a DRAW!"
                },
                style = MaterialTheme.typography.titleMedium.copy(
                  fontWeight = FontWeight.Bold,
                  color = DarkOliveText,
                ),
                textAlign = TextAlign.Center,
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Button(
                  onClick = {
                    RealBackendRepository.restartTicTacToeGame(gameState.roomId)
                    toastMessage = "Round ${gameState.roundNumber + 1} started! Alternating starting player."
                  },
                  shape = RoundedCornerShape(14.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = DarkOlivePrimary),
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("tictactoe_play_again_button"),
                ) {
                  Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null, tint = DarkOliveBackground)
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "Play Again",
                    fontWeight = FontWeight.Bold,
                    color = DarkOliveBackground,
                    fontSize = 14.sp,
                  )
                }

                OutlinedButton(
                  onClick = {
                    RealBackendRepository.leaveTicTacToeGame(gameState.roomId, currentUserId)
                    onBack()
                  },
                  shape = RoundedCornerShape(14.dp),
                  border = BorderStroke(1.dp, DarkOliveCardBorder),
                  colors = ButtonDefaults.outlinedButtonColors(containerColor = DarkOliveSurfaceVariant),
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("tictactoe_return_room_button"),
                ) {
                  Text(
                    text = "Return to Lounge",
                    fontWeight = FontWeight.SemiBold,
                    color = DarkOliveText,
                    fontSize = 13.sp,
                  )
                }
              }
            }
          }
        }
      }

      // ---------------- Move History Sequence (PRD Section 16) ----------------
      if (gameState.moveHistory.isNotEmpty()) {
        item {
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkOliveSecondary),
            border = BorderStroke(1.dp, DarkOliveCardBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text(
                text = "MOVE HISTORY (${gameState.moveCount} moves)",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  letterSpacing = 1.sp,
                  color = DarkOliveTextSecondary,
                ),
              )
              Spacer(modifier = Modifier.height(8.dp))
              LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                items(gameState.moveHistory) { move ->
                  val movePlayer = if (move.playerId == player1.id) player1 else (player2 ?: player1)
                  val isMoveX = move.symbol == "X"
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = DarkOliveSurfaceVariant,
                    border = BorderStroke(
                      0.5.dp,
                      if (isMoveX) Color(0xFFFF6B6B).copy(alpha = 0.5f) else Color(0xFF2EC4B6).copy(alpha = 0.5f),
                    ),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      Text(
                        text = "#${move.moveNumber}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkOliveTextSecondary,
                      )
                      Text(
                        text = move.symbol,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isMoveX) Color(0xFFFF6B6B) else Color(0xFF2EC4B6),
                      )
                      Text(
                        text = "${movePlayer.name.take(6)} (c${move.cellIndex})",
                        fontSize = 10.sp,
                        color = DarkOliveText,
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      // ---------------- Quick Reaction Bar ----------------
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          listOf("😂", "❤️", "🔥", "👏", "😡", "😱").forEach { emoji ->
            Surface(
              shape = CircleShape,
              color = DarkOliveSecondary,
              border = BorderStroke(1.dp, DarkOliveCardBorder),
              modifier = Modifier
                .padding(horizontal = 5.dp)
                .clickable {
                  lastReaction = emoji
                  onSendReaction(emoji)
                  toastMessage = "Reaction sent: $emoji"
                },
            ) {
              Text(
                text = emoji,
                fontSize = 20.sp,
                modifier = Modifier.padding(8.dp),
              )
            }
          }
        }
      }
    }
  }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
