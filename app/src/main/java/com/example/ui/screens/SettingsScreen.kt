package com.example.ui.screens

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AppUpdateManager
import com.example.core.PushNotificationManager
import com.example.core.ReminderManager
import com.example.core.SmartNotifSettings
import com.example.core.SmartNotificationScheduler
import com.example.data.model.AppUpdateConfig
import com.example.data.model.UserProfile
import com.example.ui.components.GujaratiText
import com.example.ui.components.UserAvatar
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraCard
import com.example.ui.components.YatraDestructiveButton
import com.example.ui.components.YatraModalDialog
import com.example.ui.components.YatraModalVariant
import com.example.ui.components.YatraPillBadge
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraTopBar
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.YatraLayout

private val AVATAR_EMOJIS = listOf("🦚", "🦁", "🦉", "🌟", "🎓", "🚀", "📚", "🌼", "🐘", "🔥")
private val DAILY_TARGETS = listOf(5, 10, 15, 20)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    profile: UserProfile?,
    isAdmin: Boolean = false,
    onSaveSettings: (
        displayName: String?,
        preferredLanguage: String?,
        dailyTargetMinutes: Int?,
        darkTheme: Boolean?,
        soundEffects: Boolean?,
        gujaratiHints: Boolean?,
        avatarEmoji: String?
    ) -> Unit,
    onUpdateFontScale: (String) -> Unit = {},
    onUpdateReminder: (enabled: Boolean, hour: Int, minute: Int) -> Unit = { _, _, _ -> },
    pushStatusTick: Int = 0,
    onUpdateNotificationPrefs: (releases: Boolean, announcements: Boolean, features: Boolean) -> Unit = { _, _, _ -> },
    smartSettings: SmartNotifSettings = SmartNotifSettings.fromProfile(profile ?: UserProfile()),
    learnedStudyHour: Int = 19,
    hasLearnedHabit: Boolean = false,
    unreadNotificationsCount: Int = 0,
    isRefreshingAiQueue: Boolean = false,
    onUpdateSmartSettings: (SmartNotifSettings) -> Unit = {},
    onOpenNotificationHistory: () -> Unit = {},
    onPreviewAiCoach: () -> Unit = {},
    updateConfig: AppUpdateConfig? = null,
    isCheckingUpdate: Boolean = false,
    onCheckForUpdates: () -> Unit = {},
    onOpenUpdateDialog: () -> Unit = {},
    latestChangelogVersion: String = AppUpdateManager.installedVersionName,
    hasUnseenChangelog: Boolean = false,
    onOpenChangelog: () -> Unit = {},
    onSubmitReport: (contentType: String, contentId: String, reason: String) -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var name by remember(profile?.displayName) { mutableStateOf(profile?.displayName.orEmpty()) }
    var selectedEmoji by remember(profile?.avatarEmoji) { mutableStateOf(profile?.avatarEmoji ?: "🦚") }
    var selectedTarget by remember(profile?.dailyTargetMinutes) { mutableIntStateOf((profile?.dailyTargetMinutes ?: 10L).toInt()) }
    var selectedLang by remember(profile?.preferredLanguage) { mutableStateOf(profile?.preferredLanguage ?: "gu") }
    var darkTheme by remember(profile?.darkTheme) { mutableStateOf(profile?.darkTheme ?: false) }
    var gujaratiHints by remember(profile?.gujaratiHints) { mutableStateOf(profile?.gujaratiHints ?: true) }
    var soundEffects by remember(profile?.soundEffects) { mutableStateOf(profile?.soundEffects ?: true) }
    var fontScale by remember(profile?.fontScale) { mutableStateOf(profile?.fontScale ?: "normal") }
    var reminderEnabled by remember(profile?.reminderEnabled) { mutableStateOf(profile?.reminderEnabled ?: false) }
    var reminderHour by remember(profile?.reminderHour) { mutableIntStateOf((profile?.reminderHour ?: 19L).toInt()) }
    var urgentAlertsEnabled by remember { mutableStateOf(ReminderManager.isUrgentAlertsEnabled(context)) }
    var notifReleases by remember(profile?.notifReleases) { mutableStateOf(profile?.notifReleases ?: true) }
    var notifAnnouncements by remember(profile?.notifAnnouncements) { mutableStateOf(profile?.notifAnnouncements ?: true) }
    var notifFeatures by remember(profile?.notifFeatures) { mutableStateOf(profile?.notifFeatures ?: true) }
    var localSmart by remember(smartSettings) { mutableStateOf(smartSettings) }
    val pushStatus = remember(pushStatusTick, notifReleases, notifAnnouncements, notifFeatures) {
        PushNotificationManager.getRegistrationStatus(context)
    }
    val streakSafeToday = remember(profile?.lastActiveDate, profile?.dailyXpToday, profile?.dailyXpDate) {
        ReminderManager.isStreakSafeToday(context)
    }
    var showReportDialog by remember { mutableStateOf(false) }
    var pendingPreviewType by remember { mutableStateOf<String?>(null) }
    var pendingPushCategory by remember { mutableStateOf<String?>(null) }

    fun firePreview(type: String) {
        val ok = when (type) {
            "evening" -> ReminderManager.sendPreviewEveningWarning(context)
            "final" -> ReminderManager.sendPreviewFinalWarning(context)
            "release" -> PushNotificationManager.sendReleasePreviewNotification(context)
            else -> ReminderManager.sendPreviewNotification(context)
        }
        val msg = if (ok) {
            if (type == "release") "Preview sent! Tap it to open What's New."
            else "Notification sent! Pull down your notification bar."
        } else {
            "Notifications are blocked in Android Settings."
        }
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    val pushPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val pending = pendingPushCategory
        pendingPushCategory = null
        if (granted) {
            when (pending) {
                "releases" -> {
                    notifReleases = true
                    onUpdateNotificationPrefs(true, notifAnnouncements, notifFeatures)
                }
                "announcements" -> {
                    notifAnnouncements = true
                    onUpdateNotificationPrefs(notifReleases, true, notifFeatures)
                }
                "features" -> {
                    notifFeatures = true
                    localSmart = localSmart.copy(features = true)
                    onUpdateNotificationPrefs(notifReleases, notifAnnouncements, true)
                }
                "preview_release" -> firePreview("release")
                "preview_ai_coach" -> onPreviewAiCoach()
                "dailyReminders" -> {
                    val updated = localSmart.copy(dailyReminders = true)
                    localSmart = updated
                    onUpdateSmartSettings(updated)
                }
                "vocabGrammar" -> {
                    val updated = localSmart.copy(vocabGrammar = true)
                    localSmart = updated
                    onUpdateSmartSettings(updated)
                }
                "speakingListening" -> {
                    val updated = localSmart.copy(speakingListening = true)
                    localSmart = updated
                    onUpdateSmartSettings(updated)
                }
                "streaksMilestones" -> {
                    val updated = localSmart.copy(streaksMilestones = true)
                    localSmart = updated
                    onUpdateSmartSettings(updated)
                }
                "weeklySummary" -> {
                    val updated = localSmart.copy(weeklySummary = true)
                    localSmart = updated
                    onUpdateSmartSettings(updated)
                }
                "lessonSuggestions" -> {
                    val updated = localSmart.copy(lessonSuggestions = true)
                    localSmart = updated
                    onUpdateSmartSettings(updated)
                }
            }
        } else {
            Toast.makeText(context, "Allow Notifications to receive app updates & AI coaching alerts.", Toast.LENGTH_SHORT).show()
        }
    }

    val notifPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val pending = pendingPreviewType
        pendingPreviewType = null
        if (granted) {
            reminderEnabled = true
            ReminderManager.scheduleDailyReminder(context, reminderHour, 0)
            onUpdateReminder(true, reminderHour, 0)
            if (pending != null) firePreview(pending)
        } else {
            Toast.makeText(context, "Please allow Notifications to receive streak alerts.", Toast.LENGTH_SHORT).show()
            reminderEnabled = false
            onUpdateReminder(false, reminderHour, 0)
        }
    }

    fun requestOrTogglePush(categoryKey: String, enable: Boolean) {
        if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !ReminderManager.hasNotificationPermission(context)) {
            pendingPushCategory = categoryKey
            pushPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            return
        }
        when (categoryKey) {
            "releases" -> {
                notifReleases = enable
                localSmart = localSmart.copy(releases = enable)
            }
            "announcements" -> {
                notifAnnouncements = enable
                localSmart = localSmart.copy(announcements = enable)
            }
            "features" -> {
                notifFeatures = enable
                localSmart = localSmart.copy(features = enable)
            }
        }
        onUpdateNotificationPrefs(notifReleases, notifAnnouncements, notifFeatures)
    }

    fun requestOrUpdateSmart(categoryKey: String, transform: (SmartNotifSettings) -> SmartNotifSettings, needsPermission: Boolean = false) {
        if (needsPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !ReminderManager.hasNotificationPermission(context)) {
            pendingPushCategory = categoryKey
            pushPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            return
        }
        val updated = transform(localSmart)
        localSmart = updated
        onUpdateSmartSettings(updated)
    }

    fun requestOrSendPreview(type: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !ReminderManager.hasNotificationPermission(context)) {
            if (type == "release") {
                pendingPushCategory = "preview_release"
                pushPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else if (type == "ai_coach") {
                pendingPushCategory = "preview_ai_coach"
                pushPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                pendingPreviewType = type
                notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else if (!ReminderManager.areNotificationsFullyEnabled(context)) {
            Toast.makeText(context, "Enable notifications for English Yatra in Android Settings.", Toast.LENGTH_SHORT).show()
            ReminderManager.openNotificationSettings(context)
        } else if (type == "ai_coach") {
            onPreviewAiCoach()
        } else {
            firePreview(type)
        }
    }

    YatraAtmosphericBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            YatraTopBar(
                title = "Profile & Settings",
                subtitleGu = "પ્રોફાઇલ અને પસંદગીઓ",
                onBack = onBack,
                backTestTag = "settings_back_button",
                leadingIcon = Icons.Rounded.Settings
            )

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = YatraLayout.maxContentWidth)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                YatraCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "Profile Photo & Name",
                            fontFamily = FredokaDisplay,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            UserAvatar(
                                photoUrl = profile?.photoUrl,
                                emoji = selectedEmoji,
                                frameId = profile?.equippedFrame ?: "classic",
                                size = 68.dp,
                                contentDescription = "Your Google account profile picture"
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    profile?.displayName?.ifBlank { "English Learner" } ?: "English Learner",
                                    fontFamily = FredokaDisplay,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                                Text(
                                    "Synced from your Google account",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                GujaratiText("નીચેનો ઇમોજી બેકઅપ અવતાર તરીકે વપરાશે", fontSize = 11.sp)
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(AVATAR_EMOJIS) { emoji ->
                                val active = selectedEmoji == emoji
                                val emojiInteraction = remember(emoji) { MutableInteractionSource() }
                                Surface(
                                    onClick = { selectedEmoji = emoji },
                                    interactionSource = emojiInteraction,
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    border = if (active) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .tactilePressScale(emojiInteraction, pressedScale = 0.92f)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(emoji, fontSize = 24.sp)
                                    }
                                }
                            }
                        }
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Display Name") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_name_input")
                        )
                        if (!profile?.email.isNullOrBlank()) {
                            Text(
                                text = "Signed in as ${profile?.email}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        YatraPrimaryButton(
                            text = "Save Profile",
                            onClick = {
                                onSaveSettings(
                                    name.trim().ifBlank { null },
                                    selectedLang,
                                    selectedTarget,
                                    darkTheme,
                                    soundEffects,
                                    gujaratiHints,
                                    selectedEmoji
                                )
                            },
                            leadingIcon = Icons.Rounded.Save,
                            height = YatraLayout.buttonHeightCompact,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_save_button")
                        )
                    }
                }

                YatraCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "Learning Preferences",
                            fontFamily = FredokaDisplay,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text("Daily Target", style = MaterialTheme.typography.labelLarge)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            DAILY_TARGETS.forEach { mins ->
                                FilterChip(
                                    selected = selectedTarget == mins,
                                    onClick = {
                                        selectedTarget = mins
                                        onSaveSettings(null, null, mins, null, null, null, null)
                                    },
                                    label = { Text("${mins}m") }
                                )
                            }
                        }

                        Text("Instructional Language", style = MaterialTheme.typography.labelLarge)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            FilterChip(
                                selected = selectedLang == "gu",
                                onClick = {
                                    selectedLang = "gu"
                                    onSaveSettings(null, "gu", null, null, null, null, null)
                                },
                                label = { Text("ગુજરાતી + English") }
                            )
                            FilterChip(
                                selected = selectedLang == "en",
                                onClick = {
                                    selectedLang = "en"
                                    onSaveSettings(null, "en", null, null, null, null, null)
                                },
                                label = { Text("English Only") }
                            )
                        }

                        PreferenceSwitchRow(
                            icon = Icons.Rounded.DarkMode,
                            title = "Dark Theme",
                            subtitle = "Easier on the eyes at night",
                            checked = darkTheme,
                            onCheckedChange = {
                                darkTheme = it
                                onSaveSettings(null, null, null, it, null, null, null)
                            }
                        )
                        PreferenceSwitchRow(
                            icon = Icons.Rounded.Translate,
                            title = "Gujarati Hints",
                            subtitle = "Show Gujarati explanations in lessons",
                            checked = gujaratiHints,
                            onCheckedChange = {
                                gujaratiHints = it
                                onSaveSettings(null, null, null, null, null, it, null)
                            }
                        )
                        PreferenceSwitchRow(
                            icon = Icons.Rounded.VolumeUp,
                            title = "Sound Effects",
                            subtitle = "Audio cues during practice",
                            checked = soundEffects,
                            onCheckedChange = {
                                soundEffects = it
                                onSaveSettings(null, null, null, null, it, null, null)
                            }
                        )
                        val tts = com.example.core.rememberTtsManager()
                        YatraSecondaryButton(
                            text = if (tts.gujaratiVoiceAvailable) "Gujarati Voice Active • Voice Settings"
                            else "Install Natural Gujarati Voice (gu-IN)",
                            onClick = { tts.openTtsVoiceSettings(context) },
                            leadingIcon = Icons.Rounded.VolumeUp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                YatraCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.TextFields, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Readability & Font Size",
                                fontFamily = FredokaDisplay,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("normal" to "Standard", "large" to "Large", "xl" to "Extra Large").forEach { (id, label) ->
                                FilterChip(
                                    selected = fontScale == id,
                                    onClick = {
                                        fontScale = id
                                        onUpdateFontScale(id)
                                    },
                                    label = { Text(label) }
                                )
                            }
                        }

                        PreferenceSwitchRow(
                            icon = Icons.Rounded.NotificationsActive,
                            title = "Streak-Saver Alerts",
                            subtitle = "Daily nudge (${reminderHour}:00) + automatic alerts before midnight",
                            checked = reminderEnabled,
                            onCheckedChange = { enable ->
                                if (enable) {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        !ReminderManager.hasNotificationPermission(context)
                                    ) {
                                        notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        reminderEnabled = true
                                        ReminderManager.scheduleDailyReminder(context, reminderHour, 0)
                                        onUpdateReminder(true, reminderHour, 0)
                                    }
                                } else {
                                    reminderEnabled = false
                                    ReminderManager.cancelDailyReminder(context)
                                    onUpdateReminder(false, reminderHour, 0)
                                }
                            }
                        )

                        AnimatedVisibility(visible = reminderEnabled) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (streakSafeToday) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    GujaratiText(
                                        text = if (streakSafeToday) {
                                            "✅ આજનો સ્ટ્રીક સુરક્ષિત છે! આજે ફરીથી નોટિફિકેશન નહીં આવે."
                                        } else {
                                            "⏳ આજે અભ્યાસ બાકી છે — સ્ટ્રીક બચાવવા 9 PM અને 11 PM એ એલર્ટ મળશે."
                                        },
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (streakSafeToday) MaterialTheme.colorScheme.onPrimaryContainer
                                        else MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }

                                PreferenceSwitchRow(
                                    icon = Icons.Rounded.NotificationsActive,
                                    title = "Urgent Countdown Alerts",
                                    subtitle = "9:00 PM warning & 11:00 PM last-hour alert if streak is at risk",
                                    checked = urgentAlertsEnabled,
                                    onCheckedChange = { enabled ->
                                        urgentAlertsEnabled = enabled
                                        ReminderManager.setUrgentAlertsEnabled(context, enabled)
                                    }
                                )

                                Text("Gentle Reminder Time", style = MaterialTheme.typography.labelLarge)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf(8 to "8 AM", 13 to "1 PM", 19 to "7 PM", 20 to "8 PM").forEach { (hr, lbl) ->
                                        FilterChip(
                                            selected = reminderHour == hr,
                                            onClick = {
                                                reminderHour = hr
                                                ReminderManager.scheduleDailyReminder(context, hr, 0)
                                                onUpdateReminder(true, hr, 0)
                                            },
                                            label = { Text(lbl) }
                                        )
                                    }
                                }
                            }
                        }

                        if (!ReminderManager.areNotificationsFullyEnabled(context)) {
                            YatraSecondaryButton(
                                text = "Enable in Android Settings",
                                onClick = { ReminderManager.openNotificationSettings(context) },
                                leadingIcon = Icons.Rounded.NotificationsActive,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("open_notification_settings_button")
                            )
                        }

                        Text("Test Streak Notifications", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            YatraSecondaryButton(
                                text = "Daily",
                                onClick = { requestOrSendPreview("gentle") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("test_gentle_alert_button")
                            )
                            YatraSecondaryButton(
                                text = "9 PM",
                                onClick = { requestOrSendPreview("evening") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("test_evening_alert_button")
                            )
                            YatraSecondaryButton(
                                text = "11 PM",
                                onClick = { requestOrSendPreview("final") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("test_final_alert_button")
                            )
                        }
                    }
                }

                YatraCard(modifier = Modifier.fillMaxWidth()) {
                    val showAdminCoachControls = isAdmin && com.example.core.isCurrentUserAdmin()
                    val notifAllowed = ReminderManager.areNotificationsFullyEnabled(context)
                    val statusBadge = when {
                        !notifAllowed -> "Permission Needed"
                        pushStatus.lastError != null -> "Sync Pending"
                        pushStatus.hasToken && pushStatus.lastSyncedAtMs > 0L -> "Connected"
                        else -> "Registering"
                    }
                    val statusDetail = when {
                        !notifAllowed -> "Turn on Android notifications to receive updates even when the app is closed."
                        pushStatus.lastError != null -> "Last sync issue: ${pushStatus.lastError}"
                        pushStatus.hasToken && pushStatus.lastSyncedAtMs > 0L -> if (showAdminCoachControls) {
                            "This device is registered for FCM push updates & admin AI coach broadcasts."
                        } else {
                            "This device is registered for release and announcement notifications."
                        }
                        else -> "Waiting to finish registering this device with push services."
                    }
                    val habitSummary = if (hasLearnedHabit) {
                        "Learned best study time: ${SmartNotificationScheduler.formatHour(learnedStudyHour)} (from your recent sessions)"
                    } else {
                        "Preferred study time: ${SmartNotificationScheduler.formatHour(localSmart.preferredStudyHour)} (adapts after 3 sessions)"
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    if (showAdminCoachControls) "AI Coach & Push Updates" else "Notification Updates",
                                    fontFamily = FredokaDisplay,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            YatraPillBadge(
                                text = statusBadge,
                                containerColor = if (statusBadge == "Connected") MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = if (statusBadge == "Connected") MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Text(
                            text = statusDetail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (showAdminCoachControls) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = habitSummary,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Admin-only AI Coach notes can be previewed or broadcast to all users.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Text("Personalized Coaching Categories", style = MaterialTheme.typography.labelLarge)
                            PreferenceSwitchRow(
                                icon = Icons.Rounded.NotificationsActive,
                                title = "Daily Learning Reminders",
                                subtitle = "Gentle, varied nudges timed around your routine",
                                checked = localSmart.dailyReminders,
                                onCheckedChange = { enable ->
                                    requestOrUpdateSmart("dailyReminders", { it.copy(dailyReminders = enable) }, needsPermission = enable)
                                },
                                switchTestTag = "coach_toggle_daily"
                            )
                            PreferenceSwitchRow(
                                icon = Icons.Rounded.Translate,
                                title = "Vocabulary & Grammar Tips",
                                subtitle = "Targeted suggestions from your review queue and weak areas",
                                checked = localSmart.vocabGrammar,
                                onCheckedChange = { enable ->
                                    requestOrUpdateSmart("vocabGrammar", { it.copy(vocabGrammar = enable) }, needsPermission = enable)
                                },
                                switchTestTag = "coach_toggle_vocab"
                            )
                            PreferenceSwitchRow(
                                icon = Icons.Rounded.RecordVoiceOver,
                                title = "Speaking & Listening Practice",
                                subtitle = "Short prompts for speaking studio and bilingual stories",
                                checked = localSmart.speakingListening,
                                onCheckedChange = { enable ->
                                    requestOrUpdateSmart("speakingListening", { it.copy(speakingListening = enable) }, needsPermission = enable)
                                },
                                switchTestTag = "coach_toggle_speaking"
                            )
                            PreferenceSwitchRow(
                                icon = Icons.Rounded.AutoAwesome,
                                title = "Streaks & Milestone Celebrations",
                                subtitle = "Real milestone alerts as you hit genuine goals",
                                checked = localSmart.streaksMilestones,
                                onCheckedChange = { enable ->
                                    requestOrUpdateSmart("streaksMilestones", { it.copy(streaksMilestones = enable) }, needsPermission = enable)
                                },
                                switchTestTag = "coach_toggle_streaks"
                            )
                            PreferenceSwitchRow(
                                icon = Icons.Rounded.Insights,
                                title = "Weekly Progress Summaries",
                                subtitle = "Recaps grounded in your last 7 days of real XP",
                                checked = localSmart.weeklySummary,
                                onCheckedChange = { enable ->
                                    requestOrUpdateSmart("weeklySummary", { it.copy(weeklySummary = enable) }, needsPermission = enable)
                                },
                                switchTestTag = "coach_toggle_weekly"
                            )
                            PreferenceSwitchRow(
                                icon = Icons.Rounded.MenuBook,
                                title = "Next-Lesson Suggestions",
                                subtitle = "Why your next lesson helps your stated learning goal",
                                checked = localSmart.lessonSuggestions,
                                onCheckedChange = { enable ->
                                    requestOrUpdateSmart("lessonSuggestions", { it.copy(lessonSuggestions = enable) }, needsPermission = enable)
                                },
                                switchTestTag = "coach_toggle_lessons"
                            )

                            Text("Daily Coach Limit", style = MaterialTheme.typography.labelLarge)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                (1..4).forEach { cap ->
                                    FilterChip(
                                        selected = localSmart.maxPerDay == cap,
                                        onClick = {
                                            requestOrUpdateSmart("maxPerDay", { it.copy(maxPerDay = cap) })
                                        },
                                        label = { Text("$cap / day") },
                                        modifier = Modifier.testTag("coach_cap_$cap")
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.NightlightRound, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    "Quiet Hours (${SmartNotificationScheduler.formatHour(localSmart.quietHoursStart)} – ${SmartNotificationScheduler.formatHour(localSmart.quietHoursEnd)})",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            Text("Start quiet hours", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf(21, 22, 23, 0).forEach { hr ->
                                    FilterChip(
                                        selected = localSmart.quietHoursStart == hr,
                                        onClick = {
                                            requestOrUpdateSmart("quietStart", { it.copy(quietHoursStart = hr) })
                                        },
                                        label = { Text(SmartNotificationScheduler.formatHour(hr)) }
                                    )
                                }
                            }
                            Text("End quiet hours", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf(6, 7, 8, 9).forEach { hr ->
                                    FilterChip(
                                        selected = localSmart.quietHoursEnd == hr,
                                        onClick = {
                                            requestOrUpdateSmart("quietEnd", { it.copy(quietHoursEnd = hr) })
                                        },
                                        label = { Text(SmartNotificationScheduler.formatHour(hr)) }
                                    )
                                }
                            }
                        }

                        Text("App & Community Push Updates", style = MaterialTheme.typography.labelLarge)
                        PreferenceSwitchRow(
                            icon = Icons.Rounded.RocketLaunch,
                            title = "App Releases & Updates",
                            subtitle = "Notify when a new version is published",
                            checked = notifReleases,
                            onCheckedChange = { requestOrTogglePush("releases", it) },
                            switchTestTag = "push_toggle_releases"
                        )
                        PreferenceSwitchRow(
                            icon = Icons.Rounded.Campaign,
                            title = "Announcements & Tips",
                            subtitle = "Important community updates and guidance",
                            checked = notifAnnouncements,
                            onCheckedChange = { requestOrTogglePush("announcements", it) },
                            switchTestTag = "push_toggle_announcements"
                        )
                        PreferenceSwitchRow(
                            icon = Icons.Rounded.Forum,
                            title = "New Learning Features",
                            subtitle = "Alerts for new lessons, stories, and tools",
                            checked = notifFeatures,
                            onCheckedChange = { requestOrTogglePush("features", it) },
                            switchTestTag = "push_toggle_features"
                        )

                        if (showAdminCoachControls) {
                            YatraPrimaryButton(
                                text = if (unreadNotificationsCount > 0) {
                                    "Notification History & AI Coach ($unreadNotificationsCount new)"
                                } else {
                                    "Notification History & AI Coach"
                                },
                                onClick = onOpenNotificationHistory,
                                leadingIcon = Icons.Rounded.History,
                                height = YatraLayout.buttonHeightCompact,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_notif_history_button")
                            )
                            YatraSecondaryButton(
                                text = if (isRefreshingAiQueue) "Preparing AI Coach Preview..." else "Preview AI Coach Alert",
                                onClick = { requestOrSendPreview("ai_coach") },
                                loading = isRefreshingAiQueue,
                                leadingIcon = Icons.Rounded.AutoAwesome,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("test_ai_coach_push_button")
                            )
                        }
                        YatraSecondaryButton(
                            text = "Preview Release Alert (Opens What's New)",
                            onClick = { requestOrSendPreview("release") },
                            leadingIcon = Icons.Outlined.NewReleases,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("test_release_push_button")
                        )
                    }
                }

                YatraCard(modifier = Modifier.fillMaxWidth()) {
                    val hasUpdate = AppUpdateManager.isBuildUpdateAvailable(updateConfig) ||
                        AppUpdateManager.isContentUpdateAvailable(context, updateConfig)
                    val checkedLabel = remember(isCheckingUpdate, updateConfig?.updatedAt) {
                        AppUpdateManager.lastCheckedFormatted(context)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.RocketLaunch, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "App Updates",
                                    fontFamily = FredokaDisplay,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            YatraPillBadge(
                                text = if (hasUpdate) "Update Ready" else "Up to Date",
                                containerColor = if (hasUpdate) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
                                contentColor = if (hasUpdate) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Text(
                            text = "Installed: v${AppUpdateManager.installedVersionName} (Build ${AppUpdateManager.installedVersionCode}) • $checkedLabel\nAuto-updates from GitHub: patelhet0507/English-Yatra",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (hasUpdate && updateConfig != null) {
                            YatraPrimaryButton(
                                text = "View Update v${updateConfig.latestVersionName}",
                                onClick = onOpenUpdateDialog,
                                leadingIcon = Icons.Rounded.RocketLaunch,
                                height = YatraLayout.buttonHeightCompact,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_open_update_button")
                            )
                        }
                        YatraSecondaryButton(
                            text = if (isCheckingUpdate) "Checking..." else "Check for Updates",
                            onClick = onCheckForUpdates,
                            loading = isCheckingUpdate,
                            leadingIcon = Icons.Rounded.Sync,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_check_updates_button")
                        )
                        YatraSecondaryButton(
                            text = if (hasUnseenChangelog) "What's New · v$latestChangelogVersion (New)" else "What's New & Release History",
                            onClick = onOpenChangelog,
                            leadingIcon = Icons.Outlined.NewReleases,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_changelog_button")
                        )
                    }
                }

                YatraSecondaryButton(
                    text = "Report Content Issue / ભૂલ જણાવો",
                    onClick = { showReportDialog = true },
                    leadingIcon = Icons.Rounded.Flag,
                    height = YatraLayout.buttonHeightPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_report_button")
                )

                YatraDestructiveButton(
                    text = "Sign Out",
                    onClick = onSignOut,
                    leadingIcon = Icons.AutoMirrored.Rounded.Logout,
                    softTint = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_signout_button")
                )
            }
        }
        }
    }

    if (showReportDialog) {
        var contentId by remember { mutableStateOf("") }
        var reason by remember { mutableStateOf("") }
        YatraModalDialog(
            onDismissRequest = { showReportDialog = false },
            title = "Report Content Issue",
            subtitleGu = "કોઈ પાઠ કે શબ્દમાં ભૂલ હોય તો અમને જણાવો.",
            variant = YatraModalVariant.CONFIRMATION,
            icon = Icons.Rounded.Flag,
            confirmText = "Submit",
            confirmEnabled = reason.isNotBlank(),
            onConfirm = {
                onSubmitReport("general", contentId.ifBlank { "app_feedback" }, reason.trim())
                showReportDialog = false
            },
            dismissText = "Cancel"
        ) {
            OutlinedTextField(
                value = contentId,
                onValueChange = { contentId = it },
                label = { Text("Lesson or Word (optional)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text("Describe the issue") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun PreferenceSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    switchTestTag: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (switchTestTag != null) Modifier.testTag(switchTestTag) else Modifier
        )
    }
}
