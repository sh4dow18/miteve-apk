package app.miteve.presentation.feature.maintenance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import app.miteve.core.ui.theme.Gray300
import app.miteve.core.ui.theme.MiteveDimens
import app.miteve.core.ui.theme.MiteveRed
import app.miteve.core.ui.theme.OnBackgroundDark

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun MaintenanceTvScreen(
    onHealthy: () -> Unit,
    viewModel: MaintenanceViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                horizontal = MiteveDimens.OverscanHorizontalTv,
                vertical = MiteveDimens.OverscanVerticalTv,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = "En mantenimiento", color = OnBackgroundDark)
        Text(text = "Volveremos pronto con novedades", color = Gray300)
        Button(
            onClick = { viewModel.check(onHealthy) },
            colors = ButtonDefaults.colors(
                containerColor = MiteveRed,
                contentColor = OnBackgroundDark,
            ),
            modifier = Modifier.padding(top = 12.dp),
        ) {
            Text(text = "Reintentar")
        }
    }
}
