package com.hyperpulse.optimizer.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val HyperPulseColorScheme = darkColorScheme(
    primary = NeonCyan,
    secondary = NeonBlue,
    background = DeepBackground,
    surface = DeepBackground,
    onPrimary = DeepBackground,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    error = DangerRed
)

@Composable
fun HyperPulseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HyperPulseColorScheme,
        content = content
    )
}
