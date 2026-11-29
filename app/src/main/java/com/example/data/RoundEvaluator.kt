package com.example.data

import com.example.model.BotDifficulty
import com.example.model.Category
import com.example.model.CategoryEvaluation
import com.example.model.PersianTextHelper

object RoundEvaluator {

    fun computeScores(
        localValid: Boolean,
        opponentValid: Boolean,
        isShared: Boolean,
    ): Pair<Int, Int> {
        return when {
            localValid && opponentValid -> if (isShared) 5 to 5 else 10 to 10
            localValid && !opponentValid -> 10 to 0
            !localValid && opponentValid -> 0 to 10
            else -> 0 to 0
        }
    }

    fun evaluateAgainstBot(
        targetLetter: String,
        playerAnswers: Map<Category, String>,
        difficulty: BotDifficulty,
    ): List<CategoryEvaluation> {
        return Category.entries.map { category ->
            val rawPlayer = playerAnswers[category].orEmpty().trim()
            val botAnswer = WordBank.pickBotAnswer(targetLetter, category, difficulty)
            evaluateCategory(
                category = category,
                targetLetter = targetLetter,
                localAnswer = rawPlayer,
                opponentAnswer = botAnswer,
            )
        }
    }

    fun evaluateTwoPlayers(
        targetLetter: String,
        localAnswers: Map<Category, String>,
        opponentAnswers: Map<Category, String>,
    ): List<CategoryEvaluation> {
        return Category.entries.map { category ->
            val rawLocal = localAnswers[category].orEmpty().trim()
            val rawOpponent = opponentAnswers[category].orEmpty().trim()
            evaluateCategory(
                category = category,
                targetLetter = targetLetter,
                localAnswer = rawLocal,
                opponentAnswer = rawOpponent,
            )
        }
    }

    private fun evaluateCategory(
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
}
