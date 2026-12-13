package app.miteve.presentation.feature.player

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.ui.PlayerView
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.domain.model.Content
import kotlinx.coroutines.delay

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
            var showSkip by remember(state.skipIntro) { mutableStateOf(false) }
            var showCredits by remember(state.skipCredits) { mutableStateOf(false) }
            var showQuality by remember { mutableStateOf(false) }
            state.skipIntro?.let { range ->
                LaunchedEffect(range, state.player) {
                    while (true) {
                        val pos = state.player?.currentPosition ?: 0
                        showSkip = pos in range.first * 1000..range.second * 1000
                        delay(500)
                    }
                }
            }
            state.skipCredits?.let { begin ->
                LaunchedEffect(begin, state.player) {
                    while (true) {
                        val pos = state.player?.currentPosition ?: 0
                        showCredits = pos >= begin * 1000
                        delay(500)
                    }
                }
            }
            Box(modifier = Modifier.fillMaxSize()) {
            PlayerSurface(
                player = state.player,
                content = state.content,
            )
            if (state.season > 0) {
                Text(
                    text = "T${state.season} E${state.episode} • ${state.content.title}",
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(16.dp),
                )
            }
            if (!state.ended) {
                Button(
                    onClick = { showQuality = true },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp),
                ) {
                    Text(text = "⚙ ${state.quality.label}")
                }
            }
            if (showCredits && !state.ended) {
                Button(
                    onClick = { onIntent(PlayerIntent.SkipCredits) },
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                ) {
                    Text(text = "Saltar créditos")
                }
            }
            if (showSkip) {
                Button(
                    onClick = { onIntent(PlayerIntent.SkipIntro) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                ) {
                    Text(text = "Saltar intro")
                }
            }
            if (state.ended) {
                EndTimeOverlay(
                    title = state.content.title,
                    autoplayIn = state.autoplayIn,
                    hasNext = state.nextEpisode != null,
                    onReplay = { onIntent(PlayerIntent.TogglePlay) },
                    onNext = { onIntent(PlayerIntent.PlayNext) },
                    onBack = onBack,
                )
            }
            }
            if (showQuality) {
                QualityDialog(
                    quality = state.quality,
                    subtitlesEnabled = state.subtitlesEnabled,
                    onSelect = {
                        onIntent(PlayerIntent.SelectQuality(it))
                        showQuality = false
                    },
                    onToggleSubtitles = { onIntent(PlayerIntent.ToggleSubtitles) },
                    onDismiss = { showQuality = false },
                )
            }
        }
    }
}

@Composable
private fun PlayerSurface(
    player: androidx.media3.exoplayer.ExoPlayer?,
    content: Content,
) {
    AndroidView(
        factory = { context ->
            PlayerView(context).apply {
                this.player = player
                useController = true
            }
        },
        update = { view ->
            if (view.player !== player) {
                view.player = player
            }
        },
        onRelease = { view ->
            view.player = null
        },
        modifier = Modifier.fillMaxSize(),
    )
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
                Button(onClick = onNext, modifier = Modifier.padding(top = 8.dp)) {
                    Text(text = "Ver ahora")
                }
            } else if (hasNext) {
                Button(onClick = onNext, modifier = Modifier.padding(top = 12.dp)) {
                    Text(text = "Siguiente episodio")
                }
            }
            Button(onClick = onReplay, modifier = Modifier.padding(top = 8.dp)) {
                Text(text = "Ver de nuevo")
            }
            Button(onClick = onBack, modifier = Modifier.padding(top = 8.dp)) {
                Text(text = "Volver")
            }
        }
    }
}

@Composable
private fun QualityDialog(
    quality: QualityOption,
    subtitlesEnabled: Boolean,
    onSelect: (QualityOption) -> Unit,
    onToggleSubtitles: () -> Unit,
    onDismiss: () -> Unit,
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Calidad y subtítulos") },
        text = {
            Column {
                QualityOption.entries.forEach { option ->
                    val label = option.label + if (option == quality) " ✓" else ""
                    androidx.compose.material3.TextButton(onClick = { onSelect(option) }) {
                        Text(text = label)
                    }
                }
                androidx.compose.material3.TextButton(onClick = onToggleSubtitles) {
                    Text(text = if (subtitlesEnabled) "Subtítulos: activados ✓" else "Subtítulos: desactivados")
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
