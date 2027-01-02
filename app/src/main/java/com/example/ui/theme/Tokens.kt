package com.example.ui.theme

import androidx.compose.ui.unit.dp

/**
 * "Almanac" layout language: an 4pt editorial spacing rhythm, composed radii
 * (softened paper corners, never bubble-round), hairline borders and purposeful depth.
 */
object YatraSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
    val section = 28.dp
}

object YatraRadius {
    val xs = 8.dp
    val stamp = 8.dp
    val chip = 12.dp
    val field = 12.dp
    val button = 14.dp
    val card = 16.dp
    val hero = 20.dp
    val dialog = 20.dp
    val sheet = 24.dp
}

object YatraStroke {
    val hairline = 1.dp
    val emphasis = 1.5.dp
    val selected = 2.dp
    val rule = 1.5.dp
}

object YatraElevation {
    val flat = 0.dp
    val subtle = 0.dp
    val card = 0.dp
    val raised = 2.dp
    val hero = 6.dp
    val modalSoft = 8.dp
    val modal = 12.dp
}

object YatraLayout {
    val maxNarrowWidth = 560.dp
    val maxContentWidth = 680.dp
    val maxWideWidth = 960.dp
    val screenHorizontal = 16.dp
    val minTouchTarget = 48.dp
    val buttonHeightCompact = 48.dp
    val buttonHeightPrimary = 52.dp
    val buttonHeightHero = 56.dp
    val chipHeight = 48.dp
    val segmentedHeight = 48.dp
    val fieldHeight = 52.dp
}

/** Signature content ratios used by editorial mastheads & heroes. */
object YatraMotionTokens {
    const val StaggerStepMs = 24L
    const val MaxStaggerIndex = 4
    const val HeroParallaxRange = 28f
}
