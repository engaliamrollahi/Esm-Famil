package com.example

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.DailyChallengeEngine
import com.example.data.SettingsRepository
import com.example.model.ActiveRoundState
import com.example.model.AppLanguage
import com.example.model.AppStats
import com.example.model.BotDifficulty
import com.example.model.Category
import com.example.model.DailyChallengeSubmission
import com.example.model.DailyChallengeUiState
import com.example.model.DailyLeaderboardEntry
import com.example.model.GameMode
import com.example.model.GameSettings
import com.example.model.LocalCacheStatus
import com.example.model.LocalLobbyState
import com.example.model.PlayerAvatar
import com.example.ui.components.DailyLeaderboardDialog
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.HomeSetupScreen
import com.example.ui.theme.EsmFamilTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "fa")
class DailyChallengeAndCacheTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `settingsRepository caches 20 categories and tracks offline progress sync queue`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = SettingsRepository(context)

        repo.ensureCategoriesCached()
        val cachedCats = repo.cachedCategoriesFlow.first()
        assertEquals(Category.entries.size, cachedCats.size)
        assertTrue(cachedCats.all { it.persianWordCount > 0 })

        repo.recordMatchResult(
            playerScore = 120,
            won = true,
            difficulty = BotDifficulty.MEDIUM,
            perfectRoundsEarned = 0,
            gameMode = GameMode.AI,
        )
        val sub = DailyChallengeSubmission(
            dateKey = "2026-12-01",
            targetLetter = "م",
            categoryIds = Category.entries.take(5).map { it.id },
            score = 40,
            validCount = 4,
            elapsedSeconds = 52,
            completedAtMs = 123456L,
            syncedToCloud = false,
        )
        repo.saveDailyChallengeCompletion(sub)

        val pendingStatus = repo.localCacheStatusFlow.first()
        assertEquals(20, pendingStatus.categoriesCachedCount)
        assertTrue(pendingStatus.hasPendingProgressSync)
        assertEquals(1, pendingStatus.pendingDailySyncCount)

        repo.markDailyChallengeSynced("2026-12-01", syncedAtMs = 999999L)
        repo.markCloudProgressSynced(syncedAtMs = 999999L)

        val syncedStatus = repo.localCacheStatusFlow.first()
        assertFalse(syncedStatus.hasPendingProgressSync)
        assertEquals(0, syncedStatus.pendingDailySyncCount)
        assertEquals(999999L, syncedStatus.lastCloudSyncAtMs)
    }

    @Test
    fun `gamePlayScreen triggers confetti celebration only when all 20 categories are completed`() {
        val initialAnswers = Category.entries
            .take(19)
            .associateWith { "مثال" } + (Category.entries.last() to "")

        var roundState by mutableStateOf(
            ActiveRoundState(
                roundNumber = 1,
                totalRounds = 1,
                targetLetter = "م",
                totalDurationSeconds = 120,
                remainingSeconds = 100,
                answers = initialAnswers,
                activeCategories = Category.entries,
            )
        )
        var completionCallbackCount = 0

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            EsmFamilTheme(language = AppLanguage.PERSIAN) {
                GamePlayScreen(
                    roundState = roundState,
                    soundEnabled = false,
                    onToggleSound = {},
                    onAnswerChange = { cat, value ->
                        roundState = roundState.copy(
                            answers = roundState.answers.toMutableMap().apply { this[cat] = value }
                        )
                    },
                    onSubmitRound = {},
                    onExitGame = {},
                    onAllCategoriesCompleted = { completionCallbackCount += 1 },
                )
            }
        }

        composeRule.mainClock.advanceTimeBy(200L)
        assertEquals(0, completionCallbackCount)
        composeRule.onNodeWithTag("confetti_overlay").assertDoesNotExist()

        roundState = roundState.copy(
            answers = roundState.answers.toMutableMap().apply {
                this[Category.entries.last()] = "مریم"
            }
        )
        composeRule.mainClock.advanceTimeBy(350L)

        assertEquals(1, completionCallbackCount)
        composeRule.onNodeWithTag("confetti_overlay").assertExists()
        composeRule.onNodeWithTag("confetti_celebration_banner").assertExists()
    }

    @Test
    fun `gamePlayScreen daily challenge renders 5 categories without 20 category confetti`() {
        val spec = DailyChallengeEngine.generateForDate("2026-12-01")
        val roundState = ActiveRoundState(
            roundNumber = 1,
            totalRounds = 1,
            targetLetter = spec.targetLetter,
            totalDurationSeconds = spec.timerSeconds,
            remainingSeconds = spec.timerSeconds,
            answers = spec.categories.associateWith { "سلام" },
            activeCategories = spec.categories,
            isDailyChallenge = true,
            dailyDateKey = spec.dateKey,
        )
        var completionCount = 0

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            EsmFamilTheme(language = AppLanguage.PERSIAN) {
                GamePlayScreen(
                    roundState = roundState,
                    soundEnabled = false,
                    onToggleSound = {},
                    onAnswerChange = { _, _ -> },
                    onSubmitRound = {},
                    onExitGame = {},
                    onAllCategoriesCompleted = { completionCount += 1 },
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(200L)

        composeRule.onNodeWithTag("input_${spec.categories.first().id}").assertExists()
        val omitted = Category.entries.first { it !in spec.categories }
        composeRule.onNodeWithTag("input_${omitted.id}").assertDoesNotExist()
        assertEquals(0, completionCount)
        composeRule.onNodeWithTag("confetti_overlay").assertDoesNotExist()
    }

    @Test
    fun `homeSetupScreen displays offline cache status, daily challenge card, and global rank`() {
        val spec = DailyChallengeEngine.generateForDate("2026-12-01")
        val dailyState = DailyChallengeUiState(
            spec = spec,
            localSubmission = DailyChallengeSubmission(
                dateKey = spec.dateKey,
                targetLetter = spec.targetLetter,
                categoryIds = spec.categories.map { it.id },
                score = 45,
                validCount = 5,
                elapsedSeconds = 41,
                completedAtMs = 1000L,
                syncedToCloud = true,
            ),
            leaderboard = listOf(
                DailyLeaderboardEntry(
                    userId = "u1",
                    displayName = "Ali",
                    avatar = PlayerAvatar.PEN_MASTER,
                    dateKey = spec.dateKey,
                    targetLetter = spec.targetLetter,
                    score = 50,
                    validCount = 5,
                    elapsedSeconds = 30,
                    rank = 1,
                ),
                DailyLeaderboardEntry(
                    userId = "local_offline_player",
                    displayName = "بازیکن",
                    avatar = PlayerAvatar.EXPLORER,
                    dateKey = spec.dateKey,
                    targetLetter = spec.targetLetter,
                    score = 45,
                    validCount = 5,
                    elapsedSeconds = 41,
                    rank = 2,
                ),
            ),
            globalRank = 2,
            totalParticipants = 2,
        )
        var startedDaily = false
        var openedLeaderboard = false

        composeRule.setContent {
            EsmFamilTheme(language = AppLanguage.PERSIAN) {
                HomeSetupScreen(
                    settings = GameSettings(language = AppLanguage.PERSIAN),
                    stats = AppStats(),
                    selectedGameMode = GameMode.AI,
                    localLobbyState = LocalLobbyState(),
                    isBluetoothSupported = false,
                    isBluetoothEnabled = false,
                    missingBluetoothHostPermissions = { emptyList() },
                    missingBluetoothScanPermissions = { emptyList() },
                    onSelectGameMode = {},
                    onSelectLocalTransport = {},
                    onStartLocalHosting = {},
                    onStartLocalDiscovery = {},
                    onConnectLocalPeer = {},
                    onConnectDirectWifi = { _, _ -> },
                    onDisconnectLocalLobby = {},
                    onStartGame = {},
                    onOpenProfile = {},
                    dailyChallengeState = dailyState,
                    localCacheStatus = LocalCacheStatus(
                        categoriesCachedCount = 20,
                        hasPendingProgressSync = false,
                        pendingDailySyncCount = 0,
                    ),
                    onStartDailyChallenge = { startedDaily = true },
                    onOpenDailyLeaderboard = { openedLeaderboard = true },
                )
            }
        }

        composeRule.onNodeWithTag("hud_coins_pill").assertIsDisplayed()
        composeRule.onNodeWithTag("hud_coffee_energy_pill").assertIsDisplayed()
        composeRule.onNodeWithTag("home_accordion_daily_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("daily_challenge_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("daily_challenge_categories").assertIsDisplayed()
        composeRule.onNodeWithTag("daily_global_rank_badge").assertIsDisplayed()

        composeRule.onNodeWithTag("daily_challenge_play_button").performScrollTo().performClick()
        assertTrue(startedDaily)

        composeRule.onNodeWithTag("daily_leaderboard_button").performScrollTo().performClick()
        assertTrue(openedLeaderboard)
    }

    @Test
    fun `dailyLeaderboardDialog renders global ranked players`() {
        val spec = DailyChallengeEngine.generateForDate("2026-12-01")
        val dailyState = DailyChallengeUiState(
            spec = spec,
            leaderboard = listOf(
                DailyLeaderboardEntry(
                    userId = "u1",
                    displayName = "قهرمان اول",
                    dateKey = spec.dateKey,
                    targetLetter = spec.targetLetter,
                    score = 50,
                    validCount = 5,
                    elapsedSeconds = 20,
                    rank = 1,
                )
            ),
            globalRank = 1,
            totalParticipants = 1,
        )

        composeRule.setContent {
            EsmFamilTheme(language = AppLanguage.PERSIAN) {
                DailyLeaderboardDialog(
                    dailyState = dailyState,
                    localUserId = "u1",
                    isSignedIn = true,
                    onRefresh = {},
                    onSignInAndSync = {},
                    onDismiss = {},
                )
            }
        }

        composeRule.onNodeWithTag("daily_leaderboard_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("daily_leaderboard_refresh_button").assertIsDisplayed()
    }

    @Test
    fun `gamePlayScreen hides hint lightbulb outside AI mode and transitions green hint to red cheat after 5s`() {
        val lanRound = ActiveRoundState(
            roundNumber = 1,
            totalRounds = 1,
            targetLetter = "م",
            totalDurationSeconds = 120,
            remainingSeconds = 100,
            answers = Category.entries.associateWith { "" },
            gameMode = GameMode.LOCAL_NETWORK,
            activeCategories = listOf(Category.BOY_NAME),
        )
        var currentRound by mutableStateOf(lanRound)
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            EsmFamilTheme(language = AppLanguage.PERSIAN) {
                GamePlayScreen(
                    roundState = currentRound,
                    soundEnabled = false,
                    onToggleSound = {},
                    onAnswerChange = { _, _ -> },
                    onSubmitRound = {},
                    onExitGame = {},
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.onNodeWithTag("hint_btn_${Category.BOY_NAME.id}").assertDoesNotExist()

        currentRound = lanRound.copy(gameMode = GameMode.AI)
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.onNodeWithTag("hint_btn_${Category.BOY_NAME.id}").assertExists().performClick()
        composeRule.mainClock.advanceTimeBy(250L)
        composeRule.onNodeWithTag("hint_clue_${Category.BOY_NAME.id}").assertExists()

        // After 5 seconds the hint fades out and transforms into red "تقلب"
        composeRule.mainClock.advanceTimeBy(5_500L)
        composeRule.onNodeWithTag("hint_clue_${Category.BOY_NAME.id}").assertDoesNotExist()
        composeRule.onNodeWithTag("hint_btn_${Category.BOY_NAME.id}").performClick()
        composeRule.mainClock.advanceTimeBy(250L)
        composeRule.onNodeWithTag("hint_clue_${Category.BOY_NAME.id}").assertExists()
    }
}
