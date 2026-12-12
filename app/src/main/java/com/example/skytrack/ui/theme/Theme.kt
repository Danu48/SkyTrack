package com.example.skytrack.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.darkColorScheme

private val SkyDarkColorScheme = darkColorScheme(
    primary = SkyPrimary,
    secondary = SkySecondary,
    background = SkyBackground,
    surface = SkySurface,
    onPrimary = SkyWhite,
    onSecondary = SkyWhite,
    onBackground = SkyWhite,
    onSurface = SkyWhite,
    error = SkyError
)

@Composable
fun SkyTrackTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SkyDarkColorScheme,
        typography = Typography,
        content = content
    )
}


