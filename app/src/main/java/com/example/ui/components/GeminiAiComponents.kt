package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.GeminiCategoryVerdict
import com.example.ai.GeminiJudgeUiState
import com.example.ai.GeminiWordFinderUiState
import com.example.model.Category
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.formatNum
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.theme.EmeraldPlay
import com.example.ui.theme.LapisBlue
import com.example.ui.theme.PersianTeal
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldLip
import com.example.ui.theme.RoyalGoldTop
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.ScoreTenGreen
import com.example.ui.theme.ScoreTenGreenBg
import com.example.ui.theme.ScoreZeroRed

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GeminiWordFinderCard(
    selectedLetter: String,
    scriptLabel: String,
    selectedCategory: Category?,
    state: GeminiWordFinderUiState,
    onSuggestWords: () -> Unit,
    onStreamTips: () -> Unit,
    onCopyWord: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = currentAppLanguage()
    val categoryDesc = selectedCategory?.title(lang) ?: tr("دسته‌های کلیدی", "Key Categories")

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.3.dp, RoyalGold.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("gemini_word_finder_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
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
                        color = RoyalNavy,
                        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.7f)),
                        modifier = Modifier.size(34.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = tr("هوش مصنوعی Gemini", "Gemini AI"),
                            tint = RoyalGoldTop,
                            modifier = Modifier.padding(6.dp),
                        )
                    }
                    Column {
                        Text(
                            text = tr("دستیار کلمه‌ساز Gemini", "Gemini Word Finder"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = tr(
                                "حرف «$selectedLetter» • $scriptLabel • $categoryDesc",
                                "Letter «$selectedLetter» • $scriptLabel • $categoryDesc",
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (state !is GeminiWordFinderUiState.Idle) {
                    IconButton(
                        onClick = onClear,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("gemini_word_finder_clear"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = tr("بستن پیشنهادها", "Clear Gemini results"),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onSuggestWords,
                    enabled = state !is GeminiWordFinderUiState.Loading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PersianTeal),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .minimumInteractiveComponentSize()
                        .testTag("gemini_suggest_words_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tr("کلمات ۱۰ امتیازی", "10-pt Words"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }

                OutlinedButton(
                    onClick = onStreamTips,
                    enabled = state !is GeminiWordFinderUiState.Loading,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, LapisBlue.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("gemini_stream_tips_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TipsAndUpdates,
                        contentDescription = null,
                        tint = LapisBlue,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tr("ترفند حرف", "Letter Tips"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = LapisBlue,
                    )
                }
            }

            AnimatedVisibility(
                visible = state !is GeminiWordFinderUiState.Idle,
                enter = fadeIn() + expandVertically(),
            ) {
                when (state) {
                    is GeminiWordFinderUiState.Idle -> Unit
                    is GeminiWordFinderUiState.Loading -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .testTag("gemini_word_finder_loading"),
                        ) {
                            CircularProgressIndicator(
                                strokeWidth = 2.5.dp,
                                color = PersianTeal,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = tr(
                                    "در حال پرس‌وجو از Gemini برای حرف «$selectedLetter»...",
                                    "Asking Gemini for «$selectedLetter» ideas...",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    is GeminiWordFinderUiState.Streaming -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.34f),
                            border = BorderStroke(1.dp, PersianTeal.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("gemini_streaming_text"),
                        ) {
                            Text(
                                text = state.text,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }

                    is GeminiWordFinderUiState.Success -> {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.testTag("gemini_word_finder_success"),
                        ) {
                            if (state.strategyTip.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = RoyalGold.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = state.strategyTip,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(10.dp),
                                    )
                                }
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                state.suggestions.forEach { item ->
                                    Surface(
                                        onClick = { onCopyWord(item.word) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = EmeraldPlay.copy(alpha = 0.1f),
                                        border = BorderStroke(1.dp, EmeraldPlay.copy(alpha = 0.38f)),
                                        modifier = Modifier.minimumInteractiveComponentSize(),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        ) {
                                            Column {
                                                Text(
                                                    text = "${item.word} (${item.categoryTitle})",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                                if (item.note.isNotBlank()) {
                                                    Text(
                                                        text = item.note,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                }
                                            }
                                            Icon(
                                                imageVector = Icons.Rounded.ContentCopy,
                                                contentDescription = tr("کپی کلمه", "Copy word"),
                                                tint = EmeraldPlay,
                                                modifier = Modifier.size(14.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    is GeminiWordFinderUiState.Error -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ScoreZeroRed.copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, ScoreZeroRed.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("gemini_word_finder_error"),
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(10.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = ScoreZeroRed,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = state.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ScoreZeroRed,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                OutlinedButton(
                                    onClick = onSuggestWords,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, ScoreZeroRed.copy(alpha = 0.55f)),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .minimumInteractiveComponentSize()
                                        .testTag("gemini_word_finder_retry"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        tint = ScoreZeroRed,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = tr("تلاش مجدد", "Retry"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ScoreZeroRed,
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

@Composable
fun GeminiRoundJudgeCard(
    judgeState: GeminiJudgeUiState,
    roundNumber: Int,
    hasAnswersToJudge: Boolean,
    canApplyVerdicts: Boolean,
    onRequestJudge: () -> Unit,
    onApplyVerdicts: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = currentAppLanguage()
    val scopedState = if (judgeState is GeminiJudgeUiState.Success && judgeState.roundNumber != roundNumber) {
        GeminiJudgeUiState.Idle
    } else {
        judgeState
    }

    Game3DSurfaceCard(
        borderColor = RoyalGold.copy(alpha = 0.65f),
        lipColor = RoyalGoldLip.copy(alpha = 0.28f),
        modifier = modifier.testTag("gemini_judge_card"),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                        color = RoyalNavy,
                        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.7f)),
                        modifier = Modifier.size(34.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Psychology,
                            contentDescription = tr("داور هوشمند Gemini", "Gemini Smart Judge"),
                            tint = RoyalGoldTop,
                            modifier = Modifier.padding(6.dp),
                        )
                    }
                    Column {
                        Text(
                            text = tr("داور هوشمند Gemini", "Gemini AI Referee"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = tr(
                                "بررسی اعتبار کلمات خاص یا غیرمتعارف دور با هوش مصنوعی",
                                "Verify uncommon or disputed answers with Gemini AI",
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            when (scopedState) {
                is GeminiJudgeUiState.Idle -> {
                    Button(
                        onClick = onRequestJudge,
                        enabled = hasAnswersToJudge,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PersianTeal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("gemini_judge_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tr("داوری هوشمند پاسخ‌های من با Gemini", "Judge My Answers with Gemini"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                is GeminiJudgeUiState.Loading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .testTag("gemini_judge_loading"),
                    ) {
                        CircularProgressIndicator(
                            strokeWidth = 2.5.dp,
                            color = PersianTeal,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = tr("Gemini در حال بررسی تمام پاسخ‌های این دور است...", "Gemini is evaluating your round answers..."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                is GeminiJudgeUiState.Success -> {
                    val acceptedByAi = scopedState.verdictsByCategoryId.values.count { it.isValid }
                    val totalReviewed = scopedState.verdictsByCategoryId.size
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ScoreTenGreenBg.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, ScoreTenGreen.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gemini_judge_success"),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = tr(
                                    "نتیجه داوری Gemini: ${formatNum(acceptedByAi)} از ${formatNum(totalReviewed)} پاسخ تایید شد",
                                    "Gemini Ruling: ${formatNum(acceptedByAi)} of ${formatNum(totalReviewed)} accepted",
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = ScoreTenGreen,
                            )
                            if (scopedState.summary.isNotBlank()) {
                                Text(
                                    text = scopedState.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (canApplyVerdicts) {
                            Button(
                                onClick = onApplyVerdicts,
                                enabled = !scopedState.verdictsApplied,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPlay),
                                modifier = Modifier
                                    .weight(1.25f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("gemini_apply_verdicts_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Gavel,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (scopedState.verdictsApplied) {
                                        tr("رای Gemini اعمال شد ✓", "Gemini Applied ✓")
                                    } else {
                                        tr("اعمال رای‌های Gemini", "Apply Gemini Verdicts")
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = onRequestJudge,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(0.8f)
                                .minimumInteractiveComponentSize()
                                .testTag("gemini_rejudge_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = tr("بازنگری", "Re-judge"),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }

                is GeminiJudgeUiState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ScoreZeroRed.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, ScoreZeroRed.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gemini_judge_error"),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = ScoreZeroRed,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = scopedState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ScoreZeroRed,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            OutlinedButton(
                                onClick = onRequestJudge,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Text(tr("تلاش مجدد", "Retry"))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GeminiVerdictCategoryBadge(
    verdict: GeminiCategoryVerdict,
    modifier: Modifier = Modifier,
) {
    val bgColor = if (verdict.isValid) ScoreTenGreenBg.copy(alpha = 0.6f) else ScoreZeroRed.copy(alpha = 0.1f)
    val accent = if (verdict.isValid) ScoreTenGreen else ScoreZeroRed
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
        ) {
            Icon(
                imageVector = if (verdict.isValid) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = buildString {
                    append(if (verdict.isValid) tr("نظر Gemini: قبول", "Gemini: Valid") else tr("نظر Gemini: رد", "Gemini: Invalid"))
                    if (verdict.reason.isNotBlank()) {
                        append(" — ")
                        append(verdict.reason)
                    }
                },
                style = MaterialTheme.typography.labelSmall,
                color = Color.Unspecified,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
