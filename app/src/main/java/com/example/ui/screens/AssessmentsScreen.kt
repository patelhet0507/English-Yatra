package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VolumeUp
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.core.rememberTtsManager
import com.example.data.curriculum.AssessmentsAndBadgesData
import com.example.data.model.AssessmentDef
import com.example.data.model.AssessmentRecord
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.GujaratiText
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraCard
import com.example.ui.components.YatraMotion
import com.example.ui.components.YatraPillBadge
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraSuccessButton
import com.example.ui.components.YatraTopBar
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.components.rememberShakeOffset
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.HeartCoral
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TabularMetricStyle
import com.example.ui.theme.XpGold
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import kotlin.math.roundToInt

@Composable
fun AssessmentsScreen(
    records: List<AssessmentRecord>,
    initialLevelFilter: Int? = null,
    onRecordAssessment: (type: String, levelIndex: Int, score: Int, passed: Boolean, correctCount: Int, totalCount: Int, weakAreas: List<String>) -> Unit,
    onBack: () -> Unit
) {
    var activeAssessment by remember {
        mutableStateOf(
            if (initialLevelFilter != null) {
                AssessmentsAndBadgesData.assessments.firstOrNull {
                    it.type == "level_exam" && it.levelIndex == initialLevelFilter
                }
            } else null
        )
    }
    val reducedMotion = rememberPrefersReducedMotion()

    BackHandler {
        if (activeAssessment != null) {
            activeAssessment = null
        } else {
            onBack()
        }
    }

    YatraAtmosphericBackground {
        AnimatedContent(
            targetState = activeAssessment,
            transitionSpec = {
                if (reducedMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    fadeIn(tween(YatraMotion.DurationStandard)) togetherWith fadeOut(tween(YatraMotion.DurationFast))
                }
            },
            label = "assessments_mode",
            modifier = Modifier.fillMaxSize()
        ) { current ->
            if (current != null) {
                AssessmentQuizRunner(
                    assessment = current,
                    onFinish = { score, passed, correct, total, weakAreas ->
                        onRecordAssessment(current.type, current.levelIndex, score, passed, correct, total, weakAreas)
                    },
                    onExit = { activeAssessment = null }
                )
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    YatraTopBar(
                        title = "Tests & Placement",
                        subtitleGu = "કસોટીઓ અને સ્તર પરીક્ષાઓ",
                        onBack = onBack,
                        backTestTag = "assessments_back_button",
                        leadingIcon = Icons.Rounded.Assignment
                    )

                    BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        val useTwoCol = maxWidth >= 680.dp
                        val allDefs = AssessmentsAndBadgesData.assessments
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = if (useTwoCol) YatraLayout.maxWideWidth else YatraLayout.maxContentWidth),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (useTwoCol) {
                                val pairs = allDefs.chunked(2)
                                items(pairs, key = { row -> row.joinToString("_") { it.id } }) { rowDefs ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        rowDefs.forEach { def ->
                                            val bestRecord = records
                                                .filter { it.assessmentType == def.type && it.levelIndex.toInt() == def.levelIndex }
                                                .maxByOrNull { it.score }
                                            Box(modifier = Modifier.weight(1f)) {
                                                AssessmentOverviewCard(
                                                    def = def,
                                                    bestRecord = bestRecord,
                                                    onStart = { activeAssessment = def }
                                                )
                                            }
                                        }
                                        if (rowDefs.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            } else {
                                items(allDefs, key = { it.id }) { def ->
                                    val bestRecord = records
                                        .filter { it.assessmentType == def.type && it.levelIndex.toInt() == def.levelIndex }
                                        .maxByOrNull { it.score }
                                    AssessmentOverviewCard(
                                        def = def,
                                        bestRecord = bestRecord,
                                        onStart = { activeAssessment = def }
                                    )
                                }
                            }

                        if (records.isNotEmpty()) {
                            item {
                                Spacer(Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "Recent Attempts",
                                        fontFamily = FredokaDisplay,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            items(records.take(10), key = { it.id.ifBlank { "${it.assessmentType}_${it.score}_${it.createdAt}" } }) { rec ->
                                YatraCard(
                                    shape = RoundedCornerShape(16.dp),
                                    contentPadding = PaddingValues(14.dp),
                                    shadowElevation = 0.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = rec.assessmentType.replace('_', ' ').replaceFirstChar { it.uppercase() } +
                                                    if (rec.assessmentType == "level_exam") " (Level ${rec.levelIndex})" else "",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "${rec.correctCount}/${rec.totalCount} correct" +
                                                    if (rec.weakAreas.isNotEmpty()) " • Focus: ${rec.weakAreas.joinToString()}" else "",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (rec.passed) SuccessContainer else MaterialTheme.colorScheme.errorContainer
                                        ) {
                                            Text(
                                                text = "${rec.score}%",
                                                style = TabularMetricStyle,
                                                fontSize = 13.sp,
                                                color = if (rec.passed) SuccessGreen else MaterialTheme.colorScheme.onErrorContainer,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
}

@Composable
private fun AssessmentOverviewCard(
    def: AssessmentDef,
    bestRecord: AssessmentRecord?,
    onStart: () -> Unit
) {
    YatraCard(
        onClick = onStart,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("assessment_card_${def.id}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (bestRecord?.passed == true) SuccessContainer else MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (bestRecord?.passed == true) Icons.Rounded.CheckCircle else Icons.Rounded.Assignment,
                                contentDescription = null,
                                tint = if (bestRecord?.passed == true) SuccessGreen else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            def.title,
                            fontFamily = FredokaDisplay,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        GujaratiText(
                            def.titleGu,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                if (bestRecord != null) {
                    YatraPillBadge(
                        text = "Best: ${bestRecord.score}%",
                        containerColor = if (bestRecord.passed) SuccessContainer else MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = if (bestRecord.passed) SuccessGreen else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            GujaratiText(def.descriptionGu, fontSize = 13.sp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${def.questions.size} Qs • Pass ${def.passingScore}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                YatraPrimaryButton(
                    text = if (bestRecord == null) "Start" else "Retake",
                    onClick = onStart,
                    leadingIcon = Icons.Rounded.PlayArrow,
                    height = YatraLayout.buttonHeightCompact,
                    modifier = Modifier.testTag("start_assessment_${def.id}")
                )
            }
        }
    }
}

@Composable
private fun AssessmentQuizRunner(
    assessment: AssessmentDef,
    onFinish: (score: Int, passed: Boolean, correctCount: Int, totalCount: Int, weakAreas: List<String>) -> Unit,
    onExit: () -> Unit
) {
    val tts = rememberTtsManager()
    val reducedMotion = rememberPrefersReducedMotion()
    var qIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var checked by remember { mutableStateOf(false) }
    var correctCount by remember { mutableIntStateOf(0) }
    val missedSkills = remember { mutableStateListOf<String>() }
    var finished by remember { mutableStateOf(false) }
    var savedOnce by remember { mutableStateOf(false) }
    var wrongShakeTrigger by remember { mutableIntStateOf(0) }

    val total = assessment.questions.size.coerceAtLeast(1)

    if (finished) {
        val score = ((correctCount * 100) / total).coerceIn(0, 100)
        val passed = score >= assessment.passingScore
        val weakAreas = missedSkills.distinct()
        var celebrate by remember { mutableStateOf(reducedMotion) }
        LaunchedEffect(Unit) { celebrate = true }
        val trophyScale by animateFloatAsState(
            targetValue = if (celebrate) 1f else 0.72f,
            animationSpec = YatraMotion.BouncySpring,
            label = "assessment_trophy_scale"
        )

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            YatraTopBar(
                title = "Assessment Result",
                onBack = onExit
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val trophyModifier = Modifier
                    .size(160.dp)
                    .graphicsLayer {
                        scaleX = trophyScale
                        scaleY = trophyScale
                    }
                    .clip(RoundedCornerShape(28.dp))
                if (LocalInspectionMode.current) {
                    Image(
                        painter = painterResource(id = R.drawable.img_trophy_celebration),
                        contentDescription = "Assessment celebration banner",
                        contentScale = ContentScale.Crop,
                        modifier = trophyModifier
                    )
                } else {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(R.drawable.img_trophy_celebration)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Assessment celebration banner",
                        contentScale = ContentScale.Crop,
                        modifier = trophyModifier
                    )
                }
                Text(
                    text = if (passed) "Passed! શાબાશ!" else "Good Try! ફરી પ્રયાસ કરો",
                    fontFamily = FredokaDisplay,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (passed) SuccessGreen else MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center
                )
                YatraCard(
                    containerColor = if (passed) SuccessContainer else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    borderColor = if (passed) SuccessGreen.copy(alpha = 0.5f) else YatraColors.hairlineBorder,
                    contentPadding = PaddingValues(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 480.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("$score%", style = TabularMetricStyle, fontSize = 42.sp)
                        Text(
                            "$correctCount of $total correct • Passing: ${assessment.passingScore}%",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = if (passed) "+40 XP Earned" else "+15 Practice XP Earned",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = XpGold
                        )
                    }
                }

                if (weakAreas.isNotEmpty()) {
                    YatraCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 480.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = HeartCoral)
                                Spacer(Modifier.width(8.dp))
                                Text("Areas to Practice", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            GujaratiText(
                                "આ વિષયોનો વધુ અભ્યાસ કરો: ${weakAreas.joinToString(", ")}",
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 480.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    YatraSecondaryButton(
                        text = "Retry",
                        onClick = {
                            qIndex = 0
                            selectedOption = null
                            checked = false
                            correctCount = 0
                            missedSkills.clear()
                            finished = false
                            savedOnce = false
                        },
                        leadingIcon = Icons.Rounded.Refresh,
                        modifier = Modifier.weight(1f)
                    )
                    YatraPrimaryButton(
                        text = "Done",
                        onClick = onExit,
                        height = YatraLayout.buttonHeightCompact,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("assessment_done_button")
                    )
                }
            }
        }
        return
    }

    val currentQ = assessment.questions[qIndex]
    val isCorrect = selectedOption == currentQ.correctAnswer

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        YatraTopBar(
            title = assessment.title,
            subtitleGu = "Question ${qIndex + 1} of $total",
            onBack = onExit
        )
        AnimatedProgressBar(
            progress = (qIndex + 1).toFloat() / total.toFloat(),
            height = 7.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )

        AnimatedContent(
            targetState = qIndex,
            transitionSpec = {
                if (reducedMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    (slideInHorizontally(tween(YatraMotion.DurationStandard, easing = YatraMotion.StandardEase)) { it / 5 } + fadeIn()) togetherWith
                        (slideOutHorizontally(tween(YatraMotion.DurationFast)) { -it / 6 } + fadeOut())
                }
            },
            label = "assessment_question_transition",
            modifier = Modifier.weight(1f)
        ) { activeIdx ->
            val q = assessment.questions[activeIdx]
            val shakeOffset = rememberShakeOffset(wrongShakeTrigger)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "${q.type.label} • ${q.skillTag}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Text(q.prompt, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                if (q.gujaratiPrompt.isNotBlank()) {
                    GujaratiText(q.gujaratiPrompt, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                }

                if (!q.audioText.isNullOrBlank()) {
                    YatraSecondaryButton(
                        text = "Listen",
                        onClick = { tts.speak(q.audioText) },
                        leadingIcon = Icons.Rounded.VolumeUp
                    )
                }

                Spacer(Modifier.height(4.dp))

                q.options.forEach { option ->
                    val selected = selectedOption == option
                    val borderColor by animateColorAsState(
                        targetValue = when {
                            checked && option == q.correctAnswer -> SuccessGreen
                            checked && selected && !isCorrect -> HeartCoral
                            selected -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.72f)
                        },
                        label = "assessment_opt_border"
                    )
                    val bgColor by animateColorAsState(
                        targetValue = when {
                            checked && option == q.correctAnswer -> SuccessContainer
                            checked && selected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                            selected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            else -> MaterialTheme.colorScheme.surface
                        },
                        label = "assessment_opt_bg"
                    )
                    val optInteraction = remember(option) { MutableInteractionSource() }
                    Surface(
                        onClick = { if (!checked) selectedOption = option },
                        interactionSource = optInteraction,
                        shape = RoundedCornerShape(16.dp),
                        color = bgColor,
                        border = BorderStroke(if (selected || (checked && option == q.correctAnswer)) 2.dp else 1.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .tactilePressScale(optInteraction, pressedScale = 0.98f, enabled = !checked)
                            .then(
                                if (checked && selected && !isCorrect) {
                                    Modifier.offset { IntOffset(shakeOffset.roundToInt(), 0) }
                                } else {
                                    Modifier
                                }
                            )
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                        )
                    }
                }

                AnimatedVisibility(visible = checked) {
                    YatraCard(
                        containerColor = if (isCorrect) SuccessContainer else MaterialTheme.colorScheme.errorContainer,
                        borderColor = if (isCorrect) SuccessGreen.copy(alpha = 0.5f) else HeartCoral.copy(alpha = 0.5f),
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isCorrect) "Correct! સાચો જવાબ" else "Answer: ${q.correctAnswer}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isCorrect) SuccessGreen else MaterialTheme.colorScheme.onErrorContainer
                            )
                            GujaratiText(q.explanationGu, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                if (!checked) {
                    YatraPrimaryButton(
                        text = "Check Answer",
                        onClick = {
                            checked = true
                            if (selectedOption == currentQ.correctAnswer) {
                                correctCount++
                            } else {
                                missedSkills.add(currentQ.skillTag)
                                wrongShakeTrigger++
                            }
                        },
                        enabled = selectedOption != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .testTag("assessment_check_button")
                    )
                } else {
                    val nextLabel = if (qIndex < total - 1) "Next Question" else "See Results"
                    val onNext: () -> Unit = {
                        if (qIndex < total - 1) {
                            qIndex++
                            selectedOption = null
                            checked = false
                        } else {
                            val score = ((correctCount * 100) / total).coerceIn(0, 100)
                            val passed = score >= assessment.passingScore
                            if (!savedOnce) {
                                savedOnce = true
                                onFinish(score, passed, correctCount, total, missedSkills.distinct())
                            }
                            finished = true
                        }
                    }
                    if (isCorrect) {
                        YatraSuccessButton(
                            text = nextLabel,
                            onClick = onNext,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 640.dp)
                                .testTag("assessment_next_button")
                        )
                    } else {
                        YatraPrimaryButton(
                            text = nextLabel,
                            onClick = onNext,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 640.dp)
                                .testTag("assessment_next_button")
                        )
                    }
                }
            }
        }
    }
}
