package com.astroidradar.testing

import com.astroidradar.data.NeoDataSource
import com.astroidradar.data.model.Asteroid
import com.astroidradar.data.model.CloseApproach
import kotlinx.coroutines.CompletableDeferred

/**
 * Scriptable stand-in for the NASA feed.
 *
 * Queue the responses a test needs and the ViewModel sees exactly those, in order,
 * with no network, no clock and no API key involved.
 */
class FakeNeoDataSource : NeoDataSource {

    private val feedResponses = ArrayDeque<Result<List<Asteroid>>>()

    /** When set, the next feed call suspends until the deferred completes. */
    var gate: CompletableDeferred<Unit>? = null

    var feedCalls: Int = 0
        private set

    fun enqueueFeedSuccess(vararg asteroids: Asteroid) {
        feedResponses.addLast(Result.success(asteroids.toList()))
    }

    fun enqueueFeedFailure(error: Throwable) {
        feedResponses.addLast(Result.failure(error))
    }

    override suspend fun getUpcomingAsteroids(days: Int): List<Asteroid> {
        feedCalls++
        gate?.await()
        return feedResponses.removeFirstOrNull()?.getOrThrow()
            ?: error("No feed fixture queued for call #$feedCalls")
    }

    override fun getCachedAsteroid(id: String): Asteroid? = null

    override suspend fun getAsteroidDetails(id: String): Asteroid =
        error("Detail fixtures are out of scope for these tests")
}

/** Minimal feed object; fill in only what a test cares about. */
fun sampleAsteroid(
    id: String,
    name: String = "Object $id",
    hazardous: Boolean = false,
): Asteroid = Asteroid(
    id = id,
    name = name,
    isPotentiallyHazardous = hazardous,
    isSentryObject = false,
    jplUrl = "https://ssd.jpl.nasa.gov/tools/sbdb_lookup.html#/?sstr=$id",
    absoluteMagnitude = 22.1,
    diameterMinMeters = 10.0,
    diameterMaxMeters = 22.0,
    approaches = listOf(
        CloseApproach(
            epochMillis = 1_780_000_000_000,
            date = null,
            velocityKmPerSecond = 8.4,
            missDistanceLunar = 12.5,
            missDistanceKm = 4_800_000.0,
            orbitingBody = "Earth",
        ),
    ),
    orbital = null,
)
