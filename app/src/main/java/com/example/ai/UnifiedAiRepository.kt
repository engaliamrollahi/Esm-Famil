package com.example.ai

import com.example.model.AiProvider
import com.example.model.AppLanguage
import com.example.model.AppStats
import com.example.model.Category
import com.example.model.CategoryEvaluation
import com.example.model.GameSettings
import com.example.model.GameVariant
import com.example.model.PlayerAnalyticsState
import com.example.model.PlayerReportSummary
import kotlinx.coroutines.flow.Flow

class UnifiedAiRepository(
    private val gemini: GeminiAiRepository = GeminiAiRepository(),
    private val openAi: OpenAiChatRepository = OpenAiChatRepository(),
) {

    suspend fun suggestWords(
        targetLetter: String,
        scriptModeLabel: String,
        categoryFilter: Category?,
        language: AppLanguage,
        aiSettings: GameSettings = GameSettings(),
    ): Result<GeminiWordFinderUiState.Success> {
        return when (aiSettings.aiProvider) {
            AiProvider.GEMINI -> gemini.suggestWords(targetLetter, scriptModeLabel, categoryFilter, language, aiSettings)
            AiProvider.CHATGPT -> openAi.suggestWords(targetLetter, scriptModeLabel, categoryFilter, language, aiSettings)
        }
    }

    fun streamLetterCoach(
        targetLetter: String,
        scriptModeLabel: String,
        categoryFilter: Category?,
        language: AppLanguage,
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        return when (aiSettings.aiProvider) {
            AiProvider.GEMINI -> gemini.streamLetterCoach(targetLetter, scriptModeLabel, categoryFilter, language, aiSettings)
            AiProvider.CHATGPT -> openAi.streamLetterCoach(targetLetter, scriptModeLabel, categoryFilter, language, aiSettings)
        }
    }

    fun streamReportCardCoach(
        stats: AppStats,
        analytics: PlayerAnalyticsState,
        report: PlayerReportSummary,
        language: AppLanguage,
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        return when (aiSettings.aiProvider) {
            AiProvider.GEMINI -> gemini.streamReportCardCoach(stats, analytics, report, language, aiSettings)
            AiProvider.CHATGPT -> openAi.streamReportCardCoach(stats, analytics, report, language, aiSettings)
        }
    }

    fun streamAboutFeaturesSummary(
        language: AppLanguage,
        stats: AppStats = AppStats(),
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        return when (aiSettings.aiProvider) {
            AiProvider.GEMINI -> gemini.streamAboutFeaturesSummary(language, stats, aiSettings)
            AiProvider.CHATGPT -> openAi.streamAboutFeaturesSummary(language, stats, aiSettings)
        }
    }

    fun streamAboutChangelogSummary(
        language: AppLanguage,
        stats: AppStats = AppStats(),
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        return when (aiSettings.aiProvider) {
            AiProvider.GEMINI -> gemini.streamAboutChangelogSummary(language, stats, aiSettings)
            AiProvider.CHATGPT -> openAi.streamAboutChangelogSummary(language, stats, aiSettings)
        }
    }

    fun streamAboutChangelogBatchSummary(
        batch: com.example.model.ChangelogBatch,
        language: AppLanguage,
        stats: AppStats = AppStats(),
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        return when (aiSettings.aiProvider) {
            AiProvider.GEMINI -> gemini.streamAboutChangelogBatchSummary(batch, language, stats, aiSettings)
            AiProvider.CHATGPT -> openAi.streamAboutChangelogBatchSummary(batch, language, stats, aiSettings)
        }
    }

    fun streamAboutNextVersionPrediction(
        language: AppLanguage,
        stats: AppStats = AppStats(),
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        return when (aiSettings.aiProvider) {
            AiProvider.GEMINI -> gemini.streamAboutNextVersionPrediction(language, stats, aiSettings)
            AiProvider.CHATGPT -> openAi.streamAboutNextVersionPrediction(language, stats, aiSettings)
        }
    }

    fun streamAboutPrivacySummary(
        language: AppLanguage,
        stats: AppStats = AppStats(),
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        return when (aiSettings.aiProvider) {
            AiProvider.GEMINI -> gemini.streamAboutPrivacySummary(language, stats, aiSettings)
            AiProvider.CHATGPT -> openAi.streamAboutPrivacySummary(language, stats, aiSettings)
        }
    }

    fun streamGuideAssistant(
        question: String,
        language: AppLanguage,
        stats: AppStats = AppStats(),
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        return when (aiSettings.aiProvider) {
            AiProvider.GEMINI -> gemini.streamGuideAssistant(question, language, stats, aiSettings)
            AiProvider.CHATGPT -> openAi.streamGuideAssistant(question, language, stats, aiSettings)
        }
    }

    fun streamSettingsAdvisor(
        settings: GameSettings,
        stats: AppStats,
        question: String,
        language: AppLanguage,
    ): Flow<String> {
        return when (settings.aiProvider) {
            AiProvider.GEMINI -> gemini.streamSettingsAdvisor(settings, stats, question, language)
            AiProvider.CHATGPT -> openAi.streamSettingsAdvisor(settings, stats, question, language)
        }
    }

    fun streamSoloRoundHelper(
        targetLetter: String,
        secondaryTargetLetter: String?,
        gameVariant: GameVariant,
        emptyCategories: List<Category>,
        language: AppLanguage,
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        return when (aiSettings.aiProvider) {
            AiProvider.GEMINI -> gemini.streamSoloRoundHelper(targetLetter, secondaryTargetLetter, gameVariant, emptyCategories, language, aiSettings)
            AiProvider.CHATGPT -> openAi.streamSoloRoundHelper(targetLetter, secondaryTargetLetter, gameVariant, emptyCategories, language, aiSettings)
        }
    }

    suspend fun judgeRoundAnswers(
        roundNumber: Int,
        targetLetter: String,
        secondaryTargetLetter: String?,
        gameVariant: GameVariant,
        evaluations: List<CategoryEvaluation>,
        language: AppLanguage,
        aiSettings: GameSettings = GameSettings(),
    ): Result<GeminiJudgeUiState.Success> {
        return when (aiSettings.aiProvider) {
            AiProvider.GEMINI -> gemini.judgeRoundAnswers(roundNumber, targetLetter, secondaryTargetLetter, gameVariant, evaluations, language, aiSettings)
            AiProvider.CHATGPT -> openAi.judgeRoundAnswers(roundNumber, targetLetter, secondaryTargetLetter, gameVariant, evaluations, language, aiSettings)
        }
    }

    suspend fun generateUnbeatableBotAnswers(
        targetLetter: String,
        secondaryTargetLetter: String?,
        gameVariant: GameVariant,
        categories: List<Category>,
        language: AppLanguage,
        aiSettings: GameSettings = GameSettings(),
    ): Result<Map<Category, String>> {
        return when (aiSettings.aiProvider) {
            AiProvider.GEMINI -> gemini.generateUnbeatableBotAnswers(targetLetter, secondaryTargetLetter, gameVariant, categories, language, aiSettings)
            AiProvider.CHATGPT -> openAi.generateUnbeatableBotAnswers(targetLetter, secondaryTargetLetter, gameVariant, categories, language, aiSettings)
        }
    }

    fun streamBilingualTranslate(
        query: String,
        toEnglish: Boolean,
        language: AppLanguage,
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        return when (aiSettings.aiProvider) {
            AiProvider.GEMINI -> gemini.streamBilingualTranslate(query, toEnglish, language, aiSettings)
            AiProvider.CHATGPT -> openAi.streamBilingualTranslate(query, toEnglish, language, aiSettings)
        }
    }

    suspend fun localizePlayerNameToPersian(
        rawName: String,
        finglishBaseline: String,
        language: AppLanguage,
        aiSettings: GameSettings = GameSettings(),
    ): Result<String> {
        return when (aiSettings.aiProvider) {
            AiProvider.GEMINI -> gemini.localizePlayerNameToPersian(rawName, finglishBaseline, language, aiSettings)
            AiProvider.CHATGPT -> openAi.localizePlayerNameToPersian(rawName, finglishBaseline, language, aiSettings)
        }
    }
}
