package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.core.rememberTtsManager
import com.example.data.curriculum.BilingualStory
import com.example.data.curriculum.StoriesAndClinicData
import com.example.data.curriculum.StoryGlossWord
import com.example.ui.components.GujaratiText
import com.example.ui.components.SpeakerIconButton
import com.example.ui.components.YatraCard
import com.example.ui.components.YatraMotion
import com.example.ui.components.YatraTopBar
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.HeartCoral
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoriesScreen(
    onAwardStoryXp: (String) -> Unit,
    onBack: () -> Unit
) {
    var selectedStory by remember { mutableStateOf<BilingualStory?>(null) }
    val reducedMotion = rememberPrefersReducedMotion()

    BackHandler {
        if (selectedStory != null) selectedStory = null else onBack()
    }

    AnimatedContent(
        targetState = selectedStory,
        transitionSpec = {
            if (reducedMotion) {
                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
            } else if (targetState != null) {
                (slideInHorizontally(tween(YatraMotion.DurationStandard, easing = YatraMotion.StandardEase)) { it / 5 } + fadeIn()) togetherWith
                    (slideOutHorizontally(tween(YatraMotion.DurationFast)) { -it / 6 } + fadeOut())
            } else {
                (slideInHorizontally(tween(YatraMotion.DurationStandard, easing = YatraMotion.StandardEase)) { -it / 5 } + fadeIn()) togetherWith
                    (slideOutHorizontally(tween(YatraMotion.DurationFast)) { it / 6 } + fadeOut())
            }
        },
        label = "stories_navigation",
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) { story ->
        if (story == null) {
            Column(modifier = Modifier.fillMaxSize()) {
                YatraTopBar(
                    title = "Bilingual Stories",
                    subtitleGu = "ટૂંકી અંગ્રેજી-ગુજરાતી વાર્તાઓ અને ઓડિયો",
                    onBack = onBack,
                    backTestTag = "stories_back_button",
                    leadingIcon = Icons.Rounded.AutoStories
                )
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 700.dp),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(StoriesAndClinicData.stories, key = { it.id }) { item ->
                            YatraCard(
                                onClick = { selectedStory = item },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("story_card_${item.id}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(item.emoji, fontSize = 30.sp)
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            item.title,
                                            fontFamily = FredokaDisplay,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        GujaratiText(
                                            item.titleGu,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            "${item.levelLabel} • ${item.readTimeMin} min read",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Button(
                                        onClick = { selectedStory = item },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("Read", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val tts = rememberTtsManager()
            var showGujarati by remember { mutableStateOf(true) }
            var slowSpeed by remember { mutableStateOf(false) }
            var activeWord by remember { mutableStateOf<StoryGlossWord?>(null) }
            val answers = remember(story.id) { mutableStateMapOf<String, String>() }
            var completed by remember(story.id) { mutableStateOf(false) }

            Column(modifier = Modifier.fillMaxSize()) {
                YatraTopBar(
                    title = "${story.emoji} ${story.title}",
                    subtitleGu = story.titleGu,
                    onBack = { selectedStory = null }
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = slowSpeed,
                                onClick = { slowSpeed = !slowSpeed },
                                leadingIcon = {
                                    Icon(
                                        Icons.Rounded.SlowMotionVideo,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(if (slowSpeed) "0.75x Slow" else "1.0x Normal") }
                            )
                            FilterChip(
                                selected = showGujarati,
                                onClick = { showGujarati = !showGujarati },
                                label = { Text(if (showGujarati) "ગુજરાતી ON" else "English Only") }
                            )
                            Spacer(Modifier.weight(1f))
                            val listenInteraction = remember { MutableInteractionSource() }
                            Button(
                                onClick = { tts.speak(story.paragraphsEn.joinToString(" "), slow = slowSpeed) },
                                interactionSource = listenInteraction,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .tactilePressScale(listenInteraction)
                            ) {
                                Icon(
                                    Icons.Rounded.VolumeUp,
                                    contentDescription = "Listen to full story",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Listen", fontWeight = FontWeight.Bold)
                            }
                        }

                        story.paragraphsEn.forEachIndexed { idx, paraEn ->
                            YatraCard(modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.Top) {
                                        Text(
                                            paraEn,
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        SpeakerIconButton(
                                            onClick = { tts.speak(paraEn, slow = slowSpeed) },
                                            contentDescription = "Listen paragraph"
                                        )
                                    }
                                    AnimatedVisibility(visible = showGujarati && idx < story.paragraphsGu.size) {
                                        GujaratiText(
                                            story.paragraphsGu[idx],
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            GujaratiText(
                                "💡 બોધ (Moral): ${story.moralGu}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(14.dp)
                            )
                        }

                        Text(
                            "Tap a Word to Learn (શબ્દાર્થ)",
                            fontFamily = FredokaDisplay,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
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
                        AnimatedVisibility(visible = activeWord != null) {
                            activeWord?.let { word ->
                                YatraCard(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                    contentPadding = PaddingValues(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        "${word.word}  →  ${word.gujarati}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    GujaratiText("ઉચ્ચાર: ${word.pronunciation}", fontSize = 13.sp)
                                }
                            }
                        }

                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Quick Comprehension Quiz",
                            fontFamily = FredokaDisplay,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        story.quiz.forEach { q ->
                            val chosen = answers[q.id]
                            YatraCard(modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(q.prompt, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    GujaratiText(q.gujaratiPrompt, fontSize = 13.sp)
                                    q.options.forEach { opt ->
                                        val isSelected = chosen == opt
                                        val isRight = opt == q.correctAnswer
                                        val optBg by animateColorAsState(
                                            targetValue = when {
                                                isSelected && isRight -> SuccessContainer
                                                isSelected && !isRight -> MaterialTheme.colorScheme.errorContainer
                                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                            },
                                            label = "story_opt_bg"
                                        )
                                        val optInteraction = remember { MutableInteractionSource() }
                                        Surface(
                                            onClick = { answers[q.id] = opt },
                                            interactionSource = optInteraction,
                                            shape = RoundedCornerShape(14.dp),
                                            color = optBg,
                                            border = if (isSelected) {
                                                BorderStroke(1.5.dp, if (isRight) SuccessGreen else HeartCoral)
                                            } else {
                                                BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .tactilePressScale(optInteraction, pressedScale = 0.985f)
                                        ) {
                                            Text(
                                                opt,
                                                style = MaterialTheme.typography.bodyMedium,
                                                modifier = Modifier.padding(14.dp)
                                            )
                                        }
                                    }
                                    AnimatedVisibility(visible = chosen != null) {
                                        GujaratiText(
                                            q.explanationGu,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        if (!completed) {
                            val finishInteraction = remember { MutableInteractionSource() }
                            Button(
                                onClick = {
                                    completed = true
                                    onAwardStoryXp(story.title)
                                },
                                interactionSource = finishInteraction,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .tactilePressScale(finishInteraction)
                                    .testTag("story_complete_button")
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Finish Story (+25 XP & +5 Gems)", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            YatraCard(
                                containerColor = SuccessContainer,
                                borderColor = SuccessGreen.copy(alpha = 0.5f),
                                contentPadding = PaddingValues(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                GujaratiText(
                                    "શાબાશ! તમે વાર્તા પૂર્ણ કરી લીધી છે.",
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessGreen
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
