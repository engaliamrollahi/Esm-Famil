package com.example.model

enum class AchievementGroup(
    val titleFa: String,
    val titleEn: String,
) {
    MILESTONES("پیروزی‌ها و رکورد", "Milestones"),
    LETTERS("تخصص حروف (۳۲)", "Letters (32)"),
    CATEGORIES("تخصص بخش‌ها (۲۰)", "Categories (20)"),
    PRECISION("دقت و سرعت", "Precision"),
    MASTERY("استادی و امتیاز", "Mastery"),
}

enum class AchievementIconKind {
    TROPHY,
    STAR,
    LETTER,
    CATEGORY,
    BOLT,
    CROWN,
    BOOK,
    FLAME,
    SHIELD,
    DIAMOND,
}

data class AchievementDefinition(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val descriptionFa: String,
    val descriptionEn: String,
    val group: AchievementGroup,
    val iconKind: AchievementIconKind,
    val target: Int,
    val difficulty: AchievementDifficulty = AchievementDifficulty.EASY,
    val coinReward: Int = difficulty.coinReward,
    val badgeText: String? = null,
    val categoryRef: Category? = null,
    val progressSelector: (AppStats, AchievementTrackerState) -> Int,
)

data class AchievementProgress(
    val definition: AchievementDefinition,
    val current: Int,
) {
    val target: Int get() = definition.target.coerceAtLeast(1)
    val clampedCurrent: Int get() = current.coerceIn(0, target)
    val isUnlocked: Boolean get() = current >= target
    val progressFraction: Float get() = (clampedCurrent.toFloat() / target.toFloat()).coerceIn(0f, 1f)
}

data class AchievementTrackerState(
    val letterWins: Map<String, Int> = emptyMap(),
    val categoryPerfectCounts: Map<String, Int> = emptyMap(),
    val allCategoriesRounds: Int = 0,
    val verifiedWordBankWords: Int = 0,
    val uniqueTenPointAnswers: Int = 0,
    val fastStopWins30s: Int = 0,
    val fastStopWins60s: Int = 0,
    val closeWins: Int = 0,
    val blowoutWins: Int = 0,
    val cleanSweepMatches: Int = 0,
    val noMistakeRounds: Int = 0,
    val easyAiWins: Int = 0,
    val mediumAiWins: Int = 0,
    val hardAiWins: Int = 0,
    val localGamesPlayed: Int = 0,
    val localWins: Int = 0,
    val bestRoundScore: Int = 0,
    val bestMatchScore: Int = 0,
) {
    fun winsForLetter(letter: String): Int = letterWins[letter] ?: 0
    fun perfectsForCategory(category: Category): Int = categoryPerfectCounts[category.name] ?: 0

    companion object {
        fun encodeIntMap(map: Map<String, Int>): String {
            if (map.isEmpty()) return ""
            return map.entries
                .filter { it.value > 0 }
                .joinToString(";") { (k, v) -> "$k=$v" }
        }

        fun decodeIntMap(raw: String?): Map<String, Int> {
            if (raw.isNullOrBlank()) return emptyMap()
            return buildMap {
                raw.split(";").forEach { entry ->
                    val idx = entry.indexOf('=')
                    if (idx > 0) {
                        val key = entry.substring(0, idx)
                        val value = entry.substring(idx + 1).toIntOrNull()
                        if (key.isNotBlank() && value != null && value > 0) {
                            put(key, value)
                        }
                    }
                }
            }
        }
    }
}
