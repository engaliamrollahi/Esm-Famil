package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VariantTextHelper
import com.example.model.AppLanguage
import com.example.model.EconomyAndEnergyEngine
import com.example.model.EnergyState
import com.example.model.GameVariant
import com.example.model.PERSIAN_ALPHABET
import com.example.model.PlayerAvatar
import com.example.model.PlayerGender
import com.example.ui.localization.badge
import com.example.ui.localization.formatClockText
import com.example.ui.localization.formatNum
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.theme.CarvedWoodInk
import com.example.ui.theme.CarvedWoodLip
import com.example.ui.theme.CarvedWoodMid
import com.example.ui.theme.CarvedWoodTop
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
import com.example.ui.theme.ScoreZeroRed
import com.example.ui.theme.TerracottaRose
import kotlinx.coroutines.delay

/**
 * Ambient Persian geometric tilework + royal radial glow backdrop shared across screens.
 */
@Composable
fun PersianTileBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.25f || isSystemInDarkTheme() && MaterialTheme.colorScheme.background.luminance() < 0.35f
    val bgColor = MaterialTheme.colorScheme.background
    val patternTint = if (isDark) Color(0xFF4CC9F0).copy(alpha = 0.045f) else SaffronGold.copy(alpha = 0.065f)
    val topGlow = if (isDark) PersianTeal.copy(alpha = 0.18f) else RoyalGoldTop.copy(alpha = 0.14f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(topGlow, Color.Transparent),
                    startY = 0f,
                    endY = size.height * 0.42f,
                )
            )
            val step = 112.dp.toPx()
            val half = step * 0.34f
            var y = step * 0.4f
            var row = 0
            while (y < size.height + step) {
                var x = if (row % 2 == 0) 0f else step * 0.5f
                while (x < size.width + step) {
                    val diamond = Path().apply {
                        moveTo(x, y - half)
                        lineTo(x + half, y)
                        lineTo(x, y + half)
                        lineTo(x - half, y)
                        close()
                    }
                    drawPath(
                        path = diamond,
                        color = patternTint,
                        style = Stroke(width = 1.1.dp.toPx()),
                    )
                    drawCircle(
                        color = patternTint,
                        radius = 3.dp.toPx(),
                        center = Offset(x, y),
                    )
                    x += step
                }
                y += step * 0.85f
                row++
            }
        }
        content()
    }
}

/**
 * Signature 3D glossy beveled button with bottom depth lip,
 * press-down offset physics, and optional animated shine sweep.
 */
@Composable
fun Game3DButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    topColor: Color = EmeraldPlayTop,
    bottomColor: Color = EmeraldPlay,
    lipColor: Color = EmeraldPlayLip,
    contentColor: Color = Color.White,
    lipHeight: Dp = 5.dp,
    cornerRadius: Dp = 18.dp,
    shimmer: Boolean = false,
    enabled: Boolean = true,
    testTagName: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (pressed && enabled) lipHeight - 1.dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "btn_3d_offset",
    )
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "btn_3d_scale",
    )

    val shimmerProgress = remember { Animatable(-0.35f) }
    LaunchedEffect(shimmer, enabled) {
        if (shimmer && enabled) {
            shimmerProgress.snapTo(-0.35f)
            delay(280L)
            shimmerProgress.animateTo(
                targetValue = 1.35f,
                animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            )
        } else {
            shimmerProgress.snapTo(-0.35f)
        }
    }

    val effectiveTop = if (enabled) topColor else MaterialTheme.colorScheme.surfaceVariant
    val effectiveBottom = if (enabled) bottomColor else MaterialTheme.colorScheme.surfaceVariant
    val effectiveLip = if (enabled) lipColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    val effectiveTextColor = if (enabled) contentColor else MaterialTheme.colorScheme.onSurfaceVariant

    val taggedModifier = if (testTagName != null) modifier.testTag(testTagName) else modifier

    Box(
        modifier = taggedModifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(bottom = lipHeight),
    ) {
        // Bottom 3D lip shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = lipHeight)
                .clip(RoundedCornerShape(cornerRadius))
                .background(effectiveLip),
        )
        // Main glossy face
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(cornerRadius))
                .background(
                    Brush.verticalGradient(colors = listOf(effectiveTop, effectiveBottom))
                )
                .border(
                    width = 1.2.dp,
                    color = Color.White.copy(alpha = if (enabled) 0.36f else 0.1f),
                    shape = RoundedCornerShape(cornerRadius),
                ),
        ) {
            if (shimmer && enabled) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val progress = shimmerProgress.value
                    if (progress in -0.3f..1.3f) {
                        val x = size.width * progress
                        drawLine(
                            color = Color.White.copy(alpha = 0.22f),
                            start = Offset(x - 30.dp.toPx(), 0f),
                            end = Offset(x + 30.dp.toPx(), size.height),
                            strokeWidth = 24.dp.toPx(),
                        )
                    }
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = effectiveTextColor,
                        modifier = Modifier.size(23.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = effectiveTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (trailingIcon != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = trailingIcon,
                        contentDescription = null,
                        tint = effectiveTextColor,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

/**
 * Tactile beveled 3D card container with subtle bottom rim lip.
 */
@Composable
fun Game3DSurfaceCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
    lipColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
    cornerRadius: Dp = 20.dp,
    lipHeight: Dp = 3.dp,
    contentPadding: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = lipHeight),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = lipHeight)
                .clip(RoundedCornerShape(cornerRadius))
                .background(lipColor),
        )
        Surface(
            shape = RoundedCornerShape(cornerRadius),
            color = containerColor,
            border = BorderStroke(1.2.dp, borderColor),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(contentPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                content = content,
            )
        }
    }
}

/**
 * Royal top currency / crown level / streak HUD bar.
 */
@Composable
fun RoyalHudTopBar(
    level: Int,
    careerScore: Int,
    winStreak: Int,
    onOpenProfile: () -> Unit,
    onOpenAchievements: () -> Unit,
    coins: Int = 0,
    energyRemaining: Int = EconomyAndEnergyEngine.MAX_DAILY_ENERGY,
    energyMax: Int = EconomyAndEnergyEngine.MAX_DAILY_ENERGY,
    onEnergyClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val crownScaleAnim = remember { Animatable(1f) }
    LaunchedEffect(level, winStreak, coins, energyRemaining) {
        crownScaleAnim.snapTo(0.92f)
        crownScaleAnim.animateTo(
            targetValue = 1.08f,
            animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        )
        crownScaleAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }

    val safeMax = energyMax.coerceAtLeast(1)
    val safeEnergy = energyRemaining.coerceIn(0, safeMax)
    val coffeeAccent = if (safeEnergy <= 0) ScoreZeroRed else Color(0xFF8D5524)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HudResourcePill(
                icon = Icons.Rounded.WorkspacePremium,
                iconTint = RoyalGold,
                iconScaleProvider = { crownScaleAnim.value },
                label = tr("سطح ${formatNum(level)}", "Lv.${formatNum(level)}"),
                containerColor = RoyalNavy,
                contentColor = Color.White,
                borderColor = RoyalGold.copy(alpha = 0.7f),
                onClick = onOpenProfile,
                modifier = Modifier
                    .weight(1f)
                    .testTag("hud_level_pill"),
            )
            HudResourcePill(
                icon = Icons.Rounded.MonetizationOn,
                iconTint = RoyalGoldTop,
                iconScaleProvider = { crownScaleAnim.value },
                label = tr("${formatNum(coins)} سکه", "${formatNum(coins)}"),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                borderColor = RoyalGold.copy(alpha = 0.7f),
                onClick = onOpenAchievements,
                modifier = Modifier
                    .weight(1.1f)
                    .testTag("hud_coins_pill"),
            )
            HudResourcePill(
                icon = Icons.Rounded.LocalCafe,
                iconTint = coffeeAccent,
                iconScaleProvider = { 1f },
                label = "${formatNum(safeEnergy)}/${formatNum(safeMax)}",
                containerColor = if (safeEnergy <= 0) {
                    ScoreZeroRed.copy(alpha = 0.12f)
                } else {
                    MaterialTheme.colorScheme.surface
                },
                contentColor = if (safeEnergy <= 0) ScoreZeroRed else MaterialTheme.colorScheme.onSurface,
                borderColor = coffeeAccent.copy(alpha = 0.65f),
                onClick = onEnergyClick,
                modifier = Modifier
                    .weight(0.9f)
                    .testTag("hud_coffee_energy_pill"),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HudResourcePill(
                icon = Icons.Rounded.Star,
                iconTint = RoyalGoldTop,
                iconScaleProvider = { 1f },
                label = tr("${formatNum(careerScore)} امتیاز کلی", "${formatNum(careerScore)} pts"),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                borderColor = RoyalGold.copy(alpha = 0.55f),
                onClick = onOpenAchievements,
                modifier = Modifier
                    .weight(1f)
                    .testTag("hud_career_pill"),
            )
            HudResourcePill(
                icon = Icons.Rounded.LocalFireDepartment,
                iconTint = if (winStreak > 0) TerracottaRose else MaterialTheme.colorScheme.onSurfaceVariant,
                iconScaleProvider = { if (winStreak > 0) crownScaleAnim.value else 1f },
                label = tr("${formatNum(winStreak)} برد پیاپی", "${formatNum(winStreak)} streak"),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                borderColor = TerracottaRose.copy(alpha = if (winStreak > 0) 0.55f else 0.3f),
                onClick = onOpenProfile,
                modifier = Modifier
                    .weight(1f)
                    .testTag("hud_streak_pill"),
            )
        }
    }
}

@Composable
private fun HudResourcePill(
    icon: ImageVector,
    iconTint: Color,
    iconScaleProvider: () -> Float,
    label: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(999.dp),
        color = containerColor,
        border = BorderStroke(1.3.dp, borderColor),
        shadowElevation = 2.dp,
        modifier = modifier
            .height(38.dp)
            .bouncyPressScale(interaction, pressedScale = 0.93f),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier
                    .size(18.dp)
                    .graphicsLayer {
                        val s = iconScaleProvider()
                        scaleX = s
                        scaleY = s
                    },
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Royal VS Duel Arena banner showing Player vs Opponent + target letter + round badge.
 */
@Composable
fun RoyalDuelArenaBanner(
    playerName: String,
    playerAvatar: PlayerAvatar,
    opponentName: String,
    opponentIsBot: Boolean,
    targetLetter: String,
    roundNumber: Int,
    totalRounds: Int,
    playerMetricText: String,
    opponentMetricText: String,
    secondaryTargetLetter: String? = null,
    gameVariant: GameVariant = GameVariant.CLASSIC,
    playerPhotoBase64: String = "",
    playerPhotoUrl: String = "",
    opponentAvatar: PlayerAvatar = PlayerAvatar.EXPLORER,
    opponentPhotoBase64: String = "",
    opponentPhotoUrl: String = "",
    playerCount: Int = 2,
    refereeName: String = "",
    modifier: Modifier = Modifier,
) {
    val lang = com.example.ui.localization.currentAppLanguage()
    val englishMappedLetter = remember(targetLetter, gameVariant) {
        if (gameVariant == GameVariant.ENGLISH) VariantTextHelper.persianToEnglishLetter(targetLetter) else null
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.3.dp, RoyalGold.copy(alpha = 0.5f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(RoyalNavy, LapisBlue, RoyalNavyDark)
                    )
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    // Player Side
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        PlayerAvatarBadge(
                            avatar = playerAvatar,
                            size = 40.dp,
                            photoBase64 = playerPhotoBase64,
                            photoUrl = playerPhotoUrl,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = playerName,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = playerMetricText,
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalGoldTop,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                            )
                        }
                    }

                    // Center VS + Carved Letter Tile(s)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.padding(horizontal = 6.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = RoyalGold,
                            ) {
                                Text(
                                    text = tr(
                                        "دور ${formatNum(roundNumber)}/${formatNum(totalRounds)}",
                                        "R${formatNum(roundNumber)}/${formatNum(totalRounds)}",
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CarvedWoodInk,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp),
                                )
                            }
                            if (gameVariant != GameVariant.CLASSIC) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = EmeraldPlay,
                                ) {
                                    Text(
                                        text = gameVariant.title(lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp),
                                    )
                                }
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            LetterTileBadge(letter = targetLetter, size = 42.dp)
                            if (gameVariant.usesDualLetters() && !secondaryTargetLetter.isNullOrBlank()) {
                                if (gameVariant == GameVariant.CHALLENGER) {
                                    Text(
                                        text = "+",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = RoyalGoldTop,
                                    )
                                }
                                LetterTileBadge(letter = secondaryTargetLetter, size = 42.dp)
                            } else if (englishMappedLetter != null) {
                                Text(
                                    text = "→",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = RoyalGoldTop,
                                )
                                LetterTileBadge(letter = englishMappedLetter, size = 42.dp)
                            }
                        }
                    }

                    // Opponent Side
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(1.dp),
                            modifier = Modifier.weight(1f, fill = false),
                        ) {
                            Text(
                                text = if (playerCount > 2) {
                                    tr("${formatNum(playerCount)} بازیکن", "${formatNum(playerCount)} Players")
                                } else {
                                    opponentName
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = opponentMetricText,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                            )
                        }
                        if (opponentIsBot) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(LapisBlue, PersianTeal)))
                                    .border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SmartToy,
                                    contentDescription = opponentName,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        } else {
                            PlayerAvatarBadge(
                                avatar = opponentAvatar,
                                size = 40.dp,
                                useOpponentPalette = true,
                                photoBase64 = opponentPhotoBase64,
                                photoUrl = opponentPhotoUrl,
                            )
                        }
                    }
                }
                if (refereeName.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.White.copy(alpha = 0.14f),
                        ) {
                            Text(
                                text = tr("داور بازی: $refereeName", "Referee: $refereeName"),
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalGoldTop,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Circular countdown ring with smooth color transitions & under-15s urgency pulse.
 */
@Composable
fun CircularCountdownRing(
    remainingSeconds: Int,
    totalDurationSeconds: Int,
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    val isUrgent = totalDurationSeconds > 0 && remainingSeconds <= 15
    val fraction = if (totalDurationSeconds > 0) {
        (remainingSeconds.toFloat() / totalDurationSeconds.toFloat()).coerceIn(0f, 1f)
    } else {
        1f
    }
    val animatedSweep by animateFloatAsState(
        targetValue = fraction * 360f,
        animationSpec = tween(350),
        label = "timer_sweep",
    )
    val ringColor by animateColorAsState(
        targetValue = when {
            totalDurationSeconds <= 0 -> EmeraldPlayTop
            isUrgent -> TerracottaRose
            fraction < 0.4f -> RoyalGold
            else -> EmeraldPlayTop
        },
        animationSpec = tween(300),
        label = "timer_ring_color",
    )
    val pulseScaleState = if (isUrgent) {
        val pulseTransition = rememberInfiniteTransition(label = "ring_pulse")
        pulseTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.09f,
            animationSpec = infiniteRepeatable(
                animation = tween(460, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "ring_pulse_scale",
        )
    } else {
        null
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(56.dp)
            .graphicsLayer {
                val scale = pulseScaleState?.value ?: 1f
                scaleX = scale
                scaleY = scale
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 4.5.dp.toPx()
            drawArc(
                color = ringColor.copy(alpha = 0.22f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        Text(
            text = if (totalDurationSeconds > 0) {
                formatClockText(remainingSeconds, language)
            } else {
                "∞"
            },
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            color = if (isUrgent) TerracottaRose else MaterialTheme.colorScheme.onSurface,
        )
    }
}

/**
 * Spinning letter wheel reveal strip when a new round begins.
 */
@Composable
fun LetterRouletteBanner(
    roundNumber: Int,
    targetLetter: String,
    secondaryTargetLetter: String? = null,
    gameVariant: GameVariant = GameVariant.CLASSIC,
    modifier: Modifier = Modifier,
) {
    var displayedLetter by remember(roundNumber, targetLetter) { mutableStateOf(targetLetter) }
    var isSpinning by remember(roundNumber, targetLetter) { mutableStateOf(true) }
    val popScale = remember { Animatable(0.92f) }
    val englishMappedLetter = remember(targetLetter, gameVariant) {
        if (gameVariant == GameVariant.ENGLISH) VariantTextHelper.persianToEnglishLetter(targetLetter) else null
    }

    LaunchedEffect(roundNumber, targetLetter) {
        isSpinning = true
        val ticks = 9
        for (i in 0 until ticks) {
            displayedLetter = PERSIAN_ALPHABET[(i * 5 + roundNumber * 3) % PERSIAN_ALPHABET.size]
            delay(55L + i * 10L)
        }
        displayedLetter = targetLetter
        isSpinning = false
        popScale.snapTo(1.12f)
        popScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        )
    }

    val lockedHeadline = when (gameVariant) {
        GameVariant.CLASSIC -> tr(
            "گردونه حرف «$targetLetter» قفل شد — با سرعت بنویسید!",
            "Letter «$targetLetter» locked — write fast!",
        )
        GameVariant.HYBRID -> tr(
            "حالت هیبرید: با «$targetLetter» یا «${secondaryTargetLetter.orEmpty()}» همزمان بنویسید!",
            "Hybrid Mode: write words starting with «$targetLetter» or «${secondaryTargetLetter.orEmpty()}»!",
        )
        GameVariant.CHALLENGER -> tr(
            "حالت چلنجر: هر کلمه حتماً باید شامل هر دو حرف «$targetLetter» و «${secondaryTargetLetter.orEmpty()}» در هر جای کلمه باشد!",
            "Challenger Mode: every word must contain BOTH «$targetLetter» & «${secondaryTargetLetter.orEmpty()}» anywhere in any order!",
        )
        GameVariant.TURBO -> tr(
            "حالت توربو ۶۰ ثانیه: حرف تصادفی «$targetLetter» قفل شد — بشتابید!",
            "Turbo 60s Blitz: random letter «$targetLetter» locked — hurry!",
        )
        GameVariant.REVERSE -> tr(
            "حالت وارانه: کلمات حرف «$targetLetter» را برعکس بنویسید (مثلاً علی ← یلع)!",
            "Reverse Mode: write «$targetLetter» words backwards!",
        )
        GameVariant.FINGLISH -> tr(
            "حالت فینگلیش: با صدای «$targetLetter» به فینگلیش بنویسید تا در پایان فارسی شود!",
            "Finglish Mode: type «$targetLetter» words in Finglish (auto-converted at end)!",
        )
        GameVariant.ENGLISH -> tr(
            "حالت انگلیسی: حرف «$targetLetter» به «${englishMappedLetter ?: "A"}» تبدیل شد (مثلاً ج ← J / jan)!",
            "English Mode: «$targetLetter» mapped to «${englishMappedLetter ?: "A"}» — write English words!",
        )
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CarvedWoodTop.copy(alpha = 0.28f),
        border = BorderStroke(1.2.dp, RoyalGold.copy(alpha = 0.65f)),
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = popScale.value
                scaleY = popScale.value
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = RoyalGold,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = if (isSpinning) {
                        tr("گردونه حرف در حال چرخش...", "Spinning letter wheel...")
                    } else {
                        lockedHeadline
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.verticalGradient(listOf(CarvedWoodTop, CarvedWoodMid)))
                        .border(1.2.dp, CarvedWoodLip, RoundedCornerShape(10.dp)),
                ) {
                    Text(
                        text = displayedLetter,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CarvedWoodInk,
                    )
                }
                if (gameVariant.usesDualLetters() && !secondaryTargetLetter.isNullOrBlank()) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.verticalGradient(listOf(CarvedWoodTop, CarvedWoodMid)))
                            .border(1.2.dp, CarvedWoodLip, RoundedCornerShape(10.dp)),
                    ) {
                        Text(
                            text = secondaryTargetLetter,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CarvedWoodInk,
                        )
                    }
                } else if (englishMappedLetter != null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.verticalGradient(listOf(RoyalNavy, LapisBlue)))
                            .border(1.2.dp, RoyalGold, RoundedCornerShape(10.dp)),
                    ) {
                        Text(
                            text = englishMappedLetter,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SectionCrownHeader(
    title: String,
    icon: ImageVector = Icons.Rounded.AutoAwesome,
    accentColor: Color = RoyalGold,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier,
    ) {
        Surface(
            shape = CircleShape,
            color = accentColor.copy(alpha = 0.18f),
            modifier = Modifier.size(28.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
fun DailyCoffeeEnergyBarCard(
    energyState: EnergyState,
    onOpenTiredDialog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val max = energyState.maxEnergy.coerceAtLeast(1)
    val current = energyState.clampedEnergy
    val exhausted = current <= 0
    val coffeeBrown = Color(0xFF6F4E37)
    val accentColor = when {
        exhausted -> ScoreZeroRed
        current <= 3 -> TerracottaRose
        else -> coffeeBrown
    }

    Game3DSurfaceCard(
        borderColor = accentColor.copy(alpha = 0.55f),
        lipColor = accentColor.copy(alpha = 0.25f),
        contentPadding = 12.dp,
        modifier = modifier.testTag("daily_coffee_energy_card"),
    ) {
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
                Surface(
                    shape = CircleShape,
                    color = accentColor.copy(alpha = 0.14f),
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.LocalCafe,
                            contentDescription = tr("انرژی روزانه قهوه", "Daily Coffee Energy"),
                            tint = accentColor,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column {
                    Text(
                        text = tr("انرژی روزانه بازی (فنجان قهوه)", "Daily Coffee Energy"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (exhausted) {
                            tr(
                                "انرژی امروز تمام شده — استراحت یا نوشابه انرژی‌زا!",
                                "Out of energy today — Rest or grab an Energy Drink!",
                            )
                        } else {
                            tr(
                                "${formatNum(current)} بازی از سهمیه ${formatNum(max)} بازی امروز باقی مانده",
                                "${formatNum(current)} of ${formatNum(max)} daily matches remaining",
                            )
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (exhausted) ScoreZeroRed else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Surface(
                onClick = onOpenTiredDialog,
                shape = RoundedCornerShape(999.dp),
                color = accentColor.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("coffee_energy_badge_button"),
            ) {
                Text(
                    text = "${formatNum(current)} / ${formatNum(max)}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("coffee_energy_segments_row"),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            for (idx in 0 until max) {
                val active = idx < current
                val segColor = when {
                    !active -> MaterialTheme.colorScheme.surfaceVariant
                    current <= 2 -> TerracottaRose
                    current <= 5 -> RoyalGold
                    else -> EmeraldPlay
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(9.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(segColor),
                )
            }
        }
    }
}

@Composable
fun TiredEnergyDialog(
    playerName: String = "",
    playerGender: PlayerGender = PlayerGender.UNSPECIFIED,
    onRestAndCloseApp: () -> Unit,
    onDrinkEnergyRefill: () -> Unit,
    onDismiss: () -> Unit,
) {
    val cleanName = playerName.trim().takeIf {
        it.isNotBlank() && it != "بازیکن" && !it.equals("Player", ignoreCase = true)
    }
    val addressedTitleFa = when (playerGender) {
        PlayerGender.MALE -> if (cleanName != null) "جناب $cleanName عزیز، خیلی خسته شدی یکم استراحت کن" else "آقا، خیلی خسته شدی یکم استراحت کن"
        PlayerGender.FEMALE -> if (cleanName != null) "بانو $cleanName عزیز، خیلی خسته شدی یکم استراحت کن" else "بانوی گرامی، خیلی خسته شدی یکم استراحت کن"
        PlayerGender.UNSPECIFIED -> if (cleanName != null) "$cleanName عزیز، خیلی خسته شدی یکم استراحت کن" else "خیلی خسته شدی یکم استراحت کن"
    }
    val addressedTitleEn = when (playerGender) {
        PlayerGender.MALE -> if (cleanName != null) "Mr. $cleanName, you're exhausted! Take a rest" else "Sir, you're exhausted! Take a little rest"
        PlayerGender.FEMALE -> if (cleanName != null) "Ms. $cleanName, you're exhausted! Take a rest" else "Ma'am, you're exhausted! Take a little rest"
        PlayerGender.UNSPECIFIED -> if (cleanName != null) "$cleanName, you're exhausted! Take a little rest" else "You're exhausted! Take a little rest"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Surface(
                shape = CircleShape,
                color = Color(0xFF6F4E37).copy(alpha = 0.16f),
                modifier = Modifier.size(62.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.LocalCafe,
                        contentDescription = tr("انرژی تمام شد", "Energy depleted"),
                        tint = Color(0xFF6F4E37),
                        modifier = Modifier.size(34.dp),
                    )
                }
            }
        },
        title = {
            Text(
                text = tr(addressedTitleFa, addressedTitleEn),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("tired_energy_dialog_title"),
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = tr(
                        "امروز تمام ۱۰ انرژی بازی خودت را مصرف کردی! می‌توانی برای استراحت از برنامه خارج شوی یا با نوشابه انرژی‌زا دوباره هر ۱۰ نوار انرژی را پر کنی.",
                        "You've played all 10 energy games for today! Take a break and exit, or recharge all 10 energy bars with an Energy Drink.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Button(
                        onClick = onDrinkEnergyRefill,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2E7D32),
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("energy_drink_refill_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tr("نوشابه انرژی زا خوردم", "I Drank an Energy Drink"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }

                    Button(
                        onClick = onRestAndCloseApp,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFC62828),
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("energy_rest_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalCafe,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tr("بریم استراحت", "Let's Rest"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        },
        confirmButton = {},
    )
}
