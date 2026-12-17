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
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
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

@Composable
fun GenreScreen(
    onNavigate: (String) -> Unit,
    viewModel: GenreViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        typography = MiteveMobileTypography,
    ) {
        GenreContent(
            state = state,
            onIntent = viewModel::onIntent,
            onOpen = { onNavigate(detailRoute(it)) },
        )
    }
}

@Composable
private fun GenreContent(
    state: GenreUiState,
    onIntent: (GenreIntent) -> Unit,
    onOpen: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Text(text = "Género")
        Text(text = "Explora por género como en la web", style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 8.dp),
        ) {
            items(state.genres, key = { it.id }) { genre ->
                MiteveSelectChip(
                    selected = genre.id == state.selectedGenreId,
                    onClick = { onIntent(GenreIntent.Select(genre.id)) },
                ) {
                    Text(text = genre.name)
                }
            }
        }
        when {
            // Carga: skeleton con la misma rejilla que el contenido.
            state.isLoading -> {
                val skeletonModifier = Modifier.weight(1f)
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
            state.message != null && state.items.isEmpty() &&
                state.selectedGenreId != null -> MiteveError(
                message = state.message,
                onRetry = { onIntent(GenreIntent.Retry) },
            )
            state.selectedGenreId == null -> MiteveEmpty(message = "Elige un género")
            state.items.isEmpty() -> MiteveEmpty(message = "No hay contenido disponible para este género")
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    items(state.items, key = { it.id }) { item ->
                        Column {
                            ContentCard(
                                title = item.title,
                                artworkUrl = item.displayArtwork,
                                progress = 0f,
                                onClick = { onOpen(item.id) },
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(text = "${item.year}", style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
                                AssistChip(
                                    onClick = {},
                                    label = { Text(text = item.type.ifBlank { "Contenido" }) },
                                    modifier = Modifier.padding(start = 8.dp),
                                )
                            }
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
                            onClick = { onIntent(GenreIntent.Page(state.page - 1)) },
                            enabled = state.page > 0,
                        ) {
                            Text(text = "‹")
                        }
                        Text(
                            text = "${state.page + 1} / ${state.totalPages}",
                            modifier = Modifier.padding(horizontal = 12.dp),
                        )
                        Button(
                            onClick = { onIntent(GenreIntent.Page(state.page + 1)) },
                            enabled = state.page < state.totalPages - 1,
                        ) {
                            Text(text = "›")
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GenreContentPreview() {
    MiteveTheme {
        GenreContent(
            state = GenreUiState(isLoading = false),
            onIntent = {},
            onOpen = {},
        )
    }
}
