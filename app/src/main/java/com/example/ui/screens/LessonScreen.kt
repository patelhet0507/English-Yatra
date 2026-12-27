package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.ui.components.GujaratiText
import com.example.ui.components.SpeakerIconButton
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.HeartCoral
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen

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
            title = { Text("Report Issue • ભૂલ જણાવો") },
            text = {
                OutlinedTextField(
                    value = reportReason,
                    onValueChange = { reportReason = it },
                    label = { Text("Describe translation/question issue") },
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
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.Close, contentDescription = "Close lesson")
            }
            val progress = when (stage) {
                0 -> 0.08f
                1 -> (qIndex + if (checked) 1f else 0.2f) / lesson.questions.size.coerceAtLeast(1)
                else -> 1f
            }
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(6.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            IconButton(onClick = { showReportDialog = true }) {
                Icon(Icons.Rounded.Flag, contentDescription = "Report content issue", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = 8.dp)) {
                Icon(Icons.Rounded.Favorite, contentDescription = "Hearts", tint = HeartCoral, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(4.dp))
                Text("$hearts", fontFamily = FredokaDisplay, fontWeight = FontWeight.Bold)
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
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
                            shape = RoundedCornerShape(14.dp),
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
                        Text(lesson.title, fontFamily = FredokaDisplay, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        GujaratiText(lesson.titleGu, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)

                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Concept • સમજૂતી", style = MaterialTheme.typography.titleMedium)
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

                        Text("Practical Examples • ઉદાહરણો", style = MaterialTheme.typography.titleMedium)
                        lesson.examples.forEach { ex ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ex.english, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        GujaratiText(ex.gujarati, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                                        GujaratiText("🔊 ${ex.pronunciation}", fontSize = 12.sp)
                                    }
                                    SpeakerIconButton(onClick = { tts.speak(ex.english) })
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                resetQuestionInput()
                                stage = 1
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("start_quiz_button")
                        ) {
                            Text("Start Practice Quiz (${lesson.questions.size} Questions)", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Stage 1: Interactive Quiz
                1 -> {
                    val q = lesson.questions[qIndex]
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 620.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "${q.type.label} • ${q.type.gujaratiLabel}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(q.prompt, fontFamily = FredokaDisplay, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                        if (q.gujaratiPrompt.isNotBlank()) {
                            GujaratiText(q.gujaratiPrompt, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        if (!q.audioText.isNullOrBlank()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { tts.speak(q.audioText, slow = false) },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                                ) {
                                    Icon(Icons.Rounded.VolumeUp, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Listen")
                                }
                                OutlinedButton(onClick = { tts.speak(q.audioText, slow = true) }) {
                                    Text("Slow 🐢")
                                }
                            }
                        }

                        when (q.type) {
                            QuestionType.SCRAMBLED_WORDS -> {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier.fillMaxWidth().height(72.dp)
                                ) {
                                    Box(modifier = Modifier.padding(12.dp), contentAlignment = Alignment.CenterStart) {
                                        if (chosenTokens.isEmpty()) {
                                            Text("Tap words below to build the sentence...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        } else {
                                            Text(chosenTokens.joinToString(" "), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    q.scrambledTokens.forEach { token ->
                                        val isUsed = chosenTokens.count { it == token } >= q.scrambledTokens.count { it == token }
                                        OutlinedButton(
                                            enabled = !checked && !isUsed,
                                            onClick = { chosenTokens.add(token) }
                                        ) { Text(token) }
                                    }
                                }
                                if (chosenTokens.isNotEmpty() && !checked) {
                                    TextButton(onClick = { chosenTokens.clear() }) { Text("Clear order") }
                                }
                            }

                            QuestionType.WRITE_SENTENCE, QuestionType.PRONUNCIATION -> {
                                OutlinedTextField(
                                    value = textAnswer,
                                    onValueChange = { textAnswer = it },
                                    enabled = !checked,
                                    label = {
                                        Text(
                                            if (q.type == QuestionType.PRONUNCIATION)
                                                "Type after speaking aloud (or practice with mic in Speaking tab)"
                                            else "Write your English answer"
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            else -> {
                                q.options.forEach { opt ->
                                    val isSelected = selectedOption == opt
                                    val isCorrectOpt = opt.equals(q.correctAnswer, ignoreCase = true)
                                    val bg = when {
                                        checked && isCorrectOpt -> SuccessContainer
                                        checked && isSelected && !isCorrectOpt -> MaterialTheme.colorScheme.errorContainer
                                        isSelected -> MaterialTheme.colorScheme.primaryContainer
                                        else -> MaterialTheme.colorScheme.surface
                                    }
                                    val borderCol = when {
                                        checked && isCorrectOpt -> SuccessGreen
                                        checked && isSelected && !isCorrectOpt -> MaterialTheme.colorScheme.error
                                        isSelected -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.outline
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = bg,
                                        border = BorderStroke(if (isSelected || (checked && isCorrectOpt)) 2.dp else 1.dp, borderCol),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = !checked) { selectedOption = opt }
                                    ) {
                                        Text(
                                            text = opt,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            modifier = Modifier.padding(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(visible = checked) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (isCurrentCorrect) SuccessContainer else MaterialTheme.colorScheme.errorContainer,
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
                                    if (isCurrentCorrect) correctCount++ else onMistake()
                                    checked = true
                                },
                                enabled = canCheck,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("check_answer_button")
                            ) { Text("Check Answer • તપાસો", fontWeight = FontWeight.Bold) }
                        } else {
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
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isCurrentCorrect) SuccessGreen else MaterialTheme.colorScheme.primary
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("next_question_button")
                            ) {
                                Text(if (qIndex < lesson.questions.lastIndex) "Next Question • આગળ" else "Finish Lesson 🎉", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Stage 2: Celebration Screen
                else -> {
                    val pct = if (lesson.questions.isNotEmpty()) (correctCount * 100) / lesson.questions.size else 100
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
                            modifier = Modifier.size(220.dp).clip(RoundedCornerShape(28.dp))
                        )
                        Spacer(Modifier.height(18.dp))
                        Text("Lesson Complete! 🎉", fontFamily = FredokaDisplay, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        GujaratiText("શાબાશ! તમે '${lesson.titleGu}' પૂર્ણ કર્યું.", fontSize = 16.sp, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.weight(1f)) {
                                Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("+$earnedXp XP", fontFamily = FredokaDisplay, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                    Text("Earned", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.weight(1f)) {
                                Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("$pct%", fontFamily = FredokaDisplay, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                    Text("Accuracy", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        Spacer(Modifier.height(22.dp))
                        Button(
                            onClick = onClose,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().height(54.dp)
                        ) { Text("Continue Journey • આગળ વધો", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}
