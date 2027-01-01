package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.LocalLearningStore
import com.example.data.curriculum.DuelQuestion
import com.example.data.curriculum.LearningHubCatalog
import com.example.ui.components.GujaratiText
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraStamp
import com.example.ui.components.YatraTopBar
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke
import kotlinx.coroutines.delay

private enum class DuelPhase { INTRO, PLAYING, SUMMARY }

@Composable
fun CircleDuelScreen(
    onAwardXp: (Long, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var phase by remember { mutableStateOf(DuelPhase.INTRO) }
    var questions by remember { mutableStateOf<List<DuelQuestion>>(emptyList()) }
    var qIdx by remember { mutableIntStateOf(0) }
    var secondsLeft by remember { mutableIntStateOf(60) }
    var score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var bestCombo by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var answeredCount by remember { mutableIntStateOf(0) }
    var lastAnswerRight by remember { mutableStateOf<Boolean?>(null) }
    var bestScore by remember { mutableIntStateOf(LocalLearningStore.getDuelBestScore(context)) }
    var isNewRecord by remember { mutableStateOf(false) }

    val startDuel: () -> Unit = {
        questions = LearningHubCatalog.duelQuestions.shuffled()
        qIdx = 0
        secondsLeft = 60
        score = 0
        combo = 0
        bestCombo = 0
        correctCount = 0
        answeredCount = 0
        lastAnswerRight = null
        isNewRecord = false
        phase = DuelPhase.PLAYING
    }

    LaunchedEffect(phase, secondsLeft) {
        if (phase == DuelPhase.PLAYING && secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        } else if (phase == DuelPhase.PLAYING && secondsLeft == 0) {
            phase = DuelPhase.SUMMARY
            isNewRecord = LocalLearningStore.saveDuelScore(context, score)
            bestScore = LocalLearningStore.getDuelBestScore(context)
            val xp = (15L + (correctCount * 3L)).coerceAtMost(60L)
            onAwardXp(xp, "60-second Circle Duel ($score pts)")
        }
    }

    YatraAtmosphericBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            YatraTopBar(
                title = "60-Second Duel",
                subtitleGu = "ઝડપી શબ્દભંડોળ અને વ્યાકરણ ચેલેન્જ",
                onBack = onBack,
                backTestTag = "duel_back_button",
                leadingIcon = Icons.Rounded.Bolt
            )
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = YatraLayout.maxContentWidth)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = YatraLayout.screenHorizontal, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (phase) {
                        DuelPhase.INTRO -> {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(YatraRadius.card),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(YatraStroke.hairline, YatraColors.borderStrong),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(22.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        YatraStamp(text = "Personal Best: $bestScore pts")
                                        Text(
                                            text = "Beat the clock in 60 seconds",
                                            fontFamily = EditorialSerif,
                                            fontSize = 28.sp,
                                            textAlign = TextAlign.Center,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        GujaratiText(
                                            text = "સતત સાચા જવાબથી કોમ્બો મલ્ટિપ્લાયર વધે છે. પછી તમારા Study Circle મિત્રોને ચેલેન્જ મોકલો!",
                                            fontSize = 14.sp,
                                            textAlign = TextAlign.Center,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        YatraPrimaryButton(
                                            text = "Start 60s Duel",
                                            leadingIcon = Icons.Rounded.Bolt,
                                            onClick = startDuel,
                                            modifier = Modifier.fillMaxWidth().testTag("duel_start_button")
                                        )
                                    }
                                }
                            }
                        }

                        DuelPhase.PLAYING -> {
                            val current = questions[qIdx % questions.size]
                            item {
                                Surface(
                                    shape = RoundedCornerShape(YatraRadius.card),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Score: $score",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            YatraStamp(
                                                text = if (combo >= 2) "${combo}x Streak" else "Warming up"
                                            )
                                            Text(
                                                text = "${secondsLeft}s",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (secondsLeft <= 10) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { secondsLeft / 60f },
                                            color = if (secondsLeft <= 10) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                            trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                        )
                                    }
                                }
                            }

                            item {
                                val shuffledOptions = remember(current.id, qIdx) { current.options.shuffled() }
                                Surface(
                                    shape = RoundedCornerShape(YatraRadius.card),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.5.dp,
                                        when (lastAnswerRight) {
                                            true -> YatraColors.success
                                            false -> MaterialTheme.colorScheme.error
                                            null -> YatraColors.borderStrong
                                        }
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(18.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        YatraEyebrow(current.tag)
                                        Text(
                                            text = current.prompt,
                                            fontFamily = EditorialSerif,
                                            fontSize = 24.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        shuffledOptions.forEachIndexed { idx, opt ->
                                            Surface(
                                                onClick = {
                                                    answeredCount += 1
                                                    val isRight = opt == current.correct
                                                    lastAnswerRight = isRight
                                                    if (isRight) {
                                                        combo += 1
                                                        if (combo > bestCombo) bestCombo = combo
                                                        correctCount += 1
                                                        val multiplier = when {
                                                            combo >= 6 -> 3
                                                            combo >= 3 -> 2
                                                            else -> 1
                                                        }
                                                        score += 10 * multiplier
                                                    } else {
                                                        combo = 0
                                                    }
                                                    qIdx += 1
                                                },
                                                shape = RoundedCornerShape(YatraRadius.field),
                                                color = YatraColors.mutedSurface,
                                                border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("duel_option_$idx")
                                            ) {
                                                Text(
                                                    text = opt,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        DuelPhase.SUMMARY -> {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(YatraRadius.card),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                    modifier = Modifier.fillMaxWidth().testTag("duel_summary_card")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(22.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        YatraEyebrow(if (isNewRecord) "New Personal Record!" else "Duel Complete")
                                        Text(
                                            text = "$score pts",
                                            fontFamily = EditorialSerif,
                                            fontSize = 44.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "$correctCount / $answeredCount correct  ·  Best combo ${bestCombo}x  ·  High score $bestScore",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                        YatraPrimaryButton(
                                            text = "Play again",
                                            onClick = startDuel,
                                            modifier = Modifier.fillMaxWidth().testTag("duel_play_again")
                                        )
                                        YatraSecondaryButton(
                                            text = "Challenge Study Circle",
                                            leadingIcon = Icons.Rounded.Share,
                                            onClick = {
                                                val msg = "I just scored $score points ($correctCount/$answeredCount right, ${bestCombo}x streak) in the English Yatra 60-Second Duel! Think you can beat my score?"
                                                val intent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, msg)
                                                }
                                                context.startActivity(Intent.createChooser(intent, "Challenge a friend"))
                                            },
                                            modifier = Modifier.fillMaxWidth().testTag("duel_share_challenge")
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}
