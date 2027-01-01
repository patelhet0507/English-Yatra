package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.rememberTtsManager
import com.example.data.curriculum.LearningHubCatalog
import com.example.ui.components.GujaratiText
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraSegmentedControl
import com.example.ui.components.YatraStamp
import com.example.ui.components.YatraTextField
import com.example.ui.components.YatraTopBar
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GrammarLabScreen(
    onAwardXp: (Long, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val tts = rememberTtsManager()

    var activeTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = remember {
        listOf("All") + LearningHubCatalog.grammarCheatSheet.map { it.category }.distinct()
    }

    val filteredEntries = remember(searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        LearningHubCatalog.grammarCheatSheet.filter { entry ->
            val matchesCat = selectedCategory == "All" || entry.category == selectedCategory
            val matchesQuery = q.isEmpty() ||
                entry.title.lowercase().contains(q) ||
                entry.formula.lowercase().contains(q) ||
                entry.exampleEn.lowercase().contains(q) ||
                entry.gujaratiTrapGu.lowercase().contains(q)
            matchesCat && matchesQuery
        }
    }

    // Sentence Builder state
    val drills = LearningHubCatalog.sentenceDrills
    var drillIdx by remember { mutableIntStateOf(0) }
    val activeDrill = drills[drillIdx % drills.size]
    val shuffledPool = remember(activeDrill.id) { activeDrill.words.shuffled() }
    val selectedIndices = remember(activeDrill.id) { mutableStateListOf<Int>() }
    var checkState by remember(activeDrill.id) { mutableStateOf<Boolean?>(null) }
    var awardedCurrent by remember(activeDrill.id) { mutableStateOf(false) }

    YatraAtmosphericBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            YatraTopBar(
                title = "Grammar Lab",
                subtitleGu = "વ્યાકરણ ચીટ-શીટ અને વાક્ય રચના અભ્યાસ",
                onBack = onBack,
                backTestTag = "grammar_lab_back_button",
                leadingIcon = Icons.Rounded.AutoStories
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
                        YatraSegmentedControl(
                            options = listOf("Cheat-Sheet", "Sentence Builder"),
                            selectedIndex = activeTab,
                            onSelect = { activeTab = it },
                            modifier = Modifier.testTag("grammar_lab_tabs")
                        )
                    }

                    if (activeTab == 0) {
                        item {
                            YatraTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = "Search tense, preposition, trap...",
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("grammar_search_input")
                            )
                        }
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(categories, key = { it }) { cat ->
                                    val selected = cat == selectedCategory
                                    FilterChip(
                                        selected = selected,
                                        onClick = { selectedCategory = cat },
                                        label = { Text(cat) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        ),
                                        modifier = Modifier.testTag("grammar_cat_$cat")
                                    )
                                }
                            }
                        }

                        if (filteredEntries.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(YatraRadius.card),
                                    color = YatraColors.mutedSurface,
                                    border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "No matching grammar rules found. Try clearing your search.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        } else {
                            items(filteredEntries, key = { it.id }) { entry ->
                                Surface(
                                    shape = RoundedCornerShape(YatraRadius.card),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                                    modifier = Modifier.fillMaxWidth().testTag("grammar_entry_${entry.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                YatraEyebrow(entry.category)
                                                Text(
                                                    text = entry.title,
                                                    fontFamily = EditorialSerif,
                                                    fontSize = 22.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            IconButton(
                                                onClick = { tts.speakWithAccent(entry.exampleEn, "en-IN", 0.92f) },
                                                modifier = Modifier.testTag("grammar_tts_${entry.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.VolumeUp,
                                                    contentDescription = "Listen to example",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(YatraRadius.field),
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = entry.formula,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                            )
                                        }
                                        Text(
                                            text = "\"${entry.exampleEn}\"",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        GujaratiText(
                                            text = entry.exampleGu,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        HorizontalDivider(color = YatraColors.hairlineBorder)
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            YatraStamp(text = "Trap")
                                            Text(
                                                text = entry.gujaratiTrapGu,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Sentence Builder Tab
                        item {
                            Surface(
                                shape = RoundedCornerShape(YatraRadius.card),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(YatraStroke.hairline, YatraColors.borderStrong),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        YatraEyebrow("Drill ${drillIdx + 1} of ${drills.size}")
                                        IconButton(
                                            onClick = {
                                                selectedIndices.clear()
                                                checkState = null
                                            },
                                            modifier = Modifier.testTag("sentence_reset_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Refresh,
                                                contentDescription = "Reset words",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Build the English sentence",
                                        fontFamily = EditorialSerif,
                                        fontSize = 24.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    GujaratiText(
                                        text = activeDrill.promptGu,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    // Assembled answer tray
                                    Surface(
                                        shape = RoundedCornerShape(YatraRadius.field),
                                        color = YatraColors.mutedSurface,
                                        border = BorderStroke(
                                            YatraStroke.hairline,
                                            when (checkState) {
                                                true -> YatraColors.success
                                                false -> MaterialTheme.colorScheme.error
                                                null -> YatraColors.hairlineBorder
                                            }
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp)
                                        ) {
                                            if (selectedIndices.isEmpty()) {
                                                Text(
                                                    text = "Tap word tiles below in order...",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = YatraColors.onSurfaceMuted
                                                )
                                            } else {
                                                FlowRow(
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    selectedIndices.forEach { poolIdx ->
                                                        val word = shuffledPool[poolIdx]
                                                        Surface(
                                                            onClick = {
                                                                selectedIndices.remove(poolIdx)
                                                                checkState = null
                                                            },
                                                            shape = RoundedCornerShape(10.dp),
                                                            color = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.testTag("selected_word_$poolIdx")
                                                        ) {
                                                            Text(
                                                                text = word,
                                                                style = MaterialTheme.typography.labelLarge,
                                                                color = MaterialTheme.colorScheme.onPrimary,
                                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // Word bank
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        shuffledPool.forEachIndexed { idx, word ->
                                            val used = idx in selectedIndices
                                            Surface(
                                                onClick = {
                                                    if (!used) {
                                                        selectedIndices.add(idx)
                                                        checkState = null
                                                    }
                                                },
                                                enabled = !used,
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (used) YatraColors.mutedSurface else MaterialTheme.colorScheme.surface,
                                                border = BorderStroke(
                                                    YatraStroke.hairline,
                                                    if (used) YatraColors.hairlineBorder else YatraColors.borderStrong
                                                ),
                                                modifier = Modifier.testTag("pool_word_$idx")
                                            ) {
                                                Text(
                                                    text = word,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (used) YatraColors.onSurfaceMuted else MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                                )
                                            }
                                        }
                                    }

                                    if (checkState != null) {
                                        Surface(
                                            shape = RoundedCornerShape(YatraRadius.field),
                                            color = if (checkState == true) {
                                                YatraColors.success.copy(alpha = 0.12f)
                                            } else {
                                                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    if (checkState == true) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.CheckCircle,
                                                            contentDescription = "Correct",
                                                            tint = YatraColors.success,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = if (checkState == true) {
                                                            "Spot on! +15 XP"
                                                        } else {
                                                            "Try again — expected: ${activeDrill.correctSentence}"
                                                        },
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = if (checkState == true) YatraColors.success else MaterialTheme.colorScheme.error
                                                    )
                                                }
                                                Text(
                                                    text = activeDrill.tipGu,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }

                                    YatraPrimaryButton(
                                        text = "Check sentence",
                                        enabled = selectedIndices.size == shuffledPool.size,
                                        onClick = {
                                            val built = selectedIndices.joinToString(" ") { shuffledPool[it] }
                                            val ok = built.trim().equals(activeDrill.correctSentence.trim(), ignoreCase = true)
                                            checkState = ok
                                            tts.speakWithAccent(activeDrill.correctSentence, "en-IN", 0.92f)
                                            if (ok && !awardedCurrent) {
                                                awardedCurrent = true
                                                onAwardXp(15L, "Sentence Builder drill")
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth().testTag("sentence_check_button")
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        YatraSecondaryButton(
                                            text = "Hear answer",
                                            onClick = { tts.speakWithAccent(activeDrill.correctSentence, "en-IN", 0.92f) },
                                            modifier = Modifier.weight(1f).testTag("sentence_listen_button")
                                        )
                                        YatraSecondaryButton(
                                            text = "Next drill",
                                            onClick = { drillIdx = (drillIdx + 1) % drills.size },
                                            modifier = Modifier.weight(1f).testTag("sentence_next_button")
                                        )
                                    }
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
