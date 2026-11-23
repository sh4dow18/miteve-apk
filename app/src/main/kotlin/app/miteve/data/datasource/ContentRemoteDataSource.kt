package app.miteve.data.datasource

import app.miteve.data.api.MiteveApi
import app.miteve.data.mapper.toDomain
import app.miteve.domain.model.Content
import javax.inject.Inject

class ContentRemoteDataSource @Inject constructor(
    private val api: MiteveApi,
) {
    suspend fun continueWatching(): List<Content> = api.continueWatching().map { it.toDomain() }

    suspend fun contentById(id: String): Content = api.contentById(id).toDomain()
}
