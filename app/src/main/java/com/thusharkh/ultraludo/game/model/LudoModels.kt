package com.thusharkh.ultraludo.game.model

import androidx.compose.ui.graphics.Color
import com.thusharkh.ultraludo.ui.theme.LudoBlue
import com.thusharkh.ultraludo.ui.theme.LudoBlueDark
import com.thusharkh.ultraludo.ui.theme.LudoBlueLight
import com.thusharkh.ultraludo.ui.theme.LudoGreen
import com.thusharkh.ultraludo.ui.theme.LudoGreenDark
import com.thusharkh.ultraludo.ui.theme.LudoGreenLight
import com.thusharkh.ultraludo.ui.theme.LudoRed
import com.thusharkh.ultraludo.ui.theme.LudoRedDark
import com.thusharkh.ultraludo.ui.theme.LudoRedLight
import com.thusharkh.ultraludo.ui.theme.LudoYellow
import com.thusharkh.ultraludo.ui.theme.LudoYellowDark
import com.thusharkh.ultraludo.ui.theme.LudoYellowLight

/**
 * The 4 player colors in classic clockwise Ludo order:
 * RED -> GREEN -> YELLOW -> BLUE
 */
enum class PlayerColor(
    val title: String,
    val lightColor: Color,
    val mainColor: Color,
    val darkColor: Color,
    val startTrackIndex: Int,
    val homeEntryIndex: Int
) {
    RED(
        title = "Red",
        lightColor = LudoRedLight,
        mainColor = LudoRed,
        darkColor = LudoRedDark,
        startTrackIndex = 0,
        homeEntryIndex = 50
    ),
    GREEN(
        title = "Green",
        lightColor = LudoGreenLight,
        mainColor = LudoGreen,
        darkColor = LudoGreenDark,
        startTrackIndex = 13,
        homeEntryIndex = 11
    ),
    YELLOW(
        title = "Yellow",
        lightColor = LudoYellowLight,
        mainColor = LudoYellow,
        darkColor = LudoYellowDark,
        startTrackIndex = 26,
        homeEntryIndex = 24
    ),
    BLUE(
        title = "Blue",
        lightColor = LudoBlueLight,
        mainColor = LudoBlue,
        darkColor = LudoBlueDark,
        startTrackIndex = 39,
        homeEntryIndex = 37
    );

    fun next(): PlayerColor = when (this) {
        RED -> GREEN
        GREEN -> YELLOW
        YELLOW -> BLUE
        BLUE -> RED
    }
}

/**
 * State of an individual token
 */
enum class TokenState {
    YARD,        // Inside the home base yard
    TRACK,       // Moving along the 52-cell common outer track
    HOME_PATH,   // Moving in the player's 5-cell private home column
    FINISHED     // Reached the center victory triangle
}

/**
 * Token data model
 */
data class Token(
    val id: Int,                         // 0 to 3
    val playerColor: PlayerColor,
    val state: TokenState = TokenState.YARD,
    val trackIndex: Int = -1,            // 0..51 when on common track
    val homePathIndex: Int = -1,         // 0..4 when on private home path
    val stepCount: Int = 0,              // 0..56 (0 = yard, 1 = start, 56 = finished)
    val isHighlighted: Boolean = false   // True when this token has a legal move
) {
    val isAtYard: Boolean get() = state == TokenState.YARD
    val isOnTrack: Boolean get() = state == TokenState.TRACK
    val isInHomePath: Boolean get() = state == TokenState.HOME_PATH
    val isFinished: Boolean get() = state == TokenState.FINISHED
}

/**
 * Represents a discrete grid coordinate on the 15x15 board
 */
data class GridPos(
    val row: Int,
    val col: Int
)

/**
 * Continuous float coordinate for smooth rendering and sub-cell centering
 */
data class BoardPoint(
    val x: Float,
    val y: Float
)
