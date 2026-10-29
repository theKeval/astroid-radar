package com.astroidradar.ui.list

import androidx.lifecycle.ViewModel
import com.astroidradar.data.Graph
import com.astroidradar.data.NeoDataSource
import com.astroidradar.data.model.Asteroid
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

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

    // TODO(E1): kick the first load off when the screen opens.
    // TODO(E2): publish loading / refreshing state before the call.
    // TODO(E3): map the result to success (asteroids) or failure (error message).
    fun refresh() {
        // Nothing is wired yet: the screen renders the empty state.
    }
}
