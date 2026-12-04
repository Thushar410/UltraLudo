package com.thusharkh.ultraludo.game.ai

import com.thusharkh.ultraludo.game.engine.LudoGameState
import com.thusharkh.ultraludo.game.model.BoardPath
import com.thusharkh.ultraludo.game.model.PlayerColor
import com.thusharkh.ultraludo.game.model.Token
import com.thusharkh.ultraludo.game.model.TokenState
import com.thusharkh.ultraludo.game.rules.LudoRuleConfig
import com.thusharkh.ultraludo.game.rules.LudoRules
import com.thusharkh.ultraludo.game.rules.MoveResult

/**
 * Heuristic AI decision maker for computer opponents in Ultra Ludo.
 *
 * Evaluates tactical decisions:
 * 1. Capturing opponents (+1200)
 * 2. Finishing token into home (+900)
 * 3. Entering safe home lane (+400)
 * 4. Escaping immediate danger (+350)
 * 5. Landing on a safe star (+250)
 * 6. Deploying from yard (+600 if no active tokens, +200 otherwise)
 * 7. Advancing leading tokens closer to finish (+2 * stepCount)
 * 8. Penalizing moves that land in an enemy's immediate striking distance (-200)
 */
object LudoBotAI {

    fun selectBestMove(
        state: LudoGameState,
        legalTokens: List<Token>,
        diceValue: Int,
        config: LudoRuleConfig = LudoRuleConfig()
    ): Token? {
        if (legalTokens.isEmpty()) return null
        if (legalTokens.size == 1) return legalTokens.first()

        val activeTokensOnTrack = state.tokens.count {
            it.playerColor == state.currentTurnPlayer && it.isOnTrack
        }

        var bestToken: Token = legalTokens.first()
        var highestScore = Int.MIN_VALUE

        for (token in legalTokens) {
            val score = evaluateMoveScore(token, diceValue, state, activeTokensOnTrack, config)
            if (score > highestScore) {
                highestScore = score
                bestToken = token
            }
        }

        return bestToken
    }

    private fun evaluateMoveScore(
        token: Token,
        diceValue: Int,
        state: LudoGameState,
        activeTokensOnTrack: Int,
        config: LudoRuleConfig
    ): Int {
        val simResult = LudoRules.executeMove(token, diceValue, state.tokens, config)
        if (simResult !is MoveResult.Success) {
            return -1000
        }

        var score = 0
        val movedToken = simResult.updatedToken

        // 1. Highest Priority: Capture opponent token
        if (simResult.capturedTokens.isNotEmpty()) {
            score += 1200 * simResult.capturedTokens.size
        }

        // 2. High Priority: Reach final home finish
        if (simResult.reachedHome) {
            score += 900
        }

        // 3. Enter safe private home lane (immune from captures)
        if (token.state == TokenState.TRACK && movedToken.state == TokenState.HOME_PATH) {
            score += 400
        }

        // 4. Escape immediate danger: token is currently threatened on track
        if (token.isOnTrack && !BoardPath.isSafeCell(token.trackIndex)) {
            val isThreatened = isEnemyBehindWithinRange(token.trackIndex, state.tokens, token.playerColor, maxRange = 6)
            if (isThreatened) {
                score += 350
            }
        }

        // 5. Land on a designated safe star cell
        if (movedToken.isOnTrack && BoardPath.isSafeCell(movedToken.trackIndex)) {
            score += 250
        }

        // 6. Deploy from Yard on rolling 6
        if (token.state == TokenState.YARD && diceValue == 6) {
            if (activeTokensOnTrack == 0) {
                score += 600 // High priority to get at least one token active
            } else {
                score += 200
            }
        }

        // 7. Advance leading tokens (closer to goal gets incremental priority)
        score += movedToken.stepCount * 2

        // 8. Penalty: landing on an unsafe cell with an enemy 1..6 cells behind
        if (movedToken.isOnTrack && !BoardPath.isSafeCell(movedToken.trackIndex)) {
            if (isEnemyBehindWithinRange(movedToken.trackIndex, state.tokens, movedToken.playerColor, maxRange = 6)) {
                score -= 180
            }
        }

        return score
    }

    /**
     * Checks if any opponent token is on the track 1..maxRange cells behind trackIndex
     */
    private fun isEnemyBehindWithinRange(
        targetTrackIndex: Int,
        allTokens: List<Token>,
        myColor: PlayerColor,
        maxRange: Int
    ): Boolean {
        for (dist in 1..maxRange) {
            val checkIndex = (targetTrackIndex - dist + LudoRules.TRACK_LENGTH) % LudoRules.TRACK_LENGTH
            val hasEnemy = allTokens.any {
                it.isOnTrack && it.playerColor != myColor && it.trackIndex == checkIndex
            }
            if (hasEnemy) return true
        }
        return false
    }
}
