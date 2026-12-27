package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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
import com.example.ui.components.computeStreakLogoMood
import com.example.ui.components.streakMoodBadgeText
import com.example.ui.components.streakMoodContentDescription
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.GemCyan
import com.example.ui.theme.HeartCoral
import com.example.ui.theme.IndigoTertiary
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.TealPrimaryBright
import java.util.Calendar

private data class StudioFeature(
    val title: String,
    val subtitleGu: String,
    val icon: ImageVector,
    val gradient: List<Color>,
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
            StudioFeature("Roleplay Studio", "વાતચીત અભ્યાસ", Icons.Rounded.RecordVoiceOver, listOf(Color(0xFF4C7250), Color(0xFF719672)), "roleplay"),
            StudioFeature("Bilingual Stories", "વાર્તાઓ વાંચો", Icons.Rounded.AutoStories, listOf(Color(0xFF5E7196), Color(0xFF8396B7)), "stories"),
            StudioFeature("Photo Translator", "ફોટો અનુવાદ", Icons.Rounded.CameraAlt, listOf(Color(0xFF4D8086), Color(0xFF72A4A8)), "photo_translator"),
            StudioFeature("Mistakes Clinic", "ભૂલો સુધારો", Icons.Rounded.Healing, listOf(Color(0xFFB36B67), Color(0xFFD08D86)), "clinic"),
            StudioFeature("Speaking Coach", "બોલીને શીખો", Icons.Rounded.GraphicEq, listOf(Color(0xFFC27F48), Color(0xFFDBA46B)), "speaking"),
            StudioFeature("Email Writer", "મેસેજ સુધારો", Icons.Rounded.Email, listOf(Color(0xFF7C6E96), Color(0xFFA092B9)), "message_writer")
        )
    }

    val logoMood = remember(profile.lastActiveDate, profile.dailyXpDate, profile.dailyXpToday, profile.dailyGoalXp, profile.streakDays) {
        computeStreakLogoMood(profile)
    }
    var showMoodPreview by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Dynamic Brand Strip with animated Mood-Reactive Logo
            item {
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
                            .tactilePressScale(logoInteraction, pressedScale = 0.97f)
                            .clickable(interactionSource = logoInteraction, indication = null) { showMoodPreview = true }
                            .testTag("home_mood_logo")
                    ) {
                        AppLogoBadge(
                            size = 46.dp,
                            cornerRadius = 15.dp,
                            mood = logoMood
                        )
                        Column {
                            Text(
                                text = "English Yatra",
                                fontFamily = FredokaDisplay,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = when (logoMood) {
                                    StreakLogoMood.URGENT -> HeartCoral.copy(alpha = 0.14f)
                                    StreakLogoMood.WORRIED -> SaffronSecondary.copy(alpha = 0.16f)
                                    else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f)
                                }
                            ) {
                                Text(
                                    text = streakMoodBadgeText(logoMood),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = when (logoMood) {
                                        StreakLogoMood.URGENT -> HeartCoral
                                        StreakLogoMood.WORRIED -> SaffronSecondary
                                        else -> MaterialTheme.colorScheme.onPrimaryContainer
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)),
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(onClick = { onOpenRoute("shop") }, modifier = Modifier.testTag("home_shop_button")) {
                                Icon(
                                    Icons.Rounded.Diamond,
                                    contentDescription = "Open Reward Shop",
                                    tint = GemCyan,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)),
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(onClick = { onOpenRoute("settings") }, modifier = Modifier.testTag("home_alerts_button")) {
                                Icon(
                                    Icons.Rounded.NotificationsActive,
                                    contentDescription = streakMoodContentDescription(logoMood, profile.streakDays),
                                    tint = when (logoMood) {
                                        StreakLogoMood.URGENT -> HeartCoral
                                        StreakLogoMood.WORRIED -> SaffronSecondary
                                        else -> if (profile.reminderEnabled) SaffronSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Roomy Greeting Header with signed-in Google account profile photo
            item {
                StaggeredEntrance(index = 0) {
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
                        size = 52.dp,
                        contentDescription = "Your Google profile picture"
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Namaste, ${profile.displayName.substringBefore(' ')}!",
                            fontFamily = FredokaDisplay,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                        ) {
                            GujaratiText(
                                text = "${currentLevelInfo.code} • ${currentLevelInfo.titleGu}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                }
            }

            // Full-width spacious 4-stat strip (Streak, XP, Gems, Hearts)
            item {
                val logoMood = remember(profile.lastActiveDate, profile.dailyXpDate, profile.dailyXpToday, profile.streakDays) {
                    computeStreakLogoMood(profile)
                }
                if (logoMood == StreakLogoMood.URGENT || logoMood == StreakLogoMood.WORRIED) {
                    val hoursLeft = (24 - Calendar.getInstance().get(Calendar.HOUR_OF_DAY)).coerceAtLeast(1)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (logoMood == StreakLogoMood.URGENT) HeartCoral.copy(alpha = 0.14f) else SaffronSecondary.copy(alpha = 0.14f),
                        border = BorderStroke(
                            1.dp,
                            if (logoMood == StreakLogoMood.URGENT) HeartCoral.copy(alpha = 0.45f) else SaffronSecondary.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .clickable { onContinueLesson(nextLesson) }
                            .testTag("streak_mood_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AppLogoBadge(size = 38.dp, cornerRadius = 12.dp, mood = logoMood)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (logoMood == StreakLogoMood.URGENT) "Hurry! Only ~${hoursLeft}h left for your streak" else "Evening reminder — save your ${profile.streakDays}-day streak",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (logoMood == StreakLogoMood.URGENT) HeartCoral else SaffronSecondary
                                )
                                GujaratiText(
                                    text = "એક નાનો પાઠ પૂરો કરીને સ્ટ્રીકને ખુશ કરો!",
                                    fontSize = 11.sp
                                )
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

            if (showUpdateBanner && updateConfig != null) {
                item {
                    val isBuild = AppUpdateManager.isBuildUpdateAvailable(updateConfig)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = SaffronSecondary.copy(alpha = 0.14f),
                        border = BorderStroke(1.5.dp, SaffronSecondary.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenUpdate)
                            .testTag("home_update_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = CircleShape, color = SaffronSecondary, modifier = Modifier.size(40.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.RocketLaunch, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBuild) "Update v${updateConfig.latestVersionName} Available!" else "New Live Update Ready!",
                                    fontFamily = FredokaDisplay,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                GujaratiText(
                                    text = updateConfig.titleGu.ifBlank { "નવું અપડેટ મેળવવા અહીં ટૅપ કરો" },
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            }
                            Surface(shape = RoundedCornerShape(50), color = SaffronSecondary) {
                                Text(
                                    "Update",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Signature Hero Continue Learning Card (Calm Botanical Sage)
            item {
                StaggeredEntrance(index = 1) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF3A5A40), Color(0xFF588157), Color(0xFF6D9174))
                            )
                        )
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = size.height * 0.72f,
                            center = Offset(size.width * 0.94f, size.height * 0.10f)
                        )
                        drawCircle(
                            color = SaffronSecondary.copy(alpha = 0.16f),
                            radius = size.height * 0.45f,
                            center = Offset(size.width * 0.04f, size.height * 0.96f)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.18f)
                            ) {
                                val levelProgressLabel = if (currentLevelLessons.isNotEmpty()) {
                                    "LEVEL ${nextLesson.levelIndex}  •  $currentLevelCompletedCount/${currentLevelLessons.size} DONE"
                                } else {
                                    "LEVEL ${nextLesson.levelIndex}  •  NEXT LESSON"
                                }
                                Text(
                                    text = levelProgressLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = nextLesson.title,
                                fontFamily = FredokaDisplay,
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                lineHeight = 27.sp
                            )
                            Spacer(Modifier.height(2.dp))
                            GujaratiText(
                                text = nextLesson.titleGu,
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = 14.sp
                            )
                            Spacer(Modifier.height(14.dp))
                            val ctaInteraction = remember { MutableInteractionSource() }
                            Button(
                                onClick = { onContinueLesson(nextLesson) },
                                interactionSource = ctaInteraction,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SaffronSecondary,
                                    contentColor = Color.White
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .tactilePressScale(ctaInteraction, pressedScale = 0.96f)
                                    .testTag("continue_learning_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "Continue  +${nextLesson.xpReward} XP",
                                    fontFamily = FredokaDisplay,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                DailyGoalRing(
                                    progress = dailyRatio,
                                    dailyXp = dailyXp,
                                    goalXp = goalXp,
                                    trackColor = Color.White.copy(alpha = 0.24f),
                                    textColor = Color.White,
                                    subtextColor = Color.White.copy(alpha = 0.85f),
                                    size = 76.dp
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (dailyRatio >= 1f) "Goal Hit!" else "Daily Goal",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.92f),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
                }
            }

            // Smart AI & Practice Studio Carousel
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Practice Studio",
                        subtitleGu = "AI રોલપ્લે, વાર્તાઓ, ફોટો અનુવાદ અને વધુ",
                        actionLabel = "All tools",
                        onAction = { onOpenTab("more") }
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(studioFeatures, key = { it.route }) { feature ->
                            val studioInteraction = remember { MutableInteractionSource() }
                            Surface(
                                onClick = { onOpenRoute(feature.route) },
                                interactionSource = studioInteraction,
                                shape = RoundedCornerShape(22.dp),
                                shadowElevation = 3.dp,
                                modifier = Modifier
                                    .width(152.dp)
                                    .height(126.dp)
                                    .tactilePressScale(studioInteraction, pressedScale = 0.95f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Brush.linearGradient(feature.gradient))
                                        .padding(14.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White.copy(alpha = 0.22f),
                                        modifier = Modifier
                                            .size(40.dp)
                                            .align(Alignment.TopStart)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                feature.icon,
                                                contentDescription = feature.title,
                                                tint = Color.White,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.align(Alignment.BottomStart)) {
                                        Text(
                                            text = feature.title,
                                            fontFamily = FredokaDisplay,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        GujaratiText(
                                            text = feature.subtitleGu,
                                            fontSize = 11.sp,
                                            color = Color.White.copy(alpha = 0.9f),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Editorial Word of the Day Flashcard
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                        Box(
                            modifier = Modifier
                                .width(6.dp)
                                .fillMaxHeight()
                                .background(
                                    Brush.verticalGradient(listOf(SaffronSecondary, Color(0xFFD6A55C)))
                                )
                        )
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = "WORD OF THE DAY  •  આજનો શબ્દ",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = wordOfDay.word,
                                    fontFamily = FredokaDisplay,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                GujaratiText(
                                    text = "${wordOfDay.gujarati}  •  ${wordOfDay.pronunciation}",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    wordOfDay.exampleEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                GujaratiText(wordOfDay.exampleGu, fontSize = 12.sp)
                            }
                            Spacer(Modifier.width(8.dp))
                            SpeakerIconButton(
                                onClick = { tts.speak(wordOfDay.word) },
                                contentDescription = "Listen to word of the day"
                            )
                        }
                    }
                }
            }

            // Today's Challenges Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeader(
                            title = "Today's Challenges",
                            subtitleGu = "આજના પડકારો પૂરા કરો અને XP મેળવો"
                        )
                        dailyChallenges.forEach { challenge ->
                            val done = challenge.progress >= challenge.target
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (done) SuccessGreen.copy(alpha = 0.10f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                    )
                                    .clickable { onOpenTab(challenge.routeHint) }
                                    .padding(13.dp)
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
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        GujaratiText(challenge.gujaratiTitle, fontSize = 12.sp)
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    if (done) {
                                        Surface(shape = CircleShape, color = SuccessGreen) {
                                            Icon(
                                                Icons.Rounded.CheckCircle,
                                                contentDescription = "Challenge complete",
                                                tint = Color.White,
                                                modifier = Modifier
                                                    .padding(2.dp)
                                                    .size(22.dp)
                                            )
                                        }
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.secondaryContainer
                                        ) {
                                            Text(
                                                "+${challenge.xpReward} XP",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AnimatedProgressBar(
                                        progress = (challenge.progress.toFloat() / challenge.target.coerceAtLeast(1)).coerceIn(0f, 1f),
                                        modifier = Modifier.weight(1f),
                                        height = 7.dp,
                                        color = if (done) SuccessGreen else MaterialTheme.colorScheme.primary,
                                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                    )
                                    Text(
                                        "${challenge.progress}/${challenge.target}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Recommended Lessons Carousel
            if (recommended.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = "Recommended Next",
                            subtitleGu = "ભલામણ કરેલ પાઠ",
                            actionLabel = "Path",
                            onAction = { onOpenTab("learn") }
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(recommended, key = { it.id }) { lesson ->
                                val lvlColor = Color(
                                    levels.firstOrNull { it.index == lesson.levelIndex }?.colorHex ?: 0xFF588157L
                                )
                                val recInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    onClick = { onContinueLesson(lesson) },
                                    interactionSource = recInteraction,
                                    shape = RoundedCornerShape(22.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)),
                                    shadowElevation = 2.dp,
                                    modifier = Modifier
                                        .width(214.dp)
                                        .tactilePressScale(recInteraction, pressedScale = 0.96f)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = lvlColor.copy(alpha = 0.14f)
                                            ) {
                                                Text(
                                                    "LEVEL ${lesson.levelIndex}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = lvlColor,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                                )
                                            }
                                            Text(
                                                "+${lesson.xpReward} XP",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SaffronSecondary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        Text(
                                            lesson.title,
                                            fontFamily = FredokaDisplay,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        GujaratiText(lesson.titleGu, fontSize = 12.sp, maxLines = 1)
                                        Spacer(Modifier.height(12.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                "Start lesson",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Icon(
                                                Icons.AutoMirrored.Rounded.ArrowForward,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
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

            // Weekly Progress Chart
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SectionHeader(
                            title = "Weekly Progress",
                            subtitleGu = "${weeklyXpTotal} XP • $weeklyActiveDays/7 active days this week",
                            actionLabel = "Analytics",
                            onAction = { onOpenRoute("analytics") }
                        )
                        Spacer(Modifier.height(14.dp))
                        WeeklyXpChart(dayData = weeklyData)
                    }
                }
            }

            // Social, Tests & Admin Row
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickActionTile("Circles", "મિત્રો", Icons.Rounded.Groups, SuccessGreen, Modifier.weight(1f)) {
                        onOpenRoute("circles")
                    }
                    QuickActionTile("Badges (${achievements.size})", "સિદ્ધિઓ", Icons.Rounded.EmojiEvents, SaffronSecondary, Modifier.weight(1f)) {
                        onOpenRoute("achievements")
                    }
                    QuickActionTile("Ranks", "રેન્કિંગ", Icons.Rounded.Leaderboard, IndigoTertiary, Modifier.weight(1f)) {
                        onOpenRoute("leaderboard")
                    }
                    QuickActionTile("Tests", "કસોટી", Icons.Rounded.Assignment, HeartCoral, Modifier.weight(1f)) {
                        onOpenRoute("assessments")
                    }
                }
            }

            if (isAdmin) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenRoute("admin") }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Open Admin Console",
                                fontFamily = FredokaDisplay,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }

    if (showMoodPreview) {
        AlertDialog(
            onDismissRequest = { showMoodPreview = false },
            title = {
                Text("Logo Streak Moods", fontFamily = FredokaDisplay, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Your dynamic English Yatra logo automatically changes colors, expression, and animation with your streak!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                AppLogoBadge(size = 46.dp, cornerRadius = 14.dp, mood = m)
                                Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = if (m == logoMood) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showMoodPreview = false
                    onOpenRoute("settings")
                }) {
                    Text("Streak Alerts")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMoodPreview = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitleGu: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val tileInteraction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = tileInteraction,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)),
        shadowElevation = 1.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .tactilePressScale(tileInteraction, pressedScale = 0.94f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 13.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(21.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(
                title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            GujaratiText(subtitleGu, fontSize = 10.sp, maxLines = 1)
        }
    }
}
