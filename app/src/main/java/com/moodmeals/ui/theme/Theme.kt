package com.moodmeals.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Light = lightColorScheme(
    primary = Color(0xFFE76F51),
    onPrimary = Color.White,
    secondary = Color(0xFF2A9D8F),
    tertiary = Color(0xFFE9C46A),
    background = Color(0xFFFFF8F3),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFFFE9DD),
)
private val Dark = darkColorScheme(
    primary = Color(0xFFFF8F70),
    secondary = Color(0xFF55C2B4),
    tertiary = Color(0xFFE9C46A),
)

@Composable
fun MoodMealsTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, content = content)
}
