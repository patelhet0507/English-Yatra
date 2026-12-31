package com.example.core

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.concurrent.atomic.AtomicBoolean

private const val SCHED_TAG = "SmartNotifScheduler"
private const val SMART_PREFS = "english_yatra_smart_notif_prefs"

private const val KEY_SETTINGS_JSON = "smart_settings_json"
private const val KEY_HISTOGRAM_JSON = "study_hour_histogram"
private const val KEY_SESSION_COUNT = "study_session_count"
private const val KEY_QUEUE_JSON = "ai_notification_queue"
private const val KEY_CACHE_FINGERPRINT = "ai_cache_fingerprint"
private const val KEY_CACHE_TIMESTAMP_MS = "ai_cache_timestamp_ms"
private const val KEY_HISTORY_JSON = "notif_history_json"
private const val KEY_SENT_TODAY_DATE = "sent_today_date"
private const val KEY_SENT_TODAY_COUNT = "sent_today_count"
private const val KEY_LAST_SENT_MS = "last_coach_sent_ms"
private const val KEY_SEEN_KEYS_JSON = "coach_seen_dedupe_keys"

private const val MAX_HISTORY_ITEMS = 80
private const val MAX_SEEN_COACH_KEYS = 80
private const val DEDUPE_COACH_WINDOW_MS = 36L * 60L * 60L * 1000L // 36 hours
private const val MIN_GAP_BETWEEN_COACH_MS = 3L * 60L * 60L * 1000L // 3 hours
const val AI_CACHE_TTL_MS = 18L * 60L * 60L * 1000L // 18 hours

const val ACTION_SMART_COACH_ALERT = "com.example.englishyatra.ACTION_SMART_COACH_ALERT"
private const val REQ_CODE_SMART_COACH = 4501

/**
 * Intelligent scheduling, quiet-hours enforcement, frequency capping, learned study-time
 * tracking, duplicate suppression, and persistent delivery history for English Yatra.
 */
object SmartNotificationScheduler {

    private val appInForeground = AtomicBoolean(false)

    fun setAppInForeground(inForeground: Boolean) {
        appInForeground.set(inForeground)
    }

    fun isAppInForeground(): Boolean = appInForeground.get()

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(SMART_PREFS, Context.MODE_PRIVATE)

    fun ensureCoachChannels(context: Context) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(NotificationManager::class.java) ?: return
                val reminders = NotificationChannel(
                    PushChannels.COACH_REMINDERS,
                    "Personalized Daily Coach",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Smart daily reminders timed to your study habit."
                }
                val tips = NotificationChannel(
                    PushChannels.COACH_TIPS,
                    "AI Coach Tips & Summaries",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Personalized vocabulary, grammar, speaking, lesson picks, and weekly summaries."
                }
                val milestones = NotificationChannel(
                    PushChannels.COACH_MILESTONES,
                    "Streaks & Milestones",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Celebrations for real milestones and timely streak protection alerts."
                    enableVibration(true)
                }
                nm.createNotificationChannel(reminders)
                nm.createNotificationChannel(tips)
                nm.createNotificationChannel(milestones)
            }
        }
    }

    // -------------------------------------------------------------------------
    // Preferences
    // -------------------------------------------------------------------------

    fun saveSettings(context: Context, settings: SmartNotifSettings) {
        val obj = JSONObject()
            .put("dailyReminders", settings.dailyReminders)
            .put("vocabGrammar", settings.vocabGrammar)
            .put("speakingListening", settings.speakingListening)
            .put("streaksMilestones", settings.streaksMilestones)
            .put("weeklySummary", settings.weeklySummary)
            .put("lessonSuggestions", settings.lessonSuggestions)
            .put("features", settings.features)
            .put("releases", settings.releases)
            .put("announcements", settings.announcements)
            .put("maxPerDay", settings.maxPerDay.coerceIn(1, 4))
            .put("quietHoursStart", settings.quietHoursStart.coerceIn(0, 23))
            .put("quietHoursEnd", settings.quietHoursEnd.coerceIn(0, 23))
            .put("preferredStudyHour", settings.preferredStudyHour.coerceIn(0, 23))
        prefs(context).edit().putString(KEY_SETTINGS_JSON, obj.toString()).apply()
        PushNotificationManager.savePreferencesLocally(context, settings.toPushPreferences())
    }

    fun getSettings(context: Context): SmartNotifSettings {
        val raw = prefs(context).getString(KEY_SETTINGS_JSON, null) ?: return SmartNotifSettings()
        return runCatching {
            val o = JSONObject(raw)
            SmartNotifSettings(
                dailyReminders = o.optBoolean("dailyReminders", true),
                vocabGrammar = o.optBoolean("vocabGrammar", true),
                speakingListening = o.optBoolean("speakingListening", true),
                streaksMilestones = o.optBoolean("streaksMilestones", true),
                weeklySummary = o.optBoolean("weeklySummary", true),
                lessonSuggestions = o.optBoolean("lessonSuggestions", true),
                features = o.optBoolean("features", true),
                releases = o.optBoolean("releases", true),
                announcements = o.optBoolean("announcements", true),
                maxPerDay = o.optInt("maxPerDay", 2).coerceIn(1, 4),
                quietHoursStart = o.optInt("quietHoursStart", 22).coerceIn(0, 23),
                quietHoursEnd = o.optInt("quietHoursEnd", 7).coerceIn(0, 23),
                preferredStudyHour = o.optInt("preferredStudyHour", 19).coerceIn(0, 23)
            )
        }.getOrDefault(SmartNotifSettings())
    }

    // -------------------------------------------------------------------------
    // Activity Pattern Learning (Preferred Study Hour)
    // -------------------------------------------------------------------------

    fun recordStudyActivityHour(context: Context, hour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        val h = hour.coerceIn(0, 23)
        val sp = prefs(context)
        val counts = loadHistogram(sp)
        // Mild decay keeps learned habit responsive when a learner changes schedule.
        val total = counts.sum()
        if (total >= 40) {
            for (i in counts.indices) counts[i] = (counts[i] * 0.85).toInt()
        }
        counts[h] = counts[h] + 1
        val sessions = sp.getInt(KEY_SESSION_COUNT, 0) + 1
        sp.edit()
            .putString(KEY_HISTOGRAM_JSON, JSONArray(counts.toList()).toString())
            .putInt(KEY_SESSION_COUNT, sessions)
            .apply()
    }

    fun hasLearnedHabit(context: Context): Boolean =
        prefs(context).getInt(KEY_SESSION_COUNT, 0) >= 3

    fun learnedPreferredStudyHour(context: Context, fallbackHour: Int, settings: SmartNotifSettings = getSettings(context)): Int {
        val sp = prefs(context)
        if (sp.getInt(KEY_SESSION_COUNT, 0) < 3) {
            return adjustOutsideQuietHours(fallbackHour, settings)
        }
        val counts = loadHistogram(sp)
        var bestHour = fallbackHour.coerceIn(0, 23)
        var bestScore = -1
        for (h in 0..23) {
            if (isHourInQuietHours(h, settings.quietHoursStart, settings.quietHoursEnd)) continue
            if (counts[h] > bestScore) {
                bestScore = counts[h]
                bestHour = h
            }
        }
        return if (bestScore > 0) bestHour else adjustOutsideQuietHours(fallbackHour, settings)
    }

    private fun loadHistogram(sp: android.content.SharedPreferences): IntArray {
        val counts = IntArray(24)
        val raw = sp.getString(KEY_HISTOGRAM_JSON, null) ?: return counts
        runCatching {
            val arr = JSONArray(raw)
            for (i in 0 until minOf(24, arr.length())) {
                counts[i] = arr.optInt(i, 0).coerceAtLeast(0)
            }
        }
        return counts
    }

    // -------------------------------------------------------------------------
    // Quiet Hours & Scheduling Math
    // -------------------------------------------------------------------------

    fun isHourInQuietHours(hour: Int, startHour: Int, endHour: Int): Boolean {
        val h = ((hour % 24) + 24) % 24
        val start = ((startHour % 24) + 24) % 24
        val end = ((endHour % 24) + 24) % 24
        if (start == end) return false
        return if (start < end) {
            h in start until end
        } else {
            // Overnight window, e.g., 22 -> 07 covers 22, 23, 0, 1, 2, 3, 4, 5, 6
            h >= start || h < end
        }
    }

    fun adjustOutsideQuietHours(hour: Int, settings: SmartNotifSettings): Int {
        val h = ((hour % 24) + 24) % 24
        return if (isHourInQuietHours(h, settings.quietHoursStart, settings.quietHoursEnd)) {
            settings.quietHoursEnd.coerceIn(0, 23)
        } else {
            h
        }
    }

    fun nextDeliveryTimeMs(
        nowMs: Long,
        preferredHour: Int,
        settings: SmartNotifSettings,
        preferredMinute: Int = 15
    ): Long {
        val safeHour = adjustOutsideQuietHours(preferredHour, settings)
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMs
            set(Calendar.HOUR_OF_DAY, safeHour)
            set(Calendar.MINUTE, preferredMinute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMs + 60_000L) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        var guard = 0
        while (isHourInQuietHours(cal.get(Calendar.HOUR_OF_DAY), settings.quietHoursStart, settings.quietHoursEnd) && guard < 25) {
            cal.add(Calendar.HOUR_OF_DAY, 1)
            guard++
        }
        return cal.timeInMillis
    }

    // -------------------------------------------------------------------------
    // Frequency Capping & Duplicate Suppression
    // -------------------------------------------------------------------------

    fun canSendCoachNotification(
        context: Context,
        category: CoachNotificationCategory,
        dedupeKey: String,
        settings: SmartNotifSettings = getSettings(context),
        nowMs: Long = System.currentTimeMillis(),
        todayKey: String = DateUtils.todayKey(),
        bypassForegroundCheck: Boolean = false,
        bypassCooldownCheck: Boolean = false
    ): String? {
        if (!ReminderManager.areNotificationsFullyEnabled(context)) {
            return "Android notification permission is disabled."
        }
        if (!settings.isCategoryEnabled(category)) {
            return "Category ${category.wireKey} is turned off in Settings."
        }
        if (!bypassForegroundCheck && isAppInForeground()) {
            return "Suppressed while learner is actively using the app."
        }
        val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
        val hourNow = cal.get(Calendar.HOUR_OF_DAY)
        if (isHourInQuietHours(hourNow, settings.quietHoursStart, settings.quietHoursEnd)) {
            return "Suppressed during quiet hours (${formatHour(settings.quietHoursStart)}–${formatHour(settings.quietHoursEnd)})."
        }
        val sp = prefs(context)
        val sentDate = sp.getString(KEY_SENT_TODAY_DATE, "").orEmpty()
        val sentCount = if (sentDate == todayKey) sp.getInt(KEY_SENT_TODAY_COUNT, 0) else 0
        if (sentCount >= settings.maxPerDay) {
            return "Daily cap reached (${sentCount}/${settings.maxPerDay})."
        }
        if (!bypassCooldownCheck) {
            val lastSent = sp.getLong(KEY_LAST_SENT_MS, 0L)
            if (lastSent > 0L && nowMs - lastSent < MIN_GAP_BETWEEN_COACH_MS) {
                return "Cooldown active to avoid back-to-back alerts."
            }
        }
        if (isDuplicateKey(sp, dedupeKey, nowMs)) {
            return "Duplicate alert suppressed."
        }
        return null
    }

    private fun isDuplicateKey(sp: android.content.SharedPreferences, key: String, nowMs: Long): Boolean {
        val clean = key.trim()
        if (clean.isEmpty()) return false
        val raw = sp.getString(KEY_SEEN_KEYS_JSON, "[]").orEmpty()
        return runCatching {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                if (obj.optString("k") == clean && nowMs - obj.optLong("t", 0L) <= DEDUPE_COACH_WINDOW_MS) {
                    return@runCatching true
                }
            }
            false
        }.getOrDefault(false)
    }

    private fun markDeliveredCounters(context: Context, dedupeKey: String, nowMs: Long, todayKey: String) {
        val sp = prefs(context)
        val sentDate = sp.getString(KEY_SENT_TODAY_DATE, "").orEmpty()
        val nextCount = if (sentDate == todayKey) sp.getInt(KEY_SENT_TODAY_COUNT, 0) + 1 else 1

        val entries = mutableListOf<Pair<String, Long>>()
        runCatching {
            val arr = JSONArray(sp.getString(KEY_SEEN_KEYS_JSON, "[]").orEmpty())
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val k = o.optString("k")
                val t = o.optLong("t", 0L)
                if (k.isNotBlank() && nowMs - t <= DEDUPE_COACH_WINDOW_MS) entries.add(k to t)
            }
        }
        if (dedupeKey.isNotBlank() && entries.none { it.first == dedupeKey }) {
            entries.add(dedupeKey to nowMs)
        }
        val trimmed = entries.takeLast(MAX_SEEN_COACH_KEYS)
        val out = JSONArray()
        trimmed.forEach { (k, t) -> out.put(JSONObject().put("k", k).put("t", t)) }

        sp.edit()
            .putString(KEY_SENT_TODAY_DATE, todayKey)
            .putInt(KEY_SENT_TODAY_COUNT, nextCount)
            .putLong(KEY_LAST_SENT_MS, nowMs)
            .putString(KEY_SEEN_KEYS_JSON, out.toString())
            .apply()
    }

    // -------------------------------------------------------------------------
    // Cached AI Batch Queue
    // -------------------------------------------------------------------------

    fun saveCachedQueue(
        context: Context,
        items: List<GeneratedCoachNotification>,
        fingerprint: String,
        nowMs: Long = System.currentTimeMillis()
    ) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject()
                    .put("id", item.id)
                    .put("category", item.category.wireKey)
                    .put("title", item.title)
                    .put("body", item.body)
                    .put("rationale", item.rationale)
                    .put("targetRoute", item.targetRoute)
                    .put("source", item.source)
                    .put("aiModel", item.aiModel)
                    .put("dedupeKey", item.dedupeKey)
                    .put("generatedAtMs", item.generatedAtMs)
            )
        }
        prefs(context).edit()
            .putString(KEY_QUEUE_JSON, arr.toString())
            .putString(KEY_CACHE_FINGERPRINT, fingerprint)
            .putLong(KEY_CACHE_TIMESTAMP_MS, nowMs)
            .apply()
    }

    fun getCachedQueue(context: Context): List<GeneratedCoachNotification> {
        val raw = prefs(context).getString(KEY_QUEUE_JSON, "[]").orEmpty()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val o = arr.optJSONObject(idx) ?: return@mapNotNull null
                GeneratedCoachNotification(
                    id = o.optString("id"),
                    category = CoachNotificationCategory.fromWire(o.optString("category")),
                    title = o.optString("title"),
                    body = o.optString("body"),
                    rationale = o.optString("rationale"),
                    targetRoute = o.optString("targetRoute", "home"),
                    source = o.optString("source", "ai_coach"),
                    aiModel = o.optString("aiModel"),
                    dedupeKey = o.optString("dedupeKey"),
                    generatedAtMs = o.optLong("generatedAtMs", 0L)
                )
            }
        }.getOrDefault(emptyList())
    }

    fun isCacheFresh(context: Context, fingerprint: String, nowMs: Long = System.currentTimeMillis()): Boolean {
        val sp = prefs(context)
        val cachedFp = sp.getString(KEY_CACHE_FINGERPRINT, "").orEmpty()
        val cachedMs = sp.getLong(KEY_CACHE_TIMESTAMP_MS, 0L)
        if (cachedFp != fingerprint) return false
        if (nowMs - cachedMs > AI_CACHE_TTL_MS) return false
        return getCachedQueue(context).isNotEmpty()
    }

    fun recentTitles(context: Context, limit: Int = 8): List<String> =
        getHistory(context).take(limit).map { it.title }.filter { it.isNotBlank() }

    // -------------------------------------------------------------------------
    // Persistent Notification History (Local + Best-Effort Firestore Sync)
    // -------------------------------------------------------------------------

    @Synchronized
    fun recordHistoryItem(context: Context, item: LocalNotifHistoryItem, syncCloud: Boolean = true) {
        val current = getHistory(context).toMutableList()
        val existingIdx = current.indexOfFirst { it.notificationId == item.notificationId }
        if (existingIdx >= 0) {
            current[existingIdx] = item
        } else {
            current.add(0, item)
        }
        saveHistoryList(context, current.sortedByDescending { it.createdAtMs }.take(MAX_HISTORY_ITEMS))
        if (syncCloud) syncHistoryItemToFirestore(context, item)
    }

    @Synchronized
    fun markHistoryOpened(context: Context, notificationId: String, nowMs: Long = System.currentTimeMillis()) {
        val current = getHistory(context).toMutableList()
        val idx = current.indexOfFirst { it.notificationId == notificationId }
        if (idx < 0) return
        val updated = current[idx].copy(status = "opened", openedAtMs = nowMs)
        current[idx] = updated
        saveHistoryList(context, current)
        syncHistoryStatusToFirestore(context, notificationId, "opened", updated.deliveredAtMs, nowMs)
    }

    @Synchronized
    fun markAllHistoryRead(context: Context, nowMs: Long = System.currentTimeMillis()) {
        val current = getHistory(context).map { item ->
            if (item.status == "delivered") item.copy(status = "opened", openedAtMs = nowMs) else item
        }
        saveHistoryList(context, current)
        current.filter { it.openedAtMs == nowMs }.forEach {
            syncHistoryStatusToFirestore(context, it.notificationId, "opened", it.deliveredAtMs, nowMs)
        }
    }

    @Synchronized
    fun clearHistory(context: Context) {
        prefs(context).edit().remove(KEY_HISTORY_JSON).apply()
    }

    fun getHistory(context: Context): List<LocalNotifHistoryItem> {
        val raw = prefs(context).getString(KEY_HISTORY_JSON, "[]").orEmpty()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val o = arr.optJSONObject(idx) ?: return@mapNotNull null
                val id = o.optString("notificationId")
                if (id.isBlank()) return@mapNotNull null
                LocalNotifHistoryItem(
                    notificationId = id,
                    category = o.optString("category", "daily_reminder"),
                    title = o.optString("title"),
                    body = o.optString("body"),
                    rationale = o.optString("rationale"),
                    targetRoute = o.optString("targetRoute", "home"),
                    status = o.optString("status", "delivered"),
                    source = o.optString("source", "ai_coach"),
                    aiModel = o.optString("aiModel"),
                    dedupeKey = o.optString("dedupeKey"),
                    scheduledForMs = o.optLong("scheduledForMs", 0L),
                    deliveredAtMs = o.optLong("deliveredAtMs", 0L),
                    openedAtMs = o.optLong("openedAtMs", 0L),
                    createdAtMs = o.optLong("createdAtMs", 0L)
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun saveHistoryList(context: Context, list: List<LocalNotifHistoryItem>) {
        val arr = JSONArray()
        list.take(MAX_HISTORY_ITEMS).forEach { item ->
            arr.put(
                JSONObject()
                    .put("notificationId", item.notificationId)
                    .put("category", item.category)
                    .put("title", item.title)
                    .put("body", item.body)
                    .put("rationale", item.rationale)
                    .put("targetRoute", item.targetRoute)
                    .put("status", item.status)
                    .put("source", item.source)
                    .put("aiModel", item.aiModel)
                    .put("dedupeKey", item.dedupeKey)
                    .put("scheduledForMs", item.scheduledForMs)
                    .put("deliveredAtMs", item.deliveredAtMs)
                    .put("openedAtMs", item.openedAtMs)
                    .put("createdAtMs", item.createdAtMs)
            )
        }
        prefs(context).edit().putString(KEY_HISTORY_JSON, arr.toString()).apply()
    }

    private fun syncHistoryItemToFirestore(context: Context, item: LocalNotifHistoryItem) {
        if (!isCurrentUserAdmin()) return
        val uid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull() ?: return
        val safeId = sanitizeFirestoreDocId(item.notificationId)
        val appContext = context.applicationContext
        runCatching {
            val db = FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
            val payload = mapOf(
                "notificationId" to safeId,
                "category" to CoachNotificationCategory.fromWire(item.category).wireKey,
                "title" to item.title.take(120).ifBlank { "English Yatra" },
                "body" to item.body.take(600).ifBlank { "Continue your English practice today." },
                "rationale" to item.rationale.take(240),
                "targetRoute" to item.targetRoute.take(80).ifBlank { "home" },
                "status" to item.status.take(20),
                "source" to item.source.take(20),
                "aiModel" to item.aiModel.take(64),
                "dedupeKey" to item.dedupeKey.take(120),
                "scheduledForMs" to item.scheduledForMs.coerceAtLeast(0L),
                "deliveredAtMs" to item.deliveredAtMs.coerceAtLeast(0L),
                "openedAtMs" to item.openedAtMs.coerceAtLeast(0L),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid)
                .collection("notificationHistory").document(safeId)
                .set(payload)
        }
    }

    private fun syncHistoryStatusToFirestore(
        context: Context,
        notificationId: String,
        status: String,
        deliveredAtMs: Long,
        openedAtMs: Long
    ) {
        if (!isCurrentUserAdmin()) return
        val uid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull() ?: return
        val safeId = sanitizeFirestoreDocId(notificationId)
        val appContext = context.applicationContext
        runCatching {
            val db = FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
            db.collection("users").document(uid)
                .collection("notificationHistory").document(safeId)
                .update(
                    mapOf(
                        "status" to status,
                        "deliveredAtMs" to deliveredAtMs.coerceAtLeast(0L),
                        "openedAtMs" to openedAtMs.coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
        }
    }

    fun sanitizeFirestoreDocId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(96)
        return cleaned.ifBlank { "notif_${System.currentTimeMillis()}" }
    }

    // -------------------------------------------------------------------------
    // Alarm Scheduling & Delivery (works when app is backgrounded or terminated)
    // -------------------------------------------------------------------------

    fun scheduleNextSmartCoachAlert(context: Context, settings: SmartNotifSettings = getSettings(context)) {
        try {
            ensureCoachChannels(context)
            val am = context.getSystemService(AlarmManager::class.java) ?: return
            val pi = coachAlarmPendingIntent(context)
            if (settings.enabledCoachCategories().isEmpty()) {
                am.cancel(pi)
                return
            }
            val optimalHour = learnedPreferredStudyHour(context, settings.preferredStudyHour, settings)
            val triggerAt = nextDeliveryTimeMs(System.currentTimeMillis(), optimalHour, settings, preferredMinute = 15)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            } else {
                am.set(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            }
            Log.d(SCHED_TAG, "Scheduled smart AI coach notification for $triggerAt (hour=$optimalHour)")
        } catch (e: Exception) {
            Log.e(SCHED_TAG, "Failed to schedule smart coach alert", e)
        }
    }

    fun cancelSmartCoachAlerts(context: Context) {
        runCatching {
            val am = context.getSystemService(AlarmManager::class.java) ?: return
            am.cancel(coachAlarmPendingIntent(context))
        }
    }

    private fun coachAlarmPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, SmartNotificationReceiver::class.java).apply {
            action = ACTION_SMART_COACH_ALERT
        }
        return PendingIntent.getBroadcast(
            context,
            REQ_CODE_SMART_COACH,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun deliverNextQueuedCoachNotification(
        context: Context,
        forcePreview: Boolean = false,
        preferredCategory: CoachNotificationCategory? = null
    ): Boolean {
        val settings = getSettings(context)
        val queue = getCachedQueue(context)
        val candidate = when {
            preferredCategory != null -> queue.firstOrNull { it.category == preferredCategory }
                ?: queue.firstOrNull()
            else -> queue.firstOrNull { item ->
                settings.isCategoryEnabled(item.category) &&
                    !isDuplicateKey(prefs(context), item.dedupeKey, System.currentTimeMillis())
            }
        } ?: return false

        return deliverCoachNotification(
            context = context,
            item = candidate,
            settings = settings,
            forcePreview = forcePreview
        )
    }

    fun deliverCoachNotification(
        context: Context,
        item: GeneratedCoachNotification,
        settings: SmartNotifSettings = getSettings(context),
        forcePreview: Boolean = false
    ): Boolean {
        ensureCoachChannels(context)
        val nowMs = System.currentTimeMillis()
        val today = DateUtils.todayKey()

        if (!forcePreview) {
            val blockReason = canSendCoachNotification(
                context = context,
                category = item.category,
                dedupeKey = item.dedupeKey,
                settings = settings,
                nowMs = nowMs,
                todayKey = today
            )
            if (blockReason != null) {
                Log.d(SCHED_TAG, "Suppressed ${item.id}: $blockReason")
                recordHistoryItem(
                    context,
                    LocalNotifHistoryItem(
                        notificationId = sanitizeFirestoreDocId(item.id),
                        category = item.category.wireKey,
                        title = item.title,
                        body = item.body,
                        rationale = blockReason,
                        targetRoute = item.targetRoute,
                        status = "suppressed",
                        source = item.source,
                        aiModel = item.aiModel,
                        dedupeKey = item.dedupeKey,
                        scheduledForMs = nowMs,
                        deliveredAtMs = 0L,
                        openedAtMs = 0L,
                        createdAtMs = nowMs
                    )
                )
                return false
            }
        } else if (!ReminderManager.areNotificationsFullyEnabled(context)) {
            return false
        }

        val safeId = sanitizeFirestoreDocId(item.id)
        val notifId = (safeId.hashCode() and 0x7FFFFFFF).coerceAtLeast(5000)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(PushExtras.FROM_NOTIFICATION, "true")
            putExtra(PushExtras.TYPE, item.category.wireKey)
            putExtra(PushExtras.TARGET, item.targetRoute)
            putExtra(PushExtras.NOTIFICATION_ID, safeId)
        }
        val pi = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val priority = if (item.category == CoachNotificationCategory.STREAK_MILESTONE) {
            NotificationCompat.PRIORITY_HIGH
        } else {
            NotificationCompat.PRIORITY_DEFAULT
        }
        val notification = NotificationCompat.Builder(context, item.category.channelId)
            .setSmallIcon(R.drawable.ic_stat_yatra)
            .setColor(0xFF1E3F35.toInt())
            .setContentTitle(item.title)
            .setContentText(item.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(item.body))
            .setPriority(priority)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(safeId, notifId, notification)
            if (!forcePreview) markDeliveredCounters(context, item.dedupeKey, nowMs, today)
            recordHistoryItem(
                context,
                LocalNotifHistoryItem(
                    notificationId = safeId,
                    category = item.category.wireKey,
                    title = item.title,
                    body = item.body,
                    rationale = item.rationale,
                    targetRoute = item.targetRoute,
                    status = "delivered",
                    source = item.source,
                    aiModel = item.aiModel,
                    dedupeKey = item.dedupeKey,
                    scheduledForMs = item.generatedAtMs,
                    deliveredAtMs = nowMs,
                    openedAtMs = 0L,
                    createdAtMs = nowMs
                )
            )
            true
        } catch (e: SecurityException) {
            Log.w(SCHED_TAG, "Notification permission denied while posting coach alert", e)
            recordHistoryItem(
                context,
                LocalNotifHistoryItem(
                    notificationId = safeId,
                    category = item.category.wireKey,
                    title = item.title,
                    body = item.body,
                    rationale = "Permission denied by Android system.",
                    targetRoute = item.targetRoute,
                    status = "failed",
                    source = item.source,
                    aiModel = item.aiModel,
                    dedupeKey = item.dedupeKey,
                    scheduledForMs = item.generatedAtMs,
                    deliveredAtMs = 0L,
                    openedAtMs = 0L,
                    createdAtMs = nowMs
                )
            )
            false
        } catch (e: Exception) {
            Log.e(SCHED_TAG, "Failed to post smart coach notification", e)
            false
        }
    }

    fun formatHour(hour: Int): String {
        val h = ((hour % 24) + 24) % 24
        return when {
            h == 0 -> "12 AM"
            h < 12 -> "$h AM"
            h == 12 -> "12 PM"
            else -> "${h - 12} PM"
        }
    }
}

class SmartNotificationReceiver : BroadcastReceiver() {
    private val receiverScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent?) {
        if (!isCurrentUserAdmin()) {
            SmartNotificationScheduler.cancelSmartCoachAlerts(context)
            return
        }
        val action = intent?.action ?: ACTION_SMART_COACH_ALERT
        if (action == Intent.ACTION_BOOT_COMPLETED) {
            SmartNotificationScheduler.scheduleNextSmartCoachAlert(context)
            return
        }
        val pendingResult = goAsync()
        receiverScope.launch {
            try {
                // Skip daily coach prompt if the user already practiced today and we have a daily reminder.
                val delivered = SmartNotificationScheduler.deliverNextQueuedCoachNotification(context)
                Log.d(SCHED_TAG, "SmartNotificationReceiver finished (delivered=$delivered)")
                SmartNotificationScheduler.scheduleNextSmartCoachAlert(context)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
