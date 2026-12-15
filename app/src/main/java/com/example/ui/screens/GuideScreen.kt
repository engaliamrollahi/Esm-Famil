package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LooksTwo
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.AiTtsController
import com.example.ai.GeminiTextAssistUiState
import com.example.data.VariantTextHelper
import com.example.model.Category
import com.example.model.GameVariant
import com.example.ui.components.Game3DSurfaceCard
import com.example.ui.components.GeminiTextAssistCard
import com.example.ui.components.SectionInfoBadgeButton
import com.example.ui.components.cardFilterChipColors
import com.example.ui.components.cardOutlinedTextFieldColors
import com.example.ui.components.cardSurfaceAccent
import com.example.ui.localization.badge
import com.example.ui.localization.currentAiBrand
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.formatNum
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.theme.CarvedWoodInk
import com.example.ui.theme.CarvedWoodLip
import com.example.ui.theme.CarvedWoodTop
import com.example.ui.theme.EmeraldPlay
import com.example.ui.theme.LapisBlue
import com.example.ui.theme.PersianTeal
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.ScoreFiveAmber
import com.example.ui.theme.ScoreFiveAmberBg
import com.example.ui.theme.ScoreTenGreen
import com.example.ui.theme.ScoreTenGreenBg
import com.example.ui.theme.ScoreZeroRed
import com.example.ui.theme.ScoreZeroRedBg

private enum class GuideSection(
    val titleFa: String,
    val titleEn: String,
    val icon: ImageVector,
) {
    HOW_TO_PLAY("روش بازی", "How to Play", Icons.Rounded.PlayCircle),
    SCORING_AND_REFEREE("امتیاز و داوری", "Scoring & Referee", Icons.Rounded.Gavel),
    GAME_VARIANTS("۷ حالت بازی", "7 Game Variants", Icons.Rounded.Bolt),
    CONVERTERS("مبدل کلمات", "Word Converters", Icons.Rounded.SwapHoriz),
}

@Composable
fun GuideScreen(
    onShowMessage: (String) -> Unit = {},
    geminiGuideState: GeminiTextAssistUiState = GeminiTextAssistUiState.Idle,
    onAskGeminiGuide: (String) -> Unit = {},
    onClearGeminiGuide: () -> Unit = {},
    guideTranslateState: GeminiTextAssistUiState = GeminiTextAssistUiState.Idle,
    onTranslateBilingualWithAi: (String, Boolean) -> Unit = { _, _ -> },
    onClearGuideTranslate: () -> Unit = {},
    ttsController: AiTtsController? = null,
    modifier: Modifier = Modifier,
) {
    var selectedSectionIndex by rememberSaveable { mutableIntStateOf(0) }
    val lang = currentAppLanguage()
    val sections = GuideSection.entries

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .padding(top = 12.dp)
                .testTag("guide_screen"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(46.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("راهنمای جامع اسم فامیل", "Complete Esm Famil Guide"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = tr("بخش‌بندی‌شده: آموزش، امتیازدهی، ۷ مود بازی، مبدل‌ها، دکمه‌های (i) و پیش‌فرض‌های جدید", "Sectioned: Rules, Scoring, 7 Modes, Converters, (i) Guides & Studio Defaults"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                SectionInfoBadgeButton(
                    infoTitle = tr("راهنمای استفاده از تب آموزش", "How to Use This Guide"),
                    infoBody = tr(
                        "این تب به ۴ بخش آموزش شروع، امتیازدهی و داوری، ۷ حالت بازی و مبدل کلمات تقسیم شده است. نسخه جدید به‌طور پیش‌فرض با تم «لاجوردی شاهانه»، پس‌زمینه شب «نور ماه»، سرعت «توربو» و قوانین «بدون زمان / ۱ دور / تایید استاپ» اجرا می‌شود و در تمام بخش‌ها (از جمله کتابخانه کلمات تقلب) دکمه آبی (i) توضیح فوری ارائه می‌دهد.",
                        "Explore How to Play, Scoring & Referee, all 7 Game Variants, and interactive Word Converters. The app launches with Royal Lapis, Night Moonlight, Turbo speed & Unlimited/1-Round/Stop-Confirm defaults—and corner (i) buttons offer instant help everywhere.",
                    ),
                    testTagName = "guide_header_info_btn",
                )
            }

            ScrollableTabRow(
                selectedTabIndex = selectedSectionIndex,
                edgePadding = 12.dp,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("guide_section_tabs"),
            ) {
                sections.forEachIndexed { index, section ->
                    val selected = selectedSectionIndex == index
                    Tab(
                        selected = selected,
                        onClick = { selectedSectionIndex = index },
                        icon = {
                            Icon(
                                imageVector = section.icon,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        text = {
                            Text(
                                text = tr(section.titleFa, section.titleEn),
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                            )
                        },
                        modifier = Modifier.testTag("guide_tab_${section.name.lowercase()}"),
                    )
                }
            }

            AnimatedContent(
                targetState = sections[selectedSectionIndex],
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                label = "guide_section_content",
                modifier = Modifier.weight(1f),
            ) { section ->
                val tabScroll = rememberScrollState()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(tabScroll)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    when (section) {
                        GuideSection.HOW_TO_PLAY -> HowToPlaySection(lang)
                        GuideSection.SCORING_AND_REFEREE -> ScoringAndRefereeSection()
                        GuideSection.GAME_VARIANTS -> GameVariantsSection(lang)
                        GuideSection.CONVERTERS -> ConvertersSection(
                            onShowMessage = onShowMessage,
                            guideTranslateState = guideTranslateState,
                            onTranslateBilingualWithAi = onTranslateBilingualWithAi,
                            onClearGuideTranslate = onClearGuideTranslate,
                        )
                    }
                    val aiBrand = currentAiBrand()
                    GeminiTextAssistCard(
                        title = tr("دستیار هوشمند راهنمای $aiBrand", "$aiBrand AI Guide Assistant"),
                        subtitle = tr(
                            "هر سوالی درباره قوانین، امتیازدهی، حالت چلنجر، سکه یا انرژی قهوه دارید بپرسید",
                            "Ask anything about rules, 10/5/0 scoring, Challenger, Coins or Coffee Energy",
                        ),
                        primaryButtonLabel = tr("پرسش از $aiBrand", "Ask $aiBrand"),
                        state = geminiGuideState,
                        utteranceId = "guide_assistant",
                        testTagPrefix = "guide_gemini",
                        onRun = onAskGeminiGuide,
                        onClear = onClearGeminiGuide,
                        quickPrompts = listOf(
                            tr("تفاوت حالت هیبرید و چلنجر چیست؟", "Hybrid vs Challenger difference?"),
                            tr("سیستم امتیاز ۱۰، ۵ و ۰ و سکه چطور است؟", "How do 10/5/0 points & Coins work?"),
                            tr("انرژی قهوه و نوشابه انرژی‌زا چیست؟", "How does Coffee Energy work?"),
                        ),
                        showQuestionInput = true,
                        inputPlaceholder = tr("سوال خود درباره راهنما را بنویسید...", "Ask a question about the rules..."),
                        ttsController = ttsController,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun HowToPlaySection(lang: com.example.model.AppLanguage) {
    GuideStepCard(
        stepNumber = 1,
        title = tr("انتخاب میدان رقابت، درجه حریف و داور", "Choose Arena Mode, Bot Skill & Referee"),
        description = tr(
            "در صفحه اصلی بین «هوش مصنوعی» (با ۴ سطح تا شکست‌ناپذیر آنلاین Gemini/ChatGPT و تنظیم هوش و سرعت حریف ۱ تا ۱۰)، «شبکه محلی» (تا ۱۲ بازیکن) و «آنلاین ابری» یکی را انتخاب کنید و داور را مشخص نمایید.",
            "Pick Solo AI (4 tiers up to Unbeatable Online with Smartness/Speed 1-10 sliders), 12-player LAN, or Cloud Online, and choose the Referee.",
        ),
        icon = Icons.Rounded.Settings,
    )
    GuideStepCard(
        stepNumber = 2,
        title = tr("گردونه حروف و سیستم انرژی قهوه", "Letter Wheel & Coffee Energy"),
        description = tr(
            "با زدن شروع، گردونه حرف می‌چرخد و تایمر آغاز می‌شود. هر رقابت ۱ انرژی مصرف می‌کند (قهوه با ۱۰ سکه = +۱ انرژی، انرژی‌زا با ۱۰۰ سکه = +۱۵ انرژی نارنجی).",
            "Spin the wheel to lock your round letter. Each match costs 1 energy (Coffee for 10 coins = +1 energy; Energy Drink for 100 coins = +15 orange boost).",
        ),
        icon = Icons.Rounded.PlayCircle,
    )
    GuideStepCard(
        stepNumber = 3,
        title = tr("پر کردن ۲۰ بخش + لامپ نکته هوشمند", "Fill All 20 Categories + Hint Bulb"),
        description = tr(
            "در تمام ۲۰ بخش (${Category.entries.joinToString(tr("، ", ", ")) { it.title(lang) }}) کلمه مناسب بنویسید. اگر گیر افتادید، با زدن دکمه «نکته» روی هر کارت راهنمایی بگیرید.",
            "Enter answers across all 20 categories (${Category.entries.joinToString(", ") { it.title(lang) }}). Tap Hint on any card for a clue.",
        ),
        icon = Icons.Rounded.EditNote,
    )
    GuideStepCard(
        stepNumber = 4,
        title = tr("زدن «استپ!» برای همه بازیکنان", "Press STOP! to Lock the Round for All"),
        description = tr(
            "وقتی بخش‌ها را کامل کردید، دکمه قرمز «استپ! تمام کردم» را بزنید. در بازی گروهی یا حالت شکست‌ناپذیر حریف طبق سرعت خود می‌تواند استپ را بزند.",
            "Tap STOP! Done when finished. In multiplayer or AI matches, rivals can also stop the round based on their speed.",
        ),
        icon = Icons.Rounded.StopCircle,
    )
    GuideStepCard(
        stepNumber = 5,
        title = tr("شخصی‌سازی صدا، ظاهر لاجوردی، نور ماه و بخش تقلب", "Customize Audio, Royal Lapis, Moonlight & Cheat Library"),
        description = tr(
            "در تنظیمات به‌صورت پیش‌فرض تم «لاجوردی شاهانه»، کادرهای «هم‌رنگ تم» با گوشه‌های نرم، پس‌زمینه «نور ماه»، سرعت «توربو» و قانون «بدون زمان / ۱ دور» فعال است و می‌توانید ولوم موزیک و افکت‌ها را از ۰ تا ۱۰۰٪ یا بی‌صدا تنظیم کنید. همچنین در تب «تقلب» با کادر یکدست و کنتراست بالا به‌راحتی کلمات و راهنمای جمنای/چت‌جی‌پی‌تی را مرور کنید.",
            "Settings starts in Royal Lapis Sapphire, Theme-Matched Pill-Soft cards, Night Moonlight scenery, Turbo speed & Unlimited/1-Round defaults, with 0–100% Music/SFX sliders. The Cheat Word Library also renders in matching high-contrast cards for comfortable reading.",
        ),
        icon = Icons.Rounded.Lightbulb,
    )
    GuideStepCard(
        stepNumber = 6,
        title = tr("اشتراک‌گذاری بدون خطای گوگل‌پلی و بازار + حالت کاملاً منفعل", "Zero-Restriction Play & Bazaar Sharing + Play-Passive Mode"),
        description = tr(
            "در تنظیمات ← اشتراک‌گذاری، نسخه کامل همه پردازنده‌ها (اندروید ۷ تا ۱۶) به‌صورت پیش‌فرض در «حالت کاملاً منفعل از گوگل‌پلی» اجرا می‌شود تا هیچ محدودیت یا اتصال اجباری به سرویس گوگل نداشته باشد. هنگام ارسال مستقیم یا ذخیره APK / XAPK روی نسخه‌های کافه‌بازار و گیت‌هاب فایل کامل مستقیماً آماده می‌شود؛ اما اگر روی فایل نصبی گوگل‌پلی قفل Pairip شناسایی شود، پنجره محافظ گوشی دوم فعال شده و با ۱ لمس لینک مستقیم APK آزاد گیت‌هاب، لینک کافه‌بازار یا لینک گوگل‌پلی را می‌فرستد تا گوشی مقابل هرگز خطای «دریافت این برنامه از Play» را نبیند.",
            "In Settings → Share App, Google Play Passive Mode is enabled by default so no automatic Play background checks or restrictions run on Bazaar, sideloaded, or Play-free phones. Clean GitHub and Cafe Bazaar universal APKs export directly, while Play-locked (Pairip) or split binaries automatically trigger the Second-Phone Protection Guard with 1-tap Clean GitHub APK, Cafe Bazaar, or Google Play link sharing so the receiver never hits 'Get this app from Play'.",
        ),
        icon = Icons.Rounded.AutoAwesome,
    )
    GuideStepCard(
        stepNumber = 7,
        title = tr("راهنمای سریع با دکمه دایره‌ای آبی (i) در همه بخش‌ها", "Instant Help via Blue (i) Badges Everywhere"),
        description = tr(
            "در گوشه بالا یا کنار عنوان تمام بخش‌ها و کارت‌های بازی، تنظیمات، پروفایل، دستاوردها، کتابخانه کلمات و پشت‌صحنه یک آیکون دایره‌ای آبی (i) قرار دارد. با لمس آن در هر صفحه، توضیح دقیق و نکات همان بخش در یک کادر شفاف نمایش داده می‌شود.",
            "Every section and card across Home, Settings, Profile, Word Library, Guide, Achievements, Gameplay, Results, and About features a sky-blue circular (i) button in its corner—tap it anytime for an instant explanation.",
        ),
        icon = Icons.Rounded.AutoAwesome,
    )
    GuideStepCard(
        stepNumber = 8,
        title = tr("هسته ۵ زبانه (Kotlin • Java 11 • JS • Python 3 • C/C++)", "5-Language Polyglot Engine (Kotlin, Java, JS, Python & C/C++)"),
        description = tr(
            "برای سرعت، دقت یونیکد و تحلیل هوشمند، پردازش‌های برنامه بین کاتلین، هسته جاوا ۱۱ (نرمال‌سازی و داوری ۱۰/۵/۰)، موتور جاوا اسکریپت ES6 با Rhino، اسکریپت پایتون ۳ (شاخص تسلط و تایمر) و هسته C11/C++17 JNI تقسیم شده‌اند. در تنظیمات ← اشتراک و بازنشانی می‌توانید تست زنده هر ۵ موتور را ببینید.",
            "Core logic spans Kotlin, Java 11 (Unicode normalization & 10/5/0 matrix), offline Rhino ES6 JavaScript, on-device Python 3 analytics scripts, and C11/C++17 JNI bindings. Open Settings → Share & Reset to run the live 5-engine benchmark.",
        ),
        icon = Icons.Rounded.Bolt,
    )
}

@Composable
private fun ScoringAndRefereeSection() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Icon(
            imageVector = Icons.Rounded.Calculate,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
        )
        Text(
            text = tr("قوانین امتیازدهی و داوری تا ۱۲ بازیکن", "Scoring & Pre-Match Referee (Up to 12 Players)"),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
        )
        SectionInfoBadgeButton(
            infoTitle = tr("قانون امتیازدهی ۱۰ / ۵ / ۰", "10 / 5 / 0 Scoring Rules"),
            infoBody = tr(
                "کلمه صحیح و یکتا ۱۰ امتیاز، کلمه صحیح مشترک بین ۲ نفر یا بیشتر ۵ امتیاز و پاسخ خالی یا نامعتبر ۰ امتیاز دارد.",
                "Unique valid words score 10 points, shared valid words written by 2+ players score 5 points each, and blank/invalid answers score 0.",
            ),
            testTagName = "guide_scoring_info_btn",
            badgeSize = 23.dp,
        )
    }

    ScoreRuleCard(
        points = tr("۱۰ امتیاز", "10 Points"),
        title = tr("پاسخ صحیح و یکتا", "Unique Valid Answer"),
        explanation = tr(
            "اگر کلمه شما با حرف هدف (و قوانین حالت بازی) درست باشد و هیچ بازیکن دیگری آن کلمه را ننوشته باشد، ۱۰ امتیاز کامل می‌گیرید.",
            "If your valid answer is written by no other player in the room, you earn the full 10 points.",
        ),
        example = tr(
            "مثال («م»): شما «مرجان» نوشتید و هیچ‌کس دیگر «مرجان» ننوشته ← ۱۰ امتیاز.",
            "Example («م»): Only you wrote «مرجان» → 10 pts.",
        ),
        bgColor = ScoreTenGreenBg,
        accentColor = ScoreTenGreen,
        icon = Icons.Rounded.CheckCircle,
    )

    ScoreRuleCard(
        points = tr("۵ امتیاز", "5 Points"),
        title = tr("پاسخ صحیح مشترک (۲ نفر یا بیشتر)", "Shared Valid Answer (2+ Players)"),
        explanation = tr(
            "در بازی دونفره یا گروهی تا ۱۲ نفر، هرگاه ۲ بازیکن یا بیشتر یک کلمه معتبر یکسان بنویسند، به هر کدام ۵ امتیاز تعلق می‌گیرد.",
            "Whenever 2 or more players enter the same normalized valid answer, each receives 5 points.",
        ),
        example = tr(
            "مثال («س»): ۳ بازیکن کلمه «سیب» را بنویسند ← هر سه نفر ۵ امتیاز.",
            "Example («س»): 3 players write «سیب» → 5 pts each.",
        ),
        bgColor = ScoreFiveAmberBg,
        accentColor = ScoreFiveAmber,
        icon = Icons.Rounded.People,
    )

    ScoreRuleCard(
        points = tr("۰ امتیاز", "0 Points"),
        title = tr("خالی، حرف اشتباه یا رد شده توسط داور", "Empty, Wrong Letter, or Rejected"),
        explanation = tr(
            "کلمه خالی، شروع با حرف نادرست، حروف بی‌معنی تکراری یا کلمه‌ای که داور انتخابی آن را رد کند ۰ امتیاز دارد.",
            "Blank answers, wrong starting letters, gibberish, or answers rejected by the Referee receive 0 points.",
        ),
        example = tr(
            "مثال («ب»): نوشتن «انار» یا رد شدن توسط داور ← ۰ امتیاز.",
            "Example («ب»): Writing «انار» or rejected by Referee → 0 pts.",
        ),
        bgColor = ScoreZeroRedBg,
        accentColor = ScoreZeroRed,
        icon = Icons.Rounded.Close,
    )

    Game3DSurfaceCard(
        cornerRadius = 18.dp,
        borderColor = RoyalGold.copy(alpha = 0.65f),
        contentPadding = 14.dp,
        infoTitle = tr("قوانین داوری زنده و انتخاب داور", "Live Referee & Pre-Match Selection"),
        infoBody = tr(
            "داور منتخب می‌تواند پیش از آغاز دست انتخاب شود و در صفحه نتایج با یک لمس رای نهایی کلمات مشکوک را برای تمام بازیکنان گروهی صادر کند.",
            "Pick the match referee before starting; only the chosen referee can override doubtful answers with live sync to all players.",
        ),
        infoTestTag = "guide_referee_info_btn",
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(end = 24.dp),
            ) {
                Icon(Icons.Rounded.Gavel, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = tr("انتخاب داور پیش از شروع بازی", "Pre-Match Selectable Referee"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Text(
                text = tr(
                    "• قبل از شروع بازی (در حالت تک‌نفره، شبکه محلی یا آنلاین)، میزبان می‌تواند بین «داور هوشمند خودکار» یا هر یک از بازیکنان حاضر، داور مسابقه را انتخاب کند.",
                    "• Before starting (Solo, LAN, or Online), pick either Smart Auto Referee or nominate any specific player as the Referee.",
                ),
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                text = tr(
                    "• فقط بازیکنی که به عنوان داور انتخاب شده دکمه‌های «تایید داور / رد داور» را در صفحه نتایج می‌بیند و رای او برای همه بازیکنان همگام‌سازی می‌شود.",
                    "• Only the designated Referee sees Accept / Reject override controls on the results screen, syncing live to all players.",
                ),
                style = MaterialTheme.typography.bodySmall,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Rounded.Groups, contentDescription = null, tint = cardSurfaceAccent(PersianTeal), modifier = Modifier.size(16.dp))
                Text(
                    text = tr(
                        "• هم شبکه محلی (وای‌فای/بلوتوث) و هم بازی آنلاین تا ۱۲ بازیکن همزمان را پشتیبانی می‌کنند.",
                        "• Both Local Network (Wi-Fi/BT) and Cloud Online support up to 12 concurrent players.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun GameVariantsSection(lang: com.example.model.AppLanguage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = tr("توضیح کامل تمام ۷ حالت بازی با مثال", "All 7 Game Variants with Examples"),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
        )
        SectionInfoBadgeButton(
            infoTitle = tr("مقایسه ۷ سبک بازی", "Comparing All 7 Game Variants"),
            infoBody = tr(
                "هر ۷ سبک در صفحه اصلی برای بازی با هوش مصنوعی و گروهی قابل انتخاب هستند. در توربو زمان خودکار ۶۰ ثانیه است و در چلنجر هر دو حرف انتخاب‌شده باید داخل کلمه باشند.",
                "Pick any of the 7 variants on Home for Solo or Multiplayer: Turbo locks 60 seconds and Challenger requires both drawn letters anywhere inside every answer.",
            ),
            testTagName = "guide_variants_info_btn",
            badgeSize = 23.dp,
        )
    }

    val variantDetails = listOf(
        Triple(
            GameVariant.CLASSIC,
            EmeraldPlay to Icons.Rounded.Spellcheck,
            tr(
                "حالت اصیل و کلاسیک اسم فامیل: برای هر دور یک حرف فارسی انتخاب می‌شود و همه ۲۰ بخش باید با همان حرف پر شوند.\nمثال برای «س»: سارا، سیب، سمنان، سمند.",
                "Classic single-letter Esm Famil: one Persian letter is drawn per round and all 20 categories start with it.\nExample («س»): سارا، سیب، سمنان، سمند.",
            ),
        ),
        Triple(
            GameVariant.HYBRID,
            LapisBlue to Icons.Rounded.LooksTwo,
            tr(
                "حالت هیبرید (دو حرف همزمان): در هر دور دو حرف مختلف (مثلاً «م» و «ر») فعال می‌شوند و می‌توانید پاسخ هر بخش را با هر کدام که راحت‌تر است بنویسید!\nمثال («م / ر»): اسم «مریم» یا «رضا» هر دو صحیح هستند.",
                "Hybrid (2 letters at once): two Persian letters (e.g. «م» & «ر») are active simultaneously — answer any category with either!\nExample: «مریم» or «رضا» both count.",
            ),
        ),
        Triple(
            GameVariant.CHALLENGER,
            Color(0xFFE11D48) to Icons.Rounded.EmojiEvents,
            tr(
                "حالت چلنجر (دو حرف اجباری): مثل هیبرید دو حرف تصادفی یا به انتخاب شما مشخص می‌شود، اما هر کلمه حتماً باید شامل هر دو حرف باشد (در هر جای کلمه و با هر ترتیبی، بدون نیاز به پشت سر هم بودن).\nمثال برای «ا» و «ب»: «آبتین» یا «مهتاب» یا «بابک» صحیح است، اما «آرمین» یا «بهروز» غلط!",
                "Challenger (Both Letters Required): 2 random or user-chosen letters are locked, and every word must contain BOTH letters anywhere in any position or order.\nExample («ا» & «ب»): «آبتین» or «بابک» is valid, whereas «آرمین» or «بهروز» is rejected!",
            ),
        ),
        Triple(
            GameVariant.TURBO,
            Color(0xFFE07A16) to Icons.Rounded.Bolt,
            tr(
                "حالت توربو (۱ دقیقه‌ای رندوم): تایمر به صورت خودکار روی ۶۰ ثانیه قفل می‌شود و حرف هر دور کاملاً تصادفی انتخاب می‌شود تا سرعت عمل شما محک بخورد!",
                "Turbo (60s Random Blitz): timer locks strictly to 60 seconds and a random letter is drawn each round to test your speed!",
            ),
        ),
        Triple(
            GameVariant.REVERSE,
            Color(0xFF7C3AED) to Icons.Rounded.SwapHoriz,
            tr(
                "حالت وارانه (برعکس‌نویسی): باید کلمات حرف هدف را برعکس تایپ کنید! برنامه در پایان دور کلمه را برمی‌گرداند و بررسی می‌کند آیا با حرف هدف شروع شده است یا نه.\nمثال برای «ع»: به جای «علی» بنویسید «یلع» (حریف بنویسد «نامرآ» برای «آرمان»).",
                "Reverse Mode: type words backwards! At round end the app reverses your input back to verify it.\nExample («ع»): for «علی» type «یلع».",
            ),
        ),
        Triple(
            GameVariant.FINGLISH,
            PersianTeal to Icons.Rounded.Translate,
            tr(
                "حالت فینگلیش (تبدیل به فارسی): تمام پاسخ‌ها را به حروف انگلیسی/فینگلیش بنویسید؛ در پایان دور سیستم فینگلیش را به خط فارسی تبدیل و داوری می‌کند!\nمثال برای «س»: بنویسید sara ← تبدیل به «سارا» | بنویسید shiraz برای «ش» ← «شیراز».",
                "Finglish Mode: type Persian words using Latin letters (e.g., sara, shiraz); at round end the evaluator converts them back to Persian script!",
            ),
        ),
        Triple(
            GameVariant.ENGLISH,
            RoyalGold to Icons.Rounded.Language,
            tr(
                "حالت انگلیسی (تبدیل الفبا): حرف فارسی آن دور به معادل انگلیسی‌اش تبدیل می‌شود (مثل ج ← J، ا ← A، س ← S) و باید کلمات و اسامی واقعی انگلیسی بنویسید.\nمثال برای «ج»: معادل J است ← مثل Jan, John, Jack, Jaguar.",
                "English Mode: the round's Persian letter maps to its English counterpart (ج → J, ا → A, س → S) and you enter English answers.\nExample («ج» → J): Jan, John, Jacket, Japan.",
            ),
        ),
    )

    variantDetails.forEach { (variant, stylePair, desc) ->
        val (accent, icon) = stylePair
        val visibleAccent = cardSurfaceAccent(accent)
        Game3DSurfaceCard(
            cornerRadius = 18.dp,
            borderColor = visibleAccent.copy(alpha = 0.65f),
            contentPadding = 14.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("guide_variant_card_${variant.id}"),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = visibleAccent.copy(alpha = 0.22f),
                            modifier = Modifier.size(34.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(icon, contentDescription = null, tint = visibleAccent, modifier = Modifier.size(18.dp))
                            }
                        }
                        Text(
                            text = variant.title(lang),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = accent,
                    ) {
                        Text(
                            text = variant.badge(lang),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConvertersSection(
    onShowMessage: (String) -> Unit,
    guideTranslateState: GeminiTextAssistUiState = GeminiTextAssistUiState.Idle,
    onTranslateBilingualWithAi: (String, Boolean) -> Unit = { _, _ -> },
    onClearGuideTranslate: () -> Unit = {},
) {
    val clipboard = LocalClipboardManager.current
    val aiBrand = currentAiBrand()

    // 1. Persian <-> Reverse Converter
    var reverseToPersianMode by rememberSaveable { mutableStateOf(false) } // false = Persian -> Reverse, true = Reverse -> Persian
    var reverseInput by rememberSaveable { mutableStateOf("علی") }
    val reverseOutput = remember(reverseInput) { VariantTextHelper.reverseText(reverseInput) }

    val reverseVisibleAccent = cardSurfaceAccent(Color(0xFF7C3AED))
    Game3DSurfaceCard(
        cornerRadius = 20.dp,
        borderColor = reverseVisibleAccent.copy(alpha = 0.7f),
        contentPadding = 14.dp,
        infoTitle = tr("مبدل کلمات فارسی و وارانه", "Reverse Word Converter"),
        infoBody = tr(
            "برای تمرین حالت وارانه، کلمه فارسی را به شکل معکوس یا کلمه برعکس‌شده را به اصل فارسی تبدیل کنید و با ۱ لمس کپی نمایید.",
            "Convert Persian words backwards (or decode reversed answers back to normal Persian) and copy with one tap for Reverse mode practice.",
        ),
        infoTestTag = "guide_reverse_info_btn",
        modifier = Modifier
            .fillMaxWidth()
            .testTag("guide_reverse_converter_card"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(end = 24.dp),
            ) {
                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = reverseVisibleAccent)
                Text(
                    text = tr("مبدل کلمه فارسی ↔ وارانه (برعکس)", "Persian ↔ Reverse Word Converter"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = !reverseToPersianMode,
                    onClick = { reverseToPersianMode = false },
                    label = { Text(tr("فارسی ← وارانه", "Persian → Reverse")) },
                    colors = cardFilterChipColors(reverseVisibleAccent),
                    modifier = Modifier.weight(1f),
                )
                FilterChip(
                    selected = reverseToPersianMode,
                    onClick = { reverseToPersianMode = true },
                    label = { Text(tr("وارانه ← فارسی", "Reverse → Persian")) },
                    colors = cardFilterChipColors(reverseVisibleAccent),
                    modifier = Modifier.weight(1f),
                )
            }

            OutlinedTextField(
                value = reverseInput,
                onValueChange = { reverseInput = it },
                label = {
                    Text(
                        if (!reverseToPersianMode) tr("کلمه فارسی را وارد کنید", "Enter forward word")
                        else tr("کلمه برعکس‌شده را وارد کنید", "Enter reversed word")
                    )
                },
                trailingIcon = {
                    if (reverseInput.isNotEmpty()) {
                        IconButton(onClick = { reverseInput = "" }) {
                            Icon(Icons.Rounded.Clear, contentDescription = tr("پاک کردن", "Clear"))
                        }
                    }
                },
                colors = cardOutlinedTextFieldColors(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reverse_converter_input"),
            )

            // Quick examples
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val samples = if (!reverseToPersianMode) listOf("علی", "شیراز", "قورمه‌سبزی") else listOf("یلع", "زاریش", "دماح")
                samples.forEach { sample ->
                    OutlinedButton(
                        onClick = { reverseInput = sample },
                        shape = RoundedCornerShape(999.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp),
                    ) {
                        Text(sample, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = reverseVisibleAccent.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, reverseVisibleAccent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (!reverseToPersianMode) tr("خروجی وارانه:", "Reversed Output:") else tr("کلمه اصلی فارسی:", "Forward Word:"),
                            style = MaterialTheme.typography.labelSmall,
                            color = reverseVisibleAccent,
                        )
                        Text(
                            text = reverseOutput.ifBlank { "—" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.testTag("reverse_converter_output"),
                        )
                    }
                    if (reverseOutput.isNotBlank()) {
                        val msg = tr("«$reverseOutput» کپی شد", "Copied «$reverseOutput»")
                        IconButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(reverseOutput))
                                onShowMessage(msg)
                            },
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = tr("کپی", "Copy"), tint = reverseVisibleAccent)
                        }
                    }
                }
            }
        }
    }

    // 2. Persian <-> Finglish Converter
    var finglishToPersianMode by rememberSaveable { mutableStateOf(false) } // false = Persian -> Finglish, true = Finglish -> Persian
    var finglishInput by rememberSaveable { mutableStateOf("سارا") }
    val finglishOutput = remember(finglishInput, finglishToPersianMode) {
        if (finglishToPersianMode) {
            VariantTextHelper.finglishToPersianAnyLetter(finglishInput)
        } else {
            VariantTextHelper.persianToFinglish(finglishInput)
        }
    }

    val finglishVisibleAccent = cardSurfaceAccent(PersianTeal)
    Game3DSurfaceCard(
        cornerRadius = 20.dp,
        borderColor = finglishVisibleAccent.copy(alpha = 0.65f),
        contentPadding = 14.dp,
        infoTitle = tr("مبدل آوایی فارسی و فینگلیش", "Persian ↔ Finglish Converter"),
        infoBody = tr(
            "کلمات فینگلیش را دقیقاً به املای فارسی یا کلمات فارسی را به فینگلیش تبدیل کنید تا در حالت فینگلیش سریع‌تر امتیاز بگیرید.",
            "Convert Latin-script Finglish to Persian script or vice versa to practice and check spellings for Finglish rounds.",
        ),
        infoTestTag = "guide_finglish_info_btn",
        modifier = Modifier
            .fillMaxWidth()
            .testTag("guide_finglish_converter_card"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(end = 24.dp),
            ) {
                Icon(Icons.Rounded.Translate, contentDescription = null, tint = finglishVisibleAccent)
                Text(
                    text = tr("مبدل کلمه فارسی ↔ فینگلیش", "Persian ↔ Finglish Converter"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = !finglishToPersianMode,
                    onClick = {
                        finglishToPersianMode = false
                        if (finglishInput.all { it in 'a'..'z' || it in 'A'..'Z' || it == ' ' }) {
                            finglishInput = "سارا"
                        }
                    },
                    label = { Text(tr("فارسی ← فینگلیش", "Persian → Finglish")) },
                    colors = cardFilterChipColors(finglishVisibleAccent),
                    modifier = Modifier.weight(1f),
                )
                FilterChip(
                    selected = finglishToPersianMode,
                    onClick = {
                        finglishToPersianMode = true
                        if (finglishInput.any { it in '\u0600'..'\u06FF' }) {
                            finglishInput = "sara"
                        }
                    },
                    label = { Text(tr("فینگلیش ← فارسی", "Finglish → Persian")) },
                    colors = cardFilterChipColors(finglishVisibleAccent),
                    modifier = Modifier.weight(1f),
                )
            }

            OutlinedTextField(
                value = finglishInput,
                onValueChange = { finglishInput = it },
                label = {
                    Text(
                        if (!finglishToPersianMode) tr("کلمه فارسی را وارد کنید", "Enter Persian word")
                        else tr("کلمه فینگلیش را وارد کنید (مثلاً shiraz)", "Enter Finglish word (e.g. shiraz)")
                    )
                },
                trailingIcon = {
                    if (finglishInput.isNotEmpty()) {
                        IconButton(onClick = { finglishInput = "" }) {
                            Icon(Icons.Rounded.Clear, contentDescription = tr("پاک کردن", "Clear"))
                        }
                    }
                },
                colors = cardOutlinedTextFieldColors(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("finglish_converter_input"),
            )

            // Quick examples
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val samples = if (!finglishToPersianMode) {
                    listOf("سارا", "شیراز", "سیب", "قورمه‌سبزی")
                } else {
                    listOf("sara", "shiraz", "sib", "ghormeh sabzi")
                }
                samples.forEach { sample ->
                    OutlinedButton(
                        onClick = { finglishInput = sample },
                        shape = RoundedCornerShape(999.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp),
                    ) {
                        Text(sample, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = finglishVisibleAccent.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, finglishVisibleAccent.copy(alpha = 0.42f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (!finglishToPersianMode) tr("معادل فینگلیش:", "Finglish Output:") else tr("معادل فارسی:", "Persian Output:"),
                            style = MaterialTheme.typography.labelSmall,
                            color = finglishVisibleAccent,
                        )
                        Text(
                            text = finglishOutput.ifBlank { "—" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.testTag("finglish_converter_output"),
                        )
                    }
                    if (finglishOutput.isNotBlank()) {
                        val msg = tr("«$finglishOutput» کپی شد", "Copied «$finglishOutput»")
                        IconButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(finglishOutput))
                                onShowMessage(msg)
                            },
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = tr("کپی", "Copy"), tint = finglishVisibleAccent)
                        }
                    }
                }
            }
        }
    }

    // 3. Persian <-> English Bilingual Dictionary + AI Fallback Converter
    var bilingualToEnglish by rememberSaveable { mutableStateOf(true) } // true = Persian -> English, false = English -> Persian
    var bilingualInput by rememberSaveable { mutableStateOf("سیب") }
    val localBilingualHit = remember(bilingualInput, bilingualToEnglish) {
        VariantTextHelper.translateLocalBilingual(bilingualInput, toEnglish = bilingualToEnglish)
    }

    val visibleLapis = cardSurfaceAccent(LapisBlue)
    Game3DSurfaceCard(
        cornerRadius = 20.dp,
        borderColor = RoyalGold.copy(alpha = 0.65f),
        contentPadding = 14.dp,
        infoTitle = tr("فرهنگ واژگان دوزبانه + هوش مصنوعی", "Bilingual Dictionary + AI Fallback"),
        infoBody = tr(
            "ابتدا فرهنگ لغت آفلاین برنامه جستجو می‌شود و اگر کلمه موجود نبود، می‌توانید ترجمه دقیق و معادل مناسب را از Gemini یا ChatGPT بگیرید.",
            "Searches the built-in offline Persian⇄English dictionary first, with instant Gemini/ChatGPT AI translation for any word not cached locally.",
        ),
        infoTestTag = "guide_bilingual_info_btn",
        modifier = Modifier
            .fillMaxWidth()
            .testTag("guide_bilingual_converter_card"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(end = 24.dp),
            ) {
                Icon(Icons.Rounded.Language, contentDescription = null, tint = RoyalGold)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("مبدل دوزبانه فارسی ⇄ انگلیسی", "Persian ⇄ English Dictionary & AI"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = tr(
                            "جستجو در فرهنگ واژگان محلی برنامه + ترجمه هوشمند با $aiBrand در صورت نبودن",
                            "Instant local dictionary lookup + $aiBrand AI fallback when not found",
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = bilingualToEnglish,
                    onClick = {
                        bilingualToEnglish = true
                        onClearGuideTranslate()
                        if (bilingualInput.all { it in 'a'..'z' || it in 'A'..'Z' || it == ' ' }) {
                            bilingualInput = "سیب"
                        }
                    },
                    label = { Text(tr("فارسی ← انگلیسی", "Persian → English")) },
                    colors = cardFilterChipColors(RoyalGold),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bilingual_mode_fa_to_en"),
                )
                FilterChip(
                    selected = !bilingualToEnglish,
                    onClick = {
                        bilingualToEnglish = false
                        onClearGuideTranslate()
                        if (bilingualInput.any { it in '\u0600'..'\u06FF' }) {
                            bilingualInput = "Apple"
                        }
                    },
                    label = { Text(tr("انگلیسی ← فارسی", "English → Persian")) },
                    colors = cardFilterChipColors(RoyalGold),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bilingual_mode_en_to_fa"),
                )
            }

            OutlinedTextField(
                value = bilingualInput,
                onValueChange = {
                    bilingualInput = it
                    if (guideTranslateState !is GeminiTextAssistUiState.Idle) {
                        onClearGuideTranslate()
                    }
                },
                label = {
                    Text(
                        if (bilingualToEnglish) tr("کلمه فارسی را بنویسید", "Enter Persian word")
                        else tr("کلمه انگلیسی را بنویسید", "Enter English word")
                    )
                },
                trailingIcon = {
                    if (bilingualInput.isNotEmpty()) {
                        IconButton(onClick = {
                            bilingualInput = ""
                            onClearGuideTranslate()
                        }) {
                            Icon(Icons.Rounded.Clear, contentDescription = tr("پاک کردن", "Clear"))
                        }
                    }
                },
                colors = cardOutlinedTextFieldColors(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bilingual_converter_input"),
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val samples = if (bilingualToEnglish) {
                    listOf("سیب", "شیر", "شیراز", "ایران")
                } else {
                    listOf("Apple", "Lion", "Tehran", "Rose")
                }
                samples.forEach { sample ->
                    OutlinedButton(
                        onClick = {
                            bilingualInput = sample
                            onClearGuideTranslate()
                        },
                        shape = RoundedCornerShape(999.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp),
                    ) {
                        Text(sample, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            val aiBusy = guideTranslateState is GeminiTextAssistUiState.Loading ||
                guideTranslateState is GeminiTextAssistUiState.Streaming
            val aiResultText = when (guideTranslateState) {
                is GeminiTextAssistUiState.Success -> guideTranslateState.text
                is GeminiTextAssistUiState.Streaming -> guideTranslateState.text
                else -> null
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = RoyalGold.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.48f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (localBilingualHit != null) {
                                    tr("معنی در دیتابیس محلی:", "Local Dictionary Match:")
                                } else if (aiResultText != null) {
                                    tr("ترجمه هوش مصنوعی $aiBrand:", "$aiBrand AI Translation:")
                                } else {
                                    tr("در دیتابیس محلی یافت نشد", "Not in local dictionary")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = visibleLapis,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = localBilingualHit ?: aiResultText ?: if (bilingualInput.isBlank()) "—" else tr(
                                    "برای ترجمه دقیق دکمه هوش مصنوعی زیر را بزنید",
                                    "Tap AI Translate below for instant lookup",
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.testTag("bilingual_converter_output"),
                            )
                        }
                        val copyCandidate = localBilingualHit ?: aiResultText
                        if (!copyCandidate.isNullOrBlank()) {
                            val copiedMsg = tr("«$copyCandidate» کپی شد", "Copied «$copyCandidate»")
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(copyCandidate))
                                    onShowMessage(copiedMsg)
                                },
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = tr("کپی", "Copy"), tint = visibleLapis)
                            }
                        }
                    }

                    if (guideTranslateState is GeminiTextAssistUiState.Error) {
                        Text(
                            text = guideTranslateState.message,
                            style = MaterialTheme.typography.labelSmall,
                            color = cardSurfaceAccent(ScoreZeroRed),
                        )
                    }

                    Button(
                        onClick = { onTranslateBilingualWithAi(bilingualInput, bilingualToEnglish) },
                        enabled = bilingualInput.isNotBlank() && !aiBusy,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = CarvedWoodInk),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bilingual_ai_translate_button"),
                    ) {
                        if (aiBusy) {
                            CircularProgressIndicator(strokeWidth = 2.dp, color = CarvedWoodInk, modifier = Modifier.size(16.dp))
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tr("ترجمه با هوش مصنوعی ($aiBrand)", "Translate with AI ($aiBrand)"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideStepCard(
    stepNumber: Int,
    title: String,
    description: String,
    icon: ImageVector,
) {
    Game3DSurfaceCard(
        cornerRadius = 18.dp,
        borderColor = RoyalGold.copy(alpha = 0.55f),
        contentPadding = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Surface(
                shape = CircleShape,
                color = CarvedWoodTop,
                border = BorderStroke(1.5.dp, CarvedWoodLip),
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = formatNum(stepNumber),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = CarvedWoodInk,
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ScoreRuleCard(
    points: String,
    title: String,
    explanation: String,
    example: String,
    bgColor: Color,
    accentColor: Color,
    icon: ImageVector,
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = accentColor,
                ) {
                    Text(
                        text = points,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Text(
                text = explanation,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF1F2937),
            )
            Text(
                text = example,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = accentColor,
            )
        }
    }
}
