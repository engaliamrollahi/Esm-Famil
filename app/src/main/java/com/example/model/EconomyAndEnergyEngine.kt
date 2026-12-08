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
    val nextRecoveryAtMs: Long = 0L,
    val energyDrinkBoostActive: Boolean = false,
) {
    val isExhausted: Boolean get() = currentEnergy <= 0
    val isFullOrBoosted: Boolean get() = currentEnergy >= maxEnergy
    val clampedEnergy: Int get() = currentEnergy.coerceIn(0, EconomyAndEnergyEngine.MAX_STORED_ENERGY)
    val isOrangeBoosted: Boolean get() = (energyDrinkBoostActive || currentEnergy > maxEnergy) && currentEnergy > maxEnergy

    fun remainingRecoveryMs(nowMs: Long = System.currentTimeMillis()): Long {
        if (currentEnergy >= maxEnergy || nextRecoveryAtMs <= 0L) return 0L
        return (nextRecoveryAtMs - nowMs).coerceAtLeast(0L)
    }
}

enum class EnergyPurchaseStatus {
    SUCCESS,
    ALREADY_FULL,
    INSUFFICIENT_COINS,
}

data class EnergyPurchaseResult(
    val status: EnergyPurchaseStatus,
    val energyState: EnergyState,
    val remainingCoins: Int,
    val requiredCoins: Int,
) {
    val succeeded: Boolean get() = status == EnergyPurchaseStatus.SUCCESS
}

enum class HeartPurchaseStatus {
    SUCCESS,
    INSUFFICIENT_COINS,
}

data class HeartPurchaseResult(
    val status: HeartPurchaseStatus,
    val heartsAfter: Int,
    val remainingCoins: Int,
    val addedHearts: Int,
    val requiredCoins: Int,
) {
    val succeeded: Boolean get() = status == HeartPurchaseStatus.SUCCESS
}

enum class DailyPromoTier(
    val id: String,
    val coinReward: Int,
    val watchSeconds: Int,
    val titleFa: String,
    val titleEn: String,
    val badgeFa: String,
    val badgeEn: String,
) {
    BRONZE("tier_bronze", 15, 5, "پکیج برنزی", "Bronze Pack", "شروع سریع", "Starter"),
    SILVER("tier_silver", 50, 10, "پکیج نقره‌ای", "Silver Pack", "محبوب‌ترین", "Popular"),
    GOLD("tier_gold", 100, 15, "پکیج طلایی", "Gold Pack", "بیشترین سکه", "Best Value"),
}

data class PromoCodeReward(
    val code: String,
    val coffeeEnergy: Int = 0,
    val hearts: Int = 0,
    val levelUpXp: Int = 0,
    val coins: Int = 0,
    val titleFa: String,
    val titleEn: String,
)

enum class PromoCodeRedeemStatus {
    SUCCESS,
    EMPTY_CODE,
    INVALID_CODE,
    ALREADY_REDEEMED,
}

data class PromoCodeRedeemResult(
    val status: PromoCodeRedeemStatus,
    val reward: PromoCodeReward? = null,
    val energyAfter: Int = 0,
    val heartsAfter: Int = 0,
    val levelPointsAfter: Int = 0,
    val oldLevel: Int = 1,
    val newLevel: Int = 1,
    val levelUpEnergyRefilled: Boolean = false,
) {
    val leveledUp: Boolean get() = newLevel > oldLevel
}

object PromoCodeCatalog {
    val codes: List<PromoCodeReward> = listOf(
        PromoCodeReward(
            code = "new",
            coffeeEnergy = 10,
            hearts = 10,
            levelUpXp = 100,
            coins = 0,
            titleFa = "هدیه شروع طلایی",
            titleEn = "New Player Gift Pack",
        ),
    )

    fun find(rawCode: String?): PromoCodeReward? {
        val clean = rawCode?.trim()?.lowercase(Locale.US).orEmpty()
        if (clean.isEmpty()) return null
        return codes.firstOrNull { it.code.equals(clean, ignoreCase = true) }
    }
}

object EconomyAndEnergyEngine {
    const val DEFAULT_HEARTS = 5
    const val COINS_FOR_WIN = 100
    const val COINS_FOR_DRAW = 50
    const val COINS_FOR_LOSS = 10
    const val COINS_PER_GAME_POINT = 1
    const val MAX_DAILY_ENERGY = 10
    const val LEVEL_UP_REFILL_ENERGY = 10
    const val ENERGY_DRINK_AMOUNT = 15
    const val MAX_BOOSTED_ENERGY = 15
    const val MAX_STORED_ENERGY = 99
    const val COFFEE_COST_COINS = 10
    const val ENERGY_DRINK_COST_COINS = 100
    const val HEART_PACK_AMOUNT = 5
    const val HEART_PACK_COST_COINS = 50
    const val HEART_MEGA_PACK_AMOUNT = 15
    const val HEART_MEGA_PACK_COST_COINS = 120
    const val MAX_STORED_HEARTS = 999
    const val REWARDED_AD_SHOWCASE_COINS = 15

    fun localTodayDateKey(nowMs: Long = System.currentTimeMillis()): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
        return formatter.format(cal.time)
    }

    fun msUntilLocalMidnight(nowMs: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMs
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return (cal.timeInMillis - nowMs).coerceAtLeast(0L)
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

    /**
     * AI opponent answer completion rate:
     * Unbeatable mode always uses 100% (1.0f); otherwise maps smartnessLevel 1..10 -> 10%..100%.
     */
    fun botFillRate(difficulty: BotDifficulty, smartnessLevel: Int): Float {
        if (difficulty == BotDifficulty.UNBEATABLE) return 1.0f
        val level = smartnessLevel.coerceIn(1, 10)
        return (level / 10f).coerceIn(0.1f, 1.0f)
    }

    /**
     * AI opponent round Stop pace in seconds:
     * speedLevel 1 -> 10m (600s), 2 -> 9m (540s), ..., 10 -> 1m (60s).
     * Unbeatable mode always runs at maximum speed (60s).
     */
    fun botPaceSeconds(difficulty: BotDifficulty, speedLevel: Int): Int {
        if (difficulty == BotDifficulty.UNBEATABLE) return 60
        val clamped = speedLevel.coerceIn(1, 10)
        return (11 - clamped) * 60
    }

    /**
     * Progressive odd-minute recovery schedule:
     * 9/10 -> 1m, 8/10 -> 3m, 7/10 -> 5m, ..., 0/10 -> 19m.
     */
    fun recoveryDurationMinutesForEnergy(currentEnergy: Int): Int {
        if (currentEnergy >= MAX_DAILY_ENERGY) return 0
        val missing = (MAX_DAILY_ENERGY - currentEnergy.coerceAtLeast(0)).coerceIn(1, MAX_DAILY_ENERGY)
        return (missing * 2) - 1
    }

    fun recoveryDurationMsForEnergy(currentEnergy: Int): Long {
        return recoveryDurationMinutesForEnergy(currentEnergy) * 60_000L
    }

    fun processRecoveryTicks(
        state: EnergyState,
        nowMs: Long = System.currentTimeMillis(),
    ): EnergyState {
        var energy = state.currentEnergy.coerceIn(0, MAX_STORED_ENERGY)
        if (energy >= MAX_DAILY_ENERGY) {
            return state.copy(
                currentEnergy = energy,
                maxEnergy = MAX_DAILY_ENERGY,
                nextRecoveryAtMs = 0L,
                energyDrinkBoostActive = (state.energyDrinkBoostActive || energy > MAX_DAILY_ENERGY) && energy > MAX_DAILY_ENERGY,
            )
        }
        var nextAt = state.nextRecoveryAtMs
        if (nextAt <= 0L) {
            nextAt = nowMs + recoveryDurationMsForEnergy(energy)
        }
        while (energy < MAX_DAILY_ENERGY && nextAt > 0L && nowMs >= nextAt) {
            val completedAt = nextAt
            energy += 1
            nextAt = if (energy >= MAX_DAILY_ENERGY) {
                0L
            } else {
                completedAt + recoveryDurationMsForEnergy(energy)
            }
        }
        return state.copy(
            currentEnergy = energy,
            maxEnergy = MAX_DAILY_ENERGY,
            nextRecoveryAtMs = nextAt,
            energyDrinkBoostActive = false,
        )
    }

    fun normalizeEnergyForDate(
        state: EnergyState,
        todayDateKey: String = localTodayDateKey(),
        nowMs: Long = System.currentTimeMillis(),
    ): EnergyState {
        val clamped = state.currentEnergy.coerceIn(0, MAX_STORED_ENERGY)
        if (state.lastResetDateKey != todayDateKey) {
            return if (clamped < MAX_DAILY_ENERGY) {
                EnergyState(
                    currentEnergy = MAX_DAILY_ENERGY,
                    maxEnergy = MAX_DAILY_ENERGY,
                    lastResetDateKey = todayDateKey,
                    nextRecoveryAtMs = 0L,
                    energyDrinkBoostActive = false,
                )
            } else {
                EnergyState(
                    currentEnergy = clamped,
                    maxEnergy = MAX_DAILY_ENERGY,
                    lastResetDateKey = todayDateKey,
                    nextRecoveryAtMs = 0L,
                    energyDrinkBoostActive = (state.energyDrinkBoostActive || clamped > MAX_DAILY_ENERGY) && clamped > MAX_DAILY_ENERGY,
                )
            }
        }
        return processRecoveryTicks(
            state = state.copy(
                currentEnergy = clamped,
                maxEnergy = MAX_DAILY_ENERGY,
            ),
            nowMs = nowMs,
        )
    }

    /**
     * Returns a pair of (canStartMatch, updatedEnergyState).
     */
    fun tryConsumeEnergy(
        state: EnergyState,
        todayDateKey: String = localTodayDateKey(),
        nowMs: Long = System.currentTimeMillis(),
    ): Pair<Boolean, EnergyState> {
        val normalized = normalizeEnergyForDate(state, todayDateKey, nowMs)
        if (normalized.currentEnergy <= 0) {
            return false to normalized
        }
        val nextEnergy = normalized.currentEnergy - 1
        val nextBoost = normalized.energyDrinkBoostActive && nextEnergy > MAX_DAILY_ENERGY
        val nextTimer = if (nextEnergy < MAX_DAILY_ENERGY) {
            nowMs + recoveryDurationMsForEnergy(nextEnergy)
        } else {
            0L
        }
        return true to normalized.copy(
            currentEnergy = nextEnergy,
            maxEnergy = MAX_DAILY_ENERGY,
            nextRecoveryAtMs = nextTimer,
            energyDrinkBoostActive = nextBoost,
        )
    }

    fun purchaseCoffeeEnergy(
        state: EnergyState,
        currentCoins: Int,
        todayDateKey: String = localTodayDateKey(),
        nowMs: Long = System.currentTimeMillis(),
    ): EnergyPurchaseResult {
        val normalized = normalizeEnergyForDate(state, todayDateKey, nowMs)
        if (normalized.currentEnergy >= MAX_DAILY_ENERGY) {
            return EnergyPurchaseResult(
                status = EnergyPurchaseStatus.ALREADY_FULL,
                energyState = normalized,
                remainingCoins = currentCoins.coerceAtLeast(0),
                requiredCoins = COFFEE_COST_COINS,
            )
        }
        if (currentCoins < COFFEE_COST_COINS) {
            return EnergyPurchaseResult(
                status = EnergyPurchaseStatus.INSUFFICIENT_COINS,
                energyState = normalized,
                remainingCoins = currentCoins.coerceAtLeast(0),
                requiredCoins = COFFEE_COST_COINS,
            )
        }
        val upgraded = addCoffeeEnergy(normalized, todayDateKey, nowMs)
        return EnergyPurchaseResult(
            status = EnergyPurchaseStatus.SUCCESS,
            energyState = upgraded,
            remainingCoins = (currentCoins - COFFEE_COST_COINS).coerceAtLeast(0),
            requiredCoins = COFFEE_COST_COINS,
        )
    }

    fun purchaseEnergyDrinkBoost(
        state: EnergyState,
        currentCoins: Int,
        todayDateKey: String = localTodayDateKey(),
        nowMs: Long = System.currentTimeMillis(),
    ): EnergyPurchaseResult {
        val normalized = normalizeEnergyForDate(state, todayDateKey, nowMs)
        if (currentCoins < ENERGY_DRINK_COST_COINS) {
            return EnergyPurchaseResult(
                status = EnergyPurchaseStatus.INSUFFICIENT_COINS,
                energyState = normalized,
                remainingCoins = currentCoins.coerceAtLeast(0),
                requiredCoins = ENERGY_DRINK_COST_COINS,
            )
        }
        val boosted = activateEnergyDrink(todayDateKey)
        return EnergyPurchaseResult(
            status = EnergyPurchaseStatus.SUCCESS,
            energyState = boosted,
            remainingCoins = (currentCoins - ENERGY_DRINK_COST_COINS).coerceAtLeast(0),
            requiredCoins = ENERGY_DRINK_COST_COINS,
        )
    }

    fun addCoffeeEnergy(
        state: EnergyState,
        todayDateKey: String = localTodayDateKey(),
        nowMs: Long = System.currentTimeMillis(),
    ): EnergyState {
        val normalized = normalizeEnergyForDate(state, todayDateKey, nowMs)
        if (normalized.currentEnergy >= MAX_DAILY_ENERGY) {
            return normalized
        }
        val nextEnergy = (normalized.currentEnergy + 1).coerceAtMost(MAX_DAILY_ENERGY)
        val nextTimer = if (nextEnergy >= MAX_DAILY_ENERGY) {
            0L
        } else {
            val capped = nowMs + recoveryDurationMsForEnergy(nextEnergy)
            if (normalized.nextRecoveryAtMs > nowMs) minOf(normalized.nextRecoveryAtMs, capped) else capped
        }
        return normalized.copy(
            currentEnergy = nextEnergy,
            maxEnergy = MAX_DAILY_ENERGY,
            nextRecoveryAtMs = nextTimer,
            energyDrinkBoostActive = false,
        )
    }

    fun activateEnergyDrink(
        todayDateKey: String = localTodayDateKey(),
    ): EnergyState {
        return EnergyState(
            currentEnergy = ENERGY_DRINK_AMOUNT,
            maxEnergy = MAX_DAILY_ENERGY,
            lastResetDateKey = todayDateKey,
            nextRecoveryAtMs = 0L,
            energyDrinkBoostActive = true,
        )
    }

    fun refillFullEnergy(
        todayDateKey: String = localTodayDateKey(),
    ): EnergyState {
        return EnergyState(
            currentEnergy = MAX_DAILY_ENERGY,
            maxEnergy = MAX_DAILY_ENERGY,
            lastResetDateKey = todayDateKey,
            nextRecoveryAtMs = 0L,
            energyDrinkBoostActive = false,
        )
    }

    fun grantPromoCoffeeEnergy(
        state: EnergyState,
        coffeeAmount: Int,
        todayDateKey: String = localTodayDateKey(),
        nowMs: Long = System.currentTimeMillis(),
    ): EnergyState {
        val normalized = normalizeEnergyForDate(state, todayDateKey, nowMs)
        val safeAdd = coffeeAmount.coerceAtLeast(0)
        val nextEnergy = (normalized.currentEnergy + safeAdd).coerceIn(0, MAX_STORED_ENERGY)
        val nextTimer = if (nextEnergy >= MAX_DAILY_ENERGY) {
            0L
        } else {
            nowMs + recoveryDurationMsForEnergy(nextEnergy)
        }
        return normalized.copy(
            currentEnergy = nextEnergy,
            maxEnergy = MAX_DAILY_ENERGY,
            lastResetDateKey = todayDateKey,
            nextRecoveryAtMs = nextTimer,
            energyDrinkBoostActive = normalized.energyDrinkBoostActive || nextEnergy > MAX_DAILY_ENERGY,
        )
    }

    fun applyLevelUpEnergyRefill(
        state: EnergyState,
        todayDateKey: String = localTodayDateKey(),
        nowMs: Long = System.currentTimeMillis(),
    ): EnergyState {
        val normalized = normalizeEnergyForDate(state, todayDateKey, nowMs)
        val nextEnergy = maxOf(normalized.currentEnergy, LEVEL_UP_REFILL_ENERGY)
        return normalized.copy(
            currentEnergy = nextEnergy,
            maxEnergy = MAX_DAILY_ENERGY,
            lastResetDateKey = todayDateKey,
            nextRecoveryAtMs = 0L,
            energyDrinkBoostActive = normalized.energyDrinkBoostActive && nextEnergy > MAX_DAILY_ENERGY,
        )
    }

    fun purchaseHeartsPack(
        currentHearts: Int,
        currentCoins: Int,
        packAmount: Int = HEART_PACK_AMOUNT,
        costCoins: Int = HEART_PACK_COST_COINS,
    ): HeartPurchaseResult {
        val safeHearts = currentHearts.coerceAtLeast(0)
        val safeCoins = currentCoins.coerceAtLeast(0)
        val safePack = packAmount.coerceAtLeast(1)
        val safeCost = costCoins.coerceAtLeast(0)
        if (safeCoins < safeCost) {
            return HeartPurchaseResult(
                status = HeartPurchaseStatus.INSUFFICIENT_COINS,
                heartsAfter = safeHearts,
                remainingCoins = safeCoins,
                addedHearts = 0,
                requiredCoins = safeCost,
            )
        }
        val nextHearts = (safeHearts + safePack).coerceAtMost(MAX_STORED_HEARTS)
        return HeartPurchaseResult(
            status = HeartPurchaseStatus.SUCCESS,
            heartsAfter = nextHearts,
            remainingCoins = (safeCoins - safeCost).coerceAtLeast(0),
            addedHearts = nextHearts - safeHearts,
            requiredCoins = safeCost,
        )
    }
}
