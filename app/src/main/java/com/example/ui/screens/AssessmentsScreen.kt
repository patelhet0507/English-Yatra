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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.ui.components.SectionHeader
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraCard
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraMotion
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraRouteRule
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraStamp
import com.example.ui.components.YatraSuccessButton
import com.example.ui.components.YatraTopBar
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.components.rememberShakeOffset
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.ReadingSerif
import com.example.ui.theme.TabularMetricStyle
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraSpacing
import com.example.ui.theme.YatraStroke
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
                                .widthIn(max = if (useTwoCol) YatraLayout.maxWideWidth else YatraLayout.maxContentWidth)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = YatraLayout.screenHorizontal, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(PaperGap)
                        ) {
                            item(key = "examination_hall_header") {
                                ExaminationHallHeader(allDefs = allDefs, records = records)
                            }

                            if (useTwoCol) {
                                val pairs = allDefs.chunked(2)
                                items(pairs, key = { row -> row.joinToString("_") { it.id } }) { rowDefs ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(IntrinsicSize.Min),
                                        horizontalArrangement = Arrangement.spacedBy(PaperGap)
                                    ) {
                                        rowDefs.forEach { def ->
                                            val bestRecord = records
                                                .filter { it.assessmentType == def.type && it.levelIndex.toInt() == def.levelIndex }
                                                .maxByOrNull { it.score }
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                            ) {
                                                AssessmentOverviewCard(
                                                    def = def,
                                                    paperNumber = allDefs.indexOf(def) + 1,
                                                    bestRecord = bestRecord,
                                                    onStart = { activeAssessment = def },
                                                    modifier = Modifier.fillMaxHeight()
                                                )
                                            }
                                        }
                                        if (rowDefs.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            } else {
                                itemsIndexed(allDefs, key = { _, def -> def.id }) { idx, def ->
                                    val bestRecord = records
                                        .filter { it.assessmentType == def.type && it.levelIndex.toInt() == def.levelIndex }
                                        .maxByOrNull { it.score }
                                    AssessmentOverviewCard(
                                        def = def,
                                        paperNumber = idx + 1,
                                        bestRecord = bestRecord,
                                        onStart = { activeAssessment = def }
                                    )
                                }
                            }

                            if (records.isNotEmpty()) {
                                item(key = "recent_attempts_rule") {
                                    YatraRouteRule(modifier = Modifier.padding(top = 8.dp))
                                }
                                item(key = "recent_attempts_header") {
                                    SectionHeader(
                                        title = "Recent Attempts",
                                        subtitleGu = "તમારા તાજેતરના પરિણામોની નોંધ",
                                        eyebrow = "Result ledger"
                                    )
                                }
                                itemsIndexed(
                                    items = records.take(10),
                                    key = { _, rec -> rec.id.ifBlank { "${rec.assessmentType}_${rec.score}_${rec.createdAt}" } }
                                ) { idx, rec ->
                                    AssessmentLedgerRow(index = idx, rec = rec)
                                }
                            }

                            item(key = "examination_hall_bottom_space") {
                                Spacer(Modifier.height(12.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

private val PaperGap = 12.dp

private fun paperKindLabel(def: AssessmentDef): String = when (def.type) {
    "placement" -> "Placement paper"
    "level_exam" -> "Level exam"
    else -> def.type.replace('_', ' ').replaceFirstChar { it.uppercase() } + " paper"
}

@Composable
private fun ExaminationHallHeader(
    allDefs: List<AssessmentDef>,
    records: List<AssessmentRecord>
) {
    val passedPapers = allDefs.count { def ->
        records.any {
            it.assessmentType == def.type && it.levelIndex.toInt() == def.levelIndex && it.passed
        }
    }
    val attemptedPapers = allDefs.count { def ->
        records.any { it.assessmentType == def.type && it.levelIndex.toInt() == def.levelIndex }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                YatraEyebrow("Examination Hall")
                Text(
                    text = "Choose your paper",
                    fontFamily = EditorialSerif,
                    fontSize = 27.sp,
                    lineHeight = 31.sp,
                    letterSpacing = (-0.2).sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                GujaratiText(
                    text = "તમારી કસોટી પસંદ કરો અને પરીક્ષા આપો",
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$passedPapers",
                        fontFamily = EditorialSerif,
                        fontSize = 30.sp,
                        lineHeight = 32.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = " / ${allDefs.size}",
                        fontFamily = EditorialSerif,
                        fontSize = 19.sp,
                        lineHeight = 24.sp,
                        color = YatraColors.onSurfaceMuted,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
                Text(
                    text = "PAPERS PASSED",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.1.sp,
                    color = YatraColors.onSurfaceMuted,
                    maxLines = 1
                )
            }
        }
        AnimatedProgressBar(
            progress = if (allDefs.isEmpty()) 0f else passedPapers.toFloat() / allDefs.size.toFloat(),
            height = 4.dp,
            color = YatraColors.learningProgress,
            trackColor = YatraColors.learningTrack,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = if (attemptedPapers == 0) {
                "No paper attempted yet — begin with the placement test."
            } else {
                "$attemptedPapers of ${allDefs.size} papers attempted"
            },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AssessmentOverviewCard(
    def: AssessmentDef,
    paperNumber: Int,
    bestRecord: AssessmentRecord?,
    onStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val attempted = bestRecord != null
    val passed = bestRecord?.passed == true
    val sealContainer = when {
        !attempted -> YatraColors.mutedSurface
        passed -> YatraColors.successContainer
        else -> YatraColors.destructiveContainer
    }
    val sealContent = when {
        !attempted -> MaterialTheme.colorScheme.onSurfaceVariant
        passed -> YatraColors.success
        else -> YatraColors.destructive
    }
    val sealText = when {
        !attempted -> "Not taken"
        passed -> "Passed"
        else -> "Failed"
    }
    val sealBorder = when {
        !attempted -> YatraColors.borderStrong
        passed -> YatraColors.success.copy(alpha = 0.45f)
        else -> YatraColors.destructive.copy(alpha = 0.45f)
    }
    val accent = if (passed) YatraColors.success else MaterialTheme.colorScheme.secondary

    YatraCard(
        onClick = onStart,
        shape = RoundedCornerShape(YatraRadius.card),
        containerColor = MaterialTheme.colorScheme.surface,
        borderColor = if (passed) YatraColors.success.copy(alpha = 0.45f) else YatraColors.hairlineBorder,
        borderWidth = YatraStroke.hairline,
        contentPadding = PaddingValues(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("assessment_card_${def.id}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(YatraRadius.stamp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = paperNumber.toString().padStart(2, '0'),
                        fontFamily = EditorialSerif,
                        fontSize = 19.sp,
                        lineHeight = 21.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Text(
                    text = paperKindLabel(def).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.1.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                YatraStamp(
                    text = sealText,
                    containerColor = sealContainer,
                    contentColor = sealContent,
                    borderColor = sealBorder
                )
            }

            Text(
                text = def.title,
                fontFamily = EditorialSerif,
                fontSize = 22.sp,
                lineHeight = 26.sp,
                letterSpacing = (-0.15).sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            GujaratiText(
                text = def.titleGu,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium,
                maxLines = 2
            )
            GujaratiText(
                text = def.descriptionGu,
                fontSize = 12.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3
            )

            if (bestRecord != null) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Best ${bestRecord.score}%",
                            style = TabularMetricStyle,
                            fontSize = 12.sp,
                            color = accent
                        )
                        Text(
                            text = "${bestRecord.correctCount}/${bestRecord.totalCount} correct",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    AnimatedProgressBar(
                        progress = bestRecord.score.toFloat() / 100f,
                        height = 4.dp,
                        color = accent,
                        trackColor = YatraColors.learningTrack,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Text(
                    text = "Not yet attempted",
                    style = MaterialTheme.typography.labelMedium,
                    color = YatraColors.onSurfaceMuted
                )
            }

            HorizontalDivider(color = YatraColors.hairlineBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = "${def.questions.size} questions",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Pass mark ${def.passingScore}%",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 0.4.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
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
private fun AssessmentLedgerRow(
    index: Int,
    rec: AssessmentRecord
) {
    val name = rec.assessmentType.replace('_', ' ').replaceFirstChar { it.uppercase() } +
        if (rec.assessmentType == "level_exam") " (Level ${rec.levelIndex})" else ""
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = (index + 1).toString().padStart(2, '0'),
                fontFamily = EditorialSerif,
                fontSize = 21.sp,
                lineHeight = 23.sp,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.width(28.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${rec.correctCount}/${rec.totalCount} correct" +
                        if (rec.weakAreas.isNotEmpty()) " • Focus: ${rec.weakAreas.joinToString()}" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${rec.score}%",
                    fontFamily = EditorialSerif,
                    fontSize = 24.sp,
                    lineHeight = 25.sp,
                    color = if (rec.passed) YatraColors.success else YatraColors.destructive
                )
                YatraStamp(
                    text = if (rec.passed) "Pass" else "Fail",
                    containerColor = if (rec.passed) YatraColors.successContainer else YatraColors.destructiveContainer,
                    contentColor = if (rec.passed) YatraColors.onSuccessContainer else YatraColors.onDestructiveContainer,
                    borderColor = (if (rec.passed) YatraColors.success else YatraColors.destructive).copy(alpha = 0.35f)
                )
            }
        }
        HorizontalDivider(color = YatraColors.hairlineBorder)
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
        val resultContainer = if (passed) YatraColors.successContainer else YatraColors.clayWash
        val resultBorder = if (passed) YatraColors.success.copy(alpha = 0.45f) else MaterialTheme.colorScheme.secondary.copy(alpha = 0.28f)
        val resultAccent = if (passed) YatraColors.success else MaterialTheme.colorScheme.secondary

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            YatraTopBar(
                title = "Assessment Result",
                onBack = onExit
            )
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = YatraLayout.maxContentWidth)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = YatraLayout.screenHorizontal, vertical = YatraSpacing.xl),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    YatraEyebrow(
                        text = if (passed) "Result sheet · Passed" else "Result sheet · Keep practising",
                        color = resultAccent
                    )
                    val trophyModifier = Modifier
                        .size(160.dp)
                        .graphicsLayer {
                            scaleX = trophyScale
                            scaleY = trophyScale
                        }
                        .clip(RoundedCornerShape(YatraRadius.hero))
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
                            placeholder = painterResource(id = R.drawable.img_trophy_celebration),
                            contentDescription = "Assessment celebration banner",
                            contentScale = ContentScale.Crop,
                            modifier = trophyModifier
                        )
                    }
                    Text(
                        text = if (passed) "Passed!" else "Good Try!",
                        fontFamily = EditorialSerif,
                        fontSize = 38.sp,
                        lineHeight = 42.sp,
                        letterSpacing = (-0.3).sp,
                        color = if (passed) YatraColors.success else MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    GujaratiText(
                        text = if (passed) "શાબાશ!" else "ફરી પ્રયાસ કરો",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = resultAccent,
                        textAlign = TextAlign.Center
                    )

                    YatraCard(
                        containerColor = resultContainer,
                        borderColor = resultBorder,
                        borderWidth = YatraStroke.hairline,
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                        modifier = Modifier
                            .widthIn(max = 480.dp)
                            .fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "$score",
                                    fontFamily = EditorialSerif,
                                    fontSize = 62.sp,
                                    lineHeight = 62.sp,
                                    color = resultAccent
                                )
                                Text(
                                    text = "%",
                                    fontFamily = EditorialSerif,
                                    fontSize = 30.sp,
                                    lineHeight = 36.sp,
                                    color = resultAccent,
                                    modifier = Modifier.padding(bottom = 7.dp, start = 2.dp)
                                )
                            }
                            YatraStamp(
                                text = if (passed) "Passed" else "Below pass mark",
                                containerColor = if (passed) YatraColors.success else MaterialTheme.colorScheme.secondary,
                                contentColor = if (passed) YatraColors.onSuccess else MaterialTheme.colorScheme.onSecondary,
                                borderColor = resultAccent.copy(alpha = 0.35f)
                            )
                            Text(
                                text = "$correctCount of $total correct • Passing: ${assessment.passingScore}%",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            HorizontalDivider(
                                color = resultAccent.copy(alpha = 0.22f),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = resultAccent,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = if (passed) "+40 XP Earned" else "+15 Practice XP Earned",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = resultAccent
                                )
                            }
                        }
                    }

                    if (weakAreas.isNotEmpty()) {
                        YatraCard(
                            containerColor = YatraColors.clayWash,
                            borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f),
                            contentPadding = PaddingValues(16.dp),
                            modifier = Modifier
                                .widthIn(max = 480.dp)
                                .fillMaxWidth()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Areas to Practice",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                GujaratiText(
                                    text = "આ વિષયોનો વધુ અભ્યાસ કરો: ${weakAreas.joinToString(", ")}",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .widthIn(max = 480.dp)
                            .fillMaxWidth(),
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
            height = 6.dp,
            color = MaterialTheme.colorScheme.primary,
            trackColor = YatraColors.learningTrack,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = YatraLayout.screenHorizontal, vertical = 10.dp)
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
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { activeIdx ->
            val q = assessment.questions[activeIdx]
            val shakeOffset = rememberShakeOffset(wrongShakeTrigger)

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = YatraLayout.screenHorizontal, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        YatraStamp(
                            text = q.type.label,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                        )
                        YatraStamp(
                            text = q.skillTag,
                            containerColor = YatraColors.mutedSurface,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            borderColor = YatraColors.hairlineBorder
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = "${activeIdx + 1} / $total",
                            fontFamily = EditorialSerif,
                            fontSize = 19.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = q.prompt,
                        fontFamily = ReadingSerif,
                        fontWeight = FontWeight.Medium,
                        fontSize = 21.sp,
                        lineHeight = 29.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (q.gujaratiPrompt.isNotBlank()) {
                        GujaratiText(
                            text = q.gujaratiPrompt,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (!q.audioText.isNullOrBlank()) {
                        YatraSecondaryButton(
                            text = "Listen",
                            onClick = { tts.speak(q.audioText) },
                            leadingIcon = Icons.Rounded.VolumeUp
                        )
                    }

                    Spacer(Modifier.height(2.dp))

                    q.options.forEachIndexed { optIdx, option ->
                        val selected = selectedOption == option
                        val borderColor by animateColorAsState(
                            targetValue = when {
                                checked && option == q.correctAnswer -> YatraColors.success
                                checked && selected && !isCorrect -> YatraColors.destructive
                                selected -> MaterialTheme.colorScheme.primary
                                else -> YatraColors.hairlineBorder
                            },
                            label = "assessment_opt_border"
                        )
                        val bgColor by animateColorAsState(
                            targetValue = when {
                                checked && option == q.correctAnswer -> YatraColors.successContainer
                                checked && selected && !isCorrect -> YatraColors.destructiveContainer
                                selected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                else -> MaterialTheme.colorScheme.surface
                            },
                            label = "assessment_opt_bg"
                        )
                        val contentColor by animateColorAsState(
                            targetValue = when {
                                checked && option == q.correctAnswer -> YatraColors.onSuccessContainer
                                checked && selected && !isCorrect -> YatraColors.onDestructiveContainer
                                else -> MaterialTheme.colorScheme.onSurface
                            },
                            label = "assessment_opt_content"
                        )
                        val badgeColor by animateColorAsState(
                            targetValue = when {
                                checked && option == q.correctAnswer -> YatraColors.success
                                checked && selected && !isCorrect -> YatraColors.destructive
                                selected -> MaterialTheme.colorScheme.primary
                                else -> YatraColors.onSurfaceMuted
                            },
                            label = "assessment_opt_badge"
                        )
                        val optInteraction = remember(option) { MutableInteractionSource() }
                        Surface(
                            onClick = { if (!checked) selectedOption = option },
                            interactionSource = optInteraction,
                            shape = RoundedCornerShape(YatraRadius.field),
                            color = bgColor,
                            border = BorderStroke(
                                width = if (selected || (checked && option == q.correctAnswer)) 1.5.dp else 1.dp,
                                color = borderColor
                            ),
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
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(YatraRadius.xs))
                                        .background(
                                            if (selected || (checked && option == q.correctAnswer)) {
                                                badgeColor.copy(alpha = 0.16f)
                                            } else {
                                                YatraColors.mutedSurface
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = ('A' + optIdx).toString(),
                                        fontFamily = EditorialSerif,
                                        fontSize = 15.sp,
                                        lineHeight = 16.sp,
                                        color = badgeColor
                                    )
                                }
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = contentColor,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = checked) {
                        YatraCard(
                            containerColor = if (isCorrect) YatraColors.successContainer else YatraColors.destructiveContainer,
                            borderColor = if (isCorrect) YatraColors.success.copy(alpha = 0.45f) else YatraColors.destructive.copy(alpha = 0.45f),
                            contentPadding = PaddingValues(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = if (isCorrect) YatraColors.success else YatraColors.destructive,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (isCorrect) "Correct! સાચો જવાબ" else "Answer: ${q.correctAnswer}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCorrect) YatraColors.success else YatraColors.onDestructiveContainer
                                    )
                                }
                                GujaratiText(
                                    text = q.explanationGu,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = YatraColors.hairlineBorder)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = YatraLayout.screenHorizontal, vertical = 14.dp),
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
                                .widthIn(max = 640.dp)
                                .fillMaxWidth()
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
                                    .widthIn(max = 640.dp)
                                    .fillMaxWidth()
                                    .testTag("assessment_next_button")
                            )
                        } else {
                            YatraPrimaryButton(
                                text = nextLabel,
                                onClick = onNext,
                                modifier = Modifier
                                    .widthIn(max = 640.dp)
                                    .fillMaxWidth()
                                    .testTag("assessment_next_button")
                            )
                        }
                    }
                }
            }
        }
    }
}
