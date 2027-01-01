package com.example

import com.example.core.AppCheckProviderMode
import com.example.core.formatAiUserError
import com.example.core.inferAppCheckRootCause
import com.example.core.isLikelyAppCheckError
import com.example.core.isNonRetryableAppCheckFailure
import com.example.core.resolveAppCheckProviderMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppCheckInitTest {

    @Test
    fun `resolveAppCheckProviderMode returns DEBUG for debug builds regardless of site key`() {
        assertEquals(
            AppCheckProviderMode.DEBUG,
            resolveAppCheckProviderMode(isDebugBuild = true, recaptchaSiteKey = null)
        )
        assertEquals(
            AppCheckProviderMode.DEBUG,
            resolveAppCheckProviderMode(isDebugBuild = true, recaptchaSiteKey = "")
        )
        assertEquals(
            AppCheckProviderMode.DEBUG,
            resolveAppCheckProviderMode(
                isDebugBuild = true,
                recaptchaSiteKey = "recaptcha-site-key-pending-publish"
            )
        )
        assertEquals(
            AppCheckProviderMode.DEBUG,
            resolveAppCheckProviderMode(
                isDebugBuild = true,
                recaptchaSiteKey = "6LeFP08uAAAAAJY-6Jeh1ateGX38EqcA1JP3u151"
            )
        )
    }

    @Test
    fun `resolveAppCheckProviderMode guards release builds against missing or placeholder keys`() {
        assertEquals(
            AppCheckProviderMode.MISSING_RECAPTCHA_KEY,
            resolveAppCheckProviderMode(isDebugBuild = false, recaptchaSiteKey = null)
        )
        assertEquals(
            AppCheckProviderMode.MISSING_RECAPTCHA_KEY,
            resolveAppCheckProviderMode(isDebugBuild = false, recaptchaSiteKey = "   ")
        )
        assertEquals(
            AppCheckProviderMode.MISSING_RECAPTCHA_KEY,
            resolveAppCheckProviderMode(
                isDebugBuild = false,
                recaptchaSiteKey = "recaptcha-site-key-pending-publish"
            )
        )
        assertEquals(
            AppCheckProviderMode.RECAPTCHA,
            resolveAppCheckProviderMode(
                isDebugBuild = false,
                recaptchaSiteKey = "6LeFP08uAAAAAJY-6Jeh1ateGX38EqcA1JP3u151"
            )
        )
    }

    @Test
    fun `isLikelyAppCheckError detects direct and nested attestation errors only`() {
        assertTrue(isLikelyAppCheckError(RuntimeException("Firebase App Check token is invalid.")))
        assertTrue(isLikelyAppCheckError(RuntimeException("Attestation failed with HTTP 403")))
        val nested = RuntimeException(
            "Request failed",
            IllegalStateException("Missing AppCheck token")
        )
        assertTrue(isLikelyAppCheckError(nested))
        assertFalse(isLikelyAppCheckError(RuntimeException("Network timeout")))
        assertFalse(isLikelyAppCheckError(null))
    }

    @Test
    fun `formatAiUserError returns actionable App Check guidance for debug and release`() {
        val appCheckErr = RuntimeException("Firebase App Check token is invalid.")
        val debugMsg = formatAiUserError(appCheckErr, isDebugBuild = true)
        assertTrue(debugMsg.contains("Retry"))
        assertTrue(debugMsg.contains("Firebase Console > App Check"))

        val releaseMsg = formatAiUserError(appCheckErr, isDebugBuild = false)
        assertTrue(releaseMsg.contains("Retry"))
        assertFalse(releaseMsg.contains("debug APK"))

        val otherMsg = formatAiUserError(RuntimeException("Quota exceeded"), isDebugBuild = true)
        assertEquals("Quota exceeded", otherMsg)

        val fallbackMsg = formatAiUserError(RuntimeException(""), fallback = "Try again soon.")
        assertEquals("Try again soon.", fallbackMsg)
    }

    @Test
    fun `isNonRetryableAppCheckFailure flags 403 attestation and rate-limit errors`() {
        assertTrue(isNonRetryableAppCheckFailure(RuntimeException("Error returned from API. code: 403 body: App attestation failed.")))
        assertTrue(isNonRetryableAppCheckFailure(RuntimeException("Too many attempts.")))
        assertFalse(isNonRetryableAppCheckFailure(RuntimeException("Firebase App Check token is invalid.")))
        assertFalse(isNonRetryableAppCheckFailure(RuntimeException("Network timeout")))
        assertFalse(isNonRetryableAppCheckFailure(null))
    }

    @Test
    fun `inferAppCheckRootCause pinpoints RECAPTCHA 403 release signing mismatch`() {
        val cause = inferAppCheckRootCause(
            mode = AppCheckProviderMode.RECAPTCHA,
            hasDebugSecret = false,
            tokenProbe = "FAILED: FirebaseException: Error returned from API. code: 403 body: App attestation failed.",
            triggerChain = null,
            packageName = "com.aistudio.englishyatra.kxmpzq",
            maskedSiteKey = "6LeFP08uAA...u151"
        )
        assertTrue(cause.contains("Signing SHA-1 & SHA-256"))
        assertTrue(cause.contains("6LeFP08uAA...u151"))
        assertTrue(cause.contains("com.aistudio.englishyatra.kxmpzq"))
    }
}
