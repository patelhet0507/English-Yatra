package com.example.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.example.data.model.AppUpdateConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

sealed class ApkDownloadState {
    data object Idle : ApkDownloadState()
    data class Downloading(
        val progressPercent: Int,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : ApkDownloadState()
    data class ReadyToInstall(
        val apkFile: File,
        val versionName: String
    ) : ApkDownloadState()
    data class NeedsInstallPermission(
        val apkFile: File,
        val versionName: String
    ) : ApkDownloadState()
    data class Error(val message: String) : ApkDownloadState()
}

/**
 * Checks GitHub Releases for patelhet0507/English-Yatra and downloads/installs
 * signed APKs directly inside the app via FileProvider without admin steps.
 * Note: Direct self-updating APK installs are intended for direct/sideloaded
 * distribution outside Google Play Store.
 */
object GitHubReleaseUpdater {
    const val GITHUB_OWNER = "patelhet0507"
    const val GITHUB_REPO = "English-Yatra"
    const val SOURCE_LABEL = "GitHub Releases"
    const val LATEST_RELEASE_API_URL =
        "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"
    const val RELEASES_PAGE_URL =
        "https://github.com/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"

    private const val CONNECT_TIMEOUT_MS = 12_000
    private const val READ_TIMEOUT_MS = 20_000
    private const val DOWNLOAD_READ_TIMEOUT_MS = 35_000
    private const val MAX_REDIRECTS = 6
    private const val MIN_VALID_APK_BYTES = 100L * 1024L
    private const val MAX_APK_BYTES = 250L * 1024L * 1024L
    private const val UPDATE_CACHE_DIR = "updates"
    private const val UPDATE_APK_NAME = "english-yatra-update.apk"

    private val ALLOWED_HOSTS = setOf(
        "github.com",
        "api.github.com",
        "objects.githubusercontent.com",
        "release-assets.githubusercontent.com",
        "github-releases.githubusercontent.com"
    )

    private val VERSION_CODE_COMMENT_REGEX =
        Regex("<!--\\s*versionCode\\s*:\\s*(\\d+)\\s*-->", RegexOption.IGNORE_CASE)
    private val CODE_SUFFIX_REGEX =
        Regex("(?:[-_ ]code|[-_ ]build|[-_ ]b|\\+)(\\d+)", RegexOption.IGNORE_CASE)

    fun isAllowedGitHubHttpsUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return false
        return runCatching {
            val uri = Uri.parse(trimmed)
            if (!uri.scheme.equals("https", ignoreCase = true)) return false
            val host = uri.host?.lowercase(Locale.ROOT).orEmpty()
            host in ALLOWED_HOSTS || host.endsWith(".githubusercontent.com")
        }.getOrDefault(false)
    }

    suspend fun fetchLatestRelease(): Result<AppUpdateConfig?> = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(LATEST_RELEASE_API_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                setRequestProperty("User-Agent", "EnglishYatra-Android/${BuildConfig.VERSION_NAME}")
            }
            try {
                when (val code = conn.responseCode) {
                    HttpURLConnection.HTTP_OK -> {
                        val body = conn.inputStream.bufferedReader().use { it.readText() }
                        parseReleaseJson(JSONObject(body))
                    }
                    HttpURLConnection.HTTP_NOT_FOUND -> {
                        // Repo exists but no GitHub Release has been published yet.
                        null
                    }
                    HttpURLConnection.HTTP_FORBIDDEN, 429 -> {
                        throw IllegalStateException(
                            "GitHub rate limit reached. Please try again in a few minutes."
                        )
                    }
                    else -> {
                        throw IllegalStateException("GitHub release check failed (HTTP $code).")
                    }
                }
            } finally {
                conn.disconnect()
            }
        }
    }

    internal fun parseReleaseJson(json: JSONObject): AppUpdateConfig? {
        if (json.optBoolean("draft", false) || json.optBoolean("prerelease", false)) {
            return null
        }

        val tagName = json.optString("tag_name").trim()
        val releaseName = json.optString("name").trim()
        val rawBody = json.optString("body").trim()
        val htmlUrl = json.optString("html_url").trim().ifBlank { RELEASES_PAGE_URL }

        val assets = json.optJSONArray("assets") ?: JSONArray()
        var bestApkUrl = ""
        var bestApkName = ""
        var fallbackApkUrl = ""
        var fallbackApkName = ""

        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name").trim()
            val lower = name.lowercase(Locale.ROOT)
            val url = asset.optString("browser_download_url").trim()
            if (!lower.endsWith(".apk") || !isAllowedGitHubHttpsUrl(url)) continue

            if (fallbackApkUrl.isBlank()) {
                fallbackApkUrl = url
                fallbackApkName = name
            }
            val preferred = lower.contains("english-yatra") ||
                lower.contains("release") ||
                !lower.contains("debug")
            if (preferred && bestApkUrl.isBlank()) {
                bestApkUrl = url
                bestApkName = name
            }
        }

        val finalApkUrl = bestApkUrl.ifBlank { fallbackApkUrl }
        val finalApkName = bestApkName.ifBlank { fallbackApkName }
        val versionName = cleanVersionName(tagName.ifBlank { releaseName })
        if (versionName.isBlank()) return null

        val extractedVersionCode = extractVersionCode(
            rawBody = rawBody,
            tagName = tagName,
            assetName = finalApkName,
            versionName = versionName
        )

        val cleanedNotes = rawBody
            .replace(VERSION_CODE_COMMENT_REGEX, "")
            .replace(Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL), "")
            .trim()
            .take(800)
            .ifBlank {
                if (finalApkUrl.isNotBlank()) {
                    "A new build of English Yatra ($versionName) is ready to install directly from GitHub Releases."
                } else {
                    "New release $versionName is live on GitHub Releases."
                }
            }

        val safeUrl = when {
            finalApkUrl.isNotBlank() && isAllowedGitHubHttpsUrl(finalApkUrl) -> finalApkUrl
            isAllowedGitHubHttpsUrl(htmlUrl) -> htmlUrl
            else -> RELEASES_PAGE_URL
        }

        return AppUpdateConfig(
            id = "github_latest",
            latestVersionCode = extractedVersionCode,
            latestVersionName = versionName,
            title = if (releaseName.isNotBlank()) releaseName.take(80) else "Update v$versionName",
            titleGu = "નવું અપડેટ ઉપલબ્ધ છે",
            releaseNotesEn = cleanedNotes,
            releaseNotesGu = "",
            downloadUrl = safeUrl,
            forceUpdate = false,
            contentRevision = 0L,
            publishedBy = SOURCE_LABEL
        )
    }

    private fun cleanVersionName(raw: String): String {
        val trimmed = raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore("+")
            .trim()
        return trimmed.ifBlank { "1.0" }.take(32)
    }

    private fun extractVersionCode(
        rawBody: String,
        tagName: String,
        assetName: String,
        versionName: String
    ): Long {
        VERSION_CODE_COMMENT_REGEX.find(rawBody)?.groupValues?.getOrNull(1)?.toLongOrNull()
            ?.takeIf { it > 0L }?.let { return it }

        CODE_SUFFIX_REGEX.find(assetName)?.groupValues?.getOrNull(1)?.toLongOrNull()
            ?.takeIf { it > 0L }?.let { return it }

        CODE_SUFFIX_REGEX.find(tagName)?.groupValues?.getOrNull(1)?.toLongOrNull()
            ?.takeIf { it > 0L }?.let { return it }

        val semverParts = versionName.split(".")
            .mapNotNull { part -> part.takeWhile(Char::isDigit).toLongOrNull() }
        if (semverParts.size >= 3) {
            return (semverParts[0] * 10_000L + semverParts[1] * 100L + semverParts[2]).coerceAtLeast(1L)
        }
        if (semverParts.size == 2) {
            return (semverParts[0] * 100L + semverParts[1]).coerceAtLeast(1L)
        }
        return semverParts.firstOrNull()?.coerceAtLeast(1L) ?: BuildConfig.VERSION_CODE.toLong()
    }

    fun isDirectApkUrl(url: String): Boolean {
        val path = runCatching { Uri.parse(url.trim()).path.orEmpty().lowercase(Locale.ROOT) }
            .getOrDefault("")
        return path.endsWith(".apk") && isAllowedGitHubHttpsUrl(url)
    }

    suspend fun downloadApk(
        context: Context,
        downloadUrl: String,
        versionName: String,
        onProgress: (ApkDownloadState) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val updatesDir = File(appContext.cacheDir, UPDATE_CACHE_DIR).apply { mkdirs() }
        val partFile = File(updatesDir, "$UPDATE_APK_NAME.part")
        val targetFile = File(updatesDir, UPDATE_APK_NAME)

        runCatching {
            if (!isAllowedGitHubHttpsUrl(downloadUrl)) {
                throw IllegalArgumentException("Download URL must be an HTTPS GitHub Release link.")
            }

            // Clear stale artifacts before downloading.
            partFile.delete()
            targetFile.delete()

            val conn = openRedirectedGitHubConnection(downloadUrl)
            try {
                val totalBytes = conn.contentLengthLong
                if (totalBytes > MAX_APK_BYTES) {
                    throw IllegalStateException("APK file is unexpectedly large.")
                }

                var downloadedBytes = 0L
                var lastReportedPercent = -1
                onProgress(ApkDownloadState.Downloading(0, 0L, totalBytes))

                BufferedInputStream(conn.inputStream, 32 * 1024).use { input ->
                    FileOutputStream(partFile).use { output ->
                        val buffer = ByteArray(32 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            downloadedBytes += read
                            if (downloadedBytes > MAX_APK_BYTES) {
                                throw IllegalStateException("Download exceeded safety size limit.")
                            }
                            output.write(buffer, 0, read)
                            val pct = if (totalBytes > 0L) {
                                ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
                            } else {
                                -1
                            }
                            if (pct != lastReportedPercent || pct == 100) {
                                lastReportedPercent = pct
                                onProgress(
                                    ApkDownloadState.Downloading(
                                        progressPercent = pct,
                                        downloadedBytes = downloadedBytes,
                                        totalBytes = totalBytes
                                    )
                                )
                            }
                        }
                        output.flush()
                    }
                }
            } finally {
                conn.disconnect()
            }

            if (partFile.length() < MIN_VALID_APK_BYTES || !hasZipMagicHeader(partFile)) {
                partFile.delete()
                throw IllegalStateException("Downloaded file is not a valid APK package.")
            }

            if (!partFile.renameTo(targetFile)) {
                partFile.copyTo(targetFile, overwrite = true)
                partFile.delete()
            }

            if (canInstallPackages(appContext)) {
                onProgress(ApkDownloadState.ReadyToInstall(targetFile, versionName))
            } else {
                onProgress(ApkDownloadState.NeedsInstallPermission(targetFile, versionName))
            }
            targetFile
        }.onFailure { err ->
            partFile.delete()
            onProgress(ApkDownloadState.Error(err.message ?: "Failed to download APK update."))
        }
    }

    private fun openRedirectedGitHubConnection(initialUrl: String): HttpURLConnection {
        var currentUrl = initialUrl
        repeat(MAX_REDIRECTS) {
            if (!isAllowedGitHubHttpsUrl(currentUrl)) {
                throw SecurityException("Blocked redirect to untrusted host.")
            }
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = DOWNLOAD_READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/octet-stream")
                setRequestProperty("User-Agent", "EnglishYatra-Android/${BuildConfig.VERSION_NAME}")
            }
            val status = conn.responseCode
            when (status) {
                HttpURLConnection.HTTP_OK -> return conn
                HttpURLConnection.HTTP_MOVED_PERM,
                HttpURLConnection.HTTP_MOVED_TEMP,
                HttpURLConnection.HTTP_SEE_OTHER,
                307,
                308 -> {
                    val location = conn.getHeaderField("Location")?.trim().orEmpty()
                    conn.disconnect()
                    if (location.isBlank()) {
                        throw IllegalStateException("Download redirect had no target URL.")
                    }
                    currentUrl = URL(URL(currentUrl), location).toString()
                }
                else -> {
                    conn.disconnect()
                    throw IllegalStateException("APK download failed (HTTP $status).")
                }
            }
        }
        throw IllegalStateException("Too many redirects while downloading APK.")
    }

    private fun hasZipMagicHeader(file: File): Boolean = runCatching {
        file.inputStream().use { input ->
            val header = ByteArray(4)
            input.read(header) == 4 &&
                header[0] == 'P'.code.toByte() &&
                header[1] == 'K'.code.toByte() &&
                header[2] == 3.toByte() &&
                header[3] == 4.toByte()
        }
    }.getOrDefault(false)

    fun canInstallPackages(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openInstallPermissionSettings(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return true
        return runCatching {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun launchInstallApk(context: Context, apkFile: File): Boolean {
        if (!apkFile.exists()) return false
        if (!canInstallPackages(context)) {
            openInstallPermissionSettings(context)
            return false
        }
        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
