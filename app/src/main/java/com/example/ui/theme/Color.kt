package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ─────────────────────────────────────────────────────────────────────────────
// ENGLISH YATRA — "ALMANAC" COLOR SYSTEM
// An editorial field-journal identity: warm parchment & pine ink by daylight,
// moss graphite & champagne by lamplight. Every surface, action, text tone,
// border and learning signal is defined here once and consumed semantically.
// ─────────────────────────────────────────────────────────────────────────────

// Brand core — Deep Pine (primary voice, grounding presence)
val TealPrimary = Color(0xFF18453A)          // Primary brand & primary actions
val TealPrimaryBright = Color(0xFF235C4D)    // Pressed / illuminated forest
val TealPrimaryDark = Color(0xFF0F2F27)      // Canopy anchor (hero surfaces)
val TealContainer = Color(0xFFDCEAE2)        // Sage mist wash (selected / tonal)
val OnTealContainer = Color(0xFF123329)

// Secondary — Kiln Terracotta (human warmth, daily goal, streak)
val SaffronSecondary = Color(0xFF9E4F30)     // Primary warm accent — darkened so small terracotta text passes 4.5:1 on parchment
val SaffronSecondaryDark = Color(0xFF8F4429) // Deep kiln terracotta
val SaffronContainer = Color(0xFFF5E3D8)     // Soft clay wash
val OnSaffronContainer = Color(0xFF4A1E0F)

// Tertiary — Dusty Fjord (audio, listening, reference depth)
val IndigoTertiary = Color(0xFF3B6570)
val IndigoContainer = Color(0xFFE0ECEE)
val OnIndigoContainer = Color(0xFF143037)

// Botanical Sage (progress, completed, calm learning signal)
val MutedSage = Color(0xFF557565)
val MutedSageSoft = Color(0xFFE9F0EA)

// Semantic / Gamification — harmonised, never neon
val HeartCoral = Color(0xFFA63F3B)           // Muted brick error / hearts
val HeartContainer = Color(0xFFF7E2E0)
val OnHeartContainer = Color(0xFF581B19)
val GemCyan = Color(0xFF3B6570)              // Dusty fjord gems
val GemContainer = Color(0xFFE0ECEE)
val XpGold = Color(0xFFA2772E)               // Aged honey-brass
val XpGoldContainer = Color(0xFFF4EAD2)
val OnXpGoldContainer = Color(0xFF432F0B)
val SuccessGreen = Color(0xFF2C6A4D)         // Calm botanical success
val SuccessContainer = Color(0xFFDDEBE2)
val OnSuccessContainer = Color(0xFF103827)
val WarningAmber = Color(0xFF9C752F)
val WarningContainerLight = Color(0xFFF4EAD4)
val OnWarningContainerLight = Color(0xFF432F0B)
val InfoBlue = Color(0xFF3B6570)
val InfoContainerLight = Color(0xFFE0ECEE)
val OnInfoContainerLight = Color(0xFF143037)

// Light neutrals — warm parchment, chalk, linen
val CreamBackground = Color(0xFFF6F1E6)      // Main parchment canvas
val CreamMuted = Color(0xFFEEE7D7)           // Tonal pool / inset surfaces
val SurfaceWhite = Color(0xFFFFFCF5)         // Paper card / sheet
val CreamElevated = Color(0xFFFFFEFA)        // Elevated card / dialog
val SurfaceVariantLight = Color(0xFFE9E1D0)  // Tracks, fills, quiet chips
val OutlineLight = Color(0xFFDDD4C1)         // Linen hairline border
val OutlineStrongLight = Color(0xFFC3B79F)   // Emphasised border
val OnSurfaceLight = Color(0xFF1E2722)       // Warm pine-charcoal ink
val OnSurfaceVariantLight = Color(0xFF626C64) // Stone secondary text
val OnSurfaceMutedLight = Color(0xFF5F6D62)     // ≥4.5:1 on parchment for captions/hints (was #8A9188, decoration-only)
val PaperSpotLight = Color(0xFF9C7A4A)       // Subtle aged-gold texture detail

// Dark neutrals — warm graphite, moss, charcoal layers
val MidnightBackground = Color(0xFF101411)   // Deep graphite-pine canvas
val MidnightMuted = Color(0xFF171D18)        // Layered graphite
val MidnightSurface = Color(0xFF171C18)      // Card surface
val MidnightElevated = Color(0xFF1E2520)     // Elevated surface / sheet
val MidnightSurfaceVariant = Color(0xFF262E28) // Tracks, fills, chips
val OutlineDark = Color(0xFF323B34)          // Refined hairline divider
val OutlineStrongDark = Color(0xFF46534A)    // Emphasised border
val OnSurfaceDark = Color(0xFFF0EDE2)        // Warm bone primary text
val OnSurfaceVariantDark = Color(0xFFA9B3A8) // Sage-stone secondary text
val OnSurfaceMutedDark = Color(0xFF98A69A)     // Readable muted text on elevated dark surfaces (was #7D887F)

// Dark accents — moss sage & champagne
val TealDarkPrimary = Color(0xFFA6C8A9)      // Muted sage primary accent
val TealDarkContainer = Color(0xFF1D3329)
val OnTealDarkContainer = Color(0xFFCEE4D0)
val SaffronDarkSecondary = Color(0xFFD9B77C) // Champagne / lamplit brass
val SaffronDarkContainer = Color(0xFF362E1E)
val OnSaffronDarkContainer = Color(0xFFF0E3C8)
val IndigoDarkTertiary = Color(0xFF8FB8C1)
val IndigoDarkContainer = Color(0xFF1B3036)
val OnIndigoDarkContainer = Color(0xFFCEE6EB)
val SuccessContainerDark = Color(0xFF1A3327)
val OnSuccessContainerDark = Color(0xFFC9E7D3)
val SuccessGreenDark = Color(0xFF86BD9B)
val HeartCoralDark = Color(0xFFE09A94)
val HeartContainerDark = Color(0xFF3E1F1D)
val OnHeartContainerDark = Color(0xFFF7D7D4)
val WarningContainerDark = Color(0xFF362E1E)
val InfoContainerDark = Color(0xFF1B3036)

// Supporting legacy aliases (kept for source compatibility across screens)
val SoftSageMist = Color(0xFFA6C8A9)
val SoftLavender = Color(0xFF8C829E)
val SoftClay = Color(0xFFC7826D)
val PaperInkOnDark = Color(0xFFF0EDE2)
val PaperInkOnDarkMuted = Color(0xFFA9B3A8)
val ForestNight = Color(0xFF0F2F27)
