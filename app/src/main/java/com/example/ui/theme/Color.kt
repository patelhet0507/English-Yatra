package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ─────────────────────────────────────────────────────────────────────────────
// ENGLISH YATRA — COLOR SYSTEM (iOS grouped semantics, Android-safe twins)
// Grouped canvas + card surfaces, label/secondary/tertiary text ramp,
// separator hairlines, system tints with darkened text-safe variants in light mode.
// ─────────────────────────────────────────────────────────────────────────────

// Brand core — Deep Pine (primary voice, grounding presence)
val TealPrimary = Color(0xFF0066CC)          // Primary actions (iOS blue, text-safe twin of #007AFF)
val TealPrimaryBright = Color(0xFF007AFF)    // Illuminated / pressed blue
val TealPrimaryDark = Color(0xFF003366)      // Deep navy anchor (hero surfaces)
val TealContainer = Color(0xFFDCEBFF)        // Blue wash (selected / tonal)
val OnTealContainer = Color(0xFF0A2E66)

// Secondary — Kiln Terracotta (human warmth, daily goal, streak)
val SaffronSecondary = Color(0xFFB45309)     // Warm orange accent (darkened iOS orange: white fill + orange text both pass)
val SaffronSecondaryDark = Color(0xFF8F4A00) // Deep orange (pressed)
val SaffronContainer = Color(0xFFFFE8CC)     // Orange wash
val OnSaffronContainer = Color(0xFF4A2A00)

// Tertiary — Dusty Fjord (audio, listening, reference depth)
val IndigoTertiary = Color(0xFF8E2FBF)
val IndigoContainer = Color(0xFFF3E8FF)
val OnIndigoContainer = Color(0xFF3B0764)

// Botanical Sage (progress, completed, calm learning signal)
val MutedSage = Color(0xFF5F8F6E)
val MutedSageSoft = Color(0xFFE6F4EA)

// Semantic / Gamification — harmonised, never neon
val HeartCoral = Color(0xFFC81E1E)           // Error / hearts red (text-safe twin of iOS red)
val HeartContainer = Color(0xFFFEE2E2)
val OnHeartContainer = Color(0xFF7F1D1D)
val GemCyan = Color(0xFF8E2FBF)              // Purple gems
val GemContainer = Color(0xFFF3E8FF)
val XpGold = Color(0xFFA16207)               // XP gold (yellow-700, readable as text)
val XpGoldContainer = Color(0xFFFEF9C3)
val OnXpGoldContainer = Color(0xFF422006)
val SuccessGreen = Color(0xFF147A2E)         // Success green (text-safe twin of iOS green)
val SuccessContainer = Color(0xFFDCFCE7)
val OnSuccessContainer = Color(0xFF052E16)
val WarningAmber = Color(0xFFB45309)
val WarningContainerLight = Color(0xFFFFE8CC)
val OnWarningContainerLight = Color(0xFF4A2A00)
val InfoBlue = Color(0xFF0066CC)
val InfoContainerLight = Color(0xFFDCEBFF)
val OnInfoContainerLight = Color(0xFF0A2E66)

// Light neutrals — warm parchment, chalk, linen
val CreamBackground = Color(0xFFF2F2F7)      // iOS grouped canvas
val CreamMuted = Color(0xFFE9E9F0)           // Inset wells / sunken surfaces
val SurfaceWhite = Color(0xFFFFFFFF)         // Grouped card white
val CreamElevated = Color(0xFFFFFFFF)        // Elevated card / dialog
val SurfaceVariantLight = Color(0xFFE5E5EA)  // Tracks, segmented wells, fills
val OutlineLight = Color(0xFFC6C6CC)         // Separator hairline
val OutlineStrongLight = Color(0xFFAEAEB2)   // Emphasised border
val OnSurfaceLight = Color(0xFF1C1C1E)       // Label
val OnSurfaceVariantLight = Color(0xFF48484A) // Secondary label (solid)
val OnSurfaceMutedLight = Color(0xFF636366)  // Tertiary label, text-safe (≥4.5:1 on grouped bg)
val PaperSpotLight = Color(0xFFFF9500)       // Orange texture detail

// Dark neutrals — warm graphite, moss, charcoal layers
val MidnightBackground = Color(0xFF000000)   // iOS grouped canvas (dark)
val MidnightMuted = Color(0xFF242426)        // Nested wells
val MidnightSurface = Color(0xFF1C1C1E)      // Grouped card surface
val MidnightElevated = Color(0xFF2C2C2E)     // Elevated surface / sheet
val MidnightSurfaceVariant = Color(0xFF3A3A3C) // Tracks, segmented wells, fills
val OutlineDark = Color(0xFF38383A)          // Separator divider
val OutlineStrongDark = Color(0xFF545456)    // Emphasised border
val OnSurfaceDark = Color(0xFFF2F2F7)        // Label
val OnSurfaceVariantDark = Color(0xFFAEAEB2) // Secondary label
val OnSurfaceMutedDark = Color(0xFF98989F)   // Tertiary label, text-safe on grouped cards

// Dark accents — moss sage & champagne
val TealDarkPrimary = Color(0xFF0A84FF)      // iOS blue (dark)
val TealDarkContainer = Color(0xFF0A2A5E)
val OnTealDarkContainer = Color(0xFFDCEBFF)
val SaffronDarkSecondary = Color(0xFFFF9F0A) // iOS orange (dark)
val SaffronDarkContainer = Color(0xFF3D2A03)
val OnSaffronDarkContainer = Color(0xFFFFD9A3)
val IndigoDarkTertiary = Color(0xFFBF5AF2)
val IndigoDarkContainer = Color(0xFF2A0A3D)
val OnIndigoDarkContainer = Color(0xFFEBCBFF)
val SuccessContainerDark = Color(0xFF052E16)
val OnSuccessContainerDark = Color(0xFFA7F3D0)
val SuccessGreenDark = Color(0xFF30D158)
val HeartCoralDark = Color(0xFFFF453A)
val HeartContainerDark = Color(0xFF3D0A08)
val OnHeartContainerDark = Color(0xFFFFC9C4)
val WarningContainerDark = Color(0xFF3D2A03)
val InfoContainerDark = Color(0xFF0A2A5E)

// Supporting legacy aliases (kept for source compatibility across screens)
val SoftSageMist = Color(0xFFDCEBFF)
val SoftLavender = Color(0xFFE9D5FF)
val SoftClay = Color(0xFFFFE8CC)
val PaperInkOnDark = Color(0xFFF2F2F7)
val PaperInkOnDarkMuted = Color(0xFFAEAEB2)
val ForestNight = Color(0xFF001B38)
