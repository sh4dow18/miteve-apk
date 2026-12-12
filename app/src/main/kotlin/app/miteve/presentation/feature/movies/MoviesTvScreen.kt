package app.miteve.presentation.feature.movies

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.LazyColumn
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
import app.miteve.core.ui.components.MiteveEmptyTv
import app.miteve.core.ui.components.MiteveErrorTv
import app.miteve.core.ui.components.MiteveLoadingTv
import app.miteve.core.ui.theme.TvDimens
import app.miteve.core.ui.theme.TvMiteveTheme
import app.miteve.core.ui.tv.tvSafeArea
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
    )
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}

@Composable
private fun MoviesTvContent(
    state: MoviesUiState,
    onIntent: (MoviesIntent) -> Unit,
    onPlay: (String) -> Unit,
    onDetail: (String) -> Unit,
    focusRequester: FocusRequester,
) {
    when {
        state.isLoading -> MiteveLoadingTv()
        state.message != null && state.containers.isEmpty() -> MiteveErrorTv(
            message = state.message,
            onRetry = { onIntent(MoviesIntent.Retry) },
            focusRequester = focusRequester,
        )
        state.containers.isEmpty() -> MiteveEmptyTv(message = "No hay películas por ahora")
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
                        onDetail = { onDetail(hero.id) },
                    )
                }
            }
            items(state.containers, key = { it.id }) { container ->
                ContentRowTv(
                    title = container.name,
                    items = container.items,
                    onItemClick = { onDetail(it) },
                    modifier = Modifier.offset(y = -TvDimens.heroRowOverlap),
                )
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
        )
    }
}
