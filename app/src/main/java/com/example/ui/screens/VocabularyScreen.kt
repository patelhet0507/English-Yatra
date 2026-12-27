package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.FlipToBack
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.rememberTtsManager
import com.example.data.curriculum.VocabularyCatalog
import com.example.data.model.SavedWord
import com.example.data.model.VocabWord
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.GujaratiText
import com.example.ui.components.SpeakerIconButton
import com.example.ui.components.YatraAccentButton
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraCard
import com.example.ui.components.YatraEmptyState
import com.example.ui.components.YatraMotion
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraSuccessButton
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.HeartCoral
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.YatraLayout

@Composable
fun VocabularyScreen(
    savedWords: List<SavedWord>,
    onToggleFavourite: (VocabWord) -> Unit,
    onReviewWord: (VocabWord, Int) -> Unit
) {
    val tts = rememberTtsManager()
    val reducedMotion = rememberPrefersReducedMotion()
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

    YatraAtmosphericBackground {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            val useTwoCol = maxWidth >= 660.dp
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = YatraLayout.maxWideWidth)
            ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Vocabulary Builder", fontFamily = FredokaDisplay, fontSize = 24.sp, fontWeight = FontWeight.Bold)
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

            TabRow(
                selectedTabIndex = activeTab,
                containerColor = androidx.compose.ui.graphics.Color.Transparent
            ) {
                Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Library (${filtered.size})", fontWeight = FontWeight.SemiBold) })
                Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Flashcard Review", fontWeight = FontWeight.SemiBold) })
            }

            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    if (reducedMotion) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    else fadeIn(tween(YatraMotion.DurationStandard)) togetherWith fadeOut(tween(YatraMotion.DurationFast))
                },
                label = "vocab_tab_transition"
            ) { tab ->
                if (tab == 0) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            placeholder = { Text("Search English or ગુજરાતી...") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .testTag("vocab_search_input")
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
                            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                                YatraEmptyState(
                                    icon = Icons.Rounded.Psychology,
                                    title = "No words matched your filter",
                                    subtitleGu = "અન્ય કેટેગરી અથવા અલગ શબ્દ લખીને શોધો.",
                                    actionLabel = if (query.isNotEmpty() || selectedCategory != "All" || onlyFavs) "Reset Filters" else null,
                                    onAction = if (query.isNotEmpty() || selectedCategory != "All" || onlyFavs) {
                                        {
                                            query = ""
                                            selectedCategory = "All"
                                            onlyFavs = false
                                        }
                                    } else null
                                )
                            }
                        } else if (useTwoCol) {
                            val pairs = remember(filtered) { filtered.chunked(2) }
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(pairs, key = { row -> row.joinToString("_") { it.id } }) { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        rowItems.forEach { word ->
                                            val sw = savedMap[word.id]
                                            Box(modifier = Modifier.weight(1f)) {
                                                VocabCard(
                                                    word = word,
                                                    saved = sw,
                                                    onSpeak = { tts.speak(word.word) },
                                                    onSpeakExample = { tts.speak(word.exampleEn) },
                                                    onToggleFav = { onToggleFavourite(word) }
                                                )
                                            }
                                        }
                                        if (rowItems.size == 1) {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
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
                    }
                } else {
                    // Spaced Repetition 3D Flip Flashcard Mode
                    val card = dueForReview.getOrNull(reviewIndex % dueForReview.size.coerceAtLeast(1))
                    Column(
                        modifier = Modifier.fillMaxSize().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (card == null) {
                            YatraEmptyState(
                                icon = Icons.Rounded.Psychology,
                                title = "All caught up! 🎉",
                                subtitleGu = "તમે આજના બધા ફ્લેશકાર્ડ્સ પૂરા કરી લીધા છે."
                            )
                        } else {
                            val currentIdx = (reviewIndex % dueForReview.size) + 1
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Spaced Repetition",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        "$currentIdx of ${dueForReview.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            AnimatedProgressBar(
                                progress = currentIdx.toFloat() / dueForReview.size.coerceAtLeast(1),
                                modifier = Modifier.fillMaxWidth(),
                                height = 7.dp
                            )
                            Spacer(Modifier.height(18.dp))

                            AnimatedContent(
                                targetState = card.id + "_$reviewIndex",
                                transitionSpec = {
                                    if (reducedMotion) {
                                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                    } else {
                                        (fadeIn(tween(YatraMotion.DurationStandard)) +
                                            slideInHorizontally(tween(YatraMotion.DurationStandard)) { it / 6 }) togetherWith
                                            (fadeOut(tween(YatraMotion.DurationFast)) +
                                                slideOutHorizontally(tween(YatraMotion.DurationFast)) { -it / 6 })
                                    }
                                },
                                label = "flashcard_slide"
                            ) { _ ->
                                val density = LocalDensity.current.density
                                val flipRotation by animateFloatAsState(
                                    targetValue = if (showAnswer) 180f else 0f,
                                    animationSpec = if (reducedMotion) tween(0) else tween(durationMillis = 420, easing = YatraMotion.StandardEase),
                                    label = "flashcard_flip"
                                )
                                val cardInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    onClick = { showAnswer = !showAnswer },
                                    interactionSource = cardInteraction,
                                    shape = RoundedCornerShape(28.dp),
                                    color = if (flipRotation > 90f) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                    else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        2.dp,
                                        if (flipRotation > 90f) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)
                                    ),
                                    shadowElevation = 4.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(280.dp)
                                        .tactilePressScale(cardInteraction, pressedScale = 0.98f)
                                        .graphicsLayer {
                                            if (!reducedMotion) {
                                                rotationY = flipRotation
                                                cameraDistance = 12f * density
                                            }
                                        }
                                ) {
                                    if (flipRotation <= 90f && !(reducedMotion && showAnswer)) {
                                        // Front side: Word + Audio + Tap Hint
                                        Column(
                                            modifier = Modifier.fillMaxSize().padding(24.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = MaterialTheme.colorScheme.secondaryContainer
                                            ) {
                                                Text(
                                                    card.category,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                            Spacer(Modifier.height(14.dp))
                                            Text(card.word, fontFamily = FredokaDisplay, fontSize = 34.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                            Spacer(Modifier.height(10.dp))
                                            SpeakerIconButton(onClick = { tts.speak(card.word) })
                                            Spacer(Modifier.height(16.dp))
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Icon(
                                                    Icons.Rounded.FlipToBack,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    "Tap card to flip for Gujarati",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    } else {
                                        // Back side: Gujarati + Example + Pronunciation
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .graphicsLayer {
                                                    if (!reducedMotion) rotationY = 180f
                                                }
                                                .padding(24.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(card.word, fontFamily = FredokaDisplay, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                            Spacer(Modifier.height(6.dp))
                                            GujaratiText(
                                                "${card.gujarati}  (${card.pronunciation})",
                                                fontSize = 21.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(Modifier.height(12.dp))
                                            Text(card.exampleEn, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
                                            Spacer(Modifier.height(4.dp))
                                            GujaratiText(card.exampleGu, fontSize = 13.sp, textAlign = TextAlign.Center)
                                            Spacer(Modifier.height(12.dp))
                                            SpeakerIconButton(onClick = { tts.speak(card.exampleEn) }, contentDescription = "Listen to example")
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(20.dp))
                            if (!showAnswer) {
                                YatraPrimaryButton(
                                    text = "Flip Card • અર્થ જુઓ",
                                    onClick = { showAnswer = true },
                                    height = YatraLayout.buttonHeightPrimary,
                                    modifier = Modifier.fillMaxWidth().widthIn(max = YatraLayout.maxNarrowWidth)
                                )
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth().widthIn(max = YatraLayout.maxNarrowWidth),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    YatraSecondaryButton(
                                        text = "Again",
                                        onClick = {
                                            onReviewWord(card, 1)
                                            showAnswer = false
                                            reviewIndex++
                                        },
                                        height = 50.dp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    YatraAccentButton(
                                        text = "Good",
                                        onClick = {
                                            onReviewWord(card, 2)
                                            showAnswer = false
                                            reviewIndex++
                                        },
                                        height = 50.dp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    YatraSuccessButton(
                                        text = "Easy",
                                        onClick = {
                                            onReviewWord(card, 4)
                                            showAnswer = false
                                            reviewIndex++
                                        },
                                        height = 50.dp,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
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
    YatraCard(
        shape = RoundedCornerShape(20.dp),
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(word.word, fontFamily = FredokaDisplay, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(8.dp))
                    Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                        Text(
                            "L${word.level}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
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
            IconButton(onClick = onToggleFav, modifier = Modifier.size(48.dp)) {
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
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AnimatedProgressBar(
                    progress = (saved.masteryLevel / 5f).coerceIn(0f, 1f),
                    modifier = Modifier.weight(1f),
                    height = 5.dp,
                    color = SuccessGreen
                )
                Text(
                    "Mastery ${saved.masteryLevel}/5",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = SuccessGreen
                )
            }
        }
    }
}
