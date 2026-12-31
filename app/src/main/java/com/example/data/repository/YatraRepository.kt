package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.DateUtils
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.curriculum.ShopItemDef
import com.example.data.curriculum.ShopItemKind
import com.example.data.model.AdminNotificationCampaign
import com.example.data.model.AppUpdateConfig
import com.example.data.model.AssessmentRecord
import com.example.data.model.ContentReport
import com.example.data.model.CurriculumOverride
import com.example.core.SmartNotifSettings
import com.example.data.model.GeneratedLevelRecord
import com.example.data.model.LeaderboardEntry
import com.example.data.model.LessonProgress
import com.example.data.model.NotificationHistoryEntry
import com.example.data.model.SavedWord
import com.example.data.model.StudyCircle
import com.example.data.model.StudyCircleMember
import com.example.data.model.UnlockedAchievement
import com.example.data.model.UserProfile
import com.example.data.model.VocabWord
import com.example.data.model.XpTransaction
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.min

class YatraRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    private fun <T> Flow<T>.logFirestoreErrors(uid: String, op: OperationType, path: String): Flow<T> =
        catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val toLog = fsError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    fun observeProfile(uid: String): Flow<UserProfile?> = flow {
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(uid, OperationType.GET, path)
        )
    }

    fun observeLessonProgress(uid: String): Flow<List<LessonProgress>> = flow {
        val path = "users/$uid/lessonProgress"
        emitAll(
            db.collection("users").document(uid).collection("lessonProgress")
                .snapshots()
                .map { it.toObjects(LessonProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeSavedWords(uid: String): Flow<List<SavedWord>> = flow {
        val path = "users/$uid/savedWords"
        emitAll(
            db.collection("users").document(uid).collection("savedWords")
                .snapshots()
                .map { it.toObjects(SavedWord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeXpTransactions(uid: String): Flow<List<XpTransaction>> = flow {
        val path = "users/$uid/xpTransactions"
        emitAll(
            db.collection("users").document(uid).collection("xpTransactions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(60)
                .snapshots()
                .map { it.toObjects(XpTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeAchievements(uid: String): Flow<List<UnlockedAchievement>> = flow {
        val path = "users/$uid/achievements"
        emitAll(
            db.collection("users").document(uid).collection("achievements")
                .snapshots()
                .map { it.toObjects(UnlockedAchievement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeAssessments(uid: String): Flow<List<AssessmentRecord>> = flow {
        val path = "users/$uid/assessments"
        emitAll(
            db.collection("users").document(uid).collection("assessments")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(25)
                .snapshots()
                .map { it.toObjects(AssessmentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeLeaderboard(uid: String): Flow<List<LeaderboardEntry>> = flow {
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .orderBy("xp", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { it.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeCurriculumOverrides(uid: String): Flow<List<CurriculumOverride>> = flow {
        val path = "curriculumOverrides"
        emitAll(
            db.collection("curriculumOverrides")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { it.toObjects(CurriculumOverride::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeContentReports(uid: String, isAdmin: Boolean): Flow<List<ContentReport>> = flow {
        val path = "contentReports"
        val query = if (isAdmin) {
            db.collection("contentReports").orderBy("createdAt", Query.Direction.DESCENDING).limit(50)
        } else {
            db.collection("contentReports").whereEqualTo("reporterId", uid).limit(20)
        }
        emitAll(
            query.snapshots()
                .map { it.toObjects(ContentReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeAdminNotificationCampaigns(uid: String): Flow<List<AdminNotificationCampaign>> = flow {
        val path = "adminNotificationCampaigns"
        emitAll(
            db.collection("adminNotificationCampaigns")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { it.toObjects(AdminNotificationCampaign::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun ensureInitialProfile(): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser
                ?: return Result.failure(IllegalStateException("Please sign in with Google to continue."))
            path = "users/$uid"
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val today = DateUtils.todayKey()
                val safeName = (user.displayName?.takeIf { it.isNotBlank() } ?: "Learner").take(80)
                val safeEmail = (user.email?.takeIf { it.isNotBlank() } ?: "$uid@englishyatra.app").take(160)
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "photoUrl" to user.photoUrl?.toString()?.take(500),
                    "avatarEmoji" to "🦚",
                    "preferredLanguage" to "gu",
                    "proficiencyLevel" to 0L,
                    "learningGoal" to "Speak English confidently",
                    "dailyTargetMinutes" to 10L,
                    "onboardingCompleted" to false,
                    "placementTestCompleted" to false,
                    "xp" to 0L,
                    "currentLevel" to 0L,
                    "streakDays" to 0L,
                    "longestStreak" to 0L,
                    "streakFreezes" to 1L,
                    "hearts" to 5L,
                    "lastActiveDate" to "",
                    "lessonsCompleted" to 0L,
                    "wordsLearned" to 0L,
                    "dailyXpToday" to 0L,
                    "dailyXpDate" to today,
                    "darkTheme" to false,
                    "soundEffects" to true,
                    "gujaratiHints" to true,
                    "subscriptionTier" to "free",
                    "gems" to 50L,
                    "unlockedFrames" to listOf("classic"),
                    "equippedFrame" to "classic",
                    "fontScale" to "normal",
                    "reminderEnabled" to true,
                    "reminderHour" to 19L,
                    "reminderMinute" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
                syncLeaderboardEntry(uid, safeName, "🦚", 0L, 0L, 0L, 0L)
            } else {
                val latestPhoto = user.photoUrl?.toString()?.takeIf { it.isNotBlank() }?.take(500)
                val storedPhoto = snap.getString("photoUrl")
                if (latestPhoto != null && latestPhoto != storedPhoto) {
                    docRef.update(
                        mapOf(
                            "photoUrl" to latestPhoto,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun completeOnboarding(
        displayName: String,
        preferredLanguage: String,
        ageGroup: String?,
        proficiencyLevel: Int,
        learningGoal: String,
        dailyTargetMinutes: Int
    ): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val safeName = displayName.trim().ifBlank { "Learner" }.take(80)
            val safeMinutes = if (dailyTargetMinutes in listOf(5, 10, 15, 20)) dailyTargetMinutes.toLong() else 10L
            val updates = mapOf<String, Any?>(
                "displayName" to safeName,
                "preferredLanguage" to if (preferredLanguage == "en") "en" else "gu",
                "ageGroup" to ageGroup?.takeIf { it.isNotBlank() }?.take(40),
                "proficiencyLevel" to proficiencyLevel.coerceIn(0, 5).toLong(),
                "currentLevel" to proficiencyLevel.coerceIn(0, 5).toLong(),
                "learningGoal" to learningGoal.trim().ifBlank { "Speak confidently" }.take(120),
                "dailyTargetMinutes" to safeMinutes,
                "onboardingCompleted" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            db.collection("users").document(uid).update(updates).await()
            syncLeaderboardDisplayName(uid, safeName)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSettings(
        displayName: String? = null,
        preferredLanguage: String? = null,
        dailyTargetMinutes: Int? = null,
        darkTheme: Boolean? = null,
        soundEffects: Boolean? = null,
        gujaratiHints: Boolean? = null,
        avatarEmoji: String? = null
    ): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            displayName?.trim()?.takeIf { it.isNotBlank() }?.let { updates["displayName"] = it.take(80) }
            preferredLanguage?.let { updates["preferredLanguage"] = if (it == "en") "en" else "gu" }
            dailyTargetMinutes?.let {
                if (it in listOf(5, 10, 15, 20)) updates["dailyTargetMinutes"] = it.toLong()
            }
            darkTheme?.let { updates["darkTheme"] = it }
            soundEffects?.let { updates["soundEffects"] = it }
            gujaratiHints?.let { updates["gujaratiHints"] = it }
            avatarEmoji?.takeIf { it.isNotBlank() }?.let { updates["avatarEmoji"] = it.take(16) }
            db.collection("users").document(uid).update(updates).await()
            if (displayName != null || avatarEmoji != null) {
                val lbUpdate = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
                displayName?.trim()?.takeIf { it.isNotBlank() }?.let { lbUpdate["displayName"] = it.take(80) }
                avatarEmoji?.takeIf { it.isNotBlank() }?.let { lbUpdate["avatarEmoji"] = it.take(16) }
                runCatching { db.collection("leaderboard").document(uid).update(lbUpdate).await() }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun refillHearts(profile: UserProfile): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "hearts" to 5L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun consumeHeart(currentHearts: Long): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val next = (currentHearts - 1L).coerceAtLeast(0L)
            db.collection("users").document(uid).update(
                mapOf(
                    "hearts" to next,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordLessonCompletion(
        profile: UserProfile,
        lessonId: String,
        levelIndex: Int,
        score: Int,
        xpEarned: Int,
        perfect: Boolean,
        wasAlreadyCompleted: Boolean,
        existingAttempts: Long,
        levelCompleted: Boolean = false
    ): Result<Long> {
        var path = "users/unknown/lessonProgress/$lessonId"
        return try {
            val uid = requireUserId()
            path = "users/$uid/lessonProgress/$lessonId"
            val progressRef = db.collection("users").document(uid).collection("lessonProgress").document(lessonId)
            val safeXp = xpEarned.coerceIn(5, 450).toLong()
            val today = DateUtils.todayKey()
            val yesterday = DateUtils.yesterdayKey()

            val progressPayload = mapOf<String, Any>(
                "lessonId" to lessonId,
                "levelIndex" to levelIndex.coerceIn(0, 100).toLong(),
                "score" to score.coerceIn(0, 100).toLong(),
                "xpAwarded" to safeXp,
                "attempts" to (existingAttempts + 1L).coerceIn(1L, 1000L),
                "perfect" to perfect,
                "completed" to true,
                "completedAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            progressRef.set(progressPayload).await()

            val newStreak = when (profile.lastActiveDate) {
                today -> profile.streakDays.coerceAtLeast(1L)
                yesterday -> (profile.streakDays + 1L).coerceAtLeast(1L)
                else -> 1L
            }
            val newLongest = maxOf(profile.longestStreak, newStreak)
            val newDailyXp = if (profile.dailyXpDate == today) profile.dailyXpToday + safeXp else safeXp
            val newTotalXp = profile.xp + safeXp
            val newLessonsCompleted = if (wasAlreadyCompleted) profile.lessonsCompleted else profile.lessonsCompleted + 1L
            val candidateLevel = when {
                levelCompleted -> min(100L, levelIndex.toLong() + 1L)
                else -> min(100L, levelIndex.toLong())
            }
            val nextUnlockedLevel = maxOf(profile.currentLevel, candidateLevel)

            db.collection("users").document(uid).update(
                mapOf(
                    "xp" to newTotalXp,
                    "gems" to (profile.gems + 10L + if (perfect) 5L else 0L),
                    "dailyXpToday" to newDailyXp,
                    "dailyXpDate" to today,
                    "streakDays" to newStreak,
                    "longestStreak" to newLongest,
                    "lastActiveDate" to today,
                    "lessonsCompleted" to newLessonsCompleted,
                    "currentLevel" to nextUnlockedLevel,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            recordXpTx(uid, safeXp, "lesson", "Completed lesson $lessonId", today)
            syncLeaderboardEntry(uid, profile.displayName, profile.avatarEmoji, newTotalXp, newDailyXp, newTotalXp, newStreak, nextUnlockedLevel)
            Result.success(nextUnlockedLevel)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleWordFavourite(profile: UserProfile, word: VocabWord, existing: SavedWord?): Result<Unit> {
        var path = "users/unknown/savedWords/${word.id}"
        return try {
            val uid = requireUserId()
            path = "users/$uid/savedWords/${word.id}"
            val docRef = db.collection("users").document(uid).collection("savedWords").document(word.id)
            if (existing == null) {
                val payload = mapOf<String, Any>(
                    "wordId" to word.id,
                    "word" to word.word.take(80),
                    "gujarati" to word.gujarati.take(160),
                    "pronunciation" to word.pronunciation.take(160),
                    "favourite" to true,
                    "masteryLevel" to 1L,
                    "reviewCount" to 1L,
                    "nextReviewAtMs" to (System.currentTimeMillis() + 86_400_000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                db.collection("users").document(uid).update(
                    mapOf("wordsLearned" to (profile.wordsLearned + 1L), "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "favourite" to !existing.favourite,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun recordWordReview(profile: UserProfile, word: VocabWord, existing: SavedWord?, quality: Int): Result<Unit> {
        var path = "users/unknown/savedWords/${word.id}"
        return try {
            val uid = requireUserId()
            path = "users/$uid/savedWords/${word.id}"
            val docRef = db.collection("users").document(uid).collection("savedWords").document(word.id)
            val currentMastery = existing?.masteryLevel ?: 0L
            val newMastery = when {
                quality >= 3 -> (currentMastery + 1L).coerceAtMost(5L)
                quality == 2 -> currentMastery.coerceAtLeast(1L)
                else -> 0L
            }
            val daysUntilNext = when (newMastery.toInt()) {
                0 -> 0L
                1 -> 1L
                2 -> 3L
                3 -> 7L
                4 -> 14L
                else -> 30L
            }
            val nextMs = System.currentTimeMillis() + if (daysUntilNext == 0L) 600_000L else daysUntilNext * 86_400_000L
            val payload = mapOf<String, Any>(
                "wordId" to word.id,
                "word" to word.word.take(80),
                "gujarati" to word.gujarati.take(160),
                "pronunciation" to word.pronunciation.take(160),
                "favourite" to (existing?.favourite ?: false),
                "masteryLevel" to newMastery,
                "reviewCount" to ((existing?.reviewCount ?: 0L) + 1L),
                "nextReviewAtMs" to nextMs,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            if (existing == null) {
                val today = DateUtils.todayKey()
                val newXp = profile.xp + 5L
                db.collection("users").document(uid).update(
                    mapOf(
                        "wordsLearned" to (profile.wordsLearned + 1L),
                        "xp" to newXp,
                        "dailyXpToday" to (if (profile.dailyXpDate == today) profile.dailyXpToday + 5L else 5L),
                        "dailyXpDate" to today,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                recordXpTx(uid, 5L, "vocab", "Learned word: ${word.word}", today)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun recordAssessment(
        profile: UserProfile,
        assessmentType: String,
        levelIndex: Int,
        score: Int,
        passed: Boolean,
        correctCount: Int,
        totalCount: Int,
        weakAreas: List<String>
    ): Result<Unit> {
        var path = "users/unknown/assessments"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("assessments").document()
            path = docRef.path
            val payload = mapOf<String, Any>(
                "assessmentType" to assessmentType.take(40),
                "levelIndex" to levelIndex.coerceIn(0, 100).toLong(),
                "score" to score.coerceIn(0, 100).toLong(),
                "passed" to passed,
                "correctCount" to correctCount.coerceIn(0, 200).toLong(),
                "totalCount" to totalCount.coerceIn(1, 200).toLong(),
                "weakAreas" to weakAreas.distinct().take(10),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()

            val today = DateUtils.todayKey()
            val bonusXp = if (passed) 40L else 15L
            val updates = mutableMapOf<String, Any>(
                "xp" to (profile.xp + bonusXp),
                "dailyXpToday" to (if (profile.dailyXpDate == today) profile.dailyXpToday + bonusXp else bonusXp),
                "dailyXpDate" to today,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (assessmentType == "placement") {
                val placedLevel = when {
                    score >= 88 -> 3L
                    score >= 70 -> 2L
                    score >= 45 -> 1L
                    else -> 0L
                }
                updates["placementTestCompleted"] = true
                updates["proficiencyLevel"] = placedLevel
                updates["currentLevel"] = maxOf(profile.currentLevel, placedLevel)
            } else if (passed && assessmentType == "level_exam") {
                updates["currentLevel"] = maxOf(profile.currentLevel, min(100L, levelIndex.toLong() + 1L))
            }
            db.collection("users").document(uid).update(updates).await()
            recordXpTx(uid, bonusXp, "assessment", "$assessmentType ($score%)", today)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun grantActivityXp(profile: UserProfile, amount: Long, source: String, description: String): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val safe = amount.coerceIn(1L, 200L)
            val today = DateUtils.todayKey()
            val newXp = profile.xp + safe
            val newDaily = if (profile.dailyXpDate == today) profile.dailyXpToday + safe else safe
            db.collection("users").document(uid).update(
                mapOf(
                    "xp" to newXp,
                    "gems" to (profile.gems + 5L),
                    "dailyXpToday" to newDaily,
                    "dailyXpDate" to today,
                    "lastActiveDate" to today,
                    "streakDays" to profile.streakDays.coerceAtLeast(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            recordXpTx(uid, safe, source, description, today)
            syncLeaderboardEntry(uid, profile.displayName, profile.avatarEmoji, newXp, newDaily, newXp, profile.streakDays.coerceAtLeast(1L), profile.currentLevel)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun unlockAchievement(achievementId: String, title: String, gujaratiTitle: String, xpBonus: Int): Result<Unit> {
        var path = "users/unknown/achievements/$achievementId"
        return try {
            val uid = requireUserId()
            path = "users/$uid/achievements/$achievementId"
            val ref = db.collection("users").document(uid).collection("achievements").document(achievementId)
            val exists = ref.get().await().exists()
            if (!exists) {
                ref.set(
                    mapOf(
                        "achievementId" to achievementId,
                        "title" to title.take(100),
                        "gujaratiTitle" to gujaratiTitle.take(160),
                        "xpBonus" to xpBonus.coerceIn(0, 500).toLong(),
                        "unlockedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitContentReport(contentType: String, contentId: String, reason: String): Result<Unit> {
        var path = "contentReports"
        return try {
            val uid = requireUserId()
            val ref = db.collection("contentReports").document()
            path = ref.path
            ref.set(
                mapOf(
                    "reporterId" to uid,
                    "contentType" to contentType.take(40),
                    "contentId" to contentId.take(120),
                    "reason" to reason.trim().take(500).ifBlank { "Translation review requested" },
                    "status" to "open",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // Admin actions
    suspend fun createCurriculumOverride(
        kind: String, title: String, gujaratiTitle: String,
        levelIndex: Int, body: String, gujaratiBody: String
    ): Result<Unit> {
        var path = "curriculumOverrides"
        return try {
            val uid = requireUserId()
            val ref = db.collection("curriculumOverrides").document()
            path = ref.path
            ref.set(
                mapOf(
                    "kind" to kind,
                    "title" to title.trim().take(120),
                    "gujaratiTitle" to gujaratiTitle.trim().take(200),
                    "levelIndex" to levelIndex.coerceIn(0, 5).toLong(),
                    "body" to body.trim().take(2000),
                    "gujaratiBody" to gujaratiBody.trim().take(2000),
                    "active" to true,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCurriculumOverride(id: String): Result<Unit> {
        val path = "curriculumOverrides/$id"
        return try {
            requireUserId()
            db.collection("curriculumOverrides").document(id).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun createAdminNotificationCampaign(
        title: String,
        message: String,
        imageUrl: String?,
        category: String,
        targetAudience: String,
        targetUserId: String?,
        targetRoute: String,
        status: String
    ): Result<Unit> {
        var path = "adminNotificationCampaigns"
        return try {
            requireUserId()
            val cleanTitle = title.trim().take(120)
            val cleanMessage = message.trim().take(600)
            if (cleanTitle.isBlank() || cleanMessage.isBlank()) {
                return Result.failure(IllegalArgumentException("Title and message are required."))
            }
            val cleanAudience = targetAudience.trim().ifBlank { "all" }
            val cleanTargetUid = targetUserId?.trim()?.take(128)?.takeIf { it.isNotBlank() }
            if ((cleanAudience == "custom_uid" || cleanAudience == "custom") && cleanTargetUid == null) {
                return Result.failure(IllegalArgumentException("Enter a Target User Firebase UID."))
            }
            val cleanImage = imageUrl?.trim()?.take(500)?.takeIf { it.startsWith("https://") }
            val ref = db.collection("adminNotificationCampaigns").document()
            path = ref.path
            ref.set(
                mapOf(
                    "title" to cleanTitle,
                    "message" to cleanMessage,
                    "imageUrl" to cleanImage,
                    "category" to category.trim().ifBlank { "announcement" },
                    "targetAudience" to cleanAudience,
                    "targetUserId" to cleanTargetUid,
                    "targetRoute" to targetRoute.trim().ifBlank { "changelog" }.take(80),
                    "status" to status.trim().ifBlank { "sent" },
                    "senderEmail" to "patelhet.0507@gmail.com",
                    "sentCount" to 0L,
                    "failedCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun publishAdminNotificationCampaignNow(campaignId: String): Result<Unit> {
        val path = "adminNotificationCampaigns/$campaignId"
        return try {
            requireUserId()
            db.collection("adminNotificationCampaigns").document(campaignId).update(
                mapOf(
                    "status" to "sent",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAdminNotificationCampaign(campaignId: String): Result<Unit> {
        val path = "adminNotificationCampaigns/$campaignId"
        return try {
            requireUserId()
            db.collection("adminNotificationCampaigns").document(campaignId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun resolveContentReport(reportId: String): Result<Unit> {
        val path = "contentReports/$reportId"
        return try {
            requireUserId()
            db.collection("contentReports").document(reportId).update(
                mapOf("status" to "resolved", "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun recordXpTx(uid: String, amount: Long, source: String, desc: String, dateKey: String) {
        runCatching {
            db.collection("users").document(uid).collection("xpTransactions").document().set(
                mapOf(
                    "amount" to amount.coerceIn(1L, 500L),
                    "source" to source.take(60),
                    "description" to desc.take(200),
                    "dateKey" to dateKey.take(20),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    private suspend fun syncLeaderboardEntry(
        uid: String, name: String, avatar: String,
        xp: Long, weeklyXp: Long, monthlyXp: Long,
        streakDays: Long, currentLevel: Long = 0L
    ) {
        runCatching {
            db.collection("leaderboard").document(uid).set(
                mapOf(
                    "userId" to uid,
                    "displayName" to name.take(80),
                    "avatarEmoji" to avatar.take(16),
                    "xp" to xp.coerceAtLeast(0L),
                    "weeklyXp" to weeklyXp.coerceAtLeast(0L),
                    "monthlyXp" to monthlyXp.coerceAtLeast(0L),
                    "streakDays" to streakDays.coerceAtLeast(0L),
                    "currentLevel" to currentLevel.coerceIn(0L, 100L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    private suspend fun syncLeaderboardDisplayName(uid: String, name: String) {
        runCatching {
            db.collection("leaderboard").document(uid).update(
                mapOf("displayName" to name.take(80), "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        }
    }

    // Shop, Preferences & Accessibility
    suspend fun purchaseShopItem(profile: UserProfile, item: ShopItemDef): Result<String> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            if (item.kind == ShopItemKind.FRAME && item.id in profile.unlockedFrames) {
                db.collection("users").document(uid).update(
                    mapOf("equippedFrame" to item.id, "updatedAt" to FieldValue.serverTimestamp())
                ).await()
                return Result.success("${item.title} equipped!")
            }
            if (profile.gems < item.costGems) {
                return Result.failure(IllegalStateException("Need ${item.costGems} gems. Complete lessons to earn more!"))
            }
            val updates = mutableMapOf<String, Any>(
                "gems" to (profile.gems - item.costGems),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            when (item.kind) {
                ShopItemKind.FREEZE -> updates["streakFreezes"] = (profile.streakFreezes + 1L).coerceAtMost(30L)
                ShopItemKind.HEARTS -> updates["hearts"] = 5L
                ShopItemKind.FRAME -> {
                    val nextFrames = (profile.unlockedFrames + item.id).distinct()
                    updates["unlockedFrames"] = nextFrames
                    updates["equippedFrame"] = item.id
                }
            }
            db.collection("users").document(uid).update(updates).await()
            Result.success("Unlocked ${item.title}!")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun equipFrame(frameId: String): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf("equippedFrame" to frameId.take(40), "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateFontScale(scale: String): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val safe = if (scale in listOf("normal", "large", "xl")) scale else "normal"
            db.collection("users").document(uid).update(
                mapOf("fontScale" to safe, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateReminderSettings(enabled: Boolean, hour: Int, minute: Int): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "reminderEnabled" to enabled,
                    "reminderHour" to hour.coerceIn(0, 23).toLong(),
                    "reminderMinute" to minute.coerceIn(0, 59).toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun acknowledgeChangelogVersion(rawVersion: String): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val safeVersion = com.example.core.ChangelogManager.sanitizeVersionForFirestore(rawVersion)
            if (safeVersion.isEmpty()) {
                return Result.failure(IllegalArgumentException("Invalid changelog version."))
            }
            db.collection("users").document(uid).update(
                mapOf(
                    "lastSeenChangelogVersion" to safeVersion,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateNotificationPreferences(
        releases: Boolean,
        announcements: Boolean,
        features: Boolean
    ): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "notifReleases" to releases,
                    "notifAnnouncements" to announcements,
                    "notifFeatures" to features,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // Study Circles (Friends)
    fun observeStudyCircle(uid: String, code: String): Flow<StudyCircle?> = flow {
        val path = "studyCircles/$code"
        emitAll(
            db.collection("studyCircles").document(code)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(StudyCircle::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(uid, OperationType.GET, path)
        )
    }

    fun observeStudyCircleMembers(uid: String, code: String): Flow<List<StudyCircleMember>> = flow {
        val path = "studyCircles/$code/members"
        emitAll(
            db.collection("studyCircles").document(code).collection("members")
                .orderBy("weeklyXp", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { it.toObjects(StudyCircleMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun createStudyCircle(profile: UserProfile, name: String): Result<String> {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val code = (1..6).map { alphabet.random() }.joinToString("")
        var path = "studyCircles/$code"
        return try {
            val uid = requireUserId()
            val circleRef = db.collection("studyCircles").document(code)
            circleRef.set(
                mapOf(
                    "code" to code,
                    "name" to name.trim().ifBlank { "My Study Circle" }.take(60),
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            path = "studyCircles/$code/members/$uid"
            circleRef.collection("members").document(uid).set(
                mapOf(
                    "userId" to uid,
                    "displayName" to profile.displayName.ifBlank { "Learner" }.take(80),
                    "avatarEmoji" to profile.avatarEmoji.ifBlank { "🦚" }.take(16),
                    "weeklyXp" to profile.dailyXpToday.coerceAtLeast(0L),
                    "streakDays" to profile.streakDays.coerceAtLeast(0L),
                    "cheers" to 0L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("users").document(uid).update(
                mapOf("studyCircleCode" to code, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinStudyCircle(profile: UserProfile, rawCode: String): Result<String> {
        val code = rawCode.trim().uppercase().filter { it.isLetterOrDigit() }.take(12)
        if (code.length < 4) return Result.failure(IllegalArgumentException("Enter a valid circle invite code."))
        var path = "studyCircles/$code"
        return try {
            val uid = requireUserId()
            val circleSnap = db.collection("studyCircles").document(code).get().await()
            if (!circleSnap.exists()) {
                return Result.failure(IllegalArgumentException("No study circle found for code '$code'."))
            }
            path = "studyCircles/$code/members/$uid"
            db.collection("studyCircles").document(code).collection("members").document(uid).set(
                mapOf(
                    "userId" to uid,
                    "displayName" to profile.displayName.ifBlank { "Learner" }.take(80),
                    "avatarEmoji" to profile.avatarEmoji.ifBlank { "🦚" }.take(16),
                    "weeklyXp" to profile.dailyXpToday.coerceAtLeast(0L),
                    "streakDays" to profile.streakDays.coerceAtLeast(0L),
                    "cheers" to 0L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("users").document(uid).update(
                mapOf("studyCircleCode" to code, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun leaveStudyCircle(code: String): Result<Unit> {
        var path = "studyCircles/$code"
        return try {
            val uid = requireUserId()
            path = "studyCircles/$code/members/$uid"
            runCatching { db.collection("studyCircles").document(code).collection("members").document(uid).delete().await() }
            db.collection("users").document(uid).update(
                mapOf("studyCircleCode" to null, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun cheerCircleMember(code: String, memberId: String, currentCheers: Long): Result<Unit> {
        val path = "studyCircles/$code/members/$memberId"
        return try {
            requireUserId()
            db.collection("studyCircles").document(code).collection("members").document(memberId).update(
                mapOf(
                    "cheers" to (currentCheers + 1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // Live In-App Update System (appConfig/latest)
    fun observeAppUpdateConfig(uid: String): Flow<AppUpdateConfig?> = flow {
        val path = "appConfig/latest"
        emitAll(
            db.collection("appConfig").document("latest")
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(AppUpdateConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(uid, OperationType.GET, path)
        )
    }

    suspend fun fetchLatestAppUpdate(): Result<AppUpdateConfig?> {
        val path = "appConfig/latest"
        return try {
            requireUserId()
            val ref = db.collection("appConfig").document("latest")
            val snap = try {
                ref.get(Source.SERVER).await()
            } catch (_: Exception) {
                ref.get().await()
            }
            val data = if (snap.exists()) {
                snap.toObject(AppUpdateConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null
            Result.success(data)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun publishAppUpdate(
        latestVersionCode: Long,
        latestVersionName: String,
        title: String,
        titleGu: String,
        releaseNotesEn: String,
        releaseNotesGu: String,
        downloadUrl: String,
        forceUpdate: Boolean,
        contentRevision: Long
    ): Result<Unit> {
        val path = "appConfig/latest"
        return try {
            val uid = requireUserId()
            val cleanUrl = downloadUrl.trim().take(500)
            if (cleanUrl.isNotEmpty() && !cleanUrl.startsWith("https://")) {
                return Result.failure(IllegalArgumentException("Release link must start with https://"))
            }
            val payload = mapOf(
                "latestVersionCode" to latestVersionCode.coerceIn(1L, 1000000L),
                "latestVersionName" to latestVersionName.trim().ifBlank { "1.0" }.take(32),
                "title" to title.trim().ifBlank { "New Update Available" }.take(120),
                "titleGu" to titleGu.trim().take(200),
                "releaseNotesEn" to releaseNotesEn.trim().take(2000),
                "releaseNotesGu" to releaseNotesGu.trim().take(2000),
                "downloadUrl" to cleanUrl,
                "forceUpdate" to forceUpdate,
                "contentRevision" to contentRevision.coerceIn(0L, 1000000L),
                "publishedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("appConfig").document("latest").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // Infinite AI-Generated Advancing Levels (users/{uid}/generatedLevels/{levelId})
    fun observeGeneratedLevels(uid: String): Flow<List<GeneratedLevelRecord>> = flow {
        val path = "users/$uid/generatedLevels"
        emitAll(
            db.collection("users").document(uid).collection("generatedLevels")
                .orderBy("levelIndex", Query.Direction.ASCENDING)
                .snapshots()
                .map { it.toObjects(GeneratedLevelRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveGeneratedLevel(record: GeneratedLevelRecord): Result<Unit> {
        var path = "users/unknown/generatedLevels/${record.id}"
        return try {
            val uid = requireUserId()
            val docId = "lvl_${record.levelIndex}"
            path = "users/$uid/generatedLevels/$docId"
            val payload = mapOf(
                "levelIndex" to record.levelIndex.coerceIn(6L, 100L),
                "code" to record.code.ifBlank { "L${record.levelIndex}" }.take(16),
                "title" to record.title.ifBlank { "Level ${record.levelIndex}" }.take(120),
                "titleGu" to record.titleGu.take(200),
                "subtitle" to record.subtitle.take(240),
                "subtitleGu" to record.subtitleGu.take(300),
                "gujaratiSupportPercent" to record.gujaratiSupportPercent.coerceIn(0L, 100L),
                "colorHex" to record.colorHex,
                "payloadJson" to record.payloadJson.take(58000),
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).collection("generatedLevels").document(docId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // Personalized AI & FCM Notification Preferences + History
    suspend fun updateSmartNotificationSettings(settings: SmartNotifSettings): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "notifDailyReminders" to settings.dailyReminders,
                    "notifVocabGrammar" to settings.vocabGrammar,
                    "notifSpeakingListening" to settings.speakingListening,
                    "notifStreaksMilestones" to settings.streaksMilestones,
                    "notifWeeklySummary" to settings.weeklySummary,
                    "notifLessonSuggestions" to settings.lessonSuggestions,
                    "notifFeatures" to settings.features,
                    "notifReleases" to settings.releases,
                    "notifAnnouncements" to settings.announcements,
                    "notifMaxPerDay" to settings.maxPerDay.coerceIn(1, 4).toLong(),
                    "quietHoursStart" to settings.quietHoursStart.coerceIn(0, 23).toLong(),
                    "quietHoursEnd" to settings.quietHoursEnd.coerceIn(0, 23).toLong(),
                    "preferredStudyHour" to settings.preferredStudyHour.coerceIn(0, 23).toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeNotificationHistory(uid: String): Flow<List<NotificationHistoryEntry>> = flow {
        val path = "users/$uid/notificationHistory"
        emitAll(
            db.collection("users").document(uid).collection("notificationHistory")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(60)
                .snapshots()
                .map { it.toObjects(NotificationHistoryEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun clearNotificationHistory(): Result<Unit> {
        var path = "users/unknown/notificationHistory"
        return try {
            val uid = requireUserId()
            path = "users/$uid/notificationHistory"
            val snap = db.collection("users").document(uid).collection("notificationHistory")
                .limit(80)
                .get()
                .await()
            snap.documents.forEach { doc ->
                runCatching { doc.reference.delete().await() }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}

