package com.thusharkh.ultraludo.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thusharkh.ultraludo.game.model.PlayerColor
import com.thusharkh.ultraludo.ui.theme.GoldDark
import com.thusharkh.ultraludo.ui.theme.GoldLight
import com.thusharkh.ultraludo.ui.theme.GoldPrimary
import com.thusharkh.ultraludo.ui.theme.SurfaceDark
import com.thusharkh.ultraludo.ui.theme.SurfaceGlass
import com.thusharkh.ultraludo.ui.theme.TextGold
import com.thusharkh.ultraludo.ui.theme.TextMuted
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun LudoDiceView(
    diceValue: Int?,
    playerColor: PlayerColor,
    isRolling: Boolean,
    canRoll: Boolean,
    onRollRequested: () -> Unit,
    modifier: Modifier = Modifier,
    diceSize: Dp = 80.dp
) {
    var displayValue by remember { mutableIntStateOf(diceValue ?: 1) }
    val diceRotation = remember { Animatable(0f) }
    val diceScale = remember { Animatable(1f) }
    val diceOffsetY = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    // Breathing pulse when waiting for player to tap and roll
    val infiniteTransition = rememberInfiniteTransition(label = "DiceWaitingLoop")
    val idlePulse by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "IdlePulse"
    )
    val idleGlow by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "IdleGlow"
    )

    // Handle physical rolling animation sequence
    LaunchedEffect(isRolling) {
        if (isRolling) {
            // Rapid face shuffling for 650ms while spinning
            val shuffleJob = launch {
                while (true) {
                    displayValue = Random.nextInt(6) + 1
                    delay(60)
                }
            }

            // High velocity rotation & bounce
            launch {
                diceRotation.animateTo(
                    targetValue = diceRotation.value + 720f,
                    animationSpec = tween(650, easing = FastOutSlowInEasing)
                )
            }
            launch {
                diceOffsetY.animateTo(-24f, tween(250, easing = FastOutSlowInEasing))
                diceOffsetY.animateTo(0f, tween(400, easing = FastOutSlowInEasing))
            }
            launch {
                diceScale.animateTo(1.22f, tween(250))
                diceScale.animateTo(0.92f, tween(250))
                diceScale.animateTo(1f, tween(150))
            }

            delay(650)
            shuffleJob.cancel()
            // Settle on actual outcome
            if (diceValue != null) {
                displayValue = diceValue
            }
        } else if (diceValue != null) {
            displayValue = diceValue
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(diceSize + 24.dp)
                .offset(y = diceOffsetY.value.dp)
                .scale(if (canRoll && !isRolling) idlePulse else diceScale.value),
            contentAlignment = Alignment.Center
        ) {
            // Outer Glowing Halo when active
            if (canRoll || isRolling) {
                Box(
                    modifier = Modifier
                        .size(diceSize + 16.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    playerColor.mainColor.copy(alpha = if (isRolling) 0.8f else idleGlow * 0.5f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }

            // 3D Metallic Dice Body
            Box(
                modifier = Modifier
                    .size(diceSize)
                    .shadow(
                        elevation = if (canRoll) 12.dp else 4.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = playerColor.mainColor.copy(alpha = 0.5f),
                        spotColor = GoldPrimary.copy(alpha = 0.6f)
                    )
                    .clip(RoundedCornerShape(20.dp))
                    .background(SurfaceDark)
                    .border(
                        width = if (canRoll) 2.5.dp else 1.5.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                playerColor.lightColor,
                                GoldPrimary,
                                playerColor.darkColor
                            )
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable(
                        enabled = canRoll && !isRolling,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        onRollRequested()
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    rotate(diceRotation.value) {
                        drawDiceFace(
                            faceValue = displayValue,
                            pipColor = playerColor.mainColor,
                            pipGlowColor = playerColor.lightColor
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Badge / Tap Prompt
        if (canRoll && !isRolling) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        Brush.linearGradient(listOf(GoldPrimary, GoldDark))
                    )
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "TAP TO ROLL",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = Color.Black
                )
            }
        } else if (isRolling) {
            Text(
                text = "ROLLING...",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = GoldLight
            )
        } else if (diceValue != null) {
            Text(
                text = "ROLLED $diceValue",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp,
                color = if (diceValue == 6) GoldLight else Color.White
            )
        }
    }
}

/**
 * Draws the 3D dice face and jewel pips corresponding to 1..6
 */
private fun DrawScope.drawDiceFace(
    faceValue: Int,
    pipColor: Color,
    pipGlowColor: Color
) {
    val w = size.width
    val h = size.height

    // 1. Titanium Face Gradient with metallic diagonal sheen
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF25334E), Color(0xFF131B2B), Color(0xFF090D17)),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        ),
        topLeft = Offset.Zero,
        size = Size(w, h),
        cornerRadius = CornerRadius(20f, 20f)
    )

    // 2. Beveled Inner Rim
    drawRoundRect(
        color = Color(0x33FFFFFF),
        topLeft = Offset(2f, 2f),
        size = Size(w - 4f, h - 4f),
        cornerRadius = CornerRadius(18f, 18f),
        style = Stroke(width = 1.5f)
    )

    // 3. Specular Glass Arc Highlight (Top light reflection)
    drawArc(
        color = Color(0x28FFFFFF),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(4f, 4f),
        size = Size(w - 8f, h * 0.45f),
        style = Stroke(width = 2.5f)
    )

    // 4. Draw Pips according to value
    val pipRadius = w * 0.088f
    val pad = w * 0.25f
    val cx = w / 2f
    val cy = h / 2f
    val left = pad
    val right = w - pad
    val top = pad
    val bottom = h - pad

    when (faceValue) {
        1 -> {
            drawJewelPip(Offset(cx, cy), pipRadius * 1.35f, pipColor, pipGlowColor, isCenterSpecial = true)
        }
        2 -> {
            drawJewelPip(Offset(left, top), pipRadius, pipColor, pipGlowColor)
            drawJewelPip(Offset(right, bottom), pipRadius, pipColor, pipGlowColor)
        }
        3 -> {
            drawJewelPip(Offset(left, top), pipRadius, pipColor, pipGlowColor)
            drawJewelPip(Offset(cx, cy), pipRadius, pipColor, pipGlowColor)
            drawJewelPip(Offset(right, bottom), pipRadius, pipColor, pipGlowColor)
        }
        4 -> {
            drawJewelPip(Offset(left, top), pipRadius, pipColor, pipGlowColor)
            drawJewelPip(Offset(right, top), pipRadius, pipColor, pipGlowColor)
            drawJewelPip(Offset(left, bottom), pipRadius, pipColor, pipGlowColor)
            drawJewelPip(Offset(right, bottom), pipRadius, pipColor, pipGlowColor)
        }
        5 -> {
            drawJewelPip(Offset(left, top), pipRadius, pipColor, pipGlowColor)
            drawJewelPip(Offset(right, top), pipRadius, pipColor, pipGlowColor)
            drawJewelPip(Offset(cx, cy), pipRadius * 1.15f, pipColor, pipGlowColor, isCenterSpecial = true)
            drawJewelPip(Offset(left, bottom), pipRadius, pipColor, pipGlowColor)
            drawJewelPip(Offset(right, bottom), pipRadius, pipColor, pipGlowColor)
        }
        6 -> {
            val midY = cy
            drawJewelPip(Offset(left, top), pipRadius, pipColor, pipGlowColor)
            drawJewelPip(Offset(left, midY), pipRadius, pipColor, pipGlowColor)
            drawJewelPip(Offset(left, bottom), pipRadius, pipColor, pipGlowColor)
            drawJewelPip(Offset(right, top), pipRadius, pipColor, pipGlowColor)
            drawJewelPip(Offset(right, midY), pipRadius, pipColor, pipGlowColor)
            drawJewelPip(Offset(right, bottom), pipRadius, pipColor, pipGlowColor)
        }
    }
}

/**
 * Draws a jeweled pip dot with radial bevel and specular highlight
 */
private fun DrawScope.drawJewelPip(
    center: Offset,
    radius: Float,
    mainColor: Color,
    lightColor: Color,
    isCenterSpecial: Boolean = false
) {
    // Outer pip glow
    drawCircle(
        color = (if (isCenterSpecial) GoldPrimary else lightColor).copy(alpha = 0.45f),
        radius = radius * 1.4f,
        center = center
    )

    // Inner shadow socket
    drawCircle(
        color = Color(0x88000000),
        radius = radius * 1.08f,
        center = center
    )

    // Pip jewel body
    val actualLight = if (isCenterSpecial) GoldLight else lightColor
    val actualMain = if (isCenterSpecial) GoldPrimary else mainColor
    val actualDark = if (isCenterSpecial) GoldDark else Color(0xFF0F1829)

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(actualLight, actualMain, actualDark),
            center = Offset(center.x - radius * 0.3f, center.y - radius * 0.3f),
            radius = radius * 1.2f
        ),
        radius = radius,
        center = center
    )

    // Golden / White edge ring
    drawCircle(
        color = if (isCenterSpecial) GoldLight else Color(0x88FFFFFF),
        radius = radius,
        center = center,
        style = Stroke(width = 1.2f)
    )

    // White specular highlight spot
    drawCircle(
        color = Color(0xEEFFFFFF),
        radius = radius * 0.28f,
        center = Offset(center.x - radius * 0.35f, center.y - radius * 0.35f)
    )
}
