package com.thusharkh.ultraludo.ui.splash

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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thusharkh.ultraludo.ui.theme.BackgroundDark
import com.thusharkh.ultraludo.ui.theme.BackgroundGradientBottom
import com.thusharkh.ultraludo.ui.theme.BackgroundGradientTop
import com.thusharkh.ultraludo.ui.theme.BorderGlass
import com.thusharkh.ultraludo.ui.theme.BorderGold
import com.thusharkh.ultraludo.ui.theme.GoldDark
import com.thusharkh.ultraludo.ui.theme.GoldLight
import com.thusharkh.ultraludo.ui.theme.GoldPrimary
import com.thusharkh.ultraludo.ui.theme.LudoBlue
import com.thusharkh.ultraludo.ui.theme.LudoGreen
import com.thusharkh.ultraludo.ui.theme.LudoRed
import com.thusharkh.ultraludo.ui.theme.LudoYellow
import com.thusharkh.ultraludo.ui.theme.SurfaceGlass
import com.thusharkh.ultraludo.ui.theme.TextGold
import com.thusharkh.ultraludo.ui.theme.TextMuted
import com.thusharkh.ultraludo.ui.theme.TextPrimary
import com.thusharkh.ultraludo.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class SplashParticle(
    val initialX: Float,
    val initialY: Float,
    val speed: Float,
    val size: Float,
    val color: Color,
    val phase: Float
)

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    // Animation drivers
    val diceScale = remember { Animatable(0.2f) }
    val diceRotation = remember { Animatable(-90f) }
    val titleAlpha = remember { Animatable(0f) }
    val titleOffset = remember { Animatable(30f) }
    val brandingAlpha = remember { Animatable(0f) }
    val brandingScale = remember { Animatable(0.9f) }
    val progressAnim = remember { Animatable(0f) }

    // Infinite breathing glow & particle motions
    val infiniteTransition = rememberInfiniteTransition(label = "SplashLoop")
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseGlow"
    )
    val floatY by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "FloatY"
    )
    val particleTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(60000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ParticleTime"
    )

    // Pre-allocated particles to avoid GC churn during drawing
    val particles = remember {
        val colors = listOf(GoldPrimary, LudoRed, LudoGreen, LudoYellow, LudoBlue, Color.White)
        List(36) {
            SplashParticle(
                initialX = Random.nextFloat(),
                initialY = Random.nextFloat(),
                speed = 0.04f + Random.nextFloat() * 0.08f,
                size = 2f + Random.nextFloat() * 4.5f,
                color = colors[it % colors.size],
                phase = Random.nextFloat() * 6.28f
            )
        }
    }

    LaunchedEffect(Unit) {
        // Step 1: Dice pops up with dynamic bounce and rotation
        launch {
            diceRotation.animateTo(
                targetValue = 0f,
                animationSpec = tween(900, easing = FastOutSlowInEasing)
            )
        }
        launch {
            diceScale.animateTo(
                targetValue = 1.05f,
                animationSpec = tween(650, easing = FastOutSlowInEasing)
            )
            diceScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(300, easing = FastOutSlowInEasing)
            )
        }

        // Step 2: Cinematic title reveal
        delay(350)
        launch {
            titleAlpha.animateTo(1f, animationSpec = tween(600))
        }
        launch {
            titleOffset.animateTo(0f, animationSpec = tween(600, easing = FastOutSlowInEasing))
        }

        // Step 3: Developer branding reveal
        delay(300)
        launch {
            brandingAlpha.animateTo(1f, animationSpec = tween(700))
        }
        launch {
            brandingScale.animateTo(1f, animationSpec = tween(700, easing = FastOutSlowInEasing))
        }

        // Step 4: Loading bar fills
        launch {
            progressAnim.animateTo(1f, animationSpec = tween(1400, easing = FastOutSlowInEasing))
        }

        // Wait brief pause for cinematic feel, then seamlessly transition to main menu
        delay(1600)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        BackgroundGradientTop,
                        BackgroundDark,
                        BackgroundGradientBottom
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                // Allow tap to skip splash
                onSplashFinished()
            },
        contentAlignment = Alignment.Center
    ) {
        // Glowing particles background canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Center radial background bloom
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x35FFD700),
                        Color(0x150080FF),
                        Color.Transparent
                    ),
                    center = Offset(width * 0.5f, height * 0.42f),
                    radius = width * 0.75f
                ),
                radius = width * 0.75f,
                center = Offset(width * 0.5f, height * 0.42f)
            )

            // Render floating luxury particles
            particles.forEach { p ->
                val elapsed = particleTime * p.speed
                val currentY = (p.initialY - (elapsed % 1f) + 1f) % 1f * height
                val currentX = (p.initialX * width) + sin(p.phase + elapsed * 3f) * 16f
                val particleAlpha = (0.2f + 0.6f * sin(p.phase + elapsed * 2f)).coerceIn(0.1f, 0.85f)

                drawCircle(
                    color = p.color.copy(alpha = particleAlpha),
                    radius = p.size,
                    center = Offset(currentX, currentY)
                )
            }
        }

        // Foreground content container
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top spacer
            Spacer(modifier = Modifier.height(30.dp))

            // Center hero block (Animated Dice & Title)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // 3D-Styled Animated Ludo Dice
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .scale(diceScale.value)
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .offset(y = floatY.dp)
                    ) {
                        rotate(diceRotation.value) {
                            drawLuxuryDice(pulseGlow)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Game Title with cinematic entry
                Column(
                    modifier = Modifier
                        .alpha(titleAlpha.value)
                        .offset(y = titleOffset.value.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "ULTRA LUDO",
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.SansSerif,
                        letterSpacing = 4.sp,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Ornamental golden line
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth(0.6f)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color.Transparent, GoldPrimary)
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(GoldPrimary, shape = RoundedCornerShape(1.dp))
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(GoldPrimary, Color.Transparent)
                                    )
                                )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "THE PREMIUM BOARD EXPERIENCE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.5.sp,
                        color = TextGold.copy(alpha = 0.9f)
                    )
                }
            }

            // Bottom Branding Card: "Developed by Thushar K H"
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(brandingAlpha.value)
                    .scale(brandingScale.value),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Developer credit glass badge
                Box(
                    modifier = Modifier
                        .background(
                            color = SurfaceGlass,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .background(
                            brush = Brush.linearGradient(
                                listOf(BorderGold.copy(alpha = 0.2f), Color.Transparent)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "DEVELOPED BY",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 2.sp,
                            color = TextMuted
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Thushar K H",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp,
                            color = GoldLight
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Sleek loading bar
                Box(
                    modifier = Modifier
                        .width(180.dp)
                        .height(3.dp)
                        .background(Color(0x33FFFFFF), shape = RoundedCornerShape(2.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressAnim.value)
                            .height(3.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(GoldDark, GoldPrimary, GoldLight)
                                ),
                                shape = RoundedCornerShape(2.dp)
                            )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Tap anywhere to skip",
                    fontSize = 10.sp,
                    color = TextMuted.copy(alpha = 0.7f),
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

/**
 * Custom Canvas drawing for a luxury 3D-styled Ludo dice emblem
 */
private fun DrawScope.drawLuxuryDice(pulseGlow: Float) {
    val w = size.width
    val h = size.height
    val diceSize = w * 0.76f
    val left = (w - diceSize) / 2f
    val top = (h - diceSize) / 2f

    // 1. Outer golden pulse aura
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(
                GoldPrimary.copy(alpha = 0.45f * pulseGlow),
                Color.Transparent
            ),
            center = Offset(w / 2f, h / 2f),
            radius = diceSize * 0.85f
        ),
        topLeft = Offset(left - 10f, top - 10f),
        size = Size(diceSize + 20f, diceSize + 20f),
        cornerRadius = CornerRadius(28f, 28f)
    )

    // 2. Deep soft shadow beneath the dice
    drawRoundRect(
        color = Color(0xAA02050A),
        topLeft = Offset(left + 6f, top + 10f),
        size = Size(diceSize, diceSize),
        cornerRadius = CornerRadius(24f, 24f)
    )

    // 3. Main Dice Face Body (Dark luxury titanium with subtle metallic gradient)
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF283652),
                Color(0xFF141D2D),
                Color(0xFF0C121D)
            ),
            start = Offset(left, top),
            end = Offset(left + diceSize, top + diceSize)
        ),
        topLeft = Offset(left, top),
        size = Size(diceSize, diceSize),
        cornerRadius = CornerRadius(22f, 22f)
    )

    // 4. Gold Outer Bevel Rim
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                GoldLight,
                GoldPrimary,
                GoldDark,
                GoldPrimary
            ),
            start = Offset(left, top),
            end = Offset(left + diceSize, top + diceSize)
        ),
        topLeft = Offset(left, top),
        size = Size(diceSize, diceSize),
        cornerRadius = CornerRadius(22f, 22f),
        style = Stroke(width = 3.5f)
    )

    // 5. Inner Glass Reflection Curve
    val glassPath = Path().apply {
        moveTo(left + 4f, top + 20f)
        cubicTo(
            left + diceSize * 0.3f, top + 4f,
            left + diceSize * 0.7f, top + 4f,
            left + diceSize - 4f, top + 20f
        )
        lineTo(left + diceSize - 4f, top + 4f)
        lineTo(left + 4f, top + 4f)
        close()
    }
    drawPath(
        path = glassPath,
        color = Color(0x22FFFFFF),
        style = Fill
    )

    // 6. Four Quadrant Ludo Gems representing the 4 player realms
    val padding = diceSize * 0.23f
    val dotRadius = diceSize * 0.085f

    // Red Gem (Top-Left)
    drawGemPip(
        center = Offset(left + padding, top + padding),
        radius = dotRadius,
        lightColor = Color(0xFFFF667A),
        mainColor = LudoRed,
        darkColor = Color(0xFF990014)
    )

    // Green Gem (Top-Right)
    drawGemPip(
        center = Offset(left + diceSize - padding, top + padding),
        radius = dotRadius,
        lightColor = Color(0xFF5CFF9E),
        mainColor = LudoGreen,
        darkColor = Color(0xFF00662A)
    )

    // Yellow Gem (Bottom-Right)
    drawGemPip(
        center = Offset(left + diceSize - padding, top + diceSize - padding),
        radius = dotRadius,
        lightColor = Color(0xFFFFE66D),
        mainColor = LudoYellow,
        darkColor = Color(0xFFB37400)
    )

    // Blue Gem (Bottom-Left)
    drawGemPip(
        center = Offset(left + padding, top + diceSize - padding),
        radius = dotRadius,
        lightColor = Color(0xFF66B2FF),
        mainColor = LudoBlue,
        darkColor = Color(0xFF003D99)
    )

    // 7. Center Golden Crown Gem (Center 5th pip)
    drawGemPip(
        center = Offset(left + diceSize / 2f, top + diceSize / 2f),
        radius = dotRadius * 1.15f,
        lightColor = GoldLight,
        mainColor = GoldPrimary,
        darkColor = GoldDark
    )
}

/**
 * Draws a jewel-like circular dice pip with radial depth and specular highlight
 */
private fun DrawScope.drawGemPip(
    center: Offset,
    radius: Float,
    lightColor: Color,
    mainColor: Color,
    darkColor: Color
) {
    // Soft outer glow
    drawCircle(
        color = mainColor.copy(alpha = 0.35f),
        radius = radius * 1.45f,
        center = center
    )

    // Pip body gradient
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(lightColor, mainColor, darkColor),
            center = Offset(center.x - radius * 0.3f, center.y - radius * 0.3f),
            radius = radius * 1.1f
        ),
        radius = radius,
        center = center
    )

    // Pip outer stroke
    drawCircle(
        color = Color(0x66FFFFFF),
        radius = radius,
        center = center,
        style = Stroke(width = 1.2f)
    )

    // Specular highlight spot
    drawCircle(
        color = Color(0xDDFFFFFF),
        radius = radius * 0.28f,
        center = Offset(center.x - radius * 0.35f, center.y - radius * 0.35f)
    )
}
