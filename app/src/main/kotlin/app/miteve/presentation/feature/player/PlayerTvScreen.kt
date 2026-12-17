package app.miteve.presentation.feature.player

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.View
import androidx.media3.common.text.CueGroup
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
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
import app.miteve.core.ui.components.SkeletonBox
import app.miteve.core.ui.components.SkeletonCircle
import app.miteve.core.ui.components.SkeletonPulse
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
/** Stall real: buffer vacío sostenido más que esto antes de mostrar la ruedita. */
private const val STALL_DEBOUNCE_MS = 800L

/** Azul Full HD / naranja SD de la web (blue-400 / amber-400). Solo TV. */
private val TvQualityBlue = Color(0xFF60A5FA)
private val TvQualityOrange = Color(0xFFFBBF24)

/**
 * Player TV espejo de PlayerTV web: video a pantalla completa con controles
 * propios (sin controlador nativo): top-bar (volver + píldora de resolución +
 * título), transporte a la izquierda (play, −10s, +10s, mute), píldora de
 * calidad REAL en reproducción (AUTO / SD naranja / Full HD azul) con panel
 * (Automático + SD + Full HD 1080p con bitrate real; SD = override a la
 * variante más baja del manifiesto, sin caps fijos que rompan el decoder),
 * seekbar roja con tiempos en los extremos y título centrado
 * pequeño, e iconos derecha (siguiente si hay, subtítulos, ajustes). 100%
 * D-pad: foco inicial en play, auto-ocultado tras 4s sin teclas, cualquier
 * tecla muestra; BACK sale (o cierra el panel si está abierto).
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
        is PlayerUiState.Loading -> TvPlayerLoadingSkeleton()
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

/**
 * Carga inicial con layout (no negro vacío): esqueleto decorativo sin
 * click/foco que espeja la chrome del Ready y mantiene el mismo spinner
 * centrado para que la transición a Ready no salte.
 */
@Composable
private fun TvPlayerLoadingSkeleton() {
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        SkeletonPulse {
            // TOP: misma safe-area que la top bar real.
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(
                        horizontal = TvDimens.safeAreaHorizontal,
                        vertical = TvDimens.safeAreaVertical,
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SkeletonCircle(size = 40.dp)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SkeletonBox(
                        modifier = Modifier.width(56.dp).height(24.dp),
                        cornerRadius = 12.dp,
                    )
                    SkeletonBox(
                        modifier = Modifier.width(140.dp).height(16.dp),
                        cornerRadius = 6.dp,
                    )
                }
            }
            // BOTTOM: seekbar en su caja de 40.dp + transporte (4 izq / 3 der).
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(
                        start = TvDimens.safeAreaHorizontal,
                        end = TvDimens.safeAreaHorizontal,
                        bottom = TvDimens.safeAreaVertical,
                    ),
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(40.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    SkeletonBox(
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        cornerRadius = 3.dp,
                    )
                }
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        repeat(4) { SkeletonCircle(size = 36.dp) }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        repeat(3) { SkeletonCircle(size = 36.dp) }
                    }
                }
            }
        }
        CircularProgressIndicator(
            color = OnBackgroundDark,
            modifier = Modifier.align(Alignment.Center),
        )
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
    var waiting by remember(player) { mutableStateOf(true) }
    // Ruedita SOLO en: carga inicial, seek/skip explícito y stall real.
    // `isLoading` de ExoPlayer es true en cada fetch de segmentos DASH
    // (de ahí el parpadeo cada ~6s): no se usa directo.
    var seeking by remember(player) { mutableStateOf(true) }
    var stallSince by remember(player) { mutableStateOf(0L) }
    var stalled by remember(player) { mutableStateOf(false) }
    var muted by rememberSaveable { mutableStateOf(false) }
    var controlsVisible by remember { mutableStateOf(true) }
    var interaction by remember { mutableIntStateOf(0) }
    var qualityOpen by remember { mutableStateOf(false) }
    val skipFocus = remember { FocusRequester() }
    // Height del formato de video RENDERIZADO ahora mismo (no el máximo del
    // set ABR): listener + valor inicial, con refresco en el sondeo.
    var videoH by remember(player) { mutableStateOf(player?.videoFormat?.height ?: 0) }
    // Scrub con preview (espejo web): ←/→ mueven una posición previa sin seek;
    // el seek real solo ocurre en CENTER o al soltar el foco. Mientras hay
    // preview, barra y tiempos reflejan la previa; al confirmar, seek.
    var scrubPreviewMs by remember(player) { mutableStateOf<Long?>(null) }
    // Texto del cue actual para subtítulos propios (ver abajo).
    var cueText by remember(player) { mutableStateOf<String?>(null) }
    val cueHandler = remember { Handler(Looper.getMainLooper()) }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                videoH = videoSize.height
            }

            override fun onCues(cueGroup: CueGroup) {
                val text = cueGroup.cues.mapNotNull { it.text?.toString() }
                    .takeLast(2).joinToString("\n").trim()
                    .takeIf { it.isNotEmpty() }
                cueHandler.post { cueText = text }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                // Seek o carga inicial resueltos: el player tiene datos.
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

    var showSkip by remember(state.skipIntro) { mutableStateOf(false) }
    var showCredits by remember(state.skipCredits) { mutableStateOf(false) }
    LaunchedEffect(player) {
        while (true) {
            val p = player
            if (p != null) {
                posMs = p.currentPosition
                durMs = p.duration.takeIf { it > 0 } ?: 0L
                bufferedPct = p.bufferedPercentage
                // Stall real = BUFFERING con buffer vacío sostenido; los
                // micro-cortes (<800ms) no muestran ruedita.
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
                p.videoFormat?.height?.takeIf { it > 0 }?.let { videoH = it }
            }
            delay(500)
        }
    }
    state.skipIntro?.let { range ->
        LaunchedEffect(range, player) {
            while (true) {
                val pos = player?.currentPosition ?: 0
                val inRange = pos in range.first * 1000..range.second * 1000
                // Con autoSkip el salto es automático (sin botón); usa los
                // mismos metadatos begin/end intro del episodio.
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
    // Foco automático al botón de skip visible (Omitir intro/resumen o
    // Siguiente episodio): el usuario solo pulsa CENTER. Al desaparecer o
    // ejecutarse, el foco vuelve a play/pausa (patrón del overlay).
    // No interfiere con el auto-hide (los skip van fuera del overlay con
    // alpha) ni con el autoskip por prefs (entonces no se muestran).
    LaunchedEffect(showSkip, showCredits, state.nextEpisode) {
        if (showSkip || showCredits) {
            skipFocus.requestFocus()
        } else {
            playFocus.requestFocus()
        }
    }
    // Auto-ocultar: solo reproduciendo, sin panel abierto ni fin visible. Si se
    // oculta con preview pendiente, se confirma (intención clara del usuario).
    LaunchedEffect(interaction, state.isPlaying, qualityOpen, state.ended) {
        if (!state.isPlaying || qualityOpen || state.ended) {
            controlsVisible = true
            return@LaunchedEffect
        }
        delay(HIDE_DELAY_MS)
        scrubPreviewMs?.let { target ->
            seeking = true
            player?.seekTo(target)
            posMs = target
            scrubPreviewMs = null
            onIntent(PlayerIntent.Seeked)
        }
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
        seeking = true
        p.seekTo((p.currentPosition + deltaMs).coerceIn(0, d))
        posMs = p.currentPosition
        onIntent(PlayerIntent.Seeked)
    }

    // Scrub con preview (espejo web): ←/→ mueven una posición previa sin seek;
    // el seek real solo ocurre en CENTER o al soltar el foco. Mientras hay
    // preview, barra y tiempos reflejan la previa; al confirmar, seek.
    fun scrubBy(deltaMs: Long) {
        val d = durMs.takeIf { it > 0 } ?: return
        scrubPreviewMs = ((scrubPreviewMs ?: posMs) + deltaMs).coerceIn(0, d)
    }
    fun commitScrub() {
        val target = scrubPreviewMs ?: return
        seeking = true
        player?.seekTo(target)
        posMs = target
        scrubPreviewMs = null
        onIntent(PlayerIntent.Seeked)
    }
    val shownPosMs = scrubPreviewMs ?: posMs

    // Velo de controles animado (250 ms): el degradado inferior y el
    // transporte se desvanecen juntos al auto-ocultarse, sin saltos.
    val overlayAlpha by animateFloatAsState(
        targetValue = if (controlsVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 250),
        label = "overlayAlpha",
    )
    // Los subtítulos bajan suave con los controles (espejo phone).
    val subBottom by animateDpAsState(
        targetValue = if (controlsVisible) 150.dp else 24.dp,
        animationSpec = tween(durationMillis = 250),
        label = "subBottom",
    )
    // El skip baja suave a la esquina cuando los controles se ocultan (espejo phone).
    val skipBottom by animateDpAsState(
        targetValue = if (controlsVisible) 150.dp + TvDimens.safeAreaVertical else TvDimens.safeAreaVertical,
        animationSpec = tween(durationMillis = 250),
        label = "skipBottom",
    )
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
                    // Subtítulos propios en Compose por encima del overlay:
                    // el SubtitleView nativo queda tapado por el velo.
                    subtitleView?.visibility = View.GONE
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
                    ResolutionPill(quality = state.quality, renderedHeight = videoH)
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = state.content.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = OnBackgroundDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                        )
                        if (state.season > 0) {
                            val epTitle = state.episodeTitle.takeIf { it.isNotBlank() }
                            Text(
                                text = if (epTitle != null) {
                                    "T${state.season} E${state.episode} · $epTitle"
                                } else {
                                    "T${state.season} E${state.episode}"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic),
                                color = Gray400,
                                textAlign = TextAlign.End,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
            // Subtítulos por encima del overlay (visibles con o sin controles).
            // Se componen ANTES del Column inferior: el panel de calidad
            // (dentro de ese Column) queda al frente de los subtítulos.
            cueText?.let { cues ->
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 48.dp)
                        .padding(bottom = subBottom),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Text(
                        text = cues,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(BackgroundDark.copy(alpha = 0.6f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
            // ── BOTTOM: panel calidad + seekbar + tiempos/título + controles ──
            // Degradado inferior ligado a overlayAlpha: desaparece con los
            // controles (el skip es hermano de este Column, fuera del velo).
            val bottomBrush = Brush.verticalGradient(
                0f to Color.Transparent,
                1f to BackgroundDark.copy(alpha = 0.95f * overlayAlpha),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .then(
                        if (overlayAlpha > 0.01f) {
                            Modifier.background(bottomBrush)
                        } else {
                            Modifier
                        },
                    )
                    .padding(
                        start = TvDimens.safeAreaHorizontal,
                        end = TvDimens.safeAreaHorizontal,
                        bottom = TvDimens.safeAreaVertical,
                    ),
            ) {
                Column(modifier = Modifier.alpha(overlayAlpha)) {
                if (qualityOpen) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.TopEnd,
                    ) {
                        QualityPanel(
                            quality = state.quality,
                            player = player,
                            renderedHeight = videoH,
                            panelFocus = panelFocus,
                            onSelect = {
                                onIntent(PlayerIntent.SelectTvQuality(it))
                                qualityOpen = false
                                gearFocus.requestFocus()
                            },
                        )
                    }
                }
                TvSeekBar(
                    posMs = shownPosMs,
                    previewMs = scrubPreviewMs,
                    durMs = durMs,
                    bufferedPct = bufferedPct,
                    onScrubBy = ::scrubBy,
                    onScrubCommit = ::commitScrub,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = fmtTime(shownPosMs),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = OnBackgroundDark,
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
                        style = MaterialTheme.typography.bodyMedium,
                        color = Gray400,
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Transporte a la izquierda como la web: play, −10s, +10s, mute.
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        TvPlayerIconButton(
                            onClick = { onIntent(PlayerIntent.TogglePlay) },
                            imageVector = if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (state.isPlaying) "Pausar" else "Reproducir",
                            focusRequester = playFocus,
                        )
                        TvPlayerIconButton(
                            onClick = { seekBy(-SEEK_MS) },
                            imageVector = Icons.Filled.Replay10,
                            contentDescription = "Retroceder 10 segundos",
                        )
                        TvPlayerIconButton(
                            onClick = { seekBy(SEEK_MS) },
                            imageVector = Icons.Filled.Forward10,
                            contentDescription = "Adelantar 10 segundos",
                        )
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
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    // Iconos derecha: siguiente (si hay), subtítulos, ajustes.
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (state.nextEpisode != null) {
                            TvPlayerIconButton(
                                onClick = { onIntent(PlayerIntent.PlayNext) },
                                imageVector = Icons.Filled.FastForward,
                                contentDescription = "Siguiente episodio",
                            )
                        }
                        TvPlayerIconButton(
                            onClick = { onIntent(PlayerIntent.ToggleSubtitles) },
                            imageVector = Icons.Filled.ClosedCaption,
                            contentDescription = if (state.subtitlesEnabled) {
                                "Ocultar subtítulos"
                            } else {
                                "Mostrar subtítulos"
                            },
                            iconContent = { tint ->
                                CcIcon(
                                    enabled = state.subtitlesEnabled,
                                    tint = tint,
                                    modifier = Modifier.size(28.dp),
                                )
                            },
                        )
                        // En modo offline (una sola calidad en disco) no hay nada
                        // que cambiar: se oculta el engranaje de calidad.
                        if (!state.isOffline) {
                            TvPlayerIconButton(
                                onClick = { qualityOpen = !qualityOpen },
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "Calidad de video",
                                focusRequester = gearFocus,
                            )
                        }
                    }
                }
                }
            }
            // SKIP (intro/resumen/créditos): con controles visibles queda sobre
            // ellos; al ocultarse baja animado a la esquina inferior derecha.
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = TvDimens.safeAreaHorizontal, bottom = skipBottom),
            ) {
                Row(horizontalArrangement = Arrangement.End) {
                    if (showSkip) {
                        Button(
                            onClick = {
                                seeking = true
                                onIntent(PlayerIntent.SkipIntro)
                            },
                            colors = ButtonDefaults.colors(
                                containerColor = AccentRed,
                                contentColor = OnBackgroundDark,
                                focusedContainerColor = OnBackgroundDark,
                                focusedContentColor = BackgroundDark,
                            ),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                            modifier = Modifier
                                .heightIn(min = 52.dp)
                                .focusRequester(skipFocus),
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
                            modifier = Modifier
                                .padding(start = if (showSkip) 8.dp else 0.dp)
                                .heightIn(min = 52.dp)
                                .focusRequester(skipFocus),
                        ) {
                            Text(text = "Siguiente episodio", style = MaterialTheme.typography.titleMedium)
                        }
                    } else if (showCredits) {
                        Button(
                            onClick = {
                                seeking = true
                                onIntent(PlayerIntent.SkipCredits)
                            },
                            colors = ButtonDefaults.colors(
                                containerColor = AccentRed,
                                contentColor = OnBackgroundDark,
                                focusedContainerColor = OnBackgroundDark,
                                focusedContentColor = BackgroundDark,
                            ),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                            modifier = Modifier
                                .padding(start = if (showSkip) 8.dp else 0.dp)
                                .heightIn(min = 52.dp)
                                .focusRequester(skipFocus),
                        ) {
                            Text(text = "Saltar créditos", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
            // (Subtítulos compuestos antes del Column inferior: el panel de
            // calidad, dentro de ese Column, queda al frente.)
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
    iconContent: @Composable ((tint: Color) -> Unit)? = null,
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
        val tint = if (focused) {
            BackgroundDark
        } else if (dimmed) {
            Gray400
        } else {
            OnBackgroundDark
        }
        if (iconContent != null) {
            iconContent(tint)
        } else {
            androidx.compose.material3.Icon(
                imageVector = imageVector,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(iconSize),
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
        androidx.compose.material3.Icon(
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

/** Píldora de CALIDAD REAL en reproducción: siempre el formato renderizado
 * ahora mismo (>=720 Full HD azul, >0 SD naranja); solo sin frame aún usa el
 * modo como fallback (AUTO neutro). */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun ResolutionPill(
    quality: QualityOption,
    renderedHeight: Int,
) {
    val label: String
    val tint: Color
    when {
        renderedHeight >= 720 -> {
            label = "Full HD"
            tint = TvQualityBlue
        }
        renderedHeight > 0 -> {
            label = "SD"
            tint = TvQualityOrange
        }
        quality == QualityOption.SD -> {
            label = "SD"
            tint = TvQualityOrange
        }
        quality == QualityOption.HD -> {
            label = "Full HD"
            tint = TvQualityBlue
        }
        else -> {
            label = "AUTO"
            tint = Gray400
        }
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .border(1.dp, tint, RoundedCornerShape(50))
            .background(BackgroundDark.copy(alpha = 0.5f))
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = if (tint == Gray400) OnBackgroundDark else tint,
        )
    }
}

/** Panel CALIDAD DE VIDEO: Automático + niveles con bitrate real del manifiesto. */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun QualityPanel(
    quality: QualityOption,
    player: ExoPlayer?,
    renderedHeight: Int,
    panelFocus: FocusRequester,
    onSelect: (QualityOption) -> Unit,
) {
    val autoLabel = when (renderedHeight) {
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
            label = "SD (360p)",
            right = optionBitrate(player, QualityOption.SD) ?: "",
            active = quality == QualityOption.SD,
            onClick = { onSelect(QualityOption.SD) },
        )
        QualityRow(
            label = "Full HD (1080p)",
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

/** Seekbar roja con thumb siempre visible y burbuja de preview estilo web
 * (píldora oscura "▶ mm:ss" sobre el thumb). Foco visible: anillo + thumb
 * grande; reposo intacto. ←/→ mueven preview ±10s sin seek; CENTER confirma;
 * al soltar el foco se confirma la preview pendiente. */
@Composable
private fun TvSeekBar(
    posMs: Long,
    previewMs: Long?,
    durMs: Long,
    bufferedPct: Int,
    onScrubBy: (Long) -> Unit,
    onScrubCommit: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val progress = if (durMs > 0) (posMs.toFloat() / durMs).coerceIn(0f, 1f) else 0f
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .focusable()
            .onFocusChanged {
                val wasFocused = focused
                focused = it.isFocused
                // Al soltar el foco se confirma la preview pendiente.
                if (wasFocused && !it.isFocused && previewMs != null) {
                    onScrubCommit()
                }
            }
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) {
                    return@onPreviewKeyEvent false
                }
                when (event.key) {
                    Key.DirectionLeft -> {
                        onScrubBy(-SEEK_MS)
                        true
                    }
                    Key.DirectionRight -> {
                        onScrubBy(SEEK_MS)
                        true
                    }
                    Key.DirectionCenter, Key.Enter -> {
                        if (previewMs != null) {
                            onScrubCommit()
                            true
                        } else {
                            false
                        }
                    }
                    else -> false
                }
            },
    ) {
        // Burbuja: visible con preview (tiempo previo) o con foco (tiempo real).
        if (previewMs != null || focused) {
            Row(modifier = Modifier.fillMaxWidth()) {
                val weight = progress.coerceIn(0f, 1f)
                if (weight > 0f) {
                    Spacer(modifier = Modifier.weight(weight))
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(BackgroundDark.copy(alpha = 0.9f))
                        .border(
                            1.dp,
                            OnBackgroundDark.copy(alpha = 0.2f),
                            RoundedCornerShape(12.dp),
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = "▶ ${fmtTime(previewMs ?: posMs)}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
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
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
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
                    .height(if (focused) 8.dp else 6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(OnBackgroundDark.copy(alpha = 0.15f)),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(bufferedPct.coerceIn(0, 100) / 100f)
                    .height(if (focused) 8.dp else 6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(OnBackgroundDark.copy(alpha = 0.25f))
                    .align(Alignment.CenterStart),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceAtLeast(0.001f))
                    .height(if (focused) 8.dp else 6.dp)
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
                        .size(if (focused) 26.dp else 20.dp)
                        .clip(RoundedCornerShape(50))
                        .background(OnBackgroundDark)
                        .then(
                            if (focused) {
                                Modifier.border(2.dp, AccentRed, RoundedCornerShape(50))
                            } else {
                                Modifier
                            },
                        ),
                )
            }
        }
    }
}

private fun optionBitrate(player: ExoPlayer?, option: QualityOption): String? {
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
                // SD = variante más baja (espejo del pickLowestVariant web).
                if (format.height < sdHeight ||
                    (format.height == sdHeight && format.bitrate > 0 && (sdBitrate < 0 || format.bitrate < sdBitrate))
                ) {
                    sdHeight = format.height
                    sdBitrate = format.bitrate
                }
                // HD = tope 1080p: mejor bitrate sin pasarse.
                if (format.height <= 1080 && format.bitrate > hdBitrate) {
                    hdBitrate = format.bitrate
                }
            }
        }
    }
    val best = if (option == QualityOption.SD) sdBitrate else hdBitrate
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
