package app.miteve.presentation.feature.profiledetail

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.OutlinedButtonDefaults
import androidx.tv.material3.Text
import app.miteve.core.ui.components.MiteveEmptyTv
import app.miteve.core.ui.components.MiteveErrorTv
import app.miteve.core.ui.components.RowCardsSkeleton
import app.miteve.core.ui.components.SkeletonBox
import app.miteve.core.ui.components.SkeletonCircle
import app.miteve.core.ui.components.SkeletonPulse
import app.miteve.core.ui.components.ToggleRowsSkeleton
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.AccentRedDark
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SurfaceVariantDark
import app.miteve.core.ui.theme.TvDimens
import app.miteve.core.ui.tv.tvSafeArea
import app.miteve.domain.model.Content
import app.miteve.domain.model.PrefField
import app.miteve.presentation.components.ContentRowTv
import app.miteve.presentation.components.TvSectionCard
import app.miteve.presentation.components.TvSettingRowTv
import app.miteve.presentation.navigation.ROUTE_SWITCH
import app.miteve.presentation.navigation.detailRoute
import coil.compose.AsyncImage

/**
 * Réplica TV de ProfilePageTV web: héroe con degradado rojo + avatar con
 * inicial + nombre + estado + badge; tarjeta de información (nombre con
 * editar); tarjeta CONFIGURACIÓN con los 5 ajustes del perfil mostrado +
 * diagnóstico; historial como slider horizontal (ContentRowTv). Sin ID en el
 * UiState (no se muestra; documentado).
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun ProfileDetailTvScreen(
    onNavigate: (String) -> Unit,
    viewModel: ProfileDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val loadError = state.message
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    Crossfade(
        targetState = state.isLoading,
        animationSpec = tween(150),
        label = "skeleton-profile-detail-tv",
    ) { loading ->
        when {
            loading -> ProfileDetailTvSkeleton()
            loadError != null && state.history.isEmpty() && state.profileName == null ->
                MiteveErrorTv(
                    message = loadError,
                    onRetry = { viewModel.onIntent(ProfileDetailIntent.Retry) },
                    focusRequester = focusRequester,
                )
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .tvSafeArea()
                    .focusRequester(focusRequester),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                item(key = "header") {
                    ProfileHeroTv(
                        name = state.profileName ?: "Perfil",
                        avatarUrl = null,
                        badgeVisible = state.isCurrentProfile,
                        subtitle = if (state.isCurrentProfile) {
                            "Perfil seleccionado actualmente"
                        } else {
                            "Perfil"
                        },
                    )
                }
                item(key = "info") {
                    TvSectionCard(title = "Información del perfil") {
                        ProfileInfoRowTv(
                            label = "Nombre del perfil",
                            value = state.profileName ?: "Perfil",
                            onEdit = if (state.isCurrentProfile && !editing) {
                                {
                                    viewModel.onIntent(ProfileDetailIntent.EditName)
                                    editing = true
                                }
                            } else {
                                null
                            },
                            // Cambiar perfil en el mismo row del nombre (no en
                            // ACCIONES ni separado): navegación directa al switch.
                            onSwitchProfile = { onNavigate(ROUTE_SWITCH) },
                        )
                        if (editing) {
                            androidx.compose.material3.OutlinedTextField(
                                value = state.nameDraft,
                                onValueChange = { viewModel.onIntent(ProfileDetailIntent.NameChange(it)) },
                                label = { androidx.compose.material3.Text(text = "Nombre del perfil") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = BackgroundDark,
                                    unfocusedContainerColor = BackgroundDark,
                                    focusedBorderColor = AccentRed,
                                    unfocusedBorderColor = AccentRed.copy(alpha = 0.6f),
                                    focusedTextColor = OnBackgroundDark,
                                    unfocusedTextColor = OnBackgroundDark,
                                    cursorColor = OnBackgroundDark,
                                    focusedLabelColor = Gray400,
                                    unfocusedLabelColor = Gray400,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 8.dp),
                            ) {
                                Button(
                                    onClick = {
                                        viewModel.onIntent(ProfileDetailIntent.SaveName)
                                        editing = false
                                    },
                                    colors = ButtonDefaults.colors(
                                        containerColor = AccentRed,
                                        contentColor = OnBackgroundDark,
                                        focusedContainerColor = OnBackgroundDark,
                                        focusedContentColor = BackgroundDark,
                                    ),
                                ) {
                                    Text(text = if (state.savingName) "Guardando…" else "Guardar")
                                }
                                OutlinedButton(
                                    onClick = {
                                        viewModel.onIntent(ProfileDetailIntent.DismissDialog)
                                        editing = false
                                    },
                                    colors = OutlinedButtonDefaults.colors(
                                        containerColor = Color.Transparent,
                                        contentColor = OnBackgroundDark,
                                        focusedContainerColor = OnBackgroundDark,
                                        focusedContentColor = BackgroundDark,
                                    ),
                                ) {
                                    Text(text = "Cancelar")
                                }
                            }
                        }
                        state.message?.let {
                            Text(
                                text = it,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                    }
                }
                item(key = "settings") {
                    TvSectionCard(title = "Configuración del perfil") {
                        // Los 5 ajustes de la web, del perfil mostrado (no del de la
                        // sesión): persisten en DataStore vía ProfilePrefs. Cableado:
                        // calidad/subs/recomendaciones/autoskip; adulto persiste a la
                        // espera de marca del backend.
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            TvSettingRowTv(
                                title = "Saltar automáticamente intros y resúmenes",
                                subtitle = "El reproductor TV salta sin pedir confirmación",
                                checked = state.prefs.autoSkip,
                                onToggle = { viewModel.onIntent(ProfileDetailIntent.TogglePref(PrefField.AUTO_SKIP)) },
                            )
                            TvSettingRowTv(
                                title = "Calidad reducida por defecto (SD)",
                                subtitle = "El reproductor inicia en la variante de menor calidad",
                                checked = state.prefs.lowQualitySd,
                                onToggle = { viewModel.onIntent(ProfileDetailIntent.TogglePref(PrefField.LOW_QUALITY_SD)) },
                            )
                            TvSettingRowTv(
                                title = "Subtítulos desactivados por defecto",
                                subtitle = "El reproductor inicia sin subtítulos",
                                checked = state.prefs.subtitlesOff,
                                onToggle = { viewModel.onIntent(ProfileDetailIntent.TogglePref(PrefField.SUBTITLES_OFF)) },
                            )
                            TvSettingRowTv(
                                title = "Perfil adulto",
                                subtitle = "Permitir contenido para adultos (pendiente de marca del backend)",
                                checked = state.prefs.adultProfile,
                                onToggle = { viewModel.onIntent(ProfileDetailIntent.TogglePref(PrefField.ADULT_PROFILE)) },
                            )
                            TvSettingRowTv(
                                title = "Recomendaciones personalizadas",
                                subtitle = "Muestra recomendados según tu historial en el inicio",
                                checked = state.prefs.personalizedRecs,
                                onToggle = { viewModel.onIntent(ProfileDetailIntent.TogglePref(PrefField.PERSONALIZED_RECS)) },
                            )
                            TvSettingRowTv(
                                title = "Compartir datos de diagnóstico",
                                subtitle = "Ayuda a mejorar Miteve con datos anónimos de uso",
                                checked = state.analyticsEnabled,
                                onToggle = { viewModel.onIntent(ProfileDetailIntent.ToggleAnalytics) },
                            )
                        }
                    }
                }
                item(key = "history") {
                    if (state.history.isEmpty()) {
                        TvSectionCard(title = "Historial de visualización") {
                            MiteveEmptyTv(message = "No hay contenido en el historial.")
                        }
                    } else {
                        // Slider horizontal con el mismo componente de filas del resto
                        // de páginas; el caption viaja en timeLabelFor de cada card.
                        ContentRowTv(
                            title = "Historial de visualización (${state.history.size})",
                            items = state.history.map {
                                Content(id = it.contentId, title = it.title, cover = it.cover)
                            },
                            onItemClick = { onNavigate(detailRoute(it)) },
                            timeLabelFor = { content ->
                                state.history.find { it.contentId == content.id }?.let { entry ->
                                    buildString {
                                        append(if (entry.viewCount == 1) "1 vez" else "${entry.viewCount} veces")
                                        formatHistoryDate(entry.viewedAt).takeIf { it.isNotBlank() }?.let {
                                            append(" • $it")
                                        }
                                    }
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileDetailTvSkeleton() {
    // Skeleton: héroe, secciones de ajustes e historial mientras carga en TV.
    SkeletonPulse {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .tvSafeArea()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SkeletonCircle(size = 112.dp)
                Spacer(Modifier.width(16.dp))
                Column {
                    SkeletonBox(modifier = Modifier.width(180.dp).height(20.dp), cornerRadius = 6.dp)
                    Spacer(Modifier.height(8.dp))
                    SkeletonBox(modifier = Modifier.width(120.dp).height(14.dp), cornerRadius = 6.dp)
                }
            }
            Spacer(Modifier.height(24.dp))
            SkeletonBox(modifier = Modifier.width(140.dp).height(18.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(12.dp))
            ToggleRowsSkeleton(count = 3)
            Spacer(Modifier.height(24.dp))
            SkeletonBox(modifier = Modifier.width(140.dp).height(18.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(12.dp))
            RowCardsSkeleton(
                cardWidth = TvDimens.cardWidth,
                cardHeight = 180.dp,
                spacing = TvDimens.cardSpacing,
            )
        }
    }
}

/** Héroe web: degradado rojo, badge PERFIL ACTIVO, avatar con inicial + nombre.
 * La raíz es enfocable sin acción (sin anillo ni escala): así ARRIBA desde
 * INFORMACIÓN/Historial siempre puede subir a ver la cabecera completa, como
 * el hero del resto de páginas. */
@Composable
private fun ProfileHeroTv(
    name: String,
    avatarUrl: String?,
    badgeVisible: Boolean,
    subtitle: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .focusable()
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .border(1.dp, AccentRed.copy(alpha = 0.6f), RoundedCornerShape(50))
                        .background(BackgroundDark.copy(alpha = 0.4f))
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = "PERFIL ACTIVO",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = AccentRed,
                    )
                }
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
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .border(4.dp, BackgroundDark, androidx.compose.foundation.shape.CircleShape)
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
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .border(4.dp, BackgroundDark, androidx.compose.foundation.shape.CircleShape),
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
                    text = subtitle,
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

/** Fila de información web: icono + etiqueta + valor (+ editar y cambiar perfil). */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun ProfileInfoRowTv(
    label: String,
    value: String,
    onEdit: (() -> Unit)?,
    onSwitchProfile: (() -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, Gray400.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            .background(BackgroundDark.copy(alpha = 0.4f))
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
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
        if (onEdit != null) {
            // El Icon de material3 no hereda el contentColor del Button tv:
            // sin tint propio quedaba blanco sobre blanco en foco.
            var editFocused by remember { mutableStateOf(false) }
            Button(
                onClick = onEdit,
                colors = ButtonDefaults.colors(
                    containerColor = if (editFocused) OnBackgroundDark else AccentRed,
                    contentColor = if (editFocused) BackgroundDark else OnBackgroundDark,
                    focusedContainerColor = OnBackgroundDark,
                    focusedContentColor = BackgroundDark,
                ),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                modifier = Modifier
                    .heightIn(min = 40.dp)
                    .onFocusChanged { editFocused = it.isFocused },
            ) {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Editar nombre",
                    tint = if (editFocused) BackgroundDark else OnBackgroundDark,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        if (onSwitchProfile != null) {
            var switchFocused by remember { mutableStateOf(false) }
            Button(
                onClick = onSwitchProfile,
                colors = ButtonDefaults.colors(
                    containerColor = if (switchFocused) OnBackgroundDark else AccentRed,
                    contentColor = if (switchFocused) BackgroundDark else OnBackgroundDark,
                    focusedContainerColor = OnBackgroundDark,
                    focusedContentColor = BackgroundDark,
                ),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                modifier = Modifier
                    .heightIn(min = 40.dp)
                    .onFocusChanged { switchFocused = it.isFocused },
            ) {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null,
                    tint = if (switchFocused) BackgroundDark else OnBackgroundDark,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Cambiar perfil",
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
    }
}
