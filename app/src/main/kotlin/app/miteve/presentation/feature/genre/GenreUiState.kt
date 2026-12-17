package app.miteve.presentation.feature.genre

import app.miteve.domain.model.Content
import app.miteve.domain.model.Genre

data class GenreUiState(
    val isLoading: Boolean = true,
    val genres: List<Genre> = emptyList(),
    val selectedGenreId: Long? = null,
    val items: List<Content> = emptyList(),
    val page: Int = 0,
    val totalPages: Int = 1,
    val message: String? = null,
)

sealed interface GenreIntent {
    data class Select(val genreId: Long) : GenreIntent

    data class Page(val page: Int) : GenreIntent

    data object Retry : GenreIntent
}
