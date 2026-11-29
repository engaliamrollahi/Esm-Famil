package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.Category
import com.example.model.GameMode
import com.example.model.MatchSummary
import com.example.model.RoundResult
import com.example.ui.components.LetterTileBadge
import com.example.ui.components.ScorePill
import com.example.ui.components.badgeIcon
import com.example.ui.components.bouncyPressScale
import com.example.ui.components.categoryIcon
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.formatNum
import com.example.ui.localization.localizedOpponentName
import com.example.ui.localization.localizedTitle
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.theme.PersianTeal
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
    onToggleValidity: (Category) -> Unit,
    onNextRound: () -> Unit,
    onPlayAgain: () -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler {
        onReturnHome()
    }

    val lang = currentAppLanguage()
    val isLastRound = roundResult.roundNumber >= totalRounds || matchSummary != null
    val displayOpponent = localizedOpponentName(roundResult.opponentName, lang)

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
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
                    ) {
                        LetterTileBadge(letter = roundResult.targetLetter, size = 48.dp)
                        Column {
                            Text(
                                text = tr(
                                    "نتایج دور ${formatNum(roundResult.roundNumber)} (حرف «${roundResult.targetLetter}»)",
                                    "Round ${formatNum(roundResult.roundNumber)} Results (Letter «${roundResult.targetLetter}»)",
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = if (roundResult.gameMode == GameMode.AI) {
                                    tr(
                                        "برای تغییر داوری کلمات، دکمه داور هر بخش را بزنید",
                                        "Tap the referee button on any category to override judgment",
                                    )
                                } else {
                                    tr(
                                        "امتیازها به صورت خودکار و یکسان بین دو دستگاه محاسبه شد",
                                        "Scores were calculated deterministically on both devices",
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
                        if (roundResult.gameMode == GameMode.LOCAL_NETWORK && !roundResult.isHost) {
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
                            val nextInteraction = remember { MutableInteractionSource() }
                            Button(
                                onClick = onNextRound,
                                interactionSource = nextInteraction,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PersianTeal,
                                    contentColor = Color.White,
                                ),
                                contentPadding = PaddingValues(vertical = 14.dp),
                                modifier = Modifier
                                    .widthIn(max = 720.dp)
                                    .fillMaxWidth()
                                    .bouncyPressScale(nextInteraction, pressedScale = 0.95f)
                                    .testTag("next_round_button"),
                            ) {
                                Text(
                                    text = tr(
                                        "شروع دور بعدی (${formatNum(roundResult.roundNumber + 1)} از ${formatNum(totalRounds)})",
                                        "Start Next Round (${formatNum(roundResult.roundNumber + 1)} of ${formatNum(totalRounds)})",
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Rounded.NavigateNext, contentDescription = null)
                            }
                        }
                    } else {
                        val homeInteraction = remember { MutableInteractionSource() }
                        val againInteraction = remember { MutableInteractionSource() }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .widthIn(max = 720.dp)
                                .fillMaxWidth(),
                        ) {
                            OutlinedButton(
                                onClick = onReturnHome,
                                interactionSource = homeInteraction,
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(vertical = 14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .bouncyPressScale(homeInteraction, pressedScale = 0.95f)
                                    .testTag("result_home_button"),
                            ) {
                                Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(tr("صفحه اصلی", "Home"), fontWeight = FontWeight.Bold)
                            }
                            if (roundResult.gameMode == GameMode.AI || roundResult.isHost) {
                                Button(
                                    onClick = onPlayAgain,
                                    interactionSource = againInteraction,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PersianTeal,
                                        contentColor = Color.White,
                                    ),
                                    contentPadding = PaddingValues(vertical = 14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .bouncyPressScale(againInteraction, pressedScale = 0.95f)
                                        .testTag("play_again_button"),
                                ) {
                                    Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(tr("بازی دوباره", "Play Again"), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        },
        modifier = modifier.fillMaxSize(),
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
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
                            lang = lang,
                        )
                    }
                }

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
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = tr("امتیاز شما در این دور", "Your Round Score"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = formatNum(animatedPlayerRoundScore),
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = PersianTeal,
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = tr("امتیاز $displayOpponent", "$displayOpponent Score"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = formatNum(animatedBotRoundScore),
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                            }
                        }
                    }
                }

                items(
                    items = roundResult.evaluations,
                    key = { it.category.id },
                ) { eval ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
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
                                ) {
                                    Icon(
                                        imageVector = categoryIcon(eval.category),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = eval.category.title(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                ScorePill(score = eval.playerScore)
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tr("پاسخ شما:", "Your Answer:"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = eval.playerAnswer.ifBlank { tr("— (خالی)", "— (Empty)") },
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tr(
                                            "پاسخ $displayOpponent (${formatNum(eval.botScore)} امتیاز):",
                                            "$displayOpponent (${formatNum(eval.botScore)} pts):",
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = eval.botAnswer.ifBlank { tr("— (خالی)", "— (Empty)") },
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val statusText = when {
                                    eval.playerAnswer.isBlank() -> tr("پاسخ داده نشده", "No answer")
                                    !eval.startsWithCorrectLetter -> tr(
                                        "با حرف «${roundResult.targetLetter}» شروع نشده",
                                        "Must start with «${roundResult.targetLetter}»",
                                    )
                                    !eval.isPlayerValid -> tr("رد شده توسط داور", "Rejected by referee")
                                    eval.isSharedAnswer -> tr("پاسخ مشترک با حریف", "Shared answer (5 pts)")
                                    eval.isKnownInWordBank -> tr("تاییدشده در بانک کلمات", "Verified in word bank")
                                    else -> tr("پذیرفته‌شده (کلمه آزاد)", "Accepted (custom word)")
                                }
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (eval.isPlayerValid) ScoreTenGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                )

                                if (roundResult.gameMode == GameMode.AI && eval.playerAnswer.isNotBlank() && eval.startsWithCorrectLetter) {
                                    TextButton(
                                        onClick = { onToggleValidity(eval.category) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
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
                    }
                }
                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun AnimatedMatchSummaryCard(
    matchSummary: MatchSummary,
    lang: com.example.model.AppLanguage,
) {
    val playerWon = matchSummary.playerTotalScore > matchSummary.botTotalScore
    val isTie = matchSummary.playerTotalScore == matchSummary.botTotalScore
    val summaryOpponent = localizedOpponentName(matchSummary.opponentName, lang)

    val animatedPlayerTotal by animateIntAsState(
        targetValue = matchSummary.playerTotalScore,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "match_player_total",
    )
    val animatedBotTotal by animateIntAsState(
        targetValue = matchSummary.botTotalScore,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "match_bot_total",
    )

    val badgePop = remember { Animatable(0.35f) }
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(playerWon, isTie) {
        badgePop.snapTo(0.35f)
        badgePop.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }
    LaunchedEffect(playerWon, isTie) {
        if (!playerWon && !isTie) {
            val deltas = listOf(-14f, 12f, -9f, 7f, -4f, 0f)
            deltas.forEach { target ->
                shakeOffset.animateTo(target, animationSpec = tween(durationMillis = 55))
            }
        } else {
            shakeOffset.snapTo(0f)
        }
    }

    val ambientTransition = rememberInfiniteTransition(label = "result_ambient")
    val particlePhase by ambientTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "particle_phase",
    )
    val iconFloat by ambientTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "icon_float",
    )

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                playerWon -> MaterialTheme.colorScheme.primaryContainer
                isTie -> MaterialTheme.colorScheme.secondaryContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
        ),
        border = BorderStroke(
            width = 1.5.dp,
            color = when {
                playerWon -> SaffronGold.copy(alpha = 0.7f)
                isTie -> PersianTeal.copy(alpha = 0.45f)
                else -> TerracottaRose.copy(alpha = 0.45f)
            },
        ),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { translationX = shakeOffset.value }
            .testTag("match_summary_card"),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Animated Celebration / Defeat Particle Canvas
            Canvas(modifier = Modifier.matchParentSize()) {
                if (playerWon) {
                    val colors = listOf(SaffronGold, PersianTeal, ScoreTenGreen, TerracottaRose)
                    for (i in 0 until 22) {
                        val seedX = ((i * 73 + 19) % 100) / 100f
                        val speed = 0.6f + ((i % 4) * 0.25f)
                        val progress = (particlePhase * speed + (i * 0.13f)) % 1f
                        val x = size.width * seedX + sin(progress * 6.28f + i) * 14f
                        val y = size.height * progress
                        val radius = 3.5f + (i % 3) * 2.2f
                        drawCircle(
                            color = colors[i % colors.size].copy(alpha = (1f - progress) * 0.65f),
                            radius = radius,
                            center = Offset(x, y),
                        )
                    }
                } else if (!isTie) {
                    for (i in 0 until 14) {
                        val seedX = ((i * 67 + 11) % 100) / 100f
                        val progress = (particlePhase * 0.75f + (i * 0.17f)) % 1f
                        val x = size.width * seedX + cos(progress * 3.14f + i) * 6f
                        val y = size.height * progress
                        drawCircle(
                            color = TerracottaRose.copy(alpha = (1f - progress) * 0.26f),
                            radius = 3.2f,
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
                        playerWon -> SaffronGold.copy(alpha = 0.22f)
                        isTie -> PersianTeal.copy(alpha = 0.16f)
                        else -> TerracottaRose.copy(alpha = 0.14f)
                    },
                    modifier = Modifier
                        .size(66.dp)
                        .graphicsLayer {
                            scaleX = badgePop.value
                            scaleY = badgePop.value
                            translationY = iconFloat
                        },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when {
                                playerWon -> Icons.Rounded.EmojiEvents
                                isTie -> Icons.Rounded.Handshake
                                else -> Icons.Rounded.TrendingDown
                            },
                            contentDescription = null,
                            tint = when {
                                playerWon -> SaffronGold
                                isTie -> PersianTeal
                                else -> TerracottaRose
                            },
                            modifier = Modifier.size(38.dp),
                        )
                    }
                }
                Text(
                    text = when {
                        playerWon -> tr("تبریک! شما برنده مسابقه شدید", "Congratulations! You Won the Match")
                        isTie -> tr("مسابقه با نتیجه مساوی به پایان رسید!", "Match Ended in a Draw!")
                        else -> tr("$summaryOpponent این دست را برد!", "$summaryOpponent Won This Match!")
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                if (!playerWon && !isTie) {
                    Text(
                        text = tr("دفعه بعد با سرعت بیشتر جبران کنید!", "Stay sharp — bounce back stronger next round!"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
                Text(
                    text = tr(
                        "امتیاز کل شما: ${formatNum(animatedPlayerTotal)}  |  $summaryOpponent: ${formatNum(animatedBotTotal)}",
                        "Your Total: ${formatNum(animatedPlayerTotal)}  |  $summaryOpponent: ${formatNum(animatedBotTotal)}",
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )

                matchSummary.progressionDelta?.let { delta ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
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
                            color = PersianTeal,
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
                                color = SaffronGold.copy(alpha = 0.2f),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                ) {
                                    Icon(
                                        imageVector = badgeIcon(badge),
                                        contentDescription = null,
                                        tint = SaffronGold,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = tr(
                                            "نشان افتخار جدید: ${badge.title(lang)}",
                                            "New Badge Unlocked: ${badge.title(lang)}",
                                        ),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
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
