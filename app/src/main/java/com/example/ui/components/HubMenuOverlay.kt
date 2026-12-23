package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.ui.MainTab
import com.example.ui.localization.formatNum
import com.example.ui.localization.tr
import com.example.ui.theme.RoyalGoldTop

// Adaptive blue gradient tokens inspired by Zaban-Eshareh
private val HubDarkTop = Color(0xFF0A2A52)
private val HubDarkMid = Color(0xFF0E3B70)
private val HubDarkBottom = Color(0xFF071B36)
private val HubLightTop = Color(0xFF2B6CB0)
private val HubLightMid = Color(0xFF3B82F6)
private val HubLightBottom = Color(0xFF1D4ED8)

private data class HubTileItem(
    val title: String,
    val icon: ImageVector,
    val badgeColors: List<Color>,
    val iconTint: Color,
    val isActive: Boolean,
    val showDot: Boolean = false,
    val testTag: String,
    val onClick: () -> Unit,
)

/**
 * Full-screen unified 2×3 icon Hub menu overlay modeled on Zaban-Eshareh,
 * replacing the bottom NavigationBar and side NavigationRail completely.
 */
@Composable
fun HubMenuOverlay(
    visible: Boolean,
    currentRoute: String,
    isDarkTheme: Boolean,
    language: AppLanguage,
    level: Int,
    coins: Int,
    achievementsUnlocked: Int,
    achievementsTotal: Int,
    onClose: () -> Unit,
    onSelectTab: (MainTab) -> Unit,
    onOpenAchievements: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.96f),
        exit = fadeOut() + scaleOut(targetScale = 0.96f),
        modifier = modifier,
    ) {
        val bgGradient = if (isDarkTheme) {
            listOf(HubDarkTop, HubDarkMid, HubDarkBottom)
        } else {
            listOf(HubLightTop, HubLightMid, HubLightBottom)
        }
        val playGroupTiles = listOf(
            HubTileItem(
                title = MainTab.HOME.localizedTitle(language),
                icon = Icons.Rounded.Home,
                badgeColors = listOf(Color(0xFFFFFFFF), Color(0xFFDCE6FF)),
                iconTint = Color(0xFF2E4AA8),
                isActive = currentRoute == MainTab.HOME.route,
                testTag = "hub_home",
                onClick = { onSelectTab(MainTab.HOME) },
            ),
            HubTileItem(
                title = MainTab.CHEAT_SHEET.localizedTitle(language),
                icon = Icons.Rounded.AutoStories,
                badgeColors = listOf(Color(0xFF6EF5E0), Color(0xFF1BBFA6)),
                iconTint = Color(0xFF064B41),
                isActive = currentRoute == MainTab.CHEAT_SHEET.route,
                showDot = true,
                testTag = "hub_cheat_sheet",
                onClick = { onSelectTab(MainTab.CHEAT_SHEET) },
            ),
        )
        val systemGroupTiles = listOf(
            HubTileItem(
                title = MainTab.PROFILE.localizedTitle(language),
                icon = Icons.Rounded.Person,
                badgeColors = listOf(Color(0xFFFF6EA8), Color(0xFFE02B72)),
                iconTint = Color.White,
                isActive = currentRoute == MainTab.PROFILE.route,
                testTag = "hub_profile",
                onClick = { onSelectTab(MainTab.PROFILE) },
            ),
            HubTileItem(
                title = MainTab.GUIDE.localizedTitle(language),
                icon = Icons.AutoMirrored.Rounded.MenuBook,
                badgeColors = listOf(Color(0xFF5CE1FF), Color(0xFF159CE4)),
                iconTint = Color(0xFF063759),
                isActive = currentRoute == MainTab.GUIDE.route,
                testTag = "hub_guide",
                onClick = { onSelectTab(MainTab.GUIDE) },
            ),
            HubTileItem(
                title = MainTab.ABOUT.localizedTitle(language),
                icon = Icons.Rounded.Info,
                badgeColors = listOf(Color(0xFFFFEC85), Color(0xFFF5B627)),
                iconTint = Color(0xFF4A3100),
                isActive = currentRoute == MainTab.ABOUT.route,
                testTag = "hub_about",
                onClick = { onSelectTab(MainTab.ABOUT) },
            ),
            HubTileItem(
                title = MainTab.SETTINGS.localizedTitle(language),
                icon = Icons.Rounded.Settings,
                badgeColors = listOf(Color(0xFFE8EDF5), Color(0xFFB5C2D6)),
                iconTint = Color(0xFF2B3548),
                isActive = currentRoute == MainTab.SETTINGS.route,
                testTag = "hub_settings",
                onClick = { onSelectTab(MainTab.SETTINGS) },
            ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(bgGradient))
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("hub_menu_overlay"),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar: Progress Pill + Circular Close Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    color = Color.White.copy(alpha = if (isDarkTheme) 0.12f else 0.20f),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier.testTag("hub_progress_pill"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = RoyalGoldTop,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = tr(
                                language,
                                "سطح ${formatNum(level)} • ${formatNum(coins)} سکه",
                                "Lvl $level • $coins Coins",
                            ),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                    }
                }

                Surface(
                    color = Color.White.copy(alpha = if (isDarkTheme) 0.14f else 0.22f),
                    shape = CircleShape,
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("hub_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = tr(language, "بستن منو", "Close menu"),
                            tint = Color.White,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }

            // Centered scrollable 2×3 Colorful Icon Grid (never overlaps header or footer)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 400.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    HubGroupContainer(
                        label = tr(language, "بازی و رقابت", "Play & Practice"),
                        tiles = playGroupTiles,
                        isDarkTheme = isDarkTheme,
                    )
                    HubGroupContainer(
                        label = tr(language, "حساب، آموزش و تنظیمات", "Account, Guide & Settings"),
                        tiles = systemGroupTiles,
                        isDarkTheme = isDarkTheme,
                    )
                }
            }

            // Bottom quick action chips (Theme Switch + Achievements Hall)
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = Color.White.copy(alpha = if (isDarkTheme) 0.12f else 0.22f),
                    shape = RoundedCornerShape(50.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50.dp))
                        .clickable(onClick = onToggleTheme)
                        .testTag("hub_theme_toggle"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = if (isDarkTheme) {
                                tr(language, "تم روشن", "Light Theme")
                            } else {
                                tr(language, "تم تاریک", "Dark Theme")
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            maxLines = 1,
                        )
                    }
                }

                Surface(
                    color = Color.White.copy(alpha = if (isDarkTheme) 0.12f else 0.22f),
                    shape = RoundedCornerShape(50.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50.dp))
                        .clickable(onClick = onOpenAchievements)
                        .testTag("hub_achievements_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = Color(0xFFFFD86B),
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = tr(
                                language,
                                "دستاوردها (${formatNum(achievementsUnlocked)}/${formatNum(achievementsTotal)})",
                                "Trophies ($achievementsUnlocked/$achievementsTotal)",
                            ),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HubGroupContainer(
    label: String,
    tiles: List<HubTileItem>,
    isDarkTheme: Boolean,
) {
    Surface(
        color = Color.White.copy(alpha = if (isDarkTheme) 0.08f else 0.14f),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = if (isDarkTheme) 0.14f else 0.24f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White.copy(alpha = 0.88f),
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            tiles.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    pair.forEach { item ->
                        HubIconTile(
                            item = item,
                            isDarkTheme = isDarkTheme,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HubIconTile(
    item: HubTileItem,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
) {
    val activeBg = if (item.isActive) {
        Color.White.copy(alpha = if (isDarkTheme) 0.16f else 0.26f)
    } else {
        Color.Transparent
    }
    val activeBorder = if (item.isActive) {
        BorderStroke(1.2.dp, Color.White.copy(alpha = 0.30f))
    } else {
        null
    }

    Surface(
        color = activeBg,
        shape = RoundedCornerShape(26.dp),
        border = activeBorder,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = item.onClick)
            .testTag(item.testTag),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp, horizontal = 10.dp),
        ) {
            if (item.showDot) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 6.dp)
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFDE59)),
                )
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .shadow(elevation = 10.dp, shape = RoundedCornerShape(22.dp), clip = false)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(item.badgeColors)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = item.iconTint,
                        modifier = Modifier.size(34.dp),
                    )
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Compact header shown on secondary screens (Cheat Sheet, Profile, Guide, Settings, About)
 * matching Zaban-Eshareh's SecondaryScreenHeader with Back, Title, Theme Toggle, and Hub Menu (≡).
 */
@Composable
fun SecondaryScreenHeader(
    title: String,
    isDarkTheme: Boolean,
    language: AppLanguage,
    onBack: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenHubMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgBrush = if (isDarkTheme) {
        Brush.horizontalGradient(listOf(HubDarkTop, Color(0xFF153864)))
    } else {
        Brush.horizontalGradient(listOf(HubLightTop, Color(0xFF2B6CB0)))
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(bgBrush)
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("secondary_screen_header"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Surface(color = Color.White.copy(alpha = 0.16f), shape = CircleShape) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("secondary_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = tr(language, "بازگشت به صفحه اصلی", "Back to Home"),
                    tint = Color.White,
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Surface(color = Color.White.copy(alpha = 0.16f), shape = CircleShape) {
            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier.testTag("secondary_theme_toggle"),
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = tr(language, "تغییر تم تاریک و روشن", "Toggle dark/light theme"),
                    tint = Color.White,
                )
            }
        }
        Surface(color = Color.White.copy(alpha = 0.16f), shape = CircleShape) {
            IconButton(
                onClick = onOpenHubMenu,
                modifier = Modifier.testTag("secondary_open_hub_menu"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Menu,
                    contentDescription = tr(language, "منوی بخش‌های برنامه", "Open app sections menu"),
                    tint = Color.White,
                )
            }
        }
    }
}

/**
 * Compact 2×3 colorful icon grid embedded right inside the Home screen so every former tab's
 * section is directly reachable from the main screen in one tap—no bottom/rail tabs needed.
 */
@Composable
fun HomeSectionsQuickGrid(
    language: AppLanguage,
    achievementsUnlocked: Int,
    achievementsTotal: Int,
    onOpenCheatSheet: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenAchievements: () -> Unit,
    embedded: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val quickItems = listOf(
        HubTileItem(
            title = MainTab.CHEAT_SHEET.localizedTitle(language),
            icon = Icons.Rounded.AutoStories,
            badgeColors = listOf(Color(0xFF6EF5E0), Color(0xFF1BBFA6)),
            iconTint = Color(0xFF064B41),
            isActive = false,
            showDot = true,
            testTag = "home_section_cheat_sheet",
            onClick = onOpenCheatSheet,
        ),
        HubTileItem(
            title = MainTab.PROFILE.localizedTitle(language),
            icon = Icons.Rounded.Person,
            badgeColors = listOf(Color(0xFFFF6EA8), Color(0xFFE02B72)),
            iconTint = Color.White,
            isActive = false,
            testTag = "home_section_profile",
            onClick = onOpenProfile,
        ),
        HubTileItem(
            title = MainTab.GUIDE.localizedTitle(language),
            icon = Icons.AutoMirrored.Rounded.MenuBook,
            badgeColors = listOf(Color(0xFF5CE1FF), Color(0xFF159CE4)),
            iconTint = Color(0xFF063759),
            isActive = false,
            testTag = "home_section_guide",
            onClick = onOpenGuide,
        ),
        HubTileItem(
            title = MainTab.SETTINGS.localizedTitle(language),
            icon = Icons.Rounded.Settings,
            badgeColors = listOf(Color(0xFFE8EDF5), Color(0xFFB5C2D6)),
            iconTint = Color(0xFF2B3548),
            isActive = false,
            testTag = "home_section_settings",
            onClick = onOpenSettings,
        ),
        HubTileItem(
            title = MainTab.ABOUT.localizedTitle(language),
            icon = Icons.Rounded.Info,
            badgeColors = listOf(Color(0xFFFFEC85), Color(0xFFF5B627)),
            iconTint = Color(0xFF4A3100),
            isActive = false,
            testTag = "home_section_about",
            onClick = onOpenAbout,
        ),
        HubTileItem(
            title = tr(
                language,
                "دستاورد (${formatNum(achievementsUnlocked)}/${formatNum(achievementsTotal)})",
                "Trophies ($achievementsUnlocked/$achievementsTotal)",
            ),
            icon = Icons.Rounded.EmojiEvents,
            badgeColors = listOf(Color(0xFFC084FC), Color(0xFF7C3AED)),
            iconTint = Color.White,
            isActive = false,
            testTag = "home_section_achievements",
            onClick = onOpenAchievements,
        ),
    )

    val gridContent: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (!embedded) {
                Text(
                    text = tr(language, "بخش‌های برنامه", "App Sections"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(end = 28.dp),
                )
            }
            quickItems.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowItems.forEach { item ->
                        Surface(
                            onClick = item.onClick,
                            shape = RoundedCornerShape(18.dp),
                            color = cardInnerSurfaceColor(),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag(item.testTag),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp, horizontal = 6.dp),
                            ) {
                                if (item.showDot) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(end = 4.dp)
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFFFDE59)),
                                    )
                                }
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .shadow(elevation = 6.dp, shape = RoundedCornerShape(15.dp), clip = false)
                                            .clip(RoundedCornerShape(15.dp))
                                            .background(Brush.linearGradient(item.badgeColors)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.title,
                                            tint = item.iconTint,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (embedded) {
        Box(modifier = modifier.testTag("home_sections_quick_grid")) {
            gridContent()
        }
    } else {
        Game3DSurfaceCard(
            cornerRadius = 22.dp,
            contentPadding = 14.dp,
            infoTitle = tr(language, "دسترسی سریع به بخش‌های برنامه", "Quick App Sections"),
            infoBody = tr(
                language,
                "نوار تب‌های پایین حذف شده است و تمام بخش‌های بازی (تقلب، پروفایل، راهنما، تنظیمات، درباره و دستاوردها) مستقیماً از همین صفحه اصلی و از دکمه منوی بالای صفحه (≡) در دسترس هستند.",
                "The bottom tab bar has been replaced by a cleaner Zaban-Eshareh-style experience. Access Cheat Sheet, Profile, Guide, Settings, About & Achievements directly here or via the top menu (≡) button.",
            ),
            infoTestTag = "home_sections_grid_info_btn",
            modifier = modifier.testTag("home_sections_quick_grid"),
        ) {
            gridContent()
        }
    }
}
