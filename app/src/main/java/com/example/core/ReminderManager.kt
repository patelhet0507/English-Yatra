package com.example.core

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.UserProfile
import java.util.Calendar

private const val TAG = "ReminderManager"
private const val PREFS_NAME = "english_yatra_streak_prefs"

private const val KEY_ENABLED = "streak_alerts_enabled"
private const val KEY_URGENT_ENABLED = "urgent_alerts_enabled"
private const val KEY_HOUR = "reminder_hour"
private const val KEY_MINUTE = "reminder_minute"
private const val KEY_LAST_ACTIVE_DATE = "last_active_date"
private const val KEY_STREAK_DAYS = "streak_days"
private const val KEY_STREAK_FREEZES = "streak_freezes"
private const val KEY_DISPLAY_NAME = "display_name"
private const val KEY_PREFERRED_LANG = "preferred_lang"
private const val KEY_DAILY_XP_TODAY = "daily_xp_today"
private const val KEY_DAILY_XP_DATE = "daily_xp_date"
private const val KEY_DAILY_GOAL_XP = "daily_goal_xp"

private const val CHANNEL_GENTLE = "english_yatra_streak_reminders"
private const val CHANNEL_URGENT = "english_yatra_streak_urgent"

private const val NOTIF_ID_GENTLE = 4201
private const val NOTIF_ID_EVENING = 4202
private const val NOTIF_ID_FINAL = 4203

private const val REQ_CODE_GENTLE = 4301
private const val REQ_CODE_EVENING = 4302
private const val REQ_CODE_FINAL = 4303

const val ACTION_STREAK_GENTLE = "com.example.englishyatra.ACTION_STREAK_GENTLE"
const val ACTION_STREAK_EVENING = "com.example.englishyatra.ACTION_STREAK_EVENING"
const val ACTION_STREAK_FINAL = "com.example.englishyatra.ACTION_STREAK_FINAL"

object ReminderManager {

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun ensureChannels(context: Context) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(NotificationManager::class.java) ?: return
                val gentle = NotificationChannel(
                    CHANNEL_GENTLE,
                    "Daily Practice Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Friendly daily reminders when you haven't practiced yet."
                }
                val urgent = NotificationChannel(
                    CHANNEL_URGENT,
                    "Streak About to End Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Urgent evening and last-hour alerts before your streak expires at midnight."
                    enableVibration(true)
                }
                nm.createNotificationChannel(gentle)
                nm.createNotificationChannel(urgent)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else true
    }

    fun areNotificationsFullyEnabled(context: Context): Boolean =
        hasNotificationPermission(context) &&
            NotificationManagerCompat.from(context).areNotificationsEnabled()

    fun openNotificationSettings(context: Context) {
        runCatching {
            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            } else {
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = android.net.Uri.fromParts("package", context.packageName, null)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(intent)
        }
    }

    /**
     * Persists the latest learner streak state locally so background alarms know
     * whether the user already practiced today without needing a network call.
     */
    fun syncProfileState(context: Context, profile: UserProfile) {
        val sp = prefs(context)
        val wasEnabled = sp.getBoolean(KEY_ENABLED, false)
        sp.edit()
            .putBoolean(KEY_ENABLED, profile.reminderEnabled)
            .putInt(KEY_HOUR, profile.reminderHour.toInt().coerceIn(0, 23))
            .putInt(KEY_MINUTE, profile.reminderMinute.toInt().coerceIn(0, 59))
            .putString(KEY_LAST_ACTIVE_DATE, profile.lastActiveDate)
            .putLong(KEY_STREAK_DAYS, profile.streakDays)
            .putLong(KEY_STREAK_FREEZES, profile.streakFreezes)
            .putString(KEY_DISPLAY_NAME, profile.displayName)
            .putString(KEY_PREFERRED_LANG, profile.preferredLanguage)
            .putLong(KEY_DAILY_XP_TODAY, profile.dailyXpToday)
            .putString(KEY_DAILY_XP_DATE, profile.dailyXpDate)
            .putLong(KEY_DAILY_GOAL_XP, profile.dailyGoalXp)
            .apply()

        if (profile.reminderEnabled) {
            scheduleAllStreakAlerts(
                context = context,
                gentleHour = profile.reminderHour.toInt(),
                gentleMinute = profile.reminderMinute.toInt(),
                urgentEnabled = sp.getBoolean(KEY_URGENT_ENABLED, true)
            )
        } else if (wasEnabled) {
            cancelAllStreakAlerts(context)
        }
    }

    fun isUrgentAlertsEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_URGENT_ENABLED, true)

    fun setUrgentAlertsEnabled(context: Context, enabled: Boolean) {
        val sp = prefs(context)
        sp.edit().putBoolean(KEY_URGENT_ENABLED, enabled).apply()
        if (sp.getBoolean(KEY_ENABLED, false)) {
            scheduleAllStreakAlerts(
                context = context,
                gentleHour = sp.getInt(KEY_HOUR, 19),
                gentleMinute = sp.getInt(KEY_MINUTE, 0),
                urgentEnabled = enabled
            )
        }
    }

    fun isStreakSafeToday(context: Context): Boolean {
        val sp = prefs(context)
        val today = DateUtils.todayKey()
        val lastActive = sp.getString(KEY_LAST_ACTIVE_DATE, "").orEmpty()
        val xpDate = sp.getString(KEY_DAILY_XP_DATE, "").orEmpty()
        val xpToday = if (xpDate == today) sp.getLong(KEY_DAILY_XP_TODAY, 0L) else 0L
        return lastActive == today || xpToday > 0L
    }

    fun scheduleDailyReminder(context: Context, hour: Int, minute: Int) {
        val sp = prefs(context)
        sp.edit()
            .putBoolean(KEY_ENABLED, true)
            .putInt(KEY_HOUR, hour.coerceIn(0, 23))
            .putInt(KEY_MINUTE, minute.coerceIn(0, 59))
            .apply()
        scheduleAllStreakAlerts(
            context = context,
            gentleHour = hour,
            gentleMinute = minute,
            urgentEnabled = sp.getBoolean(KEY_URGENT_ENABLED, true)
        )
    }

    fun scheduleAllStreakAlerts(
        context: Context,
        gentleHour: Int,
        gentleMinute: Int,
        urgentEnabled: Boolean = true
    ) {
        try {
            ensureChannels(context)
            scheduleAlarm(
                context = context,
                action = ACTION_STREAK_GENTLE,
                requestCode = REQ_CODE_GENTLE,
                hour = gentleHour.coerceIn(0, 23),
                minute = gentleMinute.coerceIn(0, 59)
            )
            if (urgentEnabled) {
                // Evening warning (~3 hours before midnight)
                scheduleAlarm(
                    context = context,
                    action = ACTION_STREAK_EVENING,
                    requestCode = REQ_CODE_EVENING,
                    hour = 21,
                    minute = 0
                )
                // Final countdown warning (1 hour before midnight)
                scheduleAlarm(
                    context = context,
                    action = ACTION_STREAK_FINAL,
                    requestCode = REQ_CODE_FINAL,
                    hour = 23,
                    minute = 0
                )
            } else {
                cancelAlarm(context, ACTION_STREAK_EVENING, REQ_CODE_EVENING)
                cancelAlarm(context, ACTION_STREAK_FINAL, REQ_CODE_FINAL)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to schedule streak alerts", e)
        }
    }

    fun cancelDailyReminder(context: Context) {
        prefs(context).edit().putBoolean(KEY_ENABLED, false).apply()
        cancelAllStreakAlerts(context)
    }

    fun cancelAllStreakAlerts(context: Context) {
        cancelAlarm(context, ACTION_STREAK_GENTLE, REQ_CODE_GENTLE)
        cancelAlarm(context, ACTION_STREAK_EVENING, REQ_CODE_EVENING)
        cancelAlarm(context, ACTION_STREAK_FINAL, REQ_CODE_FINAL)
    }

    fun rescheduleFromPrefs(context: Context) {
        val sp = prefs(context)
        if (!sp.getBoolean(KEY_ENABLED, false)) return
        scheduleAllStreakAlerts(
            context = context,
            gentleHour = sp.getInt(KEY_HOUR, 19),
            gentleMinute = sp.getInt(KEY_MINUTE, 0),
            urgentEnabled = sp.getBoolean(KEY_URGENT_ENABLED, true)
        )
    }

    internal fun scheduleAlarm(
        context: Context,
        action: String,
        requestCode: Int,
        hour: Int,
        minute: Int
    ) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(context, StreakReminderReceiver::class.java).apply {
            this.action = action
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis() + 5_000L) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        // Use setAndAllowWhileIdle so reminders still fire promptly under Doze without needing SCHEDULE_EXACT_ALARM
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
        } else {
            am.set(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
        }
    }

    private fun cancelAlarm(context: Context, action: String, requestCode: Int) {
        try {
            val am = context.getSystemService(AlarmManager::class.java) ?: return
            val intent = Intent(context, StreakReminderReceiver::class.java).apply {
                this.action = action
            }
            val pi = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            am.cancel(pi)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to cancel alarm $action", e)
        }
    }

    /**
     * Dismisses any pending streak-at-risk alerts as soon as the user finishes practicing today.
     */
    fun clearActiveStreakNotifications(context: Context) {
        try {
            val nm = NotificationManagerCompat.from(context)
            nm.cancel(NOTIF_ID_GENTLE)
            nm.cancel(NOTIF_ID_EVENING)
            nm.cancel(NOTIF_ID_FINAL)
        } catch (_: Exception) {
        }
    }

    fun sendPreviewNotification(context: Context): Boolean =
        dispatchStreakNotification(context, ACTION_STREAK_GENTLE, forcePreview = true)

    fun sendPreviewEveningWarning(context: Context): Boolean =
        dispatchStreakNotification(context, ACTION_STREAK_EVENING, forcePreview = true)

    fun sendPreviewFinalWarning(context: Context): Boolean =
        dispatchStreakNotification(context, ACTION_STREAK_FINAL, forcePreview = true)

    internal fun dispatchStreakNotification(
        context: Context,
        action: String,
        forcePreview: Boolean = false
    ): Boolean {
        ensureChannels(context)
        if (!areNotificationsFullyEnabled(context)) {
            Log.w(TAG, "Cannot post notification: permission or system toggle disabled.")
            return false
        }

        val sp = prefs(context)
        val streakDays = sp.getLong(KEY_STREAK_DAYS, 0L)
        val freezes = sp.getLong(KEY_STREAK_FREEZES, 0L)
        val displayName = sp.getString(KEY_DISPLAY_NAME, "").orEmpty().trim()
        val lang = sp.getString(KEY_PREFERRED_LANG, "gu") ?: "gu"
        val safeToday = isStreakSafeToday(context)

        // Never nag if the user already practiced today or is actively inside the app (unless manually previewing)
        if (!forcePreview && safeToday) {
            Log.d(TAG, "Skipping $action: user already practiced today.")
            return false
        }
        if (!forcePreview && SmartNotificationScheduler.isAppInForeground()) {
            Log.d(TAG, "Skipping $action: app is in foreground.")
            return false
        }
        if (!forcePreview && action == ACTION_STREAK_GENTLE) {
            val smartSettings = SmartNotificationScheduler.getSettings(context)
            val hourNow = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            if (SmartNotificationScheduler.isHourInQuietHours(hourNow, smartSettings.quietHoursStart, smartSettings.quietHoursEnd)) {
                Log.d(TAG, "Skipping $action: quiet hours active.")
                return false
            }
        }

        // Only send urgent evening / final-hour warnings if there is actually a streak at risk
        if (!forcePreview && (action == ACTION_STREAK_EVENING || action == ACTION_STREAK_FINAL) && streakDays <= 0L) {
            Log.d(TAG, "Skipping $action: no active streak to save.")
            return false
        }

        val displayStreak = if (forcePreview && streakDays <= 0L) 5L else streakDays
        val greeting = if (displayName.isNotBlank()) "$displayName, " else ""

        val (channelId, notifId, priority, title, body) = when (action) {
            ACTION_STREAK_FINAL -> {
                val freezeNote = if (freezes > 0L) {
                    if (lang == "gu") " (તમારી પાસે $freezes ફ્રીઝ છે, પણ 2 મિનિટમાં પાઠ પૂરો કરો!)"
                    else " (You have $freezes freeze left — finish 1 quick lesson instead!)"
                } else {
                    if (lang == "gu") " ફક્ત 1 કલાક બાકી છે!" else " Less than 1 hour left!"
                }
                NotificationPayload(
                    channelId = CHANNEL_URGENT,
                    notifId = NOTIF_ID_FINAL,
                    priority = NotificationCompat.PRIORITY_HIGH,
                    title = "🚨 Last hour! Save your $displayStreak-day streak",
                    body = if (lang == "gu") {
                        "${greeting}તમારો $displayStreak દિવસનો સ્ટ્રીક તૂટવાની તૈયારીમાં છે!$freezeNote"
                    } else {
                        "${greeting}your $displayStreak-day streak ends at midnight.$freezeNote"
                    }
                )
            }
            ACTION_STREAK_EVENING -> NotificationPayload(
                channelId = CHANNEL_URGENT,
                notifId = NOTIF_ID_EVENING,
                priority = NotificationCompat.PRIORITY_HIGH,
                title = "⏳ 3 hours left to protect your $displayStreak-day streak",
                body = if (lang == "gu") {
                    "${greeting}આજનો નાનો અભ્યાસ બાકી છે! ફક્ત 3 મિનિટમાં $displayStreak દિવસનો સ્ટ્રીક બચાવો."
                } else {
                    "${greeting}don't lose your $displayStreak-day streak — do one quick 3-minute practice now!"
                }
            )
            else -> NotificationPayload(
                channelId = CHANNEL_GENTLE,
                notifId = NOTIF_ID_GENTLE,
                priority = NotificationCompat.PRIORITY_DEFAULT,
                title = if (displayStreak > 0L) {
                    "🔥 Keep your $displayStreak-day streak going!"
                } else {
                    "🦚 Start your English Yatra today!"
                },
                body = if (lang == "gu") {
                    "${greeting}આજનો 5 મિનિટનો પાઠ પૂર્ણ કરો અને XP + Gems મેળવો."
                } else {
                    "${greeting}just 5 minutes on English Yatra keeps your Gujarati-to-English journey growing."
                }
            )
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_yatra)
            .setColor(0xFF588157.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(priority)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(pi)
            .addAction(0, if (lang == "gu") "હવે અભ્યાસ કરો" else "Practice Now", pi)
            .setAutoCancel(true)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(notifId, notification)
            val nowMs = System.currentTimeMillis()
            val histId = SmartNotificationScheduler.sanitizeFirestoreDocId("streak_${action.substringAfterLast('_').lowercase()}_${DateUtils.todayKey()}")
            SmartNotificationScheduler.recordHistoryItem(
                context,
                LocalNotifHistoryItem(
                    notificationId = histId,
                    category = CoachNotificationCategory.STREAK_MILESTONE.wireKey,
                    title = title,
                    body = body,
                    rationale = "Streak protection alert based on your active daily practice.",
                    targetRoute = "home",
                    status = "delivered",
                    source = "fallback",
                    aiModel = "",
                    dedupeKey = histId,
                    scheduledForMs = nowMs,
                    deliveredAtMs = nowMs,
                    openedAtMs = 0L,
                    createdAtMs = nowMs
                )
            )
            true
        } catch (e: SecurityException) {
            Log.w(TAG, "Notification permission denied", e)
            false
        } catch (e: Exception) {
            Log.e(TAG, "Failed to post notification", e)
            false
        }
    }

    private data class NotificationPayload(
        val channelId: String,
        val notifId: Int,
        val priority: Int,
        val title: String,
        val body: String
    )
}

class StreakReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: ACTION_STREAK_GENTLE
        if (action == Intent.ACTION_BOOT_COMPLETED) {
            ReminderManager.rescheduleFromPrefs(context)
        } else {
            ReminderManager.dispatchStreakNotification(context, action)
            // Reschedule the next day's alarm automatically since setAndAllowWhileIdle is one-shot
            ReminderManager.rescheduleFromPrefs(context)
        }
    }
}
