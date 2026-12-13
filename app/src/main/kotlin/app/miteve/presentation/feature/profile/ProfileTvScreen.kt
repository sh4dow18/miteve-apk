package app.miteve.presentation.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.AccentRedDark
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SurfaceVariantDark
import app.miteve.core.ui.tv.tvSafeArea
import app.miteve.domain.model.PrefField
import app.miteve.presentation.navigation.ROUTE_ADMIN
import app.miteve.presentation.navigation.ROUTE_HOME
import app.miteve.presentation.navigation.ROUTE_SWITCH
import app.miteve.presentation.navigation.profileDetailRoute
import coil.compose.AsyncImage

/**
 * Réplica TV de ProfilePageTV web para la cuenta actual: héroe con degradado
 * rojo + avatar + badge PERFIL ACTIVO; tarjetas INFORMACIÓN (nombre, ID y rol
 * reales) y ACCIONES (detalle/historial, cambiar perfil, cerrar sesión,
 * administración si aplica); tarjeta CONFIGURACIÓN con los 5 ajustes de la web
 * persistidos por perfil (DataStore) + diagnóstico. Cableado real: calidad SD
 * inicial, subs off, recomendaciones y autoskip TV; adulto persiste pendiente
 * de marca del backend (ver ProfilePrefs).
 * Ayuda/FAQ/Info/Bug/Sugerir viven en el rail, no se duplican aquí.
 */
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
    val profile = state.session.profile
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .tvSafeArea()
            .focusRequester(focusRequester),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item(key = "header") {
            ProfileHeroTv(
                name = profile?.name ?: "Invitado",
                avatarUrl = profile?.avatar,
                badgeVisible = profile != null,
            )
        }
        item(key = "cards") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                TvSectionCard(
                    title = "Información del perfil",
                    modifier = Modifier.weight(1f),
                ) {
                    ProfileInfoLineTv(label = "Nombre del perfil", value = profile?.name ?: "Invitado")
                    if (profile != null) {
                        ProfileInfoLineTv(
                            label = "ID del perfil",
                            value = profile.id,
                            modifier = Modifier.padding(top = 12.dp),
                        )
                    }
                    ProfileInfoLineTv(
                        label = "Rol",
                        value = if (state.session.isAdmin) "Administrador" else "Usuario",
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
                TvSectionCard(
                    title = "Acciones",
                    modifier = Modifier.weight(1f),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (profile != null) {
                            TvActionRowTv(
                                icon = Icons.Filled.History,
                                title = "Mi cuenta",
                                subtitle = "Ver detalle e historial",
                                onClick = { onNavigate(profileDetailRoute(profile.id)) },
                            )
                        }
                        TvActionRowTv(
                            icon = Icons.Filled.Refresh,
                            title = "Cambiar perfil",
                            subtitle = "Seleccionar otro perfil",
                            onClick = { viewModel.onIntent(ProfileIntent.Switch) },
                        )
                        if (state.session.isAdmin) {
                            TvActionRowTv(
                                icon = Icons.Filled.AdminPanelSettings,
                                title = "Administración",
                                subtitle = "Gestión de contenido",
                                onClick = { onNavigate(ROUTE_ADMIN) },
                            )
                        }
                        if (state.session.isLoggedIn) {
                            TvActionRowTv(
                                icon = Icons.AutoMirrored.Filled.Login,
                                title = "Cerrar sesión",
                                subtitle = "Salir de la cuenta",
                                onClick = { viewModel.onIntent(ProfileIntent.Logout) },
                            )
                        }
                    }
                }
            }
        }
        item(key = "settings") {
            TvSectionCard(title = "Configuración del perfil") {
                // Los 5 ajustes de la web, persistidos por perfil en DataStore.
                // Cableado: calidad/subs/recomendaciones/autoskip; adulto pendiente
                // (el backend no expone marca de adulto). Ver ProfilePrefs.
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TvSettingRowTv(
                    title = "Saltar automáticamente intros y resúmenes",
                    subtitle = "El reproductor TV salta sin pedir confirmación",
                    checked = state.prefs.autoSkip,
                    onToggle = { viewModel.onIntent(ProfileIntent.TogglePref(PrefField.AUTO_SKIP)) },
                )
                TvSettingRowTv(
                    title = "Calidad reducida por defecto (SD)",
                    subtitle = "El reproductor inicia siempre en SD 360p",
                    checked = state.prefs.lowQualitySd,
                    onToggle = { viewModel.onIntent(ProfileIntent.TogglePref(PrefField.LOW_QUALITY_SD)) },
                )
                TvSettingRowTv(
                    title = "Subtítulos desactivados por defecto",
                    subtitle = "El reproductor inicia sin subtítulos",
                    checked = state.prefs.subtitlesOff,
                    onToggle = { viewModel.onIntent(ProfileIntent.TogglePref(PrefField.SUBTITLES_OFF)) },
                )
                TvSettingRowTv(
                    title = "Perfil adulto",
                    subtitle = "Permitir contenido para adultos (pendiente de marca del backend)",
                    checked = state.prefs.adultProfile,
                    onToggle = { viewModel.onIntent(ProfileIntent.TogglePref(PrefField.ADULT_PROFILE)) },
                )
                TvSettingRowTv(
                    title = "Recomendaciones personalizadas",
                    subtitle = "Muestra recomendados según tu historial en el inicio",
                    checked = state.prefs.personalizedRecs,
                    onToggle = { viewModel.onIntent(ProfileIntent.TogglePref(PrefField.PERSONALIZED_RECS)) },
                )
                TvSettingRowTv(
                    title = "Compartir datos de diagnóstico",
                    subtitle = "Ayuda a mejorar Miteve con datos anónimos de uso",
                    checked = state.analyticsEnabled,
                    onToggle = { viewModel.onIntent(ProfileIntent.Analytics(it)) },
                )
                }
            }
        }
    }
}

/** Héroe web: degradado rojo, badge PERFIL ACTIVO, avatar con inicial + nombre. */
@Composable
private fun ProfileHeroTv(
    name: String,
    avatarUrl: String?,
    badgeVisible: Boolean,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, Gray400.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .background(SurfaceVariantDark.copy(alpha = 0.45f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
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
                        .offset(y = -28.dp)
                        .size(112.dp)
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
                        .offset(y = -28.dp)
                        .size(112.dp)
                        .clip(CircleShape)
                        .border(4.dp, BackgroundDark, CircleShape),
                )
            }
            Column(modifier = Modifier.padding(bottom = 20.dp)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.headlineMedium,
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

private fun profileInitials(name: String): String = name.split(" ").take(2)
    .mapNotNull { it.firstOrNull()?.uppercase() }
    .joinToString("")

/** Tarjeta de sección web: título pequeño + contenido en card con borde. */
@Composable
private fun TvSectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, Gray400.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .background(SurfaceVariantDark.copy(alpha = 0.45f))
            .padding(20.dp),
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = Gray400,
            modifier = Modifier.padding(bottom = 12.dp),
        )
        content()
    }
}

/** Fila de información web: etiqueta + valor. */
@Composable
private fun ProfileInfoLineTv(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, Gray400.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            .background(BackgroundDark.copy(alpha = 0.4f))
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.bodySmall,
            color = Gray400,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = OnBackgroundDark,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

/** Fila de acción web como botón TV: reposo propio, foco blanco. */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun TvActionRowTv(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Button(
        onClick = onClick,
        colors = ButtonDefaults.colors(
            containerColor = if (focused) OnBackgroundDark else Color.Transparent,
            contentColor = if (focused) BackgroundDark else OnBackgroundDark,
            focusedContainerColor = OnBackgroundDark,
            focusedContentColor = BackgroundDark,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .onFocusChanged { focused = it.isFocused },
    ) {
        androidx.compose.material3.Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (focused) BackgroundDark else Gray400,
            modifier = Modifier.size(24.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (focused) BackgroundDark else Gray400,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Toggle estilo switch web en fila enfocable TV. */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun TvSettingRowTv(
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Button(
        onClick = { onToggle(!checked) },
        colors = ButtonDefaults.colors(
            containerColor = if (focused) OnBackgroundDark else Color.Transparent,
            contentColor = if (focused) BackgroundDark else OnBackgroundDark,
            focusedContainerColor = OnBackgroundDark,
            focusedContentColor = BackgroundDark,
        ),
        // Sin zoom en foco: solo fondo blanco (el escalado por defecto
        // agrandaba fila y switch). Cards y resto intactos.
        scale = ButtonDefaults.scale(focusedScale = 1f),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .onFocusChanged { focused = it.isFocused },
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (focused) BackgroundDark else Gray400,
            )
        }
        Box(
            modifier = Modifier
                .size(width = 52.dp, height = 28.dp)
                .clip(RoundedCornerShape(50))
                .background(if (checked) AccentRed else Gray400.copy(alpha = 0.3f)),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(OnBackgroundDark),
            )
        }
    }
}
