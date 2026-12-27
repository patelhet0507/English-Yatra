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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.core.ReminderManager
import com.example.data.model.AppUpdateConfig
import com.example.data.model.UserProfile
import com.example.ui.components.GujaratiText
import com.example.ui.components.UserAvatar
import com.example.ui.components.YatraCard
import com.example.ui.components.YatraTopBar
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.FredokaDisplay

private val AVATAR_EMOJIS = listOf("🦚", "🦁", "🦉", "🌟", "🎓", "🚀", "📚", "🌼", "🐘", "🔥")
private val DAILY_TARGETS = listOf(5, 10, 15, 20)

@Composable
fun SettingsScreen(
    profile: UserProfile?,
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
    updateConfig: AppUpdateConfig? = null,
    isCheckingUpdate: Boolean = false,
    onCheckForUpdates: () -> Unit = {},
    onOpenUpdateDialog: () -> Unit = {},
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
    val streakSafeToday = remember(profile?.lastActiveDate, profile?.dailyXpToday, profile?.dailyXpDate) {
        ReminderManager.isStreakSafeToday(context)
    }
    var showReportDialog by remember { mutableStateOf(false) }
    var pendingPreviewType by remember { mutableStateOf<String?>(null) }

    fun firePreview(type: String) {
        val ok = when (type) {
            "evening" -> ReminderManager.sendPreviewEveningWarning(context)
            "final" -> ReminderManager.sendPreviewFinalWarning(context)
            else -> ReminderManager.sendPreviewNotification(context)
        }
        val msg = if (ok) {
            "Notification sent! Pull down your notification bar."
        } else {
            "Notifications are blocked in Android Settings."
        }
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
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

    fun requestOrSendPreview(type: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !ReminderManager.hasNotificationPermission(context)) {
            pendingPreviewType = type
            notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else if (!ReminderManager.areNotificationsFullyEnabled(context)) {
            Toast.makeText(context, "Enable notifications for English Yatra in Android Settings.", Toast.LENGTH_SHORT).show()
            ReminderManager.openNotificationSettings(context)
        } else {
            firePreview(type)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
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
                    .widthIn(max = 680.dp)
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
                        val saveInteraction = remember { MutableInteractionSource() }
                        Button(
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
                            interactionSource = saveInteraction,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .tactilePressScale(saveInteraction)
                                .testTag("settings_save_button")
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Save Profile", fontWeight = FontWeight.Bold)
                        }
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
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        OutlinedButton(
                            onClick = { tts.openTtsVoiceSettings(context) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (tts.gujaratiVoiceAvailable) "Gujarati Voice Active • Voice Settings"
                                else "Install Natural Gujarati Voice (gu-IN)",
                                maxLines = 1
                            )
                        }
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
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                            OutlinedButton(
                                onClick = { ReminderManager.openNotificationSettings(context) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("open_notification_settings_button")
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Enable in Android Settings")
                            }
                        }

                        Text("Test Streak Notifications", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { requestOrSendPreview("gentle") },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("test_gentle_alert_button")
                            ) {
                                Text("Daily", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { requestOrSendPreview("evening") },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("test_evening_alert_button")
                            ) {
                                Text("9 PM", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { requestOrSendPreview("final") },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("test_final_alert_button")
                            ) {
                                Text("11 PM", maxLines = 1)
                            }
                        }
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
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (hasUpdate) MaterialTheme.colorScheme.secondaryContainer
                                else MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = if (hasUpdate) "Update Ready" else "Up to Date",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (hasUpdate) MaterialTheme.colorScheme.onSecondaryContainer
                                    else MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = "Installed: v${AppUpdateManager.installedVersionName} (Build ${AppUpdateManager.installedVersionCode}) • $checkedLabel\nAuto-updates from GitHub: patelhet0507/English-Yatra",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (hasUpdate && updateConfig != null) {
                            val openUpdateInteraction = remember { MutableInteractionSource() }
                            Button(
                                onClick = onOpenUpdateDialog,
                                interactionSource = openUpdateInteraction,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .tactilePressScale(openUpdateInteraction)
                                    .testTag("settings_open_update_button")
                            ) {
                                Icon(Icons.Rounded.RocketLaunch, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("View Update v${updateConfig.latestVersionName}", fontWeight = FontWeight.Bold)
                            }
                        }
                        OutlinedButton(
                            onClick = onCheckForUpdates,
                            enabled = !isCheckingUpdate,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_check_updates_button")
                        ) {
                            if (isCheckingUpdate) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                                Text("Checking...")
                            } else {
                                Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Check for Updates")
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = { showReportDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("settings_report_button")
                ) {
                    Icon(Icons.Rounded.Flag, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Report Content Issue / ભૂલ જણાવો")
                }

                val signoutInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = onSignOut,
                    interactionSource = signoutInteraction,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .tactilePressScale(signoutInteraction)
                        .testTag("settings_signout_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showReportDialog) {
        var contentId by remember { mutableStateOf("") }
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("Report Content Issue") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GujaratiText("કોઈ પાઠ કે શબ્દમાં ભૂલ હોય તો અમને જણાવો.", fontSize = 13.sp)
                    OutlinedTextField(
                        value = contentId,
                        onValueChange = { contentId = it },
                        label = { Text("Lesson or Word (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Describe the issue") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitReport("general", contentId.ifBlank { "app_feedback" }, reason.trim())
                        showReportDialog = false
                    },
                    enabled = reason.isNotBlank()
                ) {
                    Text("Submit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun PreferenceSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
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
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
