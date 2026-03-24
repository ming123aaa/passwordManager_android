package com.ohuang.composeapp

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BluePrimary = Color(0xFF1976D2)
val BlueOnPrimary = Color(0xFFFFFFFF)
val BluePrimaryContainer = Color(0xFFD1E4FF)
val BlueOnPrimaryContainer = Color(0xFF001D36)

val BlueSecondary = Color(0xFF0288D1)
val BlueOnSecondary = Color(0xFFFFFFFF)
val BlueSecondaryContainer = Color(0xFFC1E8FF)
val BlueOnSecondaryContainer = Color(0xFF001E2B)

val BlueBackground = Color(0xFFF8FDFF)
val BlueSurface = Color(0xFFF8FDFF)
val BlueOnSurface = Color(0xFF001F2A)

// Dark variants
val DarkBluePrimary = Color(0xFF9ECAFF)
val DarkBlueOnPrimary = Color(0xFF003258)
val DarkBluePrimaryContainer = Color(0xFF00497D)
val DarkBlueOnPrimaryContainer = Color(0xFFD1E4FF)

val DarkBlueBackground = Color(0xFF001F2A)
val DarkBlueSurface = Color(0xFF001F2A)
val DarkBlueOnSurface = Color(0xFFBFE9FF)

private val LightColorScheme = lightColorScheme(
    primary = BluePrimary,
    onPrimary = BlueOnPrimary,
    primaryContainer = BluePrimaryContainer,
    onPrimaryContainer = BlueOnPrimaryContainer,
    secondary = BlueSecondary,
    onSecondary = BlueOnSecondary,
    secondaryContainer = BlueSecondaryContainer,
    onSecondaryContainer = BlueOnSecondaryContainer,
    background = BlueBackground,
    surface = BlueSurface,
    onBackground = BlueOnSurface,
    onSurface = BlueOnSurface
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkBluePrimary,
    onPrimary = DarkBlueOnPrimary,
    primaryContainer = DarkBluePrimaryContainer,
    onPrimaryContainer = DarkBlueOnPrimaryContainer,
    background = DarkBlueBackground,
    surface = DarkBlueSurface,
    onBackground = DarkBlueOnSurface,
    onSurface = DarkBlueOnSurface
)

@Composable
fun BlueAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
