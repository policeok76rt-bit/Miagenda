package com.instituto.miagenda.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF0E7C86),
    onPrimary = Color.White,
    background = Color(0xFFFAFBFC),
    onBackground = Color(0xFF1B2A41),
    surface = Color.White,
    onSurface = Color(0xFF1B2A41)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF63D2DB),
    onPrimary = Color(0xFF00363B),
    background = Color(0xFF101820),
    onBackground = Color(0xFFE6EDF3),
    surface = Color(0xFF1B2A41),
    onSurface = Color(0xFFE6EDF3)
)

@Composable
fun MiAgendaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
