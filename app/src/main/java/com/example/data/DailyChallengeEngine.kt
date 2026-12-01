package com.example.data

import com.example.model.AppStats
import com.example.model.Category
import com.example.model.DailyChallengeSpec
import com.example.model.DailyChallengeSubmission
import com.example.model.DailyLeaderboardEntry
import com.example.model.PERSIAN_ALPHABET
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.random.Random

/**
 * Deterministic daily challenge generator and global leaderboard rank calculator.
 * Uses minSdk 24-safe UTC Calendar/SimpleDateFormat date keys (yyyy-MM-dd).
 */
object DailyChallengeEngine {

    const val DAILY_CATEGORY_COUNT = 5
    const val DAILY_TIMER_SECONDS = 90
    private val DATE_FORMAT_PATTERN = "yyyy-MM-dd"
    private val DATE_KEY_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    fun todayUtcDateKey(nowMs: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat(DATE_FORMAT_PATTERN, Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(Date(nowMs))
    }

    fun dayIndexFromDateKey(dateKey: String): Long {
        if (!DATE_KEY_REGEX.matches(dateKey)) {
            return System.currentTimeMillis() / 86_400_000L
        }
        val sdf = SimpleDateFormat(DATE_FORMAT_PATTERN, Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
            isLenient = false
        }
        val parsed = runCatching { sdf.parse(dateKey) }.getOrNull() ?: Date()
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            time = parsed
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis / 86_400_000L
    }

    fun generateForDate(dateKey: String = todayUtcDateKey()): DailyChallengeSpec {
        val dayIndex = dayIndexFromDateKey(dateKey)
        val letter = letterForDayIndex(dayIndex)
        val categories = categoriesForDayIndex(dayIndex)
        return DailyChallengeSpec(
            dateKey = dateKey,
            targetLetter = letter,
            categories = categories,
            timerSeconds = DAILY_TIMER_SECONDS,
        )
    }

    private fun letterForDayIndex(dayIndex: Long): String {
        val alphabetSize = PERSIAN_ALPHABET.size
        val cycle = Math.floorDiv(dayIndex, alphabetSize.toLong())
        val posInCycle = Math.floorMod(dayIndex, alphabetSize.toLong()).toInt()
        val shuffledCycle = PERSIAN_ALPHABET.shuffled(Random(cycle * 9973L + 104729L))
        var chosen = shuffledCycle[posInCycle]

        // Prevent consecutive repeat across cycle boundary
        if (posInCycle == 0 && cycle > 0L) {
            val prevCycleShuffled = PERSIAN_ALPHABET.shuffled(Random((cycle - 1L) * 9973L + 104729L))
            if (chosen == prevCycleShuffled.last()) {
                chosen = shuffledCycle[1]
            }
        }
        return chosen
    }

    private fun categoriesForDayIndex(dayIndex: Long): List<Category> {
        return Category.entries
            .shuffled(Random(dayIndex * 31337L + 7919L))
            .take(DAILY_CATEGORY_COUNT)
    }

    /**
     * Merges any local un-synced submission with fetched/cached global entries,
     * sorts by score DESC then elapsedSeconds ASC, and assigns 1-based global ranks.
     */
    fun mergeAndRankLeaderboard(
        remoteOrCachedEntries: List<DailyLeaderboardEntry>,
        localSubmission: DailyChallengeSubmission?,
        localUserId: String,
        localStats: AppStats,
    ): Pair<List<DailyLeaderboardEntry>, Int?> {
        val byUserId = linkedMapOf<String, DailyLeaderboardEntry>()
        remoteOrCachedEntries.forEach { entry ->
            if (entry.userId.isNotBlank()) {
                byUserId[entry.userId] = entry
            }
        }

        val effectiveLocalUid = localUserId.ifBlank { "local_offline_player" }
        if (localSubmission != null) {
            val existing = byUserId[effectiveLocalUid]
            val shouldReplace = existing == null ||
                localSubmission.score > existing.score ||
                (localSubmission.score == existing.score && localSubmission.elapsedSeconds < existing.elapsedSeconds)

            if (shouldReplace) {
                byUserId[effectiveLocalUid] = DailyLeaderboardEntry(
                    userId = effectiveLocalUid,
                    displayName = localStats.playerName.ifBlank { "بازیکن" },
                    avatar = localStats.avatar,
                    photoUrl = localStats.googlePhotoUrl,
                    customPhotoBase64 = localStats.customPhotoBase64,
                    dateKey = localSubmission.dateKey,
                    targetLetter = localSubmission.targetLetter,
                    score = localSubmission.score,
                    validCount = localSubmission.validCount,
                    elapsedSeconds = localSubmission.elapsedSeconds,
                    updatedAtMs = localSubmission.completedAtMs,
                    isLocalPending = !localSubmission.syncedToCloud,
                )
            }
        }

        val sorted = byUserId.values.sortedWith(
            compareByDescending<DailyLeaderboardEntry> { it.score }
                .thenBy { it.elapsedSeconds }
                .thenBy { it.updatedAtMs }
        )

        val ranked = sorted.mapIndexed { idx, entry ->
            entry.copy(rank = idx + 1)
        }
        val myRank = ranked.firstOrNull { it.userId == effectiveLocalUid }?.rank
        return ranked to myRank
    }
}
