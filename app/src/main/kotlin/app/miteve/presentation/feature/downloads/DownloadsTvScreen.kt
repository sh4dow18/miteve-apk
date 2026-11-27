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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Card
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import app.miteve.core.ui.components.MiteveEmpty
import app.miteve.core.ui.components.MiteveLoading
import app.miteve.core.ui.theme.MiteveDimens
import app.miteve.presentation.navigation.playerRoute
import coil.compose.AsyncImage

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun DownloadsTvScreen(
    onNavigate: (String) -> Unit,
    viewModel: DownloadsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    when {
        state.isLoading -> MiteveLoading()
        state.items.isEmpty() -> Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = MiteveDimens.OverscanHorizontalTv,
                    vertical = MiteveDimens.OverscanVerticalTv,
                )
                .focusRequester(focusRequester),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(text = "Descargas Offline", style = MaterialTheme.typography.headlineSmall)
            MiteveEmpty(message = "Sin descargas. Descarga desde el detalle.")
        }
        else -> LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = MiteveDimens.OverscanHorizontalTv,
                    vertical = MiteveDimens.OverscanVerticalTv,
                )
                .focusRequester(focusRequester),
        ) {
            item(key = "header") {
                Text(text = "Descargas Offline", style = MaterialTheme.typography.headlineSmall)
            }
            items(state.items, key = { it.key }) { item ->
                Card(
                    onClick = { onNavigate(playerRoute(item.contentId)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        AsyncImage(
                            model = item.cover,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.width(120.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = item.title)
                            Text(text = "${item.state} ${item.progress}%")
                            Row {
                                if (item.state == "DOWNLOADING" || item.state == "QUEUED") {
                                    OutlinedButton(
                                        onClick = { viewModel.onIntent(DownloadsIntent.Pause(item.key)) },
                                    ) {
                                        Text(text = "Pausar")
                                    }
                                }
                                if (item.state == "PAUSED" || item.state == "FAILED") {
                                    OutlinedButton(
                                        onClick = { viewModel.onIntent(DownloadsIntent.Resume(item.key)) },
                                    ) {
                                        Text(text = "Reanudar")
                                    }
                                }
                                OutlinedButton(
                                    onClick = { viewModel.onIntent(DownloadsIntent.Remove(item.key)) },
                                    modifier = Modifier.padding(start = 8.dp),
                                ) {
                                    Text(text = "Quitar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
