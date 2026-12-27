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
    val sageWash: Color,
    val clayWash: Color,
    val tealWash: Color,
    val hairlineBorder: Color,
    val auraPrimary: Color,
    val auraSecondary: Color,
    val isDark: Boolean
)

private val LightExtendedColors = YatraExtendedColors(
    success = SuccessGreen,
    onSuccess = Color(0xFFFFFDFA),
    successContainer = SuccessContainer,
    warning = WarningAmber,
    warningContainer = WarningContainerLight,
    destructive = HeartCoral,
    destructiveContainer = HeartContainer,
    elevatedSurface = CreamElevated,
    mutedSurface = CreamMuted,
    sageWash = MutedSageSoft,
    clayWash = SaffronContainer,
    tealWash = IndigoContainer,
    hairlineBorder = OutlineLight,
    auraPrimary = Color.Transparent,
    auraSecondary = Color.Transparent,
    isDark = false
)

private val DarkExtendedColors = YatraExtendedColors(
    success = SuccessGreenDark,
    onSuccess = Color(0xFF0E2418),
    successContainer = SuccessContainerDark,
    warning = SaffronDarkSecondary,
    warningContainer = WarningContainerDark,
    destructive = HeartCoralDark,
    destructiveContainer = Color(0xFF3E1C1D),
    elevatedSurface = MidnightElevated,
    mutedSurface = MidnightMuted,
    sageWash = TealDarkContainer,
    clayWash = SaffronDarkContainer,
    tealWash = IndigoDarkContainer,
    hairlineBorder = OutlineDark,
    auraPrimary = Color.Transparent,
    auraSecondary = Color.Transparent,
    isDark = true
)

val LocalYatraColors = staticCompositionLocalOf { LightExtendedColors }

val YatraColors: YatraExtendedColors
    @Composable
    get() = LocalYatraColors.current

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color(0xFFFFFDFA),
    primaryContainer = TealContainer,
    onPrimaryContainer = OnTealContainer,
    secondary = SaffronSecondary,
    onSecondary = Color(0xFFFFFDFA),
    secondaryContainer = SaffronContainer,
    onSecondaryContainer = OnSaffronContainer,
    tertiary = IndigoTertiary,
    onTertiary = Color(0xFFFFFDFA),
    tertiaryContainer = IndigoContainer,
    onTertiaryContainer = OnIndigoContainer,
    error = HeartCoral,
    onError = Color(0xFFFFFDFA),
    errorContainer = HeartContainer,
    onErrorContainer = Color(0xFF561D20),
    background = CreamBackground,
    onBackground = OnSurfaceLight,
    surface = SurfaceWhite,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    outlineVariant = OutlineLight.copy(alpha = 0.72f)
)

private val DarkColorScheme = darkColorScheme(
    primary = TealDarkPrimary,
    onPrimary = Color(0xFF10241D),
    primaryContainer = TealDarkContainer,
    onPrimaryContainer = OnTealDarkContainer,
    secondary = SaffronDarkSecondary,
    onSecondary = Color(0xFF3A1B0E),
    secondaryContainer = SaffronDarkContainer,
    onSecondaryContainer = OnSaffronDarkContainer,
    tertiary = IndigoDarkTertiary,
    onTertiary = Color(0xFF13252A),
    tertiaryContainer = IndigoDarkContainer,
    onTertiaryContainer = OnIndigoDarkContainer,
    error = HeartCoralDark,
    onError = Color(0xFF421518),
    errorContainer = Color(0xFF3E1C1D),
    onErrorContainer = Color(0xFFF6D2D3),
    background = MidnightBackground,
    onBackground = OnSurfaceDark,
    surface = MidnightSurface,
    onSurface = OnSurfaceDark,
    surfaceVariant = MidnightSurfaceVariant,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    outlineVariant = OutlineDark.copy(alpha = 0.72f)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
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
