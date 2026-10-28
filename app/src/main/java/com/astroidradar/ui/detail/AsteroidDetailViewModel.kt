package com.astroidradar.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.astroidradar.data.Graph
import com.astroidradar.data.NeoDataSource
import com.astroidradar.data.model.Asteroid
import com.astroidradar.ui.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AsteroidDetailUiState(
    val asteroid: Asteroid? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    val detailsWarning: String? = null,
)

class AsteroidDetailViewModel(
    private val asteroidId: String,
    private val repository: NeoDataSource = Graph.repository,
) : ViewModel() {

    private val cachedAsteroid = repository.getCachedAsteroid(asteroidId)

    private val _uiState = MutableStateFlow(
        AsteroidDetailUiState(
            asteroid = cachedAsteroid,
            isLoading = cachedAsteroid == null,
        ),
    )
    val uiState: StateFlow<AsteroidDetailUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = it.asteroid == null,
                    error = null,
                    detailsWarning = null,
                )
            }

            runCatching { repository.getAsteroidDetails(asteroidId) }
                .onSuccess { asteroid ->
                    _uiState.value = AsteroidDetailUiState(
                        asteroid = asteroid,
                        isLoading = false,
                    )
                }
                .onFailure { throwable ->
                    val message = throwable.toUserMessage()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = if (it.asteroid == null) message else null,
                            detailsWarning = if (it.asteroid != null) message else null,
                        )
                    }
                }
        }
    }

    companion object {
        fun factory(asteroidId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer { AsteroidDetailViewModel(asteroidId) }
        }
    }
}
