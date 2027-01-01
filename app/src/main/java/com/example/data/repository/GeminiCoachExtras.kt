package com.example.data.repository

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val EXTRAS_TAG = "GeminiCoachExtras"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

data class JournalPolishResult(
    val casual: String,
    val polished: String,
    val professional: String,
    val tipGujarati: String,
    val mistakesToRemember: List<String>
)

data class InterviewScorecard(
    val clarity: Int,
    val vocabulary: Int,
    val structure: Int,
    val confidence: Int,
    val overallScore: Int,
    val strength: String,
    val improvement: String,
    val upgradedAnswer: String,
    val tipGujarati: String
)

/**
 * Firebase AI Logic backend for Micro-Journal Polish, Mock Interview Scorecard,
 * and hands-free Live Voice Conversation Coach.
 */
class GeminiCoachExtras {

    private val journalSchema = Schema.obj(
        properties = mapOf(
            "casual" to Schema.string(description = "Warm natural everyday English version"),
            "polished" to Schema.string(description = "Clear fluent intermediate-advanced English version"),
            "professional" to Schema.string(description = "Crisp workplace/executive English version"),
            "tipGujarati" to Schema.string(description = "Encouraging short explanation in natural Gujarati"),
            "mistakesToRemember" to Schema.array(
                items = Schema.string(),
                description = "Up to 3 short correction notes like 'go -> went (past tense)'"
            )
        )
    )

    private val interviewSchema = Schema.obj(
        properties = mapOf(
            "clarity" to Schema.integer(description = "Score 0 to 100"),
            "vocabulary" to Schema.integer(description = "Score 0 to 100"),
            "structure" to Schema.integer(description = "Score 0 to 100 based on STAR/PREP"),
            "confidence" to Schema.integer(description = "Score 0 to 100"),
            "overallScore" to Schema.integer(description = "Overall score 0 to 100"),
            "strength" to Schema.string(description = "One concrete strength in English"),
            "improvement" to Schema.string(description = "One specific thing to improve in English"),
            "upgradedAnswer" to Schema.string(description = "Polished 3-sentence model answer"),
            "tipGujarati" to Schema.string(description = "Short warm coaching tip in Gujarati")
        )
    )

    private fun createJsonModel(modelName: String, level: ThinkingLevel, schema: Schema): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryJournalModel by lazy { createJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, journalSchema) }
    private val fallbackJournalModel by lazy { createJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, journalSchema) }

    private val primaryInterviewModel by lazy { createJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, interviewSchema) }
    private val fallbackInterviewModel by lazy { createJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, interviewSchema) }

    private fun createLiveVoiceModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(
                    """
                    You are Mitra, a warm real-time spoken English conversation partner for Gujarati learners.
                    Rules for voice conversation:
                    - Reply in 2 to 3 short, natural, spoken sentences (no markdown, no bullets, no emojis).
                    - If the learner made a clear grammar mistake, weave one gentle 1-line fix naturally.
                    - End with one friendly short question so they can immediately speak back.
                    """.trimIndent()
                )
            },
            generationConfig = generationConfig {
                maxOutputTokens = 512
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryVoiceModel by lazy { createLiveVoiceModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val fallbackVoiceModel by lazy { createLiveVoiceModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(EXTRAS_TAG, "Primary model timed out; switching to fallback", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(EXTRAS_TAG, "Primary model transient error; switching to fallback", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun polishJournalEntry(entryText: String): JournalPolishResult {
        val prompt = """
            The learner wrote this short daily journal entry (may contain English or mixed Gujarati+English):
            "$entryText"

            Return three natural English rewrites: casual, polished, and professional.
            Include a warm short Gujarati tip and up to 3 specific corrections in `mistakesToRemember`.
        """.trimIndent()

        val jsonStr = runWithFallback(primaryJournalModel, fallbackJournalModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buf.append(chunk.text.orEmpty())
            }
            buf.toString()
        }
        val root = JSONObject(jsonStr)
        val arr = root.optJSONArray("mistakesToRemember") ?: JSONArray()
        val mistakes = (0 until arr.length()).map { arr.optString(it) }.filter { it.isNotBlank() }.take(3)
        return JournalPolishResult(
            casual = root.optString("casual"),
            polished = root.optString("polished"),
            professional = root.optString("professional"),
            tipGujarati = root.optString("tipGujarati"),
            mistakesToRemember = mistakes
        )
    }

    suspend fun evaluateInterviewAnswer(role: String, question: String, answer: String, fillerCount: Int): InterviewScorecard {
        val prompt = """
            You are evaluating a mock job interview answer for the role "$role".
            Question: "$question"
            Candidate answer: "$answer"
            Detected filler words count: $fillerCount

            Score clarity, vocabulary, structure (STAR/PREP), confidence, and overallScore (0-100).
            Give one concrete strength, one improvement, a polished 3-sentence upgradedAnswer, and a short warm Gujarati tip.
        """.trimIndent()

        val jsonStr = runWithFallback(primaryInterviewModel, fallbackInterviewModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buf.append(chunk.text.orEmpty())
            }
            buf.toString()
        }
        val root = JSONObject(jsonStr)
        return InterviewScorecard(
            clarity = root.optInt("clarity", 70).coerceIn(0, 100),
            vocabulary = root.optInt("vocabulary", 70).coerceIn(0, 100),
            structure = root.optInt("structure", 70).coerceIn(0, 100),
            confidence = root.optInt("confidence", 70).coerceIn(0, 100),
            overallScore = root.optInt("overallScore", 70).coerceIn(0, 100),
            strength = root.optString("strength"),
            improvement = root.optString("improvement"),
            upgradedAnswer = root.optString("upgradedAnswer"),
            tipGujarati = root.optString("tipGujarati")
        )
    }

    suspend fun sendVoiceTurn(history: List<Content>, spokenText: String): String {
        return runWithFallback(primaryVoiceModel, fallbackVoiceModel) { model ->
            val chat = model.startChat(history = history)
            val buf = StringBuilder()
            chat.sendMessageStream(spokenText).collect { chunk ->
                buf.append(chunk.text.orEmpty())
            }
            buf.toString().trim()
        }
    }
}
