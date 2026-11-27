package app.miteve.testing

import app.miteve.domain.model.Download
import app.miteve.domain.repository.DownloadRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeDownloadRepository : DownloadRepository {
    override fun observe(): Flow<List<Download>> = flowOf(emptyList())

    override suspend fun enqueueMovie(contentId: String, title: String, cover: String, remoteUrl: String) = Unit

    override suspend fun enqueueEpisode(
        contentId: String,
        title: String,
        cover: String,
        remoteUrl: String,
        season: Int,
        episode: Int,
        episodeTitle: String,
    ) = Unit

    override suspend fun remove(key: String) = Unit

    override suspend fun pause(key: String) = Unit

    override suspend fun resume(key: String) = Unit

    override suspend fun findLocal(contentId: String, season: Int, episode: Int): Download? = null
}
