package com.medconect.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    secondary = SlateSecondary,
    background = SlateBackground,
    surface = White,
    onPrimary = White,
    onSecondary = White,
    onBackground = SlateSecondary,
    onSurface = SlateSecondary,
    error = ErrorRed
)

@Composable
fun MedConectTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}
