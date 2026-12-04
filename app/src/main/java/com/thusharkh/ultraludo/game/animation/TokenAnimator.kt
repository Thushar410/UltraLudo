package com.thusharkh.ultraludo.game.animation

import com.thusharkh.ultraludo.game.model.BoardPath
import com.thusharkh.ultraludo.game.model.BoardPoint
import com.thusharkh.ultraludo.game.model.PlayerColor
import com.thusharkh.ultraludo.game.model.Token
import com.thusharkh.ultraludo.game.model.TokenState
import com.thusharkh.ultraludo.game.rules.LudoRules

object TokenAnimator {

    /**
     * Calculates the sequence of BoardPoint waypoints for a step-by-step movement
     */
    fun calculateMoveWaypoints(
        token: Token,
        diceValue: Int
    ): List<BoardPoint> {
        val waypoints = mutableListOf<BoardPoint>()
        val startPoint = BoardPath.getTokenBoardPosition(token)
        waypoints.add(startPoint)

        if (token.state == TokenState.YARD) {
            // Step 1: Hop out of yard onto player's start track cell
            val startGridPos = BoardPath.TRACK_CELLS[token.playerColor.startTrackIndex]
            waypoints.add(BoardPoint(startGridPos.col + 0.5f, startGridPos.row + 0.5f))
            return waypoints
        }

        // Stepping along track or private home path
        var currentStep = token.stepCount
        var currentTrackIndex = token.trackIndex

        for (step in 1..diceValue) {
            currentStep += 1

            if (currentStep <= LudoRules.STEPS_TO_HOME_PATH) {
                // Moving on outer 52-cell track
                currentTrackIndex = (currentTrackIndex + 1) % LudoRules.TRACK_LENGTH
                val gridPos = BoardPath.TRACK_CELLS[currentTrackIndex]
                waypoints.add(BoardPoint(gridPos.col + 0.5f, gridPos.row + 0.5f))
            } else if (currentStep < LudoRules.TOTAL_STEPS_TO_FINISH) {
                // Moving in private 5-cell home path
                val homeIndex = currentStep - LudoRules.STEPS_TO_HOME_PATH - 1
                val homePath = BoardPath.getHomePath(token.playerColor)
                if (homeIndex in homePath.indices) {
                    val gridPos = homePath[homeIndex]
                    waypoints.add(BoardPoint(gridPos.col + 0.5f, gridPos.row + 0.5f))
                }
            } else if (currentStep == LudoRules.TOTAL_STEPS_TO_FINISH) {
                // Center triangle victory finish
                val finishPt = BoardPath.FINISH_POINTS[token.playerColor] ?: BoardPoint(7.0f, 7.0f)
                waypoints.add(finishPt)
            }
        }

        return waypoints
    }
}
