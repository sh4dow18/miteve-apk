package app.miteve.core.ui.theme

import androidx.compose.ui.unit.dp

/**
 * TV foundation (10-foot). Phase 1 of the TV redesign.
 *
 * Reuses [MiteveDimens] and the [Color.kt] palette: only TV-specific
 * tokens live here (viewing distance ~3 m):
 * safe-area/overscan, wide vertical rhythm, visible focus rings and D-pad targets.
 *
 * Rules:
 * - A single safe-area padding per screen (on the root container).
 *   Inner components (rows, hero) do NOT repeat overscan.
 * - Every clickable TV element uses [focusBorderWidth] (ring, no scaling).
 */
object TvDimens {
    /** Horizontal safe-area (5% overscan at 1080p). Alias of [MiteveDimens.OverscanHorizontalTv]. */
    val safeAreaHorizontal = MiteveDimens.OverscanHorizontalTv

    /** Vertical safe-area (5% overscan at 1080p). Alias of [MiteveDimens.OverscanVerticalTv]. */
    val safeAreaVertical = MiteveDimens.OverscanVerticalTv

    /** Spacing between rows/sections on TV (phone: 12.dp). */
    val rowSpacing = 24.dp

    /** Spacing between cards (dense phone style: ~6-7 visible). */
    val cardSpacing = 12.dp

    /** Vertical padding for section titles on TV (phone: 8.dp). */
    val sectionTitleVertical = 12.dp

    /** Overlap of the first row over the hero (web -mt-16 = 64px). */
    val heroRowOverlap = 64.dp

    /** Card width on TV. Alias of [MiteveDimens.CardWidthTv]. */
    val cardWidth = MiteveDimens.CardWidthTv

    /** Hero height on TV (web h-85vh). */
    val heroHeight = 460.dp

    /** Web-style D-pad focus ring (ring-2 white). */
    val focusBorderWidth = 2.dp

    /** Breathing room so the focus ring is not clipped at the edges. */
    val focusRingPadding = 4.dp

    /** Fixed width of the Top 10 card (keeps its larger size). */
    val topTenCardWidth = 232.dp

    /** Minimum D-pad target (equals the 48.dp touch minimum on phone). */
    val minClickableSize = 48.dp
}
