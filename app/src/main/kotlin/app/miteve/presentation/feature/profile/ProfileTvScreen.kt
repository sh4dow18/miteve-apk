package app.miteve.presentation.feature.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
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
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.Checkbox
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.OutlinedButtonDefaults
import androidx.tv.material3.Text
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.tv.tvSafeArea
import app.miteve.presentation.navigation.ROUTE_ADMIN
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
    val focusRequester = remember { FocusRequester() }
    viewModel.onLogout = {
        onNavigate(ROUTE_HOME)
    }
    viewModel.onSwitch = {
        onNavigate(ROUTE_SWITCH)
    }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .tvSafeArea()
            .focusRequester(focusRequester),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Cuenta",
            style = MaterialTheme.typography.headlineMedium,
            color = OnBackgroundDark,
        )
        Text(
            text = state.session.profile?.name ?: "Invitado",
            style = MaterialTheme.typography.titleLarge,
            color = OnBackgroundDark,
            modifier = Modifier.padding(vertical = 8.dp),
        )
        Text(
            text = if (state.session.isAdmin) "Administrador" else "Usuario",
            style = MaterialTheme.typography.bodyMedium,
            color = OnBackgroundDark,
        )
        Button(
            onClick = { viewModel.onIntent(ProfileIntent.Switch) },
            colors = ButtonDefaults.colors(
                containerColor = AccentRed,
                contentColor = OnBackgroundDark,
                focusedContainerColor = OnBackgroundDark,
                focusedContentColor = BackgroundDark,
            ),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp)
                .heightIn(min = 52.dp),
        ) {
            Text(
                text = "Cambiar perfil",
                style = MaterialTheme.typography.titleMedium,
            )
        }
        state.session.profile?.let { profile ->
            OutlinedButton(
                onClick = { onNavigate(profileDetailRoute(profile.id)) },
                colors = OutlinedButtonDefaults.colors(
                    contentColor = OnBackgroundDark,
                    focusedContentColor = BackgroundDark,
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .heightIn(min = 52.dp),
            ) {
                Text(
                    text = "Ver historial",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
        if (state.session.isAdmin) {
            Button(
                onClick = { onNavigate(ROUTE_ADMIN) },
                colors = ButtonDefaults.colors(
                    containerColor = AccentRed,
                    contentColor = OnBackgroundDark,
                    focusedContainerColor = OnBackgroundDark,
                    focusedContentColor = BackgroundDark,
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .heightIn(min = 52.dp),
            ) {
                Text(
                    text = "Administración",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
        OutlinedButton(
            onClick = { viewModel.onIntent(ProfileIntent.Logout) },
            colors = OutlinedButtonDefaults.colors(
                contentColor = OnBackgroundDark,
                focusedContentColor = BackgroundDark,
            ),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .heightIn(min = 52.dp),
        ) {
            Text(
                text = "Cerrar sesión",
                style = MaterialTheme.typography.titleMedium,
            )
        }
        Text(
            text = "Ayuda",
            style = MaterialTheme.typography.titleMedium,
            color = OnBackgroundDark,
            modifier = Modifier.padding(top = 24.dp),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Checkbox(
                checked = state.analyticsEnabled,
                onCheckedChange = { viewModel.onIntent(ProfileIntent.Analytics(it)) },
            )
            Text(
                text = "Compartir datos de diagnóstico",
                style = MaterialTheme.typography.bodyMedium,
                color = OnBackgroundDark,
            )
        }
        OutlinedButton(
            onClick = { onNavigate(ROUTE_FAQ) },
            colors = OutlinedButtonDefaults.colors(
                contentColor = OnBackgroundDark,
                focusedContentColor = BackgroundDark,
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "Preguntas frecuentes",
                style = MaterialTheme.typography.titleMedium,
            )
        }
        OutlinedButton(
            onClick = { onNavigate(ROUTE_APP_INFO) },
            colors = OutlinedButtonDefaults.colors(
                contentColor = OnBackgroundDark,
                focusedContentColor = BackgroundDark,
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "Acerca de Miteve",
                style = MaterialTheme.typography.titleMedium,
            )
        }
        OutlinedButton(
            onClick = { onNavigate(ROUTE_BUG) },
            colors = OutlinedButtonDefaults.colors(
                contentColor = OnBackgroundDark,
                focusedContentColor = BackgroundDark,
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "Reportar un bug",
                style = MaterialTheme.typography.titleMedium,
            )
        }
        OutlinedButton(
            onClick = { onNavigate(ROUTE_SUGGEST) },
            colors = OutlinedButtonDefaults.colors(
                contentColor = OnBackgroundDark,
                focusedContentColor = BackgroundDark,
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "Sugerir contenido",
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}
