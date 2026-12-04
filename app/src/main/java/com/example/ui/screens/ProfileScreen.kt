package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Wc
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppStats
import com.example.model.HonorBadge
import com.example.model.JalaliDate
import com.example.model.LevelProgression
import com.example.model.PersianCalendarHelper
import com.example.model.PersianHumorAndPersonaEngine
import com.example.model.PersonaProfile
import com.example.model.PlayerAvatar
import com.example.model.PlayerGender
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.avatarIcon
import com.example.ui.components.badgeIcon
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
    modifier: Modifier = Modifier,
) {
    var showEditDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val lang = currentAppLanguage()
    val context = LocalContext.current
    val levelInfo = stats.levelInfo
    val unlockedCount = stats.unlockedBadges.size

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onPickPhoto(uri)
        }
    }

    val humanAvatars = remember { PlayerAvatar.entries.filter { it.isHumanCharacter } }
    val gameAvatars = remember { PlayerAvatar.entries.filter { it.isGameCharacter } }
    val classicAvatars = remember { PlayerAvatar.entries.filter { !it.isHumanCharacter && !it.isGameCharacter } }
    var avatarCategoryFilter by remember { mutableStateOf(AvatarCategoryFilter.ALL) }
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
                Column {
                    Text(
                        text = tr("پروفایل کاربری و رتبه‌بندی", "Player Profile & Rank"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = tr("حساب گوگل، عکس شخصی، آواتارهای آماده و آمار بازیکن", "Google account, personal photo, character avatars & stats"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Hero Profile Card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.6.dp, RoyalGold.copy(alpha = 0.72f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(RoyalNavy, RoyalNavyDark)))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            PlayerAvatarBadge(
                                avatar = stats.avatar,
                                size = 66.dp,
                                photoBase64 = stats.customPhotoBase64,
                                photoUrl = stats.googlePhotoUrl,
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = localizedPlayerName(stats.playerName, lang),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                )
                                if (stats.googleEmail.isNotBlank()) {
                                    Text(
                                        text = stats.googleEmail,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.8f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = RoyalGold,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = CarvedWoodInk,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = tr(
                                                "سطح ${formatNum(levelInfo.level)}: ${levelInfo.localizedTitle(lang)}",
                                                "Level ${formatNum(levelInfo.level)}: ${levelInfo.localizedTitle(lang)}",
                                            ),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = CarvedWoodInk,
                                        )
                                    }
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

                        Surface(
                            onClick = { showEditDialog = true },
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("edit_profile_button"),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(42.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = tr("ویرایش پروفایل", "Edit profile"),
                                    tint = RoyalGoldTop,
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
                                text = tr("پیشرفت سطح (بر اساس بردها)", "Level Progress (by Wins)"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                            Text(
                                text = if (levelInfo.isMaxLevel) {
                                    tr("بالاترین سطح!", "Max Level!")
                                } else {
                                    val rem = levelInfo.winsRemaining(stats.totalWins)
                                    val nextTitle = levelInfo.localizedNextTitle(lang).orEmpty()
                                    tr(
                                        "${formatNum(rem)} برد تا «$nextTitle»",
                                        "${formatNum(rem)} ${if (rem == 1) "win" else "wins"} to «$nextTitle»",
                                    )
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalGoldTop,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { levelInfo.progressFraction(stats.totalWins) },
                            color = RoyalGold,
                            trackColor = Color.White.copy(alpha = 0.22f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                        )
                    }
                }
            }

            // Google Account & Custom Personal Photo Upload Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, LapisBlue.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_google_photo_card"),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (!googleAuthError.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_google_error_banner"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                )
                                Text(
                                    text = googleAuthError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(
                                    onClick = onClearGoogleError,
                                    modifier = Modifier.size(28.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = tr("بستن خطا", "Dismiss error"),
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Google Sign-In Section
                    if (!stats.isGoogleSignedIn) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = null,
                                tint = LapisBlue,
                                modifier = Modifier.size(30.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr("ورود با حساب گوگل", "Sign in with Google"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = tr(
                                        "نام، ایمیل و عکس گوگل شما خودکار روی پروفایل می‌آید و برای بازی آنلاین آماده می‌شوید.",
                                        "Automatically imports your Google name, email & photo and enables Online play.",
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Button(
                            onClick = { onGoogleSignIn(context, true) },
                            enabled = !isGoogleAuthenticating,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = LapisBlue),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("profile_google_signin_button"),
                        ) {
                            if (isGoogleAuthenticating) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isGoogleAuthenticating) {
                                    tr("در حال اتصال به گوگل...", "Connecting to Google...")
                                } else {
                                    tr("ورود با گوگل (دریافت خودکار نام، ایمیل و عکس)", "Sign in with Google")
                                },
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = LapisBlue.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, LapisBlue.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    PlayerAvatarBadge(
                                        avatar = stats.avatar,
                                        size = 40.dp,
                                        photoBase64 = "",
                                        photoUrl = stats.googlePhotoUrl,
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tr("حساب گوگل متصل است", "Google Account Connected"),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = ScoreTenGreen,
                                        )
                                        Text(
                                            text = stats.googleEmail.ifBlank { stats.playerName },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = onApplyGoogleProfile,
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .weight(1.3f)
                                            .testTag("profile_apply_google_button"),
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = tr("بروزرسانی اسم و عکس گوگل", "Use Google Name & Photo"),
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = onGoogleSignOut,
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .weight(0.8f)
                                            .testTag("profile_google_signout_button"),
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(tr("خروج", "Sign Out"), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }

                    // Personal Photo Upload Row (Zero-Permission Photo Picker)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PersianTeal),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("profile_upload_photo_button"),
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tr("آپلود عکس شخصی", "Upload Personal Photo"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        if (hasActivePhoto) {
                            OutlinedButton(
                                onClick = {
                                    onClearCustomPhoto()
                                    onUpdateProfile(stats.playerName, stats.avatar, true)
                                },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(0.9f)
                                    .height(48.dp)
                                    .testTag("profile_remove_photo_button"),
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = tr("استفاده از آواتار", "Use Avatar"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                    Text(
                        text = tr(
                            "عکس شخصی یا عکس گوگل شما در لابی و رقابت‌های شبکه محلی و آنلاین برای بقیه نمایش داده می‌شود.",
                            "Your personal or Google photo is shared with peers in Local Network and Online matches.",
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Gender, Solar Hijri Birth Date & Age-to-Today Card
            PersonalDemographicsCard(
                stats = stats,
                onSaveDemographics = onUpdateDemographics,
            )

            // Redesigned 3D Character & Famous Video Game Hero Avatars Showcase
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.3.dp, RoyalGold.copy(alpha = 0.55f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_preset_avatars_card"),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = RoyalGold.copy(alpha = 0.16f),
                            modifier = Modifier.size(36.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = RoyalGold,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(
                                    "آواتارهای سه‌بعدی و قهرمانان بازی‌ها",
                                    "3D Character & Game Hero Avatars",
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = tr(
                                    "مدل‌های ۳بعدی جذاب (بانوان و آقایان) + ۱۲ کاراکتر بازی‌های معروف و نشان‌های ۳بعدی",
                                    "Stylish 3D portraits + 12 iconic video game heroes + 3D crests",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    AvatarFilterRow(
                        selected = avatarCategoryFilter,
                        onSelect = { avatarCategoryFilter = it },
                        humanCount = humanAvatars.size,
                        gameCount = gameAvatars.size,
                        classicCount = classicAvatars.size,
                    )

                    if (avatarCategoryFilter == AvatarCategoryFilter.ALL || avatarCategoryFilter == AvatarCategoryFilter.HUMAN) {
                        AvatarSectionHeader(
                            title = tr("چهره‌های سه‌بعدی (${formatNum(humanAvatars.size)})", "3D Stylish Portraits (${formatNum(humanAvatars.size)})"),
                            icon = Icons.Rounded.Face,
                            accent = PersianTeal,
                        )
                        Avatar3DGrid(
                            avatars = humanAvatars,
                            selectedAvatar = if (hasActivePhoto) null else stats.avatar,
                            tileWidth = 88.dp,
                            badgeSize = 58.dp,
                            onSelect = { avatar -> onUpdateProfile(stats.playerName, avatar, true) },
                        )
                    }

                    if (avatarCategoryFilter == AvatarCategoryFilter.ALL || avatarCategoryFilter == AvatarCategoryFilter.GAMES) {
                        AvatarSectionHeader(
                            title = tr("قهرمانان بازی‌های معروف (${formatNum(gameAvatars.size)})", "Famous Game Heroes (${formatNum(gameAvatars.size)})"),
                            icon = Icons.Rounded.SportsEsports,
                            accent = LapisBlue,
                        )
                        Avatar3DGrid(
                            avatars = gameAvatars,
                            selectedAvatar = if (hasActivePhoto) null else stats.avatar,
                            tileWidth = 88.dp,
                            badgeSize = 58.dp,
                            onSelect = { avatar -> onUpdateProfile(stats.playerName, avatar, true) },
                        )
                    }

                    if (avatarCategoryFilter == AvatarCategoryFilter.ALL || avatarCategoryFilter == AvatarCategoryFilter.CLASSIC) {
                        AvatarSectionHeader(
                            title = tr("نشان‌های کلاسیک سه‌بعدی (${formatNum(classicAvatars.size)})", "3D Classic Crests (${formatNum(classicAvatars.size)})"),
                            icon = Icons.Rounded.MilitaryTech,
                            accent = RoyalGold,
                        )
                        Avatar3DGrid(
                            avatars = classicAvatars,
                            selectedAvatar = if (hasActivePhoto) null else stats.avatar,
                            tileWidth = 88.dp,
                            badgeSize = 54.dp,
                            onSelect = { avatar -> onUpdateProfile(stats.playerName, avatar, true) },
                        )
                    }
                }
            }

            Text(
                text = tr("عملکرد و امتیازات کلی", "Overall Performance"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
            )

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

            // 100 Achievements & Google Play Games Card
            Card(
                onClick = onOpenAchievements,
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("profile_achievements_button"),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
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
                                    modifier = Modifier.size(25.dp),
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = tr("تالار ۱۰۰ اچیومنت و پلی گیمز", "100 Achievements & Play Games"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = tr(
                                    "${formatNum(achievementsUnlockedCount)} از ${formatNum(achievementsTotalCount)} دستاورد باز شده",
                                    "${formatNum(achievementsUnlockedCount)} of ${formatNum(achievementsTotalCount)} milestones unlocked",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (isPlayGamesConnected) ScoreTenGreenBg else MaterialTheme.colorScheme.surfaceVariant,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SportsEsports,
                                    contentDescription = null,
                                    tint = if (isPlayGamesConnected) ScoreTenGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = if (isPlayGamesConnected) tr("متصل", "Connected") else tr("مشاهده", "Open"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPlayGamesConnected) ScoreTenGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    val target = achievementsTotalCount.coerceAtLeast(1)
                    LinearProgressIndicator(
                        progress = { (achievementsUnlockedCount.toFloat() / target.toFloat()).coerceIn(0f, 1f) },
                        color = SaffronGold,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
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
                Text(
                    text = tr(
                        "${formatNum(unlockedCount)} از ${formatNum(HonorBadge.entries.size)} باز شده",
                        "${formatNum(unlockedCount)} of ${formatNum(HonorBadge.entries.size)} unlocked",
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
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

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(14.dp),
                ) {
                    LevelProgression.allTiers().forEach { tier ->
                        val reached = stats.totalWins >= tier.minWins
                        val isCurrent = tier.level == levelInfo.level
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                isCurrent -> MaterialTheme.colorScheme.primary
                                reached -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            },
                        ) {
                            Text(
                                text = tr(
                                    "سطح ${formatNum(tier.level)}: ${tier.localizedTitle(lang)} (${formatNum(tier.minWins)}+ برد)",
                                    "Lv.${formatNum(tier.level)}: ${tier.localizedTitle(lang)} (${formatNum(tier.minWins)}+ wins)",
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

    if (showEditDialog) {
        EditProfileDialog(
            initialName = stats.playerName,
            initialAvatar = stats.avatar,
            initialGender = stats.gender,
            initialBirthDateJalali = stats.birthDateJalali,
            initialAgeYears = stats.effectiveAgeYears,
            onDismiss = { showEditDialog = false },
            onSave = { name, avatar, clearPhoto, gender, birthJalali, ageYears ->
                onUpdateProfile(name, avatar, clearPhoto)
                onUpdateDemographics(gender, birthJalali, ageYears)
                showEditDialog = false
            },
        )
    }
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

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, PersianTeal.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_demographics_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PersianTeal.copy(alpha = 0.14f),
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Wc,
                            contentDescription = null,
                            tint = PersianTeal,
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
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (unlocked) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            },
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (unlocked) SaffronGold.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
        ),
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditProfileDialog(
    initialName: String,
    initialAvatar: PlayerAvatar,
    initialGender: PlayerGender,
    initialBirthDateJalali: String,
    initialAgeYears: Int?,
    onDismiss: () -> Unit,
    onSave: (String, PlayerAvatar, Boolean, PlayerGender, String, Int?) -> Unit,
) {
    val lang = currentAppLanguage()
    val todayJalali = remember { PersianCalendarHelper.todayJalali() }
    var nameInput by remember { mutableStateOf(initialName) }
    var selectedAvatar by remember { mutableStateOf(initialAvatar) }
    var selectedGender by remember { mutableStateOf(initialGender) }
    var birthInput by remember { mutableStateOf(initialBirthDateJalali) }
    var ageInput by remember { mutableStateOf(initialAgeYears?.toString().orEmpty()) }
    var avatarChanged by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf(AvatarCategoryFilter.ALL) }

    val parsedJalali = remember(birthInput) { PersianCalendarHelper.parseJalaliDate(birthInput) }
    val convertedGreg = remember(birthInput) {
        if (parsedJalali == null) {
            PersianCalendarHelper.parseGregorianDate(birthInput)?.let { (y, m, d) ->
                PersianCalendarHelper.gregorianToJalali(y, m, d)
            }
        } else {
            null
        }
    }
    LaunchedEffect(parsedJalali, convertedGreg) {
        val activeDate = parsedJalali ?: convertedGreg
        if (activeDate != null) {
            ageInput = PersianCalendarHelper.calculateAgeYears(activeDate, todayJalali).toString()
        }
    }

    val humanAvatars = remember { PlayerAvatar.entries.filter { it.isHumanCharacter } }
    val gameAvatars = remember { PlayerAvatar.entries.filter { it.isGameCharacter } }
    val classicAvatars = remember { PlayerAvatar.entries.filter { !it.isHumanCharacter && !it.isGameCharacter } }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("ویرایش پروفایل و مشخصات", "Edit Profile & Personal Info")) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { if (it.length <= 24) nameInput = it },
                    label = { Text(tr("نام بازیکن", "Player Name")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_name_input"),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PlayerGender.entries.forEach { g ->
                        FilterChip(
                            selected = selectedGender == g,
                            onClick = { selectedGender = g },
                            label = { Text(g.title(lang), style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = birthInput,
                        onValueChange = { birthInput = PersianCalendarHelper.normalizeDigitsToLatin(it).take(12) },
                        label = { Text(tr("تولد شمسی", "Birth (Jalali)")) },
                        placeholder = { Text("1375/06/15") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.4f),
                    )
                    OutlinedTextField(
                        value = ageInput,
                        onValueChange = {
                            if (parsedJalali == null && convertedGreg == null) {
                                ageInput = PersianCalendarHelper.normalizeDigitsToLatin(it).filter(Char::isDigit).take(3)
                            }
                        },
                        readOnly = parsedJalali != null || convertedGreg != null,
                        label = { Text(tr("سن", "Age")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(0.75f),
                    )
                }
                AvatarFilterRow(
                    selected = filter,
                    onSelect = { filter = it },
                    humanCount = humanAvatars.size,
                    gameCount = gameAvatars.size,
                    classicCount = classicAvatars.size,
                )
                if (filter == AvatarCategoryFilter.ALL || filter == AvatarCategoryFilter.HUMAN) {
                    AvatarSectionHeader(
                        title = tr("چهره‌های سه‌بعدی:", "3D Portraits:"),
                        icon = Icons.Rounded.Face,
                        accent = PersianTeal,
                    )
                    Avatar3DGrid(
                        avatars = humanAvatars,
                        selectedAvatar = selectedAvatar,
                        tileWidth = 76.dp,
                        badgeSize = 46.dp,
                        onSelect = {
                            selectedAvatar = it
                            avatarChanged = true
                        },
                        useTestTags = false,
                    )
                }
                if (filter == AvatarCategoryFilter.ALL || filter == AvatarCategoryFilter.GAMES) {
                    AvatarSectionHeader(
                        title = tr("قهرمانان بازی‌ها:", "Game Heroes:"),
                        icon = Icons.Rounded.SportsEsports,
                        accent = LapisBlue,
                    )
                    Avatar3DGrid(
                        avatars = gameAvatars,
                        selectedAvatar = selectedAvatar,
                        tileWidth = 76.dp,
                        badgeSize = 46.dp,
                        onSelect = {
                            selectedAvatar = it
                            avatarChanged = true
                        },
                        useTestTags = false,
                    )
                }
                if (filter == AvatarCategoryFilter.ALL || filter == AvatarCategoryFilter.CLASSIC) {
                    AvatarSectionHeader(
                        title = tr("نشان‌های سه‌بعدی:", "3D Crests:"),
                        icon = Icons.Rounded.MilitaryTech,
                        accent = RoyalGold,
                    )
                    Avatar3DGrid(
                        avatars = classicAvatars,
                        selectedAvatar = selectedAvatar,
                        tileWidth = 76.dp,
                        badgeSize = 44.dp,
                        onSelect = {
                            selectedAvatar = it
                            avatarChanged = true
                        },
                        useTestTags = false,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val resolvedBirth = (parsedJalali ?: convertedGreg)?.toCanonicalString() ?: ""
                    val resolvedAge = if (resolvedBirth.isNotBlank()) {
                        PersianCalendarHelper.calculateAgeFromJalaliString(resolvedBirth, todayJalali)
                    } else {
                        ageInput.toIntOrNull()?.takeIf { it in 1..120 }
                    }
                    onSave(nameInput, selectedAvatar, avatarChanged, selectedGender, resolvedBirth, resolvedAge)
                },
                modifier = Modifier.testTag("save_profile_button"),
            ) {
                Text(tr("ذخیره", "Save"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("انصراف", "Cancel"))
            }
        },
    )
}
