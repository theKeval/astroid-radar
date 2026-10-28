package com.astroidradar.data

import com.astroidradar.data.model.Asteroid
import com.astroidradar.data.remote.NasaNeoApi
import com.astroidradar.data.remote.toAsteroid
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Single source of truth for near-Earth object data.
 *
 * A small in-memory cache lets the detail screen render instantly from the feed
 * data while the richer orbital record is fetched in the background.
 */
class NeoRepository(
    private val api: NasaNeoApi,
    private val apiKey: String,
) {
    private val cache = ConcurrentHashMap<String, Asteroid>()

    suspend fun getUpcomingAsteroids(days: Int = DEFAULT_DAYS): List<Asteroid> =
        withContext(Dispatchers.IO) {
            val today = LocalDate.now(ZoneOffset.UTC)
            val lastDay = today.plusDays((days - 1).coerceAtLeast(0).toLong())

            val feed = api.getFeed(
                startDate = today.toString(),
                endDate = lastDay.toString(),
                apiKey = apiKey,
            )

            val asteroids = feed.nearEarthObjects
                .orEmpty()
                .values
                .flatten()
                .mapNotNull { it.toAsteroid() }
                .sortedBy { it.relevantApproach()?.epochMillis ?: Long.MAX_VALUE }
                // A single object can appear on more than one feed date.
                .distinctBy { it.id }

            asteroids.forEach { cache[it.id] = it }
            asteroids
        }

    fun getCachedAsteroid(id: String): Asteroid? = cache[id]

    suspend fun getAsteroidDetails(id: String): Asteroid =
        withContext(Dispatchers.IO) {
            api.getAsteroid(id = id, apiKey = apiKey).toAsteroid()
                ?: error("NASA returned an empty record for object $id")
        }.also { cache[it.id] = it }

    private companion object {
        const val DEFAULT_DAYS = 7
    }
}
