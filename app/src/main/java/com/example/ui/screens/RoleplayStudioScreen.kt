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
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.SpeechInputHelper
import com.example.core.rememberTtsManager
import com.example.data.curriculum.RoleplayScenario
import com.example.data.curriculum.StoriesAndClinicData
import com.example.ui.components.GujaratiText
import com.example.ui.components.ImmersiveAudioWaveform
import com.example.ui.components.SpeakerIconButton
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraGhostButton
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraRouteRule
import com.example.ui.components.YatraStamp
import com.example.ui.components.YatraTopBar
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.ReadingSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraSpacing
import com.example.ui.theme.YatraStroke
import com.example.ui.viewmodel.SmartToolsViewModel

/**
 * "Roleplay Theatre" — scenarios staged as playbills, the conversation presented
 * as a playscript with Lora dialogue lines, and coach tips framed as director's notes.
 */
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
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val useTwoCol = maxWidth >= 680.dp
                    val scenarios = StoriesAndClinicData.roleplayScenarios
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = if (useTwoCol) YatraLayout.maxWideWidth else YatraLayout.maxContentWidth),
                        contentPadding = PaddingValues(
                            horizontal = YatraLayout.screenHorizontal,
                            vertical = YatraSpacing.lg
                        )
                    ) {
                        item(key = "roleplay_masthead") {
                            Column(
                                modifier = Modifier.padding(bottom = YatraSpacing.md),
                                verticalArrangement = Arrangement.spacedBy(YatraSpacing.xs)
                            ) {
                                YatraEyebrow("Roleplay Theatre")
                                Text(
                                    text = "Step onto the stage and speak.",
                                    fontFamily = EditorialSerif,
                                    fontSize = 28.sp,
                                    lineHeight = 32.sp,
                                    letterSpacing = (-0.3).sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                GujaratiText(
                                    text = "આજની પ્લેબિલ પસંદ કરો, પાત્ર બનો અને વાતચીત શરૂ કરો.",
                                    fontSize = 13.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(YatraSpacing.xxs))
                                YatraRouteRule()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = YatraSpacing.xxs),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "PLAYBILL",
                                        style = MaterialTheme.typography.labelSmall,
                                        letterSpacing = 1.4.sp,
                                        color = YatraColors.onSurfaceMuted
                                    )
                                    Text(
                                        text = "${scenarios.size} SCENES · OPEN-ENDED DIALOGUE",
                                        style = MaterialTheme.typography.labelSmall,
                                        letterSpacing = 1.sp,
                                        color = YatraColors.onSurfaceMuted
                                    )
                                }
                            }
                        }

                        if (useTwoCol) {
                            itemsIndexed(
                                items = scenarios.chunked(2),
                                key = { _, row -> row.joinToString("_") { it.id } }
                            ) { rowIndex, rowItems ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = YatraSpacing.sm),
                                    horizontalArrangement = Arrangement.spacedBy(YatraSpacing.sm)
                                ) {
                                    rowItems.forEachIndexed { colIndex, sc ->
                                        RoleplayPlaybill(
                                            sc = sc,
                                            sceneNumber = rowIndex * 2 + colIndex + 1,
                                            onStart = {
                                                smartViewModel.startRoleplay(sc.openingLine, sc.openingGu)
                                                activeScenario = sc
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        } else {
                            itemsIndexed(items = scenarios, key = { _, sc -> sc.id }) { index, sc ->
                                RoleplayPlaybill(
                                    sc = sc,
                                    sceneNumber = index + 1,
                                    onStart = {
                                        smartViewModel.startRoleplay(sc.openingLine, sc.openingGu)
                                        activeScenario = sc
                                    },
                                    modifier = Modifier.padding(bottom = YatraSpacing.sm)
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

    val sceneIndex = remember(scenario.id) {
        StoriesAndClinicData.roleplayScenarios.indexOfFirst { it.id == scenario.id }
    }
    val sceneCode = ((if (sceneIndex >= 0) sceneIndex else 0) + 1).toString().padStart(2, '0')

    YatraAtmosphericBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            YatraTopBar(
                title = "${scenario.emoji} ${scenario.title}",
                subtitleGu = scenario.titleGu,
                onBack = { activeScenario = null }
            )

            // Scene placard: scene number, difficulty, setting and cue phrases
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(top = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = YatraLayout.screenHorizontal),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(YatraSpacing.xs)
                ) {
                    YatraStamp(
                        text = "Scene $sceneCode",
                        containerColor = YatraColors.clayWash,
                        contentColor = MaterialTheme.colorScheme.secondary,
                        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)
                    )
                    YatraStamp(
                        text = scenario.difficulty,
                        containerColor = YatraColors.mutedSurface,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        borderColor = YatraColors.hairlineBorder
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = YatraLayout.screenHorizontal),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(YatraSpacing.xs)
                ) {
                    Text(
                        text = "SETTING",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.2.sp,
                        color = YatraColors.onSurfaceMuted
                    )
                    Text(
                        text = scenario.partnerRole,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                YatraEyebrow(
                    text = "Useful phrases — tap to use",
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(horizontal = YatraLayout.screenHorizontal)
                )
                Spacer(Modifier.height(4.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = YatraLayout.screenHorizontal),
                    horizontalArrangement = Arrangement.spacedBy(YatraSpacing.xs)
                ) {
                    items(scenario.usefulPhrases) { phrase ->
                        val phraseInteraction = remember(phrase) { MutableInteractionSource() }
                        Surface(
                            onClick = { inputText = phrase },
                            interactionSource = phraseInteraction,
                            shape = RoundedCornerShape(YatraRadius.chip),
                            color = YatraColors.clayWash,
                            border = BorderStroke(
                                YatraStroke.hairline,
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)
                            ),
                            shadowElevation = 0.dp,
                            modifier = Modifier.tactilePressScale(phraseInteraction, pressedScale = 0.96f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = phrase,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = YatraColors.hairlineBorder.copy(alpha = 0.8f))
            }

            if (error != null) {
                Surface(
                    shape = RoundedCornerShape(YatraRadius.field),
                    color = YatraColors.destructiveContainer,
                    border = BorderStroke(YatraStroke.hairline, YatraColors.destructive.copy(alpha = 0.3f)),
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = YatraLayout.screenHorizontal, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = YatraColors.onDestructiveContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Scene paused",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = YatraColors.onDestructiveContainer
                            )
                            Text(
                                text = error!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = YatraColors.onDestructiveContainer
                            )
                        }
                    }
                }
            }

            // Script rule
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = YatraLayout.screenHorizontal, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(YatraSpacing.xs)
            ) {
                Text(
                    text = "THE SCRIPT",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.4.sp,
                    color = YatraColors.onSurfaceMuted
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(YatraStroke.hairline)
                        .background(YatraColors.hairlineBorder)
                )
                Text(
                    text = "SCENE $sceneCode",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.4.sp,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            // Transcript — playscript with speaker labels and Lora dialogue
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = YatraLayout.maxContentWidth),
                    contentPadding = PaddingValues(
                        start = YatraLayout.screenHorizontal,
                        end = YatraLayout.screenHorizontal,
                        top = 4.dp,
                        bottom = YatraSpacing.sm
                    ),
                    verticalArrangement = Arrangement.spacedBy(YatraSpacing.md)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        if (msg.isUser) {
                            UserScriptLine(text = msg.text)
                        } else {
                            PartnerScriptLine(
                                text = msg.text,
                                coachTip = msg.coachTip,
                                onSpeak = { tts.speak(msg.text) }
                            )
                        }
                    }
                    if (isLoading) {
                        item(key = "partner_replying") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                                Text(
                                    text = "Partner is replying...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (micStatus != null) {
                Surface(
                    shape = RoundedCornerShape(YatraRadius.field),
                    color = if (isListening) YatraColors.sageWash else YatraColors.clayWash,
                    border = BorderStroke(
                        YatraStroke.hairline,
                        (if (isListening) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary).copy(alpha = 0.22f)
                    ),
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = YatraLayout.screenHorizontal, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isListening) {
                            ImmersiveAudioWaveform(
                                isActive = true,
                                audioLevel = 0.45f,
                                activeColor = YatraColors.destructive,
                                barCount = 5,
                                maxHeight = 18.dp
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondary)
                            )
                        }
                        Text(
                            text = micStatus!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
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

            // Composer anchored beneath the script
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                HorizontalDivider(color = YatraColors.hairlineBorder)
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = YatraLayout.maxContentWidth)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = {
                                if (isListening) {
                                    micStatus = "Finishing recording..."
                                    speechHelper.finishListening()
                                } else {
                                    val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                    if (granted) startRoleplayMic() else micPermission.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            shape = RoundedCornerShape(YatraRadius.chip),
                            color = if (isListening) YatraColors.destructive else YatraColors.mutedSurface,
                            border = BorderStroke(
                                YatraStroke.hairline,
                                if (isListening) YatraColors.destructive else YatraColors.hairlineBorder
                            ),
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("roleplay_mic_button")
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                    contentDescription = if (isListening) "Stop recording" else "Speak reply",
                                    tint = if (isListening) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = {
                                Text(
                                    text = "Speak or type in English...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = YatraColors.onSurfaceMuted
                                )
                            },
                            singleLine = false,
                            maxLines = 3,
                            shape = RoundedCornerShape(YatraRadius.field),
                            textStyle = MaterialTheme.typography.bodyLarge,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                focusedContainerColor = MaterialTheme.colorScheme.background,
                                unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                cursorColor = MaterialTheme.colorScheme.primary,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = YatraColors.hairlineBorder,
                                focusedPlaceholderColor = YatraColors.onSurfaceMuted,
                                unfocusedPlaceholderColor = YatraColors.onSurfaceMuted
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("roleplay_input")
                        )
                        val canSend = !isLoading && inputText.isNotBlank()
                        Surface(
                            onClick = {
                                if (inputText.isNotBlank()) {
                                    smartViewModel.sendRoleplayTurn(scenario.partnerRole, inputText)
                                    inputText = ""
                                }
                            },
                            enabled = canSend,
                            shape = RoundedCornerShape(YatraRadius.chip),
                            color = if (canSend) MaterialTheme.colorScheme.primary else YatraColors.mutedSurface,
                            border = BorderStroke(
                                YatraStroke.hairline,
                                if (canSend) MaterialTheme.colorScheme.primary else YatraColors.hairlineBorder
                            ),
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("roleplay_send_button")
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "Send reply",
                                    tint = if (canSend) MaterialTheme.colorScheme.onPrimary else YatraColors.onSurfaceMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// PLAYBILLS
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun RoleplayPlaybill(
    sc: RoleplayScenario,
    sceneNumber: Int,
    onStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val sceneCode = sceneNumber.toString().padStart(2, '0')
    val (wash, accent) = when (sceneNumber % 3) {
        1 -> YatraColors.clayWash to scheme.secondary
        2 -> YatraColors.sageWash to scheme.primary
        else -> YatraColors.tealWash to scheme.tertiary
    }
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onStart,
        interactionSource = interaction,
        shape = RoundedCornerShape(YatraRadius.card),
        color = scheme.surface,
        border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
        shadowElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("roleplay_card_${sc.id}")
            .tactilePressScale(interaction, pressedScale = 0.985f)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Playbill header band
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(wash)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "SCENE",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.4.sp,
                        color = accent
                    )
                    Text(
                        text = sceneCode,
                        fontFamily = EditorialSerif,
                        fontSize = 21.sp,
                        lineHeight = 23.sp,
                        color = accent
                    )
                }
                YatraStamp(
                    text = sc.difficulty,
                    containerColor = scheme.surface,
                    contentColor = accent,
                    borderColor = accent.copy(alpha = 0.24f)
                )
            }
            HorizontalDivider(color = YatraColors.hairlineBorder)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(YatraSpacing.xs)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(YatraSpacing.sm)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(YatraRadius.chip))
                            .background(wash)
                            .border(YatraStroke.hairline, accent.copy(alpha = 0.22f), RoundedCornerShape(YatraRadius.chip)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = sc.emoji, fontSize = 24.sp, lineHeight = 28.sp)
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = sc.title,
                            fontFamily = EditorialSerif,
                            fontSize = 24.sp,
                            lineHeight = 28.sp,
                            letterSpacing = (-0.2).sp,
                            color = scheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        GujaratiText(
                            text = sc.titleGu,
                            fontSize = 13.sp,
                            color = scheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "SETTING",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.2.sp,
                        color = YatraColors.onSurfaceMuted
                    )
                    Text(
                        text = sc.partnerRole,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
                Row(
                    modifier = Modifier.padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(3.dp)
                            .clip(CircleShape)
                            .background(YatraColors.borderStrong)
                    )
                    Text(
                        text = "${sc.usefulPhrases.size} PHRASE CUES · OPEN-ENDED TURNS",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 0.9.sp,
                        color = YatraColors.onSurfaceMuted
                    )
                }
                Spacer(Modifier.height(2.dp))
                HorizontalDivider(color = YatraColors.hairlineBorder)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Take the stage",
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurfaceVariant
                    )
                    YatraPrimaryButton(
                        text = "Start",
                        onClick = onStart,
                        height = YatraLayout.buttonHeightCompact,
                        trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// PLAYSSCRIPT TRANSCRIPT
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun PartnerScriptLine(
    text: String,
    coachTip: String,
    onSpeak: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "PARTNER",
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 1.3.sp,
                color = scheme.secondary
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(YatraStroke.hairline)
                    .background(YatraColors.hairlineBorder)
            )
            SpeakerIconButton(
                onClick = onSpeak,
                contentDescription = "Listen",
                tint = scheme.secondary
            )
        }
        Text(
            text = text,
            fontFamily = ReadingSerif,
            fontSize = 17.sp,
            lineHeight = 27.sp,
            color = scheme.onSurface
        )
        if (coachTip.isNotBlank()) {
            DirectorNote(
                text = coachTip,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun UserScriptLine(text: String) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(YatraRadius.card),
        color = YatraColors.sageWash,
        border = BorderStroke(YatraStroke.hairline, scheme.primary.copy(alpha = 0.20f)),
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height(YatraStroke.hairline)
                        .background(scheme.primary.copy(alpha = 0.4f))
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "YOU",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.3.sp,
                    color = scheme.primary
                )
            }
            Text(
                text = text,
                fontFamily = ReadingSerif,
                fontSize = 16.5.sp,
                lineHeight = 26.sp,
                color = scheme.onSurface
            )
        }
    }
}

@Composable
private fun DirectorNote(
    text: String,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(YatraRadius.field),
        color = YatraColors.clayWash,
        border = BorderStroke(YatraStroke.hairline, scheme.secondary.copy(alpha = 0.20f)),
        shadowElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .width(2.dp)
                    .height(32.dp)
                    .clip(RoundedCornerShape(50))
                    .background(scheme.secondary.copy(alpha = 0.6f))
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "DIRECTOR'S NOTE",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.3.sp,
                    color = scheme.secondary
                )
                GujaratiText(
                    text = text,
                    fontSize = 12.5.sp,
                    color = scheme.onSecondaryContainer
                )
            }
        }
    }
}
