package com.example.companion

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Overlay container for the Olive 3D Companion.
 * - Positioned at Bottom-Left corner by default (PRD Section 2)
 * - Moves across screen when in SAD_WALKING state (PRD Section 9 & 10)
 * - Isolated hitbox: Only the character bounds capture touches, all transparent areas
 *   allow full interaction with the underlying app screens (PRD Section 14).
 * - Single Tap: Opens Olive AI Chat (PRD Section 4)
 * - Double Tap: Triggers Companion reaction & Follow Mode (PRD Section 5 & 6)
 */
@Composable
fun OliveCompanionOverlay(
  manager: OliveCompanionManager = OliveCompanionManager.getInstance(),
  onOpenAiStudio: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  if (!manager.settings.isEnabled) return

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val screenWidth = maxWidth
    // Reduced character size by ~20% (from 77.dp to 62.dp) for optimal proportions and zero UI obstruction
    val characterSize = 62.dp

    // Calculate dynamic X position: Left default (16.dp), or walking towards Right side
    val minX = 16.dp
    val maxX = (screenWidth - characterSize - 16.dp).coerceAtLeast(minX)
    val currentX = minX + (maxX - minX) * manager.walkProgress

    // Y position: ~84.dp above bottom edge (resting comfortably above bottom navigation bar)
    val bottomOffset = 84.dp

    Box(
      modifier = Modifier
        .align(Alignment.BottomStart)
        .offset(x = currentX, y = -bottomOffset),
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Speech Bubble (Temporary reaction messages)
        AnimatedVisibility(
          visible = manager.speechBubbleText != null,
          enter = fadeIn() + scaleIn(),
          exit = fadeOut() + scaleOut(),
        ) {
          manager.speechBubbleText?.let { text ->
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = Color(0xF21C2612), // Dark olive translucent glass
              border = BorderStroke(1.dp, Color(0x668BA742)),
              shadowElevation = 8.dp,
              modifier = Modifier
                .padding(bottom = 6.dp)
                .widthIn(max = 180.dp)
                .shadow(8.dp, RoundedCornerShape(14.dp), spotColor = Color(0xFF10170A))
                .testTag("companion_speech_bubble"),
            ) {
              Text(
                text = text,
                color = Color(0xFFF1F4E8),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }
          }
        }

        // 3D Olive Character Touch Hitbox
        Box(
          modifier = Modifier
            .size(characterSize)
            .testTag("olive_3d_companion")
            .pointerInput(Unit) {
              detectTapGestures(
                onTap = {
                  manager.onSingleTap()
                },
                onDoubleTap = {
                  manager.onDoubleTap()
                },
              )
            },
        ) {
          Olive3DView(
            manager = manager,
            modifier = Modifier.fillMaxSize(),
          )
        }
      }
    }
  }

  // Floating AI Chat Dialog
  if (manager.isAiChatOpen) {
    OliveAiChatDialog(
      onDismiss = { manager.closeAiChat() },
      onOpenAiStudio = onOpenAiStudio,
    )
  }
}
