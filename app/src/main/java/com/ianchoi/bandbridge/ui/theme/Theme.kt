package com.ianchoi.bandbridge.ui.theme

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

private val LightColorScheme = lightColorScheme(
    primary = MdBluePrimary,
    secondary = MdBlueSecondary,
    tertiary = MdBlueTertiary,
)

private val DarkColorScheme = darkColorScheme(
    primary = MdBluePrimary,
    secondary = MdBlueSecondary,
    tertiary = MdBlueTertiary,
)

@Composable
fun BandBridgeTheme(
    useDarkTheme: Boolean? = null,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val darkTheme = useDarkTheme ?: isSystemInDarkTheme()
    val context = LocalContext.current

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    if (context is Activity) {
        // Edge-to-edge configuration is handled by Activity#enableEdgeToEdge.
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content,
    )
}

