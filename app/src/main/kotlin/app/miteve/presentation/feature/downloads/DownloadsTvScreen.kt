package app.miteve.presentation.feature.downloads

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.FilterChip
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import androidx.compose.material3.LinearProgressIndicator as PhoneProgress
import app.miteve.core.ui.components.MiteveLoadingTv
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.MiteveRed
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SurfaceVariantDark
import app.miteve.core.ui.theme.TvDimens
import app.miteve.core.ui.tv.tvSafeArea
import app.miteve.domain.model.Download
import app.miteve.domain.model.DownloadStorage
import app.miteve.presentation.navigation.playerRoute
import coil.compose.AsyncImage

/**
 * Espejo TV de la página de descargas de miteve-web: cabecera con título
 * con letter-spacing + subtítulo gris, estado vacío centrado (icono en
 * círculo oscuro, título semibold y hint) y cards con cover, título,
 * tamaño/progreso, reproducir y eliminar. La cuota va discreta bajo el
 * subtítulo (chips inline, sin diálogo en TV). Phone intacto.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun DownloadsTvScreen(
    onNavigate: (String) -> Unit,
    viewModel: DownloadsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    when {
        state.isLoading -> MiteveLoadingTv()
        state.items.isEmpty() -> Column(
            modifier = Modifier
                .fillMaxSize()
                .tvSafeArea()
                .focusRequester(focusRequester),
        ) {
            DownloadsHeaderTv()
            state.storage?.let {
                QuotaLineTv(
                    storage = it,
                    onQuota = { viewModel.onIntent(DownloadsIntent.QuotaOpen) },
                    onQuotaSelect = { viewModel.onIntent(DownloadsIntent.QuotaSelect(it)) },
                    onQuotaDismiss = { viewModel.onIntent(DownloadsIntent.QuotaDismiss) },
                    showQuota = state.showQuotaDialog,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(SurfaceVariantDark),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Download,
                        contentDescription = null,
                        tint = Gray400,
                        modifier = Modifier.size(32.dp),
                    )
                }
                Text(
                    text = "No tienes descargas todavía",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = OnBackgroundDark,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 16.dp),
                )
                Text(
                    text = "Descarga películas o episodios desde su página de detalle para verlos sin conexión.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Gray400,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp, start = 48.dp, end = 48.dp),
                )
            }
        }
        else -> LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .tvSafeArea()
                .focusRequester(focusRequester),
        ) {
            item(key = "header") {
                DownloadsHeaderTv()
            }
            state.storage?.let {
                item(key = "storage") {
                    QuotaLineTv(
                        storage = it,
                        onQuota = { viewModel.onIntent(DownloadsIntent.QuotaOpen) },
                        onQuotaSelect = { viewModel.onIntent(DownloadsIntent.QuotaSelect(it)) },
                        onQuotaDismiss = { viewModel.onIntent(DownloadsIntent.QuotaDismiss) },
                        showQuota = state.showQuotaDialog,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
            items(state.items, key = { it.key }) { item ->
                DownloadCardTv(
                    item = item,
                    onPlay = {
                        onNavigate(
                            if (item.seasonNumber > 0 && item.episodeNumber > 0) {
                                playerRoute(item.contentId, item.seasonNumber, item.episodeNumber)
                            } else {
                                playerRoute(item.contentId)
                            },
                        )
                    },
                    onRemove = { viewModel.onIntent(DownloadsIntent.Remove(item.key)) },
                    onPause = { viewModel.onIntent(DownloadsIntent.Pause(item.key)) },
                    onResume = { viewModel.onIntent(DownloadsIntent.Resume(item.key)) },
                )
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun DownloadsHeaderTv() {
    Text(
        text = "DESCARGAS OFFLINE",
        style = MaterialTheme.typography.headlineLarge.copy(letterSpacing = 2.sp),
        color = OnBackgroundDark,
    )
    Text(
        text = "Contenido disponible para reproducir sin conexión a internet.",
        style = MaterialTheme.typography.bodyMedium,
        color = Gray400,
        modifier = Modifier.padding(top = 4.dp),
    )
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun QuotaLineTv(
    storage: DownloadStorage,
    onQuota: () -> Unit,
    onQuotaSelect: (Long) -> Unit,
    onQuotaDismiss: () -> Unit,
    showQuota: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (storage.freeBytes > 0) {
                    "${formatBytes(storage.usedBytes)} de ${formatBytes(storage.quotaBytes)} usados · " +
                        "${formatBytes(storage.freeBytes)} libres"
                } else {
                    "${formatBytes(storage.usedBytes)} de ${formatBytes(storage.quotaBytes)} usados"
                },
                style = MaterialTheme.typography.bodySmall,
                color = Gray400,
                modifier = Modifier.weight(1f),
            )
            if (!showQuota) {
                OutlinedButton(
                    onClick = onQuota,
                    shape = ButtonDefaults.shape(
                        RoundedCornerShape(50),
                        RoundedCornerShape(50),
                        RoundedCornerShape(50),
                        RoundedCornerShape(50),
                        RoundedCornerShape(50),
                    ),
                ) {
                    Text(text = "Cambiar cuota")
                }
            }
        }
        if (showQuota) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 8.dp),
            ) {
                QUOTA_PRESETS.forEach { preset ->
                    val selected = preset == storage.quotaBytes
                    FilterChip(
                        selected = selected,
                        onClick = { onQuotaSelect(preset) },
                    ) {
                        Text(
                            text = formatBytes(preset) + if (selected) " (actual)" else "",
                        )
                    }
                }
                OutlinedButton(onClick = onQuotaDismiss) {
                    Text(text = "Cancelar")
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun DownloadCardTv(
    item: Download,
    onPlay: () -> Unit,
    onRemove: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
) {
    Card(
        onClick = onPlay,
        scale = CardDefaults.scale(focusedScale = 1f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(8.dp),
        ) {
            AsyncImage(
                model = item.cover,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(64.dp)
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(8.dp)),
            )
            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = OnBackgroundDark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (item.seasonNumber > 0) {
                        "T${item.seasonNumber} · E${item.episodeNumber}" +
                            (if (item.episodeTitle.isNotBlank()) " · ${item.episodeTitle}" else "")
                    } else {
                        "Película"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Gray400,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (item.sizeBytes > 0) {
                        formatBytes(item.sizeBytes)
                    } else if (item.state != "DONE") {
                        "${item.state} ${item.progress}%"
                    } else {
                        ""
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Gray400,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (item.state != "DONE") {
                    PhoneProgress(
                        progress = { item.progress / 100f },
                        color = MiteveRed,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                    )
                }
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                when (item.state) {
                    "DONE" -> CircleActionTv(
                        icon = Icons.Filled.PlayArrow,
                        description = "Reproducir",
                        primary = true,
                        onClick = onPlay,
                    )
                    "DOWNLOADING", "QUEUED" -> CircleActionTv(
                        icon = Icons.Filled.Pause,
                        description = "Pausar",
                        primary = false,
                        onClick = onPause,
                    )
                    else -> CircleActionTv(
                        icon = Icons.Filled.Refresh,
                        description = "Reanudar",
                        primary = false,
                        onClick = onResume,
                    )
                }
                CircleActionTv(
                    icon = Icons.Filled.Delete,
                    description = "Eliminar",
                    primary = false,
                    onClick = onRemove,
                )
            }
        }
    }
}

/**
 * Botón circular con foco blanco sin zoom (patrón TV): reposo gris claro u
 * oscuro según [primary], foco fondo blanco + icono oscuro.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CircleActionTv(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    primary: Boolean,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Button(
        onClick = onClick,
        colors = ButtonDefaults.colors(
            containerColor = if (primary) {
                Gray400
            } else {
                SurfaceVariantDark
            },
            contentColor = if (primary) BackgroundDark else OnBackgroundDark,
            focusedContainerColor = OnBackgroundDark,
            focusedContentColor = BackgroundDark,
        ),
        shape = ButtonDefaults.shape(
            CircleShape,
            CircleShape,
            CircleShape,
            CircleShape,
            CircleShape,
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier
            .size(48.dp)
            .onFocusChanged { focused = it.isFocused },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize(),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = description,
                tint = if (focused) BackgroundDark else {
                    if (primary) BackgroundDark else OnBackgroundDark
                },
                modifier = Modifier.size(24.dp),
            )
        }
    }
}
