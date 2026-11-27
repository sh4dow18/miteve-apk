package app.miteve.presentation.feature.downloads

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.components.MiteveEmpty
import app.miteve.core.ui.components.MiteveLoading
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.domain.model.Download
import app.miteve.presentation.navigation.playerRoute
import coil.compose.AsyncImage

@Composable
fun DownloadsScreen(
    onNavigate: (String) -> Unit,
    viewModel: DownloadsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    DownloadsContent(
        state = state,
        onIntent = viewModel::onIntent,
        onPlay = { onNavigate(playerRoute(it)) },
    )
}

@Composable
private fun DownloadsContent(
    state: DownloadsUiState,
    onIntent: (DownloadsIntent) -> Unit,
    onPlay: (String) -> Unit,
) {
    when {
        state.isLoading -> MiteveLoading()
        state.items.isEmpty() -> Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
        ) {
            Text(text = "Descargas Offline", style = MaterialTheme.typography.headlineSmall)
            MiteveEmpty(message = "No tienes descargas todavía. Descarga películas o episodios desde su detalle para verlos sin conexión.")
        }
        else -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
        ) {
            item(key = "header") {
                Text(
                    text = "Descargas Offline",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(16.dp),
                )
            }
            items(state.items, key = { it.key }) { item ->
                DownloadCard(
                    item = item,
                    onPlay = { onPlay(item.contentId) },
                    onRemove = { onIntent(DownloadsIntent.Remove(item.key)) },
                    onPause = { onIntent(DownloadsIntent.Pause(item.key)) },
                    onResume = { onIntent(DownloadsIntent.Resume(item.key)) },
                )
            }
        }
    }
}

@Composable
private fun DownloadCard(
    item: Download,
    onPlay: () -> Unit,
    onRemove: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        onClick = onPlay,
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AsyncImage(
                model = item.cover,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.width(72.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(text = item.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (item.seasonNumber > 0) {
                        "T${item.seasonNumber} E${item.episodeNumber}"
                    } else {
                        item.type
                    },
                    style = MaterialTheme.typography.bodySmall,
                )
                if (item.state != "DONE") {
                    LinearProgressIndicator(
                        progress = { item.progress / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                    )
                    Text(text = "${item.state} ${item.progress}%")
                }
                Row {
                    if (item.state == "DOWNLOADING" || item.state == "QUEUED") {
                        OutlinedButton(
                            onClick = onPause,
                            modifier = Modifier.padding(top = 8.dp, end = 8.dp),
                        ) {
                            Text(text = "Pausar")
                        }
                    }
                    if (item.state == "PAUSED" || item.state == "FAILED") {
                        OutlinedButton(
                            onClick = onResume,
                            modifier = Modifier.padding(top = 8.dp, end = 8.dp),
                        ) {
                            Text(text = "Reanudar")
                        }
                    }
                    OutlinedButton(
                        onClick = onRemove,
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        Text(text = "Quitar")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DownloadsContentPreview() {
    MiteveTheme {
        DownloadsContent(state = DownloadsUiState(), onIntent = {}, onPlay = {})
    }
}
