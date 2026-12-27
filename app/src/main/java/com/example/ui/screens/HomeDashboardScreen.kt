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
import androidx.compose.foundation.shape.CircleShape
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
import com.example.ui.components.DimensionalTiltSurface
import com.example.ui.components.GamificationStatsStrip
import com.example.ui.components.GujaratiText
import com.example.ui.components.OpenJournal3D
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpeakerIconButton
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.StreakLogoMood
import com.example.ui.components.UserAvatar
import com.example.ui.components.WeeklyXpChart
import com.example.ui.components.YatraAccentButton
import com.example.ui.components.YatraAtmosphericBackground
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
import com.example.ui.theme.IndigoTertiary
import com.example.ui.theme.MutedSage
import com.example.ui.theme.ReadingSerif
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TealPrimaryDark
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke
import java.util.Calendar

private data class StudioFeature(
    val title: String,
    val subtitleGu: String,
    val icon: ImageVector,
    val tone: String, // "sage", "clay", "teal"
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
        allLessons.filter { it.id !in completedIds }.drop(1).take(5)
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

    val greetingWord = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..20 -> "Good evening"
            else -> "Welcome back"
        }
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
            StudioFeature("Roleplay Studio", "વાતચીત અભ્યાસ", Icons.Outlined.RecordVoiceOver, "sage", "roleplay"),
            StudioFeature("Bilingual Stories", "વાર્તાઓ વાંચો", Icons.Outlined.AutoStories, "clay", "stories"),
            StudioFeature("Photo Translator", "ફોટો અનુવાદ", Icons.Outlined.CameraAlt, "teal", "photo_translator"),
            StudioFeature("Mistakes Clinic", "ભૂલો સુધારો", Icons.Outlined.Healing, "clay", "clinic"),
            StudioFeature("Speaking Coach", "બોલીને શીખો", Icons.Outlined.GraphicEq, "teal", "speaking"),
            StudioFeature("Email Writer", "મેસેજ સુધારો", Icons.Outlined.Email, "sage", "message_writer")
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
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(26.dp)
            ) {
                // 1. Serene Personal Header
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val logoInteraction = remember { MutableInteractionSource() }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .tactilePressScale(logoInteraction, pressedScale = 0.98f)
                                    .clickable(interactionSource = logoInteraction, indication = null) { showMoodPreview = true }
                                    .testTag("home_mood_logo")
                            ) {
                                AppLogoBadge(size = 38.dp, cornerRadius = 11.dp, mood = logoMood)
                                Column {
                                    Text(
                                        text = "English Yatra",
                                        fontFamily = EditorialSerif,
                                        fontSize = 21.sp,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = streakMoodBadgeText(logoMood),
                                        style = MaterialTheme.typography.labelSmall,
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

                        // Warm Personal Greeting
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenRoute("settings") }
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "$greetingWord, ${profile.displayName.substringBefore(' ')}",
                                    fontFamily = EditorialSerif,
                                    fontSize = 34.sp,
                                    lineHeight = 38.sp,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                GujaratiText(
                                    text = "${currentLevelInfo.code} · ${currentLevelInfo.titleGu}",
                                    fontSize = 13.5.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            UserAvatar(
                                photoUrl = profile.photoUrl,
                                emoji = profile.avatarEmoji,
                                frameId = profile.equippedFrame,
                                size = 48.dp,
                                contentDescription = "Your Google profile picture"
                            )
                        }
                    }
                }

                // Gentle Streak Reminder & App Update Banners
                if (logoMood == StreakLogoMood.URGENT || logoMood == StreakLogoMood.WORRIED) {
                    item {
                        val hoursLeft = (24 - Calendar.getInstance().get(Calendar.HOUR_OF_DAY)).coerceAtLeast(1)
                        val tint = if (logoMood == StreakLogoMood.URGENT) HeartCoral else SaffronSecondary
                        Surface(
                            shape = RoundedCornerShape(YatraRadius.card),
                            color = tint.copy(alpha = 0.09f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onContinueLesson(nextLesson) }
                                .testTag("streak_mood_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(tint)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (logoMood == StreakLogoMood.URGENT) {
                                            "About ${hoursLeft}h left to keep your streak"
                                        } else {
                                            "A calm 5-minute lesson keeps your ${profile.streakDays}-day streak"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = tint
                                    )
                                    GujaratiText(
                                        text = "એક નાનો પાઠ પૂરો કરીને સ્ટ્રીક જાળવો",
                                        fontSize = 12.5.sp
                                    )
                                }
                            }
                        }
                    }
                }

                if (showUpdateBanner && updateConfig != null) {
                    item {
                        val isBuild = AppUpdateManager.isBuildUpdateAvailable(updateConfig)
                        Surface(
                            shape = RoundedCornerShape(YatraRadius.card),
                            color = YatraColors.clayWash,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenUpdate)
                                .testTag("home_update_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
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
                                    color = SaffronSecondary,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                        }
                    }
                }

                // 2. Dominant Hero — Continue Learning Sanctuary Card
                item {
                    StaggeredEntrance(index = 0) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            DimensionalTiltSurface(
                                shape = RoundedCornerShape(26.dp),
                                containerColor = TealPrimaryDark,
                                elevation = 12.dp,
                                maxTiltDegrees = 4.5f,
                                onClick = { onContinueLesson(nextLesson) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                // Subtle ambient 3D open journal motif nestled softly in the corner
                                OpenJournal3D(
                                    openProgress = 0.92f,
                                    size = 112.dp,
                                    coverColor = Color(0xFF285043),
                                    coverDarkColor = Color(0xFF142A23),
                                    pageColor = Color(0xFFF7F3EC).copy(alpha = 0.16f),
                                    accentColor = SaffronSecondary.copy(alpha = 0.55f),
                                    ambientTiltDegrees = -10f,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 6.dp, end = 64.dp)
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 24.dp, vertical = 24.dp),
                                    verticalArrangement = Arrangement.spacedBy(18.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            val levelProgressLabel = if (currentLevelLessons.isNotEmpty()) {
                                                "Level ${nextLesson.levelIndex}  ·  $currentLevelCompletedCount of ${currentLevelLessons.size} done"
                                            } else {
                                                "Level ${nextLesson.levelIndex}  ·  Up next"
                                            }
                                            Text(
                                                text = levelProgressLabel,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color(0xFFA9C3B6)
                                            )
                                            Text(
                                                text = nextLesson.title,
                                                fontFamily = EditorialSerif,
                                                fontSize = 30.sp,
                                                lineHeight = 34.sp,
                                                color = Color(0xFFF7F3EC)
                                            )
                                            GujaratiText(
                                                text = nextLesson.titleGu,
                                                color = Color(0xFFF7F3EC).copy(alpha = 0.80f),
                                                fontSize = 14.sp
                                            )
                                        }
                                        Spacer(Modifier.width(16.dp))
                                        DailyGoalRing(
                                            progress = dailyRatio,
                                            dailyXp = dailyXp,
                                            goalXp = goalXp,
                                            trackColor = Color.White.copy(alpha = 0.14f),
                                            progressColor = SaffronSecondary,
                                            textColor = Color(0xFFF7F3EC),
                                            subtextColor = Color(0xFFA9C3B6),
                                            size = 84.dp
                                        )
                                    }

                                    YatraAccentButton(
                                        text = "Continue learning  ·  +${nextLesson.xpReward} XP",
                                        onClick = { onContinueLesson(nextLesson) },
                                        leadingIcon = Icons.Rounded.PlayArrow,
                                        height = YatraLayout.buttonHeightPrimary,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("continue_learning_button")
                                    )
                                }
                            }

                            // Quiet inline metrics strip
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

                // 3. Word of the Day (Soft Terracotta-Clay Pool) + Weekly Progress
                if (isWide) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            WordOfTheDayFeature(
                                wordOfDay = wordOfDay,
                                onSpeak = { tts.speak(wordOfDay.word) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            WeeklyProgressPanel(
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
                        WordOfTheDayFeature(
                            wordOfDay = wordOfDay,
                            onSpeak = { tts.speak(wordOfDay.word) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // 4. Today's Practice Rhythm — Open, Cardless Editorial List
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeader(
                            title = "Today's rhythm",
                            subtitleGu = "આજના નાના પડકારો પૂરા કરો"
                        )
                        Spacer(Modifier.height(4.dp))
                        dailyChallenges.forEachIndexed { idx, challenge ->
                            val done = challenge.progress >= challenge.target
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenTab(challenge.routeHint) }
                                    .padding(vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                        Text(
                                            challenge.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        GujaratiText(challenge.gujaratiTitle, fontSize = 12.5.sp)
                                    }
                                    Spacer(Modifier.width(12.dp))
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AnimatedProgressBar(
                                        progress = (challenge.progress.toFloat() / challenge.target.coerceAtLeast(1)).coerceIn(0f, 1f),
                                        modifier = Modifier.weight(1f),
                                        height = 5.dp,
                                        color = if (done) SuccessGreen else MutedSage,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    Text(
                                        "${challenge.progress}/${challenge.target}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (idx < dailyChallenges.lastIndex) {
                                HorizontalDivider(color = YatraColors.hairlineBorder)
                            }
                        }
                    }
                }

                // 5. Practice Studio — Distinct Soft Tonal Tiles
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        SectionHeader(
                            title = "Practice studio",
                            subtitleGu = "વાર્તાઓ, AI રોલપ્લે અને બોલવાનો અભ્યાસ",
                            actionLabel = "All tools",
                            onAction = { onOpenTab("more") }
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(studioFeatures, key = { it.route }) { feature ->
                                val (bg, fg) = when (feature.tone) {
                                    "clay" -> YatraColors.clayWash to SaffronSecondary
                                    "teal" -> YatraColors.tealWash to IndigoTertiary
                                    else -> YatraColors.sageWash to MaterialTheme.colorScheme.primary
                                }
                                val studioInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    onClick = { onOpenRoute(feature.route) },
                                    interactionSource = studioInteraction,
                                    shape = RoundedCornerShape(YatraRadius.card),
                                    color = bg,
                                    border = BorderStroke(YatraStroke.hairline, fg.copy(alpha = 0.14f)),
                                    shadowElevation = 2.dp,
                                    modifier = Modifier
                                        .width(164.dp)
                                        .height(132.dp)
                                        .tactilePressScale(studioInteraction, pressedScale = 0.96f)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Icon(
                                            imageVector = feature.icon,
                                            contentDescription = feature.title,
                                            tint = fg,
                                            modifier = Modifier.size(25.dp)
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = feature.title,
                                                fontFamily = EditorialSerif,
                                                fontSize = 20.sp,
                                                lineHeight = 22.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            GujaratiText(
                                                text = feature.subtitleGu,
                                                fontSize = 11.5.sp,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 6. Recommended Next Lessons
                if (recommended.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            SectionHeader(
                                title = "Up next on your path",
                                subtitleGu = "ભલામણ કરેલ આગળના પાઠ",
                                actionLabel = "Full path",
                                onAction = { onOpenTab("learn") }
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                            .width(226.dp)
                                            .tactilePressScale(recInteraction, pressedScale = 0.98f)
                                    ) {
                                        Column(modifier = Modifier.padding(18.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    "Level ${lesson.levelIndex}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    "+${lesson.xpReward} XP",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = SaffronSecondary
                                                )
                                            }
                                            Spacer(Modifier.height(10.dp))
                                            Text(
                                                lesson.title,
                                                fontFamily = EditorialSerif,
                                                fontSize = 21.sp,
                                                lineHeight = 25.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            GujaratiText(lesson.titleGu, fontSize = 12.5.sp, maxLines = 1)
                                            Spacer(Modifier.height(14.dp))
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    "Begin lesson",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Icon(
                                                    Icons.AutoMirrored.Rounded.ArrowForward,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 7. Weekly Progress (Phone stacked)
                if (!isWide) {
                    item {
                        WeeklyProgressPanel(
                            weeklyXpTotal = weeklyXpTotal,
                            weeklyActiveDays = weeklyActiveDays,
                            weeklyData = weeklyData,
                            onOpenAnalytics = { onOpenRoute("analytics") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // 8. Quiet Quick Links Row
                item {
                    Surface(
                        shape = RoundedCornerShape(YatraRadius.card),
                        color = YatraColors.mutedSurface,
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
                            QuickActionCell("Badges", "${achievements.size}", Icons.Outlined.EmojiEvents, Modifier.weight(1f)) {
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
                            shape = RoundedCornerShape(YatraRadius.button),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(YatraStroke.hairline, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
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
            title = "Daily Rhythm States",
            subtitleGu = "તમારી સ્ટ્રીક મુજબ ચિહ્નનો રંગ બદલાય છે",
            variant = YatraModalVariant.LEARNING_TIP,
            icon = Icons.Outlined.AutoAwesome,
            badgeText = "English Yatra Emblem",
            confirmText = "Reminder Settings",
            onConfirm = {
                showMoodPreview = false
                onOpenRoute("settings")
            },
            dismissText = "Close",
            onDismissAction = { showMoodPreview = false }
        ) {
            Text(
                text = "Your open-journal emblem subtly reflects your daily study rhythm — serene forest green when on track, warm bronze in the evening.",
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
                        AppLogoBadge(size = 44.dp, cornerRadius = 13.dp, mood = m)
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
private fun WordOfTheDayFeature(
    wordOfDay: VocabWord,
    onSpeak: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(YatraRadius.hero),
        color = YatraColors.clayWash,
        shadowElevation = 0.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Word of the day  ·  આજનો શબ્દ",
                    style = MaterialTheme.typography.labelMedium,
                    color = SaffronSecondary
                )
                SpeakerIconButton(
                    onClick = onSpeak,
                    contentDescription = "Listen to word of the day",
                    tint = SaffronSecondary
                )
            }
            Text(
                text = wordOfDay.word,
                fontFamily = EditorialSerif,
                fontSize = 36.sp,
                lineHeight = 40.sp,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            GujaratiText(
                text = "${wordOfDay.gujarati}  ·  ${wordOfDay.pronunciation}",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium,
                fontSize = 14.5.sp
            )
            Spacer(Modifier.height(6.dp))
            HorizontalDivider(color = SaffronSecondary.copy(alpha = 0.22f))
            Spacer(Modifier.height(6.dp))
            Text(
                text = "“${wordOfDay.exampleEn}”",
                fontFamily = ReadingSerif,
                fontSize = 15.sp,
                lineHeight = 23.sp,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            GujaratiText(
                wordOfDay.exampleGu,
                fontSize = 12.5.sp,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.78f)
            )
        }
    }
}

@Composable
private fun WeeklyProgressPanel(
    weeklyXpTotal: Long,
    weeklyActiveDays: Int,
    weeklyData: List<Pair<String, Long>>,
    onOpenAnalytics: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(YatraRadius.hero),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
        shadowElevation = 0.dp,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            SectionHeader(
                title = "This week",
                subtitleGu = "$weeklyXpTotal XP · $weeklyActiveDays of 7 active days",
                actionLabel = "Details",
                onAction = onOpenAnalytics
            )
            Spacer(Modifier.height(16.dp))
            WeeklyXpChart(dayData = weeklyData)
        }
    }
}

@Composable
private fun QuickCellDivider() {
    Box(
        modifier = Modifier
            .width(YatraStroke.hairline)
            .fillMaxHeight()
            .padding(vertical = 14.dp)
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
            .clickable(onClick = onClick)
            .padding(vertical = 15.dp, horizontal = 4.dp),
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
            fontSize = 10.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
