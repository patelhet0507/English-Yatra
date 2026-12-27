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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.data.curriculum.BilingualStory
import com.example.data.curriculum.StoriesAndClinicData
import com.example.data.curriculum.StoryGlossWord
import com.example.ui.components.GujaratiText
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.HeartCoral
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StoriesScreen(
    onAwardStoryXp: (String) -> Unit,
    onBack: () -> Unit
) {
    var selectedStory by remember { mutableStateOf<BilingualStory?>(null) }

    BackHandler {
        if (selectedStory != null) selectedStory = null else onBack()
    }

    val story = selectedStory
    if (story == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = {
                    Column {
                        Text("Bilingual Stories", fontFamily = FredokaDisplay, fontWeight = FontWeight.Bold)
                        GujaratiText("ટૂંકી અંગ્રેજી-ગુજરાતી વાર્તાઓ અને ઓડિયો", fontSize = 12.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("stories_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(StoriesAndClinicData.stories, key = { it.id }) { item ->
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth().testTag("story_card_${item.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(item.emoji, fontSize = 36.sp)
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    GujaratiText(item.titleGu, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                                    Text("${item.levelLabel} • ${item.readTimeMin} min read", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Button(onClick = { selectedStory = item }) {
                                    Text("Read")
                                }
                            }
                        }
                    }
                }
            }
        }
        return
    }

    val tts = rememberTtsManager()
    var showGujarati by remember { mutableStateOf(true) }
    var slowSpeed by remember { mutableStateOf(false) }
    var activeWord by remember { mutableStateOf<StoryGlossWord?>(null) }
    val answers = remember(story.id) { mutableStateMapOf<String, String>() }
    var completed by remember(story.id) { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("${story.emoji} ${story.title}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    GujaratiText(story.titleGu, fontSize = 12.sp)
                }
            },
            navigationIcon = {
                IconButton(onClick = { selectedStory = null }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to stories")
                }
            }
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 700.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Playback speed + Gujarati translation controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = slowSpeed,
                        onClick = { slowSpeed = !slowSpeed },
                        leadingIcon = { Icon(Icons.Rounded.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(if (slowSpeed) "0.75x Slow" else "1.0x Normal") }
                    )
                    FilterChip(
                        selected = showGujarati,
                        onClick = { showGujarati = !showGujarati },
                        label = { Text(if (showGujarati) "ગુજરાતી ON" else "English Only") }
                    )
                    Spacer(Modifier.weight(1f))
                    Button(
                        onClick = { tts.speak(story.paragraphsEn.joinToString(" "), slow = slowSpeed) },
                        modifier = Modifier.height(44.dp)
                    ) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = "Listen to full story", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Listen")
                    }
                }

                // Paragraphs
                story.paragraphsEn.forEachIndexed { idx, paraEn ->
                    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.Top) {
                                Text(paraEn, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                IconButton(onClick = { tts.speak(paraEn, slow = slowSpeed) }) {
                                    Icon(Icons.Rounded.VolumeUp, contentDescription = "Listen paragraph", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                            if (showGujarati && idx < story.paragraphsGu.size) {
                                GujaratiText(story.paragraphsGu[idx], fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                // Moral
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GujaratiText("💡 બોધ (Moral): ${story.moralGu}", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(14.dp))
                }

                // Tap-to-translate glossary
                Text("Tap a Word to Learn (શબ્દાર્થ)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    story.glossary.forEach { gw ->
                        FilterChip(
                            selected = activeWord?.word == gw.word,
                            onClick = {
                                activeWord = gw
                                tts.speak(gw.word, slow = slowSpeed)
                            },
                            label = { Text(gw.word) }
                        )
                    }
                }
                if (activeWord != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${activeWord!!.word}  →  ${activeWord!!.gujarati}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            GujaratiText("ઉચ્ચાર: ${activeWord!!.pronunciation}", fontSize = 13.sp)
                        }
                    }
                }

                // Mini Quiz
                Spacer(Modifier.height(4.dp))
                Text("Quick Comprehension Quiz", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                story.quiz.forEach { q ->
                    val chosen = answers[q.id]
                    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(q.prompt, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            GujaratiText(q.gujaratiPrompt, fontSize = 13.sp)
                            q.options.forEach { opt ->
                                val isSelected = chosen == opt
                                val isRight = opt == q.correctAnswer
                                Surface(
                                    onClick = { answers[q.id] = opt },
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        isSelected && isRight -> SuccessContainer
                                        isSelected && !isRight -> MaterialTheme.colorScheme.errorContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    },
                                    border = if (isSelected) BorderStroke(1.5.dp, if (isRight) SuccessGreen else HeartCoral) else null,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(opt, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                                }
                            }
                            if (chosen != null) {
                                GujaratiText(q.explanationGu, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                if (!completed) {
                    Button(
                        onClick = {
                            completed = true
                            onAwardStoryXp(story.title)
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("story_complete_button")
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Finish Story (+25 XP & +5 Gems)")
                    }
                } else {
                    Surface(shape = RoundedCornerShape(14.dp), color = SuccessContainer, modifier = Modifier.fillMaxWidth()) {
                        GujaratiText("શાબાશ! તમે વાર્તા પૂર્ણ કરી લીધી છે.", fontWeight = FontWeight.Bold, color = SuccessGreen, modifier = Modifier.padding(14.dp))
                    }
                }
            }
        }
    }
}
