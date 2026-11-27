package app.miteve.presentation.feature.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.components.MiteveError
import app.miteve.core.ui.components.MiteveLoading
import app.miteve.core.ui.components.MiteveStars
import app.miteve.core.ui.components.MiteveStarsInput
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.domain.model.Content
import app.miteve.presentation.components.ContentRow
import app.miteve.presentation.navigation.detailRoute
import app.miteve.presentation.navigation.playerRoute
import coil.compose.AsyncImage

@Composable
fun DetailScreen(
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    DetailContent(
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
    )
}

@Composable
private fun DetailContent(
    state: DetailUiState,
    onIntent: (DetailIntent) -> Unit,
    onBack: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.message, state.content) {
        val msg = state.message
        if (msg != null && state.content != null) {
            snackbarHostState.showSnackbar(msg)
        }
    }
    when {
        state.isLoading -> MiteveLoading()
        state.content == null -> MiteveError(
            message = state.message ?: "No se pudo cargar",
            onRetry = { onIntent(DetailIntent.Retry) },
        )
        else -> Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
            ) {
            item(key = "header") {
                DetailHeader(
                    content = state.content,
                    isFavorite = state.isFavorite,
                    downloads = state.downloads,
                    continueWatchingId = state.continueWatchingId,
                    removingCw = state.removingCw,
                    onPlay = { onIntent(DetailIntent.Play(state.content.id)) },
                    onToggleFavorite = { onIntent(DetailIntent.ToggleFavorite) },
                    onDownloadMovie = { onIntent(DetailIntent.DownloadMovie) },
                    onPauseDownload = { onIntent(DetailIntent.PauseDownload(it)) },
                    onResumeDownload = { onIntent(DetailIntent.ResumeDownload(it)) },
                    onRemoveDownload = { onIntent(DetailIntent.RemoveDownload(it)) },
                    onRemoveContinueWatching = { onIntent(DetailIntent.RemoveContinueWatching) },
                    onBack = onBack,
                )
            }
            if (state.seasons.isNotEmpty()) {
                item(key = "seasons-title") {
                    Text(
                        text = "Episodios",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(16.dp),
                    )
                }
                item(key = "seasons-selector") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 16.dp),
                    ) {
                        items(state.seasons, key = { it.id }) { season ->
                            FilterChip(
                                selected = season.seasonNumber == state.currentSeason?.seasonNumber,
                                onClick = { onIntent(DetailIntent.SelectSeason(season.seasonNumber)) },
                                label = { Text(text = "T${season.seasonNumber}") },
                            )
                        }
                    }
                }
                item(key = "bulk") {
                    if (!state.content.comingSoon) {
                        BulkDownloadRow(
                            seasonNumber = state.currentSeason?.seasonNumber ?: 0,
                            maxEpisode = state.currentSeason?.episodes?.maxOfOrNull { it.episodeNumber } ?: 0,
                            onSeason = { onIntent(DetailIntent.DownloadSeason) },
                            onRange = { from, to -> onIntent(DetailIntent.DownloadRange(from, to)) },
                        )
                    }
                }
                val episodes = state.currentSeason?.episodes.orEmpty()
                items(episodes, key = { it.id }) { episode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    ) {
                        AsyncImage(
                            model = episode.cover,
                            contentDescription = episode.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(120.dp)
                                .heightIn(min = 68.dp),
                        )
                        Column(
                            modifier = Modifier.padding(start = 12.dp),
                        ) {
                            Text(
                                text = "${episode.episodeNumber}. ${episode.title}",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = episode.description.ifBlank { "Sin descripción" },
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Row {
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
                                    modifier = Modifier.padding(top = 8.dp, end = 8.dp),
                                ) {
                                    Text(text = "Ver E${episode.episodeNumber}")
                                }
                                val epKey = app.miteve.data.db.buildDownloadKey(
                                    state.content?.id.orEmpty(),
                                    state.currentSeason?.seasonNumber,
                                    episode.episodeNumber,
                                )
                                val dl = state.downloads.find { it.key == epKey }
                                app.miteve.presentation.components.DownloadButton(
                                    state = dl?.state ?: "IDLE",
                                    progress = dl?.progress ?: 0,
                                    onDownload = {
                                        onIntent(
                                            DetailIntent.DownloadEpisode(
                                                state.currentSeason?.seasonNumber ?: 0,
                                                episode.episodeNumber,
                                            ),
                                        )
                                    },
                                    onRemove = { dl?.let { onIntent(DetailIntent.RemoveDownload(it.key)) } },
                                    onPause = { dl?.let { onIntent(DetailIntent.PauseDownload(it.key)) } },
                                    onResume = { dl?.let { onIntent(DetailIntent.ResumeDownload(it.key)) } },
                                    compact = true,
                                    modifier = Modifier.padding(top = 8.dp),
                                )
                            }
                        }
                    }
                }
            }
            if (state.similar.isNotEmpty()) {
                item(key = "similar") {
                    ContentRow(
                        title = "También te podría gustar",
                        items = state.similar,
                        onItemClick = { onIntent(DetailIntent.OpenDetail(it)) },
                    )
                }
            }
            item(key = "comments-title") {
                Text(
                    text = "Comentarios (${state.comments.size})",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(16.dp),
                )
            }
            items(state.comments, key = { it.id }) { comment ->
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(text = comment.profileName, style = MaterialTheme.typography.titleSmall)
                    MiteveStars(rating = comment.rating.toFloat(), showValue = false)
                    Text(text = comment.message, style = MaterialTheme.typography.bodyMedium)
                }
            }
            item(key = "comment-input") {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Tu valoración",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    MiteveStarsInput(
                        value = state.commentRating,
                        onValueChange = { onIntent(DetailIntent.CommentRate(it)) },
                    )
                    Row {
                        OutlinedTextField(
                            value = state.commentDraft,
                            onValueChange = { onIntent(DetailIntent.CommentChange(it)) },
                            label = { Text(text = "Escribe un comentario") },
                            modifier = Modifier.weight(1f),
                        )
                        Button(
                            onClick = { onIntent(DetailIntent.SendComment) },
                            enabled = state.commentDraft.trim().length >= 2 && state.commentRating in 1..10,
                            modifier = Modifier.padding(start = 8.dp),
                        ) {
                            Text(text = "Enviar")
                        }
                    }
                }
            }
        }
        SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
            )
        }
    }
}

@Composable
private fun DetailHeader(
    content: Content,
    isFavorite: Boolean,
    downloads: List<app.miteve.domain.model.Download>,
    continueWatchingId: Long?,
    removingCw: Boolean,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDownloadMovie: () -> Unit,
    onPauseDownload: (String) -> Unit,
    onResumeDownload: (String) -> Unit,
    onRemoveDownload: (String) -> Unit,
    onRemoveContinueWatching: () -> Unit,
    onBack: () -> Unit,
) {
    Column {
        IconButton(onClick = onBack) {
            Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Volver")
        }
        AsyncImage(
            model = content.background.ifBlank { content.displayArtwork },
            contentDescription = content.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = content.title,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(16.dp),
        )
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
        ) {
            MiteveStars(rating = content.rating)
            AssistChip(
                onClick = {},
                label = { Text(text = "+${content.age}") },
                modifier = Modifier.padding(start = 8.dp),
            )
            Text(
                text = "${content.year}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        content.tagline?.takeIf { it.isNotBlank() }?.let {
            Text(
                text = "\"$it\"",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }
        Text(
            text = content.description,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
        if (content.genres.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                items(content.genres, key = { it.id }) { genre ->
                    AssistChip(
                        onClick = {},
                        label = { Text(text = genre.name) },
                    )
                }
            }
        }
        if (!content.note.isNullOrBlank() && !content.comingSoon) {
            Text(
                text = "Nota de Miteve: ${content.note}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
        Row(
            modifier = Modifier.padding(16.dp),
        ) {
            Button(
                onClick = onPlay,
                enabled = !content.comingSoon,
                modifier = Modifier.padding(end = 8.dp),
            ) {
                Text(text = if (content.comingSoon) "Próximamente" else "Reproducir")
            }
            OutlinedButton(
                onClick = onToggleFavorite,
                modifier = Modifier.padding(end = 8.dp),
            ) {
                Text(text = if (isFavorite) "★ Favorito" else "☆ Favorito")
            }
            if (!content.comingSoon) {
                val movieKey = app.miteve.data.db.buildDownloadKey(content.id)
                val dl = downloads.find { it.key == movieKey }
                app.miteve.presentation.components.DownloadButton(
                    state = dl?.state ?: "IDLE",
                    progress = dl?.progress ?: 0,
                    onDownload = onDownloadMovie,
                    onRemove = { dl?.let { onRemoveDownload(it.key) } },
                    onPause = { dl?.let { onPauseDownload(it.key) } },
                    onResume = { dl?.let { onResumeDownload(it.key) } },
                )
            }
        }
        if (continueWatchingId != null) {
            OutlinedButton(
                onClick = onRemoveContinueWatching,
                enabled = !removingCw,
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                Text(text = if (removingCw) "Quitando…" else "Quitar de Continuar viendo")
            }
        }
    }
}

@Composable
private fun BulkDownloadRow(
    seasonNumber: Int,
    maxEpisode: Int,
    onSeason: () -> Unit,
    onRange: (Int, Int) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }
    var from by remember(seasonNumber) { mutableStateOf("1") }
    var to by remember(maxEpisode) { mutableStateOf("$maxEpisode") }
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        OutlinedButton(
            onClick = onSeason,
            modifier = Modifier.padding(end = 8.dp),
        ) {
            Text(text = "Descargar T$seasonNumber")
        }
        OutlinedButton(
            onClick = { showDialog = true },
        ) {
            Text(text = "Rango ej. 1-10")
        }
    }
    if (showDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(text = "Descargar rango T$seasonNumber") },
            text = {
                Column {
                    OutlinedTextField(
                        value = from,
                        onValueChange = { from = it.filter(Char::isDigit).take(3) },
                        label = { Text(text = "Desde") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = to,
                        onValueChange = { to = it.filter(Char::isDigit).take(3) },
                        label = { Text(text = "Hasta") },
                        singleLine = true,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    Text(
                        text = "Si algún capítulo falta, se descargarán los demás.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val f = from.toIntOrNull() ?: 1
                        val t = to.toIntOrNull() ?: maxEpisode
                        showDialog = false
                        onRange(f, t)
                    },
                ) {
                    Text(text = "Descargar")
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showDialog = false }) {
                    Text(text = "Cancelar")
                }
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailContentPreview() {
    MiteveTheme {
        DetailContent(
            state = DetailUiState(
                isLoading = false,
                content = Content(id = "1", title = "Preview", description = "Desc"),
            ),
            onIntent = {},
            onBack = {},
        )
    }
}
