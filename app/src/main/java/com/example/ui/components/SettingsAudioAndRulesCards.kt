package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.BotDifficulty
import com.example.model.EconomyAndEnergyEngine
import com.example.model.GameSettings
import com.example.model.LetterPickMode
import com.example.model.MusicGenre
import com.example.model.MusicTrack
import com.example.model.PERSIAN_ALPHABET
import com.example.model.SoundEffectPack
import com.example.model.TIMER_OPTIONS_SECONDS
import com.example.ui.localization.description
import com.example.ui.localization.formatDuration
import com.example.ui.localization.formatNum
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.localization.trTone
import com.example.ui.theme.EmeraldPlay
import com.example.ui.theme.LapisBlue
import com.example.ui.theme.RoyalGoldLip
import com.example.ui.theme.RoyalGoldTop
import com.example.ui.theme.RoyalNavy
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AudioAndHapticsCard(
    settings: GameSettings,
    language: AppLanguage,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSetMusicEnabled: (Boolean) -> Unit,
    onSetMusicVolume: (Float) -> Unit,
    onPreviewMusicVolume: (Float) -> Unit = onSetMusicVolume,
    onSetMusicTrack: (MusicTrack) -> Unit,
    onSetSoundEnabled: (Boolean) -> Unit,
    onSetSfxVolume: (Float) -> Unit,
    onPreviewSfxVolume: (Float) -> Unit = onSetSfxVolume,
    onSetSoundEffectPack: (SoundEffectPack) -> Unit,
    onSetHapticsEnabled: (Boolean) -> Unit,
    onTestSoundTap: () -> Unit,
    onTestSoundTick: () -> Unit,
    onTestSoundStart: () -> Unit,
    onTestSoundStop: () -> Unit,
    onTestSoundVictory: () -> Unit,
    onTestSoundDefeat: () -> Unit,
) {
    var selectedGenre by remember { mutableStateOf<MusicGenre?>(null) }

    var musicSliderValue by remember { mutableFloatStateOf(settings.musicVolume) }
    var isDraggingMusic by remember { mutableStateOf(false) }
    LaunchedEffect(settings.musicVolume, isDraggingMusic) {
        if (!isDraggingMusic) {
            musicSliderValue = settings.musicVolume
        }
    }

    var sfxSliderValue by remember { mutableFloatStateOf(settings.sfxVolume) }
    var isDraggingSfx by remember { mutableStateOf(false) }
    LaunchedEffect(settings.sfxVolume, isDraggingSfx) {
        if (!isDraggingSfx) {
            sfxSliderValue = settings.sfxVolume
        }
    }

    val musicPct = (musicSliderValue * 100f).roundToInt()
    val sfxPct = (sfxSliderValue * 100f).roundToInt()
    val musicSummary = if (settings.musicEnabled) {
        "${settings.musicTrack.title(language)} (${formatNum(musicPct)}${tr(language, "٪", "%")})"
    } else {
        tr(language, "موزیک خاموش", "Music off")
    }
    val sfxSummary = if (settings.soundEnabled) {
        "${settings.soundEffectPack.title(language)} (${formatNum(sfxPct)}${tr(language, "٪", "%")})"
    } else {
        tr(language, "افکت بی‌صدا", "SFX muted")
    }

    SettingsAccordionCard(
        title = tr(language, "موسیقی، افکت صوتی و لرزش", "Music, Sound Effects & Haptics"),
        summary = "$musicSummary • $sfxSummary",
        icon = Icons.Rounded.LibraryMusic,
        accentColor = LapisBlue,
        expanded = expanded,
        onToggle = onToggle,
        toggleTestTag = "settings_audio_toggle",
        cardTestTag = "settings_audio_card",
        infoTitle = tr(language, "راهنمای موسیقی، افکت صوتی و لرزش", "Music, SFX & Haptics Guide"),
        infoBody = tr(
            language,
            "آهنگ پس‌زمینه (بیش از ۲۰ قطعه در ۵ ژانر) و ۸ بسته افکت صوتی را انتخاب کنید، بلندی هر کدام را از ۰ تا ۱۰۰٪ با پیش‌نمایش زنده و دکمه قطع سریع تنظیم کنید و بازخورد لمسی دکمه‌ها را کنترل نمایید.",
            "Choose from 20+ background music tracks across 5 genres and 8 SFX packs, adjust 0–100% independent volume sliders with quick-mute buttons, and toggle tactile haptics.",
        ),
        infoHighlights = listOf(
            tr(language, "اسلایدرهای ۰ تا ۱۰۰٪ همیشه در دسترس", "0–100% Music & SFX volume sliders always visible"),
            tr(language, "پیش‌نمایش زنده کلیک، تایمر، شروع، توقف، برد و باخت", "Live tap/tick/start/stop/win/lose sound previews"),
        ),
        infoTestTag = "settings_audio_info_btn",
    ) {
        val darkCard = isDarkCardSurface()
        val sliderTrackActive = if (darkCard) RoyalGoldTop else MaterialTheme.colorScheme.primary
        val sliderTrackInactive = if (darkCard) Color.White.copy(alpha = 0.28f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f)
        val audioSliderColors = SliderDefaults.colors(
            thumbColor = sliderTrackActive,
            activeTrackColor = sliderTrackActive,
            inactiveTrackColor = sliderTrackInactive,
            disabledThumbColor = if (darkCard) Color.White.copy(alpha = 0.45f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
            disabledActiveTrackColor = if (darkCard) Color.White.copy(alpha = 0.30f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f),
            disabledInactiveTrackColor = if (darkCard) Color.White.copy(alpha = 0.14f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
        )
        val visibleSfxAccent = cardSurfaceAccent(MaterialTheme.colorScheme.secondary)

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        // Music Toggle & Always-Visible Volume Slider
        SettingsSwitchRow(
            icon = Icons.Rounded.MusicNote,
            title = tr(language, "آهنگ پس‌زمینه", "Background Music"),
            subtitle = if (settings.musicEnabled) {
                tr(language, "فعال • ${settings.musicTrack.title(language)}", "On • ${settings.musicTrack.title(language)}")
            } else {
                tr(language, "موسیقی پس‌زمینه خاموش است", "Background music muted")
            },
            checked = settings.musicEnabled,
            onCheckedChange = onSetMusicEnabled,
            switchTestTag = "settings_music_switch",
        )

        Surface(
            shape = MaterialTheme.shapes.medium,
            color = cardInnerSurfaceColor(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        IconButton(
                            onClick = {
                                if (!settings.musicEnabled) {
                                    onSetMusicEnabled(true)
                                    if (musicSliderValue <= 0.01f) {
                                        musicSliderValue = 0.35f
                                        onSetMusicVolume(0.35f)
                                    }
                                } else {
                                    onSetMusicEnabled(false)
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("settings_music_mute_button"),
                        ) {
                            val musicIcon = when {
                                !settings.musicEnabled || musicSliderValue <= 0.01f -> Icons.AutoMirrored.Rounded.VolumeOff
                                musicSliderValue < 0.55f -> Icons.AutoMirrored.Rounded.VolumeDown
                                else -> Icons.AutoMirrored.Rounded.VolumeUp
                            }
                            Icon(
                                imageVector = musicIcon,
                                contentDescription = if (settings.musicEnabled) {
                                    tr(language, "بی‌صدا کردن موزیک", "Mute background music")
                                } else {
                                    tr(language, "روشن کردن موزیک", "Unmute background music")
                                },
                                tint = if (settings.musicEnabled && musicSliderValue > 0.01f) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                        Text(
                            text = if (settings.musicEnabled) {
                                tr(language, "بلندی صدای موزیک", "Music Volume")
                            } else {
                                tr(language, "بلندی صدای موزیک (خاموش)", "Music Volume (Muted)")
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                    ) {
                        Text(
                            text = "${formatNum(musicPct)}${tr(language, "٪", "%")}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                .testTag("settings_music_volume_percent"),
                        )
                    }
                }
                Slider(
                    value = musicSliderValue,
                    onValueChange = { next ->
                        isDraggingMusic = true
                        musicSliderValue = next
                        onPreviewMusicVolume(next)
                    },
                    onValueChangeFinished = {
                        isDraggingMusic = false
                        onSetMusicVolume(musicSliderValue)
                    },
                    valueRange = 0f..1.0f,
                    colors = audioSliderColors,
                    modifier = Modifier.testTag("settings_music_volume_slider"),
                )
            }
        }

        AnimatedVisibility(visible = settings.musicEnabled) {
            val visibleTracks = remember(selectedGenre) {
                if (selectedGenre == null) MusicTrack.entries else MusicTrack.entries.filter { it.genre == selectedGenre }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterChip(
                        selected = selectedGenre == null,
                        onClick = { selectedGenre = null },
                        colors = cardFilterChipColors(),
                        label = { Text(tr(language, "همه (${formatNum(MusicTrack.entries.size)})", "All (${MusicTrack.entries.size})")) },
                        modifier = Modifier.testTag("music_genre_all"),
                    )
                    MusicGenre.entries.forEach { genre ->
                        FilterChip(
                            selected = selectedGenre == genre,
                            onClick = { selectedGenre = if (selectedGenre == genre) null else genre },
                            colors = cardFilterChipColors(),
                            label = { Text(genre.title(language)) },
                            modifier = Modifier.testTag("music_genre_${genre.name.lowercase()}"),
                        )
                    }
                }

                // Bounded inner list prevents huge Settings vertical bloat
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = cardInnerSurfaceColor(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .heightIn(max = 240.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(8.dp),
                    ) {
                        visibleTracks.forEach { track ->
                            val selected = settings.musicTrack == track
                            Surface(
                                onClick = { onSetMusicTrack(track) },
                                shape = MaterialTheme.shapes.small,
                                color = if (selected) {
                                    cardInnerSurfaceColor(MaterialTheme.colorScheme.primary, 0.24f)
                                } else {
                                    cardInnerSurfaceColor()
                                },
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.26f),
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("music_track_${track.id}"),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = track.title(language),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                        )
                                        Text(
                                            text = "${track.genre.title(language)} • ${track.description(language)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Icon(
                                        imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        // Sound Effects Toggle & Always-Visible Volume Slider
        SettingsSwitchRow(
            icon = Icons.AutoMirrored.Rounded.VolumeUp,
            title = tr(language, "افکت‌های صوتی", "Game Sound Effects"),
            subtitle = if (settings.soundEnabled) {
                settings.soundEffectPack.title(language)
            } else {
                tr(language, "افکت‌های صوتی بی‌صدا هستند", "All sound effects muted")
            },
            checked = settings.soundEnabled,
            onCheckedChange = onSetSoundEnabled,
            switchTestTag = "settings_sound_switch",
        )

        Surface(
            shape = MaterialTheme.shapes.medium,
            color = cardInnerSurfaceColor(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        IconButton(
                            onClick = {
                                if (!settings.soundEnabled) {
                                    onSetSoundEnabled(true)
                                    if (sfxSliderValue <= 0.01f) {
                                        sfxSliderValue = 0.85f
                                        onSetSfxVolume(0.85f)
                                    }
                                } else {
                                    onSetSoundEnabled(false)
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("settings_sfx_mute_button"),
                        ) {
                            val sfxIcon = when {
                                !settings.soundEnabled || sfxSliderValue <= 0.01f -> Icons.AutoMirrored.Rounded.VolumeOff
                                sfxSliderValue < 0.55f -> Icons.AutoMirrored.Rounded.VolumeDown
                                else -> Icons.AutoMirrored.Rounded.VolumeUp
                            }
                            Icon(
                                imageVector = sfxIcon,
                                contentDescription = if (settings.soundEnabled) {
                                    tr(language, "بی‌صدا کردن افکت‌ها", "Mute sound effects")
                                } else {
                                    tr(language, "روشن کردن افکت‌ها", "Unmute sound effects")
                                },
                                tint = if (settings.soundEnabled && sfxSliderValue > 0.01f) {
                                    visibleSfxAccent
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                        Text(
                            text = if (settings.soundEnabled) {
                                tr(language, "بلندی افکت‌های صوتی", "SFX Volume")
                            } else {
                                tr(language, "بلندی افکت‌های صوتی (خاموش)", "SFX Volume (Muted)")
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = visibleSfxAccent.copy(alpha = 0.18f),
                    ) {
                        Text(
                            text = "${formatNum(sfxPct)}${tr(language, "٪", "%")}",
                            style = MaterialTheme.typography.labelMedium,
                            color = visibleSfxAccent,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                .testTag("settings_sfx_volume_percent"),
                        )
                    }
                }
                Slider(
                    value = sfxSliderValue,
                    onValueChange = { next ->
                        isDraggingSfx = true
                        sfxSliderValue = next
                        onPreviewSfxVolume(next)
                    },
                    onValueChangeFinished = {
                        isDraggingSfx = false
                        onSetSfxVolume(sfxSliderValue)
                        if (settings.soundEnabled && sfxSliderValue > 0.02f) {
                            onTestSoundTap()
                        }
                    },
                    valueRange = 0f..1.0f,
                    colors = audioSliderColors,
                    modifier = Modifier.testTag("settings_sfx_volume_slider"),
                )
            }
        }

        AnimatedVisibility(visible = settings.soundEnabled) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = visibleSfxAccent,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = tr(language, "بسته افکت‌های صوتی:", "Sound Effect Style:"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SoundEffectPack.entries.forEach { pack ->
                        FilterChip(
                            selected = settings.soundEffectPack == pack,
                            onClick = { onSetSoundEffectPack(pack) },
                            colors = cardFilterChipColors(),
                            label = { Text(pack.title(language), style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("sfx_pack_${pack.id}"),
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SfxPreviewChip(label = tr(language, "کلیک", "Tap"), onClick = onTestSoundTap)
                    SfxPreviewChip(label = tr(language, "تایمر", "Tick"), onClick = onTestSoundTick)
                    SfxPreviewChip(label = tr(language, "شروع", "Start"), onClick = onTestSoundStart)
                    SfxPreviewChip(label = tr(language, "توقف", "Stop"), onClick = onTestSoundStop)
                    SfxPreviewChip(label = tr(language, "برد", "Win"), onClick = onTestSoundVictory)
                    SfxPreviewChip(label = tr(language, "باخت", "Lose"), onClick = onTestSoundDefeat)
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        // Haptic Feedback Toggle
        SettingsSwitchRow(
            icon = Icons.Rounded.Vibration,
            title = tr(language, "بازخورد لمسی (ویبره دکمه‌ها)", "Haptic Touch Feedback"),
            subtitle = tr(language, "لرزش ملایم هنگام توقف دور و کنش‌های مهم", "Subtle vibration on STOP button and actions"),
            checked = settings.hapticsEnabled,
            onCheckedChange = onSetHapticsEnabled,
            switchTestTag = "settings_haptics_switch",
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LanguageAndBehaviorCard(
    settings: GameSettings,
    language: AppLanguage,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onSetConfirmBeforeStop: (Boolean) -> Unit,
) {
    val summary = buildString {
        append(settings.language.nativeTitle)
        if (settings.keepScreenOn) {
            append(" • ")
            append(tr(language, "صفحه بیدار", "Screen Awake"))
        }
        if (settings.confirmBeforeStop) {
            append(" • ")
            append(tr(language, "تایید استاپ", "Confirm Stop"))
        }
    }

    SettingsAccordionCard(
        title = trTone(language, "زبان و رفتار مسابقه", "زبون و اخلاقِ مسابقه 😂", "Language & Match Behavior"),
        summary = summary,
        icon = Icons.Rounded.Translate,
        accentColor = EmeraldPlay,
        expanded = expanded,
        onToggle = onToggle,
        toggleTestTag = "settings_behavior_toggle",
        cardTestTag = "settings_behavior_card",
        infoTitle = tr(language, "راهنمای زبان و رفتار مسابقه", "Language & Match Behavior Guide"),
        infoBody = tr(
            language,
            "زبان و لحن برنامه را بین «فارسی رسمی»، «فارسی خودمونی طنز» و «English» تغییر دهید و رفتار صفحه نمایش هنگام مسابقه و تایید پیش از زدن دکمه استاپ را تنظیم کنید.",
            "Switch UI language/tone between Formal Persian, Playful Colloquial Persian, and English, keep your screen awake during rounds, and require confirmation before pressing STOP early.",
        ),
        infoHighlights = listOf(
            tr(language, "پشتیبانی از فارسی رسمی، خودمونی خنده‌دار و انگلیسی", "Supports Formal FA, Slang FA, and English UI"),
            tr(language, "جلوگیری از خاموش شدن صفحه حین تایپ", "Prevents screen timeout mid-round"),
        ),
        infoTestTag = "settings_behavior_info_btn",
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = trTone(
                    language,
                    "زبان و لحن برنامه / App Language:",
                    "لحن و زبون برنامه (خودمونیِ خنده‌دار فعاله 😄):",
                    "App Language / زبان برنامه:",
                ),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                AppLanguage.entries.forEach { option ->
                    FilterChip(
                        selected = settings.language == option,
                        onClick = { onSetLanguage(option) },
                        colors = cardFilterChipColors(),
                        label = {
                            Text(
                                text = option.nativeTitle,
                                maxLines = 1,
                                softWrap = false,
                            )
                        },
                        modifier = Modifier.testTag("settings_lang_${option.code}"),
                    )
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        SettingsSwitchRow(
            icon = Icons.Rounded.BrightnessHigh,
            title = trTone(language, "روشن ماندن صفحه هنگام بازی", "بیدار نگه داشتن صفحه وسط بازی", "Keep Screen Awake During Match"),
            subtitle = trTone(
                language,
                "جلوگیری از خاموش شدن صفحه حین تایپ کلمات",
                "نذاریم وسط فکر کردن، گوشی بره لالا و حریف ازت جلو بیفته!",
                "Prevents screen dimming while writing answers",
            ),
            checked = settings.keepScreenOn,
            onCheckedChange = onSetKeepScreenOn,
            switchTestTag = "settings_keep_screen_switch",
        )

        SettingsSwitchRow(
            icon = Icons.Rounded.Flag,
            title = trTone(language, "تایید قبل از زدن استاپ", "ترمز دستی قبل از استپ", "Confirm Before Stop"),
            subtitle = trTone(
                language,
                "نمایش سوال تایید اگر همه بخش‌ها پر نشده باشند",
                "یه «مطمئنی؟» بهت بگه که یهو با ده تا خونه خالی استپ نزنی!",
                "Ask confirmation if categories are still empty",
            ),
            checked = settings.confirmBeforeStop,
            onCheckedChange = onSetConfirmBeforeStop,
            switchTestTag = "settings_confirm_stop_switch",
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GameplayRulesCard(
    settings: GameSettings,
    language: AppLanguage,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSetTimerSeconds: (Int) -> Unit,
    onSetBotDifficulty: (BotDifficulty) -> Unit,
    onSetLetterPickMode: (LetterPickMode) -> Unit,
    onSetRoundsCount: (Int) -> Unit,
    onToggleLetter: (String) -> Unit,
    onSetManualLetter: (String) -> Unit,
    onSetManualSecondaryLetter: (String) -> Unit = {},
    onSelectAllLetters: () -> Unit,
    onSelectPopularLetters: () -> Unit,
    onSetAiBotSmartnessLevel: (Int) -> Unit = {},
    onSetAiBotSpeedLevel: (Int) -> Unit = {},
) {
    val summary = "${formatDuration(settings.timerSeconds, language)} • " +
        tr(language, "${formatNum(settings.roundsCount)} دور", "${settings.roundsCount}R") + " • " +
        settings.botDifficulty.title(language) + " • " +
        tr(language, "${formatNum(settings.selectedLetters.size)} حرف", "${settings.selectedLetters.size} letters")

    SettingsAccordionCard(
        title = tr(language, "قوانین مسابقه و حروف الفبا", "Match Rules & Persian Letters"),
        summary = summary,
        icon = Icons.Rounded.Tune,
        accentColor = MaterialTheme.colorScheme.tertiary,
        expanded = expanded,
        onToggle = onToggle,
        toggleTestTag = "settings_rules_toggle",
        cardTestTag = "settings_rules_card",
        infoTitle = tr(language, "راهنمای قوانین مسابقه و حروف", "Match Rules & Alphabet Guide"),
        infoBody = tr(
            language,
            "مدت‌زمان هر دور، تعداد دورها، سطح حریف هوشمند (از مبتدی تا شکست‌ناپذیر آنلاین) با اسلایدر ۱ تا ۱۰ هوشمند و سرعت، روش انتخاب حروف (تصادفی یا دستی) و حروف مجاز الفبا را سفارشی کنید.",
            "Customize round timer, number of rounds, AI Bot difficulty (up to Unbeatable Online) with Smartness & Speed 1–10 sliders, Random vs Manual letter picking, and active Persian alphabet letters.",
        ),
        infoHighlights = listOf(
            tr(language, "انتخاب آزادانه هر یک از ۳۲ حرف الفبای فارسی", "Select custom subsets from all 32 Persian letters"),
            tr(language, "تنظیم هوش و سرعت دقیق حریف از ۱ تا ۱۰", "Fine-tune bot smartness and typing speed (1–10)"),
        ),
        infoTestTag = "settings_rules_info_btn",
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = tr(language, "زمان پاسخگویی:", "Round Timer:"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                TIMER_OPTIONS_SECONDS.forEach { sec ->
                    FilterChip(
                        selected = settings.timerSeconds == sec,
                        onClick = { onSetTimerSeconds(sec) },
                        label = { Text(formatDuration(sec, language)) },
                        colors = cardFilterChipColors(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("timer_chip_$sec"),
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = tr(language, "سطح حریف هوشمند:", "AI Bot Difficulty:"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                BotDifficulty.entries.forEach { diff ->
                    FilterChip(
                        selected = settings.botDifficulty == diff,
                        onClick = { onSetBotDifficulty(diff) },
                        label = { Text(diff.title(language)) },
                        colors = cardFilterChipColors(
                            if (diff == BotDifficulty.UNBEATABLE) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                        ),
                        modifier = Modifier.testTag("bot_diff_${diff.name.lowercase()}"),
                    )
                }
            }
            Text(
                text = settings.botDifficulty.description(language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            val isUnbeatable = settings.botDifficulty == BotDifficulty.UNBEATABLE
            val effectiveSmartness = if (isUnbeatable) 10 else settings.aiBotSmartnessLevel
            val effectiveSpeed = if (isUnbeatable) 10 else settings.aiBotSpeedLevel
            val fillPercent = (EconomyAndEnergyEngine.botFillRate(settings.botDifficulty, effectiveSmartness) * 100f).roundToInt()
            val paceSeconds = EconomyAndEnergyEngine.botPaceSeconds(settings.botDifficulty, effectiveSpeed)

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = cardInnerSurfaceColor(),
                border = BorderStroke(
                    1.dp,
                    if (isUnbeatable) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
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
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Rounded.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text(
                                text = tr(language, "میزان هوش حریف (۱ تا ۱۰)", "Bot Smartness (1–10)"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            text = if (isUnbeatable) {
                                tr(language, "۱۰/۱۰ قفل (۱۰۰٪)", "10/10 Locked (100%)")
                            } else {
                                tr(language, "${formatNum(effectiveSmartness)}/۱۰ ($fillPercent٪ پرکردن)", "$effectiveSmartness/10 ($fillPercent% fill)")
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Slider(
                        value = effectiveSmartness.toFloat(),
                        onValueChange = { value ->
                            if (!isUnbeatable) onSetAiBotSmartnessLevel(value.roundToInt().coerceIn(1, 10))
                        },
                        valueRange = 1f..10f,
                        steps = 8,
                        enabled = !isUnbeatable,
                        modifier = Modifier.testTag("bot_smartness_slider"),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Rounded.Speed, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
                            Text(
                                text = tr(language, "سرعت استاپ حریف (۱۰ تا ۱ دقیقه)", "Bot Pace (10m to 1m)"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            text = "${formatNum(effectiveSpeed)}/۱۰ (${formatDuration(paceSeconds, language)})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.tertiary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Slider(
                        value = effectiveSpeed.toFloat(),
                        onValueChange = { value ->
                            if (!isUnbeatable) onSetAiBotSpeedLevel(value.roundToInt().coerceIn(1, 10))
                        },
                        valueRange = 1f..10f,
                        steps = 8,
                        enabled = !isUnbeatable,
                        modifier = Modifier.testTag("bot_speed_slider"),
                    )
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = tr(language, "نحوه انتخاب حرف و تعداد دور:", "Letter Mode & Rounds:"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LetterPickMode.entries.forEach { mode ->
                    val selected = settings.letterPickMode == mode
                    FilterChip(
                        selected = selected,
                        onClick = { onSetLetterPickMode(mode) },
                        colors = cardFilterChipColors(),
                        leadingIcon = {
                            Icon(
                                imageVector = if (mode == LetterPickMode.RANDOM_FROM_SELECTED) Icons.Rounded.Casino else Icons.Rounded.TouchApp,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        label = {
                            Text(
                                text = mode.title(language),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            AnimatedVisibility(visible = settings.letterPickMode == LetterPickMode.RANDOM_FROM_SELECTED) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = tr(language, "تعداد دور مسابقه:", "Match Rounds:"),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1, 3, 5).forEach { count ->
                            FilterChip(
                                selected = settings.roundsCount == count,
                                onClick = { onSetRoundsCount(count) },
                                colors = cardFilterChipColors(),
                                label = {
                                    Text(
                                        tr(
                                            language,
                                            "${formatNum(count)} دور",
                                            "$count ${if (count == 1) "Round" else "Rounds"}",
                                        ),
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }

        val isDualManual = settings.letterPickMode == LetterPickMode.MANUAL_CHOICE &&
            settings.gameVariant.usesDualLetters()
        var editingSecondManualLetter by remember(isDualManual) { mutableStateOf(false) }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val titleText = when {
                    settings.letterPickMode == LetterPickMode.RANDOM_FROM_SELECTED -> tr(
                        language,
                        "حروف مجاز الفبا (${formatNum(settings.selectedLetters.size)}):",
                        "Allowed Letters (${settings.selectedLetters.size}):",
                    )
                    isDualManual -> tr(
                        language,
                        "دو حرف دستی (${settings.gameVariant.title(language)}): «${settings.manualLetter}» و «${settings.manualSecondaryLetter}»",
                        "Manual Dual Letters (${settings.gameVariant.title(language)}): «${settings.manualLetter}» & «${settings.manualSecondaryLetter}»",
                    )
                    else -> tr(
                        language,
                        "حرف دستی انتخابی: «${settings.manualLetter}»",
                        "Manual Letter: «${settings.manualLetter}»",
                    )
                }
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
                if (settings.letterPickMode == LetterPickMode.RANDOM_FROM_SELECTED) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        TextButton(onClick = onSelectPopularLetters) {
                            Text(tr(language, "پرکاربرد", "Popular"), style = MaterialTheme.typography.labelSmall)
                        }
                        TextButton(onClick = onSelectAllLetters) {
                            Text(tr(language, "همه", "All"), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            if (isDualManual) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = !editingSecondManualLetter,
                        onClick = { editingSecondManualLetter = false },
                        colors = cardFilterChipColors(),
                        label = {
                            Text(
                                tr(
                                    language,
                                    "حرف اول: «${settings.manualLetter}»",
                                    "1st Letter: «${settings.manualLetter}»",
                                ),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("manual_primary_letter_pill"),
                    )
                    FilterChip(
                        selected = editingSecondManualLetter,
                        onClick = { editingSecondManualLetter = true },
                        colors = cardFilterChipColors(),
                        label = {
                            Text(
                                tr(
                                    language,
                                    "حرف دوم: «${settings.manualSecondaryLetter}»",
                                    "2nd Letter: «${settings.manualSecondaryLetter}»",
                                ),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("manual_secondary_letter_pill"),
                    )
                }
            }

            val rows = remember { PERSIAN_ALPHABET.chunked(8) }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                rows.forEach { rowLetters ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        rowLetters.forEach { letter ->
                            val isSelected = when {
                                settings.letterPickMode == LetterPickMode.RANDOM_FROM_SELECTED ->
                                    letter in settings.selectedLetters
                                isDualManual ->
                                    letter == settings.manualLetter || letter == settings.manualSecondaryLetter
                                else ->
                                    letter == settings.manualLetter
                            }
                            SettingsAlphabetCell(
                                letter = letter,
                                selected = isSelected,
                                onClick = {
                                    if (settings.letterPickMode == LetterPickMode.RANDOM_FROM_SELECTED) {
                                        onToggleLetter(letter)
                                    } else if (isDualManual && editingSecondManualLetter) {
                                        if (letter != settings.manualLetter) {
                                            onSetManualSecondaryLetter(letter)
                                        }
                                    } else {
                                        if (!isDualManual || letter != settings.manualSecondaryLetter) {
                                            onSetManualLetter(letter)
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("letter_cell_$letter"),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    switchTestTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(switchTestTag),
        )
    }
}

@Composable
private fun SfxPreviewChip(
    label: String,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    OutlinedButton(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
        modifier = Modifier.bouncyPressScale(interaction, pressedScale = 0.92f),
    ) {
        Icon(
            imageVector = Icons.Rounded.MusicNote,
            contentDescription = null,
            modifier = Modifier.size(15.dp),
        )
        Text(
            text = " $label",
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
private fun SettingsAlphabetCell(
    letter: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember(letter) { MutableInteractionSource() }
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.05f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "alpha_scale_$letter",
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) RoyalGoldTop else cardInnerSurfaceColor(),
        animationSpec = tween(180),
        label = "alpha_bg_$letter",
    )
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(11.dp),
        color = bgColor,
        border = BorderStroke(
            width = if (selected) 1.8.dp else 1.dp,
            color = if (selected) RoyalGoldLip else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
        ),
        shadowElevation = if (selected) 3.dp else 0.dp,
        modifier = modifier
            .height(44.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .bouncyPressScale(interaction, pressedScale = 0.88f),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = letter,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = if (selected) RoyalNavy else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
        }
    }
}
