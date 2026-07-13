package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CyberColorScheme = darkColorScheme(
    primary = NeonCyan,
    secondary = NeonCyanDark,
    tertiary = CyberRed,
    background = CyberBackground,
    surface = CyberSurface,
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = CyberText,
    onSurface = CyberText
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Always force dark for this cyber theme
    dynamicColor: Boolean = false, // Disable dynamic colors
    content: @Composable () -> Unit,
) {
    MaterialTheme(colorScheme = CyberColorScheme, typography = Typography, content = content)
}
