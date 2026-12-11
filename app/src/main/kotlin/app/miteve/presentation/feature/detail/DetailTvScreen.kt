package app.miteve.presentation.feature.detail

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.FilterChip
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import app.miteve.core.ui.components.MiteveErrorTv
import app.miteve.core.ui.components.MiteveLoadingTv
import app.miteve.core.ui.components.MiteveStars
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SurfaceVariantDark
import app.miteve.core.ui.theme.TvDimens
import app.miteve.core.ui.theme.TvMiteveTheme
import app.miteve.core.ui.tv.tvSafeArea
import app.miteve.data.db.buildDownloadKey
import app.miteve.domain.model.Content
import app.miteve.domain.model.Download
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
                        if (content != null) {
                            onNavigate(playRouteForDetail(content, state.continueWatchingEntry, state.currentSeason))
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
        state.isLoading -> MiteveLoadingTv()
        state.content == null -> MiteveErrorTv(
            message = state.message ?: "No se pudo cargar",
            onRetry = { onIntent(DetailIntent.Retry) },
            focusRequester = focusRequester,
        )
        else -> LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .tvSafeArea()
                .focusRequester(focusRequester),
        ) {
            if (state.message != null) {
                item(key = "message") {
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
            }
            item(key = "header") {
                DetailTvHeader(
                    content = state.content,
                    isFavorite = state.isFavorite,
                    downloads = state.downloads,
                    continueWatchingId = state.continueWatchingId,
                    removingCw = state.removingCw,
                    playLabel = state.playLabel,
                    onPlay = { onIntent(DetailIntent.Play(state.content.id)) },
                    onToggleFavorite = { onIntent(DetailIntent.ToggleFavorite) },
                    onDownloadMovie = { onIntent(DetailIntent.DownloadMovie) },
                    onPauseDownload = { onIntent(DetailIntent.PauseDownload(it)) },
                    onResumeDownload = { onIntent(DetailIntent.ResumeDownload(it)) },
                    onRemoveDownload = { onIntent(DetailIntent.RemoveDownload(it)) },
                    onRemoveContinueWatching = { onIntent(DetailIntent.RemoveContinueWatching) },
                )
            }
            if (state.seasons.isNotEmpty()) {
                item(key = "seasons-title") {
                    Text(
                        text = "Episodios",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(vertical = TvDimens.sectionTitleVertical),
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
                if (!state.content.comingSoon) {
                    item(key = "bulk") {
                        DetailTvBulkRow(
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
                            Text(
                                text = "${episode.episodeNumber}. ${episode.title}",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = episode.description.ifBlank { "Sin descripción" },
                                style = MaterialTheme.typography.bodyMedium,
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
                                val epKey = buildDownloadKey(
                                    state.content?.id.orEmpty(),
                                    state.currentSeason?.seasonNumber,
                                    episode.episodeNumber,
                                )
                                val dl = state.downloads.find { it.key == epKey }
                                DetailTvDownloadControl(
                                    state = dl?.state ?: "IDLE",
                                    progress = dl?.progress ?: 0,
                                    compact = true,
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
                                    modifier = Modifier.padding(top = 8.dp),
                                )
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
                Text(
                    text = "Comentarios (${state.comments.size})",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(vertical = TvDimens.sectionTitleVertical),
                )
            }
            items(state.comments, key = { it.id }) { comment ->
                Column(
                    modifier = Modifier.padding(vertical = 8.dp),
                ) {
                    Text(
                        text = comment.profileName,
                        style = MaterialTheme.typography.titleSmall,
                    )
                    MiteveStars(rating = comment.rating.toFloat(), showValue = false)
                    Text(
                        text = comment.message,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            item(key = "comment-input") {
                Column {
                    Text(
                        text = "Tu valoración",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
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
                        Text(
                            text = "${state.commentRating}/10",
                            style = MaterialTheme.typography.titleMedium,
                        )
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
                        enabled = state.commentDraft.trim().length >= 2 && state.commentRating in 1..10,
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        Text(text = "Enviar")
                    }
                }
            }
        }
    }
}

/**
 * Cabecera espejo de la de phone: backdrop, título, stars + edad + año,
 * tagline, sinopsis, géneros, nota de Miteve y acciones (play / favorito /
 * descarga / quitar de continuar viendo). Sin botón atrás explícito: en TV
 * manda el botón back del sistema.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun DetailTvHeader(
    content: Content,
    isFavorite: Boolean,
    downloads: List<Download>,
    continueWatchingId: Long?,
    removingCw: Boolean,
    playLabel: String,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDownloadMovie: () -> Unit,
    onPauseDownload: (String) -> Unit,
    onResumeDownload: (String) -> Unit,
    onRemoveDownload: (String) -> Unit,
    onRemoveContinueWatching: () -> Unit,
) {
    // Misma resolución de arte que phone; si viene vacío se muestra un
    // placeholder con la inicial (nunca un hueco negro) y se deja traza en
    // Logcat (tag HeroTv) para verificar la URL en el test.
    val art = content.background.ifBlank { content.displayArtwork }
    Log.d("HeroTv", "detail art blank=${art.isBlank()} title=${content.title}")
    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(TvDimens.heroHeight)
                .background(SurfaceVariantDark),
            contentAlignment = Alignment.Center,
        ) {
            if (art.isBlank()) {
                Text(
                    text = content.title.firstOrNull()?.uppercase() ?: "•",
                    style = MaterialTheme.typography.displayLarge,
                    color = Gray400,
                )
            } else {
                AsyncImage(
                    model = art,
                    contentDescription = content.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Text(
            text = content.title,
            style = MaterialTheme.typography.displaySmall,
            color = OnBackgroundDark,
            modifier = Modifier.padding(vertical = TvDimens.sectionTitleVertical),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MiteveStars(rating = content.rating)
            Box(
                modifier = Modifier
                    .padding(start = 8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SurfaceVariantDark)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "+${content.age}",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnBackgroundDark,
                )
            }
            Text(
                text = "${content.year}",
                style = MaterialTheme.typography.bodyMedium,
                color = OnBackgroundDark,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        content.tagline?.takeIf { it.isNotBlank() }?.let {
            Text(
                text = "\"$it\"",
                style = MaterialTheme.typography.bodyMedium,
                color = OnBackgroundDark,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(vertical = 4.dp),
            )
        }
        Text(
            text = content.description,
            style = MaterialTheme.typography.bodyLarge,
            color = OnBackgroundDark,
            modifier = Modifier.padding(vertical = 8.dp),
        )
        if (content.genres.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 8.dp),
            ) {
                items(content.genres, key = { it.id }) { genre ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceVariantDark)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = genre.name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnBackgroundDark,
                        )
                    }
                }
            }
        }
        if (!content.note.isNullOrBlank() && !content.comingSoon) {
            Text(
                text = "Nota de Miteve: ${content.note}",
                style = MaterialTheme.typography.bodyMedium,
                color = OnBackgroundDark,
                modifier = Modifier.padding(vertical = 8.dp),
            )
        }
        Row(
            modifier = Modifier.padding(vertical = 8.dp),
        ) {
            Button(
                onClick = onPlay,
                enabled = !content.comingSoon,
                modifier = Modifier.padding(end = 8.dp),
            ) {
                Text(text = playLabel)
            }
            OutlinedButton(
                onClick = onToggleFavorite,
                modifier = Modifier.padding(end = 8.dp),
            ) {
                Text(text = if (isFavorite) "★ Favorito" else "☆ Favorito")
            }
            if (!content.comingSoon) {
                val movieKey = buildDownloadKey(content.id)
                val dl = downloads.find { it.key == movieKey }
                DetailTvDownloadControl(
                    state = dl?.state ?: "IDLE",
                    progress = dl?.progress ?: 0,
                    onDownload = onDownloadMovie,
                    onRemove = { dl?.let { onRemoveDownload(it.key) } },
                    onPause = { dl?.let { onPauseDownload(it.key) } },
                    onResume = { dl?.let { onResumeDownload(it.key) } },
                )
            }
            if (continueWatchingId != null) {
                OutlinedButton(
                    onClick = onRemoveContinueWatching,
                    enabled = !removingCw,
                ) {
                    Text(text = if (removingCw) "Quitando…" else "Quitar de Continuar viendo")
                }
            }
        }
    }
}

/**
 * Espejo TV de DownloadButton de phone: mismos estados y textos, con botones
 * tv enfocables por D-pad.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun DetailTvDownloadControl(
    state: String,
    progress: Int,
    onDownload: () -> Unit,
    onRemove: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    when (state) {
        "DONE" -> OutlinedButton(onClick = onRemove, modifier = modifier) {
            Text(text = if (compact) "✓" else "Descargado ✓")
        }
        "DOWNLOADING", "QUEUED" -> OutlinedButton(onClick = onPause, modifier = modifier) {
            Text(text = if (compact) "$progress% II" else "Descargando $progress% II")
        }
        "PAUSED" -> Button(onClick = onResume, modifier = modifier) {
            Text(text = if (compact) "▶ $progress%" else "Reanudar $progress%")
        }
        "FAILED" -> Button(onClick = onDownload, modifier = modifier) {
            Text(text = if (compact) "↻" else "Reintentar")
        }
        else -> Button(onClick = onDownload, modifier = modifier) {
            Text(text = if (compact) "↓" else "Descargar")
        }
    }
}

/**
 * Espejo TV de la descarga masiva de phone: temporada directa y rango por
 * capítulos con campos inline (en TV no hay patrón de diálogo).
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun DetailTvBulkRow(
    seasonNumber: Int,
    maxEpisode: Int,
    onSeason: () -> Unit,
    onRange: (Int, Int) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    var from by remember(seasonNumber) { mutableStateOf("1") }
    var to by remember(maxEpisode) { mutableStateOf("$maxEpisode") }
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onSeason) {
                Text(text = "Descargar T$seasonNumber")
            }
            OutlinedButton(onClick = { expanded = !expanded }) {
                Text(text = "Rango ej. 1-10")
            }
        }
        if (expanded) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 8.dp),
            ) {
                androidx.compose.material3.OutlinedTextField(
                    value = from,
                    onValueChange = { from = it.filter(Char::isDigit).take(3) },
                    label = { androidx.compose.material3.Text(text = "Desde") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                androidx.compose.material3.OutlinedTextField(
                    value = to,
                    onValueChange = { to = it.filter(Char::isDigit).take(3) },
                    label = { androidx.compose.material3.Text(text = "Hasta") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = {
                        val f = from.toIntOrNull() ?: 1
                        val t = to.toIntOrNull() ?: maxEpisode
                        expanded = false
                        onRange(f, t)
                    },
                ) {
                    Text(text = "Descargar")
                }
            }
            Text(
                text = "Si algún capítulo falta, se descargarán los demás.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp),
            )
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
