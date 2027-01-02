package com.example

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.ApkDownloadState
import com.example.core.AppUpdateManager
import com.example.core.ChangelogManager
import com.example.core.CrashGuard
import com.example.core.GitHubReleaseUpdater
import com.example.core.PushDestination
import com.example.core.PushNotificationManager
import com.example.core.ReminderManager
import com.example.core.SmartNotifSettings
import com.example.core.SmartNotificationScheduler
import com.example.core.configureAppCheck
import com.example.core.handleAppCheckNewIntent
import com.example.core.isCurrentUserAdmin
import com.example.core.signOut
import androidx.compose.runtime.produceState
import androidx.compose.runtime.withFrameNanos
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.model.Lesson
import com.example.data.repository.YatraRepository
import com.example.ui.components.AppLogoBadge
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.BrandOpeningOverlay
import com.example.ui.components.CelebrationParticleBurst
import com.example.ui.components.DimensionalTrophyMedallion
import com.example.ui.components.ErrorStateView
import com.example.ui.components.LoadingStateView
import com.example.ui.components.StreakLogoMood
import com.example.ui.components.WhatsNewDialog
import com.example.ui.components.YatraBottomNavBar
import com.example.ui.components.YatraModalDialog
import com.example.ui.components.YatraModalVariant
import com.example.ui.components.YatraSnackbarHost
import com.example.ui.components.YatraMotion
import com.example.ui.components.YatraNavItem
import com.example.ui.components.YatraNavRail
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.AssessmentsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CertificatesScreen
import com.example.ui.screens.ChangelogScreen
import com.example.ui.screens.CircleDuelScreen
import com.example.ui.screens.GoalTracksScreen
import com.example.ui.screens.GrammarLabScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LearningPathScreen
import com.example.ui.screens.LessonScreen
import com.example.ui.screens.LiveVoiceScreen
import com.example.ui.screens.MicroJournalScreen
import com.example.ui.screens.MistakesClinicScreen
import com.example.ui.screens.MockInterviewScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.NotificationHistoryScreen
import com.example.ui.screens.OfflinePacksScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PricingScreen
import com.example.ui.screens.RewardShopScreen
import com.example.ui.screens.RoleplayStudioScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShadowingLabScreen
import com.example.ui.screens.SmartToolsScreen
import com.example.ui.screens.SpeakingPracticeScreen
import com.example.ui.screens.StoriesScreen
import com.example.ui.screens.StudyCirclesScreen
import com.example.ui.screens.VocabularyScreen
import com.example.ui.theme.EnglishYatraTheme
import com.example.ui.theme.FredokaDisplay
import com.example.ui.viewmodel.AiTutorViewModel
import com.example.ui.viewmodel.DataUiState
import com.example.ui.viewmodel.SmartToolsViewModel
import com.example.ui.viewmodel.YatraViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

private val MAIN_TABS = listOf(
    YatraNavItem("home", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    YatraNavItem("learn", "Learn", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
    YatraNavItem("vocab", "Words", Icons.Rounded.Translate, Icons.Outlined.Translate),
    YatraNavItem("tutor", "Tutor", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    YatraNavItem("more", "More", Icons.Rounded.MoreHoriz, Icons.Outlined.MoreHoriz)
)

class MainActivity : ComponentActivity() {
    private val pendingPushDestination = MutableStateFlow<PushDestination?>(null)

    private fun capturePushIntent(intent: Intent?) {
        val destination = PushNotificationManager.extractDestinationFromIntent(intent) ?: return
        pendingPushDestination.value = destination
        PushNotificationManager.clearDestinationExtras(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        runCatching { CrashGuard.install(this) }
        // Must run BEFORE any Firebase service (Auth, Firestore, AI Logic) is accessed.
        runCatching { configureAppCheck(this, intent) }
        runCatching { capturePushIntent(intent) }
        runCatching { enableEdgeToEdge() }

        // Defer notification channel IPC off the UI thread so the first frame commits quickly.
        lifecycleScope.launch(Dispatchers.IO) {
            runCatching { ReminderManager.ensureChannels(applicationContext) }
            runCatching { PushNotificationManager.ensureChannels(applicationContext) }
        }

        setContent {
            val auth = remember { runCatching { Firebase.auth }.getOrNull() }
            if (auth == null) {
                EnglishYatraTheme(darkTheme = isSystemInDarkTheme()) {
                    ErrorStateView(
                        title = "Unable to start",
                        message = "App services could not initialize. Please close and reopen English Yatra.",
                        onRetry = { recreate() }
                    )
                }
                return@setContent
            }
            var currentUser by remember(auth) { mutableStateOf(auth.currentUser) }
            var showOpeningOverlay by remember { mutableStateOf(true) }
            // Let the lightweight BrandOpeningOverlay commit frame 0 before composing the heavy
            // screen tree beneath it, preventing SurfaceSyncGroup 1000ms timeouts on cold start.
            var composeUnderlay by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                withFrameNanos { }
                composeUnderlay = true
            }
            val pushDestination by pendingPushDestination.collectAsStateWithLifecycle()

            DisposableEffect(auth) {
                val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                    currentUser = firebaseAuth.currentUser
                }
                auth.addAuthStateListener(listener)
                onDispose { auth.removeAuthStateListener(listener) }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                if (composeUnderlay || !showOpeningOverlay) {
                    val user = currentUser
                    if (user == null) {
                        EnglishYatraTheme(darkTheme = isSystemInDarkTheme()) {
                            AuthScreen(onAuthSuccess = { currentUser = auth.currentUser })
                        }
                    } else {
                        key(user.uid) {
                            AuthenticatedYatraApp(
                                uid = user.uid,
                                fallbackDisplayName = user.displayName.orEmpty(),
                                pendingPushDestination = pushDestination,
                                onConsumePushDestination = { pendingPushDestination.value = null }
                            )
                        }
                    }
                }

                if (showOpeningOverlay) {
                    EnglishYatraTheme(darkTheme = isSystemInDarkTheme()) {
                        BrandOpeningOverlay(
                            onFinished = { showOpeningOverlay = false }
                        )
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        SmartNotificationScheduler.setAppInForeground(true)
    }

    override fun onStop() {
        SmartNotificationScheduler.setAppInForeground(false)
        super.onStop()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        runCatching { handleAppCheckNewIntent(this, intent) }
        runCatching { capturePushIntent(intent) }
    }
}

@Composable
private fun AuthenticatedYatraApp(
    uid: String,
    fallbackDisplayName: String,
    pendingPushDestination: PushDestination? = null,
    onConsumePushDestination: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { runCatching { CredentialManager.create(context) }.getOrNull() }

    val yatraViewModel: YatraViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer { YatraViewModel(uid, YatraRepository(context.applicationContext)) }
        }
    )
    val aiTutorViewModel: AiTutorViewModel = viewModel(
        key = "ai_$uid",
        factory = viewModelFactory {
            initializer { AiTutorViewModel() }
        }
    )
    val smartToolsViewModel: SmartToolsViewModel = viewModel(
        key = "smart_$uid",
        factory = viewModelFactory {
            initializer { SmartToolsViewModel() }
        }
    )

    val profileState by yatraViewModel.profileState.collectAsStateWithLifecycle()
    val lessonProgressState by yatraViewModel.lessonProgressState.collectAsStateWithLifecycle()
    val savedWordsState by yatraViewModel.savedWordsState.collectAsStateWithLifecycle()
    val xpTransactionsState by yatraViewModel.xpTransactionsState.collectAsStateWithLifecycle()
    val achievementsState by yatraViewModel.achievementsState.collectAsStateWithLifecycle()
    val assessmentsState by yatraViewModel.assessmentsState.collectAsStateWithLifecycle()
    val leaderboardState by yatraViewModel.leaderboardState.collectAsStateWithLifecycle()
    val overridesState by yatraViewModel.overridesState.collectAsStateWithLifecycle()
    val reportsState by yatraViewModel.reportsState.collectAsStateWithLifecycle()
    val activeCircleState by yatraViewModel.activeCircleState.collectAsStateWithLifecycle()
    val circleMembersState by yatraViewModel.circleMembersState.collectAsStateWithLifecycle()
    val effectiveUpdateConfig by yatraViewModel.effectiveUpdateConfig.collectAsStateWithLifecycle()
    val apkDownloadState by yatraViewModel.apkDownloadState.collectAsStateWithLifecycle()
    val isCheckingUpdate by yatraViewModel.isCheckingUpdate.collectAsStateWithLifecycle()
    val allLevels by yatraViewModel.allLevels.collectAsStateWithLifecycle()
    val allLessonsMerged by yatraViewModel.allLessonsMerged.collectAsStateWithLifecycle()
    val isGeneratingLevel by yatraViewModel.isGeneratingLevel.collectAsStateWithLifecycle()
    val dailyChallenges by yatraViewModel.dailyChallenges.collectAsStateWithLifecycle()
    val toastMessage by yatraViewModel.toastMessage.collectAsStateWithLifecycle()
    val celebrationBadge by yatraViewModel.celebrationBadge.collectAsStateWithLifecycle()
    val dismissedChangelogVersion by yatraViewModel.dismissedChangelogVersion.collectAsStateWithLifecycle()
    val mergedNotificationHistory by yatraViewModel.mergedNotificationHistory.collectAsStateWithLifecycle()
    val unreadNotificationsCount by yatraViewModel.unreadNotificationsCount.collectAsStateWithLifecycle()
    val aiNotifQueue by yatraViewModel.aiNotifQueue.collectAsStateWithLifecycle()
    val isRefreshingAiQueue by yatraViewModel.isRefreshingAiQueue.collectAsStateWithLifecycle()
    val aiQueueNotice by yatraViewModel.aiQueueNotice.collectAsStateWithLifecycle()
    val aiQueueErrorDetails by yatraViewModel.aiQueueErrorDetails.collectAsStateWithLifecycle()
    val isRunningAppCheckCheck by yatraViewModel.isRunningAppCheckCheck.collectAsStateWithLifecycle()
    val adminCampaignsState by yatraViewModel.adminNotificationCampaignsState.collectAsStateWithLifecycle()
    val adminCampaigns = (adminCampaignsState as? DataUiState.Success)?.data ?: emptyList()

    val changelogReleases by produceState(initialValue = emptyList(), context) {
        value = withContext(Dispatchers.IO) { ChangelogManager.loadReleases(context) }
    }
    val latestChangelogVersion = remember(changelogReleases) {
        ChangelogManager.latestVersion(changelogReleases) ?: AppUpdateManager.installedVersionName
    }

    val profile = (profileState as? DataUiState.Success)?.data
    val unseenReleases = remember(changelogReleases, profile?.lastSeenChangelogVersion, dismissedChangelogVersion) {
        ChangelogManager.unseenReleases(
            releases = changelogReleases,
            lastSeenVersion = profile?.lastSeenChangelogVersion,
            sessionDismissedVersion = dismissedChangelogVersion
        )
    }
    val hasUnseenChangelog = unseenReleases.isNotEmpty()
    val lessonProgress = (lessonProgressState as? DataUiState.Success)?.data ?: emptyList()
    val savedWords = (savedWordsState as? DataUiState.Success)?.data ?: emptyList()
    val xpTransactions = (xpTransactionsState as? DataUiState.Success)?.data ?: emptyList()
    val achievements = (achievementsState as? DataUiState.Success)?.data ?: emptyList()
    val assessments = (assessmentsState as? DataUiState.Success)?.data ?: emptyList()
    val leaderboard = (leaderboardState as? DataUiState.Success)?.data ?: emptyList()
    val overrides = (overridesState as? DataUiState.Success)?.data ?: emptyList()
    val reports = (reportsState as? DataUiState.Success)?.data ?: emptyList()
    val activeCircle = (activeCircleState as? DataUiState.Success)?.data
    val circleMembers = (circleMembersState as? DataUiState.Success)?.data ?: emptyList()
    val appUpdateConfig = effectiveUpdateConfig

    var showUpdateDialog by remember { mutableStateOf(false) }
    var autoPromptedKey by remember { mutableStateOf("") }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, apkDownloadState) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (apkDownloadState is ApkDownloadState.NeedsInstallPermission &&
                    GitHubReleaseUpdater.canInstallPackages(context)
                ) {
                    yatraViewModel.launchPendingInstall(context)
                } else {
                    val staleMs = System.currentTimeMillis() - AppUpdateManager.getLastCheckedMs(context)
                    if (staleMs > 15L * 60L * 1000L) {
                        yatraViewModel.checkForUpdates(context = context, manual = false) {
                            AppUpdateManager.recordCheckedNow(context)
                        }
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(
        appUpdateConfig?.id,
        appUpdateConfig?.latestVersionCode,
        appUpdateConfig?.latestVersionName,
        appUpdateConfig?.contentRevision,
        appUpdateConfig?.forceUpdate
    ) {
        val cfg = appUpdateConfig ?: return@LaunchedEffect
        val keyStr = "${cfg.id}:${cfg.latestVersionCode}:${cfg.latestVersionName}:${cfg.contentRevision}"
        if (keyStr != autoPromptedKey && AppUpdateManager.shouldShowUpdatePrompt(context, cfg)) {
            autoPromptedKey = keyStr
            showUpdateDialog = true
        }
    }

    var activeTab by remember { mutableStateOf("home") }
    var activeRoute by remember { mutableStateOf<String?>(null) }
    var activeLesson by remember { mutableStateOf<Lesson?>(null) }
    var assessmentLevelFilter by remember { mutableStateOf<Int?>(null) }

    // Predictable back behaviour: lesson → route → home tab → system exit.
    BackHandler(enabled = activeLesson != null || activeRoute != null || activeTab != "home") {
        when {
            activeLesson != null -> activeLesson = null
            activeRoute != null -> {
                assessmentLevelFilter = null
                activeRoute = null
            }
            else -> activeTab = "home"
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        yatraViewModel.clearToast()
    }

    var askedNotifOnce by remember(uid) { mutableStateOf(false) }
    val startupNotifPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val current = profile
            if (current != null) {
                ReminderManager.scheduleDailyReminder(
                    context,
                    current.reminderHour.toInt().coerceIn(0, 23),
                    current.reminderMinute.toInt().coerceIn(0, 59)
                )
                yatraViewModel.updateReminderSettings(
                    true,
                    current.reminderHour.toInt().coerceIn(0, 23),
                    current.reminderMinute.toInt().coerceIn(0, 59)
                )
            }
        }
    }

    LaunchedEffect(profile?.onboardingCompleted) {
        val current = profile ?: return@LaunchedEffect
        if (current.onboardingCompleted && !askedNotifOnce &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !ReminderManager.hasNotificationPermission(context)
        ) {
            askedNotifOnce = true
            startupNotifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(
        profile?.reminderEnabled,
        profile?.reminderHour,
        profile?.reminderMinute,
        profile?.lastActiveDate,
        profile?.streakDays,
        profile?.streakFreezes,
        profile?.dailyXpToday,
        profile?.dailyXpDate,
        profile?.displayName,
        profile?.preferredLanguage
    ) {
        val current = profile ?: return@LaunchedEffect
        runCatching {
            ReminderManager.syncProfileState(context, current)
            if (ReminderManager.isStreakSafeToday(context)) {
                ReminderManager.clearActiveStreakNotifications(context)
            }
        }
    }

    var pushStatusRefreshTick by remember(uid) { mutableStateOf(0) }
    LaunchedEffect(uid) {
        yatraViewModel.reloadLocalNotificationState(context)
    }

    LaunchedEffect(uid, profile != null) {
        if (profile != null) {
            yatraViewModel.flushOfflineSyncQueue(context)
        }
    }

    LaunchedEffect(
        uid,
        profile?.notifReleases,
        profile?.notifAnnouncements,
        profile?.notifFeatures,
        profile?.notifDailyReminders,
        profile?.notifVocabGrammar,
        profile?.notifSpeakingListening,
        profile?.notifStreaksMilestones,
        profile?.notifWeeklySummary,
        profile?.notifLessonSuggestions,
        profile?.notifMaxPerDay,
        profile?.quietHoursStart,
        profile?.quietHoursEnd,
        profile?.preferredStudyHour
    ) {
        val current = profile ?: return@LaunchedEffect
        val smart = SmartNotifSettings.fromProfile(current)
        runCatching { SmartNotificationScheduler.saveSettings(context, smart) }
        if (isCurrentUserAdmin()) {
            runCatching { SmartNotificationScheduler.scheduleNextSmartCoachAlert(context, smart) }
        }
        val syncedPrefs = runCatching { PushNotificationManager.syncPreferencesFromProfile(context, current) }.getOrNull()
        if (syncedPrefs != null) {
            PushNotificationManager.syncTokenAndTopics(context, uid, syncedPrefs)
        }
        pushStatusRefreshTick += 1
    }

    LaunchedEffect(
        uid,
        profile?.onboardingCompleted,
        profile?.lessonsCompleted,
        profile?.currentLevel,
        profile?.streakDays,
        profile?.dailyXpDate
    ) {
        val current = profile ?: return@LaunchedEffect
        if (isCurrentUserAdmin() && current.onboardingCompleted) {
            yatraViewModel.refreshAiNotificationQueue(context, forceRefresh = false)
        }
    }

    var baselineStreak by remember(uid) { mutableStateOf<Long?>(null) }
    var baselineLessons by remember(uid) { mutableStateOf<Long?>(null) }
    LaunchedEffect(profile?.streakDays, profile?.lessonsCompleted) {
        val current = profile ?: return@LaunchedEffect
        val prevS = baselineStreak
        val prevL = baselineLessons
        if (isCurrentUserAdmin() && prevS != null && prevL != null &&
            (current.streakDays > prevS || current.lessonsCompleted > prevL)
        ) {
            yatraViewModel.triggerMilestoneNotificationIfEligible(
                context = context,
                streakDays = current.streakDays,
                lessonsCompleted = current.lessonsCompleted
            )
        }
        baselineStreak = current.streakDays
        baselineLessons = current.lessonsCompleted
    }

    LaunchedEffect(uid, profile?.onboardingCompleted, adminCampaigns) {
        val current = profile ?: return@LaunchedEffect
        if (!current.onboardingCompleted || adminCampaigns.isEmpty()) return@LaunchedEffect
        val delivered = PushNotificationManager.deliverAdminCampaignNotifications(
            context = context,
            campaigns = adminCampaigns,
            profile = current,
            uid = uid,
            isAdmin = isCurrentUserAdmin()
        )
        if (delivered.isNotEmpty() && !ReminderManager.areNotificationsFullyEnabled(context)) {
            val latest = delivered.last()
            snackbarHostState.showSnackbar("📣 ${latest.title}: ${latest.message}")
        }
    }

    LaunchedEffect(pendingPushDestination, profile?.onboardingCompleted, allLessonsMerged.size) {
        val destination = pendingPushDestination ?: return@LaunchedEffect
        val current = profile ?: return@LaunchedEffect
        if (!current.onboardingCompleted) return@LaunchedEffect
        if (destination.dedupeKey?.startsWith("id:") == true && isCurrentUserAdmin()) {
            yatraViewModel.markNotificationOpened(context, destination.dedupeKey.removePrefix("id:"))
        }
        if (destination.routeOrTab in setOf("admin", "notification_history") && !isCurrentUserAdmin()) {
            activeRoute = null
            activeTab = "home"
            onConsumePushDestination()
            return@LaunchedEffect
        }
        activeLesson = null
        assessmentLevelFilter = null
        when {
            MAIN_TABS.any { it.id == destination.routeOrTab } -> {
                activeRoute = null
                activeTab = destination.routeOrTab
            }
            destination.routeOrTab.startsWith("lesson/") -> {
                val lessonId = destination.routeOrTab.removePrefix("lesson/")
                val found = allLessonsMerged.firstOrNull { it.id == lessonId }
                    ?: CurriculumCatalog.allLessons.firstOrNull { it.id == lessonId }
                if (found != null) {
                    activeRoute = null
                    activeLesson = found
                } else {
                    activeRoute = null
                    activeTab = "learn"
                }
            }
            destination.routeOrTab.startsWith("assessments/") -> {
                assessmentLevelFilter = destination.routeOrTab.removePrefix("assessments/").toIntOrNull()
                activeRoute = "assessments"
            }
            else -> activeRoute = destination.routeOrTab
        }
        onConsumePushDestination()
    }

    val darkTheme = profile?.darkTheme ?: isSystemInDarkTheme()
    val baseDensity = LocalDensity.current
    val scaleFactor = when (profile?.fontScale) {
        "large" -> 1.12f
        "xl" -> 1.24f
        else -> 1.0f
    }
    val scaledDensity = remember(baseDensity, scaleFactor) {
        Density(density = baseDensity.density, fontScale = baseDensity.fontScale * scaleFactor)
    }

    CompositionLocalProvider(LocalDensity provides scaledDensity) {
        EnglishYatraTheme(darkTheme = darkTheme) {
        Scaffold(
            snackbarHost = { YatraSnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing
        ) { outerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(outerPadding)) {
                val reducedMotion = rememberPrefersReducedMotion()
                val currentActiveLesson = activeLesson
                val shellTarget = when (val ps = profileState) {
                    is DataUiState.Loading -> "loading"
                    is DataUiState.Error -> "error"
                    is DataUiState.Success -> when {
                        ps.data == null -> "creating"
                        !ps.data.onboardingCompleted -> "onboarding"
                        currentActiveLesson != null -> "lesson:${currentActiveLesson.id}"
                        activeRoute != null -> "route:$activeRoute"
                        else -> "main"
                    }
                }

                AnimatedContent(
                    targetState = shellTarget,
                    transitionSpec = {
                        if (reducedMotion) {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        } else if (targetState.startsWith("lesson:") || targetState.startsWith("route:")) {
                            (fadeIn(tween(YatraMotion.DurationStandard, easing = YatraMotion.StandardEase)) +
                                slideInHorizontally(tween(YatraMotion.DurationStandard, easing = YatraMotion.StandardEase)) { it / 12 }) togetherWith
                                fadeOut(tween(YatraMotion.DurationFast))
                        } else if (initialState.startsWith("lesson:") || initialState.startsWith("route:")) {
                            (fadeIn(tween(YatraMotion.DurationStandard, easing = YatraMotion.StandardEase)) +
                                scaleIn(tween(YatraMotion.DurationStandard), initialScale = 0.985f)) togetherWith
                                (fadeOut(tween(YatraMotion.DurationFast)) +
                                    slideOutHorizontally(tween(YatraMotion.DurationFast)) { it / 14 })
                        } else {
                            fadeIn(tween(YatraMotion.DurationStandard)) togetherWith fadeOut(tween(YatraMotion.DurationFast))
                        }
                    },
                    label = "yatra_shell_transition"
                ) { target ->
                val currentProfile = (profileState as? DataUiState.Success)?.data
                when {
                    target == "loading" -> LoadingStateView("Preparing your English Yatra...")
                    target == "error" -> ErrorStateView(
                        message = (profileState as? DataUiState.Error)?.message ?: "Could not load your profile."
                    )
                    target == "creating" -> LoadingStateView("Creating your learner profile...")
                    target == "onboarding" -> {
                        val userProfile = currentProfile
                        if (userProfile == null) {
                            LoadingStateView("Preparing your English Yatra...")
                        } else {
                            OnboardingScreen(
                                initialName = userProfile.displayName.ifBlank { fallbackDisplayName },
                                onComplete = { displayName, preferredLang, ageGroup, proficiency, goal, dailyMins, takePlacement ->
                                    yatraViewModel.completeOnboarding(
                                        displayName = displayName,
                                        preferredLanguage = preferredLang,
                                        ageGroup = ageGroup,
                                        proficiencyLevel = proficiency,
                                        learningGoal = goal,
                                        dailyTargetMinutes = dailyMins,
                                        onDone = {
                                            if (takePlacement) {
                                                assessmentLevelFilter = null
                                                activeRoute = "assessments"
                                            }
                                        }
                                    )
                                }
                            )
                        }
                    }
                    target.startsWith("lesson:") -> {
                        val userProfile = currentProfile
                        val lessonId = target.removePrefix("lesson:")
                        val lesson = remember(lessonId) {
                            activeLesson?.takeIf { it.id == lessonId }
                                ?: allLessonsMerged.firstOrNull { it.id == lessonId }
                                ?: CurriculumCatalog.allLessons.firstOrNull { it.id == lessonId }
                        }
                        if (userProfile != null && lesson != null) {
                            LessonScreen(
                                lesson = lesson,
                                hearts = userProfile.hearts,
                                onClose = { activeLesson = null },
                                onMistake = { yatraViewModel.consumeHeart() },
                                onReport = { reason ->
                                    yatraViewModel.reportContent("lesson", lesson.id, reason)
                                },
                                onComplete = { correctCount, totalCount ->
                                    SmartNotificationScheduler.recordStudyActivityHour(context)
                                    yatraViewModel.finishLesson(lesson, correctCount, totalCount) {
                                        activeLesson = null
                                    }
                                }
                            )
                        }
                    }
                    target.startsWith("route:") -> {
                        val userProfile = currentProfile
                        val routeTarget = target.removePrefix("route:")
                        if (userProfile != null) {
                            when (routeTarget) {
                                "speaking" -> SpeakingPracticeScreen(
                                    aiTutorViewModel = aiTutorViewModel,
                                    onAwardXp = { yatraViewModel.awardSpeakingXp() },
                                    onBack = { activeRoute = null }
                                )
                                "assessments" -> AssessmentsScreen(
                                    records = assessments,
                                    initialLevelFilter = assessmentLevelFilter,
                                    onRecordAssessment = { type, lvl, score, passed, correct, total, weak ->
                                        yatraViewModel.recordAssessment(type, lvl, score, passed, correct, total, weak)
                                    },
                                    onBack = {
                                        assessmentLevelFilter = null
                                        activeRoute = null
                                    }
                                )
                                "leaderboard" -> LeaderboardScreen(
                                    entries = leaderboard,
                                    currentUserId = uid,
                                    onBack = { activeRoute = null }
                                )
                                "achievements" -> AchievementsScreen(
                                    profile = userProfile,
                                    unlocked = achievements,
                                    perfectLessonsCount = lessonProgress.count { it.perfect },
                                    onBack = { activeRoute = null }
                                )
                                "analytics" -> AnalyticsScreen(
                                    profile = userProfile,
                                    transactions = xpTransactions,
                                    onBack = { activeRoute = null }
                                )
                                "pricing" -> PricingScreen(
                                    currentTier = userProfile.subscriptionTier,
                                    onBack = { activeRoute = null }
                                )
                                "settings" -> {
                                    val smart = SmartNotifSettings.fromProfile(userProfile)
                                    val learnedHour = SmartNotificationScheduler.learnedPreferredStudyHour(
                                        context,
                                        smart.preferredStudyHour,
                                        smart
                                    )
                                    SettingsScreen(
                                        profile = userProfile,
                                        isAdmin = yatraViewModel.isAdmin && isCurrentUserAdmin(),
                                        onSaveSettings = { name, lang, target, dark, sound, hints, emoji ->
                                            yatraViewModel.updateSettings(name, lang, target, dark, sound, hints, emoji)
                                        },
                                        onUpdateFontScale = { yatraViewModel.updateFontScale(it) },
                                        onUpdateReminder = { enabled, hr, min -> yatraViewModel.updateReminderSettings(enabled, hr, min) },
                                        pushStatusTick = pushStatusRefreshTick,
                                        onUpdateNotificationPrefs = { releases, announcements, features ->
                                            yatraViewModel.updateNotificationPreferences(context, releases, announcements, features)
                                            pushStatusRefreshTick += 1
                                        },
                                        smartSettings = smart,
                                        learnedStudyHour = learnedHour,
                                        hasLearnedHabit = SmartNotificationScheduler.hasLearnedHabit(context),
                                        unreadNotificationsCount = unreadNotificationsCount,
                                        isRefreshingAiQueue = isRefreshingAiQueue,
                                        onUpdateSmartSettings = { updated ->
                                            yatraViewModel.updateSmartNotificationSettings(context, updated)
                                            pushStatusRefreshTick += 1
                                        },
                                        onOpenNotificationHistory = { activeRoute = "notification_history" },
                                        onPreviewAiCoach = { yatraViewModel.sendAiCoachPreview(context) },
                                        updateConfig = appUpdateConfig,
                                        isCheckingUpdate = isCheckingUpdate,
                                        onCheckForUpdates = {
                                            yatraViewModel.checkForUpdates(context = context, manual = true) { cfg ->
                                                AppUpdateManager.recordCheckedNow(context)
                                                if (cfg != null && (AppUpdateManager.isBuildUpdateAvailable(cfg) ||
                                                        AppUpdateManager.isContentUpdateAvailable(context, cfg))
                                                ) {
                                                    yatraViewModel.syncCachedApkState(context, cfg)
                                                    showUpdateDialog = true
                                                }
                                            }
                                        },
                                        onOpenUpdateDialog = { showUpdateDialog = true },
                                        latestChangelogVersion = latestChangelogVersion,
                                        hasUnseenChangelog = hasUnseenChangelog,
                                        onOpenChangelog = { activeRoute = "changelog" },
                                        onSubmitReport = { type, id, reason ->
                                            yatraViewModel.reportContent(type, id, reason)
                                        },
                                        onSignOut = {
                                            signOut(
                                                credentialManager = credentialManager,
                                                scope = scope,
                                                onBeforeSignOut = { PushNotificationManager.detachTokenOnSignOut(context) }
                                            )
                                        },
                                        onBack = { activeRoute = null }
                                    )
                                }
                                "notification_history" -> {
                                    if (isCurrentUserAdmin()) {
                                        val smart = SmartNotifSettings.fromProfile(userProfile)
                                        val learnedHour = SmartNotificationScheduler.learnedPreferredStudyHour(
                                            context,
                                            smart.preferredStudyHour,
                                            smart
                                        )
                                        val navigateFromHistory: (String) -> Unit = { route ->
                                            when {
                                                route == "admin" && !isCurrentUserAdmin() -> activeRoute = null
                                                MAIN_TABS.any { it.id == route } -> {
                                                    activeRoute = null
                                                    activeTab = route
                                                }
                                                route.startsWith("lesson/") -> {
                                                    val lessonId = route.removePrefix("lesson/")
                                                    val found = allLessonsMerged.firstOrNull { it.id == lessonId }
                                                        ?: CurriculumCatalog.allLessons.firstOrNull { it.id == lessonId }
                                                    if (found != null) {
                                                        activeRoute = null
                                                        activeLesson = found
                                                    } else {
                                                        activeRoute = null
                                                        activeTab = "learn"
                                                    }
                                                }
                                                route.startsWith("assessments/") -> {
                                                    assessmentLevelFilter = route.removePrefix("assessments/").toIntOrNull()
                                                    activeRoute = "assessments"
                                                }
                                                else -> activeRoute = route
                                            }
                                        }
                                        NotificationHistoryScreen(
                                            history = mergedNotificationHistory,
                                            upcomingQueue = aiNotifQueue,
                                            settings = smart,
                                            learnedPreferredHour = learnedHour,
                                            hasLearnedHabit = SmartNotificationScheduler.hasLearnedHabit(context),
                                            isRefreshingAi = isRefreshingAiQueue,
                                            aiNotice = aiQueueNotice,
                                            aiErrorDetails = aiQueueErrorDetails,
                                            isRunningAppCheckCheck = isRunningAppCheckCheck,
                                            onRefreshAiQueue = {
                                                yatraViewModel.refreshAiNotificationQueue(context, forceRefresh = true)
                                            },
                                            onRunAppCheckDiagnostic = {
                                                yatraViewModel.runLiveAppCheckDiagnostic(context)
                                            },
                                            onPreviewCoachAlert = {
                                                yatraViewModel.sendAiCoachPreview(context)
                                            },
                                            onSendCoachToAll = { item ->
                                                yatraViewModel.publishAdminNotificationCampaign(
                                                    title = item.title,
                                                    message = item.body,
                                                    imageUrl = null,
                                                    category = item.category.wireKey,
                                                    targetAudience = "all",
                                                    targetUserId = null,
                                                    targetRoute = item.targetRoute,
                                                    status = "sent"
                                                )
                                            },
                                            onOpenItem = { item ->
                                                yatraViewModel.markNotificationOpened(context, item.notificationId)
                                                navigateFromHistory(item.targetRoute)
                                            },
                                            onOpenQueueRoute = navigateFromHistory,
                                            onMarkAllRead = { yatraViewModel.markAllNotificationsRead(context) },
                                            onClearHistory = { yatraViewModel.clearNotificationHistory(context) },
                                            onBack = { activeRoute = null }
                                        )
                                    } else {
                                        LaunchedEffect(Unit) { activeRoute = null }
                                    }
                                }
                                "changelog" -> ChangelogScreen(
                                    releases = changelogReleases,
                                    installedVersionName = AppUpdateManager.installedVersionName,
                                    onBack = { activeRoute = null }
                                )
                                "shop" -> RewardShopScreen(
                                    profile = userProfile,
                                    onPurchase = { yatraViewModel.purchaseShopItem(it) },
                                    onEquipFrame = { yatraViewModel.equipFrame(it) },
                                    onBack = { activeRoute = null }
                                )
                                "roleplay" -> RoleplayStudioScreen(
                                    smartViewModel = smartToolsViewModel,
                                    onAwardXp = { yatraViewModel.awardRoleplayXp(it) },
                                    onBack = { activeRoute = null }
                                )
                                "stories" -> StoriesScreen(
                                    onAwardStoryXp = { yatraViewModel.awardStoryXp(it) },
                                    onBack = { activeRoute = null }
                                )
                                "clinic" -> MistakesClinicScreen(
                                    onAwardXp = { yatraViewModel.awardClinicXp() },
                                    onBack = { activeRoute = null }
                                )
                                "photo_translator" -> SmartToolsScreen(
                                    smartViewModel = smartToolsViewModel,
                                    initialTab = 0,
                                    onBack = { activeRoute = null }
                                )
                                "message_writer" -> SmartToolsScreen(
                                    smartViewModel = smartToolsViewModel,
                                    initialTab = 1,
                                    onBack = { activeRoute = null }
                                )
                                "certificates" -> CertificatesScreen(
                                    profile = userProfile,
                                    onBack = { activeRoute = null }
                                )
                                "circles" -> StudyCirclesScreen(
                                    profile = userProfile,
                                    currentUserId = uid,
                                    activeCircle = activeCircle,
                                    members = circleMembers,
                                    onCreateCircle = { yatraViewModel.createCircle(it) },
                                    onJoinCircle = { yatraViewModel.joinCircle(it) },
                                    onLeaveCircle = { yatraViewModel.leaveCircle() },
                                    onCheerMember = { yatraViewModel.cheerMember(it) },
                                    onBack = { activeRoute = null }
                                )
                                "offline_packs" -> OfflinePacksScreen(
                                    onBack = { activeRoute = null },
                                    onSyncQueueNow = { yatraViewModel.flushOfflineSyncQueue(context) }
                                )
                                "live_voice" -> LiveVoiceScreen(
                                    onAwardXp = { amt, desc ->
                                        yatraViewModel.awardActivityXpWithQueue(context, amt, "live_voice", desc)
                                    },
                                    onBack = { activeRoute = null }
                                )
                                "shadowing_lab" -> ShadowingLabScreen(
                                    onAwardXp = { amt, desc ->
                                        yatraViewModel.awardActivityXpWithQueue(context, amt, "shadowing_lab", desc)
                                    },
                                    onBack = { activeRoute = null }
                                )
                                "micro_journal" -> MicroJournalScreen(
                                    onAwardXp = { amt, desc ->
                                        yatraViewModel.awardActivityXpWithQueue(context, amt, "micro_journal", desc)
                                    },
                                    onBack = { activeRoute = null }
                                )
                                "grammar_lab" -> GrammarLabScreen(
                                    onAwardXp = { amt, desc ->
                                        yatraViewModel.awardActivityXpWithQueue(context, amt, "grammar_lab", desc)
                                    },
                                    onBack = { activeRoute = null }
                                )
                                "goal_tracks" -> GoalTracksScreen(
                                    onAwardXp = { amt, desc ->
                                        yatraViewModel.awardActivityXpWithQueue(context, amt, "goal_tracks", desc)
                                    },
                                    onBack = { activeRoute = null }
                                )
                                "mock_interview" -> MockInterviewScreen(
                                    onAwardXp = { amt, desc ->
                                        yatraViewModel.awardActivityXpWithQueue(context, amt, "mock_interview", desc)
                                    },
                                    onBack = { activeRoute = null }
                                )
                                "duel" -> CircleDuelScreen(
                                    onAwardXp = { amt, desc ->
                                        yatraViewModel.awardActivityXpWithQueue(context, amt, "duel", desc)
                                    },
                                    onBack = { activeRoute = null }
                                )
                                "admin" -> {
                                    if (isCurrentUserAdmin()) {
                                        AdminPanelScreen(
                                            isAdmin = true,
                                            leaderboardCount = leaderboard.size,
                                            overrides = overrides,
                                            reports = reports,
                                            leaderboard = leaderboard,
                                            campaigns = adminCampaigns,
                                            updateConfig = appUpdateConfig,
                                            onPublishAppUpdate = { code, name, title, titleGu, notesEn, notesGu, url, force, rev ->
                                                yatraViewModel.publishAppUpdate(code, name, title, titleGu, notesEn, notesGu, url, force, rev)
                                            },
                                            onPublishCampaign = { title, message, imageUrl, category, targetAudience, targetUserId, targetRoute, status ->
                                                yatraViewModel.publishAdminNotificationCampaign(title, message, imageUrl, category, targetAudience, targetUserId, targetRoute, status)
                                            },
                                            onPublishCampaignNow = { id -> yatraViewModel.publishAdminCampaignNow(id) },
                                            onOpenNotificationHistory = { activeRoute = "notification_history" },
                                            onDeleteCampaign = { id -> yatraViewModel.deleteAdminNotificationCampaign(id) },
                                            onGenerateAiCampaign = { topic, tone, category, cb ->
                                                yatraViewModel.generateAdminNotificationAi(topic, tone, category, cb)
                                            },
                                            onPublishOverride = { kind, title, titleGu, lvl, body, bodyGu ->
                                                yatraViewModel.addOverride(kind, title, titleGu, lvl, body, bodyGu)
                                            },
                                            onDeleteOverride = { id -> yatraViewModel.deleteOverride(id) },
                                            onResolveReport = { id -> yatraViewModel.resolveReport(id) },
                                            onBack = { activeRoute = null }
                                        )
                                    } else {
                                        LaunchedEffect(Unit) { activeRoute = null }
                                    }
                                }
                                else -> {
                                    LaunchedEffect(routeTarget) { activeRoute = null }
                                }
                            }
                        }
                    }
                    target == "main" -> {
                        val userProfile = currentProfile
                        if (userProfile != null) {
                            // Main 5-Tab Adaptive Shell (NavigationRail on Expanded, NavigationBar on Compact)
                            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                val useRail = maxWidth >= 600.dp

                                val openRoute: (String) -> Unit = { route ->
                                    if (route in setOf("admin", "notification_history") && !isCurrentUserAdmin()) {
                                        activeRoute = null
                                    } else if (route.startsWith("assessments/")) {
                                        assessmentLevelFilter = route.removePrefix("assessments/").toIntOrNull()
                                        activeRoute = "assessments"
                                    } else if (route.startsWith("lesson/")) {
                                        val lessonId = route.removePrefix("lesson/")
                                        activeLesson = allLessonsMerged.firstOrNull { it.id == lessonId }
                                            ?: CurriculumCatalog.allLessons.firstOrNull { it.id == lessonId }
                                    } else {
                                        assessmentLevelFilter = null
                                        activeRoute = route
                                    }
                                }

                                val openTab: (String) -> Unit = { tabId ->
                                    if (MAIN_TABS.any { it.id == tabId }) {
                                        activeTab = tabId
                                    } else {
                                        openRoute(tabId)
                                    }
                                }

                                val tabContent: @Composable () -> Unit = {
                                    val tabStateHolder = rememberSaveableStateHolder()
                                    AnimatedContent(
                                        targetState = activeTab,
                                        transitionSpec = {
                                            if (reducedMotion) {
                                                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                            } else {
                                                val fromIdx = MAIN_TABS.indexOfFirst { it.id == initialState }.coerceAtLeast(0)
                                                val toIdx = MAIN_TABS.indexOfFirst { it.id == targetState }.coerceAtLeast(0)
                                                val dir = if (toIdx >= fromIdx) 1 else -1
                                                (fadeIn(tween(YatraMotion.DurationStandard, easing = YatraMotion.StandardEase)) +
                                                    slideInHorizontally(tween(YatraMotion.DurationStandard, easing = YatraMotion.StandardEase)) { dir * (it / 28) } +
                                                    scaleIn(tween(YatraMotion.DurationStandard, easing = YatraMotion.StandardEase), initialScale = 0.992f)) togetherWith
                                                    (fadeOut(tween(YatraMotion.DurationFast)) +
                                                        slideOutHorizontally(tween(YatraMotion.DurationFast)) { -dir * (it / 40) })
                                            }
                                        },
                                        label = "main_tab_transition"
                                    ) { currentTab ->
                                        tabStateHolder.SaveableStateProvider(currentTab) {
                                        when (currentTab) {
                                            "home" -> HomeDashboardScreen(
                                                profile = userProfile,
                                                lessonProgress = lessonProgress,
                                                xpTransactions = xpTransactions,
                                                achievements = achievements,
                                                dailyChallenges = dailyChallenges,
                                                isAdmin = yatraViewModel.isAdmin,
                                                updateConfig = appUpdateConfig,
                                                levels = allLevels,
                                                allLessons = allLessonsMerged,
                                                onOpenUpdate = { showUpdateDialog = true },
                                                onContinueLesson = { activeLesson = it },
                                                onOpenTab = openTab,
                                                onOpenRoute = openRoute,
                                                onRefillHearts = { yatraViewModel.refillHearts() }
                                            )
                                            "learn" -> LearningPathScreen(
                                                profile = userProfile,
                                                lessonProgress = lessonProgress,
                                                overrides = overrides,
                                                levels = allLevels,
                                                allLessons = allLessonsMerged,
                                                isGeneratingLevel = isGeneratingLevel,
                                                onGenerateNextLevel = { yatraViewModel.generateNextAdvancingLevel() },
                                                onStartLesson = { activeLesson = it },
                                                onOpenAssessment = { levelIdx ->
                                                    assessmentLevelFilter = levelIdx
                                                    activeRoute = "assessments"
                                                }
                                            )
                                            "vocab" -> VocabularyScreen(
                                                savedWords = savedWords,
                                                onToggleFavourite = { yatraViewModel.toggleFavourite(it) },
                                                onReviewWord = { word, quality -> yatraViewModel.reviewWord(word, quality) }
                                            )
                                            "tutor" -> AiTutorScreen(viewModel = aiTutorViewModel)
                                            "more" -> MoreHubScreen(
                                                profile = userProfile,
                                                unlockedBadgesCount = achievements.size,
                                                isAdmin = yatraViewModel.isAdmin,
                                                latestVersion = latestChangelogVersion,
                                                hasUnseenChangelog = hasUnseenChangelog,
                                                unreadNotificationsCount = unreadNotificationsCount,
                                                onOpenRoute = openRoute
                                            )
                                        }
                                        }
                                    }
                                }

                                val navItems = remember(unreadNotificationsCount) {
                                    MAIN_TABS.map { tab ->
                                        if (tab.id == "more" && unreadNotificationsCount > 0) {
                                            tab.copy(badgeCount = unreadNotificationsCount)
                                        } else tab
                                    }
                                }

                                if (useRail) {
                                    Row(modifier = Modifier.fillMaxSize()) {
                                        YatraNavRail(
                                            items = navItems,
                                            selectedId = activeTab,
                                            onSelect = { activeTab = it },
                                            header = {
                                                AppLogoBadge(
                                                    size = 42.dp,
                                                    cornerRadius = 12.dp,
                                                    mood = StreakLogoMood.HAPPY
                                                )
                                            }
                                        )
                                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                            tabContent()
                                        }
                                    }
                                } else {
                                    Scaffold(
                                        contentWindowInsets = WindowInsets(0),
                                        containerColor = MaterialTheme.colorScheme.background,
                                        bottomBar = {
                                            YatraBottomNavBar(
                                                items = navItems,
                                                selectedId = activeTab,
                                                onSelect = { activeTab = it }
                                            )
                                        }
                                    ) { innerPadding ->
                                        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                                            tabContent()
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                }
            }
        }

        if (celebrationBadge != null) {
            YatraModalDialog(
                onDismissRequest = { yatraViewModel.clearCelebration() },
                title = "Achievement Unlocked!",
                subtitleGu = "નવી સિદ્ધિ હાંસલ થઈ!",
                variant = YatraModalVariant.ACHIEVEMENT,
                icon = Icons.Rounded.EmojiEvents,
                badgeText = "BADGE EARNED",
                confirmText = "Awesome!",
                onConfirm = { yatraViewModel.clearCelebration() }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CelebrationParticleBurst(
                        triggerKey = celebrationBadge.hashCode().let { if (it == 0) 1 else kotlin.math.abs(it) },
                        modifier = Modifier.fillMaxSize()
                    )
                    DimensionalTrophyMedallion(
                        emoji = "🏆",
                        unlocked = true,
                        size = 76.dp,
                        interactive = true
                    )
                }
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(YatraRadius.field),
                    color = YatraColors.goldContainer.copy(alpha = 0.65f),
                    border = BorderStroke(YatraStroke.hairline, MaterialTheme.colorScheme.secondary.copy(alpha = 0.28f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = celebrationBadge.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = YatraColors.onGoldContainer,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }

        if (showUpdateDialog && appUpdateConfig != null) {
            LaunchedEffect(appUpdateConfig.latestVersionName, showUpdateDialog) {
                yatraViewModel.syncCachedApkState(context, appUpdateConfig)
            }
            val isBuild = AppUpdateManager.isBuildUpdateAvailable(appUpdateConfig)
            AppUpdateDialog(
                config = appUpdateConfig,
                isBuildUpdate = isBuild,
                downloadState = apkDownloadState,
                onUpdateNow = {
                    if (isBuild && GitHubReleaseUpdater.isDirectApkUrl(appUpdateConfig.downloadUrl)) {
                        yatraViewModel.startApkDownloadAndInstall(context, appUpdateConfig, forceRedownload = false)
                    } else if (isBuild && AppUpdateManager.hasPublicDownloadUrl(appUpdateConfig.downloadUrl)) {
                        val opened = AppUpdateManager.openReleaseUrl(context, appUpdateConfig.downloadUrl)
                        if (opened) {
                            showUpdateDialog = false
                        } else {
                            Toast.makeText(context, "Could not open release link. Please try GitHub Releases.", Toast.LENGTH_LONG).show()
                        }
                    } else {
                        AppUpdateManager.markContentRevisionSynced(context, appUpdateConfig.contentRevision)
                        Toast.makeText(context, "Live content synced!", Toast.LENGTH_SHORT).show()
                        showUpdateDialog = false
                    }
                },
                onCancelDownload = {
                    yatraViewModel.cancelApkDownload()
                },
                onRedownload = {
                    if (isBuild && GitHubReleaseUpdater.isDirectApkUrl(appUpdateConfig.downloadUrl)) {
                        yatraViewModel.startApkDownloadAndInstall(context, appUpdateConfig, forceRedownload = true)
                    } else {
                        val opened = AppUpdateManager.openReleaseUrl(context, GitHubReleaseUpdater.RELEASES_PAGE_URL)
                        if (!opened) {
                            Toast.makeText(context, "Could not open browser.", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onGrantInstallPermission = {
                    yatraViewModel.openInstallPermissionSettings(context)
                },
                onInstallApk = {
                    yatraViewModel.launchPendingInstall(context)
                },
                onOpenReleasesPage = {
                    val url = if (AppUpdateManager.hasPublicDownloadUrl(appUpdateConfig.downloadUrl) &&
                        !GitHubReleaseUpdater.isDirectApkUrl(appUpdateConfig.downloadUrl)
                    ) {
                        appUpdateConfig.downloadUrl
                    } else {
                        GitHubReleaseUpdater.RELEASES_PAGE_URL
                    }
                    if (!AppUpdateManager.openReleaseUrl(context, url)) {
                        Toast.makeText(context, "Could not open GitHub Releases in browser.", Toast.LENGTH_LONG).show()
                    }
                },
                onLater = {
                    if (apkDownloadState !is ApkDownloadState.Downloading &&
                        apkDownloadState !is ApkDownloadState.Verifying
                    ) {
                        // Preserve ReadyToInstall / NeedsInstallPermission so user doesn't re-download!
                        if (apkDownloadState is ApkDownloadState.Error) {
                            yatraViewModel.resetApkDownloadState()
                        }
                        AppUpdateManager.dismissVersion(context, appUpdateConfig.latestVersionCode)
                        showUpdateDialog = false
                    }
                }
            )
        }

        // Only present What's New when signed in, onboarded, on the calm Home screen,
        // and never during lessons, assessments, speaking, roleplay, or other modals.
        val canShowWhatsNew = profile != null &&
            profile.onboardingCompleted &&
            activeLesson == null &&
            activeRoute == null &&
            activeTab == "home" &&
            celebrationBadge == null &&
            !showUpdateDialog &&
            unseenReleases.isNotEmpty()

        if (canShowWhatsNew) {
            WhatsNewDialog(
                unseenReleases = unseenReleases,
                onAcknowledge = { latestVersion ->
                    yatraViewModel.acknowledgeChangelog(latestVersion)
                },
                onViewHistory = { latestVersion ->
                    yatraViewModel.acknowledgeChangelog(latestVersion)
                    activeRoute = "changelog"
                }
            )
        }
        }
    }
}
