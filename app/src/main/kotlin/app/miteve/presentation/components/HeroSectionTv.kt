package app.miteve.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.miteve.R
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
 * TV hero mirroring the web HeroSectionTV: full-cover backdrop with gradients
 * (horizontal black→transparent + vertical #141414→transparent), content
 * on the left (display title, gray synopsis, metadata, white Reproducir
 * + gray Más información). Trailer with muted autoplay when present;
 * otherwise, backdrop. The initial focus is brought by the caller (Reproducir button).
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun HeroSectionTv(
    content: Content,
    onPlay: () -> Unit,
    onDetail: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
) {
    val art = content.background.ifBlank { content.displayArtwork }
    val trailer = content.trailer
    val playFocus = focusRequester ?: remember { FocusRequester() }
    var initialFocusDone by rememberSaveable { mutableStateOf(false) }
    var playFocused by remember { mutableStateOf(false) }
    var infoFocused by remember { mutableStateOf(false) }
    var muted by rememberSaveable { mutableStateOf(true) }
    // With sound on, the description is hidden to show the trailer;
    // re-enabling mute brings it back.
    val soundOn = !muted && trailer.isNotBlank()
    var muteFocused by remember { mutableStateOf(false) }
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
                placeholder = painterResource(R.drawable.ic_image_placeholder),
                error = painterResource(R.drawable.ic_image_placeholder),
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
        // Mute/unmute button (trailer only): toggles the WebView audio
        // via TvTrailerPlayer; startup is always muted.
        if (trailer.isNotBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 16.dp, end = 16.dp),
            ) {
                Button(
                    onClick = { muted = !muted },
                    colors = ButtonDefaults.colors(
                        containerColor = if (muteFocused) OnBackgroundDark else Color(0xFF6B7280).copy(alpha = 0.7f),
                        contentColor = if (muteFocused) BackgroundDark else OnBackgroundDark,
                        focusedContainerColor = OnBackgroundDark,
                        focusedContentColor = BackgroundDark,
                    ),
                    contentPadding = PaddingValues(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .onFocusChanged {
                            muteFocused = it.isFocused
                            if (it.isFocused) showFullHero()
                        },
                ) {
                    Icon(
                        imageVector = if (muted) {
                            Icons.AutoMirrored.Filled.VolumeOff
                        } else {
                            Icons.AutoMirrored.Filled.VolumeUp
                        },
                        contentDescription = if (muted) "Activar sonido" else "Silenciar",
                        tint = if (muteFocused) BackgroundDark else OnBackgroundDark,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
        // Web gradients (TV = sm+: horizontal black→almost transparent,
        // vertical #141414 bottom→transparent). They cover the full height.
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
        // Content on the left, anchored at the bottom with an anti-overlap cushion:
        // the block ends 96dp above the edge and the rows overlap 64dp,
        // so title/synopsis/buttons never collide with the next row.
        // The hero is full-bleed (no safe-area in the list), so the text
        // compensates the overscan on the left to keep its position.
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(
                    start = TvDimens.safeAreaHorizontal + 8.dp,
                    end = 280.dp,
                    top = 24.dp,
                    bottom = 96.dp,
                ),
        ) {
            Text(
                text = content.title,
                style = MaterialTheme.typography.headlineLarge.copy(
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.8f),
                        offset = Offset(2f, 3f),
                        blurRadius = 6f,
                    ),
                ),
                color = OnBackgroundDark,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            AnimatedVisibility(
                visible = !soundOn,
                enter = fadeIn(tween(250)) + expandVertically(tween(250)),
                exit = fadeOut(tween(250)) + shrinkVertically(tween(250)),
            ) {
                Text(
                    text = content.description,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.95f),
                            offset = Offset(2f, 3f),
                            blurRadius = 8f,
                        ),
                    ),
                    color = White90,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 8.dp),
            ) {
                // Web stars: 10 fixed + "(x.x)", only once.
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
                    style = MaterialTheme.typography.bodySmall,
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
                        containerColor = if (playFocused) OnBackgroundDark else AccentRed,
                        contentColor = if (playFocused) BackgroundDark else OnBackgroundDark,
                        focusedContainerColor = if (playFocused) OnBackgroundDark else AccentRed,
                        focusedContentColor = if (playFocused) BackgroundDark else OnBackgroundDark,
                    ),
                    contentPadding = PaddingValues(horizontal = 32.dp, vertical = 8.dp),
                    modifier = Modifier
                        .padding(end = 20.dp)
                        .heightIn(min = 40.dp)
                        .onFocusChanged {
                            playFocused = it.isFocused
                            if (it.isFocused) showFullHero()
                        }
                        .focusRequester(playFocus),
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = if (playFocused) BackgroundDark else OnBackgroundDark,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = if (content.comingSoon) "Próximamente" else "Reproducir",
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
                Button(
                    onClick = onDetail,
                    colors = ButtonDefaults.colors(
                        containerColor = if (infoFocused) OnBackgroundDark else Color(0xFF6B7280).copy(alpha = 0.7f),
                        contentColor = if (infoFocused) BackgroundDark else OnBackgroundDark,
                        focusedContainerColor = if (infoFocused) OnBackgroundDark else Color(0xFF6B7280).copy(alpha = 0.7f),
                        focusedContentColor = if (infoFocused) BackgroundDark else OnBackgroundDark,
                    ),
                    contentPadding = PaddingValues(horizontal = 32.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .onFocusChanged {
                            infoFocused = it.isFocused
                            if (it.isFocused) showFullHero()
                        },
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = if (infoFocused) BackgroundDark else OnBackgroundDark,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Más información",
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }
        }
    }
}

/**
 * Web stars (Stars.tsx): 10 fixed on a 0-10 scale, full ones yellow and
 * the rest gray. Single format "(x.x)" outside, at the caller.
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
