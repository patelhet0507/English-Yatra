package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GujaratiText
import com.example.ui.components.MitraAvatar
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
        0 to "Level 0 — I know no English (બિલકુલ નથી આવડતું)",
        1 to "Level 1 — Basic words only (થોડા શબ્દો આવડે છે)",
        2 to "Level 2 — Simple sentences (સાદા વાક્યો આવડે છે)",
        3 to "Level 3 — Intermediate (વાતચીત સમજી શકું છું)"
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
            LinearProgressIndicator(
                progress = { (step + 1).toFloat() / totalSteps.toFloat() },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Spacer(Modifier.height(20.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                MitraAvatar(size = 56.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = when (step) {
                            0 -> "Welcome to English Yatra!"
                            1 -> "Your English Starting Point"
                            else -> "Set Your Daily Goal"
                        },
                        fontFamily = FredokaDisplay,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    GujaratiText(
                        text = when (step) {
                            0 -> "ચાલો તમારી અંગ્રેજી યાત્રા વ્યક્તિગત બનાવીએ."
                            1 -> "તમારું હાલનું સ્તર અને હેતુ પસંદ કરો."
                            else -> "રોજ થોડો સમય આપો — સફળતા પાક્કી!"
                        },
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                when (step) {
                    0 -> {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Full Name (તમારું નામ)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input")
                        )
                        Spacer(Modifier.height(18.dp))
                        Text("Preferred Instructional Language", style = MaterialTheme.typography.titleMedium)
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
                        Text("Age Group (Optional)", style = MaterialTheme.typography.titleMedium)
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
                        Text("Current English Proficiency", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        levels.forEach { (lvl, label) ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (proficiency == lvl) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (proficiency == lvl) 2.dp else 1.dp,
                                    color = if (proficiency == lvl) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable { proficiency = lvl }
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (proficiency == lvl) FontWeight.SemiBold else FontWeight.Normal,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        Text("Primary Learning Goal", style = MaterialTheme.typography.titleMedium)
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
                        Text("Choose Daily Learning Target", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(10.dp))
                        listOf(
                            5 to ("Casual • 5 min/day" to "30 XP — હળવી શરૂઆત"),
                            10 to ("Regular • 10 min/day" to "50 XP — ભલામણ કરેલ"),
                            15 to ("Serious • 15 min/day" to "80 XP — ઝડપી પ્રગતિ"),
                            20 to ("Intense • 20 min/day" to "120 XP — સુપર ફ્લુઅન્સી")
                        ).forEach { (mins, pair) ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (dailyMinutes == mins) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    if (dailyMinutes == mins) 2.dp else 1.dp,
                                    if (dailyMinutes == mins) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp)
                                    .clickable { dailyMinutes = mins }
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(pair.first, style = MaterialTheme.typography.titleMedium)
                                        GujaratiText(pair.second, fontSize = 13.sp)
                                    }
                                    Text(
                                        "${mins}m",
                                        fontFamily = FredokaDisplay,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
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
                        OutlinedButton(
                            onClick = { step-- },
                            modifier = Modifier.weight(1f).height(52.dp)
                        ) { Text("Back") }
                    }
                    Button(
                        onClick = { step++ },
                        modifier = Modifier.weight(1f).height(52.dp).testTag("onboarding_next_button")
                    ) { Text("Next • આગળ") }
                }
            } else {
                Button(
                    onClick = {
                        onComplete(name, language, ageGroup, proficiency, goal, dailyMinutes, false)
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("onboarding_finish_button")
                ) {
                    Text("Start My Journey • શરૂ કરો", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        onComplete(name, language, ageGroup, proficiency, goal, dailyMinutes, true)
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Take Placement Test First")
                }
            }
        }
    }
}
