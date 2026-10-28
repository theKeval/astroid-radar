package com.astroidradar.data.model

import java.time.LocalDate
import kotlin.math.abs

/**
 * UI-friendly representation of a near-Earth object returned by NASA's NeoWs API.
 */
data class Asteroid(
    val id: String,
    val name: String,
    val isPotentiallyHazardous: Boolean,
    val isSentryObject: Boolean,
    val jplUrl: String,
    val absoluteMagnitude: Double?,
    val diameterMinMeters: Double?,
    val diameterMaxMeters: Double?,
    val approaches: List<CloseApproach>,
    val orbital: OrbitalProfile?,
) {
    /** "2010 CF19" for "518810 (2010 CF19)", otherwise the full name. */
    val displayName: String
        get() = if (name.contains('(') && name.contains(')')) {
            name.substringAfter('(').substringBefore(')').trim()
        } else {
            name
        }

    /** NASA's numeric designation, e.g. "518810". */
    val designation: String
        get() = name.substringBefore('(').trim().ifBlank { id }

    /**
     * The approach closest to now. For a feed object this is simply its entry;
     * for the full NASA record it picks the most relevant of dozens of visits.
     */
    fun relevantApproach(nowMillis: Long = System.currentTimeMillis()): CloseApproach? =
        approaches.minByOrNull { abs(it.epochMillis - nowMillis) }
}

data class CloseApproach(
    val epochMillis: Long,
    val date: LocalDate?,
    val velocityKmPerSecond: Double?,
    val missDistanceLunar: Double?,
    val missDistanceKm: Double?,
    val orbitingBody: String,
)

data class OrbitalProfile(
    val orbitClassType: String?,
    val orbitClassDescription: String?,
    val eccentricity: Double?,
    val inclinationDegrees: Double?,
    val semiMajorAxisAu: Double?,
    val perihelionAu: Double?,
    val aphelionAu: Double?,
    val orbitalPeriodDays: Double?,
    val firstObservationDate: String?,
    val lastObservationDate: String?,
    val observationsUsed: Int?,
    val orbitUncertainty: String?,
)
