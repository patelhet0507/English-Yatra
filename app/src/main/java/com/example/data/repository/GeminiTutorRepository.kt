package com.example.data.repository

import android.graphics.Bitmap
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
import com.example.core.isLikelyAppCheckError
import com.example.core.isNonRetryableAppCheckFailure
import com.example.core.refreshAppCheckToken
import com.example.data.model.CourseLevel
import com.example.data.model.GeneratedLevelRecord
import com.example.data.model.Lesson
import com.example.data.model.LessonExample
import com.example.data.model.LessonQuestion
import com.example.data.model.QuestionType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "GeminiTutorRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

data class TranslationEvaluation(
    val score: Int,
    val isCorrect: Boolean,
    val suggestedEnglish: String,
    val feedbackGujarati: String,
    val grammarTipGujarati: String
)

data class TutorChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)

data class MessagePolishResult(
    val subject: String,
    val polishedEnglish: String,
    val tipGujarati: String
)

class GeminiTutorRepository {

    private val translationSchema = Schema.obj(
        properties = mapOf(
            "score" to Schema.integer(description = "Score from 0 to 100"),
            "isCorrect" to Schema.boolean(description = "True if the English translation conveys the meaning accurately"),
            "suggestedEnglish" to Schema.string(description = "Natural, accurate English translation"),
            "feedbackGujarati" to Schema.string(description = "Warm, encouraging feedback written in natural Gujarati"),
            "grammarTipGujarati" to Schema.string(description = "Short grammar or vocabulary explanation in Gujarati")
        )
    )

    private fun createChatModel(modelName: String, level: ThinkingLevel, gujaratiMode: Boolean): GenerativeModel {
        val sysText = if (gujaratiMode) {
            """
            You are Mitra (મિત્ર), a warm, encouraging English tutor for native Gujarati speakers on the English Yatra app.
            Rules:
            - Explain grammar, mistakes, and new vocabulary in simple, natural Gujarati (ગુજરાતી).
            - Give English pronunciation tips in Gujarati script when helpful.
            - Gently correct the learner's English sentences without ever shaming them.
            - Always encourage them to reply with a short English sentence and ask a simple follow-up question.
            - Keep replies concise, friendly, and formatted clearly.
            """.trimIndent()
        } else {
            """
            You are Mitra, an encouraging English conversation partner for Gujarati learners practicing fluency.
            Rules:
            - Respond primarily in natural, clear English suited to intermediate learners.
            - Gently fix any grammar or phrasing mistake at the end under a brief "Quick Tip:" note.
            - Ask one engaging follow-up question to keep the conversation flowing.
            - Keep responses concise and supportive.
            """.trimIndent()
        }
        return Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(sysText) },
            generationConfig = generationConfig {
                maxOutputTokens = 1024
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )
    }

    private fun createEvaluatorModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = translationSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryGuModel by lazy { createChatModel("gemini-4-hydrogen", ThinkingLevel.LOW, true) }
    private val fallbackGuModel by lazy { createChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, true) }

    private val primaryEnModel by lazy { createChatModel("gemini-4-hydrogen", ThinkingLevel.LOW, false) }
    private val fallbackEnModel by lazy { createChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, false) }

    private val primaryEvalModel by lazy { createEvaluatorModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val fallbackEvalModel by lazy { createEvaluatorModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

    private fun isTransientFailure(e: Exception): Boolean {
        if (isLikelyAppCheckError(e)) return false
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if (NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        return runWithSingleAppCheckRetry {
            try {
                return@runWithSingleAppCheckRetry withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                Log.w(TAG, "Primary model timed out; failing over to flash-lite", e)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!isTransientFailure(e)) throw e
                Log.w(TAG, "Primary model hit transient error; failing over to flash-lite", e)
            }
            withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
        }
    }

    /**
     * Attempts at most ONE legitimate App Check token force-refresh and retry when Firebase
     * rejects a stale/expired token. Never disables or bypasses App Check enforcement.
     */
    private suspend fun <T> runWithSingleAppCheckRetry(
        attemptBlock: suspend () -> T
    ): T {
        return try {
            attemptBlock()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isLikelyAppCheckError(e) || isNonRetryableAppCheckFailure(e)) throw e
            Log.w(TAG, "App Check attestation failed; attempting one forced token refresh.", e)
            val refreshed = refreshAppCheckToken(forceRefresh = true)
            if (!refreshed) {
                throw e
            }
            currentCoroutineContext().ensureActive()
            attemptBlock()
        }
    }

    suspend fun sendChatStream(
        history: List<Content>,
        userMessage: String,
        gujaratiMode: Boolean,
        onChunk: (String) -> Unit
    ): String {
        val primary = if (gujaratiMode) primaryGuModel else primaryEnModel
        val fallback = if (gujaratiMode) fallbackGuModel else fallbackEnModel
        return runWithFallback(primary, fallback) { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun evaluateTranslation(
        gujaratiSentence: String,
        userEnglishAttempt: String
    ): TranslationEvaluation {
        val prompt = """
            Evaluate a Gujarati-speaking learner's English translation.
            Gujarati sentence: "$gujaratiSentence"
            Learner's English attempt: "$userEnglishAttempt"
            Accept valid alternative sentence structures if they convey the same meaning naturally.
            Give encouraging feedback and a concise grammar tip in natural Gujarati.
        """.trimIndent()

        val jsonStr = runWithFallback(primaryEvalModel, fallbackEvalModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        val json = JSONObject(jsonStr)
        return TranslationEvaluation(
            score = json.optInt("score", 0).coerceIn(0, 100),
            isCorrect = json.optBoolean("isCorrect", false),
            suggestedEnglish = json.optString("suggestedEnglish", ""),
            feedbackGujarati = json.optString("feedbackGujarati", ""),
            grammarTipGujarati = json.optString("grammarTipGujarati", "")
        )
    }

    suspend fun reviewSpokenSentence(targetEnglish: String, spokenText: String): String {
        val prompt = """
            The learner is a Gujarati speaker practicing spoken English.
            Target sentence: "$targetEnglish"
            What speech recognition heard: "$spokenText"
            In 2-3 short lines:
            1. Praise what they said well.
            2. Point out any missing/mispronounced word in simple Gujarati.
            3. Suggest one natural spoken variation.
        """.trimIndent()
        return runWithFallback(primaryGuModel, fallbackGuModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buf.append(chunk.text.orEmpty())
            }
            buf.toString()
        }
    }

    private val messagePolishSchema = Schema.obj(
        properties = mapOf(
            "subject" to Schema.string(description = "Short natural email subject line (or empty string for WhatsApp)"),
            "polishedEnglish" to Schema.string(description = "Polished, natural, grammatically accurate English message"),
            "tipGujarati" to Schema.string(description = "Short explanation of improvements made, written in natural Gujarati")
        )
    )

    private val primaryPolishModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = messagePolishSchema
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
            }
        )
    }

    private val fallbackPolishModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = messagePolishSchema
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            }
        )
    }

    suspend fun polishMessage(kind: String, tone: String, rawDraft: String): MessagePolishResult {
        val prompt = """
            You are an expert English writing coach helping a Gujarati speaker.
            Rewrite the draft below into clear, natural, accurate English.
            Message type: $kind
            Desired tone: $tone
            Learner's draft: "$rawDraft"
            Keep the exact meaning. Write tipGujarati in simple natural Gujarati explaining 1-2 key fixes.
        """.trimIndent()
        val jsonStr = runWithFallback(primaryPolishModel, fallbackPolishModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buf.append(chunk.text.orEmpty())
            }
            buf.toString()
        }
        val json = JSONObject(jsonStr)
        return MessagePolishResult(
            subject = json.optString("subject", ""),
            polishedEnglish = json.optString("polishedEnglish", rawDraft),
            tipGujarati = json.optString("tipGujarati", "")
        )
    }

    suspend fun analyzePhoto(bitmap: Bitmap, question: String): String {
        val promptText = """
            You are Mitra, a friendly Gujarati-to-English visual translator and teacher.
            Look closely at the image (it may be a textbook page, signboard, menu, document, or note).
            User question: "${question.ifBlank { "Translate the English text into Gujarati and explain 3 useful words or grammar points." }}"
            Respond clearly with:
            1. Main English text detected
            2. Simple Gujarati meaning (ગુજરાતી અર્થ)
            3. 2-3 useful words with Gujarati pronunciation hints
            Keep it concise and easy to read on a phone screen.
        """.trimIndent()
        val inputContent = content {
            image(bitmap)
            text(promptText)
        }
        return runWithFallback(primaryGuModel, fallbackGuModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(inputContent).collect { chunk ->
                buf.append(chunk.text.orEmpty())
            }
            buf.toString()
        }
    }

    suspend fun sendRoleplayTurn(
        partnerRole: String,
        history: List<Content>,
        userMessage: String
    ): String {
        val prompt = """
            [ROLEPLAY CONTEXT: You are playing a $partnerRole.]
            Stay warmly in character and reply in 1-2 natural English sentences, ending with a natural question or next step.
            Then on a new line after "---", write a brief "Coach Tip (ગુજરાતી):" with a quick politeness/fluency score out of 10 and 1 gentle improvement hint in Gujarati.
            Learner said: "$userMessage"
        """.trimIndent()
        return runWithFallback(primaryEnModel, fallbackEnModel) { model ->
            val chat = model.startChat(history = history)
            val buf = StringBuilder()
            chat.sendMessageStream(prompt).collect { chunk ->
                buf.append(chunk.text.orEmpty())
            }
            buf.toString()
        }
    }

    private val generatedLevelSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short inspiring English title for this level"),
            "titleGu" to Schema.string(description = "Short natural Gujarati title"),
            "subtitle" to Schema.string(description = "Concise English summary of skills covered"),
            "subtitleGu" to Schema.string(description = "Concise Gujarati summary"),
            "lessons" to Schema.array(
                description = "3 progressively harder lessons for this level",
                items = Schema.obj(
                    properties = mapOf(
                        "chapterTitle" to Schema.string(),
                        "chapterTitleGu" to Schema.string(),
                        "title" to Schema.string(),
                        "titleGu" to Schema.string(),
                        "conceptGu" to Schema.string(description = "Warm explanation of the concept in natural Gujarati"),
                        "ruleGu" to Schema.string(description = "Key grammar or usage rule"),
                        "examples" to Schema.array(
                            items = Schema.obj(
                                properties = mapOf(
                                    "english" to Schema.string(),
                                    "gujarati" to Schema.string(),
                                    "pronunciation" to Schema.string()
                                )
                            )
                        ),
                        "questions" to Schema.array(
                            description = "4 varied interactive exercises for this lesson",
                            items = Schema.obj(
                                properties = mapOf(
                                    "prompt" to Schema.string(),
                                    "gujaratiPrompt" to Schema.string(),
                                    "options" to Schema.array(items = Schema.string()),
                                    "correctAnswer" to Schema.string(),
                                    "explanationGu" to Schema.string(),
                                    "skillTag" to Schema.string()
                                )
                            )
                        )
                    )
                )
            )
        )
    )

    private val primaryLevelGenModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = generatedLevelSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
            }
        )
    }

    private val fallbackLevelGenModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = generatedLevelSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            }
        )
    }

    suspend fun generateNextAdvancingLevel(
        nextLevelIndex: Int,
        previousLevelTitle: String,
        completedLessonsCount: Long
    ): GeneratedLevelRecord {
        val gujaratiSupport = (3 - (nextLevelIndex - 10)).coerceIn(0, 3)
        val palette = listOf(0xFF3E6E64L, 0xFFB06A3BL, 0xFF4F5D8AL, 0xFF7D4E6DL, 0xFF588157L, 0xFFC27B66L)
        val colorHex = palette[nextLevelIndex % palette.size]
        val difficultyBand = when {
            nextLevelIndex <= 12 -> "C2 Mastery & Strategic Influence (subtle pragmatics, executive diplomacy, incisive rhetoric)"
            nextLevelIndex <= 16 -> "Thought Leadership & Global Rhetoric (persuasive essays, policy debate, high-stakes negotiation)"
            nextLevelIndex <= 24 -> "Distinguished Eloquence & Editorial Craft (literary nuance, irony, cross-cultural precision, keynote synthesis)"
            else -> "Infinite Adaptive Mastery — Tier ${nextLevelIndex} (academic synthesis, law/ethics nuance, science communication, master storytelling — strictly harder than Level ${nextLevelIndex - 1})"
        }

        val prompt = """
            You are designing Level $nextLevelIndex ("L$nextLevelIndex") for English Yatra, an app teaching English to native Gujarati speakers.
            The learner just mastered "$previousLevelTitle" ($completedLessonsCount lessons completed so far).
            Target difficulty: $difficultyBand — strictly MORE advanced than Level ${nextLevelIndex - 1}.
            Keep Gujarati support around $gujaratiSupport% (minimal English-first immersion with concise Gujarati notes only if truly needed).

            Create exactly 3 distinct lessons. Each lesson MUST include:
            - 2 helpful examples (with natural Gujarati translation and pronunciation in Gujarati script).
            - 4 multiple-choice questions, each with 4 realistic options and `correctAnswer` matching one option EXACTLY.
            Keep text crisp, practical, encouraging, and completely free of markdown.
        """.trimIndent()

        val jsonStr = runWithFallback(primaryLevelGenModel, fallbackLevelGenModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buf.append(chunk.text.orEmpty())
            }
            buf.toString()
        }

        val root = JSONObject(jsonStr)
        return GeneratedLevelRecord(
            id = "lvl_$nextLevelIndex",
            levelIndex = nextLevelIndex.toLong(),
            code = "L$nextLevelIndex",
            title = root.optString("title", "Advanced Mastery $nextLevelIndex").take(120),
            titleGu = root.optString("titleGu", "ઉચ્ચ સ્તર $nextLevelIndex").take(200),
            subtitle = root.optString("subtitle", "Progressive fluency challenges").take(240),
            subtitleGu = root.optString("subtitleGu", "વધુ અદ્યતન અંગ્રેજી અભ્યાસ").take(300),
            gujaratiSupportPercent = gujaratiSupport.toLong(),
            colorHex = colorHex,
            payloadJson = jsonStr.take(58000)
        )
    }
}

fun GeneratedLevelRecord.toCourseLevel(): CourseLevel = CourseLevel(
    index = levelIndex.toInt(),
    code = code.ifBlank { "L$levelIndex" },
    title = title.ifBlank { "Level $levelIndex" },
    titleGu = titleGu,
    subtitle = subtitle,
    subtitleGu = subtitleGu,
    gujaratiSupportPercent = gujaratiSupportPercent.toInt(),
    colorHex = colorHex
)

fun GeneratedLevelRecord.parseLessons(): List<Lesson> {
    if (payloadJson.isBlank()) return emptyList()
    return runCatching {
        val root = JSONObject(payloadJson)
        val arr = root.optJSONArray("lessons") ?: JSONArray()
        (0 until arr.length()).mapNotNull { lIdx ->
            val lo = arr.optJSONObject(lIdx) ?: return@mapNotNull null
            val exArr = lo.optJSONArray("examples") ?: JSONArray()
            val examples = (0 until exArr.length()).mapNotNull { eIdx ->
                val eo = exArr.optJSONObject(eIdx) ?: return@mapNotNull null
                LessonExample(
                    english = eo.optString("english"),
                    gujarati = eo.optString("gujarati"),
                    pronunciation = eo.optString("pronunciation")
                )
            }
            val qArr = lo.optJSONArray("questions") ?: JSONArray()
            val questions = (0 until qArr.length()).mapNotNull { qIdx ->
                val qo = qArr.optJSONObject(qIdx) ?: return@mapNotNull null
                val optArr = qo.optJSONArray("options") ?: JSONArray()
                val options = (0 until optArr.length()).map { optArr.optString(it) }.filter { it.isNotBlank() }
                val correct = qo.optString("correctAnswer").ifBlank { options.firstOrNull().orEmpty() }
                if (options.isEmpty() || correct.isBlank()) return@mapNotNull null
                LessonQuestion(
                    id = "gen_l${levelIndex}_${lIdx + 1}_q${qIdx + 1}",
                    type = QuestionType.MULTIPLE_CHOICE,
                    prompt = qo.optString("prompt", "Choose the best answer."),
                    gujaratiPrompt = qo.optString("gujaratiPrompt", ""),
                    options = options,
                    correctAnswer = correct,
                    explanationGu = qo.optString("explanationGu", ""),
                    skillTag = qo.optString("skillTag", "Mastery")
                )
            }
            if (questions.isEmpty()) return@mapNotNull null
            Lesson(
                id = "gen_l${levelIndex}_${lIdx + 1}",
                levelIndex = levelIndex.toInt(),
                orderInLevel = lIdx + 1,
                chapterTitle = lo.optString("chapterTitle", "Unit ${lIdx + 1}"),
                chapterTitleGu = lo.optString("chapterTitleGu", "એકમ ${lIdx + 1}"),
                title = lo.optString("title", "Lesson ${lIdx + 1}"),
                titleGu = lo.optString("titleGu", "પાઠ ${lIdx + 1}"),
                conceptGu = lo.optString("conceptGu", ""),
                ruleGu = lo.optString("ruleGu", ""),
                xpReward = (90 + (levelIndex.toInt() - 9).coerceAtLeast(1) * 5).coerceAtMost(200),
                examples = examples,
                questions = questions
            )
        }
    }.getOrDefault(emptyList())
}
