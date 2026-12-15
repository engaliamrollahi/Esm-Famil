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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.AiTtsController
import com.example.ai.GeminiCategoryVerdict
import com.example.ai.GeminiJudgeUiState
import com.example.ai.GeminiTextAssistUiState
import com.example.ai.GeminiWordFinderUiState
import com.example.ai.rememberAiTtsController
import com.example.model.Category
import com.example.ui.localization.currentAiBrand
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.formatNum
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.theme.EmeraldPlay
import com.example.ui.theme.LapisBlue
import com.example.ui.theme.LocalAiAutoReadAloud
import com.example.ui.theme.LocalAiSpeechTone
import com.example.ui.theme.LocalAiTtsGender
import com.example.ui.theme.LocalAiTtsLanguage
import com.example.ui.theme.LocalAiTtsPauseBetweenLines
import com.example.ui.theme.LocalAiTtsSpeed
import com.example.ui.theme.PersianTeal
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldLip
import com.example.ui.theme.RoyalGoldTop
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.ScoreTenGreen
import com.example.ui.theme.ScoreTenGreenBg
import com.example.ui.theme.ScoreZeroRed

@Composable
fun AutoReadAloudEffect(
    utteranceId: String,
    completedText: String?,
    ttsController: AiTtsController,
) {
    val autoRead = LocalAiAutoReadAloud.current
    val lang = currentAppLanguage()
    val ttsLanguage = LocalAiTtsLanguage.current
    val ttsGender = LocalAiTtsGender.current
    val ttsSpeed = LocalAiTtsSpeed.current
    val pauseBetweenLines = LocalAiTtsPauseBetweenLines.current
    val speechTone = LocalAiSpeechTone.current
    var lastSpokenText by rememberSaveable(utteranceId) { mutableStateOf("") }
    LaunchedEffect(
        autoRead,
        ttsController.isReady,
        utteranceId,
        completedText,
        ttsLanguage,
        ttsGender,
        ttsSpeed,
        pauseBetweenLines,
        speechTone,
    ) {
        val candidate = completedText?.trim().orEmpty()
        if (autoRead && ttsController.isReady && candidate.isNotEmpty() && candidate != lastSpokenText) {
            lastSpokenText = candidate
            ttsController.speak(
                utteranceId = utteranceId,
                rawText = candidate,
                appLanguage = lang,
                ttsLanguage = ttsLanguage,
                ttsGender = ttsGender,
                speechTone = speechTone,
                speed = ttsSpeed,
                pauseBetweenLines = pauseBetweenLines,
            )
        }
    }
}

@Composable
fun AiReadAloudButton(
    utteranceId: String,
    textToRead: String,
    ttsController: AiTtsController,
    modifier: Modifier = Modifier,
) {
    val lang = currentAppLanguage()
    val ttsLanguage = LocalAiTtsLanguage.current
    val ttsGender = LocalAiTtsGender.current
    val ttsSpeed = LocalAiTtsSpeed.current
    val pauseBetweenLines = LocalAiTtsPauseBetweenLines.current
    val speechTone = LocalAiSpeechTone.current
    val speaking = ttsController.isSpeakingId(utteranceId)
    val synthesizing = ttsController.isSynthesizingId(utteranceId)
    val active = speaking || synthesizing
    val cleanable = textToRead.isNotBlank()
    if (!cleanable) return

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedButton(
            onClick = {
                ttsController.toggleSpeak(
                    utteranceId = utteranceId,
                    rawText = textToRead,
                    appLanguage = lang,
                    ttsLanguage = ttsLanguage,
                    ttsGender = ttsGender,
                    speechTone = speechTone,
                    speed = ttsSpeed,
                    pauseBetweenLines = pauseBetweenLines,
                )
            },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(
                1.dp,
                if (active) ScoreZeroRed.copy(alpha = 0.65f) else PersianTeal.copy(alpha = 0.55f),
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = modifier
                .minimumInteractiveComponentSize()
                .testTag("ai_tts_button_$utteranceId"),
        ) {
            if (synthesizing) {
                CircularProgressIndicator(
                    strokeWidth = 2.dp,
                    color = PersianTeal,
                    modifier = Modifier.size(15.dp),
                )
            } else {
                Icon(
                    imageVector = if (speaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = if (speaking) {
                        tr("توقف خواندن متن", "Stop reading aloud")
                    } else {
                        tr("خواندن متن هوش مصنوعی", "Read AI response aloud")
                    },
                    tint = if (speaking) ScoreZeroRed else PersianTeal,
                    modifier = Modifier.size(17.dp),
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = when {
                    synthesizing -> tr("در حال ساخت صدا...", "Preparing voice...")
                    speaking -> tr("توقف صدا", "Stop Voice")
                    else -> tr("خواندن متن", "Read Aloud")
                },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (speaking) ScoreZeroRed else PersianTeal,
            )
        }
        val statusMsg = ttsController.statusMessage
        if (!statusMsg.isNullOrBlank()) {
            Text(
                text = statusMsg,
                style = MaterialTheme.typography.labelSmall,
                color = ScoreZeroRed,
            )
        }
    }
}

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
    ttsController: AiTtsController? = null,
    modifier: Modifier = Modifier,
) {
    val lang = currentAppLanguage()
    val aiBrand = currentAiBrand()
    val effectiveTts = ttsController ?: rememberAiTtsController()
    val categoryDesc = selectedCategory?.title(lang) ?: tr("دسته‌های کلیدی", "Key Categories")

    Game3DSurfaceCard(
        cornerRadius = 18.dp,
        contentPadding = 14.dp,
        infoTitle = tr("دستیار کلمه‌ساز هوشمند ($aiBrand)", "$aiBrand Word Finder AI Guide"),
        infoBody = tr(
            "دستیار کلمه‌ساز با توجه به حرف انتخابی («$selectedLetter»)، خط نوشته ($scriptLabel) و دسته‌بندی فعال، کلمات ناب ۱۰ امتیازی و ترفندهای طلایی همان حرف را به شما پیشنهاد می‌دهد.",
            "Generates 10-point word suggestions and coaching tips for the active letter «$selectedLetter», script mode ($scriptLabel), and selected category.",
        ),
        infoHighlights = listOf(
            tr("روی هر کلمه پیشنهادی بزنید تا کپی شود و مستقیماً در بازی یا تمرین استفاده کنید.", "Tap any suggested word chip to copy it immediately."),
            tr("با دکمه «خواندن متن» پاسخ هوش مصنوعی با صدای بلند پخش می‌شود.", "Use Read Aloud to listen to the AI tips hands-free."),
        ),
        infoTestTag = "gemini_word_finder_info_btn",
        modifier = modifier
            .fillMaxWidth()
            .testTag("gemini_word_finder_card"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 24.dp),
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
                            contentDescription = tr("هوش مصنوعی $aiBrand", "$aiBrand AI"),
                            tint = RoyalGoldTop,
                            modifier = Modifier.padding(6.dp),
                        )
                    }
                    Column {
                        Text(
                            text = tr("دستیار کلمه‌ساز $aiBrand", "$aiBrand Word Finder"),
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
                            contentDescription = tr("بستن پیشنهادها", "Clear AI results"),
                        )
                    }
                }
            }

            val tipsAccent = cardSurfaceAccent(LapisBlue)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onSuggestWords,
                    enabled = state !is GeminiWordFinderUiState.Loading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PersianTeal,
                        contentColor = Color.White,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .minimumInteractiveComponentSize()
                        .testTag("gemini_suggest_words_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tr("کلمات ۱۰ امتیازی", "10-pt Words"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }

                OutlinedButton(
                    onClick = onStreamTips,
                    enabled = state !is GeminiWordFinderUiState.Loading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = cardInnerSurfaceColor(LapisBlue, 0.14f),
                        contentColor = tipsAccent,
                    ),
                    border = BorderStroke(1.dp, tipsAccent.copy(alpha = 0.65f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("gemini_stream_tips_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TipsAndUpdates,
                        contentDescription = null,
                        tint = tipsAccent,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tr("ترفند حرف", "Letter Tips"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = tipsAccent,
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
                                    "در حال پرس‌وجو از $aiBrand برای حرف «$selectedLetter»...",
                                    "Asking $aiBrand for «$selectedLetter» ideas...",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    is GeminiWordFinderUiState.Streaming -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                            AiReadAloudButton(
                                utteranceId = "word_finder_tips",
                                textToRead = state.text,
                                ttsController = effectiveTts,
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
                                                tint = cardSurfaceAccent(EmeraldPlay),
                                                modifier = Modifier.size(14.dp),
                                            )
                                        }
                                    }
                                }
                            }
                            val speechSummary = buildString {
                                if (state.strategyTip.isNotBlank()) {
                                    append(state.strategyTip)
                                    append(". ")
                                }
                                state.suggestions.forEach { s ->
                                    append("${s.categoryTitle}: ${s.word}. ")
                                }
                            }
                            AiReadAloudButton(
                                utteranceId = "word_finder_suggestions",
                                textToRead = speechSummary,
                                ttsController = effectiveTts,
                            )
                            AutoReadAloudEffect(
                                utteranceId = "word_finder_suggestions",
                                completedText = speechSummary,
                                ttsController = effectiveTts,
                            )
                        }
                    }

                    is GeminiWordFinderUiState.Error -> {
                        val safeErrorTint = cardSurfaceAccent(ScoreZeroRed)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ScoreZeroRed.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, safeErrorTint.copy(alpha = 0.55f)),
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
                                        tint = safeErrorTint,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = state.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = safeErrorTint,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                OutlinedButton(
                                    onClick = onSuggestWords,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, safeErrorTint.copy(alpha = 0.65f)),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .minimumInteractiveComponentSize()
                                        .testTag("gemini_word_finder_retry"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        tint = safeErrorTint,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = tr("تلاش مجدد", "Retry"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = safeErrorTint,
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
    ttsController: AiTtsController? = null,
    modifier: Modifier = Modifier,
) {
    val lang = currentAppLanguage()
    val aiBrand = currentAiBrand()
    val effectiveTts = ttsController ?: rememberAiTtsController()
    val scopedState = if (judgeState is GeminiJudgeUiState.Success && judgeState.roundNumber != roundNumber) {
        GeminiJudgeUiState.Idle
    } else {
        judgeState
    }

    Game3DSurfaceCard(
        borderColor = RoyalGold.copy(alpha = 0.65f),
        lipColor = RoyalGoldLip.copy(alpha = 0.28f),
        infoTitle = tr("داور هوشمند پایان دور ($aiBrand)", "$aiBrand Smart AI Referee Guide"),
        infoBody = tr(
            "اگر کلمه‌ای نوشته‌اید که در بانک محلی ثبت نشده (مثل کلمات تازه، ترکیبی یا خاص)، از داور هوش مصنوعی بخواهید تمام پاسخ‌های این دور را بررسی و رای نهایی را صادر کند.",
            "When you write creative, compound, or rare words not found in the offline dictionary, ask the AI Referee to inspect every answer and recommend verified verdicts.",
        ),
        infoHighlights = listOf(
            tr("پس از دریافت تحلیل، اگر داور مسابقه هستید با «اعمال رای‌های هوش مصنوعی» امتیازها فوراً به‌روزرسانی می‌شوند.", "If you are the match Referee, tap Apply Verdicts to update scores immediately."),
        ),
        infoTestTag = "gemini_judge_info_btn",
        modifier = modifier.testTag("gemini_judge_card"),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 24.dp),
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
                            contentDescription = tr("داور هوشمند $aiBrand", "$aiBrand Smart Judge"),
                            tint = RoyalGoldTop,
                            modifier = Modifier.padding(6.dp),
                        )
                    }
                    Column {
                        Text(
                            text = tr("داور هوشمند $aiBrand", "$aiBrand AI Referee"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = tr(
                                "بررسی اعتبار کلمات خاص یا غیرمتعارف دور با هوش مصنوعی",
                                "Verify uncommon or disputed answers with $aiBrand AI",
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
                            text = tr("داوری هوشمند پاسخ‌های من با $aiBrand", "Judge My Answers with $aiBrand"),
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
                            text = tr("$aiBrand در حال بررسی تمام پاسخ‌های این دور است...", "$aiBrand is evaluating your round answers..."),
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
                                    "نتیجه داوری $aiBrand: ${formatNum(acceptedByAi)} از ${formatNum(totalReviewed)} پاسخ تایید شد",
                                    "$aiBrand Ruling: ${formatNum(acceptedByAi)} of ${formatNum(totalReviewed)} accepted",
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
                            val judgeSpeech = buildString {
                                if (scopedState.summary.isNotBlank()) {
                                    append(scopedState.summary)
                                    append(". ")
                                }
                                scopedState.verdictsByCategoryId.values.forEach { v ->
                                    if (v.reason.isNotBlank()) {
                                        append(v.reason)
                                        append(". ")
                                    }
                                }
                            }
                            AiReadAloudButton(
                                utteranceId = "round_judge_$roundNumber",
                                textToRead = judgeSpeech,
                                ttsController = effectiveTts,
                            )
                            AutoReadAloudEffect(
                                utteranceId = "round_judge_$roundNumber",
                                completedText = judgeSpeech,
                                ttsController = effectiveTts,
                            )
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
                                        tr("رای $aiBrand اعمال شد ✓", "$aiBrand Applied ✓")
                                    } else {
                                        tr("اعمال رای‌های $aiBrand", "Apply $aiBrand Verdicts")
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
    val aiBrand = currentAiBrand()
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
                    append(if (verdict.isValid) tr("نظر $aiBrand: قبول", "$aiBrand: Valid") else tr("نظر $aiBrand: رد", "$aiBrand: Invalid"))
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GeminiTextAssistCard(
    title: String,
    subtitle: String,
    primaryButtonLabel: String,
    state: GeminiTextAssistUiState,
    utteranceId: String,
    testTagPrefix: String,
    onRun: (String) -> Unit,
    onClear: () -> Unit,
    quickPrompts: List<String> = emptyList(),
    showQuestionInput: Boolean = false,
    inputPlaceholder: String = "",
    ttsController: AiTtsController? = null,
    infoTitle: String? = null,
    infoBody: String? = null,
    infoHighlights: List<String> = emptyList(),
    modifier: Modifier = Modifier,
) {
    val aiBrand = currentAiBrand()
    val effectiveTts = ttsController ?: rememberAiTtsController()
    var questionText by rememberSaveable(utteranceId) { mutableStateOf("") }
    var lastSubmittedQuery by rememberSaveable(utteranceId) { mutableStateOf("") }
    val isBusy = state is GeminiTextAssistUiState.Loading || state is GeminiTextAssistUiState.Streaming
    val resolvedInfoTitle = infoTitle ?: title
    val resolvedInfoBody = infoBody ?: tr(
        "این بخش با استفاده از هوش مصنوعی منتخب شما ($aiBrand)، به‌صورت زنده به پرسش‌ها و داده‌های همین صفحه پاسخ می‌دهد. می‌توانید از چیپ‌های آماده استفاده کنید یا سوال دلخواه خود را بنویسید.",
        "This AI assistant ($aiBrand) analyzes your current screen context and answers custom questions or quick prompts live, with built-in Voice Read-Aloud.",
    )

    Game3DSurfaceCard(
        cornerRadius = 18.dp,
        borderColor = RoyalGold.copy(alpha = 0.72f),
        contentPadding = 14.dp,
        infoTitle = resolvedInfoTitle,
        infoBody = resolvedInfoBody,
        infoHighlights = infoHighlights,
        infoTestTag = "${testTagPrefix}_info_btn",
        modifier = modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_card"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 24.dp),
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
                            contentDescription = tr("هوش مصنوعی $aiBrand", "$aiBrand AI"),
                            tint = RoyalGoldTop,
                            modifier = Modifier.padding(6.dp),
                        )
                    }
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (state !is GeminiTextAssistUiState.Idle) {
                    IconButton(
                        onClick = {
                            effectiveTts.stop()
                            onClear()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("${testTagPrefix}_clear"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = tr("بستن", "Clear"),
                        )
                    }
                }
            }

            if (quickPrompts.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    quickPrompts.forEachIndexed { idx, promptChip ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                if (showQuestionInput) {
                                    questionText = promptChip
                                }
                                lastSubmittedQuery = promptChip
                                onRun(promptChip)
                            },
                            enabled = !isBusy,
                            label = {
                                Text(
                                    text = promptChip,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = PersianTeal.copy(alpha = 0.08f),
                            ),
                            modifier = Modifier.testTag("${testTagPrefix}_chip_$idx"),
                        )
                    }
                }
            }

            if (showQuestionInput) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = questionText,
                        onValueChange = { questionText = it },
                        placeholder = { Text(inputPlaceholder, style = MaterialTheme.typography.bodySmall) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("${testTagPrefix}_input"),
                    )
                    Button(
                        onClick = {
                            val q = questionText.trim()
                            lastSubmittedQuery = q
                            onRun(q)
                        },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PersianTeal),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("${testTagPrefix}_send"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = primaryButtonLabel,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            } else {
                Button(
                    onClick = {
                        lastSubmittedQuery = ""
                        onRun("")
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PersianTeal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("${testTagPrefix}_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = primaryButtonLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            AnimatedVisibility(
                visible = state !is GeminiTextAssistUiState.Idle,
                enter = fadeIn() + expandVertically(),
            ) {
                when (state) {
                    is GeminiTextAssistUiState.Idle -> Unit
                    is GeminiTextAssistUiState.Loading -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .testTag("${testTagPrefix}_loading"),
                        ) {
                            CircularProgressIndicator(
                                strokeWidth = 2.5.dp,
                                color = PersianTeal,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = tr("در حال دریافت پاسخ هوشمند $aiBrand...", "Asking $aiBrand AI..."),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    is GeminiTextAssistUiState.Streaming, is GeminiTextAssistUiState.Success -> {
                        val responseText = if (state is GeminiTextAssistUiState.Streaming) {
                            state.text
                        } else {
                            (state as GeminiTextAssistUiState.Success).text
                        }
                        val isStreaming = state is GeminiTextAssistUiState.Streaming
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.testTag("${testTagPrefix}_output"),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.34f),
                                border = BorderStroke(1.dp, PersianTeal.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(12.dp),
                                ) {
                                    Text(
                                        text = responseText,
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                    if (isStreaming) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            CircularProgressIndicator(
                                                strokeWidth = 2.dp,
                                                color = PersianTeal,
                                                modifier = Modifier.size(14.dp),
                                            )
                                            Text(
                                                text = tr("در حال تکمیل پاسخ...", "Streaming response..."),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }
                            if (!isStreaming) {
                                AiReadAloudButton(
                                    utteranceId = utteranceId,
                                    textToRead = responseText,
                                    ttsController = effectiveTts,
                                )
                                AutoReadAloudEffect(
                                    utteranceId = utteranceId,
                                    completedText = responseText,
                                    ttsController = effectiveTts,
                                )
                            }
                        }
                    }

                    is GeminiTextAssistUiState.Error -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ScoreZeroRed.copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, ScoreZeroRed.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("${testTagPrefix}_error"),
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
                                    onClick = { onRun(lastSubmittedQuery) },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, ScoreZeroRed.copy(alpha = 0.55f)),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .minimumInteractiveComponentSize()
                                        .testTag("${testTagPrefix}_retry"),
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
