package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.core.DateUtils
import com.example.core.JournalEntryRecord
import com.example.core.LocalLearningStore
import com.example.core.formatAiUserError
import com.example.core.rememberTtsManager
import com.example.data.repository.GeminiCoachExtras
import com.example.data.repository.JournalPolishResult
import com.example.ui.components.GujaratiText
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraSegmentedControl
import com.example.ui.components.YatraTextField
import com.example.ui.components.YatraTopBar
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun MicroJournalScreen(
    onAwardXp: (Long, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tts = rememberTtsManager()
    val aiExtras = remember { GeminiCoachExtras() }

    var entryText by remember { mutableStateOf("") }
    var isPolishing by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var latestResult by remember { mutableStateOf<JournalPolishResult?>(null) }
    var toneTab by remember { mutableIntStateOf(1) }
    var history by remember { mutableStateOf(LocalLearningStore.getJournalEntries(context)) }

    YatraAtmosphericBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            YatraTopBar(
                title = "Daily Micro-Journal",
                subtitleGu = "રોજ 3-5 વાક્યો લખો અને 3 શૈલીમાં સુધારો",
                onBack = onBack,
                backTestTag = "micro_journal_back_button",
                leadingIcon = Icons.Rounded.EditNote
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
                                YatraEyebrow("Today's reflection · ${DateUtils.todayKey()}")
                                Text(
                                    text = "How was your day?",
                                    fontFamily = EditorialSerif,
                                    fontSize = 26.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                GujaratiText(
                                    "અંગ્રેજી અથવા મિક્સ ગુજરાતી+અંગ્રેજીમાં 3-5 વાક્યો લખો.",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                YatraTextField(
                                    value = entryText,
                                    onValueChange = { entryText = it },
                                    placeholder = "e.g., Today I went to office late because traffic was very heavy...",
                                    singleLine = false,
                                    minLines = 4,
                                    modifier = Modifier.fillMaxWidth().testTag("journal_input")
                                )
                                if (!errorMsg.isNullOrBlank()) {
                                    Text(
                                        text = errorMsg.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                                YatraPrimaryButton(
                                    text = "Polish my entry",
                                    loading = isPolishing,
                                    loadingText = "Polishing...",
                                    enabled = entryText.trim().length >= 8 && !isPolishing,
                                    onClick = {
                                        val raw = entryText.trim()
                                        isPolishing = true
                                        errorMsg = null
                                        scope.launch {
                                            try {
                                                val res = aiExtras.polishJournalEntry(raw)
                                                latestResult = res
                                                LocalLearningStore.saveJournalEntry(
                                                    context,
                                                    JournalEntryRecord(
                                                        id = "j_${System.currentTimeMillis()}",
                                                        dateKey = DateUtils.todayKey(),
                                                        original = raw,
                                                        casual = res.casual,
                                                        polished = res.polished,
                                                        professional = res.professional,
                                                        tipGu = res.tipGujarati
                                                    )
                                                )
                                                LocalLearningStore.recordMistakes(context, res.mistakesToRemember)
                                                history = LocalLearningStore.getJournalEntries(context)
                                                onAwardXp(25L, "Daily micro-journal entry")
                                            } catch (e: CancellationException) {
                                                throw e
                                            } catch (e: Exception) {
                                                errorMsg = formatAiUserError(e, fallback = "Could not polish your entry right now.")
                                            } finally {
                                                isPolishing = false
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("journal_polish_button")
                                )
                            }
                        }
                    }

                    val res = latestResult
                    if (res != null) {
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
                                    YatraEyebrow("Instant AI rewrite")
                                    YatraSegmentedControl(
                                        options = listOf("Casual", "Polished", "Pro"),
                                        selectedIndex = toneTab,
                                        onSelect = { toneTab = it }
                                    )
                                    val activeText = when (toneTab) {
                                        0 -> res.casual
                                        1 -> res.polished
                                        else -> res.professional
                                    }
                                    Text(
                                        text = activeText,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    YatraSecondaryButton(
                                        text = "Listen aloud",
                                        onClick = { tts.speakWithAccent(activeText, "en-IN", 0.94f) },
                                        modifier = Modifier.fillMaxWidth().testTag("journal_listen_button")
                                    )
                                    if (res.mistakesToRemember.isNotEmpty()) {
                                        HorizontalDivider(color = YatraColors.hairlineBorder)
                                        Text(
                                            "Saved to your Warmup & Mistakes",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        res.mistakesToRemember.forEach { tip ->
                                            Text("• $tip", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                        }
                                    }
                                    if (res.tipGujarati.isNotBlank()) {
                                        HorizontalDivider(color = YatraColors.hairlineBorder)
                                        GujaratiText(res.tipGujarati, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }

                    if (history.isNotEmpty()) {
                        item {
                            YatraEyebrow("Past journal entries (${history.size})")
                        }
                        items(history, key = { it.id }) { item ->
                            Surface(
                                shape = RoundedCornerShape(YatraRadius.card),
                                color = YatraColors.mutedSurface,
                                border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(item.dateKey, style = MaterialTheme.typography.labelSmall, color = YatraColors.onSurfaceMuted)
                                    Text(item.polished, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                    Text("Original: ${item.original}", style = MaterialTheme.typography.bodySmall, color = YatraColors.onSurfaceMuted)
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
