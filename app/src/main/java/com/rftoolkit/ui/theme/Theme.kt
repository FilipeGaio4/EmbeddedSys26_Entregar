package com.rftoolkit.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Minimal MaterialTheme wrapper just to keep Compose happy, 
// though we use RfColors/RfType directly as per spec.
private val DarkColorScheme = darkColorScheme(
    primary = RfColors.blue,
    secondary = RfColors.green,
    tertiary = RfColors.amber,
    background = RfColors.screenBg,
    surface = RfColors.cardBg,
)

@Composable
fun RfTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
