package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.rememberTtsManager
import com.example.data.curriculum.BilingualStory
import com.example.data.curriculum.StoriesAndClinicData
import com.example.data.curriculum.StoryGlossWord
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.GujaratiText
import com.example.ui.components.ImmersiveAudioWaveform
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpeakerIconButton
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraCircularIconButton
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraFilterChip
import com.example.ui.components.YatraMotion
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraRouteRule
import com.example.ui.components.YatraStamp
import com.example.ui.components.YatraSuccessButton
import com.example.ui.components.YatraTopBar
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.ReadingSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraSpacing
import com.example.ui.theme.YatraStroke

/**
 * "Story Almanac" — a bilingual library of short stories with editorial chapter
 * covers and a calm, open-paper reading mode.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoriesScreen(
    onAwardStoryXp: (String) -> Unit,
    onBack: () -> Unit
) {
    var selectedStory by remember { mutableStateOf<BilingualStory?>(null) }
    val finishedStoryIds = remember { mutableStateMapOf<String, Boolean>() }
    val reducedMotion = rememberPrefersReducedMotion()

    BackHandler {
        if (selectedStory != null) selectedStory = null else onBack()
    }

    YatraAtmosphericBackground {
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
            modifier = Modifier.fillMaxSize()
        ) { story ->
            if (story == null) {
                StoryLibrary(
                    finishedStoryIds = finishedStoryIds,
                    onOpenStory = { selectedStory = it },
                    onBack = onBack
                )
            } else {
                StoryReader(
                    story = story,
                    chapterIndex = StoriesAndClinicData.stories.indexOfFirst { it.id == story.id },
                    onBack = { selectedStory = null },
                    onCompleted = { finishedStoryIds[story.id] = true },
                    onAwardStoryXp = onAwardStoryXp
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// LIBRARY — table of contents with editorial chapter covers
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun StoryLibrary(
    finishedStoryIds: Map<String, Boolean>,
    onOpenStory: (BilingualStory) -> Unit,
    onBack: () -> Unit
) {
    val stories = StoriesAndClinicData.stories
    val totalMinutes = stories.sumOf { it.readTimeMin }

    Column(modifier = Modifier.fillMaxSize()) {
        YatraTopBar(
            title = "Bilingual Stories",
            subtitleGu = "ટૂંકી અંગ્રેજી-ગુજરાતી વાર્તાઓ અને ઓડિયો",
            onBack = onBack,
            backTestTag = "stories_back_button",
            leadingIcon = Icons.Rounded.AutoStories
        )
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            val useTwoCol = maxWidth >= 680.dp
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = if (useTwoCol) YatraLayout.maxWideWidth else YatraLayout.maxContentWidth),
                contentPadding = PaddingValues(
                    horizontal = YatraLayout.screenHorizontal,
                    vertical = YatraSpacing.lg
                )
            ) {
                item(key = "library_masthead") {
                    Column(
                        modifier = Modifier.padding(bottom = YatraSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(YatraSpacing.xs)
                    ) {
                        YatraEyebrow("The Story Almanac")
                        Text(
                            text = "Short bilingual tales for slow, clear reading.",
                            fontFamily = EditorialSerif,
                            fontSize = 28.sp,
                            lineHeight = 32.sp,
                            letterSpacing = (-0.3).sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        GujaratiText(
                            text = "શાંતિથી વાંચો, સાંભળો અને નવા શબ્દો શીખો.",
                            fontSize = 13.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(YatraSpacing.xxs))
                        YatraRouteRule()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = YatraSpacing.xxs),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "CONTENTS",
                                style = MaterialTheme.typography.labelSmall,
                                letterSpacing = 1.4.sp,
                                color = YatraColors.onSurfaceMuted
                            )
                            Text(
                                text = "${stories.size} CHAPTERS · $totalMinutes MIN READ",
                                style = MaterialTheme.typography.labelSmall,
                                letterSpacing = 1.sp,
                                color = YatraColors.onSurfaceMuted
                            )
                        }
                    }
                }

                if (useTwoCol) {
                    itemsIndexed(
                        items = stories.chunked(2),
                        key = { _, row -> row.joinToString("_") { it.id } }
                    ) { rowIndex, rowItems ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = YatraSpacing.sm),
                            horizontalArrangement = Arrangement.spacedBy(YatraSpacing.sm)
                        ) {
                            rowItems.forEachIndexed { colIndex, item ->
                                StoryChapterCover(
                                    item = item,
                                    chapterNumber = rowIndex * 2 + colIndex + 1,
                                    finished = finishedStoryIds[item.id] == true,
                                    onOpen = { onOpenStory(item) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                } else {
                    itemsIndexed(items = stories, key = { _, item -> item.id }) { index, item ->
                        Column(modifier = Modifier.fillMaxWidth()) {
                            StoryChapterRow(
                                item = item,
                                chapterNumber = index + 1,
                                finished = finishedStoryIds[item.id] == true,
                                onOpen = { onOpenStory(item) }
                            )
                            if (index < stories.lastIndex) {
                                HorizontalDivider(color = YatraColors.hairlineBorder)
                            }
                        }
                    }
                }

                item(key = "library_colophon") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = YatraSpacing.sm),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "TAP A CHAPTER TO OPEN THE READER",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.5.sp,
                            letterSpacing = 1.1.sp,
                            color = YatraColors.onSurfaceMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun chapterTones(index: Int): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    return when (index % 3) {
        0 -> YatraColors.sageWash to scheme.primary
        1 -> YatraColors.clayWash to scheme.secondary
        else -> YatraColors.tealWash to scheme.tertiary
    }
}

/** Phone library entry: an open table-of-contents row with a tonal chapter plate. */
@Composable
private fun StoryChapterRow(
    item: BilingualStory,
    chapterNumber: Int,
    finished: Boolean,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (wash, accent) = chapterTones(chapterNumber - 1)
    val chapterCode = chapterNumber.toString().padStart(2, '0')
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("story_card_${item.id}")
            .clickable(onClick = onOpen)
            .heightIn(min = 96.dp)
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(YatraRadius.chip),
            color = wash,
            border = BorderStroke(YatraStroke.hairline, accent.copy(alpha = 0.24f)),
            shadowElevation = 0.dp
        ) {
            Column(
                modifier = Modifier.size(width = 60.dp, height = 84.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = chapterCode,
                    fontFamily = EditorialSerif,
                    fontSize = 19.sp,
                    lineHeight = 20.sp,
                    color = accent
                )
                Spacer(Modifier.height(4.dp))
                Text(text = item.emoji, fontSize = 24.sp, lineHeight = 28.sp)
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            YatraStamp(
                text = item.levelLabel,
                containerColor = wash,
                contentColor = accent,
                borderColor = accent.copy(alpha = 0.22f)
            )
            Text(
                text = item.title,
                fontFamily = EditorialSerif,
                fontSize = 23.sp,
                lineHeight = 27.sp,
                letterSpacing = (-0.2).sp,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            GujaratiText(
                text = item.titleGu,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Row(
                modifier = Modifier.padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "${item.readTimeMin} MIN READ",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.sp,
                    color = YatraColors.onSurfaceMuted
                )
                if (finished) {
                    Box(
                        modifier = Modifier
                            .size(3.dp)
                            .clip(RoundedCornerShape(50))
                            .background(YatraColors.borderStrong)
                    )
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Story finished",
                        tint = YatraColors.success,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "FINISHED",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.sp,
                        color = YatraColors.success
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(YatraRadius.chip))
                .background(wash),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/** Tablet library entry: a bound chapter cover with tonal title band. */
@Composable
private fun StoryChapterCover(
    item: BilingualStory,
    chapterNumber: Int,
    finished: Boolean,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (wash, accent) = chapterTones(chapterNumber - 1)
    val chapterCode = chapterNumber.toString().padStart(2, '0')
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onOpen,
        interactionSource = interaction,
        shape = RoundedCornerShape(YatraRadius.card),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
        shadowElevation = 0.dp,
        modifier = modifier
            .testTag("story_card_${item.id}")
            .tactilePressScale(interaction, pressedScale = 0.985f)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(wash)
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "CHAPTER $chapterCode",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.4.sp,
                        color = accent
                    )
                    if (finished) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Story finished",
                                tint = YatraColors.success,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "FINISHED",
                                style = MaterialTheme.typography.labelSmall,
                                letterSpacing = 1.sp,
                                color = YatraColors.success
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = item.emoji, fontSize = 34.sp, lineHeight = 38.sp)
                    YatraStamp(
                        text = item.levelLabel,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = accent,
                        borderColor = accent.copy(alpha = 0.24f)
                    )
                }
            }
            HorizontalDivider(color = YatraColors.hairlineBorder)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = item.title,
                    fontFamily = EditorialSerif,
                    fontSize = 24.sp,
                    lineHeight = 28.sp,
                    letterSpacing = (-0.2).sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                GujaratiText(
                    text = item.titleGu,
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${item.readTimeMin} MIN READ",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.sp,
                        color = YatraColors.onSurfaceMuted
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Read",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = accent
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// READER — calm reading mode
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StoryReader(
    story: BilingualStory,
    chapterIndex: Int,
    onBack: () -> Unit,
    onCompleted: () -> Unit,
    onAwardStoryXp: (String) -> Unit
) {
    val tts = rememberTtsManager()
    var showGujarati by remember { mutableStateOf(true) }
    var slowSpeed by remember { mutableStateOf(false) }
    var activeWord by remember { mutableStateOf<StoryGlossWord?>(null) }
    val answers = remember(story.id) { mutableStateMapOf<String, String>() }
    var completed by remember(story.id) { mutableStateOf(false) }
    var isPlayingStory by remember(story.id) { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    DisposableEffect(story.id) {
        onDispose {
            tts.stop()
            isPlayingStory = false
        }
    }

    val safeChapterIndex = if (chapterIndex >= 0) chapterIndex else 0
    val chapterCode = (safeChapterIndex + 1).toString().padStart(2, '0')
    val (washColor, accentColor) = chapterTones(safeChapterIndex)
    val scrollProgress = if (scrollState.maxValue > 0) {
        (scrollState.value.toFloat() / scrollState.maxValue.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val answeredCount = story.quiz.count { answers[it.id] != null }

    Column(modifier = Modifier.fillMaxSize()) {
        // Editorial reader header: back, chapter eyebrow, title, reading progress
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                YatraCircularIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    onClick = {
                        tts.stop()
                        onBack()
                    },
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.testTag("story_reader_back_button")
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    YatraEyebrow("Chapter $chapterCode")
                    Text(
                        text = story.title,
                        fontFamily = EditorialSerif,
                        fontSize = 20.sp,
                        lineHeight = 24.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                YatraStamp(
                    text = story.levelLabel,
                    containerColor = washColor,
                    contentColor = accentColor,
                    borderColor = accentColor.copy(alpha = 0.22f)
                )
            }
            AnimatedProgressBar(
                progress = scrollProgress,
                modifier = Modifier.fillMaxWidth(),
                height = 2.dp,
                color = MaterialTheme.colorScheme.secondary,
                trackColor = YatraColors.learningTrack
            )
            HorizontalDivider(color = YatraColors.hairlineBorder.copy(alpha = 0.8f))
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = YatraLayout.maxContentWidth)
                    .verticalScroll(scrollState)
                    .padding(horizontal = YatraLayout.screenHorizontal, vertical = YatraSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(YatraSpacing.lg)
            ) {
                // Chapter masthead
                Column(verticalArrangement = Arrangement.spacedBy(YatraSpacing.xs)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(YatraSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(YatraSpacing.xs)
                    ) {
                        YatraStamp(
                            text = "Chapter $chapterCode",
                            containerColor = washColor,
                            contentColor = accentColor,
                            borderColor = accentColor.copy(alpha = 0.24f)
                        )
                        YatraStamp(
                            text = story.levelLabel,
                            containerColor = YatraColors.sageWash,
                            contentColor = MaterialTheme.colorScheme.primary,
                            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                        )
                        YatraStamp(
                            text = "${story.readTimeMin} min read",
                            containerColor = YatraColors.mutedSurface,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            borderColor = YatraColors.hairlineBorder
                        )
                    }
                    Text(
                        text = story.title,
                        fontFamily = EditorialSerif,
                        fontSize = 34.sp,
                        lineHeight = 38.sp,
                        letterSpacing = (-0.4).sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    GujaratiText(
                        text = story.titleGu,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                YatraRouteRule()

                // Audio edition transport
                Surface(
                    shape = RoundedCornerShape(YatraRadius.card),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                    shadowElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(YatraSpacing.sm)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(YatraSpacing.sm)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                YatraEyebrow(
                                    text = "Audio edition",
                                    color = MaterialTheme.colorScheme.tertiary,
                                    markerColor = MaterialTheme.colorScheme.tertiary
                                )
                                Text(
                                    text = if (isPlayingStory) "Now reading aloud" else "Listen to the whole story",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            YatraPrimaryButton(
                                text = if (isPlayingStory) "Stop" else "Listen",
                                leadingIcon = if (isPlayingStory) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                onClick = {
                                    if (isPlayingStory) {
                                        tts.stop()
                                        isPlayingStory = false
                                    } else {
                                        tts.speak(story.paragraphsEn.joinToString(" "), slow = slowSpeed)
                                        isPlayingStory = true
                                    }
                                },
                                height = YatraLayout.buttonHeightCompact
                            )
                        }
                        AnimatedVisibility(visible = isPlayingStory) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(YatraRadius.chip))
                                    .background(YatraColors.sageWash)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (slowSpeed) "Reading slowly (0.75x)..." else "Reading aloud...",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                ImmersiveAudioWaveform(
                                    isActive = isPlayingStory,
                                    audioLevel = 0.35f,
                                    barCount = 9,
                                    activeColor = MaterialTheme.colorScheme.primary,
                                    maxHeight = 22.dp
                                )
                            }
                        }
                        HorizontalDivider(color = YatraColors.hairlineBorder)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(YatraSpacing.xs),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            YatraFilterChip(
                                text = if (slowSpeed) "0.75x Slow" else "1.0x Normal",
                                selected = slowSpeed,
                                onClick = { slowSpeed = !slowSpeed },
                                leadingIcon = Icons.Rounded.SlowMotionVideo,
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            YatraFilterChip(
                                text = if (showGujarati) "ગુજરાતી ON" else "English Only",
                                selected = showGujarati,
                                onClick = { showGujarati = !showGujarati },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }

                // Story prose — open paper, Lora with generous leading
                Column(modifier = Modifier.fillMaxWidth()) {
                    story.paragraphsEn.forEachIndexed { idx, paraEn ->
                        val paraGu = story.paragraphsGu.getOrNull(idx)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = paraEn,
                                fontFamily = ReadingSerif,
                                fontSize = 18.sp,
                                lineHeight = 30.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            AnimatedVisibility(visible = showGujarati && paraGu != null) {
                                if (paraGu != null) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(IntrinsicSize.Min),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(2.dp)
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(50))
                                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                                        )
                                        GujaratiText(
                                            text = paraGu,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "¶ ${(idx + 1).toString().padStart(2, '0')}",
                                    fontFamily = EditorialSerif,
                                    fontSize = 15.sp,
                                    color = YatraColors.onSurfaceMuted
                                )
                                SpeakerIconButton(
                                    onClick = { tts.speak(paraEn, slow = slowSpeed) },
                                    contentDescription = "Listen paragraph"
                                )
                            }
                        }
                        if (idx < story.paragraphsEn.lastIndex) {
                            HorizontalDivider(color = YatraColors.hairlineBorder.copy(alpha = 0.7f))
                        }
                    }
                }

                // Moral note on clay wash
                Surface(
                    shape = RoundedCornerShape(YatraRadius.card),
                    color = YatraColors.clayWash,
                    border = BorderStroke(YatraStroke.hairline, MaterialTheme.colorScheme.secondary.copy(alpha = 0.20f)),
                    shadowElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        YatraEyebrow("Moral of the story", color = MaterialTheme.colorScheme.secondary)
                        GujaratiText(
                            text = "બોધ (Moral): ${story.moralGu}",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                // Glossary
                Column(verticalArrangement = Arrangement.spacedBy(YatraSpacing.sm)) {
                    SectionHeader(
                        title = "Tap a Word to Learn",
                        subtitleGu = "શબ્દાર્થ — કોઈપણ શબ્દ પર ટેપ કરીને ઉચ્ચાર સાંભળો",
                        eyebrow = "Word glossary"
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(YatraSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(YatraSpacing.xs)
                    ) {
                        story.glossary.forEach { gw ->
                            YatraFilterChip(
                                text = gw.word,
                                selected = activeWord?.word == gw.word,
                                onClick = {
                                    activeWord = gw
                                    tts.speak(gw.word, slow = slowSpeed)
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    AnimatedVisibility(visible = activeWord != null) {
                        activeWord?.let { word ->
                            Surface(
                                shape = RoundedCornerShape(YatraRadius.card),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                border = BorderStroke(YatraStroke.hairline, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                                shadowElevation = 0.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(YatraSpacing.sm)
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = "${word.word}  →  ${word.gujarati}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        GujaratiText(
                                            text = "ઉચ્ચાર: ${word.pronunciation}",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
                                        )
                                    }
                                    SpeakerIconButton(
                                        onClick = { tts.speak(word.word, slow = slowSpeed) },
                                        contentDescription = "Listen to ${word.word}",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                // Quick comprehension quiz
                Column(verticalArrangement = Arrangement.spacedBy(YatraSpacing.xs)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            SectionHeader(
                                title = "Quick Comprehension Quiz",
                                subtitleGu = "ઝડપી સમજણ કસોટી",
                                eyebrow = "Comprehension check"
                            )
                        }
                        Spacer(Modifier.width(YatraSpacing.xs))
                        YatraStamp(
                            text = "$answeredCount / ${story.quiz.size} answered",
                            containerColor = YatraColors.mutedSurface,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            borderColor = YatraColors.hairlineBorder
                        )
                    }
                    story.quiz.forEachIndexed { qIndex, q ->
                        val chosen = answers[q.id]
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = YatraSpacing.sm),
                            verticalArrangement = Arrangement.spacedBy(YatraSpacing.xs)
                        ) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(YatraSpacing.xs)
                            ) {
                                Text(
                                    text = "Q${qIndex + 1}",
                                    fontFamily = EditorialSerif,
                                    fontSize = 22.sp,
                                    lineHeight = 24.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = q.prompt,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    GujaratiText(
                                        text = q.gujaratiPrompt,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            q.options.forEachIndexed { optIndex, opt ->
                                QuizOptionRow(
                                    letter = ('A' + optIndex).toString(),
                                    text = opt,
                                    isSelected = chosen == opt,
                                    isRight = opt == q.correctAnswer,
                                    onClick = { answers[q.id] = opt }
                                )
                            }
                            AnimatedVisibility(visible = chosen != null) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = YatraSpacing.xxs),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    YatraEyebrow("Explanation")
                                    GujaratiText(
                                        text = q.explanationGu,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        if (qIndex < story.quiz.lastIndex) {
                            YatraRouteRule(modifier = Modifier.padding(top = YatraSpacing.xs))
                        }
                    }
                }

                // Completion
                if (!completed) {
                    YatraSuccessButton(
                        text = "Finish Story (+25 XP & +5 Gems)",
                        leadingIcon = Icons.Rounded.CheckCircle,
                        onClick = {
                            completed = true
                            onAwardStoryXp(story.title)
                            onCompleted()
                        },
                        height = YatraLayout.buttonHeightPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("story_complete_button")
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(YatraRadius.card),
                        color = YatraColors.successContainer,
                        border = BorderStroke(YatraStroke.hairline, YatraColors.success.copy(alpha = 0.5f)),
                        shadowElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(YatraSpacing.sm)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = YatraColors.success,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Chapter complete",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = YatraColors.onSuccessContainer
                                )
                                GujaratiText(
                                    text = "શાબાશ! તમે વાર્તા પૂર્ણ કરી લીધી છે.",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = YatraColors.onSuccessContainer
                                )
                            }
                        }
                    }
                }

                // Colophon
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = YatraSpacing.xs),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    YatraRouteRule(modifier = Modifier.width(120.dp))
                    Text(
                        text = "END OF CHAPTER $chapterCode",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.5.sp,
                        letterSpacing = 1.2.sp,
                        color = YatraColors.onSurfaceMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizOptionRow(
    letter: String,
    text: String,
    isSelected: Boolean,
    isRight: Boolean,
    onClick: () -> Unit
) {
    val container by animateColorAsState(
        targetValue = when {
            isSelected && isRight -> YatraColors.successContainer
            isSelected && !isRight -> YatraColors.destructiveContainer
            else -> MaterialTheme.colorScheme.surface
        },
        label = "story_opt_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isSelected && isRight -> YatraColors.success
            isSelected && !isRight -> YatraColors.destructive
            else -> YatraColors.hairlineBorder
        },
        label = "story_opt_border"
    )
    val contentColor = when {
        isSelected && isRight -> YatraColors.onSuccessContainer
        isSelected && !isRight -> YatraColors.onDestructiveContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    val letterColor = when {
        isSelected && isRight -> YatraColors.success
        isSelected && !isRight -> YatraColors.destructive
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(YatraRadius.field),
        color = container,
        border = BorderStroke(if (isSelected) YatraStroke.selected else YatraStroke.hairline, borderColor),
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .tactilePressScale(interaction, pressedScale = 0.985f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(YatraRadius.xs))
                    .background(
                        if (isSelected) borderColor.copy(alpha = 0.16f) else YatraColors.mutedSurface
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = letter,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = letterColor
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor,
                modifier = Modifier.weight(1f)
            )
            if (isSelected) {
                Icon(
                    imageVector = if (isRight) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
                    contentDescription = if (isRight) "Correct answer" else "Incorrect answer",
                    tint = borderColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
