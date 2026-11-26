package dev.alenajam.opendialer.core.common.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

/**
 * Sky-gradient palette inspired by the Vivo Weather app.
 *
 * Screens draw on a vertical sky gradient (see [vivoBackgroundBrush]); `background` and `surface`
 * are transparent so the gradient shows through, while the container roles are opaque approximations
 * of translucent white "glass" cards so menus, dialogs and sheets stay legible.
 */
internal val VivoAccent = Color(0xFF456FFF)
internal val VivoSuccess = Color(0xFF32BF55)
internal val VivoDanger = Color(0xFFFF3A3D)

private val VivoSkyTop = Color(0xFF3D8BEA)
private val VivoSkyMid = Color(0xFF4A98EE)
private val VivoSkyBottom = Color(0xFF6FB0F3)
private val VivoNightTop = Color(0xFF0E1730)
private val VivoNightMid = Color(0xFF1B2A52)
private val VivoNightBottom = Color(0xFF2C3F78)

internal fun vivoBackgroundBrush(darkTheme: Boolean): Brush = Brush.verticalGradient(
    if (darkTheme) listOf(VivoNightTop, VivoNightMid, VivoNightBottom)
    else listOf(VivoSkyTop, VivoSkyMid, VivoSkyBottom)
)

/** Translucent white used for glass cards, keys and call controls. */
internal val VivoGlass = Color(0x22FFFFFF)
internal val VivoGlassStrong = Color(0x33FFFFFF)

internal val vivoLightScheme: ColorScheme = lightColorScheme(
    primary = VivoAccent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3358D9),
    onPrimaryContainer = Color.White,
    secondary = Color.White,
    onSecondary = VivoAccent,
    secondaryContainer = Color(0xFF8FC2F8),
    onSecondaryContainer = Color.White,
    tertiary = VivoSuccess,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF2C9E49),
    onTertiaryContainer = Color.White,
    error = VivoDanger,
    onError = Color.White,
    errorContainer = Color(0xFFFF6B6D),
    onErrorContainer = Color.White,
    background = Color.Transparent,
    onBackground = Color.White,
    surface = Color.Transparent,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF5A9BEA),
    onSurfaceVariant = Color(0xE6FFFFFF),
    outline = Color(0x99FFFFFF),
    outlineVariant = Color(0x33FFFFFF),
    scrim = Color.Black,
    inverseSurface = Color(0xFF1B2A52),
    inverseOnSurface = Color.White,
    inversePrimary = Color(0xFF8FA8FF),
    surfaceDim = VivoSkyTop,
    surfaceBright = Color(0xFF8CC4F7),
    surfaceContainerLowest = Color(0xFF4F97EE),
    surfaceContainerLow = Color(0xFF5FA3F2),
    surfaceContainer = Color(0xFF6AAEF4),
    surfaceContainerHigh = Color(0xFF78B6F6),
    surfaceContainerHighest = Color(0xFF86BEF8),
)

internal val vivoDarkScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFF5B82FF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF2F4DB8),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFFD6E2FF),
    onSecondary = Color(0xFF1B2A52),
    secondaryContainer = Color(0xFF34457A),
    onSecondaryContainer = Color.White,
    tertiary = VivoSuccess,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF1F7A37),
    onTertiaryContainer = Color.White,
    error = VivoDanger,
    onError = Color.White,
    errorContainer = Color(0xFF8C1F22),
    onErrorContainer = Color.White,
    background = Color.Transparent,
    onBackground = Color.White,
    surface = Color.Transparent,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF2A3A6B),
    onSurfaceVariant = Color(0xB3FFFFFF),
    outline = Color(0x80FFFFFF),
    outlineVariant = Color(0x26FFFFFF),
    scrim = Color.Black,
    inverseSurface = Color(0xFFE6ECFA),
    inverseOnSurface = Color(0xFF1B2A52),
    inversePrimary = VivoAccent,
    surfaceDim = VivoNightTop,
    surfaceBright = Color(0xFF3A4C86),
    surfaceContainerLowest = Color(0xFF121C3A),
    surfaceContainerLow = Color(0xFF18244A),
    surfaceContainer = Color(0xFF1E2B55),
    surfaceContainerHigh = Color(0xFF26356A),
    surfaceContainerHighest = Color(0xFF2F4079),
)

/** Light display weights for large numerals and titles, matching Vivo Weather. */
internal val vivoTypography: Typography = Typography().let { base ->
    val light = FontWeight.Light
    Typography(
        displayLarge = base.displayLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = light),
        displayMedium = base.displayMedium.copy(fontFamily = FontFamily.SansSerif, fontWeight = light),
        displaySmall = base.displaySmall.copy(fontFamily = FontFamily.SansSerif, fontWeight = light),
        headlineLarge = base.headlineLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = light),
        headlineMedium = base.headlineMedium.copy(fontFamily = FontFamily.SansSerif, fontWeight = light),
        headlineSmall = base.headlineSmall.copy(fontFamily = FontFamily.SansSerif, fontWeight = light),
        titleLarge = base.titleLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = light),
    )
}
