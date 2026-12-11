package app.miteve.presentation.components

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.OutlinedButtonDefaults
import androidx.tv.material3.Text
import app.miteve.core.ui.components.MiteveStars
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.MiteveRed
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SurfaceVariantDark
import app.miteve.core.ui.theme.TvDimens
import app.miteve.domain.model.Content
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

/**
 * Hero TV estilo web: backdrop full-cover con doble scrim (horizontal +
 * vertical, negro del theme hacia transparente) y contenido abajo-izquierda:
 * título, sinopsis, metadata y acciones. Vive dentro del safe-area de la
 * raíz (overscan único).
 *
 * - El banner es alcanzable por D-pad (focusable informativo con borde de
 *   foco, sin onClick ni ripple): sirve para ver la información, nada más.
 * - El foco D-pad inicial queda en Reproducir (una sola vez por pantalla).
 *   Al recibir foco cualquier elemento del hero se encuadra el bloque
 *   completo: sin recortes al bajar y volver arriba.
 * - Botones con colores y medidas explícitos (los defaults de tv-material
 *   son píldoras grises con texto atenuado): primario rojo phone + texto
 *   titleMedium, inversión a blanco al enfocar.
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
    Log.d("HeroTv", "build=hero-overlay-v3 art blank=${art.isBlank()} title=${content.title}")
    // Foco inicial en la acción primaria del hero, una sola vez por pantalla:
    // el LazyColumn desecha el item al salir de pantalla y LaunchedEffect(Unit)
    // se relanzaría al volver, robando el foco y dejando el hero a medias.
    var initialFocusDone by rememberSaveable { mutableStateOf(false) }
    // Encuadre del hero COMPLETO (los 360dp) al recibir foco: el bringIntoView
    // por defecto solo encuadra el botón y deja el título cortado arriba.
    val heroBiv = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    val showFullHero: () -> Unit = { scope.launch { heroBiv.bringIntoView() } }
    val playFocus = remember { FocusRequester() }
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
        ) {
            if (art.isBlank()) {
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
            }
        }
        // Scrim cinematográfico: legibilidad del texto sobre el backdrop.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to BackgroundDark.copy(alpha = 0.88f),
                        0.55f to BackgroundDark.copy(alpha = 0.25f),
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
                        0.5f to Color.Transparent,
                        1f to BackgroundDark.copy(alpha = 0.92f),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 20.dp),
        ) {
            Text(
                text = content.title,
                style = MaterialTheme.typography.displaySmall,
                color = OnBackgroundDark,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = content.description,
                style = MaterialTheme.typography.bodyLarge,
                color = OnBackgroundDark,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 8.dp),
            ) {
                MiteveStars(rating = content.rating)
                Text(
                    text = "+${content.age}",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnBackgroundDark,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceVariantDark)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
                Text(
                    text = "${content.year}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnBackgroundDark,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
            Row(
                modifier = Modifier.padding(top = 12.dp),
            ) {
                Button(
                    onClick = onPlay,
                    colors = ButtonDefaults.colors(
                        containerColor = MiteveRed,
                        contentColor = OnBackgroundDark,
                        focusedContainerColor = OnBackgroundDark,
                        focusedContentColor = BackgroundDark,
                    ),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .heightIn(min = 52.dp)
                        .onFocusChanged { if (it.isFocused) showFullHero() }
                        .focusRequester(playFocus),
                ) {
                    Text(
                        text = if (content.comingSoon) "Próximamente" else "Reproducir",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                OutlinedButton(
                    onClick = onDetail,
                    colors = OutlinedButtonDefaults.colors(
                        contentColor = MiteveRed,
                        focusedContentColor = BackgroundDark,
                    ),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .onFocusChanged { if (it.isFocused) showFullHero() },
                ) {
                    Text(
                        text = "Más información",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
    }
}
