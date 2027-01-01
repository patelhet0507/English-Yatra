package com.example.core

import android.content.Context
import android.util.Log
import com.example.data.model.AssessmentRecord
import com.example.data.model.Lesson
import com.example.data.model.LessonProgress
import com.example.data.model.SavedWord
import com.example.data.model.UserProfile
import com.example.data.model.XpTransaction
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val AI_NOTIF_TAG = "AiNotifEngine"
private const val COACH_MODEL_NAME = "gemini-3.5-flash-lite"
private const val COACH_TIMEOUT_MS = 28_000L

/**
 * Generates genuinely personalized, short, human-sounding coaching notifications in batches
 * using Firebase AI Logic (`gemini-3.5-flash-lite` with `ThinkingLevel.MINIMAL`).
 *
 * Cost & safety guarantees:
 * - Single batched structured JSON call creates 4–5 distinct notifications at once.
 * - Cached for 18h keyed to a verified learner progress fingerprint.
 * - Grounds every message strictly in verified user data (no invented stats/achievements).
 * - Never includes email, UID, or sensitive account details.
 * - Uses honest fallback copy (marked source="fallback") only if AI is unavailable.
 */
object AiNotificationEngine {

    private val BANNED_SPAM_PHRASES = listOf(
        "hurry", "last chance", "buy now", "click here", "don't miss out!", "act now",
        "100% guaranteed", "limited time offer"
    )

    private val ALLOWED_ROUTES = setOf(
        "home", "learn", "vocab", "tutor", "speaking", "stories", "clinic",
        "achievements", "leaderboard", "circles", "assessments", "analytics",
        "roleplay", "changelog", "live_voice", "shadowing_lab", "micro_journal",
        "grammar_lab", "goal_tracks", "mock_interview", "duel"
    )

    private val MILESTONE_STREAKS = setOf(3L, 7L, 14L, 21L, 30L, 50L, 100L, 365L)

    private val batchSchema = Schema.obj(
        properties = mapOf(
            "notifications" to Schema.array(
                description = "3 to 5 varied, concise, human English-coaching notifications grounded strictly in the provided learner snapshot.",
                items = Schema.obj(
                    properties = mapOf(
                        "category" to Schema.enumeration(
                            values = listOf(
                                "daily_reminder",
                                "vocab_grammar",
                                "speaking_listening",
                                "streak_milestone",
                                "weekly_summary",
                                "lesson_suggestion"
                            ),
                            description = "Notification category matching one of the enabled categories."
                        ),
                        "title" to Schema.string(description = "Warm, specific title under 52 characters. No spam, no ALL CAPS, no excessive emojis."),
                        "body" to Schema.string(description = "Natural 1-2 sentence message under 145 characters sounding like a supportive personal coach."),
                        "rationale" to Schema.string(description = "Brief explanation of why this specific notification or lesson helps this learner right now."),
                        "targetRoute" to Schema.string(description = "In-app route: home, learn, vocab, speaking, stories, clinic, achievements, analytics, tutor, or roleplay.")
                    )
                )
            )
        )
    )

    private val coachModel by lazy {
        Firebase.ai.generativeModel(
            modelName = COACH_MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = batchSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    /**
     * Constructs a strictly grounded, privacy-safe snapshot solely from verified learner records.
     */
    fun buildLearnerSnapshot(
        profile: UserProfile,
        lessonProgress: List<LessonProgress>,
        savedWords: List<SavedWord>,
        xpTransactions: List<XpTransaction>,
        assessments: List<AssessmentRecord>,
        nextLesson: Lesson?,
        learnedPreferredHour: Int,
        recentTitles: List<String>,
        nowMs: Long = System.currentTimeMillis()
    ): LearnerSnapshot {
        val today = DateUtils.todayKey()
        val sevenDaysAgoMs = nowMs - 7L * 24L * 60L * 60L * 1000L
        val firstName = profile.displayName.trim()
            .substringBefore(" ")
            .filter { it.isLetter() }
            .take(24)

        val recentTx = xpTransactions.filter { tx ->
            val ts = tx.createdAt?.toDate()?.time ?: 0L
            ts >= sevenDaysAgoMs || tx.dateKey == today
        }
        val weakAreas = assessments
            .flatMap { it.weakAreas }
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(3)
            .map { it.key.take(40) }

        val dueWords = savedWords.filter { w ->
            w.masteryLevel <= 2L || (w.nextReviewAtMs in 1..nowMs)
        }.sortedBy { it.masteryLevel }

        val dailyXp = if (profile.dailyXpDate == today) profile.dailyXpToday else 0L
        val practicedToday = profile.lastActiveDate == today || dailyXp > 0L

        return LearnerSnapshot(
            firstName = firstName,
            preferredLanguage = if (profile.preferredLanguage == "en") "en" else "gu",
            currentLevel = profile.currentLevel.toInt().coerceAtLeast(0),
            lessonsCompleted = profile.lessonsCompleted.coerceAtLeast(0L),
            wordsLearned = profile.wordsLearned.coerceAtLeast(0L),
            streakDays = profile.streakDays.coerceAtLeast(0L),
            longestStreak = profile.longestStreak.coerceAtLeast(0L),
            streakFreezes = profile.streakFreezes.coerceAtLeast(0L),
            dailyXpToday = dailyXp.coerceAtLeast(0L),
            dailyGoalXp = profile.dailyGoalXp.coerceAtLeast(10L),
            practicedToday = practicedToday,
            learningGoal = profile.learningGoal.trim().ifBlank { "Speak English confidently" }.take(80),
            nextLessonId = nextLesson?.id,
            nextLessonTitle = nextLesson?.title?.take(60),
            nextLessonChapter = nextLesson?.chapterTitle?.take(50),
            weakAreas = weakAreas,
            dueWordsCount = dueWords.size,
            sampleDueWords = dueWords.take(3).map { it.word.take(24) },
            last7DaysXp = recentTx.sumOf { it.amount.coerceAtLeast(0L) },
            last7DaysSessions = recentTx.size,
            hasRecentSpeaking = recentTx.any { it.source == "speaking" || it.source == "roleplay" },
            hasRecentStory = recentTx.any { it.source == "story" },
            hasRecentClinic = recentTx.any { it.source == "clinic" },
            learnedPreferredHour = learnedPreferredHour.coerceIn(0, 23),
            recentTitles = recentTitles.take(8)
        )
    }

    /**
     * Generates (or returns cached) a personalized batch of coaching notifications.
     */
    suspend fun generateOrGetBatch(
        context: Context,
        snapshot: LearnerSnapshot,
        settings: SmartNotifSettings,
        forceRefresh: Boolean = false
    ): AiBatchResult = withContext(Dispatchers.IO) {
        val enabledCategories = settings.enabledCoachCategories()
        if (enabledCategories.isEmpty()) {
            return@withContext AiBatchResult(emptyList(), usedAi = false, modelName = "", errorMessage = "All coach categories are disabled.")
        }

        val dayKey = DateUtils.todayKey()
        val fingerprint = snapshot.cacheFingerprint(dayKey)
        if (!forceRefresh && SmartNotificationScheduler.isCacheFresh(context, fingerprint)) {
            val cached = SmartNotificationScheduler.getCachedQueue(context)
                .filter { settings.isCategoryEnabled(it.category) }
            if (cached.isNotEmpty()) {
                return@withContext AiBatchResult(
                    notifications = cached,
                    usedAi = cached.any { it.source == "ai_coach" },
                    modelName = COACH_MODEL_NAME,
                    fromCache = true
                )
            }
        }

        return@withContext try {
            val prompt = buildBatchPrompt(snapshot, enabledCategories)
            val jsonStr = runWithSingleAppCheckRetry {
                withTimeout(COACH_TIMEOUT_MS) {
                    val buf = StringBuilder()
                    coachModel.generateContentStream(prompt).collect { chunk ->
                        buf.append(chunk.text.orEmpty())
                    }
                    buf.toString()
                }
            }
            val parsed = parseAndValidateBatch(jsonStr, snapshot, enabledCategories, dayKey)
            if (parsed.isEmpty()) {
                val fb = buildFallbackBatch(snapshot, enabledCategories, dayKey)
                SmartNotificationScheduler.saveCachedQueue(context, fb, fingerprint)
                AiBatchResult(
                    notifications = fb,
                    usedAi = false,
                    modelName = "",
                    errorMessage = "AI returned no valid items; using safe fallback.",
                    errorDetails = "Model: $COACH_MODEL_NAME\nIssue: Response contained no valid JSON notification items.\nRaw Length: ${jsonStr.length} chars"
                )
            } else {
                SmartNotificationScheduler.saveCachedQueue(context, parsed, fingerprint)
                AiBatchResult(parsed, usedAi = true, modelName = COACH_MODEL_NAME)
            }
        } catch (e: TimeoutCancellationException) {
            Log.w(AI_NOTIF_TAG, "AI coach notification generation timed out; using fallback", e)
            val fb = buildFallbackBatch(snapshot, enabledCategories, dayKey)
            SmartNotificationScheduler.saveCachedQueue(context, fb, fingerprint)
            AiBatchResult(
                notifications = fb,
                usedAi = false,
                modelName = "",
                errorMessage = "AI timed out; saved fallback coach messages.",
                errorDetails = "Model: $COACH_MODEL_NAME\nIssue: Request exceeded ${COACH_TIMEOUT_MS / 1000}s timeout.\nException: ${formatExceptionChain(e)}"
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(AI_NOTIF_TAG, "AI coach notification generation failed; using fallback", e)
            val fb = buildFallbackBatch(snapshot, enabledCategories, dayKey)
            SmartNotificationScheduler.saveCachedQueue(context, fb, fingerprint)
            val details = if (isLikelyAppCheckError(e)) {
                runCatching {
                    buildAppCheckDiagnosticReport(
                        context = context,
                        triggerError = e,
                        featureLabel = "AI Coach Notifications ($COACH_MODEL_NAME)"
                    )
                }.getOrElse {
                    "App Check diagnostic failed: ${formatExceptionChain(it)}\nOriginal error: ${formatExceptionChain(e)}"
                }
            } else {
                "=== English Yatra AI Coach Error ===\nModel: $COACH_MODEL_NAME\nError: ${formatExceptionChain(e)}"
            }
            AiBatchResult(
                notifications = fb,
                usedAi = false,
                modelName = "",
                errorMessage = formatAiUserError(e, fallback = "AI coach unavailable right now."),
                errorDetails = details
            )
        }
    }

    private suspend fun <T> runWithSingleAppCheckRetry(block: suspend () -> T): T {
        return try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isLikelyAppCheckError(e) || isNonRetryableAppCheckFailure(e)) throw e
            val refreshed = refreshAppCheckToken(forceRefresh = true)
            if (!refreshed) throw e
            block()
        }
    }

    internal fun buildBatchPrompt(
        snapshot: LearnerSnapshot,
        enabledCategories: List<CoachNotificationCategory>
    ): String {
        val catList = enabledCategories.joinToString(", ") { it.wireKey }
        val langInstruction = if (snapshot.preferredLanguage == "gu") {
            "Use warm, natural English titles with clear friendly English or light Gujarati phrasing where it feels natural for a Gujarati speaker."
        } else {
            "Write in clear, natural, warm English suited to the learner's level."
        }
        val weakText = if (snapshot.weakAreas.isEmpty()) "None recorded yet — do NOT invent weak areas." else snapshot.weakAreas.joinToString(", ")
        val wordsText = if (snapshot.sampleDueWords.isEmpty()) "None due right now" else "${snapshot.dueWordsCount} due (examples: ${snapshot.sampleDueWords.joinToString(", ")})"
        val recentText = if (snapshot.recentTitles.isEmpty()) "None" else snapshot.recentTitles.joinToString(" | ")
        val nextLessonText = snapshot.nextLessonTitle?.let { "\"$it\" (${snapshot.nextLessonChapter.orEmpty()})" } ?: "Next unlocked lesson"

        return """
            You are Mitra, a calm, thoughtful personal English coach for English Yatra.
            Generate 4 distinct, short, genuinely personalized Android push notifications using ONLY the verified learner facts below.

            STRICT RULES:
            - Never invent numbers, streaks, scores, weak areas, words, or achievements not listed below.
            - Never include email addresses, account IDs, or private data.
            - Sound human, warm, respectful, and varied — never pushy, spammy, or ad-like.
            - Only use categories from: [$catList].
            - Avoid repeating wording or ideas from recent titles: $recentText
            - For `lesson_suggestion`, briefly explain WHY the recommended lesson helps their stated goal in `rationale` and body.
            - Only generate `streak_milestone` when streakDays >= 3 or practicedToday is false with an active streak.
            - Only generate `weekly_summary` using the exact last7DaysXp and last7DaysSessions numbers below.
            - Keep each title <= 52 chars and each body <= 145 chars.
            - $langInstruction

            VERIFIED LEARNER SNAPSHOT:
            - First name: ${snapshot.firstName.ifBlank { "(omit name)" }}
            - Level: L${snapshot.currentLevel}
            - Lessons completed: ${snapshot.lessonsCompleted}
            - Words learned: ${snapshot.wordsLearned}
            - Current streak: ${snapshot.streakDays} days (best: ${snapshot.longestStreak}, freezes: ${snapshot.streakFreezes})
            - Today: ${if (snapshot.practicedToday) "already practiced (${snapshot.dailyXpToday}/${snapshot.dailyGoalXp} XP)" else "not practiced yet (${snapshot.dailyXpToday}/${snapshot.dailyGoalXp} XP)"}
            - Learning goal: ${snapshot.learningGoal}
            - Next recommended lesson: $nextLessonText
            - Verified weak areas: $weakText
            - Vocabulary due: $wordsText
            - Last 7 days: ${snapshot.last7DaysXp} XP across ${snapshot.last7DaysSessions} sessions
            - Recent speaking/roleplay: ${snapshot.hasRecentSpeaking}
            - Recent bilingual story: ${snapshot.hasRecentStory}
            - Recent Mistakes Clinic: ${snapshot.hasRecentClinic}
            - Usual study hour: ${SmartNotificationScheduler.formatHour(snapshot.learnedPreferredHour)}
        """.trimIndent()
    }

    internal fun parseAndValidateBatch(
        rawJson: String,
        snapshot: LearnerSnapshot,
        enabledCategories: List<CoachNotificationCategory>,
        dayKey: String,
        nowMs: Long = System.currentTimeMillis()
    ): List<GeneratedCoachNotification> {
        val arr = runCatching { JSONObject(rawJson).optJSONArray("notifications") }.getOrNull() ?: JSONArray()
        val allowedSet = enabledCategories.toSet()
        val seenTitles = mutableSetOf<String>()
        val results = mutableListOf<GeneratedCoachNotification>()

        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val category = CoachNotificationCategory.fromWire(obj.optString("category"))
            if (category !in allowedSet) continue

            val title = sanitizeCopy(obj.optString("title"), 65)
            val body = sanitizeCopy(obj.optString("body"), 180)
            val rationale = sanitizeCopy(obj.optString("rationale"), 220)
            if (title.isBlank() || body.isBlank()) continue
            if (BANNED_SPAM_PHRASES.any { it in title.lowercase() || it in body.lowercase() }) continue
            if (!seenTitles.add(title.lowercase())) continue
            if (snapshot.recentTitles.any { it.equals(title, ignoreCase = true) }) continue

            val safeRoute = resolveSafeCoachRoute(obj.optString("targetRoute"), category, snapshot.nextLessonId)
            val id = "ai_${category.wireKey}_${dayKey}_${i + 1}"
            results.add(
                GeneratedCoachNotification(
                    id = id,
                    category = category,
                    title = title,
                    body = body,
                    rationale = rationale.ifBlank { "Tailored to your L${snapshot.currentLevel} progress and goal." },
                    targetRoute = safeRoute,
                    source = "ai_coach",
                    aiModel = COACH_MODEL_NAME,
                    dedupeKey = "coach_${category.wireKey}_${dayKey}",
                    generatedAtMs = nowMs
                )
            )
        }
        return results
    }

    internal fun buildFallbackBatch(
        snapshot: LearnerSnapshot,
        enabledCategories: List<CoachNotificationCategory>,
        dayKey: String,
        nowMs: Long = System.currentTimeMillis()
    ): List<GeneratedCoachNotification> {
        val namePrefix = if (snapshot.firstName.isNotBlank()) "${snapshot.firstName}, " else ""
        val out = mutableListOf<GeneratedCoachNotification>()

        if (CoachNotificationCategory.LESSON_SUGGESTION in enabledCategories && !snapshot.nextLessonTitle.isNullOrBlank()) {
            out.add(
                GeneratedCoachNotification(
                    id = "fb_lesson_$dayKey",
                    category = CoachNotificationCategory.LESSON_SUGGESTION,
                    title = "Next step: ${snapshot.nextLessonTitle.take(40)}",
                    body = "${namePrefix}this L${snapshot.currentLevel} lesson supports your goal: ${snapshot.learningGoal.take(55)}.",
                    rationale = "Chosen from your current L${snapshot.currentLevel} progress.",
                    targetRoute = snapshot.nextLessonId?.let { "lesson/$it" } ?: "learn",
                    source = "fallback",
                    aiModel = "",
                    dedupeKey = "coach_lesson_suggestion_$dayKey",
                    generatedAtMs = nowMs
                )
            )
        }
        if (CoachNotificationCategory.VOCAB_GRAMMAR in enabledCategories && snapshot.dueWordsCount > 0) {
            val wordHint = snapshot.sampleDueWords.firstOrNull()?.let { "starting with \"$it\"" } ?: "in your review list"
            out.add(
                GeneratedCoachNotification(
                    id = "fb_vocab_$dayKey",
                    category = CoachNotificationCategory.VOCAB_GRAMMAR,
                    title = "${snapshot.dueWordsCount} saved words ready for review",
                    body = "Take two calm minutes $wordHint to keep them fresh in memory.",
                    rationale = "Based on your verified spaced-repetition review queue.",
                    targetRoute = "vocab",
                    source = "fallback",
                    aiModel = "",
                    dedupeKey = "coach_vocab_grammar_$dayKey",
                    generatedAtMs = nowMs
                )
            )
        }
        if (CoachNotificationCategory.SPEAKING_LISTENING in enabledCategories) {
            out.add(
                GeneratedCoachNotification(
                    id = "fb_speaking_$dayKey",
                    category = CoachNotificationCategory.SPEAKING_LISTENING,
                    title = "A short speaking warm-up",
                    body = "${namePrefix}reading one sentence aloud helps turn L${snapshot.currentLevel} vocabulary into natural speech.",
                    rationale = "Encouraging balanced speaking and listening fluency.",
                    targetRoute = if (snapshot.hasRecentStory) "speaking" else "stories",
                    source = "fallback",
                    aiModel = "",
                    dedupeKey = "coach_speaking_listening_$dayKey",
                    generatedAtMs = nowMs
                )
            )
        }
        if (CoachNotificationCategory.DAILY_REMINDER in enabledCategories) {
            val bodyText = if (snapshot.streakDays > 0L && !snapshot.practicedToday) {
                "${namePrefix}a quick 5-minute session keeps your verified ${snapshot.streakDays}-day streak going."
            } else {
                "${namePrefix}whenever you have 5 quiet minutes, your next English Yatra step is ready."
            }
            out.add(
                GeneratedCoachNotification(
                    id = "fb_daily_$dayKey",
                    category = CoachNotificationCategory.DAILY_REMINDER,
                    title = "Ready for a calm 5-minute practice?",
                    body = bodyText,
                    rationale = "Scheduled around your preferred study window.",
                    targetRoute = "home",
                    source = "fallback",
                    aiModel = "",
                    dedupeKey = "coach_daily_reminder_$dayKey",
                    generatedAtMs = nowMs
                )
            )
        }
        return out
    }

    /**
     * Event-driven celebration strictly triggered when the learner reaches a verified milestone.
     */
    fun buildMilestoneCelebrationIfEligible(
        streakDays: Long,
        lessonsCompleted: Long,
        settings: SmartNotifSettings,
        dayKey: String = DateUtils.todayKey()
    ): GeneratedCoachNotification? {
        if (!settings.streaksMilestones) return null
        return when {
            streakDays in MILESTONE_STREAKS -> GeneratedCoachNotification(
                id = "milestone_streak_${streakDays}_$dayKey",
                category = CoachNotificationCategory.STREAK_MILESTONE,
                title = "$streakDays-day learning streak reached",
                body = "Steady daily effort adds up. You have completed $lessonsCompleted lessons on your English Yatra.",
                rationale = "Triggered by reaching your verified $streakDays-day streak milestone.",
                targetRoute = "achievements",
                source = "ai_coach",
                aiModel = "event_milestone",
                dedupeKey = "milestone_streak_$streakDays"
            )
            lessonsCompleted in setOf(5L, 10L, 25L, 50L, 100L) -> GeneratedCoachNotification(
                id = "milestone_lessons_${lessonsCompleted}_$dayKey",
                category = CoachNotificationCategory.STREAK_MILESTONE,
                title = "$lessonsCompleted lessons completed",
                body = "Real progress you earned yourself. Open Achievements to see your latest milestone.",
                rationale = "Triggered by completing lesson #$lessonsCompleted.",
                targetRoute = "achievements",
                source = "ai_coach",
                aiModel = "event_milestone",
                dedupeKey = "milestone_lessons_$lessonsCompleted"
            )
            else -> null
        }
    }

    private fun resolveSafeCoachRoute(
        rawRoute: String?,
        category: CoachNotificationCategory,
        nextLessonId: String?
    ): String {
        val clean = rawRoute?.trim()?.lowercase().orEmpty()
        if (category == CoachNotificationCategory.LESSON_SUGGESTION && !nextLessonId.isNullOrBlank()) {
            return "lesson/$nextLessonId"
        }
        if (clean.startsWith("lesson/") && clean.length in 8..60 && clean.substringAfter("lesson/").matches(Regex("^[a-zA-Z0-9_\\-]+$"))) {
            return clean
        }
        return if (clean in ALLOWED_ROUTES) clean else category.defaultRoute
    }

    private fun sanitizeCopy(raw: String, maxLen: Int): String {
        return raw
            .replace(Regex("[\\r\\n]+"), " ")
            .replace(Regex("\\s{2,}"), " ")
            .replace(Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}"), "")
            .trim()
            .take(maxLen)
    }
}
