package com.kidslearning.alphabettracer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PrimaryBlue = Color(0xFF4A6CF7)
val SecondaryCoral = Color(0xFFFF6B6B)
val AccentAmber = Color(0xFFFFB703)
val SuccessGreen = Color(0xFF2EC4B6)
val UrduEmerald = Color(0xFF0F9D58)
val ArabicTeal = Color(0xFF00897B)
val EnglishIndigo = Color(0xFF3F51B5)
val CreamBackground = Color(0xFFF7F9FF)
val SurfaceWhite = Color(0xFFFFFFFF)
val TextDark = Color(0xFF1E293B)
val TextMuted = Color(0xFF64748B)

private val AppColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,
    secondary = SecondaryCoral,
    onSecondary = Color.White,
    tertiary = AccentAmber,
    onTertiary = TextDark,
    background = CreamBackground,
    onBackground = TextDark,
    surface = SurfaceWhite,
    onSurface = TextDark,
    surfaceVariant = Color(0xFFEEF2FF),
    onSurfaceVariant = TextMuted
)

@Composable
fun KidsAlphabetTracerTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        content = content
    )
}
