package app.miteve.presentation.feature.genre

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.FilterChip
import androidx.tv.material3.FilterChipDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.miteve.core.ui.components.MiteveEmptyTv
import app.miteve.core.ui.components.MiteveErrorTv
import app.miteve.core.ui.components.PosterGridSkeleton
import app.miteve.core.ui.components.SkeletonPulse
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SurfaceVariantDark
import app.miteve.core.ui.theme.TvDimens
import app.miteve.core.ui.tv.tvSafeArea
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
            .tvSafeArea(),
    ) {
        Text(text = "Género")
        Text(
            text = "Explora por género como en la web",
            style = MaterialTheme.typography.bodySmall,
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(vertical = 12.dp),
        ) {
            items(state.genres, key = { it.id }) { genre ->
                FilterChip(
                    selected = genre.id == selectedId,
                    onClick = { viewModel.onIntent(GenreIntent.Select(genre.id)) },
                    colors = FilterChipDefaults.colors(
                        selectedContainerColor = AccentRed,
                        selectedContentColor = OnBackgroundDark,
                        focusedSelectedContainerColor = AccentRed,
                        focusedSelectedContentColor = OnBackgroundDark,
                    ),
                ) {
                    Text(text = genre.name)
                }
            }
        }
        when {
            // Carga: skeleton con la misma rejilla TV que el contenido.
            state.isLoading -> {
                val skeletonModifier = Modifier.weight(1f)
                SkeletonPulse {
                    PosterGridSkeleton(
                        columns = 3,
                        rows = 4,
                        cardHeight = TvDimens.cardWidth * 1.5f,
                        spacing = TvDimens.cardSpacing,
                        modifier = skeletonModifier,
                    )
                }
            }
            errorMessage != null && state.items.isEmpty() &&
                selectedId != null -> MiteveErrorTv(
                message = errorMessage,
                onRetry = { viewModel.onIntent(GenreIntent.Retry) },
            )
            selectedId == null -> MiteveEmptyTv(message = "Elige un género")
            state.items.isEmpty() -> MiteveEmptyTv(message = "No hay contenido disponible para este género")
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    verticalArrangement = Arrangement.spacedBy(TvDimens.cardSpacing),
                    horizontalArrangement = Arrangement.spacedBy(TvDimens.cardSpacing),
                    modifier = Modifier.weight(1f),
                ) {
                    items(state.items, key = { it.id }) { item ->
                        Column {
                            ContentCardTv(
                                title = item.title,
                                artworkUrl = item.displayArtwork,
                                onClick = { onNavigate(detailRoute(item.id)) },
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${item.year}",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Box(
                                    modifier = Modifier
                                        .padding(start = 8.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(SurfaceVariantDark)
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Text(
                                        text = item.type.ifBlank { "Contenido" },
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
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
                            onClick = { viewModel.onIntent(GenreIntent.Page(state.page - 1)) },
                            enabled = state.page > 0,
                        ) {
                            Text(text = "‹")
                        }
                        Text(
                            text = "${state.page + 1} / ${state.totalPages}",
                            modifier = Modifier.padding(horizontal = 12.dp),
                        )
                        Button(
                            onClick = { viewModel.onIntent(GenreIntent.Page(state.page + 1)) },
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
