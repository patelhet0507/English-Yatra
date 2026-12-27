package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.ADMIN_EMAIL
import com.example.core.CoachNotificationCategory
import com.example.core.GeneratedCoachNotification
import com.example.core.LocalNotifHistoryItem
import com.example.core.SmartNotifSettings
import com.example.core.SmartNotificationScheduler
import com.example.core.isCurrentUserAdmin
import com.example.ui.components.GujaratiText
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraCard
import com.example.ui.components.YatraModalDialog
import com.example.ui.components.YatraModalVariant
import com.example.ui.components.YatraPillBadge
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraTopBar
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.TabularMetricStyle
import com.example.ui.theme.YatraLayout
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val HISTORY_FILTERS = listOf(
    "all" to "All",
    "daily_reminder" to "Reminders",
    "vocab_grammar" to "Vocab & Grammar",
    "speaking_listening" to "Speaking",
    "streak_milestone" to "Streaks",
    "weekly_summary" to "Weekly",
    "lesson_suggestion" to "Lessons",
    "release" to "Releases"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NotificationHistoryScreen(
    history: List<LocalNotifHistoryItem>,
    upcomingQueue: List<GeneratedCoachNotification>,
    settings: SmartNotifSettings,
    learnedPreferredHour: Int,
    hasLearnedHabit: Boolean,
    isRefreshingAi: Boolean,
    aiNotice: String?,
    onRefreshAiQueue: () -> Unit,
    onPreviewCoachAlert: () -> Unit,
    onSendCoachToAll: (GeneratedCoachNotification) -> Unit = {},
    onOpenItem: (LocalNotifHistoryItem) -> Unit,
    onOpenQueueRoute: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onClearHistory: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    if (!isCurrentUserAdmin()) {
        YatraAtmosphericBackground {
            Column(modifier = Modifier.fillMaxSize()) {
                YatraTopBar(
                    title = "Coach Inbox & History",
                    onBack = onBack,
                    backTestTag = "notif_history_locked_back_button"
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    YatraCard(
                        shape = RoundedCornerShape(24.dp),
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                        borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.45f),
                        contentPadding = PaddingValues(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 420.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Lock,
                                contentDescription = "Locked",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                "Admin Only",
                                fontFamily = EditorialSerif,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                "Notification History & AI Coach broadcasts are restricted to the owner account ($ADMIN_EMAIL).",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }
        }
        return
    }

    var selectedFilter by remember { mutableStateOf("all") }
    var showClearConfirm by remember { mutableStateOf(false) }
    var pendingSendAllCoachItem by remember { mutableStateOf<GeneratedCoachNotification?>(null) }

    val filteredHistory = remember(history, selectedFilter) {
        if (selectedFilter == "all") history
        else history.filter { it.category == selectedFilter }
    }
    val deliveredCount = remember(history) { history.count { it.status == "delivered" || it.status == "opened" } }
    val unreadCount = remember(history) { history.count { it.status == "delivered" } }
    val suppressedCount = remember(history) { history.count { it.status == "suppressed" } }

    YatraAtmosphericBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            YatraTopBar(
                title = "Coach Inbox & History",
                subtitleGu = "નોટિફિકેશન ઇતિહાસ અને AI કોચ",
                onBack = onBack,
                backTestTag = "notif_history_back_button",
                leadingIcon = Icons.Outlined.NotificationsNone,
                trailingContent = {
                    if (unreadCount > 0) {
                        IconButton(
                            onClick = onMarkAllRead,
                            modifier = Modifier.testTag("notif_mark_all_read_button")
                        ) {
                            Icon(Icons.Outlined.DoneAll, contentDescription = "Mark all read")
                        }
                    }
                    if (history.isNotEmpty()) {
                        IconButton(
                            onClick = { showClearConfirm = true },
                            modifier = Modifier.testTag("notif_clear_history_button")
                        ) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Clear notification history")
                        }
                    }
                }
            )

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = YatraLayout.maxContentWidth),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // Schedule & delivery summary strip
                    item {
                        YatraCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "SMART SCHEDULE",
                                    style = MaterialTheme.typography.labelSmall,
                                    letterSpacing = 1.1.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    MetricItem("$deliveredCount", "DELIVERED")
                                    MetricItem("$unreadCount", "UNREAD")
                                    MetricItem("$suppressedCount", "QUIETED")
                                    MetricItem("${settings.maxPerDay}/d", "DAILY CAP")
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    YatraPillBadge(
                                        text = if (hasLearnedHabit) {
                                            "Learned time: ${SmartNotificationScheduler.formatHour(learnedPreferredHour)}"
                                        } else {
                                            "Preferred: ${SmartNotificationScheduler.formatHour(learnedPreferredHour)}"
                                        },
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    YatraPillBadge(
                                        text = "Quiet: ${SmartNotificationScheduler.formatHour(settings.quietHoursStart)}–${SmartNotificationScheduler.formatHour(settings.quietHoursEnd)}",
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    YatraPrimaryButton(
                                        text = if (isRefreshingAi) "Generating..." else "Refresh AI Coach",
                                        onClick = onRefreshAiQueue,
                                        loading = isRefreshingAi,
                                        leadingIcon = Icons.Rounded.Refresh,
                                        height = YatraLayout.buttonHeightCompact,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("notif_refresh_ai_button")
                                    )
                                    YatraSecondaryButton(
                                        text = "Preview",
                                        onClick = onPreviewCoachAlert,
                                        leadingIcon = Icons.Rounded.Send,
                                        modifier = Modifier.testTag("notif_preview_coach_button")
                                    )
                                }
                                if (!aiNotice.isNullOrBlank()) {
                                    Text(
                                        text = aiNotice,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Upcoming AI-generated queue
                    if (upcomingQueue.isNotEmpty()) {
                        item {
                            Text(
                                text = "UPCOMING PERSONALIZED COACH NOTES",
                                style = MaterialTheme.typography.labelSmall,
                                letterSpacing = 1.1.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(upcomingQueue, key = { "q_${it.id}" }) { item ->
                            QueuedCoachCard(
                                item = item,
                                onClick = { onOpenQueueRoute(item.targetRoute) },
                                onSendToAll = { pendingSendAllCoachItem = item }
                            )
                        }
                    }

                    // Category filter bar
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "DELIVERY HISTORY",
                                style = MaterialTheme.typography.labelSmall,
                                letterSpacing = 1.1.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(HISTORY_FILTERS) { (key, label) ->
                                    FilterChip(
                                        selected = selectedFilter == key,
                                        onClick = { selectedFilter = key },
                                        label = { Text(label) },
                                        modifier = Modifier.testTag("notif_filter_$key")
                                    )
                                }
                            }
                        }
                    }

                    if (filteredHistory.isEmpty()) {
                        item {
                            YatraCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.NotificationsNone,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Text(
                                        text = if (selectedFilter == "all") "No notifications yet" else "No alerts in this category",
                                        fontFamily = EditorialSerif,
                                        fontSize = 20.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    GujaratiText(
                                        text = "જ્યારે AI કોચ અથવા નવું અપડેટ મોકલાશે, ત્યારે અહીં દેખાશે.",
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredHistory, key = { it.notificationId }) { item ->
                            HistoryRowCard(
                                item = item,
                                onClick = { onOpenItem(item) }
                            )
                        }
                    }

                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }

    if (showClearConfirm) {
        YatraModalDialog(
            onDismissRequest = { showClearConfirm = false },
            title = "Clear Notification History?",
            subtitleGu = "બધો નોટિફિકેશન ઇતિહાસ દૂર થઈ જશે.",
            variant = YatraModalVariant.CONFIRMATION,
            icon = Icons.Outlined.DeleteOutline,
            confirmText = "Clear",
            onConfirm = {
                showClearConfirm = false
                onClearHistory()
            },
            dismissText = "Cancel"
        ) {
            Text(
                text = "This removes your logged notification history from this device and your account. Your preferences and schedule stay unchanged.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    pendingSendAllCoachItem?.let { coachItem ->
        YatraModalDialog(
            onDismissRequest = { pendingSendAllCoachItem = null },
            title = "Send AI Coach Note to All Users?",
            subtitleGu = "બધા જ યુઝર્સને આ AI કોચ નોટિફિકેશન મોકલવાની પુષ્ટિ કરો.",
            variant = YatraModalVariant.CONFIRMATION,
            icon = Icons.Rounded.Send,
            confirmText = "Send to All",
            onConfirm = {
                onSendCoachToAll(coachItem)
                pendingSendAllCoachItem = null
            },
            dismissText = "Cancel"
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = coachItem.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = coachItem.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MetricItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = TabularMetricStyle, fontSize = 17.sp, color = MaterialTheme.colorScheme.onSurface)
        Text(label, style = MaterialTheme.typography.labelSmall, fontSize = 9.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun QueuedCoachCard(
    item: GeneratedCoachNotification,
    onClick: () -> Unit,
    onSendToAll: () -> Unit
) {
    val isAi = item.source == "ai_coach"
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("notif_queue_card_${item.category.wireKey}")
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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(
                        imageVector = categoryIcon(item.category),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = item.category.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                YatraPillBadge(
                    text = if (isAi) "AI Coach" else "Fallback",
                    containerColor = if (isAi) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (isAi) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = item.body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (item.rationale.isNotBlank()) {
                Text(
                    text = "Why this now: ${item.rationale}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            YatraSecondaryButton(
                text = "Send to All Users",
                onClick = onSendToAll,
                leadingIcon = Icons.Rounded.Send,
                height = YatraLayout.buttonHeightCompact,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .testTag("notif_send_all_${item.category.wireKey}")
            )
        }
    }
}

@Composable
private fun HistoryRowCard(
    item: LocalNotifHistoryItem,
    onClick: () -> Unit
) {
    val category = CoachNotificationCategory.fromWire(item.category)
    val isUnread = item.status == "delivered"
    val sourceLabel = when (item.source) {
        "ai_coach" -> "AI Coach"
        "fcm_push" -> "Push Alert"
        else -> "Fallback"
    }
    val statusLabel = when (item.status) {
        "opened" -> "Opened"
        "delivered" -> "Delivered"
        "suppressed" -> "Quieted"
        "failed" -> "Failed"
        else -> "Scheduled"
    }
    val formattedTime = remember(item.createdAtMs, item.deliveredAtMs) {
        val ts = item.deliveredAtMs.takeIf { it > 0L } ?: item.createdAtMs
        if (ts > 0L) SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(ts)) else ""
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isUnread) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
        else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isUnread) 1.5.dp else 1.dp,
            color = if (isUnread) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("notif_history_item_${item.notificationId}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = categoryIcon(category),
                contentDescription = category.label,
                tint = if (isUnread) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp).size(20.dp)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$sourceLabel · $statusLabel",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = if (item.status == "suppressed" || item.status == "failed") {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                    if (formattedTime.isNotBlank()) {
                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (isUnread) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = item.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (item.rationale.isNotBlank()) {
                    Text(
                        text = item.rationale,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                    )
                }
            }
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Open related screen",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.padding(top = 4.dp).size(18.dp)
            )
        }
    }
}

private fun categoryIcon(category: CoachNotificationCategory): ImageVector = when (category) {
    CoachNotificationCategory.DAILY_REMINDER -> Icons.Outlined.Schedule
    CoachNotificationCategory.VOCAB_GRAMMAR -> Icons.Outlined.Translate
    CoachNotificationCategory.SPEAKING_LISTENING -> Icons.Outlined.GraphicEq
    CoachNotificationCategory.STREAK_MILESTONE -> Icons.Outlined.LocalFireDepartment
    CoachNotificationCategory.WEEKLY_SUMMARY -> Icons.Outlined.Insights
    CoachNotificationCategory.LESSON_SUGGESTION -> Icons.Outlined.MenuBook
    CoachNotificationCategory.FEATURE -> Icons.Outlined.AutoAwesome
    CoachNotificationCategory.RELEASE -> Icons.Outlined.NewReleases
    CoachNotificationCategory.ANNOUNCEMENT -> Icons.Outlined.Campaign
}
