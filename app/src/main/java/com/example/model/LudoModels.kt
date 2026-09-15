package com.example.model

import androidx.compose.ui.graphics.Color

/**
 * Four classic Ludo player colors in standard clockwise order:
 * RED (Top-Left) -> GREEN (Top-Right) -> YELLOW (Bottom-Right) -> BLUE (Bottom-Left)
 */
enum class LudoColor(
  val displayName: String,
  val primaryColor: Color,
  val darkColor: Color,
  val lightColor: Color,
  val startTrackIndex: Int, // Index in the 52-cell outer track
  val emoji: String,
) {
  RED(
    displayName = "Red",
    primaryColor = Color(0xFFD32F2F),
    darkColor = Color(0xFF9A0007),
    lightColor = Color(0xFFFFCDD2),
    startTrackIndex = 0, // Cell (6, 1)
    emoji = "🔴",
  ),
  GREEN(
    displayName = "Green",
    primaryColor = Color(0xFF2E7D32),
    darkColor = Color(0xFF005005),
    lightColor = Color(0xFFC8E6C9),
    startTrackIndex = 13, // Cell (1, 8)
    emoji = "🟢",
  ),
  YELLOW(
    displayName = "Yellow",
    primaryColor = Color(0xFFF9A825),
    darkColor = Color(0xFFC17900),
    lightColor = Color(0xFFFFF9C4),
    startTrackIndex = 26, // Cell (8, 13)
    emoji = "🟡",
  ),
  BLUE(
    displayName = "Blue",
    primaryColor = Color(0xFF1976D2),
    darkColor = Color(0xFF004BA0),
    lightColor = Color(0xFFBBDEFB),
    startTrackIndex = 39, // Cell (13, 6)
    emoji = "🔵",
  );

  fun nextColor(activeColors: Set<LudoColor>): LudoColor {
    val all = entries
    var idx = (ordinal + 1) % all.size
    while (!activeColors.contains(all[idx])) {
      idx = (idx + 1) % all.size
    }
    return all[idx]
  }
}

/**
 * Each player has exactly 4 gotiyan (pawns)
 * step = -1 : inside starting yard
 * step = 0..50 : on common 52-cell track
 * step = 51..55 : on colored personal home lane
 * step = 56 : reached HOME final destination
 */
data class LudoPawn(
  val id: Int, // 0, 1, 2, 3
  val color: LudoColor,
  val step: Int = -1,
) {
  val inYard: Boolean get() = step == -1
  val isHome: Boolean get() = step >= 56
  val isActive: Boolean get() = step in 0..55
}

/**
 * Mode of game: Online room with 6-digit code or local pass-and-play
 */
enum class LudoPlayMode {
  ONLINE_ROOM,
  LOCAL_PASS_AND_PLAY,
}

/**
 * Complete synchronized game state for 4-player Ludo
 */
data class LudoGameState(
  val roomId: String = "local_ludo",
  val roomCode: String = "123456",
  val mode: LudoPlayMode = LudoPlayMode.LOCAL_PASS_AND_PLAY,
  val hostUserId: String = "",
  val players: Map<LudoColor, User?> = mapOf(
    LudoColor.RED to null,
    LudoColor.GREEN to null,
    LudoColor.YELLOW to null,
    LudoColor.BLUE to null,
  ),
  val activeColors: Set<LudoColor> = setOf(LudoColor.RED, LudoColor.GREEN, LudoColor.YELLOW, LudoColor.BLUE),
  val isStarted: Boolean = false,
  val currentTurnColor: LudoColor = LudoColor.RED,
  val diceValue: Int = 1,
  val isRolling: Boolean = false,
  val hasRolled: Boolean = false, // True once dice rolled and awaiting pawn selection
  val pawns: Map<LudoColor, List<LudoPawn>> = LudoColor.entries.associateWith { color ->
    List(4) { id -> LudoPawn(id = id, color = color, step = -1) }
  },
  val consecutiveSixes: Int = 0,
  val winner: LudoColor? = null,
  val statusMessage: String = "Roll the dice to start!",
  val lastCaptureMessage: String? = null,
  val animatingPawnId: Int? = null,
  val animatingColor: LudoColor? = null,
) {
  fun getPlayer(color: LudoColor): User? = players[color]

  fun getPawnsHomeCount(color: LudoColor): Int =
    pawns[color]?.count { it.isHome } ?: 0
}

/**
 * Grid coordinates for 15x15 board
 */
data class BoardCoord(val row: Int, val col: Int)

object LudoBoardCoordinates {
  // 52 common outer track cells mapped to (row, col) on 15x15 board
  val commonTrack: List<BoardCoord> = listOf(
    // 0..4 (Left arm top row, moving right)
    BoardCoord(6, 1), // 0: Red Start [SAFE ★]
    BoardCoord(6, 2), // 1
    BoardCoord(6, 3), // 2
    BoardCoord(6, 4), // 3
    BoardCoord(6, 5), // 4
    // 5..10 (Top arm left col, moving up)
    BoardCoord(5, 6), // 5
    BoardCoord(4, 6), // 6
    BoardCoord(3, 6), // 7
    BoardCoord(2, 6), // 8: Star Spot [SAFE ★]
    BoardCoord(1, 6), // 9
    BoardCoord(0, 6), // 10
    // 11..12 (Top arm across)
    BoardCoord(0, 7), // 11
    BoardCoord(0, 8), // 12
    // 13..17 (Top arm right col, moving down)
    BoardCoord(1, 8), // 13: Green Start [SAFE ★]
    BoardCoord(2, 8), // 14
    BoardCoord(3, 8), // 15
    BoardCoord(4, 8), // 16
    BoardCoord(5, 8), // 17
    // 18..23 (Right arm top row, moving right)
    BoardCoord(6, 9), // 18
    BoardCoord(6, 10), // 19
    BoardCoord(6, 11), // 20: Star Spot [SAFE ★]
    BoardCoord(6, 12), // 21
    BoardCoord(6, 13), // 22
    BoardCoord(6, 14), // 23
    // 24..25 (Right arm across)
    BoardCoord(7, 14), // 24
    BoardCoord(8, 14), // 25
    // 26..30 (Right arm bottom row, moving left)
    BoardCoord(8, 13), // 26: Yellow Start [SAFE ★]
    BoardCoord(8, 12), // 27
    BoardCoord(8, 11), // 28
    BoardCoord(8, 10), // 29
    BoardCoord(8, 9), // 30
    // 31..36 (Bottom arm right col, moving down)
    BoardCoord(9, 8), // 31
    BoardCoord(10, 8), // 32
    BoardCoord(11, 8), // 33
    BoardCoord(12, 8), // 34: Star Spot [SAFE ★]
    BoardCoord(13, 8), // 35
    BoardCoord(14, 8), // 36
    // 37..38 (Bottom arm across)
    BoardCoord(14, 7), // 37
    BoardCoord(14, 6), // 38
    // 39..43 (Bottom arm left col, moving up)
    BoardCoord(13, 6), // 39: Blue Start [SAFE ★]
    BoardCoord(12, 6), // 40
    BoardCoord(11, 6), // 41
    BoardCoord(10, 6), // 42
    BoardCoord(9, 6), // 43
    // 44..49 (Left arm bottom row, moving left)
    BoardCoord(8, 5), // 44
    BoardCoord(8, 4), // 45
    BoardCoord(8, 3), // 46
    BoardCoord(8, 2), // 47: Star Spot [SAFE ★]
    BoardCoord(8, 1), // 48
    BoardCoord(8, 0), // 49
    // 50..51 (Left arm across)
    BoardCoord(7, 0), // 50
    BoardCoord(6, 0), // 51
  )

  // 8 Safe track indices on commonTrack (4 starting squares + 4 star squares)
  val safeTrackIndices: Set<Int> = setOf(0, 8, 13, 20, 26, 34, 39, 47)

  // Colored 5-cell Home lanes leading to (7,7)
  val redHomeLane = listOf(
    BoardCoord(7, 1),
    BoardCoord(7, 2),
    BoardCoord(7, 3),
    BoardCoord(7, 4),
    BoardCoord(7, 5),
  )

  val greenHomeLane = listOf(
    BoardCoord(1, 7),
    BoardCoord(2, 7),
    BoardCoord(3, 7),
    BoardCoord(4, 7),
    BoardCoord(5, 7),
  )

  val yellowHomeLane = listOf(
    BoardCoord(7, 13),
    BoardCoord(7, 12),
    BoardCoord(7, 11),
    BoardCoord(7, 10),
    BoardCoord(7, 9),
  )

  val blueHomeLane = listOf(
    BoardCoord(13, 7),
    BoardCoord(12, 7),
    BoardCoord(11, 7),
    BoardCoord(10, 7),
    BoardCoord(9, 7),
  )

  // Yard pocket positions for the 4 gotiyan of each color
  val redYardPockets = listOf(
    BoardCoord(2, 2), BoardCoord(2, 3),
    BoardCoord(3, 2), BoardCoord(3, 3),
  )

  val greenYardPockets = listOf(
    BoardCoord(2, 11), BoardCoord(2, 12),
    BoardCoord(3, 11), BoardCoord(3, 12),
  )

  val yellowYardPockets = listOf(
    BoardCoord(11, 11), BoardCoord(11, 12),
    BoardCoord(12, 11), BoardCoord(12, 12),
  )

  val blueYardPockets = listOf(
    BoardCoord(11, 2), BoardCoord(11, 3),
    BoardCoord(12, 2), BoardCoord(12, 3),
  )

  // Central home finish triangle coordinate
  val centerHome = BoardCoord(7, 7)

  /**
   * Convert a pawn's color and step (0..56) into a BoardCoord on the 15x15 board
   */
  fun getCoord(color: LudoColor, step: Int, pawnId: Int): BoardCoord {
    if (step == -1) {
      // In Yard
      return when (color) {
        LudoColor.RED -> redYardPockets[pawnId % 4]
        LudoColor.GREEN -> greenYardPockets[pawnId % 4]
        LudoColor.YELLOW -> yellowYardPockets[pawnId % 4]
        LudoColor.BLUE -> blueYardPockets[pawnId % 4]
      }
    }
    if (step in 0..50) {
      val globalTrackIndex = (color.startTrackIndex + step) % 52
      return commonTrack[globalTrackIndex]
    }
    if (step in 51..55) {
      val laneIndex = step - 51
      return when (color) {
        LudoColor.RED -> redHomeLane[laneIndex]
        LudoColor.GREEN -> greenHomeLane[laneIndex]
        LudoColor.YELLOW -> yellowHomeLane[laneIndex]
        LudoColor.BLUE -> blueHomeLane[laneIndex]
      }
    }
    // step >= 56 -> Home
    return centerHome
  }

  /**
   * Get common track index for a pawn if it's on the common track (0..50)
   */
  fun getCommonTrackIndex(color: LudoColor, step: Int): Int? {
    return if (step in 0..50) {
      (color.startTrackIndex + step) % 52
    } else {
      null
    }
  }

  /**
   * Check if a common track index is a designated safe spot
   */
  fun isSafeTrackIndex(trackIndex: Int): Boolean {
    return trackIndex in safeTrackIndices
  }
}
