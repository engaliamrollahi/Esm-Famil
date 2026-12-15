package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.ai.AiTtsController
import com.example.ai.GeminiTextAssistUiState
import com.example.ai.rememberAiTtsController
import com.example.model.AppLanguage
import com.example.model.ChangelogBatch
import com.example.model.PromoCodeRedeemResult
import com.example.model.ReleaseHistoryCatalog
import com.example.ui.components.AboutQuizQuickActionsGrid
import com.example.ui.components.AiReadAloudButton
import com.example.ui.components.AutoReadAloudEffect
import com.example.ui.components.Game3DSurfaceCard
import com.example.ui.components.QuizStyleFaqDialog
import com.example.ui.components.QuizStylePromoGiftDialog
import com.example.ui.components.QuizStyleRulesDialog
import com.example.ui.components.SectionCrownHeader
import com.example.ui.components.SectionInfoBadgeButton
import com.example.ui.components.bouncyPressScale
import com.example.ui.components.cardFilterChipColors
import com.example.ui.components.cardInnerSurfaceColor
import com.example.ui.components.cardSurfaceAccent
import com.example.ui.localization.currentAiBrand
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.formatDigits
import com.example.ui.localization.formatNum
import com.example.ui.localization.tr
import com.example.ui.theme.EmeraldPlay
import com.example.ui.theme.LapisBlue
import com.example.ui.theme.PersianTeal
import com.example.ui.theme.PersianTealDark
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldLip
import com.example.ui.theme.RoyalGoldTop
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.ScoreTenGreen
import com.example.ui.theme.ScoreZeroRed
import com.example.ui.theme.TerracottaRose
import com.example.games.PlayInAppUpdateState
import com.example.games.PlayInAppUpdateStatus
import com.example.viewmodel.GitHubReleaseCheckState
import kotlinx.coroutines.delay

private const val DEVELOPER_TELEGRAM_ID = "@EngAliAmr"
private const val DEVELOPER_TELEGRAM_URL = "https://t.me/EngAliAmr"
private const val DEVELOPER_WEBSITE_DISPLAY = "engaliamrollahi.github.io"
private const val DEVELOPER_WEBSITE_URL = "https://engaliamrollahi.github.io"
private const val DEVELOPER_GITHUB_DISPLAY = "github.com/EngAliAmr"
private const val DEVELOPER_GITHUB_URL = "https://github.com/EngAliAmr"
private const val GITHUB_RELEASES_URL = "https://github.com/engaliamrollahi/Esm-Famil/releases"
private const val COFFEETE_SUPPORT_URL = "https://www.coffeete.ir/EngAliAmrollahi"
private const val COFFEETE_DISPLAY_HANDLE = "coffeete.ir/EngAliAmrollahi"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutScreen(
    modifier: Modifier = Modifier,
    onShowMessage: (String) -> Unit = {},
    aboutFeaturesAiState: GeminiTextAssistUiState = GeminiTextAssistUiState.Idle,
    aboutChangelogAiState: GeminiTextAssistUiState = GeminiTextAssistUiState.Idle,
    aboutChangelogBatchAiStates: Map<String, GeminiTextAssistUiState> = emptyMap(),
    aboutPrivacyAiState: GeminiTextAssistUiState = GeminiTextAssistUiState.Idle,
    onSummarizeFeaturesWithGemini: () -> Unit = {},
    onClearFeaturesAi: () -> Unit = {},
    onSummarizeChangelogWithGemini: () -> Unit = {},
    onPredictNextVersionWithGemini: () -> Unit = {},
    onClearChangelogAi: () -> Unit = {},
    onSummarizeChangelogBatchWithAi: (ChangelogBatch) -> Unit = {},
    onClearChangelogBatchAi: (String) -> Unit = {},
    onSummarizePrivacyWithGemini: () -> Unit = {},
    onClearPrivacyAi: () -> Unit = {},
    onOpenDailyPromo: () -> Unit = {},
    onRewardSupportAd: () -> Unit = {},
    redeemedPromoCodes: Set<String> = emptySet(),
    promoRedeemState: PromoCodeRedeemResult? = null,
    onRedeemPromoCode: (String) -> Unit = {},
    onClearPromoRedeemState: () -> Unit = {},
    gitHubReleaseCheckState: GitHubReleaseCheckState = GitHubReleaseCheckState.Idle,
    onCheckGitHubRelease: () -> Unit = {},
    onAutoCheckGitHubRelease: () -> Unit = {},
    playInAppUpdateState: PlayInAppUpdateState = PlayInAppUpdateState(),
    onCheckPlayUpdate: () -> Unit = {},
    onStartPlayDeltaUpdate: (fallbackOpenStore: () -> Unit) -> Unit = { it() },
    onCompletePlayUpdate: () -> Unit = {},
    ttsController: AiTtsController? = null,
) {
    val scrollState = rememberScrollState()
    val lang = currentAppLanguage()
    val aiBrand = currentAiBrand()
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val clipboard = LocalClipboardManager.current
    val effectiveTts = ttsController ?: rememberAiTtsController()

    val versionDisplay = formatDigits(BuildConfig.VERSION_NAME, lang)
    var featuresExpanded by rememberSaveable { mutableStateOf(false) }
    var changelogExpanded by rememberSaveable { mutableStateOf(false) }
    var permissionsExpanded by rememberSaveable { mutableStateOf(false) }
    var newestFirst by rememberSaveable { mutableStateOf(true) }
    var expandedChangelogBatchKeys by rememberSaveable { mutableStateOf(emptySet<String>()) }
    var showRulesDialog by rememberSaveable { mutableStateOf(false) }
    var showGiftCodeDialog by rememberSaveable { mutableStateOf(false) }
    var showFaqDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (gitHubReleaseCheckState is GitHubReleaseCheckState.Idle) {
            onAutoCheckGitHubRelease()
        }
    }

    val allChangelog = ReleaseHistoryCatalog.entries
    val changelogBatches = remember(newestFirst) {
        ReleaseHistoryCatalog.groupedBatches(batchSize = 10, newestFirst = newestFirst)
    }

    val googlePlayUrl = remember {
        "https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}"
    }
    val googlePlayReviewWebUrl = remember {
        "https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}&showAllReviews=true"
    }
    val cafeBazaarWebUrl = remember {
        "https://cafebazaar.ir/app/${BuildConfig.APPLICATION_ID}"
    }
    val cafeBazaarMarketUri = remember {
        "bazaar://details?id=${BuildConfig.APPLICATION_ID}"
    }

    fun openExternalLink(url: String, fallbackMarketUri: String? = null) {
        val opened = runCatching {
            if (fallbackMarketUri != null) {
                val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse(fallbackMarketUri)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(marketIntent)
            } else {
                uriHandler.openUri(url)
            }
            true
        }.getOrElse {
            runCatching {
                uriHandler.openUri(url)
                true
            }.getOrDefault(false)
        }
        if (!opened) {
            clipboard.setText(AnnotatedString(url))
            onShowMessage(
                tr(
                    lang,
                    "لینک در حافظه کپی شد: $url",
                    "Link copied to clipboard: $url",
                ),
            )
        }
    }

    fun openGooglePlayReview() {
        val playStoreReviewIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("market://details?id=${BuildConfig.APPLICATION_ID}&showAllReviews=true"),
        ).apply {
            setPackage("com.android.vending")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val openedPlayStore = runCatching {
            context.startActivity(playStoreReviewIntent)
            true
        }.getOrElse {
            val genericMarketIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("market://details?id=${BuildConfig.APPLICATION_ID}"),
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching {
                context.startActivity(genericMarketIntent)
                true
            }.getOrDefault(false)
        }
        if (!openedPlayStore) {
            val openedWeb = runCatching {
                uriHandler.openUri(googlePlayReviewWebUrl)
                true
            }.getOrDefault(false)
            if (!openedWeb) {
                clipboard.setText(AnnotatedString(googlePlayReviewWebUrl))
                onShowMessage(
                    tr(
                        lang,
                        "لینک ثبت نظر گوگل‌پلی کپی شد: $googlePlayReviewWebUrl",
                        "Google Play review link copied: $googlePlayReviewWebUrl",
                    ),
                )
            }
        }
    }

    fun copyWithNotice(textToCopy: String, successFa: String, successEn: String) {
        clipboard.setText(AnnotatedString(textToCopy))
        onShowMessage(tr(lang, successFa, successEn))
    }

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
                .testTag("about_screen"),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top Royal Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = RoyalNavy,
                    border = BorderStroke(1.2.dp, RoyalGold.copy(alpha = 0.65f)),
                    modifier = Modifier.size(46.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = RoyalGoldTop,
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("درباره برنامه و سازنده", "About App & Creator"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = tr("معرفی دفترچه اسم فامیل، امکانات، قوانین، پرسش و ارتباط مستقیم", "Esm Famil Notebook, highlights, FAQ, rules & official channels"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                SectionInfoBadgeButton(
                    infoTitle = tr("درباره بخش پشت‌صحنه", "About & Behind the Scenes"),
                    infoBody = tr(
                        "در این تب می‌توانید سازنده برنامه را بشناسید، کد جایزه وارد کنید، قوانین و سوالات متداول را بخوانید، فهرست امکانات و تاریخچه همه نسخه‌ها را ببینید و وضعیت بروزرسانی گوگل‌پلی، بازار و گیت‌هاب را بررسی کنید.",
                        "Here you can meet the creator, redeem gift codes, read Rules & FAQ, inspect all features and version history, and check updates across Google Play, Cafe Bazaar & GitHub.",
                    ),
                    extraHighlights = listOf(
                        tr("دکمه‌های دایره‌ای آبی (i) در گوشه تمام کارت‌ها توضیح سریع آن بخش را نمایش می‌دهند.", "Blue circular (i) icons on every section explain what each control or card does."),
                    ),
                    testTagName = "about_header_info_btn",
                )
            }

            // Developer Showcase Card + Direct Telegram ID Badge
            Game3DSurfaceCard(
                cornerRadius = 26.dp,
                borderColor = RoyalGold.copy(alpha = 0.65f),
                contentPadding = 0.dp,
                infoTitle = tr("معرفی سازنده و ارتباط مستقیم", "Creator Profile & Direct Contact"),
                infoBody = tr(
                    "کارت معرفی طراح و برنامه‌نویس «دفترچه اسم فامیل» (علی امراللهی) به همراه شماره نسخه فعلی و لینک مستقیم و کپی تلگرام و وب‌سایت رسمی.",
                    "Designer & developer card for Ali Amrollahi with active version badge plus direct Telegram & website copy/open actions.",
                ),
                infoTestTag = "about_showcase_info_btn",
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(142.dp)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(RoyalNavy, PersianTealDark)
                                )
                            )
                            .drawBehind {
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.08f),
                                    radius = size.minDimension * 0.65f,
                                    center = Offset(x = size.width * 0.14f, y = size.height * 0.25f),
                                )
                                drawCircle(
                                    color = SaffronGold.copy(alpha = 0.16f),
                                    radius = size.minDimension * 0.45f,
                                    center = Offset(x = size.width * 0.88f, y = size.height * 0.78f),
                                )
                            }
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 26.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoStories,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.92f),
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = tr("دفترچه اسم فامیل", "Esm Famil Notebook"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = SaffronGold,
                            ) {
                                Text(
                                    text = tr("نسخه $versionDisplay", "v$versionDisplay"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset(y = (-58).dp)
                            .size(124.dp)
                            .shadow(elevation = 10.dp, shape = CircleShape)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .border(width = 3.5.dp, color = SaffronGold, shape = CircleShape)
                            .padding(4.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_developer_ali),
                            contentDescription = tr(
                                "تصویر علی امراللهی، طراح و توسعه‌دهنده",
                                "Portrait of Ali Amrollahi, Designer & Developer",
                            ),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .testTag("about_developer_photo"),
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .offset(y = (-42).dp)
                            .padding(horizontal = 20.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = tr("علی امراللهی", "Ali Amrollahi"),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.testTag("about_developer_name"),
                            )
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = tr("سازنده برنامه", "App Creator"),
                                tint = SaffronGold,
                                modifier = Modifier.size(22.dp),
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Code,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = tr("طراح و توسعه‌دهنده اندروید", "Android Designer & Developer"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = tr(
                                "این برنامه با عشق به فرهنگ و بازی‌های اصیل ایرانی توسط علی امراللهی طراحی و ساخته شده است تا تجربه‌ای مدرن، سریع و دلنشین از بازی خاطره‌انگیز «اسم فامیل» را در جمع خانواده و دوستان رقم بزند.",
                                "Crafted with love for classic Persian wordplay by Ali Amrollahi, bringing a fast, modern, and joyful Esm Famil experience to friends and families everywhere.",
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        // Telegram Direct ID Card inside About Developer Section
                        TelegramHandleBanner(
                            handle = DEVELOPER_TELEGRAM_ID,
                            onOpenTelegram = { openExternalLink(DEVELOPER_TELEGRAM_URL) },
                            onCopyTelegram = {
                                copyWithNotice(
                                    textToCopy = DEVELOPER_TELEGRAM_ID,
                                    successFa = "آیدی تلگرام $DEVELOPER_TELEGRAM_ID کپی شد.",
                                    successEn = "Telegram ID $DEVELOPER_TELEGRAM_ID copied.",
                                )
                            },
                        )

                        // Developer Portfolio Website Banner below Telegram
                        DeveloperWebsiteBanner(
                            displayUrl = DEVELOPER_WEBSITE_DISPLAY,
                            onOpenWebsite = { openExternalLink(DEVELOPER_WEBSITE_URL) },
                            onCopyWebsite = {
                                copyWithNotice(
                                    textToCopy = DEVELOPER_WEBSITE_URL,
                                    successFa = "آدرس وب‌سایت کپی شد.",
                                    successEn = "Website URL copied.",
                                )
                            },
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                        modifier = Modifier
                            .offset(y = (-24).dp)
                            .padding(horizontal = 20.dp),
                    )
                    // Support Developer Section: CoffeeTe Café Card + Promo Showcase
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset(y = (-12).dp)
                            .padding(horizontal = 16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = tr("حمایت مالی از توسعه‌دهنده", "Support Developer"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            SectionInfoBadgeButton(
                                infoTitle = tr("حمایت مالی و پاداش روزانه", "Support & Daily Rewards"),
                                infoBody = tr(
                                    "با زدن کارت کافه‌تی می‌توانید از ادامه توسعه برنامه حمایت کنید، یا از بخش پاداش روزانه سکه رایگان بگیرید (بدون نمایش تبلیغ اجباری).",
                                    "Use CoffeeTe to support app development or claim your daily bonus coin pack without forced ads.",
                                ),
                                testTagName = "about_support_info_btn",
                                badgeSize = 22.dp,
                            )
                        }
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val sideBySide = maxWidth >= 280.dp
                            if (sideBySide) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Min),
                                ) {
                                    CoffeeTeSupportCard(
                                        displayUrl = COFFEETE_DISPLAY_HANDLE,
                                        compact = true,
                                        onClick = { openExternalLink(COFFEETE_SUPPORT_URL) },
                                        modifier = Modifier
                                            .weight(1.45f)
                                            .fillMaxHeight(),
                                    )
                                    CreatorPromoShowcaseTile(
                                        onClick = { onOpenDailyPromo() },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                    )
                                }
                            } else {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    CoffeeTeSupportCard(
                                        displayUrl = COFFEETE_DISPLAY_HANDLE,
                                        compact = false,
                                        onClick = { openExternalLink(COFFEETE_SUPPORT_URL) },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    CreatorPromoShowcaseTile(
                                        onClick = { onOpenDailyPromo() },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quiz-of-Kings-inspired Quick Actions: Rules, Gift Code & FAQ
            AboutQuizQuickActionsGrid(
                language = lang,
                onOpenRules = { showRulesDialog = true },
                onOpenGiftCode = {
                    onClearPromoRedeemState()
                    showGiftCodeDialog = true
                },
                onOpenFaq = { showFaqDialog = true },
            )

            // Accordion 1: App Highlights & Features (Collapsible Dropdown Menu - 18 Highlights)
            ExpandableSectionCard(
                title = tr("ویژگی‌ها و امکانات برنامه", "App Features & Highlights"),
                subtitle = if (featuresExpanded) {
                    tr("برای بستن لمس کنید", "Tap to collapse")
                } else {
                    tr("برای مشاهده قابلیت‌ها لمس کنید • ۱۸ ویژگی شاخص", "Tap to expand • 18 key highlights")
                },
                badgeText = formatNum(18),
                icon = Icons.Rounded.AutoAwesome,
                accentColor = PersianTeal,
                expanded = featuresExpanded,
                onToggle = { featuresExpanded = !featuresExpanded },
                toggleTestTag = "about_features_toggle",
                cardTestTag = "about_features_card",
                infoTitle = tr("فهرست کامل قابلیت‌های برنامه", "Complete App Capabilities"),
                infoBody = tr(
                    "در این بخش ۱۸ قابلیت اصلی بازی از جمله ۲۰ دسته‌بندی، هوش مصنوعی Gemini و ChatGPT، موسیقی و افکت، داوری، اقتصاد بازی، اشتراک‌گذاری ایمن و معماری چندزبانه مرور شده‌اند. می‌توانید با دکمه AI خلاصه هوشمند بگیرید.",
                    "Browse 18 core capabilities across gameplay, AI judging/coaching, music & SFX controls, achievements, safe sharing, and polyglot multi-language architecture, or tap AI for a smart summary.",
                ),
                infoTestTag = "about_features_info_btn",
                headerAction = {
                    val isBusy = aboutFeaturesAiState is GeminiTextAssistUiState.Loading ||
                        aboutFeaturesAiState is GeminiTextAssistUiState.Streaming
                    GeminiAiLogoBadge(
                        label = "AI",
                        busy = isBusy,
                        testTagName = "about_features_header_ai_btn",
                        onClick = {
                            featuresExpanded = true
                            onSummarizeFeaturesWithGemini()
                        },
                    )
                },
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 6.dp),
                ) {
                    val isFeaturesBusy = aboutFeaturesAiState is GeminiTextAssistUiState.Loading ||
                        aboutFeaturesAiState is GeminiTextAssistUiState.Streaming
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = tr("خلاصه هوشمند ویژگی‌ها با $aiBrand:", "$aiBrand quick summary:"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        GeminiAiLogoBadge(
                            label = tr("AI • خلاصه ویژگی‌ها", "AI • Summarize"),
                            busy = isFeaturesBusy,
                            testTagName = "about_features_ai_summarize_btn",
                            onClick = onSummarizeFeaturesWithGemini,
                        )
                    }
                    AboutGeminiOutputBox(
                        state = aboutFeaturesAiState,
                        utteranceId = "about_features_ai",
                        testTagPrefix = "about_features_ai",
                        onRetry = onSummarizeFeaturesWithGemini,
                        onClear = onClearFeaturesAi,
                        ttsController = effectiveTts,
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.Spellcheck,
                        accent = PersianTeal,
                        title = tr("۱. پوشش کامل ۲۰ دسته‌بندی و ۳۲ حرف الفبا", "1. 20 Rich Categories & 32 Letters"),
                        subtitle = tr(
                            "از اسم، فامیل، غذا و شهر تا مشاهیر، ورزش، فیلم ایرانی و انیمیشن با کتابخانه تقلب فارسی، انگلیسی و فینگلیش.",
                            "From names, food & cities to celebrities, sports & cinema, paired with Persian, English & Finglish word banks.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.Bolt,
                        accent = LapisBlue,
                        title = tr("۲. هفت سبک بازی از کلاسیک تا چلنجر دوحرفی", "2. 7 Variants: Classic to Challenger"),
                        subtitle = tr(
                            "کلاسیک، هیبرید، چلنجر (حضور اجباری هر دو حرف در کلمه)، توربو ۱ دقیقه‌ای، وارانه، فینگلیش و انگلیسی.",
                            "Play Classic, Hybrid, Challenger (both letters required anywhere), Turbo 60s, Reverse, Finglish & English.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.SmartToy,
                        accent = EmeraldPlay,
                        title = tr("۳. رقابت ۴ سطحه (تا شکست‌ناپذیر آنلاین) + شبکه ۱۲ نفره", "3. 4-Tier AI (Incl. Unbeatable Online) & 12-Player LAN"),
                        subtitle = tr(
                            "ربات هوشمند ۴ سطحه تا مود شکست‌ناپذیر آنلاین Gemini/ChatGPT با تنظیم سرعت و هوش، شبکه محلی وای‌فای و بلوتوث و آنلاین ابری.",
                            "4-tier AI up to Online Unbeatable Gemini/ChatGPT with Smartness & Speed sliders, plus 12-player Wi-Fi/BT LAN and Cloud rooms.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.Gavel,
                        accent = RoyalGold,
                        title = tr("۴. داوری هوشمند Gemini و ChatGPT و انتخاب داور", "4. Gemini & ChatGPT AI Referee"),
                        subtitle = tr(
                            "انتخاب داور خودکار یا دستی پیش از شروع به همراه بررسی کلمات غیرمتعارف با Gemini یا ChatGPT.",
                            "Choose Auto or Player Referee before matches and verify uncommon answers with Gemini or ChatGPT.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.AutoAwesome,
                        accent = PersianTeal,
                        title = tr("۵. همیار زنده بازی تک‌نفره و کلمه‌ساز هوشمند", "5. Live Solo Companion & Word Finder AI"),
                        subtitle = tr(
                            "پیشنهاد ایده لحظه‌ای در وسط بازی تک‌نفره و یافتن کلمات + ترفند در بخش تقلب با موتور هوش مصنوعی منتخب شما.",
                            "Real-time solo round helper for blank categories plus AI word finder & coaching tips in the Word Bank.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.Psychology,
                        accent = LapisBlue,
                        title = tr("۶. دستیار راهنما، مبدل دوزبانه و استودیو AI", "6. Guide Q&A, Bilingual Converter & AI Studio"),
                        subtitle = tr(
                            "انتخاب بین Gemini و ChatGPT با مدل و لحن دلخواه، مبدل فارسی ⇄ انگلیسی با پشتیبان هوش مصنوعی و مشاور تنظیمات.",
                            "Switch between Gemini and ChatGPT models & tones in Settings with Guide Q&A and AI-assisted Persian⇄English converter.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        accent = TerracottaRose,
                        title = tr("۷. گوینده صوتی داخلی (فارسی و لهجه‌های انگلیسی)", "7. Built-in Cloud AI Voice Studio (FA & EN Accents)"),
                        subtitle = tr(
                            "روخوانی کامل تمام خط‌های پاسخ هوش مصنوعی بدون نیاز به TTS گوشی با صدای زن/مرد، تنظیم سرعت و مکث بین خط‌ها.",
                            "Full multi-line AI read-aloud without phone TTS required, featuring Female/Male voices, speed & line-pause controls.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.Analytics,
                        accent = EmeraldPlay,
                        title = tr("۸. کارنامه دقیق، نمره‌دهی و تحلیل ۳۲ حرف", "8. Pro Report Card & 32-Letter Analytics"),
                        subtitle = tr(
                            "تحلیل برد، تساوی و باخت، میانگین سرعت تایپ (ثانیه/کلمه)، زمان هر دور و درصد تسلط بر تمام ۳۲ حرف الفبا.",
                            "Detailed W/D/L telemetry, words-per-minute speed, round timing & mastery % across all 32 Persian letters.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.MonetizationOn,
                        accent = SaffronGold,
                        title = tr("۹. سیستم سکه طلا و پاداش پیشرفت", "9. Gold Coins Economy & Milestones"),
                        subtitle = tr(
                            "۱۰۰ سکه برای برد، ۵۰ تساوی، ۱۰ باخت، ۱ سکه به ازای هر امتیاز بازی و پاداش سکه پلکانی برای اچیومنت‌ها.",
                            "Earn 100 coins per win, 50 draw, 10 loss, 1 coin per point scored plus difficulty-scaled Achievement bonuses.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.LocalCafe,
                        accent = Color(0xFFF57C00),
                        title = tr("۱۰. سیستم انرژی قهوه با بازیابی افزایشی", "10. Progressive Coffee Energy & 15-Boost"),
                        subtitle = tr(
                            "تایمر بازیابی افزایشی (۱، ۳، ۵... دقیقه تا ۱۰)، قهوه خوردم (+۱ انرژی با ۱۰ سکه) و انرژی‌زا (+۱۵ انرژی نارنجی با ۱۰۰ سکه).",
                            "Progressive recovery timer (1, 3, 5... min up to 10), Coffee (+1 energy, 10 coins) and Energy Drink (15 energy orange bar, 100 coins).",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.EmojiEvents,
                        accent = TerracottaRose,
                        title = tr("۱۱. ۱۰۰ اچیومنت، نشان‌های افتخار و پلی گیمز", "11. 100 Achievements & Play Games Sync"),
                        subtitle = tr(
                            "۱۰۰ دستاورد طبقه‌بندی‌شده با پاداش سکه از آسان تا افسانه‌ای، ۸ نشان افتخار و همگام‌سازی Google Play Games.",
                            "100 tiered milestones with scaled coin payouts, 8 Honor Badges & Google Play Games cloud syncing.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.AccountCircle,
                        accent = LapisBlue,
                        title = tr("۱۲. آواتارهای سه‌بعدی، قهرمانان بازی و ورود گوگل", "12. 3D Portraits, Game Heroes & Google Auth"),
                        subtitle = tr(
                            "ورود با نام کاربری (+۹۸ پیامک/ایمیل تایید دومرحله‌ای) و گوگل، عکس گالری و کاراکترهای باکیفیت بازی‌ها.",
                            "Username + 2FA OTP & Google Sign-In, gallery photos, 3D portraits & crisp categorized game heroes.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.MusicNote,
                        accent = PersianTeal,
                        title = tr("۱۳. ۲۰+ آهنگ، ۸ بسته افکت و کنترل دقیق صدا", "13. 20+ Music Tracks, 8 SFX Packs & Volume Controls"),
                        subtitle = tr(
                            "موسیقی‌های سنتور، پیانو، جاز، لو-فای و آرکید همراه با اسلایدر مستقل ۰ تا ۱۰۰٪ موزیک و افکت، کلید بی‌صدا و پیش‌نمایش زنده.",
                            "20 royalty-free tracks across santur, piano, lofi, jazz & arcade plus 8 SFX packs, quick mute & 0–100% live volume sliders.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.Tune,
                        accent = SaffronGold,
                        title = tr("۱۴. ۱۱ پالت رنگی (پیش‌فرض لاجوردی شاهانه و نور ماه)، سرعت و باتری", "14. 11 Palettes (Royal Lapis & Moonlight Default), Turbo Speed & Battery Saver"),
                        subtitle = tr(
                            "پیکربندی پیش‌فرض استودیویی شامل پالت «لاجوردی شاهانه»، کارت‌های هم‌رنگ تم با گوشه نرم، فضای شب «نور ماه»، سرعت «توربو» و قوانین «بدون زمان / ۱ دور / تایید استاپ»؛ همراه با انتخاب‌گر رنگ دلخواه و ذخیره باتری.",
                            "Default studio preset featuring Royal Lapis Sapphire, Theme-Matched Pill-Soft cards, Night Moonlight atmosphere, Turbo speed, Unlimited/1-Round rules & Stop Confirmation—plus live custom color picker and Battery Saver.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.Public,
                        accent = EmeraldPlay,
                        title = tr("۱۵. چالش روزانه جهانی، بازی آفلاین و چراغ تقلب", "15. Daily Global Challenge & Offline Play"),
                        subtitle = tr(
                            "چالش روزانه ۵ دسته‌بندی با جدول رتبه‌بندی جهانی، کش آفلاین DataStore، جشن ۲۰/۲۰ و چراغ راهنمای دو مرحله‌ای.",
                            "Daily 5-category Global Leaderboard challenge, offline DataStore caching, 20/20 confetti & 2-stage clue bulb.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.Folder,
                        accent = RoyalGold,
                        title = tr("۱۶. اشتراک‌گذاری ایمن کافه‌بازار و گوگل‌پلی + حالت کاملاً منفعل", "16. Safe Bazaar & Play Sharing + Google Play Passive Mode"),
                        subtitle = tr(
                            "خروجی کامل همه CPUها (اندروید ۷ تا ۱۶) با ذخیره APK / XAPK / AAB و ZIP امن، تشخیص خودکار قفل Pairip گوگل‌پلی و نسخه کافه‌بازار، ارسال لینک مستقیم گیت‌هاب/بازار/پلی با سپر محافظ گوشی دوم، و حالت پیش‌فرض منفعل از بررسی‌های پس‌زمینه گوگل‌پلی.",
                            "Full All-CPU (Android 7–16) APK/XAPK/AAB & Safe ZIP export, automatic Pairip Play-lock & Cafe Bazaar detection, Share Protection Guard with 1-tap GitHub APK / Bazaar / Play links, and default Google Play Passive isolation mode.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.Info,
                        accent = LapisBlue,
                        title = tr("۱۷. راهنمای دایره‌ای (i) و یکدست‌سازی کادرهای تقلب، قوانین و سوالات متداول", "17. Corner (i) Info Guides & Unified Card Readability"),
                        subtitle = tr(
                            "دکمه‌های آبی دایره‌ای (i) در گوشه تمام کارت‌ها و بخش‌های کل برنامه، یکپارچگی رنگ کادر قوانین، کد جایزه و سوالات متداول و بازطراحی کادر فیلتر و دکمه‌های بخش تقلب با کنتراست واضح در تم نور ماه.",
                            "Circular sky-blue (i) guide buttons in every corner, unified dark-theme styling across Rules, Gift Code & FAQ, and upgraded Cheat Word Library card & button contrast on the Moonlight backdrop.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.Code,
                        accent = PersianTeal,
                        title = tr("۱۸. معماری چندزبانه ۵‌گانه (Kotlin • Java • JS • Python • C/C++)", "18. 5-Language Polyglot Core (Kotlin, Java, JS, Python, C/C++)"),
                        subtitle = tr(
                            "اجرای همزمان و آفلاین کاتلین، هسته جاوا ۱۱، موتور جاوا اسکریپت Rhino ES6، مفسر پایتون ۳ و بایندینگ C11/C++17 JNI (با تست و بنچمارک زنده در تنظیمات) کاملاً منطبق با قوانین گوگل‌پلی.",
                            "Offline Play-compliant execution combining Kotlin, Java 11 kernels, Rhino ES6 JavaScript, on-device Python 3 telemetry scripts & C11/C++17 JNI bindings with live benchmarks in Settings.",
                        ),
                    )
                }
            }

            // Accordion 2: Recent Changes & Changelog (Collapsible Dropdown Menu)
            ExpandableSectionCard(
                title = tr("تغییرات اخیر (نسخه ۱ تا $versionDisplay)", "Recent Changes (v1 – v$versionDisplay)"),
                subtitle = if (changelogExpanded) {
                    tr("تاریخچه کامل به‌روزرسانی‌ها با تاریخ • برای بستن لمس کنید", "Dated update history • Tap to collapse")
                } else {
                    tr("مشاهده تاریخچه نسخه‌های ۱ تا $versionDisplay با تاریخ", "Tap to view dated notes from v1 to v$versionDisplay")
                },
                badgeText = tr("ن $versionDisplay", "v$versionDisplay"),
                icon = Icons.Rounded.History,
                accentColor = RoyalGold,
                expanded = changelogExpanded,
                onToggle = { changelogExpanded = !changelogExpanded },
                toggleTestTag = "about_changelog_toggle",
                cardTestTag = "about_changelog_card",
                infoTitle = tr("تاریخچه تغییرات نسخه‌ها", "Version Release History"),
                infoBody = tr(
                    "فهرست کامل و تاریخ‌دار تمام نسخه‌ها از ۱.۰ تا $versionDisplay به همراه فیلتر دسته‌ای، جستجوی سریع و خلاصه‌ساز هوشمند AI.",
                    "Complete dated release notes from v1.0 to v$versionDisplay with batch chips, quick search, and an AI changelog summarizer.",
                ),
                infoTestTag = "about_changelog_info_btn",
                headerAction = {
                    val isBusy = aboutChangelogAiState is GeminiTextAssistUiState.Loading ||
                        aboutChangelogAiState is GeminiTextAssistUiState.Streaming
                    GeminiAiLogoBadge(
                        label = "AI",
                        busy = isBusy,
                        testTagName = "about_changelog_header_ai_btn",
                        onClick = {
                            changelogExpanded = true
                            onSummarizeChangelogWithGemini()
                        },
                    )
                },
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(top = 6.dp),
                ) {
                    val isChangelogBusy = aboutChangelogAiState is GeminiTextAssistUiState.Loading ||
                        aboutChangelogAiState is GeminiTextAssistUiState.Streaming
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        GeminiAiLogoBadge(
                            label = tr("AI • خلاصه کل تغییرات", "AI • Summarize Updates"),
                            busy = isChangelogBusy,
                            testTagName = "about_changelog_ai_summarize_btn",
                            onClick = onSummarizeChangelogWithGemini,
                        )
                        GeminiAiLogoBadge(
                            label = tr("AI • نسخه بعدی", "AI • Next Version"),
                            busy = isChangelogBusy,
                            accent = EmeraldPlay,
                            iconOverride = Icons.Rounded.Update,
                            testTagName = "about_changelog_ai_next_version_btn",
                            onClick = onPredictNextVersionWithGemini,
                        )
                    }
                    AboutGeminiOutputBox(
                        state = aboutChangelogAiState,
                        utteranceId = "about_changelog_ai",
                        testTagPrefix = "about_changelog_ai",
                        onRetry = onSummarizeChangelogWithGemini,
                        onClear = onClearChangelogAi,
                        ttsController = effectiveTts,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = tr(
                                "دسته‌بندی ۱۰بیلد (${formatNum(changelogBatches.size)} مجموعه):",
                                "Grouped in batches of 10 (${changelogBatches.size} groups):",
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        val latestVerNum = formatNum(allChangelog.last().version)
                        FilterChip(
                            selected = !newestFirst,
                            onClick = { newestFirst = !newestFirst },
                            colors = cardFilterChipColors(),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.SwapVert,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            label = {
                                Text(
                                    text = if (newestFirst) {
                                        tr("از $latestVerNum به ۱", "${allChangelog.last().version} → 1")
                                    } else {
                                        tr("از ۱ به $latestVerNum", "1 → ${allChangelog.last().version}")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            },
                            modifier = Modifier.testTag("changelog_sort_chip"),
                        )
                    }

                    val latestVersion = allChangelog.last().version
                    changelogBatches.forEach { batch ->
                        val isLatestBatch = latestVersion in batch.startVersion..batch.endVersion
                        val detailsExpanded = batch.key in expandedChangelogBatchKeys
                        val batchAiState = aboutChangelogBatchAiStates[batch.key] ?: GeminiTextAssistUiState.Idle
                        val isBatchAiBusy = batchAiState is GeminiTextAssistUiState.Loading ||
                            batchAiState is GeminiTextAssistUiState.Streaming
                        val visibleLapis = cardSurfaceAccent(LapisBlue)
                        val visibleTeal = cardSurfaceAccent(PersianTeal)
                        val batchRangeLabel = tr(
                            "بیلد ${formatNum(batch.startVersion)} تا ${formatNum(batch.endVersion)}",
                            "Builds ${batch.startVersion}–${batch.endVersion}",
                        )
                        val batchCountLabel = tr(
                            "${formatNum(batch.entries.size)} بیلد",
                            "${batch.entries.size} builds",
                        )

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isLatestBatch) {
                                cardInnerSurfaceColor(MaterialTheme.colorScheme.primary, 0.36f)
                            } else {
                                cardInnerSurfaceColor()
                            },
                            border = BorderStroke(
                                1.2.dp,
                                if (isLatestBatch) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.28f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("changelog_batch_${batch.key}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(9.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isLatestBatch) PersianTeal else SaffronGold.copy(alpha = 0.26f),
                                        ) {
                                            Text(
                                                text = batchRangeLabel,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (isLatestBatch) Color.White else MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = cardInnerSurfaceColor(),
                                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                                        ) {
                                            Text(
                                                text = batchCountLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = cardInnerSurfaceColor(),
                                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CalendarMonth,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(11.dp),
                                            )
                                            Text(
                                                text = batch.localizedDateSpan(lang),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = FontWeight.Medium,
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = tr(batch.briefSummaryFa, batch.briefSummaryEn),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Medium,
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    OutlinedButton(
                                        onClick = { onSummarizeChangelogBatchWithAi(batch) },
                                        enabled = !isBatchAiBusy,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.1.dp, visibleLapis.copy(alpha = 0.65f)),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("changelog_batch_ai_${batch.key}"),
                                    ) {
                                        if (isBatchAiBusy) {
                                            CircularProgressIndicator(
                                                strokeWidth = 2.dp,
                                                color = visibleLapis,
                                                modifier = Modifier.size(14.dp),
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                tint = visibleLapis,
                                                modifier = Modifier.size(15.dp),
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = tr("هوش مصنوعی خلاصه", "AI Summary"),
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                            fontWeight = FontWeight.Bold,
                                            color = visibleLapis,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            expandedChangelogBatchKeys = if (detailsExpanded) {
                                                expandedChangelogBatchKeys - batch.key
                                            } else {
                                                expandedChangelogBatchKeys + batch.key
                                            }
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(
                                            1.1.dp,
                                            if (detailsExpanded) visibleTeal else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                                        ),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("changelog_batch_details_${batch.key}"),
                                    ) {
                                        Icon(
                                            imageVector = if (detailsExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = if (detailsExpanded) visibleTeal else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = tr("جزئیات کامل", "Full Details"),
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                            fontWeight = FontWeight.Bold,
                                            color = if (detailsExpanded) visibleTeal else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }

                                AboutGeminiOutputBox(
                                    state = batchAiState,
                                    utteranceId = "about_changelog_batch_${batch.key}",
                                    testTagPrefix = "about_changelog_batch_ai_${batch.key}",
                                    onRetry = { onSummarizeChangelogBatchWithAi(batch) },
                                    onClear = { onClearChangelogBatchAi(batch.key) },
                                    ttsController = effectiveTts,
                                )

                                AnimatedVisibility(
                                    visible = detailsExpanded,
                                    enter = expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                                    exit = shrinkVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut(),
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(top = 4.dp),
                                    ) {
                                        batch.entries.forEach { entry ->
                                            val isLatestEntry = entry.version == latestVersion
                                            val entryDateText = entry.localizedDate(lang)
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (isLatestEntry) {
                                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                                } else {
                                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                                                },
                                                border = BorderStroke(
                                                    0.9.dp,
                                                    if (isLatestEntry) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("changelog_v${entry.version}"),
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(10.dp),
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                    verticalAlignment = Alignment.Top,
                                                ) {
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                                    ) {
                                                        Surface(
                                                            shape = RoundedCornerShape(8.dp),
                                                            color = if (isLatestEntry) PersianTeal else SaffronGold.copy(alpha = 0.22f),
                                                        ) {
                                                            Text(
                                                                text = tr("ن ${formatNum(entry.version)}", "v${entry.version}"),
                                                                style = MaterialTheme.typography.labelMedium,
                                                                fontWeight = FontWeight.Bold,
                                                                color = if (isLatestEntry) Color.White else MaterialTheme.colorScheme.onSurface,
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                            )
                                                        }
                                                        Text(
                                                            text = entryDateText,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            fontWeight = FontWeight.Medium,
                                                        )
                                                    }
                                                    Column(
                                                        modifier = Modifier.weight(1f),
                                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                                    ) {
                                                        Text(
                                                            text = tr(entry.titleFa, entry.titleEn),
                                                            style = MaterialTheme.typography.titleSmall,
                                                            fontWeight = FontWeight.Bold,
                                                        )
                                                        Text(
                                                            text = tr(entry.summaryFa, entry.summaryEn),
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Accordion 3: App Permissions & Transparent Usage Breakdown
            ExpandableSectionCard(
                title = tr("دسترسی‌ها و حریم خصوصی", "Permissions & Privacy"),
                subtitle = if (permissionsExpanded) {
                    tr("توضیح شفاف دسترسی‌های برنامه • برای بستن لمس کنید", "Transparent permission guide • Tap to collapse")
                } else {
                    tr("مشاهده فهرست دسترسی‌های گوشی و دلیل نیاز به هر کدام", "Tap to view all device permissions and why each is used")
                },
                badgeText = formatNum(7),
                icon = Icons.Rounded.Security,
                accentColor = LapisBlue,
                expanded = permissionsExpanded,
                onToggle = { permissionsExpanded = !permissionsExpanded },
                toggleTestTag = "about_permissions_toggle",
                cardTestTag = "about_permissions_card",
                infoTitle = tr("شفافیت دسترسی‌ها و حریم خصوصی", "Permissions & Privacy Transparency"),
                infoBody = tr(
                    "برنامه فقط مجوزهای ضروری برای ذخیره خروجی اشتراک‌گذاری، شبکه محلی وای‌فای/بلوتوث، بازی آنلاین و انتخاب یک عکس آواتار را درخواست می‌کند و هیچ داده موقعیت یا شخصی را ذخیره یا ارسال نمی‌کند.",
                    "Explains why each permission is requested (Downloads sharing, Wi-Fi/BT local play, online rooms, single photo picker) with zero hidden tracking.",
                ),
                infoTestTag = "about_permissions_info_btn",
                headerAction = {
                    val isBusy = aboutPrivacyAiState is GeminiTextAssistUiState.Loading ||
                        aboutPrivacyAiState is GeminiTextAssistUiState.Streaming
                    GeminiAiLogoBadge(
                        label = "AI",
                        busy = isBusy,
                        testTagName = "about_privacy_header_ai_btn",
                        onClick = {
                            permissionsExpanded = true
                            onSummarizePrivacyWithGemini()
                        },
                    )
                },
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(top = 6.dp),
                ) {
                    val isPrivacyBusy = aboutPrivacyAiState is GeminiTextAssistUiState.Loading ||
                        aboutPrivacyAiState is GeminiTextAssistUiState.Streaming
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = tr("خلاصه حریم خصوصی با $aiBrand:", "$aiBrand privacy brief:"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        GeminiAiLogoBadge(
                            label = tr("AI • خلاصه دسترسی‌ها", "AI • Summarize"),
                            busy = isPrivacyBusy,
                            testTagName = "about_privacy_ai_summarize_btn",
                            onClick = onSummarizePrivacyWithGemini,
                        )
                    }
                    AboutGeminiOutputBox(
                        state = aboutPrivacyAiState,
                        utteranceId = "about_privacy_ai",
                        testTagPrefix = "about_privacy_ai",
                        onRetry = onSummarizePrivacyWithGemini,
                        onClear = onClearPrivacyAi,
                        ttsController = effectiveTts,
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.Folder,
                        accent = RoyalGold,
                        title = tr("حافظه داخلی (پوشه دانلود)", "Internal Storage (Downloads)"),
                        subtitle = tr(
                            "برای ذخیره فایل بک‌آپ و خروجی نصبی برنامه (APK جامع، ZIP امن، XAPK و AAB) در پوشه دانلود، اشتراک‌گذاری مستقیم و نگهداری آفلاین پیشرفت بازی (بدون دسترسی نصب پنهان).",
                            "Used to save universal APK, Safe ZIP, XAPK, and AAB exports in Downloads, share directly, and keep offline progress (with zero hidden package-install permissions).",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.Public,
                        accent = PersianTeal,
                        title = tr("اینترنت و وضعیت شبکه", "Internet & Network State"),
                        subtitle = tr(
                            "برای بازی آنلاین ابری با دوستان، چالش روزانه جهانی، رده‌بندی، ورود با گوگل و هوش مصنوعی Gemini و ChatGPT.",
                            "Needed for Cloud Online rooms, Daily Global Leaderboard, Google Sign-In, and Gemini / ChatGPT AI features.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.Wifi,
                        accent = LapisBlue,
                        title = tr("وای‌فای و شبکه محلی (NSD)", "Wi-Fi & Local Network Discovery"),
                        subtitle = tr(
                            "برای پیدا کردن و اتصال مستقیم تا ۱۲ بازیکن روی یک وای‌فای یا هات‌اسپات مشترک بدون اینترنت.",
                            "Discovers and connects up to 12 players over the same Wi-Fi or hotspot without internet.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.Bluetooth,
                        accent = EmeraldPlay,
                        title = tr("بلوتوث (اتصال نزدیک)", "Bluetooth (Scan, Advertise & Connect)"),
                        subtitle = tr(
                            "برای میزبانی و پیوستن به بازی شبکه محلی از طریق بلوتوث بین گوشی‌های نزدیک.",
                            "Enables hosting and joining nearby Local Network games directly over Bluetooth.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.LocationOn,
                        accent = SaffronGold,
                        title = tr("موقعیت مکانی (فقط اندروید ۱۱ و پایین‌تر)", "Location (Android 11 & Below Only)"),
                        subtitle = tr(
                            "الزام سیستمی اندروید قدیمی صرفاً برای اسکن بلوتوث؛ هیچ موقعیت مکانی ذخیره یا ارسال نمی‌شود.",
                            "Required by older Android versions strictly to scan Bluetooth peers; no location data is stored or shared.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.PhotoLibrary,
                        accent = TerracottaRose,
                        title = tr("انتخاب‌گر امن تصویر (بدون دسترسی کامل گالری)", "Photo Picker (Profile Photo Only)"),
                        subtitle = tr(
                            "فقط برای انتخاب یک عکس دلخواه برای تصویر پروفایل شما در لابی، بدون دسترسی به سایر فایل‌های گالری.",
                            "Lets you choose a single avatar photo for multiplayer lobbies without broad gallery storage access.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.PrivacyTip,
                        accent = PersianTeal,
                        title = tr("اطلاعات اختیاری سن، تاریخ تولد و جنسیت (فقط برای دیالوگ‌ها)", "Optional Age, Birth Date & Gender (Dialogues Only)"),
                        subtitle = tr(
                            "حساب گوگل اجازه دریافت خودکار تاریخ تولد و جنسیت را نمی‌دهد و برنامه نیز چنین دسترسی حساسی از گوگل نمی‌خواهد. در صورت ثبت دستی تاریخ تولد شمسی، سن و جنسیت در پروفایل، این اطلاعات صرفاً برای لحن احترام‌آمیز و شخصی‌سازی دیالوگ‌ها، خوشامدگویی‌ها و پیام‌های برنامه استفاده می‌شود و هیچ‌گونه تأثیری بر گیم‌پلی، امتیازدهی، سطح هوش مصنوعی، انتخاب حروف یا داوری کلمات ندارد.",
                            "Google Sign-In does not request restricted birthday or gender permissions. If you optionally enter your Solar Hijri birth date, age, or gender in Profile, it is used strictly to personalize in-app greetings and conversational dialogues—with zero effect on gameplay, AI difficulty, scoring, letter selection, or word judging.",
                        ),
                    )
                }
            }

            // Bottom Section: Official App Links (Google Play, Cafe Bazaar & GitHub) with Star Rating + Update Check
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionCrownHeader(
                    title = tr("لینک‌های رسمی، امتیاز و بروزرسانی", "Official Links, Ratings & Updates"),
                    icon = Icons.Rounded.Public,
                    accentColor = RoyalGold,
                    infoTitle = tr("کانال‌های رسمی، امتیاز و بروزرسانی", "Official Channels & App Updates"),
                    infoBody = tr(
                        "از اینجا می‌توانید صفحه برنامه در گوگل‌پلی، کافه‌بازار یا گیت‌هاب را باز کنید، لینک‌ها را کپی نمایید، امتیاز ۵ ستاره بدهید و آپدیت‌های جدید یا آپدیت دلتای Play را بررسی کنید.",
                        "Open or copy official Google Play, Cafe Bazaar & GitHub links, leave a star rating, and check GitHub releases or Google Play In-App Delta updates.",
                    ),
                    infoTestTag = "about_links_info_btn",
                )
                Game3DSurfaceCard(
                    borderColor = RoyalGold.copy(alpha = 0.52f),
                    lipColor = RoyalGoldLip.copy(alpha = 0.28f),
                    infoTitle = tr("بررسی آپدیت، امتیاز و لینک فروشگاه‌ها", "Store Links, Stars & Delta Updates"),
                    infoBody = tr(
                        "هر ردیف دکمه‌های باز کردن، کپی، امتیاز ستاره‌ای و بررسی آپدیت دارد. در صورت فعال بودن حالت منفعل گوگل‌پلی، بررسی خودکار پس‌زمینه خاموش است اما همچنان با دکمه دستی می‌توانید نسخه جدید را چک کنید.",
                        "Each channel provides Open, Copy, Star, and Update actions. When Play Passive Mode is enabled, automatic background Play checks stay idle while manual check stays available.",
                    ),
                    infoTestTag = "about_links_card_info_btn",
                    modifier = Modifier.testTag("about_links_card"),
                ) {
                    Text(
                        text = tr(
                            "برای دریافت آخرین نسخه، ثبت امتیاز ستاره‌ای و بررسی آپدیت از پیوندهای رسمی زیر استفاده کنید:",
                            "Use the official channels below to rate the app, check updates, or view source:",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(end = 26.dp),
                    )

                    OfficialLinkRow(
                        title = tr("صفحه برنامه در گوگل‌پلی", "Esm Famil on Google Play"),
                        subtitle = "play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}",
                        accentColor = Color(0xFF1A9E5B),
                        testTagName = "about_google_play_link",
                        copyTestTag = "about_google_play_copy",
                        starTestTag = "about_google_play_star",
                        updateTestTag = "about_google_play_update",
                        isUpdateBusy = playInAppUpdateState.isBusy,
                        logoContent = { GooglePlayLogoBadge(size = 44.dp) },
                        onOpen = {
                            openExternalLink(
                                url = googlePlayUrl,
                                fallbackMarketUri = "market://details?id=${BuildConfig.APPLICATION_ID}",
                            )
                        },
                        onCopy = {
                            copyWithNotice(
                                textToCopy = googlePlayUrl,
                                successFa = "لینک گوگل‌پلی برنامه کپی شد.",
                                successEn = "Google Play link copied.",
                            )
                        },
                        onStar = { openGooglePlayReview() },
                        onUpdate = {
                            when (playInAppUpdateState.status) {
                                PlayInAppUpdateStatus.DOWNLOADED -> onCompletePlayUpdate()
                                PlayInAppUpdateStatus.AVAILABLE -> onStartPlayDeltaUpdate {
                                    openExternalLink(
                                        url = googlePlayUrl,
                                        fallbackMarketUri = "market://details?id=${BuildConfig.APPLICATION_ID}",
                                    )
                                }
                                else -> onCheckPlayUpdate()
                            }
                        },
                    )

                    GooglePlayDeltaUpdateSection(
                        state = playInAppUpdateState,
                        onCheckUpdate = onCheckPlayUpdate,
                        onStartDeltaUpdate = {
                            onStartPlayDeltaUpdate {
                                openExternalLink(
                                    url = googlePlayUrl,
                                    fallbackMarketUri = "market://details?id=${BuildConfig.APPLICATION_ID}",
                                )
                            }
                        },
                        onCompleteUpdate = onCompletePlayUpdate,
                        onOpenGooglePlay = {
                            openExternalLink(
                                url = googlePlayUrl,
                                fallbackMarketUri = "market://details?id=${BuildConfig.APPLICATION_ID}",
                            )
                        },
                    )

                    OfficialLinkRow(
                        title = tr("صفحه برنامه در کافه بازار", "Esm Famil on Cafe Bazaar"),
                        subtitle = "cafebazaar.ir/app/${BuildConfig.APPLICATION_ID}",
                        accentColor = Color(0xFF2CB34A),
                        testTagName = "about_bazaar_link",
                        copyTestTag = "about_bazaar_copy",
                        starTestTag = "about_bazaar_star",
                        updateTestTag = "about_bazaar_update",
                        logoContent = { BazaarLogoBadge(size = 44.dp) },
                        onOpen = {
                            openExternalLink(
                                url = cafeBazaarWebUrl,
                                fallbackMarketUri = cafeBazaarMarketUri,
                            )
                        },
                        onCopy = {
                            copyWithNotice(
                                textToCopy = cafeBazaarWebUrl,
                                successFa = "لینک کافه بازار کپی شد.",
                                successEn = "Cafe Bazaar link copied.",
                            )
                        },
                        onStar = {
                            openExternalLink(
                                url = cafeBazaarWebUrl,
                                fallbackMarketUri = cafeBazaarMarketUri,
                            )
                        },
                        onUpdate = {
                            openExternalLink(
                                url = cafeBazaarWebUrl,
                                fallbackMarketUri = cafeBazaarMarketUri,
                            )
                        },
                    )

                    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                    val gitHubAccent = if (isDarkSurface) Color(0xFF79C0FF) else Color(0xFF24292F)

                    OfficialLinkRow(
                        title = tr("گیت‌هاب توسعه‌دهنده و بروزرسانی", "Developer GitHub & Releases"),
                        subtitle = DEVELOPER_GITHUB_DISPLAY,
                        accentColor = gitHubAccent,
                        testTagName = "about_github_link",
                        copyTestTag = "about_github_copy",
                        starTestTag = "about_github_star",
                        updateTestTag = "about_github_update",
                        isUpdateBusy = gitHubReleaseCheckState is GitHubReleaseCheckState.Checking,
                        logoContent = { GitHubLogoBadge(size = 44.dp) },
                        onOpen = { openExternalLink(DEVELOPER_GITHUB_URL) },
                        onCopy = {
                            copyWithNotice(
                                textToCopy = DEVELOPER_GITHUB_URL,
                                successFa = "لینک گیت‌هاب کپی شد.",
                                successEn = "GitHub link copied.",
                            )
                        },
                        onStar = { openExternalLink(DEVELOPER_GITHUB_URL) },
                        onUpdate = { onCheckGitHubRelease() },
                    )

                    // Prominent GitHub Update Section (always visible under Official Links)
                    GitHubReleaseUpdateSection(
                        state = gitHubReleaseCheckState,
                        currentVersionDisplay = versionDisplay,
                        gitHubAccent = gitHubAccent,
                        onCheckUpdate = onCheckGitHubRelease,
                        onOpenGitHubUrl = { url -> openExternalLink(url) },
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(16.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = TerracottaRose,
                    )
                    Text(
                        text = tr(
                            "با آرزوی لحظاتی شاد و پرهیجان در کنار خانواده و دوستان • علی امراللهی",
                            "Wishing you joyful and exciting rounds with friends and family • Ali Amrollahi",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        if (showRulesDialog) {
            QuizStyleRulesDialog(
                language = lang,
                onDismiss = { showRulesDialog = false },
            )
        }
        if (showGiftCodeDialog) {
            QuizStylePromoGiftDialog(
                language = lang,
                redeemedPromoCodes = redeemedPromoCodes,
                promoRedeemState = promoRedeemState,
                onRedeemPromoCode = onRedeemPromoCode,
                onDismiss = {
                    showGiftCodeDialog = false
                    onClearPromoRedeemState()
                },
            )
        }
        if (showFaqDialog) {
            QuizStyleFaqDialog(
                language = lang,
                onDismiss = { showFaqDialog = false },
            )
        }
    }
}

@Composable
private fun DeveloperWebsiteBanner(
    displayUrl: String,
    onOpenWebsite: () -> Unit,
    onCopyWebsite: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val websiteTeal = cardSurfaceAccent(PersianTeal)
    Surface(
        onClick = onOpenWebsite,
        interactionSource = interaction,
        shape = RoundedCornerShape(18.dp),
        color = cardInnerSurfaceColor(websiteTeal, 0.14f),
        border = BorderStroke(1.4.dp, websiteTeal.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .bouncyPressScale(interaction, pressedScale = 0.97f)
            .testTag("about_website_card"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            DeveloperWebsiteLogoBadge(size = 44.dp)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = tr("وب‌سایت رسمی سازنده", "Official Developer Website"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = websiteTeal,
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = displayUrl,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            IconButton(
                onClick = onCopyWebsite,
                modifier = Modifier.testTag("about_website_copy"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = tr("کپی آدرس سایت", "Copy website URL"),
                    tint = websiteTeal,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = tr("باز کردن وب‌سایت", "Open website"),
                tint = websiteTeal,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun TelegramHandleBanner(
    handle: String,
    onOpenTelegram: () -> Unit,
    onCopyTelegram: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val telegramBlue = cardSurfaceAccent(Color(0xFF229ED9))
    Surface(
        onClick = onOpenTelegram,
        interactionSource = interaction,
        shape = RoundedCornerShape(18.dp),
        color = cardInnerSurfaceColor(telegramBlue, 0.14f),
        border = BorderStroke(1.4.dp, telegramBlue.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .bouncyPressScale(interaction, pressedScale = 0.97f)
            .testTag("about_telegram_card"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            TelegramLogoBadge(size = 44.dp)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = tr("تلگرام سازنده", "Developer Telegram"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = telegramBlue,
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = handle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("about_telegram_handle"),
                    )
                }
            }
            IconButton(
                onClick = onCopyTelegram,
                modifier = Modifier.testTag("about_telegram_copy"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = tr("کپی آیدی تلگرام", "Copy Telegram ID"),
                    tint = telegramBlue,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = tr("باز کردن تلگرام", "Open Telegram"),
                tint = telegramBlue,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun ExpandableSectionCard(
    title: String,
    subtitle: String,
    badgeText: String,
    icon: ImageVector,
    accentColor: Color,
    expanded: Boolean,
    onToggle: () -> Unit,
    toggleTestTag: String,
    cardTestTag: String,
    infoTitle: String? = null,
    infoBody: String? = null,
    infoHighlights: List<String> = emptyList(),
    infoTestTag: String? = null,
    headerAction: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "accordion_chevron_$cardTestTag",
    )
    val interaction = remember { MutableInteractionSource() }
    val hasInfo = !infoTitle.isNullOrBlank() && !infoBody.isNullOrBlank()

    Game3DSurfaceCard(
        borderColor = if (expanded) accentColor.copy(alpha = 0.68f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.42f),
        lipColor = if (expanded) accentColor.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
        infoTitle = infoTitle,
        infoBody = infoBody,
        infoHighlights = infoHighlights,
        infoTestTag = infoTestTag,
        modifier = Modifier.testTag(cardTestTag),
    ) {
        val visibleAccent = cardSurfaceAccent(accentColor)
        Surface(
            onClick = onToggle,
            interactionSource = interaction,
            shape = RoundedCornerShape(14.dp),
            color = if (expanded) cardInnerSurfaceColor(visibleAccent, 0.14f) else Color.Transparent,
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = if (hasInfo) 22.dp else 0.dp)
                .minimumInteractiveComponentSize()
                .bouncyPressScale(interaction, pressedScale = 0.98f)
                .testTag(toggleTestTag),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = visibleAccent.copy(alpha = 0.18f),
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = visibleAccent,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (headerAction != null) {
                    headerAction()
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = visibleAccent.copy(alpha = 0.18f),
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = visibleAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (expanded) tr("بستن منو", "Collapse section") else tr("باز کردن منو", "Expand section"),
                    tint = visibleAccent,
                    modifier = Modifier
                        .size(24.dp)
                        .graphicsLayer { rotationZ = chevronRotation },
                )
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                expandVertically(spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(
                    color = visibleAccent.copy(alpha = 0.25f),
                    modifier = Modifier.padding(vertical = 4.dp),
                )
                content()
            }
        }
    }
}

@Composable
private fun GeminiAiLogoBadge(
    label: String,
    busy: Boolean = false,
    accent: Color = LapisBlue,
    iconOverride: ImageVector? = null,
    testTagName: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = !busy,
        shape = RoundedCornerShape(999.dp),
        color = RoyalNavy,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.75f)),
        shadowElevation = 2.dp,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTagName),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            if (busy) {
                CircularProgressIndicator(
                    strokeWidth = 2.dp,
                    color = Color(0xFF7CE7FF),
                    modifier = Modifier.size(16.dp),
                )
            } else {
                GeminiSparkleStar(size = 16.dp)
                if (iconOverride != null) {
                    Icon(
                        imageVector = iconOverride,
                        contentDescription = null,
                        tint = Color(0xFF9BF0B1),
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun GeminiSparkleStar(size: Dp = 18.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val innerR = w * 0.14f
        val starPath = Path().apply {
            moveTo(cx, 0f)
            quadraticTo(cx + innerR * 0.35f, cy - innerR * 0.35f, w, cy)
            quadraticTo(cx + innerR * 0.35f, cy + innerR * 0.35f, cx, h)
            quadraticTo(cx - innerR * 0.35f, cy + innerR * 0.35f, 0f, cy)
            quadraticTo(cx - innerR * 0.35f, cy - innerR * 0.35f, cx, 0f)
            close()
        }
        drawPath(
            path = starPath,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF4285F4),
                    Color(0xFF7B61FF),
                    Color(0xFF26D0CE),
                ),
            ),
        )
    }
}

@Composable
private fun AboutGeminiOutputBox(
    state: GeminiTextAssistUiState,
    utteranceId: String,
    testTagPrefix: String,
    onRetry: () -> Unit,
    onClear: () -> Unit,
    ttsController: AiTtsController,
) {
    if (state is GeminiTextAssistUiState.Idle) return

    val aiBrand = currentAiBrand()
    val visibleAccent = cardSurfaceAccent(LapisBlue)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cardInnerSurfaceColor(visibleAccent, 0.22f),
        border = BorderStroke(1.2.dp, visibleAccent.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_box"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    GeminiSparkleStar(size = 18.dp)
                    Text(
                        text = tr("پاسخ هوشمند $aiBrand", "$aiBrand AI Summary"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = visibleAccent,
                    )
                }
                IconButton(
                    onClick = {
                        ttsController.stop()
                        onClear()
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("${testTagPrefix}_clear"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Clear,
                        contentDescription = tr("بستن خلاصه هوش مصنوعی", "Close AI summary"),
                    )
                }
            }

            when (state) {
                is GeminiTextAssistUiState.Idle -> Unit
                is GeminiTextAssistUiState.Loading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        CircularProgressIndicator(
                            strokeWidth = 2.2.dp,
                            color = visibleAccent,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = tr("$aiBrand در حال تحلیل و نگارش خلاصه است...", "$aiBrand is drafting a concise summary..."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                is GeminiTextAssistUiState.Streaming -> {
                    Text(
                        text = state.text,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.testTag("${testTagPrefix}_streaming"),
                    )
                    AiReadAloudButton(
                        utteranceId = utteranceId,
                        textToRead = state.text,
                        ttsController = ttsController,
                    )
                }

                is GeminiTextAssistUiState.Success -> {
                    Text(
                        text = state.text,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.testTag("${testTagPrefix}_success"),
                    )
                    AiReadAloudButton(
                        utteranceId = utteranceId,
                        textToRead = state.text,
                        ttsController = ttsController,
                    )
                    AutoReadAloudEffect(
                        utteranceId = utteranceId,
                        completedText = state.text,
                        ttsController = ttsController,
                    )
                }

                is GeminiTextAssistUiState.Error -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = ScoreZeroRed,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = ScoreZeroRed,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    OutlinedButton(
                        onClick = onRetry,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(tr("تلاش مجدد", "Retry"), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun OfficialLinkRow(
    title: String,
    subtitle: String,
    accentColor: Color,
    testTagName: String,
    copyTestTag: String,
    starTestTag: String? = null,
    updateTestTag: String? = null,
    isUpdateBusy: Boolean = false,
    logoContent: @Composable () -> Unit,
    extraContent: (@Composable () -> Unit)? = null,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    onStar: (() -> Unit)? = null,
    onUpdate: (() -> Unit)? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val visibleAccent = cardSurfaceAccent(accentColor)
    Surface(
        onClick = onOpen,
        interactionSource = interaction,
        shape = RoundedCornerShape(16.dp),
        color = cardInnerSurfaceColor(),
        border = BorderStroke(1.2.dp, visibleAccent.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .bouncyPressScale(interaction, pressedScale = 0.97f)
            .testTag(testTagName),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                logoContent()
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.testTag(copyTestTag),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = tr("کپی لینک", "Copy link"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = tr("باز کردن لینک", "Open link"),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            if (extraContent != null) {
                extraContent()
            }
            if (onUpdate != null || onStar != null) {
                val appDir = LocalLayoutDirection.current
                val rateReviewBtn: @Composable (Modifier) -> Unit = { btnModifier ->
                    if (onStar != null) {
                        OutlinedButton(
                            onClick = onStar,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                            border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.78f)),
                            modifier = btnModifier
                                .minimumInteractiveComponentSize()
                                .let { base ->
                                    if (starTestTag != null) base.testTag(starTestTag) else base
                                },
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides appDir) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = SaffronGold,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = tr("ثبت نظر و امتیاز", "Rate & Review"),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
                val checkUpdateBtn: @Composable (Modifier) -> Unit = { btnModifier ->
                    if (onUpdate != null) {
                        OutlinedButton(
                            onClick = onUpdate,
                            enabled = !isUpdateBusy,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                            border = BorderStroke(1.dp, visibleAccent.copy(alpha = 0.65f)),
                            modifier = btnModifier
                                .minimumInteractiveComponentSize()
                                .let { base ->
                                    if (updateTestTag != null) base.testTag(updateTestTag) else base
                                },
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides appDir) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    if (isUpdateBusy) {
                                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(13.dp))
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Update,
                                            contentDescription = null,
                                            tint = visibleAccent,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = tr("بررسی بروزرسانی", "Check Update"),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = visibleAccent,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }

                // Always place "ثبت نظر و امتیاز" on the physical LEFT of "بررسی بروزرسانی"
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val weightMod = if (onUpdate != null && onStar != null) Modifier.weight(1f) else Modifier
                        rateReviewBtn(weightMod)
                        checkUpdateBtn(weightMod)
                    }
                }
            }
        }
    }
}

@Composable
private fun GitHubReleaseUpdateSection(
    state: GitHubReleaseCheckState,
    currentVersionDisplay: String,
    gitHubAccent: Color,
    onCheckUpdate: () -> Unit,
    onOpenGitHubUrl: (String) -> Unit,
) {
    val lang = currentAppLanguage()
    val visibleGitHubAccent = cardSurfaceAccent(gitHubAccent)
    val visibleLapis = cardSurfaceAccent(LapisBlue)
    val visibleRed = cardSurfaceAccent(ScoreZeroRed)
    val statusAccent = when (state) {
        GitHubReleaseCheckState.Idle -> visibleGitHubAccent
        GitHubReleaseCheckState.Checking -> visibleLapis
        is GitHubReleaseCheckState.UpToDate -> if (state.noPublishedReleaseYet) visibleLapis else cardSurfaceAccent(ScoreTenGreen)
        is GitHubReleaseCheckState.UpdateAvailable -> SaffronGold
        is GitHubReleaseCheckState.Error -> visibleRed
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = cardInnerSurfaceColor(statusAccent, 0.14f),
        border = BorderStroke(1.2.dp, statusAccent.copy(alpha = 0.48f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("about_github_status_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = statusAccent,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = tr(lang, "بخش بروزرسانی گیت‌هاب", "GitHub Update Section"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusAccent,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = cardInnerSurfaceColor(),
                    border = BorderStroke(0.8.dp, statusAccent.copy(alpha = 0.42f)),
                ) {
                    Text(
                        text = tr(lang, "نسخه $currentVersionDisplay", "v$currentVersionDisplay"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }

            when (state) {
                GitHubReleaseCheckState.Idle -> {
                    Text(
                        text = tr(
                            lang,
                            "برای بررسی انتشار نسخه جدید در مخزن گیت‌هاب توسعه‌دهنده آماده است.",
                            "Ready to check the developer's GitHub repository for newer releases.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                GitHubReleaseCheckState.Checking -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = visibleLapis,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = tr(lang, "در حال اتصال و بررسی آخرین نسخه گیت‌هاب...", "Checking latest GitHub release..."),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                is GitHubReleaseCheckState.UpToDate -> {
                    Text(
                        text = if (state.noPublishedReleaseYet) {
                            tr(
                                lang,
                                "برنامه شما روی نسخه ${formatDigits(state.currentVersion, lang)} است (در حال حاضر انتشار جدیدتری روی گیت‌هاب ثبت نشده است).",
                                "You are running v${state.currentVersion} (no newer GitHub release published yet).",
                            )
                        } else {
                            tr(
                                lang,
                                "برنامه کاملاً بروز است! نسخه فعلی ${formatDigits(state.currentVersion, lang)} • آخرین انتشار گیت‌هاب: ${state.latestTag}",
                                "You are up to date! Current ${state.currentVersion} • Latest GitHub tag: ${state.latestTag}",
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = statusAccent,
                    )
                }
                is GitHubReleaseCheckState.UpdateAvailable -> {
                    Text(
                        text = tr(
                            lang,
                            "نسخه جدید ${state.latestTag} در گیت‌هاب منتشر شده است!",
                            "New release ${state.latestTag} is available on GitHub!",
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = cardSurfaceAccent(RoyalGoldLip),
                    )
                    if (state.releaseNotes.isNotBlank()) {
                        Text(
                            text = state.releaseNotes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Button(
                        onClick = { onOpenGitHubUrl(state.htmlUrl.ifBlank { GITHUB_RELEASES_URL }) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Text(tr(lang, "مشاهده و دانلود از گیت‌هاب", "Open Release on GitHub"))
                    }
                }
                is GitHubReleaseCheckState.Error -> {
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = visibleRed,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onCheckUpdate,
                    enabled = state !is GitHubReleaseCheckState.Checking,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    border = BorderStroke(1.dp, statusAccent.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("about_github_status_recheck"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = statusAccent,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = tr(lang, "بررسی مجدد", "Check Again"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = {
                        val url = when (state) {
                            is GitHubReleaseCheckState.UpToDate -> state.htmlUrl.ifBlank { GITHUB_RELEASES_URL }
                            is GitHubReleaseCheckState.UpdateAvailable -> state.htmlUrl.ifBlank { GITHUB_RELEASES_URL }
                            else -> GITHUB_RELEASES_URL
                        }
                        onOpenGitHubUrl(url)
                    },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    border = BorderStroke(1.dp, visibleGitHubAccent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("about_github_status_open"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = visibleGitHubAccent,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = tr(lang, "صفحه انتشار گیت‌هاب", "GitHub Releases"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = visibleGitHubAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GooglePlayDeltaUpdateSection(
    state: PlayInAppUpdateState,
    onCheckUpdate: () -> Unit,
    onStartDeltaUpdate: () -> Unit,
    onCompleteUpdate: () -> Unit,
    onOpenGooglePlay: () -> Unit,
) {
    val lang = currentAppLanguage()
    val playGreen = cardSurfaceAccent(Color(0xFF1A9E5B))
    val visibleLapis = cardSurfaceAccent(LapisBlue)
    val visibleGreen = cardSurfaceAccent(ScoreTenGreen)
    val visibleRed = cardSurfaceAccent(ScoreZeroRed)
    val statusAccent = when (state.status) {
        PlayInAppUpdateStatus.IDLE -> playGreen
        PlayInAppUpdateStatus.CHECKING -> visibleLapis
        PlayInAppUpdateStatus.UP_TO_DATE -> visibleGreen
        PlayInAppUpdateStatus.AVAILABLE -> SaffronGold
        PlayInAppUpdateStatus.DOWNLOADING -> visibleLapis
        PlayInAppUpdateStatus.DOWNLOADED -> visibleGreen
        PlayInAppUpdateStatus.INSTALLING -> visibleLapis
        PlayInAppUpdateStatus.UNAVAILABLE -> cardSurfaceAccent(PersianTeal)
        PlayInAppUpdateStatus.FAILED -> visibleRed
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = cardInnerSurfaceColor(statusAccent, 0.14f),
        border = BorderStroke(1.2.dp, statusAccent.copy(alpha = 0.48f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("about_play_delta_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = statusAccent,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = tr(lang, "آپدیت هوشمند کم‌حجم گوگل‌پلی (Delta)", "Google Play Smart Delta Updates"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusAccent,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = cardInnerSurfaceColor(),
                    border = BorderStroke(0.8.dp, statusAccent.copy(alpha = 0.35f)),
                ) {
                    Text(
                        text = tr(lang, "پچ تفاضلی AAB", "AAB Delta"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(
                    tr(lang, "بسته یکپارچه و کامل All-CPU", "Full Unified All-CPU Bundle"),
                    tr(lang, "پچ تفاضلی گوگل‌پلی", "Play Binary Delta Patching"),
                    tr(lang, "بدون حذف منابع (Full Size)", "Un-shrunk Full Resources"),
                ).forEach { badge ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = cardInnerSurfaceColor(),
                        border = BorderStroke(0.8.dp, statusAccent.copy(alpha = 0.30f)),
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            when (state.status) {
                PlayInAppUpdateStatus.IDLE -> {
                    Text(
                        text = tr(
                            lang,
                            "در حالت پیش‌فرض «منفعل از گوگل‌پلی»، هیچ بررسی خودکار پس‌زمینه‌ای روی گوگل‌پلی اجرا نمی‌شود تا نسخه کافه‌بازار، گیت‌هاب و تمام گوشی‌ها بدون وابستگی و محدودیت کار کنند؛ هر زمان بخواهید می‌توانید با دکمه بالا دستی بررسی کنید.",
                            "In default Play-Passive Mode, no automatic background Google Play queries run so Cafe Bazaar, GitHub, and Play-free phones work without restrictions—tap Check Update above whenever you want a manual Play Store delta check.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                PlayInAppUpdateStatus.CHECKING -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = visibleLapis,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = tr(lang, "در حال بررسی پچ آپدیت در گوگل‌پلی...", "Checking Google Play delta update..."),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                PlayInAppUpdateStatus.UP_TO_DATE -> {
                    Text(
                        text = tr(
                            lang,
                            "نسخه شما روی گوگل‌پلی کاملاً بروز است (بیلد ${formatDigits(state.currentVersionCode.toString(), lang)}). در نسخه‌های بعدی فقط پچ تفاضلی دانلود می‌شود.",
                            "Up to date on Google Play (build ${state.currentVersionCode}). Future updates will use delta patches automatically.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = statusAccent,
                    )
                }
                PlayInAppUpdateStatus.AVAILABLE -> {
                    val targetCode = state.availableVersionCode?.let { formatDigits(it.toString(), lang) }.orEmpty()
                    val patchSummary = state.formattedPatchProgress(lang)
                    Text(
                        text = buildString {
                            append(
                                tr(
                                    lang,
                                    "آپدیت کم‌حجم نسخه $targetCode در گوگل‌پلی آماده است!",
                                    "Compact delta update (build $targetCode) is available on Google Play!",
                                ),
                            )
                            if (patchSummary.isNotBlank()) {
                                append(" ")
                                append(patchSummary)
                            }
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = cardSurfaceAccent(RoyalGoldLip),
                    )
                    Button(
                        onClick = onStartDeltaUpdate,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("about_play_delta_start"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tr(lang, "دانلود آپدیت کم‌حجم داخل برنامه", "Download Compact Patch Now"),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                PlayInAppUpdateStatus.DOWNLOADING -> {
                    val patchSummary = state.formattedPatchProgress(lang)
                    Text(
                        text = patchSummary.ifBlank {
                            tr(lang, "در حال دانلود پچ کم‌حجم از گوگل‌پلی...", "Downloading Play delta patch...")
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = visibleLapis,
                    )
                    LinearProgressIndicator(
                        progress = { state.downloadProgressFraction() },
                        color = visibleLapis,
                        trackColor = visibleLapis.copy(alpha = 0.22f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                    )
                }
                PlayInAppUpdateStatus.DOWNLOADED -> {
                    Text(
                        text = state.formattedPatchProgress(lang).ifBlank {
                            tr(lang, "پچ نسخه جدید با موفقیت دانلود شد و آماده نصب است.", "Delta update downloaded and ready to install.")
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = visibleGreen,
                    )
                    Button(
                        onClick = onCompleteUpdate,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ScoreTenGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("about_play_delta_install"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tr(lang, "نصب آپدیت آماده و راه‌اندازی مجدد", "Install Ready Patch & Restart"),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                PlayInAppUpdateStatus.INSTALLING -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = visibleLapis,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = tr(lang, "در حال نصب پچ نسخه جدید...", "Installing delta update..."),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                PlayInAppUpdateStatus.UNAVAILABLE -> {
                    Text(
                        text = state.statusMessage ?: tr(
                            lang,
                            "آپدیت درون‌برنامه‌ای فقط برای نصب‌های مستقیم از گوگل‌پلی فعال است. در نصب‌های مستقیم APK/گیت‌هاب از دکمه گوگل‌پلی یا بخش انتشارهای گیت‌هاب بروزرسانی کنید.",
                            "In-app Play updates activate for Google Play installs. For direct APK/GitHub builds, use the Google Play or GitHub Releases links.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                PlayInAppUpdateStatus.FAILED -> {
                    Text(
                        text = state.statusMessage ?: tr(
                            lang,
                            "بررسی آپدیت گوگل‌پلی ناموفق بود.",
                            "Google Play update check failed.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = visibleRed,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onCheckUpdate,
                    enabled = !state.isBusy,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    border = BorderStroke(1.dp, statusAccent.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("about_play_delta_check"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = statusAccent,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = tr(lang, "بررسی پچ گوگل‌پلی", "Check Play Patch"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = onOpenGooglePlay,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    border = BorderStroke(1.dp, playGreen.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("about_play_delta_open"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = playGreen,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = tr(lang, "باز کردن گوگل‌پلی", "Open Google Play"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = playGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun DeveloperWebsiteLogoBadge(size: Dp = 44.dp) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(Color.White)
            .border(1.4.dp, PersianTeal.copy(alpha = 0.45f), CircleShape)
            .padding(4.dp),
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_logo_website),
            contentDescription = tr("لوگوی وب‌سایت سازنده", "Developer Website Logo"),
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun BazaarLogoBadge(size: Dp = 44.dp) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .shadow(4.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0A0D0C))
            .border(1.4.dp, Color(0xFF4CD964).copy(alpha = 0.65f), RoundedCornerShape(14.dp))
            .padding(6.dp),
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_logo_bazaar),
            contentDescription = tr("لوگوی کافه بازار", "Cafe Bazaar Logo"),
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun TelegramLogoBadge(size: Dp = 44.dp) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .border(1.3.dp, Color.White.copy(alpha = 0.55f), CircleShape),
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_logo_telegram),
            contentDescription = tr("لوگوی تلگرام", "Telegram Logo"),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun GooglePlayLogoBadge(size: Dp = 44.dp) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .shadow(4.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .border(1.4.dp, RoyalGold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(5.dp),
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_logo_google_play),
            contentDescription = tr("لوگوی گوگل پلی", "Google Play Logo"),
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun GitHubLogoBadge(size: Dp = 44.dp) {
    // Sleek GitHub Invertocat circle mark
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF2B3137), Color(0xFF161B22)),
                )
            )
            .border(1.4.dp, Color.White.copy(alpha = 0.28f), CircleShape),
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.5.dp)) {
            val w = this.size.width
            val h = this.size.height

            val octocat = Path().apply {
                // Bottom-left shoulder
                moveTo(w * 0.36f, h * 0.96f)
                lineTo(w * 0.36f, h * 0.80f)
                // Signature S-curve Octocat tail
                cubicTo(w * 0.20f, h * 0.84f, w * 0.15f, h * 0.72f, w * 0.08f, h * 0.69f)
                cubicTo(w * 0.14f, h * 0.66f, w * 0.20f, h * 0.71f, w * 0.23f, h * 0.74f)
                cubicTo(w * 0.27f, h * 0.77f, w * 0.31f, h * 0.76f, w * 0.36f, h * 0.74f)
                cubicTo(w * 0.36f, h * 0.70f, w * 0.38f, h * 0.68f, w * 0.39f, h * 0.66f)
                // Left cheek silhouette up to left ear
                cubicTo(w * 0.21f, h * 0.64f, w * 0.14f, h * 0.49f, w * 0.20f, h * 0.32f)
                cubicTo(w * 0.18f, h * 0.26f, w * 0.19f, h * 0.18f, w * 0.22f, h * 0.13f)
                cubicTo(w * 0.28f, h * 0.14f, w * 0.35f, h * 0.19f, w * 0.38f, h * 0.22f)
                // Forehead arch between cat ears
                cubicTo(w * 0.46f, h * 0.20f, w * 0.54f, h * 0.20f, w * 0.62f, h * 0.22f)
                // Right ear & right cheek
                cubicTo(w * 0.65f, h * 0.19f, w * 0.72f, h * 0.14f, w * 0.78f, h * 0.13f)
                cubicTo(w * 0.81f, h * 0.18f, w * 0.82f, h * 0.26f, w * 0.80f, h * 0.32f)
                cubicTo(w * 0.86f, h * 0.49f, w * 0.79f, h * 0.64f, w * 0.61f, h * 0.66f)
                // Right shoulder down to bottom rim
                cubicTo(w * 0.64f, h * 0.69f, w * 0.64f, h * 0.73f, w * 0.64f, h * 0.80f)
                lineTo(w * 0.64f, h * 0.96f)
                close()
            }
            drawPath(path = octocat, color = Color.White)
        }
    }
}


@Composable
private fun CoffeeTeSupportCard(
    displayUrl: String,
    compact: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val espressoDark = Color(0xFF3E1F14)
    val roastMid = Color(0xFF5D301C)
    val caramelWarm = Color(0xFF7D4527)
    val caramelBorder = Color(0xFFE6A957)
    val creamText = Color(0xFFFFF8EE)
    val latteSub = Color(0xFFF6CFA0)

    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(1.4.dp, caramelBorder),
        shadowElevation = 5.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .bouncyPressScale(interaction, pressedScale = 0.97f)
            .testTag("about_support_coffeete_button"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 9.dp else 12.dp),
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(espressoDark, roastMid, caramelWarm),
                    )
                )
                .drawBehind {
                    drawCircle(
                        color = Color(0xFFFFD180).copy(alpha = 0.08f),
                        radius = size.minDimension * 0.72f,
                        center = Offset(x = size.width * 0.92f, y = size.height * 0.22f),
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.05f),
                        radius = size.minDimension * 0.55f,
                        center = Offset(x = size.width * 0.12f, y = size.height * 0.85f),
                    )
                }
                .padding(horizontal = if (compact) 10.dp else 12.dp, vertical = 10.dp),
        ) {
            CoffeeTeLogoBadge(size = if (compact) 38.dp else 46.dp)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = if (compact) {
                        tr("کافه‌تی", "CoffeeTe")
                    } else {
                        tr("کافه‌تی • حمایت با یک قهوه", "CoffeeTe • Buy Me a Coffee")
                    },
                    style = if (compact) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = creamText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (compact) {
                    Text(
                        text = tr("حمایت با یک قهوه", "Buy Me a Coffee"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = latteSub,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = displayUrl,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = latteSub,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            if (!compact) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFFFD180),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = tr("حمایت", "Treat"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF3A1C10),
                            maxLines = 1,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = Color(0xFF3A1C10),
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CreatorPromoShowcaseTile(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val visibleTeal = cardSurfaceAccent(PersianTeal)
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(18.dp),
        color = cardInnerSurfaceColor(visibleTeal, 0.14f),
        border = BorderStroke(1.3.dp, visibleTeal),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .bouncyPressScale(interaction, pressedScale = 0.97f)
            .testTag("about_support_watch_ad_button"),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, visibleTeal.copy(alpha = 0.5f)),
                    modifier = Modifier.size(26.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_logo_ads),
                        contentDescription = tr("لوگوی تبلیغات", "Ads Logo"),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp),
                    )
                }
                Text(
                    text = tr("تبلیغ حمایتی", "Creator Promo"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = visibleTeal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = tr("روزانه تا +۱۰۰ سکه", "Up to +100/day"),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CoffeeTeLogoBadge(size: Dp = 46.dp) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .shadow(4.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFFFFF8ED), Color(0xFFFFE4BE)),
                )
            )
            .border(1.5.dp, Color(0xFFD98A2B), RoundedCornerShape(14.dp)),
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(7.dp)) {
            val w = this.size.width
            val h = this.size.height
            val espressoInk = Color(0xFF4B2413)
            val roastAccent = Color(0xFF8B4721)
            val steamGold = Color(0xFFD9822B)
            val cremaTone = Color(0xFFE9AF62)

            // Steaming aroma swirls above the cup
            val leftSteam = Path().apply {
                moveTo(w * 0.34f, h * 0.32f)
                cubicTo(w * 0.27f, h * 0.22f, w * 0.41f, h * 0.16f, w * 0.35f, h * 0.06f)
            }
            val rightSteam = Path().apply {
                moveTo(w * 0.52f, h * 0.30f)
                cubicTo(w * 0.45f, h * 0.20f, w * 0.59f, h * 0.14f, w * 0.53f, h * 0.05f)
            }
            drawPath(
                path = leftSteam,
                color = steamGold,
                style = Stroke(width = w * 0.075f, cap = StrokeCap.Round),
            )
            drawPath(
                path = rightSteam,
                color = roastAccent,
                style = Stroke(width = w * 0.075f, cap = StrokeCap.Round),
            )

            // Cup handle on the right side
            drawArc(
                color = espressoInk,
                startAngle = -75f,
                sweepAngle = 155f,
                useCenter = false,
                topLeft = Offset(w * 0.62f, h * 0.44f),
                size = androidx.compose.ui.geometry.Size(w * 0.28f, h * 0.28f),
                style = Stroke(width = w * 0.095f, cap = StrokeCap.Round),
            )

            // Main coffee cup body with smooth tapered bottom
            val cupBody = Path().apply {
                moveTo(w * 0.18f, h * 0.40f)
                lineTo(w * 0.72f, h * 0.40f)
                cubicTo(w * 0.72f, h * 0.68f, w * 0.61f, h * 0.81f, w * 0.45f, h * 0.81f)
                cubicTo(w * 0.29f, h * 0.81f, w * 0.18f, h * 0.68f, w * 0.18f, h * 0.40f)
                close()
            }
            drawPath(path = cupBody, color = espressoInk)

            // Golden-crema coffee surface rim inside top of cup
            drawOval(
                color = cremaTone,
                topLeft = Offset(w * 0.22f, h * 0.37f),
                size = androidx.compose.ui.geometry.Size(w * 0.46f, h * 0.10f),
            )
            // Subtle warm cup highlight
            drawLine(
                color = Color.White.copy(alpha = 0.28f),
                start = Offset(w * 0.26f, h * 0.50f),
                end = Offset(w * 0.31f, h * 0.69f),
                strokeWidth = w * 0.055f,
                cap = StrokeCap.Round,
            )

            // Saucer base underneath
            drawRoundRect(
                color = roastAccent,
                topLeft = Offset(w * 0.12f, h * 0.84f),
                size = androidx.compose.ui.geometry.Size(w * 0.66f, h * 0.10f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.05f, w * 0.05f),
            )
        }
    }
}

@Composable
private fun AboutFeatureRow(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
) {
    val safeAccent = cardSurfaceAccent(accent)
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = safeAccent.copy(alpha = 0.18f),
            modifier = Modifier.size(38.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = safeAccent,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
