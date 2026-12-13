package app.miteve.presentation.feature.profiles

import app.miteve.domain.model.Profile

data class ProfilesUiState(
    val isLoading: Boolean = true,
    val profiles: List<Profile> = emptyList(),
    val newName: String = "",
    val showDialog: Boolean = false,
    val message: String? = null,
    /** Id del perfil seleccionado; la navegación TV observa este estado. */
    val selectedProfileId: String? = null,
)

sealed interface ProfilesIntent {
    data class Select(val profile: Profile) : ProfilesIntent

    data object OpenDialog : ProfilesIntent

    data object CloseDialog : ProfilesIntent

    data class NameChange(val value: String) : ProfilesIntent

    data object Create : ProfilesIntent

    data object Retry : ProfilesIntent
}
