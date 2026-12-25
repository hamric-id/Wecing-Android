package com.hamric.wecing.core.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val WecingDarkColors = darkColorScheme(
    background = Color.Black,
    surface = Color(0xFF0A0A0D),
    primary = Color.White,
    onPrimary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun WecingTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WecingDarkColors,
        content = content
    )
}
