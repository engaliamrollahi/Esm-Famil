package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AnimationLevel
import com.example.model.AppLanguage
import com.example.model.AppSpeedPreset
import com.example.model.BackgroundAtmosphere
import com.example.model.GameSettings
import com.example.model.GraphicsQuality
import com.example.ui.localization.tr
import com.example.ui.localization.trTone
import com.example.ui.theme.EmeraldPlay
import com.example.ui.theme.LapisBlue
import com.example.ui.theme.RoyalGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PerformanceBatteryAndMotionCard(
    settings: GameSettings,
    language: AppLanguage,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSetAppSpeedPreset: (AppSpeedPreset) -> Unit,
    onSetAnimationLevel: (AnimationLevel) -> Unit,
    onSetReduceAnimations: (Boolean) -> Unit,
    onSetEnable3dSurfaces: (Boolean) -> Unit,
    onSetGraphicsQuality: (GraphicsQuality) -> Unit,
    onSetBatterySaverEnabled: (Boolean) -> Unit,
    onSetBackgroundAtmosphere: (BackgroundAtmosphere) -> Unit = {},
) {
    val speedLabel = when (settings.appSpeedPreset) {
        AppSpeedPreset.NORMAL -> tr(language, "سرعت عادی", "Normal Speed")
        AppSpeedPreset.FAST -> tr(language, "سریع", "Fast")
        AppSpeedPreset.TURBO -> tr(language, "توربو ⚡", "Turbo ⚡")
    }
    val motionLabel = if (settings.effectiveAnimationsOff) {
        tr(language, "انیمیشن خاموش", "Motion Off")
    } else {
        tr(language, settings.animationLevel.titleFa, settings.animationLevel.titleEn)
    }
    val surfaceLabel = if (settings.enable3dSurfaces) {
        tr(language, "کاشی سه‌بعدی", "3D Tiles")
    } else {
        tr(language, "سطح مسطح", "Flat Cards")
    }
    val atmosphereLabel = trTone(
        language,
        settings.backgroundAtmosphere.titleFa,
        settings.backgroundAtmosphere.titleSlangFa,
        settings.backgroundAtmosphere.titleEn,
    )
    val summary = "$speedLabel • $atmosphereLabel • $motionLabel • $surfaceLabel" +
        if (settings.batterySaverEnabled) {
            " • " + tr(language, "ذخیره باتری", "Battery Saver")
        } else {
            ""
        }

    SettingsAccordionCard(
        title = trTone(
            language,
            "سرعت، انیمیشن، سه‌بعدی و باتری",
            "سرعت توربو، افکت‌ها و ذخیره باتری 🔋⚡",
            "Speed, Motion, 3D & Battery",
        ),
        summary = summary,
        icon = Icons.Rounded.BatterySaver,
        accentColor = LapisBlue,
        expanded = expanded,
        onToggle = onToggle,
        toggleTestTag = "settings_performance_toggle",
        cardTestTag = "settings_performance_card",
        infoTitle = tr(language, "راهنمای سرعت، انیمیشن، سه‌بعدی و باتری", "Speed, Motion, 3D & Battery Guide"),
        infoBody = tr(
            language,
            "سرعت اجرای انیمیشن‌ها (عادی، سریع، توربو)، سطح افکت‌های حرکتی، برجستگی سه‌بعدی کارت‌ها، کیفیت گرافیک، پس‌زمینه آب‌وهوایی (برگ، آفتاب، باران، برف، مهتاب) و حالت ذخیره هوشمند باتری را تنظیم کنید.",
            "Configure animation responsiveness (Normal, Fast, Turbo), motion level, 3D beveled cards, graphics quality, live weather atmosphere (leaves, sun, rain, snow, moonlight), and Battery Saver.",
        ),
        infoHighlights = listOf(
            tr(language, "۵ فضای منظره زنده در پس‌زمینه برنامه", "5 animated scenic weather atmospheres"),
            tr(language, "کاهش مصرف باتری در گوشی‌های ضعیف‌تر", "Battery Saver reduces motion & GPU draw"),
        ),
        infoTestTag = "settings_performance_info_btn",
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Rounded.Speed, contentDescription = null, tint = cardSurfaceAccent(EmeraldPlay), modifier = Modifier.size(18.dp))
                Text(
                    text = tr(language, "سرعت اجرا و پاسخ‌دهی برنامه:", "App Speed & Responsiveness:"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AppSpeedPreset.entries.forEach { preset ->
                    FilterChip(
                        selected = settings.appSpeedPreset == preset,
                        onClick = { onSetAppSpeedPreset(preset) },
                        colors = cardFilterChipColors(),
                        label = {
                            Text(
                                text = tr(language, preset.titleFa, preset.titleEn),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                        modifier = Modifier.testTag("settings_speed_${preset.name.lowercase()}"),
                    )
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        // Master switch for Animations (Checked = animations active; Unchecked = animations disabled)
        val animationsEnabled = !settings.effectiveAnimationsOff && !settings.reduceAnimations
        SettingsSwitchRow(
            icon = Icons.Rounded.Animation,
            title = trTone(
                language,
                "انیمیشن‌های جذاب و افکت‌های حرکتی",
                "رقص و انیمیشن‌های باحال بازی ✨",
                "Rich Animations & Visual Effects",
            ),
            subtitle = trTone(
                language,
                "انتقال تب‌ها، شروع دور، تایمر، پیروزی و باخت • با خاموش کردن همه افکت‌ها متوقف می‌شوند",
                "شروع دور، شمارش معکوس، بُرد و باخت! خاموشش کنی همه‌چی آنی و بی‌مصرف میشه",
                "Tab transitions, round intro, timer & win/loss FX; turn off for instant motion-free UI",
            ),
            checked = animationsEnabled,
            onCheckedChange = { wantAnimations -> onSetReduceAnimations(!wantAnimations) },
            switchTestTag = "settings_reduce_animations_switch",
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Rounded.Animation, contentDescription = null, tint = cardSurfaceAccent(LapisBlue), modifier = Modifier.size(18.dp))
                Text(
                    text = tr(language, "سطح دقیق انیمیشن‌ها:", "Granular Animation Level:"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AnimationLevel.entries.forEach { level ->
                    FilterChip(
                        selected = settings.animationLevel == level,
                        onClick = { onSetAnimationLevel(level) },
                        colors = cardFilterChipColors(),
                        label = {
                            Text(
                                text = tr(language, level.titleFa, level.titleEn),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                        modifier = Modifier.testTag("settings_anim_${level.name.lowercase()}"),
                    )
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        SettingsSwitchRow(
            icon = Icons.Rounded.ViewInAr,
            title = trTone(
                language,
                "کادرها و کاشی‌های سه‌بعدی",
                "کارت‌ها و کاشی‌های سه‌بعدی برجسته 🧊",
                "3D Beveled Cards & Tiles",
            ),
            subtitle = trTone(
                language,
                "افزودن عمق سه‌بعدی، لبه پایینی و درخشش سطح به تمام کارت‌ها و کاشی‌های بازی",
                "همه کارتا و خونه‌های بازی مثل سنگ برجسته و شیک دیده بشن!",
                "Gives extruded bottom lip depth and sheen to game tiles, cards, and HUD pills",
            ),
            checked = settings.enable3dSurfaces,
            onCheckedChange = onSetEnable3dSurfaces,
            switchTestTag = "settings_3d_surfaces_switch",
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Rounded.HighQuality, contentDescription = null, tint = cardSurfaceAccent(RoyalGold), modifier = Modifier.size(18.dp))
                Text(
                    text = tr(language, "کیفیت گرافیک و سایه‌ها:", "Graphics Quality & Shadows:"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                GraphicsQuality.entries.forEach { quality ->
                    FilterChip(
                        selected = settings.graphicsQuality == quality,
                        onClick = { onSetGraphicsQuality(quality) },
                        colors = cardFilterChipColors(),
                        label = {
                            Text(
                                text = tr(language, quality.titleFa, quality.titleEn),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                        modifier = Modifier.testTag("settings_gfx_${quality.name.lowercase()}"),
                    )
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Rounded.Landscape, contentDescription = null, tint = cardSurfaceAccent(EmeraldPlay), modifier = Modifier.size(18.dp))
                Text(
                    text = trTone(
                        language,
                        "محیط پس‌زمینه و انیمیشن آب‌وهوا:",
                        "منظره بک‌گراند و هواشناسی بازی 🌿🌙:",
                        "Background Scenery & Weather FX:",
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Text(
                text = tr(
                    language,
                    settings.backgroundAtmosphere.subtitleFa,
                    settings.backgroundAtmosphere.subtitleEn,
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                BackgroundAtmosphere.entries.forEach { preset ->
                    FilterChip(
                        selected = settings.backgroundAtmosphere == preset,
                        onClick = { onSetBackgroundAtmosphere(preset) },
                        colors = cardFilterChipColors(),
                        label = {
                            Text(
                                text = trTone(language, preset.titleFa, preset.titleSlangFa, preset.titleEn),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                        modifier = Modifier.testTag("settings_atmosphere_${preset.id}"),
                    )
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        SettingsSwitchRow(
            icon = Icons.Rounded.BatterySaver,
            title = trTone(language, "حالت ذخیره هوشمند باتری", "ذخیره شارژ باتری 🔋", "Smart Battery Saver"),
            subtitle = trTone(
                language,
                "کاهش انیمیشن، غیرفعال‌سازی کاغذرنگی سنگین و افت کیفیت سایه برای دوام بیشتر باتری",
                "انیمیشن سبک، بی‌خیال کاغذرنگی و شارژ بیشتر برای راندهای طولانی!",
                "Reduces motion, blurs, and shadows to save battery",
            ),
            checked = settings.batterySaverEnabled,
            onCheckedChange = onSetBatterySaverEnabled,
            switchTestTag = "settings_battery_saver_switch",
        )
    }
}
