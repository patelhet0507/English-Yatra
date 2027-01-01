package com.example.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.BuildConfig
import com.example.data.model.AppUpdateConfig
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AppUpdateManager {
    private const val PREFS_NAME = "english_yatra_updates"
    private const val KEY_DISMISSED_VERSION = "dismissed_version_code"
    private const val KEY_SYNCED_REVISION = "synced_content_revision"
    private const val KEY_LAST_CHECKED_MS = "last_checked_ms"

    const val DEFAULT_SHARED_APP_URL =
        "https://ais-pre-u4wyqza3zq6moqlznqkw7f-209682524876.asia-southeast1.run.app"

    val installedVersionCode: Int
        get() = BuildConfig.VERSION_CODE

    val installedVersionName: String
        get() = BuildConfig.VERSION_NAME

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun compareVersionNames(candidate: String, current: String): Int {
        val left = parseVersionSegments(candidate)
        val right = parseVersionSegments(current)
        val maxLen = maxOf(left.size, right.size)
        for (i in 0 until maxLen) {
            val l = left.getOrElse(i) { 0L }
            val r = right.getOrElse(i) { 0L }
            if (l != r) return l.compareTo(r)
        }
        return 0
    }

    private fun parseVersionSegments(raw: String): List<Long> =
        raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore("-")
            .substringBefore("+")
            .split(".")
            .mapNotNull { it.takeWhile(Char::isDigit).toLongOrNull() }

    fun isBuildUpdateAvailable(config: AppUpdateConfig?): Boolean {
        if (config == null) return false
        if (config.latestVersionCode > BuildConfig.VERSION_CODE.toLong()) return true
        return config.publishedBy == GitHubReleaseUpdater.SOURCE_LABEL &&
            config.latestVersionCode >= BuildConfig.VERSION_CODE.toLong() &&
            compareVersionNames(config.latestVersionName, BuildConfig.VERSION_NAME) > 0
    }

    /**
     * Merges automatic GitHub Release APK metadata with optional Firestore live
     * content metadata. GitHub Releases takes priority for APK updates so no
     * manual Admin Studio publish step is needed when pushing code.
     */
    fun mergeUpdateConfigs(
        githubConfig: AppUpdateConfig?,
        firestoreConfig: AppUpdateConfig?
    ): AppUpdateConfig? {
        if (githubConfig == null) return firestoreConfig
        if (firestoreConfig == null) return githubConfig

        val ghNewer = isBuildUpdateAvailable(githubConfig)
        val fsNewer = isBuildUpdateAvailable(firestoreConfig)

        return when {
            ghNewer && fsNewer -> {
                if (firestoreConfig.latestVersionCode > githubConfig.latestVersionCode &&
                    hasPublicDownloadUrl(firestoreConfig.downloadUrl)
                ) {
                    firestoreConfig
                } else {
                    githubConfig.copy(
                        contentRevision = maxOf(githubConfig.contentRevision, firestoreConfig.contentRevision),
                        forceUpdate = firestoreConfig.forceUpdate || githubConfig.forceUpdate,
                        releaseNotesGu = githubConfig.releaseNotesGu.ifBlank { firestoreConfig.releaseNotesGu }
                    )
                }
            }
            ghNewer -> githubConfig.copy(
                contentRevision = maxOf(githubConfig.contentRevision, firestoreConfig.contentRevision),
                forceUpdate = githubConfig.forceUpdate || firestoreConfig.forceUpdate,
                releaseNotesGu = githubConfig.releaseNotesGu.ifBlank { firestoreConfig.releaseNotesGu }
            )
            fsNewer -> firestoreConfig
            firestoreConfig.contentRevision > 0L -> firestoreConfig
            else -> githubConfig
        }
    }

    fun isContentUpdateAvailable(context: Context, config: AppUpdateConfig?): Boolean {
        if (config == null) return false
        return config.contentRevision > getSyncedRevision(context)
    }

    fun shouldShowUpdatePrompt(context: Context, config: AppUpdateConfig?): Boolean {
        if (config == null) return false
        val buildUpdate = isBuildUpdateAvailable(config)
        if (buildUpdate && config.forceUpdate) return true
        if (buildUpdate && !isVersionDismissed(context, config.latestVersionCode)) return true
        return isContentUpdateAvailable(context, config)
    }

    fun isVersionDismissed(context: Context, versionCode: Long): Boolean =
        prefs(context).getLong(KEY_DISMISSED_VERSION, 0L) >= versionCode

    fun dismissVersion(context: Context, versionCode: Long) {
        prefs(context).edit().putLong(KEY_DISMISSED_VERSION, versionCode).apply()
    }

    fun getSyncedRevision(context: Context): Long =
        prefs(context).getLong(KEY_SYNCED_REVISION, 0L)

    fun markContentRevisionSynced(context: Context, revision: Long) {
        prefs(context).edit()
            .putLong(KEY_SYNCED_REVISION, revision)
            .putLong(KEY_LAST_CHECKED_MS, System.currentTimeMillis())
            .apply()
    }

    fun getLastCheckedMs(context: Context): Long =
        prefs(context).getLong(KEY_LAST_CHECKED_MS, 0L)

    fun recordCheckedNow(context: Context) {
        prefs(context).edit().putLong(KEY_LAST_CHECKED_MS, System.currentTimeMillis()).apply()
    }

    fun lastCheckedFormatted(context: Context): String {
        val ms = getLastCheckedMs(context)
        if (ms <= 0L) return "Auto-checking GitHub"
        val fmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
        return "Checked ${fmt.format(Date(ms))}"
    }

    fun saveExpectedApkSize(context: Context, versionName: String, sizeBytes: Long) {
        if (sizeBytes <= 0L) return
        prefs(context).edit()
            .putLong("expected_apk_size_${versionName.trim()}", sizeBytes)
            .apply()
    }

    fun getExpectedApkSize(context: Context, versionName: String): Long =
        prefs(context).getLong("expected_apk_size_${versionName.trim()}", 0L)

    fun saveReleasePublishedDate(context: Context, versionName: String, isoDate: String) {
        val clean = isoDate.trim()
        if (clean.isEmpty()) return
        prefs(context).edit()
            .putString("release_date_${versionName.trim()}", clean)
            .apply()
    }

    fun getReleasePublishedDateFormatted(context: Context, versionName: String): String {
        val iso = prefs(context).getString("release_date_${versionName.trim()}", null) ?: return ""
        return runCatching {
            val datePart = iso.substringBefore("T")
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val parsed = parser.parse(datePart) ?: return ""
            SimpleDateFormat("d MMM yyyy", Locale.ENGLISH).format(parsed)
        }.getOrDefault("")
    }

    fun isSafeHttpsUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return false
        return runCatching {
            val uri = Uri.parse(trimmed)
            uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
        }.getOrDefault(false)
    }

    fun isEphemeralPreviewUrl(rawUrl: String): Boolean {
        val host = runCatching { Uri.parse(rawUrl.trim()).host.orEmpty().lowercase(Locale.ROOT) }
            .getOrDefault("")
        return (host.startsWith("ais-pre-") || host.startsWith("ais-dev-")) && host.endsWith(".run.app")
    }

    fun hasPublicDownloadUrl(rawUrl: String): Boolean =
        isSafeHttpsUrl(rawUrl) && !isEphemeralPreviewUrl(rawUrl)

    fun openReleaseUrl(context: Context, rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (!isSafeHttpsUrl(trimmed)) return false
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(trimmed)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
