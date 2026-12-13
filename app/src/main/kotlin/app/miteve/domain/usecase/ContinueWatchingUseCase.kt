package app.miteve.domain.usecase

import app.miteve.core.result.ApiResult
import app.miteve.domain.repository.ContentRepository
import javax.inject.Inject

/**
 * Continue-watching espejo de `usePlayer.ts` web: el VM cuenta segundos de
 * reproducción real y condensa POST inicial (30s) + PUT periódicos; estos
 * casos solo ejecutan el HTTP correspondiente contra el repo.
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
