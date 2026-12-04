package com.thusharkh.ultraludo.game.animation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import com.thusharkh.ultraludo.ui.theme.GoldLight
import com.thusharkh.ultraludo.ui.theme.GoldPrimary
import com.thusharkh.ultraludo.ui.theme.LudoBlue
import com.thusharkh.ultraludo.ui.theme.LudoGreen
import com.thusharkh.ultraludo.ui.theme.LudoRed
import com.thusharkh.ultraludo.ui.theme.LudoYellow
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * High-velocity impact spark particle (used during captures and deployments)
 */
class SparkParticle(
    var x: Float = 0f,
    var y: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var size: Float = 4f,
    var alpha: Float = 1f,
    var color: Color = GoldPrimary,
    var isAlive: Boolean = false
) {
    fun update(friction: Float = 0.94f) {
        if (!isAlive) return
        x += vx
        y += vy
        vx *= friction
        vy *= friction
        alpha -= 0.045f
        if (alpha <= 0f) {
            isAlive = false
            alpha = 0f
        }
    }
}

/**
 * Confetti particle for victory celebration
 */
class ConfettiParticle(
    var x: Float = 0f,
    var y: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var rotation: Float = 0f,
    var rotSpeed: Float = 0f,
    var width: Float = 8f,
    var height: Float = 14f,
    var color: Color = GoldPrimary,
    var isAlive: Boolean = false
) {
    fun update(screenHeight: Float) {
        if (!isAlive) return
        x += vx
        y += vy
        vy += 0.22f // Gravity
        rotation += rotSpeed
        if (y > screenHeight + 40f) {
            isAlive = false
        }
    }
}

/**
 * Zero-allocation Particle System for game visual effects
 */
class GameParticleSystem {
    private val sparkPool = Array(48) { SparkParticle() }
    private val confettiPool = Array(80) { ConfettiParticle() }

    val hasActiveSparks: Boolean get() = sparkPool.any { it.isAlive }
    val hasActiveConfetti: Boolean get() = confettiPool.any { it.isAlive }

    /**
     * Triggers a burst of radiant sparks at the specified pixel coordinate
     */
    fun spawnCaptureSparks(pixelX: Float, pixelY: Float, playerColor: Color) {
        val colors = listOf(playerColor, GoldLight, GoldPrimary, Color.White)
        sparkPool.forEachIndexed { i, spark ->
            val angle = Random.nextFloat() * 6.283f
            val speed = 3f + Random.nextFloat() * 7.5f
            spark.x = pixelX
            spark.y = pixelY
            spark.vx = cos(angle) * speed
            spark.vy = sin(angle) * speed
            spark.size = 3.5f + Random.nextFloat() * 4.5f
            spark.alpha = 1f
            spark.color = colors[i % colors.size]
            spark.isAlive = true
        }
    }

    /**
     * Triggers golden starburst when a token enters the center home finish
     */
    fun spawnHomeFinishStarburst(pixelX: Float, pixelY: Float) {
        val colors = listOf(GoldLight, GoldPrimary, Color.White, LudoYellow)
        sparkPool.forEachIndexed { i, spark ->
            val angle = (i.toFloat() / sparkPool.size) * 6.283f
            val speed = 4f + Random.nextFloat() * 5f
            spark.x = pixelX
            spark.y = pixelY
            spark.vx = cos(angle) * speed
            spark.vy = sin(angle) * speed
            spark.size = 4f + Random.nextFloat() * 3f
            spark.alpha = 1f
            spark.color = colors[i % colors.size]
            spark.isAlive = true
        }
    }

    /**
     * Spawns victory celebration confetti across the top of the screen
     */
    fun spawnVictoryConfetti(screenWidth: Float) {
        val palette = listOf(LudoRed, LudoGreen, LudoYellow, LudoBlue, GoldPrimary, GoldLight, Color.White)
        confettiPool.forEachIndexed { i, c ->
            c.x = Random.nextFloat() * screenWidth
            c.y = -20f - Random.nextFloat() * 180f
            c.vx = -1.5f + Random.nextFloat() * 3f
            c.vy = 2f + Random.nextFloat() * 5.5f
            c.rotation = Random.nextFloat() * 360f
            c.rotSpeed = -8f + Random.nextFloat() * 16f
            c.width = 6f + Random.nextFloat() * 6f
            c.height = 10f + Random.nextFloat() * 8f
            c.color = palette[i % palette.size]
            c.isAlive = true
        }
    }

    /**
     * Advances simulation frame
     */
    fun update(screenHeight: Float) {
        sparkPool.forEach { it.update() }
        confettiPool.forEach { it.update(screenHeight) }
    }

    /**
     * Renders all active sparks and confetti onto the Canvas
     */
    fun render(drawScope: DrawScope) {
        with(drawScope) {
            // Draw sparks
            sparkPool.forEach { spark ->
                if (spark.isAlive && spark.alpha > 0f) {
                    drawCircle(
                        color = spark.color.copy(alpha = spark.alpha),
                        radius = spark.size,
                        center = Offset(spark.x, spark.y)
                    )
                }
            }

            // Draw confetti
            confettiPool.forEach { c ->
                if (c.isAlive) {
                    rotate(c.rotation, Offset(c.x, c.y)) {
                        drawRect(
                            color = c.color,
                            topLeft = Offset(c.x - c.width / 2f, c.y - c.height / 2f),
                            size = Size(c.width, c.height)
                        )
                    }
                }
            }
        }
    }
}
