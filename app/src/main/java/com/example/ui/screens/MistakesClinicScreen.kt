package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.rememberTtsManager
import com.example.data.curriculum.StoriesAndClinicData
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.GujaratiText
import com.example.ui.components.SpeakerIconButton
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraCard
import com.example.ui.components.YatraMotion
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraTopBar
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.components.rememberShakeOffset
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.HeartCoral
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.YatraLayout
import kotlin.math.roundToInt

@Composable
fun MistakesClinicScreen(
    onAwardXp: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val tts = rememberTtsManager()
    val items = StoriesAndClinicData.mistakesClinic
    val reducedMotion = rememberPrefersReducedMotion()
    var idx by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<String?>(null) }
    var correctCount by remember { mutableIntStateOf(0) }
    var done by remember { mutableStateOf(false) }
    var wrongShakeTrigger by remember { mutableIntStateOf(0) }

    YatraAtmosphericBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            if (done) {
                YatraTopBar(
                    title = "Mistakes Clinic",
                    subtitleGu = "અભ્યાસ પૂર્ણ થયો",
                    onBack = onBack,
                    leadingIcon = Icons.Rounded.Healing
                )
                var celebrated by remember { mutableStateOf(reducedMotion) }
                LaunchedEffect(Unit) { celebrated = true }
                val badgeScale by animateFloatAsState(
                    targetValue = if (celebrated) 1f else 0.7f,
                    animationSpec = YatraMotion.BouncySpring,
                    label = "clinic_badge_scale"
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    YatraCard(
                        contentPadding = PaddingValues(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 460.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(SuccessContainer, shape = RoundedCornerShape(20.dp))
                                    .graphicsLayer {
                                        scaleX = badgeScale
                                        scaleY = badgeScale
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = "Clinic complete",
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Text(
                                "Clinic complete",
                                fontFamily = FredokaDisplay,
                                fontSize = 31.sp,
                                fontWeight = FontWeight.Normal
                            )
                            GujaratiText(
                                "તમે $correctCount / ${items.size} સામાન્ય ભૂલો સુધારી લીધી! (+20 XP & +5 Gems)",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                YatraSecondaryButton(
                                    text = "Again",
                                    leadingIcon = Icons.Rounded.Refresh,
                                    onClick = {
                                        idx = 0
                                        selected = null
                                        correctCount = 0
                                        done = false
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                YatraPrimaryButton(
                                    text = "Done",
                                    onClick = onBack,
                                    height = YatraLayout.buttonHeightCompact,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            } else {

        YatraTopBar(
            title = "Mistakes Clinic",
            subtitleGu = "સામાન્ય ગુજરાતી-અંગ્રેજી ભૂલો સુધારો (${idx + 1}/${items.size})",
            onBack = onBack,
            backTestTag = "clinic_back_button"
        )

        AnimatedProgressBar(
            progress = (idx + 1).toFloat() / items.size.toFloat(),
            height = 7.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )

        AnimatedContent(
            targetState = idx,
            transitionSpec = {
                if (reducedMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    (slideInHorizontally(tween(YatraMotion.DurationStandard, easing = YatraMotion.StandardEase)) { it / 5 } + fadeIn()) togetherWith
                        (slideOutHorizontally(tween(YatraMotion.DurationFast)) { -it / 6 } + fadeOut())
                }
            },
            label = "clinic_question_transition",
            modifier = Modifier.fillMaxSize()
        ) { currentIdx ->
            val item = items[currentIdx]
            val answered = selected != null
            val isRight = selected == item.correctOption
            val shakeOffset = rememberShakeOffset(wrongShakeTrigger)

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            item.category,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    YatraCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "COMMON MISTAKE",
                                style = MaterialTheme.typography.labelSmall,
                                color = HeartCoral,
                                fontWeight = FontWeight.Bold
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Close, contentDescription = null, tint = HeartCoral)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    item.wrongSentence,
                                    style = MaterialTheme.typography.titleMedium,
                                    textDecoration = if (answered) TextDecoration.LineThrough else TextDecoration.None
                                )
                            }
                            AnimatedVisibility(visible = answered) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        item.rightSentence,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = SuccessGreen,
                                        modifier = Modifier.weight(1f)
                                    )
                                    SpeakerIconButton(
                                        onClick = { tts.speak(item.rightSentence) },
                                        contentDescription = "Listen correct sentence",
                                        tint = SuccessGreen
                                    )
                                }
                            }
                        }
                    }

                    GujaratiText(
                        item.promptGu,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    item.options.forEach { option ->
                        val chosen = selected == option
                        val correctOpt = option == item.correctOption
                        val bg by animateColorAsState(
                            targetValue = when {
                                answered && correctOpt -> SuccessContainer
                                chosen && !correctOpt -> MaterialTheme.colorScheme.errorContainer
                                else -> MaterialTheme.colorScheme.surface
                            },
                            label = "clinic_opt_bg"
                        )
                        val border by animateColorAsState(
                            targetValue = when {
                                answered && correctOpt -> SuccessGreen
                                chosen && !correctOpt -> HeartCoral
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.72f)
                            },
                            label = "clinic_opt_border"
                        )
                        val optInteraction = remember(option) { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                if (!answered) {
                                    selected = option
                                    if (option == item.correctOption) {
                                        correctCount++
                                    } else {
                                        wrongShakeTrigger++
                                    }
                                }
                            },
                            interactionSource = optInteraction,
                            shape = RoundedCornerShape(16.dp),
                            color = bg,
                            border = BorderStroke(if (chosen || (answered && correctOpt)) 2.dp else 1.dp, border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .tactilePressScale(optInteraction, pressedScale = 0.98f, enabled = !answered)
                                .then(
                                    if (chosen && !correctOpt) {
                                        Modifier.offset { IntOffset(shakeOffset.roundToInt(), 0) }
                                    } else {
                                        Modifier
                                    }
                                )
                        ) {
                            Text(
                                option,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = answered) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            YatraCard(
                                containerColor = if (isRight) SuccessContainer else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                                borderColor = if (isRight) SuccessGreen.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                                contentPadding = PaddingValues(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                GujaratiText(
                                    (if (isRight) "શાબાશ! " else "યાદ રાખો: ") + item.explanationGu,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            YatraPrimaryButton(
                                text = if (idx < items.lastIndex) "Next Mistake" else "Finish Clinic",
                                onClick = {
                                    if (idx < items.lastIndex) {
                                        idx++
                                        selected = null
                                    } else {
                                        onAwardXp()
                                        done = true
                                    }
                                },
                                height = YatraLayout.buttonHeightPrimary,
                                modifier = Modifier.fillMaxWidth()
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
