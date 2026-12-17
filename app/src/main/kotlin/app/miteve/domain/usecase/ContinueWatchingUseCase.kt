package app.miteve.domain.usecase

import app.miteve.core.result.ApiResult
import app.miteve.domain.repository.ContentRepository
import javax.inject.Inject

/**
 * Continue-watching mirror of web `usePlayer.ts`: the VM counts seconds of
 * real playback and batches initial POST (30s) + periodic PUTs; these
 * use cases only execute the corresponding HTTP against the repo.
 */
class CreateContinueWatchingUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(
        profileId: Long,
        contentId: String,
        episodeId: String?,
        timeSeconds: Long,
    ): ApiResult<Long?> = repository.createContinueWatching(profileId, contentId, episodeId, timeSeconds)
}

class UpdateContinueWatchingTimeUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(id: Long, timeSeconds: Long): ApiResult<Unit> =
        repository.updateContinueWatchingTime(id, timeSeconds)
}
