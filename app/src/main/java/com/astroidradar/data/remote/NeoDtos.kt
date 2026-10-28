package com.astroidradar.data.remote

import com.google.gson.annotations.SerializedName

/**
 * Wire models for NASA's Near Earth Object Web Service (NeoWs).
 * All fields are nullable because Gson populates objects reflectively and
 * different endpoints omit different sections.
 */
data class NeoFeedResponse(
    @SerializedName("near_earth_objects")
    val nearEarthObjects: Map<String, List<NeoDto>>? = null,
)

data class NeoDto(
    val id: String? = null,
    val name: String? = null,
    @SerializedName("nasa_jpl_url")
    val jplUrl: String? = null,
    @SerializedName("absolute_magnitude_h")
    val absoluteMagnitude: Double? = null,
    @SerializedName("is_potentially_hazardous_asteroid")
    val isPotentiallyHazardous: Boolean? = null,
    @SerializedName("is_sentry_object")
    val isSentryObject: Boolean? = null,
    @SerializedName("estimated_diameter")
    val estimatedDiameter: EstimatedDiameterDto? = null,
    @SerializedName("close_approach_data")
    val closeApproaches: List<CloseApproachDto>? = null,
    @SerializedName("orbital_data")
    val orbitalData: OrbitalDataDto? = null,
)

data class EstimatedDiameterDto(
    val meters: DiameterRangeDto? = null,
)

data class DiameterRangeDto(
    @SerializedName("estimated_diameter_min")
    val min: Double? = null,
    @SerializedName("estimated_diameter_max")
    val max: Double? = null,
)

data class CloseApproachDto(
    @SerializedName("close_approach_date")
    val date: String? = null,
    @SerializedName("epoch_date_close_approach")
    val epochMillis: Long? = null,
    @SerializedName("relative_velocity")
    val velocity: VelocityDto? = null,
    @SerializedName("miss_distance")
    val missDistance: MissDistanceDto? = null,
    @SerializedName("orbiting_body")
    val orbitingBody: String? = null,
)

data class VelocityDto(
    @SerializedName("kilometers_per_second")
    val kilometersPerSecond: String? = null,
)

data class MissDistanceDto(
    val lunar: String? = null,
    val kilometers: String? = null,
)

data class OrbitalDataDto(
    @SerializedName("orbit_class")
    val orbitClass: OrbitClassDto? = null,
    val eccentricity: String? = null,
    val inclination: String? = null,
    @SerializedName("semi_major_axis")
    val semiMajorAxis: String? = null,
    @SerializedName("perihelion_distance")
    val perihelion: String? = null,
    @SerializedName("aphelion_distance")
    val aphelion: String? = null,
    @SerializedName("orbital_period")
    val orbitalPeriod: String? = null,
    @SerializedName("first_observation_date")
    val firstObservation: String? = null,
    @SerializedName("last_observation_date")
    val lastObservation: String? = null,
    @SerializedName("observations_used")
    val observationsUsed: Int? = null,
    @SerializedName("orbit_uncertainty")
    val orbitUncertainty: String? = null,
)

data class OrbitClassDto(
    @SerializedName("orbit_class_type")
    val type: String? = null,
    @SerializedName("orbit_class_description")
    val description: String? = null,
)
