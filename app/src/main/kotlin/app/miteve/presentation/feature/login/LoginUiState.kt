package app.miteve.presentation.feature.login

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val showPassword: Boolean = false,
    val isLoading: Boolean = false,
    val message: String? = null,
    val success: Boolean = false,
    val isGuest: Boolean = false,
)

sealed interface LoginIntent {
    data class EmailChange(val value: String) : LoginIntent

    data class PasswordChange(val value: String) : LoginIntent

    data object TogglePassword : LoginIntent

    data object Submit : LoginIntent

    data object Guest : LoginIntent
}
