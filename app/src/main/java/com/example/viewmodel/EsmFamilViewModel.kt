package com.example.viewmodel

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.ai.AiJsonCodec
import com.example.ai.AiJsonCodec.optString
import com.example.ai.GeminiJudgeUiState
import com.example.ai.GeminiTextAssistUiState
import com.example.ai.GeminiWordFinderUiState
import com.example.ai.UnifiedAiRepository
import com.example.audio.SoundManager
import com.example.data.CustomFontManager
import com.example.data.DailyChallengeEngine
import com.example.data.LocalAccountAuthManager
import com.example.data.LocalAccountRecord
import com.example.data.LocalAccountUiState
import com.example.data.OtpDeliveryChannel
import com.example.data.PendingTwoFactorChallenge
import com.example.data.PlayerReportAnalyzer
import com.example.data.ProfilePhotoHelper
import com.example.data.RegistrationValidationResult
import com.example.data.RoundEvaluator
import com.example.data.SettingsRepository
import com.example.data.VariantTextHelper
import com.example.data.WordBank
import com.example.games.PlayGamesManager
import com.example.games.PlayGamesState
import com.example.games.PlayInAppUpdateManager
import com.example.games.PlayInAppUpdateState
import com.example.model.AchievementDefinition
import com.example.model.AchievementProgress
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
import com.example.model.OpenAiModelPreset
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
import com.example.model.ChangelogBatch
import com.example.model.DailyChallengeSubmission
import com.example.model.DailyPromoTier
import com.example.model.DailyChallengeUiState
import com.example.model.DailyLeaderboardEntry
import com.example.model.DiscoveredPeer
import com.example.model.EconomyAndEnergyEngine
import com.example.model.EnergyPurchaseStatus
import com.example.model.EnergyState
import com.example.model.FontScalePreset
import com.example.model.GameCharacterCatalog
import com.example.model.GameMode
import com.example.model.GameSettings
import com.example.model.GameVariant
import com.example.model.GraphicsQuality
import com.example.model.HeartPurchaseStatus
import com.example.model.LetterPickMode
import com.example.model.LocalCacheStatus
import com.example.model.LocalConnectionStatus
import com.example.model.LocalLobbyState
import com.example.model.LocalRole
import com.example.model.LocalTransportType
import com.example.model.MatchOutcome
import com.example.model.MatchSummary
import com.example.model.MultiplayerParticipant
import com.example.model.MusicTrack
import com.example.model.OnlineLobbyState
import com.example.model.OnlineRoomStatus
import com.example.model.PERSIAN_ALPHABET
import com.example.model.POPULAR_LETTERS
import com.example.model.PersianHumorAndPersonaEngine
import com.example.model.PersianTextHelper
import com.example.model.PersonaProfile
import com.example.model.PlayerAnalyticsState
import com.example.model.PlayerAvatar
import com.example.model.PlayerGender
import com.example.model.PromoCodeRedeemResult
import com.example.model.PromoCodeRedeemStatus
import com.example.model.REFEREE_AUTO
import com.example.model.REFEREE_SELF
import com.example.model.RoundResult
import com.example.model.SoundEffectPack
import com.example.model.ThemeMode
import com.example.network.LocalProfileSnapshot
import com.example.network.LocalSyncManager
import com.example.network.SyncMessage
import com.example.online.DailyChallengeRepository
import com.example.online.FirebaseAuthHelper
import com.example.online.GoogleSignInOutcome
import com.example.online.OnlinePlayerEntryDoc
import com.example.online.OnlineRoomDoc
import com.example.online.OnlineRoomRepository
import com.example.ui.localization.tr
import com.example.ui.localization.trTone
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

sealed interface GitHubReleaseCheckState {
    data object Idle : GitHubReleaseCheckState
    data object Checking : GitHubReleaseCheckState
    data class UpToDate(
        val currentVersion: String,
        val latestTag: String,
        val htmlUrl: String,
        val noPublishedReleaseYet: Boolean = false,
    ) : GitHubReleaseCheckState
    data class UpdateAvailable(val currentVersion: String, val latestTag: String, val htmlUrl: String, val releaseNotes: String) : GitHubReleaseCheckState
    data class Error(val message: String) : GitHubReleaseCheckState
}

data class WelcomeSpeechEvent(
    val id: Long,
    val rawName: String,
    val localizedName: String,
    val spokenMessage: String,
    val forceReplay: Boolean = false,
)

class EsmFamilViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SettingsRepository(application)
    val soundManager = SoundManager(application)
    private val playGamesManager = PlayGamesManager()
    private val playInAppUpdateManager = PlayInAppUpdateManager(application)
    private val authHelper: FirebaseAuthHelper by lazy { FirebaseAuthHelper(getApplication()) }
    private val onlineRepository: OnlineRoomRepository by lazy { OnlineRoomRepository(getApplication()) }
    private val dailyRepository: DailyChallengeRepository by lazy { DailyChallengeRepository(getApplication()) }
    private val geminiRepository by lazy { UnifiedAiRepository() }

    val settings: StateFlow<GameSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, GameSettings())

    val stats: StateFlow<AppStats> = repository.statsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppStats())

    val energyState: StateFlow<EnergyState> = repository.energyStateFlow
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            EconomyAndEnergyEngine.normalizeEnergyForDate(EnergyState()),
        )

    val dailyPromoClaimedIds: StateFlow<Set<String>> = repository.dailyPromoClaimedIdsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val redeemedPromoCodes: StateFlow<Set<String>> = repository.redeemedPromoCodesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    private val _promoRedeemState = MutableStateFlow<PromoCodeRedeemResult?>(null)
    val promoRedeemState: StateFlow<PromoCodeRedeemResult?> = _promoRedeemState.asStateFlow()

    val analytics: StateFlow<PlayerAnalyticsState> = repository.analyticsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, PlayerAnalyticsState())

    val cachedCategories: StateFlow<List<CachedCategoryDescriptor>> = repository.cachedCategoriesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, SettingsRepository.buildDefaultCategoryDescriptors())

    val localCacheStatus: StateFlow<LocalCacheStatus> = repository.localCacheStatusFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, LocalCacheStatus())

    val achievementTracker: StateFlow<AchievementTrackerState> = repository.achievementTrackerFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AchievementTrackerState())

    val achievementsProgress: StateFlow<List<AchievementProgress>> = combine(
        stats,
        achievementTracker,
    ) { currentStats, tracker ->
        AchievementsCatalog.evaluateProgress(currentStats, tracker)
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        AchievementsCatalog.evaluateProgress(AppStats(), AchievementTrackerState()),
    )

    val playGamesState: StateFlow<PlayGamesState> = playGamesManager.state

    val playInAppUpdateState: StateFlow<PlayInAppUpdateState> = playInAppUpdateManager.state

    private val localSyncManager = LocalSyncManager(
        context = application,
        scope = viewModelScope,
        localProfileProvider = {
            val currentStats = stats.value
            LocalProfileSnapshot(
                playerName = currentStats.playerName,
                avatar = currentStats.avatar,
                photoBase64 = currentStats.customPhotoBase64,
                photoUrl = currentStats.googlePhotoUrl,
            )
        },
    )

    val localLobbyState: StateFlow<LocalLobbyState> = localSyncManager.lobbyState

    private val _onlineLobbyState = MutableStateFlow(OnlineLobbyState())
    val onlineLobbyState: StateFlow<OnlineLobbyState> = _onlineLobbyState.asStateFlow()

    private val _dailyRemoteEntries = MutableStateFlow<List<DailyLeaderboardEntry>>(emptyList())
    private val _isLoadingDailyLeaderboard = MutableStateFlow(false)

    private val _geminiWordFinderState = MutableStateFlow<GeminiWordFinderUiState>(GeminiWordFinderUiState.Idle)
    val geminiWordFinderState: StateFlow<GeminiWordFinderUiState> = _geminiWordFinderState.asStateFlow()

    private val _geminiJudgeState = MutableStateFlow<GeminiJudgeUiState>(GeminiJudgeUiState.Idle)
    val geminiJudgeState: StateFlow<GeminiJudgeUiState> = _geminiJudgeState.asStateFlow()

    private val _geminiReportCoachState = MutableStateFlow<GeminiTextAssistUiState>(GeminiTextAssistUiState.Idle)
    val geminiReportCoachState: StateFlow<GeminiTextAssistUiState> = _geminiReportCoachState.asStateFlow()

    private val _geminiGuideState = MutableStateFlow<GeminiTextAssistUiState>(GeminiTextAssistUiState.Idle)
    val geminiGuideState: StateFlow<GeminiTextAssistUiState> = _geminiGuideState.asStateFlow()

    private val _geminiSettingsState = MutableStateFlow<GeminiTextAssistUiState>(GeminiTextAssistUiState.Idle)
    val geminiSettingsState: StateFlow<GeminiTextAssistUiState> = _geminiSettingsState.asStateFlow()

    private val _geminiSoloHelperState = MutableStateFlow<GeminiTextAssistUiState>(GeminiTextAssistUiState.Idle)
    val geminiSoloHelperState: StateFlow<GeminiTextAssistUiState> = _geminiSoloHelperState.asStateFlow()

    private val _aboutFeaturesAiState = MutableStateFlow<GeminiTextAssistUiState>(GeminiTextAssistUiState.Idle)
    val aboutFeaturesAiState: StateFlow<GeminiTextAssistUiState> = _aboutFeaturesAiState.asStateFlow()

    private val _aboutChangelogAiState = MutableStateFlow<GeminiTextAssistUiState>(GeminiTextAssistUiState.Idle)
    val aboutChangelogAiState: StateFlow<GeminiTextAssistUiState> = _aboutChangelogAiState.asStateFlow()

    private val _aboutChangelogBatchAiStates = MutableStateFlow<Map<String, GeminiTextAssistUiState>>(emptyMap())
    val aboutChangelogBatchAiStates: StateFlow<Map<String, GeminiTextAssistUiState>> =
        _aboutChangelogBatchAiStates.asStateFlow()

    private val _aboutPrivacyAiState = MutableStateFlow<GeminiTextAssistUiState>(GeminiTextAssistUiState.Idle)
    val aboutPrivacyAiState: StateFlow<GeminiTextAssistUiState> = _aboutPrivacyAiState.asStateFlow()

    private val _guideTranslateState = MutableStateFlow<GeminiTextAssistUiState>(GeminiTextAssistUiState.Idle)
    val guideTranslateState: StateFlow<GeminiTextAssistUiState> = _guideTranslateState.asStateFlow()

    private val _gitHubReleaseCheckState = MutableStateFlow<GitHubReleaseCheckState>(GitHubReleaseCheckState.Idle)
    val gitHubReleaseCheckState: StateFlow<GitHubReleaseCheckState> = _gitHubReleaseCheckState.asStateFlow()

    private val _unbeatableBotAnswers = MutableStateFlow<Map<Category, String>>(emptyMap())
    private val _isUnbeatableBotGenerating = MutableStateFlow(false)
    val isUnbeatableBotGenerating: StateFlow<Boolean> = _isUnbeatableBotGenerating.asStateFlow()

    private val _showTiredEnergyDialog = MutableStateFlow(false)
    val showTiredEnergyDialog: StateFlow<Boolean> = _showTiredEnergyDialog.asStateFlow()

    private val _showHeartShopDialog = MutableStateFlow(false)
    val showHeartShopDialog: StateFlow<Boolean> = _showHeartShopDialog.asStateFlow()

    private val localAccountsFlow: StateFlow<List<LocalAccountRecord>> = repository.localAccountsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    private val activeLocalUsernameFlow: StateFlow<String> = repository.activeLocalUsernameFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")
    private val _pendingTwoFactorChallenge = MutableStateFlow<PendingTwoFactorChallenge?>(null)
    private val _localAuthError = MutableStateFlow<String?>(null)
    private val _localAuthInfo = MutableStateFlow<String?>(null)

    val localAuthUiState: StateFlow<LocalAccountUiState> = combine(
        localAccountsFlow,
        activeLocalUsernameFlow,
        _pendingTwoFactorChallenge,
        _localAuthError,
        _localAuthInfo,
    ) { accounts, activeUsername, pending, error, info ->
        val signedIn = activeUsername.takeIf { it.isNotBlank() }?.let { active ->
            accounts.firstOrNull { it.normalizedUsername == active.trim().lowercase() }
        }
        LocalAccountUiState(
            signedInAccount = signedIn,
            pendingTwoFactor = pending,
            registeredAccountsCount = accounts.size,
            authError = error,
            infoMessage = info,
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, LocalAccountUiState())

    private var geminiWordJob: Job? = null
    private var geminiJudgeJob: Job? = null
    private var geminiReportCoachJob: Job? = null
    private var geminiGuideJob: Job? = null
    private var geminiSettingsJob: Job? = null
    private var geminiSoloHelperJob: Job? = null
    private var aboutFeaturesAiJob: Job? = null
    private var aboutChangelogAiJob: Job? = null
    private val aboutChangelogBatchAiJobs = mutableMapOf<String, Job>()
    private var aboutPrivacyAiJob: Job? = null
    private var guideTranslateJob: Job? = null
    private var unbeatableBotJob: Job? = null
    private var welcomeGreetingJob: Job? = null
    private var hasTriggeredStartupWelcome = false
    private var welcomeEventCounter = 0L
    private val localizedNameCache = mutableMapOf<String, String>()

    private val _localizedWelcomeName = MutableStateFlow("")
    val localizedWelcomeName: StateFlow<String> = _localizedWelcomeName.asStateFlow()

    private val _welcomeSpeechEvent = MutableStateFlow<WelcomeSpeechEvent?>(null)
    val welcomeSpeechEvent: StateFlow<WelcomeSpeechEvent?> = _welcomeSpeechEvent.asStateFlow()

    private val _isSubmittingDailyScore = MutableStateFlow(false)
    private val _isDailyOfflineFallback = MutableStateFlow(false)
    private val _dailyLeaderboardError = MutableStateFlow<String?>(null)

    private data class DailyRemoteSyncState(
        val entries: List<DailyLeaderboardEntry>,
        val isLoading: Boolean,
        val isSubmitting: Boolean,
        val isOfflineFallback: Boolean,
        val error: String?,
    )

    private val dailyRemoteStateFlow = combine(
        _dailyRemoteEntries,
        _isLoadingDailyLeaderboard,
        _isSubmittingDailyScore,
        _isDailyOfflineFallback,
        _dailyLeaderboardError,
    ) { entries, loading, submitting, offlineFallback, error ->
        DailyRemoteSyncState(entries, loading, submitting, offlineFallback, error)
    }

    val dailyChallengeState: StateFlow<DailyChallengeUiState> = combine(
        repository.dailyCompletionsFlow,
        repository.cachedDailyLeaderboardFlow,
        stats,
        _onlineLobbyState,
        dailyRemoteStateFlow,
    ) { completions, cachedTuple, currentStats, onlineState, remote ->
        val todayKey = DailyChallengeEngine.todayUtcDateKey()
        val spec = DailyChallengeEngine.generateForDate(todayKey)
        val localSub = completions[todayKey]
        val effectiveEntries = if (remote.entries.isNotEmpty()) {
            remote.entries
        } else {
            cachedTuple.second.takeIf { cachedTuple.first == todayKey }.orEmpty()
        }
        val localUid = onlineState.uid.ifBlank { currentStats.googleUid }
        val (merged, rank) = DailyChallengeEngine.mergeAndRankLeaderboard(
            remoteOrCachedEntries = effectiveEntries,
            localSubmission = localSub,
            localUserId = localUid,
            localStats = currentStats,
        )
        DailyChallengeUiState(
            spec = spec,
            localSubmission = localSub,
            leaderboard = merged,
            globalRank = rank,
            totalParticipants = merged.size,
            isLoadingLeaderboard = remote.isLoading,
            isSubmittingScore = remote.isSubmitting,
            isOfflineFallback = remote.isOfflineFallback,
            leaderboardError = remote.error,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        DailyChallengeUiState(spec = DailyChallengeEngine.generateForDate()),
    )

    private val _selectedGameMode = MutableStateFlow(GameMode.AI)
    val selectedGameMode: StateFlow<GameMode> = _selectedGameMode.asStateFlow()

    private val _activeRound = MutableStateFlow<ActiveRoundState?>(null)
    val activeRound: StateFlow<ActiveRoundState?> = _activeRound.asStateFlow()

    private val _currentRoundResult = MutableStateFlow<RoundResult?>(null)
    val currentRoundResult: StateFlow<RoundResult?> = _currentRoundResult.asStateFlow()

    private val _completedRounds = MutableStateFlow<List<RoundResult>>(emptyList())
    val completedRounds: StateFlow<List<RoundResult>> = _completedRounds.asStateFlow()

    private val _matchSummary = MutableStateFlow<MatchSummary?>(null)
    val matchSummary: StateFlow<MatchSummary?> = _matchSummary.asStateFlow()

    private val _syncNotice = MutableStateFlow<String?>(null)
    val syncNotice: StateFlow<String?> = _syncNotice.asStateFlow()

    private var timerJob: Job? = null
    private var draftSaveJob: Job? = null
    private var localGraceJob: Job? = null
    private var onlineGraceJob: Job? = null
    private var onlineObserverJob: Job? = null
    private var lastObservedOnlineRoom: OnlineRoomDoc? = null

    private var matchStatsRecorded = false
    private var activeMatchTotalRounds = 3
    private var activeRoundStartedAtMs = 0L

    // Local multiplayer synchronization buffers keyed by round number
    private var pendingLocalRound: ActiveRoundState? = null
    private val pendingLocalSubmissionsByRound = mutableMapOf<Int, MutableMap<String, Map<Category, String>>>()
    private val completedLocalSubmissionsByRound = mutableMapOf<Int, Map<String, Map<Category, String>>>()
    private val completedLocalParticipantsByRound = mutableMapOf<Int, List<MultiplayerParticipant>>()
    private val localVerdictsByRound = mutableMapOf<Int, MutableMap<String, Boolean>>()
    private val localPeerStoppedRounds = mutableSetOf<Int>()
    private var localLastStopNoticeRound = -1

    // Online tracking buffers
    private var onlineLastStopNoticeRound = -1
    private var onlineTransitionedResultRound = -1

    init {
        viewModelScope.launch {
            repository.ensureCategoriesCached()
        }
        viewModelScope.launch {
            settings.collect { current ->
                soundManager.setSoundEnabled(current.soundEnabled)
                soundManager.setSoundEffectPack(current.soundEffectPack)
                soundManager.setMusicTrack(current.musicTrack)
                soundManager.setMusicEnabled(current.musicEnabled)
                soundManager.setMusicVolume(current.musicVolume)
                soundManager.setSfxVolume(current.sfxVolume)
            }
        }
        viewModelScope.launch {
            localSyncManager.incomingMessages.collect { message ->
                handleIncomingSyncMessage(message)
            }
        }
        viewModelScope.launch {
            val savedStats = repository.statsFlow.first()
            val effectiveStartupName = if (savedStats.googleUid.isNotBlank() || authHelper.currentSignedInProfile() != null) {
                restoreFirebaseGoogleSession(savedStats)
            } else {
                refreshDailyLeaderboard(showLoading = false)
                savedStats.playerName
            }
            triggerWelcomeGreeting(rawName = effectiveStartupName, forceReplay = false)
        }
        viewModelScope.launch {
            repository.tickEnergyRecoveryIfDue()
            while (true) {
                delay(1_000L)
                val current = energyState.value
                val nowMs = System.currentTimeMillis()
                val due = (current.currentEnergy < current.maxEnergy && current.nextRecoveryAtMs in 1L..nowMs) ||
                    (current.lastResetDateKey.isNotEmpty() && current.lastResetDateKey != EconomyAndEnergyEngine.localTodayDateKey(nowMs))
                if (due) {
                    repository.tickEnergyRecoveryIfDue()
                }
            }
        }
    }

    private suspend fun restoreFirebaseGoogleSession(savedStats: AppStats = stats.value): String {
        val currentUser = authHelper.currentSignedInProfile()
        if (currentUser != null) {
            val resolvedEmail = currentUser.email.ifBlank { savedStats.googleEmail }
            val resolvedPhoto = currentUser.photoUrl.ifBlank { savedStats.googlePhotoUrl }
            val resolvedName = currentUser.displayName.ifBlank { savedStats.playerName }
            repository.updateGoogleAccount(
                uid = currentUser.uid,
                displayName = resolvedName,
                email = resolvedEmail,
                photoUrl = resolvedPhoto,
            )
            val updatedPlayerName = repository.statsFlow.first().playerName
            _onlineLobbyState.update {
                it.copy(
                    isSignedIn = true,
                    uid = currentUser.uid,
                    email = resolvedEmail,
                    displayName = resolvedName,
                    photoUrl = resolvedPhoto,
                )
            }
            // Start welcome greeting promptly without waiting for remote leaderboard/profile network round-trips
            triggerWelcomeGreeting(rawName = updatedPlayerName, forceReplay = false)
            onlineRepository.fetchUserProfile(currentUser.uid).onSuccess { remoteProfile ->
                if (remoteProfile != null) {
                    repository.mergeRemoteProfileProgress(
                        remoteWins = remoteProfile.totalWins,
                        remoteCareerScore = remoteProfile.totalCareerScore,
                    )
                }
            }
            syncPendingOfflineProgressInternal(showNotice = false)
            refreshDailyLeaderboard(showLoading = false)
            return updatedPlayerName
        }
        return savedStats.playerName
    }

    fun consumeWelcomeSpeech(eventId: Long) {
        if (_welcomeSpeechEvent.value?.id == eventId) {
            _welcomeSpeechEvent.value = null
        }
    }

    fun replayWelcomeGreeting() {
        soundManager.playTap()
        val currentName = stats.value.playerName
        triggerWelcomeGreeting(rawName = currentName, forceReplay = true, showNoticeOnComplete = true)
    }

    private fun triggerWelcomeGreeting(
        rawName: String,
        forceReplay: Boolean,
        showNoticeOnComplete: Boolean = false,
    ) {
        if (!forceReplay && hasTriggeredStartupWelcome) return
        hasTriggeredStartupWelcome = true
        welcomeGreetingJob?.cancel()
        welcomeGreetingJob = viewModelScope.launch {
            val currentSettings = repository.settingsFlow.first()
            val cleanRaw = rawName.trim().ifBlank { "بازیکن" }
            val localBaseline = VariantTextHelper.localizePlayerNameLocally(cleanRaw)
            _localizedWelcomeName.value = localBaseline

            val resolvedName = if (VariantTextHelper.needsAiNameLocalization(cleanRaw) && currentSettings.aiEnabled) {
                val cacheKey = "$cleanRaw|${currentSettings.aiProvider.name}"
                localizedNameCache[cacheKey] ?: geminiRepository.localizePlayerNameToPersian(
                    rawName = cleanRaw,
                    finglishBaseline = localBaseline,
                    language = currentSettings.language,
                    aiSettings = currentSettings,
                ).getOrNull()?.takeIf { it.isNotBlank() }?.also { aiName ->
                    localizedNameCache[cacheKey] = aiName
                } ?: localBaseline
            } else {
                localBaseline
            }

            _localizedWelcomeName.value = resolvedName
            val spokenMessage = VariantTextHelper.buildWelcomeGreetingMessage(
                localizedName = resolvedName,
                language = currentSettings.language,
            )
            if (showNoticeOnComplete) {
                _syncNotice.value = spokenMessage
            }
            welcomeEventCounter += 1L
            _welcomeSpeechEvent.value = WelcomeSpeechEvent(
                id = welcomeEventCounter,
                rawName = cleanRaw,
                localizedName = resolvedName,
                spokenMessage = spokenMessage,
                forceReplay = forceReplay,
            )
        }
    }

    fun clearSyncNotice() {
        _syncNotice.value = null
    }

    // --- Google Sign-In & Profile Photo Management ---

    fun signInWithGoogle(activityContext: Context, applyProfileFromGoogle: Boolean = false) {
        soundManager.playTap()
        _onlineLobbyState.update { it.copy(isAuthenticating = true, errorMessage = null) }
        viewModelScope.launch {
            when (val outcome = authHelper.signInWithGoogle(activityContext)) {
                is GoogleSignInOutcome.Success -> {
                    val p = outcome.profile
                    if (applyProfileFromGoogle) {
                        repository.applyGoogleProfileOverwrite(
                            uid = p.uid,
                            displayName = p.displayName,
                            email = p.email,
                            photoUrl = p.photoUrl,
                            gender = p.gender,
                            birthDateJalali = p.birthDateJalali,
                            ageYears = p.ageYears,
                        )
                    } else {
                        repository.updateGoogleAccount(
                            uid = p.uid,
                            displayName = p.displayName,
                            email = p.email,
                            photoUrl = p.photoUrl,
                            gender = p.gender,
                            birthDateJalali = p.birthDateJalali,
                            ageYears = p.ageYears,
                        )
                    }
                    val signedInName = repository.statsFlow.first().playerName
                        .takeUnless { it.isBlank() || it == "بازیکن" || it == "Player" }
                        ?: p.displayName.ifBlank { "بازیکن" }
                    triggerWelcomeGreeting(rawName = signedInName, forceReplay = true)
                    _onlineLobbyState.update {
                        it.copy(
                            isSignedIn = true,
                            isAuthenticating = false,
                            uid = p.uid,
                            email = p.email,
                            displayName = p.displayName,
                            photoUrl = p.photoUrl,
                            errorMessage = null,
                        )
                    }
                    onlineRepository.fetchUserProfile(p.uid).onSuccess { remoteProfile ->
                        if (remoteProfile != null) {
                            repository.mergeRemoteProfileProgress(
                                remoteWins = remoteProfile.totalWins,
                                remoteCareerScore = remoteProfile.totalCareerScore,
                            )
                        }
                    }
                    syncPendingOfflineProgressInternal(showNotice = false)
                    refreshDailyLeaderboard(showLoading = false)
                    localSyncManager.refreshLocalProfileInRoster()
                    syncOnlineRoomEntryIfJoined()
                    val lang = settings.value.language
                    val voc = PersianHumorAndPersonaEngine.vocative(currentPersona(), lang)
                    _syncNotice.value = if (voc != null) {
                        trTone(
                            lang,
                            "$voc، ورود با حساب گوگل و همگام‌سازی پیشرفت انجام شد.",
                            "ایول $voc! گوگلت وصل شد و کلِ پیشرفتت سیو شد! 🎉",
                            "$voc, signed in with Google and synced progress.",
                        )
                    } else {
                        trTone(
                            lang,
                            "ورود با حساب گوگل و همگام‌سازی پیشرفت انجام شد.",
                            "وصل شد به گوگل و همه‌چی سیو شد! 🎉",
                            "Signed in with Google and synced progress.",
                        )
                    }
                }
                is GoogleSignInOutcome.Cancelled -> {
                    _onlineLobbyState.update { it.copy(isAuthenticating = false) }
                }
                is GoogleSignInOutcome.Error -> {
                    _onlineLobbyState.update {
                        it.copy(isAuthenticating = false, errorMessage = outcome.message)
                    }
                    _syncNotice.value = outcome.message
                }
            }
        }
    }

    fun applyGoogleProfileDetails(activityContext: Context? = null) {
        soundManager.playTap()
        val current = stats.value
        val online = _onlineLobbyState.value
        val firebaseUser = authHelper.currentSignedInProfile()
        if (!current.isGoogleSignedIn && !online.isSignedIn && firebaseUser == null) return
        viewModelScope.launch {
            val uid = online.uid.ifBlank { current.googleUid.ifBlank { firebaseUser?.uid.orEmpty() } }
            val name = online.displayName.ifBlank { firebaseUser?.displayName.orEmpty() }.ifBlank { current.playerName }
            val email = online.email.ifBlank { current.googleEmail.ifBlank { firebaseUser?.email.orEmpty() } }
            val photoUrl = firebaseUser?.photoUrl?.takeIf { it.isNotBlank() }
                ?: online.photoUrl.ifBlank { current.googlePhotoUrl }
            repository.applyGoogleProfileOverwrite(uid, name, email, photoUrl)
            if (photoUrl.isNotBlank()) {
                repository.updateCustomPhoto("")
            }
            triggerWelcomeGreeting(rawName = name, forceReplay = true)
            val latest = stats.value
            if (uid.isNotBlank()) {
                onlineRepository.syncUserProfile(
                    uid = uid,
                    displayName = name,
                    email = email,
                    photoUrl = photoUrl,
                    customPhotoBase64 = latest.customPhotoBase64,
                    avatar = latest.avatar,
                    totalWins = latest.totalWins,
                    totalCareerScore = latest.totalCareerScore,
                )
            }
            localSyncManager.refreshLocalProfileInRoster()
            syncOnlineRoomEntryIfJoined()
            _syncNotice.value = trTone(
                settings.value.language,
                "نام، عکس و مشخصات حساب گوگل روی پروفایل اعمال شد.",
                "تیپ و اسم گوگلت نشست رو پروفایل! 😎",
                "Google profile details applied.",
            )
        }
    }

    fun signOutGoogle() {
        soundManager.playTap()
        viewModelScope.launch {
            val roomCode = _onlineLobbyState.value.roomCode
            val uid = _onlineLobbyState.value.uid
            if (roomCode.isNotBlank() && uid.isNotBlank()) {
                onlineObserverJob?.cancel()
                onlineRepository.leaveRoom(roomCode, uid)
            }
            authHelper.signOut()
            repository.clearGoogleAccount()
            _onlineLobbyState.value = OnlineLobbyState()
            if (_activeRound.value?.gameMode == GameMode.ONLINE || _currentRoundResult.value?.gameMode == GameMode.ONLINE) {
                abandonActiveGame()
            }
            _syncNotice.value = trTone(
                settings.value.language,
                "از حساب گوگل خارج شدید.",
                "از گوگل اومدی بیرون؛ فعلاً مهمونِ مایی! 👋",
                "Signed out of Google.",
            )
        }
    }

    fun savePickedPhoto(uri: Uri) {
        soundManager.playTap()
        viewModelScope.launch {
            val encoded = withContext(Dispatchers.IO) {
                ProfilePhotoHelper.encodePickedPhotoToBase64(getApplication(), uri)
            }
            if (encoded.isNullOrBlank()) {
                _syncNotice.value = tr(
                    settings.value.language,
                    "خطا در پردازش تصویر انتخابی.",
                    "Could not process selected photo.",
                )
                return@launch
            }
            repository.updateCustomPhoto(encoded)
            val latest = stats.value
            if (latest.isGoogleSignedIn) {
                onlineRepository.syncUserProfile(
                    uid = latest.googleUid,
                    displayName = latest.playerName,
                    email = latest.googleEmail,
                    photoUrl = latest.googlePhotoUrl,
                    customPhotoBase64 = encoded,
                    avatar = latest.avatar,
                    totalWins = latest.totalWins,
                    totalCareerScore = latest.totalCareerScore,
                )
            }
            localSyncManager.refreshLocalProfileInRoster()
            syncOnlineRoomEntryIfJoined()
            _syncNotice.value = tr(
                settings.value.language,
                "عکس پروفایل ذخیره شد و در بازی شبکه و آنلاین نمایش داده می‌شود.",
                "Profile photo saved and synced to LAN & Online games.",
            )
        }
    }

    fun clearCustomPhoto() {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateCustomPhoto("")
            val latest = stats.value
            if (latest.isGoogleSignedIn) {
                onlineRepository.syncUserProfile(
                    uid = latest.googleUid,
                    displayName = latest.playerName,
                    email = latest.googleEmail,
                    photoUrl = latest.googlePhotoUrl,
                    customPhotoBase64 = "",
                    avatar = latest.avatar,
                    totalWins = latest.totalWins,
                    totalCareerScore = latest.totalCareerScore,
                )
            }
            localSyncManager.refreshLocalProfileInRoster()
            syncOnlineRoomEntryIfJoined()
        }
    }

    // --- Local Username/Password + 2FA Account Management ---

    fun clearLocalAuthMessages() {
        _localAuthError.value = null
        _localAuthInfo.value = null
    }

    fun registerLocalAccount(
        username: String,
        password: String,
        email: String,
        mobile: String,
        twoFactorEnabled: Boolean = true,
    ) {
        soundManager.playTap()
        val lang = settings.value.language
        val currentAccounts = localAccountsFlow.value
        when (
            val validation = LocalAccountAuthManager.validateRegistration(
                usernameRaw = username,
                passwordRaw = password,
                emailRaw = email,
                mobileRaw = mobile,
                existingAccounts = currentAccounts,
            )
        ) {
            is RegistrationValidationResult.Invalid -> {
                _localAuthError.value = LocalAccountAuthManager.pickLocalized(
                    lang,
                    validation.messageFa,
                    validation.messageSlangFa,
                    validation.messageEn,
                )
                _localAuthInfo.value = null
            }
            is RegistrationValidationResult.Valid -> {
                val newAccount = LocalAccountAuthManager.createAccountRecord(
                    username = validation.cleanUsername,
                    password = password,
                    email = validation.cleanEmail,
                    mobile = validation.cleanMobile,
                    twoFactorEnabled = twoFactorEnabled,
                ).copy(preferredOtpChannel = validation.preferredChannel)
                val updatedList = currentAccounts + newAccount
                viewModelScope.launch {
                    repository.saveLocalAccountsAndActiveUser(
                        accounts = updatedList,
                        activeUsername = newAccount.username,
                        applyUsernameToEmptyName = true,
                    )
                    val resolvedName = repository.statsFlow.first().playerName
                        .takeUnless { it.isBlank() || it == "بازیکن" || it == "Player" }
                        ?: newAccount.username
                    triggerWelcomeGreeting(rawName = resolvedName, forceReplay = true)
                    _pendingTwoFactorChallenge.value = null
                    _localAuthError.value = null
                    _localAuthInfo.value = LocalAccountAuthManager.pickLocalized(
                        lang,
                        "حساب «${newAccount.username}» با موفقیت ساخته شد و تایید دو مرحله‌ای فعال است.",
                        "ایول! اکانت «${newAccount.username}» ردیف شد و ورودت قفلِ دو مرحله‌ای شد 🔐",
                        "Account \"${newAccount.username}\" created and signed in with 2FA enabled.",
                    )
                }
            }
        }
    }

    fun loginWithUsernameAndPassword(
        username: String,
        password: String,
        preferredChannel: OtpDeliveryChannel? = null,
    ) {
        soundManager.playTap()
        val lang = settings.value.language
        val cleanUser = LocalAccountAuthManager.normalizeDigits(username).trim().lowercase()
        if (cleanUser.isBlank() || password.isEmpty()) {
            _localAuthError.value = LocalAccountAuthManager.pickLocalized(
                lang,
                "نام کاربری و رمز عبور را وارد کنید.",
                "نام کاربری و رمزتو خالی نذار رفیق!",
                "Enter both username and password.",
            )
            return
        }
        val accounts = localAccountsFlow.value
        val record = accounts.firstOrNull { it.normalizedUsername == cleanUser }
        if (record == null || !LocalAccountAuthManager.verifyPassword(password, record)) {
            _localAuthError.value = LocalAccountAuthManager.pickLocalized(
                lang,
                "نام کاربری یا رمز عبور نادرست است.",
                "نام کاربری یا رمزت غلطه؛ یه چک دیگه بکن!",
                "Incorrect username or password.",
            )
            return
        }
        if (record.twoFactorEnabled && record.availableChannels().isNotEmpty()) {
            val channel = preferredChannel?.takeIf { it in record.availableChannels() } ?: record.preferredOtpChannel
            val challenge = LocalAccountAuthManager.createTwoFactorChallenge(
                account = record,
                preferredChannel = channel,
            )
            _pendingTwoFactorChallenge.value = challenge
            _localAuthError.value = null
            _localAuthInfo.value = LocalAccountAuthManager.pickLocalized(
                lang,
                "کد ۶ رقمی تایید دو مرحله‌ای به ${challenge.codeSentToDisplay} ارسال شد.",
                "کد ۶ رقمی رفت رو ${challenge.codeSentToDisplay}! سریع بزن تو گوشش 🔐",
                "6-digit verification code sent to ${challenge.codeSentToDisplay}.",
            )
        } else {
            viewModelScope.launch {
                repository.saveLocalAccountsAndActiveUser(
                    accounts = accounts,
                    activeUsername = record.username,
                    applyUsernameToEmptyName = true,
                )
                val resolvedName = repository.statsFlow.first().playerName
                    .takeUnless { it.isBlank() || it == "بازیکن" || it == "Player" }
                    ?: record.username
                triggerWelcomeGreeting(rawName = resolvedName, forceReplay = true)
                _pendingTwoFactorChallenge.value = null
                _localAuthError.value = null
                _localAuthInfo.value = LocalAccountAuthManager.pickLocalized(
                    lang,
                    "خوش آمدید، ${record.username}!",
                    "خوش اومدی رفیق ${record.username}! 🎉",
                    "Welcome back, ${record.username}!",
                )
            }
        }
    }

    fun selectTwoFactorChannel(channel: OtpDeliveryChannel) {
        soundManager.playTap()
        val current = _pendingTwoFactorChallenge.value ?: return
        val record = localAccountsFlow.value.firstOrNull {
            it.normalizedUsername == current.username.trim().lowercase()
        } ?: return
        if (channel !in record.availableChannels()) return
        val lang = settings.value.language
        val updatedRecord = record.copy(preferredOtpChannel = channel)
        val updatedAccounts = localAccountsFlow.value.map {
            if (it.normalizedUsername == record.normalizedUsername) updatedRecord else it
        }
        val nextChallenge = LocalAccountAuthManager.createTwoFactorChallenge(
            account = updatedRecord,
            preferredChannel = channel,
        )
        _pendingTwoFactorChallenge.value = nextChallenge
        _localAuthError.value = null
        _localAuthInfo.value = LocalAccountAuthManager.pickLocalized(
            lang,
            "کد ۶ رقمی جدید از طریق ${channel.titleFa} به ${nextChallenge.codeSentToDisplay} ارسال شد.",
            "باشه، این دفعه کد ۶ رقمی رو فرستادم به ${channel.titleSlangFa} (${nextChallenge.codeSentToDisplay})!",
            "New 6-digit code sent via ${channel.titleEn} to ${nextChallenge.codeSentToDisplay}.",
        )
        viewModelScope.launch {
            repository.saveLocalAccountsAndActiveUser(updatedAccounts, activeUsername = null)
        }
    }

    fun resendTwoFactorCode() {
        val current = _pendingTwoFactorChallenge.value ?: return
        selectTwoFactorChannel(current.selectedChannel)
    }

    fun verifyTwoFactorCode(inputCode: String) {
        soundManager.playTap()
        val lang = settings.value.language
        val challenge = _pendingTwoFactorChallenge.value ?: return
        val normalized = LocalAccountAuthManager.normalizeDigits(inputCode).filter { it.isDigit() }
        if (normalized.length != 6) {
            _localAuthError.value = LocalAccountAuthManager.pickLocalized(
                lang,
                "لطفاً کد ۶ رقمی کامل را وارد کنید.",
                "کل ۶ رقم کد رو بنویس، نصفه قبول نیست!",
                "Please enter the full 6-digit code.",
            )
            return
        }
        val nowMs = System.currentTimeMillis()
        if (nowMs > challenge.expiresAtMs) {
            _localAuthError.value = LocalAccountAuthManager.pickLocalized(
                lang,
                "اعتبار کد به پایان رسیده است. روی «ارسال مجدد کد» بزنید.",
                "کد منقضی شد! دکمه ارسال مجدد رو بزن یه تازه‌ش بیاد.",
                "Verification code expired. Tap Resend Code.",
            )
            return
        }
        if (normalized != challenge.issuedCode) {
            val remaining = (challenge.attemptsRemaining - 1).coerceAtLeast(0)
            if (remaining <= 0) {
                _pendingTwoFactorChallenge.value = null
                _localAuthError.value = LocalAccountAuthManager.pickLocalized(
                    lang,
                    "تعداد تلاش‌های ناموفق بیش از حد شد. لطفاً دوباره وارد شوید.",
                    "خیلی اشتباه زدی! دوباره از اول رمزتو بزن.",
                    "Too many invalid attempts. Please sign in again.",
                )
            } else {
                _pendingTwoFactorChallenge.value = challenge.copy(attemptsRemaining = remaining)
                _localAuthError.value = LocalAccountAuthManager.pickLocalized(
                    lang,
                    "کد وارد شده صحیح نیست ($remaining تلاش باقی‌مانده).",
                    "کدت اشتباهه! حواستو جمع کن ($remaining بار دیگه وقت داری).",
                    "Invalid code ($remaining attempts remaining).",
                )
            }
            return
        }

        val accounts = localAccountsFlow.value
        val record = accounts.firstOrNull {
            it.normalizedUsername == challenge.username.trim().lowercase()
        }
        if (record == null) {
            _pendingTwoFactorChallenge.value = null
            return
        }
        viewModelScope.launch {
            repository.saveLocalAccountsAndActiveUser(
                accounts = accounts,
                activeUsername = record.username,
                applyUsernameToEmptyName = true,
            )
            val resolvedName = repository.statsFlow.first().playerName
                .takeUnless { it.isBlank() || it == "بازیکن" || it == "Player" }
                ?: record.username
            triggerWelcomeGreeting(rawName = resolvedName, forceReplay = true)
            _pendingTwoFactorChallenge.value = null
            _localAuthError.value = null
            _localAuthInfo.value = LocalAccountAuthManager.pickLocalized(
                lang,
                "تایید دو مرحله‌ای با موفقیت انجام شد. خوش آمدید، ${record.username}!",
                "حله! هویتت تایید شد و وارد حساب «${record.username}» شدی 🎉",
                "2FA verified! Signed in as ${record.username}.",
            )
        }
    }

    fun cancelTwoFactorChallenge() {
        soundManager.playTap()
        _pendingTwoFactorChallenge.value = null
        _localAuthError.value = null
        _localAuthInfo.value = null
    }

    fun setLocalAccountTwoFactorEnabled(enabled: Boolean) {
        soundManager.playTap()
        val signedIn = localAuthUiState.value.signedInAccount ?: return
        val updated = signedIn.copy(twoFactorEnabled = enabled)
        val updatedList = localAccountsFlow.value.map {
            if (it.normalizedUsername == signedIn.normalizedUsername) updated else it
        }
        viewModelScope.launch {
            repository.saveLocalAccountsAndActiveUser(updatedList, activeUsername = null)
        }
    }

    fun signOutLocalAccount() {
        soundManager.playTap()
        viewModelScope.launch {
            repository.setActiveLocalUsername("")
            _pendingTwoFactorChallenge.value = null
            _localAuthError.value = null
            _localAuthInfo.value = LocalAccountAuthManager.pickLocalized(
                settings.value.language,
                "از حساب کاربری خارج شدید.",
                "از اکانت اومدی بیرون!",
                "Signed out of username account.",
            )
        }
    }

    fun selectGameCharacterAvatar(heroId: String) {
        soundManager.playTap()
        val hero = GameCharacterCatalog.byId(heroId) ?: return
        viewModelScope.launch {
            repository.updateGameCharacterSelection(hero)
            val latest = stats.value
            if (latest.isGoogleSignedIn) {
                onlineRepository.syncUserProfile(
                    uid = latest.googleUid,
                    displayName = latest.playerName,
                    email = latest.googleEmail,
                    photoUrl = latest.googlePhotoUrl,
                    customPhotoBase64 = latest.customPhotoBase64,
                    avatar = hero.linkedAvatar,
                    totalWins = latest.totalWins,
                    totalCareerScore = latest.totalCareerScore,
                )
            }
            localSyncManager.refreshLocalProfileInRoster()
            syncOnlineRoomEntryIfJoined()
        }
    }

    private suspend fun syncOnlineRoomEntryIfJoined() {
        val online = _onlineLobbyState.value
        val room = lastObservedOnlineRoom ?: return
        if (online.roomCode.isBlank() || online.uid.isBlank() || room.status == "finished") return
        val existingEntry = room.players[online.uid] ?: return
        val latest = stats.value
        val updated = existingEntry.copy(
            name = latest.playerName.take(40).ifBlank { "بازیکن" },
            avatarId = latest.avatar.name,
            photoUrl = latest.googlePhotoUrl,
            customPhotoBase64 = latest.customPhotoBase64,
        )
        onlineRepository.updateOwnPlayerProfile(online.roomCode, updated)
    }

    // --- Play Games ---

    fun checkPlayGamesAuth(activity: Activity, force: Boolean = false) {
        if (!force && settings.value.playPassiveMode) return
        playGamesManager.checkSignInStatus(activity, settings.value.language, force = force)
    }

    fun signInPlayGames(activity: Activity) {
        soundManager.playTap()
        val unlockedIds = AchievementsCatalog.unlockedIds(stats.value, achievementTracker.value)
        playGamesManager.signIn(activity, unlockedIds, settings.value.language)
    }

    fun syncPlayGamesAchievements(activity: Activity) {
        soundManager.playTap()
        val unlockedIds = AchievementsCatalog.unlockedIds(stats.value, achievementTracker.value)
        playGamesManager.syncUnlockedAchievements(
            activity = activity,
            unlockedAchievementIds = unlockedIds,
            language = settings.value.language,
            showSuccessNotice = true,
        )
    }

    fun openPlayGamesUi(activity: Activity, onLaunchIntent: (Intent) -> Unit) {
        soundManager.playTap()
        val unlockedIds = AchievementsCatalog.unlockedIds(stats.value, achievementTracker.value)
        playGamesManager.openPlayGamesAchievementsUi(
            activity = activity,
            unlockedAchievementIds = unlockedIds,
            language = settings.value.language,
            onLaunchIntent = onLaunchIntent,
        )
    }

    fun clearPlayGamesStatus() {
        playGamesManager.clearStatusMessage()
    }

    // --- Mode, Variant & Referee Config ---

    fun setGameMode(mode: GameMode) {
        soundManager.playTap()
        _selectedGameMode.value = mode
    }

    fun setGameVariant(variant: GameVariant) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(gameVariant = variant) }
            syncOnlineConfigIfHost(variantOverride = variant)
        }
    }

    fun setSoloRefereeChoice(choice: String) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(soloRefereeChoice = choice) }
        }
    }

    fun setLocalReferee(playerId: String) {
        soundManager.playTap()
        localSyncManager.setSelectedReferee(playerId)
    }

    fun setOnlineReferee(playerId: String) {
        soundManager.playTap()
        val online = _onlineLobbyState.value
        val room = lastObservedOnlineRoom ?: return
        if (online.role != LocalRole.HOST || online.roomCode.isBlank()) return
        val normalized = if (playerId == REFEREE_AUTO || playerId in room.memberUids) playerId else REFEREE_AUTO
        val refereeName = if (normalized == REFEREE_AUTO) {
            ""
        } else {
            room.players[normalized]?.name ?: ""
        }
        viewModelScope.launch {
            onlineRepository.updateRoomConfig(
                roomCode = online.roomCode,
                variant = settings.value.gameVariant,
                totalRounds = settings.value.roundsCount,
                timerSeconds = effectiveDurationForVariant(settings.value, settings.value.gameVariant),
                selectedRefereeId = normalized,
                refereeName = refereeName,
            )
        }
    }

    private suspend fun syncOnlineConfigIfHost(
        variantOverride: GameVariant? = null,
        roundsOverride: Int? = null,
        timerOverride: Int? = null,
    ) {
        val online = _onlineLobbyState.value
        val room = lastObservedOnlineRoom ?: return
        if (online.role != LocalRole.HOST || online.roomCode.isBlank() || room.status != "waiting") return
        val s = settings.value
        val variant = variantOverride ?: s.gameVariant
        val rounds = roundsOverride ?: s.roundsCount
        val timer = timerOverride ?: effectiveDurationForVariant(s, variant)
        onlineRepository.updateRoomConfig(
            roomCode = online.roomCode,
            variant = variant,
            totalRounds = rounds,
            timerSeconds = timer,
            selectedRefereeId = online.selectedRefereeId,
            refereeName = online.refereeName,
        )
    }

    // --- Local Network Lobby Actions ---

    fun setLocalTransport(transport: LocalTransportType) {
        soundManager.playTap()
        localSyncManager.setTransport(transport)
    }

    fun isBluetoothSupported(): Boolean = localSyncManager.isBluetoothSupported()
    fun isBluetoothEnabled(): Boolean = localSyncManager.isBluetoothEnabled()
    fun missingBluetoothHostPermissions(): List<String> = localSyncManager.missingBluetoothHostPermissions()
    fun missingBluetoothScanPermissions(): List<String> = localSyncManager.missingBluetoothScanPermissions()

    fun startLocalHosting() {
        soundManager.playTap()
        localSyncManager.startHosting()
    }

    fun startLocalDiscovery() {
        soundManager.playTap()
        localSyncManager.startDiscovery()
    }

    fun connectToPeer(peer: DiscoveredPeer) {
        soundManager.playTap()
        localSyncManager.connectToPeer(peer)
    }

    fun connectDirectWifi(ip: String, port: Int) {
        soundManager.playTap()
        localSyncManager.connectDirectWifi(ip, port)
    }

    fun disconnectLocalLobby() {
        soundManager.playTap()
        localSyncManager.disconnect()
    }

    // --- Cloud Online Room Actions ---

    fun createOnlineRoom() {
        soundManager.playTap()
        val auth = authHelper.currentSignedInProfile()
        if (auth == null) {
            _onlineLobbyState.update {
                it.copy(errorMessage = "برای ساخت اتاق آنلاین ابتدا با گوگل وارد شوید.")
            }
            return
        }
        val currentStats = stats.value
        val currentSettings = settings.value
        val roomCode = OnlineRoomRepository.generateRoomCode()
        val hostEntry = OnlinePlayerEntryDoc(
            uid = auth.uid,
            name = currentStats.playerName.ifBlank { auth.displayName.ifBlank { "بازیکن" } }.take(40),
            avatarId = currentStats.avatar.name,
            photoUrl = currentStats.googlePhotoUrl.ifBlank { auth.photoUrl },
            customPhotoBase64 = currentStats.customPhotoBase64,
        )
        _onlineLobbyState.update {
            it.copy(
                isSignedIn = true,
                uid = auth.uid,
                email = auth.email,
                displayName = auth.displayName,
                photoUrl = auth.photoUrl,
                roomCode = roomCode,
                role = LocalRole.HOST,
                status = OnlineRoomStatus.CREATING,
                statusDetail = "در حال ساخت اتاق آنلاین...",
                errorMessage = null,
            )
        }
        viewModelScope.launch {
            val res = onlineRepository.createRoom(
                roomCode = roomCode,
                hostEntry = hostEntry,
                variant = currentSettings.gameVariant,
                totalRounds = currentSettings.roundsCount,
                timerSeconds = effectiveDurationForVariant(currentSettings, currentSettings.gameVariant),
            )
            res.onSuccess {
                observeOnlineRoom(roomCode, LocalRole.HOST)
            }.onFailure { err ->
                _onlineLobbyState.update {
                    it.copy(
                        roomCode = "",
                        role = null,
                        status = OnlineRoomStatus.ERROR,
                        statusDetail = err.message ?: "خطا در ساخت اتاق آنلاین",
                        errorMessage = err.message ?: "خطا در ساخت اتاق آنلاین",
                    )
                }
            }
        }
    }

    fun joinOnlineRoom(rawCode: String) {
        soundManager.playTap()
        val auth = authHelper.currentSignedInProfile()
        if (auth == null) {
            _onlineLobbyState.update {
                it.copy(errorMessage = "برای ورود به اتاق آنلاین ابتدا با گوگل وارد شوید.")
            }
            return
        }
        val code = OnlineRoomRepository.normalizeRoomCode(rawCode)
        if (code.length != 6) {
            _onlineLobbyState.update {
                it.copy(errorMessage = "کد اتاق باید دقیقاً ۶ کاراکتر انگلیسی یا عدد باشد.")
            }
            return
        }
        val currentStats = stats.value
        val guestEntry = OnlinePlayerEntryDoc(
            uid = auth.uid,
            name = currentStats.playerName.ifBlank { auth.displayName.ifBlank { "بازیکن" } }.take(40),
            avatarId = currentStats.avatar.name,
            photoUrl = currentStats.googlePhotoUrl.ifBlank { auth.photoUrl },
            customPhotoBase64 = currentStats.customPhotoBase64,
        )
        _onlineLobbyState.update {
            it.copy(
                isSignedIn = true,
                uid = auth.uid,
                roomCode = code,
                role = LocalRole.GUEST,
                status = OnlineRoomStatus.JOINING,
                statusDetail = "در حال پیوستن به اتاق $code...",
                errorMessage = null,
            )
        }
        viewModelScope.launch {
            val res = onlineRepository.joinRoom(code, guestEntry)
            res.onSuccess { joinedRoom ->
                val actualRole = if (joinedRoom.hostUid == auth.uid) LocalRole.HOST else LocalRole.GUEST
                observeOnlineRoom(code, actualRole)
            }.onFailure { err ->
                _onlineLobbyState.update {
                    it.copy(
                        roomCode = "",
                        role = null,
                        status = OnlineRoomStatus.ERROR,
                        statusDetail = err.message ?: "خطا در پیوستن به اتاق",
                        errorMessage = err.message ?: "خطا در پیوستن به اتاق",
                    )
                }
            }
        }
    }

    fun leaveOnlineRoom() {
        soundManager.playTap()
        val online = _onlineLobbyState.value
        val code = online.roomCode
        val uid = online.uid
        onlineObserverJob?.cancel()
        onlineObserverJob = null
        onlineGraceJob?.cancel()
        lastObservedOnlineRoom = null
        _onlineLobbyState.update {
            it.copy(
                roomCode = "",
                role = null,
                status = OnlineRoomStatus.IDLE,
                statusDetail = "",
                participants = emptyList(),
                selectedRefereeId = REFEREE_AUTO,
                refereeName = "",
                waitingForOthers = false,
                errorMessage = null,
            )
        }
        if (_activeRound.value?.gameMode == GameMode.ONLINE || _currentRoundResult.value?.gameMode == GameMode.ONLINE) {
            timerJob?.cancel()
            _activeRound.value = null
            _currentRoundResult.value = null
            _completedRounds.value = emptyList()
            _matchSummary.value = null
        }
        if (code.isNotBlank() && uid.isNotBlank()) {
            viewModelScope.launch {
                onlineRepository.leaveRoom(code, uid)
            }
        }
    }

    fun clearOnlineError() {
        _onlineLobbyState.update {
            it.copy(
                errorMessage = null,
                status = if (it.roomCode.isBlank()) OnlineRoomStatus.IDLE else it.status,
            )
        }
    }

    fun resetOnlineRoomToWaiting() {
        val room = lastObservedOnlineRoom ?: return
        val online = _onlineLobbyState.value
        if (online.role != LocalRole.HOST) return
        viewModelScope.launch {
            onlineRepository.resetRoomToWaiting(room.roomCode, room.players)
        }
    }

    private fun observeOnlineRoom(roomCode: String, role: LocalRole) {
        onlineObserverJob?.cancel()
        onlineLastStopNoticeRound = -1
        onlineTransitionedResultRound = -1
        onlineObserverJob = viewModelScope.launch {
            onlineRepository.observeRoom(roomCode).collect { result ->
                result.onFailure { err ->
                    _onlineLobbyState.update {
                        it.copy(
                            status = OnlineRoomStatus.ERROR,
                            errorMessage = err.message ?: "خطا در دریافت اطلاعات اتاق",
                        )
                    }
                }.onSuccess { room ->
                    if (room == null) {
                        lastObservedOnlineRoom = null
                        val wasPlaying = _activeRound.value?.gameMode == GameMode.ONLINE ||
                            (_currentRoundResult.value?.gameMode == GameMode.ONLINE && _matchSummary.value == null)
                        _onlineLobbyState.update {
                            it.copy(
                                roomCode = "",
                                role = null,
                                status = OnlineRoomStatus.IDLE,
                                statusDetail = "",
                                participants = emptyList(),
                                selectedRefereeId = REFEREE_AUTO,
                                refereeName = "",
                                waitingForOthers = false,
                            )
                        }
                        if (wasPlaying) {
                            timerJob?.cancel()
                            _activeRound.value = null
                            _currentRoundResult.value = null
                            _completedRounds.value = emptyList()
                            _matchSummary.value = null
                            _syncNotice.value = tr(
                                settings.value.language,
                                "میزبان اتاق آنلاین را بست.",
                                "Host closed the online room.",
                            )
                        }
                        return@onSuccess
                    }
                    handleOnlineRoomSnapshot(room, role)
                }
            }
        }
    }

    private fun handleOnlineRoomSnapshot(room: OnlineRoomDoc, roleHint: LocalRole) {
        lastObservedOnlineRoom = room
        val myUid = _onlineLobbyState.value.uid.ifBlank { authHelper.currentSignedInProfile()?.uid.orEmpty() }
        val actualRole = if (room.hostUid == myUid) LocalRole.HOST else roleHint
        val participants = room.orderedParticipants()
        val parsedStatus = room.parsedStatus()
        val variant = room.parsedVariant()

        if (myUid.isNotBlank() && myUid !in room.memberUids) {
            leaveOnlineRoom()
            return
        }

        val mySubmittedThisRound = room.roundNumber > 0 &&
            (room.players[myUid]?.submittedRound ?: 0) >= room.roundNumber
        val waitingForPeers = parsedStatus == OnlineRoomStatus.PLAYING && mySubmittedThisRound

        _onlineLobbyState.update {
            it.copy(
                roomCode = room.roomCode,
                role = actualRole,
                status = parsedStatus,
                statusDetail = when (parsedStatus) {
                    OnlineRoomStatus.WAITING -> "${PersianTextHelper.toPersianDigits(participants.size)} بازیکن در لابی آماده هستند"
                    OnlineRoomStatus.PLAYING -> "در حال اجرای دور ${PersianTextHelper.toPersianDigits(room.roundNumber)}"
                    OnlineRoomStatus.RESULTS -> "نتایج دور ${PersianTextHelper.toPersianDigits(room.roundNumber)}"
                    OnlineRoomStatus.FINISHED -> "پایان مسابقه"
                    else -> it.statusDetail
                },
                participants = participants,
                selectedRefereeId = room.selectedRefereeId,
                refereeName = room.refereeName,
                gameVariant = variant,
                totalRounds = room.totalRounds,
                timerSeconds = room.timerSeconds,
                waitingForOthers = waitingForPeers,
                errorMessage = null,
            )
        }

        when (parsedStatus) {
            OnlineRoomStatus.WAITING -> {
                // If host reset room to waiting while on MatchSummary or Result, exit cleanly to lobby
                if (_activeRound.value?.gameMode == GameMode.ONLINE ||
                    _currentRoundResult.value?.gameMode == GameMode.ONLINE ||
                    _matchSummary.value?.gameMode == GameMode.ONLINE
                ) {
                    timerJob?.cancel()
                    onlineGraceJob?.cancel()
                    _activeRound.value = null
                    _currentRoundResult.value = null
                    _completedRounds.value = emptyList()
                    _matchSummary.value = null
                    onlineLastStopNoticeRound = -1
                    onlineTransitionedResultRound = -1
                }
            }

            OnlineRoomStatus.PLAYING -> {
                _selectedGameMode.value = GameMode.ONLINE
                activeMatchTotalRounds = room.totalRounds
                val active = _activeRound.value
                val needStartRound = active == null ||
                    active.gameMode != GameMode.ONLINE ||
                    active.roundNumber != room.roundNumber

                if (needStartRound && room.targetLetter.isNotBlank()) {
                    if (room.roundNumber == 1) {
                        resetMatchBuffers(keepOnlineRoom = true)
                    } else {
                        _currentRoundResult.value = null
                    }
                    onlineTransitionedResultRound = -1
                    val used = _completedRounds.value.flatMap { listOfNotNull(it.targetLetter, it.secondaryTargetLetter) } +
                        listOfNotNull(room.targetLetter, room.secondaryTargetLetter.takeIf { it.isNotBlank() })
                    val refereeDisplay = resolveRefereeName(room.selectedRefereeId, room.refereeName, participants)
                    startRound(
                        roundNumber = room.roundNumber,
                        totalRounds = room.totalRounds,
                        letter = room.targetLetter,
                        durationSeconds = room.timerSeconds,
                        usedLetters = used,
                        gameMode = GameMode.ONLINE,
                        opponentName = participants.firstOrNull { it.id != myUid }?.name ?: room.hostName,
                        isHost = actualRole == LocalRole.HOST,
                        secondaryTargetLetter = room.secondaryTargetLetter.takeIf { it.isNotBlank() },
                        gameVariant = variant,
                        participants = participants,
                        selectedRefereeId = room.selectedRefereeId,
                        refereeName = refereeDisplay,
                        localPlayerId = myUid,
                        onlineRoomCode = room.roomCode,
                    )
                } else if (active != null && active.gameMode == GameMode.ONLINE) {
                    _activeRound.update { it?.copy(participants = participants) }
                }

                // Trigger STOP auto-submit for all members when someone presses STOP
                if (room.stoppedByUid.isNotBlank() &&
                    onlineLastStopNoticeRound != room.roundNumber &&
                    !mySubmittedThisRound
                ) {
                    onlineLastStopNoticeRound = room.roundNumber
                    if (room.stoppedByUid != myUid) {
                        _syncNotice.value = tr(
                            settings.value.language,
                            "${room.stoppedByName.ifBlank { "یک بازیکن" }} دکمه «استپ!» را زد — پاسخ‌ها ثبت شد.",
                            "${room.stoppedByName.ifBlank { "A player" }} pressed STOP! — Answers submitted.",
                        )
                    }
                    submitCurrentRound(triggeredByPeerStop = room.stoppedByUid != myUid)
                }

                // Host orchestrates transition to RESULTS once all members submit (or 3s after STOP)
                if (actualRole == LocalRole.HOST && onlineTransitionedResultRound != room.roundNumber) {
                    val allSubmitted = room.memberUids.isNotEmpty() && room.memberUids.all { uid ->
                        (room.players[uid]?.submittedRound ?: 0) >= room.roundNumber
                    }
                    if (allSubmitted) {
                        onlineGraceJob?.cancel()
                        onlineTransitionedResultRound = room.roundNumber
                        viewModelScope.launch {
                            hostFinalizeOnlineRoundToResults(room)
                        }
                    } else if (room.stoppedByUid.isNotBlank() && onlineGraceJob?.isActive != true) {
                        val roundTarget = room.roundNumber
                        onlineGraceJob = viewModelScope.launch {
                            delay(3_000L)
                            val latestRoom = lastObservedOnlineRoom ?: return@launch
                            if (latestRoom.status == "playing" &&
                                latestRoom.roundNumber == roundTarget &&
                                onlineTransitionedResultRound != roundTarget
                            ) {
                                onlineTransitionedResultRound = roundTarget
                                hostFinalizeOnlineRoundToResults(latestRoom)
                            }
                        }
                    }
                }
            }

            OnlineRoomStatus.RESULTS, OnlineRoomStatus.FINISHED -> {
                onlineGraceJob?.cancel()
                timerJob?.cancel()
                val answersByPlayer = room.memberUids.associateWith { uid ->
                    room.players[uid]?.toCategoryAnswersMap().orEmpty()
                }
                val evalOutput = RoundEvaluator.evaluateMultiPlayer(
                    targetLetter = room.targetLetter,
                    secondaryTargetLetter = room.secondaryTargetLetter.takeIf { it.isNotBlank() },
                    gameVariant = variant,
                    participants = participants,
                    answersByPlayerId = answersByPlayer,
                    localPlayerId = myUid,
                    verdicts = room.verdicts,
                )

                val previousRoundsWithoutCurrent = _completedRounds.value.filter { it.roundNumber < room.roundNumber }
                val updatedParticipantsWithTotals = participants.map { p ->
                    val roundDelta = evalOutput.roundScoresByPlayerId[p.id] ?: 0
                    val prevTotal = previousRoundsWithoutCurrent.sumOf { r ->
                        r.participants.firstOrNull { it.id == p.id }?.lastRoundScore ?: 0
                    }
                    p.copy(
                        lastRoundScore = roundDelta,
                        totalScore = prevTotal + roundDelta,
                        hasSubmittedRound = true,
                        isReferee = p.id == room.selectedRefereeId,
                    )
                }

                val myRoundScore = evalOutput.roundScoresByPlayerId[myUid] ?: 0
                val topOtherScore = evalOutput.roundScoresByPlayerId
                    .filterKeys { it != myUid }
                    .values
                    .maxOrNull() ?: 0
                val refereeDisplay = resolveRefereeName(room.selectedRefereeId, room.refereeName, updatedParticipantsWithTotals)
                val isReferee = room.selectedRefereeId == myUid

                val activeSnap = _activeRound.value
                val onlineElapsedSeconds = if (activeSnap != null && activeSnap.totalDurationSeconds > 0) {
                    (activeSnap.totalDurationSeconds - activeSnap.remainingSeconds).coerceAtLeast(1)
                } else if (activeRoundStartedAtMs > 0L) {
                    ((System.currentTimeMillis() - activeRoundStartedAtMs) / 1000L).toInt().coerceAtLeast(1)
                } else {
                    0
                }
                val roundResult = RoundResult(
                    roundNumber = room.roundNumber,
                    totalRounds = room.totalRounds,
                    targetLetter = room.targetLetter,
                    evaluations = evalOutput.evaluations,
                    playerRoundScore = myRoundScore,
                    botRoundScore = topOtherScore,
                    gameMode = GameMode.ONLINE,
                    opponentName = updatedParticipantsWithTotals.firstOrNull { it.id != myUid }?.name ?: room.hostName,
                    isHost = actualRole == LocalRole.HOST,
                    secondaryTargetLetter = room.secondaryTargetLetter.takeIf { it.isNotBlank() },
                    gameVariant = variant,
                    selectedRefereeId = room.selectedRefereeId,
                    refereeName = refereeDisplay,
                    isLocalUserReferee = isReferee,
                    localPlayerId = myUid,
                    participants = updatedParticipantsWithTotals,
                    verdicts = room.verdicts,
                    elapsedSeconds = onlineElapsedSeconds,
                )

                val isFirstArrivalForRound = _completedRounds.value.none { it.roundNumber == room.roundNumber }
                _activeRound.value = null
                _currentRoundResult.value = roundResult
                _completedRounds.update { list ->
                    if (list.any { it.roundNumber == roundResult.roundNumber }) {
                        list.map { if (it.roundNumber == roundResult.roundNumber) roundResult else it }
                    } else {
                        list + roundResult
                    }
                }

                if (isFirstArrivalForRound) {
                    val byPeerStop = room.stoppedByUid.isNotBlank() && room.stoppedByUid != myUid
                    val onlineTimedOut = (activeSnap?.totalDurationSeconds ?: 0) > 0 &&
                        (activeSnap?.remainingSeconds ?: 1) <= 0 &&
                        room.stoppedByUid.isBlank()
                    viewModelScope.launch {
                        val newlyUnlocked = repository.recordRoundAchievements(
                            roundResult = roundResult,
                            remainingSecondsAtStop = activeSnap?.remainingSeconds ?: 0,
                            triggeredByPeerStop = byPeerStop,
                        )
                        repository.recordRoundAnalytics(
                            roundResult = roundResult,
                            elapsedSeconds = onlineElapsedSeconds,
                            triggeredByPeerStop = byPeerStop,
                            timedOut = onlineTimedOut,
                        )
                        announceUnlockedAchievements(newlyUnlocked)
                    }
                }

                if (room.roundNumber >= room.totalRounds) {
                    if (parsedStatus == OnlineRoomStatus.FINISHED || _matchSummary.value != null) {
                        prepareMatchSummary(playChime = _matchSummary.value == null)
                    }
                }
            }

            else -> Unit
        }
    }

    private suspend fun hostFinalizeOnlineRoundToResults(room: OnlineRoomDoc) {
        val participants = room.orderedParticipants()
        val answersByPlayer = room.memberUids.associateWith { uid ->
            room.players[uid]?.toCategoryAnswersMap().orEmpty()
        }
        val evalOutput = RoundEvaluator.evaluateMultiPlayer(
            targetLetter = room.targetLetter,
            secondaryTargetLetter = room.secondaryTargetLetter.takeIf { it.isNotBlank() },
            gameVariant = room.parsedVariant(),
            participants = participants,
            answersByPlayerId = answersByPlayer,
            localPlayerId = room.hostUid,
            verdicts = room.verdicts,
        )
        val updatedPlayers = room.players.mapValues { (uid, entry) ->
            val roundScore = evalOutput.roundScoresByPlayerId[uid] ?: 0
            entry.copy(
                lastRoundScore = roundScore,
                totalScore = entry.totalScore + roundScore,
            )
        }
        onlineRepository.transitionToResults(room.roomCode, updatedPlayers)
    }

    // --- Sound, Music, Language, Settings ---

    fun toggleSound() {
        val next = !settings.value.soundEnabled
        soundManager.setSoundEnabled(next)
        if (next) soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(soundEnabled = next) }
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        soundManager.setSoundEnabled(enabled)
        if (enabled) soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(soundEnabled = enabled) }
        }
    }

    fun toggleMusic() {
        val next = !settings.value.musicEnabled
        soundManager.setMusicEnabled(next)
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(musicEnabled = next) }
        }
    }

    fun setMusicEnabled(enabled: Boolean) {
        soundManager.setMusicEnabled(enabled)
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(musicEnabled = enabled) }
        }
    }

    fun setMusicTrack(track: MusicTrack) {
        soundManager.setMusicTrack(track)
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(musicTrack = track) }
        }
    }

    fun setSoundEffectPack(pack: SoundEffectPack) {
        soundManager.setSoundEffectPack(pack)
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(soundEffectPack = pack) }
        }
    }

    fun setAppLanguage(language: AppLanguage) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(language = language) }
        }
    }

    fun toggleAppLanguage() {
        val next = when (settings.value.language) {
            AppLanguage.PERSIAN -> AppLanguage.PERSIAN_SLANG
            AppLanguage.PERSIAN_SLANG -> AppLanguage.ENGLISH
            AppLanguage.ENGLISH -> AppLanguage.PERSIAN
        }
        setAppLanguage(next)
    }

    private fun currentPersona(): PersonaProfile {
        val s = stats.value
        return PersonaProfile(
            playerName = s.playerName,
            gender = s.gender,
            ageYears = s.effectiveAgeYears,
        )
    }

    fun toggleLetterSelection(letter: String) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { current ->
                val updated = current.selectedLetters.toMutableSet()
                if (letter in updated) {
                    if (updated.size > 1) updated.remove(letter)
                } else {
                    updated.add(letter)
                }
                current.copy(selectedLetters = updated)
            }
        }
    }

    fun selectAllLetters() {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(selectedLetters = PERSIAN_ALPHABET.toSet()) }
        }
    }

    fun selectPopularLetters() {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(selectedLetters = POPULAR_LETTERS) }
        }
    }

    fun setLetterPickMode(mode: LetterPickMode) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(letterPickMode = mode) }
        }
    }

    fun setManualLetter(letter: String) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { current ->
                current.copy(
                    manualLetter = letter,
                    selectedLetters = current.selectedLetters + letter,
                )
            }
        }
    }

    fun setManualSecondaryLetter(letter: String) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { current ->
                current.copy(
                    manualSecondaryLetter = letter,
                    selectedLetters = current.selectedLetters + letter,
                )
            }
        }
    }

    fun setTimerSeconds(seconds: Int) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(timerSeconds = seconds) }
            syncOnlineConfigIfHost(timerOverride = seconds)
        }
    }

    fun setRoundsCount(rounds: Int) {
        soundManager.playTap()
        val coerced = rounds.coerceIn(1, 5)
        viewModelScope.launch {
            repository.updateSettings { it.copy(roundsCount = coerced) }
            syncOnlineConfigIfHost(roundsOverride = coerced)
        }
    }

    fun setBotDifficulty(difficulty: BotDifficulty) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(botDifficulty = difficulty) }
        }
    }

    fun setAiBotSmartnessLevel(level: Int) {
        val clamped = level.coerceIn(1, 10)
        viewModelScope.launch {
            repository.updateSettings { it.copy(aiBotSmartnessLevel = clamped) }
        }
    }

    fun setAiBotSpeedLevel(level: Int) {
        val clamped = level.coerceIn(1, 10)
        viewModelScope.launch {
            repository.updateSettings { it.copy(aiBotSpeedLevel = clamped) }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(themeMode = mode) }
        }
    }

    fun setColorPalette(palette: AppColorPalette) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(colorPalette = palette) }
        }
    }

    fun setCustomColors(primaryHex: Long, secondaryHex: Long) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings {
                it.copy(
                    colorPalette = AppColorPalette.CUSTOM,
                    customPrimaryColorHex = primaryHex,
                    customSecondaryColorHex = secondaryHex,
                )
            }
        }
    }

    fun setAnimationLevel(level: AnimationLevel) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings {
                it.copy(
                    animationLevel = level,
                    reduceAnimations = level != AnimationLevel.FULL || it.batterySaverEnabled,
                )
            }
        }
    }

    fun setGraphicsQuality(quality: GraphicsQuality) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(graphicsQuality = quality) }
        }
    }

    fun setAppSpeedPreset(preset: AppSpeedPreset) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(appSpeedPreset = preset) }
        }
    }

    fun setBatterySaverEnabled(enabled: Boolean) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings {
                it.copy(
                    batterySaverEnabled = enabled,
                    reduceAnimations = enabled || it.animationLevel != AnimationLevel.FULL,
                )
            }
        }
    }

    fun setEnable3dSurfaces(enabled: Boolean) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(enable3dSurfaces = enabled) }
        }
    }

    fun setBackgroundAtmosphere(atmosphere: BackgroundAtmosphere) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(backgroundAtmosphere = atmosphere) }
        }
    }

    fun setCardStyle(style: AppCardStyle) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(cardStyle = style) }
        }
    }

    fun setCornerStyle(style: AppCornerStyle) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(cornerStyle = style) }
        }
    }

    fun setFontPreset(preset: AppFontPreset) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { current ->
                if (preset == AppFontPreset.CUSTOM_FILE && current.customFontPath.isBlank()) {
                    current
                } else {
                    current.copy(fontPreset = preset)
                }
            }
        }
    }

    fun installCustomFont(uri: Uri) {
        soundManager.playTap()
        val lang = settings.value.language
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                CustomFontManager.installFromUri(getApplication(), uri, lang)
            }
            result.onSuccess { installed ->
                repository.updateSettings {
                    it.copy(
                        fontPreset = AppFontPreset.CUSTOM_FILE,
                        customFontPath = installed.filePath,
                        customFontName = installed.displayName,
                    )
                }
                _syncNotice.value = tr(
                    lang,
                    "فونت «${installed.displayName}» با موفقیت اعمال شد.",
                    "Custom font «${installed.displayName}» applied.",
                )
            }.onFailure { err ->
                _syncNotice.value = err.localizedMessage ?: tr(
                    lang,
                    "بارگذاری فایل فونت ناموفق بود.",
                    "Could not load selected font file.",
                )
            }
        }
    }

    fun clearCustomFont() {
        soundManager.playTap()
        val oldPath = settings.value.customFontPath
        val lang = settings.value.language
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                CustomFontManager.clearCustomFont(getApplication(), oldPath)
            }
            repository.updateSettings {
                it.copy(
                    fontPreset = if (it.fontPreset == AppFontPreset.CUSTOM_FILE) AppFontPreset.VAZIRMATN else it.fontPreset,
                    customFontPath = "",
                    customFontName = "",
                )
            }
            _syncNotice.value = tr(
                lang,
                "فونت دلخواه حذف شد و فونت وزیرمتن فعال شد.",
                "Custom font removed; reverted to Vazirmatn.",
            )
        }
    }

    fun setFontScalePreset(scalePreset: FontScalePreset) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(fontScalePreset = scalePreset) }
        }
    }

    fun previewMusicVolume(volume: Float) {
        soundManager.setMusicVolume(volume.coerceIn(0f, 1f))
    }

    fun setMusicVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        soundManager.setMusicVolume(clamped)
        viewModelScope.launch {
            repository.updateSettings { it.copy(musicVolume = clamped) }
        }
    }

    fun previewSfxVolume(volume: Float) {
        soundManager.setSfxVolume(volume.coerceIn(0f, 1f))
    }

    fun setSfxVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        soundManager.setSfxVolume(clamped)
        viewModelScope.launch {
            repository.updateSettings { it.copy(sfxVolume = clamped) }
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(hapticsEnabled = enabled) }
        }
    }

    fun setKeepScreenOn(enabled: Boolean) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(keepScreenOn = enabled) }
        }
    }

    fun setReduceAnimations(enabled: Boolean) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings {
                it.copy(
                    reduceAnimations = enabled,
                    animationLevel = if (enabled) AnimationLevel.OFF else AnimationLevel.FULL,
                )
            }
        }
    }

    fun setConfirmBeforeStop(enabled: Boolean) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(confirmBeforeStop = enabled) }
        }
    }

    fun setPlayPassiveMode(enabled: Boolean) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(playPassiveMode = enabled) }
        }
    }

    fun setAiEnabled(enabled: Boolean) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(aiEnabled = enabled) }
        }
    }

    fun setAiProvider(provider: AiProvider) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(aiProvider = provider) }
        }
    }

    fun setAiModelPreset(preset: AiModelPreset) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(aiModelPreset = preset) }
        }
    }

    fun setOpenAiModelPreset(preset: OpenAiModelPreset) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(openAiModelPreset = preset) }
        }
    }

    fun setAiThinkingPreset(preset: AiThinkingPreset) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(aiThinkingPreset = preset) }
        }
    }

    fun setAiResponseStyle(style: AiResponseStyle) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(aiResponseStyle = style) }
        }
    }

    fun setAiSpeechTone(tone: AiSpeechTone) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(aiSpeechTone = tone) }
        }
    }

    fun setAiCreativity(creativity: Float) {
        val clamped = creativity.coerceIn(0.2f, 1.2f)
        viewModelScope.launch {
            repository.updateSettings { it.copy(aiCreativity = clamped) }
        }
    }

    fun setAiAutoReadAloud(enabled: Boolean) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(aiAutoReadAloud = enabled) }
        }
    }

    fun setAiTtsLanguage(ttsLanguage: AiTtsLanguage) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(aiTtsLanguage = ttsLanguage) }
        }
    }

    fun setAiTtsGender(ttsGender: AiTtsGender) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(aiTtsGender = ttsGender) }
        }
    }

    fun setAiTtsSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.6f, 1.75f)
        viewModelScope.launch {
            repository.updateSettings { it.copy(aiTtsSpeed = clamped) }
        }
    }

    fun setAiTtsPauseBetweenLines(pauseBetweenLines: Boolean) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.updateSettings { it.copy(aiTtsPauseBetweenLines = pauseBetweenLines) }
        }
    }

    fun resetAiSettingsDefaults() {
        soundManager.playTap()
        val lang = settings.value.language
        viewModelScope.launch {
            repository.updateSettings { current ->
                current.copy(
                    aiEnabled = true,
                    aiProvider = AiProvider.GEMINI,
                    aiModelPreset = AiModelPreset.HYDROGEN_4,
                    openAiModelPreset = OpenAiModelPreset.GPT_4O_MINI,
                    aiThinkingPreset = AiThinkingPreset.FAST,
                    aiResponseStyle = AiResponseStyle.BALANCED,
                    aiSpeechTone = AiSpeechTone.FORMAL,
                    aiCreativity = 0.7f,
                    aiAutoReadAloud = false,
                    aiTtsLanguage = AiTtsLanguage.AUTO,
                    aiTtsGender = AiTtsGender.FEMALE,
                    aiTtsSpeed = 1.0f,
                    aiTtsPauseBetweenLines = true,
                )
            }
            _syncNotice.value = trTone(
                lang,
                "تنظیمات هوش مصنوعی به حالت پیش‌فرض بازگشت.",
                "تنظیمات هوش مصنوعی برگشت به حالت فابریک کارخونه! 🤖✨",
                "AI Studio settings restored to defaults.",
            )
        }
    }

    fun resetCustomizationDefaults() {
        soundManager.playTap()
        val oldPath = settings.value.customFontPath
        val lang = settings.value.language
        viewModelScope.launch {
            if (oldPath.isNotBlank()) {
                withContext(Dispatchers.IO) {
                    CustomFontManager.clearCustomFont(getApplication(), oldPath)
                }
            }
            repository.updateSettings { current ->
                GameSettings(
                    language = current.language,
                    aiEnabled = current.aiEnabled,
                    aiProvider = current.aiProvider,
                    aiModelPreset = current.aiModelPreset,
                    openAiModelPreset = current.openAiModelPreset,
                    aiThinkingPreset = current.aiThinkingPreset,
                    aiResponseStyle = current.aiResponseStyle,
                    aiSpeechTone = current.aiSpeechTone,
                    aiCreativity = current.aiCreativity,
                    aiAutoReadAloud = current.aiAutoReadAloud,
                    aiTtsLanguage = current.aiTtsLanguage,
                    aiTtsGender = current.aiTtsGender,
                    aiTtsSpeed = current.aiTtsSpeed,
                    aiTtsPauseBetweenLines = current.aiTtsPauseBetweenLines,
                )
            }
            _syncNotice.value = tr(
                lang,
                "ظاهر، فونت، صدا و قوانین به حالت پیش‌فرض بازگشت.",
                "Appearance, font, audio & rules restored to defaults.",
            )
        }
    }

    fun updateProfile(
        playerName: String,
        avatar: PlayerAvatar,
        clearDisplayPhoto: Boolean = false,
        gender: PlayerGender? = null,
        birthDateJalali: String? = null,
        ageYears: Int? = null,
        selectedGameCharacterId: String? = null,
    ) {
        soundManager.playTap()
        viewModelScope.launch {
            val previousName = stats.value.playerName.trim()
            repository.updateProfile(
                playerName = playerName,
                avatar = avatar,
                clearDisplayPhoto = clearDisplayPhoto,
                gender = gender,
                birthDateJalali = birthDateJalali,
                ageYears = ageYears,
                selectedGameCharacterId = selectedGameCharacterId,
            )
            val latest = repository.statsFlow.first()
            if (latest.playerName.trim() != previousName) {
                triggerWelcomeGreeting(
                    rawName = latest.playerName,
                    forceReplay = true,
                    showNoticeOnComplete = true,
                )
            }
            if (latest.isGoogleSignedIn) {
                onlineRepository.syncUserProfile(
                    uid = latest.googleUid,
                    displayName = latest.playerName,
                    email = latest.googleEmail,
                    photoUrl = latest.googlePhotoUrl,
                    customPhotoBase64 = latest.customPhotoBase64,
                    avatar = latest.avatar,
                    totalWins = latest.totalWins,
                    totalCareerScore = latest.totalCareerScore,
                )
            }
            localSyncManager.refreshLocalProfileInRoster()
            syncOnlineRoomEntryIfJoined()
        }
    }

    fun updateProfileDemographics(
        gender: PlayerGender,
        birthDateJalali: String,
        ageYears: Int?,
    ) {
        soundManager.playTap()
        val lang = settings.value.language
        viewModelScope.launch {
            repository.updateProfileDemographics(
                gender = gender,
                birthDateJalali = birthDateJalali,
                ageYears = ageYears,
            )
            val updatedPersona = PersonaProfile(
                playerName = stats.value.playerName,
                gender = gender,
                ageYears = ageYears,
            )
            val voc = PersianHumorAndPersonaEngine.vocative(updatedPersona, lang)
            _syncNotice.value = if (voc != null) {
                trTone(
                    lang,
                    "مشخصات شما ثبت شد! از الان دیالوگ‌ها مخصوص «$voc» تنظیم شدند.",
                    "حله $voc! از الان به بعد با لحن مخصوص خودت کل‌کل می‌کنیم! 😄",
                    "Saved! Dialogues are now tuned for \"$voc\".",
                )
            } else {
                trTone(
                    lang,
                    "مشخصات جنسیت و تاریخ تولد شمسی پاک یا بدون تغییر ذخیره شد.",
                    "اوکی، سن و جنسیت خالیه؛ دیالوگا همون مدلی معمولی میمونن!",
                    "Saved without age/gender; dialogues stay unchanged.",
                )
            }
        }
    }

    fun resetStats() {
        soundManager.playTap()
        viewModelScope.launch {
            repository.resetStats()
        }
    }

    // --- Match Lifecycle ---

    fun startNewMatch() {
        val mode = _selectedGameMode.value
        val currentSettings = settings.value
        val variant = currentSettings.gameVariant
        val totalRounds = if (variant != GameVariant.TURBO && currentSettings.letterPickMode == LetterPickMode.MANUAL_CHOICE) {
            1
        } else {
            currentSettings.roundsCount
        }
        val effectiveDuration = effectiveDurationForVariant(currentSettings, variant)
        val firstLetter = pickNextLetter(currentSettings, emptyList(), forceRandom = variant == GameVariant.TURBO)
        val secondLetter = if (variant.usesDualLetters()) {
            pickSecondaryLetter(
                currentSettings = currentSettings,
                primaryLetter = firstLetter,
                usedLetters = emptyList(),
                variant = variant,
            )
        } else {
            null
        }
        val initialUsed = listOfNotNull(firstLetter, secondLetter)

        if (mode == GameMode.ONLINE) {
            val online = _onlineLobbyState.value
            val room = lastObservedOnlineRoom
            if (!online.isSignedIn || room == null) {
                _syncNotice.value = trTone(
                    settings.value.language,
                    "ابتدا وارد حساب گوگل شوید و یک اتاق بسازید یا با کد اتاق بپیوندید.",
                    "اول با گوگل بیا تو، یه اتاق بساز یا کد اتاق رفیقتو بزن!",
                    "Sign in with Google and create or join an online room first.",
                )
                return
            }
            if (online.role != LocalRole.HOST) {
                _syncNotice.value = trTone(
                    settings.value.language,
                    "فقط میزبان می‌تواند بازی آنلاین را شروع کند.",
                    "صبر کن صاحب‌خونه (میزبان) دکمه شروع رو بزنه!",
                    "Only the host can start the online match.",
                )
                return
            }
            if (room.memberUids.size < 2) {
                _syncNotice.value = trTone(
                    settings.value.language,
                    "حداقل ۲ بازیکن باید در اتاق آنلاین حضور داشته باشند.",
                    "تنهایی که کیف نمیده! حداقل ۲ نفر باید تو اتاق باشن.",
                    "At least 2 players are needed in the online room.",
                )
                return
            }
            viewModelScope.launch {
                if (!repository.consumeEnergyForGame()) {
                    _showTiredEnergyDialog.value = true
                    return@launch
                }
                resetMatchBuffers(keepOnlineRoom = true)
                activeMatchTotalRounds = totalRounds
                val refereeId = online.selectedRefereeId
                val refereeName = resolveRefereeName(refereeId, online.refereeName, room.orderedParticipants())
                val res = onlineRepository.startOnlineRound(
                    roomCode = room.roomCode,
                    roundNumber = 1,
                    totalRounds = totalRounds,
                    targetLetter = firstLetter,
                    secondaryTargetLetter = secondLetter,
                    timerSeconds = effectiveDuration,
                    variant = variant,
                    selectedRefereeId = refereeId,
                    refereeName = refereeName,
                    playersMap = room.players,
                )
                res.onFailure { err ->
                    _syncNotice.value = err.message ?: "خطا در شروع بازی آنلاین"
                }
            }
            return
        }

        if (mode == GameMode.LOCAL_NETWORK) {
            val lobby = localLobbyState.value
            if (lobby.status != LocalConnectionStatus.CONNECTED || lobby.participants.size < 2) {
                _syncNotice.value = tr(
                    settings.value.language,
                    "ابتدا از طریق وای‌فای یا بلوتوث حداقل با یک بازیکن دیگر متصل شوید.",
                    "Connect with at least one other player via Wi-Fi or Bluetooth first.",
                )
                return
            }
            if (lobby.role != LocalRole.HOST) {
                _syncNotice.value = tr(
                    settings.value.language,
                    "فقط میزبان می‌تواند شروع بازی را بزند.",
                    "Only the host can start the match.",
                )
                return
            }

            viewModelScope.launch {
                if (!repository.consumeEnergyForGame()) {
                    _showTiredEnergyDialog.value = true
                    return@launch
                }
                resetMatchBuffers()
                activeMatchTotalRounds = totalRounds
                localSyncManager.stopAcceptingPeers()
                val roster = lobby.participants.map {
                    it.copy(totalScore = 0, lastRoundScore = 0, hasSubmittedRound = false)
                }
                val refereeId = lobby.selectedRefereeId
                val refereeName = resolveRefereeName(refereeId, "", roster)
                val opponent = roster.firstOrNull { !it.isHost }?.name ?: (lobby.opponentName ?: "حریف شبکه محلی")

                val sent = localSyncManager.sendMessage(
                    SyncMessage.RoundStart(
                        roundNumber = 1,
                        totalRounds = totalRounds,
                        targetLetter = firstLetter,
                        timerSeconds = effectiveDuration,
                        isNewMatch = true,
                        secondaryTargetLetter = secondLetter,
                        gameVariant = variant,
                        selectedRefereeId = refereeId,
                        refereeName = refereeName,
                        participants = roster,
                    )
                )
                if (!sent) {
                    _syncNotice.value = tr(
                        settings.value.language,
                        "ارسال پیام شروع به بازیکنان ناموفق بود.",
                        "Failed to send start signal to peers.",
                    )
                    return@launch
                }
                startRound(
                    roundNumber = 1,
                    totalRounds = totalRounds,
                    letter = firstLetter,
                    durationSeconds = effectiveDuration,
                    usedLetters = initialUsed,
                    gameMode = GameMode.LOCAL_NETWORK,
                    opponentName = opponent,
                    isHost = true,
                    secondaryTargetLetter = secondLetter,
                    gameVariant = variant,
                    participants = roster,
                    selectedRefereeId = refereeId,
                    refereeName = refereeName,
                    localPlayerId = lobby.localPlayerId,
                )
            }
            return
        }

        // AI Solo Mode
        viewModelScope.launch {
            if (!repository.consumeEnergyForGame()) {
                _showTiredEnergyDialog.value = true
                return@launch
            }
            resetMatchBuffers()
            activeMatchTotalRounds = totalRounds
            val soloRefChoice = currentSettings.soloRefereeChoice
            val refName = if (soloRefChoice == REFEREE_SELF) {
                stats.value.playerName
            } else {
                tr(currentSettings.language, "داور هوشمند", "Auto Referee")
            }
            startRound(
                roundNumber = 1,
                totalRounds = totalRounds,
                letter = firstLetter,
                durationSeconds = effectiveDuration,
                usedLetters = initialUsed,
                gameMode = GameMode.AI,
                opponentName = "حریف هوشمند",
                isHost = true,
                secondaryTargetLetter = secondLetter,
                gameVariant = variant,
                selectedRefereeId = soloRefChoice,
                refereeName = refName,
                localPlayerId = "local",
            )
        }
    }

    // --- Daily Challenge, Global Leaderboard & Offline-First Sync ---

    fun startDailyChallenge() {
        soundManager.playTap()
        viewModelScope.launch {
            if (!repository.consumeEnergyForGame()) {
                _showTiredEnergyDialog.value = true
                return@launch
            }
            val todayKey = DailyChallengeEngine.todayUtcDateKey()
            val spec = DailyChallengeEngine.generateForDate(todayKey)
            resetMatchBuffers()
            activeMatchTotalRounds = 1
            _selectedGameMode.value = GameMode.AI

            val currentSettings = settings.value
            val soloRefChoice = currentSettings.soloRefereeChoice
            val refName = if (soloRefChoice == REFEREE_SELF) {
                stats.value.playerName
            } else {
                tr(currentSettings.language, "داور هوشمند", "Auto Referee")
            }
            startRound(
                roundNumber = 1,
                totalRounds = 1,
                letter = spec.targetLetter,
                durationSeconds = spec.timerSeconds,
                usedLetters = listOf(spec.targetLetter),
                gameMode = GameMode.AI,
                opponentName = "حریف هوشمند",
                isHost = true,
                secondaryTargetLetter = null,
                gameVariant = GameVariant.CLASSIC,
                selectedRefereeId = soloRefChoice,
                refereeName = refName,
                localPlayerId = "local",
                activeCategories = spec.categories,
                isDailyChallenge = true,
                dailyDateKey = spec.dateKey,
            )
        }
    }

    fun openTiredEnergyDialog() {
        soundManager.playTap()
        viewModelScope.launch {
            repository.tickEnergyRecoveryIfDue()
        }
        _showTiredEnergyDialog.value = true
    }

    fun refreshEnergyOnResume() {
        viewModelScope.launch {
            repository.tickEnergyRecoveryIfDue()
        }
    }

    fun dismissTiredEnergyDialog() {
        _showTiredEnergyDialog.value = false
    }

    fun openHeartShopDialog() {
        soundManager.playTap()
        _showHeartShopDialog.value = true
    }

    fun dismissHeartShopDialog() {
        _showHeartShopDialog.value = false
    }

    fun purchaseHeartsPack(
        packAmount: Int = EconomyAndEnergyEngine.HEART_PACK_AMOUNT,
        costCoins: Int = EconomyAndEnergyEngine.HEART_PACK_COST_COINS,
    ) {
        soundManager.playTap()
        val lang = settings.value.language
        val voc = PersianHumorAndPersonaEngine.vocative(currentPersona(), lang)
        viewModelScope.launch {
            val outcome = repository.purchaseHeartsPack(packAmount = packAmount, costCoins = costCoins)
            val prefix = if (voc != null) "$voc، " else ""
            when (outcome.status) {
                HeartPurchaseStatus.INSUFFICIENT_COINS -> {
                    _syncNotice.value = trTone(
                        lang,
                        "${prefix}سکه کافی نیست! برای خرید ${packAmount} قلب به ${costCoins} سکه نیاز دارید (موجودی: ${outcome.remainingCoins} سکه).",
                        "${prefix}سکه کم داری رفیق! بسته ${packAmount} تا قلب ${costCoins} سکه میخواد (الان ${outcome.remainingCoins} تا سکه داری) 🪙❤️",
                        "${prefix}Not enough coins! ${packAmount} hearts cost ${costCoins} coins (you have ${outcome.remainingCoins}).",
                    )
                }
                HeartPurchaseStatus.SUCCESS -> {
                    soundManager.playVictoryChime()
                    _showHeartShopDialog.value = false
                    _syncNotice.value = trTone(
                        lang,
                        "${prefix}+${outcome.addedHearts} قلب با موفقیت اضافه شد! ❤️ (کل قلب‌ها: ${outcome.heartsAfter})",
                        "${prefix}ایول! +${outcome.addedHearts} تا قلب تازه اومد تو حسابت ❤️✨ (کل: ${outcome.heartsAfter})",
                        "${prefix}+${outcome.addedHearts} hearts added! ❤️ (Total: ${outcome.heartsAfter})",
                    )
                }
            }
        }
    }

    fun drinkCoffeeForEnergy() {
        soundManager.playTap()
        _showTiredEnergyDialog.value = false
        val lang = settings.value.language
        val voc = PersianHumorAndPersonaEngine.vocative(currentPersona(), lang)
        viewModelScope.launch {
            val outcome = repository.drinkCoffeeForOneEnergyWithPayment()
            val prefix = if (voc != null) "$voc، " else ""
            when (outcome.status) {
                EnergyPurchaseStatus.ALREADY_FULL -> {
                    _syncNotice.value = trTone(
                        lang,
                        "${prefix}انرژی شما هم‌اکنون کامل است (${outcome.energyState.currentEnergy}/${outcome.energyState.maxEnergy}).",
                        "${prefix}انرژیت که فولِ فوله! فعلاً نیاز به قهوه نداری ☕😄",
                        "${prefix}Energy is already full (${outcome.energyState.currentEnergy}/${outcome.energyState.maxEnergy}).",
                    )
                }
                EnergyPurchaseStatus.INSUFFICIENT_COINS -> {
                    _syncNotice.value = trTone(
                        lang,
                        "${prefix}سکه کافی ندارید! قیمت قهوه ${EconomyAndEnergyEngine.COFFEE_COST_COINS} سکه است (موجودی شما: ${outcome.remainingCoins} سکه).",
                        "${prefix}جیبت سکه کم داره رفیق! قهوه ${EconomyAndEnergyEngine.COFFEE_COST_COINS} تا سکه میخواد (الان ${outcome.remainingCoins} سکه داری) 🪙😅",
                        "${prefix}Not enough coins! Coffee costs ${EconomyAndEnergyEngine.COFFEE_COST_COINS} coins (you have ${outcome.remainingCoins}).",
                    )
                }
                EnergyPurchaseStatus.SUCCESS -> {
                    _syncNotice.value = trTone(
                        lang,
                        "${prefix}قهوه با ${EconomyAndEnergyEngine.COFFEE_COST_COINS} سکه خریداری شد! +۱ انرژی (${outcome.energyState.currentEnergy}/${outcome.energyState.maxEnergy}).",
                        "${prefix}نوش جونت! یه شات قهوه به قیمت ${EconomyAndEnergyEngine.COFFEE_COST_COINS} سکه زدی و ۱ انرژی برگشت (${outcome.energyState.currentEnergy}/${outcome.energyState.maxEnergy}) ☕✨",
                        "${prefix}Coffee purchased (-${EconomyAndEnergyEngine.COFFEE_COST_COINS} coins)! +1 energy restored (${outcome.energyState.currentEnergy}/${outcome.energyState.maxEnergy}).",
                    )
                }
            }
        }
    }

    fun refillEnergyWithDrink() {
        soundManager.playTap()
        _showTiredEnergyDialog.value = false
        val lang = settings.value.language
        val voc = PersianHumorAndPersonaEngine.vocative(currentPersona(), lang)
        viewModelScope.launch {
            val outcome = repository.drinkEnergyDrinkForBoostWithPayment()
            val prefix = if (voc != null) "$voc، " else ""
            when (outcome.status) {
                EnergyPurchaseStatus.INSUFFICIENT_COINS -> {
                    _syncNotice.value = trTone(
                        lang,
                        "${prefix}سکه کافی ندارید! نوشابه انرژی‌زا ${EconomyAndEnergyEngine.ENERGY_DRINK_COST_COINS} سکه هزینه دارد (موجودی شما: ${outcome.remainingCoins} سکه).",
                        "${prefix}اوپس! برای نوشابه انرژی‌زا ${EconomyAndEnergyEngine.ENERGY_DRINK_COST_COINS} تا سکه لازمه ولی الان ${outcome.remainingCoins} تا سکه داری 🪙⚡",
                        "${prefix}Not enough coins! Energy Drink costs ${EconomyAndEnergyEngine.ENERGY_DRINK_COST_COINS} coins (you have ${outcome.remainingCoins}).",
                    )
                }
                EnergyPurchaseStatus.ALREADY_FULL -> {
                    _syncNotice.value = trTone(
                        lang,
                        "${prefix}انرژی شما هم‌اکنون کامل است.",
                        "${prefix}انرژیت فوله رفیق!",
                        "${prefix}Energy is already full.",
                    )
                }
                EnergyPurchaseStatus.SUCCESS -> {
                    soundManager.playVictoryChime()
                    val boosted = outcome.energyState
                    _syncNotice.value = trTone(
                        lang,
                        "${prefix}نوشابه انرژی‌زا (${EconomyAndEnergyEngine.ENERGY_DRINK_COST_COINS} سکه) فعال شد! ${boosted.currentEnergy} انرژی (نوار نارنجی تا رسیدن به ۱۰).",
                        "${prefix}دوپینگ انرژی‌زا به قیمت ${EconomyAndEnergyEngine.ENERGY_DRINK_COST_COINS} سکه زدی! ${boosted.currentEnergy} تا انرژی آتشین پر شد و تا ۱۰ نارنجیه! ⚡🧡😂",
                        "${prefix}Energy Drink purchased (-${EconomyAndEnergyEngine.ENERGY_DRINK_COST_COINS} coins)! ${boosted.currentEnergy} energy active (orange bar until 10).",
                    )
                }
            }
        }
    }

    fun grantSupportAdReward() {
        soundManager.playVictoryChime()
        val lang = settings.value.language
        viewModelScope.launch {
            val reward = EconomyAndEnergyEngine.REWARDED_AD_SHOWCASE_COINS
            val newBalance = repository.grantAdShowcaseSupportCoins(reward)
            _syncNotice.value = trTone(
                lang,
                "ممنون از حمایت شما! +$reward سکه هدیه به حساب اضافه شد (موجودی: $newBalance سکه).",
                "دمت گرم رفیق! بخاطر حمایتت +$reward سکه طلایی رفت تو جیبت (کل سکه: $newBalance) 🪙💛",
                "Thanks for supporting the app! +$reward bonus coins added (Balance: $newBalance).",
            )
        }
    }

    fun clearPromoRedeemState() {
        _promoRedeemState.value = null
    }

    fun redeemPromoCode(rawCode: String) {
        val lang = settings.value.language
        viewModelScope.launch {
            val outcome = repository.redeemPromoCode(rawCode)
            _promoRedeemState.value = outcome
            when (outcome.status) {
                PromoCodeRedeemStatus.EMPTY_CODE -> {
                    soundManager.playTap()
                    _syncNotice.value = tr(
                        lang,
                        "لطفاً ابتدا کد جایزه را وارد کنید.",
                        "Please enter a gift code first.",
                    )
                }
                PromoCodeRedeemStatus.INVALID_CODE -> {
                    soundManager.playDefeatTone()
                    _syncNotice.value = tr(
                        lang,
                        "کد جایزه واردشده معتبر نیست.",
                        "The entered gift code is invalid.",
                    )
                }
                PromoCodeRedeemStatus.ALREADY_REDEEMED -> {
                    soundManager.playTap()
                    _syncNotice.value = tr(
                        lang,
                        "این کد جایزه قبلاً برای حساب شما ثبت شده است.",
                        "This gift code has already been redeemed.",
                    )
                }
                PromoCodeRedeemStatus.SUCCESS -> {
                    soundManager.playVictoryChime()
                    val reward = outcome.reward
                    val rewardPartsFa = buildList {
                        if ((reward?.coffeeEnergy ?: 0) > 0) add("+${reward!!.coffeeEnergy} قهوه")
                        if ((reward?.hearts ?: 0) > 0) add("+${reward!!.hearts} قلب")
                        if ((reward?.levelUpXp ?: 0) > 0) add("+${reward!!.levelUpXp} امتیاز سطح")
                        if ((reward?.coins ?: 0) > 0) add("+${reward!!.coins} سکه")
                    }.joinToString(" • ")
                    val rewardPartsEn = buildList {
                        if ((reward?.coffeeEnergy ?: 0) > 0) add("+${reward!!.coffeeEnergy} Coffee")
                        if ((reward?.hearts ?: 0) > 0) add("+${reward!!.hearts} Hearts")
                        if ((reward?.levelUpXp ?: 0) > 0) add("+${reward!!.levelUpXp} Level XP")
                        if ((reward?.coins ?: 0) > 0) add("+${reward!!.coins} Coins")
                    }.joinToString(" • ")
                    val levelUpNoteFa = if (outcome.leveledUp) {
                        " 🎉 ارتقا به سطح ${outcome.newLevel} و شارژ کامل ۱۰ قهوه!"
                    } else {
                        ""
                    }
                    val levelUpNoteEn = if (outcome.leveledUp) {
                        " 🎉 Leveled up to Lv.${outcome.newLevel} (10 Coffee refilled)!"
                    } else {
                        ""
                    }
                    _syncNotice.value = tr(
                        lang,
                        "هدیه با موفقیت دریافت شد: $rewardPartsFa$levelUpNoteFa",
                        "Gift redeemed: $rewardPartsEn$levelUpNoteEn",
                    )
                }
            }
        }
    }

    fun claimDailyPromoTier(tier: DailyPromoTier) {
        val lang = settings.value.language
        viewModelScope.launch {
            val (granted, newBalance) = repository.claimDailyPromoTier(tier)
            if (granted) {
                soundManager.playVictoryChime()
                _syncNotice.value = trTone(
                    lang,
                    "پکیج ${tier.titleFa} دریافت شد! +${tier.coinReward} سکه به حساب اضافه شد (موجودی: $newBalance سکه).",
                    "ایول! ${tier.titleFa} رو زدی تو رگ و +${tier.coinReward} سکه طلایی گرفتی (کل سکه: $newBalance) 🪙✨",
                    "${tier.titleEn} claimed! +${tier.coinReward} bonus coins added (Balance: $newBalance).",
                )
            } else {
                soundManager.playTap()
                _syncNotice.value = trTone(
                    lang,
                    "پاداش امروز این پکیج قبلاً دریافت شده است (بازنشانی ساعت ۰۰:۰۰ بامداد).",
                    "این پکیج رو امروز گرفتی رفیق! فردا ساعت ۱۲ شب دوباره باز میشه 🕛",
                    "Today's reward for ${tier.titleEn} was already claimed. Resets at midnight.",
                )
            }
        }
    }

    fun refreshDailyLeaderboard(showLoading: Boolean = true) {
        viewModelScope.launch {
            val todayKey = DailyChallengeEngine.todayUtcDateKey()
            val user = authHelper.currentSignedInProfile()
            if (user == null) {
                _isDailyOfflineFallback.value = true
                _isLoadingDailyLeaderboard.value = false
                _dailyLeaderboardError.value = null
                return@launch
            }
            if (showLoading) {
                _isLoadingDailyLeaderboard.value = true
            }
            _dailyLeaderboardError.value = null
            dailyRepository.fetchDailyLeaderboard(todayKey)
                .onSuccess { entries ->
                    _dailyRemoteEntries.value = entries
                    _isDailyOfflineFallback.value = false
                    _dailyLeaderboardError.value = null
                    repository.saveCachedDailyLeaderboard(todayKey, entries)
                }
                .onFailure { err ->
                    _isDailyOfflineFallback.value = true
                    _dailyLeaderboardError.value = err.message
                }
            _isLoadingDailyLeaderboard.value = false
        }
    }

    fun syncPendingOfflineProgress() {
        soundManager.playTap()
        viewModelScope.launch {
            syncPendingOfflineProgressInternal(showNotice = true)
            refreshDailyLeaderboard(showLoading = true)
        }
    }

    private suspend fun syncPendingOfflineProgressInternal(showNotice: Boolean) {
        val currentUser = authHelper.currentSignedInProfile()
        if (currentUser == null) {
            if (showNotice) {
                _syncNotice.value = tr(
                    settings.value.language,
                    "داده در حافظه محلی ذخیره است؛ برای همگام‌سازی با کلود وارد حساب گوگل شوید.",
                    "Progress is cached locally; sign in with Google to sync to the cloud.",
                )
            }
            return
        }

        val currentStats = stats.value
        val online = _onlineLobbyState.value
        val resolvedEmail = currentStats.googleEmail.ifBlank { online.email.ifBlank { currentUser.email } }
        val resolvedPhotoUrl = currentStats.googlePhotoUrl.ifBlank { online.photoUrl.ifBlank { currentUser.photoUrl } }
        val resolvedDisplayName = currentStats.playerName.ifBlank { online.displayName.ifBlank { currentUser.displayName } }
        var allSynced = true
        val profileRes = onlineRepository.syncUserProfile(
            uid = currentUser.uid,
            displayName = resolvedDisplayName,
            email = resolvedEmail,
            photoUrl = resolvedPhotoUrl,
            customPhotoBase64 = currentStats.customPhotoBase64,
            avatar = currentStats.avatar,
            totalWins = currentStats.totalWins,
            totalCareerScore = currentStats.totalCareerScore,
        )
        if (profileRes.isFailure) {
            allSynced = false
        }

        val completions = repository.dailyCompletionsFlow.first()
        completions.values.filter { !it.syncedToCloud }.forEach { pending ->
            val dailyRes = dailyRepository.submitDailyEntry(
                uid = currentUser.uid,
                displayName = resolvedDisplayName,
                avatar = currentStats.avatar,
                photoUrl = resolvedPhotoUrl,
                customPhotoBase64 = currentStats.customPhotoBase64,
                submission = pending,
            )
            if (dailyRes.isSuccess) {
                repository.markDailyChallengeSynced(pending.dateKey)
            } else {
                allSynced = false
            }
        }

        if (allSynced) {
            repository.markCloudProgressSynced()
            if (showNotice) {
                _syncNotice.value = tr(
                    settings.value.language,
                    "تمام پیشرفت‌ها و امتیاز چالش روزانه با ابر همگام شد.",
                    "All offline progress and daily scores synced to cloud.",
                )
            }
        } else if (showNotice) {
            _syncNotice.value = tr(
                settings.value.language,
                "اتصال برقرار نشد؛ پیشرفت شما در حافظه محلی ایمن باقی ماند.",
                "Offline right now — your progress remains safely cached locally.",
            )
        }
    }

    fun onAllCategoriesCompletedInRound() {
        soundManager.playAchievementUnlock()
    }

    fun startNextRound() {
        val lastResult = _currentRoundResult.value
        val mode = lastResult?.gameMode ?: _selectedGameMode.value
        val variant = lastResult?.gameVariant ?: settings.value.gameVariant
        val prevRounds = _completedRounds.value

        if (prevRounds.size >= activeMatchTotalRounds) {
            finalizeMatchSummary()
            return
        }

        val currentSettings = settings.value
        val effectiveDuration = effectiveDurationForVariant(currentSettings, variant)
        val used = prevRounds.flatMap { listOfNotNull(it.targetLetter, it.secondaryTargetLetter) }
        val nextLetter = pickNextLetter(currentSettings, used, forceRandom = variant == GameVariant.TURBO)
        val nextSecondLetter = if (variant.usesDualLetters()) {
            pickSecondaryLetter(
                currentSettings = currentSettings,
                primaryLetter = nextLetter,
                usedLetters = used,
                variant = variant,
            )
        } else {
            null
        }
        val nextUsed = used + listOfNotNull(nextLetter, nextSecondLetter)
        val nextRoundNumber = prevRounds.size + 1

        if (mode == GameMode.ONLINE) {
            val online = _onlineLobbyState.value
            val room = lastObservedOnlineRoom
            if (online.role != LocalRole.HOST || room == null) {
                _syncNotice.value = tr(
                    settings.value.language,
                    "منتظر شروع دور بعدی توسط میزبان بمانید.",
                    "Wait for the host to start the next round.",
                )
                return
            }
            viewModelScope.launch {
                onlineRepository.startOnlineRound(
                    roomCode = room.roomCode,
                    roundNumber = nextRoundNumber,
                    totalRounds = activeMatchTotalRounds,
                    targetLetter = nextLetter,
                    secondaryTargetLetter = nextSecondLetter,
                    timerSeconds = effectiveDuration,
                    variant = variant,
                    selectedRefereeId = room.selectedRefereeId,
                    refereeName = room.refereeName,
                    playersMap = room.players,
                )
            }
            return
        }

        if (mode == GameMode.LOCAL_NETWORK) {
            val lobby = localLobbyState.value
            if (lobby.status != LocalConnectionStatus.CONNECTED) {
                _syncNotice.value = tr(
                    settings.value.language,
                    "ارتباط شبکه محلی قطع شده است.",
                    "Local network connection was lost.",
                )
                return
            }
            if (lobby.role != LocalRole.HOST) {
                _syncNotice.value = tr(
                    settings.value.language,
                    "منتظر شروع دور بعدی توسط میزبان بمانید.",
                    "Wait for the host to start the next round.",
                )
                return
            }
            val latestRoster = (lastResult?.participants?.takeIf { it.isNotEmpty() } ?: lobby.participants)
                .map { it.copy(hasSubmittedRound = false, lastRoundScore = 0) }
            val refereeId = lastResult?.selectedRefereeId ?: lobby.selectedRefereeId
            val refereeName = resolveRefereeName(refereeId, lastResult?.refereeName.orEmpty(), latestRoster)
            val opponent = latestRoster.firstOrNull { !it.isHost }?.name ?: (lobby.opponentName ?: "حریف شبکه محلی")
            viewModelScope.launch {
                val sent = localSyncManager.sendMessage(
                    SyncMessage.RoundStart(
                        roundNumber = nextRoundNumber,
                        totalRounds = activeMatchTotalRounds,
                        targetLetter = nextLetter,
                        timerSeconds = effectiveDuration,
                        isNewMatch = false,
                        secondaryTargetLetter = nextSecondLetter,
                        gameVariant = variant,
                        selectedRefereeId = refereeId,
                        refereeName = refereeName,
                        participants = latestRoster,
                    )
                )
                if (!sent) {
                    _syncNotice.value = tr(
                        settings.value.language,
                        "خطا در ارسال شروع دور جدید.",
                        "Failed to send next round signal.",
                    )
                    return@launch
                }
                _currentRoundResult.value = null
                startRound(
                    roundNumber = nextRoundNumber,
                    totalRounds = activeMatchTotalRounds,
                    letter = nextLetter,
                    durationSeconds = effectiveDuration,
                    usedLetters = nextUsed,
                    gameMode = GameMode.LOCAL_NETWORK,
                    opponentName = opponent,
                    isHost = true,
                    secondaryTargetLetter = nextSecondLetter,
                    gameVariant = variant,
                    participants = latestRoster,
                    selectedRefereeId = refereeId,
                    refereeName = refereeName,
                    localPlayerId = lobby.localPlayerId,
                )
            }
            return
        }

        _currentRoundResult.value = null
        val soloRefChoice = lastResult?.selectedRefereeId ?: currentSettings.soloRefereeChoice
        val refName = if (soloRefChoice == REFEREE_SELF) {
            stats.value.playerName
        } else {
            tr(currentSettings.language, "داور هوشمند", "Auto Referee")
        }
        startRound(
            roundNumber = nextRoundNumber,
            totalRounds = activeMatchTotalRounds,
            letter = nextLetter,
            durationSeconds = effectiveDuration,
            usedLetters = nextUsed,
            gameMode = GameMode.AI,
            opponentName = "حریف هوشمند",
            isHost = true,
            secondaryTargetLetter = nextSecondLetter,
            gameVariant = variant,
            selectedRefereeId = soloRefChoice,
            refereeName = refName,
            localPlayerId = "local",
        )
    }

    private fun resolveRefereeName(
        refereeId: String,
        fallbackName: String,
        participants: List<MultiplayerParticipant>,
    ): String {
        if (refereeId == REFEREE_AUTO || refereeId.isBlank()) {
            return tr(settings.value.language, "داور هوشمند", "Auto Referee")
        }
        if (refereeId == REFEREE_SELF) {
            return stats.value.playerName
        }
        return participants.firstOrNull { it.id == refereeId }?.name
            ?: fallbackName.ifBlank { tr(settings.value.language, "داور انتخابی", "Selected Referee") }
    }

    private fun effectiveDurationForVariant(currentSettings: GameSettings, variant: GameVariant): Int {
        return if (variant == GameVariant.TURBO) 60 else currentSettings.timerSeconds
    }

    private fun resetMatchBuffers(keepOnlineRoom: Boolean = false) {
        _completedRounds.value = emptyList()
        _currentRoundResult.value = null
        _matchSummary.value = null
        matchStatsRecorded = false
        pendingLocalRound = null
        localGraceJob?.cancel()
        pendingLocalSubmissionsByRound.clear()
        completedLocalSubmissionsByRound.clear()
        completedLocalParticipantsByRound.clear()
        localVerdictsByRound.clear()
        localPeerStoppedRounds.clear()
        localLastStopNoticeRound = -1
        localSyncManager.setWaitingForOpponentAnswers(false)
        if (!keepOnlineRoom) {
            onlineGraceJob?.cancel()
            onlineLastStopNoticeRound = -1
            onlineTransitionedResultRound = -1
        }
    }

    private fun pickNextLetter(
        currentSettings: GameSettings,
        usedLetters: List<String>,
        forceRandom: Boolean = false,
    ): String {
        if (!forceRandom && currentSettings.letterPickMode == LetterPickMode.MANUAL_CHOICE) {
            return currentSettings.manualLetter.takeIf { it in PERSIAN_ALPHABET } ?: "م"
        }
        val pool = currentSettings.selectedLetters.filter { it in PERSIAN_ALPHABET }
            .ifEmpty { PERSIAN_ALPHABET }
        val unusedPool = pool.filterNot { it in usedLetters }
        val candidates = unusedPool.ifEmpty { pool }
        return candidates.random()
    }

    private fun pickSecondaryLetter(
        currentSettings: GameSettings,
        primaryLetter: String,
        usedLetters: List<String>,
        variant: GameVariant = GameVariant.HYBRID,
    ): String {
        if (
            variant != GameVariant.TURBO &&
            currentSettings.letterPickMode == LetterPickMode.MANUAL_CHOICE &&
            currentSettings.manualSecondaryLetter in PERSIAN_ALPHABET &&
            currentSettings.manualSecondaryLetter != primaryLetter
        ) {
            return currentSettings.manualSecondaryLetter
        }
        val selectedPool = currentSettings.selectedLetters
            .filter { it in PERSIAN_ALPHABET && it != primaryLetter }
            .ifEmpty { PERSIAN_ALPHABET.filter { it != primaryLetter } }
        val unused = selectedPool.filterNot { it in usedLetters }
        val candidates = unused.ifEmpty { selectedPool }
        return if (variant == GameVariant.CHALLENGER) {
            WordBank.pickChallengerPartner(primaryLetter, candidates) ?: candidates.random()
        } else {
            candidates.random()
        }
    }

    private fun startRound(
        roundNumber: Int,
        totalRounds: Int,
        letter: String,
        durationSeconds: Int,
        usedLetters: List<String>,
        gameMode: GameMode,
        opponentName: String,
        isHost: Boolean,
        secondaryTargetLetter: String? = null,
        gameVariant: GameVariant = GameVariant.CLASSIC,
        participants: List<MultiplayerParticipant> = emptyList(),
        selectedRefereeId: String = REFEREE_AUTO,
        refereeName: String = "",
        localPlayerId: String = "local",
        onlineRoomCode: String = "",
        activeCategories: List<Category> = Category.entries,
        isDailyChallenge: Boolean = false,
        dailyDateKey: String = "",
    ) {
        timerJob?.cancel()
        draftSaveJob?.cancel()
        geminiJudgeJob?.cancel()
        geminiSoloHelperJob?.cancel()
        unbeatableBotJob?.cancel()
        _geminiJudgeState.value = GeminiJudgeUiState.Idle
        _geminiSoloHelperState.value = GeminiTextAssistUiState.Idle
        _unbeatableBotAnswers.value = emptyMap()
        _isUnbeatableBotGenerating.value = false
        pendingLocalRound = null
        localSyncManager.setWaitingForOpponentAnswers(false)

        val initialRound = ActiveRoundState(
            roundNumber = roundNumber,
            totalRounds = totalRounds,
            targetLetter = letter,
            totalDurationSeconds = durationSeconds,
            remainingSeconds = durationSeconds,
            answers = activeCategories.associateWith { "" },
            usedLetters = usedLetters,
            gameMode = gameMode,
            opponentName = opponentName,
            isHost = isHost,
            secondaryTargetLetter = secondaryTargetLetter,
            gameVariant = gameVariant,
            participants = participants,
            selectedRefereeId = selectedRefereeId,
            refereeName = refereeName,
            localPlayerId = localPlayerId,
            onlineRoomCode = onlineRoomCode,
            activeCategories = activeCategories,
            isDailyChallenge = isDailyChallenge,
            dailyDateKey = dailyDateKey,
        )
        _activeRound.value = initialRound
        activeRoundStartedAtMs = System.currentTimeMillis()
        val currentSettings = settings.value
        if (gameMode == GameMode.AI) {
            viewModelScope.launch { repository.saveActiveRoundDraft(initialRound) }
            if (currentSettings.botDifficulty == BotDifficulty.UNBEATABLE) {
                unbeatableBotJob = viewModelScope.launch {
                    _isUnbeatableBotGenerating.value = true
                    try {
                        val res = geminiRepository.generateUnbeatableBotAnswers(
                            targetLetter = letter,
                            secondaryTargetLetter = secondaryTargetLetter,
                            gameVariant = gameVariant,
                            categories = activeCategories,
                            language = currentSettings.language,
                            aiSettings = currentSettings,
                        )
                        res.onSuccess { answers ->
                            _unbeatableBotAnswers.value = answers
                        }.onFailure { err ->
                            _syncNotice.value = err.localizedMessage ?: tr(
                                currentSettings.language,
                                "خطا در اتصال آنلاین حریف شکست‌ناپذیر! اینترنت یا VPN و فعال بودن هوش مصنوعی را بررسی کنید.",
                                "Unbeatable Online AI failed to connect. Check Internet/VPN and AI Studio settings.",
                            )
                        }
                    } finally {
                        _isUnbeatableBotGenerating.value = false
                    }
                }
            }
        }
        soundManager.playLetterStart()

        val soloBotPaceSeconds = if (gameMode == GameMode.AI) {
            EconomyAndEnergyEngine.botPaceSeconds(currentSettings.botDifficulty, currentSettings.aiBotSpeedLevel)
        } else {
            Int.MAX_VALUE
        }

        if (durationSeconds > 0 || gameMode == GameMode.AI) {
            timerJob = viewModelScope.launch {
                var remaining = durationSeconds
                var elapsed = 0
                while (durationSeconds <= 0 || remaining > 0) {
                    delay(1000L)
                    elapsed += 1
                    if (durationSeconds > 0) {
                        remaining -= 1
                        _activeRound.update { state ->
                            state?.copy(remainingSeconds = remaining)
                        }
                        if (remaining in 1..10) {
                            soundManager.playTickWarning()
                        }
                    }
                    if (gameMode == GameMode.AI && elapsed >= soloBotPaceSeconds) {
                        _syncNotice.value = trTone(
                            settings.value.language,
                            "حریف هوشمند تمام دسته‌ها را تکمیل کرد و «استپ!» زد.",
                            "حریف با سرعت نور نوشت و «استپ!» زد! ⏱️⚡",
                            "AI opponent finished writing and pressed STOP!",
                        )
                        submitCurrentRound(triggeredByPeerStop = true)
                        return@launch
                    }
                }
                submitCurrentRound(triggeredByPeerStop = false)
            }
        }
    }

    fun updateAnswer(category: Category, value: String) {
        _activeRound.update { current ->
            current?.copy(
                answers = current.answers.toMutableMap().apply {
                    this[category] = value
                }
            )
        }
        val current = _activeRound.value
        if (current != null && current.gameMode == GameMode.AI) {
            draftSaveJob?.cancel()
            draftSaveJob = viewModelScope.launch {
                delay(450L)
                repository.saveActiveRoundDraft(_activeRound.value)
            }
        }
    }

    fun submitCurrentRound(triggeredByPeerStop: Boolean = false) {
        timerJob?.cancel()
        val round = _activeRound.value ?: return

        if (round.gameMode == GameMode.ONLINE) {
            val room = lastObservedOnlineRoom ?: return
            val myUid = round.localPlayerId.ifBlank { _onlineLobbyState.value.uid }
            val myEntry = room.players[myUid] ?: return
            if (myEntry.submittedRound >= round.roundNumber && _onlineLobbyState.value.waitingForOthers) {
                return
            }
            soundManager.playRoundStop()
            _onlineLobbyState.update { it.copy(waitingForOthers = true) }
            viewModelScope.launch {
                if (!triggeredByPeerStop && room.stoppedByUid.isBlank()) {
                    onlineRepository.pressStop(room.roomCode, myUid, myEntry.name)
                }
                onlineRepository.submitPlayerAnswers(
                    roomCode = room.roomCode,
                    entry = myEntry,
                    roundNumber = round.roundNumber,
                    answers = round.answers,
                )
            }
            return
        }

        if (round.gameMode == GameMode.LOCAL_NETWORK) {
            if (pendingLocalRound?.roundNumber == round.roundNumber) {
                return
            }
            soundManager.playRoundStop()
            pendingLocalRound = round
            localSyncManager.setWaitingForOpponentAnswers(true)
            val myId = round.localPlayerId.ifBlank { localLobbyState.value.localPlayerId }
            val myName = stats.value.playerName

            viewModelScope.launch {
                if (!triggeredByPeerStop && localLastStopNoticeRound != round.roundNumber) {
                    localLastStopNoticeRound = round.roundNumber
                    localSyncManager.sendMessage(
                        SyncMessage.StopPressed(
                            roundNumber = round.roundNumber,
                            byPlayerId = myId,
                            byPlayerName = myName,
                        )
                    )
                }

                if (round.isHost) {
                    val mapForRound = pendingLocalSubmissionsByRound.getOrPut(round.roundNumber) { mutableMapOf() }
                    mapForRound[myId] = round.answers
                    checkHostCompleteLocalRound(round.roundNumber, scheduleGrace = true)
                } else {
                    localSyncManager.sendMessage(
                        SyncMessage.RoundAnswers(
                            roundNumber = round.roundNumber,
                            playerId = myId,
                            playerName = myName,
                            answers = round.answers,
                        )
                    )
                }
            }
            return
        }

        // AI Solo Mode (including Daily Challenge)
        soundManager.playRoundStop()
        draftSaveJob?.cancel()
        _activeRound.value = null
        val difficulty = settings.value.botDifficulty
        val smartness = settings.value.aiBotSmartnessLevel
        val elapsedSeconds = if (round.totalDurationSeconds > 0) {
            (round.totalDurationSeconds - round.remainingSeconds).coerceAtLeast(1)
        } else if (activeRoundStartedAtMs > 0L) {
            ((System.currentTimeMillis() - activeRoundStartedAtMs) / 1000L).toInt().coerceAtLeast(1)
        } else {
            0
        }
        val roundTimedOut = round.totalDurationSeconds > 0 && round.remainingSeconds <= 0

        viewModelScope.launch {
            if (difficulty == BotDifficulty.UNBEATABLE && unbeatableBotJob?.isActive == true) {
                withTimeoutOrNull(6_000L) {
                    unbeatableBotJob?.join()
                }
            }
            val onlineBotWords = if (difficulty == BotDifficulty.UNBEATABLE) {
                _unbeatableBotAnswers.value
            } else {
                emptyMap()
            }
            val evaluations = RoundEvaluator.evaluateAgainstBot(
                targetLetter = round.targetLetter,
                playerAnswers = round.answers,
                difficulty = difficulty,
                secondaryTargetLetter = round.secondaryTargetLetter,
                gameVariant = round.gameVariant,
                categories = round.activeCategories,
                preGeneratedBotAnswers = onlineBotWords,
                smartnessLevel = smartness,
            )
            val isSelfRef = round.selectedRefereeId == REFEREE_SELF
            val opponentDisplay = if (difficulty == BotDifficulty.UNBEATABLE) {
                tr(settings.value.language, "حریف شکست‌ناپذیر (${settings.value.aiProvider.shortFa})", "Unbeatable (${settings.value.aiProvider.shortEn})")
            } else {
                "حریف هوشمند"
            }
            val result = RoundResult(
                roundNumber = round.roundNumber,
                totalRounds = round.totalRounds,
                targetLetter = round.targetLetter,
                evaluations = evaluations,
                playerRoundScore = evaluations.sumOf { it.playerScore },
                botRoundScore = evaluations.sumOf { it.botScore },
                gameMode = GameMode.AI,
                opponentName = opponentDisplay,
                isHost = true,
                secondaryTargetLetter = round.secondaryTargetLetter,
                gameVariant = round.gameVariant,
                selectedRefereeId = round.selectedRefereeId,
                refereeName = round.refereeName,
                isLocalUserReferee = isSelfRef,
                localPlayerId = "local",
                isDailyChallenge = round.isDailyChallenge,
                dailyDateKey = round.dailyDateKey,
                elapsedSeconds = elapsedSeconds,
            )

            _currentRoundResult.value = result
            _completedRounds.update { it + result }

            if (round.roundNumber >= round.totalRounds) {
                prepareMatchSummary()
            }

            repository.saveActiveRoundDraft(null)
            val newlyUnlocked = repository.recordRoundAchievements(
                roundResult = result,
                remainingSecondsAtStop = round.remainingSeconds,
                triggeredByPeerStop = triggeredByPeerStop,
            )
            repository.recordRoundAnalytics(
                roundResult = result,
                elapsedSeconds = elapsedSeconds,
                triggeredByPeerStop = triggeredByPeerStop,
                timedOut = roundTimedOut,
            )
            announceUnlockedAchievements(newlyUnlocked)
            if (round.isDailyChallenge && round.dailyDateKey.isNotBlank()) {
                val submission = DailyChallengeSubmission(
                    dateKey = round.dailyDateKey,
                    targetLetter = round.targetLetter,
                    categoryIds = round.activeCategories.map { it.id },
                    score = result.playerRoundScore,
                    validCount = evaluations.count { it.isPlayerValid },
                    elapsedSeconds = elapsedSeconds,
                    completedAtMs = System.currentTimeMillis(),
                    syncedToCloud = false,
                )
                repository.saveDailyChallengeCompletion(submission)
                val user = authHelper.currentSignedInProfile()
                if (user != null) {
                    _isSubmittingDailyScore.value = true
                    val latest = stats.value
                    val submitRes = dailyRepository.submitDailyEntry(
                        uid = user.uid,
                        displayName = latest.playerName.ifBlank { user.displayName },
                        avatar = latest.avatar,
                        photoUrl = latest.googlePhotoUrl.ifBlank { user.photoUrl },
                        customPhotoBase64 = latest.customPhotoBase64,
                        submission = submission,
                    )
                    if (submitRes.isSuccess) {
                        repository.markDailyChallengeSynced(submission.dateKey)
                        refreshDailyLeaderboard(showLoading = false)
                    } else {
                        _isDailyOfflineFallback.value = true
                    }
                    _isSubmittingDailyScore.value = false
                } else {
                    _isDailyOfflineFallback.value = true
                }
            }
        }
    }

    private fun checkHostCompleteLocalRound(roundNumber: Int, scheduleGrace: Boolean) {
        val localRound = pendingLocalRound ?: return
        if (localRound.roundNumber != roundNumber || !localRound.isHost) return
        val submissions = pendingLocalSubmissionsByRound[roundNumber] ?: return
        val expectedRoster = if (localLobbyState.value.participants.isNotEmpty()) {
            localLobbyState.value.participants
        } else {
            localRound.participants
        }
        val expectedIds = expectedRoster.map { it.id }.toSet()
        if (expectedIds.isNotEmpty() && expectedIds.all { it in submissions.keys }) {
            localGraceJob?.cancel()
            finalizeHostLocalRound(localRound, expectedRoster, submissions)
        } else if (scheduleGrace && localGraceJob?.isActive != true) {
            localGraceJob = viewModelScope.launch {
                delay(2_500L)
                val stillPending = pendingLocalRound ?: return@launch
                if (stillPending.roundNumber == roundNumber) {
                    val latestRoster = if (localLobbyState.value.participants.isNotEmpty()) {
                        localLobbyState.value.participants
                    } else {
                        stillPending.participants
                    }
                    val latestSubs = pendingLocalSubmissionsByRound[roundNumber] ?: mutableMapOf()
                    finalizeHostLocalRound(stillPending, latestRoster, latestSubs)
                }
            }
        }
    }

    private fun finalizeHostLocalRound(
        localRound: ActiveRoundState,
        roster: List<MultiplayerParticipant>,
        submissions: MutableMap<String, Map<Category, String>>,
    ) {
        val frozenSubmissions = roster.associate { p ->
            p.id to (submissions[p.id] ?: emptyMap())
        }
        pendingLocalSubmissionsByRound.remove(localRound.roundNumber)
        viewModelScope.launch {
            localSyncManager.sendMessage(
                SyncMessage.AllRoundAnswers(
                    roundNumber = localRound.roundNumber,
                    submissions = frozenSubmissions,
                    participants = roster,
                )
            )
            applyLocalMultiPlayerEvaluations(
                localRound = localRound,
                roster = roster,
                submissions = frozenSubmissions,
            )
        }
    }

    private fun applyLocalMultiPlayerEvaluations(
        localRound: ActiveRoundState,
        roster: List<MultiplayerParticipant>,
        submissions: Map<String, Map<Category, String>>,
        verdictOverrides: Map<String, Boolean>? = null,
    ) {
        pendingLocalRound = null
        localSyncManager.setWaitingForOpponentAnswers(false)
        completedLocalSubmissionsByRound[localRound.roundNumber] = submissions
        completedLocalParticipantsByRound[localRound.roundNumber] = roster

        val verdicts = verdictOverrides ?: localVerdictsByRound.getOrPut(localRound.roundNumber) { mutableMapOf() }
        val myId = localRound.localPlayerId.ifBlank { localLobbyState.value.localPlayerId }

        val evalOutput = RoundEvaluator.evaluateMultiPlayer(
            targetLetter = localRound.targetLetter,
            secondaryTargetLetter = localRound.secondaryTargetLetter,
            gameVariant = localRound.gameVariant,
            participants = roster,
            answersByPlayerId = submissions,
            localPlayerId = myId,
            verdicts = verdicts,
        )

        val previousRounds = _completedRounds.value.filter { it.roundNumber < localRound.roundNumber }
        val updatedParticipants = roster.map { p ->
            val delta = evalOutput.roundScoresByPlayerId[p.id] ?: 0
            val prevTotal = previousRounds.sumOf { r ->
                r.participants.firstOrNull { it.id == p.id }?.lastRoundScore ?: 0
            }
            p.copy(
                lastRoundScore = delta,
                totalScore = prevTotal + delta,
                hasSubmittedRound = true,
                isReferee = p.id == localRound.selectedRefereeId,
            )
        }

        val myScore = evalOutput.roundScoresByPlayerId[myId] ?: 0
        val topOtherScore = evalOutput.roundScoresByPlayerId
            .filterKeys { it != myId }
            .values
            .maxOrNull() ?: 0
        val isLocalRef = localRound.selectedRefereeId == myId
        val lanElapsedSeconds = if (localRound.totalDurationSeconds > 0) {
            (localRound.totalDurationSeconds - localRound.remainingSeconds).coerceAtLeast(1)
        } else if (activeRoundStartedAtMs > 0L) {
            ((System.currentTimeMillis() - activeRoundStartedAtMs) / 1000L).toInt().coerceAtLeast(1)
        } else {
            0
        }
        val lanByPeerStop = localRound.roundNumber in localPeerStoppedRounds
        val lanTimedOut = localRound.totalDurationSeconds > 0 && localRound.remainingSeconds <= 0 && !lanByPeerStop

        val result = RoundResult(
            roundNumber = localRound.roundNumber,
            totalRounds = localRound.totalRounds,
            targetLetter = localRound.targetLetter,
            evaluations = evalOutput.evaluations,
            playerRoundScore = myScore,
            botRoundScore = topOtherScore,
            gameMode = GameMode.LOCAL_NETWORK,
            opponentName = updatedParticipants.firstOrNull { it.id != myId }?.name ?: localRound.opponentName,
            isHost = localRound.isHost,
            secondaryTargetLetter = localRound.secondaryTargetLetter,
            gameVariant = localRound.gameVariant,
            selectedRefereeId = localRound.selectedRefereeId,
            refereeName = localRound.refereeName,
            isLocalUserReferee = isLocalRef,
            localPlayerId = myId,
            participants = updatedParticipants,
            verdicts = verdicts.toMap(),
            elapsedSeconds = lanElapsedSeconds,
        )

        _activeRound.value = null
        _currentRoundResult.value = result
        _completedRounds.update { list ->
            if (list.any { it.roundNumber == result.roundNumber }) {
                list.map { if (it.roundNumber == result.roundNumber) result else it }
            } else {
                list + result
            }
        }

        viewModelScope.launch {
            val newlyUnlocked = repository.recordRoundAchievements(
                roundResult = result,
                remainingSecondsAtStop = localRound.remainingSeconds,
                triggeredByPeerStop = lanByPeerStop,
            )
            repository.recordRoundAnalytics(
                roundResult = result,
                elapsedSeconds = lanElapsedSeconds,
                triggeredByPeerStop = lanByPeerStop,
                timedOut = lanTimedOut,
            )
            announceUnlockedAchievements(newlyUnlocked)
        }

        if (localRound.roundNumber >= localRound.totalRounds) {
            prepareMatchSummary()
        }
    }

    private fun handleIncomingSyncMessage(message: SyncMessage) {
        when (message) {
            is SyncMessage.Hello -> {
                _activeRound.update { current ->
                    current?.copy(opponentName = message.playerName)
                }
            }
            is SyncMessage.RoundStart -> {
                if (message.isNewMatch) {
                    resetMatchBuffers()
                } else {
                    _currentRoundResult.value = null
                }
                activeMatchTotalRounds = message.totalRounds
                val lobby = localLobbyState.value
                val roster = message.participants.ifEmpty { lobby.participants }
                val myId = lobby.localPlayerId
                val opponent = roster.firstOrNull { it.id != myId }?.name ?: (lobby.opponentName ?: "میزبان")
                val refName = resolveRefereeName(message.selectedRefereeId, message.refereeName, roster)
                val used = _completedRounds.value.flatMap { listOfNotNull(it.targetLetter, it.secondaryTargetLetter) } +
                    listOfNotNull(message.targetLetter, message.secondaryTargetLetter)
                _selectedGameMode.value = GameMode.LOCAL_NETWORK
                startRound(
                    roundNumber = message.roundNumber,
                    totalRounds = message.totalRounds,
                    letter = message.targetLetter,
                    durationSeconds = message.timerSeconds,
                    usedLetters = used,
                    gameMode = GameMode.LOCAL_NETWORK,
                    opponentName = opponent,
                    isHost = false,
                    secondaryTargetLetter = message.secondaryTargetLetter,
                    gameVariant = message.gameVariant,
                    participants = roster,
                    selectedRefereeId = message.selectedRefereeId,
                    refereeName = refName,
                    localPlayerId = myId,
                )
            }
            is SyncMessage.StopPressed -> {
                val active = _activeRound.value
                if (active != null && active.gameMode == GameMode.LOCAL_NETWORK && active.roundNumber == message.roundNumber) {
                    localPeerStoppedRounds.add(message.roundNumber)
                    if (localLastStopNoticeRound != message.roundNumber) {
                        localLastStopNoticeRound = message.roundNumber
                        val who = message.byPlayerName.ifBlank { active.opponentName }
                        _syncNotice.value = tr(
                            settings.value.language,
                            "$who دکمه «استپ!» را زد — پاسخ‌ها ثبت شد.",
                            "$who pressed STOP! — Answers submitted.",
                        )
                    }
                    submitCurrentRound(triggeredByPeerStop = true)
                }
            }
            is SyncMessage.RoundAnswers -> {
                val localRound = pendingLocalRound
                if (localRound != null && localRound.isHost && localRound.roundNumber == message.roundNumber) {
                    val pid = message.playerId.ifBlank { "guest" }
                    val mapForRound = pendingLocalSubmissionsByRound.getOrPut(message.roundNumber) { mutableMapOf() }
                    mapForRound[pid] = message.answers
                    checkHostCompleteLocalRound(message.roundNumber, scheduleGrace = true)
                }
            }
            is SyncMessage.AllRoundAnswers -> {
                val localRound = pendingLocalRound ?: _activeRound.value ?: return
                if (localRound.gameMode == GameMode.LOCAL_NETWORK && localRound.roundNumber == message.roundNumber) {
                    val roster = message.participants.ifEmpty { localLobbyState.value.participants }
                    applyLocalMultiPlayerEvaluations(
                        localRound = localRound,
                        roster = roster,
                        submissions = message.submissions,
                    )
                }
            }
            is SyncMessage.RefereeVerdicts -> {
                recomputeLocalRoundWithVerdicts(message.roundNumber, message.verdicts)
            }
            is SyncMessage.LeaveMatch -> {
                if (_activeRound.value?.gameMode == GameMode.LOCAL_NETWORK ||
                    (_currentRoundResult.value?.gameMode == GameMode.LOCAL_NETWORK && _matchSummary.value == null)
                ) {
                    timerJob?.cancel()
                    localGraceJob?.cancel()
                    pendingLocalRound = null
                    pendingLocalSubmissionsByRound.clear()
                    _activeRound.value = null
                    _currentRoundResult.value = null
                    _completedRounds.value = emptyList()
                    _matchSummary.value = null
                    _syncNotice.value = tr(
                        settings.value.language,
                        "ارتباط مسابقه محلی قطع شد و بازی متوقف گردید.",
                        "Local network match disconnected and was stopped.",
                    )
                }
            }
            else -> Unit
        }
    }

    private fun recomputeLocalRoundWithVerdicts(roundNumber: Int, verdicts: Map<String, Boolean>) {
        val currentResult = _completedRounds.value.firstOrNull { it.roundNumber == roundNumber }
            ?: _currentRoundResult.value?.takeIf { it.roundNumber == roundNumber }
            ?: return
        val submissions = completedLocalSubmissionsByRound[roundNumber] ?: return
        val roster = completedLocalParticipantsByRound[roundNumber] ?: currentResult.participants
        if (roster.isEmpty()) return

        localVerdictsByRound[roundNumber] = verdicts.toMutableMap()
        val myId = currentResult.localPlayerId
        val evalOutput = RoundEvaluator.evaluateMultiPlayer(
            targetLetter = currentResult.targetLetter,
            secondaryTargetLetter = currentResult.secondaryTargetLetter,
            gameVariant = currentResult.gameVariant,
            participants = roster,
            answersByPlayerId = submissions,
            localPlayerId = myId,
            verdicts = verdicts,
        )

        val previousRounds = _completedRounds.value.filter { it.roundNumber < roundNumber }
        val updatedParticipants = roster.map { p ->
            val delta = evalOutput.roundScoresByPlayerId[p.id] ?: 0
            val prevTotal = previousRounds.sumOf { r ->
                r.participants.firstOrNull { it.id == p.id }?.lastRoundScore ?: 0
            }
            p.copy(lastRoundScore = delta, totalScore = prevTotal + delta, hasSubmittedRound = true)
        }
        val myScore = evalOutput.roundScoresByPlayerId[myId] ?: 0
        val topOther = evalOutput.roundScoresByPlayerId.filterKeys { it != myId }.values.maxOrNull() ?: 0

        val updatedResult = currentResult.copy(
            evaluations = evalOutput.evaluations,
            playerRoundScore = myScore,
            botRoundScore = topOther,
            participants = updatedParticipants,
            verdicts = verdicts,
        )

        _completedRounds.update { list ->
            list.map { if (it.roundNumber == roundNumber) updatedResult else it }
        }
        if (_currentRoundResult.value?.roundNumber == roundNumber) {
            _currentRoundResult.value = updatedResult
        }
        if (_matchSummary.value != null) {
            prepareMatchSummary(playChime = false)
        }
    }

    fun toggleCategoryValidity(category: Category) {
        val currentResult = _currentRoundResult.value ?: return
        if (!currentResult.isLocalUserReferee) return
        toggleCategoryAnswerVerdict(currentResult.localPlayerId, category)
    }

    fun toggleCategoryAnswerVerdict(playerId: String, category: Category) {
        val currentResult = _currentRoundResult.value ?: return
        if (!currentResult.isLocalUserReferee) return

        soundManager.playTap()
        val key = RoundEvaluator.verdictKey(playerId, category)

        if (currentResult.gameMode == GameMode.AI) {
            val eval = currentResult.evaluations.firstOrNull { it.category == category } ?: return
            if (eval.playerAnswer.isBlank()) return
            val nextValid = !eval.isPlayerValid
            val nextVerdicts = currentResult.verdicts.toMutableMap().apply {
                this[key] = nextValid
            }
            val updatedEvaluations = RoundEvaluator.applyVerdictsToSoloEvaluations(
                evaluations = currentResult.evaluations,
                targetLetter = currentResult.targetLetter,
                secondaryTargetLetter = currentResult.secondaryTargetLetter,
                gameVariant = currentResult.gameVariant,
                verdicts = nextVerdicts,
                localPlayerId = currentResult.localPlayerId,
            )
            val updatedRound = currentResult.copy(
                evaluations = updatedEvaluations,
                playerRoundScore = updatedEvaluations.sumOf { it.playerScore },
                botRoundScore = updatedEvaluations.sumOf { it.botScore },
                verdicts = nextVerdicts,
            )
            _currentRoundResult.value = updatedRound
            _completedRounds.update { list ->
                list.map { if (it.roundNumber == updatedRound.roundNumber) updatedRound else it }
            }
            if (updatedRound.isDailyChallenge && updatedRound.dailyDateKey.isNotBlank()) {
                val updatedSubmission = DailyChallengeSubmission(
                    dateKey = updatedRound.dailyDateKey,
                    targetLetter = updatedRound.targetLetter,
                    categoryIds = updatedRound.evaluations.map { it.category.id },
                    score = updatedRound.playerRoundScore,
                    validCount = updatedRound.evaluations.count { it.isPlayerValid },
                    elapsedSeconds = updatedRound.elapsedSeconds,
                    completedAtMs = System.currentTimeMillis(),
                    syncedToCloud = false,
                )
                viewModelScope.launch {
                    repository.saveDailyChallengeCompletion(updatedSubmission)
                    val user = authHelper.currentSignedInProfile()
                    if (user != null) {
                        val latest = stats.value
                        val submitRes = dailyRepository.submitDailyEntry(
                            uid = user.uid,
                            displayName = latest.playerName.ifBlank { user.displayName },
                            avatar = latest.avatar,
                            photoUrl = latest.googlePhotoUrl.ifBlank { user.photoUrl },
                            customPhotoBase64 = latest.customPhotoBase64,
                            submission = updatedSubmission,
                        )
                        if (submitRes.isSuccess) {
                            repository.markDailyChallengeSynced(updatedSubmission.dateKey)
                            refreshDailyLeaderboard(showLoading = false)
                        }
                    }
                }
            }
            if (_matchSummary.value != null) {
                prepareMatchSummary(playChime = false)
            }
            return
        }

        val currentValid = currentResult.evaluations
            .firstOrNull { it.category == category }
            ?.peerAnswers
            ?.firstOrNull { it.playerId == playerId }
            ?.let { if (it.answer.isBlank()) return else it.isValid }
            ?: return

        val nextVerdicts = currentResult.verdicts.toMutableMap().apply {
            this[key] = !currentValid
        }

        if (currentResult.gameMode == GameMode.LOCAL_NETWORK) {
            recomputeLocalRoundWithVerdicts(currentResult.roundNumber, nextVerdicts)
            viewModelScope.launch {
                localSyncManager.sendMessage(
                    SyncMessage.RefereeVerdicts(
                        roundNumber = currentResult.roundNumber,
                        verdicts = nextVerdicts,
                    )
                )
            }
        } else if (currentResult.gameMode == GameMode.ONLINE) {
            val room = lastObservedOnlineRoom ?: return
            viewModelScope.launch {
                val res = onlineRepository.updateVerdicts(room.roomCode, nextVerdicts)
                res.onFailure { err ->
                    _syncNotice.value = err.message ?: "خطا در ثبت رای داور"
                }
            }
        }
    }

    fun finalizeMatchSummary() {
        val lastMode = _completedRounds.value.lastOrNull()?.gameMode ?: _selectedGameMode.value
        val online = _onlineLobbyState.value
        if (lastMode == GameMode.ONLINE && online.role == LocalRole.HOST && online.roomCode.isNotBlank()) {
            viewModelScope.launch {
                onlineRepository.finishRoom(online.roomCode)
            }
        }
        prepareMatchSummary(playChime = true)
    }

    private fun prepareMatchSummary(playChime: Boolean = true) {
        val rounds = _completedRounds.value
        val playerTotal = rounds.sumOf { it.playerRoundScore }
        val botTotal = rounds.sumOf { it.botRoundScore }
        val mode = rounds.lastOrNull()?.gameMode ?: _selectedGameMode.value
        val variant = rounds.lastOrNull()?.gameVariant ?: settings.value.gameVariant
        val opponentName = rounds.lastOrNull()?.opponentName ?: "حریف هوشمند"
        val existingDelta = _matchSummary.value?.progressionDelta

        val latestParticipants = rounds.lastOrNull()?.participants.orEmpty()
        val standings = if (latestParticipants.isNotEmpty()) {
            latestParticipants.map { p ->
                val sumScore = rounds.sumOf { r ->
                    r.participants.firstOrNull { it.id == p.id }?.lastRoundScore ?: 0
                }
                p.copy(totalScore = sumScore)
            }.sortedByDescending { it.totalScore }
        } else {
            emptyList()
        }

        val myId = rounds.lastOrNull()?.localPlayerId ?: "local"
        val matchOutcome = if (standings.size >= 2) {
            val topScore = standings.first().totalScore
            val myScore = standings.firstOrNull { it.id == myId }?.totalScore ?: playerTotal
            val topCount = standings.count { it.totalScore == topScore }
            when {
                myScore == topScore && topCount == 1 && myScore > 0 -> MatchOutcome.WIN
                myScore == topScore -> MatchOutcome.DRAW
                else -> MatchOutcome.LOSS
            }
        } else {
            when {
                playerTotal > botTotal -> MatchOutcome.WIN
                playerTotal == botTotal -> MatchOutcome.DRAW
                else -> MatchOutcome.LOSS
            }
        }
        val didWin = matchOutcome == MatchOutcome.WIN
        val totalMatchElapsed = rounds.sumOf { it.elapsedSeconds }

        _matchSummary.value = MatchSummary(
            rounds = rounds,
            playerTotalScore = playerTotal,
            botTotalScore = botTotal,
            gameMode = mode,
            opponentName = opponentName,
            progressionDelta = existingDelta,
            gameVariant = variant,
            standings = standings,
        )
        if (!matchStatsRecorded && rounds.isNotEmpty()) {
            matchStatsRecorded = true
            val perfectCount = rounds.count { it.playerRoundScore >= 160 }
            val currentDiff = settings.value.botDifficulty
            viewModelScope.launch {
                val delta = repository.recordMatchResult(
                    playerScore = playerTotal,
                    won = didWin,
                    difficulty = currentDiff,
                    perfectRoundsEarned = perfectCount,
                    gameMode = mode,
                    outcome = matchOutcome,
                    matchElapsedSeconds = totalMatchElapsed,
                    gameVariant = variant,
                )
                val newlyUnlocked = repository.recordMatchAchievements(
                    rounds = rounds,
                    playerTotal = playerTotal,
                    botTotal = botTotal,
                    difficulty = currentDiff,
                    gameMode = mode,
                )
                val existingIds = delta.newlyUnlockedAchievements.mapTo(HashSet()) { it.id }
                val extraAchievements = newlyUnlocked.filter { it.id !in existingIds }
                val extraAchCoins = extraAchievements.sumOf { it.coinReward }
                val mergedDelta = delta.copy(
                    coinBreakdown = delta.coinBreakdown.copy(
                        achievementCoins = delta.coinBreakdown.achievementCoins + extraAchCoins,
                    ),
                    newlyUnlockedAchievements = delta.newlyUnlockedAchievements + extraAchievements,
                )
                val allNewlyUnlocked = mergedDelta.newlyUnlockedAchievements
                announceUnlockedAchievements(allNewlyUnlocked)
                if (mergedDelta.leveledUp && allNewlyUnlocked.isEmpty()) {
                    val lang = settings.value.language
                    _syncNotice.value = tr(
                        lang,
                        "🎉 تبریک! به سطح ${mergedDelta.newLevel.level} (${mergedDelta.newLevel.titleFa}) رسیدید و نوار انرژی قهوه به ۱۰ پر شد! ☕✨",
                        "🎉 Level Up! Reached Lv.${mergedDelta.newLevel.level} and Coffee Energy refilled to 10! ☕✨",
                    )
                }
                val updatedStats = stats.value
                if (updatedStats.isGoogleSignedIn) {
                    onlineRepository.syncUserProfile(
                        uid = updatedStats.googleUid,
                        displayName = updatedStats.playerName,
                        email = updatedStats.googleEmail,
                        photoUrl = updatedStats.googlePhotoUrl,
                        customPhotoBase64 = updatedStats.customPhotoBase64,
                        avatar = updatedStats.avatar,
                        totalWins = updatedStats.totalWins,
                        totalCareerScore = updatedStats.totalCareerScore,
                    )
                }
                _matchSummary.update { current ->
                    current?.copy(progressionDelta = mergedDelta)
                }
                val normalizedEnergy = EconomyAndEnergyEngine.normalizeEnergyForDate(energyState.value)
                if (normalizedEnergy.isExhausted) {
                    delay(850L)
                    if (_matchSummary.value != null && energyState.value.isExhausted) {
                        _showTiredEnergyDialog.value = true
                    }
                }
            }
        }
        if (playChime) {
            if (didWin || playerTotal >= botTotal) {
                soundManager.playVictoryChime()
            } else {
                soundManager.playDefeatTone()
            }
        }
    }

    private fun announceUnlockedAchievements(newlyUnlocked: List<AchievementDefinition>) {
        if (newlyUnlocked.isEmpty()) return
        soundManager.playAchievementUnlock()
        val lang = settings.value.language
        val voc = PersianHumorAndPersonaEngine.vocative(currentPersona(), lang)
        val prefix = if (voc != null) "$voc، " else ""
        val firstTitle = tr(lang, newlyUnlocked.first().titleFa, newlyUnlocked.first().titleEn)
        val totalAchCoins = newlyUnlocked.sumOf { it.coinReward }
        _syncNotice.value = if (newlyUnlocked.size == 1) {
            trTone(
                lang,
                "${prefix}اچیومنت جدید باز شد: $firstTitle (+$totalAchCoins سکه)",
                "${prefix}ایول! این اچیومنتو قاپیدی: $firstTitle (+$totalAchCoins سکه طلا) 🏆😂",
                "${prefix}Achievement Unlocked: $firstTitle (+$totalAchCoins coins)",
            )
        } else {
            trTone(
                lang,
                "${prefix}${newlyUnlocked.size} اچیومنت جدید باز شد (+$totalAchCoins سکه)",
                "${prefix}باریکلا! ${newlyUnlocked.size} تا اچیومنت جدیدو با هم درو کردی (+$totalAchCoins سکه) 🏆🔥",
                "${prefix}${newlyUnlocked.size} Achievements Unlocked (+$totalAchCoins coins)",
            )
        }
    }

    fun abandonActiveGame() {
        val activeMode = _activeRound.value?.gameMode
        val resultMode = _currentRoundResult.value?.gameMode
        val summaryMode = _matchSummary.value?.gameMode
        val wasLocalActiveMidMatch = (activeMode == GameMode.LOCAL_NETWORK) ||
            (resultMode == GameMode.LOCAL_NETWORK && _matchSummary.value == null)
        val wasOnlineActive = (activeMode == GameMode.ONLINE) ||
            (resultMode == GameMode.ONLINE && _matchSummary.value == null) ||
            (summaryMode == GameMode.ONLINE)

        timerJob?.cancel()
        draftSaveJob?.cancel()
        localGraceJob?.cancel()
        onlineGraceJob?.cancel()
        geminiJudgeJob?.cancel()
        geminiSoloHelperJob?.cancel()
        _geminiJudgeState.value = GeminiJudgeUiState.Idle
        _geminiSoloHelperState.value = GeminiTextAssistUiState.Idle
        pendingLocalRound = null
        pendingLocalSubmissionsByRound.clear()
        localSyncManager.setWaitingForOpponentAnswers(false)
        _activeRound.value = null
        _currentRoundResult.value = null
        _completedRounds.value = emptyList()
        _matchSummary.value = null
        viewModelScope.launch {
            repository.saveActiveRoundDraft(null)
        }

        if (wasLocalActiveMidMatch) {
            localSyncManager.disconnect()
        }
        if (wasOnlineActive) {
            val online = _onlineLobbyState.value
            if (online.role == LocalRole.HOST && online.roomCode.isNotBlank() && lastObservedOnlineRoom != null) {
                viewModelScope.launch {
                    onlineRepository.resetRoomToWaiting(online.roomCode, lastObservedOnlineRoom!!.players)
                }
            }
        }
    }

    fun suggestWordsWithGemini(
        targetLetter: String,
        scriptModeLabel: String,
        categoryFilter: Category?,
    ) {
        soundManager.playTap()
        geminiWordJob?.cancel()
        val currentSettings = settings.value
        val lang = currentSettings.language
        val brandFa = currentSettings.aiProvider.shortFa
        val brandEn = currentSettings.aiProvider.shortEn
        if (!currentSettings.aiEnabled) {
            _geminiWordFinderState.value = GeminiWordFinderUiState.Error(
                tr(
                    lang,
                    "هوش مصنوعی در تنظیمات خاموش است. از «تنظیمات ← هوش مصنوعی» آن را روشن کنید.",
                    "$brandEn AI is disabled in Settings. Enable it under Settings → AI Studio.",
                )
            )
            return
        }
        geminiWordJob = viewModelScope.launch {
            _geminiWordFinderState.value = GeminiWordFinderUiState.Loading
            val res = geminiRepository.suggestWords(
                targetLetter = targetLetter,
                scriptModeLabel = scriptModeLabel,
                categoryFilter = categoryFilter,
                language = lang,
                aiSettings = currentSettings,
            )
            _geminiWordFinderState.value = res.fold(
                onSuccess = { it },
                onFailure = { err ->
                    GeminiWordFinderUiState.Error(
                        err.localizedMessage ?: tr(
                            lang,
                            "خطا در دریافت پیشنهاد از $brandFa.",
                            "Failed to fetch $brandEn word suggestions.",
                        )
                    )
                },
            )
        }
    }

    fun streamLetterCoachWithGemini(
        targetLetter: String,
        scriptModeLabel: String,
        categoryFilter: Category?,
    ) {
        soundManager.playTap()
        geminiWordJob?.cancel()
        val currentSettings = settings.value
        val lang = currentSettings.language
        val brandFa = currentSettings.aiProvider.shortFa
        val brandEn = currentSettings.aiProvider.shortEn
        if (!currentSettings.aiEnabled) {
            _geminiWordFinderState.value = GeminiWordFinderUiState.Error(
                tr(
                    lang,
                    "هوش مصنوعی در تنظیمات خاموش است. از «تنظیمات ← هوش مصنوعی» آن را روشن کنید.",
                    "$brandEn AI is disabled in Settings. Enable it under Settings → AI Studio.",
                )
            )
            return
        }
        geminiWordJob = viewModelScope.launch {
            _geminiWordFinderState.value = GeminiWordFinderUiState.Loading
            var latestText = ""
            try {
                geminiRepository.streamLetterCoach(
                    targetLetter = targetLetter,
                    scriptModeLabel = scriptModeLabel,
                    categoryFilter = categoryFilter,
                    language = lang,
                    aiSettings = currentSettings,
                ).collect { partialText ->
                    latestText = partialText
                    _geminiWordFinderState.value = GeminiWordFinderUiState.Streaming(partialText)
                }
                if (latestText.isBlank()) {
                    _geminiWordFinderState.value = GeminiWordFinderUiState.Error(
                        tr(lang, "پاسخی از $brandFa دریافت نشد.", "No response returned by $brandEn.")
                    )
                }
            } catch (e: TimeoutCancellationException) {
                _geminiWordFinderState.value = GeminiWordFinderUiState.Error(
                    tr(
                        lang,
                        "زمان ارتباط با $brandFa تمام شد. وضعیت VPN را بررسی کرده و دوباره تلاش کنید.",
                        "$brandEn request timed out. Check your VPN or connection and try again.",
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _geminiWordFinderState.value = GeminiWordFinderUiState.Error(
                    e.localizedMessage ?: tr(
                        lang,
                        "خطا در دریافت راهنمای $brandFa.",
                        "Failed to stream $brandEn letter tips.",
                    )
                )
            }
        }
    }

    fun clearGeminiWordFinder() {
        geminiWordJob?.cancel()
        _geminiWordFinderState.value = GeminiWordFinderUiState.Idle
    }

    fun judgeCurrentRoundWithGemini() {
        val currentResult = _currentRoundResult.value ?: return
        soundManager.playTap()
        geminiJudgeJob?.cancel()
        val currentSettings = settings.value
        val lang = currentSettings.language
        val brandFa = currentSettings.aiProvider.shortFa
        val brandEn = currentSettings.aiProvider.shortEn
        if (!currentSettings.aiEnabled) {
            _geminiJudgeState.value = GeminiJudgeUiState.Error(
                tr(
                    lang,
                    "هوش مصنوعی در تنظیمات خاموش است. از «تنظیمات ← هوش مصنوعی» آن را روشن کنید.",
                    "$brandEn AI is disabled in Settings. Enable it under Settings → AI Studio.",
                )
            )
            return
        }
        geminiJudgeJob = viewModelScope.launch {
            _geminiJudgeState.value = GeminiJudgeUiState.Loading
            val res = geminiRepository.judgeRoundAnswers(
                roundNumber = currentResult.roundNumber,
                targetLetter = currentResult.targetLetter,
                secondaryTargetLetter = currentResult.secondaryTargetLetter,
                gameVariant = currentResult.gameVariant,
                evaluations = currentResult.evaluations,
                language = lang,
                aiSettings = currentSettings,
            )
            _geminiJudgeState.value = res.fold(
                onSuccess = { it },
                onFailure = { err ->
                    GeminiJudgeUiState.Error(
                        err.localizedMessage ?: tr(
                            lang,
                            "خطا در داوری هوشمند با $brandFa.",
                            "$brandEn round judging failed.",
                        )
                    )
                },
            )
        }
    }

    fun applyGeminiVerdictsToCurrentRound() {
        val currentResult = _currentRoundResult.value ?: return
        val judgeSuccess = _geminiJudgeState.value as? GeminiJudgeUiState.Success ?: return
        if (!currentResult.isLocalUserReferee || currentResult.gameMode != GameMode.AI) return
        if (judgeSuccess.roundNumber != currentResult.roundNumber) return

        soundManager.playTap()
        val nextVerdicts = currentResult.verdicts.toMutableMap()
        currentResult.evaluations.forEach { eval ->
            if (eval.playerAnswer.isNotBlank() && eval.startsWithCorrectLetter) {
                val aiVerdict = judgeSuccess.verdictsByCategoryId[eval.category.id]
                if (aiVerdict != null) {
                    nextVerdicts[RoundEvaluator.verdictKey(currentResult.localPlayerId, eval.category)] = aiVerdict.isValid
                }
            }
        }

        val updatedEvaluations = RoundEvaluator.applyVerdictsToSoloEvaluations(
            evaluations = currentResult.evaluations,
            targetLetter = currentResult.targetLetter,
            secondaryTargetLetter = currentResult.secondaryTargetLetter,
            gameVariant = currentResult.gameVariant,
            verdicts = nextVerdicts,
            localPlayerId = currentResult.localPlayerId,
        )
        val updatedRound = currentResult.copy(
            evaluations = updatedEvaluations,
            playerRoundScore = updatedEvaluations.sumOf { it.playerScore },
            botRoundScore = updatedEvaluations.sumOf { it.botScore },
            verdicts = nextVerdicts,
        )
        _currentRoundResult.value = updatedRound
        _completedRounds.update { list ->
            list.map { if (it.roundNumber == updatedRound.roundNumber) updatedRound else it }
        }
        _geminiJudgeState.value = judgeSuccess.copy(verdictsApplied = true)

        if (updatedRound.isDailyChallenge && updatedRound.dailyDateKey.isNotBlank()) {
            val updatedSubmission = DailyChallengeSubmission(
                dateKey = updatedRound.dailyDateKey,
                targetLetter = updatedRound.targetLetter,
                categoryIds = updatedRound.evaluations.map { it.category.id },
                score = updatedRound.playerRoundScore,
                validCount = updatedRound.evaluations.count { it.isPlayerValid },
                elapsedSeconds = updatedRound.elapsedSeconds,
                completedAtMs = System.currentTimeMillis(),
                syncedToCloud = false,
            )
            viewModelScope.launch {
                repository.saveDailyChallengeCompletion(updatedSubmission)
                val user = authHelper.currentSignedInProfile()
                if (user != null) {
                    val latest = stats.value
                    val submitRes = dailyRepository.submitDailyEntry(
                        uid = user.uid,
                        displayName = latest.playerName.ifBlank { user.displayName },
                        avatar = latest.avatar,
                        photoUrl = latest.googlePhotoUrl.ifBlank { user.photoUrl },
                        customPhotoBase64 = latest.customPhotoBase64,
                        submission = updatedSubmission,
                    )
                    if (submitRes.isSuccess) {
                        repository.markDailyChallengeSynced(updatedSubmission.dateKey)
                        refreshDailyLeaderboard(showLoading = false)
                    }
                }
            }
        }
        if (_matchSummary.value != null) {
            prepareMatchSummary(playChime = false)
        }
    }

    fun analyzeReportCardWithGemini() {
        soundManager.playTap()
        val currentStats = stats.value
        val currentAnalytics = analytics.value
        val currentSettings = settings.value
        val lang = currentSettings.language
        val report = PlayerReportAnalyzer.analyze(currentStats, currentAnalytics)
        launchGeminiTextAssist(
            previousJob = geminiReportCoachJob,
            assignJob = { geminiReportCoachJob = it },
            stateFlow = _geminiReportCoachState,
            flowProvider = {
                geminiRepository.streamReportCardCoach(
                    stats = currentStats,
                    analytics = currentAnalytics,
                    report = report,
                    language = lang,
                    aiSettings = currentSettings,
                )
            },
        )
    }

    fun clearGeminiReportCoach() {
        geminiReportCoachJob?.cancel()
        _geminiReportCoachState.value = GeminiTextAssistUiState.Idle
    }

    fun askGeminiGuide(question: String) {
        soundManager.playTap()
        val currentSettings = settings.value
        val lang = currentSettings.language
        val currentStats = stats.value
        launchGeminiTextAssist(
            previousJob = geminiGuideJob,
            assignJob = { geminiGuideJob = it },
            stateFlow = _geminiGuideState,
            flowProvider = {
                geminiRepository.streamGuideAssistant(
                    question = question,
                    language = lang,
                    stats = currentStats,
                    aiSettings = currentSettings,
                )
            },
        )
    }

    fun clearGeminiGuide() {
        geminiGuideJob?.cancel()
        _geminiGuideState.value = GeminiTextAssistUiState.Idle
    }

    fun askGeminiSettingsAdvisor(question: String) {
        soundManager.playTap()
        val currentSettings = settings.value
        val currentStats = stats.value
        val lang = currentSettings.language
        launchGeminiTextAssist(
            previousJob = geminiSettingsJob,
            assignJob = { geminiSettingsJob = it },
            stateFlow = _geminiSettingsState,
            flowProvider = {
                geminiRepository.streamSettingsAdvisor(
                    settings = currentSettings,
                    stats = currentStats,
                    question = question,
                    language = lang,
                )
            },
        )
    }

    fun clearGeminiSettingsAdvisor() {
        geminiSettingsJob?.cancel()
        _geminiSettingsState.value = GeminiTextAssistUiState.Idle
    }

    fun askGeminiSoloHelper() {
        val round = _activeRound.value ?: return
        if (round.gameMode != GameMode.AI) return
        soundManager.playTap()
        val currentSettings = settings.value
        val lang = currentSettings.language
        val emptyCats = round.activeCategories.filter { round.answers[it].isNullOrBlank() }
        launchGeminiTextAssist(
            previousJob = geminiSoloHelperJob,
            assignJob = { geminiSoloHelperJob = it },
            stateFlow = _geminiSoloHelperState,
            flowProvider = {
                geminiRepository.streamSoloRoundHelper(
                    targetLetter = round.targetLetter,
                    secondaryTargetLetter = round.secondaryTargetLetter,
                    gameVariant = round.gameVariant,
                    emptyCategories = emptyCats,
                    language = lang,
                    aiSettings = currentSettings,
                )
            },
        )
    }

    fun clearGeminiSoloHelper() {
        geminiSoloHelperJob?.cancel()
        _geminiSoloHelperState.value = GeminiTextAssistUiState.Idle
    }

    fun summarizeAboutFeaturesWithGemini() {
        soundManager.playTap()
        val currentSettings = settings.value
        val lang = currentSettings.language
        val currentStats = stats.value
        launchGeminiTextAssist(
            previousJob = aboutFeaturesAiJob,
            assignJob = { aboutFeaturesAiJob = it },
            stateFlow = _aboutFeaturesAiState,
            flowProvider = {
                geminiRepository.streamAboutFeaturesSummary(
                    language = lang,
                    stats = currentStats,
                    aiSettings = currentSettings,
                )
            },
        )
    }

    fun clearAboutFeaturesAi() {
        aboutFeaturesAiJob?.cancel()
        _aboutFeaturesAiState.value = GeminiTextAssistUiState.Idle
    }

    fun summarizeAboutChangelogWithGemini() {
        soundManager.playTap()
        val currentSettings = settings.value
        val lang = currentSettings.language
        val currentStats = stats.value
        launchGeminiTextAssist(
            previousJob = aboutChangelogAiJob,
            assignJob = { aboutChangelogAiJob = it },
            stateFlow = _aboutChangelogAiState,
            flowProvider = {
                geminiRepository.streamAboutChangelogSummary(
                    language = lang,
                    stats = currentStats,
                    aiSettings = currentSettings,
                )
            },
        )
    }

    fun predictNextVersionWithGemini() {
        soundManager.playTap()
        val currentSettings = settings.value
        val lang = currentSettings.language
        val currentStats = stats.value
        launchGeminiTextAssist(
            previousJob = aboutChangelogAiJob,
            assignJob = { aboutChangelogAiJob = it },
            stateFlow = _aboutChangelogAiState,
            flowProvider = {
                geminiRepository.streamAboutNextVersionPrediction(
                    language = lang,
                    stats = currentStats,
                    aiSettings = currentSettings,
                )
            },
        )
    }

    fun clearAboutChangelogAi() {
        aboutChangelogAiJob?.cancel()
        _aboutChangelogAiState.value = GeminiTextAssistUiState.Idle
    }

    fun summarizeChangelogBatchWithAi(batch: ChangelogBatch) {
        soundManager.playTap()
        val key = batch.key
        aboutChangelogBatchAiJobs[key]?.cancel()
        val currentSettings = settings.value
        val lang = currentSettings.language
        val currentStats = stats.value
        val brandFa = currentSettings.aiProvider.shortFa
        val brandEn = currentSettings.aiProvider.shortEn
        fun setBatchState(state: GeminiTextAssistUiState) {
            _aboutChangelogBatchAiStates.update { it + (key to state) }
        }
        if (!currentSettings.aiEnabled) {
            setBatchState(
                GeminiTextAssistUiState.Error(
                    tr(
                        lang,
                        "هوش مصنوعی در تنظیمات خاموش است. از بخش «تنظیمات ← هوش مصنوعی» آن را روشن کنید.",
                        "$brandEn AI is turned off in Settings. Enable it under Settings → AI Studio.",
                    )
                )
            )
            return
        }
        val job = viewModelScope.launch {
            setBatchState(GeminiTextAssistUiState.Loading)
            var latestText = ""
            try {
                geminiRepository.streamAboutChangelogBatchSummary(
                    batch = batch,
                    language = lang,
                    stats = currentStats,
                    aiSettings = currentSettings,
                ).collect { partial ->
                    latestText = partial
                    setBatchState(GeminiTextAssistUiState.Streaming(partial))
                }
                if (latestText.isNotBlank()) {
                    setBatchState(GeminiTextAssistUiState.Success(latestText))
                } else {
                    setBatchState(
                        GeminiTextAssistUiState.Error(
                            tr(lang, "پاسخی از $brandFa دریافت نشد.", "No response returned by $brandEn.")
                        )
                    )
                }
            } catch (e: TimeoutCancellationException) {
                setBatchState(
                    GeminiTextAssistUiState.Error(
                        tr(
                            lang,
                            "زمان ارتباط با $brandFa تمام شد. وضعیت VPN را بررسی کرده و دوباره تلاش کنید.",
                            "$brandEn request timed out. Check your VPN or connection and try again.",
                        )
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                setBatchState(
                    GeminiTextAssistUiState.Error(
                        e.localizedMessage ?: tr(
                            lang,
                            "برقراری ارتباط با $brandFa ناموفق بود.",
                            "Failed to reach $brandEn.",
                        )
                    )
                )
            }
        }
        aboutChangelogBatchAiJobs[key] = job
    }

    fun clearChangelogBatchAi(batchKey: String) {
        aboutChangelogBatchAiJobs.remove(batchKey)?.cancel()
        _aboutChangelogBatchAiStates.update { it - batchKey }
    }

    fun summarizeAboutPrivacyWithGemini() {
        soundManager.playTap()
        val currentSettings = settings.value
        val lang = currentSettings.language
        val currentStats = stats.value
        launchGeminiTextAssist(
            previousJob = aboutPrivacyAiJob,
            assignJob = { aboutPrivacyAiJob = it },
            stateFlow = _aboutPrivacyAiState,
            flowProvider = {
                geminiRepository.streamAboutPrivacySummary(
                    language = lang,
                    stats = currentStats,
                    aiSettings = currentSettings,
                )
            },
        )
    }

    fun clearAboutPrivacyAi() {
        aboutPrivacyAiJob?.cancel()
        _aboutPrivacyAiState.value = GeminiTextAssistUiState.Idle
    }

    fun recordHintOrCheatUsage(
        isCheat: Boolean,
        targetLetter: String,
        secondaryLetter: String? = null,
    ) {
        viewModelScope.launch {
            repository.recordAssistUsage(
                isCheat = isCheat,
                targetLetter = targetLetter,
                secondaryLetter = secondaryLetter,
            )
        }
    }

    private fun launchGeminiTextAssist(
        previousJob: Job?,
        assignJob: (Job) -> Unit,
        stateFlow: MutableStateFlow<GeminiTextAssistUiState>,
        flowProvider: () -> Flow<String>,
    ) {
        previousJob?.cancel()
        val currentSettings = settings.value
        val lang = currentSettings.language
        val brandFa = currentSettings.aiProvider.shortFa
        val brandEn = currentSettings.aiProvider.shortEn
        if (!currentSettings.aiEnabled) {
            stateFlow.value = GeminiTextAssistUiState.Error(
                tr(
                    lang,
                    "هوش مصنوعی در تنظیمات خاموش است. از بخش «تنظیمات ← هوش مصنوعی» آن را روشن کنید.",
                    "$brandEn AI is turned off in Settings. Enable it under Settings → AI Studio.",
                )
            )
            return
        }
        val job = viewModelScope.launch {
            stateFlow.value = GeminiTextAssistUiState.Loading
            var latestText = ""
            try {
                flowProvider().collect { partial ->
                    latestText = partial
                    stateFlow.value = GeminiTextAssistUiState.Streaming(partial)
                }
                if (latestText.isNotBlank()) {
                    stateFlow.value = GeminiTextAssistUiState.Success(latestText)
                } else {
                    stateFlow.value = GeminiTextAssistUiState.Error(
                        tr(lang, "پاسخی از $brandFa دریافت نشد.", "No response returned by $brandEn.")
                    )
                }
            } catch (e: TimeoutCancellationException) {
                stateFlow.value = GeminiTextAssistUiState.Error(
                    tr(
                        lang,
                        "زمان ارتباط با $brandFa تمام شد. وضعیت VPN را بررسی کرده و دوباره تلاش کنید.",
                        "$brandEn request timed out. Check your VPN or connection and try again.",
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                stateFlow.value = GeminiTextAssistUiState.Error(
                    e.localizedMessage ?: tr(
                        lang,
                        "خطا در برقراری ارتباط با $brandFa.",
                        "Failed to reach $brandEn.",
                    )
                )
            }
        }
        assignJob(job)
    }

    fun translatePersianEnglishWithAi(query: String, toEnglish: Boolean) {
        if (query.isBlank()) return
        soundManager.playTap()
        val currentSettings = settings.value
        val lang = currentSettings.language
        launchGeminiTextAssist(
            previousJob = guideTranslateJob,
            assignJob = { guideTranslateJob = it },
            stateFlow = _guideTranslateState,
            flowProvider = {
                geminiRepository.streamBilingualTranslate(
                    query = query,
                    toEnglish = toEnglish,
                    language = lang,
                    aiSettings = currentSettings,
                )
            },
        )
    }

    fun clearGuideTranslateState() {
        guideTranslateJob?.cancel()
        _guideTranslateState.value = GeminiTextAssistUiState.Idle
    }

    fun checkGitHubLatestRelease() {
        checkGitHubLatestReleaseInternal(playTapSound = true)
    }

    fun refreshGitHubReleaseSilently() {
        if (_gitHubReleaseCheckState.value is GitHubReleaseCheckState.Idle) {
            checkGitHubLatestReleaseInternal(playTapSound = false)
        }
    }

    private fun checkGitHubLatestReleaseInternal(playTapSound: Boolean) {
        if (playTapSound) {
            soundManager.playTap()
        }
        val lang = settings.value.language
        val currentVer = BuildConfig.VERSION_NAME
        viewModelScope.launch {
            _gitHubReleaseCheckState.value = GitHubReleaseCheckState.Checking
            val outcome = withContext(Dispatchers.IO) {
                runCatching {
                    fetchGitHubReleaseInfo(currentVer)
                }
            }
            _gitHubReleaseCheckState.value = outcome.fold(
                onSuccess = { info ->
                    if (info == null) {
                        GitHubReleaseCheckState.UpToDate(
                            currentVersion = currentVer,
                            latestTag = "v$currentVer",
                            htmlUrl = "https://github.com/engaliamrollahi/Esm-Famil/releases",
                            noPublishedReleaseYet = true,
                        )
                    } else {
                        val (tag, htmlUrl, notes) = info
                        val currentNum = currentVer.filter { it.isDigit() || it == '.' }.toDoubleOrNull() ?: 50.0
                        val remoteNum = tag.removePrefix("v").removePrefix("V")
                            .filter { it.isDigit() || it == '.' }.toDoubleOrNull() ?: currentNum
                        if (remoteNum > currentNum) {
                            GitHubReleaseCheckState.UpdateAvailable(
                                currentVersion = currentVer,
                                latestTag = tag.ifBlank { "v$currentVer" },
                                htmlUrl = htmlUrl,
                                releaseNotes = notes,
                            )
                        } else {
                            GitHubReleaseCheckState.UpToDate(
                                currentVersion = currentVer,
                                latestTag = tag.ifBlank { "v$currentVer" },
                                htmlUrl = htmlUrl,
                                noPublishedReleaseYet = false,
                            )
                        }
                    }
                },
                onFailure = { err ->
                    GitHubReleaseCheckState.Error(
                        err.localizedMessage ?: tr(
                            lang,
                            "بررسی نسخه جدید گیت‌هاب ناموفق بود. اتصال اینترنت را بررسی کنید.",
                            "Failed to check latest GitHub release. Check your connection.",
                        )
                    )
                },
            )
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun fetchGitHubReleaseInfo(currentVer: String): Triple<String, String, String>? {
        fun httpGet(urlStr: String): Pair<Int, String> {
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 4_500
                readTimeout = 4_500
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "EsmFamil-Android/$currentVer")
            }
            return try {
                val code = conn.responseCode
                val body = if (code in 200..299) {
                    BufferedReader(InputStreamReader(conn.inputStream, StandardCharsets.UTF_8)).use { it.readText() }
                } else {
                    ""
                }
                code to body
            } finally {
                conn.disconnect()
            }
        }

        fun probeRepo(ownerRepo: String): Triple<String, String, String>? {
            val (latestCode, latestBody) = httpGet("https://api.github.com/repos/$ownerRepo/releases/latest")
            if (latestCode in 200..299 && latestBody.isNotBlank()) {
                val json = AiJsonCodec.parseObject(latestBody)
                val tag = json.optString("tag_name").ifBlank { json.optString("name") }.trim()
                val htmlUrl = json.optString("html_url").ifBlank { "https://github.com/$ownerRepo/releases" }.trim()
                val notes = json.optString("body").trim().take(280)
                if (tag.isNotBlank()) return Triple(tag, htmlUrl, notes)
            } else if (latestCode == 403 || latestCode == 429) {
                throw IllegalStateException("GitHub API rate limit (HTTP $latestCode)")
            }

            val (relCode, relBody) = httpGet("https://api.github.com/repos/$ownerRepo/releases?per_page=1")
            if (relCode in 200..299 && relBody.isNotBlank()) {
                val first = AiJsonCodec.parseArray(relBody).firstOrNull() as? Map<String, Any?>
                if (first != null) {
                    val tag = (first["tag_name"] as? String).orEmpty().ifBlank { (first["name"] as? String).orEmpty() }.trim()
                    val htmlUrl = (first["html_url"] as? String).orEmpty().ifBlank { "https://github.com/$ownerRepo/releases" }.trim()
                    val notes = (first["body"] as? String).orEmpty().trim().take(280)
                    if (tag.isNotBlank()) return Triple(tag, htmlUrl, notes)
                }
            }

            val (tagCode, tagBody) = httpGet("https://api.github.com/repos/$ownerRepo/tags?per_page=1")
            if (tagCode in 200..299 && tagBody.isNotBlank()) {
                val first = AiJsonCodec.parseArray(tagBody).firstOrNull() as? Map<String, Any?>
                if (first != null) {
                    val tag = (first["name"] as? String).orEmpty().trim()
                    if (tag.isNotBlank()) {
                        return Triple(tag, "https://github.com/$ownerRepo/releases", "")
                    }
                }
            }
            return null
        }

        val candidates = linkedSetOf("engaliamrollahi/Esm-Famil", "EngAliAmr/Esm-Famil")
        val (reposCode, reposBody) = httpGet("https://api.github.com/users/engaliamrollahi/repos?sort=updated&per_page=8")
        if (reposCode in 200..299 && reposBody.isNotBlank()) {
            val arr = AiJsonCodec.parseArray(reposBody)
            arr.mapNotNull { item ->
                val obj = item as? Map<String, Any?> ?: return@mapNotNull null
                val fullName = (obj["full_name"] as? String)?.trim().orEmpty()
                if (fullName.contains("esm", ignoreCase = true) || fullName.contains("famil", ignoreCase = true)) {
                    fullName
                } else null
            }.forEach { candidates.add(it) }
        }

        for (candidate in candidates) {
            val found = probeRepo(candidate)
            if (found != null) return found
        }
        return null
    }

    fun checkPlayInAppUpdate(silent: Boolean = false) {
        if (silent && settings.value.playPassiveMode) return
        if (!silent) {
            soundManager.playTap()
        }
        playInAppUpdateManager.checkForUpdate(
            language = settings.value.language,
            silent = silent,
        )
    }

    fun startPlayDeltaUpdate(
        launcher: ActivityResultLauncher<IntentSenderRequest>,
        preferImmediate: Boolean = false,
        onFallbackOpenPlayStore: () -> Unit = {},
    ) {
        soundManager.playTap()
        playInAppUpdateManager.startDeltaUpdate(
            launcher = launcher,
            language = settings.value.language,
            preferImmediate = preferImmediate,
            onFallbackOpenPlayStore = onFallbackOpenPlayStore,
        )
    }

    fun onPlayUpdateFlowResult(resultCode: Int) {
        playInAppUpdateManager.handleActivityResult(
            resultCode = resultCode,
            language = settings.value.language,
        )
    }

    fun completePlayDownloadedUpdate() {
        soundManager.playTap()
        playInAppUpdateManager.completeUpdate(settings.value.language)
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        unbeatableBotJob?.cancel()
        guideTranslateJob?.cancel()
        geminiWordJob?.cancel()
        geminiJudgeJob?.cancel()
        geminiReportCoachJob?.cancel()
        geminiGuideJob?.cancel()
        geminiSettingsJob?.cancel()
        geminiSoloHelperJob?.cancel()
        aboutFeaturesAiJob?.cancel()
        aboutChangelogAiJob?.cancel()
        aboutChangelogBatchAiJobs.values.forEach { it.cancel() }
        aboutChangelogBatchAiJobs.clear()
        aboutPrivacyAiJob?.cancel()
        localGraceJob?.cancel()
        onlineGraceJob?.cancel()
        onlineObserverJob?.cancel()
        localSyncManager.release()
        playGamesManager.close()
        playInAppUpdateManager.close()
        soundManager.release()
    }
}
