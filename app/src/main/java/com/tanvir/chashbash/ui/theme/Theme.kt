package com.tanvir.chashbash.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Colour tokens from design-implementation-checklist-p0-v1.0.md.
 * Ratio target: cream 70% / deep green 22% / medium green 8%.
 * Contrast: small white/cream text on [Secondary] is only ~3.6:1 — do not
 * use; cream text on [Primary] is fine.
 */
object ChashbashColors {
    val Background = Color(0xFFFEFEE3)
    val Primary = Color(0xFF2C6E49)
    val Secondary = Color(0xFF4C956C)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceTonal = Color(0xFFEFF6EC)
    val TextPrimary = Color(0xFF1A2E1F)
    val TextSecondary = Color(0xFF5A6B5E)
    val Border = Color(0xFFDCE8DC)
    val Warning = Color(0xFFE8A13A)
    val WarningTonal = Color(0xFFFFF6E0)
    val Danger = Color(0xFFD64545)
    val DangerTonal = Color(0xFFFBEAEA)
}

/** Radius tokens: card 24, hero 28, button 16, chip 12 (checklist P0). */
object ChashbashRadius {
    val Card = 24.dp
    val Hero = 28.dp
    val Button = 16.dp
    val Chip = 12.dp

    val CardShape = RoundedCornerShape(Card)
    val HeroShape = RoundedCornerShape(Hero)
    val ButtonShape = RoundedCornerShape(Button)
    val ChipShape = RoundedCornerShape(Chip)
}

// Every slot is set explicitly so no Material baseline (purple) colour can
// leak into a component that reads a token we did not think about.
private val LightColors = lightColorScheme(
    primary = ChashbashColors.Primary,
    onPrimary = ChashbashColors.Background,
    primaryContainer = ChashbashColors.SurfaceTonal,
    onPrimaryContainer = ChashbashColors.Primary,
    inversePrimary = ChashbashColors.Secondary,
    secondary = ChashbashColors.Secondary,
    // Dark text, not cream: cream on medium green fails small-text contrast.
    onSecondary = ChashbashColors.TextPrimary,
    secondaryContainer = ChashbashColors.SurfaceTonal,
    onSecondaryContainer = ChashbashColors.Primary,
    tertiary = ChashbashColors.Warning,
    onTertiary = ChashbashColors.TextPrimary,
    tertiaryContainer = ChashbashColors.WarningTonal,
    onTertiaryContainer = ChashbashColors.TextPrimary,
    background = ChashbashColors.Background,
    onBackground = ChashbashColors.TextPrimary,
    surface = ChashbashColors.Surface,
    onSurface = ChashbashColors.TextPrimary,
    surfaceVariant = ChashbashColors.SurfaceTonal,
    onSurfaceVariant = ChashbashColors.TextSecondary,
    surfaceTint = ChashbashColors.Primary,
    inverseSurface = ChashbashColors.Primary,
    inverseOnSurface = ChashbashColors.Background,
    error = ChashbashColors.Danger,
    onError = Color.White,
    errorContainer = ChashbashColors.DangerTonal,
    onErrorContainer = ChashbashColors.Danger,
    outline = ChashbashColors.Border,
    outlineVariant = ChashbashColors.Border,
    scrim = ChashbashColors.TextPrimary,
    surfaceBright = ChashbashColors.Surface,
    surfaceDim = ChashbashColors.SurfaceTonal,
    surfaceContainerLowest = ChashbashColors.Surface,
    surfaceContainerLow = Color(0xFFF7FBF3),
    surfaceContainer = ChashbashColors.SurfaceTonal,
    surfaceContainerHigh = Color(0xFFE4EFE1),
    surfaceContainerHighest = Color(0xFFDCE8DC),
    primaryFixed = ChashbashColors.SurfaceTonal,
    primaryFixedDim = ChashbashColors.Secondary,
    onPrimaryFixed = ChashbashColors.Primary,
    onPrimaryFixedVariant = ChashbashColors.Primary,
    secondaryFixed = ChashbashColors.SurfaceTonal,
    secondaryFixedDim = ChashbashColors.Secondary,
    onSecondaryFixed = ChashbashColors.Primary,
    onSecondaryFixedVariant = ChashbashColors.Primary,
    tertiaryFixed = ChashbashColors.WarningTonal,
    tertiaryFixedDim = ChashbashColors.Warning,
    onTertiaryFixed = ChashbashColors.TextPrimary,
    onTertiaryFixedVariant = ChashbashColors.TextPrimary,
)

private val ChashbashShapes = Shapes(
    extraSmall = ChashbashRadius.ChipShape,
    small = ChashbashRadius.ButtonShape,
    medium = ChashbashRadius.CardShape,
    large = ChashbashRadius.HeroShape,
    extraLarge = ChashbashRadius.HeroShape,
)

// Bundled families (FontLoader.kt): Noto Serif Bengali SemiBold for
// display/headline, Hind Siliguri for title/body/label. If decoding ever
// fails, the loader hands back Serif/SansSerif, so these styles render
// either way. Display has only SemiBold bundled; a Bold/Normal request
// on it matches to SemiBold, the closest available weight.
private fun chashbashTypography(families: ChashbashFontFamilies) = Typography(
    displayLarge = TextStyle(
        fontFamily = families.display,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
    ),
    displayMedium = TextStyle(
        fontFamily = families.display,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 34.sp,
    ),
    displaySmall = TextStyle(
        fontFamily = families.display,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = families.display,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = families.display,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 30.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = families.display,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = families.body,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 27.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = families.body,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = families.body,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 21.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = families.body,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 26.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = families.body,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    // Caption/source text: 13sp; colour it TextSecondary at the call site.
    bodySmall = TextStyle(
        fontFamily = families.body,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 20.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = families.body,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = families.body,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = families.body,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp,
    ),
)

/**
 * Always light, even when the phone is in dark mode (Tanvir, 2026-12-16):
 * there is deliberately no dark scheme and no isSystemInDarkTheme() read.
 */
@Composable
fun ChashbashTheme(content: @Composable () -> Unit) {
    val fontFamilies = rememberChashbashFontFamilies()
    val typography = remember(fontFamilies) { chashbashTypography(fontFamilies) }
    MaterialTheme(
        colorScheme = LightColors,
        shapes = ChashbashShapes,
        typography = typography,
        content = content,
    )
}
