package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.model.ActiveRoundState
import com.example.model.Category
import com.example.model.GameMode
import com.example.model.PersianTextHelper
import com.example.ui.components.LetterTileBadge
import com.example.ui.components.bouncyPressScale
import com.example.ui.components.categoryIcon
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.formatClockText
import com.example.ui.localization.formatNum
import com.example.ui.localization.localizedOpponentName
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.theme.PersianTeal
import com.example.ui.theme.ScoreTenGreen
import com.example.ui.theme.ScoreZeroRed
import com.example.ui.theme.TerracottaRose

@Composable
fun GamePlayScreen(
    roundState: ActiveRoundState,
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
    val focusManager = LocalFocusManager.current
    val lang = currentAppLanguage()

    BackHandler {
        showExitConfirm = true
    }

    val filledCount = roundState.answers.count { it.value.isNotBlank() }
    val totalCount = Category.entries.size
    val isUrgentTime = roundState.totalDurationSeconds > 0 && roundState.remainingSeconds <= 15
    val displayOpponent = localizedOpponentName(roundState.opponentName, lang)

    val animatedProgress by animateFloatAsState(
        targetValue = filledCount.toFloat() / totalCount.toFloat(),
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "gameplay_progress",
    )
    val pulseTransition = rememberInfiniteTransition(label = "gameplay_pulse")
    val urgentScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isUrgentTime) 1.08f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 480, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "timer_urgent_scale",
    )
    val stopReadyScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (filledCount == totalCount) 1.028f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "stop_ready_scale",
    )
    val stopInteraction = remember { MutableInteractionSource() }
    val timerBgColor by animateColorAsState(
        targetValue = if (isUrgentTime) TerracottaRose else MaterialTheme.colorScheme.primaryContainer,
        animationSpec = tween(250),
        label = "timer_bg",
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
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
                            IconButton(
                                onClick = { showExitConfirm = true },
                                modifier = Modifier.testTag("game_exit_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = tr("خروج از بازی", "Exit game"),
                                )
                            }
                            LetterTileBadge(letter = roundState.targetLetter, size = 48.dp)
                            Column {
                                Text(
                                    text = if (roundState.gameMode == GameMode.LOCAL_NETWORK) {
                                        tr(
                                            "حرف «${roundState.targetLetter}» • با $displayOpponent",
                                            "Letter «${roundState.targetLetter}» • vs $displayOpponent",
                                        )
                                    } else {
                                        tr("حرف «${roundState.targetLetter}»", "Letter «${roundState.targetLetter}»")
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = tr(
                                        "دور ${formatNum(roundState.roundNumber)} از ${formatNum(roundState.totalRounds)} • ${formatNum(filledCount)} از ${formatNum(totalCount)} بخش",
                                        "Round ${formatNum(roundState.roundNumber)}/${formatNum(roundState.totalRounds)} • ${formatNum(filledCount)}/${formatNum(totalCount)} filled",
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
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

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = timerBgColor,
                                modifier = Modifier.graphicsLayer {
                                    scaleX = urgentScale
                                    scaleY = urgentScale
                                },
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = if (isUrgentTime) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = if (roundState.totalDurationSeconds > 0) {
                                            formatClockText(roundState.remainingSeconds, lang)
                                        } else {
                                            tr("نامحدود", "Unlimited")
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isUrgentTime) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        color = PersianTeal,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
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
                    Button(
                        onClick = onSubmitRound,
                        interactionSource = stopInteraction,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TerracottaRose,
                            contentColor = Color.White,
                        ),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = stopReadyScale
                                scaleY = stopReadyScale
                            }
                            .bouncyPressScale(stopInteraction, pressedScale = 0.94f)
                            .testTag("stop_round_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Flag,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = tr(
                                "استپ! تمام کردم (${formatNum(filledCount)}/${formatNum(totalCount)})",
                                "STOP! Done (${formatNum(filledCount)}/${formatNum(totalCount)})",
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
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
                itemsIndexed(
                    items = Category.entries,
                    key = { _, category -> category.id },
                ) { index, category ->
                    val currentAnswer = roundState.answers[category].orEmpty()
                    val isNonEmpty = currentAnswer.isNotBlank()
                    val startsCorrect = isNonEmpty && PersianTextHelper.startsWithTargetLetter(
                        currentAnswer,
                        roundState.targetLetter,
                    )

                    val borderColor by animateColorAsState(
                        targetValue = when {
                            isNonEmpty && startsCorrect -> ScoreTenGreen.copy(alpha = 0.55f)
                            isNonEmpty && !startsCorrect -> ScoreZeroRed.copy(alpha = 0.65f)
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                        },
                        animationSpec = tween(220),
                        label = "cat_border_${category.id}",
                    )

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, borderColor),
                        modifier = Modifier.fillMaxWidth(),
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
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(30.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = categoryIcon(category),
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${formatNum(index + 1)}. ${category.title(lang)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }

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
                                        Text(
                                            text = if (startsCorrect) {
                                                tr("شروع صحیح", "Valid start")
                                            } else {
                                                tr("با «${roundState.targetLetter}» بنویسید", "Start with «${roundState.targetLetter}»")
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (startsCorrect) ScoreTenGreen else ScoreZeroRed,
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = currentAnswer,
                                onValueChange = { onAnswerChange(category, it) },
                                placeholder = {
                                    Text(
                                        text = tr(
                                            "${category.titleFa} با حرف «${roundState.targetLetter}»...",
                                            "${category.title(lang)} starting with «${roundState.targetLetter}»...",
                                        ),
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
                        text = tr(
                            "پاسخ‌های شما ارسال شد. در حال دریافت پاسخ‌های $displayOpponent...",
                            "Your answers were sent. Waiting for $displayOpponent...",
                        ),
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
