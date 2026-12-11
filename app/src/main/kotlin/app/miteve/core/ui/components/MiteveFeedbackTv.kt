package app.miteve.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.miteve.core.ui.theme.MiteveRed
import app.miteve.core.ui.theme.TvMiteveTheme

/**
 * Feedback TV (Fase 2): misma firma y textos que [MiteveLoading]/[MiteveError]/
 * [MiteveEmpty], pero con componentes tv-material (foco D-pad en el reintentar)
 * y [app.miteve.core.ui.theme.MiteveTvTypography]. Las pantallas TV los
 * adoptan en Fase 3; hasta entonces conviven sin uso.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun MiteveLoadingTv(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            color = MiteveRed,
            strokeWidth = 6.dp,
            modifier = Modifier.size(56.dp),
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun MiteveErrorTv(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(horizontal = 24.dp),
        )
        Button(
            onClick = onRetry,
            modifier = (if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                .padding(top = 16.dp),
        ) {
            Text(text = "Reintentar")
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun MiteveEmptyTv(
    message: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(24.dp),
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Preview(showBackground = true, device = "id:tv_1080p")
@Composable
private fun MiteveFeedbackTvPreview() {
    TvMiteveTheme {
        Column {
            MiteveErrorTv(
                message = "No se pudo cargar",
                onRetry = {},
                focusRequester = remember { FocusRequester() },
            )
        }
    }
}
