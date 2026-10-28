package com.astroidradar.data

import com.astroidradar.BuildConfig
import com.astroidradar.data.remote.NasaNeoApi
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Minimal manual dependency container - enough for a two-screen app.
 */
object Graph {

    private const val BASE_URL = "https://api.nasa.gov/"

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(httpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val neoApi: NasaNeoApi = retrofit.create(NasaNeoApi::class.java)

    val repository: NeoRepository by lazy {
        NeoRepository(api = neoApi, apiKey = BuildConfig.NASA_API_KEY)
    }
}
