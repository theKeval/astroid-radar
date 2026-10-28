package com.astroidradar.ui.detail

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.astroidradar.data.model.Asteroid
import com.astroidradar.data.model.CloseApproach
import com.astroidradar.data.model.OrbitalProfile
import com.astroidradar.ui.components.ErrorPanel
import com.astroidradar.ui.components.InfoParagraph
import com.astroidradar.ui.components.InfoRow
import com.astroidradar.ui.components.InfoSection
import com.astroidradar.ui.components.LegendRow
import com.astroidradar.ui.components.MiniStat
import com.astroidradar.ui.components.RadarLoader
import com.astroidradar.ui.components.RadarScope
import com.astroidradar.ui.components.Starfield
import com.astroidradar.ui.components.StatusBadge
import com.astroidradar.ui.components.VerticalRule
import com.astroidradar.ui.format.formatApproachDateTime
import com.astroidradar.ui.format.formatAu
import com.astroidradar.ui.format.formatDiameterMax
import com.astroidradar.ui.format.formatDiameterRange
import com.astroidradar.ui.format.formatEccentricity
import com.astroidradar.ui.format.formatInclination
import com.astroidradar.ui.format.formatIsoDate
import com.astroidradar.ui.format.formatKilometers
import com.astroidradar.ui.format.formatLunar
import com.astroidradar.ui.format.formatMagnitude
import com.astroidradar.ui.format.formatOrbitalPeriod
import com.astroidradar.ui.format.formatVelocity
import com.astroidradar.ui.theme.Cyan
import com.astroidradar.ui.theme.HazardRed
import com.astroidradar.ui.theme.PanelDark
import com.astroidradar.ui.theme.SpaceBlack
import com.astroidradar.ui.theme.TextMuted
import com.astroidradar.ui.theme.TextPrimary
import com.astroidradar.ui.theme.TextSecondary
import com.astroidradar.ui.theme.Violet

@Composable
fun AsteroidDetailScreen(
    asteroidId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AsteroidDetailViewModel = viewModel(
        factory = AsteroidDetailViewModel.factory(asteroidId),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SpaceBlack),
    ) {
        Starfield(
            modifier = Modifier.fillMaxSize(),
            starCount = 80,
            seed = asteroidId.hashCode(),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            DetailTopBar(onBack = onBack)

            val asteroid = state.asteroid
            val error = state.error

            when {
                asteroid != null -> DetailContent(
                    asteroid = asteroid,
                    detailsWarning = state.detailsWarning,
                    onRetryDetails = viewModel::load,
                    modifier = Modifier.weight(1f),
                )

                state.isLoading -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    RadarLoader(label = "ANALYZING OBJECT")
                }

                error != null -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    ErrorPanel(
                        title = "OBJECT UNAVAILABLE",
                        message = error,
                        onRetry = viewModel::load,
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(PanelDark)
                .border(1.dp, Cyan.copy(alpha = 0.22f), CircleShape)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back to asteroid list",
                tint = Cyan,
                modifier = Modifier.size(20.dp),
            )
        }

        Spacer(Modifier.width(14.dp))

        Column {
            Text(
                text = "OBJECT PROFILE",
                style = MaterialTheme.typography.labelSmall,
                color = Cyan,
                letterSpacing = 2.sp,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "NASA NEAR-EARTH OBJECT DATABASE",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp),
                color = TextMuted,
            )
        }
    }
}

@Composable
private fun DetailContent(
    asteroid: Asteroid,
    detailsWarning: String?,
    onRetryDetails: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val approach = asteroid.relevantApproach()
    val accent = if (asteroid.isPotentiallyHazardous) HazardRed else Cyan

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            TitleBlock(asteroid = asteroid, accent = accent)
        }

        item {
            RadarCard(asteroid = asteroid, approach = approach, accent = accent)
        }

        if (detailsWarning != null) {
            item {
                DetailsWarning(
                    message = detailsWarning,
                    onRetry = onRetryDetails,
                )
            }
        }

        item {
            ApproachSection(asteroid = asteroid, approach = approach)
        }

        item {
            PhysicalSection(asteroid = asteroid, accent = accent)
        }

        asteroid.orbital?.let { orbital ->
            item {
                OrbitalSection(orbital = orbital)
            }
        }

        item {
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(asteroid.jplUrl))
                    runCatching { context.startActivity(intent) }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Cyan,
                    contentColor = SpaceBlack,
                ),
            ) {
                Text(
                    text = "OPEN IN NASA JPL  ↗",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                    ),
                )
            }
        }

        item {
            Text(
                text = "DATA · NASA NEO WS (JPL)",
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun TitleBlock(asteroid: Asteroid, accent: Color) {
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusBadge(
                text = if (asteroid.isPotentiallyHazardous) {
                    "POTENTIALLY HAZARDOUS"
                } else {
                    "NOT HAZARDOUS"
                },
                color = accent,
            )
            if (asteroid.isSentryObject) {
                Spacer(Modifier.width(8.dp))
                StatusBadge(text = "SENTRY", color = Violet)
            }
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = asteroid.displayName,
            style = MaterialTheme.typography.displaySmall,
            color = TextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = "DESIGNATION ${asteroid.designation} · NEO ${asteroid.id}",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            letterSpacing = 1.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun RadarCard(
    asteroid: Asteroid,
    approach: CloseApproach?,
    accent: Color,
) {
    val shape = RoundedCornerShape(24.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF101A2D), Color(0xFF080D19)),
                ),
            )
            .border(1.dp, accent.copy(alpha = 0.18f), shape)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "CLOSE APPROACH RADAR",
                style = MaterialTheme.typography.labelSmall,
                color = Cyan,
                letterSpacing = 1.8.sp,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "EARTH-CENTRIC",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
        }

        Spacer(Modifier.height(10.dp))

        RadarScope(
            missDistanceLunar = approach?.missDistanceLunar,
            seed = asteroid.id.hashCode(),
            markerColor = accent,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.25f),
        )

        Spacer(Modifier.height(6.dp))
        LegendRow(objectColor = accent)

        Spacer(Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            MiniStat(
                label = "MISS DISTANCE",
                value = formatLunar(approach?.missDistanceLunar),
                valueColor = accent,
                modifier = Modifier.weight(1f),
            )
            VerticalRule(height = 30.dp)
            MiniStat(
                label = "VELOCITY",
                value = formatVelocity(approach?.velocityKmPerSecond),
                valueColor = TextPrimary,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
            )
            VerticalRule(height = 30.dp)
            MiniStat(
                label = "DIAMETER",
                value = formatDiameterMax(asteroid.diameterMaxMeters),
                valueColor = TextPrimary,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
            )
        }
    }
}

@Composable
private fun DetailsWarning(
    message: String,
    onRetry: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(HazardRed.copy(alpha = 0.08f))
            .border(1.dp, HazardRed.copy(alpha = 0.25f), shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Live orbital data unavailable. $message",
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            maxLines = 3,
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

@Composable
private fun ApproachSection(asteroid: Asteroid, approach: CloseApproach?) {
    Column(Modifier.fillMaxWidth()) {
        InfoSection(title = "CLOSE APPROACH") {
            InfoRow(
                label = "Closest approach",
                value = formatApproachDateTime(approach?.epochMillis),
            )
            InfoRow(
                label = "Miss distance",
                value = "${formatLunar(approach?.missDistanceLunar)} · ${formatKilometers(approach?.missDistanceKm)}",
            )
            InfoRow(
                label = "Relative velocity",
                value = formatVelocity(approach?.velocityKmPerSecond),
            )
            InfoRow(
                label = "Orbiting body",
                value = approach?.orbitingBody ?: "Earth",
            )
        }

        if (asteroid.approaches.size > 1) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "NASA tracks ${asteroid.approaches.size} recorded Earth approaches for this object. " +
                    "The values above describe the closest one in time.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
            )
        }
    }
}

@Composable
private fun PhysicalSection(asteroid: Asteroid, accent: Color) {
    Column(Modifier.fillMaxWidth()) {
        InfoSection(title = "PHYSICAL PROFILE") {
            InfoRow(
                label = "Estimated diameter",
                value = formatDiameterRange(asteroid.diameterMinMeters, asteroid.diameterMaxMeters),
            )
            InfoRow(
                label = "Absolute magnitude",
                value = formatMagnitude(asteroid.absoluteMagnitude),
            )
            InfoRow(
                label = "Potentially hazardous",
                value = if (asteroid.isPotentiallyHazardous) "Yes" else "No",
                valueColor = accent,
            )
            InfoRow(
                label = "Sentry object",
                value = if (asteroid.isSentryObject) "Yes" else "No",
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = "\"Potentially hazardous\" is a NASA size and orbit classification, " +
                "not an impact prediction.",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
        )
    }
}

@Composable
private fun OrbitalSection(orbital: OrbitalProfile) {
    InfoSection(title = "ORBITAL PROFILE") {
        InfoRow(
            label = "Orbit class",
            value = orbitLabel(orbital),
        )
        if (!orbital.orbitClassDescription.isNullOrBlank()) {
            InfoParagraph(text = orbital.orbitClassDescription)
        }
        InfoRow(
            label = "Eccentricity",
            value = formatEccentricity(orbital.eccentricity),
        )
        InfoRow(
            label = "Inclination",
            value = formatInclination(orbital.inclinationDegrees),
        )
        InfoRow(
            label = "Semi-major axis",
            value = formatAu(orbital.semiMajorAxisAu),
        )
        InfoRow(
            label = "Perihelion",
            value = formatAu(orbital.perihelionAu),
        )
        InfoRow(
            label = "Aphelion",
            value = formatAu(orbital.aphelionAu),
        )
        InfoRow(
            label = "Orbital period",
            value = formatOrbitalPeriod(orbital.orbitalPeriodDays),
        )
        InfoRow(
            label = "First observed",
            value = formatIsoDate(orbital.firstObservationDate),
        )
        InfoRow(
            label = "Last observed",
            value = formatIsoDate(orbital.lastObservationDate),
        )
        InfoRow(
            label = "Observations used",
            value = orbital.observationsUsed?.toString() ?: "—",
        )
        InfoRow(
            label = "Orbit uncertainty",
            value = orbital.orbitUncertainty ?: "—",
        )
    }
}

private fun orbitLabel(orbital: OrbitalProfile): String {
    val className = when (orbital.orbitClassType) {
        "APO" -> "Apollo"
        "AMO" -> "Amor"
        "ATE" -> "Aten"
        "IEO" -> "Atira"
        "MCA" -> "Mars-crossing"
        "IMB" -> "Inner main belt"
        "MBA" -> "Main belt"
        "TNO" -> "Trans-Neptunian"
        else -> null
    }
    return listOfNotNull(orbital.orbitClassType, className)
        .joinToString(" · ")
        .ifBlank { "—" }
}
