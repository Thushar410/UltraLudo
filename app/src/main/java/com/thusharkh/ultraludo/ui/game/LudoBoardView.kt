package com.thusharkh.ultraludo.ui.game

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.thusharkh.ultraludo.game.animation.GameParticleSystem
import com.thusharkh.ultraludo.game.model.BoardPath
import com.thusharkh.ultraludo.game.model.BoardPoint
import com.thusharkh.ultraludo.game.model.PlayerColor
import com.thusharkh.ultraludo.game.model.Token
import kotlin.math.min
import kotlin.math.sqrt

@Composable
fun LudoBoardView(
    tokens: List<Token>,
    activePlayer: PlayerColor? = null,
    onTokenClicked: (Token) -> Unit = {},
    animatingToken: Pair<PlayerColor, Int>? = null,
    animatingPos: BoardPoint? = null,
    animatingHopScale: Float = 1f,
    particleSystem: GameParticleSystem? = null,
    modifier: Modifier = Modifier
) {
    // 60 FPS breathing pulse for legal moves and active player aura
    val infiniteTransition = rememberInfiniteTransition(label = "BoardLoop")
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "TokenPulse"
    )

    // Continuous tick driver for particle rendering when active
    val particleTick by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ParticleTick"
    )

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val boardDim = if (maxHeight > 100.dp && maxHeight < maxWidth) maxHeight else maxWidth

        Box(
            modifier = Modifier
                .size(boardDim)
                .aspectRatio(1f),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                .pointerInput(tokens, animatingToken) {
                    if (animatingToken == null) {
                        detectTapGestures { tapOffset ->
                            val boardSize = min(size.width, size.height).toFloat()
                            val cellSize = boardSize / 15f
                            val hitRadius = cellSize * 0.75f

                            var closestToken: Token? = null
                            var minDistance = Float.MAX_VALUE

                            tokens.forEach { token ->
                                val pt = BoardPath.getTokenBoardPosition(token)
                                val tokenPixelX = pt.x * cellSize
                                val tokenPixelY = pt.y * cellSize

                                val dx = tapOffset.x - tokenPixelX
                                val dy = tapOffset.y - tokenPixelY
                                val dist = sqrt(dx * dx + dy * dy)

                                if (dist < hitRadius && dist < minDistance) {
                                    minDistance = dist
                                    closestToken = token
                                }
                            }

                            closestToken?.let { onTokenClicked(it) }
                        }
                    }
                }
        ) {
            val boardSize = min(size.width, size.height)

            // 1. Draw full board layout
            LudoBoardRenderer.drawBoard(
                drawScope = this,
                boardSize = boardSize,
                activePlayer = activePlayer,
                activeGlow = pulseGlow
            )

            // 2. Draw all player tokens with stacking, highlights, and active animated token
            LudoBoardRenderer.drawTokens(
                drawScope = this,
                tokens = tokens,
                boardSize = boardSize,
                highlightPulse = pulseGlow,
                animatingToken = animatingToken,
                animatingPos = animatingPos,
                animatingHopScale = animatingHopScale
            )

            // 3. Render any active particles (capture sparks / finish starbursts)
            particleSystem?.let { ps ->
                ps.update(boardSize)
                ps.render(this)
            }
        }
    }
}
}
