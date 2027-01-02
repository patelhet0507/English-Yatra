package com.example.ui.components

import android.content.Context
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.ForestNight
import com.example.ui.theme.TealPrimaryDark
import com.example.ui.theme.YatraColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val INTRO_PREFS = "yatra_launch_prefs"
private const val KEY_SEEN_INTRO = "has_seen_rich_intro"

/**
 * Coherent 3D Brand Opening Experience for English Yatra:
 * An embossed linen journal floats in warm canopy light, gently hinges open
 * to reveal ivory pages and a terracotta journey path that leads seamlessly
 * into the Instrument Serif wordmark.
 *
 * Richer choreography on first launch (~2.0s), brisk for returning users (~1.0s),
 * instant fade when reduced motion is active, and tap-anywhere to skip.
 */
@Composable
fun BrandOpeningOverlay(
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val reducedMotion = rememberPrefersReducedMotion()
    var isFirstLaunch by remember { mutableStateOf(false) }

    val bookOpenProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val bookLift = remember { Animatable(if (reducedMotion) 0f else 28f) }
    val bookAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val pathProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val textAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val exitAlpha = remember { Animatable(1f) }
    var dismissed by remember { mutableStateOf(false) }

    val markIntroSeen: () -> Unit = {
        scope.launch(Dispatchers.IO) {
            runCatching {
                context.applicationContext
                    .getSharedPreferences(INTRO_PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(KEY_SEEN_INTRO, true)
                    .apply()
            }
        }
    }

    LaunchedEffect(reducedMotion) {
        val firstLaunch = withContext(Dispatchers.IO) {
            runCatching {
                val prefs = context.applicationContext.getSharedPreferences(INTRO_PREFS, Context.MODE_PRIVATE)
                val unseen = !prefs.getBoolean(KEY_SEEN_INTRO, false)
                if (unseen) {
                    prefs.edit().putBoolean(KEY_SEEN_INTRO, true).apply()
                }
                unseen
            }.getOrDefault(false)
        }
        isFirstLaunch = firstLaunch

        if (reducedMotion) {
            delay(160)
            onFinished()
            return@LaunchedEffect
        }

        val openDur = if (firstLaunch) 920 else 440
        val pathDur = if (firstLaunch) 980 else 460
        val holdMs = if (firstLaunch) 460L else 190L

        launch { bookAlpha.animateTo(1f, tween(if (firstLaunch) 420 else 220, easing = LinearOutSlowInEasing)) }
        launch { bookLift.animateTo(0f, tween(if (firstLaunch) 640 else 320, easing = FastOutSlowInEasing)) }
        launch {
            delay(if (firstLaunch) 190L else 70L)
            bookOpenProgress.animateTo(1f, tween(openDur, easing = FastOutSlowInEasing))
        }
        launch {
            delay(if (firstLaunch) 260L else 80L)
            pathProgress.animateTo(1f, tween(pathDur, easing = FastOutSlowInEasing))
        }
        launch {
            delay(if (firstLaunch) 560L else 210L)
            textAlpha.animateTo(1f, tween(if (firstLaunch) 460 else 240, easing = LinearOutSlowInEasing))
        }

        delay(openDur.toLong() + holdMs + (if (firstLaunch) 260L else 80L))
        if (!dismissed) {
            dismissed = true
            exitAlpha.animateTo(0f, tween(280, easing = FastOutSlowInEasing))
            onFinished()
        }
    }

    val skipIntro: () -> Unit = {
        if (!dismissed) {
            dismissed = true
            markIntroSeen()
            onFinished()
        }
    }

    val heroInk = YatraColors.onHeroSurface
    val heroSurface = YatraColors.heroSurface
    val heroAccent = YatraColors.heroAccent

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = exitAlpha.value }
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        heroSurface,
                        TealPrimaryDark,
                        ForestNight
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = skipIntro
            )
            .testTag("brand_opening_overlay"),
        contentAlignment = Alignment.Center
    ) {
        // Cache backdrop gradients, letterpress frame, and journey path once per layout size.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    if (w <= 0f || h <= 0f) {
                        return@drawWithCache onDrawBehind { }
                    }

                    val glowBrush = Brush.radialGradient(
                        colors = listOf(
                            heroInk.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.5f, h * 0.38f),
                        radius = (w * 0.65f).coerceAtLeast(1f)
                    )

                    val inset = 22.dp.toPx()
                    val innerInset = 28.dp.toPx()
                    val corner = 5.dp.toPx()
                    val frameStroke = Stroke(width = 1.dp.toPx())
                    val diamonds = if (w > innerInset * 2f && h > innerInset * 2f) {
                        listOf(
                            Offset(innerInset, innerInset),
                            Offset(w - innerInset, innerInset),
                            Offset(innerInset, h - innerInset),
                            Offset(w - innerInset, h - innerInset)
                        ).map { c ->
                            Path().apply {
                                moveTo(c.x, c.y - corner)
                                lineTo(c.x + corner, c.y)
                                lineTo(c.x, c.y + corner)
                                lineTo(c.x - corner, c.y)
                                close()
                            }
                        }
                    } else {
                        emptyList()
                    }

                    val fullPath = Path().apply {
                        moveTo(-w * 0.06f, h * 0.72f)
                        cubicTo(
                            w * 0.28f, h * 0.70f,
                            w * 0.32f, h * 0.44f,
                            w * 0.52f, h * 0.50f
                        )
                        cubicTo(
                            w * 0.72f, h * 0.56f,
                            w * 0.76f, h * 0.28f,
                            w * 1.06f, h * 0.26f
                        )
                    }
                    val measure = PathMeasure().apply { setPath(fullPath, false) }
                    val drawnPath = Path()
                    val ribbonStroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    val dotRadius = 3.5.dp.toPx()
                    val midpoint = if (measure.length > 0f) measure.getPosition(measure.length * 0.45f) else Offset.Zero

                    onDrawBehind {
                        drawCircle(brush = glowBrush)
                        if (w > inset * 2f && h > inset * 2f) {
                            drawRect(
                                color = heroInk.copy(alpha = 0.16f),
                                topLeft = Offset(inset, inset),
                                size = Size(w - inset * 2f, h - inset * 2f),
                                style = frameStroke
                            )
                        }
                        if (w > innerInset * 2f && h > innerInset * 2f) {
                            drawRect(
                                color = heroInk.copy(alpha = 0.10f),
                                topLeft = Offset(innerInset, innerInset),
                                size = Size(w - innerInset * 2f, h - innerInset * 2f),
                                style = frameStroke
                            )
                            diamonds.forEach { d ->
                                drawPath(d, color = heroAccent.copy(alpha = 0.55f))
                            }
                        }

                        val progress = pathProgress.value.coerceIn(0f, 1f)
                        if (measure.length > 0f && progress > 0f) {
                            drawnPath.reset()
                            measure.getSegment(0f, measure.length * progress, drawnPath, true)
                            drawPath(
                                path = drawnPath,
                                color = heroAccent.copy(alpha = 0.72f),
                                style = ribbonStroke
                            )
                            if (progress > 0.45f) {
                                drawCircle(
                                    color = heroInk.copy(alpha = 0.90f),
                                    radius = dotRadius,
                                    center = midpoint
                                )
                            }
                        }
                    }
                }
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 36.dp)
        ) {
            Box(
                modifier = Modifier.graphicsLayer {
                    alpha = bookAlpha.value
                    translationY = bookLift.value
                }
            ) {
                OpenJournal3D(
                    openProgress = bookOpenProgress.value,
                    size = 152.dp,
                    ambientTiltDegrees = 6f * bookOpenProgress.value
                )
            }

            Spacer(Modifier.height(18.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer { alpha = textAlpha.value }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        Modifier
                            .width(16.dp)
                            .height(1.5.dp)
                            .background(YatraColors.heroAccent)
                    )
                    Text(
                        text = "THE ALMANAC EDITION",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 2.0.sp,
                        color = YatraColors.heroAccent,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "English Yatra",
                    fontFamily = EditorialSerif,
                    fontSize = 46.sp,
                    lineHeight = 50.sp,
                    letterSpacing = (-0.5).sp,
                    color = Color(0xFFF2F2F7),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                GujaratiText(
                    text = "અંગ્રેજી યાત્રા",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    color = heroInk.copy(alpha = 0.86f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(Modifier.width(24.dp).height(1.dp).background(heroInk.copy(alpha = 0.35f)))
                    Text(
                        text = if (isFirstLaunch) "Begin your calm daily journey" else "Calm daily fluency",
                        style = MaterialTheme.typography.bodySmall,
                        color = heroInk.copy(alpha = 0.78f),
                        letterSpacing = 0.4.sp
                    )
                    Box(Modifier.width(24.dp).height(1.dp).background(heroInk.copy(alpha = 0.35f)))
                }
            }
        }
    }
}
