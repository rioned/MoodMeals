package com.moodmeals.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Light = lightColorScheme(
    primary = Color(0xFF2D6650),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0ECDD),
    onPrimaryContainer = Color(0xFF204C3B),
    secondary = Color(0xFFA35D42),
    secondaryContainer = Color(0xFFF4DFCD),
    onSecondaryContainer = Color(0xFF633B28),
    tertiary = Color(0xFFAF7A23),
    background = Color(0xFFF8F6F0),
    onBackground = Color(0xFF263C32),
    surface = Color(0xFFFFFEFA),
    onSurface = Color(0xFF263C32),
    surfaceVariant = Color(0xFFEEEFE5),
    onSurfaceVariant = Color(0xFF677267),
    outline = Color(0xFF7B867B),
    outlineVariant = Color(0xFFE0E3D9),
)
private val Dark = darkColorScheme(
    primary = Color(0xFFA5D4B1),
    onPrimary = Color(0xFF143B29),
    primaryContainer = Color(0xFF2C4D3A),
    onPrimaryContainer = Color(0xFFD9EFDA),
    secondary = Color(0xFFE3B499),
    secondaryContainer = Color(0xFF584233),
    onSecondaryContainer = Color(0xFFFFDEC7),
    tertiary = Color(0xFFE9C47B),
    background = Color(0xFF151D19),
    onBackground = Color(0xFFE5EBDF),
    surface = Color(0xFF202B24),
    onSurface = Color(0xFFE5EBDF),
    surfaceVariant = Color(0xFF303C32),
    onSurfaceVariant = Color(0xFFB9C4B6),
    outline = Color(0xFF8A9789),
    outlineVariant = Color(0xFF3A483D),
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 36.sp, letterSpacing = (-.6).sp),
    headlineSmall = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 25.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = (-.5).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 18.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = .8.sp),
)

@Composable
fun MoodMealsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) Dark else Light,
        typography = AppTypography,
        shapes = Shapes(small = RoundedCornerShape(12.dp), medium = RoundedCornerShape(20.dp), large = RoundedCornerShape(28.dp)),
        content = content,
    )
}
