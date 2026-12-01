package com.shaur.aiscreenshotcompanion.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val SiftColorScheme = darkColorScheme(
    primary            = GlassAccent,
    secondary          = GlassAccentDim,
    tertiary           = GlassWarning,
    background         = GlassBgPrimary,
    surface            = GlassBgSecondary,
    surfaceVariant     = GlassPaneElevated,
    outline            = GlassBorder,
    onPrimary          = GlassBgPrimary,
    onSecondary        = GlassOnSurface,
    onBackground       = GlassOnSurface,
    onSurface          = GlassOnSurface,
    onSurfaceVariant   = GlassOnSurfaceSecondary,
    error              = GlassError,
    onError            = GlassBgPrimary
)

@Composable
fun AIScreenshotCompanionTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Light system icons on Sift's dark graphite background.
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = SiftColorScheme,
        typography  = Typography,
        content     = content
    )
}
