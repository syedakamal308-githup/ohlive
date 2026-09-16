package com.example.model

/**
 * OLIVE — Real 2-Player Tic-Tac-Toe Game Models and State
 * Conforming strictly to PRD specifications:
 * - 2 Real OLIVE players (Player 1 = X, Player 2 = O)
 * - Waiting for Player 2 state
 * - Strict alternating single-move turns
 * - Wrong-turn protection and rapid double-tap prevention
 * - 8 winning line combinations with winning cell tracking
 * - Draw detection when all 9 cells are filled
 * - Play again with alternating starting player
 */
enum class TicTacToeStatus {
  WAITING_FOR_PLAYER_2,
  IN_PROGRESS,
  FINISHED_WIN,
  FINISHED_DRAW,
  ABANDONED,
}

data class TicTacToeMove(
  val moveNumber: Int,
  val playerId: String,
  val symbol: String, // "X" or "O"
  val cellIndex: Int,
  val timestamp: Long = System.currentTimeMillis(),
)

data class TicTacToeGameState(
  val roomId: String,
  val roomCode: String,
  val player1: User,
  val player2: User? = null,
  val player1Symbol: String = "X",
  val player2Symbol: String = "O",
  val currentTurnPlayerId: String,
  val board: List<String> = List(9) { "" },
  val gameStatus: TicTacToeStatus = TicTacToeStatus.WAITING_FOR_PLAYER_2,
  val winnerId: String? = null,
  val winningSymbol: String? = null,
  val winningCells: List<Int>? = null,
  val moveCount: Int = 0,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
  val moveHistory: List<TicTacToeMove> = emptyList(),
  val player1Score: Int = 0,
  val player2Score: Int = 0,
  val roundNumber: Int = 1,
  val startingPlayerId: String,
) {
  val isWaitingForPlayer2: Boolean get() = gameStatus == TicTacToeStatus.WAITING_FOR_PLAYER_2 || player2 == null
  val isFinished: Boolean get() = gameStatus == TicTacToeStatus.FINISHED_WIN || gameStatus == TicTacToeStatus.FINISHED_DRAW || gameStatus == TicTacToeStatus.ABANDONED
}

object TicTacToeEngine {
  val WINNING_COMBINATIONS: List<List<Int>> = listOf(
    listOf(0, 1, 2), // Row 0
    listOf(3, 4, 5), // Row 1
    listOf(6, 7, 8), // Row 2
    listOf(0, 3, 6), // Col 0
    listOf(1, 4, 7), // Col 1
    listOf(2, 5, 8), // Col 2
    listOf(0, 4, 8), // Diagonal \
    listOf(2, 4, 6), // Diagonal /
  )

  /**
   * Checks if there is a winner on the 3x3 board.
   * Returns Pair(winningSymbol, winningCells) or null if no winner.
   */
  fun checkWinner(board: List<String>): Pair<String, List<Int>>? {
    for (line in WINNING_COMBINATIONS) {
      val a = board[line[0]]
      val b = board[line[1]]
      val c = board[line[2]]
      if (a.isNotEmpty() && a == b && b == c) {
        return Pair(a, line)
      }
    }
    return null
  }

  /**
   * Validates and executes a move for the specified player.
   * Enforces all PRD requirements:
   * 1. User is participant
   * 2. User's turn is active
   * 3. Selected cell is in 0..8
   * 4. Selected cell is empty
   * 5. Game is IN_PROGRESS
   * 6. User's assigned symbol is placed
   * 7. Turn switches immediately
   */
  fun makeMove(
    current: TicTacToeGameState,
    callerUserId: String,
    cellIndex: Int,
  ): Pair<TicTacToeGameState?, String> {
    if (current.isWaitingForPlayer2) {
      return Pair(null, "Waiting for Player 2 to join.")
    }
    if (current.isFinished) {
      return Pair(null, "Game has finished.")
    }

    val player2 = current.player2 ?: return Pair(null, "Waiting for Player 2...")

    // 1. Participant check
    val isPlayer1 = callerUserId == current.player1.id
    val isPlayer2 = callerUserId == player2.id
    if (!isPlayer1 && !isPlayer2) {
      return Pair(null, "You are not a participant in this game.")
    }

    // 2. Turn check (PRD Section 8 - Wrong Turn Protection)
    if (callerUserId != current.currentTurnPlayerId) {
      return Pair(null, "Wait for your turn.")
    }

    // 3. Cell bounds check
    if (cellIndex !in 0..8) {
      return Pair(null, "Invalid cell.")
    }

    // 4. Empty cell check (PRD Section 7 - Empty Cell Rule)
    if (current.board[cellIndex].isNotEmpty()) {
      return Pair(null, "Cell already occupied.")
    }

    // Determine symbol
    val symbol = if (isPlayer1) current.player1Symbol else current.player2Symbol

    // Create updated board
    val newBoard = current.board.toMutableList()
    newBoard[cellIndex] = symbol

    val newMoveCount = current.moveCount + 1
    val move = TicTacToeMove(
      moveNumber = newMoveCount,
      playerId = callerUserId,
      symbol = symbol,
      cellIndex = cellIndex,
    )
    val newHistory = current.moveHistory + move

    // Check winner
    val winResult = checkWinner(newBoard)
    val now = System.currentTimeMillis()

    if (winResult != null) {
      val (winSym, winCells) = winResult
      val updated = current.copy(
        board = newBoard,
        gameStatus = TicTacToeStatus.FINISHED_WIN,
        winnerId = callerUserId,
        winningSymbol = winSym,
        winningCells = winCells,
        moveCount = newMoveCount,
        moveHistory = newHistory,
        player1Score = if (isPlayer1) current.player1Score + 1 else current.player1Score,
        player2Score = if (isPlayer2) current.player2Score + 1 else current.player2Score,
        updatedAt = now,
      )
      return Pair(updated, "Winner: $symbol!")
    }

    // Check draw (PRD Section 11 - Draw / Tie)
    if (newMoveCount >= 9 || newBoard.all { it.isNotEmpty() }) {
      val updated = current.copy(
        board = newBoard,
        gameStatus = TicTacToeStatus.FINISHED_DRAW,
        winnerId = null,
        winningSymbol = null,
        winningCells = null,
        moveCount = newMoveCount,
        moveHistory = newHistory,
        updatedAt = now,
      )
      return Pair(updated, "It's a draw!")
    }

    // Switch turn to opponent (PRD Section 4 & 5)
    val nextPlayerId = if (isPlayer1) player2.id else current.player1.id
    val updated = current.copy(
      board = newBoard,
      currentTurnPlayerId = nextPlayerId,
      moveCount = newMoveCount,
      moveHistory = newHistory,
      updatedAt = now,
    )
    return Pair(updated, "Move accepted.")
  }

  /**
   * Resets board for rematch, keeping the two real players and scores,
   * but alternating the starting player (PRD Section 21).
   */
  fun restartGame(current: TicTacToeGameState): TicTacToeGameState {
    val player2 = current.player2
    val nextStartingPlayerId = if (player2 != null && current.startingPlayerId == current.player1.id) {
      player2.id
    } else {
      current.player1.id
    }

    return current.copy(
      board = List(9) { "" },
      gameStatus = if (player2 == null) TicTacToeStatus.WAITING_FOR_PLAYER_2 else TicTacToeStatus.IN_PROGRESS,
      winnerId = null,
      winningSymbol = null,
      winningCells = null,
      moveCount = 0,
      moveHistory = emptyList(),
      roundNumber = current.roundNumber + 1,
      startingPlayerId = nextStartingPlayerId,
      currentTurnPlayerId = nextStartingPlayerId,
      updatedAt = System.currentTimeMillis(),
    )
  }
}
