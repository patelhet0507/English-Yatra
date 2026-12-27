package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.rememberTtsManager
import com.example.ui.components.GujaratiText
import com.example.ui.components.MitraAvatar
import com.example.ui.components.SpeakerIconButton
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraGhostButton
import com.example.ui.components.YatraMotion
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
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
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = YatraLayout.maxContentWidth).fillMaxSize()) {
                // Editorial header
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MitraAvatar(size = 42.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Mitra AI Tutor",
                            fontFamily = EditorialSerif,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = (-0.3).sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        GujaratiText("ગુજરાતીમાં વ્યાકરણ, સુધારણા અને વાતચીત", fontSize = 12.sp)
                    }
                }

                TabRow(
                    selectedTabIndex = activeTab,
                    containerColor = Color.Transparent,
                    divider = { HorizontalDivider(color = MaterialTheme.colorScheme.outline) }
                ) {
                    Tab(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        text = {
                            Text(
                                "Dialogue",
                                fontWeight = if (activeTab == 0) FontWeight.SemiBold else FontWeight.Normal,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    )
                    Tab(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        text = {
                            Text(
                                "Translate",
                                fontWeight = if (activeTab == 1) FontWeight.SemiBold else FontWeight.Normal,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    )
                }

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
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Mode toggle row
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = gujaratiMode,
                                    onClick = { viewModel.toggleMode(true) },
                                    label = { Text("ગુજરાતી સહાય", style = MaterialTheme.typography.labelMedium) },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                                FilterChip(
                                    selected = !gujaratiMode,
                                    onClick = { viewModel.toggleMode(false) },
                                    label = { Text("English Only", style = MaterialTheme.typography.labelMedium) },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                            }

                            // Quiet starter prompts
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val starters = if (gujaratiMode) {
                                    listOf("Explain Present Simple", "Check: I goed home", "Teach 5 office words", "Roleplay: tea shop")
                                } else {
                                    listOf("Practice a job interview", "Correct my grammar", "Ask about my day", "Teach a useful idiom")
                                }
                                items(starters) { starter ->
                                    Surface(
                                        onClick = { if (!isSending) viewModel.sendMessage(starter) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                    ) {
                                        Text(
                                            text = starter,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(6.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))

                            // Actionable Error Banner with Retry & Dismiss
                            if (chatError != null) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 8.dp)
                                        .testTag("tutor_error_banner")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.Top) {
                                            Icon(
                                                imageVector = Icons.Rounded.ErrorOutline,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp).padding(top = 2.dp)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = chatError!!,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(
                                                onClick = { viewModel.clearChatError() },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    Icons.Rounded.Close,
                                                    contentDescription = "Dismiss error",
                                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        if (lastFailedMessage != null) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.End
                                            ) {
                                                YatraSecondaryButton(
                                                    text = "Retry",
                                                    leadingIcon = Icons.Rounded.Refresh,
                                                    onClick = { viewModel.retryLastMessage() },
                                                    height = 48.dp,
                                                    borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.4f),
                                                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                                    modifier = Modifier.testTag("tutor_retry_button")
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Editorial dialogue transcript (hairline separated tutor notes, crisp user column)
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                items(messages, key = { it.id }) { msg ->
                                    if (msg.isUser) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.widthIn(max = 300.dp)
                                            ) {
                                                Text(
                                                    text = msg.text,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                                )
                                            }
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .width(2.5.dp)
                                                    .height(22.dp)
                                                    .padding(top = 4.dp)
                                                    .background(MaterialTheme.colorScheme.secondary)
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "MITRA",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    letterSpacing = 1.sp,
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Spacer(Modifier.height(3.dp))
                                                if (msg.text.isEmpty() && msg.isStreaming) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        CircularProgressIndicator(
                                                            modifier = Modifier.size(14.dp),
                                                            strokeWidth = 2.dp,
                                                            color = MaterialTheme.colorScheme.primary
                                                        )
                                                        Spacer(Modifier.width(8.dp))
                                                        Text(
                                                            "Writing a reply...",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                } else {
                                                    Text(
                                                        text = msg.text,
                                                        style = MaterialTheme.typography.bodyLarge,
                                                        color = MaterialTheme.colorScheme.onBackground
                                                    )
                                                    if (!msg.isStreaming) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.Start
                                                        ) {
                                                            SpeakerIconButton(
                                                                onClick = { tts.speak(msg.text.take(260)) },
                                                                contentDescription = "Listen to tutor"
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.background)
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = inputText,
                                    onValueChange = { inputText = it },
                                    placeholder = {
                                        Text(
                                            if (gujaratiMode) "Write in ગુજરાતી or English..." else "Reply in English...",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    },
                                    singleLine = false,
                                    maxLines = 3,
                                    shape = RoundedCornerShape(YatraRadius.button),
                                    modifier = Modifier.weight(1f).testTag("tutor_chat_input")
                                )
                                Spacer(Modifier.width(8.dp))
                                IconButton(
                                    onClick = {
                                        if (inputText.isNotBlank()) {
                                            viewModel.sendMessage(inputText)
                                            inputText = ""
                                        }
                                    },
                                    enabled = !isSending && inputText.isNotBlank(),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(YatraRadius.button))
                                        .background(
                                            if (!isSending && inputText.isNotBlank()) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .testTag("tutor_send_button")
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.Send,
                                        contentDescription = "Send message",
                                        tint = if (!isSending && inputText.isNotBlank()) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        // Gujarati-to-English Translator Practice — Specimen Editorial Layout
                        val currentGu = TRANSLATION_PROMPTS[promptIdx % TRANSLATION_PROMPTS.size]
                        Column(
                            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    "GUJARATI → ENGLISH",
                                    style = MaterialTheme.typography.labelSmall,
                                    letterSpacing = 1.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    "Translation Exercise",
                                    fontFamily = EditorialSerif,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                            // Open specimen block with left editorial rule
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(48.dp)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                                Spacer(Modifier.width(14.dp))
                                GujaratiText(
                                    text = currentGu,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }

                            OutlinedTextField(
                                value = attemptText,
                                onValueChange = { attemptText = it },
                                label = { Text("Your English translation") },
                                minLines = 2,
                                shape = RoundedCornerShape(YatraRadius.button),
                                modifier = Modifier.fillMaxWidth().testTag("translator_attempt_input")
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                YatraPrimaryButton(
                                    text = "Evaluate",
                                    loading = evalState is EvalUiState.Loading,
                                    onClick = { viewModel.evaluateTranslation(currentGu, attemptText) },
                                    enabled = attemptText.isNotBlank() && evalState !is EvalUiState.Loading,
                                    height = 50.dp,
                                    modifier = Modifier.weight(1f).testTag("translator_check_button")
                                )
                                YatraSecondaryButton(
                                    text = "Next",
                                    leadingIcon = Icons.Rounded.Refresh,
                                    onClick = {
                                        promptIdx++
                                        attemptText = ""
                                        viewModel.resetEval()
                                    },
                                    height = 50.dp
                                )
                            }

                            when (val state = evalState) {
                                is EvalUiState.Success -> {
                                    val r = state.result
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (r.isCorrect) {
                                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(20.dp))
                                                Spacer(Modifier.width(6.dp))
                                            }
                                            Text(
                                                text = "Score ${r.score} / 100",
                                                fontFamily = EditorialSerif,
                                                fontSize = 22.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = if (r.isCorrect) SuccessGreen else MaterialTheme.colorScheme.onBackground
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = r.suggestedEnglish,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onBackground,
                                                modifier = Modifier.weight(1f)
                                            )
                                            SpeakerIconButton(onClick = { tts.speak(r.suggestedEnglish) })
                                        }
                                        GujaratiText(r.feedbackGujarati, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    if (r.isCorrect) SuccessContainer.copy(alpha = 0.6f)
                                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Icon(
                                                Icons.Rounded.Lightbulb,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.size(18.dp).padding(top = 2.dp)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            GujaratiText(r.grammarTipGujarati, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                        }
                                    }
                                }
                                is EvalUiState.Error -> {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.errorContainer,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                state.message,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                            YatraGhostButton(
                                                text = "Retry Evaluation",
                                                leadingIcon = Icons.Rounded.Refresh,
                                                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                                onClick = { viewModel.evaluateTranslation(currentGu, attemptText) }
                                            )
                                        }
                                    }
                                }
                                else -> Unit
                            }
                        }
                    }
                }
            }
        }
    }
}
