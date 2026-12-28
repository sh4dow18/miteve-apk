package app.miteve.presentation.feature.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.miteve.core.result.ApiResult
import app.miteve.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val register: RegisterUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onIntent(intent: RegisterIntent) {
        when (intent) {
            is RegisterIntent.NameChange -> _uiState.update { it.copy(name = intent.value) }
            is RegisterIntent.LastNameChange -> _uiState.update { it.copy(lastName = intent.value) }
            is RegisterIntent.EmailChange -> _uiState.update { it.copy(email = intent.value) }
            is RegisterIntent.PasswordChange -> _uiState.update { it.copy(password = intent.value) }
            is RegisterIntent.TogglePassword -> _uiState.update { it.copy(showPassword = !it.showPassword) }
            is RegisterIntent.ToggleAgreed -> _uiState.update { it.copy(agreed = !it.agreed) }
            is RegisterIntent.Submit -> submit()
        }
    }

    private fun submit() {
        val s = _uiState.value
        val fullName = "${s.name.trim()} ${s.lastName.trim()}".trim()
        if (fullName.isBlank() || s.email.isBlank() || s.password.length < 8) {
            _uiState.update { it.copy(message = "Completa nombre, correo y clave de 8+") }
            return
        }
        if (!EMAIL_REGEX.matches(s.email.trim())) {
            _uiState.update { it.copy(message = "Ingresa un correo válido") }
            return
        }
        if (!s.agreed) {
            _uiState.update { it.copy(message = "Acepta los términos") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, message = null) }
            when (val r = register(fullName, s.email, s.password)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, success = true) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, message = r.message) }
                is ApiResult.Loading -> _uiState.update { it.copy(isLoading = true) }
            }
        }
    }

    private companion object {
        val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+\$")
    }
}
