package com.example.model

enum class GameAvatarGenre(
    val id: String,
    val titleFa: String,
    val titleSlangFa: String,
    val titleEn: String,
    val accentHex: Long,
) {
    ACTION(
        id = "action",
        titleFa = "اکشن",
        titleSlangFa = "اکشن و بزن‌بهادر 💥",
        titleEn = "Action",
        accentHex = 0xFFDC2626,
    ),
    STRATEGY(
        id = "strategy",
        titleFa = "استراتژیک",
        titleSlangFa = "استراتژیک و مغز متفکر ♟️",
        titleEn = "Strategy",
        accentHex = 0xFF0F766E,
    ),
    ADVENTURE(
        id = "adventure",
        titleFa = "ماجراجویی",
        titleSlangFa = "ماجراجویی و گنج‌یابی 🧭",
        titleEn = "Adventure",
        accentHex = 0xFFD97706,
    );
}

enum class GameFranchise(
    val id: String,
    val genre: GameAvatarGenre,
    val titleFa: String,
    val titleEn: String,
    val accentHex: Long,
) {
    // --- ACTION ---
    CALL_OF_DUTY("call_of_duty", GameAvatarGenre.ACTION, "کال اف دیوتی", "Call of Duty", 0xFF1E3A8A),
    GOD_OF_WAR("god_of_war", GameAvatarGenre.ACTION, "خدای جنگ", "God of War", 0xFFB91C1C),
    HALO("halo", GameAvatarGenre.ACTION, "هیلو", "Halo", 0xFF15803D),
    CYBERPUNK("cyberpunk", GameAvatarGenre.ACTION, "سایبرپانک ۲۰۷۷", "Cyberpunk 2077", 0xFFE11D48),
    DARK_SOULS("dark_souls", GameAvatarGenre.ACTION, "دارک سولز و الدن رینگ", "Dark Souls & Elden Ring", 0xFF475569),
    STEALTH_OPS("stealth_ops", GameAvatarGenre.ACTION, "هیتمن و متال گیر", "Hitman & Metal Gear", 0xFF18181B),

    // --- STRATEGY ---
    STRONGHOLD("stronghold", GameAvatarGenre.STRATEGY, "جنگ‌های صلیبی (قلعه)", "Stronghold Crusader", 0xFFB45309),
    WARCRAFT("warcraft", GameAvatarGenre.STRATEGY, "وارکرفت", "Warcraft", 0xFF1D4ED8),
    ARCANE_LOL("arcane_lol", GameAvatarGenre.STRATEGY, "آرکین و لیگ آو لجندز", "League & Arcane", 0xFF7C3AED),
    CLASH("clash", GameAvatarGenre.STRATEGY, "کلش آو کلنز و رویال", "Clash Universe", 0xFF0284C7),
    GENERALS("generals", GameAvatarGenre.STRATEGY, "جنرالز و رد الرت", "Command & Conquer", 0xFF166534),

    // --- ADVENTURE ---
    WITCHER("witcher", GameAvatarGenre.ADVENTURE, "ویچر", "The Witcher", 0xFF334155),
    ASSASSINS_CREED("assassins_creed", GameAvatarGenre.ADVENTURE, "اساسینز کرید", "Assassin's Creed", 0xFF991B1B),
    RED_DEAD("red_dead", GameAvatarGenre.ADVENTURE, "رد دد ردمپشن", "Red Dead Redemption", 0xFF9A3412),
    TOMB_RAIDER("tomb_raider", GameAvatarGenre.ADVENTURE, "توم ریدر", "Tomb Raider", 0xFF0F766E),
    TSUSHIMA("tsushima", GameAvatarGenre.ADVENTURE, "شبح سوشیما", "Ghost of Tsushima", 0xFFBE123C),
    UNCHARTED("uncharted", GameAvatarGenre.ADVENTURE, "آنچارتد", "Uncharted", 0xFFCA8A04);
}

enum class HeroPortraitStyle {
    TACTICAL_MASK,
    CAPTAIN_HAT,
    MOHAWK_SOLDIER,
    SPARTAN_VISOR,
    CROWNED_KING,
    HOODED_ASSASSIN,
    COWBOY_HAT,
    CYBER_VISOR,
    ARMORED_KNIGHT,
    SAMURAI_KABUTO,
    ARCANE_MAGE,
    WARLORD_HORNS,
    TURBAN_COMMANDER,
    EXPLORER_ADVENTURER,
    GENERAL_BERET,
}

data class GameCharacterHero(
    val id: String,
    val linkedAvatar: PlayerAvatar,
    val franchise: GameFranchise,
    val nameFa: String,
    val nameEn: String,
    val roleFa: String,
    val roleEn: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val portraitStyle: HeroPortraitStyle,
    val usesLegacyDrawable: Boolean = false,
) {
    val genre: GameAvatarGenre get() = franchise.genre
    val emblemLetters: String
        get() = nameEn.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "H" }
}

object GameCharacterCatalog {

    val allCharacters: List<GameCharacterHero> = listOf(
        // ==================== ACTION ====================
        // Call of Duty (10 iconic characters)
        GameCharacterHero("cod_price", PlayerAvatar.GAME_AGENT, GameFranchise.CALL_OF_DUTY, "کاپیتان پرایس", "Captain Price", "فرمانده تسک فورس ۱۴۱", "Task Force 141 Leader", 0xFF365314, 0xFFD97706, HeroPortraitStyle.CAPTAIN_HAT),
        GameCharacterHero("cod_ghost", PlayerAvatar.GAME_AGENT, GameFranchise.CALL_OF_DUTY, "گوست (سایمون رایلی)", "Ghost", "تک‌تیرانداز نقاب‌دار", "Skull-Masked Recon", 0xFF1E293B, 0xFF94A3B8, HeroPortraitStyle.TACTICAL_MASK),
        GameCharacterHero("cod_soap", PlayerAvatar.GAME_AGENT, GameFranchise.CALL_OF_DUTY, "سوپ مک‌تاویش", "Soap MacTavish", "متخصص عملیات ویژه", "Demolitions Specialist", 0xFF1E3A8A, 0xFF38BDF8, HeroPortraitStyle.MOHAWK_SOLDIER),
        GameCharacterHero("cod_gaz", PlayerAvatar.GAME_AGENT, GameFranchise.CALL_OF_DUTY, "گاز (کایل گریک)", "Gaz", "ستوان تاکتیکی", "Tactical Sergeant", 0xFF0F766E, 0xFF5EEAD4, HeroPortraitStyle.TACTICAL_MASK),
        GameCharacterHero("cod_mason", PlayerAvatar.GAME_AGENT, GameFranchise.CALL_OF_DUTY, "الکس میسون", "Alex Mason", "مأمور بلک‌آپس", "Black Ops Operative", 0xFF334155, 0xFFF59E0B, HeroPortraitStyle.MOHAWK_SOLDIER),
        GameCharacterHero("cod_woods", PlayerAvatar.GAME_AGENT, GameFranchise.CALL_OF_DUTY, "فرانک وودز", "Frank Woods", "کهنه‌سرباز خط مقدم", "Veteran Sergeant", 0xFF3F6212, 0xFFCA8A04, HeroPortraitStyle.GENERAL_BERET),
        GameCharacterHero("cod_reznov", PlayerAvatar.GAME_AGENT, GameFranchise.CALL_OF_DUTY, "ویکتور رزنوف", "Viktor Reznov", "قهرمان جبهه شرق", "Eastern Front Legend", 0xFF7F1D1D, 0xFFFCA5A5, HeroPortraitStyle.CAPTAIN_HAT),
        GameCharacterHero("cod_shepherd", PlayerAvatar.GAME_AGENT, GameFranchise.CALL_OF_DUTY, "ژنرال شپرد", "General Shepherd", "فرمانده ارشد عملیات", "Shadow Commander", 0xFF78350F, 0xFFFBBF24, HeroPortraitStyle.GENERAL_BERET),
        GameCharacterHero("cod_makarov", PlayerAvatar.GAME_AGENT, GameFranchise.CALL_OF_DUTY, "ولادیمیر ماکاروف", "Makarov", "مغز متفکر سایه‌ها", "Mastermind Antagonist", 0xFF18181B, 0xFFEF4444, HeroPortraitStyle.TACTICAL_MASK),
        GameCharacterHero("cod_alejandro", PlayerAvatar.GAME_AGENT, GameFranchise.CALL_OF_DUTY, "آلخاندرو وارگاس", "Alejandro", "سرهنگ لوس واکروس", "Los Vaqueros Colonel", 0xFF064E3B, 0xFFF59E0B, HeroPortraitStyle.CAPTAIN_HAT),

        // God of War (6 characters - includes existing GAME_SPARTAN)
        GameCharacterHero("gow_kratos", PlayerAvatar.GAME_SPARTAN, GameFranchise.GOD_OF_WAR, "کریتوس (خدای جنگ)", "Kratos", "شبح اسپارتا", "Ghost of Sparta", 0xFF991B1B, 0xFFF59E0B, HeroPortraitStyle.ARMORED_KNIGHT, usesLegacyDrawable = true),
        GameCharacterHero("gow_atreus", PlayerAvatar.GAME_SPARTAN, GameFranchise.GOD_OF_WAR, "آترئوس (لوکی)", "Atreus", "کماندار نوردیک", "Nordic Archer", 0xFF1E3A8A, 0xFFFBBF24, HeroPortraitStyle.EXPLORER_ADVENTURER),
        GameCharacterHero("gow_freya", PlayerAvatar.GAME_SPARTAN, GameFranchise.GOD_OF_WAR, "فریا", "Freya", "ملکه والکیری‌ها", "Valkyrie Queen", 0xFF0F766E, 0xFFFDE68A, HeroPortraitStyle.ARCANE_MAGE),
        GameCharacterHero("gow_mimir", PlayerAvatar.GAME_SPARTAN, GameFranchise.GOD_OF_WAR, "میمیر", "Mimir", "حکیم افسانه‌ها", "Smartest Man Alive", 0xFF1E293B, 0xFFF59E0B, HeroPortraitStyle.WARLORD_HORNS),
        GameCharacterHero("gow_zeus", PlayerAvatar.GAME_SPARTAN, GameFranchise.GOD_OF_WAR, "زئوس", "Zeus", "فرمانروای المپ", "King of Olympus", 0xFF312E81, 0xFFFACC15, HeroPortraitStyle.CROWNED_KING),
        GameCharacterHero("gow_thor", PlayerAvatar.GAME_SPARTAN, GameFranchise.GOD_OF_WAR, "ثور", "Thor", "خدای رعد و میولنیر", "God of Thunder", 0xFF7C2D12, 0xFF38BDF8, HeroPortraitStyle.WARLORD_HORNS),

        // Halo (4 characters - includes existing GAME_CYBER_SOLDIER)
        GameCharacterHero("halo_chief", PlayerAvatar.GAME_CYBER_SOLDIER, GameFranchise.HALO, "مستر چیف (اسپارتان فضایی)", "Master Chief", "اسپارتان ۱۱۷", "Spartan-117", 0xFF14532D, 0xFFFACC15, HeroPortraitStyle.SPARTAN_VISOR, usesLegacyDrawable = true),
        GameCharacterHero("halo_cortana", PlayerAvatar.GAME_CYBER_SOLDIER, GameFranchise.HALO, "کورتانا", "Cortana", "هوش مصنوعی ناوگان", "Tactical AI Companion", 0xFF0284C7, 0xFF67E8F9, HeroPortraitStyle.CYBER_VISOR),
        GameCharacterHero("halo_arbiter", PlayerAvatar.GAME_CYBER_SOLDIER, GameFranchise.HALO, "آربیتر", "The Arbiter", "شمشیرزن شجاع", "Elite Swordsman", 0xFF4C1D95, 0xFFC084FC, HeroPortraitStyle.ARMORED_KNIGHT),
        GameCharacterHero("halo_johnson", PlayerAvatar.GAME_CYBER_SOLDIER, GameFranchise.HALO, "گروهبان جانسون", "Sgt. Johnson", "فرمانده تفنگداران", "UNSC Marine Legend", 0xFF3F6212, 0xFFBEF264, HeroPortraitStyle.CAPTAIN_HAT),

        // Cyberpunk 2077 (5 characters - includes existing GAME_NEON_DUELIST)
        GameCharacterHero("cp_v", PlayerAvatar.GAME_NEON_DUELIST, GameFranchise.CYBERPUNK, "وی (مأمور نئون)", "V — Neon Duelist", "مزدور نایت‌سیتی", "Night City Merc", 0xFFBE185D, 0xFF22D3EE, HeroPortraitStyle.CYBER_VISOR, usesLegacyDrawable = true),
        GameCharacterHero("cp_johnny", PlayerAvatar.GAME_NEON_DUELIST, GameFranchise.CYBERPUNK, "جانی سیلورهند", "Johnny Silverhand", "ستاره راک سایبری", "Cyberpunk Rebel", 0xFF9F1239, 0xFFCBD5E1, HeroPortraitStyle.CYBER_VISOR),
        GameCharacterHero("cp_panam", PlayerAvatar.GAME_NEON_DUELIST, GameFranchise.CYBERPUNK, "پانام پالمر", "Panam Palmer", "عقاب بیابان‌های آلدکالدوس", "Nomad Sharpshooter", 0xFF9A3412, 0xFFFBBF24, HeroPortraitStyle.EXPLORER_ADVENTURER),
        GameCharacterHero("cp_judy", PlayerAvatar.GAME_NEON_DUELIST, GameFranchise.CYBERPUNK, "جودی آلوارز", "Judy Alvarez", "تکنسین برین‌دنس", "Net Tech Genius", 0xFF0E7490, 0xFFF472B6, HeroPortraitStyle.CYBER_VISOR),
        GameCharacterHero("cp_smasher", PlayerAvatar.GAME_NEON_DUELIST, GameFranchise.CYBERPUNK, "آدام اسمشر", "Adam Smasher", "سایبورگ زره‌پوش", "Full-Borg Enforcer", 0xFF18181B, 0xFFDC2626, HeroPortraitStyle.SPARTAN_VISOR),

        // Dark Souls & Elden Ring (5 characters - includes existing GAME_SOULS_KNIGHT)
        GameCharacterHero("ds_ashen", PlayerAvatar.GAME_SOULS_KNIGHT, GameFranchise.DARK_SOULS, "شوالیه خاکستر", "Ashen Knight", "برگزیده شعله", "Champion of Ash", 0xFF334155, 0xFFF97316, HeroPortraitStyle.ARMORED_KNIGHT, usesLegacyDrawable = true),
        GameCharacterHero("ds_artorias", PlayerAvatar.GAME_SOULS_KNIGHT, GameFranchise.DARK_SOULS, "شوالیه آرتوریاس", "Artorias", "رهرو مغاک", "Abysswalker", 0xFF1E3A8A, 0xFF93C5FD, HeroPortraitStyle.ARMORED_KNIGHT),
        GameCharacterHero("ds_solaire", PlayerAvatar.GAME_SOULS_KNIGHT, GameFranchise.DARK_SOULS, "سولیر آستورا", "Solaire", "جنگجوی خورشید", "Warrior of Sunlight", 0xFF78350F, 0xFFFDE047, HeroPortraitStyle.ARMORED_KNIGHT),
        GameCharacterHero("ds_malenia", PlayerAvatar.GAME_SOULS_KNIGHT, GameFranchise.DARK_SOULS, "مالنیا", "Malenia", "شمشیر میکلا", "Blade of Miquella", 0xFF881337, 0xFFFBBF24, HeroPortraitStyle.CROWNED_KING),
        GameCharacterHero("ds_radahn", PlayerAvatar.GAME_SOULS_KNIGHT, GameFranchise.DARK_SOULS, "ژنرال رادان", "General Radahn", "فاتح ستارگان", "Starscourge", 0xFF7C2D12, 0xFFF59E0B, HeroPortraitStyle.WARLORD_HORNS),

        // Hitman & Metal Gear (4 characters - includes existing GAME_AGENT)
        GameCharacterHero("ops_agent47", PlayerAvatar.GAME_AGENT, GameFranchise.STEALTH_OPS, "مأمور ۴۷ (مأمور ویژه)", "Agent 47", "مأمور بی‌نقص آژانس", "Silent Contract Agent", 0xFF0F172A, 0xFFDC2626, HeroPortraitStyle.TACTICAL_MASK, usesLegacyDrawable = true),
        GameCharacterHero("ops_snake", PlayerAvatar.GAME_AGENT, GameFranchise.STEALTH_OPS, "سالید اسنیک", "Solid Snake", "قهرمان مخفی‌کاری", "Foxhound Legend", 0xFF1E293B, 0xFF38BDF8, HeroPortraitStyle.MOHAWK_SOLDIER),
        GameCharacterHero("ops_bigboss", PlayerAvatar.GAME_AGENT, GameFranchise.STEALTH_OPS, "بیگ باس", "Big Boss", "فرمانده افسانه‌ای", "Legendary Soldier", 0xFF365314, 0xFFF59E0B, HeroPortraitStyle.GENERAL_BERET),
        GameCharacterHero("ops_diana", PlayerAvatar.GAME_AGENT, GameFranchise.STEALTH_OPS, "دایانا برن‌وود", "Diana Burnwood", "راهدان آژانس", "ICA Handler", 0xFF4C0519, 0xFFFDA4AF, HeroPortraitStyle.ARCANE_MAGE),

        // ==================== STRATEGY ====================
        // Stronghold Crusader (6 characters)
        GameCharacterHero("sh_saladin", PlayerAvatar.CROWN, GameFranchise.STRONGHOLD, "صلاح‌الدین ایوبی", "Saladin", "سلطان باهوش و عادل", "Wise Sultan", 0xFF047857, 0xFFFBBF24, HeroPortraitStyle.TURBAN_COMMANDER),
        GameCharacterHero("sh_richard", PlayerAvatar.CROWN, GameFranchise.STRONGHOLD, "ملک ریچارد شیردل", "King Richard", "فرمانده شجاع", "Lionheart Monarch", 0xFF991B1B, 0xFFFCD34D, HeroPortraitStyle.CROWNED_KING),
        GameCharacterHero("sh_wolf", PlayerAvatar.LION, GameFranchise.STRONGHOLD, "لرد ولف (گرگ)", "The Wolf", "جنگ‌سالار دژ آهنین", "Iron Fortress Warlord", 0xFF18181B, 0xFFEF4444, HeroPortraitStyle.ARMORED_KNIGHT),
        GameCharacterHero("sh_rat", PlayerAvatar.EXPLORER, GameFranchise.STRONGHOLD, "رت (موش)", "The Rat", "دوک نیزه‌داران", "Duc de Puce", 0xFF475569, 0xFFCBD5E1, HeroPortraitStyle.HOODED_ASSASSIN),
        GameCharacterHero("sh_snake", PlayerAvatar.SCHOLAR, GameFranchise.STRONGHOLD, "اسنیک (مار)", "The Snake", "مکار حیله‌گر", "Governor Beauregard", 0xFF065F46, 0xFF34D399, HeroPortraitStyle.TURBAN_COMMANDER),
        GameCharacterHero("sh_pig", PlayerAvatar.LION, GameFranchise.STRONGHOLD, "پیگ (خوک)", "The Pig", "فرمانده گرزداران", "Duke Truffe", 0xFF7C2D12, 0xFFFB923C, HeroPortraitStyle.WARLORD_HORNS),

        // Warcraft (5 characters)
        GameCharacterHero("wc_arthas", PlayerAvatar.LION, GameFranchise.WARCRAFT, "آرتاس (لیچ کینگ)", "Arthas Menethil", "پادشاه تخت یخی", "The Lich King", 0xFF0C4A6E, 0xFF38BDF8, HeroPortraitStyle.CROWNED_KING),
        GameCharacterHero("wc_illidan", PlayerAvatar.LIGHTNING, GameFranchise.WARCRAFT, "ایلیدان استورم‌ریج", "Illidan", "شکارچی شیاطین", "Demon Hunter", 0xFF3B0764, 0xFF4ADE80, HeroPortraitStyle.WARLORD_HORNS),
        GameCharacterHero("wc_thrall", PlayerAvatar.LION, GameFranchise.WARCRAFT, "ترال", "Thrall", "رئیس شمن‌های هورد", "Warchief of the Horde", 0xFF14532D, 0xFFF59E0B, HeroPortraitStyle.WARLORD_HORNS),
        GameCharacterHero("wc_jaina", PlayerAvatar.SCHOLAR, GameFranchise.WARCRAFT, "جینا پرودمور", "Jaina Proudmoore", "جادوگر اعظم دالاران", "Archmage", 0xFF1D4ED8, 0xFFFDE047, HeroPortraitStyle.ARCANE_MAGE),
        GameCharacterHero("wc_sylvanas", PlayerAvatar.LIGHTNING, GameFranchise.WARCRAFT, "سیلواناس ویندرانر", "Sylvanas", "ملکه کماندار", "Banshee Queen", 0xFF4C1D95, 0xFFF43F5E, HeroPortraitStyle.HOODED_ASSASSIN),

        // League of Legends & Arcane (6 characters - includes existing GAME_SORCERESS)
        GameCharacterHero("lol_sorceress", PlayerAvatar.GAME_SORCERESS, GameFranchise.ARCANE_LOL, "ساحره آرکین (لوکس)", "Arcane Sorceress", "بانوی جادوی رخشنده", "Master of Arcane Light", 0xFF5B21B6, 0xFFF472B6, HeroPortraitStyle.ARCANE_MAGE, usesLegacyDrawable = true),
        GameCharacterHero("lol_jinx", PlayerAvatar.GAME_SORCERESS, GameFranchise.ARCANE_LOL, "جینکس", "Jinx", "آشوبگر آبی‌موی پیلتوور", "Loose Cannon", 0xFF1D4ED8, 0xFFEC4899, HeroPortraitStyle.CYBER_VISOR),
        GameCharacterHero("lol_vi", PlayerAvatar.GAME_SORCERESS, GameFranchise.ARCANE_LOL, "وای", "Vi", "مشت آهنین زان", "Piltover Enforcer", 0xFF9F1239, 0xFF38BDF8, HeroPortraitStyle.MOHAWK_SOLDIER),
        GameCharacterHero("lol_caitlyn", PlayerAvatar.GAME_SORCERESS, GameFranchise.ARCANE_LOL, "کیتلین", "Caitlyn", "کلانتر پیلتوور", "Sheriff of Piltover", 0xFF1E3A8A, 0xFFFBBF24, HeroPortraitStyle.CAPTAIN_HAT),
        GameCharacterHero("lol_ekko", PlayerAvatar.GAME_SORCERESS, GameFranchise.ARCANE_LOL, "اککو", "Ekko", "مسافر زمان", "Boy Who Shattered Time", 0xFF0F766E, 0xFFA3E635, HeroPortraitStyle.TACTICAL_MASK),
        GameCharacterHero("lol_yasuo", PlayerAvatar.GAME_SORCERESS, GameFranchise.ARCANE_LOL, "یاسوئو", "Yasuo", "شمشیرزن باد", "The Unforgiven", 0xFF0369A1, 0xFF7DD3FC, HeroPortraitStyle.SAMURAI_KABUTO),

        // Clash of Clans & Royale (5 characters)
        GameCharacterHero("clash_bk", PlayerAvatar.CROWN, GameFranchise.CLASH, "بربرین کینگ", "Barbarian King", "پادشاه دهکده", "Royal Barbarian", 0xFFB45309, 0xFFFDE047, HeroPortraitStyle.CROWNED_KING),
        GameCharacterHero("clash_aq", PlayerAvatar.CROWN, GameFranchise.CLASH, "آرچر کویین", "Archer Queen", "ملکه تیرانداز", "Royal Marksman", 0xFF047857, 0xFFC084FC, HeroPortraitStyle.CROWNED_KING),
        GameCharacterHero("clash_gw", PlayerAvatar.SCHOLAR, GameFranchise.CLASH, "گرند واردن", "Grand Warden", "حافظ جادویی ارتش", "Master Strategist", 0xFF6D28D9, 0xFFFBBF24, HeroPortraitStyle.ARCANE_MAGE),
        GameCharacterHero("clash_pekka", PlayerAvatar.LION, GameFranchise.CLASH, "پکا", "P.E.K.K.A", "زره شکست‌ناپذیر", "Armored Titan", 0xFF312E81, 0xFFF43F5E, HeroPortraitStyle.WARLORD_HORNS),
        GameCharacterHero("clash_rc", PlayerAvatar.LIGHTNING, GameFranchise.CLASH, "رویال چمپیون", "Royal Champion", "قهرمان سپر و نیزه", "Shield Spearman", 0xFF0369A1, 0xFFFBBF24, HeroPortraitStyle.ARMORED_KNIGHT),

        // Generals & Red Alert (5 characters)
        GameCharacterHero("gen_granger", PlayerAvatar.EXPLORER, GameFranchise.GENERALS, "ژنرال گرنجر", "Gen. Granger", "فرمانده نیروی هوایی", "Air Force General", 0xFF1E3A8A, 0xFF60A5FA, HeroPortraitStyle.GENERAL_BERET),
        GameCharacterHero("gen_kwai", PlayerAvatar.LION, GameFranchise.GENERALS, "ژنرال تااونگ (تانک)", "Gen. Kwai", "امپراتور لشکر زرهی", "Armor Tank General", 0xFF7F1D1D, 0xFFFACC15, HeroPortraitStyle.GENERAL_BERET),
        GameCharacterHero("gen_townes", PlayerAvatar.LIGHTNING, GameFranchise.GENERALS, "ژنرال تاونز (لیزر)", "Gen. Townes", "فرمانده سلاح‌های لیزری", "Laser Defense General", 0xFF0369A1, 0xFF22D3EE, HeroPortraitStyle.CYBER_VISOR),
        GameCharacterHero("gen_tanya", PlayerAvatar.EXPLORER, GameFranchise.GENERALS, "مأمور تانیا", "Agent Tanya", "کماندو ویژه رد الرت", "Allied Commando", 0xFF991B1B, 0xFFFDE68A, HeroPortraitStyle.TACTICAL_MASK),
        GameCharacterHero("gen_yuri", PlayerAvatar.SCHOLAR, GameFranchise.GENERALS, "یوری", "Yuri", "استاد کنترل ذهن", "Psychic Mastermind", 0xFF581C87, 0xFFF43F5E, HeroPortraitStyle.ARCANE_MAGE),

        // ==================== ADVENTURE ====================
        // The Witcher (6 characters - includes existing GAME_WITCHER)
        GameCharacterHero("wit_geralt", PlayerAvatar.GAME_WITCHER, GameFranchise.WITCHER, "گرالت (گرگ سفید)", "Geralt of Rivia", "ویچر مدرسه گرگ", "White Wolf Monster Slayer", 0xFF334155, 0xFFFACC15, HeroPortraitStyle.ARMORED_KNIGHT, usesLegacyDrawable = true),
        GameCharacterHero("wit_ciri", PlayerAvatar.GAME_WITCHER, GameFranchise.WITCHER, "سیریلا (سیری)", "Ciri", "بانوی زمان و مکان", "Lady of Space & Time", 0xFF0F766E, 0xFFE2E8F0, HeroPortraitStyle.EXPLORER_ADVENTURER),
        GameCharacterHero("wit_yennefer", PlayerAvatar.GAME_WITCHER, GameFranchise.WITCHER, "ینفر ونگربرگ", "Yennefer", "جادوگر ستاره ابسیدین", "Sorceress of Vengerberg", 0xFF1E1B4B, 0xFFA855F7, HeroPortraitStyle.ARCANE_MAGE),
        GameCharacterHero("wit_triss", PlayerAvatar.GAME_WITCHER, GameFranchise.WITCHER, "تریس مریگولد", "Triss Merigold", "بانوی شعله‌های جادو", "Fourteenth of the Hill", 0xFF9A3412, 0xFFF97316, HeroPortraitStyle.ARCANE_MAGE),
        GameCharacterHero("wit_vesemir", PlayerAvatar.GAME_WITCHER, GameFranchise.WITCHER, "استاد وسیمیر", "Vesemir", "استاد اعظم کر مورهن", "Kaer Morhen Mentor", 0xFF475569, 0xFFD97706, HeroPortraitStyle.ARMORED_KNIGHT),
        GameCharacterHero("wit_dandelion", PlayerAvatar.GAME_WITCHER, GameFranchise.WITCHER, "دندلاین (جسکیر)", "Dandelion", "خنیاگر و ماجراجو", "Famous Bard", 0xFF7C2D12, 0xFFFBBF24, HeroPortraitStyle.CAPTAIN_HAT),

        // Assassin's Creed (6 characters - includes existing GAME_ASSASSIN)
        GameCharacterHero("ac_ezio", PlayerAvatar.GAME_ASSASSIN, GameFranchise.ASSASSINS_CREED, "اتزیو (اساسین سایه)", "Ezio Auditore", "استاد بزرگ فلورانس", "Master Assassin", 0xFF991B1B, 0xFFF1F5F9, HeroPortraitStyle.HOODED_ASSASSIN, usesLegacyDrawable = true),
        GameCharacterHero("ac_altair", PlayerAvatar.GAME_ASSASSIN, GameFranchise.ASSASSINS_CREED, "الطائر ابن لااحد", "Altair Ibn-La'Ahad", "افسانه اساسین‌ها", "Levantine Mentor", 0xFF334155, 0xFFE2E8F0, HeroPortraitStyle.HOODED_ASSASSIN),
        GameCharacterHero("ac_connor", PlayerAvatar.GAME_ASSASSIN, GameFranchise.ASSASSINS_CREED, "کانر کنوی", "Connor Kenway", "جنگجوی سایه‌ها", "Colonial Assassin", 0xFF1E3A8A, 0xFFCBD5E1, HeroPortraitStyle.HOODED_ASSASSIN),
        GameCharacterHero("ac_edward", PlayerAvatar.GAME_ASSASSIN, GameFranchise.ASSASSINS_CREED, "ادوارد کنوی", "Edward Kenway", "کاپیتان پرچم سیاه", "Pirate Assassin", 0xFF78350F, 0xFFFACC15, HeroPortraitStyle.CAPTAIN_HAT),
        GameCharacterHero("ac_bayek", PlayerAvatar.GAME_ASSASSIN, GameFranchise.ASSASSINS_CREED, "بایک سیوا", "Bayek of Siwa", "آخرین مدجای مصر", "Founder of Hidden Ones", 0xFFB45309, 0xFFFDE047, HeroPortraitStyle.TURBAN_COMMANDER),
        GameCharacterHero("ac_kassandra", PlayerAvatar.GAME_ASSASSIN, GameFranchise.ASSASSINS_CREED, "کاساندرا", "Kassandra", "قهرمان یونان باستان", "Eagle Bearer", 0xFF9F1239, 0xFFFBBF24, HeroPortraitStyle.SPARTAN_VISOR),

        // Red Dead Redemption (5 characters - includes existing GAME_OUTLAW)
        GameCharacterHero("rdr_arthur", PlayerAvatar.GAME_OUTLAW, GameFranchise.RED_DEAD, "آرتور مورگان (یاغی غرب)", "Arthur Morgan", "ستون باند ون در لیند", "Legendary Gunslinger", 0xFF7C2D12, 0xFFF59E0B, HeroPortraitStyle.COWBOY_HAT, usesLegacyDrawable = true),
        GameCharacterHero("rdr_john", PlayerAvatar.GAME_OUTLAW, GameFranchise.RED_DEAD, "جان مارستون", "John Marston", "کابوی بی‌پروا", "Outlaw Legend", 0xFF27272A, 0xFFD97706, HeroPortraitStyle.COWBOY_HAT),
        GameCharacterHero("rdr_dutch", PlayerAvatar.GAME_OUTLAW, GameFranchise.RED_DEAD, "داچ ون در لیند", "Dutch van der Linde", "سردسته با نقشه", "Gang Leader", 0xFF7F1D1D, 0xFFFCD34D, HeroPortraitStyle.COWBOY_HAT),
        GameCharacterHero("rdr_sadie", PlayerAvatar.GAME_OUTLAW, GameFranchise.RED_DEAD, "سدی آدلر", "Sadie Adler", "شکارچی جایزه‌بگیر", "Fearless Bounty Hunter", 0xFF92400E, 0xFFFDE68A, HeroPortraitStyle.COWBOY_HAT),
        GameCharacterHero("rdr_charles", PlayerAvatar.GAME_OUTLAW, GameFranchise.RED_DEAD, "چارلز اسمیت", "Charles Smith", "ردیاب وفادار", "Master Tracker", 0xFF3F6212, 0xFFFBBF24, HeroPortraitStyle.EXPLORER_ADVENTURER),

        // Tomb Raider (5 characters - includes existing GAME_RAIDER)
        GameCharacterHero("tr_lara", PlayerAvatar.GAME_RAIDER, GameFranchise.TOMB_RAIDER, "لارا کرافت (بانوی ماجراجو)", "Lara Croft", "باستان‌شناس نترس", "Tomb Explorer", 0xFF0F766E, 0xFFF59E0B, HeroPortraitStyle.EXPLORER_ADVENTURER, usesLegacyDrawable = true),
        GameCharacterHero("tr_jonah", PlayerAvatar.GAME_RAIDER, GameFranchise.TOMB_RAIDER, "جونا مایوا", "Jonah Maiava", "همسفر وفادار", "Loyal Expedition Friend", 0xFF78350F, 0xFF34D399, HeroPortraitStyle.EXPLORER_ADVENTURER),
        GameCharacterHero("tr_roth", PlayerAvatar.GAME_RAIDER, GameFranchise.TOMB_RAIDER, "کاپیتان راث", "Conrad Roth", "استاد اکتشاف", "Expedition Mentor", 0xFF1E3A8A, 0xFFFBBF24, HeroPortraitStyle.CAPTAIN_HAT),
        GameCharacterHero("tr_amanda", PlayerAvatar.GAME_RAIDER, GameFranchise.TOMB_RAIDER, "آماندا اورت", "Amanda Evert", "کاوشگر اسرار باستان", "Relic Seeker", 0xFF4C1D95, 0xFFC084FC, HeroPortraitStyle.ARCANE_MAGE),
        GameCharacterHero("tr_sam", PlayerAvatar.GAME_RAIDER, GameFranchise.TOMB_RAIDER, "سمنتا نیشیمورا", "Sam Nishimura", "مستندساز ماجراجو", "Expedition Chronicler", 0xFFBE123C, 0xFFFDA4AF, HeroPortraitStyle.EXPLORER_ADVENTURER),

        // Ghost of Tsushima (5 characters - includes existing GAME_SAMURAI)
        GameCharacterHero("got_jin", PlayerAvatar.GAME_SAMURAI, GameFranchise.TSUSHIMA, "جین ساکای (سامورایی شبح)", "Jin Sakai", "شبح جزیره سوشیما", "The Ghost of Tsushima", 0xFF1E293B, 0xFFEF4444, HeroPortraitStyle.SAMURAI_KABUTO, usesLegacyDrawable = true),
        GameCharacterHero("got_yuna", PlayerAvatar.GAME_SAMURAI, GameFranchise.TSUSHIMA, "یونا", "Yuna", "همرزم تیزبین شبح", "Shadow Ally", 0xFF334155, 0xFF38BDF8, HeroPortraitStyle.HOODED_ASSASSIN),
        GameCharacterHero("got_shimura", PlayerAvatar.GAME_SAMURAI, GameFranchise.TSUSHIMA, "لرد شیمورا", "Lord Shimura", "سامورایی پایبند شرف", "Jito of Tsushima", 0xFF991B1B, 0xFFFCD34D, HeroPortraitStyle.SAMURAI_KABUTO),
        GameCharacterHero("got_khan", PlayerAvatar.GAME_SAMURAI, GameFranchise.TSUSHIMA, "کوتون خان", "Khotun Khan", "سردار فاتح مغول", "Invading Warlord", 0xFF451A03, 0xFFF59E0B, HeroPortraitStyle.WARLORD_HORNS),
        GameCharacterHero("got_ishikawa", PlayerAvatar.GAME_SAMURAI, GameFranchise.TSUSHIMA, "استاد ایشیکاوا", "Sensei Ishikawa", "استاد کمانداری سوشیما", "Master Archer", 0xFF14532D, 0xFFCBD5E1, HeroPortraitStyle.SAMURAI_KABUTO),

        // Uncharted (5 characters - includes existing GAME_TREASURE_HUNTER)
        GameCharacterHero("unc_nate", PlayerAvatar.GAME_TREASURE_HUNTER, GameFranchise.UNCHARTED, "نیتن دریک (کاشف گنج)", "Nathan Drake", "جوینده گنج‌های گمشده", "Master Treasure Hunter", 0xFFB45309, 0xFF38BDF8, HeroPortraitStyle.EXPLORER_ADVENTURER, usesLegacyDrawable = true),
        GameCharacterHero("unc_sully", PlayerAvatar.GAME_TREASURE_HUNTER, GameFranchise.UNCHARTED, "ویکتور سالیوان (سالی)", "Sully", "استاد و شریک همیشگی", "Cigar-Smoking Mentor", 0xFF78350F, 0xFFFDE047, HeroPortraitStyle.CAPTAIN_HAT),
        GameCharacterHero("unc_elena", PlayerAvatar.GAME_TREASURE_HUNTER, GameFranchise.UNCHARTED, "النا فیشر", "Elena Fisher", "خبرنگار ماجراجو", "Fearless Journalist", 0xFF0369A1, 0xFFFBBF24, HeroPortraitStyle.EXPLORER_ADVENTURER),
        GameCharacterHero("unc_chloe", PlayerAvatar.GAME_TREASURE_HUNTER, GameFranchise.UNCHARTED, "کلویی فریزر", "Chloe Frazer", "شکارچی عتیقه‌های هند", "Cunning Treasure Seeker", 0xFF881337, 0xFFF472B6, HeroPortraitStyle.EXPLORER_ADVENTURER),
        GameCharacterHero("unc_sam", PlayerAvatar.GAME_TREASURE_HUNTER, GameFranchise.UNCHARTED, "سم دریک", "Sam Drake", "برادر ماجراجوی نیتن", "Relic Adventurer", 0xFF334155, 0xFF60A5FA, HeroPortraitStyle.EXPLORER_ADVENTURER),
    )

    private val byIdMap: Map<String, GameCharacterHero> = allCharacters.associateBy { it.id }

    fun byId(id: String?): GameCharacterHero? {
        if (id.isNullOrBlank()) return null
        return byIdMap[id.trim()]
    }

    fun franchisesFor(genre: GameAvatarGenre): List<GameFranchise> {
        return GameFranchise.entries.filter { it.genre == genre }
    }

    fun charactersFor(franchise: GameFranchise): List<GameCharacterHero> {
        return allCharacters.filter { it.franchise == franchise }
    }

    fun charactersForGenre(genre: GameAvatarGenre): List<GameCharacterHero> {
        return allCharacters.filter { it.genre == genre }
    }

    fun defaultHeroForLegacyAvatar(avatar: PlayerAvatar): GameCharacterHero? {
        return allCharacters.firstOrNull { it.usesLegacyDrawable && it.linkedAvatar == avatar }
    }
}
