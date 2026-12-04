package com.thusharkh.ultraludo.game

import com.thusharkh.ultraludo.game.ai.LudoBotAI
import com.thusharkh.ultraludo.game.engine.LudoGameState
import com.thusharkh.ultraludo.game.engine.TurnPhase
import com.thusharkh.ultraludo.game.model.PlayerColor
import com.thusharkh.ultraludo.game.model.Token
import com.thusharkh.ultraludo.game.model.TokenState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class LudoBotAITest {

    @Test
    fun testBotPrioritizesCapture() {
        // Green Bot's turn. Roll is 3.
        // Token 0 is at trackIndex 10. (10 + 3 = 13, empty cell).
        // Token 1 is at trackIndex 20. (20 + 3 = 23, occupied by Red token at 23 -> CAPTURE!).
        val greenToken0 = Token(id = 0, playerColor = PlayerColor.GREEN, state = TokenState.TRACK, trackIndex = 10, stepCount = 10)
        val greenToken1 = Token(id = 1, playerColor = PlayerColor.GREEN, state = TokenState.TRACK, trackIndex = 20, stepCount = 20)
        val redEnemy = Token(id = 0, playerColor = PlayerColor.RED, state = TokenState.TRACK, trackIndex = 23, stepCount = 24)

        val state = LudoGameState(
            activePlayers = listOf(PlayerColor.RED, PlayerColor.GREEN),
            currentTurnPlayer = PlayerColor.GREEN,
            turnPhase = TurnPhase.WAITING_FOR_TOKEN_SELECTION,
            lastDiceRoll = 3,
            tokens = listOf(greenToken0, greenToken1, redEnemy),
            legalTokens = listOf(greenToken0, greenToken1)
        )

        val bestMove = LudoBotAI.selectBestMove(
            state = state,
            legalTokens = listOf(greenToken0, greenToken1),
            diceValue = 3
        )

        assertNotNull(bestMove)
        assertEquals(1, bestMove?.id) // Token 1 captures Red!
    }

    @Test
    fun testBotPrioritizesHomeFinish() {
        // Yellow Bot's turn. Roll is 2.
        // Token 0 is at step 54 in HOME_PATH. +2 reaches exact step 56 (FINISH!).
        // Token 1 is at trackIndex 30, step 15. +2 advances on track.
        val yellowToken0 = Token(id = 0, playerColor = PlayerColor.YELLOW, state = TokenState.HOME_PATH, homePathIndex = 2, stepCount = 54)
        val yellowToken1 = Token(id = 1, playerColor = PlayerColor.YELLOW, state = TokenState.TRACK, trackIndex = 30, stepCount = 15)

        val state = LudoGameState(
            activePlayers = listOf(PlayerColor.RED, PlayerColor.YELLOW),
            currentTurnPlayer = PlayerColor.YELLOW,
            turnPhase = TurnPhase.WAITING_FOR_TOKEN_SELECTION,
            lastDiceRoll = 2,
            tokens = listOf(yellowToken0, yellowToken1),
            legalTokens = listOf(yellowToken0, yellowToken1)
        )

        val bestMove = LudoBotAI.selectBestMove(
            state = state,
            legalTokens = listOf(yellowToken0, yellowToken1),
            diceValue = 2
        )

        assertNotNull(bestMove)
        assertEquals(0, bestMove?.id) // Token 0 finishes into home!
    }

    @Test
    fun testBotDeploysFromYardWhenNoTokensOnTrack() {
        // Blue Bot rolls 6 with all tokens in Yard.
        val blueTokens = List(4) { id ->
            Token(id = id, playerColor = PlayerColor.BLUE, state = TokenState.YARD)
        }

        val state = LudoGameState(
            activePlayers = listOf(PlayerColor.RED, PlayerColor.BLUE),
            currentTurnPlayer = PlayerColor.BLUE,
            turnPhase = TurnPhase.WAITING_FOR_TOKEN_SELECTION,
            lastDiceRoll = 6,
            tokens = blueTokens,
            legalTokens = blueTokens
        )

        val bestMove = LudoBotAI.selectBestMove(
            state = state,
            legalTokens = blueTokens,
            diceValue = 6
        )

        assertNotNull(bestMove)
        assertEquals(TokenState.YARD, bestMove?.state)
    }

    @Test
    fun testBotEscapesThreatenedCell() {
        // Green Bot has Token 0 at trackIndex 15 (unsafe cell, Red enemy is at trackIndex 12, exactly 3 cells behind).
        // Green Bot also has Token 1 at trackIndex 35 (safe from enemy).
        // Roll is 4.
        val greenToken0 = Token(id = 0, playerColor = PlayerColor.GREEN, state = TokenState.TRACK, trackIndex = 15, stepCount = 15)
        val greenToken1 = Token(id = 1, playerColor = PlayerColor.GREEN, state = TokenState.TRACK, trackIndex = 35, stepCount = 35)
        val redEnemy = Token(id = 0, playerColor = PlayerColor.RED, state = TokenState.TRACK, trackIndex = 12, stepCount = 13)

        val state = LudoGameState(
            activePlayers = listOf(PlayerColor.RED, PlayerColor.GREEN),
            currentTurnPlayer = PlayerColor.GREEN,
            turnPhase = TurnPhase.WAITING_FOR_TOKEN_SELECTION,
            lastDiceRoll = 4,
            tokens = listOf(greenToken0, greenToken1, redEnemy),
            legalTokens = listOf(greenToken0, greenToken1)
        )

        val bestMove = LudoBotAI.selectBestMove(
            state = state,
            legalTokens = listOf(greenToken0, greenToken1),
            diceValue = 4
        )

        assertNotNull(bestMove)
        assertEquals(0, bestMove?.id) // Token 0 escapes the danger zone!
    }
}
