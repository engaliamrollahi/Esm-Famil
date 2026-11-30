package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Face3
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Theaters
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.Category
import com.example.model.Category.*
import com.example.model.HonorBadge
import com.example.model.PlayerAvatar
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.formatNum
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.theme.AmirzaWoodInk
import com.example.ui.theme.AmirzaWoodLip
import com.example.ui.theme.AmirzaWoodMid
import com.example.ui.theme.AmirzaWoodTop
import com.example.ui.theme.LapisBlue
import com.example.ui.theme.PersianTeal
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldLip
import com.example.ui.theme.RoyalGoldTop
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SaffronGoldLight
import com.example.ui.theme.ScoreFiveAmber
import com.example.ui.theme.ScoreFiveAmberBg
import com.example.ui.theme.ScoreTenGreen
import com.example.ui.theme.ScoreTenGreenBg
import com.example.ui.theme.ScoreZeroRed
import com.example.ui.theme.ScoreZeroRedBg

fun Modifier.bouncyPressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.94f,
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "bouncy_press_scale",
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

fun categoryIcon(category: Category): ImageVector {
    return when (category) {
        BOY_NAME -> Icons.Rounded.Face
        GIRL_NAME -> Icons.Rounded.Face3
        LAST_NAME -> Icons.Rounded.FamilyRestroom
        FOOD -> Icons.Rounded.Restaurant
        FRUIT -> Icons.Rounded.Eco
        ANIMAL -> Icons.Rounded.Pets
        CITY -> Icons.Rounded.LocationCity
        COUNTRY -> Icons.Rounded.Public
        OBJECT -> Icons.Rounded.Inventory2
        COLOR -> Icons.Rounded.Palette
        CAR -> Icons.Rounded.DirectionsCar
        FLOWER -> Icons.Rounded.LocalFlorist
        JOB -> Icons.Rounded.Work
        BODY_PART -> Icons.Rounded.AccessibilityNew
        CLOTHING -> Icons.Rounded.Checkroom
        CELEBRITY -> Icons.Rounded.AutoAwesome
        SPORT -> Icons.AutoMirrored.Rounded.DirectionsRun
        FOREIGN_MOVIE -> Icons.Rounded.Movie
        IRANIAN_MOVIE -> Icons.Rounded.Theaters
        ANIMATION -> Icons.Rounded.Animation
    }
}

@Composable
fun SoundQuickToggleButton(
    soundEnabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = if (soundEnabled) tr("صدا روشن", "Sound On") else tr("صدا خاموش", "Muted")
    Surface(
        onClick = onToggle,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("sound_quick_toggle"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Icon(
                imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                contentDescription = label,
                tint = if (soundEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
fun MusicQuickToggleButton(
    musicEnabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = if (musicEnabled) tr("آهنگ", "Music") else tr("بی‌آهنگ", "No Music")
    Surface(
        onClick = onToggle,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("music_quick_toggle"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Icon(
                imageVector = if (musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                contentDescription = label,
                tint = if (musicEnabled) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
fun LanguageQuickToggleButton(
    language: AppLanguage,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val targetLabel = if (language == AppLanguage.PERSIAN) "EN" else "فا"
    Surface(
        onClick = onToggle,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("language_quick_toggle"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Translate,
                contentDescription = tr("تغییر زبان به انگلیسی", "Switch language to Persian"),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = targetLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

/**
 * Amirza-style 3D carved golden-wood letter tile with bottom lip, inner rim,
 * and spring flip-bounce animation whenever [letter] changes.
 */
@Composable
fun LetterTileBadge(
    letter: String,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
) {
    val popScale = remember { Animatable(0.72f) }
    val flipY = remember { Animatable(-28f) }
    val tiltZ = remember { Animatable(-9f) }

    LaunchedEffect(letter) {
        popScale.snapTo(0.68f)
        popScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }
    LaunchedEffect(letter) {
        flipY.snapTo(-32f)
        flipY.animateTo(
            targetValue = 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            ),
        )
    }
    LaunchedEffect(letter) {
        tiltZ.snapTo(-9f)
        tiltZ.animateTo(
            targetValue = 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            ),
        )
    }

    val tileCorner = (size.value * 0.27f).dp
    val lipHeight = (size.value * 0.09f).coerceIn(3f, 6f).dp

    Box(
        modifier = modifier
            .size(width = size, height = size + lipHeight)
            .graphicsLayer {
                scaleX = popScale.value
                scaleY = popScale.value
                rotationY = flipY.value
                rotationZ = tiltZ.value
                cameraDistance = 12f * density
            },
    ) {
        // Bottom 3D wood lip
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(tileCorner))
                .background(AmirzaWoodLip),
        )
        // Carved wooden face
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(tileCorner))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(AmirzaWoodTop, AmirzaWoodMid)
                    )
                )
                .border(
                    width = 1.5.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.85f), RoyalGoldLip.copy(alpha = 0.45f))
                    ),
                    shape = RoundedCornerShape(tileCorner),
                ),
        ) {
            Text(
                text = letter,
                color = AmirzaWoodInk,
                fontSize = (size.value * 0.47f).sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

@Composable
fun ScorePill(
    score: Int,
    modifier: Modifier = Modifier,
) {
    val (targetBg, targetFg) = when {
        score >= 10 -> ScoreTenGreenBg to ScoreTenGreen
        score >= 5 -> ScoreFiveAmberBg to ScoreFiveAmber
        else -> ScoreZeroRedBg to ScoreZeroRed
    }
    val bg by animateColorAsState(targetValue = targetBg, animationSpec = tween(250), label = "score_bg")
    val fg by animateColorAsState(targetValue = targetFg, animationSpec = tween(250), label = "score_fg")
    val popScale = remember { Animatable(1f) }
    LaunchedEffect(score) {
        popScale.snapTo(1.18f)
        popScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        )
    }

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = BorderStroke(1.2.dp, fg.copy(alpha = 0.45f)),
        shadowElevation = 2.dp,
        modifier = modifier.graphicsLayer {
            scaleX = popScale.value
            scaleY = popScale.value
        },
    ) {
        Text(
            text = "${formatNum(score)} ${tr("امتیاز", "pts")}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
        )
    }
}

fun avatarIcon(avatar: PlayerAvatar): ImageVector {
    return when (avatar) {
        PlayerAvatar.PEN_MASTER -> Icons.Rounded.Edit
        PlayerAvatar.CROWN -> Icons.Rounded.WorkspacePremium
        PlayerAvatar.SCHOLAR -> Icons.Rounded.School
        PlayerAvatar.EXPLORER -> Icons.Rounded.Explore
        PlayerAvatar.LION -> Icons.Rounded.Shield
        PlayerAvatar.LIGHTNING -> Icons.Rounded.Bolt
        PlayerAvatar.KID_BOY,
        PlayerAvatar.KID_GIRL,
        PlayerAvatar.TEEN_BOY,
        PlayerAvatar.TEEN_GIRL,
        PlayerAvatar.ADULT_MAN,
        PlayerAvatar.ADULT_WOMAN,
        PlayerAvatar.ELDER_MAN,
        PlayerAvatar.ELDER_WOMAN -> Icons.Rounded.Face
    }
}

fun badgeIcon(badge: HonorBadge): ImageVector {
    return when (badge) {
        HonorBadge.FIRST_VICTORY -> Icons.Rounded.EmojiEvents
        HonorBadge.RISING_STAR -> Icons.Rounded.Star
        HonorBadge.FIVE_WINS_WARRIOR -> Icons.Rounded.MilitaryTech
        HonorBadge.TEN_WINS_MASTER -> Icons.Rounded.WorkspacePremium
        HonorBadge.TWENTY_WINS_LEGEND -> Icons.Rounded.AutoAwesome
        HonorBadge.STREAK_CHAMPION -> Icons.Rounded.LocalFireDepartment
        HonorBadge.HARD_MODE_CONQUEROR -> Icons.Rounded.Shield
        HonorBadge.CAREER_SCORER -> Icons.Rounded.Badge
    }
}

/**
 * Custom vector illustration for the 8 preset human avatars:
 * Kid, Teen, Adult, Elder in Male & Female variants, all with white/fair skin and black hair.
 */
@Composable
fun CharacterAvatarCanvas(
    avatar: PlayerAvatar,
    modifier: Modifier = Modifier,
) {
    val bgTop: Color
    val bgBottom: Color
    val shirtColor: Color
    when (avatar) {
        PlayerAvatar.KID_BOY -> {
            bgTop = Color(0xFF4CC9F0); bgBottom = Color(0xFF2563EB); shirtColor = Color(0xFF22C55E)
        }
        PlayerAvatar.KID_GIRL -> {
            bgTop = Color(0xFFF472B6); bgBottom = Color(0xFFDB2777); shirtColor = Color(0xFFA855F7)
        }
        PlayerAvatar.TEEN_BOY -> {
            bgTop = Color(0xFF38BDF8); bgBottom = Color(0xFF0F766E); shirtColor = Color(0xFF1D4ED8)
        }
        PlayerAvatar.TEEN_GIRL -> {
            bgTop = Color(0xFFFB7185); bgBottom = Color(0xFF9333EA); shirtColor = Color(0xFFEC4899)
        }
        PlayerAvatar.ADULT_MAN -> {
            bgTop = Color(0xFF3B82F6); bgBottom = Color(0xFF1E3A8A); shirtColor = Color(0xFF0F172A)
        }
        PlayerAvatar.ADULT_WOMAN -> {
            bgTop = Color(0xFFF59E0B); bgBottom = Color(0xFFB45309); shirtColor = Color(0xFF7C3AED)
        }
        PlayerAvatar.ELDER_MAN -> {
            bgTop = Color(0xFF14B8A6); bgBottom = Color(0xFF115E59); shirtColor = Color(0xFF475569)
        }
        else -> {
            bgTop = Color(0xFFA78BFA); bgBottom = Color(0xFF5B21B6); shirtColor = Color(0xFFBE185D)
        }
    }

    val skinTone = Color(0xFFFCE3D2) // Fair / white skin
    val skinShade = Color(0xFFF3C8B2)
    val blackHair = Color(0xFF18181B) // Rich black hair
    val hairHighlight = Color(0xFF27272A)
    val cheekColor = Color(0xFFF48FB1).copy(alpha = 0.5f)

    androidx.compose.foundation.Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w / 2f

        // Backdrop
        drawRect(brush = Brush.verticalGradient(listOf(bgTop, bgBottom)))

        val isKid = avatar == PlayerAvatar.KID_BOY || avatar == PlayerAvatar.KID_GIRL
        val isTeen = avatar == PlayerAvatar.TEEN_BOY || avatar == PlayerAvatar.TEEN_GIRL
        val isAdult = avatar == PlayerAvatar.ADULT_MAN || avatar == PlayerAvatar.ADULT_WOMAN
        val isElder = avatar == PlayerAvatar.ELDER_MAN || avatar == PlayerAvatar.ELDER_WOMAN
        val isFemale = avatar == PlayerAvatar.KID_GIRL || avatar == PlayerAvatar.TEEN_GIRL ||
            avatar == PlayerAvatar.ADULT_WOMAN || avatar == PlayerAvatar.ELDER_WOMAN

        val headY = if (isKid) h * 0.48f else h * 0.45f
        val headR = if (isKid) w * 0.27f else w * 0.245f

        // Shoulders & shirt
        drawCircle(
            color = shirtColor,
            radius = w * 0.34f,
            center = androidx.compose.ui.geometry.Offset(cx, h * 0.94f),
        )
        // Collar detail
        drawCircle(
            color = skinTone,
            radius = w * 0.085f,
            center = androidx.compose.ui.geometry.Offset(cx, headY + headR * 0.92f),
        )

        // Back layer black hair for female characters
        if (isFemale) {
            when {
                avatar == PlayerAvatar.KID_GIRL -> {
                    // Cute twin black pigtails + colorful ties
                    drawCircle(blackHair, radius = headR * 0.48f, center = androidx.compose.ui.geometry.Offset(cx - headR * 0.98f, headY + headR * 0.12f))
                    drawCircle(blackHair, radius = headR * 0.48f, center = androidx.compose.ui.geometry.Offset(cx + headR * 0.98f, headY + headR * 0.12f))
                    drawCircle(Color(0xFFFFD166), radius = headR * 0.16f, center = androidx.compose.ui.geometry.Offset(cx - headR * 0.72f, headY - headR * 0.08f))
                    drawCircle(Color(0xFFFFD166), radius = headR * 0.16f, center = androidx.compose.ui.geometry.Offset(cx + headR * 0.72f, headY - headR * 0.08f))
                }
                avatar == PlayerAvatar.ELDER_WOMAN -> {
                    // Top classic black bun
                    drawCircle(blackHair, radius = headR * 0.45f, center = androidx.compose.ui.geometry.Offset(cx, headY - headR * 1.15f))
                }
                else -> {
                    // Long black hair framing shoulders
                    drawRoundRect(
                        color = blackHair,
                        topLeft = androidx.compose.ui.geometry.Offset(cx - headR * 1.12f, headY - headR * 0.75f),
                        size = androidx.compose.ui.geometry.Size(headR * 2.24f, headR * 2.15f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(headR * 0.85f, headR * 0.85f),
                    )
                }
            }
        }

        // Ears
        drawCircle(skinShade, radius = headR * 0.22f, center = androidx.compose.ui.geometry.Offset(cx - headR * 0.96f, headY + headR * 0.08f))
        drawCircle(skinShade, radius = headR * 0.22f, center = androidx.compose.ui.geometry.Offset(cx + headR * 0.96f, headY + headR * 0.08f))

        // Fair/white skin face
        drawCircle(
            color = skinTone,
            radius = headR,
            center = androidx.compose.ui.geometry.Offset(cx, headY),
        )

        // Rosy cheeks (extra prominent for kids)
        val cheekR = if (isKid) headR * 0.19f else headR * 0.13f
        drawCircle(cheekColor, radius = cheekR, center = androidx.compose.ui.geometry.Offset(cx - headR * 0.52f, headY + headR * 0.22f))
        drawCircle(cheekColor, radius = cheekR, center = androidx.compose.ui.geometry.Offset(cx + headR * 0.52f, headY + headR * 0.22f))

        // Front black hair styling by age & gender
        if (!isFemale) {
            // Top hair cap in crisp black
            drawArc(
                color = blackHair,
                startAngle = 185f,
                sweepAngle = 170f,
                useCenter = true,
                topLeft = androidx.compose.ui.geometry.Offset(cx - headR * 1.03f, headY - headR * 1.12f),
                size = androidx.compose.ui.geometry.Size(headR * 2.06f, headR * 1.35f),
            )
            if (isKid) {
                // Playful black cowlick curl
                drawCircle(blackHair, radius = headR * 0.28f, center = androidx.compose.ui.geometry.Offset(cx + headR * 0.2f, headY - headR * 0.92f))
            } else if (isTeen) {
                // Stylish swept fringe in black
                drawOval(
                    color = hairHighlight,
                    topLeft = androidx.compose.ui.geometry.Offset(cx - headR * 0.72f, headY - headR * 1.02f),
                    size = androidx.compose.ui.geometry.Size(headR * 1.38f, headR * 0.48f),
                )
            }
        } else {
            // Swept black bangs / crown
            drawArc(
                color = blackHair,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = androidx.compose.ui.geometry.Offset(cx - headR * 1.02f, headY - headR * 1.06f),
                size = androidx.compose.ui.geometry.Size(headR * 2.04f, headR * 1.25f),
            )
            if (isTeen) {
                // Sporty bright headband over black hair
                drawArc(
                    color = Color(0xFF38BDF8),
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(cx - headR * 0.96f, headY - headR * 0.96f),
                    size = androidx.compose.ui.geometry.Size(headR * 1.92f, headR * 1.0f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = w * 0.04f),
                )
            }
        }

        // Eyes & black eyebrows
        val eyeY = headY - headR * 0.02f
        val eyeOffset = headR * 0.36f
        val eyeR = if (isKid) headR * 0.135f else headR * 0.11f
        drawCircle(blackHair, radius = eyeR, center = androidx.compose.ui.geometry.Offset(cx - eyeOffset, eyeY))
        drawCircle(blackHair, radius = eyeR, center = androidx.compose.ui.geometry.Offset(cx + eyeOffset, eyeY))
        // Eye sparkle
        drawCircle(Color.White, radius = eyeR * 0.36f, center = androidx.compose.ui.geometry.Offset(cx - eyeOffset + eyeR * 0.25f, eyeY - eyeR * 0.25f))
        drawCircle(Color.White, radius = eyeR * 0.36f, center = androidx.compose.ui.geometry.Offset(cx + eyeOffset + eyeR * 0.25f, eyeY - eyeR * 0.25f))

        // Black eyebrows
        drawLine(
            color = blackHair,
            start = androidx.compose.ui.geometry.Offset(cx - eyeOffset - headR * 0.14f, eyeY - headR * 0.22f),
            end = androidx.compose.ui.geometry.Offset(cx - eyeOffset + headR * 0.14f, eyeY - headR * 0.24f),
            strokeWidth = w * 0.028f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
        )
        drawLine(
            color = blackHair,
            start = androidx.compose.ui.geometry.Offset(cx + eyeOffset - headR * 0.14f, eyeY - headR * 0.24f),
            end = androidx.compose.ui.geometry.Offset(cx + eyeOffset + headR * 0.14f, eyeY - headR * 0.22f),
            strokeWidth = w * 0.028f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
        )

        // Facial traits by age (beard/mustache for adult man, glasses & smile lines for elders)
        if (avatar == PlayerAvatar.ADULT_MAN) {
            // Groomed short black beard & mustache
            drawArc(
                color = blackHair,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(cx - headR * 0.72f, headY + headR * 0.1f),
                size = androidx.compose.ui.geometry.Size(headR * 1.44f, headR * 0.85f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = headR * 0.22f, cap = androidx.compose.ui.graphics.StrokeCap.Round),
            )
        }
        if (avatar == PlayerAvatar.ELDER_MAN) {
            // Classic black mustache
            drawRoundRect(
                color = blackHair,
                topLeft = androidx.compose.ui.geometry.Offset(cx - headR * 0.34f, headY + headR * 0.24f),
                size = androidx.compose.ui.geometry.Size(headR * 0.68f, headR * 0.15f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(headR * 0.1f, headR * 0.1f),
            )
        }
        if (isElder) {
            // Reading glasses
            val glassR = headR * 0.24f
            val glassColor = Color(0xFF475569)
            drawCircle(
                color = glassColor,
                radius = glassR,
                center = androidx.compose.ui.geometry.Offset(cx - eyeOffset, eyeY),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = w * 0.026f),
            )
            drawCircle(
                color = glassColor,
                radius = glassR,
                center = androidx.compose.ui.geometry.Offset(cx + eyeOffset, eyeY),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = w * 0.026f),
            )
            drawLine(
                color = glassColor,
                start = androidx.compose.ui.geometry.Offset(cx - eyeOffset + glassR, eyeY),
                end = androidx.compose.ui.geometry.Offset(cx + eyeOffset - glassR, eyeY),
                strokeWidth = w * 0.024f,
            )
            // Subtle forehead wisdom crease
            drawLine(
                color = skinShade,
                start = androidx.compose.ui.geometry.Offset(cx - headR * 0.26f, headY - headR * 0.45f),
                end = androidx.compose.ui.geometry.Offset(cx + headR * 0.26f, headY - headR * 0.45f),
                strokeWidth = w * 0.018f,
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
            )
        }

        // Smile
        val smileColor = if (isFemale && !isKid) Color(0xFFC2185B) else Color(0xFF7F1D1D)
        drawArc(
            color = smileColor,
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = androidx.compose.ui.geometry.Offset(cx - headR * 0.3f, headY + headR * 0.26f),
            size = androidx.compose.ui.geometry.Size(headR * 0.6f, headR * 0.34f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = w * 0.03f, cap = androidx.compose.ui.graphics.StrokeCap.Round),
        )
        if (isAdult && isFemale) {
            // Golden earrings
            drawCircle(RoyalGold, radius = headR * 0.1f, center = androidx.compose.ui.geometry.Offset(cx - headR * 0.96f, headY + headR * 0.3f))
            drawCircle(RoyalGold, radius = headR * 0.1f, center = androidx.compose.ui.geometry.Offset(cx + headR * 0.96f, headY + headR * 0.3f))
        }
    }
}

/**
 * Quiz-of-Kings style circular avatar medallion with golden bezel ring.
 * Supports custom uploaded photo (Base64), Google profile URL, 8 human characters, and 6 classic icons.
 */
@Composable
fun PlayerAvatarBadge(
    avatar: PlayerAvatar,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    useOpponentPalette: Boolean = false,
    photoBase64: String = "",
    photoUrl: String = "",
) {
    val lang = currentAppLanguage()
    val decodedBitmap = remember(photoBase64) {
        com.example.data.ProfilePhotoHelper.decodeBase64Image(photoBase64)
    }
    val innerGradient = if (useOpponentPalette) {
        listOf(LapisBlue, PersianTeal)
    } else {
        listOf(SaffronGold, SaffronGoldLight)
    }
    val ringBrush = Brush.linearGradient(
        colors = listOf(RoyalGoldTop, RoyalGold, RoyalGoldLip)
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size),
    ) {
        // Subtle 3D drop shadow rim
        Box(
            modifier = Modifier
                .size(size)
                .offset(y = 2.dp)
                .clip(CircleShape)
                .background(RoyalGoldLip.copy(alpha = 0.55f)),
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(Brush.linearGradient(colors = innerGradient))
                .border(width = 2.5.dp, brush = ringBrush, shape = CircleShape),
        ) {
            when {
                decodedBitmap != null -> {
                    androidx.compose.foundation.Image(
                        bitmap = decodedBitmap,
                        contentDescription = tr("تصویر پروفایل", "Profile photo"),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                    )
                }
                photoUrl.isNotBlank() -> {
                    coil.compose.AsyncImage(
                        model = photoUrl,
                        contentDescription = tr("عکس گوگل", "Google profile photo"),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                    )
                }
                avatar.isHumanCharacter -> {
                    CharacterAvatarCanvas(
                        avatar = avatar,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                    )
                }
                else -> {
                    Icon(
                        imageVector = avatarIcon(avatar),
                        contentDescription = avatar.title(lang),
                        tint = Color.White,
                        modifier = Modifier.size(size * 0.52f),
                    )
                }
            }
        }
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun MultiplayerRosterAndRefereePanel(
    participants: List<com.example.model.MultiplayerParticipant>,
    selectedRefereeId: String,
    localPlayerId: String,
    canHostSelectReferee: Boolean,
    maxPlayers: Int,
    onSelectReferee: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    androidx.compose.foundation.layout.Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = tr(
                    "اعضای اتاق (${formatNum(participants.size)} از ${formatNum(maxPlayers)} بازیکن)",
                    "Room Players (${formatNum(participants.size)} / ${formatNum(maxPlayers)})",
                ),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Text(
                    text = "${formatNum(participants.size)}/${formatNum(maxPlayers)}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                )
            }
        }

        androidx.compose.foundation.layout.FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            participants.forEach { participant ->
                val isMe = participant.id == localPlayerId
                val isReferee = participant.id == selectedRefereeId
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isReferee) {
                        RoyalGoldTop.copy(alpha = 0.22f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    },
                    border = BorderStroke(
                        width = if (isReferee || isMe) 1.4.dp else 1.dp,
                        color = if (isReferee) RoyalGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                    ),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    ) {
                        PlayerAvatarBadge(
                            avatar = participant.avatar,
                            size = 34.dp,
                            useOpponentPalette = !isMe,
                            photoBase64 = participant.photoBase64,
                            photoUrl = participant.photoUrl,
                        )
                        androidx.compose.foundation.layout.Column {
                            Text(
                                text = if (isMe) "${participant.name} (${tr("شما", "You")})" else participant.name,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            val badges = buildList {
                                if (participant.isHost) add(tr("میزبان", "Host"))
                                if (isReferee) add(tr("داور", "Referee"))
                            }
                            if (badges.isNotEmpty()) {
                                Text(
                                    text = badges.joinToString(" • "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isReferee) RoyalGoldLip else MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Pre-match Referee Selector
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = tr(
                        "انتخاب داور پیش از شروع بازی",
                        "Select Referee Before Match Start",
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                if (!canHostSelectReferee) {
                    val refLabel = if (selectedRefereeId == com.example.model.REFEREE_AUTO) {
                        tr("داور هوشمند خودکار", "Smart Auto Referee")
                    } else {
                        participants.firstOrNull { it.id == selectedRefereeId }?.name ?: tr("داور انتخابی", "Selected Referee")
                    }
                    Text(
                        text = tr("داور فعلی: $refLabel (فقط میزبان قابل تغییر است)", "Current Referee: $refLabel (host picks)"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        androidx.compose.material3.FilterChip(
                            selected = selectedRefereeId == com.example.model.REFEREE_AUTO,
                            onClick = { onSelectReferee(com.example.model.REFEREE_AUTO) },
                            label = {
                                Text(
                                    text = tr("داور هوشمند", "Auto Referee"),
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            modifier = Modifier.testTag("referee_chip_auto"),
                        )
                        participants.forEach { participant ->
                            androidx.compose.material3.FilterChip(
                                selected = selectedRefereeId == participant.id,
                                onClick = { onSelectReferee(participant.id) },
                                label = {
                                    Text(
                                        text = participant.name,
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                },
                                modifier = Modifier.testTag("referee_chip_${participant.id}"),
                            )
                        }
                    }
                }
            }
        }
    }
}
