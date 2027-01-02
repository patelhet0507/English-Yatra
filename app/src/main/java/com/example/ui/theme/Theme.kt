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

/**
 * Semantic tokens beyond Material 3's core roles. Every screen and component reads
 * from this palette so both themes stay coherent, restrained and accessible.
 */
@Immutable
data class YatraExtendedColors(
    // Semantic feedback
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val destructive: Color,
    val destructiveContainer: Color,
    val onDestructiveContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val onInfoContainer: Color,
    // Surfaces & structure
    val elevatedSurface: Color,
    val mutedSurface: Color,
    val surfaceSunken: Color,
    val borderStrong: Color,
    val hairlineBorder: Color,
    // Tonal washes
    val sageWash: Color,
    val clayWash: Color,
    val tealWash: Color,
    // Learning signals
    val learningProgress: Color,
    val learningTrack: Color,
    // Achievements & rewards
    val achievement: Color,
    val onAchievement: Color,
    val achievementContainer: Color,
    val onAchievementContainer: Color,
    val gold: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    // Text helpers
    val onSurfaceMuted: Color,
    // Interaction states
    val primaryPressed: Color,
    val primarySelected: Color,
    val pressedOverlay: Color,
    val selectedOverlay: Color,
    val scrim: Color,
    // Signature hero surface (deep pine in light, raised moss in dark)
    val heroSurface: Color,
    val onHeroSurface: Color,
    val onHeroSurfaceMuted: Color,
    val heroAccent: Color,
    // Texture
    val paperSpot: Color,
    val auraPrimary: Color,
    val auraSecondary: Color,
    val isDark: Boolean
)

private val LightExtendedColors = YatraExtendedColors(
    success = SuccessGreen,
    onSuccess = Color(0xFFFFFFFF),
    successContainer = SuccessContainer,
    onSuccessContainer = OnSuccessContainer,
    warning = WarningAmber,
    warningContainer = WarningContainerLight,
    onWarningContainer = OnWarningContainerLight,
    destructive = HeartCoral,
    destructiveContainer = HeartContainer,
    onDestructiveContainer = OnHeartContainer,
    info = InfoBlue,
    infoContainer = InfoContainerLight,
    onInfoContainer = OnInfoContainerLight,
    elevatedSurface = CreamElevated,
    mutedSurface = CreamMuted,
    surfaceSunken = Color(0xFFE9E9F3),
    borderStrong = OutlineStrongLight,
    hairlineBorder = OutlineLight,
    sageWash = MutedSageSoft,
    clayWash = SaffronContainer,
    tealWash = IndigoContainer,
    learningProgress = SuccessGreen,
    learningTrack = SurfaceVariantLight,
    achievement = XpGold,
    onAchievement = Color(0xFFFFFFFF),
    achievementContainer = XpGoldContainer,
    onAchievementContainer = OnXpGoldContainer,
    gold = Color(0xFF8A6524),
    goldContainer = XpGoldContainer,
    onGoldContainer = OnXpGoldContainer,
    onSurfaceMuted = OnSurfaceMutedLight,
    primaryPressed = TealPrimaryBright,
    primarySelected = TealPrimaryDark,
    pressedOverlay = Color(0xFF0066CC).copy(alpha = 0.08f),
    selectedOverlay = Color(0xFF0066CC).copy(alpha = 0.12f),
    scrim = Color(0xFF0B1120),
    heroSurface = TealPrimaryDark,
    onHeroSurface = Color(0xFFF7F8FA),
    onHeroSurfaceMuted = Color(0xFF9ECBFF),
    heroAccent = Color(0xFFFFD60A),
    paperSpot = PaperSpotLight,
    auraPrimary = Color.Transparent,
    auraSecondary = Color.Transparent,
    isDark = false
)

private val DarkExtendedColors = YatraExtendedColors(
    success = SuccessGreenDark,
    onSuccess = Color(0xFF082016),
    successContainer = SuccessContainerDark,
    onSuccessContainer = OnSuccessContainerDark,
    warning = SaffronDarkSecondary,
    warningContainer = WarningContainerDark,
    onWarningContainer = OnSaffronDarkContainer,
    destructive = HeartCoralDark,
    destructiveContainer = HeartContainerDark,
    onDestructiveContainer = OnHeartContainerDark,
    info = IndigoDarkTertiary,
    infoContainer = InfoContainerDark,
    onInfoContainer = OnIndigoDarkContainer,
    elevatedSurface = MidnightElevated,
    mutedSurface = MidnightMuted,
    surfaceSunken = Color(0xFF17171A),
    borderStrong = OutlineStrongDark,
    hairlineBorder = OutlineDark,
    sageWash = TealDarkContainer,
    clayWash = SaffronDarkContainer,
    tealWash = IndigoDarkContainer,
    learningProgress = TealDarkPrimary,
    learningTrack = MidnightSurfaceVariant,
    achievement = SaffronDarkSecondary,
    onAchievement = Color(0xFF38280F),
    achievementContainer = SaffronDarkContainer,
    onAchievementContainer = OnSaffronDarkContainer,
    gold = SaffronDarkSecondary,
    goldContainer = SaffronDarkContainer,
    onGoldContainer = OnSaffronDarkContainer,
    onSurfaceMuted = OnSurfaceMutedDark,
    primaryPressed = Color(0xFF409CFF),
    primarySelected = Color(0xFF7FB8FF),
    pressedOverlay = Color(0xFF0A84FF).copy(alpha = 0.10f),
    selectedOverlay = Color(0xFF3D9BFF).copy(alpha = 0.16f),
    scrim = Color(0xFF020617),
    heroSurface = Color(0xFF001B38),
    onHeroSurface = Color(0xFFF1F5F9),
    onHeroSurfaceMuted = Color(0xFF9ECBFF),
    heroAccent = Color(0xFFFFD60A),
    paperSpot = Color(0xFFFFD60A),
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
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = TealContainer,
    onPrimaryContainer = OnTealContainer,
    secondary = SaffronSecondary,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = SaffronContainer,
    onSecondaryContainer = OnSaffronContainer,
    tertiary = IndigoTertiary,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = IndigoContainer,
    onTertiaryContainer = OnIndigoContainer,
    error = HeartCoral,
    onError = Color(0xFFFFFFFF),
    errorContainer = HeartContainer,
    onErrorContainer = OnHeartContainer,
    background = CreamBackground,
    onBackground = OnSurfaceLight,
    surface = SurfaceWhite,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    outlineVariant = OutlineLight.copy(alpha = 0.72f),
    surfaceTint = TealPrimary,
    scrim = Color(0xFF0E1813),
    inverseSurface = OnSurfaceLight,
    inverseOnSurface = CreamBackground,
    inversePrimary = TealDarkPrimary
)

private val DarkColorScheme = darkColorScheme(
    primary = TealDarkPrimary,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = TealDarkContainer,
    onPrimaryContainer = OnTealDarkContainer,
    secondary = SaffronDarkSecondary,
    onSecondary = Color(0xFF38280F),
    secondaryContainer = SaffronDarkContainer,
    onSecondaryContainer = OnSaffronDarkContainer,
    tertiary = IndigoDarkTertiary,
    onTertiary = Color(0xFF10262C),
    tertiaryContainer = IndigoDarkContainer,
    onTertiaryContainer = OnIndigoDarkContainer,
    error = HeartCoralDark,
    onError = Color(0xFF3A0F0D),
    errorContainer = HeartContainerDark,
    onErrorContainer = OnHeartContainerDark,
    background = MidnightBackground,
    onBackground = OnSurfaceDark,
    surface = MidnightSurface,
    onSurface = OnSurfaceDark,
    surfaceVariant = MidnightSurfaceVariant,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    outlineVariant = OutlineDark.copy(alpha = 0.72f),
    surfaceTint = TealDarkPrimary,
    scrim = Color(0xFF050806),
    inverseSurface = OnSurfaceDark,
    inverseOnSurface = MidnightBackground,
    inversePrimary = TealPrimary
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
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
