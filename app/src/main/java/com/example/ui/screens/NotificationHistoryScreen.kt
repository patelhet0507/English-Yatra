package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.example.core.ADMIN_EMAIL
import com.example.core.CoachNotificationCategory
import com.example.core.GeneratedCoachNotification
import com.example.core.LocalNotifHistoryItem
import com.example.core.SmartNotifSettings
import com.example.core.SmartNotificationScheduler
import com.example.core.isCurrentUserAdmin
import com.example.ui.components.GujaratiText
import com.example.ui.components.SectionHeader
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraCard
import com.example.ui.components.YatraCircularIconButton
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraFilterChip
import com.example.ui.components.YatraModalDialog
import com.example.ui.components.YatraModalVariant
import com.example.ui.components.YatraPillBadge
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraRouteRule
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraStamp
import com.example.ui.components.YatraTopBar
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.ReadingSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke
import java.text.SimpleDateFormat
import java.util.Calendar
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

private data class HistoryDateGroup(
    val label: String,
    val entries: List<LocalNotifHistoryItem>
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
    aiErrorDetails: String? = null,
    isRunningAppCheckCheck: Boolean = false,
    onRefreshAiQueue: () -> Unit,
    onRunAppCheckDiagnostic: () -> Unit = {},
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

    val todayStamp = remember { SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date()) }
    val dateGroups = remember(filteredHistory) { groupHistoryByDate(filteredHistory) }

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
                        YatraCircularIconButton(
                            icon = Icons.Outlined.DoneAll,
                            contentDescription = "Mark all read",
                            onClick = onMarkAllRead,
                            tint = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.surface,
                            borderColor = YatraColors.hairlineBorder,
                            iconSize = 19.dp,
                            modifier = Modifier.testTag("notif_mark_all_read_button")
                        )
                    }
                    if (history.isNotEmpty()) {
                        YatraCircularIconButton(
                            icon = Icons.Outlined.DeleteOutline,
                            contentDescription = "Clear notification history",
                            onClick = { showClearConfirm = true },
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            containerColor = MaterialTheme.colorScheme.surface,
                            borderColor = YatraColors.hairlineBorder,
                            iconSize = 19.dp,
                            modifier = Modifier.testTag("notif_clear_history_button")
                        )
                    }
                }
            )

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = YatraLayout.maxContentWidth)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = YatraLayout.screenHorizontal,
                        vertical = 18.dp
                    )
                ) {
                    // ── Editorial masthead: Dispatches ──────────────────────────
                    item(key = "notif_masthead") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            YatraEyebrow("Correspondence · $todayStamp")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "Dispatches",
                                        fontFamily = EditorialSerif,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 34.sp,
                                        lineHeight = 38.sp,
                                        letterSpacing = (-0.4).sp,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.semantics { heading() }
                                    )
                                    GujaratiText(
                                        text = "તમારા AI કોચના પત્રો અને સૂચનાઓ, તારીખવાર.",
                                        fontSize = 12.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                UnreadMarker(unreadCount = unreadCount)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MetricItem("$deliveredCount", "DELIVERED", Modifier.weight(1f))
                                MetricDivider()
                                MetricItem("$unreadCount", "UNREAD", Modifier.weight(1f))
                                MetricDivider()
                                MetricItem("$suppressedCount", "QUIETED", Modifier.weight(1f))
                                MetricDivider()
                                MetricItem("${settings.maxPerDay}/d", "DAILY CAP", Modifier.weight(1f))
                            }
                            YatraRouteRule(modifier = Modifier.padding(top = 2.dp))
                        }
                    }

                    // ── Smart schedule & coach controls ─────────────────────────
                    item(key = "notif_schedule") {
                        Surface(
                            shape = RoundedCornerShape(YatraRadius.card),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 22.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    YatraEyebrow("Smart schedule")
                                    YatraStamp(
                                        text = if (hasLearnedHabit) "Learned habit" else "Default rhythm",
                                        containerColor = if (hasLearnedHabit) YatraColors.sageWash else YatraColors.mutedSurface,
                                        contentColor = if (hasLearnedHabit) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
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
                                        containerColor = YatraColors.mutedSurface,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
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
                                val isFailureNotice = !aiErrorDetails.isNullOrBlank() ||
                                    aiNotice.orEmpty().contains("failed", ignoreCase = true) ||
                                    aiNotice.orEmpty().contains("app check", ignoreCase = true) ||
                                    aiNotice.orEmpty().contains("unavailable", ignoreCase = true) ||
                                    aiNotice.orEmpty().contains("timed out", ignoreCase = true)
                                if (!aiNotice.isNullOrBlank() || !aiErrorDetails.isNullOrBlank()) {
                                    NotificationDiagnosticCard(
                                        notice = aiNotice,
                                        errorDetails = aiErrorDetails,
                                        isFailure = isFailureNotice,
                                        isRunningCheck = isRunningAppCheckCheck,
                                        onRunCheck = onRunAppCheckDiagnostic
                                    )
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        YatraSecondaryButton(
                                            text = if (isRunningAppCheckCheck) "Checking..." else "Check App Check",
                                            onClick = onRunAppCheckDiagnostic,
                                            loading = isRunningAppCheckCheck,
                                            leadingIcon = Icons.Rounded.VerifiedUser,
                                            height = 48.dp,
                                            modifier = Modifier.testTag("notif_check_appcheck_button")
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // ── Upcoming personalized queue ─────────────────────────────
                    if (upcomingQueue.isNotEmpty()) {
                        item(key = "queue_header") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                YatraEyebrow("Upcoming personalized coach notes")
                                Text(
                                    text = "Next dispatches",
                                    fontFamily = EditorialSerif,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 24.sp,
                                    lineHeight = 28.sp,
                                    letterSpacing = (-0.2).sp,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.semantics { heading() }
                                )
                            }
                        }
                        item(key = "queue_list") {
                            Surface(
                                shape = RoundedCornerShape(YatraRadius.card),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                                shadowElevation = 0.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 22.dp)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    upcomingQueue.forEachIndexed { index, item ->
                                        QueuedCoachRow(
                                            index = index + 1,
                                            item = item,
                                            onClick = { onOpenQueueRoute(item.targetRoute) },
                                            onSendToAll = { pendingSendAllCoachItem = item }
                                        )
                                        if (index != upcomingQueue.lastIndex) {
                                            HorizontalDivider(
                                                color = YatraColors.hairlineBorder,
                                                modifier = Modifier.padding(horizontal = 16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // ── Delivery history: Correspondence ────────────────────────
                    item(key = "history_header") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SectionHeader(
                                title = "Correspondence",
                                eyebrow = "Delivery history",
                                subtitleGu = "તારીખવાર તમારા બધા સંદેશા અને સૂચનાઓ."
                            )
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(HISTORY_FILTERS, key = { it.first }) { (key, label) ->
                                    YatraFilterChip(
                                        text = label,
                                        selected = selectedFilter == key,
                                        onClick = { selectedFilter = key },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("notif_filter_$key")
                                    )
                                }
                            }
                        }
                    }

                    if (filteredHistory.isEmpty()) {
                        item(key = "history_empty") {
                            Surface(
                                shape = RoundedCornerShape(YatraRadius.card),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                                shadowElevation = 0.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp)
                            ) {
                                HistoryEmptyState(
                                    selectedFilter = selectedFilter,
                                    onShowAll = { selectedFilter = "all" }
                                )
                            }
                        }
                    } else {
                        dateGroups.forEach { group ->
                            item(key = "date_header_${group.label}") {
                                HistoryDateHeader(label = group.label, count = group.entries.size)
                            }
                            items(items = group.entries, key = { it.notificationId }) { item ->
                                HistoryRowCard(
                                    item = item,
                                    onClick = { onOpenItem(item) }
                                )
                            }
                        }
                    }

                    item(key = "notif_bottom_spacer") { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }

    if (showClearConfirm) {
        YatraModalDialog(
            onDismissRequest = { showClearConfirm = false },
            title = "Clear Notification History?",
            subtitleGu = "બધો નોટિફિકેશન ઇતિહાસ દૂર થઈ જશે.",
            variant = YatraModalVariant.DESTRUCTIVE,
            badgeText = "Destructive Action",
            icon = Icons.Outlined.DeleteOutline,
            confirmText = "Clear",
            onConfirm = {
                showClearConfirm = false
                onClearHistory()
            },
            dismissText = "Cancel"
        ) {
            Surface(
                shape = RoundedCornerShape(YatraRadius.field),
                color = YatraColors.destructiveContainer.copy(alpha = 0.55f),
                border = BorderStroke(YatraStroke.hairline, YatraColors.destructive.copy(alpha = 0.24f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "This removes your logged notification history from this device and your account. Your preferences and schedule stay unchanged.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = YatraColors.onDestructiveContainer,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }

    pendingSendAllCoachItem?.let { coachItem ->
        YatraModalDialog(
            onDismissRequest = { pendingSendAllCoachItem = null },
            title = "Send AI Coach Note to All Users?",
            subtitleGu = "બધા જ યુઝર્સને આ AI કોચ નોટિફિકેશન મોકલવાની પુષ્ટિ કરો.",
            variant = YatraModalVariant.CONFIRMATION,
            badgeText = "Broadcast Preview",
            icon = Icons.Rounded.Send,
            confirmText = "Send to All",
            onConfirm = {
                onSendCoachToAll(coachItem)
                pendingSendAllCoachItem = null
            },
            dismissText = "Cancel"
        ) {
            Surface(
                shape = RoundedCornerShape(YatraRadius.field),
                color = YatraColors.mutedSurface,
                border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    YatraEyebrow("Notification preview")
                    Text(
                        text = coachItem.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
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
}

private fun groupHistoryByDate(history: List<LocalNotifHistoryItem>): List<HistoryDateGroup> {
    val today = Calendar.getInstance()
    val yesterday = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
    val dayFormat = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
    val yearFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    val grouped = LinkedHashMap<String, MutableList<LocalNotifHistoryItem>>()
    history.forEach { item ->
        val ts = historyTimestamp(item)
        val label = if (ts > 0L) {
            val cal = Calendar.getInstance().apply { timeInMillis = ts }
            when {
                cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                    cal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR) -> "Today"
                cal.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR) &&
                    cal.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR) -> "Yesterday"
                cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) -> dayFormat.format(Date(ts))
                else -> yearFormat.format(Date(ts))
            }
        } else {
            "Undated"
        }
        grouped.getOrPut(label) { mutableListOf() }.add(item)
    }
    return grouped.map { HistoryDateGroup(label = it.key, entries = it.value) }
}

private fun historyTimestamp(item: LocalNotifHistoryItem): Long =
    item.deliveredAtMs.takeIf { it > 0L } ?: item.createdAtMs

@Composable
private fun UnreadMarker(unreadCount: Int) {
    val hasUnread = unreadCount > 0
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (hasUnread) MaterialTheme.colorScheme.secondaryContainer
                else YatraColors.mutedSurface
            )
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(
                    if (hasUnread) MaterialTheme.colorScheme.secondary
                    else YatraColors.borderStrong
                )
        )
        Text(
            text = if (hasUnread) "$unreadCount UNREAD" else "ALL READ",
            style = MaterialTheme.typography.labelSmall,
            letterSpacing = 0.9.sp,
            color = if (hasUnread) MaterialTheme.colorScheme.onSecondaryContainer
            else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun MetricItem(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            fontFamily = EditorialSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 27.sp,
            lineHeight = 30.sp,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp,
            letterSpacing = 0.9.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MetricDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(28.dp)
            .background(YatraColors.hairlineBorder)
    )
}

@Composable
private fun QueuedCoachRow(
    index: Int,
    item: GeneratedCoachNotification,
    onClick: () -> Unit,
    onSendToAll: () -> Unit
) {
    val isAi = item.source == "ai_coach"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("notif_queue_card_${item.category.wireKey}")
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.width(30.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = index.toString().padStart(2, '0'),
                fontFamily = EditorialSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 21.sp,
                lineHeight = 23.sp,
                color = MaterialTheme.colorScheme.secondary
            )
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(YatraRadius.xs))
                    .background(if (isAi) YatraColors.sageWash else YatraColors.mutedSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon(item.category),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.category.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 0.9.sp,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                YatraStamp(
                    text = if (isAi) "AI Coach" else "Fallback",
                    containerColor = if (isAi) MaterialTheme.colorScheme.primaryContainer else YatraColors.mutedSurface,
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
                fontFamily = ReadingSerif,
                fontSize = 13.5.sp,
                lineHeight = 20.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (item.rationale.isNotBlank()) {
                Text(
                    text = "Why this now: ${item.rationale}",
                    style = MaterialTheme.typography.bodySmall,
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
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = YatraColors.onSurfaceMuted,
            modifier = Modifier
                .padding(top = 4.dp)
                .size(18.dp)
        )
    }
}

@Composable
private fun HistoryDateHeader(label: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = label,
            fontFamily = EditorialSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 21.sp,
            lineHeight = 24.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(YatraColors.hairlineBorder)
        )
        Text(
            text = count.toString().padStart(2, '0'),
            style = MaterialTheme.typography.labelSmall,
            letterSpacing = 0.8.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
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
        val ts = historyTimestamp(item)
        if (ts > 0L) SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(ts)) else ""
    }
    val statusContainer = when (item.status) {
        "delivered" -> MaterialTheme.colorScheme.primaryContainer
        "opened" -> YatraColors.mutedSurface
        "suppressed" -> YatraColors.warningContainer
        "failed" -> YatraColors.destructiveContainer
        else -> YatraColors.infoContainer
    }
    val statusContent = when (item.status) {
        "delivered" -> MaterialTheme.colorScheme.onPrimaryContainer
        "opened" -> MaterialTheme.colorScheme.onSurfaceVariant
        "suppressed" -> YatraColors.onWarningContainer
        "failed" -> YatraColors.onDestructiveContainer
        else -> YatraColors.onInfoContainer
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(YatraRadius.card))
                .background(if (isUnread) YatraColors.sageWash else Color.Transparent)
                .clickable(onClick = onClick)
                .testTag("notif_history_item_${item.notificationId}")
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(34.dp)
                    .clip(RoundedCornerShape(YatraRadius.stamp))
                    .background(
                        if (isUnread) MaterialTheme.colorScheme.surface
                        else YatraColors.mutedSurface
                    )
                    .border(
                        YatraStroke.hairline,
                        YatraColors.hairlineBorder,
                        RoundedCornerShape(YatraRadius.stamp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon(category),
                    contentDescription = category.label,
                    tint = if (isUnread) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isUnread) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondary)
                            )
                        }
                        Text(
                            text = sourceLabel.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 0.8.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        YatraStamp(
                            text = statusLabel,
                            containerColor = statusContainer,
                            contentColor = statusContent
                        )
                    }
                    if (formattedTime.isNotBlank()) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.2.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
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
                if (item.body.isNotBlank()) {
                    Text(
                        text = item.body,
                        fontFamily = ReadingSerif,
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (item.rationale.isNotBlank()) {
                    Text(
                        text = item.rationale,
                        style = MaterialTheme.typography.bodySmall,
                        color = YatraColors.onSurfaceMuted
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Open related screen",
                tint = YatraColors.onSurfaceMuted,
                modifier = Modifier
                    .padding(top = 6.dp)
                    .size(18.dp)
            )
        }
        HorizontalDivider(
            color = YatraColors.hairlineBorder.copy(alpha = 0.75f),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun HistoryEmptyState(
    selectedFilter: String,
    onShowAll: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(YatraRadius.card))
                .background(YatraColors.mutedSurface)
                .border(
                    YatraStroke.hairline,
                    YatraColors.hairlineBorder,
                    RoundedCornerShape(YatraRadius.card)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.NotificationsNone,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = if (selectedFilter == "all") "No notifications yet" else "No alerts in this category",
            fontFamily = EditorialSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 22.sp,
            lineHeight = 26.sp,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        GujaratiText(
            text = "જ્યારે AI કોચ અથવા નવું અપડેટ મોકલાશે, ત્યારે અહીં દેખાશે.",
            fontSize = 12.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (selectedFilter != "all") {
            Spacer(Modifier.height(4.dp))
            YatraSecondaryButton(
                text = "Show all dispatches",
                onClick = onShowAll,
                modifier = Modifier.testTag("notif_empty_show_all_button")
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

@Composable
private fun NotificationDiagnosticCard(
    notice: String?,
    errorDetails: String?,
    isFailure: Boolean,
    isRunningCheck: Boolean,
    onRunCheck: () -> Unit
) {
    val context = LocalContext.current
    var copied by remember(errorDetails, notice) { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(2500L)
            copied = false
        }
    }

    val isProbeOk = !errorDetails.isNullOrBlank() && "Token Probe: OK" in errorDetails && !isFailure
    val accent = when {
        isProbeOk -> YatraColors.success
        isFailure -> YatraColors.destructive
        else -> YatraColors.info
    }
    val container = when {
        isProbeOk -> YatraColors.successContainer
        isFailure -> YatraColors.destructiveContainer
        else -> YatraColors.infoContainer
    }
    val onContainer = when {
        isProbeOk -> YatraColors.onSuccessContainer
        isFailure -> YatraColors.onDestructiveContainer
        else -> YatraColors.onInfoContainer
    }
    val copyPayload = remember(notice, errorDetails) {
        buildString {
            if (!errorDetails.isNullOrBlank()) {
                append(errorDetails.trim())
            } else if (!notice.isNullOrBlank()) {
                append("AI Coach Status: ").append(notice.trim())
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(YatraRadius.card),
        color = container,
        border = BorderStroke(YatraStroke.hairline, accent.copy(alpha = 0.30f)),
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("notif_diagnostic_card")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .matchParentSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(4.dp)
                        .background(accent)
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(YatraRadius.stamp))
                            .background(accent.copy(alpha = 0.14f))
                            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(YatraRadius.stamp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                isProbeOk -> Icons.Rounded.VerifiedUser
                                isFailure -> Icons.Rounded.ErrorOutline
                                else -> Icons.Outlined.Info
                            },
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = when {
                                isProbeOk -> "APP CHECK PROBE OK"
                                isFailure -> "APP CHECK / AI DIAGNOSTIC"
                                else -> "AI COACH STATUS"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            letterSpacing = 1.0.sp,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                        if (!notice.isNullOrBlank()) {
                            Text(
                                text = notice,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = onContainer
                            )
                        }
                    }
                }

                if (!errorDetails.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(YatraRadius.field),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(YatraStroke.hairline, accent.copy(alpha = 0.22f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorDetails,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                                .testTag("notif_diagnostic_details_text")
                        )
                    }
                }

                if (isFailure || !errorDetails.isNullOrBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        YatraPrimaryButton(
                            text = if (copied) "Copied!" else "Copy Report",
                            leadingIcon = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                            onClick = {
                                val cm = context.getSystemService(ClipboardManager::class.java)
                                cm?.setPrimaryClip(ClipData.newPlainText("English Yatra App Check Diagnostic", copyPayload))
                                copied = true
                                Toast.makeText(context, "Diagnostic report copied", Toast.LENGTH_SHORT).show()
                            },
                            height = 48.dp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("notif_copy_diagnostic_button")
                        )
                        YatraSecondaryButton(
                            text = if (isRunningCheck) "Checking..." else "Run Check",
                            leadingIcon = Icons.Rounded.VerifiedUser,
                            loading = isRunningCheck,
                            onClick = onRunCheck,
                            height = 48.dp,
                            containerColor = MaterialTheme.colorScheme.surface,
                            borderColor = accent.copy(alpha = 0.35f),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("notif_rerun_appcheck_button")
                        )
                    }
                }
            }
        }
    }
}
