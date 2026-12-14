package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.polyglot.PolyglotEngineCoordinator
import com.example.ui.localization.formatNum
import com.example.ui.localization.tr
import com.example.ui.theme.EmeraldPlay
import com.example.ui.theme.LapisBlue
import com.example.ui.theme.PersianTeal
import com.example.ui.theme.RoyalGold

@Composable
fun SettingsPolyglotEngineCard(
    language: AppLanguage,
    expanded: Boolean,
    onToggle: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    var report by remember {
        mutableStateOf(PolyglotEngineCoordinator.runLiveDiagnostics(context))
    }

    val activeCount = report.entries.count { it.isLiveActive }
    val summary = tr(
        language,
        "${formatNum(activeCount)} موتور فعال (Kotlin • Java • JS • Python • C/C++)",
        "$activeCount Active Engines (Kotlin • Java • JS • Python • C/C++)",
    )

    SettingsAccordionCard(
        title = tr(language, "معماری چندزبانه (Polyglot Engine)", "Polyglot Engine Architecture"),
        summary = summary,
        icon = Icons.Rounded.Code,
        accentColor = PersianTeal,
        expanded = expanded,
        onToggle = onToggle,
        toggleTestTag = "settings_polyglot_toggle",
        cardTestTag = "settings_polyglot_card",
        infoTitle = tr(language, "راهنمای هسته چندزبانه برنامه", "Multi-Language Android Engine Guide"),
        infoBody = tr(
            language,
            "این برنامه علاوه بر کاتلین و Jetpack Compose، از جاوا ۱۱ (نرمال‌سازی یونیکد و ماتریس امتیاز)، جاوا اسکریپت ES6 با موتور Rhino (ساخت سرنخ و رتبه‌بندی دور)، اسکریپت پایتون ۳ (شاخص تسلط و تایمر پیشنهادی) و هسته بومی C11/C++17 JNI (با همتراز زنده جاوا) به‌صورت کاملاً آفلاین و مطابق قوانین گوگل‌پلی استفاده می‌کند.",
            "Alongside Kotlin + Jetpack Compose, the app runs Java 11 kernels (Unicode normalization & 10/5/0 matrix), offline Rhino ES6 JavaScript (clue masking & grading), on-device Python 3 scripts (mastery index & smart timer), and bundled C11/C++17 JNI bindings with Java 11 parity—all 100% offline & Play-compliant.",
        ),
        infoHighlights = listOf(
            tr(language, "Kotlin + Java 11 + JS (Rhino) + Python 3 + C11/C++17", "Kotlin + Java 11 + JS (Rhino) + Python 3 + C11/C++17"),
            tr(language, "اجرای کاملاً آفلاین بدون دانلود کد خارجی (DCL-Free)", "100% offline bundled assets with zero dynamic code download"),
        ),
        infoTestTag = "settings_polyglot_info_btn",
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        val visibleAccent = cardSurfaceAccent(PersianTeal)
        val goldAccent = cardSurfaceAccent(RoyalGold)
        val emeraldAccent = cardSurfaceAccent(EmeraldPlay)

        report.entries.forEach { item ->
            val badgeAccent = when (item.id) {
                "java" -> goldAccent
                "javascript" -> cardSurfaceAccent(LapisBlue)
                "python" -> emeraldAccent
                "c_cpp" -> visibleAccent
                else -> cardSurfaceAccent(MaterialTheme.colorScheme.primary)
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = cardInnerSurfaceColor(badgeAccent, 0.12f),
                border = BorderStroke(1.dp, badgeAccent.copy(alpha = 0.42f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("polyglot_engine_row_${item.id}"),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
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
                            Icon(
                                imageVector = if (item.isLiveActive) Icons.Rounded.CheckCircle else Icons.Rounded.Memory,
                                contentDescription = null,
                                tint = if (item.isLiveActive) emeraldAccent else badgeAccent,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = tr(language, item.languageNameFa, item.languageNameEn),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = badgeAccent.copy(alpha = 0.2f),
                        ) {
                            Text(
                                text = tr(
                                    language,
                                    "${formatNum(item.elapsedMicros.toInt())} میکروثانیه",
                                    "${item.elapsedMicros} µs",
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = badgeAccent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }

                    Text(
                        text = tr(language, item.runtimeEngineFa, item.runtimeEngineEn),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeAccent,
                    )
                    Text(
                        text = tr(language, item.roleFa, item.roleEn),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = item.sampleOutput,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                val fresh = PolyglotEngineCoordinator.runLiveDiagnostics(context)
                report = fresh
                val elapsedFa = com.example.model.PersianTextHelper.toPersianDigits(fresh.totalElapsedMicros.toInt())
                onShowMessage(
                    tr(
                        language,
                        "تست زنده ۵ موتور (Kotlin/Java/JS/Python/C++) در $elapsedFa میکروثانیه اجرا شد.",
                        "Ran live 5-engine benchmark in ${fresh.totalElapsedMicros} µs.",
                    ),
                )
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PersianTeal, contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("settings_polyglot_run_benchmark"),
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = tr(
                    language,
                    "اجرای تست زنده موتورهای کاتلین، جاوا، JS، پایتون و C++",
                    "Run Live Polyglot Engine Benchmark",
                ),
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
