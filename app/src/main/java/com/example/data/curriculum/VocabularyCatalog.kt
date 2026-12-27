package com.example.data.curriculum

import com.example.core.DateUtils
import com.example.data.model.VocabWord

object VocabularyCatalog {
    val allWords: List<VocabWord> by lazy {
        VocabularyDataPart1.words + VocabularyDataPart2.words
    }

    val categories: List<String> by lazy {
        listOf("All") + allWords.map { it.category }.distinct()
    }

    fun wordOfTheDay(): VocabWord {
        val idx = DateUtils.dayOfYear() % allWords.size
        return allWords[idx]
    }
}
