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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FlipToBack
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.ui.components.YatraAnimatedCountText
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraRouteBackdrop
import com.example.ui.components.YatraEmptyState
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraFilterChip
import com.example.ui.components.YatraMasthead
import com.example.ui.components.YatraMotion
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraSearchField
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraSegmentedControl
import com.example.ui.components.YatraStamp
import com.example.ui.components.YatraSuccessButton
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.ReadingSerif
import com.example.ui.theme.TabularMetricStyle
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraEyebrowStyle
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke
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
    val catalogNumbers = remember {
        VocabularyCatalog.allWords.withIndex().associate { (index, word) -> word.id to index + 1 }
    }
    val favouriteCount = remember(savedMap) { savedMap.values.count { it.favourite } }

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

    val filtersActive = query.isNotBlank() || selectedCategory != "All" || onlyFavs
    val resetFilters: () -> Unit = {
        query = ""
        selectedCategory = "All"
        onlyFavs = false
    }

    YatraAtmosphericBackground {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            YatraRouteBackdrop(modifier = Modifier.fillMaxSize())
            val useTwoCol = maxWidth >= 680.dp
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = YatraLayout.maxWideWidth)
            ) {
                YatraMasthead(
                    eyebrow = "Your word almanac",
                    title = "The Lexicon",
                    subtitleGu = "${VocabularyCatalog.allWords.size}+ શબ્દો • ગુજરાતી ઉચ્ચાર સાથે",
                    modifier = Modifier.padding(
                        start = YatraLayout.screenHorizontal,
                        end = YatraLayout.screenHorizontal,
                        top = 16.dp,
                        bottom = 12.dp
                    ),
                    trailing = {
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            YatraAnimatedCountText(
                                value = savedWords.size.toLong(),
                                serif = true,
                                fontSize = 30.sp,
                                lineHeight = 32.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (savedWords.size == 1) "WORD SAVED" else "WORDS SAVED",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.5.sp,
                                letterSpacing = 1.1.sp,
                                color = YatraColors.onSurfaceMuted,
                                maxLines = 1
                            )
                        }
                    }
                )

                YatraSegmentedControl(
                    options = listOf("Dictionary (${filtered.size})", "Flashcard Review"),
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
                    label = "vocab_tab_transition"
                ) { tab ->
                    if (tab == 0) {
                        LexiconDictionaryTab(
                            query = query,
                            onQueryChange = { query = it },
                            selectedCategory = selectedCategory,
                            onSelectCategory = { selectedCategory = it },
                            onlyFavs = onlyFavs,
                            onToggleFavsOnly = { onlyFavs = !onlyFavs },
                            favouriteCount = favouriteCount,
                            filtered = filtered,
                            savedMap = savedMap,
                            catalogNumbers = catalogNumbers,
                            filtersActive = filtersActive,
                            onResetFilters = resetFilters,
                            useTwoCol = useTwoCol,
                            onSpeak = { word -> tts.speak(word.word) },
                            onSpeakExample = { word -> tts.speak(word.exampleEn) },
                            onToggleFavourite = onToggleFavourite
                        )
                    } else {
                        LexiconReviewTab(
                            dueForReview = dueForReview,
                            reviewIndex = reviewIndex,
                            showAnswer = showAnswer,
                            onShowAnswerChange = { showAnswer = it },
                            reducedMotion = reducedMotion,
                            masteryBurstKey = masteryBurstKey,
                            onMasteryBurst = { masteryBurstKey++ },
                            onReviewWord = onReviewWord,
                            onReviewIndexChange = { reviewIndex = it },
                            onSpeak = { text -> tts.speak(text) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LexiconDictionaryTab(
    query: String,
    onQueryChange: (String) -> Unit,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    onlyFavs: Boolean,
    onToggleFavsOnly: () -> Unit,
    favouriteCount: Int,
    filtered: List<VocabWord>,
    savedMap: Map<String, SavedWord>,
    catalogNumbers: Map<String, Int>,
    filtersActive: Boolean,
    onResetFilters: () -> Unit,
    useTwoCol: Boolean,
    onSpeak: (VocabWord) -> Unit,
    onSpeakExample: (VocabWord) -> Unit,
    onToggleFavourite: (VocabWord) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        YatraSearchField(
            query = query,
            onQueryChange = onQueryChange,
            placeholder = "Search English or ગુજરાતી...",
            modifier = Modifier
                .padding(
                    start = YatraLayout.screenHorizontal,
                    end = YatraLayout.screenHorizontal,
                    top = 12.dp,
                    bottom = 4.dp
                )
                .testTag("vocab_search_input")
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = YatraLayout.screenHorizontal),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
        ) {
            item {
                YatraFilterChip(
                    text = if (favouriteCount > 0) "Favourites ($favouriteCount)" else "Favourites",
                    selected = onlyFavs,
                    onClick = onToggleFavsOnly,
                    leadingIcon = if (onlyFavs) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder
                )
            }
            items(VocabularyCatalog.categories) { cat ->
                YatraFilterChip(
                    text = cat,
                    selected = selectedCategory == cat,
                    onClick = { onSelectCategory(cat) }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(horizontal = YatraLayout.screenHorizontal),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (filtersActive) {
                    "Showing ${filtered.size} of ${VocabularyCatalog.allWords.size}"
                } else {
                    "${VocabularyCatalog.allWords.size} entries · English to ગુજરાતી"
                },
                style = YatraEyebrowStyle,
                color = YatraColors.onSurfaceMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (filtersActive) {
                Spacer(Modifier.width(8.dp))
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(YatraRadius.stamp))
                        .clickable(onClick = onResetFilters)
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Reset",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        HorizontalDivider(color = YatraColors.hairlineBorder)

        when {
            filtered.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    YatraEmptyState(
                        icon = Icons.Rounded.Psychology,
                        title = "No words matched",
                        subtitleGu = "અન્ય કેટેગરી અથવા અલગ શબ્દ લખીને શોધો.",
                        actionLabel = if (filtersActive) "Reset Filters" else null,
                        onAction = if (filtersActive) onResetFilters else null
                    )
                }
            }
            useTwoCol -> {
                val pairs = remember(filtered) { filtered.chunked(2) }
                LazyColumn(contentPadding = PaddingValues(horizontal = YatraLayout.screenHorizontal, vertical = 2.dp)) {
                    items(pairs, key = { row -> row.joinToString("_") { it.id } }) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)
                        ) {
                            rowItems.getOrNull(0)?.let { word ->
                                Box(modifier = Modifier.weight(1f)) {
                                    VocabSpecimenRow(
                                        word = word,
                                        saved = savedMap[word.id],
                                        index = catalogNumbers[word.id] ?: 0,
                                        onSpeak = { onSpeak(word) },
                                        onSpeakExample = { onSpeakExample(word) },
                                        onToggleFav = { onToggleFavourite(word) }
                                    )
                                }
                            }
                            if (rowItems.size > 1) {
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 16.dp)
                                        .width(1.dp)
                                        .fillMaxHeight()
                                        .background(YatraColors.hairlineBorder)
                                )
                                rowItems.getOrNull(1)?.let { word ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        VocabSpecimenRow(
                                            word = word,
                                            saved = savedMap[word.id],
                                            index = catalogNumbers[word.id] ?: 0,
                                            onSpeak = { onSpeak(word) },
                                            onSpeakExample = { onSpeakExample(word) },
                                            onToggleFav = { onToggleFavourite(word) }
                                        )
                                    }
                                }
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
            else -> {
                LazyColumn(contentPadding = PaddingValues(horizontal = YatraLayout.screenHorizontal, vertical = 2.dp)) {
                    items(filtered, key = { it.id }) { word ->
                        VocabSpecimenRow(
                            word = word,
                            saved = savedMap[word.id],
                            index = catalogNumbers[word.id] ?: 0,
                            onSpeak = { onSpeak(word) },
                            onSpeakExample = { onSpeakExample(word) },
                            onToggleFav = { onToggleFavourite(word) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LexiconReviewTab(
    dueForReview: List<VocabWord>,
    reviewIndex: Int,
    showAnswer: Boolean,
    onShowAnswerChange: (Boolean) -> Unit,
    reducedMotion: Boolean,
    masteryBurstKey: Int,
    onMasteryBurst: () -> Unit,
    onReviewWord: (VocabWord, Int) -> Unit,
    onReviewIndexChange: (Int) -> Unit,
    onSpeak: (String) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val viewportMinHeight = (maxHeight - 32.dp).coerceAtLeast(0.dp)
        val card = dueForReview.getOrNull(reviewIndex % dueForReview.size.coerceAtLeast(1))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = YatraLayout.screenHorizontal, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (card == null) {
                Box(
                    modifier = Modifier.fillMaxWidth().heightIn(min = viewportMinHeight),
                    contentAlignment = Alignment.Center
                ) {
                    YatraEmptyState(
                        icon = Icons.Rounded.Psychology,
                        title = "All caught up",
                        subtitleGu = "તમે આજના બધા ફ્લેશકાર્ડ્સ પૂરા કરી લીધા છે."
                    )
                }
            } else {
                val currentIdx = (reviewIndex % dueForReview.size) + 1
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
                    dragFraction > 0.12f -> YatraColors.success.copy(alpha = (abs(dragFraction) * 0.16f).coerceAtMost(0.18f))
                    dragFraction < -0.12f -> YatraColors.destructive.copy(alpha = (abs(dragFraction) * 0.16f).coerceAtMost(0.18f))
                    else -> Color.Transparent
                }
                val cardBorderColor = when {
                    dragFraction > 0.35f -> YatraColors.success
                    dragFraction < -0.35f -> YatraColors.destructive
                    flipRotation > 90f -> MaterialTheme.colorScheme.primary
                    else -> YatraColors.hairlineBorder
                }
                val dynamicElevation = if (reducedMotion) 0.dp else (2f * (flipSine + abs(dragFraction)).coerceIn(0f, 1f)).dp

                val submitCard: (Int) -> Unit = { quality ->
                    if (quality == 4) {
                        onMasteryBurst()
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    onReviewWord(card, quality)
                    onShowAnswerChange(false)
                    onReviewIndexChange(reviewIndex + 1)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = YatraLayout.maxNarrowWidth)
                        .heightIn(min = viewportMinHeight),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        YatraEyebrow("Spaced repetition")
                        Text(
                            text = "$currentIdx / ${dueForReview.size}",
                            style = TabularMetricStyle,
                            fontSize = 13.sp,
                            color = YatraColors.onSurfaceMuted
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    AnimatedProgressBar(
                        progress = currentIdx.toFloat() / dueForReview.size.coerceAtLeast(1),
                        modifier = Modifier.fillMaxWidth(),
                        height = 4.dp,
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = YatraColors.learningTrack
                    )
                    Spacer(Modifier.height(20.dp))

                    Box(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 312.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Deck peeks: two resting card-backs under the active card
                        // so the swipe deck reads as a physical stack.
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 300.dp)
                                .padding(horizontal = 34.dp)
                                .offset(y = 22.dp)
                                .graphicsLayer {
                                    rotationZ = 2f
                                    scaleX = 0.93f
                                    scaleY = 0.93f
                                }
                                .clip(RoundedCornerShape(YatraRadius.hero))
                                .background(YatraColors.surfaceSunken)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 300.dp)
                                .padding(horizontal = 17.dp)
                                .offset(y = 11.dp)
                                .graphicsLayer {
                                    rotationZ = -2f
                                    scaleX = 0.965f
                                    scaleY = 0.965f
                                }
                                .clip(RoundedCornerShape(YatraRadius.hero))
                                .background(YatraColors.mutedSurface)
                        )
                        Surface(
                            onClick = { onShowAnswerChange(!showAnswer) },
                            shape = RoundedCornerShape(YatraRadius.hero),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(YatraStroke.hairline, cardBorderColor),
                            shadowElevation = dynamicElevation,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 300.dp)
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
                                    FlashcardFrontFace(
                                        word = card,
                                        onSpeakWord = { onSpeak(card.word) }
                                    )
                                } else {
                                    FlashcardBackFace(
                                        word = card,
                                        reducedMotion = reducedMotion,
                                        onSpeakExample = { onSpeak(card.exampleEn) }
                                    )
                                }

                                // Directional swipe badge feedback while dragging
                                if (showAnswer && abs(dragFraction) > 0.25f) {
                                    val isRight = dragFraction > 0f
                                    Surface(
                                        shape = RoundedCornerShape(YatraRadius.stamp),
                                        color = if (isRight) YatraColors.success else YatraColors.destructive,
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
                                            color = if (isRight) YatraColors.onSuccess else MaterialTheme.colorScheme.onError,
                                            letterSpacing = 1.sp,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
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
                            onClick = { onShowAnswerChange(true) },
                            height = YatraLayout.buttonHeightPrimary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Text(
                            text = "Swipe right = Easy · Swipe left = Again",
                            style = MaterialTheme.typography.labelSmall,
                            color = YatraColors.onSurfaceMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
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

@Composable
private fun FlashcardFrontFace(
    word: VocabWord,
    onSpeakWord: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 26.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        YatraStamp(
            text = word.category,
            containerColor = YatraColors.mutedSurface,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            borderColor = YatraColors.hairlineBorder
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = word.word,
            fontFamily = EditorialSerif,
            fontSize = 42.sp,
            lineHeight = 44.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        GujaratiText(
            text = word.pronunciation,
            fontSize = 14.sp,
            color = YatraColors.onSurfaceMuted,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        SpeakerIconButton(onClick = onSpeakWord, contentDescription = "Speak ${word.word}")
        Spacer(Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.FlipToBack,
                contentDescription = null,
                tint = YatraColors.onSurfaceMuted,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = "Tap to reveal Gujarati meaning",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FlashcardBackFace(
    word: VocabWord,
    reducedMotion: Boolean,
    onSpeakExample: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                if (!reducedMotion) rotationY = 180f
            }
            .padding(horizontal = 24.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = word.word,
            fontFamily = EditorialSerif,
            fontSize = 25.sp,
            lineHeight = 29.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(6.dp))
        GujaratiText(
            text = word.gujarati,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(2.dp))
        GujaratiText(
            text = word.pronunciation,
            fontSize = 13.sp,
            color = YatraColors.onSurfaceMuted,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(10.dp))
        HorizontalDivider(
            modifier = Modifier.width(44.dp),
            color = MaterialTheme.colorScheme.secondary
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "“${word.exampleEn}”",
            fontFamily = ReadingSerif,
            fontStyle = FontStyle.Italic,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        GujaratiText(word.exampleGu, fontSize = 13.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        SpeakerIconButton(onClick = onSpeakExample, contentDescription = "Listen to example")
    }
}

@Composable
private fun VocabSpecimenRow(
    word: VocabWord,
    saved: SavedWord?,
    index: Int,
    onSpeak: () -> Unit,
    onSpeakExample: () -> Unit,
    onToggleFav: () -> Unit
) {
    val isFavourite = saved?.favourite == true
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = index.toString().padStart(3, '0'),
                style = TabularMetricStyle,
                fontSize = 10.5.sp,
                letterSpacing = 0.6.sp,
                color = YatraColors.onSurfaceMuted,
                modifier = Modifier.width(30.dp).padding(top = 12.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = word.category.uppercase(),
                                style = YatraEyebrowStyle,
                                color = YatraColors.onSurfaceMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            YatraStamp(
                                text = "L${word.level}",
                                containerColor = YatraColors.mutedSurface,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                borderColor = YatraColors.hairlineBorder
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = word.word,
                            fontFamily = EditorialSerif,
                            fontSize = 25.sp,
                            lineHeight = 29.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    SpeakerIconButton(onClick = onSpeak, contentDescription = "Speak ${word.word}")
                    IconButton(onClick = onToggleFav, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = if (isFavourite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Save to favourites",
                            tint = if (isFavourite) MaterialTheme.colorScheme.secondary else YatraColors.onSurfaceMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GujaratiText(
                        text = word.gujarati,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(8.dp))
                    GujaratiText(
                        text = "· ${word.pronunciation}",
                        fontSize = 12.5.sp,
                        color = YatraColors.onSurfaceMuted,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)
                ) {
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(1.dp))
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f))
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(YatraRadius.xs))
                            .clickable(onClick = onSpeakExample)
                            .padding(vertical = 2.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "“${word.exampleEn}”",
                            fontFamily = ReadingSerif,
                            fontStyle = FontStyle.Italic,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(1.dp))
                        GujaratiText(word.exampleGu, fontSize = 12.5.sp)
                    }
                }
                if (saved != null && saved.masteryLevel > 0) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AnimatedProgressBar(
                            progress = (saved.masteryLevel / 5f).coerceIn(0f, 1f),
                            modifier = Modifier.weight(1f),
                            height = 3.dp,
                            color = YatraColors.learningProgress,
                            trackColor = YatraColors.learningTrack
                        )
                        Text(
                            text = "${saved.masteryLevel}/5",
                            style = TabularMetricStyle,
                            fontSize = 10.5.sp,
                            color = YatraColors.learningProgress
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = YatraColors.hairlineBorder)
    }
}
