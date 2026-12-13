package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RoundedCorner
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppCardStyle
import com.example.model.AppColorPalette
import com.example.model.AppCornerStyle
import com.example.model.AppFontPreset
import com.example.model.AppLanguage
import com.example.model.FontScalePreset
import com.example.model.GameSettings
import com.example.model.ThemeMode
import com.example.ui.localization.formatNum
import com.example.ui.localization.subtitle
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.localization.trTone
import com.example.ui.theme.palettePreviewColors
import com.example.ui.theme.resolveFontFamily
import kotlin.math.roundToInt

@Composable
fun SettingsAccordionCard(
    title: String,
    summary: String,
    icon: ImageVector,
    accentColor: Color,
    expanded: Boolean,
    onToggle: () -> Unit,
    toggleTestTag: String,
    cardTestTag: String,
    modifier: Modifier = Modifier,
    trailingControl: (@Composable () -> Unit)? = null,
    infoTitle: String? = null,
    infoBody: String? = null,
    infoHighlights: List<String> = emptyList(),
    infoTestTag: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(220),
        label = "settings_acc_$toggleTestTag",
    )
    val hasInfo = !infoTitle.isNullOrBlank() && !infoBody.isNullOrBlank()

    Game3DSurfaceCard(
        cornerRadius = 20.dp,
        lipHeight = if (expanded) 4.dp else 3.dp,
        contentPadding = 14.dp,
        infoTitle = infoTitle,
        infoBody = infoBody,
        infoHighlights = infoHighlights,
        infoTestTag = infoTestTag ?: "${cardTestTag}_info",
        modifier = modifier.testTag(cardTestTag),
    ) {
            val safeAccent = cardSurfaceAccent(accentColor)
            Surface(
                onClick = onToggle,
                shape = MaterialTheme.shapes.medium,
                color = if (expanded) cardInnerSurfaceColor(safeAccent, 0.16f) else cardInnerSurfaceColor(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = if (hasInfo) 24.dp else 0.dp)
                    .minimumInteractiveComponentSize()
                    .testTag(toggleTestTag),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = safeAccent.copy(alpha = 0.22f),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = safeAccent,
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
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    if (trailingControl != null) {
                        trailingControl()
                    }

                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.graphicsLayer { rotationZ = arrowRotation },
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(animationSpec = tween(220)) + fadeIn(animationSpec = tween(180)),
                exit = shrinkVertically(animationSpec = tween(180)) + fadeOut(animationSpec = tween(140)),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    content = content,
                )
            }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppearanceCustomizationCard(
    settings: GameSettings,
    language: AppLanguage,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetColorPalette: (AppColorPalette) -> Unit,
    onSetCustomColors: (Long, Long) -> Unit = { _, _ -> },
    onSetCornerStyle: (AppCornerStyle) -> Unit,
    onSetCardStyle: (AppCardStyle) -> Unit = {},
) {
    val summary = "${settings.cardStyle.title(language)} • ${settings.colorPalette.title(language)} • ${settings.cornerStyle.title(language)}"

    SettingsAccordionCard(
        title = tr(language, "ظاهر، تم و شخصی‌سازی کادرها", "Appearance, Theme & Card Frames"),
        summary = summary,
        icon = Icons.Rounded.Palette,
        accentColor = MaterialTheme.colorScheme.primary,
        expanded = expanded,
        onToggle = onToggle,
        toggleTestTag = "settings_appearance_toggle",
        cardTestTag = "settings_appearance_card",
        infoTitle = tr(language, "تنظیمات ظاهر، رنگ‌بندی و کادرهای برنامه", "Appearance, Theme & Card Frames Guide"),
        infoBody = tr(
            language,
            "در این بخش می‌توانید روشنایی صفحه (روشن، تیره یا خودکار سیستم)، پالت رنگی کل برنامه (۱۱ تم آماده یا ترکیب رنگ دلخواه RGB)، سبک کادرهای سه‌بعدی (مثل آبی کوییز و طلایی-آبی) و میزان گردی گوشه کارت‌ها را شخصی‌سازی کنید.",
            "Customize brightness mode (Light/Dark/System), 11 color palettes or a live RGB Custom Color Picker, 3D card frame styles (Quiz-Blue, Royal Gold-Blue, Theme-Matched, etc.), and corner radius.",
        ),
        infoHighlights = listOf(
            tr(language, "همه تغییرات به‌صورت آنی و زنده روی تمام صفحات و کارت‌ها اعمال می‌شوند.", "All visual changes preview live across every screen and card."),
            tr(language, "انتخاب سبک کادر، رنگ دکمه‌ها، سوالات متداول و کارنامه را یکدست نگه می‌دارد.", "Card style keeps buttons, FAQ sheets, and cards visually cohesive."),
        ),
        infoTestTag = "settings_appearance_info_btn",
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        // Theme Mode
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = tr(language, "حالت روشنایی صفحه:", "Display Brightness Mode:"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = settings.themeMode == mode,
                        onClick = { onSetThemeMode(mode) },
                        colors = cardFilterChipColors(),
                        label = {
                            Text(
                                text = mode.title(language),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_theme_${mode.name.lowercase()}"),
                    )
                }
            }
        }

        // Color Palette Swatches (11 distinct skins + live custom picker)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = tr(
                    language,
                    "پالت رنگی برنامه (${formatNum(AppColorPalette.entries.size)} تم متنوع و رنگ دلخواه):",
                    "Color Palette Skin (${AppColorPalette.entries.size} Themes & Custom):",
                ),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                AppColorPalette.entries.forEach { palette ->
                    val selected = settings.colorPalette == palette
                    val (primarySwatch, secondarySwatch) = palettePreviewColors(
                        palette = palette,
                        customPrimaryHex = settings.customPrimaryColorHex,
                        customSecondaryHex = settings.customSecondaryColorHex,
                    )
                    val safePrimarySwatch = cardSurfaceAccent(primarySwatch)
                    val borderColor by animateColorAsState(
                        targetValue = if (selected) safePrimarySwatch else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                        animationSpec = tween(180),
                        label = "palette_border_${palette.id}",
                    )
                    Surface(
                        onClick = { onSetColorPalette(palette) },
                        shape = MaterialTheme.shapes.medium,
                        color = if (selected) cardInnerSurfaceColor(primarySwatch, 0.15f) else cardInnerSurfaceColor(),
                        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("settings_palette_${palette.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(primarySwatch)
                                        .border(1.dp, Color.White.copy(alpha = 0.8f), CircleShape),
                                )
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(secondarySwatch)
                                        .border(1.dp, Color.White.copy(alpha = 0.8f), CircleShape),
                                )
                            }
                            Text(
                                text = palette.title(language),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = safePrimarySwatch,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = settings.colorPalette == AppColorPalette.CUSTOM) {
                CustomColorPickerCard(
                    language = language,
                    primaryHex = settings.customPrimaryColorHex,
                    secondaryHex = settings.customSecondaryColorHex,
                    onUpdateColors = onSetCustomColors,
                )
            }
        }

        // Corner Shape Style
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.RoundedCorner,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = tr(language, "فرم گوشه کارت‌ها و دکمه‌ها:", "Card & Button Corner Style:"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AppCornerStyle.entries.forEach { corner ->
                    FilterChip(
                        selected = settings.cornerStyle == corner,
                        onClick = { onSetCornerStyle(corner) },
                        colors = cardFilterChipColors(),
                        label = {
                            Text(
                                text = corner.title(language),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_corner_${corner.id}"),
                    )
                }
            }
        }

        // Card & Frame Style Customization
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Style,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = trTone(
                        language,
                        "شخصی‌سازی کادرها و کارت‌های برنامه:",
                        "شخصی‌سازی رنگ و سبک کادرهای برنامه 💙:",
                        "Customize In-App Card & Frame Style:",
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppCardStyle.entries.forEach { cardOption ->
                    val isSelected = settings.cardStyle == cardOption
                    val previewColors = when (cardOption) {
                        AppCardStyle.QUIZ_BLUE -> Color(0xFF2896E3) to Color(0xFF0C5EA9)
                        AppCardStyle.SKY_BLUE -> Color(0xFFEAF6FF) to Color(0xFF53ADEF)
                        AppCardStyle.ROYAL_GOLD_BLUE -> Color(0xFF1C538A) to Color(0xFFD4AF37)
                        AppCardStyle.GLASS_WHITE -> Color(0xFFFFFFFF) to Color(0xFFB3D0EA)
                        AppCardStyle.THEME_MATCHED -> palettePreviewColors(
                            palette = settings.colorPalette,
                            customPrimaryHex = settings.customPrimaryColorHex,
                            customSecondaryHex = settings.customSecondaryColorHex,
                        )
                    }
                    Surface(
                        onClick = { onSetCardStyle(cardOption) },
                        shape = MaterialTheme.shapes.medium,
                        color = if (isSelected) {
                            cardInnerSurfaceColor(MaterialTheme.colorScheme.primary, 0.24f)
                        } else {
                            cardInnerSurfaceColor()
                        },
                        border = BorderStroke(
                            width = if (isSelected) 1.8.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("settings_card_style_${cardOption.id}"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(previewColors.first)
                                        .border(1.2.dp, Color.White, CircleShape),
                                )
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(previewColors.second)
                                        .border(1.2.dp, Color.White, CircleShape),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cardOption.title(language),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                )
                                Text(
                                    text = cardOption.subtitle(language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomColorPickerCard(
    language: AppLanguage,
    primaryHex: Long,
    secondaryHex: Long,
    onUpdateColors: (Long, Long) -> Unit,
) {
    var editingSlot by remember { mutableIntStateOf(0) } // 0 = Primary, 1 = Secondary
    val activeHex = if (editingSlot == 0) primaryHex else secondaryHex
    val activeColor = Color(activeHex)
    val red = (activeColor.red * 255f).roundToInt().coerceIn(0, 255)
    val green = (activeColor.green * 255f).roundToInt().coerceIn(0, 255)
    val blue = (activeColor.blue * 255f).roundToInt().coerceIn(0, 255)

    val quickColorOptions = remember {
        listOf(
            0xFF0E7490L, 0xFF059669L, 0xFF1D4ED8L, 0xFF6D28D9L,
            0xFFBE185DL, 0xFFB91C1CL, 0xFFD97706L, 0xFF0F766EL,
            0xFFEA580CL, 0xFF0284C7L, 0xFF4338CAL, 0xFF3F6212L,
        )
    }

    fun applyChannel(newR: Int, newG: Int, newB: Int) {
        val packed = (0xFFL shl 24) or
            ((newR.coerceIn(0, 255).toLong()) shl 16) or
            ((newG.coerceIn(0, 255).toLong()) shl 8) or
            (newB.coerceIn(0, 255).toLong())
        if (editingSlot == 0) {
            onUpdateColors(packed, secondaryHex)
        } else {
            onUpdateColors(primaryHex, packed)
        }
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = cardInnerSurfaceColor(),
        border = BorderStroke(1.2.dp, cardSurfaceAccent(Color(primaryHex)).copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_custom_color_picker"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = tr(language, "انتخابگر رنگ دلخواه (تغییر زنده تم برنامه)", "Custom Color Picker (Live Preview)"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = editingSlot == 0,
                    onClick = { editingSlot = 0 },
                    colors = cardFilterChipColors(),
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(Color(primaryHex))
                                .border(1.dp, Color.White, CircleShape),
                        )
                    },
                    label = { Text(tr(language, "رنگ اصلی", "Primary")) },
                    modifier = Modifier.weight(1f),
                )
                FilterChip(
                    selected = editingSlot == 1,
                    onClick = { editingSlot = 1 },
                    colors = cardFilterChipColors(),
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(Color(secondaryHex))
                                .border(1.dp, Color.White, CircleShape),
                        )
                    },
                    label = { Text(tr(language, "رنگ دوم", "Secondary")) },
                    modifier = Modifier.weight(1f),
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                quickColorOptions.forEach { hex ->
                    val swatchColor = Color(hex)
                    val isCurrent = (activeColor.toArgb().toLong() and 0xFFFFFFL) == (hex and 0xFFFFFFL)
                    Surface(
                        onClick = {
                            if (editingSlot == 0) onUpdateColors(hex, secondaryHex)
                            else onUpdateColors(primaryHex, hex)
                        },
                        shape = CircleShape,
                        color = swatchColor,
                        border = BorderStroke(
                            width = if (isCurrent) 2.5.dp else 1.dp,
                            color = if (isCurrent) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.7f),
                        ),
                        modifier = Modifier.size(32.dp),
                    ) {}
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${tr(language, "قرمز (R)", "Red")}: ${formatNum(red)}",
                    style = MaterialTheme.typography.labelSmall,
                )
                Slider(
                    value = red.toFloat(),
                    onValueChange = { applyChannel(it.roundToInt(), green, blue) },
                    valueRange = 0f..255f,
                )
                Text(
                    text = "${tr(language, "سبز (G)", "Green")}: ${formatNum(green)}",
                    style = MaterialTheme.typography.labelSmall,
                )
                Slider(
                    value = green.toFloat(),
                    onValueChange = { applyChannel(red, it.roundToInt(), blue) },
                    valueRange = 0f..255f,
                )
                Text(
                    text = "${tr(language, "آبی (B)", "Blue")}: ${formatNum(blue)}",
                    style = MaterialTheme.typography.labelSmall,
                )
                Slider(
                    value = blue.toFloat(),
                    onValueChange = { applyChannel(red, green, it.roundToInt()) },
                    valueRange = 0f..255f,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TypographyCustomizationCard(
    settings: GameSettings,
    language: AppLanguage,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSetFontPreset: (AppFontPreset) -> Unit,
    onPickCustomFont: (Uri) -> Unit,
    onClearCustomFont: () -> Unit,
    onSetFontScalePreset: (FontScalePreset) -> Unit,
) {
    val fontPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            onPickCustomFont(uri)
        }
    }

    val activeFontLabel = if (settings.fontPreset == AppFontPreset.CUSTOM_FILE && settings.customFontName.isNotBlank()) {
        settings.customFontName
    } else {
        settings.fontPreset.title(language)
    }
    val summary = "$activeFontLabel • ${settings.fontScalePreset.title(language)}"
    val hasCustomFont = settings.customFontPath.isNotBlank()

    SettingsAccordionCard(
        title = tr(language, "فونت، فونت دلخواه و اندازه متن", "Fonts, Custom File & Text Size"),
        summary = summary,
        icon = Icons.Rounded.FontDownload,
        accentColor = MaterialTheme.colorScheme.secondary,
        expanded = expanded,
        onToggle = onToggle,
        toggleTestTag = "settings_font_toggle",
        cardTestTag = "settings_font_card",
        infoTitle = tr(language, "راهنمای فونت و اندازه متن", "Fonts & Text Size Guide"),
        infoBody = tr(
            language,
            "این بخش اجازه می‌دهد بین فونت‌های آماده فارسی و انگلیسی (مثل وزیرمتن، شبنم، ساحل و...) جابه‌جا شوید، فایل فونت دلخواه خودتان را با فرمت .ttf یا .otf از حافظه گوشی بارگذاری کنید و بزرگ‌نمایی کل متن‌ها را تنظیم نمایید.",
            "Switch between bundled Persian & English fonts, import your own .ttf/.otf font file from device storage, and adjust global text scaling with a live preview.",
        ),
        infoHighlights = listOf(
            tr(language, "کادر پیش‌نمایش زنده بلافاصله نتیجه تغییر فونت و سایز را نمایش می‌دهد.", "The live preview box instantly shows your chosen font and scale."),
        ),
        infoTestTag = "settings_font_info_btn",
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        // Live Preview Card using active font + scale
        val activeFontFamily = remember(settings.fontPreset, settings.customFontPath) {
            resolveFontFamily(settings.fontPreset, settings.customFontPath)
        }
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = cardInnerSurfaceColor(MaterialTheme.colorScheme.primary, 0.16f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_font_live_preview"),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = tr(language, "پیش‌نمایش زنده فونت انتخابی:", "Live Font Preview:"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = tr(
                        language,
                        "دفترچه پادشاهان اسم فامیل — حرف «م» • ۱۲۳ امتیاز",
                        "Royal Esm Famil Arena — Letter M • 123 pts",
                    ),
                    fontFamily = activeFontFamily,
                    fontSize = (15f * settings.fontScalePreset.scaleFactor).sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        // Preset Fonts Grid (Excluding CUSTOM_FILE, which has its own dedicated File Manager section)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = tr(language, "فونت‌های آماده برنامه:", "Built-in Preset Fonts:"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )

            val builtInPresets = remember { AppFontPreset.entries.filter { it != AppFontPreset.CUSTOM_FILE } }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                builtInPresets.forEach { preset ->
                    val selected = settings.fontPreset == preset
                    val presetFamily = remember(preset) { resolveFontFamily(preset) }
                    Surface(
                        onClick = { onSetFontPreset(preset) },
                        shape = MaterialTheme.shapes.medium,
                        color = if (selected) {
                            cardInnerSurfaceColor(MaterialTheme.colorScheme.secondary, 0.24f)
                        } else {
                            cardInnerSurfaceColor()
                        },
                        border = BorderStroke(
                            width = if (selected) 1.8.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.32f),
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("settings_font_${preset.id}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = preset.title(language),
                                    fontFamily = presetFamily,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                            Text(
                                text = preset.subtitle(language),
                                fontFamily = presetFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        // Custom Font from File Manager (.ttf / .otf via OpenDocument SAF)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = tr(language, "فونت دلخواه از فایل‌منیجر گوشی:", "Custom Font from File Manager:"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )

            if (hasCustomFont) {
                val customSelected = settings.fontPreset == AppFontPreset.CUSTOM_FILE
                Surface(
                    onClick = { onSetFontPreset(AppFontPreset.CUSTOM_FILE) },
                    shape = MaterialTheme.shapes.medium,
                    color = if (customSelected) {
                        cardInnerSurfaceColor(MaterialTheme.colorScheme.primary, 0.24f)
                    } else {
                        cardInnerSurfaceColor()
                    },
                    border = BorderStroke(
                        width = if (customSelected) 1.6.dp else 1.dp,
                        color = if (customSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.32f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_font_custom_active_card"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = if (customSelected) Icons.Rounded.CheckCircle else Icons.Rounded.FontDownload,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = settings.customFontName.ifBlank { tr(language, "فونت دلخواه", "Custom Font") },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (customSelected) {
                                    tr(language, "فونت دلخواه هم‌اکنون فعال است", "Currently active")
                                } else {
                                    tr(language, "برای فعال‌سازی لمس کنید", "Tap to activate")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = onClearCustomFont,
                            modifier = Modifier.testTag("settings_font_custom_clear"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = tr(language, "حذف فونت دلخواه", "Remove custom font"),
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { fontPickerLauncher.launch(arrayOf("*/*")) },
                    shape = MaterialTheme.shapes.medium,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_font_pick_file_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FolderOpen,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (hasCustomFont) {
                            tr(language, "انتخاب فونت جدید (.ttf / .otf)", "Pick Different Font (.ttf / .otf)")
                        } else {
                            tr(language, "انتخاب فونت از فایل‌منیجر (.ttf / .otf)", "Choose Font from File Manager (.ttf / .otf)")
                        },
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Text(
                text = tr(
                    language,
                    "فایل‌های TTF و OTF مستقیماً از حافظه گوشی بدون نیاز به دسترسی اضافه وارد برنامه می‌شوند.",
                    "Supports standard TTF & OTF files picked safely via your device's file manager.",
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        // Font Scale Presets
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.FormatSize,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = tr(language, "اندازه نوشته‌ها:", "Text Size Scale:"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FontScalePreset.entries.forEach { scale ->
                    FilterChip(
                        selected = settings.fontScalePreset == scale,
                        onClick = { onSetFontScalePreset(scale) },
                        colors = cardFilterChipColors(),
                        label = {
                            Text(
                                text = scale.title(language),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_font_scale_${scale.id}"),
                    )
                }
            }
        }
    }
}
