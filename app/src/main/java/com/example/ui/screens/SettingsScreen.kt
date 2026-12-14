package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.GppBad
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.AiTtsController
import com.example.ai.GeminiTextAssistUiState
import com.example.model.AiModelPreset
import com.example.model.AiProvider
import com.example.model.AiResponseStyle
import com.example.model.AiSpeechTone
import com.example.model.AiThinkingPreset
import com.example.model.AiTtsGender
import com.example.model.AiTtsLanguage
import com.example.model.AnimationLevel
import com.example.model.AppColorPalette
import com.example.model.AppCornerStyle
import com.example.model.AppFontPreset
import com.example.model.AppLanguage
import com.example.model.AppSpeedPreset
import com.example.model.AppStats
import com.example.model.BackgroundAtmosphere
import com.example.model.BotDifficulty
import com.example.model.FontScalePreset
import com.example.model.GameSettings
import com.example.model.GraphicsQuality
import com.example.model.LetterPickMode
import com.example.model.MusicTrack
import com.example.model.OpenAiModelPreset
import com.example.model.AppCardStyle
import com.example.model.PlayerAnalyticsState
import com.example.model.SoundEffectPack
import com.example.model.ThemeMode
import com.example.network.VpnStatusInfo
import com.example.network.rememberVpnStatus
import com.example.ui.components.AiCustomizationCard
import com.example.ui.components.AppShareSettingsCard
import com.example.ui.components.AppearanceCustomizationCard
import com.example.ui.components.AudioAndHapticsCard
import com.example.ui.components.GameplayRulesCard
import com.example.ui.components.GeminiTextAssistCard
import com.example.ui.components.LanguageAndBehaviorCard
import com.example.ui.components.PerformanceBatteryAndMotionCard
import com.example.ui.components.SectionInfoBadgeButton
import com.example.ui.components.SettingsPolyglotEngineCard
import com.example.ui.components.SettingsResetCard
import com.example.ui.components.TypographyCustomizationCard
import com.example.ui.components.cardFilterChipColors
import com.example.ui.localization.currentAiBrand
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.formatDuration
import com.example.ui.localization.shortBrand
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.theme.EmeraldPlay
import com.example.ui.theme.LapisBlue
import com.example.ui.theme.ScoreZeroRed

private enum class SettingsCategoryFilter(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val icon: ImageVector,
) {
    ALL("all", "همه بخش‌ها", "All", Icons.Rounded.Apps),
    AI("ai", "هوش مصنوعی", "AI Studio", Icons.Rounded.AutoAwesome),
    APPEARANCE("appearance", "ظاهر و فونت", "Look & Font", Icons.Rounded.Palette),
    AUDIO("audio", "صدا و لرزش", "Audio & Haptics", Icons.Rounded.LibraryMusic),
    PERFORMANCE("performance", "سرعت و باتری", "Speed & Battery", Icons.Rounded.BatterySaver),
    GAMEPLAY("gameplay", "قوانین و زبان", "Rules & App", Icons.Rounded.Tune),
    DATA("data", "اشتراک و بازنشانی", "Share & Reset", Icons.Rounded.FolderShared),
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun SettingsScreen(
    settings: GameSettings,
    stats: AppStats,
    analytics: PlayerAnalyticsState = PlayerAnalyticsState(),
    onSetSoundEnabled: (Boolean) -> Unit,
    onSetSoundEffectPack: (SoundEffectPack) -> Unit = {},
    onTestSoundTap: () -> Unit = {},
    onTestSoundTick: () -> Unit = {},
    onTestSoundStart: () -> Unit = {},
    onTestSoundStop: () -> Unit = {},
    onTestSoundVictory: () -> Unit = {},
    onTestSoundDefeat: () -> Unit = {},
    onSetMusicEnabled: (Boolean) -> Unit = {},
    onSetMusicTrack: (MusicTrack) -> Unit = {},
    onSetLanguage: (AppLanguage) -> Unit = {},
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetColorPalette: (AppColorPalette) -> Unit = {},
    onSetCustomColors: (Long, Long) -> Unit = { _, _ -> },
    onSetCornerStyle: (AppCornerStyle) -> Unit = {},
    onSetCardStyle: (AppCardStyle) -> Unit = {},
    onSetFontPreset: (AppFontPreset) -> Unit = {},
    onPickCustomFont: (Uri) -> Unit = {},
    onClearCustomFont: () -> Unit = {},
    onSetFontScalePreset: (FontScalePreset) -> Unit = {},
    onSetMusicVolume: (Float) -> Unit = {},
    onPreviewMusicVolume: (Float) -> Unit = onSetMusicVolume,
    onSetSfxVolume: (Float) -> Unit = {},
    onPreviewSfxVolume: (Float) -> Unit = onSetSfxVolume,
    onSetHapticsEnabled: (Boolean) -> Unit = {},
    onSetKeepScreenOn: (Boolean) -> Unit = {},
    onSetReduceAnimations: (Boolean) -> Unit = {},
    onSetConfirmBeforeStop: (Boolean) -> Unit = {},
    onSetPlayPassiveMode: (Boolean) -> Unit = {},
    onSetAppSpeedPreset: (AppSpeedPreset) -> Unit = {},
    onSetAnimationLevel: (AnimationLevel) -> Unit = {},
    onSetGraphicsQuality: (GraphicsQuality) -> Unit = {},
    onSetBatterySaverEnabled: (Boolean) -> Unit = {},
    onSetEnable3dSurfaces: (Boolean) -> Unit = {},
    onSetBackgroundAtmosphere: (BackgroundAtmosphere) -> Unit = {},
    onResetCustomizationDefaults: () -> Unit = {},
    onSetTimerSeconds: (Int) -> Unit,
    onSetRoundsCount: (Int) -> Unit = {},
    onSetBotDifficulty: (BotDifficulty) -> Unit,
    onSetAiBotSmartnessLevel: (Int) -> Unit = {},
    onSetAiBotSpeedLevel: (Int) -> Unit = {},
    onSetLetterPickMode: (LetterPickMode) -> Unit = {},
    onSetManualLetter: (String) -> Unit = {},
    onSetManualSecondaryLetter: (String) -> Unit = {},
    onToggleLetter: (String) -> Unit = {},
    onSelectAllLetters: () -> Unit = {},
    onSelectPopularLetters: () -> Unit = {},
    onResetStats: () -> Unit,
    onShowMessage: (String) -> Unit = {},
    geminiReportCoachState: GeminiTextAssistUiState = GeminiTextAssistUiState.Idle,
    onAnalyzeReportWithGemini: () -> Unit = {},
    onClearGeminiReportCoach: () -> Unit = {},
    geminiSettingsState: GeminiTextAssistUiState = GeminiTextAssistUiState.Idle,
    onAskGeminiSettings: (String) -> Unit = {},
    onClearGeminiSettings: () -> Unit = {},
    onSetAiEnabled: (Boolean) -> Unit = {},
    onSetAiProvider: (AiProvider) -> Unit = {},
    onSetAiModelPreset: (AiModelPreset) -> Unit = {},
    onSetOpenAiModelPreset: (OpenAiModelPreset) -> Unit = {},
    onSetAiThinkingPreset: (AiThinkingPreset) -> Unit = {},
    onSetAiResponseStyle: (AiResponseStyle) -> Unit = {},
    onSetAiSpeechTone: (AiSpeechTone) -> Unit = {},
    onSetAiCreativity: (Float) -> Unit = {},
    onSetAiAutoReadAloud: (Boolean) -> Unit = {},
    onSetAiTtsLanguage: (AiTtsLanguage) -> Unit = {},
    onSetAiTtsGender: (AiTtsGender) -> Unit = {},
    onSetAiTtsSpeed: (Float) -> Unit = {},
    onSetAiTtsPauseBetweenLines: (Boolean) -> Unit = {},
    onResetAiSettingsDefaults: () -> Unit = {},
    ttsController: AiTtsController? = null,
    modifier: Modifier = Modifier,
) {
    val lang = currentAppLanguage()
    val aiBrand = currentAiBrand()
    val scrollState = rememberScrollState()
    val (vpnStatus, refreshVpnStatus) = rememberVpnStatus()

    var selectedFilter by rememberSaveable { mutableStateOf(SettingsCategoryFilter.ALL) }

    // All accordion cards start collapsed in ALL view so there is minimal scrolling and clean scanning.
    var aiExpanded by rememberSaveable { mutableStateOf(false) }
    var appearanceExpanded by rememberSaveable { mutableStateOf(false) }
    var fontExpanded by rememberSaveable { mutableStateOf(false) }
    var audioExpanded by rememberSaveable { mutableStateOf(false) }
    var performanceExpanded by rememberSaveable { mutableStateOf(false) }
    var behaviorExpanded by rememberSaveable { mutableStateOf(false) }
    var rulesExpanded by rememberSaveable { mutableStateOf(false) }
    var polyglotExpanded by rememberSaveable { mutableStateOf(false) }
    var resetExpanded by rememberSaveable { mutableStateOf(false) }

    fun selectFilter(filter: SettingsCategoryFilter) {
        selectedFilter = filter
        when (filter) {
            SettingsCategoryFilter.ALL -> Unit
            SettingsCategoryFilter.AI -> {
                aiExpanded = true
            }
            SettingsCategoryFilter.APPEARANCE -> {
                appearanceExpanded = true
                fontExpanded = true
            }
            SettingsCategoryFilter.AUDIO -> {
                audioExpanded = true
            }
            SettingsCategoryFilter.PERFORMANCE -> {
                performanceExpanded = true
            }
            SettingsCategoryFilter.GAMEPLAY -> {
                rulesExpanded = true
                behaviorExpanded = true
            }
            SettingsCategoryFilter.DATA -> {
                polyglotExpanded = true
                resetExpanded = true
            }
        }
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("settings_screen"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Compact Studio Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(46.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr(lang, "استودیو تنظیمات و شخصی‌سازی", "Settings & Personalization"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = tr(
                            lang,
                            "هوش مصنوعی، تم و کادرها، فونت دلخواه، صدا و افکت، سرعت/باتری، قوانین، حالت منفعل گوگل‌پلی، هسته چندزبانه (Java/JS/Python/C++) و اشتراک بازار/پلی",
                            "AI studio, 3D cards, fonts, music/SFX, speed/battery, rules, Play-passive isolation, polyglot engine (Java/JS/Python/C++) & safe share",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                SectionInfoBadgeButton(
                    infoTitle = tr(lang, "استودیو تنظیمات برنامه", "Settings & Customization Studio"),
                    infoBody = tr(
                        lang,
                        "در این تب تمام تنظیمات هوش مصنوعی (Gemini/ChatGPT)، ظاهر و کادرها، فونت فارسی و انگلیسی، موزیک و افکت‌ها، عملکرد و باتری، قوانین دورها، اشتراک‌گذاری ایمن APK/XAPK/ZIP با حالت منفعل گوگل‌پلی و عیب‌یابی موتورهای ۵‌زبانه (کاتلین، جاوا، جاوا اسکریپت، پایتون و C/C++) قابل کنترل است. هر کارت یک دکمه آبی (i) در گوشه برای توضیح دقیق دارد.",
                        "Configure AI providers, colors & 3D cards, custom fonts, audio sliders, speed/battery, match rules, Play-passive safe sharing, and live diagnostics for the 5-language Polyglot engine (Kotlin, Java, JS, Python & C/C++). Every card includes a corner (i) help button.",
                    ),
                    testTagName = "settings_header_info_btn",
                )
            }

            // Quick Personalization Overview Strip + Corner Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    SettingsOverviewStrip(
                        settings = settings,
                        vpnStatus = vpnStatus,
                        language = lang,
                        onJumpToFilter = ::selectFilter,
                    )
                }
                SectionInfoBadgeButton(
                    infoTitle = tr(lang, "نوار وضعیت سریع تنظیمات", "Quick Settings Status Strip"),
                    infoBody = tr(
                        lang,
                        "این قرص‌های وضعیت خلاصه وضعیت فعلی AI، تم، فونت، ولوم موزیک و افکت، سرعت/باتری، قوانین و حالت منفعل گوگل‌پلی را نشان می‌دهند. با لمس هر قرص مستقیماً به همان بخش می‌روید.",
                        "These live pills summarize AI, theme, font, music/SFX volumes, speed/battery, rules, and Play-Passive status. Tap any pill to jump straight to that section.",
                    ),
                    testTagName = "settings_overview_info_btn",
                    badgeSize = 23.dp,
                )
            }

            // Horizontal Category Filter Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .testTag("settings_filter_bar"),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SettingsCategoryFilter.entries.forEach { category ->
                    val selected = selectedFilter == category
                    FilterChip(
                        selected = selected,
                        onClick = { selectFilter(category) },
                        leadingIcon = {
                            Icon(
                                imageVector = category.icon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        label = {
                            Text(
                                text = tr(lang, category.titleFa, category.titleEn),
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            )
                        },
                        colors = cardFilterChipColors(),
                        modifier = Modifier.testTag("settings_filter_${category.id}"),
                    )
                }
            }

            // Smart Settings Advisor Card
            GeminiTextAssistCard(
                title = tr(lang, "مشاور هوشمند تنظیمات $aiBrand", "$aiBrand Settings Advisor"),
                subtitle = tr(
                    lang,
                    "پیشنهاد بهترین زمان، سختی، حروف و ظاهر بر اساس تنظیمات و سطح شما",
                    "Personalized timer, difficulty, letter pool & UI recommendations",
                ),
                primaryButtonLabel = tr(lang, "مشورت با $aiBrand", "Ask $aiBrand"),
                state = geminiSettingsState,
                utteranceId = "settings_advisor",
                testTagPrefix = "settings_gemini",
                onRun = onAskGeminiSettings,
                onClear = onClearGeminiSettings,
                quickPrompts = listOf(
                    tr(lang, "بهترین تنظیمات برای من چیست؟", "Best setup for my skill?"),
                    tr(lang, "پیشنهاد زمان و سختی مناسب", "Timer & bot difficulty advice"),
                    tr(lang, "تنظیمات عالی برای بازی گروهی", "Best group multiplayer rules"),
                ),
                showQuestionInput = true,
                inputPlaceholder = tr(lang, "سوال درباره تنظیمات بپرسید...", "Ask about rules, fonts or audio..."),
                ttsController = ttsController,
            )

            // Category 0: AI Provider, Models & VPN Status
            if (selectedFilter == SettingsCategoryFilter.ALL || selectedFilter == SettingsCategoryFilter.AI) {
                AiCustomizationCard(
                    settings = settings,
                    language = lang,
                    vpnStatus = vpnStatus,
                    expanded = aiExpanded,
                    onToggle = { aiExpanded = !aiExpanded },
                    onRefreshVpn = refreshVpnStatus,
                    onSetAiEnabled = onSetAiEnabled,
                    onSetAiProvider = onSetAiProvider,
                    onSetAiModelPreset = onSetAiModelPreset,
                    onSetOpenAiModelPreset = onSetOpenAiModelPreset,
                    onSetAiThinkingPreset = onSetAiThinkingPreset,
                    onSetAiResponseStyle = onSetAiResponseStyle,
                    onSetAiSpeechTone = onSetAiSpeechTone,
                    onSetAiCreativity = onSetAiCreativity,
                    onSetAiAutoReadAloud = onSetAiAutoReadAloud,
                    onSetAiTtsLanguage = onSetAiTtsLanguage,
                    onSetAiTtsGender = onSetAiTtsGender,
                    onSetAiTtsSpeed = onSetAiTtsSpeed,
                    onSetAiTtsPauseBetweenLines = onSetAiTtsPauseBetweenLines,
                    ttsController = ttsController,
                    onResetAiDefaults = onResetAiSettingsDefaults,
                )
            }

            // Category 1: Appearance & Fonts
            if (selectedFilter == SettingsCategoryFilter.ALL || selectedFilter == SettingsCategoryFilter.APPEARANCE) {
                AppearanceCustomizationCard(
                    settings = settings,
                    language = lang,
                    expanded = appearanceExpanded,
                    onToggle = { appearanceExpanded = !appearanceExpanded },
                    onSetThemeMode = onSetThemeMode,
                    onSetColorPalette = onSetColorPalette,
                    onSetCustomColors = onSetCustomColors,
                    onSetCornerStyle = onSetCornerStyle,
                    onSetCardStyle = onSetCardStyle,
                )

                TypographyCustomizationCard(
                    settings = settings,
                    language = lang,
                    expanded = fontExpanded,
                    onToggle = { fontExpanded = !fontExpanded },
                    onSetFontPreset = onSetFontPreset,
                    onPickCustomFont = onPickCustomFont,
                    onClearCustomFont = onClearCustomFont,
                    onSetFontScalePreset = onSetFontScalePreset,
                )
            }

            // Category 2: Audio & Haptics
            if (selectedFilter == SettingsCategoryFilter.ALL || selectedFilter == SettingsCategoryFilter.AUDIO) {
                AudioAndHapticsCard(
                    settings = settings,
                    language = lang,
                    expanded = audioExpanded,
                    onToggle = { audioExpanded = !audioExpanded },
                    onSetMusicEnabled = onSetMusicEnabled,
                    onSetMusicVolume = onSetMusicVolume,
                    onPreviewMusicVolume = onPreviewMusicVolume,
                    onSetMusicTrack = onSetMusicTrack,
                    onSetSoundEnabled = onSetSoundEnabled,
                    onSetSfxVolume = onSetSfxVolume,
                    onPreviewSfxVolume = onPreviewSfxVolume,
                    onSetSoundEffectPack = onSetSoundEffectPack,
                    onSetHapticsEnabled = onSetHapticsEnabled,
                    onTestSoundTap = onTestSoundTap,
                    onTestSoundTick = onTestSoundTick,
                    onTestSoundStart = onTestSoundStart,
                    onTestSoundStop = onTestSoundStop,
                    onTestSoundVictory = onTestSoundVictory,
                    onTestSoundDefeat = onTestSoundDefeat,
                )
            }

            // Category 3: Performance, Speed, Motion, 3D & Battery
            if (selectedFilter == SettingsCategoryFilter.ALL || selectedFilter == SettingsCategoryFilter.PERFORMANCE) {
                PerformanceBatteryAndMotionCard(
                    settings = settings,
                    language = lang,
                    expanded = performanceExpanded,
                    onToggle = { performanceExpanded = !performanceExpanded },
                    onSetAppSpeedPreset = onSetAppSpeedPreset,
                    onSetAnimationLevel = onSetAnimationLevel,
                    onSetReduceAnimations = onSetReduceAnimations,
                    onSetEnable3dSurfaces = onSetEnable3dSurfaces,
                    onSetGraphicsQuality = onSetGraphicsQuality,
                    onSetBatterySaverEnabled = onSetBatterySaverEnabled,
                    onSetBackgroundAtmosphere = onSetBackgroundAtmosphere,
                )
            }

            // Category 4: Language, Behavior & Gameplay Rules
            if (selectedFilter == SettingsCategoryFilter.ALL || selectedFilter == SettingsCategoryFilter.GAMEPLAY) {
                LanguageAndBehaviorCard(
                    settings = settings,
                    language = lang,
                    expanded = behaviorExpanded,
                    onToggle = { behaviorExpanded = !behaviorExpanded },
                    onSetLanguage = onSetLanguage,
                    onSetKeepScreenOn = onSetKeepScreenOn,
                    onSetConfirmBeforeStop = onSetConfirmBeforeStop,
                )

                GameplayRulesCard(
                    settings = settings,
                    language = lang,
                    expanded = rulesExpanded,
                    onToggle = { rulesExpanded = !rulesExpanded },
                    onSetTimerSeconds = onSetTimerSeconds,
                    onSetBotDifficulty = onSetBotDifficulty,
                    onSetLetterPickMode = onSetLetterPickMode,
                    onSetRoundsCount = onSetRoundsCount,
                    onToggleLetter = onToggleLetter,
                    onSetManualLetter = onSetManualLetter,
                    onSetManualSecondaryLetter = onSetManualSecondaryLetter,
                    onSelectAllLetters = onSelectAllLetters,
                    onSelectPopularLetters = onSelectPopularLetters,
                    onSetAiBotSmartnessLevel = onSetAiBotSmartnessLevel,
                    onSetAiBotSpeedLevel = onSetAiBotSpeedLevel,
                )
            }

            // Category 4: App Share, Polyglot Architecture & Settings/Stats Reset
            if (selectedFilter == SettingsCategoryFilter.ALL || selectedFilter == SettingsCategoryFilter.DATA) {
                AppShareSettingsCard(
                    language = lang,
                    playPassiveMode = settings.playPassiveMode,
                    onSetPlayPassiveMode = onSetPlayPassiveMode,
                    onShowMessage = onShowMessage,
                )

                SettingsPolyglotEngineCard(
                    language = lang,
                    expanded = polyglotExpanded,
                    onToggle = { polyglotExpanded = !polyglotExpanded },
                    onShowMessage = onShowMessage,
                )

                SettingsResetCard(
                    language = lang,
                    expanded = resetExpanded,
                    onToggle = { resetExpanded = !resetExpanded },
                    onResetStats = onResetStats,
                    onResetCustomizationDefaults = onResetCustomizationDefaults,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SettingsOverviewStrip(
    settings: GameSettings,
    vpnStatus: VpnStatusInfo,
    language: AppLanguage,
    onJumpToFilter: (SettingsCategoryFilter) -> Unit,
) {
    val activeFont = if (settings.fontPreset == AppFontPreset.CUSTOM_FILE && settings.customFontName.isNotBlank()) {
        settings.customFontName
    } else {
        settings.fontPreset.title(language)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val activeModelTitle = if (settings.aiProvider == AiProvider.CHATGPT) {
            settings.openAiModelPreset.title(language)
        } else {
            settings.aiModelPreset.title(language)
        }
        OverviewPill(
            icon = if (vpnStatus.isConnected) Icons.Rounded.VpnKey else Icons.Rounded.GppBad,
            label = if (!vpnStatus.isConnected) {
                tr(language, "VPN خاموش!", "VPN OFF!")
            } else if (settings.aiEnabled) {
                "${settings.aiProvider.shortBrand(language)}: $activeModelTitle • ${settings.aiSpeechTone.title(language)}"
            } else {
                tr(language, "AI خاموش", "AI Off")
            },
            accent = if (vpnStatus.isConnected) LapisBlue else ScoreZeroRed,
            onClick = { onJumpToFilter(SettingsCategoryFilter.AI) },
        )
        OverviewPill(
            icon = Icons.Rounded.Palette,
            label = settings.colorPalette.title(language),
            accent = MaterialTheme.colorScheme.primary,
            onClick = { onJumpToFilter(SettingsCategoryFilter.APPEARANCE) },
        )
        OverviewPill(
            icon = Icons.Rounded.FontDownload,
            label = activeFont,
            accent = MaterialTheme.colorScheme.secondary,
            onClick = { onJumpToFilter(SettingsCategoryFilter.APPEARANCE) },
        )
        val musicPct = kotlin.math.round(settings.musicVolume * 100f).toInt()
        val sfxPct = kotlin.math.round(settings.sfxVolume * 100f).toInt()
        val audioPillText = buildString {
            append(
                if (settings.musicEnabled) {
                    tr(language, "موزیک ${com.example.ui.localization.formatNum(musicPct)}٪", "Music $musicPct%")
                } else {
                    tr(language, "موزیک خاموش", "Music Off")
                },
            )
            append(" • ")
            append(
                if (settings.soundEnabled) {
                    tr(language, "افکت ${com.example.ui.localization.formatNum(sfxPct)}٪", "SFX $sfxPct%")
                } else {
                    tr(language, "افکت خاموش", "SFX Off")
                },
            )
        }
        OverviewPill(
            icon = Icons.AutoMirrored.Rounded.VolumeUp,
            label = audioPillText,
            accent = com.example.ui.components.cardSurfaceAccent(LapisBlue),
            onClick = { onJumpToFilter(SettingsCategoryFilter.AUDIO) },
        )
        OverviewPill(
            icon = Icons.Rounded.BatterySaver,
            label = buildString {
                append(tr(language, settings.appSpeedPreset.titleFa, settings.appSpeedPreset.titleEn))
                if (settings.batterySaverEnabled) {
                    append(" • ")
                    append(tr(language, "باتری", "Saver"))
                }
            },
            accent = com.example.ui.components.cardSurfaceAccent(LapisBlue),
            onClick = { onJumpToFilter(SettingsCategoryFilter.PERFORMANCE) },
        )
        OverviewPill(
            icon = Icons.Rounded.Tune,
            label = "${formatDuration(settings.timerSeconds, language)} • ${settings.botDifficulty.title(language)}",
            accent = com.example.ui.components.cardSurfaceAccent(EmeraldPlay),
            onClick = { onJumpToFilter(SettingsCategoryFilter.GAMEPLAY) },
        )
        OverviewPill(
            icon = Icons.Rounded.Security,
            label = if (settings.playPassiveMode) {
                tr(language, "مستقل از گوگل‌پلی", "Play-Passive")
            } else {
                tr(language, "همگام‌سازی خودکار Play", "Auto Play Sync")
            },
            accent = com.example.ui.components.cardSurfaceAccent(if (settings.playPassiveMode) EmeraldPlay else LapisBlue),
            onClick = { onJumpToFilter(SettingsCategoryFilter.DATA) },
        )
    }
}

@Composable
private fun OverviewPill(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
) {
    val pillAccent = com.example.ui.components.cardSurfaceAccent(accent)
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, pillAccent.copy(alpha = 0.48f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = pillAccent,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
