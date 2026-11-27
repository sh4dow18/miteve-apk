package app.miteve.presentation.feature.player

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
    viewModel: PlayerViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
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
            state.skipIntro?.let { range ->
                LaunchedEffect(range, state.player) {
                    while (true) {
                        val pos = state.player?.currentPosition ?: 0
                        showSkip = pos in range.first * 1000..range.second * 1000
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
                    hasNext = state.nextEpisode != null,
                    onReplay = { onIntent(PlayerIntent.TogglePlay) },
                    onBack = onBack,
                )
            }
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
    hasNext: Boolean,
    onReplay: () -> Unit,
    onBack: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "Fin de $title")
            Button(onClick = onReplay, modifier = Modifier.padding(top = 12.dp)) {
                Text(text = "Ver de nuevo")
            }
            Button(onClick = onBack, modifier = Modifier.padding(top = 8.dp)) {
                Text(text = if (hasNext) "Siguiente episodio" else "Volver")
            }
        }
    }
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
