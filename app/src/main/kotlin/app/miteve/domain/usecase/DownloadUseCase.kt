package app.miteve.domain.usecase

import app.miteve.core.result.ApiResult
import app.miteve.domain.model.DOWNLOAD_QUALITY_SD
import app.miteve.domain.model.Download
import app.miteve.domain.model.DownloadStorage
import app.miteve.domain.repository.DownloadRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveDownloadsUseCase @Inject constructor(
    private val repository: DownloadRepository,
) {
    operator fun invoke(): Flow<List<Download>> = repository.observe()
}

class EnqueueMovieDownloadUseCase @Inject constructor(
    private val repository: DownloadRepository,
) {
    suspend operator fun invoke(
        contentId: String,
        title: String,
        cover: String,
        remoteUrl: String = "",
        quality: String = DOWNLOAD_QUALITY_SD,
        description: String = "",
    ): ApiResult<Unit> =
        repository.enqueueMovie(contentId, title, cover, remoteUrl, quality, description)
}

class EnqueueEpisodeDownloadUseCase @Inject constructor(
    private val repository: DownloadRepository,
) {
    suspend operator fun invoke(
        contentId: String,
        title: String,
        cover: String,
        remoteUrl: String,
        season: Int,
        episode: Int,
        episodeTitle: String,
        quality: String = DOWNLOAD_QUALITY_SD,
        description: String = "",
    ): ApiResult<Unit> = repository.enqueueEpisode(contentId, title, cover, remoteUrl, season, episode, episodeTitle, quality, description)
}

class RemoveDownloadUseCase @Inject constructor(
    private val repository: DownloadRepository,
) {
    suspend operator fun invoke(key: String) = repository.remove(key)
}

class PauseDownloadUseCase @Inject constructor(
    private val repository: DownloadRepository,
) {
    suspend operator fun invoke(key: String) = repository.pause(key)
}

class ResumeDownloadUseCase @Inject constructor(
    private val repository: DownloadRepository,
) {
    suspend operator fun invoke(key: String) = repository.resume(key)
}

class FindLocalDownloadUseCase @Inject constructor(
    private val repository: DownloadRepository,
) {
    suspend operator fun invoke(contentId: String, season: Int = 0, episode: Int = 0): Download? =
        repository.findLocal(contentId, season, episode)
}

class GetDownloadStorageUseCase @Inject constructor(
    private val repository: DownloadRepository,
) {
    suspend operator fun invoke(): DownloadStorage = repository.storageInfo()
}

class SetDownloadQuotaUseCase @Inject constructor(
    private val repository: DownloadRepository,
) {
    suspend operator fun invoke(bytes: Long) = repository.setQuotaBytes(bytes)
}

class GetDownloadDiskBytesUseCase @Inject constructor(
    private val repository: DownloadRepository,
) {
    suspend operator fun invoke(key: String): Long = repository.downloadDiskBytes(key)
}
