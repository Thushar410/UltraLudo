package com.thusharkh.ultraludo.ui.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import com.thusharkh.ultraludo.game.model.BoardPath
import com.thusharkh.ultraludo.game.model.BoardPoint
import com.thusharkh.ultraludo.game.model.GridPos
import com.thusharkh.ultraludo.game.model.PlayerColor
import com.thusharkh.ultraludo.game.model.Token
import com.thusharkh.ultraludo.game.model.TokenState
import com.thusharkh.ultraludo.ui.theme.BoardCellBorder
import com.thusharkh.ultraludo.ui.theme.BoardPathCell
import com.thusharkh.ultraludo.ui.theme.GoldDark
import com.thusharkh.ultraludo.ui.theme.GoldLight
import com.thusharkh.ultraludo.ui.theme.GoldPrimary
import com.thusharkh.ultraludo.ui.theme.SafeCellStar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object LudoBoardRenderer {

    /**
     * Renders the complete, ultra-premium 15x15 Ludo board canvas
     */
    fun drawBoard(
        drawScope: DrawScope,
        boardSize: Float,
        activePlayer: PlayerColor? = null,
        activeGlow: Float = 0.8f
    ) {
        val cellSize = boardSize / 15f

        with(drawScope) {
            // 1. Outer Luxury Frame Shadow and Bevel
            drawRoundRect(
                color = Color(0x99000000),
                topLeft = Offset(4f, 6f),
                size = Size(boardSize, boardSize),
                cornerRadius = CornerRadius(28f, 28f)
            )
            drawRoundRect(
                brush = Brush.linearGradient(
                    listOf(Color(0xFF222F47), Color(0xFF0F1728), Color(0xFF0A0F1D))
                ),
                topLeft = Offset.Zero,
                size = Size(boardSize, boardSize),
                cornerRadius = CornerRadius(24f, 24f)
            )

            // 2. Outer Golden Edge Rim
            drawRoundRect(
                brush = Brush.linearGradient(
                    listOf(GoldLight, GoldPrimary, GoldDark, GoldPrimary)
                ),
                topLeft = Offset.Zero,
                size = Size(boardSize, boardSize),
                cornerRadius = CornerRadius(24f, 24f),
                style = Stroke(width = 3.5f)
            )

            // 3. Draw Track Cells Background (Middle cross arms)
            drawTracks(cellSize)

            // 4. Draw 4 Player Yards
            drawPlayerYard(
                color = PlayerColor.RED,
                topRow = 0, leftCol = 0,
                cellSize = cellSize,
                isActive = activePlayer == PlayerColor.RED,
                activeGlow = activeGlow
            )
            drawPlayerYard(
                color = PlayerColor.GREEN,
                topRow = 0, leftCol = 9,
                cellSize = cellSize,
                isActive = activePlayer == PlayerColor.GREEN,
                activeGlow = activeGlow
            )
            drawPlayerYard(
                color = PlayerColor.YELLOW,
                topRow = 9, leftCol = 9,
                cellSize = cellSize,
                isActive = activePlayer == PlayerColor.YELLOW,
                activeGlow = activeGlow
            )
            drawPlayerYard(
                color = PlayerColor.BLUE,
                topRow = 9, leftCol = 0,
                cellSize = cellSize,
                isActive = activePlayer == PlayerColor.BLUE,
                activeGlow = activeGlow
            )

            // 5. Draw 4 Center Finishing Triangles
            drawCenterFinishingArea(cellSize)

            // 6. Draw 8 Golden Stars on Safe Cells
            drawSafeStars(cellSize)
        }
    }

    /**
     * Draws the cross track cells including colored home runs and starting cells
     */
    private fun DrawScope.drawTracks(cellSize: Float) {
        // Draw all 52 track cells
        BoardPath.TRACK_CELLS.forEachIndexed { index, pos ->
            val left = pos.col * cellSize
            val top = pos.row * cellSize

            // Determine cell background color
            val cellBg = when (index) {
                0 -> PlayerColor.RED.mainColor
                13 -> PlayerColor.GREEN.mainColor
                26 -> PlayerColor.YELLOW.mainColor
                39 -> PlayerColor.BLUE.mainColor
                else -> BoardPathCell
            }

            drawRoundRect(
                color = cellBg,
                topLeft = Offset(left + 1f, top + 1f),
                size = Size(cellSize - 2f, cellSize - 2f),
                cornerRadius = CornerRadius(4f, 4f)
            )

            drawRoundRect(
                color = BoardCellBorder,
                topLeft = Offset(left, top),
                size = Size(cellSize, cellSize),
                cornerRadius = CornerRadius(4f, 4f),
                style = Stroke(width = 1.2f)
            )
        }

        // Draw 5 Home Path cells for each player
        drawHomePathRun(PlayerColor.RED, BoardPath.RED_HOME_PATH, cellSize)
        drawHomePathRun(PlayerColor.GREEN, BoardPath.GREEN_HOME_PATH, cellSize)
        drawHomePathRun(PlayerColor.YELLOW, BoardPath.YELLOW_HOME_PATH, cellSize)
        drawHomePathRun(PlayerColor.BLUE, BoardPath.BLUE_HOME_PATH, cellSize)
    }

    private fun DrawScope.drawHomePathRun(
        player: PlayerColor,
        path: List<GridPos>,
        cellSize: Float
    ) {
        path.forEach { pos ->
            val left = pos.col * cellSize
            val top = pos.row * cellSize

            drawRoundRect(
                brush = Brush.linearGradient(
                    listOf(player.lightColor, player.mainColor, player.darkColor)
                ),
                topLeft = Offset(left + 1.5f, top + 1.5f),
                size = Size(cellSize - 3f, cellSize - 3f),
                cornerRadius = CornerRadius(6f, 6f)
            )

            drawRoundRect(
                color = GoldPrimary.copy(alpha = 0.5f),
                topLeft = Offset(left, top),
                size = Size(cellSize, cellSize),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(width = 1.2f)
            )
        }
    }

    /**
     * Draws a 6x6 player yard with nested ivory platform and 4 circular token nests
     */
    private fun DrawScope.drawPlayerYard(
        color: PlayerColor,
        topRow: Int,
        leftCol: Int,
        cellSize: Float,
        isActive: Boolean,
        activeGlow: Float
    ) {
        val yardSize = cellSize * 6f
        val left = leftCol * cellSize
        val top = topRow * cellSize

        // Yard background
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(color.lightColor, color.mainColor, color.darkColor),
                start = Offset(left, top),
                end = Offset(left + yardSize, top + yardSize)
            ),
            topLeft = Offset(left + 2f, top + 2f),
            size = Size(yardSize - 4f, yardSize - 4f),
            cornerRadius = CornerRadius(22f, 22f)
        )

        // Yard border (with active player pulsing glow)
        drawRoundRect(
            brush = if (isActive) {
                Brush.linearGradient(listOf(GoldLight, GoldPrimary, GoldDark))
            } else {
                Brush.linearGradient(listOf(Color(0x66FFFFFF), Color(0x22FFFFFF)))
            },
            topLeft = Offset(left + 2f, top + 2f),
            size = Size(yardSize - 4f, yardSize - 4f),
            cornerRadius = CornerRadius(22f, 22f),
            style = Stroke(width = if (isActive) 3.5f else 1.8f)
        )

        // Inner platform (luxury dark container with glass rim)
        val inset = cellSize * 0.9f
        val innerSize = yardSize - inset * 2f
        drawRoundRect(
            brush = Brush.linearGradient(
                listOf(Color(0xFF141D2E), Color(0xFF0C121D))
            ),
            topLeft = Offset(left + inset, top + inset),
            size = Size(innerSize, innerSize),
            cornerRadius = CornerRadius(18f, 18f)
        )
        drawRoundRect(
            color = color.mainColor.copy(alpha = 0.6f),
            topLeft = Offset(left + inset, top + inset),
            size = Size(innerSize, innerSize),
            cornerRadius = CornerRadius(18f, 18f),
            style = Stroke(width = 1.8f)
        )

        // 4 Token Nests inside the yard
        val slotRadius = cellSize * 0.65f
        val slots = when (color) {
            PlayerColor.RED -> BoardPath.RED_YARD_SLOTS
            PlayerColor.GREEN -> BoardPath.GREEN_YARD_SLOTS
            PlayerColor.YELLOW -> BoardPath.YELLOW_YARD_SLOTS
            PlayerColor.BLUE -> BoardPath.BLUE_YARD_SLOTS
        }

        slots.forEach { slot ->
            val cx = slot.x * cellSize
            val cy = slot.y * cellSize

            // Outer nest ring
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color.lightColor.copy(alpha = 0.35f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = slotRadius * 1.35f
                ),
                radius = slotRadius * 1.35f,
                center = Offset(cx, cy)
            )

            // Nest circle fill
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF26354D), Color(0xFF101726)),
                    center = Offset(cx, cy),
                    radius = slotRadius
                ),
                radius = slotRadius,
                center = Offset(cx, cy)
            )

            // Golden nest border
            drawCircle(
                brush = Brush.linearGradient(listOf(color.lightColor, color.mainColor)),
                radius = slotRadius,
                center = Offset(cx, cy),
                style = Stroke(width = 2.2f)
            )
        }
    }

    /**
     * Draws the 4 converging center triangles meeting in the middle
     */
    private fun DrawScope.drawCenterFinishingArea(cellSize: Float) {
        val cx = cellSize * 7.5f
        val cy = cellSize * 7.5f

        val c6 = cellSize * 6f
        val c9 = cellSize * 9f

        // Top triangle (Green)
        val greenPath = Path().apply {
            moveTo(c6, c6)
            lineTo(c9, c6)
            lineTo(cx, cy)
            close()
        }
        drawPath(
            path = greenPath,
            brush = Brush.verticalGradient(
                listOf(PlayerColor.GREEN.lightColor, PlayerColor.GREEN.mainColor)
            )
        )

        // Right triangle (Yellow)
        val yellowPath = Path().apply {
            moveTo(c9, c6)
            lineTo(c9, c9)
            lineTo(cx, cy)
            close()
        }
        drawPath(
            path = yellowPath,
            brush = Brush.horizontalGradient(
                listOf(PlayerColor.YELLOW.mainColor, PlayerColor.YELLOW.lightColor)
            )
        )

        // Bottom triangle (Blue)
        val bluePath = Path().apply {
            moveTo(c9, c9)
            lineTo(c6, c9)
            lineTo(cx, cy)
            close()
        }
        drawPath(
            path = bluePath,
            brush = Brush.verticalGradient(
                listOf(PlayerColor.BLUE.mainColor, PlayerColor.BLUE.lightColor)
            )
        )

        // Left triangle (Red)
        val redPath = Path().apply {
            moveTo(c6, c9)
            lineTo(c6, c6)
            lineTo(cx, cy)
            close()
        }
        drawPath(
            path = redPath,
            brush = Brush.horizontalGradient(
                listOf(PlayerColor.RED.lightColor, PlayerColor.RED.mainColor)
            )
        )

        // Golden center diamond/ring finishing point
        val centerSize = cellSize * 0.9f
        drawCircle(
            brush = Brush.radialGradient(
                listOf(GoldLight, GoldPrimary, GoldDark)
            ),
            radius = centerSize * 0.65f,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = Color.White,
            radius = centerSize * 0.65f,
            center = Offset(cx, cy),
            style = Stroke(width = 2f)
        )
    }

    /**
     * Draws the 8 golden stars on all official safe cells
     */
    private fun DrawScope.drawSafeStars(cellSize: Float) {
        BoardPath.SAFE_CELL_INDICES.forEach { trackIdx ->
            val pos = BoardPath.TRACK_CELLS[trackIdx]
            val cx = (pos.col + 0.5f) * cellSize
            val cy = (pos.row + 0.5f) * cellSize
            val starRadius = cellSize * 0.32f

            drawStar(
                center = Offset(cx, cy),
                radius = starRadius,
                fillColor = SafeCellStar,
                outlineColor = GoldDark
            )
        }
    }

    /**
     * Draws a 5-point golden star
     */
    private fun DrawScope.drawStar(
        center: Offset,
        radius: Float,
        fillColor: Color,
        outlineColor: Color
    ) {
        val innerRadius = radius * 0.45f
        val starPath = Path()
        val points = 5
        val angleStep = (2 * PI / points).toFloat()

        for (i in 0 until points) {
            val outerAngle = (i * angleStep - PI / 2).toFloat()
            val innerAngle = (outerAngle + angleStep / 2).toFloat()

            val ox = center.x + radius * cos(outerAngle)
            val oy = center.y + radius * sin(outerAngle)

            val ix = center.x + innerRadius * cos(innerAngle)
            val iy = center.y + innerRadius * sin(innerAngle)

            if (i == 0) {
                starPath.moveTo(ox, oy)
            } else {
                starPath.lineTo(ox, oy)
            }
            starPath.lineTo(ix, iy)
        }
        starPath.close()

        drawPath(path = starPath, color = fillColor, style = Fill)
        drawPath(path = starPath, color = outlineColor, style = Stroke(width = 1.5f))
    }

    /**
     * Draws all active tokens on the board with multi-token stacking logic
     */
    fun drawTokens(
        drawScope: DrawScope,
        tokens: List<Token>,
        boardSize: Float,
        highlightPulse: Float = 1f,
        animatingToken: Pair<PlayerColor, Int>? = null,
        animatingPos: BoardPoint? = null,
        animatingHopScale: Float = 1f
    ) {
        val cellSize = boardSize / 15f

        // Group tokens by their board position so tokens on the same cell can be arranged neatly
        val tokensByPosition = tokens.groupBy { token ->
            when (token.state) {
                TokenState.YARD -> "YARD_${token.playerColor}_${token.id}"
                TokenState.TRACK -> "TRACK_${token.trackIndex}"
                TokenState.HOME_PATH -> "HOME_${token.playerColor}_${token.homePathIndex}"
                TokenState.FINISHED -> "FINISHED_${token.playerColor}"
            }
        }

        with(drawScope) {
            tokensByPosition.forEach { (_, cellTokens) ->
                val count = cellTokens.size
                cellTokens.forEachIndexed { index, token ->
                    val isThisTokenAnimating = animatingToken != null &&
                            token.playerColor == animatingToken.first &&
                            token.id == animatingToken.second

                    val basePoint = if (isThisTokenAnimating && animatingPos != null) {
                        animatingPos
                    } else {
                        BoardPath.getTokenBoardPosition(token)
                    }

                    val basePixelX = basePoint.x * cellSize
                    val basePixelY = basePoint.y * cellSize

                    // Compute non-overlapping offset for multi-token occupancy
                    val (offsetX, offsetY, tokenScale) = if (isThisTokenAnimating) {
                        Triple(0f, 0f, 1f)
                    } else {
                        computeTokenOffset(
                            index = index,
                            totalCount = count,
                            cellSize = cellSize
                        )
                    }

                    val finalX = basePixelX + offsetX
                    val finalY = basePixelY + offsetY
                    val dynamicScale = if (isThisTokenAnimating) tokenScale * animatingHopScale else tokenScale
                    val tokenRadius = (cellSize * 0.38f) * dynamicScale

                    draw3DToken(
                        center = Offset(finalX, finalY),
                        radius = tokenRadius,
                        token = token,
                        isHighlighted = token.isHighlighted,
                        highlightPulse = highlightPulse
                    )
                }
            }
        }
    }

    /**
     * Computes multi-token sub-cell offset to avoid overlapping
     */
    private fun computeTokenOffset(
        index: Int,
        totalCount: Int,
        cellSize: Float
    ): Triple<Float, Float, Float> {
        val d = cellSize * 0.18f
        return when (totalCount) {
            1 -> Triple(0f, 0f, 1f)
            2 -> {
                val sign = if (index == 0) -1f else 1f
                Triple(sign * d, 0f, 0.82f)
            }
            3 -> {
                when (index) {
                    0 -> Triple(0f, -d, 0.72f)
                    1 -> Triple(-d, d * 0.8f, 0.72f)
                    else -> Triple(d, d * 0.8f, 0.72f)
                }
            }
            else -> {
                val dx = if (index % 2 == 0) -d else d
                val dy = if (index < 2) -d else d
                Triple(dx, dy, 0.65f)
            }
        }
    }

    /**
     * Draws an individual 3D token on the board
     */
    private fun DrawScope.draw3DToken(
        center: Offset,
        radius: Float,
        token: Token,
        isHighlighted: Boolean,
        highlightPulse: Float
    ) {
        val color = token.playerColor

        // 1. Legal Move Glowing Halo (Pulsing ring)
        if (isHighlighted) {
            drawCircle(
                color = GoldPrimary.copy(alpha = 0.45f * highlightPulse),
                radius = radius * 1.7f * highlightPulse,
                center = center
            )
            drawCircle(
                color = GoldLight,
                radius = radius * 1.35f,
                center = center,
                style = Stroke(width = 2.5f)
            )
        }

        // 2. Base Drop Shadow
        drawOval(
            color = Color(0x99000000),
            topLeft = Offset(center.x - radius * 0.95f, center.y + radius * 0.25f),
            size = Size(radius * 1.9f, radius * 0.75f)
        )

        // 3. Lower Tier Base Rim
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color.lightColor, color.mainColor, color.darkColor),
                center = Offset(center.x - radius * 0.2f, center.y - radius * 0.2f),
                radius = radius * 1.2f
            ),
            radius = radius,
            center = center
        )

        // 4. Golden Rim on Token Base
        drawCircle(
            brush = Brush.linearGradient(listOf(GoldLight, GoldPrimary, GoldDark)),
            radius = radius,
            center = center,
            style = Stroke(width = 1.8f)
        )

        // 5. Upper Sphere Head
        val headRadius = radius * 0.68f
        val headCenter = Offset(center.x, center.y - radius * 0.12f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color.lightColor, color.mainColor, color.darkColor),
                center = Offset(headCenter.x - headRadius * 0.35f, headCenter.y - headRadius * 0.35f),
                radius = headRadius * 1.15f
            ),
            radius = headRadius,
            center = headCenter
        )

        // 6. Specular Highlight Glint
        drawCircle(
            color = Color(0xEEFFFFFF),
            radius = headRadius * 0.28f,
            center = Offset(headCenter.x - headRadius * 0.35f, headCenter.y - headRadius * 0.35f)
        )
    }
}
