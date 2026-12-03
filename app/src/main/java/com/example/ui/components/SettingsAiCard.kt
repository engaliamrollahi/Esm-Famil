package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GppBad
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AiModelPreset
import com.example.model.AiResponseStyle
import com.example.model.AiThinkingPreset
import com.example.model.AppLanguage
import com.example.model.GameSettings
import com.example.network.VpnStatusInfo
import com.example.ui.localization.formatDigits
import com.example.ui.localization.subtitle
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.theme.EmeraldPlay
import com.example.ui.theme.LapisBlue
import com.example.ui.theme.PersianTeal
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.ScoreZeroRed

@Composable
fun AiVpnStatusBanner(
    vpnStatus: VpnStatusInfo,
    language: AppLanguage,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = if (vpnStatus.isConnected) EmeraldPlay else ScoreZeroRed
    val bgColor by animateColorAsState(
        targetValue = accent.copy(alpha = if (vpnStatus.isConnected) 0.10f else 0.12f),
        animationSpec = tween(220),
        label = "vpn_banner_bg",
    )

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = bgColor,
        border = BorderStroke(1.3.dp, accent.copy(alpha = if (vpnStatus.isConnected) 0.45f else 0.7f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag(if (vpnStatus.isConnected) "settings_vpn_connected_banner" else "settings_vpn_warning_banner"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accent.copy(alpha = 0.18f),
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector = if (vpnStatus.isConnected) Icons.Rounded.VpnKey else Icons.Rounded.GppBad,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.padding(7.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (vpnStatus.isConnected) {
                            tr(language, "وضعیت VPN: متصل ✓", "VPN Status: Connected ✓")
                        } else {
                            tr(language, "هشدار VPN: تحریم‌شکن خاموش است!", "Warning: VPN is OFF!")
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent,
                    )
                    Text(
                        text = if (vpnStatus.isConnected) {
                            tr(language, vpnStatus.detailFa, vpnStatus.detailEn)
                        } else {
                            tr(
                                language,
                                "در منطقه شما به درستی کار نمیکند؛ از ابزارهای تحریم‌شکن (VPN) استفاده نمایید.",
                                "Gemini AI may not work properly in your region; please enable a VPN / bypass tool.",
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (vpnStatus.isConnected) FontWeight.Normal else FontWeight.SemiBold,
                        color = if (vpnStatus.isConnected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (vpnStatus.isConnected) {
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("settings_vpn_refresh_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = tr(language, "بررسی مجدد VPN", "Refresh VPN status"),
                            tint = accent,
                        )
                    }
                }
            }

            if (!vpnStatus.isConnected) {
                OutlinedButton(
                    onClick = onRefresh,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.1.dp, accent.copy(alpha = 0.65f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .align(Alignment.End)
                        .minimumInteractiveComponentSize()
                        .testTag("settings_vpn_refresh_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tr(language, "بررسی مجدد وضعیت VPN", "Re-check VPN"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiCustomizationCard(
    settings: GameSettings,
    language: AppLanguage,
    vpnStatus: VpnStatusInfo,
    expanded: Boolean,
    onToggle: () -> Unit,
    onRefreshVpn: () -> Unit,
    onSetAiEnabled: (Boolean) -> Unit,
    onSetAiModelPreset: (AiModelPreset) -> Unit,
    onSetAiThinkingPreset: (AiThinkingPreset) -> Unit,
    onSetAiResponseStyle: (AiResponseStyle) -> Unit,
    onSetAiCreativity: (Float) -> Unit,
    onSetAiAutoReadAloud: (Boolean) -> Unit,
    onResetAiDefaults: () -> Unit,
) {
    val vpnLabel = if (vpnStatus.isConnected) {
        tr(language, "VPN متصل", "VPN On")
    } else {
        tr(language, "VPN خاموش!", "VPN Off!")
    }
    val summary = if (settings.aiEnabled) {
        "${settings.aiModelPreset.title(language)} • ${settings.aiThinkingPreset.title(language)} • $vpnLabel"
    } else {
        tr(language, "غیرفعال • $vpnLabel", "Disabled • $vpnLabel")
    }

    SettingsAccordionCard(
        title = tr(language, "هوش مصنوعی Gemini و تحریم‌شکن", "Gemini AI Studio & VPN"),
        summary = summary,
        icon = Icons.Rounded.AutoAwesome,
        accentColor = if (vpnStatus.isConnected) LapisBlue else ScoreZeroRed,
        expanded = expanded,
        onToggle = onToggle,
        toggleTestTag = "settings_ai_toggle",
        cardTestTag = "settings_ai_card",
        trailingControl = {
            Switch(
                checked = settings.aiEnabled,
                onCheckedChange = onSetAiEnabled,
                modifier = Modifier.testTag("settings_ai_enabled_switch"),
            )
        },
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        // Live VPN / Sanction-Bypass Check
        AiVpnStatusBanner(
            vpnStatus = vpnStatus,
            language = language,
            onRefresh = onRefreshVpn,
        )

        // Model Selector
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Psychology,
                    contentDescription = null,
                    tint = PersianTeal,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = tr(language, "انتخاب مدل هوش مصنوعی Gemini:", "Select Gemini Model:"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                AiModelPreset.entries.forEach { preset ->
                    val selected = settings.aiModelPreset == preset
                    val border = if (selected) LapisBlue else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    Surface(
                        onClick = { onSetAiModelPreset(preset) },
                        enabled = settings.aiEnabled,
                        shape = MaterialTheme.shapes.medium,
                        color = if (selected) {
                            LapisBlue.copy(alpha = 0.12f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        },
                        border = BorderStroke(if (selected) 1.6.dp else 1.dp, border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("settings_ai_model_${preset.id}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = preset.title(language),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        color = if (selected) LapisBlue else MaterialTheme.colorScheme.onSurface,
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                    ) {
                                        Text(
                                            text = preset.modelName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = preset.subtitle(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = LapisBlue,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Thinking Depth / Speed
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Speed,
                    contentDescription = null,
                    tint = PersianTeal,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = tr(language, "سرعت و عمق پردازش (Thinking):", "Thinking Speed & Depth:"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AiThinkingPreset.entries.forEach { preset ->
                    val selected = settings.aiThinkingPreset == preset
                    FilterChip(
                        selected = selected,
                        enabled = settings.aiEnabled,
                        onClick = { onSetAiThinkingPreset(preset) },
                        label = {
                            Text(
                                text = preset.title(language),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PersianTeal.copy(alpha = 0.18f),
                            selectedLabelColor = PersianTeal,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_ai_thinking_${preset.id}"),
                    )
                }
            }
            Text(
                text = settings.aiThinkingPreset.subtitle(language),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Response Style
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = tr(language, "سبک و لحن پاسخ‌های Gemini:", "AI Response Style & Length:"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                AiResponseStyle.entries.forEach { style ->
                    val selected = settings.aiResponseStyle == style
                    FilterChip(
                        selected = selected,
                        enabled = settings.aiEnabled,
                        onClick = { onSetAiResponseStyle(style) },
                        label = { Text(style.title(language)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalGold.copy(alpha = 0.22f),
                            selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                        ),
                        modifier = Modifier.testTag("settings_ai_style_${style.id}"),
                    )
                }
            }
        }

        // Creativity Slider
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            val formattedTemp = formatDigits("%.1f".format(settings.aiCreativity), language)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = tr(language, "درجه خلاقیت (Temperature):", "Creativity (Temperature):"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = formattedTemp,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = LapisBlue,
                )
            }
            Slider(
                value = settings.aiCreativity,
                onValueChange = onSetAiCreativity,
                enabled = settings.aiEnabled,
                valueRange = 0.2f..1.2f,
                steps = 9,
                colors = SliderDefaults.colors(
                    thumbColor = LapisBlue,
                    activeTrackColor = LapisBlue,
                ),
                modifier = Modifier.testTag("settings_ai_creativity_slider"),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = tr(language, "دقیق و محافظه‌کار", "Focused & Exact"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = tr(language, "خلاق و متنوع", "Creative & Diverse"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Auto Read-Aloud Switch
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = PersianTeal,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr(language, "روخوانی خودکار پاسخ‌های Gemini", "Auto Read-Aloud AI Replies"),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = tr(
                            language,
                            "پس از تکمیل هر پاسخ، متن به‌صورت خودکار با صدا خوانده شود",
                            "Automatically read new AI responses aloud once completed",
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = settings.aiAutoReadAloud,
                    onCheckedChange = onSetAiAutoReadAloud,
                    enabled = settings.aiEnabled,
                    modifier = Modifier.testTag("settings_ai_auto_tts_switch"),
                )
            }
        }

        // Reset AI Settings
        OutlinedButton(
            onClick = onResetAiDefaults,
            shape = MaterialTheme.shapes.medium,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("settings_ai_reset_button"),
        ) {
            Icon(
                imageVector = Icons.Rounded.RestartAlt,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = tr(language, "بازنشانی تنظیمات هوش مصنوعی به پیش‌فرض", "Reset AI Settings to Default"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
