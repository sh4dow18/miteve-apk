package app.miteve.presentation.feature.suggest

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import app.miteve.core.ui.components.RowCardsSkeleton
import app.miteve.core.ui.components.SkeletonPulse
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.MiteveDimens
import app.miteve.core.ui.theme.MiteveMobileTypography
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SearchFieldBackground
import app.miteve.domain.model.TmdbTitle
import app.miteve.presentation.components.ContentRow
import app.miteve.presentation.navigation.browseRoute

/**
 * Espejo táctil de SuggestTvScreen: título + tabs Películas/Series con
 * icono, buscador TMDB con debounce (VM) y sliders por género.
 */
@Composable
fun SuggestScreen(
    onNavigate: (String) -> Unit,
    viewModel: SuggestViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        typography = MiteveMobileTypography,
    ) {
        SuggestContent(
            state = state,
            onIntent = viewModel::onIntent,
            onBrowse = { title -> onNavigate(browseRoute(title.movie, title.id)) },
        )
    }
}

@Composable
private fun SuggestContent(
    state: SuggestUiState,
    onIntent: (SuggestIntent) -> Unit,
    onBrowse: (TmdbTitle) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp),
            ) {
                Text(
                    text = "Solicitar Contenido",
                    style = MaterialTheme.typography.titleLarge,
                    color = OnBackgroundDark,
                    modifier = Modifier.weight(1f),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiteveSelectChip(
                        selected = state.movie,
                        onClick = { onIntent(SuggestIntent.Type(true)) },
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Movie,
                            contentDescription = null,
                            tint = if (state.movie) OnBackgroundDark else Gray400,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Películas",
                            modifier = Modifier.padding(start = 6.dp),
                        )
                    }
                    MiteveSelectChip(
                        selected = !state.movie,
                        onClick = { onIntent(SuggestIntent.Type(false)) },
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tv,
                            contentDescription = null,
                            tint = if (!state.movie) OnBackgroundDark else Gray400,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Series",
                            modifier = Modifier.padding(start = 6.dp),
                        )
                    }
                }
            }
            Text(
                text = "Explora lo más popular por género. Toca para ver el detalle y solicitarlo.",
                style = MaterialTheme.typography.bodyMedium,
                color = Gray400,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp),
            )
        }
        item {
            OutlinedTextField(
                value = state.query,
                onValueChange = { onIntent(SuggestIntent.Query(it)) },
                label = { Text(text = "Buscar en TMDB") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SearchFieldBackground,
                    unfocusedContainerColor = SearchFieldBackground,
                    focusedBorderColor = AccentRed,
                    unfocusedBorderColor = AccentRed.copy(alpha = 0.6f),
                    focusedTextColor = OnBackgroundDark,
                    unfocusedTextColor = OnBackgroundDark,
                    cursorColor = OnBackgroundDark,
                    focusedLabelColor = Gray400,
                    unfocusedLabelColor = Gray400,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp),
            )
        }
        if (state.query.trim().length >= 3) {
            if (state.searching) {
                // Carga: skeleton de la fila "Resultados" con las cards de ContentRow.
                item {
                    SkeletonPulse {
                        RowCardsSkeleton(
                            modifier = Modifier.padding(
                                start = MiteveDimens.ScreenPaddingPhone,
                                end = MiteveDimens.ScreenPaddingPhone,
                                top = 20.dp,
                                bottom = 8.dp,
                            ),
                            titleWidth = 150.dp,
                            cardWidth = MiteveDimens.CardWidthPhone,
                            cardHeight = 144.dp,
                            spacing = 12.dp,
                        )
                    }
                }
            } else if (state.searchResults.isEmpty()) {
                item { MiteveEmpty(message = "Sin resultados en TMDB") }
            } else {
                // Un solo slider con los resultados, como en TV.
                item(key = "results") {
                    val byId =
                        state.searchResults.associateBy { "tmdb:${if (it.movie) "movie" else "tv"}:${it.id}" }
                    ContentRow(
                        title = "Resultados",
                        items = state.searchResults.map {
                            app.miteve.domain.model.Content(
                                id = "tmdb:${if (it.movie) "movie" else "tv"}:${it.id}",
                                title = it.title,
                                cover = it.poster,
                                year = it.year,
                                rating = it.rating,
                            )
                        },
                        onItemClick = { id ->
                            byId[id]?.let { onBrowse(it) }
                        },
                    )
                }
            }
        } else {
            if (state.rowsLoading) {
                // Carga: skeleton de sliders por género con las cards de ContentRow.
                item {
                    SkeletonPulse {
                        Column(
                            modifier = Modifier.padding(
                                start = MiteveDimens.ScreenPaddingPhone,
                                end = MiteveDimens.ScreenPaddingPhone,
                                top = 20.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(20.dp),
                        ) {
                            repeat(3) {
                                RowCardsSkeleton(
                                    titleWidth = 150.dp,
                                    cardWidth = MiteveDimens.CardWidthPhone,
                                    cardHeight = 144.dp,
                                    spacing = 12.dp,
                                )
                            }
                        }
                    }
                }
            } else if (state.rowsError != null && state.rows.isEmpty()) {
                item {
                    MiteveError(message = state.rowsError, onRetry = { onIntent(SuggestIntent.RetryRows) })
                }
            } else {
                items(state.rows, key = { it.genreId }) { row ->
                    ContentRow(
                        title = row.genreName,
                        items = row.items.map {
                            app.miteve.domain.model.Content(
                                id = "tmdb:${if (it.movie) "movie" else "tv"}:${it.id}",
                                title = it.title,
                                cover = it.poster,
                                year = it.year,
                                rating = it.rating,
                            )
                        },
                        onItemClick = { id ->
                            val item =
                                row.items.find { "tmdb:${if (it.movie) "movie" else "tv"}:${it.id}" == id }
                            if (item != null) {
                                onBrowse(item)
                            }
                        },
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SuggestContentPreview() {
    MiteveTheme {
        SuggestContent(state = SuggestUiState(), onIntent = {}, onBrowse = {})
    }
}
