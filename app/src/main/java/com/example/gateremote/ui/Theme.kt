package com.example.gateremote.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// 与 IRClimate 一致：仅浅色主题，青绿强调色
private val LightColors = lightColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    primaryContainer = TealLight,
    onPrimaryContainer = Teal,
    secondary = Teal,
    onSecondary = Color.White,
    background = BgGray,
    onBackground = DarkText,
    surface = Color.White,
    onSurface = DarkText,
    surfaceVariant = Color.White,
    onSurfaceVariant = GrayText,
    outline = DividerGray,
    outlineVariant = DividerGray,
    error = Color(0xFFE53935),
    onError = Color.White
)

@Composable
fun GateRemoteTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, content = content)
}
