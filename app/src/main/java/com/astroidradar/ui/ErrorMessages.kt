package com.astroidradar.ui

import java.io.IOException
import java.net.SocketTimeoutException
import retrofit2.HttpException

/** Turns network/API failures into short, human-readable messages. */
fun Throwable.toUserMessage(): String = when (this) {
    is SocketTimeoutException ->
        "NASA took too long to answer. Check your connection and try again."

    is HttpException -> when (code()) {
        429 -> "NASA's request limit was reached. DEMO_KEY allows 30 calls per hour - " +
            "add your own free key from api.nasa.gov to gradle.properties for more."

        404 -> "That object could not be found in NASA's database."

        in 500..599 -> "NASA's servers are having trouble right now. Try again shortly."

        else -> "NASA returned an error (HTTP ${code()})."
    }

    is IOException ->
        "No connection to NASA. Check your internet and try again."

    else -> message?.takeIf { it.isNotBlank() } ?: "Something went wrong."
}
