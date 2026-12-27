package com.example

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import androidx.test.core.app.ApplicationProvider
import com.example.core.AiNotificationEngine
import com.example.core.CoachNotificationCategory
import com.example.core.GeneratedCoachNotification
import com.example.core.PushChannels
import com.example.core.PushExtras
import com.example.core.PushNotificationManager
import com.example.core.SmartNotifSettings
import com.example.core.SmartNotificationScheduler
import com.example.data.model.AssessmentRecord
import com.example.data.model.Lesson
import com.example.data.model.SavedWord
import com.example.data.model.UserProfile
import com.example.data.model.XpTransaction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AiNotificationEngineTest {

    private lateinit var app: Application

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        app.getSharedPreferences("english_yatra_smart_notif_prefs", Application.MODE_PRIVATE)
            .edit().clear().commit()
        app.getSharedPreferences("english_yatra_fcm_prefs", Application.MODE_PRIVATE)
            .edit().clear().commit()
        SmartNotificationScheduler.setAppInForeground(false)
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val nm = app.getSystemService(NotificationManager::class.java)
        shadowOf(nm).setNotificationsEnabled(true)
        nm.cancelAll()
    }

    private fun timeAtHour(hour: Int, minute: Int = 30): Long = Calendar.getInstance().apply {
        set(2026, Calendar.NOVEMBER, 15, hour, minute, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    @Test
    fun quietHours_handlesOvernightSameDayAndDisabledWindows() {
        // Overnight 22 -> 07
        assertTrue(SmartNotificationScheduler.isHourInQuietHours(22, 22, 7))
        assertTrue(SmartNotificationScheduler.isHourInQuietHours(2, 22, 7))
        assertTrue(SmartNotificationScheduler.isHourInQuietHours(6, 22, 7))
        assertFalse(SmartNotificationScheduler.isHourInQuietHours(7, 22, 7))
        assertFalse(SmartNotificationScheduler.isHourInQuietHours(19, 22, 7))

        // Same-day 13 -> 15
        assertTrue(SmartNotificationScheduler.isHourInQuietHours(13, 13, 15))
        assertTrue(SmartNotificationScheduler.isHourInQuietHours(14, 13, 15))
        assertFalse(SmartNotificationScheduler.isHourInQuietHours(15, 13, 15))
        assertFalse(SmartNotificationScheduler.isHourInQuietHours(12, 13, 15))

        // Disabled when start == end
        assertFalse(SmartNotificationScheduler.isHourInQuietHours(22, 22, 22))

        val settings = SmartNotifSettings(quietHoursStart = 22, quietHoursEnd = 7)
        assertEquals(7, SmartNotificationScheduler.adjustOutsideQuietHours(23, settings))
        assertEquals(18, SmartNotificationScheduler.adjustOutsideQuietHours(18, settings))

        val scheduledMs = SmartNotificationScheduler.nextDeliveryTimeMs(timeAtHour(23, 0), 23, settings)
        val cal = Calendar.getInstance().apply { timeInMillis = scheduledMs }
        assertFalse(SmartNotificationScheduler.isHourInQuietHours(cal.get(Calendar.HOUR_OF_DAY), 22, 7))
        assertEquals(7, cal.get(Calendar.HOUR_OF_DAY))
    }

    @Test
    fun activityHistogram_learnsPeakStudyHourOutsideQuietHours() {
        val settings = SmartNotifSettings(quietHoursStart = 22, quietHoursEnd = 7, preferredStudyHour = 19)
        // Before 3 sessions, keep fallback
        SmartNotificationScheduler.recordStudyActivityHour(app, 20)
        SmartNotificationScheduler.recordStudyActivityHour(app, 20)
        assertFalse(SmartNotificationScheduler.hasLearnedHabit(app))
        assertEquals(19, SmartNotificationScheduler.learnedPreferredStudyHour(app, 19, settings))

        // Quiet hour activity shouldn't win over valid non-quiet hour
        SmartNotificationScheduler.recordStudyActivityHour(app, 23)
        SmartNotificationScheduler.recordStudyActivityHour(app, 23)
        SmartNotificationScheduler.recordStudyActivityHour(app, 23)
        SmartNotificationScheduler.recordStudyActivityHour(app, 8)
        SmartNotificationScheduler.recordStudyActivityHour(app, 8)
        SmartNotificationScheduler.recordStudyActivityHour(app, 8)

        assertTrue(SmartNotificationScheduler.hasLearnedHabit(app))
        assertEquals(8, SmartNotificationScheduler.learnedPreferredStudyHour(app, 19, settings))
    }

    @Test
    fun canSendCoachNotification_enforcesForegroundQuietCapCooldownAndDedupe() {
        val settings = SmartNotifSettings(
            dailyReminders = true,
            vocabGrammar = false,
            maxPerDay = 2,
            quietHoursStart = 22,
            quietHoursEnd = 7
        )
        val daytime = timeAtHour(18, 0)
        val quietTime = timeAtHour(23, 0)

        // Category off
        assertNotNull(
            SmartNotificationScheduler.canSendCoachNotification(
                app, CoachNotificationCategory.VOCAB_GRAMMAR, "k1", settings, nowMs = daytime, todayKey = "2026-11-15"
            )
        )

        // Foreground suppressed
        SmartNotificationScheduler.setAppInForeground(true)
        assertNotNull(
            SmartNotificationScheduler.canSendCoachNotification(
                app, CoachNotificationCategory.DAILY_REMINDER, "k1", settings, nowMs = daytime, todayKey = "2026-11-15"
            )
        )
        SmartNotificationScheduler.setAppInForeground(false)

        // Quiet hours suppressed
        assertNotNull(
            SmartNotificationScheduler.canSendCoachNotification(
                app, CoachNotificationCategory.DAILY_REMINDER, "k1", settings, nowMs = quietTime, todayKey = "2026-11-15"
            )
        )

        // Allowed outside quiet hours when backgrounded
        assertNull(
            SmartNotificationScheduler.canSendCoachNotification(
                app, CoachNotificationCategory.DAILY_REMINDER, "k1", settings, nowMs = daytime, todayKey = "2026-11-15"
            )
        )

        // Deliver first notification -> updates daily cap, cooldown, dedupe & history
        val item1 = GeneratedCoachNotification(
            id = "coach_1",
            category = CoachNotificationCategory.DAILY_REMINDER,
            title = "Five calm minutes?",
            body = "Your next lesson is ready.",
            rationale = "Matches your usual hour.",
            targetRoute = "home",
            source = "ai_coach",
            aiModel = "gemini-3.5-flash-lite",
            dedupeKey = "coach_daily_2026-11-15",
            generatedAtMs = daytime
        )
        val nowHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val unrestrictedSettings = SmartNotifSettings(
            dailyReminders = true,
            maxPerDay = 1,
            quietHoursStart = nowHour + 1,
            quietHoursEnd = nowHour + 2
        )
        assertTrue(SmartNotificationScheduler.deliverCoachNotification(app, item1, unrestrictedSettings))
        val history = SmartNotificationScheduler.getHistory(app)
        assertEquals(1, history.size)
        assertEquals("delivered", history.first().status)

        // Daily cap (1/1) blocks a second coach notification
        val blockedCap = SmartNotificationScheduler.canSendCoachNotification(
            app, CoachNotificationCategory.DAILY_REMINDER, "coach_other", unrestrictedSettings,
            bypassCooldownCheck = true
        )
        assertNotNull(blockedCap)
        assertTrue(blockedCap!!.contains("Daily cap"))

        // Duplicate blocks even with higher daily cap
        val higherCap = unrestrictedSettings.copy(maxPerDay = 4)
        val blockedDup = SmartNotificationScheduler.canSendCoachNotification(
            app, CoachNotificationCategory.DAILY_REMINDER, "coach_daily_2026-11-15", higherCap,
            bypassCooldownCheck = true
        )
        assertNotNull(blockedDup)
        assertTrue(blockedDup!!.contains("Duplicate"))

        // Cooldown blocks a distinct key sent immediately after
        val blockedCooldown = SmartNotificationScheduler.canSendCoachNotification(
            app, CoachNotificationCategory.DAILY_REMINDER, "coach_brand_new", higherCap,
            bypassCooldownCheck = false
        )
        assertNotNull(blockedCooldown)
        assertTrue(blockedCooldown!!.contains("Cooldown"))
    }

    @Test
    fun buildLearnerSnapshot_omitsPiiAndUsesVerifiedWeakAreasAndDueWords() {
        val profile = UserProfile(
            displayName = "Het Patel",
            email = "het@example.com",
            preferredLanguage = "gu",
            currentLevel = 2L,
            lessonsCompleted = 12L,
            wordsLearned = 45L,
            streakDays = 7L,
            learningGoal = "Interview confidence"
        )
        val assessments = listOf(
            AssessmentRecord(id = "a1", weakAreas = listOf("Prepositions", "Articles")),
            AssessmentRecord(id = "a2", weakAreas = listOf("Prepositions"))
        )
        val words = listOf(
            SavedWord(word = "confident", masteryLevel = 1L),
            SavedWord(word = "schedule", masteryLevel = 2L),
            SavedWord(word = "fluent", masteryLevel = 5L)
        )
        val tx = listOf(
            XpTransaction(id = "t1", source = "speaking", amount = 25L, dateKey = com.example.core.DateUtils.todayKey()),
            XpTransaction(id = "t2", source = "lesson", amount = 40L, dateKey = com.example.core.DateUtils.todayKey())
        )
        val nextLesson = Lesson(
            id = "l2_03",
            levelIndex = 2,
            chapterTitle = "Workplace English",
            chapterTitleGu = "કાર્યસ્થળ અંગ્રેજી",
            title = "Introducing Yourself",
            titleGu = "તમારો પરિચય",
            conceptGu = "ઇન્ટરવ્યૂમાં સ્પષ્ટ પરિચય આપો.",
            ruleGu = "Use simple present tense for roles.",
            xpReward = 25,
            examples = emptyList(),
            questions = emptyList(),
            orderInLevel = 3
        )

        val snap = AiNotificationEngine.buildLearnerSnapshot(
            profile = profile,
            lessonProgress = emptyList(),
            savedWords = words,
            xpTransactions = tx,
            assessments = assessments,
            nextLesson = nextLesson,
            learnedPreferredHour = 19,
            recentTitles = listOf("Old title")
        )

        assertEquals("Het", snap.firstName)
        assertEquals(listOf("Prepositions", "Articles"), snap.weakAreas)
        assertEquals(2, snap.dueWordsCount)
        assertEquals(listOf("confident", "schedule"), snap.sampleDueWords)
        assertEquals(65L, snap.last7DaysXp)
        assertEquals(2, snap.last7DaysSessions)
        assertTrue(snap.hasRecentSpeaking)
        assertFalse(snap.hasRecentStory)
        assertEquals("l2_03", snap.nextLessonId)

        val prompt = AiNotificationEngine.buildBatchPrompt(snap, listOf(CoachNotificationCategory.LESSON_SUGGESTION))
        assertFalse(prompt.contains("het@example.com"))
        assertFalse(prompt.contains("Het Patel"))
        assertTrue(prompt.contains("Prepositions"))
        assertTrue(prompt.contains("Interview confidence"))
    }

    @Test
    fun parseAndValidateBatch_sanitizesPiiFiltersSpamAndDeduplicates() {
        val snap = AiNotificationEngine.buildLearnerSnapshot(
            profile = UserProfile(displayName = "Asha", currentLevel = 1L, learningGoal = "Travel English"),
            lessonProgress = emptyList(),
            savedWords = emptyList(),
            xpTransactions = emptyList(),
            assessments = emptyList(),
            nextLesson = Lesson(
                id = "l1_02",
                levelIndex = 1,
                chapterTitle = "Travel",
                chapterTitleGu = "મુસાફરી",
                title = "At the Airport",
                titleGu = "એરપોર્ટ પર",
                conceptGu = "દિશા અને મદદ પૂછવી.",
                ruleGu = "Use polite modal verbs like could.",
                xpReward = 20,
                examples = emptyList(),
                questions = emptyList(),
                orderInLevel = 2
            ),
            learnedPreferredHour = 18,
            recentTitles = listOf("Already sent today")
        )
        val rawJson = """
            {
              "notifications": [
                {
                  "category": "lesson_suggestion",
                  "title": "Airport practice awaits",
                  "body": "Email het@secret.org for nothing — try At the Airport to build Travel English skills.",
                  "rationale": "Matches your Travel English goal.",
                  "targetRoute": "admin"
                },
                {
                  "category": "daily_reminder",
                  "title": "HURRY! Last chance!",
                  "body": "Buy now and act now!",
                  "rationale": "spam",
                  "targetRoute": "home"
                },
                {
                  "category": "daily_reminder",
                  "title": "Already sent today",
                  "body": "Duplicate recent title should be skipped.",
                  "rationale": "dup",
                  "targetRoute": "home"
                },
                {
                  "category": "vocab_grammar",
                  "title": "Disabled category item",
                  "body": "Should be ignored because vocab is disabled.",
                  "rationale": "off",
                  "targetRoute": "vocab"
                },
                {
                  "category": "speaking_listening",
                  "title": "Airport practice awaits",
                  "body": "Duplicate title within the same batch.",
                  "rationale": "dup in batch",
                  "targetRoute": "speaking"
                }
              ]
            }
        """.trimIndent()

        val parsed = AiNotificationEngine.parseAndValidateBatch(
            rawJson = rawJson,
            snapshot = snap,
            enabledCategories = listOf(
                CoachNotificationCategory.LESSON_SUGGESTION,
                CoachNotificationCategory.DAILY_REMINDER,
                CoachNotificationCategory.SPEAKING_LISTENING
            ),
            dayKey = "2026-11-15"
        )

        assertEquals(1, parsed.size)
        val item = parsed.first()
        assertEquals("ai_coach", item.source)
        assertEquals("lesson/l1_02", item.targetRoute) // Never admin, pinned to nextLessonId
        assertFalse(item.body.contains("het@secret.org"))
    }

    @Test
    fun fallbackAndMilestoneHelpers_stayHonestAndGrounded() {
        val snap = AiNotificationEngine.buildLearnerSnapshot(
            profile = UserProfile(displayName = "Ravi", currentLevel = 0L, streakDays = 0L),
            lessonProgress = emptyList(),
            savedWords = emptyList(), // zero due words
            xpTransactions = emptyList(),
            assessments = emptyList(),
            nextLesson = null,
            learnedPreferredHour = 19,
            recentTitles = emptyList()
        )
        val fb = AiNotificationEngine.buildFallbackBatch(
            snap,
            listOf(CoachNotificationCategory.VOCAB_GRAMMAR, CoachNotificationCategory.DAILY_REMINDER),
            dayKey = "2026-11-15"
        )
        assertTrue(fb.all { it.source == "fallback" })
        // Should NOT invent due words when dueWordsCount == 0
        assertFalse(fb.any { it.category == CoachNotificationCategory.VOCAB_GRAMMAR })
        assertTrue(fb.any { it.category == CoachNotificationCategory.DAILY_REMINDER })

        val settings = SmartNotifSettings(streaksMilestones = true)
        assertNull(AiNotificationEngine.buildMilestoneCelebrationIfEligible(4, 3, settings))
        val streakMilestone = AiNotificationEngine.buildMilestoneCelebrationIfEligible(7, 8, settings)
        assertNotNull(streakMilestone)
        assertTrue(streakMilestone!!.title.contains("7-day"))
        val lessonMilestone = AiNotificationEngine.buildMilestoneCelebrationIfEligible(2, 10, settings)
        assertNotNull(lessonMilestone)
        assertTrue(lessonMilestone!!.title.contains("10 lessons"))
    }

    @Test
    fun historyLifecycle_andNewDeepLinks_workSafely() {
        val nm = app.getSystemService(NotificationManager::class.java)
        val item = GeneratedCoachNotification(
            id = "ai_lesson_1",
            category = CoachNotificationCategory.LESSON_SUGGESTION,
            title = "Next step: Greetings",
            body = "Short 5-minute lesson ready.",
            rationale = "Matches your L0 goal.",
            targetRoute = "lesson/l0_01",
            source = "ai_coach",
            aiModel = "gemini-3.5-flash-lite",
            dedupeKey = "coach_lesson_1"
        )
        assertTrue(SmartNotificationScheduler.deliverCoachNotification(app, item, forcePreview = true))
        val posted = shadowOf(nm).allNotifications.first()
        assertEquals(PushChannels.COACH_TIPS, posted.channelId)
        assertEquals("lesson/l0_01", shadowOf(posted.contentIntent).savedIntent.getStringExtra(PushExtras.TARGET))

        SmartNotificationScheduler.markHistoryOpened(app, "ai_lesson_1", nowMs = 99_999L)
        val updated = SmartNotificationScheduler.getHistory(app).first()
        assertEquals("opened", updated.status)
        assertEquals(99_999L, updated.openedAtMs)

        SmartNotificationScheduler.clearHistory(app)
        assertTrue(SmartNotificationScheduler.getHistory(app).isEmpty())

        val histDest = PushNotificationManager.resolveDestination(
            mapOf(PushExtras.TARGET to "notification_history", PushExtras.TYPE to "announcement")
        )
        assertEquals("notification_history", histDest?.routeOrTab)

        val lessonDest = PushNotificationManager.resolveDestination(
            mapOf(PushExtras.TARGET to "lesson/l0_01", PushExtras.NOTIFICATION_ID to "ai_lesson_1")
        )
        assertEquals("lesson/l0_01", lessonDest?.routeOrTab)
        assertEquals("id:ai_lesson_1", lessonDest?.dedupeKey)

        // Malicious lesson route is rejected
        val badLesson = PushNotificationManager.resolveDestination(
            mapOf(PushExtras.TARGET to "lesson/../../admin", PushExtras.TYPE to "release")
        )
        assertEquals("changelog", badLesson?.routeOrTab)
    }
}
