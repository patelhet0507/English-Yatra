package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.SpeechInputHelper
import com.example.core.rememberTtsManager
import com.example.data.curriculum.RoleplayScenario
import com.example.data.curriculum.StoriesAndClinicData
import com.example.ui.components.GujaratiText
import com.example.ui.components.SpeakerIconButton
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraCard
import com.example.ui.components.YatraGhostButton
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraTopBar
import com.example.ui.theme.HeartCoral
import com.example.ui.theme.YatraLayout
import com.example.ui.viewmodel.SmartToolsViewModel

@Composable
fun RoleplayStudioScreen(
    smartViewModel: SmartToolsViewModel,
    onAwardXp: (String) -> Unit,
    onBack: () -> Unit
) {
    var activeScenario by remember { mutableStateOf<RoleplayScenario?>(null) }

    BackHandler {
        if (activeScenario != null) activeScenario = null else onBack()
    }

    val scenario = activeScenario
    if (scenario == null) {
        YatraAtmosphericBackground {
            Column(modifier = Modifier.fillMaxSize()) {
                YatraTopBar(
                    title = "Roleplay Studio",
                    subtitleGu = "સાચા જીવનની વાતચીતનો AI અભ્યાસ",
                    onBack = onBack,
                    backTestTag = "roleplay_back_button"
                )
                BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    val useTwoCol = maxWidth >= 680.dp
                    val scenarios = StoriesAndClinicData.roleplayScenarios
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = if (useTwoCol) YatraLayout.maxWideWidth else YatraLayout.maxContentWidth),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (useTwoCol) {
                            val pairs = scenarios.chunked(2)
                            items(pairs, key = { row -> row.joinToString("_") { it.id } }) { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowItems.forEach { sc ->
                                        Box(modifier = Modifier.weight(1f)) {
                                            RoleplayScenarioCard(
                                                sc = sc,
                                                onStart = {
                                                    smartViewModel.startRoleplay(sc.openingLine, sc.openingGu)
                                                    activeScenario = sc
                                                }
                                            )
                                        }
                                    }
                                    if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        } else {
                            items(scenarios, key = { it.id }) { sc ->
                                RoleplayScenarioCard(
                                    sc = sc,
                                    onStart = {
                                        smartViewModel.startRoleplay(sc.openingLine, sc.openingGu)
                                        activeScenario = sc
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
        return
    }

    val context = LocalContext.current
    val tts = rememberTtsManager()
    val speechHelper = remember(context.applicationContext) { SpeechInputHelper(context.applicationContext) }
    DisposableEffect(speechHelper) { onDispose { speechHelper.destroy() } }

    val messages by smartViewModel.roleplayMessages.collectAsStateWithLifecycle()
    val isLoading by smartViewModel.roleplayLoading.collectAsStateWithLifecycle()
    val error by smartViewModel.roleplayError.collectAsStateWithLifecycle()
    var inputText by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var micStatus by remember { mutableStateOf<String?>(null) }
    var showPopupOption by remember { mutableStateOf(!speechHelper.isAvailable) }
    var xpAwarded by remember(scenario.id) { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val voicePopupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val heard = res.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull { it.isNotBlank() }
                ?.trim()
            if (!heard.isNullOrEmpty()) {
                inputText = heard
                micStatus = null
                showPopupOption = false
            }
        }
    }

    fun startRoleplayMic() {
        isListening = true
        micStatus = "Listening — speak your reply..."
        speechHelper.startListening(
            onReady = { micStatus = "Listening now..." },
            onPartial = { inputText = it },
            onResult = {
                isListening = false
                inputText = it
                micStatus = null
                showPopupOption = false
            },
            onError = { err ->
                isListening = false
                micStatus = err
                showPopupOption = true
            }
        )
    }

    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startRoleplayMic()
        else micStatus = "Microphone permission is required to speak replies."
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
        if (!xpAwarded && messages.count { it.isUser } >= 2) {
            xpAwarded = true
            onAwardXp(scenario.title)
        }
    }

    YatraAtmosphericBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            YatraTopBar(
                title = "${scenario.emoji} ${scenario.title}",
                subtitleGu = scenario.titleGu,
                onBack = { activeScenario = null }
            )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(scenario.usefulPhrases) { phrase ->
                Surface(
                    onClick = { inputText = phrase },
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f))
                ) {
                    Text(
                        phrase,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                    )
                }
            }
        }

        if (error != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Text(error!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(10.dp))
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 18.dp, topEnd = 18.dp,
                            bottomStart = if (msg.isUser) 18.dp else 4.dp,
                            bottomEnd = if (msg.isUser) 4.dp else 18.dp
                        ),
                        color = if (msg.isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = if (msg.isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.72f)),
                        shadowElevation = 1.dp,
                        modifier = Modifier.widthIn(max = 310.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                            if (msg.coachTip.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                ) {
                                    GujaratiText(
                                        msg.coachTip,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                            }
                            if (!msg.isUser) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    SpeakerIconButton(onClick = { tts.speak(msg.text) }, contentDescription = "Listen")
                                }
                            }
                        }
                    }
                }
            }
            if (isLoading) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Text("Partner is replying...", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        if (micStatus != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isListening) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        micStatus!!,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    if (showPopupOption && !isListening) {
                        YatraGhostButton(
                            text = "Voice Popup",
                            onClick = {
                                runCatching {
                                    voicePopupLauncher.launch(
                                        speechHelper.createVoicePopupIntent(prompt = "Speak your reply")
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    if (isListening) {
                        micStatus = "Finishing recording..."
                        speechHelper.finishListening()
                    } else {
                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                        if (granted) startRoleplayMic() else micPermission.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isListening) HeartCoral else MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Icon(
                    imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                    contentDescription = if (isListening) "Stop recording" else "Speak reply",
                    tint = if (isListening) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Spacer(Modifier.width(6.dp))
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Speak or type in English...") },
                singleLine = false,
                maxLines = 3,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.weight(1f).testTag("roleplay_input")
            )
            Spacer(Modifier.width(6.dp))
            IconButton(
                onClick = {
                    if (inputText.isNotBlank()) {
                        smartViewModel.sendRoleplayTurn(scenario.partnerRole, inputText)
                        inputText = ""
                    }
                },
                enabled = !isLoading && inputText.isNotBlank(),
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send reply", tint = MaterialTheme.colorScheme.onPrimary)
            }
        }
        }
    }
}

@Composable
private fun RoleplayScenarioCard(
    sc: RoleplayScenario,
    onStart: () -> Unit
) {
    YatraCard(
        shape = RoundedCornerShape(22.dp),
        onClick = onStart,
        modifier = Modifier.fillMaxWidth().testTag("roleplay_card_${sc.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(sc.emoji, fontSize = 36.sp)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(sc.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                GujaratiText(sc.titleGu, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                Text("${sc.difficulty} • ${sc.partnerRole}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(8.dp))
            YatraPrimaryButton(
                text = "Start",
                onClick = onStart,
                height = YatraLayout.buttonHeightCompact
            )
        }
    }
}
