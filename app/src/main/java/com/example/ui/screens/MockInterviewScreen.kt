package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.core.SpeechInputHelper
import com.example.core.VoiceMetrics
import com.example.core.formatAiUserError
import com.example.core.rememberTtsManager
import com.example.data.repository.GeminiCoachExtras
import com.example.data.repository.InterviewScorecard
import com.example.ui.components.GujaratiText
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraStamp
import com.example.ui.components.YatraTextField
import com.example.ui.components.YatraTopBar
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class InterviewRole(
    val id: String,
    val label: String,
    val questions: List<String>
)

private val interviewRoles = listOf(
    InterviewRole(
        id = "office",
        label = "Software / Office",
        questions = listOf(
            "Tell me about yourself and a recent project you are proud of.",
            "Describe a time you missed a deadline or faced a blocker. How did you handle it?",
            "Why should our team hire you for this role?"
        )
    ),
    InterviewRole(
        id = "support",
        label = "Customer Support",
        questions = listOf(
            "A customer is upset because their order arrived late. What would you say first?",
            "Tell me about a time you solved a difficult problem calmly.",
            "How do you keep your tone polite when handling repeated questions?"
        )
    ),
    InterviewRole(
        id = "sales",
        label = "Sales & Business",
        questions = listOf(
            "How would you pitch our product to a busy client in 30 seconds?",
            "How do you respond when a customer says the price is too high?",
            "What motivates you to consistently hit monthly targets?"
        )
    ),
    InterviewRole(
        id = "fresher",
        label = "Fresher / General",
        questions = listOf(
            "Walk me through your education and what excites you about starting here.",
            "What is one weakness you are actively improving right now?",
            "Where do you see yourself growing in the next two years?"
        )
    )
)

@Composable
fun MockInterviewScreen(
    onAwardXp: (Long, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tts = rememberTtsManager()
    val speechHelper = remember(context) { SpeechInputHelper(context) }
    val aiExtras = remember { GeminiCoachExtras() }

    var selectedRole by remember { mutableStateOf(interviewRoles.first()) }
    var questionIdx by remember { mutableIntStateOf(0) }
    val activeQuestion = selectedRole.questions[questionIdx % selectedRole.questions.size]

    var answerText by remember { mutableStateOf("") }
    var secondsLeft by remember { mutableIntStateOf(90) }
    var timerRunning by remember { mutableStateOf(false) }
    var isListening by remember { mutableStateOf(false) }
    var isEvaluating by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var listenStartMs by remember { mutableLongStateOf(0L) }
    var scorecard by remember { mutableStateOf<InterviewScorecard?>(null) }
    var lastFillerCount by remember { mutableIntStateOf(0) }

    DisposableEffect(Unit) {
        onDispose {
            speechHelper.destroy()
            tts.stop()
        }
    }

    LaunchedEffect(timerRunning, secondsLeft) {
        if (timerRunning && secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        } else if (secondsLeft == 0) {
            timerRunning = false
        }
    }

    val startRecording: () -> Unit = {
        errorMsg = null
        listenStartMs = System.currentTimeMillis()
        isListening = true
        timerRunning = true
        speechHelper.startListening(
            languageTag = "en-IN",
            onReady = { isListening = true },
            onPartial = { partial ->
                if (partial.isNotBlank()) answerText = partial
            },
            onResult = { finalResult ->
                isListening = false
                if (finalResult.isNotBlank()) {
                    answerText = if (answerText.isBlank() || answerText == finalResult) {
                        finalResult
                    } else {
                        "${answerText.trim()} $finalResult"
                    }
                }
            },
            onError = { msg ->
                isListening = false
                errorMsg = msg
            },
            onAudioLevel = {}
        )
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startRecording() else errorMsg = "Microphone permission is needed to record your answer."
    }

    val onMicClick: () -> Unit = {
        if (isListening) {
            speechHelper.finishListening()
            isListening = false
        } else {
            val hasPerm = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPerm) startRecording() else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    YatraAtmosphericBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            YatraTopBar(
                title = "Mock Interview Simulator",
                subtitleGu = "90 સેકન્ડમાં જવાબ આપો અને AI સ્કોરકાર્ડ મેળવો",
                onBack = onBack,
                backTestTag = "mock_interview_back_button",
                leadingIcon = Icons.Rounded.Badge
            )
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = YatraLayout.maxContentWidth)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = YatraLayout.screenHorizontal, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(interviewRoles, key = { it.id }) { role ->
                                FilterChip(
                                    selected = role.id == selectedRole.id,
                                    onClick = {
                                        selectedRole = role
                                        questionIdx = 0
                                        answerText = ""
                                        scorecard = null
                                        secondsLeft = 90
                                        timerRunning = false
                                    },
                                    label = { Text(role.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    modifier = Modifier.testTag("interview_role_${role.id}")
                                )
                            }
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(YatraRadius.card),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(YatraStroke.hairline, YatraColors.borderStrong),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    YatraEyebrow("Question ${questionIdx + 1} of ${selectedRole.questions.size}")
                                    YatraStamp(text = "${secondsLeft}s left")
                                }
                                Text(
                                    text = activeQuestion,
                                    fontFamily = EditorialSerif,
                                    fontSize = 23.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = {
                                            tts.speakWithAccent(activeQuestion, "en-IN", 0.92f)
                                            timerRunning = true
                                        },
                                        modifier = Modifier.testTag("interview_read_question")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.VolumeUp,
                                            contentDescription = "Read interview question aloud",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    YatraSecondaryButton(
                                        text = "Next question",
                                        onClick = {
                                            questionIdx = (questionIdx + 1) % selectedRole.questions.size
                                            answerText = ""
                                            scorecard = null
                                            secondsLeft = 90
                                            timerRunning = false
                                        },
                                        modifier = Modifier.weight(1f).testTag("interview_next_question")
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(YatraRadius.card),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                YatraEyebrow("Your answer (speak or type)")
                                YatraTextField(
                                    value = answerText,
                                    onValueChange = {
                                        answerText = it
                                        if (!timerRunning && it.isNotEmpty() && secondsLeft == 90) {
                                            timerRunning = true
                                        }
                                    },
                                    placeholder = "Tap Speak Answer or type your response...",
                                    singleLine = false,
                                    minLines = 4,
                                    modifier = Modifier.fillMaxWidth().testTag("interview_answer_input")
                                )
                                if (!errorMsg.isNullOrBlank()) {
                                    Text(
                                        text = errorMsg.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    YatraSecondaryButton(
                                        text = if (isListening) "Stop mic" else "Speak answer",
                                        leadingIcon = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                        onClick = onMicClick,
                                        modifier = Modifier.weight(1f).testTag("interview_mic_button")
                                    )
                                    YatraPrimaryButton(
                                        text = "Score answer",
                                        loading = isEvaluating,
                                        loadingText = "Scoring...",
                                        enabled = answerText.trim().length >= 12 && !isEvaluating,
                                        onClick = {
                                            val clean = answerText.trim()
                                            val elapsed = (90 - secondsLeft).coerceAtLeast(10).toFloat()
                                            val metrics = VoiceMetrics.analyze(clean, elapsed)
                                            lastFillerCount = metrics.fillerCount
                                            timerRunning = false
                                            isEvaluating = true
                                            errorMsg = null
                                            scope.launch {
                                                try {
                                                    val res = aiExtras.evaluateInterviewAnswer(
                                                        role = selectedRole.label,
                                                        question = activeQuestion,
                                                        answer = clean,
                                                        fillerCount = metrics.fillerCount
                                                    )
                                                    scorecard = res
                                                    onAwardXp(40L, "Mock interview session")
                                                } catch (e: CancellationException) {
                                                    throw e
                                                } catch (e: Exception) {
                                                    errorMsg = formatAiUserError(e, fallback = "Could not score your interview answer.")
                                                } finally {
                                                    isEvaluating = false
                                                }
                                            }
                                        },
                                        modifier = Modifier.weight(1f).testTag("interview_score_button")
                                    )
                                }
                            }
                        }
                    }

                    val card = scorecard
                    if (card != null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(YatraRadius.card),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth().testTag("interview_scorecard_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            YatraEyebrow("AI Interview Scorecard")
                                            Text(
                                                text = "${card.overallScore} / 100",
                                                fontFamily = EditorialSerif,
                                                fontSize = 36.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        YatraStamp(
                                            text = if (lastFillerCount == 0) "Clean pace" else "$lastFillerCount fillers"
                                        )
                                    }

                                    ScoreBarRow("Clarity", card.clarity)
                                    ScoreBarRow("Vocabulary", card.vocabulary)
                                    ScoreBarRow("Structure", card.structure)
                                    ScoreBarRow("Confidence", card.confidence)

                                    HorizontalDivider(color = YatraColors.hairlineBorder)
                                    Text(
                                        text = "Strength: ${card.strength}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = YatraColors.success
                                    )
                                    Text(
                                        text = "Improve: ${card.improvement}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(YatraRadius.field),
                                        color = YatraColors.mutedSurface,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "Upgraded model answer",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = card.upgradedAnswer,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                    if (card.tipGujarati.isNotBlank()) {
                                        GujaratiText(
                                            text = card.tipGujarati,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        YatraSecondaryButton(
                                            text = "Hear upgrade",
                                            onClick = { tts.speakWithAccent(card.upgradedAnswer, "en-IN", 0.94f) },
                                            modifier = Modifier.weight(1f).testTag("interview_listen_upgrade")
                                        )
                                        YatraSecondaryButton(
                                            text = "Share card",
                                            leadingIcon = Icons.Rounded.Share,
                                            onClick = {
                                                val shareText = buildString {
                                                    append("English Yatra Mock Interview Scorecard (${selectedRole.label})\n")
                                                    append("Overall: ${card.overallScore}/100\n")
                                                    append("Clarity ${card.clarity} • Vocab ${card.vocabulary} • Structure ${card.structure} • Confidence ${card.confidence}\n\n")
                                                    append("Strength: ${card.strength}\n")
                                                    append("Focus next: ${card.improvement}")
                                                }
                                                val intent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                                }
                                                context.startActivity(Intent.createChooser(intent, "Share Interview Scorecard"))
                                            },
                                            modifier = Modifier.weight(1f).testTag("interview_share_scorecard")
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun ScoreBarRow(label: String, score: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
            Text("$score%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
        }
        LinearProgressIndicator(
            progress = { (score / 100f).coerceIn(0f, 1f) },
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}
