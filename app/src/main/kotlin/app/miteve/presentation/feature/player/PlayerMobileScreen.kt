package app.miteve.presentation.feature.player

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.ui.PlayerView
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.domain.model.Content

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
        )
    } else {
        PlayerMobileScreen(
            state = state,
            onIntent = viewModel::onIntent,
        )
    }
}

@Composable
fun PlayerMobileScreen(
    state: PlayerUiState,
    onIntent: (PlayerIntent) -> Unit,
) {
    when (state) {
        is PlayerUiState.Loading -> LoadingBox()
        is PlayerUiState.Error -> PlayerError(
            message = state.message,
            onRetry = { onIntent(PlayerIntent.Retry) },
        )
        is PlayerUiState.Ready -> PlayerSurface(
            player = state.player,
            content = state.content,
        )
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
private fun LoadingBox() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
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
