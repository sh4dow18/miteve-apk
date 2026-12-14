package app.miteve.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val MiteveTypography = Typography(
    displayLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 48.sp,
        lineHeight = 56.sp,
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 14.sp,
    ),
)

/**
 * Escala táctil espejo de [MiteveTvTypography] (Fase 1 TV→móvil): mismos
 * roles y pesos, [TvDisplayFontFamily] con tracking en display/headline/
 * titleLarge, pero cuerpos base = TV ÷ 1.25 (sin el escalado 10-pies).
 * Los roles que ya existían en [MiteveTypography] conservan sus valores;
 * los ausentes se añaden con el tamaño espejo. La adopción por pantallas
 * es Fase 2: [MiteveTheme] sigue con [MiteveTypography] hasta entonces.
 */
val MiteveMobileTypography = MiteveTypography.copy(
    displayLarge = MiteveTypography.displayLarge.copy(
        fontFamily = TvDisplayFontFamily,
        letterSpacing = 0.5.sp,
    ),
    displayMedium = TextStyle(
        fontFamily = TvDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 38.sp,
        lineHeight = 45.sp,
        letterSpacing = 0.5.sp,
    ),
    displaySmall = TextStyle(
        fontFamily = TvDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 29.sp,
        lineHeight = 35.sp,
        letterSpacing = 0.5.sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = TvDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 27.sp,
        lineHeight = 34.sp,
        letterSpacing = 0.5.sp,
    ),
    headlineMedium = MiteveTypography.headlineMedium.copy(
        fontFamily = TvDisplayFontFamily,
        letterSpacing = 0.5.sp,
    ),
    headlineSmall = MiteveTypography.headlineSmall.copy(
        fontFamily = TvDisplayFontFamily,
        letterSpacing = 0.5.sp,
    ),
    titleLarge = MiteveTypography.titleLarge.copy(
        fontFamily = TvDisplayFontFamily,
        letterSpacing = 0.5.sp,
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 16.sp,
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 19.sp,
    ),
)
