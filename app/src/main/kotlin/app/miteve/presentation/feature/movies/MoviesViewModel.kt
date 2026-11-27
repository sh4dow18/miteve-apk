package app.miteve.presentation.feature.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.miteve.core.result.ApiResult
import app.miteve.domain.usecase.GetContentUseCase
import app.miteve.domain.usecase.GetMoviesContainersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MoviesViewModel @Inject constructor(
    private val getMovies: GetMoviesContainersUseCase,
    private val getContent: GetContentUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(MoviesUiState())
    val uiState: StateFlow<MoviesUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun onIntent(intent: MoviesIntent) {
        if (intent is MoviesIntent.Retry) {
            load()
        }
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, message = null) }
            when (val result = getMovies()) {
                is ApiResult.Loading -> _uiState.update { it.copy(isLoading = true) }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, message = result.message)
                }
                is ApiResult.Success -> {
                    val containers = result.data
                    // Parity with pickRandomContainerContent.ts
                    val randomContainer = containers.randomOrNull()
                    val randomContent = randomContainer?.items?.randomOrNull()
                    val hero = if (randomContent != null) {
                        (getContent(randomContent.id) as? ApiResult.Success)?.data
                            ?: randomContent
                    } else {
                        null
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            containers = containers,
                            hero = hero,
                        )
                    }
                }
            }
        }
    }
}
