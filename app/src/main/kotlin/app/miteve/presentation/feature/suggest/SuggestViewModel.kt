package app.miteve.presentation.feature.suggest

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.miteve.core.result.ApiResult
import app.miteve.domain.model.TmdbGenreRow
import app.miteve.domain.model.TmdbTitle
import app.miteve.domain.session.SessionRepository
import app.miteve.domain.usecase.GetExistingTitlesUseCase
import app.miteve.domain.usecase.GetTmdbRowsUseCase
import app.miteve.domain.usecase.SearchTmdbUseCase
import app.miteve.domain.usecase.SubmitSuggestUseCase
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

data class SuggestUiState(
    val message: String = "",
    val movie: Boolean = true,
    val sending: Boolean = false,
    val sent: Boolean = false,
    val error: String? = null,
    val query: String = "",
    val searching: Boolean = false,
    val searchResults: List<TmdbTitle> = emptyList(),
    val rows: List<TmdbGenreRow> = emptyList(),
    val rowsLoading: Boolean = true,
    val rowsError: String? = null,
)

sealed interface SuggestIntent {
    data class Message(val value: String) : SuggestIntent

    data class Type(val movie: Boolean) : SuggestIntent

    data object Submit : SuggestIntent

    data object Reset : SuggestIntent

    data class Query(val value: String) : SuggestIntent

    data object RetryRows : SuggestIntent
}

@HiltViewModel
class SuggestViewModel @Inject constructor(
    private val submitSuggest: SubmitSuggestUseCase,
    private val sessionRepository: SessionRepository,
    private val getRows: GetTmdbRowsUseCase,
    private val searchTmdb: SearchTmdbUseCase,
    private val getExistingTitles: GetExistingTitlesUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SuggestUiState())
    val uiState: StateFlow<SuggestUiState> = _uiState.asStateFlow()
    private var searchJob: Job? = null

    init {
        loadRows()
    }

    fun onIntent(intent: SuggestIntent) {
        when (intent) {
            is SuggestIntent.Message -> _uiState.update { it.copy(message = intent.value, error = null) }
            is SuggestIntent.Type -> {
                _uiState.update { it.copy(movie = intent.movie, rows = emptyList(), searchResults = emptyList(), query = "") }
                loadRows()
            }
            is SuggestIntent.Submit -> submit()
            is SuggestIntent.Reset -> _uiState.update { SuggestUiState(movie = _uiState.value.movie) }.also { loadRows() }
            is SuggestIntent.Query -> {
                _uiState.update { it.copy(query = intent.value) }
                searchJob?.cancel()
                if (intent.value.trim().length >= 3) {
                    searchJob = viewModelScope.launch {
                        delay(400)
                        doSearch(intent.value.trim())
                    }
                }
            }
            is SuggestIntent.RetryRows -> loadRows()
        }
    }

    private fun loadRows() {
        viewModelScope.launch {
            _uiState.update { it.copy(rowsLoading = true, rowsError = null) }
            val existing = existingTitles()
            when (val result = getRows(_uiState.value.movie)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        rowsLoading = false,
                        rows = result.data.mapNotNull { row ->
                            row.copy(items = row.items.filterNot { item -> existing.contains(normalize(item.title)) })
                                .takeIf { it.items.isNotEmpty() }
                        },
                    )
                }
                is ApiResult.Error -> _uiState.update { it.copy(rowsLoading = false, rowsError = result.message) }
                is ApiResult.Loading -> _uiState.update { it.copy(rowsLoading = true) }
            }
        }
    }

    private fun doSearch(query: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(searching = true) }
            val existing = existingTitles()
            when (val result = searchTmdb(_uiState.value.movie, query)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        searching = false,
                        searchResults = result.data
                            .filterNot { item -> existing.contains(normalize(item.title)) }
                            .take(MAX_SEARCH_RESULTS),
                    )
                }
                is ApiResult.Error -> _uiState.update { it.copy(searching = false) }
                is ApiResult.Loading -> _uiState.update { it.copy(searching = true) }
            }
        }
    }

    private suspend fun existingTitles(): Set<String> =
        (getExistingTitles() as? ApiResult.Success)?.data.orEmpty()

    private fun normalize(title: String): String =
        GetExistingTitlesUseCase.normalizeTitle(title)

    companion object {
        /** Máx. resultados de búsqueda, como la web. */
        const val MAX_SEARCH_RESULTS = 8
    }

    private fun submit() {
        val text = _uiState.value.message.trim()
        if (text.length < 10) {
            _uiState.update { it.copy(error = "Mínimo 10 caracteres") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(sending = true, error = null) }
            val userId = try {
                sessionRepository.userId.first()
            } catch (_: Exception) {
                null
            }
            if (userId == null) {
                _uiState.update { it.copy(sending = false, error = "Inicia sesión para sugerir") }
                return@launch
            }
            when (val result = submitSuggest(userId, text, _uiState.value.movie)) {
                is ApiResult.Success -> _uiState.update { it.copy(sending = false, sent = true, message = "") }
                is ApiResult.Error -> _uiState.update { it.copy(sending = false, error = result.message) }
                is ApiResult.Loading -> Unit
            }
        }
    }
}
