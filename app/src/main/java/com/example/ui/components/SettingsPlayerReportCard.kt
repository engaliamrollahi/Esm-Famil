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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.PlayerReportAnalyzer
import com.example.model.AppLanguage
import com.example.model.AppStats
import com.example.model.BehavioralTraitKind
import com.example.model.LetterReportRow
import com.example.model.PERSIAN_ALPHABET
import com.example.model.PlayerAnalyticsState
import com.example.model.PlayerReportGrade
import com.example.ui.localization.formatDigits
import com.example.ui.localization.formatNum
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayerReportCard(
    stats: AppStats,
    analytics: PlayerAnalyticsState,
    language: AppLanguage,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val report = remember(stats, analytics) {
        PlayerReportAnalyzer.analyze(stats, analytics)
    }
    var letterFilter by rememberSaveable { mutableStateOf(LetterReportFilter.ALL) }

    val summary = tr(
        language,
        "رتبه ${report.grade.code} • برد ${formatNum(report.wins)} | تساوی ${formatNum(report.draws)} | باخت ${formatNum(report.losses)}",
        "Grade ${report.grade.code} • W ${report.wins} | D ${report.draws} | L ${report.losses}",
    )

    SettingsAccordionCard(
        title = tr(language, "کارنامه و تحلیل رفتار بازیکن", "Player Report Card & Analytics"),
        summary = summary,
        icon = Icons.Rounded.Analytics,
        accentColor = PersianTeal,
        expanded = expanded,
        onToggle = onToggle,
        toggleTestTag = "settings_stats_toggle",
        cardTestTag = "settings_stats_card",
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

        // 4. Behavioral Insights
        if (report.insights.isNotEmpty()) {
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
                        onClick = { letterFilter = filter },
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
