package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalIsDarkTheme = staticCompositionLocalOf { true }

@Composable
fun isOliveDark(): Boolean = LocalIsDarkTheme.current

/**
 * Authoritative OLIVE Dark ColorScheme:
 * Deep olive-green and charcoal backgrounds with readable light text.
 */
val OliveDarkColorScheme: ColorScheme = darkColorScheme(
  primary = Color(0xFF8FAF45),
  onPrimary = Color(0xFF141D0D),
  primaryContainer = Color(0xFF243218),
  onPrimaryContainer = Color(0xFFF1F4E8),
  secondary = Color(0xFF6E8B3D),
  onSecondary = Color(0xFF141D0D),
  secondaryContainer = Color(0xFF2A381D),
  onSecondaryContainer = Color(0xFFD5DEC5),
  tertiary = Color(0xFF8FAF45),
  onTertiary = Color(0xFF141D0D),
  tertiaryContainer = Color(0xFF243218),
  onTertiaryContainer = Color(0xFFF1F4E8),
  background = Color(0xFF141D0D),
  onBackground = Color(0xFFF1F4E8),
  surface = Color(0xFF1B2612),
  onSurface = Color(0xFFF1F4E8),
  surfaceVariant = Color(0xFF243218),
  onSurfaceVariant = Color(0xFFD0DCBE),
  outline = Color(0xFF556B2F),
  outlineVariant = Color(0xFF334321),
  error = Color(0xFFCF6679),
  onError = Color(0xFF141D0D),
)

/**
 * Authoritative OLIVE Light ColorScheme:
 * Soft light olive-green color palette with readable dark olive / near-black text.
 * No stark white patches, uses soft natural olive tints.
 */
val OliveLightColorScheme: ColorScheme = lightColorScheme(
  primary = Color(0xFF587724),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFDFECC6),
  onPrimaryContainer = Color(0xFF162309),
  secondary = Color(0xFF668822),
  onSecondary = Color(0xFFFFFFFF),
  secondaryContainer = Color(0xFFE4EDE0),
  onSecondaryContainer = Color(0xFF202E15),
  tertiary = Color(0xFF4C661D),
  onTertiary = Color(0xFFFFFFFF),
  tertiaryContainer = Color(0xFFD3E4BE),
  onTertiaryContainer = Color(0xFF131F07),
  background = Color(0xFFF4F6EE),
  onBackground = Color(0xFF16220E),
  surface = Color(0xFFE8EFE2),
  onSurface = Color(0xFF16220E),
  surfaceVariant = Color(0xFFDEE6D5),
  onSurfaceVariant = Color(0xFF384627),
  outline = Color(0xFF7A8E62),
  outlineVariant = Color(0xFFBFCEAC),
  error = Color(0xFFBA1A1A),
  onError = Color(0xFFFFFFFF),
)

@Composable
fun OLIVETheme(
  darkTheme: Boolean = isOliveDark(),
  content: @Composable () -> Unit,
) {
  MyApplicationTheme(darkTheme = darkTheme, content = content)
}

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) OliveDarkColorScheme else OliveLightColorScheme
  CompositionLocalProvider(
    LocalIsDarkTheme provides darkTheme
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      content = content,
    )
  }
}

/**
 * OLIVE Glassmorphism design system tokens for light & dark themes.
 * Replaces white panels and patches with soft translucent olive glass.
 */
object OliveGlass {
  // Translucent light olive glassmorphism
  val LightBackground = Color(0xCCEEF4E8) // Soft translucent light olive (80% opacity)
  val LightBorder = Color(0x55587724)     // Delicate olive-green border
  val LightShadow = Color(0x2633451A)     // Soft subtle shadow

  // Translucent dark olive glassmorphism
  val DarkBackground = Color(0xD9243218)  // Soft translucent dark olive (85% opacity)
  val DarkBorder = Color(0x668FAF45)      // Delicate olive-green border
  val DarkShadow = Color(0x4D0D1409)      // Soft shadow
}

@Composable
fun oliveGlassBackground(): Color = if (isOliveDark()) OliveGlass.DarkBackground else OliveGlass.LightBackground

@Composable
fun oliveGlassBorder(): Color = if (isOliveDark()) OliveGlass.DarkBorder else OliveGlass.LightBorder

@Composable
fun oliveGlassShadow(): Color = if (isOliveDark()) OliveGlass.DarkShadow else OliveGlass.LightShadow

@Composable
fun oliveCardBackground(): Color = if (isOliveDark()) Color(0xFF243218) else Color(0xFFE8EFE2)

@Composable
fun oliveCardBorder(): Color = if (isOliveDark()) Color(0xFF2F3F22) else Color(0xFFCAD8BE)

@Composable
fun oliveDialogBackground(): Color = if (isOliveDark()) Color(0xFF1E2B15) else Color(0xFFF1F5EB)

