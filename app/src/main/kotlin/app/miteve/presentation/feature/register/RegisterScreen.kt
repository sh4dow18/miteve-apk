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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.components.MitevePill
import app.miteve.core.ui.components.MitevePrimaryButton
import app.miteve.core.ui.components.MiteveSecondaryButton
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.BackgroundDeep
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.MiteveMobileTypography
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.PrimaryBlue
import app.miteve.core.ui.theme.StarYellow
import app.miteve.core.ui.theme.White90

/**
 * Touch Register mirroring RegisterTvScreen: marketing + form with
 * Phase 1 buttons and Invitado button (same as TV). No autofocus with
 * keyboard: focus goes to the first field without opening the IME.
 */
@Composable
fun RegisterScreen(
    onSuccess: () -> Unit,
    onLogin: () -> Unit,
    onGuest: () -> Unit = {},
    viewModel: RegisterViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.success) {
        if (state.success) {
            onSuccess()
        }
    }
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        typography = MiteveMobileTypography,
    ) {
        RegisterContent(
            state = state,
            onIntent = viewModel::onIntent,
            onLogin = onLogin,
            onGuest = onGuest,
        )
    }
}

@Composable
private fun RegisterContent(
    state: RegisterUiState,
    onIntent: (RegisterIntent) -> Unit,
    onLogin: () -> Unit,
    onGuest: () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDeep)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MitevePill(text = "Nuevo usuario", accent = AccentRed)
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
            OutlinedTextField(
                value = state.name,
                onValueChange = { onIntent(RegisterIntent.NameChange(it)) },
                label = { Text(text = "Nombre") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = state.lastName,
                onValueChange = { onIntent(RegisterIntent.LastNameChange(it)) },
                label = { Text(text = "Apellido") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }
        OutlinedTextField(
            value = state.email,
            onValueChange = { onIntent(RegisterIntent.EmailChange(it)) },
            label = { Text(text = "Correo electrónico") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = state.password,
            onValueChange = { onIntent(RegisterIntent.PasswordChange(it)) },
            label = { Text(text = "Contraseña (mínimo 8)") },
            singleLine = true,
            visualTransformation = if (state.showPassword) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                IconButton(onClick = { onIntent(RegisterIntent.TogglePassword) }) {
                    Icon(
                        imageVector = if (state.showPassword) {
                            Icons.Filled.VisibilityOff
                        } else {
                            Icons.Filled.Visibility
                        },
                        contentDescription = if (state.showPassword) {
                            "Ocultar contraseña"
                        } else {
                            "Mostrar contraseña"
                        },
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        PasswordStrengthBar(password = state.password)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = state.agreed,
                onCheckedChange = { onIntent(RegisterIntent.ToggleAgreed) },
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
                },
                style = MaterialTheme.typography.bodySmall,
                color = White90,
            )
        }
        // Fixed-height slot so validation/errors never shift the form (parity with TV).
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 20.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            state.message?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        MitevePrimaryButton(
            text = if (state.isLoading) "Cargando…" else "Crear cuenta gratis",
            onClick = { onIntent(RegisterIntent.Submit) },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth(),
        )
        MiteveSecondaryButton(
            text = "Seguir como invitado",
            onClick = onGuest,
            modifier = Modifier.fillMaxWidth(),
        )
        TextButton(onClick = onLogin, modifier = Modifier.fillMaxWidth()) {
            Text(text = "Ya tengo cuenta")
        }
        Text(
            text = "Descubre el cine como nunca antes.",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = PrimaryBlue,
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MarketingCheck(text = "Guarda películas y series favoritas")
            MarketingCheck(text = "Recomendaciones personalizadas")
            MarketingCheck(text = "Continúa donde lo dejaste")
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
            style = MaterialTheme.typography.bodyMedium,
            color = White90,
        )
    }
}

/** Password strength in 4 segments (UI-only computation, TV mirror). */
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

@Preview(showBackground = true)
@Composable
private fun RegisterContentPreview() {
    MiteveTheme {
        RegisterContent(state = RegisterUiState(), onIntent = {}, onLogin = {})
    }
}
