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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.GujaratiText
import com.example.ui.components.MitraAvatar
import com.example.ui.components.YatraMotion
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.FredokaDisplay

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp).weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AnimatedProgressBar(
                    progress = (step + 1).toFloat() / totalSteps.toFloat(),
                    modifier = Modifier.weight(1f),
                    height = 9.dp
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "Step ${step + 1} / $totalSteps",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                MitraAvatar(size = 56.dp)
                Spacer(Modifier.width(12.dp))
                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        if (reducedMotion) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        else fadeIn(tween(YatraMotion.DurationStandard)) togetherWith fadeOut(tween(YatraMotion.DurationFast))
                    },
                    label = "onboarding_header"
                ) { currentStep ->
                    Column {
                        Text(
                            text = when (currentStep) {
                                0 -> "Welcome to English Yatra!"
                                1 -> "Your English Starting Point"
                                else -> "Set Your Daily Goal"
                            },
                            fontFamily = FredokaDisplay,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        GujaratiText(
                            text = when (currentStep) {
                                0 -> "ચાલો તમારી અંગ્રેજી યાત્રા વ્યક્તિગત બનાવીએ."
                                1 -> "તમારું હાલનું સ્તર અને હેતુ પસંદ કરો."
                                else -> "રોજ થોડો સમય આપો — સફળતા પાક્કી!"
                            },
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            AnimatedContent(
                targetState = step,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                transitionSpec = {
                    if (reducedMotion) {
                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    } else {
                        val dir = if (targetState >= initialState) 1 else -1
                        (fadeIn(tween(YatraMotion.DurationStandard)) +
                            slideInHorizontally(tween(YatraMotion.DurationStandard)) { dir * (it / 8) }) togetherWith
                            (fadeOut(tween(YatraMotion.DurationFast)) +
                                slideOutHorizontally(tween(YatraMotion.DurationFast)) { -dir * (it / 10) })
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
                                label = { Text("Full Name (તમારું નામ)") },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input")
                            )
                            Spacer(Modifier.height(18.dp))
                            Text("Preferred Instructional Language", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                FilterChip(
                                    selected = language == "gu",
                                    onClick = { language = "gu" },
                                    label = { Text("ગુજરાતી (Default)") }
                                )
                                FilterChip(
                                    selected = language == "en",
                                    onClick = { language = "en" },
                                    label = { Text("English") }
                                )
                            }
                            Spacer(Modifier.height(18.dp))
                            Text("Age Group (Optional)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                ages.forEach { option ->
                                    FilterChip(
                                        selected = ageGroup == option,
                                        onClick = { ageGroup = option },
                                        label = { Text(option) }
                                    )
                                }
                            }
                        }

                        1 -> {
                            Text("Current English Proficiency", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(10.dp))
                            levels.forEach { (lvl, pair) ->
                                val selected = proficiency == lvl
                                val bg by animateColorAsState(
                                    targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    animationSpec = tween(YatraMotion.DurationFast),
                                    label = "prof_bg"
                                )
                                val border by animateColorAsState(
                                    targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.75f),
                                    animationSpec = tween(YatraMotion.DurationFast),
                                    label = "prof_border"
                                )
                                val interaction = remember { MutableInteractionSource() }
                                Surface(
                                    onClick = { proficiency = lvl },
                                    interactionSource = interaction,
                                    shape = RoundedCornerShape(18.dp),
                                    color = bg,
                                    border = BorderStroke(if (selected) 2.dp else 1.dp, border),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .tactilePressScale(interaction)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = pair.first,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            GujaratiText(pair.second, fontSize = 12.sp)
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
                            Spacer(Modifier.height(18.dp))
                            Text("Primary Learning Goal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                goals.forEach { option ->
                                    FilterChip(
                                        selected = goal == option,
                                        onClick = { goal = option },
                                        label = { Text(option) }
                                    )
                                }
                            }
                        }

                        else -> {
                            Text("Choose Daily Learning Target", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(10.dp))
                            listOf(
                                5 to ("Casual • 5 min/day" to "30 XP — હળવી શરૂઆત"),
                                10 to ("Regular • 10 min/day" to "50 XP — ભલામણ કરેલ"),
                                15 to ("Serious • 15 min/day" to "80 XP — ઝડપી પ્રગતિ"),
                                20 to ("Intense • 20 min/day" to "120 XP — સુપર ફ્લુઅન્સી")
                            ).forEach { (mins, pair) ->
                                val selected = dailyMinutes == mins
                                val bg by animateColorAsState(
                                    targetValue = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                                    animationSpec = tween(YatraMotion.DurationFast),
                                    label = "goal_bg"
                                )
                                val border by animateColorAsState(
                                    targetValue = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.75f),
                                    animationSpec = tween(YatraMotion.DurationFast),
                                    label = "goal_border"
                                )
                                val interaction = remember { MutableInteractionSource() }
                                Surface(
                                    onClick = { dailyMinutes = mins },
                                    interactionSource = interaction,
                                    shape = RoundedCornerShape(18.dp),
                                    color = bg,
                                    border = BorderStroke(if (selected) 2.dp else 1.dp, border),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 5.dp)
                                        .tactilePressScale(interaction)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(pair.first, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            GujaratiText(pair.second, fontSize = 13.sp)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f))
                                                .padding(horizontal = 12.dp, vertical = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                "${mins}m",
                                                fontFamily = FredokaDisplay,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            if (step < 2) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (step > 0) {
                        val backInteraction = remember { MutableInteractionSource() }
                        OutlinedButton(
                            onClick = { step-- },
                            interactionSource = backInteraction,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f).height(52.dp).tactilePressScale(backInteraction)
                        ) { Text("Back", fontWeight = FontWeight.SemiBold) }
                    }
                    val nextInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = { step++ },
                        interactionSource = nextInteraction,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f).height(52.dp).tactilePressScale(nextInteraction).testTag("onboarding_next_button")
                    ) { Text("Next • આગળ", fontFamily = FredokaDisplay, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                }
            } else {
                val finishInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = {
                        onComplete(name, language, ageGroup, proficiency, goal, dailyMinutes, false)
                    },
                    interactionSource = finishInteraction,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp).tactilePressScale(finishInteraction).testTag("onboarding_finish_button")
                ) {
                    Text("Start My Journey • શરૂ કરો", fontFamily = FredokaDisplay, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        onComplete(name, language, ageGroup, proficiency, goal, dailyMinutes, true)
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Take Placement Test First")
                }
            }
        }
    }
}
