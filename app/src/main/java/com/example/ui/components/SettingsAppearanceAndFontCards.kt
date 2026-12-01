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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppColorPalette
import com.example.model.AppCornerStyle
import com.example.model.AppFontPreset
import com.example.model.AppLanguage
import com.example.model.FontScalePreset
import com.example.model.GameSettings
import com.example.model.ThemeMode
import com.example.ui.localization.subtitle
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.theme.palettePreviewColors
import com.example.ui.theme.resolveFontFamily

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
    content: @Composable ColumnScope.() -> Unit,
) {
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(220),
        label = "settings_acc_$toggleTestTag",
    )

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (expanded) 1.4.dp else 1.dp,
            color = if (expanded) accentColor.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (expanded) 3.dp else 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag(cardTestTag),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                onClick = onToggle,
                shape = MaterialTheme.shapes.medium,
                color = if (expanded) accentColor.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier
                    .fillMaxWidth()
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
                        color = accentColor.copy(alpha = 0.18f),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = accentColor,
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
    onSetCornerStyle: (AppCornerStyle) -> Unit,
) {
    val summary = "${settings.themeMode.title(language)} • ${settings.colorPalette.title(language)} • ${settings.cornerStyle.title(language)}"

    SettingsAccordionCard(
        title = tr(language, "ظاهر، تم و پالت رنگی", "Appearance, Theme & Colors"),
        summary = summary,
        icon = Icons.Rounded.Palette,
        accentColor = MaterialTheme.colorScheme.primary,
        expanded = expanded,
        onToggle = onToggle,
        toggleTestTag = "settings_appearance_toggle",
        cardTestTag = "settings_appearance_card",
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

        // Color Palette Swatches (6 distinct skins)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = tr(language, "پالت رنگی برنامه:", "Color Palette Skin:"),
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
                    val (primarySwatch, secondarySwatch) = palettePreviewColors(palette)
                    val borderColor by animateColorAsState(
                        targetValue = if (selected) primarySwatch else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                        animationSpec = tween(180),
                        label = "palette_border_${palette.id}",
                    )
                    Surface(
                        onClick = { onSetColorPalette(palette) },
                        shape = MaterialTheme.shapes.medium,
                        color = if (selected) primarySwatch.copy(alpha = 0.13f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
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
                                    tint = primarySwatch,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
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
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        // Live Preview Card using active font + scale
        val activeFontFamily = remember(settings.fontPreset, settings.customFontPath) {
            resolveFontFamily(settings.fontPreset, settings.customFontPath)
        }
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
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
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.78f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        },
                        border = BorderStroke(
                            width = if (selected) 1.8.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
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
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    },
                    border = BorderStroke(
                        width = if (customSelected) 1.6.dp else 1.dp,
                        color = if (customSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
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
