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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.rememberTtsManager
import com.example.data.curriculum.AssessmentsAndBadgesData
import com.example.data.model.AssessmentDef
import com.example.data.model.AssessmentRecord
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.GujaratiText
import com.example.ui.components.YatraCard
import com.example.ui.components.YatraMotion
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
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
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

                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 720.dp),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(AssessmentsAndBadgesData.assessments, key = { it.id }) { def ->
                            val bestRecord = records
                                .filter { it.assessmentType == def.type && it.levelIndex.toInt() == def.levelIndex }
                                .maxByOrNull { it.score }

                            YatraCard(
                                onClick = { activeAssessment = def },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("assessment_card_${def.id}")
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = if (bestRecord.passed) SuccessContainer else MaterialTheme.colorScheme.secondaryContainer
                                            ) {
                                                Text(
                                                    text = "Best: ${bestRecord.score}%",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (bestRecord.passed) SuccessGreen else MaterialTheme.colorScheme.onSecondaryContainer,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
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
                                        Button(
                                            onClick = { activeAssessment = def },
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("start_assessment_${def.id}")
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(if (bestRecord == null) "Start" else "Retake", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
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
                                    shadowElevation = 1.dp,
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
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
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
                Image(
                    painter = painterResource(id = R.drawable.img_trophy_celebration),
                    contentDescription = "Assessment celebration banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(160.dp)
                        .graphicsLayer {
                            scaleX = trophyScale
                            scaleY = trophyScale
                        }
                        .clip(RoundedCornerShape(28.dp))
                )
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
                    borderColor = if (passed) SuccessGreen.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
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
                    OutlinedButton(
                        onClick = {
                            qIndex = 0
                            selectedOption = null
                            checked = false
                            correctCount = 0
                            missedSkills.clear()
                            finished = false
                            savedOnce = false
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Retry")
                    }
                    Button(
                        onClick = onExit,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("assessment_done_button")
                    ) {
                        Text("Done", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    val currentQ = assessment.questions[qIndex]
    val isCorrect = selectedOption == currentQ.correctAnswer

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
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
                    OutlinedButton(
                        onClick = { tts.speak(q.audioText) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = "Play audio prompt")
                        Spacer(Modifier.width(8.dp))
                        Text("Listen")
                    }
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
                val ctaInteraction = remember { MutableInteractionSource() }
                if (!checked) {
                    Button(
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
                        interactionSource = ctaInteraction,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .height(52.dp)
                            .tactilePressScale(ctaInteraction, enabled = selectedOption != null)
                            .testTag("assessment_check_button")
                    ) {
                        Text("Check Answer", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = {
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
                        },
                        interactionSource = ctaInteraction,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCorrect) SuccessGreen else MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .height(52.dp)
                            .tactilePressScale(ctaInteraction)
                            .testTag("assessment_next_button")
                    ) {
                        Text(
                            if (qIndex < total - 1) "Next Question" else "See Results",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
