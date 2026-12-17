package app.miteve.presentation.feature.profiles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.miteve.core.result.ApiResult
import app.miteve.domain.model.Profile
import app.miteve.domain.usecase.CreateProfileUseCase
import app.miteve.domain.usecase.GetProfilesUseCase
import app.miteve.domain.usecase.SelectProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfilesViewModel @Inject constructor(
    private val getProfiles: GetProfilesUseCase,
    private val createProfile: CreateProfileUseCase,
    private val selectProfile: SelectProfileUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfilesUiState())
    val uiState: StateFlow<ProfilesUiState> = _uiState.asStateFlow()

    var onSelected: (() -> Unit)? = null

    init {
        load()
    }

    fun onIntent(intent: ProfilesIntent) {
        when (intent) {
            is ProfilesIntent.Select -> viewModelScope.launch {
                selectProfile(intent.profile)
                // Observable state: the TV screen navigates upon seeing it (the
                // callback alone is no longer enough if the write is delayed).
                _uiState.update { it.copy(selectedProfileId = intent.profile.id) }
                onSelected?.invoke()
            }
            is ProfilesIntent.OpenDialog -> _uiState.update { it.copy(showDialog = true) }
            is ProfilesIntent.CloseDialog -> _uiState.update { it.copy(showDialog = false, newName = "") }
            is ProfilesIntent.NameChange -> _uiState.update { it.copy(newName = intent.value) }
            is ProfilesIntent.Create -> create()
            is ProfilesIntent.Retry -> load()
        }
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, message = null) }
            when (val result = getProfiles()) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, profiles = result.data)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, message = result.message)
                }
                is ApiResult.Loading -> _uiState.update { it.copy(isLoading = true) }
            }
        }
    }

    private fun create() {
        val name = _uiState.value.newName.trim()
        if (name.length < 2) {
            _uiState.update { it.copy(message = "Mínimo 2 caracteres") }
            return
        }
        if (name.length > 50) {
            _uiState.update { it.copy(message = "Máximo 50 caracteres") }
            return
        }
        if (_uiState.value.profiles.size >= 5) {
            _uiState.update { it.copy(message = "Solo 5 perfiles por cuenta") }
            return
        }
        viewModelScope.launch {
            when (val result = createProfile(name)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(showDialog = false, newName = "") }
                    load()
                }
                is ApiResult.Error -> _uiState.update { it.copy(message = result.message) }
                is ApiResult.Loading -> Unit
            }
        }
    }
}
