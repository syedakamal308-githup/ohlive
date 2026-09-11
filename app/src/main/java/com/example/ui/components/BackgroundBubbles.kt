package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

private data class BubbleConfig(
  val xRatio: Float,
  val yRatioStart: Float,
  val radius: Float,
  val alpha: Float,
  val durationMs: Int,
  val delayMs: Int,
)

private val staticBubbles = listOf(
  BubbleConfig(0.12f, 0.15f, 7f, 0.22f, 9000, 0),
  BubbleConfig(0.85f, 0.22f, 9f, 0.18f, 11000, 400),
  BubbleConfig(0.35f, 0.40f, 5f, 0.25f, 8500, 700),
  BubbleConfig(0.70f, 0.55f, 8f, 0.20f, 10000, 200),
  BubbleConfig(0.20f, 0.70f, 6f, 0.24f, 9500, 1100),
  BubbleConfig(0.88f, 0.78f, 10f, 0.17f, 12000, 600),
  BubbleConfig(0.50f, 0.88f, 6.5f, 0.22f, 10500, 800),
  BubbleConfig(0.28f, 0.95f, 8.5f, 0.19f, 9200, 300),
  BubbleConfig(0.65f, 0.10f, 5.5f, 0.23f, 8800, 900),
  BubbleConfig(0.08f, 0.45f, 7.5f, 0.20f, 11500, 500),
  BubbleConfig(0.42f, 0.62f, 6f, 0.21f, 9800, 150),
  BubbleConfig(0.92f, 0.38f, 8f, 0.19f, 10800, 1000),
)

@Composable
fun DecorativeBackgroundBubbles(
  modifier: Modifier = Modifier,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "bubbles_anim")
  val progress by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 14000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "bubbles_progress",
  )

  val primaryColor = MaterialTheme.colorScheme.primary

  Canvas(modifier = modifier.fillMaxSize()) {
    val width = size.width
    val height = size.height
    if (width <= 0 || height <= 0) return@Canvas

    staticBubbles.forEachIndexed { index, bubble ->
      val localProgress = (progress + (index * 0.083f)) % 1f
      val currentY = (bubble.yRatioStart * height - localProgress * 140f + height) % height
      val currentX = (bubble.xRatio * width + kotlin.math.sin((localProgress * 2 * Math.PI).toFloat() + index) * 16f)

      drawCircle(
        color = primaryColor.copy(alpha = bubble.alpha),
        radius = bubble.radius,
        center = Offset(currentX, currentY),
      )
    }
  }
}
