package com.example.data.local

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

data class WordWithProgress(
    @Embedded val word: VocabularyEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "wordId"
    )
    val progress: LeitnerProgressEntity?
)

@Dao
interface VocabDao {

    @Query("SELECT COUNT(*) FROM words")
    suspend fun getWordCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWordsIgnore(words: List<VocabularyEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWordsReplace(words: List<VocabularyEntity>)

    @Query("SELECT id FROM words WHERE isBookmarked = 1")
    suspend fun getBookmarkedIds(): List<String>

    @Transaction
    suspend fun syncDatasetPreservingBookmarks(words: List<VocabularyEntity>) {
        val bookmarked = getBookmarkedIds().toHashSet()
        val merged = if (bookmarked.isEmpty()) {
            words
        } else {
            words.map { entity ->
                if (entity.id in bookmarked) entity.copy(isBookmarked = true) else entity
            }
        }
        merged.chunked(250).forEach { batch ->
            upsertWordsReplace(batch)
        }
    }

    @Transaction
    @Query("SELECT * FROM words ORDER BY isCurated DESC, frequency DESC, word ASC")
    fun observeAllWordsWithProgress(): Flow<List<WordWithProgress>>

    @Transaction
    @Query("SELECT * FROM words WHERE id = :wordId LIMIT 1")
    fun observeWordById(wordId: String): Flow<WordWithProgress?>

    @Transaction
    @Query("SELECT * FROM words WHERE id IN (:ids) ORDER BY isCurated DESC, word ASC")
    suspend fun getWordsByIds(ids: List<String>): List<WordWithProgress>

    @Transaction
    @Query("SELECT * FROM words WHERE level = :level ORDER BY isCurated DESC, frequency DESC, word ASC")
    suspend fun getWordsByLevel(level: String): List<WordWithProgress>

    @Transaction
    @Query("SELECT * FROM words WHERE category = :category ORDER BY isCurated DESC, frequency DESC, word ASC")
    suspend fun getWordsByCategory(category: String): List<WordWithProgress>

    @Transaction
    @Query("SELECT * FROM words WHERE isBookmarked = 1 ORDER BY isCurated DESC, word ASC")
    suspend fun getBookmarkedWords(): List<WordWithProgress>

    @Query("UPDATE words SET isBookmarked = :bookmarked WHERE id = :wordId")
    suspend fun setBookmarked(wordId: String, bookmarked: Boolean)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: LeitnerProgressEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProgressIgnore(items: List<LeitnerProgressEntity>)

    @Query("SELECT * FROM leitner_progress WHERE wordId = :wordId LIMIT 1")
    suspend fun getProgress(wordId: String): LeitnerProgressEntity?

    @Query("DELETE FROM leitner_progress WHERE wordId = :wordId")
    suspend fun removeFromLeitner(wordId: String)

    @Insert
    suspend fun insertReviewLog(log: ReviewLogEntity)

    @Query("SELECT COUNT(*) FROM review_logs WHERE dayKey = :dayKey")
    fun observeReviewedCountForDay(dayKey: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM review_logs WHERE dayKey = :dayKey AND isCorrect = 1")
    fun observeCorrectCountForDay(dayKey: String): Flow<Int>

    @Query("SELECT id FROM words WHERE isCurated = 1 ORDER BY frequency DESC LIMIT :limit")
    suspend fun getStarterWordIds(limit: Int): List<String>

    @Query("SELECT COUNT(*) FROM leitner_progress")
    suspend fun getLeitnerCount(): Int
}
