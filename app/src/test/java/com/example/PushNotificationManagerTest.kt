package com.example

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.example.core.NotificationPreferences
import com.example.core.PushCategory
import com.example.core.PushChannels
import com.example.core.PushExtras
import com.example.core.PushNotificationManager
import com.example.core.PushTopics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PushNotificationManagerTest {

    private lateinit var app: Application

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        app.getSharedPreferences("english_yatra_fcm_prefs", Application.MODE_PRIVATE)
            .edit().clear().commit()
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val nm = app.getSystemService(NotificationManager::class.java)
        shadowOf(nm).setNotificationsEnabled(true)
        nm.cancelAll()
    }

    @Test
    fun ensureChannels_createsReleasesAnnouncementsAndFeaturesChannels() {
        PushNotificationManager.ensureChannels(app)
        val nm = app.getSystemService(NotificationManager::class.java)

        val releases = nm.getNotificationChannel(PushChannels.RELEASES)
        val announcements = nm.getNotificationChannel(PushChannels.ANNOUNCEMENTS)
        val features = nm.getNotificationChannel(PushChannels.FEATURES)

        assertNotNull(releases)
        assertEquals(NotificationManager.IMPORTANCE_HIGH, releases.importance)
        assertNotNull(announcements)
        assertEquals(NotificationManager.IMPORTANCE_DEFAULT, announcements.importance)
        assertNotNull(features)
        assertEquals(NotificationManager.IMPORTANCE_DEFAULT, features.importance)
    }

    @Test
    fun tokenDocId_isDeterministicFirestoreSafeAndHidesRawToken() {
        val rawToken = "dK39abc:APA91bExampleSecretTokenValue_123456"
        val docId1 = PushNotificationManager.tokenDocId(rawToken)
        val docId2 = PushNotificationManager.tokenDocId(rawToken)
        val otherDocId = PushNotificationManager.tokenDocId("other:token")

        assertEquals(docId1, docId2)
        assertNotEquals(docId1, otherDocId)
        assertEquals(32, docId1.length)
        assertTrue(docId1.matches(Regex("^[a-f0-9]{32}$")))
        assertFalse(docId1.contains(":"))
        assertFalse(docId1.contains("APA91b"))
    }

    @Test
    fun resolveDestination_enforcesAllowlistAndBlocksAdmin() {
        // Release & What's New aliases route to changelog
        val relDest = PushNotificationManager.resolveDestination(
            mapOf(PushExtras.TYPE to "release", PushExtras.TARGET to "whats_new", PushExtras.VERSION to "1.4.0")
        )
        assertEquals("changelog", relDest?.routeOrTab)
        assertEquals(PushCategory.RELEASE, relDest?.category)
        assertEquals("1.4.0", relDest?.version)

        // Announcement defaults to learn
        val annDest = PushNotificationManager.resolveDestination(
            mapOf(PushExtras.TYPE to "announcement")
        )
        assertEquals("learn", annDest?.routeOrTab)
        assertEquals(PushCategory.ANNOUNCEMENT, annDest?.category)

        // Restricted admin route is blocked and falls back to category default
        val blockedAdmin = PushNotificationManager.resolveDestination(
            mapOf(PushExtras.TYPE to "release", PushExtras.TARGET to "admin")
        )
        assertEquals("changelog", blockedAdmin?.routeOrTab)

        // Arbitrary external URL is blocked
        val blockedUrl = PushNotificationManager.resolveDestination(
            mapOf(PushExtras.TYPE to "feature", PushExtras.TARGET to "https://evil.example")
        )
        assertEquals("changelog", blockedUrl?.routeOrTab)

        // Empty or launcher-only intents return null
        assertNull(PushNotificationManager.resolveDestination(emptyMap()))
    }

    @Test
    fun extractAndClearDestinationFromIntent_roundTripsCleanly() {
        val intent = Intent(app, MainActivity::class.java).apply {
            putExtra(PushExtras.TYPE, "update")
            putExtra(PushExtras.TARGET, "changelog")
            putExtra(PushExtras.VERSION, "1.3.1")
            putExtra(PushExtras.NOTIFICATION_ID, "release_1.3.1")
        }

        val extracted = PushNotificationManager.extractDestinationFromIntent(intent)
        assertNotNull(extracted)
        assertEquals("changelog", extracted?.routeOrTab)
        assertEquals("1.3.1", extracted?.version)

        PushNotificationManager.clearDestinationExtras(intent)
        assertNull(PushNotificationManager.extractDestinationFromIntent(intent))
    }

    @Test
    fun markNotificationDisplayedIfNew_suppressesDuplicatesAndCapsHistory() {
        assertTrue(PushNotificationManager.markNotificationDisplayedIfNew(app, "release:1.3.0", nowMs = 10_000L))
        assertFalse(PushNotificationManager.markNotificationDisplayedIfNew(app, "release:1.3.0", nowMs = 15_000L))
        assertTrue(PushNotificationManager.markNotificationDisplayedIfNew(app, "release:1.4.0", nowMs = 20_000L))

        // Insert 60 distinct keys; oldest should roll off after 50-key cap
        for (i in 1..60) {
            PushNotificationManager.markNotificationDisplayedIfNew(app, "k_$i", nowMs = 30_000L + i)
        }
        assertTrue(PushNotificationManager.markNotificationDisplayedIfNew(app, "release:1.3.0", nowMs = 40_000L))
        assertFalse(PushNotificationManager.markNotificationDisplayedIfNew(app, "k_60", nowMs = 40_001L))
    }

    @Test
    fun preferences_persistAndMapEnabledTopics() {
        val custom = NotificationPreferences(releases = true, announcements = false, features = true)
        PushNotificationManager.savePreferencesLocally(app, custom)
        val loaded = PushNotificationManager.getPreferences(app)

        assertEquals(custom, loaded)
        assertEquals(listOf(PushTopics.RELEASES, PushTopics.FEATURES), loaded.enabledTopics())
        assertTrue(loaded.isEnabledFor(PushCategory.RELEASE))
        assertFalse(loaded.isEnabledFor(PushCategory.ANNOUNCEMENT))
        assertTrue(loaded.isEnabledFor(PushCategory.FEATURE))
    }

    @Test
    fun showNotification_postsForegroundAlertHonorsPrefsAndDeduplicates() {
        val nm = app.getSystemService(NotificationManager::class.java)
        val data = mapOf(
            PushExtras.TYPE to "release",
            PushExtras.TARGET to "changelog",
            PushExtras.VERSION to "1.5.0",
            PushExtras.NOTIFICATION_ID to "rel_1_5_0"
        )

        // First delivery succeeds and opens changelog on tap
        val first = PushNotificationManager.showNotification(
            context = app,
            title = "English Yatra v1.5.0",
            body = "New listening drills are live!",
            data = data
        )
        assertTrue(first)
        assertEquals(1, shadowOf(nm).allNotifications.size)
        val posted = shadowOf(nm).allNotifications.first()
        assertEquals(PushChannels.RELEASES, posted.channelId)
        val savedIntent = shadowOf(posted.contentIntent).savedIntent
        assertEquals("changelog", savedIntent.getStringExtra(PushExtras.TARGET))
        assertEquals("1.5.0", savedIntent.getStringExtra(PushExtras.VERSION))

        // Duplicate delivery is suppressed
        val duplicate = PushNotificationManager.showNotification(
            context = app,
            title = "English Yatra v1.5.0",
            body = "New listening drills are live!",
            data = data
        )
        assertFalse(duplicate)
        assertEquals(1, shadowOf(nm).allNotifications.size)

        // Disabled preference suppresses announcements
        PushNotificationManager.savePreferencesLocally(
            app,
            NotificationPreferences(releases = true, announcements = false, features = true)
        )
        val suppressedAnn = PushNotificationManager.showNotification(
            context = app,
            title = "Community Update",
            body = "Weekend challenge!",
            data = mapOf(PushExtras.TYPE to "announcement", PushExtras.NOTIFICATION_ID to "ann_1")
        )
        assertFalse(suppressedAnn)
        assertEquals(1, shadowOf(nm).allNotifications.size)
    }

    @Test
    fun sendReleasePreviewNotification_postsOnReleasesChannelTargetingChangelog() {
        val nm = app.getSystemService(NotificationManager::class.java)
        val ok = PushNotificationManager.sendReleasePreviewNotification(app)
        assertTrue(ok)
        val posted = shadowOf(nm).allNotifications.first()
        assertEquals(PushChannels.RELEASES, posted.channelId)
        assertEquals("changelog", shadowOf(posted.contentIntent).savedIntent.getStringExtra(PushExtras.TARGET))
    }

    @Test
    fun matchesCampaignAudience_filtersAllSegmentsAccurately() {
        val nowMs = 1_780_000_000_000L
        val fmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        val recentDate = fmt.format(java.util.Date(nowMs - 2L * 24L * 60L * 60L * 1000L))
        val oldDate = fmt.format(java.util.Date(nowMs - 45L * 24L * 60L * 60L * 1000L))

        val beginner = com.example.data.model.UserProfile(currentLevel = 1L, lastActiveDate = recentDate)
        val intermediate = com.example.data.model.UserProfile(currentLevel = 2L, lastActiveDate = oldDate)
        val advanced = com.example.data.model.UserProfile(currentLevel = 4L, lastActiveDate = "")

        assertTrue(
            PushNotificationManager.matchesCampaignAudience(
                com.example.data.model.AdminNotificationCampaign(targetAudience = "all"),
                beginner,
                "u1",
                nowMs
            )
        )
        assertTrue(
            PushNotificationManager.matchesCampaignAudience(
                com.example.data.model.AdminNotificationCampaign(targetAudience = "level_0_1"),
                beginner,
                "u1",
                nowMs
            )
        )
        assertFalse(
            PushNotificationManager.matchesCampaignAudience(
                com.example.data.model.AdminNotificationCampaign(targetAudience = "level_0_1"),
                intermediate,
                "u2",
                nowMs
            )
        )
        assertTrue(
            PushNotificationManager.matchesCampaignAudience(
                com.example.data.model.AdminNotificationCampaign(targetAudience = "level_2_3"),
                intermediate,
                "u2",
                nowMs
            )
        )
        assertTrue(
            PushNotificationManager.matchesCampaignAudience(
                com.example.data.model.AdminNotificationCampaign(targetAudience = "level_4_plus"),
                advanced,
                "u3",
                nowMs
            )
        )
        assertTrue(
            PushNotificationManager.matchesCampaignAudience(
                com.example.data.model.AdminNotificationCampaign(targetAudience = "active_7d"),
                beginner,
                "u1",
                nowMs
            )
        )
        assertFalse(
            PushNotificationManager.matchesCampaignAudience(
                com.example.data.model.AdminNotificationCampaign(targetAudience = "active_7d"),
                intermediate,
                "u2",
                nowMs
            )
        )
        assertTrue(
            PushNotificationManager.matchesCampaignAudience(
                com.example.data.model.AdminNotificationCampaign(targetAudience = "inactive_30d"),
                intermediate,
                "u2",
                nowMs
            )
        )
        assertTrue(
            PushNotificationManager.matchesCampaignAudience(
                com.example.data.model.AdminNotificationCampaign(targetAudience = "custom_uid", targetUserId = "u2"),
                intermediate,
                "u2",
                nowMs
            )
        )
        assertFalse(
            PushNotificationManager.matchesCampaignAudience(
                com.example.data.model.AdminNotificationCampaign(targetAudience = "custom_uid", targetUserId = "u2"),
                beginner,
                "u1",
                nowMs
            )
        )
    }

    @Test
    fun deliverAdminCampaignNotifications_postsSentBroadcastOnceAndRespectsDrafts() {
        val nm = app.getSystemService(NotificationManager::class.java)
        val profile = com.example.data.model.UserProfile(currentLevel = 1L)
        val campaigns = listOf(
            com.example.data.model.AdminNotificationCampaign(
                id = "camp_sent_all",
                title = "Weekend Practice Challenge",
                message = "Complete 1 lesson today for bonus XP!",
                category = "announcement",
                targetAudience = "all",
                targetRoute = "learn",
                status = "sent"
            ),
            com.example.data.model.AdminNotificationCampaign(
                id = "camp_draft",
                title = "Not Ready Yet",
                message = "Draft should stay unpublished",
                category = "announcement",
                targetAudience = "all",
                targetRoute = "home",
                status = "scheduled"
            )
        )

        val first = PushNotificationManager.deliverAdminCampaignNotifications(
            context = app,
            campaigns = campaigns,
            profile = profile,
            uid = "learner_1",
            isAdmin = false
        )
        assertEquals(1, first.size)
        assertEquals("camp_sent_all", first.first().id)
        assertEquals(1, shadowOf(nm).allNotifications.size)
        assertTrue(com.example.core.SmartNotificationScheduler.getHistory(app).isEmpty())

        // Re-evaluating the same campaigns does not duplicate the alert
        val second = PushNotificationManager.deliverAdminCampaignNotifications(
            context = app,
            campaigns = campaigns,
            profile = profile,
            uid = "learner_1",
            isAdmin = false
        )
        assertTrue(second.isEmpty())
        assertEquals(1, shadowOf(nm).allNotifications.size)
    }
}
