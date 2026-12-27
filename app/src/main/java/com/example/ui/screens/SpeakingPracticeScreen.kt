package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.SpeechInputHelper
import com.example.core.rememberTtsManager
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.GujaratiText
import com.example.ui.components.YatraCard
import com.example.ui.components.YatraMotion
import com.example.ui.components.YatraTopBar
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.HeartCoral
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TabularMetricStyle
import com.example.ui.viewmodel.AiTutorViewModel

private data class SpeakingPrompt(val english: String, val gujarati: String, val pron: String)

private val SPEAKING_PROMPTS = listOf(
    SpeakingPrompt("Good morning, how are you today?", "સુપ્રભાત, આજે તમે કેમ છો?", "ગુડ મોર્નિંગ, હાઉ આર યુ ટુડે?"),
    SpeakingPrompt("My name is Het and I am learning English.", "મારું નામ હેત છે અને હું અંગ્રેજી શીખી રહ્યો છું.", "માય નેમ ઇઝ હેત એન્ડ આઈ એમ લર્નિંગ ઈંગ્લિશ."),
    SpeakingPrompt("Excuse me, where is the railway station?", "માફ કરશો, રેલવે સ્ટેશન ક્યાં છે?", "એક્સક્યુઝ મી, વેર ઇઝ ધ રેલવે સ્ટેશન?"),
    SpeakingPrompt("Could you please repeat that slowly?", "શું તમે કૃપા કરીને તે ધીમેથી ફરી કહેશો?", "કુડ યુ પ્લીઝ રિપીટ ધેટ સ્લોલી?"),
    SpeakingPrompt("I practice speaking English every single day.", "હું દરરોજ અંગ્રેજી બોલવાનો અભ્યાસ કરું છું.", "આઈ પ્રેક્ટિસ સ્પીકિંગ ઈંગ્લિશ એવરી સિંગલ ડે."),
    SpeakingPrompt("Thank you so much for this wonderful opportunity.", "આ સુંદર તક માટે તમારો ખૂબ ખૂબ આભાર.", "થેંક યુ સો મચ ફોર ધિસ વન્ડરફુલ ઓપોર્ચ્યુનિટી.")
)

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

    val aiFeedback by aiTutorViewModel.speakingFeedback.collectAsStateWithLifecycle()
    val aiLoading by aiTutorViewModel.speakingLoading.collectAsStateWithLifecycle()

    val prompt = SPEAKING_PROMPTS[idx % SPEAKING_PROMPTS.size]

    fun handleRecognizedSpeech(result: String) {
        spokenText = result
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

    val accuracy = remember(spokenText, prompt.english) {
        if (spokenText.isBlank()) 0
        else {
            val targetWords = prompt.english.lowercase().replace(Regex("[^a-z0-9 ]"), "").split(" ").filter { it.isNotBlank() }
            val heardWords = spokenText.lowercase().replace(Regex("[^a-z0-9 ]"), "").split(" ").toSet()
            if (targetWords.isEmpty()) 0 else (targetWords.count { it in heardWords } * 100) / targetWords.size
        }
    }

    val reducedMotion = rememberPrefersReducedMotion()
    val animatedAccuracy by animateIntAsState(
        targetValue = accuracy,
        animationSpec = if (reducedMotion) tween(0) else tween(YatraMotion.DurationEmphasis),
        label = "speaking_accuracy"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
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
                .widthIn(max = 600.dp)
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!speechHelper.isAvailable) {
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                    GujaratiText(
                        "આ ઉપકરણ પર Speech Recognition ઉપલબ્ધ નથી — તમે audio સાંભળીને જાતે બોલવાનો અભ્યાસ કરી શકો છો.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            AnimatedContent(
                targetState = idx,
                transitionSpec = {
                    if (reducedMotion) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    else fadeIn(tween(YatraMotion.DurationStandard)) togetherWith fadeOut(tween(YatraMotion.DurationFast))
                },
                label = "speaking_prompt_transition"
            ) { _ ->
                YatraCard(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                            Text(
                                "Sentence ${(idx % SPEAKING_PROMPTS.size) + 1} of ${SPEAKING_PROMPTS.size}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = prompt.english,
                            fontFamily = FredokaDisplay,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(8.dp))
                        GujaratiText(prompt.gujarati, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
                        GujaratiText("🔊 ${prompt.pron}", fontSize = 13.sp, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { tts.speak(prompt.english, false) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Listen", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { tts.speak(prompt.english, true) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Slow 0.65x")
                            }
                        }
                    }
                }
            }

            // Live Mic Button with reactive audio halo & sound bars
            val haloScale by animateFloatAsState(
                targetValue = if (isListening) 1f + (audioLevel * 0.42f) else 1f,
                animationSpec = tween(durationMillis = 120),
                label = "mic_halo_scale"
            )
            Box(
                modifier = Modifier.size(126.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isListening) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .scale(haloScale)
                            .clip(CircleShape)
                            .background(HeartCoral.copy(alpha = 0.24f))
                    )
                }
                val micInteraction = remember { MutableInteractionSource() }
                Surface(
                    shape = CircleShape,
                    color = if (isListening) HeartCoral else MaterialTheme.colorScheme.primary,
                    shadowElevation = if (isListening) 10.dp else 6.dp,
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
                            if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = if (isListening) "Stop recording" else "Tap to speak",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }
            }
            if (isListening) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.height(28.dp)
                ) {
                    listOf(0.55f, 0.9f, 1.0f, 0.85f, 0.55f).forEach { mult ->
                        val barH by animateFloatAsState(
                            targetValue = (6f + audioLevel * 22f * mult).coerceIn(6f, 28f),
                            animationSpec = tween(durationMillis = 90),
                            label = "wave_bar"
                        )
                        Box(
                            modifier = Modifier
                                .width(5.dp)
                                .height(barH.dp)
                                .clip(RoundedCornerShape(50))
                                .background(HeartCoral)
                        )
                    }
                }
            }
            Text(
                if (isListening) "Tap to finish recording" else "Tap mic and read aloud",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (statusMsg != null) {
                Text(statusMsg!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary, textAlign = TextAlign.Center)
            }

            if (showPopupFallback && !isListening) {
                OutlinedButton(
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
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Use Voice Popup Instead")
                }
            }

            if (spokenText.isNotBlank()) {
                YatraCard(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("What we heard:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("\"$spokenText\"", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AnimatedProgressBar(
                                progress = accuracy / 100f,
                                modifier = Modifier.weight(1f),
                                height = 8.dp,
                                color = if (accuracy >= 75) SuccessGreen else MaterialTheme.colorScheme.secondary
                            )
                            Text("$animatedAccuracy%", style = TabularMetricStyle, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                        OutlinedButton(
                            onClick = { aiTutorViewModel.getSpeakingFeedback(prompt.english, spokenText) },
                            enabled = !aiLoading,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            if (aiLoading) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            else {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Get AI Pronunciation Feedback", fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (aiFeedback != null) {
                            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)) {
                                GujaratiText(aiFeedback!!, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(12.dp))
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    idx++
                    spokenText = ""
                    statusMsg = null
                    hasAwardedForCurrent = false
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Next Sentence • આગળનું વાક્ય")
            }
        }
    }
}
