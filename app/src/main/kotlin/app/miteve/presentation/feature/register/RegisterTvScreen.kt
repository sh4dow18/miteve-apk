package app.miteve.presentation.feature.register

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextOverflow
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
import app.miteve.presentation.components.AuthFieldTv
import app.miteve.presentation.components.AuthLinkButton
import app.miteve.presentation.components.AuthPrimaryButton

/**
 * TV Register mirroring the web: compact single-column form on near-black
 * background. Keeps the whole form (fields, terms, message slot, submit,
 * login/guest links) inside the ~486dp TV safe height with no scroll.
 * Same ViewModel/intents as [RegisterScreen]; Términos/Política links are text
 * (no routes in the domain).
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
    val passwordFocus = remember { FocusRequester() }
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .tvSafeArea(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Crea tu cuenta en minutos",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = OnBackgroundDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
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
                        compact = true,
                        modifier = Modifier.weight(1f),
                    )
                    AuthFieldTv(
                        label = "Apellido",
                        value = state.lastName,
                        onChange = { viewModel.onIntent(RegisterIntent.LastNameChange(it)) },
                        hint = "Opcional",
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next,
                        compact = true,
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
                    compact = true,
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
                    focusRequester = passwordFocus,
                    compact = true,
                )
                if (state.password.isNotEmpty()) {
                    PasswordStrengthBar(password = state.password)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = state.agreed,
                        onCheckedChange = { viewModel.onIntent(RegisterIntent.ToggleAgreed) },
                        modifier = Modifier.size(48.dp),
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
                // Fixed-height slot so validation/errors never shift the form.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 20.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    state.message?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                AuthPrimaryButton(
                    text = "Crear cuenta gratis",
                    loading = state.isLoading,
                    onClick = { viewModel.onIntent(RegisterIntent.Submit) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AuthLinkButton(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                                append("Ya tengo cuenta")
                            }
                        },
                        contentDescription = "Ya tengo cuenta",
                        onClick = onLogin,
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                    AuthLinkButton(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                                append("Seguir como invitado")
                            }
                        },
                        contentDescription = "Seguir como invitado",
                        onClick = onGuest,
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
        }
    }
}

/** Password strength in 4 segments (UI-only computation). */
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
