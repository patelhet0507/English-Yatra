package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraElevation
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraMotionTokens
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke
import kotlinx.coroutines.delay

/**
 * Centralized motion tokens for English Yatra.
 * Uses GPU-friendly transform/opacity animations and honors system reduced-motion preferences.
 */
object YatraMotion {
    const val DurationFast = 150
    const val DurationStandard = 220
    const val DurationEmphasis = 320

    val SnappySpring = spring<Float>(
        dampingRatio = 0.90f,
        stiffness = Spring.StiffnessMedium
    )
    val GentleSpring = spring<Float>(
        dampingRatio = 0.95f,
        stiffness = Spring.StiffnessMediumLow
    )
    val BouncySpring = spring<Float>(
        dampingRatio = 0.85f,
        stiffness = Spring.StiffnessMedium
    )
    val StandardEase = FastOutSlowInEasing
}

@Composable
fun rememberPrefersReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }
}

/**
 * Layered canvas for every screen: a barely-there vertical wash from the
 * grouped background down to the sunken tone, so content sits in a field
 * with depth instead of on flat paint. Opt-in route art (YatraRouteBackdrop)
 * layers on top of this per screen.
 */
@Composable
fun YatraAtmosphericBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val backdropBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.background,
            YatraColors.surfaceSunken
        )
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backdropBrush),
        content = content
    )
}

/**
 * Applies a subtle spring press-scale using graphicsLayer without interfering with ripples or clicks.
 */
fun Modifier.tactilePressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.97f,
    enabled: Boolean = true
): Modifier = composed {
    val reducedMotion = rememberPrefersReducedMotion()
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (!enabled || reducedMotion) 1f else if (isPressed) pressedScale else 1f,
        animationSpec = YatraMotion.SnappySpring,
        label = "tactile_scale"
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Lightweight GPU-accelerated shimmer sweep for skeleton placeholders and active AI states.
 */
fun Modifier.shimmerPlaceholder(
    enabled: Boolean = true,
    sharedTransition: androidx.compose.animation.core.InfiniteTransition? = null
): Modifier = composed {
    val reducedMotion = rememberPrefersReducedMotion()
    val baseColor = MaterialTheme.colorScheme.surfaceVariant
    val highlightColor = MaterialTheme.colorScheme.surface
    if (!enabled || reducedMotion) {
        background(baseColor.copy(alpha = 0.72f))
    } else {
        // One shared clock per skeleton container when provided — a dozen
        // independent infinite transitions otherwise (battery/composition).
        val transition = sharedTransition ?: rememberInfiniteTransition(label = "yatra_shimmer")
        val offsetX by transition.animateFloat(
            initialValue = -400f,
            targetValue = 1200f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1250, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shimmer_x"
        )
        background(
            brush = Brush.linearGradient(
                colors = listOf(
                    baseColor.copy(alpha = 0.72f),
                    highlightColor.copy(alpha = 0.95f),
                    baseColor.copy(alpha = 0.72f)
                ),
                start = Offset(offsetX, 0f),
                end = Offset(offsetX + 360f, 180f)
            )
        )
    }
}

/**
 * Smooth vertical reveal with subtle stagger for primary feed sections.
 */
@Composable
fun StaggeredEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val reducedMotion = rememberPrefersReducedMotion()
    var visible by remember { mutableStateOf(reducedMotion) }
    LaunchedEffect(reducedMotion) {
        if (!visible) {
            delay(index.coerceAtMost(YatraMotionTokens.MaxStaggerIndex) * YatraMotionTokens.StaggerStepMs)
            visible = true
        }
    }
    if (reducedMotion) {
        Box(modifier = modifier) { content() }
    } else {
        AnimatedVisibility(
            visible = visible,
            modifier = modifier,
            enter = fadeIn(animationSpec = tween(YatraMotion.DurationStandard, easing = YatraMotion.StandardEase)) +
                slideInVertically(
                    animationSpec = tween(YatraMotion.DurationStandard, easing = YatraMotion.StandardEase)
                ) { it / 14 }
        ) {
            content()
        }
    }
}

/**
 * Unified bordered card surface replacing plain gray Material2/M3 default cards across the app.
 */
@Composable
fun YatraCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(YatraRadius.card),
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = YatraColors.hairlineBorder,
    borderWidth: Dp = YatraStroke.hairline,
    shadowElevation: Dp = YatraElevation.card,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            interactionSource = interactionSource,
            shape = shape,
            color = containerColor,
            border = BorderStroke(borderWidth, borderColor),
            shadowElevation = shadowElevation,
            modifier = modifier.tactilePressScale(interactionSource, enabled = enabled)
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    } else {
        Surface(
            shape = shape,
            color = containerColor,
            border = BorderStroke(borderWidth, borderColor),
            shadowElevation = shadowElevation,
            modifier = modifier
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

/**
 * Cohesive top bar matching the serene Cream/Midnight canvas with a 48dp tactile back button.
 */
@Composable
fun YatraTopBar(
    title: String,
    subtitleGu: String? = null,
    onBack: (() -> Unit)? = null,
    backTestTag: String? = null,
    leadingIcon: ImageVector? = null,
    trailingContent: @Composable RowScope.() -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (onBack != null) {
                val backInteraction = remember { MutableInteractionSource() }
                Surface(
                    onClick = onBack,
                    interactionSource = backInteraction,
                    shape = RoundedCornerShape(YatraRadius.chip),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                    shadowElevation = 0.dp,
                    modifier = (if (backTestTag != null) Modifier.testTag(backTestTag) else Modifier)
                        .size(YatraLayout.minTouchTarget)
                        .tactilePressScale(backInteraction, pressedScale = 0.94f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            } else if (leadingIcon != null) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(YatraRadius.chip))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = title,
                    fontFamily = EditorialSerif,
                    fontWeight = FontWeight.Normal,
                    fontSize = 24.sp,
                    lineHeight = 28.sp,
                    letterSpacing = (-0.2).sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitleGu.isNullOrBlank()) {
                    GujaratiText(
                        text = subtitleGu,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                content = trailingContent
            )
        }
        HorizontalDivider(color = YatraColors.hairlineBorder.copy(alpha = 0.8f))
    }
}

/**
 * Smooth animated linear progress bar with pill corners.
 */
@Composable
fun AnimatedProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 5.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = if (reducedMotion) tween(0) else tween(YatraMotion.DurationEmphasis, easing = YatraMotion.StandardEase),
        label = "animated_progress"
    )
    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(trackColor)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(animatedProgress, 0f..1f)
            }
    ) {
        if (animatedProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(height)
                    .clip(RoundedCornerShape(50))
                    .background(color)
            )
        }
    }
}

/**
 * Art-directed empty state placeholder with layered ambient ring and optional primary action.
 */
@Composable
fun YatraEmptyState(
    icon: ImageVector,
    title: String,
    subtitleGu: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 30.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Engraved emblem medallion: tonal disc, hairline ring and diamond accents
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(74.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(YatraColors.mutedSurface),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(9.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(MaterialTheme.colorScheme.secondary)
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = title,
            fontFamily = EditorialSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 22.sp,
            lineHeight = 27.sp,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        GujaratiText(
            text = subtitleGu,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(6.dp))
            YatraSecondaryButton(
                text = actionLabel,
                onClick = onAction
            )
        }
    }
}

/**
 * Linear/Headspace-style skeleton preview shown during initial profile/cloud hydration.
 */
@Composable
fun DashboardSkeletonLoading(
    message: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 20.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Brand strip skeleton
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AppLogoBadge(size = 44.dp, cornerRadius = 14.dp, mood = StreakLogoMood.CALM)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "English Yatra",
                            fontFamily = EditorialSerif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 23.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = message,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.size(44.dp).clip(CircleShape).shimmerPlaceholder())
                    Box(modifier = Modifier.size(44.dp).clip(CircleShape).shimmerPlaceholder())
                }
            }

            // Stat strip skeleton
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                repeat(4) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(78.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .shimmerPlaceholder()
                    )
                }
            }

            // Hero lesson card skeleton
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(178.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .shimmerPlaceholder()
            )

            // Studio cards skeleton
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.width(152.dp).height(124.dp).clip(RoundedCornerShape(22.dp)).shimmerPlaceholder())
                Box(modifier = Modifier.width(152.dp).height(124.dp).clip(RoundedCornerShape(22.dp)).shimmerPlaceholder())
                Box(modifier = Modifier.weight(1f).height(124.dp).clip(RoundedCornerShape(22.dp)).shimmerPlaceholder())
            }

            // Word card skeleton
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .shimmerPlaceholder()
            )
        }
    }
}

/**
 * Generic content-shaped skeleton block. All blocks on a screen share the
 * shimmer via [Modifier.shimmerPlaceholder]; the whole skeleton is hidden
 * from TalkBack (decorative), so announce loading separately with a live
 * message in the screen if needed. Reduced motion renders static blocks.
 */
@Composable
fun YatraSkeletonBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(YatraRadius.card),
    sharedTransition: androidx.compose.animation.core.InfiniteTransition? = null
) {
    Box(
        modifier = modifier
            .clip(shape)
            .shimmerPlaceholder(sharedTransition = sharedTransition)
            .clearAndSetSemantics { }
    )
}

/** Vertical list of dictionary-slip / ledger-row shaped skeleton cards for first loads. */
@Composable
fun YatraListSkeleton(
    modifier: Modifier = Modifier,
    rows: Int = 5,
    rowHeight: Dp = 84.dp
) {
    val shimmerTransition = androidx.compose.animation.core.rememberInfiniteTransition(label = "yatra_list_shimmer")
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics { },
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(rows.coerceIn(1, 10)) {
            YatraSkeletonBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(rowHeight),
                sharedTransition = shimmerTransition
            )
        }
    }
}

/** Hero + supporting-cards skeleton for detail screens (lesson, story, vocab detail). */
@Composable
fun YatraCardSkeleton(
    modifier: Modifier = Modifier
) {
    val shimmerTransition = androidx.compose.animation.core.rememberInfiniteTransition(label = "yatra_card_shimmer")
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics { },
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        YatraSkeletonBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(168.dp),
            shape = RoundedCornerShape(YatraRadius.hero),
            sharedTransition = shimmerTransition
        )
        YatraSkeletonBox(
            modifier = Modifier
                .fillMaxWidth(0.72f)
                .height(20.dp),
            shape = RoundedCornerShape(YatraRadius.stamp),
            sharedTransition = shimmerTransition
        )
        YatraSkeletonBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp),
            sharedTransition = shimmerTransition
        )
        YatraSkeletonBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(YatraLayout.buttonHeightPrimary),
            shape = RoundedCornerShape(YatraRadius.button),
            sharedTransition = shimmerTransition
        )
    }
}

/**
 * Centered in-progress indicator with an optional Gujarati/English message.
 * Use for work at the point of need (refresh, generating, submitting);
 * for first-load screens prefer the content-shaped skeletons above.
 * Inline button spinners should stay inline (see YatraPrimaryButton loading).
 */
@Composable
fun YatraLoadingIndicator(
    modifier: Modifier = Modifier,
    message: String? = null,
    messageGu: String? = null,
    color: Color = MaterialTheme.colorScheme.primary
) {
    val reducedMotion = rememberPrefersReducedMotion()
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (reducedMotion) {
            // Static ring: no perpetual spin under reduced motion,
            // but keep an accessible loading announcement.
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .border(3.dp, color, CircleShape)
                    .semantics { contentDescription = "Loading" }
            )
        } else {
            CircularProgressIndicator(
                modifier = Modifier.size(36.dp),
                color = color,
                strokeWidth = 3.dp
            )
        }
        if (!message.isNullOrBlank()) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        if (!messageGu.isNullOrBlank()) {
            GujaratiText(
                text = messageGu,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        if (reducedMotion) {
            // Reduced motion: the static ring above is sufficient; no extra pulse.
        }
    }
}

/**
 * Static layered journey backdrop: soft sage/clay discs and a dashed
 * terracotta route with waypoint dots, drawn once (no per-frame work).
 * Colors are resolved in composable context BEFORE the Canvas lambda —
 * the DrawScope (non-composable) only captures plain [Color] values.
 * Place as the first child behind scrollable content.
 */
@Composable
fun YatraRouteBackdrop(
    modifier: Modifier = Modifier
) {
    val sageWash = YatraColors.sageWash
    val clayWash = YatraColors.clayWash
    val routeColor = MaterialTheme.colorScheme.secondary
    val waypointColor = MaterialTheme.colorScheme.primary
    val hairline = YatraColors.hairlineBorder
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Soft tonal discs (depth without gradients-as-decoration)
        drawCircle(
            color = sageWash.copy(alpha = 0.55f),
            radius = w.coerceAtMost(h) * 0.42f,
            center = Offset(w * 0.94f, -h * 0.05f)
        )
        drawCircle(
            color = clayWash.copy(alpha = 0.45f),
            radius = w.coerceAtMost(h) * 0.30f,
            center = Offset(-w * 0.06f, h * 0.98f)
        )
        drawCircle(
            color = hairline.copy(alpha = 0.5f),
            radius = w.coerceAtMost(h) * 0.16f,
            center = Offset(w * 0.78f, h * 0.52f)
        )
        // Ambient glow behind the route's destination (radial falloff, drawn once)
        drawCircle(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to routeColor.copy(alpha = 0.18f),
                    0.42f to routeColor.copy(alpha = 0.10f),
                    1.0f to Color.Transparent
                ),
                center = Offset(w * 0.86f, h * 0.14f),
                radius = w.coerceAtMost(h) * 0.55f
            ),
            center = Offset(w * 0.86f, h * 0.14f),
            radius = w.coerceAtMost(h) * 0.55f
        )
        // Dashed journey route rising from lower-left to upper-right
        val route = Path().apply {
            moveTo(w * 0.08f, h * 0.92f)
            cubicTo(
                w * 0.30f, h * 0.62f,
                w * 0.48f, h * 0.78f,
                w * 0.62f, h * 0.46f
            )
            cubicTo(
                w * 0.72f, h * 0.24f,
                w * 0.84f, h * 0.30f,
                w * 0.94f, h * 0.12f
            )
        }
        drawPath(
            path = route,
            color = routeColor.copy(alpha = 0.32f),
            style = Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f))
            )
        )
        // Waypoint stops along the route
        listOf(
            Offset(w * 0.08f, h * 0.92f),
            Offset(w * 0.62f, h * 0.46f),
            Offset(w * 0.94f, h * 0.12f)
        ).forEachIndexed { index, point ->
            drawCircle(
                color = if (index == 2) routeColor.copy(alpha = 0.5f) else waypointColor.copy(alpha = 0.4f),
                radius = if (index == 2) 6.dp.toPx() else 4.5.dp.toPx(),
                center = point
            )
        }
    }
}

/**
 * Restrained vertical hero gradient (deep pine → primary in light;
 * raised moss → elevated in dark so on-hero text stays legible).
 * Resolved in composable context; safe to use behind content.
 */
@Composable
fun yatraHeroGradientBrush(): Brush {
    val colors = if (YatraColors.isDark) {
        listOf(YatraColors.heroSurface, YatraColors.elevatedSurface)
    } else {
        listOf(YatraColors.heroSurface, MaterialTheme.colorScheme.primary)
    }
    return Brush.verticalGradient(colors = colors)
}

/** Gradient-painted hero surface with a concentric paper corner. */
@Composable
fun YatraGradientSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(YatraRadius.hero),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(yatraHeroGradientBrush()),
        content = content
    )
}

/**
 * Self-drawing checkmark: the stroke draws itself in with a short ease when
 * composed (selection, success, completion). Reduced motion renders the
 * finished check instantly. Pure Canvas — no asset, no icon font needed.
 */
@Composable
fun YatraAnimatedCheck(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    strokeWidth: Dp = 2.5.dp
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val progress = remember { Animatable(if (reducedMotion) 1f else 0f) }
    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            progress.snapTo(1f)
        } else {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        }
    }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val checkPath = Path().apply {
            moveTo(w * 0.16f, h * 0.54f)
            lineTo(w * 0.42f, h * 0.78f)
            lineTo(w * 0.86f, h * 0.26f)
        }
        val measure = PathMeasure().apply { setPath(checkPath, false) }
        val drawn = Path()
        measure.getSegment(0f, measure.length * progress.value, drawn, true)
        drawPath(
            path = drawn,
            color = color,
            style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
        )
    }
}

/**
 * Illustrated empty state led by the guide mascot: for search-no-results,
 * empty libraries and first-run lists. One clear recovery action only.
 */
@Composable
fun YatraIllustratedEmptyState(
    title: String,
    subtitleGu: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 28.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        YatraGuideMascot(size = 88.dp)
        Text(
            text = title,
            fontFamily = EditorialSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            lineHeight = 27.sp,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        GujaratiText(
            text = subtitleGu,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(6.dp))
            YatraSecondaryButton(
                text = actionLabel,
                onClick = onAction
            )
        }
    }
}

/**
 * Animated error shake helper for quiz feedback.
 */
@Composable
fun rememberShakeOffset(triggerCount: Int): Float {
    val reducedMotion = rememberPrefersReducedMotion()
    val offset = remember { Animatable(0f) }
    LaunchedEffect(triggerCount, reducedMotion) {
        if (triggerCount > 0 && !reducedMotion) {
            offset.snapTo(0f)
            offset.animateTo(12f, tween(45))
            offset.animateTo(-10f, tween(50))
            offset.animateTo(8f, tween(45))
            offset.animateTo(-5f, tween(45))
            offset.animateTo(0f, tween(40))
        }
    }
    return offset.value
}
