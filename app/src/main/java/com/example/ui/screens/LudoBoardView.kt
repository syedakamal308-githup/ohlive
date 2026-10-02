package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LudoGameEngine
import com.example.model.BoardCoord
import com.example.model.LudoBoardCoordinates
import com.example.model.LudoColor
import com.example.model.LudoGameState
import com.example.model.LudoPawn
import com.example.ui.theme.isOliveDark
import kotlin.math.min

/**
 * High-definition Classic 15x15 Ludo Board Component.
 * Faithfully represents traditional Ludo board architecture:
 * - 4 Corner Yards (Red, Green, Yellow, Blue) with 4 pockets each
 * - Cross tracks with 52 common cells
 * - 4 colored home lanes
 * - 8 safe spots marked with ★ (4 starts + 4 stars)
 * - 3x3 Central Finish area with 4 triangular home zones
 * - 3D glossy gotiyan with selection pulse, stacking offsets, and tap handling
 */
@Composable
fun LudoBoardView(
  gameState: LudoGameState,
  onPawnClick: (color: LudoColor, pawnId: Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val legalPawns = remember(gameState.hasRolled, gameState.currentTurnColor, gameState.diceValue, gameState.pawns) {
    if (gameState.hasRolled) {
      LudoGameEngine.getLegalPawns(gameState, gameState.currentTurnColor, gameState.diceValue)
    } else {
      emptyList()
    }
  }

  val legalPawnIds = remember(legalPawns) {
    legalPawns.map { it.color to it.id }.toSet()
  }

  // Infinite pulse animation for selectable pawns
  val infiniteTransition = rememberInfiniteTransition(label = "pawnPulse")
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 1.0f,
    targetValue = 1.18f,
    animationSpec = infiniteRepeatable(
      animation = tween(600, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "scale",
  )

  val isDark = isOliveDark()
  val boardBg = if (isDark) Color(0xFF1E2B15) else Color(0xFFEEF4E8)
  val boardBorder = if (isDark) Color(0xFF435332) else Color(0xFF587724)
  val innerYardBg = if (isDark) Color(0xFF243218) else Color(0xFFF4F7EE)
  val neutralCellBg = if (isDark) Color(0xFF2A381D) else Color(0xFFF8FAF2)
  val cellBorderColor = if (isDark) Color(0xFF3E4F2B) else Color(0xFFCAD8BE)

  BoxWithConstraints(
    modifier = modifier
      .aspectRatio(1f)
      .shadow(12.dp, RoundedCornerShape(16.dp))
      .clip(RoundedCornerShape(16.dp))
      .background(boardBg)
      .border(3.dp, boardBorder, RoundedCornerShape(16.dp))
      .testTag("ludo_board_view"),
  ) {
    val boardSize = min(maxWidth.value, maxHeight.value).dp
    val cellSize = boardSize / 15f

    // 1. Draw Board Background Cells, Tracks, Safe Stars, and Center Triangles
    Canvas(modifier = Modifier.fillMaxSize()) {
      val canvasWidth = size.width
      val canvasHeight = size.height
      val cellW = canvasWidth / 15f
      val cellH = canvasHeight / 15f

      // A. Corner Yards Backgrounds
      // Red: Top-Left (0..5, 0..5)
      drawRect(
        color = Color(0xFFE53935),
        topLeft = Offset(0f, 0f),
        size = androidx.compose.ui.geometry.Size(cellW * 6f, cellH * 6f),
      )
      // Green: Top-Right (0..5, 9..14)
      drawRect(
        color = Color(0xFF43A047),
        topLeft = Offset(cellW * 9f, 0f),
        size = androidx.compose.ui.geometry.Size(cellW * 6f, cellH * 6f),
      )
      // Yellow: Bottom-Right (9..14, 9..14)
      drawRect(
        color = Color(0xFFFDD835),
        topLeft = Offset(cellW * 9f, cellH * 9f),
        size = androidx.compose.ui.geometry.Size(cellW * 6f, cellH * 6f),
      )
      // Blue: Bottom-Left (9..14, 0..5)
      drawRect(
        color = Color(0xFF1E88E5),
        topLeft = Offset(0f, cellH * 9f),
        size = androidx.compose.ui.geometry.Size(cellW * 6f, cellH * 6f),
      )

      // Inner cards for Yards (light/dark olive surface, no stark white)
      val yardInsetX = cellW * 0.8f
      val yardInsetY = cellH * 0.8f
      val innerYardW = cellW * 4.4f
      val innerYardH = cellH * 4.4f

      // Red inner
      drawRoundRect(
        color = innerYardBg,
        topLeft = Offset(yardInsetX, yardInsetY),
        size = androidx.compose.ui.geometry.Size(innerYardW, innerYardH),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f),
      )
      // Green inner
      drawRoundRect(
        color = innerYardBg,
        topLeft = Offset(cellW * 9f + yardInsetX, yardInsetY),
        size = androidx.compose.ui.geometry.Size(innerYardW, innerYardH),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f),
      )
      // Yellow inner
      drawRoundRect(
        color = innerYardBg,
        topLeft = Offset(cellW * 9f + yardInsetX, cellH * 9f + yardInsetY),
        size = androidx.compose.ui.geometry.Size(innerYardW, innerYardH),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f),
      )
      // Blue inner
      drawRoundRect(
        color = innerYardBg,
        topLeft = Offset(yardInsetX, cellH * 9f + yardInsetY),
        size = androidx.compose.ui.geometry.Size(innerYardW, innerYardH),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f),
      )

      // B. Draw Tracks (Cells on Top, Right, Bottom, Left arms)
      // Common track cells & Colored home path cells
      for (r in 0 until 15) {
        for (c in 0 until 15) {
          // Skip corner yards and 3x3 center
          val inYard = (r < 6 && c < 6) || (r < 6 && c >= 9) || (r >= 9 && c < 6) || (r >= 9 && c >= 9)
          val inCenter = (r in 6..8 && c in 6..8)
          if (inYard || inCenter) continue

          val left = c * cellW
          val top = r * cellH

          // Cell base color
          val cellColor = when {
            // Red start cell (6, 1) & Red home path (7, 1..5)
            r == 6 && c == 1 -> Color(0xFFEF5350)
            r == 7 && c in 1..5 -> Color(0xFFEF5350)
            // Green start cell (1, 8) & Green home path (1..5, 7)
            r == 1 && c == 8 -> Color(0xFF66BB6A)
            c == 7 && r in 1..5 -> Color(0xFF66BB6A)
            // Yellow start cell (8, 13) & Yellow home path (7, 9..13)
            r == 8 && c == 13 -> Color(0xFFFFEE58)
            r == 7 && c in 9..13 -> Color(0xFFFFEE58)
            // Blue start cell (13, 6) & Blue home path (9..13, 7)
            r == 13 && c == 6 -> Color(0xFF42A5F5)
            c == 7 && r in 9..13 -> Color(0xFF42A5F5)
            else -> neutralCellBg
          }

          drawRect(
            color = cellColor,
            topLeft = Offset(left, top),
            size = androidx.compose.ui.geometry.Size(cellW, cellH),
          )

          // Cell border
          drawRect(
            color = cellBorderColor,
            topLeft = Offset(left, top),
            size = androidx.compose.ui.geometry.Size(cellW, cellH),
            style = Stroke(width = 1.2f),
          )
        }
      }

      // C. Central 3x3 Finish Area (Divided into 4 triangles)
      val centerLeft = 6 * cellW
      val centerTop = 6 * cellH
      val centerRight = 9 * cellW
      val centerBottom = 9 * cellH
      val midX = 7.5f * cellW
      val midY = 7.5f * cellH

      // Red Triangle (Left)
      val redPath = Path().apply {
        moveTo(centerLeft, centerTop)
        lineTo(midX, midY)
        lineTo(centerLeft, centerBottom)
        close()
      }
      drawPath(redPath, Color(0xFFE53935))

      // Green Triangle (Top)
      val greenPath = Path().apply {
        moveTo(centerLeft, centerTop)
        lineTo(midX, midY)
        lineTo(centerRight, centerTop)
        close()
      }
      drawPath(greenPath, Color(0xFF43A047))

      // Yellow Triangle (Right)
      val yellowPath = Path().apply {
        moveTo(centerRight, centerTop)
        lineTo(midX, midY)
        lineTo(centerRight, centerBottom)
        close()
      }
      drawPath(yellowPath, Color(0xFFFDD835))

      // Blue Triangle (Bottom)
      val bluePath = Path().apply {
        moveTo(centerLeft, centerBottom)
        lineTo(midX, midY)
        lineTo(centerRight, centerBottom)
        close()
      }
      drawPath(bluePath, Color(0xFF1E88E5))

      // Outer border of 3x3 center
      drawRect(
        color = Color(0xFF333333),
        topLeft = Offset(centerLeft, centerTop),
        size = androidx.compose.ui.geometry.Size(cellW * 3f, cellH * 3f),
        style = Stroke(width = 2.5f),
      )

      // Center golden finish circle
      drawCircle(
        color = Color(0xFFFFF9C4),
        radius = cellW * 0.65f,
        center = Offset(midX, midY),
      )
      drawCircle(
        color = Color(0xFFF57F17),
        radius = cellW * 0.65f,
        center = Offset(midX, midY),
        style = Stroke(width = 2f),
      )
    }

    // 2. Safe Spot Stars Overlay (★) on the 8 classic safe spots
    val safeCoords = listOf(
      BoardCoord(6, 1), // Red Start
      BoardCoord(2, 6), // Top Star
      BoardCoord(1, 8), // Green Start
      BoardCoord(6, 11), // Right Star
      BoardCoord(8, 13), // Yellow Start
      BoardCoord(12, 8), // Bottom Star
      BoardCoord(13, 6), // Blue Start
      BoardCoord(8, 2), // Left Star
    )

    safeCoords.forEach { coord ->
      Box(
        modifier = Modifier
          .offset(x = cellSize * coord.col, y = cellSize * coord.row)
          .size(cellSize),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "★",
          fontSize = (cellSize.value * 0.55f).sp,
          fontWeight = FontWeight.Black,
          color = Color(0xFF222222),
        )
      }
    }

    // 3. Yard Pockets & Pawns Rendering
    // Pockets in Corner Yards (2x2 inside each yard)
    DrawYardPockets(
      color = LudoColor.RED,
      pockets = LudoBoardCoordinates.redYardPockets,
      cellSize = cellSize,
    )
    DrawYardPockets(
      color = LudoColor.GREEN,
      pockets = LudoBoardCoordinates.greenYardPockets,
      cellSize = cellSize,
    )
    DrawYardPockets(
      color = LudoColor.YELLOW,
      pockets = LudoBoardCoordinates.yellowYardPockets,
      cellSize = cellSize,
    )
    DrawYardPockets(
      color = LudoColor.BLUE,
      pockets = LudoBoardCoordinates.blueYardPockets,
      cellSize = cellSize,
    )

    // 4. Render All 16 Pawns (4 Red, 4 Green, 4 Yellow, 4 Blue)
    // Group pawns by their current BoardCoord to handle stacking offsets gracefully!
    val pawnLocations = mutableMapOf<BoardCoord, MutableList<Pair<LudoPawn, Boolean>>>()

    LudoColor.entries.forEach { color ->
      val pawns = gameState.pawns[color] ?: emptyList()
      pawns.forEach { pawn ->
        val coord = LudoBoardCoordinates.getCoord(color, pawn.step, pawn.id)
        val isLegal = legalPawnIds.contains(color to pawn.id)
        pawnLocations.getOrPut(coord) { mutableListOf() }.add(pawn to isLegal)
      }
    }

    // Render stacked/clustered pawns on each coordinate
    pawnLocations.forEach { (coord, pawnEntries) ->
      val totalOnCell = pawnEntries.size

      pawnEntries.forEachIndexed { index, (pawn, isLegal) ->
        // Calculate stacking offset if multiple pawns share the cell
        val (offsetX, offsetY) = if (totalOnCell > 1 && !pawn.inYard && !pawn.isHome) {
          when (index) {
            0 -> Pair(-cellSize * 0.15f, -cellSize * 0.15f)
            1 -> Pair(cellSize * 0.15f, -cellSize * 0.15f)
            2 -> Pair(-cellSize * 0.15f, cellSize * 0.15f)
            else -> Pair(cellSize * 0.15f, cellSize * 0.15f)
          }
        } else if (pawn.isHome) {
          // In center home, position by color quadrant
          when (pawn.color) {
            LudoColor.RED -> Pair(-cellSize * 0.45f, cellSize * (index - 1.5f) * 0.25f)
            LudoColor.GREEN -> Pair(cellSize * (index - 1.5f) * 0.25f, -cellSize * 0.45f)
            LudoColor.YELLOW -> Pair(cellSize * 0.45f, cellSize * (index - 1.5f) * 0.25f)
            LudoColor.BLUE -> Pair(cellSize * (index - 1.5f) * 0.25f, cellSize * 0.45f)
          }
        } else {
          Pair(0.dp, 0.dp)
        }

        Box(
          modifier = Modifier
            .offset(
              x = (cellSize * coord.col) + offsetX,
              y = (cellSize * coord.row) + offsetY,
            )
            .size(cellSize),
          contentAlignment = Alignment.Center,
        ) {
          LudoGotiPiece(
            pawn = pawn,
            size = if (totalOnCell > 1 && !pawn.inYard) cellSize * 0.65f else cellSize * 0.85f,
            isSelectable = isLegal,
            pulseScale = if (isLegal) pulseScale else 1f,
            onClick = {
              if (isLegal) {
                onPawnClick(pawn.color, pawn.id)
              }
            },
          )
        }
      }
    }
  }
}

/**
 * Yard circular pockets where gotiyan rest before rolling a 6
 */
@Composable
private fun DrawYardPockets(
  color: LudoColor,
  pockets: List<BoardCoord>,
  cellSize: Dp,
) {
  pockets.forEach { coord ->
    Box(
      modifier = Modifier
        .offset(x = cellSize * coord.col, y = cellSize * coord.row)
        .size(cellSize),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier = Modifier
          .size(cellSize * 0.85f)
          .clip(CircleShape)
          .background(color.lightColor)
          .border(1.5.dp, color.primaryColor, CircleShape),
      )
    }
  }
}

/**
 * High-definition 3D Glossy Ludo Goti (Pawn) Token.
 * Features specular highlight, drop shadow, distinct player color, and interactive selection pulse.
 */
@Composable
fun LudoGotiPiece(
  pawn: LudoPawn,
  size: Dp,
  isSelectable: Boolean,
  pulseScale: Float,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }

  Box(
    modifier = modifier
      .size(size)
      .scale(pulseScale)
      .shadow(
        elevation = if (isSelectable) 8.dp else 3.dp,
        shape = CircleShape,
        ambientColor = if (isSelectable) Color(0xFFFFD700) else Color.Black,
        spotColor = if (isSelectable) Color(0xFFFFD700) else Color.Black,
      )
      .clip(CircleShape)
      .background(
        Brush.radialGradient(
          colors = listOf(
            pawn.color.lightColor,
            pawn.color.primaryColor,
            pawn.color.darkColor,
          ),
        ),
      )
      .border(
        width = if (isSelectable) 2.5.dp else 1.2.dp,
        color = if (isSelectable) Color(0xFFFFEB3B) else Color.White,
        shape = CircleShape,
      )
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        enabled = isSelectable,
        onClick = onClick,
      )
      .testTag("goti_${pawn.color.name.lowercase()}_${pawn.id}"),
    contentAlignment = Alignment.Center,
  ) {
    // Top specular shiny arc
    Box(
      modifier = Modifier
        .size(size * 0.45f)
        .clip(CircleShape)
        .background(Color.White.copy(alpha = 0.5f))
        .align(Alignment.TopCenter),
    )

    // Inner crown/circle marking distinct goti
    Box(
      modifier = Modifier
        .size(size * 0.35f)
        .clip(CircleShape)
        .background(Color.White.copy(alpha = 0.85f)),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = "${pawn.id + 1}",
        fontSize = (size.value * 0.28f).sp,
        fontWeight = FontWeight.ExtraBold,
        color = pawn.color.darkColor,
      )
    }
  }
}
