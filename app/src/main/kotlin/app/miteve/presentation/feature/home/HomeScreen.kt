package app.miteve.presentation.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.domain.model.Content
import app.miteve.presentation.components.ContentCard
import app.miteve.presentation.navigation.playerRoute

@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeContent(
        state = state,
        onIntent = { intent ->
            if (intent is HomeIntent.Open) {
                onNavigate(playerRoute(intent.id))
            } else {
                viewModel.onIntent(intent)
            }
        },
    )
}

@Composable
private fun HomeContent(
    state: HomeUiState,
    onIntent: (HomeIntent) -> Unit,
) {
    when {
        state.isLoading -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
        state.message != null -> Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = state.message, style = MaterialTheme.typography.bodyLarge)
            Button(onClick = { onIntent(HomeIntent.Retry) }) {
                Text(text = "Retry")
            }
        }
        state.items.isEmpty() -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "Nothing to continue watching", style = MaterialTheme.typography.bodyLarge)
        }
        else -> LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(state.items, key = { it.id }) { item ->
                ContentCard(
                    title = item.title,
                    artworkUrl = item.artworkUrl,
                    progress = item.progress,
                    onClick = { onIntent(HomeIntent.Open(item.id)) },
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeContentPreview() {
    MiteveTheme {
        HomeContent(
            state = HomeUiState(
                isLoading = false,
                items = listOf(
                    Content(
                        id = "1",
                        title = "Preview title",
                        artworkUrl = "",
                        playbackUrl = "",
                        progress = 0.4f,
                    ),
                ),
            ),
            onIntent = {},
        )
    }
}
