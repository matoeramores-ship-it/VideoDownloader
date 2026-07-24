package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val PixelLightColorScheme = lightColorScheme(
    primary = PixelPurplePrimary,
    onPrimary = PixelPurpleOnPrimary,
    primaryContainer = PixelPurpleContainer,
    onPrimaryContainer = PixelPurpleOnContainer,
    secondaryContainer = PixelBlueContainer,
    onSecondaryContainer = PixelBlueOnContainer,
    tertiaryContainer = PixelPinkContainer,
    onTertiaryContainer = PixelPinkOnContainer,
    background = PixelLightBackground,
    onBackground = Color(0xFF1D1B20),
    surface = PixelLightSurface,
    onSurface = Color(0xFF1D1B20),
    surfaceVariant = Color(0xFFE7E0EC),
    onSurfaceVariant = Color(0xFF49454F),
    surfaceContainerLow = PixelLightSurfaceContainerLow,
    surfaceContainer = PixelLightSurfaceContainer,
    surfaceContainerHigh = PixelLightSurfaceContainerHigh,
    surfaceContainerHighest = PixelLightSurfaceContainerHighest,
    outline = PixelOutline,
    outlineVariant = PixelOutlineVariant
)

private val PixelDarkColorScheme = darkColorScheme(
    primary = PixelDarkPrimary,
    onPrimary = PixelDarkOnPrimary,
    primaryContainer = PixelDarkPrimaryContainer,
    onPrimaryContainer = PixelDarkOnPrimaryContainer,
    secondaryContainer = PixelDarkSecondaryContainer,
    onSecondaryContainer = PixelDarkOnSecondaryContainer,
    background = PixelDarkBackground,
    onBackground = Color(0xFFE6E0E9),
    surface = PixelDarkSurface,
    onSurface = Color(0xFFE6E0E9),
    surfaceVariant = Color(0xFF49454F),
    onSurfaceVariant = Color(0xFFCAC4D0),
    surfaceContainerLow = PixelDarkSurfaceContainerLow,
    surfaceContainer = PixelDarkSurfaceContainer,
    surfaceContainerHigh = PixelDarkSurfaceContainerHigh,
    surfaceContainerHighest = PixelDarkSurfaceContainerHighest,
    outline = PixelDarkOutline,
    outlineVariant = PixelDarkOutlineVariant
)

@Composable
fun MyApplicationTheme(
    themeMode: Int = 0, // 0 = System, 1 = Light, 2 = Dark
    useDynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }

    val colorScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> PixelDarkColorScheme
        else -> PixelLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
