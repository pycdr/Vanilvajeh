package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "words",
    indices = [
        Index(value = ["category", "level"]),
        Index(value = ["word"]),
        Index(value = ["isBookmarked"])
    ]
)
data class VocabularyEntity(
    @PrimaryKey val id: String,
    val word: String,
    val category: String,
    val level: String,
    val partOfSpeech: String,
    val ipa: String,
    val meaningsJson: String,
    val meaningsSearch: String,
    val sourceExample: String,
    val sourceExam: String,
    val extraExamplesJson: String,
    val synonymsJson: String,
    val explanation: String,
    val morphologyJson: String,
    val hasMorphology: Boolean,
    val svgMotif: String,
    val isCurated: Boolean,
    val frequency: Int,
    val isBookmarked: Boolean = false
)

@Entity(
    tableName = "leitner_progress",
    indices = [Index(value = ["box", "nextDueAt"])]
)
data class LeitnerProgressEntity(
    @PrimaryKey val wordId: String,
    val box: Int = 1,
    val roundNumber: Int = 1,
    val nextDueAt: Long = 0L,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val lastReviewedAt: Long = 0L,
    val isMastered: Boolean = false
)

@Entity(
    tableName = "review_logs",
    indices = [Index(value = ["dayKey"])]
)
data class ReviewLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val wordId: String,
    val dayKey: String,
    val isCorrect: Boolean,
    val boxAfter: Int,
    val reviewedAt: Long
)
