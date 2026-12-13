package com.kangyewon.keyconverter.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgDark = Color(0xFF0F1219)
val SurfaceDark = Color(0xFF1A202C)
val SurfaceElevated = Color(0xFF232B3A)
val WheelOuterFill = Color(0xFF1B2230)
val WheelInnerFill = Color(0xFF131822)
val WheelInnerHighlight = Color(0xFF1E2D45)
val WheelDivider = Color(0xFF2E384B)
val WheelRingBorder = Color(0xFF3E4C66)
val SourceBlue = Color(0xFF3B82F6)
val TargetCyan = Color(0xFF06B6D4)
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)

private val KeyConverterDarkColorScheme = darkColorScheme(
    primary = SourceBlue,
    onPrimary = Color.White,
    secondary = TargetCyan,
    onSecondary = Color.White,
    background = BgDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = WheelDivider
)

@Composable
fun KeyConverterTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KeyConverterDarkColorScheme,
        content = content
    )
}
