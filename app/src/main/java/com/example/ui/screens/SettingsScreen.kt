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
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import com.example.model.AppColorPalette
import com.example.model.AppCornerStyle
import com.example.model.AppFontPreset
import com.example.model.AppLanguage
import com.example.model.AppStats
import com.example.model.BotDifficulty
import com.example.model.FontScalePreset
import com.example.model.GameSettings
import com.example.model.LetterPickMode
import com.example.model.MusicTrack
import com.example.model.PlayerAnalyticsState
import com.example.model.SoundEffectPack
import com.example.model.ThemeMode
import com.example.ui.components.AppShareSettingsCard
import com.example.ui.components.AppearanceCustomizationCard
import com.example.ui.components.AudioAndHapticsCard
import com.example.ui.components.GameplayRulesCard
import com.example.ui.components.LanguageAndBehaviorCard
import com.example.ui.components.PlayerReportCard
import com.example.ui.components.SettingsResetCard
import com.example.ui.components.TypographyCustomizationCard
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.formatDuration
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.theme.EmeraldPlay
import com.example.ui.theme.LapisBlue

private enum class SettingsCategoryFilter(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val icon: ImageVector,
) {
    ALL("all", "همه بخش‌ها", "All", Icons.Rounded.Apps),
    APPEARANCE("appearance", "ظاهر و فونت", "Look & Font", Icons.Rounded.Palette),
    AUDIO("audio", "صدا و لرزش", "Audio & Haptics", Icons.Rounded.LibraryMusic),
    GAMEPLAY("gameplay", "قوانین و زبان", "Rules & App", Icons.Rounded.Tune),
    REPORT("report", "آمار و کارنامه", "Player Report", Icons.Rounded.Analytics),
    DATA("data", "اشتراک و بازنشانی", "Share & Reset", Icons.Rounded.FolderShared),
}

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
    onSetCornerStyle: (AppCornerStyle) -> Unit = {},
    onSetFontPreset: (AppFontPreset) -> Unit = {},
    onPickCustomFont: (Uri) -> Unit = {},
    onClearCustomFont: () -> Unit = {},
    onSetFontScalePreset: (FontScalePreset) -> Unit = {},
    onSetMusicVolume: (Float) -> Unit = {},
    onSetSfxVolume: (Float) -> Unit = {},
    onSetHapticsEnabled: (Boolean) -> Unit = {},
    onSetKeepScreenOn: (Boolean) -> Unit = {},
    onSetReduceAnimations: (Boolean) -> Unit = {},
    onSetConfirmBeforeStop: (Boolean) -> Unit = {},
    onResetCustomizationDefaults: () -> Unit = {},
    onSetTimerSeconds: (Int) -> Unit,
    onSetRoundsCount: (Int) -> Unit = {},
    onSetBotDifficulty: (BotDifficulty) -> Unit,
    onSetLetterPickMode: (LetterPickMode) -> Unit = {},
    onSetManualLetter: (String) -> Unit = {},
    onSetManualSecondaryLetter: (String) -> Unit = {},
    onToggleLetter: (String) -> Unit = {},
    onSelectAllLetters: () -> Unit = {},
    onSelectPopularLetters: () -> Unit = {},
    onResetStats: () -> Unit,
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val lang = currentAppLanguage()
    val scrollState = rememberScrollState()

    var selectedFilter by rememberSaveable { mutableStateOf(SettingsCategoryFilter.ALL) }

    // All accordion cards start collapsed in ALL view so there is minimal scrolling and clean scanning.
    var appearanceExpanded by rememberSaveable { mutableStateOf(false) }
    var fontExpanded by rememberSaveable { mutableStateOf(false) }
    var audioExpanded by rememberSaveable { mutableStateOf(false) }
    var behaviorExpanded by rememberSaveable { mutableStateOf(false) }
    var rulesExpanded by rememberSaveable { mutableStateOf(false) }
    var statsExpanded by rememberSaveable { mutableStateOf(false) }
    var resetExpanded by rememberSaveable { mutableStateOf(false) }

    fun selectFilter(filter: SettingsCategoryFilter) {
        selectedFilter = filter
        when (filter) {
            SettingsCategoryFilter.ALL -> Unit
            SettingsCategoryFilter.APPEARANCE -> {
                appearanceExpanded = true
                fontExpanded = true
            }
            SettingsCategoryFilter.AUDIO -> {
                audioExpanded = true
            }
            SettingsCategoryFilter.GAMEPLAY -> {
                rulesExpanded = true
                behaviorExpanded = true
            }
            SettingsCategoryFilter.REPORT -> {
                statsExpanded = true
            }
            SettingsCategoryFilter.DATA -> {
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
                            "ظاهر، فونت دلخواه، صدا، قوانین مسابقه و اشتراک‌گذاری به صورت دسته‌بندی‌شده",
                            "Organized themes, custom fonts, audio, rules & sharing",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Quick Personalization Overview Strip
            SettingsOverviewStrip(
                settings = settings,
                language = lang,
                onJumpToFilter = ::selectFilter,
            )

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
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier.testTag("settings_filter_${category.id}"),
                    )
                }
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
                    onSetCornerStyle = onSetCornerStyle,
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
                    onSetMusicTrack = onSetMusicTrack,
                    onSetSoundEnabled = onSetSoundEnabled,
                    onSetSfxVolume = onSetSfxVolume,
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

            // Category 3: Language, Behavior & Gameplay Rules
            if (selectedFilter == SettingsCategoryFilter.ALL || selectedFilter == SettingsCategoryFilter.GAMEPLAY) {
                LanguageAndBehaviorCard(
                    settings = settings,
                    language = lang,
                    expanded = behaviorExpanded,
                    onToggle = { behaviorExpanded = !behaviorExpanded },
                    onSetLanguage = onSetLanguage,
                    onSetKeepScreenOn = onSetKeepScreenOn,
                    onSetConfirmBeforeStop = onSetConfirmBeforeStop,
                    onSetReduceAnimations = onSetReduceAnimations,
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
                )
            }

            // Category 4: Player Analytics & Behavioral Report Card (Separate from Reset)
            if (selectedFilter == SettingsCategoryFilter.ALL || selectedFilter == SettingsCategoryFilter.REPORT) {
                PlayerReportCard(
                    stats = stats,
                    analytics = analytics,
                    language = lang,
                    expanded = statsExpanded,
                    onToggle = { statsExpanded = !statsExpanded },
                )
            }

            // Category 5: App Share & Settings/Stats Reset (Separate Reset Card)
            if (selectedFilter == SettingsCategoryFilter.ALL || selectedFilter == SettingsCategoryFilter.DATA) {
                AppShareSettingsCard(
                    language = lang,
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
        OverviewPill(
            icon = Icons.AutoMirrored.Rounded.VolumeUp,
            label = if (settings.musicEnabled || settings.soundEnabled) {
                tr(language, "صدا روشن", "Audio On")
            } else {
                tr(language, "بی‌صدا", "Muted")
            },
            accent = LapisBlue,
            onClick = { onJumpToFilter(SettingsCategoryFilter.AUDIO) },
        )
        OverviewPill(
            icon = Icons.Rounded.Tune,
            label = "${formatDuration(settings.timerSeconds, language)} • ${settings.botDifficulty.title(language)}",
            accent = EmeraldPlay,
            onClick = { onJumpToFilter(SettingsCategoryFilter.GAMEPLAY) },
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
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = accent.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
