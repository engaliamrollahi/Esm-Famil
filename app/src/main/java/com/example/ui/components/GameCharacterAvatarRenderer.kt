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
 * - Uses a layered, stylized 3D vector portrait matching [HeroPortraitStyle] & character colors for all expanded characters.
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
    val deepBg = Color(
        red = (primary.red * 0.42f).coerceIn(0.04f, 0.45f),
        green = (primary.green * 0.42f).coerceIn(0.04f, 0.45f),
        blue = (primary.blue * 0.48f).coerceIn(0.06f, 0.55f),
        alpha = 1f,
    )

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

            // 1. Rich 3D radial backdrop
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(primary, deepBg, Color(0xFF090D16)),
                    center = Offset(cx * 0.85f, cy * 0.65f),
                    radius = w * 0.78f,
                )
            )

            // Subtle spotlight aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.34f), Color.Transparent),
                    center = Offset(cx, cy * 0.42f),
                    radius = w * 0.48f,
                ),
                radius = w * 0.48f,
                center = Offset(cx, cy * 0.42f),
            )

            // 2. Shoulders / Armor bust silhouette
            val shoulderPath = Path().apply {
                moveTo(w * 0.10f, h * 1.02f)
                cubicTo(
                    w * 0.14f, h * 0.70f,
                    w * 0.30f, h * 0.64f,
                    cx, h * 0.64f,
                )
                cubicTo(
                    w * 0.70f, h * 0.64f,
                    w * 0.86f, h * 0.70f,
                    w * 0.90f, h * 1.02f,
                )
                close()
            }
            drawPath(
                path = shoulderPath,
                brush = Brush.verticalGradient(
                    colors = listOf(primary.copy(alpha = 0.96f), Color(0xFF0F172A)),
                    startY = h * 0.62f,
                    endY = h,
                ),
            )
            // Armor collar trim
            drawArc(
                color = accent.copy(alpha = 0.85f),
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(w * 0.30f, h * 0.56f),
                size = Size(w * 0.40f, h * 0.18f),
                style = Stroke(width = (w * 0.032f).coerceAtLeast(1.5f), cap = StrokeCap.Round),
            )

            // 3. Head base shape
            val headR = w * 0.21f
            val headCenter = Offset(cx, h * 0.44f)
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF334155), Color(0xFF0F172A)),
                    startY = headCenter.y - headR,
                    endY = headCenter.y + headR,
                ),
                radius = headR,
                center = headCenter,
            )

            // 4. Portrait style headgear & facial signature
            drawHeroSignatureStyle(
                style = hero.portraitStyle,
                w = w,
                h = h,
                cx = cx,
                headCenter = headCenter,
                headR = headR,
                primary = primary,
                accent = accent,
            )

            // 5. Top specular glass dome reflection
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent),
                    startY = 0f,
                    endY = h * 0.36f,
                ),
                topLeft = Offset(w * 0.16f, h * 0.04f),
                size = Size(w * 0.68f, h * 0.32f),
            )
        }

        // Tiny crisp emblem pill at bottom when icon is large enough
        if (size.value >= 38f) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = (size.value * 0.06f).dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.58f))
                    .padding(horizontal = (size.value * 0.11f).dp, vertical = 1.dp),
            ) {
                Text(
                    text = hero.emblemLetters,
                    color = accent,
                    fontWeight = FontWeight.Black,
                    fontSize = (size.value * 0.17f).coerceIn(7f, 12f).sp,
                    maxLines = 1,
                )
            }
        }
    }
}

private fun DrawScope.drawHeroSignatureStyle(
    style: HeroPortraitStyle,
    w: Float,
    h: Float,
    cx: Float,
    headCenter: Offset,
    headR: Float,
    primary: Color,
    accent: Color,
) {
    val strokeW = (w * 0.028f).coerceAtLeast(1.4f)
    when (style) {
        HeroPortraitStyle.TACTICAL_MASK -> {
            // Skull/tactical lower half-mask + glowing NVG eyes
            val maskPath = Path().apply {
                moveTo(cx - headR * 0.92f, headCenter.y - headR * 0.05f)
                lineTo(cx + headR * 0.92f, headCenter.y - headR * 0.05f)
                lineTo(cx + headR * 0.65f, headCenter.y + headR * 0.95f)
                lineTo(cx, headCenter.y + headR * 1.08f)
                lineTo(cx - headR * 0.65f, headCenter.y + headR * 0.95f)
                close()
            }
            drawPath(maskPath, Color(0xFFE2E8F0).copy(alpha = 0.90f))
            // Tactical goggles/eyes
            drawRoundRect(
                color = accent,
                topLeft = Offset(cx - headR * 0.58f, headCenter.y - headR * 0.32f),
                size = Size(headR * 0.44f, headR * 0.24f),
                cornerRadius = CornerRadius(4f, 4f),
            )
            drawRoundRect(
                color = accent,
                topLeft = Offset(cx + headR * 0.14f, headCenter.y - headR * 0.32f),
                size = Size(headR * 0.44f, headR * 0.24f),
                cornerRadius = CornerRadius(4f, 4f),
            )
            // Headset band
            drawArc(
                color = accent.copy(alpha = 0.85f),
                startAngle = 190f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(cx - headR * 1.12f, headCenter.y - headR * 1.15f),
                size = Size(headR * 2.24f, headR * 1.7f),
                style = Stroke(width = strokeW * 1.3f, cap = StrokeCap.Round),
            )
        }

        HeroPortraitStyle.CAPTAIN_HAT -> {
            // Boonie/Officer cap brim + sharp brow + beard silhouette
            val brimPath = Path().apply {
                moveTo(cx - headR * 1.42f, headCenter.y - headR * 0.36f)
                quadraticTo(cx, headCenter.y - headR * 0.72f, cx + headR * 1.42f, headCenter.y - headR * 0.36f)
                lineTo(cx + headR * 1.05f, headCenter.y - headR * 1.02f)
                lineTo(cx - headR * 1.05f, headCenter.y - headR * 1.02f)
                close()
            }
            drawPath(brimPath, accent)
            drawLine(
                color = Color(0xFF0F172A),
                start = Offset(cx - headR * 1.25f, headCenter.y - headR * 0.42f),
                end = Offset(cx + headR * 1.25f, headCenter.y - headR * 0.42f),
                strokeWidth = strokeW,
            )
            drawGlowingEyes(cx, headCenter.y - headR * 0.08f, headR, Color.White)
        }

        HeroPortraitStyle.MOHAWK_SOLDIER -> {
            val mohawk = Path().apply {
                moveTo(cx - headR * 0.28f, headCenter.y - headR * 0.40f)
                lineTo(cx - headR * 0.16f, headCenter.y - headR * 1.48f)
                lineTo(cx + headR * 0.16f, headCenter.y - headR * 1.48f)
                lineTo(cx + headR * 0.28f, headCenter.y - headR * 0.40f)
                close()
            }
            drawPath(mohawk, accent)
            drawGlowingEyes(cx, headCenter.y - headR * 0.10f, headR, Color(0xFFF8FAFC))
        }

        HeroPortraitStyle.SPARTAN_VISOR -> {
            // Armored futuristic helmet with reflective golden T-visor
            drawCircle(
                color = primary,
                radius = headR * 1.12f,
                center = headCenter,
                style = Stroke(width = strokeW * 1.6f),
            )
            val visor = Path().apply {
                moveTo(cx - headR * 0.78f, headCenter.y - headR * 0.35f)
                lineTo(cx + headR * 0.78f, headCenter.y - headR * 0.35f)
                lineTo(cx + headR * 0.62f, headCenter.y + headR * 0.15f)
                lineTo(cx - headR * 0.62f, headCenter.y + headR * 0.15f)
                close()
            }
            drawPath(
                visor,
                brush = Brush.horizontalGradient(listOf(accent, Color.White, accent)),
            )
        }

        HeroPortraitStyle.CROWNED_KING -> {
            // 3-point royal crown
            val crown = Path().apply {
                moveTo(cx - headR * 0.92f, headCenter.y - headR * 0.48f)
                lineTo(cx - headR * 0.98f, headCenter.y - headR * 1.38f)
                lineTo(cx - headR * 0.40f, headCenter.y - headR * 0.92f)
                lineTo(cx, headCenter.y - headR * 1.56f)
                lineTo(cx + headR * 0.40f, headCenter.y - headR * 0.92f)
                lineTo(cx + headR * 0.98f, headCenter.y - headR * 1.38f)
                lineTo(cx + headR * 0.92f, headCenter.y - headR * 0.48f)
                close()
            }
            drawPath(crown, accent)
            drawCircle(color = primary, radius = headR * 0.14f, center = Offset(cx, headCenter.y - headR * 0.92f))
            drawGlowingEyes(cx, headCenter.y - headR * 0.10f, headR, Color(0xFFFEF08A))
        }

        HeroPortraitStyle.HOODED_ASSASSIN -> {
            // Iconic beaked hood
            val hood = Path().apply {
                moveTo(cx, headCenter.y - headR * 1.46f)
                lineTo(cx + headR * 1.24f, headCenter.y + headR * 0.56f)
                lineTo(cx + headR * 0.72f, headCenter.y + headR * 0.72f)
                lineTo(cx, headCenter.y - headR * 0.36f)
                lineTo(cx - headR * 0.72f, headCenter.y + headR * 0.72f)
                lineTo(cx - headR * 1.24f, headCenter.y + headR * 0.56f)
                close()
            }
            drawPath(hood, Color(0xFFF8FAFC).copy(alpha = 0.92f))
            drawPath(
                hood,
                color = accent,
                style = Stroke(width = strokeW * 0.9f, join = StrokeJoin.Round),
            )
            drawGlowingEyes(cx, headCenter.y + headR * 0.02f, headR, accent)
        }

        HeroPortraitStyle.COWBOY_HAT -> {
            // Stetson outlaw hat + bandana
            val crown = Path().apply {
                moveTo(cx - headR * 0.72f, headCenter.y - headR * 0.50f)
                lineTo(cx - headR * 0.58f, headCenter.y - headR * 1.38f)
                quadraticTo(cx, headCenter.y - headR * 1.15f, cx + headR * 0.58f, headCenter.y - headR * 1.38f)
                lineTo(cx + headR * 0.72f, headCenter.y - headR * 0.50f)
                close()
            }
            drawPath(crown, accent)
            drawOval(
                color = Color(0xFF451A03),
                topLeft = Offset(cx - headR * 1.56f, headCenter.y - headR * 0.64f),
                size = Size(headR * 3.12f, headR * 0.36f),
            )
            drawOval(
                color = accent,
                topLeft = Offset(cx - headR * 1.56f, headCenter.y - headR * 0.64f),
                size = Size(headR * 3.12f, headR * 0.36f),
                style = Stroke(width = strokeW * 0.8f),
            )
            drawGlowingEyes(cx, headCenter.y - headR * 0.12f, headR, Color(0xFFFDE68A))
        }

        HeroPortraitStyle.CYBER_VISOR -> {
            // Neon wrap-around visor + glowing cyber implants
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(accent, Color(0xFF38BDF8), accent)),
                topLeft = Offset(cx - headR * 0.96f, headCenter.y - headR * 0.34f),
                size = Size(headR * 1.92f, headR * 0.44f),
                cornerRadius = CornerRadius(12f, 12f),
            )
            // Cyber circuit lines on cheek
            drawLine(
                color = accent,
                start = Offset(cx - headR * 0.52f, headCenter.y + headR * 0.25f),
                end = Offset(cx - headR * 0.28f, headCenter.y + headR * 0.68f),
                strokeWidth = strokeW * 0.9f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = accent,
                start = Offset(cx + headR * 0.52f, headCenter.y + headR * 0.25f),
                end = Offset(cx + headR * 0.28f, headCenter.y + headR * 0.68f),
                strokeWidth = strokeW * 0.9f,
                cap = StrokeCap.Round,
            )
        }

        HeroPortraitStyle.ARMORED_KNIGHT -> {
            // Visored medieval knight helm + vertical cross slit
            val helm = Path().apply {
                moveTo(cx, headCenter.y - headR * 1.28f)
                lineTo(cx + headR * 0.96f, headCenter.y - headR * 0.44f)
                lineTo(cx + headR * 0.80f, headCenter.y + headR * 0.92f)
                lineTo(cx, headCenter.y + headR * 1.12f)
                lineTo(cx - headR * 0.80f, headCenter.y + headR * 0.92f)
                lineTo(cx - headR * 0.96f, headCenter.y - headR * 0.44f)
                close()
            }
            drawPath(
                helm,
                brush = Brush.horizontalGradient(listOf(Color(0xFF64748B), Color(0xFFE2E8F0), Color(0xFF475569))),
            )
            // T-slit visor
            drawLine(
                color = Color(0xFF0F172A),
                start = Offset(cx - headR * 0.56f, headCenter.y - headR * 0.08f),
                end = Offset(cx + headR * 0.56f, headCenter.y - headR * 0.08f),
                strokeWidth = strokeW * 1.6f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = accent,
                start = Offset(cx, headCenter.y - headR * 0.28f),
                end = Offset(cx, headCenter.y + headR * 0.68f),
                strokeWidth = strokeW * 1.2f,
                cap = StrokeCap.Round,
            )
        }

        HeroPortraitStyle.SAMURAI_KABUTO -> {
            // Crescent kabuto crest + oni half-mask
            val kabuto = Path().apply {
                moveTo(cx - headR * 1.35f, headCenter.y - headR * 0.16f)
                quadraticTo(cx, headCenter.y - headR * 1.32f, cx + headR * 1.35f, headCenter.y - headR * 0.16f)
                close()
            }
            drawPath(kabuto, Color(0xFF1E293B))
            // Golden crescent maedate horns
            val leftHorn = Path().apply {
                moveTo(cx, headCenter.y - headR * 0.65f)
                lineTo(cx - headR * 1.15f, headCenter.y - headR * 1.55f)
                lineTo(cx - headR * 0.35f, headCenter.y - headR * 0.72f)
                close()
            }
            val rightHorn = Path().apply {
                moveTo(cx, headCenter.y - headR * 0.65f)
                lineTo(cx + headR * 1.15f, headCenter.y - headR * 1.55f)
                lineTo(cx + headR * 0.35f, headCenter.y - headR * 0.72f)
                close()
            }
            drawPath(leftHorn, accent)
            drawPath(rightHorn, accent)
            drawGlowingEyes(cx, headCenter.y - headR * 0.05f, headR, Color(0xFFFEF08A))
        }

        HeroPortraitStyle.ARCANE_MAGE -> {
            // Glowing arcane halo + energy eyes
            drawCircle(
                color = accent.copy(alpha = 0.75f),
                radius = headR * 1.32f,
                center = Offset(cx, headCenter.y - headR * 0.14f),
                style = Stroke(width = strokeW * 1.1f),
            )
            // Pointed mage crown-diamond
            val gem = Path().apply {
                moveTo(cx, headCenter.y - headR * 1.44f)
                lineTo(cx + headR * 0.28f, headCenter.y - headR * 0.96f)
                lineTo(cx, headCenter.y - headR * 0.54f)
                lineTo(cx - headR * 0.28f, headCenter.y - headR * 0.96f)
                close()
            }
            drawPath(gem, accent)
            drawGlowingEyes(cx, headCenter.y - headR * 0.08f, headR, accent)
        }

        HeroPortraitStyle.WARLORD_HORNS -> {
            // Curved barbarian / demon horns
            val leftHorn = Path().apply {
                moveTo(cx - headR * 0.56f, headCenter.y - headR * 0.56f)
                quadraticTo(cx - headR * 1.60f, headCenter.y - headR * 0.90f, cx - headR * 1.20f, headCenter.y - headR * 1.65f)
                quadraticTo(cx - headR * 0.88f, headCenter.y - headR * 0.96f, cx - headR * 0.34f, headCenter.y - headR * 0.74f)
                close()
            }
            val rightHorn = Path().apply {
                moveTo(cx + headR * 0.56f, headCenter.y - headR * 0.56f)
                quadraticTo(cx + headR * 1.60f, headCenter.y - headR * 0.90f, cx + headR * 1.20f, headCenter.y - headR * 1.65f)
                quadraticTo(cx + headR * 0.88f, headCenter.y - headR * 0.96f, cx + headR * 0.34f, headCenter.y - headR * 0.74f)
                close()
            }
            drawPath(leftHorn, accent)
            drawPath(rightHorn, accent)
            drawGlowingEyes(cx, headCenter.y - headR * 0.08f, headR, accent)
        }

        HeroPortraitStyle.TURBAN_COMMANDER -> {
            // Layered Sultan/Desert Commander turban with jewel
            drawOval(
                color = Color(0xFFF8FAFC),
                topLeft = Offset(cx - headR * 1.18f, headCenter.y - headR * 1.38f),
                size = Size(headR * 2.36f, headR * 1.15f),
            )
            drawArc(
                color = accent,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - headR * 1.10f, headCenter.y - headR * 1.18f),
                size = Size(headR * 2.20f, headR * 0.82f),
                style = Stroke(width = strokeW * 1.2f, cap = StrokeCap.Round),
            )
            drawCircle(color = accent, radius = headR * 0.22f, center = Offset(cx, headCenter.y - headR * 0.95f))
            drawGlowingEyes(cx, headCenter.y - headR * 0.04f, headR, Color(0xFFFEF08A))
        }

        HeroPortraitStyle.EXPLORER_ADVENTURER -> {
            // Compass headband + determined eyes
            drawRoundRect(
                color = accent,
                topLeft = Offset(cx - headR * 0.96f, headCenter.y - headR * 0.68f),
                size = Size(headR * 1.92f, headR * 0.30f),
                cornerRadius = CornerRadius(8f, 8f),
            )
            drawCircle(
                color = Color(0xFFF8FAFC),
                radius = headR * 0.14f,
                center = Offset(cx, headCenter.y - headR * 0.53f),
            )
            drawGlowingEyes(cx, headCenter.y - headR * 0.06f, headR, Color(0xFFBAE6FD))
        }

        HeroPortraitStyle.GENERAL_BERET -> {
            // Tilted military commander beret with star
            val beret = Path().apply {
                moveTo(cx - headR * 1.18f, headCenter.y - headR * 0.44f)
                cubicTo(
                    cx - headR * 1.05f, headCenter.y - headR * 1.48f,
                    cx + headR * 0.85f, headCenter.y - headR * 1.42f,
                    cx + headR * 1.24f, headCenter.y - headR * 0.56f,
                )
                close()
            }
            drawPath(beret, primary)
            drawPath(beret, color = accent, style = Stroke(width = strokeW * 0.9f))
            drawCircle(color = accent, radius = headR * 0.18f, center = Offset(cx - headR * 0.38f, headCenter.y - headR * 0.88f))
            drawGlowingEyes(cx, headCenter.y - headR * 0.08f, headR, Color(0xFFF8FAFC))
        }
    }
}

private fun DrawScope.drawGlowingEyes(cx: Float, eyeY: Float, headR: Float, color: Color) {
    val eyeW = headR * 0.32f
    val eyeH = headR * 0.16f
    drawOval(
        color = color,
        topLeft = Offset(cx - headR * 0.56f, eyeY),
        size = Size(eyeW, eyeH),
    )
    drawOval(
        color = color,
        topLeft = Offset(cx + headR * 0.24f, eyeY),
        size = Size(eyeW, eyeH),
    )
}
