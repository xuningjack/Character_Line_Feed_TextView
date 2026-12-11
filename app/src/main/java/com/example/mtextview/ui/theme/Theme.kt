package com.example.mtextview.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val LightColors = lightColorScheme(
    primary = Color(0xFF1B4332),
    onPrimary = Color(0xFFF7F4EE),
    background = Color(0xFFF4F1EA),
    onBackground = Color(0xFF1C1B19),
    surface = Color(0xFFFFFCF7),
    onSurface = Color(0xFF1C1B19),
    surfaceVariant = Color(0xFFE7E1D6),
    onSurfaceVariant = Color(0xFF554F46),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB7E4C7),
    onPrimary = Color(0xFF0E241F),
    background = Color(0xFF141311),
    onBackground = Color(0xFFE8E4DC),
    surface = Color(0xFF1E1C19),
    onSurface = Color(0xFFE8E4DC),
    surfaceVariant = Color(0xFF3A3631),
    onSurfaceVariant = Color(0xFFCBC4B8),
)

private val AppTypography = Typography(
    headlineSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
)

@Composable
fun CharacterLineFeedTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        typography = AppTypography,
        content = content,
    )
}
