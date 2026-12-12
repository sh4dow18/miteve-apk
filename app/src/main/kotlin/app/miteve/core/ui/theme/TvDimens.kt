package app.miteve.core.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Fundación TV (10 pies). Fase 1 del rediseño TV.
 *
 * Reutiliza [MiteveDimens] y la paleta de [Color.kt]: aquí solo viven los
 * tokens que son distintos en TV (distancia de visionado ~3 m):
 * safe-area/overscan, ritmo vertical amplio, focos visibles y targets D-pad.
 *
 * Reglas:
 * - Un solo padding de safe-area por pantalla (en el contenedor raíz).
 *   Los componentes internos (rows, hero) NO repiten overscan.
 * - Todo elemento clicable en TV usa [focusBorderWidth] (anillo, sin escalado).
 */
object TvDimens {
    /** Safe-area horizontal (overscan 5% en 1080p). Alias de [MiteveDimens.OverscanHorizontalTv]. */
    val safeAreaHorizontal = MiteveDimens.OverscanHorizontalTv

    /** Safe-area vertical (overscan 5% en 1080p). Alias de [MiteveDimens.OverscanVerticalTv]. */
    val safeAreaVertical = MiteveDimens.OverscanVerticalTv

    /** Separación entre filas/secciones en TV (phone: 12.dp). */
    val rowSpacing = 24.dp

    /** Separación entre cards (denso estilo phone: ~6-7 visibles). */
    val cardSpacing = 12.dp

    /** Padding vertical de títulos de sección en TV (phone: 8.dp). */
    val sectionTitleVertical = 12.dp

    /** Solape de la primera fila sobre el hero (web -mt-16 = 64px). */
    val heroRowOverlap = 64.dp

    /** Ancho de card en TV. Alias de [MiteveDimens.CardWidthTv]. */
    val cardWidth = MiteveDimens.CardWidthTv

    /** Alto del hero en TV (web h-85vh). */
    val heroHeight = 460.dp

    /** Anillo de foco D-pad estilo web (ring-2 blanco). */
    val focusBorderWidth = 2.dp

    /** Respiro para que el anillo de foco no se recorte en los bordes. */
    val focusRingPadding = 4.dp

    /** Ancho fijo de la card Top 10 (mantiene su tamaño mayor). */
    val topTenCardWidth = 232.dp

    /** Target mínimo para D-pad (equivale al mínimo táctil de 48.dp en phone). */
    val minClickableSize = 48.dp
}
