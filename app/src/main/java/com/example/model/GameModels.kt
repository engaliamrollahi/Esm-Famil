package com.example.model

enum class Category(
    val id: String,
    val titleFa: String,
    val placeholderHint: String,
) {
    BOY_NAME("boy_name", "اسم پسر", "مثلاً: آرش"),
    GIRL_NAME("girl_name", "اسم دختر", "مثلاً: سارا"),
    LAST_NAME("last_name", "فامیل", "مثلاً: رضایی"),
    FOOD("food", "غذا", "مثلاً: قورمه‌سبزی"),
    FRUIT("fruit", "میوه", "مثلاً: سیب"),
    ANIMAL("animal", "حیوان", "مثلاً: شیر"),
    CITY("city", "شهر", "مثلاً: شیراز"),
    COUNTRY("country", "کشور", "مثلاً: ایران"),
    OBJECT("object", "اشیاء", "مثلاً: میز"),
    COLOR("color", "رنگ", "مثلاً: آبی"),
    CAR("car", "ماشین", "مثلاً: پراید"),
    FLOWER("flower", "گل", "مثلاً: رز"),
    JOB("job", "شغل", "مثلاً: پزشک"),
    BODY_PART("body_part", "اعضا بدن", "مثلاً: دست"),
    CLOTHING("clothing", "لباس", "مثلاً: پیراهن"),
    CELEBRITY("celebrity", "مشاهیر", "مثلاً: حافظ"),
    SPORT("sport", "ورزش", "مثلاً: فوتبال"),
    FOREIGN_MOVIE("foreign_movie", "فیلم خارجی", "مثلاً: تایتانیک"),
    IRANIAN_MOVIE("iranian_movie", "فیلم ایرانی", "مثلاً: جدایی نادر از سیمین"),
    ANIMATION("animation", "انیمیشن", "مثلاً: شیرشاه"),
}

val PERSIAN_ALPHABET: List<String> = listOf(
    "ا", "ب", "پ", "ت", "ث", "ج", "چ", "ح",
    "خ", "د", "ذ", "ر", "ز", "ژ", "س", "ش",
    "ص", "ض", "ط", "ظ", "ع", "غ", "ف", "ق",
    "ک", "گ", "ل", "م", "ن", "و", "ه", "ی"
)

val POPULAR_LETTERS: Set<String> = setOf(
    "ا", "ب", "پ", "ت", "ج", "د", "ر", "ز",
    "س", "ش", "ف", "ق", "ک", "گ", "ل", "م", "ن", "ه", "ی"
)

val TIMER_OPTIONS_SECONDS: List<Int> = listOf(60, 90, 120, 180, 240, 300, 0)

enum class BotDifficulty(val titleFa: String, val descriptionFa: String, val fillRate: Float) {
    EASY("آسان", "حریف حدود ۶۰٪ بخش‌ها را پر می‌کند", 0.62f),
    MEDIUM("متوسط", "حریف حدود ۸۰٪ بخش‌ها را پر می‌کند", 0.80f),
    HARD("حرفه‌ای", "حریف تقریباً تمام بخش‌ها را پر می‌کند", 0.95f),
    UNBEATABLE("شکست‌ناپذیر (هوش مصنوعی آنلاین)", "حریف با هوش مصنوعی آنلاین انتخاب‌شده (جمنای/چت‌جی‌پی‌تی) با حداکثر هوش و سرعت بازی می‌کند", 1.00f),
}

enum class LetterPickMode(val titleFa: String) {
    RANDOM_FROM_SELECTED("تصادفی از حروف انتخابی"),
    MANUAL_CHOICE("انتخاب دستی حرف"),
}

enum class ThemeMode(val titleFa: String) {
    SYSTEM("مطابق سیستم"),
    LIGHT("روشن"),
    DARK("تاریک"),
}

enum class AppLanguage(val code: String, val nativeTitle: String) {
    PERSIAN("fa", "فارسی"),
    PERSIAN_SLANG("fa_slang", "فارسی خودمونی"),
    ENGLISH("en", "English");

    val isPersian: Boolean get() = this != ENGLISH
    val isColloquial: Boolean get() = this == PERSIAN_SLANG
}

enum class GameVariant(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val subtitleFa: String,
    val subtitleEn: String,
    val badgeFa: String,
    val badgeEn: String,
) {
    CLASSIC(
        id = "classic",
        titleFa = "عادی",
        titleEn = "Classic",
        subtitleFa = "بازی استاندارد با یک حرف فارسی",
        subtitleEn = "Standard single-letter Esm Famil",
        badgeFa = "کلاسیک",
        badgeEn = "Classic",
    ),
    HYBRID(
        id = "hybrid",
        titleFa = "هیبرید",
        titleEn = "Hybrid",
        subtitleFa = "بازی همزمان با دو حرف در یک دور",
        subtitleEn = "Two target letters active at once",
        badgeFa = "۲ حرف همزمان",
        badgeEn = "2 Letters",
    ),
    CHALLENGER(
        id = "challenger",
        titleFa = "چلنجر",
        titleEn = "Challenger",
        subtitleFa = "هر کلمه باید شامل هر دو حرف دور در هر جای کلمه باشد (مثل ا و ب ← آبتین)",
        subtitleEn = "Every word must contain BOTH target letters anywhere (e.g. ا & ب → آبتین)",
        badgeFa = "هر دو حرف",
        badgeEn = "Both Letters",
    ),
    TURBO(
        id = "turbo",
        titleFa = "توربو",
        titleEn = "Turbo",
        subtitleFa = "بازی سریع ۱ دقیقه‌ای با حرف رندوم",
        subtitleEn = "Fast 60s blitz with random letter",
        badgeFa = "۶۰ ثانیه",
        badgeEn = "60s Blitz",
    ),
    REVERSE(
        id = "reverse",
        titleFa = "وارانه",
        titleEn = "Reverse",
        subtitleFa = "کلمات برعکس نوشته شوند (مثلاً علی ← یلع)",
        subtitleEn = "Write words backwards (e.g., ali → ila)",
        badgeFa = "برعکس",
        badgeEn = "Backwards",
    ),
    FINGLISH(
        id = "finglish",
        titleFa = "فینگلیش",
        titleEn = "Finglish",
        subtitleFa = "پاسخ به فینگلیش و تبدیل به فارسی در پایان",
        subtitleEn = "Type Finglish, converted to Persian at end",
        badgeFa = "فینگلیش ← فا",
        badgeEn = "Finglish → FA",
    ),
    ENGLISH(
        id = "english",
        titleFa = "انگلیسی",
        titleEn = "English",
        subtitleFa = "تبدیل الفبای فارسی به انگلیسی (مثلاً ج ← J / jan)",
        subtitleEn = "Persian letter mapped to English (ج → J)",
        badgeFa = "الفبا EN",
        badgeEn = "EN Mode",
    );

    fun usesDualLetters(): Boolean = this == HYBRID || this == CHALLENGER
}

enum class MusicGenre(val titleFa: String, val titleEn: String) {
    CALM("ملایم و آرام", "Calm & Lofi"),
    HAPPY("شاد و پرانرژی", "Happy & Upbeat"),
    ROCK("راک و سینمایی", "Rock & Epic"),
    PIANO("پیانو و آکوستیک", "Piano & Acoustic"),
    TRADITIONAL("سنتی و جز", "Persian & Jazz"),
}

enum class MusicTrack(
    val id: String,
    val genre: MusicGenre,
    val titleFa: String,
    val titleEn: String,
    val descFa: String,
    val descEn: String,
) {
    CALM_EVENING("calm_evening", MusicGenre.CALM, "آرامش شب", "Calm Evening", "ملودی ملایم و کلاسیک", "Soft electric piano & warm pad"),
    HAPPY_FESTIVAL("happy_festival", MusicGenre.HAPPY, "جشن شاد", "Happy Festival", "ریتم شاد و سرزنده با ماریمبا", "Bright upbeat marimba & pop synth"),
    ROCK_ENERGY("rock_energy", MusicGenre.ROCK, "راک پرانرژی", "Electric Rock", "گیتار الکتریک راک با درامز کوبنده", "Driving overdrive guitar riffs & rock drums"),
    SOLO_PIANO("solo_piano", MusicGenre.PIANO, "پیانوی احساسی", "Grand Piano Ballad", "نوای لطیف و آرامش‌بخش پیانو", "Expressive solo grand piano arpeggios"),
    PERSIAN_LUTE("persian_lute", MusicGenre.TRADITIONAL, "سنتور و تنبک ایرانی", "Persian Santur", "ریتم اصیل سنتور و تنبک در دستگاه اصفهان", "Traditional Iranian santur & tombak groove"),
    MORNING_CAFE("morning_cafe", MusicGenre.CALM, "کافه صبحگاهی", "Morning Cafe", "آکوردهای گرم و دلنشین صبح", "Warm kalimba & Rhodes chords"),
    FOCUS_ZEN("focus_zen", MusicGenre.CALM, "تمرکز و ذن", "Deep Focus Zen", "صدای آرام‌بخش برای تمرکز عمیق", "Peaceful ambient chimes & breathing pad"),
    LOFI_RAIN("lofi_rain", MusicGenre.CALM, "لو-فای و باران", "Lofi Study & Rain", "بیت آرام لو-فای همراه با صدای باران", "Chill Rhodes chords with soft rain ambience"),
    JAZZ_LOUNGE("jazz_lounge", MusicGenre.TRADITIONAL, "جز کلاسیک", "Smooth Jazz Lounge", "پیانو و باس جز در فضای کافه", "Walking upright bass & swing jazz lounge"),
    ACOUSTIC_BREEZE("acoustic_breeze", MusicGenre.PIANO, "نسیم گیتار آکوستیک", "Acoustic Guitar Breeze", "آرپژ گرم گیتار آکوستیک", "Warm fingerpicked acoustic guitar melody"),
    SYNTHWAVE_NEON("synthwave_neon", MusicGenre.ROCK, "سینث‌ویو رترو", "Neon Synthwave", "آهنگ الکترونیک دهه ۸۰ با انرژی بالا", "80s analog synth bass & shimmering arps"),
    FUNK_GROOVE("funk_groove", MusicGenre.HAPPY, "فانک شاد", "Sunny Funk Groove", "ریتم فانک و شاداب برای رقابت سریع", "Syncopated funk bass & bright chords"),
    TROPICAL_SUMMER("tropical_summer", MusicGenre.HAPPY, "تابستان استوایی", "Tropical Summer", "ملودی شاد استوایی و تابستانی", "Cheerful island steelpan & upbeat groove"),
    CINEMATIC_EPIC("cinematic_epic", MusicGenre.ROCK, "حماسی سینمایی", "Cinematic Adventure", "سازهای ارکسترال و درامز حماسی", "Sweeping strings & epic adventure theme"),
    BOSSA_NOVA("bossa_nova", MusicGenre.TRADITIONAL, "بوسا نوا", "Rio Bossa Nova", "گیتار گرم برزیلی و شیکر ملایم", "Relaxed nylon guitar & bossa percussion"),
    CHIPTUNE_ARCADE("chiptune_arcade", MusicGenre.HAPPY, "آرکید ۸-بیتی", "8-Bit Chiptune", "موزیک نوستالژیک و پرانرژی بازی‌های قدیمی", "Cheerful retro arcade pulse & fast arps"),
    CLASSICAL_WALTZ("classical_waltz", MusicGenre.PIANO, "والس کلاسیک", "Viennese Waltz", "والس سه‌ضربی با پیانو و ویولن", "Graceful 3/4 classical piano & strings"),
    DANCE_ELECTRO("dance_electro", MusicGenre.HAPPY, "الکترو پاپ", "Upbeat Electro Pop", "بیت پرانرژی الکترو برای دورهای سرعتی", "Four-on-the-floor dance pop rhythm"),
    SUNSET_CHILL("sunset_chill", MusicGenre.CALM, "غروب ساحل", "Sunset Chillout", "نوای رویایی و آرام در غروب آفتاب", "Dreamy sunset pluck & chill downtempo"),
    MIDNIGHT_JAZZ_PIANO("midnight_jazz_piano", MusicGenre.PIANO, "پیانو و جز شبانه", "Midnight Piano & Bass", "پیانوی نیمه‌شب با کنترباس ملایم", "Soulful late-night piano & upright bass"),
}

enum class SoundEffectPack(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val descFa: String,
    val descEn: String,
) {
    CLASSIC_CHIME("classic", "کلاسیک زنگوله‌ای", "Classic Chime", "صدای نرم و شفاف بازی‌های رومیزی", "Warm bell & chime feedback"),
    MODERN_POP("modern", "مدرن حبابی", "Modern Pop", "افکت‌های پویا و امروزی", "Crisp modern bubbly synth"),
    ARCADE_SPARK("arcade", "آرکید هیجانی", "Arcade Spark", "انرژیک و پرهیجان مثل بازی‌های آرکید", "Energetic retro-spark tones"),
    WOOD_MARIMBA("wood", "چوب و ماریمبا", "Wooden Marimba", "افکت گرم چوبی و طبیعی", "Warm natural wooden percussion"),
    CRYSTAL_HARP("crystal", "بلور و چنگ", "Crystal Harp", "صدای شفاف و درخشان بلورین", "Sparkling crystal harp & chimes"),
    PERSIAN_DAF("persian", "دف و نغمه ایرانی", "Persian Daf & Bell", "ضرب دف و نغمه سنتور ایرانی", "Traditional tombak & santur accents"),
    RETRO_8BIT("retro", "رترو ۸-بیتی", "Retro 8-Bit", "افکت نوستالژیک کنسول‌های کلاسیک", "Classic 8-bit console sound effects"),
    CINEMA_DRUM("cinema", "کوبه‌ای حماسی", "Cinema Percussion", "طبل و سازهای کوبه‌ای سینمایی", "Bold orchestral drums & brass hits"),
}

enum class AppFontPreset(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val subtitleFa: String,
    val subtitleEn: String,
) {
    VAZIRMATN("vazirmatn", "وزیرمتن", "Vazirmatn", "مدرن، خوانا و رسمی", "Modern clean Persian & Latin"),
    LALEZAR("lalezar", "لاله‌زار", "Lalezar", "ضخیم، پرانرژی و بازی‌محور", "Bold playful display style"),
    READEX_PRO("readex_pro", "ریدکس پرو", "Readex Pro", "هندسی، مدرن و تمیز", "Geometric modern sans-serif"),
    RUBIK("rubik", "روبیک", "Rubik", "گرد، نرم و اسپرت", "Soft rounded arcade feel"),
    NOTO_NASKH("noto_naskh", "نسخ فارسی", "Noto Naskh", "کلاسیک، کتابی و اصیل", "Classic bookish Persian script"),
    AMIRI("amiri", "امیری تحریری", "Amiri", "خوشنویسی کلاسیک ایرانی", "Traditional calligraphic look"),
    SYSTEM("system", "فونت گوشی", "System Default", "فونت پیش‌فرض سیستم‌عامل", "Device default font"),
    CUSTOM_FILE("custom_file", "فونت دلخواه", "Custom File", "بارگذاری‌شده از فایل‌منیجر", "Imported TTF/OTF font"),
}

enum class FontScalePreset(
    val id: String,
    val scaleFactor: Float,
    val titleFa: String,
    val titleEn: String,
) {
    SMALL("small", 0.90f, "کوچک", "Small"),
    NORMAL("normal", 1.00f, "عادی", "Normal"),
    LARGE("large", 1.12f, "بزرگ", "Large"),
    EXTRA_LARGE("extra_large", 1.24f, "خیلی بزرگ", "XL"),
}

enum class AppColorPalette(
    val id: String,
    val titleFa: String,
    val titleEn: String,
) {
    ROYAL_PERSIAN("royal_persian", "فیروزه‌ای سلطنتی", "Royal Persian"),
    EMERALD_JARDIN("emerald_jardin", "زمرد بهاری", "Emerald Garden"),
    LAPIS_SAPPHIRE("lapis_sapphire", "لاجوردی شاهانه", "Royal Lapis"),
    ROSE_SAFFRON("rose_saffron", "یاقوت و زعفران", "Ruby & Saffron"),
    AMETHYST_NIGHT("amethyst_night", "بنفش کهکشانی", "Royal Amethyst"),
    FOREST_OLIVE("forest_olive", "چوب و زیتون", "Warm Olivewood"),
    OCEAN_CORAL("ocean_coral", "مرجان اقیانوس", "Ocean Coral"),
    DESERT_AMBER("desert_amber", "کهربای کویر", "Desert Amber"),
    MIDNIGHT_CYBER("midnight_cyber", "نئون نیمه‌شب", "Midnight Cyber"),
    CRIMSON_VELVET("crimson_velvet", "مخمل زرشکی", "Crimson Velvet"),
    CUSTOM("custom", "رنگ دلخواه", "Custom Color"),
}

enum class AnimationLevel(
    val id: String,
    val titleFa: String,
    val titleSlangFa: String,
    val titleEn: String,
) {
    FULL("full", "کامل و جذاب", "فول انیمیشن ✨", "Full Motion"),
    REDUCED("reduced", "کاهش‌یافته", "ملایم و سبک", "Reduced"),
    OFF("off", "کاملاً خاموش", "خاموش (فوق سریع)", "Off"),
    ;

    companion object {
        fun fromId(raw: String?): AnimationLevel {
            val clean = raw?.trim().orEmpty()
            return entries.find { it.id == clean || it.name == clean } ?: FULL
        }
    }
}

enum class BackgroundAtmosphere(
    val id: String,
    val titleFa: String,
    val titleSlangFa: String,
    val titleEn: String,
    val subtitleFa: String,
    val subtitleEn: String,
) {
    LEAF_FALL(
        id = "leaf_fall",
        titleFa = "ریزش برگ (منظره سبز)",
        titleSlangFa = "برگ‌ریزون سبز 🍃",
        titleEn = "Leaf Fall (Green Meadow)",
        subtitleFa = "طبیعت سبز و آفتابی با ریزش آرام برگ درختان",
        subtitleEn = "Bright green meadow with gently falling leaves",
    ),
    SUNSHINE(
        id = "sunshine",
        titleFa = "درخشش آفتاب",
        titleSlangFa = "آفتاب درخشان ☀️",
        titleEn = "Warm Sunshine",
        subtitleFa = "دشت سبز زیر پرتوهای طلایی خورشید",
        subtitleEn = "Sunny green hillside with golden sunbeams",
    ),
    RAIN(
        id = "rain",
        titleFa = "باران (هوای ابری)",
        titleSlangFa = "بارون و ابری 🌧️",
        titleEn = "Rainy Clouds",
        subtitleFa = "منظره ابری با بارش ملایم قطرات باران",
        subtitleEn = "Overcast cloudy scenery with gentle falling rain",
    ),
    SNOW(
        id = "snow",
        titleFa = "برف (زمستانی)",
        titleSlangFa = "برف زمستونی ❄️",
        titleEn = "Snowy Winter",
        subtitleFa = "طبیعت برفی و کوهستان زمستانی با بارش برف",
        subtitleEn = "Snow-draped pines with softly drifting snowflakes",
    ),
    MOONLIGHT(
        id = "moonlight",
        titleFa = "نور ماه (محیط شب)",
        titleSlangFa = "شب مهتابی 🌙",
        titleEn = "Moonlight Night",
        subtitleFa = "آسمان پرستاره شب با درخشش نور ماه",
        subtitleEn = "Starlit night hills glowing under silver moonlight",
    ),
    OFF(
        id = "off",
        titleFa = "ساده (بدون انیمیشن)",
        titleSlangFa = "ساده و کلاسیک 🎨",
        titleEn = "Minimal (No Scenery)",
        subtitleFa = "پس‌زمینه ساده و کم‌مصرف بدون منظره و بارش",
        subtitleEn = "Clean minimal backdrop with zero scenery particles",
    );

    companion object {
        fun fromId(raw: String?): BackgroundAtmosphere {
            val clean = raw?.trim().orEmpty()
            return entries.find {
                it.id.equals(clean, ignoreCase = true) || it.name.equals(clean, ignoreCase = true)
            } ?: LEAF_FALL
        }
    }
}

enum class GraphicsQuality(
    val id: String,
    val titleFa: String,
    val titleSlangFa: String,
    val titleEn: String,
) {
    HIGH("high", "گرافیک بالا (با جزئیات و افکت)", "حداکثر گرافیک 🔥", "High Detail"),
    BALANCED("balanced", "متعادل", "تعادل سرعت و زیبایی", "Balanced"),
    LOW("low", "گرافیک سبک (سرعت بالا و کم‌مصرف)", "فوق سریع و سبک ⚡", "Lite / Battery"),
    ;

    companion object {
        fun fromId(raw: String?): GraphicsQuality {
            val clean = raw?.trim().orEmpty()
            return entries.find { it.id == clean || it.name == clean } ?: HIGH
        }
    }
}

enum class AppSpeedPreset(
    val id: String,
    val durationScale: Float,
    val titleFa: String,
    val titleSlangFa: String,
    val titleEn: String,
) {
    NORMAL("normal", 1.0f, "عادی", "معمولی", "Normal"),
    FAST("fast", 0.55f, "سریع", "تند و فرز 🚀", "Fast"),
    TURBO("turbo", 0.25f, "توربو (حداکثر سرعت)", "نورانی ⚡", "Turbo"),
    ;

    companion object {
        fun fromId(raw: String?): AppSpeedPreset {
            val clean = raw?.trim().orEmpty()
            return entries.find { it.id == clean || it.name == clean } ?: NORMAL
        }
    }
}

enum class AppCornerStyle(
    val id: String,
    val titleFa: String,
    val titleEn: String,
) {
    SHARP("sharp", "تیز و رسمی", "Crisp"),
    CLASSIC("classic", "متعادل", "Classic"),
    PILL_SOFT("pill_soft", "نرم و گرد", "Soft Pill"),
}

enum class AppCardStyle(
    val id: String,
    val titleFa: String,
    val titleSlangFa: String,
    val titleEn: String,
    val subtitleFa: String,
    val subtitleEn: String,
) {
    QUIZ_BLUE(
        id = "quiz_blue",
        titleFa = "آبی سه‌بعدی کوییز (پیش‌فرض)",
        titleSlangFa = "کادر آبی کوییزی (پیش‌فرض) 💙",
        titleEn = "Quiz Blue 3D (Default)",
        subtitleFa = "کادرهای براق آبی اقیانوسی با لبه سه‌بعدی و متن سفید خوانا",
        subtitleEn = "Glossy ocean-blue 3D frames with crisp white typography",
    ),
    SKY_BLUE(
        id = "sky_blue",
        titleFa = "آبی آسمانی روشن",
        titleSlangFa = "آبی آسمونی روشن 🌤️",
        titleEn = "Sky Blue Soft",
        subtitleFa = "کادر آبی آسمانی لطیف و روشن برای خوانایی نرم روزانه",
        subtitleEn = "Soft bright sky-blue frames for airy daylight clarity",
    ),
    ROYAL_GOLD_BLUE(
        id = "royal_gold_blue",
        titleFa = "آبی سلطنتی با حاشیه طلایی",
        titleSlangFa = "آبی لاکچری طلایی 👑",
        titleEn = "Royal Navy & Gold",
        subtitleFa = "آبی سرمه‌ای عمیق با لبه‌های سه‌بعدی طلایی درخشان",
        subtitleEn = "Deep royal navy 3D cards trimmed with gleaming gold",
    ),
    GLASS_WHITE(
        id = "glass_white",
        titleFa = "سفید شیشه‌ای کلاسیک",
        titleSlangFa = "سفید شیشه‌ای 🤍",
        titleEn = "Frosted White Glass",
        subtitleFa = "کادر سفید شفاف و مرتب برای ظاهر مینیمال روشن",
        subtitleEn = "Crisp frosted white cards for a clean classic look",
    ),
    THEME_MATCHED(
        id = "theme_matched",
        titleFa = "هم‌رنگ تم اصلی برنامه",
        titleSlangFa = "هماهنگ با تم 🎨",
        titleEn = "Match App Theme",
        subtitleFa = "تبعیت خودکار رنگ کادرها از پالت رنگی و حالت روز/شب برنامه",
        subtitleEn = "Automatically matches your active color palette & dark mode",
    );

    companion object {
        fun fromId(raw: String?): AppCardStyle {
            val clean = raw?.trim().orEmpty()
            return entries.find {
                it.id.equals(clean, ignoreCase = true) || it.name.equals(clean, ignoreCase = true)
            } ?: QUIZ_BLUE
        }
    }
}

enum class AiProvider(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val subtitleFa: String,
    val subtitleEn: String,
    val shortFa: String,
    val shortEn: String,
) {
    GEMINI(
        id = "gemini",
        titleFa = "گوگل جمنای (Gemini)",
        titleEn = "Google Gemini",
        subtitleFa = "هوش مصنوعی پیش‌فرض برنامه (بدون نیاز به کلید مجزا)",
        subtitleEn = "Built-in Gemini engine (no extra API key needed)",
        shortFa = "جمنای",
        shortEn = "Gemini",
    ),
    CHATGPT(
        id = "chatgpt",
        titleFa = "چت‌جی‌پی‌تی (ChatGPT)",
        titleEn = "OpenAI ChatGPT",
        subtitleFa = "مدل‌های OpenAI با انتخاب مدل اختصاصی (نیازمند کلید در Secrets)",
        subtitleEn = "OpenAI GPT / Reasoning models (uses OPENAI_API_KEY secret)",
        shortFa = "چت‌جی‌پی‌تی",
        shortEn = "ChatGPT",
    );

    companion object {
        fun fromId(raw: String?): AiProvider {
            val clean = raw?.trim().orEmpty()
            return entries.find {
                it.id.equals(clean, ignoreCase = true) || it.name.equals(clean, ignoreCase = true)
            } ?: GEMINI
        }
    }
}

enum class OpenAiModelPreset(
    val id: String,
    val modelName: String,
    val titleFa: String,
    val titleEn: String,
    val subtitleFa: String,
    val subtitleEn: String,
    val supportsTemperature: Boolean,
) {
    GPT_4O_MINI(
        id = "gpt_4o_mini",
        modelName = "gpt-4o-mini",
        titleFa = "جی‌پی‌تی ۴o مینی",
        titleEn = "GPT-4o mini",
        subtitleFa = "پیشنهادی • سریع، سبک و دقیق برای بازی و داوری",
        subtitleEn = "Recommended • Fast, lightweight & sharp for gameplay",
        supportsTemperature = true,
    ),
    GPT_4O(
        id = "gpt_4o",
        modelName = "gpt-4o",
        titleFa = "جی‌پی‌تی ۴o",
        titleEn = "GPT-4o",
        subtitleFa = "مدل پرچمدار • تحلیل عمیق، فارسی روان و کلمات خلاقانه",
        subtitleEn = "Flagship Omni • Rich reasoning & creative word suggestions",
        supportsTemperature = true,
    ),
    GPT_4_1_MINI(
        id = "gpt_4_1_mini",
        modelName = "gpt-4.1-mini",
        titleFa = "جی‌پی‌تی ۴.۱ مینی",
        titleEn = "GPT-4.1 mini",
        subtitleFa = "نسل جدید چابک • اجرای بسیار دقیق قوانین و خروجی JSON",
        subtitleEn = "Next-gen agile • Strong rule following & structured judging",
        supportsTemperature = true,
    ),
    O4_MINI(
        id = "o4_mini",
        modelName = "o4-mini",
        titleFa = "مدل استدلالی o4-mini",
        titleEn = "o4-mini (Reasoning)",
        subtitleFa = "استدلال منطقی عمیق • ایده‌آل برای داوری پیچیده و کارنامه",
        subtitleEn = "Reasoning specialist • Deep logic for tricky judging & coaching",
        supportsTemperature = false,
    );

    companion object {
        fun fromId(raw: String?): OpenAiModelPreset {
            val clean = raw?.trim().orEmpty()
            return entries.find {
                it.id == clean || it.modelName == clean || it.name == clean
            } ?: GPT_4O_MINI
        }
    }
}

enum class AiModelPreset(
    val id: String,
    val modelName: String,
    val titleFa: String,
    val titleEn: String,
    val subtitleFa: String,
    val subtitleEn: String,
    val supportsMinimalThinking: Boolean,
) {
    HYDROGEN_4(
        id = "hydrogen_4",
        modelName = "gemini-4-hydrogen",
        titleFa = "جمنی ۴ هیدروژن",
        titleEn = "Gemini 4 Hydrogen",
        subtitleFa = "پیشنهادی • هوشمند و دقیق برای تحلیل و داوری",
        subtitleEn = "Recommended • Balanced speed & intelligence",
        supportsMinimalThinking = false,
    ),
    FLASH_LITE_35(
        id = "flash_lite_35",
        modelName = "gemini-3.5-flash-lite",
        titleFa = "جمنی ۳.۵ فلش لایت",
        titleEn = "Gemini 3.5 Flash-Lite",
        subtitleFa = "فوق‌سریع • کمترین تأخیر و مصرف سبک‌تر",
        subtitleEn = "Ultra Fast • Minimal latency & lightweight",
        supportsMinimalThinking = true,
    ),
    FLASH_38(
        id = "flash_38",
        modelName = "gemini-3.8-flash",
        titleFa = "جمنی ۳.۸ فلش",
        titleEn = "Gemini 3.8 Flash",
        subtitleFa = "پایدار و کلاسیک • مناسب چت و راهنما",
        subtitleEn = "Classic Flash • Reliable for coaching & Q&A",
        supportsMinimalThinking = false,
    ),
    ARGON_4(
        id = "argon_4",
        modelName = "gemini-4-argon",
        titleFa = "جمنی ۴ آرگون",
        titleEn = "Gemini 4 Argon",
        subtitleFa = "قدرت استدلال بالا • تحلیل عمیق (نیازمند سرویس فعال)",
        subtitleEn = "Pro Reasoning • Deepest analysis (Blaze plan)",
        supportsMinimalThinking = false,
    );

    companion object {
        fun fromId(raw: String?): AiModelPreset {
            val clean = raw?.trim().orEmpty()
            return entries.find {
                it.id == clean || it.modelName == clean || it.name == clean
            } ?: HYDROGEN_4
        }
    }
}

enum class AiThinkingPreset(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val subtitleFa: String,
    val subtitleEn: String,
) {
    FAST(
        id = "fast",
        titleFa = "سریع",
        titleEn = "Fast",
        subtitleFa = "پاسخ‌دهی فوری با کمترین مکث (مناسب حین مسابقه)",
        subtitleEn = "Fastest turnaround with minimal latency (ideal mid-round)",
    ),
    BALANCED(
        id = "balanced",
        titleFa = "متعادل",
        titleEn = "Balanced",
        subtitleFa = "تعادل بهینه بین سرعت پاسخ و دقت استدلال",
        subtitleEn = "Optimal balance between speed and reasoning quality",
    ),
    DEEP(
        id = "deep",
        titleFa = "عمیق و دقیق",
        titleEn = "Deep",
        subtitleFa = "تحلیل عمیق‌تر برای کارنامه، داوری پیچیده و مشاوره",
        subtitleEn = "Deeper reasoning for report cards, judging & coaching",
    );

    companion object {
        fun fromId(raw: String?): AiThinkingPreset {
            val clean = raw?.trim().orEmpty()
            return entries.find { it.id == clean || it.name == clean } ?: FAST
        }
    }
}

enum class AiResponseStyle(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val promptInstruction: String,
) {
    CONCISE(
        id = "concise",
        titleFa = "خلاصه و کوتاه",
        titleEn = "Concise",
        promptInstruction = "Keep the response ultra-concise (around 50-75 words, 2-3 punchy sentences or bullets).",
    ),
    BALANCED(
        id = "balanced",
        titleFa = "متعادل و روان",
        titleEn = "Balanced",
        promptInstruction = "Keep the response balanced and natural (around 85-115 words, clear 3-4 lines).",
    ),
    DETAILED(
        id = "detailed",
        titleFa = "کامل و تحلیلی",
        titleEn = "Detailed",
        promptInstruction = "Provide a richer, analytical explanation (around 130-175 words) while staying clear and TTS-friendly.",
    );

    companion object {
        fun fromId(raw: String?): AiResponseStyle {
            val clean = raw?.trim().orEmpty()
            return entries.find { it.id == clean || it.name == clean } ?: BALANCED
        }
    }
}

enum class AiSpeechTone(
    val id: String,
    val titleFa: String,
    val titleSlangFa: String,
    val titleEn: String,
    val subtitleFa: String,
    val subtitleEn: String,
    val sampleFa: String,
    val sampleEn: String,
    val promptInstruction: String,
) {
    FORMAL(
        id = "formal",
        titleFa = "رسمی",
        titleSlangFa = "رسمی و اتوکشیده 👔",
        titleEn = "Formal",
        subtitleFa = "محترمانه، کتابی و دقیق بدون اصطلاحات عامیانه",
        subtitleEn = "Polite, structured, and crisp without slang",
        sampleFa = "سلام! در این دور با حرف «م» واژگان «مرجان» و «ماکارونی» بیشترین امتیاز را کسب می‌کنند.",
        sampleEn = "Greetings. For this round, uncommon nouns earn the maximum ten points.",
        promptInstruction = "Speech Tone — FORMAL (رسمی): Speak in a polished, respectful, dignified formal style with accurate literary vocabulary and zero street slang.",
    ),
    CREATIVE(
        id = "creative",
        titleFa = "خلاقانه",
        titleSlangFa = "خلاق و شاعرانه ✨",
        titleEn = "Creative",
        subtitleFa = "تصویرساز، پر از استعاره و ترکیب‌های تازه و ادبی",
        subtitleEn = "Imaginative metaphors, wordplay & storytelling flair",
        sampleFa = "حرف «م» دریچه‌ای به باغ واژه‌هاست؛ با «مهتاب» و «مسقطی» صحنه را جادویی کن!",
        sampleEn = "Let this letter paint a vivid canvas—pick rare gems that leave opponents dazzled!",
        promptInstruction = "Speech Tone — CREATIVE (خلاقانه): Speak imaginatively with vivid imagery, poetic metaphors, clever wordplay, and original expressive phrasing.",
    ),
    EDUCATIONAL(
        id = "educational",
        titleFa = "آموزنده",
        titleSlangFa = "معلم و نکته‌سنج 📚",
        subtitleFa = "توضیح شفاف، نکات لغوی، املایی و ترفندهای یادگیری",
        titleEn = "Educational",
        subtitleEn = "Mentor-like tips, word facts & memory tricks",
        sampleFa = "نکته طلایی حرف «م»: اسم‌های کمیاب مثل «میترا» یا «مربای به» شانس امتیاز ۱۰ را دوچندان می‌کنند!",
        sampleEn = "Pro vocabulary tip: pairing rarer proper nouns with specific dishes doubles your 10-point odds.",
        promptInstruction = "Speech Tone — EDUCATIONAL (آموزنده): Speak like a warm, sharp mentor; highlight interesting word meanings, cultural/geographic facts, spelling nuances, or memory tricks.",
    ),
    FUNNY(
        id = "funny",
        titleFa = "خنده‌دار",
        titleSlangFa = "بامزه و روده‌بر 😂",
        titleEn = "Funny",
        subtitleFa = "شوخ‌طبع، بانمک و پر از تیکه‌های خنده‌دار درباره کلمات",
        subtitleEn = "Playful banter, witty jokes & comedic punchlines",
        sampleFa = "فقط تو حرف «م» ننویسی «موز» که همسایه‌تونم همین الان نوشته! یه کلمه بیار حریف کُپ کنه!",
        sampleEn = "Whatever you do, skip the obvious words everyone and their grandma already picked!",
        promptInstruction = "Speech Tone — FUNNY (خنده‌دار): Speak in a genuinely hilarious, witty comedic style full of light jokes, playful teasing, and punchy humor while keeping facts and rules accurate.",
    ),
    LITTLE_GIRL(
        id = "little_girl",
        titleFa = "دختر کوچولو",
        titleSlangFa = "دختر کوچولوی ناز (اوجولات) 🎀",
        titleEn = "Little Girl",
        subtitleFa = "لحن شیرین و نینی‌وار بچگانه (اوجولات، نینی، دد، موخوام، جوجو، به‌به)",
        subtitleEn = "Cute playful toddler talk (Ojoolat, Nini, Dada, Mokham)",
        sampleFa = "آخ جونییی! موخوام با «م» کلی کلمه کیوت بنویسم، مثلاً «مامانی» و «موز»؛ بعدشم بریم دَدَ اوجولات بخوریم نینی! 🎀🍬",
        sampleEn = "Yayyy! I wanna write super cute words like a sweet little princess, then go get yummy choco-treats! 🎀",
        promptInstruction = "Speech Tone — LITTLE GIRL / PERSIAN BABY-TALK (دختر کوچولو): Speak in an adorable, playful little-girl Persian toddler voice. Naturally weave in authentic Persian baby-talk terms like «اوجولات / اوجولی» (instead of شکلات), «نینی» (baby/doll), «دَدَ» (going out), «بِه‌بِه‌ / نَنا» (food), «اَبی / آبو» (water), «جوجو» (little birdie/cutie), «تاتی‌تاتی», «موخوام / نَمخوام», «آجی», and cute suffixes like «ـول / ـوجی» (e.g., عروسوک، گولوجو) with playful phonetic charm—while still returning 100% valid, accurate game words and fair verdicts!",
    ),
    LATI(
        id = "lati",
        titleFa = "لاتی",
        titleSlangFa = "لاتی و داش‌مشتی (ملوان کشتی) ⚓",
        titleEn = "Lati / Dash Mashti",
        subtitleFa = "داش‌مشتی، لوطی‌وار و بامرام (مشتی، ملوان کشتی، ستون، چاکریم، سالار، لنگر بنداز)",
        subtitleEn = "Old-school chivalrous street slang (Mashti, Sotoun, Chakrim)",
        sampleFa = "به مولا که مشتی هستی، ملوانِ کشتی هستی! لنگر بنداز ستون، یه کلمه با «م» بذار رو میز که کل بندر حظ کنه! چاکریم سالار ⚓🦁",
        sampleEn = "Pure legend, captain of the ship! Drop anchor right here and smash this round with pure style!",
        promptInstruction = "Speech Tone — LATI / DASH MASHTI (لاتی و داش‌مشتی): Speak in authentic, respectful, chivalrous old-school Iranian Lati / Dash-Mashti street slang (کاملاً بامرام و بدون فحش یا بی‌ادبی). Naturally sprinkle classic phrases like «مشتی هستی، ملوانِ کشتی هستی!», «ستون / ستونِ رفاقت», «سالار / سلطان», «چاکریم به مولا / کَرتم», «خاک زیر پاتیم», «ناز نفست», «بامرام / بامعرفت», «لنگر بنداز رفیق», «جلوی امواج وایسادن», and «سلامتی رفقای کاردرست» while keeping all game answers and judging accurate!",
    ),
    GEN_Z_80S(
        id = "gen_z_80s",
        titleFa = "دهه هشتادی",
        titleSlangFa = "دهه هشتادی و گنگ (رل، اکس، پیک‌می) 🎧",
        titleEn = "80s Gen-Z",
        subtitleFa = "اصطلاحات نسل زد (رل، اکس، پیک‌می، کراش، وایب، کرینج، مود، رد فلگ)",
        subtitleEn = "Trendy Iranian Gen-Z slang (Rel, Ex, Pick Me, Crush, Vibe, Cringe)",
        sampleFa = "وایب این دور خیلی موده! فیک و پیک‌می نباش رفیق، یه کلمه گنگ بنویس که نه اکس کرینج شه، نه کراش رد فلگ بزنه! 😎✨",
        sampleEn = "This round passes the vibe check! Drop a low-key iconic word—zero cringe, pure main-character mood! ✨",
        promptInstruction = "Speech Tone — DAHEH HASHTADI / IRANIAN GEN-Z (دهه هشتادی): Speak like a trendy Iranian Gen-Z / Daheh-Hashtadi teenager/young adult. Naturally mix modern Persian chat slang with authentic buzzwords like «رل» (relationship/partner), «اکس» (ex), «پیک‌می» (Pick Me), «کراش» (crush), «وایب» (vibe / وایب خفن یا سمی), «کرینج» (cringe), «مود» (mood / فاز لحظه‌ای), «رد فلگ» (red flag), «فیک» (fake), «سینگل» (single), and «گنگ» with playful social-media energy, while keeping actual words, rules, and scores 100% accurate!",
    );

    companion object {
        fun fromId(raw: String?): AiSpeechTone {
            val clean = raw?.trim().orEmpty()
            return entries.find { it.id == clean || it.name == clean } ?: FORMAL
        }
    }
}

enum class AiTtsLanguage(
    val id: String,
    val bcp47Code: String?,
    val titleFa: String,
    val titleSlangFa: String,
    val titleEn: String,
    val subtitleFa: String,
    val subtitleEn: String,
    val accentStyleHint: String,
    val sampleTestPhrase: String,
) {
    AUTO(
        id = "auto",
        bcp47Code = null,
        titleFa = "خودکار (هوشمند)",
        titleSlangFa = "خودکار (تشخیص هوشمند 🤖)",
        titleEn = "Auto Detect",
        subtitleFa = "تشخیص خودکار فارسی یا انگلیسی بر اساس متن و زبان برنامه",
        subtitleEn = "Automatically selects Persian (fa-IR) or English based on text",
        accentStyleHint = "natural native pronunciation",
        sampleTestPhrase = "سلام! من گوینده هوشمند بازی اسم فامیل هستم.\nاین خط دوم تست صدا برای بررسی مکث و سرعت خواندن است.\nامیدوارم در این دور از بازی امتیاز کامل بگیرید!",
    ),
    PERSIAN(
        id = "fa-IR",
        bcp47Code = "fa-IR",
        titleFa = "فارسی (ایران)",
        titleSlangFa = "فارسیِ شیک (ایران 🇮🇷)",
        titleEn = "Persian (Iran)",
        subtitleFa = "تلفظ اصیل فارسی معیار حتی روی گوشی‌های بدون TTS فارسی",
        subtitleEn = "Native Iranian Persian voice even without device Persian TTS",
        accentStyleHint = "Speak in fluent, warm, natural native Iranian Persian",
        sampleTestPhrase = "درود بر شما! این صدای اختصاصی هوش مصنوعی برنامه است.\nتمام خط‌های متن بدون بریدگی و با سرعت دلخواه شما خوانده می‌شوند.\nآماده رقابت در بازی اسم فامیل هستید؟",
    ),
    ENGLISH_US(
        id = "en-US",
        bcp47Code = "en-US",
        titleFa = "انگلیسی آمریکایی",
        titleSlangFa = "انگلیسی آمریکایی (🇺🇸)",
        titleEn = "American English (US)",
        subtitleFa = "لهجه استاندارد و روان انگلیسی آمریکایی (en-US)",
        subtitleEn = "Clear General American English accent (en-US)",
        accentStyleHint = "Speak with a crisp, natural General American English accent",
        sampleTestPhrase = "Hey there! You are listening to the built-in American English AI voice.\nLine two checks your preferred reading speed and line-pause setting.\nGood luck scoring big in Esm Famil!",
    ),
    ENGLISH_GB(
        id = "en-GB",
        bcp47Code = "en-GB",
        titleFa = "انگلیسی بریتانیایی",
        titleSlangFa = "انگلیسی بریتانیایی (🇬🇧)",
        titleEn = "British English (UK)",
        subtitleFa = "لهجه اصیل و شیک انگلیسی بریتانیایی (en-GB)",
        subtitleEn = "Refined British Received Pronunciation accent (en-GB)",
        accentStyleHint = "Speak with a refined, articulate British English RP accent",
        sampleTestPhrase = "Good day! You are listening to the built-in British English voice studio.\nThis second line previews your chosen reading pace and pause flow.\nBest of luck in your next round!",
    ),
    ENGLISH_IN(
        id = "en-IN",
        bcp47Code = "en-IN",
        titleFa = "انگلیسی هندی",
        titleSlangFa = "انگلیسی هندی (🇮🇳)",
        titleEn = "Indian English (IN)",
        subtitleFa = "لهجه واضح و گرم انگلیسی هندی (en-IN)",
        subtitleEn = "Warm, expressive Indian English accent (en-IN)",
        accentStyleHint = "Speak with a warm, clear, natural Indian English accent",
        sampleTestPhrase = "Namaste and hello! This is the built-in Indian English AI voice.\nThis second line previews your custom reading speed and line pauses.\nEnjoy playing Esm Famil!",
    );

    companion object {
        fun fromId(raw: String?): AiTtsLanguage {
            val clean = raw?.trim().orEmpty()
            return entries.find {
                it.id.equals(clean, ignoreCase = true) || it.name.equals(clean, ignoreCase = true)
            } ?: AUTO
        }
    }
}

enum class AiTtsGender(
    val id: String,
    val titleFa: String,
    val titleSlangFa: String,
    val titleEn: String,
    val subtitleFa: String,
    val subtitleEn: String,
) {
    FEMALE(
        id = "female",
        titleFa = "زن (صدای بانو)",
        titleSlangFa = "بانو (صدای خانوم 👩)",
        titleEn = "Female",
        subtitleFa = "گوینده خانم با صدای گرم و شفاف",
        subtitleEn = "Warm, clear female narrator",
    ),
    MALE(
        id = "male",
        titleFa = "مرد (صدای آقا)",
        titleSlangFa = "آقا (صدای مردونه 👨)",
        titleEn = "Male",
        subtitleFa = "گوینده آقا با صدای رسا و پرانرژی",
        subtitleEn = "Rich, expressive male narrator",
    );

    companion object {
        fun fromId(raw: String?): AiTtsGender {
            val clean = raw?.trim().orEmpty()
            return entries.find {
                it.id.equals(clean, ignoreCase = true) || it.name.equals(clean, ignoreCase = true)
            } ?: FEMALE
        }
    }
}

const val REFEREE_AUTO = "AUTO"
const val REFEREE_SELF = "SELF"
const val MAX_MULTIPLAYER_PLAYERS = 12

data class GameSettings(
    val selectedLetters: Set<String> = PERSIAN_ALPHABET.toSet(),
    val timerSeconds: Int = 120,
    val roundsCount: Int = 3,
    val botDifficulty: BotDifficulty = BotDifficulty.MEDIUM,
    val aiBotSmartnessLevel: Int = 8,
    val aiBotSpeedLevel: Int = 7,
    val letterPickMode: LetterPickMode = LetterPickMode.RANDOM_FROM_SELECTED,
    val manualLetter: String = "م",
    val manualSecondaryLetter: String = "ب",
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val musicTrack: MusicTrack = MusicTrack.CALM_EVENING,
    val soundEffectPack: SoundEffectPack = SoundEffectPack.CLASSIC_CHIME,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.PERSIAN,
    val gameVariant: GameVariant = GameVariant.CLASSIC,
    val soloRefereeChoice: String = REFEREE_AUTO,
    val fontPreset: AppFontPreset = AppFontPreset.VAZIRMATN,
    val customFontPath: String = "",
    val customFontName: String = "",
    val fontScalePreset: FontScalePreset = FontScalePreset.NORMAL,
    val colorPalette: AppColorPalette = AppColorPalette.ROYAL_PERSIAN,
    val customPrimaryColorHex: Long = 0xFF0E7490L,
    val customSecondaryColorHex: Long = 0xFFD4AF37L,
    val cornerStyle: AppCornerStyle = AppCornerStyle.CLASSIC,
    val musicVolume: Float = 0.35f,
    val sfxVolume: Float = 0.85f,
    val hapticsEnabled: Boolean = true,
    val keepScreenOn: Boolean = true,
    val reduceAnimations: Boolean = false,
    val animationLevel: AnimationLevel = AnimationLevel.FULL,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    val appSpeedPreset: AppSpeedPreset = AppSpeedPreset.NORMAL,
    val batterySaverEnabled: Boolean = false,
    val enable3dSurfaces: Boolean = true,
    val backgroundAtmosphere: BackgroundAtmosphere = BackgroundAtmosphere.LEAF_FALL,
    val cardStyle: AppCardStyle = AppCardStyle.QUIZ_BLUE,
    val confirmBeforeStop: Boolean = false,
    val aiEnabled: Boolean = true,
    val aiProvider: AiProvider = AiProvider.GEMINI,
    val aiModelPreset: AiModelPreset = AiModelPreset.HYDROGEN_4,
    val openAiModelPreset: OpenAiModelPreset = OpenAiModelPreset.GPT_4O_MINI,
    val aiThinkingPreset: AiThinkingPreset = AiThinkingPreset.FAST,
    val aiResponseStyle: AiResponseStyle = AiResponseStyle.BALANCED,
    val aiSpeechTone: AiSpeechTone = AiSpeechTone.FORMAL,
    val aiCreativity: Float = 0.7f,
    val aiAutoReadAloud: Boolean = false,
    val aiTtsLanguage: AiTtsLanguage = AiTtsLanguage.AUTO,
    val aiTtsGender: AiTtsGender = AiTtsGender.FEMALE,
    val aiTtsSpeed: Float = 1.0f,
    val aiTtsPauseBetweenLines: Boolean = true,
    val playPassiveMode: Boolean = true,
) {
    val effectiveAnimationsOff: Boolean
        get() = batterySaverEnabled || animationLevel == AnimationLevel.OFF

    val effectiveReduceAnimations: Boolean
        get() = reduceAnimations || batterySaverEnabled || animationLevel != AnimationLevel.FULL
}

enum class PlayerAvatar(
    val id: String,
    val titleFa: String,
    val isHumanCharacter: Boolean = false,
    val isGameCharacter: Boolean = false,
) {
    PEN_MASTER("pen_master", "استاد قلم"),
    CROWN("crown", "تاج‌دار"),
    SCHOLAR("scholar", "حکیم"),
    EXPLORER("explorer", "جهانگرد"),
    LION("lion", "شیر بیشه"),
    LIGHTNING("lightning", "تیزهوش"),
    KID_BOY("kid_boy", "پسربچه", isHumanCharacter = true),
    KID_GIRL("kid_girl", "دختربچه", isHumanCharacter = true),
    TEEN_BOY("teen_boy", "پسر جوان", isHumanCharacter = true),
    TEEN_GIRL("teen_girl", "دختر جوان", isHumanCharacter = true),
    ADULT_MAN("adult_man", "مرد خوش‌تیپ", isHumanCharacter = true),
    ADULT_WOMAN("adult_woman", "بانوی زیبا", isHumanCharacter = true),
    ELDER_MAN("elder_man", "آقای باوقار", isHumanCharacter = true),
    ELDER_WOMAN("elder_woman", "بانوی باوقار", isHumanCharacter = true),
    GAME_SPARTAN("game_spartan", "خدای جنگ", isGameCharacter = true),
    GAME_WITCHER("game_witcher", "گرگ سفید", isGameCharacter = true),
    GAME_ASSASSIN("game_assassin", "اساسین سایه", isGameCharacter = true),
    GAME_OUTLAW("game_outlaw", "یاغی غرب", isGameCharacter = true),
    GAME_RAIDER("game_raider", "بانوی ماجراجو", isGameCharacter = true),
    GAME_AGENT("game_agent", "مأمور ویژه", isGameCharacter = true),
    GAME_SAMURAI("game_samurai", "سامورایی شبح", isGameCharacter = true),
    GAME_SORCERESS("game_sorceress", "ساحره آرکین", isGameCharacter = true),
    GAME_CYBER_SOLDIER("game_cyber_soldier", "اسپارتان فضایی", isGameCharacter = true),
    GAME_SOULS_KNIGHT("game_souls_knight", "شوالیه خاکستر", isGameCharacter = true),
    GAME_NEON_DUELIST("game_neon_duelist", "مأمور نئون", isGameCharacter = true),
    GAME_TREASURE_HUNTER("game_treasure_hunter", "کاشف گنج", isGameCharacter = true);

    val has3DPortrait: Boolean get() = isHumanCharacter || isGameCharacter
}

data class PlayerLevelInfo(
    val level: Int,
    val titleFa: String,
    val minWins: Int,
    val nextLevelWins: Int?,
    val nextLevelTitleFa: String?,
    val minXp: Int = minWins * 50,
    val nextLevelXp: Int? = nextLevelWins?.let { it * 50 },
) {
    val isMaxLevel: Boolean get() = nextLevelWins == null

    fun progressFraction(totalWins: Int): Float {
        val target = nextLevelWins ?: return 1f
        val span = (target - minWins).coerceAtLeast(1)
        return ((totalWins - minWins).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }

    fun progressFractionXp(xp: Int): Float {
        val target = nextLevelXp ?: return 1f
        val span = (target - minXp).coerceAtLeast(1)
        return ((xp - minXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }

    fun winsRemaining(totalWins: Int): Int {
        val target = nextLevelWins ?: return 0
        return (target - totalWins).coerceAtLeast(0)
    }

    fun xpRemaining(xp: Int): Int {
        val target = nextLevelXp ?: return 0
        return (target - xp).coerceAtLeast(0)
    }
}

object LevelProgression {
    const val XP_PER_WIN = 50
    const val XP_PER_DRAW = 25
    const val XP_PER_LOSS = 10

    private data class LevelTier(val level: Int, val titleFa: String, val minWins: Int, val minXp: Int)

    private val tiers = listOf(
        LevelTier(1, "تازه‌وارد", 0, 0),
        LevelTier(2, "شاگرد زرنگ", 2, 100),
        LevelTier(3, "کلمه‌شناس", 4, 200),
        LevelTier(4, "خوش‌قلم", 7, 350),
        LevelTier(5, "استاد واژه‌ها", 11, 550),
        LevelTier(6, "قهرمان اسم فامیل", 16, 800),
        LevelTier(7, "اسطوره ادبیات", 23, 1150),
        LevelTier(8, "افسانه بی‌رقیب", 31, 1550),
        LevelTier(9, "نابغه واژه‌پردازی", 40, 2000),
        LevelTier(10, "سلطان اسم فامیل", 50, 2500),
        LevelTier(11, "امپراتور قلم", 64, 3200),
        LevelTier(12, "جاودانه ادب", 80, 4000),
    )

    fun fromWins(totalWins: Int): PlayerLevelInfo {
        val safeWins = totalWins.coerceAtLeast(0)
        val idx = tiers.indexOfLast { safeWins >= it.minWins }.coerceAtLeast(0)
        val current = tiers[idx]
        val next = tiers.getOrNull(idx + 1)
        return PlayerLevelInfo(
            level = current.level,
            titleFa = current.titleFa,
            minWins = current.minWins,
            nextLevelWins = next?.minWins,
            nextLevelTitleFa = next?.titleFa,
            minXp = current.minXp,
            nextLevelXp = next?.minXp,
        )
    }

    fun fromXp(xp: Int): PlayerLevelInfo {
        val safeXp = xp.coerceAtLeast(0)
        val idx = tiers.indexOfLast { safeXp >= it.minXp }.coerceAtLeast(0)
        val current = tiers[idx]
        val next = tiers.getOrNull(idx + 1)
        return PlayerLevelInfo(
            level = current.level,
            titleFa = current.titleFa,
            minWins = current.minWins,
            nextLevelWins = next?.minWins,
            nextLevelTitleFa = next?.titleFa,
            minXp = current.minXp,
            nextLevelXp = next?.minXp,
        )
    }

    fun effectiveXp(totalWins: Int, levelPoints: Int): Int {
        return maxOf(levelPoints.coerceAtLeast(0), totalWins.coerceAtLeast(0) * XP_PER_WIN)
    }

    fun allTiers(): List<PlayerLevelInfo> {
        return tiers.mapIndexed { index, tier ->
            val next = tiers.getOrNull(index + 1)
            PlayerLevelInfo(
                level = tier.level,
                titleFa = tier.titleFa,
                minWins = tier.minWins,
                nextLevelWins = next?.minWins,
                nextLevelTitleFa = next?.titleFa,
                minXp = tier.minXp,
                nextLevelXp = next?.minXp,
            )
        }
    }
}

enum class HonorBadge(
    val id: String,
    val titleFa: String,
    val requirementFa: String,
    val targetValue: Int,
    val difficulty: AchievementDifficulty,
    val coinReward: Int,
) {
    FIRST_VICTORY("first_victory", "نشان نخستین پیروزی", "کسب ۱ برد در مسابقات", 1, AchievementDifficulty.EASY, 50),
    RISING_STAR("rising_star", "ستاره نوظهور", "کسب ۳ برد در مسابقات", 3, AchievementDifficulty.MEDIUM, 75),
    FIVE_WINS_WARRIOR("five_wins", "نشان پنجگانه پیروزی", "کسب ۵ برد در مسابقات", 5, AchievementDifficulty.MEDIUM, 120),
    TEN_WINS_MASTER("ten_wins", "مدال استاد ده‌گانه", "کسب ۱۰ برد در مسابقات", 10, AchievementDifficulty.HARD, 200),
    TWENTY_WINS_LEGEND("twenty_wins", "تاج اسطوره اسم فامیل", "کسب ۲۰ برد در مسابقات", 20, AchievementDifficulty.EPIC, 400),
    STREAK_CHAMPION("streak_champion", "قهرمان شکست‌ناپذیر", "۳ برد پیاپی بدون باخت", 3, AchievementDifficulty.HARD, 150),
    HARD_MODE_CONQUEROR("hard_conqueror", "فاتح حریف حرفه‌ای", "۱ برد در سطح حریف حرفه‌ای", 1, AchievementDifficulty.HARD, 250),
    CAREER_SCORER("career_scorer", "گنجینه امتیاز", "کسب ۱۰۰۰ امتیاز کلی", 1000, AchievementDifficulty.EPIC, 300);

    fun currentProgress(stats: AppStats): Int {
        return when (this) {
            FIRST_VICTORY, RISING_STAR, FIVE_WINS_WARRIOR, TEN_WINS_MASTER, TWENTY_WINS_LEGEND -> stats.totalWins
            STREAK_CHAMPION -> stats.bestWinStreak
            HARD_MODE_CONQUEROR -> stats.hardWins
            CAREER_SCORER -> stats.totalCareerScore
        }
    }

    fun isUnlocked(stats: AppStats): Boolean = currentProgress(stats) >= targetValue

    companion object {
        fun unlockedFor(stats: AppStats): List<HonorBadge> = entries.filter { it.isUnlocked(stats) }
    }
}

enum class PlayerGender(
    val id: String,
    val titleFa: String,
    val titleEn: String,
) {
    UNSPECIFIED("unspecified", "تعیین نشده", "Not specified"),
    MALE("male", "آقا", "Male"),
    FEMALE("female", "خانم", "Female");

    fun title(language: AppLanguage): String = when (language) {
        AppLanguage.PERSIAN -> titleFa
        AppLanguage.PERSIAN_SLANG -> when (this) {
            UNSPECIFIED -> "تعیین نشده"
            MALE -> "آقا / داداش"
            FEMALE -> "خانم / آبجی"
        }
        AppLanguage.ENGLISH -> titleEn
    }

    companion object {
        fun fromId(raw: String?): PlayerGender {
            val clean = raw?.trim()?.lowercase().orEmpty()
            return when (clean) {
                "male", "m", "man", "آقا", "مرد" -> MALE
                "female", "f", "woman", "خانم", "زن" -> FEMALE
                else -> UNSPECIFIED
            }
        }
    }
}

enum class MatchOutcome {
    WIN,
    DRAW,
    LOSS,
}

data class AppStats(
    val playerName: String = "بازیکن",
    val avatar: PlayerAvatar = PlayerAvatar.PEN_MASTER,
    val selectedGameCharacterId: String = "",
    val customPhotoBase64: String = "",
    val googleUid: String = "",
    val googleEmail: String = "",
    val googlePhotoUrl: String = "",
    val gender: PlayerGender = PlayerGender.UNSPECIFIED,
    val birthDateJalali: String = "",
    val ageYears: Int? = null,
    val totalGamesPlayed: Int = 0,
    val totalWins: Int = 0,
    val totalDraws: Int = 0,
    val totalLosses: Int = 0,
    val totalCareerScore: Int = 0,
    val highScore: Int = 0,
    val currentWinStreak: Int = 0,
    val bestWinStreak: Int = 0,
    val hardWins: Int = 0,
    val perfectRounds: Int = 0,
    val coins: Int = 0,
    val hearts: Int = EconomyAndEnergyEngine.DEFAULT_HEARTS,
    val levelPoints: Int = 0,
) {
    val isGoogleSignedIn: Boolean get() = googleUid.isNotBlank()
    val effectiveAgeYears: Int?
        get() = birthDateJalali.takeIf { it.isNotBlank() }
            ?.let { PersianCalendarHelper.calculateAgeFromJalaliString(it) }
            ?: ageYears?.takeIf { it in 1..120 }
    val effectiveLevelXp: Int get() = LevelProgression.effectiveXp(totalWins, levelPoints)
    val levelInfo: PlayerLevelInfo get() = LevelProgression.fromXp(effectiveLevelXp)
    val unlockedBadges: List<HonorBadge> get() = HonorBadge.unlockedFor(this)
    val effectiveLosses: Int
        get() = if (totalLosses + totalDraws > 0 || totalGamesPlayed == 0) {
            totalLosses.coerceAtLeast(0)
        } else {
            (totalGamesPlayed - totalWins).coerceAtLeast(0)
        }
    val winRatePercent: Int
        get() = if (totalGamesPlayed <= 0) 0 else ((totalWins * 100f) / totalGamesPlayed).toInt().coerceIn(0, 100)
    val drawRatePercent: Int
        get() = if (totalGamesPlayed <= 0) 0 else ((totalDraws * 100f) / totalGamesPlayed).toInt().coerceIn(0, 100)
    val lossRatePercent: Int
        get() = if (totalGamesPlayed <= 0) 0 else ((effectiveLosses * 100f) / totalGamesPlayed).toInt().coerceIn(0, 100)
}

data class MatchProgressionDelta(
    val earnedCareerScore: Int,
    val winBonusPoints: Int,
    val oldLevel: PlayerLevelInfo,
    val newLevel: PlayerLevelInfo,
    val newlyUnlockedBadges: List<HonorBadge>,
    val coinBreakdown: MatchCoinBreakdown = MatchCoinBreakdown(),
    val newlyUnlockedAchievements: List<AchievementDefinition> = emptyList(),
) {
    val leveledUp: Boolean get() = newLevel.level > oldLevel.level
}

enum class GameMode(val titleFa: String, val subtitleFa: String) {
    AI("هوش مصنوعی", "رقابت با ربات هوشمند در ۳ سطح"),
    LOCAL_NETWORK("شبکه محلی", "همگام‌سازی تا ۱۲ بازیکن (وای‌فای / بلوتوث)"),
    ONLINE("آنلاین", "مسابقه ابری و اینترنتی تا ۱۲ بازیکن"),
}

enum class LocalTransportType(val titleFa: String, val subtitleFa: String) {
    WIFI("وای‌فای محلی", "اتصال تا ۱۲ بازیکن روی یک وای‌فای یا هات‌اسپات"),
    BLUETOOTH("بلوتوث", "اتصال چندنفره مستقیم با بلوتوث"),
}

enum class LocalRole {
    HOST,
    GUEST,
}

enum class LocalConnectionStatus(val labelFa: String) {
    IDLE("آماده اتصال"),
    HOSTING("در انتظار پیوستن بازیکنان..."),
    SCANNING("در حال جست‌وجوی بازی‌های اطراف..."),
    CONNECTING("در حال برقراری ارتباط..."),
    CONNECTED("متصل و آماده بازی"),
    ERROR("خطا در اتصال"),
}

data class DiscoveredPeer(
    val id: String,
    val name: String,
    val address: String,
    val port: Int,
    val transport: LocalTransportType,
    val isPaired: Boolean = false,
)

data class MultiplayerParticipant(
    val id: String,
    val name: String,
    val avatar: PlayerAvatar = PlayerAvatar.PEN_MASTER,
    val photoBase64: String = "",
    val photoUrl: String = "",
    val isHost: Boolean = false,
    val isReferee: Boolean = false,
    val isBot: Boolean = false,
    val totalScore: Int = 0,
    val lastRoundScore: Int = 0,
    val hasSubmittedRound: Boolean = false,
)

data class LocalLobbyState(
    val transport: LocalTransportType = LocalTransportType.WIFI,
    val role: LocalRole? = null,
    val status: LocalConnectionStatus = LocalConnectionStatus.IDLE,
    val statusDetail: String = "",
    val roomName: String = "",
    val hostIpAddress: String = "",
    val hostPort: Int = 0,
    val discoveredPeers: List<DiscoveredPeer> = emptyList(),
    val opponentName: String? = null,
    val opponentAvatar: PlayerAvatar? = null,
    val participants: List<MultiplayerParticipant> = emptyList(),
    val selectedRefereeId: String = REFEREE_AUTO,
    val localPlayerId: String = "host",
    val maxPlayers: Int = MAX_MULTIPLAYER_PLAYERS,
    val waitingForOpponentAnswers: Boolean = false,
    val errorMessage: String? = null,
)

enum class OnlineRoomStatus {
    IDLE,
    CREATING,
    JOINING,
    WAITING,
    PLAYING,
    RESULTS,
    FINISHED,
    ERROR,
}

data class OnlineLobbyState(
    val isSignedIn: Boolean = false,
    val isAuthenticating: Boolean = false,
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val roomCode: String = "",
    val role: LocalRole? = null,
    val status: OnlineRoomStatus = OnlineRoomStatus.IDLE,
    val statusDetail: String = "",
    val participants: List<MultiplayerParticipant> = emptyList(),
    val selectedRefereeId: String = REFEREE_AUTO,
    val refereeName: String = "",
    val gameVariant: GameVariant = GameVariant.CLASSIC,
    val totalRounds: Int = 3,
    val timerSeconds: Int = 120,
    val waitingForOthers: Boolean = false,
    val errorMessage: String? = null,
)

data class CachedCategoryDescriptor(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val placeholderHint: String,
    val persianWordCount: Int,
    val englishWordCount: Int,
    val orderIndex: Int,
)

data class LocalCacheStatus(
    val categoriesCachedCount: Int = Category.entries.size,
    val categoriesCacheVersion: Int = 1,
    val lastCategoriesCachedAtMs: Long = 0L,
    val hasPendingProgressSync: Boolean = false,
    val pendingDailySyncCount: Int = 0,
    val lastCloudSyncAtMs: Long = 0L,
    val hasCachedDraftRound: Boolean = false,
)

data class DailyChallengeSpec(
    val dateKey: String,
    val targetLetter: String,
    val categories: List<Category>,
    val timerSeconds: Int = 90,
)

data class DailyChallengeSubmission(
    val dateKey: String,
    val targetLetter: String,
    val categoryIds: List<String>,
    val score: Int,
    val validCount: Int,
    val elapsedSeconds: Int,
    val completedAtMs: Long,
    val syncedToCloud: Boolean = false,
)

data class DailyLeaderboardEntry(
    val userId: String,
    val displayName: String,
    val avatar: PlayerAvatar = PlayerAvatar.PEN_MASTER,
    val photoUrl: String = "",
    val customPhotoBase64: String = "",
    val dateKey: String = "",
    val targetLetter: String = "",
    val score: Int = 0,
    val validCount: Int = 0,
    val elapsedSeconds: Int = 0,
    val rank: Int = 0,
    val updatedAtMs: Long = 0L,
    val isLocalPending: Boolean = false,
)

data class DailyChallengeUiState(
    val spec: DailyChallengeSpec,
    val localSubmission: DailyChallengeSubmission? = null,
    val leaderboard: List<DailyLeaderboardEntry> = emptyList(),
    val globalRank: Int? = null,
    val totalParticipants: Int = 0,
    val isLoadingLeaderboard: Boolean = false,
    val isSubmittingScore: Boolean = false,
    val isOfflineFallback: Boolean = false,
    val leaderboardError: String? = null,
)

data class ActiveRoundState(
    val roundNumber: Int,
    val totalRounds: Int,
    val targetLetter: String,
    val totalDurationSeconds: Int,
    val remainingSeconds: Int,
    val answers: Map<Category, String> = Category.entries.associateWith { "" },
    val usedLetters: List<String> = emptyList(),
    val gameMode: GameMode = GameMode.AI,
    val opponentName: String = "حریف هوشمند",
    val isHost: Boolean = true,
    val secondaryTargetLetter: String? = null,
    val gameVariant: GameVariant = GameVariant.CLASSIC,
    val participants: List<MultiplayerParticipant> = emptyList(),
    val selectedRefereeId: String = REFEREE_AUTO,
    val refereeName: String = "",
    val localPlayerId: String = "local",
    val onlineRoomCode: String = "",
    val activeCategories: List<Category> = Category.entries,
    val isDailyChallenge: Boolean = false,
    val dailyDateKey: String = "",
)

data class PlayerCategoryAnswerEntry(
    val playerId: String,
    val playerName: String,
    val avatar: PlayerAvatar = PlayerAvatar.PEN_MASTER,
    val photoBase64: String = "",
    val photoUrl: String = "",
    val answer: String,
    val convertedAnswer: String? = null,
    val isValid: Boolean,
    val startsWithCorrectLetter: Boolean,
    val score: Int,
    val isShared: Boolean,
    val matchedLetter: String? = null,
)

data class CategoryEvaluation(
    val category: Category,
    val playerAnswer: String,
    val botAnswer: String,
    val isPlayerValid: Boolean,
    val isKnownInWordBank: Boolean,
    val isSharedAnswer: Boolean,
    val playerScore: Int,
    val botScore: Int,
    val startsWithCorrectLetter: Boolean,
    val convertedPlayerAnswer: String? = null,
    val convertedBotAnswer: String? = null,
    val matchedLetter: String? = null,
    val peerAnswers: List<PlayerCategoryAnswerEntry> = emptyList(),
)

data class RoundResult(
    val roundNumber: Int,
    val totalRounds: Int = 1,
    val targetLetter: String,
    val evaluations: List<CategoryEvaluation>,
    val playerRoundScore: Int,
    val botRoundScore: Int,
    val gameMode: GameMode = GameMode.AI,
    val opponentName: String = "حریف هوشمند",
    val isHost: Boolean = true,
    val secondaryTargetLetter: String? = null,
    val gameVariant: GameVariant = GameVariant.CLASSIC,
    val selectedRefereeId: String = REFEREE_AUTO,
    val refereeName: String = "",
    val isLocalUserReferee: Boolean = true,
    val localPlayerId: String = "local",
    val participants: List<MultiplayerParticipant> = emptyList(),
    val verdicts: Map<String, Boolean> = emptyMap(),
    val isDailyChallenge: Boolean = false,
    val dailyDateKey: String = "",
    val elapsedSeconds: Int = 0,
)

data class MatchSummary(
    val rounds: List<RoundResult>,
    val playerTotalScore: Int,
    val botTotalScore: Int,
    val gameMode: GameMode = GameMode.AI,
    val opponentName: String = "حریف هوشمند",
    val progressionDelta: MatchProgressionDelta? = null,
    val gameVariant: GameVariant = GameVariant.CLASSIC,
    val standings: List<MultiplayerParticipant> = emptyList(),
)

object PersianTextHelper {
    private val diacriticsRegex = Regex("[\\u064B-\\u065F\\u0670\\u0640\\u200C\\u200D\\s\\p{Punct}]+")
    private val repeatedCharRegex = Regex("^(.)\\1+$")

    fun normalize(input: String): String {
        return input.trim()
            .replace('آ', 'ا')
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('ٱ', 'ا')
            .replace('ك', 'ک')
            .replace('ي', 'ی')
            .replace('ى', 'ی')
            .replace('ئ', 'ی')
            .replace('ة', 'ه')
            .replace('ۀ', 'ه')
            .replace(diacriticsRegex, "")
            .lowercase()
    }

    fun firstNormalizedLetter(input: String): String? {
        val cleaned = normalize(input)
        return cleaned.firstOrNull()?.toString()
    }

    fun startsWithTargetLetter(input: String, targetLetter: String): Boolean {
        val first = firstNormalizedLetter(input) ?: return false
        val targetNorm = normalize(targetLetter)
        return first == targetNorm
    }

    fun isPlausibleWord(input: String, targetLetter: String): Boolean {
        val norm = normalize(input)
        if (norm.length < 2) return false
        if (!startsWithTargetLetter(input, targetLetter)) return false
        if (repeatedCharRegex.matches(norm)) return false
        return true
    }

    fun containsAllTargetLetters(
        input: String,
        primaryLetter: String,
        secondaryLetter: String?,
    ): Boolean {
        val normInput = normalize(input)
        if (normInput.isEmpty()) return false
        val normPrimary = normalize(primaryLetter).firstOrNull() ?: return false
        if (!normInput.contains(normPrimary)) return false
        val normSecondary = secondaryLetter
            ?.takeIf { it.isNotBlank() }
            ?.let { normalize(it).firstOrNull() }
            ?: return true
        return if (normSecondary == normPrimary) {
            normInput.count { it == normPrimary } >= 2
        } else {
            normInput.contains(normSecondary)
        }
    }

    fun isPlausibleChallengerWord(
        input: String,
        primaryLetter: String,
        secondaryLetter: String?,
    ): Boolean {
        val norm = normalize(input)
        if (norm.length < 2) return false
        if (!containsAllTargetLetters(input, primaryLetter, secondaryLetter)) return false
        if (repeatedCharRegex.matches(norm)) return false
        return true
    }

    fun toPersianDigits(value: Int): String = toPersianDigits(value.toString())

    fun toPersianDigits(text: String): String {
        val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
        val sb = StringBuilder(text.length)
        for (ch in text) {
            if (ch in '0'..'9') {
                sb.append(persianDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatDurationLabel(seconds: Int): String {
        if (seconds <= 0) return "بدون زمان"
        val mins = seconds / 60
        val secs = seconds % 60
        return when {
            mins > 0 && secs == 0 -> "${toPersianDigits(mins)} دقیقه"
            mins > 0 -> "${toPersianDigits(mins)} دقیقه و ${toPersianDigits(secs)} ثانیه"
            else -> "${toPersianDigits(secs)} ثانیه"
        }
    }

    fun formatClock(seconds: Int): String {
        val safe = seconds.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        val formatted = "%02d:%02d".format(mins, secs)
        return toPersianDigits(formatted)
    }
}
