package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.rememberTtsManager
import com.example.data.repository.TranslationEvaluation
import com.example.data.repository.TutorChatMessage
import com.example.ui.components.EditorialTypingDots
import com.example.ui.components.GujaratiText
import com.example.ui.components.MitraAvatar
import com.example.ui.components.SpeakerIconButton
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraFilterChip
import com.example.ui.components.YatraGhostButton
import com.example.ui.components.YatraMasthead
import com.example.ui.components.YatraMotion
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraRouteRule
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraSegmentedControl
import com.example.ui.components.YatraTextField
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.ReadingSerif
import com.example.ui.theme.TabularMetricStyle
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraEyebrowStyle
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke
import com.example.ui.viewmodel.AiTutorViewModel
import com.example.ui.viewmodel.EvalUiState

private val TRANSLATION_PROMPTS = listOf(
    "મારું નામ હેત છે અને હું ગુજરાતમાં રહું છું.",
    "હું રોજ સવારે સાત વાગ્યે જાગું છું.",
    "શું તમે મને રેલવે સ્ટેશનનો રસ્તો બતાવી શકો છો?",
    "ગઈકાલે મેં મારા મિત્રો સાથે ક્રિકેટ રમ્યો હતો.",
    "મને અંગ્રેજી શીખવું ખૂબ ગમે છે કારણ કે તે ઉપયોગી છે.",
    "આ શર્ટની કિંમત કેટલી છે?",
    "જો વરસાદ પડશે તો આપણે ઘરે રહીશું.",
    "મેં મારું કામ સમયસર પૂરું કરી લીધું છે."
)

@Composable
fun AiTutorScreen(viewModel: AiTutorViewModel) {
    val tts = rememberTtsManager()
    val gujaratiMode by viewModel.gujaratiMode.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val isSending by viewModel.isSending.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    val lastFailedMessage by viewModel.lastFailedMessage.collectAsStateWithLifecycle()
    val evalState by viewModel.evalState.collectAsStateWithLifecycle()

    var activeTab by remember { mutableIntStateOf(0) } // 0: AI Tutor Chat, 1: Translator Practice
    var inputText by remember { mutableStateOf("") }
    var promptIdx by remember { mutableIntStateOf(0) }
    var attemptText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val reducedMotion = rememberPrefersReducedMotion()

    YatraAtmosphericBackground {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = YatraLayout.maxContentWidth)
                    .fillMaxSize()
            ) {
                YatraMasthead(
                    eyebrow = "Your AI study companion",
                    title = "Mitra",
                    subtitleGu = "ગુજરાતીમાં વ્યાકરણ, સુધારણા અને વાતચીત",
                    modifier = Modifier.padding(
                        start = YatraLayout.screenHorizontal,
                        end = YatraLayout.screenHorizontal,
                        top = 16.dp,
                        bottom = 12.dp
                    ),
                    trailing = {
                        MitraAvatar(size = 48.dp)
                    }
                )

                YatraSegmentedControl(
                    options = listOf("Dialogue", "Translate"),
                    selectedIndex = activeTab,
                    onSelect = { activeTab = it },
                    modifier = Modifier.padding(horizontal = YatraLayout.screenHorizontal)
                )

                Spacer(Modifier.height(4.dp))

                AnimatedContent(
                    targetState = activeTab,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    transitionSpec = {
                        if (reducedMotion) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        else fadeIn(tween(YatraMotion.DurationStandard)) togetherWith fadeOut(tween(YatraMotion.DurationFast))
                    },
                    label = "tutor_tab_transition"
                ) { tab ->
                    if (tab == 0) {
                        TutorDialogueTab(
                            messages = messages,
                            isSending = isSending,
                            gujaratiMode = gujaratiMode,
                            chatError = chatError,
                            lastFailedMessage = lastFailedMessage,
                            inputText = inputText,
                            onInputChange = { inputText = it },
                            onSendInput = {
                                if (inputText.isNotBlank()) {
                                    viewModel.sendMessage(inputText)
                                    inputText = ""
                                }
                            },
                            onSendPrompt = { prompt -> if (!isSending) viewModel.sendMessage(prompt) },
                            onToggleMode = { supported -> viewModel.toggleMode(supported) },
                            onDismissError = { viewModel.clearChatError() },
                            onRetry = { viewModel.retryLastMessage() },
                            onSpeakTutor = { text -> tts.speak(text) },
                            listState = listState
                        )
                    } else {
                        TutorTranslationTab(
                            promptIdx = promptIdx,
                            attemptText = attemptText,
                            onAttemptChange = { attemptText = it },
                            evalState = evalState,
                            onEvaluate = { gu, attempt -> viewModel.evaluateTranslation(gu, attempt) },
                            onNext = {
                                promptIdx++
                                attemptText = ""
                                viewModel.resetEval()
                            },
                            onSpeak = { text -> tts.speak(text) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TutorDialogueTab(
    messages: List<TutorChatMessage>,
    isSending: Boolean,
    gujaratiMode: Boolean,
    chatError: String?,
    lastFailedMessage: String?,
    inputText: String,
    onInputChange: (String) -> Unit,
    onSendInput: () -> Unit,
    onSendPrompt: (String) -> Unit,
    onToggleMode: (Boolean) -> Unit,
    onDismissError: () -> Unit,
    onRetry: () -> Unit,
    onSpeakTutor: (String) -> Unit,
    listState: LazyListState
) {
    val starters = remember(gujaratiMode) {
        if (gujaratiMode) {
            listOf("Explain Present Simple", "Check: I goed home", "Teach 5 office words", "Roleplay: tea shop")
        } else {
            listOf("Practice a job interview", "Correct my grammar", "Ask about my day", "Teach a useful idiom")
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Language support context chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = YatraLayout.screenHorizontal, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            YatraFilterChip(
                text = "ગુજરાતી સહાય",
                selected = gujaratiMode,
                onClick = { onToggleMode(true) },
                leadingIcon = Icons.Rounded.Translate
            )
            YatraFilterChip(
                text = "English Only",
                selected = !gujaratiMode,
                onClick = { onToggleMode(false) }
            )
        }

        // Starter prompts rail
        if (messages.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = YatraLayout.screenHorizontal),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
            ) {
                item {
                    YatraEyebrow("Try", color = YatraColors.onSurfaceMuted)
                }
                items(starters) { starter ->
                    YatraFilterChip(
                        text = starter,
                        selected = false,
                        onClick = { onSendPrompt(starter) },
                        enabled = !isSending
                    )
                }
            }
        }

        HorizontalDivider(color = YatraColors.hairlineBorder)

        // Actionable error notice with retry and dismiss
        if (chatError != null) {
            TutorErrorBanner(
                message = chatError,
                canRetry = lastFailedMessage != null,
                onDismiss = onDismissError,
                onRetry = onRetry,
                modifier = Modifier
                    .padding(horizontal = YatraLayout.screenHorizontal, vertical = 10.dp)
                    .testTag("tutor_error_banner")
            )
        }

        if (messages.isEmpty()) {
            TutorWelcomeState(
                starters = starters,
                isSending = isSending,
                gujaratiMode = gujaratiMode,
                onSendPrompt = onSendPrompt,
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = YatraLayout.screenHorizontal, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    if (msg.isUser) {
                        TutorUserMessage(text = msg.text)
                    } else {
                        TutorAssistantMessage(
                            msg = msg,
                            onSpeak = { onSpeakTutor(msg.text.take(260)) }
                        )
                    }
                }
            }
        }

        TutorComposer(
            inputText = inputText,
            onInputChange = onInputChange,
            onSend = onSendInput,
            isSending = isSending,
            gujaratiMode = gujaratiMode
        )
    }
}

@Composable
private fun TutorErrorBanner(
    message: String,
    canRetry: Boolean,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = YatraColors.destructive
    Surface(
        shape = RoundedCornerShape(YatraRadius.card),
        color = YatraColors.destructiveContainer,
        border = BorderStroke(YatraStroke.hairline, accent.copy(alpha = 0.30f)),
        shadowElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 16.dp,
                        end = 6.dp,
                        top = 10.dp,
                        bottom = if (canRetry) 12.dp else 4.dp
                    )
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(34.dp)
                            .clip(RoundedCornerShape(YatraRadius.stamp))
                            .background(accent.copy(alpha = 0.14f))
                            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(YatraRadius.stamp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "MITRA COULDN'T REPLY",
                            style = YatraEyebrowStyle,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodySmall,
                            color = YatraColors.onDestructiveContainer
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Dismiss error",
                            tint = YatraColors.onDestructiveContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                if (canRetry) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(end = 10.dp, top = 6.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        YatraSecondaryButton(
                            text = "Retry",
                            leadingIcon = Icons.Rounded.Refresh,
                            onClick = onRetry,
                            height = 48.dp,
                            containerColor = MaterialTheme.colorScheme.surface,
                            borderColor = accent.copy(alpha = 0.38f),
                            contentColor = YatraColors.onDestructiveContainer,
                            modifier = Modifier.testTag("tutor_retry_button")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TutorWelcomeState(
    starters: List<String>,
    isSending: Boolean,
    gujaratiMode: Boolean,
    onSendPrompt: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = YatraLayout.screenHorizontal, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MitraAvatar(size = 60.dp)
        Spacer(Modifier.height(14.dp))
        YatraEyebrow("Namaste")
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Ask Mitra anything about English.",
            fontFamily = EditorialSerif,
            fontSize = 27.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.Normal,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        if (gujaratiMode) {
            GujaratiText(
                text = "નમસ્તે! ગુજરાતી કે અંગ્રેજીમાં પૂછો — વ્યાકરણ, ઉચ્ચાર અને વાક્ય સુધારણા.",
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Text(
                text = "Ask about grammar, vocabulary or pronunciation, or have Mitra polish your sentences.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(18.dp))
        YatraRouteRule()
        Spacer(Modifier.height(14.dp))
        Text(
            text = "SUGGESTED PROMPTS",
            style = YatraEyebrowStyle,
            color = YatraColors.onSurfaceMuted,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            starters.forEach { starter ->
                Surface(
                    onClick = { onSendPrompt(starter) },
                    enabled = !isSending,
                    shape = RoundedCornerShape(YatraRadius.chip),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                    shadowElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = starter,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = YatraColors.onSurfaceMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TutorUserMessage(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Text(
                text = "YOU",
                style = YatraEyebrowStyle,
                fontSize = 9.5.sp,
                letterSpacing = 1.2.sp,
                color = YatraColors.onSurfaceMuted,
                modifier = Modifier.padding(end = 4.dp, bottom = 4.dp)
            )
            Surface(
                shape = RoundedCornerShape(
                    topStart = YatraRadius.card,
                    topEnd = YatraRadius.card,
                    bottomStart = YatraRadius.card,
                    bottomEnd = YatraRadius.xs
                ),
                color = MaterialTheme.colorScheme.secondaryContainer,
                border = BorderStroke(
                    YatraStroke.hairline,
                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)
                ),
                shadowElevation = 0.dp
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun TutorAssistantMessage(
    msg: TutorChatMessage,
    onSpeak: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 3.dp)
                .width(2.dp)
                .height(16.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(MaterialTheme.colorScheme.secondary)
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "MITRA",
                    style = YatraEyebrowStyle,
                    color = MaterialTheme.colorScheme.secondary
                )
                if (msg.isStreaming && msg.text.isNotEmpty()) {
                    Text(
                        text = "· WRITING",
                        style = YatraEyebrowStyle,
                        fontSize = 9.sp,
                        color = YatraColors.onSurfaceMuted
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            if (msg.text.isEmpty() && msg.isStreaming) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 6.dp)
                ) {
                    EditorialTypingDots()
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Mitra is thinking...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Text(
                    text = msg.text,
                    fontFamily = ReadingSerif,
                    fontSize = 16.sp,
                    lineHeight = 25.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (!msg.isStreaming) {
                    Spacer(Modifier.height(2.dp))
                    SpeakerIconButton(
                        onClick = onSpeak,
                        contentDescription = "Listen to tutor"
                    )
                }
            }
        }
    }
}

@Composable
private fun TutorComposer(
    inputText: String,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit,
    isSending: Boolean,
    gujaratiMode: Boolean
) {
    val scheme = MaterialTheme.colorScheme
    val canSend = !isSending && inputText.isNotBlank()
    Surface(
        color = MaterialTheme.colorScheme.background,
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = YatraColors.hairlineBorder)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                if (isSending) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                    ) {
                        EditorialTypingDots(color = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Mitra is writing…",
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 0.6.sp,
                            color = YatraColors.onSurfaceMuted
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = onInputChange,
                        placeholder = {
                            Text(
                                text = if (gujaratiMode) "Write in ગુજરાતી or English..." else "Reply in English...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = YatraColors.onSurfaceMuted
                            )
                        },
                        singleLine = false,
                        maxLines = 3,
                        shape = RoundedCornerShape(YatraRadius.card),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = scheme.onSurface,
                            unfocusedTextColor = scheme.onSurface,
                            focusedContainerColor = scheme.surface,
                            unfocusedContainerColor = scheme.surface,
                            cursorColor = scheme.primary,
                            focusedBorderColor = scheme.primary,
                            unfocusedBorderColor = YatraColors.hairlineBorder,
                            focusedPlaceholderColor = YatraColors.onSurfaceMuted,
                            unfocusedPlaceholderColor = YatraColors.onSurfaceMuted
                        ),
                        modifier = Modifier.weight(1f).testTag("tutor_chat_input")
                    )
                    IconButton(
                        onClick = onSend,
                        enabled = canSend,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(YatraRadius.button))
                            .background(if (canSend) scheme.primary else YatraColors.mutedSurface)
                            .border(
                                width = YatraStroke.hairline,
                                color = if (canSend) Color.Transparent else YatraColors.hairlineBorder,
                                shape = RoundedCornerShape(YatraRadius.button)
                            )
                            .testTag("tutor_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send message",
                            tint = if (canSend) scheme.onPrimary else YatraColors.onSurfaceMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TutorTranslationTab(
    promptIdx: Int,
    attemptText: String,
    onAttemptChange: (String) -> Unit,
    evalState: EvalUiState,
    onEvaluate: (String, String) -> Unit,
    onNext: () -> Unit,
    onSpeak: (String) -> Unit
) {
    val total = TRANSLATION_PROMPTS.size
    val currentGu = TRANSLATION_PROMPTS[promptIdx % total]
    val promptNumber = (promptIdx % total) + 1

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = YatraLayout.screenHorizontal, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                YatraEyebrow("Gujarati → English")
                Text(
                    text = "Translation Exercise",
                    fontFamily = EditorialSerif,
                    fontSize = 26.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = "$promptNumber / $total",
                style = TabularMetricStyle,
                fontSize = 13.sp,
                color = YatraColors.onSurfaceMuted,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        // Open specimen block with left editorial rule
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(1.dp))
                    .background(MaterialTheme.colorScheme.primary)
            )
            Spacer(Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "TRANSLATE THIS SENTENCE",
                    style = YatraEyebrowStyle,
                    color = YatraColors.onSurfaceMuted
                )
                GujaratiText(
                    text = currentGu,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        YatraTextField(
            value = attemptText,
            onValueChange = onAttemptChange,
            label = "Your English translation",
            placeholder = "Type your English sentence here...",
            singleLine = false,
            minLines = 2,
            shape = RoundedCornerShape(YatraRadius.card),
            modifier = Modifier.fillMaxWidth().testTag("translator_attempt_input")
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            YatraPrimaryButton(
                text = "Evaluate",
                loading = evalState is EvalUiState.Loading,
                onClick = { onEvaluate(currentGu, attemptText) },
                enabled = attemptText.isNotBlank() && evalState !is EvalUiState.Loading,
                height = 50.dp,
                modifier = Modifier.weight(1f).testTag("translator_check_button")
            )
            YatraSecondaryButton(
                text = "Next",
                leadingIcon = Icons.Rounded.Refresh,
                onClick = onNext,
                height = 50.dp
            )
        }

        when (val state = evalState) {
            is EvalUiState.Success -> {
                TranslationResultCard(result = state.result, onSpeak = onSpeak)
            }
            is EvalUiState.Error -> {
                Surface(
                    shape = RoundedCornerShape(YatraRadius.card),
                    color = YatraColors.destructiveContainer,
                    border = BorderStroke(YatraStroke.hairline, YatraColors.destructive.copy(alpha = 0.32f)),
                    shadowElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = YatraColors.destructive,
                                modifier = Modifier.padding(top = 2.dp).size(17.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "EVALUATION UNAVAILABLE",
                                    style = YatraEyebrowStyle,
                                    fontSize = 9.5.sp,
                                    color = YatraColors.destructive
                                )
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = YatraColors.onDestructiveContainer
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            YatraGhostButton(
                                text = "Retry Evaluation",
                                leadingIcon = Icons.Rounded.Refresh,
                                contentColor = YatraColors.onDestructiveContainer,
                                onClick = { onEvaluate(currentGu, attemptText) }
                            )
                        }
                    }
                }
            }
            else -> Unit
        }
    }
}

@Composable
private fun TranslationResultCard(
    result: TranslationEvaluation,
    onSpeak: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(YatraRadius.card),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            YatraStroke.hairline,
            if (result.isCorrect) YatraColors.success.copy(alpha = 0.45f) else YatraColors.hairlineBorder
        ),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    YatraEyebrow(
                        text = "Score",
                        markerColor = if (result.isCorrect) YatraColors.success else MaterialTheme.colorScheme.secondary
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${result.score}",
                            fontFamily = EditorialSerif,
                            fontSize = 38.sp,
                            lineHeight = 40.sp,
                            fontWeight = FontWeight.Normal,
                            color = if (result.isCorrect) YatraColors.success else MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "/ 100",
                            style = MaterialTheme.typography.labelMedium,
                            color = YatraColors.onSurfaceMuted,
                            modifier = Modifier.padding(bottom = 7.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(YatraRadius.stamp),
                    color = if (result.isCorrect) YatraColors.successContainer else YatraColors.clayWash,
                    border = BorderStroke(
                        YatraStroke.hairline,
                        if (result.isCorrect) {
                            YatraColors.success.copy(alpha = 0.3f)
                        } else {
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)
                        }
                    ),
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (result.isCorrect) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = YatraColors.success,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = if (result.isCorrect) "CORRECT" else "KEEP GOING",
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 1.sp,
                            color = if (result.isCorrect) {
                                YatraColors.onSuccessContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            }
                        )
                    }
                }
            }

            HorizontalDivider(color = YatraColors.hairlineBorder)

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                YatraEyebrow("Model translation", color = YatraColors.onSurfaceMuted)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = result.suggestedEnglish,
                        fontFamily = ReadingSerif,
                        fontSize = 17.sp,
                        lineHeight = 25.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    SpeakerIconButton(onClick = { onSpeak(result.suggestedEnglish) })
                }
            }

            GujaratiText(
                text = result.feedbackGujarati,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(YatraRadius.chip))
                    .background(YatraColors.sageWash)
                    .padding(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 2.dp).size(17.dp)
                )
                Spacer(Modifier.width(8.dp))
                GujaratiText(
                    text = result.grammarTipGujarati,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
