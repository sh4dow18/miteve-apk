package app.miteve.presentation.feature.register

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.theme.MiteveTheme

@Composable
fun RegisterScreen(
    onSuccess: () -> Unit,
    onLogin: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.success) {
        if (state.success) {
            onSuccess()
        }
    }
    RegisterContent(state = state, onIntent = viewModel::onIntent, onLogin = onLogin)
}

@Composable
private fun RegisterContent(
    state: RegisterUiState,
    onIntent: (RegisterIntent) -> Unit,
    onLogin: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        Text(text = "Crea tu cuenta", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = state.name,
            onValueChange = { onIntent(RegisterIntent.NameChange(it)) },
            label = { Text(text = "Nombre") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
        )
        OutlinedTextField(
            value = state.email,
            onValueChange = { onIntent(RegisterIntent.EmailChange(it)) },
            label = { Text(text = "Correo") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
        )
        OutlinedTextField(
            value = state.password,
            onValueChange = { onIntent(RegisterIntent.PasswordChange(it)) },
            label = { Text(text = "Contraseña (8+)") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 8.dp),
        ) {
            Checkbox(checked = state.agreed, onCheckedChange = { onIntent(RegisterIntent.ToggleAgreed) })
            Text(text = "Acepto términos y privacidad")
        }
        state.message?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error)
        }
        Button(
            onClick = { onIntent(RegisterIntent.Submit) },
            enabled = !state.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
        ) {
            Text(text = "Crear cuenta")
        }
        TextButton(onClick = onLogin, modifier = Modifier.fillMaxWidth()) {
            Text(text = "Ya tengo cuenta")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RegisterContentPreview() {
    MiteveTheme {
        RegisterContent(state = RegisterUiState(), onIntent = {}, onLogin = {})
    }
}
