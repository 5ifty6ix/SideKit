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
import com.sidekit.app.data.CalibrationDataStore

private val CustomDarkColorScheme = darkColorScheme(
    primary = PaletteJade,              // #3fb68d
    onPrimary = PaletteCharcoal,        // #1a1815
    primaryContainer = PaletteDeepPine, // #0c392a
    onPrimaryContainer = PalettePaleMint,// #b3f0dd
    secondary = PaletteDustyRose,       // #c59292
    onSecondary = PaletteCharcoal,      // #1a1815
    secondaryContainer = PaletteChestnut,// #6e3326
    onSecondaryContainer = PaletteOffWhite,
    tertiary = PaletteWine,             // #920e17
    onTertiary = PaletteOffWhite,
    background = PaletteCharcoal,       // #1a1815
    onBackground = PaletteOffWhite,     // #f4f4f1
    surface = CharcoalSurface,          // #22201c
    onSurface = PaletteOffWhite,        // #f4f4f1
    surfaceVariant = CharcoalElevated,  // #2b2824
    onSurfaceVariant = PaletteDustyRose,
    outline = CharcoalBorder,           // #383530
    outlineVariant = PaletteSlate       // #494a4a
)

private val CustomLightColorScheme = lightColorScheme(
    primary = PaletteEmerald,           // #018f61
    onPrimary = PaletteOffWhite,        // #f4f4f1
    primaryContainer = PalettePaleMint, // #b3f0dd
    onPrimaryContainer = PaletteDeepPine,// #0c392a
    secondary = PaletteJade,            // #3fb68d
    onSecondary = PaletteOffWhite,      // #f4f4f1
    secondaryContainer = OffWhiteElevated,
    onSecondaryContainer = PaletteDeepPine,
    tertiary = PaletteWine,             // #920e17
    onTertiary = PaletteOffWhite,
    background = PaletteOffWhite,       // #f4f4f1
    onBackground = PaletteCharcoal,     // #1a1815
    surface = OffWhiteSurface,          // #ffffff
    onSurface = PaletteCharcoal,        // #1a1815
    surfaceVariant = OffWhiteElevated,  // #e9e9e4
    onSurfaceVariant = PaletteSlate,    // #494a4a
    outline = OffWhiteBorder,           // #d6d6cf
    outlineVariant = PaletteDustyRose   // #c59292
)

@Composable
fun SidekitTheme(
    themeMode: String = CalibrationDataStore.THEME_SYSTEM,
    content: @Composable () -> Unit
) {
    val isSystemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        CalibrationDataStore.THEME_LIGHT -> false
        CalibrationDataStore.THEME_DARK -> true
        else -> isSystemDark
    }

    val colorScheme = if (isDark) CustomDarkColorScheme else CustomLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = colorScheme.background.toArgb()
                window.navigationBarColor = colorScheme.background.toArgb()
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !isDark
                insetsController.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
