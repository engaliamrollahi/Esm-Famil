package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.AiTtsController
import com.example.ai.GeminiTextAssistUiState
import com.example.data.PlayerReportAnalyzer
import com.example.model.AppLanguage
import com.example.model.AppStats
import com.example.model.BehavioralTraitKind
import com.example.model.Category
import com.example.model.LetterAssistRank
import com.example.model.LetterReportRow
import com.example.model.ModeReportRow
import com.example.model.PERSIAN_ALPHABET
import com.example.model.PlayerAnalyticsState
import com.example.model.PlayerReportGrade
import com.example.model.PlayerReportSummary
import com.example.model.WordFrequencyStat
import com.example.ui.localization.currentAiBrand
import com.example.ui.localization.formatDigits
import com.example.ui.localization.formatNum
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.theme.CarvedWoodInk
import com.example.ui.theme.CarvedWoodLip
import com.example.ui.theme.CarvedWoodTop
import com.example.ui.theme.EmeraldPlay
import com.example.ui.theme.LapisBlue
import com.example.ui.theme.PersianTeal
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.ScoreFiveAmber
import com.example.ui.theme.ScoreTenGreen
import com.example.ui.theme.ScoreZeroRed
import com.example.ui.theme.TerracottaRose
import java.util.Locale
import kotlin.math.roundToInt

private enum class LetterReportFilter(
    val id: String,
    val titleFa: String,
    val titleEn: String,
) {
    ALL("all", "همه ۳۲ حرف", "All 32 Letters"),
    TOP("top", "برترین‌ها", "Top Mastery"),
    PRACTICE("practice", "نیازمند تمرین", "Needs Practice"),
    FASTEST("fastest", "سریع‌ترین‌ها", "Fastest"),
}

private enum class ModeBreakdownTab(
    val id: String,
    val titleFa: String,
    val titleEn: String,
) {
    VARIANTS("variants", "۷ سبک بازی", "7 Variants"),
    MODES("modes", "۳ میدان رقابت", "3 Arena Modes"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayerReportCard(
    stats: AppStats,
    analytics: PlayerAnalyticsState,
    language: AppLanguage,
    expanded: Boolean,
    onToggle: () -> Unit,
    inlineMode: Boolean = false,
    geminiCoachState: GeminiTextAssistUiState = GeminiTextAssistUiState.Idle,
    onAnalyzeWithGemini: () -> Unit = {},
    onClearGeminiCoach: () -> Unit = {},
    ttsController: AiTtsController? = null,
) {
    val report = remember(stats, analytics) {
        PlayerReportAnalyzer.analyze(stats, analytics)
    }
    var letterFilter by rememberSaveable { mutableStateOf(LetterReportFilter.ALL) }
    var modeTab by rememberSaveable { mutableStateOf(ModeBreakdownTab.VARIANTS) }

    val summary = tr(
        language,
        "رتبه ${report.grade.code} • برد ${formatNum(report.wins)} | تساوی ${formatNum(report.draws)} | باخت ${formatNum(report.losses)}",
        "Grade ${report.grade.code} • W ${report.wins} | D ${report.draws} | L ${report.losses}",
    )

    val reportInfoTitle = tr(language, "راهنمای کارنامه و تحلیل رفتار بازیکن", "Player Report Card Guide")
    val reportInfoBody = tr(
        language,
        "این بخش عملکرد واقعی شما را از تمام مسابقات ذخیره و تحلیل می‌کند: رتبه کلی (S تا D)، سرعت پاسخ‌گویی، تسلط روی ۳۲ حرف، عملکرد در ۷ سبک بازی، پرتکرارترین کلمات و تحلیل هوشمند مربی AI.",
        "Analyzes your real match history: overall Grade (S–D), average speed, mastery across all 32 Persian letters, win rates by variant & mode, top repeated words, and AI coaching.",
    )
    val reportInfoHighlights = listOf(
        tr(language, "فیلتر برترین حروف، نیازمند تمرین و سریع‌ترین‌ها", "Filter letters by Top, Practice Needed, or Fastest"),
        tr(language, "دریافت برنامه تمرینی اختصاصی از هوش مصنوعی", "Tap AI Coach for personalized improvement drills"),
    )

    if (inlineMode) {
        val visibleTeal = cardSurfaceAccent(PersianTeal)
        Game3DSurfaceCard(
            cornerRadius = 20.dp,
            borderColor = visibleTeal.copy(alpha = 0.65f),
            contentPadding = 14.dp,
            infoTitle = reportInfoTitle,
            infoBody = reportInfoBody,
            infoHighlights = reportInfoHighlights,
            infoTestTag = "player_report_info_btn",
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_stats_card"),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 24.dp),
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = visibleTeal.copy(alpha = 0.22f),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Analytics,
                                contentDescription = null,
                                tint = visibleTeal,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(language, "کارنامه و تحلیل رفتار بازیکن", "Player Report Card & Analytics"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                PlayerReportCardBody(
                    report = report,
                    stats = stats,
                    analytics = analytics,
                    language = language,
                    letterFilter = letterFilter,
                    onSelectLetterFilter = { letterFilter = it },
                    modeTab = modeTab,
                    onSelectModeTab = { modeTab = it },
                    geminiCoachState = geminiCoachState,
                    onAnalyzeWithGemini = onAnalyzeWithGemini,
                    onClearGeminiCoach = onClearGeminiCoach,
                    ttsController = ttsController,
                )
            }
        }
    } else {
        SettingsAccordionCard(
            title = tr(language, "کارنامه و تحلیل رفتار بازیکن", "Player Report Card & Analytics"),
            summary = summary,
            icon = Icons.Rounded.Analytics,
            accentColor = PersianTeal,
            expanded = expanded,
            onToggle = onToggle,
            toggleTestTag = "settings_stats_toggle",
            cardTestTag = "settings_stats_card",
            infoTitle = reportInfoTitle,
            infoBody = reportInfoBody,
            infoHighlights = reportInfoHighlights,
            infoTestTag = "player_report_info_btn",
        ) {
            PlayerReportCardBody(
                report = report,
                stats = stats,
                analytics = analytics,
                language = language,
                letterFilter = letterFilter,
                onSelectLetterFilter = { letterFilter = it },
                modeTab = modeTab,
                onSelectModeTab = { modeTab = it },
                geminiCoachState = geminiCoachState,
                onAnalyzeWithGemini = onAnalyzeWithGemini,
                onClearGeminiCoach = onClearGeminiCoach,
                ttsController = ttsController,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlayerReportCardBody(
    report: PlayerReportSummary,
    stats: AppStats,
    analytics: PlayerAnalyticsState,
    language: AppLanguage,
    letterFilter: LetterReportFilter,
    onSelectLetterFilter: (LetterReportFilter) -> Unit,
    modeTab: ModeBreakdownTab,
    onSelectModeTab: (ModeBreakdownTab) -> Unit,
    geminiCoachState: GeminiTextAssistUiState,
    onAnalyzeWithGemini: () -> Unit,
    onClearGeminiCoach: () -> Unit,
    ttsController: AiTtsController?,
) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        // 1. Academic / Competitive Report Card Header (Grade + Persona + Overall Index)
        val gradeAccent = when (report.grade) {
            PlayerReportGrade.S_PLUS, PlayerReportGrade.A_PLUS -> RoyalGold
            PlayerReportGrade.A, PlayerReportGrade.B_PLUS -> ScoreTenGreen
            PlayerReportGrade.B -> LapisBlue
            PlayerReportGrade.C -> SaffronGold
            PlayerReportGrade.D -> MaterialTheme.colorScheme.primary
        }

        Surface(
            shape = MaterialTheme.shapes.medium,
            color = RoyalNavy.copy(alpha = 0.94f),
            border = BorderStroke(1.2.dp, gradeAccent.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("report_grade_banner"),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = gradeAccent,
                        modifier = Modifier.size(54.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = report.grade.code,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = CarvedWoodInk,
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = tr(language, report.grade.titleFa, report.grade.titleEn),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                        )
                        Text(
                            text = tr(
                                language,
                                "سبک بازیکن: ${report.personaTitleFa}",
                                "Playstyle: ${report.personaTitleEn}",
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = RoyalGold,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = tr(
                                language,
                                "شاخص کلی کارنامه: ${formatNum(report.overallIndex)} از ۱۰۰",
                                "Overall Report Score: ${report.overallIndex}/100",
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.82f),
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { (report.overallIndex / 100f).coerceIn(0f, 1f) },
                    color = gradeAccent,
                    trackColor = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp)),
                )
                Text(
                    text = formatDigits(tr(language, report.personaSummaryFa, report.personaSummaryEn), language),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f),
                )
            }
        }

        // 2. Wins / Draws / Losses Breakdown + Ratio Bar
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = tr(language, "آمار برد، تساوی و باخت", "Matches: Wins, Draws & Losses"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ReportMetricPill(
                    value = formatNum(report.totalMatches),
                    label = tr(language, "کل بازی‌ها", "Matches"),
                    subLabel = tr(language, "رکورد ${formatNum(stats.highScore)}", "Best ${stats.highScore}"),
                    accent = LapisBlue,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("report_total_matches"),
                )
                ReportMetricPill(
                    value = formatNum(report.wins),
                    label = tr(language, "برد", "Wins"),
                    subLabel = "${formatNum(report.winRatePercent)}${tr(language, "٪", "%")}",
                    accent = ScoreTenGreen,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("report_total_wins"),
                )
                ReportMetricPill(
                    value = formatNum(report.draws),
                    label = tr(language, "تساوی", "Draws"),
                    subLabel = "${formatNum(report.drawRatePercent)}${tr(language, "٪", "%")}",
                    accent = ScoreFiveAmber,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("report_total_draws"),
                )
                ReportMetricPill(
                    value = formatNum(report.losses),
                    label = tr(language, "باخت", "Losses"),
                    subLabel = "${formatNum(report.lossRatePercent)}${tr(language, "٪", "%")}",
                    accent = TerracottaRose,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("report_total_losses"),
                )
            }

            if (report.totalMatches > 0) {
                val total = (report.wins + report.draws + report.losses).coerceAtLeast(1).toFloat()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    if (report.wins > 0) {
                        Box(
                            modifier = Modifier
                                .weight(report.wins / total)
                                .height(10.dp)
                                .background(ScoreTenGreen),
                        )
                    }
                    if (report.draws > 0) {
                        Box(
                            modifier = Modifier
                                .weight(report.draws / total)
                                .height(10.dp)
                                .background(SaffronGold),
                        )
                    }
                    if (report.losses > 0) {
                        Box(
                            modifier = Modifier
                                .weight(report.losses / total)
                                .height(10.dp)
                                .background(TerracottaRose),
                        )
                    }
                }
            }
        }

        // 3. Speed & Timing Telemetry
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Rounded.Timer, contentDescription = null, tint = LapisBlue, modifier = Modifier.size(18.dp))
                Text(
                    text = tr(language, "سرعت پاسخگویی و زمان‌بندی بازی‌ها", "Response Speed & Match Timing"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ReportMetricPill(
                    value = formatSecondsShort(report.avgMatchDurationSeconds, language),
                    label = tr(language, "میانگین کل بازی", "Avg Match Time"),
                    subLabel = tr(language, "${formatNum(analytics.totalRoundsPlayed)} دور", "${analytics.totalRoundsPlayed} rounds"),
                    accent = PersianTeal,
                    modifier = Modifier.weight(1f),
                )
                ReportMetricPill(
                    value = formatSecondsShort(report.avgRoundDurationSeconds, language),
                    label = tr(language, "میانگین هر دور", "Avg Round"),
                    subLabel = if (report.fastestRoundSeconds > 0) {
                        tr(language, "سریع‌ترین ${formatNum(report.fastestRoundSeconds)}ث", "Best ${report.fastestRoundSeconds}s")
                    } else {
                        "—"
                    },
                    accent = LapisBlue,
                    modifier = Modifier.weight(1f),
                )
                ReportMetricPill(
                    value = formatDecimalOne(report.wordsPerMinute, language),
                    label = tr(language, "کلمه / دقیقه", "Words / Min"),
                    subLabel = tr(
                        language,
                        "استاپ ${formatNum(report.stopDecisivenessPercent)}٪",
                        "STOP ${report.stopDecisivenessPercent}%",
                    ),
                    accent = RoyalGold,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        // 3b. Game Modes & Variants Strength Breakdown
        ModesAndVariantsAnalysisSection(
            report = report,
            language = language,
            selectedTab = modeTab,
            onSelectTab = onSelectModeTab,
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        // 3c. Hint & Cheat Usage Analytics (Totals + Most/Least Letters)
        HintAndCheatAnalyticsSection(
            report = report,
            language = language,
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        // 3d. Top 10 Most Repeated Words Across All Games & Modes
        TopRepeatedWordsSection(
            topWords = report.topRepeatedWords,
            language = language,
        )

        // 4. Behavioral Insights
        if (report.insights.isNotEmpty()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Rounded.Psychology, contentDescription = null, tint = EmeraldPlay, modifier = Modifier.size(18.dp))
                    Text(
                        text = tr(language, "تحلیل رفتاری و الگوی بازی", "Behavioral Analysis & Coaching"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
                report.insights.forEach { insight ->
                    val insightIcon = when (insight.kind) {
                        BehavioralTraitKind.SPEED_STYLE -> Icons.Rounded.Speed
                        BehavioralTraitKind.VOCABULARY_STYLE -> Icons.Rounded.AutoGraph
                        BehavioralTraitKind.FAVORITE_ARENA -> Icons.Rounded.SportsEsports
                        BehavioralTraitKind.CATEGORY_FOCUS -> Icons.Rounded.EmojiEvents
                        BehavioralTraitKind.LETTER_ADVICE -> Icons.Rounded.Bolt
                        BehavioralTraitKind.ASSIST_HABITS -> Icons.Rounded.Lightbulb
                    }
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                imageVector = insightIcon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(17.dp),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = tr(language, insight.titleFa, insight.titleEn),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = formatDigits(tr(language, insight.detailFa, insight.detailEn), language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        // 4b. Smart AI Report Card Coach
        val aiBrand = currentAiBrand()
        GeminiTextAssistCard(
            title = tr(language, "مربی هوشمند کارنامه $aiBrand", "$aiBrand AI Report Coach"),
            subtitle = tr(
                language,
                "تحلیل عمیق نقاط قوت، مودها، کلمات پرتکرار، حروف ضعیف و برنامه تمرین شخصی",
                "Personalized playstyle, mode mastery, top words & letter practice plan",
            ),
            primaryButtonLabel = tr(language, "تحلیل کارنامه با $aiBrand", "Analyze Report Card with $aiBrand"),
            state = geminiCoachState,
            utteranceId = "report_coach",
            testTagPrefix = "report_gemini_coach",
            onRun = { onAnalyzeWithGemini() },
            onClear = onClearGeminiCoach,
            showQuestionInput = false,
            ttsController = ttsController,
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        // 5. All 32 Persian Letters Mastery % & Response Speed Breakdown
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = tr(language, "کارنامه کامل ۳۲ حرف الفبا", "All 32 Persian Letters Mastery"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = tr(
                        language,
                        "پوشش ${formatNum(report.coveredLettersCount)} از ${formatNum(PERSIAN_ALPHABET.size)} • میانگین ${formatNum(report.avgMasteryAcrossAll32)}٪",
                        "${report.coveredLettersCount}/32 played • Avg ${report.avgMasteryAcrossAll32}%",
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = PersianTeal,
                    fontWeight = FontWeight.Bold,
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                LetterReportFilter.entries.forEach { filter ->
                    val selected = letterFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectLetterFilter(filter) },
                        label = { Text(tr(language, filter.titleFa, filter.titleEn), style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PersianTeal.copy(alpha = 0.2f),
                            selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                        ),
                        modifier = Modifier.testTag("report_letter_filter_${filter.id}"),
                    )
                }
            }

            val displayedLetters = remember(report.allLettersReport, letterFilter) {
                when (letterFilter) {
                    LetterReportFilter.ALL -> report.allLettersReport
                    LetterReportFilter.TOP -> report.allLettersReport.sortedWith(
                        compareByDescending<LetterReportRow> { it.isPlayed }
                            .thenByDescending { it.masteryPercent }
                            .thenByDescending { it.stat.roundsPlayed }
                    )
                    LetterReportFilter.PRACTICE -> report.allLettersReport.sortedWith(
                        compareBy<LetterReportRow> { it.masteryPercent }.thenBy { it.stat.roundsPlayed }
                    )
                    LetterReportFilter.FASTEST -> report.allLettersReport.sortedWith(
                        compareByDescending<LetterReportRow> { it.isPlayed && it.avgRoundSeconds > 0f }
                            .thenBy {
                                when {
                                    it.secondsPerValidWord > 0f -> it.secondsPerValidWord
                                    it.avgRoundSeconds > 0f -> it.avgRoundSeconds
                                    else -> Float.MAX_VALUE
                                }
                            }
                    )
                }
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("report_letters_list"),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(8.dp),
                ) {
                    displayedLetters.forEach { row ->
                        LetterMasteryRowItem(row = row, language = language)
                    }
                }
            }
        }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModesAndVariantsAnalysisSection(
    report: PlayerReportSummary,
    language: AppLanguage,
    selectedTab: ModeBreakdownTab,
    onSelectTab: (ModeBreakdownTab) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.testTag("report_modes_section"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = PersianTeal, modifier = Modifier.size(18.dp))
            Text(
                text = tr(language, "تحلیل قدرت در مودها و سبک‌های بازی", "Game Modes & Variants Strength"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
        }

        val activeRows = if (selectedTab == ModeBreakdownTab.VARIANTS) report.variantReports else report.modeReports
        val bestItem = if (selectedTab == ModeBreakdownTab.VARIANTS) report.strongestVariant else report.strongestMode
        val weakItem = if (selectedTab == ModeBreakdownTab.VARIANTS) report.weakestVariant else report.weakestMode

        if (bestItem != null) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = PersianTeal.copy(alpha = 0.09f),
                border = BorderStroke(1.dp, PersianTeal.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("report_modes_highlight"),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = tr(
                            language,
                            "قوی‌ترین عملکرد: ${bestItem.titleFa} (${formatNum(bestItem.strengthPercent)}٪)",
                            "Strongest: ${bestItem.titleEn} (${bestItem.strengthPercent}%)",
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = ScoreTenGreen,
                    )
                    if (weakItem != null && weakItem.key != bestItem.key) {
                        Text(
                            text = tr(
                                language,
                                "ضعیف‌ترین عملکرد (نیازمند تمرین): ${weakItem.titleFa} (${formatNum(weakItem.strengthPercent)}٪)",
                                "Weakest (needs practice): ${weakItem.titleEn} (${weakItem.strengthPercent}%)",
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = TerracottaRose,
                        )
                    }
                }
            }
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ModeBreakdownTab.entries.forEach { tab ->
                FilterChip(
                    selected = selectedTab == tab,
                    onClick = { onSelectTab(tab) },
                    label = { Text(tr(language, tab.titleFa, tab.titleEn), style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = LapisBlue.copy(alpha = 0.18f),
                        selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    modifier = Modifier.testTag("report_mode_tab_${tab.id}"),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            activeRows.forEach { row ->
                ModePerformanceRowCard(
                    row = row,
                    isBest = bestItem?.key == row.key && row.isPlayed,
                    isWeakest = weakItem?.key == row.key && row.isPlayed && bestItem?.key != weakItem.key,
                    language = language,
                )
            }
        }
    }
}

@Composable
private fun ModePerformanceRowCard(
    row: ModeReportRow,
    isBest: Boolean,
    isWeakest: Boolean,
    language: AppLanguage,
) {
    val barColor = when {
        !row.isPlayed -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        isBest || row.strengthPercent >= 70 -> ScoreTenGreen
        isWeakest || row.strengthPercent < 40 -> TerracottaRose
        else -> LapisBlue
    }
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isBest || isWeakest) 1.3.dp else 1.dp,
            color = if (isBest || isWeakest) barColor.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("report_mode_row_${row.key}"),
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = tr(language, row.titleFa, row.titleEn),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (isBest) {
                        Surface(shape = CircleShape, color = ScoreTenGreen.copy(alpha = 0.16f)) {
                            Text(
                                text = tr(language, "قوی‌ترین", "Strongest"),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = ScoreTenGreen,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    } else if (isWeakest) {
                        Surface(shape = CircleShape, color = TerracottaRose.copy(alpha = 0.16f)) {
                            Text(
                                text = tr(language, "ضعیف‌ترین", "Weakest"),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = TerracottaRose,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(
                    text = if (row.isPlayed) {
                        "${formatNum(row.strengthPercent)}${tr(language, "٪", "%")}"
                    } else {
                        tr(language, "بازی نشده", "Unplayed")
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = barColor,
                )
            }
            if (row.isPlayed) {
                Text(
                    text = tr(
                        language,
                        "${formatNum(row.stat.matchesPlayed)} بازی (${formatNum(row.stat.winRatePercent)}٪ برد) • ${formatNum(row.stat.roundsPlayed)} دور • دقت ${formatNum(row.stat.accuracyPercent)}٪",
                        "${row.stat.matchesPlayed}M (${row.stat.winRatePercent}% W) • ${row.stat.roundsPlayed}R • ${row.stat.accuracyPercent}% acc",
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LinearProgressIndicator(
                progress = { (row.strengthPercent / 100f).coerceIn(0f, 1f) },
                color = barColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(999.dp)),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HintAndCheatAnalyticsSection(
    report: PlayerReportSummary,
    language: AppLanguage,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.testTag("report_assist_section"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = SaffronGold, modifier = Modifier.size(18.dp))
            Text(
                text = tr(language, "گزارش استفاده از راهنما و تقلب", "Hint & Cheat Usage Telemetry"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ReportMetricPill(
                value = formatNum(report.totalHintsUsed),
                label = tr(language, "دفعات راهنما", "Hints Used"),
                subLabel = tr(language, "چراغ سبز", "Green Bulb"),
                accent = ScoreTenGreen,
                modifier = Modifier
                    .weight(1f)
                    .testTag("report_total_hints"),
            )
            ReportMetricPill(
                value = formatNum(report.totalCheatsUsed),
                label = tr(language, "دفعات تقلب", "Cheats Used"),
                subLabel = tr(language, "چراغ قرمز", "Red Bulb"),
                accent = ScoreZeroRed,
                modifier = Modifier
                    .weight(1f)
                    .testTag("report_total_cheats"),
            )
        }

        if (report.totalHintsUsed == 0 && report.totalCheatsUsed == 0) {
            Text(
                text = tr(
                    language,
                    "هنوز از دکمه راهنما یا تقلب در بازی تک‌نفره استفاده نکرده‌اید!",
                    "You haven't used the Hint or Cheat lightbulb in Solo AI matches yet.",
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (report.mostHintedLetters.isNotEmpty()) {
                        AssistLetterRankRow(
                            title = tr(language, "بیشترین راهنما روی حروف:", "Most Hints on Letters:"),
                            ranks = report.mostHintedLetters,
                            accent = ScoreTenGreen,
                            language = language,
                        )
                    }
                    if (report.leastHintedLetters.isNotEmpty()) {
                        AssistLetterRankRow(
                            title = tr(language, "کمترین راهنما روی حروف:", "Least Hints on Letters:"),
                            ranks = report.leastHintedLetters,
                            accent = PersianTeal,
                            language = language,
                        )
                    }
                    if (report.mostCheatedLetters.isNotEmpty()) {
                        AssistLetterRankRow(
                            title = tr(language, "بیشترین تقلب روی حروف:", "Most Cheats on Letters:"),
                            ranks = report.mostCheatedLetters,
                            accent = ScoreZeroRed,
                            language = language,
                        )
                    }
                    if (report.leastCheatedLetters.isNotEmpty()) {
                        AssistLetterRankRow(
                            title = tr(language, "کمترین تقلب روی حروف:", "Least Cheats on Letters:"),
                            ranks = report.leastCheatedLetters,
                            accent = LapisBlue,
                            language = language,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AssistLetterRankRow(
    title: String,
    ranks: List<LetterAssistRank>,
    accent: Color,
    language: AppLanguage,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = accent,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ranks.forEach { item ->
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = accent.copy(alpha = 0.13f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                ) {
                    Text(
                        text = tr(
                            language,
                            "«${item.letter}»: ${formatNum(item.count)} بار",
                            "«${item.letter}»: ${item.count}x",
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TopRepeatedWordsSection(
    topWords: List<WordFrequencyStat>,
    language: AppLanguage,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.testTag("report_top_words_section"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(Icons.Rounded.FormatListNumbered, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(18.dp))
            Text(
                text = tr(language, "۱۰ کلمه پرتکرار در کل بازی‌ها و مودها", "Top 10 Most Repeated Words (All Modes)"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
        }

        if (topWords.isEmpty()) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = tr(
                        language,
                        "هنوز کلمه‌ای ثبت نشده است. با انجام چند دور بازی در هر مودی، فهرست ۱ تا ۱۰ پرتکرارترین کلمات شما با نام دسته‌بندی محاسبه می‌شود.",
                        "No repeated words recorded yet. Play across any mode to build your Top 10 word frequency ranking.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(10.dp),
                )
            }
        } else {
            val topOne = topWords.first()
            val topOneCategory = Category.entries.find { it.id == topOne.categoryId }
            val topOneCatTitle = topOneCategory?.title(language) ?: topOne.categoryId

            Surface(
                shape = MaterialTheme.shapes.small,
                color = RoyalGold.copy(alpha = 0.14f),
                border = BorderStroke(1.2.dp, RoyalGold.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("report_top_word_spotlight"),
            ) {
                Text(
                    text = tr(
                        language,
                        "در کل بازی‌ها و مودهای مختلف، کلمه «${topOne.displayWord}» را در بخش «$topOneCatTitle» ${formatNum(topOne.count)} دفعه به کار برده‌اید!",
                        "Across all games & modes, you used «${topOne.displayWord}» in «$topOneCatTitle» ${topOne.count} times!",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(10.dp),
                )
            }

            val maxCount = topOne.count.coerceAtLeast(1).toFloat()
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(8.dp),
                ) {
                    topWords.forEachIndexed { idx, entry ->
                        val rank = idx + 1
                        val cat = Category.entries.find { it.id == entry.categoryId }
                        val catLabel = cat?.title(language) ?: entry.categoryId
                        val rankColor = when (rank) {
                            1 -> RoyalGold
                            2 -> Color(0xFF90A4AE)
                            3 -> Color(0xFFCD7F32)
                            else -> PersianTeal
                        }
                        val ratioToFirst = (entry.count / maxCount).coerceIn(0f, 1f)
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, rankColor.copy(alpha = if (rank <= 3) 0.48f else 0.22f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("report_top_word_rank_$rank"),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = rankColor.copy(alpha = 0.2f),
                                        modifier = Modifier.size(28.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = formatNum(rank),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = rankColor,
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = entry.displayWord,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = tr(language, "بخش: $catLabel", "Category: $catLabel"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = rankColor.copy(alpha = 0.16f),
                                    ) {
                                        Text(
                                            text = tr(
                                                language,
                                                "${formatNum(entry.count)} بار",
                                                "${entry.count}x",
                                            ),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = rankColor,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { ratioToFirst },
                                    color = rankColor,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LetterMasteryRowItem(
    row: LetterReportRow,
    language: AppLanguage,
) {
    val barColor = when {
        !row.isPlayed -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        row.masteryPercent >= 70 -> ScoreTenGreen
        row.masteryPercent >= 40 -> ScoreFiveAmber
        else -> TerracottaRose
    }

    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("report_letter_${row.letter}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (row.isPlayed) CarvedWoodTop else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.2.dp, if (row.isPlayed) CarvedWoodLip else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier.size(34.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = row.letter,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (row.isPlayed) CarvedWoodInk else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val speedText = if (!row.isPlayed) {
                        tr(language, "هنوز بازی نشده", "Not played yet")
                    } else {
                        val secWord = if (row.secondsPerValidWord > 0f) {
                            "${formatDecimalOne(row.secondsPerValidWord, language)} ${tr(language, "ث/کلمه", "s/word")}"
                        } else {
                            "${formatSecondsShort(row.avgRoundSeconds, language)} ${tr(language, "دور", "round")}"
                        }
                        tr(
                            language,
                            "${formatNum(row.stat.roundsPlayed)} دور (${formatNum(row.stat.roundsWon)} برد) • $secWord",
                            "${row.stat.roundsPlayed}R (${row.stat.roundsWon}W) • $secWord",
                        )
                    }
                    Text(
                        text = speedText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        shape = CircleShape,
                        color = barColor.copy(alpha = 0.16f),
                    ) {
                        Text(
                            text = "${formatNum(row.masteryPercent)}${tr(language, "٪", "%")}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (row.isPlayed) barColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { (row.masteryPercent / 100f).coerceIn(0f, 1f) },
                    color = barColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp)),
                )
            }
        }
    }
}

@Composable
private fun ReportMetricPill(
    value: String,
    label: String,
    subLabel: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = accent.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun formatSecondsShort(seconds: Float, language: AppLanguage): String {
    if (seconds <= 0f) return "—"
    val rounded = seconds.roundToInt()
    return if (rounded >= 60) {
        val mins = rounded / 60
        val rem = rounded % 60
        if (rem == 0) {
            tr(language, "${formatNum(mins)} د", "${mins}m")
        } else {
            tr(language, "${formatNum(mins)}د ${formatNum(rem)}ث", "${mins}m ${rem}s")
        }
    } else {
        tr(language, "${formatNum(rounded)} ث", "${rounded}s")
    }
}

private fun formatDecimalOne(value: Float, language: AppLanguage): String {
    if (value <= 0f) return "0"
    val raw = String.format(Locale.US, "%.1f", value)
    return formatDigits(raw, language)
}
