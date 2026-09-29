package com.example.companion

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Real-time 3D rendered Olive Cartoon Companion.
 * Faithfully matches the multi-angle reference sheet:
 * - Oval 3D olive body
 * - Top stem & animated leaf
 * - Big expressive anime eyes (Happy, Wink, Surprised, Sad, Laughing)
 * - Blush cheeks & cute mouth
 * - Army-green backpack with buckle and straps
 * - Smartphone in hand with olive logo
 * - Chunky white & olive sneakers with walking kinematics
 * - 3D Yaw, Pitch, Roll, and Depth lighting.
 */
@Composable
fun Olive3DView(
  manager: OliveCompanionManager,
  modifier: Modifier = Modifier,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "Olive3DAnimation")

  // Subtle idle breathing pulsation
  val idleBreathing by infiniteTransition.animateFloat(
    initialValue = 0.98f,
    targetValue = 1.02f,
    animationSpec = infiniteRepeatable(
      animation = tween(1400, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "Breathing",
  )

  // Gentle leaf breeze swaying
  val leafSway by infiniteTransition.animateFloat(
    initialValue = -5f,
    targetValue = 7f,
    animationSpec = infiniteRepeatable(
      animation = tween(1800, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "LeafSway",
  )

  // Blink cycle (periodic eyelid closure)
  val blinkProgress by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(3200, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "BlinkCycle",
  )

  val isBlinking = blinkProgress in 0.94f..0.98f

  val expression = manager.currentExpression
  val yaw = manager.rotationYaw
  val pitch = manager.rotationPitch
  val roll = manager.rotationRoll
  val jumpY = manager.jumpOffset
  val walkPhase = manager.walkCyclePhase
  val isWalking = manager.currentState == CompanionState.SAD_WALKING
  val areAnimationsEnabled = manager.settings.areAnimationsEnabled

  val currentScale = if (areAnimationsEnabled) idleBreathing else 1.0f
  val currentLeafAngle = if (areAnimationsEnabled) leafSway else 0f

  Box(
    modifier = modifier
      .graphicsLayer {
        translationY = jumpY
        rotationZ = roll
        rotationX = pitch
        scaleX = currentScale
        scaleY = currentScale
      },
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      val cx = w * 0.5f
      val cy = h * 0.52f

      // 3D Perspective projection factor based on yaw angle (-90° to 90°)
      // Positive yaw turns character toward right; negative toward left
      val yawRad = (yaw * PI / 180.0).toFloat()
      val depthCos = cos(yawRad) // 1.0 = facing front, 0.0 = profile
      val depthSin = sin(yawRad) // 1.0 = facing right, -1.0 = facing left

      // 1. BACKPACK (Drawn behind body when facing front or profile, or in front when facing away)
      drawBackpack(
        cx = cx,
        cy = cy,
        w = w,
        h = h,
        depthSin = depthSin,
        depthCos = depthCos,
      )

      // 2. LEGS & SNEAKERS (Articulated 3D walking kinematics)
      drawLegsAndSneakers(
        cx = cx,
        cy = cy,
        w = w,
        h = h,
        isWalking = isWalking,
        walkPhase = walkPhase,
        depthSin = depthSin,
      )

      // 3. 3D OLIVE BODY (Smooth curved shaded spheroid)
      drawOliveBody(
        cx = cx,
        cy = cy,
        w = w,
        h = h,
        depthSin = depthSin,
      )

      // 4. BACKPACK STRAPS (Curve around the front shoulders)
      drawBackpackStraps(
        cx = cx,
        cy = cy,
        w = w,
        h = h,
        depthSin = depthSin,
      )

      // 5. ARMS & HANDS (Right arm holding phone, left arm with peace sign / wave)
      drawArms(
        cx = cx,
        cy = cy,
        w = w,
        h = h,
        depthSin = depthSin,
        isWalking = isWalking,
        walkPhase = walkPhase,
      )

      // 6. FACE (Eyes, Blushing Cheeks, Mouth according to Expression)
      if (depthCos > 0.05f) {
        drawFace(
          cx = cx,
          cy = cy,
          w = w,
          h = h,
          depthSin = depthSin,
          depthCos = depthCos,
          expression = expression,
          isBlinking = isBlinking,
        )
      }

      // 7. STEM & LEAF ON TOP (With breeze sway animation)
      drawStemAndLeaf(
        cx = cx,
        cy = cy,
        w = w,
        h = h,
        leafAngle = currentLeafAngle,
        depthSin = depthSin,
      )
    }
  }
}

/**
 * 3D Olive Body Spheroid with Blinn-Phong diffuse gradient and specular rim highlight.
 */
private fun DrawScope.drawOliveBody(
  cx: Float,
  cy: Float,
  w: Float,
  h: Float,
  depthSin: Float,
) {
  val bodyRadiusX = w * 0.36f
  val bodyRadiusY = h * 0.38f

  // Body gradient shifted with 3D light source (top-left)
  val lightOffsetX = -w * 0.08f + depthSin * (w * 0.04f)
  val lightOffsetY = -h * 0.12f

  val bodyBrush = Brush.radialGradient(
    colors = listOf(
      Color(0xFFA5C34A), // Highlight lime-olive
      Color(0xFF86A338), // Main rich olive
      Color(0xFF6B8426), // Shaded olive
      Color(0xFF50641A), // Core shadow
    ),
    center = Offset(cx + lightOffsetX, cy + lightOffsetY),
    radius = bodyRadiusX * 1.5f,
  )

  // Draw main 3D olive body
  drawOval(
    brush = bodyBrush,
    topLeft = Offset(cx - bodyRadiusX, cy - bodyRadiusY),
    size = Size(bodyRadiusX * 2, bodyRadiusY * 2),
  )

  // Subtle 3D Rim / Specular light reflection on top-left edge
  val rimPath = Path().apply {
    addArc(
      oval = Rect(cx - bodyRadiusX * 0.95f, cy - bodyRadiusY * 0.95f, cx + bodyRadiusX * 0.95f, cy + bodyRadiusY * 0.95f),
      startAngleDegrees = 190f,
      sweepAngleDegrees = 85f,
    )
  }
  drawPath(
    path = rimPath,
    color = Color(0x66FFFFFF),
    style = Stroke(width = w * 0.02f, cap = StrokeCap.Round),
  )
}

/**
 * Top brown wooden stem and curved green leaf with realistic center rib.
 */
private fun DrawScope.drawStemAndLeaf(
  cx: Float,
  cy: Float,
  w: Float,
  h: Float,
  leafAngle: Float,
  depthSin: Float,
) {
  val bodyTopY = cy - h * 0.38f
  val stemStartX = cx + depthSin * (w * 0.06f)

  // Brown tiny curved stem
  val stemPath = Path().apply {
    moveTo(stemStartX, bodyTopY + 2f)
    cubicTo(
      stemStartX - w * 0.01f, bodyTopY - h * 0.04f,
      stemStartX + w * 0.02f, bodyTopY - h * 0.06f,
      stemStartX + w * 0.015f, bodyTopY - h * 0.08f,
    )
  }
  drawPath(
    path = stemPath,
    color = Color(0xFF6B4B28),
    style = Stroke(width = w * 0.035f, cap = StrokeCap.Round),
  )

  // Leaf attached to top of stem
  val leafBaseX = stemStartX + w * 0.015f
  val leafBaseY = bodyTopY - h * 0.075f

  rotate(
    degrees = leafAngle + 25f + (depthSin * 10f),
    pivot = Offset(leafBaseX, leafBaseY),
  ) {
    val leafLength = w * 0.28f
    val leafWidth = h * 0.15f

    val leafPath = Path().apply {
      moveTo(leafBaseX, leafBaseY)
      cubicTo(
        leafBaseX + leafLength * 0.4f, leafBaseY - leafWidth * 0.7f,
        leafBaseX + leafLength * 0.8f, leafBaseY - leafWidth * 0.4f,
        leafBaseX + leafLength, leafBaseY,
      )
      cubicTo(
        leafBaseX + leafLength * 0.8f, leafBaseY + leafWidth * 0.5f,
        leafBaseX + leafLength * 0.3f, leafBaseY + leafWidth * 0.6f,
        leafBaseX, leafBaseY,
      )
      close()
    }

    // Leaf gradient
    val leafBrush = Brush.horizontalGradient(
      colors = listOf(Color(0xFF7AA530), Color(0xFF91BF3E), Color(0xFF638A24)),
      startX = leafBaseX,
      endX = leafBaseX + leafLength,
    )
    drawPath(path = leafPath, brush = leafBrush)

    // Center leaf vein
    val veinPath = Path().apply {
      moveTo(leafBaseX, leafBaseY)
      quadraticTo(
        leafBaseX + leafLength * 0.5f, leafBaseY - leafWidth * 0.05f,
        leafBaseX + leafLength * 0.9f, leafBaseY,
      )
    }
    drawPath(
      path = veinPath,
      color = Color(0xFF4E6E1C),
      style = Stroke(width = w * 0.015f, cap = StrokeCap.Round),
    )
  }
}

/**
 * Big anime eyes, blush cheeks, and mouth drawn according to current OliveExpression.
 */
private fun DrawScope.drawFace(
  cx: Float,
  cy: Float,
  w: Float,
  h: Float,
  depthSin: Float,
  depthCos: Float,
  expression: OliveExpression,
  isBlinking: Boolean,
) {
  // Face center shifts with 3D yaw rotation
  val faceCenterShiftX = depthSin * (w * 0.14f)
  val faceCenterX = cx + faceCenterShiftX
  val faceCenterY = cy - h * 0.03f

  val eyeSpacing = w * 0.14f * depthCos
  val eyeRadiusX = w * 0.075f
  val eyeRadiusY = h * 0.09f
  val eyeY = faceCenterY - h * 0.02f

  val leftEyeX = faceCenterX - eyeSpacing
  val rightEyeX = faceCenterX + eyeSpacing

  // Blush Cheeks (Rosy peach/pink ovals)
  val blushRadiusX = w * 0.065f
  val blushRadiusY = h * 0.035f
  val blushY = eyeY + eyeRadiusY * 0.95f
  val blushColor = Color(0x99E88580)

  drawOval(
    color = blushColor,
    topLeft = Offset(leftEyeX - eyeRadiusX * 0.8f - blushRadiusX, blushY - blushRadiusY),
    size = Size(blushRadiusX * 2, blushRadiusY * 2),
  )
  drawOval(
    color = blushColor,
    topLeft = Offset(rightEyeX + eyeRadiusX * 0.8f - blushRadiusX, blushY - blushRadiusY),
    size = Size(blushRadiusX * 2, blushRadiusY * 2),
  )

  // Draw Eyes based on expression and blinking
  if (isBlinking) {
    drawClosedEye(leftEyeX, eyeY, eyeRadiusX, isLeft = true)
    drawClosedEye(rightEyeX, eyeY, eyeRadiusX, isLeft = false)
  } else {
    when (expression) {
      OliveExpression.HAPPY -> {
        drawAnimeEye(leftEyeX, eyeY, eyeRadiusX, eyeRadiusY, isSad = false, isSurprised = false)
        drawAnimeEye(rightEyeX, eyeY, eyeRadiusX, eyeRadiusY, isSad = false, isSurprised = false)
      }

      OliveExpression.WINK -> {
        // Right eye is open and sparkling, Left eye is closed in a playful wink
        drawClosedEye(leftEyeX, eyeY, eyeRadiusX, isLeft = true)
        drawAnimeEye(rightEyeX, eyeY, eyeRadiusX, eyeRadiusY, isSad = false, isSurprised = false)
      }

      OliveExpression.SURPRISED -> {
        drawAnimeEye(leftEyeX, eyeY, eyeRadiusX * 1.1f, eyeRadiusY * 1.1f, isSad = false, isSurprised = true)
        drawAnimeEye(rightEyeX, eyeY, eyeRadiusX * 1.1f, eyeRadiusY * 1.1f, isSad = false, isSurprised = true)
      }

      OliveExpression.SAD -> {
        drawAnimeEye(leftEyeX, eyeY, eyeRadiusX, eyeRadiusY, isSad = true, isSurprised = false)
        drawAnimeEye(rightEyeX, eyeY, eyeRadiusX, eyeRadiusY, isSad = true, isSurprised = false)
      }

      OliveExpression.LAUGHING -> {
        drawClosedEye(leftEyeX, eyeY, eyeRadiusX, isLeft = true)
        drawClosedEye(rightEyeX, eyeY, eyeRadiusX, isLeft = false)
      }

      OliveExpression.ANGRY -> {
        drawAnimeEye(leftEyeX, eyeY, eyeRadiusX, eyeRadiusY, isSad = false, isSurprised = false)
        drawAnimeEye(rightEyeX, eyeY, eyeRadiusX, eyeRadiusY, isSad = false, isSurprised = false)
      }
    }
  }

  // Draw Mouth according to Expression
  val mouthY = eyeY + eyeRadiusY * 1.25f
  drawMouth(
    cx = faceCenterX,
    cy = mouthY,
    w = w,
    h = h,
    expression = expression,
  )
}

/**
 * Expressive anime eye with iris, dark pupil, primary white sparkle, and secondary reflection.
 */
private fun DrawScope.drawAnimeEye(
  x: Float,
  y: Float,
  rx: Float,
  ry: Float,
  isSad: Boolean,
  isSurprised: Boolean,
) {
  // Sclera / Base Dark Eye
  drawOval(
    color = Color(0xFF1E2614),
    topLeft = Offset(x - rx, y - ry),
    size = Size(rx * 2, ry * 2),
  )

  // Iris reflection ring
  val irisColor = if (isSad) Color(0xFF6B8A32) else Color(0xFF4F6822)
  drawOval(
    color = irisColor,
    topLeft = Offset(x - rx * 0.85f, y - ry * 0.35f),
    size = Size(rx * 1.7f, ry * 1.15f),
  )

  // Primary white sparkle (top-right highlight)
  val sparkleX = x + rx * 0.25f
  val sparkleY = y - ry * 0.35f
  val sparkleR = rx * 0.42f
  drawCircle(
    color = Color.White,
    radius = sparkleR,
    center = Offset(sparkleX, sparkleY),
  )

  // Secondary small white reflection (bottom-left)
  val secSparkleX = x - rx * 0.35f
  val secSparkleY = y + ry * 0.35f
  val secSparkleR = rx * 0.22f
  drawCircle(
    color = if (isSad) Color(0xE6FFFFFF) else Color(0xCCFFFFFF),
    radius = if (isSad) secSparkleR * 1.4f else secSparkleR,
    center = Offset(secSparkleX, secSparkleY),
  )

  // Sad watery shimmer crescent
  if (isSad) {
    drawOval(
      color = Color(0x80D4ECFF),
      topLeft = Offset(x - rx * 0.7f, y + ry * 0.45f),
      size = Size(rx * 1.4f, ry * 0.45f),
    )
  }

  // Eyelash curve on top
  val lashPath = Path().apply {
    moveTo(x - rx * 1.15f, y - ry * 0.7f)
    quadraticTo(x, y - ry * 1.1f, x + rx * 1.15f, y - ry * 0.65f)
  }
  drawPath(
    path = lashPath,
    color = Color(0xFF151C0C),
    style = Stroke(width = rx * 0.3f, cap = StrokeCap.Round),
  )
}

/**
 * Closed winking or laughing eye curve.
 */
private fun DrawScope.drawClosedEye(
  x: Float,
  y: Float,
  rx: Float,
  isLeft: Boolean,
) {
  val lashPath = Path().apply {
    moveTo(x - rx * 1.1f, y - 2f)
    quadraticTo(x, y + rx * 0.9f, x + rx * 1.1f, y - 2f)
  }
  drawPath(
    path = lashPath,
    color = Color(0xFF1B2311),
    style = Stroke(width = rx * 0.32f, cap = StrokeCap.Round),
  )
}

/**
 * Cute expressive mouth (Smile, open laughing tongue, sad downturn, or surprised 'o').
 */
private fun DrawScope.drawMouth(
  cx: Float,
  cy: Float,
  w: Float,
  h: Float,
  expression: OliveExpression,
) {
  when (expression) {
    OliveExpression.HAPPY, OliveExpression.WINK -> {
      // Cheerful open smile showing pink tongue
      val mouthW = w * 0.08f
      val mouthH = h * 0.05f
      val mouthPath = Path().apply {
        moveTo(cx - mouthW, cy)
        cubicTo(
          cx - mouthW * 0.5f, cy + mouthH * 1.8f,
          cx + mouthW * 0.5f, cy + mouthH * 1.8f,
          cx + mouthW, cy,
        )
        close()
      }
      drawPath(path = mouthPath, color = Color(0xFF882035))

      // Pink cute tongue inside mouth
      val tonguePath = Path().apply {
        moveTo(cx - mouthW * 0.5f, cy + mouthH * 0.7f)
        cubicTo(
          cx, cy + mouthH * 1.9f,
          cx + mouthW * 0.5f, cy + mouthH * 1.5f,
          cx + mouthW * 0.7f, cy + mouthH * 0.9f,
        )
      }
      drawPath(path = tonguePath, color = Color(0xFFFF8595))
    }

    OliveExpression.SAD -> {
      // Sad droopy downturned mouth
      val mouthW = w * 0.07f
      val mouthH = h * 0.04f
      val sadPath = Path().apply {
        moveTo(cx - mouthW, cy + mouthH)
        quadraticTo(cx, cy, cx + mouthW, cy + mouthH)
      }
      drawPath(
        path = sadPath,
        color = Color(0xFF384720),
        style = Stroke(width = w * 0.022f, cap = StrokeCap.Round),
      )
    }

    OliveExpression.SURPRISED -> {
      // Small round 'O' mouth
      val mouthRadius = w * 0.035f
      drawCircle(
        color = Color(0xFF6B1D2C),
        radius = mouthRadius,
        center = Offset(cx, cy + h * 0.015f),
      )
      drawCircle(
        color = Color(0xFFFF94A3),
        radius = mouthRadius * 0.45f,
        center = Offset(cx, cy + h * 0.022f),
      )
    }

    OliveExpression.LAUGHING -> {
      // Wide laughing open grin
      val mouthW = w * 0.11f
      val mouthH = h * 0.07f
      val laughPath = Path().apply {
        moveTo(cx - mouthW, cy)
        cubicTo(
          cx - mouthW * 0.5f, cy + mouthH * 2.0f,
          cx + mouthW * 0.5f, cy + mouthH * 2.0f,
          cx + mouthW, cy,
        )
        close()
      }
      drawPath(path = laughPath, color = Color(0xFF7A1C2F))

      val tonguePath = Path().apply {
        moveTo(cx - mouthW * 0.6f, cy + mouthH * 0.9f)
        quadraticTo(cx, cy + mouthH * 2.0f, cx + mouthW * 0.6f, cy + mouthH * 0.9f)
      }
      drawPath(path = tonguePath, color = Color(0xFFFF8FA0))
    }

    OliveExpression.ANGRY -> {
      val mouthW = w * 0.07f
      val angryPath = Path().apply {
        moveTo(cx - mouthW, cy + 2f)
        lineTo(cx + mouthW, cy - 2f)
      }
      drawPath(
        path = angryPath,
        color = Color(0xFF283616),
        style = Stroke(width = w * 0.022f, cap = StrokeCap.Round),
      )
    }
  }
}

/**
 * Dark military/army-green canvas backpack strapped to the rear with flap and golden brass buckle.
 * Viewed according to 3D yaw angle.
 */
private fun DrawScope.drawBackpack(
  cx: Float,
  cy: Float,
  w: Float,
  h: Float,
  depthSin: Float,
  depthCos: Float,
) {
  // When facing front (depthCos > 0.8), the backpack peeks out from the sides/rear
  // When facing right (depthSin > 0.5), the backpack is clearly visible on the left side
  val backpackVisibleAmount = (-depthSin).coerceIn(-0.9f, 0.9f)
  val bpWidth = w * 0.32f
  val bpHeight = h * 0.34f
  val bpX = cx - (w * 0.28f * depthCos) - (w * 0.24f * depthSin)
  val bpY = cy - h * 0.12f

  // Only draw if behind or side-visible
  if (depthCos < 0.95f || backpackVisibleAmount > 0.1f || depthSin > 0.3f) {
    val packPath = Path().apply {
      addRoundRect(
        androidx.compose.ui.geometry.RoundRect(
          left = bpX - bpWidth * 0.5f,
          top = bpY - bpHeight * 0.5f,
          right = bpX + bpWidth * 0.5f,
          bottom = bpY + bpHeight * 0.5f,
          radiusX = 14f,
          radiusY = 14f,
        ),
      )
    }
    // Dark olive-green fabric
    drawPath(path = packPath, color = Color(0xFF3E4F2E))
    drawPath(path = packPath, color = Color(0xFF26331A), style = Stroke(width = 2.5f))

    // Backpack flap
    val flapPath = Path().apply {
      addRoundRect(
        androidx.compose.ui.geometry.RoundRect(
          left = bpX - bpWidth * 0.45f,
          top = bpY - bpHeight * 0.45f,
          right = bpX + bpWidth * 0.45f,
          bottom = bpY,
          radiusX = 10f,
          radiusY = 10f,
        ),
      )
    }
    drawPath(path = flapPath, color = Color(0xFF4B5F37))

    // Golden brass buckle
    drawRect(
      color = Color(0xFFC8A546),
      topLeft = Offset(bpX - w * 0.03f, bpY - h * 0.02f),
      size = Size(w * 0.06f, h * 0.04f),
    )
  }
}

/**
 * Padded backpack straps curving over shoulders.
 */
private fun DrawScope.drawBackpackStraps(
  cx: Float,
  cy: Float,
  w: Float,
  h: Float,
  depthSin: Float,
) {
  val strapColor = Color(0xFF384928)
  val strapWidth = w * 0.045f

  // Left Strap
  val leftStrapPath = Path().apply {
    moveTo(cx - w * 0.22f + depthSin * (w * 0.05f), cy - h * 0.28f)
    cubicTo(
      cx - w * 0.28f + depthSin * (w * 0.06f), cy - h * 0.1f,
      cx - w * 0.32f + depthSin * (w * 0.06f), cy + h * 0.1f,
      cx - w * 0.28f + depthSin * (w * 0.05f), cy + h * 0.25f,
    )
  }
  drawPath(path = leftStrapPath, color = strapColor, style = Stroke(width = strapWidth, cap = StrokeCap.Round))

  // Right Strap
  val rightStrapPath = Path().apply {
    moveTo(cx + w * 0.22f + depthSin * (w * 0.05f), cy - h * 0.28f)
    cubicTo(
      cx + w * 0.28f + depthSin * (w * 0.06f), cy - h * 0.1f,
      cx + w * 0.32f + depthSin * (w * 0.06f), cy + h * 0.1f,
      cx + w * 0.28f + depthSin * (w * 0.05f), cy + h * 0.25f,
    )
  }
  drawPath(path = rightStrapPath, color = strapColor, style = Stroke(width = strapWidth, cap = StrokeCap.Round))
}

/**
 * Arms & Hands: Right hand holding smartphone with olive logo; Left hand making peace/waving gesture.
 */
private fun DrawScope.drawArms(
  cx: Float,
  cy: Float,
  w: Float,
  h: Float,
  depthSin: Float,
  isWalking: Boolean,
  walkPhase: Float,
) {
  val armColor = Color(0xFF86A338)
  val armWidth = w * 0.065f

  // Walking arm oscillation
  val armSwing = if (isWalking) sin(walkPhase) * 15f else 0f

  // LEFT ARM (Peace V sign or waving gesture)
  val leftShoulderX = cx - w * 0.32f + depthSin * (w * 0.05f)
  val leftShoulderY = cy + h * 0.02f
  val leftHandX = leftShoulderX - w * 0.12f
  val leftHandY = leftShoulderY - h * 0.12f + armSwing

  val leftArmPath = Path().apply {
    moveTo(leftShoulderX, leftShoulderY)
    quadraticTo(
      leftShoulderX - w * 0.08f, leftShoulderY - h * 0.04f,
      leftHandX, leftHandY,
    )
  }
  drawPath(path = leftArmPath, color = armColor, style = Stroke(width = armWidth, cap = StrokeCap.Round))

  // Left hand: Peace sign (two little fingers up)
  drawCircle(color = armColor, radius = w * 0.045f, center = Offset(leftHandX, leftHandY))
  drawLine(
    color = armColor,
    start = Offset(leftHandX - 2f, leftHandY),
    end = Offset(leftHandX - w * 0.04f, leftHandY - h * 0.06f),
    strokeWidth = w * 0.025f,
    cap = StrokeCap.Round,
  )
  drawLine(
    color = armColor,
    start = Offset(leftHandX + 4f, leftHandY),
    end = Offset(leftHandX + 2f, leftHandY - h * 0.065f),
    strokeWidth = w * 0.025f,
    cap = StrokeCap.Round,
  )

  // RIGHT ARM (Holding smartphone with olive emblem)
  val rightShoulderX = cx + w * 0.32f + depthSin * (w * 0.05f)
  val rightShoulderY = cy + h * 0.02f
  val rightHandX = rightShoulderX + w * 0.06f
  val rightHandY = rightShoulderY + h * 0.08f - armSwing

  val rightArmPath = Path().apply {
    moveTo(rightShoulderX, rightShoulderY)
    quadraticTo(
      rightShoulderX + w * 0.08f, rightShoulderY + h * 0.05f,
      rightHandX, rightHandY,
    )
  }
  drawPath(path = rightArmPath, color = armColor, style = Stroke(width = armWidth, cap = StrokeCap.Round))

  // Smartphone in right hand
  val phoneW = w * 0.13f
  val phoneH = h * 0.18f
  val phoneX = rightHandX - phoneW * 0.4f
  val phoneY = rightHandY - phoneH * 0.6f

  rotate(degrees = -15f + armSwing, pivot = Offset(rightHandX, rightHandY)) {
    // Phone case (dark army green)
    drawRoundRect(
      color = Color(0xFF2B3A1C),
      topLeft = Offset(phoneX, phoneY),
      size = Size(phoneW, phoneH),
      cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f),
    )
    drawRoundRect(
      color = Color(0xFF1D2813),
      topLeft = Offset(phoneX, phoneY),
      size = Size(phoneW, phoneH),
      cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f),
      style = Stroke(width = 1.5f),
    )

    // Camera lenses module on top-left of phone
    drawCircle(
      color = Color(0xFF161E0E),
      radius = phoneW * 0.18f,
      center = Offset(phoneX + phoneW * 0.3f, phoneY + phoneH * 0.25f),
    )

    // Olive emblem printed on back cover of phone
    drawOval(
      color = Color(0xFFA2BF48),
      topLeft = Offset(phoneX + phoneW * 0.32f, phoneY + phoneH * 0.5f),
      size = Size(phoneW * 0.36f, phoneH * 0.32f),
    )
  }

  // Fingers wrapped around phone
  drawCircle(color = armColor, radius = w * 0.045f, center = Offset(rightHandX, rightHandY))
}

/**
 * Chunky stylish sneakers and articulated walking kinematics.
 * Matches white leather body, olive-green side stripes, and thick rubber soles from reference.
 */
private fun DrawScope.drawLegsAndSneakers(
  cx: Float,
  cy: Float,
  w: Float,
  h: Float,
  isWalking: Boolean,
  walkPhase: Float,
  depthSin: Float,
) {
  val legWidth = w * 0.065f
  val legColor = Color(0xFF86A338)

  // Walking leg swing offsets
  val leftSwing = if (isWalking) sin(walkPhase) * (w * 0.15f) else 0f
  val rightSwing = if (isWalking) -sin(walkPhase) * (w * 0.15f) else 0f

  val leftFootLift = if (isWalking) -kotlin.math.max(0f, cos(walkPhase)) * (h * 0.05f) else 0f
  val rightFootLift = if (isWalking) -kotlin.math.max(0f, -cos(walkPhase)) * (h * 0.05f) else 0f

  val leftHipX = cx - w * 0.16f + depthSin * (w * 0.04f)
  val rightHipX = cx + w * 0.16f + depthSin * (w * 0.04f)
  val hipY = cy + h * 0.32f

  // LEFT LEG & SNEAKER
  val leftAnkleX = leftHipX + leftSwing
  val leftAnkleY = hipY + h * 0.16f + leftFootLift

  drawLine(
    color = legColor,
    start = Offset(leftHipX, hipY),
    end = Offset(leftAnkleX, leftAnkleY),
    strokeWidth = legWidth,
    cap = StrokeCap.Round,
  )
  drawChunkySneaker(leftAnkleX, leftAnkleY, w, h, facingRight = depthSin > 0f)

  // RIGHT LEG & SNEAKER
  val rightAnkleX = rightHipX + rightSwing
  val rightAnkleY = hipY + h * 0.16f + rightFootLift

  drawLine(
    color = legColor,
    start = Offset(rightHipX, hipY),
    end = Offset(rightAnkleX, rightAnkleY),
    strokeWidth = legWidth,
    cap = StrokeCap.Round,
  )
  drawChunkySneaker(rightAnkleX, rightAnkleY, w, h, facingRight = depthSin > 0f)
}

/**
 * Draws one chunky sneaker with white leather, olive stripes, laces, and thick sole.
 */
private fun DrawScope.drawChunkySneaker(
  x: Float,
  y: Float,
  w: Float,
  h: Float,
  facingRight: Boolean,
) {
  val shoeW = w * 0.22f
  val shoeH = h * 0.11f
  val shoeX = if (facingRight) x - shoeW * 0.2f else x - shoeW * 0.5f

  // Thick white sneaker sole
  val solePath = Path().apply {
    addRoundRect(
      androidx.compose.ui.geometry.RoundRect(
        left = shoeX,
        top = y,
        right = shoeX + shoeW,
        bottom = y + shoeH * 0.7f,
        radiusX = 12f,
        radiusY = 12f,
      ),
    )
  }
  drawPath(path = solePath, color = Color(0xFFF3F5ED))
  drawPath(path = solePath, color = Color(0xFFD3D8C8), style = Stroke(width = 1.5f))

  // Olive-green sole tread base
  drawRoundRect(
    color = Color(0xFF556B2F),
    topLeft = Offset(shoeX + 2f, y + shoeH * 0.45f),
    size = Size(shoeW - 4f, shoeH * 0.25f),
    cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f),
  )

  // Upper white sneaker body
  val upperPath = Path().apply {
    moveTo(shoeX + shoeW * 0.1f, y)
    cubicTo(
      shoeX + shoeW * 0.2f, y - shoeH * 0.8f,
      shoeX + shoeW * 0.8f, y - shoeH * 0.6f,
      shoeX + shoeW * 0.95f, y,
    )
    close()
  }
  drawPath(path = upperPath, color = Color(0xFFFFFFFF))
  drawPath(path = upperPath, color = Color(0xFFDDE2D4), style = Stroke(width = 1.5f))

  // Olive-green side racing stripe
  val stripePath = Path().apply {
    moveTo(shoeX + shoeW * 0.35f, y - shoeH * 0.4f)
    quadraticTo(
      shoeX + shoeW * 0.6f, y - shoeH * 0.5f,
      shoeX + shoeW * 0.8f, y - shoeH * 0.15f,
    )
  }
  drawPath(
    path = stripePath,
    color = Color(0xFF6B8738),
    style = Stroke(width = w * 0.028f, cap = StrokeCap.Round),
  )

  // White shoe laces
  drawLine(
    color = Color(0xFFE2E6D8),
    start = Offset(shoeX + shoeW * 0.4f, y - shoeH * 0.55f),
    end = Offset(shoeX + shoeW * 0.6f, y - shoeH * 0.5f),
    strokeWidth = 2.5f,
  )
  drawLine(
    color = Color(0xFFE2E6D8),
    start = Offset(shoeX + shoeW * 0.35f, y - shoeH * 0.35f),
    end = Offset(shoeX + shoeW * 0.55f, y - shoeH * 0.3f),
    strokeWidth = 2.5f,
  )
}
