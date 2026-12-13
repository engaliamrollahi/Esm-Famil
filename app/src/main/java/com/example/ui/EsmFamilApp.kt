package com.example.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ai.AiTtsController
import com.example.ai.GeminiTextAssistUiState
import com.example.ai.GeminiWordFinderUiState
import com.example.ai.rememberAiTtsController
import com.example.viewmodel.GitHubReleaseCheckState
import com.example.viewmodel.WelcomeSpeechEvent
import com.example.data.LocalAccountUiState
import com.example.data.VariantTextHelper
import com.example.games.PlayGamesState
import com.example.games.PlayInAppUpdateState
import com.example.games.PlayInAppUpdateStatus
import com.example.model.AchievementProgress
import com.example.model.AiTtsLanguage
import com.example.model.AppLanguage
import com.example.model.AppStats
import com.example.model.BotDifficulty
import com.example.model.DailyChallengeUiState
import com.example.model.EnergyState
import com.example.model.GameMode
import com.example.model.GameSettings
import com.example.model.LocalCacheStatus
import com.example.model.LocalLobbyState
import com.example.model.OnlineLobbyState
import com.example.model.PersonaProfile
import com.example.model.PlayerAnalyticsState
import com.example.model.PromoCodeRedeemResult
import com.example.ui.components.DailyLeaderboardDialog
import com.example.ui.components.DailyPromoRewardsDialog
import com.example.ui.components.HeartsShopDialog
import com.example.ui.components.PersianTileBackdrop
import com.example.ui.components.TiredEnergyDialog
import com.example.ui.localization.tr
import com.example.ui.localization.trTone
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.CheatSheetScreen
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.HomeSetupScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RoundResultScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.EsmFamilTheme
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldTop
import com.example.viewmodel.EsmFamilViewModel
import kotlinx.coroutines.launch

private const val ROUTE_ACHIEVEMENTS = "achievements"

private enum class AppScreenStage {
    GAMEPLAY,
    RESULT,
    HUB,
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

enum class MainTab(
    val route: String,
    val titleFa: String,
    val titleSlangFa: String,
    val titleEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME("home", "بازی", "بزن بریم", "Play", Icons.Rounded.Home, Icons.Outlined.Home),
    CHEAT_SHEET("cheat_sheet", "تقلب", "تقلب‌چیت", "Cheat", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories),
    PROFILE("profile", "پروفایل", "خودم", "Profile", Icons.Rounded.Person, Icons.Outlined.Person),
    GUIDE("guide", "راهنما", "نقل‌وقانون", "Guide", Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    SETTINGS("settings", "تنظیمات", "پیچ‌ومهره", "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings),
    ABOUT("about", "درباره", "پشت‌صحنه", "About", Icons.Rounded.Info, Icons.Outlined.Info);

    fun localizedTitle(language: AppLanguage): String = trTone(language, titleFa, titleSlangFa, titleEn)
}

@Composable
fun EsmFamilApp(
    viewModel: EsmFamilViewModel,
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val analytics by viewModel.analytics.collectAsStateWithLifecycle()
    val selectedGameMode by viewModel.selectedGameMode.collectAsStateWithLifecycle()
    val localLobbyState by viewModel.localLobbyState.collectAsStateWithLifecycle()
    val onlineLobbyState by viewModel.onlineLobbyState.collectAsStateWithLifecycle()
    val activeRound by viewModel.activeRound.collectAsStateWithLifecycle()
    val roundResult by viewModel.currentRoundResult.collectAsStateWithLifecycle()
    val matchSummary by viewModel.matchSummary.collectAsStateWithLifecycle()
    val syncNotice by viewModel.syncNotice.collectAsStateWithLifecycle()
    val achievementsProgress by viewModel.achievementsProgress.collectAsStateWithLifecycle()
    val playGamesState by viewModel.playGamesState.collectAsStateWithLifecycle()
    val dailyChallengeState by viewModel.dailyChallengeState.collectAsStateWithLifecycle()
    val localCacheStatus by viewModel.localCacheStatus.collectAsStateWithLifecycle()
    val geminiWordFinderState by viewModel.geminiWordFinderState.collectAsStateWithLifecycle()
    val geminiJudgeState by viewModel.geminiJudgeState.collectAsStateWithLifecycle()
    val geminiReportCoachState by viewModel.geminiReportCoachState.collectAsStateWithLifecycle()
    val geminiGuideState by viewModel.geminiGuideState.collectAsStateWithLifecycle()
    val geminiSettingsState by viewModel.geminiSettingsState.collectAsStateWithLifecycle()
    val geminiSoloHelperState by viewModel.geminiSoloHelperState.collectAsStateWithLifecycle()
    val aboutFeaturesAiState by viewModel.aboutFeaturesAiState.collectAsStateWithLifecycle()
    val aboutChangelogAiState by viewModel.aboutChangelogAiState.collectAsStateWithLifecycle()
    val aboutChangelogBatchAiStates by viewModel.aboutChangelogBatchAiStates.collectAsStateWithLifecycle()
    val aboutPrivacyAiState by viewModel.aboutPrivacyAiState.collectAsStateWithLifecycle()
    val guideTranslateState by viewModel.guideTranslateState.collectAsStateWithLifecycle()
    val gitHubReleaseCheckState by viewModel.gitHubReleaseCheckState.collectAsStateWithLifecycle()
    val isUnbeatableBotGenerating by viewModel.isUnbeatableBotGenerating.collectAsStateWithLifecycle()
    val energyState by viewModel.energyState.collectAsStateWithLifecycle()
    val showTiredEnergyDialog by viewModel.showTiredEnergyDialog.collectAsStateWithLifecycle()
    val showHeartShopDialog by viewModel.showHeartShopDialog.collectAsStateWithLifecycle()
    val dailyPromoClaimedIds by viewModel.dailyPromoClaimedIds.collectAsStateWithLifecycle()
    val redeemedPromoCodes by viewModel.redeemedPromoCodes.collectAsStateWithLifecycle()
    val promoRedeemState by viewModel.promoRedeemState.collectAsStateWithLifecycle()
    val localAuthUiState by viewModel.localAuthUiState.collectAsStateWithLifecycle()
    val welcomeSpeechEvent by viewModel.welcomeSpeechEvent.collectAsStateWithLifecycle()
    val localizedWelcomeName by viewModel.localizedWelcomeName.collectAsStateWithLifecycle()
    val playInAppUpdateState by viewModel.playInAppUpdateState.collectAsStateWithLifecycle()
    var showDailyLeaderboardDialog by remember { mutableStateOf(false) }
    var showDailyPromoDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val ttsController = rememberAiTtsController()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    viewModel.soundManager.setAppForeground(true)
                    viewModel.refreshEnergyOnResume()
                    if (!settings.playPassiveMode) {
                        viewModel.checkPlayInAppUpdate(silent = true)
                    }
                }
                Lifecycle.Event.ON_PAUSE -> viewModel.soundManager.setAppForeground(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.soundManager.setAppForeground(false)
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(syncNotice) {
        val message = syncNotice
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearSyncNotice()
        }
    }
    LaunchedEffect(playInAppUpdateState.status, settings.language) {
        if (playInAppUpdateState.status == PlayInAppUpdateStatus.DOWNLOADED) {
            val result = snackbarHostState.showSnackbar(
                message = tr(
                    settings.language,
                    "پچ کم‌حجم نسخه جدید دانلود شد و آماده نصب است.",
                    "Compact update patch downloaded and ready to install.",
                ),
                actionLabel = tr(settings.language, "نصب و ری‌استارت", "Install & Restart"),
                duration = SnackbarDuration.Indefinite,
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.completePlayDownloadedUpdate()
            }
        }
    }

    val personaProfile = remember(stats.playerName, stats.gender, stats.effectiveAgeYears) {
        PersonaProfile(
            playerName = stats.playerName,
            gender = stats.gender,
            ageYears = stats.effectiveAgeYears,
        )
    }

    EsmFamilTheme(
        themeMode = settings.themeMode,
        language = settings.language,
        persona = personaProfile,
        fontPreset = settings.fontPreset,
        customFontPath = settings.customFontPath,
        fontScalePreset = settings.fontScalePreset,
        colorPalette = settings.colorPalette,
        customPrimaryColorHex = settings.customPrimaryColorHex,
        customSecondaryColorHex = settings.customSecondaryColorHex,
        cornerStyle = settings.cornerStyle,
        reduceAnimations = settings.effectiveReduceAnimations,
        animationLevel = settings.animationLevel,
        graphicsQuality = settings.graphicsQuality,
        appSpeedPreset = settings.appSpeedPreset,
        batterySaverEnabled = settings.batterySaverEnabled,
        enable3dSurfaces = settings.enable3dSurfaces,
        backgroundAtmosphere = settings.backgroundAtmosphere,
        cardStyle = settings.cardStyle,
        hapticsEnabled = settings.hapticsEnabled,
        aiAutoReadAloud = settings.aiAutoReadAloud,
        aiProvider = settings.aiProvider,
        aiTtsLanguage = settings.aiTtsLanguage,
        aiTtsGender = settings.aiTtsGender,
        aiTtsSpeed = settings.aiTtsSpeed,
        aiTtsPauseBetweenLines = settings.aiTtsPauseBetweenLines,
        aiSpeechTone = settings.aiSpeechTone,
    ) {
        val currentStage = when {
            activeRound != null -> AppScreenStage.GAMEPLAY
            roundResult != null -> AppScreenStage.RESULT
            else -> AppScreenStage.HUB
        }
        val stageAnimDuration = if (settings.effectiveAnimationsOff) {
            0
        } else {
            (240f * settings.appSpeedPreset.durationScale).toInt().coerceAtLeast(40)
        }
        val stageExitDuration = if (settings.effectiveAnimationsOff) {
            0
        } else {
            (170f * settings.appSpeedPreset.durationScale).toInt().coerceAtLeast(30)
        }

        var previousStage by remember { mutableStateOf(currentStage) }
        LaunchedEffect(currentStage) {
            if (previousStage != currentStage) {
                previousStage = currentStage
                ttsController.stop()
            }
        }

        LaunchedEffect(welcomeSpeechEvent?.id, currentStage, settings.soundEnabled) {
            val event = welcomeSpeechEvent ?: return@LaunchedEffect
            if (currentStage != AppScreenStage.HUB) {
                viewModel.consumeWelcomeSpeech(event.id)
                return@LaunchedEffect
            }
            viewModel.consumeWelcomeSpeech(event.id)
            if (!settings.soundEnabled) return@LaunchedEffect
            if (!event.forceReplay && (ttsController.isSpeaking || ttsController.isSynthesizing)) {
                return@LaunchedEffect
            }
            val resolvedTtsLang = if (VariantTextHelper.containsPersianLetters(event.spokenMessage)) {
                AiTtsLanguage.PERSIAN
            } else {
                settings.aiTtsLanguage
            }
            ttsController.speak(
                utteranceId = "welcome_${event.id}",
                rawText = event.spokenMessage,
                appLanguage = settings.language,
                ttsLanguage = resolvedTtsLang,
                ttsGender = settings.aiTtsGender,
                speechTone = settings.aiSpeechTone,
                speed = settings.aiTtsSpeed,
                pauseBetweenLines = settings.aiTtsPauseBetweenLines,
                suppressErrors = !event.forceReplay,
            )
        }

        AnimatedContent(
            targetState = currentStage,
            transitionSpec = {
                if (settings.effectiveAnimationsOff) {
                    fadeIn(animationSpec = tween(0)) togetherWith fadeOut(animationSpec = tween(0))
                } else {
                    (slideInVertically(animationSpec = tween(stageAnimDuration)) { it / 16 } +
                        fadeIn(animationSpec = tween(stageAnimDuration)) +
                        scaleIn(
                            initialScale = 0.94f,
                            animationSpec = tween(stageAnimDuration),
                        )) togetherWith
                        (slideOutVertically(animationSpec = tween(stageExitDuration)) { -it / 24 } +
                            fadeOut(animationSpec = tween(stageExitDuration)))
                }
            },
            label = "app_stage_transition",
        ) { stage ->
            when (stage) {
                AppScreenStage.GAMEPLAY -> {
                    activeRound?.let { round ->
                        GamePlayScreen(
                            roundState = round,
                            playerName = stats.playerName,
                            playerAvatar = stats.avatar,
                            playerPhotoBase64 = stats.customPhotoBase64,
                            playerPhotoUrl = stats.googlePhotoUrl,
                            soundEnabled = settings.soundEnabled,
                            musicEnabled = settings.musicEnabled,
                            waitingForOpponentAnswers = localLobbyState.waitingForOpponentAnswers || onlineLobbyState.waitingForOthers,
                            onToggleSound = viewModel::toggleSound,
                            onToggleMusic = viewModel::toggleMusic,
                            onAnswerChange = viewModel::updateAnswer,
                            onSubmitRound = { viewModel.submitCurrentRound(triggeredByPeerStop = false) },
                            onExitGame = viewModel::abandonActiveGame,
                            onAllCategoriesCompleted = viewModel::onAllCategoriesCompletedInRound,
                            keepScreenOn = settings.keepScreenOn,
                            confirmBeforeStop = settings.confirmBeforeStop,
                            hapticsEnabled = settings.hapticsEnabled,
                            reduceAnimations = settings.effectiveReduceAnimations,
                            isUnbeatableBotGenerating = isUnbeatableBotGenerating,
                            isUnbeatableMode = round.gameMode == GameMode.AI && settings.botDifficulty == BotDifficulty.UNBEATABLE,
                            geminiSoloHelperState = geminiSoloHelperState,
                            onAskGeminiSoloHelper = viewModel::askGeminiSoloHelper,
                            onClearGeminiSoloHelper = viewModel::clearGeminiSoloHelper,
                            onHintUsed = { letter, sec ->
                                viewModel.recordHintOrCheatUsage(
                                    isCheat = false,
                                    targetLetter = letter,
                                    secondaryLetter = sec,
                                )
                            },
                            onCheatUsed = { letter, sec ->
                                viewModel.recordHintOrCheatUsage(
                                    isCheat = true,
                                    targetLetter = letter,
                                    secondaryLetter = sec,
                                )
                            },
                            ttsController = ttsController,
                        )
                    }
                }

                AppScreenStage.RESULT -> {
                    roundResult?.let { result ->
                        RoundResultScreen(
                            roundResult = result,
                            totalRounds = result.totalRounds,
                            matchSummary = matchSummary,
                            playerName = stats.playerName,
                            playerAvatar = stats.avatar,
                            playerPhotoBase64 = stats.customPhotoBase64,
                            playerPhotoUrl = stats.googlePhotoUrl,
                            dailyChallengeState = dailyChallengeState,
                            onOpenDailyLeaderboard = {
                                viewModel.refreshDailyLeaderboard(showLoading = true)
                                showDailyLeaderboardDialog = true
                            },
                            geminiJudgeState = geminiJudgeState,
                            onJudgeRoundWithGemini = viewModel::judgeCurrentRoundWithGemini,
                            onApplyGeminiVerdicts = viewModel::applyGeminiVerdictsToCurrentRound,
                            ttsController = ttsController,
                            onToggleValidity = viewModel::toggleCategoryValidity,
                            onToggleAnswerVerdict = viewModel::toggleCategoryAnswerVerdict,
                            onNextRound = viewModel::startNextRound,
                            onPlayAgain = {
                                if (result.gameMode == GameMode.ONLINE) {
                                    viewModel.resetOnlineRoomToWaiting()
                                } else if (result.isDailyChallenge) {
                                    viewModel.startDailyChallenge()
                                } else {
                                    viewModel.startNewMatch()
                                }
                            },
                            onReturnHome = viewModel::abandonActiveGame,
                        )
                    }
                }

                AppScreenStage.HUB -> {
                    MainHubScaffold(
                        viewModel = viewModel,
                        settings = settings,
                        stats = stats,
                        analytics = analytics,
                        selectedGameMode = selectedGameMode,
                        localLobbyState = localLobbyState,
                        onlineLobbyState = onlineLobbyState,
                        achievementsProgress = achievementsProgress,
                        playGamesState = playGamesState,
                        dailyChallengeState = dailyChallengeState,
                        localCacheStatus = localCacheStatus,
                        energyState = energyState,
                        geminiWordFinderState = geminiWordFinderState,
                        geminiReportCoachState = geminiReportCoachState,
                        geminiGuideState = geminiGuideState,
                        geminiSettingsState = geminiSettingsState,
                        aboutFeaturesAiState = aboutFeaturesAiState,
                        aboutChangelogAiState = aboutChangelogAiState,
                        aboutChangelogBatchAiStates = aboutChangelogBatchAiStates,
                        aboutPrivacyAiState = aboutPrivacyAiState,
                        guideTranslateState = guideTranslateState,
                        gitHubReleaseCheckState = gitHubReleaseCheckState,
                        playInAppUpdateState = playInAppUpdateState,
                        localAuthUiState = localAuthUiState,
                        localizedWelcomeName = localizedWelcomeName,
                        redeemedPromoCodes = redeemedPromoCodes,
                        promoRedeemState = promoRedeemState,
                        ttsController = ttsController,
                        onOpenDailyLeaderboard = {
                            viewModel.refreshDailyLeaderboard(showLoading = true)
                            showDailyLeaderboardDialog = true
                        },
                        onOpenDailyPromo = { showDailyPromoDialog = true },
                        activity = activity,
                        snackbarHostState = snackbarHostState,
                    )
                }
            }
        }

        if (showDailyLeaderboardDialog) {
            DailyLeaderboardDialog(
                dailyState = dailyChallengeState,
                localUserId = onlineLobbyState.uid.ifBlank { stats.googleUid },
                isSignedIn = onlineLobbyState.isSignedIn || stats.isGoogleSignedIn,
                onRefresh = { viewModel.refreshDailyLeaderboard(showLoading = true) },
                onSignInAndSync = {
                    viewModel.signInWithGoogle(activity ?: context, applyProfileFromGoogle = false)
                },
                onDismiss = { showDailyLeaderboardDialog = false },
            )
        }

        if (showTiredEnergyDialog) {
            TiredEnergyDialog(
                energyState = energyState,
                playerCoins = stats.coins,
                playerName = stats.playerName,
                playerGender = stats.gender,
                onDrinkCoffee = viewModel::drinkCoffeeForEnergy,
                onDrinkEnergyRefill = viewModel::refillEnergyWithDrink,
                onDismiss = viewModel::dismissTiredEnergyDialog,
            )
        }

        if (showDailyPromoDialog) {
            DailyPromoRewardsDialog(
                playerCoins = stats.coins,
                claimedTierIds = dailyPromoClaimedIds,
                onClaimTier = viewModel::claimDailyPromoTier,
                onDismiss = { showDailyPromoDialog = false },
            )
        }

        if (showHeartShopDialog) {
            HeartsShopDialog(
                currentHearts = stats.hearts,
                playerCoins = stats.coins,
                onBuyPack = viewModel::purchaseHeartsPack,
                onOpenCoinShop = { showDailyPromoDialog = true },
                onDismiss = viewModel::dismissHeartShopDialog,
            )
        }
    }
}

@Composable
private fun MainHubScaffold(
    viewModel: EsmFamilViewModel,
    settings: GameSettings,
    stats: AppStats,
    analytics: PlayerAnalyticsState,
    selectedGameMode: GameMode,
    localLobbyState: LocalLobbyState,
    onlineLobbyState: OnlineLobbyState,
    achievementsProgress: List<AchievementProgress>,
    playGamesState: PlayGamesState,
    dailyChallengeState: DailyChallengeUiState,
    localCacheStatus: LocalCacheStatus,
    energyState: EnergyState,
    geminiWordFinderState: GeminiWordFinderUiState,
    geminiReportCoachState: GeminiTextAssistUiState,
    geminiGuideState: GeminiTextAssistUiState,
    geminiSettingsState: GeminiTextAssistUiState,
    aboutFeaturesAiState: GeminiTextAssistUiState,
    aboutChangelogAiState: GeminiTextAssistUiState,
    aboutChangelogBatchAiStates: Map<String, GeminiTextAssistUiState>,
    aboutPrivacyAiState: GeminiTextAssistUiState,
    guideTranslateState: GeminiTextAssistUiState,
    gitHubReleaseCheckState: GitHubReleaseCheckState,
    playInAppUpdateState: PlayInAppUpdateState,
    localAuthUiState: LocalAccountUiState,
    localizedWelcomeName: String,
    redeemedPromoCodes: Set<String>,
    promoRedeemState: PromoCodeRedeemResult?,
    ttsController: AiTtsController,
    onOpenDailyLeaderboard: () -> Unit,
    onOpenDailyPromo: () -> Unit,
    activity: Activity?,
    snackbarHostState: SnackbarHostState,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: MainTab.HOME.route

    var previousRoute by remember { mutableStateOf(currentRoute) }
    LaunchedEffect(currentRoute) {
        if (previousRoute != currentRoute) {
            previousRoute = currentRoute
            ttsController.stop()
        }
    }

    val scope = rememberCoroutineScope()
    val unlockedAchievementsCount = remember(achievementsProgress) {
        achievementsProgress.count { it.isUnlocked }
    }
    val totalAchievementsCount = achievementsProgress.size
    val playGamesUiLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        activity?.let { viewModel.checkPlayGamesAuth(it, force = true) }
    }
    val playUpdateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        viewModel.onPlayUpdateFlowResult(result.resultCode)
    }

    fun navigateToTab(tab: MainTab) {
        viewModel.soundManager.playTap()
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!useNavigationRail) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.5.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xFF7AD0FF).copy(alpha = 0.35f),
                                            RoyalGold.copy(alpha = 0.90f),
                                            Color(0xFF7AD0FF).copy(alpha = 0.35f),
                                        )
                                    )
                                ),
                        )
                        NavigationBar(
                            containerColor = Color(0xFF0B4B86),
                            contentColor = Color.White,
                            tonalElevation = 8.dp,
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = currentRoute == tab.route
                                val tabTitle = tab.localizedTitle(settings.language)
                                val iconScale by animateFloatAsState(
                                    targetValue = if (selected) 1.18f else 1f,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                    label = "nav_icon_${tab.route}",
                                )
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = RoyalGoldTop,
                                        unselectedIconColor = Color(0xFFBAE6FD),
                                        unselectedTextColor = Color(0xFFD6EEFF),
                                        indicatorColor = Color(0xFF1D84D8).copy(alpha = 0.72f),
                                    ),
                                    icon = {
                                        Colorful3DTabIcon(
                                            tab = tab,
                                            selected = selected,
                                            use3d = settings.enable3dSurfaces,
                                            contentDescription = tabTitle,
                                            modifier = Modifier.graphicsLayer {
                                                scaleX = iconScale
                                                scaleY = iconScale
                                            },
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tabTitle,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_tab_${tab.route}"),
                                )
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            PersianTileBackdrop {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .statusBarsPadding(),
                ) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = Color(0xFF0B4B86),
                            contentColor = Color.White,
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = currentRoute == tab.route
                                val tabTitle = tab.localizedTitle(settings.language)
                                val railScale by animateFloatAsState(
                                    targetValue = if (selected) 1.15f else 1f,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                    label = "rail_icon_${tab.route}",
                                )
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = RoyalGoldTop,
                                        unselectedIconColor = Color(0xFFBAE6FD),
                                        unselectedTextColor = Color(0xFFD6EEFF),
                                        indicatorColor = Color(0xFF1D84D8).copy(alpha = 0.72f),
                                    ),
                                    icon = {
                                        Colorful3DTabIcon(
                                            tab = tab,
                                            selected = selected,
                                            use3d = settings.enable3dSurfaces,
                                            contentDescription = tabTitle,
                                            modifier = Modifier.graphicsLayer {
                                                scaleX = railScale
                                                scaleY = railScale
                                            },
                                        )
                                    },
                                    label = { Text(tabTitle, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                                    modifier = Modifier.testTag("nav_rail_${tab.route}"),
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        val navEnterMs = if (settings.effectiveAnimationsOff) {
                            0
                        } else {
                            (220f * settings.appSpeedPreset.durationScale).toInt().coerceAtLeast(35)
                        }
                        val navExitMs = if (settings.effectiveAnimationsOff) {
                            0
                        } else {
                            (160f * settings.appSpeedPreset.durationScale).toInt().coerceAtLeast(25)
                        }
                        NavHost(
                            navController = navController,
                            startDestination = MainTab.HOME.route,
                            enterTransition = {
                                if (settings.effectiveAnimationsOff) {
                                    fadeIn(animationSpec = tween(0))
                                } else {
                                    val fromIdx = MainTab.entries.indexOfFirst { it.route == initialState.destination.route }
                                    val toIdx = MainTab.entries.indexOfFirst { it.route == targetState.destination.route }
                                    val dir = if (fromIdx >= 0 && toIdx >= 0 && toIdx < fromIdx) -1 else 1
                                    slideInHorizontally(animationSpec = tween(navEnterMs)) { fullWidth -> (fullWidth * 0.18f * dir).toInt() } +
                                        fadeIn(animationSpec = tween(navEnterMs)) +
                                        scaleIn(initialScale = 0.96f, animationSpec = tween(navEnterMs))
                                }
                            },
                            exitTransition = {
                                if (settings.effectiveAnimationsOff) {
                                    fadeOut(animationSpec = tween(0))
                                } else {
                                    val fromIdx = MainTab.entries.indexOfFirst { it.route == initialState.destination.route }
                                    val toIdx = MainTab.entries.indexOfFirst { it.route == targetState.destination.route }
                                    val dir = if (fromIdx >= 0 && toIdx >= 0 && toIdx < fromIdx) -1 else 1
                                    slideOutHorizontally(animationSpec = tween(navExitMs)) { fullWidth -> -(fullWidth * 0.14f * dir).toInt() } +
                                        fadeOut(animationSpec = tween(navExitMs))
                                }
                            },
                        ) {
                            composable(MainTab.HOME.route) {
                                HomeSetupScreen(
                                    settings = settings,
                                    stats = stats,
                                    selectedGameMode = selectedGameMode,
                                    localLobbyState = localLobbyState,
                                    onlineLobbyState = onlineLobbyState,
                                    isBluetoothSupported = selectedGameMode == GameMode.LOCAL_NETWORK && viewModel.isBluetoothSupported(),
                                    isBluetoothEnabled = selectedGameMode == GameMode.LOCAL_NETWORK && viewModel.isBluetoothEnabled(),
                                    missingBluetoothHostPermissions = viewModel::missingBluetoothHostPermissions,
                                    missingBluetoothScanPermissions = viewModel::missingBluetoothScanPermissions,
                                    onSelectGameMode = viewModel::setGameMode,
                                    onSelectGameVariant = viewModel::setGameVariant,
                                    onSelectLocalTransport = viewModel::setLocalTransport,
                                    onStartLocalHosting = viewModel::startLocalHosting,
                                    onStartLocalDiscovery = viewModel::startLocalDiscovery,
                                    onConnectLocalPeer = viewModel::connectToPeer,
                                    onConnectDirectWifi = viewModel::connectDirectWifi,
                                    onSelectLocalReferee = viewModel::setLocalReferee,
                                    onDisconnectLocalLobby = viewModel::disconnectLocalLobby,
                                    onSelectSoloReferee = viewModel::setSoloRefereeChoice,
                                    onGoogleSignIn = { ctx ->
                                        viewModel.signInWithGoogle(activity ?: ctx, applyProfileFromGoogle = false)
                                    },
                                    onCreateOnlineRoom = viewModel::createOnlineRoom,
                                    onJoinOnlineRoom = viewModel::joinOnlineRoom,
                                    onSelectOnlineReferee = viewModel::setOnlineReferee,
                                    onLeaveOnlineRoom = viewModel::leaveOnlineRoom,
                                    onClearOnlineError = viewModel::clearOnlineError,
                                    onStartGame = viewModel::startNewMatch,
                                    onOpenProfile = { navigateToTab(MainTab.PROFILE) },
                                    onOpenSettings = { navigateToTab(MainTab.SETTINGS) },
                                    achievementsUnlockedCount = unlockedAchievementsCount,
                                    achievementsTotalCount = totalAchievementsCount,
                                    isPlayGamesConnected = playGamesState.isSignedIn,
                                    onOpenAchievements = {
                                        viewModel.soundManager.playTap()
                                        navController.navigate(ROUTE_ACHIEVEMENTS) {
                                            launchSingleTop = true
                                        }
                                    },
                                    dailyChallengeState = dailyChallengeState,
                                    localCacheStatus = localCacheStatus,
                                    onStartDailyChallenge = viewModel::startDailyChallenge,
                                    onOpenDailyLeaderboard = onOpenDailyLeaderboard,
                                    onSyncOfflineProgress = viewModel::syncPendingOfflineProgress,
                                    energyState = energyState,
                                    onOpenTiredDialog = viewModel::openTiredEnergyDialog,
                                    onOpenCoinShop = onOpenDailyPromo,
                                    onOpenHeartShop = viewModel::openHeartShopDialog,
                                )
                            }
                            composable(MainTab.CHEAT_SHEET.route) {
                                CheatSheetScreen(
                                    onShowMessage = { msg ->
                                        scope.launch {
                                            snackbarHostState.showSnackbar(msg)
                                        }
                                    },
                                    onPlayTapSound = { viewModel.soundManager.playTap() },
                                    geminiWordFinderState = geminiWordFinderState,
                                    onAskGeminiWords = viewModel::suggestWordsWithGemini,
                                    onStreamGeminiTips = viewModel::streamLetterCoachWithGemini,
                                    onClearGeminiWords = viewModel::clearGeminiWordFinder,
                                    ttsController = ttsController,
                                )
                            }
                            composable(MainTab.PROFILE.route) {
                                ProfileScreen(
                                    stats = stats,
                                    onUpdateProfile = { name, avatar, clearPhoto ->
                                        viewModel.updateProfile(name, avatar, clearPhoto)
                                    },
                                    onUpdateDemographics = viewModel::updateProfileDemographics,
                                    onSelectGameCharacter = viewModel::selectGameCharacterAvatar,
                                    localAuthState = localAuthUiState,
                                    onLoginLocal = viewModel::loginWithUsernameAndPassword,
                                    onRegisterLocal = viewModel::registerLocalAccount,
                                    onSelectTwoFactorChannel = viewModel::selectTwoFactorChannel,
                                    onVerifyTwoFactorCode = viewModel::verifyTwoFactorCode,
                                    onResendTwoFactorCode = viewModel::resendTwoFactorCode,
                                    onCancelTwoFactor = viewModel::cancelTwoFactorChallenge,
                                    onToggleTwoFactor = viewModel::setLocalAccountTwoFactorEnabled,
                                    onSignOutLocal = viewModel::signOutLocalAccount,
                                    onClearLocalAuthMessages = viewModel::clearLocalAuthMessages,
                                    onGoogleSignIn = { ctx, applyProfile ->
                                        viewModel.signInWithGoogle(activity ?: ctx, applyProfileFromGoogle = applyProfile)
                                    },
                                    onApplyGoogleProfile = {
                                        viewModel.applyGoogleProfileDetails(activity)
                                    },
                                    onGoogleSignOut = viewModel::signOutGoogle,
                                    onPickPhoto = viewModel::savePickedPhoto,
                                    onClearCustomPhoto = viewModel::clearCustomPhoto,
                                    isGoogleAuthenticating = onlineLobbyState.isAuthenticating,
                                    googleAuthError = onlineLobbyState.errorMessage,
                                    onClearGoogleError = viewModel::clearOnlineError,
                                    achievementsUnlockedCount = unlockedAchievementsCount,
                                    achievementsTotalCount = totalAchievementsCount,
                                    isPlayGamesConnected = playGamesState.isSignedIn,
                                    onOpenAchievements = {
                                        viewModel.soundManager.playTap()
                                        navController.navigate(ROUTE_ACHIEVEMENTS) {
                                            launchSingleTop = true
                                        }
                                    },
                                    analytics = analytics,
                                    geminiReportCoachState = geminiReportCoachState,
                                    onAnalyzeReportWithGemini = viewModel::analyzeReportCardWithGemini,
                                    onClearGeminiReportCoach = viewModel::clearGeminiReportCoach,
                                    ttsController = ttsController,
                                    localizedWelcomeName = localizedWelcomeName,
                                    onReplayWelcome = viewModel::replayWelcomeGreeting,
                                )
                            }
                            composable(MainTab.GUIDE.route) {
                                GuideScreen(
                                    onShowMessage = { msg ->
                                        scope.launch {
                                            snackbarHostState.showSnackbar(msg)
                                        }
                                    },
                                    geminiGuideState = geminiGuideState,
                                    onAskGeminiGuide = viewModel::askGeminiGuide,
                                    onClearGeminiGuide = viewModel::clearGeminiGuide,
                                    guideTranslateState = guideTranslateState,
                                    onTranslateBilingualWithAi = viewModel::translatePersianEnglishWithAi,
                                    onClearGuideTranslate = viewModel::clearGuideTranslateState,
                                    ttsController = ttsController,
                                )
                            }
                            composable(MainTab.SETTINGS.route) {
                                SettingsScreen(
                                    settings = settings,
                                    stats = stats,
                                    analytics = analytics,
                                    onSetSoundEnabled = viewModel::setSoundEnabled,
                                    onSetSoundEffectPack = viewModel::setSoundEffectPack,
                                    onTestSoundTap = { viewModel.soundManager.playTap() },
                                    onTestSoundTick = { viewModel.soundManager.playTickWarning() },
                                    onTestSoundStart = { viewModel.soundManager.playLetterStart() },
                                    onTestSoundStop = { viewModel.soundManager.playRoundStop() },
                                    onTestSoundVictory = { viewModel.soundManager.playVictoryChime() },
                                    onTestSoundDefeat = { viewModel.soundManager.playDefeatTone() },
                                    onSetMusicEnabled = viewModel::setMusicEnabled,
                                    onSetMusicTrack = viewModel::setMusicTrack,
                                    onSetLanguage = viewModel::setAppLanguage,
                                    onSetThemeMode = viewModel::setThemeMode,
                                    onSetColorPalette = viewModel::setColorPalette,
                                    onSetCustomColors = viewModel::setCustomColors,
                                    onSetCornerStyle = viewModel::setCornerStyle,
                                    onSetCardStyle = viewModel::setCardStyle,
                                    onSetFontPreset = viewModel::setFontPreset,
                                    onPickCustomFont = viewModel::installCustomFont,
                                    onClearCustomFont = viewModel::clearCustomFont,
                                    onSetFontScalePreset = viewModel::setFontScalePreset,
                                    onSetMusicVolume = viewModel::setMusicVolume,
                                    onPreviewMusicVolume = viewModel::previewMusicVolume,
                                    onSetSfxVolume = viewModel::setSfxVolume,
                                    onPreviewSfxVolume = viewModel::previewSfxVolume,
                                    onSetHapticsEnabled = viewModel::setHapticsEnabled,
                                    onSetKeepScreenOn = viewModel::setKeepScreenOn,
                                    onSetReduceAnimations = viewModel::setReduceAnimations,
                                    onSetConfirmBeforeStop = viewModel::setConfirmBeforeStop,
                                    onSetPlayPassiveMode = viewModel::setPlayPassiveMode,
                                    onSetAppSpeedPreset = viewModel::setAppSpeedPreset,
                                    onSetAnimationLevel = viewModel::setAnimationLevel,
                                    onSetGraphicsQuality = viewModel::setGraphicsQuality,
                                    onSetBatterySaverEnabled = viewModel::setBatterySaverEnabled,
                                    onSetEnable3dSurfaces = viewModel::setEnable3dSurfaces,
                                    onSetBackgroundAtmosphere = viewModel::setBackgroundAtmosphere,
                                    onResetCustomizationDefaults = viewModel::resetCustomizationDefaults,
                                    onSetTimerSeconds = viewModel::setTimerSeconds,
                                    onSetRoundsCount = viewModel::setRoundsCount,
                                    onSetBotDifficulty = viewModel::setBotDifficulty,
                                    onSetAiBotSmartnessLevel = viewModel::setAiBotSmartnessLevel,
                                    onSetAiBotSpeedLevel = viewModel::setAiBotSpeedLevel,
                                    onSetLetterPickMode = viewModel::setLetterPickMode,
                                    onSetManualLetter = viewModel::setManualLetter,
                                    onSetManualSecondaryLetter = viewModel::setManualSecondaryLetter,
                                    onToggleLetter = viewModel::toggleLetterSelection,
                                    onSelectAllLetters = viewModel::selectAllLetters,
                                    onSelectPopularLetters = viewModel::selectPopularLetters,
                                    onResetStats = viewModel::resetStats,
                                    onShowMessage = { msg ->
                                        scope.launch {
                                            snackbarHostState.showSnackbar(msg)
                                        }
                                    },
                                    geminiReportCoachState = geminiReportCoachState,
                                    onAnalyzeReportWithGemini = viewModel::analyzeReportCardWithGemini,
                                    onClearGeminiReportCoach = viewModel::clearGeminiReportCoach,
                                    geminiSettingsState = geminiSettingsState,
                                    onAskGeminiSettings = viewModel::askGeminiSettingsAdvisor,
                                    onClearGeminiSettings = viewModel::clearGeminiSettingsAdvisor,
                                    onSetAiEnabled = viewModel::setAiEnabled,
                                    onSetAiProvider = viewModel::setAiProvider,
                                    onSetAiModelPreset = viewModel::setAiModelPreset,
                                    onSetOpenAiModelPreset = viewModel::setOpenAiModelPreset,
                                    onSetAiThinkingPreset = viewModel::setAiThinkingPreset,
                                    onSetAiResponseStyle = viewModel::setAiResponseStyle,
                                    onSetAiSpeechTone = viewModel::setAiSpeechTone,
                                    onSetAiCreativity = viewModel::setAiCreativity,
                                    onSetAiAutoReadAloud = viewModel::setAiAutoReadAloud,
                                    onSetAiTtsLanguage = viewModel::setAiTtsLanguage,
                                    onSetAiTtsGender = viewModel::setAiTtsGender,
                                    onSetAiTtsSpeed = viewModel::setAiTtsSpeed,
                                    onSetAiTtsPauseBetweenLines = viewModel::setAiTtsPauseBetweenLines,
                                    onResetAiSettingsDefaults = viewModel::resetAiSettingsDefaults,
                                    ttsController = ttsController,
                                )
                            }
                            composable(MainTab.ABOUT.route) {
                                AboutScreen(
                                    onShowMessage = { msg ->
                                        scope.launch {
                                            snackbarHostState.showSnackbar(msg)
                                        }
                                    },
                                    aboutFeaturesAiState = aboutFeaturesAiState,
                                    aboutChangelogAiState = aboutChangelogAiState,
                                    aboutChangelogBatchAiStates = aboutChangelogBatchAiStates,
                                    aboutPrivacyAiState = aboutPrivacyAiState,
                                    onSummarizeFeaturesWithGemini = viewModel::summarizeAboutFeaturesWithGemini,
                                    onClearFeaturesAi = viewModel::clearAboutFeaturesAi,
                                    onSummarizeChangelogWithGemini = viewModel::summarizeAboutChangelogWithGemini,
                                    onPredictNextVersionWithGemini = viewModel::predictNextVersionWithGemini,
                                    onClearChangelogAi = viewModel::clearAboutChangelogAi,
                                    onSummarizeChangelogBatchWithAi = viewModel::summarizeChangelogBatchWithAi,
                                    onClearChangelogBatchAi = viewModel::clearChangelogBatchAi,
                                    onSummarizePrivacyWithGemini = viewModel::summarizeAboutPrivacyWithGemini,
                                    onClearPrivacyAi = viewModel::clearAboutPrivacyAi,
                                    onOpenDailyPromo = onOpenDailyPromo,
                                    onRewardSupportAd = viewModel::grantSupportAdReward,
                                    gitHubReleaseCheckState = gitHubReleaseCheckState,
                                    onCheckGitHubRelease = viewModel::checkGitHubLatestRelease,
                                    onAutoCheckGitHubRelease = viewModel::refreshGitHubReleaseSilently,
                                    playInAppUpdateState = playInAppUpdateState,
                                    onCheckPlayUpdate = { viewModel.checkPlayInAppUpdate(silent = false) },
                                    onStartPlayDeltaUpdate = { fallbackOpenStore ->
                                        viewModel.startPlayDeltaUpdate(
                                            launcher = playUpdateLauncher,
                                            preferImmediate = false,
                                            onFallbackOpenPlayStore = fallbackOpenStore,
                                        )
                                    },
                                    onCompletePlayUpdate = viewModel::completePlayDownloadedUpdate,
                                    redeemedPromoCodes = redeemedPromoCodes,
                                    promoRedeemState = promoRedeemState,
                                    onRedeemPromoCode = viewModel::redeemPromoCode,
                                    onClearPromoRedeemState = viewModel::clearPromoRedeemState,
                                    ttsController = ttsController,
                                )
                            }
                            composable(ROUTE_ACHIEVEMENTS) {
                                LaunchedEffect(activity, settings.playPassiveMode) {
                                    if (!settings.playPassiveMode) {
                                        activity?.let { viewModel.checkPlayGamesAuth(it) }
                                    }
                                }
                                AchievementsScreen(
                                    achievements = achievementsProgress,
                                    playGamesState = playGamesState,
                                    onSignInPlayGames = {
                                        activity?.let { viewModel.signInPlayGames(it) }
                                    },
                                    onSyncPlayGames = {
                                        activity?.let { viewModel.syncPlayGamesAchievements(it) }
                                    },
                                    onOpenPlayGamesUi = {
                                        activity?.let { act ->
                                            viewModel.openPlayGamesUi(act) { intent ->
                                                playGamesUiLauncher.launch(intent)
                                            }
                                        }
                                    },
                                    onDismissPlayGamesStatus = viewModel::clearPlayGamesStatus,
                                    onBack = {
                                        viewModel.soundManager.playTap()
                                        navController.popBackStack()
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Glossy Food-Hunt-inspired colorful 3D illustrated Canvas tab icons.
 */
@Composable
private fun Colorful3DTabIcon(
    tab: MainTab,
    selected: Boolean,
    use3d: Boolean,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val alphaFactor = if (selected) 1f else 0.84f
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(28.dp)
            .semantics { this.contentDescription = contentDescription }
            .graphicsLayer { alpha = alphaFactor },
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(1.dp)) {
            val w = size.width
            val h = size.height

            // Soft 3D drop pedestal shadow underneath active icon
            if (use3d) {
                drawOval(
                    color = Color.Black.copy(alpha = if (selected) 0.22f else 0.12f),
                    topLeft = Offset(w * 0.14f, h * 0.84f),
                    size = Size(w * 0.72f, h * 0.14f),
                )
            }

            when (tab) {
                MainTab.HOME -> {
                    // Colorful 3D Play House (violet-blue walls, crimson-amber roof, gold door)
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFF8E24AA), Color(0xFF5E35B1))),
                        topLeft = Offset(w * 0.20f, h * 0.46f),
                        size = Size(w * 0.60f, h * 0.42f),
                        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                    )
                    // 3D Golden-Orange Pitched Roof
                    val roof = Path().apply {
                        moveTo(w * 0.50f, h * 0.10f)
                        lineTo(w * 0.92f, h * 0.49f)
                        lineTo(w * 0.08f, h * 0.49f)
                        close()
                    }
                    drawPath(
                        path = roof,
                        brush = Brush.verticalGradient(listOf(Color(0xFFFFCA28), Color(0xFFE65100))),
                    )
                    // White-cream arch door
                    drawRoundRect(
                        color = Color(0xFFFFF8E1),
                        topLeft = Offset(w * 0.40f, h * 0.58f),
                        size = Size(w * 0.20f, h * 0.30f),
                        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                    )
                    // Roof shine highlight
                    drawLine(
                        color = Color.White.copy(alpha = 0.55f),
                        start = Offset(w * 0.48f, h * 0.16f),
                        end = Offset(w * 0.20f, h * 0.43f),
                        strokeWidth = w * 0.06f,
                        cap = StrokeCap.Round,
                    )
                }

                MainTab.CHEAT_SHEET -> {
                    // Colorful 3D Cheat-Book / Bazaar Notebook (emerald cover, striped top edge, gold clasp)
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFF26A69A), Color(0xFF00695C))),
                        topLeft = Offset(w * 0.16f, h * 0.16f),
                        size = Size(w * 0.68f, h * 0.74f),
                        cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                    )
                    // Cream inner pages edge
                    drawRoundRect(
                        color = Color(0xFFFFFDE7),
                        topLeft = Offset(w * 0.24f, h * 0.24f),
                        size = Size(w * 0.54f, h * 0.54f),
                        cornerRadius = CornerRadius(w * 0.07f, w * 0.07f),
                    )
                    // Coral bookmark ribbon + golden star badge
                    drawRoundRect(
                        color = Color(0xFFEF5350),
                        topLeft = Offset(w * 0.60f, h * 0.14f),
                        size = Size(w * 0.12f, h * 0.32f),
                        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
                    )
                    drawCircle(
                        brush = Brush.radialGradient(listOf(Color(0xFFFFEE58), Color(0xFFFF8F00))),
                        radius = w * 0.14f,
                        center = Offset(w * 0.44f, h * 0.51f),
                    )
                }

                MainTab.PROFILE -> {
                    // Colorful 3D Avatar Badge (sky-blue gradient medallion + warm coral shirt + peach head)
                    drawCircle(
                        brush = Brush.verticalGradient(listOf(Color(0xFF29B6F6), Color(0xFF0277BD))),
                        radius = w * 0.42f,
                        center = Offset(w * 0.50f, h * 0.50f),
                    )
                    // Shoulders
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFFFFB74D), Color(0xFFF57C00))),
                        topLeft = Offset(w * 0.26f, h * 0.58f),
                        size = Size(w * 0.48f, h * 0.24f),
                        cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
                    )
                    // Head
                    drawCircle(
                        color = Color(0xFFFFE0B2),
                        radius = w * 0.16f,
                        center = Offset(w * 0.50f, h * 0.38f),
                    )
                    // Tiny golden crown dot above head
                    drawCircle(
                        color = Color(0xFFFFD54F),
                        radius = w * 0.07f,
                        center = Offset(w * 0.50f, h * 0.17f),
                    )
                }

                MainTab.GUIDE -> {
                    // Colorful 3D Royal Scroll & Guide (warm parchment + sky-blue ribbon + gold ends)
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFFFFF3E0), Color(0xFFFFCC80))),
                        topLeft = Offset(w * 0.18f, h * 0.18f),
                        size = Size(w * 0.64f, h * 0.68f),
                        cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                    )
                    // Wooden/Gold roller top & bottom
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(Color(0xFF8D6E63), Color(0xFFD7CCC8), Color(0xFF6D4C41))),
                        topLeft = Offset(w * 0.12f, h * 0.13f),
                        size = Size(w * 0.76f, h * 0.12f),
                        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
                    )
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(Color(0xFF8D6E63), Color(0xFFD7CCC8), Color(0xFF6D4C41))),
                        topLeft = Offset(w * 0.12f, h * 0.77f),
                        size = Size(w * 0.76f, h * 0.12f),
                        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
                    )
                    // Blue ink lines & emerald seal
                    drawLine(
                        color = Color(0xFF0288D1),
                        start = Offset(w * 0.30f, h * 0.38f),
                        end = Offset(w * 0.70f, h * 0.38f),
                        strokeWidth = w * 0.07f,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = Color(0xFF0288D1).copy(alpha = 0.7f),
                        start = Offset(w * 0.30f, h * 0.52f),
                        end = Offset(w * 0.60f, h * 0.52f),
                        strokeWidth = w * 0.07f,
                        cap = StrokeCap.Round,
                    )
                    drawCircle(
                        color = Color(0xFF43A047),
                        radius = w * 0.10f,
                        center = Offset(w * 0.64f, h * 0.64f),
                    )
                }

                MainTab.SETTINGS -> {
                    // Colorful 3D Glossy Gear (emerald-cyan rim + amber inner core)
                    val cx = w * 0.50f
                    val cy = h * 0.50f
                    val teeth = 8
                    for (i in 0 until teeth) {
                        val angle = (i * 360f / teeth) * (PI / 180.0)
                        val tx = cx + (w * 0.33f) * cos(angle).toFloat()
                        val ty = cy + (w * 0.33f) * sin(angle).toFloat()
                        drawCircle(
                            color = Color(0xFF1E88E5),
                            radius = w * 0.10f,
                            center = Offset(tx, ty),
                        )
                    }
                    drawCircle(
                        brush = Brush.radialGradient(listOf(Color(0xFF64B5F6), Color(0xFF1565C0))),
                        radius = w * 0.32f,
                        center = Offset(cx, cy),
                    )
                    drawCircle(
                        brush = Brush.radialGradient(listOf(Color(0xFFFFEE58), Color(0xFFFB8C00))),
                        radius = w * 0.15f,
                        center = Offset(cx, cy),
                    )
                }

                MainTab.ABOUT -> {
                    // Colorful 3D Golden Star Trophy Emblem (gold cup + crimson ribbon base)
                    drawArc(
                        color = Color(0xFFFFB300),
                        startAngle = 150f,
                        sweepAngle = 240f,
                        useCenter = false,
                        topLeft = Offset(w * 0.15f, h * 0.24f),
                        size = Size(w * 0.70f, h * 0.38f),
                        style = Stroke(width = w * 0.08f, cap = StrokeCap.Round),
                    )
                    val cup = Path().apply {
                        moveTo(w * 0.24f, h * 0.16f)
                        lineTo(w * 0.76f, h * 0.16f)
                        cubicTo(w * 0.74f, h * 0.52f, w * 0.62f, h * 0.64f, w * 0.50f, h * 0.64f)
                        cubicTo(w * 0.38f, h * 0.64f, w * 0.26f, h * 0.52f, w * 0.24f, h * 0.16f)
                        close()
                    }
                    drawPath(
                        path = cup,
                        brush = Brush.verticalGradient(listOf(Color(0xFFFFEE58), Color(0xFFF57F17))),
                    )
                    // Stem + red/gold base
                    drawRect(
                        color = Color(0xFFFFB300),
                        topLeft = Offset(w * 0.44f, h * 0.62f),
                        size = Size(w * 0.12f, h * 0.14f),
                    )
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(Color(0xFFD32F2F), Color(0xFFFF5252))),
                        topLeft = Offset(w * 0.28f, h * 0.74f),
                        size = Size(w * 0.44f, h * 0.14f),
                        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
                    )
                    // Cup highlight glint
                    drawCircle(
                        color = Color.White.copy(alpha = 0.65f),
                        radius = w * 0.06f,
                        center = Offset(w * 0.37f, h * 0.29f),
                    )
                }
            }
        }
    }
}

