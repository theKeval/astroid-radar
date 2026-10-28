package com.astroidradar.data

import com.astroidradar.data.model.Asteroid

/**
 * The data the screens need from NASA.
 *
 * The UI depends on this interface rather than on [NeoRepository] directly so that
 * tests (and debug builds) can drive the screens with synthetic fixtures instead of
 * hitting the network. Production code binds it to [NeoRepository] in [Graph].
 */
interface NeoDataSource {

    /** Close approaches for the next [days] days, closest first. */
    suspend fun getUpcomingAsteroids(days: Int = DEFAULT_DAYS): List<Asteroid>

    /** Object from the feed cache, if the list screen already loaded it. */
    fun getCachedAsteroid(id: String): Asteroid?

    /** Full record for a single object. */
    suspend fun getAsteroidDetails(id: String): Asteroid

    companion object {
        const val DEFAULT_DAYS = 7
    }
}
