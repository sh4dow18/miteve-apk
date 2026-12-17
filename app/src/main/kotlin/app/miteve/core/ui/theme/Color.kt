package app.miteve.core.ui.theme

import androidx.compose.ui.graphics.Color

val BackgroundDark = Color(0xFF141414)
val SurfaceDark = Color(0xFF1F1F1F)
val SurfaceVariantDark = Color(0xFF2A2A2A)

val MiteveRed = Color(0xFFE50914)
val MiteveRedDark = Color(0xFFB5060E)
val StarYellow = Color(0xFFEAB308)
val Gray600 = Color(0xFF4B5563)

/**
 * Web replica tokens (Phase A). Equivalent to existing colors
 * ([AccentRed] == [MiteveRed], [RatingYellow] == [StarYellow]) but with
 * canonical web names for the new TV code.
 */
val BackgroundBlack = Color(0xFF000000)
val BackgroundDeep = Color(0xFF0A0A0A)
val AccentRed = Color(0xFFE50914)
val AccentRedDark = Color(0xFFB5060E)
val PrimaryBlue = Color(0xFF2D9CDB)
val PrimaryBlueDark = Color(0xFF1A7AB8)
val RatingYellow = Color(0xFFEAB308)

/** Web maintenance/offline palette: text, pill and progress track. */
val MaintenanceTextGray = Color(0xFFA3A3A3)
val MaintenanceMutedText = Color(0xFF737373)
val MaintenancePillBackground = Color(0xFF1A1A1A)
val MaintenanceTrack = Color(0xFF2A2A2A)

/** Web CTA gradient: #e50914 → #b5060e (each use sets the direction). */
val CtaGradientColors = listOf(AccentRed, AccentRedDark)

/** Web search field background: `bg-[#061534]`. */
val SearchFieldBackground = Color(0xFF061534)

val OnBackgroundDark = Color(0xFFFFFFFF)
val OnSurfaceDark = Color(0xFFFFFFFF)
val Gray300 = Color(0xFFD1D5DB)
val Gray400 = Color(0xFF9CA3AF)
val White90 = Color(0xFFE5E5E5)
val Black60 = Color(0x99000000)

/** TV/phone secondary button idle: gray #6B7280 at 70%. */
val GrayOverlay = Color(0xB36B7280)

/** Full HD resolution in pills (parity with TV's TvQualityBlue). */
val FullHdBlue = Color(0xFF60A5FA)

/** SD resolution in pills (parity with TV's TvQualityOrange). */
val SdAmber = Color(0xFFFBBF24)
