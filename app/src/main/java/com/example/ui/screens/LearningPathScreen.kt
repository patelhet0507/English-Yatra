package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.graphicsLayer
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.model.CourseLevel
import com.example.data.model.CurriculumOverride
import com.example.data.model.Lesson
import com.example.data.model.LessonProgress
import com.example.data.model.UserProfile
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.GujaratiText
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.XpGold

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

    val lineColor = MaterialTheme.colorScheme.outline
    val reducedMotion = rememberPrefersReducedMotion()
    val pulseTransition = rememberInfiniteTransition(label = "next_node_pulse")
    val nextHaloScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (reducedMotion) 1f else 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "next_node_scale"
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text(
                        "Learning Path",
                        fontFamily = FredokaDisplay,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    GujaratiText(
                        "યાત્રા નકશો — લેવલ 0 થી $maxLevelIndex+ સુધી આગળ વધો",
                        fontSize = 13.sp
                    )
                }
            }

            // Sleek Level Selector Pills
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(levels, key = { _, lvl -> lvl.index }) { _, lvl ->
                        val selected = levelInfo.index == lvl.index
                        FilterChip(
                            selected = selected,
                            onClick = { selectedLevel = lvl.index },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(lvl.colorHex),
                                selectedLabelColor = Color.White
                            ),
                            label = {
                                Text(
                                    "${lvl.code} • ${lvl.titleGu}",
                                    fontWeight = FontWeight.Bold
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
                                shape = RoundedCornerShape(50),
                                leadingIcon = {
                                    if (isGeneratingLevel) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            Icons.Rounded.AutoAwesome,
                                            contentDescription = "Generate next level",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        if (isGeneratingLevel) "Creating..." else "+ Level ${maxLevelIndex + 1}",
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                modifier = Modifier.testTag("generate_next_level_chip")
                            )
                        }
                    }
                }
            }

            // Gradient Level Hero Banner with Completion Bar
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(levelColor, levelColor.copy(alpha = 0.78f))
                            )
                        )
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.12f),
                            radius = size.height * 0.72f,
                            center = Offset(size.width * 0.94f, size.height * 0.12f)
                        )
                    }
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = "LEVEL ${levelInfo.index}  •  ${levelInfo.code}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.24f)
                            ) {
                                Text(
                                    text = "$completedCount / ${lessons.size} done",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = levelInfo.title,
                            fontFamily = FredokaDisplay,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        GujaratiText(
                            levelInfo.subtitleGu,
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = 13.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        AnimatedProgressBar(
                            progress = completionRatio,
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.28f),
                            modifier = Modifier.fillMaxWidth(),
                            height = 8.dp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Gujarati Support: ${levelInfo.gujaratiSupportPercent}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }

            // Admin announcements
            if (activeOverrides.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        activeOverrides.forEach { ov ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text("${ov.title} (${ov.gujaratiTitle})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        GujaratiText(ov.gujaratiBody, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Crisp Connected Lesson Roadmap
            itemsIndexed(lessons, key = { _, l -> l.id }) { idx, lesson ->
                val prog = progressMap[lesson.id]
                val isCompleted = prog?.completed == true
                val prevDone = idx == 0 || progressMap[lessons[idx - 1].id]?.completed == true
                val isUnlocked = isCompleted || prevDone || idx == 0
                val isCurrentNext = isUnlocked && !isCompleted

                Box(modifier = Modifier.fillMaxWidth()) {
                    if (idx < lessons.lastIndex) {
                        Canvas(
                            modifier = Modifier
                                .width(60.dp)
                                .height(104.dp)
                                .padding(start = 24.dp)
                        ) {
                            drawLine(
                                color = if (isCompleted) SuccessGreen else lineColor,
                                start = Offset(18.dp.toPx(), 42.dp.toPx()),
                                end = Offset(18.dp.toPx(), 108.dp.toPx()),
                                strokeWidth = 3.5.dp.toPx(),
                                pathEffect = if (isCompleted) null else PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                            )
                        }
                    }

                    val nodeInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = { onStartLesson(lesson) },
                        enabled = isUnlocked,
                        interactionSource = nodeInteraction,
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = if (isCurrentNext) 4.dp else 1.dp,
                        border = BorderStroke(
                            width = if (isCurrentNext) 2.dp else 1.dp,
                            color = when {
                                isCurrentNext -> levelColor
                                isCompleted -> SuccessGreen.copy(alpha = 0.55f)
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .tactilePressScale(nodeInteraction, pressedScale = 0.975f, enabled = isUnlocked)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .graphicsLayer {
                                        if (isCurrentNext && !reducedMotion) {
                                            scaleX = nextHaloScale
                                            scaleY = nextHaloScale
                                        }
                                    }
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isCompleted -> SuccessGreen
                                            isUnlocked -> levelColor
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    )
                                    .border(
                                        width = if (isCurrentNext) 4.dp else 0.dp,
                                        color = if (isCurrentNext) levelColor.copy(alpha = 0.28f) else Color.Transparent,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when {
                                        isCompleted -> Icons.Rounded.Check
                                        isUnlocked -> Icons.Rounded.PlayArrow
                                        else -> Icons.Rounded.Lock
                                    },
                                    contentDescription = lesson.title,
                                    tint = if (isUnlocked || isCompleted) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        lesson.chapterTitleGu,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = levelColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (isCurrentNext) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = levelColor.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                "NEXT",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = levelColor,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 9.sp,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    lesson.title,
                                    fontFamily = FredokaDisplay,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isUnlocked || isCompleted) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                GujaratiText(lesson.titleGu, fontSize = 12.sp)
                                Spacer(Modifier.height(4.dp))
                                if (isCompleted) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Star, contentDescription = null, tint = XpGold, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            "${prog.score}%  •  Completed",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SuccessGreen,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                } else {
                                    Text(
                                        "+${lesson.xpReward} XP  •  ${lesson.questions.size} exercises",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bold Level Final Exam Card
            item {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.5.dp, SaffronSecondary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(shape = CircleShape, color = SaffronSecondary, modifier = Modifier.size(48.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "Level $selectedLevel Final Exam",
                            fontFamily = FredokaDisplay,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        GujaratiText(
                            "70% ગુણ મેળવીને આગળનું લેવલ અનલોક કરો!",
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { onOpenAssessment(levelInfo.index) },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SaffronSecondary, contentColor = Color.White)
                        ) {
                            Text("Take Level Assessment", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Infinite Advancing AI Level Generator Card
            if (maxLevelIndex < 100) {
                item {
                    val nextLvl = maxLevelIndex + 1
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.58f),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isGeneratingLevel) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.5.dp,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    } else {
                                        Icon(
                                            Icons.Rounded.AutoAwesome,
                                            contentDescription = "Create advancing level",
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Unlock Level $nextLvl",
                                fontFamily = FredokaDisplay,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            GujaratiText(
                                text = "તમારી પ્રગતિ મુજબ નવું અને વધુ અદ્યતન લેવલ આપમેળે બની જશે",
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.86f),
                                textAlign = TextAlign.Center,
                                fontSize = 13.sp
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = onGenerateNextLevel,
                                enabled = !isGeneratingLevel,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.testTag("create_next_level_button")
                            ) {
                                Text(
                                    if (isGeneratingLevel) "Creating Level $nextLvl..." else "Create Level $nextLvl",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}
