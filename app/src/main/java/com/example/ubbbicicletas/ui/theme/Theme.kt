package com.example.ubbbicicletas.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = UbbNavy,
    onPrimary = Color.White,
    primaryContainer = UbbSkySoft,
    onPrimaryContainer = UbbNavy,
    secondary = UbbBlueMid,
    onSecondary = Color.White,
    secondaryContainer = LightSurfaceSubtle,
    onSecondaryContainer = UbbNavy,
    tertiary = UbbSky,
    onTertiary = Color.White,
    tertiaryContainer = UbbSkySoft,
    onTertiaryContainer = UbbNavy,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceSubtle,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    outlineVariant = LightBorder,
    error = StatusDanger,
    onError = Color.White,
    errorContainer = StatusDangerSurface,
    onErrorContainer = StatusDanger
)

@Composable
fun BikeUbbTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = Color.Transparent.toArgb()
                window.navigationBarColor = Color.Transparent.toArgb()
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = false
                insetsController.isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = LightColors,
        typography = BikeUbbTypography,
        content = content
    )
}
