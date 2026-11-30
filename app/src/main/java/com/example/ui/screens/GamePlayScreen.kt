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
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.data.RoundEvaluator
import com.example.data.VariantTextHelper
import com.example.model.ActiveRoundState
import com.example.model.Category
import com.example.model.GameMode
import com.example.model.GameVariant
import com.example.model.PlayerAvatar
import com.example.ui.components.AmirzaLetterRouletteBanner
import com.example.ui.components.CircularCountdownRing
import com.example.ui.components.Game3DButton
import com.example.ui.components.PersianTileBackdrop
import com.example.ui.components.QuizDuelArenaBanner
import com.example.ui.components.categoryIcon
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.formatNum
import com.example.ui.localization.localizedOpponentName
import com.example.ui.localization.localizedPlayerName
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.theme.AmirzaWoodInk
import com.example.ui.theme.AmirzaWoodTop
import com.example.ui.theme.EmeraldPlay
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RubyAction
import com.example.ui.theme.RubyActionLip
import com.example.ui.theme.ScoreTenGreen
import com.example.ui.theme.ScoreZeroRed
import com.example.ui.theme.TerracottaRose
import kotlinx.coroutines.delay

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
    modifier: Modifier = Modifier,
) {
    var showExitConfirm by remember { mutableStateOf(false) }
    val revealedHints = remember(roundState.roundNumber, roundState.targetLetter) {
        mutableStateMapOf<Category, String>()
    }
    val focusManager = LocalFocusManager.current
    val lang = currentAppLanguage()

    BackHandler {
        showExitConfirm = true
    }

    val filledCount = roundState.answers.count { it.value.isNotBlank() }
    val totalCount = Category.entries.size
    val displayPlayer = localizedPlayerName(playerName, lang)
    val displayOpponent = localizedOpponentName(roundState.opponentName, lang)

    val animatedProgress by animateFloatAsState(
        targetValue = filledCount.toFloat() / totalCount.toFloat(),
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "gameplay_progress",
    )
    val stopReadyScaleState = if (filledCount == totalCount) {
        val pulseTransition = rememberInfiniteTransition(label = "gameplay_pulse")
        pulseTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.025f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "stop_ready_scale",
        )
    } else {
        null
    }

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
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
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

                    val peerParticipant = roundState.participants.firstOrNull { it.id != roundState.localPlayerId }
                    val playerCount = roundState.participants.size.coerceAtLeast(2)
                    // Quiz-of-Kings VS Duel Header with Amirza Letter Tile
                    QuizDuelArenaBanner(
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
                        text = tr(
                            "استپ! تمام کردم (${formatNum(filledCount)}/${formatNum(totalCount)})",
                            "STOP! Done (${formatNum(filledCount)}/${formatNum(totalCount)})",
                        ),
                        onClick = onSubmitRound,
                        icon = Icons.Rounded.Flag,
                        topColor = TerracottaRose,
                        bottomColor = RubyAction,
                        lipColor = RubyActionLip,
                        lipHeight = 5.dp,
                        cornerRadius = 18.dp,
                        shimmer = filledCount == totalCount,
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
        modifier = modifier.fillMaxSize(),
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
                    item(key = "amirza_roulette_${roundState.roundNumber}_${roundState.targetLetter}_${roundState.gameVariant.id}") {
                        AmirzaLetterRouletteBanner(
                            roundNumber = roundState.roundNumber,
                            targetLetter = roundState.targetLetter,
                            secondaryTargetLetter = roundState.secondaryTargetLetter,
                            gameVariant = roundState.gameVariant,
                        )
                    }

                    itemsIndexed(
                        items = Category.entries,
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

                        // Staggered spring card entrance on round start
                        val entranceAlpha = remember(roundState.roundNumber) { Animatable(0f) }
                        val entranceOffset = remember(roundState.roundNumber) { Animatable(18f) }
                        LaunchedEffect(roundState.roundNumber, index) {
                            delay((index.coerceAtMost(7) * 26L))
                            entranceAlpha.animateTo(1f, tween(220))
                        }
                        LaunchedEffect(roundState.roundNumber, index) {
                            delay((index.coerceAtMost(7) * 26L))
                            entranceOffset.animateTo(
                                0f,
                                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
                            )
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

                        val hintWord = revealedHints[category]
                        val availableHints = remember(
                            roundState.targetLetter,
                            roundState.secondaryTargetLetter,
                            roundState.gameVariant,
                            category,
                        ) {
                            RoundEvaluator.getHintsForCategory(
                                targetLetter = roundState.targetLetter,
                                secondaryTargetLetter = roundState.secondaryTargetLetter,
                                category = category,
                                gameVariant = roundState.gameVariant,
                            )
                        }
                        val hasHintsAvailable = availableHints.isNotEmpty()

                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(if (isNonEmpty) 1.5.dp else 1.dp, borderColor),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    alpha = entranceAlpha.value
                                    translationY = entranceOffset.value
                                },
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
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
                                                    tint = if (startsCorrect) ScoreTenGreen else ScoreZeroRed,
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
                                                    color = if (startsCorrect) ScoreTenGreen else ScoreZeroRed,
                                                )
                                            }
                                        }

                                        // Amirza Lightbulb Hint Booster Pill
                                        if (hasHintsAvailable) {
                                            Surface(
                                                onClick = {
                                                    if (revealedHints[category] == null && availableHints.isNotEmpty()) {
                                                        revealedHints[category] = availableHints.random()
                                                    }
                                                },
                                                shape = RoundedCornerShape(999.dp),
                                                color = if (hintWord != null) AmirzaWoodTop else RoyalGold.copy(alpha = 0.2f),
                                                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.65f)),
                                                modifier = Modifier.testTag("hint_btn_${category.id}"),
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Lightbulb,
                                                        contentDescription = tr("راهنمای آمیرزا", "Amirza hint"),
                                                        tint = AmirzaWoodInk,
                                                        modifier = Modifier.size(14.dp),
                                                    )
                                                    Text(
                                                        text = tr("نکته", "Hint"),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = AmirzaWoodInk,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                AnimatedVisibility(
                                    visible = hintWord != null,
                                    enter = fadeIn(tween(180)) + expandVertically(),
                                ) {
                                    if (hintWord != null) {
                                        val clueText = when (roundState.gameVariant) {
                                            GameVariant.REVERSE -> {
                                                val revHint = hintWord.reversed()
                                                tr(
                                                    "راهنمای وارانه: بنویسید «$revHint» (برعکس: $hintWord)",
                                                    "Reverse Clue: write «$revHint» (for $hintWord)",
                                                )
                                            }
                                            GameVariant.FINGLISH -> {
                                                val fing = VariantTextHelper.persianToFinglish(hintWord)
                                                tr(
                                                    "راهنمای فینگلیش: «$fing» ← فارسی: $hintWord",
                                                    "Finglish Clue: «$fing» → $hintWord",
                                                )
                                            }
                                            GameVariant.ENGLISH -> {
                                                val enL = VariantTextHelper.persianToEnglishLetter(roundState.targetLetter)
                                                tr(
                                                    "راهنمای انگلیسی («$enL»): شروع با «${hintWord.take(2)}...» • مثال: $hintWord",
                                                    "English Clue («$enL»): starts with «${hintWord.take(2)}...» • e.g. $hintWord",
                                                )
                                            }
                                            else -> {
                                                val firstTwo = hintWord.take(2)
                                                tr(
                                                    "لامپ راهنما: شروع با «$firstTwo...» (${formatNum(hintWord.length)} حرف) • مثال: $hintWord",
                                                    "Amirza Clue: starts with «$firstTwo...» (${formatNum(hintWord.length)} chars) • e.g. $hintWord",
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = AmirzaWoodTop.copy(alpha = 0.35f),
                                            border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.5f)),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Text(
                                                text = clueText,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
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
                                        imeAction = if (index == Category.entries.lastIndex) ImeAction.Done else ImeAction.Next,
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

    if (waitingForOpponentAnswers) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(tr("همگام‌سازی پاسخ‌ها", "Syncing Answers")) },
            text = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
                    Text(
                        text = if (roundState.participants.size > 2) {
                            tr(
                                "پاسخ‌های شما ارسال شد. در حال دریافت پاسخ‌های سایر بازیکنان (${formatNum(roundState.participants.size)} نفر)...",
                                "Your answers were sent. Waiting for the other players (${formatNum(roundState.participants.size)} total)...",
                            )
                        } else {
                            tr(
                                "پاسخ‌های شما ارسال شد. در حال دریافت پاسخ‌های $displayOpponent...",
                                "Your answers were sent. Waiting for $displayOpponent...",
                            )
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onExitGame) {
                    Text(tr("لغو و خروج", "Cancel & Exit"), color = MaterialTheme.colorScheme.error)
                }
            },
        )
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text(tr("خروج از بازی", "Leave Match")) },
            text = {
                Text(
                    tr(
                        "آیا می‌خواهید از این دور خارج شوید؟ پیشرفت فعلی ذخیره نخواهد شد.",
                        "Are you sure you want to leave this round? Current progress won't be saved.",
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitConfirm = false
                        onExitGame()
                    }
                ) {
                    Text(tr("خروج به خانه", "Back to Home"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) {
                    Text(tr("ادامه بازی", "Keep Playing"))
                }
            },
        )
    }
}
