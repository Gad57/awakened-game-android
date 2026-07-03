package com.gad57.awakened.ui.components


import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun AnimatedBackground(
    modifier: Modifier = Modifier,
    particleCount: Int = 60,
    color: Color = Color(0xFFFFD700),
    speedMultiplier: Float = 1.0f
) {
    val particles = remember { mutableStateListOf<Particle>() }

    LaunchedEffect(Unit) {
        repeat(particleCount) {
            particles.add(Particle.random())
        }
    }

    var frameTime by remember { mutableStateOf(0L) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(16)
            frameTime += 1
            particles.forEach { particle ->
                particle.update(speedMultiplier)  // ← Убрали frameTime
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        particles.forEach { particle ->
            drawParticle(
                x = particle.x * size.width,
                y = particle.y * size.height,
                radius = particle.radius,
                alpha = particle.getAlpha(frameTime),
                color = color
            )
        }
    }
}

private class Particle(
    var x: Float,
    var y: Float,
    val radius: Float,
    val speedX: Float,
    val speedY: Float,
    val phase: Float,
    val baseAlpha: Float
) {
    companion object {
        fun random(): Particle {
            val rand = Random
            return Particle(
                x = rand.nextFloat(),
                y = rand.nextFloat(),
                radius = 1.5f + rand.nextFloat() * 2.5f,
                speedX = (rand.nextFloat() * 0.0009f + 0.0003f) * if (rand.nextBoolean()) 1f else -1f,
                speedY = (rand.nextFloat() * 0.0006f + 0.0002f) * if (rand.nextBoolean()) 1f else -1f,
                phase = rand.nextFloat() * 360f,
                baseAlpha = 0.2f + rand.nextFloat() * 0.7f
            )
        }
    }

    // ✅ Убрали frameTime
    fun update(speedMultiplier: Float) {
        x += speedX * speedMultiplier
        y += speedY * speedMultiplier

        if (x > 1f) x = 0f
        if (x < 0f) x = 1f
        if (y > 1f) y = 0f
        if (y < 0f) y = 1f
    }

    fun getAlpha(frameTime: Long): Float {
        val pulsation = sin(frameTime.toDouble() * 0.005 + phase) * 0.3 + 0.7
        return (baseAlpha * pulsation).toFloat().coerceIn(0.1f, 1.0f)
    }
}

private fun DrawScope.drawParticle(
    x: Float,
    y: Float,
    radius: Float,
    alpha: Float,
    color: Color
) {
    drawCircle(
        color = color.copy(alpha = alpha),
        radius = radius * 1.2f,
        center = Offset(x, y)
    )

    drawCircle(
        color = color.copy(alpha = alpha * 0.2f),
        radius = radius * 4f,
        center = Offset(x, y),
        style = Stroke(width = 1f.dp.toPx())
    )
}