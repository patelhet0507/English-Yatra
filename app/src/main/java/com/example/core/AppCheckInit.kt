package com.example.core

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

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
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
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
                if (!appCheckProviderInstalled) {
                    val appCheck = FirebaseAppCheck.getInstance()
                    appCheck.installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey!!)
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
    return when (resolveAppCheckProviderMode(BuildConfig.DEBUG, siteKey)) {
        AppCheckProviderMode.DEBUG -> "Debug Provider (requires registered debug token on standalone APKs)"
        AppCheckProviderMode.RECAPTCHA -> "Release Provider (reCAPTCHA Enterprise active)"
        AppCheckProviderMode.MISSING_RECAPTCHA_KEY -> "Release Provider missing reCAPTCHA site key"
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
        return if (isDebugBuild) {
            "App verification failed (Firebase App Check token is invalid). " +
                "Tap Retry to refresh the token. If you installed a standalone debug APK, " +
                "register its App Check debug token in Firebase Console > App Check."
        } else {
            "App verification failed (Firebase App Check token is invalid). " +
                "Please check your internet connection, ensure the app is up to date, and tap Retry."
        }
    }
    val raw = throwable?.localizedMessage?.trim().orEmpty()
    return raw.ifBlank { fallback }
}
