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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.rememberTtsManager
import com.example.data.model.Lesson
import com.example.data.model.QuestionType
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.GujaratiText
import com.example.ui.components.SpeakerIconButton
import com.example.ui.components.YatraCard
import com.example.ui.components.YatraMotion
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.components.rememberShakeOffset
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.HeartCoral
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TabularMetricStyle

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
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("Report Issue • ભૂલ જણાવો", fontFamily = FredokaDisplay, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = reportReason,
                    onValueChange = { reportReason = it },
                    label = { Text("Describe translation/question issue") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onReport(reportReason)
                    reportReason = ""
                    showReportDialog = false
                }) { Text("Submit") }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) { Text("Cancel") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Lesson Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.72f)),
                modifier = Modifier.size(48.dp)
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close lesson")
                }
            }
            val progress = when (stage) {
                0 -> 0.08f
                1 -> (qIndex + if (checked) 1f else 0.2f) / lesson.questions.size.coerceAtLeast(1)
                else -> 1f
            }
            AnimatedProgressBar(
                progress = progress.coerceIn(0f, 1f),
                modifier = Modifier.weight(1f),
                height = 10.dp
            )
            IconButton(
                onClick = { showReportDialog = true },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    Icons.Rounded.Flag,
                    contentDescription = "Report content issue",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = HeartCoral.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, HeartCoral.copy(alpha = 0.3f))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Favorite, contentDescription = "Hearts", tint = HeartCoral, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("$hearts", style = TabularMetricStyle, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        val stageState = if (stage == 1) "quiz_$qIndex" else "stage_$stage"

        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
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
                    // Stage 0: Concept & Practical Examples
                    0 -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 620.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "LEVEL ${lesson.levelIndex} • ${lesson.chapterTitleGu}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                            Text(lesson.title, fontFamily = FredokaDisplay, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                            GujaratiText(lesson.titleGu, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)

                            YatraCard(modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Concept • સમજૂતી", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    GujaratiText(lesson.conceptGu, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        GujaratiText(
                                            text = "💡 Rule: ${lesson.ruleGu}",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }

                            Text("Practical Examples • ઉદાહરણો", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            lesson.examples.forEach { ex ->
                                YatraCard(
                                    shape = RoundedCornerShape(18.dp),
                                    contentPadding = PaddingValues(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(ex.english, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            GujaratiText(ex.gujarati, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                                            GujaratiText("🔊 ${ex.pronunciation}", fontSize = 12.sp)
                                        }
                                        SpeakerIconButton(onClick = { tts.speak(ex.english) })
                                    }
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            val startInteraction = remember { MutableInteractionSource() }
                            Button(
                                onClick = {
                                    resetQuestionInput()
                                    stage = 1
                                },
                                interactionSource = startInteraction,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .tactilePressScale(startInteraction)
                                    .testTag("start_quiz_button")
                            ) {
                                Text(
                                    "Start Practice Quiz (${lesson.questions.size} Questions)",
                                    fontFamily = FredokaDisplay,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }

                    // Stage 1: Interactive Quiz
                    1 -> {
                        val q = lesson.questions[qIndex]
                        val shakeX = rememberShakeOffset(wrongShakeTrigger)
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 620.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                                ) {
                                    Text(
                                        text = "${q.type.label} • ${q.type.gujaratiLabel}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                                Text(
                                    text = "${qIndex + 1} / ${lesson.questions.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Text(q.prompt, fontFamily = FredokaDisplay, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            if (q.gujaratiPrompt.isNotBlank()) {
                                GujaratiText(q.gujaratiPrompt, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            if (!q.audioText.isNullOrBlank()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = { tts.speak(q.audioText, slow = false) },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.VolumeUp, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Listen", fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = { tts.speak(q.audioText, slow = true) },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("Slow 🐢")
                                    }
                                }
                            }

                            when (q.type) {
                                QuestionType.SCRAMBLED_WORDS -> {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 84.dp)
                                            .graphicsLayer { translationX = shakeX }
                                    ) {
                                        Box(modifier = Modifier.padding(12.dp), contentAlignment = Alignment.CenterStart) {
                                            if (chosenTokens.isEmpty()) {
                                                Text(
                                                    "Tap words below to build the sentence...",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                                            shape = RoundedCornerShape(12.dp),
                                                            color = MaterialTheme.colorScheme.primaryContainer,
                                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                                                        ) {
                                                            Text(
                                                                text = tok,
                                                                style = MaterialTheme.typography.labelLarge,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        q.scrambledTokens.forEach { token ->
                                            val isUsed = chosenTokens.count { it == token } >= q.scrambledTokens.count { it == token }
                                            OutlinedButton(
                                                enabled = !checked && !isUsed,
                                                shape = RoundedCornerShape(14.dp),
                                                onClick = { chosenTokens.add(token) },
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) { Text(token, fontWeight = FontWeight.SemiBold) }
                                        }
                                    }
                                    if (chosenTokens.isNotEmpty() && !checked) {
                                        TextButton(
                                            onClick = { chosenTokens.clear() },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) { Text("Clear order") }
                                    }
                                }

                                QuestionType.WRITE_SENTENCE, QuestionType.PRONUNCIATION -> {
                                    OutlinedTextField(
                                        value = textAnswer,
                                        onValueChange = { textAnswer = it },
                                        enabled = !checked,
                                        shape = RoundedCornerShape(16.dp),
                                        label = {
                                            Text(
                                                if (q.type == QuestionType.PRONUNCIATION)
                                                    "Type after speaking aloud (or practice with mic in Speaking tab)"
                                                else "Write your English answer"
                                            )
                                        },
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
                                        q.options.forEach { opt ->
                                            val isSelected = selectedOption == opt
                                            val isCorrectOpt = opt.equals(q.correctAnswer, ignoreCase = true)
                                            val targetBg = when {
                                                checked && isCorrectOpt -> SuccessContainer
                                                checked && isSelected && !isCorrectOpt -> MaterialTheme.colorScheme.errorContainer
                                                isSelected -> MaterialTheme.colorScheme.primaryContainer
                                                else -> MaterialTheme.colorScheme.surface
                                            }
                                            val targetBorder = when {
                                                checked && isCorrectOpt -> SuccessGreen
                                                checked && isSelected && !isCorrectOpt -> MaterialTheme.colorScheme.error
                                                isSelected -> MaterialTheme.colorScheme.primary
                                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.78f)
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
                                            val optInteraction = remember { MutableInteractionSource() }
                                            Surface(
                                                onClick = { if (!checked) selectedOption = opt },
                                                enabled = !checked,
                                                interactionSource = optInteraction,
                                                shape = RoundedCornerShape(18.dp),
                                                color = animatedBg,
                                                border = BorderStroke(if (isSelected || (checked && isCorrectOpt)) 2.dp else 1.dp, animatedBorder),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 56.dp)
                                                    .tactilePressScale(optInteraction, pressedScale = 0.98f, enabled = !checked)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(16.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = opt,
                                                        style = MaterialTheme.typography.bodyLarge,
                                                        fontWeight = if (isSelected || (checked && isCorrectOpt)) FontWeight.Bold else FontWeight.Medium,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    if (checked && isCorrectOpt) {
                                                        Icon(
                                                            Icons.Rounded.CheckCircle,
                                                            contentDescription = "Correct option",
                                                            tint = SuccessGreen,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    } else if (checked && isSelected && !isCorrectOpt) {
                                                        Icon(
                                                            Icons.Rounded.ErrorOutline,
                                                            contentDescription = "Incorrect option",
                                                            tint = MaterialTheme.colorScheme.error,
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
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (isCurrentCorrect) SuccessContainer else MaterialTheme.colorScheme.errorContainer,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isCurrentCorrect) SuccessGreen.copy(alpha = 0.45f)
                                        else MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                                        Icon(
                                            if (isCurrentCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                            contentDescription = null,
                                            tint = if (isCurrentCorrect) SuccessGreen else MaterialTheme.colorScheme.error
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                if (isCurrentCorrect) "Correct! • શાબાશ!" else "Almost there! Answer: ${q.correctAnswer}",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isCurrentCorrect) SuccessGreen else MaterialTheme.colorScheme.error
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            GujaratiText(q.explanationGu, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            val canCheck = when (q.type) {
                                QuestionType.SCRAMBLED_WORDS -> chosenTokens.isNotEmpty()
                                QuestionType.WRITE_SENTENCE, QuestionType.PRONUNCIATION -> textAnswer.isNotBlank()
                                else -> selectedOption.isNotBlank()
                            }

                            if (!checked) {
                                val checkInteraction = remember { MutableInteractionSource() }
                                Button(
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
                                    interactionSource = checkInteraction,
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .tactilePressScale(checkInteraction, enabled = canCheck)
                                        .testTag("check_answer_button")
                                ) { Text("Check Answer • તપાસો", fontFamily = FredokaDisplay, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                            } else {
                                val nextInteraction = remember { MutableInteractionSource() }
                                Button(
                                    onClick = {
                                        if (qIndex < lesson.questions.lastIndex) {
                                            qIndex++
                                            resetQuestionInput()
                                        } else {
                                            val perfect = correctCount == lesson.questions.size
                                            earnedXp = lesson.xpReward + (if (perfect) 15 else 0) + (correctCount * 2)
                                            onComplete(correctCount, lesson.questions.size)
                                            stage = 2
                                        }
                                    },
                                    interactionSource = nextInteraction,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isCurrentCorrect) SuccessGreen else MaterialTheme.colorScheme.primary
                                    ),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .tactilePressScale(nextInteraction)
                                        .testTag("next_question_button")
                                ) {
                                    Text(
                                        if (qIndex < lesson.questions.lastIndex) "Next Question • આગળ" else "Finish Lesson 🎉",
                                        fontFamily = FredokaDisplay,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                }
                            }
                        }
                    }

                    // Stage 2: Celebration Screen
                    else -> {
                        val pct = if (lesson.questions.isNotEmpty()) (correctCount * 100) / lesson.questions.size else 100
                        val trophyScale = remember { Animatable(if (reducedMotion) 1f else 0.72f) }
                        LaunchedEffect(reducedMotion) {
                            if (!reducedMotion) {
                                trophyScale.animateTo(1f, YatraMotion.BouncySpring)
                            }
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 520.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_trophy_celebration),
                                contentDescription = "Lesson completed celebration",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(220.dp)
                                    .graphicsLayer {
                                        scaleX = trophyScale.value
                                        scaleY = trophyScale.value
                                    }
                                    .clip(RoundedCornerShape(28.dp))
                            )
                            Spacer(Modifier.height(18.dp))
                            Text("Lesson Complete! 🎉", fontFamily = FredokaDisplay, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                            GujaratiText(
                                "શાબાશ! તમે '${lesson.titleGu}' પૂર્ણ કર્યું.",
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(18.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                                YatraCard(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f),
                                    contentPadding = PaddingValues(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            "+$earnedXp XP",
                                            style = TabularMetricStyle,
                                            fontSize = 22.sp,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                        Text("Earned", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                YatraCard(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                    contentPadding = PaddingValues(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            "$pct%",
                                            style = TabularMetricStyle,
                                            fontSize = 22.sp,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text("Accuracy", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                            Spacer(Modifier.height(22.dp))
                            val doneInteraction = remember { MutableInteractionSource() }
                            Button(
                                onClick = onClose,
                                interactionSource = doneInteraction,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .tactilePressScale(doneInteraction)
                            ) {
                                Text("Continue Journey • આગળ વધો", fontFamily = FredokaDisplay, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
