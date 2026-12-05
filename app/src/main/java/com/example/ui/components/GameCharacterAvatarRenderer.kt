package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.GameCharacterHero
import com.example.model.HeroPortraitStyle
import com.example.ui.localization.currentAppLanguage

/**
 * Renders a 3D studio portrait for any [GameCharacterHero]:
 * - Uses the existing studio drawable when [GameCharacterHero.usesLegacyDrawable] is true.
 * - Uses a richly sculpted, layered 3D vector portrait matching [HeroPortraitStyle] & character colors for all expanded characters.
 */
@Composable
fun GameCharacterPortrait3D(
    hero: GameCharacterHero,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val lang = currentAppLanguage()
    val contentDesc = if (lang == AppLanguage.ENGLISH) hero.nameEn else hero.nameFa
    val legacyRes = remember(hero.id) {
        if (hero.usesLegacyDrawable) avatarDrawableRes(hero.linkedAvatar) else null
    }

    if (legacyRes != null) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .size(size)
                .clip(CircleShape),
        ) {
            Image(
                painter = painterResource(id = legacyRes),
                contentDescription = contentDesc,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.14f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.18f),
                            )
                        )
                    ),
            )
        }
        return
    }

    val primary = Color(hero.primaryHex)
    val accent = Color(hero.secondaryHex)
    val deepBg = lerp(primary, Color(0xFF070B14), 0.72f)
    val midBg = lerp(primary, Color(0xFF131C2E), 0.45f)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f

            // 1. Studio 3-point lighting backdrop
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(midBg, deepBg, Color(0xFF060912)),
                    center = Offset(cx * 0.78f, cy * 0.52f),
                    radius = w * 0.85f,
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.36f), primary.copy(alpha = 0.12f), Color.Transparent),
                    center = Offset(cx, cy * 0.38f),
                    radius = w * 0.54f,
                ),
                radius = w * 0.54f,
                center = Offset(cx, cy * 0.38f),
            )
            // Rim glow behind shoulders/head
            drawCircle(
                color = accent.copy(alpha = 0.22f),
                radius = w * 0.30f,
                center = Offset(cx, h * 0.45f),
                style = Stroke(width = (w * 0.045f).coerceAtLeast(2f)),
            )

            // 2. Sculpted Shoulders, Jacket/Armor & Collar
            val shoulderPath = Path().apply {
                moveTo(w * 0.08f, h * 1.04f)
                cubicTo(w * 0.12f, h * 0.72f, w * 0.28f, h * 0.65f, cx, h * 0.65f)
                cubicTo(w * 0.72f, h * 0.65f, w * 0.88f, h * 0.72f, w * 0.92f, h * 1.04f)
                close()
            }
            drawPath(
                path = shoulderPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        lerp(primary, Color.White, 0.14f),
                        lerp(primary, Color(0xFF0B1120), 0.55f),
                        Color(0xFF080C16),
                    ),
                    startY = h * 0.64f,
                    endY = h,
                ),
            )
            // Shoulder armor / lapel highlight ridges
            drawLine(
                color = accent.copy(alpha = 0.72f),
                start = Offset(w * 0.21f, h * 0.76f),
                end = Offset(w * 0.38f, h * 0.96f),
                strokeWidth = (w * 0.025f).coerceAtLeast(1.3f),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = accent.copy(alpha = 0.72f),
                start = Offset(w * 0.79f, h * 0.76f),
                end = Offset(w * 0.62f, h * 0.96f),
                strokeWidth = (w * 0.025f).coerceAtLeast(1.3f),
                cap = StrokeCap.Round,
            )

            // 3. Neck & Collar Shadow
            val skinLight = Color(0xFFF3C6A5)
            val skinMid = Color(0xFFD89E78)
            val skinShadow = Color(0xFF9C6644)
            val isFullyMasked = hero.portraitStyle == HeroPortraitStyle.SPARTAN_VISOR ||
                hero.portraitStyle == HeroPortraitStyle.ARMORED_KNIGHT

            if (!isFullyMasked) {
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(skinShadow, skinMid)),
                    topLeft = Offset(cx - w * 0.085f, h * 0.55f),
                    size = Size(w * 0.17f, h * 0.16f),
                    cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
                )
            }

            // V-collar rim
            drawArc(
                color = accent.copy(alpha = 0.9f),
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(w * 0.30f, h * 0.58f),
                size = Size(w * 0.40f, h * 0.16f),
                style = Stroke(width = (w * 0.030f).coerceAtLeast(1.4f), cap = StrokeCap.Round),
            )

            // 4. Sculpted Head & Jawline
            val headR = w * 0.215f
            val headCenter = Offset(cx, h * 0.44f)

            if (!isFullyMasked && hero.portraitStyle != HeroPortraitStyle.TACTICAL_MASK) {
                // Ears
                drawOval(
                    color = skinShadow,
                    topLeft = Offset(cx - headR * 1.06f, headCenter.y - headR * 0.12f),
                    size = Size(headR * 0.24f, headR * 0.42f),
                )
                drawOval(
                    color = skinShadow,
                    topLeft = Offset(cx + headR * 0.82f, headCenter.y - headR * 0.12f),
                    size = Size(headR * 0.24f, headR * 0.42f),
                )
            }

            // Sculpted jawline face path
            val facePath = Path().apply {
                moveTo(cx - headR * 0.88f, headCenter.y - headR * 0.18f)
                cubicTo(
                    cx - headR * 0.88f, headCenter.y - headR * 1.04f,
                    cx + headR * 0.88f, headCenter.y - headR * 1.04f,
                    cx + headR * 0.88f, headCenter.y - headR * 0.18f,
                )
                lineTo(cx + headR * 0.82f, headCenter.y + headR * 0.38f)
                quadraticTo(cx + headR * 0.56f, headCenter.y + headR * 0.88f, cx, headCenter.y + headR * 1.00f)
                quadraticTo(cx - headR * 0.56f, headCenter.y + headR * 0.88f, cx - headR * 0.82f, headCenter.y + headR * 0.38f)
                close()
            }

            if (isFullyMasked) {
                drawPath(
                    path = facePath,
                    brush = Brush.verticalGradient(
                        colors = listOf(lerp(primary, Color.White, 0.25f), lerp(primary, Color.Black, 0.45f)),
                        startY = headCenter.y - headR,
                        endY = headCenter.y + headR,
                    ),
                )
            } else if (hero.portraitStyle == HeroPortraitStyle.TACTICAL_MASK) {
                drawPath(
                    path = facePath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF334155), Color(0xFF1E293B), Color(0xFF0F172A)),
                        startY = headCenter.y - headR,
                        endY = headCenter.y + headR,
                    ),
                )
            } else {
                drawPath(
                    path = facePath,
                    brush = Brush.radialGradient(
                        colors = listOf(skinLight, skinMid, skinShadow),
                        center = Offset(cx - headR * 0.18f, headCenter.y - headR * 0.25f),
                        radius = headR * 1.35f,
                    ),
                )
            }

            // 5. Portrait style headgear, hair, beard & expressive eyes
            drawHeroSignatureStyle(
                style = hero.portraitStyle,
                w = w,
                cx = cx,
                headCenter = headCenter,
                headR = headR,
                primary = primary,
                accent = accent,
            )

            // 6. Top specular glass dome reflection
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                    startY = 0f,
                    endY = h * 0.34f,
                ),
                topLeft = Offset(w * 0.18f, h * 0.04f),
                size = Size(w * 0.64f, h * 0.28f),
            )
        }

        // Small unobtrusive bottom emblem chip when rendered large
        if (size.value >= 48f) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = (size.value * 0.045f).dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.62f))
                    .padding(horizontal = (size.value * 0.09f).dp, vertical = 1.dp),
            ) {
                Text(
                    text = hero.emblemLetters,
                    color = accent,
                    fontWeight = FontWeight.Black,
                    fontSize = (size.value * 0.145f).coerceIn(7f, 11f).sp,
                    maxLines = 1,
                )
            }
        }
    }
}

private fun DrawScope.drawHeroSignatureStyle(
    style: HeroPortraitStyle,
    w: Float,
    cx: Float,
    headCenter: Offset,
    headR: Float,
    primary: Color,
    accent: Color,
) {
    val strokeW = (w * 0.025f).coerceAtLeast(1.3f)
    when (style) {
        HeroPortraitStyle.TACTICAL_MASK -> {
            // Sculpted Ghost skull lower mask
            val maskPath = Path().apply {
                moveTo(cx - headR * 0.84f, headCenter.y - headR * 0.06f)
                lineTo(cx + headR * 0.84f, headCenter.y - headR * 0.06f)
                lineTo(cx + headR * 0.72f, headCenter.y + headR * 0.48f)
                lineTo(cx + headR * 0.46f, headCenter.y + headR * 0.86f)
                lineTo(cx, headCenter.y + headR * 1.01f)
                lineTo(cx - headR * 0.46f, headCenter.y + headR * 0.86f)
                lineTo(cx - headR * 0.72f, headCenter.y + headR * 0.48f)
                close()
            }
            drawPath(
                maskPath,
                brush = Brush.verticalGradient(listOf(Color(0xFFF8FAFC), Color(0xFFCBD5E1), Color(0xFF94A3B8))),
            )
            // Nose hollow & teeth slits on skull mask
            val noseHollow = Path().apply {
                moveTo(cx, headCenter.y + headR * 0.06f)
                lineTo(cx + headR * 0.14f, headCenter.y + headR * 0.34f)
                lineTo(cx - headR * 0.14f, headCenter.y + headR * 0.34f)
                close()
            }
            drawPath(noseHollow, Color(0xFF1E293B))
            for (i in -2..2) {
                val tx = cx + i * headR * 0.16f
                drawLine(
                    color = Color(0xFF334155),
                    start = Offset(tx, headCenter.y + headR * 0.50f),
                    end = Offset(tx, headCenter.y + headR * 0.74f),
                    strokeWidth = strokeW * 0.75f,
                    cap = StrokeCap.Round,
                )
            }
            // Tactical headset + mic
            drawArc(
                color = accent,
                startAngle = 192f,
                sweepAngle = 156f,
                useCenter = false,
                topLeft = Offset(cx - headR * 1.08f, headCenter.y - headR * 1.12f),
                size = Size(headR * 2.16f, headR * 1.65f),
                style = Stroke(width = strokeW * 1.35f, cap = StrokeCap.Round),
            )
            drawRoundRect(
                color = Color(0xFF1E293B),
                topLeft = Offset(cx - headR * 1.16f, headCenter.y - headR * 0.24f),
                size = Size(headR * 0.28f, headR * 0.52f),
                cornerRadius = CornerRadius(6f, 6f),
            )
            drawRoundRect(
                color = Color(0xFF1E293B),
                topLeft = Offset(cx + headR * 0.88f, headCenter.y - headR * 0.24f),
                size = Size(headR * 0.28f, headR * 0.52f),
                cornerRadius = CornerRadius(6f, 6f),
            )
            // Sharp determined eyes under brows
            drawRealisticEyes(
                cx = cx,
                eyeY = headCenter.y - headR * 0.24f,
                headR = headR,
                irisColor = accent,
                browColor = Color(0xFF0F172A),
                determined = true,
            )
        }

        HeroPortraitStyle.CAPTAIN_HAT -> {
            // Rugged beard + sculpted mustache + officer boonie cap
            drawSculptedBeard(cx, headCenter, headR, Color(0xFF472D1F))
            drawNoseAndMouth(cx, headCenter, headR, showMouth = false)
            // Officer cap crown & curved brim
            val capCrown = Path().apply {
                moveTo(cx - headR * 0.94f, headCenter.y - headR * 0.44f)
                cubicTo(cx - headR * 0.92f, headCenter.y - headR * 1.25f, cx + headR * 0.92f, headCenter.y - headR * 1.25f, cx + headR * 0.94f, headCenter.y - headR * 0.44f)
                close()
            }
            drawPath(
                capCrown,
                brush = Brush.verticalGradient(listOf(lerp(accent, Color.White, 0.18f), lerp(accent, Color.Black, 0.35f))),
            )
            val brim = Path().apply {
                moveTo(cx - headR * 1.32f, headCenter.y - headR * 0.38f)
                quadraticTo(cx, headCenter.y - headR * 0.68f, cx + headR * 1.32f, headCenter.y - headR * 0.38f)
                quadraticTo(cx, headCenter.y - headR * 0.48f, cx - headR * 1.32f, headCenter.y - headR * 0.38f)
                close()
            }
            drawPath(brim, lerp(accent, Color.Black, 0.52f))
            drawRealisticEyes(cx, headCenter.y - headR * 0.16f, headR, Color(0xFF38BDF8), Color(0xFF3E2723), determined = true)
        }

        HeroPortraitStyle.MOHAWK_SOLDIER -> {
            // Sculpted side-fade hair + tall mohawk + facial war scar
            drawSculptedBeard(cx, headCenter, headR, Color(0xFF2B2118), stubbleOnly = true)
            val mohawk = Path().apply {
                moveTo(cx - headR * 0.24f, headCenter.y - headR * 0.55f)
                lineTo(cx - headR * 0.16f, headCenter.y - headR * 1.48f)
                quadraticTo(cx, headCenter.y - headR * 1.56f, cx + headR * 0.16f, headCenter.y - headR * 1.48f)
                lineTo(cx + headR * 0.24f, headCenter.y - headR * 0.55f)
                close()
            }
            drawPath(
                mohawk,
                brush = Brush.verticalGradient(listOf(accent, lerp(accent, Color(0xFF1F2937), 0.55f))),
            )
            // Subtle cheek scar
            drawLine(
                color = Color(0xFF9F1239).copy(alpha = 0.65f),
                start = Offset(cx + headR * 0.34f, headCenter.y - headR * 0.04f),
                end = Offset(cx + headR * 0.48f, headCenter.y + headR * 0.26f),
                strokeWidth = strokeW * 0.7f,
                cap = StrokeCap.Round,
            )
            drawNoseAndMouth(cx, headCenter, headR, showMouth = true)
            drawRealisticEyes(cx, headCenter.y - headR * 0.18f, headR, Color(0xFF34D399), Color(0xFF1C1917), determined = true)
        }

        HeroPortraitStyle.SPARTAN_VISOR -> {
            // Futuristic armored helmet dome + golden reflective T-visor + cheek plates
            val crest = Path().apply {
                moveTo(cx - headR * 0.32f, headCenter.y - headR * 0.98f)
                lineTo(cx + headR * 0.32f, headCenter.y - headR * 0.98f)
                lineTo(cx + headR * 0.20f, headCenter.y - headR * 0.42f)
                lineTo(cx - headR * 0.20f, headCenter.y - headR * 0.42f)
                close()
            }
            drawPath(crest, lerp(primary, Color.Black, 0.35f))
            // Reflective golden visor
            val visor = Path().apply {
                moveTo(cx - headR * 0.78f, headCenter.y - headR * 0.36f)
                lineTo(cx + headR * 0.78f, headCenter.y - headR * 0.36f)
                lineTo(cx + headR * 0.64f, headCenter.y + headR * 0.14f)
                lineTo(cx + headR * 0.22f, headCenter.y + headR * 0.24f)
                lineTo(cx - headR * 0.22f, headCenter.y + headR * 0.24f)
                lineTo(cx - headR * 0.64f, headCenter.y + headR * 0.14f)
                close()
            }
            drawPath(
                visor,
                brush = Brush.linearGradient(
                    colors = listOf(lerp(accent, Color(0xFF78350F), 0.3f), accent, Color(0xFFFEF08A), accent),
                    start = Offset(cx - headR * 0.7f, headCenter.y - headR * 0.3f),
                    end = Offset(cx + headR * 0.7f, headCenter.y + headR * 0.2f),
                ),
            )
            // Visor rim & chin respirator
            drawPath(visor, color = Color(0xFF0F172A), style = Stroke(width = strokeW * 0.9f))
            drawRoundRect(
                color = Color(0xFF0F172A),
                topLeft = Offset(cx - headR * 0.34f, headCenter.y + headR * 0.48f),
                size = Size(headR * 0.68f, headR * 0.34f),
                cornerRadius = CornerRadius(6f, 6f),
            )
        }

        HeroPortraitStyle.CROWNED_KING -> {
            drawSculptedHair(cx, headCenter, headR, Color(0xFF451A03))
            drawSculptedBeard(cx, headCenter, headR, Color(0xFF451A03))
            drawNoseAndMouth(cx, headCenter, headR, showMouth = false)
            // Jeweled 3-point royal crown
            val crown = Path().apply {
                moveTo(cx - headR * 0.88f, headCenter.y - headR * 0.56f)
                lineTo(cx - headR * 0.96f, headCenter.y - headR * 1.38f)
                lineTo(cx - headR * 0.40f, headCenter.y - headR * 0.94f)
                lineTo(cx, headCenter.y - headR * 1.56f)
                lineTo(cx + headR * 0.40f, headCenter.y - headR * 0.94f)
                lineTo(cx + headR * 0.96f, headCenter.y - headR * 1.38f)
                lineTo(cx + headR * 0.88f, headCenter.y - headR * 0.56f)
                close()
            }
            drawPath(
                crown,
                brush = Brush.horizontalGradient(listOf(lerp(accent, Color(0xFF78350F), 0.35f), accent, Color(0xFFFEF08A), accent)),
            )
            drawCircle(color = primary, radius = headR * 0.13f, center = Offset(cx, headCenter.y - headR * 0.90f))
            drawRealisticEyes(cx, headCenter.y - headR * 0.16f, headR, Color(0xFF60A5FA), Color(0xFF3B1A08), determined = true)
        }

        HeroPortraitStyle.HOODED_ASSASSIN -> {
            drawNoseAndMouth(cx, headCenter, headR, showMouth = true)
            // Iconic layered white/gold beaked hood casting shadow on upper brow
            val hood = Path().apply {
                moveTo(cx, headCenter.y - headR * 1.48f)
                lineTo(cx + headR * 1.24f, headCenter.y + headR * 0.48f)
                lineTo(cx + headR * 0.78f, headCenter.y + headR * 0.74f)
                cubicTo(cx + headR * 0.62f, headCenter.y - headR * 0.10f, cx + headR * 0.26f, headCenter.y - headR * 0.46f, cx, headCenter.y - headR * 0.30f)
                cubicTo(cx - headR * 0.26f, headCenter.y - headR * 0.46f, cx - headR * 0.62f, headCenter.y - headR * 0.10f, cx - headR * 0.78f, headCenter.y + headR * 0.74f)
                lineTo(cx - headR * 1.24f, headCenter.y + headR * 0.48f)
                close()
            }
            drawPath(
                hood,
                brush = Brush.verticalGradient(listOf(Color(0xFFF8FAFC), Color(0xFFE2E8F0), Color(0xFF94A3B8))),
            )
            drawPath(hood, color = accent, style = Stroke(width = strokeW * 0.9f, join = StrokeJoin.Round))
            // Soft shadow over upper face
            drawArc(
                color = Color.Black.copy(alpha = 0.28f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - headR * 0.72f, headCenter.y - headR * 0.48f),
                size = Size(headR * 1.44f, headR * 0.60f),
            )
            drawRealisticEyes(cx, headCenter.y - headR * 0.08f, headR, accent, Color(0xFF1E293B), determined = true)
        }

        HeroPortraitStyle.COWBOY_HAT -> {
            drawSculptedBeard(cx, headCenter, headR, Color(0xFF5C3A21), stubbleOnly = true)
            drawNoseAndMouth(cx, headCenter, headR, showMouth = true)
            // Classic Stetson outlaw hat + leather band
            val crown = Path().apply {
                moveTo(cx - headR * 0.76f, headCenter.y - headR * 0.50f)
                lineTo(cx - headR * 0.58f, headCenter.y - headR * 1.38f)
                quadraticTo(cx, headCenter.y - headR * 1.15f, cx + headR * 0.58f, headCenter.y - headR * 1.38f)
                lineTo(cx + headR * 0.76f, headCenter.y - headR * 0.50f)
                close()
            }
            drawPath(
                crown,
                brush = Brush.verticalGradient(listOf(Color(0xFF78350F), Color(0xFF451A03))),
            )
            drawLine(
                color = accent,
                start = Offset(cx - headR * 0.74f, headCenter.y - headR * 0.62f),
                end = Offset(cx + headR * 0.74f, headCenter.y - headR * 0.62f),
                strokeWidth = strokeW * 1.3f,
            )
            drawOval(
                color = Color(0xFF3E1F0D),
                topLeft = Offset(cx - headR * 1.54f, headCenter.y - headR * 0.62f),
                size = Size(headR * 3.08f, headR * 0.34f),
            )
            drawOval(
                color = accent.copy(alpha = 0.85f),
                topLeft = Offset(cx - headR * 1.54f, headCenter.y - headR * 0.62f),
                size = Size(headR * 3.08f, headR * 0.34f),
                style = Stroke(width = strokeW * 0.75f),
            )
            drawRealisticEyes(cx, headCenter.y - headR * 0.16f, headR, Color(0xFF60A5FA), Color(0xFF3B1A08), determined = true)
        }

        HeroPortraitStyle.CYBER_VISOR -> {
            drawSculptedHair(cx, headCenter, headR, Color(0xFF0F172A))
            drawNoseAndMouth(cx, headCenter, headR, showMouth = true)
            // Neon wrap-around cyber visor with specular streak
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(accent, Color(0xFF38BDF8), Color(0xFFE0F2FE), accent)),
                topLeft = Offset(cx - headR * 0.92f, headCenter.y - headR * 0.34f),
                size = Size(headR * 1.84f, headR * 0.40f),
                cornerRadius = CornerRadius(12f, 12f),
            )
            drawRoundRect(
                color = Color(0xFF0F172A),
                topLeft = Offset(cx - headR * 0.92f, headCenter.y - headR * 0.34f),
                size = Size(headR * 1.84f, headR * 0.40f),
                cornerRadius = CornerRadius(12f, 12f),
                style = Stroke(width = strokeW * 0.8f),
            )
            // Gold/neon cybernetic jaw lines
            drawLine(
                color = accent,
                start = Offset(cx - headR * 0.56f, headCenter.y + headR * 0.22f),
                end = Offset(cx - headR * 0.30f, headCenter.y + headR * 0.64f),
                strokeWidth = strokeW * 0.85f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = accent,
                start = Offset(cx + headR * 0.56f, headCenter.y + headR * 0.22f),
                end = Offset(cx + headR * 0.30f, headCenter.y + headR * 0.64f),
                strokeWidth = strokeW * 0.85f,
                cap = StrokeCap.Round,
            )
        }

        HeroPortraitStyle.ARMORED_KNIGHT -> {
            val helm = Path().apply {
                moveTo(cx, headCenter.y - headR * 1.32f)
                lineTo(cx + headR * 0.96f, headCenter.y - headR * 0.42f)
                lineTo(cx + headR * 0.80f, headCenter.y + headR * 0.88f)
                lineTo(cx, headCenter.y + headR * 1.12f)
                lineTo(cx - headR * 0.80f, headCenter.y + headR * 0.88f)
                lineTo(cx - headR * 0.96f, headCenter.y - headR * 0.42f)
                close()
            }
            drawPath(
                helm,
                brush = Brush.horizontalGradient(listOf(Color(0xFF475569), Color(0xFFE2E8F0), Color(0xFF64748B))),
            )
            drawPath(helm, color = accent, style = Stroke(width = strokeW * 0.9f, join = StrokeJoin.Round))
            // Eye slit shadow + vertical brass cross
            drawRoundRect(
                color = Color(0xFF090D16),
                topLeft = Offset(cx - headR * 0.62f, headCenter.y - headR * 0.16f),
                size = Size(headR * 1.24f, headR * 0.18f),
                cornerRadius = CornerRadius(4f, 4f),
            )
            drawLine(
                color = accent,
                start = Offset(cx, headCenter.y - headR * 0.68f),
                end = Offset(cx, headCenter.y + headR * 0.84f),
                strokeWidth = strokeW * 1.15f,
                cap = StrokeCap.Round,
            )
            // Glowing knight eyes inside slit
            drawCircle(color = accent, radius = headR * 0.06f, center = Offset(cx - headR * 0.34f, headCenter.y - headR * 0.07f))
            drawCircle(color = accent, radius = headR * 0.06f, center = Offset(cx + headR * 0.34f, headCenter.y - headR * 0.07f))
        }

        HeroPortraitStyle.SAMURAI_KABUTO -> {
            // Mempo lower samurai mask + iron kabuto helmet + golden crescent maedate horns
            val mempo = Path().apply {
                moveTo(cx - headR * 0.78f, headCenter.y + headR * 0.14f)
                lineTo(cx + headR * 0.78f, headCenter.y + headR * 0.14f)
                lineTo(cx + headR * 0.56f, headCenter.y + headR * 0.84f)
                lineTo(cx, headCenter.y + headR * 1.00f)
                lineTo(cx - headR * 0.56f, headCenter.y + headR * 0.84f)
                close()
            }
            drawPath(mempo, lerp(primary, Color(0xFF1E293B), 0.55f))
            val kabuto = Path().apply {
                moveTo(cx - headR * 1.32f, headCenter.y - headR * 0.22f)
                quadraticTo(cx, headCenter.y - headR * 1.34f, cx + headR * 1.32f, headCenter.y - headR * 0.22f)
                close()
            }
            drawPath(
                kabuto,
                brush = Brush.verticalGradient(listOf(Color(0xFF334155), Color(0xFF0F172A))),
            )
            val leftHorn = Path().apply {
                moveTo(cx, headCenter.y - headR * 0.68f)
                lineTo(cx - headR * 1.12f, headCenter.y - headR * 1.56f)
                lineTo(cx - headR * 0.34f, headCenter.y - headR * 0.74f)
                close()
            }
            val rightHorn = Path().apply {
                moveTo(cx, headCenter.y - headR * 0.68f)
                lineTo(cx + headR * 1.12f, headCenter.y - headR * 1.56f)
                lineTo(cx + headR * 0.34f, headCenter.y - headR * 0.74f)
                close()
            }
            drawPath(leftHorn, accent)
            drawPath(rightHorn, accent)
            drawRealisticEyes(cx, headCenter.y - headR * 0.10f, headR, Color(0xFFF59E0B), Color(0xFF0F172A), determined = true)
        }

        HeroPortraitStyle.ARCANE_MAGE -> {
            drawSculptedHair(cx, headCenter, headR, Color(0xFFF1F5F9))
            drawNoseAndMouth(cx, headCenter, headR, showMouth = true)
            // Floating arcane energy halo + crystal diadem
            drawCircle(
                color = accent.copy(alpha = 0.78f),
                radius = headR * 1.28f,
                center = Offset(cx, headCenter.y - headR * 0.12f),
                style = Stroke(width = strokeW * 1.1f),
            )
            val gem = Path().apply {
                moveTo(cx, headCenter.y - headR * 1.44f)
                lineTo(cx + headR * 0.26f, headCenter.y - headR * 0.96f)
                lineTo(cx, headCenter.y - headR * 0.56f)
                lineTo(cx - headR * 0.26f, headCenter.y - headR * 0.96f)
                close()
            }
            drawPath(gem, Brush.verticalGradient(listOf(Color.White, accent)))
            drawRealisticEyes(cx, headCenter.y - headR * 0.14f, headR, accent, Color(0xFF475569), determined = true)
        }

        HeroPortraitStyle.WARLORD_HORNS -> {
            drawSculptedBeard(cx, headCenter, headR, Color(0xFF1F2937))
            drawNoseAndMouth(cx, headCenter, headR, showMouth = false)
            // Fierce warlord brow plate & swept horns
            val leftHorn = Path().apply {
                moveTo(cx - headR * 0.54f, headCenter.y - headR * 0.56f)
                quadraticTo(cx - headR * 1.56f, headCenter.y - headR * 0.92f, cx - headR * 1.18f, headCenter.y - headR * 1.62f)
                quadraticTo(cx - headR * 0.86f, headCenter.y - headR * 0.96f, cx - headR * 0.34f, headCenter.y - headR * 0.74f)
                close()
            }
            val rightHorn = Path().apply {
                moveTo(cx + headR * 0.54f, headCenter.y - headR * 0.56f)
                quadraticTo(cx + headR * 1.56f, headCenter.y - headR * 0.92f, cx + headR * 1.18f, headCenter.y - headR * 1.62f)
                quadraticTo(cx + headR * 0.86f, headCenter.y - headR * 0.96f, cx + headR * 0.34f, headCenter.y - headR * 0.74f)
                close()
            }
            drawPath(leftHorn, Brush.verticalGradient(listOf(Color(0xFFFEF08A), accent)))
            drawPath(rightHorn, Brush.verticalGradient(listOf(Color(0xFFFEF08A), accent)))
            drawRealisticEyes(cx, headCenter.y - headR * 0.16f, headR, accent, Color(0xFF111827), determined = true)
        }

        HeroPortraitStyle.TURBAN_COMMANDER -> {
            drawSculptedBeard(cx, headCenter, headR, Color(0xFF1E293B))
            drawNoseAndMouth(cx, headCenter, headR, showMouth = false)
            // Layered Prince/Sultan silk turban with jeweled brooch
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFE2E8F0))),
                topLeft = Offset(cx - headR * 1.18f, headCenter.y - headR * 1.38f),
                size = Size(headR * 2.36f, headR * 1.10f),
            )
            drawArc(
                color = accent,
                startAngle = 12f,
                sweepAngle = 156f,
                useCenter = false,
                topLeft = Offset(cx - headR * 1.10f, headCenter.y - headR * 1.16f),
                size = Size(headR * 2.20f, headR * 0.82f),
                style = Stroke(width = strokeW * 1.25f, cap = StrokeCap.Round),
            )
            drawCircle(color = accent, radius = headR * 0.21f, center = Offset(cx, headCenter.y - headR * 0.94f))
            drawCircle(color = primary, radius = headR * 0.11f, center = Offset(cx, headCenter.y - headR * 0.94f))
            drawRealisticEyes(cx, headCenter.y - headR * 0.12f, headR, Color(0xFF10B981), Color(0xFF0F172A), determined = true)
        }

        HeroPortraitStyle.EXPLORER_ADVENTURER -> {
            drawSculptedHair(cx, headCenter, headR, Color(0xFF451A03))
            drawNoseAndMouth(cx, headCenter, headR, showMouth = true)
            // Adventurer headband + clasp
            drawRoundRect(
                color = accent,
                topLeft = Offset(cx - headR * 0.90f, headCenter.y - headR * 0.66f),
                size = Size(headR * 1.80f, headR * 0.26f),
                cornerRadius = CornerRadius(8f, 8f),
            )
            drawCircle(color = Color(0xFFF8FAFC), radius = headR * 0.13f, center = Offset(cx, headCenter.y - headR * 0.53f))
            drawRealisticEyes(cx, headCenter.y - headR * 0.14f, headR, Color(0xFF0284C7), Color(0xFF3E2723), determined = false)
        }

        HeroPortraitStyle.GENERAL_BERET -> {
            drawSculptedBeard(cx, headCenter, headR, Color(0xFF292524), stubbleOnly = true)
            drawNoseAndMouth(cx, headCenter, headR, showMouth = true)
            val beret = Path().apply {
                moveTo(cx - headR * 1.14f, headCenter.y - headR * 0.44f)
                cubicTo(cx - headR * 1.02f, headCenter.y - headR * 1.48f, cx + headR * 0.82f, headCenter.y - headR * 1.42f, cx + headR * 1.22f, headCenter.y - headR * 0.54f)
                close()
            }
            drawPath(
                beret,
                brush = Brush.verticalGradient(listOf(lerp(primary, Color.White, 0.15f), lerp(primary, Color.Black, 0.35f))),
            )
            drawPath(beret, color = accent, style = Stroke(width = strokeW * 0.9f))
            drawCircle(color = accent, radius = headR * 0.17f, center = Offset(cx - headR * 0.36f, headCenter.y - headR * 0.86f))
            drawRealisticEyes(cx, headCenter.y - headR * 0.14f, headR, Color(0xFF38BDF8), Color(0xFF1C1917), determined = true)
        }
    }
}

private fun DrawScope.drawSculptedHair(cx: Float, headCenter: Offset, headR: Float, hairColor: Color) {
    val hairPath = Path().apply {
        moveTo(cx - headR * 0.90f, headCenter.y - headR * 0.18f)
        cubicTo(
            cx - headR * 1.00f, headCenter.y - headR * 1.15f,
            cx + headR * 1.00f, headCenter.y - headR * 1.15f,
            cx + headR * 0.90f, headCenter.y - headR * 0.18f,
        )
        quadraticTo(cx + headR * 0.45f, headCenter.y - headR * 0.56f, cx, headCenter.y - headR * 0.46f)
        quadraticTo(cx - headR * 0.45f, headCenter.y - headR * 0.56f, cx - headR * 0.90f, headCenter.y - headR * 0.18f)
        close()
    }
    drawPath(
        hairPath,
        brush = Brush.verticalGradient(listOf(lerp(hairColor, Color.White, 0.18f), hairColor)),
    )
}

private fun DrawScope.drawSculptedBeard(
    cx: Float,
    headCenter: Offset,
    headR: Float,
    beardColor: Color,
    stubbleOnly: Boolean = false,
) {
    val beardPath = Path().apply {
        moveTo(cx - headR * 0.80f, headCenter.y + headR * 0.22f)
        quadraticTo(cx - headR * 0.44f, headCenter.y + headR * 0.44f, cx, headCenter.y + headR * 0.42f)
        quadraticTo(cx + headR * 0.44f, headCenter.y + headR * 0.44f, cx + headR * 0.80f, headCenter.y + headR * 0.22f)
        lineTo(cx + headR * 0.78f, headCenter.y + headR * 0.42f)
        quadraticTo(cx + headR * 0.52f, headCenter.y + headR * 0.92f, cx, headCenter.y + headR * 1.02f)
        quadraticTo(cx - headR * 0.52f, headCenter.y + headR * 0.92f, cx - headR * 0.78f, headCenter.y + headR * 0.42f)
        close()
    }
    drawPath(
        beardPath,
        color = beardColor.copy(alpha = if (stubbleOnly) 0.42f else 0.92f),
    )
}

private fun DrawScope.drawNoseAndMouth(
    cx: Float,
    headCenter: Offset,
    headR: Float,
    showMouth: Boolean,
) {
    val noseStroke = (headR * 0.08f).coerceAtLeast(1f)
    // Nose bridge shadow
    drawLine(
        color = Color(0xFF8C5332).copy(alpha = 0.55f),
        start = Offset(cx, headCenter.y - headR * 0.14f),
        end = Offset(cx - headR * 0.04f, headCenter.y + headR * 0.20f),
        strokeWidth = noseStroke,
        cap = StrokeCap.Round,
    )
    if (showMouth) {
        drawLine(
            color = Color(0xFF7C3E29),
            start = Offset(cx - headR * 0.24f, headCenter.y + headR * 0.48f),
            end = Offset(cx + headR * 0.24f, headCenter.y + headR * 0.46f),
            strokeWidth = noseStroke * 1.25f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawRealisticEyes(
    cx: Float,
    eyeY: Float,
    headR: Float,
    irisColor: Color,
    browColor: Color,
    determined: Boolean,
) {
    val leftCx = cx - headR * 0.38f
    val rightCx = cx + headR * 0.38f
    val eyeW = headR * 0.34f
    val eyeH = headR * 0.20f
    val browTilt = if (determined) headR * 0.07f else 0f

    // Eyebrows
    drawLine(
        color = browColor,
        start = Offset(leftCx - eyeW * 0.65f, eyeY - headR * 0.14f - browTilt),
        end = Offset(leftCx + eyeW * 0.60f, eyeY - headR * 0.14f + browTilt),
        strokeWidth = (headR * 0.10f).coerceAtLeast(1.4f),
        cap = StrokeCap.Round,
    )
    drawLine(
        color = browColor,
        start = Offset(rightCx - eyeW * 0.60f, eyeY - headR * 0.14f + browTilt),
        end = Offset(rightCx + eyeW * 0.65f, eyeY - headR * 0.14f - browTilt),
        strokeWidth = (headR * 0.10f).coerceAtLeast(1.4f),
        cap = StrokeCap.Round,
    )

    // Sclera, iris, pupil, and bright catchlight for both eyes
    listOf(leftCx, rightCx).forEach { ex ->
        drawOval(
            color = Color(0xFFF8FAFC),
            topLeft = Offset(ex - eyeW / 2f, eyeY - eyeH / 2f),
            size = Size(eyeW, eyeH),
        )
        drawCircle(
            color = irisColor,
            radius = eyeH * 0.44f,
            center = Offset(ex, eyeY),
        )
        drawCircle(
            color = Color(0xFF090D16),
            radius = eyeH * 0.22f,
            center = Offset(ex, eyeY),
        )
        drawCircle(
            color = Color.White,
            radius = (eyeH * 0.14f).coerceAtLeast(0.8f),
            center = Offset(ex - eyeH * 0.16f, eyeY - eyeH * 0.16f),
        )
    }
}
