package com.thusharkh.ultraludo.game

import com.thusharkh.ultraludo.game.engine.LudoGameEngine
import com.thusharkh.ultraludo.game.engine.TurnPhase
import com.thusharkh.ultraludo.game.model.BoardPath
import com.thusharkh.ultraludo.game.model.PlayerColor
import com.thusharkh.ultraludo.game.model.Token
import com.thusharkh.ultraludo.game.model.TokenState
import com.thusharkh.ultraludo.game.rules.LudoRules
import com.thusharkh.ultraludo.game.rules.MoveResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LudoEngineTest {

    @Test
    fun testTokenDeploymentOnSixOnly() {
        val engine = LudoGameEngine(playerCount = 4)
        assertEquals(PlayerColor.RED, engine.state.currentTurnPlayer)

        // Rolling 3 should have no legal moves for yard tokens and auto-advance to Green
        val roll3 = engine.rollDice(overrideValue = 3)
        assertEquals(3, roll3)
        assertEquals(PlayerColor.GREEN, engine.state.currentTurnPlayer)

        // Green rolls 6: should have legal moves and stay on Green
        val roll6 = engine.rollDice(overrideValue = 6)
        assertEquals(6, roll6)
        assertEquals(TurnPhase.WAITING_FOR_TOKEN_SELECTION, engine.state.turnPhase)
        assertEquals(4, engine.state.legalTokens.size)

        // Select Green token #0 to deploy
        val moveResult = engine.selectToken(tokenId = 0)
        assertTrue(moveResult is MoveResult.Success)

        val deployedToken = engine.state.tokens.find { it.playerColor == PlayerColor.GREEN && it.id == 0 }
        assertNotNull(deployedToken)
        assertEquals(TokenState.TRACK, deployedToken?.state)
        assertEquals(PlayerColor.GREEN.startTrackIndex, deployedToken?.trackIndex)
        assertEquals(1, deployedToken?.stepCount)

        // Rolling 6 gives Green an extra turn!
        assertEquals(PlayerColor.GREEN, engine.state.currentTurnPlayer)
        assertEquals(TurnPhase.WAITING_FOR_ROLL, engine.state.turnPhase)
    }

    @Test
    fun testMovementAlongTrack() {
        val engine = LudoGameEngine(playerCount = 4)

        // Red deploys on 6
        engine.rollDice(overrideValue = 6)
        engine.selectToken(tokenId = 0)

        // Red takes bonus roll with 4
        engine.rollDice(overrideValue = 4)
        val moveResult = engine.selectToken(tokenId = 0)
        assertTrue(moveResult is MoveResult.Success)

        val token = engine.state.tokens.find { it.playerColor == PlayerColor.RED && it.id == 0 }
        assertNotNull(token)
        assertEquals(TokenState.TRACK, token?.state)
        // Red start is index 0. +4 moves to index 4.
        assertEquals(4, token?.trackIndex)
        assertEquals(5, token?.stepCount) // step 1 + 4 = 5
    }

    @Test
    fun testSafeCellProtection() {
        // Safe cell index 8 is a star cell
        assertTrue(BoardPath.isSafeCell(8))

        // Create Red token resting on safe cell 8
        val redToken = Token(id = 0, playerColor = PlayerColor.RED, state = TokenState.TRACK, trackIndex = 8, stepCount = 9)
        // Green token moves from index 5 to 8 with a roll of 3
        val greenToken = Token(id = 0, playerColor = PlayerColor.GREEN, state = TokenState.TRACK, trackIndex = 5, stepCount = 5)

        val moveResult = LudoRules.executeMove(
            tokenToMove = greenToken,
            diceValue = 3,
            allTokens = listOf(redToken, greenToken)
        )

        assertTrue(moveResult is MoveResult.Success)
        val success = moveResult as MoveResult.Success
        // Red token must NOT be captured because cell 8 is a safe star
        assertTrue(success.capturedTokens.isEmpty())
        assertEquals(8, success.updatedToken.trackIndex)
    }

    @Test
    fun testCaptureOpponentOnNormalCell() {
        // Cell 7 is NOT a safe cell
        assertFalse(BoardPath.isSafeCell(7))

        val redToken = Token(id = 0, playerColor = PlayerColor.RED, state = TokenState.TRACK, trackIndex = 7, stepCount = 8)
        val greenToken = Token(id = 0, playerColor = PlayerColor.GREEN, state = TokenState.TRACK, trackIndex = 4, stepCount = 4)

        val moveResult = LudoRules.executeMove(
            tokenToMove = greenToken,
            diceValue = 3,
            allTokens = listOf(redToken, greenToken)
        )

        assertTrue(moveResult is MoveResult.Success)
        val success = moveResult as MoveResult.Success
        // Red token MUST be captured!
        assertEquals(1, success.capturedTokens.size)
        assertEquals(PlayerColor.RED, success.capturedTokens.first().playerColor)
        assertEquals(0, success.capturedTokens.first().id)
        // Capturing grants a bonus turn
        assertTrue(success.grantsBonusTurn)
    }

    @Test
    fun testConsecutiveSixesLimit() {
        val engine = LudoGameEngine(playerCount = 4)
        assertEquals(PlayerColor.RED, engine.state.currentTurnPlayer)

        // 1st six
        engine.rollDice(overrideValue = 6)
        engine.selectToken(tokenId = 0)
        assertEquals(1, engine.state.consecutiveSixes)
        assertEquals(PlayerColor.RED, engine.state.currentTurnPlayer)

        // 2nd six
        engine.rollDice(overrideValue = 6)
        engine.selectToken(tokenId = 1)
        assertEquals(2, engine.state.consecutiveSixes)
        assertEquals(PlayerColor.RED, engine.state.currentTurnPlayer)

        // 3rd six: Must forfeit turn and advance to Green!
        engine.rollDice(overrideValue = 6)
        assertEquals(PlayerColor.GREEN, engine.state.currentTurnPlayer)
        assertEquals(0, engine.state.consecutiveSixes)
    }

    @Test
    fun testExactRollRequiredToFinish() {
        // Step 55 is in private home path, 1 step away from finish at 56
        val nearHomeToken = Token(
            id = 0,
            playerColor = PlayerColor.RED,
            state = TokenState.HOME_PATH,
            homePathIndex = 3,
            stepCount = 55
        )

        // Overshooting with roll 2 should be rejected
        assertFalse(LudoRules.canTokenMove(nearHomeToken, diceValue = 2))

        // Exact roll of 1 is legal
        assertTrue(LudoRules.canTokenMove(nearHomeToken, diceValue = 1))

        val moveResult = LudoRules.executeMove(
            tokenToMove = nearHomeToken,
            diceValue = 1,
            allTokens = listOf(nearHomeToken)
        )

        assertTrue(moveResult is MoveResult.Success)
        val success = moveResult as MoveResult.Success
        assertEquals(TokenState.FINISHED, success.updatedToken.state)
        assertTrue(success.reachedHome)
    }

    @Test
    fun testWinningCondition() {
        val engine = LudoGameEngine(playerCount = 2)

        // Set 3 Red tokens as finished and 1 Red token at step 55
        val testTokens = engine.state.tokens.map { token ->
            if (token.playerColor == PlayerColor.RED) {
                if (token.id < 3) {
                    token.copy(state = TokenState.FINISHED, stepCount = 56)
                } else {
                    token.copy(state = TokenState.HOME_PATH, homePathIndex = 3, stepCount = 55)
                }
            } else {
                token
            }
        }

        // Inject modified state for test
        val engineClass = engine.javaClass
        val stateField = engineClass.getDeclaredField("state")
        stateField.isAccessible = true
        stateField.set(
            engine,
            engine.state.copy(
                tokens = testTokens,
                currentTurnPlayer = PlayerColor.RED,
                turnPhase = TurnPhase.WAITING_FOR_TOKEN_SELECTION,
                lastDiceRoll = 1
            )
        )

        // Move final token into home
        val result = engine.selectToken(tokenId = 3)
        assertTrue(result is MoveResult.Success)

        // Red must be declared WINNER!
        assertEquals(PlayerColor.RED, engine.state.winner)
        assertEquals(TurnPhase.GAME_OVER, engine.state.turnPhase)
    }

    @Test
    fun testTwoPlayerConfiguration() {
        // In 2-player mode, players are opposite (RED & YELLOW)
        val engine = LudoGameEngine(playerCount = 2)
        assertEquals(listOf(PlayerColor.RED, PlayerColor.YELLOW), engine.state.activePlayers)
    }
}
