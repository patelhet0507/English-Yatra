package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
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
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.testTag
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
import com.example.ui.components.SectionHeader
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraCard
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraFilterChip
import com.example.ui.components.YatraModalDialog
import com.example.ui.components.YatraModalVariant
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraRouteRule
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraStamp
import com.example.ui.components.YatraSwitchRow
import com.example.ui.components.YatraTextField
import com.example.ui.components.YatraTopBar
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraEyebrowStyle
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraSpacing
import com.example.ui.theme.YatraStroke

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

private val AI_TONES = listOf("Encouraging & Warm", "Urgent Streak", "Gujarati Blend")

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
        AdminLockedScreen(onBack = onBack)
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
    val learnersCount = maxOf(leaderboardCount, leaderboard.size)

    YatraAtmosphericBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            YatraTopBar(
                title = "Admin Studio & FCM Center",
                subtitleGu = "પુશ નોટિફિકેશન, અપડેટ્સ અને મેનેજમેન્ટ",
                onBack = onBack,
                backTestTag = "admin_back_button",
                leadingIcon = Icons.Rounded.AdminPanelSettings
            )

            AdminDeskTabs(
                selectedTab = selectedTab,
                openReports = openReports.size,
                onSelect = { tabIndex -> selectedTab = tabIndex }
            )

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = YatraLayout.maxContentWidth),
                    contentPadding = PaddingValues(
                        horizontal = YatraLayout.screenHorizontal,
                        vertical = YatraSpacing.md + 2.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(YatraSpacing.md)
                ) {
                    item(key = "admin_ledger") {
                        AdminLedger(
                            learners = learnersCount,
                            campaigns = campaigns.size,
                            openReports = openReports.size
                        )
                    }

                    if (selectedTab == 0) {
                        // -------------------------------------------------------------
                        // TAB 0: PUSH NOTIFICATION STUDIO & FCM CENTER
                        // -------------------------------------------------------------
                        item(key = "campaign_composer") {
                            val scheme = MaterialTheme.colorScheme
                            val canSendCampaign = notifTitle.isNotBlank() && notifMessage.isNotBlank()
                            YatraCard(
                                shape = RoundedCornerShape(YatraRadius.card),
                                contentPadding = PaddingValues(horizontal = YatraSpacing.md, vertical = YatraSpacing.lg),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(YatraSpacing.md)) {
                                    AdminCardHeader(
                                        icon = Icons.Rounded.Campaign,
                                        eyebrow = "Dispatch Desk",
                                        title = "Compose Push Notification",
                                        iconTint = scheme.secondary,
                                        iconContainer = YatraColors.clayWash
                                    )
                                    Text(
                                        text = "Broadcast live notifications to all or segmented learners' devices, or schedule drafts to send later.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = scheme.onSurfaceVariant
                                    )
                                    YatraSecondaryButton(
                                        text = "Open Notification History & AI Coach",
                                        onClick = onOpenNotificationHistory,
                                        leadingIcon = Icons.Rounded.AutoAwesome,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("admin_open_notif_history_button")
                                    )

                                    // AI Assistant panel
                                    Surface(
                                        shape = RoundedCornerShape(YatraRadius.field),
                                        color = YatraColors.sageWash,
                                        border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(YatraSpacing.sm + 2.dp),
                                            verticalArrangement = Arrangement.spacedBy(YatraSpacing.sm)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = scheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "AI Notification Assistant",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = scheme.onSurface
                                                )
                                            }
                                            YatraTextField(
                                                value = aiTopicInput,
                                                onValueChange = { aiTopicInput = it },
                                                label = "What is this notification about?",
                                                placeholder = "e.g. Weekend speaking challenge & 50 XP bonus",
                                                singleLine = true
                                            )
                                            AdminFormCaption("Suggested Tone")
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                AI_TONES.forEach { tone ->
                                                    YatraFilterChip(
                                                        text = tone,
                                                        selected = aiTone == tone,
                                                        onClick = { aiTone = tone }
                                                    )
                                                }
                                            }
                                            YatraSecondaryButton(
                                                text = "Generate AI",
                                                leadingIcon = Icons.Rounded.AutoAwesome,
                                                enabled = aiTopicInput.isNotBlank(),
                                                onClick = {
                                                    if (aiTopicInput.isNotBlank()) {
                                                        onGenerateAiCampaign(aiTopicInput, aiTone, notifCategory) { t, m ->
                                                            notifTitle = t
                                                            notifMessage = m
                                                        }
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }

                                    HorizontalDivider(color = YatraColors.hairlineBorder)

                                    YatraTextField(
                                        value = notifTitle,
                                        onValueChange = { notifTitle = it },
                                        label = "Notification Title",
                                        singleLine = true
                                    )
                                    YatraTextField(
                                        value = notifMessage,
                                        onValueChange = { notifMessage = it },
                                        label = "Notification Message Body",
                                        singleLine = false,
                                        minLines = 2
                                    )
                                    YatraTextField(
                                        value = notifImageUrl,
                                        onValueChange = { notifImageUrl = it },
                                        label = "Optional Banner / Image URL (HTTPS)",
                                        singleLine = true
                                    )

                                    AdminFormCaption("Notification Category")
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CATEGORY_OPTIONS.forEach { (key, label) ->
                                            YatraFilterChip(
                                                text = label,
                                                selected = notifCategory == key,
                                                onClick = { notifCategory = key }
                                            )
                                        }
                                    }

                                    AdminFormCaption("Target Audience")
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        AUDIENCE_OPTIONS.forEach { (key, label) ->
                                            YatraFilterChip(
                                                text = label,
                                                selected = notifAudience == key,
                                                onClick = { notifAudience = key }
                                            )
                                        }
                                    }

                                    if (notifAudience == "custom_uid") {
                                        YatraTextField(
                                            value = notifTargetUid,
                                            onValueChange = { notifTargetUid = it },
                                            label = "Target User Firebase UID",
                                            singleLine = true
                                        )
                                    }

                                    AdminFormCaption("In-App Destination on Tap")
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        TARGET_ROUTES.forEach { (route, label) ->
                                            YatraFilterChip(
                                                text = label,
                                                selected = notifRoute == route,
                                                onClick = { notifRoute = route }
                                            )
                                        }
                                    }

                                    AdminFormCaption("Android Notification Preview")
                                    AdminNotificationPreview(
                                        title = notifTitle,
                                        message = notifMessage
                                    )

<<<<<<< Updated upstream
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
=======
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
>>>>>>> Stashed changes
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
                                            enabled = canSendCampaign,
                                            leadingIcon = Icons.Rounded.Send,
<<<<<<< Updated upstream
                                            height = YatraLayout.buttonHeightCompact,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("admin_send_campaign_now_button")
=======
                                            modifier = Modifier.fillMaxWidth()
>>>>>>> Stashed changes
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
<<<<<<< Updated upstream
                                            enabled = notifTitle.isNotBlank() && notifMessage.isNotBlank(),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("admin_save_campaign_draft_button")
=======
                                            enabled = canSendCampaign,
                                            modifier = Modifier.fillMaxWidth()
>>>>>>> Stashed changes
                                        )
                                    }
                                }
                            }
                        }

                        item(key = "campaign_history_header") {
                            Column(verticalArrangement = Arrangement.spacedBy(YatraSpacing.xs)) {
                                YatraRouteRule()
                                SectionHeader(
                                    title = "Campaign History (${campaigns.size})",
                                    eyebrow = "Dispatch Archive"
                                )
                            }
                        }
                        if (campaigns.isEmpty()) {
                            item(key = "campaign_history_empty") {
                                AdminEmptyLedger(
                                    icon = Icons.Rounded.Campaign,
                                    title = "No campaigns created yet.",
                                    subtitleGu = "હજી સુધી કોઈ કેમ્પેન બનાવ્યું નથી."
                                )
                            }
                        } else {
<<<<<<< Updated upstream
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
=======
                            itemsIndexed(
                                items = campaigns,
                                key = { _, camp -> camp.id }
                            ) { index, camp ->
                                CampaignLedgerRow(
                                    index = index,
                                    campaign = camp,
                                    onDelete = { onDeleteCampaign(camp.id) }
                                )
>>>>>>> Stashed changes
                            }
                        }
                    } else if (selectedTab == 1) {
                        // -------------------------------------------------------------
                        // TAB 1: APP CHECK DIAGNOSTICS & PUBLISH APP UPDATE
                        // -------------------------------------------------------------
<<<<<<< Updated upstream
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
=======
                        item(key = "app_check_card") {
                            AppCheckCard()
>>>>>>> Stashed changes
                        }

                        item(key = "publish_update_card") {
                            val scheme = MaterialTheme.colorScheme
                            YatraCard(
                                shape = RoundedCornerShape(YatraRadius.card),
                                contentPadding = PaddingValues(horizontal = YatraSpacing.md, vertical = YatraSpacing.lg),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(YatraSpacing.md)) {
                                    AdminCardHeader(
                                        icon = Icons.Rounded.RocketLaunch,
                                        eyebrow = "Release Desk",
                                        title = "Publish App Update (Live)",
                                        iconTint = scheme.secondary,
                                        iconContainer = YatraColors.clayWash
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(YatraRadius.field),
                                        color = YatraColors.mutedSurface,
                                        border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = YatraSpacing.sm + 2.dp, vertical = YatraSpacing.sm),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            AdminFormCaption("Installed")
                                            Text(
                                                text = "v${AppUpdateManager.installedVersionName} (#${AppUpdateManager.installedVersionCode})",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = scheme.onSurface
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            AdminFormCaption("Live Cloud")
                                            Text(
                                                text = updateConfig?.let { "v${it.latestVersionName} (#${it.latestVersionCode}, ${it.publishedBy.ifBlank { "Cloud" }})" }
                                                    ?: "Checking GitHub Releases",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = scheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(YatraSpacing.sm)
                                    ) {
                                        YatraTextField(
                                            value = updVersionName,
                                            onValueChange = { updVersionName = it },
                                            label = "Version Name",
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        YatraTextField(
                                            value = updVersionCode,
                                            onValueChange = { updVersionCode = it.filter(Char::isDigit) },
                                            label = "Build #",
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier.weight(0.8f)
                                        )
                                    }
                                    YatraTextField(
                                        value = updTitle,
                                        onValueChange = { updTitle = it },
                                        label = "Update Headline (English)",
                                        singleLine = true
                                    )
                                    YatraTextField(
                                        value = updTitleGu,
                                        onValueChange = { updTitleGu = it },
                                        label = "Update Headline (ગુજરાતી)",
                                        singleLine = true
                                    )
                                    YatraTextField(
                                        value = updNotesEn,
                                        onValueChange = { updNotesEn = it },
                                        label = "What's New (English)",
                                        singleLine = false,
                                        minLines = 2
                                    )
                                    YatraTextField(
                                        value = updNotesGu,
                                        onValueChange = { updNotesGu = it },
                                        label = "નવા ફેરફારો (ગુજરાતી)",
                                        singleLine = false,
                                        minLines = 2
                                    )
                                    YatraTextField(
                                        value = updUrl,
                                        onValueChange = { updUrl = it },
                                        label = "Public HTTPS APK / Release URL (Optional)",
                                        singleLine = true
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(YatraRadius.field),
                                        color = YatraColors.mutedSurface,
                                        border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        YatraSwitchRow(
                                            title = "Required Update Prompt",
                                            subtitle = "Hide \"Maybe Later\" when build number is higher",
                                            checked = updForce,
                                            onCheckedChange = { updForce = it },
                                            modifier = Modifier.padding(horizontal = YatraSpacing.sm, vertical = 4.dp)
                                        )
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
                        item(key = "override_composer") {
                            val scheme = MaterialTheme.colorScheme
                            YatraCard(
                                shape = RoundedCornerShape(YatraRadius.card),
                                contentPadding = PaddingValues(horizontal = YatraSpacing.md, vertical = YatraSpacing.lg),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(YatraSpacing.md)) {
                                    AdminCardHeader(
                                        icon = Icons.Rounded.Publish,
                                        eyebrow = "Curriculum Desk",
                                        title = "Publish Curriculum Update",
                                        iconTint = scheme.primary,
                                        iconContainer = scheme.primaryContainer
                                    )
                                    AdminFormCaption("Override Kind")
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf("announcement", "lesson", "vocab").forEach { option ->
                                            YatraFilterChip(
                                                text = option.replaceFirstChar { it.uppercase() },
                                                selected = kind == option,
                                                onClick = { kind = option }
                                            )
                                        }
                                    }
                                    YatraTextField(
                                        value = title,
                                        onValueChange = { title = it },
                                        label = "English Title",
                                        singleLine = true
                                    )
                                    YatraTextField(
                                        value = titleGu,
                                        onValueChange = { titleGu = it },
                                        label = "Gujarati Title (ગુજરાતી શીર્ષક)",
                                        singleLine = true
                                    )
                                    AdminFormCaption("Target Level")
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        (0..5).forEach { lvl ->
                                            YatraFilterChip(
                                                text = "L$lvl",
                                                selected = levelIdx == lvl,
                                                onClick = { levelIdx = lvl }
                                            )
                                        }
                                    }
                                    YatraTextField(
                                        value = body,
                                        onValueChange = { body = it },
                                        label = "English Content",
                                        singleLine = false,
                                        minLines = 2
                                    )
                                    YatraTextField(
                                        value = bodyGu,
                                        onValueChange = { bodyGu = it },
                                        label = "Gujarati Content",
                                        singleLine = false,
                                        minLines = 2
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

                        item(key = "override_ledger_header") {
                            Column(verticalArrangement = Arrangement.spacedBy(YatraSpacing.xs)) {
                                YatraRouteRule()
                                SectionHeader(
                                    title = "Published Updates (${overrides.size})",
                                    eyebrow = "Override Ledger"
                                )
                            }
                        }
                        if (overrides.isEmpty()) {
                            item(key = "override_ledger_empty") {
                                AdminEmptyLedger(
                                    icon = Icons.Rounded.Publish,
                                    title = "No overrides published yet.",
                                    subtitleGu = "હજી સુધી કોઈ અપડેટ પ્રકાશિત થયું નથી."
                                )
                            }
                        } else {
                            itemsIndexed(
                                items = overrides,
                                key = { _, ov -> ov.id.ifBlank { ov.title } }
                            ) { index, ov ->
                                OverrideLedgerRow(
                                    index = index,
                                    overrideItem = ov,
                                    onDelete = { onDeleteOverride(ov.id) }
                                )
                            }
                        }
                    } else {
                        // -------------------------------------------------------------
                        // TAB 3: CONTENT REPORTS
                        // -------------------------------------------------------------
                        item(key = "reports_header") {
                            Column(verticalArrangement = Arrangement.spacedBy(YatraSpacing.xs)) {
                                YatraRouteRule()
                                SectionHeader(
                                    title = "Content Reports (${reports.size})",
                                    eyebrow = "Review Queue"
                                )
                            }
                        }
                        if (reports.isEmpty()) {
                            item(key = "reports_empty") {
                                AdminEmptyLedger(
                                    icon = Icons.Rounded.VerifiedUser,
                                    title = "No reports submitted.",
                                    subtitleGu = "કોઈ રિપોર્ટ સબમિટ થયો નથી."
                                )
                            }
                        } else {
                            itemsIndexed(
                                items = reports,
                                key = { _, rep -> rep.id.ifBlank { "${rep.reporterId}_${rep.reason}" } }
                            ) { index, rep ->
                                ReportQueueRow(
                                    index = index,
                                    report = rep,
                                    onResolve = { onResolveReport(rep.id) }
                                )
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
            Column(verticalArrangement = Arrangement.spacedBy(YatraSpacing.sm)) {
                Text(
                    text = "You are about to broadcast this push notification to all registered learners on English Yatra. This action will trigger FCM dispatch immediately.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(YatraRadius.field),
                    color = YatraColors.mutedSurface,
                    border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(YatraSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        YatraEyebrow(text = "Broadcast Preview")
                        Text(
                            text = notifTitle.ifBlank { "Notification Title" },
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = notifMessage.ifBlank { "Notification message body will appear here..." },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// EDITORIAL SHELL
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun AdminLockedScreen(onBack: () -> Unit) {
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
                    .padding(horizontal = YatraLayout.screenHorizontal, vertical = YatraSpacing.xxl),
                contentAlignment = Alignment.Center
            ) {
                YatraCard(
                    shape = RoundedCornerShape(YatraRadius.hero),
                    containerColor = MaterialTheme.colorScheme.surface,
                    borderColor = YatraColors.hairlineBorder,
                    contentPadding = PaddingValues(YatraSpacing.xl),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(YatraSpacing.sm)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(YatraRadius.card))
                                .background(YatraColors.destructiveContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Locked",
                                tint = YatraColors.destructive,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        YatraStamp(
                            text = "Restricted Ledger",
                            containerColor = YatraColors.mutedSurface,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            borderColor = YatraColors.hairlineBorder
                        )
                        Text(
                            text = "Access Denied",
                            fontFamily = EditorialSerif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 26.sp,
                            lineHeight = 31.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Admin Studio is strictly locked to the owner account ($ADMIN_EMAIL). Please sign in with that account to continue.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private data class AdminDeskTab(
    val label: String,
    val count: Int? = null
)

@Composable
private fun AdminDeskTabs(
    selectedTab: Int,
    openReports: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val tabs = listOf(
        AdminDeskTab(label = "Push Campaigns"),
        AdminDeskTab(label = "App Updates"),
        AdminDeskTab(label = "Overrides"),
        AdminDeskTab(label = "Reports", count = openReports)
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(scheme.background)
    ) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            contentPadding = PaddingValues(horizontal = YatraLayout.screenHorizontal),
            horizontalArrangement = Arrangement.spacedBy(YatraSpacing.lg)
        ) {
            itemsIndexed(tabs) { index, tab ->
                val selected = selectedTab == index
                val interaction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .height(52.dp)
                        .selectable(
                            selected = selected,
                            interactionSource = interaction,
                            indication = LocalIndication.current,
                            role = Role.Tab,
                            onClick = { onSelect(index) }
                        )
                ) {
                    Row(
                        modifier = Modifier.align(Alignment.CenterStart),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "0${index + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 0.8.sp,
                            color = if (selected) scheme.primary else YatraColors.onSurfaceMuted
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (selected) scheme.onSurface else scheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (tab.count != null) {
                            YatraStamp(
                                text = tab.count.toString(),
                                containerColor = if (tab.count > 0) YatraColors.warningContainer else YatraColors.mutedSurface,
                                contentColor = if (tab.count > 0) YatraColors.onWarningContainer else scheme.onSurfaceVariant
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(if (selected) scheme.primary else Color.Transparent)
                    )
                }
            }
        }
        HorizontalDivider(color = YatraColors.hairlineBorder)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// OFFICE LEDGER
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun AdminLedger(
    learners: Int,
    campaigns: Int,
    openReports: Int,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(YatraRadius.card)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(scheme.surface)
            .border(YatraStroke.hairline, YatraColors.hairlineBorder, shape)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = YatraSpacing.md, end = YatraSpacing.sm, top = YatraSpacing.sm, bottom = YatraSpacing.xs + 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(YatraSpacing.xs)
        ) {
            YatraEyebrow(
                text = "The Editor's Desk",
                modifier = Modifier.weight(1f)
            )
            YatraStamp(
                text = "Office Ledger",
                containerColor = YatraColors.sageWash,
                contentColor = scheme.primary
            )
        }
        HorizontalDivider(color = YatraColors.hairlineBorder)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            AdminLedgerMetric(
                value = learners.toString(),
                label = "Learners",
                modifier = Modifier.weight(1f)
            )
            VerticalDivider(
                color = YatraColors.hairlineBorder,
                modifier = Modifier.fillMaxHeight()
            )
            AdminLedgerMetric(
                value = campaigns.toString(),
                label = "Campaigns",
                modifier = Modifier.weight(1f)
            )
            VerticalDivider(
                color = YatraColors.hairlineBorder,
                modifier = Modifier.fillMaxHeight()
            )
            AdminLedgerMetric(
                value = openReports.toString(),
                label = "Open Reports",
                valueColor = if (openReports > 0) YatraColors.destructive else scheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AdminLedgerMetric(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Column(
        modifier = modifier.padding(horizontal = 10.dp, vertical = YatraSpacing.sm + 2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            fontFamily = EditorialSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 28.sp,
            lineHeight = 30.sp,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label.uppercase(),
            style = YatraEyebrowStyle.copy(fontSize = 10.sp, lineHeight = 13.sp, letterSpacing = 0.8.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SHARED EDITORIAL FORM PIECES
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun AdminCardHeader(
    icon: ImageVector,
    eyebrow: String,
    title: String,
    iconTint: Color,
    iconContainer: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(YatraSpacing.sm)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(YatraRadius.chip))
                .background(iconContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            YatraEyebrow(text = eyebrow)
            Text(
                text = title,
                fontFamily = EditorialSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 23.sp,
                lineHeight = 27.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AdminFormCaption(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = YatraEyebrowStyle,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

@Composable
private fun AdminNotificationPreview(
    title: String,
    message: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(YatraRadius.field),
        color = YatraColors.heroSurface,
        border = BorderStroke(YatraStroke.hairline, YatraColors.heroAccent.copy(alpha = 0.28f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(YatraSpacing.md),
            verticalArrangement = Arrangement.spacedBy(YatraSpacing.xs + 2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(YatraSpacing.xs)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(YatraRadius.xs))
                        .background(YatraColors.heroAccent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Campaign,
                        contentDescription = null,
                        tint = YatraColors.heroAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = "ENGLISH YATRA",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.1.sp,
                    color = YatraColors.heroAccent
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "Just now",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 0.4.sp,
                    color = YatraColors.onHeroSurfaceMuted
                )
            }
            Text(
                text = title.ifBlank { "Notification Title" },
                style = MaterialTheme.typography.titleSmall,
                color = if (title.isBlank()) YatraColors.onHeroSurfaceMuted else YatraColors.onHeroSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = message.ifBlank { "Notification message body will appear here..." },
                style = MaterialTheme.typography.bodySmall,
                color = YatraColors.onHeroSurfaceMuted,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AdminEmptyLedger(
    icon: ImageVector,
    title: String,
    subtitleGu: String,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(YatraRadius.card)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(YatraColors.mutedSurface.copy(alpha = 0.55f))
            .border(YatraStroke.hairline, YatraColors.hairlineBorder, shape)
            .padding(horizontal = YatraSpacing.md, vertical = YatraSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(YatraSpacing.sm)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(YatraRadius.chip))
                .background(scheme.surface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = YatraColors.onSurfaceMuted,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = scheme.onSurface
            )
            GujaratiText(text = subtitleGu, fontSize = 12.5.sp)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// LEDGER ROWS & STATUS STAMPS
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun CampaignStatusStamp(
    status: String,
    modifier: Modifier = Modifier
) {
    val normalized = status.lowercase()
    val container: Color
    val content: Color
    when (normalized) {
        "sent", "published" -> {
            container = YatraColors.successContainer
            content = YatraColors.onSuccessContainer
        }
        "scheduled" -> {
            container = YatraColors.warningContainer
            content = YatraColors.onWarningContainer
        }
        "draft" -> {
            container = YatraColors.mutedSurface
            content = MaterialTheme.colorScheme.onSurfaceVariant
        }
        else -> {
            container = MaterialTheme.colorScheme.surfaceVariant
            content = MaterialTheme.colorScheme.onSurfaceVariant
        }
    }
    YatraStamp(
        text = status.uppercase(),
        containerColor = container,
        contentColor = content,
        borderColor = YatraColors.hairlineBorder,
        modifier = modifier
    )
}

@Composable
private fun AppCheckCard(modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var debugToken by remember { mutableStateOf<String?>(null) }
    var copiedToken by remember { mutableStateOf(false) }
    val modeSummary = remember(context) { getAppCheckModeSummary(context) }

    LaunchedEffect(Unit) {
        if (BuildConfig.DEBUG) {
            debugToken = ensureAndReadDebugAppCheckSecret(context)
        }
    }

    YatraCard(
        shape = RoundedCornerShape(YatraRadius.card),
        contentPadding = PaddingValues(horizontal = YatraSpacing.md, vertical = YatraSpacing.lg),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(YatraSpacing.sm)) {
            AdminCardHeader(
                icon = Icons.Rounded.VerifiedUser,
                eyebrow = "Release Integrity",
                title = "App Check & Release Signing",
                iconTint = scheme.primary,
                iconContainer = scheme.primaryContainer
            )
            Text(
                text = modeSummary,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant
            )
            if (BuildConfig.DEBUG) {
                Surface(
                    shape = RoundedCornerShape(YatraRadius.field),
                    color = YatraColors.mutedSurface,
                    border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(YatraSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(YatraSpacing.xs)
                    ) {
                        Text(
                            text = "This device's App Check Debug Token:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onSurface
                        )
                        Text(
                            text = debugToken ?: "Generating debug token...",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 17.sp
                            ),
                            color = if (debugToken.isNullOrBlank()) YatraColors.onSurfaceMuted else scheme.onSurface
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(YatraRadius.field))
                        .background(YatraColors.tealWash.copy(alpha = 0.65f))
                        .padding(YatraSpacing.sm),
                    horizontalArrangement = Arrangement.spacedBy(YatraSpacing.sm),
                    verticalAlignment = Alignment.Top
                ) {
                    YatraStamp(
                        text = "Tip",
                        containerColor = scheme.surface,
                        contentColor = scheme.tertiary,
                        borderColor = YatraColors.hairlineBorder
                    )
                    Text(
                        text = "Add RELEASE_KEYSTORE_BASE64, STORE_PASSWORD & KEY_PASSWORD to GitHub Secrets so GitHub Releases build a Release APK (uses reCAPTCHA automatically with no debug tokens needed).",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CampaignLedgerRow(
    index: Int,
    campaign: AdminNotificationCampaign,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = YatraSpacing.sm),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(YatraSpacing.sm)
        ) {
            Text(
                text = (index + 1).toString().padStart(2, '0'),
                fontFamily = EditorialSerif,
                fontSize = 22.sp,
                lineHeight = 24.sp,
                color = YatraColors.onSurfaceMuted,
                modifier = Modifier
                    .width(30.dp)
                    .padding(top = 3.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CampaignStatusStamp(status = campaign.status)
                    Text(
                        text = campaign.category,
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 0.4.sp,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    text = campaign.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = scheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = campaign.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Audience: ${campaign.targetAudience} • Route: ${campaign.targetRoute}",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 0.3.sp,
                    color = YatraColors.onSurfaceMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(YatraLayout.minTouchTarget)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete campaign",
                    tint = YatraColors.destructive,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
        HorizontalDivider(color = YatraColors.hairlineBorder)
    }
}

@Composable
private fun OverrideLedgerRow(
    index: Int,
    overrideItem: CurriculumOverride,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = YatraSpacing.sm),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(YatraSpacing.sm)
        ) {
            Text(
                text = (index + 1).toString().padStart(2, '0'),
                fontFamily = EditorialSerif,
                fontSize = 22.sp,
                lineHeight = 24.sp,
                color = YatraColors.onSurfaceMuted,
                modifier = Modifier
                    .width(30.dp)
                    .padding(top = 3.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    YatraStamp(
                        text = overrideItem.kind,
                        containerColor = scheme.primaryContainer,
                        contentColor = scheme.onPrimaryContainer
                    )
                    YatraStamp(
                        text = "Level ${overrideItem.levelIndex}",
                        containerColor = YatraColors.mutedSurface,
                        contentColor = scheme.onSurfaceVariant,
                        borderColor = YatraColors.hairlineBorder
                    )
                }
                Text(
                    text = overrideItem.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = scheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (overrideItem.gujaratiTitle.isNotBlank()) {
                    GujaratiText(
                        text = overrideItem.gujaratiTitle,
                        fontSize = 12.5.sp,
                        maxLines = 2
                    )
                }
                Text(
                    text = overrideItem.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(YatraLayout.minTouchTarget)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete update",
                    tint = YatraColors.destructive,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
        HorizontalDivider(color = YatraColors.hairlineBorder)
    }
}

@Composable
private fun ReportQueueRow(
    index: Int,
    report: ContentReport,
    onResolve: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val resolved = report.status == "resolved"
    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = YatraSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(YatraSpacing.xs)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(YatraSpacing.sm)
            ) {
                Text(
                    text = (index + 1).toString().padStart(2, '0'),
                    fontFamily = EditorialSerif,
                    fontSize = 22.sp,
                    lineHeight = 24.sp,
                    color = YatraColors.onSurfaceMuted,
                    modifier = Modifier
                        .width(30.dp)
                        .padding(top = 3.dp)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        YatraStamp(
                            text = if (resolved) "Resolved" else "Open",
                            containerColor = if (resolved) YatraColors.successContainer else YatraColors.warningContainer,
                            contentColor = if (resolved) YatraColors.onSuccessContainer else YatraColors.onWarningContainer
                        )
                        Text(
                            text = "${report.contentType} • ${report.contentId}",
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 0.4.sp,
                            color = scheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        text = report.reason,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurface,
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (resolved) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Resolved",
                        tint = YatraColors.success,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(22.dp)
                    )
                }
            }
            if (!resolved) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 42.dp)
                ) {
                    YatraSecondaryButton(
                        text = "Resolve",
                        onClick = onResolve
                    )
                }
            }
        }
        HorizontalDivider(color = YatraColors.hairlineBorder)
    }
}
