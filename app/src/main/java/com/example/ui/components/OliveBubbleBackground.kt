package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.ui.theme.DarkOliveAccentStatic
import com.example.ui.theme.DarkOliveBackgroundStatic
import com.example.ui.theme.LightOliveAccentStatic
import com.example.ui.theme.LightOliveBackgroundStatic
import com.example.ui.theme.isOliveDark

/**
 * Reusable full-screen background displaying the illustrated olive pattern
 * (olives on branches, leaves, blossoms, tiny berries, hearts, and sparkles).
 *
 * Sits behind the entire application UI without intercepting touch events.
 * Seamlessly adapts to both Light and Dark olive themes.
 */
@Composable
fun OliveBubbleBackground(
  modifier: Modifier = Modifier,
  backgroundColor: Color = if (isOliveDark()) DarkOliveBackgroundStatic else LightOliveBackgroundStatic,
  bubbleColor: Color = if (isOliveDark()) DarkOliveAccentStatic else LightOliveAccentStatic,
  content: @Composable BoxScope.() -> Unit,
) {
  val isDark = isOliveDark()
  val effectiveBg = if (isDark) DarkOliveBackgroundStatic else LightOliveBackgroundStatic

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(effectiveBg),
  ) {
    // Olive wallpaper background pattern:
    // In Dark Mode: Deep olive rich atmospheric contrast
    // In Light Mode: Delicate soft watermark over light olive background (#F4F6EE)
    Image(
      painter = painterResource(id = R.drawable.olive_bg_pattern),
      contentDescription = null,
      alpha = if (isDark) 0.85f else 0.15f,
      modifier = Modifier.fillMaxSize(),
      contentScale = ContentScale.Crop,
    )

    // Gentle floating decorative bubbles in matching theme color
    DecorativeBackgroundBubbles(modifier = Modifier.fillMaxSize())

    content()
  }
}

