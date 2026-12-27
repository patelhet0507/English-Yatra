package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Healing
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AppUpdateManager
import com.example.core.DateUtils
import com.example.core.rememberTtsManager
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.curriculum.VocabularyCatalog
import com.example.data.model.AppUpdateConfig
import com.example.data.model.CourseLevel
import com.example.data.model.DailyChallenge
import com.example.data.model.Lesson
import com.example.data.model.LessonProgress
import com.example.data.model.UnlockedAchievement
import com.example.data.model.UserProfile
import com.example.data.model.VocabWord
import com.example.data.model.XpTransaction
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.AppLogoBadge
import com.example.ui.components.DailyGoalRing
import com.example.ui.components.GamificationStatsStrip
import com.example.ui.components.GujaratiText
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpeakerIconButton
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.StreakLogoMood
import com.example.ui.components.UserAvatar
import com.example.ui.components.WeeklyXpChart
import com.example.ui.components.YatraAccentButton
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraCard
import com.example.ui.components.YatraCircularIconButton
import com.example.ui.components.YatraModalDialog
import com.example.ui.components.YatraModalVariant
import com.example.ui.components.computeStreakLogoMood
import com.example.ui.components.streakMoodBadgeText
import com.example.ui.components.streakMoodContentDescription
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.GemCyan
import com.example.ui.theme.HeartCoral
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TealPrimaryDark
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke
import java.util.Calendar

private data class StudioFeature(
    val indexLabel: String,
    val title: String,
    val subtitleGu: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun HomeDashboardScreen(
    profile: UserProfile,
    lessonProgress: List<LessonProgress>,
    xpTransactions: List<XpTransaction>,
    achievements: List<UnlockedAchievement>,
    dailyChallenges: List<DailyChallenge>,
    isAdmin: Boolean,
    updateConfig: AppUpdateConfig? = null,
    levels: List<CourseLevel> = CurriculumCatalog.levels,
    allLessons: List<Lesson> = CurriculumCatalog.allLessons,
    onOpenUpdate: () -> Unit = {},
    onContinueLesson: (Lesson) -> Unit,
    onOpenTab: (String) -> Unit,
    onOpenRoute: (String) -> Unit,
    onRefillHearts: () -> Unit
) {
    val context = LocalContext.current
    val tts = rememberTtsManager()
    val showUpdateBanner = remember(updateConfig) {
        AppUpdateManager.isBuildUpdateAvailable(updateConfig) ||
            AppUpdateManager.isContentUpdateAvailable(context, updateConfig)
    }
    val completedIds = remember(lessonProgress) { lessonProgress.filter { it.completed }.map { it.lessonId }.toSet() }
    val nextLesson = remember(profile.currentLevel, completedIds, allLessons) {
        allLessons.firstOrNull { it.levelIndex >= profile.currentLevel.toInt() && it.id !in completedIds }
            ?: allLessons.firstOrNull { it.id !in completedIds }
            ?: allLessons.lastOrNull()
            ?: CurriculumCatalog.allLessons.first()
    }
    val recommended = remember(completedIds, allLessons) {
        allLessons.filter { it.id !in completedIds }.take(5)
    }
    val wordOfDay = remember { VocabularyCatalog.wordOfTheDay() }
    val today = remember { DateUtils.todayKey() }
    val dailyXp = if (profile.dailyXpDate == today) profile.dailyXpToday else 0L
    val goalXp = profile.dailyGoalXp
    val dailyRatio = (dailyXp.toFloat() / goalXp.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
    val currentLevelInfo = remember(levels, profile.currentLevel) {
        levels.firstOrNull { it.index == profile.currentLevel.toInt() }
            ?: levels.lastOrNull()
            ?: CurriculumCatalog.levels.first()
    }

    val weeklyData = remember(xpTransactions) {
        val grouped = xpTransactions.groupBy { it.dateKey }.mapValues { (_, list) -> list.sumOf { it.amount } }
        DateUtils.last7DayKeys().map { (key, label) -> label to (grouped[key] ?: 0L) }
    }
    val weeklyXpTotal = remember(weeklyData) { weeklyData.sumOf { it.second } }
    val weeklyActiveDays = remember(weeklyData) { weeklyData.count { it.second > 0L } }
    val currentLevelLessons = remember(allLessons, nextLesson.levelIndex) {
        allLessons.filter { it.levelIndex == nextLesson.levelIndex }
    }
    val currentLevelCompletedCount = remember(currentLevelLessons, completedIds) {
        currentLevelLessons.count { it.id in completedIds }
    }

    val studioFeatures = remember {
        listOf(
            StudioFeature("01", "Roleplay Studio", "વાતચીત અભ્યાસ", Icons.Outlined.RecordVoiceOver, "roleplay"),
            StudioFeature("02", "Bilingual Stories", "વાર્તાઓ વાંચો", Icons.Outlined.AutoStories, "stories"),
            StudioFeature("03", "Photo Translator", "ફોટો અનુવાદ", Icons.Outlined.CameraAlt, "photo_translator"),
            StudioFeature("04", "Mistakes Clinic", "ભૂલો સુધારો", Icons.Outlined.Healing, "clinic"),
            StudioFeature("05", "Speaking Coach", "બોલીને શીખો", Icons.Outlined.GraphicEq, "speaking"),
            StudioFeature("06", "Email Writer", "મેસેજ સુધારો", Icons.Outlined.Email, "message_writer")
        )
    }

    val logoMood = remember(
        profile.lastActiveDate,
        profile.dailyXpDate,
        profile.dailyXpToday,
        profile.dailyGoalXp,
        profile.streakDays
    ) {
        computeStreakLogoMood(profile)
    }
    var showMoodPreview by remember { mutableStateOf(false) }

    YatraAtmosphericBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            val isWide = maxWidth >= 720.dp
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = if (isWide) YatraLayout.maxWideWidth else YatraLayout.maxContentWidth),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                // Editorial Masthead Strip
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val logoInteraction = remember { MutableInteractionSource() }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .tactilePressScale(logoInteraction, pressedScale = 0.98f)
                                .clickable(interactionSource = logoInteraction, indication = null) { showMoodPreview = true }
                                .testTag("home_mood_logo")
                        ) {
                            AppLogoBadge(
                                size = 40.dp,
                                cornerRadius = 10.dp,
                                mood = logoMood
                            )
                            Column {
                                Text(
                                    text = "English Yatra",
                                    fontFamily = EditorialSerif,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 19.sp,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1
                                )
                                Text(
                                    text = streakMoodBadgeText(logoMood).uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = when (logoMood) {
                                        StreakLogoMood.URGENT -> HeartCoral
                                        StreakLogoMood.WORRIED -> SaffronSecondary
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            YatraCircularIconButton(
                                icon = Icons.Outlined.Diamond,
                                contentDescription = "Open Reward Shop",
                                onClick = { onOpenRoute("shop") },
                                tint = GemCyan,
                                iconSize = 20.dp,
                                modifier = Modifier.testTag("home_shop_button")
                            )
                            YatraCircularIconButton(
                                icon = Icons.Outlined.Notifications,
                                contentDescription = streakMoodContentDescription(logoMood, profile.streakDays),
                                onClick = { onOpenRoute("settings") },
                                tint = when (logoMood) {
                                    StreakLogoMood.URGENT -> HeartCoral
                                    StreakLogoMood.WORRIED -> SaffronSecondary
                                    else -> MaterialTheme.colorScheme.onSurface
                                },
                                iconSize = 20.dp,
                                modifier = Modifier.testTag("home_alerts_button")
                            )
                        }
                    }
                }

                // Greeting + Level Metadata + Ledger Stats Strip
                item {
                    StaggeredEntrance(index = 0) {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .clickable { onOpenRoute("settings") }
                            ) {
                                UserAvatar(
                                    photoUrl = profile.photoUrl,
                                    emoji = profile.avatarEmoji,
                                    frameId = profile.equippedFrame,
                                    size = 46.dp,
                                    contentDescription = "Your Google profile picture"
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${currentLevelInfo.code}  ·  ${currentLevelInfo.titleGu}".uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        letterSpacing = 0.8.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "Namaste, ${profile.displayName.substringBefore(' ')}",
                                        fontFamily = EditorialSerif,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 24.sp,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            if (logoMood == StreakLogoMood.URGENT || logoMood == StreakLogoMood.WORRIED) {
                                val hoursLeft = (24 - Calendar.getInstance().get(Calendar.HOUR_OF_DAY)).coerceAtLeast(1)
                                val alertTint = if (logoMood == StreakLogoMood.URGENT) HeartCoral else SaffronSecondary
                                Surface(
                                    shape = RoundedCornerShape(YatraRadius.card),
                                    color = alertTint.copy(alpha = 0.08f),
                                    border = BorderStroke(YatraStroke.hairline, alertTint.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onContinueLesson(nextLesson) }
                                        .testTag("streak_mood_banner")
                                ) {
                                    Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                                        Box(
                                            modifier = Modifier
                                                .width(3.dp)
                                                .fillMaxHeight()
                                                .background(alertTint)
                                        )
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            AppLogoBadge(size = 34.dp, cornerRadius = 8.dp, mood = logoMood)
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = if (logoMood == StreakLogoMood.URGENT) {
                                                        "About ${hoursLeft}h left to keep your streak"
                                                    } else {
                                                        "Evening note — protect your ${profile.streakDays}-day streak"
                                                    },
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = alertTint
                                                )
                                                GujaratiText(
                                                    text = "એક નાનો પાઠ પૂરો કરીને સ્ટ્રીક જાળવો",
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            GamificationStatsStrip(
                                streakDays = profile.streakDays,
                                xp = profile.xp,
                                gems = profile.gems,
                                hearts = profile.hearts,
                                onStreakClick = { onOpenRoute("settings") },
                                onGemsClick = { onOpenRoute("shop") },
                                onHeartsClick = onRefillHearts
                            )
                        }
                    }
                }

                if (showUpdateBanner && updateConfig != null) {
                    item {
                        val isBuild = AppUpdateManager.isBuildUpdateAvailable(updateConfig)
                        Surface(
                            shape = RoundedCornerShape(YatraRadius.card),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            border = BorderStroke(YatraStroke.hairline, SaffronSecondary.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenUpdate)
                                .testTag("home_update_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Outlined.SystemUpdate,
                                    contentDescription = "Update available",
                                    tint = SaffronSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isBuild) "Update v${updateConfig.latestVersionName} available" else "New lesson update ready",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    GujaratiText(
                                        text = updateConfig.titleGu.ifBlank { "નવું અપડેટ મેળવવા અહીં ટૅપ કરો" },
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                    )
                                }
                                Text(
                                    text = "Update",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SaffronSecondary,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                        }
                    }
                }

                // Editorial Continue Learning Hero (Flat Deep Spruce Panel, Zero Blobs)
                item {
                    StaggeredEntrance(index = 1) {
                        Surface(
                            shape = RoundedCornerShape(YatraRadius.hero),
                            color = TealPrimaryDark,
                            shadowElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 22.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    val levelProgressLabel = if (currentLevelLessons.isNotEmpty()) {
                                        "LEVEL ${nextLesson.levelIndex}  ·  $currentLevelCompletedCount/${currentLevelLessons.size} COMPLETE"
                                    } else {
                                        "LEVEL ${nextLesson.levelIndex}  ·  UP NEXT"
                                    }
                                    Text(
                                        text = levelProgressLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.72f),
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 1.0.sp
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = nextLesson.title,
                                        fontFamily = EditorialSerif,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        lineHeight = 29.sp
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    GujaratiText(
                                        text = nextLesson.titleGu,
                                        color = Color.White.copy(alpha = 0.86f),
                                        fontSize = 14.sp
                                    )
                                    Spacer(Modifier.height(18.dp))
                                    YatraAccentButton(
                                        text = "Continue · +${nextLesson.xpReward} XP",
                                        onClick = { onContinueLesson(nextLesson) },
                                        leadingIcon = Icons.Rounded.PlayArrow,
                                        height = YatraLayout.buttonHeightCompact,
                                        modifier = Modifier.testTag("continue_learning_button")
                                    )
                                }
                                Spacer(Modifier.width(16.dp))
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    DailyGoalRing(
                                        progress = dailyRatio,
                                        dailyXp = dailyXp,
                                        goalXp = goalXp,
                                        trackColor = Color.White.copy(alpha = 0.18f),
                                        textColor = Color.White,
                                        subtextColor = Color.White.copy(alpha = 0.78f),
                                        size = 76.dp
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = if (dailyRatio >= 1f) "GOAL MET" else "DAILY GOAL",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.72f),
                                        letterSpacing = 0.8.sp,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Practice Studio — Clean Paper Index Tiles
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(
                            title = "Practice Studio",
                            subtitleGu = "AI રોલપ્લે, વાર્તાઓ, ફોટો અનુવાદ અને વધુ",
                            actionLabel = "All tools",
                            onAction = { onOpenTab("more") }
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(studioFeatures, key = { it.route }) { feature ->
                                val studioInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    onClick = { onOpenRoute(feature.route) },
                                    interactionSource = studioInteraction,
                                    shape = RoundedCornerShape(YatraRadius.card),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                                    shadowElevation = 0.dp,
                                    modifier = Modifier
                                        .width(156.dp)
                                        .height(118.dp)
                                        .tactilePressScale(studioInteraction, pressedScale = 0.98f)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = feature.icon,
                                                contentDescription = feature.title,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                            Text(
                                                text = feature.indexLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                letterSpacing = 0.8.sp
                                            )
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = feature.title,
                                                fontFamily = EditorialSerif,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 15.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            GujaratiText(
                                                text = feature.subtitleGu,
                                                fontSize = 11.sp,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Word of the Day + Weekly Progress
                if (isWide) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            WordOfTheDayCard(
                                wordOfDay = wordOfDay,
                                onSpeak = { tts.speak(wordOfDay.word) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            WeeklyProgressCard(
                                weeklyXpTotal = weeklyXpTotal,
                                weeklyActiveDays = weeklyActiveDays,
                                weeklyData = weeklyData,
                                onOpenAnalytics = { onOpenRoute("analytics") },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                } else {
                    item {
                        WordOfTheDayCard(
                            wordOfDay = wordOfDay,
                            onSpeak = { tts.speak(wordOfDay.word) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Today's Challenges — Open Hairline-Divided Rows (No Nested Boxes)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeader(
                            title = "Today's Challenges",
                            subtitleGu = "આજના પડકારો પૂરા કરો અને XP મેળવો"
                        )
                        Surface(
                            shape = RoundedCornerShape(YatraRadius.card),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                            shadowElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                dailyChallenges.forEachIndexed { idx, challenge ->
                                    val done = challenge.progress >= challenge.target
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenTab(challenge.routeHint) }
                                            .padding(horizontal = 16.dp, vertical = 14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    challenge.title,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                GujaratiText(challenge.gujaratiTitle, fontSize = 12.sp)
                                            }
                                            Spacer(Modifier.width(10.dp))
                                            if (done) {
                                                Icon(
                                                    Icons.Rounded.CheckCircle,
                                                    contentDescription = "Challenge complete",
                                                    tint = SuccessGreen,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            } else {
                                                Text(
                                                    "+${challenge.xpReward} XP",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = SaffronSecondary,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            AnimatedProgressBar(
                                                progress = (challenge.progress.toFloat() / challenge.target.coerceAtLeast(1)).coerceIn(0f, 1f),
                                                modifier = Modifier.weight(1f),
                                                height = 4.dp,
                                                color = if (done) SuccessGreen else MaterialTheme.colorScheme.primary,
                                                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                            )
                                            Text(
                                                "${challenge.progress}/${challenge.target}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (idx < dailyChallenges.lastIndex) {
                                        HorizontalDivider(
                                            color = YatraColors.hairlineBorder,
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Recommended Next Lessons
                if (recommended.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            SectionHeader(
                                title = "Recommended Next",
                                subtitleGu = "ભલામણ કરેલ પાઠ",
                                actionLabel = "Path",
                                onAction = { onOpenTab("learn") }
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(recommended, key = { it.id }) { lesson ->
                                    val recInteraction = remember { MutableInteractionSource() }
                                    Surface(
                                        onClick = { onContinueLesson(lesson) },
                                        interactionSource = recInteraction,
                                        shape = RoundedCornerShape(YatraRadius.card),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                                        shadowElevation = 0.dp,
                                        modifier = Modifier
                                            .width(216.dp)
                                            .tactilePressScale(recInteraction, pressedScale = 0.98f)
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    "LEVEL ${lesson.levelIndex}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    letterSpacing = 0.8.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(
                                                    "+${lesson.xpReward} XP",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = SaffronSecondary,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                            Spacer(Modifier.height(10.dp))
                                            Text(
                                                lesson.title,
                                                fontFamily = EditorialSerif,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 17.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            GujaratiText(lesson.titleGu, fontSize = 12.sp, maxLines = 1)
                                            Spacer(Modifier.height(14.dp))
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    "Start lesson",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Icon(
                                                    Icons.AutoMirrored.Rounded.ArrowForward,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (!isWide) {
                    item {
                        WeeklyProgressCard(
                            weeklyXpTotal = weeklyXpTotal,
                            weeklyActiveDays = weeklyActiveDays,
                            weeklyData = weeklyData,
                            onOpenAnalytics = { onOpenRoute("analytics") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Quick Links Ledger Bar (Flat Hairline-Divided)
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
                            QuickActionCell("Circles", "મિત્રો", Icons.Outlined.Groups, Modifier.weight(1f)) {
                                onOpenRoute("circles")
                            }
                            QuickCellDivider()
                            QuickActionCell("Badges", "${achievements.size} earned", Icons.Outlined.EmojiEvents, Modifier.weight(1f)) {
                                onOpenRoute("achievements")
                            }
                            QuickCellDivider()
                            QuickActionCell("Ranks", "રેન્કિંગ", Icons.Outlined.Leaderboard, Modifier.weight(1f)) {
                                onOpenRoute("leaderboard")
                            }
                            QuickCellDivider()
                            QuickActionCell("Tests", "કસોટી", Icons.Outlined.Assignment, Modifier.weight(1f)) {
                                onOpenRoute("assessments")
                            }
                        }
                    }
                }

                if (isAdmin) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(YatraRadius.card),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(YatraStroke.hairline, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { onOpenRoute("admin") }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Outlined.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "Open Admin Console",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }

    if (showMoodPreview) {
        YatraModalDialog(
            onDismissRequest = { showMoodPreview = false },
            title = "Streak States",
            subtitleGu = "તમારી સ્ટ્રીક મુજબ લોગોનો મૂડ બદલાય છે",
            variant = YatraModalVariant.LEARNING_TIP,
            icon = Icons.Outlined.AutoAwesome,
            badgeText = "DAILY COMPANION",
            confirmText = "Streak Alerts",
            onConfirm = {
                showMoodPreview = false
                onOpenRoute("settings")
            },
            dismissText = "Close",
            onDismissAction = { showMoodPreview = false }
        ) {
            Text(
                text = "Your English Yatra emblem shifts quietly with your daily study rhythm.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf(
                    StreakLogoMood.CELEBRATING to "Goal",
                    StreakLogoMood.HAPPY to "Safe",
                    StreakLogoMood.CALM to "Ready",
                    StreakLogoMood.WORRIED to "Evening",
                    StreakLogoMood.URGENT to "Urgent"
                ).forEach { (m, label) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AppLogoBadge(size = 44.dp, cornerRadius = 10.dp, mood = m)
                        Text(
                            label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (m == logoMood) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (m == logoMood) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WordOfTheDayCard(
    wordOfDay: VocabWord,
    onSpeak: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(YatraRadius.card),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
        shadowElevation = 0.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(SaffronSecondary)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "WORD OF THE DAY  ·  આજનો શબ્દ",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 0.8.sp,
                        color = SaffronSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                    SpeakerIconButton(
                        onClick = onSpeak,
                        contentDescription = "Listen to word of the day"
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = wordOfDay.word,
                    fontFamily = EditorialSerif,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                GujaratiText(
                    text = "${wordOfDay.gujarati}  ·  ${wordOfDay.pronunciation}",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = YatraColors.hairlineBorder)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "“${wordOfDay.exampleEn}”",
                    fontFamily = EditorialSerif,
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(3.dp))
                GujaratiText(wordOfDay.exampleGu, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun WeeklyProgressCard(
    weeklyXpTotal: Long,
    weeklyActiveDays: Int,
    weeklyData: List<Pair<String, Long>>,
    onOpenAnalytics: () -> Unit,
    modifier: Modifier = Modifier
) {
    YatraCard(
        modifier = modifier,
        contentPadding = PaddingValues(18.dp)
    ) {
        SectionHeader(
            title = "Weekly Progress",
            subtitleGu = "$weeklyXpTotal XP · $weeklyActiveDays/7 active days",
            actionLabel = "Analytics",
            onAction = onOpenAnalytics
        )
        Spacer(Modifier.height(14.dp))
        WeeklyXpChart(dayData = weeklyData)
    }
}

@Composable
private fun QuickCellDivider() {
    Box(
        modifier = Modifier
            .width(YatraStroke.hairline)
            .fillMaxHeight()
            .background(YatraColors.hairlineBorder)
    )
}

@Composable
private fun QuickActionCell(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(0.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            subtitle,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
