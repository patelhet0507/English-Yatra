package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.AssessmentsAndBadgesData
import com.example.data.model.AchievementMetric
import com.example.data.model.LeaderboardEntry
import com.example.data.model.UnlockedAchievement
import com.example.data.model.UserProfile
import com.example.ui.components.GujaratiText
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.XpGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(
    entries: List<LeaderboardEntry>,
    currentUserId: String,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var activeTab by remember { mutableIntStateOf(0) } // 0: Weekly, 1: Monthly, 2: Global

    val sortedEntries = remember(entries, activeTab) {
        when (activeTab) {
            0 -> entries.sortedByDescending { it.weeklyXp }
            1 -> entries.sortedByDescending { it.monthlyXp }
            else -> entries.sortedByDescending { it.xp }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("Leaderboard", fontFamily = FredokaDisplay, fontWeight = FontWeight.Bold)
                    GujaratiText("ગુજરાત અને વિશ્વના વિદ્યાર્થીઓ", fontSize = 12.sp)
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("leaderboard_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            }
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp).fillMaxSize()) {
                TabRow(selectedTabIndex = activeTab) {
                    Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Weekly") })
                    Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Monthly") })
                    Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text("Global") })
                }

                if (sortedEntries.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = XpGold, modifier = Modifier.size(56.dp))
                            Text("Be the first on the board!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            GujaratiText("પાઠ પૂર્ણ કરો અને XP મેળવીને ટોચ પર આવો!")
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(sortedEntries, key = { idx, it -> it.userId.ifBlank { "row_$idx" } }) { idx, entry ->
                            val rank = idx + 1
                            val isMe = entry.userId == currentUserId
                            val displayedXp = when (activeTab) {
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

                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (isMe) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f) else MaterialTheme.colorScheme.surface,
                                tonalElevation = if (isMe) 2.dp else 1.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(
                                        if (isMe) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(18.dp))
                                        else Modifier
                                    )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = rankBadge,
                                        fontFamily = FredokaDisplay,
                                        fontSize = if (rank <= 3) 22.sp else 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.width(38.dp)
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
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text("Level ${entry.currentLevel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = SaffronSecondary, modifier = Modifier.size(14.dp))
                                                Text("${entry.streakDays}d", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Star, contentDescription = null, tint = XpGold, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text(
                                            text = "$displayedXp",
                                            fontFamily = FredokaDisplay,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsScreen(
    profile: UserProfile?,
    unlocked: List<UnlockedAchievement>,
    perfectLessonsCount: Int,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val unlockedIds = remember(unlocked) { unlocked.map { it.achievementId }.toSet() }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("Achievements & Badges", fontFamily = FredokaDisplay, fontWeight = FontWeight.Bold)
                    GujaratiText("${unlockedIds.size} / ${AssessmentsAndBadgesData.achievements.size} બેજ અનલોક થયા", fontSize = 12.sp)
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("achievements_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            }
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(AssessmentsAndBadgesData.achievements, key = { it.id }) { badge ->
                    val isUnlocked = badge.id in unlockedIds
                    val currentValue = when (badge.metric) {
                        AchievementMetric.LESSONS_COMPLETED -> (profile?.lessonsCompleted ?: 0L).toInt()
                        AchievementMetric.WORDS_LEARNED -> (profile?.wordsLearned ?: 0L).toInt()
                        AchievementMetric.STREAK_DAYS -> (profile?.streakDays ?: 0L).toInt()
                        AchievementMetric.TOTAL_XP -> (profile?.xp ?: 0L).toInt()
                        AchievementMetric.LEVEL_REACHED -> (profile?.currentLevel ?: 0L).toInt()
                        AchievementMetric.PERFECT_LESSONS -> perfectLessonsCount
                    }
                    val progress = (currentValue.toFloat() / badge.targetValue.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isUnlocked) SuccessContainer else MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isUnlocked) XpGold.copy(alpha = 0.25f)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(badge.emoji, fontSize = 26.sp)
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(badge.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    if (isUnlocked) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Unlocked", tint = SuccessGreen, modifier = Modifier.size(20.dp))
                                    } else {
                                        Text("+${badge.xpBonus} XP", style = MaterialTheme.typography.labelMedium, color = XpGold, fontWeight = FontWeight.Bold)
                                    }
                                }
                                GujaratiText(badge.gujaratiTitle, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                                Text(badge.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(2.dp))
                                LinearProgressIndicator(
                                    progress = { if (isUnlocked) 1f else progress },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50))
                                )
                                Text(
                                    text = "${minOf(currentValue, badge.targetValue)} / ${badge.targetValue}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
