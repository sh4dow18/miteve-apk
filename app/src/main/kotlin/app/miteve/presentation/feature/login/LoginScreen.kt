package app.miteve.presentation.feature.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.components.MitevePrimaryButton
import app.miteve.core.ui.components.MitevePill
import app.miteve.core.ui.components.MiteveSecondaryButton
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.BackgroundDeep
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.MiteveMobileTypography
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.core.ui.theme.OnBackgroundDark

/**
 * Login táctil espejo de LoginTvScreen: marketing arriba + formulario
 * abajo sobre fondo casi negro, con botones Fase 1. Misma lógica e
 * intents (login, invitado, navegación a registro).
 */
@Composable
fun LoginScreen(
    onSuccess: () -> Unit,
    onRegister: () -> Unit,
    onGuest: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.success, state.isGuest) {
        if (state.success && state.isGuest) {
            onGuest()
        } else if (state.success) {
            onSuccess()
        }
    }
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        typography = MiteveMobileTypography,
    ) {
        LoginContent(
            state = state,
            onIntent = viewModel::onIntent,
            onRegister = onRegister,
        )
    }
}

@Composable
private fun LoginContent(
    state: LoginUiState,
    onIntent: (LoginIntent) -> Unit,
    onRegister: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDeep)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MitevePill(text = "Acceso opcional", accent = AccentRed)
        Text(
            text = "Tu pantalla.",
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
            color = OnBackgroundDark,
        )
        Text(
            text = "Tu historia.",
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
            color = AccentRed,
        )
        Text(
            text = "Inicia sesión para guardar favoritos, retomar reproducciones y " +
                "recibir recomendaciones personalizadas. O continúa como invitado.",
            style = MaterialTheme.typography.bodyLarge,
            color = Gray400,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Column {
                Text(
                    text = "Full HD",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = OnBackgroundDark,
                )
                Text(
                    text = "RESOLUCIÓN",
                    style = MaterialTheme.typography.bodySmall,
                    color = Gray400,
                )
            }
            Column {
                Text(
                    text = "∞",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = OnBackgroundDark,
                )
                Text(
                    text = "ENTRETENIMIENTO",
                    style = MaterialTheme.typography.bodySmall,
                    color = Gray400,
                )
            }
        }
        Text(
            text = "Bienvenido de vuelta",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = OnBackgroundDark,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            text = "Ingresa tus datos para retomar tu contenido",
            style = MaterialTheme.typography.bodyMedium,
            color = Gray400,
        )
        OutlinedTextField(
            value = state.email,
            onValueChange = { onIntent(LoginIntent.EmailChange(it)) },
            label = { Text(text = "Correo electrónico") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = state.password,
            onValueChange = { onIntent(LoginIntent.PasswordChange(it)) },
            label = { Text(text = "Contraseña") },
            singleLine = true,
            visualTransformation = if (state.showPassword) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                IconButton(onClick = { onIntent(LoginIntent.TogglePassword) }) {
                    Icon(
                        imageVector = if (state.showPassword) {
                            Icons.Filled.VisibilityOff
                        } else {
                            Icons.Filled.Visibility
                        },
                        contentDescription = null,
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        state.message?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        MitevePrimaryButton(
            text = if (state.isLoading) "Cargando…" else "Iniciar sesión",
            onClick = { onIntent(LoginIntent.Submit) },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth(),
        )
        MiteveSecondaryButton(
            text = "Crear cuenta nueva",
            onClick = onRegister,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "¿Prefieres explorar? ",
                style = MaterialTheme.typography.bodyMedium,
                color = Gray400,
            )
            TextButton(onClick = { onIntent(LoginIntent.Guest) }) {
                Text(text = "Entra como invitado")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginContentPreview() {
    MiteveTheme {
        LoginContent(state = LoginUiState(), onIntent = {}, onRegister = {})
    }
}
