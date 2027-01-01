package com.example.core

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.data.model.UserProfile
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

/**
 * Pure speech pacing, filler-word, and shadowing accuracy helpers.
 */
object VoiceMetrics {
    private val fillerPatterns = listOf(
        "\\bum\\b", "\\buh\\b", "\\berm\\b", "\\blike\\b",
        "\\byou know\\b", "\\bbasically\\b", "\\bactually\\b",
        "\\bi mean\\b", "\\bso yeah\\b"
    ).map { Regex(it, RegexOption.IGNORE_CASE) }

    data class SpeechAnalysis(
        val wordCount: Int,
        val fillerCount: Int,
        val fillersFound: List<String>,
        val wordsPerMinute: Int,
        val paceLabel: String
    )

    fun analyze(transcript: String, durationSeconds: Float): SpeechAnalysis {
        val clean = transcript.trim()
        val words = if (clean.isEmpty()) emptyList() else clean.split(Regex("\\s+")).filter { it.isNotBlank() }
        val found = mutableListOf<String>()
        var count = 0
        for (regex in fillerPatterns) {
            val matches = regex.findAll(clean).toList()
            if (matches.isNotEmpty()) {
                count += matches.size
                found.add(matches.first().value.lowercase())
            }
        }
        val safeMinutes = (durationSeconds.coerceAtLeast(2f)) / 60f
        val wpm = (words.size / safeMinutes).toInt().coerceIn(0, 260)
        val pace = when {
            words.isEmpty() -> "Ready"
            wpm < 95 -> "Slow & careful"
            wpm <= 155 -> "Natural pace"
            else -> "A bit fast"
        }
        return SpeechAnalysis(
            wordCount = words.size,
            fillerCount = count,
            fillersFound = found.distinct(),
            wordsPerMinute = wpm,
            paceLabel = pace
        )
    }

    /** Normalized word-overlap score (0..100) for Audio Shadowing line matching. */
    fun shadowingAccuracy(target: String, spoken: String): Int {
        val norm = { s: String ->
            s.lowercase()
                .replace(Regex("[^a-z0-9'\\s]"), " ")
                .split(Regex("\\s+"))
                .filter { it.isNotBlank() }
        }
        val targetWords = norm(target)
        val spokenSet = norm(spoken).toSet()
        if (targetWords.isEmpty()) return 0
        val matched = targetWords.count { it in spokenSet }
        return ((matched * 100) / targetWords.size).coerceIn(0, 100)
    }
}

/**
 * Generates real multi-platform downloadable PDF milestone certificates using Android PdfDocument.
 */
object CertificatePdfExporter {
    fun generatePdf(context: Context, profile: UserProfile, milestoneTitle: String, milestoneLevel: Int): File? {
        return runCatching {
            val doc = PdfDocument()
            val pageWidth = 842 // A4 Landscape in points
            val pageHeight = 595
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas

            val bgPaint = Paint().apply { color = Color.parseColor("#F6F1E6") }
            canvas.drawRect(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat(), bgPaint)

            val borderPaint = Paint().apply {
                color = Color.parseColor("#18453A")
                style = Paint.Style.STROKE
                strokeWidth = 6f
            }
            canvas.drawRoundRect(RectF(28f, 28f, pageWidth - 28f, pageHeight - 28f), 16f, 16f, borderPaint)

            val innerBorder = Paint().apply {
                color = Color.parseColor("#B8893D")
                style = Paint.Style.STROKE
                strokeWidth = 2f
            }
            canvas.drawRoundRect(RectF(42f, 42f, pageWidth - 42f, pageHeight - 42f), 12f, 12f, innerBorder)

            val eyebrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#B8893D")
                textSize = 14f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                letterSpacing = 0.2f
            }
            canvas.drawText("ENGLISH YATRA  ·  CERTIFICATE OF ACHIEVEMENT", pageWidth / 2f, 118f, eyebrowPaint)

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#18453A")
                textSize = 42f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            }
            canvas.drawText(milestoneTitle, pageWidth / 2f, 185f, titlePaint)

            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#626C64")
                textSize = 16f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("This certifies that", pageWidth / 2f, 245f, subPaint)

            val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1E2722")
                textSize = 46f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            val safeName = profile.displayName.trim().ifBlank { "English Yatra Traveller" }
            canvas.drawText(safeName, pageWidth / 2f, 310f, namePaint)

            val linePaint = Paint().apply {
                color = Color.parseColor("#DDD4C1")
                strokeWidth = 2f
            }
            canvas.drawLine(190f, 330f, pageWidth - 190f, 330f, linePaint)

            val descPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#47534C")
                textSize = 16f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(
                "has successfully reached Level $milestoneLevel with ${profile.lessonsCompleted} lessons completed",
                pageWidth / 2f,
                372f,
                descPaint
            )
            canvas.drawText(
                "${profile.xp} Total XP  ·  ${profile.wordsLearned} Words Learned  ·  ${profile.streakDays}-Day Streak",
                pageWidth / 2f,
                404f,
                descPaint
            )

            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#626C64")
                textSize = 13f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("Issued on ${DateUtils.todayKey()}  ·  English Yatra Learning Almanac", pageWidth / 2f, 495f, footerPaint)

            doc.finishPage(page)

            val dir = File(context.cacheDir, "certificates").apply { mkdirs() }
            val file = File(dir, "english_yatra_level_${milestoneLevel}.pdf")
            FileOutputStream(file).use { doc.writeTo(it) }
            doc.close()
            file
        }.getOrNull()
    }
}

/**
 * Local durable journal & recurring-mistake store plus offline XP sync queue.
 */
data class JournalEntryRecord(
    val id: String,
    val dateKey: String,
    val original: String,
    val casual: String,
    val polished: String,
    val professional: String,
    val tipGu: String
)

data class QueuedActivity(
    val id: String,
    val xp: Long,
    val source: String,
    val description: String,
    val createdAtMs: Long
)

object LocalLearningStore {
    private const val PREFS = "yatra_local_learning_store"
    private const val KEY_JOURNAL = "journal_entries_json"
    private const val KEY_MISTAKES = "recent_mistakes_json"
    private const val KEY_SYNC_QUEUE = "offline_xp_queue_json"
    private const val KEY_TRACK_DONE = "goal_track_done_json"
    private const val KEY_ACTIVE_TRACK = "active_goal_track_id"
    private const val KEY_DUEL_BEST = "duel_best_score"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun saveJournalEntry(context: Context, entry: JournalEntryRecord) {
        val current = getJournalEntries(context).toMutableList()
        current.add(0, entry)
        val arr = JSONArray()
        current.take(25).forEach { e ->
            arr.put(
                JSONObject()
                    .put("id", e.id)
                    .put("dateKey", e.dateKey)
                    .put("original", e.original)
                    .put("casual", e.casual)
                    .put("polished", e.polished)
                    .put("professional", e.professional)
                    .put("tipGu", e.tipGu)
            )
        }
        prefs(context).edit().putString(KEY_JOURNAL, arr.toString()).apply()
    }

    fun getJournalEntries(context: Context): List<JournalEntryRecord> {
        val raw = prefs(context).getString(KEY_JOURNAL, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                JournalEntryRecord(
                    id = o.optString("id"),
                    dateKey = o.optString("dateKey"),
                    original = o.optString("original"),
                    casual = o.optString("casual"),
                    polished = o.optString("polished"),
                    professional = o.optString("professional"),
                    tipGu = o.optString("tipGu")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun recordMistakes(context: Context, items: List<String>) {
        if (items.isEmpty()) return
        val existing = getRecentMistakes(context).toMutableList()
        items.filter { it.isNotBlank() }.forEach { m ->
            existing.removeAll { it.equals(m, ignoreCase = true) }
            existing.add(0, m.trim().take(160))
        }
        val arr = JSONArray()
        existing.take(15).forEach { arr.put(it) }
        prefs(context).edit().putString(KEY_MISTAKES, arr.toString()).apply()
    }

    fun getRecentMistakes(context: Context): List<String> {
        val raw = prefs(context).getString(KEY_MISTAKES, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { arr.optString(it) }.filter { it.isNotBlank() }
        }.getOrDefault(emptyList())
    }

    fun getActiveTrackId(context: Context): String =
        prefs(context).getString(KEY_ACTIVE_TRACK, "career").orEmpty().ifBlank { "career" }

    fun setActiveTrackId(context: Context, trackId: String) {
        prefs(context).edit().putString(KEY_ACTIVE_TRACK, trackId).apply()
    }

    fun getCompletedTrackSteps(context: Context): Set<String> {
        val raw = prefs(context).getString(KEY_TRACK_DONE, null) ?: return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { arr.optString(it) }.toSet()
        }.getOrDefault(emptySet())
    }

    fun markTrackStepCompleted(context: Context, stepId: String) {
        val updated = getCompletedTrackSteps(context) + stepId
        val arr = JSONArray()
        updated.forEach { arr.put(it) }
        prefs(context).edit().putString(KEY_TRACK_DONE, arr.toString()).apply()
    }

    fun getDuelBestScore(context: Context): Int =
        prefs(context).getInt(KEY_DUEL_BEST, 0)

    fun saveDuelScore(context: Context, score: Int): Boolean {
        val prev = getDuelBestScore(context)
        if (score > prev) {
            prefs(context).edit().putInt(KEY_DUEL_BEST, score).apply()
            return true
        }
        return false
    }

    fun isOnline(context: Context): Boolean {
        return runCatching {
            val cm = context.getSystemService(ConnectivityManager::class.java) ?: return false
            val net = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(net) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }.getOrDefault(false)
    }

    fun enqueueOfflineXp(context: Context, xp: Long, source: String, description: String) {
        val current = getSyncQueue(context).toMutableList()
        current.add(
            QueuedActivity(
                id = "q_${System.currentTimeMillis()}_${current.size}",
                xp = xp.coerceIn(1L, 200L),
                source = source.take(40),
                description = description.take(120),
                createdAtMs = System.currentTimeMillis()
            )
        )
        persistQueue(context, current)
    }

    fun getSyncQueue(context: Context): List<QueuedActivity> {
        val raw = prefs(context).getString(KEY_SYNC_QUEUE, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                QueuedActivity(
                    id = o.optString("id"),
                    xp = o.optLong("xp", 10L),
                    source = o.optString("source", "offline"),
                    description = o.optString("description", "Offline practice"),
                    createdAtMs = o.optLong("createdAtMs", 0L)
                )
            }
        }.getOrDefault(emptyList())
    }

    fun removeFromQueue(context: Context, ids: Set<String>) {
        val remaining = getSyncQueue(context).filter { it.id !in ids }
        persistQueue(context, remaining)
    }

    private fun persistQueue(context: Context, items: List<QueuedActivity>) {
        val arr = JSONArray()
        items.takeLast(50).forEach { q ->
            arr.put(
                JSONObject()
                    .put("id", q.id)
                    .put("xp", q.xp)
                    .put("source", q.source)
                    .put("description", q.description)
                    .put("createdAtMs", q.createdAtMs)
            )
        }
        prefs(context).edit().putString(KEY_SYNC_QUEUE, arr.toString()).apply()
    }
}
