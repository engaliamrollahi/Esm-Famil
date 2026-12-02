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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.ui.components.Game3DButton
import com.example.ui.components.Game3DSurfaceCard
import com.example.ui.components.SectionCrownHeader
import com.example.ui.components.bouncyPressScale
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
import com.example.ui.theme.TerracottaRose

private const val DEVELOPER_TELEGRAM_ID = "@EngAliAmr"
private const val DEVELOPER_TELEGRAM_URL = "https://t.me/EngAliAmr"
private const val DEVELOPER_GITHUB_DISPLAY = "github.com/EngAliAmr"
private const val DEVELOPER_GITHUB_URL = "https://github.com/EngAliAmr"

private data class VersionChangeEntry(
    val version: Int,
    val titleFa: String,
    val titleEn: String,
    val summaryFa: String,
    val summaryEn: String,
)

private val APP_CHANGELOG: List<VersionChangeEntry> = listOf(
    VersionChangeEntry(1, "انتشار اولیه بازی اسم فامیل", "Initial Esm Famil Release", "طراحی ۲۰ دسته‌بندی کامل، ۳۲ حرف الفبای فارسی، تایمر و رقابت با ربات هوشمند.", "Built 20 categories, 32 Persian letters, round timer, and AI Bot competition."),
    VersionChangeEntry(2, "بانک لغات و بخش تقلب و راهنما", "Word Bank, Cheat Sheet & Guide", "اضافه شدن بانک مثال‌ها برای تمام حروف، آموزش قوانین و داوری خودکار امتیازها.", "Added full word-bank examples, scoring guide, and automated answer refereeing."),
    VersionChangeEntry(3, "رقابت محلی و پروفایل بازیکن", "Local Multiplayer & Profile", "افزودن بازی دونفره با وای‌فای و بلوتوث، سطح‌بندی بازیکن، نشان‌ها و آمار دائمی.", "Added local Wi-Fi/Bluetooth multiplayer, player levels, badges, and persistent stats."),
    VersionChangeEntry(4, "موسیقی پس‌زمینه و دو‌زبانه‌سازی", "Background Music & English UI", "افزودن آهنگ ملایم پس‌زمینه و ترجمه کامل انگلیسی در سراسر برنامه.", "Added soothing background music and full English localization."),
    VersionChangeEntry(5, "بازطراحی صفحه درباره", "About Screen Redesign", "انتقال تب «درباره» به نوار اصلی کنار تنظیمات و افزودن معرفی سازنده با تصویر.", "Moved About tab next to Settings in main navigation with creator showcase."),
    VersionChangeEntry(6, "آماده‌سازی انتشار در گوگل‌پلی", "Google Play Bundling Fix", "بهینه‌سازی پیکربندی امضا و ساختار نسخه انتشار (AAB) برای گوگل پلی کنسول.", "Adjusted release signing and AAB bundle configuration for Play Console."),
    VersionChangeEntry(7, "تنظیم شماره نسخه کنسول", "Play Console Version Alignment", "هماهنگ‌سازی شماره نسخه و شناسه‌های بیلد برای انتشار بدون خطا.", "Aligned version code and build metadata for clean Play Console uploads."),
    VersionChangeEntry(8, "رفع خطای وضعیت MediaPlayer", "MediaPlayer State Fix", "برطرف شدن خطای setAudioAttributes در وضعیت نادرست هنگام پخش و توقف موسیقی.", "Fixed MediaPlayerNative state 8 audio-attributes lifecycle error."),
    VersionChangeEntry(9, "تالار ۱۰۰ اچیومنت", "100 Achievements Hall", "ساخت صفحه جدید اچیومنت‌ها با ۱۰۰ دستاورد متنوع، فیلتر و نوار پیشرفت کلی.", "Added Achievements grid tracking 100 distinct milestones with search & filters."),
    VersionChangeEntry(10, "اتصال به گوگل پلی گیمز", "Google Play Games Sync", "افزودن اتصال و همگام‌سازی اچیومنت‌ها با سرویس Google Play Games v2.", "Integrated Google Play Games v2 sign-in and cloud achievement syncing."),
    VersionChangeEntry(11, "بهبود آیکون و هویت بصری", "Visual Polish & Icon Update", "به‌روزرسانی آیکون سازگار (Adaptive Icon) و بهبود رنگ‌بندی تم‌های روشن و تاریک.", "Updated adaptive launcher icon and polished light/dark theme contrast."),
    VersionChangeEntry(12, "بهبود پایداری شبکه محلی", "Local Sync Stability", "رفع باگ‌های همگام‌سازی دکمه استاپ و بهبود کشف هم‌تیمی در شبکه محلی.", "Improved local network discovery and synchronized stop-round handling."),
    VersionChangeEntry(13, "بازگردانی آیکون اصلی اسم فامیل", "Classic Esm Famil Icon Restored", "بازگرداندن آیکون کلاسیک و اختصاصی اسم فامیل با طراحی فیروزه‌ای و طلایی.", "Restored the signature teal-and-gold Esm Famil adaptive launcher icon."),
    VersionChangeEntry(14, "بهبود چگالی و ناوبری صفحات", "Navigation & Layout Polish", "تنظیم فاصله‌گذاری استاندارد و بهینه‌سازی نمایش در گوشی‌ها و تبلت‌ها.", "Refined Material 3 spacing and responsive tablet NavigationRail layouts."),
    VersionChangeEntry(15, "خلوت‌سازی منو، افکت‌ها و انیمیشن‌ها", "Minimal Home, SFX & Animations", "انتقال تنظیمات، زبان و بخش‌های اضافه از منو به تنظیمات، حذف درباره از تنظیمات، افزودن آهنگ‌ها، افکت‌های برد/باخت و انیمیشن‌های جذاب.", "Decluttered Home menu, moved settings/rules out, added selectable music/SFX packs and win/lose animations."),
    VersionChangeEntry(16, "بهبود عیب‌یابی گوگل پلی گیمز", "Play Games Diagnostics Update", "نمایش کد خطای دقیق، بررسی نصب Play Games، نمایش شناسه بازی و پشتیبانی از PLAY_GAMES_PROJECT_ID.", "Added detailed Play Games error diagnostics, package check, and Secrets project ID support."),
    VersionChangeEntry(17, "تغییرات اخیر و ۲۰+ آهنگ و افکت", "Changelog & 20+ Audio Library", "افزودن تاریخچه تغییرات اخیر (نسخه ۱ تا ۱۷) در بخش درباره و اضافه شدن ۲۰ آهنگ متنوع بدون کپی‌رایت (شاد، ملایم، راک، پیانو و...) و ۸ بسته افکت صوتی.", "Added full v1–v17 changelog in About and expanded audio library to 20 multi-genre royalty-free music tracks & 8 SFX packs."),
    VersionChangeEntry(18, "طراحی سلطنتی و کاشی‌های چوبی حروف", "Royal Arena & Wood Tile Redesign", "بازطراحی کامل ظاهر برنامه با دکمه‌های سه‌بعدی، کاشی‌های چوبی حروف، گردونه حرف، لامپ نکته هوشمند و نوار دوئل زنده.", "Full visual & animation overhaul featuring 3D beveled buttons, carved wood letter tiles, spinning letter wheel, smart hint bulb & live VS duel arena."),
    VersionChangeEntry(19, "حالت‌های جدید هیبرید، توربو، وارانه، فینگلیش و انگلیسی", "5 New Game Variants", "افزودن ۵ سبک بازی جدید: هیبرید (دو حرف همزمان)، توربو (۱ دقیقه‌ای رندوم)، وارانه (نوشتن برعکس)، فینگلیش (تبدیل خودکار به فارسی) و انگلیسی (تبدیل الفبای فارسی به حروف انگلیسی).", "Added 5 new gameplay variants: Hybrid (2 simultaneous letters), Turbo (60s random), Reverse (backwards words), Finglish (auto-converted to Persian), and English letter mapping."),
    VersionChangeEntry(20, "آنلاین ابری، ۱۲ نفره شبکه محلی، گوگل پروفایل و بازطراحی درباره", "Cloud Online, 12P LAN, Google Profile & About Redesign", "راه‌اندازی بازی آنلاین ابری، ارتقای شبکه محلی تا ۱۲ بازیکن، انتخاب داور، ورود با گوگل، آپلود عکس و آواتارهای آماده، منوهای کشویی ویژگی‌ها و تغییرات در درباره به همراه تلگرام، گوگل‌پلی و گیت‌هاب.", "Launched Cloud Online rooms, 12-player LAN, pre-match Referee selection, Google profile photo/avatars, plus accordion Highlights & Changelog in About with Telegram, Google Play & GitHub links."),
    VersionChangeEntry(21, "اشتراک‌گذاری برنامه و خروجی فایل APK / XAPK / AAB", "App Sharing & APK/XAPK/AAB Export", "افزودن گزینه اشتراک‌گذاری برنامه در تنظیمات با ارسال مستقیم (شیر ایت، کویک‌شیر و...)، ذخیره خودکار فایل نصبی در سه فرمت APK، XAPK و AAB داخل پوشه دانلود و بهینه‌سازی حافظه و بایندر.", "Added Share App in Settings with direct sharing (Quick Share/nearby apps), automatic saving to Downloads in APK, XAPK, and AAB formats, and binder/storage stability fixes."),
    VersionChangeEntry(22, "حافظه آفلاین DataStore، جشن ۲۰/۲۰ و چالش روزانه جهانی", "Offline-First Cache, 20/20 Confetti & Daily Challenge", "افزودن کش محلی DataStore برای بازی بدون اینترنت و همگام‌سازی خودکار پیشرفت‌ها، افکت جشن کاغذرنگی هنگام تکمیل تمام ۲۰ دسته‌بندی، و بخش چالش روزانه با حرف یکتا، ۵ دسته‌بندی اختصاصی و جدول رده‌بندی جهانی.", "Added local-first DataStore caching for offline play & auto-sync, celebratory confetti animation on completing all 20 categories, and Daily Challenge (unique daily letter + 5 categories + Global Leaderboard rank)."),
    VersionChangeEntry(23, "هوش مصنوعی Gemini (داور هوشمند و کلمه‌ساز)", "Gemini AI Judge & Smart Word Finder", "اتصال رسمی به Gemini API از طریق Firebase AI Logic و App Check؛ افزودن داور هوشمند Gemini در صفحه نتایج دور برای بررسی و تایید کلمات غیرمتعارف و دستیار کلمه‌ساز + ترفندهای زنده در بخش تقلب.", "Integrated Gemini API via Firebase AI Logic and App Check: added Gemini AI Referee in round results to judge uncommon words and Gemini Word Finder + live letter coaching tips in the Word Bank."),
    VersionChangeEntry(24, "بازطراحی چراغ راهنمای هوشمند و تقلب ۵ ثانیه‌ای", "2-Stage Hint & Red Cheat Lightbulb", "نمایش چراغ راهنما فقط در حالت هوش مصنوعی؛ با لمس چراغ سبز ابتدا راهنمای کوتاه (مثلاً مس...) برای ۵ ثانیه نمایش داده شده سپس محو می‌شود و چراغ به حالت قرمز «تقلب» تبدیل می‌گردد تا در صورت نیاز کلمه دقیق را نمایش دهد.", "Restricted the hint lightbulb to AI mode only; tapping the green bulb shows a partial clue for 5 seconds before fading out and turning into a red Cheat bulb that reveals the exact word."),
    VersionChangeEntry(25, "بخش دسترسی‌ها و ثبت نظر مستقیم گوگل‌پلی در درباره", "Transparent Permissions & Google Play Review", "افزودن منوی «دسترسی‌ها» در بخش درباره با توضیح شفاف دلیل نیاز به اینترنت، وای‌فای، بلوتوث، مکان اندروید قدیمی، حافظه داخلی و انتخاب‌گر تصویر؛ به‌همراه بخش ثبت امتیاز و نظر مستقیم در گوگل‌پلی.", "Added a transparent Permissions breakdown in About covering internet, Wi-Fi, Bluetooth, legacy location, storage backup, and Photo Picker, plus a direct Google Play Rate & Review shortcut."),
    VersionChangeEntry(26, "رفع باگ ایمیل گوگل، پایداری جمنای و پلی گیمز", "Google Email, Gemini Fallback & Play Games Fix", "استخراج کامل ایمیل، نام و عکس گوگل از JWT و providerData و نمایش خطا/ایمیل در پروفایل و خانه؛ سوئیچ خودکار جمنای به gemini-3.5-flash-lite هنگام شلوغی مدل؛ و مقداردهی اولیه Play Games در ترد اصلی همراه با نمایش SHA-1.", "Fixed Google Sign-In email/profile persistence (JWT & providerData extraction + profile error banner), added automatic Gemini retry & failover to gemini-3.5-flash-lite under high demand, and initialized Play Games SDK on Main thread with SHA-1 diagnostics."),
    VersionChangeEntry(27, "بازطراحی استودیویی تنظیمات، فونت دلخواه و شخصی‌سازی کامل", "Settings Studio, Custom Fonts & Full Personalization", "بازطراحی مرتب تنظیمات با نوار خلاصه وضعیت، فیلتر دسته‌بندی‌ها و منوهای بازشونده؛ افزودن ۶ پالت رنگی، فرم گوشه کارت‌ها، ۶ فونت فارسی/مدرن آماده + انتخاب فونت دلخواه (.ttf/.otf) از فایل‌منیجر گوشی، تغییر اندازه متن، اسلایدر بلندی موزیک و افکت، لرزش لمسی، روشن ماندن صفحه در بازی، تایید قبل از استاپ و کاهش انیمیشن.", "Redesigned Settings with status summary strip, category filters & collapsible accordions; added 6 color palettes, card corner styles, 6 bundled fonts + custom TTF/OTF file manager font import, text size scaling, music/SFX volume sliders, haptics, keep-screen-on, stop confirmation & reduced motion."),
    VersionChangeEntry(28, "افزودن حالت جدید چلنجر (دو حرف اجباری)", "New Challenger Mode (Dual Mandatory Letters)", "افزودن حالت چلنجر: دو حرف تصادفی یا دلخواه انتخاب می‌شوند و هر کلمه باید شامل هر دو حرف در هر نقطه و با هر ترتیبی باشد (مثلاً «ا» و «ب» ← «آبتین» درست، «آرمین» غلط)؛ همراه با انتخاب دو حرف دستی در تنظیمات.", "Added Challenger mode: 2 random or manual letters are selected and every word must contain BOTH letters anywhere in any order (e.g., «ا» & «ب» → «آبتین» valid, «آرمین» invalid), plus dual manual letter selection in Settings."),
    VersionChangeEntry(29, "کارنامه پیشرفته بازیکن و تحلیل رفتاری ۳۲ حرف", "Advanced Player Report Card & 32-Letter Analytics", "جداسازی کامل بخش آمار و کارنامه از بخش بازنشانی در تنظیمات؛ ثبت دقیق برد، تساوی و باخت، میانگین زمان کل بازی و هر دور، سرعت تایپ (ثانیه به ازای کلمه) و درصد مهارت در تک‌تک ۳۲ حرف الفبای فارسی با تحلیل رفتاری و نمره کارنامه؛ و حذف اسامی بازی‌های دیگر از متن و طراحی برنامه.", "Separated Player Report Card from Settings Reset; added Wins/Draws/Losses breakdown, match & round timing telemetry, response speed (sec/word) and mastery % across all 32 Persian letters, behavioral playstyle grading, and removed third-party game names."),
)

@Composable
fun AboutScreen(
    modifier: Modifier = Modifier,
    onShowMessage: (String) -> Unit = {},
) {
    val scrollState = rememberScrollState()
    val lang = currentAppLanguage()
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val clipboard = LocalClipboardManager.current

    val versionDisplay = formatDigits(BuildConfig.VERSION_NAME, lang)
    var featuresExpanded by rememberSaveable { mutableStateOf(false) }
    var changelogExpanded by rememberSaveable { mutableStateOf(false) }
    var permissionsExpanded by rememberSaveable { mutableStateOf(false) }
    var newestFirst by rememberSaveable { mutableStateOf(true) }

    val orderedChangelog = remember(newestFirst) {
        if (newestFirst) APP_CHANGELOG.asReversed() else APP_CHANGELOG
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

            // Accordion 1: App Highlights & Features (Collapsible Dropdown Menu)
            ExpandableSectionCard(
                title = tr("ویژگی‌ها و امکانات برنامه", "App Features & Highlights"),
                subtitle = if (featuresExpanded) {
                    tr("برای بستن لمس کنید", "Tap to collapse")
                } else {
                    tr("برای مشاهده قابلیت‌ها لمس کنید • ۷ ویژگی شاخص", "Tap to expand • 7 key highlights")
                },
                badgeText = formatNum(7),
                icon = Icons.Rounded.AutoAwesome,
                accentColor = PersianTeal,
                expanded = featuresExpanded,
                onToggle = { featuresExpanded = !featuresExpanded },
                toggleTestTag = "about_features_toggle",
                cardTestTag = "about_features_card",
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 6.dp),
                ) {
                    AboutFeatureRow(
                        icon = Icons.Rounded.Spellcheck,
                        accent = PersianTeal,
                        title = tr("پوشش کامل ۲۰ دسته‌بندی و ۳۲ حرف", "20 Rich Categories & 32 Letters"),
                        subtitle = tr(
                            "از اسم، فامیل، غذا و شهر تا مشاهیر، ورزش، فیلم ایرانی و انیمیشن با کتابخانه تقلب فارسی، انگلیسی و فینگلیش.",
                            "From names, food & cities to celebrities, sports & cinema, paired with Persian, English & Finglish word banks.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.AutoAwesome,
                        accent = LapisBlue,
                        title = tr("۶ سبک بازی: کلاسیک تا فینگلیش و وارانه", "6 Variants: Classic to Reverse & Finglish"),
                        subtitle = tr(
                            "حالت‌های کلاسیک، هیبرید (دوحرفی)، توربو (۱ دقیقه‌ای)، وارانه، فینگلیش با تبدیل خودکار و نگاشت حروف انگلیسی.",
                            "Play Classic, Hybrid (2 letters), Turbo (60s), Reverse, auto-converted Finglish, and English letter mapping.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.SmartToy,
                        accent = EmeraldPlay,
                        title = tr("رقابت با ربات، شبکه محلی ۱۲ نفره و آنلاین ابری", "AI Duel, 12-Player LAN & Cloud Online"),
                        subtitle = tr(
                            "ربات هوشمند ۳ سطحه، شبکه محلی وای‌فای و بلوتوث تا ۱۲ بازیکن و اتاق‌های آنلاین ۶ رقمی با داور انتخابی.",
                            "Challenge 3-tier AI, host up to 12 players over Wi-Fi/Bluetooth LAN, or play Cloud Online rooms with referee control.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.AccountCircle,
                        accent = SaffronGold,
                        title = tr("پروفایل گوگل، عکس شخصی و ۸ آواتار آماده", "Google Profile, Photo Upload & 8 Avatars"),
                        subtitle = tr(
                            "ورود خودکار با گوگل، آپلود تصویر از گالری با نمایش در بازی آنلاین و شبکه، یا انتخاب آواتارهای اختصاصی.",
                            "Sign in with Google, upload a gallery photo synced to LAN/Online lobbies, or pick from 8 illustrated avatars.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.EmojiEvents,
                        accent = TerracottaRose,
                        title = tr("۱۰۰ اچیومنت و اتصال به گوگل پلی گیمز", "100 Achievements & Google Play Games"),
                        subtitle = tr(
                            "سیستم سطح‌بندی، نوار بردهای پیاپی و همگام‌سازی دستاوردها با حساب Google Play Games.",
                            "Level progression, win streaks, and cloud achievement syncing with Google Play Games v2.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.MusicNote,
                        accent = PersianTeal,
                        title = tr("۲۰+ آهنگ پس‌زمینه و ۸ بسته افکت صوتی", "20+ Music Tracks & 8 SFX Packs"),
                        subtitle = tr(
                            "موسیقی‌های بدون کپی‌رایت در سبک‌های سنتی، پیانو، جاز، لو-فای و هیجانی به همراه افکت‌های برد و باخت.",
                            "20 royalty-free tracks across Persian lute, piano, lo-fi, jazz & arcade styles plus 8 selectable SFX packs.",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.Public,
                        accent = EmeraldPlay,
                        title = tr("چالش روزانه جهانی، حافظه آفلاین و خروجی نصبی", "Daily Global Challenge, Offline Cache & Export"),
                        subtitle = tr(
                            "چالش روزانه ۵ دسته‌بندی با رتبه‌بندی جهانی، بازی کامل بدون اینترنت با DataStore، جشن تکمیل ۲۰/۲۰ و ذخیره APK/XAPK/AAB.",
                            "Daily 5-category challenge with Global Rank, offline DataStore play & auto-sync, 20/20 confetti, and APK/XAPK/AAB export.",
                        ),
                    )
                }
            }

            // Accordion 2: Recent Changes & Changelog (Collapsible Dropdown Menu)
            ExpandableSectionCard(
                title = tr("تغییرات اخیر (نسخه ۱ تا $versionDisplay)", "Recent Changes (v1 – v$versionDisplay)"),
                subtitle = if (changelogExpanded) {
                    tr("تاریخچه کامل به‌روزرسانی‌ها • برای بستن لمس کنید", "Full update history • Tap to collapse")
                } else {
                    tr("مشاهده تاریخچه نسخه‌های ۱ تا $versionDisplay با لمس این منو", "Tap to view all version notes from v1 to v$versionDisplay")
                },
                badgeText = tr("ن $versionDisplay", "v$versionDisplay"),
                icon = Icons.Rounded.History,
                accentColor = RoyalGold,
                expanded = changelogExpanded,
                onToggle = { changelogExpanded = !changelogExpanded },
                toggleTestTag = "about_changelog_toggle",
                cardTestTag = "about_changelog_card",
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(top = 6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = tr("فهرست نسخه‌های منتشرشده:", "Release timeline:"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        val latestVerNum = formatNum(APP_CHANGELOG.last().version)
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
                                        tr("از $latestVerNum به ۱", "${APP_CHANGELOG.last().version} → 1")
                                    } else {
                                        tr("از ۱ به $latestVerNum", "1 → ${APP_CHANGELOG.last().version}")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            },
                            modifier = Modifier.testTag("changelog_sort_chip"),
                        )
                    }

                    orderedChangelog.forEach { entry ->
                        val isLatest = entry.version == APP_CHANGELOG.last().version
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
                badgeText = formatNum(6),
                icon = Icons.Rounded.Security,
                accentColor = LapisBlue,
                expanded = permissionsExpanded,
                onToggle = { permissionsExpanded = !permissionsExpanded },
                toggleTestTag = "about_permissions_toggle",
                cardTestTag = "about_permissions_card",
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(top = 6.dp),
                ) {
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
                            "برای بازی آنلاین ابری با دوستان، چالش روزانه جهانی، رده‌بندی، ورود با گوگل و هوش مصنوعی Gemini.",
                            "Needed for Cloud Online rooms, Daily Global Leaderboard, Google Sign-In, and Gemini AI features.",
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
                horizontalArrangement = Arrangement.spacedBy(10.dp),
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
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = accentColor.copy(alpha = 0.16f),
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (expanded) tr("بستن منو", "Collapse section") else tr("باز کردن منو", "Expand section"),
                    tint = accentColor,
                    modifier = Modifier
                        .size(26.dp)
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
