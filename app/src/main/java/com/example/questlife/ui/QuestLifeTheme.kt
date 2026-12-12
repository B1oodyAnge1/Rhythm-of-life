package com.example.questlife.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private data class AppPalette(val light: Color, val dark: Color)

private fun paletteFor(key: String): AppPalette = when (key) {
    "violet" -> AppPalette(Color(0xFF6750A4), Color(0xFFD0BCFF))
    "rose" -> AppPalette(Color(0xFFB64F72), Color(0xFFFFB1C8))
    "emerald" -> AppPalette(Color(0xFF287A52), Color(0xFF8DD8AE))
    "amber" -> AppPalette(Color(0xFF9A6500), Color(0xFFFFD18A))
    else -> AppPalette(Color(0xFF287D76), Color(0xFF80D5CA))
}

@Composable
fun QuestLifeTheme(darkTheme: Boolean, palette: String, content: @Composable () -> Unit) {
    val accent = paletteFor(palette)
    val colors = if (darkTheme) darkColorScheme(
        primary = accent.dark, secondary = accent.dark, tertiary = accent.dark
    ) else lightColorScheme(
        primary = accent.light, secondary = accent.light, tertiary = accent.light
    )
    MaterialTheme(colorScheme = colors, content = content)
}
