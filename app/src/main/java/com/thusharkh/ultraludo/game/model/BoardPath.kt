package com.thusharkh.ultraludo.game.model

/**
 * Mathematical path definition and coordinate lookup for the 15x15 Ludo board
 */
object BoardPath {

    /**
     * 52-cell outer track coordinates in clockwise order starting from Red's first cell (index 0)
     */
    val TRACK_CELLS: List<GridPos> = listOf(
        // Red Starting Arm going East (0..4)
        GridPos(6, 1), GridPos(6, 2), GridPos(6, 3), GridPos(6, 4), GridPos(6, 5),
        // North up left side of Top Arm (5..10)
        GridPos(5, 6), GridPos(4, 6), GridPos(3, 6), GridPos(2, 6), GridPos(1, 6), GridPos(0, 6),
        // Top cap (11..12)
        GridPos(0, 7), GridPos(0, 8),
        // South down right side of Top Arm - 13 is Green Start (13..17)
        GridPos(1, 8), GridPos(2, 8), GridPos(3, 8), GridPos(4, 8), GridPos(5, 8),
        // East across top side of Right Arm (18..23)
        GridPos(6, 9), GridPos(6, 10), GridPos(6, 11), GridPos(6, 12), GridPos(6, 13), GridPos(6, 14),
        // Right cap (24..25)
        GridPos(7, 14), GridPos(8, 14),
        // West across bottom side of Right Arm - 26 is Yellow Start (26..30)
        GridPos(8, 13), GridPos(8, 12), GridPos(8, 11), GridPos(8, 10), GridPos(8, 9),
        // South down right side of Bottom Arm (31..36)
        GridPos(9, 8), GridPos(10, 8), GridPos(11, 8), GridPos(12, 8), GridPos(13, 8), GridPos(14, 8),
        // Bottom cap (37..38)
        GridPos(14, 7), GridPos(14, 6),
        // North up left side of Bottom Arm - 39 is Blue Start (39..43)
        GridPos(13, 6), GridPos(12, 6), GridPos(11, 6), GridPos(10, 6), GridPos(9, 6),
        // West across bottom side of Left Arm (44..49)
        GridPos(8, 5), GridPos(8, 4), GridPos(8, 3), GridPos(8, 2), GridPos(8, 1), GridPos(8, 0),
        // Left cap (50..51)
        GridPos(7, 0), GridPos(6, 0)
    )

    /**
     * 8 Safe cell track indices where tokens cannot be captured
     */
    val SAFE_CELL_INDICES: Set<Int> = setOf(0, 8, 13, 21, 26, 34, 39, 47)

    /**
     * Private 5-cell Home Paths leading to the center triangle finish
     */
    val RED_HOME_PATH: List<GridPos> = listOf(
        GridPos(7, 1), GridPos(7, 2), GridPos(7, 3), GridPos(7, 4), GridPos(7, 5)
    )

    val GREEN_HOME_PATH: List<GridPos> = listOf(
        GridPos(1, 7), GridPos(2, 7), GridPos(3, 7), GridPos(4, 7), GridPos(5, 7)
    )

    val YELLOW_HOME_PATH: List<GridPos> = listOf(
        GridPos(7, 13), GridPos(7, 12), GridPos(7, 11), GridPos(7, 10), GridPos(7, 9)
    )

    val BLUE_HOME_PATH: List<GridPos> = listOf(
        GridPos(13, 7), GridPos(12, 7), GridPos(11, 7), GridPos(10, 7), GridPos(9, 7)
    )

    /**
     * Continuous grid positions for the 4 token slots inside each player's yard
     */
    val RED_YARD_SLOTS = listOf(
        BoardPoint(1.5f, 1.5f), BoardPoint(3.5f, 1.5f),
        BoardPoint(1.5f, 3.5f), BoardPoint(3.5f, 3.5f)
    )

    val GREEN_YARD_SLOTS = listOf(
        BoardPoint(10.5f, 1.5f), BoardPoint(12.5f, 1.5f),
        BoardPoint(10.5f, 3.5f), BoardPoint(12.5f, 3.5f)
    )

    val YELLOW_YARD_SLOTS = listOf(
        BoardPoint(10.5f, 10.5f), BoardPoint(12.5f, 10.5f),
        BoardPoint(10.5f, 12.5f), BoardPoint(12.5f, 12.5f)
    )

    val BLUE_YARD_SLOTS = listOf(
        BoardPoint(1.5f, 10.5f), BoardPoint(3.5f, 10.5f),
        BoardPoint(1.5f, 12.5f), BoardPoint(3.5f, 12.5f)
    )

    /**
     * Center finish triangle coordinate for each player
     */
    val FINISH_POINTS = mapOf(
        PlayerColor.RED to BoardPoint(6.2f, 7.0f),
        PlayerColor.GREEN to BoardPoint(7.0f, 6.2f),
        PlayerColor.YELLOW to BoardPoint(7.8f, 7.0f),
        PlayerColor.BLUE to BoardPoint(7.0f, 7.8f)
    )

    fun isSafeCell(trackIndex: Int): Boolean = trackIndex in SAFE_CELL_INDICES

    fun getHomePath(color: PlayerColor): List<GridPos> = when (color) {
        PlayerColor.RED -> RED_HOME_PATH
        PlayerColor.GREEN -> GREEN_HOME_PATH
        PlayerColor.YELLOW -> YELLOW_HOME_PATH
        PlayerColor.BLUE -> BLUE_HOME_PATH
    }

    fun getYardSlot(color: PlayerColor, tokenId: Int): BoardPoint = when (color) {
        PlayerColor.RED -> RED_YARD_SLOTS[tokenId % 4]
        PlayerColor.GREEN -> GREEN_YARD_SLOTS[tokenId % 4]
        PlayerColor.YELLOW -> YELLOW_YARD_SLOTS[tokenId % 4]
        PlayerColor.BLUE -> BLUE_YARD_SLOTS[tokenId % 4]
    }

    /**
     * Converts a token's state to continuous board coordinates (grid units 0..15)
     */
    fun getTokenBoardPosition(token: Token): BoardPoint {
        return when (token.state) {
            TokenState.YARD -> getYardSlot(token.playerColor, token.id)
            TokenState.TRACK -> {
                val gridPos = TRACK_CELLS[token.trackIndex % 52]
                BoardPoint(gridPos.col + 0.5f, gridPos.row + 0.5f)
            }
            TokenState.HOME_PATH -> {
                val path = getHomePath(token.playerColor)
                val safeIdx = token.homePathIndex.coerceIn(0, path.size - 1)
                val gridPos = path[safeIdx]
                BoardPoint(gridPos.col + 0.5f, gridPos.row + 0.5f)
            }
            TokenState.FINISHED -> FINISH_POINTS[token.playerColor] ?: BoardPoint(7.0f, 7.0f)
        }
    }
}
