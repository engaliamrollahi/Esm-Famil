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
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.AiTtsController
import com.example.ai.OpenAiChatRepository
import com.example.model.AiModelPreset
import com.example.model.AiProvider
import com.example.model.AiResponseStyle
import com.example.model.AiSpeechTone
import com.example.model.AiThinkingPreset
import com.example.model.AiTtsGender
import com.example.model.AiTtsLanguage
import com.example.model.AppLanguage
import com.example.model.GameSettings
import com.example.model.OpenAiModelPreset
import com.example.network.VpnStatusInfo
import com.example.ui.localization.formatDigits
import com.example.ui.localization.sample
import com.example.ui.localization.shortBrand
import com.example.ui.localization.subtitle
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.localization.trTone
import com.example.ui.theme.EmeraldPlay
import com.example.ui.theme.LapisBlue
import com.example.ui.theme.PersianTeal
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldTop
import com.example.ui.theme.ScoreFiveAmber
import com.example.ui.theme.ScoreZeroRed

@Composable
fun AiVpnStatusBanner(
    vpnStatus: VpnStatusInfo,
    language: AppLanguage,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = cardSurfaceAccent(if (vpnStatus.isConnected) EmeraldPlay else ScoreZeroRed)
    val bgColor by animateColorAsState(
        targetValue = cardInnerSurfaceColor(accent),
        animationSpec = tween(220),
        label = "vpn_banner_bg",
    )

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = bgColor,
        border = BorderStroke(1.3.dp, accent.copy(alpha = if (vpnStatus.isConnected) 0.55f else 0.78f)),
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
                                "AI services (Gemini & ChatGPT) may not work properly in your region; please enable a VPN / bypass tool.",
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (vpnStatus.isConnected) FontWeight.Normal else FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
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
    onSetAiProvider: (AiProvider) -> Unit = {},
    onSetAiModelPreset: (AiModelPreset) -> Unit,
    onSetOpenAiModelPreset: (OpenAiModelPreset) -> Unit = {},
    onSetAiThinkingPreset: (AiThinkingPreset) -> Unit,
    onSetAiResponseStyle: (AiResponseStyle) -> Unit,
    onSetAiSpeechTone: (AiSpeechTone) -> Unit = {},
    onSetAiCreativity: (Float) -> Unit,
    onSetAiAutoReadAloud: (Boolean) -> Unit,
    onSetAiTtsLanguage: (AiTtsLanguage) -> Unit = {},
    onSetAiTtsGender: (AiTtsGender) -> Unit = {},
    onSetAiTtsSpeed: (Float) -> Unit = {},
    onSetAiTtsPauseBetweenLines: (Boolean) -> Unit = {},
    ttsController: AiTtsController? = null,
    onResetAiDefaults: () -> Unit,
) {
    val vpnLabel = if (vpnStatus.isConnected) {
        tr(language, "VPN متصل", "VPN On")
    } else {
        tr(language, "VPN خاموش!", "VPN Off!")
    }
    val activeModelTitle = if (settings.aiProvider == AiProvider.CHATGPT) {
        settings.openAiModelPreset.title(language)
    } else {
        settings.aiModelPreset.title(language)
    }
    val brandLabel = settings.aiProvider.shortBrand(language)
    val summary = if (settings.aiEnabled) {
        "$brandLabel • $activeModelTitle • ${settings.aiSpeechTone.title(language)} • $vpnLabel"
    } else {
        tr(language, "غیرفعال • $vpnLabel", "Disabled • $vpnLabel")
    }
    val isChatGpt = settings.aiProvider == AiProvider.CHATGPT
    val openAiKeyConfigured = OpenAiChatRepository.isApiKeyConfigured()
    val temperatureSupported = !isChatGpt || settings.openAiModelPreset.supportsTemperature

    SettingsAccordionCard(
        title = tr(language, "هوش مصنوعی (Gemini / ChatGPT) و VPN", "AI Studio (Gemini & ChatGPT)"),
        summary = summary,
        icon = Icons.Rounded.AutoAwesome,
        accentColor = if (!vpnStatus.isConnected) {
            ScoreZeroRed
        } else if (isChatGpt) {
            EmeraldPlay
        } else {
            LapisBlue
        },
        expanded = expanded,
        onToggle = onToggle,
        toggleTestTag = "settings_ai_toggle",
        cardTestTag = "settings_ai_card",
        infoTitle = tr(language, "راهنمای تنظیمات هوش مصنوعی و VPN", "AI Studio & VPN Guide"),
        infoBody = tr(
            language,
            "در این بخش موتور هوش مصنوعی (Gemini یا OpenAI ChatGPT)، مدل، عمق تفکر، خلاقیت، ۷ لحن پاسخ و تنظیمات گوینده صوتی داخلی (بانو/آقا، سرعت و لهجه) را انتخاب می‌کنید و وضعیت اتصال VPN را بررسی می‌کنید.",
            "Choose between Firebase Gemini and OpenAI ChatGPT, configure model presets, thinking budget, creativity, 7 speech tones, built-in Cloud TTS voice & speed, and check live VPN status.",
        ),
        infoHighlights = listOf(
            tr(language, "گوینده صوتی داخلی بدون نیاز به TTS گوشی", "Built-in Cloud TTS works without system TTS packs"),
            tr(language, "بررسی زنده وضعیت تحریم‌شکن (VPN)", "Includes live VPN connectivity verification"),
        ),
        infoTestTag = "settings_ai_info_btn",
        trailingControl = {
            Switch(
                checked = settings.aiEnabled,
                onCheckedChange = onSetAiEnabled,
                modifier = Modifier.testTag("settings_ai_enabled_switch"),
            )
        },
    ) {
        val darkCard = isDarkCardSurface()
        val visibleTeal = cardSurfaceAccent(PersianTeal)
        val visibleLapis = cardSurfaceAccent(LapisBlue)
        val visibleEmerald = cardSurfaceAccent(EmeraldPlay)
        val visibleGold = cardSurfaceAccent(RoyalGold)
        val visibleAmber = cardSurfaceAccent(ScoreFiveAmber)
        val visibleRed = cardSurfaceAccent(ScoreZeroRed)
        val visibleTertiary = cardSurfaceAccent(MaterialTheme.colorScheme.tertiary)
        val idleBorderColor = if (darkCard) Color.White.copy(alpha = 0.24f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        val sliderInactiveTrack = if (darkCard) Color.White.copy(alpha = 0.28f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f)

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        // Live VPN / Sanction-Bypass Check
        AiVpnStatusBanner(
            vpnStatus = vpnStatus,
            language = language,
            onRefresh = onRefreshVpn,
        )

        // AI Provider Switcher (Gemini vs ChatGPT)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Hub,
                    contentDescription = null,
                    tint = visibleTeal,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = tr(language, "انتخاب موتور هوش مصنوعی (AI Provider):", "Select AI Provider:"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                AiProvider.entries.forEach { provider ->
                    val selected = settings.aiProvider == provider
                    val accent = if (provider == AiProvider.CHATGPT) visibleEmerald else visibleLapis
                    val border = if (selected) accent else idleBorderColor
                    Surface(
                        onClick = { onSetAiProvider(provider) },
                        enabled = settings.aiEnabled,
                        shape = MaterialTheme.shapes.medium,
                        color = if (selected) {
                            cardInnerSurfaceColor(accent, 0.22f)
                        } else {
                            cardInnerSurfaceColor()
                        },
                        border = BorderStroke(if (selected) 1.6.dp else 1.dp, border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("settings_ai_provider_${provider.id}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = provider.title(language),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = provider.subtitle(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // OpenAI Key status banner (read-only status, configured via AI Studio Secrets)
        if (isChatGpt) {
            val keyColor = if (openAiKeyConfigured) visibleEmerald else visibleAmber
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = cardInnerSurfaceColor(keyColor),
                border = BorderStroke(1.dp, keyColor.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_openai_key_status"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Key,
                        contentDescription = null,
                        tint = keyColor,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (openAiKeyConfigured) {
                            tr(
                                language,
                                "کلید OPENAI_API_KEY از بخش Secrets متصل و آماده است ✓",
                                "OPENAI_API_KEY secret is configured and ready ✓",
                            )
                        } else {
                            tr(
                                language,
                                "برای فعال‌سازی ChatGPT، کلید OPENAI_API_KEY را در بخش Secrets پنل AI Studio ثبت کنید.",
                                "To use ChatGPT, set OPENAI_API_KEY in the AI Studio Secrets panel.",
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Model Selector (Contextual to active AI Provider)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Psychology,
                    contentDescription = null,
                    tint = visibleTeal,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = if (isChatGpt) {
                        tr(language, "انتخاب مدل ChatGPT (OpenAI):", "Select ChatGPT Model:")
                    } else {
                        tr(language, "انتخاب مدل هوش مصنوعی Gemini:", "Select Gemini Model:")
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            if (isChatGpt) {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    OpenAiModelPreset.entries.forEach { preset ->
                        val selected = settings.openAiModelPreset == preset
                        val border = if (selected) visibleEmerald else idleBorderColor
                        Surface(
                            onClick = { onSetOpenAiModelPreset(preset) },
                            enabled = settings.aiEnabled,
                            shape = MaterialTheme.shapes.medium,
                            color = if (selected) {
                                cardInnerSurfaceColor(visibleEmerald, 0.22f)
                            } else {
                                cardInnerSurfaceColor()
                            },
                            border = BorderStroke(if (selected) 1.6.dp else 1.dp, border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("settings_openai_model_${preset.id}"),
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
                                            color = if (selected) visibleEmerald else MaterialTheme.colorScheme.onSurface,
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = cardInnerSurfaceColor(),
                                            border = BorderStroke(0.8.dp, idleBorderColor),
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
                                        tint = visibleEmerald,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    AiModelPreset.entries.forEach { preset ->
                        val selected = settings.aiModelPreset == preset
                        val border = if (selected) visibleLapis else idleBorderColor
                        Surface(
                            onClick = { onSetAiModelPreset(preset) },
                            enabled = settings.aiEnabled,
                            shape = MaterialTheme.shapes.medium,
                            color = if (selected) {
                                cardInnerSurfaceColor(visibleLapis, 0.22f)
                            } else {
                                cardInnerSurfaceColor()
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
                                            color = if (selected) visibleLapis else MaterialTheme.colorScheme.onSurface,
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = cardInnerSurfaceColor(),
                                            border = BorderStroke(0.8.dp, idleBorderColor),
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
                                        tint = visibleLapis,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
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
                    tint = visibleTeal,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = tr(language, "سرعت و عمق پردازش (Thinking / Reasoning):", "Thinking Speed & Depth:"),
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
                        colors = cardFilterChipColors(if (darkCard) RoyalGoldTop else PersianTeal),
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

        // Response Length / Structure
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = trTone(
                    language,
                    "طول و ساختار پاسخ‌های $brandLabel:",
                    "قد و قواره پاسخ‌های $brandLabel:",
                    "$brandLabel Response Length & Detail:",
                ),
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
                        label = {
                            Text(
                                text = style.title(language),
                                maxLines = 1,
                                softWrap = false,
                            )
                        },
                        colors = cardFilterChipColors(if (darkCard) RoyalGoldTop else RoyalGold),
                        modifier = Modifier.testTag("settings_ai_style_${style.id}"),
                    )
                }
            }
        }

        // Speech Tone (لحن صحبت هوش مصنوعی)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.RecordVoiceOver,
                    contentDescription = null,
                    tint = visibleLapis,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = trTone(
                        language,
                        "تنظیمات لحن صحبت $brandLabel:",
                        "لحن حرف زدنِ $brandLabel (چطوری باهات بچته؟):",
                        "$brandLabel Speech Tone & Persona:",
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                AiSpeechTone.entries.forEach { tone ->
                    val selected = settings.aiSpeechTone == tone
                    val chipAccent = when (tone) {
                        AiSpeechTone.FORMAL -> visibleLapis
                        AiSpeechTone.CREATIVE -> visibleTeal
                        AiSpeechTone.EDUCATIONAL -> visibleEmerald
                        AiSpeechTone.FUNNY -> visibleGold
                        AiSpeechTone.LITTLE_GIRL -> visibleAmber
                        AiSpeechTone.LATI -> visibleRed
                        AiSpeechTone.GEN_Z_80S -> visibleTertiary
                    }
                    FilterChip(
                        selected = selected,
                        enabled = settings.aiEnabled,
                        onClick = { onSetAiSpeechTone(tone) },
                        label = {
                            Text(
                                text = tone.title(language),
                                maxLines = 1,
                                softWrap = false,
                            )
                        },
                        leadingIcon = if (selected) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        } else {
                            null
                        },
                        colors = cardFilterChipColors(if (darkCard) RoyalGoldTop else chipAccent),
                        modifier = Modifier.testTag("settings_ai_tone_${tone.id}"),
                    )
                }
            }
            val activeTone = settings.aiSpeechTone
            val previewAccent = when (activeTone) {
                AiSpeechTone.FORMAL -> visibleLapis
                AiSpeechTone.CREATIVE -> visibleTeal
                AiSpeechTone.EDUCATIONAL -> visibleEmerald
                AiSpeechTone.FUNNY -> visibleGold
                AiSpeechTone.LITTLE_GIRL -> visibleAmber
                AiSpeechTone.LATI -> visibleRed
                AiSpeechTone.GEN_Z_80S -> visibleTertiary
            }
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = cardInnerSurfaceColor(previewAccent),
                border = BorderStroke(1.dp, previewAccent.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_ai_tone_preview_card"),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = activeTone.subtitle(language),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = previewAccent,
                    )
                    Text(
                        text = "${tr(language, "نمونه لحن:", "Sample voice:")} «${activeTone.sample(language)}»",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        // Creativity Slider
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            val formattedTemp = formatDigits("%.1f".format(settings.aiCreativity), language)
            val creativityActiveColor = if (darkCard) RoyalGoldTop else visibleLapis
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
                    text = if (temperatureSupported) formattedTemp else tr(language, "خودکار", "Auto"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (temperatureSupported) visibleLapis else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Slider(
                value = settings.aiCreativity,
                onValueChange = onSetAiCreativity,
                enabled = settings.aiEnabled && temperatureSupported,
                valueRange = 0.2f..1.2f,
                steps = 9,
                colors = SliderDefaults.colors(
                    thumbColor = creativityActiveColor,
                    activeTrackColor = creativityActiveColor,
                    inactiveTrackColor = sliderInactiveTrack,
                ),
                modifier = Modifier.testTag("settings_ai_creativity_slider"),
            )
            if (temperatureSupported) {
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
            } else {
                Text(
                    text = tr(
                        language,
                        "مدل استدلالی o4-mini درجه خلاقیت ثابت دارد و به جای آن از تنظیم «سرعت و عمق پردازش» استفاده می‌کند.",
                        "o4-mini uses fixed temperature and applies the Thinking Speed & Depth preset instead.",
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Built-in Cloud AI Voice & Accent Studio (No Device Persian TTS Required)
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = cardInnerSurfaceColor(visibleTeal),
            border = BorderStroke(1.1.dp, visibleTeal.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_ai_tts_studio_card"),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = null,
                        tint = visibleTeal,
                        modifier = Modifier.size(19.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = trTone(
                                language,
                                "گوینده داخلی هوش مصنوعی (بدون نیاز به TTS گوشی)",
                                "گوینده داخلی خفن (حتی اگه گوشیت TTS فارسی نداره!)",
                                "Built-in AI Voice (No Device TTS Needed)",
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = visibleTeal,
                        )
                        Text(
                            text = tr(
                                language,
                                "پخش خودکار صدای فارسی و لهجه‌های انگلیسی مستقیماً با جمنای بدون وابستگی به تنظیمات TTS گوشی.",
                                "Synthesizes natural Persian & English voices directly in-app, even on phones missing Persian TTS.",
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Voice Language & Accent Selection
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = tr(language, "زبان و لهجه گوینده:", "Voice Language & Accent:"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        AiTtsLanguage.entries.forEach { ttsLang ->
                            val selected = settings.aiTtsLanguage == ttsLang
                            FilterChip(
                                selected = selected,
                                enabled = settings.aiEnabled,
                                onClick = { onSetAiTtsLanguage(ttsLang) },
                                label = {
                                    Text(
                                        text = ttsLang.title(language),
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                },
                                leadingIcon = if (selected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp),
                                        )
                                    }
                                } else {
                                    null
                                },
                                colors = cardFilterChipColors(if (darkCard) RoyalGoldTop else PersianTeal),
                                modifier = Modifier.testTag("settings_ai_tts_lang_${ttsLang.id}"),
                            )
                        }
                    }
                    Text(
                        text = settings.aiTtsLanguage.subtitle(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // Voice Gender Selection (Male vs Female)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = tr(language, "جنسیت صدای گوینده:", "Narrator Voice Gender:"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AiTtsGender.entries.forEach { gender ->
                            val selected = settings.aiTtsGender == gender
                            val accent = if (gender == AiTtsGender.FEMALE) visibleTeal else visibleLapis
                            val resolvedVoice = AiTtsController.resolveVoiceName(gender, settings.aiSpeechTone)
                            Surface(
                                onClick = { onSetAiTtsGender(gender) },
                                enabled = settings.aiEnabled,
                                shape = MaterialTheme.shapes.medium,
                                color = if (selected) {
                                    cardInnerSurfaceColor(accent, 0.24f)
                                } else {
                                    cardInnerSurfaceColor()
                                },
                                border = BorderStroke(
                                    if (selected) 1.5.dp else 1.dp,
                                    if (selected) accent else idleBorderColor,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("settings_ai_tts_gender_${gender.id}"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = gender.title(language),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = accent,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${gender.subtitle(language)} ($resolvedVoice)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }

                // Reading Speed Slider + Quick Presets
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val speedValue = settings.aiTtsSpeed.coerceIn(0.6f, 1.75f)
                    val speedPercentLabel = formatDigits("%.2fx".format(speedValue).replace(".00x", ".0x"), language)
                    val speedMoodLabel = when {
                        speedValue < 0.85f -> tr(language, "آرام و شمرده", "Slow & Clear")
                        speedValue > 1.25f -> tr(language, "تند و سریع", "Fast")
                        else -> tr(language, "سرعت عادی", "Normal")
                    }
                    val speedActiveColor = if (darkCard) RoyalGoldTop else visibleTeal
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = tr(language, "سرعت خواندن متن:", "Reading Speed:"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "$speedPercentLabel • $speedMoodLabel",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = visibleTeal,
                        )
                    }
                    Slider(
                        value = speedValue,
                        onValueChange = onSetAiTtsSpeed,
                        enabled = settings.aiEnabled,
                        valueRange = 0.6f..1.75f,
                        colors = SliderDefaults.colors(
                            thumbColor = speedActiveColor,
                            activeTrackColor = speedActiveColor,
                            inactiveTrackColor = sliderInactiveTrack,
                        ),
                        modifier = Modifier.testTag("settings_ai_tts_speed_slider"),
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        val speedPresets = listOf(
                            0.75f to tr(language, "۰.۷۵x آرام", "0.75x Slow"),
                            1.0f to tr(language, "۱.۰x عادی", "1.0x Normal"),
                            1.25f to tr(language, "۱.۲۵x تند", "1.25x Brisk"),
                            1.5f to tr(language, "۱.۵x سریع", "1.5x Fast"),
                        )
                        speedPresets.forEach { (presetSpeed, label) ->
                            val isSelected = kotlin.math.abs(speedValue - presetSpeed) < 0.06f
                            FilterChip(
                                selected = isSelected,
                                enabled = settings.aiEnabled,
                                onClick = { onSetAiTtsSpeed(presetSpeed) },
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                },
                                colors = cardFilterChipColors(if (darkCard) RoyalGoldTop else PersianTeal),
                                modifier = Modifier.testTag("settings_ai_tts_speed_${(presetSpeed * 100).toInt()}"),
                            )
                        }
                    }
                }

                // Line Reading Flow: Pause After Each Line vs Continuous
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = tr(language, "نحوه خواندن خط‌های متن:", "Line Reading Flow:"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val lineFlowOptions = listOf(
                            Triple(
                                true,
                                tr(language, "وقفه بعد از هر خط", "Pause Per Line"),
                                tr(language, "بعد از خواندن هر خط مکث کوتاه می‌کند", "Brief pause after reading each line"),
                            ),
                            Triple(
                                false,
                                tr(language, "پشت سر هم (پیوسته)", "Continuous Flow"),
                                tr(language, "بدون مکث و پشت سر هم می‌خواند", "Reads continuously without line pauses"),
                            ),
                        )
                        lineFlowOptions.forEach { (pauseOption, titleText, subtitleText) ->
                            val selected = settings.aiTtsPauseBetweenLines == pauseOption
                            val accent = if (pauseOption) visibleTeal else visibleLapis
                            Surface(
                                onClick = { onSetAiTtsPauseBetweenLines(pauseOption) },
                                enabled = settings.aiEnabled,
                                shape = MaterialTheme.shapes.medium,
                                color = if (selected) {
                                    cardInnerSurfaceColor(accent, 0.24f)
                                } else {
                                    cardInnerSurfaceColor()
                                },
                                border = BorderStroke(
                                    if (selected) 1.5.dp else 1.dp,
                                    if (selected) accent else idleBorderColor,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag(
                                        if (pauseOption) "settings_ai_tts_flow_pause" else "settings_ai_tts_flow_continuous",
                                    ),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = titleText,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = accent,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                    Text(
                                        text = subtitleText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }

                // Live Test Voice Preview Button
                if (ttsController != null) {
                    val previewId = "settings_tts_preview"
                    val isSpeakingPreview = ttsController.isSpeakingId(previewId)
                    val isSynthesizingPreview = ttsController.isSynthesizingId(previewId)
                    val isActivePreview = isSpeakingPreview || isSynthesizingPreview
                    val previewColor = if (isSpeakingPreview) visibleRed else visibleTeal

                    OutlinedButton(
                        onClick = {
                            ttsController.toggleSpeak(
                                utteranceId = previewId,
                                rawText = settings.aiTtsLanguage.sampleTestPhrase,
                                appLanguage = language,
                                ttsLanguage = settings.aiTtsLanguage,
                                ttsGender = settings.aiTtsGender,
                                speechTone = settings.aiSpeechTone,
                                speed = settings.aiTtsSpeed,
                                pauseBetweenLines = settings.aiTtsPauseBetweenLines,
                            )
                        },
                        enabled = settings.aiEnabled,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.1.dp,
                            if (isActivePreview) visibleRed.copy(alpha = 0.72f) else visibleTeal.copy(alpha = 0.65f),
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("settings_ai_tts_test_button"),
                    ) {
                        if (isSynthesizingPreview) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = visibleTeal,
                                modifier = Modifier.size(16.dp),
                            )
                        } else {
                            Icon(
                                imageVector = if (isSpeakingPreview) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = previewColor,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                isSynthesizingPreview -> tr(language, "در حال ساخت صدای گوینده...", "Preparing AI voice preview...")
                                isSpeakingPreview -> tr(language, "توقف پخش نمونه", "Stop Voice Preview")
                                else -> tr(
                                    language,
                                    "تست صدای ${settings.aiTtsLanguage.title(language)} (${settings.aiTtsGender.title(language)})",
                                    "Test ${settings.aiTtsLanguage.title(language)} (${settings.aiTtsGender.title(language)})",
                                )
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = previewColor,
                        )
                    }

                    val ttsStatusMsg = ttsController.statusMessage
                    if (!ttsStatusMsg.isNullOrBlank()) {
                        Text(
                            text = ttsStatusMsg,
                            style = MaterialTheme.typography.labelSmall,
                            color = visibleRed,
                        )
                    }
                }

                // Auto Read-Aloud Switch
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = cardInnerSurfaceColor(),
                    border = BorderStroke(1.dp, idleBorderColor),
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
                            tint = visibleTeal,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(language, "روخوانی خودکار پاسخ‌های $brandLabel", "Auto Read-Aloud $brandLabel Replies"),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = tr(
                                    language,
                                    "پس از تکمیل هر پاسخ، متن به‌صورت خودکار با گوینده داخلی خوانده شود",
                                    "Automatically read new AI responses aloud using the built-in voice",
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
