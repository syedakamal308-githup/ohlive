package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.oliveGlassBackground
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LudoColor
import com.example.ui.theme.NaturalPrimary
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Interactive 3D Dice Component with realistic roll animations and standard pips (1..6).
 */
@Composable
fun LudoDiceView(
  diceValue: Int,
  currentColor: LudoColor,
  isMyTurn: Boolean,
  hasRolled: Boolean,
  onRollClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var isLocalRolling by remember { mutableStateOf(false) }
  var displayedValue by remember { mutableIntStateOf(diceValue) }
  val rotationAnim = remember { Animatable(0f) }
  val scaleAnim = remember { Animatable(1f) }

  // Synchronize when diceValue updates from game engine
  LaunchedEffect(diceValue) {
    displayedValue = diceValue
  }

  fun triggerRoll() {
    if (!isMyTurn || hasRolled || isLocalRolling) return
    isLocalRolling = true

    // Call actual game engine roll
    onRollClick()

    // Smooth visual tumbling animation
    // Note: The final displayed value will match the game state diceValue!
  }

  // Handle dice roll animation effect when diceValue changes while not rolling
  LaunchedEffect(diceValue, hasRolled) {
    if (hasRolled) {
      rotationAnim.snapTo(0f)
      scaleAnim.snapTo(0.85f)
      rotationAnim.animateTo(
        targetValue = 360f,
        animationSpec = tween(durationMillis = 350, easing = LinearEasing),
      )
      scaleAnim.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 150),
      )
      displayedValue = diceValue
      isLocalRolling = false
    }
  }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = oliveGlassBackground()),
    border = androidx.compose.foundation.BorderStroke(2.dp, currentColor.primaryColor.copy(alpha = 0.6f)),
    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Left: Player Turn Info
      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Box(
            modifier = Modifier
              .size(14.dp)
              .clip(CircleShape)
              .background(currentColor.primaryColor),
          )
          Text(
            text = "${currentColor.displayName.uppercase()}'S TURN",
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.ExtraBold,
              color = currentColor.primaryColor,
              letterSpacing = 1.sp,
            ),
          )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = if (hasRolled) {
            "Select a highlighted goti to move"
          } else if (isMyTurn) {
            "Tap the dice or button to roll!"
          } else {
            "Waiting for ${currentColor.displayName}..."
          },
          style = MaterialTheme.typography.bodySmall.copy(
            color = if (hasRolled) Color(0xFF2E7D32) else Color.DarkGray,
            fontWeight = if (hasRolled) FontWeight.Bold else FontWeight.Normal,
          ),
        )
      }

      // Middle / Right: 3D Die Face and Roll Action
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Die Face
        Box(
          modifier = Modifier
            .size(56.dp)
            .rotate(rotationAnim.value)
            .scale(scaleAnim.value)
            .shadow(6.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(
              Brush.linearGradient(
                colors = listOf(Color.White, Color(0xFFF0F0EE)),
                start = Offset(0f, 0f),
                end = Offset(100f, 100f),
              ),
            )
            .border(2.dp, currentColor.primaryColor, RoundedCornerShape(14.dp))
            .clickable(
              enabled = isMyTurn && !hasRolled && !isLocalRolling,
              onClick = { triggerRoll() },
            )
            .testTag("ludo_dice_cube"),
          contentAlignment = Alignment.Center,
        ) {
          DiceFaceCanvas(
            value = displayedValue,
            dotColor = currentColor.darkColor,
            modifier = Modifier.fillMaxSize().padding(6.dp),
          )
        }

        // Roll Button
        Button(
          onClick = { triggerRoll() },
          enabled = isMyTurn && !hasRolled && !isLocalRolling,
          colors = ButtonDefaults.buttonColors(
            containerColor = currentColor.primaryColor,
            disabledContainerColor = Color(0xFFBDBDBD),
          ),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .height(46.dp)
            .testTag("ludo_roll_dice_button"),
        ) {
          Text(
            text = if (hasRolled) "ROLLED: $diceValue" else "ROLL 🎲",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = Color.White,
          )
        }
      }
    }
  }
}

/**
 * Draws crisp classic dice dots (1..6) using Canvas
 */
@Composable
fun DiceFaceCanvas(
  value: Int,
  dotColor: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val r = w * 0.11f

    val left = w * 0.25f
    val midX = w * 0.5f
    val right = w * 0.75f

    val top = h * 0.25f
    val midY = h * 0.5f
    val bottom = h * 0.75f

    when (value) {
      1 -> {
        drawCircle(dotColor, radius = r * 1.3f, center = Offset(midX, midY))
      }
      2 -> {
        drawCircle(dotColor, radius = r, center = Offset(left, top))
        drawCircle(dotColor, radius = r, center = Offset(right, bottom))
      }
      3 -> {
        drawCircle(dotColor, radius = r, center = Offset(left, top))
        drawCircle(dotColor, radius = r, center = Offset(midX, midY))
        drawCircle(dotColor, radius = r, center = Offset(right, bottom))
      }
      4 -> {
        drawCircle(dotColor, radius = r, center = Offset(left, top))
        drawCircle(dotColor, radius = r, center = Offset(right, top))
        drawCircle(dotColor, radius = r, center = Offset(left, bottom))
        drawCircle(dotColor, radius = r, center = Offset(right, bottom))
      }
      5 -> {
        drawCircle(dotColor, radius = r, center = Offset(left, top))
        drawCircle(dotColor, radius = r, center = Offset(right, top))
        drawCircle(dotColor, radius = r, center = Offset(midX, midY))
        drawCircle(dotColor, radius = r, center = Offset(left, bottom))
        drawCircle(dotColor, radius = r, center = Offset(right, bottom))
      }
      6 -> {
        drawCircle(dotColor, radius = r, center = Offset(left, top))
        drawCircle(dotColor, radius = r, center = Offset(right, top))
        drawCircle(dotColor, radius = r, center = Offset(left, midY))
        drawCircle(dotColor, radius = r, center = Offset(right, midY))
        drawCircle(dotColor, radius = r, center = Offset(left, bottom))
        drawCircle(dotColor, radius = r, center = Offset(right, bottom))
      }
      else -> {
        drawCircle(dotColor, radius = r * 1.2f, center = Offset(midX, midY))
      }
    }
  }
}
