package com.example.questlife.ui

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

enum class AppPalette(val title: String, val seed: Color) {
    TEAL("Бирюзовая", Color(0xFF287D76)),
    BLUE("Синяя", Color(0xFF356AC3)),
    VIOLET("Фиолетовая", Color(0xFF7654B8)),
    ROSE("Розовая", Color(0xFFC65378)),
    AMBER("Янтарная", Color(0xFFB87920));

    companion object {
        fun fromName(value: String): AppPalette =
            entries.firstOrNull { it.name == value } ?: TEAL
    }
}

fun questLifeColorScheme(darkTheme: Boolean, palette: AppPalette): ColorScheme {
    val accent = palette.seed
    val accentDark = when (palette) {
        AppPalette.TEAL -> Color(0xFF83D5C9)
        AppPalette.BLUE -> Color(0xFFADC6FF)
        AppPalette.VIOLET -> Color(0xFFD0BCFF)
        AppPalette.ROSE -> Color(0xFFFFB1C5)
        AppPalette.AMBER -> Color(0xFFFFD18B)
    }
    return if (darkTheme) darkColorScheme(
        primary = accentDark,
        onPrimary = Color(0xFF10201D),
        primaryContainer = accent.copy(alpha = 0.30f),
        onPrimaryContainer = Color(0xFFF1F1F1),
        secondary = accentDark,
        secondaryContainer = accent.copy(alpha = 0.22f),
        onSecondaryContainer = Color(0xFFF1F1F1),
        background = Color(0xFF121416),
        surface = Color(0xFF1B1F22),
        surfaceVariant = Color(0xFF292F33),
        onSurface = Color(0xFFE5E9E7),
        onSurfaceVariant = Color(0xFFB5BFBA),
        outline = Color(0xFF56615C),
        outlineVariant = Color(0xFF39423E)
    ) else lightColorScheme(
        primary = accent,
        secondary = accent,
        primaryContainer = accent.copy(alpha = 0.14f),
        secondaryContainer = accent.copy(alpha = 0.10f),
        background = Color(0xFFF7F9F8),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFECEFEC),
        onSurface = Color(0xFF202A27),
        onSurfaceVariant = Color(0xFF68736E),
        outline = Color(0xFF9AA7A0),
        outlineVariant = Color(0xFFDCE3DE)
    )
}
