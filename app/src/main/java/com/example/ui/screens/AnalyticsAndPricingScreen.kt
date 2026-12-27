package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.DateUtils
import com.example.data.model.UserProfile
import com.example.data.model.XpTransaction
import com.example.ui.components.GujaratiText
import com.example.ui.components.WeeklyXpChart
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.XpGold

@OptIn(ExperimentalMaterial3Api::class)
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

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("Learning Analytics", fontFamily = FredokaDisplay, fontWeight = FontWeight.Bold)
                    GujaratiText("તમારી પ્રગતિ અને XP ઇતિહાસ", fontSize = 12.sp)
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("analytics_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            }
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MiniMetricCard(
                            icon = Icons.Rounded.Star,
                            tint = XpGold,
                            value = "${profile?.xp ?: 0L}",
                            label = "Total XP",
                            modifier = Modifier.weight(1f)
                        )
                        MiniMetricCard(
                            icon = Icons.Rounded.LocalFireDepartment,
                            tint = SaffronSecondary,
                            value = "${profile?.streakDays ?: 0L}d",
                            label = "Streak",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MiniMetricCard(
                            icon = Icons.Rounded.MenuBook,
                            tint = MaterialTheme.colorScheme.primary,
                            value = "${profile?.lessonsCompleted ?: 0L}",
                            label = "Lessons",
                            modifier = Modifier.weight(1f)
                        )
                        MiniMetricCard(
                            icon = Icons.Rounded.Translate,
                            tint = MaterialTheme.colorScheme.tertiary,
                            value = "${profile?.wordsLearned ?: 0L}",
                            label = "Words",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.AutoGraph, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Last 7 Days XP", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                                Text("$totalWeekXp XP", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                            WeeklyXpChart(dayData = weeklyData)
                        }
                    }
                }

                item {
                    Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Skill Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            SkillStatRow("Lessons & Grammar", "$lessonXp XP")
                            SkillStatRow("Vocabulary Practice", "$vocabXp XP")
                            SkillStatRow("Speaking Practice", "$speakingXp XP")
                            SkillStatRow("Assessments", "$assessmentXp XP")
                            SkillStatRow("Best Streak", "${profile?.longestStreak ?: 0L} days")
                        }
                    }
                }

                item {
                    Text("Recent Activity Log", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                if (transactions.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            GujaratiText(
                                "હજુ સુધી કોઈ પ્રવૃત્તિ નથી. પહેલો પાઠ પૂર્ણ કરીને XP મેળવો!",
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(transactions.take(20), key = { it.id.ifBlank { "${it.dateKey}_${it.source}_${it.amount}_${it.description}" } }) { tx ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tx.description.ifBlank { tx.source }, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text("${tx.source.uppercase()} • ${tx.dateKey}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    text = "+${tx.amount} XP",
                                    fontFamily = FredokaDisplay,
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessGreen
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniMetricCard(
    icon: ImageVector,
    tint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Card(shape = RoundedCornerShape(18.dp), modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            Text(value, fontFamily = FredokaDisplay, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SkillStatRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PricingScreen(
    currentTier: String,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var billingPeriod by remember { mutableIntStateOf(1) } // 0: Monthly, 1: Yearly

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("English Yatra Plans", fontFamily = FredokaDisplay, fontWeight = FontWeight.Bold)
                    GujaratiText("ફ્રી અને પ્રો પ્લાનની તુલના", fontSize = 12.sp)
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("pricing_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            }
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = billingPeriod == 0,
                        onClick = { billingPeriod = 0 },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) { Text("Monthly") }
                    SegmentedButton(
                        selected = billingPeriod == 1,
                        onClick = { billingPeriod = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 2)
                    ) { Text("Yearly (Save 40%)") }
                }

                // Free Tier
                Card(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Free Plan", fontFamily = FredokaDisplay, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            if (currentTier == "free") {
                                Surface(shape = RoundedCornerShape(50), color = SuccessContainer) {
                                    Text(
                                        "Active",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = SuccessGreen,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        Text("₹0 / forever", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        PlanFeatureRow("All 6 structured learning levels (48 lessons)")
                        PlanFeatureRow("325+ Gujarati-English vocabulary flashcards")
                        PlanFeatureRow("Mitra AI Tutor chat & translator practice")
                        PlanFeatureRow("Speaking practice with speech recognition")
                        PlanFeatureRow("Daily streaks, badges & live leaderboard")
                    }
                }

                // Pro Tier Preview
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = XpGold)
                            Spacer(Modifier.width(8.dp))
                            Text("English Yatra Pro", fontFamily = FredokaDisplay, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = if (billingPeriod == 0) "₹199 / month" else "₹119 / month (₹1,428/year)",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        PlanFeatureRow("Unlimited hearts (never pause practice)")
                        PlanFeatureRow("Extended offline audio packs & PDF guides")
                        PlanFeatureRow("Monthly personalized fluency report card")
                        PlanFeatureRow("Priority interview & IELTS mock coaching")
                        PlanFeatureRow("Family account for up to 4 learners")

                        Spacer(Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            GujaratiText(
                                "નોંધ: ઇન-એપ બિલિંગ હજી સક્રિય નથી — હાલમાં બધા મુખ્ય ફીચર્સ સંપૂર્ણપણે ફ્રીમાં ઉપલબ્ધ છે!",
                                fontSize = 13.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanFeatureRow(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}
