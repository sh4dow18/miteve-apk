package app.miteve.presentation.feature.player

import android.app.Activity
import android.content.pm.ActivityInfo
import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import app.miteve.core.ui.components.MiteveResolutionPill
import app.miteve.core.ui.components.MiteveSecondaryButton
import app.miteve.core.ui.components.MiteveSelectChip
import app.miteve.core.ui.components.MobileResolution
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.MiteveDimens
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.White90
import app.miteve.domain.model.Content
import kotlinx.coroutines.delay

private const val SEEK_MS = 10_000L
private const val HIDE_DELAY_MS = 4_000L
/** Stall real: buffer vacío sostenido más que esto antes de mostrar la ruedita. */
private const val STALL_DEBOUNCE_MS = 800L

@Composable
fun PlayerEntryPoint(
    contentId: String,
    isTv: Boolean,
    onBack: () -> Unit,
    onNextEpisode: (season: Int, episode: Int) -> Unit,
    viewModel: PlayerViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(isTv) {
        viewModel.setTvMode(isTv)
    }
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is PlayerEvent.Next -> onNextEpisode(event.season, event.episode)
            }
        }
    }
    DisposableEffect(viewModel) {
        if (!isTv) {
            viewModel.pipEnter()
        }
        onDispose {
            if (!isTv) {
                viewModel.pipExit()
            }
        }
    }
    if (isTv) {
        PlayerTvScreen(
            state = state,
            onIntent = viewModel::onIntent,
            onBack = onBack,
        )
    } else {
        PlayerMobileScreen(
            state = state,
            onIntent = viewModel::onIntent,
            onBack = onBack,
        )
    }
}

/**
 * Player móvil espejo del TV con estética táctil: video a pantalla completa
 * con controles propios (top-bar con volver + píldora de resolución real +
 * título, transporte con play/∓10s/CC/ajustes, seekbar roja), spinner solo
 * en carga/seek/stall (no en cada fetch DASH), omitir intro/créditos con
 * autoskip del perfil, y `Seeked` explícito al seekear. PiP intacto.
 */
@Composable
fun PlayerMobileScreen(
    state: PlayerUiState,
    onIntent: (PlayerIntent) -> Unit,
    onBack: () -> Unit = {},
) {
    when (state) {
        is PlayerUiState.Loading -> LoadingBox()
        is PlayerUiState.Error -> PlayerError(
            message = state.message,
            onRetry = { onIntent(PlayerIntent.Retry) },
        )
        is PlayerUiState.Ready -> {
            PlayerMobileReady(
                state = state,
                onIntent = onIntent,
                onBack = onBack,
            )
        }
    }
}

@Composable
private fun PlayerMobileReady(
    state: PlayerUiState.Ready,
    onIntent: (PlayerIntent) -> Unit,
    onBack: () -> Unit,
) {
    val player = state.player
    var posMs by remember(player) { mutableStateOf(player?.currentPosition ?: 0L) }
    var durMs by remember(player) { mutableStateOf(player?.duration?.takeIf { it > 0 } ?: 0L) }
    var videoH by remember(player) { mutableStateOf(player?.videoFormat?.height ?: 0) }
    // Ruedita SOLO en: carga inicial, seek/skip explícito y stall real.
    // `isLoading` de ExoPlayer es true en cada fetch de segmentos DASH.
    var seeking by remember(player) { mutableStateOf(true) }
    var waiting by remember(player) { mutableStateOf(true) }
    var stallSince by remember(player) { mutableStateOf(0L) }
    var stalled by remember(player) { mutableStateOf(false) }
    var controlsVisible by remember { mutableStateOf(true) }
    var interaction by remember { mutableStateOf(0) }
    var showQuality by remember { mutableStateOf(false) }
    var scrubMs by remember(player) { mutableStateOf<Long?>(null) }
    var showSkip by remember(state.skipIntro) { mutableStateOf(false) }
    var showCredits by remember(state.skipCredits) { mutableStateOf(false) }
    var muted by rememberSaveable { mutableStateOf(false) }
    var bufferedPct by remember(player) { mutableStateOf(player?.bufferedPercentage ?: 0) }
    // Orientación móvil: portrait en toda la app salvo el player, que fuerza
    // landscape al entrar y restaura portrait al salir (solo móvil; el
    // manifiesto ya fija portrait en MobileActivity).
    val context = LocalContext.current
    DisposableEffect(Unit) {
        val activity = context as? Activity
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                videoH = videoSize.height
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    seeking = false
                }
            }

            override fun onRenderedFirstFrame() {
                seeking = false
            }
        }
        player?.addListener(listener)
        videoH = player?.videoFormat?.height ?: 0
        onDispose { player?.removeListener(listener) }
    }
    LaunchedEffect(player) {
        while (true) {
            val p = player
            if (p != null) {
                posMs = p.currentPosition
                durMs = p.duration.takeIf { it > 0 } ?: 0L
                bufferedPct = p.bufferedPercentage
                p.videoFormat?.height?.takeIf { it > 0 }?.let { videoH = it }
                val emptyBuffer = p.playbackState == Player.STATE_BUFFERING &&
                    p.bufferedPercentage <= 0
                if (emptyBuffer) {
                    val now = SystemClock.elapsedRealtime()
                    if (stallSince == 0L) stallSince = now
                    stalled = now - stallSince > STALL_DEBOUNCE_MS
                } else {
                    stallSince = 0L
                    stalled = false
                }
                waiting = seeking || stalled
            }
            delay(500)
        }
    }
    state.skipIntro?.let { range ->
        LaunchedEffect(range, player) {
            while (true) {
                val pos = player?.currentPosition ?: 0
                val inRange = pos in range.first * 1000..range.second * 1000
                // Con autoskip el salto es automático (espejo TV); si no, botón.
                showSkip = inRange && !state.autoSkip
                if (inRange && state.autoSkip) {
                    onIntent(PlayerIntent.SkipIntro)
                }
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
    // Auto-ocultar: solo reproduciendo, sin panel ni fin visible.
    LaunchedEffect(interaction, state.isPlaying, showQuality, state.ended) {
        if (!state.isPlaying || showQuality || state.ended) {
            controlsVisible = true
            return@LaunchedEffect
        }
        delay(HIDE_DELAY_MS)
        controlsVisible = false
    }

    fun seekBy(deltaMs: Long) {
        val p = player ?: return
        val d = p.duration.takeIf { it > 0 } ?: return
        seeking = true
        p.seekTo((p.currentPosition + deltaMs).coerceIn(0, d))
        posMs = p.currentPosition
        onIntent(PlayerIntent.Seeked)
    }

    val shownPosMs = scrubMs ?: posMs
    val overlayAlpha = if (controlsVisible) 1f else 0f
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
            ) {
                controlsVisible = true
                interaction++
            },
    ) {
        AndroidView(
            factory = { context ->
                PlayerView(context).apply {
                    this.player = state.player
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
            // ── TOP BAR con scrim: volver + título + píldora de resolución ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            0f to BackgroundDark.copy(alpha = 0.85f),
                            1f to Color.Transparent,
                        ),
                    )
                    .statusBarsPadding()
                    .padding(
                        horizontal = MiteveDimens.ScreenPaddingPhone,
                        vertical = 12.dp,
                    )
                    .alpha(overlayAlpha),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = OnBackgroundDark,
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = state.content.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = OnBackgroundDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                    if (state.season > 0) {
                        val epTitle = state.episodeTitle.takeIf { it.isNotBlank() }
                        Text(
                            text = if (epTitle != null) {
                                "T${state.season} E${state.episode} · $epTitle"
                            } else {
                                "T${state.season} E${state.episode}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Gray400,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                MiteveResolutionPill(resolution = state.mobileResolution(videoH))
            }
            // ── SKIP anclado a la derecha sobre la seekbar, fuera del auto-hide ──
            if (showSkip || showCredits) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(
                            horizontal = MiteveDimens.ScreenPaddingPhone,
                            vertical = 8.dp,
                        ),
                    horizontalArrangement = Arrangement.End,
                ) {
                    if (showSkip) {
                        MiteveSecondaryButton(
                            text = "Omitir intro",
                            onClick = {
                                seeking = true
                                onIntent(PlayerIntent.SkipIntro)
                            },
                        )
                    }
                    if (showCredits && state.nextEpisode != null) {
                        MiteveSecondaryButton(
                            text = "Siguiente episodio",
                            onClick = { onIntent(PlayerIntent.PlayNext) },
                        )
                    } else if (showCredits) {
                        MiteveSecondaryButton(
                            text = "Saltar créditos",
                            onClick = {
                                seeking = true
                                onIntent(PlayerIntent.SkipCredits)
                            },
                        )
                    }
                }
            }
            // ── BOTTOM: transporte + seekbar con buffer/preview + tiempos ──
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
                    .navigationBarsPadding()
                    .padding(
                        horizontal = MiteveDimens.ScreenPaddingPhone,
                        vertical = 12.dp,
                    )
                    .alpha(overlayAlpha),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = { onIntent(PlayerIntent.TogglePlay) },
                    ) {
                        Icon(
                            imageVector = if (state.isPlaying) {
                                Icons.Filled.Pause
                            } else {
                                Icons.Filled.PlayArrow
                            },
                            contentDescription = if (state.isPlaying) "Pausar" else "Reproducir",
                            tint = OnBackgroundDark,
                        )
                    }
                    IconButton(onClick = { seekBy(-SEEK_MS) }) {
                        Icon(
                            imageVector = Icons.Filled.Replay10,
                            contentDescription = "Retroceder 10 segundos",
                            tint = OnBackgroundDark,
                        )
                    }
                    IconButton(onClick = { seekBy(SEEK_MS) }) {
                        Icon(
                            imageVector = Icons.Filled.Forward10,
                            contentDescription = "Adelantar 10 segundos",
                            tint = OnBackgroundDark,
                        )
                    }
                    if (state.nextEpisode != null) {
                        IconButton(onClick = { onIntent(PlayerIntent.PlayNext) }) {
                            Icon(
                                imageVector = Icons.Filled.FastForward,
                                contentDescription = "Siguiente episodio",
                                tint = OnBackgroundDark,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(
                        onClick = {
                            val p = player ?: return@IconButton
                            muted = !muted
                            p.volume = if (muted) 0f else 1f
                        },
                    ) {
                        Icon(
                            imageVector = if (muted) {
                                Icons.AutoMirrored.Filled.VolumeOff
                            } else {
                                Icons.AutoMirrored.Filled.VolumeUp
                            },
                            contentDescription = if (muted) "Activar sonido" else "Silenciar",
                            tint = OnBackgroundDark,
                        )
                    }
                    IconButton(onClick = { onIntent(PlayerIntent.ToggleSubtitles) }) {
                        CcIcon(
                            enabled = state.subtitlesEnabled,
                            tint = if (state.subtitlesEnabled) OnBackgroundDark else Gray400,
                        )
                    }
                    if (!state.isOffline) {
                        IconButton(onClick = { showQuality = true }) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "Calidad de video",
                                tint = OnBackgroundDark,
                            )
                        }
                    }
                }
                // Burbuja de preview estilo TV ("▶ mm:ss") al hacer scrub.
                if (scrubMs != null) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        val weight = if (durMs > 0) {
                            (scrubMs!!.toFloat() / durMs).coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                        if (weight > 0f) {
                            Spacer(modifier = Modifier.weight(weight))
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(BackgroundDark.copy(alpha = 0.9f))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = "▶ ${fmtTime(scrubMs!!)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnBackgroundDark,
                                maxLines = 1,
                            )
                        }
                        if (weight < 1f) {
                            Spacer(modifier = Modifier.weight(1f - weight))
                        }
                    }
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                ) {
                    // Pista base + buffer (equivalente táctil de la seekbar TV).
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(OnBackgroundDark.copy(alpha = 0.15f)),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(bufferedPct.coerceIn(0, 100) / 100f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(OnBackgroundDark.copy(alpha = 0.25f))
                            .align(Alignment.CenterStart),
                    )
                    Slider(
                        value = if (durMs > 0) {
                            (shownPosMs.toFloat() / durMs).coerceIn(0f, 1f)
                        } else {
                            0f
                        },
                        onValueChange = { fraction ->
                            if (durMs > 0) {
                                scrubMs = (fraction * durMs).toLong()
                            }
                        },
                        onValueChangeFinished = {
                            val target = scrubMs
                            scrubMs = null
                            if (target != null && durMs > 0) {
                                seeking = true
                                player?.seekTo(target.coerceIn(0, durMs))
                                posMs = target
                                onIntent(PlayerIntent.Seeked)
                            }
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = OnBackgroundDark,
                            activeTrackColor = AccentRed,
                            inactiveTrackColor = Color.Transparent,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    Text(
                        text = fmtTime(shownPosMs),
                        style = MaterialTheme.typography.bodySmall,
                        color = White90,
                    )
                    Text(
                        text = state.content.title,
                        style = MaterialTheme.typography.bodySmall,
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
                        style = MaterialTheme.typography.bodySmall,
                        color = Gray400,
                    )
                }
            }
            if (waiting) {
                CircularProgressIndicator(
                    color = OnBackgroundDark,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        } else {
            EndTimeOverlay(
                title = state.content.title,
                autoplayIn = state.autoplayIn,
                hasNext = state.nextEpisode != null,
                onReplay = { onIntent(PlayerIntent.TogglePlay) },
                onNext = { onIntent(PlayerIntent.PlayNext) },
                onBack = onBack,
            )
        }
        if (showQuality) {
            QualityDialogMobile(
                quality = state.quality,
                player = player,
                onSelect = {
                    onIntent(PlayerIntent.SelectQuality(it))
                    showQuality = false
                },
                onToggleSubtitles = { onIntent(PlayerIntent.ToggleSubtitles) },
                subtitlesEnabled = state.subtitlesEnabled,
                onDismiss = { showQuality = false },
            )
        }
    }
}

/** CC con slash diagonal cuando los subtítulos están desactivados (ref web). */
@Composable
private fun CcIcon(
    enabled: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Icon(
            imageVector = Icons.Filled.ClosedCaption,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.fillMaxSize(),
        )
        if (!enabled) {
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                drawLine(
                    color = tint,
                    start = androidx.compose.ui.geometry.Offset(0f, 0f),
                    end = androidx.compose.ui.geometry.Offset(size.width, size.height),
                    strokeWidth = size.minDimension / 7f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                )
            }
        }
    }
}

private fun PlayerUiState.Ready.mobileResolution(renderedHeight: Int): MobileResolution = when {
    renderedHeight >= 720 -> MobileResolution.FULL_HD
    renderedHeight > 0 -> MobileResolution.SD
    quality == QualityOption.HD -> MobileResolution.FULL_HD
    quality == QualityOption.SD -> MobileResolution.SD
    else -> MobileResolution.AUTO
}

@Composable
private fun QualityDialogMobile(
    quality: QualityOption,
    player: ExoPlayer?,
    onSelect: (QualityOption) -> Unit,
    onToggleSubtitles: () -> Unit,
    subtitlesEnabled: Boolean,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Calidad y subtítulos") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                QualityOption.entries.forEach { option ->
                    MiteveSelectChip(
                        selected = option == quality,
                        onClick = { onSelect(option) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = option.label + if (option == quality) " ✓" else "",
                            modifier = Modifier.weight(1f),
                        )
                        mobileOptionBitrate(player, option)?.let { bitrate ->
                            Text(
                                text = bitrate,
                                style = MaterialTheme.typography.bodySmall,
                                color = Gray400,
                            )
                        }
                    }
                }
                androidx.compose.material3.TextButton(onClick = onToggleSubtitles) {
                    Text(
                        text = if (subtitlesEnabled) {
                            "Subtítulos: activados ✓"
                        } else {
                            "Subtítulos: desactivados"
                        },
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text(text = "Cerrar")
            }
        },
    )
}

/**
 * Bitrate real del manifiesto espejo de TV: SD = variante más baja, HD =
 * mejor bitrate sin pasar el tope táctil (720p, no 1080p de TV).
 */
private fun mobileOptionBitrate(player: ExoPlayer?, option: QualityOption): String? {
    if (player == null || option == QualityOption.AUTO) {
        return null
    }
    var sdHeight = Int.MAX_VALUE
    var sdBitrate = -1
    var hdBitrate = -1
    player.currentTracks.groups.forEach { group ->
        repeat(group.length) { i ->
            val format = group.getTrackFormat(i)
            if ((format.sampleMimeType ?: "").startsWith("video") && format.height > 0) {
                if (format.height < sdHeight ||
                    (format.height == sdHeight && format.bitrate > 0 && (sdBitrate < 0 || format.bitrate < sdBitrate))
                ) {
                    sdHeight = format.height
                    sdBitrate = format.bitrate
                }
                if (format.height <= 720 && format.bitrate > hdBitrate) {
                    hdBitrate = format.bitrate
                }
            }
        }
    }
    val best = if (option == QualityOption.SD) sdBitrate else hdBitrate
    return if (best > 0) "%.1f Mbps".format(best / 1e6) else null
}

@Composable
private fun LoadingBox() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
fun PlayerError(
    message: String,
    onRetry: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.material3.Button(onClick = onRetry) {
            androidx.compose.material3.Text(text = message)
        }
    }
}

@Composable
private fun EndTimeOverlay(
    title: String,
    autoplayIn: Int?,
    hasNext: Boolean,
    onReplay: () -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "Fin de $title")
            if (autoplayIn != null && hasNext) {
                Text(
                    text = "Siguiente episodio en $autoplayIn…",
                    modifier = Modifier.padding(top = 8.dp),
                )
                androidx.compose.material3.Button(onClick = onNext, modifier = Modifier.padding(top = 8.dp)) {
                    Text(text = "Ver ahora")
                }
            } else if (hasNext) {
                androidx.compose.material3.Button(onClick = onNext, modifier = Modifier.padding(top = 12.dp)) {
                    Text(text = "Siguiente episodio")
                }
            }
            androidx.compose.material3.Button(onClick = onReplay, modifier = Modifier.padding(top = 8.dp)) {
                Text(text = "Ver de nuevo")
            }
            androidx.compose.material3.Button(onClick = onBack, modifier = Modifier.padding(top = 8.dp)) {
                Text(text = "Volver")
            }
        }
    }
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

@Preview(showBackground = true)
@Composable
private fun PlayerMobileScreenPreview() {
    MiteveTheme {
        PlayerMobileScreen(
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
