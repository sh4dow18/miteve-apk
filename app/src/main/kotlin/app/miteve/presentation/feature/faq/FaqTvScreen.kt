package app.miteve.presentation.feature.faq

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Card
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.FilterChip
import androidx.tv.material3.FilterChipDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.tv.tvSafeArea

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun FaqTvScreen(
    viewModel: FaqViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .tvSafeArea()
            .focusRequester(focusRequester),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = "Preguntas Frecuentes",
            style = MaterialTheme.typography.headlineSmall,
            color = OnBackgroundDark,
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(vertical = 12.dp),
        ) {
            items(FAQ_CATEGORIES, key = { it }) { category ->
                FilterChip(
                    selected = category == state.activeCategory,
                    onClick = { viewModel.onIntent(FaqIntent.Category(category)) },
                    colors = FilterChipDefaults.colors(
                        selectedContainerColor = AccentRed,
                        selectedContentColor = OnBackgroundDark,
                        focusedSelectedContainerColor = AccentRed,
                        focusedSelectedContentColor = OnBackgroundDark,
                    ),
                ) {
                    Text(text = category)
                }
            }
        }
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
        ) {
            items(state.items, key = { it.id }) { item ->
                Card(
                    onClick = { viewModel.onIntent(FaqIntent.Toggle(item.id)) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = item.question,
                            style = MaterialTheme.typography.titleMedium,
                            color = OnBackgroundDark,
                        )
                        AnimatedVisibility(visible = item.id == state.openItemId) {
                            Text(
                                text = item.answer,
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnBackgroundDark,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
