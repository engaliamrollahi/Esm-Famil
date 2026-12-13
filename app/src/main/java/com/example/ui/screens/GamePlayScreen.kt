package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.ai.AiTtsController
import com.example.ai.GeminiTextAssistUiState
import com.example.data.RoundEvaluator
import com.example.data.VariantTextHelper
import com.example.model.ActiveRoundState
import com.example.model.AnimationLevel
import com.example.model.Category
import com.example.model.GameMode
import com.example.ui.components.Game3DSurfaceCard
import com.example.ui.components.cardSurfaceAccent
import com.example.model.GameVariant
import com.example.model.PersianHumorAndPersonaEngine
import com.example.model.PlayerAvatar
import com.example.ui.components.All20CompletedCelebrationBanner
import com.example.ui.components.CircularCountdownRing
import com.example.ui.components.ConfettiCelebrationOverlay
import com.example.ui.components.Game3DButton
import com.example.ui.components.GeminiTextAssistCard
import com.example.ui.components.LetterRouletteBanner
import com.example.ui.components.PersianTileBackdrop
import com.example.ui.components.RoyalDuelArenaBanner
import com.example.ui.components.categoryIcon
import com.example.ui.localization.currentAiBrand
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.currentPersonaProfile
import com.example.ui.localization.formatNum
import com.example.ui.localization.localizedOpponentName
import com.example.ui.localization.localizedPlayerName
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.localization.trTone
import com.example.ui.theme.CarvedWoodInk
import com.example.ui.theme.CarvedWoodTop
import com.example.ui.theme.EmeraldPlay
import com.example.ui.theme.LapisBlue
import com.example.ui.theme.LocalAnimationLevel
import com.example.ui.theme.LocalAppSpeedPreset
import com.example.ui.theme.LocalBatterySaverEnabled
import com.example.ui.theme.LocalEnable3dSurfaces
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldTop
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.RubyAction
import com.example.ui.theme.RubyActionLip
import com.example.ui.theme.ScoreTenGreen
import com.example.ui.theme.ScoreZeroRed
import com.example.ui.theme.TerracottaRose
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class HintStage {
    HINT_PREVIEW,
    READY_RED_CHEAT,
    CHEAT_REVEALED,
}

private data class CategoryHintState(
    val word: String,
    val stage: HintStage,
    val secondsLeft: Int = 5,
)

@Composable
fun GamePlayScreen(
    roundState: ActiveRoundState,
    playerName: String = "بازیکن",
    playerAvatar: PlayerAvatar = PlayerAvatar.PEN_MASTER,
    playerPhotoBase64: String = "",
    playerPhotoUrl: String = "",
    soundEnabled: Boolean,
    musicEnabled: Boolean = true,
    waitingForOpponentAnswers: Boolean = false,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit = {},
    onAnswerChange: (Category, String) -> Unit,
    onSubmitRound: () -> Unit,
    onExitGame: () -> Unit,
    onAllCategoriesCompleted: () -> Unit = {},
    keepScreenOn: Boolean = true,
    confirmBeforeStop: Boolean = false,
    hapticsEnabled: Boolean = true,
    reduceAnimations: Boolean = false,
    isUnbeatableBotGenerating: Boolean = false,
    isUnbeatableMode: Boolean = false,
    geminiSoloHelperState: GeminiTextAssistUiState = GeminiTextAssistUiState.Idle,
    onAskGeminiSoloHelper: () -> Unit = {},
    onClearGeminiSoloHelper: () -> Unit = {},
    onHintUsed: (String, String?) -> Unit = { _, _ -> },
    onCheatUsed: (String, String?) -> Unit = { _, _ -> },
    ttsController: AiTtsController? = null,
    modifier: Modifier = Modifier,
) {
    var showExitConfirm by remember { mutableStateOf(false) }
    var showStopConfirm by remember { mutableStateOf(false) }
    var showGeminiSoloSheet by remember { mutableStateOf(false) }
    val hintStates = remember(
        roundState.roundNumber,
        roundState.targetLetter,
        roundState.isDailyChallenge,
        roundState.gameMode,
    ) {
        mutableStateMapOf<Category, CategoryHintState>()
    }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current
    val currentView = LocalView.current
    val lang = currentAppLanguage()
    val persona = currentPersonaProfile()
    val animLevel = LocalAnimationLevel.current
    val appSpeedPreset = LocalAppSpeedPreset.current
    val batterySaver = LocalBatterySaverEnabled.current
    val effectiveReduceAnimations = reduceAnimations || animLevel != AnimationLevel.FULL || batterySaver
    val instantNoAnimations = animLevel == AnimationLevel.OFF || batterySaver
    val animScale = if (instantNoAnimations) 0f else appSpeedPreset.durationScale

    DisposableEffect(currentView, keepScreenOn) {
        val prevKeepScreenOn = currentView.keepScreenOn
        currentView.keepScreenOn = keepScreenOn
        onDispose {
            currentView.keepScreenOn = prevKeepScreenOn
        }
    }

    BackHandler {
        showExitConfirm = true
    }

    val displayedCategories = remember(roundState.activeCategories) {
        roundState.activeCategories.ifEmpty { Category.entries }
    }
    val filledCount = displayedCategories.count { !roundState.answers[it].isNullOrBlank() }
    val totalCount = displayedCategories.size
    val displayPlayer = localizedPlayerName(playerName, lang)
    val displayOpponent = localizedOpponentName(roundState.opponentName, lang)

    var confettiTriggerKey by remember(roundState.roundNumber, roundState.targetLetter, roundState.isDailyChallenge) {
        mutableIntStateOf(0)
    }
    var previousFilledCount by remember(roundState.roundNumber, roundState.targetLetter, roundState.isDailyChallenge) {
        mutableIntStateOf(0)
    }
    var show20CompletedBanner by remember(roundState.roundNumber, roundState.targetLetter, roundState.isDailyChallenge) {
        mutableStateOf(false)
    }

    LaunchedEffect(filledCount, totalCount) {
        val isAllTwentyCompleted = totalCount == Category.entries.size && filledCount == totalCount
        if (isAllTwentyCompleted && previousFilledCount < totalCount) {
            confettiTriggerKey += 1
            show20CompletedBanner = true
            onAllCategoriesCompleted()
        } else if (filledCount < totalCount) {
            show20CompletedBanner = false
        }
        previousFilledCount = filledCount
    }

    LaunchedEffect(show20CompletedBanner, confettiTriggerKey) {
        if (show20CompletedBanner) {
            delay(2600L)
            show20CompletedBanner = false
        }
    }

    val animatedProgress by animateFloatAsState(
        targetValue = filledCount.toFloat() / totalCount.coerceAtLeast(1).toFloat(),
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "gameplay_progress",
    )
    val stopReadyScaleState = if (filledCount == totalCount && !effectiveReduceAnimations) {
        val pulseTransition = rememberInfiniteTransition(label = "gameplay_pulse")
        pulseTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.025f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = (700 * animScale).toInt().coerceAtLeast(180), easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "stop_ready_scale",
        )
    } else {
        null
    }

    val use3d = LocalEnable3dSurfaces.current
    var showRoundStartBanner by remember(
        roundState.roundNumber,
        roundState.targetLetter,
        instantNoAnimations,
    ) {
        mutableStateOf(!instantNoAnimations)
    }
    LaunchedEffect(
        roundState.roundNumber,
        roundState.targetLetter,
        instantNoAnimations,
        animScale,
    ) {
        if (!instantNoAnimations) {
            showRoundStartBanner = true
            delay((1150f * animScale).toLong().coerceIn(450L, 1400L))
            showRoundStartBanner = false
        } else {
            showRoundStartBanner = false
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            IconButton(
                                onClick = { showExitConfirm = true },
                                modifier = Modifier.testTag("game_exit_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = tr("خروج از بازی", "Exit game"),
                                )
                            }
                            IconButton(onClick = onToggleMusic) {
                                Icon(
                                    imageVector = if (musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                                    contentDescription = tr("تغییر وضعیت آهنگ", "Toggle background music"),
                                )
                            }
                            IconButton(onClick = onToggleSound) {
                                Icon(
                                    imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                    contentDescription = tr("تغییر وضعیت صدا", "Toggle sound effects"),
                                )
                            }
                            if (roundState.gameMode == GameMode.AI) {
                                val aiBrand = currentAiBrand()
                                IconButton(
                                    onClick = { showGeminiSoloSheet = true },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("gameplay_gemini_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = tr("همیار هوشمند $aiBrand", "$aiBrand AI Companion"),
                                        tint = RoyalGold,
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (roundState.isDailyChallenge) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = RoyalNavy,
                                    border = BorderStroke(1.dp, RoyalGold),
                                ) {
                                    Text(
                                        text = tr("چالش روزانه", "Daily"),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = RoyalGoldTop,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Text(
                                    text = tr(
                                        "${formatNum(filledCount)}/${formatNum(totalCount)} بخش",
                                        "${formatNum(filledCount)}/${formatNum(totalCount)} filled",
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                            CircularCountdownRing(
                                remainingSeconds = roundState.remainingSeconds,
                                totalDurationSeconds = roundState.totalDurationSeconds,
                                language = lang,
                            )
                        }
                    }

                    if (roundState.gameMode == GameMode.AI && (isUnbeatableMode || isUnbeatableBotGenerating)) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = LapisBlue.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, LapisBlue.copy(alpha = 0.48f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("gameplay_unbeatable_ai_badge"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            ) {
                                if (isUnbeatableBotGenerating) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(13.dp),
                                        strokeWidth = 2.dp,
                                        color = LapisBlue,
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                }
                                Text(
                                    text = if (isUnbeatableBotGenerating) {
                                        tr(
                                            "هوش شکست‌ناپذیر آنلاین ⚡ در حال تولید پاسخ‌ها...",
                                            "Unbeatable Online AI ⚡ generating answers...",
                                        )
                                    } else {
                                        tr(
                                            "هوش شکست‌ناپذیر آنلاین ⚡",
                                            "Unbeatable Online AI ⚡",
                                        )
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = LapisBlue,
                                )
                            }
                        }
                    }

                    val peerParticipant = roundState.participants.firstOrNull { it.id != roundState.localPlayerId }
                    val playerCount = roundState.participants.size.coerceAtLeast(2)
                    // Royal VS Duel Header with Carved Letter Tile
                    RoyalDuelArenaBanner(
                        playerName = displayPlayer,
                        playerAvatar = playerAvatar,
                        opponentName = displayOpponent,
                        opponentIsBot = roundState.gameMode == GameMode.AI,
                        targetLetter = roundState.targetLetter,
                        roundNumber = roundState.roundNumber,
                        totalRounds = roundState.totalRounds,
                        playerMetricText = tr("${formatNum(filledCount)} تکمیل‌شده", "${formatNum(filledCount)} filled"),
                        opponentMetricText = tr("در حال رقابت...", "Competing..."),
                        secondaryTargetLetter = roundState.secondaryTargetLetter,
                        gameVariant = roundState.gameVariant,
                        playerPhotoBase64 = playerPhotoBase64,
                        playerPhotoUrl = playerPhotoUrl,
                        opponentAvatar = peerParticipant?.avatar ?: PlayerAvatar.EXPLORER,
                        opponentPhotoBase64 = peerParticipant?.photoBase64.orEmpty(),
                        opponentPhotoUrl = peerParticipant?.photoUrl.orEmpty(),
                        playerCount = playerCount,
                        refereeName = roundState.refereeName,
                    )

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        color = EmeraldPlay,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp)),
                    )
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Game3DButton(
                        text = trTone(
                            "استپ! تمام کردم (${formatNum(filledCount)}/${formatNum(totalCount)})",
                            "استپ بزن بترکه! (${formatNum(filledCount)}/${formatNum(totalCount)}) 🚩",
                            "STOP! Done (${formatNum(filledCount)}/${formatNum(totalCount)})",
                        ),
                        onClick = {
                            if (hapticsEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                            if (confirmBeforeStop && filledCount < totalCount) {
                                showStopConfirm = true
                            } else {
                                onSubmitRound()
                            }
                        },
                        icon = Icons.Rounded.Flag,
                        topColor = TerracottaRose,
                        bottomColor = RubyAction,
                        lipColor = RubyActionLip,
                        lipHeight = 5.dp,
                        cornerRadius = 18.dp,
                        shimmer = filledCount == totalCount && !reduceAnimations,
                        testTagName = "stop_round_button",
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxWidth()
                            .graphicsLayer {
                                val s = stopReadyScaleState?.value ?: 1f
                                scaleX = s
                                scaleY = s
                            },
                    )
                }
            }
        },
        modifier = Modifier.fillMaxSize(),
    ) { innerPadding ->
        PersianTileBackdrop(
            modifier = Modifier.padding(innerPadding),
        ) {
            Box(
                contentAlignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize(),
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxSize(),
                ) {
                    item(key = "letter_roulette_${roundState.roundNumber}_${roundState.targetLetter}_${roundState.gameVariant.id}") {
                        LetterRouletteBanner(
                            roundNumber = roundState.roundNumber,
                            targetLetter = roundState.targetLetter,
                            secondaryTargetLetter = roundState.secondaryTargetLetter,
                            gameVariant = roundState.gameVariant,
                            infoTitle = tr("راهنمای سریع این دور", "Round Quick Guide"),
                            infoBody = tr(
                                "برای هر ۲۰ بخش کلمه مطابق حرف و حالت فعال بنویسید. از آیکون لامپ «نکته» روی کارت‌ها برای راهنمایی و از آیکون ستاره نوار بالا برای همیار هوشمند AI استفاده کنید. هر زمان آماده بودید دکمه قرمز «استپ!» را بزنید.",
                                "Fill all 20 categories matching the active letter & variant. Tap the Hint bulb on any card for clues or the AI sparkle in the top bar for solo help, then press STOP! when done.",
                            ),
                            infoTestTag = "gameplay_round_info_btn",
                        )
                    }

                    itemsIndexed(
                        items = displayedCategories,
                        key = { _, category -> category.id },
                    ) { index, category ->
                        val currentAnswer = roundState.answers[category].orEmpty()
                        val liveCheck = RoundEvaluator.checkLiveAnswer(
                            answer = currentAnswer,
                            targetLetter = roundState.targetLetter,
                            secondaryTargetLetter = roundState.secondaryTargetLetter,
                            gameVariant = roundState.gameVariant,
                        )
                        val isNonEmpty = liveCheck.isNonEmpty
                        val startsCorrect = liveCheck.startsCorrect

                        // Staggered spring card entrance on round start (honors reduced/off animation & speed settings)
                        val entranceAlpha = remember(roundState.roundNumber, instantNoAnimations) {
                            Animatable(if (instantNoAnimations) 1f else 0f)
                        }
                        val entranceOffset = remember(roundState.roundNumber, instantNoAnimations) {
                            Animatable(if (instantNoAnimations) 0f else 18f)
                        }
                        LaunchedEffect(roundState.roundNumber, index, instantNoAnimations, animScale) {
                            if (instantNoAnimations) {
                                entranceAlpha.snapTo(1f)
                                entranceOffset.snapTo(0f)
                            } else {
                                val delayMs = ((index.coerceAtMost(7) * 26L) * animScale).toLong().coerceAtLeast(0L)
                                val fadeMs = (220f * animScale).toInt().coerceAtLeast(50)
                                delay(delayMs)
                                entranceAlpha.animateTo(1f, tween(fadeMs))
                            }
                        }
                        LaunchedEffect(roundState.roundNumber, index, instantNoAnimations, animScale) {
                            if (!instantNoAnimations) {
                                val delayMs = ((index.coerceAtMost(7) * 26L) * animScale).toLong().coerceAtLeast(0L)
                                delay(delayMs)
                                entranceOffset.animateTo(
                                    0f,
                                    spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
                                )
                            }
                        }

                        val borderColor by animateColorAsState(
                            targetValue = when {
                                isNonEmpty && startsCorrect -> ScoreTenGreen.copy(alpha = 0.7f)
                                isNonEmpty && !startsCorrect -> ScoreZeroRed.copy(alpha = 0.75f)
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                            },
                            animationSpec = tween(220),
                            label = "cat_border_${category.id}",
                        )

                        val hintState = hintStates[category]
                        val isAiMode = roundState.gameMode == GameMode.AI
                        val availableHints = remember(
                            roundState.targetLetter,
                            roundState.secondaryTargetLetter,
                            roundState.gameVariant,
                            category,
                            isAiMode,
                        ) {
                            if (!isAiMode) {
                                emptyList()
                            } else {
                                RoundEvaluator.getHintsForCategory(
                                    targetLetter = roundState.targetLetter,
                                    secondaryTargetLetter = roundState.secondaryTargetLetter,
                                    category = category,
                                    gameVariant = roundState.gameVariant,
                                )
                            }
                        }
                        val hasHintsAvailable = isAiMode && availableHints.isNotEmpty()

                        val lipDepth = if (use3d) 4.dp else 0.dp
                        val lipColor = when {
                            isNonEmpty && startsCorrect -> ScoreTenGreen.copy(alpha = 0.72f)
                            isNonEmpty && !startsCorrect -> ScoreZeroRed.copy(alpha = 0.72f)
                            else -> Color.Unspecified
                        }
                        val cardBorderColor = if (isNonEmpty) borderColor else Color.Unspecified
                        val visibleGreen = cardSurfaceAccent(ScoreTenGreen)
                        val visibleRed = cardSurfaceAccent(ScoreZeroRed)

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    alpha = entranceAlpha.value
                                    translationY = entranceOffset.value
                                },
                        ) {
                            Game3DSurfaceCard(
                                cornerRadius = 18.dp,
                                borderColor = cardBorderColor,
                                lipColor = lipColor,
                                lipHeight = lipDepth,
                                contentPadding = 12.dp,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isNonEmpty && startsCorrect) {
                                                ScoreTenGreen.copy(alpha = 0.16f)
                                            } else {
                                                MaterialTheme.colorScheme.primaryContainer
                                            },
                                            modifier = Modifier.size(32.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = categoryIcon(category),
                                                    contentDescription = null,
                                                    tint = if (isNonEmpty && startsCorrect) ScoreTenGreen else MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${formatNum(index + 1)}. ${category.title(lang)}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        AnimatedVisibility(
                                            visible = isNonEmpty,
                                            enter = fadeIn(tween(180)) + scaleIn(
                                                initialScale = 0.78f,
                                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                            ),
                                            exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.8f),
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Icon(
                                                    imageVector = if (startsCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                                                    contentDescription = null,
                                                    tint = if (startsCorrect) visibleGreen else visibleRed,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                                val liveStatusText = when (roundState.gameVariant) {
                                                    GameVariant.CLASSIC, GameVariant.TURBO -> if (startsCorrect) {
                                                        tr("شروع صحیح", "Valid start")
                                                    } else {
                                                        tr("با «${roundState.targetLetter}» بنویسید", "Start with «${roundState.targetLetter}»")
                                                    }
                                                    GameVariant.HYBRID -> if (startsCorrect) {
                                                        tr("حرف «${liveCheck.previewText ?: roundState.targetLetter}» ✓", "Letter «${liveCheck.previewText ?: roundState.targetLetter}» ✓")
                                                    } else {
                                                        tr(
                                                            "با «${roundState.targetLetter}» یا «${roundState.secondaryTargetLetter.orEmpty()}»",
                                                            "Use «${roundState.targetLetter}» or «${roundState.secondaryTargetLetter.orEmpty()}»",
                                                        )
                                                    }
                                                    GameVariant.CHALLENGER -> {
                                                        val sec = roundState.secondaryTargetLetter.orEmpty()
                                                        if (startsCorrect) {
                                                            tr(
                                                                "شامل «${roundState.targetLetter}» و «$sec» ✓",
                                                                "Has «${roundState.targetLetter}» & «$sec» ✓",
                                                            )
                                                        } else if (liveCheck.previewText == "BOTH") {
                                                            tr(
                                                                "هر دو حرف «${roundState.targetLetter}» و «$sec» لازم است",
                                                                "Needs both «${roundState.targetLetter}» & «$sec»",
                                                            )
                                                        } else {
                                                            val missing = liveCheck.previewText ?: sec
                                                            tr(
                                                                "حرف «$missing» هم باید باشد",
                                                                "Also needs «$missing»",
                                                            )
                                                        }
                                                    }
                                                    GameVariant.REVERSE -> if (startsCorrect) {
                                                        tr("وارانه ✓ (${liveCheck.previewText.orEmpty()})", "Rev ✓ (${liveCheck.previewText.orEmpty()})")
                                                    } else {
                                                        tr("برعکس بنویسید (${liveCheck.previewText.orEmpty()})", "Backwards (${liveCheck.previewText.orEmpty()})")
                                                    }
                                                    GameVariant.FINGLISH -> if (startsCorrect) {
                                                        tr("فینگلیش ✓", "Finglish ✓")
                                                    } else {
                                                        tr("فینگلیش با «${roundState.targetLetter}»", "Finglish for «${roundState.targetLetter}»")
                                                    }
                                                    GameVariant.ENGLISH -> {
                                                        val enL = liveCheck.previewText ?: VariantTextHelper.persianToEnglishLetter(roundState.targetLetter)
                                                        if (startsCorrect) {
                                                            tr("حرف $enL ✓", "Letter $enL ✓")
                                                        } else {
                                                            tr("به انگلیسی با «$enL»", "English with «$enL»")
                                                        }
                                                    }
                                                }
                                                Text(
                                                    text = liveStatusText,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (startsCorrect) visibleGreen else visibleRed,
                                                )
                                            }
                                        }

                                        // 2-Stage Lightbulb (AI Mode Only): Green Hint (5s partial clue) -> Fades -> Red Cheat (exact word)
                                        if (hasHintsAvailable) {
                                            val isRedCheatStage = hintState?.stage == HintStage.READY_RED_CHEAT ||
                                                hintState?.stage == HintStage.CHEAT_REVEALED
                                            val pillBg by animateColorAsState(
                                                targetValue = when (hintState?.stage) {
                                                    HintStage.READY_RED_CHEAT, HintStage.CHEAT_REVEALED -> ScoreZeroRed.copy(alpha = 0.22f)
                                                    HintStage.HINT_PREVIEW -> ScoreTenGreen.copy(alpha = 0.28f)
                                                    null -> ScoreTenGreen.copy(alpha = 0.18f)
                                                },
                                                animationSpec = tween(260),
                                                label = "hint_pill_bg_${category.id}",
                                            )
                                            val pillBorder by animateColorAsState(
                                                targetValue = if (isRedCheatStage) {
                                                    visibleRed.copy(alpha = 0.85f)
                                                } else {
                                                    visibleGreen.copy(alpha = 0.85f)
                                                },
                                                animationSpec = tween(260),
                                                label = "hint_pill_border_${category.id}",
                                            )
                                            val pillInk by animateColorAsState(
                                                targetValue = if (isRedCheatStage) visibleRed else visibleGreen,
                                                animationSpec = tween(260),
                                                label = "hint_pill_ink_${category.id}",
                                            )
                                            val pillLabel = when (hintState?.stage) {
                                                null -> tr("راهنما", "Hint")
                                                HintStage.HINT_PREVIEW -> tr(
                                                    "راهنما (${formatNum(hintState.secondsLeft)}ث)",
                                                    "Hint (${formatNum(hintState.secondsLeft)}s)",
                                                )
                                                HintStage.READY_RED_CHEAT -> tr("تقلب", "Cheat")
                                                HintStage.CHEAT_REVEALED -> tr("تقلب ✓", "Cheat ✓")
                                            }
                                            Surface(
                                                onClick = {
                                                    when (hintState?.stage) {
                                                        null -> {
                                                            if (availableHints.isNotEmpty()) {
                                                                onHintUsed(roundState.targetLetter, roundState.secondaryTargetLetter)
                                                                val chosen = availableHints.random()
                                                                hintStates[category] = CategoryHintState(
                                                                    word = chosen,
                                                                    stage = HintStage.HINT_PREVIEW,
                                                                    secondsLeft = 5,
                                                                )
                                                                scope.launch {
                                                                    for (sec in 4 downTo 0) {
                                                                        delay(1_000L)
                                                                        val current = hintStates[category]
                                                                        if (current == null || current.word != chosen || current.stage != HintStage.HINT_PREVIEW) {
                                                                            return@launch
                                                                        }
                                                                        if (sec > 0) {
                                                                            hintStates[category] = current.copy(secondsLeft = sec)
                                                                        } else {
                                                                            hintStates[category] = current.copy(
                                                                                stage = HintStage.READY_RED_CHEAT,
                                                                                secondsLeft = 0,
                                                                            )
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                        HintStage.READY_RED_CHEAT -> {
                                                            onCheatUsed(roundState.targetLetter, roundState.secondaryTargetLetter)
                                                            hintStates[category] = hintState.copy(stage = HintStage.CHEAT_REVEALED)
                                                        }
                                                        HintStage.HINT_PREVIEW, HintStage.CHEAT_REVEALED -> Unit
                                                    }
                                                },
                                                shape = RoundedCornerShape(999.dp),
                                                color = pillBg,
                                                border = BorderStroke(1.2.dp, pillBorder),
                                                modifier = Modifier.testTag("hint_btn_${category.id}"),
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Lightbulb,
                                                        contentDescription = if (isRedCheatStage) {
                                                            tr("تقلب کلمه", "Word cheat")
                                                        } else {
                                                            tr("چراغ راهنما", "Hint lightbulb")
                                                        },
                                                        tint = pillInk,
                                                        modifier = Modifier.size(15.dp),
                                                    )
                                                    Text(
                                                        text = pillLabel,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = pillInk,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                val showHintClueBanner = isAiMode && (
                                    hintState?.stage == HintStage.HINT_PREVIEW ||
                                        hintState?.stage == HintStage.CHEAT_REVEALED
                                    )
                                AnimatedVisibility(
                                    visible = showHintClueBanner,
                                    enter = fadeIn(tween(180)) + expandVertically(),
                                    exit = fadeOut(tween(300)) + shrinkVertically(tween(240)),
                                ) {
                                    if (hintState != null) {
                                        val word = hintState.word
                                        val isCheat = hintState.stage == HintStage.CHEAT_REVEALED
                                        val clueText = if (!isCheat) {
                                            when (roundState.gameVariant) {
                                                GameVariant.REVERSE -> {
                                                    val rev = word.reversed()
                                                    val prefix = rev.take(if (rev.length <= 2) 1 else 2)
                                                    tr(
                                                        "راهنما برای حرف «${roundState.targetLetter}»: «$prefix...»",
                                                        "Reverse hint for «${roundState.targetLetter}»: «$prefix...»",
                                                    )
                                                }
                                                GameVariant.FINGLISH -> {
                                                    val fing = VariantTextHelper.persianToFinglish(word)
                                                    val prefix = fing.take(if (fing.length <= 2) 1 else 2)
                                                    tr(
                                                        "راهنمای فینگلیش برای «${roundState.targetLetter}»: «$prefix...»",
                                                        "Finglish hint for «${roundState.targetLetter}»: «$prefix...»",
                                                    )
                                                }
                                                GameVariant.ENGLISH -> {
                                                    val prefix = word.take(if (word.length <= 2) 1 else 2)
                                                    val enL = VariantTextHelper.persianToEnglishLetter(roundState.targetLetter)
                                                    tr(
                                                        "راهنمای انگلیسی («$enL»): «$prefix...»",
                                                        "English hint («$enL»): «$prefix...»",
                                                    )
                                                }
                                                GameVariant.CHALLENGER -> {
                                                    val prefix = word.take(if (word.length <= 2) 1 else 2)
                                                    val sec = roundState.secondaryTargetLetter.orEmpty()
                                                    tr(
                                                        "راهنما برای «${roundState.targetLetter}» + «$sec»: «$prefix...»",
                                                        "Hint for «${roundState.targetLetter}» + «$sec»: «$prefix...»",
                                                    )
                                                }
                                                else -> {
                                                    val prefix = word.take(if (word.length <= 2) 1 else 2)
                                                    tr(
                                                        "راهنما برای حرف «${roundState.targetLetter}»: «$prefix...»",
                                                        "Hint for «${roundState.targetLetter}»: «$prefix...»",
                                                    )
                                                }
                                            }
                                        } else {
                                            when (roundState.gameVariant) {
                                                GameVariant.REVERSE -> {
                                                    val revHint = word.reversed()
                                                    tr(
                                                        "تقلب • ${category.titleFa} با «${roundState.targetLetter}» (وارانه): «$revHint» ← $word",
                                                        "Cheat • ${category.title(lang)} (Reverse): «$revHint» → $word",
                                                    )
                                                }
                                                GameVariant.FINGLISH -> {
                                                    val fing = VariantTextHelper.persianToFinglish(word)
                                                    tr(
                                                        "تقلب • ${category.titleFa} با «${roundState.targetLetter}» (فینگلیش): «$fing» ← $word",
                                                        "Cheat • ${category.title(lang)} (Finglish): «$fing» → $word",
                                                    )
                                                }
                                                GameVariant.ENGLISH -> {
                                                    val enL = VariantTextHelper.persianToEnglishLetter(roundState.targetLetter)
                                                    tr(
                                                        "تقلب • ${category.titleFa} با «$enL»: $word",
                                                        "Cheat • ${category.title(lang)} («$enL»): $word",
                                                    )
                                                }
                                                GameVariant.CHALLENGER -> {
                                                    val sec = roundState.secondaryTargetLetter.orEmpty()
                                                    tr(
                                                        "تقلب • ${category.titleFa} («${roundState.targetLetter}» و «$sec»): $word",
                                                        "Cheat • ${category.title(lang)} («${roundState.targetLetter}» + «$sec»): $word",
                                                    )
                                                }
                                                else -> tr(
                                                    "تقلب • ${category.titleFa} با «${roundState.targetLetter}» می‌شود: $word",
                                                    "Cheat • ${category.title(lang)} with «${roundState.targetLetter}»: $word",
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isCheat) {
                                                ScoreZeroRed.copy(alpha = 0.20f)
                                            } else {
                                                ScoreTenGreen.copy(alpha = 0.20f)
                                            },
                                            border = BorderStroke(
                                                1.dp,
                                                if (isCheat) visibleRed.copy(alpha = 0.7f) else visibleGreen.copy(alpha = 0.7f),
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("hint_clue_${category.id}"),
                                        ) {
                                            Text(
                                                text = clueText,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isCheat) visibleRed else visibleGreen,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            )
                                        }
                                    }
                                }

                                val fieldPlaceholder = when (roundState.gameVariant) {
                                    GameVariant.CLASSIC, GameVariant.TURBO -> tr(
                                        "${category.titleFa} با حرف «${roundState.targetLetter}»...",
                                        "${category.title(lang)} starting with «${roundState.targetLetter}»...",
                                    )
                                    GameVariant.HYBRID -> tr(
                                        "${category.titleFa} با «${roundState.targetLetter}» یا «${roundState.secondaryTargetLetter.orEmpty()}»...",
                                        "${category.title(lang)} with «${roundState.targetLetter}» or «${roundState.secondaryTargetLetter.orEmpty()}»...",
                                    )
                                    GameVariant.CHALLENGER -> tr(
                                        "${category.titleFa} شامل هر دو حرف «${roundState.targetLetter}» و «${roundState.secondaryTargetLetter.orEmpty()}»...",
                                        "${category.title(lang)} containing both «${roundState.targetLetter}» & «${roundState.secondaryTargetLetter.orEmpty()}»...",
                                    )
                                    GameVariant.REVERSE -> tr(
                                        "${category.titleFa} برعکس (مثلاً علی ← یلع)...",
                                        "${category.title(lang)} backwards...",
                                    )
                                    GameVariant.FINGLISH -> tr(
                                        "${category.titleFa} به فینگلیش (مثلاً sib / sara)...",
                                        "${category.title(lang)} in Finglish...",
                                    )
                                    GameVariant.ENGLISH -> {
                                        val enL = VariantTextHelper.persianToEnglishLetter(roundState.targetLetter)
                                        tr(
                                            "${category.titleFa} به انگلیسی با «$enL» (مثلاً jan)...",
                                            "${category.title(lang)} in English starting with «$enL»...",
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = currentAnswer,
                                    onValueChange = { onAnswerChange(category, it) },
                                    placeholder = {
                                        Text(
                                            text = fieldPlaceholder,
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                    },
                                    singleLine = true,
                                    trailingIcon = {
                                        if (isNonEmpty) {
                                            IconButton(onClick = { onAnswerChange(category, "") }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Clear,
                                                    contentDescription = tr("پاک کردن", "Clear"),
                                                )
                                            }
                                        }
                                    },
                                    keyboardOptions = KeyboardOptions(
                                        imeAction = if (index == displayedCategories.lastIndex) ImeAction.Done else ImeAction.Next,
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onNext = { focusManager.moveFocus(FocusDirection.Down) },
                                        onDone = { focusManager.clearFocus() },
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_${category.id}"),
                                )
                            }
                        }
                        }
                    }
                }
            }
        }
    }

        AnimatedVisibility(
            visible = showRoundStartBanner,
            enter = slideInVertically(tween(220)) { -it / 2 } + fadeIn(tween(200)) + scaleIn(
                initialScale = 0.85f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            ),
            exit = slideOutVertically(tween(200)) { -it / 2 } + fadeOut(tween(180)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 74.dp)
                .testTag("gameplay_round_start_banner"),
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = RoyalNavy.copy(alpha = 0.94f),
                border = BorderStroke(1.5.dp, RoyalGold),
                shadowElevation = 6.dp,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = RoyalGoldTop,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = tr(
                            "دور ${formatNum(roundState.roundNumber)} با حرف «${roundState.targetLetter}» شروع شد! ⚡",
                            "Round ${formatNum(roundState.roundNumber)} («${roundState.targetLetter}») — GO! ⚡",
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                    )
                }
            }
        }

        All20CompletedCelebrationBanner(
            visible = show20CompletedBanner,
            bannerText = PersianHumorAndPersonaEngine.all20BannerText(persona, lang),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 12.dp),
        )

        if (confettiTriggerKey > 0 && !effectiveReduceAnimations) {
            ConfettiCelebrationOverlay(
                triggerKey = confettiTriggerKey,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("confetti_overlay"),
            )
        }
    }

    if (showStopConfirm) {
        AlertDialog(
            onDismissRequest = { showStopConfirm = false },
            title = { Text(PersianHumorAndPersonaEngine.stopConfirmTitle(persona, lang)) },
            text = {
                Text(
                    PersianHumorAndPersonaEngine.stopConfirmBody(
                        persona = persona,
                        language = lang,
                        emptyCount = (totalCount - filledCount).coerceAtLeast(0),
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showStopConfirm = false
                        onSubmitRound()
                    },
                ) {
                    Text(
                        trTone("بله، استپ!", "آره بابا، استپ! 🚩", "Yes, STOP!"),
                        color = TerracottaRose,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showStopConfirm = false }) {
                    Text(trTone("ادامه بازی", "نه صبر کن بنویسم!", "Keep Writing"))
                }
            },
        )
    }

    if (waitingForOpponentAnswers) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(trTone("همگام‌سازی پاسخ‌ها", "در حال جمع کردن برگه‌ها 📋", "Syncing Answers")) },
            text = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
                    Text(
                        text = if (roundState.participants.size > 2) {
                            trTone(
                                "پاسخ‌های شما ارسال شد. در حال دریافت پاسخ‌های سایر بازیکنان (${formatNum(roundState.participants.size)} نفر)...",
                                "برگه تو اومد دست داور! وایسا بقیه (${formatNum(roundState.participants.size)} نفر) هم قاشق‌چنگال بذارن زمین...",
                                "Your answers were sent. Waiting for the other players (${formatNum(roundState.participants.size)} total)...",
                            )
                        } else {
                            trTone(
                                "پاسخ‌های شما ارسال شد. در حال دریافت پاسخ‌های $displayOpponent...",
                                "پاسخات رسید! منتظریم ببینیم $displayOpponent چه گُلی کاشته... 👀",
                                "Your answers were sent. Waiting for $displayOpponent...",
                            )
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onExitGame) {
                    Text(trTone("لغو و خروج", "بی‌خیال، بزن بیرون", "Cancel & Exit"), color = MaterialTheme.colorScheme.error)
                }
            },
        )
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text(PersianHumorAndPersonaEngine.exitMatchTitle(persona, lang)) },
            text = {
                Text(PersianHumorAndPersonaEngine.exitMatchBody(persona, lang))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitConfirm = false
                        onExitGame()
                    }
                ) {
                    Text(
                        trTone("خروج به خانه", "آره، فرار به خانه 🏃", "Back to Home"),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) {
                    Text(trTone("ادامه بازی", "نه، می‌مونم می‌جنگم! 💪", "Keep Playing"))
                }
            },
        )
    }

    if (showGeminiSoloSheet && roundState.gameMode == GameMode.AI) {
        val aiBrand = currentAiBrand()
        AlertDialog(
            onDismissRequest = { showGeminiSoloSheet = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = RoyalGold,
                    )
                    Text(
                        text = trTone(
                            "همیار هوشمند $aiBrand در بازی",
                            "رسوندن تقلبِ حلال با $aiBrand 💡😂",
                            "$aiBrand Solo Companion",
                        ),
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            },
            text = {
                GeminiTextAssistCard(
                    title = trTone(
                        "پیشنهاد سریع برای دور ${formatNum(roundState.roundNumber)}",
                        "ایده‌های آتیشی برای دور ${formatNum(roundState.roundNumber)}",
                        "Round ${formatNum(roundState.roundNumber)} Quick Ideas",
                    ),
                    subtitle = trTone(
                        "کمک هوشمند بر اساس حرف و بخش‌های خالی مانده",
                        "اگه مخت قفل کرده، یواشکی از هوش‌مصنوعی ایده بقاپ!",
                        "Smart clues for active letters & empty categories",
                    ),
                    primaryButtonLabel = trTone("دریافت ایده و کمک از $aiBrand", "از $aiBrand تقلبِ فکری بگیر!", "Get $aiBrand Ideas"),
                    state = geminiSoloHelperState,
                    utteranceId = "solo_round_helper_${roundState.roundNumber}",
                    testTagPrefix = "gameplay_gemini",
                    onRun = { onAskGeminiSoloHelper() },
                    onClear = onClearGeminiSoloHelper,
                    showQuestionInput = false,
                    ttsController = ttsController,
                )
            },
            confirmButton = {
                TextButton(onClick = { showGeminiSoloSheet = false }) {
                    Text(trTone("بازگشت به بازی", "بزن بریم تو بازی!", "Back to Match"), fontWeight = FontWeight.Bold)
                }
            },
        )
    }
}
