package com.example.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

enum class ChangelogCategory(val key: String, val label: String) {
    NEW_FEATURE("new_feature", "New"),
    IMPROVEMENT("improvement", "Improved"),
    UI_UX("ui_ux", "Design"),
    BUG_FIX("bug_fix", "Fixed"),
    SECURITY_PERFORMANCE("security_performance", "Security");

    companion object {
        fun fromKey(raw: String): ChangelogCategory =
            entries.firstOrNull { it.key.equals(raw.trim(), ignoreCase = true) } ?: IMPROVEMENT
    }
}

data class ChangelogItem(
    val category: ChangelogCategory,
    val text: String,
    val details: String = ""
)

data class ChangelogEntry(
    val version: String,
    val versionCode: Int,
    val releaseDate: String,
    val title: String,
    val titleGu: String = "",
    val summary: String = "",
    val summaryGu: String = "",
    val published: Boolean = true,
    val items: List<ChangelogItem> = emptyList()
)

object ChangelogManager {
    private const val ASSET_FILE = "changelog.json"

    fun loadReleases(context: Context): List<ChangelogEntry> =
        runCatching {
            val raw = context.applicationContext.assets
                .open(ASSET_FILE)
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            parseReleasesJson(raw)
        }.getOrDefault(emptyList())

    /**
     * Parses structured changelog JSON, excludes unpublished development drafts,
     * and returns entries in strict reverse semantic version order (newest first).
     */
    fun parseReleasesJson(rawJson: String): List<ChangelogEntry> {
        if (rawJson.isBlank()) return emptyList()
        return runCatching {
            val root = JSONObject(rawJson)
            val arr = root.optJSONArray("releases") ?: JSONArray()
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val published = obj.optBoolean("published", false)
                    if (!published) continue
                    val version = obj.optString("version", "").trim()
                    val title = obj.optString("title", "").trim()
                    if (version.isEmpty() || title.isEmpty()) continue
                    val itemsArr = obj.optJSONArray("items") ?: JSONArray()
                    val items = buildList {
                        for (j in 0 until itemsArr.length()) {
                            val itemObj = itemsArr.optJSONObject(j) ?: continue
                            val text = itemObj.optString("text", "").trim()
                            if (text.isEmpty()) continue
                            add(
                                ChangelogItem(
                                    category = ChangelogCategory.fromKey(itemObj.optString("category", "")),
                                    text = text,
                                    details = itemObj.optString("details", "").trim()
                                )
                            )
                        }
                    }
                    add(
                        ChangelogEntry(
                            version = version,
                            versionCode = obj.optInt("versionCode", 0),
                            releaseDate = obj.optString("releaseDate", "").trim(),
                            title = title,
                            titleGu = obj.optString("titleGu", "").trim(),
                            summary = obj.optString("summary", "").trim(),
                            summaryGu = obj.optString("summaryGu", "").trim(),
                            published = true,
                            items = items
                        )
                    )
                }
            }.sortedWith { a, b ->
                val cmp = compareSemVer(b.version, a.version)
                if (cmp != 0) cmp else b.releaseDate.compareTo(a.releaseDate)
            }
        }.getOrDefault(emptyList())
    }

    /**
     * Compares two semantic version strings (e.g. "1.2.0" vs "1.10.0").
     * Returns positive if [left] > [right], negative if [left] < [right], 0 if equal.
     */
    fun compareSemVer(left: String, right: String): Int {
        val lParts = parseSegments(left)
        val rParts = parseSegments(right)
        val maxLen = maxOf(lParts.size, rParts.size, 3)
        for (i in 0 until maxLen) {
            val l = lParts.getOrElse(i) { 0L }
            val r = rParts.getOrElse(i) { 0L }
            if (l != r) return l.compareTo(r)
        }
        return 0
    }

    private fun parseSegments(raw: String): List<Long> =
        raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore("-")
            .substringBefore("+")
            .split(".")
            .map { seg -> seg.takeWhile(Char::isDigit).toLongOrNull() ?: 0L }

    /**
     * Determines which published releases should be shown to the user in What's New:
     * - If the user has never acknowledged any release (`null`/blank), returns only the
     *   latest published release (full history remains accessible in Release History).
     * - If the user previously acknowledged an older version and missed multiple releases,
     *   returns ALL releases newer than [lastSeenVersion] sorted newest first.
     * - If [sessionDismissedVersion] is already >= the latest version, returns empty list.
     */
    fun unseenReleases(
        releases: List<ChangelogEntry>,
        lastSeenVersion: String?,
        sessionDismissedVersion: String? = null
    ): List<ChangelogEntry> {
        val published = releases
            .filter { it.published }
            .sortedWith { a, b -> compareSemVer(b.version, a.version) }
        val latest = published.firstOrNull() ?: return emptyList()

        val effectiveSeen = listOfNotNull(
            lastSeenVersion?.trim()?.takeIf { it.isNotEmpty() },
            sessionDismissedVersion?.trim()?.takeIf { it.isNotEmpty() }
        ).maxWithOrNull(::compareSemVer)

        if (effectiveSeen == null) {
            return listOf(latest)
        }

        if (compareSemVer(latest.version, effectiveSeen) <= 0) {
            return emptyList()
        }

        return published.filter { compareSemVer(it.version, effectiveSeen) > 0 }
    }

    fun hasUnseenRelease(
        releases: List<ChangelogEntry>,
        lastSeenVersion: String?,
        sessionDismissedVersion: String? = null
    ): Boolean = unseenReleases(releases, lastSeenVersion, sessionDismissedVersion).isNotEmpty()

    fun latestVersion(releases: List<ChangelogEntry>): String? =
        releases
            .filter { it.published }
            .maxWithOrNull { a, b -> compareSemVer(a.version, b.version) }
            ?.version

    fun sanitizeVersionForFirestore(rawVersion: String): String =
        rawVersion.trim()
            .removePrefix("v")
            .removePrefix("V")
            .filter { it.isLetterOrDigit() || it == '.' || it == '-' }
            .take(32)
}
