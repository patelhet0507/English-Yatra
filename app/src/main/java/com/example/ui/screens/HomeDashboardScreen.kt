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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AppUpdateManager
import com.example.core.DateUtils
import com.example.core.LocalLearningStore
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
import com.example.ui.components.YatraBannerTone
import com.example.ui.components.YatraCircularIconButton
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraAnimatedCountText
import com.example.ui.components.YatraFlipCard
import com.example.ui.components.YatraGuideMascot
import com.example.ui.components.YatraRouteBackdrop
import com.example.ui.components.YatraModalDialog
import com.example.ui.components.YatraModalVariant
import com.example.ui.components.YatraNoticeBanner
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraRouteRule
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.computeStreakLogoMood
import com.example.ui.components.streakMoodBadgeText
import com.example.ui.components.streakMoodContentDescription
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.ReadingSerif
import com.example.ui.theme.TabularMetricStyle
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraElevation
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraMotionTokens
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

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
    val todayLabel = remember {
        SimpleDateFormat("EEEE, d MMMM", Locale.ENGLISH).format(Date())
    }
    val firstName = remember(profile.displayName) { profile.displayName.substringBefore(' ').ifBlank { "Traveller" } }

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
    var showWarmupDialog by remember { mutableStateOf(false) }
    val recentMistakes = remember(profile.lastActiveDate, profile.xp) {
        LocalLearningStore.getRecentMistakes(context)
    }
    // Hero parallax: journal drifts at a fraction of scroll rate (draw-phase
    // read inside graphicsLayer — scrolling never recomposes the hero).
    val homeListState = rememberLazyListState()
    val heroScrollPx by remember(homeListState) {
        derivedStateOf { homeListState.firstVisibleItemScrollOffset.toFloat() }
    }

    YatraAtmosphericBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            YatraRouteBackdrop(modifier = Modifier.fillMaxSize())
            val isWide = maxWidth >= 720.dp
            LazyColumn(
                state = homeListState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = if (isWide) YatraLayout.maxWideWidth else YatraLayout.maxContentWidth),
                contentPadding = PaddingValues(horizontal = YatraLayout.screenHorizontal, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(26.dp)
            ) {
                // ── 1. Masthead & personal greeting ──────────────────────────────
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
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
                                    .clip(RoundedCornerShape(YatraRadius.chip))
                                    .tactilePressScale(logoInteraction, pressedScale = 0.98f)
                                    .clickable(interactionSource = logoInteraction, indication = null) { showMoodPreview = true }
                                    .testTag("home_mood_logo")
                            ) {
                                AppLogoBadge(size = 38.dp, cornerRadius = 11.dp, mood = logoMood)
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        text = "English Yatra",
                                        fontFamily = EditorialSerif,
                                        fontSize = 21.sp,
                                        lineHeight = 24.sp,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = streakMoodBadgeText(logoMood).uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 9.5.sp,
                                        letterSpacing = 1.1.sp,
                                        color = when (logoMood) {
                                            StreakLogoMood.URGENT -> YatraColors.destructive
                                            StreakLogoMood.WORRIED -> MaterialTheme.colorScheme.secondary
                                            else -> YatraColors.onSurfaceMuted
                                        },
                                        maxLines = 1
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
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    containerColor = YatraColors.mutedSurface,
                                    borderColor = YatraColors.hairlineBorder,
                                    iconSize = 19.dp,
                                    modifier = Modifier.testTag("home_shop_button")
                                )
                                YatraCircularIconButton(
                                    icon = Icons.Outlined.Notifications,
                                    contentDescription = streakMoodContentDescription(logoMood, profile.streakDays),
                                    onClick = { onOpenRoute("settings") },
                                    tint = when (logoMood) {
                                        StreakLogoMood.URGENT -> YatraColors.destructive
                                        StreakLogoMood.WORRIED -> MaterialTheme.colorScheme.secondary
                                        else -> MaterialTheme.colorScheme.onSurface
                                    },
                                    containerColor = YatraColors.mutedSurface,
                                    borderColor = YatraColors.hairlineBorder,
                                    iconSize = 19.dp,
                                    modifier = Modifier.testTag("home_alerts_button")
                                )
                            }
                        }

                        YatraRouteRule(modifier = Modifier.padding(top = 2.dp))

                        // Editorial greeting
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(YatraRadius.chip))
                                .clickable { onOpenRoute("settings") }
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                YatraEyebrow("$todayLabel  ·  ${currentLevelInfo.code}")
                                Text(
                                    text = "$greetingWord, $firstName.",
                                    fontFamily = EditorialSerif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 34.sp,
                                    lineHeight = 41.sp,
                                    letterSpacing = 0.4.sp,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                GujaratiText(
                                    text = "આજે શાંતિથી થોડું થોડું શીખીએ — ${currentLevelInfo.titleGu}",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            YatraGuideMascot(
                                size = 52.dp,
                                onTap = { onOpenRoute("settings") }
                            )
                            Spacer(Modifier.width(10.dp))
                            UserAvatar(
                                photoUrl = profile.photoUrl,
                                emoji = profile.avatarEmoji,
                                frameId = profile.equippedFrame,
                                size = 50.dp,
                                contentDescription = "Your Google profile picture"
                            )
                        }
                    }
                }

                // ── Streak reminder & update notices ─────────────────────────────
                if (logoMood == StreakLogoMood.URGENT || logoMood == StreakLogoMood.WORRIED) {
                    item {
                        val hoursLeft = (24 - Calendar.getInstance().get(Calendar.HOUR_OF_DAY)).coerceAtLeast(1)
                        val urgent = logoMood == StreakLogoMood.URGENT
                        YatraNoticeBanner(
                            eyebrow = if (urgent) "Streak at risk" else "Daily rhythm",
                            title = if (urgent) {
                                "About ${hoursLeft}h left to keep your streak"
                            } else {
                                "A calm 5-minute lesson keeps your ${profile.streakDays}-day streak"
                            },
                            message = "એક નાનો પાઠ પૂરો કરીને સ્ટ્રીક જાળવો",
                            icon = Icons.Outlined.Notifications,
                            tone = if (urgent) YatraBannerTone.DANGER else YatraBannerTone.WARM,
                            actionLabel = "Resume",
                            onClick = { onContinueLesson(nextLesson) },
                            modifier = Modifier.testTag("streak_mood_banner")
                        )
                    }
                }

                if (showUpdateBanner && updateConfig != null) {
                    item {
                        val isBuild = AppUpdateManager.isBuildUpdateAvailable(updateConfig)
                        YatraNoticeBanner(
                            eyebrow = if (isBuild) "New release" else "Live sync",
                            title = if (isBuild) "Update v${updateConfig.latestVersionName} available" else "New lesson update ready",
                            message = updateConfig.titleGu.ifBlank { "નવું અપડેટ મેળવવા અહીં ટૅપ કરો" },
                            icon = Icons.Outlined.SystemUpdate,
                            tone = YatraBannerTone.WARM,
                            actionLabel = "Update",
                            onClick = onOpenUpdate,
                            modifier = Modifier.testTag("home_update_banner")
                        )
                    }
                }

                // ── 2. Today's dispatch (hero) + passport metrics ───────────────
                item {
                    StaggeredEntrance(index = 0) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            DimensionalTiltSurface(
                                shape = RoundedCornerShape(YatraRadius.hero),
                                elevation = YatraElevation.hero,
                                maxTiltDegrees = 4f,
                                onClick = { onContinueLesson(nextLesson) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val heroText = YatraColors.onHeroSurface
                                val heroMuted = YatraColors.onHeroSurfaceMuted
                                // Restrained 3D journal tucked into the top-right of the cover,
                                // drifting at half scroll rate (parallax, draw-phase only)
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 14.dp, end = 10.dp)
                                        .graphicsLayer {
                                            translationY = (heroScrollPx * 0.06f)
                                                .coerceIn(0f, YatraMotionTokens.HeroParallaxRange * density * 0.5f)
                                        }
                                ) {
                                    OpenJournal3D(
                                        openProgress = 0.94f,
                                        size = 104.dp,
                                        pageColor = YatraColors.onHeroSurface.copy(alpha = 0.14f),
                                        accentColor = YatraColors.heroAccent.copy(alpha = 0.55f),
                                        ambientTiltDegrees = -10f
                                    )
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 22.dp, vertical = 22.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "TODAY'S DISPATCH",
                                            style = MaterialTheme.typography.labelSmall,
                                            letterSpacing = 1.5.sp,
                                            color = YatraColors.heroAccent
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = nextLesson.title,
                                            fontFamily = EditorialSerif,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 28.sp,
                                            lineHeight = 34.sp,
                                            letterSpacing = 0.38.sp,
                                            color = heroText,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(end = 84.dp)
                                        )
                                        GujaratiText(
                                            text = nextLesson.titleGu,
                                            color = heroText.copy(alpha = 0.80f),
                                            fontSize = 13.5.sp
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "Level ${nextLesson.levelIndex}  ·  $currentLevelCompletedCount of ${currentLevelLessons.size} lessons  ·  +${nextLesson.xpReward} XP",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = heroMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(1.dp)
                                            .background(heroText.copy(alpha = 0.14f))
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        DailyGoalRing(
                                            progress = dailyRatio,
                                            dailyXp = dailyXp,
                                            goalXp = goalXp,
                                            trackColor = heroText.copy(alpha = 0.14f),
                                            progressColor = YatraColors.heroAccent,
                                            textColor = heroText,
                                            subtextColor = heroMuted,
                                            size = 82.dp
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = if (dailyRatio >= 1f) "Daily goal complete" else "Daily goal in progress",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = heroText
                                            )
                                            Text(
                                                text = "$dailyXp of $goalXp XP earned today",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = heroMuted
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            YatraAccentButton(
                                                text = "Continue learning  ·  +${nextLesson.xpReward} XP",
                                                onClick = { onContinueLesson(nextLesson) },
                                                leadingIcon = Icons.Rounded.PlayArrow,
                                                height = YatraLayout.buttonHeightCompact,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("continue_learning_button")
                                            )
                                        }
                                    }
                                }
                            }

                            // Passport metrics strip (streak · XP · gems · hearts)
                            // Intentional overlap: the strip straddles the hero's
                            // bottom edge (visual offset only; layout stays put).
                            GamificationStatsStrip(
                                streakDays = profile.streakDays,
                                xp = profile.xp,
                                gems = profile.gems,
                                hearts = profile.hearts,
                                onStreakClick = { onOpenRoute("settings") },
                                onGemsClick = { onOpenRoute("shop") },
                                onHeartsClick = onRefillHearts,
                                modifier = Modifier.offset(y = (-18).dp)
                            )
                        }
                    }
                }

                // ── 2b. 2-Minute Weak-Spot Smart Warmup ──────────────────────────
                item {
                    Surface(
                        onClick = { showWarmupDialog = true },
                        shape = RoundedCornerShape(YatraRadius.card),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(YatraStroke.hairline, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_smart_warmup_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(YatraRadius.stamp))
                                    .background(YatraColors.clayWash),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = "2-Minute Smart Warmup",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                YatraEyebrow("2-min Smart Warmup")
                                Text(
                                    text = if (recentMistakes.isNotEmpty()) {
                                        "Review ${recentMistakes.size} saved mistake${if (recentMistakes.size == 1) "" else "s"} + speak"
                                    } else {
                                        "Quick word + live speaking starter"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                GujaratiText(
                                    text = "તમારી નબળી જગ્યાઓ માટે ઝડપી 2 મિનિટનું વોર્મ-અપ",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Open Smart Warmup",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // ── 3. Word of the day + weekly log ──────────────────────────────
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

                // ── 4. Today's rhythm — numbered editorial ledger ───────────────
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        SectionHeader(
                            title = "Today's rhythm",
                            subtitleGu = "આજના નાના પડકારો પૂરા કરો",
                            eyebrow = "Daily ledger"
                        )
                        Spacer(Modifier.height(4.dp))
                        dailyChallenges.forEachIndexed { idx, challenge ->
                            val done = challenge.progress >= challenge.target
                            val rowInteraction = remember(challenge.title) { MutableInteractionSource() }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenTab(challenge.routeHint) }
                                    .padding(vertical = 13.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = (idx + 1).toString().padStart(2, '0'),
                                        fontFamily = EditorialSerif,
                                        fontSize = 21.sp,
                                        color = if (done) YatraColors.success else MaterialTheme.colorScheme.secondary
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                        Text(
                                            challenge.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        GujaratiText(challenge.gujaratiTitle, fontSize = 12.sp, maxLines = 1)
                                    }
                                    if (done) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.CheckCircle,
                                                contentDescription = "Challenge complete",
                                                tint = YatraColors.success,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                "Done",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = YatraColors.success
                                            )
                                        }
                                    } else {
                                        Text(
                                            "+${challenge.xpReward} XP",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.secondary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.padding(start = 34.dp)
                                ) {
                                    AnimatedProgressBar(
                                        progress = (challenge.progress.toFloat() / challenge.target.coerceAtLeast(1)).coerceIn(0f, 1f),
                                        modifier = Modifier.weight(1f),
                                        height = 4.dp,
                                        color = if (done) YatraColors.success else YatraColors.learningProgress,
                                        trackColor = YatraColors.learningTrack
                                    )
                                    Text(
                                        "${challenge.progress}/${challenge.target}",
                                        style = TabularMetricStyle,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (idx < dailyChallenges.lastIndex) {
                                HorizontalDivider(color = YatraColors.hairlineBorder, modifier = Modifier.padding(start = 34.dp))
                            }
                        }
                    }
                }

                // ── 5. Practice studio — horizontal "field notes" cards ─────────
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        SectionHeader(
                            title = "Practice studio",
                            subtitleGu = "વાર્તાઓ, AI રોલપ્લે અને બોલવાનો અભ્યાસ",
                            eyebrow = "Beyond lessons",
                            actionLabel = "All tools",
                            onAction = { onOpenTab("more") }
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(end = 4.dp)
                        ) {
                            items(studioFeatures, key = { it.route }) { feature ->
                                val accent = when (feature.tone) {
                                    "clay" -> MaterialTheme.colorScheme.secondary
                                    "teal" -> MaterialTheme.colorScheme.tertiary
                                    else -> MaterialTheme.colorScheme.primary
                                }
                                val wash = when (feature.tone) {
                                    "clay" -> YatraColors.clayWash
                                    "teal" -> YatraColors.tealWash
                                    else -> YatraColors.sageWash
                                }
                                val studioInteraction = remember(feature.route) { MutableInteractionSource() }
                                Surface(
                                    onClick = { onOpenRoute(feature.route) },
                                    interactionSource = studioInteraction,
                                    shape = RoundedCornerShape(YatraRadius.card),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                                    shadowElevation = 0.dp,
                                    modifier = Modifier
                                        .width(166.dp)
                                        .height(136.dp)
                                        .tactilePressScale(studioInteraction, pressedScale = 0.96f)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(RoundedCornerShape(YatraRadius.stamp))
                                                    .background(wash),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = feature.icon,
                                                    contentDescription = null,
                                                    tint = accent,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Icon(
                                                Icons.AutoMirrored.Rounded.ArrowForward,
                                                contentDescription = null,
                                                tint = YatraColors.onSurfaceMuted,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = feature.title,
                                                fontFamily = EditorialSerif,
                                                fontSize = 19.sp,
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

                // ── 6. Recommended next lessons — "ticket" cards ────────────────
                if (recommended.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            SectionHeader(
                                title = "Up next on your path",
                                subtitleGu = "ભલામણ કરેલ આગળના પાઠ",
                                eyebrow = "The route ahead",
                                actionLabel = "Full path",
                                onAction = { onOpenTab("learn") }
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(end = 4.dp)
                            ) {
                                items(recommended, key = { it.id }) { lesson ->
                                    val recInteraction = remember(lesson.id) { MutableInteractionSource() }
                                    Surface(
                                        onClick = { onContinueLesson(lesson) },
                                        interactionSource = recInteraction,
                                        shape = RoundedCornerShape(YatraRadius.card),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                                        shadowElevation = 0.dp,
                                        modifier = Modifier
                                            .width(224.dp)
                                            .tactilePressScale(recInteraction, pressedScale = 0.98f)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    "LEVEL ${lesson.levelIndex.toString().padStart(2, '0')}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    letterSpacing = 1.1.sp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    "+${lesson.xpReward} XP",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.secondary,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                            Text(
                                                lesson.title,
                                                fontFamily = EditorialSerif,
                                                fontSize = 21.sp,
                                                lineHeight = 25.sp,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            GujaratiText(lesson.titleGu, fontSize = 12.sp, maxLines = 1)
                                            HorizontalDivider(color = YatraColors.hairlineBorder.copy(alpha = 0.7f))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    "Begin lesson",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .size(26.dp)
                                                        .clip(CircleShape)
                                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        Icons.AutoMirrored.Rounded.ArrowForward,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(14.dp)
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

                // ── 7. Weekly log (phone stack) ─────────────────────────────────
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

                // ── 8. Passport shortcuts ───────────────────────────────────────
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
                            QuickActionCell("Badges", "${achievements.size} unlocked", Icons.Outlined.EmojiEvents, Modifier.weight(1f)) {
                                onOpenRoute("achievements")
                            }
                            QuickCellDivider()
                            QuickActionCell("Ranks", "લીડરબોર્ડ", Icons.Outlined.Leaderboard, Modifier.weight(1f)) {
                                onOpenRoute("leaderboard")
                            }
                            QuickCellDivider()
                            QuickActionCell("Tests", "કસોટી", Icons.Outlined.Assignment, Modifier.weight(1f)) {
                                onOpenRoute("assessments")
                            }
                        }
                    }
                }

                // ── Admin console (role-gated) ──────────────────────────────────
                if (isAdmin) {
                    item {
                        val adminInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = { onOpenRoute("admin") },
                            interactionSource = adminInteraction,
                            shape = RoundedCornerShape(YatraRadius.card),
                            color = YatraColors.mutedSurface,
                            border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .tactilePressScale(adminInteraction, pressedScale = 0.985f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "Admin Console",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        "Publish lessons, notifications & overrides",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // ── Colophon ────────────────────────────────────────────────────
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        YatraRouteRule(modifier = Modifier.width(120.dp))
                        Text(
                            text = "ENGLISH YATRA  ·  THE ALMANAC EDITION  ·  v${AppUpdateManager.installedVersionName}",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            letterSpacing = 1.sp,
                            color = YatraColors.onSurfaceMuted
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                }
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
            badgeText = "ENGLISH YATRA EMBLEM",
            confirmText = "Reminder Settings",
            onConfirm = {
                showMoodPreview = false
                onOpenRoute("settings")
            },
            dismissText = "Close",
            onDismissAction = { showMoodPreview = false }
        ) {
            Text(
                text = "Your open-journal emblem subtly reflects your daily study rhythm — deep pine when on track, warm bronze in the evening.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Surface(
                shape = RoundedCornerShape(YatraRadius.field),
                color = YatraColors.mutedSurface,
                border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 14.dp),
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
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            AppLogoBadge(size = 42.dp, cornerRadius = 12.dp, mood = m)
                            Text(
                                label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (m == logoMood) FontWeight.Bold else FontWeight.Normal,
                                color = if (m == logoMood) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showWarmupDialog) {
        YatraModalDialog(
            onDismissRequest = { showWarmupDialog = false },
            title = "2-Minute Smart Warmup",
            subtitleGu = "ઝડપી પુનરાવર્તન અને બોલવાની શરૂઆત",
            variant = YatraModalVariant.LEARNING_TIP,
            icon = Icons.Outlined.AutoAwesome,
            badgeText = "PERSONALIZED WARMUP",
            confirmText = "Start Live Voice",
            onConfirm = {
                showWarmupDialog = false
                onOpenRoute("live_voice")
            },
            dismissText = "Close",
            onDismissAction = { showWarmupDialog = false }
        ) {
            Surface(
                shape = RoundedCornerShape(YatraRadius.field),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(YatraStroke.hairline, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    YatraEyebrow("Today's focus word", color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "\"${wordOfDay.word}\" · ${wordOfDay.gujarati}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Try using it once in a spoken sentence!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (recentMistakes.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(YatraRadius.field),
                    color = YatraColors.mutedSurface,
                    border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        YatraEyebrow("Recent spots to tighten")
                        recentMistakes.take(3).forEach { note ->
                            Text(
                                text = "• $note",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                YatraSecondaryButton(
                    text = "Vocab Review",
                    onClick = {
                        showWarmupDialog = false
                        onOpenTab("vocab")
                    },
                    modifier = Modifier.weight(1f).testTag("warmup_vocab_button")
                )
                YatraSecondaryButton(
                    text = "Mistakes Clinic",
                    onClick = {
                        showWarmupDialog = false
                        onOpenRoute("clinic")
                    },
                    modifier = Modifier.weight(1f).testTag("warmup_clinic_button")
                )
            }
        }
    }
}

/**
 * "Lexicon entry" card: an editorial dictionary slip rendered on a warm clay wash.
 */
@Composable
private fun WordOfTheDayFeature(
    wordOfDay: VocabWord,
    onSpeak: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(YatraRadius.hero),
        color = YatraColors.clayWash,
        border = BorderStroke(YatraStroke.hairline, MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f)),
        shadowElevation = 0.dp,
        modifier = modifier
    ) {
        YatraFlipCard(
            modifier = Modifier.fillMaxWidth(),
            frontLabel = "Showing word of the day. Tap the card to see the meaning.",
            backLabel = "Showing meaning and example. Tap the card to flip back.",
            front = {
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
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    YatraEyebrow("Word of the day", markerColor = MaterialTheme.colorScheme.secondary)
                    GujaratiText(
                        text = "આજનો શબ્દ",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SpeakerIconButton(
                    onClick = onSpeak,
                    contentDescription = "Listen to word of the day",
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = wordOfDay.word,
                fontFamily = EditorialSerif,
                fontSize = 36.sp,
                lineHeight = 40.sp,
                letterSpacing = (-0.3).sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "/${wordOfDay.pronunciation}/",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(14.dp))
            GujaratiText(
                text = "અર્થ જોવા કાર્ડને ટેપ કરો · Tap card to reveal meaning",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        }, back = {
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
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    YatraEyebrow("Meaning", markerColor = MaterialTheme.colorScheme.secondary)
                    GujaratiText(
                        text = "અર્થ અને ઉદાહરણ",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SpeakerIconButton(
                    onClick = onSpeak,
                    contentDescription = "Listen to word of the day",
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
            Spacer(Modifier.height(4.dp))
            GujaratiText(
                text = wordOfDay.gujarati,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 21.sp
            )
            Text(
                text = wordOfDay.word,
                fontFamily = EditorialSerif,
                fontSize = 20.sp,
                lineHeight = 25.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.20f))
            Spacer(Modifier.height(6.dp))
            Text(
                text = "“${wordOfDay.exampleEn}”",
                fontFamily = ReadingSerif,
                fontSize = 15.sp,
                lineHeight = 23.sp,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurface
            )
            GujaratiText(
                wordOfDay.exampleGu,
                fontSize = 12.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        })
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            SectionHeader(
                title = "This week",
                eyebrow = "Weekly log",
                actionLabel = "Details",
                onAction = onOpenAnalytics
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                WeeklyMetric(value = "$weeklyXpTotal", countValue = weeklyXpTotal, label = "XP earned", modifier = Modifier.weight(1f))
                WeeklyMetric(value = "$weeklyActiveDays/7", countValue = weeklyActiveDays.toLong(), countSuffix = "/7", label = "Active days", modifier = Modifier.weight(1f))
                WeeklyMetric(
                    value = if (weeklyActiveDays > 0) "${weeklyXpTotal / weeklyActiveDays}" else "0",
                    countValue = if (weeklyActiveDays > 0) weeklyXpTotal / weeklyActiveDays else 0L,
                    label = "Avg / active day",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(14.dp))
            WeeklyXpChart(dayData = weeklyData)
        }
    }
}

@Composable
private fun WeeklyMetric(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    countValue: Long? = null,
    countSuffix: String = ""
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(1.dp)) {
        if (countValue != null) {
            YatraAnimatedCountText(
                value = countValue,
                suffix = countSuffix,
                serif = true,
                fontSize = 25.sp,
                lineHeight = 28.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        } else {
            Text(
                text = value,
                fontFamily = EditorialSerif,
                fontSize = 25.sp,
                lineHeight = 28.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp,
            letterSpacing = 0.8.sp,
            color = YatraColors.onSurfaceMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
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
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(vertical = 15.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(YatraRadius.chip))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(19.dp)
            )
        }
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
            fontSize = 9.5.sp,
            letterSpacing = 0.4.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
