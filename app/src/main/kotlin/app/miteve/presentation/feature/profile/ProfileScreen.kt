package app.miteve.presentation.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import app.miteve.presentation.navigation.ROUTE_HOME
import app.miteve.presentation.navigation.ROUTE_SWITCH
import coil.compose.AsyncImage

/**
 * Touch Account mirroring ProfileTvScreen: hero with avatar + badge and
 * ACCIONES card (Cambiar perfil, Cerrar sesión) with Phase 1 buttons.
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
        )
    }
}

@Composable
private fun ProfileContent(
    state: ProfileUiState,
    onIntent: (ProfileIntent) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "hero") {
            val profile = state.session.profile
            AccountHeroTv(
                name = profile?.name ?: "Invitado",
                avatarUrl = profile?.avatar,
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
    }
}

private fun profileInitials(name: String): String = name.split(" ").take(2)
    .mapNotNull { it.firstOrNull()?.uppercase() }
    .joinToString("")

/** Touch hero mirroring the TV one: red gradient, avatar with initial. */
@Composable
private fun AccountHeroTv(
    name: String,
    avatarUrl: String?,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, Gray400.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .background(SurfaceVariantDark.copy(alpha = 0.45f)),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
        ) {
            if (avatarUrl.isNullOrBlank()) {
                Box(
                    modifier = Modifier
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
                        .size(96.dp)
                        .clip(CircleShape)
                        .border(4.dp, BackgroundDark, CircleShape),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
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
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileContentPreview() {
    MiteveTheme {
        ProfileContent(state = ProfileUiState(), onIntent = {})
    }
}
