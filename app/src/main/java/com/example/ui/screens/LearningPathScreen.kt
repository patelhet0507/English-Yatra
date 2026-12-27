package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TealPrimaryDark
import com.example.ui.theme.XpGold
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
    val maxLevelIndex = remember(levels) { levels.maxOfOrNull { it.index } ?: 5 }
    var selectedLevel by remember {
        mutableIntStateOf(profile.currentLevel.toInt().coerceIn(0, maxLevelIndex))
    }
    var previousLevelCount by remember { mutableIntStateOf(levels.size) }
    LaunchedEffect(levels.size) {
        if (levels.size > previousLevelCount) {
            selectedLevel = levels.maxOfOrNull { it.index } ?: selectedLevel
        }
        previousLevelCount = levels.size
    }
    val levelInfo = remember(levels, selectedLevel) {
        levels.firstOrNull { it.index == selectedLevel } ?: levels.last()
    }
    val levelColor = Color(levelInfo.colorHex)
    val lessons = remember(allLessons, levelInfo.index) {
        allLessons.filter { it.levelIndex == levelInfo.index }.sortedBy { it.orderInLevel }
    }
    val progressMap = remember(lessonProgress) { lessonProgress.associateBy { it.lessonId } }
    val completedCount = lessons.count { progressMap[it.id]?.completed == true }
    val completionRatio = if (lessons.isEmpty()) 0f else completedCount.toFloat() / lessons.size.toFloat()
    val activeOverrides = remember(overrides, levelInfo.index) {
        overrides.filter { it.active && it.levelIndex.toInt() == levelInfo.index }
    }

    YatraAtmosphericBackground {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = YatraLayout.maxContentWidth),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Editorial Masthead
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "SYLLABUS",
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 1.4.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Learning Path",
                            fontFamily = EditorialSerif,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        GujaratiText(
                            "યાત્રા નકશો — લેવલ 0 થી $maxLevelIndex+ સુધી",
                            fontSize = 13.sp
                        )
                    }
                }

                // Level Selector Tabs
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(levels, key = { _, lvl -> lvl.index }) { _, lvl ->
                            val selected = levelInfo.index == lvl.index
                            FilterChip(
                                selected = selected,
                                onClick = { selectedLevel = lvl.index },
                                shape = RoundedCornerShape(YatraRadius.chip),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = YatraColors.hairlineBorder,
                                    selectedBorderColor = TealPrimaryDark
                                ),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TealPrimaryDark,
                                    selectedLabelColor = Color.White,
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                label = {
                                    Text(
                                        "${lvl.code} · ${lvl.titleGu}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                    )
                                }
                            )
                        }
                        if (maxLevelIndex < 100) {
                            item(key = "generate_next_level_chip") {
                                FilterChip(
                                    selected = false,
                                    onClick = { if (!isGeneratingLevel) onGenerateNextLevel() },
                                    enabled = !isGeneratingLevel,
                                    shape = RoundedCornerShape(YatraRadius.chip),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = !isGeneratingLevel,
                                        selected = false,
                                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                                    ),
                                    leadingIcon = {
                                        if (isGeneratingLevel) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(15.dp),
                                                strokeWidth = 2.dp
                                            )
                                        } else {
                                            Icon(
                                                Icons.Outlined.AutoAwesome,
                                                contentDescription = "Generate next level",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    },
                                    label = {
                                        Text(
                                            if (isGeneratingLevel) "Creating..." else "+ Level ${maxLevelIndex + 1}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    },
                                    modifier = Modifier.testTag("generate_next_level_chip")
                                )
                            }
                        }
                    }
                }

                // Flat Editorial Level Header Sheet (Zero Blobs, Zero Gradients)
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
                                    .padding(18.dp),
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
                                        color = levelColor,
                                        letterSpacing = 1.0.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "$completedCount / ${lessons.size} done",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Text(
                                    text = levelInfo.title,
                                    fontFamily = EditorialSerif,
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                GujaratiText(levelInfo.subtitleGu, fontSize = 13.sp)
                                Spacer(Modifier.height(6.dp))
                                AnimatedProgressBar(
                                    progress = completionRatio,
                                    color = levelColor,
                                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth(),
                                    height = 4.dp
                                )
                                Text(
                                    text = "Gujarati scaffolding: ${levelInfo.gujaratiSupportPercent}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Admin Announcements
                if (activeOverrides.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            activeOverrides.forEach { ov ->
                                Surface(
                                    shape = RoundedCornerShape(YatraRadius.card),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    border = BorderStroke(YatraStroke.hairline, SaffronSecondary.copy(alpha = 0.35f)),
                                    shadowElevation = 0.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Outlined.Campaign,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                "${ov.title} (${ov.gujaratiTitle})",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            GujaratiText(
                                                ov.gujaratiBody,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Quiet Waypoint Timeline Rows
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
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Waypoint Axis Column
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(34.dp)
                                .fillMaxHeight()
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(1.5.dp)
                                    .height(14.dp)
                                    .background(
                                        when {
                                            idx == 0 -> Color.Transparent
                                            prevDone -> SuccessGreen.copy(alpha = 0.55f)
                                            else -> YatraColors.hairlineBorder
                                        }
                                    )
                            )
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isCompleted -> SuccessGreen
                                            isCurrentNext -> TealPrimaryDark
                                            else -> MaterialTheme.colorScheme.surface
                                        }
                                    )
                                    .border(
                                        width = if (isCompleted || isCurrentNext) 0.dp else 1.dp,
                                        color = YatraColors.hairlineBorder,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    isCompleted -> Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = "Completed",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    isCurrentNext -> Icon(
                                        Icons.Rounded.PlayArrow,
                                        contentDescription = "Current lesson",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    else -> Icon(
                                        Icons.Rounded.Lock,
                                        contentDescription = "Locked",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .width(1.5.dp)
                                    .weight(1f)
                                    .background(
                                        when {
                                            idx == lessons.lastIndex -> Color.Transparent
                                            isCompleted -> SuccessGreen.copy(alpha = 0.55f)
                                            else -> YatraColors.hairlineBorder
                                        }
                                    )
                            )
                        }

                        // Lesson Specimen Row
                        val nodeInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = { onStartLesson(lesson) },
                            enabled = isUnlocked,
                            interactionSource = nodeInteraction,
                            shape = RoundedCornerShape(YatraRadius.card),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 0.dp,
                            border = BorderStroke(
                                width = if (isCurrentNext) YatraStroke.emphasis else YatraStroke.hairline,
                                color = when {
                                    isCurrentNext -> TealPrimaryDark
                                    isCompleted -> SuccessGreen.copy(alpha = 0.45f)
                                    else -> YatraColors.hairlineBorder
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .tactilePressScale(nodeInteraction, pressedScale = 0.985f, enabled = isUnlocked)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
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
                                        color = if (isCurrentNext) TealPrimaryDark else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (isCurrentNext) {
                                        Text(
                                            "UP NEXT",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SaffronSecondary,
                                            fontWeight = FontWeight.SemiBold,
                                            letterSpacing = 0.8.sp,
                                            fontSize = 10.sp
                                        )
                                    } else {
                                        Text(
                                            "${idx + 1}".padStart(2, '0'),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(
                                    lesson.title,
                                    fontFamily = EditorialSerif,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isUnlocked || isCompleted) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                GujaratiText(lesson.titleGu, fontSize = 12.sp)
                                Spacer(Modifier.height(4.dp))
                                if (isCompleted) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = XpGold,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            "${prog.score}% · Completed",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SuccessGreen,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                } else {
                                    Text(
                                        "+${lesson.xpReward} XP · ${lesson.questions.size} exercises",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Level Final Exam Sheet
                item {
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(YatraRadius.card),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(YatraStroke.hairline, SaffronSecondary.copy(alpha = 0.4f)),
                        shadowElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Outlined.EmojiEvents,
                                contentDescription = null,
                                tint = SaffronSecondary,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                "Level $selectedLevel Final Exam",
                                fontFamily = EditorialSerif,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            GujaratiText(
                                "70% ગુણ મેળવીને આગળનું લેવલ અનલોક કરો",
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                textAlign = TextAlign.Center,
                                fontSize = 13.sp
                            )
                            Spacer(Modifier.height(4.dp))
                            YatraAccentButton(
                                text = "Take Level Assessment",
                                onClick = { onOpenAssessment(levelInfo.index) },
                                height = YatraLayout.buttonHeightCompact
                            )
                        }
                    }
                }

                // Generate Next Level Sheet
                if (maxLevelIndex < 100) {
                    item {
                        val nextLvl = maxLevelIndex + 1
                        Surface(
                            shape = RoundedCornerShape(YatraRadius.card),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                            shadowElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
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
                                    Icon(
                                        Icons.Outlined.AutoAwesome,
                                        contentDescription = "Create advancing level",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Text(
                                    text = "Unlock Level $nextLvl",
                                    fontFamily = EditorialSerif,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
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
                                    modifier = Modifier.testTag("create_next_level_button")
                                )
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}
