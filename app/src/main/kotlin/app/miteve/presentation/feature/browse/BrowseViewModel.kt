package app.miteve.presentation.feature.browse

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.miteve.core.result.ApiResult
import app.miteve.domain.model.TmdbDetail
import app.miteve.domain.model.TmdbTitle
import app.miteve.domain.session.SessionRepository
import app.miteve.domain.usecase.CheckSuggestedExistsUseCase
import app.miteve.domain.usecase.GetTmdbDetailUseCase
import app.miteve.domain.usecase.GetTmdbSimilarUseCase
import app.miteve.domain.usecase.SubmitSuggestUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BrowseUiState(
    val isLoading: Boolean = true,
    val detail: TmdbDetail? = null,
    val movie: Boolean = true,
    val message: String = "",
    val sending: Boolean = false,
    val sent: Boolean = false,
    val showForm: Boolean = false,
    val alreadyRequested: Boolean = false,
    val checkingRequested: Boolean = false,
    val error: String? = null,
    val similar: List<TmdbTitle> = emptyList(),
    val similarLoading: Boolean = false,
)

sealed interface BrowseIntent {
    data class Message(val value: String) : BrowseIntent

    data object Submit : BrowseIntent

    data object Retry : BrowseIntent

    data object ToggleForm : BrowseIntent
}

@HiltViewModel
class BrowseViewModel @Inject constructor(
    private val getDetail: GetTmdbDetailUseCase,
    private val getSimilar: GetTmdbSimilarUseCase,
    private val submitSuggest: SubmitSuggestUseCase,
    private val checkSuggested: CheckSuggestedExistsUseCase,
    private val sessionRepository: SessionRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val type: String = savedStateHandle.get<String>("type").orEmpty()
    private val tmdbId: Long? = savedStateHandle.get<String>("tmdbId")?.toLongOrNull()
    private val movie: Boolean = type == "movie"

    private val _uiState = MutableStateFlow(
        BrowseUiState(movie = movie, isLoading = tmdbId != null),
    )
    val uiState: StateFlow<BrowseUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun onIntent(intent: BrowseIntent) {
        when (intent) {
            is BrowseIntent.Message -> _uiState.update { it.copy(message = intent.value, error = null) }
            is BrowseIntent.Submit -> submit()
            is BrowseIntent.Retry -> load()
            is BrowseIntent.ToggleForm -> _uiState.update { it.copy(showForm = !it.showForm) }
        }
    }

    private fun load() {
        val id = tmdbId
        if (id == null) {
            _uiState.update { it.copy(isLoading = false, error = "Contenido no válido") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, alreadyRequested = false, checkingRequested = true) }
            when (val exists = checkSuggested(id, movie)) {
                is ApiResult.Success -> _uiState.update { it.copy(alreadyRequested = exists.data, checkingRequested = false) }
                else -> _uiState.update { it.copy(checkingRequested = false) }
            }
            when (val result = getDetail(movie, id)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, detail = result.data) }
                    loadSimilar(movie, id)
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
                is ApiResult.Loading -> _uiState.update { it.copy(isLoading = true) }
            }
        }
    }

    private fun loadSimilar(movie: Boolean, id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(similarLoading = true) }
            when (val result = getSimilar(movie, id)) {
                is ApiResult.Success -> _uiState.update { it.copy(similarLoading = false, similar = result.data) }
                else -> _uiState.update { it.copy(similarLoading = false) }
            }
        }
    }

    private fun submit() {
        // Motivo opcional como la web; vacío → texto por defecto con el TMDB id.
        val text = _uiState.value.message.trim().ifBlank {
            val id = tmdbId ?: return
            "Solicitud de contenido TMDB #$id"
        }
        val id = tmdbId
        if (id == null) {
            _uiState.update { it.copy(error = "Contenido no válido") }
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
                _uiState.update { it.copy(sending = false, error = "Inicia sesión para solicitar") }
                return@launch
            }
            when (val result = submitSuggest(userId, text, movie, id)) {
                is ApiResult.Success -> _uiState.update { it.copy(sending = false, sent = true, alreadyRequested = true, message = "") }
                is ApiResult.Error -> _uiState.update { it.copy(sending = false, error = result.message) }
                is ApiResult.Loading -> Unit
            }
        }
    }
}
