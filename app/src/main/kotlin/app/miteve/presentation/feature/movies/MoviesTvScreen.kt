package app.miteve.presentation.feature.movies

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import app.miteve.core.ui.components.HeroSkeleton
import app.miteve.core.ui.components.MiteveEmptyTv
import app.miteve.core.ui.components.MiteveErrorTv
import app.miteve.core.ui.components.RowCardsSkeleton
import app.miteve.core.ui.components.SkeletonPulse
import app.miteve.core.ui.theme.TvDimens
import app.miteve.core.ui.theme.TvMiteveTheme
import app.miteve.presentation.components.ContentRowTv
import app.miteve.presentation.components.HeroSectionTv
import app.miteve.presentation.navigation.detailRoute
import app.miteve.presentation.navigation.playerRoute

@Composable
fun MoviesTvScreen(
    onNavigate: (String) -> Unit,
    viewModel: MoviesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    val heroFocus = remember { FocusRequester() }
    MoviesTvContent(
        state = state,
        onIntent = { intent ->
            if (intent is MoviesIntent.Open) {
                onNavigate(detailRoute(intent.id))
            } else {
                viewModel.onIntent(intent)
            }
        },
        onPlay = { onNavigate(playerRoute(it)) },
        onDetail = { onNavigate(detailRoute(it)) },
        focusRequester = focusRequester,
        heroFocus = heroFocus,
    )
    // Same as Home: the initial focus is requested by the hero (Reproducir); the root
    // is only a fallback when there is no featured.
    LaunchedEffect(state.hero?.id) {
        if (state.hero != null) {
            heroFocus.requestFocus()
        } else {
            focusRequester.requestFocus()
        }
    }
}

@Composable
private fun MoviesTvContent(
    state: MoviesUiState,
    onIntent: (MoviesIntent) -> Unit,
    onPlay: (String) -> Unit,
    onDetail: (String) -> Unit,
    focusRequester: FocusRequester,
    heroFocus: FocusRequester,
) {
    Crossfade(
        targetState = state.isLoading,
        animationSpec = tween(150),
        label = "skeleton-movies-tv",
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
                state.message != null && state.containers.isEmpty() -> MiteveErrorTv(
                    message = state.message,
                    onRetry = { onIntent(MoviesIntent.Retry) },
                    focusRequester = focusRequester,
                )
                state.containers.isEmpty() -> MiteveEmptyTv(message = "No hay películas por ahora")
                else -> LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .focusRequester(focusRequester),
                    // Same frame as Home: full-bleed hero, overscan inset per row.
                    contentPadding = PaddingValues(bottom = TvDimens.safeAreaVertical),
                ) {
                    state.hero?.let { hero ->
                        item(key = "hero") {
                            HeroSectionTv(
                                content = hero,
                                onPlay = { onPlay(hero.id) },
                                onDetail = { onDetail(hero.id) },
                                focusRequester = heroFocus,
                            )
                        }
                    }
                    items(state.containers, key = { it.id }) { container ->
                        ContentRowTv(
                            title = container.name,
                            items = container.items,
                            onItemClick = { onDetail(it) },
                            modifier = Modifier.padding(horizontal = TvDimens.safeAreaHorizontal)
                                .offset(y = -TvDimens.heroRowOverlap),
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, device = "id:tv_1080p")
@Composable
private fun MoviesTvContentPreview() {
    TvMiteveTheme {
        MoviesTvContent(
            state = MoviesUiState(isLoading = false),
            onIntent = {},
            onPlay = {},
            onDetail = {},
            focusRequester = remember { FocusRequester() },
            heroFocus = remember { FocusRequester() },
        )
    }
}
