package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.rememberTtsManager
import com.example.data.curriculum.VocabularyCatalog
import com.example.data.model.SavedWord
import com.example.data.model.VocabWord
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.CelebrationParticleBurst
import com.example.ui.components.GujaratiText
import com.example.ui.components.SpeakerIconButton
import com.example.ui.components.YatraAccentButton
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraEmptyState
import com.example.ui.components.YatraMotion
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraSuccessButton
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.HeartCoral
import com.example.ui.theme.ReadingSerif
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TabularMetricStyle
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun VocabularyScreen(
    savedWords: List<SavedWord>,
    onToggleFavourite: (VocabWord) -> Unit,
    onReviewWord: (VocabWord, Int) -> Unit
) {
    val tts = rememberTtsManager()
    val reducedMotion = rememberPrefersReducedMotion()
    var activeTab by remember { mutableIntStateOf(0) } // 0: Lexicon, 1: Review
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
    var masteryBurstKey by remember { mutableIntStateOf(0) }

    YatraAtmosphericBackground {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            val useTwoCol = maxWidth >= 680.dp
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = YatraLayout.maxWideWidth)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            "LEXICON",
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 1.2.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            "Vocabulary",
                            fontFamily = EditorialSerif,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        GujaratiText("${VocabularyCatalog.allWords.size}+ શબ્દો • ગુજરાતી ઉચ્ચાર સાથે", fontSize = 12.sp)
                    }
                    Text(
                        text = "${savedWords.size} saved",
                        style = TabularMetricStyle,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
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
                                "Dictionary (${filtered.size})",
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
                                "Flashcard Review",
                                fontWeight = if (activeTab == 1) FontWeight.SemiBold else FontWeight.Normal,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    )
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
                                shape = RoundedCornerShape(YatraRadius.button),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 12.dp)
                                    .testTag("vocab_search_input")
                            )

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                item {
                                    FilterChip(
                                        selected = onlyFavs,
                                        onClick = { onlyFavs = !onlyFavs },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = if (onlyFavs) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        label = { Text("Saved") },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    )
                                }
                                items(VocabularyCatalog.categories) { cat ->
                                    FilterChip(
                                        selected = selectedCategory == cat,
                                        onClick = { selectedCategory = cat },
                                        label = { Text(cat) },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    )
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                            if (filtered.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                                    YatraEmptyState(
                                        icon = Icons.Rounded.Psychology,
                                        title = "No words matched",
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
                                LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp)) {
                                    items(pairs, key = { row -> row.joinToString("_") { it.id } }) { rowItems ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(24.dp)
                                        ) {
                                            rowItems.forEach { word ->
                                                val sw = savedMap[word.id]
                                                Box(modifier = Modifier.weight(1f)) {
                                                    VocabSpecimenRow(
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
                                LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp)) {
                                    items(filtered, key = { it.id }) { word ->
                                        val sw = savedMap[word.id]
                                        VocabSpecimenRow(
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
                        // Calm specimen flashcard mode
                        val card = dueForReview.getOrNull(reviewIndex % dueForReview.size.coerceAtLeast(1))
                        Column(
                            modifier = Modifier.fillMaxSize().padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (card == null) {
                                YatraEmptyState(
                                    icon = Icons.Rounded.Psychology,
                                    title = "All caught up",
                                    subtitleGu = "તમે આજના બધા ફ્લેશકાર્ડ્સ પૂરા કરી લીધા છે."
                                )
                            } else {
                                val currentIdx = (reviewIndex % dueForReview.size) + 1
                                Row(
                                    modifier = Modifier.fillMaxWidth().widthIn(max = YatraLayout.maxNarrowWidth),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "SPACED REPETITION",
                                        style = MaterialTheme.typography.labelSmall,
                                        letterSpacing = 1.sp,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Text(
                                        "$currentIdx / ${dueForReview.size}",
                                        style = TabularMetricStyle,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                AnimatedProgressBar(
                                    progress = currentIdx.toFloat() / dueForReview.size.coerceAtLeast(1),
                                    modifier = Modifier.fillMaxWidth().widthIn(max = YatraLayout.maxNarrowWidth),
                                    height = 4.dp
                                )
                                Spacer(Modifier.height(22.dp))

                                val density = LocalDensity.current.density
                                val haptic = LocalHapticFeedback.current
                                val scope = rememberCoroutineScope()
                                val swipeThresholdPx = 115f * density
                                val dragOffset = remember(card.id, reviewIndex) { Animatable(0f) }
                                var crossedThreshold by remember(card.id, reviewIndex) { mutableStateOf(false) }
                                val dragFraction = (dragOffset.value / swipeThresholdPx).coerceIn(-1.4f, 1.4f)
                                val flipRotation by animateFloatAsState(
                                    targetValue = if (showAnswer) 180f else 0f,
                                    animationSpec = if (reducedMotion) tween(0) else spring(
                                        dampingRatio = 0.78f,
                                        stiffness = Spring.StiffnessMediumLow
                                    ),
                                    label = "flashcard_flip"
                                )
                                val flipSine = sin((flipRotation * PI / 180.0).toFloat()).coerceIn(0f, 1f)
                                val dragOverlayColor = when {
                                    dragFraction > 0.12f -> SuccessGreen.copy(alpha = (abs(dragFraction) * 0.16f).coerceAtMost(0.18f))
                                    dragFraction < -0.12f -> HeartCoral.copy(alpha = (abs(dragFraction) * 0.16f).coerceAtMost(0.18f))
                                    else -> Color.Transparent
                                }
                                val dynamicElevation = if (reducedMotion) 2.dp else (3f + flipSine * 10f + abs(dragFraction) * 8f).dp

                                val submitCard: (Int) -> Unit = { quality ->
                                    if (quality == 4) {
                                        masteryBurstKey++
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                    onReviewWord(card, quality)
                                    showAnswer = false
                                    reviewIndex++
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .widthIn(max = YatraLayout.maxNarrowWidth)
                                        .height(292.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        onClick = { showAnswer = !showAnswer },
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            1.dp,
                                            when {
                                                dragFraction > 0.35f -> SuccessGreen.copy(alpha = 0.75f)
                                                dragFraction < -0.35f -> HeartCoral.copy(alpha = 0.75f)
                                                flipRotation > 90f -> MaterialTheme.colorScheme.primary
                                                else -> MaterialTheme.colorScheme.outline
                                            }
                                        ),
                                        shadowElevation = dynamicElevation,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(280.dp)
                                            .pointerInput(card.id, reviewIndex, showAnswer) {
                                                if (!showAnswer) return@pointerInput
                                                detectHorizontalDragGestures(
                                                    onDragCancel = {
                                                        crossedThreshold = false
                                                        scope.launch {
                                                            dragOffset.animateTo(
                                                                0f,
                                                                spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow)
                                                            )
                                                        }
                                                    },
                                                    onDragEnd = {
                                                        val finalOffset = dragOffset.value
                                                        crossedThreshold = false
                                                        when {
                                                            finalOffset >= swipeThresholdPx -> {
                                                                scope.launch {
                                                                    if (!reducedMotion) {
                                                                        dragOffset.animateTo(
                                                                            swipeThresholdPx * 2.8f,
                                                                            tween(durationMillis = 190)
                                                                        )
                                                                    }
                                                                    submitCard(4)
                                                                }
                                                            }
                                                            finalOffset <= -swipeThresholdPx -> {
                                                                scope.launch {
                                                                    if (!reducedMotion) {
                                                                        dragOffset.animateTo(
                                                                            -swipeThresholdPx * 2.8f,
                                                                            tween(durationMillis = 190)
                                                                        )
                                                                    }
                                                                    submitCard(1)
                                                                }
                                                            }
                                                            else -> {
                                                                scope.launch {
                                                                    dragOffset.animateTo(
                                                                        0f,
                                                                        spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow)
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    },
                                                    onHorizontalDrag = { change, dragAmount ->
                                                        change.consume()
                                                        val next = (dragOffset.value + dragAmount).coerceIn(-swipeThresholdPx * 1.9f, swipeThresholdPx * 1.9f)
                                                        val nowCrossed = abs(next) >= swipeThresholdPx
                                                        if (nowCrossed && !crossedThreshold) {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        }
                                                        crossedThreshold = nowCrossed
                                                        scope.launch { dragOffset.snapTo(next) }
                                                    }
                                                )
                                            }
                                            .graphicsLayer {
                                                if (!reducedMotion) {
                                                    val midpointDip = 1f - (0.055f * flipSine)
                                                    rotationY = flipRotation + (dragFraction * 7.5f)
                                                    rotationZ = dragFraction * 6.5f
                                                    translationX = dragOffset.value
                                                    scaleX = midpointDip
                                                    scaleY = midpointDip
                                                    cameraDistance = 14f * density
                                                }
                                            }
                                            .testTag("vocab_flashcard")
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize().background(dragOverlayColor)) {
                                            if (flipRotation <= 90f && !(reducedMotion && showAnswer)) {
                                                Column(
                                                    modifier = Modifier.fillMaxSize().padding(28.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center
                                                ) {
                                                    Text(
                                                        text = card.category.uppercase(),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        letterSpacing = 1.sp,
                                                        color = MaterialTheme.colorScheme.secondary
                                                    )
                                                    Spacer(Modifier.height(14.dp))
                                                    Text(
                                                        card.word,
                                                        fontFamily = EditorialSerif,
                                                        fontSize = 40.sp,
                                                        fontWeight = FontWeight.Normal,
                                                        color = MaterialTheme.colorScheme.onBackground,
                                                        textAlign = TextAlign.Center
                                                    )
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
                                                            "Tap to reveal Gujarati meaning",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            } else {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .graphicsLayer {
                                                            if (!reducedMotion) rotationY = 180f
                                                        }
                                                        .padding(28.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center
                                                ) {
                                                    Text(
                                                        card.word,
                                                        fontFamily = EditorialSerif,
                                                        fontSize = 26.sp,
                                                        fontWeight = FontWeight.Normal,
                                                        color = MaterialTheme.colorScheme.onBackground
                                                    )
                                                    Spacer(Modifier.height(8.dp))
                                                    GujaratiText(
                                                        "${card.gujarati}  (${card.pronunciation})",
                                                        fontSize = 20.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        textAlign = TextAlign.Center
                                                    )
                                                    Spacer(Modifier.height(14.dp))
                                                    HorizontalDivider(modifier = Modifier.width(48.dp), color = MaterialTheme.colorScheme.outline)
                                                    Spacer(Modifier.height(14.dp))
                                                    Text(
                                                        "“${card.exampleEn}”",
                                                        fontFamily = ReadingSerif,
                                                        fontStyle = FontStyle.Italic,
                                                        style = MaterialTheme.typography.bodyLarge,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        textAlign = TextAlign.Center
                                                    )
                                                    Spacer(Modifier.height(4.dp))
                                                    GujaratiText(card.exampleGu, fontSize = 13.sp, textAlign = TextAlign.Center)
                                                    Spacer(Modifier.height(8.dp))
                                                    SpeakerIconButton(onClick = { tts.speak(card.exampleEn) }, contentDescription = "Listen to example")
                                                }
                                            }

                                            // Directional swipe badge feedback while dragging
                                            if (showAnswer && abs(dragFraction) > 0.25f) {
                                                val isRight = dragFraction > 0f
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = (if (isRight) SuccessGreen else HeartCoral).copy(alpha = 0.9f),
                                                    modifier = Modifier
                                                        .align(if (isRight) Alignment.TopStart else Alignment.TopEnd)
                                                        .padding(14.dp)
                                                        .graphicsLayer {
                                                            if (!reducedMotion && flipRotation > 90f) rotationY = 180f
                                                        }
                                                ) {
                                                    Text(
                                                        text = if (isRight) "EASY" else "AGAIN",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color.White,
                                                        letterSpacing = 1.sp,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    // Non-blocking botanical particle burst above card on Easy mastery
                                    CelebrationParticleBurst(
                                        triggerKey = masteryBurstKey,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                Spacer(Modifier.height(16.dp))
                                if (!showAnswer) {
                                    YatraPrimaryButton(
                                        text = "Reveal Meaning • અર્થ જુઓ",
                                        onClick = { showAnswer = true },
                                        height = YatraLayout.buttonHeightPrimary,
                                        modifier = Modifier.fillMaxWidth().widthIn(max = YatraLayout.maxNarrowWidth)
                                    )
                                } else {
                                    Text(
                                        text = "Swipe right = Easy · Swipe left = Again",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 10.dp)
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth().widthIn(max = YatraLayout.maxNarrowWidth),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        YatraSecondaryButton(
                                            text = "Again",
                                            onClick = { submitCard(1) },
                                            height = 48.dp,
                                            modifier = Modifier.weight(1f)
                                        )
                                        YatraAccentButton(
                                            text = "Good",
                                            onClick = { submitCard(2) },
                                            height = 48.dp,
                                            modifier = Modifier.weight(1f)
                                        )
                                        YatraSuccessButton(
                                            text = "Easy",
                                            onClick = { submitCard(4) },
                                            height = 48.dp,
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
private fun VocabSpecimenRow(
    word: VocabWord,
    saved: SavedWord?,
    onSpeak: () -> Unit,
    onSpeakExample: () -> Unit,
    onToggleFav: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            word.word,
                            fontFamily = EditorialSerif,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            "L${word.level}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                    }
                    GujaratiText(
                        "${word.gujarati}  ·  ${word.pronunciation}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                SpeakerIconButton(onClick = onSpeak, contentDescription = "Speak ${word.word}")
                IconButton(onClick = onToggleFav, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = if (saved?.favourite == true) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Save to favourites",
                        tint = if (saved?.favourite == true) HeartCoral else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onSpeakExample)
            ) {
                Text(
                    "“${word.exampleEn}”",
                    fontFamily = ReadingSerif,
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurface
                )
                GujaratiText(word.exampleGu, fontSize = 12.sp)
            }
            if (saved != null && saved.masteryLevel > 0) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AnimatedProgressBar(
                        progress = (saved.masteryLevel / 5f).coerceIn(0f, 1f),
                        modifier = Modifier.weight(1f),
                        height = 3.dp,
                        color = SuccessGreen
                    )
                    Text(
                        "${saved.masteryLevel}/5",
                        style = TabularMetricStyle,
                        fontSize = 11.sp,
                        color = SuccessGreen
                    )
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
    }
}
