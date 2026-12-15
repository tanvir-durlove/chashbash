package com.tanvir.chashbash.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LeafGreen = Color(0xFF2E7D32)
private val LeafGreenDark = Color(0xFF1B5E20)
private val HarvestAmber = Color(0xFFF9A825)

private val LightColors = lightColorScheme(
    primary = LeafGreen,
    secondary = HarvestAmber,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF81C784),
    secondary = HarvestAmber,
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
