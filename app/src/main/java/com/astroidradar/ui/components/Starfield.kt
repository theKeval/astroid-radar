package com.astroidradar.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.astroidradar.ui.theme.Cyan
import com.astroidradar.ui.theme.Violet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.random.Random

private data class Star(
    val x: Float,
    val y: Float,
    val radiusDp: Float,
    val alpha: Float,
    val phase: Float,
)

/**
 * Cheap, asset-free deep-space backdrop: a vertical gradient, two soft nebula
 * glows and a deterministic field of slowly twinkling stars.
 */
@Composable
fun Starfield(
    modifier: Modifier = Modifier,
    starCount: Int = 110,
    seed: Int = 42,
) {
    val stars = remember(starCount, seed) {
        val random = Random(seed)
        List(starCount) {
            Star(
                x = random.nextFloat(),
                y = random.nextFloat(),
                radiusDp = 0.5f + random.nextFloat() * 1.1f,
                alpha = 0.20f + random.nextFloat() * 0.65f,
                phase = random.nextFloat() * (2f * PI.toFloat()),
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "starfield")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "twinkle",
    )

    Canvas(modifier = modifier) {
        drawRect(
            Brush.verticalGradient(
                listOf(Color(0xFF0A1224), Color(0xFF05070F), Color(0xFF02030A)),
            ),
        )

        val upperGlow = Offset(size.width * 0.12f, size.height * 0.02f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Cyan.copy(alpha = 0.10f), Color.Transparent),
                center = upperGlow,
                radius = size.width * 0.9f,
            ),
            radius = size.width * 0.9f,
            center = upperGlow,
        )

        val lowerGlow = Offset(size.width * 1.02f, size.height * 0.88f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Violet.copy(alpha = 0.09f), Color.Transparent),
                center = lowerGlow,
                radius = size.width * 0.8f,
            ),
            radius = size.width * 0.8f,
            center = lowerGlow,
        )

        stars.forEach { star ->
            val twinkle = 0.55f + 0.45f * cos(phase + star.phase)
            drawCircle(
                color = Color.White.copy(alpha = star.alpha * twinkle),
                radius = star.radiusDp.dp.toPx(),
                center = Offset(star.x * size.width, star.y * size.height),
            )
        }
    }
}
