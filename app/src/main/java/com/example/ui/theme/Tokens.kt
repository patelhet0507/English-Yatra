package com.example.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Cohesive 4dp/8dp design system tokens for English Yatra.
 * Governs spacing, corner radii, hairline strokes, elevations, and adaptive container widths.
 */
object YatraSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
}

object YatraRadius {
    val xs = 10.dp
    val chip = 12.dp
    val button = 16.dp
    val card = 22.dp
    val hero = 28.dp
    val dialog = 28.dp
}

object YatraStroke {
    val hairline = 1.dp
    val emphasis = 1.5.dp
    val selected = 2.dp
}

object YatraElevation {
    val flat = 0.dp
    val subtle = 1.dp
    val card = 2.dp
    val raised = 4.dp
    val modal = 14.dp
}

object YatraLayout {
    val maxNarrowWidth = 560.dp
    val maxContentWidth = 720.dp
    val maxWideWidth = 1020.dp
    val minTouchTarget = 48.dp
    val buttonHeightCompact = 48.dp
    val buttonHeightPrimary = 52.dp
    val buttonHeightHero = 56.dp
}
