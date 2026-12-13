package com.example.ui.screens

import android.content.Context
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
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LooksTwo
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.DailyChallengeEngine
import com.example.model.AnimationLevel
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
import com.example.model.PersianHumorAndPersonaEngine
import com.example.model.REFEREE_AUTO
import com.example.model.REFEREE_SELF
import com.example.ui.components.DailyChallengeHomeCard
import com.example.ui.components.Game3DButton
import com.example.ui.components.Game3DSurfaceCard
import com.example.ui.components.LocalNetworkLobbyCard
import com.example.ui.components.OnlineLobbyCard
import com.example.ui.components.RoyalHudTopBar
import com.example.ui.components.SectionCrownHeader
import com.example.ui.components.SectionInfoBadgeButton
import com.example.ui.components.bouncyPressScale
import com.example.ui.components.cardSurfaceAccent
import com.example.ui.components.resolveCardAppearance
import com.example.ui.theme.LocalAppCardStyle
import com.example.ui.localization.badge
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.currentPersonaProfile
import com.example.ui.localization.formatDuration
import com.example.ui.localization.formatNum
import com.example.ui.localization.shortSubtitle
import com.example.ui.localization.subtitle
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.localization.trTone
import com.example.ui.theme.EmeraldPlay
import com.example.ui.theme.EmeraldPlayLip
import com.example.ui.theme.EmeraldPlayTop
import com.example.ui.theme.LapisBlue
import com.example.ui.theme.LocalAnimationLevel
import com.example.ui.theme.LocalBatterySaverEnabled
import com.example.ui.theme.LocalEnable3dSurfaces
import com.example.ui.theme.PersianTeal
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldLip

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
    onOpenCoinShop: () -> Unit = {},
    onOpenHeartShop: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val lang = currentAppLanguage()
    val persona = currentPersonaProfile()
    val context = LocalContext.current
    val use3d = LocalEnable3dSurfaces.current
    val animationsOff = LocalAnimationLevel.current == AnimationLevel.OFF || LocalBatterySaverEnabled.current

    val rulesChipInteraction = remember { MutableInteractionSource() }

    val ctaIntroScale = remember { Animatable(0.95f) }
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
            // Top HUD Strip: Single-row 4-item bar + Corner Info Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                RoyalHudTopBar(
                    level = stats.levelInfo.level,
                    currentLevelXp = stats.effectiveLevelXp,
                    nextLevelXp = stats.levelInfo.nextLevelXp,
                    levelProgress = stats.levelInfo.progressFractionXp(stats.effectiveLevelXp),
                    hearts = stats.hearts,
                    onOpenProfile = onOpenProfile,
                    onOpenAchievements = onOpenAchievements,
                    coins = stats.coins,
                    onOpenCoinShop = onOpenCoinShop,
                    onOpenHeartShop = onOpenHeartShop,
                    energyRemaining = energyState.clampedEnergy,
                    energyMax = energyState.maxEnergy,
                    energyState = energyState,
                    onEnergyClick = onOpenTiredDialog,
                    modifier = Modifier.weight(1f),
                )
                SectionInfoBadgeButton(
                    infoTitle = tr("نوار سکه، قلب، انرژی قهوه و سطح", "Coins, Hearts, Coffee Energy & Level HUD"),
                    infoBody = tr(
                        "سکه با برد، امتیاز و اچیومنت جمع می‌شود؛ قلب با کد جایزه؛ هر دست بازی ۱ فنجان انرژی قهوه مصرف می‌کند که با زمان برمی‌گردد یا با دکمه + پر می‌شود؛ و نوار سطح میزان XP تا لول بعدی را نشان می‌دهد.",
                        "Earn coins from matches & achievements, unlock Hearts with Gift Codes, spend 1 Coffee Energy per match (auto-recharges or refill via +), and track XP toward your next player level.",
                    ),
                    testTagName = "home_hud_info_btn",
                    badgeSize = 24.dp,
                )
            }

            DailyChallengeHomeCard(
                dailyState = dailyChallengeState,
                onStartDailyChallenge = onStartDailyChallenge,
                onOpenLeaderboard = onOpenDailyLeaderboard,
            )

            // 3 Duel Mode Cards
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionCrownHeader(
                    title = PersianHumorAndPersonaEngine.homeArenaHeader(persona, lang),
                    icon = Icons.Rounded.AutoAwesome,
                    infoTitle = tr("انتخاب میدان رقابت", "Choose Competition Mode"),
                    infoBody = tr(
                        "بین رقابت با ربات هوشمند ۴ سطحه، بازی گروهی شبکه محلی بدون اینترنت (وای‌فای و بلوتوث تا ۱۲ نفر) و اتاق آنلاین ابری با دوستان یکی را انتخاب کنید.",
                        "Pick Solo vs 4-tier AI, offline Wi-Fi/Bluetooth Local Network for up to 12 players, or Cloud Online rooms with friends.",
                    ),
                    infoTestTag = "home_modes_info_btn",
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val cardStyle = LocalAppCardStyle.current
                    GameMode.entries.forEach { mode ->
                        val selected = selectedGameMode == mode
                        val modeInteraction = remember(mode) { MutableInteractionSource() }
                        val selectedScale by animateFloatAsState(
                            targetValue = if (selected) 1.03f else 1f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "mode_scale_${mode.name}",
                        )
                        val lipHeight by animateDpAsState(
                            targetValue = if (!use3d) 0.dp else if (selected) 4.5.dp else 2.5.dp,
                            animationSpec = tween(if (animationsOff) 0 else 180),
                            label = "mode_lip_${mode.name}",
                        )
                        val modeAccent = when (mode) {
                            GameMode.AI -> EmeraldPlay
                            GameMode.LOCAL_NETWORK -> LapisBlue
                            GameMode.ONLINE -> RoyalGold
                        }
                        val cardAppearance = resolveCardAppearance(cardStyle = cardStyle)
                        val visibleAccent = cardSurfaceAccent(modeAccent)
                        val topTone by animateColorAsState(
                            targetValue = if (selected) {
                                lerp(cardAppearance.topColor, modeAccent, if (cardAppearance.usesDarkSurfaceContent) 0.34f else 0.20f)
                            } else {
                                cardAppearance.topColor
                            },
                            animationSpec = tween(if (animationsOff) 0 else 200),
                            label = "mode_top_${mode.name}",
                        )
                        val bottomTone by animateColorAsState(
                            targetValue = if (selected) {
                                lerp(cardAppearance.bottomColor, modeAccent, if (cardAppearance.usesDarkSurfaceContent) 0.28f else 0.14f)
                            } else {
                                cardAppearance.bottomColor
                            },
                            animationSpec = tween(if (animationsOff) 0 else 200),
                            label = "mode_bottom_${mode.name}",
                        )
                        val borderColor by animateColorAsState(
                            targetValue = if (selected) visibleAccent else cardAppearance.borderColor,
                            animationSpec = tween(if (animationsOff) 0 else 200),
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
                                    scaleX = if (animationsOff) 1f else selectedScale
                                    scaleY = if (animationsOff) 1f else selectedScale
                                }
                                .padding(bottom = lipHeight),
                        ) {
                            if (use3d && lipHeight > 0.dp) {
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .offset(y = lipHeight)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(if (selected) lerp(cardAppearance.lipColor, modeAccent, 0.45f) else cardAppearance.lipColor),
                                )
                            }
                            Surface(
                                onClick = { onSelectGameMode(mode) },
                                interactionSource = modeInteraction,
                                shape = RoundedCornerShape(18.dp),
                                color = Color.Transparent,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.2.dp,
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
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Brush.verticalGradient(listOf(topTone, bottomTone)))
                                        .padding(horizontal = 8.dp, vertical = 12.dp),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (selected) modeAccent else visibleAccent.copy(alpha = 0.22f)
                                            ),
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = mode.title(lang),
                                            tint = if (selected) Color.White else visibleAccent,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                    Text(
                                        text = mode.title(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        textAlign = TextAlign.Center,
                                        color = if (cardAppearance.usesDarkSurfaceContent) Color.White else MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = mode.shortSubtitle(lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        textAlign = TextAlign.Center,
                                        color = if (cardAppearance.usesDarkSurfaceContent) Color(0xFFE0F2FE) else MaterialTheme.colorScheme.onSurfaceVariant,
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
                    if (animationsOff) {
                        fadeIn(animationSpec = tween(0)) togetherWith fadeOut(animationSpec = tween(0))
                    } else {
                        val dir = if (targetState.ordinal < initialState.ordinal) -1 else 1
                        (slideInHorizontally(tween(240)) { (it * 0.14f * dir).toInt() } +
                            fadeIn(tween(220)) +
                            scaleIn(initialScale = 0.96f, animationSpec = tween(220))) togetherWith
                            (slideOutHorizontally(tween(160)) { -(it * 0.10f * dir).toInt() } +
                                fadeOut(tween(150)))
                    }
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
                            infoTitle = tr("انتخاب داور مسابقه", "Match Referee Selection"),
                            infoBody = tr(
                                "با «داور هوشمند خودکار» کلمات به‌صورت بی‌طرف بررسی می‌شوند و با «خودم داور باشم» در صفحه نتایج می‌توانید شخصاً کلمات را تایید یا رد کنید.",
                                "Auto Referee scores answers impartially using built-in & AI checks, whereas Self Referee lets you manually accept or reject words on the results screen.",
                            ),
                            infoTestTag = "home_referee_info_btn",
                            modifier = Modifier.testTag("solo_referee_card"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(end = 24.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Gavel,
                                    contentDescription = null,
                                    tint = RoyalGold,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = trTone(language = lang, fa = "انتخاب داور پیش از شروع بازی", slangFa = "داور کی باشه این دست؟ ⚖️", en = "Select Referee Before Match"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Text(
                                text = trTone(
                                    language = lang,
                                    fa = "مشخص کنید چه کسی در پایان هر دور صلاحیت تایید یا رد کلمات را دارد:",
                                    slangFa = "بگو آخر دور کی قیچی دستش بگیره و کلمه‌ها رو تایید یا رد کنه:",
                                    en = "Choose who judges word acceptance at the end of each round:",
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
                                            text = trTone(lang, "داور هوشمند خودکار", "داور هوش‌مصنوعی بی‌طرف", "Auto Referee"),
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
                                            text = trTone(lang, "خودم داور باشم", "خودم قاضی‌القضاتم! 😎", "I'm Referee"),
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
                        title = trTone(lang, "انتخاب سبک و حالت بازی", "چجوری حال می‌کنی بازی کنیم؟ 🎭", "Choose Game Variant"),
                        icon = Icons.Rounded.Bolt,
                        accentColor = PersianTeal,
                        infoTitle = tr("۷ سبک و حالت بازی اسم فامیل", "7 Esm Famil Game Variants"),
                        infoBody = tr(
                            "شامل کلاسیک تک‌حرفی، هیبرید (۲ حرف همزمان)، چلنجر (حضور اجباری هر ۲ حرف در کلمه)، توربو ۶۰ ثانیه‌ای، وارانه (معکوس)، فینگلیش و انگلیسی (حروف معادل انگلیسی).",
                            "Choose Classic single-letter, Hybrid (2 active letters), Challenger (word must contain BOTH letters), Turbo 60s, Reverse, Finglish, or English.",
                        ),
                        infoTestTag = "home_variants_info_btn",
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

                                    val variantLipDepth = if (!use3d) 0.dp else if (selected) 3.dp else 2.dp
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .graphicsLayer {
                                                scaleX = if (animationsOff) 1f else scale
                                                scaleY = if (animationsOff) 1f else scale
                                            }
                                            .padding(bottom = variantLipDepth),
                                    ) {
                                        if (use3d) {
                                            Box(
                                                modifier = Modifier
                                                    .matchParentSize()
                                                    .offset(y = variantLipDepth)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(
                                                        if (selected) accent.copy(alpha = 0.6f)
                                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                                    ),
                                            )
                                        }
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
                Box(modifier = Modifier.fillMaxWidth()) {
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
                                .padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 34.dp),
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
                    SectionInfoBadgeButton(
                        infoTitle = tr("خلاصه قوانین مسابقه فعلی", "Active Match Rules Summary"),
                        infoBody = tr(
                            "این نوار خلاصه سبک بازی، تعداد دورها، زمان هر دور، سطح هوش مصنوعی و حروف فعال را نشان می‌دهد. با لمس آن مستقیماً به تب تنظیمات هدایت می‌شوید تا قوانین را ویرایش کنید.",
                            "Shows your current variant, rounds, round timer, AI tier, and active letters. Tap anywhere on this strip to jump to Settings.",
                        ),
                        testTagName = "home_rules_summary_info_btn",
                        badgeSize = 22.dp,
                        compactCornerHitBox = true,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp),
                    )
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
                    selectedGameMode == GameMode.LOCAL_NETWORK -> trTone(
                        lang,
                        "شروع مسابقه با ${formatNum(localLobbyState.participants.size)} بازیکن (${localLobbyState.transport.title(lang)})",
                        "بزن بریم کل‌کل ${formatNum(localLobbyState.participants.size)}نفره (${localLobbyState.transport.title(lang)})! 🔥",
                        "Start ${formatNum(localLobbyState.participants.size)}-Player Match (${localLobbyState.transport.title(lang)})",
                    )
                    selectedGameMode == GameMode.ONLINE -> trTone(
                        lang,
                        "شروع مسابقه آنلاین با ${formatNum(onlineLobbyState.participants.size)} بازیکن",
                        "شروع کل‌کل آنلاین ${formatNum(onlineLobbyState.participants.size)}نفره! 🌍🔥",
                        "Start Online Match (${formatNum(onlineLobbyState.participants.size)} Players)",
                    )
                    else -> PersianHumorAndPersonaEngine.homeStartDuelCta(persona, lang)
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
