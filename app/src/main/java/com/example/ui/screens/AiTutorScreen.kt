package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.rememberTtsManager
import com.example.ui.components.GujaratiText
import com.example.ui.components.MitraAvatar
import com.example.ui.components.SpeakerIconButton
import com.example.ui.components.YatraCard
import com.example.ui.components.YatraMotion
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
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

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp).fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MitraAvatar(size = 46.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Mitra AI English Tutor", fontFamily = FredokaDisplay, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    GujaratiText("ગુજરાતીમાં વ્યાકરણ, સુધારણા અને વાતચીત", fontSize = 12.sp)
                }
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
            }

            TabRow(selectedTabIndex = activeTab, containerColor = MaterialTheme.colorScheme.background) {
                Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("AI Chat Tutor", fontWeight = FontWeight.SemiBold) })
                Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Translator Practice", fontWeight = FontWeight.SemiBold) })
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
                // Mode Toggle
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = gujaratiMode,
                        onClick = { viewModel.toggleMode(true) },
                        label = { Text("ગુજરાતી સહાય (Beginner)") }
                    )
                    FilterChip(
                        selected = !gujaratiMode,
                        onClick = { viewModel.toggleMode(false) },
                        label = { Text("English Only Mode") }
                    )
                }

                // Quick Starter Prompts
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val starters = if (gujaratiMode) {
                        listOf("Explain Present Simple", "Check: I goed home", "Teach 5 office words", "Roleplay: tea shop")
                    } else {
                        listOf("Let's practice a job interview", "Correct my grammar", "Ask me about my day", "Teach a useful idiom")
                    }
                    items(starters) { starter ->
                        val chipInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = { if (!isSending) viewModel.sendMessage(starter) },
                            interactionSource = chipInteraction,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .tactilePressScale(chipInteraction)
                        ) {
                            Text(
                                text = starter,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                if (chatError != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            chatError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(10.dp)
                        )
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
                                Column(modifier = Modifier.padding(12.dp)) {
                                    if (msg.text.isEmpty() && msg.isStreaming) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                            Spacer(Modifier.width(8.dp))
                                            Text("Mitra is thinking...", style = MaterialTheme.typography.bodySmall)
                                        }
                                    } else {
                                        Text(
                                            text = msg.text,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (msg.isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (!msg.isUser && !msg.isStreaming) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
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

                // Message Input Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text(if (gujaratiMode) "Ask in ગુજરાતી or English..." else "Reply in English...") },
                        singleLine = false,
                        maxLines = 3,
                        shape = RoundedCornerShape(18.dp),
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
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.primary)
                            .testTag("tutor_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send message", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                }
                }
            } else {
                // Gujarati-to-English Translator Practice
                val currentGu = TRANSLATION_PROMPTS[promptIdx % TRANSLATION_PROMPTS.size]
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Translate, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        Spacer(Modifier.width(8.dp))
                        Text("Gujarati → English Translator", style = MaterialTheme.typography.titleLarge)
                    }

                    YatraCard(
                        shape = RoundedCornerShape(22.dp),
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        borderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f),
                        contentPadding = PaddingValues(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("TRANSLATE THIS SENTENCE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onTertiaryContainer, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        GujaratiText(
                            text = currentGu,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }

                    OutlinedTextField(
                        value = attemptText,
                        onValueChange = { attemptText = it },
                        label = { Text("Write its English equivalent") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("translator_attempt_input")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { viewModel.evaluateTranslation(currentGu, attemptText) },
                            enabled = attemptText.isNotBlank() && evalState !is EvalUiState.Loading,
                            modifier = Modifier.weight(1f).height(50.dp).testTag("translator_check_button")
                        ) {
                            if (evalState is EvalUiState.Loading) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                            } else {
                                Text("Evaluate with AI")
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                promptIdx++
                                attemptText = ""
                                viewModel.resetEval()
                            },
                            modifier = Modifier.height(50.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Next sentence")
                            Spacer(Modifier.width(4.dp))
                            Text("Next")
                        }
                    }

                    when (val state = evalState) {
                        is EvalUiState.Success -> {
                            val r = state.result
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (r.isCorrect) SuccessContainer else MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (r.isCorrect) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen)
                                            Spacer(Modifier.width(6.dp))
                                        }
                                        Text(
                                            "Score: ${r.score}/100",
                                            fontFamily = FredokaDisplay,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Natural English: ${r.suggestedEnglish}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                        SpeakerIconButton(onClick = { tts.speak(r.suggestedEnglish) })
                                    }
                                    GujaratiText(r.feedbackGujarati, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                                    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface) {
                                        GujaratiText("💡 ${r.grammarTipGujarati}", fontSize = 13.sp, modifier = Modifier.padding(10.dp))
                                    }
                                }
                            }
                        }
                        is EvalUiState.Error -> {
                            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.errorContainer) {
                                Text(state.message, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(12.dp))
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
