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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.VariantTextHelper
import com.example.model.AnimationLevel
import com.example.model.AppCardStyle
import com.example.model.AppLanguage
import com.example.model.BackgroundAtmosphere
import com.example.model.EconomyAndEnergyEngine
import com.example.model.EnergyState
import com.example.model.GameVariant
import com.example.model.GraphicsQuality
import com.example.model.PERSIAN_ALPHABET
import com.example.model.PersianHumorAndPersonaEngine
import com.example.model.PersonaProfile
import com.example.model.PlayerAvatar
import com.example.model.PlayerGender
import com.example.ui.theme.LocalAnimationLevel
import com.example.ui.theme.LocalAppCardStyle
import com.example.ui.theme.LocalAppSpeedPreset
import com.example.ui.theme.LocalBackgroundAtmosphere
import com.example.ui.theme.LocalBatterySaverEnabled
import com.example.ui.theme.LocalEnable3dSurfaces
import com.example.ui.theme.LocalGraphicsQuality
import com.example.ui.localization.badge
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.currentPersonaProfile
import com.example.ui.localization.formatClockText
import com.example.ui.localization.formatNum
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.localization.trTone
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
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Scenic atmospheric backdrop (leaf fall, sunshine, rain, snow, moonlight) or clean Persian tilework.
 */
@Composable
fun PersianTileBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.25f ||
        (isSystemInDarkTheme() && MaterialTheme.colorScheme.background.luminance() < 0.35f)
    val bgColor = MaterialTheme.colorScheme.background
    val graphicsQuality = LocalGraphicsQuality.current
    val batterySaver = LocalBatterySaverEnabled.current
    val animationLevel = LocalAnimationLevel.current
    val atmosphere = LocalBackgroundAtmosphere.current
    val patternTint = if (isDark) Color(0xFF4CC9F0).copy(alpha = 0.055f) else Color(0xFF38BDF8).copy(alpha = 0.085f)
    val topGlow = if (isDark) Color(0xFF1E88E5).copy(alpha = 0.22f) else Color(0xFF60A5FA).copy(alpha = 0.18f)

    val animateParticles = atmosphere != BackgroundAtmosphere.OFF &&
        animationLevel != AnimationLevel.OFF &&
        !batterySaver &&
        graphicsQuality != GraphicsQuality.LOW
    var animTimeSec by remember(atmosphere) { mutableFloatStateOf(1.25f) }
    LaunchedEffect(animateParticles, animationLevel, atmosphere) {
        if (!animateParticles) return@LaunchedEffect
        var lastNanos = 0L
        val pace = if (animationLevel == AnimationLevel.REDUCED) 0.55f else 1.0f
        while (isActive) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    animTimeSec += dt * pace
                }
                lastNanos = frameNanos
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor),
    ) {
        if (atmosphere != BackgroundAtmosphere.OFF) {
            val scenicDrawable = when (atmosphere) {
                BackgroundAtmosphere.LEAF_FALL, BackgroundAtmosphere.SUNSHINE -> R.drawable.img_bg_meadow_day
                BackgroundAtmosphere.RAIN -> R.drawable.img_bg_rainy_clouds
                BackgroundAtmosphere.SNOW -> R.drawable.img_bg_snowy_winter
                BackgroundAtmosphere.MOONLIGHT -> R.drawable.img_bg_night_moon
                BackgroundAtmosphere.OFF -> R.drawable.img_bg_meadow_day
            }
            val imageAlpha = when (atmosphere) {
                BackgroundAtmosphere.MOONLIGHT -> if (isDark) 0.72f else 0.56f
                BackgroundAtmosphere.RAIN -> if (isDark) 0.45f else 0.78f
                BackgroundAtmosphere.SNOW -> if (isDark) 0.42f else 0.78f
                BackgroundAtmosphere.LEAF_FALL, BackgroundAtmosphere.SUNSHINE -> if (isDark) 0.36f else 0.84f
                BackgroundAtmosphere.OFF -> 0f
            }
            Image(
                painter = painterResource(id = scenicDrawable),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = imageAlpha,
                modifier = Modifier.fillMaxSize(),
            )
            // Adaptive readability veil so foreground cards and headers always stay crisp
            val veilColors = when {
                isDark -> listOf(
                    bgColor.copy(alpha = if (atmosphere == BackgroundAtmosphere.MOONLIGHT) 0.32f else 0.52f),
                    bgColor.copy(alpha = if (atmosphere == BackgroundAtmosphere.MOONLIGHT) 0.24f else 0.44f),
                    bgColor.copy(alpha = 0.50f),
                )
                atmosphere == BackgroundAtmosphere.MOONLIGHT -> listOf(
                    bgColor.copy(alpha = 0.68f),
                    Color(0xFF0B1633).copy(alpha = 0.14f),
                    bgColor.copy(alpha = 0.28f),
                )
                atmosphere == BackgroundAtmosphere.RAIN -> listOf(
                    bgColor.copy(alpha = 0.42f),
                    bgColor.copy(alpha = 0.12f),
                    bgColor.copy(alpha = 0.22f),
                )
                else -> listOf(
                    bgColor.copy(alpha = 0.28f),
                    bgColor.copy(alpha = 0.06f),
                    bgColor.copy(alpha = 0.14f),
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(colors = veilColors)),
            )

            if (graphicsQuality != GraphicsQuality.LOW) {
                val particleCountScale = if (graphicsQuality == GraphicsQuality.BALANCED || animationLevel == AnimationLevel.REDUCED) 0.6f else 1f
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val t = animTimeSec
                    when (atmosphere) {
                        BackgroundAtmosphere.LEAF_FALL -> {
                            // Lush green leafy foliage accent on top-left and top-right corners
                            val cornerGreenA = Color(0xFF2E7D32).copy(alpha = if (isDark) 0.45f else 0.62f)
                            val cornerGreenB = Color(0xFF66BB6A).copy(alpha = if (isDark) 0.36f else 0.52f)
                            drawCircle(color = cornerGreenA, radius = 34.dp.toPx(), center = Offset(8.dp.toPx(), 12.dp.toPx()))
                            drawCircle(color = cornerGreenB, radius = 24.dp.toPx(), center = Offset(34.dp.toPx(), 6.dp.toPx()))
                            drawCircle(color = cornerGreenA, radius = 32.dp.toPx(), center = Offset(w - 6.dp.toPx(), 16.dp.toPx()))
                            drawCircle(color = cornerGreenB, radius = 22.dp.toPx(), center = Offset(w - 30.dp.toPx(), 4.dp.toPx()))

                            val leafCount = (14 * particleCountScale).toInt().coerceAtLeast(6)
                            for (i in 0 until leafCount) {
                                val seed = i * 0.618f
                                val cycle = (t * (0.09f + (i % 4) * 0.025f) + seed) % 1f
                                val baseX = if (i % 3 == 0) w * (0.08f + (i % 5) * 0.06f)
                                else if (i % 3 == 1) w * (0.92f - (i % 5) * 0.06f)
                                else w * ((0.14f + (i * 0.13f)) % 0.88f)
                                val sway = sin(t * 2.1f + i * 1.4f) * 24.dp.toPx()
                                val lx = (baseX + sway).coerceIn(-16f, w + 16f)
                                val ly = -24.dp.toPx() + cycle * (h + 48.dp.toPx())
                                val angle = (t * 48f + i * 37f) % 360f
                                val leafLen = (11f + (i % 3) * 3.5f).dp.toPx()
                                val leafW = leafLen * 0.56f
                                val leafColor = when (i % 4) {
                                    0 -> Color(0xFF4CAF50)
                                    1 -> Color(0xFF8BC34A)
                                    2 -> Color(0xFFD4E157)
                                    else -> Color(0xFFFFB300)
                                }.copy(alpha = 0.85f)
                                rotate(degrees = angle, pivot = Offset(lx, ly)) {
                                    val leafPath = Path().apply {
                                        moveTo(lx, ly - leafLen * 0.5f)
                                        quadraticTo(lx + leafW, ly, lx, ly + leafLen * 0.5f)
                                        quadraticTo(lx - leafW, ly, lx, ly - leafLen * 0.5f)
                                        close()
                                    }
                                    drawPath(leafPath, color = leafColor)
                                    drawLine(
                                        color = Color.White.copy(alpha = 0.35f),
                                        start = Offset(lx, ly - leafLen * 0.38f),
                                        end = Offset(lx, ly + leafLen * 0.38f),
                                        strokeWidth = 1.dp.toPx(),
                                    )
                                }
                            }
                        }

                        BackgroundAtmosphere.SUNSHINE -> {
                            val pulse = 0.78f + 0.22f * sin(t * 1.6f)
                            val sunCenter = Offset(w * 0.86f, h * 0.06f)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFFFF59D).copy(alpha = 0.45f * pulse),
                                        Color(0xFFFFD54F).copy(alpha = 0.16f * pulse),
                                        Color.Transparent,
                                    ),
                                    center = sunCenter,
                                    radius = w * 0.55f,
                                ),
                                center = sunCenter,
                                radius = w * 0.55f,
                            )
                            for (r in 0 until 5) {
                                val spread = 0.14f + r * 0.16f
                                val endOffset = Offset(w * (0.05f + spread * 0.8f), h * 0.65f)
                                drawLine(
                                    brush = Brush.linearGradient(
                                        colors = listOf(Color(0xFFFFF176).copy(alpha = 0.20f * pulse), Color.Transparent),
                                        start = sunCenter,
                                        end = endOffset,
                                    ),
                                    start = sunCenter,
                                    end = endOffset,
                                    strokeWidth = (28f + r * 10f).dp.toPx(),
                                )
                            }
                            val moteCount = (18 * particleCountScale).toInt().coerceAtLeast(8)
                            for (i in 0 until moteCount) {
                                val mx = w * ((0.09f + i * 0.17f + sin(t * 0.4f + i) * 0.04f) % 1f)
                                val my = h * ((0.85f - ((t * 0.04f + i * 0.13f) % 0.82f)))
                                val alphaMote = (0.28f + 0.42f * (0.5f + 0.5f * sin(t * 2.2f + i)))
                                drawCircle(
                                    color = Color(0xFFFFF9C4).copy(alpha = alphaMote),
                                    radius = (2.2f + (i % 3) * 1.2f).dp.toPx(),
                                    center = Offset(mx, my),
                                )
                            }
                        }

                        BackgroundAtmosphere.RAIN -> {
                            val dropCount = (34 * particleCountScale).toInt().coerceAtLeast(14)
                            for (i in 0 until dropCount) {
                                val cycle = (t * (0.68f + (i % 4) * 0.14f) + i * 0.31f) % 1f
                                val rx = ((w * (i * 0.137f % 1.05f)) - cycle * w * 0.16f + w) % w
                                val ry = -32.dp.toPx() + cycle * (h + 64.dp.toPx())
                                val len = (14f + (i % 3) * 7f).dp.toPx()
                                drawLine(
                                    color = Color(0xFFCAE9FF).copy(alpha = if (isDark) 0.46f else 0.58f),
                                    start = Offset(rx, ry),
                                    end = Offset(rx - len * 0.26f, ry + len),
                                    strokeWidth = (1.3f + (i % 2) * 0.6f).dp.toPx(),
                                    cap = StrokeCap.Round,
                                )
                            }
                        }

                        BackgroundAtmosphere.SNOW -> {
                            val flakeCount = (28 * particleCountScale).toInt().coerceAtLeast(12)
                            for (i in 0 until flakeCount) {
                                val cycle = (t * (0.11f + (i % 4) * 0.03f) + i * 0.27f) % 1f
                                val sx = (w * ((i * 0.193f) % 1f) + sin(t * 1.6f + i * 1.1f) * 18.dp.toPx() + w) % w
                                val sy = -18.dp.toPx() + cycle * (h + 36.dp.toPx())
                                val radius = (2.4f + (i % 4) * 1.3f).dp.toPx()
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.34f),
                                    radius = radius * 1.7f,
                                    center = Offset(sx, sy),
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.88f),
                                    radius = radius,
                                    center = Offset(sx, sy),
                                )
                            }
                        }

                        BackgroundAtmosphere.MOONLIGHT -> {
                            val moonCenter = Offset(w * 0.18f, h * 0.14f)
                            val glowPulse = 0.86f + 0.14f * sin(t * 1.3f)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFE0F2FE).copy(alpha = 0.34f * glowPulse),
                                        Color(0xFF93C5FD).copy(alpha = 0.12f * glowPulse),
                                        Color.Transparent,
                                    ),
                                    center = moonCenter,
                                    radius = w * 0.42f,
                                ),
                                center = moonCenter,
                                radius = w * 0.42f,
                            )
                            val starCount = (26 * particleCountScale).toInt().coerceAtLeast(10)
                            for (i in 0 until starCount) {
                                val stX = w * ((0.06f + i * 0.217f) % 0.96f)
                                val stY = h * ((0.05f + i * 0.143f) % 0.62f)
                                val twinkle = 0.22f + 0.72f * (0.5f + 0.5f * sin(t * (1.8f + (i % 3) * 0.7f) + i))
                                drawCircle(
                                    color = Color(0xFFF8FAFC).copy(alpha = twinkle),
                                    radius = (1.5f + (i % 3) * 0.9f).dp.toPx(),
                                    center = Offset(stX, stY),
                                )
                            }
                        }

                        BackgroundAtmosphere.OFF -> Unit
                    }
                }
            }
        } else if (graphicsQuality != GraphicsQuality.LOW && !batterySaver) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(topGlow, Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.42f,
                    )
                )
                val step = if (graphicsQuality == GraphicsQuality.BALANCED) 168.dp.toPx() else 112.dp.toPx()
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
                        if (graphicsQuality == GraphicsQuality.HIGH) {
                            drawCircle(
                                color = patternTint,
                                radius = 3.dp.toPx(),
                                center = Offset(x, y),
                            )
                        }
                        x += step
                    }
                    y += step * 0.85f
                    row++
                }
            }
        }
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
            content()
        }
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
    val animationLevel = LocalAnimationLevel.current
    val batterySaver = LocalBatterySaverEnabled.current
    val speedScale = LocalAppSpeedPreset.current.durationScale
    val animationsDisabled = animationLevel == AnimationLevel.OFF || batterySaver

    val pressOffset by animateDpAsState(
        targetValue = if (pressed && enabled) lipHeight - 1.dp else 0.dp,
        animationSpec = if (animationsDisabled) tween(0) else tween((90 * speedScale).toInt().coerceAtLeast(30)),
        label = "btn_3d_offset",
    )
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && enabled && !animationsDisabled) 0.97f else 1f,
        animationSpec = if (animationsDisabled) tween(0) else tween((90 * speedScale).toInt().coerceAtLeast(30)),
        label = "btn_3d_scale",
    )

    val shimmerProgress = remember { Animatable(-0.35f) }
    LaunchedEffect(shimmer, enabled, animationsDisabled) {
        if (shimmer && enabled && !animationsDisabled && animationLevel == AnimationLevel.FULL) {
            shimmerProgress.snapTo(-0.35f)
            delay((280L * speedScale).toLong())
            shimmerProgress.animateTo(
                targetValue = 1.35f,
                animationSpec = tween(durationMillis = (1100 * speedScale).toInt().coerceAtLeast(300), easing = FastOutSlowInEasing),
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

data class ResolvedCardAppearance(
    val topColor: Color,
    val midColor: Color,
    val bottomColor: Color,
    val borderColor: Color,
    val lipColor: Color,
    val usesDarkSurfaceContent: Boolean,
)

@Composable
fun resolveCardAppearance(
    cardStyle: AppCardStyle = LocalAppCardStyle.current,
    explicitContainerColor: Color = Color.Unspecified,
    explicitBorderColor: Color = Color.Unspecified,
    explicitLipColor: Color = Color.Unspecified,
): ResolvedCardAppearance {
    val baseSurface = MaterialTheme.colorScheme.surface
    val isDarkApp = baseSurface.luminance() < 0.45f
    val useCustomExplicit = explicitContainerColor != Color.Unspecified && explicitContainerColor != baseSurface

    if (useCustomExplicit) {
        val top = lerp(explicitContainerColor, Color.White, 0.08f)
        val bottom = lerp(explicitContainerColor, Color.Black, 0.06f)
        val border = if (explicitBorderColor != Color.Unspecified) {
            explicitBorderColor
        } else {
            MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        }
        val lip = if (explicitLipColor != Color.Unspecified) {
            explicitLipColor
        } else {
            lerp(explicitContainerColor, Color.Black, 0.25f)
        }
        return ResolvedCardAppearance(
            topColor = top,
            midColor = explicitContainerColor,
            bottomColor = bottom,
            borderColor = border,
            lipColor = lip,
            usesDarkSurfaceContent = explicitContainerColor.luminance() < 0.36f,
        )
    }

    val (top, mid, bottom, defaultBorder, defaultLip, darkContent) = when (cardStyle) {
        AppCardStyle.QUIZ_BLUE -> CardPaletteTuple(
            top = Color(0xFF2288DA),
            mid = Color(0xFF1267B5),
            bottom = Color(0xFF0A4A8A),
            border = Color(0xFF7AD0FF),
            lip = Color(0xFF063466),
            darkContent = true,
        )
        AppCardStyle.SKY_BLUE -> if (isDarkApp) {
            CardPaletteTuple(
                top = Color(0xFF184C75),
                mid = Color(0xFF11395A),
                bottom = Color(0xFF0B2842),
                border = Color(0xFF5FB5F5),
                lip = Color(0xFF061B2E),
                darkContent = true,
            )
        } else {
            CardPaletteTuple(
                top = Color(0xFFEAF6FF),
                mid = Color(0xFFD7EEFF),
                bottom = Color(0xFFC0E3FD),
                border = Color(0xFF53ADEF),
                lip = Color(0xFF2F8FD6),
                darkContent = false,
            )
        }
        AppCardStyle.ROYAL_GOLD_BLUE -> CardPaletteTuple(
            top = Color(0xFF1C538A),
            mid = Color(0xFF113A66),
            bottom = Color(0xFF092545),
            border = RoyalGold,
            lip = RoyalGoldLip,
            darkContent = true,
        )
        AppCardStyle.GLASS_WHITE -> if (isDarkApp) {
            CardPaletteTuple(
                top = Color(0xFF1E2B3E),
                mid = Color(0xFF172130),
                bottom = Color(0xFF111926),
                border = Color(0xFF425B7A),
                lip = Color(0xFF0A1019),
                darkContent = true,
            )
        } else {
            CardPaletteTuple(
                top = Color(0xFFFFFFFF),
                mid = Color(0xFFF6FAFE),
                bottom = Color(0xFFEBF3FB),
                border = Color(0xFFB3D0EA),
                lip = Color(0xFF93BADB),
                darkContent = false,
            )
        }
        AppCardStyle.THEME_MATCHED -> CardPaletteTuple(
            top = lerp(baseSurface, Color.White, 0.06f),
            mid = baseSurface,
            bottom = lerp(baseSurface, Color.Black, 0.035f),
            border = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
            lip = lerp(baseSurface, Color.Black, 0.24f),
            darkContent = isDarkApp,
        )
    }

    val resolvedBorder = if (
        explicitBorderColor != Color.Unspecified &&
        cardStyle == AppCardStyle.THEME_MATCHED
    ) {
        explicitBorderColor
    } else if (
        explicitBorderColor != Color.Unspecified &&
        explicitBorderColor != MaterialTheme.colorScheme.outline.copy(alpha = 0.45f) &&
        explicitBorderColor != MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    ) {
        if (darkContent && explicitBorderColor.luminance() < 0.42f) {
            lerp(explicitBorderColor, Color.White, 0.45f)
        } else {
            explicitBorderColor
        }
    } else {
        defaultBorder
    }

    return ResolvedCardAppearance(
        topColor = top,
        midColor = mid,
        bottomColor = bottom,
        borderColor = resolvedBorder,
        lipColor = defaultLip,
        usesDarkSurfaceContent = darkContent,
    )
}

private data class CardPaletteTuple(
    val top: Color,
    val mid: Color,
    val bottom: Color,
    val border: Color,
    val lip: Color,
    val darkContent: Boolean,
)

@Composable
fun isDarkCardSurface(): Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.45f

@Composable
fun cardSurfaceAccent(rawAccent: Color): Color {
    val onDarkSurface = isDarkCardSurface()
    return if (onDarkSurface && rawAccent.luminance() < 0.48f) {
        lerp(rawAccent, Color.White, 0.62f)
    } else {
        rawAccent
    }
}

@Composable
fun cardInnerSurfaceColor(
    accent: Color? = null,
    alpha: Float = 0.52f,
): Color {
    return if (isDarkCardSurface()) {
        val base = Color(0xFF08396B)
        if (accent != null) {
            val lightAccent = if (accent.luminance() < 0.45f) lerp(accent, Color.White, 0.58f) else accent
            lerp(base, lightAccent, 0.16f).copy(alpha = 0.88f)
        } else {
            base.copy(alpha = 0.82f)
        }
    } else {
        if (accent != null) {
            accent.copy(alpha = 0.10f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha)
        }
    }
}

@Composable
fun cardFilterChipColors(
    selectedAccent: Color = RoyalGoldTop,
): SelectableChipColors {
    val dark = isDarkCardSurface()
    return if (dark) {
        val selectedDarkInk = selectedAccent.luminance() > 0.45f
        FilterChipDefaults.filterChipColors(
            containerColor = Color(0xFF08396B).copy(alpha = 0.88f),
            labelColor = Color.White,
            iconColor = Color(0xFFBAE6FD),
            selectedContainerColor = selectedAccent,
            selectedLabelColor = if (selectedDarkInk) Color(0xFF082848) else Color.White,
            selectedLeadingIconColor = if (selectedDarkInk) Color(0xFF082848) else Color.White,
        )
    } else {
        val selectedDarkInk = selectedAccent.luminance() > 0.55f
        FilterChipDefaults.filterChipColors(
            containerColor = Color(0xFFE2F2FE),
            labelColor = Color(0xFF082848),
            iconColor = Color(0xFF0E63B3),
            selectedContainerColor = selectedAccent,
            selectedLabelColor = if (selectedDarkInk) Color(0xFF082848) else Color.White,
            selectedLeadingIconColor = if (selectedDarkInk) Color(0xFF082848) else Color.White,
        )
    }
}

@Composable
fun cardOutlinedTextFieldColors(): TextFieldColors {
    val dark = isDarkCardSurface()
    return if (dark) {
        OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            cursorColor = RoyalGoldTop,
            focusedBorderColor = RoyalGoldTop,
            unfocusedBorderColor = Color(0xFF7AD0FF).copy(alpha = 0.72f),
            focusedLabelColor = RoyalGoldTop,
            unfocusedLabelColor = Color(0xFFE0F2FE),
            focusedPlaceholderColor = Color(0xFFB9DCF7),
            unfocusedPlaceholderColor = Color(0xFFB9DCF7),
            focusedContainerColor = Color(0xFF08396B).copy(alpha = 0.75f),
            unfocusedContainerColor = Color(0xFF07325E).copy(alpha = 0.60f),
            focusedTrailingIconColor = Color.White,
            unfocusedTrailingIconColor = Color(0xFFBAE6FD),
            focusedLeadingIconColor = RoyalGoldTop,
            unfocusedLeadingIconColor = Color(0xFFBAE6FD),
            focusedSupportingTextColor = Color(0xFFE0F2FE),
            unfocusedSupportingTextColor = Color(0xFFB9DCF7),
        )
    } else {
        OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color(0xFF082848),
            unfocusedTextColor = Color(0xFF082848),
            cursorColor = Color(0xFF0E63B3),
            focusedBorderColor = Color(0xFF0E63B3),
            unfocusedBorderColor = Color(0xFF53ADEF),
            focusedLabelColor = Color(0xFF0E63B3),
            unfocusedLabelColor = Color(0xFF1A4B78),
            focusedPlaceholderColor = Color(0xFF3E6C96),
            unfocusedPlaceholderColor = Color(0xFF3E6C96),
            focusedContainerColor = Color(0xFFF4FAFF),
            unfocusedContainerColor = Color(0xFFEAF6FF),
        )
    }
}

@Composable
private fun rememberAdaptedCardColorScheme(
    base: ColorScheme,
    cardStyle: AppCardStyle,
    usesDarkSurfaceContent: Boolean,
): ColorScheme {
    return remember(base, cardStyle, usesDarkSurfaceContent) {
        when {
            cardStyle == AppCardStyle.QUIZ_BLUE || cardStyle == AppCardStyle.ROYAL_GOLD_BLUE -> base.copy(
                background = Color(0xFF0B4E8A),
                onBackground = Color.White,
                surface = Color(0xFF0E589E),
                onSurface = Color.White,
                surfaceVariant = Color(0xFF094078),
                onSurfaceVariant = Color(0xFFE0F2FE),
                primary = RoyalGoldTop,
                onPrimary = Color(0xFF082848),
                primaryContainer = Color(0xFF083E73),
                onPrimaryContainer = Color.White,
                secondary = Color(0xFF8CE99A),
                onSecondary = Color(0xFF073B1A),
                secondaryContainer = Color(0xFF0A4B88),
                onSecondaryContainer = Color(0xFFE0F2FE),
                tertiaryContainer = Color(0xFF0A447A),
                onTertiaryContainer = Color.White,
                outline = Color(0xFF7AD0FF),
                outlineVariant = Color(0xFF4CA8EB),
                error = Color(0xFFFFB4AB),
                onError = Color(0xFF690005),
                errorContainer = Color(0xFF93000A),
                onErrorContainer = Color.White,
                surfaceContainerLowest = Color(0xFF073361),
                surfaceContainerLow = Color(0xFF0A4785),
                surfaceContainer = Color(0xFF0C5194),
                surfaceContainerHigh = Color(0xFF1060AC),
                surfaceContainerHighest = Color(0xFF156EC2),
            )
            usesDarkSurfaceContent -> base.copy(
                background = Color(0xFF0A2447),
                onBackground = Color.White,
                surface = Color(0xFF0E315E),
                onSurface = Color.White,
                surfaceVariant = Color(0xFF143E75),
                onSurfaceVariant = Color(0xFFE0F2FE),
                primary = if (base.primary.luminance() < 0.45f) RoyalGoldTop else base.primary,
                onPrimary = Color(0xFF082848),
                primaryContainer = Color(0xFF092A52),
                onPrimaryContainer = Color.White,
                secondaryContainer = Color(0xFF12386B),
                onSecondaryContainer = Color(0xFFE0F2FE),
                outline = if (base.outline.luminance() < 0.45f) Color(0xFF7AD0FF) else base.outline,
                outlineVariant = Color(0xFF3E82C4),
                error = Color(0xFFFFB4AB),
                errorContainer = Color(0xFF93000A),
                onErrorContainer = Color.White,
                surfaceContainerLow = Color(0xFF0C2A52),
                surfaceContainer = Color(0xFF0E315E),
                surfaceContainerHigh = Color(0xFF133D73),
                surfaceContainerHighest = Color(0xFF184988),
            )
            else -> base
        }
    }
}

/**
 * Tactile beveled 3D card container with customizable Quiz-Blue & royal card styles.
 */
@Composable
fun Game3DSurfaceCard(
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Unspecified,
    borderColor: Color = Color.Unspecified,
    lipColor: Color = Color.Unspecified,
    cornerRadius: Dp = 20.dp,
    lipHeight: Dp = 3.5.dp,
    contentPadding: Dp = 14.dp,
    infoTitle: String? = null,
    infoBody: String? = null,
    infoHighlights: List<String> = emptyList(),
    infoTestTag: String? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val use3d = LocalEnable3dSurfaces.current
    val cardStyle = LocalAppCardStyle.current
    val appearance = resolveCardAppearance(
        cardStyle = cardStyle,
        explicitContainerColor = containerColor,
        explicitBorderColor = borderColor,
        explicitLipColor = lipColor,
    )
    val effectiveLip = if (use3d) lipHeight else 0.dp
    val adaptedColors = rememberAdaptedCardColorScheme(
        base = MaterialTheme.colorScheme,
        cardStyle = cardStyle,
        usesDarkSurfaceContent = appearance.usesDarkSurfaceContent,
    )
    val interactionSource = remember { MutableInteractionSource() }

    val cardBody: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = if (use3d) {
                        Brush.verticalGradient(listOf(appearance.topColor, appearance.midColor, appearance.bottomColor))
                    } else {
                        Brush.verticalGradient(listOf(appearance.midColor, appearance.midColor))
                    },
                ),
        ) {
            if (use3d) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .padding(horizontal = (cornerRadius.value * 0.45f).dp)
                        .background(Color.White.copy(alpha = if (appearance.usesDarkSurfaceContent) 0.28f else 0.45f)),
                )
            }
            val innerContent: @Composable () -> Unit = {
                Column(
                    modifier = Modifier.padding(contentPadding),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    content = content,
                )
            }
            if (appearance.usesDarkSurfaceContent) {
                MaterialTheme(colorScheme = adaptedColors) {
                    CompositionLocalProvider(LocalContentColor provides Color.White) {
                        innerContent()
                    }
                }
            } else {
                innerContent()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = effectiveLip)
            .let { if (onClick != null) it.bouncyPressScale(interactionSource, pressedScale = 0.96f) else it },
    ) {
        if (use3d && effectiveLip > 0.dp) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(y = effectiveLip)
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(appearance.lipColor),
            )
        }
        if (onClick != null) {
            Surface(
                onClick = onClick,
                interactionSource = interactionSource,
                shape = RoundedCornerShape(cornerRadius),
                color = Color.Transparent,
                border = BorderStroke(if (use3d) 1.4.dp else 1.dp, appearance.borderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize(),
                content = cardBody,
            )
        } else {
            Surface(
                shape = RoundedCornerShape(cornerRadius),
                color = Color.Transparent,
                border = BorderStroke(if (use3d) 1.4.dp else 1.dp, appearance.borderColor),
                modifier = Modifier.fillMaxWidth(),
                content = cardBody,
            )
        }
        if (!infoTitle.isNullOrBlank() && !infoBody.isNullOrBlank()) {
            SectionInfoBadgeButton(
                infoTitle = infoTitle,
                infoBody = infoBody,
                extraHighlights = infoHighlights,
                testTagName = infoTestTag ?: "card_info_button",
                badgeSize = 24.dp,
                compactCornerHitBox = true,
                modifier = Modifier.align(Alignment.TopEnd),
            )
        }
    }
}

/**
 * Glossy 3D single-row 4-item HUD bar: Coins (+), Hearts (+), Coffee 10-bar, and Fillable Level XP bar.
 */
@Composable
fun RoyalHudTopBar(
    level: Int = 1,
    currentLevelXp: Int = 0,
    nextLevelXp: Int? = 100,
    levelProgress: Float = 0f,
    careerScore: Int = 0,
    winStreak: Int = 0,
    hearts: Int = EconomyAndEnergyEngine.DEFAULT_HEARTS,
    onOpenProfile: () -> Unit = {},
    onOpenAchievements: () -> Unit,
    onOpenCoinShop: (() -> Unit)? = null,
    onOpenHeartShop: (() -> Unit)? = null,
    coins: Int = 0,
    energyRemaining: Int = EconomyAndEnergyEngine.MAX_DAILY_ENERGY,
    energyMax: Int = EconomyAndEnergyEngine.MAX_DAILY_ENERGY,
    energyState: EnergyState? = null,
    onEnergyClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val effectiveEnergy = energyState ?: EnergyState(
        currentEnergy = energyRemaining,
        maxEnergy = energyMax,
    )
    val safeMax = effectiveEnergy.maxEnergy.coerceAtLeast(1)
    val safeEnergy = effectiveEnergy.clampedEnergy
    val isOrangeBoost = effectiveEnergy.isOrangeBoosted
    val exhausted = safeEnergy <= 0
    val use3d = LocalEnable3dSurfaces.current

    val crownScaleAnim = remember { Animatable(1f) }
    LaunchedEffect(coins, safeEnergy, hearts, level) {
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

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(effectiveEnergy.nextRecoveryAtMs, safeEnergy, safeMax) {
        if (safeEnergy < safeMax && effectiveEnergy.nextRecoveryAtMs > 0L) {
            while (true) {
                nowMs = System.currentTimeMillis()
                delay(1_000L)
            }
        }
    }
    val remainingMs = if (safeEnergy < safeMax) effectiveEnergy.remainingRecoveryMs(nowMs) else 0L
    val remainingSeconds = ((remainingMs + 999L) / 1000L).toInt().coerceAtLeast(0)
    val showTimer = safeEnergy < safeMax && remainingSeconds > 0
    val lang = currentAppLanguage()

    val coffeeBrown = Color(0xFF6F4E37)
    val energyOrange = Color(0xFFF57C00)
    val heartCrimson = Color(0xFFE53935)
    val heartLip = Color(0xFFB71C1C)
    val coffeeAccent = when {
        isOrangeBoost -> energyOrange
        exhausted -> ScoreZeroRed
        safeEnergy <= 3 -> TerracottaRose
        else -> coffeeBrown
    }
    val energyInteraction = remember { MutableInteractionSource() }
    val levelInteraction = remember { MutableInteractionSource() }
    val animatedLevelProgress by animateFloatAsState(
        targetValue = levelProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "hud_level_xp_progress",
    )

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val isCompactHud = maxWidth < 460.dp
        val isUltraCompact = maxWidth < 360.dp
        val pillHeight = if (isCompactHud) 40.dp else 44.dp
        val pillGap = if (isCompactHud) 4.dp else 7.dp

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(pillGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 1. Coins + (+) button
            HudResourcePill(
                icon = Icons.Rounded.MonetizationOn,
                iconTint = RoyalGoldTop,
                iconScaleProvider = { crownScaleAnim.value },
                label = formatNum(coins),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                borderColor = RoyalGold.copy(alpha = 0.85f),
                lipColor = RoyalGoldLip.copy(alpha = 0.56f),
                onClick = onOpenAchievements,
                onPlusClick = onOpenCoinShop,
                plusTestTag = "hud_coins_plus_button",
                plusContentDescription = tr(lang, "پکیج روزانه سکه", "Daily Coin Store"),
                compact = isCompactHud,
                ultraCompact = isUltraCompact,
                pillHeight = pillHeight,
                modifier = Modifier.testTag("hud_coins_pill"),
            )

            // 2. Hearts + (+) button
            HudResourcePill(
                icon = Icons.Rounded.Favorite,
                iconTint = heartCrimson,
                iconScaleProvider = { crownScaleAnim.value },
                label = formatNum(hearts),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                borderColor = heartCrimson.copy(alpha = 0.72f),
                lipColor = heartLip.copy(alpha = 0.45f),
                onClick = onOpenProfile,
                onPlusClick = onOpenHeartShop,
                plusTestTag = "hud_hearts_plus_button",
                plusContentDescription = tr(lang, "فروشگاه قلب", "Hearts Store"),
                compact = isCompactHud,
                ultraCompact = isUltraCompact,
                pillHeight = pillHeight,
                modifier = Modifier.testTag("hud_hearts_pill"),
            )

            // 3. Coffee Energy 10-bar
            val energyLip = if (use3d) 3.dp else 0.dp
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(bottom = energyLip)
                    .bouncyPressScale(energyInteraction, pressedScale = 0.94f),
            ) {
                if (use3d) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .offset(y = energyLip)
                            .clip(RoundedCornerShape(999.dp))
                            .background(coffeeAccent.copy(alpha = 0.42f)),
                    )
                }
                Surface(
                    onClick = onEnergyClick,
                    interactionSource = energyInteraction,
                    shape = RoundedCornerShape(999.dp),
                    color = when {
                        isOrangeBoost -> energyOrange.copy(alpha = 0.16f)
                        exhausted -> ScoreZeroRed.copy(alpha = 0.14f)
                        else -> MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(1.3.dp, coffeeAccent.copy(alpha = 0.78f)),
                    shadowElevation = if (use3d) 0.dp else 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(pillHeight)
                        .minimumInteractiveComponentSize()
                        .testTag("hud_coffee_energy_pill"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (isCompactHud) 4.dp else 6.dp),
                        modifier = Modifier.padding(
                            horizontal = if (isCompactHud) 6.dp else 9.dp,
                            vertical = 3.dp,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalCafe,
                            contentDescription = tr(lang, "انرژی قهوه", "Coffee Energy"),
                            tint = coffeeAccent,
                            modifier = Modifier.size(if (isCompactHud) 15.dp else 17.dp),
                        )
                        Column(
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "${formatNum(safeEnergy)}/${formatNum(safeMax)}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = if (isUltraCompact) 9.sp else 10.sp,
                                    ),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = when {
                                        isOrangeBoost -> energyOrange
                                        exhausted -> ScoreZeroRed
                                        else -> MaterialTheme.colorScheme.onSurface
                                    },
                                    maxLines = 1,
                                    softWrap = false,
                                )
                                if (showTimer) {
                                    Text(
                                        text = formatClockText(remainingSeconds, lang),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = if (isUltraCompact) 8.5.sp else 9.sp,
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        color = coffeeAccent,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.testTag("hud_energy_countdown_text"),
                                    )
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(1.5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("coffee_energy_segments_row"),
                            ) {
                                for (idx in 0 until safeMax) {
                                    val active = idx < safeEnergy
                                    val segColor = when {
                                        !active -> MaterialTheme.colorScheme.surfaceVariant
                                        isOrangeBoost -> energyOrange
                                        safeEnergy <= 2 -> TerracottaRose
                                        safeEnergy <= 5 -> RoyalGold
                                        else -> EmeraldPlay
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(if (isCompactHud) 6.5.dp else 8.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(segColor),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Fillable Level XP Bar (e.g. Lv.8 • 1650/2000)
            val levelLip = if (use3d) 3.dp else 0.dp
            Box(
                modifier = Modifier
                    .weight(1.06f)
                    .padding(bottom = levelLip)
                    .bouncyPressScale(levelInteraction, pressedScale = 0.94f),
            ) {
                if (use3d) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .offset(y = levelLip)
                            .clip(RoundedCornerShape(999.dp))
                            .background(RoyalGoldLip.copy(alpha = 0.7f)),
                    )
                }
                Surface(
                    onClick = onOpenProfile,
                    interactionSource = levelInteraction,
                    shape = RoundedCornerShape(999.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.3.dp, RoyalGold),
                    shadowElevation = if (use3d) 0.dp else 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(pillHeight)
                        .minimumInteractiveComponentSize()
                        .testTag("hud_level_pill"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (isCompactHud) 4.dp else 6.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.verticalGradient(
                                    listOf(Color(0xFF196CB8), Color(0xFF0C4A86)),
                                ),
                            )
                            .padding(
                                horizontal = if (isCompactHud) 6.dp else 9.dp,
                                vertical = 3.dp,
                            ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = tr(lang, "سطح بازیکن", "Player Level"),
                            tint = RoyalGoldTop,
                            modifier = Modifier.size(if (isCompactHud) 15.dp else 17.dp),
                        )
                        Column(
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = if (isCompactHud) {
                                        tr(lang, "س.${formatNum(level)}", "Lv.${formatNum(level)}")
                                    } else {
                                        tr(lang, "سطح ${formatNum(level)}", "Lv.${formatNum(level)}")
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = if (isUltraCompact) 9.sp else 9.5.sp,
                                    ),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                                Text(
                                    text = if (nextLevelXp != null) {
                                        "${formatNum(currentLevelXp)}/${formatNum(nextLevelXp)}"
                                    } else {
                                        "MAX"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = if (isUltraCompact) 8.5.sp else 9.sp,
                                    ),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = RoyalGoldTop,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.testTag("hud_level_xp_text"),
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(if (isCompactHud) 6.5.dp else 8.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color.White.copy(alpha = 0.22f))
                                    .testTag("hud_level_progress_bar"),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedLevelProgress.coerceAtLeast(0.04f))
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(
                                            brush = Brush.horizontalGradient(
                                                listOf(RoyalGoldTop, RoyalGold),
                                            ),
                                        ),
                                )
                            }
                        }
                    }
                }
            }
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
    lipColor: Color = borderColor.copy(alpha = 0.55f),
    onClick: () -> Unit,
    onPlusClick: (() -> Unit)? = null,
    plusTestTag: String = "hud_coins_plus_button",
    plusContentDescription: String = "",
    compact: Boolean = false,
    ultraCompact: Boolean = false,
    pillHeight: Dp = 40.dp,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val use3d = LocalEnable3dSurfaces.current
    val pillLip = if (use3d) 3.dp else 0.dp
    val lang = currentAppLanguage()

    Box(
        modifier = modifier
            .padding(bottom = pillLip)
            .bouncyPressScale(interaction, pressedScale = 0.93f),
    ) {
        if (use3d) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(y = pillLip)
                    .clip(RoundedCornerShape(999.dp))
                    .background(lipColor),
            )
        }
        Surface(
            onClick = onClick,
            interactionSource = interaction,
            shape = RoundedCornerShape(999.dp),
            color = containerColor,
            border = BorderStroke(1.3.dp, borderColor),
            shadowElevation = if (use3d) 0.dp else 2.dp,
            modifier = Modifier
                .height(pillHeight)
                .minimumInteractiveComponentSize(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(
                    start = if (compact) 6.dp else 9.dp,
                    end = when {
                        onPlusClick != null && compact -> 3.dp
                        onPlusClick != null -> 5.dp
                        compact -> 7.dp
                        else -> 11.dp
                    },
                    top = 3.dp,
                    bottom = 3.dp,
                ),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier
                        .size(if (ultraCompact) 14.dp else if (compact) 15.dp else 18.dp)
                        .graphicsLayer {
                            val s = iconScaleProvider()
                            scaleX = s
                            scaleY = s
                        },
                )
                Spacer(modifier = Modifier.width(if (compact) 3.dp else 5.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = if (ultraCompact) 10.sp else if (compact) 11.sp else 12.sp,
                    ),
                    fontWeight = FontWeight.ExtraBold,
                    color = contentColor,
                    maxLines = 1,
                    softWrap = false,
                )
                if (onPlusClick != null) {
                    Spacer(modifier = Modifier.width(if (compact) 3.dp else 5.dp))
                    Surface(
                        onClick = onPlusClick,
                        shape = RoundedCornerShape(999.dp),
                        color = EmeraldPlayTop,
                        border = BorderStroke(1.dp, EmeraldPlay),
                        modifier = Modifier
                            .size(if (ultraCompact) 20.dp else if (compact) 22.dp else 26.dp)
                            .testTag(plusTestTag),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = plusContentDescription.ifBlank {
                                    tr(lang, "افزایش موجودی", "Add More")
                                },
                                tint = Color.White,
                                modifier = Modifier.size(if (compact) 13.dp else 15.dp),
                            )
                        }
                    }
                }
            }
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
    val animationLevel = LocalAnimationLevel.current
    val batterySaver = LocalBatterySaverEnabled.current
    val allowFullMotion = animationLevel == AnimationLevel.FULL && !batterySaver
    val pulseScaleState = if (isUrgent && allowFullMotion) {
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
    val sweepGlintAngleState = if (allowFullMotion && totalDurationSeconds > 0) {
        val sweepTransition = rememberInfiniteTransition(label = "ring_glint")
        sweepTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = if (isUrgent) 1400 else 2800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "ring_glint_angle",
        )
    } else {
        null
    }
    val digitTickScale = remember { Animatable(1f) }
    LaunchedEffect(remainingSeconds, allowFullMotion) {
        if (allowFullMotion && totalDurationSeconds > 0 && remainingSeconds in 1..10) {
            digitTickScale.snapTo(1.24f)
            digitTickScale.animateTo(
                1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            )
        } else {
            digitTickScale.snapTo(1f)
        }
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
            val glintAngle = sweepGlintAngleState?.value
            if (glintAngle != null && animatedSweep > 24f) {
                drawArc(
                    color = Color.White.copy(alpha = 0.55f),
                    startAngle = -90f + (glintAngle % animatedSweep),
                    sweepAngle = 16f.coerceAtMost(animatedSweep * 0.25f),
                    useCenter = false,
                    style = Stroke(width = stroke * 0.6f, cap = StrokeCap.Round),
                )
            }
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
            modifier = Modifier.graphicsLayer {
                val ds = digitTickScale.value
                scaleX = ds
                scaleY = ds
            },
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
    infoTitle: String? = null,
    infoBody: String? = null,
    infoHighlights: List<String> = emptyList(),
    infoTestTag: String? = null,
    modifier: Modifier = Modifier,
) {
    var displayedLetter by remember(roundNumber, targetLetter) { mutableStateOf(targetLetter) }
    var isSpinning by remember(roundNumber, targetLetter) { mutableStateOf(true) }
    val popScale = remember { Animatable(0.92f) }
    val englishMappedLetter = remember(targetLetter, gameVariant) {
        if (gameVariant == GameVariant.ENGLISH) VariantTextHelper.persianToEnglishLetter(targetLetter) else null
    }

    val animationLevel = LocalAnimationLevel.current
    val batterySaver = LocalBatterySaverEnabled.current
    val speedScale = LocalAppSpeedPreset.current.durationScale
    LaunchedEffect(roundNumber, targetLetter, animationLevel, batterySaver) {
        if (animationLevel == AnimationLevel.OFF || batterySaver) {
            displayedLetter = targetLetter
            isSpinning = false
            popScale.snapTo(1f)
        } else {
            isSpinning = true
            val ticks = if (animationLevel == AnimationLevel.REDUCED) 4 else 8
            for (i in 0 until ticks) {
                displayedLetter = PERSIAN_ALPHABET[(i * 5 + roundNumber * 3) % PERSIAN_ALPHABET.size]
                delay(((45L + i * 8L) * speedScale).toLong().coerceAtLeast(18L))
            }
            displayedLetter = targetLetter
            isSpinning = false
            popScale.snapTo(1.10f)
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            )
        }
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
            horizontalArrangement = Arrangement.spacedBy(8.dp),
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
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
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
                if (!infoTitle.isNullOrBlank() && !infoBody.isNullOrBlank()) {
                    SectionInfoBadgeButton(
                        infoTitle = infoTitle,
                        infoBody = infoBody,
                        extraHighlights = infoHighlights,
                        testTagName = infoTestTag ?: "letter_roulette_info_btn",
                        badgeSize = 24.dp,
                        compactCornerHitBox = true,
                    )
                }
            }
        }
    }
}

@Composable
fun SectionCrownHeader(
    title: String,
    icon: ImageVector = Icons.Rounded.AutoAwesome,
    accentColor: Color = RoyalGoldTop,
    infoTitle: String? = null,
    infoBody: String? = null,
    infoHighlights: List<String> = emptyList(),
    infoTestTag: String? = null,
    modifier: Modifier = Modifier,
) {
    val visibleAccent = if (accentColor.luminance() < 0.48f) {
        lerp(accentColor, Color.White, 0.58f)
    } else {
        accentColor
    }
    val pillContent: @Composable (Modifier) -> Unit = { pillMod ->
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = Color(0xFF0C4F8D).copy(alpha = 0.86f),
            border = BorderStroke(1.dp, Color(0xFF7AD0FF).copy(alpha = 0.55f)),
            modifier = pillMod,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = visibleAccent.copy(alpha = 0.22f),
                    modifier = Modifier.size(26.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = visibleAccent,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                )
            }
        }
    }
    if (!infoTitle.isNullOrBlank() && !infoBody.isNullOrBlank()) {
        Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            pillContent(Modifier.weight(1f, fill = false))
            SectionInfoBadgeButton(
                infoTitle = infoTitle,
                infoBody = infoBody,
                extraHighlights = infoHighlights,
                testTagName = infoTestTag ?: "section_header_info_button",
                badgeSize = 25.dp,
            )
        }
    } else {
        pillContent(modifier)
    }
}

private val InfoBlueTop = Color(0xFF38BDF8)
private val InfoBlueBottom = Color(0xFF0284C7)
private val InfoBlueBorder = Color(0xFFBAE6FD)

/**
 * Glossy circular blue `i` (Information / Help) button placed neatly in card/section corners.
 * Tapping opens a themed bilingual explanation dialog describing the section's purpose and controls.
 */
@Composable
fun SectionInfoBadgeButton(
    infoTitle: String,
    infoBody: String,
    modifier: Modifier = Modifier,
    badgeSize: Dp = 24.dp,
    extraHighlights: List<String> = emptyList(),
    testTagName: String = "section_info_button",
    compactCornerHitBox: Boolean = false,
) {
    var showDialog by remember { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val lang = currentAppLanguage()
    val accessibilityLabel = tr("اطلاعات و راهنمای این بخش: $infoTitle", "Section info: $infoTitle")

    val circleBadge: @Composable (Modifier) -> Unit = { circleMod ->
        Box(
            contentAlignment = Alignment.Center,
            modifier = circleMod
                .size(badgeSize)
                .shadow(elevation = 3.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(InfoBlueTop, InfoBlueBottom)))
                .border(width = 1.3.dp, color = InfoBlueBorder, shape = CircleShape),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width * 0.5f
                val dotRadius = size.minDimension * 0.088f
                val stemWidth = size.minDimension * 0.145f
                // Top dot of 'i'
                drawCircle(
                    color = Color.White,
                    radius = dotRadius,
                    center = Offset(cx, size.height * 0.285f),
                )
                // Vertical stem of 'i'
                drawLine(
                    color = Color.White,
                    start = Offset(cx, size.height * 0.455f),
                    end = Offset(cx, size.height * 0.74f),
                    strokeWidth = stemWidth,
                    cap = StrokeCap.Round,
                )
            }
        }
    }

    if (compactCornerHitBox) {
        Box(
            contentAlignment = Alignment.TopEnd,
            modifier = modifier
                .size(48.dp)
                .minimumInteractiveComponentSize()
                .bouncyPressScale(interaction, pressedScale = 0.88f)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    role = Role.Button,
                    onClickLabel = accessibilityLabel,
                    onClick = { showDialog = true },
                )
                .semantics { contentDescription = accessibilityLabel }
                .padding(top = 6.dp, end = 6.dp)
                .testTag(testTagName),
        ) {
            circleBadge(Modifier)
        }
    } else {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .minimumInteractiveComponentSize()
                .bouncyPressScale(interaction, pressedScale = 0.88f)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    role = Role.Button,
                    onClickLabel = accessibilityLabel,
                    onClick = { showDialog = true },
                )
                .semantics { contentDescription = accessibilityLabel }
                .padding(4.dp)
                .testTag(testTagName),
        ) {
            circleBadge(Modifier)
        }
    }

    if (showDialog) {
        SectionInfoModalDialog(
            title = infoTitle,
            body = infoBody,
            highlights = extraHighlights,
            language = lang,
            onDismiss = { showDialog = false },
        )
    }
}

@Composable
private fun SectionInfoModalDialog(
    title: String,
    body: String,
    highlights: List<String>,
    language: AppLanguage,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 500.dp)
                .testTag("section_info_dialog"),
        ) {
            Game3DSurfaceCard(
                cornerRadius = 24.dp,
                borderColor = InfoBlueTop.copy(alpha = 0.85f),
                contentPadding = 16.dp,
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .shadow(4.dp, CircleShape)
                                .clip(CircleShape)
                                .background(Brush.verticalGradient(listOf(InfoBlueTop, InfoBlueBottom)))
                                .border(1.5.dp, InfoBlueBorder, CircleShape),
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val cx = size.width * 0.5f
                                drawCircle(
                                    color = Color.White,
                                    radius = size.minDimension * 0.088f,
                                    center = Offset(cx, size.height * 0.285f),
                                )
                                drawLine(
                                    color = Color.White,
                                    start = Offset(cx, size.height * 0.455f),
                                    end = Offset(cx, size.height * 0.74f),
                                    strokeWidth = size.minDimension * 0.145f,
                                    cap = StrokeCap.Round,
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(language, "راهنما و توضیحات این بخش", "Section Guide & Info"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = cardSurfaceAccent(InfoBlueTop),
                            )
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Surface(
                            onClick = onDismiss,
                            shape = CircleShape,
                            color = cardInnerSurfaceColor(),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .size(36.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("section_info_close_x"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = tr(language, "بستن", "Close"),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = cardInnerSurfaceColor(InfoBlueTop, 0.15f),
                        border = BorderStroke(1.dp, cardSurfaceAccent(InfoBlueTop).copy(alpha = 0.38f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(14.dp),
                        )
                    }

                    if (highlights.isNotEmpty()) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            highlights.forEach { tip ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = cardInnerSurfaceColor(),
                                    border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = cardSurfaceAccent(EmeraldPlay),
                                            modifier = Modifier
                                                .padding(top = 2.dp)
                                                .size(16.dp),
                                        )
                                        Text(
                                            text = tip,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Game3DButton(
                        text = tr(language, "متوجه شدم", "Got it"),
                        onClick = onDismiss,
                        topColor = InfoBlueTop,
                        bottomColor = InfoBlueBottom,
                        lipColor = Color(0xFF075985),
                        testTagName = "section_info_confirm_button",
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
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
    val isOrangeBoost = energyState.isOrangeBoosted
    val coffeeBrown = Color(0xFF6F4E37)
    val energyOrange = Color(0xFFF57C00)
    val accentColor = when {
        isOrangeBoost -> energyOrange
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
        val visibleAccent = cardSurfaceAccent(accentColor)
        val visibleExhaustedRed = cardSurfaceAccent(ScoreZeroRed)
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
                    color = visibleAccent.copy(alpha = 0.22f),
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.LocalCafe,
                            contentDescription = tr("انرژی روزانه قهوه", "Daily Coffee Energy"),
                            tint = visibleAccent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column {
                    Text(
                        text = tr("انرژی بازی (فنجان قهوه)", "Game Coffee Energy"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (exhausted) {
                            tr(
                                "انرژی تمام شده — قهوه، نوشابه انرژی‌زا یا خروج",
                                "Out of energy — Coffee (+1), Energy Drink (15), or Exit",
                            )
                        } else {
                            tr(
                                "${formatNum(current)} از ${formatNum(max)} انرژی فعال است",
                                "${formatNum(current)} of ${formatNum(max)} energy active",
                            )
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (exhausted) visibleExhaustedRed else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Surface(
                onClick = onOpenTiredDialog,
                shape = RoundedCornerShape(999.dp),
                color = cardInnerSurfaceColor(visibleAccent),
                border = BorderStroke(1.dp, visibleAccent.copy(alpha = 0.65f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("coffee_energy_badge_button"),
            ) {
                Text(
                    text = "${formatNum(current)} / ${formatNum(max)}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = visibleAccent,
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
                    isOrangeBoost -> energyOrange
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
    energyState: EnergyState = EnergyState(currentEnergy = 0),
    playerCoins: Int = 0,
    playerName: String = "",
    playerGender: PlayerGender = PlayerGender.UNSPECIFIED,
    onDrinkCoffee: () -> Unit = {},
    onDrinkEnergyRefill: () -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = currentAppLanguage()
    val themePersona = currentPersonaProfile()
    val persona = remember(themePersona, playerName, playerGender) {
        if (themePersona.hasDemographics) {
            themePersona
        } else {
            PersonaProfile(
                playerName = playerName,
                gender = playerGender,
                ageYears = themePersona.ageYears,
            )
        }
    }
    val maxEnergy = energyState.maxEnergy.coerceAtLeast(1)
    val safeEnergy = energyState.clampedEnergy
    val isFull = safeEnergy >= maxEnergy
    val isExhausted = safeEnergy <= 0
    val isOrangeBoost = energyState.isOrangeBoosted
    val coffeeCost = EconomyAndEnergyEngine.COFFEE_COST_COINS
    val energyDrinkCost = EconomyAndEnergyEngine.ENERGY_DRINK_COST_COINS

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(energyState.nextRecoveryAtMs, safeEnergy, maxEnergy) {
        if (safeEnergy < maxEnergy && energyState.nextRecoveryAtMs > 0L) {
            while (true) {
                nowMs = System.currentTimeMillis()
                delay(1_000L)
            }
        }
    }
    val remainingMs = if (safeEnergy < maxEnergy) energyState.remainingRecoveryMs(nowMs) else 0L
    val remainingSeconds = ((remainingMs + 999L) / 1000L).toInt().coerceAtLeast(0)
    val nextIntervalMinutes = EconomyAndEnergyEngine.recoveryDurationMinutesForEnergy(safeEnergy)

    val coffeeBrown = Color(0xFF6F4E37)
    val visibleCoffee = cardSurfaceAccent(coffeeBrown)
    val energyOrange = Color(0xFFF57C00)
    val visibleRed = cardSurfaceAccent(ScoreZeroRed)
    val visibleGold = cardSurfaceAccent(RoyalGoldLip)

    val iconTint = when {
        isOrangeBoost -> energyOrange
        isFull -> cardSurfaceAccent(EmeraldPlay)
        isExhausted -> visibleRed
        else -> visibleCoffee
    }
    val iconVector = when {
        isFull && !isOrangeBoost -> Icons.Rounded.CheckCircle
        isOrangeBoost -> Icons.Rounded.Bolt
        else -> Icons.Rounded.LocalCafe
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Surface(
                shape = CircleShape,
                color = iconTint.copy(alpha = 0.16f),
                modifier = Modifier.size(62.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = tr("وضعیت انرژی", "Energy Status"),
                        tint = iconTint,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }
        },
        title = {
            val titleText = when {
                isFull -> PersianHumorAndPersonaEngine.energyFullTitle(persona, lang)
                isExhausted -> PersianHumorAndPersonaEngine.energyExhaustedTitle(persona, lang)
                else -> PersianHumorAndPersonaEngine.energyLowTitle(persona, lang, safeEnergy, maxEnergy)
            }
            Text(
                text = titleText,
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
                if (!isFull) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = RoyalGoldTop.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.45f)),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = null,
                                tint = visibleGold,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = tr(
                                    "سکه شما: ${formatNum(playerCoins)} سکه",
                                    "Your Coins: ${formatNum(playerCoins)}",
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
                when {
                    // Condition 1: Full (10/10) or Orange Boosted (11..15/10)
                    isFull -> {
                        Text(
                            text = PersianHumorAndPersonaEngine.energyFullBody(
                                persona = persona,
                                language = lang,
                                current = safeEnergy,
                                max = maxEnergy,
                                isOrangeBoost = isOrangeBoost,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isOrangeBoost) energyOrange else EmeraldPlay,
                                contentColor = Color.White,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("energy_dialog_exit_button"),
                        ) {
                            Text(
                                text = trTone("باشه", "حله بریم!", "OK"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }

                    // Condition 2: Less than 10 (1..9) -> 2 buttons: قهوه خوردم (+1, ۱۰ سکه) & خروج
                    !isExhausted -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = visibleCoffee.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, visibleCoffee.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(12.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = null,
                                        tint = visibleCoffee,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = if (remainingSeconds > 0) {
                                            trTone(
                                                "بازیابی +۱ انرژی بعدی تا ${formatClockText(remainingSeconds, lang)}",
                                                "قلپِ بعدی تا ${formatClockText(remainingSeconds, lang)} دیگه حاضره ⏳",
                                                "Next +1 energy in ${formatClockText(remainingSeconds, lang)}",
                                            )
                                        } else {
                                            trTone(
                                                "تایمر بازیابی افزایشی: ${formatNum(nextIntervalMinutes)} دقیقه",
                                                "تایمر پر شدن: ${formatNum(nextIntervalMinutes)} دقیقه",
                                                "Progressive recovery: ${nextIntervalMinutes} min",
                                            )
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = visibleCoffee,
                                    )
                                }
                                Text(
                                    text = trTone(
                                        "زمان بازیابی افزایشی از ۱، ۳، ۵ تا ۱۹ دقیقه است. خرید قهوه با ${formatNum(coffeeCost)} سکه فوراً +۱ انرژی اضافه می‌کند.",
                                        "تایمر یواش‌یواش از ۱، ۳، ۵ تا ۱۹ دقیقه پر میشه؛ با ${formatNum(coffeeCost)} سکه یه قهوه بزن همون لحظه +۱ بیاد روش! ☕",
                                        "Recovery scales 1, 3, 5... min up to 10 energy. Coffee costs ${formatNum(coffeeCost)} coins for +1 energy.",
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Button(
                                onClick = onDrinkCoffee,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = coffeeBrown,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("energy_coffee_plus_one_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalCafe,
                                    contentDescription = null,
                                    modifier = Modifier.size(19.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = trTone(
                                        "قهوه خوردم (+۱ انرژی • ${formatNum(coffeeCost)} سکه)",
                                        "قهوه بزن (+۱ انرژی • ${formatNum(coffeeCost)} سکه) ☕",
                                        "Buy Coffee (+1 • ${formatNum(coffeeCost)} Coins)",
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }

                            OutlinedButton(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("energy_dialog_exit_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ExitToApp,
                                    contentDescription = null,
                                    modifier = Modifier.size(19.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = trTone("خروج", "فعلاً بی‌خیال", "Exit"),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    // Condition 3: Exhausted (0/10) -> 3 buttons: انرژی زا خوردم (۱۵، ۱۰۰ سکه), قهوه خوردم (+۱، ۱۰ سکه), خروج
                    else -> {
                        Text(
                            text = PersianHumorAndPersonaEngine.energyExhaustedBody(persona, lang),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        if (remainingSeconds > 0) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = visibleRed.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, visibleRed.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = null,
                                        tint = visibleRed,
                                        modifier = Modifier.size(17.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = trTone(
                                            "بازیابی +۱ انرژی بعدی تا ${formatClockText(remainingSeconds, lang)}",
                                            "رسیدن +۱ انرژی بعدی: ${formatClockText(remainingSeconds, lang)} دیگه ⏳",
                                            "Next +1 energy in ${formatClockText(remainingSeconds, lang)}",
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = visibleRed,
                                    )
                                }
                            }
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Button(
                                onClick = onDrinkEnergyRefill,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = energyOrange,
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
                                    text = trTone(
                                        "انرژی زا خوردم (۱۵ • ${formatNum(energyDrinkCost)} سکه)",
                                        "بمب انرژی‌زا! (۱۵ • ${formatNum(energyDrinkCost)} سکه) ⚡",
                                        "Energy Drink (15 • ${formatNum(energyDrinkCost)} Coins)",
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }

                            Button(
                                onClick = onDrinkCoffee,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = coffeeBrown,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("energy_coffee_plus_one_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalCafe,
                                    contentDescription = null,
                                    modifier = Modifier.size(19.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = trTone(
                                        "قهوه خوردم (+۱ انرژی • ${formatNum(coffeeCost)} سکه)",
                                        "اسپرسو بزن (+۱ • ${formatNum(coffeeCost)} سکه) ☕",
                                        "Buy Coffee (+1 • ${formatNum(coffeeCost)} Coins)",
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }

                            OutlinedButton(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.2.dp, visibleRed.copy(alpha = 0.65f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = visibleRed),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("energy_dialog_exit_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ExitToApp,
                                    contentDescription = null,
                                    modifier = Modifier.size(19.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = trTone("خروج", "فعلاً خوابم میاد", "Exit"),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
    )
}

@Composable
fun HeartsShopDialog(
    currentHearts: Int,
    playerCoins: Int,
    onBuyPack: (packAmount: Int, costCoins: Int) -> Unit,
    onOpenCoinShop: () -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = currentAppLanguage()
    val heartCrimson = Color(0xFFE53935)
    val smallAmount = EconomyAndEnergyEngine.HEART_PACK_AMOUNT
    val smallCost = EconomyAndEnergyEngine.HEART_PACK_COST_COINS
    val megaAmount = EconomyAndEnergyEngine.HEART_MEGA_PACK_AMOUNT
    val megaCost = EconomyAndEnergyEngine.HEART_MEGA_PACK_COST_COINS

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Surface(
                shape = CircleShape,
                color = heartCrimson.copy(alpha = 0.16f),
                modifier = Modifier.size(62.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = tr(lang, "فروشگاه قلب", "Hearts Store"),
                        tint = heartCrimson,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }
        },
        title = {
            Text(
                text = trTone(
                    lang,
                    "افزایش قلب‌های بازی ❤️",
                    "قلب اضافه کن و با خیال راحت بجنگ! ❤️✨",
                    "Refill & Stock Up Hearts ❤️",
                ),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("hearts_shop_dialog_title"),
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = heartCrimson.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, heartCrimson.copy(alpha = 0.45f)),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = heartCrimson,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = tr(lang, "قلب: ${formatNum(currentHearts)}", "Hearts: ${formatNum(currentHearts)}"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = RoyalGoldTop.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.45f)),
                    ) {
                        val visibleGold = cardSurfaceAccent(RoyalGoldLip)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = null,
                                tint = visibleGold,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = tr(lang, "سکه: ${formatNum(playerCoins)}", "Coins: ${formatNum(playerCoins)}"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }

                Text(
                    text = trTone(
                        lang,
                        "برای تمدید جان در رقابت‌ها و شروع مسابقات بیشتر می‌توانید با سکه‌های خود قلب تهیه کنید.",
                        "با سکه‌هایی که جمع کردی قلب بخر یا از پکیج سکه روزانه سکه رایگان بگیر!",
                        "Exchange your coins for extra Hearts so you never slow down in tough matches.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Button(
                    onClick = { onBuyPack(smallAmount, smallCost) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = heartCrimson,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("heart_pack_small_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = trTone(
                            lang,
                            "+${formatNum(smallAmount)} قلب • ${formatNum(smallCost)} سکه",
                            "پک سریع: +${formatNum(smallAmount)} قلب (${formatNum(smallCost)} سکه)",
                            "+${formatNum(smallAmount)} Hearts • ${formatNum(smallCost)} Coins",
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }

                Button(
                    onClick = { onBuyPack(megaAmount, megaCost) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalNavy,
                        contentColor = RoyalGoldTop,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("heart_pack_mega_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = trTone(
                            lang,
                            "بسته ویژه: +${formatNum(megaAmount)} قلب • ${formatNum(megaCost)} سکه",
                            "بسته طلایی: +${formatNum(megaAmount)} قلب (${formatNum(megaCost)} سکه) 🔥",
                            "Mega Pack: +${formatNum(megaAmount)} Hearts • ${formatNum(megaCost)} Coins",
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }

                if (playerCoins < smallCost) {
                    val visibleShopGold = cardSurfaceAccent(RoyalGoldLip)
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenCoinShop()
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, RoyalGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("heart_shop_get_coins_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = null,
                            tint = visibleShopGold,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tr(lang, "دریافت سکه رایگان روزانه", "Get Free Daily Coins"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        },
        confirmButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("heart_shop_exit_button"),
            ) {
                Text(
                    text = trTone(lang, "بستن", "باشه", "Close"),
                    fontWeight = FontWeight.Bold,
                )
            }
        },
    )
}

@Composable
fun GooglePlayLogoBadge(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    val lang = currentAppLanguage()
    val cornerRadius = (size.value * 0.32f).dp
    val pad = (size.value * 0.11f).dp
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .shadow(4.dp, RoundedCornerShape(cornerRadius))
            .clip(RoundedCornerShape(cornerRadius))
            .background(Color.White)
            .border(1.4.dp, RoyalGold.copy(alpha = 0.45f), RoundedCornerShape(cornerRadius))
            .padding(pad),
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_logo_google_play),
            contentDescription = tr(lang, "لوگوی گوگل پلی", "Google Play Logo"),
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
fun GitHubLogoBadge(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    val pad = (size.value * 0.145f).dp
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF2B3137), Color(0xFF161B22)),
                ),
            )
            .border(1.4.dp, Color.White.copy(alpha = 0.28f), CircleShape),
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(pad)) {
            val w = this.size.width
            val h = this.size.height

            val octocat = Path().apply {
                moveTo(w * 0.36f, h * 0.96f)
                lineTo(w * 0.36f, h * 0.80f)
                cubicTo(w * 0.20f, h * 0.84f, w * 0.15f, h * 0.72f, w * 0.08f, h * 0.69f)
                cubicTo(w * 0.14f, h * 0.66f, w * 0.20f, h * 0.71f, w * 0.23f, h * 0.74f)
                cubicTo(w * 0.27f, h * 0.77f, w * 0.31f, h * 0.76f, w * 0.36f, h * 0.74f)
                cubicTo(w * 0.36f, h * 0.70f, w * 0.38f, h * 0.68f, w * 0.39f, h * 0.66f)
                cubicTo(w * 0.21f, h * 0.64f, w * 0.14f, h * 0.49f, w * 0.20f, h * 0.32f)
                cubicTo(w * 0.18f, h * 0.26f, w * 0.19f, h * 0.18f, w * 0.22f, h * 0.13f)
                cubicTo(w * 0.28f, h * 0.14f, w * 0.35f, h * 0.19f, w * 0.38f, h * 0.22f)
                cubicTo(w * 0.46f, h * 0.20f, w * 0.54f, h * 0.20f, w * 0.62f, h * 0.22f)
                cubicTo(w * 0.65f, h * 0.19f, w * 0.72f, h * 0.14f, w * 0.78f, h * 0.13f)
                cubicTo(w * 0.81f, h * 0.18f, w * 0.82f, h * 0.26f, w * 0.80f, h * 0.32f)
                cubicTo(w * 0.86f, h * 0.49f, w * 0.79f, h * 0.64f, w * 0.61f, h * 0.66f)
                cubicTo(w * 0.64f, h * 0.69f, w * 0.64f, h * 0.73f, w * 0.64f, h * 0.80f)
                lineTo(w * 0.64f, h * 0.96f)
                close()
            }
            drawPath(path = octocat, color = Color.White)
        }
    }
}

