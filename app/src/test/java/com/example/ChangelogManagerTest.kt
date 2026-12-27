package com.example

import com.example.core.ChangelogCategory
import com.example.core.ChangelogManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ChangelogManagerTest {

    @Test
    fun parseReleasesJson_filtersDraftsAndSortsBySemVerDesc() {
        val raw = """
            {
              "releases": [
                {
                  "version": "1.2.0",
                  "versionCode": 3,
                  "releaseDate": "2026-12-27",
                  "title": "Minor two",
                  "published": true,
                  "items": [{"category": "ui_ux", "text": "Calm theme"}]
                },
                {
                  "version": "2.0.0-draft",
                  "versionCode": 99,
                  "releaseDate": "2027-01-01",
                  "title": "Unpublished draft",
                  "published": false,
                  "items": [{"category": "new_feature", "text": "Secret"}]
                },
                {
                  "version": "1.10.0",
                  "versionCode": 10,
                  "releaseDate": "2026-12-30",
                  "title": "Minor ten",
                  "published": true,
                  "items": [{"category": "unknown_kind", "text": "Fallback item"}]
                },
                {
                  "version": "1.0.0",
                  "versionCode": 1,
                  "releaseDate": "2026-12-23",
                  "title": "Initial",
                  "published": true,
                  "items": [{"category": "bug_fix", "text": "First fix"}]
                }
              ]
            }
        """.trimIndent()

        val parsed = ChangelogManager.parseReleasesJson(raw)
        assertEquals(listOf("1.10.0", "1.2.0", "1.0.0"), parsed.map { it.version })
        assertEquals(ChangelogCategory.IMPROVEMENT, parsed[0].items.first().category)
        assertEquals(ChangelogCategory.UI_UX, parsed[1].items.first().category)
        assertEquals(ChangelogCategory.BUG_FIX, parsed[2].items.first().category)
    }

    @Test
    fun unseenReleases_handlesNewUserUpToDateAndMultipleMissedReleases() {
        val raw = """
            {
              "releases": [
                {"version": "1.2.0", "versionCode": 3, "releaseDate": "2026-12-27", "title": "v1.2", "published": true, "items": []},
                {"version": "1.1.0", "versionCode": 2, "releaseDate": "2026-12-25", "title": "v1.1", "published": true, "items": []},
                {"version": "1.0.0", "versionCode": 1, "releaseDate": "2026-12-23", "title": "v1.0", "published": true, "items": []}
              ]
            }
        """.trimIndent()
        val releases = ChangelogManager.parseReleasesJson(raw)

        // Brand-new user sees only the latest release highlight (full history stays accessible).
        assertEquals(listOf("1.2.0"), ChangelogManager.unseenReleases(releases, null).map { it.version })

        // User returning after missing 2 releases receives both unseen releases newest first.
        assertEquals(listOf("1.2.0", "1.1.0"), ChangelogManager.unseenReleases(releases, "1.0.0").map { it.version })

        // User already acknowledged latest sees nothing.
        assertTrue(ChangelogManager.unseenReleases(releases, "1.2.0").isEmpty())
        assertFalse(ChangelogManager.hasUnseenRelease(releases, "1.2.0"))

        // Session dismissal prevents repeat popup before Firestore sync completes.
        assertTrue(ChangelogManager.unseenReleases(releases, "1.0.0", sessionDismissedVersion = "1.2.0").isEmpty())
    }

    @Test
    fun bundledChangelogAsset_loadsValidPublishedReleases() {
        val context = RuntimeEnvironment.getApplication()
        val releases = ChangelogManager.loadReleases(context)
        assertTrue("Expected bundled changelog entries", releases.isNotEmpty())
        assertEquals("1.3.0", releases.first().version)
        assertTrue(releases.all { it.published && it.items.isNotEmpty() && it.releaseDate.isNotBlank() })
    }

    @Test
    fun sanitizeVersionForFirestore_respectsRuleBounds() {
        assertEquals("1.2.0", ChangelogManager.sanitizeVersionForFirestore(" v1.2.0 "))
        val longRaw = "1." + "2".repeat(60)
        assertEquals(32, ChangelogManager.sanitizeVersionForFirestore(longRaw).length)
    }
}
