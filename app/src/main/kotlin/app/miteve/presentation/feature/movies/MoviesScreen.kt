package app.miteve.presentation.feature.movies

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.components.MiteveEmpty
import app.miteve.core.ui.components.MiteveError
import app.miteve.core.ui.components.MiteveLoading
import app.miteve.core.ui.theme.MiteveMobileTypography
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.presentation.components.ContentRow
import app.miteve.presentation.components.HeroSectionMobile
import app.miteve.presentation.navigation.detailRoute
import app.miteve.presentation.navigation.playerRoute

@Composable
fun MoviesScreen(
    onNavigate: (String) -> Unit,
    viewModel: MoviesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        typography = MiteveMobileTypography,
    ) {
        MoviesContent(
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
        )
    }
}

@Composable
private fun MoviesContent(
    state: MoviesUiState,
    onIntent: (MoviesIntent) -> Unit,
    onPlay: (String) -> Unit,
    onDetail: (String) -> Unit,
) {
    when {
        state.isLoading -> MiteveLoading()
        state.message != null && state.containers.isEmpty() -> MiteveError(
            message = state.message,
            onRetry = { onIntent(MoviesIntent.Retry) },
        )
        state.containers.isEmpty() -> MiteveEmpty(message = "No hay películas por ahora")
        else -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
        ) {
            state.hero?.let { hero ->
                item(key = "hero") {
                    HeroSectionMobile(
                        content = hero,
                        onPlay = { onPlay(hero.id) },
                        onDetail = { onDetail(hero.id) },
                    )
                }
            }
            items(state.containers, key = { it.id }) { container ->
                ContentRow(
                    title = container.name,
                    items = container.items,
                    onItemClick = { onDetail(it) },
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MoviesContentPreview() {
    MiteveTheme {
        MoviesContent(
            state = MoviesUiState(isLoading = false),
            onIntent = {},
            onPlay = {},
            onDetail = {},
        )
    }
}
