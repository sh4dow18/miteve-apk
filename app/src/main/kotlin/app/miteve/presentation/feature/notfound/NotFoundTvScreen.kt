package app.miteve.presentation.feature.notfound

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import app.miteve.core.ui.theme.MiteveDimens

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun NotFoundTvScreen(
    onHome: () -> Unit,
    onSearch: () -> Unit,
    onBack: () -> Unit,
) {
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
        Text(text = "404")
        Text(text = "SEÑAL PERDIDA", modifier = Modifier.padding(top = 8.dp))
        Text(text = "Esta escena no existe", modifier = Modifier.padding(top = 8.dp))
        Text(
            text = "La página que buscas fue cortada en la edición final, o nunca formó parte del guión.",
            modifier = Modifier.padding(top = 8.dp),
        )
        Button(
            onClick = onHome,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
        ) {
            Text(text = "Ir al inicio")
        }
        OutlinedButton(
            onClick = onSearch,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = "Buscar contenido")
        }
        OutlinedButton(onClick = onBack) {
            Text(text = "Volver a la página anterior")
        }
    }
}
