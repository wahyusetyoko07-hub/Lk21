package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TvDarkColorScheme = darkColorScheme(
    primary = TvCrimson,
    onPrimary = TvTextPrimary,
    primaryContainer = TvCrimsonBright,
    onPrimaryContainer = TvTextPrimary,
    secondary = TvAmberFocus,
    onSecondary = TvObsidian,
    secondaryContainer = TvSurfaceHighlight,
    onSecondaryContainer = TvAmberSoft,
    tertiary = TvSuccess,
    onTertiary = TvObsidian,
    background = TvObsidian,
    onBackground = TvTextPrimary,
    surface = TvSurface,
    onSurface = TvTextPrimary,
    surfaceVariant = TvSurfaceElevated,
    onSurfaceVariant = TvTextSecondary,
    outline = TvBorderSubtle,
    outlineVariant = TvSurfaceHighlight,
    error = TvDanger,
    onError = TvTextPrimary,
)

private val TvShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun Lk21TvTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TvDarkColorScheme,
        typography = TvTypography,
        shapes = TvShapes,
        content = content,
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    Lk21TvTheme(content = content)
}
