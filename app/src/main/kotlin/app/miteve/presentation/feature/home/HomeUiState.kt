package app.miteve.presentation.feature.home

import app.miteve.domain.model.Content

data class HomeUiState(
    val isLoading: Boolean = true,
    val items: List<Content> = emptyList(),
    val message: String? = null,
)

sealed interface HomeIntent {
    data class Open(val id: String) : HomeIntent

    data object Retry : HomeIntent
}
