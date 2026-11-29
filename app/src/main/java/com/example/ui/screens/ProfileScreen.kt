package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppStats
import com.example.model.HonorBadge
import com.example.model.LevelProgression
import com.example.model.PlayerAvatar
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.avatarIcon
import com.example.ui.components.badgeIcon
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.formatNum
import com.example.ui.localization.localizedNextTitle
import com.example.ui.localization.localizedPlayerName
import com.example.ui.localization.localizedTitle
import com.example.ui.localization.requirement
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.theme.PersianTeal
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.ScoreTenGreen
import com.example.ui.theme.ScoreTenGreenBg

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    stats: AppStats,
    onUpdateProfile: (String, PlayerAvatar) -> Unit,
    achievementsUnlockedCount: Int = 0,
    achievementsTotalCount: Int = 100,
    isPlayGamesConnected: Boolean = false,
    onOpenAchievements: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var showEditDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val lang = currentAppLanguage()
    val levelInfo = stats.levelInfo
    val unlockedCount = stats.unlockedBadges.size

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
                .testTag("profile_screen"),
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
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
                Column {
                    Text(
                        text = tr("پروفایل کاربری و رتبه‌بندی", "Player Profile & Rank"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = tr("سطح بازیکن، امتیازات کلی و نشان‌های افتخار", "Level, career stats, and honor badges"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            PlayerAvatarBadge(avatar = stats.avatar, size = 62.dp)
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = localizedPlayerName(stats.playerName, lang),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = SaffronGold,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = tr(
                                                "سطح ${formatNum(levelInfo.level)}: ${levelInfo.localizedTitle(lang)}",
                                                "Level ${formatNum(levelInfo.level)}: ${levelInfo.localizedTitle(lang)}",
                                            ),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        )
                                    }
                                }
                            }
                        }

                        IconButton(
                            onClick = { showEditDialog = true },
                            modifier = Modifier.testTag("edit_profile_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = tr("ویرایش پروفایل", "Edit profile"),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = tr("پیشرفت سطح (بر اساس بردها)", "Level Progress (by Wins)"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = if (levelInfo.isMaxLevel) {
                                    tr("بالاترین سطح!", "Max Level!")
                                } else {
                                    val rem = levelInfo.winsRemaining(stats.totalWins)
                                    val nextTitle = levelInfo.localizedNextTitle(lang).orEmpty()
                                    tr(
                                        "${formatNum(rem)} برد تا «$nextTitle»",
                                        "${formatNum(rem)} ${if (rem == 1) "win" else "wins"} to «$nextTitle»",
                                    )
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { levelInfo.progressFraction(stats.totalWins) },
                            color = SaffronGold,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                        )
                    }
                }
            }

            Text(
                text = tr("عملکرد و امتیازات کلی", "Overall Performance"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ProfileStatBox(
                    label = tr("امتیاز کلی", "Career Score"),
                    value = formatNum(stats.totalCareerScore),
                    accent = PersianTeal,
                    modifier = Modifier.weight(1f),
                )
                ProfileStatBox(
                    label = tr("تعداد بردها", "Total Wins"),
                    value = formatNum(stats.totalWins),
                    accent = ScoreTenGreen,
                    modifier = Modifier.weight(1f),
                )
                ProfileStatBox(
                    label = tr("نرخ برد", "Win Rate"),
                    value = "${formatNum(stats.winRatePercent)}${tr("٪", "%")}",
                    accent = SaffronGold,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ProfileStatBox(
                    label = tr("کل بازی‌ها", "Matches Played"),
                    value = formatNum(stats.totalGamesPlayed),
                    accent = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                ProfileStatBox(
                    label = tr("بهترین امتیاز دست", "Best Match"),
                    value = formatNum(stats.highScore),
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                )
                ProfileStatBox(
                    label = tr("رکورد برد پیاپی", "Best Streak"),
                    value = formatNum(stats.bestWinStreak),
                    accent = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f),
                )
            }

            // 100 Achievements & Google Play Games Card
            Card(
                onClick = onOpenAchievements,
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("profile_achievements_button"),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = SaffronGold.copy(alpha = 0.16f),
                            modifier = Modifier.size(46.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = tr("اچیومنت‌ها", "Achievements"),
                                    tint = SaffronGold,
                                    modifier = Modifier.size(25.dp),
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = tr("تالار ۱۰۰ اچیومنت و پلی گیمز", "100 Achievements & Play Games"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = tr(
                                    "${formatNum(achievementsUnlockedCount)} از ${formatNum(achievementsTotalCount)} دستاورد باز شده",
                                    "${formatNum(achievementsUnlockedCount)} of ${formatNum(achievementsTotalCount)} milestones unlocked",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (isPlayGamesConnected) {
                                ScoreTenGreenBg
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SportsEsports,
                                    contentDescription = null,
                                    tint = if (isPlayGamesConnected) ScoreTenGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = if (isPlayGamesConnected) {
                                        tr("متصل", "Connected")
                                    } else {
                                        tr("مشاهده", "Open")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPlayGamesConnected) ScoreTenGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    val target = achievementsTotalCount.coerceAtLeast(1)
                    LinearProgressIndicator(
                        progress = { (achievementsUnlockedCount.toFloat() / target.toFloat()).coerceIn(0f, 1f) },
                        color = SaffronGold,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MilitaryTech,
                        contentDescription = null,
                        tint = SaffronGold,
                    )
                    Text(
                        text = tr("نشان‌های افتخار", "Honor Badges"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = tr(
                        "${formatNum(unlockedCount)} از ${formatNum(HonorBadge.entries.size)} باز شده",
                        "${formatNum(unlockedCount)} of ${formatNum(HonorBadge.entries.size)} unlocked",
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HonorBadge.entries.forEach { badge ->
                    val unlocked = badge.isUnlocked(stats)
                    val progress = badge.currentProgress(stats).coerceAtMost(badge.targetValue)
                    HonorBadgeCard(
                        badge = badge,
                        unlocked = unlocked,
                        progress = progress,
                    )
                }
            }

            Text(
                text = tr("مسیر سطوح بازیکن", "Level Tiers Roadmap"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp),
            )

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(14.dp),
                ) {
                    LevelProgression.allTiers().forEach { tier ->
                        val reached = stats.totalWins >= tier.minWins
                        val isCurrent = tier.level == levelInfo.level
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                isCurrent -> MaterialTheme.colorScheme.primary
                                reached -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            },
                        ) {
                            Text(
                                text = tr(
                                    "سطح ${formatNum(tier.level)}: ${tier.localizedTitle(lang)} (${formatNum(tier.minWins)}+ برد)",
                                    "Lv.${formatNum(tier.level)}: ${tier.localizedTitle(lang)} (${formatNum(tier.minWins)}+ wins)",
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                color = when {
                                    isCurrent -> MaterialTheme.colorScheme.onPrimary
                                    reached -> MaterialTheme.colorScheme.onPrimaryContainer
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            initialName = stats.playerName,
            initialAvatar = stats.avatar,
            onDismiss = { showEditDialog = false },
            onSave = { name, avatar ->
                onUpdateProfile(name, avatar)
                showEditDialog = false
            },
        )
    }
}

@Composable
private fun ProfileStatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = accent,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun HonorBadgeCard(
    badge: HonorBadge,
    unlocked: Boolean,
    progress: Int,
) {
    val lang = currentAppLanguage()
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (unlocked) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            },
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (unlocked) SaffronGold.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("badge_card_${badge.id}"),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = if (unlocked) SaffronGold.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (unlocked) badgeIcon(badge) else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = if (unlocked) SaffronGold else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp),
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
                    Text(
                        text = badge.title(lang),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (unlocked) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = ScoreTenGreenBg,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = ScoreTenGreen,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = tr("کسب شده", "Unlocked"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ScoreTenGreen,
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "${formatNum(progress)} / ${formatNum(badge.targetValue)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Text(
                    text = badge.requirement(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditProfileDialog(
    initialName: String,
    initialAvatar: PlayerAvatar,
    onDismiss: () -> Unit,
    onSave: (String, PlayerAvatar) -> Unit,
) {
    val lang = currentAppLanguage()
    var nameInput by remember { mutableStateOf(initialName) }
    var selectedAvatar by remember { mutableStateOf(initialAvatar) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("ویرایش پروفایل", "Edit Profile")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { if (it.length <= 24) nameInput = it },
                    label = { Text(tr("نام بازیکن", "Player Name")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_name_input"),
                )
                Text(
                    text = tr("انتخاب آواتار:", "Choose Avatar:"),
                    style = MaterialTheme.typography.labelLarge,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PlayerAvatar.entries.forEach { avatar ->
                        FilterChip(
                            selected = selectedAvatar == avatar,
                            onClick = { selectedAvatar = avatar },
                            leadingIcon = {
                                Icon(
                                    imageVector = avatarIcon(avatar),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            label = { Text(avatar.title(lang)) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(nameInput, selectedAvatar) },
                modifier = Modifier.testTag("save_profile_button"),
            ) {
                Text(tr("ذخیره", "Save"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("انصراف", "Cancel"))
            }
        },
    )
}
