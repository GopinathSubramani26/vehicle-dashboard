package com.vehicledashboard.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Green40,
    onPrimary = Color.White,
    primaryContainer = Green90,
    onPrimaryContainer = Green20,
    secondary = Ink45,
    onSecondary = Color.White,
    secondaryContainer = Ink92,
    onSecondaryContainer = Ink20,
    error = Red40,
    onError = Color.White,
    errorContainer = Red90,
    onErrorContainer = Red30,
    background = Ink96,
    onBackground = Ink10,
    surface = Ink96,
    onSurface = Ink10,
    surfaceVariant = Ink92,
    onSurfaceVariant = Ink45,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Ink92,
    surfaceContainerHighest = Ink92,
    outline = Ink45,
    outlineVariant = Ink88,
    inverseSurface = Ink20,
    inverseOnSurface = Ink96,
    inversePrimary = Green80,
)

private val DarkColors = darkColorScheme(
    primary = Green80,
    onPrimary = Green20,
    primaryContainer = Green30,
    onPrimaryContainer = Green90,
    secondary = Ink75,
    onSecondary = Ink20,
    secondaryContainer = Ink20,
    onSecondaryContainer = Ink88,
    error = Red80,
    onError = Red20,
    errorContainer = Red30,
    onErrorContainer = Red90,
    background = Ink5,
    onBackground = Ink92,
    surface = Ink5,
    onSurface = Ink92,
    surfaceVariant = Ink20,
    onSurfaceVariant = Ink75,
    surfaceContainerLowest = Ink5,
    surfaceContainerLow = Ink10,
    surfaceContainer = Ink15,
    surfaceContainerHigh = Ink20,
    surfaceContainerHighest = Ink20,
    outline = Ink75,
    outlineVariant = Ink30,
    inverseSurface = Ink92,
    inverseOnSurface = Ink10,
    inversePrimary = Green40,
)

private val VehicleDashboardShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun VehicleDashboardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = VehicleDashboardShapes,
        typography = VehicleDashboardTypography,
        content = content,
    )
}
