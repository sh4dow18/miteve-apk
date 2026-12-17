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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import app.miteve.core.ui.components.MiteveSelectChip
import app.miteve.core.ui.components.PosterGridSkeleton
import app.miteve.core.ui.components.SkeletonPulse
import app.miteve.core.ui.theme.MiteveMobileTypography
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.presentation.components.ContentCard
import app.miteve.presentation.navigation.detailRoute

/**
 * Espejo táctil de SearchTvScreen: campo con debounce (VM), chips de género
 * que filtran IN-PLACE en una sola lista (sin navegar) y rejilla de
 * resultados/recomendaciones.
 */
@Composable
fun SearchScreen(
    onNavigate: (String) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        typography = MiteveMobileTypography,
    ) {
        SearchContent(
            state = state,
            onIntent = viewModel::onIntent,
            onOpenDetail = { onNavigate(detailRoute(it)) },
        )
    }
}

@Composable
private fun SearchContent(
    state: SearchUiState,
    onIntent: (SearchIntent) -> Unit,
    onOpenDetail: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Text(text = "Buscar", style = MaterialTheme.typography.titleLarge)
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
                    MiteveSelectChip(
                        selected = genre.id == state.selectedGenre?.id,
                        onClick = { onIntent(SearchIntent.SelectGenre(genre.id)) },
                    ) {
                        Text(text = genre.name)
                    }
                }
            }
        }
        Text(
            text = state.resultLabel,
            modifier = Modifier.padding(vertical = 8.dp),
        )
        // El VM no marca isLoading en la carga inicial (géneros + recomendaciones/
        // tendencias); sin datos aún y sin interacción se trata como carga.
        val initialLoading = !state.hasSubmitted && state.selectedGenre == null &&
            state.defaultItems.isEmpty() && state.results.isEmpty() && state.message == null
        when {
            // Carga: skeleton con la misma rejilla que los resultados.
            state.isLoading || initialLoading -> {
                val skeletonModifier = Modifier
                    .weight(1f)
                    .padding(top = 8.dp)
                SkeletonPulse {
                    PosterGridSkeleton(
                        columns = 2,
                        rows = 4,
                        cardHeight = 240.dp,
                        spacing = 12.dp,
                        modifier = skeletonModifier,
                    )
                }
            }
            state.message != null && state.selectedGenre != null && state.genreItems.isEmpty() -> MiteveError(
                message = state.message,
                onRetry = { onIntent(SearchIntent.Retry) },
            )
            state.message != null && state.selectedGenre == null &&
                state.results.isEmpty() && state.hasSubmitted -> MiteveError(
                message = state.message,
                onRetry = { onIntent(SearchIntent.Retry) },
            )
            // Género elegido: la rejilla muestra su lista; tocar el chip de
            // nuevo limpia y vuelve a recomendaciones/resultados.
            state.selectedGenre != null -> {
                if (state.genreItems.isEmpty()) {
                    MiteveEmpty(message = "No hay títulos en este género")
                } else {
                    GenreItemsGrid(
                        items = state.genreItems,
                        onOpenDetail = onOpenDetail,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            !state.hasSubmitted -> {
                if (state.defaultItems.isEmpty()) {
                    MiteveEmpty(message = "Escribe al menos 3 letras para buscar")
                } else {
                    Text(text = state.defaultTitle, modifier = Modifier.padding(vertical = 8.dp))
                    GenreItemsGrid(
                        items = state.defaultItems,
                        onOpenDetail = onOpenDetail,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            state.results.isEmpty() -> MiteveEmpty(message = "No encontramos resultados")
            else -> GenreItemsGrid(
                items = state.results,
                onOpenDetail = onOpenDetail,
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun GenreItemsGrid(
    items: List<app.miteve.domain.model.Content>,
    onOpenDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier,
    ) {
        items(items, key = { it.id }) { item ->
            ContentCard(
                title = "${item.title} • ${item.year}",
                artworkUrl = item.displayArtwork,
                progress = 0f,
                onClick = { onOpenDetail(item.id) },
            )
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
        )
    }
}
