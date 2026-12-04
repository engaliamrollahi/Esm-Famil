package com.example.model

enum class AgeBracket {
    NONE,
    KID,
    TEEN,
    YOUNG_ADULT,
    ADULT,
    SENIOR;

    companion object {
        fun fromAge(ageYears: Int?): AgeBracket {
            val age = ageYears?.takeIf { it in 1..120 } ?: return NONE
            return when {
                age <= 12 -> KID
                age <= 19 -> TEEN
                age <= 35 -> YOUNG_ADULT
                age <= 55 -> ADULT
                else -> SENIOR
            }
        }
    }
}

data class PersonaProfile(
    val playerName: String = "",
    val gender: PlayerGender = PlayerGender.UNSPECIFIED,
    val ageYears: Int? = null,
) {
    val cleanName: String?
        get() = playerName.trim().takeIf {
            it.isNotBlank() && it != "بازیکن" && !it.equals("Player", ignoreCase = true)
        }

    val ageBracket: AgeBracket
        get() = AgeBracket.fromAge(ageYears)

    /**
     * When both gender and age are unset, all demographic dialogue adaptations
     * remain unchanged (بدون تغییر).
     */
    val hasDemographics: Boolean
        get() = gender != PlayerGender.UNSPECIFIED || ageBracket != AgeBracket.NONE
}

/**
 * Pure-Kotlin humorous colloquial Persian (فارسی محاوره‌ای / خودمونی) and
 * age/gender-aware dialogue engine.
 */
object PersianHumorAndPersonaEngine {

    private val SAFE_PHRASE_REPLACEMENTS: List<Pair<String, String>> = listOf(
        "آیا مطمئن هستید که می‌خواهید" to "مطمئنی دیگه می‌خوای",
        "آیا مطمئن هستید" to "مطمئنی دیگه",
        "آیا می‌خواهید" to "می‌خوای",
        "نمی‌توانید" to "نمی‌تونی",
        "می‌توانید" to "می‌تونی",
        "می‌خواهید" to "می‌خوای",
        "نمی‌شود" to "نمیشه",
        "می‌شود" to "میشه",
        "می‌گردد" to "میشه",
        "می‌ماند" to "می‌مونه",
        "می‌باشند" to "هستن",
        "می‌باشد" to "هستش",
        "می‌کنند" to "می‌کنن",
        "می‌کند" to "می‌کنه",
        "می‌دهند" to "می‌دن",
        "می‌دهد" to "می‌ده",
        "انتخاب کنید" to "انتخاب کن",
        "بررسی کنید" to "یه چک بکن",
        "وارد کنید" to "بنویس",
        "صبر کنید" to "یه لحظه وایسا",
        "تلاش کنید" to "دوباره بزن",
        "بزنید" to "بزن",
        "کنید" to "کن",
        "هستید" to "هستی",
        "دارید" to "داری",
        "شوید" to "بشی",
        "شدید" to "شدی",
        "بمانید" to "بمون",
        "بپرسید" to "بپرس",
        "پیشنهاد دهید" to "پیشنهاد بده",
        "اضافه می‌شود" to "اضافه میشه",
        "ذخیره نخواهد شد" to "ذخیره نمیشه ها",
        "انصراف" to "بی‌خیال",
        "تایید" to "حله",
        "تأیید" to "حله",
    )

    fun colloquializePersian(text: String): String {
        if (text.isBlank()) return text
        var result = text
        for ((formal, slang) in SAFE_PHRASE_REPLACEMENTS) {
            if (result.contains(formal)) {
                val pattern = Regex("(?<=^|[\\s،.!؟(«:\\-])${Regex.escape(formal)}(?=$|[\\s،.!؟)»:\\-])")
                result = pattern.replace(result, slang)
            }
        }
        return result
    }

    fun selectLocalizedText(
        language: AppLanguage,
        persona: PersonaProfile,
        standardFa: String,
        slangFa: String,
        en: String,
        personalizedFa: ((PersonaProfile) -> String)? = null,
        personalizedSlangFa: ((PersonaProfile) -> String)? = null,
        personalizedEn: ((PersonaProfile) -> String)? = null,
    ): String {
        if (!persona.hasDemographics) {
            return when (language) {
                AppLanguage.PERSIAN -> standardFa
                AppLanguage.PERSIAN_SLANG -> slangFa
                AppLanguage.ENGLISH -> en
            }
        }
        return when (language) {
            AppLanguage.PERSIAN -> personalizedFa?.invoke(persona) ?: standardFa
            AppLanguage.PERSIAN_SLANG -> personalizedSlangFa?.invoke(persona) ?: slangFa
            AppLanguage.ENGLISH -> personalizedEn?.invoke(persona) ?: en
        }
    }

    /**
     * Returns null when neither gender nor age is set so callers leave text unchanged.
     */
    fun vocative(persona: PersonaProfile, language: AppLanguage): String? {
        if (!persona.hasDemographics) return null
        val name = persona.cleanName
        val age = persona.ageBracket
        val gender = persona.gender
        return when (language) {
            AppLanguage.PERSIAN -> when (age) {
                AgeBracket.KID -> when (gender) {
                    PlayerGender.MALE -> if (name != null) "آقاپسر گل $name" else "قهرمان کوچولو"
                    PlayerGender.FEMALE -> if (name != null) "دختر گلم $name" else "پرنسس باهوش"
                    PlayerGender.UNSPECIFIED -> if (name != null) "$name کوچولو" else "قهرمان کوچولو"
                }
                AgeBracket.TEEN -> when (gender) {
                    PlayerGender.MALE -> if (name != null) "آقا $name عزیز" else "نوجوان باهوش"
                    PlayerGender.FEMALE -> if (name != null) "دخترخانم $name" else "بانوی جوان"
                    PlayerGender.UNSPECIFIED -> if (name != null) "$name عزیز" else "نوجوان بااستعداد"
                }
                AgeBracket.YOUNG_ADULT -> when (gender) {
                    PlayerGender.MALE -> if (name != null) "جناب $name" else "جناب آقا"
                    PlayerGender.FEMALE -> if (name != null) "بانو $name" else "بانوی گرامی"
                    PlayerGender.UNSPECIFIED -> if (name != null) "$name عزیز" else "جوان خوش‌فکر"
                }
                AgeBracket.ADULT -> when (gender) {
                    PlayerGender.MALE -> if (name != null) "جناب آقای $name" else "آقای محترم"
                    PlayerGender.FEMALE -> if (name != null) "سرکار خانم $name" else "بانوی محترم"
                    PlayerGender.UNSPECIFIED -> if (name != null) "استاد $name" else "استاد گرامی"
                }
                AgeBracket.SENIOR -> when (gender) {
                    PlayerGender.MALE -> if (name != null) "پیشکسوت گرامی $name" else "بزرگوار عزیز"
                    PlayerGender.FEMALE -> if (name != null) "بانوی بزرگوار $name" else "بانوی پیشکسوت"
                    PlayerGender.UNSPECIFIED -> if (name != null) "پیشکسوت $name" else "پیشکسوت گرامی"
                }
                AgeBracket.NONE -> when (gender) {
                    PlayerGender.MALE -> if (name != null) "جناب $name" else "آقا"
                    PlayerGender.FEMALE -> if (name != null) "بانو $name" else "بانو"
                    PlayerGender.UNSPECIFIED -> null
                }
            }

            AppLanguage.PERSIAN_SLANG -> when (age) {
                AgeBracket.KID -> when (gender) {
                    PlayerGender.MALE -> if (name != null) "آقاکوچولوی زرنگ $name" else "فسقلیِ باهوش"
                    PlayerGender.FEMALE -> if (name != null) "پرنسس $name شیطون" else "کوچولوی نابغه"
                    PlayerGender.UNSPECIFIED -> if (name != null) "$nameِ فسقلی" else "نابغه‌کوچولو"
                }
                AgeBracket.TEEN -> when (gender) {
                    PlayerGender.MALE -> if (name != null) "داداش گیمر $name" else "دهه‌نودیِ شاخ"
                    PlayerGender.FEMALE -> if (name != null) "آبجی خفن $name" else "گیمرِ باکلاس"
                    PlayerGender.UNSPECIFIED -> if (name != null) "لِول‌بالا $name" else "رفیقِ گیمر"
                }
                AgeBracket.YOUNG_ADULT -> when (gender) {
                    PlayerGender.MALE -> if (name != null) "داش مشتی $name" else "داش گلم"
                    PlayerGender.FEMALE -> if (name != null) "خانوم‌گل $name" else "ملکه‌بانو"
                    PlayerGender.UNSPECIFIED -> if (name != null) "$nameِ پایه" else "رفیقِ پایه"
                }
                AgeBracket.ADULT -> when (gender) {
                    PlayerGender.MALE -> if (name != null) "آقا مهندس $name" else "آقا رییس"
                    PlayerGender.FEMALE -> if (name != null) "خانم دکتر $name" else "خانم مدیر"
                    PlayerGender.UNSPECIFIED -> if (name != null) "استاد $name" else "رییسِ کاربلد"
                }
                AgeBracket.SENIOR -> when (gender) {
                    PlayerGender.MALE -> if (name != null) "عموجون/حاج‌آقا $name" else "بزرگِ میدون"
                    PlayerGender.FEMALE -> if (name != null) "خاله‌جون $name" else "پیشکسوتِ پرانرژی"
                    PlayerGender.UNSPECIFIED -> if (name != null) "پیشکسوت $name" else "پیشکسوتِ کاردرست"
                }
                AgeBracket.NONE -> when (gender) {
                    PlayerGender.MALE -> if (name != null) "داش گلم $name" else "داداش مشتی"
                    PlayerGender.FEMALE -> if (name != null) "خانوم‌گل $name" else "آبجی گلم"
                    PlayerGender.UNSPECIFIED -> null
                }
            }

            AppLanguage.ENGLISH -> when (age) {
                AgeBracket.KID -> when (gender) {
                    PlayerGender.MALE -> if (name != null) "Little Champ $name" else "Little Champ"
                    PlayerGender.FEMALE -> if (name != null) "Smart Princess $name" else "Smart Princess"
                    PlayerGender.UNSPECIFIED -> if (name != null) "Whiz Kid $name" else "Whiz Kid"
                }
                AgeBracket.TEEN -> when (gender) {
                    PlayerGender.MALE -> if (name != null) "Pro Gamer $name" else "Pro Bro"
                    PlayerGender.FEMALE -> if (name != null) "Quiz Queen $name" else "Quiz Star"
                    PlayerGender.UNSPECIFIED -> if (name != null) "Level-Up $name" else "Ace Gamer"
                }
                AgeBracket.YOUNG_ADULT -> when (gender) {
                    PlayerGender.MALE -> if (name != null) "Bro $name" else "Dude"
                    PlayerGender.FEMALE -> if (name != null) "Queen $name" else "Miss Ace"
                    PlayerGender.UNSPECIFIED -> if (name != null) "Pal $name" else "Bestie"
                }
                AgeBracket.ADULT -> when (gender) {
                    PlayerGender.MALE -> if (name != null) "Boss $name" else "Chief"
                    PlayerGender.FEMALE -> if (name != null) "Ma'am $name" else "Boss Lady"
                    PlayerGender.UNSPECIFIED -> if (name != null) "Maestro $name" else "Maestro"
                }
                AgeBracket.SENIOR -> when (gender) {
                    PlayerGender.MALE -> if (name != null) "Grandmaster $name" else "Legend Sir"
                    PlayerGender.FEMALE -> if (name != null) "Grand Dame $name" else "Legend Ma'am"
                    PlayerGender.UNSPECIFIED -> if (name != null) "Legend $name" else "Grandmaster"
                }
                AgeBracket.NONE -> when (gender) {
                    PlayerGender.MALE -> if (name != null) "Mr. $name" else "Sir"
                    PlayerGender.FEMALE -> if (name != null) "Ms. $name" else "Ma'am"
                    PlayerGender.UNSPECIFIED -> null
                }
            }
        }
    }

    fun personaBadgeSummary(persona: PersonaProfile, language: AppLanguage): String {
        if (!persona.hasDemographics) {
            return when (language) {
                AppLanguage.PERSIAN -> "سن و جنسیت تعیین نشده ← لحن و دیالوگ‌ها بدون تغییر است."
                AppLanguage.PERSIAN_SLANG -> "هنوز سن و جنسیتتو نزدی؛ دیالوگا فعلاً عمومی و بدون تغییرن!"
                AppLanguage.ENGLISH -> "Age & gender not set — dialogues stay standard/unchanged."
            }
        }
        val title = vocative(persona, language).orEmpty()
        return when (language) {
            AppLanguage.PERSIAN -> "لحن دیالوگ‌ها بر اساس سن و جنسیت شخصی‌سازی شده: «$title»"
            AppLanguage.PERSIAN_SLANG -> "ایول! دیالوگا مخصوصِ «$title» خنده‌دار و کوک شدن!"
            AppLanguage.ENGLISH -> "Dialogues personalized for: \"$title\""
        }
    }

    // --- 1. Energy Dialog Texts (Full / Low / Exhausted) ---

    fun energyFullTitle(persona: PersonaProfile, language: AppLanguage): String {
        val v = vocative(persona, language)
        return selectLocalizedText(
            language = language,
            persona = persona,
            standardFa = "انرژی کامل است",
            slangFa = "فولِ فولی! انرژی تا خرخره پره ☕⚡",
            en = "Energy is Full!",
            personalizedFa = { if (v != null) "$v، انرژی شما کامل است" else "انرژی کامل است" },
            personalizedSlangFa = {
                when (it.ageBracket) {
                    AgeBracket.KID -> "ایول $v! باتریت صد در صده! 🔋⚡"
                    AgeBracket.TEEN -> "گنگت بالاست $v! انرژی فولِ فوله 🔥"
                    AgeBracket.SENIOR -> "ماشالا $v! از جوونا هم پرانرژی‌تری ☕⚡"
                    else -> "فولِ فولی $v! انرژی تا خرخره پره ☕⚡"
                }
            },
            personalizedEn = { if (v != null) "$v, Energy is Full!" else "Energy is Full!" },
        )
    }

    fun energyFullBody(
        persona: PersonaProfile,
        language: AppLanguage,
        current: Int,
        max: Int,
        isOrangeBoost: Boolean,
    ): String {
        val v = vocative(persona, language)
        if (isOrangeBoost) {
            val cStr = formatCount(current, language)
            val mStr = formatCount(max, language)
            return selectLocalizedText(
                language = language,
                persona = persona,
                standardFa = "نوشابه انرژی‌زا فعال است! هم‌اکنون $cStr/$mStr انرژی داری و نوار انرژی تا رسیدن به $mStr نارنجی می‌ماند.",
                slangFa = "اوه اوه! دوپینگ انرژی‌زا زدی ($cStr/$mStr)! تا برگرده رو $mStr نوار همین‌جوری نارنجی و وحشی می‌مونه! 🧡⚡",
                en = "Energy Drink boost active! You have $cStr/$mStr energy, keeping the bar orange until it reaches $mStr.",
                personalizedFa = { "$v، نوشابه انرژی‌زا فعال است! الان $cStr/$mStr انرژی داری و تا $mStr نوار نارنجی می‌ماند." },
                personalizedSlangFa = { "ای جان $v! دوپینگ انرژی‌زا رو زدی ($cStr/$mStr)؛ تا نیاد روی $mStr نوارش نارنجی می‌مونه و حریفو می‌ترکونی! 🧡⚡" },
            )
        }
        val mStr = formatCount(max, language)
        return selectLocalizedText(
            language = language,
            persona = persona,
            standardFa = "هر $mStr نوار انرژی قهوه شما پر است و آماده رقابت هستید!",
            slangFa = "هر $mStr فنجون قهوه داغ و آماده‌ست! پاشو کل‌کل رو شروع کن قبل اینکه یخ کنه! ☕😄",
            en = "All $mStr coffee energy bars are full and ready for action!",
            personalizedFa = { "$v، هر $mStr نوار انرژی قهوه شما پر است و آماده مسابقه هستید!" },
            personalizedSlangFa = {
                when (it.ageBracket) {
                    AgeBracket.KID -> "$v! کلِ $mStr تا خطِ انرژی سبزه سبزه! بپر تو میدون ببینم چیکار می‌کنی! 🚀"
                    AgeBracket.TEEN -> "$v! $mStr از $mStr پره؛ الان وقتشه حریفو بی‌صدا ببری تو قوطی! 😎☕"
                    AgeBracket.SENIOR -> "$v عزیز! با این $mStr انرژی کامل، جوونا جلوت کم میارن! بفرما میدون! 🌟"
                    else -> "$v! $mStr تا انرژی حاضره؛ یه دست اسم‌فامیلِ خفن بزنی خستگیت در میره! ☕😂"
                }
            },
        )
    }

    fun energyLowTitle(persona: PersonaProfile, language: AppLanguage, current: Int, max: Int): String {
        val cStr = formatCount(current, language)
        val mStr = formatCount(max, language)
        val v = vocative(persona, language)
        return selectLocalizedText(
            language = language,
            persona = persona,
            standardFa = "انرژی قهوه ($cStr/$mStr)",
            slangFa = "تهِ فنجون! ($cStr/$mStr) ☕😅",
            en = "Coffee Energy ($cStr/$mStr)",
            personalizedFa = { "$v، انرژی قهوه ($cStr/$mStr)" },
            personalizedSlangFa = { "$v، تهِ فنجونه ها! ($cStr/$mStr) ☕😅" },
        )
    }

    fun energyExhaustedTitle(persona: PersonaProfile, language: AppLanguage): String {
        val v = vocative(persona, language)
        return selectLocalizedText(
            language = language,
            persona = persona,
            standardFa = "خیلی خسته شدی یکم استراحت کن",
            slangFa = "سوخت تموم شد! بنزین به ته‌دیگ رسید 🪫😂",
            en = "You're exhausted! Take a little rest",
            personalizedFa = {
                val n = persona.cleanName
                when (persona.gender) {
                    PlayerGender.MALE -> if (n != null) "$v عزیز، خیلی خسته شدی یکم استراحت کن" else "$v، خیلی خسته شدی یکم استراحت کن"
                    PlayerGender.FEMALE -> if (n != null) "$v عزیز، خیلی خسته شدی یکم استراحت کن" else "$v، خیلی خسته شدی یکم استراحت کن"
                    PlayerGender.UNSPECIFIED -> "$v، خیلی خسته شدی یکم استراحت کن"
                }
            },
            personalizedSlangFa = {
                when (it.ageBracket) {
                    AgeBracket.KID -> "آخ آخ $v! شارژت صفر شد، گوشی هم دلش سوخت! 🪫😂"
                    AgeBracket.TEEN -> "$v رفیق! مغزت هنگ کرد انقدر کلمه ردیف کردی! یه کافئین برسان! 🤯☕"
                    AgeBracket.YOUNG_ADULT -> "$v! زاپاس هم تموم شد، مغزت ارور ۴۰۴ داد! 😂🪫"
                    AgeBracket.ADULT -> "$v! سیستم خطای کمبود کافئین داد؛ یه فنجون قهوه یا انرژی‌زا لازمه! ☕⚡"
                    AgeBracket.SENIOR -> "$v عزیز! انقدر جوون‌هارو بردی انرژی تموم شد، یه نفسی تازه کن! 😄☕"
                    AgeBracket.NONE -> "$v! باتری صفرِ صفر شد؛ یا قهوه بزن یا انرژی‌زا! 🪫😂"
                }
            },
            personalizedEn = { "$v, you're out of energy! Grab coffee or an energy drink!" },
        )
    }

    fun energyExhaustedBody(persona: PersonaProfile, language: AppLanguage): String {
        val v = vocative(persona, language)
        return selectLocalizedText(
            language = language,
            persona = persona,
            standardFa = "انرژی شما به ۰ رسیده است! می‌توانی منتظر تایمر بازیابی بمانی، یک قهوه بخوری (+۱ انرژی) یا با انرژی‌زا ۱۵ انرژی بگیری (نوار انرژی تا رسیدن به ۱۰ نارنجی می‌شود).",
            slangFa = "کفِ قابلمه رو هم لیس زدی! 😅 می‌تونی وایسی تایمر خودش پر شه، یه قهوه (+۱ انرژی) بزنی تو رگ، یا یه نوشابه انرژی‌زا بخوری ۱۵تا انرژی بگیری و نوارت تا ۱۰ نارنجی بشه!",
            en = "Your energy reached 0! Wait for the recovery timer, drink Coffee (+1 energy), or take an Energy Drink for 15 energy (bar turns orange until 10).",
            personalizedFa = { "$v، انرژی شما به ۰ رسیده است! منتظر تایمر بمان، یک قهوه بخور (+۱) یا با انرژی‌زا ۱۵ انرژی بگیر (نوار تا ۱۰ نارنجی می‌شود)." },
            personalizedSlangFa = { "$v، دیگه حتی بخار قهوه هم نمونده! 😂 یه قهوه بزن (+۱ انرژی) یا نوشابه انرژی‌زا وا کن ۱۵تا بگیر تا نوارت تا ۱۰ نارنجی و وحشی بشه!" },
        )
    }

    // --- 2. Gameplay Dialogs (Stop Confirm, Exit Confirm, 20/20 Confetti) ---

    fun stopConfirmTitle(persona: PersonaProfile, language: AppLanguage): String {
        return selectLocalizedText(
            language = language,
            persona = persona,
            standardFa = "توقف و پایان دور",
            slangFa = "زود استپ می‌زنی؟ 🤔",
            en = "Stop This Round?",
            personalizedSlangFa = { "${vocative(it, language)}، الان استپ می‌زنی؟ 🤔" },
        )
    }

    fun stopConfirmBody(persona: PersonaProfile, language: AppLanguage, emptyCount: Int): String {
        val countStr = formatCount(emptyCount, language)
        val v = vocative(persona, language)
        return selectLocalizedText(
            language = language,
            persona = persona,
            standardFa = "هنوز $countStr بخش خالی مانده است. مطمئنید می‌خواهید دور را تمام کنید؟",
            slangFa = "هنوز $countStr تا خونه سفید و خالی مونده ها! مطمئنی می‌خوای الکی امتیاز مفت بدی به حریف؟ 😂",
            en = "You still have $countStr empty categories. Finish the round now?",
            personalizedFa = { "$v، هنوز $countStr بخش خالی مانده است. مطمئنید می‌خواهید دور را تمام کنید؟" },
            personalizedSlangFa = {
                when (it.ageBracket) {
                    AgeBracket.KID -> "$v! $countStr تا خونه خالیه هنوز، یه فکر کوچولو دیگه بکنی می‌ترکونی ها! مطمئنی؟"
                    AgeBracket.TEEN -> "عجله نکن $v! $countStr تا خونه خالی مونده، نکنه حریف ازت جلو بیفته؟ 😅"
                    else -> "$v، هنوز $countStr تا خونه خالیه ها! حیفه الکی امتیاز بپره، مطمئنی؟ 😂"
                }
            },
        )
    }

    fun exitMatchTitle(persona: PersonaProfile, language: AppLanguage): String {
        return selectLocalizedText(
            language = language,
            persona = persona,
            standardFa = "خروج از بازی",
            slangFa = "در میری؟! 🏃💨",
            en = "Leave Match",
            personalizedSlangFa = { "${vocative(it, language)}، داری در میری؟! 🏃💨" },
        )
    }

    fun exitMatchBody(persona: PersonaProfile, language: AppLanguage): String {
        val v = vocative(persona, language)
        return selectLocalizedText(
            language = language,
            persona = persona,
            standardFa = "آیا می‌خواهید از این دور خارج شوید؟ پیشرفت فعلی ذخیره نخواهد شد.",
            slangFa = "اگه الان بپری بیرون کل کلمه‌هایی که زحمت کشیدی دود میشه میره هوا ها! واقعاً می‌خوای جا بزنی؟ 😅",
            en = "Are you sure you want to leave this round? Current progress won't be saved.",
            personalizedFa = { "$v، آیا می‌خواهید از این دور خارج شوید؟ پیشرفت فعلی ذخیره نمی‌شود." },
            personalizedSlangFa = { "$v، وسط میدون فرار می‌کنی؟! 😂 همه زحمتات دود میشه میره هوا ها، مطمئنی؟" },
        )
    }

    fun all20BannerText(persona: PersonaProfile, language: AppLanguage): String {
        val v = vocative(persona, language)
        return selectLocalizedText(
            language = language,
            persona = persona,
            standardFa = "آفرین! هر ۲۰ دسته‌بندی تکمیل شد! 🎉",
            slangFa = "ماشالا به این دست‌فرمون! هر ۲۰تاشو پر کردی، بزن استپ بترکه! 🔥🎉",
            en = "Awesome! All 20 categories completed! 🎉",
            personalizedFa = { "آفرین $v! هر ۲۰ دسته‌بندی تکمیل شد! 🎉" },
            personalizedSlangFa = { "ایول $v! هر ۲۰تاشو قورت دادی، سریع بزن استپ تا حریف شوکه شه! 🔥🎉" },
        )
    }

    // --- 3. Match Results Headlines & Banter ---

    fun matchOutcomeHeadline(
        persona: PersonaProfile,
        language: AppLanguage,
        playerWon: Boolean,
        isTie: Boolean,
        opponentOrWinnerName: String,
    ): String {
        val v = vocative(persona, language)
        return when {
            playerWon -> selectLocalizedText(
                language = language,
                persona = persona,
                standardFa = "تبریک! شما پادشاه این مسابقه شدید",
                slangFa = "بزن قدش! حریفو له کردی و تاج رو گذاشتی سرِ خودت! 👑😂",
                en = "Victory! You Claimed the Crown",
                personalizedFa = { "تبریک $v! شما پادشاه این مسابقه شدید" },
                personalizedSlangFa = {
                    when (it.ageBracket) {
                        AgeBracket.KID -> "هوراا $v! حریفو مات و مبهوت کردی قهرمان! 👑🎉"
                        AgeBracket.TEEN -> "گنگت بالاست $v! رسماً حریفو دیلیت کردی! 👑🔥"
                        AgeBracket.SENIOR -> "درود به غیرتت $v! به همه نشون دادی پیشکسوت یعنی چی! 👑👏"
                        else -> "ماشالا $v! حریف تو قوطی رفت، تاج مال خودته! 👑😂"
                    }
                },
                personalizedEn = { "Victory $v! You Claimed the Crown!" },
            )
            isTie -> selectLocalizedText(
                language = language,
                persona = persona,
                standardFa = "مسابقه با نتیجه مساوی به پایان رسید!",
                slangFa = "مساوی شدین! انگار جفتتون از رو دست هم تقلب کردین! 🤝😂",
                en = "Match Ended in a Draw!",
                personalizedFa = { "$v، مسابقه با نتیجه مساوی به پایان رسید!" },
                personalizedSlangFa = { "$v، سرِ به سر شدین! انگار با حریف تبانی کرده بودین! 🤝😅" },
            )
            else -> selectLocalizedText(
                language = language,
                persona = persona,
                standardFa = "$opponentOrWinnerName این دست را برد!",
                slangFa = "ای وای! $opponentOrWinnerName این دستو قاپید؛ تقصیر کیبورد بود معلومه! 😂",
                en = "$opponentOrWinnerName Won This Match!",
                personalizedFa = { "$v، این دست را $opponentOrWinnerName برد!" },
                personalizedSlangFa = {
                    when (it.ageBracket) {
                        AgeBracket.KID -> "ای بابا $v! این دستو $opponentOrWinnerName شانسی برد، دست بعد تلافی کن! 😄"
                        AgeBracket.TEEN -> "اوه $v! این بار $opponentOrWinnerName چیت زده بود حتماً، ریمچ بزن! 😂"
                        else -> "$v، حریف ($opponentOrWinnerName) این دستو برد؛ بهونه نیار، دست بعد حالشو بگیر! 😅"
                    }
                },
            )
        }
    }

    fun matchLossSubtext(persona: PersonaProfile, language: AppLanguage): String {
        val v = vocative(persona, language)
        return selectLocalizedText(
            language = language,
            persona = persona,
            standardFa = "دفعه بعد با سرعت بیشتر جبران کنید!",
            slangFa = "غصه نخور رفیق، دست بعدی یه جوری ببرش که دیگه اسم‌فامیل بازی نکنه! 💪😂",
            en = "Stay sharp — bounce back stronger next round!",
            personalizedFa = { "$v، دفعه بعد با سرعت بیشتر جبران کنید!" },
            personalizedSlangFa = { "$v، یه قلپ قهوه بزن دست بعد طوفان کن! ☕💪😂" },
        )
    }

    // --- 4. Home Screen Start Button & Headers ---

    fun homeArenaHeader(persona: PersonaProfile, language: AppLanguage): String {
        val v = vocative(persona, language)
        return selectLocalizedText(
            language = language,
            persona = persona,
            standardFa = "انتخاب میدان رقابت",
            slangFa = "حریفتو انتخاب کن! 🥊",
            en = "Choose Arena Mode",
            personalizedFa = { "$v، میدان رقابت را انتخاب کنید" },
            personalizedSlangFa = { "$v، با کی می‌خوای کل‌کل کنی؟ 🥊😄" },
        )
    }

    fun homeStartDuelCta(persona: PersonaProfile, language: AppLanguage): String {
        val v = vocative(persona, language)
        return selectLocalizedText(
            language = language,
            persona = persona,
            standardFa = "شروع مسابقه اسم فامیل!",
            slangFa = "بزن بریم تو گود کل‌کل! 🚀😂",
            en = "Start Royal Duel vs AI!",
            personalizedFa = { "$v، شروع مسابقه اسم فامیل!" },
            personalizedSlangFa = {
                when (it.ageBracket) {
                    AgeBracket.KID -> "بپر تو بازی $v! بزن بترکونیم! 🚀🌟"
                    AgeBracket.TEEN -> "یا علی $v! بریم حریفو رنده کنیم! 🔥🎮"
                    AgeBracket.SENIOR -> "بفرمایید $v! میدون حاضره، بزن بریم! 🚀👏"
                    else -> "بزن بریم $v! نوبت درخششه! 🚀😂"
                }
            },
        )
    }

    private fun formatCount(value: Int, language: AppLanguage): String {
        return if (language == AppLanguage.ENGLISH) {
            value.toString()
        } else {
            PersianTextHelper.toPersianDigits(value)
        }
    }
}
