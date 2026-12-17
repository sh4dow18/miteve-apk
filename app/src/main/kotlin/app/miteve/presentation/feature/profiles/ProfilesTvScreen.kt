package app.miteve.presentation.feature.profiles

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text as PhoneText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import app.miteve.core.ui.components.AvatarRowSkeleton
import app.miteve.core.ui.components.MiteveEmptyTv
import app.miteve.core.ui.components.MiteveErrorTv
import app.miteve.core.ui.components.SkeletonBox
import app.miteve.core.ui.components.SkeletonPulse
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.CtaGradientColors
import app.miteve.core.ui.theme.Gray300
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SearchFieldBackground
import app.miteve.core.ui.theme.TvDimens
import app.miteve.core.ui.tv.tvSafeArea
import coil.compose.AsyncImage

/**
 * Espejo web de profile/switch: título, fila horizontal centrada de avatares
 * cuadrados con degradado rojo (token CtaGradientColors), iniciales blancas
 * y nombre debajo; tarjeta de Agregar y alta inline (sin modal en TV).
 * Foco = borde blanco grueso sin zoom ni cambio de fondo. Mismos textos e
 * intents que phone.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun ProfilesTvScreen(
    onDone: () -> Unit,
    viewModel: ProfilesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    var initialFocusDone by rememberSaveable { mutableStateOf(false) }
    val errorMessage = state.message
    // Navegación por estado (no solo por callback): al confirmarse la
    // selección en DataStore se observa el id y se sale a HOME.
    LaunchedEffect(state.selectedProfileId) {
        if (state.selectedProfileId != null) {
            onDone()
        }
    }
    // El foco inicial va al primer avatar (la Column raíz no es enfocable,
    // pedirle foco era no-op y dejaba al D-pad sin nada que mover).
    LaunchedEffect(state.profiles) {
        if (!initialFocusDone && state.profiles.isNotEmpty()) {
            initialFocusDone = true
            focusRequester.requestFocus()
        }
    }
    Crossfade(
        targetState = state.isLoading,
        animationSpec = tween(150),
        label = "skeleton-profiles-tv",
    ) { loading ->
        when {
            loading -> ProfilesTvSkeleton()
            errorMessage != null && state.profiles.isEmpty() -> MiteveErrorTv(
                message = errorMessage,
                onRetry = { viewModel.onIntent(ProfilesIntent.Retry) },
                focusRequester = focusRequester,
            )
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .tvSafeArea(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "¿Quién está viendo?",
                    style = MaterialTheme.typography.headlineMedium,
                    color = OnBackgroundDark,
                    modifier = Modifier.padding(vertical = TvDimens.sectionTitleVertical),
                )
                if (state.profiles.isEmpty()) {
                    MiteveEmptyTv(message = "Sin perfiles")
                }
                // Fila horizontal centrada estilo web: avatares cuadrados con
                // degradado rojo, iniciales centradas y nombre DEBAJO.
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(
                        TvDimens.cardSpacing,
                        Alignment.CenterHorizontally,
                    ),
                    contentPadding = PaddingValues(bottom = TvDimens.cardSpacing),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    itemsIndexed(state.profiles, key = { _, it -> it.id }) { index, profile ->
                        ProfileAvatarTv(
                            name = profile.name,
                            avatarUrl = profile.avatar,
                            placeholder = profile.name.take(2).uppercase(),
                            onClick = { viewModel.onIntent(ProfilesIntent.Select(profile)) },
                            focusRequester = if (index == 0) focusRequester else null,
                        )
                    }
                    if (state.profiles.size < 5) {
                        item(key = "add") {
                            ProfileAvatarTv(
                                name = "Agregar",
                                avatarUrl = null,
                                placeholder = "+",
                                onClick = { viewModel.onIntent(ProfilesIntent.OpenDialog) },
                            )
                        }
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
                            onValueChange = { viewModel.onIntent(ProfilesIntent.NameChange(it)) },
                            label = { PhoneText(text = "Nombre") },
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
                            Button(
                                onClick = { viewModel.onIntent(ProfilesIntent.Create) },
                                colors = ButtonDefaults.colors(
                                    containerColor = AccentRed,
                                    contentColor = OnBackgroundDark,
                                    focusedContainerColor = OnBackgroundDark,
                                    focusedContentColor = BackgroundDark,
                                ),
                                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                                modifier = Modifier.heightIn(min = 52.dp),
                            ) {
                                Text(
                                    text = "Crear",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                            OutlinedButton(
                                onClick = { viewModel.onIntent(ProfilesIntent.CloseDialog) },
                                colors = OutlinedButtonDefaults.colors(
                                    contentColor = OnBackgroundDark,
                                    focusedContentColor = BackgroundDark,
                                ),
                                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                                modifier = Modifier.heightIn(min = 52.dp),
                            ) {
                                Text(
                                    text = "Cancelar",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfilesTvSkeleton() {
    // Skeleton: título y fila de avatares mientras cargan los perfiles en TV.
    SkeletonPulse {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .tvSafeArea(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            SkeletonBox(modifier = Modifier.width(220.dp).height(26.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(28.dp))
            AvatarRowSkeleton(avatarSize = 160.dp, count = 3)
        }
    }
}

/** Avatar estilo web: cuadrado 160dp redondeado con degradado rojo e inicial;
 * nombre debajo en texto claro. Foco = borde blanco grueso, sin zoom. */
@Composable
private fun ProfileAvatarTv(
    name: String,
    avatarUrl: String?,
    placeholder: String,
    onClick: () -> Unit,
    focusRequester: FocusRequester? = null,
) {
    var focused by remember { mutableStateOf(false) }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.onFocusChanged { focused = it.isFocused },
    ) {
        Box(
            modifier = Modifier
                .size(160.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(CtaGradientColors))
                .border(
                    width = if (focused) 4.dp else 0.dp,
                    color = if (focused) OnBackgroundDark else Color.Transparent,
                    shape = RoundedCornerShape(16.dp),
                )
                // Un solo target de foco+click (patrón del rail): con
                // focusable()+clickable() anidados el CENTER no llegaba al
                // onClick y el foco se perdía. Sin zoom ni cambio de fondo.
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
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
            color = if (focused) OnBackgroundDark else Gray300,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 12.dp),
        )
    }
}
