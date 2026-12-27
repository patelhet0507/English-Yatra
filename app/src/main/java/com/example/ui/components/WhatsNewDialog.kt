package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.IconButton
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
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraRadius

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
                fadeIn(tween(260)) + scaleIn(
                    animationSpec = tween(300, easing = YatraMotion.StandardEase),
                    initialScale = 0.94f
                )
            }
        ) {
            Surface(
                shape = RoundedCornerShape(YatraRadius.dialog),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 24.dp)
                    .fillMaxWidth()
                    .widthIn(max = 500.dp)
                    .heightIn(max = 680.dp)
                    .testTag("whats_new_dialog")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(YatraColors.sageWash)
                            .padding(start = 22.dp, end = 8.dp, top = 16.dp, bottom = 18.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(end = 40.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                YatraPillBadge(
                                    text = "v${latest.version}",
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                                if (latest.releaseDate.isNotBlank()) {
                                    Text(
                                        text = latest.releaseDate,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "What’s New",
                                fontFamily = EditorialSerif,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.semantics { heading() }
                            )
                            Text(
                                text = latest.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (latest.titleGu.isNotBlank()) {
                                Spacer(Modifier.height(2.dp))
                                GujaratiText(
                                    text = latest.titleGu,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = { onAcknowledge(latest.version) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .testTag("whats_new_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Dismiss What's New",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Scrollable release highlights
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 22.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (latest.summary.isNotBlank()) {
                            Text(
                                text = latest.summary,
                                fontFamily = ReadingSerif,
                                style = MaterialTheme.typography.bodyMedium,
                                lineHeight = 22.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
                            )
                        }

                        if (missedEarlier.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = YatraColors.clayWash,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.History,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    val count = missedEarlier.size
                                    val labels = missedEarlier.joinToString(", ") { "v${it.version}" }
                                    Text(
                                        text = "You also missed $count earlier ${if (count == 1) "release" else "releases"} ($labels). View full history below.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            latest.items.take(6).forEach { item ->
                                WhatsNewHighlightRow(item = item)
                            }
                        }

                        if (latest.items.size > 6) {
                            Text(
                                text = "+ ${latest.items.size - 6} more updates in full release notes",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))

                    // Action footer
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        YatraPrimaryButton(
                            text = "Got it",
                            onClick = { onAcknowledge(latest.version) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("whats_new_got_it_button")
                        )
                        YatraSecondaryButton(
                            text = "View Full Release History",
                            onClick = { onViewHistory(latest.version) },
                            leadingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                            height = 48.dp,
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
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .size(34.dp)
                .background(style.containerColor, CircleShape),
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = style.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    letterSpacing = 0.9.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = style.contentColor
                )
            }
            Text(
                text = item.text,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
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
