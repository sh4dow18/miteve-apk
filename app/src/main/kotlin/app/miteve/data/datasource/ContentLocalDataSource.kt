package app.miteve.data.datasource

import app.miteve.data.db.ContentDao
import app.miteve.data.mapper.toDomain
import app.miteve.data.mapper.toEntity
import app.miteve.domain.model.Content
import javax.inject.Inject

class ContentLocalDataSource @Inject constructor(
    private val dao: ContentDao,
) {
    suspend fun cachedContinueWatching(): List<Content> =
        dao.cachedContinueWatching().map { it.toDomain() }

    suspend fun saveAll(items: List<Content>) {
        dao.saveAll(items.map { it.toEntity() })
    }

    suspend fun cachedById(id: String): Content? = dao.cachedById(id)?.toDomain()
}
