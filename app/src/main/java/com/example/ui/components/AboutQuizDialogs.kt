package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.AppLanguage
import com.example.model.PromoCodeRedeemResult
import com.example.model.PromoCodeRedeemStatus
import com.example.ui.localization.formatNum
import com.example.ui.localization.tr
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldTop
import com.example.ui.theme.ScoreTenGreen
import com.example.ui.theme.ScoreZeroRed

private val QuizBannerGoldTop = Color(0xFFFFD54F)
private val QuizBannerGoldBottom = Color(0xFFF59E0B)
private val QuizBannerBrownLip = Color(0xFF78350F)
private val QuizGreenTop = Color(0xFF45D234)
private val QuizGreenBottom = Color(0xFF239E15)
private val QuizGreenLip = Color(0xFF14680A)

private data class QuizSubItem(
    val titleFa: String,
    val titleEn: String,
    val detailFa: String,
    val detailEn: String,
)

private data class QuizCategoryGroup(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val subtitleFa: String,
    val subtitleEn: String,
    val icon: ImageVector,
    val badgeBg: Color,
    val items: List<QuizSubItem>,
)

@Composable
fun AboutQuizQuickActionsGrid(
    language: AppLanguage,
    onOpenRules: () -> Unit,
    onOpenGiftCode: () -> Unit,
    onOpenFaq: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        QuizActionMenuTile(
            title = tr(language, "قوانین و مقررات", "Rules & Regulations"),
            subtitle = tr(
                language,
                "محصول، کلمات و داوری، انرژی و امتیازات بازی",
                "Product rights, word judging, energy & fair play rules",
            ),
            icon = Icons.Rounded.Gavel,
            badgeBg = Color(0xFFF59E0B),
            testTagName = "about_rules_button",
            infoTitle = tr(language, "راهنمای قوانین و مقررات", "Rules & Regulations Guide"),
            infoBody = tr(
                language,
                "در این بخش قوانین رسمی بازی، حقوق نسخه اصلی، ضوابط داوری کلمات و نحوه استفاده منصفانه از انرژی و امتیازات به صورت دسته‌بندی‌شده توضیح داده شده است.",
                "View official fair-play policies, copyright & authentic build rules, word judging guidelines, and how energy & scoring limits work.",
            ),
            infoHighlights = listOf(
                tr(language, "شامل ۴ بخش محصول، داوری، انرژی و تقلب", "Covers Product, Judging, Energy & Anti-Cheat"),
                tr(language, "مشاهده با لمس همین کادر", "Tap anywhere on the card to open"),
            ),
            onClick = onOpenRules,
        )
        QuizActionMenuTile(
            title = tr(language, "کد جایزه", "Gift Code"),
            subtitle = tr(
                language,
                "کد هدیه خود را وارد کنید و قهوه، قلب و امتیاز سطح بگیرید",
                "Enter your promo code to claim Coffee, Hearts & Level XP",
            ),
            icon = Icons.Rounded.CardGiftcard,
            badgeBg = Color(0xFF22C55E),
            testTagName = "about_gift_code_button",
            infoTitle = tr(language, "راهنمای کد جایزه", "Gift Code Guide"),
            infoBody = tr(
                language,
                "با لمس این بخش می‌توانید کدهای هدیه ویژه (مانند کد شروع new) را وارد کنید تا انرژی قهوه ☕، قلب ❤️ و امتیاز لول‌آپ ⭐ رایگان دریافت نمایید.",
                "Open this card to redeem official promo codes (such as starter code 'new') for instant Coffee Energy ☕, Hearts ❤️, and Level-Up XP ⭐.",
            ),
            infoHighlights = listOf(
                tr(language, "هر کد جایزه یک‌بار روی پروفایل فعال می‌شود", "Each promo code is single-use per profile"),
                tr(language, "با لول‌آپ نوار قهوه تا ۱۰ پر می‌شود", "Leveling up automatically refills Coffee to 10"),
            ),
            onClick = onOpenGiftCode,
        )
        QuizActionMenuTile(
            title = tr(language, "سوالات متداول", "FAQ"),
            subtitle = tr(
                language,
                "پاسخ سریع درباره انرژی قهوه، لول‌آپ، هوش مصنوعی و آنلاین",
                "Quick answers on Coffee Energy, Level-Up, AI & Online modes",
            ),
            icon = Icons.AutoMirrored.Rounded.HelpOutline,
            badgeBg = Color(0xFFEC4899),
            testTagName = "about_faq_button",
            infoTitle = tr(language, "راهنمای سوالات متداول", "FAQ Guide"),
            infoBody = tr(
                language,
                "پاسخ سریع و دسته‌بندی‌شده به پرسش‌های پرتکرار کاربران درباره بازیابی انرژی قهوه، لول‌آپ، تنظیمات صدای هوش مصنوعی، VPN و حساب کاربری.",
                "Browse categorized answers for common questions about Coffee recovery, Level-Up XP, Cloud AI TTS speed & gender, VPN, and 2FA login.",
            ),
            infoHighlights = listOf(
                tr(language, "۴ دسته‌بندی موضوعی با پرسش و پاسخ بازشونده", "4 expandable Q&A categories"),
                tr(language, "پوشش تمام بخش‌های آنلاین و آفلاین", "Covers offline, online & Cloud AI basics"),
            ),
            onClick = onOpenFaq,
        )
    }
}

@Composable
private fun QuizActionMenuTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeBg: Color,
    testTagName: String,
    infoTitle: String,
    infoBody: String,
    infoHighlights: List<String>,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val visibleAccent = cardSurfaceAccent(badgeBg)
    Game3DSurfaceCard(
        cornerRadius = 20.dp,
        lipHeight = 3.5.dp,
        contentPadding = 8.dp,
        borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.42f),
        lipColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
        infoTitle = infoTitle,
        infoBody = infoBody,
        infoHighlights = infoHighlights,
        infoTestTag = "${testTagName}_info_btn",
        modifier = Modifier.fillMaxWidth(),
    ) {
        Surface(
            onClick = onClick,
            interactionSource = interaction,
            shape = RoundedCornerShape(14.dp),
            color = Color.Transparent,
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .bouncyPressScale(interaction, pressedScale = 0.98f)
                .testTag(testTagName),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, top = 8.dp, bottom = 8.dp, end = 24.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = visibleAccent.copy(alpha = 0.18f),
                    border = BorderStroke(1.2.dp, visibleAccent.copy(alpha = 0.45f)),
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = visibleAccent,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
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
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = null,
                    tint = visibleAccent,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@Composable
fun QuizStyleRulesDialog(
    language: AppLanguage,
    onDismiss: () -> Unit,
) {
    val groups = remember {
        listOf(
            QuizCategoryGroup(
                id = "product",
                titleFa = "محصول",
                titleEn = "Product & Rights",
                subtitleFa = "حقوق، کپی، نسخه غیررسمی، تقلب",
                subtitleEn = "Copyright, authentic builds & anti-cheat",
                icon = Icons.Rounded.Verified,
                badgeBg = Color(0xFFF59E0B),
                items = listOf(
                    QuizSubItem(
                        titleFa = "حقوق اثر و نسخه رسمی",
                        titleEn = "Official App Rights",
                        detailFa = "کلیه حقوق طراحی، موتور داوری و بانک کلمات متعلق به «دفترچه اسم فامیل» (علی امراللهی) است. نسخه معتبر را فقط از گوگل‌پلی، کافه‌بازار یا گیت‌هاب رسمی دریافت کنید.",
                        detailEn = "All designs, word banks, and judging logic belong to Esm Famil Notebook by Ali Amrollahi. Download only from Google Play, Cafe Bazaar, or official GitHub.",
                    ),
                    QuizSubItem(
                        titleFa = "عدم تقلب در رقابت آنلاین و گروهی",
                        titleEn = "Fair Play in Multiplayer",
                        detailFa = "در رقابت‌های آنلاین ابری و چالش روزانه جهانی، هرگونه دستکاری امتیاز یا ارسال خودکار غیرمجاز موجب باطل شدن امتیاز آن مسابقه می‌شود.",
                        detailEn = "In Cloud Online matches and the Daily Global Challenge, automated submissions or score tampering invalidate match points.",
                    ),
                    QuizSubItem(
                        titleFa = "بروزرسانی کم‌حجم و اصالت بسته",
                        titleEn = "Delta Updates & App Integrity",
                        detailFa = "در بروزرسانی‌های گوگل‌پلی تنها پچ تغییرات دریافت می‌شود تا حجم اینترنت کاربر حفظ شود و نسخه شما کاملاً امن باقی بماند.",
                        detailEn = "Play Store delta updates download only changed patches so you save mobile data and stay protected.",
                    ),
                ),
            ),
            QuizCategoryGroup(
                id = "content",
                titleFa = "محتوا و کلمات",
                titleEn = "Words & AI Judging",
                subtitleFa = "حقوق محتوا، داوری هوشمند، اشتراک‌گذاری",
                subtitleEn = "Valid words, AI referee & scoring rules",
                icon = Icons.Rounded.Psychology,
                badgeBg = Color(0xFF10B981),
                items = listOf(
                    QuizSubItem(
                        titleFa = "قانون ۱۰ و ۵ امتیاز اسم فامیل",
                        titleEn = "10 & 5 Point Scoring",
                        detailFa = "کلمه صحیح و منحصربه‌فرد ۱۰ امتیاز، کلمه صحیح مشترک با حریف ۵ امتیاز، و کلمه خالی یا نامعتبر ۰ امتیاز دارد.",
                        detailEn = "A unique valid word scores 10 points, a shared valid word scores 5 points, and blank or invalid answers score 0.",
                    ),
                    QuizSubItem(
                        titleFa = "داوری هوشمند جمنای / چت‌جی‌پی‌تی",
                        titleEn = "AI Smart Referee",
                        detailFa = "در پایان دور می‌توانید از داور هوش مصنوعی کمک بگیرید تا کلمات جدید یا ترکیبی را بررسی و تأیید کند.",
                        detailEn = "After any round you can ask the AI Referee to verify creative or compound words accurately.",
                    ),
                    QuizSubItem(
                        titleFa = "حالت‌های ویژه (چلنجر، هیبرید، فینگلیش)",
                        titleEn = "Special Variants",
                        detailFa = "در حالت چلنجر کلمه باید هر دو حرف هدف را داشته باشد، در حالت فینگلیش کلمات انگلیسی به فارسی تبدیل می‌شوند و در وارانه برعکس نوشته می‌شوند.",
                        detailEn = "Challenger requires both letters anywhere, Finglish transliterates Latin input to Persian, and Reverse expects reversed spelling.",
                    ),
                ),
            ),
            QuizCategoryGroup(
                id = "limits",
                titleFa = "محدودیت‌ها در بازی",
                titleEn = "Limits, Energy & Rewards",
                subtitleFa = "انرژی قهوه، قلب، لول‌آپ، کد جایزه",
                subtitleEn = "Coffee energy, hearts, level-up & gift codes",
                icon = Icons.Rounded.Lock,
                badgeBg = Color(0xFFEC4899),
                items = listOf(
                    QuizSubItem(
                        titleFa = "انرژی قهوه و بازیابی خودکار",
                        titleEn = "Coffee Energy & Auto-Recovery",
                        detailFa = "شروع هر مسابقه ۱ واحد از ۱۰ انرژی قهوه مصرف می‌کند. انرژی با تایمر تدریجی (۱ تا ۱۹ دقیقه) یا نیمه‌شب محلی بازیابی می‌شود.",
                        detailEn = "Each match uses 1 of 10 Coffee Energy. Energy regenerates progressively over time or resets at local midnight.",
                    ),
                    QuizSubItem(
                        titleFa = "شارژ کامل ۱۰ قهوه با لول‌آپ",
                        titleEn = "Level-Up Refills Energy to 10",
                        detailFa = "هر بار که به سطح جدید صعود کنید (چه از طریق مسابقه و چه از طریق امتیاز کد جایزه)، نوار انرژی قهوه فوراً به ۱۰ تا پر می‌شود!",
                        detailEn = "Whenever you reach a higher player level—from matches or promo code XP—your Coffee Energy bar automatically refills to 10!",
                    ),
                    QuizSubItem(
                        titleFa = "قوانین کد جایزه و قلب‌ها",
                        titleEn = "Gift Codes & Hearts",
                        detailFa = "هر کد جایزه برای هر حساب یک‌بار قابل فعال‌سازی است و بلافاصله قهوه، قلب و امتیاز سطح آن به پروفایل شما اضافه می‌شود.",
                        detailEn = "Each promo code is redeemable once per account and immediately credits Coffee Energy, Hearts, and Level XP.",
                    ),
                ),
            ),
        )
    }

    var expandedGroupId by rememberSaveable { mutableStateOf("limits") }
    var expandedItemKey by rememberSaveable { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        QuizDialogShell(
            headerTitle = tr(language, "قوانین و مقررات", "Rules & Regulations"),
            bannerTitle = tr(language, "قوانین و مقررات", "Rules & Regulations"),
            infoTitle = tr(language, "درباره صفحه قوانین و مقررات", "About Rules & Regulations"),
            infoBody = tr(
                language,
                "روی هر دسته بزنید تا بندهای زیرمجموعه باز شوند و با لمس هر سوال جزئیات کامل قانون را بخوانید.",
                "Tap any category card to expand its rule items, then tap each item to read the full policy.",
            ),
            onDismiss = onDismiss,
            dialogTestTag = "rules_dialog",
        ) {
            groups.forEach { group ->
                QuizExpandableBlueCategory(
                    group = group,
                    language = language,
                    expanded = expandedGroupId == group.id,
                    onToggleGroup = {
                        expandedGroupId = if (expandedGroupId == group.id) "" else group.id
                    },
                    expandedItemKey = expandedItemKey,
                    onToggleItem = { key ->
                        expandedItemKey = if (expandedItemKey == key) null else key
                    },
                )
            }
        }
    }
}

@Composable
fun QuizStyleFaqDialog(
    language: AppLanguage,
    onDismiss: () -> Unit,
) {
    val groups = remember {
        listOf(
            QuizCategoryGroup(
                id = "faq_energy",
                titleFa = "انرژی قهوه، قلب و سکه",
                titleEn = "Energy, Hearts & Coins",
                subtitleFa = "چطور انرژی و سکه بگیریم و لول‌آپ کنیم؟",
                subtitleEn = "How to refill Coffee Energy, earn Coins & level up",
                icon = Icons.Rounded.LocalCafe,
                badgeBg = Color(0xFFF59E0B),
                items = listOf(
                    QuizSubItem(
                        titleFa = "چطور وقتی قهوه تمام شد دوباره بازی کنم؟",
                        titleEn = "How do I recharge Coffee Energy when empty?",
                        detailFa = "می‌توانید چند دقیقه صبر کنید تا طبق تایمر برگردد، با ۱۰ سکه یک قهوه بخرید، با ۱۰۰ سکه نوشابه انرژی‌زا بگیرید (نوار نارنجی ۱۵ تایی)، یا از بخش «کد جایزه» هدیه بگیرید.",
                        detailEn = "Wait for the auto-recovery timer, spend 10 coins for +1 Coffee, spend 100 coins for a 15-bar orange Energy Drink, or redeem a Gift Code.",
                    ),
                    QuizSubItem(
                        titleFa = "لول‌آپ چطور حساب می‌شود؟",
                        titleEn = "How does Level-Up work?",
                        detailFa = "با برد (۵۰ XP)، مساوی (۲۵ XP)، باخت (۱۰ XP) و یا کدهای جایزه امتیاز سطح می‌گیرید. رسیدن به سطح بعدی نوار قهوه شما را خودکار تا ۱۰ پر می‌کند.",
                        detailEn = "You earn Level XP from Wins (+50), Draws (+25), Losses (+10), and Gift Codes. Leveling up refills Coffee Energy to 10.",
                    ),
                ),
            ),
            QuizCategoryGroup(
                id = "faq_promo",
                titleFa = "کد جایزه و هدایا",
                titleEn = "Gift Codes & Rewards",
                subtitleFa = "نحوه وارد کردن کد و هدیه کد new",
                subtitleEn = "How to redeem codes & starter pack",
                icon = Icons.Rounded.CardGiftcard,
                badgeBg = Color(0xFF22C55E),
                items = listOf(
                    QuizSubItem(
                        titleFa = "جایزه کد هدیه new چیست؟",
                        titleEn = "What does code \"new\" give?",
                        detailFa = "با وارد کردن کد «new» در بخش کد جایزه، ۱۰ انرژی قهوه ☕، ۱۰ قلب ❤️ و ۱۰۰ امتیاز برای لول‌آپ ⭐ دریافت می‌کنید و سطح شما فوراً بالا می‌رود.",
                        detailEn = "Redeeming \"new\" grants +10 Coffee Energy, +10 Hearts, and +100 Level-Up XP immediately.",
                    ),
                    QuizSubItem(
                        titleFa = "چرا کد برای بار دوم کار نمی‌کند؟",
                        titleEn = "Why can't I reuse a promo code?",
                        detailFa = "هر کد جایزه یک‌بار مصرف است و پس از فعال‌سازی روی پروفایل شما ذخیره می‌شود.",
                        detailEn = "Each promo code is single-use per profile and persists automatically after claiming.",
                    ),
                ),
            ),
            QuizCategoryGroup(
                id = "faq_ai_voice",
                titleFa = "هوش مصنوعی و خواندن صوتی (TTS)",
                titleEn = "AI & Voice Reading (TTS)",
                subtitleFa = "متن کامل، صدای بانو/آقا، VPN، مدل‌ها",
                subtitleEn = "Full text reading, female voice, speed & VPN",
                icon = Icons.Rounded.AutoAwesome,
                badgeBg = Color(0xFF0EA5E9),
                items = listOf(
                    QuizSubItem(
                        titleFa = "چطور سرعت خواندن و صدای زن را تنظیم کنم؟",
                        titleEn = "How do I change AI voice gender and speed?",
                        detailFa = "به بخش تنظیمات > استودیو هوش مصنوعی بروید. آنجا می‌توانید گوینده بانو یا آقا، سرعت خواندن (۰.۶x تا ۲.۰x) و مکث بین خط‌ها را تنظیم کنید.",
                        detailEn = "Open Settings > AI Studio to choose Female/Male voice, reading speed (0.6x–2.0x), and pauses between lines.",
                    ),
                    QuizSubItem(
                        titleFa = "برای استفاده از هوش مصنوعی اینترنت یا VPN لازم است؟",
                        titleEn = "Does cloud AI require VPN in Iran?",
                        detailFa = "بازی آفلاین، تقلب و داوری محلی کاملاً بدون اینترنت هستند؛ اما بخش آنلاین و مدل‌های ابری در ایران ممکن است نیازمند اتصال پایدار یا VPN باشند.",
                        detailEn = "Offline AI bots and word banks work without internet; cloud rooms and online LLM features may require VPN depending on region.",
                    ),
                ),
            ),
            QuizCategoryGroup(
                id = "faq_account",
                titleFa = "حساب کاربری، ورود با گوگل و امنیت",
                titleEn = "Account, Google Sign-In & 2FA",
                subtitleFa = "خوشامدگویی هوشمند و تایید دومرحله‌ای",
                subtitleEn = "Smart welcome greeting & two-factor sign-in",
                icon = Icons.Rounded.Security,
                badgeBg = Color(0xFF8B5CF6),
                items = listOf(
                    QuizSubItem(
                        titleFa = "برنامه چطور اسم انگلیسی مرا فارسی می‌خواند؟",
                        titleEn = "How does smart welcome convert English names?",
                        detailFa = "برنامه مخفف‌هایی مثل Eng، Dr و Dev را به «مهندس»، «دکتر» و «توسعه‌دهنده» و نام فینگلیش را به فارسی تبدیل کرده و با احترام خوشامد می‌گوید.",
                        detailEn = "The welcome engine translates titles like Eng/Dr/Dev and Finglish names into natural Persian greetings.",
                    ),
                ),
            ),
        )
    }

    var expandedGroupId by rememberSaveable { mutableStateOf("faq_energy") }
    var expandedItemKey by rememberSaveable { mutableStateOf<String?>("faq_energy_0") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        QuizDialogShell(
            headerTitle = tr(language, "سوالات متداول", "FAQ"),
            bannerTitle = tr(language, "سوالات متداول", "Frequently Asked Questions"),
            infoTitle = tr(language, "راهنمای بخش سوالات متداول", "About FAQ"),
            infoBody = tr(
                language,
                "این بخش پاسخ فوری سوالات رایج درباره انرژی قهوه، لول‌آپ، کدهای جایزه، هوش مصنوعی و حساب کاربری را نمایش می‌دهد.",
                "Quick answers for common questions about Coffee Energy, Level-Up XP, Gift Codes, Cloud AI, and account security.",
            ),
            onDismiss = onDismiss,
            dialogTestTag = "faq_dialog",
        ) {
            groups.forEach { group ->
                QuizExpandableBlueCategory(
                    group = group,
                    language = language,
                    expanded = expandedGroupId == group.id,
                    onToggleGroup = {
                        expandedGroupId = if (expandedGroupId == group.id) "" else group.id
                    },
                    expandedItemKey = expandedItemKey,
                    onToggleItem = { key ->
                        expandedItemKey = if (expandedItemKey == key) null else key
                    },
                )
            }
        }
    }
}

@Composable
fun QuizStylePromoGiftDialog(
    language: AppLanguage,
    redeemedPromoCodes: Set<String>,
    promoRedeemState: PromoCodeRedeemResult?,
    onRedeemPromoCode: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var codeInput by rememberSaveable { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    fun submitCode() {
        keyboardController?.hide()
        onRedeemPromoCode(codeInput)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        QuizDialogShell(
            headerTitle = tr(language, "دریافت جایزه", "Redeem Gift"),
            bannerTitle = tr(language, "وارد کردن کد جایزه", "Enter Gift Code"),
            infoTitle = tr(language, "راهنمای کد جایزه", "About Gift Codes"),
            infoBody = tr(
                language,
                "کد جایزه را به حروف لاتین بنویسید و دکمه سبز دریافت جایزه را بزنید تا سکه، قهوه، قلب یا XP لول‌آپ به حساب شما اضافه شود.",
                "Enter a valid promo code and tap Redeem Gift to add Coffee Energy, Hearts, or Level-Up XP to your profile.",
            ),
            onDismiss = onDismiss,
            dialogTestTag = "promo_code_dialog",
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { codeInput = it },
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = tr(language, "کد جایزه را وارد کنید", "Enter gift code"),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    },
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    ),
                    shape = RoundedCornerShape(16.dp),
                    colors = cardOutlinedTextFieldColors(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submitCode() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("promo_code_input"),
                )
            }

            // Bright Emerald Green 3D "دریافت جایزه" button matching Screenshot #2
            val btnInteraction = remember { MutableInteractionSource() }
            val btnLip = 5.dp
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = btnLip)
                    .bouncyPressScale(btnInteraction, pressedScale = 0.96f),
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(y = btnLip)
                        .clip(RoundedCornerShape(16.dp))
                        .background(QuizGreenLip),
                )
                Surface(
                    onClick = ::submitCode,
                    interactionSource = btnInteraction,
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.5.dp, Color(0xFFA7F3D0)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("promo_code_submit_button"),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(QuizGreenTop, QuizGreenBottom)))
                            .padding(vertical = 13.dp),
                    ) {
                        Text(
                            text = tr(language, "دریافت جایزه", "Redeem Gift"),
                            style = MaterialTheme.typography.titleMedium.copy(
                                shadow = Shadow(color = Color.Black.copy(alpha = 0.35f), offset = Offset(0f, 2f), blurRadius = 3f),
                            ),
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                        )
                    }
                }
            }

            // Live feedback banner after submitting a promo code
            if (promoRedeemState != null) {
                val isSuccess = promoRedeemState.status == PromoCodeRedeemStatus.SUCCESS
                val isWarn = promoRedeemState.status == PromoCodeRedeemStatus.ALREADY_REDEEMED ||
                    promoRedeemState.status == PromoCodeRedeemStatus.EMPTY_CODE
                val bannerBorder = when {
                    isSuccess -> ScoreTenGreen
                    isWarn -> RoyalGold
                    else -> ScoreZeroRed
                }
                val visibleBannerBorder = cardSurfaceAccent(bannerBorder)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = cardInnerSurfaceColor(bannerBorder, 0.22f),
                    border = BorderStroke(1.5.dp, visibleBannerBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("promo_code_result_banner"),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = if (isSuccess) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = bannerBorder,
                            )
                            Text(
                                text = when (promoRedeemState.status) {
                                    PromoCodeRedeemStatus.SUCCESS -> tr(
                                        language,
                                        "تبریک! هدیه شما با موفقیت واریز شد 🎉",
                                        "Success! Your gift rewards have been added 🎉",
                                    )
                                    PromoCodeRedeemStatus.ALREADY_REDEEMED -> tr(
                                        language,
                                        "این کد جایزه قبلاً استفاده شده است.",
                                        "You have already claimed this gift code.",
                                    )
                                    PromoCodeRedeemStatus.EMPTY_CODE -> tr(
                                        language,
                                        "لطفاً ابتدا یک کد جایزه بنویسید.",
                                        "Please enter a gift code first.",
                                    )
                                    PromoCodeRedeemStatus.INVALID_CODE -> tr(
                                        language,
                                        "کد واردشده معتبر نیست.",
                                        "The entered gift code is invalid.",
                                    )
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = visibleBannerBorder,
                            )
                        }
                        if (isSuccess && promoRedeemState.reward != null) {
                            val r = promoRedeemState.reward
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                if (r.coffeeEnergy > 0) {
                                    PromoRewardChip(
                                        icon = Icons.Rounded.LocalCafe,
                                        text = "+${formatNum(r.coffeeEnergy)} ☕",
                                        color = cardSurfaceAccent(Color(0xFFC08457)),
                                    )
                                }
                                if (r.hearts > 0) {
                                    PromoRewardChip(
                                        icon = Icons.Rounded.Favorite,
                                        text = "+${formatNum(r.hearts)} ❤️",
                                        color = cardSurfaceAccent(Color(0xFFFB7185)),
                                    )
                                }
                                if (r.levelUpXp > 0) {
                                    PromoRewardChip(
                                        icon = Icons.Rounded.Star,
                                        text = "+${formatNum(r.levelUpXp)} XP",
                                        color = RoyalGoldTop,
                                    )
                                }
                            }
                            if (promoRedeemState.leveledUp) {
                                Text(
                                    text = tr(
                                        language,
                                        "⭐ ارتقا به سطح ${formatNum(promoRedeemState.newLevel)}! نوار قهوه روی ۱۰ شارژ شد.",
                                        "⭐ Leveled up to Lv.${formatNum(promoRedeemState.newLevel)}! Coffee bar refilled to 10.",
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = visibleBannerBorder,
                                )
                            }
                        }
                    }
                }
            }

            // Glossy 3D Gift Box artwork matching Screenshot #2
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF1565C0),
                border = BorderStroke(2.dp, Color.White.copy(alpha = 0.75f)),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .testTag("promo_gift_box_image"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(id = R.drawable.img_promo_gift_box),
                        contentDescription = tr(language, "جعبه کادو جایزه", "Gift Box Reward Artwork"),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFF0A2E5C).copy(alpha = 0.82f),
                        border = BorderStroke(1.dp, RoyalGoldTop.copy(alpha = 0.8f)),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp),
                    ) {
                        Text(
                            text = if (redeemedPromoCodes.isNotEmpty()) {
                                tr(
                                    language,
                                    "تعداد کدهای دریافت‌شده: ${formatNum(redeemedPromoCodes.size)} • کدهای بیشتر به‌زودی!",
                                    "Claimed codes: ${formatNum(redeemedPromoCodes.size)} • More codes coming soon!",
                                )
                            } else {
                                tr(
                                    language,
                                    "کدهای هدیه ویژه را وارد کنید و جایزه بگیرید!",
                                    "Enter special gift codes to unlock bonus packs!",
                                )
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = RoyalGoldTop,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PromoRewardChip(
    icon: ImageVector,
    text: String,
    color: Color,
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = color,
            )
        }
    }
}

@Composable
private fun QuizDialogShell(
    headerTitle: String,
    bannerTitle: String,
    infoTitle: String,
    infoBody: String,
    onDismiss: () -> Unit,
    dialogTestTag: String,
    content: @Composable () -> Unit,
) {
    Game3DSurfaceCard(
        cornerRadius = 26.dp,
        lipHeight = 4.dp,
        contentPadding = 0.dp,
        borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
        modifier = Modifier
            .fillMaxWidth(0.94f)
            .widthIn(max = 560.dp)
            .testTag(dialogTestTag),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Theme-matched Header Bar matching the rest of the app cards
            Surface(
                color = cardInnerSurfaceColor(MaterialTheme.colorScheme.primary, 0.24f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Surface(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        color = cardInnerSurfaceColor(MaterialTheme.colorScheme.primary, 0.22f),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("${dialogTestTag}_back_btn"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                    Text(
                        text = headerTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    SectionInfoBadgeButton(
                        infoTitle = infoTitle,
                        infoBody = infoBody,
                        testTagName = "${dialogTestTag}_info_btn",
                        badgeSize = 26.dp,
                    )
                }
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val markColor = Color(0xFF60A5FA).copy(alpha = 0.09f)
                    drawCircle(markColor, radius = 36.dp.toPx(), center = Offset(size.width * 0.14f, 44.dp.toPx()))
                    drawCircle(markColor, radius = 26.dp.toPx(), center = Offset(size.width * 0.86f, 68.dp.toPx()))
                    drawCircle(markColor, radius = 42.dp.toPx(), center = Offset(size.width * 0.88f, size.height * 0.68f))
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                ) {
                    QuizGoldBannerTitle(title = bannerTitle)
                    content()
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
    }
}

@Composable
private fun QuizGoldBannerTitle(title: String) {
    val lip = 3.5.dp
    Box(modifier = Modifier.padding(bottom = lip)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = lip)
                .clip(RoundedCornerShape(18.dp))
                .background(QuizBannerBrownLip),
        )
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.Transparent,
            border = BorderStroke(2.2.dp, Color.White),
            shadowElevation = 4.dp,
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .background(Brush.verticalGradient(listOf(QuizBannerGoldTop, QuizBannerGoldBottom)))
                    .padding(horizontal = 22.dp, vertical = 8.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        shadow = Shadow(color = QuizBannerBrownLip, offset = Offset(0f, 2f), blurRadius = 2f),
                    ),
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun QuizExpandableBlueCategory(
    group: QuizCategoryGroup,
    language: AppLanguage,
    expanded: Boolean,
    onToggleGroup: () -> Unit,
    expandedItemKey: String?,
    onToggleItem: (String) -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val visibleAccent = cardSurfaceAccent(group.badgeBg)
    Column(modifier = Modifier.fillMaxWidth()) {
        Game3DSurfaceCard(
            cornerRadius = 20.dp,
            lipHeight = 3.5.dp,
            contentPadding = 8.dp,
            borderColor = if (expanded) group.badgeBg.copy(alpha = 0.68f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.42f),
            lipColor = if (expanded) group.badgeBg.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
            infoTitle = tr(language, group.titleFa, group.titleEn),
            infoBody = tr(language, group.subtitleFa, group.subtitleEn),
            infoHighlights = group.items.take(3).map { tr(language, it.titleFa, it.titleEn) },
            infoTestTag = "quiz_group_${group.id}_info_btn",
            modifier = Modifier.fillMaxWidth(),
        ) {
            Surface(
                onClick = onToggleGroup,
                interactionSource = interaction,
                shape = RoundedCornerShape(14.dp),
                color = if (expanded) cardInnerSurfaceColor(visibleAccent, 0.14f) else Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .bouncyPressScale(interaction, pressedScale = 0.98f)
                    .testTag("quiz_group_${group.id}"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, top = 8.dp, bottom = 8.dp, end = 24.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = visibleAccent.copy(alpha = 0.18f),
                        border = BorderStroke(1.2.dp, visibleAccent.copy(alpha = 0.45f)),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = group.icon,
                                contentDescription = null,
                                tint = visibleAccent,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = tr(language, group.titleFa, group.titleEn),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = tr(language, group.subtitleFa, group.subtitleEn),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = visibleAccent,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Surface(
                shape = RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp, topStart = 12.dp, topEnd = 12.dp),
                color = cardInnerSurfaceColor(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 4.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(10.dp),
                ) {
                    group.items.forEachIndexed { idx, item ->
                        val itemKey = "${group.id}_$idx"
                        val isOpen = expandedItemKey == itemKey
                        Surface(
                            onClick = { onToggleItem(itemKey) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isOpen) cardInnerSurfaceColor(visibleAccent, 0.16f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("quiz_item_$itemKey"),
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = tr(language, item.titleFa, item.titleEn),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Icon(
                                        imageVector = if (isOpen) Icons.Rounded.KeyboardArrowDown else Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                        contentDescription = null,
                                        tint = visibleAccent,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                AnimatedVisibility(visible = isOpen) {
                                    Text(
                                        text = tr(language, item.detailFa, item.detailEn),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 2.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
