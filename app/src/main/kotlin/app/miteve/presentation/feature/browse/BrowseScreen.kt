package app.miteve.presentation.feature.browse

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.components.MiteveError
import app.miteve.core.ui.components.MiteveLoading
import app.miteve.core.ui.components.MiteveStars
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.domain.model.TmdbTitle
import app.miteve.presentation.components.ContentRow
import coil.compose.AsyncImage

@Composable
fun BrowseScreen(
    onBack: () -> Unit,
    onOpenBrowse: (TmdbTitle) -> Unit,
    viewModel: BrowseViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    BrowseContent(
        state = state,
        onIntent = viewModel::onIntent,
        onBack = onBack,
        onOpenBrowse = onOpenBrowse,
    )
}

@Composable
private fun BrowseContent(
    state: BrowseUiState,
    onIntent: (BrowseIntent) -> Unit,
    onBack: () -> Unit,
    onOpenBrowse: (TmdbTitle) -> Unit,
) {
    when {
        state.isLoading -> MiteveLoading()
        state.detail == null -> MiteveError(
            message = state.error ?: "No se pudo cargar",
            onRetry = { onIntent(BrowseIntent.Retry) },
        )
        else -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                Column {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                    AsyncImage(
                        model = state.detail.backdrop.ifBlank { state.detail.poster },
                        contentDescription = state.detail.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                    )
                    Text(
                        text = state.detail.title,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(16.dp),
                    )
                    Text(
                        text = "★ ${state.detail.rating} • ${state.detail.year}",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    Text(
                        text = state.detail.overview.ifBlank { "Sin descripción" },
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp),
                    )
                    MiteveStars(rating = state.detail.rating, modifier = Modifier.padding(horizontal = 16.dp))
                    if (state.sent) {
                        Text(
                            text = "¡Solicitud enviada! Gracias.",
                            modifier = Modifier.padding(16.dp),
                        )
                    } else {
                        OutlinedTextField(
                            value = state.message,
                            onValueChange = { onIntent(BrowseIntent.Message(it.take(2000))) },
                            label = { Text(text = "¿Por qué lo quieres ver? (opcional)") },
                            minLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                        )
                        state.error?.let {
                            Text(text = it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(horizontal = 16.dp))
                        }
                        Button(
                            onClick = { onIntent(BrowseIntent.Submit) },
                            enabled = !state.sending,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                        ) {
                            Text(text = if (state.sending) "Enviando…" else "Solicitar contenido")
                        }
                    }
                    if (state.similarLoading) {
                        MiteveLoading()
                    } else if (state.similar.isNotEmpty()) {
                        ContentRow(
                            title = "Similares",
                            items = state.similar.map {
                                app.miteve.domain.model.Content(
                                    id = "tmdb:${if (it.movie) "movie" else "tv"}:${it.id}",
                                    title = it.title,
                                    cover = it.poster,
                                    year = it.year,
                                    rating = it.rating,
                                )
                            },
                            onItemClick = { id ->
                                val item = state.similar.find { "tmdb:${if (it.movie) "movie" else "tv"}:${it.id}" == id }
                                if (item != null) {
                                    onOpenBrowse(item)
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BrowseContentPreview() {
    MiteveTheme {
        BrowseContent(
            state = BrowseUiState(isLoading = false),
            onIntent = {},
            onBack = {},
            onOpenBrowse = {},
        )
    }
}
