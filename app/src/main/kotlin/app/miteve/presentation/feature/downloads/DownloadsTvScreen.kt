package app.miteve.presentation.feature.downloads

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Card
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.FilterChip
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import androidx.compose.material3.LinearProgressIndicator as PhoneProgress
import app.miteve.core.ui.components.MiteveEmptyTv
import app.miteve.core.ui.components.MiteveLoadingTv
import app.miteve.core.ui.theme.MiteveRed
import app.miteve.core.ui.theme.SurfaceVariantDark
import app.miteve.core.ui.theme.TvDimens
import app.miteve.core.ui.tv.tvSafeArea
import app.miteve.domain.model.Download
import app.miteve.domain.model.DownloadStorage
import app.miteve.presentation.navigation.playerRoute
import coil.compose.AsyncImage

/**
 * Espejo TV de [DownloadsScreen]: mismo orden (cabecera, tarjeta de
 * almacenamiento, lista) y mismos textos. El diálogo de cuota pasa a
 * expansión inline con chips (en TV no hay patrón de diálogo) y el progreso
 * usa la barra de phone (neutra al theme, igual que en phone).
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
            Text(
                text = "Descargas Offline",
                style = MaterialTheme.typography.headlineSmall,
            )
            state.storage?.let {
                StorageCardTv(
                    storage = it,
                    onQuota = { viewModel.onIntent(DownloadsIntent.QuotaOpen) },
                    onQuotaSelect = { viewModel.onIntent(DownloadsIntent.QuotaSelect(it)) },
                    onQuotaDismiss = { viewModel.onIntent(DownloadsIntent.QuotaDismiss) },
                    showQuota = state.showQuotaDialog,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
            MiteveEmptyTv(
                message = "No tienes descargas todavía. Descarga películas o episodios desde su detalle para verlos sin conexión.",
            )
        }
        else -> LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .tvSafeArea()
                .focusRequester(focusRequester),
        ) {
            item(key = "header") {
                Text(
                    text = "Descargas Offline",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(vertical = TvDimens.sectionTitleVertical),
                )
            }
            state.storage?.let {
                item(key = "storage") {
                    StorageCardTv(
                        storage = it,
                        onQuota = { viewModel.onIntent(DownloadsIntent.QuotaOpen) },
                        onQuotaSelect = { viewModel.onIntent(DownloadsIntent.QuotaSelect(it)) },
                        onQuotaDismiss = { viewModel.onIntent(DownloadsIntent.QuotaDismiss) },
                        showQuota = state.showQuotaDialog,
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
private fun StorageCardTv(
    storage: DownloadStorage,
    onQuota: () -> Unit,
    onQuotaSelect: (Long) -> Unit,
    onQuotaDismiss: () -> Unit,
    showQuota: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceVariantDark)
            .padding(12.dp),
    ) {
            Text(
                text = storage.locationLabel,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "${formatBytes(storage.usedBytes)} de ${formatBytes(storage.quotaBytes)} usados",
                style = MaterialTheme.typography.bodySmall,
            )
            if (storage.freeBytes > 0) {
                Text(
                    text = "${formatBytes(storage.freeBytes)} libres en el dispositivo",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (!showQuota) {
                OutlinedButton(
                    onClick = onQuota,
                    modifier = Modifier.padding(top = 8.dp),
                ) {
                    Text(text = "Cambiar cuota")
                }
            } else {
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
                    OutlinedButton(
                        onClick = onQuotaDismiss,
                    ) {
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
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AsyncImage(
                model = item.cover,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(120.dp)
                    .clip(RoundedCornerShape(8.dp)),
            )
            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = if (item.seasonNumber > 0) {
                        "T${item.seasonNumber} E${item.episodeNumber}"
                    } else {
                        "Película"
                    },
                    style = MaterialTheme.typography.bodySmall,
                )
                if (item.sizeBytes > 0) {
                    Text(
                        text = formatBytes(item.sizeBytes),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                if (item.state != "DONE") {
                    PhoneProgress(
                        progress = { item.progress / 100f },
                        color = MiteveRed,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                    )
                    Text(
                        text = "${item.state} ${item.progress}%",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Row {
                    if (item.state == "DONE") {
                        OutlinedButton(
                            onClick = onPlay,
                            modifier = Modifier.padding(top = 8.dp, end = 8.dp),
                        ) {
                            Text(text = "Reproducir")
                        }
                    }
                    if (item.state == "DOWNLOADING" || item.state == "QUEUED") {
                        OutlinedButton(
                            onClick = onPause,
                            modifier = Modifier.padding(top = 8.dp, end = 8.dp),
                        ) {
                            Text(text = "Pausar")
                        }
                    }
                    if (item.state == "PAUSED" || item.state == "FAILED") {
                        OutlinedButton(
                            onClick = onResume,
                            modifier = Modifier.padding(top = 8.dp, end = 8.dp),
                        ) {
                            Text(text = "Reanudar")
                        }
                    }
                    OutlinedButton(
                        onClick = { onRemove() },
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        Text(text = "Eliminar")
                    }
                }
            }
        }
    }
}
