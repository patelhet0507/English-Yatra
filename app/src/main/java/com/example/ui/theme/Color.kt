package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ─────────────────────────────────────────────────────────────────────────────
// ENGLISH YATRA — COLOR SYSTEM
// Bold modern EdTech: cool off-white canvas & emerald primary by daylight,
// deep navy-slate & bright mint by lamplight. Every surface, action, text
// tone, border and learning signal is defined here once and consumed semantically.
// ─────────────────────────────────────────────────────────────────────────────

// Brand core — Deep Pine (primary voice, grounding presence)
val TealPrimary = Color(0xFF0B7C44)          // Primary brand & primary actions (vibrant emerald, white text ≥4.5:1)
val TealPrimaryBright = Color(0xFF12A35C)    // Pressed / illuminated emerald
val TealPrimaryDark = Color(0xFF064E2B)      // Deep emerald anchor (hero surfaces)
val TealContainer = Color(0xFFD9F2E3)        // Mint wash (selected / tonal)
val OnTealContainer = Color(0xFF05301B)

// Secondary — Kiln Terracotta (human warmth, daily goal, streak)
val SaffronSecondary = Color(0xFFB45309)     // Warm amber accent (amber-700: white fill + amber text both ≥4.5:1)
val SaffronSecondaryDark = Color(0xFF92400E) // Deep amber (pressed)
val SaffronContainer = Color(0xFFFEF3C7)     // Amber wash
val OnSaffronContainer = Color(0xFF451A03)

// Tertiary — Dusty Fjord (audio, listening, reference depth)
val IndigoTertiary = Color(0xFF2563EB)
val IndigoContainer = Color(0xFFDBEAFE)
val OnIndigoContainer = Color(0xFF1E3A8A)

// Botanical Sage (progress, completed, calm learning signal)
val MutedSage = Color(0xFF5F8F6E)
val MutedSageSoft = Color(0xFFE7F6EC)

// Semantic / Gamification — harmonised, never neon
val HeartCoral = Color(0xFFDC2626)           // Error / hearts red
val HeartContainer = Color(0xFFFEE2E2)
val OnHeartContainer = Color(0xFF7F1D1D)
val GemCyan = Color(0xFF0284C7)              // Sky gems
val GemContainer = Color(0xFFE0F2FE)
val XpGold = Color(0xFFA16207)               // XP gold (yellow-700, readable as text)
val XpGoldContainer = Color(0xFFFEF9C3)
val OnXpGoldContainer = Color(0xFF422006)
val SuccessGreen = Color(0xFF15803D)         // Botanical success
val SuccessContainer = Color(0xFFDCFCE7)
val OnSuccessContainer = Color(0xFF052E16)
val WarningAmber = Color(0xFFB45309)
val WarningContainerLight = Color(0xFFFEF3C7)
val OnWarningContainerLight = Color(0xFF451A03)
val InfoBlue = Color(0xFF2563EB)
val InfoContainerLight = Color(0xFFDBEAFE)
val OnInfoContainerLight = Color(0xFF1E3A8A)

// Light neutrals — warm parchment, chalk, linen
val CreamBackground = Color(0xFFF7F8FA)      // Cool off-white canvas
val CreamMuted = Color(0xFFEEF2F7)           // Tonal pool / inset surfaces
val SurfaceWhite = Color(0xFFFFFFFF)         // Card / sheet white
val CreamElevated = Color(0xFFFFFFFF)        // Elevated card / dialog
val SurfaceVariantLight = Color(0xFFE8EDF3)  // Tracks, fills, quiet chips
val OutlineLight = Color(0xFFD9E1EC)         // Slate hairline border
val OutlineStrongLight = Color(0xFFB0BFD4)   // Emphasised border
val OnSurfaceLight = Color(0xFF0F172A)       // Slate-900 ink
val OnSurfaceVariantLight = Color(0xFF475569) // Slate-600 secondary text
val OnSurfaceMutedLight = Color(0xFF64748B)  // Slate-500 captions (≥4.5:1 on canvas)
val PaperSpotLight = Color(0xFFD97706)       // Amber texture detail

// Dark neutrals — warm graphite, moss, charcoal layers
val MidnightBackground = Color(0xFF0B1120)   // Deep navy-slate canvas
val MidnightMuted = Color(0xFF141E33)        // Layered slate
val MidnightSurface = Color(0xFF111A2E)      // Card surface
val MidnightElevated = Color(0xFF1B2740)     // Elevated surface / sheet
val MidnightSurfaceVariant = Color(0xFF24344E) // Tracks, fills, chips
val OutlineDark = Color(0xFF2A3A57)          // Slate hairline divider
val OutlineStrongDark = Color(0xFF3E587E)    // Emphasised border
val OnSurfaceDark = Color(0xFFF1F5F9)        // Slate-100 primary text
val OnSurfaceVariantDark = Color(0xFFCBD5E1) // Slate-300 secondary text
val OnSurfaceMutedDark = Color(0xFF94A3B8)   // Slate-400 muted text

// Dark accents — moss sage & champagne
val TealDarkPrimary = Color(0xFF4ADE80)      // Bright mint primary accent (dark text on it)
val TealDarkContainer = Color(0xFF14532D)
val OnTealDarkContainer = Color(0xFFBBF7D0)
val SaffronDarkSecondary = Color(0xFFFBBF24) // Amber-400 secondary
val SaffronDarkContainer = Color(0xFF451A03)
val OnSaffronDarkContainer = Color(0xFFFDE68A)
val IndigoDarkTertiary = Color(0xFF93C5FD)
val IndigoDarkContainer = Color(0xFF172554)
val OnIndigoDarkContainer = Color(0xFFBFDBFE)
val SuccessContainerDark = Color(0xFF052E16)
val OnSuccessContainerDark = Color(0xFFBBF7D0)
val SuccessGreenDark = Color(0xFF22C55E)
val HeartCoralDark = Color(0xFFF87171)
val HeartContainerDark = Color(0xFF450A0A)
val OnHeartContainerDark = Color(0xFFFECACA)
val WarningContainerDark = Color(0xFF451A03)
val InfoContainerDark = Color(0xFF172554)

// Supporting legacy aliases (kept for source compatibility across screens)
val SoftSageMist = Color(0xFFBBF7D0)
val SoftLavender = Color(0xFFA5B4FC)
val SoftClay = Color(0xFFF59E0B)
val PaperInkOnDark = Color(0xFFF1F5F9)
val PaperInkOnDarkMuted = Color(0xFFCBD5E1)
val ForestNight = Color(0xFF064E2B)
