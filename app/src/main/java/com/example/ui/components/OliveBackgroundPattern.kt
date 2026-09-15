package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp

// Canonical OLIVE Brand Colors
val OliveLightBase = Color(0xFF17210F) // Dark-olive background (#17210F)
val OliveDarkBubble = Color(0xFF556B2F) // Olive accent for decorative bubble "o"s (#556B2F)

/**
 * Renders the light olive background (#E7EBCF) with decorative dark olive (#556B2F)
 * bubble-writing and handwritten "o" letterforms distributed subtly across the screen.
 */
@Composable
fun OlivePatternCanvas(
  modifier: Modifier = Modifier,
) {
  val textMeasurer = rememberTextMeasurer()

  // Pre-calculate typography styles for variety in handwritten and bubble "o"s
  val cursiveStyleSmall = remember {
    TextStyle(
      fontSize = 18.sp,
      fontWeight = FontWeight.Bold,
      fontFamily = FontFamily.Cursive,
      color = OliveDarkBubble.copy(alpha = 0.15f),
    )
  }
  val cursiveStyleMedium = remember {
    TextStyle(
      fontSize = 24.sp,
      fontWeight = FontWeight.Black,
      fontFamily = FontFamily.Cursive,
      color = OliveDarkBubble.copy(alpha = 0.13f),
    )
  }
  val bubbleStyleLarge = remember {
    TextStyle(
      fontSize = 28.sp,
      fontWeight = FontWeight.ExtraBold,
      fontStyle = FontStyle.Italic,
      fontFamily = FontFamily.SansSerif,
      color = OliveDarkBubble.copy(alpha = 0.12f),
    )
  }
  val cursiveStyleTiny = remember {
    TextStyle(
      fontSize = 14.sp,
      fontWeight = FontWeight.SemiBold,
      fontFamily = FontFamily.Cursive,
      color = OliveDarkBubble.copy(alpha = 0.14f),
    )
  }

  val measuredCursiveSmall = remember(textMeasurer) { textMeasurer.measure("o", cursiveStyleSmall) }
  val measuredCursiveMed = remember(textMeasurer) { textMeasurer.measure("o", cursiveStyleMedium) }
  val measuredBubbleLarge = remember(textMeasurer) { textMeasurer.measure("o", bubbleStyleLarge) }
  val measuredCursiveTiny = remember(textMeasurer) { textMeasurer.measure("o", cursiveStyleTiny) }

  Canvas(modifier = modifier.fillMaxSize()) {
    // 1. Draw base light olive background (#E7EBCF)
    drawRect(color = OliveLightBase)

    val width = size.width
    val height = size.height
    if (width <= 0f || height <= 0f) return@Canvas

    // Distribute decorative "o" elements evenly across the screen in a staggered grid
    val colSpacing = 68f
    val rowSpacing = 72f
    val cols = (width / colSpacing).toInt() + 2
    val rows = (height / rowSpacing).toInt() + 2

    for (c in 0 until cols) {
      for (r in 0 until rows) {
        // Deterministic pseudo-random seed based on coordinates
        val hash = (c * 7919 + r * 6271 + (c xor r) * 313) and 0x7FFFFFFF
        val variant = hash % 5

        // Skip ~35% of spots to make the distribution look natural, organic and uncrowded
        if ((hash % 10) in listOf(1, 4, 7)) continue

        // Calculate offset with natural organic jitter
        val jitterX = ((hash % 29) - 14) * 1.5f
        val jitterY = (((hash / 29) % 31) - 15) * 1.5f
        val x = c * colSpacing + (if (r % 2 == 1) colSpacing / 2f else 0f) + jitterX
        val y = r * rowSpacing + jitterY

        val rotationAngle = ((hash % 45) - 22).toFloat() // Subtle tilt -22 to +22 deg

        when (variant) {
          0 -> {
            // Handwritten cursive "o" small
            rotate(degrees = rotationAngle, pivot = Offset(x, y)) {
              drawText(measuredCursiveSmall, topLeft = Offset(x, y))
            }
          }
          1 -> {
            // Handwritten cursive "o" medium
            rotate(degrees = rotationAngle, pivot = Offset(x, y)) {
              drawText(measuredCursiveMed, topLeft = Offset(x, y))
            }
          }
          2 -> {
            // Bubble-typography "o" large
            rotate(degrees = rotationAngle, pivot = Offset(x, y)) {
              drawText(measuredBubbleLarge, topLeft = Offset(x, y))
            }
          }
          3 -> {
            // Tiny delicate cursive "o"
            rotate(degrees = rotationAngle, pivot = Offset(x, y)) {
              drawText(measuredCursiveTiny, topLeft = Offset(x, y))
            }
          }
          4 -> {
            // Plump vector bubble "o" with organic inner counter
            val bubbleRadiusW = 10f + (hash % 6).toFloat()
            val bubbleRadiusH = 13f + (hash % 5).toFloat()
            val bubbleAlpha = 0.11f + ((hash % 5) * 0.01f)

            rotate(degrees = rotationAngle, pivot = Offset(x, y)) {
              drawBubbleO(
                center = Offset(x, y),
                radiusW = bubbleRadiusW,
                radiusH = bubbleRadiusH,
                color = OliveDarkBubble.copy(alpha = bubbleAlpha),
              )
            }
          }
        }
      }
    }
  }
}

/**
 * Draws a plump, authentic handwritten bubble "o" with thick organic sides and inner counter hole.
 */
private fun DrawScope.drawBubbleO(
  center: Offset,
  radiusW: Float,
  radiusH: Float,
  color: Color,
) {
  val path = Path().apply {
    fillType = PathFillType.EvenOdd
    // Outer rounded bubble ellipse
    addOval(
      Rect(
        left = center.x - radiusW,
        top = center.y - radiusH,
        right = center.x + radiusW,
        bottom = center.y + radiusH,
      )
    )
    // Inner counter hole (slightly offset up/left like cute hand-drawn bubble letters)
    val innerW = radiusW * 0.42f
    val innerH = radiusH * 0.45f
    addOval(
      Rect(
        left = center.x - innerW - 1f,
        top = center.y - innerH - 1f,
        right = center.x + innerW - 1f,
        bottom = center.y + innerH - 1f,
      )
    )
  }
  drawPath(path = path, color = color)
}

/**
 * Standard container that wraps screen content in the olive wallpaper pattern.
 */
@Composable
fun OliveBackgroundContainer(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  Box(
    modifier = modifier.fillMaxSize(),
  ) {
    androidx.compose.foundation.Image(
      painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.olive_bg_pattern),
      contentDescription = null,
      modifier = Modifier.fillMaxSize(),
      contentScale = androidx.compose.ui.layout.ContentScale.Crop,
    )
    content()
  }
}
