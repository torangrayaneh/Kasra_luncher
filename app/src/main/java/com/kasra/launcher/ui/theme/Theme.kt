package com.kasra.launcher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Midnight = Color(0xFF101522)
private val Frost = Color(0xFFF5F6FA)
private val Gold = Color(0xFFD7B978)
private val Slate = Color(0xFF222B3C)

@Composable
fun KasraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) {
        darkColorScheme(
            primary = Gold,
            secondary = Color(0xFFB9C7E0),
            background = Midnight,
            surface = Slate,
            onPrimary = Midnight,
            onBackground = Color.White,
            onSurface = Color.White
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF80612D),
            secondary = Color(0xFF56657D),
            background = Frost,
            surface = Color.White,
            onPrimary = Color.White,
            onBackground = Color(0xFF172033),
            onSurface = Color(0xFF172033)
        )
    }

    MaterialTheme(
        colorScheme = colors,
        content = content
    )
}
