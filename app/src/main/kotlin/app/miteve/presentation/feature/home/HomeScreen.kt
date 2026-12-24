package app.miteve.presentation.feature.home

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.components.HeroSkeleton
import app.miteve.core.ui.components.MiteveEmpty
import app.miteve.core.ui.components.MiteveError
import app.miteve.core.ui.components.RowCardsSkeleton
import app.miteve.core.ui.components.SkeletonPulse
import app.miteve.core.ui.theme.MiteveDimens
import app.miteve.core.ui.theme.MiteveMobileTypography
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.domain.model.Content
import app.miteve.presentation.components.ContentRow
import app.miteve.presentation.components.HeroSection
import app.miteve.presentation.components.TopTenCard
import app.miteve.presentation.navigation.continueWatchingRoute
import app.miteve.presentation.navigation.detailRoute
import app.miteve.presentation.navigation.playerRoute

/** Overlap of the first row over the hero (TV: 64dp over 460dp). */
private val HeroRowOverlap = 32.dp

@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // When returning to Inicio (player/detail → back), refresh ONLY
    // continue-watching, mirror of HomeTvScreen.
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
    // Typography adoption scoped to Home (Phase 2): global MiteveTheme
    // still uses MiteveTypography until the other screens migrate.
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        typography = MiteveMobileTypography,
    ) {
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
}

@Composable
private fun HomeContent(
    state: HomeUiState,
    onIntent: (HomeIntent) -> Unit,
    onOpenDetail: (String) -> Unit = {},
    onPlay: (String) -> Unit = {},
    onPlayContinue: (app.miteve.domain.model.ContinueWatchingEntry) -> Unit = {},
) {
    Crossfade(
        targetState = state.isLoading,
        animationSpec = tween(150),
        label = "skeleton-home",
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
                        backdropHeight = 220.dp,
                        showActions = true,
                    )
                    Spacer(Modifier.height(16.dp))
                    RowCardsSkeleton(
                        cardWidth = MiteveDimens.CardWidthPhone,
                        cardHeight = 144.dp,
                        modifier = Modifier.padding(horizontal = MiteveDimens.ScreenPaddingPhone),
                    )
                    Spacer(Modifier.height(20.dp))
                    RowCardsSkeleton(
                        cardWidth = MiteveDimens.CardWidthPhone,
                        cardHeight = 144.dp,
                        modifier = Modifier.padding(horizontal = MiteveDimens.ScreenPaddingPhone),
                    )
                    Spacer(Modifier.height(20.dp))
                    RowCardsSkeleton(
                        cardWidth = MiteveDimens.CardWidthPhone,
                        cardHeight = 144.dp,
                        modifier = Modifier.padding(horizontal = MiteveDimens.ScreenPaddingPhone),
                    )
                }
            }
        } else {
            when {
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
                                // Cushion under the hero: the first row overlaps 32dp
                                // upward; with these 32dp the visible gap
                                // stays at 24dp like the rest of the rows.
                                modifier = Modifier.padding(bottom = 32.dp),
                            )
                        }
                    }
                    // The first visible row overlaps the hero (anti-overlap cushion).
                    val hasCw = state.continueWatching.isNotEmpty()
                    val topTen = state.trending.take(10)
                    if (hasCw) {
                        item(key = "cw") {
                            val cwMap = remember(state.continueWatching) {
                                state.continueWatching.associateBy { it.content.id }
                            }
                            val cwItems = remember(state.continueWatching) {
                                state.continueWatching.map {
                                    it.content.copy(progress = it.progress)
                                }
                            }
                            ContentRow(
                                title = "Continúa viendo",
                                items = cwItems,
                                onItemClick = { id ->
                                    state.continueWatching.find { it.content.id == id }?.let(onPlayContinue)
                                        ?: onOpenDetail(id)
                                },
                                timeLabelFor = { cwMap[it.id]?.timeLabel },
                                episodeLabelFor = { cwMap[it.id]?.episodeLabel },
                                modifier = Modifier.offset(y = -HeroRowOverlap),
                            )
                        }
                    }
                    if (topTen.isNotEmpty()) {
                        item(key = "topten") {
                            Column(
                                modifier = if (!hasCw) {
                                    Modifier.offset(y = -HeroRowOverlap)
                                } else {
                                    Modifier
                                },
                            ) {
                                Text(
                                    text = "Tendencias",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = OnBackgroundDark,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                )
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    itemsIndexed(topTen, key = { _, item -> item.id }) { index, item ->
                                        TopTenCard(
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
                            ContentRow(
                                title = "Recomendado para ti",
                                items = state.recommendations,
                                onItemClick = onOpenDetail,
                                modifier = if (!hasCw && topTen.isEmpty()) {
                                    Modifier.offset(y = -HeroRowOverlap)
                                } else {
                                    Modifier
                                },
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
                }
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
