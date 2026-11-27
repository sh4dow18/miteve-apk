package app.miteve.presentation.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.miteve.domain.session.Session
import app.miteve.domain.session.SessionRepository
import app.miteve.domain.usecase.LogoutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val session: Session = Session(),
    val analyticsEnabled: Boolean = true,
)

sealed interface ProfileIntent {
    data object Logout : ProfileIntent

    data object Switch : ProfileIntent

    data class Analytics(val enabled: Boolean) : ProfileIntent
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val logout: LogoutUseCase,
) : ViewModel() {
    val uiState: StateFlow<ProfileUiState> = combine(
        sessionRepository.session,
        sessionRepository.analyticsEnabled,
    ) { session, analytics ->
        ProfileUiState(session = session, analyticsEnabled = analytics)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    var onLogout: (() -> Unit)? = null
    var onSwitch: (() -> Unit)? = null

    fun onIntent(intent: ProfileIntent) {
        when (intent) {
            is ProfileIntent.Logout -> viewModelScope.launch {
                logout()
                onLogout?.invoke()
            }
            is ProfileIntent.Switch -> onSwitch?.invoke()
            is ProfileIntent.Analytics -> viewModelScope.launch {
                try {
                    sessionRepository.setAnalyticsEnabled(intent.enabled)
                } catch (_: Exception) {
                }
            }
        }
    }
}
