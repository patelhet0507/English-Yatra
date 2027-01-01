package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.SpeechInputHelper
import com.example.core.rememberTtsManager
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.GujaratiText
import com.example.ui.components.ImmersiveAudioWaveform
import com.example.ui.components.YatraAccentButton
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraBannerTone
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraMotion
import com.example.ui.components.YatraNoticeBanner
import com.example.ui.components.YatraRouteRule
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraStamp
import com.example.ui.components.YatraTopBar
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.ReadingSerif
import com.example.ui.theme.TabularMetricStyle
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraSpacing
import com.example.ui.theme.YatraStroke
import com.example.ui.viewmodel.AiTutorViewModel

private data class SpeakingPrompt(val english: String, val gujarati: String, val pron: String)

private data class SpeakingAttempt(val sentence: String, val spoken: String, val accuracy: Int)

private fun calculateSpeakingAccuracy(target: String, spoken: String): Triple<Int, Int, Int> {
    if (spoken.isBlank()) return Triple(0, 0, 0)
    val targetWords = target.lowercase().replace(Regex("[^a-z0-9 ]"), "").split(" ").filter { it.isNotBlank() }
    val heardWords = spoken.lowercase().replace(Regex("[^a-z0-9 ]"), "").split(" ").toSet()
    val matched = targetWords.count { it in heardWords }
    val accuracy = if (targetWords.isEmpty()) 0 else (matched * 100) / targetWords.size
    return Triple(accuracy, matched, targetWords.size)
}

private val SPEAKING_PROMPTS = listOf(
    SpeakingPrompt("Good morning, how are you today?", "સુપ્રભાત, આજે તમે કેમ છો?", "ગુડ મોર્નિંગ, હાઉ આર યુ ટુડે?"),
    SpeakingPrompt("My name is Het and I am learning English.", "મારું નામ હેત છે અને હું અંગ્રેજી શીખી રહ્યો છું.", "માય નેમ ઇઝ હેત એન્ડ આઈ એમ લર્નિંગ ઈંગ્લિશ."),
    SpeakingPrompt("Excuse me, where is the railway station?", "માફ કરશો, રેલવે સ્ટેશન ક્યાં છે?", "એક્સક્યુઝ મી, વેર ઇઝ ધ રેલવે સ્ટેશન?"),
    SpeakingPrompt("Could you please repeat that slowly?", "શું તમે કૃપા કરીને તે ધીમેથી ફરી કહેશો?", "કુડ યુ પ્લીઝ રિપીટ ધેટ સ્લોલી?"),
    SpeakingPrompt("I practice speaking English every single day.", "હું દરરોજ અંગ્રેજી બોલવાનો અભ્યાસ કરું છું.", "આઈ પ્રેક્ટિસ સ્પીકિંગ ઈંગ્લિશ એવરી સિંગલ ડે."),
    SpeakingPrompt("Thank you so much for this wonderful opportunity.", "આ સુંદર તક માટે તમારો ખૂબ ખૂબ આભાર.", "થેંક યુ સો મચ ફોર ધિસ વન્ડરફુલ ઓપોર્ચ્યુનિટી.")
)

/**
 * "Pronunciation Studio" — a dark script plate for the prompt, a single clear
 * record control with restrained waveform, and an editorial score report.
 */
@Composable
fun SpeakingPracticeScreen(
    aiTutorViewModel: AiTutorViewModel,
    onAwardXp: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val tts = rememberTtsManager()
    val speechHelper = remember(context.applicationContext) { SpeechInputHelper(context.applicationContext) }
    DisposableEffect(speechHelper) { onDispose { speechHelper.destroy() } }

    var idx by remember { mutableIntStateOf(0) }
    var isListening by remember { mutableStateOf(false) }
    var audioLevel by remember { mutableFloatStateOf(0f) }
    var spokenText by remember { mutableStateOf("") }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var showPopupFallback by remember { mutableStateOf(!speechHelper.isAvailable) }
    var hasAwardedForCurrent by remember { mutableStateOf(false) }
    val history = remember { mutableStateListOf<SpeakingAttempt>() }
    val reducedMotion = rememberPrefersReducedMotion()

    val aiFeedback by aiTutorViewModel.speakingFeedback.collectAsStateWithLifecycle()
    val aiLoading by aiTutorViewModel.speakingLoading.collectAsStateWithLifecycle()

    val prompt = SPEAKING_PROMPTS[idx % SPEAKING_PROMPTS.size]

    fun handleRecognizedSpeech(result: String) {
        spokenText = result
        history.add(
            0,
            SpeakingAttempt(
                sentence = prompt.english,
                spoken = result,
                accuracy = calculateSpeakingAccuracy(prompt.english, result).first
            )
        )
        isListening = false
        audioLevel = 0f
        statusMsg = null
        showPopupFallback = false
        if (!hasAwardedForCurrent) {
            hasAwardedForCurrent = true
            onAwardXp()
        }
    }

    val voicePopupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val heard = res.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull { it.isNotBlank() }
                ?.trim()
            if (!heard.isNullOrEmpty()) handleRecognizedSpeech(heard)
            else statusMsg = "Could not catch your voice. Please try again."
        }
    }

    fun beginListening() {
        isListening = true
        audioLevel = 0.08f
        statusMsg = "Connecting microphone..."
        speechHelper.startListening(
            onReady = { statusMsg = "Listening — speak clearly!" },
            onPartial = {
                spokenText = it
                statusMsg = "Hearing you..."
            },
            onResult = { handleRecognizedSpeech(it) },
            onError = { err ->
                isListening = false
                audioLevel = 0f
                statusMsg = err
                showPopupFallback = true
            },
            onAudioLevel = { level -> audioLevel = level }
        )
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) beginListening()
        else statusMsg = "Microphone permission denied. Please allow it in settings to practice speaking."
    }

    val matchStats = remember(spokenText, prompt.english) {
        calculateSpeakingAccuracy(prompt.english, spokenText)
    }
    val accuracy = matchStats.first
    val matchedWords = matchStats.second
    val totalWords = matchStats.third

    val animatedAccuracy by animateIntAsState(
        targetValue = accuracy,
        animationSpec = if (reducedMotion) tween(0) else tween(YatraMotion.DurationEmphasis),
        label = "speaking_accuracy"
    )

    YatraAtmosphericBackground {
        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            YatraTopBar(
                title = "Speaking Practice",
                subtitleGu = "બોલવાનો અભ્યાસ અને ઉચ્ચાર કોચ",
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = YatraLayout.maxContentWidth)
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = YatraLayout.screenHorizontal, vertical = YatraSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(YatraSpacing.lg)
            ) {
                // Studio masthead
                Column(verticalArrangement = Arrangement.spacedBy(YatraSpacing.xxs)) {
                    YatraEyebrow("Pronunciation Studio")
                    Text(
                        text = "Speak clearly, not perfectly.",
                        fontFamily = EditorialSerif,
                        fontSize = 27.sp,
                        lineHeight = 31.sp,
                        letterSpacing = (-0.25).sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    GujaratiText(
                        text = "વાક્ય સાંભળો, મોટેથી બોલો અને તમારો ઉચ્ચાર સુધારો.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (!speechHelper.isAvailable) {
                    YatraNoticeBanner(
                        eyebrow = "Device note",
                        title = "Speech Recognition unavailable on this device",
                        message = "આ ઉપકરણ પર Speech Recognition ઉપલબ્ધ નથી — તમે audio સાંભળીને જાતે બોલવાનો અભ્યાસ કરી શકો છો.",
                        icon = Icons.Outlined.Info,
                        tone = YatraBannerTone.INFO
                    )
                }

                // Prompt script plate
                AnimatedContent(
                    targetState = idx,
                    transitionSpec = {
                        if (reducedMotion) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        else fadeIn(tween(YatraMotion.DurationStandard)) togetherWith fadeOut(tween(YatraMotion.DurationFast))
                    },
                    label = "speaking_prompt_transition"
                ) { _ ->
                    Surface(
                        shape = RoundedCornerShape(YatraRadius.hero),
                        color = YatraColors.heroSurface,
                        shadowElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(YatraSpacing.sm)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "READ ALOUD",
                                    style = MaterialTheme.typography.labelSmall,
                                    letterSpacing = 1.5.sp,
                                    color = YatraColors.heroAccent
                                )
                                Text(
                                    text = "Sentence ${(idx % SPEAKING_PROMPTS.size) + 1} of ${SPEAKING_PROMPTS.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    letterSpacing = 0.9.sp,
                                    color = YatraColors.onHeroSurfaceMuted
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(YatraStroke.hairline)
                                    .background(YatraColors.onHeroSurface.copy(alpha = 0.14f))
                            )
                            Text(
                                text = prompt.english,
                                fontFamily = ReadingSerif,
                                fontSize = 23.sp,
                                lineHeight = 32.sp,
                                color = YatraColors.onHeroSurface
                            )
                            GujaratiText(
                                text = prompt.gujarati,
                                fontSize = 14.5.sp,
                                color = YatraColors.onHeroSurface.copy(alpha = 0.82f)
                            )
                            Text(
                                text = "🔊 ${prompt.pron}",
                                style = MaterialTheme.typography.labelMedium,
                                color = YatraColors.onHeroSurfaceMuted
                            )
                            Spacer(Modifier.height(2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                YatraAccentButton(
                                    text = "Listen",
                                    onClick = { tts.speak(prompt.english, false) },
                                    leadingIcon = Icons.Rounded.VolumeUp,
                                    height = YatraLayout.buttonHeightCompact,
                                    containerColor = YatraColors.heroAccent,
                                    contentColor = YatraColors.heroSurface
                                )
                                YatraSecondaryButton(
                                    text = "Slow 0.65x",
                                    onClick = { tts.speak(prompt.english, true) },
                                    height = YatraLayout.buttonHeightCompact,
                                    containerColor = Color.Transparent,
                                    contentColor = YatraColors.onHeroSurface,
                                    borderColor = YatraColors.onHeroSurface.copy(alpha = 0.30f)
                                )
                            }
                        }
                    }
                }

                // Record stage
                val haloScale by animateFloatAsState(
                    targetValue = if (isListening) 1f + (audioLevel * 0.42f) else 1f,
                    animationSpec = if (reducedMotion) tween(0) else tween(durationMillis = 120),
                    label = "mic_halo_scale"
                )
                val outerHaloScale by animateFloatAsState(
                    targetValue = if (isListening) 1.08f + (audioLevel * 0.56f) else 1f,
                    animationSpec = if (reducedMotion) tween(0) else tween(durationMillis = 190),
                    label = "mic_outer_halo_scale"
                )
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(YatraSpacing.sm)
                ) {
                    Box(
                        modifier = Modifier.size(152.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(140.dp)
                                .clip(CircleShape)
                                .border(YatraStroke.hairline, YatraColors.hairlineBorder, CircleShape)
                        )
                        if (isListening) {
                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .scale(outerHaloScale)
                                    .clip(CircleShape)
                                    .background(YatraColors.destructive.copy(alpha = 0.12f))
                            )
                            Box(
                                modifier = Modifier
                                    .size(94.dp)
                                    .scale(haloScale)
                                    .clip(CircleShape)
                                    .background(YatraColors.destructive.copy(alpha = 0.24f))
                            )
                        }
                        val micInteraction = remember { MutableInteractionSource() }
                        Surface(
                            shape = CircleShape,
                            color = if (isListening) YatraColors.destructive else MaterialTheme.colorScheme.primary,
                            shadowElevation = 0.dp,
                            interactionSource = micInteraction,
                            onClick = {
                                if (isListening) {
                                    statusMsg = "Processing your voice..."
                                    speechHelper.finishListening()
                                } else {
                                    val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                    if (granted) beginListening() else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            modifier = Modifier
                                .size(92.dp)
                                .tactilePressScale(micInteraction, pressedScale = 0.92f)
                                .testTag("speaking_mic_button")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                    contentDescription = if (isListening) "Stop recording" else "Tap to speak",
                                    tint = if (isListening) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                    }
                    ImmersiveAudioWaveform(
                        isActive = isListening,
                        audioLevel = audioLevel,
                        activeColor = YatraColors.destructive,
                        barCount = 13,
                        maxHeight = 30.dp
                    )
                    Text(
                        text = if (isListening) "Tap to finish recording" else "Tap mic and read aloud",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    AnimatedVisibility(visible = statusMsg != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (isListening) YatraColors.destructive else MaterialTheme.colorScheme.secondary)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = statusMsg.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isListening) YatraColors.destructive else MaterialTheme.colorScheme.secondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                    }
                    if (showPopupFallback && !isListening) {
                        YatraSecondaryButton(
                            text = "Use Voice Popup Instead",
                            leadingIcon = Icons.Rounded.Mic,
                            onClick = {
                                runCatching {
                                    voicePopupLauncher.launch(
                                        speechHelper.createVoicePopupIntent(prompt = "Say: ${prompt.english}")
                                    )
                                }.onFailure {
                                    statusMsg = "System voice popup is not installed on this device."
                                }
                            },
                            modifier = Modifier.testTag("speaking_voice_popup_button")
                        )
                    }
                }

                // Score report
                if (spokenText.isNotBlank()) {
                    val scoreColor = when {
                        accuracy >= 75 -> YatraColors.success
                        accuracy >= 40 -> MaterialTheme.colorScheme.secondary
                        else -> YatraColors.destructive
                    }
                    val bandLabel: String
                    val bandContainer: Color
                    val bandContent: Color
                    when {
                        accuracy >= 75 -> {
                            bandLabel = "Clear"
                            bandContainer = YatraColors.successContainer
                            bandContent = YatraColors.onSuccessContainer
                        }
                        accuracy >= 40 -> {
                            bandLabel = "Almost there"
                            bandContainer = YatraColors.warningContainer
                            bandContent = YatraColors.onWarningContainer
                        }
                        else -> {
                            bandLabel = "Try again"
                            bandContainer = YatraColors.destructiveContainer
                            bandContent = YatraColors.onDestructiveContainer
                        }
                    }
                    val scoreHint = when {
                        accuracy >= 75 -> "Your words were clearly recognised. Keep this pace."
                        accuracy >= 40 -> "A few words were missed. Tap Slow 0.65x and try again."
                        else -> "Try once more, pausing slightly between words."
                    }
                    Surface(
                        shape = RoundedCornerShape(YatraRadius.card),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                        shadowElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(YatraSpacing.sm)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(YatraSpacing.xs)
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    YatraEyebrow("Score report")
                                    Text(
                                        text = "What we heard:",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                YatraStamp(
                                    text = bandLabel,
                                    containerColor = bandContainer,
                                    contentColor = bandContent,
                                    borderColor = scoreColor.copy(alpha = 0.35f)
                                )
                            }
                            Text(
                                text = "\"$spokenText\"",
                                fontFamily = ReadingSerif,
                                fontSize = 18.sp,
                                lineHeight = 27.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            HorizontalDivider(color = YatraColors.hairlineBorder)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(YatraSpacing.md)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "$animatedAccuracy%",
                                        fontFamily = EditorialSerif,
                                        fontSize = 42.sp,
                                        lineHeight = 44.sp,
                                        color = scoreColor
                                    )
                                    Text(
                                        text = "ACCURACY",
                                        style = MaterialTheme.typography.labelSmall,
                                        letterSpacing = 1.2.sp,
                                        color = YatraColors.onSurfaceMuted
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AnimatedProgressBar(
                                        progress = accuracy / 100f,
                                        modifier = Modifier.fillMaxWidth(),
                                        height = 8.dp,
                                        color = scoreColor
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "WORDS MATCHED",
                                            style = MaterialTheme.typography.labelSmall,
                                            letterSpacing = 0.8.sp,
                                            color = YatraColors.onSurfaceMuted
                                        )
                                        Text(
                                            text = "$matchedWords / $totalWords",
                                            style = TabularMetricStyle,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        text = scoreHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            YatraSecondaryButton(
                                text = "Get AI Pronunciation Feedback",
                                loading = aiLoading,
                                leadingIcon = Icons.Rounded.AutoAwesome,
                                onClick = { aiTutorViewModel.getSpeakingFeedback(prompt.english, spokenText) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (aiFeedback != null) {
                                Surface(
                                    shape = RoundedCornerShape(YatraRadius.field),
                                    color = YatraColors.sageWash,
                                    border = BorderStroke(YatraStroke.hairline, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
                                    shadowElevation = 0.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        YatraEyebrow("Coach's note")
                                        GujaratiText(
                                            text = aiFeedback!!,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Practice ledger — session history
                if (history.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(YatraSpacing.xs)) {
                        YatraRouteRule()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = YatraSpacing.xxs),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            YatraEyebrow("Practice ledger")
                            Text(
                                text = "${history.size} ${if (history.size == 1) "TAKE" else "TAKES"}",
                                style = MaterialTheme.typography.labelSmall,
                                letterSpacing = 1.sp,
                                color = YatraColors.onSurfaceMuted
                            )
                        }
                        history.forEachIndexed { index, attempt ->
                            val rowContainer: Color
                            val rowContent: Color
                            when {
                                attempt.accuracy >= 75 -> {
                                    rowContainer = YatraColors.successContainer
                                    rowContent = YatraColors.onSuccessContainer
                                }
                                attempt.accuracy >= 40 -> {
                                    rowContainer = YatraColors.warningContainer
                                    rowContent = YatraColors.onWarningContainer
                                }
                                else -> {
                                    rowContainer = YatraColors.destructiveContainer
                                    rowContent = YatraColors.onDestructiveContainer
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(YatraSpacing.sm)
                            ) {
                                Text(
                                    text = (history.size - index).toString().padStart(2, '0'),
                                    fontFamily = EditorialSerif,
                                    fontSize = 21.sp,
                                    lineHeight = 23.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(1.dp)
                                ) {
                                    Text(
                                        text = attempt.sentence,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = YatraColors.onSurfaceMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "“${attempt.spoken}”",
                                        fontFamily = ReadingSerif,
                                        fontSize = 15.sp,
                                        lineHeight = 21.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                YatraStamp(
                                    text = "${attempt.accuracy}%",
                                    containerColor = rowContainer,
                                    contentColor = rowContent,
                                    borderColor = rowContent.copy(alpha = 0.25f)
                                )
                            }
                            if (index < history.lastIndex) {
                                HorizontalDivider(color = YatraColors.hairlineBorder)
                            }
                        }
                    }
                }

                // Next sentence
                Column(verticalArrangement = Arrangement.spacedBy(YatraSpacing.sm)) {
                    YatraRouteRule()
                    YatraSecondaryButton(
                        text = "Next Sentence • આગળનું વાક્ય",
                        onClick = {
                            idx++
                            spokenText = ""
                            statusMsg = null
                            hasAwardedForCurrent = false
                        },
                        height = YatraLayout.buttonHeightPrimary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
