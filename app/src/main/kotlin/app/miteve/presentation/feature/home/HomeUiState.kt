package app.miteve.presentation.feature.home

import app.miteve.domain.model.Content
import app.miteve.domain.model.ContinueWatchingEntry

data class HomeUiState(
    val isLoading: Boolean = true,
    val items: List<Content> = emptyList(),
    val recent: List<Content> = emptyList(),
    val comingSoon: List<Content> = emptyList(),
    val trending: List<Content> = emptyList(),
    val hero: Content? = null,
    val continueWatching: List<ContinueWatchingEntry> = emptyList(),
    val recommendations: List<Content> = emptyList(),
    val favorites: List<Content> = emptyList(),
    val watchAgain: List<Content> = emptyList(),
    val message: String? = null,
    /** Pref personalizedRecs: oculta "Recomendado para ti" en Home TV. */
    val personalizedRecs: Boolean = true,
)

sealed interface HomeIntent {
    data class Open(val id: String) : HomeIntent

    data object Retry : HomeIntent
}
