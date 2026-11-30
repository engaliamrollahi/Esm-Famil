package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.AppStats
import com.example.model.BotDifficulty
import com.example.model.GameSettings
import com.example.model.LetterPickMode
import com.example.model.MusicGenre
import com.example.model.MusicTrack
import com.example.model.PERSIAN_ALPHABET
import com.example.model.SoundEffectPack
import com.example.model.TIMER_OPTIONS_SECONDS
import com.example.model.ThemeMode
import com.example.ui.components.bouncyPressScale
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.description
import com.example.ui.localization.formatDuration
import com.example.ui.localization.formatNum
import com.example.ui.localization.title
import com.example.ui.localization.tr

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: GameSettings,
    stats: AppStats,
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
    onSetTimerSeconds: (Int) -> Unit,
    onSetRoundsCount: (Int) -> Unit = {},
    onSetBotDifficulty: (BotDifficulty) -> Unit,
    onSetLetterPickMode: (LetterPickMode) -> Unit = {},
    onSetManualLetter: (String) -> Unit = {},
    onToggleLetter: (String) -> Unit = {},
    onSelectAllLetters: () -> Unit = {},
    onSelectPopularLetters: () -> Unit = {},
    onResetStats: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showResetDialog by remember { mutableStateOf(false) }
    var selectedGenre by remember { mutableStateOf<MusicGenre?>(null) }
    val scrollState = rememberScrollState()
    val lang = currentAppLanguage()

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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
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
                Column {
                    Text(
                        text = tr("تنظیمات بازی و برنامه", "Game & App Settings"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = tr(
                            "زبان، آهنگ پس‌زمینه، افکت‌های صوتی، ظاهر، قوانین و حروف الفبا",
                            "Language, music tracks, sound effects, theme, rules & letters",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Language Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = tr("زبان برنامه / Language", "App Language / زبان برنامه"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AppLanguage.entries.forEach { option ->
                            FilterChip(
                                selected = settings.language == option,
                                onClick = { onSetLanguage(option) },
                                label = { Text(option.nativeTitle) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_lang_${option.code}"),
                            )
                        }
                    }
                }
            }

            // Background Music Card with Track Selector
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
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
                                imageVector = if (settings.musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                            )
                            Column {
                                Text(
                                    text = tr("آهنگ ملایم پس‌زمینه", "Gentle Background Music"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = if (settings.musicEnabled) {
                                        tr("در حال پخش: ${settings.musicTrack.title(lang)}", "Active track: ${settings.musicTrack.title(lang)}")
                                    } else {
                                        tr("موسیقی پس‌زمینه خاموش است", "Background music is turned off")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Switch(
                            checked = settings.musicEnabled,
                            onCheckedChange = onSetMusicEnabled,
                            modifier = Modifier.testTag("settings_music_switch"),
                        )
                    }

                    AnimatedVisibility(visible = settings.musicEnabled) {
                        val visibleTracks = remember(selectedGenre) {
                            if (selectedGenre == null) MusicTrack.entries
                            else MusicTrack.entries.filter { it.genre == selectedGenre }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LibraryMusic,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = tr(
                                            "انتخاب آهنگ (${formatNum(MusicTrack.entries.size)} ترک بدون کپی‌رایت):",
                                            "Select Music (${MusicTrack.entries.size} Royalty-Free Tracks):",
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                FilterChip(
                                    selected = selectedGenre == null,
                                    onClick = { selectedGenre = null },
                                    label = { Text(tr("همه (${formatNum(MusicTrack.entries.size)})", "All (${MusicTrack.entries.size})")) },
                                    modifier = Modifier.testTag("music_genre_all"),
                                )
                                MusicGenre.entries.forEach { genre ->
                                    FilterChip(
                                        selected = selectedGenre == genre,
                                        onClick = { selectedGenre = if (selectedGenre == genre) null else genre },
                                        label = { Text(genre.title(lang)) },
                                        modifier = Modifier.testTag("music_genre_${genre.name.lowercase()}"),
                                    )
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                visibleTracks.forEach { track ->
                                    val selected = settings.musicTrack == track
                                    val trackInteraction = remember(track) { MutableInteractionSource() }
                                    val bgColor by animateColorAsState(
                                        targetValue = if (selected) {
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                        },
                                        animationSpec = tween(200),
                                        label = "track_bg_${track.id}",
                                    )
                                    val borderColor by animateColorAsState(
                                        targetValue = if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                        },
                                        animationSpec = tween(200),
                                        label = "track_border_${track.id}",
                                    )
                                    Surface(
                                        onClick = { onSetMusicTrack(track) },
                                        interactionSource = trackInteraction,
                                        shape = RoundedCornerShape(14.dp),
                                        color = bgColor,
                                        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .bouncyPressScale(trackInteraction, pressedScale = 0.96f)
                                            .testTag("music_track_${track.id}"),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                ) {
                                                    Text(
                                                        text = track.title(lang),
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                                    )
                                                    Surface(
                                                        shape = RoundedCornerShape(999.dp),
                                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f),
                                                    ) {
                                                        Text(
                                                            text = track.genre.title(lang),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = track.description(lang),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = tr("انتخاب شده", "Selected"),
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(22.dp),
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Rounded.PlayArrow,
                                                    contentDescription = tr("پخش", "Play"),
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(20.dp),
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

            // Sound Effects Card with SFX Pack Picker & Previews
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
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
                                imageVector = if (settings.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Column {
                                Text(
                                    text = tr("افکت‌های صوتی بازی", "Game Sound Effects"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = if (settings.soundEnabled) {
                                        tr("بسته صوتی: ${settings.soundEffectPack.title(lang)}", "Sound pack: ${settings.soundEffectPack.title(lang)}")
                                    } else {
                                        tr("تمام افکت‌های صوتی غیرفعال هستند", "All sound effects are muted")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Switch(
                            checked = settings.soundEnabled,
                            onCheckedChange = onSetSoundEnabled,
                            modifier = Modifier.testTag("settings_sound_switch"),
                        )
                    }

                    AnimatedVisibility(visible = settings.soundEnabled) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = tr("سبک افکت‌های صوتی:", "Sound Effect Style:"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SoundEffectPack.entries.forEach { pack ->
                                    val selected = settings.soundEffectPack == pack
                                    val packInteraction = remember(pack) { MutableInteractionSource() }
                                    val bgColor by animateColorAsState(
                                        targetValue = if (selected) {
                                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                        },
                                        animationSpec = tween(200),
                                        label = "sfx_bg_${pack.id}",
                                    )
                                    val borderColor by animateColorAsState(
                                        targetValue = if (selected) {
                                            MaterialTheme.colorScheme.secondary
                                        } else {
                                            MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                        },
                                        animationSpec = tween(200),
                                        label = "sfx_border_${pack.id}",
                                    )
                                    Surface(
                                        onClick = { onSetSoundEffectPack(pack) },
                                        interactionSource = packInteraction,
                                        shape = RoundedCornerShape(14.dp),
                                        color = bgColor,
                                        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .bouncyPressScale(packInteraction, pressedScale = 0.96f)
                                            .testTag("sfx_pack_${pack.id}"),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = pack.title(lang),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                                )
                                                Text(
                                                    text = pack.description(lang),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = tr("انتخاب شده", "Selected"),
                                                    tint = MaterialTheme.colorScheme.secondary,
                                                    modifier = Modifier.size(22.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Text(
                                text = tr("پیش‌شنیدن افکت‌های بسته انتخابی:", "Preview sounds from this pack:"),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                SfxPreviewChip(label = tr("کلیک", "Tap"), onClick = onTestSoundTap)
                                SfxPreviewChip(label = tr("تایمر", "Tick"), onClick = onTestSoundTick)
                                SfxPreviewChip(label = tr("شروع دور", "Start"), onClick = onTestSoundStart)
                                SfxPreviewChip(label = tr("پایان دور", "Stop"), onClick = onTestSoundStop)
                                SfxPreviewChip(label = tr("پیروزی", "Win"), onClick = onTestSoundVictory)
                                SfxPreviewChip(label = tr("باخت", "Lose"), onClick = onTestSoundDefeat)
                            }
                        }
                    }
                }
            }

            // Theme Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                        Text(
                            text = tr("حالت نمایش (تم)", "Display Theme"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { onSetThemeMode(mode) },
                                label = { Text(mode.title(lang)) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Complete Match Rules & Persian Alphabet Card (Moved cleanly out of Home)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = tr("قوانین مسابقه و حروف الفبا", "Match Rules & Letters"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    // Timer
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = tr("زمان پاسخگویی:", "Round Timer:"),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            TIMER_OPTIONS_SECONDS.forEach { sec ->
                                FilterChip(
                                    selected = settings.timerSeconds == sec,
                                    onClick = { onSetTimerSeconds(sec) },
                                    label = { Text(formatDuration(sec, lang)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                    modifier = Modifier.testTag("timer_chip_$sec"),
                                )
                            }
                        }
                    }

                    // Bot Difficulty
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = tr("سطح حریف هوشمند:", "AI Bot Difficulty:"),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            BotDifficulty.entries.forEach { diff ->
                                FilterChip(
                                    selected = settings.botDifficulty == diff,
                                    onClick = { onSetBotDifficulty(diff) },
                                    label = { Text(diff.title(lang)) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        Text(
                            text = settings.botDifficulty.description(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                    // Letter Pick Mode & Rounds
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = tr("نحوه انتخاب حرف الفبا:", "Letter Selection Mode:"),
                            style = MaterialTheme.typography.titleSmall,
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
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (mode == LetterPickMode.RANDOM_FROM_SELECTED) {
                                                Icons.Rounded.Casino
                                            } else {
                                                Icons.Rounded.TouchApp
                                            },
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = mode.title(lang),
                                            style = MaterialTheme.typography.labelSmall,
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
                                    text = tr("تعداد دور مسابقه:", "Match Rounds:"),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(1, 3, 5).forEach { count ->
                                        FilterChip(
                                            selected = settings.roundsCount == count,
                                            onClick = { onSetRoundsCount(count) },
                                            label = {
                                                Text(
                                                    tr(
                                                        "${formatNum(count)} دور",
                                                        "$count ${if (count == 1) "Round" else "Rounds"}",
                                                    )
                                                )
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Alphabet Selection Grid
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val titleText = if (settings.letterPickMode == LetterPickMode.RANDOM_FROM_SELECTED) {
                                tr(
                                    "حروف مجاز الفبا (${formatNum(settings.selectedLetters.size)} حرف)",
                                    "Allowed Letters (${formatNum(settings.selectedLetters.size)})",
                                )
                            } else {
                                tr(
                                    "انتخاب حرف شروع: «${settings.manualLetter}»",
                                    "Starting Letter: «${settings.manualLetter}»",
                                )
                            }
                            Text(
                                text = titleText,
                                style = MaterialTheme.typography.titleSmall,
                            )
                            if (settings.letterPickMode == LetterPickMode.RANDOM_FROM_SELECTED) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(onClick = onSelectAllLetters) {
                                        Text(tr("همه", "All"), style = MaterialTheme.typography.labelMedium)
                                    }
                                    TextButton(onClick = onSelectPopularLetters) {
                                        Text(tr("پرکاربرد", "Popular"), style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }

                        val rows = PERSIAN_ALPHABET.chunked(8)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            rows.forEach { rowLetters ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    rowLetters.forEach { letter ->
                                        val isSelected = if (settings.letterPickMode == LetterPickMode.RANDOM_FROM_SELECTED) {
                                            letter in settings.selectedLetters
                                        } else {
                                            letter == settings.manualLetter
                                        }
                                        SettingsAlphabetCell(
                                            letter = letter,
                                            selected = isSelected,
                                            onClick = {
                                                if (settings.letterPickMode == LetterPickMode.RANDOM_FROM_SELECTED) {
                                                    onToggleLetter(letter)
                                                } else {
                                                    onSetManualLetter(letter)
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

            // Stats & Reset Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = tr("آمار ثبت‌شده", "Recorded Stats"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = tr(
                            "تعداد کل بازی‌ها: ${formatNum(stats.totalGamesPlayed)} • بردها: ${formatNum(stats.totalWins)} • بهترین امتیاز: ${formatNum(stats.highScore)}",
                            "Total Games: ${formatNum(stats.totalGamesPlayed)} • Wins: ${formatNum(stats.totalWins)} • High Score: ${formatNum(stats.highScore)}",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(
                        onClick = { showResetDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error,
                        ),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(tr("  بازنشانی آمار بازی", "  Reset Game Stats"))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(tr("بازنشانی آمار", "Reset Stats")) },
            text = {
                Text(
                    tr(
                        "آیا مطمئن هستید که می‌خواهید آمار بردها و بهترین امتیاز خود را صفر کنید؟",
                        "Are you sure you want to reset your win count and high scores?",
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetStats()
                        showResetDialog = false
                    }
                ) {
                    Text(tr("بله، پاک کن", "Yes, Reset"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(tr("انصراف", "Cancel"))
                }
            },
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
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        modifier = Modifier.bouncyPressScale(interaction, pressedScale = 0.92f),
    ) {
        Icon(
            imageVector = Icons.Rounded.MusicNote,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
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
        targetValue = if (selected) com.example.ui.theme.AmirzaWoodTop else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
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
            color = if (selected) com.example.ui.theme.AmirzaWoodLip else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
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
                color = if (selected) com.example.ui.theme.AmirzaWoodInk else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
        }
    }
}
