package app.miteve.presentation.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.miteve.domain.model.PrefField
import app.miteve.domain.model.ProfilePrefs
import app.miteve.domain.model.toggled
import app.miteve.domain.session.Session
import app.miteve.domain.session.SessionRepository
import app.miteve.domain.usecase.GetProfilePrefsUseCase
import app.miteve.domain.usecase.LogoutUseCase
import app.miteve.domain.usecase.SaveProfilePrefsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val session: Session = Session(),
    val analyticsEnabled: Boolean = true,
    val prefs: ProfilePrefs = ProfilePrefs(),
)

sealed interface ProfileIntent {
    data object Logout : ProfileIntent

    data object Switch : ProfileIntent

    data class Analytics(val enabled: Boolean) : ProfileIntent

    data class TogglePref(val field: PrefField) : ProfileIntent
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val logout: LogoutUseCase,
    private val getPrefs: GetProfilePrefsUseCase,
    private val savePrefs: SaveProfilePrefsUseCase,
) : ViewModel() {
    private val prefs: StateFlow<ProfilePrefs> = sessionRepository.session.flatMapLatest { session ->
        session.profile?.id?.let { getPrefs(it) } ?: flowOf(ProfilePrefs())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfilePrefs())

    val uiState: StateFlow<ProfileUiState> = combine(
        sessionRepository.session,
        sessionRepository.analyticsEnabled,
        prefs,
    ) { session, analytics, prefs ->
        ProfileUiState(session = session, analyticsEnabled = analytics, prefs = prefs)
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
            is ProfileIntent.TogglePref -> viewModelScope.launch {
                try {
                    val profileId = sessionRepository.session.first().profile?.id ?: return@launch
                    savePrefs(profileId, prefs.value.toggled(intent.field))
                } catch (_: Exception) {
                }
            }
        }
    }
}
