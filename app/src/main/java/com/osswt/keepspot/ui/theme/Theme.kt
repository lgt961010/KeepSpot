package com.osswt.keepspot.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = Forest,
    onPrimary = SurfaceWarm,
    primaryContainer = MintWash,
    onPrimaryContainer = ForestDeep,
    secondary = Clay,
    onSecondary = SurfaceWarm,
    secondaryContainer = ClayWash,
    onSecondaryContainer = ColorTokens.clayDeep,
    background = Canvas,
    onBackground = Ink,
    surface = SurfaceWarm,
    onSurface = Ink,
    surfaceVariant = ColorTokens.surfaceMuted,
    onSurfaceVariant = InkSoft,
    outline = Line,
)

private val DarkColors = darkColorScheme(
    primary = Sage,
    onPrimary = ForestDeep,
    primaryContainer = Forest,
    onPrimaryContainer = NightText,
    secondary = ColorTokens.clayLight,
    onSecondary = ColorTokens.clayDeep,
    secondaryContainer = ColorTokens.clayNight,
    onSecondaryContainer = NightText,
    background = Night,
    onBackground = NightText,
    surface = NightSurface,
    onSurface = NightText,
    surfaceVariant = NightRaised,
    onSurfaceVariant = NightSoft,
    outline = ColorTokens.nightLine,
)

private object ColorTokens {
    val surfaceMuted = androidx.compose.ui.graphics.Color(0xFFF0EEE8)
    val clayDeep = androidx.compose.ui.graphics.Color(0xFF6A351F)
    val clayLight = androidx.compose.ui.graphics.Color(0xFFF0AD86)
    val clayNight = androidx.compose.ui.graphics.Color(0xFF5A3828)
    val nightLine = androidx.compose.ui.graphics.Color(0xFF3A423B)
}

@Composable
fun KeepSpotTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colors.background.toArgb()
            window.navigationBarColor = colors.background.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
            }
        }
    }

    MaterialTheme(
        colorScheme = colors,
        typography = KeepSpotTypography,
        content = content,
    )
}
