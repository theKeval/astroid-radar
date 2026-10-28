package com.astroidradar.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * A small, procedurally drawn asteroid. Each object gets a stable silhouette
 * from its [seed] (the NASA object id hash).
 */
@Composable
fun AsteroidGlyph(
    seed: Int,
    modifier: Modifier = Modifier,
    glowColor: Color = Color(0xFF5FE3F0),
) {
    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * 0.37f
        if (radius <= 0f) return@Canvas

        // Soft halo makes the rock sit on top of the background.
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowColor.copy(alpha = 0.28f), Color.Transparent),
                center = c,
                radius = radius * 1.9f,
            ),
            radius = radius * 1.9f,
            center = c,
        )

        val rock = rockPath(center = c, radius = radius, seed = seed)

        drawPath(
            path = rock,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFA8BBD8), Color(0xFF47536C)),
                start = Offset(c.x - radius, c.y - radius),
                end = Offset(c.x + radius, c.y + radius),
            ),
        )

        // Craters, clipped to the silhouette so nothing leaks out.
        clipPath(rock) {
            val crater = Color(0xFF1A2233).copy(alpha = 0.45f)
            drawCircle(crater, radius * 0.18f, Offset(c.x - radius * 0.24f, c.y - radius * 0.10f))
            drawCircle(crater, radius * 0.11f, Offset(c.x + radius * 0.24f, c.y + radius * 0.20f))
            drawCircle(crater, radius * 0.07f, Offset(c.x + radius * 0.10f, c.y - radius * 0.36f))
        }

        // Lit rim + outline.
        drawPath(
            path = rock,
            color = Color.White.copy(alpha = 0.28f),
            style = Stroke(width = 1.dp.toPx()),
        )
    }
}

private fun rockPath(center: Offset, radius: Float, seed: Int): Path {
    val random = Random(seed)
    val vertexCount = 11
    val points = List(vertexCount) { index ->
        val angle = (index.toFloat() / vertexCount) * 2f * PI.toFloat()
        val distance = radius * (0.78f + random.nextFloat() * 0.26f)
        Offset(
            x = center.x + cos(angle) * distance,
            y = center.y + sin(angle) * distance,
        )
    }

    return Path().apply {
        // Start between the last and first vertex so the closing curve is smooth.
        val firstMid = midpoint(points[0], points[1])
        moveTo(firstMid.x, firstMid.y)
        for (index in 1..vertexCount) {
            val current = points[index % vertexCount]
            val next = points[(index + 1) % vertexCount]
            val mid = midpoint(current, next)
            quadraticBezierTo(current.x, current.y, mid.x, mid.y)
        }
        close()
    }
}

private fun midpoint(a: Offset, b: Offset) = Offset((a.x + b.x) / 2f, (a.y + b.y) / 2f)
