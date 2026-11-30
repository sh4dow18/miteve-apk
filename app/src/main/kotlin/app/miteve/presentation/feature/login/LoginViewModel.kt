package app.miteve.presentation.feature.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.miteve.core.result.ApiResult
import app.miteve.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val login: LoginUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.EmailChange -> _uiState.update { it.copy(email = intent.value, message = null) }
            is LoginIntent.PasswordChange -> _uiState.update { it.copy(password = intent.value, message = null) }
            is LoginIntent.TogglePassword -> _uiState.update { it.copy(showPassword = !it.showPassword) }
            is LoginIntent.Submit -> submit()
            is LoginIntent.Guest -> _uiState.update { it.copy(success = true, isGuest = true) }
        }
    }

    private fun submit() {
        val state = _uiState.value
        if (state.email.isBlank() || state.password.isBlank()) {
            _uiState.update { it.copy(message = "Ingresa correo y contraseña") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, message = null) }
            when (val result = login(state.email, state.password)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, success = true) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, message = result.message) }
                is ApiResult.Loading -> _uiState.update { it.copy(isLoading = true) }
            }
        }
    }
}
