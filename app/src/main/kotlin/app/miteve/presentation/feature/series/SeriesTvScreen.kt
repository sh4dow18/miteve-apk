package app.miteve.presentation.feature.series

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import app.miteve.core.ui.components.MiteveEmpty
import app.miteve.core.ui.components.MiteveError
import app.miteve.core.ui.components.MiteveLoading
import app.miteve.core.ui.theme.MiteveDimens
import app.miteve.core.ui.theme.TvMiteveTheme
import app.miteve.presentation.components.ContentRowTv
import app.miteve.presentation.components.HeroSectionTv
import app.miteve.presentation.navigation.detailRoute
import app.miteve.presentation.navigation.playerRoute

@Composable
fun SeriesTvScreen(
    onNavigate: (String) -> Unit,
    viewModel: SeriesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    SeriesTvContent(
        state = state,
        onIntent = viewModel::onIntent,
        onOpenDetail = { onNavigate(detailRoute(it)) },
        onPlay = { onNavigate(playerRoute(it)) },
        focusRequester = focusRequester,
    )
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}

@Composable
private fun SeriesTvContent(
    state: SeriesUiState,
    onIntent: (SeriesIntent) -> Unit,
    onOpenDetail: (String) -> Unit,
    onPlay: (String) -> Unit,
    focusRequester: FocusRequester,
) {
    when {
        state.isLoading -> MiteveLoading()
        state.message != null && state.containers.isEmpty() -> MiteveError(
            message = state.message,
            onRetry = { onIntent(SeriesIntent.Retry) },
        )
        state.containers.isEmpty() -> MiteveEmpty(message = "No hay series por ahora")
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
            items(state.containers, key = { it.id }) { container ->
                ContentRowTv(
                    title = container.name,
                    items = container.items,
                    onItemClick = onOpenDetail,
                )
            }
        }
    }
}

@Preview(showBackground = true, device = "id:tv_1080p")
@Composable
private fun SeriesTvContentPreview() {
    TvMiteveTheme {
        SeriesTvContent(
            state = SeriesUiState(isLoading = false),
            onIntent = {},
            onOpenDetail = {},
            onPlay = {},
            focusRequester = remember { FocusRequester() },
        )
    }
}
