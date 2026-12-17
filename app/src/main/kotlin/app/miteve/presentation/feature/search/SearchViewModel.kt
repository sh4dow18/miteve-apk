package app.miteve.presentation.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.miteve.core.result.ApiResult
import app.miteve.domain.model.Content
import app.miteve.domain.model.Genre
import app.miteve.domain.session.SessionRepository
import app.miteve.domain.usecase.GetContentsByGenreUseCase
import app.miteve.domain.usecase.GetGenresUseCase
import app.miteve.domain.usecase.GetRecommendationsUseCase
import app.miteve.domain.usecase.GetTopWatchedUseCase
import app.miteve.domain.usecase.SearchContentsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val results: List<Content> = emptyList(),
    val defaultItems: List<Content> = emptyList(),
    val defaultTitle: String = "Tendencias",
    val genres: List<Genre> = emptyList(),
    val message: String? = null,
    val hasSubmitted: Boolean = false,
    val selectedGenre: Genre? = null,
    val genreItems: List<Content> = emptyList(),
) {
    val resultLabel: String = if (!hasSubmitted) {
        "Escribe al menos 3 caracteres y presiona buscar"
    } else if (isLoading) {
        "Buscando..."
    } else {
        "${results.size} resultado(s)"
    }
}

sealed interface SearchIntent {
    data class QueryChange(val query: String) : SearchIntent

    data object Submit : SearchIntent

    data object Clear : SearchIntent

    data class SelectGenre(val genreId: Long) : SearchIntent

    data object Retry : SearchIntent
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchContents: SearchContentsUseCase,
    private val getGenres: GetGenresUseCase,
    private val getRecommendations: GetRecommendationsUseCase,
    private val sessionRepository: SessionRepository,
    private val getTopWatched: GetTopWatchedUseCase,
    private val getContentsByGenre: GetContentsByGenreUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()
    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            when (val genres = getGenres()) {
                is ApiResult.Success -> _uiState.update { it.copy(genres = genres.data) }
                else -> Unit
            }
            val profileId = try {
                sessionRepository.session.first().profile?.id?.toLongOrNull()
            } catch (_: Exception) {
                null
            }
            if (profileId != null) {
                when (val rec = getRecommendations(profileId)) {
                    is ApiResult.Success -> _uiState.update {
                        it.copy(defaultItems = rec.data, defaultTitle = "Recomendado para ti")
                    }
                    else -> loadTrending()
                }
            } else {
                loadTrending()
            }
        }
    }

    private suspend fun loadTrending() {
        when (val trending = getTopWatched()) {
            is ApiResult.Success -> _uiState.update {
                it.copy(defaultItems = trending.data, defaultTitle = "Tendencias")
            }
            else -> Unit
        }
    }

    fun onIntent(intent: SearchIntent) {
        when (intent) {
            is SearchIntent.QueryChange -> {
                _uiState.update {
                    it.copy(
                        query = intent.query,
                        hasSubmitted = false,
                        selectedGenre = null,
                        genreItems = emptyList(),
                    )
                }
                searchJob?.cancel()
                if (intent.query.trim().length >= 3) {
                    searchJob = viewModelScope.launch {
                        delay(400)
                        doSearch(intent.query.trim())
                    }
                } else if (intent.query.isBlank()) {
                    _uiState.update { it.copy(results = emptyList(), message = null) }
                }
            }
            is SearchIntent.Submit -> doSearch(_uiState.value.query.trim())
            is SearchIntent.Clear -> _uiState.update {
                it.copy(
                    query = "",
                    results = emptyList(),
                    hasSubmitted = false,
                    message = null,
                    selectedGenre = null,
                    genreItems = emptyList(),
                )
            }
            is SearchIntent.SelectGenre -> selectGenre(intent.genreId)
            is SearchIntent.Retry -> {
                val genre = _uiState.value.selectedGenre
                if (genre != null) {
                    loadGenre(genre)
                } else {
                    doSearch(_uiState.value.query.trim())
                }
            }
        }
    }

    private fun selectGenre(genreId: Long) {
        if (_uiState.value.selectedGenre?.id == genreId) {
            // Toggle: clearing returns to recommendations/results depending on query.
            _uiState.update { it.copy(selectedGenre = null, genreItems = emptyList(), message = null) }
            return
        }
        val genre = _uiState.value.genres.find { it.id == genreId } ?: Genre(genreId, "")
        _uiState.update { it.copy(selectedGenre = genre, genreItems = emptyList()) }
        loadGenre(genre)
    }

    private fun loadGenre(genre: Genre) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, message = null) }
            when (val result = getContentsByGenre(genre.id)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, genreItems = result.data.items)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, message = result.message)
                }
                is ApiResult.Loading -> _uiState.update { it.copy(isLoading = true) }
            }
        }
    }

    private fun doSearch(query: String) {
        if (query.length < 3) {
            _uiState.update {
                it.copy(message = "Ingresa al menos 3 caracteres para buscar", hasSubmitted = true)
            }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    message = null,
                    hasSubmitted = true,
                    selectedGenre = null,
                    genreItems = emptyList(),
                )
            }
            when (val result = searchContents(query)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, results = result.data)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, message = result.message)
                }
                is ApiResult.Loading -> _uiState.update { it.copy(isLoading = true) }
            }
        }
    }
}
