package com.example.data

import com.example.model.Category
import com.example.model.PERSIAN_ALPHABET
import com.example.model.PersianTextHelper

/**
 * Helper utilities for the 5 new gameplay variants:
 * - ENGLISH: Persian alphabet -> English letter mapping + English word validation
 * - FINGLISH: Phonetic start check + Finglish -> Persian conversion (WordBank phonetic match + rule-based fallback)
 * - REVERSE: Input reversal utilities
 */
object VariantTextHelper {

    private val persianToEnglishMap: Map<String, String> = mapOf(
        "ا" to "A",
        "آ" to "A",
        "ب" to "B",
        "پ" to "P",
        "ت" to "T",
        "ث" to "S",
        "ج" to "J",
        "چ" to "C",
        "ح" to "H",
        "خ" to "K",
        "د" to "D",
        "ذ" to "Z",
        "ر" to "R",
        "ز" to "Z",
        "ژ" to "J",
        "س" to "S",
        "ش" to "S",
        "ص" to "S",
        "ض" to "Z",
        "ط" to "T",
        "ظ" to "Z",
        "ع" to "A",
        "غ" to "G",
        "ف" to "F",
        "ق" to "Q",
        "ک" to "K",
        "گ" to "G",
        "ل" to "L",
        "م" to "M",
        "ن" to "N",
        "و" to "V",
        "ه" to "H",
        "ی" to "Y",
    )

    private val persianLetterToFinglishInitials: Map<String, List<String>> = mapOf(
        "ا" to listOf("a", "e", "o", "i", "u"),
        "ب" to listOf("b"),
        "پ" to listOf("p"),
        "ت" to listOf("t"),
        "ث" to listOf("s", "th"),
        "ج" to listOf("j"),
        "چ" to listOf("ch"),
        "ح" to listOf("h"),
        "خ" to listOf("kh", "x"),
        "د" to listOf("d"),
        "ذ" to listOf("z"),
        "ر" to listOf("r"),
        "ز" to listOf("z"),
        "ژ" to listOf("zh", "j"),
        "س" to listOf("s", "c"),
        "ش" to listOf("sh"),
        "ص" to listOf("s"),
        "ض" to listOf("z", "d"),
        "ط" to listOf("t"),
        "ظ" to listOf("z"),
        "ع" to listOf("a", "e", "o", "i", "u"),
        "غ" to listOf("gh", "q", "g"),
        "ف" to listOf("f", "ph"),
        "ق" to listOf("gh", "q", "g"),
        "ک" to listOf("k", "c"),
        "گ" to listOf("g"),
        "ل" to listOf("l"),
        "م" to listOf("m"),
        "ن" to listOf("n"),
        "و" to listOf("v", "w", "o", "u"),
        "ه" to listOf("h", "a", "e"),
        "ی" to listOf("y", "i", "e"),
    )

    private val repeatedCharRegex = Regex("^(.)\\1+$")
    private val latinLettersOnlyRegex = Regex("^[A-Za-z][A-Za-z0-9\\s'&.-]*$")
    private val nonLatinAlnumRegex = Regex("[^a-z]")

    fun persianToEnglishLetter(persianLetter: String): String {
        val trimmed = persianLetter.trim()
        persianToEnglishMap[trimmed]?.let { return it }
        val norm = PersianTextHelper.normalize(trimmed)
        val matched = PERSIAN_ALPHABET.firstOrNull { PersianTextHelper.normalize(it) == norm }
        return if (matched != null) persianToEnglishMap[matched] ?: "A" else "A"
    }

    fun normalizeEnglish(input: String): String {
        return input.trim()
            .lowercase()
            .replace(nonLatinAlnumRegex, "")
    }

    fun startsWithEnglishLetter(input: String, englishLetter: String): Boolean {
        val cleaned = normalizeEnglish(input)
        val target = englishLetter.trim().lowercase().take(1)
        if (cleaned.isEmpty() || target.isEmpty()) return false
        return cleaned.startsWith(target)
    }

    fun isPlausibleEnglishWord(input: String, englishLetter: String): Boolean {
        val trimmed = input.trim()
        if (!latinLettersOnlyRegex.matches(trimmed)) return false
        val cleaned = normalizeEnglish(trimmed)
        if (cleaned.length < 2) return false
        if (!startsWithEnglishLetter(trimmed, englishLetter)) return false
        if (repeatedCharRegex.matches(cleaned)) return false
        return true
    }

    fun isFinglishInput(input: String): Boolean {
        val trimmed = input.trim()
        if (!latinLettersOnlyRegex.matches(trimmed)) return false
        return normalizeEnglish(trimmed).length >= 2
    }

    fun finglishStartsWithPersianLetter(input: String, persianLetter: String): Boolean {
        if (!isFinglishInput(input)) return false
        val cleaned = normalizeEnglish(input)
        if (cleaned.isEmpty()) return false
        val normTarget = PersianTextHelper.normalize(persianLetter)
        val canonical = PERSIAN_ALPHABET.firstOrNull { PersianTextHelper.normalize(it) == normTarget } ?: normTarget

        // Prevent digraph collisions like "shiraz" matching "س" instead of "ش"
        when (canonical) {
            "س", "ص", "ث" -> if (cleaned.startsWith("sh")) return false
            "ک" -> if (cleaned.startsWith("kh") || cleaned.startsWith("ch")) return false
            "گ" -> if (cleaned.startsWith("gh")) return false
            "ز", "ذ", "ض", "ظ" -> if (cleaned.startsWith("zh")) return false
        }

        val prefixes = persianLetterToFinglishInitials[canonical].orEmpty()
        return prefixes.any { cleaned.startsWith(it) }
    }

    fun isPlausibleFinglishWord(input: String, persianLetter: String): Boolean {
        if (!finglishStartsWithPersianLetter(input, persianLetter)) return false
        val cleaned = normalizeEnglish(input)
        if (cleaned.length < 2) return false
        if (repeatedCharRegex.matches(cleaned)) return false
        return true
    }

    /**
     * Converts a Finglish answer into Persian script at round end.
     * Step 1: Checks phonetic similarity against authentic WordBank entries for [targetLetter] (+ [category]).
     * Step 2: Falls back to rule-based Finglish -> Persian transliteration preserving [targetLetter] at start.
     */
    fun finglishToPersian(
        input: String,
        targetLetter: String,
        category: Category? = null,
    ): String {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return ""
        val cleanedLatin = normalizeEnglish(trimmed)
        if (cleanedLatin.isEmpty()) return trimmed

        // 1. Phonetic lookup against WordBank entries for this letter & category
        val candidates = buildList {
            if (category != null) {
                addAll(WordBank.getEntries(targetLetter, category))
            }
            Category.entries.forEach { cat ->
                if (cat != category) {
                    addAll(WordBank.getEntries(targetLetter, cat))
                }
            }
        }
        if (candidates.isNotEmpty()) {
            val inputSkel = finglishSkeleton(cleanedLatin)
            val inputCons = stripSkeletonVowels(inputSkel)
            var bestMatch: String? = null
            var bestScore = Int.MAX_VALUE

            for (word in candidates) {
                val wordSkel = persianSkeleton(word)
                val wordCons = stripSkeletonVowels(wordSkel)
                if (wordSkel == inputSkel) {
                    return word
                }
                if (wordCons.isNotEmpty() && wordCons == inputCons) {
                    val dist = levenshtein(inputSkel, wordSkel)
                    if (dist < bestScore) {
                        bestScore = dist
                        bestMatch = word
                    }
                } else {
                    val maxLen = maxOf(inputCons.length, wordCons.length)
                    if (maxLen >= 3) {
                        val distCons = levenshtein(inputCons, wordCons)
                        if (distCons <= 1) {
                            val totalDist = distCons * 3 + levenshtein(inputSkel, wordSkel)
                            if (totalDist < bestScore && totalDist <= 4) {
                                bestScore = totalDist
                                bestMatch = word
                            }
                        }
                    }
                }
            }
            if (bestMatch != null && bestScore <= 4) {
                return bestMatch
            }
        }

        // 2. Rule-based transliteration fallback
        return transliterateFinglishRuleBased(trimmed, targetLetter)
    }

    /**
     * Free-form Finglish -> Persian converter used in Guide converter & general words
     * without requiring the user to pre-select a target Persian letter.
     */
    fun finglishToPersianAnyLetter(input: String): String {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return ""
        val cleanedLatin = normalizeEnglish(trimmed)
        if (cleanedLatin.isEmpty()) return trimmed

        val matchingLetters = PERSIAN_ALPHABET.filter { letter ->
            finglishStartsWithPersianLetter(trimmed, letter)
        }
        val inputSkel = finglishSkeleton(cleanedLatin)
        val inputCons = stripSkeletonVowels(inputSkel)

        var bestMatch: String? = null
        var bestScore = Int.MAX_VALUE
        for (letter in matchingLetters) {
            for (cat in Category.entries) {
                for (word in WordBank.getEntries(letter, cat)) {
                    val wordSkel = persianSkeleton(word)
                    if (wordSkel == inputSkel) return word
                    val wordCons = stripSkeletonVowels(wordSkel)
                    if (wordCons.isNotEmpty() && wordCons == inputCons) {
                        val dist = levenshtein(inputSkel, wordSkel)
                        if (dist < bestScore) {
                            bestScore = dist
                            bestMatch = word
                        }
                    }
                }
            }
        }
        if (bestMatch != null && bestScore <= 3) {
            return bestMatch
        }
        val preferred = matchingLetters.firstOrNull() ?: ""
        return transliterateFinglishRuleBased(trimmed, preferred)
    }

    private val latinCharRegex = Regex("[A-Za-z]")
    private val persianCharRegex = Regex("[\\u0600-\\u06FF]")
    private val nameSeparatorRegex = Regex("[._\\-/+|,]+")
    private val camelBoundaryRegex = Regex("(?<=[a-z])(?=[A-Z])|(?<=[A-Z])(?=[A-Z][a-z])")

    private val playerTitleAbbreviationsEnToFa: Map<String, String> = mapOf(
        "eng" to "مهندس",
        "engr" to "مهندس",
        "dr" to "دکتر",
        "doc" to "دکتر",
        "dev" to "توسعه‌دهنده",
        "swe" to "توسعه‌دهنده نرم‌افزار",
        "prog" to "برنامه‌نویس",
        "coder" to "برنامه‌نویس",
        "prof" to "پروفسور",
        "arch" to "معمار",
        "mr" to "آقای",
        "sir" to "جناب",
        "ms" to "خانم",
        "mrs" to "خانم",
        "miss" to "خانم",
        "ceo" to "مدیرعامل",
        "cto" to "مدیر فنی",
        "mgr" to "مدیر",
        "mngr" to "مدیر",
        "pm" to "مدیر پروژه",
        "ui" to "طراح رابط کاربری",
        "ux" to "طراح تجربه کاربری",
        "uiux" to "طراح رابط کاربری",
        "ai" to "متخصص هوش مصنوعی",
        "it" to "متخصص فناوری اطلاعات",
        "qa" to "تستر",
        "stu" to "دانشجو",
        "std" to "دانشجو",
        "adv" to "وکیل",
        "atty" to "وکیل",
        "capt" to "کاپیتان",
        "cpt" to "کاپیتان",
        "vip" to "کاربر ویژه",
        "admin" to "ادمین",
        "pro" to "حرفه‌ای",
    )

    private val commonPlayerNamesEnToFa: Map<String, String> = mapOf(
        "ali" to "علی",
        "amrollahi" to "امراللهی",
        "amrollah" to "امرالله",
        "mohammad" to "محمد",
        "muhammad" to "محمد",
        "mahdi" to "مهدی",
        "mehdi" to "مهدی",
        "hossein" to "حسین",
        "hosein" to "حسین",
        "hussein" to "حسین",
        "hassan" to "حسن",
        "hasan" to "حسن",
        "reza" to "رضا",
        "amir" to "امیر",
        "alireza" to "علیرضا",
        "mohammadreza" to "محمدرضا",
        "amirali" to "امیرعلی",
        "amirhossein" to "امیرحسین",
        "amirmohammad" to "امیرمحمد",
        "mohammadali" to "محمدعلی",
        "mohammadmahdi" to "محمدمهدی",
        "hosseini" to "حسینی",
        "mohammadi" to "محمدی",
        "rezaei" to "رضایی",
        "ahmadi" to "احمدی",
        "karimi" to "کریمی",
        "moradi" to "مرادی",
        "rahimi" to "رحیمی",
        "mousavi" to "موسوی",
        "jafari" to "جعفری",
        "ghasemi" to "قاسمی",
        "sadeghi" to "صادقی",
        "hashemi" to "هاشمی",
        "soleimani" to "سلیمانی",
        "taheri" to "طاهری",
        "amiri" to "امیری",
        "shakeri" to "شاکری",
        "naseri" to "ناصری",
        "heidari" to "حیدری",
        "ebrahimi" to "ابراهیمی",
        "azizi" to "عزیزی",
        "nikzad" to "نیکزاد",
        "farahani" to "فراهانی",
        "tehrani" to "تهرانی",
        "shirazi" to "شیرازی",
        "esfahani" to "اصفهانی",
        "tabrizi" to "تبریزی",
        "mashhadi" to "مشهدی",
        "sara" to "سارا",
        "fatemeh" to "فاطمه",
        "fateme" to "فاطمه",
        "zahra" to "زهرا",
        "maryam" to "مریم",
        "narges" to "نرگس",
        "mina" to "مینا",
        "parisa" to "پریسا",
        "mahsa" to "مهسا",
        "shirin" to "شیرین",
        "neda" to "ندا",
        "elham" to "الهام",
        "setareh" to "ستاره",
        "hasti" to "هستی",
        "niloufar" to "نیلوفر",
        "negar" to "نگار",
        "bahar" to "بهار",
        "baran" to "باران",
        "yasamin" to "یاسمن",
        "kimia" to "کیمیا",
        "mobina" to "مبینا",
        "reyhaneh" to "ریحانه",
        "zeinab" to "زینب",
        "leila" to "لیلا",
        "samira" to "سمیرا",
        "roya" to "رویا",
        "tina" to "تینا",
        "donya" to "دنیا",
        "ava" to "آوا",
        "arash" to "آرش",
        "kian" to "کیان",
        "dariush" to "داریوش",
        "pouya" to "پویا",
        "puya" to "پویا",
        "sina" to "سینا",
        "omid" to "امید",
        "milad" to "میلاد",
        "farhad" to "فرهاد",
        "navid" to "نوید",
        "bahram" to "بهرام",
        "sohrab" to "سهراب",
        "rostam" to "رستم",
        "taha" to "طاها",
        "yasin" to "یاسین",
        "parsa" to "پارسا",
        "mobin" to "مبین",
        "erfan" to "عرفان",
        "radin" to "رادین",
        "soheil" to "سهیل",
        "hamed" to "حامد",
        "saeed" to "سعید",
        "saeid" to "سعید",
        "majid" to "مجید",
        "hamid" to "حمید",
        "karim" to "کریم",
        "javad" to "جواد",
        "ehsan" to "احسان",
        "arman" to "آرمان",
        "ashkan" to "اشکان",
        "shayan" to "شایان",
        "soroush" to "سروش",
        "kaveh" to "کاوه",
        "babak" to "بابک",
        "mani" to "مانی",
        "kamyar" to "کامیار",
        "payam" to "پیام",
        "peyman" to "پیمان",
        "behnam" to "بهنام",
        "behzad" to "بهزاد",
        "shahab" to "شهاب",
        "shahin" to "شاهین",
        "ahmad" to "احمد",
        "vahid" to "وحید",
        "farid" to "فرید",
        "nima" to "نیما",
        "ramin" to "رامین",
        "saman" to "سامان",
        "siavash" to "سیاوش",
        "pouria" to "پوریا",
        "keyvan" to "کیوان",
        "meisam" to "میثم",
        "mostafa" to "مصطفی",
        "morteza" to "مرتضی",
        "mojtaba" to "مجتبی",
        "akbar" to "اکبر",
        "asghar" to "اصغر",
        "sadegh" to "صادق",
        "kazem" to "کاظم",
        "ghasem" to "قاسم",
        "abbas" to "عباس",
        "ebrahim" to "ابراهیم",
        "yousef" to "یوسف",
        "younes" to "یونس",
        "danial" to "دانیال",
        "daniel" to "دانیال",
        "kourosh" to "کوروش",
        "khashayar" to "خشایار",
        "seyed" to "سید",
        "player" to "بازیکن",
        "guest" to "مهمان",
        "user" to "کاربر",
        "john" to "جان",
        "david" to "دیوید",
        "alex" to "الکس",
        "mike" to "مایک",
        "michael" to "مایکل",
        "jack" to "جک",
        "sam" to "سام",
        "emma" to "اما",
        "sophia" to "سوفیا",
        "olivia" to "اولیویا",
    )

    fun containsLatinLetters(input: String): Boolean = latinCharRegex.containsMatchIn(input)

    fun containsPersianLetters(input: String): Boolean = persianCharRegex.containsMatchIn(input)

    /**
     * Returns true when a player name contains Latin letters or known short abbreviations
     * that benefit from Finglish-to-Persian conversion and title expansion via AI.
     */
    fun needsAiNameLocalization(rawName: String): Boolean {
        val trimmed = rawName.trim()
        if (trimmed.isEmpty() || trimmed == "بازیکن" || trimmed == "Player") return false
        return containsLatinLetters(trimmed)
    }

    internal fun splitPlayerNameTokens(rawName: String): List<String> {
        val withSpaces = rawName.trim().replace(nameSeparatorRegex, " ")
        if (withSpaces.isBlank()) return emptyList()
        val initialTokens = withSpaces.split(Regex("\\s+")).filter { it.isNotBlank() }
        val result = mutableListOf<String>()
        for (rawTok in initialTokens) {
            if (!containsLatinLetters(rawTok)) {
                result.add(rawTok)
                continue
            }
            val camelParts = rawTok
                .replace(camelBoundaryRegex, " ")
                .replace(Regex("(?<=[A-Za-z])(?=[0-9])|(?<=[0-9])(?=[A-Za-z])"), " ")
                .split(Regex("\\s+"))
                .filter { it.isNotBlank() && !it.all(Char::isDigit) }

            for (part in camelParts) {
                val lower = part.lowercase()
                if (playerTitleAbbreviationsEnToFa.containsKey(lower) || commonPlayerNamesEnToFa.containsKey(lower)) {
                    result.add(part)
                    continue
                }
                // Check glued title prefixes on lowercase tokens like "engali" or "devreza"
                val gluedTitleMatch = playerTitleAbbreviationsEnToFa.keys
                    .sortedByDescending { it.length }
                    .firstOrNull { prefix ->
                        lower.length >= prefix.length + 3 &&
                            lower.startsWith(prefix) &&
                            commonPlayerNamesEnToFa.containsKey(lower.substring(prefix.length))
                    }
                if (gluedTitleMatch != null) {
                    result.add(lower.substring(0, gluedTitleMatch.length))
                    result.add(lower.substring(gluedTitleMatch.length))
                    continue
                }
                // Check concatenated two known names like "aliamrollahi"
                val splitPair = if (lower.length >= 6) {
                    (3..(lower.length - 3)).firstNotNullOfOrNull { idx ->
                        val left = lower.substring(0, idx)
                        val right = lower.substring(idx)
                        if (commonPlayerNamesEnToFa.containsKey(left) && commonPlayerNamesEnToFa.containsKey(right)) {
                            left to right
                        } else {
                            null
                        }
                    }
                } else {
                    null
                }
                if (splitPair != null) {
                    result.add(splitPair.first)
                    result.add(splitPair.second)
                } else {
                    result.add(part)
                }
            }
        }
        return result
    }

    /**
     * Deterministic Finglish-to-Persian + abbreviation expander used both offline and as a
     * structured phonetic baseline passed to AI when localizing English/Google player names.
     */
    fun localizePlayerNameLocally(rawName: String): String {
        val trimmed = rawName.trim()
        if (trimmed.isEmpty() || trimmed == "بازیکن" || trimmed == "Player") return "بازیکن"
        if (!containsLatinLetters(trimmed)) return trimmed.replace(Regex("\\s+"), " ")

        val tokens = splitPlayerNameTokens(trimmed)
        if (tokens.isEmpty()) return trimmed

        val converted = tokens.mapNotNull { token ->
            val lower = token.lowercase().replace(nonLatinAlnumRegex, "")
            when {
                !containsLatinLetters(token) -> token
                lower.isEmpty() -> null
                else -> {
                    playerTitleAbbreviationsEnToFa[lower]
                        ?: commonPlayerNamesEnToFa[lower]
                        ?: translateLocalBilingual(lower, toEnglish = false)?.substringBefore('/')?.trim()
                        ?: finglishToPersianAnyLetter(lower)
                }
            }
        }.filter { it.isNotBlank() }

        return converted.joinToString(" ").ifBlank { trimmed }
    }

    /**
     * Builds the final spoken welcome greeting using the localized player name.
     */
    fun buildWelcomeGreetingMessage(
        localizedName: String,
        language: com.example.model.AppLanguage,
    ): String {
        val cleanName = localizedName.trim()
        if (cleanName.isBlank() || cleanName == "بازیکن" || cleanName == "Player") {
            return when (language) {
                com.example.model.AppLanguage.PERSIAN -> "سلام بازیکن عزیز، خوش آمدید."
                com.example.model.AppLanguage.PERSIAN_SLANG -> "سلام رفیق، خیلی خوش اومدی!"
                com.example.model.AppLanguage.ENGLISH -> "Welcome, Player!"
            }
        }
        return when (language) {
            com.example.model.AppLanguage.PERSIAN -> "سلام $cleanName، خوش آمدید."
            com.example.model.AppLanguage.PERSIAN_SLANG -> "سلام $cleanName، خیلی خوش اومدی!"
            com.example.model.AppLanguage.ENGLISH -> {
                if (containsPersianLetters(cleanName)) {
                    "سلام $cleanName، خوش آمدید."
                } else {
                    "Hello $cleanName, welcome!"
                }
            }
        }
    }

    fun reverseText(input: String): String = input.trim().reversed()

    private val curatedFaToEnDictionary: Map<String, String> = mapOf(
        "سلام" to "Hello",
        "خداحافظ" to "Goodbye",
        "ممنون" to "Thank you",
        "متشکرم" to "Thank you",
        "لطفاً" to "Please",
        "بله" to "Yes",
        "خیر" to "No",
        "دوست" to "Friend",
        "عشق" to "Love",
        "خانواده" to "Family",
        "فامیل" to "Last Name / Family",
        "اسم" to "Name",
        "پسر" to "Boy",
        "دختر" to "Girl",
        "مرد" to "Man",
        "زن" to "Woman",
        "کودک" to "Child",
        "آب" to "Water",
        "نان" to "Bread",
        "غذا" to "Food",
        "میوه" to "Fruit",
        "سیب" to "Apple",
        "موز" to "Banana",
        "انار" to "Pomegranate",
        "پرتقال" to "Orange",
        "هندوانه" to "Watermelon",
        "انگور" to "Grape",
        "گیلاس" to "Cherry",
        "آلبالو" to "Sour Cherry",
        "توت فرنگی" to "Strawberry",
        "حیوان" to "Animal",
        "شیر" to "Lion",
        "ببر" to "Tiger",
        "خرس" to "Bear",
        "گرگ" to "Wolf",
        "سگ" to "Dog",
        "گربه" to "Cat",
        "اسب" to "Horse",
        "عقاب" to "Eagle",
        "کبوتر" to "Pigeon / Dove",
        "ماهی" to "Fish",
        "پروانه" to "Butterfly",
        "زنبور" to "Bee",
        "شهر" to "City",
        "کشور" to "Country",
        "ایران" to "Iran",
        "تهران" to "Tehran",
        "شیراز" to "Shiraz",
        "اصفهان" to "Isfahan",
        "تبریز" to "Tabriz",
        "مشهد" to "Mashhad",
        "رنگ" to "Color",
        "آبی" to "Blue",
        "قرمز" to "Red",
        "سبز" to "Green",
        "زرد" to "Yellow",
        "سفید" to "White",
        "مشکی" to "Black",
        "سیاه" to "Black",
        "بنفش" to "Purple",
        "نارنجی" to "Orange",
        "صورتی" to "Pink",
        "طلایی" to "Gold",
        "نقره ای" to "Silver",
        "ماشین" to "Car",
        "خودرو" to "Car",
        "گل" to "Flower",
        "رز" to "Rose",
        "لاله" to "Tulip",
        "نرگس" to "Narcissus",
        "یاس" to "Jasmine",
        "نیلوفر" to "Lotus",
        "شغل" to "Job / Profession",
        "پزشک" to "Doctor",
        "دکتر" to "Doctor",
        "معلم" to "Teacher",
        "مهندس" to "Engineer",
        "برنامه نویس" to "Programmer / Developer",
        "خلبان" to "Pilot",
        "آشپز" to "Chef / Cook",
        "ورزش" to "Sport",
        "فوتبال" to "Football / Soccer",
        "والیبال" to "Volleyball",
        "بسکتبال" to "Basketball",
        "شنا" to "Swimming",
        "کشتی" to "Wrestling",
        "شطرنج" to "Chess",
        "فیلم" to "Movie / Film",
        "کتاب" to "Book",
        "دفتر" to "Notebook",
        "مداد" to "Pencil",
        "خودکار" to "Pen",
        "میز" to "Table / Desk",
        "صندلی" to "Chair",
        "خانه" to "House / Home",
        "مدرسه" to "School",
        "دانشگاه" to "University",
        "درخت" to "Tree",
        "جنگل" to "Forest",
        "دریا" to "Sea",
        "اقیانوس" to "Ocean",
        "کوه" to "Mountain",
        "آسمان" to "Sky",
        "خورشید" to "Sun",
        "ماه" to "Moon",
        "ستاره" to "Star",
        "باران" to "Rain",
        "برف" to "Snow",
        "باد" to "Wind",
        "آتش" to "Fire",
        "زمین" to "Earth / Ground",
        "زمان" to "Time",
        "روز" to "Day",
        "شب" to "Night",
        "صبح" to "Morning",
        "قهوه" to "Coffee",
        "چای" to "Tea",
        "شیرینی" to "Pastry / Sweet",
        "شکلات" to "Chocolate",
        "کباب" to "Kebab",
        "پیتزا" to "Pizza",
        "بازی" to "Game",
        "برنده" to "Winner",
        "بازنده" to "Loser",
        "امتیاز" to "Score / Points",
        "سکه" to "Coin",
        "انرژی" to "Energy",
        "هوش مصنوعی" to "Artificial Intelligence",
        "دست" to "Hand",
        "چشم" to "Eye",
        "قلب" to "Heart",
        "سر" to "Head",
        "گوش" to "Ear",
        "بینی" to "Nose",
        "دهان" to "Mouth",
        "پا" to "Foot / Leg",
        "لباس" to "Clothing",
        "پیراهن" to "Shirt",
        "شلوار" to "Pants / Trousers",
        "کفش" to "Shoe",
        "کلاه" to "Hat",
        "کت" to "Coat / Jacket",
        "مشاهیر" to "Celebrity / Famous",
        "انیمیشن" to "Animation",
        "آزادی" to "Freedom",
        "امید" to "Hope",
        "شادی" to "Happiness",
        "موفقیت" to "Success",
        "تلاش" to "Effort",
        "سرعت" to "Speed",
        "قدرت" to "Power / Strength",
    )

    private val curatedEnToFaDictionary: Map<String, String> by lazy {
        buildMap {
            curatedFaToEnDictionary.forEach { (fa, en) ->
                en.split('/').map { it.trim().lowercase() }.filter { it.isNotBlank() }.forEach { key ->
                    if (!containsKey(key)) put(key, fa)
                }
            }
            put("persian", "فارسی")
            put("farsi", "فارسی")
            put("hello", "سلام")
            put("hi", "سلام")
            put("bye", "خداحافظ")
            put("thanks", "ممنون")
            put("happy", "شاد")
            put("sad", "غمگین")
            put("good", "خوب")
            put("bad", "بد")
            put("fast", "سریع")
            put("slow", "آهسته")
            put("smart", "باهوش")
            put("strong", "قوی")
            put("music", "موسیقی")
            put("art", "هنر")
            put("science", "علم")
            put("computer", "رایانه / کامپیوتر")
            put("phone", "تلفن / گوشی")
            put("internet", "اینترنت")
            put("word", "کلمه / واژه")
            put("letter", "حرف")
            put("victory", "پیروزی")
            put("champion", "قهرمان")
            put("player", "بازیکن")
            put("teacher", "معلم")
            put("student", "دانش‌آموز / دانشجو")
            put("king", "پادشاه")
            put("queen", "ملکه")
            put("prince", "شاهزاده")
            put("world", "جهان / دنیا")
            put("light", "نور")
            put("dark", "تاریک")
            put("dream", "رویا")
            put("smile", "لبخند")
            put("tiger", "ببر")
            put("eagle", "عقاب")
            put("rose", "رز")
            put("blue", "آبی")
            put("red", "قرمز")
            put("green", "سبز")
            put("yellow", "زرد")
        }
    }

    /**
     * Searches the built-in local bilingual vocabulary first for Persian <-> English translation.
     * Returns null when the term is not found locally so callers can invite AI fallback.
     */
    fun translateLocalBilingual(query: String, toEnglish: Boolean): String? {
        val clean = query.trim()
        if (clean.isEmpty()) return null
        if (toEnglish) {
            val normFa = PersianTextHelper.normalize(clean)
            curatedFaToEnDictionary.entries.firstOrNull { (k, _) ->
                PersianTextHelper.normalize(k) == normFa
            }?.let { return it.value }

            // Check multi-word exact trimmed key
            curatedFaToEnDictionary[clean]?.let { return it }

            // Check Category names
            Category.entries.firstOrNull { PersianTextHelper.normalize(it.titleFa) == normFa }?.let { cat ->
                return when (cat) {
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
            return null
        } else {
            val keyEn = clean.lowercase().replace(Regex("\\s+"), " ")
            curatedEnToFaDictionary[keyEn]?.let { return it }
            return null
        }
    }

    fun persianToFinglish(persian: String): String {
        val trimmed = persian.trim()
        if (trimmed.isEmpty()) return ""
        val sb = StringBuilder()
        for (i in trimmed.indices) {
            val ch = trimmed[i]
            val atStart = i == 0 || trimmed[i - 1] == ' ' || trimmed[i - 1] == '\u200C'
            sb.append(
                when (ch) {
                    'آ' -> "a"
                    'ا', 'أ', 'إ' -> if (atStart) "a" else "a"
                    'ب' -> "b"
                    'پ' -> "p"
                    'ت', 'ط' -> "t"
                    'ث', 'س', 'ص' -> "s"
                    'ج' -> "j"
                    'چ' -> "ch"
                    'ح', 'ه', 'ة', 'ۀ' -> if (i == trimmed.lastIndex || trimmed.getOrNull(i + 1) == ' ') "eh" else "h"
                    'خ' -> "kh"
                    'د' -> "d"
                    'ذ', 'ز', 'ض', 'ظ' -> "z"
                    'ر' -> "r"
                    'ژ' -> "zh"
                    'ش' -> "sh"
                    'ع' -> if (atStart) "a" else ""
                    'غ', 'ق' -> "gh"
                    'ف' -> "f"
                    'ک', 'ك' -> "k"
                    'گ' -> "g"
                    'ل' -> "l"
                    'م' -> "m"
                    'ن' -> "n"
                    'و' -> if (atStart) "v" else "o"
                    'ی', 'ي', 'ى', 'ئ' -> if (atStart) "y" else "i"
                    '\u200C', ' ' -> " "
                    else -> if (ch in 'a'..'z' || ch in 'A'..'Z') ch.lowercase() else ""
                }
            )
        }
        return sb.toString().replace(Regex("\\s+"), " ").trim()
    }

    private fun transliterateFinglishRuleBased(raw: String, targetLetter: String): String {
        val words = raw.trim().lowercase().split(Regex("[\\s-]+")).filter { it.isNotBlank() }
        if (words.isEmpty()) return ""
        val normTarget = PersianTextHelper.normalize(targetLetter)
        val canonicalTarget = PERSIAN_ALPHABET.firstOrNull { PersianTextHelper.normalize(it) == normTarget } ?: targetLetter

        return words.mapIndexed { wordIndex, word ->
            transliterateSingleFinglishWord(
                word = word,
                preferredInitial = if (wordIndex == 0) canonicalTarget else null,
            )
        }.joinToString(" ")
    }

    private fun transliterateSingleFinglishWord(word: String, preferredInitial: String?): String {
        val clean = word.replace(nonLatinAlnumRegex, "")
        if (clean.isEmpty()) return ""
        val out = StringBuilder()
        var i = 0

        // Respect target Persian letter on word 0 start when phonetically compatible
        if (preferredInitial != null) {
            val handledPrefixLen = when {
                preferredInitial == "ع" && clean.first() in "aeoiu" -> {
                    out.append("ع")
                    1
                }
                preferredInitial == "ح" && clean.startsWith("h") -> {
                    out.append("ح")
                    1
                }
                preferredInitial == "ث" && (clean.startsWith("th") || clean.startsWith("s")) -> {
                    out.append("ث")
                    if (clean.startsWith("th")) 2 else 1
                }
                preferredInitial == "ص" && clean.startsWith("s") -> {
                    out.append("ص")
                    1
                }
                preferredInitial == "ط" && clean.startsWith("t") -> {
                    out.append("ط")
                    1
                }
                preferredInitial in listOf("ذ", "ض", "ظ") && clean.startsWith("z") -> {
                    out.append(preferredInitial)
                    1
                }
                preferredInitial == "ق" && (clean.startsWith("gh") || clean.startsWith("q")) -> {
                    out.append("ق")
                    if (clean.startsWith("gh")) 2 else 1
                }
                preferredInitial == "غ" && (clean.startsWith("gh") || clean.startsWith("q")) -> {
                    out.append("غ")
                    if (clean.startsWith("gh")) 2 else 1
                }
                preferredInitial == "ژ" && (clean.startsWith("zh") || clean.startsWith("j")) -> {
                    out.append("ژ")
                    if (clean.startsWith("zh")) 2 else 1
                }
                preferredInitial == "خ" && (clean.startsWith("kh") || clean.startsWith("x")) -> {
                    out.append("خ")
                    if (clean.startsWith("kh")) 2 else 1
                }
                preferredInitial == "چ" && clean.startsWith("ch") -> {
                    out.append("چ")
                    2
                }
                preferredInitial == "ش" && clean.startsWith("sh") -> {
                    out.append("ش")
                    2
                }
                preferredInitial == "و" && clean.startsWith("v") -> {
                    out.append("و")
                    1
                }
                else -> 0
            }
            i += handledPrefixLen
        }

        while (i < clean.length) {
            val rest = clean.substring(i)
            val atStart = i == 0
            val atEnd = i == clean.lastIndex
            when {
                rest.startsWith("sh") -> { out.append('ش'); i += 2 }
                rest.startsWith("ch") -> { out.append('چ'); i += 2 }
                rest.startsWith("kh") -> { out.append('خ'); i += 2 }
                rest.startsWith("gh") -> { out.append('غ'); i += 2 }
                rest.startsWith("zh") -> { out.append('ژ'); i += 2 }
                rest.startsWith("ph") -> { out.append('ف'); i += 2 }
                rest.startsWith("th") -> { out.append('ث'); i += 2 }
                rest.startsWith("aa") -> { out.append(if (atStart) 'آ' else 'ا'); i += 2 }
                rest.startsWith("ee") || rest.startsWith("ei") || rest.startsWith("ey") -> { out.append('ی'); i += 2 }
                rest.startsWith("oo") || rest.startsWith("ou") -> {
                    if (atStart) out.append("او") else out.append('و')
                    i += 2
                }
                rest.startsWith("eh") && i + 2 == clean.length -> { out.append('ه'); i += 2 }
                else -> {
                    val ch = clean[i]
                    val mapped = when (ch) {
                        'a' -> when {
                            atStart -> "ا"
                            atEnd -> "ا"
                            else -> "ا"
                        }
                        'e' -> when {
                            atStart -> "ا"
                            atEnd -> "ه"
                            else -> ""
                        }
                        'o' -> when {
                            atStart -> "ا"
                            atEnd -> "و"
                            else -> ""
                        }
                        'u' -> if (atStart) "او" else "و"
                        'i' -> if (atStart) "ای" else "ی"
                        'y' -> "ی"
                        'b' -> "ب"
                        'p' -> "پ"
                        't' -> "ت"
                        'j' -> "ج"
                        'd' -> "د"
                        'r' -> "ر"
                        'z' -> "ز"
                        's' -> "س"
                        'f' -> "ف"
                        'q' -> "ق"
                        'k' -> "ک"
                        'c' -> if (clean.getOrNull(i + 1) in listOf('e', 'i', 'y')) "س" else "ک"
                        'g' -> "گ"
                        'l' -> "ل"
                        'm' -> "م"
                        'n' -> "ن"
                        'v', 'w' -> "و"
                        'h' -> "ه"
                        'x' -> "خ"
                        else -> ""
                    }
                    // Collapse accidental double identical Persian consonants from English doubled letters (e.g. "mm" -> "م")
                    if (mapped.length == 1 && out.isNotEmpty() && out.last() == mapped[0] && ch !in "aeoiu") {
                        // Skip duplicate consonant
                    } else {
                        out.append(mapped)
                    }
                    i += 1
                }
            }
        }
        return out.toString().ifEmpty { word }
    }

    private fun finglishSkeleton(latin: String): String {
        val s = latin.lowercase().replace(nonLatinAlnumRegex, "")
        val sb = StringBuilder()
        var i = 0
        while (i < s.length) {
            val rest = s.substring(i)
            when {
                rest.startsWith("sh") -> { sb.append('$'); i += 2 }
                rest.startsWith("ch") -> { sb.append('C'); i += 2 }
                rest.startsWith("kh") -> { sb.append('X'); i += 2 }
                rest.startsWith("gh") -> { sb.append('Q'); i += 2 }
                rest.startsWith("zh") -> { sb.append('Z'); i += 2 }
                rest.startsWith("ph") -> { sb.append('f'); i += 2 }
                rest.startsWith("th") -> { sb.append('s'); i += 2 }
                rest.startsWith("aa") -> { sb.append('A'); i += 2 }
                rest.startsWith("oo") || rest.startsWith("ou") -> { sb.append('u'); i += 2 }
                rest.startsWith("ee") || rest.startsWith("ei") || rest.startsWith("ey") -> { sb.append('i'); i += 2 }
                rest.startsWith("eh") && i + 2 == s.length -> { sb.append('h'); i += 2 }
                else -> {
                    val ch = s[i]
                    val tok = when (ch) {
                        'a' -> if (i == 0 || i == s.lastIndex) 'A' else 'a'
                        'e', 'o' -> 'o'
                        'i', 'y' -> 'i'
                        'u' -> 'u'
                        'v', 'w' -> 'v'
                        'q' -> 'Q'
                        'c' -> 'k'
                        'x' -> 'X'
                        else -> ch
                    }
                    if (sb.isEmpty() || sb.last() != tok) sb.append(tok)
                    i += 1
                }
            }
        }
        return sb.toString()
    }

    private fun persianSkeleton(persian: String): String {
        val norm = PersianTextHelper.normalize(persian)
        val sb = StringBuilder()
        for ((idx, ch) in norm.withIndex()) {
            val tok = when (ch) {
                'ا' -> 'A'
                'ب' -> 'b'
                'پ' -> 'p'
                'ت', 'ط' -> 't'
                'ث', 'س', 'ص' -> 's'
                'ج' -> 'j'
                'چ' -> 'C'
                'ح', 'ه' -> 'h'
                'خ' -> 'X'
                'د' -> 'd'
                'ذ', 'ز', 'ض', 'ظ' -> 'z'
                'ر' -> 'r'
                'ژ' -> 'Z'
                'ش' -> '$'
                'ع' -> if (idx == 0) 'A' else 'a'
                'غ', 'ق' -> 'Q'
                'ف' -> 'f'
                'ک' -> 'k'
                'گ' -> 'g'
                'ل' -> 'l'
                'م' -> 'm'
                'ن' -> 'n'
                'و' -> 'u'
                'ی' -> 'i'
                else -> ch
            }
            if (sb.isEmpty() || sb.last() != tok) sb.append(tok)
        }
        return sb.toString()
    }

    private fun stripSkeletonVowels(skel: String): String {
        return skel.filterNot { it in charArrayOf('a', 'o', 'A') }
            .replace('u', 'v')
    }

    private fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        val prev = IntArray(b.length + 1) { it }
        val curr = IntArray(b.length + 1)
        for (i in 1..a.length) {
            curr[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                curr[j] = minOf(
                    curr[j - 1] + 1,
                    prev[j] + 1,
                    prev[j - 1] + cost,
                )
            }
            for (j in 0..b.length) prev[j] = curr[j]
        }
        return prev[b.length]
    }
}
