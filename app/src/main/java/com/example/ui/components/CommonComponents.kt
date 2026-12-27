package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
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
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.core.DateUtils
import com.example.data.model.UserProfile
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.GemCyan
import com.example.ui.theme.GujaratiFont
import com.example.ui.theme.HeartCoral
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.TabularMetricStyle
import com.example.ui.theme.XpGold
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import java.util.Calendar

/**
 * Displays the user's Google account profile picture with an equipped collectible frame ring.
 * Gracefully falls back to the selected emoji avatar if no photo URL is available or loading fails.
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
    val authPhoto = remember { Firebase.auth.currentUser?.photoUrl?.toString() }
    val resolvedUrl = photoUrl?.takeIf { it.isNotBlank() } ?: authPhoto?.takeIf { it.isNotBlank() }
    val context = LocalContext.current

    val ringColors = when (frameId) {
        "frame_peacock" -> listOf(Color(0xFF588157), Color(0xFF7CA083), Color(0xFF5B969B))
        "frame_gold" -> listOf(Color(0xFFD6A55C), Color(0xFFEBD09C), Color(0xFFBC8A3E))
        "frame_saffron" -> listOf(Color(0xFFD68C45), Color(0xFFC86B6B), Color(0xFFD6A55C))
        "frame_star" -> listOf(Color(0xFF6D7FA3), Color(0xFF99AAC9), Color(0xFF8D7FA6))
        else -> listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
    }

    val ringWidth = if (size >= 64.dp) 3.5.dp else 2.5.dp
    val innerPad = if (size >= 64.dp) 2.5.dp else 2.dp

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.sweepGradient(ringColors))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(ringWidth),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .padding(innerPad)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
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
                        Text(emoji, fontSize = (size.value * 0.44f).sp)
                    },
                    error = {
                        Text(emoji, fontSize = (size.value * 0.44f).sp)
                    }
                )
            } else {
                Text(emoji, fontSize = (size.value * 0.44f).sp)
            }
        }
    }
}

enum class StreakLogoMood {
    CELEBRATING, // Hit daily XP goal today!
    HAPPY,       // Practiced today — streak is glowing and safe
    CALM,        // Early in day or starting fresh
    WORRIED,     // Evening (5 PM - 9 PM) with active streak not yet saved today
    URGENT       // Late night (9 PM - midnight, < 3h left) — streak about to break!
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
    StreakLogoMood.CELEBRATING -> "Goal Hit!"
    StreakLogoMood.HAPPY -> "Streak Safe"
    StreakLogoMood.CALM -> "Ready to Learn"
    StreakLogoMood.WORRIED -> "Practice Soon"
    StreakLogoMood.URGENT -> "Save Streak!"
}

fun streakMoodContentDescription(mood: StreakLogoMood, streakDays: Long): String = when (mood) {
    StreakLogoMood.CELEBRATING -> "English Yatra logo celebrating — daily goal reached!"
    StreakLogoMood.HAPPY -> "English Yatra logo smiling — your $streakDays day streak is safe today"
    StreakLogoMood.CALM -> "English Yatra logo calm — ready for today's practice"
    StreakLogoMood.WORRIED -> "English Yatra logo worried — evening is here, protect your $streakDays day streak"
    StreakLogoMood.URGENT -> "English Yatra logo urgent — your $streakDays day streak is about to end tonight"
}

/**
 * Pure vector dynamic English Yatra logo that renders instantly on every Android version
 * with live bobbing, blinking eyes, wing flutter, and palette/expression shifts based on streak mood.
 */
@Composable
fun AppLogoBadge(
    size: Dp = 64.dp,
    cornerRadius: Dp = 20.dp,
    mood: StreakLogoMood = StreakLogoMood.HAPPY,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val transition = rememberInfiniteTransition(label = "yatra_logo_mood")
    val pulseScale by transition.animateFloat(
        initialValue = 1f,
        targetValue = when (mood) {
            StreakLogoMood.URGENT -> 1.09f
            StreakLogoMood.CELEBRATING -> 1.07f
            StreakLogoMood.WORRIED -> 1.045f
            StreakLogoMood.HAPPY -> 1.03f
            StreakLogoMood.CALM -> 1.02f
        },
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (mood) {
                    StreakLogoMood.URGENT -> 550
                    StreakLogoMood.CELEBRATING -> 900
                    StreakLogoMood.WORRIED -> 1200
                    else -> 2100
                },
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_pulse"
    )
    val bobPhase by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (mood) {
                    StreakLogoMood.URGENT -> 420
                    StreakLogoMood.CELEBRATING -> 800
                    else -> 1800
                },
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_bob"
    )
    val blinkPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600),
            repeatMode = RepeatMode.Restart
        ),
        label = "logo_blink"
    )
    val isBlinking = blinkPhase > 0.94f && mood != StreakLogoMood.HAPPY && mood != StreakLogoMood.CELEBRATING

    val bgColors = when (mood) {
        StreakLogoMood.CELEBRATING -> listOf(Color(0xFF2E6B47), Color(0xFF4C8C59), Color(0xFFC8A048))
        StreakLogoMood.HAPPY -> listOf(Color(0xFF3A5A40), Color(0xFF588157), Color(0xFF729B70))
        StreakLogoMood.CALM -> listOf(Color(0xFF476950), Color(0xFF5D8266), Color(0xFF769A80))
        StreakLogoMood.WORRIED -> listOf(Color(0xFF9E6B2B), Color(0xFFC48A42), Color(0xFFD6A55C))
        StreakLogoMood.URGENT -> listOf(Color(0xFF8C3B3B), Color(0xFFB8544E), Color(0xFFD16D5F))
    }
    val starColor = when (mood) {
        StreakLogoMood.CELEBRATING -> Color(0xFFFFE680)
        StreakLogoMood.HAPPY -> Color(0xFFF9D67A)
        StreakLogoMood.CALM -> Color(0xFFF2C87E)
        StreakLogoMood.WORRIED -> Color(0xFFFFE0A0)
        StreakLogoMood.URGENT -> Color(0xFFFFD0B5)
    }
    val wingPrimary = when (mood) {
        StreakLogoMood.CELEBRATING -> Color(0xFFFFD166)
        StreakLogoMood.HAPPY -> Color(0xFFE8A94E)
        StreakLogoMood.CALM -> Color(0xFFDFA356)
        StreakLogoMood.WORRIED -> Color(0xFFF5C06B)
        StreakLogoMood.URGENT -> Color(0xFFFFB48A)
    }
    val wingShade = when (mood) {
        StreakLogoMood.CELEBRATING -> Color(0xFFD98A2B)
        StreakLogoMood.HAPPY -> Color(0xFFD08335)
        StreakLogoMood.CALM -> Color(0xFFC27C3A)
        StreakLogoMood.WORRIED -> Color(0xFFC4792B)
        StreakLogoMood.URGENT -> Color(0xFFC75B43)
    }
    val borderColor = when (mood) {
        StreakLogoMood.CELEBRATING -> Color(0xFFFFEA94)
        StreakLogoMood.URGENT -> Color(0xFFFFC1B3)
        StreakLogoMood.WORRIED -> Color(0xFFFFE2AC)
        else -> Color.White.copy(alpha = 0.92f)
    }

    Box(
        modifier = modifier
            .size(size)
            .scale(if (mood == StreakLogoMood.URGENT || mood == StreakLogoMood.WORRIED || mood == StreakLogoMood.CELEBRATING) pulseScale else 1f)
            .shadow(if (mood == StreakLogoMood.URGENT || mood == StreakLogoMood.CELEBRATING) 8.dp else 5.dp, RoundedCornerShape(cornerRadius))
            .clip(RoundedCornerShape(cornerRadius))
            .background(Brush.linearGradient(colors = bgColors))
            .border(
                width = if (mood == StreakLogoMood.URGENT || mood == StreakLogoMood.CELEBRATING) 2.5.dp else 2.dp,
                color = borderColor,
                shape = RoundedCornerShape(cornerRadius)
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val bobY = bobPhase * h * (if (mood == StreakLogoMood.URGENT) 0.025f else 0.018f)
            val flutterY = bobPhase * h * 0.022f

            // Gradient background
            drawRect(
                brush = Brush.linearGradient(
                    colors = bgColors,
                    start = Offset.Zero,
                    end = Offset(w, h)
                )
            )

            // Soft glowing halo
            drawCircle(
                color = Color.White.copy(alpha = if (mood == StreakLogoMood.HAPPY) 0.16f else 0.10f),
                radius = w * 0.42f,
                center = Offset(w * 0.50f, h * 0.46f)
            )

            // Guiding sparkle star at top (floats & scales subtly with mood)
            val starCx = w * 0.50f
            val starCy = h * 0.22f + bobY
            val starR = w * (if (mood == StreakLogoMood.CELEBRATING) 0.13f else if (mood == StreakLogoMood.HAPPY) 0.115f else 0.095f) * pulseScale
            val starPath = Path().apply {
                moveTo(starCx, starCy - starR)
                quadraticTo(starCx + starR * 0.22f, starCy - starR * 0.22f, starCx + starR, starCy)
                quadraticTo(starCx + starR * 0.22f, starCy + starR * 0.22f, starCx, starCy + starR)
                quadraticTo(starCx - starR * 0.22f, starCy + starR * 0.22f, starCx - starR, starCy)
                quadraticTo(starCx - starR * 0.22f, starCy - starR * 0.22f, starCx, starCy - starR)
                close()
            }
            drawPath(starPath, color = starColor)
            if (mood == StreakLogoMood.CELEBRATING) {
                drawCircle(Color(0xFFFFF3B0), radius = w * 0.032f, center = Offset(w * 0.22f, h * 0.23f - bobY))
                drawCircle(Color(0xFFFFF3B0), radius = w * 0.026f, center = Offset(w * 0.78f, h * 0.20f + bobY))
            }

            // Left Open Book Page (Warm Cream)
            val leftPage = Path().apply {
                moveTo(w * 0.485f, h * 0.41f + bobY * 0.4f)
                cubicTo(w * 0.37f, h * 0.37f + bobY * 0.4f, w * 0.25f, h * 0.37f + bobY * 0.4f, w * 0.16f, h * 0.42f + bobY * 0.4f)
                lineTo(w * 0.16f, h * 0.78f + bobY * 0.4f)
                cubicTo(w * 0.25f, h * 0.73f + bobY * 0.4f, w * 0.37f, h * 0.73f + bobY * 0.4f, w * 0.485f, h * 0.78f + bobY * 0.4f)
                close()
            }
            drawPath(leftPage, color = Color(0xFFFBF6ED))

            // Right Open Book Page
            val rightPage = Path().apply {
                moveTo(w * 0.515f, h * 0.41f + bobY * 0.4f)
                cubicTo(w * 0.63f, h * 0.37f + bobY * 0.4f, w * 0.75f, h * 0.37f + bobY * 0.4f, w * 0.84f, h * 0.42f + bobY * 0.4f)
                lineTo(w * 0.84f, h * 0.78f + bobY * 0.4f)
                cubicTo(w * 0.75f, h * 0.73f + bobY * 0.4f, w * 0.63f, h * 0.73f + bobY * 0.4f, w * 0.515f, h * 0.78f + bobY * 0.4f)
                close()
            }
            drawPath(rightPage, color = Color(0xFFF6ECDD))

            // Fluttering Golden Wing rising from center spine
            val wing = Path().apply {
                moveTo(w * 0.50f, h * 0.74f + bobY * 0.4f)
                cubicTo(w * 0.48f, h * 0.56f, w * 0.55f, h * 0.40f + flutterY, w * 0.79f, h * 0.29f + flutterY)
                cubicTo(w * 0.76f, h * 0.39f + flutterY * 0.7f, w * 0.69f, h * 0.46f, w * 0.61f, h * 0.50f)
                cubicTo(w * 0.69f, h * 0.48f, w * 0.76f, h * 0.44f + flutterY * 0.5f, w * 0.83f, h * 0.39f + flutterY * 0.5f)
                cubicTo(w * 0.78f, h * 0.52f, w * 0.68f, h * 0.62f, w * 0.50f, h * 0.74f + bobY * 0.4f)
                close()
            }
            drawPath(wing, color = wingPrimary)
            val wingInner = Path().apply {
                moveTo(w * 0.50f, h * 0.74f + bobY * 0.4f)
                cubicTo(w * 0.54f, h * 0.62f, w * 0.61f, h * 0.55f, w * 0.71f, h * 0.51f + flutterY * 0.3f)
                cubicTo(w * 0.66f, h * 0.61f, w * 0.59f, h * 0.69f, w * 0.50f, h * 0.74f + bobY * 0.4f)
                close()
            }
            drawPath(wingInner, color = wingShade)

            // Center book spine line
            drawLine(
                color = bgColors.first(),
                start = Offset(w * 0.50f, h * 0.41f + bobY * 0.4f),
                end = Offset(w * 0.50f, h * 0.79f + bobY * 0.4f),
                strokeWidth = (w * 0.032f).coerceAtLeast(1.8f),
                cap = StrokeCap.Round
            )

            // Expressive face drawn on the left cream page so the logo visibly shows its mood!
            val ink = Color(0xFF2B2D2F)
            val leftEyeX = w * 0.27f
            val rightEyeX = w * 0.40f
            val eyeY = h * 0.555f + bobY * 0.4f
            val strokeW = (w * 0.032f).coerceAtLeast(1.8f)

            when (mood) {
                StreakLogoMood.CELEBRATING, StreakLogoMood.HAPPY -> {
                    listOf(leftEyeX, rightEyeX).forEach { ex ->
                        val arc = Path().apply {
                            moveTo(ex - w * 0.034f, eyeY)
                            quadraticTo(ex, eyeY - h * 0.060f, ex + w * 0.034f, eyeY)
                        }
                        drawPath(arc, color = ink, style = Stroke(strokeW, cap = StrokeCap.Round))
                    }
                    drawCircle(Color(0xFFE99E75).copy(alpha = 0.62f), radius = w * 0.030f, center = Offset(w * 0.22f, h * 0.615f + bobY * 0.4f))
                    drawCircle(Color(0xFFE99E75).copy(alpha = 0.62f), radius = w * 0.030f, center = Offset(w * 0.445f, h * 0.615f + bobY * 0.4f))
                    val smile = Path().apply {
                        moveTo(w * 0.265f, h * 0.63f + bobY * 0.4f)
                        quadraticTo(w * 0.335f, h * (if (mood == StreakLogoMood.CELEBRATING) 0.74f else 0.71f) + bobY * 0.4f, w * 0.405f, h * 0.63f + bobY * 0.4f)
                    }
                    drawPath(smile, color = ink, style = Stroke(strokeW, cap = StrokeCap.Round))
                }
                StreakLogoMood.CALM -> {
                    if (isBlinking) {
                        drawLine(ink, Offset(leftEyeX - w * 0.025f, eyeY), Offset(leftEyeX + w * 0.025f, eyeY), strokeW * 0.85f, StrokeCap.Round)
                        drawLine(ink, Offset(rightEyeX - w * 0.025f, eyeY), Offset(rightEyeX + w * 0.025f, eyeY), strokeW * 0.85f, StrokeCap.Round)
                    } else {
                        drawCircle(ink, radius = w * 0.025f, center = Offset(leftEyeX, eyeY))
                        drawCircle(ink, radius = w * 0.025f, center = Offset(rightEyeX, eyeY))
                    }
                    val smile = Path().apply {
                        moveTo(w * 0.285f, h * 0.635f + bobY * 0.4f)
                        quadraticTo(w * 0.335f, h * 0.68f + bobY * 0.4f, w * 0.385f, h * 0.635f + bobY * 0.4f)
                    }
                    drawPath(smile, color = ink, style = Stroke(strokeW * 0.9f, cap = StrokeCap.Round))
                }
                StreakLogoMood.WORRIED -> {
                    drawLine(ink, Offset(leftEyeX - w * 0.035f, h * 0.495f + bobY * 0.4f), Offset(leftEyeX + w * 0.028f, h * 0.468f + bobY * 0.4f), strokeW * 0.85f, StrokeCap.Round)
                    drawLine(ink, Offset(rightEyeX - w * 0.028f, h * 0.468f + bobY * 0.4f), Offset(rightEyeX + w * 0.035f, h * 0.495f + bobY * 0.4f), strokeW * 0.85f, StrokeCap.Round)
                    if (isBlinking) {
                        drawLine(ink, Offset(leftEyeX - w * 0.024f, eyeY), Offset(leftEyeX + w * 0.024f, eyeY), strokeW * 0.85f, StrokeCap.Round)
                        drawLine(ink, Offset(rightEyeX - w * 0.024f, eyeY), Offset(rightEyeX + w * 0.024f, eyeY), strokeW * 0.85f, StrokeCap.Round)
                    } else {
                        drawCircle(ink, radius = w * 0.025f, center = Offset(leftEyeX, eyeY))
                        drawCircle(ink, radius = w * 0.025f, center = Offset(rightEyeX, eyeY))
                    }
                    val mouth = Path().apply {
                        moveTo(w * 0.285f, h * 0.655f + bobY * 0.4f)
                        quadraticTo(w * 0.335f, h * 0.625f + bobY * 0.4f, w * 0.385f, h * 0.655f + bobY * 0.4f)
                    }
                    drawPath(mouth, color = ink, style = Stroke(strokeW * 0.9f, cap = StrokeCap.Round))
                    val drop = Path().apply {
                        moveTo(w * 0.19f, h * 0.24f + bobY)
                        quadraticTo(w * 0.23f, h * 0.31f + bobY, w * 0.19f, h * 0.34f + bobY)
                        quadraticTo(w * 0.15f, h * 0.31f + bobY, w * 0.19f, h * 0.24f + bobY)
                        close()
                    }
                    drawPath(drop, color = Color(0xFFB3E5FC))
                }
                StreakLogoMood.URGENT -> {
                    drawLine(ink, Offset(leftEyeX - w * 0.038f, h * 0.498f + bobY * 0.4f), Offset(leftEyeX + w * 0.032f, h * 0.455f + bobY * 0.4f), strokeW, StrokeCap.Round)
                    drawLine(ink, Offset(rightEyeX - w * 0.032f, h * 0.455f + bobY * 0.4f), Offset(rightEyeX + w * 0.038f, h * 0.498f + bobY * 0.4f), strokeW, StrokeCap.Round)
                    drawCircle(ink, radius = w * 0.031f, center = Offset(leftEyeX, eyeY))
                    drawCircle(ink, radius = w * 0.031f, center = Offset(rightEyeX, eyeY))
                    drawCircle(Color.White, radius = w * 0.011f, center = Offset(leftEyeX - w * 0.008f, eyeY - h * 0.010f))
                    drawCircle(Color.White, radius = w * 0.011f, center = Offset(rightEyeX - w * 0.008f, eyeY - h * 0.010f))
                    val mouth = Path().apply {
                        moveTo(w * 0.275f, h * 0.675f + bobY * 0.4f)
                        quadraticTo(w * 0.335f, h * 0.61f + bobY * 0.4f, w * 0.395f, h * 0.675f + bobY * 0.4f)
                    }
                    drawPath(mouth, color = ink, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    drawCircle(Color(0xFFFFD54F), radius = w * 0.095f * pulseScale, center = Offset(w * 0.80f, h * 0.20f))
                    drawCircle(Color(0xFFB83B32), radius = w * 0.058f, center = Offset(w * 0.80f, h * 0.20f))
                }
            }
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
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StatChip(
            icon = Icons.Rounded.LocalFireDepartment,
            iconTint = SaffronSecondary,
            containerTint = SaffronSecondary.copy(alpha = 0.11f),
            value = "$streakDays",
            label = "Streak",
            contentDescription = "Daily streak days",
            modifier = Modifier.weight(1f),
            onClick = onStreakClick
        )
        StatChip(
            icon = Icons.Rounded.Star,
            iconTint = XpGold,
            containerTint = XpGold.copy(alpha = 0.12f),
            value = formatCompactCount(xp),
            label = "XP",
            contentDescription = "Total XP",
            modifier = Modifier.weight(1f)
        )
        StatChip(
            icon = Icons.Rounded.Diamond,
            iconTint = GemCyan,
            containerTint = GemCyan.copy(alpha = 0.11f),
            value = formatCompactCount(gems),
            label = "Gems",
            contentDescription = "Gems balance",
            modifier = Modifier.weight(1f),
            onClick = onGemsClick
        )
        StatChip(
            icon = Icons.Rounded.Favorite,
            iconTint = HeartCoral,
            containerTint = HeartCoral.copy(alpha = 0.10f),
            value = "$hearts/5",
            label = "Hearts",
            contentDescription = "Remaining hearts",
            modifier = Modifier.weight(1f),
            onClick = onHeartsClick
        )
    }
}

private fun formatCompactCount(value: Long): String = when {
    value >= 10000 -> "${value / 1000}k"
    value >= 1000 -> String.format("%.1fk", value / 1000f)
    else -> "$value"
}

@Composable
private fun StatChip(
    icon: ImageVector,
    iconTint: Color,
    containerTint: Color,
    value: String,
    label: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.72f)),
        shadowElevation = 1.dp,
        modifier = modifier
            .then(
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
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(containerTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = contentDescription, tint = iconTint, modifier = Modifier.size(17.dp))
            }
            Text(
                text = value,
                style = TabularMetricStyle,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp,
                maxLines = 1
            )
        }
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
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StatPill(Icons.Rounded.LocalFireDepartment, SaffronSecondary, "$streakDays", "Daily streak days")
        StatPill(Icons.Rounded.Star, XpGold, formatCompactCount(xp), "Total XP")
        StatPill(Icons.Rounded.Favorite, HeartCoral, "$hearts", "Remaining hearts", onHeartsClick)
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
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.72f)),
        modifier = Modifier.then(
            if (onClick != null) {
                Modifier
                    .tactilePressScale(interaction, pressedScale = 0.94f)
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
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = contentDescription, tint = iconTint, modifier = Modifier.size(16.dp))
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
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = FredokaDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitleGu.isNullOrBlank()) {
                GujaratiText(subtitleGu, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (actionLabel != null && onAction != null) {
            val actionInteraction = remember { MutableInteractionSource() }
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .tactilePressScale(actionInteraction, pressedScale = 0.94f)
                    .clickable(
                        interactionSource = actionInteraction,
                        indication = LocalIndication.current,
                        onClick = onAction
                    )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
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
}

@Composable
fun MitraAvatar(size: Dp = 56.dp, modifier: Modifier = Modifier) {
    val isPreview = LocalInspectionMode.current
    val avatarMod = modifier
        .size(size)
        .clip(CircleShape)
        .border(2.5.dp, Color.White, CircleShape)
        .shadow(3.dp, CircleShape)
    if (isPreview) {
        Image(
            painter = painterResource(id = R.drawable.img_mitra_mascot),
            contentDescription = "Mitra learning mascot",
            contentScale = ContentScale.Crop,
            modifier = avatarMod
        )
    } else {
        AsyncImage(
            model = R.drawable.img_mitra_mascot,
            contentDescription = "Mitra learning mascot",
            contentScale = ContentScale.Crop,
            modifier = avatarMod
        )
    }
}

@Composable
fun SpeakerIconButton(
    onClick: () -> Unit,
    contentDescription: String = "Listen pronunciation",
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Surface(
        shape = CircleShape,
        color = tint.copy(alpha = 0.12f),
        modifier = Modifier.size(48.dp)
    ) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = Icons.Rounded.VolumeUp,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun DailyGoalRing(
    progress: Float,
    dailyXp: Long,
    goalXp: Long,
    modifier: Modifier = Modifier,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    subtextColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    size: Dp = 78.dp
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val clamped = progress.coerceIn(0f, 1f)
    val animatedSweep by animateFloatAsState(
        targetValue = clamped,
        animationSpec = if (reducedMotion) tween(0) else tween(720, easing = FastOutSlowInEasing),
        label = "goal_ring_sweep"
    )
    val startColor = SaffronSecondary
    val endColor = XpGold
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 8.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            if (animatedSweep > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(startColor, endColor, startColor)),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedSweep,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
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
        animationSpec = if (reducedMotion) tween(0) else tween(650, easing = FastOutSlowInEasing),
        label = "weekly_bar_growth"
    )

    val maxVal = (dayData.maxOfOrNull { it.second } ?: 1L).coerceAtLeast(30L)
    val barTop = MaterialTheme.colorScheme.primary
    val barBottom = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
    val emptyColor = MaterialTheme.colorScheme.surfaceVariant
    val todayTop = SaffronSecondary
    val todayBottom = XpGold

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .padding(horizontal = 4.dp)
        ) {
            val count = dayData.size.coerceAtLeast(1)
            val slot = size.width / count
            val barWidth = (slot * 0.50f).coerceAtMost(28.dp.toPx())
            drawLine(
                color = emptyColor,
                start = Offset(0f, size.height * 0.5f),
                end = Offset(size.width, size.height * 0.5f),
                strokeWidth = 1.dp.toPx()
            )
            dayData.forEachIndexed { idx, (_, value) ->
                val x = idx * slot + (slot - barWidth) / 2f
                drawRoundRect(
                    color = emptyColor.copy(alpha = 0.7f),
                    topLeft = Offset(x, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = CornerRadius(18f, 18f)
                )
                val ratio = (value.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f) * barGrowth
                val h = if (value > 0) (size.height * ratio).coerceAtLeast(16f * barGrowth) else 0f
                if (h > 0f) {
                    val isToday = idx == dayData.lastIndex
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = if (isToday) listOf(todayBottom, todayTop) else listOf(barTop, barBottom),
                            startY = size.height - h,
                            endY = size.height
                        ),
                        topLeft = Offset(x, size.height - h),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(18f, 18f)
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            dayData.forEachIndexed { idx, (label, value) ->
                val isToday = idx == dayData.lastIndex
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                        color = if (isToday) SaffronSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (value > 0) "$value" else "–",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            isToday && value > 0 -> SaffronSecondary
                            value > 0 -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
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
fun ErrorStateView(message: String, onRetry: (() -> Unit)? = null) {
    YatraAtmosphericBackground {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            YatraCard(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MitraAvatar(size = 72.dp)
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.error
                    )
                    if (onRetry != null) {
                        YatraPrimaryButton(
                            text = "Retry",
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
        lineHeight = fontSize * 1.42f,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}
