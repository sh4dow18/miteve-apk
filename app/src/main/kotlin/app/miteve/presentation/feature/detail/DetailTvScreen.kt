package app.miteve.presentation.feature.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.FilterChip
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.miteve.core.ui.components.MiteveError
import app.miteve.core.ui.components.MiteveLoading
import app.miteve.core.ui.theme.MiteveDimens
import app.miteve.core.ui.theme.TvMiteveTheme
import app.miteve.domain.model.Content
import app.miteve.presentation.components.ContentRowTv
import app.miteve.presentation.navigation.detailRoute
import app.miteve.presentation.navigation.playerRoute
import coil.compose.AsyncImage

@Composable
fun DetailTvScreen(
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    DetailTvContent(
        state = state,
        onIntent = { intent ->
            when (intent) {
                is DetailIntent.Play -> {
                    if (intent.season != null && intent.episode != null) {
                        onNavigate(playerRoute(intent.id, intent.season, intent.episode))
                    } else {
                        val content = state.content
                        val season = state.currentSeason
                        val firstEp = season?.episodes?.firstOrNull()
                        if (content != null && content.type != "movie" && season != null && firstEp != null) {
                            onNavigate(playerRoute(content.id, season.seasonNumber, firstEp.episodeNumber))
                        } else {
                            onNavigate(playerRoute(intent.id))
                        }
                    }
                }
                is DetailIntent.OpenDetail -> onNavigate(detailRoute(intent.id))
                else -> viewModel.onIntent(intent)
            }
        },
        onBack = onBack,
        focusRequester = focusRequester,
    )
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun DetailTvContent(
    state: DetailUiState,
    onIntent: (DetailIntent) -> Unit,
    onBack: () -> Unit,
    focusRequester: FocusRequester,
) {
    when {
        state.isLoading -> MiteveLoading()
        state.content == null -> MiteveError(
            message = state.message ?: "No se pudo cargar",
            onRetry = { onIntent(DetailIntent.Retry) },
        )
        else -> LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = MiteveDimens.OverscanHorizontalTv,
                    vertical = MiteveDimens.OverscanVerticalTv,
                )
                .focusRequester(focusRequester),
        ) {
            if (state.message != null) {
                item(key = "message") {
                    Text(
                        text = state.message,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
            }
            item(key = "header") {
                Column {
                    Text(
                        text = state.content.title,
                        style = MaterialTheme.typography.displaySmall,
                    )
                    Text(
                        text = "★ ${state.content.rating}  +${state.content.age}  ${state.content.year}",
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                    state.content.tagline?.takeIf { it.isNotBlank() }?.let {
                        Text(text = "\"$it\"")
                    }
                    Text(
                        text = state.content.description,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                    Row {
                        Button(
                            onClick = { onIntent(DetailIntent.Play(state.content.id)) },
                            modifier = Modifier.padding(end = 12.dp, top = 8.dp, bottom = 8.dp),
                        ) {
                            Text(text = if (state.content.comingSoon) "Próximamente" else "Reproducir")
                        }
                        Button(
                            onClick = { onIntent(DetailIntent.ToggleFavorite) },
                            modifier = Modifier.padding(vertical = 8.dp),
                        ) {
                            Text(text = if (state.isFavorite) "★ Favorito" else "☆ Favorito")
                        }
                        if (state.continueWatchingId != null) {
                            Button(
                                onClick = { onIntent(DetailIntent.RemoveContinueWatching) },
                                modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp),
                            ) {
                                Text(text = if (state.removingCw) "Quitando…" else "Quitar de Continuar viendo")
                            }
                        }
                    }
                }
            }
            if (state.seasons.isNotEmpty()) {
                item(key = "seasons-title") {
                    Text(
                        text = "Episodios",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                }
                item(key = "selector") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(bottom = 12.dp),
                    ) {
                        items(state.seasons, key = { it.id }) { season ->
                            FilterChip(
                                selected = season.seasonNumber == state.currentSeason?.seasonNumber,
                                onClick = { onIntent(DetailIntent.SelectSeason(season.seasonNumber)) },
                            ) {
                                Text(text = "T${season.seasonNumber}")
                            }
                        }
                    }
                }
                val episodes = state.currentSeason?.episodes.orEmpty()
                items(episodes, key = { it.id }) { episode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                    ) {
                        AsyncImage(
                            model = episode.cover,
                            contentDescription = episode.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.width(180.dp),
                        )
                        Column(
                            modifier = Modifier.padding(start = 12.dp),
                        ) {
                            Text(text = "${episode.episodeNumber}. ${episode.title}")
                            Text(text = episode.description.ifBlank { "Sin descripción" })
                            Button(
                                onClick = {
                                    onIntent(
                                        DetailIntent.Play(
                                            state.content?.id.orEmpty(),
                                            state.currentSeason?.seasonNumber,
                                            episode.episodeNumber,
                                        ),
                                    )
                                },
                                modifier = Modifier.padding(top = 8.dp),
                            ) {
                                Text(text = "Ver E${episode.episodeNumber}")
                            }
                        }
                    }
                }
            }
            if (state.similar.isNotEmpty()) {
                item(key = "similar") {
                    ContentRowTv(
                        title = "También te podría gustar",
                        items = state.similar,
                        onItemClick = { onIntent(DetailIntent.OpenDetail(it)) },
                    )
                }
            }
            item(key = "comments-title") {
                Text(text = "Comentarios (${state.comments.size})")
            }
            items(state.comments, key = { it.id }) { comment ->
                Column(
                    modifier = Modifier.padding(vertical = 8.dp),
                ) {
                    Text(text = comment.profileName)
                    Text(text = "★ ${comment.rating}/10")
                    Text(text = comment.message)
                }
            }
            item(key = "comment-input") {
                Column {
                    Text(text = "Tu valoración: ${state.commentRating}/10")
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 8.dp),
                    ) {
                        Button(
                            onClick = {
                                onIntent(
                                    DetailIntent.CommentRate(
                                        (state.commentRating - 1).coerceIn(0, 10),
                                    ),
                                )
                            },
                        ) {
                            Text(text = "−")
                        }
                        Button(
                            onClick = {
                                onIntent(
                                    DetailIntent.CommentRate(
                                        (state.commentRating + 1).coerceIn(0, 10),
                                    ),
                                )
                            },
                        ) {
                            Text(text = "+")
                        }
                    }
                    androidx.compose.material3.OutlinedTextField(
                        value = state.commentDraft,
                        onValueChange = { onIntent(DetailIntent.CommentChange(it)) },
                        label = { androidx.compose.material3.Text(text = "Escribe un comentario") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = { onIntent(DetailIntent.SendComment) },
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        Text(text = "Enviar")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, device = "id:tv_1080p")
@Composable
private fun DetailTvContentPreview() {
    TvMiteveTheme {
        DetailTvContent(
            state = DetailUiState(
                isLoading = false,
                content = Content(id = "1", title = "Preview"),
            ),
            onIntent = {},
            onBack = {},
            focusRequester = remember { FocusRequester() },
        )
    }
}
