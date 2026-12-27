package com.example.core

import android.content.Context
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.curriculum.VocabularyCatalog
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class OfflinePackItem(
    val word: String,
    val gujarati: String,
    val pronunciation: String,
    val exampleEn: String
)

data class OfflinePackMeta(
    val id: String,
    val title: String,
    val titleGu: String,
    val description: String,
    val itemCount: Int
)

object OfflinePackManager {
    val availablePacks: List<OfflinePackMeta> = listOf(
        OfflinePackMeta("pack_l0", "Level 0 Survival Pack", "લેવલ 0 પાયાના શબ્દો", "Alphabet, greetings, numbers & everyday essentials.", 60),
        OfflinePackMeta("pack_travel", "Travel & Daily Commute", "પ્રવાસ અને રોજિંદા શબ્દો", "Airport, bus, directions, shopping & polite phrases.", 45),
        OfflinePackMeta("pack_office", "Office & Career English", "ઓફિસ અને કારકિર્દી", "Emails, meetings, interviews & workplace vocabulary.", 50),
        OfflinePackMeta("pack_grammar", "Grammar Quick Cheat Sheet", "વ્યાકરણ શોર્ટકટ નોટ્સ", "Key tense formulas & Gujarati-script rules from Levels 0–5.", 24)
    )

    private fun packDir(context: Context): File =
        File(context.filesDir, "offline_packs").apply { mkdirs() }

    private fun packFile(context: Context, packId: String): File =
        File(packDir(context), "$packId.json")

    fun isDownloaded(context: Context, packId: String): Boolean =
        packFile(context, packId).exists()

    fun getPackSizeKb(context: Context, packId: String): Long {
        val f = packFile(context, packId)
        return if (f.exists()) (f.length() / 1024L).coerceAtLeast(1L) else 0L
    }

    fun downloadPack(context: Context, packId: String): Int {
        val items = when (packId) {
            "pack_l0" -> VocabularyCatalog.allWords.filter { it.level == 0 }.take(60).map {
                OfflinePackItem(it.word, it.gujarati, it.pronunciation, it.exampleEn)
            }
            "pack_travel" -> VocabularyCatalog.allWords.filter {
                it.category.contains("Travel", true) || it.category.contains("Place", true) || it.level == 1
            }.take(45).map {
                OfflinePackItem(it.word, it.gujarati, it.pronunciation, it.exampleEn)
            }
            "pack_office" -> VocabularyCatalog.allWords.filter { it.level >= 2 }.take(50).map {
                OfflinePackItem(it.word, it.gujarati, it.pronunciation, it.exampleEn)
            }
            else -> CurriculumCatalog.allLessons.take(24).map {
                OfflinePackItem(it.title, it.titleGu, it.chapterTitleGu, it.ruleGu)
            }
        }
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("word", item.word)
                    put("gujarati", item.gujarati)
                    put("pronunciation", item.pronunciation)
                    put("exampleEn", item.exampleEn)
                }
            )
        }
        packFile(context, packId).writeText(arr.toString())
        return items.size
    }

    fun loadPackItems(context: Context, packId: String): List<OfflinePackItem> {
        val file = packFile(context, packId)
        if (!file.exists()) return emptyList()
        return try {
            val arr = JSONArray(file.readText())
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                OfflinePackItem(
                    word = obj.optString("word"),
                    gujarati = obj.optString("gujarati"),
                    pronunciation = obj.optString("pronunciation"),
                    exampleEn = obj.optString("exampleEn")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun deletePack(context: Context, packId: String) {
        packFile(context, packId).delete()
    }
}
