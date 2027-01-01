package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.LocalLearningStore
import com.example.core.rememberTtsManager
import com.example.data.curriculum.LearningHubCatalog
import com.example.ui.components.GujaratiText
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraStamp
import com.example.ui.components.YatraTopBar
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke

@Composable
fun GoalTracksScreen(
    onAwardXp: (Long, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val tts = rememberTtsManager()

    val tracks = LearningHubCatalog.goalTracks
    var activeTrackId by remember { mutableStateOf(LocalLearningStore.getActiveTrackId(context)) }
    var completedSteps by remember { mutableStateOf(LocalLearningStore.getCompletedTrackSteps(context)) }
    var expandedStepId by remember { mutableStateOf<String?>(null) }

    val activeTrack = tracks.firstOrNull { it.id == activeTrackId } ?: tracks.first()
    val trackAccent = Color(activeTrack.colorHex)
    val completedCount = activeTrack.steps.count { it.id in completedSteps }
    val progress = if (activeTrack.steps.isNotEmpty()) completedCount.toFloat() / activeTrack.steps.size else 0f

    YatraAtmosphericBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            YatraTopBar(
                title = "Goal-Specific Tracks",
                subtitleGu = "તમારા લક્ષ્ય પ્રમાણે અંગ્રેજીની તૈયારી",
                onBack = onBack,
                backTestTag = "goal_tracks_back_button",
                leadingIcon = Icons.Rounded.Flag
            )
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = YatraLayout.maxContentWidth)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = YatraLayout.screenHorizontal, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        YatraEyebrow("Choose your active focus track")
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            tracks.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { track ->
                                        val isSelected = track.id == activeTrack.id
                                        val done = track.steps.count { it.id in completedSteps }
                                        val accent = Color(track.colorHex)
                                        Surface(
                                            onClick = {
                                                activeTrackId = track.id
                                                LocalLearningStore.setActiveTrackId(context, track.id)
                                                expandedStepId = null
                                            },
                                            shape = RoundedCornerShape(YatraRadius.card),
                                            color = if (isSelected) accent.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(
                                                if (isSelected) 1.5.dp else YatraStroke.hairline,
                                                if (isSelected) accent else YatraColors.hairlineBorder
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("goal_track_card_${track.id}")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(10.dp)
                                                            .clip(CircleShape)
                                                            .background(accent)
                                                    )
                                                    Text(
                                                        text = "$done/${track.steps.size}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = accent
                                                    )
                                                }
                                                Text(
                                                    text = track.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                GujaratiText(
                                                    text = track.titleGu,
                                                    fontSize = 12.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    // Active track progress header
                    item {
                        Surface(
                            shape = RoundedCornerShape(YatraRadius.card),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(YatraStroke.hairline, YatraColors.borderStrong),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    YatraEyebrow("Active Track")
                                    YatraStamp(text = "$completedCount / ${activeTrack.steps.size} done")
                                }
                                Text(
                                    text = activeTrack.title,
                                    fontFamily = EditorialSerif,
                                    fontSize = 24.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = activeTrack.tagline,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                LinearProgressIndicator(
                                    progress = { progress },
                                    color = trackAccent,
                                    trackColor = trackAccent.copy(alpha = 0.16f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            }
                        }
                    }

                    items(activeTrack.steps, key = { it.id }) { step ->
                        val isDone = step.id in completedSteps
                        val isExpanded = expandedStepId == step.id || expandedStepId == null && step.id == activeTrack.steps.firstOrNull { it.id !in completedSteps }?.id
                        Surface(
                            onClick = { expandedStepId = if (isExpanded) "" else step.id },
                            shape = RoundedCornerShape(YatraRadius.card),
                            color = if (isDone) YatraColors.mutedSurface else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                YatraStroke.hairline,
                                if (isDone) YatraColors.success.copy(alpha = 0.45f) else YatraColors.hairlineBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("track_step_${step.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (isDone) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Completed",
                                            tint = YatraColors.success,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(trackAccent.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(trackAccent)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = step.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        GujaratiText(
                                            text = step.titleGu,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    YatraStamp(text = "+${step.xpReward} XP")
                                }

                                AnimatedVisibility(visible = isExpanded) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        HorizontalDivider(color = YatraColors.hairlineBorder)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Power phrase",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = YatraColors.onSurfaceMuted
                                                )
                                                Text(
                                                    text = "\"${step.keyPhrase}\"",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            IconButton(
                                                onClick = { tts.speakWithAccent(step.keyPhrase, "en-IN", 0.92f) },
                                                modifier = Modifier.testTag("track_tts_${step.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.VolumeUp,
                                                    contentDescription = "Listen to power phrase",
                                                    tint = trackAccent
                                                )
                                            }
                                        }
                                        Text(
                                            text = "Practice task: ${step.prompt}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (!isDone) {
                                            YatraPrimaryButton(
                                                text = "Mark step complete (+${step.xpReward} XP)",
                                                onClick = {
                                                    LocalLearningStore.markTrackStepCompleted(context, step.id)
                                                    completedSteps = LocalLearningStore.getCompletedTrackSteps(context)
                                                    onAwardXp(step.xpReward.toLong(), "Goal track: ${step.title}")
                                                },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("track_complete_${step.id}")
                                            )
                                        }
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
