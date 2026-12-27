package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class YatraExtendedColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val destructive: Color,
    val destructiveContainer: Color,
    val elevatedSurface: Color,
    val mutedSurface: Color,
    val hairlineBorder: Color,
    val auraPrimary: Color,
    val auraSecondary: Color,
    val isDark: Boolean
)

private val LightExtendedColors = YatraExtendedColors(
    success = SuccessGreen,
    onSuccess = Color.White,
    successContainer = SuccessContainer,
    warning = WarningAmber,
    warningContainer = WarningContainerLight,
    destructive = HeartCoral,
    destructiveContainer = HeartContainer,
    elevatedSurface = CreamElevated,
    mutedSurface = CreamMuted,
    hairlineBorder = OutlineLight.copy(alpha = 0.78f),
    auraPrimary = TealPrimary.copy(alpha = 0.065f),
    auraSecondary = SaffronSecondary.copy(alpha = 0.055f),
    isDark = false
)

private val DarkExtendedColors = YatraExtendedColors(
    success = SuccessGreenDark,
    onSuccess = Color(0xFF0A2613),
    successContainer = SuccessContainerDark,
    warning = SaffronDarkSecondary,
    warningContainer = WarningContainerDark,
    destructive = HeartCoralDark,
    destructiveContainer = Color(0xFF4D1025),
    elevatedSurface = MidnightElevated,
    mutedSurface = MidnightMuted,
    hairlineBorder = OutlineDark.copy(alpha = 0.85f),
    auraPrimary = TealDarkPrimary.copy(alpha = 0.075f),
    auraSecondary = SaffronDarkSecondary.copy(alpha = 0.055f),
    isDark = true
)

val LocalYatraColors = staticCompositionLocalOf { LightExtendedColors }

val YatraColors: YatraExtendedColors
    @Composable
    get() = LocalYatraColors.current

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color.White,
    primaryContainer = TealContainer,
    onPrimaryContainer = OnTealContainer,
    secondary = SaffronSecondary,
    onSecondary = Color.White,
    secondaryContainer = SaffronContainer,
    onSecondaryContainer = OnSaffronContainer,
    tertiary = IndigoTertiary,
    onTertiary = Color.White,
    tertiaryContainer = IndigoContainer,
    onTertiaryContainer = OnIndigoContainer,
    error = HeartCoral,
    onError = Color.White,
    errorContainer = HeartContainer,
    onErrorContainer = Color(0xFF6B0B24),
    background = CreamBackground,
    onBackground = OnSurfaceLight,
    surface = SurfaceWhite,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    outlineVariant = OutlineLight.copy(alpha = 0.7f)
)

private val DarkColorScheme = darkColorScheme(
    primary = TealDarkPrimary,
    onPrimary = Color(0xFF00372D),
    primaryContainer = TealDarkContainer,
    onPrimaryContainer = OnTealDarkContainer,
    secondary = SaffronDarkSecondary,
    onSecondary = Color(0xFF452400),
    secondaryContainer = SaffronDarkContainer,
    onSecondaryContainer = OnSaffronDarkContainer,
    tertiary = IndigoDarkTertiary,
    onTertiary = Color(0xFF121863),
    tertiaryContainer = IndigoDarkContainer,
    onTertiaryContainer = OnIndigoDarkContainer,
    error = HeartCoralDark,
    onError = Color(0xFF5A0019),
    errorContainer = Color(0xFF4D1025),
    onErrorContainer = Color(0xFFFFD9E1),
    background = MidnightBackground,
    onBackground = OnSurfaceDark,
    surface = MidnightSurface,
    onSurface = OnSurfaceDark,
    surfaceVariant = MidnightSurfaceVariant,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    outlineVariant = OutlineDark.copy(alpha = 0.65f)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun EnglishYatraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    CompositionLocalProvider(LocalYatraColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
