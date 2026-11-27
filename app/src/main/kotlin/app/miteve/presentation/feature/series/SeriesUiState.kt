package app.miteve.presentation.feature.series

import app.miteve.domain.model.Container
import app.miteve.domain.model.Content

data class SeriesUiState(
    val isLoading: Boolean = true,
    val containers: List<Container> = emptyList(),
    val hero: Content? = null,
    val message: String? = null,
)

sealed interface SeriesIntent {
    data class Open(val id: String) : SeriesIntent

    data object Retry : SeriesIntent
}
