package app.miteve.presentation.feature.appinfo

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SurfaceVariantDark
import app.miteve.core.ui.tv.tvSafeArea

/**
 * Espejo web de la página de app-info: título, versión, enlace a GitHub y
 * secciones (descripción, público, problema, beneficio, tecnologías) como
 * bloques decorativos (sin foco: no son accionables) + licencia.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun AppInfoTvScreen(
    viewModel: AppInfoViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .tvSafeArea()
            .focusRequester(focusRequester),
    ) {
        item {
            Text(
                text = state.name,
                style = MaterialTheme.typography.displaySmall,
                color = OnBackgroundDark,
            )
            Text(
                text = "Versión ${state.version} • ${state.lastUpdate}",
                style = MaterialTheme.typography.bodyMedium,
                color = Gray400,
                modifier = Modifier.padding(top = 4.dp),
            )
            Button(
                onClick = {
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(state.githubUrl)),
                        )
                    }
                },
                colors = ButtonDefaults.colors(
                    containerColor = AccentRed,
                    contentColor = OnBackgroundDark,
                    focusedContainerColor = OnBackgroundDark,
                    focusedContentColor = BackgroundDark,
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                modifier = Modifier
                    .padding(top = 12.dp)
                    .heightIn(min = 52.dp),
            ) {
                Text(
                    text = "Ver cambios en GitHub",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
        item {
            AppInfoSectionTv(
                title = "Descripción General",
                body = state.description,
            )
        }
        item {
            AppInfoSectionTv(
                title = "Público Dirigido",
                body = state.audience,
            )
        }
        item {
            AppInfoSectionTv(
                title = "Problema que Resuelve",
                body = state.problem,
            )
        }
        item {
            AppInfoSectionTv(
                title = "Beneficio Principal",
                body = state.benefit,
            )
        }
        item {
            AppInfoSectionTv(
                title = "Tecnologías",
                body = "Frontend: ${state.frontend.joinToString(", ")}\n" +
                    "Backend: ${state.backend.joinToString(", ")}\n" +
                    "Despliegue: ${state.deployment.joinToString(", ")}",
            )
        }
        item {
            Text(
                text = "Licencia: ${state.license} • Código abierto",
                style = MaterialTheme.typography.bodySmall,
                color = Gray400,
                modifier = Modifier.padding(top = 16.dp),
            )
        }
    }
}

@Composable
private fun AppInfoSectionTv(
    title: String,
    body: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceVariantDark)
            .padding(16.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = OnBackgroundDark,
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = OnBackgroundDark,
            maxLines = 10,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}
