package com.example.companion

import android.content.Context
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Singleton state manager for the persistent Olive 3D Companion.
 * Ensures exactly ONE instance lives across screen navigation (PRD Section 16 & 17).
 */
class OliveCompanionManager private constructor() {

  // Current State Machine state
  var currentState by mutableStateOf(CompanionState.IDLE)
    private set

  // Current facial expression
  var currentExpression by mutableStateOf(OliveExpression.WINK)
    private set

  // Speech bubble state
  var speechBubbleText by mutableStateOf<String?>(null)
    private set

  // Walking progress across screen: 0.0f (left) to 1.0f (right)
  var walkProgress by mutableFloatStateOf(0f)
    private set

  // Direction: 1f = walking right, -1f = walking left, 0f = facing front
  var facingDirection by mutableFloatStateOf(0f)
    private set

  // Character 3D rotation angles
  var rotationYaw by mutableFloatStateOf(0f)
    private set
  var rotationPitch by mutableFloatStateOf(0f)
    private set
  var rotationRoll by mutableFloatStateOf(0f)
    private set

  // Jump animation offset (Y-axis bounce)
  var jumpOffset by mutableFloatStateOf(0f)
    private set

  // Leg walk oscillation phase (radians for procedural leg walking)
  var walkCyclePhase by mutableFloatStateOf(0f)
    private set

  // Settings
  var settings by mutableStateOf(CompanionSettings())
    private set

  // Timestamp of last detected user interaction
  private var lastInteractionTimeMillis by mutableLongStateOf(SystemClock.uptimeMillis())

  // AI Chat modal visibility
  var isAiChatOpen by mutableStateOf(false)
    private set

  private var coroutineScope = CoroutineScope(Dispatchers.Main + Job())
  private var tickerJob: Job? = null
  private var walkingJob: Job? = null
  private var speechJob: Job? = null
  private var returnReactionJob: Job? = null

  init {
    startTicker()
  }

  companion object {
    @Volatile
    private var instance: OliveCompanionManager? = null

    fun getInstance(): OliveCompanionManager {
      return instance ?: synchronized(this) {
        instance ?: OliveCompanionManager().also { instance = it }
      }
    }
  }

  fun updateSettings(newSettings: CompanionSettings) {
    settings = newSettings
    if (!settings.isEnabled) {
      speechBubbleText = null
    }
  }

  /**
   * Resets inactivity timer on any user touch, scroll, keyboard input, or navigation.
   * PRD Section 7 & 11: Inactivity Detection & User Returns.
   */
  fun recordUserActivity() {
    lastInteractionTimeMillis = SystemClock.uptimeMillis()

    // If Olive was in a sad / lonely / walking / waiting state, transition to SURPRISED -> HAPPY -> IDLE
    if (currentState == CompanionState.SAD ||
      currentState == CompanionState.SAD_WALKING ||
      currentState == CompanionState.WAITING
    ) {
      triggerUserReturnReaction()
    } else if (currentState == CompanionState.IDLE) {
      currentState = CompanionState.ACTIVE
      currentExpression = OliveExpression.HAPPY
    }
  }

  /**
   * Single tap handler (PRD Section 4): Opens the floating OLIVE AI CHAT interface.
   */
  fun onSingleTap() {
    recordUserActivity()
    currentState = CompanionState.AI_CHAT
    currentExpression = OliveExpression.HAPPY
    isAiChatOpen = true
  }

  fun closeAiChat() {
    isAiChatOpen = false
    recordUserActivity()
    currentState = CompanionState.IDLE
    currentExpression = OliveExpression.WINK
  }

  /**
   * Double tap handler (PRD Section 5 & 6):
   * Triggers companion special reaction (spin jump/wave) and activates Follow Mode.
   */
  fun onDoubleTap() {
    recordUserActivity()
    settings = settings.copy(isFollowModeEnabled = !settings.isFollowModeEnabled)
    currentState = CompanionState.FOLLOWING
    currentExpression = OliveExpression.LAUGHING

    showSpeechBubble("Yay! You noticed me! ✨", durationMillis = 3500)

    // Trigger celebration jump and spin animation
    coroutineScope.launch {
      for (frame in 0..20) {
        val progress = frame / 20f
        jumpOffset = -kotlin.math.sin(progress * Math.PI.toFloat()) * 30f
        rotationYaw = progress * 360f
        delay(16)
      }
      jumpOffset = 0f
      rotationYaw = 0f
      delay(1500)
      if (currentState == CompanionState.FOLLOWING && !isAiChatOpen) {
        currentState = CompanionState.IDLE
        currentExpression = OliveExpression.HAPPY
      }
    }
  }

  /**
   * Handles user returning while Olive was sad/walking (PRD Section 11):
   * SAD -> Surprised -> Happy ("Oh! You're back! 🥹") -> Return to IDLE at left.
   */
  private fun triggerUserReturnReaction() {
    returnReactionJob?.cancel()
    walkingJob?.cancel()

    returnReactionJob = coroutineScope.launch {
      // 1. Surprised gasp
      currentState = CompanionState.HAPPY
      currentExpression = OliveExpression.SURPRISED
      facingDirection = 0f
      rotationPitch = 0f
      rotationYaw = 0f

      // Small surprised hop
      jumpOffset = -12f
      delay(120)
      jumpOffset = 0f
      delay(200)

      // 2. Happy delight
      currentExpression = OliveExpression.LAUGHING
      showSpeechBubble("Oh! You're back! 🥹", durationMillis = 4000)

      // Happy wave / jump sequence
      for (step in 0..2) {
        jumpOffset = -18f
        rotationRoll = if (step % 2 == 0) -8f else 8f
        delay(160)
        jumpOffset = 0f
        rotationRoll = 0f
        delay(160)
      }

      // Smoothly return walk progress to left corner (0f)
      val startProgress = walkProgress
      val steps = 30
      for (i in 1..steps) {
        walkProgress = startProgress * (1f - (i.toFloat() / steps))
        walkCyclePhase += 0.25f
        delay(20)
      }
      walkProgress = 0f
      facingDirection = 0f
      rotationYaw = 0f
      rotationPitch = 0f
      rotationRoll = 0f

      delay(1000)
      currentState = CompanionState.IDLE
      currentExpression = OliveExpression.WINK
    }
  }

  /**
   * Main ticker tracking inactivity and periodic subtle idle animations.
   */
  private fun startTicker() {
    tickerJob?.cancel()
    tickerJob = coroutineScope.launch {
      var idleCycleCount = 0

      while (isActive) {
        delay(250)
        if (!settings.isEnabled) continue

        val elapsedMillis = SystemClock.uptimeMillis() - lastInteractionTimeMillis
        val thresholdMillis = settings.inactivityThresholdSeconds * 1000L

        when (currentState) {
          CompanionState.ACTIVE -> {
            if (elapsedMillis >= 1500L) {
              currentState = CompanionState.IDLE
              currentExpression = OliveExpression.WINK
            }
          }

          CompanionState.IDLE -> {
            // Subtle periodic idle behaviors (blinking, looking around, tiny tilt)
            idleCycleCount++
            if (settings.areAnimationsEnabled && idleCycleCount % 16 == 0) {
              performRandomIdleAction()
            }

            // Check if inactivity exceeded threshold (PRD Section 8)
            if (elapsedMillis >= thresholdMillis && !isAiChatOpen) {
              triggerSadWalkingSequence()
            }
          }

          CompanionState.FOLLOWING -> {
            if (elapsedMillis >= thresholdMillis + 2000L && !isAiChatOpen) {
              triggerSadWalkingSequence()
            }
          }

          CompanionState.WAITING -> {
            // PRD Section 12: Do NOT repeatedly restart the sad animation.
            // Stay waiting quietly on the right until the user returns.
          }

          else -> {}
        }
      }
    }
  }

  /**
   * Triggers the Sad State and Left-to-Right Walking Behavior (PRD Section 8, 9, 10).
   */
  private fun triggerSadWalkingSequence() {
    if (walkingJob?.isActive == true) return

    walkingJob = coroutineScope.launch {
      // 1. Transition to SAD
      currentState = CompanionState.SAD
      currentExpression = OliveExpression.SAD
      rotationPitch = 12f // Droop head forward
      delay(800)

      // 2. Start walking LEFT -> RIGHT
      currentState = CompanionState.SAD_WALKING
      facingDirection = 1f // Face right
      rotationYaw = 75f   // Turn body toward right

      // Walk slowly and cutely across lower portion of screen (approx 5 seconds)
      val totalSteps = 200
      for (step in 1..totalSteps) {
        if (!isActive || currentState != CompanionState.SAD_WALKING) break
        walkProgress = step.toFloat() / totalSteps
        walkCyclePhase += 0.35f
        // Gentle vertical waddle in sync with walk cycle
        jumpOffset = -kotlin.math.abs(kotlin.math.sin(walkCyclePhase)) * 4f
        rotationRoll = kotlin.math.sin(walkCyclePhase) * 5f
        delay(25)
      }

      if (currentState == CompanionState.SAD_WALKING) {
        // Reached right boundary (PRD Section 10 & 12)
        jumpOffset = 0f
        rotationRoll = 0f
        // Turn back slightly toward user
        rotationYaw = 35f
        currentState = CompanionState.WAITING
        showSpeechBubble("I miss you... 🥺", durationMillis = 3000)
      }
    }
  }

  /**
   * Random subtle idle actions: wink, looking left/right, happy bob (PRD Section 18).
   */
  private fun performRandomIdleAction() {
    coroutineScope.launch {
      when ((0..3).random()) {
        0 -> {
          // Blink / wink
          currentExpression = OliveExpression.WINK
          delay(400)
          currentExpression = OliveExpression.HAPPY
        }
        1 -> {
          // Look slightly to the right
          rotationYaw = 25f
          delay(800)
          rotationYaw = 0f
        }
        2 -> {
          // Cute tiny stretch/bob
          jumpOffset = -6f
          delay(200)
          jumpOffset = 0f
        }
        3 -> {
          currentExpression = OliveExpression.LAUGHING
          delay(600)
          currentExpression = OliveExpression.HAPPY
        }
      }
    }
  }

  fun showSpeechBubble(text: String, durationMillis: Long = 3000L) {
    speechJob?.cancel()
    speechBubbleText = text
    speechJob = coroutineScope.launch {
      delay(durationMillis)
      if (speechBubbleText == text) {
        speechBubbleText = null
      }
    }
  }
}
