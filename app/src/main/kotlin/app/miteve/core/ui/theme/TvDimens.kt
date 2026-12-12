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
 * - Todo elemento clicable en TV usa [focusBorderWidth] + [focusedScale].
 */
object TvDimens {
    /** Safe-area horizontal (overscan 5% en 1080p). Alias de [MiteveDimens.OverscanHorizontalTv]. */
    val safeAreaHorizontal = MiteveDimens.OverscanHorizontalTv

    /** Safe-area vertical (overscan 5% en 1080p). Alias de [MiteveDimens.OverscanVerticalTv]. */
    val safeAreaVertical = MiteveDimens.OverscanVerticalTv

    /** Separación entre filas/secciones en TV (phone: 12.dp). */
    val rowSpacing = 24.dp

    /** Separación entre cards dentro de una fila (phone: 12.dp). */
    val cardSpacing = 16.dp

    /** Padding vertical de títulos de sección en TV (phone: 8.dp). */
    val sectionTitleVertical = 12.dp

    /** Solape de la primera fila sobre el hero (web -mt-16 adaptado a TV). */
    val heroRowOverlap = 48.dp

    /** Ancho de card en TV. Alias de [MiteveDimens.CardWidthTv]. */
    val cardWidth = MiteveDimens.CardWidthTv

    /** Alto del hero en TV (phone: 220.dp). */
    val heroHeight = 360.dp

    /** Anillo de foco D-pad estilo web (ring-2 blanco). Reemplaza el borde plano. */
    val focusBorderWidth = 2.dp

    /** Sombra blanca del foco (web: focus TV ring + shadow blanca). */
    val focusGlowElevation = 4.dp

    /** Escala al tomar foco. Menor que el 1.1 anterior: evita recortes entre cards. */
    const val focusedScale = 1.08f

    /** Target mínimo para D-pad (equivale al mínimo táctil de 48.dp en phone). */
    val minClickableSize = 48.dp
}
