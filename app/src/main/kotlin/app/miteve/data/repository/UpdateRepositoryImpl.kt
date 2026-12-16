package app.miteve.data.repository

import app.miteve.data.api.GitHubApi
import app.miteve.domain.model.ReleaseInfo
import app.miteve.domain.repository.UpdateRepository
import javax.inject.Inject

class UpdateRepositoryImpl @Inject constructor(
    private val api: GitHubApi,
) : UpdateRepository {
    override suspend fun latestRelease(): ReleaseInfo? = try {
        val response = api.latestRelease()
        val body = response.body()
        if (!response.isSuccessful || body == null) {
            null
        } else {
            ReleaseInfo(
                tagName = body.tagName.orEmpty(),
                notes = body.notes,
                apkUrl = body.assets.orEmpty()
                    .firstOrNull { it.name?.endsWith(".apk", ignoreCase = true) == true }
                    ?.downloadUrl,
            )
        }
    } catch (_: Exception) {
        null
    }
}
