package com.example.ui.components

import android.content.Context
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.TealPrimaryDark
import com.example.ui.theme.XpGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val INTRO_PREFS = "yatra_launch_prefs"
private const val KEY_SEEN_INTRO = "has_seen_rich_intro"

/**
 * Signature animated brand introduction for English Yatra.
 * Draws a winding golden journey path, reveals the dynamic badge & bilingual wordmark,
 * sweeps a subtle diagonal light sheen, and fades smoothly into the live app.
 * Honors reduced motion and gives returning learners a fast ~680ms entry.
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
    val logoScale = remember { Animatable(if (reducedMotion) 1f else 0.72f) }
    val logoAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val textProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val sheenProgress = remember { Animatable(0f) }
    val exitAlpha = remember { Animatable(1f) }
    val exitScale = remember { Animatable(1f) }
    var dismissed by remember { mutableStateOf(false) }

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            prefs.edit().putBoolean(KEY_SEEN_INTRO, true).apply()
            delay(180)
            onFinished()
            return@LaunchedEffect
        }

        val pathDur = if (isFirstLaunch) 720 else 360
        val holdMs = if (isFirstLaunch) 420L else 180L

        launch {
            pathProgress.animateTo(1f, tween(pathDur, easing = FastOutSlowInEasing))
        }
        launch {
            delay(if (isFirstLaunch) 120L else 50L)
            launch { logoAlpha.animateTo(1f, tween(280, easing = LinearOutSlowInEasing)) }
            logoScale.animateTo(1f, YatraMotion.BouncySpring)
        }
        launch {
            delay(if (isFirstLaunch) 260L else 110L)
            textProgress.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
        }
        launch {
            delay(if (isFirstLaunch) 420L else 180L)
            sheenProgress.animateTo(1f, tween(if (isFirstLaunch) 600 else 320, easing = FastOutSlowInEasing))
        }

        delay(pathDur.toLong() + holdMs)
        prefs.edit().putBoolean(KEY_SEEN_INTRO, true).apply()
        if (!dismissed) {
            dismissed = true
            launch { exitScale.animateTo(1.03f, tween(240, easing = FastOutSlowInEasing)) }
            exitAlpha.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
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
            .graphicsLayer {
                alpha = exitAlpha.value
                scaleX = exitScale.value
                scaleY = exitScale.value
            }
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF28412E),
                        TealPrimaryDark,
                        TealPrimary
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
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft atmospheric botanical halos
            drawCircle(
                color = Color.White.copy(alpha = 0.06f),
                radius = w * 0.56f,
                center = Offset(w * 0.85f, h * 0.16f)
            )
            drawCircle(
                color = SaffronSecondary.copy(alpha = 0.12f),
                radius = w * 0.42f,
                center = Offset(w * 0.12f, h * 0.84f)
            )

            // Animated winding journey path motif behind the central emblem
            val fullPath = Path().apply {
                moveTo(-w * 0.08f, h * 0.64f)
                cubicTo(
                    w * 0.22f, h * 0.72f,
                    w * 0.28f, h * 0.40f,
                    w * 0.50f, h * 0.47f
                )
                cubicTo(
                    w * 0.72f, h * 0.54f,
                    w * 0.78f, h * 0.24f,
                    w * 1.08f, h * 0.34f
                )
            }
            val measure = PathMeasure().apply { setPath(fullPath, false) }
            val drawnPath = Path()
            measure.getSegment(0f, measure.length * pathProgress.value, drawnPath, true)

            drawPath(
                path = drawnPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        SaffronSecondary.copy(alpha = 0.28f),
                        XpGold.copy(alpha = 0.72f),
                        Color.White.copy(alpha = 0.55f)
                    )
                ),
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
            )

            // Milestone spark nodes along the journey
            if (pathProgress.value > 0.35f) {
                val p1 = measure.getPosition(measure.length * 0.24f)
                drawCircle(
                    color = XpGold.copy(alpha = ((pathProgress.value - 0.35f) * 2.2f).coerceIn(0f, 0.85f)),
                    radius = 5.dp.toPx(),
                    center = p1
                )
            }
            if (pathProgress.value > 0.72f) {
                val p2 = measure.getPosition(measure.length * 0.78f)
                drawCircle(
                    color = Color.White.copy(alpha = ((pathProgress.value - 0.72f) * 3f).coerceIn(0f, 0.85f)),
                    radius = 4.5.dp.toPx(),
                    center = p2
                )
            }

            // Subtle diagonal light sheen sweep
            if (sheenProgress.value > 0f && sheenProgress.value < 1f) {
                val cx = (-0.3f + 1.6f * sheenProgress.value) * w
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.14f), Color.Transparent),
                        start = Offset(cx - w * 0.22f, 0f),
                        end = Offset(cx + w * 0.22f, h)
                    ),
                    start = Offset(cx - w * 0.18f, 0f),
                    end = Offset(cx + w * 0.18f, h),
                    strokeWidth = w * 0.28f
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            Box(
                modifier = Modifier.graphicsLayer {
                    scaleX = logoScale.value
                    scaleY = logoScale.value
                    alpha = logoAlpha.value
                }
            ) {
                AppLogoBadge(
                    size = 96.dp,
                    cornerRadius = 28.dp,
                    mood = StreakLogoMood.HAPPY
                )
            }

            Spacer(Modifier.height(22.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = textProgress.value
                    translationY = (1f - textProgress.value) * 28f
                }
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
                ) {
                    Text(
                        text = "GUJARATI  →  ENGLISH",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp,
                        color = Color.White.copy(alpha = 0.94f),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = "English Yatra",
                    fontFamily = FredokaDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    letterSpacing = (-0.6).sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(4.dp))

                GujaratiText(
                    text = "અંગ્રેજી યાત્રા",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFFFE5B4),
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf("Read", "Speak", "Grow").forEachIndexed { idx, word ->
                        if (idx > 0) {
                            Text("•", color = Color.White.copy(alpha = 0.45f), fontSize = 12.sp)
                        }
                        Text(
                            text = word,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.78f),
                            letterSpacing = 0.8.sp
                        )
                    }
                }
            }
        }
    }
}
