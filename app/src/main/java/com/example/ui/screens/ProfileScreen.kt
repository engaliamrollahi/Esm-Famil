package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Wc
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.AiTtsController
import com.example.ai.GeminiTextAssistUiState
import com.example.data.LocalAccountUiState
import com.example.data.OtpDeliveryChannel
import com.example.data.VariantTextHelper
import com.example.model.AppLanguage
import com.example.model.AppStats
import com.example.model.GameCharacterCatalog
import com.example.model.HonorBadge
import com.example.model.JalaliDate
import com.example.model.LevelProgression
import com.example.model.PersianCalendarHelper
import com.example.model.PersianHumorAndPersonaEngine
import com.example.model.PersonaProfile
import com.example.model.PlayerAnalyticsState
import com.example.model.PlayerAvatar
import com.example.model.PlayerGender
import com.example.ui.components.CategorizedGameAvatarPicker
import com.example.ui.components.Game3DSurfaceCard
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.PlayerReportCard
import com.example.ui.components.ProfileAuthAndGoogleCard
import com.example.ui.components.SectionInfoBadgeButton
import com.example.ui.components.badgeIcon
import com.example.ui.components.cardSurfaceAccent
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.formatNum
import com.example.ui.localization.localizedNextTitle
import com.example.ui.localization.localizedPlayerName
import com.example.ui.localization.localizedTitle
import com.example.ui.localization.requirement
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.localization.trTone
import com.example.ui.theme.CarvedWoodInk
import com.example.ui.theme.LapisBlue
import com.example.ui.theme.PersianTeal
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldTop
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.RoyalNavyDark
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.ScoreTenGreen
import com.example.ui.theme.ScoreTenGreenBg

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    stats: AppStats,
    onUpdateProfile: (String, PlayerAvatar, Boolean) -> Unit,
    onUpdateDemographics: (PlayerGender, String, Int?) -> Unit = { _, _, _ -> },
    onSelectGameCharacter: (String) -> Unit = {},
    localAuthState: LocalAccountUiState = LocalAccountUiState(),
    onLoginLocal: (String, String) -> Unit = { _, _ -> },
    onRegisterLocal: (String, String, String, String, Boolean) -> Unit = { _, _, _, _, _ -> },
    onSelectTwoFactorChannel: (OtpDeliveryChannel) -> Unit = {},
    onVerifyTwoFactorCode: (String) -> Unit = {},
    onResendTwoFactorCode: () -> Unit = {},
    onCancelTwoFactor: () -> Unit = {},
    onToggleTwoFactor: (Boolean) -> Unit = {},
    onSignOutLocal: () -> Unit = {},
    onClearLocalAuthMessages: () -> Unit = {},
    onGoogleSignIn: (Context, Boolean) -> Unit = { _, _ -> },
    onApplyGoogleProfile: () -> Unit = {},
    onGoogleSignOut: () -> Unit = {},
    onPickPhoto: (Uri) -> Unit = {},
    onClearCustomPhoto: () -> Unit = {},
    isGoogleAuthenticating: Boolean = false,
    googleAuthError: String? = null,
    onClearGoogleError: () -> Unit = {},
    achievementsUnlockedCount: Int = 0,
    achievementsTotalCount: Int = 100,
    isPlayGamesConnected: Boolean = false,
    onOpenAchievements: () -> Unit = {},
    analytics: PlayerAnalyticsState = PlayerAnalyticsState(),
    geminiReportCoachState: GeminiTextAssistUiState = GeminiTextAssistUiState.Idle,
    onAnalyzeReportWithGemini: () -> Unit = {},
    onClearGeminiReportCoach: () -> Unit = {},
    ttsController: AiTtsController? = null,
    localizedWelcomeName: String = "",
    onReplayWelcome: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var showAvatarPickerDialog by remember { mutableStateOf(false) }
    var showAccountInfoDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val lang = currentAppLanguage()
    val levelInfo = stats.levelInfo
    val unlockedCount = stats.unlockedBadges.size

    val humanAvatars = remember { PlayerAvatar.entries.filter { it.isHumanCharacter } }
    val gameAvatarsCount = remember { GameCharacterCatalog.allCharacters.size }
    val classicAvatars = remember { PlayerAvatar.entries.filter { !it.isHumanCharacter && !it.isGameCharacter } }
    val hasActivePhoto = stats.customPhotoBase64.isNotBlank() || stats.googlePhotoUrl.isNotBlank()

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("profile_screen"),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(46.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("پروفایل کاربری و رتبه‌بندی", "Player Profile & Rank"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = tr("حساب کاربری، ورود دو مرحله‌ای، گوگل، آواتارهای ژانر بازی و آمار", "Username & 2FA auth, Google Sign-In, Game Heroes & Stats"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                SectionInfoBadgeButton(
                    infoTitle = tr("پروفایل، کارنامه و سطوح بازیکن", "Profile, Stats & Player Rank"),
                    infoBody = tr(
                        "در این بخش می‌توانید عکس یا کاراکتر آواتار را تغییر دهید، نام، سن و تاریخ تولد شمسی را ثبت کنید، با گوگل یا حساب کاربری وارد شوید، کارنامه حرفه‌ای ۳۲ حرف الفبا را ببینید و نشان‌های افتخار را دنبال کنید.",
                        "Customize your avatar, enter optional Solar Hijri birth date/gender, sign in with Google or local account, inspect your 32-letter report card, and track Honor Badges.",
                    ),
                    testTagName = "profile_header_info_btn",
                )
            }

            // Hero Profile Card (Compact with Avatar Pencil, Name/Account Pencil, and Play Games Achievements Chip)
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.6.dp, RoyalGold.copy(alpha = 0.72f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(RoyalNavy, RoyalNavyDark))),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 26.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            // Avatar with small Pencil Badge -> opens Avatar Picker (Gallery + Game Heroes + 3D)
                            Box(
                                modifier = Modifier
                                    .clickable { showAvatarPickerDialog = true }
                                    .testTag("edit_avatar_pencil_button"),
                            ) {
                                PlayerAvatarBadge(
                                    avatar = stats.avatar,
                                    size = 68.dp,
                                    photoBase64 = stats.customPhotoBase64,
                                    photoUrl = stats.googlePhotoUrl,
                                    gameCharacterId = stats.selectedGameCharacterId,
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = RoyalGold,
                                    border = BorderStroke(1.4.dp, RoyalNavyDark),
                                    shadowElevation = 2.dp,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .align(Alignment.BottomEnd),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = tr("تغییر آواتار و عکس", "Edit avatar & photo"),
                                            tint = CarvedWoodInk,
                                            modifier = Modifier.size(13.dp),
                                        )
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                // Player Name with small Pencil Icon + Voice Welcome Replay button
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier
                                            .weight(1f, fill = false)
                                            .clickable { showAccountInfoDialog = true }
                                            .testTag("edit_name_pencil_button"),
                                    ) {
                                        Text(
                                            text = localizedPlayerName(stats.playerName, lang),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false),
                                        )
                                        Surface(
                                            shape = CircleShape,
                                            color = Color.White.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.65f)),
                                            modifier = Modifier.size(22.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Edit,
                                                    contentDescription = tr("ویرایش نام، حساب، سن و جنسیت", "Edit name, account, age & gender"),
                                                    tint = RoyalGoldTop,
                                                    modifier = Modifier.size(12.dp),
                                                )
                                            }
                                        }
                                    }
                                    Surface(
                                        onClick = onReplayWelcome,
                                        shape = CircleShape,
                                        color = RoyalGold.copy(alpha = 0.22f),
                                        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.72f)),
                                        modifier = Modifier
                                            .size(28.dp)
                                            .testTag("replay_welcome_voice_button"),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = tr("پخش صدای خوش‌آمدگویی", "Play voice welcome greeting"),
                                                tint = RoyalGoldTop,
                                                modifier = Modifier.size(15.dp),
                                            )
                                        }
                                    }
                                }
                                val displayLocalizedWelcome = remember(stats.playerName, localizedWelcomeName) {
                                    localizedWelcomeName.ifBlank {
                                        VariantTextHelper.localizePlayerNameLocally(stats.playerName)
                                    }
                                }
                                if (VariantTextHelper.needsAiNameLocalization(stats.playerName) && displayLocalizedWelcome.isNotBlank()) {
                                    Text(
                                        text = VariantTextHelper.buildWelcomeGreetingMessage(
                                            localizedName = displayLocalizedWelcome,
                                            language = lang,
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RoyalGoldTop.copy(alpha = 0.95f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.testTag("profile_localized_welcome_caption"),
                                    )
                                }

                                val heroSubtitle = remember(stats.selectedGameCharacterId, stats.avatar, lang) {
                                    GameCharacterCatalog.byId(stats.selectedGameCharacterId)?.let { h ->
                                        if (lang == AppLanguage.ENGLISH) "${h.nameEn} • ${h.franchise.titleEn}" else "${h.nameFa} • ${h.franchise.titleFa}"
                                    }
                                }
                                if (heroSubtitle != null && !hasActivePhoto) {
                                    Text(
                                        text = heroSubtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RoyalGoldTop.copy(alpha = 0.92f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                val accountContactSummary = localAuthState.signedInAccount?.let { acc ->
                                    tr("@${acc.username} (حساب کاربری)", "@${acc.username} (Account)")
                                } ?: stats.googleEmail.takeIf { it.isNotBlank() }
                                if (!accountContactSummary.isNullOrBlank()) {
                                    Text(
                                        text = accountContactSummary,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.8f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                } else {
                                    Text(
                                        text = tr("برای ورود، ثبت‌نام یا مشخصات روی نام بزنید", "Tap name to sign in or edit info"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.68f),
                                    )
                                }
                                val parsedJalali = remember(stats.birthDateJalali) {
                                    PersianCalendarHelper.parseJalaliDate(stats.birthDateJalali)
                                }
                                val displayAge = stats.effectiveAgeYears
                                if (stats.gender != PlayerGender.UNSPECIFIED || parsedJalali != null || displayAge != null) {
                                    val summaryParts = buildList {
                                        if (stats.gender != PlayerGender.UNSPECIFIED) {
                                            add(stats.gender.title(lang))
                                        }
                                        if (parsedJalali != null) {
                                            add(
                                                tr(
                                                    "متولد ${parsedJalali.formatForDisplay(lang)}",
                                                    "Born ${parsedJalali.formatForDisplay(lang)}",
                                                )
                                            )
                                        }
                                        if (displayAge != null) {
                                            add(tr("${formatNum(displayAge)} ساله", "${formatNum(displayAge)} yrs"))
                                        }
                                    }
                                    Text(
                                        text = summaryParts.joinToString(" • "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RoyalGoldTop.copy(alpha = 0.95f),
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.testTag("profile_hero_demographics"),
                                    )
                                }
                            }
                        }
                    }

                    // Level Badge + Compact Google Play Games Achievements Button inside First Card
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = RoyalGold,
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = CarvedWoodInk,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = tr(
                                        "سطح ${formatNum(levelInfo.level)}: ${levelInfo.localizedTitle(lang)}",
                                        "Lv.${formatNum(levelInfo.level)}: ${levelInfo.localizedTitle(lang)}",
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CarvedWoodInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Surface(
                            onClick = onOpenAchievements,
                            shape = RoundedCornerShape(999.dp),
                            color = if (isPlayGamesConnected) ScoreTenGreen.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(
                                1.2.dp,
                                if (isPlayGamesConnected) ScoreTenGreen else SaffronGold.copy(alpha = 0.8f),
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("profile_achievements_button"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SportsEsports,
                                    contentDescription = tr("گوگل پلی گیمز و اچیومنت‌ها", "Google Play Games Achievements"),
                                    tint = if (isPlayGamesConnected) ScoreTenGreen else SaffronGold,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = tr(
                                        "اچیومنت (${formatNum(achievementsUnlockedCount)}/${formatNum(achievementsTotalCount)})",
                                        "Achievements (${achievementsUnlockedCount}/${achievementsTotalCount})",
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = tr(
                                    "پیشرفت سطح (${formatNum(stats.effectiveLevelXp)} XP)",
                                    "Level Progress (${formatNum(stats.effectiveLevelXp)} XP)",
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                            Text(
                                text = if (levelInfo.isMaxLevel) {
                                    tr("بالاترین سطح!", "Max Level!")
                                } else {
                                    val remXp = levelInfo.xpRemaining(stats.effectiveLevelXp)
                                    val nextTitle = levelInfo.localizedNextTitle(lang).orEmpty()
                                    tr(
                                        "${formatNum(remXp)} امتیاز تا «$nextTitle»",
                                        "${formatNum(remXp)} XP to «$nextTitle»",
                                    )
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalGoldTop,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { levelInfo.progressFractionXp(stats.effectiveLevelXp) },
                            color = RoyalGold,
                            trackColor = Color.White.copy(alpha = 0.22f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                        )
                    }
                }
                SectionInfoBadgeButton(
                    infoTitle = tr("کارت قهرمان پروفایل", "Player Identity Card"),
                    infoBody = tr(
                        "با لمس تصویر آواتار کاراکتر یا عکس دلخواه انتخاب کنید، با لمس نام کاربری مشخصات و تاریخ تولد شمسی را ویرایش کنید، با دکمه بلندگو خوشامدگویی صوتی را بشنوید و پیشرفت XP سطح و اچیومنت‌ها را دنبال نمایید.",
                        "Tap avatar to customize portrait or game hero, tap your name to edit profile & account details, press audio to replay welcome voice, and track Level XP & Achievements.",
                    ),
                    testTagName = "profile_hero_info_btn",
                    badgeSize = 23.dp,
                    compactCornerHitBox = true,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                )
                }
            }

            // Merged Player Report Card & Analytics directly in Profile (always visible, no toggle needed)
            PlayerReportCard(
                stats = stats,
                analytics = analytics,
                language = lang,
                expanded = true,
                onToggle = {},
                inlineMode = true,
                geminiCoachState = geminiReportCoachState,
                onAnalyzeWithGemini = onAnalyzeReportWithGemini,
                onClearGeminiCoach = onClearGeminiReportCoach,
                ttsController = ttsController,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = tr("عملکرد و امتیازات کلی", "Overall Performance"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                SectionInfoBadgeButton(
                    infoTitle = tr("آمار عملکرد و اقتصاد بازیکن", "Career Stats, Coins & Hearts"),
                    infoBody = tr(
                        "نمایش مجموع امتیازات، بردها، نرخ برد، رکورد برد پیاپی، موجودی سکه طلا و تعداد قلب‌های جمع‌آوری‌شده در کل بازی‌ها.",
                        "Displays total career score, wins, win rate, best win streak, gold coin balance, and bonus Hearts earned.",
                    ),
                    testTagName = "profile_performance_info_btn",
                    badgeSize = 23.dp,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ProfileStatBox(
                    label = tr("امتیاز کلی", "Career Score"),
                    value = formatNum(stats.totalCareerScore),
                    accent = PersianTeal,
                    modifier = Modifier.weight(1f),
                )
                ProfileStatBox(
                    label = tr("تعداد بردها", "Total Wins"),
                    value = formatNum(stats.totalWins),
                    accent = ScoreTenGreen,
                    modifier = Modifier.weight(1f),
                )
                ProfileStatBox(
                    label = tr("نرخ برد", "Win Rate"),
                    value = "${formatNum(stats.winRatePercent)}${tr("٪", "%")}",
                    accent = SaffronGold,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ProfileStatBox(
                    label = tr("کل بازی‌ها", "Matches Played"),
                    value = formatNum(stats.totalGamesPlayed),
                    accent = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                ProfileStatBox(
                    label = tr("بهترین امتیاز دست", "Best Match"),
                    value = formatNum(stats.highScore),
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                )
                ProfileStatBox(
                    label = tr("رکورد برد پیاپی", "Best Streak"),
                    value = formatNum(stats.bestWinStreak),
                    accent = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f),
                )
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = RoyalGold.copy(alpha = 0.14f),
                border = BorderStroke(1.3.dp, RoyalGold.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_coins_card"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = tr("سکه طلا", "Gold Coins"),
                            tint = RoyalGold,
                            modifier = Modifier.size(26.dp),
                        )
                        Column {
                            Text(
                                text = tr("موجودی سکه طلا", "Gold Coins Balance"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = tr(
                                    "برد: ۱۰۰ • تساوی: ۵۰ • باخت: ۱۰ • هر امتیاز: ۱ + اچیومنت",
                                    "Win: 100 • Draw: 50 • Loss: 10 • 1/pt + Achievements",
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Text(
                        text = tr("${formatNum(stats.coins)} سکه", "${formatNum(stats.coins)}"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalGold,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFE53935).copy(alpha = 0.11f),
                border = BorderStroke(1.3.dp, Color(0xFFE53935).copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_hearts_card"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = tr("قلب‌ها", "Hearts"),
                            tint = Color(0xFFE53935),
                            modifier = Modifier.size(24.dp),
                        )
                        Column {
                            Text(
                                text = tr("تعداد قلب‌ها", "Hearts Balance"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = tr(
                                    "با کد جایزه در بخش درباره قلب و امتیاز لول‌آپ دریافت کنید",
                                    "Redeem gift codes in About to earn bonus Hearts & Level XP",
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Text(
                        text = tr("${formatNum(stats.hearts)} قلب", "${formatNum(stats.hearts)}"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFE53935),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MilitaryTech,
                        contentDescription = null,
                        tint = SaffronGold,
                    )
                    Text(
                        text = tr("نشان‌های افتخار", "Honor Badges"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = tr(
                            "${formatNum(unlockedCount)} از ${formatNum(HonorBadge.entries.size)} باز شده",
                            "${formatNum(unlockedCount)} of ${formatNum(HonorBadge.entries.size)} unlocked",
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    SectionInfoBadgeButton(
                        infoTitle = tr("نشان‌های افتخار", "Honor Badges"),
                        infoBody = tr(
                            "نشان‌های افتخار با پیشرفت در بازی‌ها، بردهای پیاپی، سرعت پاسخ‌گویی و امتیاز کل به‌صورت خودکار باز می‌شوند.",
                            "Honor Badges unlock automatically as you win matches, build streaks, and reach score milestones.",
                        ),
                        testTagName = "profile_badges_info_btn",
                        badgeSize = 22.dp,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HonorBadge.entries.forEach { badge ->
                    val unlocked = badge.isUnlocked(stats)
                    val progress = badge.currentProgress(stats).coerceAtMost(badge.targetValue)
                    HonorBadgeCard(
                        badge = badge,
                        unlocked = unlocked,
                        progress = progress,
                    )
                }
            }

            Text(
                text = tr("مسیر سطوح بازیکن", "Level Tiers Roadmap"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp),
            )

            Game3DSurfaceCard(
                cornerRadius = 18.dp,
                contentPadding = 14.dp,
                infoTitle = tr("نقشه مسیر سطوح ۱ تا ۱۲", "12-Tier Level Progression Roadmap"),
                infoBody = tr(
                    "هر امتیاز و اچیومنت XP شما را افزایش می‌دهد تا از سطح ۱ (نوآموز) به سطح ۱۲ برسید. سطح فعلی با رنگ برجسته مشخص شده است.",
                    "Every point and achievement adds XP toward level 12. Your current active tier is highlighted in primary color.",
                ),
                infoTestTag = "profile_levels_info_btn",
                modifier = Modifier.fillMaxWidth(),
            ) {
                FlowRow(
                    modifier = Modifier.padding(end = 22.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LevelProgression.allTiers().forEach { tier ->
                        val reached = stats.effectiveLevelXp >= tier.minXp
                        val isCurrent = tier.level == levelInfo.level
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                isCurrent -> MaterialTheme.colorScheme.primary
                                reached -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
                            },
                        ) {
                            Text(
                                text = tr(
                                    "سطح ${formatNum(tier.level)}: ${tier.localizedTitle(lang)} (${formatNum(tier.minXp)} XP)",
                                    "Lv.${formatNum(tier.level)}: ${tier.localizedTitle(lang)} (${formatNum(tier.minXp)} XP)",
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                color = when {
                                    isCurrent -> MaterialTheme.colorScheme.onPrimary
                                    reached -> MaterialTheme.colorScheme.onPrimaryContainer
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showAvatarPickerDialog) {
        AvatarPickerDialog(
            stats = stats,
            humanAvatars = humanAvatars,
            gameAvatarsCount = gameAvatarsCount,
            classicAvatars = classicAvatars,
            hasActivePhoto = hasActivePhoto,
            onPickPhoto = onPickPhoto,
            onClearCustomPhoto = onClearCustomPhoto,
            onSelectAvatar = { avatar ->
                onUpdateProfile(stats.playerName, avatar, true)
                showAvatarPickerDialog = false
            },
            onSelectGameCharacter = { heroId ->
                onSelectGameCharacter(heroId)
                showAvatarPickerDialog = false
            },
            onDismiss = { showAvatarPickerDialog = false },
        )
    }

    if (showAccountInfoDialog) {
        AccountAndInfoDialog(
            stats = stats,
            localAuthState = localAuthState,
            onSaveName = { newName ->
                val clean = newName.trim().ifBlank { stats.playerName }
                onUpdateProfile(clean, stats.avatar, false)
            },
            onUpdateDemographics = onUpdateDemographics,
            onLoginLocal = onLoginLocal,
            onRegisterLocal = onRegisterLocal,
            onSelectTwoFactorChannel = onSelectTwoFactorChannel,
            onVerifyTwoFactorCode = onVerifyTwoFactorCode,
            onResendTwoFactorCode = onResendTwoFactorCode,
            onCancelTwoFactor = onCancelTwoFactor,
            onToggleTwoFactor = onToggleTwoFactor,
            onSignOutLocal = onSignOutLocal,
            onClearLocalAuthMessages = onClearLocalAuthMessages,
            onGoogleSignIn = onGoogleSignIn,
            onApplyGoogleProfile = onApplyGoogleProfile,
            onGoogleSignOut = onGoogleSignOut,
            onPickPhoto = onPickPhoto,
            onClearCustomPhoto = onClearCustomPhoto,
            onUpdateProfileAvatarOnly = onUpdateProfile,
            isGoogleAuthenticating = isGoogleAuthenticating,
            googleAuthError = googleAuthError,
            onClearGoogleError = onClearGoogleError,
            onDismiss = { showAccountInfoDialog = false },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AvatarPickerDialog(
    stats: AppStats,
    humanAvatars: List<PlayerAvatar>,
    gameAvatarsCount: Int,
    classicAvatars: List<PlayerAvatar>,
    hasActivePhoto: Boolean,
    onPickPhoto: (Uri) -> Unit,
    onClearCustomPhoto: () -> Unit,
    onSelectAvatar: (PlayerAvatar) -> Unit,
    onSelectGameCharacter: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = currentAppLanguage()
    var filter by remember { mutableStateOf(AvatarCategoryFilter.ALL) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onPickPhoto(uri)
            onDismiss()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = tr(lang, "انتخاب آواتار یا عکس گالری", "Choose Avatar or Gallery Photo"),
                fontWeight = FontWeight.ExtraBold,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PersianTeal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("avatar_dialog_pick_gallery_button"),
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr(lang, "عکس شخصی از گالری", "Gallery Photo"), style = MaterialTheme.typography.labelMedium)
                    }
                    if (stats.customPhotoBase64.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                onClearCustomPhoto()
                                onDismiss()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("avatar_dialog_clear_photo_button"),
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(tr(lang, "حذف عکس", "Remove"), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                AvatarFilterRow(
                    selected = filter,
                    onSelect = { filter = it },
                    humanCount = humanAvatars.size,
                    gameCount = gameAvatarsCount,
                    classicCount = classicAvatars.size,
                )

                if (filter == AvatarCategoryFilter.ALL || filter == AvatarCategoryFilter.HUMAN) {
                    AvatarSectionHeader(
                        title = tr(lang, "چهره‌های سه‌بعدی (${formatNum(humanAvatars.size)})", "3D Stylish Portraits (${humanAvatars.size})"),
                        icon = Icons.Rounded.Face,
                        accent = PersianTeal,
                    )
                    Avatar3DGrid(
                        avatars = humanAvatars,
                        selectedAvatar = if (hasActivePhoto || stats.selectedGameCharacterId.isNotBlank()) null else stats.avatar,
                        tileWidth = 76.dp,
                        badgeSize = 48.dp,
                        onSelect = onSelectAvatar,
                    )
                }

                if (filter == AvatarCategoryFilter.ALL || filter == AvatarCategoryFilter.GAMES) {
                    CategorizedGameAvatarPicker(
                        selectedHeroId = if (hasActivePhoto) "" else stats.selectedGameCharacterId,
                        selectedAvatar = stats.avatar,
                        onSelectHero = { hero -> onSelectGameCharacter(hero.id) },
                    )
                }

                if (filter == AvatarCategoryFilter.ALL || filter == AvatarCategoryFilter.CLASSIC) {
                    AvatarSectionHeader(
                        title = tr(lang, "نشان‌های کلاسیک (${formatNum(classicAvatars.size)})", "3D Crests (${classicAvatars.size})"),
                        icon = Icons.Rounded.MilitaryTech,
                        accent = RoyalGold,
                    )
                    Avatar3DGrid(
                        avatars = classicAvatars,
                        selectedAvatar = if (hasActivePhoto) null else stats.avatar,
                        tileWidth = 76.dp,
                        badgeSize = 44.dp,
                        onSelect = onSelectAvatar,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(tr(lang, "بستن", "Close"))
            }
        },
    )
}

@Composable
private fun AccountAndInfoDialog(
    stats: AppStats,
    localAuthState: LocalAccountUiState,
    onSaveName: (String) -> Unit,
    onUpdateDemographics: (PlayerGender, String, Int?) -> Unit,
    onLoginLocal: (String, String) -> Unit,
    onRegisterLocal: (String, String, String, String, Boolean) -> Unit,
    onSelectTwoFactorChannel: (OtpDeliveryChannel) -> Unit,
    onVerifyTwoFactorCode: (String) -> Unit,
    onResendTwoFactorCode: () -> Unit,
    onCancelTwoFactor: () -> Unit,
    onToggleTwoFactor: (Boolean) -> Unit,
    onSignOutLocal: () -> Unit,
    onClearLocalAuthMessages: () -> Unit,
    onGoogleSignIn: (Context, Boolean) -> Unit,
    onApplyGoogleProfile: () -> Unit,
    onGoogleSignOut: () -> Unit,
    onPickPhoto: (Uri) -> Unit,
    onClearCustomPhoto: () -> Unit,
    onUpdateProfileAvatarOnly: (String, PlayerAvatar, Boolean) -> Unit,
    isGoogleAuthenticating: Boolean,
    googleAuthError: String?,
    onClearGoogleError: () -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = currentAppLanguage()
    var nameInput by remember(stats.playerName) { mutableStateOf(stats.playerName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = tr(lang, "نام، مشخصات و حساب کاربری", "Name, Personal Info & Account"),
                fontWeight = FontWeight.ExtraBold,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { if (it.length <= 24) nameInput = it },
                        label = { Text(tr(lang, "نام بازیکن", "Player Name")) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_name_input"),
                    )
                    Button(
                        onClick = { onSaveName(nameInput) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PersianTeal),
                        modifier = Modifier.testTag("save_profile_dialog_button"),
                    ) {
                        Text(tr(lang, "ذخیره", "Save"))
                    }
                }

                PersonalDemographicsCard(
                    stats = stats,
                    onSaveDemographics = onUpdateDemographics,
                )

                ProfileAuthAndGoogleCard(
                    stats = stats,
                    localAuthState = localAuthState,
                    onLoginLocal = onLoginLocal,
                    onRegisterLocal = onRegisterLocal,
                    onSelectTwoFactorChannel = onSelectTwoFactorChannel,
                    onVerifyTwoFactorCode = onVerifyTwoFactorCode,
                    onResendTwoFactorCode = onResendTwoFactorCode,
                    onCancelTwoFactor = onCancelTwoFactor,
                    onToggleTwoFactor = onToggleTwoFactor,
                    onSignOutLocal = onSignOutLocal,
                    onClearLocalAuthMessages = onClearLocalAuthMessages,
                    onGoogleSignIn = onGoogleSignIn,
                    onApplyGoogleProfile = onApplyGoogleProfile,
                    onGoogleSignOut = onGoogleSignOut,
                    onPickPhoto = onPickPhoto,
                    onClearCustomPhoto = onClearCustomPhoto,
                    onUpdateProfileAvatarOnly = onUpdateProfileAvatarOnly,
                    isGoogleAuthenticating = isGoogleAuthenticating,
                    googleAuthError = googleAuthError,
                    onClearGoogleError = onClearGoogleError,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(tr(lang, "بستن", "Close"))
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PersonalDemographicsCard(
    stats: AppStats,
    onSaveDemographics: (PlayerGender, String, Int?) -> Unit,
) {
    val lang = currentAppLanguage()
    var selectedGender by remember(stats.gender) { mutableStateOf(stats.gender) }
    var birthInput by remember(stats.birthDateJalali) { mutableStateOf(stats.birthDateJalali) }
    var ageInput by remember(stats.effectiveAgeYears, stats.birthDateJalali) {
        mutableStateOf(stats.effectiveAgeYears?.toString().orEmpty())
    }
    var showJalaliPicker by remember { mutableStateOf(false) }

    val parsedJalali = remember(birthInput) { PersianCalendarHelper.parseJalaliDate(birthInput) }
    val parsedGregorianFallback = remember(birthInput) {
        if (parsedJalali == null) PersianCalendarHelper.parseGregorianDate(birthInput) else null
    }
    val convertedFromGregorian = remember(parsedGregorianFallback) {
        parsedGregorianFallback?.let { (gy, gm, gd) ->
            PersianCalendarHelper.gregorianToJalali(gy, gm, gd)
        }
    }
    val todayJalali = remember { PersianCalendarHelper.todayJalali() }

    LaunchedEffect(parsedJalali) {
        if (parsedJalali != null) {
            ageInput = PersianCalendarHelper.calculateAgeYears(parsedJalali, todayJalali).toString()
        }
    }

    val visibleTeal = cardSurfaceAccent(PersianTeal)
    Game3DSurfaceCard(
        cornerRadius = 20.dp,
        borderColor = visibleTeal.copy(alpha = 0.65f),
        contentPadding = 14.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_demographics_card"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = visibleTeal.copy(alpha = 0.22f),
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Wc,
                            contentDescription = null,
                            tint = visibleTeal,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("جنسیت، سن و تاریخ تولد شمسی", "Gender, Age & Solar Hijri Birth Date"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = tr(
                            "به دلیل محدودیت امنیتی گوگل برای دسترسی به تولد و جنسیت، مشخصات را اینجا وارد کنید تا تاریخ میلادی به شمسی و سن تا امروز خودکار محاسبه شود",
                            "Because Google restricts automatic birthday/gender access, enter details below to convert Gregorian to Solar Hijri and calculate current age",
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Gender Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = tr("جنسیت:", "Gender:"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PlayerGender.entries.forEach { gender ->
                        val isSelected = selectedGender == gender
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedGender = gender
                                val effectiveBirth = parsedJalali?.toCanonicalString() ?: ""
                                val effectiveAge = parsedJalali?.let {
                                    PersianCalendarHelper.calculateAgeYears(it, todayJalali)
                                } ?: ageInput.toIntOrNull()?.takeIf { it in 1..120 }
                                onSaveDemographics(gender, effectiveBirth, effectiveAge)
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = when (gender) {
                                        PlayerGender.MALE -> Icons.Rounded.Male
                                        PlayerGender.FEMALE -> Icons.Rounded.Female
                                        PlayerGender.UNSPECIFIED -> Icons.Rounded.Person
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            label = {
                                Text(
                                    text = gender.title(lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PersianTeal.copy(alpha = 0.2f),
                                selectedLabelColor = PersianTeal,
                            ),
                            modifier = Modifier.testTag("profile_gender_chip_${gender.id}"),
                        )
                    }
                }
            }

            // Solar Hijri Birth Date + Auto Calculated Age Box
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top,
            ) {
                OutlinedTextField(
                    value = birthInput,
                    onValueChange = { raw ->
                        birthInput = PersianCalendarHelper.normalizeDigitsToLatin(raw).take(12)
                    },
                    label = { Text(tr("تاریخ تولد شمسی", "Birth Date (Jalali)")) },
                    placeholder = { Text("1375/06/15") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = {
                        val helperText = when {
                            parsedJalali != null -> tr(
                                "${formatNum(parsedJalali.day)} ${PersianCalendarHelper.monthName(parsedJalali.month, lang)} ${formatNum(parsedJalali.year)}",
                                "${parsedJalali.day} ${PersianCalendarHelper.monthName(parsedJalali.month, lang)} ${parsedJalali.year}",
                            )
                            convertedFromGregorian != null -> tr(
                                "میلادی ← شمسی: ${convertedFromGregorian.formatForDisplay(lang)}",
                                "Gregorian → Jalali: ${convertedFromGregorian.formatForDisplay(lang)}",
                            )
                            birthInput.isNotBlank() -> tr(
                                "فرمت صحیح: سال/ماه/روز (مثلاً 1375/06/15)",
                                "Format: YYYY/MM/DD (e.g. 1375/06/15)",
                            )
                            else -> tr(
                                "تقویم شمسی یا تاریخ میلادی (خودکار تبدیل می‌شود)",
                                "Solar Hijri or Gregorian (auto-converts)",
                            )
                        }
                        Text(helperText, style = MaterialTheme.typography.labelSmall)
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.45f)
                        .testTag("profile_birth_date_input"),
                )

                OutlinedTextField(
                    value = ageInput,
                    onValueChange = { raw ->
                        val digits = PersianCalendarHelper.normalizeDigitsToLatin(raw)
                            .filter(Char::isDigit)
                            .take(3)
                        if (parsedJalali == null) {
                            ageInput = digits
                        }
                    },
                    readOnly = parsedJalali != null,
                    label = { Text(tr("سن تا امروز", "Age (yrs)")) },
                    placeholder = { Text(tr("مثلاً ۲۵", "e.g. 25")) },
                    suffix = {
                        if (ageInput.isNotBlank()) {
                            Text(tr("سال", "yrs"), style = MaterialTheme.typography.labelSmall)
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = {
                        Text(
                            text = if (parsedJalali != null) {
                                tr("محاسبه خودکار", "Auto-calculated")
                            } else {
                                tr("بر اساس سال", "In years")
                            },
                            style = MaterialTheme.typography.labelSmall,
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(0.95f)
                        .testTag("profile_age_box"),
                )
            }

            if (convertedFromGregorian != null) {
                Button(
                    onClick = {
                        birthInput = convertedFromGregorian.toCanonicalString()
                        val computedAge = PersianCalendarHelper.calculateAgeYears(convertedFromGregorian, todayJalali)
                        ageInput = computedAge.toString()
                        onSaveDemographics(selectedGender, convertedFromGregorian.toCanonicalString(), computedAge)
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LapisBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("profile_convert_gregorian_button"),
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tr(
                            "تبدیل تاریخ میلادی به شمسی (${convertedFromGregorian.formatForDisplay(lang)}) و ذخیره",
                            "Convert Gregorian to Solar Hijri (${convertedFromGregorian.formatForDisplay(lang)}) & Save",
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { showJalaliPicker = true },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("profile_open_jalali_picker_button"),
                ) {
                    Icon(Icons.Rounded.Cake, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tr("انتخاب تاریخ شمسی", "Pick Jalali Date"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Button(
                    onClick = {
                        val finalJalali = parsedJalali?.toCanonicalString()
                            ?: convertedFromGregorian?.toCanonicalString()
                            ?: ""
                        val finalAge = if (finalJalali.isNotBlank()) {
                            PersianCalendarHelper.calculateAgeFromJalaliString(finalJalali, todayJalali)
                        } else {
                            ageInput.toIntOrNull()?.takeIf { it in 1..120 }
                        }
                        if (finalJalali.isNotBlank()) {
                            birthInput = finalJalali
                            ageInput = finalAge?.toString().orEmpty()
                        }
                        onSaveDemographics(selectedGender, finalJalali, finalAge)
                    },
                    enabled = birthInput.isBlank() || parsedJalali != null || convertedFromGregorian != null,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PersianTeal),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("profile_save_demographics_button"),
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tr("ثبت مشخصات", "Save Details"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            val previewAgeInt = remember(parsedJalali, convertedFromGregorian, ageInput, todayJalali) {
                when {
                    parsedJalali != null -> PersianCalendarHelper.calculateAgeYears(parsedJalali, todayJalali)
                    convertedFromGregorian != null -> PersianCalendarHelper.calculateAgeYears(convertedFromGregorian, todayJalali)
                    else -> ageInput.toIntOrNull()?.takeIf { it in 1..120 }
                }
            }
            val livePersona = remember(stats.playerName, selectedGender, previewAgeInt) {
                PersonaProfile(
                    playerName = stats.playerName,
                    gender = selectedGender,
                    ageYears = previewAgeInt,
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (livePersona.hasDemographics) {
                    ScoreTenGreen.copy(alpha = 0.11f)
                } else {
                    LapisBlue.copy(alpha = 0.08f)
                },
                border = BorderStroke(
                    1.dp,
                    if (livePersona.hasDemographics) {
                        ScoreTenGreen.copy(alpha = 0.35f)
                    } else {
                        LapisBlue.copy(alpha = 0.25f)
                    },
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_persona_dialogue_banner"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Icon(
                        imageVector = if (livePersona.hasDemographics) Icons.Rounded.AutoAwesome else Icons.Rounded.PrivacyTip,
                        contentDescription = null,
                        tint = if (livePersona.hasDemographics) ScoreTenGreen else LapisBlue,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = PersianHumorAndPersonaEngine.personaBadgeSummary(livePersona, lang),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = LapisBlue.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, LapisBlue.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PrivacyTip,
                        contentDescription = null,
                        tint = LapisBlue,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = trTone(
                            "حریم خصوصی: جنسیت و سن فقط در لحن دیالوگ‌ها و خوشامدگویی برنامه اثر دارند و هیچ تأثیری روی گیم‌پلی یا امتیازدهی ندارند.",
                            "حریم خصوصی: سن و جنسیت فقط باعث میشه دیالوگای برنامه باحال‌تر و خودمونی‌تر شن؛ رو امتیاز و بازی هیچ اثری نداره!",
                            "Privacy: Gender & age only personalize in-app dialogues & greetings—zero effect on gameplay or scoring.",
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    if (showJalaliPicker) {
        SolarHijriDatePickerDialog(
            initialDate = parsedJalali ?: JalaliDate(1375, 1, 1),
            onDismiss = { showJalaliPicker = false },
            onConfirm = { picked ->
                val canonical = picked.toCanonicalString()
                val age = PersianCalendarHelper.calculateAgeYears(picked, todayJalali)
                birthInput = canonical
                ageInput = age.toString()
                onSaveDemographics(selectedGender, canonical, age)
                showJalaliPicker = false
            },
        )
    }
}

@Composable
private fun SolarHijriDatePickerDialog(
    initialDate: JalaliDate,
    onDismiss: () -> Unit,
    onConfirm: (JalaliDate) -> Unit,
) {
    val lang = currentAppLanguage()
    val today = remember { PersianCalendarHelper.todayJalali() }
    val years = remember(today.year) { (today.year downTo 1300).toList() }
    var selectedYear by remember { mutableIntStateOf(initialDate.year.coerceIn(1300, today.year)) }
    var selectedMonth by remember { mutableIntStateOf(initialDate.month.coerceIn(1, 12)) }
    val maxDay = PersianCalendarHelper.daysInJalaliMonth(selectedYear, selectedMonth)
    var selectedDay by remember { mutableIntStateOf(initialDate.day.coerceIn(1, maxDay)) }
    if (selectedDay > maxDay) selectedDay = maxDay

    var yearExpanded by remember { mutableStateOf(false) }
    var monthExpanded by remember { mutableStateOf(false) }
    var dayExpanded by remember { mutableStateOf(false) }

    val previewDate = JalaliDate(selectedYear, selectedMonth, selectedDay)
    val previewAge = PersianCalendarHelper.calculateAgeYears(previewDate, today)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("انتخاب تاریخ تولد شمسی", "Select Solar Hijri Birth Date")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = tr(
                        "تاریخ انتخاب‌شده: ${previewDate.formatForDisplay(lang)} (${previewDayLabel(previewDate, lang)})",
                        "Selected: ${previewDate.formatForDisplay(lang)}",
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = PersianTeal,
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RoyalGold.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = tr(
                            "سن محاسبه‌شده تا امروز: ${formatNum(previewAge)} سال",
                            "Calculated age today: ${formatNum(previewAge)} years",
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { yearExpanded = true },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(tr("سال ${formatNum(selectedYear)}", "$selectedYear"), style = MaterialTheme.typography.labelMedium)
                        }
                        DropdownMenu(
                            expanded = yearExpanded,
                            onDismissRequest = { yearExpanded = false },
                        ) {
                            years.forEach { y ->
                                DropdownMenuItem(
                                    text = { Text(formatNum(y)) },
                                    onClick = {
                                        selectedYear = y
                                        yearExpanded = false
                                    },
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1.2f)) {
                        OutlinedButton(
                            onClick = { monthExpanded = true },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                PersianCalendarHelper.monthName(selectedMonth, lang),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        DropdownMenu(
                            expanded = monthExpanded,
                            onDismissRequest = { monthExpanded = false },
                        ) {
                            (1..12).forEach { m ->
                                DropdownMenuItem(
                                    text = { Text("${formatNum(m)} - ${PersianCalendarHelper.monthName(m, lang)}") },
                                    onClick = {
                                        selectedMonth = m
                                        monthExpanded = false
                                    },
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(0.8f)) {
                        OutlinedButton(
                            onClick = { dayExpanded = true },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(tr("روز ${formatNum(selectedDay)}", "$selectedDay"), style = MaterialTheme.typography.labelMedium)
                        }
                        DropdownMenu(
                            expanded = dayExpanded,
                            onDismissRequest = { dayExpanded = false },
                        ) {
                            (1..maxDay).forEach { d ->
                                DropdownMenuItem(
                                    text = { Text(formatNum(d)) },
                                    onClick = {
                                        selectedDay = d
                                        dayExpanded = false
                                    },
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(previewDate) },
                modifier = Modifier.testTag("jalali_picker_confirm"),
            ) {
                Text(tr("تأیید و ثبت سن", "Confirm"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("انصراف", "Cancel"))
            }
        },
    )
}

private fun previewDayLabel(date: JalaliDate, language: com.example.model.AppLanguage): String {
    return "${date.day} ${PersianCalendarHelper.monthName(date.month, language)} ${date.year}"
}

@Composable
private fun ProfileStatBox(
    label: String,
    value: String,
    accent: Color,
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
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = accent,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun HonorBadgeCard(
    badge: HonorBadge,
    unlocked: Boolean,
    progress: Int,
) {
    val lang = currentAppLanguage()
    Game3DSurfaceCard(
        cornerRadius = 16.dp,
        borderColor = if (unlocked) SaffronGold.copy(alpha = 0.72f) else Color.Unspecified,
        lipHeight = if (unlocked) 3.5.dp else 2.5.dp,
        contentPadding = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("badge_card_${badge.id}"),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = if (unlocked) SaffronGold.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (unlocked) badgeIcon(badge) else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = if (unlocked) SaffronGold else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = badge.title(lang),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (unlocked) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = ScoreTenGreenBg,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = ScoreTenGreen,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = tr("کسب شده", "Unlocked"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ScoreTenGreen,
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "${formatNum(progress)} / ${formatNum(badge.targetValue)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Text(
                    text = badge.requirement(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = RoyalGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.4f)),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = null,
                                tint = RoyalGold,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = tr(
                                    "+${formatNum(badge.coinReward)} سکه",
                                    "+${formatNum(badge.coinReward)} coins",
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                    Text(
                        text = tr(badge.difficulty.titleFa, badge.difficulty.titleEn),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private enum class AvatarCategoryFilter {
    ALL,
    HUMAN,
    GAMES,
    CLASSIC,
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AvatarFilterRow(
    selected: AvatarCategoryFilter,
    onSelect: (AvatarCategoryFilter) -> Unit,
    humanCount: Int,
    gameCount: Int,
    classicCount: Int,
) {
    val totalCount = humanCount + gameCount + classicCount
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        FilterChip(
            selected = selected == AvatarCategoryFilter.ALL,
            onClick = { onSelect(AvatarCategoryFilter.ALL) },
            label = { Text(tr("همه (${formatNum(totalCount)})", "All (${formatNum(totalCount)})"), style = MaterialTheme.typography.labelSmall) },
            modifier = Modifier.testTag("avatar_filter_all"),
        )
        FilterChip(
            selected = selected == AvatarCategoryFilter.HUMAN,
            onClick = { onSelect(AvatarCategoryFilter.HUMAN) },
            label = { Text(tr("چهره‌ها (${formatNum(humanCount)})", "3D Faces (${formatNum(humanCount)})"), style = MaterialTheme.typography.labelSmall) },
            modifier = Modifier.testTag("avatar_filter_human"),
        )
        FilterChip(
            selected = selected == AvatarCategoryFilter.GAMES,
            onClick = { onSelect(AvatarCategoryFilter.GAMES) },
            leadingIcon = { Icon(Icons.Rounded.SportsEsports, contentDescription = null, modifier = Modifier.size(15.dp)) },
            label = { Text(tr("بازی‌ها (${formatNum(gameCount)})", "Games (${formatNum(gameCount)})"), style = MaterialTheme.typography.labelSmall) },
            modifier = Modifier.testTag("avatar_filter_games"),
        )
        FilterChip(
            selected = selected == AvatarCategoryFilter.CLASSIC,
            onClick = { onSelect(AvatarCategoryFilter.CLASSIC) },
            label = { Text(tr("نشان‌ها (${formatNum(classicCount)})", "Crests (${formatNum(classicCount)})"), style = MaterialTheme.typography.labelSmall) },
            modifier = Modifier.testTag("avatar_filter_classic"),
        )
    }
}

@Composable
private fun AvatarSectionHeader(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = accent,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Avatar3DGrid(
    avatars: List<PlayerAvatar>,
    selectedAvatar: PlayerAvatar?,
    tileWidth: androidx.compose.ui.unit.Dp,
    badgeSize: androidx.compose.ui.unit.Dp,
    onSelect: (PlayerAvatar) -> Unit,
    useTestTags: Boolean = true,
) {
    val lang = currentAppLanguage()
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        avatars.forEach { avatar ->
            val selected = selectedAvatar == avatar
            Surface(
                onClick = { onSelect(avatar) },
                shape = RoundedCornerShape(16.dp),
                color = if (selected) {
                    RoyalGold.copy(alpha = 0.22f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                },
                border = BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) RoyalGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                ),
                modifier = Modifier
                    .width(tileWidth)
                    .minimumInteractiveComponentSize()
                    .then(
                        if (useTestTags) Modifier.testTag("preset_avatar_${avatar.id}") else Modifier
                    ),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        PlayerAvatarBadge(avatar = avatar, size = badgeSize)
                        Text(
                            text = avatar.title(lang),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = tr("انتخاب شده", "Selected"),
                            tint = RoyalGold,
                            modifier = Modifier
                                .size(16.dp)
                                .align(Alignment.TopEnd),
                        )
                    }
                }
            }
        }
    }
}
