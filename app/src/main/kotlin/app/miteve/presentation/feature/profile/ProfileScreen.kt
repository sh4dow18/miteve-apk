package app.miteve.presentation.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.components.MitevePrimaryButton
import app.miteve.core.ui.components.MiteveSecondaryButton
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.AccentRedDark
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.MiteveMobileTypography
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SurfaceVariantDark
import app.miteve.presentation.navigation.ROUTE_ADMIN
import app.miteve.presentation.navigation.ROUTE_APP_INFO
import app.miteve.presentation.navigation.ROUTE_BUG
import app.miteve.presentation.navigation.ROUTE_FAQ
import app.miteve.presentation.navigation.ROUTE_HOME
import app.miteve.presentation.navigation.ROUTE_SUGGEST
import app.miteve.presentation.navigation.ROUTE_SWITCH
import app.miteve.presentation.navigation.profileDetailRoute
import coil.compose.AsyncImage

/**
 * Cuenta táctil espejo de ProfileTvScreen: héroe con avatar + badge y
 * tarjeta ACCIONES (Cambiar perfil, Cerrar sesión) con botones Fase 1.
 * El resto (historial, admin, analítica, enlaces) queda como estaba.
 */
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
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        typography = MiteveMobileTypography,
    ) {
        ProfileContent(
            state = state,
            onIntent = viewModel::onIntent,
            onOpen = onNavigate,
        )
    }
}

@Composable
private fun ProfileContent(
    state: ProfileUiState,
    onIntent: (ProfileIntent) -> Unit,
    onOpen: (String) -> Unit = {},
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "hero") {
            val profile = state.session.profile
            AccountHeroTv(
                name = profile?.name ?: "Invitado",
                avatarUrl = profile?.avatar,
                badgeVisible = profile != null,
            )
        }
        item(key = "actions") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, Gray400.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                    .background(SurfaceVariantDark.copy(alpha = 0.45f))
                    .padding(20.dp),
            ) {
                Text(
                    text = "ACCIONES",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = Gray400,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                MitevePrimaryButton(
                    text = "Cambiar perfil",
                    onClick = { onIntent(ProfileIntent.Switch) },
                    modifier = Modifier.fillMaxWidth(),
                )
                MiteveSecondaryButton(
                    text = "Cerrar sesión",
                    onClick = { onIntent(ProfileIntent.Logout) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                )
            }
        }
        item(key = "rest") {
            Column(modifier = Modifier.padding(16.dp)) {
                val profile = state.session.profile
                Text(
                    text = if (state.session.isAdmin) "Administrador" else "Usuario",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Gray400,
                )
                profile?.let {
                    MiteveSecondaryButton(
                        text = "Ver historial",
                        onClick = { onOpen(profileDetailRoute(it.id)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                    )
                }
                if (state.session.isAdmin) {
                    MiteveSecondaryButton(
                        text = "Administración",
                        onClick = { onOpen(ROUTE_ADMIN) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                    )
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
    }
}

private fun profileInitials(name: String): String = name.split(" ").take(2)
    .mapNotNull { it.firstOrNull()?.uppercase() }
    .joinToString("")

/** Héroe táctil espejo del TV: degradado rojo, avatar con inicial + badge. */
@Composable
private fun AccountHeroTv(
    name: String,
    avatarUrl: String?,
    badgeVisible: Boolean,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, Gray400.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .background(SurfaceVariantDark.copy(alpha = 0.45f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            AccentRed.copy(alpha = 0.4f),
                            AccentRedDark.copy(alpha = 0.25f),
                            BackgroundDark.copy(alpha = 0.85f),
                        ),
                    ),
                )
                .padding(20.dp),
            contentAlignment = Alignment.TopStart,
        ) {
            if (badgeVisible) {
                Text(
                    text = "PERFIL ACTIVO",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = AccentRed,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .border(1.dp, AccentRed.copy(alpha = 0.6f), RoundedCornerShape(50))
                        .background(BackgroundDark.copy(alpha = 0.4f))
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }
        }
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.padding(horizontal = 24.dp),
        ) {
            if (avatarUrl.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .offset(y = (-28).dp)
                        .size(96.dp)
                        .clip(CircleShape)
                        .border(4.dp, BackgroundDark, CircleShape)
                        .background(
                            Brush.linearGradient(listOf(AccentRed, AccentRedDark)),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = profileInitials(name),
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                        color = OnBackgroundDark,
                    )
                }
            } else {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .offset(y = (-28).dp)
                        .size(96.dp)
                        .clip(CircleShape)
                        .border(4.dp, BackgroundDark, CircleShape),
                )
            }
            Column(modifier = Modifier.padding(bottom = 20.dp)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = OnBackgroundDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Perfil seleccionado actualmente",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Gray400,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
        Box(modifier = Modifier.padding(2.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileContentPreview() {
    MiteveTheme {
        ProfileContent(state = ProfileUiState(), onIntent = {})
    }
}
