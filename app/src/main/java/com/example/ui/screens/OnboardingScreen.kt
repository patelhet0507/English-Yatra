package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.AppLogoBadge
import com.example.ui.components.GujaratiText
import com.example.ui.components.StreakLogoMood
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraMotion
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialName: String,
    onComplete: (
        displayName: String,
        preferredLanguage: String,
        ageGroup: String?,
        proficiencyLevel: Int,
        learningGoal: String,
        dailyTargetMinutes: Int,
        takePlacementTest: Boolean
    ) -> Unit
) {
    val reducedMotion = rememberPrefersReducedMotion()
    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf(initialName) }
    var language by remember { mutableStateOf("gu") }
    var ageGroup by remember { mutableStateOf("College / Young Adult") }
    var proficiency by remember { mutableIntStateOf(0) }
    var goal by remember { mutableStateOf("Speak confidently") }
    var dailyMinutes by remember { mutableIntStateOf(10) }

    val totalSteps = 3
    val goals = listOf(
        "Speak confidently",
        "School & College exams",
        "Job interviews & career",
        "Daily conversation",
        "Travel abroad"
    )
    val ages = listOf("School Student", "College / Young Adult", "Working Professional", "Homemaker / Adult")
    val levels = listOf(
        0 to ("Level 0 — Starting Fresh" to "બિલકુલ નથી આવડતું — A-Z થી શરૂઆત"),
        1 to ("Level 1 — Basic Words" to "થોડા શબ્દો આવડે છે"),
        2 to ("Level 2 — Simple Sentences" to "સાદા વાક્યો બનાવી શકું છું"),
        3 to ("Level 3 — Intermediate" to "વાતચીત સમજી અને બોલી શકું છું")
    )

    YatraAtmosphericBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = YatraLayout.maxNarrowWidth)
                    .weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AppLogoBadge(size = 34.dp, cornerRadius = 10.dp, mood = StreakLogoMood.CALM)
                    AnimatedProgressBar(
                        progress = (step + 1).toFloat() / totalSteps.toFloat(),
                        modifier = Modifier.weight(1f),
                        height = 5.dp,
                        color = SaffronSecondary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Text(
                        text = "${step + 1} of $totalSteps",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(28.dp))

                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        if (reducedMotion) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        else fadeIn(tween(YatraMotion.DurationStandard)) togetherWith fadeOut(tween(YatraMotion.DurationFast))
                    },
                    label = "onboarding_header"
                ) { currentStep ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = when (currentStep) {
                                0 -> "WELCOME"
                                1 -> "YOUR LEVEL"
                                else -> "DAILY RHYTHM"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 1.4.sp,
                            color = SaffronSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = when (currentStep) {
                                0 -> "Tell us a little about you"
                                1 -> "Where are you starting today?"
                                else -> "Set a calm daily pace"
                            },
                            fontFamily = EditorialSerif,
                            fontSize = 33.sp,
                            lineHeight = 37.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        GujaratiText(
                            text = when (currentStep) {
                                0 -> "ચાલો તમારી અંગ્રેજી યાત્રા વ્યક્તિગત બનાવીએ."
                                1 -> "તમારું હાલનું સ્તર અને હેતુ પસંદ કરો."
                                else -> "રોજ થોડો સમય આપો — સફળતા પાક્કી!"
                            },
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(Modifier.height(26.dp))

                AnimatedContent(
                    targetState = step,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    transitionSpec = {
                        if (reducedMotion) {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        } else {
                            val dir = if (targetState >= initialState) 1 else -1
                            (fadeIn(tween(YatraMotion.DurationStandard)) +
                                slideInHorizontally(tween(YatraMotion.DurationStandard)) { dir * (it / 10) }) togetherWith
                                (fadeOut(tween(YatraMotion.DurationFast)) +
                                    slideOutHorizontally(tween(YatraMotion.DurationFast)) { -dir * (it / 12) })
                        }
                    },
                    label = "onboarding_step_content"
                ) { currentStep ->
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        when (currentStep) {
                            0 -> {
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text("Your name (તમારું નામ)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(YatraRadius.button),
                                    modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input")
                                )
                                Spacer(Modifier.height(22.dp))
                                Text(
                                    "Preferred Explanation Language",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    FilterChip(
                                        selected = language == "gu",
                                        onClick = { language = "gu" },
                                        shape = RoundedCornerShape(50),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        ),
                                        label = { Text("ગુજરાતી (Default)") }
                                    )
                                    FilterChip(
                                        selected = language == "en",
                                        onClick = { language = "en" },
                                        shape = RoundedCornerShape(50),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        ),
                                        label = { Text("English") }
                                    )
                                }
                                Spacer(Modifier.height(22.dp))
                                Text(
                                    "Life Stage (Optional)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(10.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ages.forEach { option ->
                                        FilterChip(
                                            selected = ageGroup == option,
                                            onClick = { ageGroup = option },
                                            shape = RoundedCornerShape(50),
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            ),
                                            label = { Text(option) }
                                        )
                                    }
                                }
                            }

                            1 -> {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    levels.forEach { (lvl, pair) ->
                                        val selected = proficiency == lvl
                                        val bg by animateColorAsState(
                                            targetValue = if (selected) YatraColors.sageWash else MaterialTheme.colorScheme.surface,
                                            animationSpec = tween(YatraMotion.DurationFast),
                                            label = "prof_bg"
                                        )
                                        val border by animateColorAsState(
                                            targetValue = if (selected) MaterialTheme.colorScheme.primary else YatraColors.hairlineBorder,
                                            animationSpec = tween(YatraMotion.DurationFast),
                                            label = "prof_border"
                                        )
                                        val interaction = remember { MutableInteractionSource() }
                                        Surface(
                                            onClick = { proficiency = lvl },
                                            interactionSource = interaction,
                                            shape = RoundedCornerShape(YatraRadius.card),
                                            color = bg,
                                            border = BorderStroke(if (selected) YatraStroke.emphasis else YatraStroke.hairline, border),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .tactilePressScale(interaction, pressedScale = 0.985f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Text(
                                                        text = pair.first,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    GujaratiText(pair.second, fontSize = 12.5.sp)
                                                }
                                                if (selected) {
                                                    Icon(
                                                        Icons.Rounded.CheckCircle,
                                                        contentDescription = "Selected",
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(22.dp))
                                Text(
                                    "What brings you here?",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(10.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    goals.forEach { option ->
                                        FilterChip(
                                            selected = goal == option,
                                            onClick = { goal = option },
                                            shape = RoundedCornerShape(50),
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            ),
                                            label = { Text(option) }
                                        )
                                    }
                                }
                            }

                            else -> {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    listOf(
                                        5 to ("Gentle · 5 min/day" to "30 XP — હળવી શરૂઆત"),
                                        10 to ("Steady · 10 min/day" to "50 XP — ભલામણ કરેલ"),
                                        15 to ("Focused · 15 min/day" to "80 XP — ઝડપી પ્રગતિ"),
                                        20 to ("Dedicated · 20 min/day" to "120 XP — સુપર ફ્લુઅન્સી")
                                    ).forEach { (mins, pair) ->
                                        val selected = dailyMinutes == mins
                                        val bg by animateColorAsState(
                                            targetValue = if (selected) YatraColors.clayWash else MaterialTheme.colorScheme.surface,
                                            animationSpec = tween(YatraMotion.DurationFast),
                                            label = "goal_bg"
                                        )
                                        val border by animateColorAsState(
                                            targetValue = if (selected) SaffronSecondary else YatraColors.hairlineBorder,
                                            animationSpec = tween(YatraMotion.DurationFast),
                                            label = "goal_border"
                                        )
                                        val interaction = remember { MutableInteractionSource() }
                                        Surface(
                                            onClick = { dailyMinutes = mins },
                                            interactionSource = interaction,
                                            shape = RoundedCornerShape(YatraRadius.card),
                                            color = bg,
                                            border = BorderStroke(if (selected) YatraStroke.emphasis else YatraStroke.hairline, border),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .tactilePressScale(interaction, pressedScale = 0.985f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        pair.first,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    GujaratiText(pair.second, fontSize = 13.sp)
                                                }
                                                Text(
                                                    "${mins}m",
                                                    fontFamily = EditorialSerif,
                                                    fontSize = 26.sp,
                                                    color = if (selected) SaffronSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                if (step < 2) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (step > 0) {
                            YatraSecondaryButton(
                                text = "Back",
                                onClick = { step-- },
                                height = YatraLayout.buttonHeightPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        YatraPrimaryButton(
                            text = "Continue · આગળ",
                            onClick = { step++ },
                            height = YatraLayout.buttonHeightPrimary,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("onboarding_next_button")
                        )
                    }
                } else {
                    YatraPrimaryButton(
                        text = "Start My Journey · શરૂ કરો",
                        onClick = {
                            onComplete(name, language, ageGroup, proficiency, goal, dailyMinutes, false)
                        },
                        height = YatraLayout.buttonHeightHero,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_finish_button")
                    )
                    Spacer(Modifier.height(10.dp))
                    YatraSecondaryButton(
                        text = "Take Placement Test First",
                        onClick = {
                            onComplete(name, language, ageGroup, proficiency, goal, dailyMinutes, true)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
