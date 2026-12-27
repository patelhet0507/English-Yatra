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
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.SoftSageMist
import com.example.ui.theme.TealPrimaryDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val INTRO_PREFS = "yatra_launch_prefs"
private const val KEY_SEEN_INTRO = "has_seen_rich_intro"

/**
 * Calm, editorial brand opening for English Yatra.
 * A single graceful terracotta path draws across deep forest green as the
 * open-journal emblem and Instrument Serif wordmark settle peacefully into view.
 */
@Composable
fun BrandOpeningOverlay(
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    val reducedMotion = rememberPrefersReducedMotion()
    val prefs = remember(context) { context.getSharedPreferences(INTRO_PREFS, Context.MODE_PRIVATE) }
    val isFirstLaunch = remember(prefs) { !prefs.getBoolean(KEY_SEEN_INTRO, false) }

    val pathProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val emblemAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val emblemOffset = remember { Animatable(if (reducedMotion) 0f else 18f) }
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

        val pathDur = if (isFirstLaunch) 680 else 360
        val holdMs = if (isFirstLaunch) 360L else 180L

        launch { pathProgress.animateTo(1f, tween(pathDur, easing = FastOutSlowInEasing)) }
        launch {
            delay(if (isFirstLaunch) 110L else 50L)
            launch { emblemAlpha.animateTo(1f, tween(340, easing = LinearOutSlowInEasing)) }
            emblemOffset.animateTo(0f, tween(380, easing = FastOutSlowInEasing))
        }
        launch {
            delay(if (isFirstLaunch) 240L else 100L)
            textAlpha.animateTo(1f, tween(340, easing = LinearOutSlowInEasing))
        }

        delay(pathDur.toLong() + holdMs)
        prefs.edit().putBoolean(KEY_SEEN_INTRO, true).apply()
        if (!dismissed) {
            dismissed = true
            exitAlpha.animateTo(0f, tween(260, easing = FastOutSlowInEasing))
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
            .background(TealPrimaryDark)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = skipIntro
            )
            .testTag("brand_opening_overlay"),
        contentAlignment = Alignment.Center
    ) {
        // Single serene winding path line (zero blobs, zero flash sheen)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val fullPath = Path().apply {
                moveTo(-w * 0.06f, h * 0.70f)
                cubicTo(
                    w * 0.28f, h * 0.68f,
                    w * 0.30f, h * 0.44f,
                    w * 0.52f, h * 0.50f
                )
                cubicTo(
                    w * 0.74f, h * 0.56f,
                    w * 0.76f, h * 0.30f,
                    w * 1.06f, h * 0.28f
                )
            }
            val measure = PathMeasure().apply { setPath(fullPath, false) }
            val drawnPath = Path()
            measure.getSegment(0f, measure.length * pathProgress.value, drawnPath, true)
            drawPath(
                path = drawnPath,
                color = SaffronSecondary.copy(alpha = 0.52f),
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )
            if (pathProgress.value > 0.45f) {
                val pt = measure.getPosition(measure.length * 0.45f)
                drawCircle(
                    color = SoftSageMist.copy(alpha = ((pathProgress.value - 0.45f) * 1.8f).coerceIn(0f, 0.7f)),
                    radius = 3.5.dp.toPx(),
                    center = pt
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 36.dp)
        ) {
            Box(
                modifier = Modifier.graphicsLayer {
                    alpha = emblemAlpha.value
                    translationY = emblemOffset.value
                }
            ) {
                AppLogoBadge(
                    size = 76.dp,
                    cornerRadius = 22.dp,
                    mood = StreakLogoMood.HAPPY
                )
            }

            Spacer(Modifier.height(26.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer { alpha = textAlpha.value }
            ) {
                Text(
                    text = "GUJARATI  TO  ENGLISH",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 2.0.sp,
                    color = SoftSageMist,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "English Yatra",
                    fontFamily = EditorialSerif,
                    fontSize = 44.sp,
                    lineHeight = 48.sp,
                    color = Color(0xFFF7F3EC),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                GujaratiText(
                    text = "અંગ્રેજી યાત્રા",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFFF7F3EC).copy(alpha = 0.76f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(22.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(Modifier.width(24.dp).height(1.dp).background(SoftSageMist.copy(alpha = 0.45f)))
                    Text(
                        text = "Calm daily fluency",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFF7F3EC).copy(alpha = 0.68f),
                        letterSpacing = 0.4.sp
                    )
                    Box(Modifier.width(24.dp).height(1.dp).background(SoftSageMist.copy(alpha = 0.45f)))
                }
            }
        }
    }
}
