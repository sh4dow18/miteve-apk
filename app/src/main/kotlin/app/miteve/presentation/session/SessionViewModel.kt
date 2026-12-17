package app.miteve.presentation.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.miteve.domain.session.Session
import app.miteve.domain.session.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class SessionUiState(
    val session: Session = Session(),
    val isReady: Boolean = false,
)

@HiltViewModel
class SessionViewModel @Inject constructor(
    sessionRepository: SessionRepository,
) : ViewModel() {
    val uiState: StateFlow<SessionUiState> = sessionRepository.session
        .map { SessionUiState(session = it, isReady = true) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SessionUiState())

    private val _deniedEvent = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val deniedEvent: SharedFlow<String> = _deniedEvent.asSharedFlow()

    fun deny(message: String) {
        _deniedEvent.tryEmit(message)
    }
}
