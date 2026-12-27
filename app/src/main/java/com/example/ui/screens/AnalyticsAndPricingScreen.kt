package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.DateUtils
import com.example.data.model.UserProfile
import com.example.data.model.XpTransaction
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.GujaratiText
import com.example.ui.components.SectionHeader
import com.example.ui.components.WeeklyXpChart
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraCard
import com.example.ui.components.YatraEmptyState
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraRouteRule
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraSegmentedControl
import com.example.ui.components.YatraStamp
import com.example.ui.components.YatraTopBar
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraSpacing
import com.example.ui.theme.YatraStroke

@Composable
fun AnalyticsScreen(
    profile: UserProfile?,
    transactions: List<XpTransaction>,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val weeklyData = remember(transactions) {
        val last7 = DateUtils.last7DayKeys()
        last7.map { (dateKey, label) ->
            val sum = transactions.filter { it.dateKey == dateKey }.sumOf { it.amount }
            label to sum
        }
    }

    val totalWeekXp = weeklyData.sumOf { it.second }
    val lessonXp = transactions.filter { it.source == "lesson" }.sumOf { it.amount }
    val vocabXp = transactions.filter { it.source == "vocab" }.sumOf { it.amount }
    val speakingXp = transactions.filter { it.source == "speaking" }.sumOf { it.amount }
    val assessmentXp = transactions.filter { it.source == "assessment" }.sumOf { it.amount }
    val activeDays = weeklyData.count { it.second > 0L }
    val skillXpTotal = lessonXp + vocabXp + speakingXp + assessmentXp
    val skillDenominator = if (skillXpTotal > 0L) skillXpTotal.toFloat() else 1f

    YatraAtmosphericBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            YatraTopBar(
                title = "Learning Analytics",
                subtitleGu = "તમારી પ્રગતિ અને XP ઇતિહાસ",
                onBack = onBack,
                backTestTag = "analytics_back_button",
                leadingIcon = Icons.Rounded.AutoGraph
            )

            BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                val isWide = maxWidth >= 680.dp
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = if (isWide) YatraLayout.maxWideWidth else YatraLayout.maxContentWidth)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = YatraLayout.screenHorizontal, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(YatraSpacing.lg)
                ) {
                    item(key = "almanac_cover") {
                        AlmanacHeroPanel(profile = profile, isWide = isWide)
                    }

                    item(key = "weekly_pulse") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeader(
                                title = "Last 7 Days XP",
                                subtitleGu = "છેલ્લા સાત દિવસનો XP પ્રવાહ",
                                eyebrow = "Weekly pulse"
                            )
                            YatraCard(
                                shape = RoundedCornerShape(YatraRadius.card),
                                containerColor = MaterialTheme.colorScheme.surface,
                                borderColor = YatraColors.hairlineBorder,
                                borderWidth = YatraStroke.hairline,
                                contentPadding = PaddingValues(18.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Bottom,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = "Weekly total",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Row(verticalAlignment = Alignment.Bottom) {
                                                Text(
                                                    text = "$totalWeekXp",
                                                    fontFamily = EditorialSerif,
                                                    fontSize = 34.sp,
                                                    lineHeight = 36.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = " XP",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    letterSpacing = 0.9.sp,
                                                    color = MaterialTheme.colorScheme.secondary,
                                                    modifier = Modifier.padding(bottom = 5.dp, start = 2.dp)
                                                )
                                            }
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "$activeDays / 7",
                                                fontFamily = EditorialSerif,
                                                fontSize = 25.sp,
                                                lineHeight = 27.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "ACTIVE DAYS",
                                                style = MaterialTheme.typography.labelSmall,
                                                letterSpacing = 1.0.sp,
                                                color = YatraColors.onSurfaceMuted,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    HorizontalDivider(color = YatraColors.hairlineBorder)
                                    WeeklyXpChart(dayData = weeklyData)
                                }
                            }
                        }
                    }

                    item(key = "skill_breakdown") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            SectionHeader(
                                title = "Skill Breakdown",
                                subtitleGu = "કૌશલ્ય મુજબ XP વિભાજન",
                                eyebrow = "Where your XP goes"
                            )
                            Column(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                                SkillLedgerRow(
                                    index = 1,
                                    label = "Lessons & Grammar",
                                    value = "$lessonXp XP",
                                    progress = if (skillXpTotal > 0L) lessonXp.toFloat() / skillDenominator else 0f,
                                    showBar = true
                                )
                                SkillLedgerRow(
                                    index = 2,
                                    label = "Vocabulary Practice",
                                    value = "$vocabXp XP",
                                    progress = if (skillXpTotal > 0L) vocabXp.toFloat() / skillDenominator else 0f,
                                    showBar = true
                                )
                                SkillLedgerRow(
                                    index = 3,
                                    label = "Speaking Practice",
                                    value = "$speakingXp XP",
                                    progress = if (skillXpTotal > 0L) speakingXp.toFloat() / skillDenominator else 0f,
                                    showBar = true
                                )
                                SkillLedgerRow(
                                    index = 4,
                                    label = "Assessments",
                                    value = "$assessmentXp XP",
                                    progress = if (skillXpTotal > 0L) assessmentXp.toFloat() / skillDenominator else 0f,
                                    showBar = true
                                )
                                SkillLedgerRow(
                                    index = 5,
                                    label = "Best Streak",
                                    value = "${profile?.longestStreak ?: 0L} days",
                                    progress = 0f,
                                    showBar = false
                                )
                            }
                        }
                    }

                    item(key = "activity_heading") {
                        SectionHeader(
                            title = "Recent Activity Log",
                            subtitleGu = "તાજેતરની પ્રવૃત્તિઓની નોંધ",
                            eyebrow = "Field notes"
                        )
                    }

                    if (transactions.isEmpty()) {
                        item(key = "activity_empty") {
                            YatraEmptyState(
                                icon = Icons.Rounded.History,
                                title = "No activity recorded yet",
                                subtitleGu = "હજુ સુધી કોઈ પ્રવૃત્તિ નથી. પહેલો પાઠ પૂર્ણ કરીને XP મેળવો!"
                            )
                        }
                    } else {
                        itemsIndexed(
                            items = transactions.take(20),
                            key = { _, tx -> tx.id.ifBlank { "${tx.dateKey}_${tx.source}_${tx.amount}_${tx.description}" } }
                        ) { idx, tx ->
                            ActivityLedgerRow(index = idx, tx = tx)
                        }
                    }

                    item(key = "analytics_bottom_space") {
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun AlmanacHeroPanel(
    profile: UserProfile?,
    isWide: Boolean
) {
    val totalXp = profile?.xp ?: 0L
    val streakDays = profile?.streakDays ?: 0L
    val lessons = profile?.lessonsCompleted ?: 0L
    val words = profile?.wordsLearned ?: 0L

    YatraCard(
        shape = RoundedCornerShape(YatraRadius.hero),
        containerColor = YatraColors.heroSurface,
        borderColor = YatraColors.onHeroSurface.copy(alpha = 0.10f),
        borderWidth = YatraStroke.hairline,
        contentPadding = PaddingValues(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            YatraEyebrow(
                text = "Personal Almanac",
                color = YatraColors.heroAccent,
                markerColor = YatraColors.heroAccent
            )
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(YatraSpacing.xl)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        HeroXpBlock(totalXp = totalXp)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(YatraSpacing.lg)
                    ) {
                        HeroMiniStat(Icons.Rounded.LocalFireDepartment, "$streakDays", "Day streak")
                        HeroDivider()
                        HeroMiniStat(Icons.Rounded.MenuBook, "$lessons", "Lessons")
                        HeroDivider()
                        HeroMiniStat(Icons.Rounded.Translate, "$words", "Words")
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    HeroXpBlock(totalXp = totalXp)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(YatraColors.onHeroSurface.copy(alpha = 0.14f))
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HeroMiniStat(
                        icon = Icons.Rounded.LocalFireDepartment,
                        value = "$streakDays",
                        label = "Day streak",
                        modifier = Modifier.weight(1f)
                    )
                    HeroDivider()
                    HeroMiniStat(
                        icon = Icons.Rounded.MenuBook,
                        value = "$lessons",
                        label = "Lessons",
                        modifier = Modifier.weight(1f)
                    )
                    HeroDivider()
                    HeroMiniStat(
                        icon = Icons.Rounded.Translate,
                        value = "$words",
                        label = "Words",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroXpBlock(totalXp: Long) {
    Text(
        text = "Total experience",
        style = MaterialTheme.typography.labelMedium,
        color = YatraColors.onHeroSurfaceMuted
    )
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            text = "$totalXp",
            fontFamily = EditorialSerif,
            fontSize = 54.sp,
            lineHeight = 56.sp,
            letterSpacing = (-0.5).sp,
            color = YatraColors.onHeroSurface,
            maxLines = 1
        )
        Text(
            text = " XP",
            fontFamily = EditorialSerif,
            fontSize = 24.sp,
            lineHeight = 28.sp,
            color = YatraColors.heroAccent,
            modifier = Modifier.padding(bottom = 7.dp, start = 2.dp)
        )
    }
    GujaratiText(
        text = "કુલ અનુભવ પોઇન્ટ્સ",
        fontSize = 12.5.sp,
        color = YatraColors.onHeroSurfaceMuted
    )
}

@Composable
private fun HeroMiniStat(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = YatraColors.heroAccent,
            modifier = Modifier.size(17.dp)
        )
        Text(
            text = value,
            fontFamily = EditorialSerif,
            fontSize = 25.sp,
            lineHeight = 27.sp,
            color = YatraColors.onHeroSurface,
            maxLines = 1
        )
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            letterSpacing = 0.9.sp,
            color = YatraColors.onHeroSurfaceMuted,
            maxLines = 1
        )
    }
}

@Composable
private fun HeroDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(44.dp)
            .background(YatraColors.onHeroSurface.copy(alpha = 0.16f))
    )
}

@Composable
private fun SkillLedgerRow(
    index: Int,
    label: String,
    value: String,
    progress: Float,
    showBar: Boolean
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = index.toString().padStart(2, '0'),
                fontFamily = EditorialSerif,
                fontSize = 20.sp,
                lineHeight = 22.sp,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.width(28.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = value,
                        fontFamily = EditorialSerif,
                        fontSize = 19.sp,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
                if (showBar) {
                    AnimatedProgressBar(
                        progress = progress,
                        height = 4.dp,
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = YatraColors.learningTrack,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        HorizontalDivider(color = YatraColors.hairlineBorder)
    }
}

@Composable
private fun ActivityLedgerRow(
    index: Int,
    tx: XpTransaction
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = (index + 1).toString().padStart(2, '0'),
                fontFamily = EditorialSerif,
                fontSize = 20.sp,
                lineHeight = 22.sp,
                color = YatraColors.onSurfaceMuted,
                modifier = Modifier.width(28.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = tx.description.ifBlank { tx.source },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    YatraStamp(
                        text = tx.source,
                        containerColor = YatraColors.mutedSurface,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        borderColor = YatraColors.hairlineBorder
                    )
                    Text(
                        text = tx.dateKey,
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 0.4.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "+${tx.amount}",
                    fontFamily = EditorialSerif,
                    fontSize = 21.sp,
                    lineHeight = 23.sp,
                    color = YatraColors.success,
                    maxLines = 1
                )
                Text(
                    text = " XP",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 0.4.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
        HorizontalDivider(color = YatraColors.hairlineBorder)
    }
}

@Composable
fun PricingScreen(
    currentTier: String,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var billingPeriod by remember { mutableIntStateOf(1) } // 0: Monthly, 1: Yearly
    val billingNoteGu = "નોંધ: ઇન-એપ બિલિંગ હજી સક્રિય નથી — હાલમાં બધા મુખ્ય ફીચર્સ સંપૂર્ણપણે ફ્રીમાં ઉપલબ્ધ છે!"
    val showBillingNotice: () -> Unit = {
        Toast.makeText(context, billingNoteGu, Toast.LENGTH_SHORT).show()
    }

    YatraAtmosphericBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            YatraTopBar(
                title = "English Yatra Plans",
                subtitleGu = "ફ્રી અને પ્રો પ્લાનની તુલના",
                onBack = onBack,
                backTestTag = "pricing_back_button",
                leadingIcon = Icons.Rounded.WorkspacePremium
            )

            BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                val useTwoCol = maxWidth >= 700.dp
                Column(
                    modifier = Modifier
                        .widthIn(max = if (useTwoCol) YatraLayout.maxWideWidth else YatraLayout.maxContentWidth)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = YatraLayout.screenHorizontal, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        YatraEyebrow("Membership")
                        Text(
                            text = "Choose your passage",
                            fontFamily = EditorialSerif,
                            fontSize = 27.sp,
                            lineHeight = 31.sp,
                            letterSpacing = (-0.2).sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        GujaratiText(
                            text = "તમારી યાત્રા માટે યોગ્ય પ્લાન પસંદ કરો",
                            fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    YatraSegmentedControl(
                        options = listOf("Monthly", "Yearly (Save 40%)"),
                        selectedIndex = billingPeriod,
                        onSelect = { billingPeriod = it },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (useTwoCol) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            ) {
                                FreePlanCard(
                                    currentTier = currentTier,
                                    onContinue = onBack,
                                    modifier = Modifier.fillMaxHeight()
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            ) {
                                ProPlanCard(
                                    billingPeriod = billingPeriod,
                                    currentTier = currentTier,
                                    billingNoteGu = billingNoteGu,
                                    onUpgrade = showBillingNotice,
                                    modifier = Modifier.fillMaxHeight()
                                )
                            }
                        }
                    } else {
                        FreePlanCard(currentTier = currentTier, onContinue = onBack)
                        ProPlanCard(
                            billingPeriod = billingPeriod,
                            currentTier = currentTier,
                            billingNoteGu = billingNoteGu,
                            onUpgrade = showBillingNotice
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun FreePlanCard(
    currentTier: String,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    YatraCard(
        shape = RoundedCornerShape(YatraRadius.hero),
        containerColor = MaterialTheme.colorScheme.surface,
        borderColor = YatraColors.hairlineBorder,
        borderWidth = YatraStroke.hairline,
        contentPadding = PaddingValues(20.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "TIER 01",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.2.sp,
                        color = YatraColors.onSurfaceMuted
                    )
                    Text(
                        text = "Free Plan",
                        fontFamily = EditorialSerif,
                        fontSize = 28.sp,
                        lineHeight = 32.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (currentTier == "free") {
                    YatraStamp(
                        text = "Active",
                        containerColor = YatraColors.successContainer,
                        contentColor = YatraColors.success,
                        borderColor = YatraColors.success.copy(alpha = 0.4f)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                PlanPrice(
                    main = "₹0",
                    suffix = " / forever",
                    color = MaterialTheme.colorScheme.onSurface
                )
                GujaratiText(
                    text = "હંમેશા માટે મફત",
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            YatraRouteRule(color = YatraColors.hairlineBorder)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "WHAT'S INCLUDED",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.1.sp,
                    color = YatraColors.onSurfaceMuted
                )
                PlanFeatureRow("All 6 structured learning levels (48 lessons)")
                PlanFeatureRow("325+ Gujarati-English vocabulary flashcards")
                PlanFeatureRow("Mitra AI Tutor chat & translator practice")
                PlanFeatureRow("Speaking practice with speech recognition")
                PlanFeatureRow("Daily streaks, badges & live leaderboard")
            }

            YatraSecondaryButton(
                text = if (currentTier == "free") "Continue with Free" else "Choose Free Plan",
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ProPlanCard(
    billingPeriod: Int,
    currentTier: String,
    billingNoteGu: String,
    onUpgrade: () -> Unit,
    modifier: Modifier = Modifier
) {
    YatraCard(
        shape = RoundedCornerShape(YatraRadius.hero),
        containerColor = YatraColors.heroSurface,
        borderColor = YatraColors.heroAccent.copy(alpha = 0.45f),
        borderWidth = YatraStroke.emphasis,
        contentPadding = PaddingValues(20.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "TIER 02",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.2.sp,
                    color = YatraColors.heroAccent
                )
                if (currentTier == "pro") {
                    YatraStamp(
                        text = "Active",
                        containerColor = YatraColors.successContainer,
                        contentColor = YatraColors.success,
                        borderColor = YatraColors.success.copy(alpha = 0.4f)
                    )
                } else {
                    YatraStamp(
                        text = "Recommended",
                        containerColor = YatraColors.heroAccent,
                        contentColor = YatraColors.heroSurface
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    tint = YatraColors.heroAccent,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "English Yatra Pro",
                    fontFamily = EditorialSerif,
                    fontSize = 28.sp,
                    lineHeight = 32.sp,
                    color = YatraColors.onHeroSurface
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                PlanPrice(
                    main = if (billingPeriod == 0) "₹199" else "₹119",
                    suffix = if (billingPeriod == 0) " / month" else " / month (₹1,428/year)",
                    color = YatraColors.onHeroSurface
                )
                GujaratiText(
                    text = if (billingPeriod == 0) "દર મહિને બિલિંગ" else "વાર્ષિક બિલિંગ · 40% બચત",
                    fontSize = 12.5.sp,
                    color = YatraColors.onHeroSurfaceMuted
                )
            }

            YatraRouteRule(
                color = YatraColors.onHeroSurface.copy(alpha = 0.16f),
                accent = YatraColors.heroAccent
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "WHAT'S INCLUDED",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.1.sp,
                    color = YatraColors.onHeroSurfaceMuted
                )
                PlanFeatureRow("Unlimited hearts (never pause practice)", onHero = true)
                PlanFeatureRow("Extended offline audio packs & PDF guides", onHero = true)
                PlanFeatureRow("Monthly personalized fluency report card", onHero = true)
                PlanFeatureRow("Priority interview & IELTS mock coaching", onHero = true)
                PlanFeatureRow("Family account for up to 4 learners", onHero = true)
            }

            YatraPrimaryButton(
                text = if (currentTier == "pro") "Current Plan" else "Upgrade to Pro",
                onClick = onUpgrade,
                enabled = currentTier != "pro",
                containerColor = YatraColors.heroAccent,
                contentColor = YatraColors.heroSurface,
                modifier = Modifier.fillMaxWidth()
            )

            Surface(
                shape = RoundedCornerShape(YatraRadius.field),
                color = YatraColors.onHeroSurface.copy(alpha = 0.08f),
                border = BorderStroke(YatraStroke.hairline, YatraColors.heroAccent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = YatraColors.heroAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Billing not active yet",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = YatraColors.onHeroSurface
                        )
                    }
                    GujaratiText(
                        text = billingNoteGu,
                        fontSize = 13.sp,
                        color = YatraColors.onHeroSurfaceMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanPrice(
    main: String,
    suffix: String,
    color: Color
) {
    val suffixFontFamily = MaterialTheme.typography.bodyMedium.fontFamily
    Text(
        text = buildAnnotatedString {
            withStyle(
                SpanStyle(
                    fontFamily = EditorialSerif,
                    fontSize = 38.sp,
                    letterSpacing = (-0.3).sp
                )
            ) {
                append(main)
            }
            withStyle(
                SpanStyle(
                    fontFamily = suffixFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            ) {
                append(suffix)
            }
        },
        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 44.sp),
        color = color,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun PlanFeatureRow(
    text: String,
    onHero: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = if (onHero) YatraColors.heroAccent else YatraColors.success,
            modifier = Modifier
                .padding(top = 1.dp)
                .size(18.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (onHero) YatraColors.onHeroSurface else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}
