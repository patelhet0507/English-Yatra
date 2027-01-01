package com.example.ui.screens

import android.Manifest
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.core.SpeechInputHelper
import com.example.core.VoiceMetrics
import com.example.core.rememberTtsManager
import com.example.data.curriculum.LearningHubCatalog
import com.example.ui.components.GujaratiText
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraSegmentedControl
import com.example.ui.components.YatraStamp
import com.example.ui.components.YatraTopBar
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ShadowingLabScreen(
    onAwardXp: (Long, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tts = rememberTtsManager()
    val speechHelper = remember(context) { SpeechInputHelper(context) }

    val dialogues = LearningHubCatalog.shadowingDialogues
    var selectedDialogueIdx by remember { mutableIntStateOf(0) }
    val dialogue = dialogues[selectedDialogueIdx]

    val speedOptions = listOf("0.75×" to 0.75f, "1.0×" to 1.0f, "1.25×" to 1.25f)
    var speedIdx by remember { mutableIntStateOf(1) }
    val accentOptions = listOf("IN" to "en-IN", "US" to "en-US", "UK" to "en-GB")
    var accentIdx by remember { mutableIntStateOf(0) }

    var activeMicLine by remember { mutableIntStateOf(-1) }
    var activePlayingLine by remember { mutableIntStateOf(-1) }
    var statusError by remember { mutableStateOf<String?>(null) }
    val scores = remember { mutableStateMapOf<String, Int>() }
    val spokenMap = remember { mutableStateMapOf<String, String>() }
    var pendingLineIndex by remember { mutableIntStateOf(-1) }

    DisposableEffect(Unit) {
        onDispose {
            speechHelper.destroy()
            tts.stop()
        }
    }

    val beginRepeat: (Int) -> Unit = { idx ->
        val line = dialogue.lines[idx]
        statusError = null
        activeMicLine = idx
        speechHelper.startListening(
            languageTag = accentOptions[accentIdx].second,
            onReady = { activeMicLine = idx },
            onPartial = { spokenMap["${dialogue.id}_$idx"] = it },
            onResult = { spoken ->
                activeMicLine = -1
                val key = "${dialogue.id}_$idx"
                spokenMap[key] = spoken
                val acc = VoiceMetrics.shadowingAccuracy(line.english, spoken)
                scores[key] = acc
                if (acc >= 60) {
                    onAwardXp(10L, "Shadowing accuracy $acc% (${dialogue.title})")
                }
            },
            onError = { msg ->
                activeMicLine = -1
                statusError = msg
            }
        )
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && pendingLineIndex >= 0) beginRepeat(pendingLineIndex)
        else statusError = "Microphone permission is needed to check your shadowing repeat."
    }

    val requestRepeat: (Int) -> Unit = { idx ->
        if (activeMicLine == idx) {
            speechHelper.finishListening()
        } else {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) beginRepeat(idx)
            else {
                pendingLineIndex = idx
                micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    YatraAtmosphericBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            YatraTopBar(
                title = "Shadowing Lab",
                subtitleGu = "સ્પીડ અને એક્સેન્ટ સાથે સાંભળો અને દોહરાવો",
                onBack = onBack,
                backTestTag = "shadowing_back_button",
                leadingIcon = Icons.Rounded.Headphones
            )
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = YatraLayout.maxContentWidth)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = YatraLayout.screenHorizontal, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        YatraSegmentedControl(
                            options = dialogues.map { it.contextTag },
                            selectedIndex = selectedDialogueIdx,
                            onSelect = {
                                selectedDialogueIdx = it
                                activePlayingLine = -1
                                statusError = null
                                tts.stop()
                            }
                        )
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
                                YatraEyebrow("Dialogue · ${dialogue.contextTag}")
                                Text(
                                    text = dialogue.title,
                                    fontFamily = EditorialSerif,
                                    fontSize = 26.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                GujaratiText(dialogue.titleGu, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Speed", style = MaterialTheme.typography.labelSmall, color = YatraColors.onSurfaceMuted)
                                        YatraSegmentedControl(
                                            options = speedOptions.map { it.first },
                                            selectedIndex = speedIdx,
                                            onSelect = { speedIdx = it }
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Accent", style = MaterialTheme.typography.labelSmall, color = YatraColors.onSurfaceMuted)
                                        YatraSegmentedControl(
                                            options = accentOptions.map { it.first },
                                            selectedIndex = accentIdx,
                                            onSelect = { accentIdx = it }
                                        )
                                    }
                                }
                                YatraPrimaryButton(
                                    text = if (activePlayingLine >= 0) "Playing full dialogue..." else "Play full dialogue",
                                    onClick = {
                                        scope.launch {
                                            dialogue.lines.forEachIndexed { idx, line ->
                                                activePlayingLine = idx
                                                tts.speakWithAccent(
                                                    text = line.english,
                                                    localeTag = accentOptions[accentIdx].second,
                                                    speechRate = speedOptions[speedIdx].second
                                                )
                                                delay((line.english.length * 68L / speedOptions[speedIdx].second).toLong().coerceIn(2200L, 6500L))
                                            }
                                            activePlayingLine = -1
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("shadowing_play_all")
                                )
                            }
                        }
                    }
                    if (!statusError.isNullOrBlank()) {
                        item {
                            Text(
                                text = statusError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    itemsIndexed(dialogue.lines) { idx, line ->
                        val key = "${dialogue.id}_$idx"
                        val score = scores[key]
                        val spoken = spokenMap[key]
                        Surface(
                            shape = RoundedCornerShape(YatraRadius.card),
                            color = if (activePlayingLine == idx) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = line.speaker.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (score != null) {
                                        YatraStamp(
                                            text = "$score% match",
                                            containerColor = if (score >= 75) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = if (score >= 75) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                                Text(
                                    text = line.english,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                GujaratiText(line.gujarati, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (!spoken.isNullOrBlank()) {
                                    Text(
                                        text = "You said: \"$spoken\"",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    YatraSecondaryButton(
                                        text = "Listen",
                                        onClick = {
                                            activePlayingLine = idx
                                            tts.speakWithAccent(
                                                line.english,
                                                accentOptions[accentIdx].second,
                                                speedOptions[speedIdx].second
                                            )
                                        },
                                        modifier = Modifier.weight(1f).testTag("shadowing_listen_$idx")
                                    )
                                    YatraPrimaryButton(
                                        text = if (activeMicLine == idx) "Stop & Check" else "Repeat",
                                        onClick = { requestRepeat(idx) },
                                        modifier = Modifier.weight(1f).testTag("shadowing_repeat_$idx")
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
