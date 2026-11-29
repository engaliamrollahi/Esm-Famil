package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.formatDigits
import com.example.ui.localization.formatNum
import com.example.ui.localization.tr
import com.example.ui.theme.PersianTeal
import com.example.ui.theme.PersianTealDark
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.TerracottaRose

@Composable
fun AboutScreen(
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val lang = currentAppLanguage()
    val versionDisplay = formatDigits(BuildConfig.VERSION_NAME, lang)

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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(46.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
                Column {
                    Text(
                        text = tr("درباره برنامه و سازنده", "About App & Creator"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = tr("معرفی دفترچه اسم فامیل و خالق اثر", "Meet Esm Famil Notebook & its developer"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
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
                                    colors = listOf(PersianTeal, PersianTealDark)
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
                                    tint = Color.White.copy(alpha = 0.9f),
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
                                    fontWeight = FontWeight.Bold,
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
                                fontWeight = FontWeight.Bold,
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
                            value = formatNum(32),
                            label = tr("حرف فارسی", "Persian Letters"),
                        )
                        AboutMetricItem(
                            value = formatNum(3),
                            label = tr("حالت بازی", "Game Modes"),
                        )
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = tr("امکانات شاخص بازی", "Key Highlights"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.Spellcheck,
                        accent = PersianTeal,
                        title = tr("پوشش کامل ۲۰ دسته‌بندی", "20 Rich Categories"),
                        subtitle = tr(
                            "از اسم، فامیل، غذا و شهر تا مشاهیر، ورزش، فیلم ایرانی و انیمیشن",
                            "From names, food, and cities to celebrities, sports, movies, and animation",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.SmartToy,
                        accent = SaffronGold,
                        title = tr("رقابت هوشمند و گروهی", "Smart AI & Multiplayer"),
                        subtitle = tr(
                            "بازی تک‌نفره با ربات هوشمند در ۳ سطح یا مسابقه دونفره در شبکه محلی",
                            "Play solo against 3 AI levels or challenge friends over local Wi-Fi & Bluetooth",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.EmojiEvents,
                        accent = TerracottaRose,
                        title = tr("امتیاز کلی، سطح و نشان افتخار", "Levels & Honor Badges"),
                        subtitle = tr(
                            "پیشرفت دائمی، ثبت رکوردها و دریافت نشان‌های قهرمانی در پروفایل",
                            "Track career points, win streaks, and unlock achievement badges",
                        ),
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.Hub,
                        accent = PersianTeal,
                        title = tr("بخش تقلب و راهنمای داوری", "Cheat Sheet & Scoring Guide"),
                        subtitle = tr(
                            "بانک مثال‌های متنوع برای هر حرف در منوی اصلی به همراه آموزش امتیازدهی",
                            "Browse up to 10 examples per letter on the main hub plus step-by-step scoring rules",
                        ),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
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
private fun AboutMetricItem(
    value: String,
    label: String,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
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
