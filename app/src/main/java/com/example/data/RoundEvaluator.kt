package com.example.data

import com.example.model.BotDifficulty
import com.example.model.Category
import com.example.model.CategoryEvaluation
import com.example.model.EconomyAndEnergyEngine
import com.example.model.GameVariant
import com.example.model.PersianTextHelper
import kotlin.math.roundToInt
import kotlin.random.Random

data class LiveAnswerCheck(
    val isNonEmpty: Boolean,
    val startsCorrect: Boolean,
    val previewText: String? = null,
)

object RoundEvaluator {

    fun computeScores(
        localValid: Boolean,
        opponentValid: Boolean,
        isShared: Boolean,
    ): Pair<Int, Int> {
        val packed = com.example.polyglot.java.RoundScoringKernel.computePackedScorePair(
            localValid,
            opponentValid,
            isShared,
        )
        return com.example.polyglot.java.RoundScoringKernel.unpackLocalScore(packed) to
            com.example.polyglot.java.RoundScoringKernel.unpackOpponentScore(packed)
    }

    fun checkLiveAnswer(
        answer: String,
        targetLetter: String,
        secondaryTargetLetter: String? = null,
        gameVariant: GameVariant = GameVariant.CLASSIC,
    ): LiveAnswerCheck {
        val trimmed = answer.trim()
        if (trimmed.isEmpty()) {
            return LiveAnswerCheck(isNonEmpty = false, startsCorrect = false, previewText = null)
        }
        return when (gameVariant) {
            GameVariant.CLASSIC, GameVariant.TURBO -> LiveAnswerCheck(
                isNonEmpty = true,
                startsCorrect = PersianTextHelper.startsWithTargetLetter(trimmed, targetLetter),
            )
            GameVariant.HYBRID -> {
                val matchesPrimary = PersianTextHelper.startsWithTargetLetter(trimmed, targetLetter)
                val matchesSecondary = secondaryTargetLetter != null &&
                    PersianTextHelper.startsWithTargetLetter(trimmed, secondaryTargetLetter)
                val matched = when {
                    matchesPrimary -> targetLetter
                    matchesSecondary -> secondaryTargetLetter
                    else -> null
                }
                LiveAnswerCheck(
                    isNonEmpty = true,
                    startsCorrect = matched != null,
                    previewText = matched,
                )
            }
            GameVariant.CHALLENGER -> {
                val containsBoth = PersianTextHelper.containsAllTargetLetters(trimmed, targetLetter, secondaryTargetLetter)
                val hasPrimary = PersianTextHelper.containsAllTargetLetters(trimmed, targetLetter, null)
                val hasSecondary = secondaryTargetLetter.isNullOrBlank() ||
                    PersianTextHelper.containsAllTargetLetters(trimmed, secondaryTargetLetter, null)
                val missingHint = when {
                    containsBoth -> null
                    !hasPrimary && !hasSecondary -> "BOTH"
                    !hasPrimary -> targetLetter
                    else -> secondaryTargetLetter
                }
                LiveAnswerCheck(
                    isNonEmpty = true,
                    startsCorrect = containsBoth,
                    previewText = missingHint,
                )
            }
            GameVariant.REVERSE -> {
                val reversed = trimmed.reversed()
                LiveAnswerCheck(
                    isNonEmpty = true,
                    startsCorrect = PersianTextHelper.startsWithTargetLetter(reversed, targetLetter),
                    previewText = reversed,
                )
            }
            GameVariant.FINGLISH -> LiveAnswerCheck(
                isNonEmpty = true,
                startsCorrect = VariantTextHelper.finglishStartsWithPersianLetter(trimmed, targetLetter),
            )
            GameVariant.ENGLISH -> {
                val englishLetter = VariantTextHelper.persianToEnglishLetter(targetLetter)
                val startsEn = VariantTextHelper.startsWithEnglishLetter(trimmed, englishLetter) &&
                    trimmed.any { it in 'A'..'Z' || it in 'a'..'z' } &&
                    trimmed.none { it in '\u0600'..'\u06FF' }
                LiveAnswerCheck(
                    isNonEmpty = true,
                    startsCorrect = startsEn,
                    previewText = englishLetter,
                )
            }
        }
    }

    fun getHintsForCategory(
        targetLetter: String,
        secondaryTargetLetter: String? = null,
        category: Category,
        gameVariant: GameVariant = GameVariant.CLASSIC,
    ): List<String> {
        return when (gameVariant) {
            GameVariant.ENGLISH -> {
                val enLetter = VariantTextHelper.persianToEnglishLetter(targetLetter)
                EnglishWordBank.getEntries(enLetter, category)
            }
            GameVariant.HYBRID -> {
                val primary = WordBank.getEntries(targetLetter, category)
                val secondary = secondaryTargetLetter?.let { WordBank.getEntries(it, category) }.orEmpty()
                primary + secondary
            }
            GameVariant.CHALLENGER -> {
                WordBank.getEntriesContainingAll(category, targetLetter, secondaryTargetLetter)
            }
            else -> WordBank.getEntries(targetLetter, category)
        }
    }

    fun evaluateAgainstBot(
        targetLetter: String,
        playerAnswers: Map<Category, String>,
        difficulty: BotDifficulty,
        secondaryTargetLetter: String? = null,
        gameVariant: GameVariant = GameVariant.CLASSIC,
        verdicts: Map<String, Boolean> = emptyMap(),
        localPlayerId: String = "local",
        categories: List<Category> = Category.entries,
        preGeneratedBotAnswers: Map<Category, String> = emptyMap(),
        smartnessLevel: Int? = null,
    ): List<CategoryEvaluation> {
        val activeSlotIndices: Set<Int>? = if (difficulty == BotDifficulty.UNBEATABLE) {
            categories.indices.toSet()
        } else if (smartnessLevel != null) {
            val fillRate = EconomyAndEnergyEngine.botFillRate(difficulty, smartnessLevel)
            val fillCount = (categories.size * fillRate).roundToInt().coerceIn(0, categories.size)
            categories.indices.shuffled().take(fillCount).toSet()
        } else {
            null
        }
        val effectivePickDifficulty = if (activeSlotIndices != null) BotDifficulty.UNBEATABLE else difficulty

        val rawEvaluations = categories.mapIndexed { index, category ->
            val rawPlayer = playerAnswers[category].orEmpty().trim()
            val slotAllowed = activeSlotIndices == null || index in activeSlotIndices
            val onlineWord = preGeneratedBotAnswers[category]?.trim().orEmpty()

            val botRawAndConverted: Pair<String, String?> = if (!slotAllowed) {
                "" to null
            } else if (difficulty == BotDifficulty.UNBEATABLE) {
                // Strictly online AI — never fall back to local WordBank
                if (onlineWord.isBlank()) {
                    "" to null
                } else {
                    when (gameVariant) {
                        GameVariant.REVERSE -> onlineWord.reversed() to onlineWord
                        GameVariant.FINGLISH -> onlineWord to VariantTextHelper.persianToFinglish(onlineWord)
                        else -> onlineWord to null
                    }
                }
            } else {
                when (gameVariant) {
                    GameVariant.HYBRID -> {
                        val letters = listOfNotNull(targetLetter, secondaryTargetLetter).distinct()
                        val chosenLetter = if (letters.size > 1 && Random.nextBoolean()) letters[1] else letters.first()
                        WordBank.pickBotAnswer(chosenLetter, category, effectivePickDifficulty) to null
                    }
                    GameVariant.CHALLENGER -> {
                        WordBank.pickBotAnswerContainingAll(targetLetter, secondaryTargetLetter, category, effectivePickDifficulty) to null
                    }
                    GameVariant.REVERSE -> {
                        val forward = WordBank.pickBotAnswer(targetLetter, category, effectivePickDifficulty)
                        if (forward.isBlank()) "" to null else forward.reversed() to forward
                    }
                    GameVariant.FINGLISH -> {
                        val persian = WordBank.pickBotAnswer(targetLetter, category, effectivePickDifficulty)
                        if (persian.isBlank()) "" to null else persian to VariantTextHelper.persianToFinglish(persian)
                    }
                    GameVariant.ENGLISH -> {
                        val enLetter = VariantTextHelper.persianToEnglishLetter(targetLetter)
                        EnglishWordBank.pickBotAnswer(enLetter, category, effectivePickDifficulty) to null
                    }
                    GameVariant.CLASSIC, GameVariant.TURBO -> {
                        WordBank.pickBotAnswer(targetLetter, category, effectivePickDifficulty) to null
                    }
                }
            }
            evaluateCategory(
                category = category,
                targetLetter = targetLetter,
                secondaryTargetLetter = secondaryTargetLetter,
                gameVariant = gameVariant,
                localAnswer = rawPlayer,
                opponentAnswer = botRawAndConverted.first,
                preconvertedOpponentAnswer = botRawAndConverted.second,
                isOpponentBot = true,
            )
        }
        return if (verdicts.isEmpty()) {
            rawEvaluations
        } else {
            applyVerdictsToSoloEvaluations(
                evaluations = rawEvaluations,
                targetLetter = targetLetter,
                secondaryTargetLetter = secondaryTargetLetter,
                gameVariant = gameVariant,
                verdicts = verdicts,
                localPlayerId = localPlayerId,
            )
        }
    }

    fun applyVerdictsToSoloEvaluations(
        evaluations: List<CategoryEvaluation>,
        targetLetter: String,
        secondaryTargetLetter: String? = null,
        gameVariant: GameVariant = GameVariant.CLASSIC,
        verdicts: Map<String, Boolean>,
        localPlayerId: String = "local",
    ): List<CategoryEvaluation> {
        return evaluations.map { eval ->
            val localKey = verdictKey(localPlayerId, eval.category)
            val botKey = verdictKey("bot", eval.category)
            val defaultLocalValid = eval.isPlayerValid
            val defaultBotValid = isBotAnswerDefaultValid(eval, targetLetter, secondaryTargetLetter, gameVariant)

            val localValid = if (eval.playerAnswer.isBlank()) false else (verdicts[localKey] ?: defaultLocalValid)
            val botValid = if (eval.botAnswer.isBlank()) false else (verdicts[botKey] ?: defaultBotValid)

            val localNorm = normalizedComparisonKey(eval.playerAnswer, eval.convertedPlayerAnswer, gameVariant)
            val botNorm = normalizedComparisonKey(eval.botAnswer, eval.convertedBotAnswer, gameVariant)
            val isShared = localValid && botValid && localNorm.isNotEmpty() && localNorm == botNorm
            val (localScore, botScore) = computeScores(localValid, botValid, isShared)

            eval.copy(
                isPlayerValid = localValid,
                isSharedAnswer = isShared,
                playerScore = localScore,
                botScore = botScore,
            )
        }
    }

    fun evaluateTwoPlayers(
        targetLetter: String,
        localAnswers: Map<Category, String>,
        opponentAnswers: Map<Category, String>,
        secondaryTargetLetter: String? = null,
        gameVariant: GameVariant = GameVariant.CLASSIC,
        categories: List<Category> = Category.entries,
    ): List<CategoryEvaluation> {
        return categories.map { category ->
            val rawLocal = localAnswers[category].orEmpty().trim()
            val rawOpponent = opponentAnswers[category].orEmpty().trim()
            evaluateCategory(
                category = category,
                targetLetter = targetLetter,
                secondaryTargetLetter = secondaryTargetLetter,
                gameVariant = gameVariant,
                localAnswer = rawLocal,
                opponentAnswer = rawOpponent,
                preconvertedOpponentAnswer = null,
                isOpponentBot = false,
            )
        }
    }

    fun evaluateMultiPlayer(
        targetLetter: String,
        secondaryTargetLetter: String? = null,
        gameVariant: GameVariant = GameVariant.CLASSIC,
        participants: List<com.example.model.MultiplayerParticipant>,
        answersByPlayerId: Map<String, Map<Category, String>>,
        localPlayerId: String,
        verdicts: Map<String, Boolean> = emptyMap(),
        categories: List<Category> = Category.entries,
    ): MultiPlayerEvaluationOutput {
        val scoreByPlayer = participants.associate { it.id to 0 }.toMutableMap()

        val evaluations = categories.map { category ->
            val rawEntries = participants.map { participant ->
                val rawAnswer = answersByPlayerId[participant.id]?.get(category).orEmpty().trim()
                val analyzed = analyzeSingleHumanAnswer(
                    category = category,
                    targetLetter = targetLetter,
                    secondaryTargetLetter = secondaryTargetLetter,
                    gameVariant = gameVariant,
                    rawAnswer = rawAnswer,
                )
                val verdictOverride = if (rawAnswer.isBlank()) false else verdicts[verdictKey(participant.id, category)]
                val effectiveValid = verdictOverride ?: analyzed.defaultValid
                Triple(participant, analyzed, effectiveValid)
            }

            val validKeyCounts = rawEntries
                .filter { (_, analyzed, effectiveValid) -> effectiveValid && analyzed.comparisonKey.isNotEmpty() }
                .groupingBy { (_, analyzed, _) -> analyzed.comparisonKey }
                .eachCount()

            val peerEntries = rawEntries.map { (participant, analyzed, effectiveValid) ->
                val count = if (effectiveValid) validKeyCounts[analyzed.comparisonKey] ?: 0 else 0
                val isShared = effectiveValid && count >= 2
                val score = when {
                    !effectiveValid -> 0
                    isShared -> 5
                    else -> 10
                }
                scoreByPlayer[participant.id] = (scoreByPlayer[participant.id] ?: 0) + score
                com.example.model.PlayerCategoryAnswerEntry(
                    playerId = participant.id,
                    playerName = participant.name,
                    avatar = participant.avatar,
                    photoBase64 = participant.photoBase64,
                    photoUrl = participant.photoUrl,
                    answer = analyzed.rawAnswer,
                    convertedAnswer = analyzed.convertedAnswer,
                    isValid = effectiveValid,
                    startsWithCorrectLetter = analyzed.startsCorrect,
                    score = score,
                    isShared = isShared,
                    matchedLetter = analyzed.matchedLetter,
                )
            }

            val localEntry = peerEntries.firstOrNull { it.playerId == localPlayerId } ?: peerEntries.firstOrNull()
            val bestPeer = peerEntries.filter { it.playerId != localPlayerId }.maxByOrNull { it.score }

            val localAnalyzed = rawEntries.firstOrNull { it.first.id == localPlayerId }?.second

            CategoryEvaluation(
                category = category,
                playerAnswer = localEntry?.answer.orEmpty(),
                botAnswer = bestPeer?.answer.orEmpty(),
                isPlayerValid = localEntry?.isValid ?: false,
                isKnownInWordBank = localAnalyzed?.knownInBank ?: false,
                isSharedAnswer = localEntry?.isShared ?: false,
                playerScore = localEntry?.score ?: 0,
                botScore = bestPeer?.score ?: 0,
                startsWithCorrectLetter = localEntry?.startsWithCorrectLetter ?: false,
                convertedPlayerAnswer = localEntry?.convertedAnswer,
                convertedBotAnswer = bestPeer?.convertedAnswer,
                matchedLetter = localEntry?.matchedLetter,
                peerAnswers = peerEntries,
            )
        }

        return MultiPlayerEvaluationOutput(
            evaluations = evaluations,
            roundScoresByPlayerId = scoreByPlayer,
        )
    }

    fun verdictKey(playerId: String, category: Category): String = "$playerId|${category.name}"

    data class MultiPlayerEvaluationOutput(
        val evaluations: List<CategoryEvaluation>,
        val roundScoresByPlayerId: Map<String, Int>,
    )

    private data class SingleAnswerAnalysis(
        val rawAnswer: String,
        val convertedAnswer: String?,
        val startsCorrect: Boolean,
        val knownInBank: Boolean,
        val defaultValid: Boolean,
        val comparisonKey: String,
        val matchedLetter: String?,
    )

    private fun analyzeSingleHumanAnswer(
        category: Category,
        targetLetter: String,
        secondaryTargetLetter: String?,
        gameVariant: GameVariant,
        rawAnswer: String,
    ): SingleAnswerAnalysis {
        if (rawAnswer.isBlank()) {
            return SingleAnswerAnalysis("", null, startsCorrect = false, knownInBank = false, defaultValid = false, comparisonKey = "", matchedLetter = null)
        }
        return when (gameVariant) {
            GameVariant.CLASSIC, GameVariant.TURBO -> {
                val startsCorrect = PersianTextHelper.startsWithTargetLetter(rawAnswer, targetLetter)
                val knownInBank = startsCorrect && WordBank.isKnownWord(targetLetter, category, rawAnswer)
                val valid = startsCorrect && (knownInBank || PersianTextHelper.isPlausibleWord(rawAnswer, targetLetter))
                SingleAnswerAnalysis(
                    rawAnswer = rawAnswer,
                    convertedAnswer = null,
                    startsCorrect = startsCorrect,
                    knownInBank = knownInBank,
                    defaultValid = valid,
                    comparisonKey = PersianTextHelper.normalize(rawAnswer),
                    matchedLetter = null,
                )
            }
            GameVariant.HYBRID -> {
                val allowed = listOfNotNull(targetLetter, secondaryTargetLetter).distinct()
                val matched = allowed.firstOrNull { PersianTextHelper.startsWithTargetLetter(rawAnswer, it) }
                val startsCorrect = matched != null
                val knownInBank = matched != null && WordBank.isKnownWord(matched, category, rawAnswer)
                val valid = matched != null && (knownInBank || PersianTextHelper.isPlausibleWord(rawAnswer, matched))
                SingleAnswerAnalysis(
                    rawAnswer = rawAnswer,
                    convertedAnswer = null,
                    startsCorrect = startsCorrect,
                    knownInBank = knownInBank,
                    defaultValid = valid,
                    comparisonKey = PersianTextHelper.normalize(rawAnswer),
                    matchedLetter = matched,
                )
            }
            GameVariant.CHALLENGER -> {
                val containsBoth = PersianTextHelper.containsAllTargetLetters(rawAnswer, targetLetter, secondaryTargetLetter)
                val knownInBank = containsBoth && WordBank.isKnownWordAnywhere(category, rawAnswer)
                val valid = containsBoth &&
                    (knownInBank || PersianTextHelper.isPlausibleChallengerWord(rawAnswer, targetLetter, secondaryTargetLetter))
                SingleAnswerAnalysis(
                    rawAnswer = rawAnswer,
                    convertedAnswer = null,
                    startsCorrect = containsBoth,
                    knownInBank = knownInBank,
                    defaultValid = valid,
                    comparisonKey = PersianTextHelper.normalize(rawAnswer),
                    matchedLetter = null,
                )
            }
            GameVariant.REVERSE -> {
                val reversed = rawAnswer.reversed()
                val startsCorrect = PersianTextHelper.startsWithTargetLetter(reversed, targetLetter)
                val knownInBank = startsCorrect && WordBank.isKnownWord(targetLetter, category, reversed)
                val valid = startsCorrect && (knownInBank || PersianTextHelper.isPlausibleWord(reversed, targetLetter))
                SingleAnswerAnalysis(
                    rawAnswer = rawAnswer,
                    convertedAnswer = reversed,
                    startsCorrect = startsCorrect,
                    knownInBank = knownInBank,
                    defaultValid = valid,
                    comparisonKey = PersianTextHelper.normalize(reversed),
                    matchedLetter = null,
                )
            }
            GameVariant.FINGLISH -> {
                val startsCorrect = VariantTextHelper.finglishStartsWithPersianLetter(rawAnswer, targetLetter)
                val converted = if (VariantTextHelper.isFinglishInput(rawAnswer)) {
                    VariantTextHelper.finglishToPersian(rawAnswer, targetLetter, category)
                } else {
                    ""
                }
                val knownInBank = startsCorrect && converted.isNotBlank() && WordBank.isKnownWord(targetLetter, category, converted)
                val valid = startsCorrect && (knownInBank || (VariantTextHelper.isPlausibleFinglishWord(rawAnswer, targetLetter) &&
                    PersianTextHelper.isPlausibleWord(converted, targetLetter)))
                SingleAnswerAnalysis(
                    rawAnswer = rawAnswer,
                    convertedAnswer = converted.ifBlank { null },
                    startsCorrect = startsCorrect,
                    knownInBank = knownInBank,
                    defaultValid = valid,
                    comparisonKey = PersianTextHelper.normalize(converted),
                    matchedLetter = null,
                )
            }
            GameVariant.ENGLISH -> {
                val englishLetter = VariantTextHelper.persianToEnglishLetter(targetLetter)
                val startsCorrect = VariantTextHelper.startsWithEnglishLetter(rawAnswer, englishLetter) &&
                    rawAnswer.none { it in '\u0600'..'\u06FF' }
                val knownInBank = startsCorrect && EnglishWordBank.isKnownWord(englishLetter, category, rawAnswer)
                val valid = startsCorrect && (knownInBank || VariantTextHelper.isPlausibleEnglishWord(rawAnswer, englishLetter))
                SingleAnswerAnalysis(
                    rawAnswer = rawAnswer,
                    convertedAnswer = null,
                    startsCorrect = startsCorrect,
                    knownInBank = knownInBank,
                    defaultValid = valid,
                    comparisonKey = VariantTextHelper.normalizeEnglish(rawAnswer),
                    matchedLetter = englishLetter,
                )
            }
        }
    }

    private fun isBotAnswerDefaultValid(
        eval: CategoryEvaluation,
        targetLetter: String,
        secondaryTargetLetter: String?,
        gameVariant: GameVariant,
    ): Boolean {
        if (eval.botAnswer.isBlank()) return false
        return when (gameVariant) {
            GameVariant.CLASSIC, GameVariant.TURBO ->
                PersianTextHelper.startsWithTargetLetter(eval.botAnswer, targetLetter)
            GameVariant.HYBRID -> {
                val allowed = listOfNotNull(targetLetter, secondaryTargetLetter).distinct()
                allowed.any { PersianTextHelper.startsWithTargetLetter(eval.botAnswer, it) }
            }
            GameVariant.CHALLENGER -> {
                PersianTextHelper.containsAllTargetLetters(eval.botAnswer, targetLetter, secondaryTargetLetter)
            }
            GameVariant.REVERSE -> {
                val rev = eval.convertedBotAnswer ?: eval.botAnswer.reversed()
                PersianTextHelper.startsWithTargetLetter(rev, targetLetter)
            }
            GameVariant.FINGLISH ->
                PersianTextHelper.startsWithTargetLetter(eval.botAnswer, targetLetter)
            GameVariant.ENGLISH -> {
                val enLetter = VariantTextHelper.persianToEnglishLetter(targetLetter)
                VariantTextHelper.startsWithEnglishLetter(eval.botAnswer, enLetter)
            }
        }
    }

    private fun normalizedComparisonKey(
        rawAnswer: String,
        convertedAnswer: String?,
        gameVariant: GameVariant,
    ): String {
        return when (gameVariant) {
            GameVariant.ENGLISH -> VariantTextHelper.normalizeEnglish(rawAnswer)
            GameVariant.REVERSE -> PersianTextHelper.normalize(convertedAnswer ?: rawAnswer.reversed())
            GameVariant.FINGLISH -> PersianTextHelper.normalize(convertedAnswer ?: rawAnswer)
            GameVariant.CLASSIC, GameVariant.TURBO, GameVariant.HYBRID, GameVariant.CHALLENGER ->
                PersianTextHelper.normalize(rawAnswer)
        }
    }

    private fun evaluateCategory(
        category: Category,
        targetLetter: String,
        secondaryTargetLetter: String?,
        gameVariant: GameVariant,
        localAnswer: String,
        opponentAnswer: String,
        preconvertedOpponentAnswer: String?,
        isOpponentBot: Boolean,
    ): CategoryEvaluation {
        return when (gameVariant) {
            GameVariant.CLASSIC, GameVariant.TURBO -> {
                evaluateStandard(category, targetLetter, localAnswer, opponentAnswer)
            }
            GameVariant.HYBRID -> {
                evaluateHybrid(category, targetLetter, secondaryTargetLetter, localAnswer, opponentAnswer)
            }
            GameVariant.CHALLENGER -> {
                evaluateChallenger(category, targetLetter, secondaryTargetLetter, localAnswer, opponentAnswer)
            }
            GameVariant.REVERSE -> {
                evaluateReverse(category, targetLetter, localAnswer, opponentAnswer, preconvertedOpponentAnswer)
            }
            GameVariant.FINGLISH -> {
                evaluateFinglish(category, targetLetter, localAnswer, opponentAnswer, preconvertedOpponentAnswer, isOpponentBot)
            }
            GameVariant.ENGLISH -> {
                evaluateEnglish(category, targetLetter, localAnswer, opponentAnswer)
            }
        }
    }

    private fun evaluateStandard(
        category: Category,
        targetLetter: String,
        localAnswer: String,
        opponentAnswer: String,
    ): CategoryEvaluation {
        val startsCorrect = localAnswer.isNotBlank() &&
            PersianTextHelper.startsWithTargetLetter(localAnswer, targetLetter)
        val knownInBank = startsCorrect && WordBank.isKnownWord(targetLetter, category, localAnswer)
        val localValid = startsCorrect && (knownInBank || PersianTextHelper.isPlausibleWord(localAnswer, targetLetter))

        val opponentValid = opponentAnswer.isNotBlank() &&
            PersianTextHelper.startsWithTargetLetter(opponentAnswer, targetLetter) &&
            (WordBank.isKnownWord(targetLetter, category, opponentAnswer) ||
                PersianTextHelper.isPlausibleWord(opponentAnswer, targetLetter))

        val localNorm = PersianTextHelper.normalize(localAnswer)
        val opponentNorm = PersianTextHelper.normalize(opponentAnswer)
        val isShared = localValid && opponentValid && localNorm.isNotEmpty() && localNorm == opponentNorm

        val (localScore, opponentScore) = computeScores(
            localValid = localValid,
            opponentValid = opponentValid,
            isShared = isShared,
        )

        return CategoryEvaluation(
            category = category,
            playerAnswer = localAnswer,
            botAnswer = opponentAnswer,
            isPlayerValid = localValid,
            isKnownInWordBank = knownInBank,
            isSharedAnswer = isShared,
            playerScore = localScore,
            botScore = opponentScore,
            startsWithCorrectLetter = startsCorrect,
        )
    }

    private fun evaluateHybrid(
        category: Category,
        targetLetter: String,
        secondaryTargetLetter: String?,
        localAnswer: String,
        opponentAnswer: String,
    ): CategoryEvaluation {
        val allowedLetters = listOfNotNull(targetLetter, secondaryTargetLetter).distinct()
        val matchedLocalLetter = if (localAnswer.isBlank()) {
            null
        } else {
            allowedLetters.firstOrNull { PersianTextHelper.startsWithTargetLetter(localAnswer, it) }
        }
        val startsCorrect = matchedLocalLetter != null
        val knownInBank = matchedLocalLetter != null &&
            WordBank.isKnownWord(matchedLocalLetter, category, localAnswer)
        val localValid = matchedLocalLetter != null &&
            (knownInBank || PersianTextHelper.isPlausibleWord(localAnswer, matchedLocalLetter))

        val matchedOpponentLetter = if (opponentAnswer.isBlank()) {
            null
        } else {
            allowedLetters.firstOrNull { PersianTextHelper.startsWithTargetLetter(opponentAnswer, it) }
        }
        val opponentValid = matchedOpponentLetter != null &&
            (WordBank.isKnownWord(matchedOpponentLetter, category, opponentAnswer) ||
                PersianTextHelper.isPlausibleWord(opponentAnswer, matchedOpponentLetter))

        val localNorm = PersianTextHelper.normalize(localAnswer)
        val opponentNorm = PersianTextHelper.normalize(opponentAnswer)
        val isShared = localValid && opponentValid && localNorm.isNotEmpty() && localNorm == opponentNorm

        val (localScore, opponentScore) = computeScores(
            localValid = localValid,
            opponentValid = opponentValid,
            isShared = isShared,
        )

        return CategoryEvaluation(
            category = category,
            playerAnswer = localAnswer,
            botAnswer = opponentAnswer,
            isPlayerValid = localValid,
            isKnownInWordBank = knownInBank,
            isSharedAnswer = isShared,
            playerScore = localScore,
            botScore = opponentScore,
            startsWithCorrectLetter = startsCorrect,
            matchedLetter = matchedLocalLetter,
        )
    }

    private fun evaluateChallenger(
        category: Category,
        targetLetter: String,
        secondaryTargetLetter: String?,
        localAnswer: String,
        opponentAnswer: String,
    ): CategoryEvaluation {
        val localContainsBoth = localAnswer.isNotBlank() &&
            PersianTextHelper.containsAllTargetLetters(localAnswer, targetLetter, secondaryTargetLetter)
        val knownInBank = localContainsBoth && WordBank.isKnownWordAnywhere(category, localAnswer)
        val localValid = localContainsBoth &&
            (knownInBank || PersianTextHelper.isPlausibleChallengerWord(localAnswer, targetLetter, secondaryTargetLetter))

        val oppContainsBoth = opponentAnswer.isNotBlank() &&
            PersianTextHelper.containsAllTargetLetters(opponentAnswer, targetLetter, secondaryTargetLetter)
        val opponentValid = oppContainsBoth &&
            (WordBank.isKnownWordAnywhere(category, opponentAnswer) ||
                PersianTextHelper.isPlausibleChallengerWord(opponentAnswer, targetLetter, secondaryTargetLetter))

        val localNorm = PersianTextHelper.normalize(localAnswer)
        val opponentNorm = PersianTextHelper.normalize(opponentAnswer)
        val isShared = localValid && opponentValid && localNorm.isNotEmpty() && localNorm == opponentNorm

        val (localScore, opponentScore) = computeScores(
            localValid = localValid,
            opponentValid = opponentValid,
            isShared = isShared,
        )

        return CategoryEvaluation(
            category = category,
            playerAnswer = localAnswer,
            botAnswer = opponentAnswer,
            isPlayerValid = localValid,
            isKnownInWordBank = knownInBank,
            isSharedAnswer = isShared,
            playerScore = localScore,
            botScore = opponentScore,
            startsWithCorrectLetter = localContainsBoth,
        )
    }

    private fun evaluateReverse(
        category: Category,
        targetLetter: String,
        localAnswer: String,
        opponentAnswer: String,
        preconvertedOpponentAnswer: String?,
    ): CategoryEvaluation {
        val reversedLocal = localAnswer.reversed()
        val startsCorrect = localAnswer.isNotBlank() &&
            PersianTextHelper.startsWithTargetLetter(reversedLocal, targetLetter)
        val knownInBank = startsCorrect && WordBank.isKnownWord(targetLetter, category, reversedLocal)
        val localValid = startsCorrect &&
            (knownInBank || PersianTextHelper.isPlausibleWord(reversedLocal, targetLetter))

        val reversedOpponent = preconvertedOpponentAnswer ?: opponentAnswer.reversed()
        val opponentValid = opponentAnswer.isNotBlank() &&
            PersianTextHelper.startsWithTargetLetter(reversedOpponent, targetLetter) &&
            (WordBank.isKnownWord(targetLetter, category, reversedOpponent) ||
                PersianTextHelper.isPlausibleWord(reversedOpponent, targetLetter))

        val localNorm = PersianTextHelper.normalize(reversedLocal)
        val opponentNorm = PersianTextHelper.normalize(reversedOpponent)
        val isShared = localValid && opponentValid && localNorm.isNotEmpty() && localNorm == opponentNorm

        val (localScore, opponentScore) = computeScores(
            localValid = localValid,
            opponentValid = opponentValid,
            isShared = isShared,
        )

        return CategoryEvaluation(
            category = category,
            playerAnswer = localAnswer,
            botAnswer = opponentAnswer,
            isPlayerValid = localValid,
            isKnownInWordBank = knownInBank,
            isSharedAnswer = isShared,
            playerScore = localScore,
            botScore = opponentScore,
            startsWithCorrectLetter = startsCorrect,
            convertedPlayerAnswer = if (localAnswer.isNotBlank()) reversedLocal else null,
            convertedBotAnswer = if (opponentAnswer.isNotBlank()) reversedOpponent else null,
        )
    }

    private fun evaluateFinglish(
        category: Category,
        targetLetter: String,
        localAnswer: String,
        opponentAnswer: String,
        preconvertedOpponentAnswer: String?,
        isOpponentBot: Boolean,
    ): CategoryEvaluation {
        val startsCorrect = localAnswer.isNotBlank() &&
            VariantTextHelper.finglishStartsWithPersianLetter(localAnswer, targetLetter)
        val convertedLocal = if (localAnswer.isNotBlank() && VariantTextHelper.isFinglishInput(localAnswer)) {
            VariantTextHelper.finglishToPersian(localAnswer, targetLetter, category)
        } else {
            ""
        }
        val knownInBank = startsCorrect &&
            convertedLocal.isNotBlank() &&
            WordBank.isKnownWord(targetLetter, category, convertedLocal)
        val localValid = startsCorrect &&
            (knownInBank || (VariantTextHelper.isPlausibleFinglishWord(localAnswer, targetLetter) &&
                PersianTextHelper.isPlausibleWord(convertedLocal, targetLetter)))

        val opponentPersian: String
        val opponentConvertedDisplay: String?
        val opponentValid: Boolean
        if (isOpponentBot) {
            opponentPersian = opponentAnswer
            opponentConvertedDisplay = preconvertedOpponentAnswer
            opponentValid = opponentPersian.isNotBlank() &&
                PersianTextHelper.startsWithTargetLetter(opponentPersian, targetLetter)
        } else {
            val oppStarts = opponentAnswer.isNotBlank() &&
                VariantTextHelper.finglishStartsWithPersianLetter(opponentAnswer, targetLetter)
            val oppConv = if (opponentAnswer.isNotBlank() && VariantTextHelper.isFinglishInput(opponentAnswer)) {
                VariantTextHelper.finglishToPersian(opponentAnswer, targetLetter, category)
            } else {
                ""
            }
            opponentPersian = oppConv
            opponentConvertedDisplay = if (oppConv.isNotBlank()) oppConv else null
            opponentValid = oppStarts && oppConv.isNotBlank() &&
                (WordBank.isKnownWord(targetLetter, category, oppConv) ||
                    (VariantTextHelper.isPlausibleFinglishWord(opponentAnswer, targetLetter) &&
                        PersianTextHelper.isPlausibleWord(oppConv, targetLetter)))
        }

        val localNorm = PersianTextHelper.normalize(convertedLocal)
        val opponentNorm = PersianTextHelper.normalize(opponentPersian)
        val isShared = localValid && opponentValid && localNorm.isNotEmpty() && localNorm == opponentNorm

        val (localScore, opponentScore) = computeScores(
            localValid = localValid,
            opponentValid = opponentValid,
            isShared = isShared,
        )

        return CategoryEvaluation(
            category = category,
            playerAnswer = localAnswer,
            botAnswer = opponentAnswer,
            isPlayerValid = localValid,
            isKnownInWordBank = knownInBank,
            isSharedAnswer = isShared,
            playerScore = localScore,
            botScore = opponentScore,
            startsWithCorrectLetter = startsCorrect,
            convertedPlayerAnswer = convertedLocal.ifBlank { null },
            convertedBotAnswer = opponentConvertedDisplay,
        )
    }

    private fun evaluateEnglish(
        category: Category,
        targetLetter: String,
        localAnswer: String,
        opponentAnswer: String,
    ): CategoryEvaluation {
        val englishLetter = VariantTextHelper.persianToEnglishLetter(targetLetter)
        val startsCorrect = localAnswer.isNotBlank() &&
            VariantTextHelper.startsWithEnglishLetter(localAnswer, englishLetter) &&
            localAnswer.none { it in '\u0600'..'\u06FF' }
        val knownInBank = startsCorrect && EnglishWordBank.isKnownWord(englishLetter, category, localAnswer)
        val localValid = startsCorrect &&
            (knownInBank || VariantTextHelper.isPlausibleEnglishWord(localAnswer, englishLetter))

        val opponentValid = opponentAnswer.isNotBlank() &&
            VariantTextHelper.startsWithEnglishLetter(opponentAnswer, englishLetter) &&
            (EnglishWordBank.isKnownWord(englishLetter, category, opponentAnswer) ||
                VariantTextHelper.isPlausibleEnglishWord(opponentAnswer, englishLetter))

        val localNorm = VariantTextHelper.normalizeEnglish(localAnswer)
        val opponentNorm = VariantTextHelper.normalizeEnglish(opponentAnswer)
        val isShared = localValid && opponentValid && localNorm.isNotEmpty() && localNorm == opponentNorm

        val (localScore, opponentScore) = computeScores(
            localValid = localValid,
            opponentValid = opponentValid,
            isShared = isShared,
        )

        return CategoryEvaluation(
            category = category,
            playerAnswer = localAnswer,
            botAnswer = opponentAnswer,
            isPlayerValid = localValid,
            isKnownInWordBank = knownInBank,
            isSharedAnswer = isShared,
            playerScore = localScore,
            botScore = opponentScore,
            startsWithCorrectLetter = startsCorrect,
            matchedLetter = englishLetter,
        )
    }
}
