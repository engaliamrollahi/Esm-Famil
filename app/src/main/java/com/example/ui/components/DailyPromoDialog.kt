package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayCircleFilled
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AnimationLevel
import com.example.model.AppLanguage
import com.example.model.DailyPromoTier
import com.example.model.EconomyAndEnergyEngine
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.formatDigits
import com.example.ui.localization.formatNum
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
import com.example.ui.theme.RoyalGoldTop
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.ScoreTenGreen
import com.example.ui.theme.TerracottaRose
import kotlinx.coroutines.delay

/**
 * Quiz-of-Kings inspired 3D Daily Coin Packs + Privacy-Safe Creator Showcase Video Player.
 */
@Composable
fun DailyPromoRewardsDialog(
    claimedTierIds: Set<String>,
    playerCoins: Int,
    onClaimTier: (DailyPromoTier) -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = currentAppLanguage()
    val use3d = LocalEnable3dSurfaces.current
    val animLevel = LocalAnimationLevel.current
    val batterySaver = LocalBatterySaverEnabled.current
    val animationsOff = animLevel == AnimationLevel.OFF || batterySaver

    var activeVideoTier by remember { mutableStateOf<DailyPromoTier?>(null) }
    var msUntilReset by remember { mutableLongStateOf(EconomyAndEnergyEngine.msUntilLocalMidnight()) }

    LaunchedEffect(Unit) {
        while (true) {
            msUntilReset = EconomyAndEnergyEngine.msUntilLocalMidnight()
            delay(1_000L)
        }
    }

    val totalSec = (msUntilReset / 1000L).coerceAtLeast(0L)
    val hrs = (totalSec / 3600L).toInt()
    val mins = ((totalSec % 3600L) / 60L).toInt()
    val secs = (totalSec % 60L).toInt()
    val countdownFormatted = formatDigits(
        String.format(java.util.Locale.US, "%02d:%02d:%02d", hrs, mins, secs),
        lang,
    )

    val dialogPop = remember { Animatable(if (animationsOff) 1f else 0.9f) }
    LaunchedEffect(animationsOff) {
        if (!animationsOff) {
            dialogPop.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }
    }

    Dialog(
        onDismissRequest = {
            if (activeVideoTier == null) onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .graphicsLayer {
                    scaleX = dialogPop.value
                    scaleY = dialogPop.value
                }
                .testTag("daily_promo_dialog"),
        ) {
            Game3DSurfaceCard(
                containerColor = MaterialTheme.colorScheme.surface,
                borderColor = RoyalGold.copy(alpha = 0.78f),
                lipColor = RoyalGoldLip,
                lipHeight = 5.dp,
                cornerRadius = 26.dp,
                contentPadding = 0.dp,
                modifier = Modifier.widthIn(max = 520.dp),
            ) {
                // Royal Crown Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(RoyalNavy, Color(0xFF154E73), PersianTeal),
                            ),
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = RoyalGold.copy(alpha = 0.22f),
                                border = BorderStroke(1.3.dp, RoyalGold),
                                modifier = Modifier.size(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.WorkspacePremium,
                                        contentDescription = null,
                                        tint = RoyalGoldTop,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = trTone(
                                        lang,
                                        "پکیج روزانه و ویدیوی حمایتی",
                                        "باکس سکه روزانه و ویدیوی حمایتی 🎁🪙",
                                        "Daily Coin Packs & Promo Video",
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                )
                                Text(
                                    text = tr(
                                        lang,
                                        "موجودی فعلی: ${formatNum(playerCoins)} سکه",
                                        "Current Balance: ${formatNum(playerCoins)} Coins",
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RoyalGoldTop,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                activeVideoTier = null
                                onDismiss()
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("daily_promo_close_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = tr(lang, "بستن", "Close"),
                                tint = Color.White,
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AnimatedContent(
                        targetState = activeVideoTier,
                        transitionSpec = {
                            if (animationsOff) {
                                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                            } else {
                                (fadeIn(tween(220)) + scaleIn(initialScale = 0.95f, animationSpec = tween(220))) togetherWith fadeOut(tween(150))
                            }
                        },
                        label = "daily_promo_mode_switch",
                    ) { watchingTier ->
                        if (watchingTier == null) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                // Midnight Countdown Banner
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = RoyalGold.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.55f)),
                                    modifier = Modifier.fillMaxWidth(),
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
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Schedule,
                                                contentDescription = null,
                                                tint = RoyalGoldLip,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Text(
                                                text = tr(
                                                    lang,
                                                    "بازنشانی پکیج‌های امروز:",
                                                    "Daily packs reset in:",
                                                ),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = RoyalNavy,
                                        ) {
                                            Text(
                                                text = countdownFormatted,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = RoyalGoldTop,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                            )
                                        }
                                    }
                                }

                                // 3 Side-by-Side Quiz-of-Kings Style Coin Packages
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    DailyPromoTier.entries.forEach { tier ->
                                        val isClaimed = tier.id in claimedTierIds
                                        DailyPromoTierTile(
                                            tier = tier,
                                            claimed = isClaimed,
                                            use3d = use3d,
                                            language = lang,
                                            onWatchVideo = { activeVideoTier = tier },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }

                                // Privacy-safe indicator
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = null,
                                        tint = ScoreTenGreen,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = tr(
                                            lang,
                                            "ویدیوی معرفی داخلی و امن بدون ردیابی تبلیغاتی • هر پکیج روزی ۱ بار",
                                            "Privacy-safe in-app creator promo reels (no ad tracking) • 1 claim per tier daily",
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        } else {
                            // Animated Creator Video Player Mode
                            PromoVideoShowcasePlayer(
                                tier = watchingTier,
                                language = lang,
                                animationsOff = animationsOff,
                                onBack = { activeVideoTier = null },
                                onClaim = {
                                    onClaimTier(watchingTier)
                                    activeVideoTier = null
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyPromoTierTile(
    tier: DailyPromoTier,
    claimed: Boolean,
    use3d: Boolean,
    language: AppLanguage,
    onWatchVideo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tierAccent = when (tier) {
        DailyPromoTier.BRONZE -> Color(0xFFB4692E)
        DailyPromoTier.SILVER -> LapisBlue
        DailyPromoTier.GOLD -> RoyalGold
    }
    val tierTopBg = when {
        claimed -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        tier == DailyPromoTier.GOLD -> RoyalGold.copy(alpha = 0.14f)
        tier == DailyPromoTier.SILVER -> LapisBlue.copy(alpha = 0.12f)
        else -> tierAccent.copy(alpha = 0.12f)
    }
    val lipHeight = if (use3d) 4.dp else 0.dp
    val interaction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .padding(bottom = lipHeight)
            .bouncyPressScale(interaction, pressedScale = if (claimed) 1f else 0.95f),
    ) {
        if (use3d) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(y = lipHeight)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        if (claimed) {
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                        } else {
                            tierAccent.copy(alpha = 0.65f)
                        },
                    ),
            )
        }
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = tierTopBg,
            border = BorderStroke(
                width = if (tier == DailyPromoTier.GOLD && !claimed) 1.8.dp else 1.2.dp,
                color = if (claimed) MaterialTheme.colorScheme.outline.copy(alpha = 0.35f) else tierAccent,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("daily_promo_tier_${tier.name.lowercase()}"),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (claimed) Color.Gray.copy(alpha = 0.2f) else tierAccent.copy(alpha = 0.22f),
                ) {
                    Text(
                        text = tr(language, tier.badgeFa, tier.badgeEn),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = if (claimed) MaterialTheme.colorScheme.onSurfaceVariant else tierAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }

                // Coin Stack Illustration
                StackedCoinsBadge(
                    tier = tier,
                    claimed = claimed,
                    modifier = Modifier.size(54.dp),
                )

                Text(
                    text = "+${formatNum(tier.coinReward)} " + tr(language, "سکه", "Coins"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (claimed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )

                Text(
                    text = tr(language, "ویدیو ${formatNum(tier.watchSeconds)}ث", "${tier.watchSeconds}s Reel"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )

                // 3D Emerald CTA Pill inside tile
                val btnBg = if (claimed) ScoreTenGreen.copy(alpha = 0.16f) else EmeraldPlayTop
                val btnLip = if (claimed) ScoreTenGreen.copy(alpha = 0.16f) else EmeraldPlayLip
                val innerLip = if (use3d && !claimed) 3.dp else 0.dp
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = innerLip),
                ) {
                    if (use3d && !claimed) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .offset(y = innerLip)
                                .clip(RoundedCornerShape(12.dp))
                                .background(btnLip),
                        )
                    }
                    Surface(
                        onClick = { if (!claimed) onWatchVideo() },
                        enabled = !claimed,
                        interactionSource = interaction,
                        shape = RoundedCornerShape(12.dp),
                        color = btnBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .minimumInteractiveComponentSize(),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        ) {
                            Icon(
                                imageVector = if (claimed) Icons.Rounded.CheckCircle else Icons.Rounded.PlayCircleFilled,
                                contentDescription = null,
                                tint = if (claimed) ScoreTenGreen else Color.White,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (claimed) {
                                    tr(language, "دریافت شد", "Claimed")
                                } else {
                                    tr(language, "تماشا", "Watch")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (claimed) ScoreTenGreen else Color.White,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StackedCoinsBadge(
    tier: DailyPromoTier,
    claimed: Boolean,
    modifier: Modifier = Modifier,
) {
    val coinsCount = when (tier) {
        DailyPromoTier.BRONZE -> 1
        DailyPromoTier.SILVER -> 2
        DailyPromoTier.GOLD -> 3
    }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val coinRadius = w * 0.25f
        val centers = when (coinsCount) {
            1 -> listOf(Offset(w * 0.5f, h * 0.54f))
            2 -> listOf(Offset(w * 0.36f, h * 0.58f), Offset(w * 0.64f, h * 0.44f))
            else -> listOf(
                Offset(w * 0.32f, h * 0.62f),
                Offset(w * 0.68f, h * 0.60f),
                Offset(w * 0.50f, h * 0.36f),
            )
        }
        val baseGold = if (claimed) Color(0xFF9CA3AF) else RoyalGoldTop
        val rimGold = if (claimed) Color(0xFF6B7280) else RoyalGoldLip
        val innerGold = if (claimed) Color(0xFFD1D5DB) else RoyalGold

        centers.forEach { center ->
            // 3D bottom lip
            drawCircle(
                color = rimGold,
                radius = coinRadius,
                center = Offset(center.x, center.y + 3.dp.toPx()),
            )
            // Outer rim
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF59D).copy(alpha = if (claimed) 0.4f else 1f), baseGold, innerGold),
                    center = Offset(center.x - coinRadius * 0.3f, center.y - coinRadius * 0.3f),
                    radius = coinRadius * 1.4f,
                ),
                radius = coinRadius,
                center = center,
            )
            // Inner stamp ring
            drawCircle(
                color = Color.White.copy(alpha = 0.45f),
                radius = coinRadius * 0.66f,
                center = center,
                style = Stroke(width = 1.4.dp.toPx()),
            )
        }
    }
}

@Composable
private fun PromoVideoShowcasePlayer(
    tier: DailyPromoTier,
    language: AppLanguage,
    animationsOff: Boolean,
    onBack: () -> Unit,
    onClaim: () -> Unit,
) {
    var secondsLeft by remember(tier) { mutableIntStateOf(tier.watchSeconds) }
    LaunchedEffect(tier) {
        while (secondsLeft > 0) {
            delay(1_000L)
            secondsLeft -= 1
        }
    }
    val progress = ((tier.watchSeconds - secondsLeft).toFloat() / tier.watchSeconds.toFloat()).coerceIn(0f, 1f)

    val rayRotationState = if (!animationsOff) {
        val infinite = rememberInfiniteTransition(label = "promo_video_rays")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(5500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "promo_ray_deg",
        )
    } else {
        null
    }

    val slideIndex = ((tier.watchSeconds - secondsLeft) / 3) % 3
    val slideTitle = when (slideIndex) {
        0 -> tr(language, "هوش مصنوعی دوگانه جمنای و ChatGPT", "Dual Gemini + ChatGPT Referees & Coach")
        1 -> tr(language, "۷ سبک بازی جذاب و ۲۱۵+ لغت هوشمند", "7 Variants: Challenger, Reverse, Finglish & More")
        else -> tr(language, "حمایت از توسعه مستقل دفترچه اسم فامیل", "Supporting Independent App Development")
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Video Stage Canvas
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = RoyalNavy,
            border = BorderStroke(1.6.dp, RoyalGold),
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize(),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val rot = rayRotationState?.value ?: 0f
                    val center = Offset(size.width * 0.5f, size.height * 0.45f)
                    rotate(degrees = rot, pivot = center) {
                        for (i in 0 until 8) {
                            val angleRad = Math.toRadians(i * 45.0)
                            val end = Offset(
                                x = center.x + (kotlin.math.cos(angleRad) * size.maxDimension).toFloat(),
                                y = center.y + (kotlin.math.sin(angleRad) * size.maxDimension).toFloat(),
                            )
                            drawLine(
                                color = RoyalGold.copy(alpha = 0.09f),
                                start = center,
                                end = end,
                                strokeWidth = 22.dp.toPx(),
                            )
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = RoyalGold.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, RoyalGold),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = RoyalGoldTop,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = tr(language, tier.titleFa, tier.titleEn) + " • +${formatNum(tier.coinReward)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = RoyalGoldTop,
                            )
                        }
                    }
                    Text(
                        text = slideTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = tr(
                            language,
                            "استودیو علی امراللهی • دفترچه اسم فامیل",
                            "Ali Amrollahi Studio • Esm Famil Notebook",
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.78f),
                    )
                }

                // Bottom progress strip inside player
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    LinearProgressIndicator(
                        progress = { progress },
                        color = EmeraldPlayTop,
                        trackColor = Color.White.copy(alpha = 0.24f),
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                onClick = onBack,
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = tr(language, "بازگشت", "Back"),
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = tr(language, "بازگشت", "Back"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Button(
                onClick = onClaim,
                enabled = secondsLeft <= 0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldPlayTop,
                    contentColor = Color.White,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("promo_claim_reward_button"),
            ) {
                Text(
                    text = if (secondsLeft > 0) {
                        tr(
                            language,
                            "${formatNum(secondsLeft)} ثانیه تا دریافت +${formatNum(tier.coinReward)} سکه...",
                            "${secondsLeft}s until +${tier.coinReward} coins...",
                        )
                    } else {
                        tr(
                            language,
                            "دریافت +${formatNum(tier.coinReward)} سکه طلا!",
                            "Claim +${tier.coinReward} Coins!",
                        )
                    },
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}
