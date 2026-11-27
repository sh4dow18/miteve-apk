package app.miteve.presentation.feature.movies

import app.miteve.domain.model.Container
import app.miteve.domain.model.Content

data class MoviesUiState(
    val isLoading: Boolean = true,
    val containers: List<Container> = emptyList(),
    val hero: Content? = null,
    val message: String? = null,
)

sealed interface MoviesIntent {
    data class Open(val id: String) : MoviesIntent

    data object Retry : MoviesIntent
}
