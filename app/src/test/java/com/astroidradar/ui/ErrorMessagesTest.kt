package com.astroidradar.ui

import java.io.IOException
import java.net.SocketTimeoutException
import okhttp3.MediaType
import okhttp3.ResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class ErrorMessagesTest {

    // Retrofit 2.11 pulls OkHttp 3.14.x, so the Kotlin extensions (toResponseBody,
    // toMediaType) are not available — use the Java factory instead.
    private fun httpError(code: Int): HttpException = HttpException(
        Response.error<Unit>(
            code,
            ResponseBody.create(MediaType.parse("application/json"), "{}"),
        ),
    )

    @Test
    fun `io failure points at the connection`() {
        assertEquals(
            "No connection to NASA. Check your internet and try again.",
            IOException("socket closed").toUserMessage(),
        )
    }

    @Test
    fun `timeout points at the connection`() {
        assertEquals(
            "NASA took too long to answer. Check your connection and try again.",
            SocketTimeoutException("timeout").toUserMessage(),
        )
    }

    @Test
    fun `rate limiting explains the demo key limit`() {
        val message = httpError(429).toUserMessage()
        assertTrue(message, message.contains("request limit"))
        assertTrue(message, message.contains("DEMO_KEY"))
    }

    @Test
    fun `server errors ask the user to try again shortly`() {
        assertEquals(
            "NASA's servers are having trouble right now. Try again shortly.",
            httpError(503).toUserMessage(),
        )
    }

    @Test
    fun `unknown failures fall back to their own message`() {
        assertEquals("boom", IllegalStateException("boom").toUserMessage())
    }
}
