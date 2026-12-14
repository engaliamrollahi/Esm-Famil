package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.games.PlayGamesState
import com.example.model.AchievementDifficulty
import com.example.model.AchievementGroup
import com.example.model.AchievementIconKind
import com.example.model.AchievementProgress
import com.example.model.PersianTextHelper
import com.example.ui.components.Game3DSurfaceCard
import com.example.ui.components.SectionInfoBadgeButton
import com.example.ui.components.cardSurfaceAccent
import com.example.ui.components.categoryIcon
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.formatNum
import com.example.ui.localization.tr
import com.example.ui.theme.PersianTeal
import com.example.ui.theme.PersianTealDark
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.ScoreTenGreen
import com.example.ui.theme.ScoreTenGreenBg
import com.example.ui.theme.TerracottaRose

private enum class AchievementStatusFilter {
    ALL,
    UNLOCKED,
    LOCKED,
}

@Composable
fun AchievementsScreen(
    achievements: List<AchievementProgress>,
    playGamesState: PlayGamesState,
    onSignInPlayGames: () -> Unit,
    onSyncPlayGames: () -> Unit,
    onOpenPlayGamesUi: () -> Unit,
    onDismissPlayGamesStatus: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val lang = currentAppLanguage()
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedGroup by rememberSaveable { mutableStateOf<AchievementGroup?>(null) }
    var statusFilter by rememberSaveable { mutableStateOf(AchievementStatusFilter.ALL) }
    var inspectedItem by remember { mutableStateOf<AchievementProgress?>(null) }

    val unlockedCount = remember(achievements) { achievements.count { it.isUnlocked } }
    val totalCount = achievements.size.coerceAtLeast(1)
    val completionPercent = ((unlockedCount * 100f) / totalCount.toFloat()).toInt().coerceIn(0, 100)

    val filtered = remember(achievements, searchQuery, selectedGroup, statusFilter, lang) {
        val normQuery = PersianTextHelper.normalize(searchQuery)
        val rawLower = searchQuery.trim().lowercase()
        achievements.filter { item ->
            val groupMatch = selectedGroup == null || item.definition.group == selectedGroup
            val statusMatch = when (statusFilter) {
                AchievementStatusFilter.ALL -> true
                AchievementStatusFilter.UNLOCKED -> item.isUnlocked
                AchievementStatusFilter.LOCKED -> !item.isUnlocked
            }
            val textMatch = if (normQuery.isEmpty() && rawLower.isEmpty()) {
                true
            } else {
                PersianTextHelper.normalize(item.definition.titleFa).contains(normQuery) ||
                    PersianTextHelper.normalize(item.definition.descriptionFa).contains(normQuery) ||
                    item.definition.titleEn.lowercase().contains(rawLower) ||
                    item.definition.descriptionEn.lowercase().contains(rawLower) ||
                    (item.definition.badgeText?.let { PersianTextHelper.normalize(it) == normQuery } == true)
            }
            groupMatch && statusMatch && textMatch
        }
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize(),
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxSize()
                .testTag("achievements_grid"),
        ) {
            // Top App Bar Header
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("achievements_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = tr("بازگشت", "Back"),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr("تالار ۱۰۰ اچیومنت", "100 Achievements Hall"),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = tr(
                                "دستاوردهای بازی و همگام‌سازی با گوگل پلی گیمز",
                                "Track 100 milestones & sync with Google Play Games",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = SaffronGold.copy(alpha = 0.16f),
                    ) {
                        Text(
                            text = "${formatNum(unlockedCount)} / ${formatNum(totalCount)}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = SaffronGold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                    SectionInfoBadgeButton(
                        infoTitle = tr("دستاوردها و همگام‌سازی ابری", "Achievements & Play Games Sync"),
                        infoBody = tr(
                            "۱۰۰ دستاورد پلکانی از سطح آسان تا افسانه‌ای که با بازی کردن و بردن دست‌ها به‌صورت خودکار باز می‌شوند و به شما سکه طلا و XP می‌دهند.",
                            "100 tiered milestones from Easy to Legendary that unlock automatically as you play, awarding gold coins and XP.",
                        ),
                        testTagName = "achievements_header_info_btn",
                    )
                }
            }

            // Overall Progress Hero Banner
            item(span = { GridItemSpan(maxLineSpan) }) {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    border = BorderStroke(1.5.dp, com.example.ui.theme.RoyalGold.copy(alpha = 0.72f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(com.example.ui.theme.RoyalNavy, PersianTealDark))),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(end = 26.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = SaffronGold,
                                        modifier = Modifier.size(44.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.EmojiEvents,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(24.dp),
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = tr("پیشرفت کل اچیومنت‌ها", "Overall Completion"),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                        )
                                        Text(
                                            text = tr(
                                                "${formatNum(unlockedCount)} نشان باز شده از ${formatNum(totalCount)} نشان",
                                                "$unlockedCount of $totalCount achievements unlocked",
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.85f),
                                        )
                                    }
                                }
                                Text(
                                    text = "${formatNum(completionPercent)}٪",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SaffronGold,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (unlockedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f) },
                                color = SaffronGold,
                                trackColor = Color.White.copy(alpha = 0.22f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                            )
                        }
                        SectionInfoBadgeButton(
                            infoTitle = tr("نوار پیشرفت کل دستاوردها", "Overall Achievement Progress"),
                            infoBody = tr(
                                "درصد تکمیل کل ۱۰۰ دستاورد برنامه را نشان می‌دهد. از فیلترهای پایین می‌توانید دستاوردهای بازشده، قفل یا دسته‌بندی دلخواه را جدا ببینید.",
                                "Shows overall completion across all 100 milestones. Use the filters below to inspect unlocked, locked, or category groups.",
                            ),
                            testTagName = "achievements_hero_info_btn",
                            badgeSize = 23.dp,
                            compactCornerHitBox = true,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp),
                        )
                    }
                }
            }

            // Google Play Games Services Card
            item(span = { GridItemSpan(maxLineSpan) }) {
                Game3DSurfaceCard(
                    cornerRadius = 20.dp,
                    borderColor = if (playGamesState.isSignedIn) ScoreTenGreen.copy(alpha = 0.72f) else Color.Unspecified,
                    contentPadding = 14.dp,
                    infoTitle = tr("گوگل پلی گیمز (Google Play Games)", "Google Play Games Services"),
                    infoBody = tr(
                        "با اتصال به Google Play Games نشان‌های افتخار شما در حساب گوگل ذخیره و همگام‌سازی می‌شوند (در حالت منفعل اتصال فقط با لمس دکمه توسط شما انجام می‌شود).",
                        "Sign in to sync unlocked achievements with Google Play Games cloud storage (in Passive mode, connection runs only when you tap sign-in).",
                    ),
                    infoTestTag = "achievements_play_games_info_btn",
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("play_games_card"),
                ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(end = 24.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (playGamesState.isSignedIn) ScoreTenGreenBg else MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(42.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.SportsEsports,
                                        contentDescription = null,
                                        tint = if (playGamesState.isSignedIn) ScoreTenGreen else MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr("گوگل پلی گیمز", "Google Play Games"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = if (playGamesState.isSignedIn) {
                                        val name = playGamesState.playerDisplayName ?: tr("بازیکن", "Player")
                                        tr("متصل با حساب: $name", "Connected as: $name")
                                    } else {
                                        tr(
                                            "برای ثبت و همگام‌سازی ابری نشان‌ها متصل شوید",
                                            "Connect to sync achievements with Google Play Games",
                                        )
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (!playGamesState.isSignedIn && playGamesState.configuredProjectId.isNotBlank()) {
                                    Text(
                                        text = tr(
                                            "شناسه بازی: ${playGamesState.configuredProjectId}  •  پکیج: ${playGamesState.packageName}",
                                            "Project ID: ${playGamesState.configuredProjectId}  •  Package: ${playGamesState.packageName}",
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (playGamesState.signingSha1.isNotBlank()) {
                                        Text(
                                            text = "SHA-1: ${playGamesState.signingSha1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }

                        if (!playGamesState.statusMessage.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                ) {
                                    Text(
                                        text = playGamesState.statusMessage,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.weight(1f),
                                    )
                                    TextButton(onClick = onDismissPlayGamesStatus) {
                                        Text(tr("بستن", "OK"))
                                    }
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (!playGamesState.isSignedIn) {
                                Button(
                                    onClick = onSignInPlayGames,
                                    enabled = !playGamesState.isChecking,
                                    colors = ButtonDefaults.buttonColors(containerColor = ScoreTenGreen),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("play_games_signin_button"),
                                ) {
                                    if (playGamesState.isChecking) {
                                        androidx.compose.material3.CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.SportsEsports,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(
                                        text = if (playGamesState.isChecking) {
                                            tr("در حال اتصال...", "Connecting...")
                                        } else {
                                            tr("اتصال به Play Games", "Connect Play Games")
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            } else {
                                OutlinedButton(
                                    onClick = onSyncPlayGames,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("play_games_sync_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Sync,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(
                                        text = tr("همگام‌سازی", "Sync"),
                                        maxLines = 1,
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = onOpenPlayGamesUi,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("play_games_open_ui_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = tr("نمای پلی گیمز", "Play Games UI"),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                }
            }

            // Search & Filter Controls
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(tr("جستجو در ۱۰۰ اچیومنت...", "Search 100 achievements...")) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Clear, contentDescription = tr("پاک کردن", "Clear"))
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("achievements_search_field"),
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = statusFilter == AchievementStatusFilter.ALL,
                                onClick = { statusFilter = AchievementStatusFilter.ALL },
                                label = { Text(tr("همه (${formatNum(totalCount)})", "All ($totalCount)")) },
                            )
                        }
                        item {
                            FilterChip(
                                selected = statusFilter == AchievementStatusFilter.UNLOCKED,
                                onClick = { statusFilter = AchievementStatusFilter.UNLOCKED },
                                label = { Text(tr("بازشده (${formatNum(unlockedCount)})", "Unlocked ($unlockedCount)")) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ScoreTenGreenBg,
                                    selectedLabelColor = ScoreTenGreen,
                                ),
                            )
                        }
                        item {
                            val lockedCount = (totalCount - unlockedCount).coerceAtLeast(0)
                            FilterChip(
                                selected = statusFilter == AchievementStatusFilter.LOCKED,
                                onClick = { statusFilter = AchievementStatusFilter.LOCKED },
                                label = { Text(tr("قفل‌شده (${formatNum(lockedCount)})", "Locked ($lockedCount)")) },
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = selectedGroup == null,
                                onClick = { selectedGroup = null },
                                label = { Text(tr("همه دسته‌ها", "All Groups")) },
                            )
                        }
                        items(AchievementGroup.entries) { group ->
                            FilterChip(
                                selected = selectedGroup == group,
                                onClick = {
                                    selectedGroup = if (selectedGroup == group) null else group
                                },
                                label = { Text(tr(group.titleFa, group.titleEn)) },
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Game3DSurfaceCard(
                        cornerRadius = 20.dp,
                        contentPadding = 0.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(36.dp),
                            )
                            Text(
                                text = tr("اچیومنتی با این فیلتر پیدا نشد", "No achievements match your filter"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            } else {
                items(
                    items = filtered,
                    key = { it.definition.id },
                ) { item ->
                    AchievementGridTile(
                        item = item,
                        onClick = { inspectedItem = item },
                    )
                }
            }
        }
    }

    inspectedItem?.let { item ->
        val def = item.definition
        AlertDialog(
            onDismissRequest = { inspectedItem = null },
            icon = {
                AchievementBadgeGraphic(
                    item = item,
                    size = 64.dp,
                )
            },
            title = {
                Text(
                    text = tr(def.titleFa, def.titleEn),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (item.isUnlocked) ScoreTenGreenBg else MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            text = if (item.isUnlocked) {
                                tr("باز شده", "Unlocked")
                            } else {
                                tr("در حال پیشرفت", "In Progress")
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (item.isUnlocked) ScoreTenGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                    }
                    Text(
                        text = tr(def.descriptionFa, def.descriptionEn),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                    )
                    LinearProgressIndicator(
                        progress = { item.progressFraction },
                        color = if (item.isUnlocked) ScoreTenGreen else SaffronGold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp)),
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val diffAccent = difficultyAccentColor(def.difficulty)
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = diffAccent.copy(alpha = 0.16f),
                        ) {
                            Text(
                                text = tr(def.difficulty.titleFa, def.difficulty.titleEn),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = diffAccent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = RoyalGold.copy(alpha = 0.18f),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MonetizationOn,
                                    contentDescription = null,
                                    tint = RoyalGold,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = tr(
                                        "+${formatNum(def.coinReward)} سکه",
                                        "+${formatNum(def.coinReward)} coins",
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                    Text(
                        text = "${formatNum(item.clampedCurrent)} / ${formatNum(item.target)}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { inspectedItem = null }) {
                    Text(tr("بستن", "Close"))
                }
            },
        )
    }
}

@Composable
private fun AchievementGridTile(
    item: AchievementProgress,
    onClick: () -> Unit,
) {
    val def = item.definition
    val unlocked = item.isUnlocked
    val accent = groupAccentColor(def.group)

    val visibleAccent = cardSurfaceAccent(accent)
    val visibleGreen = cardSurfaceAccent(ScoreTenGreen)
    val visibleDiff = cardSurfaceAccent(difficultyAccentColor(def.difficulty))

    Game3DSurfaceCard(
        onClick = onClick,
        cornerRadius = 20.dp,
        borderColor = if (unlocked) visibleAccent.copy(alpha = 0.8f) else Color.Unspecified,
        lipHeight = if (unlocked) 3.5.dp else 2.5.dp,
        contentPadding = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("achievement_card_${def.id}"),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.align(Alignment.Center)) {
                    AchievementBadgeGraphic(
                        item = item,
                        size = 52.dp,
                    )
                }
                Icon(
                    imageVector = if (unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (unlocked) visibleGreen else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.TopEnd),
                )
            }

            Text(
                text = tr(def.titleFa, def.titleEn),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = tr(def.descriptionFa, def.descriptionEn),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            LinearProgressIndicator(
                progress = { item.progressFraction },
                color = if (unlocked) visibleGreen else visibleAccent,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.24f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp)),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${formatNum(item.clampedCurrent)} / ${formatNum(item.target)}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (unlocked) visibleGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = RoyalGold.copy(alpha = 0.22f),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = null,
                            tint = RoyalGold,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = "+${formatNum(def.coinReward)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
            Text(
                text = tr(def.difficulty.titleFa, def.difficulty.titleEn),
                style = MaterialTheme.typography.labelSmall,
                color = visibleDiff,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun AchievementBadgeGraphic(
    item: AchievementProgress,
    size: androidx.compose.ui.unit.Dp,
) {
    val def = item.definition
    val unlocked = item.isUnlocked
    val accent = groupAccentColor(def.group)
    val bgBrush = if (unlocked) {
        Brush.linearGradient(listOf(accent, accent.copy(alpha = 0.72f)))
    } else {
        Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.surfaceVariant,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
            )
        )
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(bgBrush),
    ) {
        if (def.badgeText != null) {
            Text(
                text = def.badgeText,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (unlocked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Icon(
                imageVector = achievementVector(item),
                contentDescription = null,
                tint = if (unlocked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(size * 0.54f),
            )
        }
    }
}

private fun achievementVector(item: AchievementProgress): ImageVector {
    val def = item.definition
    def.categoryRef?.let { return categoryIcon(it) }
    return when (def.iconKind) {
        AchievementIconKind.TROPHY -> Icons.Rounded.EmojiEvents
        AchievementIconKind.STAR -> Icons.Rounded.Star
        AchievementIconKind.LETTER -> Icons.Rounded.Star
        AchievementIconKind.CATEGORY -> Icons.Rounded.EmojiEvents
        AchievementIconKind.BOLT -> Icons.Rounded.Bolt
        AchievementIconKind.CROWN -> Icons.Rounded.WorkspacePremium
        AchievementIconKind.BOOK -> Icons.Rounded.AutoStories
        AchievementIconKind.FLAME -> Icons.Rounded.LocalFireDepartment
        AchievementIconKind.SHIELD -> Icons.Rounded.Shield
        AchievementIconKind.DIAMOND -> Icons.Rounded.Diamond
    }
}

private fun groupAccentColor(group: AchievementGroup): Color {
    return when (group) {
        AchievementGroup.MILESTONES -> SaffronGold
        AchievementGroup.LETTERS -> PersianTeal
        AchievementGroup.CATEGORIES -> Color(0xFF2E7D32)
        AchievementGroup.PRECISION -> TerracottaRose
        AchievementGroup.MASTERY -> Color(0xFF6A1B9A)
    }
}

private fun difficultyAccentColor(difficulty: AchievementDifficulty): Color {
    return when (difficulty) {
        AchievementDifficulty.EASY -> ScoreTenGreen
        AchievementDifficulty.MEDIUM -> PersianTeal
        AchievementDifficulty.HARD -> SaffronGold
        AchievementDifficulty.EPIC -> Color(0xFF7C3AED)
        AchievementDifficulty.LEGENDARY -> TerracottaRose
    }
}
