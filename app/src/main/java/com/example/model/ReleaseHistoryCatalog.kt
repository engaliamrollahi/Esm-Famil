package com.example.model

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.roundToInt

data class VersionChangeEntry(
    val version: Int,
    val releaseGregorianDate: String,
    val titleFa: String,
    val titleEn: String,
    val summaryFa: String,
    val summaryEn: String,
) {
    fun localizedDate(language: AppLanguage): String {
        val parsed = PersianCalendarHelper.parseGregorianDate(releaseGregorianDate)
            ?: return releaseGregorianDate
        val (gy, gm, gd) = parsed
        return when {
            language.isPersian -> PersianCalendarHelper.gregorianToJalali(gy, gm, gd).formatForDisplay(language)
            else -> releaseGregorianDate
        }
    }
}

data class ReleaseCadenceStats(
    val latestVersion: Int,
    val latestDateFa: String,
    val latestDateEn: String,
    val activeDaysCount: Int,
    val avgUpdatesPerDay: Float,
    val avgHoursBetweenUpdates: Float,
    val recentThreeAvgDays: Float,
    val recentFiveAvgDays: Float,
    val estimatedNextDateFa: String,
    val estimatedNextDateEn: String,
    val recentEntriesSummary: String,
)

data class ChangelogBatch(
    val startVersion: Int,
    val endVersion: Int,
    val entries: List<VersionChangeEntry>,
    val briefSummaryFa: String,
    val briefSummaryEn: String,
) {
    val key: String get() = "${startVersion}_$endVersion"

    fun localizedDateSpan(language: AppLanguage): String {
        val first = entries.firstOrNull()?.localizedDate(language).orEmpty()
        val last = entries.lastOrNull()?.localizedDate(language).orEmpty()
        return if (first == last || last.isBlank()) first else "$first – $last"
    }
}

object ReleaseHistoryCatalog {

    val entries: List<VersionChangeEntry> = listOf(
        // Day 1: 2026-11-22 (۱۴۰۵/۰۹/۰۱ - ۱ آذر)
        VersionChangeEntry(1, "2026-11-22", "انتشار اولیه بازی اسم فامیل", "Initial Esm Famil Release", "طراحی ۲۰ دسته‌بندی کامل، ۳۲ حرف الفبای فارسی، تایمر و رقابت با ربات هوشمند.", "Built 20 categories, 32 Persian letters, round timer, and AI Bot competition."),
        VersionChangeEntry(2, "2026-11-22", "بانک لغات و بخش تقلب و راهنما", "Word Bank, Cheat Sheet & Guide", "اضافه شدن بانک مثال‌ها برای تمام حروف، آموزش قوانین و داوری خودکار امتیازها.", "Added full word-bank examples, scoring guide, and automated answer refereeing."),
        VersionChangeEntry(3, "2026-11-22", "رقابت محلی و پروفایل بازیکن", "Local Multiplayer & Profile", "افزودن بازی دونفره با وای‌فای و بلوتوث، سطح‌بندی بازیکن، نشان‌ها و آمار دائمی.", "Added local Wi-Fi/Bluetooth multiplayer, player levels, badges, and persistent stats."),

        // Day 2: 2026-11-23 (۱۴۰۵/۰۹/۰۲)
        VersionChangeEntry(4, "2026-11-23", "موسیقی پس‌زمینه و دو‌زبانه‌سازی", "Background Music & English UI", "افزودن آهنگ ملایم پس‌زمینه و ترجمه کامل انگلیسی در سراسر برنامه.", "Added soothing background music and full English localization."),
        VersionChangeEntry(5, "2026-11-23", "بازطراحی صفحه درباره", "About Screen Redesign", "انتقال تب «درباره» به نوار اصلی کنار تنظیمات و افزودن معرفی سازنده با تصویر.", "Moved About tab next to Settings in main navigation with creator showcase."),
        VersionChangeEntry(6, "2026-11-23", "آماده‌سازی انتشار در گوگل‌پلی", "Google Play Bundling Fix", "بهینه‌سازی پیکربندی امضا و ساختار نسخه انتشار (AAB) برای گوگل پلی کنسول.", "Adjusted release signing and AAB bundle configuration for Play Console."),

        // Day 3: 2026-11-24 (۱۴۰۵/۰۹/۰۳)
        VersionChangeEntry(7, "2026-11-24", "تنظیم شماره نسخه کنسول", "Play Console Version Alignment", "هماهنگ‌سازی شماره نسخه و شناسه‌های بیلد برای انتشار بدون خطا.", "Aligned version code and build metadata for clean Play Console uploads."),
        VersionChangeEntry(8, "2026-11-24", "رفع خطای وضعیت MediaPlayer", "MediaPlayer State Fix", "برطرف شدن خطای setAudioAttributes در وضعیت نادرست هنگام پخش و توقف موسیقی.", "Fixed MediaPlayerNative state 8 audio-attributes lifecycle error."),
        VersionChangeEntry(9, "2026-11-24", "تالار ۱۰۰ اچیومنت", "100 Achievements Hall", "ساخت صفحه جدید اچیومنت‌ها با ۱۰۰ دستاورد متنوع، فیلتر و نوار پیشرفت کلی.", "Added Achievements grid tracking 100 distinct milestones with search & filters."),

        // Day 4: 2026-11-25 (۱۴۰۵/۰۹/۰۴)
        VersionChangeEntry(10, "2026-11-25", "اتصال به گوگل پلی گیمز", "Google Play Games Sync", "افزودن اتصال و همگام‌سازی اچیومنت‌ها با سرویس Google Play Games v2.", "Integrated Google Play Games v2 sign-in and cloud achievement syncing."),
        VersionChangeEntry(11, "2026-11-25", "بهبود آیکون و هویت بصری", "Visual Polish & Icon Update", "به‌روزرسانی آیکون سازگار (Adaptive Icon) و بهبود رنگ‌بندی تم‌های روشن و تاریک.", "Updated adaptive launcher icon and polished light/dark theme contrast."),

        // Day 5: 2026-11-26 (۱۴۰۵/۰۹/۰۵)
        VersionChangeEntry(12, "2026-11-26", "بهبود پایداری شبکه محلی", "Local Sync Stability", "رفع باگ‌های همگام‌سازی دکمه استاپ و بهبود کشف هم‌تیمی در شبکه محلی.", "Improved local network discovery and synchronized stop-round handling."),
        VersionChangeEntry(13, "2026-11-26", "بازگردانی آیکون اصلی اسم فامیل", "Classic Esm Famil Icon Restored", "بازگرداندن آیکون کلاسیک و اختصاصی اسم فامیل با طراحی فیروزه‌ای و طلایی.", "Restored the signature teal-and-gold Esm Famil adaptive launcher icon."),
        VersionChangeEntry(14, "2026-11-26", "بهبود چگالی و ناوبری صفحات", "Navigation & Layout Polish", "تنظیم فاصله‌گذاری استاندارد و بهینه‌سازی نمایش در گوشی‌ها و تبلت‌ها.", "Refined Material 3 spacing and responsive tablet NavigationRail layouts."),

        // Day 6: 2026-11-27 (۱۴۰۵/۰۹/۰۶)
        VersionChangeEntry(15, "2026-11-27", "خلوت‌سازی منو، افکت‌ها و انیمیشن‌ها", "Minimal Home, SFX & Animations", "انتقال تنظیمات، زبان و بخش‌های اضافه از منو به تنظیمات، حذف درباره از تنظیمات، افزودن آهنگ‌ها، افکت‌های برد/باخت و انیمیشن‌های جذاب.", "Decluttered Home menu, moved settings/rules out, added selectable music/SFX packs and win/lose animations."),
        VersionChangeEntry(16, "2026-11-27", "بهبود عیب‌یابی گوگل پلی گیمز", "Play Games Diagnostics Update", "نمایش کد خطای دقیق، بررسی نصب Play Games، نمایش شناسه بازی و پشتیبانی از PLAY_GAMES_PROJECT_ID.", "Added detailed Play Games error diagnostics, package check, and Secrets project ID support."),
        VersionChangeEntry(17, "2026-11-27", "تغییرات اخیر و ۲۰+ آهنگ و افکت", "Changelog & 20+ Audio Library", "افزودن تاریخچه تغییرات اخیر (نسخه ۱ تا ۱۷) در بخش درباره و اضافه شدن ۲۰ آهنگ متنوع بدون کپی‌رایت (شاد، ملایم، راک، پیانو و...) و ۸ بسته افکت صوتی.", "Added full changelog in About and expanded audio library to 20 multi-genre royalty-free music tracks & 8 SFX packs."),

        // Day 7: 2026-11-28 (۱۴۰۵/۰۹/۰۷)
        VersionChangeEntry(18, "2026-11-28", "طراحی سلطنتی و کاشی‌های چوبی حروف", "Royal Arena & Wood Tile Redesign", "بازطراحی کامل ظاهر برنامه با دکمه‌های سه‌بعدی، کاشی‌های چوبی حروف، گردونه حرف، لامپ نکته هوشمند و نوار دوئل زنده.", "Full visual & animation overhaul featuring 3D beveled buttons, carved wood letter tiles, spinning letter wheel, smart hint bulb & live VS duel arena."),
        VersionChangeEntry(19, "2026-11-28", "حالت‌های جدید هیبرید، توربو، وارانه، فینگلیش و انگلیسی", "5 New Game Variants", "افزودن ۵ سبک بازی جدید: هیبرید (دو حرف همزمان)، توربو (۱ دقیقه‌ای رندوم)، وارانه (نوشتن برعکس)، فینگلیش (تبدیل خودکار به فارسی) و انگلیسی (تبدیل الفبای فارسی به حروف انگلیسی).", "Added 5 new gameplay variants: Hybrid (2 simultaneous letters), Turbo (60s random), Reverse (backwards words), Finglish (auto-converted to Persian), and English letter mapping."),

        // Day 8: 2026-11-29 (۱۴۰۵/۰۹/۰۸)
        VersionChangeEntry(20, "2026-11-29", "آنلاین ابری، ۱۲ نفره شبکه محلی، گوگل پروفایل و بازطراحی درباره", "Cloud Online, 12P LAN, Google Profile & About Redesign", "راه‌اندازی بازی آنلاین ابری، ارتقای شبکه محلی تا ۱۲ بازیکن، انتخاب داور، ورود با گوگل، آپلود عکس و آواتارهای آماده، منوهای کشویی ویژگی‌ها و تغییرات در درباره به همراه گوگل‌پلی و گیت‌هاب.", "Launched Cloud Online rooms, 12-player LAN, pre-match Referee selection, Google profile photo/avatars, plus accordion Highlights & Changelog in About with Google Play & GitHub links."),
        VersionChangeEntry(21, "2026-11-29", "اشتراک‌گذاری برنامه و خروجی فایل APK / XAPK / AAB", "App Sharing & APK/XAPK/AAB Export", "افزودن گزینه اشتراک‌گذاری برنامه در تنظیمات با ارسال مستقیم (شیر ایت، کویک‌شیر و...)، ذخیره خودکار فایل نصبی در سه فرمت APK، XAPK و AAB داخل پوشه دانلود و بهینه‌سازی حافظه و بایندر.", "Added Share App in Settings with direct sharing (Quick Share/nearby apps), automatic saving to Downloads in APK, XAPK, and AAB formats, and binder/storage stability fixes."),
        VersionChangeEntry(22, "2026-11-29", "حافظه آفلاین DataStore، جشن ۲۰/۲۰ و چالش روزانه جهانی", "Offline-First Cache, 20/20 Confetti & Daily Challenge", "افزودن کش محلی DataStore برای بازی بدون اینترنت و همگام‌سازی خودکار پیشرفت‌ها، افکت جشن کاغذرنگی هنگام تکمیل تمام ۲۰ دسته‌بندی، و بخش چالش روزانه با حرف یکتا، ۵ دسته‌بندی اختصاصی و جدول رده‌بندی جهانی.", "Added local-first DataStore caching for offline play & auto-sync, celebratory confetti animation on completing all 20 categories, and Daily Challenge (unique daily letter + 5 categories + Global Leaderboard rank)."),

        // Day 9: 2026-11-30 (۱۴۰۵/۰۹/۰۹)
        VersionChangeEntry(23, "2026-11-30", "هوش مصنوعی Gemini (داور هوشمند و کلمه‌ساز)", "Gemini AI Judge & Smart Word Finder", "اتصال رسمی به Gemini API از طریق Firebase AI Logic و App Check؛ افزودن داور هوشمند Gemini در صفحه نتایج دور برای بررسی و تایید کلمات غیرمتعارف و دستیار کلمه‌ساز + ترفندهای زنده در بخش تقلب.", "Integrated Gemini API via Firebase AI Logic and App Check: added Gemini AI Referee in round results to judge uncommon words and Gemini Word Finder + live letter coaching tips in the Word Bank."),
        VersionChangeEntry(24, "2026-11-30", "بازطراحی چراغ راهنمای هوشمند و تقلب ۵ ثانیه‌ای", "2-Stage Hint & Red Cheat Lightbulb", "نمایش چراغ راهنما فقط در حالت هوش مصنوعی؛ با لمس چراغ سبز ابتدا راهنمای کوتاه (مثلاً مس...) برای ۵ ثانیه نمایش داده شده سپس محو می‌شود و چراغ به حالت قرمز «تقلب» تبدیل می‌گردد تا در صورت نیاز کلمه دقیق را نمایش دهد.", "Restricted the hint lightbulb to AI mode only; tapping the green bulb shows a partial clue for 5 seconds before fading out and turning into a red Cheat bulb that reveals the exact word."),
        VersionChangeEntry(25, "2026-11-30", "بخش دسترسی‌ها و ثبت نظر مستقیم گوگل‌پلی در درباره", "Transparent Permissions & Google Play Review", "افزودن منوی «دسترسی‌ها» در بخش درباره با توضیح شفاف دلیل نیاز به اینترنت، وای‌فای، بلوتوث، مکان اندروید قدیمی، حافظه داخلی و انتخاب‌گر تصویر؛ به‌همراه بخش ثبت امتیاز و نظر مستقیم در گوگل‌پلی.", "Added a transparent Permissions breakdown in About covering internet, Wi-Fi, Bluetooth, legacy location, storage backup, and Photo Picker, plus a direct Google Play Rate & Review shortcut."),

        // Day 10: 2026-12-01 (۱۴۰۵/۰۹/۱۰)
        VersionChangeEntry(26, "2026-12-01", "رفع باگ ایمیل گوگل، پایداری جمنای و پلی گیمز", "Google Email, Gemini Fallback & Play Games Fix", "استخراج کامل ایمیل، نام و عکس گوگل از JWT و providerData و نمایش خطا/ایمیل در پروفایل و خانه؛ سوئیچ خودکار جمنای به gemini-3.5-flash-lite هنگام شلوغی مدل؛ و مقداردهی اولیه Play Games در ترد اصلی همراه با نمایش SHA-1.", "Fixed Google Sign-In email/profile persistence (JWT & providerData extraction + profile error banner), added automatic Gemini retry & failover to gemini-3.5-flash-lite under high demand, and initialized Play Games SDK on Main thread with SHA-1 diagnostics."),
        VersionChangeEntry(27, "2026-12-01", "بازطراحی استودیویی تنظیمات، فونت دلخواه و شخصی‌سازی کامل", "Settings Studio, Custom Fonts & Full Personalization", "بازطراحی مرتب تنظیمات با نوار خلاصه وضعیت، فیلتر دسته‌بندی‌ها و منوهای بازشونده؛ افزودن ۶ پالت رنگی، فرم گوشه کارت‌ها، ۶ فونت فارسی/مدرن آماده + انتخاب فونت دلخواه (.ttf/.otf) از فایل‌منیجر گوشی، تغییر اندازه متن، اسلایدر بلندی موزیک و افکت، لرزش لمسی، روشن ماندن صفحه در بازی، تایید قبل از استاپ و کاهش انیمیشن.", "Redesigned Settings with status summary strip, category filters & collapsible accordions; added 6 color palettes, card corner styles, 6 bundled fonts + custom TTF/OTF file manager font import, text size scaling, music/SFX volume sliders, haptics, keep-screen-on, stop confirmation & reduced motion."),
        VersionChangeEntry(28, "2026-12-01", "افزودن حالت جدید چلنجر (دو حرف اجباری)", "New Challenger Mode (Dual Mandatory Letters)", "افزودن حالت چلنجر: دو حرف تصادفی یا دلخواه انتخاب می‌شوند و هر کلمه باید شامل هر دو حرف در هر نقطه و با هر ترتیبی باشد (مثلاً «ا» و «ب» ← «آبتین» درست، «آرمین» غلط)؛ همراه با انتخاب دو حرف دستی در تنظیمات.", "Added Challenger mode: 2 random or manual letters are selected and every word must contain BOTH letters anywhere in any order (e.g., «ا» & «ب» → «آبتین» valid, «آرمین» invalid), plus dual manual letter selection in Settings."),

        // Day 11: 2026-12-02 (۱۴۰۵/۰۹/۱۱)
        VersionChangeEntry(29, "2026-12-02", "هوش مصنوعی همه‌جا، روخوانی صوتی، سکه و انرژی قهوه", "Gemini Everywhere, AI Read-Aloud, Coins & Coffee Energy", "گسترش هوش مصنوعی Gemini به کارنامه (مربی تحلیلگر)، راهنمای هوشمند، مشاور تنظیمات و همیار بازی تک‌نفره همراه با دکمه خواندن صوتی (TTS)؛ افزودن سیستم سکه طلا (۱۰۰ برد/۵۰ تساوی/۱۰ باخت + ۱ سکه به ازای هر امتیاز + جایزه اچیومنت)، نوار انرژی قهوه روزانه (۱۰ بازی در روز با گزینه استراحت یا نوشابه انرژی‌زا) و تکمیل ۱۶ ویژگی در درباره.", "Expanded Gemini AI into Report Card coaching, interactive Guide Q&A, Settings Advisor & Solo Match Companion with TTS Read-Aloud; launched Gold Coins economy (100 win/50 draw/10 loss + 1/pt + Achievement rewards), Daily Coffee Energy (10/day with Rest/Energy Drink dialog) & 16 detailed highlights in About."),
        VersionChangeEntry(30, "2026-12-02", "بازطراحی آواتارهای سه‌بعدی و قهرمانان بازی + کارنامه پیشرفته", "3D Character Avatars, Game Heroes & Analytics Separation", "بازطراحی کامل آواتارهای سه‌بعدی زن و مرد و افزودن ۱۲ قهرمان بازی‌های معروف؛ تفکیک آمار از بخش بازنشانی و ارتقای کارنامه تحلیلی.", "Redesigned 3D male & female character avatars plus 12 iconic game heroes; separated analytics from reset controls with deep letter diagnostics."),
        VersionChangeEntry(31, "2026-12-02", "پروفایل شمسی، جنسیت، سن خودکار و شفافیت حریم خصوصی", "Solar Hijri Profile, Gender, Auto Age & Privacy Note", "افزودن جنسیت، تاریخ تولد شمسی و محاسبه خودکار سن تا امروز در پروفایل؛ شفاف‌سازی حریم خصوصی مبنی بر تاثیر صرف سن و جنسیت در دیالوگ‌ها (بدون هیچ اثری بر گیم‌پلی).", "Added Gender, Solar Hijri birth date & auto-calculated current age to Profile, and Privacy clarification that demographics affect dialogues only—never gameplay."),
        VersionChangeEntry(32, "2026-12-02", "خلاصه جمنای در درباره، پیش‌بینی نسخه بعدی و کارنامه پیشرفته", "Gemini About Summaries, Next-Update Forecast & Pro Report Card", "افزودن دکمه‌های جمنای AI برای خلاصه‌سازی ویژگی‌ها، تغییرات، حریم خصوصی و پیش‌بینی نسخه بعدی؛ ثبت تاریخ شمسی/میلادی برای تمام نسخه‌ها؛ و ارتقای کارنامه با تحلیل قدرت مودها، شمارش راهنما و تقلب در هر حرف و رده‌بندی ۱ تا ۱۰ پرتکرارترین کلمات.", "Added Gemini AI summarize badges inside About accordions plus Next Version forecast, localized Solar Hijri / Gregorian update dates, and upgraded Report Card with mode/variant strength, per-letter hint & cheat telemetry, and Top 10 repeated words."),
        VersionChangeEntry(33, "2026-12-02", "تنظیمات هوش مصنوعی، هشدار VPN و اصلاح ورود گوگل", "AI Settings Studio, VPN Warning & Google OAuth Fix", "افزودن بخش اختصاصی شخصی‌سازی هوش مصنوعی Gemini در تنظیمات (انتخاب مدل، سرعت/عمق تفکر، سبک پاسخ، خلاقیت و روخوانی خودکار)، بررسی زنده وضعیت VPN با هشدار استفاده از تحریم‌شکن هنگام خاموش بودن، تصحیح تاریخ‌های کل تغییرات و حذف درخواست‌های مسدودشده ۴۰۳ گوگل.", "Added dedicated Gemini AI customization in Settings (model, thinking speed, response style, creativity & auto read-aloud), live VPN status check with sanction-bypass warning when disabled, updated release dates, and fix for Google OAuth 403 error."),

        // Day 12: 2026-12-03 (۱۴۰۵/۰۹/۱۲)
        VersionChangeEntry(34, "2026-12-03", "همگام‌سازی نسخه انتشار گوگل‌پلی", "Play Console Release Alignment", "تنظیم شماره بیلد ۳۴ برای انتشار پایدار در گوگل‌پلی کنسول.", "Aligned build version code 34 for Play Console publishing."),
        VersionChangeEntry(35, "2026-12-03", "پشتیبانی از ChatGPT در کنار جمنای و انتخاب مدل در تنظیمات", "ChatGPT + Gemini Dual-AI Studio", "افزودن هوش مصنوعی OpenAI ChatGPT (مدل‌های GPT-4o mini، GPT-4o، GPT-4.1 mini و o4-mini) در کنار گوگل جمنای با قابلیت انتخاب سرویس و مدل دلخواه در تنظیمات و اتصال یکپارچه به کلمه‌ساز، داوری، کارنامه، راهنما، مشاور تنظیمات و خلاصه درباره.", "Added OpenAI ChatGPT (GPT-4o mini, GPT-4o, GPT-4.1 mini & o4-mini) alongside Google Gemini with live provider & model selection in Settings across Word Finder, Round Judge, Report Card, Guide, Settings Advisor & About."),
        VersionChangeEntry(36, "2026-12-03", "خلوت‌سازی صفحه اصلی و نوار سکه و انرژی", "Decluttered Home & Top Coins/Energy Bar", "حذف کادرهای اضافه در صفحه اصلی (بنر، پروفایل، امتیاز، اچیومنت و کادر انرژی)؛ حفظ نوار ساده سکه در سمت راست و نوار انرژی قهوه در سمت چپ بالا همراه با چالش روزانه و انتخاب میدان رقابت.", "Streamlined Home Screen by removing redundant banners, account/stats cards, achievements card & energy box; kept a clean top bar (Coins right, Coffee Energy bar left) directly above Daily Challenge and Arena Mode."),
        VersionChangeEntry(37, "2026-12-03", "بازیابی افزایشی انرژی قهوه و بوست ۱۵تایی نارنجی", "Progressive Energy Timer, 3-Mode Coffee Popup & 15 Orange Boost", "افزودن سیستم بازیابی افزایشی انرژی (۱، ۳، ۵ تا ۱۹ دقیقه تا تکمیل ۱۰ انرژی)، پنجره هوشمند سه‌شرطی با لمس آیکون قهوه (انرژی کامل، کمتر از ۱۰ با «قهوه خوردم +۱» و خروج، یا ۰ با خروج/قهوه/نوشابه انرژی‌زا) و دریافت ۱۵ انرژی با نوار نارنجی تا رسیدن دوباره به ۱۰.", "Added progressive odd-minute energy recovery (1, 3, 5... 19 min up to 10), 3-condition Coffee icon popup (Full notice; <10 with Coffee +1 & Exit; 0 with Exit, Coffee +1 & 15 Energy Drink), and orange energy bar boost from 15 down until reaching 10."),

        // Day 13: 2026-12-04 (۱۴۰۵/۰۹/۱۳)
        VersionChangeEntry(38, "2026-12-04", "زبان فارسی خودمونی و دیالوگ‌های خنده‌دار بر اساس سن و جنسیت", "Colloquial Humorous Persian & Age/Gender Tone Adaptation", "افزودن زبان «فارسی خودمونی» در کنار فارسی رسمی و انگلیسی با متن‌ها و دیالوگ‌های طنز و صمیمی در سراسر برنامه و هوش مصنوعی؛ تنظیم خودکار لحن دیالوگ‌ها بر اساس سن و جنسیت کاربر (و بدون تغییر در صورت تعیین‌نشدن سن و جنسیت).", "Added Colloquial Humorous Persian («فارسی خودمونی») alongside standard Persian and English with witty, playful UI & AI dialogues dynamically tailored to player age and gender (staying unchanged when age and gender are unspecified)."),
        VersionChangeEntry(39, "2026-12-04", "تنظیمات ۷گانه لحن صحبت هوش مصنوعی (از رسمی تا دختر کوچولو، لاتی و دهه هشتادی)", "7 AI Speech Tones (Formal, Creative, Educational, Funny, Baby-Talk, Lati & 80s Gen-Z)", "افزودن انتخاب‌گر تخصصی لحن صحبت هوش مصنوعی در تنظیمات با ۷ شخصیت متمایز: رسمی، خلاقانه، آموزنده، خنده‌دار، دختر کوچولو (اوجولات و نینی)، لاتی (مشتی و ملوان کشتی) و دهه هشتادی (رل، اکس، پیک‌می و وایب) همراه با پیش‌نمایش زنده و اعمال در تمامی بخش‌های جمنای و چت‌جی‌پی‌تی.", "Added dedicated AI Speech Tone customization in Settings with 7 distinct personas—Formal, Creative, Educational, Funny, Little Girl baby-talk, Lati street slang, and 80s Gen-Z—complete with live tone previews across both Gemini and ChatGPT."),
        VersionChangeEntry(40, "2026-12-04", "ورود با نام کاربری و رمز عبور + تایید دو مرحله‌ای ۶ رقمی و ۹۳ آواتار ژانر بازی", "Username/Password Auth with 2FA OTP & 93 Categorized Game Hero Avatars", "افزودن کادر ورود و ثبت‌نام با نام کاربری، رمز عبور و اجبار حداقل یکی از موبایل یا ایمیل (همراه با ورود گوگل در پایین کادر) و تایید دو مرحله‌ای ۶ رقمی با انتخاب کاربر (ایمیل یا پیامک)؛ به همراه دسته‌بندی آواتارهای بازی‌ها در ۳ ژانر اکشن، استراتژیک و ماجراجویی شامل بازی‌های معروفی مثل کال اف دیوتی، خدای جنگ، ویچر، اساسینز کرید و ده‌ها شخصیت محبوب.", "Added Username & Password Sign In / Sign Up requiring mobile or email with user-selectable 6-digit 2FA OTP (Email or Mobile) and Google Sign-In below it, plus 93 famous game hero avatars organized across Action, Strategy & Adventure genres and sub-games."),

        // Day 14: 2026-12-05 (۱۴۰۵/۰۹/۱۴ - ۱۴ آذر)
        VersionChangeEntry(41, "2026-12-05", "ارتقای رابط کاربری، انیمیشن‌های روان، کاهش مصرف باتری و حمایت مالی در درباره", "UI Motion Polish, Battery Optimization & About Support", "بهبود سرعت رابط کاربری و افزودن کنترل کاهش/خاموش‌کردن انیمیشن‌ها و حالت ذخیره باتری در تنظیمات، به همراه بخش حمایت مالی در صفحه درباره با کادر طلایی زرین‌پال و ویترین تبلیغاتی.", "Upgraded UI responsiveness with motion/battery controls in Settings plus a Support Developer section in About featuring golden ZarinPal & Showcase support options."),
        VersionChangeEntry(42, "2026-12-05", "حریف شکست‌ناپذیر آنلاین، مبدل فارسی⇄انگلیسی هوشمند، بازطراحی پروفایل و درباره، و ۱۱ پالت رنگی + انتخاب رنگ دلخواه", "Unbeatable Online AI, AI Persian⇄English Converter, Compact Profile & 11 Color Palettes + Custom Picker", "افزودن سطح «شکست‌ناپذیر» متصل به جمنای/چت‌جی‌پی‌تی آنلاین و اسلایدر هوش (۱ تا ۱۰) و سرعت عمل حریف (۱ تا ۱۰ دق)، مبدل فارسی⇄انگلیسی با بانک محلی و پاسخ هوش مصنوعی، پروفایل جمع‌وجور با ویرایش نام/آواتار/ورود و کارنامه داخلی، بازسازی پرجزئیات چهره‌های قهرمانان بازی، پیش‌شماره +98 ایران، قهوه ۱۰ سکه‌ای و انرژی‌زای ۱۰۰ سکه‌ای، بازطراحی لینک‌های گوگل‌پلی/کافه‌بازار/گیت‌هاب با بررسی زنده نسخه، تاریخچه دقیق ۱ تا ۱۴ آذر، ۱۱ پالت رنگی + انتخاب‌گر زنده رنگ دلخواه، و تنظیمات جامع سرعت و گرافیک.", "Added Online AI Unbeatable opponent + Smartness (1–10) & Speed (1–10) sliders, AI-backed Persian⇄English converter, compact Profile with pencil modals & inline Report Card, detailed anatomical Game Hero portraits, +98 mobile normalization, paid Coffee (10c) & Energy Drink (100c), Bazaar + live GitHub Release checker + Star shortcuts in About, accurate Azar 1–14 changelog dates, 11 color palettes + live custom color picker, and full Speed/Graphics/Battery Studio controls."),
        VersionChangeEntry(43, "2026-12-05", "همگام‌سازی بیلد انتشار گوگل‌پلی", "Play Console Release Alignment", "تنظیم شماره نسخه ۴۳ و آماده سازی بسته‌بندی انتشار برای گوگل‌پلی.", "Aligned build version code 43 for Play Console release bundling."),
        VersionChangeEntry(44, "2026-12-05", "تصاویر سه‌بعدی استودیویی واقعی برای تمام ۹۳ قهرمان بازی", "Photorealistic 3D Studio Portraits for All 93 Game Heroes", "حذف کامل آدمک‌های برداری و جایگزینی تمام ۸۱ قهرمان جدید با پرتره‌های واقعی و سه‌بعدی با کیفیت استودیویی هم‌تراز آرتور مورگان و کریتوس (جمعاً ۹۳ آواتار واقعی بازی در ژانرهای اکشن، استراتژیک و ماجراجویی).", "Replaced all procedural vector portraits with 81 custom-rendered semi-realistic 3D CGI studio portraits matching Arthur Morgan and Kratos (all 93 game heroes across Action, Strategy & Adventure)."),
        VersionChangeEntry(45, "2026-12-05", "همگام‌سازی بیلد انتشار گوگل‌پلی", "Play Console Release Alignment", "تنظیم شماره نسخه ۴۵ و بسته‌بندی انتشار برای گوگل‌پلی کنسول.", "Aligned build version code 45 for Play Console publishing."),
        VersionChangeEntry(46, "2026-12-05", "به‌روزرسانی شماره بیلد گوگل‌پلی", "Play Console Build Alignment", "به‌روزرسانی شناسه بیلد ۴۶ پیش از انتشار قابلیت‌های صوتی جدید.", "Updated build version code 46 ahead of the built-in voice studio update."),
        VersionChangeEntry(47, "2026-12-05", "گوینده داخلی هوش مصنوعی (فارسی و لهجه‌های انگلیسی) بدون نیاز به TTS گوشی", "Built-in Cloud AI Voice Studio (Persian, US/UK/IN English & Male/Female)", "افزودن موتور صوتی داخلی جمنای ۳.۸ بدون وابستگی به بسته TTS گوشی کاربران؛ پشتیبانی از زبان فارسی، انگلیسی آمریکایی، انگلیسی بریتانیایی و انگلیسی هندی همراه با انتخاب جنسیت مرد و زن و تست زنده صدا در تنظیمات هوش مصنوعی.", "Added built-in Gemini 3.8 Cloud TTS that works automatically even on devices missing Persian TTS data, supporting Persian (fa-IR), American/British/Indian English, Male & Female narrator voices, and live voice testing in AI Settings."),

        // Day 15: 2026-12-06 (۱۴۰۵/۰۹/۱۵ - ۱۵ آذر)
        VersionChangeEntry(48, "2026-12-06", "همگام‌سازی بیلد انتشار گوگل‌پلی", "Play Console Release Alignment", "افزایش شماره بیلد به ۴۸ جهت همگام‌سازی انتشار در گوگل‌پلی کنسول.", "Incremented build version code to 48 for Play Console publishing alignment."),
        VersionChangeEntry(49, "2026-12-06", "بروزرسانی گیت‌هاب و «ثبت نظر و امتیاز» در درباره + رفع باگ‌های ChatGPT", "About GitHub Updates, Rate & Review Buttons & ChatGPT Reliability Fix", "نمایش خودکار و همیشه در دسترس بخش بروزرسانی گیت‌هاب در صفحه درباره و جایگزینی آیکون ستاره با دکمه مستطیلی «ثبت نظر و امتیاز» در سمت چپ «بررسی بروزرسانی»؛ به همراه رفع خطای استریمینگ مدل‌های استدلالی و پاک‌سازی/بازگشت خودکار ChatGPT.", "Added always-visible auto-checking GitHub release card in About, rectangular 'Rate & Review' button beside 'Check Update', and fixed ChatGPT streaming/fallback/key-sanitization issues."),
        VersionChangeEntry(50, "2026-12-06", "بهبود کنتراست بخش بروزرسانی گیت‌هاب و دکمه «ثبت نظر و امتیاز» در درباره", "GitHub Update Card Dark-Mode Polish & Rate/Review Button Layout", "اصلاح کنتراست بخش بروزرسانی گیت‌هاب در تم تیره، اتصال سریع‌تر و مستقیم بررسی نسخه‌های منتشرشده در مخزن گیت‌هاب و چیدمان دقیق دکمه مستطیلی «ثبت نظر و امتیاز» در سمت چپ دکمه «بررسی بروزرسانی» در تمام لینک‌های رسمی درباره.", "Enhanced dark-theme contrast for the GitHub Update section, streamlined release-check timeouts/endpoints, and locked the rectangular 'Rate & Review' button cleanly to the left of 'Check Update' across About store rows."),
        VersionChangeEntry(51, "2026-12-06", "جایگزینی زرین‌پال با کافه‌تی و بازطراحی کادر و لوگوی اختصاصی", "CoffeeTe Support Card & Custom Café Emblem Redesign", "جایگزینی درگاه زرین‌پال با لینک رسمی کافه‌تی (coffeete.ir/EngAliAmrollahi) در بخش حمایت مالی صفحه درباره همراه با کادر اسپرسو-کاراملی جدید و لوگوی فنجان بخاردار اختصاصی کافه‌تی.", "Replaced ZarinPal with the official CoffeeTe support link (coffeete.ir/EngAliAmrollahi) in About, featuring a warm espresso-caramel Café card and custom steaming coffee cup emblem."),
        VersionChangeEntry(52, "2026-12-06", "دسته‌بندی ۱۰تایی تغییرات اخیر، خلاصه‌ساز هوشمند هر دسته و جزئیات کامل", "10-Build Changelog Groups with Per-Batch AI Summary & Full Details", "خلاصه‌سازی صفحه تغییرات اخیر با گروه‌بندی ۱۰بیلد ۱۰بیلد (۱ تا ۱۰، ۱۱ تا ۲۰ و...)، افزودن خلاصه بسیار کوتاه هر مجموعه همراه با دکمه «هوش مصنوعی خلاصه» برای شرح پرمفهوم‌تر و دکمه «جزئیات کامل» جهت نمایش شرح تک‌تک بیلدها.", "Grouped Recent Changes into compact 10-build ranges (1–10, 11–20, ...), each with a concise digest, an 'AI Summary' button for deeper explanation, and a 'Full Details' toggle for per-build notes."),
        VersionChangeEntry(53, "2026-12-06", "رفع خطای ثبت تکراری NetworkCallback در پایشگر VPN", "Fix Duplicate ConnectivityManager NetworkCallback Error", "تفکیک آبجکت‌های NetworkCallback برای پایشگر شبکه پیش‌فرض و تونل VPN و همگام‌سازی امن تغییرات وضعیت شبکه با ترد اصلی.", "Used distinct NetworkCallback instances for default network and VPN monitoring with safe main-thread state updates and independent unregistration."),
        VersionChangeEntry(54, "2026-12-06", "افزودن فایل Readme.MD جامع برای صفحه اصلی گیت‌هاب", "Comprehensive GitHub Readme.MD Documentation", "ایجاد فایل مستندات Readme.MD در ریشه مخزن شامل معرفی کامل امکانات، سبک‌های بازی، هوش مصنوعی Gemini/ChatGPT، معماری و پیوندهای رسمی (بدون تاثیر در بیلد اندروید).", "Added a comprehensive repository-root Readme.MD showcasing app highlights, 7 game variants, Gemini/ChatGPT AI capabilities, tech stack, and official links."),
        VersionChangeEntry(55, "2026-12-06", "چیدمان کنارهم کارت کافه‌تی و ویترین حمایتی سازنده", "Side-by-Side CoffeeTe & Creator Program-Safe Showcase", "چیدمان دکمه نمایشگر حمایتی سازنده در کنار کادر کافه‌تی در صفحه درباره با حفظ سازگاری کامل با قوانین Google Play Creator Program و بدون افزودن SDK تبلیغاتی.", "Placed the Creator Showcase card beside CoffeeTe in About while preserving full Google Play Creator Program compliance without advertising SDKs."),
        VersionChangeEntry(56, "2026-12-06", "خواندن کامل متن در TTS، اصلاح صدای خانم و تنظیم سرعت و مکث بین خط‌ها", "Full Multi-Line AI TTS, Authentic Female Voices, Reading Speed & Line-Pause Toggle", "رفع محدودیت قطع شدن خواندن متن بعد از ۳ خط با پردازش قطعه‌ای و پیش‌بارگذاری همزمان تمام خط‌ها، جایگزینی صداهای بانوی واقعی و گرم (Aoede، Sulafat، Vindemiatrix، Despina و...) در گوینده هوشمند، و افزودن اسلایدر سرعت خواندن و انتخاب وقفه کوتاه بعد از هر خط یا خواندن پشت سر هم در تنظیمات هوش مصنوعی.", "Fixed AI TTS stopping after ~3 lines by streaming chunked line playback with concurrent prefetch across the full reply, replaced ambiguous female voices with authentic warm female voices (Aoede, Sulafat, Vindemiatrix, Despina, etc.), and added Reading Speed + Per-Line Pause vs Continuous flow controls in AI Settings."),
        VersionChangeEntry(57, "2026-12-06", "خوش‌آمدگویی صوتی هوشمند با تبدیل نام انگلیسی/فینگلیش و درک کلمات مخفف", "Smart Voice Welcome with Finglish-to-Persian Name & Abbreviation Expansion", "خواندن خودکار نام بازیکن و خوش‌آمدگویی صوتی در شروع و پس از ورود به حساب؛ تبدیل نام‌های انگلیسی و گوگل با کمک مبدل فینگلیش به فارسی و هوش مصنوعی همراه با درک القاب مخفف مانند Eng (مهندس)، Dr (دکتر)، Dev (توسعه‌دهنده) و دکمه بازپخش در پروفایل.", "Added automatic spoken welcome greetings using player or Google names; converts English/Finglish names into natural Persian via AI + the Finglish converter while expanding abbreviations like Eng, Dr, and Dev, plus a replay button in Profile."),

        // Day 16: 2026-12-07 (۱۴۰۵/۰۹/۱۶ - ۱۶ آذر)
        VersionChangeEntry(58, "2026-12-07", "رفع خطای تجزیه بسته و سازگاری سراسری تمام گوشی‌ها (ARM / x86 / x64)", "Fix APK Parse Error & Universal Device Compatibility (ARM / x86 / x64)", "بسته‌بندی یکپارچه بدون Split (پشتیبانی کامل از ARMv7، ARM64، x86 و x86_64)، بهینه‌سازی شتاب سخت‌افزاری گرافیک و سازگاری با گوشی‌های سامسونگ، شیائومی و اندروید ۷ به بالا، کپی اتمیک با بررسی سلامت APK و بسته‌بندی خودکار XAPK هنگام اشتراک‌گذاری نصب‌های چندبخشی برای رفع کامل خطای «مشکلی در تجزیه بسته وجود دارد».", "Configured non-split universal packaging (ARMv7, ARM64, x86, x86_64) with legacy jniLibs extraction, optional hardware features & GPU acceleration for Samsung/Xiaomi/Android 7+, plus atomic APK integrity verification and automatic split-bundle XAPK fallback in App Share to eliminate Package Parse errors."),
        VersionChangeEntry(59, "2026-12-07", "بازطراحی لوگوهای کافه‌بازار، وب‌سایت، تلگرام، گوگل‌پلی و گیت‌هاب در درباره", "About Screen Logos Refresh (Cafe Bazaar, Website, Telegram, Play & GitHub)", "به‌روزرسانی وکتور اختصاصی لوگوها در صفحه درباره شامل نشان سبدخرید دوطیفه کافه‌بازار، آیکون کره وب‌سایت سازنده، هواپیمای سه‌بعدی تلگرام، منشور گرد گوگل‌پلی و نشان گیت‌هاب با جزئیات شفاف و واضح.", "Refreshed vector brand emblems across About including Cafe Bazaar's two-tone green shopping bag, Developer Website globe badge, 3-faceted Telegram paper plane, rounded Google Play prism, and sleek GitHub Invertocat."),
        VersionChangeEntry(60, "2026-12-07", "جایگزینی لوگوهای رسمی وب‌سایت، کافه‌بازار، گوگل‌پلی، تلگرام و تبلیغ حمایتی در درباره", "Official Brand Logos & Localized Cafe Bazaar Badges in About", "افزودن تصاویر رسمی و باکیفیت لوگوهای وب‌سایت (WWW)، منشور گوگل‌پلی، تلگرام، نشان تبلیغ حمایتی کنار کافه‌تی و بنر رسمی دو‌زبانه کافه‌بازار («دریافت از بازار» و «GET IT ON Bazaar») در صفحه درباره.", "Integrated official high-resolution PNG logos in About for Website (WWW), Google Play, Telegram, Creator Showcase Ads emblem beside CoffeeTe, and localized Cafe Bazaar store badges («دریافت از بازار» / «GET IT ON Bazaar»)."),
        VersionChangeEntry(61, "2026-12-07", "طراحی کاشی‌ها و کارت‌های سه‌بعدی، بسته‌های روزانه سکه با ویدیوی حمایتی، انیمیشن‌های تازه و تنظیمات منظم سرعت و باتری", "3D Beveled UI, Daily Coin Promo Packs, Rich Animations & Speed/Battery Settings", "برجسته‌سازی سه‌بعدی کارت‌ها و کاشی‌های کل برنامه همراه با کلید خاموش/روشن در تنظیمات، افزودن پنجره سه‌تایی دریافت روزانه سکه (+۱۵، +۵۰، +۱۰۰) از دکمه + نوار سکه و بخش درباره با تایمر ریست نیمه‌شب و نمایشگر ویدیویی بدون SDK، افزودن انیمیشن جابه‌جایی تب‌ها، بنر شروع دور، تلوتلو و پرتو پیروزی و درخشش تایمر (با قابلیت خاموش‌کردن)، تفکیک کامل بخش «سرعت، باتری و حرکت» در تنظیمات و جایگزینی لوگوی یکپارچه کافه‌بازار.", "Upgraded all tiles & cards to tactile 3D beveled surfaces with an off toggle, introduced the 3-tier Daily Coin Rewards showcase (+15/+50/+100) from the HUD + button & About with live midnight countdown, added directional tab transitions, round-start banner, victory sunburst/confetti, defeat shake, and timer glint animations (all toggleable), organized Speed & Battery into its own Settings section, and replaced the wide Bazaar banner with the crisp Cafe Bazaar bag icon."),
        VersionChangeEntry(62, "2026-12-07", "آپدیت کم‌حجم و تفاضلی گوگل‌پلی (AAB Splits + R8 + In-App Update)", "Google Play Smart Delta Updates (AAB Splits + R8 + In-App Update)", "فعال‌سازی تفکیک هوشمند معماری CPU (ABI) و تراکم نمایشگر (DPI) در بسته‌های Android App Bundle برای گوگل‌پلی همراه با فشرده‌سازی R8 نسخه انتشار و ادغام SDK رسمی Google Play In-App Updates (حالت‌های انعطاف‌پذیر و فوری با نمایش حجم پچ تفاضلی و نصب سریع) تا کاربران در نسخه‌های جدید به جای دانلود کل برنامه فقط بخش‌های تغییریافته را دریافت کنند؛ بدون تغییر در خروجی APK جامع اشتراک‌گذاری آفلاین.", "Enabled per-CPU ABI and screen DPI splits on Android App Bundles (while keeping language strings intact for instant FA/EN switching), activated R8 code/resource shrinking for release builds, and integrated official Google Play In-App Updates (`AppUpdateManager`) with live delta-patch MB progress and 1-tap restart install so users only download changed patches on Google Play instead of full binaries, while preserving universal multi-ABI APK exports for offline sharing."),

        // Day 17: 2026-12-08 (۱۴۰۵/۰۹/۱۷ - ۱۷ آذر)
        VersionChangeEntry(63, "2026-12-08", "نوار HUD جدید (سکه، قلب، قهوه و سطح)، تب‌های سه‌بعدی رنگی، پس‌زمینه آب‌وهوایی و بخش‌های قوانین/کد جایزه/سوالات متداول", "Food-Hunt HUD (Coins, Hearts, Coffee & Level), Colorful 3D Tabs, Scenic Weather Backdrops & Rules/Gift Code/FAQ", "بازطراحی نوار بالای صفحه با نمایش سکه، قلب قرمز، نوار ۱۰تایی انرژی قهوه و نشان سطح کاربر در کنار قهوه همراه با پر شدن خودکار ۱۰ انرژی هنگام لول‌آپ؛ تبدیل آیکون‌های نوار پایین به نشان‌های رنگی و سه‌بعدی؛ پس‌زمینه منظره سبز با ریزش برگ و انتخاب‌گر محیط آب‌وهوایی در تنظیمات (برگ پاییزی، آفتاب، بارانی، برفی و مهتاب شب با تغییر کامل تصویر و انیمیشن محیط)؛ و افزودن بخش‌های قوانین و مقررات، کد جایزه (با کد new برای +۱۰ قهوه، +۱۰ قلب و +۱۰۰ امتیاز لول‌آپ) و سوالات متداول در صفحه درباره.", "Redesigned top HUD with glossy Coins, Red Hearts, 10-bar Coffee Energy & adjacent Level badge (auto-refilling Coffee to 10 on every Level-Up); upgraded bottom/rail tabs to colorful 3D illustrated icons; added green meadow backdrop with falling corner leaves plus a Settings Atmosphere Picker (Leaf Fall, Sunshine, Rain, Snow, Night Moon & Off) switching scenery & weather particles; and added Rules, Promo Gift Code (with code 'new' granting +10 Coffee, +10 Hearts & +100 Level XP) and FAQ dialogs in About."),
        VersionChangeEntry(64, "2026-12-08", "نوار HUD یک‌خطی ۴تایی (قلب +، نوار پرشونده سطح XP) و کادرهای آبی سه‌بعدی سراسری با شخصی‌سازی در تنظیمات", "Single-Row 4-Item HUD (+ Hearts Shop, Fillable Level XP Bar) & Global Quiz-Blue 3D Cards + Settings Card Picker", "چیدمان هر ۴ نشانگر سکه (+)، قلب (+)، نوار ۱۰تایی انرژی قهوه و نوار پرشونده سطح (XP تا لول بعدی مثلاً ۱۶۵۰/۲۰۰۰ و پشتیبانی تا سطح ۱۲) به‌صورت یکجا در یک ردیف بالای صفحه؛ افزودن پنجره فروشگاه قلب روی دکمه + قلب؛ یکدست‌سازی تمام کادرهای درون برنامه با طرح سه‌بعدی آبی درخشان (مشابه کادر جایزه و قوانین) و افزودن گزینه «سبک و رنگ کادرها» در تنظیمات برای شخصی‌سازی ۵ استایل مختلف.", "Aligned all 4 HUD pills (Coins+, Hearts+, 10-bar Coffee, and fillable Level XP bar showing e.g. 1650/2000 up to Level 12) onto one crisp horizontal row; added the Hearts Shop dialog on the Heart + button; unified all in-app cards under the glossy Quiz-Blue 3D frame style; and added a 5-option Card & Frame Style picker inside Settings."),
        VersionChangeEntry(65, "2026-12-10", "ارتقای کنترل‌های صدا و موسیقی (اسلایدر ۰ تا ۱۰۰٪، قطع سریع و پیش‌نمایش زنده)، یکدست‌سازی کنتراست کادرهای آبی و رفع خطاهای بیلد", "Music & SFX Volume Sliders (0–100%, Quick-Mute & Live Preview), Dark-Blue Card Contrast Polish & Build Fixes", "همیشه در دسترس شدن اسلایدرهای ۰ تا ۱۰۰٪ بلندی صدای موزیک و افکت‌ها در تنظیمات با دکمه قطع/وصل سریع، پیش‌نمایش آنی بدون فشار به حافظه، اصلاح پخش پس از تغییر بسته افکت و سکوت واقعی در حجم صفر؛ اصلاح کنتراست کادرهای آبی در بخش تنظیمات هوش مصنوعی، راهنما و درباره؛ و برطرف‌سازی خطاهای تایپوگرافی فونت و کامپایل انتشار.", "Made Music & SFX 0–100% volume sliders always accessible in Settings with quick-mute speaker toggles, lag-free live volume preview, reliable async SoundPool pack switching, and strict zero-volume muting; polished dark-blue card contrast across AI Settings, Guide, and About; and resolved font typography and release build errors."),
        VersionChangeEntry(66, "2026-12-10", "به‌روزرسانی و هماهنگ‌سازی کامل توضیحات درباره، تنظیمات، راهنما و مستندات نسخه ۶۶", "About, Settings, Guide & Documentation Synchronization (v66)", "بازبینی و به‌روزرسانی توضیحات گوینده صوتی داخلی (Cloud AI TTS)، کنترل‌های صدا در راهنما، خلاصه امکانات استودیو تنظیمات و مستندات جامع نسخه ۶۶.", "Refined built-in Cloud AI Voice Studio notes in About, audio controls hints in Guide, Settings header overview, and comprehensive documentation for v66."),
        VersionChangeEntry(67, "2026-12-10", "APK جامع همه پردازنده‌ها و اندرویدها، رفع کامل باگ‌های ارسال مستقیم، زیپ امن و بهینه‌سازی XAPK", "Universal All-CPU/All-Android APK, Direct Share Fixes, Safe ZIP & Play-Compliant XAPK Actions", "غیرفعال‌سازی تفکیک ABI و DPI روی باندل انتشار برای یکپارچه‌سازی کامل بسته به‌صورت APK جامع همه CPUها (ARMv7، ARM64، x86، x86_64) و اندروید ۷ تا ۱۶؛ رفع مشکلات ارسال مستقیم (استفاده از مسیر ماندگار filesDir به‌جای کش، نوع MIME سازگار برای بلوتوث/Quick Share/پیام‌رسان‌ها، اعطای خودکار دسترسی URI و جلوگیری از خطای URI اندروید ۷–۹)؛ افزودن ارسال «ZIP امن» ضد مسدودیت؛ و افزودن دکمه‌های باز کردن، اشتراک‌گذاری و دریافت نصب‌کننده معتبر پس از ذخیره XAPK بدون دسترسی نصب پنهان.", "Unified release packaging into a single All-CPU (ARMv7/ARM64/x86/x86_64) & All-Android (7–16) APK by disabling ABI/DPI bundle splits; fixed Direct Send issues (persistent filesDir staging instead of evictable cacheDir, universal */* MIME for Bluetooth/Quick Share/messengers, explicit resolver URI grants & Android 7–9 FileProvider download URIs); added anti-block Safe ZIP share; and added 1-tap Open/Install, Share & Play Store XAPK Installer shortcuts after saving without prohibited package-install permissions."),
        VersionChangeEntry(68, "2026-12-10", "بازگرداندن حجم کامل APK (بدون حذف R8) + تشخیص نصب گوگل‌پلی و راهنمای رفع خطای «دریافت از Play»", "Full Un-Shrunk Release APK + Play Store Install Detection & 'Get from Play' Share Guard", "غیرفعال‌سازی فشرده‌سازی و حذف منابع R8 (isMinifyEnabled = false و isShrinkResources = false) در کنار حذف Split برای حفظ حجم کامل فایل نصبی APK و ارسال مستقیم مانند نسخه‌های قبلی؛ افزودن تشخیص منبع نصب گوگل‌پلی (com.android.vending) در بخش اشتراک‌گذاری همراه با نمایش حجم دقیق فایل، هشدار درباره خطای «دریافت این برنامه از Play» روی گوشی دوم هنگام فعال بودن محافظت خودکار یکپارچگی کنسول و دکمه‌های ۱-لمسی ارسال لینک رسمی گوگل‌پلی و دریافت APK آزاد از گیت‌هاب؛ به همراه همگام‌سازی درباره، راهنما، تنظیمات و Readme.MD.", "Disabled R8 code minification and resource shrinking (isMinifyEnabled = false, isShrinkResources = false) alongside unified non-split packaging to restore full-size standalone APK & Direct Send packages; added Google Play install-source detection (com.android.vending) in Settings → Share with exact installed APK size, guidance on Google Play's 'Get this app from Play' sideload lock (Automatic Integrity Protection), and 1-tap Share Play Link / Clean GitHub APK shortcuts; plus synced About, Guide, Settings, and Readme.MD."),

        // Day 18: 2026-12-13 (۱۴۰۵/۰۹/۲۲ - ۲۲ آذر)
        VersionChangeEntry(69, "2026-12-13", "حالت کاملاً منفعل از گوگل‌پلی + سپر محافظ اشتراک‌گذاری در کافه‌بازار و گوگل‌پلی", "Google Play Passive Mode + Cafe Bazaar & Play Safe Share Protection Guard", "افزودن کلید «حالت کاملاً منفعل و مستقل از گوگل‌پلی» به‌صورت پیش‌فرض برای قطع بررسی‌های خودکار آپدیت و پلی‌گیمز در پس‌زمینه و اجرای روان بدون محدودیت در نسخه‌های کافه‌بازار، گیت‌هاب و گوشی‌های بدون سرویس گوگل؛ تشخیص خودکار قفل Pairip درون فایل نصبی (libpairipcore و مانیفست) و نصب کافه‌بازار (com.farsitel.bazaar)؛ افزودن پنجره محافظ هوشمند گوشی دوم هنگام ارسال مستقیم یا ذخیره فایل تا در صورت وجود قفل گوگل‌پلی یا نصب Split، با ۱ لمس لینک مستقیم APK آزاد گیت‌هاب، لینک کافه‌بازار یا گوگل‌پلی ارسال شود.", "Added default Google Play Passive Mode to disable automatic background Play Update & Play Games checks so Cafe Bazaar, GitHub, and Play-free phones run with zero Play dependencies; added archive-level Pairip integrity lock detection and Cafe Bazaar install recognition; and introduced the Share Protection Guard dialog on Direct Send & Save with 1-tap live Clean GitHub APK, Cafe Bazaar, and Google Play link sharing."),
        VersionChangeEntry(70, "2026-12-13", "دکمه راهنمای آبی (i) در گوشه تمام بخش‌ها + یکدست‌سازی رنگ کادر سوالات متداول، قوانین و کد جایزه", "Corner Blue (i) Info Guides Everywhere + Theme-Matched Rules, Gift Code & FAQ Cards", "افزودن دکمه دایره‌ای آبی‌رنگ (i) در گوشه تمامی بخش‌ها و کارت‌های کل برنامه (خانه، بازی، نتایج، کتابخانه کلمات، راهنما، تنظیمات، پروفایل، دستاوردها و درباره) با پنجره توضیح شفاف کاربرد هر بخش بدون هم‌پوشانی با متن؛ یکدست‌سازی کامل رنگ سه کادر «قوانین و مقررات»، «کد جایزه» و «سوالات متداول» در صفحه درباره و پنجره‌های داخلی آن‌ها با استایل سه‌بعدی سرمه‌ای/تم اصلی برنامه مانند کارت ویژگی‌ها و امکانات.", "Added circular glossy sky-blue (i) info buttons in the corner of every section and card across Home, Gameplay, Results, Word Library, Guide, Settings, Profile, Achievements & About opening clean section explanations; and aligned the Rules, Gift Code & FAQ quick-action cards plus all FAQ/Rules/Promo dialogs with the app's unified 3D dark-blue theme."),

        // Day 19: 2026-12-14 (۱۴۰۵/۰۹/۲۳ - ۲۳ آذر)
        VersionChangeEntry(71, "2026-12-14", "معماری چندزبانه اندروید (Java • JS • Python • C/C++) و بنچمارک زنده در تنظیمات", "Polyglot Android Architecture (Java 11, JS ES6, Python 3, C11/C++17) & Live Diagnostics", "ارتقای هسته پردازشی برنامه به معماری ۵ زبانه کاملاً آفلاین و منطبق با قوانین گوگل‌پلی: افزودن هسته جاوا ۱۱ برای نرمال‌سازی یونیکد فارسی/عربی، فاصله لونشتاین و ماتریس امتیاز ۱۰/۵/۰؛ موتور جاوا اسکریپت ES6 با کتابخانه Rhino برای ساخت سرنخ هوشمند و گریدبندی دور؛ مفسر داخلی اسکریپت پایتون ۳ (esm_famil_analytics.py) برای شاخص تسلط و تایمر پیشنهادی؛ سورس بومی C11 و C++17 JNI (با همتراز زنده هسته جاوا) و کارت عیب‌یابی و بنچمارک زنده در تنظیمات به همراه رفع هشدارهای آیکون‌های RTL.", "Upgraded the app core to a 100% offline, Play-compliant 5-language architecture: Java 11 kernels for Persian/Arabic Unicode normalization, Levenshtein distance & 10/5/0 scoring matrix; Mozilla Rhino ES6 JavaScript engine for smart clue masking & round grading; on-device Python 3 script evaluator (esm_famil_analytics.py) for mastery index & timer sizing; bundled C11/C++17 JNI native module with Java 11 parity fallback; live polyglot benchmark card in Settings; and RTL AutoMirrored icon warning cleanups."),

        // Day 20: 2026-12-15 (۱۴۰۵/۰۹/۲۴ - ۲۴ آذر)
        VersionChangeEntry(72, "2026-12-15", "تنظیمات پیش‌فرض جدید (لاجوردی شاهانه و نور ماه) + خوانایی یکدست بخش تقلب", "Updated Royal Lapis & Moonlight Defaults + Unified Readable Cheat Library", "به‌روزرسانی تنظیمات پیش‌فرض کل برنامه مطابق چیدمان استودیویی جدید: تم «لاجوردی شاهانه» با کادرهای «هم‌رنگ تم اصلی برنامه» و گوشه‌های «نرم و گرد»، پس‌زمینه شب «نور ماه»، سرعت «توربو»، قانون «بدون زمان» و «۱ دور»، سطح ربات «متوسط» با هوش ۷/۱۰ و سرعت ۶/۱۰، و فعال‌سازی «تایید قبل از استاپ»؛ به‌همراه یکپارچه‌سازی فیلترها و سرصفحه بخش تقلب داخل کادر هم‌رنگ سایر کارت‌ها و اصلاح کنتراست دکمه‌های دستیار جمنای/چت‌جی‌پی‌تی برای خوانایی کامل متن.", "Updated app-wide default configuration to Royal Lapis Sapphire palette with Theme-Matched cards and Pill-Soft corners, Night Moonlight atmosphere, Turbo speed preset, Unlimited round timer with 1 round, Medium AI bot (7/10 intelligence, 6/10 speed), and Confirm Before Stop enabled; plus enclosed the Word Library / Cheat header & filters inside a theme-matched 3D card and fixed button text contrast in the AI Word Finder card."),
        VersionChangeEntry(73, "2026-12-15", "ذخیره دوقسمتی گوگل‌پلی و گیت‌هاب + خلوت‌سازی تنظیمات", "Two-Tier Play/GitHub Save File & Cleaner Settings", "حذف کارت‌های اضافه از تنظیمات اشتراک‌گذاری و معماری چندزبانه، و تقسیم‌بندی بخش «ذخیره فایل» به دو بخش دارای لوگو: «گوگل‌پلی (نسخه اورجینال)» و «گیت‌هاب (نسخه کاملاً منفعل از گوگل‌پلی)» با دانلود مستقیم APK آزاد و اشتراک لینک گیت‌هاب.", "Removed extra Share warning/Safe-ZIP/Passive-toggle and Polyglot cards from Settings, and split Save File into two branded sections: Google Play (Original) and GitHub (Play-Passive) with direct clean APK download & GitHub link sharing."),

        // Day 21: 2026-12-23 (۱۴۰۵/۱۰/۰۲ - ۲ دی)
        VersionChangeEntry(74, "2026-12-23", "حذف تب‌ها و منوی یکپارچه ۲×۳ صفحه اصلی (سبک زبان اشاره)", "Tabless Home & 2×3 Hub Menu Overlay (Zaban-Eshareh Style)", "حذف کامل نوار تب‌های پایین و کناری و انتقال دسترسی تمام بخش‌ها (تقلب، پروفایل، راهنما، تنظیمات، درباره و دستاوردها) به شبکه رنگی ۲×۳ در صفحه اصلی و منوی تمام‌صفحه ۲×۳ بازشونده از دکمه منو (≡) بالای صفحه؛ افزودن نوار سربرگ یکپارچه در صفحات فرعی با دکمه بازگشت، تغییر سریع تم تاریک/روشن و منوی بخش‌ها.", "Removed bottom NavigationBar and side NavigationRail completely and moved all sections (Cheat Sheet, Profile, Guide, Settings, About & Achievements) into a colorful 2×3 quick-access grid on Home plus a full-screen 2×3 HubMenuOverlay opened from the top menu (≡) button; added SecondaryScreenHeader with Back, instant Light/Dark theme toggle, and Hub Menu button."),
        VersionChangeEntry(75, "2026-12-23", "مرتب‌سازی منوی اصلی و تفکیک هر بخش داخل تنظیمات خودش", "Tidy Home Screen & Grouped Per-Section Drawers", "قرار دادن انتخاب حالت بازی، خلاصه قوانین و دکمه شروع درون کارت اصلی «شروع سریع مسابقه» و تفکیک تمام بخش‌های دیگر (تنظیمات داور و لابی، تنظیمات ۷ سبک بازی، چالش روزانه جهانی و بخش‌های برنامه) درون کارت‌های بازشونده مستقل با نشان وضعیت زنده؛ به‌همراه گروه‌بندی منوی تمام‌صفحه (≡) به دو بخش «بازی و رقابت» و «حساب، آموزش و تنظیمات».", "Grouped mode selection, active rules summary, and Start CTA into a clean primary Play Deck, moved Referee/Lobby, 7 Game Variants, Daily Global Challenge, and App Sections each into its own collapsible settings drawer with live status badges (auto-expanding for Local/Online lobbies), and grouped the full-screen Hub Menu (≡) into Play & Practice and Account, Guide & Settings."),

        // Day 22: 2026-12-25 (۱۴۰۵/۱۰/۰۴ - ۴ دی)
        VersionChangeEntry(76, "2026-12-25", "گالری اسکرین‌شات بخش‌های اصلی در Readme.MD", "Real App Screenshots Gallery in Readme.MD", "رندر مستقیم ۶ اسکرین‌شات واقعی از بخش‌های اصلی برنامه (صفحه اصلی، منوی سه‌خطی گروه‌بندی‌شده ۲×۳، کتابخانه کلمات و تقلب، تنظیمات، راهنما و درباره) در پوشه docs/screenshots/ و درج جدول تصویری منظم در Readme.MD همراه با به‌روزرسانی محتوای درباره، راهنما و تنظیمات.", "Captured 6 real rendered screenshots of main app screens (Home Play Deck, Grouped 2×3 Hub Menu, Word Bank & Cheat Sheet, Settings, Guide, and About) into docs/screenshots/ and embedded a structured 2×3 gallery table in Readme.MD alongside updated About, Guide, and Settings copy."),
    )

    fun groupedBatches(batchSize: Int = 10, newestFirst: Boolean = true): List<ChangelogBatch> {
        val safeSize = batchSize.coerceAtLeast(1)
        val sorted = entries.sortedBy { it.version }
        val batches = sorted.chunked(safeSize).map { chunk ->
            val startVer = chunk.first().version
            val endVer = chunk.last().version
            val (summaryFa, summaryEn) = batchBriefSummary(startVer, endVer, chunk)
            ChangelogBatch(
                startVersion = startVer,
                endVersion = endVer,
                entries = if (newestFirst) chunk.reversed() else chunk,
                briefSummaryFa = summaryFa,
                briefSummaryEn = summaryEn,
            )
        }
        return if (newestFirst) batches.reversed() else batches
    }

    private fun batchBriefSummary(
        startVer: Int,
        endVer: Int,
        chunk: List<VersionChangeEntry>,
    ): Pair<String, String> = when (startVer) {
        1 -> Pair(
            "پایه‌گذاری بازی با ۲۰ دسته‌بندی و ۳۲ حرف، بانک لغات و راهنما، شبکه محلی، موسیقی، تالار ۱۰۰ اچیومنت و اتصال به گوگل‌پلی گیمز.",
            "Core 20-category Persian wordplay, word bank, Wi-Fi/BT multiplayer, music, 100 achievements & Google Play Games.",
        )
        11 -> Pair(
            "هویت بصری سلطنتی و کاشی‌های چوبی، ۲۰+ آهنگ و افکت، ۵ سبک بازی جدید (هیبرید، توربو، وارانه، فینگلیش، انگلیسی)، آنلاین ابری و لابی ۱۲ نفره.",
            "Royal 3D wood UI, 20+ music/SFX packs, 5 new game variants (Hybrid, Turbo, Reverse, Finglish, English), Cloud Online & 12P LAN.",
        )
        21 -> Pair(
            "خروجی APK/XAPK/AAB، کش آفلاین، چالش روزانه جهانی، ورود هوش مصنوعی جمنای (داور و کلمه‌ساز)، حالت چلنجر، استودیوی شخصی‌سازی، سکه طلا و انرژی قهوه.",
            "APK/XAPK/AAB export, offline cache, Daily Global Challenge, Gemini AI Judge/Word Finder, Challenger mode, Customization Studio, Coins & Coffee Energy.",
        )
        31 -> Pair(
            "پروفایل شمسی و کارنامه پیشرفته، پشتیبانی ChatGPT و بررسی VPN، بازیابی سه‌حالته قهوه، فارسی خودمونی با ۷ لحن هوش مصنوعی، تایید دو مرحله‌ای و ۹۳ قهرمان بازی.",
            "Solar Hijri profile & Pro Report Card, ChatGPT + VPN check, progressive coffee boost, 7 AI speech tones, 2FA Auth & 93 Game Heroes.",
        )
        41 -> Pair(
            "حریف شکست‌ناپذیر آنلاین و مبدل هوشمند فارسی⇄انگلیسی، ۱۱ پالت رنگی + انتخاب رنگ، چهره استودیویی ۹۳ قهرمان، گوینده داخلی فارسی و انگلیسی بدون نیاز به TTS گوشی و بروزرسانی گیت‌هاب.",
            "Online Unbeatable AI, AI Persian⇄English converter, 11 palettes + custom picker, 3D Hero portraits, Built-in Cloud TTS & live GitHub release checker.",
        )
        51 -> Pair(
            "کافه‌تی و ویترین سازنده، خلاصه‌ساز ۱۰تایی تغییرات، مستندات گیت‌هاب، رفع NetworkCallback، گوینده چندخطی با صدای خانم و تنظیم سرعت، خوش‌آمدگویی با نام فارسی، سازگاری ARM/x86/x64 و لوگوهای رسمی صفحه درباره.",
            "CoffeeTe & Showcase, 10-build AI changelog, Readme.MD, NetworkCallback fix, full multi-line TTS + voice welcome, universal ARM/x86/x64 APK compatibility & official About brand logos.",
        )
        61 -> Pair(
            "کارت‌ها و کاشی‌های سه‌بعدی، بسته‌های روزانه سکه، نوار یک‌خطی ۴تایی سکه(+)/قلب(+)/قهوه و سطح، کادرهای آبی سراسری، اسلایدرهای موزیک و افکت، اصلاح ارسال APK جامع، حالت منفعل گوگل‌پلی + سپر اشتراک بازار/پلی، دکمه‌های راهنمای آبی (i) و یکدست‌سازی کامل کادرهای قوانین/جایزه/سوالات متداول.",
            "3D beveled cards, Daily Coin Packs, single-row 4-item HUD, Quiz-Blue frames, 0–100% Music/SFX sliders, Universal All-CPU APK Share, Play Passive Mode, corner (i) info guides everywhere & theme-matched Rules/Gift Code/FAQ cards.",
        )
        71 -> Pair(
            "معماری چندزبانه ۵‌گانه، پیش‌فرض لاجوردی شاهانه + نور ماه + توربو، ذخیره دوقسمتی گوگل‌پلی و گیت‌هاب، حذف تب‌ها، منوی گروه‌بندی‌شده ۲×۳، صفحه اصلی مرتب در کارت‌های بازشونده و گالری اسکرین‌شات واقعی در Readme.MD.",
            "5-language Polyglot architecture, Royal Lapis + Moonlight + Turbo defaults, two-tier Play/GitHub Save File, tabless grouped 2×3 Hub Menu, tidy collapsible Home drawers & real app screenshot gallery in Readme.MD.",
        )
        else -> {
            val faTitles = chunk.map { it.titleFa }.distinct().take(3).joinToString(" • ")
            val enTitles = chunk.map { it.titleEn }.distinct().take(3).joinToString(" • ")
            Pair(
                if (faTitles.isNotBlank()) "$faTitles." else "مجموعه بیلدهای $startVer تا $endVer.",
                if (enTitles.isNotBlank()) "$enTitles." else "Builds $startVer to $endVer updates.",
            )
        }
    }

    fun computeCadenceStats(changelog: List<VersionChangeEntry> = entries): ReleaseCadenceStats {
        val latest = changelog.last()
        val epochDays = changelog.mapNotNull { entry ->
            gregorianToEpochDays(entry.releaseGregorianDate)?.let { entry to it }
        }
        val firstDay = epochDays.firstOrNull()?.second ?: 0L
        val latestEpoch = epochDays.lastOrNull()?.second ?: firstDay
        val activeDays = ((latestEpoch - firstDay).toInt() + 1).coerceAtLeast(1)
        val totalReleases = changelog.size.coerceAtLeast(1)
        val avgPerDay = totalReleases.toFloat() / activeDays.toFloat()
        val avgHours = (activeDays * 24f) / totalReleases.toFloat()

        val recentThreeIntervals = epochDays.takeLast(4).zipWithNext { a, b -> (b.second - a.second).coerceAtLeast(0).toFloat() }
        val recentFiveIntervals = epochDays.takeLast(6).zipWithNext { a, b -> (b.second - a.second).coerceAtLeast(0).toFloat() }

        val avg3 = if (recentThreeIntervals.isNotEmpty()) {
            recentThreeIntervals.average().toFloat()
        } else 0f
        val avg5 = if (recentFiveIntervals.isNotEmpty()) {
            recentFiveIntervals.average().toFloat()
        } else 0f

        val avgIntervalDays = ((avg3 + avg5) / 2f).roundToInt()
        val forecastOffsetDays = avgIntervalDays.coerceIn(1, 30)
        val nextGregorian = epochDaysToGregorianString(latestEpoch + forecastOffsetDays)
        val nextJalali = PersianCalendarHelper.parseGregorianDate(nextGregorian)?.let { (y, m, d) ->
            PersianCalendarHelper.gregorianToJalali(y, m, d).formatForDisplay(AppLanguage.PERSIAN)
        } ?: nextGregorian

        val recentSummary = changelog.takeLast(5).joinToString(" | ") { entry ->
            "v${entry.version}: ${entry.releaseGregorianDate} (Jalali ${entry.localizedDate(AppLanguage.PERSIAN)})"
        }

        return ReleaseCadenceStats(
            latestVersion = latest.version,
            latestDateFa = latest.localizedDate(AppLanguage.PERSIAN),
            latestDateEn = latest.releaseGregorianDate,
            activeDaysCount = activeDays,
            avgUpdatesPerDay = avgPerDay,
            avgHoursBetweenUpdates = avgHours,
            recentThreeAvgDays = avg3,
            recentFiveAvgDays = avg5,
            estimatedNextDateFa = nextJalali,
            estimatedNextDateEn = nextGregorian,
            recentEntriesSummary = recentSummary,
        )
    }

    private fun gregorianToEpochDays(raw: String): Long? {
        val parsed = PersianCalendarHelper.parseGregorianDate(raw) ?: return null
        val (y, m, d) = parsed
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(y, m - 1, d, 12, 0, 0)
        }
        return cal.timeInMillis / 86_400_000L
    }

    private fun epochDaysToGregorianString(days: Long): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = days * 86_400_000L
        }
        val y = cal.get(Calendar.YEAR)
        val m = (cal.get(Calendar.MONTH) + 1).toString().padStart(2, '0')
        val d = cal.get(Calendar.DAY_OF_MONTH).toString().padStart(2, '0')
        return "$y-$m-$d"
    }
}
