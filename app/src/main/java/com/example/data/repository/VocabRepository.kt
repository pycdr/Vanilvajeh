package com.example.data.repository

import android.content.Context
import com.example.data.local.LeitnerProgressEntity
import com.example.data.local.ReviewLogEntity
import com.example.data.local.VocabDao
import com.example.data.local.VocabularyEntity
import com.example.data.local.WordWithProgress
import com.example.data.model.DashboardStats
import com.example.data.model.ExampleSentence
import com.example.data.model.LevelStat
import com.example.data.model.MorphPart
import com.example.data.model.RawVocabJson
import com.example.data.model.SynonymItem
import com.example.data.model.VocabCategory
import com.example.data.model.VocabLevel
import com.example.data.model.VocabWord
import com.example.domain.LeitnerScheduler
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class VocabRepository(
    private val context: Context,
    private val dao: VocabDao
) {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val rawListAdapter = moshi.adapter<List<RawVocabJson>>(
        Types.newParameterizedType(List::class.java, RawVocabJson::class.java)
    )
    private val stringListAdapter = moshi.adapter<List<String>>(
        Types.newParameterizedType(List::class.java, String::class.java)
    )
    private val exampleListAdapter = moshi.adapter<List<ExampleSentence>>(
        Types.newParameterizedType(List::class.java, ExampleSentence::class.java)
    )
    private val synonymListAdapter = moshi.adapter<List<SynonymItem>>(
        Types.newParameterizedType(List::class.java, SynonymItem::class.java)
    )
    private val morphListAdapter = moshi.adapter<List<MorphPart>>(
        Types.newParameterizedType(List::class.java, MorphPart::class.java)
    )

    val allWords: Flow<List<VocabWord>> = dao.observeAllWordsWithProgress()
        .map { list -> list.map { it.toDomain() } }

    fun observeWord(wordId: String): Flow<VocabWord?> =
        dao.observeWordById(wordId).map { it?.toDomain() }

    val dashboardStats: Flow<DashboardStats> = combine(
        allWords,
        dao.observeReviewedCountForDay(LeitnerScheduler.todayKey()),
        dao.observeCorrectCountForDay(LeitnerScheduler.todayKey())
    ) { words, reviewedToday, correctToday ->
        val now = System.currentTimeMillis()
        DashboardStats(
            totalWords = words.size,
            generalCount = words.count { it.category == VocabCategory.GENERAL },
            specializedCount = words.count { it.category == VocabCategory.SPECIALIZED },
            bookmarkedCount = words.count { it.isBookmarked },
            inLeitnerCount = words.count { it.isInLeitner },
            dueTodayCount = words.count { it.isDue(now) },
            masteredCount = words.count { it.isMastered },
            reviewedTodayCount = reviewedToday,
            correctTodayCount = correctToday,
            highestRound = words.maxOfOrNull { it.leitnerRound } ?: 1
        )
    }

    fun computeLevelStats(words: List<VocabWord>): List<LevelStat> =
        VocabLevel.entries.map { level ->
            val items = words.filter { it.level == level }
            LevelStat(
                level = level,
                totalCount = items.size,
                masteredCount = items.count { it.isMastered },
                inLeitnerCount = items.count { it.isInLeitner }
            )
        }

    companion object {
        private const val PREFS_NAME = "vanilvazhe_dataset_prefs"
        private const val KEY_DATASET_VERSION = "dataset_version"
        private const val CURRENT_DATASET_VERSION = 3
        private const val SQLITE_MAX_IDS_PER_QUERY = 900
    }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val installedVersion = prefs.getInt(KEY_DATASET_VERSION, 0)
        val existingCount = dao.getWordCount()

        if (existingCount == 0 || installedVersion < CURRENT_DATASET_VERSION) {
            val json = context.assets.open("vanilvazhe_vocab.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val parsed = rawListAdapter.fromJson(json).orEmpty()
            val entities = parsed.map { raw ->
                VocabularyEntity(
                    id = raw.id,
                    word = raw.word,
                    category = raw.category,
                    level = raw.level,
                    partOfSpeech = raw.partOfSpeech,
                    ipa = raw.ipa,
                    meaningsJson = stringListAdapter.toJson(raw.meanings),
                    meaningsSearch = raw.meanings.joinToString(" "),
                    sourceExample = raw.sourceExample,
                    sourceExam = raw.sourceExam,
                    extraExamplesJson = exampleListAdapter.toJson(raw.extraExamples),
                    synonymsJson = synonymListAdapter.toJson(raw.synonyms),
                    explanation = raw.explanation,
                    morphologyJson = morphListAdapter.toJson(raw.morphology),
                    hasMorphology = raw.morphology.isNotEmpty(),
                    svgMotif = raw.svgMotif,
                    isCurated = raw.isCurated,
                    frequency = raw.frequency,
                    isBookmarked = false
                )
            }
            if (existingCount == 0) {
                entities.chunked(250).forEach { batch ->
                    dao.insertWordsIgnore(batch)
                }
            } else {
                // Upgrades existing installs with all new words and repaired metadata
                // while preserving every user bookmark and Leitner progress row.
                dao.syncDatasetPreservingBookmarks(entities)
            }
            prefs.edit().putInt(KEY_DATASET_VERSION, CURRENT_DATASET_VERSION).apply()
        }
        // Seed a cozy starter deck of 18 curated words in Box 1 if Leitner is completely empty
        if (dao.getLeitnerCount() == 0) {
            val now = System.currentTimeMillis()
            val starterIds = dao.getStarterWordIds(18)
            val starterProgress = starterIds.mapIndexed { index, id ->
                if (index < 12) {
                    LeitnerScheduler.addWord(id, now - 10_000L)
                } else {
                    LeitnerProgressEntity(
                        wordId = id,
                        box = 2,
                        roundNumber = 1,
                        nextDueAt = now - 5_000L,
                        correctCount = 1,
                        wrongCount = 0,
                        lastReviewedAt = now - 24L * 3600_000L,
                        isMastered = false
                    )
                }
            }
            dao.insertProgressIgnore(starterProgress)
        }
    }

    suspend fun toggleBookmark(wordId: String, currentlyBookmarked: Boolean) =
        withContext(Dispatchers.IO) {
            dao.setBookmarked(wordId, !currentlyBookmarked)
        }

    suspend fun addToLeitner(wordId: String) = withContext(Dispatchers.IO) {
        if (dao.getProgress(wordId) == null) {
            dao.upsertProgress(LeitnerScheduler.addWord(wordId))
        }
    }

    suspend fun addMultipleToLeitner(wordIds: List<String>) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val items = wordIds.map { LeitnerScheduler.addWord(it, now) }
        dao.insertProgressIgnore(items)
    }

    suspend fun addLevelToLeitner(level: VocabLevel) = withContext(Dispatchers.IO) {
        val words = dao.getWordsByLevel(level.key)
        val now = System.currentTimeMillis()
        dao.insertProgressIgnore(words.map { LeitnerScheduler.addWord(it.word.id, now) })
    }

    suspend fun removeFromLeitner(wordId: String) = withContext(Dispatchers.IO) {
        dao.removeFromLeitner(wordId)
    }

    suspend fun recordReview(wordId: String, recalled: Boolean) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val current = dao.getProgress(wordId)
        val updated = LeitnerScheduler.applyReview(current, wordId, recalled, now)
        dao.upsertProgress(updated)
        dao.insertReviewLog(
            ReviewLogEntity(
                wordId = wordId,
                dayKey = LeitnerScheduler.todayKey(now),
                isCorrect = recalled,
                boxAfter = updated.box,
                reviewedAt = now
            )
        )
    }

    suspend fun startNewRoundForWords(wordIds: List<String>) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        wordIds.forEach { id ->
            val current = dao.getProgress(id)
            if (current != null) {
                dao.upsertProgress(LeitnerScheduler.restartForNextRound(current, now))
            } else {
                dao.upsertProgress(LeitnerScheduler.addWord(id, now))
            }
        }
    }

    suspend fun getWordsForExportByIds(ids: List<String>): List<VocabWord> =
        withContext(Dispatchers.IO) {
            if (ids.isEmpty()) return@withContext emptyList()
            ids.chunked(SQLITE_MAX_IDS_PER_QUERY)
                .flatMap { chunk -> dao.getWordsByIds(chunk) }
                .sortedWith(compareByDescending<WordWithProgress> { it.word.isCurated }.thenBy { it.word.word })
                .map { it.toDomain() }
        }

    suspend fun getWordsForExportByLevel(level: VocabLevel): List<VocabWord> =
        withContext(Dispatchers.IO) { dao.getWordsByLevel(level.key).map { it.toDomain() } }

    suspend fun getWordsForExportByCategory(category: VocabCategory): List<VocabWord> =
        withContext(Dispatchers.IO) { dao.getWordsByCategory(category.key).map { it.toDomain() } }

    suspend fun getBookmarkedWordsForExport(): List<VocabWord> =
        withContext(Dispatchers.IO) { dao.getBookmarkedWords().map { it.toDomain() } }

    private fun WordWithProgress.toDomain(): VocabWord {
        val meanings = runCatching {
            stringListAdapter.fromJson(word.meaningsJson).orEmpty()
        }.getOrDefault(emptyList())
        val examples = runCatching {
            exampleListAdapter.fromJson(word.extraExamplesJson).orEmpty()
        }.getOrDefault(emptyList())
        val synonyms = runCatching {
            synonymListAdapter.fromJson(word.synonymsJson).orEmpty()
        }.getOrDefault(emptyList())
        val morphology = runCatching {
            morphListAdapter.fromJson(word.morphologyJson).orEmpty()
        }.getOrDefault(emptyList())

        return VocabWord(
            id = word.id,
            word = word.word,
            category = VocabCategory.fromKey(word.category),
            level = VocabLevel.fromKey(word.level),
            partOfSpeech = word.partOfSpeech,
            ipa = word.ipa,
            meanings = meanings,
            sourceExample = word.sourceExample,
            sourceExam = word.sourceExam,
            extraExamples = examples,
            synonyms = synonyms,
            explanation = word.explanation,
            morphology = morphology,
            svgMotif = word.svgMotif,
            isCurated = word.isCurated,
            frequency = word.frequency,
            isBookmarked = word.isBookmarked,
            leitnerBox = progress?.box ?: 0,
            leitnerRound = progress?.roundNumber ?: 1,
            nextDueAt = progress?.nextDueAt ?: 0L,
            correctCount = progress?.correctCount ?: 0,
            wrongCount = progress?.wrongCount ?: 0,
            isMastered = progress?.isMastered ?: false
        )
    }
}
