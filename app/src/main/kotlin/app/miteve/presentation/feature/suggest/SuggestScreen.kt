package app.miteve.presentation.feature.suggest

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.TextButton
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
import app.miteve.core.ui.components.MiteveLoading
import app.miteve.core.ui.components.MitevePrimaryButton
import app.miteve.core.ui.components.MiteveSelectChip
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.MiteveMobileTypography
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SearchFieldBackground
import app.miteve.domain.model.TmdbTitle
import app.miteve.presentation.components.ContentRow
import app.miteve.presentation.navigation.browseRoute

/**
 * Espejo táctil de SuggestTvScreen: título + tabs Películas/Series con
 * icono, buscador TMDB con debounce (VM), sliders por género y sugerencia
 * manual (la TV no la tiene).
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
                item { MiteveLoading() }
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
        item {
            Text(
                text = "Sugerencia manual",
                style = MaterialTheme.typography.titleLarge,
                color = OnBackgroundDark,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp),
            )
        }
        item {
            if (state.sent) {
                Text(
                    text = "¡Sugerencia enviada! Gracias.",
                    color = OnBackgroundDark,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
                )
                TextButton(
                    onClick = { onIntent(SuggestIntent.Reset) },
                    modifier = Modifier.padding(start = 8.dp, end = 16.dp),
                ) {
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
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp),
                )
                state.error?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp),
                    )
                }
                MitevePrimaryButton(
                    text = if (state.sending) "Enviando…" else "Enviar sugerencia",
                    onClick = { onIntent(SuggestIntent.Submit) },
                    enabled = !state.sending && state.message.trim().length >= 10,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp),
                )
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
