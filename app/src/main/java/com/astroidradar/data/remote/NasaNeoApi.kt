package com.astroidradar.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface NasaNeoApi {

    /** Close approaches for a date range of at most 7 days. */
    @GET("neo/rest/v1/feed")
    suspend fun getFeed(
        @Query("start_date") startDate: String,
        @Query("end_date") endDate: String,
        @Query("api_key") apiKey: String,
    ): NeoFeedResponse

    /** Full record for one object, including orbital elements. */
    @GET("neo/rest/v1/neo/{id}")
    suspend fun getAsteroid(
        @Path("id") id: String,
        @Query("api_key") apiKey: String,
    ): NeoDto
}
