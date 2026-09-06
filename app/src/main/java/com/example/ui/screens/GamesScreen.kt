package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameType
import com.example.model.User
import com.example.ui.theme.NaturalBackground
import com.example.ui.theme.NaturalCardBorder
import com.example.ui.theme.NaturalOnBackground
import com.example.ui.theme.NaturalOnPrimary
import com.example.ui.theme.NaturalOnSurfaceVariant
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalPrimaryContainer
import com.example.ui.theme.NaturalSecondaryContainer
import com.example.ui.theme.NaturalSurface
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Games Hub Screen displaying categories and active game sessions.
 */
@Composable
fun GamesScreen(
  onLaunchGame: (GameType) -> Unit,
  onInviteFriendToGame: (GameType) -> Unit,
  onCreateRoomWithCode: (GameType) -> Unit = {},
  onJoinWithCode: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("games_screen_lazy_column"),
    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(22.dp),
  ) {
    // Header
    item {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "Games Lounge 🎮",
          style = MaterialTheme.typography.headlineLarge.copy(
            fontWeight = FontWeight.Bold,
            color = NaturalPrimary,
          ),
          modifier = Modifier.testTag("games_title"),
        )
        Text(
          text = "Play together with temporary 6-digit room codes, or play solo arcade mini-games.",
          style = MaterialTheme.typography.bodyMedium.copy(
            color = NaturalOnSurfaceVariant,
          ),
        )

        // 6-Digit Room Actions Row (PRD Sections 9-13)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = { onCreateRoomWithCode(GameType.CHESS) },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
            modifier = Modifier
              .weight(1f)
              .testTag("host_room_pin_button"),
          ) {
            Icon(Icons.Filled.SportsEsports, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Host Room", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }

          OutlinedButton(
            onClick = onJoinWithCode,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .weight(1f)
              .testTag("join_room_pin_button"),
          ) {
            Text("Join with Code #", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NaturalPrimary)
          }
        }
      }
    }

    // Single Player Section
    item {
      Text(
        text = "SINGLE PLAYER ARCADE",
        style = MaterialTheme.typography.labelMedium.copy(
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.2.sp,
          color = NaturalPrimary,
        ),
      )
    }

    item {
      GameHeroCard(
        title = "Snake Arcade 🐍",
        category = "Single Player",
        badge = "High Score: 240",
        description = "Classic retro snake! Eat glowing apples, grow your length, and climb the leaderboard.",
        buttonText = "Play Snake Now",
        icon = "🐍",
        onPlayClick = { onLaunchGame(GameType.SNAKE) },
      )
    }

    // 2 Players Section
    item {
      Text(
        text = "2 PLAYERS (1 VS 1)",
        style = MaterialTheme.typography.labelMedium.copy(
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.2.sp,
          color = NaturalPrimary,
        ),
      )
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        GameCompactCard(
          title = "Chess ♟️",
          players = "1 vs 1",
          subtitle = "Timed match & rematch",
          icon = "♟️",
          modifier = Modifier.weight(1f),
          onPlayClick = { onLaunchGame(GameType.CHESS) },
        )
        GameCompactCard(
          title = "Ludo 2P 🎲",
          players = "2 Players",
          subtitle = "Race to home triangle",
          icon = "🎲",
          modifier = Modifier.weight(1f),
          onPlayClick = { onLaunchGame(GameType.LUDO_2P) },
        )
      }
    }

    item {
      GameCompactCard(
        title = "Tic-Tac-Toe ❌⭕",
        players = "1 vs 1",
        subtitle = "Classic 3x3 grid challenge with friend",
        icon = "❌",
        modifier = Modifier.fillMaxWidth(),
        onPlayClick = { onLaunchGame(GameType.TIC_TAC_TOE) },
      )
    }

    // 4 Players Section
    item {
      Text(
        text = "4 PLAYERS MULTIPLAYER",
        style = MaterialTheme.typography.labelMedium.copy(
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.2.sp,
          color = NaturalPrimary,
        ),
      )
    }

    item {
      GameHeroCard(
        title = "Ludo Party 4P 🎲",
        category = "4 Players Multiplayer",
        badge = "4 Quadrants Board",
        description = "Invite 3 friends from your chat or room into a full 4-player Ludo showdown!",
        buttonText = "Start 4P Match",
        icon = "🏆",
        onPlayClick = { onLaunchGame(GameType.LUDO_4P) },
      )
    }
  }
}

@Composable
fun GameHeroCard(
  title: String,
  category: String,
  badge: String,
  description: String,
  buttonText: String,
  icon: String,
  onPlayClick: () -> Unit,
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .shadow(4.dp, RoundedCornerShape(22.dp), ambientColor = NaturalPrimary.copy(alpha = 0.12f)),
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
  ) {
    Column(
      modifier = Modifier.padding(20.dp),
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
          Surface(
            shape = CircleShape,
            color = NaturalPrimaryContainer,
            modifier = Modifier.size(44.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(icon, fontSize = 22.sp)
            }
          }
          Column {
            Text(
              text = title,
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = NaturalPrimary,
              ),
            )
            Text(
              text = category,
              style = MaterialTheme.typography.labelSmall.copy(color = NaturalOnSurfaceVariant),
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(percent = 50),
          color = NaturalSecondaryContainer,
          modifier = Modifier.padding(2.dp),
        ) {
          Text(
            text = badge,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = NaturalPrimary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Text(
        text = description,
        style = MaterialTheme.typography.bodyMedium.copy(color = NaturalOnSurfaceVariant),
      )

      Button(
        onClick = onPlayClick,
        shape = RoundedCornerShape(percent = 50),
        colors = ButtonDefaults.buttonColors(
          containerColor = NaturalPrimary,
          contentColor = NaturalOnPrimary,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .height(46.dp)
          .testTag("play_game_button_${title.take(5)}"),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(modifier = Modifier.width(6.dp))
        Text(buttonText, fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
fun GameCompactCard(
  title: String,
  players: String,
  subtitle: String,
  icon: String,
  modifier: Modifier = Modifier,
  onPlayClick: () -> Unit,
) {
  Card(
    modifier = modifier
      .clickable { onPlayClick() }
      .shadow(3.dp, RoundedCornerShape(18.dp), ambientColor = NaturalPrimary.copy(alpha = 0.10f)),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(icon, fontSize = 28.sp)
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(
          fontWeight = FontWeight.Bold,
          color = NaturalPrimary,
        ),
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall.copy(
          color = NaturalOnSurfaceVariant,
          fontSize = 11.sp,
        ),
      )
      Spacer(modifier = Modifier.height(4.dp))
      Button(
        onClick = onPlayClick,
        shape = RoundedCornerShape(percent = 50),
        colors = ButtonDefaults.buttonColors(
          containerColor = NaturalPrimaryContainer,
          contentColor = NaturalPrimary,
        ),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text("Play", fontWeight = FontWeight.Bold, fontSize = 12.sp)
      }
    }
  }
}

// -------------------------------------------------------------
// Playable Snake Game View (PRD Section 16 & 17)
// -------------------------------------------------------------

enum class Direction { UP, DOWN, LEFT, RIGHT }

data class Point(val x: Int, val y: Int)

@Composable
fun PlayableSnakeGame(
  onBack: () -> Unit,
  onSendGameReaction: (String) -> Unit = {},
) {
  val gridSize = 14
  var snake by remember {
    mutableStateOf(
      listOf(Point(7, 7), Point(7, 8), Point(7, 9))
    )
  }
  var food by remember { mutableStateOf(Point(3, 3)) }
  var direction by remember { mutableStateOf(Direction.UP) }
  var isGameOver by remember { mutableStateOf(false) }
  var isPaused by remember { mutableStateOf(false) }
  var score by remember { mutableIntStateOf(0) }
  var bestScore by remember { mutableIntStateOf(240) }
  var lastReaction by remember { mutableStateOf<String?>(null) }

  // Game Loop
  LaunchedEffect(isGameOver, isPaused) {
    while (!isGameOver && !isPaused) {
      delay(200)
      val head = snake.first()
      val newHead = when (direction) {
        Direction.UP -> Point(head.x, (head.y - 1 + gridSize) % gridSize)
        Direction.DOWN -> Point(head.x, (head.y + 1) % gridSize)
        Direction.LEFT -> Point((head.x - 1 + gridSize) % gridSize, head.y)
        Direction.RIGHT -> Point((head.x + 1) % gridSize, head.y)
      }

      // Self collision
      if (snake.dropLast(1).contains(newHead)) {
        isGameOver = true
      } else {
        if (newHead == food) {
          score += 10
          if (score > bestScore) bestScore = score
          snake = listOf(newHead) + snake
          // Respawn food
          food = Point(Random.nextInt(gridSize), Random.nextInt(gridSize))
        } else {
          snake = listOf(newHead) + snake.dropLast(1)
        }
      }
    }
  }

  fun restartGame() {
    snake = listOf(Point(7, 7), Point(7, 8), Point(7, 9))
    direction = Direction.UP
    score = 0
    food = Point(Random.nextInt(gridSize), Random.nextInt(gridSize))
    isGameOver = false
    isPaused = false
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(NaturalBackground)
      .padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onBack, modifier = Modifier.testTag("snake_back_button")) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NaturalPrimary)
      }
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = "Snake Arcade 🐍",
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            color = NaturalPrimary,
          ),
        )
        Text(
          text = "Score: $score  •  Best: $bestScore",
          style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Bold,
            color = NaturalOnSurfaceVariant,
          ),
        )
      }
      IconButton(onClick = { restartGame() }, modifier = Modifier.testTag("snake_restart_button")) {
        Icon(Icons.Filled.Refresh, contentDescription = "Restart", tint = NaturalPrimary)
      }
    }

    // Reaction display
    AnimatedVisibility(visible = lastReaction != null) {
      Surface(
        shape = CircleShape,
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier.padding(4.dp),
      ) {
        Text(
          text = "Opponent: $lastReaction",
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        )
      }
    }

    // 14x14 Snake Board Grid
    Box(
      modifier = Modifier
        .size(310.dp)
        .clip(RoundedCornerShape(20.dp))
        .background(Color(0xFF23281E))
        .border(2.dp, NaturalPrimary, RoundedCornerShape(20.dp))
        .padding(8.dp),
    ) {
      Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        for (y in 0 until gridSize) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            for (x in 0 until gridSize) {
              val isHead = snake.firstOrNull() == Point(x, y)
              val isBody = snake.contains(Point(x, y)) && !isHead
              val isFood = food == Point(x, y)

              Box(
                modifier = Modifier
                  .size(19.dp)
                  .clip(RoundedCornerShape(4.dp))
                  .background(
                    when {
                      isHead -> Color(0xFF90BE6D)
                      isBody -> NaturalPrimary
                      isFood -> Color(0xFFE63946)
                      else -> Color.Transparent
                    }
                  ),
                contentAlignment = Alignment.Center,
              ) {
                if (isFood) {
                  Text("🍎", fontSize = 11.sp)
                }
              }
            }
          }
        }
      }

      if (isGameOver) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = Color.Black.copy(alpha = 0.85f),
          modifier = Modifier.align(Alignment.Center),
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text("GAME OVER", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
            Text("Final Score: $score", color = Color.White.copy(alpha = 0.8f))
            Button(
              onClick = { restartGame() },
              colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
            ) {
              Text("Play Again")
            }
          }
        }
      }
    }

    // D-Pad Controls
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      IconButton(
        onClick = { if (direction != Direction.DOWN) direction = Direction.UP },
        modifier = Modifier
          .size(48.dp)
          .background(Color.White, CircleShape)
          .border(1.dp, NaturalCardBorder, CircleShape)
          .testTag("snake_up_button"),
      ) {
        Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Up", tint = NaturalPrimary)
      }

      Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
        IconButton(
          onClick = { if (direction != Direction.RIGHT) direction = Direction.LEFT },
          modifier = Modifier
            .size(48.dp)
            .background(Color.White, CircleShape)
            .border(1.dp, NaturalCardBorder, CircleShape)
            .testTag("snake_left_button"),
        ) {
          Icon(Icons.Filled.KeyboardArrowLeft, contentDescription = "Left", tint = NaturalPrimary)
        }

        IconButton(
          onClick = { if (direction != Direction.LEFT) direction = Direction.RIGHT },
          modifier = Modifier
            .size(48.dp)
            .background(Color.White, CircleShape)
            .border(1.dp, NaturalCardBorder, CircleShape)
            .testTag("snake_right_button"),
        ) {
          Icon(Icons.Filled.KeyboardArrowRight, contentDescription = "Right", tint = NaturalPrimary)
        }
      }

      IconButton(
        onClick = { if (direction != Direction.UP) direction = Direction.DOWN },
        modifier = Modifier
          .size(48.dp)
          .background(Color.White, CircleShape)
          .border(1.dp, NaturalCardBorder, CircleShape)
          .testTag("snake_down_button"),
      ) {
        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Down", tint = NaturalPrimary)
      }
    }

    // In-game Quick Reactions (PRD Section 17)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      listOf("😂", "❤️", "😭", "😡", "🔥", "👏").forEach { emoji ->
        Surface(
          shape = CircleShape,
          color = Color.White,
          modifier = Modifier
            .padding(horizontal = 4.dp)
            .clickable {
              lastReaction = emoji
              onSendGameReaction(emoji)
            },
        ) {
          Text(emoji, fontSize = 20.sp, modifier = Modifier.padding(6.dp))
        }
      }
    }
  }
}

// -------------------------------------------------------------
// Playable Chess Game View (PRD Section 15 & 17)
// -------------------------------------------------------------

@Composable
fun PlayableChessGame(
  onBack: () -> Unit,
  opponentName: String = "Player 2",
  onSendReaction: (String) -> Unit = {},
) {
  // 8x8 Chess Board State
  // Initial standard setup
  var selectedSquare by remember { mutableStateOf<Pair<Int, Int>?>(null) }
  var isWhiteTurn by remember { mutableStateOf(true) }
  var timerSecondsWhite by remember { mutableIntStateOf(600) } // 10 minutes
  var timerSecondsBlack by remember { mutableIntStateOf(600) }
  var gameOverDialog by remember { mutableStateOf<String?>(null) }
  var quickReactionOpponent by remember { mutableStateOf<String?>(null) }

  // 8x8 grid of chess piece representations (Unicode)
  val board = remember {
    mutableStateListOf(
      // Row 0: Black pieces
      mutableStateListOf("♜", "♞", "♝", "♛", "♚", "♝", "♞", "♜"),
      // Row 1: Black pawns
      mutableStateListOf("♟", "♟", "♟", "♟", "♟", "♟", "♟", "♟"),
      // Rows 2-5: Empty
      mutableStateListOf("", "", "", "", "", "", "", ""),
      mutableStateListOf("", "", "", "", "", "", "", ""),
      mutableStateListOf("", "", "", "", "", "", "", ""),
      mutableStateListOf("", "", "", "", "", "", "", ""),
      // Row 6: White pawns
      mutableStateListOf("♙", "♙", "♙", "♙", "♙", "♙", "♙", "♙"),
      // Row 7: White pieces
      mutableStateListOf("♖", "♘", "♗", "♕", "♔", "♗", "♘", "♖"),
    )
  }

  // Timer Tick
  LaunchedEffect(isWhiteTurn, gameOverDialog) {
    while (gameOverDialog == null) {
      delay(1000)
      if (isWhiteTurn) {
        if (timerSecondsWhite > 0) timerSecondsWhite--
        else gameOverDialog = "Time Out! Black Wins."
      } else {
        if (timerSecondsBlack > 0) timerSecondsBlack--
        else gameOverDialog = "Time Out! White Wins."
      }
    }
  }

  fun handleSquareClick(row: Int, col: Int) {
    val selected = selectedSquare
    if (selected == null) {
      // Selecting a piece
      if (board[row][col].isNotBlank()) {
        selectedSquare = Pair(row, col)
      }
    } else {
      val (fromRow, fromCol) = selected
      if (fromRow == row && fromCol == col) {
        selectedSquare = null // Deselect
      } else {
        // Move piece
        val piece = board[fromRow][fromCol]
        board[row][col] = piece
        board[fromRow][fromCol] = ""
        selectedSquare = null
        isWhiteTurn = !isWhiteTurn
      }
    }
  }

  fun restartChess() {
    // Reset standard pieces
    val initialRows = listOf(
      listOf("♜", "♞", "♝", "♛", "♚", "♝", "♞", "♜"),
      listOf("♟", "♟", "♟", "♟", "♟", "♟", "♟", "♟"),
      listOf("", "", "", "", "", "", "", ""),
      listOf("", "", "", "", "", "", "", ""),
      listOf("", "", "", "", "", "", "", ""),
      listOf("", "", "", "", "", "", "", ""),
      listOf("♙", "♙", "♙", "♙", "♙", "♙", "♙", "♙"),
      listOf("♖", "♘", "♗", "♕", "♔", "♗", "♘", "♖"),
    )
    for (r in 0..7) {
      for (c in 0..7) {
        board[r][c] = initialRows[r][c]
      }
    }
    isWhiteTurn = true
    timerSecondsWhite = 600
    timerSecondsBlack = 600
    gameOverDialog = null
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(NaturalBackground)
      .padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onBack, modifier = Modifier.testTag("chess_back_button")) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NaturalPrimary)
      }
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = "Chess 1v1 ♟️",
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            color = NaturalPrimary,
          ),
        )
        Text(
          text = if (isWhiteTurn) "White's Turn (You)" else "Black's Turn ($opponentName)",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            color = if (isWhiteTurn) NaturalPrimary else Color(0xFFBA1A1A),
          ),
        )
      }
      IconButton(onClick = { restartChess() }) {
        Icon(Icons.Filled.Refresh, contentDescription = "Restart", tint = NaturalPrimary)
      }
    }

    // Player Cards & Clocks
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      // Opponent (Black)
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (!isWhiteTurn) NaturalPrimaryContainer else Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
        modifier = Modifier.weight(1f).padding(end = 4.dp),
      ) {
        Row(
          modifier = Modifier.padding(10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column {
            Text("♚ $opponentName", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(
              "${timerSecondsBlack / 60}:${(timerSecondsBlack % 60).toString().padStart(2, '0')}",
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Black,
              fontSize = 14.sp,
            )
          }
          quickReactionOpponent?.let { Text(it, fontSize = 20.sp) }
        }
      }

      // You (White)
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isWhiteTurn) NaturalPrimaryContainer else Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
        modifier = Modifier.weight(1f).padding(start = 4.dp),
      ) {
        Row(
          modifier = Modifier.padding(10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column {
            Text("♔ You (White)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(
              "${timerSecondsWhite / 60}:${(timerSecondsWhite % 60).toString().padStart(2, '0')}",
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Black,
              fontSize = 14.sp,
            )
          }
        }
      }
    }

    // 8x8 Chess Board
    Box(
      modifier = Modifier
        .size(320.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(Color(0xFF5C612D))
        .border(2.dp, NaturalPrimary, RoundedCornerShape(14.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        for (r in 0..7) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            for (c in 0..7) {
              val isLightSquare = (r + c) % 2 == 0
              val isSelected = selectedSquare == Pair(r, c)
              val piece = board[r][c]

              Box(
                modifier = Modifier
                  .size(40.dp)
                  .background(
                    when {
                      isSelected -> Color(0xFFF4A261)
                      isLightSquare -> Color(0xFFEEEED2)
                      else -> Color(0xFF769656)
                    }
                  )
                  .clickable { handleSquareClick(r, c) }
                  .testTag("chess_sq_${r}_${c}"),
                contentAlignment = Alignment.Center,
              ) {
                if (piece.isNotBlank()) {
                  Text(
                    text = piece,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = if (r <= 1) Color.Black else Color.DarkGray,
                  )
                }
              }
            }
          }
        }
      }
    }

    // Game Actions: Resign / Draw
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OutlinedButton(
        onClick = { gameOverDialog = "You Resigned. Black Wins!" },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.weight(1f),
      ) {
        Text("Resign", color = Color(0xFFBA1A1A), fontSize = 12.sp)
      }

      OutlinedButton(
        onClick = { gameOverDialog = "Draw Agreed! 🤝" },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.weight(1f),
      ) {
        Text("Offer Draw", color = NaturalPrimary, fontSize = 12.sp)
      }
    }

    // Quick In-Game Chat Reactions (PRD Section 17)
    Text(
      text = "QUICK GAME CHAT REACTIONS",
      style = MaterialTheme.typography.labelSmall.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        color = NaturalOnSurfaceVariant,
      ),
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      listOf("😂", "❤️", "😭", "😡", "🔥", "👏").forEach { emoji ->
        Surface(
          shape = CircleShape,
          color = Color.White,
          modifier = Modifier
            .padding(horizontal = 4.dp)
            .clickable {
              quickReactionOpponent = emoji
              onSendReaction(emoji)
            },
        ) {
          Text(emoji, fontSize = 22.sp, modifier = Modifier.padding(6.dp))
        }
      }
    }

    // Win / Loss Modal
    gameOverDialog?.let { resultMessage ->
      AlertDialog(
        onDismissRequest = { gameOverDialog = null },
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White,
        title = {
          Text(
            text = "Game Finished",
            fontWeight = FontWeight.Bold,
            color = NaturalPrimary,
          )
        },
        text = {
          Text(resultMessage, style = MaterialTheme.typography.bodyLarge)
        },
        confirmButton = {
          Button(
            onClick = { restartChess() },
            colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
          ) {
            Text("Rematch 🔄")
          }
        },
        dismissButton = {
          OutlinedButton(onClick = onBack) {
            Text("Exit to Games")
          }
        },
      )
    }
  }
}

// -------------------------------------------------------------
// Playable Ludo Game View (2P & 4P) (PRD Section 14 & 17)
// -------------------------------------------------------------

@Composable
fun PlayableLudoGame(
  isFourPlayer: Boolean = false,
  onBack: () -> Unit,
  onSendReaction: (String) -> Unit = {},
) {
  var diceValue by remember { mutableIntStateOf(6) }
  var currentTurnPlayer by remember { mutableIntStateOf(1) } // 1: Red, 2: Green, 3: Yellow, 4: Blue
  var isRolling by remember { mutableStateOf(false) }
  var tokenPosP1 by remember { mutableIntStateOf(12) } // Progress along track (0..56)
  var tokenPosP2 by remember { mutableIntStateOf(8) }
  var tokenPosP3 by remember { mutableIntStateOf(4) }
  var tokenPosP4 by remember { mutableIntStateOf(2) }
  var lastReaction by remember { mutableStateOf<String?>(null) }

  fun rollDice() {
    isRolling = true
    val roll = Random.nextInt(1, 7)
    diceValue = roll
    isRolling = false

    // Move token for active player
    when (currentTurnPlayer) {
      1 -> tokenPosP1 = (tokenPosP1 + roll) % 56
      2 -> tokenPosP2 = (tokenPosP2 + roll) % 56
      3 -> tokenPosP3 = (tokenPosP3 + roll) % 56
      4 -> tokenPosP4 = (tokenPosP4 + roll) % 56
    }

    // Switch turn
    val totalPlayers = if (isFourPlayer) 4 else 2
    currentTurnPlayer = (currentTurnPlayer % totalPlayers) + 1
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(NaturalBackground)
      .padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Header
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
            fontWeight = FontWeight.Bold,
            color = NaturalPrimary,
          ),
        )
        Text(
          text = when (currentTurnPlayer) {
            1 -> "Player 1 (Red's Turn)"
            2 -> "Player 2 (Green's Turn)"
            3 -> "Player 3 (Yellow's Turn)"
            else -> "Player 4 (Blue's Turn)"
          },
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            color = when (currentTurnPlayer) {
              1 -> Color(0xFFE63946)
              2 -> Color(0xFF2A9D8F)
              3 -> Color(0xFFE76F51)
              else -> Color(0xFF1D3557)
            },
          ),
        )
      }
      IconButton(onClick = { /* refresh */ }) {
        Icon(Icons.Filled.Refresh, contentDescription = "Reset", tint = NaturalPrimary)
      }
    }

    // Stylized Ludo Board (4 Quadrants)
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = Color.White,
      border = androidx.compose.foundation.BorderStroke(2.dp, NaturalCardBorder),
      shadowElevation = 4.dp,
      modifier = Modifier.size(310.dp),
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        // Top Half
        Row(modifier = Modifier.weight(1f)) {
          // Top-Left: Red Base
          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxSize()
              .background(Color(0xFFFFD6D6))
              .border(1.dp, Color(0xFFE63946)),
            contentAlignment = Alignment.Center,
          ) {
            Text("🔴 P1 (${tokenPosP1})", fontWeight = FontWeight.Bold, color = Color(0xFFE63946))
          }
          // Top-Right: Green Base
          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxSize()
              .background(Color(0xFFD6F5EE))
              .border(1.dp, Color(0xFF2A9D8F)),
            contentAlignment = Alignment.Center,
          ) {
            Text("🟢 P2 (${tokenPosP2})", fontWeight = FontWeight.Bold, color = Color(0xFF2A9D8F))
          }
        }

        // Center Triangle
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(NaturalPrimaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Text("🏆 HOME TRIANGLE", fontWeight = FontWeight.Black, fontSize = 11.sp, color = NaturalPrimary)
        }

        // Bottom Half
        Row(modifier = Modifier.weight(1f)) {
          // Bottom-Left: Yellow Base
          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxSize()
              .background(Color(0xFFFFF2D6))
              .border(1.dp, Color(0xFFE76F51)),
            contentAlignment = Alignment.Center,
          ) {
            Text("🟡 P3 (${tokenPosP3})", fontWeight = FontWeight.Bold, color = Color(0xFFE76F51))
          }
          // Bottom-Right: Blue Base
          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxSize()
              .background(Color(0xFFD6E4FF))
              .border(1.dp, Color(0xFF1D3557)),
            contentAlignment = Alignment.Center,
          ) {
            Text("🔵 P4 (${tokenPosP4})", fontWeight = FontWeight.Bold, color = Color(0xFF1D3557))
          }
        }
      }
    }

    // Dice Roller
    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text("Current Roll", style = MaterialTheme.typography.labelSmall.copy(color = NaturalOnSurfaceVariant))
          Text(
            text = when (diceValue) {
              1 -> "⚀ (1)"
              2 -> "⚁ (2)"
              3 -> "⚂ (3)"
              4 -> "⚃ (4)"
              5 -> "⚄ (5)"
              else -> "⚅ (6)"
            },
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            color = NaturalPrimary,
          )
        }

        Button(
          onClick = { rollDice() },
          shape = RoundedCornerShape(percent = 50),
          colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
          modifier = Modifier.testTag("roll_dice_button"),
        ) {
          Icon(Icons.Filled.Casino, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text("Roll Dice", fontWeight = FontWeight.Bold)
        }
      }
    }

    // In-game Reactions (PRD Section 17)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      listOf("😂", "❤️", "😭", "😡", "🔥", "👏").forEach { emoji ->
        Surface(
          shape = CircleShape,
          color = Color.White,
          modifier = Modifier
            .padding(horizontal = 4.dp)
            .clickable {
              lastReaction = emoji
              onSendReaction(emoji)
            },
        ) {
          Text(emoji, fontSize = 22.sp, modifier = Modifier.padding(6.dp))
        }
      }
    }
  }
}

// -------------------------------------------------------------
// Playable Tic-Tac-Toe Game View (PRD Section 15 & 17)
// -------------------------------------------------------------

@Composable
fun PlayableTicTacToeGame(
  onBack: () -> Unit,
  opponentName: String = "Player 2",
  onSendReaction: (String) -> Unit = {},
) {
  val board = remember { mutableStateListOf("", "", "", "", "", "", "", "", "") }
  var isXTurn by remember { mutableStateOf(true) }
  var winner by remember { mutableStateOf<String?>(null) }
  var isDraw by remember { mutableStateOf(false) }
  var xScore by remember { mutableIntStateOf(0) }
  var oScore by remember { mutableIntStateOf(0) }
  var lastReaction by remember { mutableStateOf<String?>(null) }

  fun checkWinner(): String? {
    val winningPatterns = listOf(
      listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
      listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
      listOf(0, 4, 8), listOf(2, 4, 6),
    )
    for (p in winningPatterns) {
      val a = board[p[0]]
      val b = board[p[1]]
      val c = board[p[2]]
      if (a.isNotEmpty() && a == b && b == c) {
        return a
      }
    }
    return null
  }

  fun resetBoard() {
    for (i in 0..8) board[i] = ""
    isXTurn = true
    winner = null
    isDraw = false
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(NaturalBackground)
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Top Bar
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NaturalPrimary)
      }
      Text(
        text = "Tic-Tac-Toe 1v1 ❌⭕",
        style = MaterialTheme.typography.titleLarge.copy(
          fontWeight = FontWeight.Bold,
          color = NaturalPrimary,
        ),
      )
      IconButton(onClick = { resetBoard() }) {
        Icon(Icons.Filled.Refresh, contentDescription = "Restart", tint = NaturalPrimary)
      }
    }

    // Scoreboard
    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("Player 1 (X)", fontWeight = FontWeight.Bold, color = NaturalPrimary)
          Text("$xScore", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color(0xFFE63946))
        }
        Text("VS", fontWeight = FontWeight.Bold, color = NaturalOnSurfaceVariant)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("$opponentName (O)", fontWeight = FontWeight.Bold, color = NaturalPrimary)
          Text("$oScore", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color(0xFF2A9D8F))
        }
      }
    }

    // Current turn indicator
    Surface(
      shape = RoundedCornerShape(percent = 50),
      color = if (winner != null || isDraw) NaturalSecondaryContainer else NaturalPrimaryContainer,
      modifier = Modifier.align(Alignment.CenterHorizontally),
    ) {
      val statusText = when {
        winner != null -> "🎉 Winner: ${if (winner == "X") "Player 1 (X)" else "$opponentName (O)"}!"
        isDraw -> "🤝 It's a Draw!"
        isXTurn -> "Turn: Player 1 (X)"
        else -> "Turn: $opponentName (O)"
      }
      Text(
        text = statusText,
        fontWeight = FontWeight.Bold,
        color = NaturalPrimary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
      )
    }

    // 3x3 Grid
    Card(
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = androidx.compose.foundation.BorderStroke(1.dp, NaturalCardBorder),
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(1f)
        .padding(8.dp),
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        for (row in 0..2) {
          Row(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            for (col in 0..2) {
              val index = row * 3 + col
              val cell = board[index]
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (cell.isEmpty()) NaturalSecondaryContainer.copy(alpha = 0.5f) else Color.White,
                border = androidx.compose.foundation.BorderStroke(
                  1.dp,
                  if (cell.isNotEmpty()) NaturalPrimary.copy(alpha = 0.4f) else NaturalCardBorder,
                ),
                modifier = Modifier
                  .weight(1f)
                  .fillMaxSize()
                  .clickable(enabled = cell.isEmpty() && winner == null && !isDraw) {
                    board[index] = if (isXTurn) "X" else "O"
                    val w = checkWinner()
                    if (w != null) {
                      winner = w
                      if (w == "X") xScore++ else oScore++
                    } else if (board.all { it.isNotEmpty() }) {
                      isDraw = true
                    } else {
                      isXTurn = !isXTurn
                    }
                  }
                  .testTag("tictactoe_cell_$index"),
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                  if (cell == "X") {
                    Text("❌", fontSize = 36.sp)
                  } else if (cell == "O") {
                    Text("⭕", fontSize = 36.sp)
                  }
                }
              }
            }
          }
        }
      }
    }

    if (winner != null || isDraw) {
      Button(
        onClick = { resetBoard() },
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
      ) {
        Text("Play Rematch", fontWeight = FontWeight.Bold)
      }
    }

    Spacer(modifier = Modifier.weight(1f))

    // Reactions bar
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      listOf("😂", "❤️", "😭", "😡", "🔥", "👏").forEach { emoji ->
        Surface(
          shape = CircleShape,
          color = Color.White,
          modifier = Modifier
            .padding(horizontal = 4.dp)
            .clickable {
              lastReaction = emoji
              onSendReaction(emoji)
            },
        ) {
          Text(emoji, fontSize = 22.sp, modifier = Modifier.padding(6.dp))
        }
      }
    }
  }
}
