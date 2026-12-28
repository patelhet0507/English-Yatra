package com.example.ui.components

import android.content.Context
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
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
import com.example.ui.theme.TealPrimaryDark
import com.example.ui.theme.YatraColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
    val reducedMotion = rememberPrefersReducedMotion()
    val prefs = remember(context) { context.getSharedPreferences(INTRO_PREFS, Context.MODE_PRIVATE) }
    val isFirstLaunch = remember(prefs) { !prefs.getBoolean(KEY_SEEN_INTRO, false) }

    val bookOpenProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val bookLift = remember { Animatable(if (reducedMotion) 0f else 28f) }
    val bookAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val pathProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val textAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val exitAlpha = remember { Animatable(1f) }
    var dismissed by remember { mutableStateOf(false) }

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            prefs.edit().putBoolean(KEY_SEEN_INTRO, true).apply()
            delay(160)
            onFinished()
            return@LaunchedEffect
        }

        val openDur = if (isFirstLaunch) 920 else 440
        val pathDur = if (isFirstLaunch) 980 else 460
        val holdMs = if (isFirstLaunch) 460L else 190L

        launch { bookAlpha.animateTo(1f, tween(if (isFirstLaunch) 420 else 220, easing = LinearOutSlowInEasing)) }
        launch { bookLift.animateTo(0f, tween(if (isFirstLaunch) 640 else 320, easing = FastOutSlowInEasing)) }
        launch {
            delay(if (isFirstLaunch) 190L else 70L)
            bookOpenProgress.animateTo(1f, tween(openDur, easing = FastOutSlowInEasing))
        }
        launch {
            delay(if (isFirstLaunch) 260L else 80L)
            pathProgress.animateTo(1f, tween(pathDur, easing = FastOutSlowInEasing))
        }
        launch {
            delay(if (isFirstLaunch) 560L else 210L)
            textAlpha.animateTo(1f, tween(if (isFirstLaunch) 460 else 240, easing = LinearOutSlowInEasing))
        }

        delay(openDur.toLong() + holdMs + (if (isFirstLaunch) 260L else 80L))
        prefs.edit().putBoolean(KEY_SEEN_INTRO, true).apply()
        if (!dismissed) {
            dismissed = true
            exitAlpha.animateTo(0f, tween(280, easing = FastOutSlowInEasing))
            onFinished()
        }
    }

    val skipIntro: () -> Unit = {
        if (!dismissed) {
            dismissed = true
            prefs.edit().putBoolean(KEY_SEEN_INTRO, true).apply()
            onFinished()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = exitAlpha.value }
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        YatraColors.heroSurface,
                        TealPrimaryDark,
                        YatraColors.onHeroSurface
                    ),
                    center = Offset(420f, 380f),
                    radius = 1600f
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
        val heroInk = YatraColors.onHeroSurface
        val heroSurface = YatraColors.heroSurface
        val heroAccent = YatraColors.heroAccent
        // Soft ambient terracotta path extending off the open journal
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas
            // Subtle warm ambient overhead light
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        heroSurface,
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.38f),
                    radius = (w * 0.65f).coerceAtLeast(1f)
                )
            )

            // Letterpress frame: double hairline border with corner waypoints
            val inset = 22.dp.toPx()
            if (w > inset * 2f && h > inset * 2f) {
                drawRect(
                    color = heroSurface,
                    topLeft = Offset(inset, inset),
                    size = androidx.compose.ui.geometry.Size(w - inset * 2f, h - inset * 2f),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
            val innerInset = 28.dp.toPx()
            if (w > innerInset * 2f && h > innerInset * 2f) {
                drawRect(
                    color = heroSurface,
                    topLeft = Offset(innerInset, innerInset),
                    size = androidx.compose.ui.geometry.Size(w - innerInset * 2f, h - innerInset * 2f),
                    style = Stroke(width = 1.dp.toPx())
                )
                val corner = 5.dp.toPx()
                listOf(
                    Offset(innerInset, innerInset),
                    Offset(w - innerInset, innerInset),
                    Offset(innerInset, h - innerInset),
                    Offset(w - innerInset, h - innerInset)
                ).forEach { c ->
                    val diamond = Path().apply {
                        moveTo(c.x, c.y - corner)
                        lineTo(c.x + corner, c.y)
                        lineTo(c.x, c.y + corner)
                        lineTo(c.x - corner, c.y)
                        close()
                    }
                    drawPath(diamond, color = heroAccent)
                }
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
            if (measure.length > 0f && pathProgress.value > 0f) {
                val drawnPath = Path()
                measure.getSegment(0f, measure.length * pathProgress.value.coerceIn(0f, 1f), drawnPath, true)
                drawPath(
                    path = drawnPath,
                    color = heroAccent,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
                if (pathProgress.value > 0.45f) {
                    val pt = measure.getPosition(measure.length * 0.45f)
                    drawCircle(
                        color = heroInk,
                        radius = 3.5.dp.toPx(),
                        center = pt
                    )
                }
            }
        }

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
                    color = Color(0xFFF7F2E7),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                GujaratiText(
                    text = "અંગ્રેજી યાત્રા",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    color = YatraColors.onHeroSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(Modifier.width(24.dp).height(1.dp).background(heroInk))
                    Text(
                        text = if (isFirstLaunch) "Begin your calm daily journey" else "Calm daily fluency",
                        style = MaterialTheme.typography.bodySmall,
                        color = YatraColors.onHeroSurface,
                        letterSpacing = 0.4.sp
                    )
                    Box(Modifier.width(24.dp).height(1.dp).background(heroInk))
                }
            }
        }
    }
}
