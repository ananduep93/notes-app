package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val KeepDarkColorScheme = darkColorScheme(
    primary = KeepYellow,
    onPrimary = Color(0xFF202124),
    primaryContainer = Color(0xFF5A4300),
    onPrimaryContainer = Color(0xFFFFDF99),
    secondary = KeepYellowLight,
    onSecondary = Color(0xFF3B2F00),
    background = Color(0xFF202124),
    onBackground = Color(0xFFE8EAED),
    surface = Color(0xFF202124),
    onSurface = Color(0xFFE8EAED),
    surfaceVariant = Color(0xFF303134),
    onSurfaceVariant = Color(0xFFBDC1C6),
    outline = Color(0xFF5F6368),
    outlineVariant = Color(0xFF3C4043)
)

private val KeepLightColorScheme = lightColorScheme(
    primary = Color(0xFF355D49),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9ECDD),
    onPrimaryContainer = Color(0xFF19392B),
    secondary = Color(0xFFF29900),
    onSecondary = Color.White,
    background = Color(0xFFF8F8F0),
    onBackground = Color(0xFF202124),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF202124),
    surfaceVariant = Color(0xFFF1F3F4),
    onSurfaceVariant = Color(0xFF5F6368),
    outline = Color(0xFFE0E0E0),
    outlineVariant = Color(0xFFEEEEEE)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) KeepDarkColorScheme else KeepLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
