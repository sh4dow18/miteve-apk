package app.miteve.presentation.feature.downloads

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.components.ListRowsSkeleton
import app.miteve.core.ui.components.MiteveCircleIconButton
import app.miteve.core.ui.components.MiteveEmpty
import app.miteve.core.ui.components.MitevePrimaryButton
import app.miteve.core.ui.components.MiteveSecondaryButton
import app.miteve.core.ui.components.MiteveSelectChip
import app.miteve.core.ui.components.SkeletonBox
import app.miteve.core.ui.components.SkeletonPulse
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.MiteveMobileTypography
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SurfaceVariantDark
import app.miteve.domain.model.Download
import app.miteve.domain.model.DownloadStorage
import app.miteve.presentation.navigation.playerRoute
import coil.compose.AsyncImage

/**
 * Espejo táctil de DownloadsTvScreen (Fase 6 TV→móvil): misma cabecera
 * (título con letter-spacing + subtítulo), mismo vacío centrado, cuota
 * inline con chips (sin diálogo) y cards web compactas (cover 16:9 del
 * capítulo, título, T1·E2·nombre o Película, descripción, tamaño real en
 * disco sin barra, píldora de acción + papelera táctiles).
 * Reproducir abre el player con `offline=true` (modo offline del VM).
 */
@Composable
fun DownloadsScreen(
    onNavigate: (String) -> Unit,
    viewModel: DownloadsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        typography = MiteveMobileTypography,
    ) {
        DownloadsContent(
            state = state,
            onIntent = viewModel::onIntent,
            onPlay = { item ->
                val offline = item.state == "DONE"
                onNavigate(
                    if (item.seasonNumber > 0 && item.episodeNumber > 0) {
                        playerRoute(item.contentId, item.seasonNumber, item.episodeNumber, offline = offline)
                    } else {
                        playerRoute(item.contentId, offline = offline)
                    },
                )
            },
        )
    }
}

@Composable
private fun DownloadsContent(
    state: DownloadsUiState,
    onIntent: (DownloadsIntent) -> Unit,
    onPlay: (Download) -> Unit,
) {
    Crossfade(
        targetState = state.isLoading,
        animationSpec = tween(150),
        label = "skeleton-downloads",
    ) { loading ->
        if (loading) {
            DownloadsSkeleton()
        } else {
            when {
                state.items.isEmpty() -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                ) {
                    DownloadsHeader()
                    state.storage?.let {
                        QuotaLine(
                            storage = it,
                            onQuota = { onIntent(DownloadsIntent.QuotaOpen) },
                            onQuotaSelect = { onIntent(DownloadsIntent.QuotaSelect(it)) },
                            onQuotaDismiss = { onIntent(DownloadsIntent.QuotaDismiss) },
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
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    item(key = "header") {
                        Column(modifier = Modifier.padding(16.dp)) {
                            DownloadsHeader()
                        }
                    }
                    state.storage?.let {
                        item(key = "storage") {
                            QuotaLine(
                                storage = it,
                                onQuota = { onIntent(DownloadsIntent.QuotaOpen) },
                                onQuotaSelect = { onIntent(DownloadsIntent.QuotaSelect(it)) },
                                onQuotaDismiss = { onIntent(DownloadsIntent.QuotaDismiss) },
                                showQuota = state.showQuotaDialog,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        }
                    }
                    items(state.items, key = { it.key }) { item ->
                        DownloadCard(
                            item = item,
                            onPlay = { onPlay(item) },
                            onRemove = { onIntent(DownloadsIntent.Remove(item.key)) },
                            onPause = { onIntent(DownloadsIntent.Pause(item.key)) },
                            onResume = { onIntent(DownloadsIntent.Resume(item.key)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DownloadsSkeleton() {
    // Skeleton: cabecera de cuota y filas de descargas mientras carga.
    SkeletonPulse {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            SkeletonBox(modifier = Modifier.width(180.dp).height(20.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(12.dp))
            SkeletonBox(modifier = Modifier.fillMaxWidth().height(8.dp), cornerRadius = 4.dp)
            Spacer(Modifier.height(8.dp))
            SkeletonBox(modifier = Modifier.width(140.dp).height(12.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(20.dp))
            ListRowsSkeleton(
                count = 5,
                rowHeight = 88.dp,
                thumbSize = 63.dp,
                showProgress = true,
            )
        }
    }
}

@Composable
private fun DownloadsHeader() {
    Text(
        text = "DESCARGAS OFFLINE",
        style = MaterialTheme.typography.headlineSmall.copy(letterSpacing = 2.sp),
        color = OnBackgroundDark,
    )
    Text(
        text = "Contenido disponible para reproducir sin conexión a internet.",
        style = MaterialTheme.typography.bodyMedium,
        color = Gray400,
        modifier = Modifier.padding(top = 4.dp),
    )
}

@Composable
private fun QuotaLine(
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
                text = "${formatBytes(storage.usedBytes)} de ${formatBytes(storage.quotaBytes)} usados · " +
                    "${formatBytes(storage.freeBytes)} libres",
                style = MaterialTheme.typography.bodySmall,
                color = Gray400,
                modifier = Modifier.weight(1f),
            )
            if (!showQuota) {
                MiteveSecondaryButton(
                    text = "Cambiar cuota",
                    onClick = onQuota,
                )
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
                    MiteveSelectChip(
                        selected = selected,
                        onClick = { onQuotaSelect(preset) },
                    ) {
                        Text(
                            text = formatBytes(preset) + if (selected) " (actual)" else "",
                        )
                    }
                }
                TextButton(onClick = onQuotaDismiss) {
                    Text(text = "Cancelar")
                }
            }
        }
    }
}

/**
 * Card compacta web espejo de la TV: cover 16:9 (del capítulo, con fallback
 * al cover actual), título, `T1 · E2 · nombre` o `Película`, descripción
 * gris, tamaño real en disco ('Calculando…' si DONE aún sin tamaño, línea
 * de estado % solo en curso y sin barra) y fila táctil con píldora de
 * acción + papelera.
 */
@Composable
private fun DownloadCard(
    item: Download,
    onPlay: () -> Unit,
    onRemove: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        AsyncImage(
            model = item.cover,
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .width(112.dp)
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(8.dp)),
        )
        Column(
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                ),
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
            if (item.description.isNotBlank()) {
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Gray400,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Text(
                text = if (item.sizeBytes > 0) {
                    formatBytes(item.sizeBytes)
                } else if (item.state != "DONE") {
                    "${item.state} ${item.progress}%"
                } else {
                    "Calculando…"
                },
                style = MaterialTheme.typography.bodySmall,
                color = Gray400,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 8.dp),
            ) {
                when (item.state) {
                    "DONE" -> MitevePrimaryButton(
                        text = "Reproducir",
                        onClick = onPlay,
                    )
                    "DOWNLOADING", "QUEUED" -> MiteveSecondaryButton(
                        text = "Pausar",
                        onClick = onPause,
                    )
                    "PAUSED" -> MitevePrimaryButton(
                        text = "Reanudar",
                        onClick = onResume,
                    )
                    else -> MitevePrimaryButton(
                        text = "Reintentar",
                        onClick = onResume,
                    )
                }
                MiteveCircleIconButton(
                    icon = Icons.Filled.Delete,
                    contentDescription = "Eliminar descarga",
                    onClick = onRemove,
                    primary = false,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DownloadsContentPreview() {
    MiteveTheme {
        DownloadsContent(state = DownloadsUiState(), onIntent = {}, onPlay = {})
    }
}
