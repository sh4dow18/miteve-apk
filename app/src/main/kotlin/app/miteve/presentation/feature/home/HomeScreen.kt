package app.miteve.presentation.feature.home

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.components.MiteveEmpty
import app.miteve.core.ui.components.MiteveError
import app.miteve.core.ui.components.MiteveLoading
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.domain.model.Content
import app.miteve.presentation.components.ContentRow
import app.miteve.presentation.components.HeroSection
import app.miteve.presentation.navigation.continueWatchingRoute
import app.miteve.presentation.navigation.detailRoute
import app.miteve.presentation.navigation.playerRoute

@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeContent(
        state = state,
        onIntent = viewModel::onIntent,
        onOpenDetail = { onNavigate(detailRoute(it)) },
        onPlay = { onNavigate(playerRoute(it)) },
        onPlayContinue = { entry ->
            onNavigate(
                continueWatchingRoute(
                    entry.content.id,
                    entry.seasonNumber,
                    entry.episodeNumber,
                    entry.timeSeconds,
                ),
            )
        },
    )
}

@Composable
private fun HomeContent(
    state: HomeUiState,
    onIntent: (HomeIntent) -> Unit,
    onOpenDetail: (String) -> Unit = {},
    onPlay: (String) -> Unit = {},
    onPlayContinue: (app.miteve.domain.model.ContinueWatchingEntry) -> Unit = {},
) {
    when {
        state.isLoading -> MiteveLoading()
        state.message != null && state.recent.isEmpty() -> MiteveError(
            message = state.message,
            onRetry = { onIntent(HomeIntent.Retry) },
        )
        state.recent.isEmpty() && state.comingSoon.isEmpty() -> MiteveEmpty(
            message = "Nada para mostrar por ahora",
        )
        else -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
        ) {
            state.hero?.let { hero ->
                item(key = "hero") {
                    HeroSection(
                        content = hero,
                        onPlay = { onPlay(hero.id) },
                        onDetail = { onOpenDetail(hero.id) },
                    )
                }
            }
            if (state.continueWatching.isNotEmpty()) {
                item(key = "cw") {
                    val cwMap = state.continueWatching.associateBy { it.content.id }
                    ContentRow(
                        title = "Continúa viendo",
                        items = state.continueWatching.map {
                            it.content.copy(progress = it.progress)
                        },
                        onItemClick = { id ->
                            state.continueWatching.find { it.content.id == id }?.let(onPlayContinue)
                                ?: onOpenDetail(id)
                        },
                        timeLabelFor = { cwMap[it.id]?.timeLabel },
                    )
                }
            }
            if (state.recommendations.isNotEmpty()) {
                item(key = "rec") {
                    ContentRow(
                        title = "Recomendado para ti",
                        items = state.recommendations,
                        onItemClick = onOpenDetail,
                    )
                }
            }
            item(key = "recent") {
                ContentRow(
                    title = "Novedades",
                    items = state.recent,
                    onItemClick = onOpenDetail,
                )
            }
            item(key = "coming") {
                ContentRow(
                    title = "Próximamente",
                    items = state.comingSoon,
                    onItemClick = onOpenDetail,
                )
            }
            if (state.favorites.isNotEmpty()) {
                item(key = "fav") {
                    ContentRow(
                        title = "Favoritos",
                        items = state.favorites,
                        onItemClick = onOpenDetail,
                    )
                }
            }
            if (state.watchAgain.isNotEmpty()) {
                item(key = "again") {
                    ContentRow(
                        title = "Ver de nuevo",
                        items = state.watchAgain,
                        onItemClick = onOpenDetail,
                    )
                }
            }
            item(key = "trending") {
                ContentRow(
                    title = "Tendencias",
                    items = state.trending,
                    onItemClick = onOpenDetail,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeContentPreview() {
    MiteveTheme {
        HomeContent(
            state = HomeUiState(
                isLoading = false,
                recent = listOf(
                    Content(
                        id = "1",
                        title = "Preview title",
                        cover = "",
                        description = "Descripción de ejemplo",
                    ),
                ),
            ),
            onIntent = {},
        )
    }
}
