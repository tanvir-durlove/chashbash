package com.tanvir.chashbash.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Brand palette chosen by Tanvir (2026-12-15), see design spec.
// Contrast: white small text on MediumGreen is only 3.61:1 — do not use;
// white/cream text on DeepGreen is fine.
private val Cream = Color(0xFFFEFEE3)
private val MediumGreen = Color(0xFF4C956C)
private val DeepGreen = Color(0xFF2C6E49)

private val LightColors = lightColorScheme(
    primary = DeepGreen,
    onPrimary = Cream,
    secondary = MediumGreen,
    background = Cream,
    surface = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = MediumGreen,
    secondary = MediumGreen,
)

@Composable
fun ChashbashTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
