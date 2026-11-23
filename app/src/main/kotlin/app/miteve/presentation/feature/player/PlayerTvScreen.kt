package app.miteve.presentation.feature.player

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import app.miteve.core.ui.theme.TvMiteveTheme
import app.miteve.domain.model.Content

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun PlayerTvScreen(
    state: PlayerUiState,
    onIntent: (PlayerIntent) -> Unit,
) {
    when (state) {
        is PlayerUiState.Loading -> Box(
            modifier = Modifier.fillMaxSize().padding(horizontal = 48.dp, vertical = 27.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "Loading")
        }
        is PlayerUiState.Error -> PlayerError(
            message = state.message,
            onRetry = { onIntent(PlayerIntent.Retry) },
        )
        is PlayerUiState.Ready -> PlayerMobileScreen(
            state = state,
            onIntent = onIntent,
        )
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
        Button(onClick = onRetry) {
            Text(text = message)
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
