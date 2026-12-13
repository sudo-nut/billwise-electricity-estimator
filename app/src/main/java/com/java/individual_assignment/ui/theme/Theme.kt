package com.java.individual_assignment.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF70D7C9),
    onPrimary = Color(0xFF003731),
    secondary = Color(0xFFABDAD3),
    tertiary = Color(0xFFFFB988),
    background = Color(0xFF101A18),
    surface = Color(0xFF172321),
    onSurface = Color(0xFFE3F2EF),
    surfaceVariant = Color(0xFF293936),
    onSurfaceVariant = Color(0xFFB9CCC7),
    secondaryContainer = Color(0xFF244843),
    onSecondaryContainer = Color(0xFFD1ECE7)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF087E75),
    onPrimary = Color.White,
    secondary = Color(0xFF075E57),
    tertiary = Color(0xFFB45B26),
    background = Color(0xFFF7FAF9),
    surface = Color.White,
    onSurface = Color(0xFF172321)
)

@Composable
fun Individual_AssignmentTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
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
