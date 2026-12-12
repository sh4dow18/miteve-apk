package app.miteve.presentation.feature.player

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.OutlinedButtonDefaults
import androidx.tv.material3.Text
import app.miteve.core.ui.components.MiteveErrorTv
import app.miteve.core.ui.components.MiteveLoadingTv
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.TvDimens
import app.miteve.core.ui.theme.TvMiteveTheme
import app.miteve.core.ui.theme.White90
import app.miteve.core.ui.tv.tvSafeArea
import app.miteve.domain.model.Content
import kotlinx.coroutines.delay

private const val SEEK_MS = 10_000L
private const val HIDE_DELAY_MS = 4_000L

/**
 * Player TV espejo de PlayerTV web: video a pantalla completa con controles
 * propios (sin controlador nativo): top-bar (volver + píldora de resolución +
 * título), transporte central (−10s, play/pausa grande, +10s, siguiente
 * episodio si hay), píldora de calidad con panel (Automático + niveles con
 * bitrate real del manifiesto), seekbar roja con tiempos y título centrado, e
 * iconos (mute, subtítulos, ajustes, salir). 100% D-pad: foco inicial en
 * play/pausa, auto-ocultado tras 4s sin teclas, cualquier tecla muestra.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun PlayerTvScreen(
    state: PlayerUiState,
    onIntent: (PlayerIntent) -> Unit,
    onBack: () -> Unit = {},
) {
    val focusRequester = remember { FocusRequester() }
    val playFocus = remember { FocusRequester() }
    val gearFocus = remember { FocusRequester() }
    val panelFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    when (state) {
        is PlayerUiState.Loading -> MiteveLoadingTv()
        is PlayerUiState.Error -> MiteveErrorTv(
            message = state.message,
            onRetry = { onIntent(PlayerIntent.Retry) },
            focusRequester = focusRequester,
        )
        is PlayerUiState.Ready -> {
            PlayerTvReady(
                state = state,
                onIntent = onIntent,
                onBack = onBack,
                playFocus = playFocus,
                gearFocus = gearFocus,
                panelFocus = panelFocus,
            )
            LaunchedEffect(Unit) {
                playFocus.requestFocus()
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun PlayerTvReady(
    state: PlayerUiState.Ready,
    onIntent: (PlayerIntent) -> Unit,
    onBack: () -> Unit,
    playFocus: FocusRequester,
    gearFocus: FocusRequester,
    panelFocus: FocusRequester,
) {
    val player = state.player
    var posMs by remember(player) { mutableStateOf(player?.currentPosition ?: 0L) }
    var durMs by remember(player) { mutableStateOf(player?.duration?.takeIf { it > 0 } ?: 0L) }
    var bufferedPct by remember(player) { mutableStateOf(player?.bufferedPercentage ?: 0) }
    var waiting by remember(player) { mutableStateOf(false) }
    var muted by rememberSaveable { mutableStateOf(false) }
    var controlsVisible by remember { mutableStateOf(true) }
    var interaction by remember { mutableIntStateOf(0) }
    var qualityOpen by remember { mutableStateOf(false) }

    var showSkip by remember(state.skipIntro) { mutableStateOf(false) }
    var showCredits by remember(state.skipCredits) { mutableStateOf(false) }
    LaunchedEffect(player) {
        while (true) {
            val p = player
            if (p != null) {
                posMs = p.currentPosition
                durMs = p.duration.takeIf { it > 0 } ?: 0L
                bufferedPct = p.bufferedPercentage
                waiting = p.isLoading
            }
            delay(500)
        }
    }
    state.skipIntro?.let { range ->
        LaunchedEffect(range, player) {
            while (true) {
                val pos = player?.currentPosition ?: 0
                showSkip = pos in range.first * 1000..range.second * 1000
                delay(500)
            }
        }
    }
    state.skipCredits?.let { begin ->
        LaunchedEffect(begin, player) {
            while (true) {
                val pos = player?.currentPosition ?: 0
                showCredits = pos >= begin * 1000
                delay(500)
            }
        }
    }
    // Auto-ocultar: solo reproduciendo, sin panel abierto ni fin visible.
    LaunchedEffect(interaction, state.isPlaying, qualityOpen, state.ended) {
        if (!state.isPlaying || qualityOpen || state.ended) {
            controlsVisible = true
            return@LaunchedEffect
        }
        delay(HIDE_DELAY_MS)
        controlsVisible = false
    }
    LaunchedEffect(qualityOpen) {
        if (qualityOpen) {
            panelFocus.requestFocus()
        }
    }

    fun seekBy(deltaMs: Long) {
        val p = player ?: return
        val d = p.duration.takeIf { it > 0 } ?: return
        p.seekTo((p.currentPosition + deltaMs).coerceIn(0, d))
        posMs = p.currentPosition
    }

    val overlayAlpha = if (controlsVisible) 1f else 0f
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            // Cualquier tecla muestra los controles; BACK con el panel
            // abierto lo cierra en vez de salir.
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) {
                    return@onPreviewKeyEvent false
                }
                controlsVisible = true
                interaction++
                if (qualityOpen && (event.key == Key.Back || event.key == Key.Escape)) {
                    qualityOpen = false
                    gearFocus.requestFocus()
                    true
                } else {
                    false
                }
            },
    ) {
        AndroidView(
            factory = { context ->
                PlayerView(context).apply {
                    this.player = state.player
                    // Controles propios estilo web: sin controlador nativo
                    // (sin volumen/PiP/fullscreen nativos).
                    useController = false
                }
            },
            update = { view ->
                if (view.player !== state.player) {
                    view.player = state.player
                }
            },
            onRelease = { view ->
                view.player = null
            },
            modifier = Modifier.fillMaxSize(),
        )
        if (!state.ended) {
            // ── TOP BAR: volver + píldora resolución + título ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            0f to BackgroundDark.copy(alpha = 0.85f),
                            1f to Color.Transparent,
                        ),
                    )
                    .padding(
                        horizontal = TvDimens.safeAreaHorizontal,
                        vertical = TvDimens.safeAreaVertical,
                    )
                    .alpha(overlayAlpha),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TvPlayerIconButton(
                    onClick = onBack,
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ResolutionPill(player = player, quality = state.quality)
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = state.content.title,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = OnBackgroundDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                        )
                        if (state.season > 0) {
                            Text(
                                text = "T${state.season} E${state.episode}",
                                style = MaterialTheme.typography.bodySmall.copy(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic),
                                color = Gray400,
                                textAlign = TextAlign.End,
                            )
                        }
                    }
                }
            }
            // ── SKIP: siempre visible (como la web), lateral derecho ──
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = TvDimens.safeAreaHorizontal),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.End,
            ) {
                if (showSkip) {
                    Button(
                        onClick = { onIntent(PlayerIntent.SkipIntro) },
                        colors = ButtonDefaults.colors(
                            containerColor = AccentRed,
                            contentColor = OnBackgroundDark,
                            focusedContainerColor = OnBackgroundDark,
                            focusedContentColor = BackgroundDark,
                        ),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                        modifier = Modifier.heightIn(min = 52.dp),
                    ) {
                        Text(text = "Omitir intro", style = MaterialTheme.typography.titleMedium)
                    }
                }
                if (showCredits && state.nextEpisode != null) {
                    Button(
                        onClick = { onIntent(PlayerIntent.PlayNext) },
                        colors = ButtonDefaults.colors(
                            containerColor = AccentRed,
                            contentColor = OnBackgroundDark,
                            focusedContainerColor = OnBackgroundDark,
                            focusedContentColor = BackgroundDark,
                        ),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                        modifier = Modifier.heightIn(min = 52.dp),
                    ) {
                        Text(text = "Siguiente episodio", style = MaterialTheme.typography.titleMedium)
                    }
                } else if (showCredits) {
                    Button(
                        onClick = { onIntent(PlayerIntent.SkipCredits) },
                        colors = ButtonDefaults.colors(
                            containerColor = AccentRed,
                            contentColor = OnBackgroundDark,
                            focusedContainerColor = OnBackgroundDark,
                            focusedContentColor = BackgroundDark,
                        ),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                        modifier = Modifier.heightIn(min = 52.dp),
                    ) {
                        Text(text = "Saltar créditos", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
            // ── BOTTOM: panel calidad + seekbar + tiempos/título + controles ──
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            1f to BackgroundDark.copy(alpha = 0.95f),
                        ),
                    )
                    .padding(
                        start = TvDimens.safeAreaHorizontal,
                        end = TvDimens.safeAreaHorizontal,
                        bottom = TvDimens.safeAreaVertical,
                    )
                    .alpha(overlayAlpha),
            ) {
                if (qualityOpen) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.TopEnd,
                    ) {
                        QualityPanel(
                            quality = state.quality,
                            player = player,
                            panelFocus = panelFocus,
                            onSelect = {
                                onIntent(PlayerIntent.SelectQuality(it))
                                qualityOpen = false
                                gearFocus.requestFocus()
                            },
                        )
                    }
                }
                TvSeekBar(
                    posMs = posMs,
                    durMs = durMs,
                    bufferedPct = bufferedPct,
                    onSeekBy = ::seekBy,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = fmtTime(posMs),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = OnBackgroundDark,
                    )
                    Text(
                        text = state.content.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = White90,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp),
                    )
                    Text(
                        text = fmtTime(durMs),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Gray400,
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                ) {
                    // Transporte central: −10s, play grande, +10s (+siguiente).
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TvPlayerIconButton(
                            onClick = { seekBy(-SEEK_MS) },
                            imageVector = Icons.Filled.Replay10,
                            contentDescription = "Retroceder 10 segundos",
                        )
                        var playFocused by remember { mutableStateOf(false) }
                        Button(
                            onClick = { onIntent(PlayerIntent.TogglePlay) },
                            colors = ButtonDefaults.colors(
                                containerColor = if (playFocused) OnBackgroundDark else AccentRed,
                                contentColor = if (playFocused) BackgroundDark else OnBackgroundDark,
                                focusedContainerColor = OnBackgroundDark,
                                focusedContentColor = BackgroundDark,
                            ),
                            contentPadding = PaddingValues(20.dp),
                            modifier = Modifier
                                .size(72.dp)
                                .focusRequester(playFocus)
                                .onFocusChanged { playFocused = it.isFocused },
                        ) {
                            androidx.compose.material3.Icon(
                                imageVector = if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (state.isPlaying) "Pausar" else "Reproducir",
                                tint = if (playFocused) BackgroundDark else OnBackgroundDark,
                                modifier = Modifier.size(40.dp),
                            )
                        }
                        TvPlayerIconButton(
                            onClick = { seekBy(SEEK_MS) },
                            imageVector = Icons.Filled.Forward10,
                            contentDescription = "Adelantar 10 segundos",
                        )
                        if (state.nextEpisode != null) {
                            TvPlayerIconButton(
                                onClick = { onIntent(PlayerIntent.PlayNext) },
                                imageVector = Icons.Filled.FastForward,
                                contentDescription = "Siguiente episodio",
                            )
                        }
                    }
                    // Iconos derecha: mute, subtítulos, ajustes, salir.
                    Row(
                        modifier = Modifier.align(Alignment.CenterEnd),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        TvPlayerIconButton(
                            onClick = {
                                val p = player ?: return@TvPlayerIconButton
                                muted = !muted
                                p.volume = if (muted) 0f else 1f
                            },
                            imageVector = if (muted) {
                                Icons.AutoMirrored.Filled.VolumeOff
                            } else {
                                Icons.AutoMirrored.Filled.VolumeUp
                            },
                            contentDescription = if (muted) "Activar sonido" else "Silenciar",
                        )
                        TvPlayerIconButton(
                            onClick = { onIntent(PlayerIntent.ToggleSubtitles) },
                            imageVector = Icons.Filled.ClosedCaption,
                            contentDescription = "Subtítulos",
                            dimmed = !state.subtitlesEnabled,
                        )
                        TvPlayerIconButton(
                            onClick = { qualityOpen = !qualityOpen },
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Calidad de video",
                            focusRequester = gearFocus,
                        )
                        TvPlayerIconButton(
                            onClick = onBack,
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Salir",
                        )
                    }
                }
            }
            if (waiting) {
                CircularProgressIndicator(
                    color = OnBackgroundDark,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        } else {
            PlayerTvEnded(
                state = state,
                onIntent = onIntent,
                onBack = onBack,
            )
        }
    }
}

/** Botón de icono del player: reposo transparente, foco blanco (regla app). */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun TvPlayerIconButton(
    onClick: () -> Unit,
    imageVector: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    dimmed: Boolean = false,
    iconSize: androidx.compose.ui.unit.Dp = 28.dp,
) {
    var focused by remember { mutableStateOf(false) }
    Button(
        onClick = onClick,
        colors = ButtonDefaults.colors(
            containerColor = if (focused) OnBackgroundDark else Color.Transparent,
            contentColor = if (focused) BackgroundDark else OnBackgroundDark,
            focusedContainerColor = OnBackgroundDark,
            focusedContentColor = BackgroundDark,
        ),
        contentPadding = PaddingValues(12.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .onFocusChanged { focused = it.isFocused }
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier),
    ) {
        androidx.compose.material3.Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = if (focused) {
                BackgroundDark
            } else if (dimmed) {
                Gray400
            } else {
                OnBackgroundDark
            },
            modifier = Modifier.size(iconSize),
        )
    }
}

/** Píldora de resolución real (formato de video en reproducción). */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun ResolutionPill(
    player: ExoPlayer?,
    quality: QualityOption,
) {
    val height = currentVideoHeight(player)
    val label = when {
        height >= 1080 -> "FHD"
        height >= 720 -> "HD"
        height > 0 -> "SD"
        quality == QualityOption.SD -> "SD"
        quality == QualityOption.HD -> "HD"
        else -> "AUTO"
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .border(1.dp, Gray400, RoundedCornerShape(50))
            .background(BackgroundDark.copy(alpha = 0.5f))
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = OnBackgroundDark,
        )
    }
}

/** Panel CALIDAD DE VIDEO: Automático + niveles con bitrate real del manifiesto. */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun QualityPanel(
    quality: QualityOption,
    player: ExoPlayer?,
    panelFocus: FocusRequester,
    onSelect: (QualityOption) -> Unit,
) {
    val autoLabel = when (val h = currentVideoHeight(player)) {
        in 1080..Int.MAX_VALUE -> "FHD"
        in 720..1079 -> "HD"
        in 1..719 -> "SD"
        else -> "Auto"
    }
    Column(
        modifier = Modifier
            .width(320.dp)
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, Gray400.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .background(BackgroundDark.copy(alpha = 0.95f))
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.End,
    ) {
        Text(
            text = "CALIDAD DE VIDEO",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = Gray400,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
        )
        QualityRow(
            label = "Automático",
            right = autoLabel,
            active = quality == QualityOption.AUTO,
            focusRequester = panelFocus,
            onClick = { onSelect(QualityOption.AUTO) },
        )
        QualityRow(
            label = QualityOption.SD.label,
            right = optionBitrate(player, QualityOption.SD) ?: "",
            active = quality == QualityOption.SD,
            onClick = { onSelect(QualityOption.SD) },
        )
        QualityRow(
            label = QualityOption.HD.label,
            right = optionBitrate(player, QualityOption.HD) ?: "",
            active = quality == QualityOption.HD,
            onClick = { onSelect(QualityOption.HD) },
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun QualityRow(
    label: String,
    right: String,
    active: Boolean,
    onClick: () -> Unit,
    focusRequester: FocusRequester? = null,
) {
    var focused by remember { mutableStateOf(false) }
    Button(
        onClick = onClick,
        colors = ButtonDefaults.colors(
            containerColor = if (focused) OnBackgroundDark else Color.Transparent,
            contentColor = if (focused) BackgroundDark else OnBackgroundDark,
            focusedContainerColor = OnBackgroundDark,
            focusedContentColor = BackgroundDark,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused }
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier),
    ) {
        Text(
            text = if (active) "●" else "○",
            color = if (active) {
                AccentRed
            } else if (focused) {
                BackgroundDark
            } else {
                Gray400
            },
            modifier = Modifier.padding(end = 12.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
            ),
            modifier = Modifier.weight(1f),
        )
        if (right.isNotBlank()) {
            Text(
                text = right,
                style = MaterialTheme.typography.bodySmall,
                color = if (focused) BackgroundDark else Gray400,
            )
        }
    }
}

/** Seekbar roja con thumb siempre visible; D-pad ←/→ salta ∓10s. */
@Composable
private fun TvSeekBar(
    posMs: Long,
    durMs: Long,
    bufferedPct: Int,
    onSeekBy: (Long) -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val progress = if (durMs > 0) (posMs.toFloat() / durMs).coerceIn(0f, 1f) else 0f
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .focusable()
            .onFocusChanged { focused = it.isFocused }
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) {
                    return@onPreviewKeyEvent false
                }
                when (event.key) {
                    Key.DirectionLeft -> {
                        onSeekBy(-SEEK_MS)
                        true
                    }
                    Key.DirectionRight -> {
                        onSeekBy(SEEK_MS)
                        true
                    }
                    else -> false
                }
            }
            .border(
                width = if (focused) 2.dp else 0.dp,
                color = if (focused) OnBackgroundDark else Color.Transparent,
                shape = RoundedCornerShape(8.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(OnBackgroundDark.copy(alpha = 0.15f)),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(bufferedPct.coerceIn(0, 100) / 100f)
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(OnBackgroundDark.copy(alpha = 0.25f))
                .align(Alignment.CenterStart),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceAtLeast(0.001f))
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(AccentRed)
                .align(Alignment.CenterStart),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceAtLeast(0.001f))
                .align(Alignment.CenterStart),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(RoundedCornerShape(50))
                    .background(OnBackgroundDark),
            )
        }
    }
}

private fun currentVideoHeight(player: ExoPlayer?): Int {
    val tracks = player?.currentTracks ?: return 0
    for (g in 0 until tracks.groups.size) {
        val group = tracks.groups[g]
        for (i in 0 until group.length) {
            val format = group.getTrackFormat(i)
            if ((format.sampleMimeType ?: "").startsWith("video")) {
                if (format.height > 0) {
                    return format.height
                }
            }
        }
    }
    return 0
}

private fun optionBitrate(player: ExoPlayer?, option: QualityOption): String? {
    if (player == null || option == QualityOption.AUTO) {
        return null
    }
    var best = -1
    player.currentTracks.groups.forEach { group ->
        repeat(group.length) { i ->
            val format = group.getTrackFormat(i)
            if ((format.sampleMimeType ?: "").startsWith("video")) {
                val h = format.height
                val matches = if (option == QualityOption.SD) h in 1..480 else h in 481..720
                if (matches && format.bitrate > best) {
                    best = format.bitrate
                }
            }
        }
    }
    return if (best > 0) "%.1f Mbps".format(best / 1e6) else null
}

private fun fmtTime(ms: Long): String {
    val total = (ms / 1000).coerceAtLeast(0)
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (h > 0) {
        "%d:%02d:%02d".format(h, m, s)
    } else {
        "%02d:%02d".format(m, s)
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun PlayerTvEnded(
    state: PlayerUiState.Ready,
    onIntent: (PlayerIntent) -> Unit,
    onBack: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .tvSafeArea(),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Fin de ${state.content.title}",
                style = MaterialTheme.typography.headlineSmall,
                color = OnBackgroundDark,
            )
            if (state.autoplayIn != null && state.nextEpisode != null) {
                Text(
                    text = "Siguiente episodio en ${state.autoplayIn}…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnBackgroundDark,
                    modifier = Modifier.padding(top = 8.dp),
                )
                Button(
                    onClick = { onIntent(PlayerIntent.PlayNext) },
                    colors = ButtonDefaults.colors(
                        containerColor = AccentRed,
                        contentColor = OnBackgroundDark,
                        focusedContainerColor = OnBackgroundDark,
                        focusedContentColor = BackgroundDark,
                    ),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .heightIn(min = 52.dp),
                ) {
                    Text(
                        text = "Ver ahora",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            } else if (state.nextEpisode != null) {
                Button(
                    onClick = { onIntent(PlayerIntent.PlayNext) },
                    colors = ButtonDefaults.colors(
                        containerColor = AccentRed,
                        contentColor = OnBackgroundDark,
                        focusedContainerColor = OnBackgroundDark,
                        focusedContentColor = BackgroundDark,
                    ),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .heightIn(min = 52.dp),
                ) {
                    Text(
                        text = "Siguiente episodio",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
            OutlinedButton(
                onClick = { onIntent(PlayerIntent.TogglePlay) },
                colors = OutlinedButtonDefaults.colors(
                    containerColor = Color.Transparent,
                    contentColor = OnBackgroundDark,
                    focusedContainerColor = OnBackgroundDark,
                    focusedContentColor = BackgroundDark,
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                modifier = Modifier
                    .padding(top = 8.dp)
                    .heightIn(min = 52.dp),
            ) {
                Text(
                    text = "Ver de nuevo",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            OutlinedButton(
                onClick = onBack,
                colors = OutlinedButtonDefaults.colors(
                    containerColor = Color.Transparent,
                    contentColor = OnBackgroundDark,
                    focusedContainerColor = OnBackgroundDark,
                    focusedContentColor = BackgroundDark,
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                modifier = Modifier
                    .padding(top = 8.dp)
                    .heightIn(min = 52.dp),
            ) {
                Text(
                    text = "Volver",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Preview(showBackground = true, device = "id:tv_1080p")
@Composable
private fun PlayerTvScreenPreview() {
    TvMiteveTheme {
        PlayerTvScreen(
            state = PlayerUiState.Ready(
                content = Content(
                    id = "1",
                    title = "Preview title",
                    artworkUrl = "",
                    playbackUrl = "",
                ),
                isPlaying = false,
                player = null,
            ),
            onIntent = {},
        )
    }
}
