package com.example.gymmembership.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val GymColorScheme = lightColorScheme(
    primary = BluePrimary,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = CyanAccent,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    background = BgLight,
    onBackground = TextPrimary,
    surface = BgCard,
    onSurface = TextPrimary,
    error = ErrorRed,
    onError = androidx.compose.ui.graphics.Color.White
)

@Composable
fun GymMembershipTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GymColorScheme,
        content = content
    )
}
