package app.miteve.domain.usecase

import app.miteve.domain.model.SemVer
import app.miteve.domain.model.UpdateCheckResult
import app.miteve.domain.repository.UpdateRepository
import app.vercel.miteve.twa.BuildConfig
import javax.inject.Inject

class CheckUpdateUseCase @Inject constructor(
    private val repository: UpdateRepository,
) {
    suspend operator fun invoke(): UpdateCheckResult {
        val release = repository.latestRelease() ?: return UpdateCheckResult.Unknown
        val remoteVersion = SemVer.versionOrNull(release.tagName) ?: return UpdateCheckResult.UpToDate
        if (!SemVer.isNewer(release.tagName, BuildConfig.VERSION_NAME)) {
            return UpdateCheckResult.UpToDate
        }
        val apkUrl = release.apkUrl?.takeIf { it.isNotBlank() } ?: return UpdateCheckResult.UpToDate
        return UpdateCheckResult.UpdateAvailable(
            version = remoteVersion,
            notes = release.notes?.trim().orEmpty(),
            apkUrl = apkUrl,
        )
    }
}
