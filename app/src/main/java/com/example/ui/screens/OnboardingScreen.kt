package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.AppLogoBadge
import com.example.ui.components.GujaratiText
import com.example.ui.components.StreakLogoMood
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraAnimatedCheck
import com.example.ui.components.YatraGuideMascot
import com.example.ui.components.YatraMascotBubble
import com.example.ui.components.YatraRouteBackdrop
import com.example.ui.components.YatraFilterChip
import com.example.ui.components.YatraMotion
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraTextField
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke

private data class OnboardingChapter(
    val eyebrow: String,
    val title: String,
    val subtitleGu: String
)

private val ONBOARDING_CHAPTERS = listOf(
    OnboardingChapter("Chapter 01 · Welcome", "Tell us a little about you", "ચાલો તમારી અંગ્રેજી યાત્રા વ્યક્તિગત બનાવીએ."),
    OnboardingChapter("Chapter 02 · Starting Point", "Where are you starting today?", "તમારું હાલનું સ્તર અને હેતુ પસંદ કરો."),
    OnboardingChapter("Chapter 03 · Daily Rhythm", "Set a calm daily pace", "રોજ થોડો સમય આપો — સફળતા પાક્કી!")
)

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
        0 to ("Starting Fresh" to "બિલકુલ નથી આવડતું — A-Z થી શરૂઆત"),
        1 to ("Basic Words" to "થોડા શબ્દો આવડે છે"),
        2 to ("Simple Sentences" to "સાદા વાક્યો બનાવી શકું છું"),
        3 to ("Intermediate" to "વાતચીત સમજી અને બોલી શકું છું")
    )

    BackHandler(enabled = step > 0) { step -= 1 }

    YatraAtmosphericBackground {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            YatraRouteBackdrop(modifier = Modifier.fillMaxSize())
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = YatraLayout.maxNarrowWidth)
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                // Journey progress header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AppLogoBadge(size = 34.dp, cornerRadius = 10.dp, mood = StreakLogoMood.CALM)
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        repeat(totalSteps) { index ->
                            val active = index <= step
                            val current = index == step
                            val color by animateColorAsState(
                                targetValue = when {
                                    current -> MaterialTheme.colorScheme.secondary
                                    active -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                },
                                animationSpec = tween(YatraMotion.DurationStandard),
                                label = "onboarding_segment"
                            )
                            val segmentHeight by animateDpAsState(
                                targetValue = if (current) 6.dp else 4.dp,
                                animationSpec = tween(YatraMotion.DurationStandard, easing = YatraMotion.StandardEase),
                                label = "onboarding_segment_height"
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(segmentHeight)
                                    .clip(RoundedCornerShape(50))
                                    .background(color)
                            )
                        }
                    }
                    Text(
                        text = "${step + 1} / $totalSteps",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(26.dp))

                // Chapter title block
                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        if (reducedMotion) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        else (fadeIn(tween(YatraMotion.DurationStandard)) +
                            slideInHorizontally(tween(YatraMotion.DurationStandard)) { it / 14 }) togetherWith
                            fadeOut(tween(YatraMotion.DurationFast))
                    },
                    label = "onboarding_header"
                ) { currentStep ->
                    val chapter = ONBOARDING_CHAPTERS[currentStep]
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        YatraEyebrow(chapter.eyebrow)
                        Text(
                            text = chapter.title,
                            fontFamily = EditorialSerif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 33.sp,
                            lineHeight = 37.sp,
                            letterSpacing = (-0.4).sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        GujaratiText(text = chapter.subtitleGu, fontSize = 14.sp)
                    }
                }

                Spacer(Modifier.height(22.dp))

                // Step body
                AnimatedContent(
                    targetState = step,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    transitionSpec = {
                        if (reducedMotion) {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        } else {
                            val dir = if (targetState >= initialState) 1 else -1
                            (fadeIn(tween(YatraMotion.DurationStandard)) +
                                slideInHorizontally(tween(YatraMotion.DurationStandard, easing = YatraMotion.StandardEase)) { dir * (it / 10) }) togetherWith
                                (fadeOut(tween(YatraMotion.DurationFast)) +
                                    slideOutHorizontally(tween(YatraMotion.DurationFast)) { -dir * (it / 14) })
                        }
                    },
                    label = "onboarding_step_content"
                ) { currentStep ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        when (currentStep) {
                            0 -> {
                                YatraMascotBubble(
                                    text = "Namaste! I will travel with you.",
                                    subtitleGu = "નમસ્તે! હું તમારો યાત્રા સાથી છું.",
                                    mascotSize = 64.dp
                                )
                                Spacer(Modifier.height(4.dp))
                                YatraTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = "Your name · તમારું નામ",
                                    placeholder = "e.g. Het",
                                    modifier = Modifier.testTag("onboarding_name_input")
                                )
                                Spacer(Modifier.height(10.dp))
                                FieldCaption("Explanation language", "સમજાવટની ભાષા")
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    LanguageCard(
                                        glyph = "અ",
                                        title = "ગુજરાતી",
                                        caption = "Recommended",
                                        selected = language == "gu",
                                        onClick = { language = "gu" },
                                        modifier = Modifier.weight(1f)
                                    )
                                    LanguageCard(
                                        glyph = "A",
                                        title = "English",
                                        caption = "Immersion",
                                        selected = language == "en",
                                        onClick = { language = "en" },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                FieldCaption("Life stage", "તમારો તબક્કો (વૈકલ્પિક)")
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ages.forEach { option ->
                                        YatraFilterChip(
                                            text = option,
                                            selected = ageGroup == option,
                                            onClick = { ageGroup = option }
                                        )
                                    }
                                }
                            }

                            1 -> {
                                FieldCaption("Current comfort level", "તમારું હાલનું સ્તર")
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
                                        shape = RoundedCornerShape(YatraRadius.field),
                                        color = bg,
                                        border = BorderStroke(if (selected) YatraStroke.emphasis else YatraStroke.hairline, border),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .tactilePressScale(interaction, pressedScale = 0.985f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                                        ) {
                                            Text(
                                                text = "0$lvl",
                                                fontFamily = EditorialSerif,
                                                fontSize = 26.sp,
                                                color = if (selected) MaterialTheme.colorScheme.primary else YatraColors.onSurfaceMuted
                                            )
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(1.dp)
                                            ) {
                                                Text(
                                                    text = pair.first,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                GujaratiText(pair.second, fontSize = 12.5.sp)
                                            }
                                            SelectionMark(selected)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                FieldCaption("What brings you here?", "તમારો હેતુ શું છે?")
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    goals.forEach { option ->
                                        YatraFilterChip(
                                            text = option,
                                            selected = goal == option,
                                            onClick = { goal = option }
                                        )
                                    }
                                }
                            }

                            else -> {
                                FieldCaption("Daily practice pace", "રોજની પ્રેક્ટિસ")
                                listOf(
                                    5 to ("Gentle" to "30 XP — હળવી શરૂઆત"),
                                    10 to ("Steady · Recommended" to "50 XP — ભલામણ કરેલ"),
                                    15 to ("Focused" to "80 XP — ઝડપી પ્રગતિ"),
                                    20 to ("Dedicated" to "120 XP — સુપર ફ્લુઅન્સી")
                                ).forEach { (mins, pair) ->
                                    val selected = dailyMinutes == mins
                                    val bg by animateColorAsState(
                                        targetValue = if (selected) YatraColors.clayWash else MaterialTheme.colorScheme.surface,
                                        animationSpec = tween(YatraMotion.DurationFast),
                                        label = "goal_bg"
                                    )
                                    val border by animateColorAsState(
                                        targetValue = if (selected) MaterialTheme.colorScheme.secondary else YatraColors.hairlineBorder,
                                        animationSpec = tween(YatraMotion.DurationFast),
                                        label = "goal_border"
                                    )
                                    val interaction = remember { MutableInteractionSource() }
                                    Surface(
                                        onClick = { dailyMinutes = mins },
                                        interactionSource = interaction,
                                        shape = RoundedCornerShape(YatraRadius.field),
                                        color = bg,
                                        border = BorderStroke(if (selected) YatraStroke.emphasis else YatraStroke.hairline, border),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .tactilePressScale(interaction, pressedScale = 0.985f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    pair.first,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                GujaratiText(pair.second, fontSize = 12.5.sp)
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Row(verticalAlignment = Alignment.Bottom) {
                                                    Text(
                                                        text = mins.toString().padStart(2, '0'),
                                                        fontFamily = EditorialSerif,
                                                        fontSize = 30.sp,
                                                        color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    Text(
                                                        text = " min",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.padding(bottom = 6.dp)
                                                    )
                                                }
                                                SelectionMark(selected)
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "You can change your pace, goal and reminders anytime in Settings.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Journey footer actions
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
                        text = "Begin My Journey",
                        onClick = {
                            onComplete(name, language, ageGroup, proficiency, goal, dailyMinutes, false)
                        },
                        height = YatraLayout.buttonHeightHero,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_finish_button")
                    )
                    Spacer(Modifier.height(8.dp))
                    YatraSecondaryButton(
                        text = "Take the placement test first",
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

@Composable
private fun FieldCaption(title: String, subtitleGu: String) {
    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        GujaratiText(text = subtitleGu, fontSize = 12.sp)
    }
}

@Composable
private fun SelectionMark(selected: Boolean) {
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = tween(YatraMotion.DurationFast),
        label = "selection_mark_bg"
    )
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else YatraColors.borderStrong, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            YatraAnimatedCheck(
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.5.dp,
                modifier = Modifier
                    .size(14.dp)
                    .semantics { contentDescription = "Selected" }
            )
        }
    }
}

@Composable
private fun LanguageCard(
    glyph: String,
    title: String,
    caption: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val bg by animateColorAsState(
        targetValue = if (selected) YatraColors.sageWash else MaterialTheme.colorScheme.surface,
        animationSpec = tween(YatraMotion.DurationFast),
        label = "lang_bg"
    )
    val border by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else YatraColors.hairlineBorder,
        animationSpec = tween(YatraMotion.DurationFast),
        label = "lang_border"
    )
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(YatraRadius.field),
        color = bg,
        border = BorderStroke(if (selected) YatraStroke.emphasis else YatraStroke.hairline, border),
        modifier = modifier.tactilePressScale(interaction, pressedScale = 0.97f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = glyph,
                    fontFamily = EditorialSerif,
                    fontSize = 28.sp,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                SelectionMark(selected)
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
