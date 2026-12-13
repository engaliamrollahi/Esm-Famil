package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DailyChallengeUiState
import com.example.model.LocalCacheStatus
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.formatDuration
import com.example.ui.localization.formatNum
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.localization.trTone
import com.example.ui.theme.EmeraldPlay
import com.example.ui.theme.EmeraldPlayLip
import com.example.ui.theme.EmeraldPlayTop
import com.example.ui.theme.PersianTeal
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldLip
import com.example.ui.theme.RoyalGoldTop
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.ScoreTenGreen

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyChallengeHomeCard(
    dailyState: DailyChallengeUiState,
    onStartDailyChallenge: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = currentAppLanguage()
    val spec = dailyState.spec
    val submission = dailyState.localSubmission

    Game3DSurfaceCard(
        containerColor = RoyalNavy,
        borderColor = RoyalGold.copy(alpha = 0.85f),
        lipColor = RoyalGoldLip.copy(alpha = 0.6f),
        infoTitle = tr("راهنمای چالش روزانه", "Daily Challenge Guide"),
        infoBody = tr(
            "هر روز یک حرف یکتا و ۵ دسته‌بندی ویژه برای همه بازیکنان انتخاب می‌شود. یک دور سریع بازی کنید و نتیجه خود را در رده‌بندی جهانی امروز ثبت نمایید.",
            "Every day locks one shared target letter and 5 categories for all players. Complete the daily round to compete on the Global Leaderboard.",
        ),
        infoHighlights = listOf(
            tr("شامل رده‌بندی کشوری/جهانی بر اساس امتیاز و زمان", "Global ranking by score and completion time"),
            tr("ذخیره آفلاین و همگام‌سازی خودکار هنگام اتصال", "Saves locally & syncs online automatically"),
        ),
        infoTestTag = "daily_challenge_info_btn",
        modifier = modifier.testTag("daily_challenge_card"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        tint = RoyalGoldTop,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = trTone("چالش روزانه اسم فامیل", "چالشِ داغِ امروز 🔥", "Daily Challenge"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                    )
                }
                Text(
                    text = trTone(
                        "حرف یکتای امروز و ۵ بخش ویژه (${spec.dateKey})",
                        "حرفِ شانسِ امروز و ۵ خونه ویژه (${spec.dateKey})",
                        "Today's unique letter & 5 categories (${spec.dateKey})",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = RoyalGoldTop.copy(alpha = 0.92f),
                )
            }
            LetterTileBadge(letter = spec.targetLetter, size = 48.dp)
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("daily_challenge_categories"),
        ) {
            spec.categories.forEach { category ->
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.4f)),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    ) {
                        Icon(
                            imageVector = categoryIcon(category),
                            contentDescription = null,
                            tint = RoyalGoldTop,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = category.title(lang),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White.copy(alpha = 0.1f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (submission != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(
                                "امتیاز امروز شما: ${formatNum(submission.score)} (${formatNum(submission.validCount)}/۵ صحیح)",
                                "Today's Score: ${formatNum(submission.score)} (${formatNum(submission.validCount)}/5 valid)",
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Text(
                            text = if (!submission.syncedToCloud) {
                                tr(
                                    "ذخیره شده در دستگاه • در انتظار همگام‌سازی کلود",
                                    "Saved offline • Pending cloud sync",
                                )
                            } else {
                                tr(
                                    "زمان ثبت‌شده: ${formatDuration(submission.elapsedSeconds, lang)}",
                                    "Completion time: ${formatDuration(submission.elapsedSeconds, lang)}",
                                )
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = RoyalGoldTop.copy(alpha = 0.85f),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = RoyalGold,
                        modifier = Modifier.testTag("daily_global_rank_badge"),
                    ) {
                        Text(
                            text = if (dailyState.globalRank != null && dailyState.totalParticipants > 0) {
                                tr(
                                    "رتبه #${formatNum(dailyState.globalRank)} از ${formatNum(dailyState.totalParticipants)}",
                                    "Rank #${formatNum(dailyState.globalRank)}/${formatNum(dailyState.totalParticipants)}",
                                )
                            } else {
                                tr("ثبت‌شده", "Recorded")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalNavy,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                } else {
                    Text(
                        text = tr(
                            "مهلت ${formatDuration(spec.timerSeconds, lang)} • رقابت در جدول رتبه جهانی امروز",
                            "${formatDuration(spec.timerSeconds, lang)} limit • Compete on today's global leaderboard",
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.88f),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Game3DButton(
                text = if (submission != null) {
                    trTone("بهبود رکورد امروز", "بیا رکوردمونو بشکنیم! 💪", "Play Daily Again")
                } else {
                    trTone("شروع چالش روزانه", "بریم تو دلِ چالش! 🚀", "Play Daily")
                },
                onClick = onStartDailyChallenge,
                icon = Icons.Rounded.PlayArrow,
                topColor = EmeraldPlayTop,
                bottomColor = EmeraldPlay,
                lipColor = EmeraldPlayLip,
                lipHeight = 4.dp,
                cornerRadius = 14.dp,
                testTagName = "daily_challenge_play_button",
                modifier = Modifier.weight(1.2f),
            )
            OutlinedButton(
                onClick = onOpenLeaderboard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.3.dp, RoyalGold),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalGoldTop),
                modifier = Modifier
                    .weight(0.9f)
                    .minimumInteractiveComponentSize()
                    .testTag("daily_leaderboard_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Leaderboard,
                    contentDescription = tr("جدول رده‌بندی جهانی", "Global leaderboard"),
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = tr("جدول جهانی", "Rankings"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun OfflineCacheStatusPill(
    cacheStatus: LocalCacheStatus,
    onSyncNow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasPending = cacheStatus.hasPendingProgressSync || cacheStatus.pendingDailySyncCount > 0
    val isCached = cacheStatus.categoriesCachedCount > 0
    val accent = if (hasPending) SaffronGold else ScoreTenGreen
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("offline_cache_status_pill"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = when {
                        hasPending -> Icons.Rounded.CloudSync
                        isCached -> Icons.Rounded.OfflinePin
                        else -> Icons.Rounded.CloudDone
                    },
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = if (hasPending) {
                        tr(
                            "${formatNum(cacheStatus.categoriesCachedCount)} دسته‌بندی آفلاین آماده • تغییرات محلی در انتظار همگام‌سازی",
                            "${formatNum(cacheStatus.categoriesCachedCount)} categories cached offline • Pending cloud sync",
                        )
                    } else {
                        tr(
                            "${formatNum(cacheStatus.categoriesCachedCount)} دسته‌بندی و پیشرفت شما آفلاین آماده است",
                            "${formatNum(cacheStatus.categoriesCachedCount)} categories & progress ready offline",
                        )
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            if (hasPending) {
                TextButton(
                    onClick = onSyncNow,
                    modifier = Modifier.testTag("sync_offline_progress_button"),
                ) {
                    Text(
                        text = tr("همگام‌سازی", "Sync"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = PersianTeal,
                    )
                }
            }
        }
    }
}

@Composable
fun DailyLeaderboardDialog(
    dailyState: DailyChallengeUiState,
    localUserId: String,
    isSignedIn: Boolean,
    onRefresh: () -> Unit,
    onSignInAndSync: () -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = currentAppLanguage()
    val effectiveLocalId = localUserId.ifBlank { "local_offline_player" }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("daily_leaderboard_dialog"),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = RoyalGold,
                        modifier = Modifier.size(24.dp),
                    )
                    Column {
                        Text(
                            text = tr("رده‌بندی جهانی چالش روزانه", "Daily Global Leaderboard"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = dailyState.spec.dateKey,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LetterTileBadge(letter = dailyState.spec.targetLetter, size = 34.dp)
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("daily_leaderboard_refresh_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = tr("به‌روزرسانی رده‌بندی", "Refresh leaderboard"),
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (dailyState.globalRank != null && dailyState.totalParticipants > 0) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RoyalNavy,
                        border = BorderStroke(1.dp, RoyalGold),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = tr(
                                "رتبه جهانی شما امروز: #${formatNum(dailyState.globalRank)} از ${formatNum(dailyState.totalParticipants)} بازیکن",
                                "Your Global Rank Today: #${formatNum(dailyState.globalRank)} of ${formatNum(dailyState.totalParticipants)} players",
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = RoyalGoldTop,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }

                if (dailyState.isOfflineFallback && !isSignedIn) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SaffronGold.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = tr(
                                    "برای ثبت در جدول جهانی و دیدن رتبه‌های آنلاین وارد گوگل شوید.",
                                    "Sign in with Google to post & view live global ranks.",
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = onSignInAndSync) {
                                Text(tr("ورود", "Sign In"), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (dailyState.isLoadingLeaderboard) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(32.dp))
                    }
                } else if (dailyState.leaderboard.isEmpty()) {
                    Text(
                        text = trTone(
                            "هنوز شرکت‌کننده‌ای برای چالش امروز ثبت نشده است. اولین نفر باشید!",
                            "هنوز کسی پاشو نذاشته تو میدونِ امروز! اولین شاگرد اول خودت باش 😎",
                            "No entries recorded for today's challenge yet. Be the first!",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                    ) {
                        items(
                            items = dailyState.leaderboard,
                            key = { "${it.userId}_${it.rank}" },
                        ) { entry ->
                            val isMe = entry.userId == effectiveLocalId || entry.userId == localUserId
                            val medalColor = when (entry.rank) {
                                1 -> RoyalGold
                                2 -> Color(0xFFB0BEC5)
                                3 -> Color(0xFFCD7F32)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isMe) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                },
                                border = if (isMe) BorderStroke(1.2.dp, RoyalGold) else null,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = medalColor,
                                            modifier = Modifier.size(28.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = formatNum(entry.rank),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (entry.rank <= 3) RoyalNavy else MaterialTheme.colorScheme.onSurface,
                                                )
                                            }
                                        }
                                        PlayerAvatarBadge(
                                            avatar = entry.avatar,
                                            size = 32.dp,
                                            useOpponentPalette = !isMe,
                                            photoBase64 = entry.customPhotoBase64,
                                            photoUrl = entry.photoUrl,
                                        )
                                        Column {
                                            Text(
                                                text = if (isMe) "${entry.displayName} (${tr("شما", "You")})" else entry.displayName,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            val pendingSuffix = if (entry.isLocalPending) {
                                                tr(" • آفلاین", " • Pending")
                                            } else {
                                                ""
                                            }
                                            Text(
                                                text = "${formatNum(entry.validCount)}/۵ • ${formatDuration(entry.elapsedSeconds, lang)}$pendingSuffix",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    ScorePill(score = entry.score)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("بستن", "Close"))
            }
        },
    )
}
