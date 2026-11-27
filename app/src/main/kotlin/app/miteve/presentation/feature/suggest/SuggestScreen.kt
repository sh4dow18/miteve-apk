package app.miteve.presentation.feature.suggest

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import app.miteve.domain.model.TmdbTitle
import app.miteve.presentation.components.ContentCard
import app.miteve.presentation.components.ContentRow
import app.miteve.presentation.navigation.browseRoute

@Composable
fun SuggestScreen(
    onNavigate: (String) -> Unit,
    viewModel: SuggestViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SuggestContent(
        state = state,
        onIntent = viewModel::onIntent,
        onBrowse = { title -> onNavigate(browseRoute(title.movie, title.id)) },
    )
}

@Composable
private fun SuggestContent(
    state: SuggestUiState,
    onIntent: (SuggestIntent) -> Unit,
    onBrowse: (TmdbTitle) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        item {
            Text(text = "Solicitar Contenido", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Explora lo más popular por género. Toca para ver el detalle y solicitarlo.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 12.dp),
            ) {
                FilterChip(
                    selected = state.movie,
                    onClick = { onIntent(SuggestIntent.Type(true)) },
                    label = { Text(text = "Películas") },
                )
                FilterChip(
                    selected = !state.movie,
                    onClick = { onIntent(SuggestIntent.Type(false)) },
                    label = { Text(text = "Series") },
                )
            }
        }
        item {
            OutlinedTextField(
                value = state.query,
                onValueChange = { onIntent(SuggestIntent.Query(it)) },
                label = { Text(text = "Buscar en TMDB") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
            )
        }
        if (state.query.trim().length >= 3) {
            if (state.searching) {
                item { MiteveLoading() }
            } else if (state.searchResults.isEmpty()) {
                item { MiteveEmpty(message = "Sin resultados en TMDB") }
            } else {
                item {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(600.dp)
                            .padding(top = 8.dp),
                    ) {
                        items(state.searchResults, key = { it.id }) { item ->
                            ContentCard(
                                title = "${item.title} • ★${item.rating}",
                                artworkUrl = item.poster,
                                progress = 0f,
                                onClick = { onBrowse(item) },
                            )
                        }
                    }
                }
            }
        } else {
            if (state.rowsLoading) {
                item { MiteveLoading() }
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
            Text(text = "Sugerencia manual", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 16.dp))
        }
        item {
            if (state.sent) {
                Text(text = "¡Sugerencia enviada! Gracias.", modifier = Modifier.padding(top = 8.dp))
                TextButton(onClick = { onIntent(SuggestIntent.Reset) }) {
                    Text(text = "Enviar otra")
                }
            } else {
                OutlinedTextField(
                    value = state.message,
                    onValueChange = { onIntent(SuggestIntent.Message(it.take(2000))) },
                    label = { Text(text = "Ej: Me gustaría ver Dune Parte 2...") },
                    minLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                )
                state.error?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error)
                }
                Button(
                    onClick = { onIntent(SuggestIntent.Submit) },
                    enabled = !state.sending && state.message.trim().length >= 10,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                ) {
                    Text(text = if (state.sending) "Enviando…" else "Enviar sugerencia")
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
