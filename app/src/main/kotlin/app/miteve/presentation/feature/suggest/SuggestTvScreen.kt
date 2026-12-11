package app.miteve.presentation.feature.suggest

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.FilterChip
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import app.miteve.core.ui.components.MiteveEmptyTv
import app.miteve.core.ui.components.MiteveErrorTv
import app.miteve.core.ui.components.MiteveLoadingTv
import app.miteve.core.ui.theme.MiteveDimens
import app.miteve.domain.model.TmdbTitle
import app.miteve.presentation.components.ContentCardTv
import app.miteve.presentation.components.ContentRowTv
import app.miteve.presentation.navigation.browseRoute

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun SuggestTvScreen(
    onNavigate: (String) -> Unit,
    viewModel: SuggestViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SuggestTvContent(
        state = state,
        onIntent = viewModel::onIntent,
        onBrowse = { onNavigate(browseRoute(it.movie, it.id)) },
    )
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SuggestTvContent(
    state: SuggestUiState,
    onIntent: (SuggestIntent) -> Unit,
    onBrowse: (TmdbTitle) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                horizontal = MiteveDimens.OverscanHorizontalTv,
                vertical = MiteveDimens.OverscanVerticalTv,
            ),
    ) {
        item {
            Text(text = "Solicitar Contenido")
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(
                    selected = state.movie,
                    onClick = { onIntent(SuggestIntent.Type(true)) },
                ) {
                    Text(text = "Películas")
                }
                FilterChip(
                    selected = !state.movie,
                    onClick = { onIntent(SuggestIntent.Type(false)) },
                ) {
                    Text(text = "Series")
                }
            }
        }
        item {
            androidx.compose.material3.OutlinedTextField(
                value = state.query,
                onValueChange = { onIntent(SuggestIntent.Query(it)) },
                label = { androidx.compose.material3.Text(text = "Buscar en TMDB") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            )
        }
        if (state.query.trim().length >= 3) {
            if (state.searching) {
                item { MiteveLoadingTv() }
            } else if (state.searchResults.isEmpty()) {
                item { MiteveEmptyTv(message = "Sin resultados en TMDB") }
            } else {
                items(state.searchResults.chunked(3), key = { it.first().id }) { chunk ->
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        chunk.forEach { item ->
                            ContentCardTv(
                                title = item.title,
                                artworkUrl = item.poster,
                                onClick = { onBrowse(item) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        } else {
            if (state.rowsLoading) {
                item { MiteveLoadingTv() }
            } else if (state.rowsError != null && state.rows.isEmpty()) {
                item {
                    MiteveErrorTv(message = state.rowsError, onRetry = { onIntent(SuggestIntent.RetryRows) })
                }
            } else {
                items(state.rows, key = { it.genreId }) { row ->
                    ContentRowTv(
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
                            val item = row.items.find { "tmdb:${if (it.movie) "movie" else "tv"}:${it.id}" == id }
                            if (item != null) {
                                onBrowse(item)
                            }
                        },
                    )
                }
            }
        }
        item {
            Text(text = "Sugerencia manual", modifier = Modifier.padding(top = 16.dp))
        }
        item {
            if (state.sent) {
                Text(text = "¡Sugerencia enviada! Gracias.")
                OutlinedButton(onClick = { onIntent(SuggestIntent.Reset) }) {
                    Text(text = "Enviar otra")
                }
            } else {
                androidx.compose.material3.OutlinedTextField(
                    value = state.message,
                    onValueChange = { onIntent(SuggestIntent.Message(it.take(2000))) },
                    label = { androidx.compose.material3.Text(text = "¿Qué deseas ver?") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                state.error?.let { Text(text = it) }
                Button(
                    onClick = { onIntent(SuggestIntent.Submit) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                ) {
                    Text(text = "Enviar sugerencia")
                }
            }
        }
    }
}
