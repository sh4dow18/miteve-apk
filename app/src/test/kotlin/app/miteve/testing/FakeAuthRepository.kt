package app.miteve.testing

import app.miteve.core.result.ApiResult
import app.miteve.domain.model.Profile
import app.miteve.domain.model.ProfilePrefs
import app.miteve.domain.repository.AuthRepository

class FakeAuthRepository(
    var profiles: List<Profile> = listOf(Profile(id = "p1", name = "Casa")),
    var fail: Boolean = false,
) : AuthRepository {
    override suspend fun login(email: String, password: String): ApiResult<Unit> =
        if (fail || email.isBlank()) ApiResult.Error("Credenciales incorrectas") else ApiResult.Success(Unit)

    override suspend fun register(name: String, email: String, password: String): ApiResult<Unit> =
        if (fail) ApiResult.Error("error") else ApiResult.Success(Unit)

    override suspend fun profiles(): ApiResult<List<Profile>> =
        if (fail) ApiResult.Error("error") else ApiResult.Success(profiles)

    override suspend fun createProfile(name: String): ApiResult<Profile> =
        if (name.length < 2) ApiResult.Error("Mínimo 2 caracteres") else ApiResult.Success(Profile(id = "p2", name = name))

    override suspend fun selectProfile(profile: Profile) = Unit

    override suspend fun logout() = Unit

    var lastRename: Pair<Long, String>? = null

    override suspend fun updateProfile(id: Long, name: String): ApiResult<Unit> {
        lastRename = id to name
        return if (fail || name.isBlank()) ApiResult.Error("error") else ApiResult.Success(Unit)
    }

    var serverPrefs: ProfilePrefs? = null
    var lastPush: Pair<String, ProfilePrefs>? = null

    override suspend fun serverProfilePrefs(profileId: String): ApiResult<ProfilePrefs> =
        if (fail) ApiResult.Error("error") else ApiResult.Success(serverPrefs ?: ProfilePrefs())

    override suspend fun pushProfilePrefs(profileId: String, prefs: ProfilePrefs): ApiResult<Unit> {
        lastPush = profileId to prefs
        return if (fail) ApiResult.Error("error") else ApiResult.Success(Unit)
    }
}
