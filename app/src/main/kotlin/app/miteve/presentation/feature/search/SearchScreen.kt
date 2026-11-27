package app.miteve.presentation.feature.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.components.MiteveEmpty
import app.miteve.core.ui.components.MiteveError
import app.miteve.core.ui.components.MiteveLoading
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.presentation.components.ContentCard
import app.miteve.presentation.navigation.detailRoute
import app.miteve.presentation.navigation.genreRoute

@Composable
fun SearchScreen(
    onNavigate: (String) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SearchContent(
        state = state,
        onIntent = viewModel::onIntent,
        onOpenDetail = { onNavigate(detailRoute(it)) },
        onOpenGenre = { onNavigate(genreRoute(it)) },
    )
}

@Composable
private fun SearchContent(
    state: SearchUiState,
    onIntent: (SearchIntent) -> Unit,
    onOpenDetail: (String) -> Unit,
    onOpenGenre: (Long) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Text(text = "Buscar")
        OutlinedTextField(
            value = state.query,
            onValueChange = { onIntent(SearchIntent.QueryChange(it)) },
            label = { Text(text = "Buscar película o serie") },
            singleLine = true,
            trailingIcon = {
                if (state.query.isNotBlank()) {
                    IconButton(onClick = { onIntent(SearchIntent.Clear) }) {
                        Icon(imageVector = Icons.Filled.Clear, contentDescription = "Limpiar")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        if (state.genres.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 8.dp),
            ) {
                items(state.genres, key = { it.id }) { genre ->
                    FilterChip(
                        selected = false,
                        onClick = { onOpenGenre(genre.id) },
                        label = { Text(text = genre.name) },
                    )
                }
            }
        }
        Text(
            text = state.resultLabel,
            modifier = Modifier.padding(vertical = 8.dp),
        )
        when {
            state.isLoading -> MiteveLoading()
            state.message != null && state.results.isEmpty() && state.hasSubmitted -> MiteveError(
                message = state.message,
                onRetry = { onIntent(SearchIntent.Retry) },
            )
            !state.hasSubmitted -> {
                if (state.defaultItems.isEmpty()) {
                    MiteveEmpty(message = "Escribe al menos 3 letras para buscar")
                } else {
                    Text(text = state.defaultTitle, modifier = Modifier.padding(vertical = 8.dp))
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        items(state.defaultItems, key = { it.id }) { item ->
                            ContentCard(
                                title = "${item.title} • ${item.year}",
                                artworkUrl = item.displayArtwork,
                                progress = 0f,
                                onClick = { onOpenDetail(item.id) },
                            )
                        }
                    }
                }
            }
            state.results.isEmpty() -> MiteveEmpty(message = "No encontramos resultados")
            else -> LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 8.dp),
            ) {
                items(state.results, key = { it.id }) { item ->
                    ContentCard(
                        title = "${item.title} • ${item.year}",
                        artworkUrl = item.displayArtwork,
                        progress = 0f,
                        onClick = { onOpenDetail(item.id) },
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchContentPreview() {
    MiteveTheme {
        SearchContent(
            state = SearchUiState(query = "dune"),
            onIntent = {},
            onOpenDetail = {},
            onOpenGenre = {},
        )
    }
}
