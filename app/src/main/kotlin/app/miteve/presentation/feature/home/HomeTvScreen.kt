package app.miteve.presentation.feature.home

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.miteve.core.ui.components.HeroSkeleton
import app.miteve.core.ui.components.MiteveEmptyTv
import app.miteve.core.ui.components.MiteveErrorTv
import app.miteve.core.ui.components.RowCardsSkeleton
import app.miteve.core.ui.components.SkeletonPulse
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.TvDimens
import app.miteve.core.ui.theme.TvMiteveTheme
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
    val heroFocus = remember { FocusRequester() }
    // When returning to Inicio (player/detail → back), refresh ONLY
    // continue-watching: the data was saved but the row stayed stale.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshContinueWatching()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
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
        heroFocus = heroFocus,
    )
    // The initial focus is requested by the hero (Reproducir). The root is only a fallback
    // when there is no hero (list without featured). Requesting it here —after the
    // hero's internal effect— makes the order deterministic and the root no longer steals
    // the focus.
    LaunchedEffect(state.hero?.id) {
        if (state.hero != null) {
            heroFocus.requestFocus()
        } else {
            focusRequester.requestFocus()
        }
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
    heroFocus: FocusRequester,
) {
    Crossfade(
        targetState = state.isLoading,
        animationSpec = tween(150),
        label = "skeleton-home-tv",
    ) { loading ->
        if (loading) {
            // Skeleton while loading; Crossfade reveals the content.
            SkeletonPulse {
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                ) {
                    HeroSkeleton(
                        backdropHeight = TvDimens.heroHeight,
                        showActions = true,
                    )
                    Spacer(Modifier.height(16.dp))
                    RowCardsSkeleton(
                        cardWidth = TvDimens.cardWidth,
                        cardHeight = 180.dp,
                        modifier = Modifier.padding(horizontal = TvDimens.safeAreaHorizontal),
                    )
                    Spacer(Modifier.height(TvDimens.rowSpacing))
                    RowCardsSkeleton(
                        cardWidth = TvDimens.cardWidth,
                        cardHeight = 180.dp,
                        modifier = Modifier.padding(horizontal = TvDimens.safeAreaHorizontal),
                    )
                    Spacer(Modifier.height(TvDimens.rowSpacing))
                    RowCardsSkeleton(
                        cardWidth = TvDimens.cardWidth,
                        cardHeight = 180.dp,
                        modifier = Modifier.padding(horizontal = TvDimens.safeAreaHorizontal),
                    )
                }
            }
        } else {
            when {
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
                        .focusRequester(focusRequester),
                    // No tvSafeArea: the hero must bleed to the top and to both
                    // edges of the content area. The overscan inset lives in each row.
                    contentPadding = PaddingValues(bottom = TvDimens.safeAreaVertical),
                ) {
                    state.hero?.let { hero ->
                        item(key = "hero") {
                            HeroSectionTv(
                                content = hero,
                                onPlay = { onPlay(hero.id) },
                                onDetail = { onOpenDetail(hero.id) },
                                focusRequester = heroFocus,
                            )
                        }
                    }
                    if (state.continueWatching.isNotEmpty()) {
                        item(key = "cw") {
                            val cwMap = remember(state.continueWatching) {
                                state.continueWatching.associateBy { it.content.id }
                            }
                            val cwItems = remember(state.continueWatching) {
                                state.continueWatching.map { it.content.copy(progress = it.progress) }
                            }
                            ContentRowTv(
                                title = "Continúa viendo",
                                items = cwItems,
                                onItemClick = { id ->
                                    val entry = state.continueWatching.find { it.content.id == id }
                                    if (entry != null) {
                                        onPlay(entry.content.id)
                                    } else {
                                        onOpenDetail(id)
                                    }
                                },
                                timeLabelFor = { cwMap[it.id]?.timeLabel },
                                episodeLabelFor = { cwMap[it.id]?.episodeLabel },
                                modifier = Modifier.padding(horizontal = TvDimens.safeAreaHorizontal).offset(y = -TvDimens.heroRowOverlap),
                            )
                        }
                    }
                    val topTen = state.trending.take(10)
                    if (topTen.isNotEmpty()) {
                        item(key = "topten") {
                            Column(
                                modifier = Modifier.padding(horizontal = TvDimens.safeAreaHorizontal).offset(y = -TvDimens.heroRowOverlap),
                            ) {
                                Text(
                                    text = "Tendencias",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = OnBackgroundDark,
                                    modifier = Modifier.padding(vertical = TvDimens.sectionTitleVertical),
                                )
                                LazyRow(
                                    // Initial scroll at index 0: focus enters through card #1.
                                    state = rememberLazyListState(),
                                    // Breathing room on both edges so the ring is not clipped.
                                    contentPadding = PaddingValues(
                                        start = TvDimens.cardSpacing,
                                        end = TvDimens.cardSpacing,
                                        top = TvDimens.focusRingPadding,
                                        bottom = TvDimens.focusRingPadding,
                                    ),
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
                    if (state.personalizedRecs && state.recommendations.isNotEmpty()) {
                        item(key = "rec") {
                            ContentRowTv(
                                title = "Recomendado para ti",
                                items = state.recommendations,
                                onItemClick = onOpenDetail,
                                modifier = Modifier.padding(horizontal = TvDimens.safeAreaHorizontal).offset(y = -TvDimens.heroRowOverlap),
                            )
                        }
                    }
                    item(key = "recent") {
                        ContentRowTv(
                            title = "Recien Agregados",
                            items = state.recent,
                            onItemClick = onOpenDetail,
                            modifier = Modifier.padding(horizontal = TvDimens.safeAreaHorizontal).offset(y = -TvDimens.heroRowOverlap),
                        )
                    }
                    item(key = "coming") {
                        ContentRowTv(
                            title = "Próximamente en Miteve",
                            items = state.comingSoon,
                            onItemClick = onOpenDetail,
                            modifier = Modifier.padding(horizontal = TvDimens.safeAreaHorizontal).offset(y = -TvDimens.heroRowOverlap),
                        )
                    }
                    if (state.favorites.isNotEmpty()) {
                        item(key = "fav") {
                            ContentRowTv(
                                title = "Mis favoritos",
                                items = state.favorites,
                                onItemClick = onOpenDetail,
                                modifier = Modifier.padding(horizontal = TvDimens.safeAreaHorizontal).offset(y = -TvDimens.heroRowOverlap),
                            )
                        }
                    }
                    if (state.watchAgain.isNotEmpty()) {
                        item(key = "again") {
                            ContentRowTv(
                                title = "Vuelve a ver",
                                items = state.watchAgain,
                                onItemClick = onOpenDetail,
                                modifier = Modifier.padding(horizontal = TvDimens.safeAreaHorizontal).offset(y = -TvDimens.heroRowOverlap),
                            )
                        }
                    }
                }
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
            heroFocus = remember { FocusRequester() },
        )
    }
}
