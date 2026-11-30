package app.miteve.presentation.feature.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.theme.MiteveDimens

@Composable
fun LoginTvScreen(
    onSuccess: () -> Unit,
    onRegister: () -> Unit,
    onGuest: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(state.success, state.isGuest) {
        if (state.success && state.isGuest) {
            onGuest()
        } else if (state.success) {
            onSuccess()
        }
    }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                horizontal = MiteveDimens.OverscanHorizontalTv,
                vertical = MiteveDimens.OverscanVerticalTv,
            )
            .focusRequester(focusRequester),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = "Bienvenido de vuelta")
        Text(text = "Mismo login que la web, con D-pad + Enter", modifier = Modifier.padding(vertical = 8.dp))
        OutlinedTextField(
            value = state.email,
            onValueChange = { viewModel.onIntent(LoginIntent.EmailChange(it)) },
            label = { Text(text = "Correo electrónico") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
        )
        OutlinedTextField(
            value = state.password,
            onValueChange = { viewModel.onIntent(LoginIntent.PasswordChange(it)) },
            label = { Text(text = "Contraseña") },
            singleLine = true,
            visualTransformation = if (state.showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
        )
        state.message?.let {
            Text(text = it, color = androidx.compose.material3.MaterialTheme.colorScheme.error)
        }
        Button(
            onClick = { viewModel.onIntent(LoginIntent.Submit) },
            enabled = !state.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator()
            } else {
                Text(text = "Iniciar sesión")
            }
        }
        OutlinedButton(
            onClick = onRegister,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = "Crear cuenta")
        }
        TextButton(
            onClick = { viewModel.onIntent(LoginIntent.Guest) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = "Entrar como invitado")
        }
    }
}
