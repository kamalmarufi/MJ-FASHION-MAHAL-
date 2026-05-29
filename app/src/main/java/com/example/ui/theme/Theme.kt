package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

// Dark luxury color scheme (Caviar & Gold)
private val DarkColorScheme = darkColorScheme(
    primary = RoyalGold,
    secondary = SoftBronze,
    tertiary = LightSand,
    background = PitchBlack,
    surface = CaviarBlack,
    onPrimary = PitchBlack,
    onSecondary = PlatinumWhite,
    onTertiary = PitchBlack,
    onBackground = PlatinumWhite,
    onSurface = PlatinumWhite,
    surfaceVariant = CharcoalDark,
    onSurfaceVariant = SilverGray,
    outline = MutedSlate
)

// Light luxury color scheme (Silk Ivory & Gold)
private val LightColorScheme = lightColorScheme(
    primary = RoyalGold,
    secondary = SoftBronze,
    tertiary = CharcoalDark,
    background = PlatinumWhite,
    surface = PlatinumWhite,
    onPrimary = PitchBlack,
    onSecondary = CharcoalDark,
    onTertiary = PlatinumWhite,
    onBackground = PitchBlack,
    onSurface = PitchBlack,
    surfaceVariant = PlatinumWhite,
    onSurfaceVariant = CharcoalDark,
    outline = SilverGray
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Keep dynamicColor false to preserve the luxury black, gold and white aesthetic
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
