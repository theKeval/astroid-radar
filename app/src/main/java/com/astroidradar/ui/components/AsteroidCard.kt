package com.astroidradar.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.astroidradar.data.model.Asteroid
import com.astroidradar.ui.format.formatDiameterMax
import com.astroidradar.ui.format.formatLunar
import com.astroidradar.ui.format.formatShortApproach
import com.astroidradar.ui.format.formatVelocity
import com.astroidradar.ui.theme.Cyan
import com.astroidradar.ui.theme.HazardRed
import com.astroidradar.ui.theme.TextMuted
import com.astroidradar.ui.theme.TextPrimary
import com.astroidradar.ui.theme.TextSecondary

/** List row: a summary of one close approach. */
@Composable
fun AsteroidCard(
    asteroid: Asteroid,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hazardous = asteroid.isPotentiallyHazardous
    val accent = if (hazardous) HazardRed else Cyan
    val approach = asteroid.relevantApproach()
    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF121B2F), Color(0xFF0A101E)),
                ),
            )
            .border(
                width = 1.dp,
                color = accent.copy(alpha = if (hazardous) 0.30f else 0.13f),
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(54.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.matchParentSize()) {
                    drawCircle(
                        color = accent.copy(alpha = 0.09f),
                        radius = size.minDimension / 2f,
                    )
                    drawCircle(
                        color = accent.copy(alpha = 0.20f),
                        radius = size.minDimension / 2f - 1.dp.toPx(),
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }
                AsteroidGlyph(
                    seed = asteroid.id.hashCode(),
                    modifier = Modifier.fillMaxSize(),
                    glowColor = accent,
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = asteroid.displayName,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (hazardous) {
                        Spacer(Modifier.width(8.dp))
                        StatusBadge(text = "HAZARD", color = HazardRed)
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "${asteroid.designation} · ${formatShortApproach(approach?.epochMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(4.dp))
            Text(
                text = "›",
                style = MaterialTheme.typography.titleLarge,
                color = TextMuted,
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Metric(label = "MISS", value = formatLunar(approach?.missDistanceLunar), valueColor = accent, modifier = Modifier.weight(1f))
            VerticalRule(height = 26.dp)
            Metric(label = "SPEED", value = formatVelocity(approach?.velocityKmPerSecond), valueColor = TextPrimary, modifier = Modifier.weight(1f).padding(start = 12.dp))
            VerticalRule(height = 26.dp)
            Metric(label = "SIZE", value = formatDiameterMax(asteroid.diameterMaxMeters), valueColor = TextPrimary, modifier = Modifier.weight(1f).padding(start = 12.dp))
        }
    }
}

@Composable
private fun Metric(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
