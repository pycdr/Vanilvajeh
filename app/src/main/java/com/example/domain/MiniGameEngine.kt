package com.example.domain

import com.example.data.model.MiniGameMode
import com.example.data.model.MiniGameQuestion
import com.example.data.model.VocabLevel
import com.example.data.model.VocabWord

/** Builds clean 4-option vocabulary matching rounds from the user's real 3,296-word offline bank. */
object MiniGameEngine {

    fun buildQuestions(
        allWords: List<VocabWord>,
        mode: MiniGameMode,
        count: Int = 24
    ): List<MiniGameQuestion> {
        val pool = when (mode) {
            MiniGameMode.EASY -> allWords.filter { it.level in setOf(VocabLevel.A2, VocabLevel.B1, VocabLevel.EASY) }
            MiniGameMode.MEDIUM -> allWords.filter { it.level in setOf(VocabLevel.B2, VocabLevel.C1, VocabLevel.MEDIUM) }
            MiniGameMode.HARD -> allWords.filter { it.level in setOf(VocabLevel.C2, VocabLevel.C3, VocabLevel.HARD) }
            MiniGameMode.LEITNER -> allWords.filter { it.isInLeitner }.ifEmpty { allWords }
        }.filter { it.meanings.isNotEmpty() }.ifEmpty {
            allWords.filter { it.meanings.isNotEmpty() }
        }

        if (pool.size < 4) return emptyList()

        val allMeanings = allWords
            .mapNotNull { it.meanings.firstOrNull()?.trim() }
            .filter { it.isNotBlank() && it.length <= 42 }
            .distinct()

        return pool.shuffled().take(count).mapNotNull { word ->
            val correct = word.meanings.firstOrNull()?.trim().orEmpty()
            if (correct.isBlank()) return@mapNotNull null

            val distractors = allMeanings
                .asSequence()
                .filter { it != correct && !it.equals(word.word, ignoreCase = true) }
                .shuffled()
                .take(3)
                .toList()

            if (distractors.size < 3) return@mapNotNull null

            val options = (distractors + correct).shuffled()
            MiniGameQuestion(
                word = word,
                options = options,
                correctIndex = options.indexOf(correct)
            )
        }
    }
}
