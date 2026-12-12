package app.miteve.presentation.feature.player

import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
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
import androidx.media3.ui.DefaultTimeBar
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
import app.miteve.core.ui.theme.OnBackgroundDark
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
                            // Player simplificado web: sin volumen/PiP/fullscreen.
                            // El layout nativo no trae volumen ni PiP; se oculta
                            // pantalla completa y se quitan shuffle/VR.
                            useController = true
                            setShowShuffleButton(false)
                            setShowVrButton(false)
                            findViewById<View>(androidx.media3.ui.R.id.exo_fullscreen)?.visibility =
                                View.GONE
                            // Thumb del seek siempre visible mientras el control
                            // está en pantalla (seekbar fina por defecto).
                            setControllerVisibilityListener(
                                PlayerView.ControllerVisibilityListener { visibility ->
                                    if (visibility == View.VISIBLE) {
                                        findViewById<DefaultTimeBar>(
                                            androidx.media3.ui.R.id.exo_progress,
                                        )?.showScrubber()
                                    }
                                },
                            )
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
                            colors = ButtonDefaults.colors(
                                containerColor = AccentRed,
                                contentColor = OnBackgroundDark,
                                focusedContainerColor = OnBackgroundDark,
                                focusedContentColor = BackgroundDark,
                            ),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                                .heightIn(min = 52.dp),
                        ) {
                            Text(
                                text = "Saltar créditos",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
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
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(16.dp)
                                .heightIn(min = 52.dp),
                        ) {
                            Text(
                                text = "Saltar intro",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                    if (state.ended) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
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
                                        contentColor = OnBackgroundDark,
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
                                        contentColor = OnBackgroundDark,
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
