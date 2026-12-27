package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.rememberTtsManager
import com.example.data.curriculum.VocabularyCatalog
import com.example.data.model.SavedWord
import com.example.data.model.VocabWord
import com.example.ui.components.GujaratiText
import com.example.ui.components.SpeakerIconButton
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.HeartCoral
import com.example.ui.theme.SuccessGreen

@Composable
fun VocabularyScreen(
    savedWords: List<SavedWord>,
    onToggleFavourite: (VocabWord) -> Unit,
    onReviewWord: (VocabWord, Int) -> Unit
) {
    val tts = rememberTtsManager()
    var activeTab by remember { mutableIntStateOf(0) } // 0: Library, 1: Spaced Review
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var onlyFavs by remember { mutableStateOf(false) }

    val savedMap = remember(savedWords) { savedWords.associateBy { it.wordId } }

    val filtered = remember(query, selectedCategory, onlyFavs, savedMap) {
        VocabularyCatalog.allWords.filter { w ->
            val catOk = selectedCategory == "All" || w.category == selectedCategory
            val favOk = !onlyFavs || savedMap[w.id]?.favourite == true
            val q = query.trim().lowercase()
            val qOk = q.isEmpty() || w.word.lowercase().contains(q) || w.gujarati.contains(q) || w.pronunciation.contains(q)
            catOk && favOk && qOk
        }
    }

    val dueForReview = remember(savedMap) {
        val now = System.currentTimeMillis()
        val dueSaved = VocabularyCatalog.allWords.filter { w ->
            val sw = savedMap[w.id]
            sw != null && sw.nextReviewAtMs <= now
        }
        if (dueSaved.isNotEmpty()) dueSaved else VocabularyCatalog.allWords.filter { savedMap[it.id] == null }.take(15)
    }

    var reviewIndex by remember { mutableIntStateOf(0) }
    var showAnswer by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Vocabulary Builder", fontFamily = FredokaDisplay, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    GujaratiText("${VocabularyCatalog.allWords.size}+ શબ્દો • ગુજરાતી ઉચ્ચાર સાથે", fontSize = 12.sp)
                }
                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(
                        text = "${savedWords.size} saved",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            TabRow(selectedTabIndex = activeTab) {
                Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Library (${filtered.size})") })
                Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Flashcard Review") })
            }

            if (activeTab == 0) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    placeholder = { Text("Search English or ગુજરાતી...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp).testTag("vocab_search_input")
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = onlyFavs,
                            onClick = { onlyFavs = !onlyFavs },
                            label = { Text("♥ Favourites") }
                        )
                    }
                    items(VocabularyCatalog.categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                if (filtered.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.Psychology, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            Text("No words matched your filter.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered, key = { it.id }) { word ->
                            val sw = savedMap[word.id]
                            VocabCard(
                                word = word,
                                saved = sw,
                                onSpeak = { tts.speak(word.word) },
                                onSpeakExample = { tts.speak(word.exampleEn) },
                                onToggleFav = { onToggleFavourite(word) }
                            )
                        }
                    }
                }
            } else {
                // Spaced Repetition Flashcard Mode
                val card = dueForReview.getOrNull(reviewIndex % dueForReview.size.coerceAtLeast(1))
                Column(
                    modifier = Modifier.fillMaxSize().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (card == null) {
                        Text("All caught up! 🎉", fontFamily = FredokaDisplay, fontSize = 24.sp)
                    } else {
                        Text(
                            "Spaced Repetition • Card ${(reviewIndex % dueForReview.size) + 1} of ${dueForReview.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(14.dp))
                        Card(
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(270.dp)
                                .clickable { showAnswer = !showAnswer }
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(card.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                Text(card.word, fontFamily = FredokaDisplay, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                                SpeakerIconButton(onClick = { tts.speak(card.word) })
                                if (showAnswer) {
                                    Spacer(Modifier.height(10.dp))
                                    GujaratiText(
                                        "${card.gujarati}  (${card.pronunciation})",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(card.exampleEn, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                                    GujaratiText(card.exampleGu, fontSize = 13.sp, textAlign = TextAlign.Center)
                                } else {
                                    Spacer(Modifier.height(14.dp))
                                    Text("Tap card to reveal Gujarati meaning", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        Spacer(Modifier.height(18.dp))
                        if (!showAnswer) {
                            Button(
                                onClick = { showAnswer = true },
                                modifier = Modifier.fillMaxWidth().height(52.dp)
                            ) { Text("Show Answer • અર્થ જુઓ") }
                        } else {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        onReviewWord(card, 1)
                                        showAnswer = false
                                        reviewIndex++
                                    },
                                    modifier = Modifier.weight(1f).height(50.dp)
                                ) { Text("Again") }
                                Button(
                                    onClick = {
                                        onReviewWord(card, 2)
                                        showAnswer = false
                                        reviewIndex++
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                    modifier = Modifier.weight(1f).height(50.dp)
                                ) { Text("Good") }
                                Button(
                                    onClick = {
                                        onReviewWord(card, 4)
                                        showAnswer = false
                                        reviewIndex++
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                    modifier = Modifier.weight(1f).height(50.dp)
                                ) { Text("Easy") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VocabCard(
    word: VocabWord,
    saved: SavedWord?,
    onSpeak: () -> Unit,
    onSpeakExample: () -> Unit,
    onToggleFav: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(word.word, fontFamily = FredokaDisplay, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                        Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                            Text(
                                "L${word.level}",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    GujaratiText(
                        "${word.gujarati}  •  ${word.pronunciation}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                SpeakerIconButton(onClick = onSpeak, contentDescription = "Speak ${word.word}")
                IconButton(onClick = onToggleFav) {
                    Icon(
                        imageVector = if (saved?.favourite == true) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Save to favourites",
                        tint = if (saved?.favourite == true) HeartCoral else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onSpeakExample),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(word.exampleEn, style = MaterialTheme.typography.bodyMedium)
                    GujaratiText(word.exampleGu, fontSize = 12.sp)
                }
            }
            if (saved != null && saved.masteryLevel > 0) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Mastery ${saved.masteryLevel}/5 • Reviewed ${saved.reviewCount}x",
                    style = MaterialTheme.typography.labelSmall,
                    color = SuccessGreen
                )
            }
        }
    }
}
