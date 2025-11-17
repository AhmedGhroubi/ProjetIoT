package com.example.projetiot.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// Define your app colors from colors.xml
object AppColors {
    val PrimaryGreen = Color(0xFF2ECC71)
    val PrimaryGreenDark = Color(0xFF27AE60)
    val SecondaryGreen = Color(0xFF1ABC9C)

    val ErrorRed = Color(0xFFE74C3C)
    val WarningOrange = Color(0xFFF39C12)
    val SuccessGreen = Color(0xFF27AE60)

    val BackgroundLight = Color(0xFFFAFAFA)
    val BackgroundDark = Color(0xFF121212)

    val SurfaceLight = Color(0xFFFFFFFF)
    val SurfaceDark = Color(0xFF1E1E1E)

    val TextPrimary = Color(0xFF34495E)
    val TextSecondary = Color(0xFF8A8A8A)
    val TextLight = Color(0xFFFFFFFF)
    val Black = Color(0xFF000000)
    val White = Color(0xFFFFFFFF)
}

// Light color scheme
private val LightColorScheme = lightColorScheme(
    primary = AppColors.PrimaryGreen,
    onPrimary = Color.White,
    primaryContainer = AppColors.PrimaryGreen,
    onPrimaryContainer = Color.White,
    secondary = AppColors.SecondaryGreen,
    onSecondary = Color.White,
    secondaryContainer = AppColors.SecondaryGreen,
    onSecondaryContainer = Color.White,
    tertiary = AppColors.WarningOrange,
    onTertiary = Color.White,
    error = AppColors.ErrorRed,
    onError = Color.White,
    errorContainer = Color(0xFFF8D7DA),
    onErrorContainer = AppColors.ErrorRed,
    background = AppColors.BackgroundLight,
    onBackground = AppColors.TextPrimary,
    surface = AppColors.SurfaceLight,
    onSurface = AppColors.TextPrimary,
    surfaceVariant = Color(0xFFF0F0F0),
    onSurfaceVariant = AppColors.TextSecondary
)

// Dark color scheme
private val DarkColorScheme = darkColorScheme(
    primary = AppColors.SecondaryGreen,
    onPrimary = Color.White,
    primaryContainer = AppColors.PrimaryGreen,
    onPrimaryContainer = Color.White,
    secondary = AppColors.SecondaryGreen,
    onSecondary = Color.White,
    secondaryContainer = AppColors.PrimaryGreen,
    onSecondaryContainer = Color.White,
    tertiary = AppColors.WarningOrange,
    onTertiary = Color.White,
    error = AppColors.ErrorRed,
    onError = Color.White,
    errorContainer = Color(0xFF5F2120),
    onErrorContainer = Color(0xFFF8D7DA),
    background = AppColors.BackgroundDark,
    onBackground = Color.White,
    surface = AppColors.SurfaceDark,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF2A2A2A),
    onSurfaceVariant = Color(0xFFB0B0B0)
)

@Composable
fun FridgeAppTheme(
    darkTheme: Boolean = isSystemInDarkMode(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

@Composable
private fun isSystemInDarkMode(): Boolean {
    return (LocalContext.current.resources.configuration.uiMode and
            android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES
}