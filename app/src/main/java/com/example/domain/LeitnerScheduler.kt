package com.example.domain

import com.example.data.local.LeitnerProgressEntity
import com.example.data.model.LeitnerBoxStat
import com.example.data.model.VocabWord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object LeitnerScheduler {
    private const val DAY_MS = 24L * 60L * 60L * 1000L

    // 5-box spaced repetition intervals in days
    val BOX_INTERVALS_DAYS = mapOf(
        1 to 1,
        2 to 3,
        3 to 7,
        4 to 14,
        5 to 30
    )

    val BOX_TITLES_FA = mapOf(
        1 to "خانه ۱ • مرور روزانه",
        2 to "خانه ۲ • هر ۳ روز",
        3 to "خانه ۳ • هر ۷ روز",
        4 to "خانه ۴ • هر ۱۴ روز",
        5 to "خانه ۵ • تثبیت ۳۰ روزه"
    )

    fun todayKey(nowMs: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMs))

    fun intervalDaysFor(box: Int): Int = BOX_INTERVALS_DAYS[box.coerceIn(1, 5)] ?: 1

    fun addWord(wordId: String, nowMs: Long = System.currentTimeMillis()): LeitnerProgressEntity =
        LeitnerProgressEntity(
            wordId = wordId,
            box = 1,
            roundNumber = 1,
            nextDueAt = nowMs, // Immediately ready to review!
            correctCount = 0,
            wrongCount = 0,
            lastReviewedAt = 0L,
            isMastered = false
        )

    /**
     * Advances a card on recall or resets it to Box 1 on miss.
     * Completing Box 5 increments the multi-round counter and schedules a fresh 30-day confirmation pass,
     * marking it mastered once it completes Box 5 cleanly.
     */
    fun applyReview(
        current: LeitnerProgressEntity?,
        wordId: String,
        recalled: Boolean,
        nowMs: Long = System.currentTimeMillis()
    ): LeitnerProgressEntity {
        val base = current ?: addWord(wordId, nowMs)
        return if (recalled) {
            val nextBox = (base.box + 1).coerceAtMost(5)
            val completedRound = base.box >= 5
            val nextRound = if (completedRound) base.roundNumber + 1 else base.roundNumber
            val intervalDays = intervalDaysFor(nextBox)
            base.copy(
                box = nextBox,
                roundNumber = nextRound,
                nextDueAt = nowMs + intervalDays * DAY_MS,
                correctCount = base.correctCount + 1,
                lastReviewedAt = nowMs,
                isMastered = completedRound
            )
        } else {
            base.copy(
                box = 1,
                nextDueAt = nowMs + 60_000L, // re-surface in ~1 min / next review pass
                wrongCount = base.wrongCount + 1,
                lastReviewedAt = nowMs,
                isMastered = false
            )
        }
    }

    /** Starts a fresh review round for mastered cards or a specific box. */
    fun restartForNextRound(
        current: LeitnerProgressEntity,
        nowMs: Long = System.currentTimeMillis()
    ): LeitnerProgressEntity = current.copy(
        box = 1,
        roundNumber = current.roundNumber + 1,
        nextDueAt = nowMs,
        isMastered = false
    )

    fun buildBoxStats(
        words: List<VocabWord>,
        nowMs: Long = System.currentTimeMillis()
    ): List<LeitnerBoxStat> = (1..5).map { box ->
        val inBox = words.filter { it.leitnerBox == box }
        val dueInBox = inBox.count { !it.isMastered && it.nextDueAt <= nowMs }
        LeitnerBoxStat(
            boxNumber = box,
            titleFa = BOX_TITLES_FA[box] ?: "خانه $box",
            intervalDays = intervalDaysFor(box),
            totalInBox = inBox.size,
            dueInBox = dueInBox
        )
    }

    fun formatDueHint(word: VocabWord, nowMs: Long = System.currentTimeMillis()): String {
        if (!word.isInLeitner) return "هنوز در لایتنر نیست"
        if (word.isMastered) return "تسلط کامل (دور ${word.leitnerRound})"
        val diff = word.nextDueAt - nowMs
        if (diff <= 0L) return "آماده مرور اکنون"
        val hours = diff / (60L * 60L * 1000L)
        if (hours < 24L) return "مرور تا ${hours.coerceAtLeast(1)} ساعت دیگر"
        val days = (hours + 12L) / 24L
        return "مرور تا $days روز دیگر"
    }
}
