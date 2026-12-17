package app.miteve.core.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.miteve.core.ui.theme.SurfaceVariantDark

/**
 * Primitivas de skeleton loading compartidas phone/TV. Un solo pulso infinito
 * por subárbol ([SkeletonPulse]) y cajas estáticas que leen la opacidad vía
 * [LocalSkeletonAlpha]; sin animaciones por caja ni Lazy*.
 */
internal val LocalSkeletonAlpha = compositionLocalOf { 0.6f }

/**
 * Envuelve un bloque de skeletons y comparte una única transición infinita de
 * opacidad (0.35 ↔ 0.85, 900 ms, reverso) entre todas las cajas hijas.
 */
@Composable
fun SkeletonPulse(content: @Composable () -> Unit) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by
        transition.animateFloat(
            initialValue = 0.35f,
            targetValue = 0.85f,
            animationSpec =
                infiniteRepeatable(
                    tween(900, easing = FastOutSlowInEasing),
                    RepeatMode.Reverse,
                ),
            label = "skeletonAlpha",
        )
    CompositionLocalProvider(LocalSkeletonAlpha provides alpha) { content() }
}

/** Bloque gris de carga con esquinas redondeadas ([cornerRadius]). */
@Composable
fun SkeletonBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 8.dp,
) {
    Box(
        modifier =
            modifier
                .clip(RoundedCornerShape(cornerRadius))
                .background(SurfaceVariantDark.copy(alpha = LocalSkeletonAlpha.current)),
    )
}

/** Placeholder circular (avatares, iconos) equivalente a [SkeletonBox] con radio mitad. */
@Composable
fun SkeletonCircle(
    size: Dp,
    modifier: Modifier = Modifier,
) {
    SkeletonBox(
        modifier = modifier.size(size),
        cornerRadius = size / 2,
    )
}

/**
 * Hero de detalle: backdrop de [backdropHeight] más 90 dp de margen inferior
 * donde se solapan título, subtítulo y, si [showActions], dos píldoras.
 */
@Composable
fun HeroSkeleton(
    modifier: Modifier = Modifier,
    backdropHeight: Dp,
    showActions: Boolean = true,
) {
    Box(
        modifier = modifier.fillMaxWidth().height(backdropHeight + 90.dp),
    ) {
        SkeletonBox(
            modifier = Modifier.fillMaxSize(),
            cornerRadius = 0.dp,
        )
        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 16.dp, bottom = 16.dp),
        ) {
            SkeletonBox(modifier = Modifier.width(240.dp).height(26.dp), cornerRadius = 6.dp)
            Spacer(Modifier.height(10.dp))
            SkeletonBox(modifier = Modifier.width(160.dp).height(16.dp), cornerRadius = 6.dp)
            if (showActions) {
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SkeletonBox(
                        modifier = Modifier.width(150.dp).height(44.dp),
                        cornerRadius = 22.dp,
                    )
                    SkeletonBox(
                        modifier = Modifier.width(120.dp).height(44.dp),
                        cornerRadius = 22.dp,
                    )
                }
            }
        }
    }
}

/**
 * Fila de carrusel: título + tarjetas del ancho/alto indicados. El número de
 * tarjetas se calcula según el ancho disponible (entre 2 y 6).
 */
@Composable
fun RowCardsSkeleton(
    modifier: Modifier = Modifier,
    titleWidth: Dp = 150.dp,
    cardWidth: Dp,
    cardHeight: Dp,
    spacing: Dp = 12.dp,
) {
    Column(modifier = modifier) {
        SkeletonBox(modifier = Modifier.width(titleWidth).height(20.dp), cornerRadius = 6.dp)
        Spacer(Modifier.height(12.dp))
        BoxWithConstraints {
            val count = ((maxWidth + spacing) / (cardWidth + spacing)).toInt().coerceIn(2, 6)
            Row(horizontalArrangement = Arrangement.spacedBy(spacing)) {
                repeat(count) {
                    Column {
                        SkeletonBox(
                            modifier = Modifier.width(cardWidth).height(cardHeight),
                            cornerRadius = 12.dp,
                        )
                        Spacer(Modifier.height(6.dp))
                        SkeletonBox(
                            modifier = Modifier.width(cardWidth * 0.85f).height(12.dp),
                            cornerRadius = 6.dp,
                        )
                    }
                }
            }
        }
    }
}

/** Rejilla de pósters (columnas × filas) con línea de título bajo cada tarjeta. */
@Composable
fun PosterGridSkeleton(
    modifier: Modifier = Modifier,
    columns: Int = 2,
    rows: Int = 4,
    cardHeight: Dp,
    spacing: Dp = 12.dp,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing),
    ) {
        repeat(rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(spacing)) {
                repeat(columns) {
                    Column(modifier = Modifier.weight(1f)) {
                        SkeletonBox(
                            modifier = Modifier.fillMaxWidth().height(cardHeight),
                            cornerRadius = 12.dp,
                        )
                        Spacer(Modifier.height(6.dp))
                        SkeletonBox(
                            modifier = Modifier.fillMaxWidth(0.85f).height(12.dp),
                            cornerRadius = 6.dp,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Lista de filas con miniatura, dos líneas de texto y acción circular. Con
 * [showProgress] añade barra de progreso fina bajo cada fila.
 */
@Composable
fun ListRowsSkeleton(
    modifier: Modifier = Modifier,
    count: Int = 5,
    rowHeight: Dp = 72.dp,
    thumbSize: Dp = 56.dp,
    showProgress: Boolean = false,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        repeat(count) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().height(rowHeight),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SkeletonBox(modifier = Modifier.size(thumbSize), cornerRadius = 10.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        SkeletonBox(
                            modifier = Modifier.width(180.dp).height(16.dp),
                            cornerRadius = 6.dp,
                        )
                        Spacer(Modifier.height(8.dp))
                        SkeletonBox(
                            modifier = Modifier.width(120.dp).height(12.dp),
                            cornerRadius = 6.dp,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    SkeletonBox(modifier = Modifier.size(36.dp), cornerRadius = 18.dp)
                }
                if (showProgress) {
                    Spacer(Modifier.height(8.dp))
                    SkeletonBox(
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        cornerRadius = 3.dp,
                    )
                }
            }
        }
    }
}

/** Filas de ajustes: etiqueta a la izquierda y toggle a la derecha. */
@Composable
fun ToggleRowsSkeleton(
    modifier: Modifier = Modifier,
    count: Int = 4,
    rowHeight: Dp = 56.dp,
) {
    Column(modifier = modifier) {
        repeat(count) {
            Row(
                modifier = Modifier.fillMaxWidth().height(rowHeight),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SkeletonBox(modifier = Modifier.width(170.dp).height(16.dp), cornerRadius = 6.dp)
                Spacer(Modifier.weight(1f))
                SkeletonBox(modifier = Modifier.width(52.dp).height(28.dp), cornerRadius = 14.dp)
            }
        }
    }
}

/** Fila de avatares circulares centrados con nombre debajo de cada uno. */
@Composable
fun AvatarRowSkeleton(
    modifier: Modifier = Modifier,
    avatarSize: Dp,
    count: Int = 4,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
    ) {
        repeat(count) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                SkeletonCircle(size = avatarSize)
                Spacer(Modifier.height(8.dp))
                SkeletonBox(
                    modifier = Modifier.width(avatarSize * 0.9f).height(14.dp),
                    cornerRadius = 7.dp,
                )
            }
        }
    }
}
