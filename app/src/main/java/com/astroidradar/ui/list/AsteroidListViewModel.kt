package com.astroidradar.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.astroidradar.data.Graph
import com.astroidradar.data.NeoDataSource
import com.astroidradar.data.model.Asteroid
import com.astroidradar.ui.toUserMessage
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AsteroidListUiState(
    val asteroids: List<Asteroid> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val lastUpdatedMillis: Long? = null,
) {
    val hazardousCount: Int
        get() = asteroids.count { it.isPotentiallyHazardous }
}

class AsteroidListViewModel(
    private val repository: NeoDataSource = Graph.repository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AsteroidListUiState())
    val uiState: StateFlow<AsteroidListUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        if (loadJob?.isActive == true) return

        loadJob = viewModelScope.launch {
            val hasData = _uiState.value.asteroids.isNotEmpty()
            _uiState.update {
                it.copy(
                    isLoading = !hasData,
                    isRefreshing = hasData,
                    error = null,
                )
            }

            runCatching { repository.getUpcomingAsteroids() }
                .onSuccess { asteroids ->
                    _uiState.update {
                        it.copy(
                            asteroids = asteroids,
                            isLoading = false,
                            isRefreshing = false,
                            error = null,
                            lastUpdatedMillis = System.currentTimeMillis(),
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            error = throwable.toUserMessage(),
                        )
                    }
                }
        }
    }
}
