package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.model.CourseLevel
import com.example.data.model.CurriculumOverride
import com.example.data.model.Lesson
import com.example.data.model.LessonProgress
import com.example.data.model.UserProfile
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.GujaratiText
import com.example.ui.components.YatraAccentButton
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraBannerTone
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraNoticeBanner
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraRouteRule
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.TabularMetricStyle
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke

@Composable
fun LearningPathScreen(
    profile: UserProfile,
    lessonProgress: List<LessonProgress>,
    overrides: List<CurriculumOverride>,
    levels: List<CourseLevel> = CurriculumCatalog.levels,
    allLessons: List<Lesson> = CurriculumCatalog.allLessons,
    isGeneratingLevel: Boolean = false,
    onGenerateNextLevel: () -> Unit = {},
    onStartLesson: (Lesson) -> Unit,
    onOpenAssessment: (Int) -> Unit
) {
    val maxLevelIndex = remember(levels) { levels.maxOfOrNull { it.index } ?: 9 }
    var selectedLevel by remember {
        mutableIntStateOf(profile.currentLevel.toInt().coerceIn(0, maxLevelIndex))
    }
    var previousLevelCount by remember { mutableIntStateOf(levels.size) }
    var previousCurrentLevel by remember { mutableIntStateOf(profile.currentLevel.toInt()) }
    LaunchedEffect(levels.size) {
        if (levels.size > previousLevelCount) {
            selectedLevel = levels.maxOfOrNull { it.index } ?: selectedLevel
        }
        previousLevelCount = levels.size
    }
    LaunchedEffect(profile.currentLevel) {
        val current = profile.currentLevel.toInt()
        if (current > previousCurrentLevel) {
            selectedLevel = current.coerceIn(0, maxLevelIndex)
        }
        previousCurrentLevel = current
    }
    val levelInfo = remember(levels, selectedLevel) {
        levels.firstOrNull { it.index == selectedLevel }
            ?: levels.lastOrNull()
            ?: CurriculumCatalog.levels.first()
    }
    val levelColor = Color(levelInfo.colorHex)
    val lessons = remember(allLessons, levelInfo.index) {
        allLessons.filter { it.levelIndex == levelInfo.index }.sortedBy { it.orderInLevel }
    }
    val progressMap = remember(lessonProgress) { lessonProgress.associateBy { it.lessonId } }
    val completedCount = lessons.count { progressMap[it.id]?.completed == true }
    val completionRatio = if (lessons.isEmpty()) 0f else completedCount.toFloat() / lessons.size.toFloat()
    val overallCompleted = remember(allLessons, progressMap) { allLessons.count { progressMap[it.id]?.completed == true } }
    val activeOverrides = remember(overrides, levelInfo.index) {
        overrides.filter { it.active && it.levelIndex.toInt() == levelInfo.index }
    }

    YatraAtmosphericBackground {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = YatraLayout.maxContentWidth),
                contentPadding = PaddingValues(horizontal = YatraLayout.screenHorizontal, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // ── Masthead ────────────────────────────────────────────────────
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                YatraEyebrow("The route  ·  Syllabus")
                                Text(
                                    text = "Learning Path",
                                    fontFamily = EditorialSerif,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 34.sp,
                                    lineHeight = 38.sp,
                                    letterSpacing = (-0.4).sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                GujaratiText(
                                    "યાત્રા નકશો — લેવલ 0 થી $maxLevelIndex+ સુધી",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(1.dp),
                                modifier = Modifier.padding(top = 4.dp, start = 12.dp)
                            ) {
                                Text(
                                    text = "$overallCompleted",
                                    fontFamily = EditorialSerif,
                                    fontSize = 28.sp,
                                    lineHeight = 30.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "OF ${allLessons.size} LESSONS",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    letterSpacing = 0.9.sp,
                                    color = YatraColors.onSurfaceMuted
                                )
                            }
                        }
                        YatraRouteRule(modifier = Modifier.padding(top = 6.dp))
                    }
                }

                // ── Level selector (route stops) ────────────────────────────────
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(end = 4.dp)
                    ) {
                        itemsIndexed(levels, key = { _, lvl -> lvl.index }) { _, lvl ->
                            LevelStopTab(
                                code = lvl.code,
                                titleGu = lvl.titleGu,
                                selected = levelInfo.index == lvl.index,
                                isCurrent = lvl.index == profile.currentLevel.toInt(),
                                onClick = { selectedLevel = lvl.index }
                            )
                        }
                        if (maxLevelIndex < 100) {
                            item(key = "generate_next_level_chip") {
                                val genInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    onClick = { if (!isGeneratingLevel) onGenerateNextLevel() },
                                    enabled = !isGeneratingLevel,
                                    interactionSource = genInteraction,
                                    shape = RoundedCornerShape(YatraRadius.chip),
                                    color = Color.Transparent,
                                    border = BorderStroke(
                                        YatraStroke.hairline,
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("generate_next_level_chip")
                                        .tactilePressScale(genInteraction, pressedScale = 0.96f, enabled = !isGeneratingLevel)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (isGeneratingLevel) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(15.dp),
                                                strokeWidth = 2.dp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        } else {
                                            Icon(
                                                Icons.Outlined.AutoAwesome,
                                                contentDescription = "Generate next level",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text(
                                            if (isGeneratingLevel) "Creating..." else "+ Level ${maxLevelIndex + 1}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Chapter sheet ───────────────────────────────────────────────
                item {
                    Surface(
                        shape = RoundedCornerShape(YatraRadius.card),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                        shadowElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .fillMaxHeight()
                                    .background(levelColor)
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 18.dp, vertical = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "LEVEL ${levelInfo.index}  ·  ${levelInfo.code}",
                                        style = MaterialTheme.typography.labelSmall,
                                        letterSpacing = 1.1.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "$completedCount / ${lessons.size} done",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = levelInfo.title,
                                    fontFamily = EditorialSerif,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 26.sp,
                                    lineHeight = 30.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                GujaratiText(
                                    levelInfo.subtitleGu,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(4.dp))
                                AnimatedProgressBar(
                                    progress = completionRatio,
                                    color = YatraColors.learningProgress,
                                    trackColor = YatraColors.learningTrack,
                                    modifier = Modifier.fillMaxWidth(),
                                    height = 5.dp
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Gujarati scaffolding: ${levelInfo.gujaratiSupportPercent}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${(completionRatio * 100).toInt()}%",
                                        style = TabularMetricStyle,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                // ── Admin announcements ─────────────────────────────────────────
                if (activeOverrides.isNotEmpty()) {
                    items(activeOverrides, key = { it.id }) { ov ->
                        YatraNoticeBanner(
                            eyebrow = "Announcement",
                            title = "${ov.title}  ·  ${ov.gujaratiTitle}",
                            message = ov.gujaratiBody,
                            icon = Icons.Outlined.Campaign,
                            tone = YatraBannerTone.WARM
                        )
                    }
                }

                // ── Section label ───────────────────────────────────────────────
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        YatraEyebrow("Waypoints", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "${lessons.size} lessons",
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 0.8.sp,
                            color = YatraColors.onSurfaceMuted
                        )
                    }
                }

                // ── Waypoint timeline ───────────────────────────────────────────
                itemsIndexed(lessons, key = { _, l -> l.id }) { idx, lesson ->
                    val prog = progressMap[lesson.id]
                    val isCompleted = prog?.completed == true
                    val prevDone = idx == 0 || progressMap[lessons[idx - 1].id]?.completed == true
                    val isUnlocked = isCompleted || prevDone || idx == 0
                    val isCurrentNext = isUnlocked && !isCompleted

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Waypoint axis
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(38.dp)
                                .fillMaxHeight()
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(2.5.dp)
                                    .height(14.dp)
                                    .background(
                                        when {
                                            idx == 0 -> Color.Transparent
                                            prevDone -> YatraColors.success.copy(alpha = 0.50f)
                                            else -> YatraColors.hairlineBorder
                                        }
                                    )
                            )
                            // Current-node pulse: gentle scale breath, only while
                            // this lesson is the active next step (reduced-motion safe).
                            val nodeReducedMotion = rememberPrefersReducedMotion()
                            val nodePulse = remember(lesson.id) { Animatable(1f) }
                            LaunchedEffect(isCurrentNext, nodeReducedMotion) {
                                if (isCurrentNext && !nodeReducedMotion) {
                                    while (true) {
                                        nodePulse.animateTo(1.14f, tween(650, easing = FastOutSlowInEasing))
                                        nodePulse.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
                                    }
                                } else {
                                    nodePulse.snapTo(1f)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .graphicsLayer {
                                        scaleX = nodePulse.value
                                        scaleY = nodePulse.value
                                    }
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isCompleted -> YatraColors.success
                                            isCurrentNext -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.surface
                                        }
                                    )
                                    .border(
                                        width = when {
                                            isCurrentNext -> 2.dp
                                            isCompleted -> 0.dp
                                            else -> 1.dp
                                        },
                                        color = if (isCurrentNext) MaterialTheme.colorScheme.primary else YatraColors.hairlineBorder,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    isCompleted -> Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = "Completed",
                                        tint = YatraColors.onSuccess,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    isCurrentNext -> Icon(
                                        Icons.Rounded.PlayArrow,
                                        contentDescription = "Current lesson",
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    else -> Icon(
                                        Icons.Rounded.Lock,
                                        contentDescription = "Locked",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .width(2.5.dp)
                                    .weight(1f)
                                    .background(
                                        when {
                                            idx == lessons.lastIndex -> Color.Transparent
                                            isCompleted -> YatraColors.success.copy(alpha = 0.50f)
                                            else -> YatraColors.hairlineBorder
                                        }
                                    )
                            )
                        }

                        // Lesson ledger row
                        val nodeInteraction = remember(lesson.id) { MutableInteractionSource() }
                        Surface(
                            onClick = { onStartLesson(lesson) },
                            enabled = isUnlocked,
                            interactionSource = nodeInteraction,
                            shape = RoundedCornerShape(YatraRadius.card),
                            color = when {
                                isCurrentNext -> YatraColors.sageWash
                                isCompleted -> MaterialTheme.colorScheme.surface
                                else -> Color.Transparent
                            },
                            shadowElevation = 0.dp,
                            border = when {
                                isCurrentNext -> BorderStroke(YatraStroke.emphasis, MaterialTheme.colorScheme.primary)
                                isCompleted -> BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder)
                                else -> BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder.copy(alpha = 0.55f))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .padding(bottom = 2.dp)
                                .tactilePressScale(nodeInteraction, pressedScale = 0.985f, enabled = isUnlocked)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 15.dp, vertical = 13.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        lesson.chapterTitleGu,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isCurrentNext) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isCurrentNext) {
                                        Text(
                                            "UP NEXT",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                            fontWeight = FontWeight.SemiBold,
                                            letterSpacing = 0.8.sp,
                                            fontSize = 9.5.sp
                                        )
                                    } else {
                                        Text(
                                            "${idx + 1}".padStart(2, '0'),
                                            fontFamily = EditorialSerif,
                                            fontSize = 15.sp,
                                            color = YatraColors.onSurfaceMuted
                                        )
                                    }
                                }
                                Text(
                                    lesson.title,
                                    fontFamily = EditorialSerif,
                                    fontSize = 20.sp,
                                    lineHeight = 24.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = if (isUnlocked) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                GujaratiText(
                                    lesson.titleGu,
                                    fontSize = 12.sp,
                                    color = if (isUnlocked) MaterialTheme.colorScheme.onSurfaceVariant
                                    else YatraColors.onSurfaceMuted
                                )
                                Spacer(Modifier.height(3.dp))
                                when {
                                    isCompleted -> Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = YatraColors.gold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            "${prog?.score ?: 0}%  ·  Completed",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = YatraColors.success,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(Modifier.weight(1f))
                                        Text(
                                            "Review",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    isCurrentNext -> Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            "+${lesson.xpReward} XP  ·  ${lesson.questions.size} exercises",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                "Begin",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Icon(
                                                Icons.AutoMirrored.Rounded.ArrowForward,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                    isUnlocked -> Text(
                                        "+${lesson.xpReward} XP  ·  ${lesson.questions.size} exercises",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    else -> Text(
                                        "Complete the previous lesson to unlock",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = YatraColors.onSurfaceMuted
                                    )
                                }
                            }
                        }
                    }
                }

                // ── Level Final Exam ("promotion" cover) ────────────────────────
                item {
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(YatraRadius.hero),
                        color = YatraColors.heroSurface,
                        border = BorderStroke(YatraStroke.hairline, YatraColors.onHeroSurface.copy(alpha = 0.10f)),
                        shadowElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "LEVEL EXAMINATION",
                                    style = MaterialTheme.typography.labelSmall,
                                    letterSpacing = 1.4.sp,
                                    color = YatraColors.heroAccent
                                )
                                Icon(
                                    Icons.Outlined.EmojiEvents,
                                    contentDescription = null,
                                    tint = YatraColors.heroAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = "Level $selectedLevel Final Exam",
                                fontFamily = EditorialSerif,
                                fontWeight = FontWeight.Normal,
                                fontSize = 27.sp,
                                lineHeight = 31.sp,
                                color = YatraColors.onHeroSurface
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(YatraColors.heroAccent)
                                )
                                Text(
                                    text = "Score 70% or higher to unlock Level ${selectedLevel + 1}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = YatraColors.onHeroSurfaceMuted
                                )
                            }
                            GujaratiText(
                                "70% ગુણ મેળવીને આગળનું લેવલ અનલોક કરો",
                                color = YatraColors.onHeroSurfaceMuted,
                                fontSize = 13.sp
                            )
                            Spacer(Modifier.height(6.dp))
                            YatraAccentButton(
                                text = "Take Level Assessment",
                                onClick = { onOpenAssessment(levelInfo.index) },
                                height = YatraLayout.buttonHeightCompact,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // ── Generate next level ─────────────────────────────────────────
                if (maxLevelIndex < 100) {
                    item {
                        val nextLvl = maxLevelIndex + 1
                        Surface(
                            shape = RoundedCornerShape(YatraRadius.card),
                            color = YatraColors.mutedSurface,
                            border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                            shadowElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (isGeneratingLevel) {
                                    CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.primary,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(24.dp)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(YatraRadius.chip))
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Outlined.AutoAwesome,
                                            contentDescription = "Create advancing level",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "Unlock Level $nextLvl",
                                    fontFamily = EditorialSerif,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 22.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                GujaratiText(
                                    text = "તમારી પ્રગતિ મુજબ નવું અને વધુ અદ્યતન લેવલ આપમેળે બનશે",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    fontSize = 13.sp
                                )
                                Spacer(Modifier.height(4.dp))
                                YatraPrimaryButton(
                                    text = "Create Level $nextLvl",
                                    loading = isGeneratingLevel,
                                    loadingText = "Creating Level $nextLvl...",
                                    onClick = onGenerateNextLevel,
                                    height = YatraLayout.buttonHeightCompact,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("create_next_level_button")
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelStopTab(
    code: String,
    titleGu: String,
    selected: Boolean,
    isCurrent: Boolean,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(YatraRadius.chip),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            YatraStroke.hairline,
            if (selected) Color.Transparent else YatraColors.hairlineBorder
        ),
        shadowElevation = 0.dp,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .tactilePressScale(interaction, pressedScale = 0.96f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(
                text = code,
                fontFamily = EditorialSerif,
                fontSize = 17.sp,
                lineHeight = 19.sp,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
            )
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                Text(
                    text = titleGu,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isCurrent) {
                    Text(
                        text = "CURRENT STOP",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 8.sp,
                        letterSpacing = 0.8.sp,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.72f)
                        else MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}
