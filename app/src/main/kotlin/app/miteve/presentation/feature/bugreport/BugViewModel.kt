package app.miteve.presentation.feature.bugreport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.miteve.core.result.ApiResult
import app.miteve.domain.session.SessionRepository
import app.miteve.domain.usecase.SubmitBugUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BugUiState(
    val message: String = "",
    val sending: Boolean = false,
    val sent: Boolean = false,
    val error: String? = null,
)

sealed interface BugIntent {
    data class Message(val value: String) : BugIntent

    data object Submit : BugIntent

    data object Reset : BugIntent
}

@HiltViewModel
class BugViewModel @Inject constructor(
    private val submitBug: SubmitBugUseCase,
    private val sessionRepository: SessionRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(BugUiState())
    val uiState: StateFlow<BugUiState> = _uiState.asStateFlow()

    fun onIntent(intent: BugIntent) {
        when (intent) {
            is BugIntent.Message -> _uiState.update { it.copy(message = intent.value, error = null) }
            is BugIntent.Submit -> submit()
            is BugIntent.Reset -> _uiState.update { BugUiState() }
        }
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
                _uiState.update { it.copy(sending = false, error = "Inicia sesión para reportar") }
                return@launch
            }
            when (val result = submitBug(userId, text)) {
                is ApiResult.Success -> _uiState.update { it.copy(sending = false, sent = true, message = "") }
                is ApiResult.Error -> _uiState.update { it.copy(sending = false, error = result.message) }
                is ApiResult.Loading -> Unit
            }
        }
    }
}
