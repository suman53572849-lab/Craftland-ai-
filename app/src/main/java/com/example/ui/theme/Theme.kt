package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val CraftlandColorScheme = darkColorScheme(
    primary = CyberCyan,
    onPrimary = VoidDark,
    primaryContainer = SurfaceElevated,
    onPrimaryContainer = CyberCyan,
    secondary = FlameOrange,
    onSecondary = VoidDark,
    secondaryContainer = SurfaceElevated,
    onSecondaryContainer = NeonAmber,
    tertiary = CyberPurple,
    background = VoidDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = SurfaceBorder,
    error = HazardRed
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = VoidDark.toArgb()
                window.navigationBarColor = VoidDark.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = CraftlandColorScheme,
        typography = Typography,
        content = content
    )
}
