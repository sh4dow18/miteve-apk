package app.miteve.presentation.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.miteve.core.ui.components.MiteveEmptyTv
import app.miteve.core.ui.components.MiteveErrorTv
import app.miteve.core.ui.components.MiteveLoadingTv
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.TvDimens
import app.miteve.core.ui.theme.TvMiteveTheme
import app.miteve.core.ui.tv.tvSafeArea
import app.miteve.domain.model.Content
import app.miteve.presentation.components.ContentRowTv
import app.miteve.presentation.components.HeroSectionTv
import app.miteve.presentation.components.TopTenCardTv
import app.miteve.presentation.navigation.continueWatchingRoute
import app.miteve.presentation.navigation.detailRoute
import app.miteve.presentation.navigation.playerRoute
import androidx.tv.material3.ExperimentalTvMaterial3Api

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
        state.isLoading -> MiteveLoadingTv()
        state.message != null && state.recent.isEmpty() -> MiteveErrorTv(
            message = state.message,
            onRetry = { onIntent(HomeIntent.Retry) },
            focusRequester = focusRequester,
        )
        state.recent.isEmpty() && state.comingSoon.isEmpty() -> MiteveEmptyTv(
            message = "Nada para mostrar por ahora",
        )
        else -> LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .tvSafeArea()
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
                        modifier = Modifier.offset(y = -TvDimens.heroRowOverlap),
                    )
                }
            }
            val topTen = state.trending.take(10)
            if (topTen.isNotEmpty()) {
                item(key = "topten") {
                    Column(
                        modifier = Modifier.offset(y = -TvDimens.heroRowOverlap),
                    ) {
                        Text(
                            text = "Top 10",
                            style = MaterialTheme.typography.headlineSmall,
                            color = OnBackgroundDark,
                            modifier = Modifier.padding(vertical = TvDimens.sectionTitleVertical),
                        )
                        LazyRow(
                            contentPadding = PaddingValues(end = TvDimens.cardSpacing),
                            horizontalArrangement = Arrangement.spacedBy(TvDimens.cardSpacing),
                        ) {
                            items(
                                count = topTen.size,
                                key = { index -> topTen[index].id },
                            ) { index ->
                                val item = topTen[index]
                                TopTenCardTv(
                                    rank = index + 1,
                                    title = item.title,
                                    artworkUrl = item.displayArtwork,
                                    onClick = { onOpenDetail(item.id) },
                                )
                            }
                        }
                    }
                }
            }
            if (state.recommendations.isNotEmpty()) {
                item(key = "rec") {
                    ContentRowTv(
                        title = "Recomendado para ti",
                        items = state.recommendations,
                        onItemClick = onOpenDetail,
                        modifier = Modifier.offset(y = -TvDimens.heroRowOverlap),
                    )
                }
            }
            item(key = "recent") {
                ContentRowTv(
                    title = "Novedades",
                    items = state.recent,
                    onItemClick = onOpenDetail,
                    modifier = Modifier.offset(y = -TvDimens.heroRowOverlap),
                )
            }
            item(key = "coming") {
                ContentRowTv(
                    title = "Próximamente",
                    items = state.comingSoon,
                    onItemClick = onOpenDetail,
                    modifier = Modifier.offset(y = -TvDimens.heroRowOverlap),
                )
            }
            if (state.favorites.isNotEmpty()) {
                item(key = "fav") {
                    ContentRowTv(
                        title = "Favoritos",
                        items = state.favorites,
                        onItemClick = onOpenDetail,
                        modifier = Modifier.offset(y = -TvDimens.heroRowOverlap),
                    )
                }
            }
            if (state.watchAgain.isNotEmpty()) {
                item(key = "again") {
                    ContentRowTv(
                        title = "Ver de nuevo",
                        items = state.watchAgain,
                        onItemClick = onOpenDetail,
                        modifier = Modifier.offset(y = -TvDimens.heroRowOverlap),
                    )
                }
            }
            item(key = "trending") {
                ContentRowTv(
                    title = "Tendencias",
                    items = state.trending,
                    onItemClick = onOpenDetail,
                    modifier = Modifier.offset(y = -TvDimens.heroRowOverlap),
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
