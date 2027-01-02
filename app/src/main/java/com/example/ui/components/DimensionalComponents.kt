package com.example.ui.components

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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ForestNight
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraElevation
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Interactive 3D perspective surface responding gently to touch/drag with a
 * directional warm specular sheen and layered ambient elevation.
 * Falls back cleanly to a calm static surface when reduced motion is enabled.
 */
@Composable
fun DimensionalTiltSurface(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(26.dp),
    containerColor: Color = YatraColors.heroSurface,
    sheenColor: Color = YatraColors.onHeroSurface,
    maxTiltDegrees: Float = 8f,
    elevation: Dp = 10.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val density = LocalDensity.current.density
    val scope = rememberCoroutineScope()
    val rotX = remember { Animatable(0f) }
    val rotY = remember { Animatable(0f) }
    val pressScale = remember { Animatable(1f) }
    val scrimColor = YatraColors.scrim
    val darkTheme = YatraColors.isDark

    val tiltModifier = if (reducedMotion) {
        modifier
    } else {
        modifier
            .graphicsLayer {
                rotationX = rotX.value
                rotationY = rotY.value
                scaleX = pressScale.value
                scaleY = pressScale.value
                cameraDistance = 12f * density
                this.shape = shape
                shadowElevation = (elevation.toPx() * (if (pressScale.value < 0.99f) 0.65f else 1f))
                ambientShadowColor = scrimColor.copy(alpha = if (darkTheme) 0.46f else 0.20f)
                spotShadowColor = scrimColor.copy(alpha = if (darkTheme) 0.54f else 0.26f)
                clip = true
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = { offset ->
                        val w = size.width.coerceAtLeast(1)
                        val h = size.height.coerceAtLeast(1)
                        val nx = ((offset.x / w) - 0.5f) * 2f
                        val ny = ((offset.y / h) - 0.5f) * 2f
                        scope.launch {
                            launch { rotY.animateTo(nx * maxTiltDegrees, spring(stiffness = Spring.StiffnessMediumLow)) }
                            launch { rotX.animateTo(-ny * maxTiltDegrees, spring(stiffness = Spring.StiffnessMediumLow)) }
                            launch { pressScale.animateTo(0.988f, spring(stiffness = Spring.StiffnessMedium)) }
                        }
                        tryAwaitRelease()
                        scope.launch {
                            launch { rotX.animateTo(0f, spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessLow)) }
                            launch { rotY.animateTo(0f, spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessLow)) }
                            launch { pressScale.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)) }
                        }
                    },
                    onTap = { onClick?.invoke() }
                )
            }
    }

    Surface(
        shape = shape,
        color = containerColor,
        shadowElevation = if (reducedMotion) 2.dp else 0.dp,
        modifier = tiltModifier
            .then(
                if (reducedMotion && onClick != null) Modifier.clickable(onClick = onClick)
                else Modifier
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent()
                    if (size.width <= 0f || size.height <= 0f) return@drawWithContent
                    // Directional warm rim light shifting opposite the tilt
                    val lightX = size.width * (0.28f - (rotY.value / maxTiltDegrees.coerceAtLeast(1f)) * 0.28f)
                    val lightY = size.height * (0.14f + (rotX.value / maxTiltDegrees.coerceAtLeast(1f)) * 0.24f)
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                sheenColor.copy(alpha = 0.14f),
                                sheenColor.copy(alpha = 0.03f),
                                Color.Transparent
                            ),
                            center = Offset(lightX, lightY),
                            radius = (size.maxDimension * 0.85f).coerceAtLeast(1f)
                        )
                    )
                    // Whisper-thin top highlight bevel
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                sheenColor.copy(alpha = 0.22f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.08f)
                            )
                        ),
                        style = Stroke(width = 1.dp.toPx()),
                        cornerRadius = CornerRadius(26.dp.toPx(), 26.dp.toPx())
                    )
                },
            content = content
        )
    }
}

/**
 * Coherent 3D Open Linen Journal — English Yatra's signature dimensional motif.
 * Renders a layered cover, fanned ivory pages, directional spine shadow,
 * terracotta ribbon path, and a true perspective-hinged front cover controlled
 * by [openProgress] (0f = closed, 1f = gracefully opened).
 */
@Composable
fun OpenJournal3D(
    openProgress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 148.dp,
    coverColor: Color = YatraColors.heroSurface,
    coverDarkColor: Color = ForestNight,
    pageColor: Color = YatraColors.onHeroSurface,
    accentColor: Color = YatraColors.heroAccent,
    ambientTiltDegrees: Float = 0f
) {
    val density = LocalDensity.current.density
    val progress = openProgress.coerceIn(0f, 1f)
    val coverAngle = -148f * progress
    val onHeroSurface = YatraColors.onHeroSurface

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                rotationX = 16f - (6f * progress)
                rotationY = -8f + ambientTiltDegrees
                cameraDistance = 12f * density
            },
        contentAlignment = Alignment.Center
    ) {
        val bookW = size * 0.62f
        val bookH = size * 0.78f

        // Soft cast shadow beneath the floating journal
        Canvas(
            modifier = Modifier
                .size(width = bookW * 1.65f, height = bookH * 0.34f)
                .align(Alignment.BottomCenter)
        ) {
            if (this.size.width <= 0f || this.size.height <= 0f) return@Canvas
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.34f * (0.65f + 0.35f * progress)),
                        Color.Transparent
                    ),
                    center = Offset(this.size.width / 2f, this.size.height / 2f),
                    radius = (this.size.width * 0.5f).coerceAtLeast(1f)
                )
            )
        }

        // Right-hand back cover + fanned page block
        Box(
            modifier = Modifier
                .size(width = bookW, height = bookH)
                .graphicsLayer {
                    translationX = (bookW.toPx() * 0.22f) * progress
                }
        ) {
            // Back cover bevel
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (this.size.width <= 0f || this.size.height <= 0f) return@Canvas
                val r = 10.dp.toPx()
                // Bottom/right page thickness illusion
                drawRoundRect(
                    color = coverDarkColor,
                    topLeft = Offset(0f, 0f),
                    size = this.size,
                    cornerRadius = CornerRadius(r, r)
                )
                // Stacked warm ivory pages
                val layers = 4
                for (i in layers downTo 1) {
                    val inset = i * 2.2.dp.toPx()
                    val lw = this.size.width - inset
                    val lh = this.size.height - inset * 0.9f
                    if (lw > 0f && lh > 0f) {
                        drawRoundRect(
                            color = pageColor.copy(alpha = 0.72f + (0.06f * (layers - i))),
                            topLeft = Offset(inset * 0.35f, inset * 0.4f),
                            size = Size(lw, lh),
                            cornerRadius = CornerRadius(r * 0.7f, r * 0.7f)
                        )
                    }
                }
                // Top active page
                val pageInset = 4.dp.toPx()
                val pw = this.size.width - pageInset * 1.6f
                val ph = this.size.height - pageInset * 2f
                if (pw > 0f && ph > 0f) {
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFFFFDFA),
                                pageColor,
                                Color(0xFFE5DED1)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(this.size.width, 0f)
                        ),
                        topLeft = Offset(0f, pageInset),
                        size = Size(pw, ph),
                        cornerRadius = CornerRadius(r * 0.65f, r * 0.65f)
                    )
                }
                // Editorial ruled lines & tiny terracotta journey path inside page
                val lineColor = Color(0xFF1C1C1E).copy(alpha = 0.14f)
                for (line in 0..4) {
                    val y = this.size.height * (0.28f + line * 0.105f)
                    drawLine(
                        color = lineColor,
                        start = Offset(this.size.width * 0.16f, y),
                        end = Offset(this.size.width * if (line == 4) 0.56f else 0.78f, y),
                        strokeWidth = 1.4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                // Winding terracotta path ribbon emerging on the page
                val ribbon = Path().apply {
                    moveTo(this@Canvas.size.width * 0.22f, this@Canvas.size.height * 0.78f)
                    cubicTo(
                        this@Canvas.size.width * 0.40f, this@Canvas.size.height * 0.76f,
                        this@Canvas.size.width * 0.42f, this@Canvas.size.height * 0.52f,
                        this@Canvas.size.width * 0.64f, this@Canvas.size.height * 0.22f
                    )
                }
                drawPath(
                    path = ribbon,
                    color = accentColor.copy(alpha = 0.78f * progress),
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                )
                drawCircle(
                    color = accentColor.copy(alpha = 0.9f * progress),
                    radius = 3.2.dp.toPx(),
                    center = Offset(this.size.width * 0.64f, this.size.height * 0.22f)
                )
            }
        }

        // Hinged 3D front cover rotating along the spine
        Box(
            modifier = Modifier
                .size(width = bookW, height = bookH)
                .graphicsLayer {
                    translationX = (bookW.toPx() * 0.22f) * progress
                    transformOrigin = TransformOrigin(0.04f, 0.5f)
                    rotationY = coverAngle
                    cameraDistance = 12f * density
                }
        ) {
            val showingBack = coverAngle <= -90f
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = 10.dp.toPx()
                if (!showingBack) {
                    // Outer linen cover face
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                coverColor,
                                coverDarkColor
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(this.size.width, this.size.height)
                        ),
                        cornerRadius = CornerRadius(r, r)
                    )
                    // Subtle embossed linen spine groove
                    drawLine(
                        color = Color.Black.copy(alpha = 0.28f),
                        start = Offset(this.size.width * 0.13f, 3.dp.toPx()),
                        end = Offset(this.size.width * 0.13f, this.size.height - 3.dp.toPx()),
                        strokeWidth = 2.dp.toPx()
                    )
                    // Delicate terracotta embossed emblem frame
                    drawRoundRect(
                        color = accentColor.copy(alpha = 0.65f),
                        topLeft = Offset(this.size.width * 0.28f, this.size.height * 0.26f),
                        size = Size(this.size.width * 0.50f, this.size.height * 0.44f),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        style = Stroke(width = 1.4.dp.toPx())
                    )
                    // Subtle rim highlight
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            listOf(onHeroSurface.copy(alpha = 0.28f), Color.Transparent)
                        ),
                        cornerRadius = CornerRadius(r, r),
                        style = Stroke(width = 1.dp.toPx())
                    )
                } else {
                    // Inside left open page with warm spine gutter shadow
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFFFFDFA),
                                pageColor,
                                Color(0xFFDFD6C7)
                            ),
                            start = Offset(this.size.width, 0f),
                            end = Offset(0f, 0f)
                        ),
                        cornerRadius = CornerRadius(r * 0.7f, r * 0.7f)
                    )
                    // Delicate terracotta bookmark tassel on left page
                    drawRect(
                        color = accentColor,
                        topLeft = Offset(this.size.width * 0.24f, 0f),
                        size = Size(4.5.dp.toPx(), this.size.height * 0.88f)
                    )
                    // Soft editorial lines
                    val lineColor = Color(0xFF1C1C1E).copy(alpha = 0.14f)
                    for (line in 0..3) {
                        val y = this.size.height * (0.34f + line * 0.11f)
                        drawLine(
                            color = lineColor,
                            start = Offset(this.size.width * 0.40f, y),
                            end = Offset(this.size.width * 0.82f, y),
                            strokeWidth = 1.3.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}

/**
 * Sculptural 3D-tilting achievement medallion with layered metallic rim,
 * soft reflective sweep, and interactive drag-to-tilt inspection.
 */
@Composable
fun DimensionalTrophyMedallion(
    emoji: String,
    unlocked: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 60.dp,
    interactive: Boolean = unlocked
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val density = LocalDensity.current.density
    val scope = rememberCoroutineScope()
    val rotX = remember { Animatable(0f) }
    val rotY = remember { Animatable(0f) }

    val rimOuter = if (unlocked) YatraColors.gold.copy(alpha = 0.86f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
    val rimLight = if (unlocked) YatraColors.heroAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)
    val faceColor = if (unlocked) YatraColors.gold else MaterialTheme.colorScheme.surfaceVariant
    val goldContainerColor = YatraColors.goldContainer
    val goldColor = YatraColors.gold

    val interactiveMod = if (interactive && !reducedMotion) {
        modifier
            .size(size)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        scope.launch {
                            launch { rotX.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow)) }
                            launch { rotY.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow)) }
                        }
                    },
                    onDragCancel = {
                        scope.launch {
                            launch { rotX.animateTo(0f, spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessLow)) }
                            launch { rotY.animateTo(0f, spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessLow)) }
                        }
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        scope.launch {
                            rotY.snapTo((rotY.value + dragAmount.x * 0.6f).coerceIn(-36f, 36f))
                            rotX.snapTo((rotX.value - dragAmount.y * 0.6f).coerceIn(-30f, 30f))
                        }
                    }
                )
            }
            .graphicsLayer {
                rotationX = rotX.value
                rotationY = rotY.value
                cameraDistance = 10f * density
            }
    } else {
        modifier.size(size)
    }

    Box(modifier = interactiveMod, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            if (r <= 0f) return@Canvas
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            // Soft cast extrusion shadow
            drawCircle(
                color = if (unlocked) rimOuter.copy(alpha = 0.45f) else Color.Black.copy(alpha = 0.08f),
                radius = r * 0.96f,
                center = center + Offset(0f, 3.dp.toPx())
            )
            // Beveled outer metallic ring
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(rimLight, faceColor, rimOuter),
                    start = Offset(0f, 0f),
                    end = Offset(this.size.width, this.size.height)
                ),
                radius = r * 0.94f,
                center = center
            )
            // Inner recessed coin face
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        if (unlocked) goldContainerColor else faceColor,
                        if (unlocked) goldColor.copy(alpha = 0.9f) else faceColor.copy(alpha = 0.85f)
                    ),
                    center = Offset(this.size.width * (0.36f - rotY.value / 140f), this.size.height * (0.32f + rotX.value / 140f)),
                    radius = (r * 1.15f).coerceAtLeast(1f)
                ),
                radius = r * 0.78f,
                center = center
            )
            // Subtle inner coin edge ring
            drawCircle(
                color = Color.White.copy(alpha = if (unlocked) 0.45f else 0.14f),
                radius = r * 0.78f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
        }
        Text(
            text = emoji,
            fontSize = (size.value * 0.44f).sp,
            modifier = Modifier.graphicsLayer {
                alpha = if (unlocked) 1f else 0.45f
            }
        )
    }
}

/**
 * Calm botanical & brass particle celebration burst triggered by [triggerKey] changes.
 * Uses warm muted sage, terracotta, and honey-gold sparks — never neon confetti.
 */
@Composable
fun CelebrationParticleBurst(
    triggerKey: Int,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberPrefersReducedMotion()
    if (reducedMotion || triggerKey <= 0) return

    val progress = remember(triggerKey) { Animatable(0f) }
    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(920, easing = FastOutSlowInEasing))
    }

    val burstPalette = listOf(
        MaterialTheme.colorScheme.secondary,
        YatraColors.learningProgress,
        YatraColors.gold,
        MaterialTheme.colorScheme.primary,
        YatraColors.heroAccent
    )
    val particles = remember(triggerKey, burstPalette) {
        val palette = burstPalette
        List(22) { idx ->
            val angle = (idx / 22f) * (2f * PI.toFloat()) + ((idx % 3) * 0.16f)
            val dist = 0.34f + ((idx * 17) % 10) * 0.045f
            val r = 2.5f + ((idx * 7) % 4)
            Triple(angle, dist, palette[idx % palette.size] to r)
        }
    }

    if (progress.value >= 1f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val cx = size.width / 2f
        val cy = size.height * 0.42f
        val maxR = size.minDimension * 0.55f
        val t = progress.value
        val alpha = (1f - t * t).coerceIn(0f, 1f)

        particles.forEach { (angle, dist, style) ->
            val (color, radiusDp) = style
            val reach = maxR * dist * t
            val x = cx + cos(angle) * reach
            val y = cy + sin(angle) * reach + (t * t * 28.dp.toPx()) // gentle gravity
            drawCircle(
                color = color.copy(alpha = alpha * 0.85f),
                radius = radiusDp.dp.toPx() * (1f - t * 0.35f),
                center = Offset(x, y)
            )
        }
    }
}

/**
 * Smooth multi-bar harmonic waveform for Speaking & Listening experiences.
 * Breaths gently when idle/playback active and scales smoothly with live [audioLevel].
 */
@Composable
fun ImmersiveAudioWaveform(
    isActive: Boolean,
    audioLevel: Float = 0f,
    modifier: Modifier = Modifier,
    barCount: Int = 9,
    activeColor: Color = MaterialTheme.colorScheme.secondary,
    idleColor: Color = YatraColors.learningProgress.copy(alpha = 0.45f),
    maxHeight: Dp = 36.dp
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val phase = if (!reducedMotion && isActive) {
        val transition = rememberInfiniteTransition(label = "audio_wave_transition")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "audio_wave_phase"
        ).value
    } else {
        0f
    }

    Row(
        modifier = modifier.height(maxHeight),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until barCount) {
            val bellWeight = 1f - kotlin.math.abs((i - (barCount - 1) / 2f) / ((barCount - 1) / 2f)) * 0.55f
            val waveFactor = if (isActive) {
                val base = 0.28f + 0.28f * ((sin(phase + i * 0.85f) + 1f) / 2f)
                val reactive = (audioLevel.coerceIn(0f, 1f) * 0.62f)
                ((base + reactive) * bellWeight).coerceIn(0.18f, 1f)
            } else {
                (0.18f * bellWeight).coerceAtLeast(0.14f)
            }
            val barHeight by animateFloatAsState(
                targetValue = (maxHeight.value * waveFactor).coerceAtLeast(5f),
                animationSpec = if (reducedMotion) {
                    tween(0)
                } else {
                    tween(durationMillis = if (audioLevel > 0.05f) 85 else 240)
                },
                label = "wave_bar_$i"
            )
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(barHeight.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isActive) activeColor else idleColor)
            )
        }
    }
}

/**
 * Calm undulating editorial typing indicator for Mitra AI Tutor replies.
 */
@Composable
fun EditorialTypingDots(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val transition = rememberInfiniteTransition(label = "editorial_typing")
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { idx ->
            val offset by if (reducedMotion) {
                remember { mutableFloatStateOf(0f) }
            } else {
                transition.animateFloat(
                    initialValue = 0f,
                    targetValue = -5f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 480, delayMillis = idx * 140, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "typing_dot_$idx"
                )
            }
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .graphicsLayer { translationY = offset }
                    .background(color.copy(alpha = 0.78f), CircleShape)
            )
        }
    }
}

/**
 * Alias with the shorter name screens naturally reach for. Delegates to
 * [DimensionalTiltSurface]; tilt follows the press point and springs flat
 * on release. Hero/featured surfaces only — never list rows.
 */
@Composable
fun YatraTiltCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(26.dp),
    containerColor: Color = YatraColors.heroSurface,
    maxTiltDegrees: Float = 8f,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    DimensionalTiltSurface(
        modifier = modifier,
        shape = shape,
        containerColor = containerColor,
        maxTiltDegrees = maxTiltDegrees,
        onClick = onClick,
        content = content
    )
}

/**
 * True 3D flip card (front ↔ back) around the vertical axis with spring
 * physics and a 12×density camera. Content swaps edge-on at 90° so text is
 * never mirrored; the back face is counter-rotated so Gujarati copy reads
 * correctly. Reduced motion swaps instantly with no rotation.
 *
 * Give the card an explicit height (via [modifier]) so front/back do not
 * cause layout jumps mid-flip. TalkBack announces the visible face via
 * [frontLabel]/[backLabel].
 */
@Composable
fun YatraFlipCard(
    modifier: Modifier = Modifier,
    initiallyFlipped: Boolean = false,
    frontLabel: String = "Showing front",
    backLabel: String = "Showing back",
    onFlipChange: ((Boolean) -> Unit)? = null,
    front: @Composable () -> Unit,
    back: @Composable () -> Unit
) {
    var flipped by remember { mutableStateOf(initiallyFlipped) }
    val reducedMotion = rememberPrefersReducedMotion()
    val density = LocalDensity.current.density
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = if (reducedMotion) {
            tween(0)
        } else {
            spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
        },
        label = "yatra_flip_rotation"
    )
    Box(
        modifier = modifier
            .clickable {
                flipped = !flipped
                onFlipChange?.invoke(flipped)
            }
            .semantics { contentDescription = if (flipped) backLabel else frontLabel }
    ) {
        if (reducedMotion) {
            if (flipped) back() else front()
        } else {
            if (rotation <= 90f) {
                Box(
                    modifier = Modifier.graphicsLayer {
                        rotationY = rotation
                        cameraDistance = 12f * density
                    }
                ) {
                    front()
                }
            }
            if (rotation > 90f) {
                Box(
                    modifier = Modifier.graphicsLayer {
                        rotationY = rotation + 180f
                        cameraDistance = 12f * density
                    }
                ) {
                    back()
                }
            }
        }
    }
}

/**
 * "Yatra Pakshi" — English Yatra's original guide companion: a small
 * navigator bird in deep pine with a terracotta traveller's scarf and a
 * champagne beak, drawn entirely with vector Canvas shapes (no assets,
 * no emoji). Gentle 4dp bob when motion is allowed; perfectly still when
 * reduced motion is on. Colors resolve in composable context and are
 * captured as plain values before the non-composable DrawScope runs.
 * Decorative by default — pass [description] only where TalkBack should
 * announce it; it has no click action of its own.
 */
@Composable
fun YatraGuideMascot(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    bodyColor: Color = MaterialTheme.colorScheme.primary,
    bellyColor: Color = YatraColors.onHeroSurface,
    accentColor: Color = MaterialTheme.colorScheme.secondary,
    description: String? = null,
    onTap: (() -> Unit)? = null
) {
    val reducedMotion = rememberPrefersReducedMotion()
    val density = LocalDensity.current.density
    val inkColor = YatraColors.scrim
    val bob by if (reducedMotion) {
        remember { mutableFloatStateOf(0f) }
    } else {
        val transition = rememberInfiniteTransition(label = "mascot_bob")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = -4f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "mascot_bob_y"
        )
    }
    // Interactive hop: a tap makes the guide jump once (spring), then settle.
    // Reduced motion skips the hop entirely and just fires the callback.
    val hop = remember { Animatable(0f) }
    val hopScope = rememberCoroutineScope()
    val tapModifier = if (onTap != null) {
        Modifier.clickable {
            if (!reducedMotion) {
                hopScope.launch {
                    hop.animateTo(-12f, YatraMotion.BouncySpring)
                    hop.animateTo(0f, YatraMotion.GentleSpring)
                }
            }
            onTap.invoke()
        }
    } else {
        Modifier
    }
    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                translationY = (bob + hop.value) * density
                // Playful lean into the hop (max ~4° at hop apex).
                rotationZ = hop.value * 0.35f
            }
            .then(tapModifier)
            .then(if (description != null) Modifier.semantics { contentDescription = description } else Modifier)
    ) {
        val w = this.size.width
        val h = this.size.height
        val u = w / 100f

        // Ground shadow (shrinks/fades as the mascot lifts on bob/hop)
        val lift = (-(bob + hop.value)).coerceIn(0f, 16f)
        drawOval(
            color = accentColor.copy(alpha = (0.16f - lift * 0.006f).coerceAtLeast(0.06f)),
            topLeft = Offset(w * (0.22f + lift * 0.006f), h * 0.86f),
            size = Size(w * 0.56f * (1f - lift * 0.012f), h * 0.08f)
        )
        // Tail feathers (terracotta, lower-left)
        withTransform({ rotate(-24f, Offset(w * 0.30f, h * 0.74f)) }) {
            drawOval(
                color = accentColor,
                topLeft = Offset(w * 0.06f, h * 0.64f),
                size = Size(w * 0.34f, h * 0.14f)
            )
        }
        withTransform({ rotate(14f, Offset(w * 0.32f, h * 0.80f)) }) {
            drawOval(
                color = accentColor.copy(alpha = 0.75f),
                topLeft = Offset(w * 0.08f, h * 0.74f),
                size = Size(w * 0.32f, h * 0.13f)
            )
        }
        // Body + belly
        drawOval(
            color = bodyColor,
            topLeft = Offset(w * 0.24f, h * 0.30f),
            size = Size(w * 0.56f, h * 0.58f)
        )
        drawOval(
            color = bellyColor.copy(alpha = 0.92f),
            topLeft = Offset(w * 0.40f, h * 0.48f),
            size = Size(w * 0.34f, h * 0.36f)
        )
        // Wing
        withTransform({ rotate(-18f, Offset(w * 0.52f, h * 0.58f)) }) {
            drawOval(
                color = accentColor,
                topLeft = Offset(w * 0.34f, h * 0.50f),
                size = Size(w * 0.36f, h * 0.20f)
            )
        }
        // Head
        drawCircle(
            color = bodyColor,
            radius = w * 0.21f,
            center = Offset(w * 0.66f, h * 0.30f)
        )
        // Crest feathers
        drawLine(
            color = accentColor,
            start = Offset(w * 0.62f, h * 0.14f),
            end = Offset(w * 0.56f, h * 0.04f),
            strokeWidth = 3.5f * u,
            cap = StrokeCap.Round
        )
        drawLine(
            color = accentColor.copy(alpha = 0.8f),
            start = Offset(w * 0.68f, h * 0.12f),
            end = Offset(w * 0.66f, h * 0.02f),
            strokeWidth = 3.5f * u,
            cap = StrokeCap.Round
        )
        // Beak
        val beak = Path().apply {
            moveTo(w * 0.84f, h * 0.28f)
            lineTo(w * 0.97f, h * 0.34f)
            lineTo(w * 0.83f, h * 0.40f)
            close()
        }
        drawPath(beak, color = accentColor)
        // Eye + glint
        drawCircle(
            color = inkColor,
            radius = w * 0.035f,
            center = Offset(w * 0.70f, h * 0.28f)
        )
        drawCircle(
            color = bellyColor,
            radius = w * 0.012f,
            center = Offset(w * 0.712f, h * 0.268f)
        )
        // Traveller's scarf arc across the neck + tail
        drawArc(
            color = accentColor,
            startAngle = 15f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(w * 0.47f, h * 0.20f),
            size = Size(w * 0.40f, h * 0.34f),
            style = Stroke(width = 5f * u, cap = StrokeCap.Round)
        )
        drawLine(
            color = accentColor,
            start = Offset(w * 0.52f, h * 0.48f),
            end = Offset(w * 0.40f, h * 0.62f),
            strokeWidth = 5f * u,
            cap = StrokeCap.Round
        )
        // Feet
        drawLine(
            color = accentColor,
            start = Offset(w * 0.46f, h * 0.87f),
            end = Offset(w * 0.46f, h * 0.93f),
            strokeWidth = 3f * u,
            cap = StrokeCap.Round
        )
        drawLine(
            color = accentColor,
            start = Offset(w * 0.62f, h * 0.87f),
            end = Offset(w * 0.62f, h * 0.93f),
            strokeWidth = 3f * u,
            cap = StrokeCap.Round
        )
    }
}

/**
 * Guide speech bubble: mascot beside a paper bubble with a squared
 * top-start corner (the "tail" side). Used for onboarding reactions,
 * empty-state guidance and coach nudges — one voice, everywhere.
 */
@Composable
fun YatraMascotBubble(
    text: String,
    modifier: Modifier = Modifier,
    subtitleGu: String? = null,
    mascotSize: Dp = 54.dp,
    onMascotTap: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        YatraGuideMascot(size = mascotSize, onTap = onMascotTap)
        Surface(
            shape = RoundedCornerShape(
                topStart = YatraRadius.xs,
                topEnd = YatraRadius.card,
                bottomStart = YatraRadius.card,
                bottomEnd = YatraRadius.card
            ),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
            shadowElevation = YatraElevation.raised,
            modifier = Modifier.weight(1f)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!subtitleGu.isNullOrBlank()) {
                    GujaratiText(
                        text = subtitleGu,
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
