package app.miteve.presentation.feature.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.Checkbox
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import app.miteve.core.ui.theme.MiteveDimens
import app.miteve.presentation.navigation.ROUTE_APP_INFO
import app.miteve.presentation.navigation.ROUTE_BUG
import app.miteve.presentation.navigation.ROUTE_FAQ
import app.miteve.presentation.navigation.ROUTE_HOME
import app.miteve.presentation.navigation.ROUTE_SUGGEST
import app.miteve.presentation.navigation.ROUTE_SWITCH
import app.miteve.presentation.navigation.profileDetailRoute

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun ProfileTvScreen(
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                horizontal = MiteveDimens.OverscanHorizontalTv,
                vertical = MiteveDimens.OverscanVerticalTv,
            ),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = "Cuenta")
        Text(
            text = state.session.profile?.name ?: "Invitado",
            modifier = Modifier.padding(vertical = 8.dp),
        )
        Button(
            onClick = { viewModel.onIntent(ProfileIntent.Switch) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = "Cambiar perfil")
        }
        state.session.profile?.let { profile ->
            OutlinedButton(
                onClick = { onNavigate(profileDetailRoute(profile.id)) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = "Ver historial")
            }
        }
        OutlinedButton(
            onClick = { viewModel.onIntent(ProfileIntent.Logout) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = "Cerrar sesión")
        }
        Text(text = "Ayuda", modifier = Modifier.padding(top = 16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = state.analyticsEnabled,
                onCheckedChange = { viewModel.onIntent(ProfileIntent.Analytics(it)) },
            )
            Text(text = "Compartir datos de diagnóstico")
        }
        OutlinedButton(
            onClick = { onNavigate(ROUTE_FAQ) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = "Preguntas frecuentes")
        }
        OutlinedButton(
            onClick = { onNavigate(ROUTE_APP_INFO) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = "Acerca de Miteve")
        }
        OutlinedButton(
            onClick = { onNavigate(ROUTE_BUG) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = "Reportar un bug")
        }
        OutlinedButton(
            onClick = { onNavigate(ROUTE_SUGGEST) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = "Sugerir contenido")
        }
    }
}
