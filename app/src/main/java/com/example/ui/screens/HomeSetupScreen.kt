package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LooksTwo
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DailyChallengeEngine
import com.example.model.AppStats
import com.example.model.DailyChallengeUiState
import com.example.model.DiscoveredPeer
import com.example.model.EnergyState
import com.example.model.GameMode
import com.example.model.GameSettings
import com.example.model.GameVariant
import com.example.model.LetterPickMode
import com.example.model.LocalCacheStatus
import com.example.model.LocalConnectionStatus
import com.example.model.LocalLobbyState
import com.example.model.LocalRole
import com.example.model.LocalTransportType
import com.example.model.OnlineLobbyState
import com.example.model.OnlineRoomStatus
import com.example.model.PlayerGender
import com.example.model.REFEREE_AUTO
import com.example.model.REFEREE_SELF
import com.example.ui.components.DailyChallengeHomeCard
import com.example.ui.components.DailyCoffeeEnergyBarCard
import com.example.ui.components.Game3DButton
import com.example.ui.components.Game3DSurfaceCard
import com.example.ui.components.LetterTileBadge
import com.example.ui.components.LocalNetworkLobbyCard
import com.example.ui.components.OfflineCacheStatusPill
import com.example.ui.components.OnlineLobbyCard
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.RoyalHudTopBar
import com.example.ui.components.SectionCrownHeader
import com.example.ui.components.bouncyPressScale
import com.example.ui.localization.badge
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.formatDuration
import com.example.ui.localization.formatNum
import com.example.ui.localization.localizedPlayerName
import com.example.ui.localization.localizedTitle
import com.example.ui.localization.shortSubtitle
import com.example.ui.localization.subtitle
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.theme.EmeraldPlay
import com.example.ui.theme.EmeraldPlayLip
import com.example.ui.theme.EmeraldPlayTop
import com.example.ui.theme.LapisBlue
import com.example.ui.theme.PersianTeal
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldLip
import com.example.ui.theme.RoyalGoldTop
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.RoyalNavyDark
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.ScoreTenGreen

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeSetupScreen(
    settings: GameSettings,
    stats: AppStats,
    selectedGameMode: GameMode,
    localLobbyState: LocalLobbyState,
    onlineLobbyState: OnlineLobbyState = OnlineLobbyState(),
    isBluetoothSupported: Boolean,
    isBluetoothEnabled: Boolean,
    missingBluetoothHostPermissions: () -> List<String>,
    missingBluetoothScanPermissions: () -> List<String>,
    onSelectGameMode: (GameMode) -> Unit,
    onSelectGameVariant: (GameVariant) -> Unit = {},
    onSelectLocalTransport: (LocalTransportType) -> Unit,
    onStartLocalHosting: () -> Unit,
    onStartLocalDiscovery: () -> Unit,
    onConnectLocalPeer: (DiscoveredPeer) -> Unit,
    onConnectDirectWifi: (String, Int) -> Unit,
    onSelectLocalReferee: (String) -> Unit = {},
    onDisconnectLocalLobby: () -> Unit,
    onSelectSoloReferee: (String) -> Unit = {},
    onGoogleSignIn: (Context) -> Unit = {},
    onCreateOnlineRoom: () -> Unit = {},
    onJoinOnlineRoom: (String) -> Unit = {},
    onSelectOnlineReferee: (String) -> Unit = {},
    onLeaveOnlineRoom: () -> Unit = {},
    onClearOnlineError: () -> Unit = {},
    onStartGame: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit = {},
    achievementsUnlockedCount: Int = 0,
    achievementsTotalCount: Int = 100,
    isPlayGamesConnected: Boolean = false,
    onOpenAchievements: () -> Unit = {},
    dailyChallengeState: DailyChallengeUiState = DailyChallengeUiState(spec = DailyChallengeEngine.generateForDate()),
    localCacheStatus: LocalCacheStatus = LocalCacheStatus(),
    onStartDailyChallenge: () -> Unit = {},
    onOpenDailyLeaderboard: () -> Unit = {},
    onSyncOfflineProgress: () -> Unit = {},
    energyState: EnergyState = EnergyState(),
    onOpenTiredDialog: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val lang = currentAppLanguage()
    val context = LocalContext.current

    val profileInteraction = remember { MutableInteractionSource() }
    val achievementsInteraction = remember { MutableInteractionSource() }
    val rulesChipInteraction = remember { MutableInteractionSource() }

    val tileFloat = remember { Animatable(-10f) }
    val ctaIntroScale = remember { Animatable(0.95f) }
    LaunchedEffect(Unit) {
        tileFloat.animateTo(
            targetValue = 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            ),
        )
    }
    LaunchedEffect(selectedGameMode) {
        ctaIntroScale.snapTo(0.96f)
        ctaIntroScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }

    val levelInfo = stats.levelInfo

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Royal Top Currency & Crown HUD Strip
            RoyalHudTopBar(
                level = levelInfo.level,
                careerScore = stats.totalCareerScore,
                winStreak = stats.currentWinStreak,
                onOpenProfile = onOpenProfile,
                onOpenAchievements = onOpenAchievements,
                coins = stats.coins,
                energyRemaining = energyState.clampedEnergy,
                energyMax = energyState.maxEnergy,
                onEnergyClick = onOpenTiredDialog,
            )

            DailyCoffeeEnergyBarCard(
                energyState = energyState,
                onOpenTiredDialog = onOpenTiredDialog,
            )

            // Royal Hero Arena Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(y = 4.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(RoyalNavyDark),
                )
                Card(
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(1.8.dp, RoyalGold.copy(alpha = 0.72f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_royal_arena_hero),
                            contentDescription = tr("تصویر تالار بازی اسم فامیل", "Esm Famil royal arena illustration"),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            RoyalNavyDark.copy(alpha = 0.25f),
                                            RoyalNavyDark.copy(alpha = 0.88f),
                                        )
                                    )
                                ),
                        )

                        // Floating Carved Wood Tiles Trio in top-end corner
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .graphicsLayer { translationY = tileFloat.value },
                        ) {
                            LetterTileBadge(letter = "ا", size = 32.dp)
                            LetterTileBadge(letter = "س", size = 32.dp)
                            LetterTileBadge(letter = "م", size = 32.dp)
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = RoyalGold,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFF3A1E04),
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = tr("۲۰ بخش • ۳۲ حرف", "20 Categories • 32 Letters"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF3A1E04),
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = tr("دفترچه پادشاهان اسم فامیل", "Royal Esm Famil Arena"),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                            )
                            Text(
                                text = tr(
                                    "رقابت هیجان‌انگیز با ربات هوشمند یا دوستانتان — سریع‌تر از حریف پر کنید!",
                                    "Challenge AI or friends in real-time word duels across all 20 categories!",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = RoyalGoldTop,
                            )
                        }
                    }
                }
            }

            // Player Profile & Crown Rank Card (Royal Medallion Style)
            Game3DSurfaceCard(
                borderColor = RoyalGold.copy(alpha = 0.55f),
                lipColor = RoyalGoldLip.copy(alpha = 0.28f),
                contentPadding = 0.dp,
            ) {
                Surface(
                    onClick = onOpenProfile,
                    interactionSource = profileInteraction,
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .bouncyPressScale(profileInteraction)
                        .testTag("home_profile_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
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
                                PlayerAvatarBadge(
                                    avatar = stats.avatar,
                                    size = 48.dp,
                                    photoBase64 = stats.customPhotoBase64,
                                    photoUrl = stats.googlePhotoUrl,
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = localizedPlayerName(stats.playerName, lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    val ageVal = stats.effectiveAgeYears
                                    val hasDemographicContext = stats.gender != PlayerGender.UNSPECIFIED || ageVal != null
                                    if (hasDemographicContext) {
                                        val greetingFa = buildString {
                                            append("خوش آمدید ")
                                            when (stats.gender) {
                                                PlayerGender.MALE -> append("جناب ")
                                                PlayerGender.FEMALE -> append("بانو ")
                                                PlayerGender.UNSPECIFIED -> Unit
                                            }
                                            append(localizedPlayerName(stats.playerName, lang))
                                            if (ageVal != null) {
                                                append(" • ${formatNum(ageVal)} ساله")
                                            }
                                        }
                                        val greetingEn = buildString {
                                            append("Welcome ")
                                            when (stats.gender) {
                                                PlayerGender.MALE -> append("Mr. ")
                                                PlayerGender.FEMALE -> append("Ms. ")
                                                PlayerGender.UNSPECIFIED -> Unit
                                            }
                                            append(localizedPlayerName(stats.playerName, lang))
                                            if (ageVal != null) {
                                                append(" • Age $ageVal")
                                            }
                                        }
                                        Text(
                                            text = tr(lang, greetingFa, greetingEn),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PersianTeal,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            modifier = Modifier.testTag("home_personalized_greeting"),
                                        )
                                    }
                                    if (stats.googleEmail.isNotBlank()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Email,
                                                contentDescription = null,
                                                tint = LapisBlue,
                                                modifier = Modifier.size(13.dp),
                                            )
                                            Text(
                                                text = stats.googleEmail,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = RoyalGold,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = tr(
                                                "رتبه ${formatNum(levelInfo.level)}: ${levelInfo.localizedTitle(lang)}",
                                                "Rank ${formatNum(levelInfo.level)}: ${levelInfo.localizedTitle(lang)}",
                                            ),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = RoyalNavy,
                                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.65f)),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MilitaryTech,
                                        contentDescription = null,
                                        tint = RoyalGoldTop,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = tr(
                                            "${formatNum(stats.unlockedBadges.size)} نشان",
                                            "${formatNum(stats.unlockedBadges.size)} Badges",
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                }
                            }
                        }

                        LinearProgressIndicator(
                            progress = { levelInfo.progressFraction(stats.totalWins) },
                            color = RoyalGold,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(999.dp)),
                        )
                    }
                }
            }

            // Stats Strip (3D Beveled Stat Badges)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatChipCard(
                    title = tr("امتیاز کلی", "Career Score"),
                    value = formatNum(stats.totalCareerScore),
                    accent = PersianTeal,
                    modifier = Modifier.weight(1f),
                )
                StatChipCard(
                    title = tr("بردها", "Wins"),
                    value = formatNum(stats.totalWins),
                    accent = ScoreTenGreen,
                    modifier = Modifier.weight(1f),
                )
                StatChipCard(
                    title = tr("بهترین امتیاز", "High Score"),
                    value = formatNum(stats.highScore),
                    accent = SaffronGold,
                    modifier = Modifier.weight(1f),
                )
            }

            OfflineCacheStatusPill(
                cacheStatus = localCacheStatus,
                onSyncNow = onSyncOfflineProgress,
            )

            DailyChallengeHomeCard(
                dailyState = dailyChallengeState,
                onStartDailyChallenge = onStartDailyChallenge,
                onOpenLeaderboard = onOpenDailyLeaderboard,
            )

            // 100 Achievements & Google Play Games Showcase Entry Card
            Game3DSurfaceCard(
                borderColor = RoyalGold.copy(alpha = 0.72f),
                lipColor = RoyalGoldLip.copy(alpha = 0.35f),
                contentPadding = 0.dp,
            ) {
                Surface(
                    onClick = onOpenAchievements,
                    interactionSource = achievementsInteraction,
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .bouncyPressScale(achievementsInteraction)
                        .testTag("home_achievements_button"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(RoyalGoldTop, SaffronGold)))
                                .border(1.5.dp, RoyalGoldLip.copy(alpha = 0.55f), CircleShape),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = tr("اچیومنت‌ها", "Achievements"),
                                tint = Color.White,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = tr("۱۰۰ اچیومنت بازی", "100 Achievements"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (isPlayGamesConnected) {
                                        ScoreTenGreen.copy(alpha = 0.16f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.SportsEsports,
                                            contentDescription = null,
                                            tint = if (isPlayGamesConnected) ScoreTenGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(12.dp),
                                        )
                                        Text(
                                            text = if (isPlayGamesConnected) {
                                                tr("متصل", "Play Games")
                                            } else {
                                                tr("گوگل پلی گیمز", "Play Games")
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isPlayGamesConnected) ScoreTenGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                            Text(
                                text = tr(
                                    "${formatNum(achievementsUnlockedCount)} از ${formatNum(achievementsTotalCount)} باز شده • نمایش شبکه‌ای و همگام‌سازی",
                                    "${formatNum(achievementsUnlockedCount)} / ${formatNum(achievementsTotalCount)} unlocked • Visual grid & sync",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // 3 Duel Mode Cards
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionCrownHeader(
                    title = tr("انتخاب میدان رقابت", "Choose Arena Mode"),
                    icon = Icons.Rounded.AutoAwesome,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GameMode.entries.forEach { mode ->
                        val selected = selectedGameMode == mode
                        val modeInteraction = remember(mode) { MutableInteractionSource() }
                        val selectedScale by animateFloatAsState(
                            targetValue = if (selected) 1.03f else 1f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "mode_scale_${mode.name}",
                        )
                        val lipHeight by animateDpAsState(
                            targetValue = if (selected) 4.dp else 2.dp,
                            animationSpec = tween(180),
                            label = "mode_lip_${mode.name}",
                        )
                        val modeAccent = when (mode) {
                            GameMode.AI -> EmeraldPlay
                            GameMode.LOCAL_NETWORK -> LapisBlue
                            GameMode.ONLINE -> RoyalGold
                        }
                        val containerColor by animateColorAsState(
                            targetValue = if (selected) {
                                modeAccent.copy(alpha = 0.14f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            animationSpec = tween(200),
                            label = "mode_bg_${mode.name}",
                        )
                        val borderColor by animateColorAsState(
                            targetValue = if (selected) {
                                modeAccent
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.42f)
                            },
                            animationSpec = tween(200),
                            label = "mode_border_${mode.name}",
                        )
                        val icon = when (mode) {
                            GameMode.AI -> Icons.Rounded.SmartToy
                            GameMode.LOCAL_NETWORK -> Icons.Rounded.Hub
                            GameMode.ONLINE -> Icons.Rounded.Public
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .graphicsLayer {
                                    scaleX = selectedScale
                                    scaleY = selectedScale
                                }
                                .padding(bottom = lipHeight),
                        ) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .offset(y = lipHeight)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(if (selected) modeAccent.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                            )
                            Surface(
                                onClick = { onSelectGameMode(mode) },
                                interactionSource = modeInteraction,
                                shape = RoundedCornerShape(18.dp),
                                color = containerColor,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = borderColor,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .bouncyPressScale(modeInteraction, pressedScale = 0.93f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("game_mode_${mode.name.lowercase()}"),
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (selected) modeAccent else modeAccent.copy(alpha = 0.14f)
                                            ),
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = mode.title(lang),
                                            tint = if (selected) Color.White else modeAccent,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                    Text(
                                        text = mode.title(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = mode.shortSubtitle(lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = selectedGameMode,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(160))
                },
                label = "mode_detail_panel",
            ) { mode ->
                when (mode) {
                    GameMode.LOCAL_NETWORK -> {
                        LocalNetworkLobbyCard(
                            lobbyState = localLobbyState,
                            isBluetoothSupported = isBluetoothSupported,
                            isBluetoothEnabled = isBluetoothEnabled,
                            missingBluetoothHostPermissions = missingBluetoothHostPermissions,
                            missingBluetoothScanPermissions = missingBluetoothScanPermissions,
                            onSelectTransport = onSelectLocalTransport,
                            onStartHosting = onStartLocalHosting,
                            onStartDiscovery = onStartLocalDiscovery,
                            onConnectPeer = onConnectLocalPeer,
                            onConnectDirectWifi = onConnectDirectWifi,
                            onSelectReferee = onSelectLocalReferee,
                            onDisconnect = onDisconnectLocalLobby,
                        )
                    }

                    GameMode.ONLINE -> {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OnlineLobbyCard(
                                onlineState = onlineLobbyState,
                                localAvatar = stats.avatar,
                                localPhotoBase64 = stats.customPhotoBase64,
                                localName = stats.playerName,
                                onSignInWithGoogle = { onGoogleSignIn(context) },
                                onCreateRoom = onCreateOnlineRoom,
                                onJoinRoom = onJoinOnlineRoom,
                                onSelectReferee = onSelectOnlineReferee,
                                onLeaveRoom = onLeaveOnlineRoom,
                                onClearError = onClearOnlineError,
                            )
                            if (onlineLobbyState.role == LocalRole.GUEST && onlineLobbyState.roomCode.isNotBlank()) {
                                val refDisplay = if (onlineLobbyState.selectedRefereeId == REFEREE_AUTO) {
                                    tr("داور هوشمند خودکار", "Auto Referee")
                                } else {
                                    onlineLobbyState.refereeName.ifBlank { tr("داور انتخابی", "Selected Referee") }
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = tr(
                                            "تنظیمات میزبان: ${onlineLobbyState.gameVariant.title(lang)} • ${formatNum(onlineLobbyState.totalRounds)} دور • ${formatDuration(onlineLobbyState.timerSeconds, lang)} • داور: $refDisplay",
                                            "Host Rules: ${onlineLobbyState.gameVariant.title(lang)} • ${formatNum(onlineLobbyState.totalRounds)} Rounds • ${formatDuration(onlineLobbyState.timerSeconds, lang)} • Referee: $refDisplay",
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(12.dp),
                                    )
                                }
                            }
                        }
                    }

                    GameMode.AI -> {
                        Game3DSurfaceCard(
                            borderColor = RoyalGold.copy(alpha = 0.55f),
                            lipColor = RoyalGoldLip.copy(alpha = 0.25f),
                            modifier = Modifier.testTag("solo_referee_card"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Gavel,
                                    contentDescription = null,
                                    tint = RoyalGold,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = tr("انتخاب داور پیش از شروع بازی", "Select Referee Before Match"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Text(
                                text = tr(
                                    "مشخص کنید چه کسی در پایان هر دور صلاحیت تایید یا رد کلمات را دارد:",
                                    "Choose who judges word acceptance at the end of each round:",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                FilterChip(
                                    selected = settings.soloRefereeChoice != REFEREE_SELF,
                                    onClick = { onSelectSoloReferee(REFEREE_AUTO) },
                                    label = {
                                        Text(
                                            text = tr("داور هوشمند خودکار", "Auto Referee"),
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldPlay,
                                        selectedLabelColor = Color.White,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("solo_referee_auto"),
                                )
                                FilterChip(
                                    selected = settings.soloRefereeChoice == REFEREE_SELF,
                                    onClick = { onSelectSoloReferee(REFEREE_SELF) },
                                    label = {
                                        Text(
                                            text = tr("خودم داور باشم", "I'm Referee"),
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RoyalGold,
                                        selectedLabelColor = Color(0xFF3A1E04),
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("solo_referee_self"),
                                )
                            }
                        }
                    }
                }
            }

            // 6 Game Variant Cards (Classic, Hybrid, Turbo, Reverse, Finglish, English)
            val showVariantSelector = selectedGameMode == GameMode.AI ||
                (selectedGameMode == GameMode.LOCAL_NETWORK && localLobbyState.role != LocalRole.GUEST) ||
                (selectedGameMode == GameMode.ONLINE && onlineLobbyState.role == LocalRole.HOST && onlineLobbyState.roomCode.isNotBlank())
            if (showVariantSelector) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionCrownHeader(
                        title = tr("انتخاب سبک و حالت بازی", "Choose Game Variant"),
                        icon = Icons.Rounded.Bolt,
                        accentColor = PersianTeal,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        GameVariant.entries.chunked(2).forEach { rowVariants ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                rowVariants.forEach { variant ->
                                    val selected = settings.gameVariant == variant
                                    val variantInteraction = remember(variant) { MutableInteractionSource() }
                                    val accent = when (variant) {
                                        GameVariant.CLASSIC -> EmeraldPlay
                                        GameVariant.HYBRID -> LapisBlue
                                        GameVariant.CHALLENGER -> Color(0xFFE11D48)
                                        GameVariant.TURBO -> Color(0xFFE07A16)
                                        GameVariant.REVERSE -> Color(0xFF7C3AED)
                                        GameVariant.FINGLISH -> PersianTeal
                                        GameVariant.ENGLISH -> RoyalGold
                                    }
                                    val variantIcon = when (variant) {
                                        GameVariant.CLASSIC -> Icons.Rounded.Spellcheck
                                        GameVariant.HYBRID -> Icons.Rounded.LooksTwo
                                        GameVariant.CHALLENGER -> Icons.Rounded.EmojiEvents
                                        GameVariant.TURBO -> Icons.Rounded.Bolt
                                        GameVariant.REVERSE -> Icons.Rounded.SwapHoriz
                                        GameVariant.FINGLISH -> Icons.Rounded.Translate
                                        GameVariant.ENGLISH -> Icons.Rounded.Language
                                    }
                                    val scale by animateFloatAsState(
                                        targetValue = if (selected) 1.02f else 1f,
                                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                        label = "variant_scale_${variant.id}",
                                    )
                                    val bgColor by animateColorAsState(
                                        targetValue = if (selected) {
                                            accent.copy(alpha = 0.14f)
                                        } else {
                                            MaterialTheme.colorScheme.surface
                                        },
                                        animationSpec = tween(180),
                                        label = "variant_bg_${variant.id}",
                                    )
                                    val borderColor by animateColorAsState(
                                        targetValue = if (selected) {
                                            accent
                                        } else {
                                            MaterialTheme.colorScheme.outline.copy(alpha = 0.38f)
                                        },
                                        animationSpec = tween(180),
                                        label = "variant_border_${variant.id}",
                                    )

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .graphicsLayer {
                                                scaleX = scale
                                                scaleY = scale
                                            }
                                            .padding(bottom = if (selected) 3.dp else 2.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .matchParentSize()
                                                .offset(y = if (selected) 3.dp else 2.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(
                                                    if (selected) accent.copy(alpha = 0.6f)
                                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                                ),
                                        )
                                        Surface(
                                            onClick = { onSelectGameVariant(variant) },
                                            interactionSource = variantInteraction,
                                            shape = RoundedCornerShape(16.dp),
                                            color = bgColor,
                                            border = BorderStroke(if (selected) 1.8.dp else 1.dp, borderColor),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .bouncyPressScale(variantInteraction, pressedScale = 0.94f)
                                                .minimumInteractiveComponentSize()
                                                .testTag("game_variant_${variant.id}"),
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .clip(CircleShape)
                                                        .background(if (selected) accent else accent.copy(alpha = 0.14f)),
                                                ) {
                                                    Icon(
                                                        imageVector = variantIcon,
                                                        contentDescription = variant.title(lang),
                                                        tint = if (selected) Color.White else accent,
                                                        modifier = Modifier.size(18.dp),
                                                    )
                                                }
                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(1.dp),
                                                ) {
                                                    Text(
                                                        text = variant.title(lang),
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                    )
                                                    Text(
                                                        text = variant.badge(lang),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                if (rowVariants.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    // Active Variant Explanation Banner
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "${settings.gameVariant.title(lang)}: ${settings.gameVariant.subtitle(lang)}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            // Compact Current Match Summary Pill (rules edited cleanly inside Settings)
            val showSummaryStrip = selectedGameMode == GameMode.AI ||
                (selectedGameMode == GameMode.LOCAL_NETWORK && localLobbyState.role != LocalRole.GUEST) ||
                (selectedGameMode == GameMode.ONLINE && onlineLobbyState.role == LocalRole.HOST && onlineLobbyState.roomCode.isNotBlank())
            if (showSummaryStrip) {
                Surface(
                    onClick = onOpenSettings,
                    interactionSource = rulesChipInteraction,
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .bouncyPressScale(rulesChipInteraction, pressedScale = 0.97f)
                        .testTag("home_rules_summary_strip"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        val isTurbo = settings.gameVariant == GameVariant.TURBO
                        val letterLabel = when {
                            isTurbo -> tr("حرف تصادفی", "Random letter")
                            settings.gameVariant.usesDualLetters() && settings.letterPickMode == LetterPickMode.MANUAL_CHOICE ->
                                tr("حرف «${settings.manualLetter}» و «${settings.manualSecondaryLetter}»", "Letters «${settings.manualLetter}» & «${settings.manualSecondaryLetter}»")
                            settings.gameVariant == GameVariant.CHALLENGER -> tr("۲ حرف اجباری در کلمه", "2 required letters")
                            settings.gameVariant == GameVariant.HYBRID -> tr("۲ حرف همزمان", "2 simultaneous letters")
                            settings.letterPickMode == LetterPickMode.MANUAL_CHOICE -> tr("حرف «${settings.manualLetter}»", "Letter «${settings.manualLetter}»")
                            else -> tr("${formatNum(settings.selectedLetters.size)} حرف مجاز", "${formatNum(settings.selectedLetters.size)} letters")
                        }
                        val roundsLabel = if (!isTurbo && settings.letterPickMode == LetterPickMode.MANUAL_CHOICE) {
                            tr("۱ دور", "1 Round")
                        } else {
                            tr("${formatNum(settings.roundsCount)} دور", "${formatNum(settings.roundsCount)} Rounds")
                        }
                        val durationText = if (isTurbo) {
                            tr("۱ دقیقه (توربو)", "60s (Turbo)")
                        } else {
                            formatDuration(settings.timerSeconds, lang)
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = "${settings.gameVariant.title(lang)} • $roundsLabel • $durationText • ${settings.botDifficulty.title(lang)} • $letterLabel",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = tr("تغییر در تنظیمات", "Configure in Settings"),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = tr("تنظیمات", "Rules"),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            // Giant 3D Beveled Shimmering Start Game CTA
            val canStartAi = selectedGameMode == GameMode.AI
            val canStartLocalHost = selectedGameMode == GameMode.LOCAL_NETWORK &&
                localLobbyState.status == LocalConnectionStatus.CONNECTED &&
                localLobbyState.role == LocalRole.HOST &&
                localLobbyState.participants.size >= 2
            val canStartOnlineHost = selectedGameMode == GameMode.ONLINE &&
                onlineLobbyState.roomCode.isNotBlank() &&
                onlineLobbyState.role == LocalRole.HOST &&
                onlineLobbyState.participants.size >= 2 &&
                onlineLobbyState.status == OnlineRoomStatus.WAITING

            if (canStartAi || canStartLocalHost || canStartOnlineHost) {
                val startCtaLabel = when {
                    selectedGameMode == GameMode.LOCAL_NETWORK -> tr(
                        "شروع مسابقه با ${formatNum(localLobbyState.participants.size)} بازیکن (${localLobbyState.transport.title(lang)})",
                        "Start ${formatNum(localLobbyState.participants.size)}-Player Match (${localLobbyState.transport.title(lang)})",
                    )
                    selectedGameMode == GameMode.ONLINE -> tr(
                        "شروع مسابقه آنلاین با ${formatNum(onlineLobbyState.participants.size)} بازیکن",
                        "Start Online Match (${formatNum(onlineLobbyState.participants.size)} Players)",
                    )
                    else -> tr("شروع مسابقه اسم فامیل!", "Start Royal Duel vs AI!")
                }
                Game3DButton(
                    text = startCtaLabel,
                    onClick = onStartGame,
                    icon = Icons.Rounded.PlayArrow,
                    topColor = EmeraldPlayTop,
                    bottomColor = EmeraldPlay,
                    lipColor = EmeraldPlayLip,
                    lipHeight = 6.dp,
                    cornerRadius = 20.dp,
                    shimmer = true,
                    testTagName = "start_game_button",
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            val s = ctaIntroScale.value
                            scaleX = s
                            scaleY = s
                        },
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun StatChipCard(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.padding(bottom = 3.dp),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 3.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(accent.copy(alpha = 0.25f)),
        )
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, accent.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    color = accent,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
