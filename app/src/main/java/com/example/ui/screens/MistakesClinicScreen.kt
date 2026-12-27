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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.Lightbulb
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.example.ui.components.YatraEmptyState
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraMotion
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraStamp
import com.example.ui.components.YatraTopBar
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.components.rememberShakeOffset
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.ReadingSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraEyebrowStyle
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke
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
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = YatraLayout.screenHorizontal, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    YatraCard(
                        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 26.dp),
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
                                    .size(68.dp)
                                    .clip(RoundedCornerShape(YatraRadius.hero))
                                    .background(YatraColors.successContainer)
                                    .graphicsLayer {
                                        scaleX = badgeScale
                                        scaleY = badgeScale
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Clinic complete",
                                    tint = YatraColors.success,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            YatraEyebrow(
                                text = "Corrections ledger sealed",
                                color = YatraColors.success,
                                markerColor = YatraColors.success
                            )
                            Text(
                                text = "Clinic complete",
                                fontFamily = EditorialSerif,
                                fontSize = 33.sp,
                                lineHeight = 37.sp,
                                letterSpacing = (-0.3).sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = "$correctCount",
                                    fontFamily = EditorialSerif,
                                    fontSize = 42.sp,
                                    lineHeight = 44.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "/ ${items.size} corrected",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(YatraColors.hairlineBorder)
                            )
                            GujaratiText(
                                text = "તમે $correctCount / ${items.size} સામાન્ય ભૂલો સુધારી લીધી! (+20 XP & +5 Gems)",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp)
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
                    subtitleGu = if (items.isEmpty()) {
                        "કોઈ ભૂલો નથી"
                    } else {
                        "સામાન્ય ગુજરાતી-અંગ્રેજી ભૂલો સુધારો (${idx + 1}/${items.size})"
                    },
                    onBack = onBack,
                    backTestTag = "clinic_back_button"
                )

                if (items.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        YatraEmptyState(
                            icon = Icons.Rounded.Healing,
                            title = "No corrections filed",
                            subtitleGu = "હાલમાં સુધારવા માટે કોઈ ભૂલ નથી.",
                            actionLabel = "Back",
                            onAction = onBack,
                            modifier = Modifier.widthIn(max = 460.dp)
                        )
                    }
                } else {
                    val progress = (idx + 1).toFloat() / items.size.toFloat()

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .align(Alignment.CenterHorizontally)
                            .padding(horizontal = YatraLayout.screenHorizontal)
                            .padding(top = 12.dp, bottom = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            YatraEyebrow("Corrections ledger")
                            Spacer(Modifier.weight(1f))
                            Text(
                                text = (idx + 1).toString().padStart(2, '0'),
                                fontFamily = EditorialSerif,
                                fontSize = 20.sp,
                                lineHeight = 22.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = " / ${items.size.toString().padStart(2, '0')}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        AnimatedProgressBar(
                            progress = progress,
                            height = 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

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
                                    .padding(horizontal = YatraLayout.screenHorizontal)
                                    .padding(top = 10.dp, bottom = 28.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    YatraStamp(
                                        text = item.category,
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Spacer(Modifier.weight(1f))
                                    Text(
                                        text = "Entry ${currentIdx + 1} of ${items.size}".uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        letterSpacing = 1.1.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                // Annotated journal entry: what was written vs. the refined line.
                                Surface(
                                    shape = RoundedCornerShape(YatraRadius.card),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                                    shadowElevation = 0.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(18.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .clip(RoundedCornerShape(1.dp))
                                                    .background(YatraColors.destructive)
                                            )
                                            Text(
                                                text = "YOU WROTE",
                                                style = YatraEyebrowStyle,
                                                color = YatraColors.destructive
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = null,
                                                tint = YatraColors.destructive,
                                                modifier = Modifier
                                                    .padding(top = 3.dp)
                                                    .size(16.dp)
                                            )
                                            Text(
                                                text = item.wrongSentence,
                                                fontFamily = ReadingSerif,
                                                fontSize = 18.sp,
                                                lineHeight = 26.sp,
                                                color = if (answered) {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                },
                                                textDecoration = if (answered) {
                                                    TextDecoration.LineThrough
                                                } else {
                                                    TextDecoration.None
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        AnimatedVisibility(visible = answered) {
                                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(1.dp)
                                                        .background(YatraColors.hairlineBorder)
                                                )
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(5.dp)
                                                            .clip(RoundedCornerShape(1.dp))
                                                            .background(YatraColors.success)
                                                    )
                                                    Text(
                                                        text = "REFINED",
                                                        style = YatraEyebrowStyle,
                                                        color = YatraColors.success
                                                    )
                                                }
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(
                                                        text = item.rightSentence,
                                                        fontFamily = ReadingSerif,
                                                        fontSize = 18.sp,
                                                        lineHeight = 26.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = YatraColors.success,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    SpeakerIconButton(
                                                        onClick = { tts.speak(item.rightSentence) },
                                                        contentDescription = "Listen correct sentence",
                                                        tint = YatraColors.success
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Column(
                                    modifier = Modifier.padding(horizontal = 2.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    YatraEyebrow("Choose the refined phrasing")
                                    GujaratiText(
                                        text = item.promptGu,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                item.options.forEachIndexed { optionIndex, option ->
                                    val chosen = selected == option
                                    val correctOpt = option == item.correctOption
                                    val bg by animateColorAsState(
                                        targetValue = when {
                                            answered && correctOpt -> YatraColors.successContainer
                                            chosen && !correctOpt -> YatraColors.destructiveContainer
                                            else -> MaterialTheme.colorScheme.surface
                                        },
                                        label = "clinic_opt_bg"
                                    )
                                    val border by animateColorAsState(
                                        targetValue = when {
                                            answered && correctOpt -> YatraColors.success
                                            chosen && !correctOpt -> YatraColors.destructive
                                            else -> YatraColors.hairlineBorder
                                        },
                                        label = "clinic_opt_border"
                                    )
                                    val content by animateColorAsState(
                                        targetValue = when {
                                            answered && correctOpt -> YatraColors.onSuccessContainer
                                            chosen && !correctOpt -> YatraColors.onDestructiveContainer
                                            else -> MaterialTheme.colorScheme.onSurface
                                        },
                                        label = "clinic_opt_content"
                                    )
                                    val markerBg = when {
                                        answered && correctOpt -> YatraColors.success.copy(alpha = 0.14f)
                                        chosen && !correctOpt -> YatraColors.destructive.copy(alpha = 0.12f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                    val emitted = answered && correctOpt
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
                                        enabled = !answered,
                                        interactionSource = optInteraction,
                                        shape = RoundedCornerShape(YatraRadius.button),
                                        color = bg,
                                        border = BorderStroke(
                                            if (emitted || (chosen && !correctOpt)) {
                                                YatraStroke.selected
                                            } else {
                                                YatraStroke.hairline
                                            },
                                            border
                                        ),
                                        shadowElevation = 0.dp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 52.dp)
                                            .tactilePressScale(optInteraction, pressedScale = 0.98f, enabled = !answered)
                                            .then(
                                                if (chosen && !correctOpt) {
                                                    Modifier.offset { IntOffset(shakeOffset.roundToInt(), 0) }
                                                } else {
                                                    Modifier
                                                }
                                            )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(26.dp)
                                                    .clip(RoundedCornerShape(YatraRadius.xs))
                                                    .background(markerBg),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                when {
                                                    emitted -> Icon(
                                                        imageVector = Icons.Rounded.Check,
                                                        contentDescription = null,
                                                        tint = YatraColors.success,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    chosen && !correctOpt -> Icon(
                                                        imageVector = Icons.Rounded.Close,
                                                        contentDescription = null,
                                                        tint = YatraColors.destructive,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                    else -> Text(
                                                        text = ('A' + optionIndex).toString(),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            Text(
                                                text = option,
                                                fontFamily = ReadingSerif,
                                                fontSize = 17.sp,
                                                lineHeight = 23.sp,
                                                color = content,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }

                                AnimatedVisibility(visible = answered) {
                                    val accent = if (isRight) YatraColors.success else YatraColors.warning
                                    val labelColor = if (isRight) YatraColors.success else YatraColors.onWarningContainer
                                    val container = if (isRight) YatraColors.successContainer else YatraColors.warningContainer
                                    val content = if (isRight) YatraColors.onSuccessContainer else YatraColors.onWarningContainer

                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(YatraRadius.card),
                                            color = container,
                                            border = BorderStroke(YatraStroke.hairline, accent.copy(alpha = 0.4f)),
                                            shadowElevation = 0.dp,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(16.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (isRight) {
                                                            Icons.Rounded.CheckCircle
                                                        } else {
                                                            Icons.Rounded.Lightbulb
                                                        },
                                                        contentDescription = null,
                                                        tint = accent,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = if (isRight) "CORRECT" else "REMEMBER",
                                                        style = YatraEyebrowStyle,
                                                        color = labelColor
                                                    )
                                                }
                                                GujaratiText(
                                                    text = (if (isRight) "શાબાશ! " else "યાદ રાખો: ") + item.explanationGu,
                                                    fontSize = 14.sp,
                                                    color = content
                                                )
                                            }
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
                                            trailingIcon = if (idx < items.lastIndex) {
                                                Icons.AutoMirrored.Rounded.ArrowForward
                                            } else {
                                                Icons.Rounded.Check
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
}
