package app.miteve.presentation.feature.player

import android.app.Activity
import android.app.PictureInPictureParams
import android.util.Rational
import android.content.pm.ActivityInfo
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.View
import androidx.media3.common.text.CueGroup
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPicture
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import app.miteve.core.ui.components.MiteveResolutionPill
import app.miteve.core.ui.components.MiteveSecondaryButton
import app.miteve.core.ui.components.MobileResolution
import app.miteve.core.ui.components.SkeletonBox
import app.miteve.core.ui.components.SkeletonCircle
import app.miteve.core.ui.components.SkeletonPulse
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.MiteveDimens
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.PrimaryBlue
import app.miteve.domain.model.Content
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private const val SEEK_MS = 10_000L
private const val HIDE_DELAY_MS = 4_000L
/** Real stall: empty buffer sustained longer than this before showing the spinner. */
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
 * Mobile player mirroring the TV one with touch aesthetics: fullscreen video
 * with own controls (top-bar with back + inline pill + title,
 * red seekbar with times above the play/∓10s/volume/CC/settings transport), spinner only
 * on load/seek/stall (not on every DASH fetch), skip intro/credits with
 * profile autoskip, and explicit `Seeked` on seek. PiP untouched.
 */
@Composable
fun PlayerMobileScreen(
    state: PlayerUiState,
    onIntent: (PlayerIntent) -> Unit,
    onBack: () -> Unit = {},
) {
    // Landscape throughout the player (including loading); portrait on exit.
    // (The effect lived in Ready: on reload, Loading unmounted the player
    // and the screen flickered to portrait.)
    val context = LocalContext.current
    DisposableEffect(Unit) {
        val activity = context as? Activity
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }
    // In-place reload: keeps the last Ready to avoid leaving the player.
    var lastReady by remember { mutableStateOf<PlayerUiState.Ready?>(null) }
    if (state is PlayerUiState.Ready) {
        lastReady = state
    }
    val effective = (state as? PlayerUiState.Ready) ?: lastReady
    when {
        effective == null -> PlayerLoadingSkeleton()
        state is PlayerUiState.Error -> PlayerError(
            message = state.message,
            onRetry = { onIntent(PlayerIntent.Retry) },
        )
        else -> PlayerMobileReady(
            state = effective,
            onIntent = onIntent,
            onBack = onBack,
            reloading = state is PlayerUiState.Loading,
        )
    }
}

/**
 * Initial load with layout (not empty black): decorative skeleton without
 * click/focus that mirrors the Ready chrome and keeps the same centered
 * spinner so the transition to Ready does not jump.
 */
@Composable
private fun PlayerLoadingSkeleton() {
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        SkeletonPulse {
            // TOP: same padding as the real top bar (ScreenPaddingPhone + 8.dp).
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(
                        horizontal = MiteveDimens.ScreenPaddingPhone,
                        vertical = 8.dp,
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SkeletonCircle(size = 40.dp)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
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
            // BOTTOM: seekbar in its 48.dp box + transport (4 left / 4 right).
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(
                        horizontal = MiteveDimens.ScreenPaddingPhone,
                        vertical = 8.dp,
                    ),
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(48.dp),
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        repeat(4) { SkeletonCircle(size = 36.dp) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        repeat(4) { SkeletonCircle(size = 36.dp) }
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

@Composable
private fun PlayerMobileReady(
    state: PlayerUiState.Ready,
    onIntent: (PlayerIntent) -> Unit,
    onBack: () -> Unit,
    reloading: Boolean = false,
) {
    val player = state.player
    val context = LocalContext.current
    var posMs by remember(player, state.content.id, state.season, state.episode) {
        mutableStateOf(player?.currentPosition ?: 0L)
    }
    var durMs by remember(player, state.content.id, state.season, state.episode) {
        mutableStateOf(player?.duration?.takeIf { it > 0 } ?: 0L)
    }
    var videoH by remember(player, state.content.id, state.season, state.episode) {
        mutableStateOf(player?.videoFormat?.height ?: 0)
    }
    // Spinner ONLY on: initial load, explicit seek/skip and real stall.
    // ExoPlayer's `isLoading` is true on every DASH segment fetch.
    var seeking by remember(player, state.content.id, state.season, state.episode) {
        mutableStateOf(true)
    }
    var waiting by remember(player, state.content.id, state.season, state.episode) {
        mutableStateOf(true)
    }
    var stallSince by remember(player, state.content.id, state.season, state.episode) {
        mutableStateOf(0L)
    }
    var stalled by remember(player, state.content.id, state.season, state.episode) {
        mutableStateOf(false)
    }
    var controlsVisible by remember { mutableStateOf(true) }
    var interaction by remember { mutableStateOf(0) }
    var showQuality by remember { mutableStateOf(false) }
    var scrubMs by remember(player, state.content.id, state.season, state.episode) {
        mutableStateOf<Long?>(null)
    }
    var showSkip by remember(state.skipIntro) { mutableStateOf(false) }
    var showRecap by remember(state.skipRecap) { mutableStateOf(false) }
    var showCredits by remember(state.skipCredits) { mutableStateOf(false) }
    // Current cue text for own subtitles (see below).
    var cueText by remember(player, state.content.id, state.season, state.episode) {
        mutableStateOf<String?>(null)
    }
    val cueHandler = remember { Handler(Looper.getMainLooper()) }
    var muted by rememberSaveable { mutableStateOf(false) }
    // (Orientation: effect at PlayerMobileScreen level.)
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
                // With autoskip the jump is automatic (TV mirror); otherwise, button.
                showSkip = inRange && !state.autoSkip
                if (inRange && state.autoSkip) {
                    onIntent(PlayerIntent.SkipIntro)
                }
                delay(500)
            }
        }
    }
    state.skipRecap?.let { range ->
        LaunchedEffect(range, player) {
            while (true) {
                val pos = player?.currentPosition ?: 0
                val inRange = pos in range.first * 1000..range.second * 1000
                // Same as intro: with autoskip it skips on its own (web also
                // auto-skips intros and recaps), otherwise it shows the button.
                showRecap = inRange && !state.autoSkip
                if (inRange && state.autoSkip) {
                    onIntent(PlayerIntent.SkipRecap)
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
    // Auto-hide: only while playing, no panel or end visible.
    LaunchedEffect(interaction, state.isPlaying, showQuality, state.ended) {
        if (!state.isPlaying || showQuality || state.ended) {
            controlsVisible = true
            return@LaunchedEffect
        }
        delay(HIDE_DELAY_MS)
        controlsVisible = false
    }
    // Episode change: controls visible and auto-hide timer reset.
    LaunchedEffect(state.content.id, state.season, state.episode) {
        controlsVisible = true
        interaction++
    }

    fun seekBy(deltaMs: Long) {
        val p = player ?: return
        val d = p.duration.takeIf { it > 0 } ?: return
        seeking = true
        p.seekTo((p.currentPosition + deltaMs).coerceIn(0, d))
        posMs = p.currentPosition
        onIntent(PlayerIntent.Seeked)
    }
    fun previewScrub(xPx: Float, wPx: Float) {
        if (durMs > 0 && wPx > 0) {
            scrubMs = ((xPx / wPx) * durMs).toLong().coerceIn(0, durMs)
        }
    }
    fun commitScrub() {
        val target = scrubMs
        scrubMs = null
        if (target != null && durMs > 0) {
            seeking = true
            player?.seekTo(target.coerceIn(0, durMs))
            posMs = target
            onIntent(PlayerIntent.Seeked)
        }
    }

    val shownPosMs = scrubMs ?: posMs
    // Subtitles slide down smoothly with the controls.
    val subBottom by animateDpAsState(
        targetValue = if (controlsVisible) 132.dp else 16.dp,
        label = "subBottom",
    )
    // Skip buttons rise above the controls when visible
    // and go down to the bottom edge when hidden (like the web).
    val skipBottom by animateDpAsState(
        targetValue = if (controlsVisible) 124.dp else 16.dp,
        label = "skipBottom",
    )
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
                    // Always fills the height (crops sides if the aspect differs).
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    // Own subtitles in Compose above the overlay:
                    // the native SubtitleView is covered by the veil.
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
            // ── TOP BAR without scrim, flush to the top: back + pill + title ──
            if (controlsVisible) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(
                        horizontal = MiteveDimens.ScreenPaddingPhone,
                        vertical = 8.dp,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = OnBackgroundDark,
                    )
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MiteveResolutionPill(resolution = state.mobileResolution(videoH))
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.padding(start = 8.dp),
                    ) {
                        Text(
                            text = state.content.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = OnBackgroundDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                        )
                        // Series: season + episode + name below (web ref).
                        if (state.season > 0 && state.episode > 0 && state.episodeTitle.isNotBlank()) {
                            Text(
                                text = "T${state.season}E${state.episode} «${state.episodeTitle}»",
                                style = MaterialTheme.typography.bodySmall,
                                fontStyle = FontStyle.Italic,
                                color = OnBackgroundDark.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.End,
                            )
                        }
                    }
                }
            }
            }
            // ── BOTTOM: veil + controls ──
            // Close the quality panel by tapping outside it.
            if (showQuality) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() },
                        ) { showQuality = false },
                )
            }
            // Full-screen veil: no visual cut at the bottom.
            if (controlsVisible) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                1f to BackgroundDark.copy(alpha = 0.95f),
                            ),
                        ),
                )
            }
            if (controlsVisible) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(
                            horizontal = MiteveDimens.ScreenPaddingPhone,
                            vertical = 8.dp,
                        ),
                ) {
                // Skip outside this column: later sibling (see below),
                // never behind the controls or covered by them.
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    // Real track width to pin bubble and thumb.
                    BoxWithConstraints(
                        modifier = Modifier.weight(1f),
                    ) {
                        val density = LocalDensity.current
                        val trackWpx = with(density) { maxWidth.toPx() }
                        val dotRpx = with(density) { 5.dp.toPx() }
                        val frac = if (durMs > 0) {
                            ((scrubMs ?: shownPosMs).toFloat() / durMs).coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                        val thumbXpx = dotRpx + frac * (trackWpx - 2 * dotRpx)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            // Time bubble above the thumb during scrub.
                            if (scrubMs != null) {
                                var bubbleWpx by remember { mutableIntStateOf(0) }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(28.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .onSizeChanged { bubbleWpx = it.width }
                                            .offset {
                                                IntOffset(
                                                    (thumbXpx - bubbleWpx / 2).coerceIn(
                                                        0f,
                                                        (trackWpx - bubbleWpx).coerceAtLeast(0f),
                                                    ).roundToInt(),
                                                    0,
                                                )
                                            }
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.Black)
                                            .border(
                                                1.dp,
                                                Color(0xFF3D3D3D),
                                                RoundedCornerShape(8.dp),
                                            )
                                            .padding(horizontal = 10.dp, vertical = 4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = fmtClock(scrubMs!!),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White,
                                            maxLines = 1,
                                            modifier = Modifier.padding(start = 6.dp),
                                        )
                                    }
                                }
                            }
                            // Thin track + thumb + vertical line, exact drawing.
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .pointerInput(durMs) {
                                        detectTapGestures(
                                            onPress = { offset ->
                                                previewScrub(offset.x, size.width.toFloat())
                                                tryAwaitRelease()
                                                commitScrub()
                                            },
                                        )
                                    }
                                    .pointerInput(durMs) {
                                        detectHorizontalDragGestures(
                                            onDragStart = { offset ->
                                                previewScrub(offset.x, size.width.toFloat())
                                            },
                                            onHorizontalDrag = { change, _ ->
                                                change.consume()
                                                previewScrub(change.position.x, size.width.toFloat())
                                            },
                                            onDragEnd = { commitScrub() },
                                            onDragCancel = { scrubMs = null },
                                        )
                                    }
                                    .drawBehind {
                                        val w = size.width
                                        val cy = size.height / 2
                                        val track = 5.dp.toPx()
                                        drawLine(
                                            color = Color(0xFF3D3D3D),
                                            start = Offset(0f, cy),
                                            end = Offset(w, cy),
                                            strokeWidth = track,
                                            cap = StrokeCap.Round,
                                        )
                                        drawLine(
                                            color = Color.Red,
                                            start = Offset(0f, cy),
                                            end = Offset(thumbXpx, cy),
                                            strokeWidth = track,
                                            cap = StrokeCap.Round,
                                        )
                                        drawCircle(
                                            color = Color.White,
                                            radius = dotRpx,
                                            center = Offset(thumbXpx, cy),
                                        )
                                    },
                            )
                        }
                    }
                    Text(
                        text = buildAnnotatedString {
                            withStyle(style = SpanStyle(color = Gray400)) {
                                append(fmtClock(shownPosMs))
                            }
                            withStyle(style = SpanStyle(color = Gray400)) {
                                append(" / ")
                            }
                            withStyle(style = SpanStyle(color = OnBackgroundDark)) {
                                append(fmtClock(durMs))
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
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
                    Spacer(modifier = Modifier.weight(1f))
                    // Series: manual jump to the next episode, next to subtitles.
                    if (state.nextEpisode != null) {
                        IconButton(onClick = { onIntent(PlayerIntent.PlayNext) }) {
                            Icon(
                                imageVector = Icons.Filled.FastForward,
                                contentDescription = "Siguiente episodio",
                                tint = OnBackgroundDark,
                            )
                        }
                    }
                    // Manual PiP between next episode and subtitles.
                    IconButton(
                        onClick = {
                            val act = context as? Activity
                            if (state.isPlaying && act != null) {
                                try {
                                    act.enterPictureInPictureMode(
                                        PictureInPictureParams.Builder()
                                            .setAspectRatio(Rational(16, 9))
                                            .build(),
                                    )
                                } catch (_: Exception) {
                                }
                            }
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PictureInPicture,
                            contentDescription = "Picture in picture",
                            tint = OnBackgroundDark,
                        )
                    }
                    IconButton(onClick = { onIntent(PlayerIntent.ToggleSubtitles) }) {
                        CcIcon(
                            enabled = state.subtitlesEnabled,
                            tint = if (state.subtitlesEnabled) OnBackgroundDark else Gray400,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    if (!state.isOffline) {
                        // Gear like the rest; white background only with the panel open.
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (showQuality) {
                                        OnBackgroundDark
                                    } else {
                                        Color.Transparent
                                    },
                                )
                                .clickable { showQuality = !showQuality },
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "Calidad de video",
                                tint = if (showQuality) {
                                    BackgroundDark
                                } else {
                                    OnBackgroundDark
                                },
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }
            }
            } // end controls
            // Subtitles above the overlay (visible with or without controls).
            // They are composed BEFORE the quality panel: the panel stays in front.
            cueText?.let { cues ->
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp)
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
            // ── SKIP: later sibling, never behind the controls ──
            // With controls active it stays above them (high skipBottom); without
            // controls it goes down to the bottom edge (like the web).
            if (showSkip || showRecap || showCredits) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(
                            end = MiteveDimens.ScreenPaddingPhone,
                            bottom = skipBottom,
                        ),
                ) {
                    Row(horizontalArrangement = Arrangement.End) {
                        if (showSkip) {
                            MiteveSecondaryButton(
                                text = "Omitir intro",
                                onClick = {
                                    seeking = true
                                    onIntent(PlayerIntent.SkipIntro)
                                },
                            )
                        }
                        if (showRecap) {
                            MiteveSecondaryButton(
                                text = "Omitir resumen",
                                onClick = {
                                    seeking = true
                                    onIntent(PlayerIntent.SkipRecap)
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
            }
            // Floating panel over the seeker, with open/close animation.
            AnimatedVisibility(
                visible = showQuality && controlsVisible,
                enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
                exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(
                        end = MiteveDimens.ScreenPaddingPhone,
                        bottom = 64.dp,
                    ),
            ) {
                QualityPanelMobile(
                    quality = state.quality,
                    player = player,
                    renderedHeight = videoH,
                    onSelect = {
                        onIntent(PlayerIntent.SelectQuality(it))
                        showQuality = false
                    },
                )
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
        if (reloading) {
            // Reload veil: covers the old player, no interaction.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BackgroundDark.copy(alpha = 0.6f))
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                    ) { },
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = OnBackgroundDark)
            }
        }
    }
}

/** CC with diagonal slash when subtitles are disabled (web ref). */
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

/** Floating VIDEO QUALITY panel (TV/web parity): Automático + levels with bitrate. */
@Composable
private fun QualityPanelMobile(
    quality: QualityOption,
    player: ExoPlayer?,
    renderedHeight: Int,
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
            .width(300.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, Gray400.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .background(BackgroundDark.copy(alpha = 0.95f))
            .padding(vertical = 8.dp),
    ) {
        Text(
            text = "CALIDAD DE VIDEO",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = Gray400,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
        )
        QualityRowMobile(
            label = "Automático",
            right = autoLabel,
            rightBlue = true,
            active = quality == QualityOption.AUTO,
            onClick = { onSelect(QualityOption.AUTO) },
        )
        QualityRowMobile(
            label = "SD (360p)",
            right = mobileOptionBitrate(player, QualityOption.SD) ?: "",
            active = quality == QualityOption.SD,
            onClick = { onSelect(QualityOption.SD) },
        )
        QualityRowMobile(
            label = "Full HD (1080p)",
            right = mobileOptionBitrate(player, QualityOption.HD) ?: "",
            active = quality == QualityOption.HD,
            onClick = { onSelect(QualityOption.HD) },
        )
    }
}

@Composable
private fun QualityRowMobile(
    label: String,
    right: String,
    active: Boolean,
    onClick: () -> Unit,
    rightBlue: Boolean = false,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (active) {
                    OnBackgroundDark.copy(alpha = 0.08f)
                } else {
                    Color.Transparent
                },
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Text(
            text = if (active) "●" else "○",
            color = if (active) AccentRed else Gray400,
            modifier = Modifier.padding(end = 12.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
            ),
            color = OnBackgroundDark,
            modifier = Modifier.weight(1f),
        )
        if (right.isNotBlank()) {
            Text(
                text = right,
                style = MaterialTheme.typography.bodySmall,
                color = if (rightBlue) PrimaryBlue else Gray400,
            )
        }
    }
}

/**
 * Real manifest bitrate mirroring TV: SD = lowest variant, HD =
 * best bitrate without exceeding the touch cap (720p, not TV's 1080p).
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
    // Vertically centered glyphs in the pill buttons below.
    val buttonTextStyle = MaterialTheme.typography.labelLarge.copy(
        lineHeight = MaterialTheme.typography.labelLarge.fontSize,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        lineHeightStyle = LineHeightStyle(
            alignment = LineHeightStyle.Alignment.Center,
            trim = LineHeightStyle.Trim.None,
        ),
    )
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
                    Text(text = "Ver ahora", style = buttonTextStyle, modifier = Modifier.offset(y = 4.dp))
                }
            } else if (hasNext) {
                androidx.compose.material3.Button(onClick = onNext, modifier = Modifier.padding(top = 12.dp)) {
                    Text(text = "Siguiente episodio", style = buttonTextStyle, textAlign = TextAlign.Center, modifier = Modifier.offset(y = 4.dp))
                }
            }
            androidx.compose.material3.Button(onClick = onReplay, modifier = Modifier.padding(top = 8.dp)) {
                Text(text = "Ver de nuevo", style = buttonTextStyle, modifier = Modifier.offset(y = 4.dp))
            }
            androidx.compose.material3.Button(onClick = onBack, modifier = Modifier.padding(top = 8.dp)) {
                Text(text = "Volver", style = buttonTextStyle, modifier = Modifier.offset(y = 4.dp))
            }
        }
    }
}

private fun fmtClock(ms: Long): String {
    val total = (ms / 1000).coerceAtLeast(0)
    return "%02d:%02d:%02d".format(total / 3600, (total % 3600) / 60, total % 60)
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
