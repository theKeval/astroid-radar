package com.astroidradar.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astroidradar.ui.theme.Cyan
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.min
import kotlin.math.sin

/**
 * Top-down radar plot. Earth sits at the centre; the object's distance from the
 * centre is a log-scaled lunar distance, so both 0.1 LD and 100 LD objects are
 * visible on the same dial.
 */
@Composable
fun RadarScope(
    missDistanceLunar: Double?,
    seed: Int,
    modifier: Modifier = Modifier,
    markerColor: Color = Cyan,
) {
    val transition = rememberInfiniteTransition(label = "radar")
    val sweepAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
        ),
        label = "sweep",
    )

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxRadius = min(size.width, size.height) / 2f - 10.dp.toPx()
        if (maxRadius <= 0f) return@Canvas

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Cyan.copy(alpha = 0.10f), Color.Transparent),
                center = center,
                radius = maxRadius,
            ),
            radius = maxRadius,
            center = center,
        )

        // Range rings.
        listOf(0.25f, 0.5f, 0.75f, 1f).forEach { fraction ->
            drawCircle(
                color = Cyan.copy(alpha = if (fraction == 1f) 0.32f else 0.13f),
                radius = maxRadius * fraction,
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )
        }

        // Cross hairs.
        listOf(0f, 90f).forEach { rotation ->
            rotate(rotation, center) {
                drawLine(
                    color = Cyan.copy(alpha = 0.09f),
                    start = Offset(center.x, center.y - maxRadius),
                    end = Offset(center.x, center.y + maxRadius),
                    strokeWidth = 1.dp.toPx(),
                )
            }
        }

        // Bearing ticks.
        for (tick in 0 until 36) {
            rotate(tick * 10f, center) {
                val major = tick % 9 == 0
                val innerRadius = maxRadius - if (major) 8.dp.toPx() else 4.dp.toPx()
                drawLine(
                    color = Cyan.copy(alpha = if (major) 0.32f else 0.14f),
                    start = Offset(center.x, center.y - innerRadius),
                    end = Offset(center.x, center.y - maxRadius),
                    strokeWidth = 1.dp.toPx(),
                )
            }
        }

        // Sweep wedge.
        rotate(sweepAngle, center) {
            drawArc(
                brush = Brush.radialGradient(
                    colors = listOf(Cyan.copy(alpha = 0.22f), Color.Transparent),
                    center = center,
                    radius = maxRadius,
                ),
                startAngle = -6f,
                sweepAngle = 52f,
                useCenter = true,
                topLeft = Offset(center.x - maxRadius, center.y - maxRadius),
                size = Size(maxRadius * 2f, maxRadius * 2f),
            )
            drawLine(
                color = Cyan.copy(alpha = 0.55f),
                start = center,
                end = Offset(center.x + maxRadius, center.y),
                strokeWidth = 1.2.dp.toPx(),
            )
        }

        // Earth.
        drawCircle(color = Cyan.copy(alpha = 0.14f), radius = 15.dp.toPx(), center = center)
        drawCircle(color = Cyan.copy(alpha = 0.30f), radius = 9.dp.toPx(), center = center)
        drawCircle(color = Cyan, radius = 3.5.dp.toPx(), center = center)

        if (missDistanceLunar != null) {
            val normalized = (ln(missDistanceLunar + 1.0) / ln(101.0))
                .toFloat()
                .coerceIn(0.12f, 1f)
            val bearing = Math.toRadians(((seed % 360 + 360) % 360).toDouble())
            val marker = Offset(
                x = center.x + cos(bearing).toFloat() * maxRadius * normalized,
                y = center.y - sin(bearing).toFloat() * maxRadius * normalized,
            )

            drawLine(
                color = Cyan.copy(alpha = 0.30f),
                start = center,
                end = marker,
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(
                    floatArrayOf(5.dp.toPx(), 6.dp.toPx()),
                ),
            )
            drawCircle(color = markerColor.copy(alpha = 0.16f), radius = 13.dp.toPx(), center = marker)
            drawCircle(color = markerColor.copy(alpha = 0.35f), radius = 8.dp.toPx(), center = marker)
            drawCircle(color = markerColor, radius = 4.dp.toPx(), center = marker)
            drawCircle(color = Color.White, radius = 1.4.dp.toPx(), center = marker)
        }
    }
}

/** Compact radar-style spinner used while the API is loading. */
@Composable
fun RadarLoader(
    label: String,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "loader")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
        ),
        label = "loaderSweep",
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(modifier = Modifier.size(116.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f - 4.dp.toPx()

            drawCircle(color = Cyan.copy(alpha = 0.08f), radius = radius, center = center)
            listOf(0.35f, 0.7f, 1f).forEach { fraction ->
                drawCircle(
                    color = Cyan.copy(alpha = 0.20f),
                    radius = radius * fraction,
                    center = center,
                    style = Stroke(width = 1.dp.toPx()),
                )
            }

            rotate(angle, center) {
                drawArc(
                    brush = Brush.radialGradient(
                        colors = listOf(Cyan.copy(alpha = 0.35f), Color.Transparent),
                        center = center,
                        radius = radius,
                    ),
                    startAngle = -8f,
                    sweepAngle = 56f,
                    useCenter = true,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2f, radius * 2f),
                )
                drawLine(
                    color = Cyan.copy(alpha = 0.9f),
                    start = center,
                    end = Offset(center.x + radius, center.y),
                    strokeWidth = 1.4.dp.toPx(),
                )
            }

            drawCircle(color = Cyan, radius = 3.dp.toPx(), center = center)
        }

        Spacer(Modifier.height(20.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Cyan,
            letterSpacing = 2.sp,
        )
    }
}
