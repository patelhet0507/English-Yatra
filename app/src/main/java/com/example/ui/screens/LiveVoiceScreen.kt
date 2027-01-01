package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.core.SpeechInputHelper
import com.example.core.VoiceMetrics
import com.example.core.formatAiUserError
import com.example.core.rememberTtsManager
import com.example.data.repository.GeminiCoachExtras
import com.example.ui.components.GujaratiText
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraTextField
import com.example.ui.components.YatraTopBar
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private data class LiveVoiceTurn(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val metaNote: String? = null
)

@Composable
fun LiveVoiceScreen(
    onAwardXp: (Long, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tts = rememberTtsManager()
    val speechHelper = remember(context) { SpeechInputHelper(context) }
    val aiExtras = remember { GeminiCoachExtras() }

    val turns = remember {
        mutableStateListOf(
            LiveVoiceTurn(
                id = "greet",
                isUser = false,
                text = "Hi! I am Mitra. Tap the mic and tell me about your day in English."
            )
        )
    }
    val history = remember { mutableListOf<Content>() }
    val listState = rememberLazyListState()

    var isListening by remember { mutableStateOf(false) }
    var isThinking by remember { mutableStateOf(false) }
    var speakReplies by remember { mutableStateOf(true) }
    var partialText by remember { mutableStateOf("") }
    var typedFallback by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var audioLevel by remember { mutableFloatStateOf(0f) }
    var listenStartMs by remember { mutableLongStateOf(0L) }
    var lastAnalysis by remember { mutableStateOf<VoiceMetrics.SpeechAnalysis?>(null) }
    var totalFillers by remember { mutableStateOf(0) }

    val pulseScale by animateFloatAsState(
        targetValue = if (isListening) 1f + (audioLevel * 0.24f) else 1f,
        animationSpec = tween(110),
        label = "voice_pulse"
    )

    DisposableEffect(Unit) {
        onDispose {
            speechHelper.destroy()
            tts.stop()
        }
    }

    LaunchedEffect(turns.size) {
        if (turns.isNotEmpty()) {
            listState.animateScrollToItem(turns.lastIndex)
        }
    }

    val sendSpokenMessage: (String, Float) -> Unit = { text, secs ->
        val clean = text.trim()
        if (clean.isNotEmpty()) {
            val analysis = VoiceMetrics.analyze(clean, secs)
            lastAnalysis = analysis
            totalFillers += analysis.fillerCount
            val meta = buildString {
                append("${analysis.wordsPerMinute} wpm · ${analysis.paceLabel}")
                if (analysis.fillerCount > 0) {
                    append(" · ${analysis.fillerCount} filler (${analysis.fillersFound.joinToString()})")
                }
            }
            turns.add(LiveVoiceTurn("u_${System.currentTimeMillis()}", true, clean, meta))
            isThinking = true
            errorMsg = null
            scope.launch {
                try {
                    val reply = aiExtras.sendVoiceTurn(history.toList(), clean)
                    if (reply.isNotBlank()) {
                        history.add(content("user") { text(clean) })
                        history.add(content("model") { text(reply) })
                        turns.add(LiveVoiceTurn("m_${System.currentTimeMillis()}", false, reply))
                        if (speakReplies) tts.speakWithAccent(reply, "en-IN", 0.96f)
                        onAwardXp(15L, "Live voice conversation turn")
                    } else {
                        errorMsg = "Could not hear a reply from the coach. Please try again."
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    errorMsg = formatAiUserError(e, fallback = "Voice coach could not respond right now.")
                } finally {
                    isThinking = false
                }
            }
        }
    }

    val startMic: () -> Unit = {
        errorMsg = null
        partialText = ""
        listenStartMs = System.currentTimeMillis()
        isListening = true
        speechHelper.startListening(
            languageTag = "en-IN",
            onReady = { isListening = true },
            onPartial = { partialText = it },
            onResult = { result ->
                isListening = false
                audioLevel = 0f
                partialText = ""
                val elapsed = ((System.currentTimeMillis() - listenStartMs) / 1000f).coerceAtLeast(2f)
                sendSpokenMessage(result, elapsed)
            },
            onError = { msg ->
                isListening = false
                audioLevel = 0f
                errorMsg = msg
            },
            onAudioLevel = { audioLevel = it }
        )
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startMic() else errorMsg = "Microphone permission is needed for live voice calls."
    }

    val onMicTap: () -> Unit = {
        if (isListening) {
            speechHelper.finishListening()
        } else {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) startMic() else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    YatraAtmosphericBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            YatraTopBar(
                title = "Live Voice Coach",
                subtitleGu = "સીધી અંગ્રેજી વાતચીત અને ફિલર-વર્ડ ચેક",
                onBack = onBack,
                backTestTag = "live_voice_back_button",
                leadingIcon = Icons.Rounded.GraphicEq
            )
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Column(
                    modifier = Modifier
                        .widthIn(max = YatraLayout.maxContentWidth)
                        .fillMaxSize()
                        .padding(horizontal = YatraLayout.screenHorizontal)
                ) {
                    Spacer(Modifier.height(10.dp))
                    // Live pacing banner
                    val accent = MaterialTheme.colorScheme.primary
                    Surface(
                        shape = RoundedCornerShape(YatraRadius.card),
                        color = YatraColors.elevatedSurface,
                        border = BorderStroke(YatraStroke.hairline, accent.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .matchParentSize()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .width(4.dp)
                                        .background(accent)
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (lastAnalysis != null) YatraColors.success else accent.copy(alpha = 0.65f))
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        YatraEyebrow("Voice telemetry", color = accent)
                                        Text(
                                            text = lastAnalysis?.let {
                                                "${it.wordsPerMinute} WPM · ${it.paceLabel} · $totalFillers total fillers"
                                            } ?: "Speak naturally — fillers & pace tracked live",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        "Speak back",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Switch(checked = speakReplies, onCheckedChange = { speakReplies = it })
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(turns, key = { it.id }) { turn ->
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = if (turn.isUser) Alignment.End else Alignment.Start
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(YatraRadius.card),
                                    color = if (turn.isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    border = if (turn.isUser) null else BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                                    modifier = Modifier.widthIn(max = 310.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = turn.text,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (turn.isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (!turn.isUser) {
                                            IconButton(
                                                onClick = { tts.speakWithAccent(turn.text, "en-IN", 0.96f) },
                                                modifier = Modifier.testTag("live_voice_play_${turn.id}")
                                            ) {
                                                Icon(
                                                    Icons.Rounded.VolumeUp,
                                                    contentDescription = "Play coach reply",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                turn.metaNote?.let { note ->
                                    Text(
                                        text = note,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = YatraColors.onSurfaceMuted,
                                        modifier = Modifier.padding(top = 3.dp, end = 4.dp)
                                    )
                                }
                            }
                        }
                        if (isThinking) {
                            item(key = "thinking") {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(vertical = 4.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Text("Mitra is thinking...", style = MaterialTheme.typography.bodySmall, color = YatraColors.onSurfaceMuted)
                                }
                            }
                        }
                    }

                    if (!errorMsg.isNullOrBlank()) {
                        Text(
                            text = errorMsg.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        )
                    }

                    if (partialText.isNotBlank()) {
                        Text(
                            text = "\"$partialText\"",
                            fontFamily = EditorialSerif,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                        )
                    }

                    // Mic control dock
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        YatraTextField(
                            value = typedFallback,
                            onValueChange = { typedFallback = it },
                            placeholder = "Or type a reply...",
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("live_voice_input")
                        )
                        if (typedFallback.isNotBlank()) {
                            YatraSecondaryButton(
                                text = "Send",
                                onClick = {
                                    val msg = typedFallback
                                    typedFallback = ""
                                    sendSpokenMessage(msg, 6f)
                                },
                                modifier = Modifier.testTag("live_voice_send_button")
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            onClick = onMicTap,
                            shape = CircleShape,
                            color = if (isListening) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(68.dp)
                                .scale(pulseScale)
                                .testTag("live_voice_mic_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                    contentDescription = if (isListening) "Stop listening" else "Tap to speak",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                    GujaratiText(
                        text = if (isListening) "સાંભળી રહ્યો છું... પૂરું થાય એટલે ફરી ટેપ કરો" else "બોલવા માટે માઈક ટેપ કરો — અંગ્રેજીમાં જવાબ આપો",
                        fontSize = 12.sp,
                        color = YatraColors.onSurfaceMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    )
                }
            }
        }
    }
}
