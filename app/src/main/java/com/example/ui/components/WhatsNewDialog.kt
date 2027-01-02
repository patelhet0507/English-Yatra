package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BuildCircle
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.ChangelogCategory
import com.example.core.ChangelogEntry
import com.example.core.ChangelogItem
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.ReadingSerif
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.TealPrimaryDark
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraElevation
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraSpacing
import com.example.ui.theme.YatraStroke

data class CategoryVisualStyle(
    val icon: ImageVector,
    val containerColor: Color,
    val contentColor: Color,
    val label: String
)

@Composable
fun changelogCategoryStyle(category: ChangelogCategory): CategoryVisualStyle {
    val colors = YatraColors
    return when (category) {
        ChangelogCategory.NEW_FEATURE -> CategoryVisualStyle(
            icon = Icons.Outlined.AutoAwesome,
            containerColor = colors.sageWash,
            contentColor = MaterialTheme.colorScheme.primary,
            label = category.label
        )
        ChangelogCategory.IMPROVEMENT -> CategoryVisualStyle(
            icon = Icons.Outlined.TrendingUp,
            containerColor = colors.tealWash,
            contentColor = MaterialTheme.colorScheme.tertiary,
            label = category.label
        )
        ChangelogCategory.UI_UX -> CategoryVisualStyle(
            icon = Icons.Outlined.Palette,
            containerColor = colors.clayWash,
            contentColor = MaterialTheme.colorScheme.secondary,
            label = category.label
        )
        ChangelogCategory.BUG_FIX -> CategoryVisualStyle(
            icon = Icons.Outlined.BuildCircle,
            containerColor = colors.warningContainer,
            contentColor = colors.warning,
            label = category.label
        )
        ChangelogCategory.SECURITY_PERFORMANCE -> CategoryVisualStyle(
            icon = Icons.Outlined.Shield,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            label = category.label
        )
    }
}

@Composable
fun WhatsNewDialog(
    unseenReleases: List<ChangelogEntry>,
    onAcknowledge: (latestVersion: String) -> Unit,
    onViewHistory: (latestVersion: String) -> Unit
) {
    val latest = unseenReleases.firstOrNull() ?: return
    val missedEarlier = unseenReleases.drop(1)
    val reducedMotion = rememberPrefersReducedMotion()
    var visible by remember { mutableStateOf(reducedMotion) }
    val isDark = YatraColors.isDark

    val heroGradient = remember {
        Brush.linearGradient(listOf(TealPrimaryDark, TealPrimary))
    }

    LaunchedEffect(Unit) {
        visible = true
    }

    Dialog(
        onDismissRequest = { onAcknowledge(latest.version) },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = if (reducedMotion) {
                fadeIn(tween(0))
            } else {
                fadeIn(tween(YatraMotion.DurationFast)) + scaleIn(
                    animationSpec = YatraMotion.SnappySpring,
                    initialScale = 0.91f
                )
            }
        ) {
            Surface(
                shape = RoundedCornerShape(YatraRadius.dialog),
                color = YatraColors.elevatedSurface,
                border = BorderStroke(
                    YatraStroke.hairline,
                    if (isDark) YatraColors.borderStrong.copy(alpha = 0.72f) else YatraColors.hairlineBorder
                ),
                shadowElevation = YatraElevation.modal,
                modifier = Modifier
                    .padding(horizontal = YatraSpacing.lg, vertical = YatraSpacing.xl)
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .heightIn(max = 680.dp)
                    .testTag("whats_new_dialog")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Deep emerald hero header matching AppUpdateDialog & Home Dispatch
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(heroGradient)
                            .padding(start = 22.dp, end = 12.dp, top = 18.dp, bottom = 20.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(end = 44.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                YatraPillBadge(
                                    text = "v${latest.version}",
                                    containerColor = YatraColors.heroAccent,
                                    contentColor = Color(0xFF0B1120)
                                )
                                if (latest.releaseDate.isNotBlank()) {
                                    YatraPillBadge(
                                        text = latest.releaseDate,
                                        containerColor = Color.White.copy(alpha = 0.16f),
                                        contentColor = Color.White
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "What’s New",
                                fontFamily = EditorialSerif,
                                fontSize = 31.sp,
                                lineHeight = 35.sp,
                                fontWeight = FontWeight.Normal,
                                color = Color.White,
                                modifier = Modifier.semantics { heading() }
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = latest.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFA7F3D0)
                            )
                            if (latest.titleGu.isNotBlank()) {
                                Spacer(Modifier.height(3.dp))
                                GujaratiText(
                                    text = latest.titleGu,
                                    fontSize = 13.sp,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }
                        }
                        YatraCircularIconButton(
                            icon = Icons.Rounded.Close,
                            contentDescription = "Dismiss What's New",
                            onClick = { onAcknowledge(latest.version) },
                            tint = Color.White,
                            containerColor = Color.White.copy(alpha = 0.16f),
                            borderColor = Color.White.copy(alpha = 0.28f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .testTag("whats_new_close_button")
                        )
                    }

                    // Scrollable release highlights
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (latest.summary.isNotBlank()) {
                            Text(
                                text = latest.summary,
                                fontFamily = ReadingSerif,
                                style = MaterialTheme.typography.bodyMedium,
                                lineHeight = 22.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.90f)
                            )
                        }

                        if (missedEarlier.isNotEmpty()) {
                            val count = missedEarlier.size
                            val labels = missedEarlier.joinToString(", ") { "v${it.version}" }
                            YatraNoticeBanner(
                                eyebrow = "Catch up",
                                title = "You also missed $count earlier ${if (count == 1) "release" else "releases"}",
                                message = "$labels — view full history below.",
                                icon = Icons.Outlined.History,
                                tone = YatraBannerTone.WARM
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            latest.items.take(6).forEach { item ->
                                WhatsNewHighlightRow(item = item)
                            }
                        }

                        if (latest.items.size > 6) {
                            Text(
                                text = "+ ${latest.items.size - 6} more updates in full release notes",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = YatraColors.hairlineBorder.copy(alpha = 0.85f))

                    // Grounded action footer
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(YatraColors.mutedSurface.copy(alpha = if (isDark) 0.40f else 0.55f))
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        YatraPrimaryButton(
                            text = "Got it",
                            onClick = { onAcknowledge(latest.version) },
                            height = YatraLayout.buttonHeightPrimary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("whats_new_got_it_button")
                        )
                        YatraSecondaryButton(
                            text = "View Full Release History",
                            onClick = { onViewHistory(latest.version) },
                            leadingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                            height = YatraLayout.buttonHeightCompact,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("whats_new_history_button")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WhatsNewHighlightRow(item: ChangelogItem) {
    val style = changelogCategoryStyle(item.category)
    Surface(
        shape = RoundedCornerShape(YatraRadius.field),
        color = YatraColors.mutedSurface.copy(alpha = if (YatraColors.isDark) 0.55f else 0.65f),
        border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder.copy(alpha = 0.8f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(style.containerColor)
                    .border(1.dp, style.contentColor.copy(alpha = 0.22f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = style.icon,
                    contentDescription = style.label,
                    tint = style.contentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = style.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    letterSpacing = 0.9.sp,
                    fontWeight = FontWeight.Bold,
                    color = style.contentColor
                )
                Text(
                    text = item.text,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (item.details.isNotBlank()) {
                    Text(
                        text = item.details,
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
