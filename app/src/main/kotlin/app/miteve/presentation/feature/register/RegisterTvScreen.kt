package app.miteve.presentation.feature.register

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.tv.material3.Checkbox
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.BackgroundDeep
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.PrimaryBlue
import app.miteve.core.ui.theme.StarYellow
import app.miteve.core.ui.theme.White90
import app.miteve.core.ui.tv.tvSafeArea
import app.miteve.presentation.components.AuthDivider
import app.miteve.presentation.components.AuthFieldTv
import app.miteve.presentation.components.AuthLinkButton
import app.miteve.presentation.components.AuthOutlinedButton
import app.miteve.presentation.components.AuthPill
import app.miteve.presentation.components.AuthPrimaryButton

/**
 * Registro TV espejo de la web: formulario izquierda (40%) + marketing
 * derecha (60%) sobre fondo casi negro. Usa el ViewModel real (nombre +
 * apellido, email, clave 8+, ojo, términos, submit). Sin autofocus con
 * teclado: el foco inicial va al campo de nombre pero el IME solo abre al
 * pulsar OK (patrón SearchTvScreen). Los links de Términos/Política son texto
 * (sin rutas en el dominio).
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun RegisterTvScreen(
    onSuccess: () -> Unit,
    onLogin: () -> Unit,
    onGuest: () -> Unit = {},
    viewModel: RegisterViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val nameFocus = remember { FocusRequester() }
    LaunchedEffect(state.success) {
        if (state.success) {
            onSuccess()
        }
    }
    LaunchedEffect(Unit) {
        nameFocus.requestFocus()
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
            // ── Formulario (40%) ──
            Column(
                modifier = Modifier.weight(2f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AuthPill(text = "Nuevo usuario")
                Text(
                    text = "Crea tu cuenta en minutos",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = OnBackgroundDark,
                )
                Text(
                    text = "Gratis. Sin compromisos. Cancela cuando quieras.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Gray400,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AuthFieldTv(
                        label = "Nombre",
                        value = state.name,
                        onChange = { viewModel.onIntent(RegisterIntent.NameChange(it)) },
                        hint = "Tu nombre",
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next,
                        focusRequester = nameFocus,
                        modifier = Modifier.weight(1f),
                    )
                    AuthFieldTv(
                        label = "Apellido",
                        value = state.lastName,
                        onChange = { viewModel.onIntent(RegisterIntent.LastNameChange(it)) },
                        hint = "Opcional",
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next,
                        modifier = Modifier.weight(1f),
                    )
                }
                AuthFieldTv(
                    label = "Correo electrónico",
                    value = state.email,
                    onChange = { viewModel.onIntent(RegisterIntent.EmailChange(it)) },
                    hint = "tu@email.com",
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                )
                AuthFieldTv(
                    label = "Contraseña",
                    value = state.password,
                    onChange = { viewModel.onIntent(RegisterIntent.PasswordChange(it)) },
                    hint = "Mínimo 8 caracteres",
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                    onImeAction = { viewModel.onIntent(RegisterIntent.Submit) },
                    password = true,
                    showPassword = state.showPassword,
                    onTogglePassword = { viewModel.onIntent(RegisterIntent.TogglePassword) },
                )
                PasswordStrengthBar(password = state.password)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = state.agreed,
                        onCheckedChange = { viewModel.onIntent(RegisterIntent.ToggleAgreed) },
                    )
                    Text(
                        text = buildAnnotatedString {
                            append("Acepto los ")
                            withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                                append("Términos de servicio")
                            }
                            append(" y la ")
                            withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                                append("Política de privacidad")
                            }
                            append(" de Miteve")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = White90,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
                state.message?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                AuthPrimaryButton(
                    text = "Crear cuenta gratis",
                    loading = state.isLoading,
                    onClick = { viewModel.onIntent(RegisterIntent.Submit) },
                )
                AuthDivider()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "¿Ya tienes cuenta? ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Gray400,
                    )
                    AuthLinkButton(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                                append("Inicia sesión")
                            }
                        },
                        contentDescription = "Inicia sesión",
                        onClick = onLogin,
                    )
                }
            }
            // ── Marketing (60%) ──
            Column(
                modifier = Modifier.weight(3f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AuthPill(text = "Tu cuenta, tu ritmo")
                Text(
                    text = buildAnnotatedString {
                        append("Descubre el cine como ")
                        withStyle(SpanStyle(color = PrimaryBlue)) {
                            append("nunca antes.")
                        }
                    },
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                    color = OnBackgroundDark,
                )
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    MarketingCheck(text = "Guarda películas y series favoritas")
                    MarketingCheck(text = "Recomendaciones personalizadas")
                    MarketingCheck(text = "Continúa donde lo dejaste")
                    MarketingCheck(text = "Acceso sin anuncios")
                }
                AuthOutlinedButton(
                    text = "Seguir como invitado →",
                    onClick = onGuest,
                )
            }
        }
    }
}

@Composable
private fun MarketingCheck(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = null,
            tint = AccentRed,
            modifier = Modifier.padding(end = 12.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = White90,
        )
    }
}

/** Fuerza de contraseña en 4 segmentos (cálculo solo UI). */
@Composable
private fun PasswordStrengthBar(password: String) {
    val level = passwordStrength(password)
    val color = when (level) {
        1 -> AccentRed
        2 -> StarYellow
        3 -> StarYellow
        else -> PrimaryBlue
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(4) { index ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (index < level) color else Gray400.copy(alpha = 0.3f),
                    ),
            )
        }
    }
}

private fun passwordStrength(password: String): Int {
    if (password.isEmpty()) {
        return 0
    }
    var score = 0
    if (password.length >= 8) {
        score++
    }
    if (password.any { it.isLowerCase() } && password.any { it.isUpperCase() }) {
        score++
    }
    if (password.any { it.isDigit() }) {
        score++
    }
    if (password.any { !it.isLetterOrDigit() } || password.length >= 12) {
        score++
    }
    return score.coerceIn(0, 4)
}
