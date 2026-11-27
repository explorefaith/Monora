package com.monora.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color

data class MonoraColors(
    val background: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val onAccent: Color,
    val outline: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textDisabled: Color
)

private val darkColors = MonoraColors(
    background = Color(0xFF0A0A0A),
    surface = Color(0xFF121212),
    surfaceRaised = Color(0xFF1C1C1C),
    primary = Color(0xFFFFFFFF),
    secondary = Color(0xFF8A8A8A),
    accent = Color(0xFFFF3B30),
    onAccent = Color(0xFFFFFFFF),
    outline = Color(0xFF2E2E2E),
    textPrimary = Color(0xFFE8E8E8),
    textSecondary = Color(0xFF8A8A8A),
    textDisabled = Color(0xFF4A4A4A)
)

private val lightColors = MonoraColors(
    background = Color(0xFFF4F4F2),
    surface = Color(0xFFFAFAF8),
    surfaceRaised = Color(0xFFE9E9E6),
    primary = Color(0xFF0A0A0A),
    secondary = Color(0xFF6E6E6A),
    accent = Color(0xFFE12D22),
    onAccent = Color(0xFFFFFFFF),
    outline = Color(0xFFD4D4D0),
    textPrimary = Color(0xFF141414),
    textSecondary = Color(0xFF6E6E6A),
    textDisabled = Color(0xFFB0B0AC)
)

val LocalMonoraColors = staticCompositionLocalOf { darkColors }

object MonoraTheme {
    val colors: MonoraColors
        @Composable get() = LocalMonoraColors.current

    val typography: androidx.compose.material3.Typography
        @Composable get() = MonoraTypography
}

@Composable
fun MonoraTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (darkTheme) darkColors else lightColors
    CompositionLocalProvider(LocalMonoraColors provides colors) {
        MaterialTheme(
            colorScheme = MaterialTheme.colorScheme.copy(
                background = colors.background,
                surface = colors.surface,
                surfaceVariant = colors.surfaceRaised,
                primary = colors.primary,
                secondary = colors.secondary,
                outline = colors.outline
            ),
            typography = MonoraTypography,
            content = content
        )
    }
}
