package com.example.data

import com.example.model.BotDifficulty
import com.example.model.Category
import com.example.model.PERSIAN_ALPHABET
import com.example.model.PersianTextHelper
import kotlin.random.Random

object WordBank {
    private val byLetter: Map<String, Map<Category, List<String>>> = buildMap {
        putAll(wordBankPart1)
        putAll(wordBankPart2)
        putAll(wordBankPart3)
        putAll(wordBankPart4)
    }

    fun getEntries(letter: String, category: Category): List<String> {
        val exact = byLetter[letter]?.get(category).orEmpty()
        if (exact.isNotEmpty()) return exact
        val normTarget = PersianTextHelper.normalize(letter)
        val matchedLetter = PERSIAN_ALPHABET.firstOrNull { PersianTextHelper.normalize(it) == normTarget }
        return if (matchedLetter != null) {
            byLetter[matchedLetter]?.get(category).orEmpty()
        } else {
            emptyList()
        }
    }

    fun isKnownWord(letter: String, category: Category, word: String): Boolean {
        val normWord = PersianTextHelper.normalize(word)
        if (normWord.isEmpty()) return false
        return getEntries(letter, category).any { PersianTextHelper.normalize(it) == normWord }
    }

    fun pickBotAnswer(letter: String, category: Category, difficulty: BotDifficulty): String {
        val entries = getEntries(letter, category)
        if (entries.isEmpty()) return ""
        val roll = Random.nextFloat()
        return if (roll <= difficulty.fillRate) {
            entries.random()
        } else {
            ""
        }
    }
}
