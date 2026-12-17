package app.miteve.presentation.feature.detail

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.components.HeroSkeleton
import app.miteve.core.ui.components.ListRowsSkeleton
import app.miteve.core.ui.components.MiteveCircleIconButton
import app.miteve.core.ui.components.MiteveEmpty
import app.miteve.core.ui.components.MiteveError
import app.miteve.core.ui.components.MitevePrimaryButton
import app.miteve.core.ui.components.MiteveSecondaryButton
import app.miteve.core.ui.components.MiteveSelectChip
import app.miteve.core.ui.components.RowCardsSkeleton
import app.miteve.core.ui.components.SkeletonBox
import app.miteve.core.ui.components.SkeletonPulse
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.Gray300
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.GrayOverlay
import app.miteve.core.ui.theme.MiteveMobileTypography
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.data.db.buildDownloadKey
import app.miteve.domain.model.Content
import app.miteve.domain.model.DOWNLOAD_QUALITY_FULL_HD
import app.miteve.domain.model.DOWNLOAD_QUALITY_SD
import app.miteve.presentation.components.ContentRow
import app.miteve.presentation.components.HeroSection
import app.miteve.presentation.navigation.detailRoute
import app.miteve.presentation.navigation.playerRoute
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

@Composable
fun DetailScreen(
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // Adopción tipográfica acotada al detalle (Fase 3).
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        typography = MiteveMobileTypography,
    ) {
        DetailContent(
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
        )
    }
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
            // Un solo uso: sin esto el snackbar reaparece en cada recomposición.
            onIntent(DetailIntent.MessageConsumed)
        }
    }
    Crossfade(
        targetState = state.isLoading,
        animationSpec = tween(150),
        label = "skeleton-detail",
    ) { loading ->
        if (loading) {
            // Skeleton con la silueta real del detalle: hero, acciones, episodios y similares.
            SkeletonPulse { DetailSkeleton() }
        } else {
            DetailLoadedContent(state, onIntent, onBack, snackbarHostState)
        }
    }
}

@Composable
private fun DetailLoadedContent(
    state: DetailUiState,
    onIntent: (DetailIntent) -> Unit,
    onBack: () -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    when {
        state.content == null -> MiteveError(
            message = state.message ?: "No se pudo cargar",
            onRetry = { onIntent(DetailIntent.Retry) },
        )
        else -> Box(modifier = Modifier.fillMaxSize()) {
            val listState = rememberLazyListState()
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
            ) {
                item(key = "header") {
                    val content = state.content
                    Box {
                        HeroSection(
                            content = content,
                            onPlay = { onIntent(DetailIntent.Play(state.content.id)) },
                            onDetail = {},
                            showActions = false,
                        )
                        MiteveCircleIconButton(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            onClick = onBack,
                            primary = false,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 4.dp, top = 8.dp),
                        )
                    }
                }
                item(key = "hero-actions") {
                    val content = state.content
                    val movieKey = buildDownloadKey(content.id)
                    val dl = state.downloads.find { it.key == movieKey }
                    val dlState = dl?.state ?: "IDLE"
                    val dlProgress = dl?.progress ?: 0
                    val dlText = when (dlState) {
                        "DONE" -> "Descargado"
                        "DOWNLOADING", "QUEUED" -> "Descargando $dlProgress%"
                        "PAUSED" -> "Reanudar $dlProgress%"
                        "FAILED" -> "Reintentar"
                        else -> "Descargar"
                    }
                    val dlOnClick: () -> Unit = when (dlState) {
                        "DONE" -> ({ dl?.let { onIntent(DetailIntent.RemoveDownload(it.key)) } })
                        "DOWNLOADING", "QUEUED" -> ({ dl?.let { onIntent(DetailIntent.PauseDownload(it.key)) } })
                        "PAUSED" -> ({ dl?.let { onIntent(DetailIntent.ResumeDownload(it.key)) } })
                        else -> ({ onIntent(DetailIntent.AskQualityMovie) })
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        // Botón Reproducir a ancho completo; conserva el icono
                        // a la izquierda del texto.
                        Button(
                            onClick = { onIntent(DetailIntent.Play(state.content.id)) },
                            enabled = !content.comingSoon,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = if (content.comingSoon) "Próximamente" else "Reproducir",
                                modifier = Modifier.padding(start = 8.dp),
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            MiteveSecondaryButton(
                                text = "Favorito",
                                onClick = { onIntent(DetailIntent.ToggleFavorite) },
                                leadingIcon = if (state.isFavorite) {
                                    Icons.Filled.Favorite
                                } else {
                                    Icons.Filled.FavoriteBorder
                                },
                                compact = true,
                                modifier = Modifier.weight(1f),
                            )
                            // Espejo TV: descarga en el hero solo para películas.
                            if (!content.comingSoon && content.type == "movie") {
                                MiteveSecondaryButton(
                                    text = dlText,
                                    onClick = dlOnClick,
                                    leadingIcon = Icons.Filled.CloudDownload,
                                    compact = true,
                                    modifier = Modifier.weight(1f),
                                )
                                if (dlState == "DOWNLOADING" || dlState == "QUEUED") {
                                    TextButton(
                                        onClick = { dl?.let { onIntent(DetailIntent.RemoveDownload(it.key)) } },
                                    ) {
                                        Text(text = "Cancelar")
                                    }
                                }
                            }
                        }
                    }
                }
                if (state.continueWatchingId != null) {
                    item(key = "continue-watching") {
                        MiteveSecondaryButton(
                            text = if (state.removingCw) "Quitando…" else "Quitar de Continuar viendo",
                            onClick = { onIntent(DetailIntent.RemoveContinueWatching) },
                            enabled = !state.removingCw,
                            leadingIcon = Icons.Filled.Close,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                }
                if (state.content.genres.isNotEmpty()) {
                    item(key = "genres") {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        ) {
                            items(state.content.genres, key = { it.id }) { genre ->
                                AssistChip(
                                    onClick = {},
                                    label = { Text(text = genre.name) },
                                )
                            }
                        }
                    }
                }
                if (!state.content.note.isNullOrBlank() && !state.content.comingSoon) {                    item(key = "note") {
                        Text(
                            text = "Nota de Miteve: ${state.content.note}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                }
                if (state.seasons.isNotEmpty()) {
                    item(key = "seasons-title") {
                        Text(
                            text = "Episodios",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
                        )
                    }
                    item(key = "seasons-selector") {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 16.dp),
                        ) {
                            items(state.seasons, key = { it.id }) { season ->
                                MiteveSelectChip(
                                    selected = season.seasonNumber == state.currentSeason?.seasonNumber,
                                    onClick = { onIntent(DetailIntent.SelectSeason(season.seasonNumber)) },
                                ) {
                                    Text(text = "Temporada ${season.seasonNumber}")
                                }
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
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        ) {
                            AsyncImage(
                                model = episode.cover,
                                contentDescription = episode.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .width(140.dp)
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(8.dp)),
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 12.dp),
                            ) {
                                Text(
                                    text = "${episode.episodeNumber}. ${episode.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = episode.description.ifBlank { "Sin descripción" },
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(top = 8.dp),
                                ) {
                                    MitevePrimaryButton(
                                        text = "Ver E${episode.episodeNumber}",
                                        compact = true,
                                        onClick = {
                                            onIntent(
                                                DetailIntent.Play(
                                                    state.content?.id.orEmpty(),
                                                    state.currentSeason?.seasonNumber,
                                                    episode.episodeNumber,
                                                ),
                                            )
                                        },
                                    )
                                    val epKey = buildDownloadKey(
                                        state.content?.id.orEmpty(),
                                        state.currentSeason?.seasonNumber,
                                        episode.episodeNumber,
                                    )
                                    val epDl = state.downloads.find { it.key == epKey }
                                    EpisodeDownloadButton(
                                        state = epDl?.state ?: "IDLE",
                                        progress = epDl?.progress ?: 0,
                                        onDownload = {
                                            onIntent(
                                                DetailIntent.AskQualityEpisode(
                                                    state.currentSeason?.seasonNumber ?: 0,
                                                    episode.episodeNumber,
                                                ),
                                            )
                                        },
                                        onRemove = { epDl?.let { onIntent(DetailIntent.RemoveDownload(it.key)) } },
                                        onPause = { epDl?.let { onIntent(DetailIntent.PauseDownload(it.key)) } },
                                        onResume = { epDl?.let { onIntent(DetailIntent.ResumeDownload(it.key)) } },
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
            }
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
            )
            // Hoja inferior de calidad: entra/sale desde abajo con animación.
            if (state.qualityPicker != null) {
                QualitySheet(
                    onFullHd = { onIntent(DetailIntent.ConfirmQuality(DOWNLOAD_QUALITY_FULL_HD)) },
                    onSd = { onIntent(DetailIntent.ConfirmQuality(DOWNLOAD_QUALITY_SD)) },
                    onDismiss = { onIntent(DetailIntent.DismissQuality) },
                )
            }
        }
    }
}

@Composable
private fun DetailSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        // Hero full-bleed (220 dp de backdrop) seguido del contenido con padding de 16 dp.
        HeroSkeleton(backdropHeight = 220.dp, showActions = false)
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(16.dp))
            SkeletonBox(modifier = Modifier.width(220.dp).height(22.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(10.dp))
            SkeletonBox(modifier = Modifier.width(150.dp).height(14.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(8.dp))
            SkeletonBox(modifier = Modifier.fillMaxWidth().height(14.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(6.dp))
            SkeletonBox(modifier = Modifier.fillMaxWidth(0.7f).height(14.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SkeletonBox(modifier = Modifier.width(150.dp).height(44.dp), cornerRadius = 22.dp)
                SkeletonBox(modifier = Modifier.width(120.dp).height(44.dp), cornerRadius = 22.dp)
            }
            Spacer(Modifier.height(24.dp))
            SkeletonBox(modifier = Modifier.width(140.dp).height(20.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(12.dp))
            ListRowsSkeleton(count = 4, rowHeight = 108.dp, thumbSize = 79.dp)
            Spacer(Modifier.height(24.dp))
            RowCardsSkeleton(
                modifier = Modifier.fillMaxWidth(),
                titleWidth = 140.dp,
                cardWidth = 96.dp,
                cardHeight = 144.dp,
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

/**
 * Hoja inferior de calidad (patrón MiteveMoreSheet): entra desde abajo con
 * animación y se oculta con animación al elegir calidad o cancelar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QualitySheet(
    onFullHd: () -> Unit,
    onSd: () -> Unit,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    fun closeThen(action: () -> Unit) {
        scope.launch { sheetState.hide() }.invokeOnCompletion { action() }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Calidad de descarga",
                style = MaterialTheme.typography.titleLarge,
            )
            Text(text = "¿En qué calidad la descargamos?")
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                MitevePrimaryButton(
                    text = "Full HD 1080p",
                    onClick = { closeThen(onFullHd) },
                    compact = true,
                    modifier = Modifier.weight(1f),
                )
                MiteveSecondaryButton(
                    text = "SD 480p",
                    onClick = { closeThen(onSd) },
                    compact = true,
                    modifier = Modifier.weight(1f),
                )
            }
            MiteveSecondaryButton(
                text = "Cancelar",
                onClick = { closeThen(onDismiss) },
                compact = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/**
 * Descarga por episodio en táctil: icono según estado; en curso el
 * porcentaje va DENTRO del botón circular (pausa/reanuda con tap),
 * espejo del texto "Descargando X%" de las películas. Sin botón X.
 */
@Composable
private fun EpisodeDownloadButton(
    state: String,
    progress: Int,
    onDownload: () -> Unit,
    onRemove: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier,
    ) {
        when (state) {
            "DONE" -> MiteveCircleIconButton(
                icon = Icons.Filled.Check,
                contentDescription = "Quitar descarga",
                onClick = onRemove,
            )
            "DOWNLOADING", "QUEUED" -> EpisodeProgressButton(
                progress = progress,
                contentDescription = "Pausar descarga",
                onClick = onPause,
            )
            "PAUSED" -> EpisodeProgressButton(
                progress = progress,
                contentDescription = "Reanudar descarga",
                onClick = onResume,
            )
            "FAILED" -> MiteveCircleIconButton(
                icon = Icons.Filled.Refresh,
                contentDescription = "Reintentar descarga",
                onClick = onResume,
            )
            else -> MiteveCircleIconButton(
                icon = Icons.Filled.CloudDownload,
                contentDescription = "Descargar",
                onClick = onDownload,
            )
        }
    }
}

/**
 * Botón pill con el icono de pausa y el % al lado DENTRO del mismo botón,
 * letra titleLarge a la altura del icono; mismo swap de colores en
 * pressed/foco que [MiteveCircleIconButton] (gris→blanco invertido).
 */
@Composable
private fun EpisodeProgressButton(
    progress: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    var focused by remember { mutableStateOf(false) }
    val active = pressed || focused
    Button(
        onClick = onClick,
        interactionSource = interactionSource,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (active) OnBackgroundDark else GrayOverlay,
            contentColor = if (active) BackgroundDark else OnBackgroundDark,
        ),
        contentPadding = PaddingValues(horizontal = 12.dp),
        modifier = modifier
            .height(48.dp)
            .clip(CircleShape)
            .onFocusChanged { focused = it.isFocused }
            .semantics { this.contentDescription = contentDescription },
    ) {
        Icon(
            imageVector = Icons.Filled.Pause,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = "$progress%",
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            modifier = Modifier.padding(start = 8.dp),
        )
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
