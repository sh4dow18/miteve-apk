package app.miteve.presentation.feature.suggest

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.FilterChip
import androidx.tv.material3.FilterChipDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.OutlinedButtonDefaults
import androidx.tv.material3.Text
import app.miteve.core.ui.components.MiteveEmptyTv
import app.miteve.core.ui.components.MiteveErrorTv
import app.miteve.core.ui.components.MiteveLoadingTv
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SearchFieldBackground
import app.miteve.core.ui.tv.tvSafeArea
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
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    SuggestTvContent(
        state = state,
        onIntent = viewModel::onIntent,
        onBrowse = { onNavigate(browseRoute(it.movie, it.id)) },
        focusRequester = focusRequester,
    )
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SuggestTvContent(
    state: SuggestUiState,
    onIntent: (SuggestIntent) -> Unit,
    onBrowse: (TmdbTitle) -> Unit,
    focusRequester: FocusRequester,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .tvSafeArea()
            .focusRequester(focusRequester),
    ) {
        item {
            Text(
                text = "Solicitar Contenido",
                style = MaterialTheme.typography.headlineSmall,
                color = OnBackgroundDark,
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val chipColors = FilterChipDefaults.colors(
                    selectedContainerColor = AccentRed,
                    selectedContentColor = OnBackgroundDark,
                    focusedSelectedContainerColor = AccentRed,
                    focusedSelectedContentColor = OnBackgroundDark,
                )
                FilterChip(
                    selected = state.movie,
                    onClick = { onIntent(SuggestIntent.Type(true)) },
                    colors = chipColors,
                ) {
                    Text(text = "Películas")
                }
                FilterChip(
                    selected = !state.movie,
                    onClick = { onIntent(SuggestIntent.Type(false)) },
                    colors = chipColors,
                ) {
                    Text(text = "Series")
                }
            }
        }
        item {
            SuggestField(
                value = state.query,
                onValueChange = { onIntent(SuggestIntent.Query(it)) },
                label = "Buscar en TMDB",
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .focusRequester(focusRequester),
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
            Text(
                text = "Sugerencia manual",
                style = MaterialTheme.typography.titleMedium,
                color = OnBackgroundDark,
                modifier = Modifier.padding(top = 16.dp),
            )
        }
        item {
            if (state.sent) {
                Text(
                    text = "¡Sugerencia enviada! Gracias.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = OnBackgroundDark,
                )
                OutlinedButton(
                    onClick = { onIntent(SuggestIntent.Reset) },
                    colors = OutlinedButtonDefaults.colors(
                        contentColor = OnBackgroundDark,
                        focusedContentColor = BackgroundDark,
                    ),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .heightIn(min = 52.dp),
                ) {
                    Text(
                        text = "Enviar otra",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            } else {
                SuggestField(
                    value = state.message,
                    onValueChange = { onIntent(SuggestIntent.Message(it.take(2000))) },
                    label = "¿Qué deseas ver?",
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth(),
                )
                state.error?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                Button(
                    onClick = { onIntent(SuggestIntent.Submit) },
                    colors = ButtonDefaults.colors(
                        containerColor = AccentRed,
                        contentColor = OnBackgroundDark,
                        focusedContainerColor = OnBackgroundDark,
                        focusedContentColor = BackgroundDark,
                    ),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .heightIn(min = 52.dp),
                ) {
                    Text(
                        text = "Enviar sugerencia",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
    }
}

/** Campo de texto estilo web TV: fondo #061534, borde rojo (foco incluido). */
@Composable
private fun SuggestField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    singleLine: Boolean,
    modifier: Modifier = Modifier,
) {
    androidx.compose.material3.OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { androidx.compose.material3.Text(text = label) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        shape = RoundedCornerShape(12.dp),
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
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
        modifier = modifier,
    )
}
