package com.example.ui.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.model.AiModelPreset
import com.example.model.AiResponseStyle
import com.example.model.AiThinkingPreset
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
import com.example.model.PersianTextHelper
import com.example.model.PlayerAvatar
import com.example.model.PlayerLevelInfo
import com.example.model.SoundEffectPack
import com.example.model.ThemeMode

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.PERSIAN }

@Composable
@ReadOnlyComposable
fun currentAppLanguage(): AppLanguage = LocalAppLanguage.current

@Composable
@ReadOnlyComposable
fun tr(fa: String, en: String): String {
    return if (LocalAppLanguage.current == AppLanguage.ENGLISH) en else fa
}

fun tr(language: AppLanguage, fa: String, en: String): String {
    return if (language == AppLanguage.ENGLISH) en else fa
}

fun formatNumber(value: Int, language: AppLanguage): String {
    return if (language == AppLanguage.ENGLISH) {
        value.toString()
    } else {
        PersianTextHelper.toPersianDigits(value)
    }
}

@Composable
@ReadOnlyComposable
fun formatNum(value: Int): String = formatNumber(value, LocalAppLanguage.current)

fun formatDigits(text: String, language: AppLanguage): String {
    return if (language == AppLanguage.ENGLISH) {
        text
    } else {
        PersianTextHelper.toPersianDigits(text)
    }
}

fun formatDuration(seconds: Int, language: AppLanguage): String {
    if (language == AppLanguage.PERSIAN) {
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
    if (language == AppLanguage.PERSIAN) {
        return PersianTextHelper.formatClock(seconds)
    }
    val safe = seconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%02d:%02d".format(mins, secs)
}

fun Category.title(language: AppLanguage): String {
    if (language == AppLanguage.PERSIAN) return titleFa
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
    if (language == AppLanguage.PERSIAN) return titleFa
    return when (this) {
        BotDifficulty.EASY -> "Easy"
        BotDifficulty.MEDIUM -> "Medium"
        BotDifficulty.HARD -> "Pro"
    }
}

fun BotDifficulty.description(language: AppLanguage): String {
    if (language == AppLanguage.PERSIAN) return descriptionFa
    return when (this) {
        BotDifficulty.EASY -> "Bot fills around 60% of categories"
        BotDifficulty.MEDIUM -> "Bot fills around 80% of categories"
        BotDifficulty.HARD -> "Bot fills almost every category"
    }
}

fun LetterPickMode.title(language: AppLanguage): String {
    if (language == AppLanguage.PERSIAN) return titleFa
    return when (this) {
        LetterPickMode.RANDOM_FROM_SELECTED -> "Random from Selected"
        LetterPickMode.MANUAL_CHOICE -> "Manual Letter"
    }
}

fun ThemeMode.title(language: AppLanguage): String {
    if (language == AppLanguage.PERSIAN) return titleFa
    return when (this) {
        ThemeMode.SYSTEM -> "System"
        ThemeMode.LIGHT -> "Light"
        ThemeMode.DARK -> "Dark"
    }
}

fun GameMode.title(language: AppLanguage): String {
    if (language == AppLanguage.PERSIAN) return titleFa
    return when (this) {
        GameMode.AI -> "AI Bot"
        GameMode.LOCAL_NETWORK -> "Local Wi-Fi/BT"
        GameMode.ONLINE -> "Online"
    }
}

fun GameMode.shortSubtitle(language: AppLanguage): String {
    return when (this) {
        GameMode.AI -> tr(language, "تک‌نفره", "Solo")
        GameMode.LOCAL_NETWORK -> tr(language, "بلوتوث / وای‌فای", "BT / Wi-Fi")
        GameMode.ONLINE -> tr(language, "اینترنتی", "Cloud")
    }
}

fun LocalTransportType.title(language: AppLanguage): String {
    if (language == AppLanguage.PERSIAN) return titleFa
    return when (this) {
        LocalTransportType.WIFI -> "Local Wi-Fi"
        LocalTransportType.BLUETOOTH -> "Bluetooth"
    }
}

fun PlayerAvatar.title(language: AppLanguage): String {
    if (language == AppLanguage.PERSIAN) return titleFa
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
    return when (level) {
        1 -> "Newcomer"
        2 -> "Quick Learner"
        3 -> "Wordsmith"
        4 -> "Sharp Pen"
        5 -> "Master of Words"
        6 -> "Esm Famil Champion"
        7 -> "Literary Legend"
        else -> "Unrivaled Myth"
    }
}

fun PlayerLevelInfo.localizedNextTitle(language: AppLanguage): String? {
    if (language == AppLanguage.PERSIAN) return nextLevelTitleFa
    val nextLevel = level + 1
    return when (nextLevel) {
        2 -> "Quick Learner"
        3 -> "Wordsmith"
        4 -> "Sharp Pen"
        5 -> "Master of Words"
        6 -> "Esm Famil Champion"
        7 -> "Literary Legend"
        8 -> "Unrivaled Myth"
        else -> null
    }
}

fun HonorBadge.title(language: AppLanguage): String {
    if (language == AppLanguage.PERSIAN) return titleFa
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
    if (language == AppLanguage.PERSIAN) return requirementFa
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
        else -> name
    }
}

fun MusicGenre.title(language: AppLanguage): String = tr(language, titleFa, titleEn)

fun MusicTrack.title(language: AppLanguage): String = tr(language, titleFa, titleEn)
fun MusicTrack.description(language: AppLanguage): String = tr(language, descFa, descEn)

fun SoundEffectPack.title(language: AppLanguage): String = tr(language, titleFa, titleEn)
fun SoundEffectPack.description(language: AppLanguage): String = tr(language, descFa, descEn)

fun GameVariant.title(language: AppLanguage): String = tr(language, titleFa, titleEn)
fun GameVariant.subtitle(language: AppLanguage): String = tr(language, subtitleFa, subtitleEn)
fun GameVariant.badge(language: AppLanguage): String = tr(language, badgeFa, badgeEn)

fun AppFontPreset.title(language: AppLanguage): String = tr(language, titleFa, titleEn)
fun AppFontPreset.subtitle(language: AppLanguage): String = tr(language, subtitleFa, subtitleEn)
fun FontScalePreset.title(language: AppLanguage): String = tr(language, titleFa, titleEn)
fun AppColorPalette.title(language: AppLanguage): String = tr(language, titleFa, titleEn)
fun AppCornerStyle.title(language: AppLanguage): String = tr(language, titleFa, titleEn)

fun AiModelPreset.title(language: AppLanguage): String = tr(language, titleFa, titleEn)
fun AiModelPreset.subtitle(language: AppLanguage): String = tr(language, subtitleFa, subtitleEn)
fun AiThinkingPreset.title(language: AppLanguage): String = tr(language, titleFa, titleEn)
fun AiThinkingPreset.subtitle(language: AppLanguage): String = tr(language, subtitleFa, subtitleEn)
fun AiResponseStyle.title(language: AppLanguage): String = tr(language, titleFa, titleEn)
