package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.core.DateUtils
import com.example.data.model.UserProfile
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.GujaratiFont
import com.example.ui.theme.TabularMetricStyle
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import java.util.Calendar

/**
 * Displays the user's Google account profile picture with a quiet solid matte frame ring.
 * Gracefully falls back to a calm serif monogram circle if no photo URL is available.
 */
@Composable
fun UserAvatar(
    photoUrl: String?,
    emoji: String = "🦚",
    frameId: String = "classic",
    size: Dp = 48.dp,
    modifier: Modifier = Modifier,
    contentDescription: String = "User profile picture",
    onClick: (() -> Unit)? = null
) {
    val authPhoto = remember { runCatching { Firebase.auth.currentUser?.photoUrl?.toString() }.getOrNull() }
    val resolvedUrl = photoUrl?.takeIf { it.isNotBlank() } ?: authPhoto?.takeIf { it.isNotBlank() }
    val context = LocalContext.current

    val ringColor = when (frameId) {
        "frame_peacock" -> MaterialTheme.colorScheme.primary
        "frame_gold" -> YatraColors.gold
        "frame_saffron" -> MaterialTheme.colorScheme.secondary
        "frame_star" -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.outline
    }
    val ringWidth = if (frameId == "classic") 1.5.dp else 2.dp

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(ringWidth, ringColor, CircleShape)
            .padding(2.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (resolvedUrl != null) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(resolvedUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    AvatarFallback(emoji, size)
                },
                error = {
                    AvatarFallback(emoji, size)
                }
            )
        } else {
            AvatarFallback(emoji, size)
        }
    }
}

@Composable
private fun AvatarFallback(emoji: String, size: Dp) {
    Text(
        text = emoji,
        fontSize = (size.value * 0.42f).sp
    )
}

enum class StreakLogoMood {
    CELEBRATING,
    HAPPY,
    CALM,
    WORRIED,
    URGENT
}

fun computeStreakLogoMood(profile: UserProfile): StreakLogoMood {
    val today = DateUtils.todayKey()
    val xpToday = if (profile.dailyXpDate == today) profile.dailyXpToday else 0L
    if (xpToday >= profile.dailyGoalXp.coerceAtLeast(1L)) return StreakLogoMood.CELEBRATING
    val safeToday = profile.lastActiveDate == today || xpToday > 0L
    if (safeToday) return StreakLogoMood.HAPPY
    if (profile.streakDays <= 0L) return StreakLogoMood.CALM
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour >= 21 -> StreakLogoMood.URGENT
        hour >= 17 -> StreakLogoMood.WORRIED
        else -> StreakLogoMood.CALM
    }
}

fun streakMoodBadgeText(mood: StreakLogoMood): String = when (mood) {
    StreakLogoMood.CELEBRATING -> "Daily goal complete"
    StreakLogoMood.HAPPY -> "Streak protected"
    StreakLogoMood.CALM -> "Ready to begin"
    StreakLogoMood.WORRIED -> "Practice this evening"
    StreakLogoMood.URGENT -> "Keep your streak alive"
}

fun streakMoodContentDescription(mood: StreakLogoMood, streakDays: Long): String = when (mood) {
    StreakLogoMood.CELEBRATING -> "English Yatra emblem — daily goal reached"
    StreakLogoMood.HAPPY -> "English Yatra emblem — $streakDays day streak is safe today"
    StreakLogoMood.CALM -> "English Yatra emblem — ready for today's practice"
    StreakLogoMood.WORRIED -> "English Yatra emblem — evening reminder for your $streakDays day streak"
    StreakLogoMood.URGENT -> "English Yatra emblem — urgent reminder for your $streakDays day streak"
}

/**
 * Timeless minimalist English Yatra emblem: an open linen journal with a single
 * winding terracotta path rising gracefully through the center.
 * Zero cartoon faces, zero blinking eyes, zero flashing borders.
 */
@Composable
fun AppLogoBadge(
    size: Dp = 44.dp,
    cornerRadius: Dp = 14.dp,
    mood: StreakLogoMood = StreakLogoMood.HAPPY,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val scheme = MaterialTheme.colorScheme
    val containerColor = when (mood) {
        StreakLogoMood.CELEBRATING -> YatraColors.heroSurface
        StreakLogoMood.HAPPY -> scheme.primary
        StreakLogoMood.CALM -> scheme.primary
        StreakLogoMood.WORRIED -> YatraColors.onHeroSurface
        StreakLogoMood.URGENT -> YatraColors.destructive
    }
    val pathAccent = when (mood) {
        StreakLogoMood.CELEBRATING -> YatraColors.heroAccent
        StreakLogoMood.URGENT -> YatraColors.destructive
        StreakLogoMood.WORRIED -> YatraColors.onHeroSurface
        else -> YatraColors.heroAccent
    }
    val pageColor = YatraColors.onHeroSurface

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(containerColor)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            if (w <= 0f || h <= 0f) return@Canvas

            // Left open page
            val leftPage = Path().apply {
                moveTo(w * 0.48f, h * 0.34f)
                quadraticTo(w * 0.34f, h * 0.28f, w * 0.20f, h * 0.34f)
                lineTo(w * 0.20f, h * 0.72f)
                quadraticTo(w * 0.34f, h * 0.66f, w * 0.48f, h * 0.72f)
                close()
            }
            drawPath(leftPage, color = pageColor)

            // Right open page (slightly warmer ivory shade for subtle fold depth)
            val rightPage = Path().apply {
                moveTo(w * 0.52f, h * 0.34f)
                quadraticTo(w * 0.66f, h * 0.28f, w * 0.80f, h * 0.34f)
                lineTo(w * 0.80f, h * 0.72f)
                quadraticTo(w * 0.66f, h * 0.66f, w * 0.52f, h * 0.72f)
                close()
            }
            drawPath(rightPage, color = Color(0xFFEAE2D3))

            // Graceful winding journey path rising from the spine
            val journeyPath = Path().apply {
                moveTo(w * 0.50f, h * 0.73f)
                cubicTo(
                    w * 0.44f, h * 0.56f,
                    w * 0.58f, h * 0.48f,
                    w * 0.50f, h * 0.27f
                )
            }
            drawPath(
                path = journeyPath,
                color = pathAccent,
                style = Stroke(width = (w * 0.068f).coerceAtLeast(2.2f), cap = StrokeCap.Round)
            )

            // Calm destination dot
            drawCircle(
                color = pageColor,
                radius = w * 0.052f,
                center = Offset(w * 0.50f, h * 0.22f)
            )
        }
    }
}

@Composable
fun GamificationStatsStrip(
    streakDays: Long,
    xp: Long,
    gems: Long,
    hearts: Long,
    modifier: Modifier = Modifier,
    onStreakClick: () -> Unit = {},
    onGemsClick: () -> Unit = {},
    onHeartsClick: () -> Unit = {}
) {
    Surface(
        shape = RoundedCornerShape(YatraRadius.card),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
        shadowElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatChip(
                icon = Icons.Outlined.LocalFireDepartment,
                iconTint = MaterialTheme.colorScheme.secondary,
                value = "$streakDays",
                countValue = streakDays,
                label = "Streak",
                contentDescription = "Daily streak days",
                modifier = Modifier.weight(1f),
                onClick = onStreakClick
            )
            StatDivider()
            StatChip(
                icon = Icons.Rounded.Star,
                iconTint = YatraColors.gold,
                value = formatCompactCount(xp),
                countValue = xp,
                compactCount = true,
                label = "XP",
                contentDescription = "Total XP",
                modifier = Modifier.weight(1f)
            )
            StatDivider()
            StatChip(
                icon = Icons.Outlined.Diamond,
                iconTint = MaterialTheme.colorScheme.tertiary,
                value = formatCompactCount(gems),
                countValue = gems,
                compactCount = true,
                label = "Gems",
                contentDescription = "Gems balance",
                modifier = Modifier.weight(1f),
                onClick = onGemsClick
            )
            StatDivider()
            StatChip(
                icon = Icons.Outlined.FavoriteBorder,
                iconTint = YatraColors.destructive,
                value = "$hearts/5",
                label = "Hearts",
                contentDescription = "Remaining hearts",
                modifier = Modifier.weight(1f),
                onClick = onHeartsClick
            )
        }
    }
}

@Composable
private fun StatDivider() {
    Box(
        Modifier
            .width(1.dp)
            .height(28.dp)
            .background(YatraColors.hairlineBorder)
    )
}

private fun formatCompactCount(value: Long): String = when {
    value >= 10000 -> "${value / 1000}k"
    value >= 1000 -> String.format("%.1fk", value / 1000f)
    else -> "$value"
}

/**
 * Animated count-up number for XP / streak / gems / accuracy moments.
 * Animates only opacity-independent value text (no layout animation), uses
 * tabular numerals so digits do not jitter; reduced motion renders the
 * final value instantly. When [compact] is true the value is formatted with
 * the same 1.2k-style abbreviation as the stat strip.
 */
@Composable
fun YatraAnimatedCountText(
    value: Long,
    modifier: Modifier = Modifier,
    prefix: String = "",
    suffix: String = "",
    compact: Boolean = false,
    serif: Boolean = false,
    fontSize: TextUnit = 15.sp,
    lineHeight: TextUnit = TextUnit.Unspecified,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val animated by animateFloatAsState(
        targetValue = value.toFloat(),
        animationSpec = if (reducedMotion) tween(0) else tween(750, easing = FastOutSlowInEasing),
        label = "yatra_count_up"
    )
    val display = if (compact) {
        formatCompactCount(animated.toLong())
    } else {
        prefix + animated.toInt().toString() + suffix
    }
    val style = if (serif) {
        androidx.compose.ui.text.TextStyle(
            fontFamily = EditorialSerif,
            fontSize = fontSize,
            lineHeight = if (lineHeight == TextUnit.Unspecified) fontSize * 1.15f else lineHeight
        )
    } else {
        TabularMetricStyle.copy(
            fontSize = fontSize,
            lineHeight = if (lineHeight == TextUnit.Unspecified) fontSize * 1.2f else lineHeight
        )
    }
    Text(
        text = display,
        modifier = modifier,
        style = style,
        color = color,
        maxLines = 1
    )
}

@Composable
private fun StatChip(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    countValue: Long? = null,
    compactCount: Boolean = false
) {
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = LocalIndication.current,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 4.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = contentDescription, tint = iconTint, modifier = Modifier.size(15.dp))
            if (countValue != null) {
                YatraAnimatedCountText(
                    value = countValue,
                    compact = compactCount,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            } else {
                Text(
                    text = value,
                    style = TabularMetricStyle,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 10.5.sp,
            maxLines = 1
        )
    }
}

@Composable
fun GamificationHeaderBar(
    streakDays: Long,
    xp: Long,
    hearts: Long,
    modifier: Modifier = Modifier,
    onHeartsClick: () -> Unit = {}
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StatPill(Icons.Outlined.LocalFireDepartment, MaterialTheme.colorScheme.secondary, "$streakDays", "Daily streak days")
        StatPill(Icons.Rounded.Star, YatraColors.gold, formatCompactCount(xp), "Total XP")
        StatPill(Icons.Outlined.FavoriteBorder, YatraColors.destructive, "$hearts", "Remaining hearts", onHeartsClick)
    }
}

@Composable
fun StatPill(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    contentDescription: String,
    onClick: (() -> Unit)? = null
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
        border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
        modifier = Modifier.then(
            if (onClick != null) {
                Modifier
                    .tactilePressScale(interaction, pressedScale = 0.96f)
                    .clickable(
                        interactionSource = interaction,
                        indication = LocalIndication.current,
                        onClick = onClick
                    )
            } else {
                Modifier
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = contentDescription, tint = iconTint, modifier = Modifier.size(15.dp))
            Text(
                text = value,
                style = TabularMetricStyle,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitleGu: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    eyebrow: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            if (!eyebrow.isNullOrBlank()) {
                YatraEyebrow(eyebrow)
            }
            Text(
                text = title,
                fontFamily = EditorialSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 24.sp,
                lineHeight = 29.sp,
                letterSpacing = (-0.2).sp,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitleGu.isNullOrBlank()) {
                GujaratiText(subtitleGu, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (actionLabel != null && onAction != null) {
            val actionInteraction = remember { MutableInteractionSource() }
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(
                        interactionSource = actionInteraction,
                        indication = LocalIndication.current,
                        onClick = onAction
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun MitraAvatar(size: Dp = 52.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .border(1.dp, YatraColors.hairlineBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.AutoStories,
            contentDescription = "English Yatra guide",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(size * 0.48f)
        )
    }
}

@Composable
fun SpeakerIconButton(
    onClick: () -> Unit,
    contentDescription: String = "Listen pronunciation",
    tint: Color = MaterialTheme.colorScheme.primary
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(48.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.VolumeUp,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(21.dp)
        )
    }
}

@Composable
fun DailyGoalRing(
    progress: Float,
    dailyXp: Long,
    goalXp: Long,
    modifier: Modifier = Modifier,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    progressColor: Color = MaterialTheme.colorScheme.secondary,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    subtextColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    size: Dp = 80.dp
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val isDarkTheme = YatraColors.isDark
    val clamped = progress.coerceIn(0f, 1f)
    val animatedSweep by animateFloatAsState(
        targetValue = clamped,
        animationSpec = if (reducedMotion) tween(0) else tween(720, easing = FastOutSlowInEasing),
        label = "goal_ring_sweep"
    )
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 6.5.dp.toPx()
            val inset = stroke / 2f + 1.dp.toPx()
            val arcW = this.size.width - inset * 2f
            val arcH = this.size.height - inset * 2f
            if (arcW <= 0f || arcH <= 0f) return@Canvas
            val arcSize = androidx.compose.ui.geometry.Size(arcW, arcH)
            val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
            // Soft recessed outer ambient ring shadow
            drawArc(
                color = Color.Black.copy(alpha = if (isDarkTheme) 0.28f else 0.10f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft + androidx.compose.ui.geometry.Offset(0f, 1.5.dp.toPx()),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            // Base recessed track
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            if (animatedSweep > 0f) {
                // Dimensional warm arc sweep
                drawArc(
                    brush = androidx.compose.ui.graphics.Brush.sweepGradient(
                        colors = listOf(
                            progressColor.copy(alpha = 0.88f),
                            progressColor,
                            progressColor.copy(alpha = 0.76f),
                            progressColor
                        )
                    ),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                // Illuminated endpoint bead
                val endRad = Math.toRadians((-90.0 + 360.0 * animatedSweep))
                val r = arcSize.width / 2f
                val cx = this.size.width / 2f + (r * kotlin.math.cos(endRad)).toFloat()
                val cy = this.size.height / 2f + (r * kotlin.math.sin(endRad)).toFloat()
                drawCircle(
                    color = progressColor.copy(alpha = 0.9f),
                    radius = 2.6.dp.toPx(),
                    center = androidx.compose.ui.geometry.Offset(cx, cy)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$dailyXp",
                style = TabularMetricStyle,
                fontSize = 19.sp,
                color = textColor
            )
            Text(
                text = "/$goalXp XP",
                style = MaterialTheme.typography.labelSmall,
                color = subtextColor,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun WeeklyXpChart(
    dayData: List<Pair<String, Long>>,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberPrefersReducedMotion()
    var revealed by remember(dayData) { mutableStateOf(reducedMotion) }
    LaunchedEffect(dayData, reducedMotion) {
        if (!reducedMotion) revealed = true
    }
    val barGrowth by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = if (reducedMotion) tween(0) else tween(540, easing = FastOutSlowInEasing),
        label = "weekly_bar_growth"
    )

    val maxVal = (dayData.maxOfOrNull { it.second } ?: 1L).coerceAtLeast(30L)
    val barColor = YatraColors.learningProgress.copy(alpha = 0.72f)
    val emptyColor = MaterialTheme.colorScheme.surfaceVariant
    val ruleColor = YatraColors.hairlineBorder
    val todayColor = MaterialTheme.colorScheme.secondary

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .padding(horizontal = 4.dp)
        ) {
            if (size.width <= 0f || size.height <= 0f) return@Canvas
            val count = dayData.size.coerceAtLeast(1)
            val slot = size.width / count
            val barWidth = (slot * 0.44f).coerceAtMost(24.dp.toPx())
            val radius = CornerRadius(barWidth / 2f, barWidth / 2f)

            drawLine(
                color = ruleColor,
                start = Offset(0f, size.height),
                end = Offset(size.width, size.height),
                strokeWidth = 1.dp.toPx()
            )
            dayData.forEachIndexed { idx, (_, value) ->
                val x = idx * slot + (slot - barWidth) / 2f
                drawRoundRect(
                    color = emptyColor.copy(alpha = 0.55f),
                    topLeft = Offset(x, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = radius
                )
                val ratio = (value.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f) * barGrowth
                val h = if (value > 0) (size.height * ratio).coerceAtLeast(barWidth.coerceAtMost(size.height)) else 0f
                if (h > 0f) {
                    val isToday = idx == dayData.lastIndex
                    drawRoundRect(
                        color = if (isToday) todayColor else barColor,
                        topLeft = Offset(x, size.height - h),
                        size = Size(barWidth, h),
                        cornerRadius = radius
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            dayData.forEachIndexed { idx, (label, value) ->
                val isToday = idx == dayData.lastIndex
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = label.take(3),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 11.sp,
                        letterSpacing = 0.3.sp,
                        fontWeight = if (isToday) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isToday) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (value > 0) "$value" else "–",
                        style = TabularMetricStyle,
                        fontSize = 11.5.sp,
                        color = when {
                            isToday && value > 0 -> MaterialTheme.colorScheme.secondary
                            value > 0 -> MaterialTheme.colorScheme.onSurface
                            else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.48f)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun LoadingStateView(message: String = "Loading your journey...") {
    DashboardSkeletonLoading(message = message)
}

@Composable
fun ErrorStateView(
    message: String,
    onRetry: (() -> Unit)? = null,
    title: String = "Something went wrong",
    retryLabel: String = "Retry"
) {
    YatraAtmosphericBackground {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            YatraCard(
                shape = RoundedCornerShape(YatraRadius.hero),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AppLogoBadge(size = 56.dp, cornerRadius = 16.dp, mood = StreakLogoMood.CALM)
                    Text(
                        text = title,
                        fontFamily = EditorialSerif,
                        fontSize = 22.sp,
                        lineHeight = 27.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.error
                    )
                    if (onRetry != null) {
                        YatraPrimaryButton(
                            text = retryLabel,
                            leadingIcon = Icons.Rounded.Refresh,
                            onClick = onRetry
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GujaratiText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    fontSize: TextUnit = 14.sp,
    fontWeight: FontWeight = FontWeight.Normal,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE
) {
    Text(
        text = text,
        fontFamily = GujaratiFont,
        fontSize = fontSize,
        fontWeight = fontWeight,
        color = color,
        lineHeight = fontSize * 1.48f,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}
