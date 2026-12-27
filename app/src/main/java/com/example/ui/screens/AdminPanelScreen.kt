package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.core.ADMIN_EMAIL
import com.example.core.AppUpdateManager
import com.example.core.diagnoseAppCheckForAdmin
import com.example.core.ensureAndReadDebugAppCheckSecret
import com.example.core.getAppCheckModeSummary
import com.example.core.isCurrentUserAdmin
import kotlinx.coroutines.launch
import com.example.data.model.AdminNotificationCampaign
import com.example.data.model.AppUpdateConfig
import com.example.data.model.ContentReport
import com.example.data.model.CurriculumOverride
import com.example.data.model.LeaderboardEntry
import com.example.ui.components.GujaratiText
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraCard
import com.example.ui.components.YatraGhostButton
import com.example.ui.components.YatraModalDialog
import com.example.ui.components.YatraModalVariant
import com.example.ui.components.YatraPillBadge
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraTopBar
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TabularMetricStyle
import com.example.ui.theme.YatraLayout

private val AUDIENCE_OPTIONS = listOf(
    "all" to "All Registered Users",
    "level_0_1" to "Beginner Learners (L0-L1)",
    "level_2_3" to "Intermediate (L2-L3)",
    "level_4_plus" to "Advanced (L4+)",
    "active_7d" to "Active Learners (7 days)",
    "inactive_30d" to "Inactive Learners (30 days)",
    "custom_uid" to "Specific User UID"
)

private val CATEGORY_OPTIONS = listOf(
    "announcement" to "Announcement",
    "daily_reminder" to "Daily Study Nudge",
    "vocab_grammar" to "Vocab & Grammar Tip",
    "speaking_listening" to "Speaking Practice",
    "streak_milestone" to "Streak Milestone",
    "weekly_summary" to "Weekly Summary",
    "lesson_suggestion" to "Lesson Pick",
    "release" to "App Release",
    "feature" to "New Feature"
)

private val TARGET_ROUTES = listOf(
    "changelog" to "What's New / Changelog",
    "home" to "Home Dashboard",
    "learn" to "Learning Path",
    "vocab" to "Vocabulary Deck",
    "speaking" to "Speaking Practice",
    "stories" to "Bilingual Stories",
    "clinic" to "Mistakes Clinic",
    "achievements" to "Achievements",
    "leaderboard" to "Leaderboard",
    "circles" to "Study Circles"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminPanelScreen(
    isAdmin: Boolean,
    leaderboardCount: Int,
    overrides: List<CurriculumOverride>,
    reports: List<ContentReport>,
    leaderboard: List<LeaderboardEntry>,
    campaigns: List<AdminNotificationCampaign> = emptyList(),
    updateConfig: AppUpdateConfig? = null,
    onPublishAppUpdate: (
        versionCode: Long,
        versionName: String,
        title: String,
        titleGu: String,
        notesEn: String,
        notesGu: String,
        downloadUrl: String,
        forceUpdate: Boolean,
        contentRevision: Long
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    onPublishCampaign: (
        title: String,
        message: String,
        imageUrl: String?,
        category: String,
        targetAudience: String,
        targetUserId: String?,
        targetRoute: String,
        status: String
    ) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onPublishCampaignNow: (String) -> Unit = {},
    onOpenNotificationHistory: () -> Unit = {},
    onDeleteCampaign: (String) -> Unit = {},
    onGenerateAiCampaign: (topic: String, tone: String, category: String, onResult: (String, String) -> Unit) -> Unit = { _, _, _, _ -> },
    onPublishOverride: (kind: String, title: String, gujaratiTitle: String, levelIndex: Int, body: String, gujaratiBody: String) -> Unit,
    onDeleteOverride: (id: String) -> Unit,
    onResolveReport: (id: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    if (!isAdmin || !isCurrentUserAdmin()) {
        YatraAtmosphericBackground {
            Column(modifier = Modifier.fillMaxSize()) {
                YatraTopBar(
                    title = "Admin Studio",
                    onBack = onBack,
                    backTestTag = "admin_locked_back_button"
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
                                "Access Denied",
                                fontFamily = FredokaDisplay,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                "Admin Studio is strictly locked to the owner account ($ADMIN_EMAIL). Please sign in with that account to continue.",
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

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Push Campaigns, 1: App Updates, 2: Overrides, 3: Reports

    // Push notification composer state
    var notifTitle by remember { mutableStateOf("") }
    var notifMessage by remember { mutableStateOf("") }
    var notifImageUrl by remember { mutableStateOf("") }
    var notifCategory by remember { mutableStateOf("announcement") }
    var notifAudience by remember { mutableStateOf("all") }
    var notifTargetUid by remember { mutableStateOf("") }
    var notifRoute by remember { mutableStateOf("changelog") }
    var aiTopicInput by remember { mutableStateOf("") }
    var aiTone by remember { mutableStateOf("Encouraging & Warm") }
    var showSendAllConfirm by remember { mutableStateOf(false) }

    // Curriculum override state
    var kind by remember { mutableStateOf("announcement") }
    var title by remember { mutableStateOf("") }
    var titleGu by remember { mutableStateOf("") }
    var levelIdx by remember { mutableIntStateOf(0) }
    var body by remember { mutableStateOf("") }
    var bodyGu by remember { mutableStateOf("") }

    // App update state
    var updVersionName by remember(updateConfig?.latestVersionName) {
        mutableStateOf(updateConfig?.latestVersionName?.takeIf { it.isNotBlank() } ?: "1.3.0")
    }
    var updVersionCode by remember(updateConfig?.latestVersionCode) {
        mutableStateOf(((updateConfig?.latestVersionCode ?: AppUpdateManager.installedVersionCode.toLong()) + 1L).toString())
    }
    var updTitle by remember(updateConfig?.title) { mutableStateOf(updateConfig?.title?.ifBlank { "New Update Available" } ?: "New Update Available") }
    var updTitleGu by remember(updateConfig?.titleGu) { mutableStateOf(updateConfig?.titleGu?.ifBlank { "નવું અપડેટ ઉપલબ્ધ છે" } ?: "નવું અપડેટ ઉપલબ્ધ છે") }
    var updNotesEn by remember { mutableStateOf("") }
    var updNotesGu by remember { mutableStateOf("") }
    var updUrl by remember(updateConfig?.downloadUrl) {
        val existing = updateConfig?.downloadUrl.orEmpty()
        mutableStateOf(if (AppUpdateManager.isEphemeralPreviewUrl(existing)) "" else existing)
    }
    var updForce by remember(updateConfig?.forceUpdate) { mutableStateOf(updateConfig?.forceUpdate ?: false) }

    val openReports = remember(reports) { reports.filter { it.status == "open" } }

    YatraAtmosphericBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            YatraTopBar(
                title = "Admin Studio & FCM Center",
                subtitleGu = "પુશ નોટિફિકેશન, અપડેટ્સ અને મેનેજમેન્ટ",
                onBack = onBack,
                backTestTag = "admin_back_button",
                leadingIcon = Icons.Rounded.AdminPanelSettings
            )

            // Section Tabs
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tabs = listOf("📣 Push Campaigns", "🚀 App Updates", "📚 Overrides", "🚩 Reports (${openReports.size})")
                items(tabs.size) { idx ->
                    FilterChip(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        label = { Text(tabs[idx], fontWeight = FontWeight.SemiBold) }
                    )
                }
            }

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = YatraLayout.maxContentWidth),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AdminStatTile("Learners", "${maxOf(leaderboardCount, leaderboard.size)}", Modifier.weight(1f))
                            AdminStatTile("Campaigns", "${campaigns.size}", Modifier.weight(1f))
                            AdminStatTile("Open Reports", "${openReports.size}", Modifier.weight(1f))
                        }
                    }

                    if (selectedTab == 0) {
                        // -------------------------------------------------------------
                        // TAB 0: PUSH NOTIFICATION STUDIO & FCM CENTER
                        // -------------------------------------------------------------
                        item {
                            YatraCard(modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            "Compose Push Notification",
                                            fontFamily = FredokaDisplay,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = "Broadcast live notifications to all or segmented learners' devices, or schedule drafts to send later.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    YatraSecondaryButton(
                                        text = "Open Notification History & AI Coach",
                                        onClick = onOpenNotificationHistory,
                                        leadingIcon = Icons.Rounded.AutoAwesome,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("admin_open_notif_history_button")
                                    )

                                    // AI Assistant Box
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("AI Notification Assistant", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedTextField(
                                                value = aiTopicInput,
                                                onValueChange = { aiTopicInput = it },
                                                label = { Text("What is this notification about?") },
                                                placeholder = { Text("e.g. Weekend speaking challenge & 50 XP bonus") },
                                                singleLine = true,
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                                                    listOf("Encouraging & Warm", "Urgent Streak", "Gujarati Blend").forEach { tone ->
                                                        FilterChip(
                                                            selected = aiTone == tone,
                                                            onClick = { aiTone = tone },
                                                            label = { Text(tone, fontSize = 11.sp) }
                                                        )
                                                    }
                                                }
                                                YatraSecondaryButton(
                                                    text = "✨ Generate AI",
                                                    onClick = {
                                                        if (aiTopicInput.isNotBlank()) {
                                                            onGenerateAiCampaign(aiTopicInput, aiTone, notifCategory) { t, m ->
                                                                notifTitle = t
                                                                notifMessage = m
                                                            }
                                                        }
                                                    },
                                                    height = 36.dp
                                                )
                                            }
                                        }
                                    }

                                    OutlinedTextField(
                                        value = notifTitle,
                                        onValueChange = { notifTitle = it },
                                        label = { Text("Notification Title") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = notifMessage,
                                        onValueChange = { notifMessage = it },
                                        label = { Text("Notification Message Body") },
                                        minLines = 2,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = notifImageUrl,
                                        onValueChange = { notifImageUrl = it },
                                        label = { Text("Optional Banner / Image URL (HTTPS)") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Text("Notification Category", style = MaterialTheme.typography.labelLarge)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        CATEGORY_OPTIONS.forEach { (key, label) ->
                                            FilterChip(
                                                selected = notifCategory == key,
                                                onClick = { notifCategory = key },
                                                label = { Text(label, fontSize = 12.sp) }
                                            )
                                        }
                                    }

                                    Text("Target Audience", style = MaterialTheme.typography.labelLarge)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        AUDIENCE_OPTIONS.forEach { (key, label) ->
                                            FilterChip(
                                                selected = notifAudience == key,
                                                onClick = { notifAudience = key },
                                                label = { Text(label, fontSize = 12.sp) }
                                            )
                                        }
                                    }

                                    if (notifAudience == "custom_uid") {
                                        OutlinedTextField(
                                            value = notifTargetUid,
                                            onValueChange = { notifTargetUid = it },
                                            label = { Text("Target User Firebase UID") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    Text("In-App Destination on Tap", style = MaterialTheme.typography.labelLarge)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        TARGET_ROUTES.forEach { (route, label) ->
                                            FilterChip(
                                                selected = notifRoute == route,
                                                onClick = { notifRoute = route },
                                                label = { Text(label, fontSize = 12.sp) }
                                            )
                                        }
                                    }

                                    // Live Android Preview Card
                                    Text("Android Notification Preview", style = MaterialTheme.typography.labelLarge)
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(10.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Rounded.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Text("English Yatra", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                                    Text("Just now", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                Text(notifTitle.ifBlank { "Notification Title" }, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                                Text(notifMessage.ifBlank { "Notification message body will appear here..." }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                            }
                                        }
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        YatraPrimaryButton(
                                            text = "Send Immediately",
                                            onClick = {
                                                if (notifTitle.isNotBlank() && notifMessage.isNotBlank()) {
                                                    if (notifAudience == "all") {
                                                        showSendAllConfirm = true
                                                    } else {
                                                        onPublishCampaign(
                                                            notifTitle, notifMessage,
                                                            notifImageUrl.takeIf { it.isNotBlank() },
                                                            notifCategory, notifAudience,
                                                            notifTargetUid.takeIf { it.isNotBlank() },
                                                            notifRoute, "sent"
                                                        )
                                                        notifTitle = ""
                                                        notifMessage = ""
                                                    }
                                                }
                                            },
                                            enabled = notifTitle.isNotBlank() && notifMessage.isNotBlank(),
                                            leadingIcon = Icons.Rounded.Send,
                                            height = YatraLayout.buttonHeightCompact,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("admin_send_campaign_now_button")
                                        )
                                        YatraSecondaryButton(
                                            text = "Save as Draft / Scheduled",
                                            onClick = {
                                                if (notifTitle.isNotBlank() && notifMessage.isNotBlank()) {
                                                    onPublishCampaign(
                                                        notifTitle, notifMessage,
                                                        notifImageUrl.takeIf { it.isNotBlank() },
                                                        notifCategory, notifAudience,
                                                        notifTargetUid.takeIf { it.isNotBlank() },
                                                        notifRoute, "scheduled"
                                                    )
                                                    notifTitle = ""
                                                    notifMessage = ""
                                                }
                                            },
                                            enabled = notifTitle.isNotBlank() && notifMessage.isNotBlank(),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("admin_save_campaign_draft_button")
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                "Campaign History (${campaigns.size})",
                                fontFamily = FredokaDisplay,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (campaigns.isEmpty()) {
                            item {
                                Text("No campaigns created yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else {
                            items(campaigns, key = { it.id }) { camp ->
                                YatraCard(
                                    shape = RoundedCornerShape(18.dp),
                                    contentPadding = PaddingValues(14.dp),
                                    shadowElevation = 0.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                YatraPillBadge(text = camp.status.uppercase())
                                                Text(camp.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                            }
                                            Text(camp.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text(camp.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                            Text("Audience: ${camp.targetAudience} • Route: ${camp.targetRoute}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                        }
                                        if (camp.status != "sent") {
                                            IconButton(onClick = { onPublishCampaignNow(camp.id) }) {
                                                Icon(Icons.Rounded.Send, contentDescription = "Send campaign now", tint = MaterialTheme.colorScheme.primary)
                                            }
                                        }
                                        IconButton(onClick = { onDeleteCampaign(camp.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete campaign", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    } else if (selectedTab == 1) {
                        // -------------------------------------------------------------
                        // TAB 1: APP CHECK DIAGNOSTICS & PUBLISH APP UPDATE
                        // -------------------------------------------------------------
                        item {
                            val context = LocalContext.current
                            val clipboard = LocalClipboardManager.current
                            val diagScope = rememberCoroutineScope()
                            var debugToken by remember { mutableStateOf<String?>(null) }
                            var copiedToken by remember { mutableStateOf(false) }
                            var diagStatus by remember { mutableStateOf<String?>(null) }
                            var runningDiag by remember { mutableStateOf(false) }
                            val modeSummary = remember(context) { getAppCheckModeSummary(context) }

                            LaunchedEffect(Unit) {
                                if (BuildConfig.DEBUG) {
                                    debugToken = ensureAndReadDebugAppCheckSecret(context)
                                }
                                runningDiag = true
                                diagStatus = diagnoseAppCheckForAdmin(context)
                                runningDiag = false
                            }

                            YatraCard(modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            "App Check & Release Signing",
                                            fontFamily = FredokaDisplay,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = modeSummary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    YatraSecondaryButton(
                                        text = if (runningDiag) "Testing App Check..." else "Run Live App Check Test",
                                        leadingIcon = Icons.Rounded.VerifiedUser,
                                        enabled = !runningDiag,
                                        onClick = {
                                            runningDiag = true
                                            diagScope.launch {
                                                diagStatus = diagnoseAppCheckForAdmin(context)
                                                runningDiag = false
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    if (!diagStatus.isNullOrBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text(
                                                    text = diagStatus!!,
                                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                YatraGhostButton(
                                                    text = "Copy Diagnostic Output",
                                                    onClick = { clipboard.setText(AnnotatedString(diagStatus!!)) }
                                                )
                                            }
                                        }
                                    }
                                    if (BuildConfig.DEBUG) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text(
                                                    text = "This device's App Check Debug Token:",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = debugToken ?: "Generating debug token...",
                                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                if (!debugToken.isNullOrBlank()) {
                                                    YatraSecondaryButton(
                                                        text = if (copiedToken) "Copied! Paste in Firebase Console > App Check" else "Copy Debug Token",
                                                        leadingIcon = Icons.Rounded.ContentCopy,
                                                        onClick = {
                                                            clipboard.setText(AnnotatedString(debugToken!!))
                                                            copiedToken = true
                                                        },
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            YatraCard(modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.RocketLaunch, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            "Publish App Update (Live)",
                                            fontFamily = FredokaDisplay,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = "Installed: v${AppUpdateManager.installedVersionName} (#${AppUpdateManager.installedVersionCode}) • Live cloud: " +
                                            (updateConfig?.let { "v${it.latestVersionName} (#${it.latestVersionCode}, ${it.publishedBy.ifBlank { "Cloud" }})" } ?: "Checking GitHub Releases"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = updVersionName,
                                            onValueChange = { updVersionName = it },
                                            label = { Text("Version Name") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = updVersionCode,
                                            onValueChange = { updVersionCode = it.filter(Char::isDigit) },
                                            label = { Text("Build #") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.weight(0.8f)
                                        )
                                    }
                                    OutlinedTextField(
                                        value = updTitle,
                                        onValueChange = { updTitle = it },
                                        label = { Text("Update Headline (English)") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = updTitleGu,
                                        onValueChange = { updTitleGu = it },
                                        label = { Text("Update Headline (ગુજરાતી)") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = updNotesEn,
                                        onValueChange = { updNotesEn = it },
                                        label = { Text("What's New (English)") },
                                        minLines = 2,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = updNotesGu,
                                        onValueChange = { updNotesGu = it },
                                        label = { Text("નવા ફેરફારો (ગુજરાતી)") },
                                        minLines = 2,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = updUrl,
                                        onValueChange = { updUrl = it },
                                        label = { Text("Public HTTPS APK / Release URL (Optional)") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Required Update Prompt", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                            Text("Hide \"Maybe Later\" when build number is higher", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Switch(checked = updForce, onCheckedChange = { updForce = it })
                                    }
                                    YatraPrimaryButton(
                                        text = "Publish App Update Live",
                                        onClick = {
                                            val code = updVersionCode.toLongOrNull() ?: (AppUpdateManager.installedVersionCode + 1L)
                                            val nextRev = (updateConfig?.contentRevision ?: 0L) + 1L
                                            onPublishAppUpdate(
                                                code,
                                                updVersionName.trim(),
                                                updTitle.trim(),
                                                updTitleGu.trim(),
                                                updNotesEn.trim(),
                                                updNotesGu.trim(),
                                                updUrl.trim(),
                                                updForce,
                                                nextRev
                                            )
                                            updNotesEn = ""
                                            updNotesGu = ""
                                        },
                                        enabled = updVersionName.isNotBlank() && updTitle.isNotBlank(),
                                        leadingIcon = Icons.Rounded.RocketLaunch,
                                        height = YatraLayout.buttonHeightCompact,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    } else if (selectedTab == 2) {
                        // -------------------------------------------------------------
                        // TAB 2: CURRICULUM OVERRIDES
                        // -------------------------------------------------------------
                        item {
                            YatraCard(modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        "Publish Curriculum Update",
                                        fontFamily = FredokaDisplay,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        listOf("announcement", "lesson", "vocab").forEach { option ->
                                            FilterChip(
                                                selected = kind == option,
                                                onClick = { kind = option },
                                                label = { Text(option.replaceFirstChar { it.uppercase() }) }
                                            )
                                        }
                                    }
                                    OutlinedTextField(
                                        value = title,
                                        onValueChange = { title = it },
                                        label = { Text("English Title") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = titleGu,
                                        onValueChange = { titleGu = it },
                                        label = { Text("Gujarati Title (ગુજરાતી શીર્ષક)") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        (0..5).forEach { lvl ->
                                            FilterChip(
                                                selected = levelIdx == lvl,
                                                onClick = { levelIdx = lvl },
                                                label = { Text("L$lvl") }
                                            )
                                        }
                                    }
                                    OutlinedTextField(
                                        value = body,
                                        onValueChange = { body = it },
                                        label = { Text("English Content") },
                                        minLines = 2,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = bodyGu,
                                        onValueChange = { bodyGu = it },
                                        label = { Text("Gujarati Content") },
                                        minLines = 2,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    YatraPrimaryButton(
                                        text = "Publish to All Learners",
                                        onClick = {
                                            onPublishOverride(kind, title.trim(), titleGu.trim(), levelIdx, body.trim(), bodyGu.trim())
                                            title = ""
                                            titleGu = ""
                                            body = ""
                                            bodyGu = ""
                                        },
                                        enabled = title.isNotBlank() && body.isNotBlank(),
                                        leadingIcon = Icons.Rounded.Publish,
                                        height = YatraLayout.buttonHeightCompact,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }

                        item {
                            Text(
                                "Published Updates (${overrides.size})",
                                fontFamily = FredokaDisplay,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (overrides.isEmpty()) {
                            item {
                                Text("No overrides published yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else {
                            items(overrides, key = { it.id.ifBlank { it.title } }) { ov ->
                                YatraCard(
                                    shape = RoundedCornerShape(18.dp),
                                    contentPadding = PaddingValues(14.dp),
                                    shadowElevation = 0.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text("${ov.kind.uppercase()} • Level ${ov.levelIndex}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                            Text(ov.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            if (ov.gujaratiTitle.isNotBlank()) {
                                                GujaratiText(ov.gujaratiTitle, fontSize = 12.sp)
                                            }
                                            Text(ov.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        IconButton(onClick = { onDeleteOverride(ov.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete update", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // -------------------------------------------------------------
                        // TAB 3: CONTENT REPORTS
                        // -------------------------------------------------------------
                        item {
                            Text(
                                "Content Reports (${reports.size})",
                                fontFamily = FredokaDisplay,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (reports.isEmpty()) {
                            item {
                                Text("No reports submitted.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else {
                            items(reports, key = { it.id.ifBlank { "${it.reporterId}_${it.reason}" } }) { rep ->
                                val resolved = rep.status == "resolved"
                                YatraCard(
                                    shape = RoundedCornerShape(18.dp),
                                    containerColor = if (resolved) SuccessContainer else MaterialTheme.colorScheme.surface,
                                    borderColor = if (resolved) SuccessGreen.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.72f),
                                    contentPadding = PaddingValues(14.dp),
                                    shadowElevation = 0.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text("${rep.contentType} • ${rep.contentId}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                            Text(rep.reason, style = MaterialTheme.typography.bodyMedium)
                                        }
                                        if (resolved) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Resolved", tint = SuccessGreen, modifier = Modifier.size(22.dp))
                                        } else {
                                            YatraSecondaryButton(
                                                text = "Resolve",
                                                onClick = { onResolveReport(rep.id) }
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

    if (showSendAllConfirm) {
        YatraModalDialog(
            onDismissRequest = { showSendAllConfirm = false },
            title = "Confirm Broadcast to All Users",
            subtitleGu = "બધા જ યુઝર્સને પુશ નોટિફિકેશન મોકલવાની પુષ્ટિ કરો.",
            variant = YatraModalVariant.CONFIRMATION,
            icon = Icons.Rounded.Campaign,
            confirmText = "Send Now",
            onConfirm = {
                onPublishCampaign(
                    notifTitle, notifMessage,
                    notifImageUrl.takeIf { it.isNotBlank() },
                    notifCategory, notifAudience,
                    notifTargetUid.takeIf { it.isNotBlank() },
                    notifRoute, "sent"
                )
                notifTitle = ""
                notifMessage = ""
                showSendAllConfirm = false
            },
            dismissText = "Cancel"
        ) {
            Text("You are about to broadcast this push notification to all registered learners on English Yatra. This action will trigger FCM dispatch immediately.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun AdminStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    YatraCard(
        shape = RoundedCornerShape(18.dp),
        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
        contentPadding = PaddingValues(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = TabularMetricStyle, fontSize = 22.sp)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
    }
}
