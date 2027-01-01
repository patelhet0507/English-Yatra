package com.example.core

import com.example.data.model.UserProfile

/**
 * Unified notification category taxonomy shared between the Gemini AI coach,
 * smart scheduler, FCM push receiver, Firestore history, and Settings UI.
 */
enum class CoachNotificationCategory(
    val wireKey: String,
    val label: String,
    val labelGu: String,
    val channelId: String,
    val defaultRoute: String
) {
    DAILY_REMINDER(
        wireKey = "daily_reminder",
        label = "Daily Reminder",
        labelGu = "દૈનિક અભ્યાસ",
        channelId = PushChannels.COACH_REMINDERS,
        defaultRoute = "home"
    ),
    VOCAB_GRAMMAR(
        wireKey = "vocab_grammar",
        label = "Vocab & Grammar",
        labelGu = "શબ્દભંડોળ અને વ્યાકરણ",
        channelId = PushChannels.COACH_TIPS,
        defaultRoute = "vocab"
    ),
    SPEAKING_LISTENING(
        wireKey = "speaking_listening",
        label = "Speaking & Listening",
        labelGu = "બોલવાનો અને સાંભળવાનો અભ્યાસ",
        channelId = PushChannels.COACH_TIPS,
        defaultRoute = "speaking"
    ),
    STREAK_MILESTONE(
        wireKey = "streak_milestone",
        label = "Streaks & Milestones",
        labelGu = "સ્ટ્રીક અને સિદ્ધિઓ",
        channelId = PushChannels.COACH_MILESTONES,
        defaultRoute = "achievements"
    ),
    WEEKLY_SUMMARY(
        wireKey = "weekly_summary",
        label = "Weekly Summary",
        labelGu = "સાપ્તાહિક સારાંશ",
        channelId = PushChannels.COACH_TIPS,
        defaultRoute = "analytics"
    ),
    LESSON_SUGGESTION(
        wireKey = "lesson_suggestion",
        label = "Lesson Pick",
        labelGu = "તમારા માટે ખાસ પાઠ",
        channelId = PushChannels.COACH_TIPS,
        defaultRoute = "learn"
    ),
    FEATURE(
        wireKey = "feature",
        label = "New Feature",
        labelGu = "નવી સુવિધા",
        channelId = PushChannels.FEATURES,
        defaultRoute = "changelog"
    ),
    RELEASE(
        wireKey = "release",
        label = "App Release",
        labelGu = "નવું અપડેટ",
        channelId = PushChannels.RELEASES,
        defaultRoute = "changelog"
    ),
    ANNOUNCEMENT(
        wireKey = "announcement",
        label = "Announcement",
        labelGu = "મહત્વપૂર્ણ જાહેરાત",
        channelId = PushChannels.ANNOUNCEMENTS,
        defaultRoute = "learn"
    );

    companion object {
        fun fromWire(raw: String?): CoachNotificationCategory {
            val clean = raw?.trim()?.lowercase().orEmpty()
            return entries.firstOrNull { it.wireKey == clean } ?: when (clean) {
                "update", "app_update", "new_release" -> RELEASE
                "new_feature", "features", "learning_feature" -> FEATURE
                "announcements", "important" -> ANNOUNCEMENT
                "streak", "milestone" -> STREAK_MILESTONE
                "vocab", "grammar", "clinic" -> VOCAB_GRAMMAR
                "speaking", "listening", "story" -> SPEAKING_LISTENING
                "weekly", "summary" -> WEEKLY_SUMMARY
                "lesson", "lessons", "challenge" -> LESSON_SUGGESTION
                else -> DAILY_REMINDER
            }
        }
    }
}

/**
 * Extended notification preferences controlling all categories, daily cap, quiet hours,
 * and optimal learned study time.
 */
data class SmartNotifSettings(
    val dailyReminders: Boolean = true,
    val vocabGrammar: Boolean = true,
    val speakingListening: Boolean = true,
    val streaksMilestones: Boolean = true,
    val weeklySummary: Boolean = true,
    val lessonSuggestions: Boolean = true,
    val features: Boolean = true,
    val releases: Boolean = true,
    val announcements: Boolean = true,
    val maxPerDay: Int = 2,
    val quietHoursStart: Int = 22,
    val quietHoursEnd: Int = 7,
    val preferredStudyHour: Int = 19
) {
    fun isCategoryEnabled(category: CoachNotificationCategory): Boolean = when (category) {
        CoachNotificationCategory.DAILY_REMINDER -> dailyReminders
        CoachNotificationCategory.VOCAB_GRAMMAR -> vocabGrammar
        CoachNotificationCategory.SPEAKING_LISTENING -> speakingListening
        CoachNotificationCategory.STREAK_MILESTONE -> streaksMilestones
        CoachNotificationCategory.WEEKLY_SUMMARY -> weeklySummary
        CoachNotificationCategory.LESSON_SUGGESTION -> lessonSuggestions
        CoachNotificationCategory.FEATURE -> features
        CoachNotificationCategory.RELEASE -> releases
        CoachNotificationCategory.ANNOUNCEMENT -> announcements
    }

    fun enabledCoachCategories(): List<CoachNotificationCategory> = listOf(
        CoachNotificationCategory.DAILY_REMINDER,
        CoachNotificationCategory.VOCAB_GRAMMAR,
        CoachNotificationCategory.SPEAKING_LISTENING,
        CoachNotificationCategory.STREAK_MILESTONE,
        CoachNotificationCategory.WEEKLY_SUMMARY,
        CoachNotificationCategory.LESSON_SUGGESTION
    ).filter { isCategoryEnabled(it) }

    fun toPushPreferences(): NotificationPreferences = NotificationPreferences(
        releases = releases,
        announcements = announcements,
        features = features
    )

    companion object {
        fun fromProfile(profile: UserProfile): SmartNotifSettings = SmartNotifSettings(
            dailyReminders = profile.notifDailyReminders,
            vocabGrammar = profile.notifVocabGrammar,
            speakingListening = profile.notifSpeakingListening,
            streaksMilestones = profile.notifStreaksMilestones,
            weeklySummary = profile.notifWeeklySummary,
            lessonSuggestions = profile.notifLessonSuggestions,
            features = profile.notifFeatures,
            releases = profile.notifReleases,
            announcements = profile.notifAnnouncements,
            maxPerDay = profile.notifMaxPerDay.toInt().coerceIn(1, 4),
            quietHoursStart = profile.quietHoursStart.toInt().coerceIn(0, 23),
            quietHoursEnd = profile.quietHoursEnd.toInt().coerceIn(0, 23),
            preferredStudyHour = profile.preferredStudyHour.toInt().coerceIn(0, 23)
        )
    }
}

/**
 * Strictly verified, privacy-minimal learner context sent to Gemini for notification personalization.
 * Never includes email, full name, phone, UID, or unverified/estimated achievements.
 */
data class LearnerSnapshot(
    val firstName: String = "",
    val preferredLanguage: String = "gu",
    val currentLevel: Int = 0,
    val lessonsCompleted: Long = 0L,
    val wordsLearned: Long = 0L,
    val streakDays: Long = 0L,
    val longestStreak: Long = 0L,
    val streakFreezes: Long = 0L,
    val dailyXpToday: Long = 0L,
    val dailyGoalXp: Long = 50L,
    val practicedToday: Boolean = false,
    val learningGoal: String = "Speak English confidently",
    val nextLessonId: String? = null,
    val nextLessonTitle: String? = null,
    val nextLessonChapter: String? = null,
    val weakAreas: List<String> = emptyList(),
    val dueWordsCount: Int = 0,
    val sampleDueWords: List<String> = emptyList(),
    val last7DaysXp: Long = 0L,
    val last7DaysSessions: Int = 0,
    val hasRecentSpeaking: Boolean = false,
    val hasRecentStory: Boolean = false,
    val hasRecentClinic: Boolean = false,
    val learnedPreferredHour: Int = 19,
    val recentTitles: List<String> = emptyList()
) {
    /**
     * Compact hash representing the meaningful learning state so we avoid regenerating
     * the AI notification batch unless progress, goals, weak areas, or date meaningfully changed.
     */
    fun cacheFingerprint(dayKey: String): String {
        val raw = buildString {
            append(dayKey).append('|')
            append(preferredLanguage).append('|')
            append(currentLevel).append('|')
            append(lessonsCompleted).append('|')
            append(wordsLearned).append('|')
            append(streakDays).append('|')
            append(practicedToday).append('|')
            append(nextLessonId.orEmpty()).append('|')
            append(dueWordsCount).append('|')
            append(weakAreas.take(3).joinToString(",")).append('|')
            append(last7DaysXp).append('|')
            append(last7DaysSessions)
        }
        return raw.hashCode().toUInt().toString(16)
    }
}

/**
 * A single generated personalized notification ready to cache, schedule, display, or store in history.
 */
data class GeneratedCoachNotification(
    val id: String,
    val category: CoachNotificationCategory,
    val title: String,
    val body: String,
    val rationale: String,
    val targetRoute: String,
    val source: String, // "ai_coach" | "fallback" | "fcm_push"
    val aiModel: String,
    val dedupeKey: String,
    val generatedAtMs: Long = System.currentTimeMillis()
)

/**
 * Local representation of a notification history item (mirrors Firestore NotificationHistoryEntry).
 */
data class LocalNotifHistoryItem(
    val notificationId: String,
    val category: String,
    val title: String,
    val body: String,
    val rationale: String,
    val targetRoute: String,
    val status: String, // "scheduled" | "delivered" | "opened" | "suppressed" | "failed"
    val source: String, // "ai_coach" | "fcm_push" | "fallback"
    val aiModel: String,
    val dedupeKey: String,
    val scheduledForMs: Long,
    val deliveredAtMs: Long,
    val openedAtMs: Long,
    val createdAtMs: Long
)

data class AiBatchResult(
    val notifications: List<GeneratedCoachNotification>,
    val usedAi: Boolean,
    val modelName: String,
    val errorMessage: String? = null,
    val errorDetails: String? = null,
    val fromCache: Boolean = false
)
