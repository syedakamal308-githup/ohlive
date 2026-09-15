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
import com.example.ui.theme.DarkOliveAccent
import com.example.ui.theme.DarkOliveBackground

/**
 * Reusable full-screen background displaying the illustrated olive pattern
 * (olives on branches, leaves, blossoms, tiny berries, hearts, and sparkles).
 *
 * Sits behind the entire application UI without intercepting touch events.
 */
@Composable
fun OliveBubbleBackground(
  modifier: Modifier = Modifier,
  backgroundColor: Color = DarkOliveBackground,
  bubbleColor: Color = DarkOliveAccent,
  content: @Composable BoxScope.() -> Unit,
) {
  Box(
    modifier = modifier
      .fillMaxSize()
      .background(backgroundColor),
  ) {
    // Olive wallpaper background pattern
    Image(
      painter = painterResource(id = R.drawable.olive_bg_pattern),
      contentDescription = null,
      modifier = Modifier.fillMaxSize(),
      contentScale = ContentScale.Crop,
    )

    content()
  }
}
