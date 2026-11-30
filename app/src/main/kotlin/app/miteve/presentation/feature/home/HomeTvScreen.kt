package app.miteve.presentation.feature.home

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.components.MiteveEmpty
import app.miteve.core.ui.components.MiteveError
import app.miteve.core.ui.components.MiteveLoading
import app.miteve.core.ui.theme.MiteveDimens
import app.miteve.core.ui.theme.TvMiteveTheme
import app.miteve.domain.model.Content
import app.miteve.presentation.components.ContentRowTv
import app.miteve.presentation.components.HeroSectionTv
import app.miteve.presentation.navigation.continueWatchingRoute
import app.miteve.presentation.navigation.detailRoute
import app.miteve.presentation.navigation.playerRoute
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text

@Composable
fun HomeTvScreen(
    onNavigate: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    HomeTvContent(
        state = state,
        onIntent = viewModel::onIntent,
        onOpenDetail = { onNavigate(detailRoute(it)) },
        onPlay = { id ->
            val entry = state.continueWatching.find { it.content.id == id }
            if (entry != null) {
                onNavigate(
                    continueWatchingRoute(
                        entry.content.id,
                        entry.seasonNumber,
                        entry.episodeNumber,
                        entry.timeSeconds,
                    ),
                )
            } else {
                onNavigate(playerRoute(id))
            }
        },
        focusRequester = focusRequester,
    )
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun HomeTvContent(
    state: HomeUiState,
    onIntent: (HomeIntent) -> Unit,
    onOpenDetail: (String) -> Unit,
    onPlay: (String) -> Unit,
    focusRequester: FocusRequester,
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
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = MiteveDimens.OverscanHorizontalTv,
                    vertical = MiteveDimens.OverscanVerticalTv,
                )
                .focusRequester(focusRequester),
        ) {
            state.hero?.let { hero ->
                item(key = "hero") {
                    HeroSectionTv(
                        content = hero,
                        onPlay = { onPlay(hero.id) },
                        onDetail = { onOpenDetail(hero.id) },
                    )
                }
            }
            if (state.continueWatching.isNotEmpty()) {
                item(key = "cw") {
                    val cwMap = state.continueWatching.associateBy { it.content.id }
                    ContentRowTv(
                        title = "Continúa viendo",
                        items = state.continueWatching.map { it.content.copy(progress = it.progress) },
                        onItemClick = { id ->
                            val entry = state.continueWatching.find { it.content.id == id }
                            if (entry != null) {
                                onPlay(entry.content.id)
                            } else {
                                onOpenDetail(id)
                            }
                        },
                        timeLabelFor = { cwMap[it.id]?.timeLabel },
                    )
                }
            }
            if (state.recommendations.isNotEmpty()) {
                item(key = "rec") {
                    ContentRowTv(
                        title = "Recomendado para ti",
                        items = state.recommendations,
                        onItemClick = onOpenDetail,
                    )
                }
            }
            item(key = "recent") {
                ContentRowTv(
                    title = "Novedades",
                    items = state.recent,
                    onItemClick = onOpenDetail,
                )
            }
            item(key = "coming") {
                ContentRowTv(
                    title = "Próximamente",
                    items = state.comingSoon,
                    onItemClick = onOpenDetail,
                )
            }
            if (state.favorites.isNotEmpty()) {
                item(key = "fav") {
                    ContentRowTv(
                        title = "Favoritos",
                        items = state.favorites,
                        onItemClick = onOpenDetail,
                    )
                }
            }
            if (state.watchAgain.isNotEmpty()) {
                item(key = "again") {
                    ContentRowTv(
                        title = "Ver de nuevo",
                        items = state.watchAgain,
                        onItemClick = onOpenDetail,
                    )
                }
            }
            item(key = "trending") {
                ContentRowTv(
                    title = "Tendencias",
                    items = state.trending,
                    onItemClick = onOpenDetail,
                )
            }
            item(key = "debug") {
                Text(
                    text = "TV • D-pad: flechas + Enter",
                    modifier = Modifier.padding(top = 16.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true, device = "id:tv_1080p")
@Composable
private fun HomeTvScreenPreview() {
    TvMiteveTheme {
        HomeTvContent(
            state = HomeUiState(
                isLoading = false,
                recent = listOf(Content(id = "1", title = "Preview title")),
            ),
            onIntent = {},
            onOpenDetail = {},
            onPlay = {},
            focusRequester = remember { FocusRequester() },
        )
    }
}
