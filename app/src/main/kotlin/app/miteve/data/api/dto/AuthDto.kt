package app.miteve.data.api.dto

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
    val id: String = "",
    val name: String = "",
    val avatar: String? = null,
)

data class CreateProfileRequest(
    val name: String = "",
)
