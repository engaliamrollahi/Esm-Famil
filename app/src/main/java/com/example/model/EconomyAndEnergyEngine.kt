package com.example.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class AchievementDifficulty(
    val tierLevel: Int,
    val coinReward: Int,
    val titleFa: String,
    val titleEn: String,
) {
    EASY(1, 25, "آسان", "Easy"),
    MEDIUM(2, 75, "متوسط", "Medium"),
    HARD(3, 150, "سخت", "Hard"),
    EPIC(4, 300, "حماسی", "Epic"),
    LEGENDARY(5, 500, "افسانه‌ای", "Legendary"),
}

data class MatchCoinBreakdown(
    val outcomeCoins: Int = 0,
    val scoreCoins: Int = 0,
    val achievementCoins: Int = 0,
) {
    val totalCoins: Int
        get() = (outcomeCoins + scoreCoins + achievementCoins).coerceAtLeast(0)
}

data class EnergyState(
    val currentEnergy: Int = EconomyAndEnergyEngine.MAX_DAILY_ENERGY,
    val maxEnergy: Int = EconomyAndEnergyEngine.MAX_DAILY_ENERGY,
    val lastResetDateKey: String = "",
) {
    val isExhausted: Boolean get() = currentEnergy <= 0
    val clampedEnergy: Int get() = currentEnergy.coerceIn(0, maxEnergy)
}

object EconomyAndEnergyEngine {
    const val COINS_FOR_WIN = 100
    const val COINS_FOR_DRAW = 50
    const val COINS_FOR_LOSS = 10
    const val COINS_PER_GAME_POINT = 1
    const val MAX_DAILY_ENERGY = 10

    fun localTodayDateKey(nowMs: Long = System.currentTimeMillis()): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
        return formatter.format(cal.time)
    }

    fun outcomeCoins(outcome: MatchOutcome): Int = when (outcome) {
        MatchOutcome.WIN -> COINS_FOR_WIN
        MatchOutcome.DRAW -> COINS_FOR_DRAW
        MatchOutcome.LOSS -> COINS_FOR_LOSS
    }

    fun calculateMatchCoins(
        playerScore: Int,
        outcome: MatchOutcome,
        achievementCoins: Int = 0,
    ): MatchCoinBreakdown {
        val safeScoreCoins = playerScore.coerceAtLeast(0) * COINS_PER_GAME_POINT
        return MatchCoinBreakdown(
            outcomeCoins = outcomeCoins(outcome),
            scoreCoins = safeScoreCoins,
            achievementCoins = achievementCoins.coerceAtLeast(0),
        )
    }

    fun normalizeEnergyForDate(
        state: EnergyState,
        todayDateKey: String = localTodayDateKey(),
    ): EnergyState {
        return if (state.lastResetDateKey != todayDateKey) {
            EnergyState(
                currentEnergy = MAX_DAILY_ENERGY,
                maxEnergy = MAX_DAILY_ENERGY,
                lastResetDateKey = todayDateKey,
            )
        } else {
            state.copy(
                currentEnergy = state.currentEnergy.coerceIn(0, MAX_DAILY_ENERGY),
                maxEnergy = MAX_DAILY_ENERGY,
            )
        }
    }

    /**
     * Returns a pair of (canStartMatch, updatedEnergyState).
     */
    fun tryConsumeEnergy(
        state: EnergyState,
        todayDateKey: String = localTodayDateKey(),
    ): Pair<Boolean, EnergyState> {
        val normalized = normalizeEnergyForDate(state, todayDateKey)
        if (normalized.currentEnergy <= 0) {
            return false to normalized
        }
        return true to normalized.copy(currentEnergy = normalized.currentEnergy - 1)
    }

    fun refillFullEnergy(
        todayDateKey: String = localTodayDateKey(),
    ): EnergyState {
        return EnergyState(
            currentEnergy = MAX_DAILY_ENERGY,
            maxEnergy = MAX_DAILY_ENERGY,
            lastResetDateKey = todayDateKey,
        )
    }
}
