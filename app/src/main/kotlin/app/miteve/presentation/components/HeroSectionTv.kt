package app.miteve.presentation.components

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.Gray600
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.StarYellow
import app.miteve.core.ui.theme.SurfaceVariantDark
import app.miteve.core.ui.theme.TvDimens
import app.miteve.core.ui.theme.White90
import app.miteve.domain.model.Content
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

/**
 * Hero TV espejo de HeroSectionTV web: backdrop full-cover con degradados
 * (horizontal negro→transparente + vertical #141414→transparente), contenido
 * a la izquierda (título display, sinopsis gris, metadata, Reproducir blanco
 * + Más información gris) y mute circular abajo-derecha. Tráiler con
 * autoplay silenciado cuando hay; si no, backdrop.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun HeroSectionTv(
    content: Content,
    onPlay: () -> Unit,
    onDetail: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val art = content.background.ifBlank { content.displayArtwork }
    val trailer = content.trailer
    var muted by rememberSaveable { mutableStateOf(true) }
    Log.d("HeroTv", "build=hero-web-v1 art blank=${art.isBlank()} trailer=${trailer.isNotBlank()}")
    val playFocus = remember { FocusRequester() }
    var initialFocusDone by rememberSaveable { mutableStateOf(false) }
    val heroBiv = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    val showFullHero: () -> Unit = { scope.launch { heroBiv.bringIntoView() } }
    LaunchedEffect(Unit) {
        if (!initialFocusDone) {
            initialFocusDone = true
            playFocus.requestFocus()
            heroBiv.bringIntoView()
        }
    }
    var bannerFocused by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(TvDimens.heroHeight)
            .background(SurfaceVariantDark)
            .bringIntoViewRequester(heroBiv),
    ) {
        if (art.isBlank() && trailer.isBlank()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = content.title.firstOrNull()?.uppercase() ?: "•",
                    style = MaterialTheme.typography.displayLarge,
                    color = Gray400,
                )
            }
        } else {
            AsyncImage(
                model = art,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            if (trailer.isNotBlank()) {
                TvTrailerPlayer(
                    url = trailer,
                    muted = muted,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        // Gradientes web (TV = sm+: horizontal negro→casi transparente,
        // vertical #141414 abajo→transparente). Cubren todo el alto.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to BackgroundDark,
                        0.5f to BackgroundDark.copy(alpha = 0.1f),
                        1f to Color.Transparent,
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.55f to Color.Transparent,
                        1f to BackgroundDark,
                    ),
                ),
        )
        // Banner accesible: informativo, sin acción (foco + borde, sin onClick).
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onFocusChanged {
                    bannerFocused = it.isFocused
                    if (it.isFocused) showFullHero()
                }
                .focusable()
                .semantics(mergeDescendants = true) {
                    contentDescription = content.title
                    role = Role.Image
                }
                .border(
                    width = if (bannerFocused) TvDimens.focusBorderWidth else 0.dp,
                    color = if (bannerFocused) OnBackgroundDark else Color.Transparent,
                ),
        )
        // Contenido izquierda, anclado abajo con colchón anti-solape:
        // el bloque termina 96dp sobre el borde y las filas solapan 64dp,
        // así título/sinopsis/botones nunca colisionan con la fila siguiente.
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 8.dp, end = 280.dp, top = 24.dp, bottom = 96.dp),
        ) {
            Text(
                text = content.title,
                style = MaterialTheme.typography.displayMedium,
                color = OnBackgroundDark,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = content.description,
                style = MaterialTheme.typography.bodyLarge,
                color = White90,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 8.dp),
            ) {
                // Estrellas web: 10 fijas + "(x.x)", una sola vez.
                TvHeroStars(rating = content.rating)
                Text(
                    text = "(${"%.1f".format(java.util.Locale.US, content.rating)})",
                    style = MaterialTheme.typography.bodySmall,
                    color = Gray400,
                    modifier = Modifier.padding(start = 6.dp),
                )
                Text(
                    text = "+${content.age}",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnBackgroundDark,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .border(
                            width = 2.dp,
                            color = Gray400,
                            shape = RoundedCornerShape(8.dp),
                        )
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                )
                Text(
                    text = "${content.year}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnBackgroundDark,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
            Row(
                modifier = Modifier.padding(top = 16.dp),
            ) {
                Button(
                    onClick = onPlay,
                    colors = ButtonDefaults.colors(
                        containerColor = OnBackgroundDark,
                        contentColor = BackgroundDark,
                        focusedContainerColor = AccentRed,
                        focusedContentColor = OnBackgroundDark,
                    ),
                    contentPadding = PaddingValues(horizontal = 32.dp, vertical = 12.dp),
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .heightIn(min = 52.dp)
                        .onFocusChanged { if (it.isFocused) showFullHero() }
                        .focusRequester(playFocus),
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = BackgroundDark,
                        modifier = Modifier.size(28.dp),
                    )
                    Text(
                        text = if (content.comingSoon) "Próximamente" else "Reproducir",
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                Button(
                    onClick = onDetail,
                    colors = ButtonDefaults.colors(
                        containerColor = Color(0xFF6B7280).copy(alpha = 0.7f),
                        contentColor = OnBackgroundDark,
                        focusedContainerColor = OnBackgroundDark,
                        focusedContentColor = BackgroundDark,
                    ),
                    contentPadding = PaddingValues(horizontal = 32.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .onFocusChanged { if (it.isFocused) showFullHero() },
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = OnBackgroundDark,
                        modifier = Modifier.size(28.dp),
                    )
                    Text(
                        text = "Más información",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }
        }
        Button(
            onClick = { muted = !muted },
            colors = ButtonDefaults.colors(
                containerColor = BackgroundDark.copy(alpha = 0.6f),
                contentColor = OnBackgroundDark,
                focusedContainerColor = OnBackgroundDark,
                focusedContentColor = BackgroundDark,
            ),
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .size(48.dp)
                .clip(CircleShape)
                .border(
                    width = 1.5.dp,
                    color = OnBackgroundDark.copy(alpha = 0.5f),
                    shape = CircleShape,
                )
                .onFocusChanged { if (it.isFocused) showFullHero() },
        ) {
            Icon(
                imageVector = if (muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = if (muted) "Activar sonido" else "Silenciar",
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/**
 * Estrellas web (Stars.tsx): 10 fijas en escala 0-10, amarillas las
 * completas y grises el resto. Formato único "(x.x)" fuera, en el caller.
 */
@Composable
private fun TvHeroStars(rating: Float) {
    val full = rating.toInt().coerceIn(0, 10)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        repeat(10) { index ->
            Icon(
                imageVector = if (index < full) Icons.Filled.Star else Icons.Filled.StarBorder,
                contentDescription = null,
                tint = if (index < full) StarYellow else Gray600,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
