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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraElevation
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke
import kotlinx.coroutines.delay

/**
 * Centralized motion tokens for English Yatra.
 * Uses GPU-friendly transform/opacity animations and honors system reduced-motion preferences.
 */
object YatraMotion {
    const val DurationFast = 180
    const val DurationStandard = 280
    const val DurationEmphasis = 420

    val SnappySpring = spring<Float>(
        dampingRatio = 0.74f,
        stiffness = Spring.StiffnessMediumLow
    )
    val GentleSpring = spring<Float>(
        dampingRatio = 0.86f,
        stiffness = Spring.StiffnessLow
    )
    val BouncySpring = spring<Float>(
        dampingRatio = 0.56f,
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
 * Whisper-soft ambient organic canvas adding editorial warmth and depth behind screens
 * without competing with foreground typography or cards.
 */
@Composable
fun YatraAtmosphericBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val auraPrimary = YatraColors.auraPrimary
    val auraSecondary = YatraColors.auraSecondary
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(auraPrimary, Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 0.08f),
                    radius = size.maxDimension * 0.52f
                ),
                radius = size.maxDimension * 0.52f,
                center = Offset(size.width * 0.92f, size.height * 0.08f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(auraSecondary, Color.Transparent),
                    center = Offset(size.width * 0.08f, size.height * 0.82f),
                    radius = size.maxDimension * 0.48f
                ),
                radius = size.maxDimension * 0.48f,
                center = Offset(size.width * 0.08f, size.height * 0.82f)
            )
        }
        content()
    }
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
    enabled: Boolean = true
): Modifier = composed {
    val reducedMotion = rememberPrefersReducedMotion()
    val baseColor = MaterialTheme.colorScheme.surfaceVariant
    val highlightColor = MaterialTheme.colorScheme.surface
    if (!enabled || reducedMotion) {
        background(baseColor.copy(alpha = 0.72f))
    } else {
        val transition = rememberInfiniteTransition(label = "yatra_shimmer")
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
            delay((index.coerceAtMost(5) * 42L))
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
                    animationSpec = tween(YatraMotion.DurationEmphasis, easing = YatraMotion.StandardEase),
                    initialOffsetY = { (it * 0.14f).toInt().coerceAtMost(36) }
                )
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
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.94f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (onBack != null) {
                val backInteraction = remember { MutableInteractionSource() }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                    shadowElevation = YatraElevation.subtle,
                    modifier = Modifier
                        .size(48.dp)
                        .tactilePressScale(backInteraction, pressedScale = 0.92f)
                ) {
                    IconButton(
                        onClick = onBack,
                        interactionSource = backInteraction,
                        modifier = if (backTestTag != null) Modifier.testTag(backTestTag) else Modifier
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            } else if (leadingIcon != null) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = FredokaDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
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
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                content = trailingContent
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
    }
}

/**
 * Smooth animated linear progress bar with pill corners.
 */
@Composable
fun AnimatedProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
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
    YatraCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(28.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                }
            }
            Text(
                text = title,
                fontFamily = FredokaDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            GujaratiText(
                text = subtitleGu,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(4.dp))
                YatraSecondaryButton(
                    text = actionLabel,
                    onClick = onAction
                )
            }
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
                    AppLogoBadge(size = 46.dp, cornerRadius = 15.dp, mood = StreakLogoMood.CALM)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "English Yatra",
                            fontFamily = FredokaDisplay,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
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
