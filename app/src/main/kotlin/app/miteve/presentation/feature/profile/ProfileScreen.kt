package app.miteve.presentation.feature.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.presentation.navigation.ROUTE_ADMIN
import app.miteve.presentation.navigation.ROUTE_APP_INFO
import app.miteve.presentation.navigation.ROUTE_BUG
import app.miteve.presentation.navigation.ROUTE_FAQ
import app.miteve.presentation.navigation.ROUTE_HOME
import app.miteve.presentation.navigation.ROUTE_SUGGEST
import app.miteve.presentation.navigation.ROUTE_SWITCH
import app.miteve.presentation.navigation.profileDetailRoute

@Composable
fun ProfileScreen(
    onNavigate: (String) -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    viewModel.onLogout = {
        onNavigate(ROUTE_HOME)
    }
    viewModel.onSwitch = {
        onNavigate(ROUTE_SWITCH)
    }
    ProfileContent(
        state = state,
        onIntent = viewModel::onIntent,
        onOpen = onNavigate,
    )
}

@Composable
private fun ProfileContent(
    state: ProfileUiState,
    onIntent: (ProfileIntent) -> Unit,
    onOpen: (String) -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        Text(text = "Cuenta", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = state.session.profile?.name ?: "Invitado",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(vertical = 8.dp),
        )
        Text(
            text = if (state.session.isAdmin) "Administrador" else "Usuario",
            style = MaterialTheme.typography.bodyMedium,
        )
        Button(
            onClick = { onIntent(ProfileIntent.Switch) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
        ) {
            Text(text = "Cambiar perfil")
        }
        state.session.profile?.let { profile ->
            OutlinedButton(
                onClick = { onOpen(profileDetailRoute(profile.id)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            ) {
                Text(text = "Ver historial")
            }
        }
        if (state.session.isAdmin) {
            Button(
                onClick = { onOpen(ROUTE_ADMIN) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            ) {
                Text(text = "Administración")
            }
        }
        OutlinedButton(
            onClick = { onIntent(ProfileIntent.Logout) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            Text(text = "Cerrar sesión")
        }
        Text(
            text = "Ayuda",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 24.dp),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Checkbox(
                checked = state.analyticsEnabled,
                onCheckedChange = { onIntent(ProfileIntent.Analytics(it)) },
            )
            Text(text = "Compartir datos de diagnóstico", style = MaterialTheme.typography.bodyMedium)
        }
        TextButton(onClick = { onOpen(ROUTE_FAQ) }, modifier = Modifier.fillMaxWidth()) {
            Text(text = "Preguntas frecuentes")
        }
        TextButton(onClick = { onOpen(ROUTE_APP_INFO) }, modifier = Modifier.fillMaxWidth()) {
            Text(text = "Acerca de Miteve")
        }
        TextButton(onClick = { onOpen(ROUTE_BUG) }, modifier = Modifier.fillMaxWidth()) {
            Text(text = "Reportar un bug")
        }
        TextButton(onClick = { onOpen(ROUTE_SUGGEST) }, modifier = Modifier.fillMaxWidth()) {
            Text(text = "Sugerir contenido")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileContentPreview() {
    MiteveTheme {
        ProfileContent(state = ProfileUiState(), onIntent = {})
    }
}
