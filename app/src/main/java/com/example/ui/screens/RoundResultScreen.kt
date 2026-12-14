package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ai.AiTtsController
import com.example.ai.GeminiJudgeUiState
import com.example.data.VariantTextHelper
import com.example.model.Category
import com.example.model.DailyChallengeUiState
import com.example.model.GameMode
import com.example.model.GameVariant
import com.example.model.MatchSummary
import com.example.model.PersianHumorAndPersonaEngine
import com.example.model.PlayerAvatar
import com.example.model.RoundResult
import com.example.ui.components.ConfettiCelebrationOverlay
import com.example.ui.components.Game3DButton
import com.example.ui.components.Game3DSurfaceCard
import com.example.ui.components.GeminiRoundJudgeCard
import com.example.ui.components.GeminiVerdictCategoryBadge
import com.example.ui.components.LetterTileBadge
import com.example.ui.components.PersianTileBackdrop
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.ScorePill
import com.example.ui.components.SectionInfoBadgeButton
import com.example.ui.components.badgeIcon
import com.example.ui.components.bouncyPressScale
import com.example.ui.components.cardSurfaceAccent
import com.example.ui.components.categoryIcon
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.currentPersonaProfile
import com.example.ui.localization.formatNum
import com.example.ui.localization.localizedOpponentName
import com.example.ui.localization.localizedPlayerName
import com.example.ui.localization.localizedTitle
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.localization.trTone
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.AnimationLevel
import com.example.ui.theme.EmeraldPlay
import com.example.ui.theme.EmeraldPlayLip
import com.example.ui.theme.EmeraldPlayTop
import com.example.ui.theme.LapisBlue
import com.example.ui.theme.LapisBlueLip
import com.example.ui.theme.LocalAnimationLevel
import com.example.ui.theme.LocalBatterySaverEnabled
import com.example.ui.theme.LocalEnable3dSurfaces
import com.example.ui.theme.PersianTeal
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldLip
import com.example.ui.theme.RoyalGoldTop
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.ScoreTenGreen
import com.example.ui.theme.ScoreTenGreenBg
import com.example.ui.theme.TerracottaRose
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RoundResultScreen(
    roundResult: RoundResult,
    totalRounds: Int,
    matchSummary: MatchSummary?,
    playerName: String = "بازیکن",
    playerAvatar: PlayerAvatar = PlayerAvatar.PEN_MASTER,
    playerPhotoBase64: String = "",
    playerPhotoUrl: String = "",
    dailyChallengeState: DailyChallengeUiState? = null,
    onOpenDailyLeaderboard: () -> Unit = {},
    geminiJudgeState: GeminiJudgeUiState = GeminiJudgeUiState.Idle,
    onJudgeRoundWithGemini: () -> Unit = {},
    onApplyGeminiVerdicts: () -> Unit = {},
    ttsController: AiTtsController? = null,
    onToggleValidity: (Category) -> Unit = {},
    onToggleAnswerVerdict: (String, Category) -> Unit = { playerId, category ->
        if (playerId == roundResult.localPlayerId) onToggleValidity(category)
    },
    onNextRound: () -> Unit,
    onPlayAgain: () -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler {
        onReturnHome()
    }

    val lang = currentAppLanguage()
    val animLevel = LocalAnimationLevel.current
    val batterySaver = LocalBatterySaverEnabled.current
    val animationsOff = animLevel == AnimationLevel.OFF || batterySaver
    val isLastRound = roundResult.roundNumber >= totalRounds || matchSummary != null
    val displayPlayer = localizedPlayerName(playerName, lang)
    val displayOpponent = localizedOpponentName(roundResult.opponentName, lang)

    val allTwentyAnswered = remember(roundResult) {
        roundResult.evaluations.size == Category.entries.size &&
            roundResult.evaluations.all { it.playerAnswer.isNotBlank() }
    }
    val didPlayerWinMatch = remember(matchSummary, roundResult.localPlayerId) {
        if (matchSummary == null) {
            false
        } else if (matchSummary.standings.size > 1) {
            val sorted = matchSummary.standings.sortedByDescending { it.totalScore }
            val topScore = sorted.firstOrNull()?.totalScore ?: 0
            val tops = sorted.filter { it.totalScore == topScore }
            topScore > 0 && tops.size == 1 && tops.first().id == roundResult.localPlayerId
        } else {
            matchSummary.playerTotalScore > matchSummary.botTotalScore
        }
    }
    var resultConfettiTriggerKey by remember(
        roundResult.roundNumber,
        roundResult.targetLetter,
        roundResult.isDailyChallenge,
    ) {
        mutableIntStateOf(0)
    }
    LaunchedEffect(
        allTwentyAnswered,
        didPlayerWinMatch,
        roundResult.roundNumber,
        roundResult.targetLetter,
        animationsOff,
    ) {
        if (!animationsOff && (allTwentyAnswered || didPlayerWinMatch)) {
            resultConfettiTriggerKey += 1
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                val englishMapped = if (roundResult.gameVariant == GameVariant.ENGLISH) {
                    VariantTextHelper.persianToEnglishLetter(roundResult.targetLetter)
                } else {
                    null
                }
                Row(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            LetterTileBadge(letter = roundResult.targetLetter, size = 44.dp)
                            if (roundResult.gameVariant.usesDualLetters() && !roundResult.secondaryTargetLetter.isNullOrBlank()) {
                                LetterTileBadge(letter = roundResult.secondaryTargetLetter, size = 44.dp)
                            } else if (englishMapped != null) {
                                LetterTileBadge(letter = englishMapped, size = 44.dp)
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                val headerLetterSummary = when {
                                    roundResult.gameVariant == GameVariant.CHALLENGER && !roundResult.secondaryTargetLetter.isNullOrBlank() ->
                                        "«${roundResult.targetLetter}» + «${roundResult.secondaryTargetLetter}»"
                                    roundResult.gameVariant == GameVariant.HYBRID && !roundResult.secondaryTargetLetter.isNullOrBlank() ->
                                        "«${roundResult.targetLetter}» / «${roundResult.secondaryTargetLetter}»"
                                    englishMapped != null ->
                                        "«${roundResult.targetLetter}» ← $englishMapped"
                                    else -> "«${roundResult.targetLetter}»"
                                }
                                Text(
                                    text = tr(
                                        "نتایج دور ${formatNum(roundResult.roundNumber)} ($headerLetterSummary)",
                                        "Round ${formatNum(roundResult.roundNumber)} ($headerLetterSummary)",
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                if (roundResult.isDailyChallenge) {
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
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        )
                                    }
                                } else if (roundResult.gameVariant != GameVariant.CLASSIC) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = EmeraldPlay.copy(alpha = 0.16f),
                                    ) {
                                        Text(
                                            text = roundResult.gameVariant.title(lang),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldPlay,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                                if (allTwentyAnswered) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = RoyalGold.copy(alpha = 0.24f),
                                        border = BorderStroke(1.dp, RoyalGold),
                                        modifier = Modifier.testTag("result_all_20_badge"),
                                    ) {
                                        Text(
                                            text = tr("۲۰/۲۰ کامل", "20/20 Full"),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                            }
                            val refereeLabel = roundResult.refereeName.ifBlank {
                                tr("داور هوشمند خودکار", "Auto Referee")
                            }
                            Text(
                                text = if (roundResult.isLocalUserReferee) {
                                    tr(
                                        "داور: $refereeLabel (شما) — با دکمه داور کلمات را تایید یا رد کنید",
                                        "Referee: $refereeLabel (You) — tap Judge to accept/reject words",
                                    )
                                } else {
                                    tr(
                                        "داور بازی: $refereeLabel — امتیازها به‌صورت همگام محاسبه شد",
                                        "Referee: $refereeLabel — scores synced across players",
                                    )
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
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
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    if (!isLastRound) {
                        val isMultiplayerGuest = (roundResult.gameMode == GameMode.LOCAL_NETWORK || roundResult.gameMode == GameMode.ONLINE) &&
                            !roundResult.isHost
                        if (isMultiplayerGuest) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .widthIn(max = 720.dp)
                                    .fillMaxWidth(),
                            ) {
                                OutlinedButton(
                                    onClick = onReturnHome,
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(vertical = 14.dp),
                                    modifier = Modifier.weight(0.9f),
                                ) {
                                    Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(tr("خروج", "Exit"), fontWeight = FontWeight.Bold)
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.weight(1.6f),
                                ) {
                                    Text(
                                        text = tr(
                                            "در انتظار شروع دور ${formatNum(roundResult.roundNumber + 1)} توسط میزبان...",
                                            "Waiting for host to start Round ${formatNum(roundResult.roundNumber + 1)}...",
                                        ),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                    )
                                }
                            }
                        } else {
                            Game3DButton(
                                text = trTone(
                                    "شروع دور بعدی (${formatNum(roundResult.roundNumber + 1)} از ${formatNum(totalRounds)})",
                                    "بزن بریم دور بعدی! (${formatNum(roundResult.roundNumber + 1)} از ${formatNum(totalRounds)}) 🔥",
                                    "Start Next Round (${formatNum(roundResult.roundNumber + 1)} of ${formatNum(totalRounds)})",
                                ),
                                onClick = onNextRound,
                                trailingIcon = Icons.AutoMirrored.Rounded.NavigateNext,
                                topColor = EmeraldPlayTop,
                                bottomColor = EmeraldPlay,
                                lipColor = EmeraldPlayLip,
                                shimmer = true,
                                testTagName = "next_round_button",
                                modifier = Modifier
                                    .widthIn(max = 720.dp)
                                    .fillMaxWidth(),
                            )
                        }
                    } else {
                        val homeInteraction = remember { MutableInteractionSource() }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .widthIn(max = 720.dp)
                                .fillMaxWidth(),
                        ) {
                            OutlinedButton(
                                onClick = onReturnHome,
                                interactionSource = homeInteraction,
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(vertical = 15.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .bouncyPressScale(homeInteraction, pressedScale = 0.95f)
                                    .testTag("result_home_button"),
                            ) {
                                Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(trTone("صفحه اصلی", "برگشت به خونه", "Home"), fontWeight = FontWeight.Bold)
                            }
                            if (roundResult.gameMode == GameMode.AI || roundResult.isHost) {
                                Game3DButton(
                                    text = if (roundResult.gameMode == GameMode.ONLINE) {
                                        trTone("بازگشت به لابی اتاق", "برگردیم تو لابی! 🛋️", "Back to Room Lobby")
                                    } else {
                                        trTone("بازی دوباره", "یه دست دیگه بزنیم! 🔁", "Play Again")
                                    },
                                    onClick = onPlayAgain,
                                    icon = Icons.Rounded.Replay,
                                    topColor = PersianTeal,
                                    bottomColor = LapisBlue,
                                    lipColor = LapisBlueLip,
                                    shimmer = true,
                                    testTagName = "play_again_button",
                                    modifier = Modifier.weight(1.25f),
                                )
                            }
                        }
                    }
                }
            }
        },
        modifier = modifier.fillMaxSize(),
    ) { innerPadding ->
        PersianTileBackdrop(modifier = Modifier.padding(innerPadding)) {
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
                    if (matchSummary != null) {
                        item {
                            AnimatedMatchSummaryCard(
                                matchSummary = matchSummary,
                                localPlayerId = roundResult.localPlayerId,
                                lang = lang,
                            )
                        }
                    }

                    if (roundResult.isDailyChallenge && dailyChallengeState != null) {
                        item {
                            DailyChallengeResultRankCard(
                                roundResult = roundResult,
                                dailyState = dailyChallengeState,
                                onOpenDailyLeaderboard = onOpenDailyLeaderboard,
                            )
                        }
                    }

                    // Multi-player Leaderboard Card OR 2-Player Royal VS Round Scoreboard Card
                    if (roundResult.participants.size > 1) {
                        item {
                            MultiPlayerRoundStandingsCard(
                                participants = roundResult.participants,
                                localPlayerId = roundResult.localPlayerId,
                                refereeName = roundResult.refereeName,
                            )
                        }
                    } else {
                        item {
                            val animatedPlayerRoundScore by animateIntAsState(
                                targetValue = roundResult.playerRoundScore,
                                animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
                                label = "player_round_score_anim",
                            )
                            val animatedBotRoundScore by animateIntAsState(
                                targetValue = roundResult.botRoundScore,
                                animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
                                label = "bot_round_score_anim",
                            )
                            val totalRoundPoints = (roundResult.playerRoundScore + roundResult.botRoundScore).coerceAtLeast(1)
                            val playerShare by animateFloatAsState(
                                targetValue = roundResult.playerRoundScore.toFloat() / totalRoundPoints.toFloat(),
                                animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
                                label = "round_duel_share",
                            )
                            val playerAhead = roundResult.playerRoundScore >= roundResult.botRoundScore

                            Game3DSurfaceCard(
                                borderColor = RoyalGold.copy(alpha = 0.6f),
                                lipColor = RoyalGoldLip.copy(alpha = 0.3f),
                                infoTitle = tr("تابلوی امتیاز این دور", "Round Scoreboard"),
                                infoBody = tr(
                                    "مقایسه امتیاز این دور شما و حریف؛ پاسخ یکتا ۱۰ امتیاز، پاسخ مشترک صحیح ۵ امتیاز و پاسخ خالی یا نامعتبر ۰ امتیاز محاسبه می‌شود.",
                                    "Shows this round's point split between you and your opponent (10 pts unique, 5 pts shared, 0 pts invalid/blank).",
                                ),
                                infoTestTag = "result_scoreboard_info_btn",
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(end = 22.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    // Player Score Side
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        PlayerAvatarBadge(
                                            avatar = playerAvatar,
                                            size = 44.dp,
                                            photoBase64 = playerPhotoBase64,
                                            photoUrl = playerPhotoUrl,
                                        )
                                    Text(
                                        text = displayPlayer,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = formatNum(animatedPlayerRoundScore),
                                        style = MaterialTheme.typography.headlineLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ScoreTenGreen,
                                    )
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    if (playerAhead && roundResult.playerRoundScore > roundResult.botRoundScore) {
                                        Icon(
                                            imageVector = Icons.Rounded.WorkspacePremium,
                                            contentDescription = null,
                                            tint = RoyalGold,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = RoyalNavy,
                                        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.7f)),
                                    ) {
                                        Text(
                                            text = "VS",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = RoyalGoldTop,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                        )
                                    }
                                }

                                // Opponent Score Side
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    PlayerAvatarBadge(
                                        avatar = PlayerAvatar.EXPLORER,
                                        size = 44.dp,
                                        useOpponentPalette = true,
                                    )
                                    Text(
                                        text = displayOpponent,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = formatNum(animatedBotRoundScore),
                                        style = MaterialTheme.typography.headlineLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = SaffronGold,
                                    )
                                }
                            }

                            // Duel tug-of-war bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(SaffronGold.copy(alpha = 0.35f)),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(playerShare.coerceIn(0.08f, 0.92f))
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(Brush.horizontalGradient(listOf(EmeraldPlayTop, ScoreTenGreen))),
                                )
                            }
                        }
                    }
                    }

                    item(key = "gemini_judge_card") {
                        GeminiRoundJudgeCard(
                            judgeState = geminiJudgeState,
                            roundNumber = roundResult.roundNumber,
                            hasAnswersToJudge = roundResult.evaluations.any { it.playerAnswer.isNotBlank() },
                            canApplyVerdicts = roundResult.isLocalUserReferee && roundResult.gameMode == GameMode.AI,
                            onRequestJudge = onJudgeRoundWithGemini,
                            onApplyVerdicts = onApplyGeminiVerdicts,
                            ttsController = ttsController,
                        )
                    }

                    items(
                        items = roundResult.evaluations,
                        key = { it.category.id },
                    ) { eval ->
                        val evalAccentBorder = when {
                            eval.playerScore >= 10 -> ScoreTenGreen.copy(alpha = 0.55f)
                            eval.playerScore > 0 -> RoyalGold.copy(alpha = 0.6f)
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.42f)
                        }
                        val evalAccentLip = when {
                            eval.playerScore >= 10 -> EmeraldPlayLip.copy(alpha = 0.45f)
                            eval.playerScore > 0 -> RoyalGoldLip.copy(alpha = 0.45f)
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.34f)
                        }
                        Game3DSurfaceCard(
                            containerColor = MaterialTheme.colorScheme.surface,
                            borderColor = evalAccentBorder,
                            lipColor = evalAccentLip,
                            cornerRadius = 18.dp,
                            lipHeight = 3.dp,
                            contentPadding = 14.dp,
                        ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(9.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            modifier = Modifier.size(30.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = categoryIcon(eval.category),
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.size(17.dp),
                                                )
                                            }
                                        }
                                        Text(
                                            text = eval.category.title(lang),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                    }
                                    ScorePill(score = eval.playerScore)
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                                if (eval.peerAnswers.size > 1) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        val sortedEntries = remember(eval.peerAnswers, roundResult.localPlayerId) {
                                            eval.peerAnswers.sortedWith(
                                                compareByDescending<com.example.model.PlayerCategoryAnswerEntry> {
                                                    it.playerId == roundResult.localPlayerId
                                                }.thenByDescending { it.score }
                                            )
                                        }
                                        sortedEntries.forEach { entry ->
                                            val isMe = entry.playerId == roundResult.localPlayerId
                                            val entryStatus = when {
                                                entry.answer.isBlank() -> tr("خالی", "Empty")
                                                !entry.startsWithCorrectLetter -> tr("حرف نادرست", "Wrong start")
                                                !entry.isValid -> tr("رد شده توسط داور", "Rejected by referee")
                                                entry.isShared -> tr("پاسخ مشترک", "Shared")
                                                else -> tr("قبول", "Accepted")
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (isMe) {
                                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
                                                } else {
                                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f)
                                                },
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp),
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
                                                            PlayerAvatarBadge(
                                                                avatar = entry.avatar,
                                                                size = 28.dp,
                                                                useOpponentPalette = !isMe,
                                                                photoBase64 = entry.photoBase64,
                                                                photoUrl = entry.photoUrl,
                                                            )
                                                            Column {
                                                                Text(
                                                                    text = if (isMe) "${entry.playerName} (${tr("شما", "You")})" else entry.playerName,
                                                                    style = MaterialTheme.typography.labelMedium,
                                                                    fontWeight = FontWeight.Bold,
                                                                )
                                                                Text(
                                                                    text = entry.answer.ifBlank { tr("— (خالی)", "— (Empty)") },
                                                                    style = MaterialTheme.typography.bodyMedium,
                                                                    fontWeight = FontWeight.SemiBold,
                                                                )
                                                                if (!entry.convertedAnswer.isNullOrBlank()) {
                                                                    val convLabel = when (roundResult.gameVariant) {
                                                                        GameVariant.FINGLISH -> tr("فارسی: ${entry.convertedAnswer}", "Persian: ${entry.convertedAnswer}")
                                                                        GameVariant.REVERSE -> tr("اصل: ${entry.convertedAnswer}", "Forward: ${entry.convertedAnswer}")
                                                                        else -> entry.convertedAnswer
                                                                    }
                                                                    Text(
                                                                        text = convLabel,
                                                                        style = MaterialTheme.typography.labelSmall,
                                                                        color = PersianTeal,
                                                                        fontWeight = FontWeight.Bold,
                                                                    )
                                                                }
                                                            }
                                                        }
                                                        ScorePill(score = entry.score)
                                                    }
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically,
                                                    ) {
                                                        Text(
                                                            text = entryStatus,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = if (entry.isValid) ScoreTenGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                                            fontWeight = FontWeight.SemiBold,
                                                        )
                                                        if (roundResult.isLocalUserReferee && entry.answer.isNotBlank() && entry.startsWithCorrectLetter) {
                                                            TextButton(
                                                                onClick = { onToggleAnswerVerdict(entry.playerId, eval.category) },
                                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                                modifier = Modifier.testTag("verdict_${eval.category.id}_${entry.playerId}"),
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Rounded.Gavel,
                                                                    contentDescription = null,
                                                                    modifier = Modifier.size(15.dp),
                                                                )
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                Text(
                                                                    text = if (entry.isValid) tr("رد داور", "Reject") else tr("تایید داور", "Accept"),
                                                                    style = MaterialTheme.typography.labelMedium,
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                                Text(
                                                    text = tr("پاسخ شما:", "Your Answer:"),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                                Text(
                                                    text = eval.playerAnswer.ifBlank { tr("— (خالی)", "— (Empty)") },
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                                if (!eval.convertedPlayerAnswer.isNullOrBlank()) {
                                                    val convLabel = when (roundResult.gameVariant) {
                                                        GameVariant.FINGLISH -> tr(
                                                            "فارسی: ${eval.convertedPlayerAnswer}",
                                                            "Persian: ${eval.convertedPlayerAnswer}",
                                                        )
                                                        GameVariant.REVERSE -> tr(
                                                            "اصل: ${eval.convertedPlayerAnswer}",
                                                            "Forward: ${eval.convertedPlayerAnswer}",
                                                        )
                                                        else -> eval.convertedPlayerAnswer
                                                    }
                                                    Text(
                                                        text = convLabel,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = PersianTeal,
                                                    )
                                                }
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                                Text(
                                                    text = tr(
                                                        "$displayOpponent (${formatNum(eval.botScore)} امتیاز):",
                                                        "$displayOpponent (${formatNum(eval.botScore)} pts):",
                                                    ),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                                Text(
                                                    text = eval.botAnswer.ifBlank { tr("— (خالی)", "— (Empty)") },
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Medium,
                                                )
                                                if (!eval.convertedBotAnswer.isNullOrBlank()) {
                                                    val oppConvLabel = when (roundResult.gameVariant) {
                                                        GameVariant.FINGLISH -> if (roundResult.gameMode == GameMode.AI) {
                                                            tr(
                                                                "فینگلیش: ${eval.convertedBotAnswer}",
                                                                "Finglish: ${eval.convertedBotAnswer}",
                                                            )
                                                        } else {
                                                            tr(
                                                                "فارسی: ${eval.convertedBotAnswer}",
                                                                "Persian: ${eval.convertedBotAnswer}",
                                                            )
                                                        }
                                                        GameVariant.REVERSE -> tr(
                                                            "اصل: ${eval.convertedBotAnswer}",
                                                            "Forward: ${eval.convertedBotAnswer}",
                                                        )
                                                        else -> eval.convertedBotAnswer
                                                    }
                                                    Text(
                                                        text = oppConvLabel,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        val statusText = when {
                                            eval.playerAnswer.isBlank() -> tr("پاسخ داده نشده", "No answer")
                                            !eval.startsWithCorrectLetter -> when (roundResult.gameVariant) {
                                                GameVariant.HYBRID -> tr(
                                                    "با «${roundResult.targetLetter}» یا «${roundResult.secondaryTargetLetter.orEmpty()}» شروع نشده",
                                                    "Must start with «${roundResult.targetLetter}» or «${roundResult.secondaryTargetLetter.orEmpty()}»",
                                                )
                                                GameVariant.CHALLENGER -> tr(
                                                    "هر دو حرف «${roundResult.targetLetter}» و «${roundResult.secondaryTargetLetter.orEmpty()}» در کلمه نیست",
                                                    "Must contain both «${roundResult.targetLetter}» & «${roundResult.secondaryTargetLetter.orEmpty()}»",
                                                )
                                                GameVariant.REVERSE -> tr(
                                                    "برعکس‌شده باید با «${roundResult.targetLetter}» شروع شود",
                                                    "Reversed word must start with «${roundResult.targetLetter}»",
                                                )
                                                GameVariant.FINGLISH -> tr(
                                                    "با صدای «${roundResult.targetLetter}» به فینگلیش شروع نشده",
                                                    "Finglish must match «${roundResult.targetLetter}»",
                                                )
                                                GameVariant.ENGLISH -> {
                                                    val enL = VariantTextHelper.persianToEnglishLetter(roundResult.targetLetter)
                                                    tr(
                                                        "با حرف انگلیسی «$enL» شروع نشده",
                                                        "Must start with English «$enL»",
                                                    )
                                                }
                                                else -> tr(
                                                    "با حرف «${roundResult.targetLetter}» شروع نشده",
                                                    "Must start with «${roundResult.targetLetter}»",
                                                )
                                            }
                                            !eval.isPlayerValid -> tr("رد شده توسط داور", "Rejected by referee")
                                            eval.isSharedAnswer -> tr("پاسخ مشترک با حریف", "Shared answer (5 pts)")
                                            eval.isKnownInWordBank -> tr("تاییدشده در بانک کلمات", "Verified in word bank")
                                            else -> tr("پذیرفته‌شده (کلمه آزاد)", "Accepted (custom word)")
                                        }
                                        Text(
                                            text = statusText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (eval.isPlayerValid) ScoreTenGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.SemiBold,
                                        )

                                        if (roundResult.isLocalUserReferee && eval.playerAnswer.isNotBlank() && eval.startsWithCorrectLetter) {
                                            TextButton(
                                                onClick = { onToggleAnswerVerdict(roundResult.localPlayerId, eval.category) },
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                                modifier = Modifier.testTag("verdict_${eval.category.id}_${roundResult.localPlayerId}"),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Gavel,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = if (eval.isPlayerValid) tr("رد داور", "Reject") else tr("تایید داور", "Accept"),
                                                    style = MaterialTheme.typography.labelMedium,
                                                )
                                            }
                                        }
                                    }
                                }

                                val aiVerdict = (geminiJudgeState as? GeminiJudgeUiState.Success)
                                    ?.takeIf { it.roundNumber == roundResult.roundNumber }
                                    ?.verdictsByCategoryId
                                    ?.get(eval.category.id)
                                if (aiVerdict != null) {
                                    GeminiVerdictCategoryBadge(verdict = aiVerdict)
                                }
                            }
                    }
                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
            }
        }
    }

        if (resultConfettiTriggerKey > 0) {
            ConfettiCelebrationOverlay(
                triggerKey = resultConfettiTriggerKey,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("result_confetti_overlay"),
            )
        }
    }
}

@Composable
private fun DailyChallengeResultRankCard(
    roundResult: RoundResult,
    dailyState: DailyChallengeUiState,
    onOpenDailyLeaderboard: () -> Unit,
) {
    val rank = dailyState.globalRank
    val total = dailyState.totalParticipants
    val validCount = roundResult.evaluations.count { it.isPlayerValid }
    Game3DSurfaceCard(
        containerColor = RoyalNavy,
        borderColor = RoyalGold,
        lipColor = RoyalGoldLip,
        infoTitle = tr("رتبه‌بندی جهانی چالش روزانه", "Daily Challenge Global Rank"),
        infoBody = tr(
            "جایگاه امروز شما در میان تمام شرکت‌کنندگان چالش ۵ دسته‌بندی روزانه. اگر آفلاین باشید نتیجه ذخیره شده و با اولین اتصال در جدول جهانی ثبت می‌شود.",
            "Your global standing among today's 5-category Daily Challenge players. Offline results cache safely and sync once online.",
        ),
        infoTestTag = "result_daily_info_btn",
        modifier = Modifier.testTag("result_daily_rank_card"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                Text(
                    text = tr("رتبه جهانی چالش روزانه", "Daily Challenge Global Rank"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = RoyalGoldTop,
                )
                Text(
                    text = if (rank != null && total > 0) {
                        tr(
                            "رتبه #${formatNum(rank)} از ${formatNum(total)} شرکت‌کننده • ${formatNum(validCount)} از ۵ بخش صحیح",
                            "Rank #${formatNum(rank)} of ${formatNum(total)} players • ${formatNum(validCount)}/5 valid",
                        )
                    } else {
                        tr(
                            "نتیجه در دستگاه ذخیره شد (${formatNum(validCount)}/۵ صحیح) — با اتصال اینترنت در جدول جهانی ثبت می‌شود.",
                            "Saved locally (${formatNum(validCount)}/5 valid) — syncs to global leaderboard when online.",
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f),
                )
            }
            if (rank != null) {
                Surface(
                    shape = CircleShape,
                    color = RoyalGold,
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "#${formatNum(rank)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalNavy,
                        )
                    }
                }
            }
        }
        Game3DButton(
            text = tr("مشاهده رده‌بندی جهانی امروز", "View Today's Global Leaderboard"),
            onClick = onOpenDailyLeaderboard,
            icon = Icons.Rounded.EmojiEvents,
            topColor = RoyalGoldTop,
            bottomColor = RoyalGold,
            lipColor = RoyalGoldLip,
            contentColor = RoyalNavy,
            lipHeight = 4.dp,
            cornerRadius = 14.dp,
            testTagName = "result_daily_leaderboard_button",
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun MultiPlayerRoundStandingsCard(
    participants: List<com.example.model.MultiplayerParticipant>,
    localPlayerId: String,
    refereeName: String,
) {
    val sorted = remember(participants) {
        participants.sortedByDescending { it.totalScore }
    }
    Game3DSurfaceCard(
        borderColor = RoyalGold.copy(alpha = 0.6f),
        lipColor = RoyalGoldLip.copy(alpha = 0.3f),
        infoTitle = tr("جدول رده‌بندی بازیکنان اتاق", "Multiplayer Room Standings"),
        infoBody = tr(
            "رتبه لحظه‌ای و مجموع امتیاز همه بازیکنان حاضر در مسابقه گروهی همراه با نام داور منتخب بازی.",
            "Live total & round scores for every participant in the multiplayer match alongside the designated referee.",
        ),
        infoTestTag = "result_standings_info_btn",
        modifier = Modifier.testTag("multiplayer_round_standings"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = tr(
                    "جدول امتیاز بازیکنان (${formatNum(sorted.size)} نفر)",
                    "Player Standings (${formatNum(sorted.size)} Players)",
                ),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
            )
            if (refereeName.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = RoyalGold.copy(alpha = 0.2f),
                ) {
                    Text(
                        text = tr("داور: $refereeName", "Referee: $refereeName"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            sorted.forEachIndexed { index, p ->
                val isMe = p.id == localPlayerId
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isMe) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    },
                    border = if (index == 0) BorderStroke(1.2.dp, RoyalGold) else null,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = "${formatNum(index + 1)}.",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (index == 0) RoyalGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            PlayerAvatarBadge(
                                avatar = p.avatar,
                                size = 34.dp,
                                useOpponentPalette = !isMe,
                                photoBase64 = p.photoBase64,
                                photoUrl = p.photoUrl,
                            )
                            Column {
                                val tags = buildList {
                                    if (isMe) add(tr("شما", "You"))
                                    if (p.isHost) add(tr("میزبان", "Host"))
                                    if (p.isReferee) add(tr("داور", "Referee"))
                                }
                                Text(
                                    text = if (tags.isEmpty()) p.name else "${p.name} (${tags.joinToString(" • ")})",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = tr(
                                        "این دور: ${formatNum(p.lastRoundScore)}",
                                        "This round: ${formatNum(p.lastRoundScore)}",
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = ScoreTenGreenBg,
                        ) {
                            Text(
                                text = tr("کل: ${formatNum(p.totalScore)}", "Total: ${formatNum(p.totalScore)}"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = ScoreTenGreen,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedMatchSummaryCard(
    matchSummary: MatchSummary,
    localPlayerId: String,
    lang: com.example.model.AppLanguage,
) {
    val persona = currentPersonaProfile()
    val animLevel = LocalAnimationLevel.current
    val batterySaver = LocalBatterySaverEnabled.current
    val use3d = LocalEnable3dSurfaces.current
    val animationsOff = animLevel == AnimationLevel.OFF || batterySaver

    val sortedStandings = remember(matchSummary.standings) {
        matchSummary.standings.sortedByDescending { it.totalScore }
    }
    val hasMultiStandings = sortedStandings.size > 1
    val topStandingScore = sortedStandings.firstOrNull()?.totalScore ?: 0
    val topStandings = sortedStandings.filter { it.totalScore == topStandingScore }

    val playerWon = if (hasMultiStandings) {
        topStandingScore > 0 && topStandings.size == 1 && topStandings.first().id == localPlayerId
    } else {
        matchSummary.playerTotalScore > matchSummary.botTotalScore
    }
    val isTie = if (hasMultiStandings) {
        topStandings.size > 1 && topStandings.any { it.id == localPlayerId }
    } else {
        matchSummary.playerTotalScore == matchSummary.botTotalScore
    }
    val winnerName = topStandings.firstOrNull()?.name ?: localizedOpponentName(matchSummary.opponentName, lang)
    val summaryOpponent = localizedOpponentName(matchSummary.opponentName, lang)

    val animatedPlayerTotal by animateIntAsState(
        targetValue = matchSummary.playerTotalScore,
        animationSpec = tween(durationMillis = if (animationsOff) 0 else 850, easing = FastOutSlowInEasing),
        label = "match_player_total",
    )
    val animatedBotTotal by animateIntAsState(
        targetValue = matchSummary.botTotalScore,
        animationSpec = tween(durationMillis = if (animationsOff) 0 else 850, easing = FastOutSlowInEasing),
        label = "match_bot_total",
    )

    val badgePop = remember(animationsOff) { Animatable(if (animationsOff) 1f else 0.35f) }
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(playerWon, isTie, animationsOff) {
        if (animationsOff) {
            badgePop.snapTo(1f)
        } else {
            badgePop.snapTo(0.35f)
            badgePop.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }
    }
    LaunchedEffect(playerWon, isTie, animationsOff) {
        if (!animationsOff && !playerWon && !isTie) {
            val deltas = listOf(-14f, 12f, -9f, 7f, -4f, 0f)
            deltas.forEach { target ->
                shakeOffset.animateTo(target, animationSpec = tween(durationMillis = 55))
            }
        } else {
            shakeOffset.snapTo(0f)
        }
    }

    val particlePhase = remember { Animatable(0f) }
    val iconFloat = remember { Animatable(0f) }
    LaunchedEffect(playerWon, isTie, animationsOff) {
        if (!animationsOff && (playerWon || !isTie)) {
            particlePhase.snapTo(0f)
            particlePhase.animateTo(
                targetValue = 1.6f,
                animationSpec = tween(durationMillis = 5200, easing = LinearEasing),
            )
        } else {
            particlePhase.snapTo(0f)
        }
    }
    LaunchedEffect(playerWon, isTie, animationsOff) {
        if (animationsOff) {
            iconFloat.snapTo(0f)
        } else {
            val bobTargets = listOf(-6f, 4f, -4f, 0f)
            bobTargets.forEach { target ->
                iconFloat.animateTo(target, animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing))
            }
        }
    }

    val sunRotationState = if (playerWon && !animationsOff) {
        val rayTransition = rememberInfiniteTransition(label = "victory_sunburst")
        rayTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "victory_sun_deg",
        )
    } else {
        null
    }

    val summaryLipHeight = if (use3d) 6.dp else 0.dp
    val summaryLipColor = when {
        playerWon -> RoyalGoldLip
        isTie -> PersianTeal.copy(alpha = 0.65f)
        else -> TerracottaRose.copy(alpha = 0.65f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { translationX = shakeOffset.value }
            .padding(bottom = summaryLipHeight)
            .testTag("match_summary_card"),
    ) {
        if (use3d) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(y = summaryLipHeight)
                    .clip(RoundedCornerShape(24.dp))
                    .background(summaryLipColor),
            )
        }
        val visibleTieAccent = cardSurfaceAccent(PersianTeal)
        val visibleLossAccent = cardSurfaceAccent(TerracottaRose)
        Game3DSurfaceCard(
            cornerRadius = 24.dp,
            containerColor = if (playerWon) RoyalNavy else Color.Unspecified,
            borderColor = when {
                playerWon -> RoyalGold
                isTie -> visibleTieAccent.copy(alpha = 0.72f)
                else -> visibleLossAccent.copy(alpha = 0.72f)
            },
            lipHeight = 0.dp,
            contentPadding = 0.dp,
            infoTitle = tr("خلاصه نهایی کل مسابقه", "Final Match Summary"),
            infoBody = tr(
                "نتیجه نهایی مجموع تمام دورهای این بازی، برنده مسابقه و جایزه سکه طلا که به حساب شما اضافه شده است.",
                "Final aggregate result across all rounds played, declaring the winner and gold coins rewarded.",
            ),
            infoTestTag = "result_match_summary_info_btn",
            modifier = Modifier.fillMaxWidth(),
        ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Animated Celebration Confetti / Sunburst / Defeat Particle Canvas
            Canvas(modifier = Modifier.matchParentSize()) {
                val sunDeg = sunRotationState?.value
                if (playerWon && sunDeg != null) {
                    rotate(degrees = sunDeg, pivot = Offset(size.width * 0.5f, 54.dp.toPx())) {
                        val rayCenter = Offset(size.width * 0.5f, 54.dp.toPx())
                        for (r in 0 until 12) {
                            val angleRad = (r * 30.0) * Math.PI / 180.0
                            val end = Offset(
                                x = rayCenter.x + (cos(angleRad) * size.maxDimension * 0.45f).toFloat(),
                                y = rayCenter.y + (sin(angleRad) * size.maxDimension * 0.45f).toFloat(),
                            )
                            drawLine(
                                color = RoyalGoldTop.copy(alpha = 0.14f),
                                start = rayCenter,
                                end = end,
                                strokeWidth = 10.dp.toPx(),
                            )
                        }
                    }
                }
                val phase = particlePhase.value
                if (playerWon && phase in 0.001f..1.599f) {
                    val colors = listOf(RoyalGold, EmeraldPlayTop, TerracottaRose, Color.White)
                    for (i in 0 until 28) {
                        val seedX = ((i * 73 + 19) % 100) / 100f
                        val speed = 0.6f + ((i % 4) * 0.25f)
                        val progress = (phase * speed + (i * 0.13f)) % 1f
                        val x = size.width * seedX + sin(progress * 6.28f + i) * 16f
                        val y = size.height * progress
                        val radius = 3.5f + (i % 3) * 2.4f
                        drawCircle(
                            color = colors[i % colors.size].copy(alpha = (1f - progress) * 0.72f),
                            radius = radius,
                            center = Offset(x, y),
                        )
                    }
                } else if (!isTie && phase in 0.001f..1.599f) {
                    for (i in 0 until 14) {
                        val seedX = ((i * 67 + 11) % 100) / 100f
                        val progress = (phase * 0.75f + (i * 0.17f)) % 1f
                        val x = size.width * seedX + cos(progress * 3.14f + i) * 6f
                        val y = size.height * progress
                        drawCircle(
                            color = TerracottaRose.copy(alpha = (1f - progress) * 0.28f),
                            radius = 3.4f,
                            center = Offset(x, y),
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = when {
                        playerWon -> RoyalGold.copy(alpha = 0.24f)
                        isTie -> PersianTeal.copy(alpha = 0.16f)
                        else -> TerracottaRose.copy(alpha = 0.16f)
                    },
                    border = BorderStroke(
                        2.dp,
                        when {
                            playerWon -> RoyalGold
                            isTie -> PersianTeal.copy(alpha = 0.5f)
                            else -> TerracottaRose.copy(alpha = 0.5f)
                        },
                    ),
                    modifier = Modifier
                        .size(72.dp)
                        .graphicsLayer {
                            scaleX = badgePop.value
                            scaleY = badgePop.value
                            translationY = iconFloat.value
                        },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when {
                                playerWon -> Icons.Rounded.EmojiEvents
                                isTie -> Icons.Rounded.Handshake
                                else -> Icons.AutoMirrored.Rounded.TrendingDown
                            },
                            contentDescription = null,
                            tint = when {
                                playerWon -> RoyalGoldTop
                                isTie -> cardSurfaceAccent(PersianTeal)
                                else -> cardSurfaceAccent(TerracottaRose)
                            },
                            modifier = Modifier.size(40.dp),
                        )
                    }
                }
                Text(
                    text = PersianHumorAndPersonaEngine.matchOutcomeHeadline(
                        persona = persona,
                        language = lang,
                        playerWon = playerWon,
                        isTie = isTie,
                        opponentOrWinnerName = if (hasMultiStandings) winnerName else summaryOpponent,
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    color = if (playerWon) Color.White else MaterialTheme.colorScheme.onSurface,
                )
                if (!playerWon && !isTie) {
                    Text(
                        text = PersianHumorAndPersonaEngine.matchLossSubtext(persona, lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
                if (hasMultiStandings) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        sortedStandings.forEachIndexed { idx, p ->
                            val isMe = p.id == localPlayerId
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (playerWon) {
                                    Color.White.copy(alpha = if (isMe) 0.22f else 0.12f)
                                } else {
                                    MaterialTheme.colorScheme.surface.copy(alpha = if (isMe) 0.92f else 0.65f)
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = "${formatNum(idx + 1)}.",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (idx == 0) RoyalGoldTop else if (playerWon) Color.White else MaterialTheme.colorScheme.onSurface,
                                        )
                                        PlayerAvatarBadge(
                                            avatar = p.avatar,
                                            size = 28.dp,
                                            useOpponentPalette = !isMe,
                                            photoBase64 = p.photoBase64,
                                            photoUrl = p.photoUrl,
                                        )
                                        Text(
                                            text = if (isMe) "${p.name} (${tr("شما", "You")})" else p.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (playerWon) Color.White else MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                    Text(
                                        text = tr("${formatNum(p.totalScore)} امتیاز", "${formatNum(p.totalScore)} pts"),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (playerWon) RoyalGoldTop else cardSurfaceAccent(PersianTeal),
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = tr(
                            "امتیاز کل شما: ${formatNum(animatedPlayerTotal)}  |  $summaryOpponent: ${formatNum(animatedBotTotal)}",
                            "Your Total: ${formatNum(animatedPlayerTotal)}  |  $summaryOpponent: ${formatNum(animatedBotTotal)}",
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (playerWon) RoyalGoldTop else MaterialTheme.colorScheme.onSurface,
                    )
                }

                matchSummary.progressionDelta?.let { delta ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    ) {
                        Text(
                            text = if (delta.winBonusPoints > 0) {
                                tr(
                                    "+${formatNum(delta.earnedCareerScore)} امتیاز کلی (شامل ${formatNum(delta.winBonusPoints)} پاداش برد)",
                                    "+${formatNum(delta.earnedCareerScore)} Career Pts (incl. ${formatNum(delta.winBonusPoints)} win bonus)",
                                )
                            } else {
                                tr(
                                    "+${formatNum(delta.earnedCareerScore)} امتیاز کلی ثبت شد",
                                    "+${formatNum(delta.earnedCareerScore)} Career Pts earned",
                                )
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = cardSurfaceAccent(PersianTeal),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }

                    if (delta.leveledUp) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ScoreTenGreenBg,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = ScoreTenGreen,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = tr(
                                        "ارتقاء سطح! سطح ${formatNum(delta.newLevel.level)}: ${delta.newLevel.localizedTitle(lang)}",
                                        "Level Up! Level ${formatNum(delta.newLevel.level)}: ${delta.newLevel.localizedTitle(lang)}",
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = ScoreTenGreen,
                                )
                            }
                        }
                    }

                    if (delta.newlyUnlockedBadges.isNotEmpty()) {
                        delta.newlyUnlockedBadges.forEach { badge ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SaffronGold.copy(alpha = 0.24f),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                ) {
                                    Icon(
                                        imageVector = badgeIcon(badge),
                                        contentDescription = null,
                                        tint = RoyalGoldTop,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = tr(
                                            "نشان افتخار جدید: ${badge.title(lang)} (+${formatNum(badge.coinReward)} سکه)",
                                            "New Badge: ${badge.title(lang)} (+${formatNum(badge.coinReward)} coins)",
                                        ),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (playerWon) Color.White else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }

                    if (delta.coinBreakdown.totalCoins > 0) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = RoyalNavy.copy(alpha = 0.88f),
                            border = BorderStroke(1.2.dp, RoyalGold.copy(alpha = 0.72f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("match_summary_coins_card"),
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MonetizationOn,
                                        contentDescription = tr("سکه دریافتی", "Coins Earned"),
                                        tint = RoyalGoldTop,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = tr(
                                            "+${formatNum(delta.coinBreakdown.totalCoins)} سکه طلا دریافت کردید!",
                                            "+${formatNum(delta.coinBreakdown.totalCoins)} Gold Coins Earned!",
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = RoyalGoldTop,
                                    )
                                }
                                val parts = buildList {
                                    if (delta.coinBreakdown.outcomeCoins > 0) {
                                        add(
                                            tr(
                                                "نتیجه: +${formatNum(delta.coinBreakdown.outcomeCoins)}",
                                                "Outcome: +${formatNum(delta.coinBreakdown.outcomeCoins)}",
                                            )
                                        )
                                    }
                                    if (delta.coinBreakdown.scoreCoins > 0) {
                                        add(
                                            tr(
                                                "امتیاز بازی: +${formatNum(delta.coinBreakdown.scoreCoins)}",
                                                "Points: +${formatNum(delta.coinBreakdown.scoreCoins)}",
                                            )
                                        )
                                    }
                                    if (delta.coinBreakdown.achievementCoins > 0) {
                                        add(
                                            tr(
                                                "اچیومنت و نشان‌ها: +${formatNum(delta.coinBreakdown.achievementCoins)}",
                                                "Achievements: +${formatNum(delta.coinBreakdown.achievementCoins)}",
                                            )
                                        )
                                    }
                                }
                                Text(
                                    text = parts.joinToString("  •  "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.9f),
                                )
                            }
                        }
                    }

                    if (delta.newlyUnlockedAchievements.isNotEmpty()) {
                        delta.newlyUnlockedAchievements.forEach { ach ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = EmeraldPlay.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, EmeraldPlay.copy(alpha = 0.5f)),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = RoyalGoldTop,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = tr(
                                            "اچیومنت جدید: ${ach.titleFa} (+${formatNum(ach.coinReward)} سکه)",
                                            "Achievement: ${ach.titleEn} (+${formatNum(ach.coinReward)} coins)",
                                        ),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (playerWon) Color.White else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        }
    }
}
