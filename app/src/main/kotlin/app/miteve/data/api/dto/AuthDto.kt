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
     * The backend sends the id as a NUMBER (`{"id":10,…}`) or as a string.
     * JsonElement accepts it as-is; [stringId] normalizes it without touching
     * the domain (`Profile.id: String`).
     */
    val id: JsonElement? = null,
    val name: String = "",
    val avatar: String? = null,
    /** Web-mirror preferences (GET /profiles/{id}); null if the backend omits them. */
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
