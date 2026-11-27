package app.miteve.presentation.feature.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.FilterChip
import app.miteve.core.ui.components.MiteveEmpty
import app.miteve.core.ui.components.MiteveError
import app.miteve.core.ui.components.MiteveLoading
import app.miteve.core.ui.theme.MiteveDimens
import app.miteve.presentation.components.ContentCardTv
import app.miteve.presentation.navigation.detailRoute
import app.miteve.presentation.navigation.genreRoute
import app.miteve.presentation.navigation.playerRoute

@Composable
fun SearchTvScreen(
    onNavigate: (String) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    SearchTvContent(
        state = state,
        onIntent = viewModel::onIntent,
        onOpenDetail = { onNavigate(detailRoute(it)) },
        onOpenGenre = { onNavigate(genreRoute(it)) },
        onPlay = { onNavigate(playerRoute(it)) },
        focusRequester = focusRequester,
    )
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SearchTvContent(
    state: SearchUiState,
    onIntent: (SearchIntent) -> Unit,
    onOpenDetail: (String) -> Unit,
    onOpenGenre: (Long) -> Unit,
    onPlay: (String) -> Unit,
    focusRequester: FocusRequester,
) {
    val errorMessage = state.message
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                horizontal = MiteveDimens.OverscanHorizontalTv,
                vertical = MiteveDimens.OverscanVerticalTv,
            ),
    ) {
        OutlinedTextField(
            value = state.query,
            onValueChange = { onIntent(SearchIntent.QueryChange(it)) },
            label = { Text(text = "Buscar") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
        )
        if (state.genres.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(vertical = 12.dp),
            ) {
                items(state.genres, key = { it.id }) { genre ->
                    FilterChip(
                        selected = false,
                        onClick = { onOpenGenre(genre.id) },
                    ) {
                        Text(text = genre.name)
                    }
                }
            }
        }
        when {
            state.isLoading -> MiteveLoading()
            errorMessage != null && state.results.isEmpty() -> MiteveError(
                message = errorMessage,
                onRetry = { onIntent(SearchIntent.Retry) },
            )
            !state.hasSubmitted -> MiteveEmpty(message = "Escribe para buscar")
            state.results.isEmpty() -> MiteveEmpty(message = "Sin resultados")
            else -> LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(state.results, key = { it.id }) { item ->
                    ContentCardTv(
                        title = item.title,
                        artworkUrl = item.displayArtwork,
                        onClick = { onOpenDetail(item.id) },
                    )
                }
            }
        }
    }
}
