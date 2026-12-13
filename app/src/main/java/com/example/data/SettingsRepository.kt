package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AchievementDefinition
import com.example.model.AchievementTrackerState
import com.example.model.AchievementsCatalog
import com.example.model.ActiveRoundState
import com.example.model.AiModelPreset
import com.example.model.AiProvider
import com.example.model.AiResponseStyle
import com.example.model.AiSpeechTone
import com.example.model.AiThinkingPreset
import com.example.model.AiTtsGender
import com.example.model.AiTtsLanguage
import com.example.model.AnimationLevel
import com.example.model.AppCardStyle
import com.example.model.AppColorPalette
import com.example.model.AppCornerStyle
import com.example.model.AppFontPreset
import com.example.model.AppLanguage
import com.example.model.AppSpeedPreset
import com.example.model.AppStats
import com.example.model.BackgroundAtmosphere
import com.example.model.BotDifficulty
import com.example.model.CachedCategoryDescriptor
import com.example.model.Category
import com.example.model.CategoryEvaluation
import com.example.model.DailyChallengeSubmission
import com.example.model.DailyLeaderboardEntry
import com.example.model.DailyPromoTier
import com.example.model.EconomyAndEnergyEngine
import com.example.model.EnergyPurchaseResult
import com.example.model.EnergyPurchaseStatus
import com.example.model.EnergyState
import com.example.model.FontScalePreset
import com.example.model.GameCharacterHero
import com.example.model.GameMode
import com.example.model.GameSettings
import com.example.model.GameVariant
import com.example.model.GraphicsQuality
import com.example.model.HeartPurchaseResult
import com.example.model.HeartPurchaseStatus
import com.example.model.HonorBadge
import com.example.model.LetterPickMode
import com.example.model.LevelProgression
import com.example.model.LocalCacheStatus
import com.example.model.MatchCoinBreakdown
import com.example.model.MatchOutcome
import com.example.model.MatchProgressionDelta
import com.example.model.MusicTrack
import com.example.model.OpenAiModelPreset
import com.example.model.PERSIAN_ALPHABET
import com.example.model.PersianCalendarHelper
import com.example.model.PlayerAnalyticsState
import com.example.model.PlayerAvatar
import com.example.model.PlayerGender
import com.example.model.PromoCodeCatalog
import com.example.model.PromoCodeRedeemResult
import com.example.model.PromoCodeRedeemStatus
import com.example.model.REFEREE_AUTO
import com.example.model.RoundResult
import com.example.model.SoundEffectPack
import com.example.model.ThemeMode
import com.example.ui.localization.title
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "esm_famil_prefs")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val SELECTED_LETTERS = stringSetPreferencesKey("selected_letters")
        val TIMER_SECONDS = intPreferencesKey("timer_seconds")
        val ROUNDS_COUNT = intPreferencesKey("rounds_count")
        val BOT_DIFFICULTY = stringPreferencesKey("bot_difficulty")
        val LETTER_PICK_MODE = stringPreferencesKey("letter_pick_mode")
        val MANUAL_LETTER = stringPreferencesKey("manual_letter")
        val MANUAL_SECONDARY_LETTER = stringPreferencesKey("manual_secondary_letter")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val MUSIC_TRACK = stringPreferencesKey("music_track")
        val SOUND_EFFECT_PACK = stringPreferencesKey("sound_effect_pack")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val GAME_VARIANT = stringPreferencesKey("game_variant")
        val SOLO_REFEREE_CHOICE = stringPreferencesKey("solo_referee_choice")
        val FONT_PRESET = stringPreferencesKey("font_preset")
        val CUSTOM_FONT_PATH = stringPreferencesKey("custom_font_path")
        val CUSTOM_FONT_NAME = stringPreferencesKey("custom_font_name")
        val FONT_SCALE_PRESET = stringPreferencesKey("font_scale_preset")
        val COLOR_PALETTE = stringPreferencesKey("color_palette")
        val CORNER_STYLE = stringPreferencesKey("corner_style")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val REDUCE_ANIMATIONS = booleanPreferencesKey("reduce_animations")
        val CONFIRM_BEFORE_STOP = booleanPreferencesKey("confirm_before_stop")
        val AI_ENABLED = booleanPreferencesKey("ai_enabled")
        val AI_PROVIDER = stringPreferencesKey("ai_provider")
        val AI_MODEL_PRESET = stringPreferencesKey("ai_model_preset")
        val OPENAI_MODEL_PRESET = stringPreferencesKey("openai_model_preset")
        val AI_THINKING_PRESET = stringPreferencesKey("ai_thinking_preset")
        val AI_RESPONSE_STYLE = stringPreferencesKey("ai_response_style")
        val AI_SPEECH_TONE = stringPreferencesKey("ai_speech_tone")
        val AI_CREATIVITY = floatPreferencesKey("ai_creativity")
        val AI_AUTO_READ_ALOUD = booleanPreferencesKey("ai_auto_read_aloud")
        val AI_TTS_LANGUAGE = stringPreferencesKey("ai_tts_language")
        val AI_TTS_GENDER = stringPreferencesKey("ai_tts_gender")
        val AI_TTS_SPEED = floatPreferencesKey("ai_tts_speed")
        val AI_TTS_PAUSE_BETWEEN_LINES = booleanPreferencesKey("ai_tts_pause_between_lines")
        val AI_BOT_SMARTNESS_LEVEL = intPreferencesKey("ai_bot_smartness_level")
        val AI_BOT_SPEED_LEVEL = intPreferencesKey("ai_bot_speed_level")
        val CUSTOM_PRIMARY_COLOR_HEX = longPreferencesKey("custom_primary_color_hex")
        val CUSTOM_SECONDARY_COLOR_HEX = longPreferencesKey("custom_secondary_color_hex")
        val ANIMATION_LEVEL = stringPreferencesKey("animation_level")
        val GRAPHICS_QUALITY = stringPreferencesKey("graphics_quality")
        val APP_SPEED_PRESET = stringPreferencesKey("app_speed_preset")
        val BATTERY_SAVER_ENABLED = booleanPreferencesKey("battery_saver_enabled")

        val PLAYER_NAME = stringPreferencesKey("player_name")
        val PLAYER_AVATAR = stringPreferencesKey("player_avatar")
        val SELECTED_GAME_CHARACTER_ID = stringPreferencesKey("selected_game_character_id")
        val CUSTOM_PHOTO_BASE64 = stringPreferencesKey("custom_photo_base64")
        val GOOGLE_UID = stringPreferencesKey("google_uid")
        val GOOGLE_EMAIL = stringPreferencesKey("google_email")
        val GOOGLE_PHOTO_URL = stringPreferencesKey("google_photo_url")
        val LOCAL_ACCOUNTS_JSON = stringPreferencesKey("local_accounts_json")
        val ACTIVE_LOCAL_USERNAME = stringPreferencesKey("active_local_username")
        val PLAYER_GENDER = stringPreferencesKey("player_gender")
        val BIRTH_DATE_JALALI = stringPreferencesKey("birth_date_jalali")
        val PLAYER_AGE_YEARS = intPreferencesKey("player_age_years")
        val TOTAL_GAMES = intPreferencesKey("total_games")
        val TOTAL_WINS = intPreferencesKey("total_wins")
        val TOTAL_DRAWS = intPreferencesKey("total_draws")
        val TOTAL_LOSSES = intPreferencesKey("total_losses")
        val TOTAL_CAREER_SCORE = intPreferencesKey("total_career_score")
        val HIGH_SCORE = intPreferencesKey("high_score")
        val CURRENT_WIN_STREAK = intPreferencesKey("current_win_streak")
        val BEST_WIN_STREAK = intPreferencesKey("best_win_streak")
        val HARD_WINS = intPreferencesKey("hard_wins")
        val PERFECT_ROUNDS = intPreferencesKey("perfect_rounds")
        val ANALYTICS_DATA = stringPreferencesKey("analytics_data")

        val ACH_LETTER_WINS = stringPreferencesKey("ach_letter_wins")
        val ACH_CATEGORY_PERFECTS = stringPreferencesKey("ach_category_perfects")
        val ACH_ALL_CATEGORIES_ROUNDS = intPreferencesKey("ach_all_categories_rounds")
        val ACH_VERIFIED_WORDS = intPreferencesKey("ach_verified_words")
        val ACH_UNIQUE_TENS = intPreferencesKey("ach_unique_tens")
        val ACH_FAST_STOP_30 = intPreferencesKey("ach_fast_stop_30")
        val ACH_FAST_STOP_60 = intPreferencesKey("ach_fast_stop_60")
        val ACH_CLOSE_WINS = intPreferencesKey("ach_close_wins")
        val ACH_BLOWOUT_WINS = intPreferencesKey("ach_blowout_wins")
        val ACH_CLEAN_SWEEPS = intPreferencesKey("ach_clean_sweeps")
        val ACH_NO_MISTAKE_ROUNDS = intPreferencesKey("ach_no_mistake_rounds")
        val ACH_EASY_WINS = intPreferencesKey("ach_easy_wins")
        val ACH_MEDIUM_WINS = intPreferencesKey("ach_medium_wins")
        val ACH_HARD_WINS = intPreferencesKey("ach_hard_wins")
        val ACH_LOCAL_GAMES = intPreferencesKey("ach_local_games")
        val ACH_LOCAL_WINS = intPreferencesKey("ach_local_wins")
        val ACH_BEST_ROUND = intPreferencesKey("ach_best_round")
        val ACH_BEST_MATCH = intPreferencesKey("ach_best_match")

        // Local-first DataStore cache & offline queue keys
        val CACHED_CATEGORIES_JSON = stringPreferencesKey("cached_categories_json")
        val CATEGORIES_CACHE_VERSION = intPreferencesKey("categories_cache_version")
        val CATEGORIES_UPDATED_AT_MS = longPreferencesKey("categories_updated_at_ms")
        val PROGRESS_PENDING_SYNC = booleanPreferencesKey("progress_pending_sync")
        val LAST_CLOUD_SYNC_AT_MS = longPreferencesKey("last_cloud_sync_at_ms")
        val CACHED_ACTIVE_ROUND_JSON = stringPreferencesKey("cached_active_round_json")
        val DAILY_COMPLETIONS_JSON = stringPreferencesKey("daily_completions_json")
        val CACHED_DAILY_LEADERBOARD_JSON = stringPreferencesKey("cached_daily_leaderboard_json")
        val CACHED_DAILY_DATE_KEY = stringPreferencesKey("cached_daily_date_key")

        // Coins & Daily Coffee Energy
        val PLAYER_COINS = intPreferencesKey("player_coins")
        val PLAYER_HEARTS = intPreferencesKey("player_hearts")
        val LEVEL_POINTS = intPreferencesKey("level_points")
        val REDEEMED_PROMO_CODES = stringSetPreferencesKey("redeemed_promo_codes")
        val ENERGY_REMAINING = intPreferencesKey("energy_remaining")
        val ENERGY_DATE_KEY = stringPreferencesKey("energy_date_key")
        val ENERGY_NEXT_RECOVERY_MS = longPreferencesKey("energy_next_recovery_ms")
        val ENERGY_DRINK_BOOST_ACTIVE = booleanPreferencesKey("energy_drink_boost_active")
        val REWARDED_ACHIEVEMENT_IDS = stringSetPreferencesKey("rewarded_achievement_ids")
        val REWARDED_BADGE_IDS = stringSetPreferencesKey("rewarded_badge_ids")
        val ENABLE_3D_SURFACES = booleanPreferencesKey("enable_3d_surfaces")
        val BACKGROUND_ATMOSPHERE = stringPreferencesKey("background_atmosphere")
        val CARD_STYLE = stringPreferencesKey("card_style")
        val PLAY_PASSIVE_MODE = booleanPreferencesKey("play_passive_mode")
        val DAILY_PROMO_CLAIMED_DATE = stringPreferencesKey("daily_promo_claimed_date")
        val DAILY_PROMO_CLAIMED_IDS = stringSetPreferencesKey("daily_promo_claimed_ids")
    }

    val settingsFlow: Flow<GameSettings> = context.dataStore.data.map { prefs ->
        val rawLetters = prefs[Keys.SELECTED_LETTERS]
        val validLetters = if (rawLetters.isNullOrEmpty()) {
            PERSIAN_ALPHABET.toSet()
        } else {
            rawLetters.filter { it in PERSIAN_ALPHABET }.toSet().ifEmpty { PERSIAN_ALPHABET.toSet() }
        }

        GameSettings(
            selectedLetters = validLetters,
            timerSeconds = prefs[Keys.TIMER_SECONDS] ?: 120,
            roundsCount = (prefs[Keys.ROUNDS_COUNT] ?: 3).coerceIn(1, 5),
            botDifficulty = prefs[Keys.BOT_DIFFICULTY]?.let { name ->
                BotDifficulty.entries.find { it.name == name }
            } ?: BotDifficulty.MEDIUM,
            letterPickMode = prefs[Keys.LETTER_PICK_MODE]?.let { name ->
                LetterPickMode.entries.find { it.name == name }
            } ?: LetterPickMode.RANDOM_FROM_SELECTED,
            manualLetter = prefs[Keys.MANUAL_LETTER]?.takeIf { it in PERSIAN_ALPHABET } ?: "م",
            manualSecondaryLetter = prefs[Keys.MANUAL_SECONDARY_LETTER]?.takeIf { it in PERSIAN_ALPHABET } ?: "ب",
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            musicTrack = prefs[Keys.MUSIC_TRACK]?.let { id ->
                MusicTrack.entries.find { it.id == id || it.name == id }
            } ?: MusicTrack.CALM_EVENING,
            soundEffectPack = prefs[Keys.SOUND_EFFECT_PACK]?.let { id ->
                SoundEffectPack.entries.find { it.id == id || it.name == id }
            } ?: SoundEffectPack.CLASSIC_CHIME,
            themeMode = prefs[Keys.THEME_MODE]?.let { name ->
                ThemeMode.entries.find { it.name == name }
            } ?: ThemeMode.SYSTEM,
            language = prefs[Keys.APP_LANGUAGE]?.let { code ->
                AppLanguage.entries.find { it.code == code || it.name == code }
            } ?: AppLanguage.PERSIAN,
            gameVariant = prefs[Keys.GAME_VARIANT]?.let { id ->
                GameVariant.entries.find { it.id == id || it.name == id }
            } ?: GameVariant.CLASSIC,
            soloRefereeChoice = prefs[Keys.SOLO_REFEREE_CHOICE]?.takeIf { it.isNotBlank() } ?: com.example.model.REFEREE_AUTO,
            fontPreset = prefs[Keys.FONT_PRESET]?.let { id ->
                AppFontPreset.entries.find { it.id == id || it.name == id }
            } ?: AppFontPreset.VAZIRMATN,
            customFontPath = prefs[Keys.CUSTOM_FONT_PATH] ?: "",
            customFontName = prefs[Keys.CUSTOM_FONT_NAME] ?: "",
            fontScalePreset = prefs[Keys.FONT_SCALE_PRESET]?.let { id ->
                FontScalePreset.entries.find { it.id == id || it.name == id }
            } ?: FontScalePreset.NORMAL,
            colorPalette = prefs[Keys.COLOR_PALETTE]?.let { id ->
                AppColorPalette.entries.find { it.id == id || it.name == id }
            } ?: AppColorPalette.ROYAL_PERSIAN,
            cornerStyle = prefs[Keys.CORNER_STYLE]?.let { id ->
                AppCornerStyle.entries.find { it.id == id || it.name == id }
            } ?: AppCornerStyle.CLASSIC,
            musicVolume = (prefs[Keys.MUSIC_VOLUME] ?: 0.35f).coerceIn(0f, 1f),
            sfxVolume = (prefs[Keys.SFX_VOLUME] ?: 0.85f).coerceIn(0f, 1f),
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
            reduceAnimations = prefs[Keys.REDUCE_ANIMATIONS] ?: false,
            confirmBeforeStop = prefs[Keys.CONFIRM_BEFORE_STOP] ?: false,
            aiEnabled = prefs[Keys.AI_ENABLED] ?: true,
            aiProvider = AiProvider.fromId(prefs[Keys.AI_PROVIDER]),
            aiModelPreset = AiModelPreset.fromId(prefs[Keys.AI_MODEL_PRESET]),
            openAiModelPreset = OpenAiModelPreset.fromId(prefs[Keys.OPENAI_MODEL_PRESET]),
            aiThinkingPreset = AiThinkingPreset.fromId(prefs[Keys.AI_THINKING_PRESET]),
            aiResponseStyle = AiResponseStyle.fromId(prefs[Keys.AI_RESPONSE_STYLE]),
            aiSpeechTone = AiSpeechTone.fromId(prefs[Keys.AI_SPEECH_TONE]),
            aiCreativity = (prefs[Keys.AI_CREATIVITY] ?: 0.7f).coerceIn(0.2f, 1.2f),
            aiAutoReadAloud = prefs[Keys.AI_AUTO_READ_ALOUD] ?: false,
            aiTtsLanguage = AiTtsLanguage.fromId(prefs[Keys.AI_TTS_LANGUAGE]),
            aiTtsGender = AiTtsGender.fromId(prefs[Keys.AI_TTS_GENDER]),
            aiTtsSpeed = (prefs[Keys.AI_TTS_SPEED] ?: 1.0f).coerceIn(0.6f, 1.75f),
            aiTtsPauseBetweenLines = prefs[Keys.AI_TTS_PAUSE_BETWEEN_LINES] ?: true,
            aiBotSmartnessLevel = (prefs[Keys.AI_BOT_SMARTNESS_LEVEL] ?: 7).coerceIn(1, 10),
            aiBotSpeedLevel = (prefs[Keys.AI_BOT_SPEED_LEVEL] ?: 6).coerceIn(1, 10),
            customPrimaryColorHex = prefs[Keys.CUSTOM_PRIMARY_COLOR_HEX] ?: 0xFF0E7490L,
            customSecondaryColorHex = prefs[Keys.CUSTOM_SECONDARY_COLOR_HEX] ?: 0xFFD97706L,
            animationLevel = AnimationLevel.fromId(prefs[Keys.ANIMATION_LEVEL]),
            graphicsQuality = GraphicsQuality.fromId(prefs[Keys.GRAPHICS_QUALITY]),
            appSpeedPreset = AppSpeedPreset.fromId(prefs[Keys.APP_SPEED_PRESET]),
            batterySaverEnabled = prefs[Keys.BATTERY_SAVER_ENABLED] ?: false,
            enable3dSurfaces = prefs[Keys.ENABLE_3D_SURFACES] ?: true,
            backgroundAtmosphere = BackgroundAtmosphere.fromId(prefs[Keys.BACKGROUND_ATMOSPHERE]),
            cardStyle = AppCardStyle.fromId(prefs[Keys.CARD_STYLE]),
            playPassiveMode = prefs[Keys.PLAY_PASSIVE_MODE] ?: true,
        )
    }

    val statsFlow: Flow<AppStats> = context.dataStore.data.map { prefs ->
        readStatsFromPrefs(prefs)
    }

    val localAccountsFlow: Flow<List<LocalAccountRecord>> = context.dataStore.data.map { prefs ->
        LocalAccountAuthManager.decodeAccounts(prefs[Keys.LOCAL_ACCOUNTS_JSON])
    }

    val activeLocalUsernameFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_LOCAL_USERNAME].orEmpty()
    }

    val energyStateFlow: Flow<EnergyState> = context.dataStore.data.map { prefs ->
        val nowMs = System.currentTimeMillis()
        val rawState = EnergyState(
            currentEnergy = prefs[Keys.ENERGY_REMAINING] ?: EconomyAndEnergyEngine.MAX_DAILY_ENERGY,
            maxEnergy = EconomyAndEnergyEngine.MAX_DAILY_ENERGY,
            lastResetDateKey = prefs[Keys.ENERGY_DATE_KEY].orEmpty(),
            nextRecoveryAtMs = prefs[Keys.ENERGY_NEXT_RECOVERY_MS] ?: 0L,
            energyDrinkBoostActive = prefs[Keys.ENERGY_DRINK_BOOST_ACTIVE] ?: false,
        )
        EconomyAndEnergyEngine.normalizeEnergyForDate(
            state = rawState,
            todayDateKey = EconomyAndEnergyEngine.localTodayDateKey(nowMs),
            nowMs = nowMs,
        )
    }

    val dailyPromoClaimedIdsFlow: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        val todayKey = EconomyAndEnergyEngine.localTodayDateKey()
        if (prefs[Keys.DAILY_PROMO_CLAIMED_DATE] == todayKey) {
            prefs[Keys.DAILY_PROMO_CLAIMED_IDS] ?: emptySet()
        } else {
            emptySet()
        }
    }

    val redeemedPromoCodesFlow: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.REDEEMED_PROMO_CODES] ?: emptySet()
    }

    val analyticsFlow: Flow<PlayerAnalyticsState> = context.dataStore.data.map { prefs ->
        PlayerAnalyticsState.decode(prefs[Keys.ANALYTICS_DATA])
    }

    val achievementTrackerFlow: Flow<AchievementTrackerState> = context.dataStore.data.map { prefs ->
        readTrackerFromPrefs(prefs)
    }

    val cachedCategoriesFlow: Flow<List<CachedCategoryDescriptor>> = context.dataStore.data.map { prefs ->
        decodeCachedCategories(prefs[Keys.CACHED_CATEGORIES_JSON])
    }

    val dailyCompletionsFlow: Flow<Map<String, DailyChallengeSubmission>> = context.dataStore.data.map { prefs ->
        decodeDailyCompletions(prefs[Keys.DAILY_COMPLETIONS_JSON])
    }

    val cachedDailyLeaderboardFlow: Flow<Pair<String, List<DailyLeaderboardEntry>>> = context.dataStore.data.map { prefs ->
        val dateKey = prefs[Keys.CACHED_DAILY_DATE_KEY].orEmpty()
        val entries = decodeLeaderboardEntries(prefs[Keys.CACHED_DAILY_LEADERBOARD_JSON])
        dateKey to entries
    }

    val localCacheStatusFlow: Flow<LocalCacheStatus> = context.dataStore.data.map { prefs ->
        val cachedCats = decodeCachedCategories(prefs[Keys.CACHED_CATEGORIES_JSON])
        val dailyMap = decodeDailyCompletions(prefs[Keys.DAILY_COMPLETIONS_JSON])
        LocalCacheStatus(
            categoriesCachedCount = cachedCats.size,
            categoriesCacheVersion = prefs[Keys.CATEGORIES_CACHE_VERSION] ?: CURRENT_CATEGORIES_CACHE_VERSION,
            lastCategoriesCachedAtMs = prefs[Keys.CATEGORIES_UPDATED_AT_MS] ?: 0L,
            hasPendingProgressSync = prefs[Keys.PROGRESS_PENDING_SYNC] ?: false,
            pendingDailySyncCount = dailyMap.values.count { !it.syncedToCloud },
            lastCloudSyncAtMs = prefs[Keys.LAST_CLOUD_SYNC_AT_MS] ?: 0L,
            hasCachedDraftRound = !prefs[Keys.CACHED_ACTIVE_ROUND_JSON].isNullOrBlank(),
        )
    }

    private fun readTrackerFromPrefs(prefs: Preferences): AchievementTrackerState {
        return AchievementTrackerState(
            letterWins = AchievementTrackerState.decodeIntMap(prefs[Keys.ACH_LETTER_WINS]),
            categoryPerfectCounts = AchievementTrackerState.decodeIntMap(prefs[Keys.ACH_CATEGORY_PERFECTS]),
            allCategoriesRounds = prefs[Keys.ACH_ALL_CATEGORIES_ROUNDS] ?: 0,
            verifiedWordBankWords = prefs[Keys.ACH_VERIFIED_WORDS] ?: 0,
            uniqueTenPointAnswers = prefs[Keys.ACH_UNIQUE_TENS] ?: 0,
            fastStopWins30s = prefs[Keys.ACH_FAST_STOP_30] ?: 0,
            fastStopWins60s = prefs[Keys.ACH_FAST_STOP_60] ?: 0,
            closeWins = prefs[Keys.ACH_CLOSE_WINS] ?: 0,
            blowoutWins = prefs[Keys.ACH_BLOWOUT_WINS] ?: 0,
            cleanSweepMatches = prefs[Keys.ACH_CLEAN_SWEEPS] ?: 0,
            noMistakeRounds = prefs[Keys.ACH_NO_MISTAKE_ROUNDS] ?: 0,
            easyAiWins = prefs[Keys.ACH_EASY_WINS] ?: 0,
            mediumAiWins = prefs[Keys.ACH_MEDIUM_WINS] ?: 0,
            hardAiWins = prefs[Keys.ACH_HARD_WINS] ?: 0,
            localGamesPlayed = prefs[Keys.ACH_LOCAL_GAMES] ?: 0,
            localWins = prefs[Keys.ACH_LOCAL_WINS] ?: 0,
            bestRoundScore = prefs[Keys.ACH_BEST_ROUND] ?: 0,
            bestMatchScore = prefs[Keys.ACH_BEST_MATCH] ?: 0,
        )
    }

    private fun readStatsFromPrefs(prefs: Preferences): AppStats {
        return AppStats(
            playerName = prefs[Keys.PLAYER_NAME]?.takeIf { it.isNotBlank() } ?: "بازیکن",
            avatar = prefs[Keys.PLAYER_AVATAR]?.let { id ->
                PlayerAvatar.entries.find { it.name == id }
            } ?: PlayerAvatar.PEN_MASTER,
            selectedGameCharacterId = prefs[Keys.SELECTED_GAME_CHARACTER_ID] ?: "",
            customPhotoBase64 = prefs[Keys.CUSTOM_PHOTO_BASE64] ?: "",
            googleUid = prefs[Keys.GOOGLE_UID] ?: "",
            googleEmail = prefs[Keys.GOOGLE_EMAIL] ?: "",
            googlePhotoUrl = prefs[Keys.GOOGLE_PHOTO_URL] ?: "",
            gender = PlayerGender.fromId(prefs[Keys.PLAYER_GENDER]),
            birthDateJalali = prefs[Keys.BIRTH_DATE_JALALI].orEmpty(),
            ageYears = prefs[Keys.PLAYER_AGE_YEARS]?.takeIf { it in 1..120 },
            totalGamesPlayed = prefs[Keys.TOTAL_GAMES] ?: 0,
            totalWins = prefs[Keys.TOTAL_WINS] ?: 0,
            totalDraws = prefs[Keys.TOTAL_DRAWS] ?: 0,
            totalLosses = prefs[Keys.TOTAL_LOSSES] ?: 0,
            totalCareerScore = prefs[Keys.TOTAL_CAREER_SCORE] ?: 0,
            highScore = prefs[Keys.HIGH_SCORE] ?: 0,
            currentWinStreak = prefs[Keys.CURRENT_WIN_STREAK] ?: 0,
            bestWinStreak = prefs[Keys.BEST_WIN_STREAK] ?: 0,
            hardWins = prefs[Keys.HARD_WINS] ?: 0,
            perfectRounds = prefs[Keys.PERFECT_ROUNDS] ?: 0,
            coins = prefs[Keys.PLAYER_COINS] ?: 0,
            hearts = (prefs[Keys.PLAYER_HEARTS] ?: EconomyAndEnergyEngine.DEFAULT_HEARTS).coerceAtLeast(0),
            levelPoints = (prefs[Keys.LEVEL_POINTS] ?: 0).coerceAtLeast(0),
        )
    }

    suspend fun updateSettings(transform: (GameSettings) -> GameSettings) {
        context.dataStore.edit { prefs ->
            val currentLetters = prefs[Keys.SELECTED_LETTERS]
                ?.filter { it in PERSIAN_ALPHABET }
                ?.toSet()
                ?.ifEmpty { PERSIAN_ALPHABET.toSet() }
                ?: PERSIAN_ALPHABET.toSet()

            val current = GameSettings(
                selectedLetters = currentLetters,
                timerSeconds = prefs[Keys.TIMER_SECONDS] ?: 120,
                roundsCount = (prefs[Keys.ROUNDS_COUNT] ?: 3).coerceIn(1, 5),
                botDifficulty = prefs[Keys.BOT_DIFFICULTY]?.let { name ->
                    BotDifficulty.entries.find { it.name == name }
                } ?: BotDifficulty.MEDIUM,
                letterPickMode = prefs[Keys.LETTER_PICK_MODE]?.let { name ->
                    LetterPickMode.entries.find { it.name == name }
                } ?: LetterPickMode.RANDOM_FROM_SELECTED,
                manualLetter = prefs[Keys.MANUAL_LETTER]?.takeIf { it in PERSIAN_ALPHABET } ?: "م",
                manualSecondaryLetter = prefs[Keys.MANUAL_SECONDARY_LETTER]?.takeIf { it in PERSIAN_ALPHABET } ?: "ب",
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
                musicTrack = prefs[Keys.MUSIC_TRACK]?.let { id ->
                    MusicTrack.entries.find { it.id == id || it.name == id }
                } ?: MusicTrack.CALM_EVENING,
                soundEffectPack = prefs[Keys.SOUND_EFFECT_PACK]?.let { id ->
                    SoundEffectPack.entries.find { it.id == id || it.name == id }
                } ?: SoundEffectPack.CLASSIC_CHIME,
                themeMode = prefs[Keys.THEME_MODE]?.let { name ->
                    ThemeMode.entries.find { it.name == name }
                } ?: ThemeMode.SYSTEM,
                language = prefs[Keys.APP_LANGUAGE]?.let { code ->
                    AppLanguage.entries.find { it.code == code || it.name == code }
                } ?: AppLanguage.PERSIAN,
                gameVariant = prefs[Keys.GAME_VARIANT]?.let { id ->
                    GameVariant.entries.find { it.id == id || it.name == id }
                } ?: GameVariant.CLASSIC,
                soloRefereeChoice = prefs[Keys.SOLO_REFEREE_CHOICE]?.takeIf { it.isNotBlank() } ?: com.example.model.REFEREE_AUTO,
                fontPreset = prefs[Keys.FONT_PRESET]?.let { id ->
                    AppFontPreset.entries.find { it.id == id || it.name == id }
                } ?: AppFontPreset.VAZIRMATN,
                customFontPath = prefs[Keys.CUSTOM_FONT_PATH] ?: "",
                customFontName = prefs[Keys.CUSTOM_FONT_NAME] ?: "",
                fontScalePreset = prefs[Keys.FONT_SCALE_PRESET]?.let { id ->
                    FontScalePreset.entries.find { it.id == id || it.name == id }
                } ?: FontScalePreset.NORMAL,
                colorPalette = prefs[Keys.COLOR_PALETTE]?.let { id ->
                    AppColorPalette.entries.find { it.id == id || it.name == id }
                } ?: AppColorPalette.ROYAL_PERSIAN,
                cornerStyle = prefs[Keys.CORNER_STYLE]?.let { id ->
                    AppCornerStyle.entries.find { it.id == id || it.name == id }
                } ?: AppCornerStyle.CLASSIC,
                musicVolume = (prefs[Keys.MUSIC_VOLUME] ?: 0.35f).coerceIn(0f, 1f),
                sfxVolume = (prefs[Keys.SFX_VOLUME] ?: 0.85f).coerceIn(0f, 1f),
                hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
                keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
                reduceAnimations = prefs[Keys.REDUCE_ANIMATIONS] ?: false,
                confirmBeforeStop = prefs[Keys.CONFIRM_BEFORE_STOP] ?: false,
                aiEnabled = prefs[Keys.AI_ENABLED] ?: true,
                aiProvider = AiProvider.fromId(prefs[Keys.AI_PROVIDER]),
                aiModelPreset = AiModelPreset.fromId(prefs[Keys.AI_MODEL_PRESET]),
                openAiModelPreset = OpenAiModelPreset.fromId(prefs[Keys.OPENAI_MODEL_PRESET]),
                aiThinkingPreset = AiThinkingPreset.fromId(prefs[Keys.AI_THINKING_PRESET]),
                aiResponseStyle = AiResponseStyle.fromId(prefs[Keys.AI_RESPONSE_STYLE]),
                aiSpeechTone = AiSpeechTone.fromId(prefs[Keys.AI_SPEECH_TONE]),
                aiCreativity = (prefs[Keys.AI_CREATIVITY] ?: 0.7f).coerceIn(0.2f, 1.2f),
                aiAutoReadAloud = prefs[Keys.AI_AUTO_READ_ALOUD] ?: false,
                aiTtsLanguage = AiTtsLanguage.fromId(prefs[Keys.AI_TTS_LANGUAGE]),
                aiTtsGender = AiTtsGender.fromId(prefs[Keys.AI_TTS_GENDER]),
                aiTtsSpeed = (prefs[Keys.AI_TTS_SPEED] ?: 1.0f).coerceIn(0.6f, 1.75f),
                aiTtsPauseBetweenLines = prefs[Keys.AI_TTS_PAUSE_BETWEEN_LINES] ?: true,
                aiBotSmartnessLevel = (prefs[Keys.AI_BOT_SMARTNESS_LEVEL] ?: 7).coerceIn(1, 10),
                aiBotSpeedLevel = (prefs[Keys.AI_BOT_SPEED_LEVEL] ?: 6).coerceIn(1, 10),
                customPrimaryColorHex = prefs[Keys.CUSTOM_PRIMARY_COLOR_HEX] ?: 0xFF0E7490L,
                customSecondaryColorHex = prefs[Keys.CUSTOM_SECONDARY_COLOR_HEX] ?: 0xFFD97706L,
                animationLevel = AnimationLevel.fromId(prefs[Keys.ANIMATION_LEVEL]),
                graphicsQuality = GraphicsQuality.fromId(prefs[Keys.GRAPHICS_QUALITY]),
                appSpeedPreset = AppSpeedPreset.fromId(prefs[Keys.APP_SPEED_PRESET]),
                batterySaverEnabled = prefs[Keys.BATTERY_SAVER_ENABLED] ?: false,
                enable3dSurfaces = prefs[Keys.ENABLE_3D_SURFACES] ?: true,
                backgroundAtmosphere = BackgroundAtmosphere.fromId(prefs[Keys.BACKGROUND_ATMOSPHERE]),
                cardStyle = AppCardStyle.fromId(prefs[Keys.CARD_STYLE]),
                playPassiveMode = prefs[Keys.PLAY_PASSIVE_MODE] ?: true,
            )

            val updated = transform(current)
            val effectiveReduce = updated.reduceAnimations || updated.batterySaverEnabled || updated.animationLevel != AnimationLevel.FULL
            prefs[Keys.SELECTED_LETTERS] = updated.selectedLetters.ifEmpty { PERSIAN_ALPHABET.toSet() }
            prefs[Keys.TIMER_SECONDS] = updated.timerSeconds
            prefs[Keys.ROUNDS_COUNT] = updated.roundsCount.coerceIn(1, 5)
            prefs[Keys.BOT_DIFFICULTY] = updated.botDifficulty.name
            prefs[Keys.LETTER_PICK_MODE] = updated.letterPickMode.name
            prefs[Keys.MANUAL_LETTER] = updated.manualLetter
            prefs[Keys.MANUAL_SECONDARY_LETTER] = updated.manualSecondaryLetter
            prefs[Keys.SOUND_ENABLED] = updated.soundEnabled
            prefs[Keys.MUSIC_ENABLED] = updated.musicEnabled
            prefs[Keys.MUSIC_TRACK] = updated.musicTrack.id
            prefs[Keys.SOUND_EFFECT_PACK] = updated.soundEffectPack.id
            prefs[Keys.THEME_MODE] = updated.themeMode.name
            prefs[Keys.APP_LANGUAGE] = updated.language.code
            prefs[Keys.GAME_VARIANT] = updated.gameVariant.id
            prefs[Keys.SOLO_REFEREE_CHOICE] = updated.soloRefereeChoice
            prefs[Keys.FONT_PRESET] = updated.fontPreset.id
            prefs[Keys.CUSTOM_FONT_PATH] = updated.customFontPath
            prefs[Keys.CUSTOM_FONT_NAME] = updated.customFontName
            prefs[Keys.FONT_SCALE_PRESET] = updated.fontScalePreset.id
            prefs[Keys.COLOR_PALETTE] = updated.colorPalette.id
            prefs[Keys.CORNER_STYLE] = updated.cornerStyle.id
            prefs[Keys.MUSIC_VOLUME] = updated.musicVolume.coerceIn(0f, 1f)
            prefs[Keys.SFX_VOLUME] = updated.sfxVolume.coerceIn(0f, 1f)
            prefs[Keys.HAPTICS_ENABLED] = updated.hapticsEnabled
            prefs[Keys.KEEP_SCREEN_ON] = updated.keepScreenOn
            prefs[Keys.REDUCE_ANIMATIONS] = effectiveReduce
            prefs[Keys.CONFIRM_BEFORE_STOP] = updated.confirmBeforeStop
            prefs[Keys.AI_ENABLED] = updated.aiEnabled
            prefs[Keys.AI_PROVIDER] = updated.aiProvider.id
            prefs[Keys.AI_MODEL_PRESET] = updated.aiModelPreset.id
            prefs[Keys.OPENAI_MODEL_PRESET] = updated.openAiModelPreset.id
            prefs[Keys.AI_THINKING_PRESET] = updated.aiThinkingPreset.id
            prefs[Keys.AI_RESPONSE_STYLE] = updated.aiResponseStyle.id
            prefs[Keys.AI_SPEECH_TONE] = updated.aiSpeechTone.id
            prefs[Keys.AI_CREATIVITY] = updated.aiCreativity.coerceIn(0.2f, 1.2f)
            prefs[Keys.AI_AUTO_READ_ALOUD] = updated.aiAutoReadAloud
            prefs[Keys.AI_TTS_LANGUAGE] = updated.aiTtsLanguage.id
            prefs[Keys.AI_TTS_GENDER] = updated.aiTtsGender.id
            prefs[Keys.AI_TTS_SPEED] = updated.aiTtsSpeed.coerceIn(0.6f, 1.75f)
            prefs[Keys.AI_TTS_PAUSE_BETWEEN_LINES] = updated.aiTtsPauseBetweenLines
            prefs[Keys.AI_BOT_SMARTNESS_LEVEL] = updated.aiBotSmartnessLevel.coerceIn(1, 10)
            prefs[Keys.AI_BOT_SPEED_LEVEL] = updated.aiBotSpeedLevel.coerceIn(1, 10)
            prefs[Keys.CUSTOM_PRIMARY_COLOR_HEX] = updated.customPrimaryColorHex
            prefs[Keys.CUSTOM_SECONDARY_COLOR_HEX] = updated.customSecondaryColorHex
            prefs[Keys.ANIMATION_LEVEL] = updated.animationLevel.id
            prefs[Keys.GRAPHICS_QUALITY] = updated.graphicsQuality.id
            prefs[Keys.APP_SPEED_PRESET] = updated.appSpeedPreset.id
            prefs[Keys.BATTERY_SAVER_ENABLED] = updated.batterySaverEnabled
            prefs[Keys.ENABLE_3D_SURFACES] = updated.enable3dSurfaces
            prefs[Keys.BACKGROUND_ATMOSPHERE] = updated.backgroundAtmosphere.id
            prefs[Keys.CARD_STYLE] = updated.cardStyle.id
            prefs[Keys.PLAY_PASSIVE_MODE] = updated.playPassiveMode
        }
    }

    suspend fun updateProfile(
        playerName: String,
        avatar: PlayerAvatar,
        customPhotoBase64: String? = null,
        clearDisplayPhoto: Boolean = false,
        gender: PlayerGender? = null,
        birthDateJalali: String? = null,
        ageYears: Int? = null,
        selectedGameCharacterId: String? = null,
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PLAYER_NAME] = playerName.trim().ifEmpty { "بازیکن" }
            prefs[Keys.PLAYER_AVATAR] = avatar.name
            if (selectedGameCharacterId != null) {
                prefs[Keys.SELECTED_GAME_CHARACTER_ID] = selectedGameCharacterId
            } else if (!avatar.isGameCharacter) {
                prefs[Keys.SELECTED_GAME_CHARACTER_ID] = ""
            }
            if (clearDisplayPhoto) {
                prefs[Keys.CUSTOM_PHOTO_BASE64] = ""
                prefs[Keys.GOOGLE_PHOTO_URL] = ""
            } else if (customPhotoBase64 != null) {
                prefs[Keys.CUSTOM_PHOTO_BASE64] = customPhotoBase64
            }
            if (gender != null) {
                prefs[Keys.PLAYER_GENDER] = gender.id
            }
            if (birthDateJalali != null) {
                applyBirthAndAgePrefs(prefs, birthDateJalali, ageYears)
            } else if (ageYears != null) {
                prefs[Keys.PLAYER_AGE_YEARS] = ageYears.coerceIn(0, 120)
            }
        }
    }

    suspend fun updateGameCharacterSelection(hero: GameCharacterHero) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PLAYER_AVATAR] = hero.linkedAvatar.name
            prefs[Keys.SELECTED_GAME_CHARACTER_ID] = hero.id
            prefs[Keys.CUSTOM_PHOTO_BASE64] = ""
        }
    }

    suspend fun saveLocalAccountsAndActiveUser(
        accounts: List<LocalAccountRecord>,
        activeUsername: String?,
        applyUsernameToEmptyName: Boolean = false,
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LOCAL_ACCOUNTS_JSON] = LocalAccountAuthManager.encodeAccounts(accounts)
            if (activeUsername != null) {
                prefs[Keys.ACTIVE_LOCAL_USERNAME] = activeUsername
                if (applyUsernameToEmptyName && activeUsername.isNotBlank()) {
                    val currentName = prefs[Keys.PLAYER_NAME]?.trim().orEmpty()
                    if (currentName.isEmpty() || currentName == "بازیکن" || currentName == "Player") {
                        prefs[Keys.PLAYER_NAME] = activeUsername.take(40)
                    }
                }
            }
        }
    }

    suspend fun setActiveLocalUsername(username: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_LOCAL_USERNAME] = username
        }
    }

    suspend fun updateProfileDemographics(
        gender: PlayerGender,
        birthDateJalali: String,
        ageYears: Int?,
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PLAYER_GENDER] = gender.id
            applyBirthAndAgePrefs(prefs, birthDateJalali, ageYears)
        }
    }

    private fun applyBirthAndAgePrefs(
        prefs: MutablePreferences,
        birthDateJalali: String,
        ageYears: Int?,
    ) {
        val parsed = PersianCalendarHelper.parseJalaliDate(birthDateJalali)
        if (parsed != null) {
            prefs[Keys.BIRTH_DATE_JALALI] = parsed.toCanonicalString()
            prefs[Keys.PLAYER_AGE_YEARS] = PersianCalendarHelper.calculateAgeYears(parsed)
        } else {
            prefs[Keys.BIRTH_DATE_JALALI] = ""
            prefs[Keys.PLAYER_AGE_YEARS] = ageYears?.takeIf { it in 1..120 } ?: 0
        }
    }

    suspend fun updateCustomPhoto(customPhotoBase64: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CUSTOM_PHOTO_BASE64] = customPhotoBase64
        }
    }

    suspend fun updateGoogleAccount(
        uid: String,
        displayName: String,
        email: String,
        photoUrl: String,
        gender: PlayerGender = PlayerGender.UNSPECIFIED,
        birthDateJalali: String = "",
        ageYears: Int? = null,
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.GOOGLE_UID] = uid
            if (email.isNotBlank()) {
                prefs[Keys.GOOGLE_EMAIL] = email.trim()
            }
            if (photoUrl.isNotBlank()) {
                prefs[Keys.GOOGLE_PHOTO_URL] = photoUrl.trim()
            }
            val currentName = prefs[Keys.PLAYER_NAME]?.trim().orEmpty()
            val candidateName = displayName.trim().take(40)
            if (candidateName.isNotBlank() && (currentName.isEmpty() || currentName == "بازیکن" || currentName == "Player")) {
                prefs[Keys.PLAYER_NAME] = candidateName
            }
            if (gender != PlayerGender.UNSPECIFIED && PlayerGender.fromId(prefs[Keys.PLAYER_GENDER]) == PlayerGender.UNSPECIFIED) {
                prefs[Keys.PLAYER_GENDER] = gender.id
            }
            if (birthDateJalali.isNotBlank() && prefs[Keys.BIRTH_DATE_JALALI].isNullOrBlank()) {
                applyBirthAndAgePrefs(prefs, birthDateJalali, ageYears)
            } else if (ageYears != null && ageYears in 1..120 && (prefs[Keys.PLAYER_AGE_YEARS] ?: 0) <= 0) {
                prefs[Keys.PLAYER_AGE_YEARS] = ageYears
            }
        }
    }

    suspend fun applyGoogleProfileOverwrite(
        uid: String,
        displayName: String,
        email: String,
        photoUrl: String,
        gender: PlayerGender = PlayerGender.UNSPECIFIED,
        birthDateJalali: String = "",
        ageYears: Int? = null,
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.GOOGLE_UID] = uid
            if (email.isNotBlank()) {
                prefs[Keys.GOOGLE_EMAIL] = email.trim()
            }
            if (photoUrl.isNotBlank()) {
                prefs[Keys.GOOGLE_PHOTO_URL] = photoUrl.trim()
            }
            val candidateName = displayName.trim().take(40)
            if (candidateName.isNotBlank()) {
                prefs[Keys.PLAYER_NAME] = candidateName
            }
            if (gender != PlayerGender.UNSPECIFIED) {
                prefs[Keys.PLAYER_GENDER] = gender.id
            }
            if (birthDateJalali.isNotBlank()) {
                applyBirthAndAgePrefs(prefs, birthDateJalali, ageYears)
            } else if (ageYears != null && ageYears in 1..120) {
                prefs[Keys.PLAYER_AGE_YEARS] = ageYears
            }
        }
    }

    suspend fun clearGoogleAccount() {
        context.dataStore.edit { prefs ->
            prefs[Keys.GOOGLE_UID] = ""
            prefs[Keys.GOOGLE_EMAIL] = ""
            prefs[Keys.GOOGLE_PHOTO_URL] = ""
        }
    }

    suspend fun recordMatchResult(
        playerScore: Int,
        won: Boolean,
        difficulty: BotDifficulty,
        perfectRoundsEarned: Int,
        gameMode: GameMode = GameMode.AI,
        outcome: MatchOutcome = if (won) MatchOutcome.WIN else MatchOutcome.LOSS,
        matchElapsedSeconds: Int = 0,
        gameVariant: GameVariant = GameVariant.CLASSIC,
    ): MatchProgressionDelta {
        var delta: MatchProgressionDelta? = null
        val resolvedOutcome = if (won) MatchOutcome.WIN else outcome
        val isWin = resolvedOutcome == MatchOutcome.WIN
        context.dataStore.edit { prefs ->
            val oldStats = readStatsFromPrefs(prefs)
            val oldLevel = oldStats.levelInfo
            val oldBadges = oldStats.unlockedBadges.toSet()

            val winBonus = if (isWin) 50 else 0
            val earnedCareer = playerScore.coerceAtLeast(0) + winBonus
            val nextWins = if (isWin) oldStats.totalWins + 1 else oldStats.totalWins
            val nextDraws = if (resolvedOutcome == MatchOutcome.DRAW) oldStats.totalDraws + 1 else oldStats.totalDraws
            val nextLosses = if (resolvedOutcome == MatchOutcome.LOSS) oldStats.totalLosses + 1 else oldStats.totalLosses
            val nextStreak = when (resolvedOutcome) {
                MatchOutcome.WIN -> oldStats.currentWinStreak + 1
                MatchOutcome.DRAW -> oldStats.currentWinStreak
                MatchOutcome.LOSS -> 0
            }
            val nextBestStreak = maxOf(oldStats.bestWinStreak, nextStreak)
            val nextHardWins = if (isWin && gameMode == GameMode.AI && (difficulty == BotDifficulty.HARD || difficulty == BotDifficulty.UNBEATABLE)) {
                oldStats.hardWins + 1
            } else {
                oldStats.hardWins
            }
            val nextCareerScore = oldStats.totalCareerScore + earnedCareer
            val nextHighScore = maxOf(oldStats.highScore, playerScore)
            val nextPerfectRounds = oldStats.perfectRounds + perfectRoundsEarned
            val matchXp = when {
                isWin -> LevelProgression.XP_PER_WIN
                resolvedOutcome == MatchOutcome.DRAW -> LevelProgression.XP_PER_DRAW
                else -> LevelProgression.XP_PER_LOSS
            }
            val nextLevelPoints = oldStats.effectiveLevelXp + matchXp

            prefs[Keys.TOTAL_GAMES] = oldStats.totalGamesPlayed + 1
            prefs[Keys.TOTAL_WINS] = nextWins
            prefs[Keys.TOTAL_DRAWS] = nextDraws
            prefs[Keys.TOTAL_LOSSES] = nextLosses
            prefs[Keys.TOTAL_CAREER_SCORE] = nextCareerScore
            prefs[Keys.HIGH_SCORE] = nextHighScore
            prefs[Keys.CURRENT_WIN_STREAK] = nextStreak
            prefs[Keys.BEST_WIN_STREAK] = nextBestStreak
            prefs[Keys.HARD_WINS] = nextHardWins
            prefs[Keys.PERFECT_ROUNDS] = nextPerfectRounds
            prefs[Keys.LEVEL_POINTS] = nextLevelPoints
            prefs[Keys.PROGRESS_PENDING_SYNC] = true

            val currentAnalytics = PlayerAnalyticsState.decode(prefs[Keys.ANALYTICS_DATA])
            val updatedAnalytics = PlayerReportAnalyzer.applyMatchMetrics(
                current = currentAnalytics,
                matchElapsedSeconds = matchElapsedSeconds,
                gameMode = gameMode,
                gameVariant = gameVariant,
                won = isWin,
            )
            prefs[Keys.ANALYTICS_DATA] = updatedAnalytics.encode()

            val newStats = oldStats.copy(
                totalGamesPlayed = oldStats.totalGamesPlayed + 1,
                totalWins = nextWins,
                totalDraws = nextDraws,
                totalLosses = nextLosses,
                totalCareerScore = nextCareerScore,
                highScore = nextHighScore,
                currentWinStreak = nextStreak,
                bestWinStreak = nextBestStreak,
                hardWins = nextHardWins,
                perfectRounds = nextPerfectRounds,
                levelPoints = nextLevelPoints,
            )
            val newLevel = newStats.levelInfo
            if (newLevel.level > oldLevel.level) {
                val nowMs = System.currentTimeMillis()
                val todayKey = EconomyAndEnergyEngine.localTodayDateKey(nowMs)
                val rawEnergy = EnergyState(
                    currentEnergy = prefs[Keys.ENERGY_REMAINING] ?: EconomyAndEnergyEngine.MAX_DAILY_ENERGY,
                    maxEnergy = EconomyAndEnergyEngine.MAX_DAILY_ENERGY,
                    lastResetDateKey = prefs[Keys.ENERGY_DATE_KEY].orEmpty(),
                    nextRecoveryAtMs = prefs[Keys.ENERGY_NEXT_RECOVERY_MS] ?: 0L,
                    energyDrinkBoostActive = prefs[Keys.ENERGY_DRINK_BOOST_ACTIVE] ?: false,
                )
                val refilled = EconomyAndEnergyEngine.applyLevelUpEnergyRefill(rawEnergy, todayKey, nowMs)
                prefs[Keys.ENERGY_REMAINING] = refilled.currentEnergy
                prefs[Keys.ENERGY_DATE_KEY] = refilled.lastResetDateKey
                prefs[Keys.ENERGY_NEXT_RECOVERY_MS] = refilled.nextRecoveryAtMs
                prefs[Keys.ENERGY_DRINK_BOOST_ACTIVE] = refilled.energyDrinkBoostActive
            }
            val newlyUnlocked = newStats.unlockedBadges.filterNot { it in oldBadges }

            val trackerSnapshot = readTrackerFromPrefs(prefs)
            val (newlyUnlockedAchs, achCoins) = creditUnlockedAchievements(
                prefs = prefs,
                stats = newStats,
                tracker = trackerSnapshot,
            )
            val (_, badgeCoins) = creditUnlockedBadges(
                prefs = prefs,
                stats = newStats,
            )

            val breakdown = EconomyAndEnergyEngine.calculateMatchCoins(
                playerScore = playerScore,
                outcome = resolvedOutcome,
                achievementCoins = achCoins + badgeCoins,
            )
            val updatedCoins = ((prefs[Keys.PLAYER_COINS] ?: oldStats.coins) + breakdown.totalCoins).coerceAtLeast(0)
            prefs[Keys.PLAYER_COINS] = updatedCoins

            delta = MatchProgressionDelta(
                earnedCareerScore = earnedCareer,
                winBonusPoints = winBonus,
                oldLevel = oldLevel,
                newLevel = newLevel,
                newlyUnlockedBadges = newlyUnlocked,
                coinBreakdown = breakdown,
                newlyUnlockedAchievements = newlyUnlockedAchs,
            )
        }
        return delta ?: MatchProgressionDelta(
            earnedCareerScore = playerScore,
            winBonusPoints = 0,
            oldLevel = AppStats().levelInfo,
            newLevel = AppStats().levelInfo,
            newlyUnlockedBadges = emptyList(),
        )
    }

    suspend fun recordRoundAnalytics(
        roundResult: RoundResult,
        elapsedSeconds: Int,
        triggeredByPeerStop: Boolean,
        timedOut: Boolean,
    ) {
        context.dataStore.edit { prefs ->
            val currentAnalytics = PlayerAnalyticsState.decode(prefs[Keys.ANALYTICS_DATA])
            val updated = PlayerReportAnalyzer.applyRoundMetrics(
                current = currentAnalytics,
                roundResult = roundResult,
                elapsedSeconds = elapsedSeconds,
                triggeredByPeerStop = triggeredByPeerStop,
                timedOut = timedOut,
            )
            prefs[Keys.ANALYTICS_DATA] = updated.encode()
        }
    }

    suspend fun recordAssistUsage(
        isCheat: Boolean,
        targetLetter: String,
        secondaryLetter: String? = null,
    ) {
        context.dataStore.edit { prefs ->
            val currentAnalytics = PlayerAnalyticsState.decode(prefs[Keys.ANALYTICS_DATA])
            val updated = PlayerReportAnalyzer.applyAssistUsage(
                current = currentAnalytics,
                isCheat = isCheat,
                targetLetter = targetLetter,
                secondaryLetter = secondaryLetter,
            )
            prefs[Keys.ANALYTICS_DATA] = updated.encode()
        }
    }

    suspend fun recordRoundAchievements(
        roundResult: RoundResult,
        remainingSecondsAtStop: Int,
        triggeredByPeerStop: Boolean,
    ): List<AchievementDefinition> {
        var newlyUnlocked: List<AchievementDefinition> = emptyList()
        context.dataStore.edit { prefs ->
            val stats = readStatsFromPrefs(prefs)
            val oldTracker = readTrackerFromPrefs(prefs)
            val oldUnlocked = AchievementsCatalog.unlockedIds(stats, oldTracker)

            val evals: List<CategoryEvaluation> = roundResult.evaluations
            val validCount = evals.count { it.isPlayerValid }
            val allValid = evals.size == Category.entries.size && validCount == evals.size
            val nonBlankInvalidCount = evals.count { it.playerAnswer.isNotBlank() && !it.isPlayerValid }
            val noMistake = validCount >= 10 && nonBlankInvalidCount == 0
            val verifiedWords = evals.count { it.isPlayerValid && it.isKnownInWordBank }
            val uniqueTens = evals.count { it.isPlayerValid && it.playerScore >= 10 }
            val roundWon = roundResult.playerRoundScore > roundResult.botRoundScore

            val updatedLetters = oldTracker.letterWins.toMutableMap()
            if (roundWon) {
                val letter = roundResult.targetLetter
                updatedLetters[letter] = (updatedLetters[letter] ?: 0) + 1
            }

            val updatedCategories = oldTracker.categoryPerfectCounts.toMutableMap()
            evals.forEach { eval ->
                if (eval.isPlayerValid && eval.playerScore >= 10) {
                    val key = eval.category.name
                    updatedCategories[key] = (updatedCategories[key] ?: 0) + 1
                }
            }

            val fastStop30 = if (!triggeredByPeerStop && roundWon && remainingSecondsAtStop >= 30) 1 else 0
            val fastStop60 = if (!triggeredByPeerStop && roundWon && remainingSecondsAtStop >= 60) 1 else 0

            val newTracker = oldTracker.copy(
                letterWins = updatedLetters,
                categoryPerfectCounts = updatedCategories,
                allCategoriesRounds = oldTracker.allCategoriesRounds + if (allValid) 1 else 0,
                verifiedWordBankWords = oldTracker.verifiedWordBankWords + verifiedWords,
                uniqueTenPointAnswers = oldTracker.uniqueTenPointAnswers + uniqueTens,
                fastStopWins30s = oldTracker.fastStopWins30s + fastStop30,
                fastStopWins60s = oldTracker.fastStopWins60s + fastStop60,
                noMistakeRounds = oldTracker.noMistakeRounds + if (noMistake) 1 else 0,
                bestRoundScore = maxOf(oldTracker.bestRoundScore, roundResult.playerRoundScore),
            )

            prefs[Keys.ACH_LETTER_WINS] = AchievementTrackerState.encodeIntMap(newTracker.letterWins)
            prefs[Keys.ACH_CATEGORY_PERFECTS] = AchievementTrackerState.encodeIntMap(newTracker.categoryPerfectCounts)
            prefs[Keys.ACH_ALL_CATEGORIES_ROUNDS] = newTracker.allCategoriesRounds
            prefs[Keys.ACH_VERIFIED_WORDS] = newTracker.verifiedWordBankWords
            prefs[Keys.ACH_UNIQUE_TENS] = newTracker.uniqueTenPointAnswers
            prefs[Keys.ACH_FAST_STOP_30] = newTracker.fastStopWins30s
            prefs[Keys.ACH_FAST_STOP_60] = newTracker.fastStopWins60s
            prefs[Keys.ACH_NO_MISTAKE_ROUNDS] = newTracker.noMistakeRounds
            prefs[Keys.ACH_BEST_ROUND] = newTracker.bestRoundScore
            prefs[Keys.PROGRESS_PENDING_SYNC] = true

            val (rewardedNew, achCoins) = creditUnlockedAchievements(
                prefs = prefs,
                stats = stats,
                tracker = newTracker,
            )
            if (achCoins > 0) {
                prefs[Keys.PLAYER_COINS] = ((prefs[Keys.PLAYER_COINS] ?: stats.coins) + achCoins).coerceAtLeast(0)
            }
            val catalogNew = AchievementsCatalog.evaluateProgress(stats, newTracker)
                .filter { it.isUnlocked && it.definition.id !in oldUnlocked }
                .map { it.definition }
            newlyUnlocked = (catalogNew + rewardedNew).distinctBy { it.id }
        }
        return newlyUnlocked
    }

    suspend fun recordMatchAchievements(
        rounds: List<RoundResult>,
        playerTotal: Int,
        botTotal: Int,
        difficulty: BotDifficulty,
        gameMode: GameMode,
    ): List<AchievementDefinition> {
        var newlyUnlocked: List<AchievementDefinition> = emptyList()
        context.dataStore.edit { prefs ->
            val stats = readStatsFromPrefs(prefs)
            val oldTracker = readTrackerFromPrefs(prefs)
            val oldUnlocked = AchievementsCatalog.unlockedIds(stats, oldTracker)

            val won = playerTotal > botTotal
            val margin = playerTotal - botTotal
            val closeWin = if (won && margin in 1..10) 1 else 0
            val blowoutWin = if (won && margin >= 100) 1 else 0
            val cleanSweep = if (rounds.size >= 2 && rounds.all { it.playerRoundScore > it.botRoundScore }) 1 else 0

            val easyWin = if (won && gameMode == GameMode.AI && difficulty == BotDifficulty.EASY) 1 else 0
            val mediumWin = if (won && gameMode == GameMode.AI && difficulty == BotDifficulty.MEDIUM) 1 else 0
            val hardWin = if (won && gameMode == GameMode.AI && (difficulty == BotDifficulty.HARD || difficulty == BotDifficulty.UNBEATABLE)) 1 else 0
            val localGame = if (gameMode == GameMode.LOCAL_NETWORK) 1 else 0
            val localWin = if (won && gameMode == GameMode.LOCAL_NETWORK) 1 else 0

            val newTracker = oldTracker.copy(
                closeWins = oldTracker.closeWins + closeWin,
                blowoutWins = oldTracker.blowoutWins + blowoutWin,
                cleanSweepMatches = oldTracker.cleanSweepMatches + cleanSweep,
                easyAiWins = oldTracker.easyAiWins + easyWin,
                mediumAiWins = oldTracker.mediumAiWins + mediumWin,
                hardAiWins = oldTracker.hardAiWins + hardWin,
                localGamesPlayed = oldTracker.localGamesPlayed + localGame,
                localWins = oldTracker.localWins + localWin,
                bestMatchScore = maxOf(oldTracker.bestMatchScore, playerTotal),
            )

            prefs[Keys.ACH_CLOSE_WINS] = newTracker.closeWins
            prefs[Keys.ACH_BLOWOUT_WINS] = newTracker.blowoutWins
            prefs[Keys.ACH_CLEAN_SWEEPS] = newTracker.cleanSweepMatches
            prefs[Keys.ACH_EASY_WINS] = newTracker.easyAiWins
            prefs[Keys.ACH_MEDIUM_WINS] = newTracker.mediumAiWins
            prefs[Keys.ACH_HARD_WINS] = newTracker.hardAiWins
            prefs[Keys.ACH_LOCAL_GAMES] = newTracker.localGamesPlayed
            prefs[Keys.ACH_LOCAL_WINS] = newTracker.localWins
            prefs[Keys.ACH_BEST_MATCH] = newTracker.bestMatchScore

            val (rewardedNew, achCoins) = creditUnlockedAchievements(
                prefs = prefs,
                stats = stats,
                tracker = newTracker,
            )
            if (achCoins > 0) {
                prefs[Keys.PLAYER_COINS] = ((prefs[Keys.PLAYER_COINS] ?: stats.coins) + achCoins).coerceAtLeast(0)
            }
            val catalogNew = AchievementsCatalog.evaluateProgress(stats, newTracker)
                .filter { it.isUnlocked && it.definition.id !in oldUnlocked }
                .map { it.definition }
            newlyUnlocked = (catalogNew + rewardedNew).distinctBy { it.id }
        }
        return newlyUnlocked
    }

    private fun creditUnlockedAchievements(
        prefs: MutablePreferences,
        stats: AppStats,
        tracker: AchievementTrackerState,
    ): Pair<List<AchievementDefinition>, Int> {
        val alreadyRewarded = prefs[Keys.REWARDED_ACHIEVEMENT_IDS].orEmpty()
        val newlyRewarded = AchievementsCatalog.evaluateProgress(stats, tracker)
            .filter { it.isUnlocked && it.definition.id !in alreadyRewarded }
            .map { it.definition }
        if (newlyRewarded.isEmpty()) return emptyList<AchievementDefinition>() to 0

        val updatedIds = alreadyRewarded + newlyRewarded.map { it.id }
        prefs[Keys.REWARDED_ACHIEVEMENT_IDS] = updatedIds
        val coinsEarned = newlyRewarded.sumOf { it.coinReward }
        return newlyRewarded to coinsEarned
    }

    private fun creditUnlockedBadges(
        prefs: MutablePreferences,
        stats: AppStats,
    ): Pair<List<HonorBadge>, Int> {
        val alreadyRewarded = prefs[Keys.REWARDED_BADGE_IDS].orEmpty()
        val newlyRewarded = HonorBadge.unlockedFor(stats)
            .filter { it.id !in alreadyRewarded }
        if (newlyRewarded.isEmpty()) return emptyList<HonorBadge>() to 0

        prefs[Keys.REWARDED_BADGE_IDS] = alreadyRewarded + newlyRewarded.map { it.id }
        return newlyRewarded to newlyRewarded.sumOf { it.coinReward }
    }

    suspend fun consumeEnergyForGame(): Boolean {
        var consumed = false
        val nowMs = System.currentTimeMillis()
        val todayKey = EconomyAndEnergyEngine.localTodayDateKey(nowMs)
        context.dataStore.edit { prefs ->
            val currentState = EnergyState(
                currentEnergy = prefs[Keys.ENERGY_REMAINING] ?: EconomyAndEnergyEngine.MAX_DAILY_ENERGY,
                maxEnergy = EconomyAndEnergyEngine.MAX_DAILY_ENERGY,
                lastResetDateKey = prefs[Keys.ENERGY_DATE_KEY].orEmpty(),
                nextRecoveryAtMs = prefs[Keys.ENERGY_NEXT_RECOVERY_MS] ?: 0L,
                energyDrinkBoostActive = prefs[Keys.ENERGY_DRINK_BOOST_ACTIVE] ?: false,
            )
            val (canStart, updated) = EconomyAndEnergyEngine.tryConsumeEnergy(
                state = currentState,
                todayDateKey = todayKey,
                nowMs = nowMs,
            )
            prefs[Keys.ENERGY_REMAINING] = updated.currentEnergy
            prefs[Keys.ENERGY_DATE_KEY] = updated.lastResetDateKey
            prefs[Keys.ENERGY_NEXT_RECOVERY_MS] = updated.nextRecoveryAtMs
            prefs[Keys.ENERGY_DRINK_BOOST_ACTIVE] = updated.energyDrinkBoostActive
            consumed = canStart
        }
        return consumed
    }

    suspend fun drinkCoffeeForOneEnergyWithPayment(): EnergyPurchaseResult {
        val nowMs = System.currentTimeMillis()
        val todayKey = EconomyAndEnergyEngine.localTodayDateKey(nowMs)
        var outcome = EnergyPurchaseResult(
            status = EnergyPurchaseStatus.ALREADY_FULL,
            energyState = EnergyState(),
            remainingCoins = 0,
            requiredCoins = EconomyAndEnergyEngine.COFFEE_COST_COINS,
        )
        context.dataStore.edit { prefs ->
            val currentState = EnergyState(
                currentEnergy = prefs[Keys.ENERGY_REMAINING] ?: EconomyAndEnergyEngine.MAX_DAILY_ENERGY,
                maxEnergy = EconomyAndEnergyEngine.MAX_DAILY_ENERGY,
                lastResetDateKey = prefs[Keys.ENERGY_DATE_KEY].orEmpty(),
                nextRecoveryAtMs = prefs[Keys.ENERGY_NEXT_RECOVERY_MS] ?: 0L,
                energyDrinkBoostActive = prefs[Keys.ENERGY_DRINK_BOOST_ACTIVE] ?: false,
            )
            val currentCoins = (prefs[Keys.PLAYER_COINS] ?: 0).coerceAtLeast(0)
            outcome = EconomyAndEnergyEngine.purchaseCoffeeEnergy(
                state = currentState,
                currentCoins = currentCoins,
                todayDateKey = todayKey,
                nowMs = nowMs,
            )
            if (outcome.status == EnergyPurchaseStatus.SUCCESS) {
                prefs[Keys.ENERGY_REMAINING] = outcome.energyState.currentEnergy
                prefs[Keys.ENERGY_DATE_KEY] = outcome.energyState.lastResetDateKey
                prefs[Keys.ENERGY_NEXT_RECOVERY_MS] = outcome.energyState.nextRecoveryAtMs
                prefs[Keys.ENERGY_DRINK_BOOST_ACTIVE] = outcome.energyState.energyDrinkBoostActive
                prefs[Keys.PLAYER_COINS] = outcome.remainingCoins
            }
        }
        return outcome
    }

    suspend fun purchaseHeartsPack(
        packAmount: Int = EconomyAndEnergyEngine.HEART_PACK_AMOUNT,
        costCoins: Int = EconomyAndEnergyEngine.HEART_PACK_COST_COINS,
    ): HeartPurchaseResult {
        var outcome = HeartPurchaseResult(
            status = HeartPurchaseStatus.INSUFFICIENT_COINS,
            heartsAfter = EconomyAndEnergyEngine.DEFAULT_HEARTS,
            remainingCoins = 0,
            addedHearts = 0,
            requiredCoins = costCoins,
        )
        context.dataStore.edit { prefs ->
            val currentHearts = (prefs[Keys.PLAYER_HEARTS] ?: EconomyAndEnergyEngine.DEFAULT_HEARTS).coerceAtLeast(0)
            val currentCoins = (prefs[Keys.PLAYER_COINS] ?: 0).coerceAtLeast(0)
            outcome = EconomyAndEnergyEngine.purchaseHeartsPack(
                currentHearts = currentHearts,
                currentCoins = currentCoins,
                packAmount = packAmount,
                costCoins = costCoins,
            )
            if (outcome.succeeded) {
                prefs[Keys.PLAYER_HEARTS] = outcome.heartsAfter
                prefs[Keys.PLAYER_COINS] = outcome.remainingCoins
            }
        }
        return outcome
    }

    suspend fun drinkEnergyDrinkForBoostWithPayment(): EnergyPurchaseResult {
        val nowMs = System.currentTimeMillis()
        val todayKey = EconomyAndEnergyEngine.localTodayDateKey(nowMs)
        var outcome = EnergyPurchaseResult(
            status = EnergyPurchaseStatus.INSUFFICIENT_COINS,
            energyState = EnergyState(),
            remainingCoins = 0,
            requiredCoins = EconomyAndEnergyEngine.ENERGY_DRINK_COST_COINS,
        )
        context.dataStore.edit { prefs ->
            val currentState = EnergyState(
                currentEnergy = prefs[Keys.ENERGY_REMAINING] ?: EconomyAndEnergyEngine.MAX_DAILY_ENERGY,
                maxEnergy = EconomyAndEnergyEngine.MAX_DAILY_ENERGY,
                lastResetDateKey = prefs[Keys.ENERGY_DATE_KEY].orEmpty(),
                nextRecoveryAtMs = prefs[Keys.ENERGY_NEXT_RECOVERY_MS] ?: 0L,
                energyDrinkBoostActive = prefs[Keys.ENERGY_DRINK_BOOST_ACTIVE] ?: false,
            )
            val currentCoins = (prefs[Keys.PLAYER_COINS] ?: 0).coerceAtLeast(0)
            outcome = EconomyAndEnergyEngine.purchaseEnergyDrinkBoost(
                state = currentState,
                currentCoins = currentCoins,
                todayDateKey = todayKey,
                nowMs = nowMs,
            )
            if (outcome.status == EnergyPurchaseStatus.SUCCESS) {
                prefs[Keys.ENERGY_REMAINING] = outcome.energyState.currentEnergy
                prefs[Keys.ENERGY_DATE_KEY] = outcome.energyState.lastResetDateKey
                prefs[Keys.ENERGY_NEXT_RECOVERY_MS] = outcome.energyState.nextRecoveryAtMs
                prefs[Keys.ENERGY_DRINK_BOOST_ACTIVE] = outcome.energyState.energyDrinkBoostActive
                prefs[Keys.PLAYER_COINS] = outcome.remainingCoins
            }
        }
        return outcome
    }

    suspend fun grantAdShowcaseSupportCoins(
        amount: Int = EconomyAndEnergyEngine.REWARDED_AD_SHOWCASE_COINS,
    ): Int {
        var newBalance = 0
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.PLAYER_COINS] ?: 0).coerceAtLeast(0)
            newBalance = current + amount.coerceAtLeast(0)
            prefs[Keys.PLAYER_COINS] = newBalance
        }
        return newBalance
    }

    suspend fun claimDailyPromoTier(tier: DailyPromoTier): Pair<Boolean, Int> {
        val todayKey = EconomyAndEnergyEngine.localTodayDateKey()
        var granted = false
        var newBalance = 0
        context.dataStore.edit { prefs ->
            val existingDate = prefs[Keys.DAILY_PROMO_CLAIMED_DATE].orEmpty()
            val existingIds = if (existingDate == todayKey) {
                prefs[Keys.DAILY_PROMO_CLAIMED_IDS] ?: emptySet()
            } else {
                emptySet()
            }
            val currentCoins = (prefs[Keys.PLAYER_COINS] ?: 0).coerceAtLeast(0)
            if (tier.id in existingIds) {
                granted = false
                newBalance = currentCoins
            } else {
                granted = true
                newBalance = currentCoins + tier.coinReward
                prefs[Keys.DAILY_PROMO_CLAIMED_DATE] = todayKey
                prefs[Keys.DAILY_PROMO_CLAIMED_IDS] = existingIds + tier.id
                prefs[Keys.PLAYER_COINS] = newBalance
            }
        }
        return granted to newBalance
    }

    suspend fun redeemPromoCode(rawCode: String): PromoCodeRedeemResult {
        val clean = rawCode.trim()
        if (clean.isEmpty()) {
            return PromoCodeRedeemResult(status = PromoCodeRedeemStatus.EMPTY_CODE)
        }
        val reward = PromoCodeCatalog.find(clean)
            ?: return PromoCodeRedeemResult(status = PromoCodeRedeemStatus.INVALID_CODE)

        val nowMs = System.currentTimeMillis()
        val todayKey = EconomyAndEnergyEngine.localTodayDateKey(nowMs)
        var outcome = PromoCodeRedeemResult(status = PromoCodeRedeemStatus.INVALID_CODE)
        context.dataStore.edit { prefs ->
            val redeemedSet = prefs[Keys.REDEEMED_PROMO_CODES] ?: emptySet()
            val normalizedCode = reward.code.lowercase(java.util.Locale.US)
            if (normalizedCode in redeemedSet) {
                outcome = PromoCodeRedeemResult(
                    status = PromoCodeRedeemStatus.ALREADY_REDEEMED,
                    reward = reward,
                )
                return@edit
            }
            val oldStats = readStatsFromPrefs(prefs)
            val oldLevel = oldStats.levelInfo.level
            val nextHearts = (oldStats.hearts + reward.hearts).coerceAtLeast(0)
            val nextXp = oldStats.effectiveLevelXp + reward.levelUpXp
            val nextLevel = LevelProgression.fromXp(nextXp).level
            val nextCoins = (oldStats.coins + reward.coins).coerceAtLeast(0)

            val rawEnergy = EnergyState(
                currentEnergy = prefs[Keys.ENERGY_REMAINING] ?: EconomyAndEnergyEngine.MAX_DAILY_ENERGY,
                maxEnergy = EconomyAndEnergyEngine.MAX_DAILY_ENERGY,
                lastResetDateKey = prefs[Keys.ENERGY_DATE_KEY].orEmpty(),
                nextRecoveryAtMs = prefs[Keys.ENERGY_NEXT_RECOVERY_MS] ?: 0L,
                energyDrinkBoostActive = prefs[Keys.ENERGY_DRINK_BOOST_ACTIVE] ?: false,
            )
            var nextEnergyState = if (reward.coffeeEnergy > 0) {
                EconomyAndEnergyEngine.grantPromoCoffeeEnergy(rawEnergy, reward.coffeeEnergy, todayKey, nowMs)
            } else {
                EconomyAndEnergyEngine.normalizeEnergyForDate(rawEnergy, todayKey, nowMs)
            }
            var refilledOnLevelUp = false
            if (nextLevel > oldLevel && nextEnergyState.currentEnergy < EconomyAndEnergyEngine.LEVEL_UP_REFILL_ENERGY) {
                nextEnergyState = EconomyAndEnergyEngine.applyLevelUpEnergyRefill(nextEnergyState, todayKey, nowMs)
                refilledOnLevelUp = true
            } else if (nextLevel > oldLevel) {
                refilledOnLevelUp = true
            }

            prefs[Keys.REDEEMED_PROMO_CODES] = redeemedSet + normalizedCode
            prefs[Keys.PLAYER_HEARTS] = nextHearts
            prefs[Keys.LEVEL_POINTS] = nextXp
            if (reward.coins > 0) {
                prefs[Keys.PLAYER_COINS] = nextCoins
            }
            prefs[Keys.ENERGY_REMAINING] = nextEnergyState.currentEnergy
            prefs[Keys.ENERGY_DATE_KEY] = nextEnergyState.lastResetDateKey
            prefs[Keys.ENERGY_NEXT_RECOVERY_MS] = nextEnergyState.nextRecoveryAtMs
            prefs[Keys.ENERGY_DRINK_BOOST_ACTIVE] = nextEnergyState.energyDrinkBoostActive

            outcome = PromoCodeRedeemResult(
                status = PromoCodeRedeemStatus.SUCCESS,
                reward = reward,
                energyAfter = nextEnergyState.currentEnergy,
                heartsAfter = nextHearts,
                levelPointsAfter = nextXp,
                oldLevel = oldLevel,
                newLevel = nextLevel,
                levelUpEnergyRefilled = refilledOnLevelUp,
            )
        }
        return outcome
    }

    suspend fun drinkCoffeeForOneEnergy(): EnergyState {
        val nowMs = System.currentTimeMillis()
        val todayKey = EconomyAndEnergyEngine.localTodayDateKey(nowMs)
        var result = EnergyState()
        context.dataStore.edit { prefs ->
            val currentState = EnergyState(
                currentEnergy = prefs[Keys.ENERGY_REMAINING] ?: EconomyAndEnergyEngine.MAX_DAILY_ENERGY,
                maxEnergy = EconomyAndEnergyEngine.MAX_DAILY_ENERGY,
                lastResetDateKey = prefs[Keys.ENERGY_DATE_KEY].orEmpty(),
                nextRecoveryAtMs = prefs[Keys.ENERGY_NEXT_RECOVERY_MS] ?: 0L,
                energyDrinkBoostActive = prefs[Keys.ENERGY_DRINK_BOOST_ACTIVE] ?: false,
            )
            val updated = EconomyAndEnergyEngine.addCoffeeEnergy(
                state = currentState,
                todayDateKey = todayKey,
                nowMs = nowMs,
            )
            prefs[Keys.ENERGY_REMAINING] = updated.currentEnergy
            prefs[Keys.ENERGY_DATE_KEY] = updated.lastResetDateKey
            prefs[Keys.ENERGY_NEXT_RECOVERY_MS] = updated.nextRecoveryAtMs
            prefs[Keys.ENERGY_DRINK_BOOST_ACTIVE] = updated.energyDrinkBoostActive
            result = updated
        }
        return result
    }

    suspend fun drinkEnergyDrinkForBoost(): EnergyState {
        val todayKey = EconomyAndEnergyEngine.localTodayDateKey()
        val boosted = EconomyAndEnergyEngine.activateEnergyDrink(todayKey)
        context.dataStore.edit { prefs ->
            prefs[Keys.ENERGY_REMAINING] = boosted.currentEnergy
            prefs[Keys.ENERGY_DATE_KEY] = boosted.lastResetDateKey
            prefs[Keys.ENERGY_NEXT_RECOVERY_MS] = boosted.nextRecoveryAtMs
            prefs[Keys.ENERGY_DRINK_BOOST_ACTIVE] = boosted.energyDrinkBoostActive
        }
        return boosted
    }

    suspend fun tickEnergyRecoveryIfDue(): Boolean {
        val nowMs = System.currentTimeMillis()
        val todayKey = EconomyAndEnergyEngine.localTodayDateKey(nowMs)
        var changed = false
        context.dataStore.edit { prefs ->
            val rawEnergy = prefs[Keys.ENERGY_REMAINING] ?: EconomyAndEnergyEngine.MAX_DAILY_ENERGY
            val rawDate = prefs[Keys.ENERGY_DATE_KEY].orEmpty()
            val rawNext = prefs[Keys.ENERGY_NEXT_RECOVERY_MS] ?: 0L
            val rawBoost = prefs[Keys.ENERGY_DRINK_BOOST_ACTIVE] ?: false
            val rawState = EnergyState(
                currentEnergy = rawEnergy,
                maxEnergy = EconomyAndEnergyEngine.MAX_DAILY_ENERGY,
                lastResetDateKey = rawDate,
                nextRecoveryAtMs = rawNext,
                energyDrinkBoostActive = rawBoost,
            )
            val normalized = EconomyAndEnergyEngine.normalizeEnergyForDate(
                state = rawState,
                todayDateKey = todayKey,
                nowMs = nowMs,
            )
            if (normalized.currentEnergy != rawEnergy ||
                normalized.lastResetDateKey != rawDate ||
                normalized.nextRecoveryAtMs != rawNext ||
                normalized.energyDrinkBoostActive != rawBoost
            ) {
                prefs[Keys.ENERGY_REMAINING] = normalized.currentEnergy
                prefs[Keys.ENERGY_DATE_KEY] = normalized.lastResetDateKey
                prefs[Keys.ENERGY_NEXT_RECOVERY_MS] = normalized.nextRecoveryAtMs
                prefs[Keys.ENERGY_DRINK_BOOST_ACTIVE] = normalized.energyDrinkBoostActive
                changed = normalized.currentEnergy != rawEnergy
            }
        }
        return changed
    }

    suspend fun refillDailyEnergy() {
        drinkEnergyDrinkForBoost()
    }

    suspend fun resetStats() {
        context.dataStore.edit { prefs ->
            prefs[Keys.TOTAL_GAMES] = 0
            prefs[Keys.TOTAL_WINS] = 0
            prefs[Keys.TOTAL_DRAWS] = 0
            prefs[Keys.TOTAL_LOSSES] = 0
            prefs[Keys.TOTAL_CAREER_SCORE] = 0
            prefs[Keys.HIGH_SCORE] = 0
            prefs[Keys.CURRENT_WIN_STREAK] = 0
            prefs[Keys.BEST_WIN_STREAK] = 0
            prefs[Keys.HARD_WINS] = 0
            prefs[Keys.PERFECT_ROUNDS] = 0
            prefs[Keys.PLAYER_COINS] = 0
            prefs[Keys.PLAYER_HEARTS] = EconomyAndEnergyEngine.DEFAULT_HEARTS
            prefs[Keys.LEVEL_POINTS] = 0
            prefs[Keys.ANALYTICS_DATA] = ""
            prefs[Keys.REWARDED_ACHIEVEMENT_IDS] = emptySet()
            prefs[Keys.REWARDED_BADGE_IDS] = emptySet()
            prefs[Keys.ACH_LETTER_WINS] = ""
            prefs[Keys.ACH_CATEGORY_PERFECTS] = ""
            prefs[Keys.ACH_ALL_CATEGORIES_ROUNDS] = 0
            prefs[Keys.ACH_VERIFIED_WORDS] = 0
            prefs[Keys.ACH_UNIQUE_TENS] = 0
            prefs[Keys.ACH_FAST_STOP_30] = 0
            prefs[Keys.ACH_FAST_STOP_60] = 0
            prefs[Keys.ACH_CLOSE_WINS] = 0
            prefs[Keys.ACH_BLOWOUT_WINS] = 0
            prefs[Keys.ACH_CLEAN_SWEEPS] = 0
            prefs[Keys.ACH_NO_MISTAKE_ROUNDS] = 0
            prefs[Keys.ACH_EASY_WINS] = 0
            prefs[Keys.ACH_MEDIUM_WINS] = 0
            prefs[Keys.ACH_HARD_WINS] = 0
            prefs[Keys.ACH_LOCAL_GAMES] = 0
            prefs[Keys.ACH_LOCAL_WINS] = 0
            prefs[Keys.ACH_BEST_ROUND] = 0
            prefs[Keys.ACH_BEST_MATCH] = 0
            prefs[Keys.PROGRESS_PENDING_SYNC] = false
        }
    }

    suspend fun ensureCategoriesCached() {
        val now = System.currentTimeMillis()
        context.dataStore.edit { prefs ->
            val currentVersion = prefs[Keys.CATEGORIES_CACHE_VERSION] ?: 0
            val existingRaw = prefs[Keys.CACHED_CATEGORIES_JSON]
            if (currentVersion < CURRENT_CATEGORIES_CACHE_VERSION || existingRaw.isNullOrBlank()) {
                val descriptors = buildDefaultCategoryDescriptors()
                prefs[Keys.CACHED_CATEGORIES_JSON] = encodeCachedCategories(descriptors)
                prefs[Keys.CATEGORIES_CACHE_VERSION] = CURRENT_CATEGORIES_CACHE_VERSION
                prefs[Keys.CATEGORIES_UPDATED_AT_MS] = now
            }
        }
    }

    suspend fun saveActiveRoundDraft(round: ActiveRoundState?) {
        context.dataStore.edit { prefs ->
            if (round == null || round.gameMode != GameMode.AI) {
                prefs[Keys.CACHED_ACTIVE_ROUND_JSON] = ""
            } else {
                prefs[Keys.CACHED_ACTIVE_ROUND_JSON] = encodeActiveRoundDraft(round)
            }
        }
    }

    suspend fun saveDailyChallengeCompletion(submission: DailyChallengeSubmission) {
        context.dataStore.edit { prefs ->
            val map = decodeDailyCompletions(prefs[Keys.DAILY_COMPLETIONS_JSON]).toMutableMap()
            val previous = map[submission.dateKey]
            val merged = if (previous == null) {
                submission
            } else {
                val keepNew = submission.score > previous.score ||
                    (submission.score == previous.score && submission.elapsedSeconds < previous.elapsedSeconds)
                if (keepNew) {
                    submission
                } else {
                    previous.copy(syncedToCloud = previous.syncedToCloud || submission.syncedToCloud)
                }
            }
            map[submission.dateKey] = merged
            prefs[Keys.DAILY_COMPLETIONS_JSON] = encodeDailyCompletions(map)
            if (!merged.syncedToCloud) {
                prefs[Keys.PROGRESS_PENDING_SYNC] = true
            }
        }
    }

    suspend fun markDailyChallengeSynced(dateKey: String, syncedAtMs: Long = System.currentTimeMillis()) {
        context.dataStore.edit { prefs ->
            val map = decodeDailyCompletions(prefs[Keys.DAILY_COMPLETIONS_JSON]).toMutableMap()
            val existing = map[dateKey] ?: return@edit
            map[dateKey] = existing.copy(syncedToCloud = true)
            prefs[Keys.DAILY_COMPLETIONS_JSON] = encodeDailyCompletions(map)
            prefs[Keys.LAST_CLOUD_SYNC_AT_MS] = syncedAtMs
        }
    }

    suspend fun saveCachedDailyLeaderboard(dateKey: String, entries: List<DailyLeaderboardEntry>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CACHED_DAILY_DATE_KEY] = dateKey
            prefs[Keys.CACHED_DAILY_LEADERBOARD_JSON] = encodeLeaderboardEntries(entries.take(100))
        }
    }

    suspend fun markCloudProgressSynced(syncedAtMs: Long = System.currentTimeMillis()) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PROGRESS_PENDING_SYNC] = false
            prefs[Keys.LAST_CLOUD_SYNC_AT_MS] = syncedAtMs
        }
    }

    suspend fun mergeRemoteProfileProgress(remoteWins: Int, remoteCareerScore: Int) {
        context.dataStore.edit { prefs ->
            val localWins = prefs[Keys.TOTAL_WINS] ?: 0
            val localCareer = prefs[Keys.TOTAL_CAREER_SCORE] ?: 0
            val mergedWins = maxOf(localWins, remoteWins.coerceAtLeast(0))
            val mergedCareer = maxOf(localCareer, remoteCareerScore.coerceAtLeast(0))
            if (mergedWins != localWins) prefs[Keys.TOTAL_WINS] = mergedWins
            if (mergedCareer != localCareer) prefs[Keys.TOTAL_CAREER_SCORE] = mergedCareer
        }
    }

    companion object {
        const val CURRENT_CATEGORIES_CACHE_VERSION = 2

        fun buildDefaultCategoryDescriptors(): List<CachedCategoryDescriptor> {
            return Category.entries.mapIndexed { index, cat ->
                val faCount = PERSIAN_ALPHABET.sumOf { letter -> WordBank.getEntries(letter, cat).size }
                val enCount = ('A'..'Z').sumOf { ch -> EnglishWordBank.getEntries(ch.toString(), cat).size }
                CachedCategoryDescriptor(
                    id = cat.id,
                    titleFa = cat.titleFa,
                    titleEn = cat.title(AppLanguage.ENGLISH),
                    placeholderHint = cat.placeholderHint,
                    persianWordCount = faCount,
                    englishWordCount = enCount,
                    orderIndex = index,
                )
            }
        }

        private fun encodeCachedCategories(list: List<CachedCategoryDescriptor>): String {
            val arr = JSONArray()
            list.forEach { item ->
                arr.put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("titleFa", item.titleFa)
                        put("titleEn", item.titleEn)
                        put("placeholderHint", item.placeholderHint)
                        put("persianWordCount", item.persianWordCount)
                        put("englishWordCount", item.englishWordCount)
                        put("orderIndex", item.orderIndex)
                    }
                )
            }
            return arr.toString()
        }

        private fun decodeCachedCategories(raw: String?): List<CachedCategoryDescriptor> {
            if (raw.isNullOrBlank()) return buildDefaultCategoryDescriptors()
            return runCatching {
                val arr = JSONArray(raw)
                val parsed = buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        add(
                            CachedCategoryDescriptor(
                                id = obj.optString("id"),
                                titleFa = obj.optString("titleFa"),
                                titleEn = obj.optString("titleEn"),
                                placeholderHint = obj.optString("placeholderHint"),
                                persianWordCount = obj.optInt("persianWordCount"),
                                englishWordCount = obj.optInt("englishWordCount"),
                                orderIndex = obj.optInt("orderIndex", i),
                            )
                        )
                    }
                }
                if (parsed.size == Category.entries.size) parsed else buildDefaultCategoryDescriptors()
            }.getOrElse { buildDefaultCategoryDescriptors() }
        }

        private fun encodeActiveRoundDraft(round: ActiveRoundState): String {
            val answersObj = JSONObject()
            round.answers.forEach { (cat, value) ->
                if (value.isNotBlank()) answersObj.put(cat.id, value)
            }
            val catsArr = JSONArray()
            round.activeCategories.forEach { catsArr.put(it.id) }
            return JSONObject().apply {
                put("roundNumber", round.roundNumber)
                put("totalRounds", round.totalRounds)
                put("targetLetter", round.targetLetter)
                put("secondaryTargetLetter", round.secondaryTargetLetter.orEmpty())
                put("totalDurationSeconds", round.totalDurationSeconds)
                put("remainingSeconds", round.remainingSeconds)
                put("gameVariant", round.gameVariant.name)
                put("selectedRefereeId", round.selectedRefereeId)
                put("isDailyChallenge", round.isDailyChallenge)
                put("dailyDateKey", round.dailyDateKey)
                put("activeCategories", catsArr)
                put("answers", answersObj)
            }.toString()
        }

        private fun encodeDailyCompletions(map: Map<String, DailyChallengeSubmission>): String {
            val root = JSONObject()
            // Retain last 30 days cleanly to keep DataStore compact
            map.entries.sortedByDescending { it.key }.take(30).forEach { (dateKey, item) ->
                val catArr = JSONArray()
                item.categoryIds.forEach { catArr.put(it) }
                root.put(
                    dateKey,
                    JSONObject().apply {
                        put("dateKey", item.dateKey)
                        put("targetLetter", item.targetLetter)
                        put("categoryIds", catArr)
                        put("score", item.score)
                        put("validCount", item.validCount)
                        put("elapsedSeconds", item.elapsedSeconds)
                        put("completedAtMs", item.completedAtMs)
                        put("syncedToCloud", item.syncedToCloud)
                    }
                )
            }
            return root.toString()
        }

        private fun decodeDailyCompletions(raw: String?): Map<String, DailyChallengeSubmission> {
            if (raw.isNullOrBlank()) return emptyMap()
            return runCatching {
                val root = JSONObject(raw)
                buildMap {
                    val keys = root.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        val obj = root.getJSONObject(key)
                        val catsArr = obj.optJSONArray("categoryIds")
                        val catIds = buildList {
                            if (catsArr != null) {
                                for (i in 0 until catsArr.length()) {
                                    add(catsArr.optString(i))
                                }
                            }
                        }
                        put(
                            key,
                            DailyChallengeSubmission(
                                dateKey = obj.optString("dateKey", key),
                                targetLetter = obj.optString("targetLetter"),
                                categoryIds = catIds,
                                score = obj.optInt("score"),
                                validCount = obj.optInt("validCount"),
                                elapsedSeconds = obj.optInt("elapsedSeconds"),
                                completedAtMs = obj.optLong("completedAtMs"),
                                syncedToCloud = obj.optBoolean("syncedToCloud", false),
                            )
                        )
                    }
                }
            }.getOrDefault(emptyMap())
        }

        private fun encodeLeaderboardEntries(entries: List<DailyLeaderboardEntry>): String {
            val arr = JSONArray()
            entries.forEach { entry ->
                arr.put(
                    JSONObject().apply {
                        put("userId", entry.userId)
                        put("displayName", entry.displayName)
                        put("avatarId", entry.avatar.name)
                        put("photoUrl", entry.photoUrl)
                        put("dateKey", entry.dateKey)
                        put("targetLetter", entry.targetLetter)
                        put("score", entry.score)
                        put("validCount", entry.validCount)
                        put("elapsedSeconds", entry.elapsedSeconds)
                        put("rank", entry.rank)
                        put("updatedAtMs", entry.updatedAtMs)
                        put("isLocalPending", entry.isLocalPending)
                    }
                )
            }
            return arr.toString()
        }

        private fun decodeLeaderboardEntries(raw: String?): List<DailyLeaderboardEntry> {
            if (raw.isNullOrBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(raw)
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val avatar = runCatching {
                            PlayerAvatar.valueOf(obj.optString("avatarId", PlayerAvatar.PEN_MASTER.name))
                        }.getOrDefault(PlayerAvatar.PEN_MASTER)
                        add(
                            DailyLeaderboardEntry(
                                userId = obj.optString("userId"),
                                displayName = obj.optString("displayName"),
                                avatar = avatar,
                                photoUrl = obj.optString("photoUrl"),
                                dateKey = obj.optString("dateKey"),
                                targetLetter = obj.optString("targetLetter"),
                                score = obj.optInt("score"),
                                validCount = obj.optInt("validCount"),
                                elapsedSeconds = obj.optInt("elapsedSeconds"),
                                rank = obj.optInt("rank"),
                                updatedAtMs = obj.optLong("updatedAtMs"),
                                isLocalPending = obj.optBoolean("isLocalPending", false),
                            )
                        )
                    }
                }
            }.getOrDefault(emptyList())
        }
    }
}
