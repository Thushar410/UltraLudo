package com.thusharkh.ultraludo.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.thusharkh.ultraludo.ui.theme.BoardCellBorder
import com.thusharkh.ultraludo.ui.theme.BoardPathCell
import com.thusharkh.ultraludo.ui.theme.GoldDark
import com.thusharkh.ultraludo.ui.theme.GoldLight
import com.thusharkh.ultraludo.ui.theme.GoldPrimary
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

enum class PlayerRealm(
    val title: String,
    val lightColor: Color,
    val mainColor: Color,
    val darkColor: Color
) {
    RED("Red Realm", LudoRedLight, LudoRed, LudoRedDark),
    GREEN("Green Realm", LudoGreenLight, LudoGreen, LudoGreenDark),
    YELLOW("Yellow Realm", LudoYellowLight, LudoYellow, LudoYellowDark),
    BLUE("Blue Realm", LudoBlueLight, LudoBlue, LudoBlueDark)
}

@Composable
fun LudoTokenView(
    realm: PlayerRealm,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        drawRealisticToken(
            realm = realm,
            size = this.size
        )
    }
}

/**
 * Draws a realistic 3D luxury Ludo pawn
 */
fun DrawScope.drawRealisticToken(
    realm: PlayerRealm,
    size: Size
) {
    val w = size.width
    val h = size.height
    val cx = w / 2f

    // 1. Base drop shadow
    drawOval(
        color = Color(0x77000000),
        topLeft = Offset(cx - w * 0.38f, h * 0.82f),
        size = Size(w * 0.76f, h * 0.16f)
    )

    // 2. Base pedestal ring
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(realm.lightColor, realm.mainColor, realm.darkColor),
            center = Offset(cx, h * 0.84f),
            radius = w * 0.4f
        ),
        topLeft = Offset(cx - w * 0.34f, h * 0.72f),
        size = Size(w * 0.68f, h * 0.22f)
    )
    drawOval(
        color = Color(0x66FFFFFF),
        topLeft = Offset(cx - w * 0.34f, h * 0.72f),
        size = Size(w * 0.68f, h * 0.22f),
        style = Stroke(width = 1.2f)
    )

    // 3. Middle body / waist curve
    val bodyPath = Path().apply {
        moveTo(cx - w * 0.24f, h * 0.74f)
        cubicTo(
            cx - w * 0.18f, h * 0.52f,
            cx - w * 0.12f, h * 0.38f,
            cx - w * 0.16f, h * 0.32f
        )
        lineTo(cx + w * 0.16f, h * 0.32f)
        cubicTo(
            cx + w * 0.12f, h * 0.38f,
            cx + w * 0.18f, h * 0.52f,
            cx + w * 0.24f, h * 0.74f
        )
        close()
    }
    drawPath(
        path = bodyPath,
        brush = Brush.linearGradient(
            colors = listOf(realm.lightColor, realm.mainColor, realm.darkColor),
            start = Offset(cx - w * 0.2f, h * 0.32f),
            end = Offset(cx + w * 0.2f, h * 0.74f)
        )
    )

    // 4. Spherical head with jewel specular highlight
    val headRadius = w * 0.23f
    val headCenter = Offset(cx, h * 0.27f)

    // Outer glow for head
    drawCircle(
        color = realm.mainColor.copy(alpha = 0.4f),
        radius = headRadius * 1.25f,
        center = headCenter
    )

    // Head sphere
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(realm.lightColor, realm.mainColor, realm.darkColor),
            center = Offset(headCenter.x - headRadius * 0.35f, headCenter.y - headRadius * 0.35f),
            radius = headRadius * 1.15f
        ),
        radius = headRadius,
        center = headCenter
    )

    // Golden crown ring beneath the head
    drawRoundRect(
        brush = Brush.linearGradient(listOf(GoldLight, GoldPrimary, GoldDark)),
        topLeft = Offset(cx - w * 0.14f, h * 0.31f),
        size = Size(w * 0.28f, h * 0.06f),
        cornerRadius = CornerRadius(4f, 4f)
    )

    // Specular highlight spot
    drawCircle(
        color = Color(0xEEFFFFFF),
        radius = headRadius * 0.26f,
        center = Offset(headCenter.x - headRadius * 0.35f, headCenter.y - headRadius * 0.35f)
    )
}

/**
 * Animated decorative Ludo Board hero preview for the Main Menu
 */
@Composable
fun DecorativeBoardPreview(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "BoardPreviewAnim")
    val diceRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "DiceRotate"
    )
    val floatPulse by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "FloatPulse"
    )

    Box(
        modifier = modifier
            .size(200.dp)
            .shadow(16.dp, RoundedCornerShape(28.dp), ambientColor = GoldPrimary.copy(alpha = 0.3f))
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xFF0F172A))
            .border(2.dp, Brush.linearGradient(listOf(GoldPrimary, GoldDark, BoardCellBorder)), RoundedCornerShape(28.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val halfW = w / 2f
            val halfH = h / 2f

            // Red Home (Top Left)
            drawRoundRect(
                brush = Brush.linearGradient(listOf(LudoRedLight, LudoRed, LudoRedDark)),
                topLeft = Offset(12f, 12f),
                size = Size(halfW - 20f, halfH - 20f),
                cornerRadius = CornerRadius(16f, 16f)
            )

            // Green Home (Top Right)
            drawRoundRect(
                brush = Brush.linearGradient(listOf(LudoGreenLight, LudoGreen, LudoGreenDark)),
                topLeft = Offset(halfW + 8f, 12f),
                size = Size(halfW - 20f, halfH - 20f),
                cornerRadius = CornerRadius(16f, 16f)
            )

            // Yellow Home (Bottom Right)
            drawRoundRect(
                brush = Brush.linearGradient(listOf(LudoYellowLight, LudoYellow, LudoYellowDark)),
                topLeft = Offset(halfW + 8f, halfH + 8f),
                size = Size(halfW - 20f, halfH - 20f),
                cornerRadius = CornerRadius(16f, 16f)
            )

            // Blue Home (Bottom Left)
            drawRoundRect(
                brush = Brush.linearGradient(listOf(LudoBlueLight, LudoBlue, LudoBlueDark)),
                topLeft = Offset(12f, halfH + 8f),
                size = Size(halfW - 20f, halfH - 20f),
                cornerRadius = CornerRadius(16f, 16f)
            )

            // Center Board Crossroads
            drawRect(
                color = BoardPathCell,
                topLeft = Offset(halfW - 30f, 12f),
                size = Size(60f, h - 24f)
            )
            drawRect(
                color = BoardPathCell,
                topLeft = Offset(12f, halfH - 30f),
                size = Size(w - 24f, 60f)
            )

            // Center Golden Triangle Finish Diamond
            val centerDiamond = Path().apply {
                moveTo(halfW, halfH - 28f)
                lineTo(halfW + 28f, halfH)
                lineTo(halfW, halfH + 28f)
                lineTo(halfW - 28f, halfH)
                close()
            }
            drawPath(
                path = centerDiamond,
                brush = Brush.radialGradient(listOf(GoldLight, GoldPrimary, GoldDark))
            )
        }

        // Center Rotating Golden Mini-Dice
        Box(
            modifier = Modifier
                .size(44.dp)
                .offset(y = 0.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                rotate(diceRotation) {
                    val ds = size.width * 0.72f
                    val left = (size.width - ds) / 2f
                    val top = (size.height - ds) / 2f

                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(Color(0xFF283652), Color(0xFF141D2D))),
                        topLeft = Offset(left, top),
                        size = Size(ds, ds),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(GoldLight, GoldPrimary)),
                        topLeft = Offset(left, top),
                        size = Size(ds, ds),
                        cornerRadius = CornerRadius(10f, 10f),
                        style = Stroke(width = 2f)
                    )
                    // Center golden pip
                    drawCircle(
                        color = GoldPrimary,
                        radius = 4.5f,
                        center = Offset(size.width / 2f, size.height / 2f)
                    )
                }
            }
        }
    }
}
