package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// =========================================================================
// Raw Static Theme Tokens
// =========================================================================

// Dark Olive Theme Constants (#17210F, #243218, #556B2F, #8FAF45)
val DarkOliveBackgroundStatic = Color(0xFF141D0D)         // Full-screen dark olive background
val DarkOliveSecondaryStatic = Color(0xFF243218)          // Secondary Dark Olive / Cards
val DarkOliveAccentStatic = Color(0xFF556B2F)             // Olive Accent / Primary buttons
val DarkOlivePrimaryStatic = Color(0xFF8FAF45)            // Primary
val DarkOliveOnPrimaryStatic = Color(0xFF141D0D)          // onPrimary
val DarkOliveTextStatic = Color(0xFFF1F4E8)               // Light text / onBackground
val DarkOliveSurfaceStatic = Color(0xFF1B2612)            // Surface
val DarkOliveSurfaceVariantStatic = Color(0xFF2A381D)      // Input fields / SurfaceVariant
val DarkOliveTextSecondaryStatic = Color(0xFFD5DEC5)      // onSurfaceVariant / subtitle text
val DarkOliveBubbleOStatic = Color(0xFF556B2F)            // "o" letter bubbles
val DarkOliveCardBorderStatic = Color(0xFF2F3F22)         // Border between cards and background

// Light Olive Theme Constants (Soft light olive-green palette with readable dark olive text)
val LightOliveBackgroundStatic = Color(0xFFF4F6EE)        // Soft light olive-green background
val LightOliveSecondaryStatic = Color(0xFFE8EFE2)         // Soft light olive cards / containers
val LightOliveAccentStatic = Color(0xFF587724)            // Olive Accent / Primary buttons
val LightOlivePrimaryStatic = Color(0xFF587724)           // Rich dark olive primary
val LightOliveOnPrimaryStatic = Color(0xFFFFFFFF)         // White on primary buttons
val LightOliveTextStatic = Color(0xFF16220E)              // Readable dark olive / near-black text
val LightOliveSurfaceStatic = Color(0xFFE8EFE2)           // Light surface
val LightOliveSurfaceVariantStatic = Color(0xFFDEE6D5)     // Light surface variant
val LightOliveTextSecondaryStatic = Color(0xFF384627)     // Subtitle text in light theme
val LightOliveBubbleOStatic = Color(0xFF7A8E62)           // Light olive bubble decorations
val LightOliveCardBorderStatic = Color(0xFFCAD8BE)        // Delicate olive border

// =========================================================================
// Dynamic Context-Aware Theme Tokens (Updates immediately on theme toggle)
// =========================================================================

val DarkOliveBackground: Color @Composable get() = if (isOliveDark()) DarkOliveBackgroundStatic else LightOliveBackgroundStatic
val DarkOliveSecondary: Color @Composable get() = if (isOliveDark()) DarkOliveSecondaryStatic else LightOliveSecondaryStatic
val DarkOliveAccent: Color @Composable get() = if (isOliveDark()) DarkOliveAccentStatic else LightOliveAccentStatic
val DarkOlivePrimary: Color @Composable get() = if (isOliveDark()) DarkOlivePrimaryStatic else LightOlivePrimaryStatic
val DarkOliveOnPrimary: Color @Composable get() = if (isOliveDark()) DarkOliveOnPrimaryStatic else LightOliveOnPrimaryStatic
val DarkOliveText: Color @Composable get() = if (isOliveDark()) DarkOliveTextStatic else LightOliveTextStatic
val DarkOliveSurface: Color @Composable get() = if (isOliveDark()) DarkOliveSurfaceStatic else LightOliveSurfaceStatic
val DarkOliveSurfaceVariant: Color @Composable get() = if (isOliveDark()) DarkOliveSurfaceVariantStatic else LightOliveSurfaceVariantStatic
val DarkOliveTextSecondary: Color @Composable get() = if (isOliveDark()) DarkOliveTextSecondaryStatic else LightOliveTextSecondaryStatic
val DarkOliveBubbleO: Color @Composable get() = if (isOliveDark()) DarkOliveBubbleOStatic else LightOliveBubbleOStatic
val DarkOliveCardBorder: Color @Composable get() = if (isOliveDark()) DarkOliveCardBorderStatic else LightOliveCardBorderStatic

// Natural Tones Mappings mapped to active theme tokens
val NaturalBackground: Color @Composable get() = DarkOliveBackground
val OliveDarkBubbleO: Color @Composable get() = DarkOliveBubbleO
val NaturalOnBackground: Color @Composable get() = DarkOliveText

val NaturalPrimary: Color @Composable get() = DarkOlivePrimary
val NaturalPrimaryDark: Color @Composable get() = DarkOliveAccent
val NaturalOnPrimary: Color @Composable get() = DarkOliveOnPrimary
val NaturalPrimaryContainer: Color @Composable get() = if (isOliveDark()) DarkOliveSecondaryStatic else Color(0xFFDFECC6)
val NaturalOnPrimaryContainer: Color @Composable get() = if (isOliveDark()) DarkOliveTextStatic else Color(0xFF162309)
val NaturalPrimaryDeep: Color @Composable get() = DarkOliveBackground

val NaturalSecondary: Color @Composable get() = DarkOliveAccent
val NaturalOnSecondary: Color @Composable get() = DarkOliveText
val NaturalSecondaryContainer: Color @Composable get() = if (isOliveDark()) DarkOliveSurfaceVariantStatic else Color(0xFFE4EDE0)
val NaturalOnSecondaryContainer: Color @Composable get() = if (isOliveDark()) DarkOliveTextSecondaryStatic else Color(0xFF202E15)

val NaturalTertiary: Color @Composable get() = DarkOlivePrimary
val NaturalOnTertiary: Color @Composable get() = DarkOliveOnPrimary
val NaturalTertiaryContainer: Color @Composable get() = if (isOliveDark()) DarkOliveSecondaryStatic else Color(0xFFD3E4BE)
val NaturalOnTertiaryContainer: Color @Composable get() = if (isOliveDark()) DarkOliveTextStatic else Color(0xFF131F07)

val NaturalSurface: Color @Composable get() = DarkOliveSurface
val NaturalOnSurface: Color @Composable get() = DarkOliveText
val NaturalSurfaceVariant: Color @Composable get() = DarkOliveSurfaceVariant
val NaturalOnSurfaceVariant: Color @Composable get() = DarkOliveTextSecondary

val NaturalSurfaceContainerLowest: Color @Composable get() = DarkOliveSecondary
val NaturalSurfaceContainerLow: Color @Composable get() = DarkOliveSurface
val NaturalSurfaceContainer: Color @Composable get() = DarkOliveSurfaceVariant
val NaturalSurfaceContainerHigh: Color @Composable get() = DarkOliveSecondary
val NaturalSurfaceContainerHighest: Color @Composable get() = if (isOliveDark()) Color(0xFF324222) else Color(0xFFD5DFCE)

val NaturalCardBorder: Color @Composable get() = DarkOliveCardBorder
val NaturalOutline: Color @Composable get() = if (isOliveDark()) Color(0xFF435332) else Color(0xFF7A8E62)
val NaturalOutlineVariant: Color @Composable get() = DarkOliveCardBorder
val NaturalError = Color(0xFFCF6679)
val NaturalOnError = Color(0xFF17210F)

// Navigation
val NaturalBottomNavBg: Color @Composable get() = DarkOliveSecondary
val NaturalBottomNavActivePill: Color @Composable get() = if (isOliveDark()) DarkOliveSurfaceVariantStatic else Color(0xFFDFECC6)
val NaturalBottomNavActiveContent: Color @Composable get() = DarkOlivePrimary
val NaturalBottomNavInactive: Color @Composable get() = DarkOliveTextSecondary
val NaturalBottomNavBorder: Color @Composable get() = DarkOliveCardBorder

// Backward-compatible Olive Aliases pointing to active theme tokens
val OlivePrimary: Color @Composable get() = DarkOlivePrimary
val OliveOnPrimary: Color @Composable get() = DarkOliveOnPrimary
val OlivePrimaryContainer: Color @Composable get() = NaturalPrimaryContainer
val OliveOnPrimaryContainer: Color @Composable get() = NaturalOnPrimaryContainer
val OlivePrimaryFixed: Color @Composable get() = DarkOlivePrimary
val OlivePrimaryFixedDim: Color @Composable get() = DarkOliveAccent
val OliveOnPrimaryFixedVariant: Color @Composable get() = DarkOliveOnPrimary

val OliveSecondary: Color @Composable get() = DarkOliveAccent
val OliveOnSecondary: Color @Composable get() = DarkOliveText
val OliveSecondaryContainer: Color @Composable get() = NaturalSecondaryContainer
val OliveOnSecondaryContainer: Color @Composable get() = NaturalOnSecondaryContainer
val OliveSecondaryFixed: Color @Composable get() = DarkOliveSecondary
val OliveSecondaryFixedDim: Color @Composable get() = DarkOliveSurface
val OliveOnSecondaryFixedVariant: Color @Composable get() = DarkOliveTextSecondary

val OliveTertiary: Color @Composable get() = DarkOlivePrimary
val OliveOnTertiary: Color @Composable get() = DarkOliveOnPrimary
val OliveTertiaryContainer: Color @Composable get() = NaturalTertiaryContainer
val OliveOnTertiaryContainer: Color @Composable get() = NaturalOnTertiaryContainer
val OliveTertiaryFixed: Color @Composable get() = DarkOliveSecondary
val OliveTertiaryFixedDim: Color @Composable get() = DarkOliveSurface

val OliveBackground: Color @Composable get() = DarkOliveBackground
val OliveOnBackground: Color @Composable get() = DarkOliveText
val OliveSurface: Color @Composable get() = DarkOliveSurface
val OliveOnSurface: Color @Composable get() = DarkOliveText
val OliveSurfaceVariant: Color @Composable get() = DarkOliveSurfaceVariant
val OliveOnSurfaceVariant: Color @Composable get() = DarkOliveTextSecondary

val OliveSurfaceContainerLowest: Color @Composable get() = DarkOliveSecondary
val OliveSurfaceContainerLow: Color @Composable get() = DarkOliveSurface
val OliveSurfaceContainer: Color @Composable get() = DarkOliveSurfaceVariant
val OliveSurfaceContainerHigh: Color @Composable get() = DarkOliveSecondary
val OliveSurfaceContainerHighest: Color @Composable get() = if (isOliveDark()) Color(0xFF324222) else Color(0xFFD5DFCE)

val OliveOutline: Color @Composable get() = if (isOliveDark()) Color(0xFF435332) else Color(0xFF7A8E62)
val OliveOutlineVariant: Color @Composable get() = DarkOliveCardBorder
val OliveError = NaturalError
val OliveOnError = NaturalOnError

val OliveBottomNavBg: Color @Composable get() = NaturalBottomNavBg
val OliveBottomNavActivePill: Color @Composable get() = NaturalBottomNavActivePill

