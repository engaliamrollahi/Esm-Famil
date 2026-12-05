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
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.rounded.SportsEsports
import com.example.R
import com.example.model.AppLanguage
import com.example.model.Category
import com.example.model.Category.*
import com.example.model.HonorBadge
import com.example.model.PlayerAvatar
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.formatNum
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.theme.CarvedWoodInk
import com.example.ui.theme.CarvedWoodLip
import com.example.ui.theme.CarvedWoodMid
import com.example.ui.theme.CarvedWoodTop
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

import com.example.model.AnimationLevel
import com.example.ui.theme.LocalAnimationLevel
import com.example.ui.theme.LocalAppSpeedPreset
import com.example.ui.theme.LocalBatterySaverEnabled

fun Modifier.bouncyPressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.94f,
): Modifier = composed {
    val animationLevel = LocalAnimationLevel.current
    val batterySaver = LocalBatterySaverEnabled.current
    if (animationLevel == AnimationLevel.OFF || batterySaver) {
        return@composed this
    }
    val speedPreset = LocalAppSpeedPreset.current
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = if (animationLevel == AnimationLevel.REDUCED) {
            tween(durationMillis = (90 * speedPreset.durationScale).toInt().coerceAtLeast(30))
        } else {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium / speedPreset.durationScale,
            )
        },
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
 * 3D carved golden-wood letter tile with bottom lip, inner rim,
 * and spring flip-bounce animation whenever [letter] changes.
 */
@Composable
fun LetterTileBadge(
    letter: String,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
) {
    val animationLevel = LocalAnimationLevel.current
    val batterySaver = LocalBatterySaverEnabled.current
    val speedScale = LocalAppSpeedPreset.current.durationScale
    val popScale = remember { Animatable(if (animationLevel == AnimationLevel.OFF || batterySaver) 1f else 0.72f) }
    val flipY = remember { Animatable(if (animationLevel == AnimationLevel.FULL && !batterySaver) -28f else 0f) }
    val tiltZ = remember { Animatable(if (animationLevel == AnimationLevel.FULL && !batterySaver) -9f else 0f) }

    LaunchedEffect(letter, animationLevel, batterySaver) {
        if (animationLevel == AnimationLevel.OFF || batterySaver) {
            popScale.snapTo(1f)
            flipY.snapTo(0f)
            tiltZ.snapTo(0f)
        } else {
            popScale.snapTo(0.68f)
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = (260 * speedScale).toInt().coerceAtLeast(60)),
            )
        }
    }
    LaunchedEffect(letter, animationLevel, batterySaver) {
        if (animationLevel == AnimationLevel.FULL && !batterySaver) {
            flipY.snapTo(-32f)
            flipY.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = (320 * speedScale).toInt().coerceAtLeast(80)),
            )
        } else {
            flipY.snapTo(0f)
        }
    }
    LaunchedEffect(letter, animationLevel, batterySaver) {
        if (animationLevel == AnimationLevel.FULL && !batterySaver) {
            tiltZ.snapTo(-9f)
            tiltZ.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = (300 * speedScale).toInt().coerceAtLeast(70)),
            )
        } else {
            tiltZ.snapTo(0f)
        }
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
                .background(CarvedWoodLip),
        )
        // Carved wooden face
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(tileCorner))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(CarvedWoodTop, CarvedWoodMid)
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
                color = CarvedWoodInk,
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
        PlayerAvatar.GAME_SPARTAN,
        PlayerAvatar.GAME_WITCHER,
        PlayerAvatar.GAME_ASSASSIN,
        PlayerAvatar.GAME_OUTLAW,
        PlayerAvatar.GAME_RAIDER,
        PlayerAvatar.GAME_AGENT,
        PlayerAvatar.GAME_SAMURAI,
        PlayerAvatar.GAME_SORCERESS,
        PlayerAvatar.GAME_CYBER_SOLDIER,
        PlayerAvatar.GAME_SOULS_KNIGHT,
        PlayerAvatar.GAME_NEON_DUELIST,
        PlayerAvatar.GAME_TREASURE_HUNTER -> Icons.Rounded.SportsEsports
    }
}

@DrawableRes
fun avatarDrawableRes(avatar: PlayerAvatar): Int? {
    return when (avatar) {
        PlayerAvatar.KID_BOY -> R.drawable.img_avatar_kid_boy
        PlayerAvatar.KID_GIRL -> R.drawable.img_avatar_kid_girl
        PlayerAvatar.TEEN_BOY -> R.drawable.img_avatar_teen_boy
        PlayerAvatar.TEEN_GIRL -> R.drawable.img_avatar_teen_girl
        PlayerAvatar.ADULT_MAN -> R.drawable.img_avatar_adult_man
        PlayerAvatar.ADULT_WOMAN -> R.drawable.img_avatar_adult_woman
        PlayerAvatar.ELDER_MAN -> R.drawable.img_avatar_elder_man
        PlayerAvatar.ELDER_WOMAN -> R.drawable.img_avatar_elder_woman
        PlayerAvatar.GAME_SPARTAN -> R.drawable.img_avatar_game_spartan
        PlayerAvatar.GAME_WITCHER -> R.drawable.img_avatar_game_witcher
        PlayerAvatar.GAME_ASSASSIN -> R.drawable.img_avatar_game_assassin
        PlayerAvatar.GAME_OUTLAW -> R.drawable.img_avatar_game_outlaw
        PlayerAvatar.GAME_RAIDER -> R.drawable.img_avatar_game_raider
        PlayerAvatar.GAME_AGENT -> R.drawable.img_avatar_game_agent
        PlayerAvatar.GAME_SAMURAI -> R.drawable.img_avatar_game_samurai
        PlayerAvatar.GAME_SORCERESS -> R.drawable.img_avatar_game_sorceress
        PlayerAvatar.GAME_CYBER_SOLDIER -> R.drawable.img_avatar_game_cyber_soldier
        PlayerAvatar.GAME_SOULS_KNIGHT -> R.drawable.img_avatar_game_souls_knight
        PlayerAvatar.GAME_NEON_DUELIST -> R.drawable.img_avatar_game_neon_duelist
        PlayerAvatar.GAME_TREASURE_HUNTER -> R.drawable.img_avatar_game_treasure_hunter
        else -> null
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
 * 3D sculpted metallic emblem medallion used for classic crest avatars.
 */
@Composable
private fun EmblemMedallion3D(
    avatar: PlayerAvatar,
    size: Dp,
    useOpponentPalette: Boolean,
    contentDesc: String,
) {
    val paletteColors = when {
        useOpponentPalette -> listOf(Color(0xFF38BDF8), LapisBlue, Color(0xFF0F172A))
        avatar == PlayerAvatar.PEN_MASTER -> listOf(Color(0xFFFDE68A), SaffronGold, Color(0xFF92400E))
        avatar == PlayerAvatar.CROWN -> listOf(Color(0xFFFCD34D), Color(0xFFD97706), Color(0xFF78350F))
        avatar == PlayerAvatar.SCHOLAR -> listOf(Color(0xFF5EEAD4), PersianTeal, Color(0xFF134E4A))
        avatar == PlayerAvatar.EXPLORER -> listOf(Color(0xFF93C5FD), LapisBlue, Color(0xFF1E3A8A))
        avatar == PlayerAvatar.LION -> listOf(Color(0xFFFCA5A5), Color(0xFFDC2626), Color(0xFF7F1D1D))
        avatar == PlayerAvatar.LIGHTNING -> listOf(Color(0xFFC4B5FD), Color(0xFF7C3AED), Color(0xFF3B0764))
        else -> listOf(SaffronGoldLight, SaffronGold, RoyalGoldLip)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = paletteColors,
                )
            ),
    ) {
        // 3D specular gloss dome at top
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.42f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.28f),
                        )
                    )
                ),
        )
        // Subtle 3D icon depth shadow
        Icon(
            imageVector = avatarIcon(avatar),
            contentDescription = null,
            tint = Color.Black.copy(alpha = 0.35f),
            modifier = Modifier
                .size(size * 0.54f)
                .offset(y = 2.dp),
        )
        Icon(
            imageVector = avatarIcon(avatar),
            contentDescription = contentDesc,
            tint = Color.White,
            modifier = Modifier.size(size * 0.54f),
        )
    }
}

/**
 * Royal 3D circular avatar medallion with sculpted golden bezel ring & gloss highlight.
 * Supports custom uploaded photo (Base64), Google profile URL, 20 3D studio portraits
 * (8 human characters + 12 famous game heroes), and 6 3D sculpted classic crests.
 */
@Composable
fun PlayerAvatarBadge(
    avatar: PlayerAvatar,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    useOpponentPalette: Boolean = false,
    photoBase64: String = "",
    photoUrl: String = "",
    gameCharacterId: String = "",
) {
    val lang = currentAppLanguage()
    val decodedBitmap = remember(photoBase64) {
        com.example.data.ProfilePhotoHelper.decodeBase64Image(photoBase64)
    }
    val selectedHero = remember(gameCharacterId) {
        com.example.model.GameCharacterCatalog.byId(gameCharacterId)
    }
    val drawableRes = remember(avatar) { avatarDrawableRes(avatar) }
    val ringBrush = Brush.linearGradient(
        colors = if (useOpponentPalette) {
            listOf(Color(0xFF93C5FD), LapisBlue, Color(0xFF1E3A8A))
        } else {
            listOf(Color(0xFFFFF3C4), RoyalGoldTop, RoyalGold, RoyalGoldLip)
        }
    )
    val shadowColor = if (useOpponentPalette) {
        Color(0xFF0F172A).copy(alpha = 0.48f)
    } else {
        RoyalGoldLip.copy(alpha = 0.62f)
    }
    val borderWidth = (size.value * 0.055f).coerceIn(2f, 3.5f).dp
    val lipOffset = (size.value * 0.045f).coerceIn(1.5f, 3.5f).dp

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(width = size, height = size + lipOffset),
    ) {
        // 3D pedestal drop shadow lip
        Box(
            modifier = Modifier
                .size(size)
                .offset(y = lipOffset)
                .clip(CircleShape)
                .background(shadowColor),
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(Color(0xFF1E293B))
                .border(width = borderWidth, brush = ringBrush, shape = CircleShape),
        ) {
            when {
                decodedBitmap != null -> {
                    Image(
                        bitmap = decodedBitmap,
                        contentDescription = tr("تصویر پروفایل", "Profile photo"),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                    )
                }
                photoUrl.isNotBlank() -> {
                    coil.compose.AsyncImage(
                        model = photoUrl,
                        contentDescription = tr("عکس گوگل", "Google profile photo"),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                    )
                }
                selectedHero != null -> {
                    GameCharacterPortrait3D(
                        hero = selectedHero,
                        size = size,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                    )
                }
                drawableRes != null -> {
                    Image(
                        painter = painterResource(id = drawableRes),
                        contentDescription = avatar.title(lang),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                    )
                    // Subtle 3D glass rim depth over portrait
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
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
                else -> {
                    EmblemMedallion3D(
                        avatar = avatar,
                        size = size,
                        useOpponentPalette = useOpponentPalette,
                        contentDesc = avatar.title(lang),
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
