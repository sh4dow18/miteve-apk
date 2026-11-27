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
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.theme.MiteveTheme

@Composable
fun FaqScreen(
    viewModel: FaqViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    FaqContent(state = state, onIntent = viewModel::onIntent)
}

@Composable
private fun FaqContent(
    state: FaqUiState,
    onIntent: (FaqIntent) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Text(text = "Preguntas Frecuentes", style = MaterialTheme.typography.headlineSmall)
        Text(text = "Encuentra respuestas a las dudas más comunes", style = MaterialTheme.typography.bodyMedium)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 12.dp),
        ) {
            items(FAQ_CATEGORIES, key = { it }) { category ->
                FilterChip(
                    selected = category == state.activeCategory,
                    onClick = { onIntent(FaqIntent.Category(category)) },
                    label = { Text(text = category) },
                )
            }
        }
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f),
        ) {
            items(state.items, key = { it.id }) { item ->
                Card(
                    onClick = { onIntent(FaqIntent.Toggle(item.id)) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = item.question, style = MaterialTheme.typography.titleMedium)
                        AnimatedVisibility(visible = item.id == state.openItemId) {
                            Text(
                                text = item.answer,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FaqContentPreview() {
    MiteveTheme {
        FaqContent(state = FaqUiState(), onIntent = {})
    }
}
