package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.AssessmentsAndBadgesData
import com.example.data.curriculum.LeagueTier
import com.example.data.curriculum.LearningHubCatalog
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
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraMotion
import com.example.ui.components.YatraSegmentedControl
import com.example.ui.components.YatraStamp
import com.example.ui.components.YatraTopBar
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.TabularMetricStyle
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke
import kotlin.math.roundToInt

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
                        .widthIn(max = YatraLayout.maxContentWidth)
                        .fillMaxSize()
                ) {
                    YatraSegmentedControl(
                        options = listOf("Weekly", "Monthly", "Global"),
                        selectedIndex = activeTab,
                        onSelect = { activeTab = it },
                        modifier = Modifier.padding(horizontal = YatraLayout.screenHorizontal, vertical = 12.dp)
                    )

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
                            val xpFor: (LeaderboardEntry) -> Long = { entry -> xpForTab(entry, tabIdx) }
                            val myIndex = sortedEntries.indexOfFirst { it.userId == currentUserId }
                            val topThree = sortedEntries.take(3)
                            val rest = sortedEntries.drop(3).mapIndexed { idx, entry -> (idx + 4) to entry }

                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = YatraLayout.screenHorizontal,
                                    end = YatraLayout.screenHorizontal,
                                    top = 4.dp,
                                    bottom = 24.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(0.dp)
                            ) {
                                if (tabIdx == 0) {
                                    item(key = "seasonal_league_card") {
                                        val myWeeklyXp = if (myIndex >= 0) sortedEntries[myIndex].weeklyXp else 0L
                                        SeasonalLeagueCard(
                                            weeklyXp = myWeeklyXp,
                                            modifier = Modifier.padding(bottom = 14.dp)
                                        )
                                    }
                                }
                                item(key = "honour_roll_header_${tabIdx}") {
                                    HonourRollHeader(
                                        tabIdx = tabIdx,
                                        total = sortedEntries.size,
                                        myRank = if (myIndex >= 0) myIndex + 1 else null,
                                        myXp = if (myIndex >= 0) xpFor(sortedEntries[myIndex]) else null
                                    )
                                }
                                item(key = "podium_${tabIdx}") {
                                    TopThreePodium(
                                        topThree = topThree,
                                        currentUserId = currentUserId,
                                        xpFor = xpFor
                                    )
                                }
                                if (rest.isNotEmpty()) {
                                    item(key = "ledger_heading_${tabIdx}") {
                                        Column(modifier = Modifier.padding(top = 20.dp)) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "RANK",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    letterSpacing = 1.1.sp,
                                                    color = YatraColors.onSurfaceMuted,
                                                    modifier = Modifier.width(42.dp)
                                                )
                                                Text(
                                                    text = "SCHOLAR",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    letterSpacing = 1.1.sp,
                                                    color = YatraColors.onSurfaceMuted,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Text(
                                                    text = "XP",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    letterSpacing = 1.1.sp,
                                                    color = YatraColors.onSurfaceMuted
                                                )
                                            }
                                            HorizontalDivider(color = YatraColors.hairlineBorder)
                                        }
                                    }
                                    items(
                                        items = rest,
                                        key = { (rank, entry) ->
                                            "${tabIdx}_${entry.userId.ifBlank { "row_${rank - 1}" }}"
                                        }
                                    ) { (rank, entry) ->
                                        LeaderboardLedgerRow(
                                            rank = rank,
                                            entry = entry,
                                            displayedXp = xpFor(entry),
                                            isMe = entry.userId == currentUserId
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

private fun xpForTab(entry: LeaderboardEntry, tabIdx: Int): Long = when (tabIdx) {
    0 -> entry.weeklyXp
    1 -> entry.monthlyXp
    else -> entry.xp
}

@Composable
private fun SeasonalLeagueCard(
    weeklyXp: Long,
    modifier: Modifier = Modifier
) {
    val currentTier: LeagueTier = remember(weeklyXp) { LearningHubCatalog.leagueForWeeklyXp(weeklyXp) }
    val nextTier: LeagueTier? = remember(currentTier) { LearningHubCatalog.nextLeague(currentTier) }
    val tierColor = Color(currentTier.colorHex)
    val progress = if (nextTier != null) {
        val span = (nextTier.minWeeklyXp - currentTier.minWeeklyXp).coerceAtLeast(1L)
        ((weeklyXp - currentTier.minWeeklyXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    } else 1f
    val xpNeeded = nextTier?.let { (it.minWeeklyXp - weeklyXp).coerceAtLeast(0L) } ?: 0L

    Surface(
        shape = RoundedCornerShape(YatraRadius.card),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(YatraStroke.hairline, tierColor.copy(alpha = 0.55f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    YatraEyebrow("Seasonal Weekly League")
                    Text(
                        text = "${currentTier.name} League",
                        fontFamily = EditorialSerif,
                        fontSize = 24.sp,
                        color = tierColor
                    )
                }
                YatraStamp(
                    text = "$weeklyXp XP",
                    containerColor = tierColor.copy(alpha = 0.14f),
                    contentColor = tierColor,
                    borderColor = tierColor.copy(alpha = 0.35f)
                )
            }

            // Tier pill ladder
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                LearningHubCatalog.leagueTiers.forEach { tier ->
                    val reached = weeklyXp >= tier.minWeeklyXp
                    val isCurrent = tier.name == currentTier.name
                    val c = Color(tier.colorHex)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(if (isCurrent) 8.dp else 6.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (reached) c else YatraColors.learningTrack)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                color = tierColor,
                trackColor = tierColor.copy(alpha = 0.16f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )

            Text(
                text = if (nextTier != null) {
                    "$xpNeeded more weekly XP to promote to ${nextTier.name} League."
                } else {
                    "You've reached the highest tier — Diamond League!"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HonourRollHeader(
    tabIdx: Int,
    total: Int,
    myRank: Int?,
    myXp: Long?
) {
    val periodLabel = when (tabIdx) {
        0 -> "this week"
        1 -> "this month"
        else -> "all time"
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp, bottom = 14.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            YatraEyebrow("Honour roll")
            Text(
                text = "Top scholars",
                fontFamily = EditorialSerif,
                fontSize = 27.sp,
                lineHeight = 31.sp,
                letterSpacing = (-0.2).sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            GujaratiText(
                text = "ટોચના વિદ્યાર્થીઓની યાદી",
                fontSize = 12.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (myRank != null && myXp != null) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "YOUR STANDING",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.1.sp,
                    color = YatraColors.onSurfaceMuted,
                    maxLines = 1
                )
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "#$myRank",
                        fontFamily = EditorialSerif,
                        fontSize = 26.sp,
                        lineHeight = 28.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = " of $total",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 0.3.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp, start = 1.dp)
                    )
                }
                Text(
                    text = "$myXp XP $periodLabel",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 0.2.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun TopThreePodium(
    topThree: List<LeaderboardEntry>,
    currentUserId: String,
    xpFor: (LeaderboardEntry) -> Long
) {
    if (topThree.isEmpty()) return
    if (topThree.size == 1) {
        val only = topThree.first()
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            PodiumCard(
                rank = 1,
                entry = only,
                displayedXp = xpFor(only),
                isMe = only.userId == currentUserId,
                modifier = Modifier
                    .widthIn(max = 300.dp)
                    .fillMaxWidth()
            )
        }
        return
    }
    val order = listOf(2, 1, 3).filter { it <= topThree.size }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        order.forEach { rank ->
            val entry = topThree[rank - 1]
            PodiumCard(
                rank = rank,
                entry = entry,
                displayedXp = xpFor(entry),
                isMe = entry.userId == currentUserId,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PodiumCard(
    rank: Int,
    entry: LeaderboardEntry,
    displayedXp: Long,
    isMe: Boolean,
    modifier: Modifier = Modifier
) {
    val container = when (rank) {
        1 -> YatraColors.goldContainer
        2 -> YatraColors.sageWash
        else -> YatraColors.clayWash
    }
    val accent = when (rank) {
        1 -> YatraColors.gold
        2 -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.secondary
    }
    val border = if (isMe) MaterialTheme.colorScheme.primary else accent.copy(alpha = if (rank == 1) 0.62f else 0.32f)
    val borderWidth = if (rank == 1 || isMe) YatraStroke.emphasis else YatraStroke.hairline
    val avatarSize = if (rank == 1) 52.dp else 44.dp
    val numeral = when (rank) {
        1 -> "I"
        2 -> "II"
        else -> "III"
    }

    Surface(
        shape = RoundedCornerShape(YatraRadius.card),
        color = container,
        border = BorderStroke(borderWidth, border),
        shadowElevation = 0.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = if (rank == 1) 16.dp else 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (rank == 1) 7.dp else 5.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (rank == 1) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = numeral,
                    fontFamily = EditorialSerif,
                    fontSize = if (rank == 1) 22.sp else 19.sp,
                    lineHeight = if (rank == 1) 24.sp else 21.sp,
                    color = accent
                )
            }
            Box(
                modifier = Modifier
                    .size(avatarSize)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = entry.avatarEmoji.ifBlank { "🦚" },
                    fontSize = if (rank == 1) 24.sp else 20.sp
                )
            }
            Text(
                text = entry.displayName.ifBlank { "Learner" } + if (isMe) " (You)" else "",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$displayedXp",
                    fontFamily = EditorialSerif,
                    fontSize = if (rank == 1) 27.sp else 23.sp,
                    lineHeight = if (rank == 1) 28.sp else 24.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = " XP",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 0.6.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }
            Text(
                text = "Lv ${entry.currentLevel}  ·  ${entry.streakDays}d",
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 0.2.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            if (isMe) {
                YatraStamp(
                    text = "You",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                )
            }
        }
    }
}

@Composable
private fun LeaderboardLedgerRow(
    rank: Int,
    entry: LeaderboardEntry,
    displayedXp: Long,
    isMe: Boolean
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(YatraRadius.chip))
                .then(
                    if (isMe) {
                        Modifier.background(YatraColors.selectedOverlay)
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 6.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = rank.toString().padStart(2, '0'),
                fontFamily = EditorialSerif,
                fontSize = 20.sp,
                lineHeight = 22.sp,
                color = if (isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(30.dp)
            )
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = entry.avatarEmoji.ifBlank { "🦚" },
                    fontSize = 18.sp
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = entry.displayName.ifBlank { "Learner" } + if (isMe) " (You)" else "",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (isMe) FontWeight.Bold else FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Level ${entry.currentLevel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${entry.streakDays}d",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = YatraColors.gold,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "$displayedXp",
                    fontFamily = EditorialSerif,
                    fontSize = 21.sp,
                    lineHeight = 23.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        HorizontalDivider(color = YatraColors.hairlineBorder)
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
                        .widthIn(max = if (useTwoCol) YatraLayout.maxWideWidth else YatraLayout.maxContentWidth)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = YatraLayout.screenHorizontal, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "stamp_album_header") {
                        StampAlbumHeader(
                            unlockedCount = unlockedIds.size,
                            totalCount = allBadges.size
                        )
                    }
                    if (useTwoCol) {
                        val pairs = allBadges.chunked(2)
                        items(pairs, key = { row -> row.joinToString("_") { it.id } }) { rowBadges ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowBadges.forEach { badge ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    ) {
                                        AchievementBadgeCard(
                                            badge = badge,
                                            isUnlocked = badge.id in unlockedIds,
                                            profile = profile,
                                            perfectLessonsCount = perfectLessonsCount,
                                            modifier = Modifier.fillMaxHeight()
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
                    item(key = "stamp_album_bottom") {
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun StampAlbumHeader(
    unlockedCount: Int,
    totalCount: Int
) {
    val ratio = if (totalCount == 0) 0f else unlockedCount.toFloat() / totalCount.toFloat()
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                YatraEyebrow("Passport stamps")
                Text(
                    text = "The stamp album",
                    fontFamily = EditorialSerif,
                    fontSize = 27.sp,
                    lineHeight = 31.sp,
                    letterSpacing = (-0.2).sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                GujaratiText(
                    text = "તમારી સિદ્ધિઓના મુહરોનું આલ્બમ",
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$unlockedCount",
                        fontFamily = EditorialSerif,
                        fontSize = 30.sp,
                        lineHeight = 32.sp,
                        color = YatraColors.gold
                    )
                    Text(
                        text = " / $totalCount",
                        fontFamily = EditorialSerif,
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                        color = YatraColors.onSurfaceMuted,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
                Text(
                    text = "STAMPS EARNED",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.1.sp,
                    color = YatraColors.onSurfaceMuted,
                    maxLines = 1
                )
            }
        }
        AnimatedProgressBar(
            progress = ratio,
            height = 4.dp,
            color = YatraColors.gold,
            trackColor = YatraColors.learningTrack,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "${(ratio * 100).roundToInt()}% collected · Gold seals mark unlocked milestones; outline seals await your next lesson.",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AchievementBadgeCard(
    badge: AchievementDef,
    isUnlocked: Boolean,
    profile: UserProfile?,
    perfectLessonsCount: Int,
    modifier: Modifier = Modifier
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
    val xpTint = if (isUnlocked) YatraColors.gold else YatraColors.onSurfaceMuted

    YatraCard(
        containerColor = if (isUnlocked) YatraColors.achievementContainer else MaterialTheme.colorScheme.surface,
        borderColor = if (isUnlocked) YatraColors.gold.copy(alpha = 0.55f) else YatraColors.hairlineBorder,
        borderWidth = if (isUnlocked) YatraStroke.emphasis else YatraStroke.hairline,
        contentPadding = PaddingValues(16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DimensionalTrophyMedallion(
                    emoji = badge.emoji,
                    unlocked = isUnlocked,
                    size = 60.dp,
                    interactive = isUnlocked
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = badge.title,
                        fontFamily = EditorialSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 21.sp,
                        lineHeight = 25.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    GujaratiText(
                        text = badge.gujaratiTitle,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isUnlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = badge.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (isUnlocked) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Unlocked",
                            tint = YatraColors.success,
                            modifier = Modifier.size(16.dp)
                        )
                        YatraStamp(
                            text = "Unlocked",
                            containerColor = YatraColors.successContainer,
                            contentColor = YatraColors.success,
                            borderColor = YatraColors.success.copy(alpha = 0.35f)
                        )
                    }
                } else {
                    YatraStamp(
                        text = "Locked",
                        containerColor = YatraColors.mutedSurface,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        borderColor = YatraColors.borderStrong
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = xpTint,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "+${badge.xpBonus} XP",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = xpTint
                    )
                }
            }

            AnimatedProgressBar(
                progress = if (isUnlocked) 1f else progress,
                height = 5.dp,
                color = if (isUnlocked) YatraColors.success else YatraColors.learningProgress,
                trackColor = YatraColors.learningTrack,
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
                } else {
                    Text(
                        text = "${(progress * 100).roundToInt()}%",
                        style = TabularMetricStyle,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
