package com.johnsamte.laisiangthou.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = PureWhite,
    onPrimary = PureBlack,
    primaryContainer = Color(0xFF2C2C2C),
    onPrimaryContainer = PureWhite,
    secondary = LightGrey,
    onSecondary = PureBlack,
    secondaryContainer = Color(0xFF222222),
    onSecondaryContainer = LightGrey,
    background = PureBlack,
    onBackground = PureWhite,
    surface = PureBlack,
    onSurface = PureWhite,
    surfaceVariant = Color(0xFF181818),
    onSurfaceVariant = Color(0xFFB0B0B0),
    outline = Color(0xFF444444),
    outlineVariant = Color(0xFF2E2E2E)
)

private val LightColorScheme = lightColorScheme(
    primary = PureBlack,
    onPrimary = PureWhite,
    primaryContainer = Color(0xFFE0E0E0),
    onPrimaryContainer = PureBlack,
    secondary = DarkCharcoal,
    onSecondary = PureWhite,
    secondaryContainer = Color(0xFFEEEEEE),
    onSecondaryContainer = DarkCharcoal,
    background = PureWhite,
    onBackground = PureBlack,
    surface = PureWhite,
    onSurface = PureBlack,
    surfaceVariant = Color(0xFFF4F4F4),
    onSurfaceVariant = Color(0xFF424242),
    outline = Color(0xFFCCCCCC),
    outlineVariant = Color(0xFFE5E5E5)
)

@Composable
fun LaisiangthouTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.surface.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
