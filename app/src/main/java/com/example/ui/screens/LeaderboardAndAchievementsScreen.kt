package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.AssessmentsAndBadgesData
import com.example.data.model.AchievementDef
import com.example.data.model.AchievementMetric
import com.example.data.model.LeaderboardEntry
import com.example.data.model.UnlockedAchievement
import com.example.data.model.UserProfile
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.DimensionalTrophyMedallion
import com.example.ui.components.GujaratiText
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraCard
import com.example.ui.components.YatraEmptyState
import com.example.ui.components.YatraMotion
import com.example.ui.components.YatraTopBar
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TabularMetricStyle
import com.example.ui.theme.XpGold
import com.example.ui.theme.YatraLayout

@Composable
fun LeaderboardScreen(
    entries: List<LeaderboardEntry>,
    currentUserId: String,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var activeTab by remember { mutableIntStateOf(0) } // 0: Weekly, 1: Monthly, 2: Global
    val reducedMotion = rememberPrefersReducedMotion()

    val sortedEntries = remember(entries, activeTab) {
        when (activeTab) {
            0 -> entries.sortedByDescending { it.weeklyXp }
            1 -> entries.sortedByDescending { it.monthlyXp }
            else -> entries.sortedByDescending { it.xp }
        }
    }

    YatraAtmosphericBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            YatraTopBar(
                title = "Leaderboard",
                subtitleGu = "ગુજરાત અને વિશ્વના વિદ્યાર્થીઓ",
                onBack = onBack,
                backTestTag = "leaderboard_back_button",
                leadingIcon = Icons.Rounded.Leaderboard
            )

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = YatraLayout.maxContentWidth)
                        .fillMaxSize()
                ) {
                    TabRow(
                        selectedTabIndex = activeTab,
                        containerColor = Color.Transparent
                    ) {
                        Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Weekly", fontWeight = FontWeight.SemiBold) })
                        Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Monthly", fontWeight = FontWeight.SemiBold) })
                        Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text("Global", fontWeight = FontWeight.SemiBold) })
                    }

                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = {
                        if (reducedMotion) {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        } else {
                            fadeIn(tween(YatraMotion.DurationFast)) togetherWith fadeOut(tween(YatraMotion.DurationFast))
                        }
                    },
                    label = "leaderboard_tab_content",
                    modifier = Modifier.fillMaxSize()
                ) { tabIdx ->
                    if (sortedEntries.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            YatraEmptyState(
                                icon = Icons.Rounded.EmojiEvents,
                                title = "Be the first on the board!",
                                subtitleGu = "પાઠ પૂર્ણ કરો અને XP મેળવીને ટોચ પર આવો!"
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            itemsIndexed(sortedEntries, key = { idx, it -> "${tabIdx}_${it.userId.ifBlank { "row_$idx" }}" }) { idx, entry ->
                                val rank = idx + 1
                                val isMe = entry.userId == currentUserId
                                val displayedXp = when (tabIdx) {
                                    0 -> entry.weeklyXp
                                    1 -> entry.monthlyXp
                                    else -> entry.xp
                                }
                                val rankBadge = when (rank) {
                                    1 -> "🥇"
                                    2 -> "🥈"
                                    3 -> "🥉"
                                    else -> "#$rank"
                                }

                                val cardContainer = when {
                                    isMe -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                    rank == 1 -> XpGold.copy(alpha = 0.12f)
                                    else -> MaterialTheme.colorScheme.surface
                                }
                                val cardBorder = when {
                                    isMe -> MaterialTheme.colorScheme.primary
                                    rank == 1 -> XpGold.copy(alpha = 0.65f)
                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.72f)
                                }

                                YatraCard(
                                    shape = RoundedCornerShape(18.dp),
                                    containerColor = cardContainer,
                                    borderColor = cardBorder,
                                    borderWidth = if (isMe || rank == 1) 1.5.dp else 1.dp,
                                    shadowElevation = 0.dp,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = rankBadge,
                                            style = TabularMetricStyle,
                                            fontSize = if (rank <= 3) 22.sp else 15.sp,
                                            modifier = Modifier.width(40.dp)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.secondaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(entry.avatarEmoji.ifBlank { "🦚" }, fontSize = 20.sp)
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = entry.displayName.ifBlank { "Learner" } + if (isMe) " (You)" else "",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    "Level ${entry.currentLevel}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        Icons.Rounded.LocalFireDepartment,
                                                        contentDescription = null,
                                                        tint = SaffronSecondary,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Text("${entry.streakDays}d", style = MaterialTheme.typography.labelSmall)
                                                }
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.Star, contentDescription = null, tint = XpGold, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(3.dp))
                                            Text(
                                                text = "$displayedXp",
                                                style = TabularMetricStyle,
                                                fontSize = 16.sp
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
    }
}

@Composable
fun AchievementsScreen(
    profile: UserProfile?,
    unlocked: List<UnlockedAchievement>,
    perfectLessonsCount: Int,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val unlockedIds = remember(unlocked) { unlocked.map { it.achievementId }.toSet() }

    YatraAtmosphericBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            YatraTopBar(
                title = "Achievements & Badges",
                subtitleGu = "${unlockedIds.size} / ${AssessmentsAndBadgesData.achievements.size} બેજ અનલોક થયા",
                onBack = onBack,
                backTestTag = "achievements_back_button",
                leadingIcon = Icons.Rounded.EmojiEvents
            )

            BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                val useTwoCol = maxWidth >= 680.dp
                val allBadges = AssessmentsAndBadgesData.achievements
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = if (useTwoCol) YatraLayout.maxWideWidth else YatraLayout.maxContentWidth),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (useTwoCol) {
                        val pairs = allBadges.chunked(2)
                        items(pairs, key = { row -> row.joinToString("_") { it.id } }) { rowBadges ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowBadges.forEach { badge ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        AchievementBadgeCard(
                                            badge = badge,
                                            isUnlocked = badge.id in unlockedIds,
                                            profile = profile,
                                            perfectLessonsCount = perfectLessonsCount
                                        )
                                    }
                                }
                                if (rowBadges.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    } else {
                        items(allBadges, key = { it.id }) { badge ->
                            AchievementBadgeCard(
                                badge = badge,
                                isUnlocked = badge.id in unlockedIds,
                                profile = profile,
                                perfectLessonsCount = perfectLessonsCount
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementBadgeCard(
    badge: AchievementDef,
    isUnlocked: Boolean,
    profile: UserProfile?,
    perfectLessonsCount: Int
) {
    val currentValue = when (badge.metric) {
        AchievementMetric.LESSONS_COMPLETED -> (profile?.lessonsCompleted ?: 0L).toInt()
        AchievementMetric.WORDS_LEARNED -> (profile?.wordsLearned ?: 0L).toInt()
        AchievementMetric.STREAK_DAYS -> (profile?.streakDays ?: 0L).toInt()
        AchievementMetric.TOTAL_XP -> (profile?.xp ?: 0L).toInt()
        AchievementMetric.LEVEL_REACHED -> (profile?.currentLevel ?: 0L).toInt()
        AchievementMetric.PERFECT_LESSONS -> perfectLessonsCount
    }
    val progress = (currentValue.toFloat() / badge.targetValue.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    YatraCard(
        containerColor = if (isUnlocked) SuccessContainer else MaterialTheme.colorScheme.surface,
        borderColor = if (isUnlocked) SuccessGreen.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.72f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DimensionalTrophyMedallion(
                emoji = badge.emoji,
                unlocked = isUnlocked,
                size = 58.dp,
                interactive = isUnlocked
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        badge.title,
                        fontFamily = FredokaDisplay,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    if (isUnlocked) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Unlocked", tint = SuccessGreen, modifier = Modifier.size(20.dp))
                    } else {
                        Text("+${badge.xpBonus} XP", style = MaterialTheme.typography.labelMedium, color = XpGold, fontWeight = FontWeight.Bold)
                    }
                }
                GujaratiText(badge.gujaratiTitle, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                Text(badge.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(2.dp))
                AnimatedProgressBar(
                    progress = if (isUnlocked) 1f else progress,
                    height = 7.dp,
                    color = if (isUnlocked) SuccessGreen else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${minOf(currentValue, badge.targetValue)} / ${badge.targetValue}",
                        style = TabularMetricStyle,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isUnlocked) {
                        Text(
                            text = "Drag medal to tilt",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                        )
                    }
                }
            }
        }
    }
}
