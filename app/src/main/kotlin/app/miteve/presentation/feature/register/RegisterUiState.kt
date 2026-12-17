package app.miteve.presentation.feature.register

data class RegisterUiState(
    val name: String = "",
    val lastName: String = "",
    val email: String = "",
    val password: String = "",
    val showPassword: Boolean = false,
    val agreed: Boolean = false,
    val isLoading: Boolean = false,
    val message: String? = null,
    val success: Boolean = false,
)

sealed interface RegisterIntent {
    data class NameChange(val value: String) : RegisterIntent

    data class LastNameChange(val value: String) : RegisterIntent

    data class EmailChange(val value: String) : RegisterIntent

    data class PasswordChange(val value: String) : RegisterIntent

    data object TogglePassword : RegisterIntent

    data object ToggleAgreed : RegisterIntent

    data object Submit : RegisterIntent
}
