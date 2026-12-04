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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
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
import com.example.BuildConfig
import com.example.R
import com.example.ai.AiTtsController
import com.example.ai.GeminiTextAssistUiState
import com.example.ai.rememberAiTtsController
import com.example.model.AppLanguage
import com.example.model.ReleaseHistoryCatalog
import com.example.ui.components.AiReadAloudButton
import com.example.ui.components.AutoReadAloudEffect
import com.example.ui.components.Game3DButton
import com.example.ui.components.Game3DSurfaceCard
import com.example.ui.components.SectionCrownHeader
import com.example.ui.components.bouncyPressScale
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
import com.example.ui.theme.ScoreZeroRed
import com.example.ui.theme.TerracottaRose

private const val DEVELOPER_TELEGRAM_ID = "@EngAliAmr"
private const val DEVELOPER_TELEGRAM_URL = "https://t.me/EngAliAmr"
private const val DEVELOPER_GITHUB_DISPLAY = "github.com/EngAliAmr"
private const val DEVELOPER_GITHUB_URL = "https://github.com/EngAliAmr"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutScreen(
    modifier: Modifier = Modifier,
    onShowMessage: (String) -> Unit = {},
    aboutFeaturesAiState: GeminiTextAssistUiState = GeminiTextAssistUiState.Idle,
    aboutChangelogAiState: GeminiTextAssistUiState = GeminiTextAssistUiState.Idle,
    aboutPrivacyAiState: GeminiTextAssistUiState = GeminiTextAssistUiState.Idle,
    onSummarizeFeaturesWithGemini: () -> Unit = {},
    onClearFeaturesAi: () -> Unit = {},
    onSummarizeChangelogWithGemini: () -> Unit = {},
    onPredictNextVersionWithGemini: () -> Unit = {},
    onClearChangelogAi: () -> Unit = {},
    onSummarizePrivacyWithGemini: () -> Unit = {},
    onClearPrivacyAi: () -> Unit = {},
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

    val allChangelog = ReleaseHistoryCatalog.entries
    val orderedChangelog = remember(newestFirst) {
        if (newestFirst) allChangelog.asReversed() else allChangelog
    }

    val googlePlayUrl = remember {
        "https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}"
    }
    val googlePlayReviewWebUrl = remember {
        "https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}&showAllReviews=true"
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
                Column {
                    Text(
                        text = tr("درباره برنامه و سازنده", "About App & Creator"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = tr("معرفی دفترچه اسم فامیل، امکانات و ارتباط مستقیم", "Esm Famil Notebook, highlights & official channels"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Developer Showcase Card + Direct Telegram ID Badge
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.6.dp, RoyalGold.copy(alpha = 0.6f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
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
                            modifier = Modifier.fillMaxWidth(),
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
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                        modifier = Modifier
                            .offset(y = (-24).dp)
                            .padding(horizontal = 20.dp),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset(y = (-12).dp)
                            .padding(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        AboutMetricItem(
                            value = formatNum(20),
                            label = tr("بخش متنوع", "Categories"),
                        )
                        AboutMetricItem(
                            value = formatNum(7),
                            label = tr("سبک بازی", "Variants"),
                        )
                        AboutMetricItem(
                            value = formatNum(3),
                            label = tr("میدان رقابت", "Arena Modes"),
                        )
                    }
                }
            }

            // Accordion 1: App Highlights & Features (Collapsible Dropdown Menu - 16 Highlights)
            ExpandableSectionCard(
                title = tr("ویژگی‌ها و امکانات برنامه", "App Features & Highlights"),
                subtitle = if (featuresExpanded) {
                    tr("برای بستن لمس کنید", "Tap to collapse")
                } else {
                    tr("برای مشاهده قابلیت‌ها لمس کنید • ۱۶ ویژگی شاخص", "Tap to expand • 16 key highlights")
                },
                badgeText = formatNum(16),
                icon = Icons.Rounded.AutoAwesome,
                accentColor = PersianTeal,
                expanded = featuresExpanded,
                onToggle = { featuresExpanded = !featuresExpanded },
                toggleTestTag = "about_features_toggle",
                cardTestTag = "about_features_card",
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
                        title = tr("۳. رقابت با ربات، شبکه محلی ۱۲ نفره و آنلاین ابری", "3. AI Duel, 12-Player LAN & Cloud Online"),
                        subtitle = tr(
                            "ربات هوشمند ۳ سطحه، شبکه محلی وای‌فای و بلوتوث تا ۱۲ بازیکن و اتاق‌های آنلاین ۶ رقمی با انتخاب داور.",
                            "Challenge 3-tier AI, host up to 12 players over Wi-Fi/Bluetooth LAN, or join Cloud Online rooms with referee selection.",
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
                        title = tr("۶. دستیار راهنما و استودیو شخصی‌سازی Gemini و ChatGPT", "6. Guide Q&A & Multi-Provider AI Studio"),
                        subtitle = tr(
                            "انتخاب بین Gemini و ChatGPT با مدل دلخواه در تنظیمات، پرسش‌وپاسخ در راهنما و مشاور تنظیمات.",
                            "Switch between Google Gemini and OpenAI ChatGPT models in Settings with Guide Q&A & Settings Advisor.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        accent = TerracottaRose,
                        title = tr("۷. روخوانی صوتی (TTS) پاسخ‌های هوش مصنوعی", "7. Voice Read-Aloud (TTS) for AI Output"),
                        subtitle = tr(
                            "خواندن صوتی متن‌های تولیدشده توسط هوش مصنوعی در کارنامه، راهنما، تنظیمات، داور دور، همیار بازی و کتابخانه کلمات.",
                            "Listen to AI coaching, rulings & explanations read aloud via built-in Android Text-to-Speech.",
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
                            "تایمر بازیابی افزایشی (۱، ۳، ۵... دقیقه تا ۱۰)، گزینه قهوه خوردم (+۱ انرژی) و نوشابه انرژی‌زا با ۱۵ انرژی و نوار نارنجی تا رسیدن به ۱۰.",
                            "Progressive recovery timer (1, 3, 5... min up to 10), Coffee (+1 energy) and Energy Drink (15 energy with orange bar until reaching 10).",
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
                            "ورود خودکار با گوگل، آپلود عکس گالری در لابی آنلاین و شبکه، چهره‌های سه‌بعدی و ۱۲ کاراکتر بازی‌های معروف.",
                            "Google Sign-In, custom gallery photos, stylish 3D male/female portraits & 12 iconic game hero avatars.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.MusicNote,
                        accent = PersianTeal,
                        title = tr("۱۳. ۲۰+ آهنگ بدون کپی‌رایت و ۸ بسته افکت صوتی", "13. 20+ Music Tracks & 8 SFX Packs"),
                        subtitle = tr(
                            "موسیقی‌های سنتور، پیانو، جاز، لو-فای و آرکید با اسلایدر بلندی صدا و افکت‌های اختصاصی برد، باخت و تایمر.",
                            "20 royalty-free tracks across santur, piano, lofi, jazz & arcade styles plus 8 SFX packs & volume sliders.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.Tune,
                        accent = SaffronGold,
                        title = tr("۱۴. استودیو تنظیمات، فونت دلخواه و ۶ پالت رنگی", "14. Studio Personalization & Custom Fonts"),
                        subtitle = tr(
                            "۶ تم رنگی، فرم گوشه کارت‌ها، ۶ فونت فارسی/انگلیسی + وارد کردن فونت TTF/OTF از گوشی و مقیاس اندازه متن.",
                            "6 color palettes, card corner styles, 6 bundled fonts + custom TTF/OTF file import & adjustable text scaling.",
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
                        title = tr("۱۶. اشتراک‌گذاری مستقیم و خروجی APK / XAPK / AAB", "16. Direct App Share & APK/XAPK/AAB Export"),
                        subtitle = tr(
                            "ارسال مستقیم فایل نصبی به دوستان با Quick Share و ذخیره فوری فایل‌های APK، XAPK و AAB داخل پوشه Downloads.",
                            "Instant nearby APK sharing via Quick Share plus 1-tap export to Downloads in APK, XAPK & AAB formats.",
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
                                "فهرست نسخه‌های منتشرشده (شمسی):",
                                "Release timeline (Gregorian):",
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        val latestVerNum = formatNum(allChangelog.last().version)
                        FilterChip(
                            selected = !newestFirst,
                            onClick = { newestFirst = !newestFirst },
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

                    orderedChangelog.forEach { entry ->
                        val isLatest = entry.version == allChangelog.last().version
                        val entryDateText = entry.localizedDate(lang)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isLatest) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f)
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isLatest) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("changelog_v${entry.version}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isLatest) PersianTeal else SaffronGold.copy(alpha = 0.18f),
                                    ) {
                                        Text(
                                            text = tr("ن ${formatNum(entry.version)}", "v${entry.version}"),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isLatest) Color.White else PersianTealDark,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CalendarMonth,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(11.dp),
                                            )
                                            Text(
                                                text = entryDateText,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = FontWeight.Medium,
                                            )
                                        }
                                    }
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
                            "برای ذخیره فایل بک‌آپ و خروجی نصبی برنامه (APK / XAPK / AAB) در پوشه دانلود و نگهداری آفلاین پیشرفت بازی.",
                            "Used to save app backup & export packages (APK / XAPK / AAB) in Downloads and keep offline progress.",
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

            // Rate & Review on Google Play Section
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionCrownHeader(
                    title = tr("ثبت امتیاز و نظر در گوگل‌پلی", "Rate & Review on Google Play"),
                    icon = Icons.Rounded.RateReview,
                    accentColor = Color(0xFF1A9E5B),
                )
                Game3DSurfaceCard(
                    borderColor = Color(0xFF1A9E5B).copy(alpha = 0.6f),
                    lipColor = Color(0xFF1A9E5B).copy(alpha = 0.25f),
                    modifier = Modifier.testTag("about_rate_review_card"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        GooglePlayLogoBadge(size = 48.dp)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = tr("از بازی اسم فامیل لذت می‌برید؟", "Enjoying Esm Famil?"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = tr(
                                    "با ثبت ۵ ستاره و نوشتن نظر خود در گوگل‌پلی از به‌روزرسانی‌های بعدی حمایت کنید.",
                                    "Tap below to open Google Play directly and leave your rating and review.",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(5) { starIdx ->
                            IconButton(
                                onClick = { openGooglePlayReview() },
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = tr(
                                        "ثبت ${formatNum(starIdx + 1)} ستاره در گوگل‌پلی",
                                        "Rate ${starIdx + 1} stars on Google Play",
                                    ),
                                    tint = RoyalGoldTop,
                                    modifier = Modifier.size(30.dp),
                                )
                            }
                        }
                    }

                    Game3DButton(
                        text = tr("ثبت نظر و امتیاز در گوگل‌پلی", "Rate & Write Review on Google Play"),
                        onClick = { openGooglePlayReview() },
                        icon = Icons.Rounded.RateReview,
                        topColor = Color(0xFF22B56B),
                        bottomColor = Color(0xFF158A4E),
                        lipColor = Color(0xFF0E6136),
                        shimmer = true,
                        testTagName = "about_rate_review_button",
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // Bottom Section: Official App Links (Google Play & GitHub) with Custom Vector Brand Logos
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionCrownHeader(
                    title = tr("لینک‌های رسمی و ارتباط با ما", "Official Links & Community"),
                    icon = Icons.Rounded.Public,
                    accentColor = RoyalGold,
                )
                Game3DSurfaceCard(
                    borderColor = RoyalGold.copy(alpha = 0.52f),
                    lipColor = RoyalGoldLip.copy(alpha = 0.28f),
                    modifier = Modifier.testTag("about_links_card"),
                ) {
                    Text(
                        text = tr(
                            "برای دریافت آخرین نسخه‌ها، ثبت امتیاز و دنبال کردن سورس و پروژه‌های توسعه‌دهنده از پیوندهای زیر استفاده کنید:",
                            "Rate the app on Google Play or explore the developer's projects on GitHub:",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    OfficialLinkRow(
                        title = tr("صفحه برنامه در گوگل‌پلی", "Esm Famil on Google Play"),
                        subtitle = "play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}",
                        accentColor = Color(0xFF1A9E5B),
                        testTagName = "about_google_play_link",
                        copyTestTag = "about_google_play_copy",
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
                    )

                    OfficialLinkRow(
                        title = tr("گیت‌هاب توسعه‌دهنده", "Developer on GitHub"),
                        subtitle = DEVELOPER_GITHUB_DISPLAY,
                        accentColor = Color(0xFF24292F),
                        testTagName = "about_github_link",
                        copyTestTag = "about_github_copy",
                        logoContent = { GitHubLogoBadge(size = 44.dp) },
                        onOpen = { openExternalLink(DEVELOPER_GITHUB_URL) },
                        onCopy = {
                            copyWithNotice(
                                textToCopy = DEVELOPER_GITHUB_URL,
                                successFa = "لینک گیت‌هاب کپی شد.",
                                successEn = "GitHub link copied.",
                            )
                        },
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
    }
}

@Composable
private fun TelegramHandleBanner(
    handle: String,
    onOpenTelegram: () -> Unit,
    onCopyTelegram: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val telegramBlue = Color(0xFF229ED9)
    Surface(
        onClick = onOpenTelegram,
        interactionSource = interaction,
        shape = RoundedCornerShape(18.dp),
        color = telegramBlue.copy(alpha = 0.11f),
        border = BorderStroke(1.4.dp, telegramBlue.copy(alpha = 0.5f)),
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

    Game3DSurfaceCard(
        borderColor = if (expanded) accentColor.copy(alpha = 0.68f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.42f),
        lipColor = if (expanded) accentColor.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
        modifier = Modifier.testTag(cardTestTag),
    ) {
        Surface(
            onClick = onToggle,
            interactionSource = interaction,
            shape = RoundedCornerShape(14.dp),
            color = if (expanded) accentColor.copy(alpha = 0.1f) else Color.Transparent,
            modifier = Modifier
                .fillMaxWidth()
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
                    color = accentColor.copy(alpha = 0.16f),
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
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
                    color = accentColor.copy(alpha = 0.16f),
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (expanded) tr("بستن منو", "Collapse section") else tr("باز کردن منو", "Expand section"),
                    tint = accentColor,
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
                    color = accentColor.copy(alpha = 0.22f),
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
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.2.dp, LapisBlue.copy(alpha = 0.45f)),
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
                        color = LapisBlue,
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
                            color = LapisBlue,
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
    logoContent: @Composable () -> Unit,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onOpen,
        interactionSource = interaction,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .bouncyPressScale(interaction, pressedScale = 0.97f)
            .testTag(testTagName),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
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
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF38B6EE), Color(0xFF1D8EC8)),
                )
            )
            .border(1.5.dp, Color.White.copy(alpha = 0.5f), CircleShape),
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(9.dp)) {
            val w = this.size.width
            val h = this.size.height
            // Main crisp white Telegram paper plane wing
            val mainPlane = Path().apply {
                moveTo(w * 0.96f, h * 0.14f)
                lineTo(w * 0.04f, h * 0.49f)
                lineTo(w * 0.34f, h * 0.61f)
                lineTo(w * 0.80f, h * 0.28f)
                lineTo(w * 0.43f, h * 0.66f)
                lineTo(w * 0.77f, h * 0.90f)
                close()
            }
            // Inner fold shadow
            val foldShadow = Path().apply {
                moveTo(w * 0.34f, h * 0.61f)
                lineTo(w * 0.40f, h * 0.88f)
                lineTo(w * 0.52f, h * 0.73f)
                lineTo(w * 0.43f, h * 0.66f)
                lineTo(w * 0.80f, h * 0.28f)
                close()
            }
            drawPath(path = foldShadow, color = Color(0xFFC8E7F7))
            drawPath(path = mainPlane, color = Color.White)
        }
    }
}

@Composable
private fun GooglePlayLogoBadge(size: Dp = 44.dp) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .shadow(4.dp, RoundedCornerShape(13.dp))
            .clip(RoundedCornerShape(13.dp))
            .background(Color.White)
            .border(1.4.dp, RoyalGold.copy(alpha = 0.45f), RoundedCornerShape(13.dp)),
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            val w = this.size.width
            val h = this.size.height
            val center = Offset(w * 0.57f, h * 0.50f)

            // Left blue/cyan triangle
            val blueWing = Path().apply {
                moveTo(w * 0.12f, h * 0.06f)
                lineTo(center.x, center.y)
                lineTo(w * 0.12f, h * 0.94f)
                close()
            }
            // Top emerald green wing
            val greenWing = Path().apply {
                moveTo(w * 0.12f, h * 0.06f)
                lineTo(w * 0.74f, h * 0.38f)
                lineTo(center.x, center.y)
                close()
            }
            // Bottom ruby red wing
            val redWing = Path().apply {
                moveTo(w * 0.12f, h * 0.94f)
                lineTo(center.x, center.y)
                lineTo(w * 0.74f, h * 0.62f)
                close()
            }
            // Right golden tip
            val yellowTip = Path().apply {
                moveTo(w * 0.74f, h * 0.38f)
                lineTo(w * 0.95f, h * 0.50f)
                lineTo(w * 0.74f, h * 0.62f)
                lineTo(center.x, center.y)
                close()
            }

            drawPath(path = greenWing, color = Color(0xFF00D676))
            drawPath(path = redWing, color = Color(0xFFFF3A44))
            drawPath(path = blueWing, color = Color(0xFF00A8FF))
            drawPath(path = yellowTip, color = Color(0xFFFFC107))
        }
    }
}

@Composable
private fun GitHubLogoBadge(size: Dp = 44.dp) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF32383F), Color(0xFF161B22)),
                )
            )
            .border(1.4.dp, Color.White.copy(alpha = 0.25f), CircleShape),
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val w = this.size.width
            val h = this.size.height

            // Octocat silhouette (ears, head & shoulders)
            val octocat = Path().apply {
                moveTo(w * 0.35f, h * 0.94f)
                lineTo(w * 0.35f, h * 0.78f)
                // Tail curve on left
                cubicTo(w * 0.20f, h * 0.81f, w * 0.16f, h * 0.71f, w * 0.11f, h * 0.68f)
                cubicTo(w * 0.18f, h * 0.68f, w * 0.23f, h * 0.75f, w * 0.35f, h * 0.73f)
                // Left cheek & ear
                cubicTo(w * 0.19f, h * 0.67f, w * 0.14f, h * 0.50f, w * 0.20f, h * 0.33f)
                lineTo(w * 0.21f, h * 0.14f)
                lineTo(w * 0.36f, h * 0.23f)
                // Top crown
                cubicTo(w * 0.45f, h * 0.20f, w * 0.55f, h * 0.20f, w * 0.64f, h * 0.23f)
                // Right ear & cheek
                lineTo(w * 0.79f, h * 0.14f)
                lineTo(w * 0.80f, h * 0.33f)
                cubicTo(w * 0.86f, h * 0.50f, w * 0.81f, h * 0.67f, w * 0.65f, h * 0.73f)
                lineTo(w * 0.65f, h * 0.94f)
                close()
            }
            drawPath(path = octocat, color = Color.White)
            // Subtle inner dark outline accent on neck for extra sharpness
            drawCircle(
                color = Color.White.copy(alpha = 0.22f),
                radius = w * 0.52f,
                center = Offset(w * 0.5f, h * 0.5f),
                style = Stroke(width = 1.2f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
    }
}

@Composable
private fun AboutMetricItem(
    value: String,
    label: String,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AboutFeatureRow(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = accent.copy(alpha = 0.14f),
            modifier = Modifier.size(38.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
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
