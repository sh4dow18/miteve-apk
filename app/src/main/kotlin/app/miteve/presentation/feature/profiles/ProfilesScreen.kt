package app.miteve.presentation.feature.profiles

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.components.AvatarRowSkeleton
import app.miteve.core.ui.components.MiteveEmpty
import app.miteve.core.ui.components.MiteveError
import app.miteve.core.ui.components.MitevePrimaryButton
import app.miteve.core.ui.components.MiteveSecondaryButton
import app.miteve.core.ui.components.SkeletonBox
import app.miteve.core.ui.components.SkeletonPulse
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.CtaGradientColors
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.MiteveMobileTypography
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SearchFieldBackground
import coil.compose.AsyncImage

/**
 * Espejo táctil de ProfilesTvScreen: título, rejilla centrada de avatares
 * cuadrados con degradado rojo e iniciales (todas las cards visibles, sin
 * slider), nombre debajo, tarjeta de Agregar y alta inline (sin modal).
 * Mismos textos e intents que antes.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfilesScreen(
    onDone: () -> Unit,
    viewModel: ProfilesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val latestOnDone by rememberUpdatedState(onDone)
    LaunchedEffect(viewModel) {
        viewModel.onSelected = { latestOnDone() }
    }
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        typography = MiteveMobileTypography,
    ) {
        ProfilesContent(state = state, onIntent = viewModel::onIntent)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfilesContent(
    state: ProfilesUiState,
    onIntent: (ProfilesIntent) -> Unit,
) {
    Crossfade(
        targetState = state.isLoading,
        animationSpec = tween(150),
        label = "skeleton-profiles",
    ) { loading ->
        when {
            loading -> ProfilesSkeleton()
            state.message != null && state.profiles.isEmpty() -> MiteveError(
                message = state.message,
                onRetry = { onIntent(ProfilesIntent.Retry) },
            )
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "¿Quién está viendo?",
                    style = MaterialTheme.typography.headlineMedium,
                    color = OnBackgroundDark,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
                if (state.profiles.isEmpty()) {
                    MiteveEmpty(message = "Sin perfiles")
                }
                // Rejilla centrada: todas las cards en pantalla, sin slider.
                // Máx. 5 perfiles + Agregar (límite 5); 3 por fila.
                FlowRow(
                    maxItemsInEachRow = 3,
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    state.profiles.forEach { profile ->
                        ProfileAvatar(
                            name = profile.name,
                            avatarUrl = profile.avatar,
                            placeholder = profile.name.take(2).uppercase(),
                            onClick = { onIntent(ProfilesIntent.Select(profile)) },
                        )
                    }
                    if (state.profiles.size < 5) {
                        ProfileAvatar(
                            name = "Agregar",
                            avatarUrl = null,
                            placeholder = "+",
                            onClick = { onIntent(ProfilesIntent.OpenDialog) },
                        )
                    }
                }
                if (state.showDialog) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 12.dp),
                    ) {
                        Text(
                            text = "Nuevo perfil",
                            style = MaterialTheme.typography.titleMedium,
                            color = OnBackgroundDark,
                        )
                        OutlinedTextField(
                            value = state.newName,
                            onValueChange = { onIntent(ProfilesIntent.NameChange(it)) },
                            label = { Text(text = "Nombre") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = SearchFieldBackground,
                                unfocusedContainerColor = SearchFieldBackground,
                                focusedBorderColor = AccentRed,
                                unfocusedBorderColor = AccentRed.copy(alpha = 0.6f),
                                focusedTextColor = OnBackgroundDark,
                                unfocusedTextColor = OnBackgroundDark,
                                cursorColor = OnBackgroundDark,
                                focusedLabelColor = Gray400,
                                unfocusedLabelColor = Gray400,
                            ),
                            modifier = Modifier.padding(top = 8.dp),
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 8.dp),
                        ) {
                            MitevePrimaryButton(
                                text = "Crear",
                                onClick = { onIntent(ProfilesIntent.Create) },
                            )
                            MiteveSecondaryButton(
                                text = "Cancelar",
                                onClick = { onIntent(ProfilesIntent.CloseDialog) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfilesSkeleton() {
    // Skeleton: título y fila de avatares mientras cargan los perfiles.
    SkeletonPulse {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            SkeletonBox(modifier = Modifier.width(220.dp).height(26.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(28.dp))
            AvatarRowSkeleton(avatarSize = 104.dp, count = 3)
        }
    }
}

/** Avatar estilo web: cuadrado redondeado con degradado rojo e inicial. */
@Composable
private fun ProfileAvatar(
    name: String,
    avatarUrl: String?,
    placeholder: String,
    onClick: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(104.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(CtaGradientColors))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (avatarUrl.isNullOrBlank()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                    color = OnBackgroundDark,
                )
            } else {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Text(
            text = name,
            style = MaterialTheme.typography.titleMedium,
            color = OnBackgroundDark,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF141414)
@Composable
private fun ProfilesContentPreview() {
    MiteveTheme {
        ProfilesContent(state = ProfilesUiState(isLoading = false), onIntent = {})
    }
}
