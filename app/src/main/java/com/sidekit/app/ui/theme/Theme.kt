package com.sidekit.app.ui.theme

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

private val MatteDarkColorScheme = darkColorScheme(
    primary = GreenMatteSage,
    onPrimary = MatteDarkBackground,
    primaryContainer = GreenMatteDark,
    onPrimaryContainer = GreenMattePale,
    secondary = AmberMatteWarm,
    onSecondary = MatteDarkBackground,
    secondaryContainer = MatteDarkHighlight,
    onSecondaryContainer = AmberMatteWarm,
    tertiary = GreenMatteLight,
    onTertiary = MatteDarkBackground,
    background = MatteDarkBackground,
    onBackground = TextLightPrimary,
    surface = MatteDarkSurface,
    onSurface = TextLightPrimary,
    surfaceVariant = MatteDarkElevated,
    onSurfaceVariant = TextLightSecondary,
    outline = MatteDarkBorder,
    outlineVariant = EarthBorder
)

private val MatteLightColorScheme = lightColorScheme(
    primary = GreenMattePrimary,
    onPrimary = OffWhiteSurface,
    primaryContainer = GreenMattePale,
    onPrimaryContainer = GreenMatteDark,
    secondary = OliveMatte,
    onSecondary = OffWhiteSurface,
    secondaryContainer = OffWhiteElevated,
    onSecondaryContainer = GreenMatteDark,
    tertiary = GreenMatteMedium,
    onTertiary = OffWhiteSurface,
    background = OffWhiteBackground,
    onBackground = TextDarkPrimary,
    surface = OffWhiteSurface,
    onSurface = TextDarkPrimary,
    surfaceVariant = OffWhiteElevated,
    onSurfaceVariant = TextDarkSecondary,
    outline = OffWhiteBorder,
    outlineVariant = SandMatte
)

@Composable
fun SidekitTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MatteDarkColorScheme else MatteLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = colorScheme.background.toArgb()
                window.navigationBarColor = colorScheme.background.toArgb()
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
