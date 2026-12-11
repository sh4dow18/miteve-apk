package app.miteve.presentation.feature.player

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.ui.PlayerView
import androidx.tv.material3.Button
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import app.miteve.core.ui.components.MiteveErrorTv
import app.miteve.core.ui.components.MiteveLoadingTv
import app.miteve.core.ui.theme.TvMiteveTheme
import app.miteve.core.ui.tv.tvSafeArea
import app.miteve.domain.model.Content
import kotlinx.coroutines.delay

/**
 * Espejo TV de [PlayerMobileScreen]: mismos estados (loading/error con
 * feedback TV), misma info (título, episodio, calidad) y mismos overlays
 * (intro, créditos, calidad inline, fin). El video va a pantalla completa
 * como en phone; solo los overlays viven en safe-area. El transporte
 * (play/pausa, seek) lo da el controlador de PlayerView, igual que en phone.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun PlayerTvScreen(
    state: PlayerUiState,
    onIntent: (PlayerIntent) -> Unit,
    onBack: () -> Unit = {},
) {
    val focusRequester = remember { FocusRequester() }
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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .focusRequester(focusRequester),
            ) {
                AndroidView(
                    factory = { context ->
                        PlayerView(context).apply {
                            this.player = state.player
                            useController = true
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
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .tvSafeArea(),
                ) {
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
                            onClick = { showQuality = !showQuality },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(16.dp),
                        ) {
                            Text(text = "⚙ ${state.quality.label}")
                        }
                    }
                    if (showQuality && !state.ended) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 72.dp, end = 16.dp),
                        ) {
                            QualityOption.entries.forEach { option ->
                                Button(
                                    onClick = { onIntent(PlayerIntent.SelectQuality(option)) },
                                    modifier = Modifier.padding(bottom = 8.dp),
                                ) {
                                    Text(text = option.label + if (option == state.quality) " ✓" else "")
                                }
                            }
                            Button(onClick = { onIntent(PlayerIntent.ToggleSubtitles) }) {
                                Text(text = if (state.subtitlesEnabled) "Subtítulos ✓" else "Subtítulos")
                            }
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
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "Fin de ${state.content.title}")
                                if (state.autoplayIn != null && state.nextEpisode != null) {
                                    Text(
                                        text = "Siguiente episodio en ${state.autoplayIn}…",
                                        modifier = Modifier.padding(top = 8.dp),
                                    )
                                    Button(
                                        onClick = { onIntent(PlayerIntent.PlayNext) },
                                        modifier = Modifier.padding(top = 8.dp),
                                    ) {
                                        Text(text = "Ver ahora")
                                    }
                                } else if (state.nextEpisode != null) {
                                    Button(
                                        onClick = { onIntent(PlayerIntent.PlayNext) },
                                        modifier = Modifier.padding(top = 12.dp),
                                    ) {
                                        Text(text = "Siguiente episodio")
                                    }
                                }
                                Button(
                                    onClick = { onIntent(PlayerIntent.TogglePlay) },
                                    modifier = Modifier.padding(top = 8.dp),
                                ) {
                                    Text(text = "Ver de nuevo")
                                }
                                Button(
                                    onClick = onBack,
                                    modifier = Modifier.padding(top = 8.dp),
                                ) {
                                    Text(text = "Volver")
                                }
                            }
                        }
                    }
                }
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
