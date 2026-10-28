package com.astroidradar.ui.list

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.astroidradar.data.model.Asteroid
import com.astroidradar.ui.components.AsteroidCard
import com.astroidradar.ui.components.CountPill
import com.astroidradar.ui.components.EmptyPanel
import com.astroidradar.ui.components.ErrorPanel
import com.astroidradar.ui.components.PulsingDot
import com.astroidradar.ui.components.RadarLoader
import com.astroidradar.ui.components.Starfield
import com.astroidradar.ui.format.formatClockTime
import com.astroidradar.ui.theme.Cyan
import com.astroidradar.ui.theme.Hairline
import com.astroidradar.ui.theme.HazardRed
import com.astroidradar.ui.theme.PanelDark
import com.astroidradar.ui.theme.SpaceBlack
import com.astroidradar.ui.theme.TextMuted
import com.astroidradar.ui.theme.TextPrimary
import com.astroidradar.ui.theme.TextSecondary

@Composable
fun AsteroidListScreen(
    onAsteroidClick: (Asteroid) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AsteroidListViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SpaceBlack),
    ) {
        Starfield(Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            RadarHeader(state = state, onRefresh = viewModel::refresh)

            val error = state.error
            if (error != null && state.asteroids.isNotEmpty()) {
                InlineError(message = error, onRetry = viewModel::refresh)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                when {
                    state.isLoading -> RadarLoader(
                        label = "SCANNING NEAR-EARTH SPACE",
                        modifier = Modifier.align(Alignment.Center),
                    )

                    error != null && state.asteroids.isEmpty() -> ErrorPanel(
                        title = "SIGNAL LOST",
                        message = error,
                        modifier = Modifier.align(Alignment.Center),
                        onRetry = viewModel::refresh,
                    )

                    state.asteroids.isEmpty() -> EmptyPanel(
                        title = "CLEAR SKIES",
                        message = "NASA has no close approaches on the radar for the next seven days.",
                        modifier = Modifier.align(Alignment.Center),
                    )

                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 16.dp,
                            bottom = 24.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(
                            items = state.asteroids,
                            key = { asteroid -> asteroid.id },
                        ) { asteroid ->
                            AsteroidCard(
                                asteroid = asteroid,
                                onClick = { onAsteroidClick(asteroid) },
                            )
                        }

                        item {
                            Text(
                                text = "DATA · NASA NEO WS / JPL",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RadarHeader(
    state: AsteroidListUiState,
    onRefresh: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "ASTEROID RADAR",
                    style = MaterialTheme.typography.displaySmall,
                    color = TextPrimary,
                )
                Spacer(Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PulsingDot()
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "NASA NEOWS · NEXT 7 DAYS",
                        style = MaterialTheme.typography.labelSmall,
                        color = Cyan,
                        letterSpacing = 1.6.sp,
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            RefreshButton(
                isRefreshing = state.isRefreshing || state.isLoading,
                onClick = onRefresh,
            )
        }

        Spacer(Modifier.height(18.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            CountPill(
                text = "${state.asteroids.size} OBJECTS",
                color = Cyan,
            )
            if (state.hazardousCount > 0) {
                Spacer(Modifier.width(8.dp))
                CountPill(
                    text = "${state.hazardousCount} HAZARDOUS",
                    color = HazardRed,
                )
            }
            Spacer(Modifier.weight(1f))
            state.lastUpdatedMillis?.let { updatedAt ->
                Text(
                    text = "SYNC ${formatClockTime(updatedAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    maxLines = 1,
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = Hairline)
    }
}

@Composable
private fun RefreshButton(
    isRefreshing: Boolean,
    onClick: () -> Unit,
) {
    val transition = rememberInfiniteTransition(label = "refresh")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
        ),
        label = "refreshRotation",
    )

    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(PanelDark)
            .border(1.dp, Cyan.copy(alpha = 0.25f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.Refresh,
            contentDescription = "Refresh near-Earth objects",
            tint = Cyan,
            modifier = Modifier
                .size(20.dp)
                .rotate(if (isRefreshing) rotation else 0f),
        )
    }
}

@Composable
private fun InlineError(
    message: String,
    onRetry: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .clip(shape)
            .background(HazardRed.copy(alpha = 0.08f))
            .border(1.dp, HazardRed.copy(alpha = 0.25f), shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = message,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "RETRY",
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onRetry)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Cyan,
        )
    }
}
