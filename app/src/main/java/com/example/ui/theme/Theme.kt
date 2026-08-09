package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val ClipperDarkColorScheme = darkColorScheme(
    primary = SleekIndigoAccent,
    onPrimary = TextPureWhite,
    primaryContainer = SleekIndigoPrimary,
    onPrimaryContainer = TextPureWhite,
    secondary = SleekPurpleSecondary,
    onSecondary = SaaSBackgroundDark,
    secondaryContainer = SaASCardDark,
    onSecondaryContainer = SleekIndigoLight,
    tertiary = SleekCyanAccent,
    background = SaaSBackgroundDark,
    onBackground = TextWhite,
    surface = SaASSurfaceDark,
    onSurface = TextWhite,
    surfaceVariant = SaASCardDark,
    onSurfaceVariant = TextMuted,
    outline = SaASCardBorder
)

@Composable
fun ClipperProTheme(
    darkTheme: Boolean = true, // Force SaaS dark vibe
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = ClipperDarkColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = SaaSBackgroundDark.toArgb()
            window.navigationBarColor = SaaSBackgroundDark.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
