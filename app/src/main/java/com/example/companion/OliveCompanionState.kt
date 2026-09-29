package com.example.companion

/**
 * State machine states for the Olive 3D Companion.
 * As defined in PRD Section 13.
 */
enum class CompanionState {
  ACTIVE,       // User is actively interacting with the app
  IDLE,         // User is still, Olive performs subtle idle breathing/blinking
  AI_CHAT,      // Single-tap triggered: AI chat panel is open
  FOLLOWING,    // Double-tap triggered: Follow mode active (attentive to user)
  SAD,          // 3 seconds of inactivity: Olive droops and prepares to walk
  SAD_WALKING,  // Olive walks from LEFT -> RIGHT across the bottom of the screen
  HAPPY,        // User returns: Surprised & happy jump/wave reaction
  WAITING,      // Reached the right side after sad walking; stays calm without looping
}

/**
 * Facial expressions matching the reference character sheet:
 * Happy, Wink, Surprised, Sad, Angry, Laughing
 */
enum class OliveExpression {
  HAPPY,
  WINK,
  SURPRISED,
  SAD,
  ANGRY,
  LAUGHING,
}

/**
 * Companion user preferences and accessibility settings.
 */
data class CompanionSettings(
  val isEnabled: Boolean = true,
  val areAnimationsEnabled: Boolean = true,
  val inactivityThresholdSeconds: Int = 3, // Configurable threshold (PRD: default 3s)
  val isFollowModeEnabled: Boolean = false,
)
