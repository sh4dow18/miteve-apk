package app.miteve.presentation.feature.profiledetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.miteve.core.result.ApiResult
import app.miteve.domain.model.HistoryEntry
import app.miteve.domain.model.PrefField
import app.miteve.domain.model.ProfilePrefs
import app.miteve.domain.model.toggled
import app.miteve.domain.session.SessionRepository
import app.miteve.domain.usecase.GetHistoryUseCase
import app.miteve.domain.usecase.GetProfilePrefsUseCase
import app.miteve.domain.usecase.SaveProfilePrefsUseCase
import app.miteve.domain.usecase.UpdateProfileNameUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

data class ProfileDetailUiState(
    val isLoading: Boolean = true,
    val profileName: String? = null,
    val isCurrentProfile: Boolean = false,
    val history: List<HistoryEntry> = emptyList(),
    val message: String? = null,
    val showNameDialog: Boolean = false,
    val nameDraft: String = "",
    val savingName: Boolean = false,
    val prefs: ProfilePrefs = ProfilePrefs(),
    val analyticsEnabled: Boolean = true,
)

sealed interface ProfileDetailIntent {
    data object Retry : ProfileDetailIntent

    data object EditName : ProfileDetailIntent

    data class NameChange(val value: String) : ProfileDetailIntent

    data object SaveName : ProfileDetailIntent

    data object DismissDialog : ProfileDetailIntent

    data class TogglePref(val field: PrefField) : ProfileDetailIntent

    data object ToggleAnalytics : ProfileDetailIntent
}

fun formatHistoryDate(iso: String): String {
    if (iso.isBlank()) return ""
    return try {
        ZonedDateTime.parse(iso).format(
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("es")),
        )
    } catch (_: Exception) {
        iso.take(10)
    }
}

@HiltViewModel
class ProfileDetailViewModel @Inject constructor(
    private val getHistory: GetHistoryUseCase,
    private val updateName: UpdateProfileNameUseCase,
    private val sessionRepository: SessionRepository,
    private val getPrefs: GetProfilePrefsUseCase,
    private val savePrefs: SaveProfilePrefsUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val profileId: Long? = savedStateHandle.get<String>("profileId")?.toLongOrNull()

    private val _uiState = MutableStateFlow(ProfileDetailUiState())
    val uiState: StateFlow<ProfileDetailUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun onIntent(intent: ProfileDetailIntent) {
        when (intent) {
            is ProfileDetailIntent.Retry -> load()
            is ProfileDetailIntent.EditName -> {
                val name = _uiState.value.profileName.orEmpty()
                _uiState.update { it.copy(showNameDialog = true, nameDraft = name, message = null) }
            }
            is ProfileDetailIntent.NameChange -> _uiState.update { it.copy(nameDraft = intent.value) }
            is ProfileDetailIntent.SaveName -> saveName()
            is ProfileDetailIntent.DismissDialog -> _uiState.update {
                it.copy(showNameDialog = false, savingName = false)
            }
            is ProfileDetailIntent.TogglePref -> togglePref(intent.field)
            is ProfileDetailIntent.ToggleAnalytics -> toggleAnalytics()
        }
    }

    private fun load() {
        val id = profileId
        if (id == null) {
            _uiState.update { it.copy(isLoading = false, message = "Perfil no válido") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, message = null) }
            val session = try {
                sessionRepository.session.first()
            } catch (_: Exception) {
                null
            }
            val current = session?.profile != null && session.profile.id == id.toString()
            _uiState.update {
                it.copy(
                    profileName = if (current) session?.profile?.name else it.profileName,
                    isCurrentProfile = current,
                )
            }
            viewModelScope.launch {
                val prefs = try {
                    getPrefs(id.toString()).first()
                } catch (_: Exception) {
                    ProfilePrefs()
                }
                val analytics = try {
                    sessionRepository.analyticsEnabled.first()
                } catch (_: Exception) {
                    true
                }
                _uiState.update { it.copy(prefs = prefs, analyticsEnabled = analytics) }
            }
            when (val result = getHistory(id)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, history = result.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, message = result.message) }
                is ApiResult.Loading -> _uiState.update { it.copy(isLoading = true) }
            }
        }
    }

    private fun togglePref(field: PrefField) {
        val id = profileId ?: return
        viewModelScope.launch {
            try {
                val updated = _uiState.value.prefs.toggled(field)
                _uiState.update { it.copy(prefs = updated) }
                savePrefs(id.toString(), updated)
            } catch (_: Exception) {
            }
        }
    }

    private fun toggleAnalytics() {
        viewModelScope.launch {
            try {
                val enabled = !_uiState.value.analyticsEnabled
                _uiState.update { it.copy(analyticsEnabled = enabled) }
                sessionRepository.setAnalyticsEnabled(enabled)
            } catch (_: Exception) {
            }
        }
    }

    private fun saveName() {
        val id = profileId ?: return
        val trimmed = _uiState.value.nameDraft.trim()
        if (trimmed.isEmpty()) {
            _uiState.update { it.copy(message = "El nombre no puede estar vacío") }
            return
        }
        if (trimmed == _uiState.value.profileName) {
            _uiState.update { it.copy(showNameDialog = false) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(savingName = true, message = null) }
            when (val result = updateName(id, trimmed)) {
                is ApiResult.Success -> {
                    val refreshed = try {
                        sessionRepository.session.first().profile
                    } catch (_: Exception) {
                        null
                    }
                    _uiState.update {
                        it.copy(
                            showNameDialog = false,
                            savingName = false,
                            profileName = refreshed?.name ?: trimmed,
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(savingName = false, message = result.message) }
                is ApiResult.Loading -> _uiState.update { it.copy(savingName = true) }
            }
        }
    }
}
