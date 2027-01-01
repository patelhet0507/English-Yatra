package com.example.core

import android.content.Context
import android.content.Intent
import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import org.json.JSONObject

private const val TAG = "AppCheckInit"
internal const val APP_CHECK_DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
internal const val APP_CHECK_DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
internal const val APP_CHECK_DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
internal const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"
internal const val PENDING_RECAPTCHA_PLACEHOLDER = "recaptcha-site-key-pending-publish"

enum class AppCheckProviderMode {
    DEBUG,
    RECAPTCHA,
    MISSING_RECAPTCHA_KEY
}

@Volatile
private var appCheckProviderInstalled = false

@Volatile
private var lastConfiguredMode: AppCheckProviderMode? = null

/**
 * Pure provider selection helper so build-variant behavior is directly unit-testable.
 * Never returns a bypass or disabled mode.
 */
fun resolveAppCheckProviderMode(
    isDebugBuild: Boolean,
    recaptchaSiteKey: String?
): AppCheckProviderMode {
    if (isDebugBuild) return AppCheckProviderMode.DEBUG
    val trimmed = recaptchaSiteKey?.trim().orEmpty()
    if (trimmed.isBlank() || trimmed.equals(PENDING_RECAPTCHA_PLACEHOLDER, ignoreCase = true)) {
        return AppCheckProviderMode.MISSING_RECAPTCHA_KEY
    }
    return AppCheckProviderMode.RECAPTCHA
}

/**
 * Writes the debug App Check token synchronously (.commit()) before DebugAppCheckProviderFactory
 * initializes. Returns true if a non-blank token was persisted.
 */
internal fun persistDebugTokenSynchronously(context: Context, intent: Intent?): Boolean {
    val debugToken = intent?.getStringExtra(APP_CHECK_DEBUG_TOKEN_EXTRA)?.trim()
    if (debugToken.isNullOrEmpty()) return false

    val app = FirebaseApp.getInstance()
    val prefs = context.getSharedPreferences(
        "$APP_CHECK_DEBUG_STORE_PREFIX${app.persistenceKey}",
        Context.MODE_PRIVATE
    )
    // CRITICAL: Synchronous commit() avoids the race where DebugAppCheckProviderFactory
    // generates a random unregistered UUID before an async apply() flushes to disk.
    val committed = prefs.edit()
        .putString(APP_CHECK_DEBUG_SECRET_KEY, debugToken)
        .commit()
    if (committed) {
        Log.d(TAG, "App Check debug secret persisted synchronously.")
    } else {
        Log.e(TAG, "Failed to commit App Check debug secret to SharedPreferences.")
    }
    return committed
}

/**
 * Checks whether a persisted debug secret exists in SharedPreferences (without logging its value).
 */
private fun hasPersistedDebugSecret(context: Context): Boolean {
    return runCatching {
        val app = FirebaseApp.getInstance()
        val prefs = context.getSharedPreferences(
            "$APP_CHECK_DEBUG_STORE_PREFIX${app.persistenceKey}",
            Context.MODE_PRIVATE
        )
        !prefs.getString(APP_CHECK_DEBUG_SECRET_KEY, null).isNullOrBlank()
    }.getOrDefault(false)
}

/**
 * Must be called from MainActivity.onCreate(savedInstanceState) BEFORE setContent, ViewModels,
 * or any Firebase service (Auth, Firestore, AI Logic).
 */
@Synchronized
fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        val appContext = context.applicationContext ?: context
        if (FirebaseApp.getApps(appContext).isEmpty()) {
            FirebaseApp.initializeApp(appContext)
        }

        val siteKey = resolveRecaptchaSiteKey(context)
        val mode = resolveAppCheckProviderMode(BuildConfig.DEBUG, siteKey)
        lastConfiguredMode = mode

        when (mode) {
            AppCheckProviderMode.DEBUG -> {
                val persisted = persistDebugTokenSynchronously(context, intent)
                if (!persisted && !hasPersistedDebugSecret(context)) {
                    Log.w(
                        TAG,
                        "No FIREBASE_APPCHECK_DEBUG_TOKEN extra or cached debug secret found. " +
                            "Standalone debug APKs must register the Firebase App Check debug token " +
                            "printed by DebugAppCheckProvider in Firebase Console > App Check."
                    )
                }
                if (!appCheckProviderInstalled) {
                    val appCheck = FirebaseAppCheck.getInstance()
                    appCheck.installAppCheckProviderFactory(
                        DebugAppCheckProviderFactory.getInstance()
                    )
                    appCheck.setTokenAutoRefreshEnabled(true)
                    appCheckProviderInstalled = true
                    Log.d(TAG, "DebugAppCheckProviderFactory installed with auto-refresh enabled.")
                }
            }
            AppCheckProviderMode.RECAPTCHA -> {
                if (!appCheckProviderInstalled && !siteKey.isNullOrBlank()) {
                    val appCheck = FirebaseAppCheck.getInstance()
                    appCheck.installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                    )
                    appCheck.setTokenAutoRefreshEnabled(true)
                    appCheckProviderInstalled = true
                    Log.d(TAG, "RecaptchaAppCheckProviderFactory installed with auto-refresh enabled.")
                }
            }
            AppCheckProviderMode.MISSING_RECAPTCHA_KEY -> {
                Log.e(
                    TAG,
                    "recaptcha_site_key is missing, blank, or still set to placeholder " +
                        "($PENDING_RECAPTCHA_PLACEHOLDER). Release App Check attestation cannot succeed " +
                        "until a valid Android reCAPTCHA Enterprise site key is configured."
                )
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    } catch (e: LinkageError) {
        Log.e(TAG, "Linkage error initializing Firebase App Check", e)
    }
}

/**
 * Handles warm-launch intents (MainActivity.onNewIntent) carrying an updated debug token.
 */
fun handleAppCheckNewIntent(context: Context, intent: Intent?) {
    if (!BuildConfig.DEBUG) return
    runCatching {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
        persistDebugTokenSynchronously(context, intent)
    }.onFailure { e ->
        Log.e(TAG, "Failed handling App Check new intent", e)
    }
}

private fun resolveRecaptchaSiteKey(context: Context): String? {
    val resId = context.resources.getIdentifier(
        RECAPTCHA_SITE_KEY_RES,
        "string",
        context.packageName
    )
    if (resId == 0) return null
    return runCatching { context.getString(resId).trim() }.getOrNull()?.takeIf { it.isNotBlank() }
}

/**
 * Forces a single App Check token refresh via the active provider (never bypasses enforcement).
 * Returns true if a non-blank token was returned.
 */
suspend fun refreshAppCheckToken(forceRefresh: Boolean = true): Boolean {
    return try {
        val result = FirebaseAppCheck.getInstance()
            .getAppCheckToken(forceRefresh)
            .await()
        val ok = result.token.isNotBlank()
        if (BuildConfig.DEBUG) {
            Log.d(TAG, "App Check token refresh completed (valid=$ok, mode=$lastConfiguredMode)")
        }
        ok
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "App Check token refresh failed", e)
        false
    }
}

/**
 * Returns the active App Check debug secret in DEBUG builds only (never in release builds)
 * so an authenticated admin running a standalone debug APK can inspect and copy it in-app.
 */
suspend fun ensureAndReadDebugAppCheckSecret(context: Context): String? {
    if (!BuildConfig.DEBUG) return null
    return runCatching {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
        runCatching { FirebaseAppCheck.getInstance().getAppCheckToken(false).await() }
        val app = FirebaseApp.getInstance()
        val prefs = context.getSharedPreferences(
            "$APP_CHECK_DEBUG_STORE_PREFIX${app.persistenceKey}",
            Context.MODE_PRIVATE
        )
        prefs.getString(APP_CHECK_DEBUG_SECRET_KEY, null)?.trim()?.takeIf { it.isNotBlank() }
    }.getOrNull()
}

fun getAppCheckModeSummary(context: Context): String {
    val siteKey = resolveRecaptchaSiteKey(context)
    val buildLabel = if (BuildConfig.DEBUG) "DEBUG" else "RELEASE"
    val versionLabel = "v${BuildConfig.VERSION_NAME} (#${BuildConfig.VERSION_CODE})"
    return when (resolveAppCheckProviderMode(BuildConfig.DEBUG, siteKey)) {
        AppCheckProviderMode.DEBUG -> "$buildLabel $versionLabel • Debug Provider"
        AppCheckProviderMode.RECAPTCHA -> "$buildLabel $versionLabel • Release Provider (reCAPTCHA ${siteKey?.take(8).orEmpty()}...)"
        AppCheckProviderMode.MISSING_RECAPTCHA_KEY -> "$buildLabel $versionLabel • Missing reCAPTCHA site key"
    }
}

/**
 * Forces an App Check token fetch and inspects whether Firebase returned a real JWT
 * or a placeholder error token (never exposes the raw valid JWT itself).
 */
suspend fun diagnoseAppCheckForAdmin(context: Context): String =
    buildAppCheckDiagnosticReport(context, triggerError = null)

/**
 * Builds a copy-ready diagnostic report pinpointing exactly why Firebase App Check
 * (or an AI request protected by it) failed. Never exposes a valid raw JWT.
 */
suspend fun buildAppCheckDiagnosticReport(
    context: Context,
    triggerError: Throwable? = null,
    featureLabel: String = "AI Coach Notifications"
): String {
    runCatching {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
    }
    val opts = runCatching { FirebaseApp.getInstance().options }.getOrNull()
    val siteKey = resolveRecaptchaSiteKey(context)
    val mode = resolveAppCheckProviderMode(BuildConfig.DEBUG, siteKey)
    val buildLabel = if (BuildConfig.DEBUG) "DEBUG" else "RELEASE"
    val hasDebugSecret = if (BuildConfig.DEBUG) hasPersistedDebugSecret(context) else false
    val timestamp = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US)
        .format(java.util.Date())
    val triggerChain = triggerError?.let { formatExceptionChain(it) }

    val tokenProbeLine = try {
        val result = FirebaseAppCheck.getInstance()
            .getAppCheckToken(true)
            .await()
        val token = result.token
        val parts = token.split(".")
        when {
            token.isBlank() -> "FAILED: Empty token returned by FirebaseAppCheck"
            parts.size == 1 -> {
                val decoded = runCatching {
                    String(Base64.decode(token, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING))
                }.getOrNull()
                val errDetail = runCatching { JSONObject(decoded.orEmpty()).optString("error") }.getOrNull()
                if (!errDetail.isNullOrBlank()) {
                    "FAILED (SDK placeholder error): $errDetail"
                } else {
                    "FAILED (non-JWT token returned, len=${token.length})"
                }
            }
            parts.size == 3 -> {
                val minsLeft = ((result.expireTimeMillis - System.currentTimeMillis()) / 60_000L).coerceAtLeast(0L)
                "OK (valid JWT issued, ~${minsLeft}m TTL)"
            }
            else -> "FAILED (unexpected token format: parts=${parts.size}, len=${token.length})"
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        "FAILED: ${formatExceptionChain(e)}"
    }

    val likelyCause = inferAppCheckRootCause(
        mode = mode,
        hasDebugSecret = hasDebugSecret,
        tokenProbe = tokenProbeLine,
        triggerChain = triggerChain,
        packageName = context.packageName
    )

    return buildString {
        appendLine("=== English Yatra App Check Diagnostic ===")
        appendLine("Time: $timestamp")
        appendLine("Feature: $featureLabel")
        appendLine("Device: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL} • Android ${android.os.Build.VERSION.RELEASE} (API ${android.os.Build.VERSION.SDK_INT})")
        appendLine("App: ${context.packageName} • $buildLabel v${BuildConfig.VERSION_NAME} (#${BuildConfig.VERSION_CODE})")
        appendLine("Firebase Project: ${opts?.projectId ?: "none"} | AppId: ${opts?.applicationId?.takeLast(14) ?: "none"}")
        appendLine("Provider Mode: $mode")
        appendLine("reCAPTCHA Key: ${siteKey?.let { "${it.take(10)}...${it.takeLast(4)}" } ?: "MISSING"}")
        if (BuildConfig.DEBUG) {
            appendLine("Debug Secret Cached: ${if (hasDebugSecret) "YES" else "NO"}")
        }
        appendLine("Token Probe: $tokenProbeLine")
        if (!triggerChain.isNullOrBlank()) {
            appendLine("Request Error: $triggerChain")
        }
        append("Likely Cause: $likelyCause")
    }
}

/**
 * Formats a concise, copy-ready exception chain without leaking valid tokens.
 */
fun formatExceptionChain(throwable: Throwable?, maxDepth: Int = 5): String {
    if (throwable == null) return "Unknown error"
    val parts = mutableListOf<String>()
    var cur: Throwable? = throwable
    var depth = 0
    while (cur != null && depth < maxDepth) {
        val rawMsg = cur.localizedMessage?.trim()
            ?.replace(Regex("eyJ[A-Za-z0-9_-]{12,}\\.[A-Za-z0-9_-]{12,}\\.[A-Za-z0-9_-]{12,}"), "[JWT_REDACTED]")
            ?.take(240)
        val entry = if (!rawMsg.isNullOrBlank()) "${cur.javaClass.simpleName}: $rawMsg" else cur.javaClass.simpleName
        if (parts.none { it == entry }) parts.add(entry)
        cur = cur.cause
        depth++
    }
    return parts.joinToString(" -> ")
}

private fun inferAppCheckRootCause(
    mode: AppCheckProviderMode,
    hasDebugSecret: Boolean,
    tokenProbe: String,
    triggerChain: String?,
    packageName: String
): String {
    val combined = "${tokenProbe}\n${triggerChain.orEmpty()}".lowercase()
    return when {
        mode == AppCheckProviderMode.MISSING_RECAPTCHA_KEY ->
            "Release build is missing a valid recaptcha_site_key string resource (or still uses the placeholder). Add a valid Android reCAPTCHA Enterprise site key and rebuild."
        "unable to resolve host" in combined || "unknownhostexception" in combined || "network" in combined || "timed out" in combined ->
            "Device could not reach Firebase App Check servers. Check internet/DNS/VPN/firewall and retry."
        "too many attempts" in combined ->
            "App Check temporarily rate-limited this device (too many failed token requests). Wait a few minutes before retrying."
        mode == AppCheckProviderMode.DEBUG && (!hasDebugSecret || "placeholder error" in combined || "403" in combined || "attestation" in combined || "token is invalid" in combined) ->
            "DEBUG build token is not registered or was rejected by Firebase App Check. Copy this device's debug token (Admin > App Check) and add it in Firebase Console > App Check > Manage debug tokens."
        "recaptcha" in combined || "site key" in combined || "invalid key" in combined || "package" in combined && "mismatch" in combined ->
            "reCAPTCHA Enterprise rejected attestation for $packageName. Verify the Android site key package name and SHA-256 certificate in Google Cloud / Firebase Console > App Check."
        "403" in combined || "permission_denied" in combined || "unauthenticated" in combined || "attestation" in combined || "app check" in combined ->
            if (tokenProbe.startsWith("OK")) {
                "Device obtained a valid JWT, so the server rejected the API call. Check Firebase Console > App Check > Apps registration for $packageName and verify Firebase AI Logic / API enforcement settings."
            } else {
                "Firebase App Check failed to issue a valid token. Verify the exact error line above in Firebase Console > App Check > Apps for $packageName."
            }
        tokenProbe.startsWith("OK") && !triggerChain.isNullOrBlank() ->
            "App Check token succeeded locally, so the failure happened during the AI backend call — check Request Error above."
        tokenProbe.startsWith("OK") ->
            "App Check token probe succeeded with no error."
        else ->
            "Inspect Token Probe and Request Error above for the exact SDK error message."
    }
}

/**
 * Detects invalid/expired/missing Firebase App Check attestation errors across Firebase SDK
 * exception types without depending on brittle subclass matching alone.
 */
fun isLikelyAppCheckError(throwable: Throwable?): Boolean {
    var cur = throwable
    var depth = 0
    while (cur != null && depth < 5) {
        val className = cur.javaClass.simpleName.lowercase()
        val msg = cur.message.orEmpty().lowercase()
        if ("appcheck" in className) return true
        if (
            "app check" in msg ||
            "appcheck" in msg ||
            "attestation" in msg ||
            "firebase app check token is invalid" in msg ||
            "too many attempts" in msg && "app check" in msg
        ) {
            return true
        }
        cur = cur.cause
        depth++
    }
    return false
}

/**
 * Formats AI request errors into clear, actionable messages while keeping real backend
 * failures transparent and never masking invalid App Check configuration.
 */
fun formatAiUserError(
    throwable: Throwable?,
    isDebugBuild: Boolean = BuildConfig.DEBUG,
    fallback: String = "AI Tutor could not respond right now."
): String {
    if (isLikelyAppCheckError(throwable)) {
        val detail = throwable?.localizedMessage?.trim().orEmpty()
            .takeIf { it.isNotBlank() && "debug apk" !in it.lowercase() }
            ?.take(140)
        return if (isDebugBuild) {
            "App verification failed (Firebase App Check token is invalid). " +
                "Tap Retry to refresh the token. If you installed a standalone debug APK, " +
                "register its App Check debug token in Firebase Console > App Check."
        } else {
            val base = "App verification failed (Firebase App Check token is invalid). " +
                "Please check your internet connection, ensure the app is up to date, and tap Retry."
            if (detail != null && detail != "Firebase App Check token is invalid.") {
                "$base ($detail)"
            } else {
                base
            }
        }
    }
    val raw = throwable?.localizedMessage?.trim().orEmpty()
    return raw.ifBlank { fallback }
}
