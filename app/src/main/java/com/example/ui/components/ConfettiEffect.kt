package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.localization.tr
import com.example.ui.theme.EmeraldPlayTop
import com.example.ui.theme.LapisBlue
import com.example.ui.theme.PersianTeal
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldTop
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.TerracottaRose
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private enum class ConfettiShape {
    RIBBON,
    CIRCLE,
    DIAMOND,
}

private data class ConfettiParticle(
    val startXFraction: Float,
    val startYFraction: Float,
    val velocityXFraction: Float,
    val velocityYFraction: Float,
    val gravityFraction: Float,
    val swayAmplitudeDp: Float,
    val swayFrequency: Float,
    val initialRotationDeg: Float,
    val rotationSpeedDeg: Float,
    val widthDp: Float,
    val heightDp: Float,
    val color: Color,
    val shape: ConfettiShape,
)

private val CONFETTI_PALETTE = listOf(
    RoyalGold,
    RoyalGoldTop,
    EmeraldPlayTop,
    TerracottaRose,
    PersianTeal,
    LapisBlue,
    SaffronGold,
    Color.White,
)

private fun buildConfettiParticles(seed: Int, count: Int = 92): List<ConfettiParticle> {
    val rng = Random(seed * 7919 + 42)
    return List(count) { idx ->
        val originKind = idx % 3
        val startX = when (originKind) {
            0 -> 0.5f + (rng.nextFloat() - 0.5f) * 0.22f
            1 -> 0.14f + rng.nextFloat() * 0.14f
            else -> 0.72f + rng.nextFloat() * 0.14f
        }
        val startY = when (originKind) {
            0 -> 0.10f + rng.nextFloat() * 0.08f
            else -> 0.24f + rng.nextFloat() * 0.10f
        }
        val angleRad = when (originKind) {
            0 -> (-PI / 2.0) + (rng.nextFloat() - 0.5f) * (PI * 0.75)
            1 -> (-PI / 3.0) + (rng.nextFloat() - 0.35f) * (PI * 0.45)
            else -> (-2.0 * PI / 3.0) + (rng.nextFloat() - 0.65f) * (PI * 0.45)
        }
        val speed = 0.42f + rng.nextFloat() * 0.55f
        ConfettiParticle(
            startXFraction = startX,
            startYFraction = startY,
            velocityXFraction = (cos(angleRad) * speed * 0.85).toFloat(),
            velocityYFraction = (sin(angleRad) * speed).toFloat(),
            gravityFraction = 0.95f + rng.nextFloat() * 0.55f,
            swayAmplitudeDp = 6f + rng.nextFloat() * 14f,
            swayFrequency = 4f + rng.nextFloat() * 6f,
            initialRotationDeg = rng.nextFloat() * 360f,
            rotationSpeedDeg = (rng.nextFloat() - 0.5f) * 720f,
            widthDp = 6f + rng.nextFloat() * 6f,
            heightDp = 4f + rng.nextFloat() * 6f,
            color = CONFETTI_PALETTE[idx % CONFETTI_PALETTE.size],
            shape = ConfettiShape.entries[idx % ConfettiShape.entries.size],
        )
    }
}

/**
 * Finite celebratory confetti particle burst rendered cleanly over any layout without blocking touches.
 * Only runs when [triggerKey] > 0 and stops cleanly after 2.8 seconds.
 */
@Composable
fun ConfettiCelebrationOverlay(
    triggerKey: Int,
    modifier: Modifier = Modifier,
) {
    if (triggerKey <= 0) return

    val particles = remember(triggerKey) { buildConfettiParticles(seed = triggerKey) }
    val progress = remember(triggerKey) { Animatable(0f) }

    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2800, easing = LinearEasing),
        )
    }

    val t = progress.value
    if (t <= 0f || t >= 1f) return

    val globalAlpha = when {
        t < 0.08f -> (t / 0.08f).coerceIn(0f, 1f)
        t > 0.75f -> ((1f - t) / 0.25f).coerceIn(0f, 1f)
        else -> 1f
    }

    Canvas(modifier = modifier) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        particles.forEach { p ->
            val swayPx = sin(t * p.swayFrequency * PI.toFloat()) * p.swayAmplitudeDp.dp.toPx()
            val x = size.width * (p.startXFraction + p.velocityXFraction * t) + swayPx
            val y = size.height * (p.startYFraction + p.velocityYFraction * t + 0.5f * p.gravityFraction * t * t)
            if (y < -40f || y > size.height + 40f || x < -40f || x > size.width + 40f) {
                return@forEach
            }

            val rotation = p.initialRotationDeg + p.rotationSpeedDeg * t
            val w = p.widthDp.dp.toPx()
            val h = p.heightDp.dp.toPx()
            val flipScale = (0.35f + 0.65f * kotlin.math.abs(cos(rotation * PI.toFloat() / 180f)))
            val drawColor = p.color.copy(alpha = globalAlpha * 0.92f)

            withTransform({
                translate(left = x, top = y)
                rotate(degrees = rotation, pivot = Offset.Zero)
                scale(scaleX = 1f, scaleY = flipScale, pivot = Offset.Zero)
            }) {
                when (p.shape) {
                    ConfettiShape.RIBBON -> {
                        drawRect(
                            color = drawColor,
                            topLeft = Offset(-w / 2f, -h / 2f),
                            size = Size(w, h),
                        )
                    }
                    ConfettiShape.CIRCLE -> {
                        drawCircle(
                            color = drawColor,
                            radius = (w * 0.45f),
                            center = Offset.Zero,
                        )
                    }
                    ConfettiShape.DIAMOND -> {
                        val path = Path().apply {
                            moveTo(0f, -h * 0.65f)
                            lineTo(w * 0.55f, 0f)
                            lineTo(0f, h * 0.65f)
                            lineTo(-w * 0.55f, 0f)
                            close()
                        }
                        drawPath(path = path, color = drawColor)
                    }
                }
            }
        }
    }
}

@Composable
fun All20CompletedCelebrationBanner(
    visible: Boolean,
    bannerText: String? = null,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)) + scaleIn(
            initialScale = 0.85f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        ),
        exit = fadeOut(tween(260)) + scaleOut(targetScale = 0.9f),
        modifier = modifier,
    ) {
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = RoyalNavy,
            border = BorderStroke(1.8.dp, RoyalGold),
            shadowElevation = 8.dp,
            modifier = Modifier.testTag("confetti_celebration_banner"),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = RoyalGoldTop,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = bannerText ?: tr(
                        "فوق‌العاده! هر ۲۰ بخش را کامل کردید!",
                        "Amazing! All 20 Categories Completed!",
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                )
            }
        }
    }
}
