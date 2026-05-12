package com.raktavahini.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = BloodRed,
    onPrimary = White,
    primaryContainer = SoftRed,
    onPrimaryContainer = White,
    secondary = DarkRed,
    onSecondary = White,
    background = OffWhite,
    onBackground = DarkGray,
    surface = White,
    onSurface = Black
)

private val DarkColorScheme = darkColorScheme(
    primary = SoftRed,
    onPrimary = Black,
    primaryContainer = BloodRed,
    onPrimaryContainer = White,
    secondary = BloodRed,
    onSecondary = White,
    background = DarkGray,
    onBackground = White,
    surface = Black,
    onSurface = White
)

@Composable
fun RaktaVahiniTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
