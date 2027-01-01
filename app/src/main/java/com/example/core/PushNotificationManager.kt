package com.example.core

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.AdminNotificationCampaign
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.util.Locale

private const val FCM_TAG = "PushNotifManager"
private const val FCM_PREFS = "english_yatra_fcm_prefs"

private const val KEY_PREF_RELEASES = "notif_releases"
private const val KEY_PREF_ANNOUNCEMENTS = "notif_announcements"
private const val KEY_PREF_FEATURES = "notif_features"
private const val KEY_LAST_TOKEN = "last_fcm_token"
private const val KEY_LAST_SYNCED_UID = "last_synced_uid"
private const val KEY_LAST_SYNC_MS = "last_sync_ms"
private const val KEY_LAST_SYNC_ERROR = "last_sync_error"
private const val KEY_SEEN_IDS = "seen_notification_ids"

private const val MAX_SEEN_KEYS = 50
private const val DEDUPE_WINDOW_MS = 30L * 24L * 60L * 60L * 1000L // 30 days
private const val STALE_TOKEN_EXPIRY_MS = 60L * 24L * 60L * 60L * 1000L // 60 days

object PushChannels {
    const val RELEASES = "english_yatra_releases"
    const val ANNOUNCEMENTS = "english_yatra_announcements"
    const val FEATURES = "english_yatra_features"
    const val COACH_REMINDERS = "english_yatra_coach_reminders"
    const val COACH_TIPS = "english_yatra_coach_tips"
    const val COACH_MILESTONES = "english_yatra_coach_milestones"
}

object PushTopics {
    const val RELEASES = "ey_all_releases"
    const val ANNOUNCEMENTS = "ey_announcements"
    const val FEATURES = "ey_new_features"
}

object PushExtras {
    const val TYPE = "type"
    const val TARGET = "target"
    const val TITLE = "title"
    const val BODY = "body"
    const val VERSION = "version"
    const val VERSION_CODE = "versionCode"
    const val NOTIFICATION_ID = "notificationId"
    const val FROM_NOTIFICATION = "ey_from_notification"
}

enum class PushCategory(
    val wireKey: String,
    val channelId: String,
    val topic: String,
    val defaultRoute: String
) {
    RELEASE("release", PushChannels.RELEASES, PushTopics.RELEASES, "changelog"),
    UPDATE("update", PushChannels.RELEASES, PushTopics.RELEASES, "changelog"),
    ANNOUNCEMENT("announcement", PushChannels.ANNOUNCEMENTS, PushTopics.ANNOUNCEMENTS, "learn"),
    FEATURE("feature", PushChannels.FEATURES, PushTopics.FEATURES, "changelog");

    companion object {
        fun fromWire(raw: String?): PushCategory = when (raw?.trim()?.lowercase(Locale.ROOT)) {
            "release", "app_release", "new_release" -> RELEASE
            "update", "app_update" -> UPDATE
            "announcement", "announcements", "important" -> ANNOUNCEMENT
            "feature", "new_feature", "features", "learning_feature" -> FEATURE
            else -> RELEASE
        }
    }
}

data class NotificationPreferences(
    val releases: Boolean = true,
    val announcements: Boolean = true,
    val features: Boolean = true
) {
    fun isEnabledFor(category: PushCategory): Boolean = when (category) {
        PushCategory.RELEASE, PushCategory.UPDATE -> releases
        PushCategory.ANNOUNCEMENT -> announcements
        PushCategory.FEATURE -> features
    }

    fun enabledTopics(): List<String> = buildList {
        if (releases) add(PushTopics.RELEASES)
        if (announcements) add(PushTopics.ANNOUNCEMENTS)
        if (features) add(PushTopics.FEATURES)
    }
}

data class PushDestination(
    val routeOrTab: String,
    val category: PushCategory,
    val version: String? = null,
    val dedupeKey: String? = null
)

data class PushRegistrationStatus(
    val hasToken: Boolean,
    val lastSyncedAtMs: Long,
    val lastError: String?
)

object PushNotificationManager {

    private val ALLOWED_ROUTES = setOf(
        "changelog", "settings", "home", "learn", "vocab", "tutor",
        "speaking", "stories", "clinic", "achievements", "leaderboard",
        "circles", "offline_packs", "shop", "assessments", "analytics",
        "roleplay", "photo_translator", "message_writer", "notification_history",
        "live_voice", "shadowing_lab", "micro_journal", "grammar_lab",
        "goal_tracks", "mock_interview", "duel"
    )

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(FCM_PREFS, Context.MODE_PRIVATE)

    /**
     * Ensures all FCM notification channels exist on Android 8.0+.
     * Safe to call repeatedly on app launch, token refresh, or background message delivery.
     */
    fun ensureChannels(context: Context) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(NotificationManager::class.java) ?: return
                val releases = NotificationChannel(
                    PushChannels.RELEASES,
                    "App Releases & Updates",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Alerts when a new English Yatra version or update is published."
                    enableVibration(true)
                }
                val announcements = NotificationChannel(
                    PushChannels.ANNOUNCEMENTS,
                    "Announcements & Updates",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Important community announcements and study guidance."
                }
                val features = NotificationChannel(
                    PushChannels.FEATURES,
                    "New Learning Features",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Updates about new lessons, stories, and interactive learning tools."
                }
                nm.createNotificationChannel(releases)
                nm.createNotificationChannel(announcements)
                nm.createNotificationChannel(features)
            }
        }
        runCatching { SmartNotificationScheduler.ensureCoachChannels(context) }
    }

    fun getPreferences(context: Context): NotificationPreferences {
        val sp = prefs(context)
        return NotificationPreferences(
            releases = sp.getBoolean(KEY_PREF_RELEASES, true),
            announcements = sp.getBoolean(KEY_PREF_ANNOUNCEMENTS, true),
            features = sp.getBoolean(KEY_PREF_FEATURES, true)
        )
    }

    fun savePreferencesLocally(context: Context, prefsValue: NotificationPreferences) {
        prefs(context).edit()
            .putBoolean(KEY_PREF_RELEASES, prefsValue.releases)
            .putBoolean(KEY_PREF_ANNOUNCEMENTS, prefsValue.announcements)
            .putBoolean(KEY_PREF_FEATURES, prefsValue.features)
            .apply()
    }

    fun syncPreferencesFromProfile(context: Context, profile: UserProfile): NotificationPreferences {
        val merged = NotificationPreferences(
            releases = profile.notifReleases,
            announcements = profile.notifAnnouncements,
            features = profile.notifFeatures
        )
        savePreferencesLocally(context, merged)
        return merged
    }

    fun getRegistrationStatus(context: Context): PushRegistrationStatus {
        val sp = prefs(context)
        return PushRegistrationStatus(
            hasToken = !sp.getString(KEY_LAST_TOKEN, null).isNullOrBlank(),
            lastSyncedAtMs = sp.getLong(KEY_LAST_SYNC_MS, 0L),
            lastError = sp.getString(KEY_LAST_SYNC_ERROR, null)?.takeIf { it.isNotBlank() }
        )
    }

    /**
     * Deterministic, Firestore-safe document ID derived from SHA-256 of the FCM token.
     * Avoids illegal characters (':') and keeps raw tokens out of document paths and logs.
     */
    fun tokenDocId(token: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(token.trim().toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(32)
    }

    /**
     * Resolves an untrusted notification intent/data map to an allowlisted in-app destination.
     * Never permits arbitrary URLs or restricted routes (e.g., admin).
     */
    fun resolveDestination(data: Map<String, String>): PushDestination? {
        if (data.isEmpty()) return null
        val rawTarget = data[PushExtras.TARGET]?.trim()?.lowercase(Locale.ROOT).orEmpty()
        val rawType = data[PushExtras.TYPE]?.trim()?.lowercase(Locale.ROOT)
        val version = data[PushExtras.VERSION]?.trim()?.takeIf { it.isNotBlank() }?.take(32)
        val dedupeKey = buildDedupeKey(data)

        // Ignore intents that carry no push metadata at all (e.g., standard launcher tap).
        if (rawTarget.isEmpty() && rawType.isNullOrBlank() && version == null && data[PushExtras.NOTIFICATION_ID].isNullOrBlank()) {
            return null
        }

        val category = PushCategory.fromWire(rawType ?: rawTarget)
        val mapped = when {
            rawTarget in setOf("whats_new", "whatsnew", "release", "releases", "release_notes", "update", "updates", "changelog", "new_feature", "features") -> "changelog"
            rawTarget in setOf("announcement", "announcements") -> "learn"
            rawTarget in setOf("history", "notifications", "notification_history") -> "notification_history"
            rawTarget.startsWith("lesson/") && rawTarget.substringAfter("lesson/").matches(Regex("^[a-zA-Z0-9_\\-]+$")) -> rawTarget
            rawTarget in ALLOWED_ROUTES -> rawTarget
            else -> category.defaultRoute
        }
        return PushDestination(
            routeOrTab = mapped,
            category = category,
            version = version,
            dedupeKey = dedupeKey
        )
    }

    fun extractDestinationFromIntent(intent: Intent?): PushDestination? {
        val extras = intent?.extras ?: return null
        val map = mutableMapOf<String, String>()
        listOf(
            PushExtras.TYPE,
            PushExtras.TARGET,
            PushExtras.VERSION,
            PushExtras.VERSION_CODE,
            PushExtras.NOTIFICATION_ID,
            PushExtras.FROM_NOTIFICATION
        ).forEach { key ->
            val value = extras.getString(key)
            if (!value.isNullOrBlank()) map[key] = value
        }
        return resolveDestination(map)
    }

    fun clearDestinationExtras(intent: Intent?) {
        intent ?: return
        listOf(
            PushExtras.TYPE,
            PushExtras.TARGET,
            PushExtras.TITLE,
            PushExtras.BODY,
            PushExtras.VERSION,
            PushExtras.VERSION_CODE,
            PushExtras.NOTIFICATION_ID,
            PushExtras.FROM_NOTIFICATION
        ).forEach { intent.removeExtra(it) }
    }

    fun buildDedupeKey(data: Map<String, String>, messageId: String? = null): String {
        val explicitId = data[PushExtras.NOTIFICATION_ID]?.trim()?.takeIf { it.isNotBlank() }
        if (explicitId != null) return "id:${explicitId.take(96)}"
        val version = data[PushExtras.VERSION]?.trim()?.takeIf { it.isNotBlank() }
        val type = data[PushExtras.TYPE]?.trim()?.lowercase(Locale.ROOT).orEmpty()
        if (version != null && (type.isBlank() || type == "release" || type == "update")) {
            return "release:${version.take(32)}"
        }
        if (!messageId.isNullOrBlank()) return "msg:${messageId.take(96)}"
        val title = data[PushExtras.TITLE].orEmpty().take(48)
        val body = data[PushExtras.BODY].orEmpty().take(48)
        return "content:${(title + "|" + body).hashCode()}"
    }

    /**
     * Returns true if [key] has not been displayed recently, and records it for future deduplication.
     */
    @Synchronized
    fun markNotificationDisplayedIfNew(context: Context, key: String, nowMs: Long = System.currentTimeMillis()): Boolean {
        val cleanKey = key.trim()
        if (cleanKey.isEmpty()) return true
        val sp = prefs(context)
        val raw = sp.getString(KEY_SEEN_IDS, "[]").orEmpty()
        val entries = mutableListOf<Pair<String, Long>>()
        runCatching {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val k = obj.optString("k")
                val t = obj.optLong("t", 0L)
                if (k.isNotBlank() && nowMs - t <= DEDUPE_WINDOW_MS) {
                    entries.add(k to t)
                }
            }
        }
        if (entries.any { it.first == cleanKey }) {
            return false
        }
        entries.add(cleanKey to nowMs)
        val trimmed = if (entries.size > MAX_SEEN_KEYS) entries.takeLast(MAX_SEEN_KEYS) else entries
        val out = JSONArray()
        trimmed.forEach { (k, t) ->
            out.put(JSONObject().put("k", k).put("t", t))
        }
        sp.edit().putString(KEY_SEEN_IDS, out.toString()).apply()
        return true
    }

    /**
     * Fetches the current FCM token (or uses [overrideToken]), updates topic subscriptions
     * according to [preferences], persists the device token record in Firestore for [uid],
     * and cleans up stale/expired token entries owned by the user.
     */
    suspend fun syncTokenAndTopics(
        context: Context,
        uid: String?,
        preferences: NotificationPreferences = getPreferences(context),
        overrideToken: String? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        ensureChannels(appContext)
        savePreferencesLocally(appContext, preferences)
        val sp = prefs(appContext)

        return@withContext try {
            val messaging = FirebaseMessaging.getInstance()
            val token = overrideToken?.trim()?.takeIf { it.isNotBlank() }
                ?: messaging.token.await().trim()
            if (token.isBlank()) {
                val err = IllegalStateException("FCM returned an empty device token.")
                sp.edit().putString(KEY_LAST_SYNC_ERROR, err.message).apply()
                return@withContext Result.failure(err)
            }

            // Apply topic subscriptions on device (works even when app is closed)
            applyTopicSubscriptions(messaging, preferences)

            val previousToken = sp.getString(KEY_LAST_TOKEN, null)?.takeIf { it.isNotBlank() }
            if (!uid.isNullOrBlank()) {
                val db = FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
                persistTokenToFirestore(
                    db = db,
                    uid = uid,
                    token = token,
                    previousToken = previousToken,
                    preferences = preferences
                )
                pruneExpiredTokens(db, uid)
                sp.edit()
                    .putString(KEY_LAST_TOKEN, token)
                    .putString(KEY_LAST_SYNCED_UID, uid)
                    .putLong(KEY_LAST_SYNC_MS, System.currentTimeMillis())
                    .remove(KEY_LAST_SYNC_ERROR)
                    .apply()
            } else {
                sp.edit()
                    .putString(KEY_LAST_TOKEN, token)
                    .remove(KEY_LAST_SYNC_ERROR)
                    .apply()
            }
            Result.success(token)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = e.localizedMessage ?: "Push notification registration failed."
            Log.w(FCM_TAG, "FCM sync failed: $msg", e)
            sp.edit().putString(KEY_LAST_SYNC_ERROR, msg.take(180)).apply()
            Result.failure(e)
        }
    }

    suspend fun updateTopicSubscriptionsOnly(
        context: Context,
        preferences: NotificationPreferences
    ): Result<Unit> = withContext(Dispatchers.IO) {
        savePreferencesLocally(context, preferences)
        return@withContext try {
            applyTopicSubscriptions(FirebaseMessaging.getInstance(), preferences)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(FCM_TAG, "Topic subscription update failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    private suspend fun applyTopicSubscriptions(
        messaging: FirebaseMessaging,
        preferences: NotificationPreferences
    ) {
        val pairs = listOf(
            PushTopics.RELEASES to preferences.releases,
            PushTopics.ANNOUNCEMENTS to preferences.announcements,
            PushTopics.FEATURES to preferences.features
        )
        pairs.forEach { (topic, enabled) ->
            try {
                if (enabled) messaging.subscribeToTopic(topic).await()
                else messaging.unsubscribeFromTopic(topic).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(FCM_TAG, "Failed to update topic $topic (enabled=$enabled): ${e.message}")
            }
        }
    }

    private suspend fun persistTokenToFirestore(
        db: FirebaseFirestore,
        uid: String,
        token: String,
        previousToken: String?,
        preferences: NotificationPreferences
    ) {
        val colRef = db.collection("users").document(uid).collection("fcmTokens")
        val newDocId = tokenDocId(token)
        val payload = mapOf(
            "token" to token.take(4096),
            "platform" to "android",
            "appVersion" to AppUpdateManager.installedVersionName.take(32),
            "versionCode" to AppUpdateManager.installedVersionCode.toLong(),
            "enabledTopics" to preferences.enabledTopics(),
            "locale" to Locale.getDefault().toLanguageTag().take(20),
            "deviceModel" to "${Build.MANUFACTURER} ${Build.MODEL}".trim().take(80),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        colRef.document(newDocId).set(payload).await()

        // Remove superseded token doc so refreshed tokens do not accumulate duplicates
        if (!previousToken.isNullOrBlank() && previousToken != token) {
            val oldDocId = tokenDocId(previousToken)
            if (oldDocId != newDocId) {
                runCatching { colRef.document(oldDocId).delete().await() }
            }
        }
    }

    private suspend fun pruneExpiredTokens(db: FirebaseFirestore, uid: String) {
        runCatching {
            val cutoffMs = System.currentTimeMillis() - STALE_TOKEN_EXPIRY_MS
            val snap = db.collection("users").document(uid).collection("fcmTokens")
                .limit(20)
                .get()
                .await()
            snap.documents.forEach { doc ->
                val ts = doc.get("updatedAt") as? Timestamp ?: return@forEach
                if (ts.toDate().time < cutoffMs) {
                    runCatching { doc.reference.delete().await() }
                }
            }
        }
    }

    /**
     * Removes the current device token association when the learner signs out so
     * another account on the same device won't inherit prior user-targeted messages.
     */
    suspend fun detachTokenOnSignOut(context: Context) = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val sp = prefs(appContext)
        val uid = Firebase.auth.currentUser?.uid ?: sp.getString(KEY_LAST_SYNCED_UID, null)
        val token = sp.getString(KEY_LAST_TOKEN, null)
        if (!uid.isNullOrBlank() && !token.isNullOrBlank()) {
            runCatching {
                val db = FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
                db.collection("users").document(uid)
                    .collection("fcmTokens").document(tokenDocId(token))
                    .delete()
                    .await()
            }.onFailure { err ->
                Log.w(FCM_TAG, "Could not remove FCM token on sign-out: ${err.message}")
            }
        }
        sp.edit()
            .remove(KEY_LAST_SYNCED_UID)
            .remove(KEY_LAST_SYNC_MS)
            .apply()
    }

    /**
     * Displays a native Android notification for an incoming push payload or local preview.
     * Enforces channel creation, Android 13+ notification permissions, category preferences,
     * and duplicate suppression.
     */
    fun showNotification(
        context: Context,
        title: String,
        body: String,
        data: Map<String, String>,
        messageId: String? = null,
        bypassPreferenceCheck: Boolean = false,
        bypassDedupeCheck: Boolean = false,
        recordHistory: Boolean = isCurrentUserAdmin()
    ): Boolean {
        ensureChannels(context)
        if (!ReminderManager.areNotificationsFullyEnabled(context)) {
            Log.w(FCM_TAG, "Skipping push notification: permission or system toggle disabled.")
            return false
        }

        val rawType = data[PushExtras.TYPE]?.trim()?.lowercase(Locale.ROOT)
        val destination = resolveDestination(data)
            ?: PushDestination(routeOrTab = "changelog", category = PushCategory.RELEASE)
        val category = destination.category
        val isCoachType = rawType in setOf(
            "daily_reminder", "vocab_grammar", "speaking_listening",
            "streak_milestone", "weekly_summary", "lesson_suggestion"
        )
        val coachCategory = if (isCoachType) {
            CoachNotificationCategory.fromWire(rawType)
        } else {
            when (category) {
                PushCategory.RELEASE, PushCategory.UPDATE -> CoachNotificationCategory.RELEASE
                PushCategory.ANNOUNCEMENT -> CoachNotificationCategory.ANNOUNCEMENT
                PushCategory.FEATURE -> CoachNotificationCategory.FEATURE
            }
        }
        val effectiveRoute = if (isCoachType && data[PushExtras.TARGET].isNullOrBlank()) {
            coachCategory.defaultRoute
        } else {
            destination.routeOrTab
        }
        val effectiveChannelId = if (isCoachType) coachCategory.channelId else category.channelId

        if (!bypassPreferenceCheck && !isCoachType && !getPreferences(context).isEnabledFor(category)) {
            Log.d(FCM_TAG, "Skipping push notification: user disabled ${category.wireKey}.")
            return false
        }

        val dedupeKey = buildDedupeKey(data, messageId)
        if (!bypassDedupeCheck && !markNotificationDisplayedIfNew(context, dedupeKey)) {
            Log.d(FCM_TAG, "Suppressing duplicate push notification for key=$dedupeKey")
            return false
        }

        val cleanTitle = title.trim().ifBlank { "English Yatra" }.take(120)
        val cleanBody = body.trim().ifBlank { "Open English Yatra to see what's new." }.take(600)
        val notifId = (dedupeKey.hashCode() and 0x7FFFFFFF).coerceAtLeast(1000)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(PushExtras.FROM_NOTIFICATION, "true")
            putExtra(PushExtras.TYPE, coachCategory.wireKey)
            putExtra(PushExtras.TARGET, effectiveRoute)
            destination.version?.let { putExtra(PushExtras.VERSION, it) }
            putExtra(PushExtras.NOTIFICATION_ID, dedupeKey)
        }
        val pi = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val priority = when {
            category == PushCategory.RELEASE || category == PushCategory.UPDATE -> NotificationCompat.PRIORITY_HIGH
            coachCategory == CoachNotificationCategory.STREAK_MILESTONE -> NotificationCompat.PRIORITY_HIGH
            else -> NotificationCompat.PRIORITY_DEFAULT
        }
        val actionLabel = when (effectiveRoute) {
            "changelog" -> "What's New"
            "learn" -> "Open Learn"
            else -> "Open App"
        }

        val notification = NotificationCompat.Builder(context, effectiveChannelId)
            .setSmallIcon(R.drawable.ic_stat_yatra)
            .setColor(0xFF1E3F35.toInt())
            .setContentTitle(cleanTitle)
            .setContentText(cleanBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(cleanBody))
            .setPriority(priority)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(pi)
            .addAction(0, actionLabel, pi)
            .setAutoCancel(true)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(dedupeKey, notifId, notification)
            if (recordHistory) {
                val nowMs = System.currentTimeMillis()
                SmartNotificationScheduler.recordHistoryItem(
                    context,
                    LocalNotifHistoryItem(
                        notificationId = SmartNotificationScheduler.sanitizeFirestoreDocId(dedupeKey),
                        category = coachCategory.wireKey,
                        title = cleanTitle,
                        body = cleanBody,
                        rationale = destination.version?.let { "Official release alert for v$it" } ?: "Delivered via Firebase Cloud Messaging.",
                        targetRoute = effectiveRoute,
                        status = "delivered",
                        source = "fcm_push",
                        aiModel = "",
                        dedupeKey = dedupeKey,
                        scheduledForMs = nowMs,
                        deliveredAtMs = nowMs,
                        openedAtMs = 0L,
                        createdAtMs = nowMs
                    )
                )
            }
            true
        } catch (e: SecurityException) {
            Log.w(FCM_TAG, "Notification permission denied while posting FCM alert", e)
            false
        } catch (e: Exception) {
            Log.e(FCM_TAG, "Failed to post FCM notification", e)
            false
        }
    }

    fun matchesCampaignAudience(
        campaign: AdminNotificationCampaign,
        profile: UserProfile,
        uid: String,
        nowMs: Long = System.currentTimeMillis()
    ): Boolean {
        return when (campaign.targetAudience.trim().lowercase(Locale.ROOT)) {
            "", "all" -> true
            "level_0_1" -> profile.currentLevel in 0L..1L
            "level_2_3" -> profile.currentLevel in 2L..3L
            "level_4_plus" -> profile.currentLevel >= 4L
            "level_0" -> profile.currentLevel == 0L
            "level_1" -> profile.currentLevel == 1L
            "level_2" -> profile.currentLevel == 2L
            "level_3" -> profile.currentLevel == 3L
            "level_4" -> profile.currentLevel == 4L
            "active_7d" -> DateUtils.isWithinDays(profile.lastActiveDate, 7, nowMs)
            "inactive_30d" -> profile.lastActiveDate.isBlank() || !DateUtils.isWithinDays(profile.lastActiveDate, 30, nowMs)
            "custom_uid", "custom" -> !campaign.targetUserId.isNullOrBlank() && campaign.targetUserId.trim() == uid
            else -> false
        }
    }

    /**
     * Evaluates live admin broadcast campaigns observed from Firestore and delivers unseen
     * matching notifications to this user's Android device without duplicating past deliveries.
     */
    fun deliverAdminCampaignNotifications(
        context: Context,
        campaigns: List<AdminNotificationCampaign>,
        profile: UserProfile,
        uid: String,
        isAdmin: Boolean = false,
        nowMs: Long = System.currentTimeMillis()
    ): List<AdminNotificationCampaign> {
        val windowMs = 14L * 24L * 60L * 60L * 1000L
        val eligible = campaigns
            .filter { camp ->
                camp.id.isNotBlank() &&
                    camp.status == "sent" &&
                    matchesCampaignAudience(camp, profile, uid, nowMs) &&
                    ((camp.createdAt?.toDate()?.time ?: nowMs) >= nowMs - windowMs)
            }
            .sortedBy { it.createdAt?.toDate()?.time ?: nowMs }
            .take(5)

        val delivered = mutableListOf<AdminNotificationCampaign>()
        val notificationsEnabled = ReminderManager.areNotificationsFullyEnabled(context)
        eligible.forEach { camp ->
            val keyId = "campaign_${camp.id}"
            if (notificationsEnabled) {
                val posted = showNotification(
                    context = context,
                    title = camp.title,
                    body = camp.message,
                    data = mapOf(
                        PushExtras.TYPE to camp.category,
                        PushExtras.TARGET to camp.targetRoute.ifBlank { "home" },
                        PushExtras.NOTIFICATION_ID to keyId
                    ),
                    bypassPreferenceCheck = false,
                    bypassDedupeCheck = false,
                    recordHistory = isAdmin
                )
                if (posted) delivered.add(camp)
            } else {
                // If system notification permission is off, still dedupe and surface in-app alert once
                if (markNotificationDisplayedIfNew(context, "id:$keyId", nowMs)) {
                    delivered.add(camp)
                }
            }
        }
        return delivered
    }

    /**
     * Local preview for testing the Release notification channel, styling, and What's New deep link
     * without requiring server credentials or faking remote delivery.
     */
    fun sendReleasePreviewNotification(context: Context): Boolean {
        val latest = ChangelogManager.loadReleases(context).firstOrNull()
        val version = latest?.version ?: AppUpdateManager.installedVersionName
        val title = "Preview · English Yatra v$version"
        val body = latest?.summary?.takeIf { it.isNotBlank() }
            ?: "Tap to preview how release notifications open the What's New screen."
        return showNotification(
            context = context,
            title = title,
            body = body,
            data = mapOf(
                PushExtras.TYPE to "release",
                PushExtras.TARGET to "changelog",
                PushExtras.VERSION to version,
                PushExtras.NOTIFICATION_ID to "preview_${System.currentTimeMillis()}"
            ),
            bypassPreferenceCheck = true,
            bypassDedupeCheck = true
        )
    }
}
