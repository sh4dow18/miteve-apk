package app.miteve.presentation.feature.genre

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.miteve.core.result.ApiResult
import app.miteve.domain.usecase.GetContentsByGenreUseCase
import app.miteve.domain.usecase.GetGenresUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GenreViewModel @Inject constructor(
    private val getGenres: GetGenresUseCase,
    private val getByGenre: GetContentsByGenreUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val preselectedId: Long? = savedStateHandle.get<String>("genreId")?.toLongOrNull()
    private val _uiState = MutableStateFlow(GenreUiState())
    val uiState: StateFlow<GenreUiState> = _uiState.asStateFlow()

    init {
        loadGenres()
    }

    fun onIntent(intent: GenreIntent) {
        when (intent) {
            is GenreIntent.Select -> loadByGenre(intent.genreId, 0)
            is GenreIntent.Page -> {
                val id = _uiState.value.selectedGenreId ?: return
                loadByGenre(id, intent.page)
            }
            is GenreIntent.Retry -> {
                val id = _uiState.value.selectedGenreId
                if (id != null) {
                    loadByGenre(id, _uiState.value.page)
                } else {
                    loadGenres()
                }
            }
        }
    }

    private fun loadGenres() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, message = null) }
            when (val result = getGenres()) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, genres = result.data) }
                    preselectedId?.let { id ->
                        if (result.data.any { it.id == id }) {
                            loadByGenre(id, 0)
                        }
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, message = result.message)
                }
                is ApiResult.Loading -> _uiState.update { it.copy(isLoading = true) }
            }
        }
    }

    private fun loadByGenre(genreId: Long, page: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, selectedGenreId = genreId, page = page) }
            when (val result = getByGenre(genreId, page)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        items = result.data.items,
                        page = result.data.page,
                        totalPages = result.data.totalPages,
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, message = result.message)
                }
                is ApiResult.Loading -> _uiState.update { it.copy(isLoading = true) }
            }
        }
    }
}
