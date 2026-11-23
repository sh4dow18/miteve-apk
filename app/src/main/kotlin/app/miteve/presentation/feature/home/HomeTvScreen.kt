package app.miteve.presentation.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.theme.TvMiteveTheme
import app.miteve.presentation.components.ContentCardTv
import app.miteve.presentation.navigation.playerRoute

@Composable
fun HomeTvScreen(
    onNavigate: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    LazyRow(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 48.dp, vertical = 27.dp)
            .focusRequester(focusRequester),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items(state.items, key = { it.id }) { item ->
            ContentCardTv(
                title = item.title,
                artworkUrl = item.artworkUrl,
                onClick = { onNavigate(playerRoute(item.id)) },
            )
        }
    }
    // Restores initial focus on TV standby return — parity with useFocusable.ts
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}

@Preview(showBackground = true, device = "id:tv_1080p")
@Composable
private fun HomeTvScreenPreview() {
    TvMiteveTheme {
        ContentCardTv(
            title = "Preview title",
            artworkUrl = "",
            onClick = {},
        )
    }
}
