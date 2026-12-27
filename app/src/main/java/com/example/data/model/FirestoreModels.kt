package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val avatarEmoji: String = "🦚",
    val preferredLanguage: String = "gu",
    val ageGroup: String? = null,
    val proficiencyLevel: Long = 0L,
    val learningGoal: String = "Speak English confidently",
    val dailyTargetMinutes: Long = 10L,
    val onboardingCompleted: Boolean = false,
    val placementTestCompleted: Boolean = false,
    val xp: Long = 0L,
    val currentLevel: Long = 0L,
    val streakDays: Long = 0L,
    val longestStreak: Long = 0L,
    val streakFreezes: Long = 1L,
    val hearts: Long = 5L,
    val lastActiveDate: String = "",
    val lessonsCompleted: Long = 0L,
    val wordsLearned: Long = 0L,
    val dailyXpToday: Long = 0L,
    val dailyXpDate: String = "",
    val darkTheme: Boolean = false,
    val soundEffects: Boolean = true,
    val gujaratiHints: Boolean = true,
    val subscriptionTier: String = "free",
    val gems: Long = 50L,
    val unlockedFrames: List<String> = listOf("classic"),
    val equippedFrame: String = "classic",
    val fontScale: String = "normal",
    val reminderEnabled: Boolean = true,
    val reminderHour: Long = 19L,
    val reminderMinute: Long = 0L,
    val studyCircleCode: String? = null,
    val lastSeenChangelogVersion: String? = null,
    val notifReleases: Boolean = true,
    val notifAnnouncements: Boolean = true,
    val notifFeatures: Boolean = true,
    val notifDailyReminders: Boolean = true,
    val notifVocabGrammar: Boolean = true,
    val notifSpeakingListening: Boolean = true,
    val notifStreaksMilestones: Boolean = true,
    val notifWeeklySummary: Boolean = true,
    val notifLessonSuggestions: Boolean = true,
    val notifMaxPerDay: Long = 2L,
    val quietHoursStart: Long = 22L,
    val quietHoursEnd: Long = 7L,
    val preferredStudyHour: Long = 19L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val dailyGoalXp: Long
        get() = when (dailyTargetMinutes) {
            5L -> 30L
            10L -> 50L
            15L -> 80L
            20L -> 120L
            else -> 50L
        }
}

@Keep
@IgnoreExtraProperties
data class LessonProgress(
    @DocumentId val id: String = "",
    val lessonId: String = "",
    val levelIndex: Long = 0L,
    val score: Long = 0L,
    val xpAwarded: Long = 0L,
    val attempts: Long = 1L,
    val perfect: Boolean = false,
    val completed: Boolean = false,
    @ServerTimestamp val completedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedWord(
    @DocumentId val id: String = "",
    val wordId: String = "",
    val word: String = "",
    val gujarati: String = "",
    val pronunciation: String = "",
    val favourite: Boolean = false,
    val masteryLevel: Long = 0L,
    val reviewCount: Long = 0L,
    val nextReviewAtMs: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class XpTransaction(
    @DocumentId val id: String = "",
    val amount: Long = 0L,
    val source: String = "",
    val description: String = "",
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UnlockedAchievement(
    @DocumentId val id: String = "",
    val achievementId: String = "",
    val title: String = "",
    val gujaratiTitle: String = "",
    val xpBonus: Long = 0L,
    @ServerTimestamp val unlockedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AssessmentRecord(
    @DocumentId val id: String = "",
    val assessmentType: String = "",
    val levelIndex: Long = 0L,
    val score: Long = 0L,
    val passed: Boolean = false,
    val correctCount: Long = 0L,
    val totalCount: Long = 1L,
    val weakAreas: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val avatarEmoji: String = "🦚",
    val xp: Long = 0L,
    val weeklyXp: Long = 0L,
    val monthlyXp: Long = 0L,
    val streakDays: Long = 0L,
    val currentLevel: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CurriculumOverride(
    @DocumentId val id: String = "",
    val kind: String = "announcement",
    val title: String = "",
    val gujaratiTitle: String = "",
    val levelIndex: Long = 0L,
    val body: String = "",
    val gujaratiBody: String = "",
    val active: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ContentReport(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val contentType: String = "",
    val contentId: String = "",
    val reason: String = "",
    val status: String = "open",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyCircle(
    @DocumentId val id: String = "",
    val code: String = "",
    val name: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyCircleMember(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val avatarEmoji: String = "🦚",
    val weeklyXp: Long = 0L,
    val streakDays: Long = 0L,
    val cheers: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppUpdateConfig(
    @DocumentId val id: String = "",
    val latestVersionCode: Long = 1L,
    val latestVersionName: String = "1.0",
    val title: String = "Update Available",
    val titleGu: String = "નવું અપડેટ ઉપલબ્ધ છે",
    val releaseNotesEn: String = "",
    val releaseNotesGu: String = "",
    val downloadUrl: String = "",
    val forceUpdate: Boolean = false,
    val contentRevision: Long = 0L,
    val publishedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GeneratedLevelRecord(
    @DocumentId val id: String = "",
    val levelIndex: Long = 6L,
    val code: String = "L6",
    val title: String = "",
    val titleGu: String = "",
    val subtitle: String = "",
    val subtitleGu: String = "",
    val gujaratiSupportPercent: Long = 20L,
    val colorHex: Long = 0xFF588157L,
    val payloadJson: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationHistoryEntry(
    @DocumentId val id: String = "",
    val notificationId: String = "",
    val category: String = "daily_reminder",
    val title: String = "",
    val body: String = "",
    val rationale: String = "",
    val targetRoute: String = "home",
    val status: String = "scheduled",
    val source: String = "ai_coach",
    val aiModel: String = "",
    val dedupeKey: String = "",
    val scheduledForMs: Long = 0L,
    val deliveredAtMs: Long = 0L,
    val openedAtMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminNotificationCampaign(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val imageUrl: String? = null,
    val category: String = "announcement",
    val targetAudience: String = "all",
    val targetUserId: String? = null,
    val targetRoute: String = "changelog",
    val status: String = "sent",
    val senderEmail: String = "",
    val sentCount: Long = 0L,
    val failedCount: Long = 0L,
    @ServerTimestamp val scheduledFor: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)



