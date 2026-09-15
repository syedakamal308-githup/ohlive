package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Required OLIVE Dark Theme Tokens
val DarkOliveBackground = Color(0xFF17210F)         // Full-screen background (#17210F)
val DarkOliveSecondary = Color(0xFF243218)          // Secondary Dark Olive / Cards (#243218)
val DarkOliveAccent = Color(0xFF556B2F)             // Olive Accent / Primary buttons (#556B2F)
val DarkOlivePrimary = Color(0xFF8FAF45)            // Primary (#8FAF45)
val DarkOliveOnPrimary = Color(0xFF17210F)          // onPrimary (#17210F)
val DarkOliveText = Color(0xFFF1F4E8)               // Light text / onBackground / onSurface (#F1F4E8)
val DarkOliveSurface = Color(0xFF1D2814)            // Surface (#1D2814)
val DarkOliveSurfaceVariant = Color(0xFF2A381D)      // Input fields / SurfaceVariant (#2A381D)
val DarkOliveTextSecondary = Color(0xFFD5DEC5)      // onSurfaceVariant / subtitle text (#D5DEC5)
val DarkOliveBubbleO = Color(0xFF556B2F)            // "o" letter bubbles (#556B2F)
val DarkOliveCardBorder = Color(0xFF2F3F22)         // Border between cards and background

// Natural Tones Mappings mapped to OLIVE Dark Theme tokens
val NaturalBackground = DarkOliveBackground
val OliveDarkBubbleO = DarkOliveBubbleO
val NaturalOnBackground = DarkOliveText

val NaturalPrimary = DarkOlivePrimary
val NaturalPrimaryDark = DarkOliveAccent
val NaturalOnPrimary = DarkOliveOnPrimary
val NaturalPrimaryContainer = DarkOliveSecondary
val NaturalOnPrimaryContainer = DarkOliveText
val NaturalPrimaryDeep = DarkOliveBackground

val NaturalSecondary = DarkOliveAccent
val NaturalOnSecondary = DarkOliveText
val NaturalSecondaryContainer = DarkOliveSurfaceVariant
val NaturalOnSecondaryContainer = DarkOliveTextSecondary

val NaturalTertiary = DarkOlivePrimary
val NaturalOnTertiary = DarkOliveOnPrimary
val NaturalTertiaryContainer = DarkOliveSecondary
val NaturalOnTertiaryContainer = DarkOliveText

val NaturalSurface = DarkOliveSurface
val NaturalOnSurface = DarkOliveText
val NaturalSurfaceVariant = DarkOliveSurfaceVariant
val NaturalOnSurfaceVariant = DarkOliveTextSecondary

val NaturalSurfaceContainerLowest = DarkOliveSecondary
val NaturalSurfaceContainerLow = DarkOliveSurface
val NaturalSurfaceContainer = DarkOliveSurfaceVariant
val NaturalSurfaceContainerHigh = DarkOliveSecondary
val NaturalSurfaceContainerHighest = Color(0xFF324222)

val NaturalCardBorder = DarkOliveCardBorder
val NaturalOutline = Color(0xFF435332)
val NaturalOutlineVariant = DarkOliveCardBorder
val NaturalError = Color(0xFFCF6679)
val NaturalOnError = Color(0xFF17210F)

// Navigation
val NaturalBottomNavBg = DarkOliveSecondary
val NaturalBottomNavActivePill = DarkOliveSurfaceVariant
val NaturalBottomNavActiveContent = DarkOlivePrimary
val NaturalBottomNavInactive = DarkOliveTextSecondary
val NaturalBottomNavBorder = DarkOliveCardBorder

// Backward-compatible Olive Aliases pointing to Dark Olive tokens
val OlivePrimary = DarkOlivePrimary
val OliveOnPrimary = DarkOliveOnPrimary
val OlivePrimaryContainer = DarkOliveSecondary
val OliveOnPrimaryContainer = DarkOliveText
val OlivePrimaryFixed = DarkOlivePrimary
val OlivePrimaryFixedDim = DarkOliveAccent
val OliveOnPrimaryFixedVariant = DarkOliveOnPrimary

val OliveSecondary = DarkOliveAccent
val OliveOnSecondary = DarkOliveText
val OliveSecondaryContainer = DarkOliveSurfaceVariant
val OliveOnSecondaryContainer = DarkOliveTextSecondary
val OliveSecondaryFixed = DarkOliveSecondary
val OliveSecondaryFixedDim = DarkOliveSurface
val OliveOnSecondaryFixedVariant = DarkOliveTextSecondary

val OliveTertiary = DarkOlivePrimary
val OliveOnTertiary = DarkOliveOnPrimary
val OliveTertiaryContainer = DarkOliveSecondary
val OliveOnTertiaryContainer = DarkOliveText
val OliveTertiaryFixed = DarkOliveSecondary
val OliveTertiaryFixedDim = DarkOliveSurface

val OliveBackground = DarkOliveBackground
val OliveOnBackground = DarkOliveText
val OliveSurface = DarkOliveSurface
val OliveOnSurface = DarkOliveText
val OliveSurfaceVariant = DarkOliveSurfaceVariant
val OliveOnSurfaceVariant = DarkOliveTextSecondary

val OliveSurfaceContainerLowest = DarkOliveSecondary
val OliveSurfaceContainerLow = DarkOliveSurface
val OliveSurfaceContainer = DarkOliveSurfaceVariant
val OliveSurfaceContainerHigh = DarkOliveSecondary
val OliveSurfaceContainerHighest = Color(0xFF324222)

val OliveOutline = Color(0xFF435332)
val OliveOutlineVariant = DarkOliveCardBorder
val OliveError = NaturalError
val OliveOnError = NaturalOnError

val OliveBottomNavBg = NaturalBottomNavBg
val OliveBottomNavActivePill = NaturalBottomNavActivePill
