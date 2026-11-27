package app.miteve.presentation.feature.genre

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.FilterChip
import androidx.tv.material3.Text
import app.miteve.core.ui.components.MiteveEmpty
import app.miteve.core.ui.components.MiteveError
import app.miteve.core.ui.components.MiteveLoading
import app.miteve.core.ui.theme.MiteveDimens
import app.miteve.presentation.components.ContentCardTv
import app.miteve.presentation.navigation.detailRoute

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun GenreTvScreen(
    onNavigate: (String) -> Unit,
    viewModel: GenreViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val errorMessage = state.message
    val selectedId = state.selectedGenreId
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                horizontal = MiteveDimens.OverscanHorizontalTv,
                vertical = MiteveDimens.OverscanVerticalTv,
            ),
    ) {
        Text(text = "Género")
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(vertical = 12.dp),
        ) {
            items(state.genres, key = { it.id }) { genre ->
                FilterChip(
                    selected = genre.id == selectedId,
                    onClick = { viewModel.onIntent(GenreIntent.Select(genre.id)) },
                ) {
                    Text(text = genre.name)
                }
            }
        }
        when {
            state.isLoading -> MiteveLoading()
            errorMessage != null && state.items.isEmpty() &&
                selectedId != null -> MiteveError(
                message = errorMessage,
                onRetry = { viewModel.onIntent(GenreIntent.Retry) },
            )
            selectedId == null -> MiteveEmpty(message = "Elige un género")
            state.items.isEmpty() -> MiteveEmpty(message = "No hay contenido disponible para este género")
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    items(state.items, key = { it.id }) { item ->
                        Column {
                            ContentCardTv(
                                title = item.title,
                                artworkUrl = item.displayArtwork,
                                onClick = { onNavigate(detailRoute(item.id)) },
                            )
                            Text(text = "${item.year} • ${item.type.ifBlank { "Contenido" }}")
                        }
                    }
                }
                if (state.totalPages > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = { viewModel.onIntent(GenreIntent.Page(state.page - 1)) },
                        ) {
                            Text(text = "‹ ${state.page + 1}/${state.totalPages} ›")
                        }
                        Button(
                            onClick = { viewModel.onIntent(GenreIntent.Page(state.page + 1)) },
                            modifier = Modifier.padding(start = 12.dp),
                        ) {
                            Text(text = "Siguiente")
                        }
                    }
                }
            }
        }
    }
}
