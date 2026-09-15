package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Single global OLIVE dark ColorScheme.
 *
 * Requirements:
 * - primary = #8FAF45
 * - onPrimary = #17210F
 * - background = #17210F
 * - onBackground = #F1F4E8
 * - surface = #1D2814
 * - onSurface = #F1F4E8
 * - surfaceVariant = #2A381D
 * - onSurfaceVariant = #D5DEC5
 */
val OliveDarkColorScheme: ColorScheme = darkColorScheme(
  primary = Color(0xFF8FAF45),
  onPrimary = Color(0xFF17210F),
  primaryContainer = Color(0xFF243218),
  onPrimaryContainer = Color(0xFFF1F4E8),
  secondary = Color(0xFF556B2F),
  onSecondary = Color(0xFFF1F4E8),
  secondaryContainer = Color(0xFF2A381D),
  onSecondaryContainer = Color(0xFFD5DEC5),
  tertiary = Color(0xFF8FAF45),
  onTertiary = Color(0xFF17210F),
  tertiaryContainer = Color(0xFF243218),
  onTertiaryContainer = Color(0xFFF1F4E8),
  background = Color(0xFF17210F),
  onBackground = Color(0xFFF1F4E8),
  surface = Color(0xFF1D2814),
  onSurface = Color(0xFFF1F4E8),
  surfaceVariant = Color(0xFF2A381D),
  onSurfaceVariant = Color(0xFFD5DEC5),
  outline = Color(0xFF435332),
  outlineVariant = Color(0xFF2F3F22),
  error = Color(0xFFCF6679),
  onError = Color(0xFF17210F),
)

@Composable
fun OLIVETheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = OliveDarkColorScheme,
    typography = Typography,
    content = content,
  )
}

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  // Always use the unified OliveDarkColorScheme across the entire application
  OLIVETheme(content = content)
}
