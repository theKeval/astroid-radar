package com.astroidradar.ui.list

import com.astroidradar.testing.FakeNeoDataSource
import com.astroidradar.testing.MainDispatcherRule
import com.astroidradar.testing.sampleAsteroid
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AsteroidListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `successful load exposes asteroids and clears loading`() = runTest {
        val repository = FakeNeoDataSource().apply {
            enqueueFeedSuccess(sampleAsteroid("1"), sampleAsteroid("2", hazardous = true))
        }

        val viewModel = AsteroidListViewModel(repository)
        val state = viewModel.uiState.value

        assertEquals(2, state.asteroids.size)
        assertEquals(1, state.hazardousCount)
        assertFalse(state.isLoading)
        assertNull(state.error)
    }

    @Test
    fun `failed load exposes a readable error instead of an empty sky`() = runTest {
        val repository = FakeNeoDataSource().apply {
            enqueueFeedFailure(IOException("offline"))
        }

        val viewModel = AsteroidListViewModel(repository)
        val state = viewModel.uiState.value

        assertEquals(
            "No connection to NASA. Check your internet and try again.",
            state.error,
        )
        assertTrue(state.asteroids.isEmpty())
        assertFalse(state.isLoading)
    }

    @Test
    fun `retry after a failure recovers and clears the error`() = runTest {
        val repository = FakeNeoDataSource().apply {
            enqueueFeedFailure(IOException("offline"))
            enqueueFeedSuccess(sampleAsteroid("42"))
        }

        val viewModel = AsteroidListViewModel(repository)
        assertEquals(
            "No connection to NASA. Check your internet and try again.",
            viewModel.uiState.value.error,
        )

        viewModel.refresh()

        val state = viewModel.uiState.value
        assertNull(state.error)
        assertEquals(1, state.asteroids.size)
        assertEquals("42", state.asteroids.single().id)
        assertEquals(2, repository.feedCalls)
    }

    @Test
    fun `failed refresh keeps the data already on screen`() = runTest {
        val repository = FakeNeoDataSource().apply {
            enqueueFeedSuccess(sampleAsteroid("1"), sampleAsteroid("2"))
            enqueueFeedFailure(IOException("dropped"))
        }

        val viewModel = AsteroidListViewModel(repository)
        assertEquals(2, viewModel.uiState.value.asteroids.size)

        viewModel.refresh()

        val state = viewModel.uiState.value
        assertEquals(2, state.asteroids.size)
        assertEquals(
            "No connection to NASA. Check your internet and try again.",
            state.error,
        )
        assertFalse(state.isLoading)
        assertFalse(state.isRefreshing)
    }

    @Test
    fun `refresh is ignored while a request is still in flight`() = runTest {
        val gate = CompletableDeferred<Unit>()
        val repository = FakeNeoDataSource().apply {
            enqueueFeedSuccess(sampleAsteroid("1"))
            this.gate = gate
        }

        val viewModel = AsteroidListViewModel(repository)
        assertTrue(viewModel.uiState.value.isLoading)

        viewModel.refresh()
        viewModel.refresh()

        assertEquals(1, repository.feedCalls)

        gate.complete(Unit)

        assertEquals(1, viewModel.uiState.value.asteroids.size)
        assertEquals(1, repository.feedCalls)
    }
}
