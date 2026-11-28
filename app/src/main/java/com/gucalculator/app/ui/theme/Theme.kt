package com.gucalculator.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Color(0xFF2D7DFF),
    onPrimary = Color.White,
    background = Color(0xFF030711),
    surface = Color(0xFF081120),
    onBackground = Color(0xFFE9F2FF),
    onSurface = Color(0xFFE9F2FF)
)

@Composable
fun GucalculatorTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content
    )
}
