package app.miteve.presentation.feature.appinfo

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Card
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import app.miteve.core.ui.theme.MiteveDimens

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun AppInfoTvScreen(
    viewModel: AppInfoViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                horizontal = MiteveDimens.OverscanHorizontalTv,
                vertical = MiteveDimens.OverscanVerticalTv,
            ),
    ) {
        item {
            Text(text = "${state.name} ${state.version}")
            Text(text = state.description)
        }
        item {
            Card(onClick = {}) {
                Text(text = "Público: ${state.audience}")
            }
        }
        item {
            Card(onClick = {}) {
                Text(text = "Problema: ${state.problem}")
            }
        }
        item {
            Card(onClick = {}) {
                Text(text = "Beneficio: ${state.benefit}")
            }
        }
        item {
            Text(text = "Tecnologías: ${(state.frontend + state.backend + state.deployment).joinToString(", ")}")
        }
        item {
            Text(text = "Licencia: ${state.license}")
        }
    }
}
