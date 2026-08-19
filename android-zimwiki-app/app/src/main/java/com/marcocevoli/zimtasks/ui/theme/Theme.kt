package com.marcocevoli.zimtasks.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ZimGreen = Color(0xFF2E7D6B)
private val ZimGreenDark = Color(0xFF7FCDB8)

private val LightColors = lightColorScheme(
    primary = ZimGreen,
    secondary = Color(0xFF4C6F64)
)

private val DarkColors = darkColorScheme(
    primary = ZimGreenDark,
    secondary = Color(0xFFB2CCC2)
)

@Composable
fun ZimTasksTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) DarkColors else LightColors
    MaterialTheme(colorScheme = colors, content = content)
}
