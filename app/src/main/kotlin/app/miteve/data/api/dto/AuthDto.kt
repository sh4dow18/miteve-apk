package app.miteve.data.api.dto

import com.google.gson.JsonElement

data class LoginRequest(
    val email: String = "",
    val password: String = "",
)

data class RegisterRequest(
    val roleId: Long = 2,
    val name: String = "",
    val email: String = "",
    val password: String = "",
)

data class UserResponseDto(
    val id: Long = 0,
    val email: String = "",
    val profilesList: List<ProfileDto> = emptyList(),
)

data class ProfileDto(
    /**
     * El backend manda el id como NÚMERO (`{"id":10,…}`) o como string.
     * JsonElement lo acepta tal cual; [stringId] lo normaliza sin tocar el
     * dominio (`Profile.id: String`).
     */
    val id: JsonElement? = null,
    val name: String = "",
    val avatar: String? = null,
    /** Preferencias espejo web (GET /profiles/{id}); null si el backend no las manda. */
    val autoSkip: Boolean? = null,
    val lowQuality: Boolean? = null,
    val disableSubtitles: Boolean? = null,
    val adultProfile: Boolean? = null,
    val allowPersonalizedRecommendations: Boolean? = null,
) {
    val stringId: String
        get() = id?.takeUnless { it.isJsonNull }?.let {
            if (it.isJsonPrimitive) it.asString else null
        }.orEmpty()
}

data class CreateProfileRequest(
    val name: String = "",
)
