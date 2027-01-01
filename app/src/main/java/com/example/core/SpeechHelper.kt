package com.example.core

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/**
 * Shared singleton bilingual TTS engine.
 * - Reused across all screens so navigation is instant (no per-screen IPC rebinding).
 * - Auto-detects Gujarati Unicode script (\u0A80..\u0AFF) and splits mixed text into
 *   separate Gujarati and English segments, routing each to the highest-quality voice.
 * - Strips markdown symbols and emoji noise so speech sounds warm and human.
 */
class TtsManager private constructor(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    @Volatile private var ready = false
    @Volatile private var gujaratiVoice: Voice? = null
    @Volatile private var englishVoice: Voice? = null
    @Volatile var gujaratiVoiceAvailable: Boolean = false
        private set

    private val gujaratiLocale = Locale("gu", "IN")
    private val indianEnglishLocale = Locale("en", "IN")

    private val markdownNoiseRegex = Regex("[*_`#~>\\-]{2,}|[*_`#~]")
    private val gujaratiCharRegex = Regex("[\\u0A80-\\u0AFF]")
    private val emojiRegex = Regex("[\\x{1F300}-\\x{1FAFF}\\x{2600}-\\x{27BF}]")

    init {
        try {
            tts = TextToSpeech(appContext) { status ->
                ready = status == TextToSpeech.SUCCESS
                if (ready) {
                    selectBestVoices()
                }
            }
        } catch (e: Exception) {
            Log.e("TtsManager", "TTS init failed", e)
        }
    }

    private fun voiceQualityScore(v: Voice, preferredCountry: String): Int {
        var score = 0
        val name = v.name.lowercase(Locale.ROOT)
        if (v.locale.country.equals(preferredCountry, ignoreCase = true)) score += 30
        if (name.contains("neural") || name.contains("wavenet") || name.contains("natural")) score += 50
        if (name.contains("network")) score += 15
        if (name.contains("female") || name.contains("f00") || name.contains("gua") || name.contains("gub")) score += 5
        score += when (v.quality) {
            Voice.QUALITY_VERY_HIGH -> 40
            Voice.QUALITY_HIGH -> 30
            Voice.QUALITY_NORMAL -> 15
            else -> 0
        }
        return score
    }

    private fun selectBestVoices() {
        val engine = tts ?: return
        try {
            val allVoices = engine.voices.orEmpty()
            gujaratiVoice = allVoices
                .filter { it.locale.language.equals("gu", ignoreCase = true) }
                .maxByOrNull { voiceQualityScore(it, "IN") }
            gujaratiVoiceAvailable = gujaratiVoice != null ||
                engine.isLanguageAvailable(gujaratiLocale) >= TextToSpeech.LANG_AVAILABLE

            englishVoice = allVoices
                .filter { it.locale.language.equals("en", ignoreCase = true) }
                .maxByOrNull { voiceQualityScore(it, "IN") }

            // Set sensible default to English-IN
            if (englishVoice != null) {
                engine.voice = englishVoice
            } else {
                val res = engine.setLanguage(indianEnglishLocale)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.setLanguage(Locale.US)
                }
            }
            engine.setSpeechRate(0.92f)
            engine.setPitch(1.0f)
        } catch (e: Exception) {
            Log.e("TtsManager", "Voice selection failed", e)
        }
    }

    private fun cleanForSpeech(raw: String): String =
        raw.replace(markdownNoiseRegex, " ")
            .replace(emojiRegex, " ")
            .replace(Regex("\\s+"), " ")
            .trim()

    private fun applyLanguage(isGujarati: Boolean, slow: Boolean) {
        val engine = tts ?: return
        if (isGujarati) {
            val bestGu = gujaratiVoice
            if (bestGu != null) {
                engine.voice = bestGu
            } else {
                val res = engine.setLanguage(gujaratiLocale)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    // Hindi-IN reads Indic script far more naturally than English-US if gu-IN isn't installed
                    val hiRes = engine.setLanguage(Locale("hi", "IN"))
                    if (hiRes == TextToSpeech.LANG_MISSING_DATA || hiRes == TextToSpeech.LANG_NOT_SUPPORTED) {
                        engine.setLanguage(indianEnglishLocale)
                    }
                }
            }
            engine.setSpeechRate(if (slow) 0.68f else 0.88f)
            engine.setPitch(1.02f)
        } else {
            val bestEn = englishVoice
            if (bestEn != null) {
                engine.voice = bestEn
            } else {
                val res = engine.setLanguage(indianEnglishLocale)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.setLanguage(Locale.US)
                }
            }
            engine.setSpeechRate(if (slow) 0.70f else 0.94f)
            engine.setPitch(1.0f)
        }
    }

    /**
     * Splits mixed Gujarati + English strings into contiguous language segments so
     * Gujarati words are ALWAYS spoken by a Gujarati voice and English words by an English voice.
     */
    private fun splitBilingualSegments(text: String): List<Pair<Boolean, String>> {
        val result = mutableListOf<Pair<Boolean, String>>()
        val current = StringBuilder()
        var currentIsGu: Boolean? = null

        val tokens = text.split(Regex("(?<=[,.!?।;:\\n])\\s*|\\s+(?=[,.!?।;:])|(?<=\\s)"))
        for (token in tokens) {
            val trimmed = token.trim()
            if (trimmed.isEmpty()) continue
            val tokenHasGu = gujaratiCharRegex.containsMatchIn(trimmed)
            val tokenHasLatin = trimmed.any { it in 'a'..'z' || it in 'A'..'Z' }
            val segIsGu = when {
                tokenHasGu && !tokenHasLatin -> true
                tokenHasLatin && !tokenHasGu -> false
                tokenHasGu -> true
                else -> currentIsGu ?: false
            }
            if (currentIsGu == null || currentIsGu == segIsGu) {
                currentIsGu = segIsGu
                if (current.isNotEmpty()) current.append(' ')
                current.append(trimmed)
            } else {
                result.add(currentIsGu to current.toString())
                current.clear()
                currentIsGu = segIsGu
                current.append(trimmed)
            }
        }
        if (current.isNotEmpty() && currentIsGu != null) {
            result.add(currentIsGu to current.toString())
        }
        return result
    }

    fun speak(text: String, slow: Boolean = false) {
        if (!ready) return
        val cleaned = cleanForSpeech(text)
        if (cleaned.isEmpty()) return
        try {
            val segments = splitBilingualSegments(cleaned)
            val engine = tts ?: return
            if (segments.isEmpty()) return

            engine.stop()
            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
            }
            segments.forEachIndexed { idx, (isGu, segText) ->
                applyLanguage(isGujarati = isGu, slow = slow)
                val mode = if (idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                engine.speak(segText, mode, params, "ey_${System.nanoTime()}_$idx")
            }
        } catch (e: Exception) {
            Log.e("TtsManager", "TTS speak failed", e)
        }
    }

    fun speakGujarati(text: String, slow: Boolean = false) {
        if (!ready) return
        val cleaned = cleanForSpeech(text)
        if (cleaned.isEmpty()) return
        try {
            applyLanguage(isGujarati = true, slow = slow)
            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
            }
            tts?.speak(cleaned, TextToSpeech.QUEUE_FLUSH, params, "ey_gu_${System.nanoTime()}")
        } catch (e: Exception) {
            Log.e("TtsManager", "Gujarati TTS speak failed", e)
        }
    }

    fun speakWithAccent(text: String, localeTag: String = "en-IN", speechRate: Float = 1.0f) {
        if (!ready) return
        val cleaned = cleanForSpeech(text)
        if (cleaned.isEmpty()) return
        try {
            val engine = tts ?: return
            val targetLocale = Locale.forLanguageTag(localeTag)
            val allVoices = engine.voices.orEmpty()
            val bestForLocale = allVoices
                .filter {
                    it.locale.language.equals(targetLocale.language, ignoreCase = true) &&
                        it.locale.country.equals(targetLocale.country, ignoreCase = true)
                }
                .maxByOrNull { voiceQualityScore(it, targetLocale.country) }
            if (bestForLocale != null) {
                engine.voice = bestForLocale
            } else {
                val res = engine.setLanguage(targetLocale)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    applyLanguage(isGujarati = false, slow = speechRate < 0.85f)
                }
            }
            engine.setSpeechRate(speechRate.coerceIn(0.6f, 1.5f))
            engine.setPitch(1.0f)
            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
            }
            engine.stop()
            engine.speak(cleaned, TextToSpeech.QUEUE_FLUSH, params, "ey_acc_${System.nanoTime()}")
        } catch (e: Exception) {
            Log.e("TtsManager", "Accent TTS speak failed", e)
        }
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
    }

    fun openTtsVoiceSettings(context: Context) {
        runCatching {
            val intent = Intent("com.android.settings.TTS_SETTINGS").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    companion object {
        @Volatile
        private var instance: TtsManager? = null

        fun getInstance(context: Context): TtsManager =
            instance ?: synchronized(this) {
                instance ?: TtsManager(context.applicationContext).also { instance = it }
            }
    }
}

@Composable
fun rememberTtsManager(): TtsManager {
    val context = LocalContext.current
    return remember { TtsManager.getInstance(context) }
}

class SpeechInputHelper(context: Context) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null
    private var isActive = false
    private var lastPartial = ""
    private var retriedBusy = false

    val isAvailable: Boolean
        get() = try {
            SpeechRecognizer.isRecognitionAvailable(appContext)
        } catch (_: Exception) {
            false
        }

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) block()
        else mainHandler.post(block)
    }

    private fun buildIntent(languageTag: String): Intent =
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, languageTag)
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, appContext.packageName)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 1500L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2200L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1800L)
        }

    /**
     * System voice recognition popup intent for devices where headless SpeechRecognizer
     * is unavailable or returns audio/client errors.
     */
    fun createVoicePopupIntent(
        languageTag: String = "en-IN",
        prompt: String = "Speak clearly in English"
    ): Intent = buildIntent(languageTag).apply {
        putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
    }

    fun startListening(
        languageTag: String = "en-IN",
        onReady: () -> Unit,
        onPartial: (String) -> Unit,
        onResult: (String) -> Unit,
        onError: (String) -> Unit,
        onAudioLevel: (Float) -> Unit = {}
    ) {
        runOnMain {
            // Stop any active TTS playback so the mic never records the app's own voice
            TtsManager.getInstance(appContext).stop()

            if (!isAvailable) {
                onError("Live mic service is unavailable here. Tap \"Voice Popup\" or type your reply.")
                return@runOnMain
            }

            cancelInternal()
            lastPartial = ""
            isActive = true

            try {
                val sr = recognizer ?: SpeechRecognizer.createSpeechRecognizer(appContext).also {
                    recognizer = it
                }
                sr.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        retriedBusy = false
                        runOnMain { onReady() }
                    }

                    override fun onBeginningOfSpeech() {}

                    override fun onRmsChanged(rmsdB: Float) {
                        // Typical SpeechRecognizer RMS ranges roughly from -2 dB (quiet) to 10 dB (loud)
                        val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                        runOnMain { onAudioLevel(normalized) }
                    }

                    override fun onBufferReceived(buffer: ByteArray?) {}

                    override fun onEndOfSpeech() {
                        runOnMain { onAudioLevel(0f) }
                    }

                    override fun onError(error: Int) {
                        runOnMain {
                            onAudioLevel(0f)
                            if (error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY && !retriedBusy) {
                                retriedBusy = true
                                destroy()
                                mainHandler.postDelayed({
                                    startListening(languageTag, onReady, onPartial, onResult, onError, onAudioLevel)
                                }, 280L)
                                return@runOnMain
                            }

                            val preserved = lastPartial.trim()
                            isActive = false
                            lastPartial = ""

                            // Never discard words the user already spoke if silence/no-match fires at the end
                            if (preserved.isNotEmpty() &&
                                (error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT)
                            ) {
                                onResult(preserved)
                                return@runOnMain
                            }

                            val msg = when (error) {
                                SpeechRecognizer.ERROR_AUDIO -> "Microphone audio error. Try again or tap Voice Popup."
                                SpeechRecognizer.ERROR_CLIENT -> "Mic stopped early. Tap again or use Voice Popup."
                                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is needed."
                                SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network error while listening. Check internet and retry."
                                SpeechRecognizer.ERROR_NO_MATCH -> "Could not hear clearly. Hold closer and speak slowly."
                                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Microphone is busy. Please wait a second and try again."
                                SpeechRecognizer.ERROR_SERVER -> "Voice server error. Please try again."
                                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected. Tap the mic and speak clearly."
                                SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
                                SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE -> "Language pack unavailable. Try Voice Popup."
                                else -> "Recording stopped. Please try again."
                            }
                            onError(msg)
                        }
                    }

                    override fun onResults(results: Bundle?) {
                        runOnMain {
                            onAudioLevel(0f)
                            isActive = false
                            retriedBusy = false
                            val candidates = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                            val best = candidates.firstOrNull { it.isNotBlank() }?.trim()
                                ?: lastPartial.trim()
                            lastPartial = ""
                            if (best.isNotEmpty()) onResult(best)
                            else onError("No words recognized. Tap mic and try again.")
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        runOnMain {
                            val text = partialResults
                                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                                ?.firstOrNull { it.isNotBlank() }
                                ?.trim()
                                .orEmpty()
                            if (text.isNotEmpty()) {
                                lastPartial = text
                                onPartial(text)
                            }
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
                sr.startListening(buildIntent(languageTag))
            } catch (e: Exception) {
                Log.e("SpeechInput", "startListening failed", e)
                isActive = false
                destroy()
                onError("Could not start live mic. Try \"Voice Popup\" instead.")
            }
        }
    }

    /**
     * Gracefully tells Android the user finished speaking so onResults() is delivered
     * instead of dropping the final phrase.
     */
    fun finishListening() {
        runOnMain {
            if (!isActive) return@runOnMain
            try {
                recognizer?.stopListening()
            } catch (_: Exception) {
                isActive = false
            }
        }
    }

    private fun cancelInternal() {
        try {
            if (isActive) recognizer?.cancel()
        } catch (_: Exception) {
        }
        isActive = false
    }

    fun stop() {
        runOnMain {
            cancelInternal()
            lastPartial = ""
        }
    }

    fun destroy() {
        runOnMain {
            cancelInternal()
            lastPartial = ""
            try {
                recognizer?.destroy()
            } catch (_: Exception) {
            }
            recognizer = null
        }
    }
}
