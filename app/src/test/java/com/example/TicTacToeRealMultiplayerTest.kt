package com.example

import com.example.data.RealBackendRepository
import com.example.model.GameType
import com.example.model.TicTacToeEngine
import com.example.model.TicTacToeGameState
import com.example.model.TicTacToeStatus
import com.example.model.User
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TicTacToeRealMultiplayerTest {

  private val p1 = User(id = "user_p1", name = "Aaliyah", phone = "+1234567890", avatarUrl = "")
  private val p2 = User(id = "user_p2", name = "Tatsuya", phone = "+1987654321", avatarUrl = "")

  @Before
  fun setup() {
    RealBackendRepository.resetForTesting()
    RealBackendRepository.registerAccountForTesting(p1)
    RealBackendRepository.registerAccountForTesting(p2)
  }

  @Test
  fun `test game creation waits for player 2`() {
    val game = RealBackendRepository.createOrGetTicTacToeGame("room_ttt_1", "123456", p1.id)
    assertEquals(TicTacToeStatus.WAITING_FOR_PLAYER_2, game.gameStatus)
    assertEquals(p1.id, game.player1.id)
    assertNull(game.player2)
    assertEquals("X", game.player1Symbol)
    assertEquals("O", game.player2Symbol)

    // Player 1 cannot make move while waiting for Player 2
    val (movedState, errorMsg) = RealBackendRepository.makeTicTacToeMove("room_ttt_1", p1.id, 0)
    assertNull(movedState)
    assertEquals("Waiting for Player 2 to join.", errorMsg)
  }

  @Test
  fun `test player 2 joining transitions game to IN_PROGRESS`() {
    RealBackendRepository.createOrGetTicTacToeGame("room_ttt_2", "654321", p1.id)
    val (joinedGame, msg) = RealBackendRepository.joinTicTacToeGame("room_ttt_2", p2)
    assertNotNull(joinedGame)
    assertEquals("Joined as Player 2 (O)!", msg)
    assertEquals(TicTacToeStatus.IN_PROGRESS, joinedGame!!.gameStatus)
    assertEquals(p2.id, joinedGame.player2?.id)
    assertEquals(p1.id, joinedGame.currentTurnPlayerId)
  }

  @Test
  fun `test strict alternating turns and one attempt per turn`() {
    RealBackendRepository.createOrGetTicTacToeGame("room_ttt_3", "111222", p1.id)
    RealBackendRepository.joinTicTacToeGame("room_ttt_3", p2)

    // 1. Player 1 places X at cell 0
    val (step1, msg1) = RealBackendRepository.makeTicTacToeMove("room_ttt_3", p1.id, 0)
    assertNotNull(step1)
    assertEquals("Move accepted.", msg1)
    assertEquals("X", step1!!.board[0])
    assertEquals(p2.id, step1.currentTurnPlayerId) // Turn shifted to Player 2
    assertEquals(1, step1.moveCount)

    // 2. Player 1 tries to move again immediately (DOUBLE TAP / RAPID MOVE BUG PREVENTION)
    val (step1Double, msgDouble) = RealBackendRepository.makeTicTacToeMove("room_ttt_3", p1.id, 1)
    assertNull(step1Double)
    assertEquals("Wait for your turn.", msgDouble)

    // 3. Player 2 tries to play in already occupied cell 0
    val (step2Occupied, msgOccupied) = RealBackendRepository.makeTicTacToeMove("room_ttt_3", p2.id, 0)
    assertNull(step2Occupied)
    assertEquals("Cell already occupied.", msgOccupied)

    // 4. Player 2 places O at cell 4 (Center)
    val (step2, msg2) = RealBackendRepository.makeTicTacToeMove("room_ttt_3", p2.id, 4)
    assertNotNull(step2)
    assertEquals("O", step2!!.board[4])
    assertEquals(p1.id, step2.currentTurnPlayerId) // Turn shifted back to Player 1
    assertEquals(2, step2.moveCount)
  }

  @Test
  fun `test winning combination detection and score tracking`() {
    RealBackendRepository.createOrGetTicTacToeGame("room_ttt_win", "333444", p1.id)
    RealBackendRepository.joinTicTacToeGame("room_ttt_win", p2)

    // P1: X at 0
    RealBackendRepository.makeTicTacToeMove("room_ttt_win", p1.id, 0)
    // P2: O at 3
    RealBackendRepository.makeTicTacToeMove("room_ttt_win", p2.id, 3)
    // P1: X at 1
    RealBackendRepository.makeTicTacToeMove("room_ttt_win", p1.id, 1)
    // P2: O at 4
    RealBackendRepository.makeTicTacToeMove("room_ttt_win", p2.id, 4)
    // P1: X at 2 (Wins top row [0, 1, 2])
    val (winState, winMsg) = RealBackendRepository.makeTicTacToeMove("room_ttt_win", p1.id, 2)

    assertNotNull(winState)
    assertEquals(TicTacToeStatus.FINISHED_WIN, winState!!.gameStatus)
    assertEquals(p1.id, winState.winnerId)
    assertEquals("X", winState.winningSymbol)
    assertEquals(listOf(0, 1, 2), winState.winningCells)
    assertEquals(1, winState.player1Score)
    assertEquals(0, winState.player2Score)
    assertEquals("Winner: X!", winMsg)

    // Any move after win is rejected
    val (postWinMove, postWinMsg) = RealBackendRepository.makeTicTacToeMove("room_ttt_win", p2.id, 5)
    assertNull(postWinMove)
    assertEquals("Game has finished.", postWinMsg)
  }

  @Test
  fun `test draw detection when 9 cells filled`() {
    RealBackendRepository.createOrGetTicTacToeGame("room_ttt_draw", "555666", p1.id)
    RealBackendRepository.joinTicTacToeGame("room_ttt_draw", p2)

    // Board pattern for draw:
    // X O X
    // X O O
    // O X X
    val moves = listOf(
      Pair(p1.id, 0), // X at 0
      Pair(p2.id, 1), // O at 1
      Pair(p1.id, 2), // X at 2
      Pair(p2.id, 4), // O at 4
      Pair(p1.id, 3), // X at 3
      Pair(p2.id, 5), // O at 5
      Pair(p1.id, 7), // X at 7
      Pair(p2.id, 6), // O at 6
      Pair(p1.id, 8), // X at 8
    )

    var lastState: TicTacToeGameState? = null
    for ((player, cell) in moves) {
      val (res, _) = RealBackendRepository.makeTicTacToeMove("room_ttt_draw", player, cell)
      lastState = res
    }

    assertNotNull(lastState)
    assertEquals(TicTacToeStatus.FINISHED_DRAW, lastState!!.gameStatus)
    assertNull(lastState.winnerId)
    assertNull(lastState.winningCells)
    assertEquals(9, lastState.moveCount)
  }

  @Test
  fun `test rematch resets board and alternates starting player`() {
    RealBackendRepository.createOrGetTicTacToeGame("room_ttt_rematch", "777888", p1.id)
    RealBackendRepository.joinTicTacToeGame("room_ttt_rematch", p2)

    // Complete quick game
    RealBackendRepository.makeTicTacToeMove("room_ttt_rematch", p1.id, 0)
    RealBackendRepository.makeTicTacToeMove("room_ttt_rematch", p2.id, 3)
    RealBackendRepository.makeTicTacToeMove("room_ttt_rematch", p1.id, 1)
    RealBackendRepository.makeTicTacToeMove("room_ttt_rematch", p2.id, 4)
    RealBackendRepository.makeTicTacToeMove("room_ttt_rematch", p1.id, 2) // P1 wins

    // Restart game for Round 2
    val restarted = RealBackendRepository.restartTicTacToeGame("room_ttt_rematch")
    assertNotNull(restarted)
    assertEquals(TicTacToeStatus.IN_PROGRESS, restarted!!.gameStatus)
    assertEquals(2, restarted.roundNumber)
    assertEquals(1, restarted.player1Score)
    assertEquals(0, restarted.player2Score)
    assertEquals(0, restarted.moveCount)
    assertTrue(restarted.board.all { it.isEmpty() })
    // Player 2 starts Round 2!
    assertEquals(p2.id, restarted.startingPlayerId)
    assertEquals(p2.id, restarted.currentTurnPlayerId)

    // Player 1 attempting to move first in Round 2 is rejected
    val (p1Attempt, p1Msg) = RealBackendRepository.makeTicTacToeMove("room_ttt_rematch", p1.id, 0)
    assertNull(p1Attempt)
    assertEquals("Wait for your turn.", p1Msg)

    // Player 2 moves first with O
    val (p2Move, p2Msg) = RealBackendRepository.makeTicTacToeMove("room_ttt_rematch", p2.id, 0)
    assertNotNull(p2Move)
    assertEquals("O", p2Move!!.board[0])
    assertEquals("Move accepted.", p2Msg)
  }
}
