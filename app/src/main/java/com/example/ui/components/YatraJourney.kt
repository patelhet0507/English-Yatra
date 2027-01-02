package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * Segmented journey progress: the current step is a taller secondary-color
 * segment, completed steps are primary, upcoming steps are surfaceVariant.
 * The whole row exposes one progress-bar semantic ("Step X of Y").
 * Reduced motion renders segment changes instantly.
 */
@Composable
fun YatraJourneyProgress(
    step: Int,
    totalSteps: Int,
    modifier: Modifier = Modifier
) {
    if (totalSteps <= 0) return

    val reducedMotion = rememberPrefersReducedMotion()
    val fraction = ((step + 1).toFloat() / totalSteps.toFloat()).coerceIn(0f, 1f)

    Row(
        modifier = modifier.semantics {
            progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f)
            contentDescription = "Step ${step + 1} of $totalSteps"
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        repeat(totalSteps) { index ->
            val current = index == step
            val completed = index < step
            val color by animateColorAsState(
                targetValue = when {
                    current -> MaterialTheme.colorScheme.secondary
                    completed -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.surfaceVariant
                },
                animationSpec = if (reducedMotion) tween(0) else tween(YatraMotion.DurationStandard),
                label = "yatra_journey_segment"
            )
            val segmentHeight by animateDpAsState(
                targetValue = if (current) 6.dp else 4.dp,
                animationSpec = if (reducedMotion) {
                    tween(0)
                } else {
                    tween(YatraMotion.DurationStandard, easing = YatraMotion.StandardEase)
                },
                label = "yatra_journey_segment_height"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(segmentHeight)
                    .clip(RoundedCornerShape(50))
                    .background(color)
            )
        }
    }
}

/**
 * Content that animates directionally between [targetState] values.
 * [directionOf] classifies a transition: positive = forward, negative =
 * backward, zero = neutral (fade only). The default treats any change as
 * forward. Reduced motion crossfades instantly.
 */
@Composable
fun <T> YatraDirectionalContent(
    targetState: T,
    modifier: Modifier = Modifier,
    directionOf: (T, T) -> Int = { target, initial -> if (target == initial) 0 else 1 },
    content: @Composable (T) -> Unit
) {
    val reducedMotion = rememberPrefersReducedMotion()

    AnimatedContent(
        targetState = targetState,
        modifier = modifier,
        transitionSpec = {
            if (reducedMotion) {
                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
            } else {
                // this.targetState/this.initialState: the AnimatedContentTransitionScope
                // receiver, disambiguated from the outer targetState parameter.
                when (directionOf(this.targetState, this.initialState)) {
                    else -> if (directionOf(this.targetState, this.initialState) > 0) {
                        (fadeIn(tween(YatraMotion.DurationStandard)) +
                            slideInHorizontally(
                                tween(YatraMotion.DurationStandard, easing = YatraMotion.StandardEase)
                            ) { it / 10 }) togetherWith
                            (fadeOut(tween(YatraMotion.DurationFast)) +
                                slideOutHorizontally(tween(YatraMotion.DurationFast)) { -it / 14 })
                    } else if (directionOf(this.targetState, this.initialState) < 0) {
                        (fadeIn(tween(YatraMotion.DurationStandard)) +
                            slideInHorizontally(
                                tween(YatraMotion.DurationStandard, easing = YatraMotion.StandardEase)
                            ) { -it / 10 }) togetherWith
                            (fadeOut(tween(YatraMotion.DurationFast)) +
                                slideOutHorizontally(tween(YatraMotion.DurationFast)) { it / 14 })
                    } else {
                        fadeIn(tween(YatraMotion.DurationStandard)) togetherWith
                            fadeOut(tween(YatraMotion.DurationFast))
                    }
                }
            }
        },
        label = "yatra_directional_content"
    ) { state ->
        content(state)
    }
}
