package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppStats
import com.example.model.DiscoveredPeer
import com.example.model.GameMode
import com.example.model.GameSettings
import com.example.model.LetterPickMode
import com.example.model.LocalConnectionStatus
import com.example.model.LocalLobbyState
import com.example.model.LocalRole
import com.example.model.LocalTransportType
import com.example.ui.components.LocalNetworkLobbyCard
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.bouncyPressScale
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.formatDuration
import com.example.ui.localization.formatNum
import com.example.ui.localization.localizedPlayerName
import com.example.ui.localization.localizedTitle
import com.example.ui.localization.shortSubtitle
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.theme.PersianTeal
import com.example.ui.theme.PersianTealDark
import com.example.ui.theme.SaffronGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeSetupScreen(
    settings: GameSettings,
    stats: AppStats,
    selectedGameMode: GameMode,
    localLobbyState: LocalLobbyState,
    isBluetoothSupported: Boolean,
    isBluetoothEnabled: Boolean,
    missingBluetoothHostPermissions: () -> List<String>,
    missingBluetoothScanPermissions: () -> List<String>,
    onSelectGameMode: (GameMode) -> Unit,
    onSelectLocalTransport: (LocalTransportType) -> Unit,
    onStartLocalHosting: () -> Unit,
    onStartLocalDiscovery: () -> Unit,
    onConnectLocalPeer: (DiscoveredPeer) -> Unit,
    onConnectDirectWifi: (String, Int) -> Unit,
    onDisconnectLocalLobby: () -> Unit,
    onStartGame: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit = {},
    achievementsUnlockedCount: Int = 0,
    achievementsTotalCount: Int = 100,
    isPlayGamesConnected: Boolean = false,
    onOpenAchievements: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val lang = currentAppLanguage()

    val profileInteraction = remember { MutableInteractionSource() }
    val achievementsInteraction = remember { MutableInteractionSource() }
    val startInteraction = remember { MutableInteractionSource() }
    val rulesChipInteraction = remember { MutableInteractionSource() }

    val infinitePulse = rememberInfiniteTransition(label = "home_cta_pulse")
    val ctaPulseScale by infinitePulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.022f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "cta_pulse_scale",
    )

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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Clean Minimal Header
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = tr("دفترچه اسم فامیل", "Esm Famil Notebook"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = tr("۲۰ بخش کامل • ۳۲ حرف الفبای فارسی", "20 Categories • 32 Persian Letters"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Hero Banner Card
            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_banner),
                        contentDescription = tr("تصویر دفترچه بازی اسم فامیل", "Esm Famil notebook illustration"),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        PersianTealDark.copy(alpha = 0.88f),
                                    )
                                )
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = tr("آماده رقابتی جذاب هستید؟", "Ready for a Word Challenge?"),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                        )
                        Text(
                            text = tr(
                                "حالت بازی را انتخاب کنید و همه ۲۰ بخش را با سرعت پر کنید!",
                                "Choose a mode and race to fill all 20 categories!",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                    }
                }
            }

            // Player Profile & Level Summary Banner
            val levelInfo = stats.levelInfo
            Card(
                onClick = onOpenProfile,
                interactionSource = profileInteraction,
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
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
                            PlayerAvatarBadge(avatar = stats.avatar, size = 46.dp)
                            Column {
                                Text(
                                    text = localizedPlayerName(stats.playerName, lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = SaffronGold,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        text = tr(
                                            "سطح ${formatNum(levelInfo.level)}: ${levelInfo.localizedTitle(lang)}",
                                            "Level ${formatNum(levelInfo.level)}: ${levelInfo.localizedTitle(lang)}",
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MilitaryTech,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = tr(
                                        "${formatNum(stats.unlockedBadges.size)} نشان",
                                        "${formatNum(stats.unlockedBadges.size)} Badges",
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { levelInfo.progressFraction(stats.totalWins) },
                        color = SaffronGold,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                    )
                }
            }

            // Stats Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatChipCard(
                    title = tr("امتیاز کلی", "Career Score"),
                    value = formatNum(stats.totalCareerScore),
                    modifier = Modifier.weight(1f),
                )
                StatChipCard(
                    title = tr("بردها", "Wins"),
                    value = formatNum(stats.totalWins),
                    modifier = Modifier.weight(1f),
                )
                StatChipCard(
                    title = tr("بهترین امتیاز", "High Score"),
                    value = formatNum(stats.highScore),
                    modifier = Modifier.weight(1f),
                )
            }

            // 100 Achievements & Google Play Games Showcase Entry Card
            Card(
                onClick = onOpenAchievements,
                interactionSource = achievementsInteraction,
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.55f)),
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
                                modifier = Modifier.size(26.dp),
                            )
                        }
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
                                fontWeight = FontWeight.Bold,
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (isPlayGamesConnected) {
                                    PersianTeal.copy(alpha = 0.14f)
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
                                        tint = if (isPlayGamesConnected) PersianTeal else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        text = if (isPlayGamesConnected) {
                                            tr("متصل", "Play Games")
                                        } else {
                                            tr("گوگل پلی گیمز", "Play Games")
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isPlayGamesConnected) PersianTeal else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold,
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

            // 3 Game Modes Selector
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = tr("انتخاب حالت بازی", "Select Game Mode"),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GameMode.entries.forEach { mode ->
                        val selected = selectedGameMode == mode
                        val modeInteraction = remember(mode) { MutableInteractionSource() }
                        val selectedScale by animateFloatAsState(
                            targetValue = if (selected) 1.02f else 1f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "mode_scale_${mode.name}",
                        )
                        val containerColor by animateColorAsState(
                            targetValue = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            animationSpec = tween(200),
                            label = "mode_bg_${mode.name}",
                        )
                        val borderColor by animateColorAsState(
                            targetValue = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            },
                            animationSpec = tween(200),
                            label = "mode_border_${mode.name}",
                        )
                        val icon = when (mode) {
                            GameMode.AI -> Icons.Rounded.SmartToy
                            GameMode.LOCAL_NETWORK -> Icons.Rounded.Hub
                            GameMode.ONLINE -> Icons.Rounded.Public
                        }
                        Surface(
                            onClick = { onSelectGameMode(mode) },
                            interactionSource = modeInteraction,
                            shape = RoundedCornerShape(16.dp),
                            color = containerColor,
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = borderColor,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .graphicsLayer {
                                    scaleX = selectedScale
                                    scaleY = selectedScale
                                }
                                .bouncyPressScale(modeInteraction, pressedScale = 0.93f)
                                .minimumInteractiveComponentSize()
                                .testTag("game_mode_${mode.name.lowercase()}"),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = mode.title(lang),
                                    tint = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(26.dp),
                                )
                                Text(
                                    text = mode.title(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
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
                            onDisconnect = onDisconnectLocalLobby,
                        )
                    }

                    GameMode.ONLINE -> {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("online_mode_card"),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudOff,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(28.dp),
                                    )
                                    Column {
                                        Text(
                                            text = tr("بازی آنلاین ابری آماده همگام‌سازی نیست", "Cloud Online Mode Unavailable Here"),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = tr(
                                                "می‌توانید بلافاصله با حالت «شبکه محلی» (وای‌فای / بلوتوث) یا «هوش مصنوعی» بازی کنید.",
                                                "You can jump right into 2-player Local Network (Wi-Fi/Bluetooth) or Solo AI Bot mode.",
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Button(
                                        onClick = { onSelectGameMode(GameMode.LOCAL_NETWORK) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PersianTeal),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text(tr("شبکه محلی", "Local Network"), style = MaterialTheme.typography.labelMedium)
                                    }
                                    OutlinedButton(
                                        onClick = { onSelectGameMode(GameMode.AI) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text(tr("هوش مصنوعی", "AI Bot"), style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }

                    GameMode.AI -> {
                        Spacer(modifier = Modifier.height(0.dp))
                    }
                }
            }

            // Compact Current Match Summary Pill (rules edited cleanly inside Settings)
            val showSummaryStrip = selectedGameMode == GameMode.AI ||
                (selectedGameMode == GameMode.LOCAL_NETWORK && localLobbyState.role != LocalRole.GUEST)
            if (showSummaryStrip) {
                Surface(
                    onClick = onOpenSettings,
                    interactionSource = rulesChipInteraction,
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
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
                        val letterLabel = if (settings.letterPickMode == LetterPickMode.MANUAL_CHOICE) {
                            tr("حرف «${settings.manualLetter}»", "Letter «${settings.manualLetter}»")
                        } else {
                            tr("${formatNum(settings.selectedLetters.size)} حرف مجاز", "${formatNum(settings.selectedLetters.size)} letters")
                        }
                        val roundsLabel = if (settings.letterPickMode == LetterPickMode.MANUAL_CHOICE) {
                            tr("۱ دور", "1 Round")
                        } else {
                            tr("${formatNum(settings.roundsCount)} دور", "${formatNum(settings.roundsCount)} Rounds")
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = "$roundsLabel • ${formatDuration(settings.timerSeconds, lang)} • ${settings.botDifficulty.title(lang)} • $letterLabel",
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

            // Primary Animated Start Game CTA
            val canStartAi = selectedGameMode == GameMode.AI
            val canStartLocalHost = selectedGameMode == GameMode.LOCAL_NETWORK &&
                localLobbyState.status == LocalConnectionStatus.CONNECTED &&
                localLobbyState.role == LocalRole.HOST

            if (canStartAi || canStartLocalHost) {
                Button(
                    onClick = onStartGame,
                    interactionSource = startInteraction,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PersianTeal,
                        contentColor = Color.White,
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp, pressedElevation = 1.dp),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = ctaPulseScale
                            scaleY = ctaPulseScale
                        }
                        .bouncyPressScale(startInteraction, pressedScale = 0.94f)
                        .testTag("start_game_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (selectedGameMode == GameMode.LOCAL_NETWORK) {
                            tr(
                                "شروع بازی دونفره (${localLobbyState.transport.title(lang)})",
                                "Start 2-Player Match (${localLobbyState.transport.title(lang)})",
                            )
                        } else {
                            tr("شروع بازی با هوش مصنوعی", "Start Game vs AI Bot")
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun StatChipCard(
    title: String,
    value: String,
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
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
