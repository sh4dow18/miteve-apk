package app.miteve.presentation.feature.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.BackgroundDeep
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.tv.tvSafeArea
import app.miteve.presentation.components.AuthDivider
import app.miteve.presentation.components.AuthFieldTv
import app.miteve.presentation.components.AuthLinkButton
import app.miteve.presentation.components.AuthOutlinedButton
import app.miteve.presentation.components.AuthPill
import app.miteve.presentation.components.AuthPrimaryButton

/**
 * Login TV espejo de la web: marketing izquierda (60%) + formulario derecha
 * (40%) sobre fondo casi negro. Misma lógica e intents (login, invitado,
 * navegación a registro). Sin autofocus con teclado: el foco inicial va al
 * campo de correo pero el IME solo abre al pulsar OK (patrón SearchTvScreen).
 * "¿Olvidaste tu contraseña?" es texto informativo: el dominio no tiene flujo
 * de recuperación.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun LoginTvScreen(
    onSuccess: () -> Unit,
    onRegister: () -> Unit,
    onGuest: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val emailFocus = remember { FocusRequester() }
    LaunchedEffect(state.success, state.isGuest) {
        if (state.success && state.isGuest) {
            onGuest()
        } else if (state.success) {
            onSuccess()
        }
    }
    LaunchedEffect(Unit) {
        emailFocus.requestFocus()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDeep),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .tvSafeArea(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(64.dp),
        ) {
            // ── Marketing (60%) ──
            Column(
                modifier = Modifier.weight(3f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AuthPill(text = "Acceso opcional")
                Text(
                    text = "Tu pantalla.",
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                    color = OnBackgroundDark,
                )
                Text(
                    text = "Tu historia.",
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                    color = AccentRed,
                )
                Text(
                    text = "Inicia sesión para guardar favoritos, retomar reproducciones y " +
                        "recibir recomendaciones personalizadas. O continúa como invitado.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Gray400,
                )
                AuthOutlinedButton(
                    text = "Continuar como invitado →",
                    onClick = { viewModel.onIntent(LoginIntent.Guest) },
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(48.dp),
                    modifier = Modifier.padding(top = 8.dp),
                ) {
                    Column {
                        Text(
                            text = "Full HD",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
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
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = OnBackgroundDark,
                        )
                        Text(
                            text = "ENTRETENIMIENTO",
                            style = MaterialTheme.typography.bodySmall,
                            color = Gray400,
                        )
                    }
                }
            }
            // ── Formulario (40%) ──
            Column(
                modifier = Modifier.weight(2f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Bienvenido de vuelta",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = OnBackgroundDark,
                )
                Text(
                    text = "Ingresa tus datos para retomar tu contenido",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Gray400,
                )
                AuthFieldTv(
                    label = "Correo electrónico",
                    value = state.email,
                    onChange = { viewModel.onIntent(LoginIntent.EmailChange(it)) },
                    hint = "tu@email.com",
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                    focusRequester = emailFocus,
                )
                AuthFieldTv(
                    label = "Contraseña",
                    value = state.password,
                    onChange = { viewModel.onIntent(LoginIntent.PasswordChange(it)) },
                    hint = "••••••",
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                    onImeAction = { viewModel.onIntent(LoginIntent.Submit) },
                    password = true,
                    showPassword = state.showPassword,
                    onTogglePassword = { viewModel.onIntent(LoginIntent.TogglePassword) },
                )
                Text(
                    text = "¿Olvidaste tu contraseña?",
                    style = MaterialTheme.typography.bodySmall,
                    color = Gray400,
                    modifier = Modifier.fillMaxWidth(),
                )
                state.message?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                AuthPrimaryButton(
                    text = "Iniciar sesión",
                    loading = state.isLoading,
                    onClick = { viewModel.onIntent(LoginIntent.Submit) },
                )
                AuthDivider()
                AuthOutlinedButton(
                    text = "Crear cuenta nueva",
                    onClick = onRegister,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "¿Prefieres explorar? ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Gray400,
                    )
                    AuthLinkButton(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                                append("Entra como invitado")
                            }
                        },
                        contentDescription = "Entra como invitado",
                        onClick = { viewModel.onIntent(LoginIntent.Guest) },
                    )
                }
            }
        }
    }
}
