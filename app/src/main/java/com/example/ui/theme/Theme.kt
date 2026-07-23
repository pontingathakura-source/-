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

private val DarkColorScheme =
    darkColorScheme(
        primary = GoldPrimary,
        onPrimary = Color.Black,
        primaryContainer = GoldDark,
        onPrimaryContainer = GoldLight,
        secondary = GoldSecondary,
        onSecondary = Color.Black,
        tertiary = CrimsonAccent,
        background = DarkBackground,
        onBackground = TextLight,
        surface = DarkSurface,
        onSurface = TextLight,
        surfaceVariant = DarkSurfaceVariant,
        onSurfaceVariant = TextSecondary
    )

private val LightColorScheme =
    lightColorScheme(
        primary = GoldDark,
        onPrimary = Color.White,
        primaryContainer = GoldLight,
        onPrimaryContainer = TextDark,
        secondary = GoldPrimary,
        onSecondary = TextDark,
        tertiary = CrimsonAccent,
        background = LightBackground,
        onBackground = TextDark,
        surface = LightSurface,
        onSurface = TextDark,
        surfaceVariant = LightSurfaceVariant,
        onSurfaceVariant = TextSecondary
    )

@Composable
fun CrazyCollectionTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }

            darkTheme -> DarkColorScheme
            else -> LightColorScheme
        }

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

