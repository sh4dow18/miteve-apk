package app.miteve.presentation.feature.downloads

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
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
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.FilterChip
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import app.miteve.core.ui.components.ListRowsSkeleton
import app.miteve.core.ui.components.SkeletonBox
import app.miteve.core.ui.components.SkeletonPulse
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SurfaceVariantDark
import app.miteve.core.ui.theme.TvDimens
import app.miteve.core.ui.tv.tvSafeArea
import app.miteve.domain.model.Download
import app.miteve.domain.model.DownloadStorage
import app.miteve.presentation.navigation.playerRoute
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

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
    Crossfade(
        targetState = state.isLoading,
        animationSpec = tween(150),
        label = "skeleton-downloads-tv",
    ) { loading ->
        if (loading) {
            DownloadsTvSkeleton()
        } else {
            when {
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
                                        playerRoute(item.contentId, item.seasonNumber, item.episodeNumber, offline = true)
                                    } else {
                                        playerRoute(item.contentId, offline = true)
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
    }
}

@Composable
private fun DownloadsTvSkeleton() {
    // Skeleton: cabecera de cuota y filas de descargas mientras carga en TV.
    SkeletonPulse {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .tvSafeArea()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            SkeletonBox(modifier = Modifier.width(180.dp).height(20.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(12.dp))
            SkeletonBox(modifier = Modifier.fillMaxWidth().height(8.dp), cornerRadius = 4.dp)
            Spacer(Modifier.height(8.dp))
            SkeletonBox(modifier = Modifier.width(140.dp).height(12.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(20.dp))
            ListRowsSkeleton(
                count = 5,
                rowHeight = 80.dp,
                thumbSize = 63.dp,
                showProgress = true,
            )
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

/**
 * Card compacta web: cover 16:9, título, línea T1·E2·nombre o Película,
 * descripción, tamaño real en disco ('Calculando…' si DONE aún sin
 * tamaño) y fila de botones circulares. Fila transparente no focuseable.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun DownloadCardTv(
    item: Download,
    onPlay: () -> Unit,
    onRemove: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val cardBiv = remember { BringIntoViewRequester() }
    val actionFocus = remember { FocusRequester() }
    val deleteFocus = remember { FocusRequester() }
    // bringIntoView por card: al enfocar sus botones, la fila queda visible.
    val showCard: () -> Unit = { scope.launch { cardBiv.bringIntoView() } }
    // Fila transparente no focuseable: solo los botones reciben el D-pad.
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .bringIntoViewRequester(cardBiv),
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
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                val action = when (item.state) {
                    "DONE" -> Triple(Icons.Filled.PlayArrow, "Reproducir", onPlay)
                    "DOWNLOADING", "QUEUED" -> Triple(Icons.Filled.Pause, "Pausar", onPause)
                    "PAUSED" -> Triple(Icons.Filled.PlayArrow, "Reanudar", onResume)
                    else -> Triple(Icons.Filled.Refresh, "Reintentar", onResume)
                }
                CircleActionTv(
                    icon = action.first,
                    description = action.second,
                    primary = true,
                    onClick = action.third,
                    focusRequester = actionFocus,
                    right = deleteFocus,
                    onFocused = showCard,
                )
                CircleActionTv(
                    icon = Icons.Filled.Delete,
                    description = "Eliminar descarga",
                    primary = false,
                    onClick = onRemove,
                    focusRequester = deleteFocus,
                    left = actionFocus,
                    onFocused = showCard,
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
            }
        }
    }
}

/**
 * Botón circular con foco blanco sin zoom (patrón TV): el principal en
 * círculo claro, el resto oscuros; foco fondo blanco + icono oscuro.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CircleActionTv(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    primary: Boolean,
    onClick: () -> Unit,
    focusRequester: FocusRequester,
    right: FocusRequester? = null,
    left: FocusRequester? = null,
    onFocused: () -> Unit = {},
) {
    var focused by remember { mutableStateOf(false) }
    Button(
        onClick = onClick,
        colors = ButtonDefaults.colors(
            containerColor = if (primary) Gray400 else SurfaceVariantDark,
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
            .focusRequester(focusRequester)
            .focusProperties {
                right?.let { this.right = it }
                left?.let { this.left = it }
            }
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize(),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = description,
                tint = if (focused) {
                    BackgroundDark
                } else if (primary) {
                    BackgroundDark
                } else {
                    OnBackgroundDark
                },
                modifier = Modifier.size(24.dp),
            )
        }
    }
}
