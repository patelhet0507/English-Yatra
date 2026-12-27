package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.core.rememberTtsManager
import com.example.data.model.Lesson
import com.example.data.model.QuestionType
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.CelebrationParticleBurst
import com.example.ui.components.GujaratiText
import com.example.ui.components.SpeakerIconButton
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraCircularIconButton
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraGhostButton
import com.example.ui.components.YatraModalDialog
import com.example.ui.components.YatraModalVariant
import com.example.ui.components.YatraMotion
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraRouteRule
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraStamp
import com.example.ui.components.YatraSuccessButton
import com.example.ui.components.YatraTextField
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.components.rememberShakeOffset
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.ReadingSerif
import com.example.ui.theme.TabularMetricStyle
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LessonScreen(
    lesson: Lesson,
    hearts: Long,
    onClose: () -> Unit,
    onMistake: () -> Unit,
    onReport: (String) -> Unit,
    onComplete: (correctCount: Int, totalCount: Int) -> Unit
) {
    BackHandler { onClose() }
    val tts = rememberTtsManager()
    val reducedMotion = rememberPrefersReducedMotion()

    // Stage 0: Concept & Examples, Stage 1: Quiz, Stage 2: Celebration
    var stage by remember { mutableIntStateOf(0) }
    var qIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var earnedXp by remember { mutableIntStateOf(lesson.xpReward) }

    var selectedOption by remember { mutableStateOf("") }
    var textAnswer by remember { mutableStateOf("") }
    val chosenTokens = remember { mutableStateListOf<String>() }
    var checked by remember { mutableStateOf(false) }
    var isCurrentCorrect by remember { mutableStateOf(false) }
    var wrongShakeTrigger by remember { mutableIntStateOf(0) }
    var showReportDialog by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("") }

    fun resetQuestionInput() {
        selectedOption = ""
        textAnswer = ""
        chosenTokens.clear()
        checked = false
        isCurrentCorrect = false
    }

    if (showReportDialog) {
        YatraModalDialog(
            onDismissRequest = { showReportDialog = false },
            title = "Report Content Issue",
            subtitleGu = "પાઠ કે પ્રશ્નમાં રહેલી ભૂલ જણાવો",
            variant = YatraModalVariant.CONFIRMATION,
            icon = Icons.Rounded.Flag,
            confirmText = "Submit Report",
            onConfirm = {
                onReport(reportReason)
                reportReason = ""
                showReportDialog = false
            },
            dismissText = "Cancel",
            onDismissAction = { showReportDialog = false }
        ) {
            YatraTextField(
                value = reportReason,
                onValueChange = { reportReason = it },
                label = "Describe translation/question issue",
                placeholder = "Tell us what looks wrong…",
                minLines = 3,
                singleLine = false,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    val progress = when (stage) {
        0 -> 0.08f
        1 -> (qIndex + if (checked) 1f else 0.2f) / lesson.questions.size.coerceAtLeast(1)
        else -> 1f
    }.coerceIn(0f, 1f)

    YatraAtmosphericBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            // ── Lesson header: close · progress folio · report · hearts ─────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                YatraCircularIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Close lesson",
                    onClick = onClose
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (stage) {
                                0 -> "STAGE 01  ·  READING"
                                1 -> "QUESTION ${(qIndex + 1).toString().padStart(2, '0')} OF ${lesson.questions.size.toString().padStart(2, '0')}"
                                else -> "STAGE 03  ·  COMPLETE"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.5.sp,
                            letterSpacing = 1.1.sp,
                            color = YatraColors.onSurfaceMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            style = TabularMetricStyle,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    AnimatedProgressBar(
                        progress = progress,
                        modifier = Modifier.fillMaxWidth(),
                        height = 4.dp,
                        color = YatraColors.learningProgress,
                        trackColor = YatraColors.learningTrack
                    )
                }
                YatraCircularIconButton(
                    icon = Icons.Rounded.Flag,
                    contentDescription = "Report content issue",
                    onClick = { showReportDialog = true },
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    containerColor = YatraColors.mutedSurface,
                    iconSize = 18.dp
                )
                Surface(
                    shape = RoundedCornerShape(YatraRadius.chip),
                    color = YatraColors.destructiveContainer,
                    border = BorderStroke(YatraStroke.hairline, YatraColors.destructive.copy(alpha = 0.28f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = "Hearts",
                            tint = YatraColors.destructive,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "$hearts",
                            style = TabularMetricStyle,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            HorizontalDivider(color = YatraColors.hairlineBorder)

            val stageState = if (stage == 1) "quiz_$qIndex" else "stage_$stage"

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                AnimatedContent(
                    targetState = stageState,
                    transitionSpec = {
                        if (reducedMotion) {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        } else {
                            (fadeIn(tween(YatraMotion.DurationStandard)) +
                                slideInHorizontally(tween(YatraMotion.DurationStandard)) { it / 10 }) togetherWith
                                (fadeOut(tween(YatraMotion.DurationFast)) +
                                    slideOutHorizontally(tween(YatraMotion.DurationFast)) { -it / 12 })
                        }
                    },
                    label = "lesson_stage_transition"
                ) { _ ->
                    when (stage) {
                        // ── Stage 0: Concept folio ──────────────────────────
                        0 -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = YatraLayout.maxContentWidth)
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = YatraLayout.screenHorizontal, vertical = 22.dp),
                                verticalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    YatraEyebrow("Level ${lesson.levelIndex.toString().padStart(2, '0')}  ·  ${lesson.chapterTitleGu}")
                                    Text(
                                        text = lesson.title,
                                        fontFamily = EditorialSerif,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 36.sp,
                                        lineHeight = 40.sp,
                                        letterSpacing = (-0.45).sp,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    GujaratiText(
                                        text = lesson.titleGu,
                                        fontSize = 17.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                YatraRouteRule()

                                // Concept sheet
                                Surface(
                                    shape = RoundedCornerShape(YatraRadius.card),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                                    shadowElevation = 0.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Concept",
                                                fontFamily = EditorialSerif,
                                                fontSize = 23.sp,
                                                lineHeight = 26.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "સમજૂતી",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        GujaratiText(
                                            text = lesson.conceptGu,
                                            fontSize = 15.5.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(YatraRadius.field),
                                            color = YatraColors.clayWash,
                                            border = BorderStroke(
                                                YatraStroke.hairline,
                                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.24f)
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(androidx.compose.foundation.layout.IntrinsicSize.Min)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .width(3.dp)
                                                        .background(MaterialTheme.colorScheme.secondary)
                                                )
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalAlignment = Alignment.Top
                                                ) {
                                                    Text(
                                                        text = "RULE",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontSize = 9.sp,
                                                        letterSpacing = 1.1.sp,
                                                        color = MaterialTheme.colorScheme.secondary,
                                                        modifier = Modifier.padding(top = 3.dp)
                                                    )
                                                    GujaratiText(
                                                        text = lesson.ruleGu,
                                                        fontSize = 13.5.sp,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Examples list — open editorial entries
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        YatraEyebrow("Practical examples", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            text = "ઉદાહરણો",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    lesson.examples.forEachIndexed { idx, ex ->
                                        Surface(
                                            shape = RoundedCornerShape(YatraRadius.card),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                                            shadowElevation = 0.dp,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Text(
                                                    text = (idx + 1).toString().padStart(2, '0'),
                                                    fontFamily = EditorialSerif,
                                                    fontSize = 18.sp,
                                                    color = MaterialTheme.colorScheme.secondary
                                                )
                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                                ) {
                                                    Text(
                                                        text = ex.english,
                                                        fontFamily = ReadingSerif,
                                                        fontSize = 17.sp,
                                                        lineHeight = 24.sp,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    GujaratiText(
                                                        text = ex.gujarati,
                                                        fontSize = 13.5.sp,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    Text(
                                                        text = ex.pronunciation,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontSize = 11.sp,
                                                        letterSpacing = 0.3.sp,
                                                        color = YatraColors.onSurfaceMuted
                                                    )
                                                }
                                                SpeakerIconButton(
                                                    onClick = { tts.speak(ex.english) },
                                                    contentDescription = "Listen to example"
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(Modifier.height(4.dp))
                                YatraPrimaryButton(
                                    text = "Start Practice Quiz  ·  ${lesson.questions.size} Questions",
                                    onClick = {
                                        resetQuestionInput()
                                        stage = 1
                                    },
                                    height = YatraLayout.buttonHeightHero,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("start_quiz_button")
                                )
                                Spacer(Modifier.height(10.dp))
                            }
                        }

                        // ── Stage 1: Examination quiz ───────────────────────
                        1 -> {
                            val q = lesson.questions[qIndex]
                            val shakeX = rememberShakeOffset(wrongShakeTrigger)
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = YatraLayout.maxContentWidth)
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = YatraLayout.screenHorizontal, vertical = 22.dp),
                                verticalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                // Question header
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        YatraStamp(
                                            text = "${q.type.label}  ·  ${q.type.gujaratiLabel}",
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Row(
                                            verticalAlignment = Alignment.Bottom,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = (qIndex + 1).toString().padStart(2, '0'),
                                                fontFamily = EditorialSerif,
                                                fontSize = 22.sp,
                                                lineHeight = 22.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = " / ${lesson.questions.size.toString().padStart(2, '0')}",
                                                style = TabularMetricStyle,
                                                fontSize = 12.sp,
                                                color = YatraColors.onSurfaceMuted
                                            )
                                        }
                                    }

                                    Text(
                                        text = q.prompt,
                                        fontFamily = EditorialSerif,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 27.sp,
                                        lineHeight = 33.sp,
                                        letterSpacing = (-0.2).sp,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    if (q.gujaratiPrompt.isNotBlank()) {
                                        GujaratiText(
                                            text = q.gujaratiPrompt,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (!q.audioText.isNullOrBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(YatraRadius.card),
                                        color = YatraColors.mutedSurface,
                                        border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                                        shadowElevation = 0.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.GraphicEq,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "LISTENING PROMPT",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontSize = 9.sp,
                                                    letterSpacing = 1.sp,
                                                    color = YatraColors.onSurfaceMuted
                                                )
                                                Text(
                                                    text = "Hear it at natural or slow pace",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            YatraPrimaryButton(
                                                text = "Listen",
                                                onClick = { tts.speak(q.audioText, slow = false) },
                                                leadingIcon = Icons.Rounded.VolumeUp,
                                                height = 44.dp,
                                                fontSize = 13.sp,
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                            YatraSecondaryButton(
                                                text = "Slow",
                                                onClick = { tts.speak(q.audioText, slow = true) },
                                                height = 44.dp,
                                                fontSize = 13.sp,
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                when (q.type) {
                                    QuestionType.SCRAMBLED_WORDS -> {
                                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Surface(
                                                shape = RoundedCornerShape(YatraRadius.field),
                                                color = YatraColors.surfaceSunken,
                                                border = BorderStroke(YatraStroke.hairline, YatraColors.borderStrong),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 88.dp)
                                                    .graphicsLayer { translationX = shakeX }
                                            ) {
                                                Box(
                                                    modifier = Modifier.padding(14.dp),
                                                    contentAlignment = Alignment.CenterStart
                                                ) {
                                                    if (chosenTokens.isEmpty()) {
                                                        Text(
                                                            text = "Tap the words below to build your sentence…",
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            color = YatraColors.onSurfaceMuted
                                                        )
                                                    } else {
                                                        FlowRow(
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            chosenTokens.forEachIndexed { tokenIdx, tok ->
                                                                Surface(
                                                                    onClick = { if (!checked) chosenTokens.removeAt(tokenIdx) },
                                                                    enabled = !checked,
                                                                    shape = RoundedCornerShape(YatraRadius.chip),
                                                                    color = MaterialTheme.colorScheme.primaryContainer,
                                                                    border = BorderStroke(
                                                                        YatraStroke.hairline,
                                                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                                                    )
                                                                ) {
                                                                    Text(
                                                                        text = tok,
                                                                        style = MaterialTheme.typography.labelLarge,
                                                                        fontWeight = FontWeight.SemiBold,
                                                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            YatraEyebrow("Word bank", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                q.scrambledTokens.forEach { token ->
                                                    val isUsed = chosenTokens.count { it == token } >= q.scrambledTokens.count { it == token }
                                                    val tokenInteraction = remember(token) { MutableInteractionSource() }
                                                    Surface(
                                                        onClick = { chosenTokens.add(token) },
                                                        enabled = !checked && !isUsed,
                                                        interactionSource = tokenInteraction,
                                                        shape = RoundedCornerShape(YatraRadius.chip),
                                                        color = MaterialTheme.colorScheme.surface,
                                                        border = BorderStroke(
                                                            YatraStroke.hairline,
                                                            if (isUsed) YatraColors.hairlineBorder.copy(alpha = 0.5f) else YatraColors.borderStrong
                                                        ),
                                                        shadowElevation = 0.dp,
                                                        modifier = Modifier
                                                            .heightIn(min = 48.dp)
                                                            .tactilePressScale(tokenInteraction, pressedScale = 0.96f, enabled = !checked && !isUsed)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = token,
                                                                style = MaterialTheme.typography.labelLarge,
                                                                fontWeight = FontWeight.Medium,
                                                                color = if (isUsed) YatraColors.onSurfaceMuted
                                                                else MaterialTheme.colorScheme.onSurface
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            if (chosenTokens.isNotEmpty() && !checked) {
                                                YatraGhostButton(
                                                    text = "Clear order",
                                                    onClick = { chosenTokens.clear() },
                                                    modifier = Modifier.align(Alignment.Start)
                                                )
                                            }
                                        }
                                    }

                                    QuestionType.WRITE_SENTENCE, QuestionType.PRONUNCIATION -> {
                                        YatraTextField(
                                            value = textAnswer,
                                            onValueChange = { textAnswer = it },
                                            enabled = !checked,
                                            label = if (q.type == QuestionType.PRONUNCIATION) {
                                                "Type after speaking aloud (or practice with mic in Speaking tab)"
                                            } else {
                                                "Write your English answer"
                                            },
                                            placeholder = "Type your sentence…",
                                            minLines = 3,
                                            singleLine = false,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .graphicsLayer { translationX = shakeX }
                                        )
                                    }

                                    else -> {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.graphicsLayer {
                                                translationX = if (checked && !isCurrentCorrect) shakeX else 0f
                                            }
                                        ) {
                                            q.options.forEachIndexed { optIdx, opt ->
                                                val isSelected = selectedOption == opt
                                                val isCorrectOpt = opt.equals(q.correctAnswer, ignoreCase = true)
                                                val targetBg = when {
                                                    checked && isCorrectOpt -> YatraColors.successContainer
                                                    checked && isSelected && !isCorrectOpt -> YatraColors.destructiveContainer
                                                    isSelected -> YatraColors.sageWash
                                                    else -> MaterialTheme.colorScheme.surface
                                                }
                                                val targetBorder = when {
                                                    checked && isCorrectOpt -> YatraColors.success
                                                    checked && isSelected && !isCorrectOpt -> YatraColors.destructive
                                                    isSelected -> MaterialTheme.colorScheme.primary
                                                    else -> YatraColors.hairlineBorder
                                                }
                                                val animatedBg by animateColorAsState(
                                                    targetValue = targetBg,
                                                    animationSpec = tween(YatraMotion.DurationFast),
                                                    label = "opt_bg"
                                                )
                                                val animatedBorder by animateColorAsState(
                                                    targetValue = targetBorder,
                                                    animationSpec = tween(YatraMotion.DurationFast),
                                                    label = "opt_border"
                                                )
                                                val highlighted = isSelected || (checked && isCorrectOpt)
                                                val optInteraction = remember(opt) { MutableInteractionSource() }
                                                Surface(
                                                    onClick = { if (!checked) selectedOption = opt },
                                                    enabled = !checked,
                                                    interactionSource = optInteraction,
                                                    shape = RoundedCornerShape(YatraRadius.field),
                                                    color = animatedBg,
                                                    border = BorderStroke(
                                                        if (highlighted) YatraStroke.selected else YatraStroke.hairline,
                                                        animatedBorder
                                                    ),
                                                    shadowElevation = 0.dp,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .heightIn(min = 56.dp)
                                                        .tactilePressScale(optInteraction, pressedScale = 0.98f, enabled = !checked)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(28.dp)
                                                                .clip(CircleShape)
                                                                .background(
                                                                    if (highlighted) animatedBorder.copy(alpha = 0.14f)
                                                                    else YatraColors.mutedSurface
                                                                ),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = ('A' + optIdx).toString(),
                                                                fontFamily = EditorialSerif,
                                                                fontSize = 15.sp,
                                                                color = if (highlighted) animatedBorder
                                                                else MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                        Text(
                                                            text = opt,
                                                            style = MaterialTheme.typography.bodyLarge,
                                                            fontWeight = if (highlighted) FontWeight.SemiBold else FontWeight.Normal,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        if (checked && isCorrectOpt) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.CheckCircle,
                                                                contentDescription = "Correct option",
                                                                tint = YatraColors.success,
                                                                modifier = Modifier.size(20.dp)
                                                            )
                                                        } else if (checked && isSelected && !isCorrectOpt) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.ErrorOutline,
                                                                contentDescription = "Incorrect option",
                                                                tint = YatraColors.destructive,
                                                                modifier = Modifier.size(20.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                AnimatedVisibility(visible = checked) {
                                    Surface(
                                        shape = RoundedCornerShape(YatraRadius.card),
                                        color = if (isCurrentCorrect) YatraColors.successContainer else YatraColors.destructiveContainer,
                                        border = BorderStroke(
                                            YatraStroke.hairline,
                                            if (isCurrentCorrect) YatraColors.success.copy(alpha = 0.4f)
                                            else YatraColors.destructive.copy(alpha = 0.4f)
                                        ),
                                        shadowElevation = 0.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (isCurrentCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                                    contentDescription = null,
                                                    tint = if (isCurrentCorrect) YatraColors.success else YatraColors.destructive,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                                Text(
                                                    text = if (isCurrentCorrect) "Correct  ·  શાબાશ!" else "Not quite  ·  Answer: ${q.correctAnswer}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (isCurrentCorrect) YatraColors.onSuccessContainer else YatraColors.onDestructiveContainer
                                                )
                                            }
                                            GujaratiText(
                                                text = q.explanationGu,
                                                fontSize = 13.5.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(2.dp))
                                val canCheck = when (q.type) {
                                    QuestionType.SCRAMBLED_WORDS -> chosenTokens.isNotEmpty()
                                    QuestionType.WRITE_SENTENCE, QuestionType.PRONUNCIATION -> textAnswer.isNotBlank()
                                    else -> selectedOption.isNotBlank()
                                }

                                if (!checked) {
                                    YatraPrimaryButton(
                                        text = "Check Answer  ·  તપાસો",
                                        onClick = {
                                            val userAns = when (q.type) {
                                                QuestionType.SCRAMBLED_WORDS -> chosenTokens.joinToString(" ").trim()
                                                QuestionType.WRITE_SENTENCE, QuestionType.PRONUNCIATION -> textAnswer.trim()
                                                else -> selectedOption.trim()
                                            }
                                            val normalize: (String) -> String = { s ->
                                                s.lowercase().replace(Regex("[^a-z0-9\\u0A80-\\u0AFF ]"), "").trim()
                                            }
                                            val normUser = normalize(userAns)
                                            val normTarget = normalize(q.correctAnswer)
                                            isCurrentCorrect = when (q.type) {
                                                QuestionType.WRITE_SENTENCE ->
                                                    normUser.contains(normTarget) || q.acceptedAlternatives.any { normUser.contains(normalize(it)) } || normUser.split(" ").size >= 3
                                                QuestionType.PRONUNCIATION ->
                                                    normUser.isNotBlank() && (normUser.contains(normTarget.take(6)) || normUser == normTarget)
                                                else ->
                                                    normUser == normTarget || q.acceptedAlternatives.any { normalize(it) == normUser }
                                            }
                                            if (isCurrentCorrect) {
                                                correctCount++
                                            } else {
                                                wrongShakeTrigger++
                                                onMistake()
                                            }
                                            checked = true
                                        },
                                        enabled = canCheck,
                                        height = YatraLayout.buttonHeightHero,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("check_answer_button")
                                    )
                                } else {
                                    val nextAction = {
                                        if (qIndex < lesson.questions.lastIndex) {
                                            qIndex++
                                            resetQuestionInput()
                                        } else {
                                            val perfect = correctCount == lesson.questions.size
                                            earnedXp = lesson.xpReward + (if (perfect) 15 else 0) + (correctCount * 2)
                                            onComplete(correctCount, lesson.questions.size)
                                            stage = 2
                                        }
                                    }
                                    val nextLabel = if (qIndex < lesson.questions.lastIndex) "Next Question  ·  આગળ" else "Finish Lesson"
                                    val nextModifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("next_question_button")
                                    if (isCurrentCorrect) {
                                        YatraSuccessButton(
                                            text = nextLabel,
                                            onClick = nextAction,
                                            height = YatraLayout.buttonHeightHero,
                                            modifier = nextModifier
                                        )
                                    } else {
                                        YatraPrimaryButton(
                                            text = nextLabel,
                                            onClick = nextAction,
                                            height = YatraLayout.buttonHeightHero,
                                            modifier = nextModifier
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                            }
                        }

                        // ── Stage 2: Celebration page ───────────────────────
                        else -> {
                            val pct = if (lesson.questions.isNotEmpty()) (correctCount * 100) / lesson.questions.size else 100
                            val trophyScale = remember { Animatable(if (reducedMotion) 1f else 0.72f) }
                            LaunchedEffect(reducedMotion) {
                                if (!reducedMotion) {
                                    trophyScale.animateTo(1f, YatraMotion.BouncySpring)
                                }
                            }
                            val context = LocalContext.current
                            val isPreview = LocalInspectionMode.current
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 540.dp)
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = YatraLayout.screenHorizontal, vertical = 26.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                YatraEyebrow("Lesson complete  ·  આજની યાત્રા પૂર્ણ", color = MaterialTheme.colorScheme.secondary)

                                Box(
                                    modifier = Modifier.size(236.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(YatraRadius.hero),
                                        color = YatraColors.clayWash,
                                        border = BorderStroke(
                                            YatraStroke.hairline,
                                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)
                                        ),
                                        shadowElevation = 0.dp,
                                        modifier = Modifier.size(212.dp)
                                    ) {}
                                    val imgModifier = Modifier
                                        .size(196.dp)
                                        .graphicsLayer {
                                            scaleX = trophyScale.value
                                            scaleY = trophyScale.value
                                        }
                                        .clip(RoundedCornerShape(YatraRadius.hero))
                                    if (isPreview) {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_trophy_celebration),
                                            contentDescription = "Lesson completed celebration",
                                            contentScale = ContentScale.Crop,
                                            modifier = imgModifier
                                        )
                                    } else {
                                        AsyncImage(
                                            model = ImageRequest.Builder(context)
                                                .data(R.drawable.img_trophy_celebration)
                                                .crossfade(true)
                                                .build(),
                                            contentDescription = "Lesson completed celebration",
                                            contentScale = ContentScale.Crop,
                                            modifier = imgModifier
                                        )
                                    }
                                    CelebrationParticleBurst(
                                        triggerKey = 1,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Lesson complete.",
                                        fontFamily = EditorialSerif,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 36.sp,
                                        lineHeight = 40.sp,
                                        letterSpacing = (-0.4).sp,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        textAlign = TextAlign.Center
                                    )
                                    GujaratiText(
                                        text = "શાબાશ! તમે '${lesson.titleGu}' પૂર્ણ કર્યું.",
                                        fontSize = 15.5.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                YatraRouteRule(modifier = Modifier.width(150.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(YatraRadius.card),
                                        color = YatraColors.clayWash,
                                        border = BorderStroke(
                                            YatraStroke.hairline,
                                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)
                                        ),
                                        shadowElevation = 0.dp,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 16.dp, horizontal = 12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = "+$earnedXp",
                                                fontFamily = EditorialSerif,
                                                fontSize = 32.sp,
                                                lineHeight = 34.sp,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                            Text(
                                                text = "XP EARNED",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 9.5.sp,
                                                letterSpacing = 1.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(YatraRadius.card),
                                        color = YatraColors.sageWash,
                                        border = BorderStroke(
                                            YatraStroke.hairline,
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                        ),
                                        shadowElevation = 0.dp,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 16.dp, horizontal = 12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = "$pct%",
                                                fontFamily = EditorialSerif,
                                                fontSize = 32.sp,
                                                lineHeight = 34.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "ACCURACY",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 9.5.sp,
                                                letterSpacing = 1.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = "$correctCount of ${lesson.questions.size} answers correct  ·  ${lesson.title}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    fontStyle = FontStyle.Italic,
                                    fontFamily = ReadingSerif
                                )

                                Spacer(Modifier.height(4.dp))
                                YatraPrimaryButton(
                                    text = "Continue Journey  ·  આગળ વધો",
                                    onClick = onClose,
                                    height = YatraLayout.buttonHeightHero,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
