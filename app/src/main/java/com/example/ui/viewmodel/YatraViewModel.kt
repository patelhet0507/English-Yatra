package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AiNotificationEngine
import com.example.core.ApkDownloadState
import com.example.core.AppUpdateManager
import com.example.core.CoachNotificationCategory
import com.example.core.DateUtils
import com.example.core.GeneratedCoachNotification
import com.example.core.GitHubReleaseUpdater
import com.example.core.InstallLaunchResult
import com.example.core.LocalLearningStore
import com.example.core.LocalNotifHistoryItem
import com.example.core.PushNotificationManager
import com.example.core.SmartNotifSettings
import com.example.core.SmartNotificationScheduler
import com.example.core.formatAiUserError
import com.example.core.isCurrentUserAdmin
import com.example.core.isLikelyAppCheckError
import com.example.core.isNonRetryableAppCheckFailure
import com.example.core.refreshAppCheckToken
import com.example.data.curriculum.AssessmentsAndBadgesData
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.curriculum.ShopItemDef
import com.example.data.model.AchievementMetric
import com.example.data.model.AdminNotificationCampaign
import com.example.data.model.AppUpdateConfig
import com.example.data.model.AssessmentRecord
import com.example.data.model.ContentReport
import com.example.data.model.CourseLevel
import com.example.data.model.CurriculumOverride
import com.example.data.model.DailyChallenge
import com.example.data.model.GeneratedLevelRecord
import com.example.data.model.LeaderboardEntry
import com.example.data.model.Lesson
import com.example.data.model.LessonProgress
import com.example.data.model.NotificationHistoryEntry
import com.example.data.model.SavedWord
import com.example.data.model.StudyCircle
import com.example.data.model.StudyCircleMember
import com.example.data.model.UnlockedAchievement
import com.example.data.model.UserProfile
import com.example.data.model.VocabWord
import com.example.data.model.XpTransaction
import com.example.data.repository.GeminiTutorRepository
import com.example.data.repository.YatraRepository
import com.example.data.repository.parseLessons
import com.example.data.repository.toCourseLevel
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Schema
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}

class YatraViewModel(
    private val uid: String,
    private val repository: YatraRepository
) : ViewModel() {

    val isAdmin: Boolean
        get() = isCurrentUserAdmin()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _celebrationBadge = MutableStateFlow<String?>(null)
    val celebrationBadge: StateFlow<String?> = _celebrationBadge.asStateFlow()

    private val _dismissedChangelogVersion = MutableStateFlow<String?>(null)
    val dismissedChangelogVersion: StateFlow<String?> = _dismissedChangelogVersion.asStateFlow()

    private fun <T> kotlinx.coroutines.flow.Flow<T>.toSafeStateFlow(
        fallbackMsg: String
    ): StateFlow<DataUiState<T>> =
        map<T, DataUiState<T>> { DataUiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                emit(DataUiState.Error((fsError ?: error).message ?: fallbackMsg))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val profileState: StateFlow<DataUiState<UserProfile?>> =
        repository.observeProfile(uid).toSafeStateFlow("Failed to load learner profile.")

    val lessonProgressState: StateFlow<DataUiState<List<LessonProgress>>> =
        repository.observeLessonProgress(uid).toSafeStateFlow("Failed to load lesson progress.")

    val savedWordsState: StateFlow<DataUiState<List<SavedWord>>> =
        repository.observeSavedWords(uid).toSafeStateFlow("Failed to load saved words.")

    val xpTransactionsState: StateFlow<DataUiState<List<XpTransaction>>> =
        repository.observeXpTransactions(uid).toSafeStateFlow("Failed to load XP history.")

    val achievementsState: StateFlow<DataUiState<List<UnlockedAchievement>>> =
        repository.observeAchievements(uid).toSafeStateFlow("Failed to load achievements.")

    val assessmentsState: StateFlow<DataUiState<List<AssessmentRecord>>> =
        repository.observeAssessments(uid).toSafeStateFlow("Failed to load assessments.")

    val leaderboardState: StateFlow<DataUiState<List<LeaderboardEntry>>> =
        repository.observeLeaderboard(uid).toSafeStateFlow("Failed to load leaderboard.")

    val overridesState: StateFlow<DataUiState<List<CurriculumOverride>>> =
        repository.observeCurriculumOverrides(uid).toSafeStateFlow("Failed to load updates.")

    val reportsState: StateFlow<DataUiState<List<ContentReport>>> =
        repository.observeContentReports(uid, isAdmin).toSafeStateFlow("Failed to load reports.")

    val appUpdateState: StateFlow<DataUiState<AppUpdateConfig?>> =
        repository.observeAppUpdateConfig(uid).toSafeStateFlow("Failed to check app updates.")

    val generatedLevelsState: StateFlow<DataUiState<List<GeneratedLevelRecord>>> =
        repository.observeGeneratedLevels(uid).toSafeStateFlow("Failed to load generated levels.")

    val notificationHistoryState: StateFlow<DataUiState<List<NotificationHistoryEntry>>> =
        if (isAdmin) {
            repository.observeNotificationHistory(uid).toSafeStateFlow("Failed to load notification history.")
        } else {
            MutableStateFlow(DataUiState.Success(emptyList()))
        }

    val adminNotificationCampaignsState: StateFlow<DataUiState<List<AdminNotificationCampaign>>> =
        repository.observeAdminNotificationCampaigns(uid).toSafeStateFlow("Failed to load campaigns.")

    private val _localNotifHistory = MutableStateFlow<List<LocalNotifHistoryItem>>(emptyList())
    val localNotifHistory: StateFlow<List<LocalNotifHistoryItem>> = _localNotifHistory.asStateFlow()

    private val _aiNotifQueue = MutableStateFlow<List<GeneratedCoachNotification>>(emptyList())
    val aiNotifQueue: StateFlow<List<GeneratedCoachNotification>> = _aiNotifQueue.asStateFlow()

    private val _isRefreshingAiQueue = MutableStateFlow(false)
    val isRefreshingAiQueue: StateFlow<Boolean> = _isRefreshingAiQueue.asStateFlow()

    private val _aiQueueNotice = MutableStateFlow<String?>(null)
    val aiQueueNotice: StateFlow<String?> = _aiQueueNotice.asStateFlow()

    private val _aiQueueErrorDetails = MutableStateFlow<String?>(null)
    val aiQueueErrorDetails: StateFlow<String?> = _aiQueueErrorDetails.asStateFlow()

    private val _isRunningAppCheckCheck = MutableStateFlow(false)
    val isRunningAppCheckCheck: StateFlow<Boolean> = _isRunningAppCheckCheck.asStateFlow()

    val mergedNotificationHistory: StateFlow<List<LocalNotifHistoryItem>> = combine(
        notificationHistoryState,
        _localNotifHistory
    ) { remoteState, localItems ->
        val remoteItems = (remoteState as? DataUiState.Success)?.data.orEmpty().map { e ->
            LocalNotifHistoryItem(
                notificationId = e.notificationId.ifBlank { e.id },
                category = e.category,
                title = e.title,
                body = e.body,
                rationale = e.rationale,
                targetRoute = e.targetRoute,
                status = e.status,
                source = e.source,
                aiModel = e.aiModel,
                dedupeKey = e.dedupeKey,
                scheduledForMs = e.scheduledForMs,
                deliveredAtMs = e.deliveredAtMs,
                openedAtMs = e.openedAtMs,
                createdAtMs = e.createdAt?.toDate()?.time ?: e.deliveredAtMs.takeIf { it > 0L } ?: e.scheduledForMs
            )
        }
        val byId = LinkedHashMap<String, LocalNotifHistoryItem>()
        (localItems + remoteItems).sortedByDescending { it.createdAtMs }.forEach { item ->
            val existing = byId[item.notificationId]
            if (existing == null || (existing.status != "opened" && item.status == "opened")) {
                byId[item.notificationId] = item
            }
        }
        byId.values.sortedByDescending { it.createdAtMs }.take(80)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val unreadNotificationsCount: StateFlow<Int> = mergedNotificationHistory
        .map { list -> list.count { it.status == "delivered" } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    val allLevels: StateFlow<List<CourseLevel>> = generatedLevelsState
        .map { state ->
            val extras = (state as? DataUiState.Success)?.data.orEmpty().map { it.toCourseLevel() }
            (CurriculumCatalog.levels + extras)
                .distinctBy { it.index }
                .sortedBy { it.index }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CurriculumCatalog.levels)

    val allLessonsMerged: StateFlow<List<Lesson>> = generatedLevelsState
        .map { state ->
            val builtInLevelIndices = CurriculumCatalog.levels.map { it.index }.toSet()
            val extras = (state as? DataUiState.Success)?.data.orEmpty()
                .filter { it.levelIndex.toInt() !in builtInLevelIndices }
                .flatMap { it.parseLessons() }
            (CurriculumCatalog.allLessons + extras).distinctBy { it.id }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CurriculumCatalog.allLessons)

    private val aiGenerator by lazy { GeminiTutorRepository() }

    private val _isGeneratingLevel = MutableStateFlow(false)
    val isGeneratingLevel: StateFlow<Boolean> = _isGeneratingLevel.asStateFlow()

    private val _isCheckingUpdate = MutableStateFlow(false)
    val isCheckingUpdate: StateFlow<Boolean> = _isCheckingUpdate.asStateFlow()

    private val _githubReleaseConfig = MutableStateFlow<AppUpdateConfig?>(null)
    private val _apkDownloadState = MutableStateFlow<ApkDownloadState>(ApkDownloadState.Idle)
    val apkDownloadState: StateFlow<ApkDownloadState> = _apkDownloadState.asStateFlow()
    private var apkDownloadJob: kotlinx.coroutines.Job? = null

    val effectiveUpdateConfig: StateFlow<AppUpdateConfig?> = combine(
        _githubReleaseConfig,
        appUpdateState
    ) { gh, fsState ->
        val fs = (fsState as? DataUiState.Success)?.data
        AppUpdateManager.mergeUpdateConfigs(gh, fs)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeCircleState: StateFlow<DataUiState<StudyCircle?>> = profileState
        .map { (it as? DataUiState.Success)?.data?.studyCircleCode }
        .flatMapLatest { code ->
            if (code.isNullOrBlank()) flowOf(null)
            else repository.observeStudyCircle(uid, code)
        }
        .toSafeStateFlow("Failed to load study circle.")

    @OptIn(ExperimentalCoroutinesApi::class)
    val circleMembersState: StateFlow<DataUiState<List<StudyCircleMember>>> = profileState
        .map { (it as? DataUiState.Success)?.data?.studyCircleCode }
        .flatMapLatest { code ->
            if (code.isNullOrBlank()) flowOf(emptyList())
            else repository.observeStudyCircleMembers(uid, code)
        }
        .toSafeStateFlow("Failed to load circle members.")

    val dailyChallenges: StateFlow<List<DailyChallenge>> = combine(
        profileState,
        xpTransactionsState
    ) { profState, txState ->
        val profile = (profState as? DataUiState.Success)?.data
        val today = DateUtils.todayKey()
        val dailyXp = if (profile?.dailyXpDate == today) profile.dailyXpToday.toInt() else 0
        val txToday = ((txState as? DataUiState.Success)?.data ?: emptyList()).filter { it.dateKey == today }
        val lessonsToday = txToday.count { it.source == "lesson" }
        val wordsToday = txToday.count { it.source == "vocab" }
        listOf(
            DailyChallenge("dc_xp", "Earn 30 XP today", "આજે 30 XP મેળવો", 30, dailyXp.coerceAtMost(30), 20, "learn"),
            DailyChallenge("dc_lesson", "Complete 1 lesson", "આજે 1 પાઠ પૂર્ણ કરો", 1, lessonsToday.coerceAtMost(1), 25, "learn"),
            DailyChallenge("dc_vocab", "Practice 3 words", "3 નવા શબ્દોનો અભ્યાસ", 3, wordsToday.coerceAtMost(3), 15, "vocab")
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val startupExceptionHandler = CoroutineExceptionHandler { _, error ->
        if (error !is CancellationException) {
            _toastMessage.value = error.message ?: "Something went wrong while starting."
        }
    }

    init {
        viewModelScope.launch(startupExceptionHandler) {
            try {
                repository.ensureInitialProfile().onFailure {
                    _toastMessage.value = it.message ?: "Could not initialize profile."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _toastMessage.value = e.message ?: "Could not initialize profile."
            }
        }
        // Always auto-check GitHub Releases directly on launch with no admin step needed.
        runCatching { checkForUpdates(manual = false) }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun clearCelebration() {
        _celebrationBadge.value = null
    }

    fun currentProfile(): UserProfile? =
        (profileState.value as? DataUiState.Success)?.data

    fun completedLessonMap(): Map<String, LessonProgress> =
        ((lessonProgressState.value as? DataUiState.Success)?.data ?: emptyList())
            .associateBy { it.lessonId }

    fun savedWordMap(): Map<String, SavedWord> =
        ((savedWordsState.value as? DataUiState.Success)?.data ?: emptyList())
            .associateBy { it.wordId }

    fun nextRecommendedLesson(): Lesson {
        val completed = completedLessonMap().filterValues { it.completed }.keys
        val level = currentProfile()?.currentLevel?.toInt() ?: 0
        return CurriculumCatalog.allLessons.firstOrNull { it.levelIndex >= level && it.id !in completed }
            ?: CurriculumCatalog.allLessons.firstOrNull { it.id !in completed }
            ?: CurriculumCatalog.allLessons.first()
    }

    fun completeOnboarding(
        displayName: String,
        preferredLanguage: String,
        ageGroup: String?,
        proficiencyLevel: Int,
        learningGoal: String,
        dailyTargetMinutes: Int,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            repository.completeOnboarding(
                displayName, preferredLanguage, ageGroup,
                proficiencyLevel, learningGoal, dailyTargetMinutes
            ).onSuccess {
                _toastMessage.value = "સ્વાગત છે! Your journey begins."
                onDone()
            }.onFailure {
                _toastMessage.value = it.message ?: "Could not save onboarding."
            }
        }
    }

    fun updateSettings(
        displayName: String? = null,
        preferredLanguage: String? = null,
        dailyTargetMinutes: Int? = null,
        darkTheme: Boolean? = null,
        soundEffects: Boolean? = null,
        gujaratiHints: Boolean? = null,
        avatarEmoji: String? = null
    ) {
        viewModelScope.launch {
            repository.updateSettings(
                displayName, preferredLanguage, dailyTargetMinutes,
                darkTheme, soundEffects, gujaratiHints, avatarEmoji
            ).onFailure {
                _toastMessage.value = it.message ?: "Failed to update settings."
            }
        }
    }

    fun consumeHeart() {
        val profile = currentProfile() ?: return
        if (profile.hearts <= 0) return
        viewModelScope.launch {
            repository.consumeHeart(profile.hearts)
        }
    }

    fun refillHearts() {
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            repository.refillHearts(profile).onSuccess {
                _toastMessage.value = "Hearts refilled to 5! Keep practicing ❤️"
            }
        }
    }

    fun finishLesson(lesson: Lesson, correctCount: Int, totalCount: Int, onDone: (Int) -> Unit) {
        val profile = currentProfile() ?: return
        val existing = completedLessonMap()[lesson.id]
        val score = if (totalCount > 0) ((correctCount * 100) / totalCount).coerceIn(0, 100) else 100
        val perfect = correctCount == totalCount && totalCount > 0
        val xpAwarded = lesson.xpReward + (if (perfect) 15 else 0) + (correctCount * 2)
        val doneIdsAfter = completedLessonMap().filterValues { it.completed }.keys + lesson.id
        val lessonsInCurrentLevel = allLessonsMerged.value.filter { it.levelIndex == lesson.levelIndex }
        val completedThisLevel = lessonsInCurrentLevel.isNotEmpty() && lessonsInCurrentLevel.all { it.id in doneIdsAfter }
        viewModelScope.launch {
            repository.recordLessonCompletion(
                profile = profile,
                lessonId = lesson.id,
                levelIndex = lesson.levelIndex,
                score = score,
                xpEarned = xpAwarded,
                perfect = perfect,
                wasAlreadyCompleted = existing?.completed == true,
                existingAttempts = existing?.attempts ?: 0L,
                levelCompleted = completedThisLevel
            ).onSuccess { unlockedLevel ->
                if (unlockedLevel > profile.currentLevel) {
                    _toastMessage.value = "Level $unlockedLevel unlocked! Keep climbing 🚀"
                }
                checkAndUnlockAchievements(
                    lessonsCompleted = profile.lessonsCompleted + if (existing?.completed == true) 0 else 1,
                    wordsLearned = profile.wordsLearned,
                    streak = maxOf(profile.streakDays, 1L),
                    totalXp = profile.xp + xpAwarded,
                    levelReached = maxOf(profile.currentLevel, unlockedLevel),
                    perfectCount = (((lessonProgressState.value as? DataUiState.Success)?.data ?: emptyList())
                        .count { it.perfect } + if (perfect && existing?.perfect != true) 1 else 0).toLong()
                )
                val highestLevel = allLevels.value.maxOfOrNull { it.index } ?: 9
                if (lesson.levelIndex >= highestLevel && highestLevel < 100 && completedThisLevel) {
                    generateNextAdvancingLevel()
                }
                onDone(xpAwarded)
            }.onFailure {
                _toastMessage.value = it.message ?: "Failed to save lesson progress."
                onDone(xpAwarded)
            }
        }
    }

    fun toggleFavourite(word: VocabWord) {
        val profile = currentProfile() ?: return
        val existing = savedWordMap()[word.id]
        viewModelScope.launch {
            repository.toggleWordFavourite(profile, word, existing).onFailure {
                _toastMessage.value = it.message ?: "Could not save word."
            }
        }
    }

    fun reviewWord(word: VocabWord, quality: Int) {
        val profile = currentProfile() ?: return
        val existing = savedWordMap()[word.id]
        viewModelScope.launch {
            repository.recordWordReview(profile, word, existing, quality).onSuccess {
                _toastMessage.value = if (existing == null) "+5 XP! Word saved for revision." else "Revision updated!"
            }.onFailure {
                _toastMessage.value = it.message ?: "Could not record review."
            }
        }
    }

    fun recordAssessment(
        type: String, levelIndex: Int, score: Int, passed: Boolean,
        correctCount: Int, totalCount: Int, weakAreas: List<String>
    ) {
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            repository.recordAssessment(
                profile, type, levelIndex, score, passed, correctCount, totalCount, weakAreas
            ).onSuccess {
                _toastMessage.value = if (passed) "🎉 Assessment passed! +40 XP" else "Keep practicing! +15 XP"
            }.onFailure {
                _toastMessage.value = it.message ?: "Failed to save assessment."
            }
        }
    }

    fun awardSpeakingXp() {
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            repository.grantActivityXp(profile, 15L, "speaking", "Speaking practice session")
                .onSuccess { _toastMessage.value = "Great speaking! +15 XP & +5 Gems" }
        }
    }

    fun awardClinicXp() {
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            repository.grantActivityXp(profile, 20L, "clinic", "Mistakes Clinic drill")
                .onSuccess { _toastMessage.value = "Mistake mastered! +20 XP & +5 Gems" }
        }
    }

    fun awardStoryXp(storyTitle: String) {
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            repository.grantActivityXp(profile, 25L, "story", "Read story: $storyTitle")
                .onSuccess { _toastMessage.value = "Story complete! +25 XP & +5 Gems" }
        }
    }

    fun awardRoleplayXp(scenarioTitle: String) {
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            repository.grantActivityXp(profile, 20L, "roleplay", "Roleplay: $scenarioTitle")
                .onSuccess { _toastMessage.value = "Awesome dialogue! +20 XP & +5 Gems" }
        }
    }

    fun awardActivityXpWithQueue(context: Context, amount: Long, source: String, description: String) {
        val safeXp = amount.coerceIn(1L, 200L)
        val profile = currentProfile()
        if (profile == null || !LocalLearningStore.isOnline(context)) {
            LocalLearningStore.enqueueOfflineXp(context, safeXp, source, description)
            _toastMessage.value = "Saved offline: +$safeXp XP queued to sync!"
            return
        }
        viewModelScope.launch {
            repository.grantActivityXp(profile, safeXp, source, description)
                .onSuccess { _toastMessage.value = "$description (+$safeXp XP)" }
                .onFailure {
                    LocalLearningStore.enqueueOfflineXp(context, safeXp, source, description)
                    _toastMessage.value = "Saved offline: +$safeXp XP queued to sync!"
                }
        }
    }

    fun flushOfflineSyncQueue(context: Context) {
        val profile = currentProfile() ?: return
        if (!LocalLearningStore.isOnline(context)) return
        val queued = LocalLearningStore.getSyncQueue(context)
        if (queued.isEmpty()) return
        viewModelScope.launch {
            val syncedIds = mutableSetOf<String>()
            var totalXp = 0L
            for (item in queued) {
                val res = repository.grantActivityXp(profile, item.xp, item.source, item.description)
                if (res.isSuccess) {
                    syncedIds.add(item.id)
                    totalXp += item.xp
                }
            }
            if (syncedIds.isNotEmpty()) {
                LocalLearningStore.removeFromQueue(context, syncedIds)
                _toastMessage.value = "Synced ${syncedIds.size} offline activit${if (syncedIds.size == 1) "y" else "ies"} (+$totalXp XP)!"
            }
        }
    }

    fun purchaseShopItem(item: ShopItemDef) {
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            repository.purchaseShopItem(profile, item)
                .onSuccess { msg -> _toastMessage.value = msg }
                .onFailure { _toastMessage.value = it.message ?: "Purchase failed." }
        }
    }

    fun equipFrame(frameId: String) {
        viewModelScope.launch {
            repository.equipFrame(frameId)
                .onSuccess { _toastMessage.value = "Avatar frame updated!" }
        }
    }

    fun updateFontScale(scale: String) {
        viewModelScope.launch {
            repository.updateFontScale(scale)
                .onSuccess { _toastMessage.value = "Text size updated!" }
        }
    }

    fun updateReminderSettings(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.updateReminderSettings(enabled, hour, minute)
                .onSuccess {
                    _toastMessage.value = if (enabled) "Daily reminder scheduled!" else "Daily reminder turned off."
                }
        }
    }

    fun acknowledgeChangelog(version: String) {
        val clean = com.example.core.ChangelogManager.sanitizeVersionForFirestore(version)
        if (clean.isEmpty()) return
        _dismissedChangelogVersion.value = clean
        viewModelScope.launch {
            repository.acknowledgeChangelogVersion(clean)
        }
    }

    fun updateNotificationPreferences(
        context: Context,
        releases: Boolean,
        announcements: Boolean,
        features: Boolean
    ) {
        val currentSettings = SmartNotificationScheduler.getSettings(context)
        updateSmartNotificationSettings(
            context = context,
            settings = currentSettings.copy(
                releases = releases,
                announcements = announcements,
                features = features
            )
        )
    }

    fun updateSmartNotificationSettings(context: Context, settings: SmartNotifSettings) {
        SmartNotificationScheduler.saveSettings(context, settings)
        SmartNotificationScheduler.scheduleNextSmartCoachAlert(context, settings)
        viewModelScope.launch {
            val syncRes = PushNotificationManager.syncTokenAndTopics(
                context = context,
                uid = uid,
                preferences = settings.toPushPreferences()
            )
            repository.updateSmartNotificationSettings(settings)
                .onSuccess {
                    _toastMessage.value = if (syncRes.isSuccess) {
                        "Notification preferences updated."
                    } else {
                        "Preferences saved. Push sync will retry automatically."
                    }
                }
                .onFailure {
                    _toastMessage.value = it.message ?: "Could not save notification preferences."
                }
        }
    }

    fun reloadLocalNotificationState(context: Context) {
        if (!isAdmin) return
        _localNotifHistory.value = SmartNotificationScheduler.getHistory(context)
        _aiNotifQueue.value = SmartNotificationScheduler.getCachedQueue(context)
    }

    fun refreshAiNotificationQueue(context: Context, forceRefresh: Boolean = false) {
        if (!isAdmin) return
        val profile = currentProfile() ?: return
        if (_isRefreshingAiQueue.value) return
        val settings = SmartNotifSettings.fromProfile(profile)
        val learnedHour = SmartNotificationScheduler.learnedPreferredStudyHour(
            context,
            settings.preferredStudyHour,
            settings
        )
        val completedIds = completedLessonMap().filterValues { it.completed }.keys
        val nextLesson = allLessonsMerged.value.firstOrNull {
            it.levelIndex >= profile.currentLevel.toInt() && it.id !in completedIds
        } ?: allLessonsMerged.value.firstOrNull { it.id !in completedIds }

        val snapshot = AiNotificationEngine.buildLearnerSnapshot(
            profile = profile,
            lessonProgress = (lessonProgressState.value as? DataUiState.Success)?.data.orEmpty(),
            savedWords = (savedWordsState.value as? DataUiState.Success)?.data.orEmpty(),
            xpTransactions = (xpTransactionsState.value as? DataUiState.Success)?.data.orEmpty(),
            assessments = (assessmentsState.value as? DataUiState.Success)?.data.orEmpty(),
            nextLesson = nextLesson,
            learnedPreferredHour = learnedHour,
            recentTitles = SmartNotificationScheduler.recentTitles(context)
        )

        viewModelScope.launch {
            _isRefreshingAiQueue.value = true
            _aiQueueNotice.value = null
            _aiQueueErrorDetails.value = null
            try {
                val result = AiNotificationEngine.generateOrGetBatch(
                    context = context,
                    snapshot = snapshot,
                    settings = settings,
                    forceRefresh = forceRefresh
                )
                _aiNotifQueue.value = result.notifications
                _localNotifHistory.value = SmartNotificationScheduler.getHistory(context)
                SmartNotificationScheduler.scheduleNextSmartCoachAlert(context, settings.copy(preferredStudyHour = learnedHour))
                _aiQueueErrorDetails.value = result.errorDetails
                _aiQueueNotice.value = when {
                    result.fromCache -> "Using today's cached personalized queue to save cost."
                    result.usedAi -> "Fresh personalized coach messages generated with ${result.modelName}."
                    result.errorMessage != null -> result.errorMessage
                    else -> "Saved safe fallback reminders."
                }
            } finally {
                _isRefreshingAiQueue.value = false
            }
        }
    }

    fun runLiveAppCheckDiagnostic(context: Context) {
        if (_isRunningAppCheckCheck.value) return
        viewModelScope.launch {
            _isRunningAppCheckCheck.value = true
            try {
                val report = com.example.core.buildAppCheckDiagnosticReport(
                    context = context,
                    triggerError = null,
                    featureLabel = "Live App Check Probe (Notifications)"
                )
                _aiQueueErrorDetails.value = report
                if (_aiQueueNotice.value.isNullOrBlank()) {
                    _aiQueueNotice.value = if ("Token Probe: OK" in report) {
                        "App Check token probe succeeded locally."
                    } else {
                        "App Check diagnostic found an issue."
                    }
                }
            } catch (e: Exception) {
                _aiQueueErrorDetails.value = "Diagnostic failed: ${com.example.core.formatExceptionChain(e)}"
            } finally {
                _isRunningAppCheckCheck.value = false
            }
        }
    }

    fun sendAiCoachPreview(
        context: Context,
        preferredCategory: CoachNotificationCategory? = null
    ) {
        if (!isAdmin) return
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            if (_aiNotifQueue.value.isEmpty() && SmartNotificationScheduler.getCachedQueue(context).isEmpty()) {
                val settings = SmartNotifSettings.fromProfile(profile)
                val learnedHour = SmartNotificationScheduler.learnedPreferredStudyHour(context, settings.preferredStudyHour, settings)
                val completedIds = completedLessonMap().filterValues { it.completed }.keys
                val nextLesson = allLessonsMerged.value.firstOrNull {
                    it.levelIndex >= profile.currentLevel.toInt() && it.id !in completedIds
                } ?: allLessonsMerged.value.firstOrNull { it.id !in completedIds }
                val snapshot = AiNotificationEngine.buildLearnerSnapshot(
                    profile = profile,
                    lessonProgress = (lessonProgressState.value as? DataUiState.Success)?.data.orEmpty(),
                    savedWords = (savedWordsState.value as? DataUiState.Success)?.data.orEmpty(),
                    xpTransactions = (xpTransactionsState.value as? DataUiState.Success)?.data.orEmpty(),
                    assessments = (assessmentsState.value as? DataUiState.Success)?.data.orEmpty(),
                    nextLesson = nextLesson,
                    learnedPreferredHour = learnedHour,
                    recentTitles = SmartNotificationScheduler.recentTitles(context)
                )
                _isRefreshingAiQueue.value = true
                try {
                    val res = AiNotificationEngine.generateOrGetBatch(context, snapshot, settings, forceRefresh = false)
                    _aiNotifQueue.value = res.notifications
                } finally {
                    _isRefreshingAiQueue.value = false
                }
            }
            val posted = SmartNotificationScheduler.deliverNextQueuedCoachNotification(
                context = context,
                forcePreview = true,
                preferredCategory = preferredCategory
            )
            reloadLocalNotificationState(context)
            _toastMessage.value = if (posted) {
                "Personalized coach preview sent! Tap it to jump right in."
            } else {
                "Enable notifications in Android Settings to preview alerts."
            }
        }
    }

    fun triggerMilestoneNotificationIfEligible(context: Context, streakDays: Long, lessonsCompleted: Long) {
        if (!isAdmin) return
        val profile = currentProfile() ?: return
        val settings = SmartNotifSettings.fromProfile(profile)
        val milestone = AiNotificationEngine.buildMilestoneCelebrationIfEligible(
            streakDays = streakDays,
            lessonsCompleted = lessonsCompleted,
            settings = settings
        ) ?: return
        SmartNotificationScheduler.deliverCoachNotification(context, milestone, settings, forcePreview = false)
        reloadLocalNotificationState(context)
    }

    fun markNotificationOpened(context: Context, notificationId: String) {
        if (!isAdmin) return
        SmartNotificationScheduler.markHistoryOpened(context, notificationId)
        _localNotifHistory.value = SmartNotificationScheduler.getHistory(context)
    }

    fun markAllNotificationsRead(context: Context) {
        if (!isAdmin) return
        SmartNotificationScheduler.markAllHistoryRead(context)
        _localNotifHistory.value = SmartNotificationScheduler.getHistory(context)
        _toastMessage.value = "All notifications marked as read."
    }

    fun clearNotificationHistory(context: Context) {
        if (!isAdmin) return
        SmartNotificationScheduler.clearHistory(context)
        _localNotifHistory.value = emptyList()
        viewModelScope.launch {
            repository.clearNotificationHistory()
            _toastMessage.value = "Notification history cleared."
        }
    }

    fun createCircle(name: String) {
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            repository.createStudyCircle(profile, name)
                .onSuccess { code -> _toastMessage.value = "Circle created! Share code: $code" }
                .onFailure { _toastMessage.value = it.message ?: "Could not create circle." }
        }
    }

    fun joinCircle(code: String) {
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            repository.joinStudyCircle(profile, code)
                .onSuccess { c -> _toastMessage.value = "Joined circle $c!" }
                .onFailure { _toastMessage.value = it.message ?: "Could not join circle." }
        }
    }

    fun leaveCircle() {
        val code = currentProfile()?.studyCircleCode ?: return
        viewModelScope.launch {
            repository.leaveStudyCircle(code)
                .onSuccess { _toastMessage.value = "Left study circle." }
        }
    }

    fun cheerMember(member: StudyCircleMember) {
        val code = currentProfile()?.studyCircleCode ?: return
        viewModelScope.launch {
            repository.cheerCircleMember(code, member.userId, member.cheers)
                .onSuccess { _toastMessage.value = "Sent a cheer to ${member.displayName}! 🎉" }
        }
    }

    fun reportContent(contentType: String, contentId: String, reason: String) {
        viewModelScope.launch {
            repository.submitContentReport(contentType, contentId, reason)
                .onSuccess { _toastMessage.value = "Report submitted for review. આભાર!" }
                .onFailure { _toastMessage.value = it.message ?: "Could not submit report." }
        }
    }

    fun addOverride(
        kind: String, title: String, gujaratiTitle: String,
        levelIndex: Int, body: String, gujaratiBody: String
    ) {
        if (!isCurrentUserAdmin()) {
            _toastMessage.value = "Access denied: Admin Studio is only for patelhet.0507@gmail.com."
            return
        }
        viewModelScope.launch {
            repository.createCurriculumOverride(kind, title, gujaratiTitle, levelIndex, body, gujaratiBody)
                .onSuccess { _toastMessage.value = "Published to all learners!" }
                .onFailure { _toastMessage.value = it.message ?: "Failed to publish." }
        }
    }

    fun deleteOverride(id: String) {
        if (!isCurrentUserAdmin()) {
            _toastMessage.value = "Access denied: Admin Studio is only for patelhet.0507@gmail.com."
            return
        }
        viewModelScope.launch {
            repository.deleteCurriculumOverride(id)
                .onSuccess { _toastMessage.value = "Removed item." }
                .onFailure { _toastMessage.value = it.message ?: "Failed to delete." }
        }
    }

    fun resolveReport(id: String) {
        if (!isCurrentUserAdmin()) {
            _toastMessage.value = "Access denied: Admin Studio is only for patelhet.0507@gmail.com."
            return
        }
        viewModelScope.launch {
            repository.resolveContentReport(id)
                .onSuccess { _toastMessage.value = "Marked resolved." }
                .onFailure { _toastMessage.value = it.message ?: "Failed to resolve." }
        }
    }

    fun checkForUpdates(
        context: Context? = null,
        manual: Boolean = true,
        onResult: (AppUpdateConfig?) -> Unit = {}
    ) {
        if (_isCheckingUpdate.value) return
        viewModelScope.launch {
            _isCheckingUpdate.value = true
            var ghErr: Throwable? = null
            val ghConfig = GitHubReleaseUpdater.fetchLatestRelease(context)
                .onFailure { ghErr = it }
                .getOrNull()
            if (ghConfig != null) {
                _githubReleaseConfig.value = ghConfig
            }

            var fsErr: Throwable? = null
            val fsConfig = repository.fetchLatestAppUpdate()
                .onFailure { fsErr = it }
                .getOrNull()

            val merged = AppUpdateManager.mergeUpdateConfigs(
                ghConfig ?: _githubReleaseConfig.value,
                fsConfig ?: (appUpdateState.value as? DataUiState.Success)?.data
            )

            if (merged == null && manual) {
                val msg = ghErr?.message ?: fsErr?.message
                if (msg != null) {
                    _toastMessage.value = msg
                } else {
                    _toastMessage.value = "No releases published on GitHub yet."
                }
            } else if (manual && merged != null && !AppUpdateManager.isBuildUpdateAvailable(merged)) {
                _toastMessage.value = "You're on the latest version (v${AppUpdateManager.installedVersionName})."
            }

            if (context != null && merged != null && AppUpdateManager.isBuildUpdateAvailable(merged)) {
                syncCachedApkState(context, merged)
            }

            onResult(merged)
            _isCheckingUpdate.value = false
        }
    }

    fun syncCachedApkState(context: Context, config: AppUpdateConfig) {
        if (_apkDownloadState.value is ApkDownloadState.Downloading ||
            _apkDownloadState.value is ApkDownloadState.Verifying
        ) return
        val cached = GitHubReleaseUpdater.getCachedApkIfValid(context, config.latestVersionName)
        if (cached != null) {
            _apkDownloadState.value = if (GitHubReleaseUpdater.canInstallPackages(context)) {
                ApkDownloadState.ReadyToInstall(cached, config.latestVersionName, cached.length())
            } else {
                ApkDownloadState.NeedsInstallPermission(cached, config.latestVersionName, cached.length())
            }
        }
    }

    fun startApkDownloadAndInstall(
        context: Context,
        config: AppUpdateConfig,
        forceRedownload: Boolean = false
    ) {
        val url = config.downloadUrl.trim()
        if (!GitHubReleaseUpdater.isDirectApkUrl(url)) {
            val targetUrl = if (AppUpdateManager.hasPublicDownloadUrl(url)) {
                url
            } else {
                GitHubReleaseUpdater.RELEASES_PAGE_URL
            }
            if (!AppUpdateManager.openReleaseUrl(context, targetUrl)) {
                _apkDownloadState.value = ApkDownloadState.Error("Could not open your browser to download the update.")
            }
            return
        }
        val current = _apkDownloadState.value
        if (current is ApkDownloadState.Downloading || current is ApkDownloadState.Verifying) return

        apkDownloadJob?.cancel()
        apkDownloadJob = viewModelScope.launch {
            val result = GitHubReleaseUpdater.downloadApk(
                context = context,
                downloadUrl = url,
                versionName = config.latestVersionName,
                forceRedownload = forceRedownload,
                onProgress = { state -> _apkDownloadState.value = state }
            )
            result.onSuccess { file ->
                if (GitHubReleaseUpdater.canInstallPackages(context)) {
                    handleInstallResult(GitHubReleaseUpdater.launchInstallApk(context, file))
                }
            }
        }
    }

    fun cancelApkDownload() {
        apkDownloadJob?.cancel()
        apkDownloadJob = null
        _apkDownloadState.value = ApkDownloadState.Idle
        _toastMessage.value = "Update download cancelled."
    }

    fun openInstallPermissionSettings(context: Context) {
        if (!GitHubReleaseUpdater.openInstallPermissionSettings(context)) {
            _toastMessage.value = "Open Settings → Apps → English Yatra → Install unknown apps."
        }
    }

    fun launchPendingInstall(context: Context) {
        val state = _apkDownloadState.value
        val (file, version) = when (state) {
            is ApkDownloadState.ReadyToInstall -> state.apkFile to state.versionName
            is ApkDownloadState.NeedsInstallPermission -> state.apkFile to state.versionName
            else -> return
        }
        if (!GitHubReleaseUpdater.canInstallPackages(context)) {
            _apkDownloadState.value = ApkDownloadState.NeedsInstallPermission(file, version, file.length())
            openInstallPermissionSettings(context)
            return
        }
        _apkDownloadState.value = ApkDownloadState.ReadyToInstall(file, version, file.length())
        handleInstallResult(GitHubReleaseUpdater.launchInstallApk(context, file))
    }

    private fun handleInstallResult(result: InstallLaunchResult) {
        when (result) {
            InstallLaunchResult.Launched -> {
                _toastMessage.value = "Opening Android installer..."
            }
            InstallLaunchResult.NeedsPermission -> {
                val cur = _apkDownloadState.value
                if (cur is ApkDownloadState.ReadyToInstall) {
                    _apkDownloadState.value = ApkDownloadState.NeedsInstallPermission(
                        cur.apkFile,
                        cur.versionName,
                        cur.fileSizeBytes
                    )
                }
                _toastMessage.value = "Allow \"Install unknown apps\" once to finish installing."
            }
            is InstallLaunchResult.InvalidPackage -> {
                _apkDownloadState.value = ApkDownloadState.Error(result.reason, isPackageInvalid = true)
            }
            is InstallLaunchResult.Failed -> {
                _apkDownloadState.value = ApkDownloadState.Error(result.reason)
            }
        }
    }

    fun resetApkDownloadState() {
        if (_apkDownloadState.value !is ApkDownloadState.Downloading &&
            _apkDownloadState.value !is ApkDownloadState.Verifying
        ) {
            _apkDownloadState.value = ApkDownloadState.Idle
        }
    }

    fun publishAppUpdate(
        latestVersionCode: Long,
        latestVersionName: String,
        title: String,
        titleGu: String,
        releaseNotesEn: String,
        releaseNotesGu: String,
        downloadUrl: String,
        forceUpdate: Boolean,
        contentRevision: Long
    ) {
        if (!isCurrentUserAdmin()) {
            _toastMessage.value = "Access denied: Admin Studio is only for patelhet.0507@gmail.com."
            return
        }
        viewModelScope.launch {
            repository.publishAppUpdate(
                latestVersionCode = latestVersionCode,
                latestVersionName = latestVersionName,
                title = title,
                titleGu = titleGu,
                releaseNotesEn = releaseNotesEn,
                releaseNotesGu = releaseNotesGu,
                downloadUrl = downloadUrl,
                forceUpdate = forceUpdate,
                contentRevision = contentRevision
            ).onSuccess {
                _toastMessage.value = "Update v$latestVersionName published live to all devices!"
            }.onFailure { err ->
                _toastMessage.value = err.message ?: "Failed to publish update."
            }
        }
    }

    fun publishAdminNotificationCampaign(
        title: String,
        message: String,
        imageUrl: String?,
        category: String,
        targetAudience: String,
        targetUserId: String?,
        targetRoute: String,
        status: String
    ) {
        if (!isAdmin) {
            _toastMessage.value = "Access denied: Admin Studio is only for patelhet.0507@gmail.com."
            return
        }
        viewModelScope.launch {
            repository.createAdminNotificationCampaign(
                title = title,
                message = message,
                imageUrl = imageUrl,
                category = category,
                targetAudience = targetAudience,
                targetUserId = targetUserId,
                targetRoute = targetRoute,
                status = status
            ).onSuccess {
                _toastMessage.value = if (status == "sent") {
                    "Broadcast published! All matching learners will receive it live."
                } else {
                    "Campaign saved as scheduled/draft."
                }
            }.onFailure { err ->
                _toastMessage.value = err.message ?: "Could not publish campaign."
            }
        }
    }

    fun publishAdminCampaignNow(campaignId: String) {
        if (!isAdmin) return
        viewModelScope.launch {
            repository.publishAdminNotificationCampaignNow(campaignId)
                .onSuccess { _toastMessage.value = "Campaign sent live to targeted learners!" }
                .onFailure { _toastMessage.value = it.message ?: "Could not send campaign." }
        }
    }

    fun deleteAdminNotificationCampaign(campaignId: String) {
        if (!isAdmin) return
        viewModelScope.launch {
            repository.deleteAdminNotificationCampaign(campaignId)
                .onSuccess { _toastMessage.value = "Campaign removed." }
                .onFailure { _toastMessage.value = it.message ?: "Could not delete campaign." }
        }
    }

    fun generateAdminNotificationAi(
        topicOrGoal: String,
        tone: String,
        category: String,
        onResult: (String, String) -> Unit
    ) {
        if (!isAdmin) return
        viewModelScope.launch {
            _toastMessage.value = "AI Assistant generating notification..."
            try {
                val model = com.google.firebase.Firebase.ai.generativeModel(
                    modelName = "gemini-3.5-flash-lite",
                    generationConfig = com.google.firebase.ai.type.generationConfig {
                        responseMimeType = "application/json"
                        responseSchema = com.google.firebase.ai.type.Schema.obj(
                            properties = mapOf(
                                "title" to com.google.firebase.ai.type.Schema.string(description = "Catchy push notification title under 50 chars."),
                                "message" to com.google.firebase.ai.type.Schema.string(description = "Engaging notification message under 150 chars.")
                            )
                        )
                        thinkingConfig = com.google.firebase.ai.type.thinkingConfig { thinkingLevel = com.google.firebase.ai.type.ThinkingLevel.MINIMAL }
                    }
                )
                val prompt = "Write an Android push notification for English Yatra about: '$topicOrGoal'. Tone: $tone. Category: $category. Keep title under 50 chars and message under 150 chars."
                val res = try {
                    model.generateContent(prompt)
                } catch (e: Exception) {
                    if (!isLikelyAppCheckError(e) || isNonRetryableAppCheckFailure(e)) throw e
                    val refreshed = refreshAppCheckToken(forceRefresh = true)
                    if (!refreshed) throw e
                    model.generateContent(prompt)
                }
                val json = org.json.JSONObject(res.text.orEmpty())
                val t = json.optString("title", "English Yatra Update").trim()
                val m = json.optString("message", topicOrGoal).trim()
                onResult(t, m)
                _toastMessage.value = "AI notification generated! Tap Send Immediately to broadcast."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _toastMessage.value = formatAiUserError(e, fallback = "AI generation failed.")
            }
        }
    }

    fun generateNextAdvancingLevel(onLevelReady: (Int) -> Unit = {}) {
        if (_isGeneratingLevel.value) return
        val currentLevels = allLevels.value
        val nextIndex = ((currentLevels.maxOfOrNull { it.index } ?: 9) + 1).coerceAtMost(100)
        val prevTitle = currentLevels.lastOrNull()?.title ?: "Near-Native Eloquence"
        val doneLessons = currentProfile()?.lessonsCompleted ?: 0L

        viewModelScope.launch {
            _isGeneratingLevel.value = true
            _toastMessage.value = "Creating Level $nextIndex tailored for you..."
            try {
                val record = aiGenerator.generateNextAdvancingLevel(
                    nextLevelIndex = nextIndex,
                    previousLevelTitle = prevTitle,
                    completedLessonsCount = doneLessons
                )
                repository.saveGeneratedLevel(record)
                    .onSuccess {
                        _toastMessage.value = "Level $nextIndex unlocked: ${record.title}! 🎉"
                        onLevelReady(nextIndex)
                    }
                    .onFailure { err ->
                        _toastMessage.value = err.message ?: "Could not save new level."
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _toastMessage.value = e.localizedMessage ?: "Could not generate Level $nextIndex. Please try again."
            } finally {
                _isGeneratingLevel.value = false
            }
        }
    }

    private suspend fun checkAndUnlockAchievements(
        lessonsCompleted: Long,
        wordsLearned: Long,
        streak: Long,
        totalXp: Long,
        levelReached: Long,
        perfectCount: Long
    ) {
        val unlockedIds = ((achievementsState.value as? DataUiState.Success)?.data ?: emptyList())
            .map { it.achievementId }.toSet()
        AssessmentsAndBadgesData.achievements.forEach { badge ->
            if (badge.id !in unlockedIds) {
                val met = when (badge.metric) {
                    AchievementMetric.LESSONS_COMPLETED -> lessonsCompleted >= badge.targetValue
                    AchievementMetric.WORDS_LEARNED -> wordsLearned >= badge.targetValue
                    AchievementMetric.STREAK_DAYS -> streak >= badge.targetValue
                    AchievementMetric.TOTAL_XP -> totalXp >= badge.targetValue
                    AchievementMetric.LEVEL_REACHED -> levelReached >= badge.targetValue
                    AchievementMetric.PERFECT_LESSONS -> perfectCount >= badge.targetValue
                }
                if (met) {
                    repository.unlockAchievement(badge.id, badge.title, badge.gujaratiTitle, badge.xpBonus)
                    _celebrationBadge.value = "${badge.emoji} ${badge.title} — ${badge.gujaratiTitle}"
                }
            }
        }
    }
}
