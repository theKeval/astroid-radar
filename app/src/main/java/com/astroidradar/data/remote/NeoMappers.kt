package com.astroidradar.data.remote

import com.astroidradar.data.model.Asteroid
import com.astroidradar.data.model.CloseApproach
import com.astroidradar.data.model.OrbitalProfile
import java.time.LocalDate
import java.time.ZoneOffset

fun NeoDto.toAsteroid(): Asteroid? {
    val objectId = id?.takeIf { it.isNotBlank() } ?: return null
    val objectName = name?.takeIf { it.isNotBlank() } ?: objectId

    return Asteroid(
        id = objectId,
        name = objectName,
        isPotentiallyHazardous = isPotentiallyHazardous == true,
        isSentryObject = isSentryObject == true,
        jplUrl = jplUrl ?: "https://ssd.jpl.nasa.gov/tools/sbdb_lookup.html#/?sstr=$objectId",
        absoluteMagnitude = absoluteMagnitude,
        diameterMinMeters = estimatedDiameter?.meters?.min,
        diameterMaxMeters = estimatedDiameter?.meters?.max,
        approaches = closeApproaches.orEmpty()
            .mapNotNull { it.toCloseApproach() }
            .sortedBy { it.epochMillis },
        orbital = orbitalData?.toOrbitalProfile(),
    )
}

private fun CloseApproachDto.toCloseApproach(): CloseApproach? {
    val parsedDate = date?.let { value -> runCatching { LocalDate.parse(value) }.getOrNull() }
    val epoch = epochMillis ?: parsedDate
        ?.atStartOfDay()
        ?.toInstant(ZoneOffset.UTC)
        ?.toEpochMilli()
        ?: return null

    return CloseApproach(
        epochMillis = epoch,
        date = parsedDate,
        velocityKmPerSecond = velocity?.kilometersPerSecond?.toDoubleOrNull(),
        missDistanceLunar = missDistance?.lunar?.toDoubleOrNull(),
        missDistanceKm = missDistance?.kilometers?.toDoubleOrNull(),
        orbitingBody = orbitingBody?.takeIf { it.isNotBlank() } ?: "Earth",
    )
}

private fun OrbitalDataDto.toOrbitalProfile(): OrbitalProfile = OrbitalProfile(
    orbitClassType = orbitClass?.type,
    orbitClassDescription = orbitClass?.description,
    eccentricity = eccentricity?.toDoubleOrNull(),
    inclinationDegrees = inclination?.toDoubleOrNull(),
    semiMajorAxisAu = semiMajorAxis?.toDoubleOrNull(),
    perihelionAu = perihelion?.toDoubleOrNull(),
    aphelionAu = aphelion?.toDoubleOrNull(),
    orbitalPeriodDays = orbitalPeriod?.toDoubleOrNull(),
    firstObservationDate = firstObservation,
    lastObservationDate = lastObservation,
    observationsUsed = observationsUsed,
    orbitUncertainty = orbitUncertainty,
)
