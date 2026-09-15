package com.example.data

import com.example.model.LudoBoardCoordinates
import com.example.model.LudoColor
import com.example.model.LudoGameState
import com.example.model.LudoPawn
import com.example.model.LudoPlayMode
import com.example.model.User
import kotlin.random.Random

/**
 * Deterministic, anti-cheat, full classic 4-Player Ludo Game Engine.
 * Follows official Ludo international board rules:
 * - 4 distinct pawns per player
 * - 6 to exit yard to starting square
 * - Consecutive sixes (up to 2, 3rd six passes turn)
 * - Safe spots prevent capture (8 stars/starts on board)
 * - Capturing opponent sends pawn back to yard and awards a bonus turn
 * - Exact finish rule to enter central HOME
 * - Reaching HOME with a pawn awards a bonus turn
 * - First player to get ALL 4 pawns HOME wins
 */
object LudoGameEngine {

  /**
   * Determine whether a pawn can legally move with the given dice roll.
   */
  fun canPawnMove(pawn: LudoPawn, dice: Int): Boolean {
    if (pawn.isHome) return false
    if (pawn.inYard) {
      return dice == 6
    }
    // Exact finish rule: step + dice must not exceed 56
    return (pawn.step + dice) <= 56
  }

  /**
   * Get the list of all pawns of the active player that can legally move.
   */
  fun getLegalPawns(state: LudoGameState, color: LudoColor, dice: Int): List<LudoPawn> {
    val playerPawns = state.pawns[color] ?: return emptyList()
    return playerPawns.filter { canPawnMove(it, dice) }
  }

  /**
   * Perform a dice roll.
   * If consecutive sixes == 3, the third six is penalized and turn passes.
   */
  fun rollDice(state: LudoGameState, fixedRoll: Int? = null): LudoGameState {
    if (state.winner != null || state.hasRolled) return state

    val roll = fixedRoll ?: Random.nextInt(1, 7)
    val isSix = roll == 6
    val consecutiveSixes = if (isSix) state.consecutiveSixes + 1 else 0

    // 3 consecutive sixes rule: Turn cancelled
    if (consecutiveSixes >= 3) {
      val nextTurn = state.currentTurnColor.nextColor(state.activeColors)
      return state.copy(
        diceValue = roll,
        hasRolled = false,
        consecutiveSixes = 0,
        currentTurnColor = nextTurn,
        statusMessage = "Three 6s in a row! Turn forfeited. ${nextTurn.displayName}'s turn.",
        lastCaptureMessage = null,
      )
    }

    val legalPawns = getLegalPawns(state, state.currentTurnColor, roll)

    if (legalPawns.isEmpty()) {
      // No legal moves available -> turn immediately passes to next player
      val nextTurn = state.currentTurnColor.nextColor(state.activeColors)
      return state.copy(
        diceValue = roll,
        hasRolled = false,
        consecutiveSixes = consecutiveSixes,
        currentTurnColor = nextTurn,
        statusMessage = "Rolled a $roll — No valid move! ${nextTurn.displayName}'s turn.",
        lastCaptureMessage = null,
      )
    }

    // Legal moves exist -> wait for player to tap a highlighted pawn
    return state.copy(
      diceValue = roll,
      hasRolled = true,
      consecutiveSixes = consecutiveSixes,
      statusMessage = "Rolled a $roll! Select a highlighted goti to move.",
      lastCaptureMessage = null,
    )
  }

  /**
   * Move the chosen pawn for the current player.
   */
  fun movePawn(state: LudoGameState, color: LudoColor, pawnId: Int): LudoGameState {
    if (state.winner != null) return state
    if (!state.hasRolled) return state
    if (color != state.currentTurnColor) return state

    val playerPawns = state.pawns[color] ?: return state
    val pawn = playerPawns.firstOrNull { it.id == pawnId } ?: return state

    if (!canPawnMove(pawn, state.diceValue)) return state

    // Calculate new step
    val newStep = if (pawn.inYard) {
      0 // Enter starting square on roll of 6
    } else {
      pawn.step + state.diceValue
    }

    val reachedHome = newStep >= 56
    val updatedPawn = pawn.copy(step = newStep)
    val updatedPlayerPawns = playerPawns.map { if (it.id == pawnId) updatedPawn else it }

    val mutablePawnsMap = state.pawns.toMutableMap()
    mutablePawnsMap[color] = updatedPlayerPawns

    // Capture Check (only applies on common track step 0..50)
    var captureOccurred = false
    var capturedColor: LudoColor? = null

    if (newStep in 0..50) {
      val landingTrackIndex = LudoBoardCoordinates.getCommonTrackIndex(color, newStep)
      if (landingTrackIndex != null && !LudoBoardCoordinates.isSafeTrackIndex(landingTrackIndex)) {
        // Check opponent pawns on the same track index
        for (opponentColor in LudoColor.entries) {
          if (opponentColor == color) continue
          val opponentPawns = mutablePawnsMap[opponentColor] ?: continue
          val capturedList = opponentPawns.map { oppPawn ->
            if (oppPawn.step in 0..50) {
              val oppTrackIndex = LudoBoardCoordinates.getCommonTrackIndex(opponentColor, oppPawn.step)
              if (oppTrackIndex == landingTrackIndex) {
                captureOccurred = true
                capturedColor = opponentColor
                oppPawn.copy(step = -1) // Return to yard
              } else {
                oppPawn
              }
            } else {
              oppPawn
            }
          }
          mutablePawnsMap[opponentColor] = capturedList
        }
      }
    }

    // Check Winner condition: All 4 pawns home
    val allHome = updatedPlayerPawns.all { it.isHome }
    if (allHome) {
      return state.copy(
        pawns = mutablePawnsMap,
        winner = color,
        hasRolled = false,
        statusMessage = "🏆 ${color.displayName} Player has won the match!",
        lastCaptureMessage = null,
      )
    }

    // Extra turn bonus rule:
    // 1) Rolled a 6
    // 2) Captured an opponent's pawn
    // 3) Successfully reached HOME
    val getsBonusTurn = (state.diceValue == 6) || captureOccurred || reachedHome

    val captureMsg = if (captureOccurred && capturedColor != null) {
      "${color.displayName} captured ${capturedColor.displayName}'s goti!"
    } else null

    return if (getsBonusTurn) {
      val reason = when {
        state.diceValue == 6 -> "Rolled a 6 — bonus roll!"
        captureOccurred -> "Captured opponent goti — bonus roll!"
        reachedHome -> "Reached HOME — bonus roll!"
        else -> "Bonus roll!"
      }
      state.copy(
        pawns = mutablePawnsMap,
        hasRolled = false,
        statusMessage = "${color.displayName} $reason",
        lastCaptureMessage = captureMsg,
      )
    } else {
      val nextColor = state.currentTurnColor.nextColor(state.activeColors)
      state.copy(
        pawns = mutablePawnsMap,
        hasRolled = false,
        currentTurnColor = nextColor,
        consecutiveSixes = 0,
        statusMessage = "${nextColor.displayName}'s turn. Roll the dice!",
        lastCaptureMessage = captureMsg,
      )
    }
  }

  /**
   * Reset game to initial board state
   */
  fun resetGame(
    roomId: String,
    roomCode: String,
    mode: LudoPlayMode,
    hostUserId: String,
    players: Map<LudoColor, User?>,
    activeColors: Set<LudoColor>,
  ): LudoGameState {
    return LudoGameState(
      roomId = roomId,
      roomCode = roomCode,
      mode = mode,
      hostUserId = hostUserId,
      players = players,
      activeColors = activeColors,
      isStarted = true,
      currentTurnColor = LudoColor.RED,
      diceValue = 1,
      isRolling = false,
      hasRolled = false,
      consecutiveSixes = 0,
      winner = null,
      statusMessage = "Match started! Red player's turn to roll.",
      lastCaptureMessage = null,
    )
  }
}
