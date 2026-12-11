package app.miteve.presentation.feature.browse

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.miteve.core.ui.components.MiteveErrorTv
import app.miteve.core.ui.components.MiteveLoadingTv
import app.miteve.core.ui.components.MiteveStars
import app.miteve.core.ui.theme.TvDimens
import app.miteve.core.ui.tv.tvSafeArea
import app.miteve.domain.model.TmdbTitle
import app.miteve.presentation.components.ContentRowTv
import coil.compose.AsyncImage

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun BrowseTvScreen(
    onBack: () -> Unit,
    onOpenBrowse: (TmdbTitle) -> Unit,
    viewModel: BrowseViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val detail = state.detail
    val focusRequester = remember { FocusRequester() }
    BrowseTvContent(
        state = state,
        onIntent = viewModel::onIntent,
        onOpenBrowse = onOpenBrowse,
        focusRequester = focusRequester,
    )
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun BrowseTvContent(
    state: BrowseUiState,
    onIntent: (BrowseIntent) -> Unit,
    onOpenBrowse: (TmdbTitle) -> Unit,
    focusRequester: FocusRequester,
) {
    val detail = state.detail
    when {
        state.isLoading -> MiteveLoadingTv()
        detail == null -> MiteveErrorTv(
            message = state.error ?: "No se pudo cargar",
            onRetry = { onIntent(BrowseIntent.Retry) },
            focusRequester = focusRequester,
        )
        else -> LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .tvSafeArea()
                .focusRequester(focusRequester),
        ) {
            item {
                Column {
                    AsyncImage(
                        model = detail.backdrop.ifBlank { detail.poster },
                        contentDescription = detail.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(TvDimens.heroHeight),
                    )
                    Text(
                        text = detail.title,
                        style = MaterialTheme.typography.displaySmall,
                        modifier = Modifier.padding(vertical = TvDimens.sectionTitleVertical),
                    )
                    Text(text = "★ ${detail.rating} • ${detail.year}")
                    Text(
                        text = detail.overview.ifBlank { "Sin descripción" },
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                    MiteveStars(
                        rating = detail.rating,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                    if (state.sent) {
                        Text(text = "¡Solicitud enviada! Gracias.")
                    } else {
                        androidx.compose.material3.OutlinedTextField(
                            value = state.message,
                            onValueChange = { onIntent(BrowseIntent.Message(it.take(2000))) },
                            label = { androidx.compose.material3.Text(text = "¿Por qué lo quieres ver? (mín. 10)") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        state.error?.let {
                            Text(
                                text = it,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                        Button(
                            onClick = { onIntent(BrowseIntent.Submit) },
                            enabled = !state.sending,
                            modifier = Modifier.padding(top = 12.dp),
                        ) {
                            Text(text = if (state.sending) "Enviando…" else "Solicitar contenido")
                        }
                    }
                    if (state.similarLoading) {
                        MiteveLoadingTv()
                    } else if (state.similar.isNotEmpty()) {
                        ContentRowTv(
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
