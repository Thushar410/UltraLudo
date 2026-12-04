package com.thusharkh.ultraludo.game.rules

import com.thusharkh.ultraludo.game.model.BoardPath
import com.thusharkh.ultraludo.game.model.PlayerColor
import com.thusharkh.ultraludo.game.model.Token
import com.thusharkh.ultraludo.game.model.TokenState

/**
 * Move outcome returned after evaluating a token movement
 */
sealed class MoveResult {
    data class Success(
        val updatedToken: Token,
        val capturedTokens: List<Token> = emptyList(),
        val grantsBonusTurn: Boolean = false,
        val reachedHome: Boolean = false
    ) : MoveResult()

    data class Invalid(val reason: String) : MoveResult()
}

/**
 * Configurable rule definitions for Ludo
 */
data class LudoRuleConfig(
    val rollSixToDeploy: Boolean = true,
    val extraTurnOnSix: Boolean = true,
    val maxConsecutiveSixes: Int = 3,
    val extraTurnOnCapture: Boolean = true,
    val exactRollRequiredToFinish: Boolean = true
)

object LudoRules {

    const val TRACK_LENGTH = 52
    const val STEPS_TO_HOME_PATH = 51 // Step 51 is the last cell before entering the 5-cell private home lane
    const val TOTAL_STEPS_TO_FINISH = 56 // Step 56 is the center finish

    /**
     * Checks if a token can legally move given the current dice value
     */
    fun canTokenMove(
        token: Token,
        diceValue: Int,
        config: LudoRuleConfig = LudoRuleConfig()
    ): Boolean {
        if (token.isFinished) return false

        return when (token.state) {
            TokenState.YARD -> {
                if (config.rollSixToDeploy) diceValue == 6 else true
            }
            TokenState.TRACK -> {
                val newStepCount = token.stepCount + diceValue
                if (config.exactRollRequiredToFinish) {
                    newStepCount <= TOTAL_STEPS_TO_FINISH
                } else {
                    true
                }
            }
            TokenState.HOME_PATH -> {
                val newStepCount = token.stepCount + diceValue
                if (config.exactRollRequiredToFinish) {
                    newStepCount <= TOTAL_STEPS_TO_FINISH
                } else {
                    true
                }
            }
            TokenState.FINISHED -> false
        }
    }

    /**
     * Filters and returns all tokens of the active player that can make a legal move
     */
    fun getLegalTokens(
        playerTokens: List<Token>,
        diceValue: Int,
        config: LudoRuleConfig = LudoRuleConfig()
    ): List<Token> {
        return playerTokens.filter { canTokenMove(it, diceValue, config) }
    }

    /**
     * Calculates the new position of a token and checks for captures
     */
    fun executeMove(
        tokenToMove: Token,
        diceValue: Int,
        allTokens: List<Token>,
        config: LudoRuleConfig = LudoRuleConfig()
    ): MoveResult {
        if (!canTokenMove(tokenToMove, diceValue, config)) {
            return MoveResult.Invalid("Illegal move: token cannot move with roll $diceValue")
        }

        return when (tokenToMove.state) {
            TokenState.YARD -> {
                // Deploy onto player's start track cell
                val startTrackIndex = tokenToMove.playerColor.startTrackIndex
                val deployedToken = tokenToMove.copy(
                    state = TokenState.TRACK,
                    trackIndex = startTrackIndex,
                    homePathIndex = -1,
                    stepCount = 1,
                    isHighlighted = false
                )

                // Check if starting cell captures any opponent token (unless safe)
                val captures = checkCaptures(deployedToken, allTokens)
                val bonus = (diceValue == 6 && config.extraTurnOnSix) || (captures.isNotEmpty() && config.extraTurnOnCapture)

                MoveResult.Success(
                    updatedToken = deployedToken,
                    capturedTokens = captures,
                    grantsBonusTurn = bonus,
                    reachedHome = false
                )
            }

            TokenState.TRACK -> {
                val newStepCount = tokenToMove.stepCount + diceValue

                if (newStepCount <= STEPS_TO_HOME_PATH) {
                    // Still moving on common track
                    val newTrackIndex = (tokenToMove.trackIndex + diceValue) % TRACK_LENGTH
                    val updatedToken = tokenToMove.copy(
                        trackIndex = newTrackIndex,
                        stepCount = newStepCount,
                        isHighlighted = false
                    )

                    val captures = checkCaptures(updatedToken, allTokens)
                    val bonus = (diceValue == 6 && config.extraTurnOnSix) || (captures.isNotEmpty() && config.extraTurnOnCapture)

                    MoveResult.Success(
                        updatedToken = updatedToken,
                        capturedTokens = captures,
                        grantsBonusTurn = bonus,
                        reachedHome = false
                    )
                } else if (newStepCount < TOTAL_STEPS_TO_FINISH) {
                    // Entered private home path (0..4)
                    val homeIndex = newStepCount - STEPS_TO_HOME_PATH - 1
                    val updatedToken = tokenToMove.copy(
                        state = TokenState.HOME_PATH,
                        trackIndex = -1,
                        homePathIndex = homeIndex,
                        stepCount = newStepCount,
                        isHighlighted = false
                    )

                    val bonus = (diceValue == 6 && config.extraTurnOnSix)

                    MoveResult.Success(
                        updatedToken = updatedToken,
                        capturedTokens = emptyList(),
                        grantsBonusTurn = bonus,
                        reachedHome = false
                    )
                } else if (newStepCount == TOTAL_STEPS_TO_FINISH) {
                    // Exact roll reached center finish!
                    val finishedToken = tokenToMove.copy(
                        state = TokenState.FINISHED,
                        trackIndex = -1,
                        homePathIndex = -1,
                        stepCount = TOTAL_STEPS_TO_FINISH,
                        isHighlighted = false
                    )

                    MoveResult.Success(
                        updatedToken = finishedToken,
                        capturedTokens = emptyList(),
                        grantsBonusTurn = true, // Reaching home awards bonus roll in standard rules
                        reachedHome = true
                    )
                } else {
                    // Overshot finish line
                    MoveResult.Invalid("Overshot finish line: requires exact roll to finish")
                }
            }

            TokenState.HOME_PATH -> {
                val newStepCount = tokenToMove.stepCount + diceValue

                if (newStepCount < TOTAL_STEPS_TO_FINISH) {
                    val homeIndex = newStepCount - STEPS_TO_HOME_PATH - 1
                    val updatedToken = tokenToMove.copy(
                        homePathIndex = homeIndex,
                        stepCount = newStepCount,
                        isHighlighted = false
                    )
                    val bonus = (diceValue == 6 && config.extraTurnOnSix)

                    MoveResult.Success(
                        updatedToken = updatedToken,
                        capturedTokens = emptyList(),
                        grantsBonusTurn = bonus,
                        reachedHome = false
                    )
                } else if (newStepCount == TOTAL_STEPS_TO_FINISH) {
                    val finishedToken = tokenToMove.copy(
                        state = TokenState.FINISHED,
                        trackIndex = -1,
                        homePathIndex = -1,
                        stepCount = TOTAL_STEPS_TO_FINISH,
                        isHighlighted = false
                    )

                    MoveResult.Success(
                        updatedToken = finishedToken,
                        capturedTokens = emptyList(),
                        grantsBonusTurn = true,
                        reachedHome = true
                    )
                } else {
                    MoveResult.Invalid("Overshot finish line: requires exact roll to finish")
                }
            }

            TokenState.FINISHED -> MoveResult.Invalid("Token already finished")
        }
    }

    /**
     * Checks if landing on a cell captures any opponent token
     */
    private fun checkCaptures(
        movedToken: Token,
        allTokens: List<Token>
    ): List<Token> {
        // Safe cells protect tokens from capture
        if (BoardPath.isSafeCell(movedToken.trackIndex)) {
            return emptyList()
        }

        // Only tokens on the same trackIndex and belonging to opponents can be captured
        return allTokens.filter { other ->
            other.isOnTrack &&
            other.playerColor != movedToken.playerColor &&
            other.trackIndex == movedToken.trackIndex
        }
    }
}
