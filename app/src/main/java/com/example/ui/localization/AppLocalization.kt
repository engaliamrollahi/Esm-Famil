package com.example.ui.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.model.AiModelPreset
import com.example.model.AiProvider
import com.example.model.AiResponseStyle
import com.example.model.AiSpeechTone
import com.example.model.AiThinkingPreset
import com.example.model.AiTtsGender
import com.example.model.AiTtsLanguage
import com.example.model.AppColorPalette
import com.example.model.AppCornerStyle
import com.example.model.AppFontPreset
import com.example.model.AppLanguage
import com.example.model.BotDifficulty
import com.example.model.Category
import com.example.model.FontScalePreset
import com.example.model.GameMode
import com.example.model.GameVariant
import com.example.model.HonorBadge
import com.example.model.LetterPickMode
import com.example.model.LocalTransportType
import com.example.model.MusicGenre
import com.example.model.MusicTrack
import com.example.model.OpenAiModelPreset
import com.example.model.PersianHumorAndPersonaEngine
import com.example.model.PersianTextHelper
import com.example.model.PersonaProfile
import com.example.model.PlayerAvatar
import com.example.model.PlayerLevelInfo
import com.example.model.SoundEffectPack
import com.example.model.ThemeMode
import com.example.ui.theme.LocalAiProvider
import com.example.ui.theme.LocalPersonaProfile

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.PERSIAN }

@Composable
@ReadOnlyComposable
fun currentAppLanguage(): AppLanguage = LocalAppLanguage.current

@Composable
@ReadOnlyComposable
fun currentPersonaProfile(): PersonaProfile = LocalPersonaProfile.current

@Composable
@ReadOnlyComposable
fun tr(fa: String, en: String): String {
    return tr(LocalAppLanguage.current, fa, en)
}

fun tr(language: AppLanguage, fa: String, en: String): String {
    return when (language) {
        AppLanguage.ENGLISH -> en
        AppLanguage.PERSIAN -> fa
        AppLanguage.PERSIAN_SLANG -> PersianHumorAndPersonaEngine.colloquializePersian(fa)
    }
}

@Composable
@ReadOnlyComposable
fun trTone(
    fa: String,
    slangFa: String,
    en: String,
): String {
    return when (LocalAppLanguage.current) {
        AppLanguage.ENGLISH -> en
        AppLanguage.PERSIAN -> fa
        AppLanguage.PERSIAN_SLANG -> slangFa
    }
}

fun trTone(
    language: AppLanguage,
    fa: String,
    slangFa: String,
    en: String,
): String {
    return when (language) {
        AppLanguage.ENGLISH -> en
        AppLanguage.PERSIAN -> fa
        AppLanguage.PERSIAN_SLANG -> slangFa
    }
}

fun formatNumber(value: Int, language: AppLanguage): String {
    return if (language.isPersian) {
        PersianTextHelper.toPersianDigits(value)
    } else {
        value.toString()
    }
}

@Composable
@ReadOnlyComposable
fun formatNum(value: Int): String = formatNumber(value, LocalAppLanguage.current)

fun formatDigits(text: String, language: AppLanguage): String {
    return if (language.isPersian) {
        PersianTextHelper.toPersianDigits(text)
    } else {
        text
    }
}

fun formatDuration(seconds: Int, language: AppLanguage): String {
    if (language.isPersian) {
        return PersianTextHelper.formatDurationLabel(seconds)
    }
    if (seconds <= 0) return "No Limit"
    val mins = seconds / 60
    val secs = seconds % 60
    return when {
        mins > 0 && secs == 0 -> "${mins}m"
        mins > 0 -> "${mins}m ${secs}s"
        else -> "${secs}s"
    }
}

fun formatClockText(seconds: Int, language: AppLanguage): String {
    if (language.isPersian) {
        return PersianTextHelper.formatClock(seconds)
    }
    val safe = seconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%02d:%02d".format(mins, secs)
}

fun Category.title(language: AppLanguage): String {
    if (language.isPersian) return titleFa
    return when (this) {
        Category.BOY_NAME -> "Boy Name"
        Category.GIRL_NAME -> "Girl Name"
        Category.LAST_NAME -> "Last Name"
        Category.FOOD -> "Food"
        Category.FRUIT -> "Fruit"
        Category.ANIMAL -> "Animal"
        Category.CITY -> "City"
        Category.COUNTRY -> "Country"
        Category.OBJECT -> "Object"
        Category.COLOR -> "Color"
        Category.CAR -> "Car"
        Category.FLOWER -> "Flower"
        Category.JOB -> "Job"
        Category.BODY_PART -> "Body Part"
        Category.CLOTHING -> "Clothing"
        Category.CELEBRITY -> "Celebrity"
        Category.SPORT -> "Sport"
        Category.FOREIGN_MOVIE -> "Foreign Movie"
        Category.IRANIAN_MOVIE -> "Iranian Movie"
        Category.ANIMATION -> "Animation"
    }
}

fun BotDifficulty.title(language: AppLanguage): String {
    return when (language) {
        AppLanguage.PERSIAN -> titleFa
        AppLanguage.PERSIAN_SLANG -> when (this) {
            BotDifficulty.EASY -> "مبتدیِ خوش‌قلب"
            BotDifficulty.MEDIUM -> "نسبتاً زرنگ"
            BotDifficulty.HARD -> "مغز کامپیوتری 🤯"
            BotDifficulty.UNBEATABLE -> "شکست‌ناپذیر (هوش آنلاین ⚡)"
        }
        AppLanguage.ENGLISH -> when (this) {
            BotDifficulty.EASY -> "Easy"
            BotDifficulty.MEDIUM -> "Medium"
            BotDifficulty.HARD -> "Pro"
            BotDifficulty.UNBEATABLE -> "Unbeatable (Online AI)"
        }
    }
}

fun BotDifficulty.description(language: AppLanguage): String {
    return when (language) {
        AppLanguage.PERSIAN -> descriptionFa
        AppLanguage.PERSIAN_SLANG -> when (this) {
            BotDifficulty.EASY -> "حریف هی یادش می‌ره بنویسه، راحت می‌بریش!"
            BotDifficulty.MEDIUM -> "حواسشو جمع کرده ولی باز حریف تو نمیشه!"
            BotDifficulty.HARD -> "انگار لغت‌نامه دهخدا رو قورت داده، حواست باشه!"
            BotDifficulty.UNBEATABLE -> "این یکی شوخی نداره؛ مستقیم وصل میشه به جمنای/چت‌جی‌پی‌تی و کل کلمه‌ها رو ۱۰ امتیازی میاره!"
        }
        AppLanguage.ENGLISH -> when (this) {
            BotDifficulty.EASY -> "Bot fills around 60% of categories"
            BotDifficulty.MEDIUM -> "Bot fills around 80% of categories"
            BotDifficulty.HARD -> "Bot fills almost every category"
            BotDifficulty.UNBEATABLE -> "Powered online by your selected Gemini/ChatGPT AI at max speed & smartness"
        }
    }
}

fun LetterPickMode.title(language: AppLanguage): String {
    return when (language) {
        AppLanguage.PERSIAN -> titleFa
        AppLanguage.PERSIAN_SLANG -> when (this) {
            LetterPickMode.RANDOM_FROM_SELECTED -> "شانسی از الفبا"
            LetterPickMode.MANUAL_CHOICE -> "خودم حرف بدم"
        }
        AppLanguage.ENGLISH -> when (this) {
            LetterPickMode.RANDOM_FROM_SELECTED -> "Random from Selected"
            LetterPickMode.MANUAL_CHOICE -> "Manual Letter"
        }
    }
}

fun ThemeMode.title(language: AppLanguage): String {
    return when (language) {
        AppLanguage.PERSIAN -> titleFa
        AppLanguage.PERSIAN_SLANG -> when (this) {
            ThemeMode.SYSTEM -> "رو حساب گوشی"
            ThemeMode.LIGHT -> "روزِ روشن"
            ThemeMode.DARK -> "شبِ تاریک"
        }
        AppLanguage.ENGLISH -> when (this) {
            ThemeMode.SYSTEM -> "System"
            ThemeMode.LIGHT -> "Light"
            ThemeMode.DARK -> "Dark"
        }
    }
}

fun GameMode.title(language: AppLanguage): String {
    return when (language) {
        AppLanguage.PERSIAN -> titleFa
        AppLanguage.PERSIAN_SLANG -> when (this) {
            GameMode.AI -> "رباتِ کل‌کل‌باز"
            GameMode.LOCAL_NETWORK -> "دورهمیِ رفقا"
            GameMode.ONLINE -> "کل‌کلِ آنلاین"
        }
        AppLanguage.ENGLISH -> when (this) {
            GameMode.AI -> "AI Bot"
            GameMode.LOCAL_NETWORK -> "Local Wi-Fi/BT"
            GameMode.ONLINE -> "Online"
        }
    }
}

fun GameMode.shortSubtitle(language: AppLanguage): String {
    return when (this) {
        GameMode.AI -> trTone(language, "تک‌نفره", "تنهایی با ربات", "Solo")
        GameMode.LOCAL_NETWORK -> trTone(language, "بلوتوث / وای‌فای", "وای‌فای و بلوتوث", "BT / Wi-Fi")
        GameMode.ONLINE -> trTone(language, "اینترنتی", "تو فضای ابری", "Cloud")
    }
}

fun LocalTransportType.title(language: AppLanguage): String {
    if (language.isPersian) return titleFa
    return when (this) {
        LocalTransportType.WIFI -> "Local Wi-Fi"
        LocalTransportType.BLUETOOTH -> "Bluetooth"
    }
}

fun PlayerAvatar.title(language: AppLanguage): String {
    if (language.isPersian) return titleFa
    return when (this) {
        PlayerAvatar.PEN_MASTER -> "Pen Master"
        PlayerAvatar.CROWN -> "Crowned"
        PlayerAvatar.SCHOLAR -> "Scholar"
        PlayerAvatar.EXPLORER -> "Explorer"
        PlayerAvatar.LION -> "Lionheart"
        PlayerAvatar.LIGHTNING -> "Quickmind"
        PlayerAvatar.KID_BOY -> "Young Boy"
        PlayerAvatar.KID_GIRL -> "Young Girl"
        PlayerAvatar.TEEN_BOY -> "Stylish Guy"
        PlayerAvatar.TEEN_GIRL -> "Stylish Girl"
        PlayerAvatar.ADULT_MAN -> "Handsome Gent"
        PlayerAvatar.ADULT_WOMAN -> "Elegant Lady"
        PlayerAvatar.ELDER_MAN -> "Distinguished Sir"
        PlayerAvatar.ELDER_WOMAN -> "Graceful Lady"
        PlayerAvatar.GAME_SPARTAN -> "Spartan God"
        PlayerAvatar.GAME_WITCHER -> "White Wolf"
        PlayerAvatar.GAME_ASSASSIN -> "Shadow Assassin"
        PlayerAvatar.GAME_OUTLAW -> "Western Outlaw"
        PlayerAvatar.GAME_RAIDER -> "Tomb Adventurer"
        PlayerAvatar.GAME_AGENT -> "Special Agent"
        PlayerAvatar.GAME_SAMURAI -> "Ghost Samurai"
        PlayerAvatar.GAME_SORCERESS -> "Arcane Sorceress"
        PlayerAvatar.GAME_CYBER_SOLDIER -> "Galactic Spartan"
        PlayerAvatar.GAME_SOULS_KNIGHT -> "Ashen Knight"
        PlayerAvatar.GAME_NEON_DUELIST -> "Neon Duelist"
        PlayerAvatar.GAME_TREASURE_HUNTER -> "Fortune Hunter"
    }
}

fun PlayerLevelInfo.localizedTitle(language: AppLanguage): String {
    if (language == AppLanguage.PERSIAN) return titleFa
    if (language == AppLanguage.PERSIAN_SLANG) {
        return when (level) {
            1 -> "تازه‌نفس"
            2 -> "زبلِ باهوش"
            3 -> "کلمه‌باز"
            4 -> "خودکارِ طلا"
            5 -> "غولِ اسم‌فامیل"
            6 -> "سلطانِ میدون"
            7 -> "حریف‌ندار"
            8 -> "افسانهِ بی‌رقیب 👑"
            9 -> "مغزِ متفکر کلمات 🧠"
            10 -> "سلطانِ بلامنازع اسم‌فامیل 🔥"
            11 -> "امپراتورِ خودکار طلا 💎"
            else -> "جاودانهِ بی‌همتا 🏆"
        }
    }
    return when (level) {
        1 -> "Newcomer"
        2 -> "Quick Learner"
        3 -> "Wordsmith"
        4 -> "Sharp Pen"
        5 -> "Master of Words"
        6 -> "Esm Famil Champion"
        7 -> "Literary Legend"
        8 -> "Unrivaled Myth"
        9 -> "Word Virtuoso"
        10 -> "Grand Monarch"
        11 -> "Pen Emperor"
        else -> "Immortal Sage"
    }
}

fun PlayerLevelInfo.localizedNextTitle(language: AppLanguage): String? {
    if (language == AppLanguage.PERSIAN) return nextLevelTitleFa
    val nextLevel = level + 1
    if (language == AppLanguage.PERSIAN_SLANG) {
        return when (nextLevel) {
            2 -> "زبلِ باهوش"
            3 -> "کلمه‌باز"
            4 -> "خودکارِ طلا"
            5 -> "غولِ اسم‌فامیل"
            6 -> "سلطانِ میدون"
            7 -> "حریف‌ندار"
            8 -> "افسانهِ بی‌رقیب 👑"
            9 -> "مغزِ متفکر کلمات 🧠"
            10 -> "سلطانِ بلامنازع اسم‌فامیل 🔥"
            11 -> "امپراتورِ خودکار طلا 💎"
            12 -> "جاودانهِ بی‌همتا 🏆"
            else -> null
        }
    }
    return when (nextLevel) {
        2 -> "Quick Learner"
        3 -> "Wordsmith"
        4 -> "Sharp Pen"
        5 -> "Master of Words"
        6 -> "Esm Famil Champion"
        7 -> "Literary Legend"
        8 -> "Unrivaled Myth"
        9 -> "Word Virtuoso"
        10 -> "Grand Monarch"
        11 -> "Pen Emperor"
        12 -> "Immortal Sage"
        else -> null
    }
}

fun HonorBadge.title(language: AppLanguage): String {
    if (language.isPersian) return titleFa
    return when (this) {
        HonorBadge.FIRST_VICTORY -> "First Victory"
        HonorBadge.RISING_STAR -> "Rising Star"
        HonorBadge.FIVE_WINS_WARRIOR -> "Five-Win Warrior"
        HonorBadge.TEN_WINS_MASTER -> "Ten-Win Master"
        HonorBadge.TWENTY_WINS_LEGEND -> "Twenty-Win Crown"
        HonorBadge.STREAK_CHAMPION -> "Unstoppable Streak"
        HonorBadge.HARD_MODE_CONQUEROR -> "Pro Bot Conqueror"
        HonorBadge.CAREER_SCORER -> "Score Collector"
    }
}

fun HonorBadge.requirement(language: AppLanguage): String {
    if (language.isPersian) return requirementFa
    return when (this) {
        HonorBadge.FIRST_VICTORY -> "Win 1 match"
        HonorBadge.RISING_STAR -> "Win 3 matches"
        HonorBadge.FIVE_WINS_WARRIOR -> "Win 5 matches"
        HonorBadge.TEN_WINS_MASTER -> "Win 10 matches"
        HonorBadge.TWENTY_WINS_LEGEND -> "Win 20 matches"
        HonorBadge.STREAK_CHAMPION -> "Win 3 matches in a row"
        HonorBadge.HARD_MODE_CONQUEROR -> "Win 1 match on Pro difficulty"
        HonorBadge.CAREER_SCORER -> "Reach 1,000 total career points"
    }
}

fun localizedPlayerName(name: String, language: AppLanguage): String {
    return if (language == AppLanguage.ENGLISH && name == "بازیکن") "Player" else name
}

fun localizedOpponentName(name: String, language: AppLanguage): String {
    return when {
        language == AppLanguage.ENGLISH && name == "حریف هوشمند" -> "AI Bot"
        language == AppLanguage.ENGLISH && name == "حریف شبکه محلی" -> "Local Opponent"
        language == AppLanguage.ENGLISH && name == "میزبان" -> "Host"
        language == AppLanguage.PERSIAN_SLANG && name == "حریف هوشمند" -> "رباتِ کل‌کل"
        else -> name
    }
}

fun MusicGenre.title(language: AppLanguage): String = tr(language, titleFa, titleEn)

fun MusicTrack.title(language: AppLanguage): String = tr(language, titleFa, titleEn)
fun MusicTrack.description(language: AppLanguage): String = tr(language, descFa, descEn)

fun SoundEffectPack.title(language: AppLanguage): String = tr(language, titleFa, titleEn)
fun SoundEffectPack.description(language: AppLanguage): String = tr(language, descFa, descEn)

fun GameVariant.title(language: AppLanguage): String {
    return when (language) {
        AppLanguage.PERSIAN -> titleFa
        AppLanguage.ENGLISH -> titleEn
        AppLanguage.PERSIAN_SLANG -> when (this) {
            GameVariant.CLASSIC -> "معمولیِ باحال"
            GameVariant.HYBRID -> "دوحرفیِ قاطی"
            GameVariant.CHALLENGER -> "چلنجرِ سخت"
            GameVariant.TURBO -> "توربو موشکی 🚀"
            GameVariant.REVERSE -> "کله‌معلق (برعکس)"
            GameVariant.FINGLISH -> "فینگلیشِ خودمونی"
            GameVariant.ENGLISH -> "خارجی‌طور (EN)"
        }
    }
}

fun GameVariant.subtitle(language: AppLanguage): String {
    return when (language) {
        AppLanguage.PERSIAN -> subtitleFa
        AppLanguage.ENGLISH -> subtitleEn
        AppLanguage.PERSIAN_SLANG -> when (this) {
            GameVariant.CLASSIC -> "همون اسم‌فامیلِ قدیمی خودمون با یه حرف!"
            GameVariant.HYBRID -> "دوتا حرف همزمان! با هر کدوم تونستی بنویس"
            GameVariant.CHALLENGER -> "هر کلمه باید جفت حروفو تو خودش داشته باشه (ا + ب ← آبتین)"
            GameVariant.TURBO -> "فقط ۶۰ ثانیه وقت داری، بدو تا نپریده!"
            GameVariant.REVERSE -> "برعکس بنویس حریف کف کنه! (مثلاً علی ← یلع)"
            GameVariant.FINGLISH -> "فینگلیش تایپ کن، تهش خودش فارسیش می‌کنه!"
            GameVariant.ENGLISH -> "حرف انگلیسی بده تا بقیه فکر کنن خارج‌نشینی!"
        }
    }
}

fun GameVariant.badge(language: AppLanguage): String {
    return when (language) {
        AppLanguage.PERSIAN -> badgeFa
        AppLanguage.ENGLISH -> badgeEn
        AppLanguage.PERSIAN_SLANG -> when (this) {
            GameVariant.CLASSIC -> "اصیل"
            GameVariant.HYBRID -> "۲ حرفی"
            GameVariant.CHALLENGER -> "جفت حرف"
            GameVariant.TURBO -> "۶۰ ثانیه!"
            GameVariant.REVERSE -> "برعکس"
            GameVariant.FINGLISH -> "فینگلیش"
            GameVariant.ENGLISH -> "انگلیسی"
        }
    }
}

fun AppFontPreset.title(language: AppLanguage): String = tr(language, titleFa, titleEn)
fun AppFontPreset.subtitle(language: AppLanguage): String = tr(language, subtitleFa, subtitleEn)
fun FontScalePreset.title(language: AppLanguage): String = tr(language, titleFa, titleEn)
fun AppColorPalette.title(language: AppLanguage): String = tr(language, titleFa, titleEn)
fun AppCornerStyle.title(language: AppLanguage): String = tr(language, titleFa, titleEn)
fun com.example.model.AppCardStyle.title(language: AppLanguage): String = trTone(language, titleFa, titleSlangFa, titleEn)
fun com.example.model.AppCardStyle.subtitle(language: AppLanguage): String = tr(language, subtitleFa, subtitleEn)
fun com.example.model.AnimationLevel.title(language: AppLanguage): String = trTone(language, titleFa, titleSlangFa, titleEn)
fun com.example.model.GraphicsQuality.title(language: AppLanguage): String = trTone(language, titleFa, titleSlangFa, titleEn)
fun com.example.model.AppSpeedPreset.title(language: AppLanguage): String = trTone(language, titleFa, titleSlangFa, titleEn)

fun AiProvider.title(language: AppLanguage): String = tr(language, titleFa, titleEn)
fun AiProvider.subtitle(language: AppLanguage): String = tr(language, subtitleFa, subtitleEn)
fun AiProvider.shortBrand(language: AppLanguage): String = tr(language, shortFa, shortEn)

fun OpenAiModelPreset.title(language: AppLanguage): String = tr(language, titleFa, titleEn)
fun OpenAiModelPreset.subtitle(language: AppLanguage): String = tr(language, subtitleFa, subtitleEn)

fun AiModelPreset.title(language: AppLanguage): String = tr(language, titleFa, titleEn)
fun AiModelPreset.subtitle(language: AppLanguage): String = tr(language, subtitleFa, subtitleEn)
fun AiThinkingPreset.title(language: AppLanguage): String = tr(language, titleFa, titleEn)
fun AiThinkingPreset.subtitle(language: AppLanguage): String = tr(language, subtitleFa, subtitleEn)
fun AiResponseStyle.title(language: AppLanguage): String = tr(language, titleFa, titleEn)
fun AiSpeechTone.title(language: AppLanguage): String = trTone(language, titleFa, titleSlangFa, titleEn)
fun AiSpeechTone.subtitle(language: AppLanguage): String = tr(language, subtitleFa, subtitleEn)
fun AiSpeechTone.sample(language: AppLanguage): String = tr(language, sampleFa, sampleEn)

fun AiTtsLanguage.title(language: AppLanguage): String = trTone(language, titleFa, titleSlangFa, titleEn)
fun AiTtsLanguage.subtitle(language: AppLanguage): String = tr(language, subtitleFa, subtitleEn)
fun AiTtsGender.title(language: AppLanguage): String = trTone(language, titleFa, titleSlangFa, titleEn)
fun AiTtsGender.subtitle(language: AppLanguage): String = tr(language, subtitleFa, subtitleEn)

@Composable
@ReadOnlyComposable
fun currentAiProvider(): AiProvider = LocalAiProvider.current

@Composable
@ReadOnlyComposable
fun currentAiBrand(): String = LocalAiProvider.current.shortBrand(currentAppLanguage())
