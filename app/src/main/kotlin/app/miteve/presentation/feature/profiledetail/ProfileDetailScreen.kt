package app.miteve.presentation.feature.profiledetail

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import app.miteve.core.ui.components.MiteveEmpty
import app.miteve.core.ui.components.MiteveError
import app.miteve.core.ui.components.MiteveSecondaryButton
import app.miteve.core.ui.components.RowCardsSkeleton
import app.miteve.core.ui.components.SkeletonBox
import app.miteve.core.ui.components.SkeletonCircle
import app.miteve.core.ui.components.SkeletonPulse
import app.miteve.core.ui.components.ToggleRowsSkeleton
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.AccentRedDark
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.MiteveMobileTypography
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SurfaceVariantDark
import app.miteve.domain.model.HistoryEntry
import app.miteve.domain.model.PrefField
import app.miteve.presentation.components.ContentCard
import app.miteve.presentation.navigation.ROUTE_SWITCH
import app.miteve.presentation.navigation.detailRoute
import coil.compose.AsyncImage

/**
 * Espejo táctil de ProfileDetailTvScreen: héroe con avatar + badge,
 * tarjeta INFORMACIÓN con nombre y editar, tarjeta CONFIGURACIÓN con los
 * 6 ajustes del perfil (mismos textos e intents que TV) e historial como
 * slider horizontal. Sin foco D-pad.
 */
@Composable
fun ProfileDetailScreen(
    onNavigate: (String) -> Unit,
    viewModel: ProfileDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        typography = MiteveMobileTypography,
    ) {
        ProfileDetailContent(
            state = state,
            onIntent = viewModel::onIntent,
            onOpenDetail = { onNavigate(detailRoute(it)) },
            onSwitchProfile = { onNavigate(ROUTE_SWITCH) },
        )
    }
}

@Composable
private fun ProfileDetailContent(
    state: ProfileDetailUiState,
    onIntent: (ProfileDetailIntent) -> Unit,
    onOpenDetail: (String) -> Unit,
    onSwitchProfile: () -> Unit,
) {
    Crossfade(
        targetState = state.isLoading,
        animationSpec = tween(150),
        label = "skeleton-profile-detail",
    ) { loading ->
        when {
            loading -> ProfileDetailSkeleton()
            state.message != null && state.history.isEmpty() && state.profileName == null ->
                MiteveError(message = state.message, onRetry = { onIntent(ProfileDetailIntent.Retry) })
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
            ) {
                item(key = "header") {
                    ProfileHero(
                        name = state.profileName ?: "Perfil",
                        avatarUrl = null,
                        subtitle = if (state.isCurrentProfile) {
                            "Perfil seleccionado actualmente"
                        } else {
                            "Perfil"
                        },
                    )
                }
                item(key = "info") {
                    SectionCard(title = "Información del perfil") {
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
                                    text = "nombre del perfil".uppercase(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Gray400,
                                )
                                Text(
                                    text = state.profileName ?: "Perfil",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OnBackgroundDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                            if (state.isCurrentProfile) {
                                IconButton(
                                    onClick = { onIntent(ProfileDetailIntent.EditName) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(AccentRed),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = "Editar nombre",
                                        tint = OnBackgroundDark,
                                    )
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
                if (state.isCurrentProfile) {
                    item(key = "switch") {
                        SectionCard(title = "Sesión") {
                            MiteveSecondaryButton(
                                text = "Cambiar de perfil",
                                onClick = onSwitchProfile,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
                item(key = "settings") {
                    SectionCard(title = "Configuración del perfil") {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            SettingSwitchRow(
                                title = "Saltar automáticamente intros y resúmenes",
                                subtitle = "El reproductor salta sin pedir confirmación",
                                checked = state.prefs.autoSkip,
                                onToggle = { onIntent(ProfileDetailIntent.TogglePref(PrefField.AUTO_SKIP)) },
                            )
                            SettingSwitchRow(
                                title = "Calidad reducida por defecto (SD)",
                                subtitle = "El reproductor inicia en la variante de menor calidad",
                                checked = state.prefs.lowQualitySd,
                                onToggle = { onIntent(ProfileDetailIntent.TogglePref(PrefField.LOW_QUALITY_SD)) },
                            )
                            SettingSwitchRow(
                                title = "Subtítulos desactivados por defecto",
                                subtitle = "El reproductor inicia sin subtítulos",
                                checked = state.prefs.subtitlesOff,
                                onToggle = { onIntent(ProfileDetailIntent.TogglePref(PrefField.SUBTITLES_OFF)) },
                            )
                            SettingSwitchRow(
                                title = "Perfil adulto",
                                subtitle = "Permitir contenido para adultos (pendiente de marca del backend)",
                                checked = state.prefs.adultProfile,
                                onToggle = { onIntent(ProfileDetailIntent.TogglePref(PrefField.ADULT_PROFILE)) },
                            )
                            SettingSwitchRow(
                                title = "Recomendaciones personalizadas",
                                subtitle = "Muestra recomendados según tu historial en el inicio",
                                checked = state.prefs.personalizedRecs,
                                onToggle = { onIntent(ProfileDetailIntent.TogglePref(PrefField.PERSONALIZED_RECS)) },
                            )
                            SettingSwitchRow(
                                title = "Compartir datos de diagnóstico",
                                subtitle = "Ayuda a mejorar Miteve con datos anónimos de uso",
                                checked = state.analyticsEnabled,
                                onToggle = { onIntent(ProfileDetailIntent.ToggleAnalytics) },
                            )
                        }
                    }
                }
                item(key = "history-title") {
                    Text(
                        text = "Historial de visualización (${state.history.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = OnBackgroundDark,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
                if (state.history.isEmpty()) {
                    item(key = "history-empty") {
                        MiteveEmpty(message = "No hay contenido en el historial.")
                    }
                } else {
                    item(key = "history-row") {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                        ) {
                            items(state.history, key = { it.id }) { entry ->
                                ContentCard(
                                    title = entry.title,
                                    artworkUrl = entry.cover,
                                    progress = 0f,
                                    onClick = { onOpenDetail(entry.contentId) },
                                    timeLabel = buildString {
                                        append(if (entry.viewCount == 1) "1 vez" else "${entry.viewCount} veces")
                                        formatHistoryDate(entry.viewedAt).takeIf { it.isNotBlank() }?.let {
                                            append(" • $it")
                                        }
                                    },
                                    modifier = Modifier.width(140.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    if (state.showNameDialog) {
        AlertDialog(
            onDismissRequest = { onIntent(ProfileDetailIntent.DismissDialog) },
            title = { Text(text = "Editar nombre") },
            text = {
                OutlinedTextField(
                    value = state.nameDraft,
                    onValueChange = { onIntent(ProfileDetailIntent.NameChange(it)) },
                    label = { Text(text = "Nombre del perfil") },
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(
                    onClick = { onIntent(ProfileDetailIntent.SaveName) },
                    enabled = !state.savingName,
                ) {
                    Text(text = if (state.savingName) "Guardando…" else "Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { onIntent(ProfileDetailIntent.DismissDialog) }) {
                    Text(text = "Cancelar")
                }
            },
        )
    }
}

@Composable
private fun ProfileDetailSkeleton() {
    // Skeleton: héroe, secciones de ajustes e historial mientras carga el perfil.
    SkeletonPulse {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SkeletonCircle(size = 96.dp)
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
                cardWidth = 140.dp,
                cardHeight = 210.dp,
                spacing = 12.dp,
            )
        }
    }
}

/** Héroe táctil espejo del TV: degradado rojo, badge, avatar e iniciales. */
@Composable
private fun ProfileHero(
    name: String,
    avatarUrl: String?,
    subtitle: String,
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
            val avatarModifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .border(4.dp, BackgroundDark, CircleShape)
            if (avatarUrl.isNullOrBlank()) {
                Box(
                    modifier = avatarModifier.background(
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
                    modifier = avatarModifier,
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

/** Tarjeta de sección web: título pequeño + contenido en card con borde. */
@Composable
private fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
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

/** Fila de ajuste táctil con switch, mismos textos que TV. */
@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onToggle(!checked) }
            .padding(vertical = 8.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = OnBackgroundDark,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Gray400,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileDetailPreview() {
    MiteveTheme {
        ProfileDetailContent(
            state = ProfileDetailUiState(
                isLoading = false,
                profileName = "Ana",
                isCurrentProfile = true,
                history = listOf(
                    HistoryEntry(id = 1, contentId = "c1", title = "Dune", viewCount = 3, viewedAt = "2026-11-20T10:00:00Z"),
                ),
            ),
            onIntent = {},
            onOpenDetail = {},
            onSwitchProfile = {},
        )
    }
}
