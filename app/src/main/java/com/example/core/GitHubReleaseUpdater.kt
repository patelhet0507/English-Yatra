package com.example.core

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.example.data.model.AppUpdateConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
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
        val totalBytes: Long,
        val speedBytesPerSec: Long = 0L,
        val etaSeconds: Long = -1L
    ) : ApkDownloadState()
    data class Verifying(val versionName: String) : ApkDownloadState()
    data class ReadyToInstall(
        val apkFile: File,
        val versionName: String,
        val fileSizeBytes: Long = apkFile.length()
    ) : ApkDownloadState()
    data class NeedsInstallPermission(
        val apkFile: File,
        val versionName: String,
        val fileSizeBytes: Long = apkFile.length()
    ) : ApkDownloadState()
    data class Error(
        val message: String,
        val isPackageInvalid: Boolean = false
    ) : ApkDownloadState()
}

sealed class InstallLaunchResult {
    data object Launched : InstallLaunchResult()
    data object NeedsPermission : InstallLaunchResult()
    data class InvalidPackage(val reason: String) : InstallLaunchResult()
    data class Failed(val reason: String) : InstallLaunchResult()
}

/**
 * Checks GitHub Releases for patelhet0507/English-Yatra and downloads/verifies/installs
 * signed APKs directly inside the app via FileProvider.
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
    private const val PROGRESS_EMIT_INTERVAL_MS = 150L
    private const val UPDATE_CACHE_DIR = "updates"
    private const val UPDATE_APK_NAME = "english-yatra-update.apk"
    private const val UPDATE_META_NAME = "english-yatra-update.meta"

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

    suspend fun fetchLatestRelease(context: Context? = null): Result<AppUpdateConfig?> = withContext(Dispatchers.IO) {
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
                        val json = JSONObject(body)
                        val parsed = parseReleaseJson(json, context)
                        parsed
                    }
                    HttpURLConnection.HTTP_NOT_FOUND -> null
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

    internal fun parseReleaseJson(json: JSONObject, context: Context? = null): AppUpdateConfig? {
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
        var bestApkSize = 0L
        var fallbackApkUrl = ""
        var fallbackApkName = ""
        var fallbackApkSize = 0L

        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name").trim()
            val lower = name.lowercase(Locale.ROOT)
            val url = asset.optString("browser_download_url").trim()
            val size = asset.optLong("size", 0L).coerceAtLeast(0L)
            if (!lower.endsWith(".apk") || !isAllowedGitHubHttpsUrl(url)) continue
            if (lower.contains("androidtest") || lower.contains("unsigned")) continue

            if (fallbackApkUrl.isBlank() && !lower.contains("debug")) {
                fallbackApkUrl = url
                fallbackApkName = name
                fallbackApkSize = size
            }
            val isPreferred = !lower.contains("debug") && (
                lower.contains("universal") ||
                    lower.contains("english-yatra") ||
                    lower.contains("release")
                )
            if (isPreferred && (bestApkUrl.isBlank() || lower.contains("universal"))) {
                bestApkUrl = url
                bestApkName = name
                bestApkSize = size
            }
        }

        val finalApkUrl = bestApkUrl.ifBlank { fallbackApkUrl }
        val finalApkName = bestApkName.ifBlank { fallbackApkName }
        val finalApkSize = if (bestApkUrl.isNotBlank()) bestApkSize else fallbackApkSize
        val versionName = cleanVersionName(tagName.ifBlank { releaseName })
        if (versionName.isBlank()) return null

        val extractedVersionCode = extractVersionCode(
            rawBody = rawBody,
            tagName = tagName,
            assetName = finalApkName,
            versionName = versionName
        )

        val cleanedNotes = formatReleaseNotes(rawBody).ifBlank {
            if (finalApkUrl.isNotBlank()) {
                "A new build of English Yatra (v$versionName) is ready to download and install."
            } else {
                "New release v$versionName is live on GitHub Releases."
            }
        }

        val safeUrl = when {
            finalApkUrl.isNotBlank() && isAllowedGitHubHttpsUrl(finalApkUrl) -> finalApkUrl
            isAllowedGitHubHttpsUrl(htmlUrl) -> htmlUrl
            else -> RELEASES_PAGE_URL
        }

        if (context != null && finalApkSize > 0L) {
            AppUpdateManager.saveExpectedApkSize(context, versionName, finalApkSize)
        }
        val publishedAt = json.optString("published_at").trim()
        if (context != null && publishedAt.isNotBlank()) {
            AppUpdateManager.saveReleasePublishedDate(context, versionName, publishedAt)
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

    private fun formatReleaseNotes(rawBody: String): String =
        rawBody
            .replace(VERSION_CODE_COMMENT_REGEX, "")
            .replace(Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL), "")
            .lines()
            .map { line ->
                line.trim()
                    .replace(Regex("^#{1,6}\\s+"), "")
                    .replace(Regex("^[-*]\\s+"), "• ")
                    .replace("**", "")
            }
            .filter { it.isNotBlank() }
            .joinToString("\n")
            .take(900)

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
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return false
        val path = runCatching { Uri.parse(trimmed).path.orEmpty().lowercase(Locale.ROOT) }
            .getOrDefault("")
        return path.endsWith(".apk") && isAllowedGitHubHttpsUrl(trimmed)
    }

    fun getCachedApkIfValid(context: Context, versionName: String): File? {
        val updatesDir = File(context.applicationContext.cacheDir, UPDATE_CACHE_DIR)
        val apkFile = File(updatesDir, UPDATE_APK_NAME)
        val metaFile = File(updatesDir, UPDATE_META_NAME)
        if (!apkFile.exists() || !metaFile.exists()) return null
        val savedVersion = runCatching { metaFile.readText().trim() }.getOrDefault("")
        if (savedVersion != versionName.trim()) return null
        return if (validateApkArchive(context.applicationContext, apkFile) == null) apkFile else null
    }

    fun clearCachedApk(context: Context) {
        runCatching {
            val updatesDir = File(context.applicationContext.cacheDir, UPDATE_CACHE_DIR)
            File(updatesDir, "$UPDATE_APK_NAME.part").delete()
            File(updatesDir, UPDATE_APK_NAME).delete()
            File(updatesDir, UPDATE_META_NAME).delete()
        }
    }

    /**
     * Returns null when valid, or a user-facing reason when the APK cannot be installed safely.
     */
    fun validateApkArchive(context: Context, apkFile: File): String? {
        if (!apkFile.exists() || apkFile.length() < MIN_VALID_APK_BYTES) {
            return "The downloaded APK is incomplete. Please retry or download from GitHub Releases."
        }
        if (!hasZipMagicHeader(apkFile)) {
            return "The downloaded file is not a valid APK package. Try downloading from GitHub Releases."
        }
        return runCatching {
            val pm = context.packageManager
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageArchiveInfo(apkFile.absolutePath, 0)
            }
            if (info == null) {
                return@runCatching "Android could not read this APK package (the file may be corrupted)."
            }
            if (!info.packageName.isNullOrBlank() && info.packageName != context.packageName) {
                return@runCatching "This APK belongs to a different app (${info.packageName}) and cannot update English Yatra."
            }
            null
        }.getOrElse {
            "Could not verify the downloaded APK. Please retry or open GitHub Releases."
        }
    }

    suspend fun downloadApk(
        context: Context,
        downloadUrl: String,
        versionName: String,
        forceRedownload: Boolean = false,
        onProgress: (ApkDownloadState) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val updatesDir = File(appContext.cacheDir, UPDATE_CACHE_DIR).apply { mkdirs() }
        val partFile = File(updatesDir, "$UPDATE_APK_NAME.part")
        val targetFile = File(updatesDir, UPDATE_APK_NAME)
        val metaFile = File(updatesDir, UPDATE_META_NAME)

        try {
            if (!isAllowedGitHubHttpsUrl(downloadUrl)) {
                throw IllegalArgumentException("Download URL must be a verified HTTPS GitHub Release link.")
            }

            if (!forceRedownload) {
                val cached = getCachedApkIfValid(appContext, versionName)
                if (cached != null) {
                    if (canInstallPackages(appContext)) {
                        onProgress(ApkDownloadState.ReadyToInstall(cached, versionName, cached.length()))
                    } else {
                        onProgress(ApkDownloadState.NeedsInstallPermission(cached, versionName, cached.length()))
                    }
                    return@withContext Result.success(cached)
                }
            }

            partFile.delete()
            targetFile.delete()
            metaFile.delete()

            val conn = openRedirectedGitHubConnection(downloadUrl)
            try {
                val expectedFallback = AppUpdateManager.getExpectedApkSize(appContext, versionName)
                val totalBytes = if (conn.contentLengthLong > 0L) conn.contentLengthLong else expectedFallback
                if (totalBytes > MAX_APK_BYTES) {
                    throw IllegalStateException("APK file is unexpectedly large.")
                }

                var downloadedBytes = 0L
                var lastReportedPercent = -1
                var lastEmitTimeMs = 0L
                val startTimeMs = System.currentTimeMillis()
                onProgress(ApkDownloadState.Downloading(0, 0L, totalBytes))

                BufferedInputStream(conn.inputStream, 32 * 1024).use { input ->
                    FileOutputStream(partFile).use { output ->
                        val buffer = ByteArray(32 * 1024)
                        while (true) {
                            currentCoroutineContext().ensureActive()
                            val read = input.read(buffer)
                            if (read == -1) break
                            downloadedBytes += read
                            if (downloadedBytes > MAX_APK_BYTES) {
                                throw IllegalStateException("Download exceeded safety size limit.")
                            }
                            output.write(buffer, 0, read)

                            val nowMs = System.currentTimeMillis()
                            val pct = if (totalBytes > 0L) {
                                ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
                            } else {
                                -1
                            }
                            val shouldEmit = (pct >= 0 && pct != lastReportedPercent) ||
                                (nowMs - lastEmitTimeMs >= PROGRESS_EMIT_INTERVAL_MS) ||
                                pct == 100
                            if (shouldEmit) {
                                lastReportedPercent = pct
                                lastEmitTimeMs = nowMs
                                val elapsedSec = ((nowMs - startTimeMs) / 1000.0).coerceAtLeast(0.25)
                                val speed = (downloadedBytes / elapsedSec).toLong().coerceAtLeast(0L)
                                val eta = if (totalBytes > downloadedBytes && speed > 0L) {
                                    ((totalBytes - downloadedBytes) / speed).coerceAtLeast(1L)
                                } else {
                                    -1L
                                }
                                onProgress(
                                    ApkDownloadState.Downloading(
                                        progressPercent = pct,
                                        downloadedBytes = downloadedBytes,
                                        totalBytes = totalBytes,
                                        speedBytesPerSec = speed,
                                        etaSeconds = eta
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

            currentCoroutineContext().ensureActive()
            onProgress(ApkDownloadState.Verifying(versionName))

            val invalidReason = validateApkArchive(appContext, partFile)
            if (invalidReason != null) {
                partFile.delete()
                onProgress(ApkDownloadState.Error(invalidReason, isPackageInvalid = true))
                return@withContext Result.failure(IllegalStateException(invalidReason))
            }

            if (!partFile.renameTo(targetFile)) {
                partFile.copyTo(targetFile, overwrite = true)
                partFile.delete()
            }
            runCatching { metaFile.writeText(versionName.trim()) }

            if (canInstallPackages(appContext)) {
                onProgress(ApkDownloadState.ReadyToInstall(targetFile, versionName, targetFile.length()))
            } else {
                onProgress(ApkDownloadState.NeedsInstallPermission(targetFile, versionName, targetFile.length()))
            }
            Result.success(targetFile)
        } catch (ce: CancellationException) {
            partFile.delete()
            onProgress(ApkDownloadState.Idle)
            throw ce
        } catch (err: Exception) {
            partFile.delete()
            val friendly = when {
                err is java.net.UnknownHostException -> "No internet connection. Please check Wi-Fi or mobile data and retry."
                err is java.net.SocketTimeoutException -> "Download timed out. Your connection may be slow — please retry."
                else -> err.message?.takeIf { it.isNotBlank() } ?: "Failed to download APK update."
            }
            onProgress(ApkDownloadState.Error(friendly))
            Result.failure(err)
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
                HttpURLConnection.HTTP_NOT_FOUND -> {
                    conn.disconnect()
                    throw IllegalStateException("The APK file is no longer available on this release. Open GitHub Releases to check.")
                }
                else -> {
                    conn.disconnect()
                    throw IllegalStateException("APK download failed (HTTP $status). Please try again.")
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
        }.getOrElse {
            runCatching {
                val fallback = Intent(Settings.ACTION_SECURITY_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
                true
            }.getOrDefault(false)
        }
    }

    fun launchInstallApk(context: Context, apkFile: File): InstallLaunchResult {
        if (!apkFile.exists()) {
            return InstallLaunchResult.InvalidPackage("Downloaded APK was removed. Please tap Retry Download.")
        }
        val invalidReason = validateApkArchive(context.applicationContext, apkFile)
        if (invalidReason != null) {
            clearCachedApk(context)
            return InstallLaunchResult.InvalidPackage(invalidReason)
        }
        if (!canInstallPackages(context)) {
            openInstallPermissionSettings(context)
            return InstallLaunchResult.NeedsPermission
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
            InstallLaunchResult.Launched
        }.getOrElse { err ->
            InstallLaunchResult.Failed(
                err.message?.takeIf { it.isNotBlank() }
                    ?: "Could not open Android's package installer. Use Open in Browser instead."
            )
        }
    }
}
