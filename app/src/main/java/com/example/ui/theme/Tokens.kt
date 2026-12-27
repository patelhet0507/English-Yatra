package com.example.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Architectural editorial spacing, restrained corner radii, flat hairline elevations,
 * and measured reading widths for English Yatra.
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
    val xs = 6.dp
    val chip = 8.dp
    val button = 10.dp
    val card = 12.dp
    val hero = 14.dp
    val dialog = 16.dp
}

object YatraStroke {
    val hairline = 1.dp
    val emphasis = 1.5.dp
    val selected = 1.5.dp
}

object YatraElevation {
    val flat = 0.dp
    val subtle = 0.dp
    val card = 0.dp
    val raised = 1.dp
    val modal = 6.dp
}

object YatraLayout {
    val maxNarrowWidth = 560.dp
    val maxContentWidth = 680.dp
    val maxWideWidth = 960.dp
    val minTouchTarget = 48.dp
    val buttonHeightCompact = 48.dp
    val buttonHeightPrimary = 50.dp
    val buttonHeightHero = 52.dp
}
