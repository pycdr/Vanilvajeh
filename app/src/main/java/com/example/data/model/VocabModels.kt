package com.example.data.model

import com.squareup.moshi.JsonClass

enum class VocabCategory(val key: String, val labelFa: String) {
    GENERAL("GENERAL", "لغات عمومی"),
    SPECIALIZED("SPECIALIZED", "لغات تخصصی");

    companion object {
        fun fromKey(key: String): VocabCategory =
            entries.firstOrNull { it.key == key } ?: GENERAL
    }
}

enum class VocabLevel(
    val key: String,
    val labelFa: String,
    val shortLabel: String,
    val category: VocabCategory,
    val sortOrder: Int
) {
    A2("A2", "سطح A2 (پایه)", "A2", VocabCategory.GENERAL, 1),
    B1("B1", "سطح B1 (متوسط پایین)", "B1", VocabCategory.GENERAL, 2),
    B2("B2", "سطح B2 (متوسط بالا)", "B2", VocabCategory.GENERAL, 3),
    C1("C1", "سطح C1 (پیشرفته)", "C1", VocabCategory.GENERAL, 4),
    C2("C2", "سطح C2 (تسلط بالا)", "C2", VocabCategory.GENERAL, 5),
    C3("C3", "سطح C3 (آکادمیک خاص)", "C3", VocabCategory.GENERAL, 6),
    EASY("EASY", "تخصصی آسان", "آسان", VocabCategory.SPECIALIZED, 7),
    MEDIUM("MEDIUM", "تخصصی متوسط", "متوسط", VocabCategory.SPECIALIZED, 8),
    HARD("HARD", "تخصصی دشوار", "دشوار", VocabCategory.SPECIALIZED, 9);

    companion object {
        fun fromKey(key: String): VocabLevel =
            entries.firstOrNull { it.key == key } ?: B2

        val generalLevels = listOf(A2, B1, B2, C1, C2, C3)
        val specializedLevels = listOf(EASY, MEDIUM, HARD)
    }
}

@JsonClass(generateAdapter = true)
data class ExampleSentence(
    val en: String = "",
    val fa: String = ""
)

@JsonClass(generateAdapter = true)
data class SynonymItem(
    val word: String = "",
    val meaning: String = ""
)

@JsonClass(generateAdapter = true)
data class MorphPart(
    val part: String = "",
    val role: String = "",
    val meaning: String = ""
)

@JsonClass(generateAdapter = true)
data class RawVocabJson(
    val id: String,
    val word: String,
    val category: String,
    val level: String,
    val partOfSpeech: String,
    val ipa: String,
    val meanings: List<String> = emptyList(),
    val sourceExample: String = "",
    val sourceExam: String = "",
    val extraExamples: List<ExampleSentence> = emptyList(),
    val synonyms: List<SynonymItem> = emptyList(),
    val explanation: String = "",
    val morphology: List<MorphPart> = emptyList(),
    val svgMotif: String = "star",
    val isCurated: Boolean = false,
    val frequency: Int = 1
)

data class VocabWord(
    val id: String,
    val word: String,
    val category: VocabCategory,
    val level: VocabLevel,
    val partOfSpeech: String,
    val ipa: String,
    val meanings: List<String>,
    val sourceExample: String,
    val sourceExam: String,
    val extraExamples: List<ExampleSentence>,
    val synonyms: List<SynonymItem>,
    val explanation: String,
    val morphology: List<MorphPart>,
    val svgMotif: String,
    val isCurated: Boolean,
    val frequency: Int,
    val isBookmarked: Boolean = false,
    val leitnerBox: Int = 0,          // 0 = not yet in Leitner, 1..5 = box number
    val leitnerRound: Int = 1,
    val nextDueAt: Long = 0L,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val isMastered: Boolean = false
) {
    val primaryMeaning: String
        get() = meanings.firstOrNull().orEmpty()

    val hasMorphology: Boolean
        get() = morphology.isNotEmpty()

    val isInLeitner: Boolean
        get() = leitnerBox in 1..5

    fun isDue(nowMs: Long = System.currentTimeMillis()): Boolean =
        isInLeitner && !isMastered && nextDueAt <= nowMs
}

data class LevelStat(
    val level: VocabLevel,
    val totalCount: Int,
    val masteredCount: Int,
    val inLeitnerCount: Int
)

data class LeitnerBoxStat(
    val boxNumber: Int,
    val titleFa: String,
    val intervalDays: Int,
    val totalInBox: Int,
    val dueInBox: Int
)

data class DashboardStats(
    val totalWords: Int = 0,
    val generalCount: Int = 0,
    val specializedCount: Int = 0,
    val bookmarkedCount: Int = 0,
    val inLeitnerCount: Int = 0,
    val dueTodayCount: Int = 0,
    val masteredCount: Int = 0,
    val reviewedTodayCount: Int = 0,
    val correctTodayCount: Int = 0,
    val highestRound: Int = 1
)
