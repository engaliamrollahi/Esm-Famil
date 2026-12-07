package com.example.ui.components

import android.text.format.Formatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SendToMobile
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppExportFormat
import com.example.data.AppExportResult
import com.example.data.AppShareExporter
import com.example.data.NeedsDocumentCreateException
import com.example.model.AppLanguage
import com.example.ui.localization.tr
import com.example.ui.localization.trTone
import com.example.ui.theme.EmeraldPlay
import com.example.ui.theme.LapisBlue
import com.example.ui.theme.RoyalGold
import kotlinx.coroutines.launch

@Composable
fun AppShareSettingsCard(
    language: AppLanguage,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var shareExpanded by rememberSaveable { mutableStateOf(false) }
    var saveFormatsExpanded by rememberSaveable { mutableStateOf(false) }
    var isPreparingDirectShare by remember { mutableStateOf(false) }
    var exportingFormat by remember { mutableStateOf<AppExportFormat?>(null) }
    var pendingSafFormat by remember { mutableStateOf<AppExportFormat?>(null) }
    var lastExportResult by remember { mutableStateOf<AppExportResult?>(null) }
    val compatibilityReport = remember(context) {
        AppShareExporter.inspectInstalledCompatibility(context).getOrNull()
    }

    val shareArrowRotation by animateFloatAsState(
        targetValue = if (shareExpanded) 180f else 0f,
        animationSpec = tween(220),
        label = "share_expand_arrow",
    )
    val saveArrowRotation by animateFloatAsState(
        targetValue = if (saveFormatsExpanded) 180f else 0f,
        animationSpec = tween(220),
        label = "save_formats_arrow",
    )

    val safCreateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*"),
    ) { uri ->
        val format = pendingSafFormat
        pendingSafFormat = null
        if (uri != null && format != null) {
            scope.launch {
                exportingFormat = format
                val result = AppShareExporter.exportToUri(context, format, uri, language)
                exportingFormat = null
                result.onSuccess { exported ->
                    lastExportResult = exported
                    onShowMessage(
                        tr(
                            language,
                            "فایل ${exported.fileName} با موفقیت ذخیره شد.",
                            "Saved ${exported.fileName} successfully.",
                        ),
                    )
                }.onFailure { err ->
                    onShowMessage(
                        err.localizedMessage ?: tr(
                            language,
                            "خطا در ذخیره فایل برنامه.",
                            "Failed to save app package.",
                        ),
                    )
                }
            }
        }
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (shareExpanded) 1.4.dp else 1.dp,
            color = if (shareExpanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (shareExpanded) 3.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_share_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                onClick = { shareExpanded = !shareExpanded },
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (shareExpanded) 0.42f else 0.22f),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("settings_share_toggle"),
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
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = tr(language, "اشتراک‌گذاری و خروجی نصبی", "Share App & Export Package"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = tr(
                                language,
                                "ارسال مستقیم یا ذخیره فایل APK / XAPK / AAB",
                                "Direct send or save APK / XAPK / AAB to Downloads",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = tr(language, "باز یا بسته کردن", "Toggle share options"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.graphicsLayer { rotationZ = shareArrowRotation },
                    )
                }
            }

            AnimatedVisibility(
                visible = shareExpanded,
                enter = expandVertically(animationSpec = tween(220)) + fadeIn(animationSpec = tween(180)),
                exit = shrinkVertically(animationSpec = tween(180)) + fadeOut(animationSpec = tween(140)),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                    compatibilityReport?.let { report ->
                        val isUniversal = report.isUniversalStandalone
                        val pillColor = if (isUniversal) EmeraldPlay else RoyalGold
                        val statusText = if (isUniversal) {
                            tr(
                                language,
                                "بسته یکپارچه و سالم • آماده نصب روی سامسونگ، شیائومی و پردازنده‌های ARM32/ARM64/x86/x86_64 (Android 7+)",
                                "Verified Universal Standalone APK • Compatible with Samsung, Xiaomi & ARM/x86/x64 (Android 7+)",
                            )
                        } else {
                            tr(
                                language,
                                "نصب فعلی چندبخشی است (${report.splitCount} پارت) • برای جلوگیری از خطای «تجزیه بسته»، ارسال مستقیم به‌صورت XAPK کامل انجام می‌شود.",
                                "Device has a Split install (${report.splitCount} parts) • Direct Send auto-packages full XAPK to prevent Parse Errors.",
                            )
                        }
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = pillColor.copy(alpha = 0.11f),
                            border = BorderStroke(1.dp, pillColor.copy(alpha = 0.32f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_share_compatibility_badge"),
                        ) {
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            )
                        }
                    }

                    // Option 1: Direct Send
                    val directInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = {
                            if (isPreparingDirectShare || exportingFormat != null) return@Surface
                            scope.launch {
                                isPreparingDirectShare = true
                                val prepared = AppShareExporter.prepareSharePackage(context)
                                isPreparingDirectShare = false
                                prepared.onSuccess { pkg ->
                                    if (pkg.compatibility.isSplitInstall) {
                                        onShowMessage(
                                            tr(
                                                language,
                                                "چون نسخه این گوشی چندبخشی است، پکیج کامل XAPK جهت جلوگیری از خطای تجزیه بسته آماده شد.",
                                                "Split install detected: prepared complete XAPK bundle to avoid parse errors on receiver.",
                                            ),
                                        )
                                    }
                                    val chooser = AppShareExporter.buildShareChooserIntent(
                                        context = context,
                                        apkUri = pkg.uri,
                                        fileName = pkg.fileName,
                                        language = language,
                                        format = pkg.format,
                                    )
                                    runCatching {
                                        context.startActivity(chooser)
                                    }.onFailure {
                                        onShowMessage(
                                            tr(
                                                language,
                                                "برنامه‌ای برای اشتراک‌گذاری مستقیم پیدا نشد.",
                                                "No app available to handle direct sharing.",
                                            ),
                                        )
                                    }
                                }.onFailure { err ->
                                    onShowMessage(
                                        err.localizedMessage ?: tr(
                                            language,
                                            "آماده‌سازی فایل برنامه برای ارسال ناموفق بود.",
                                            "Failed to prepare app APK for sharing.",
                                        ),
                                    )
                                }
                            }
                        },
                        interactionSource = directInteraction,
                        shape = MaterialTheme.shapes.medium,
                        color = EmeraldPlay.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, EmeraldPlay.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .bouncyPressScale(directInteraction, pressedScale = 0.97f)
                            .testTag("settings_share_direct_button"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = EmeraldPlay.copy(alpha = 0.18f),
                                modifier = Modifier.size(38.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isPreparingDirectShare) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.5.dp,
                                            color = EmeraldPlay,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.SendToMobile,
                                            contentDescription = null,
                                            tint = EmeraldPlay,
                                        )
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr(language, "ارسال مستقیم", "Direct Send"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = tr(
                                        language,
                                        "باز کردن برنامه‌های ارسال مثل SHAREit، Quick Share، بلوتوث و...",
                                        "Open sharing apps such as SHAREit, Quick Share, Bluetooth, etc.",
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    // Option 2: Save File (reveals APK, XAPK, AAB)
                    val saveInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = { saveFormatsExpanded = !saveFormatsExpanded },
                        interactionSource = saveInteraction,
                        shape = MaterialTheme.shapes.medium,
                        color = LapisBlue.copy(alpha = if (saveFormatsExpanded) 0.16f else 0.10f),
                        border = BorderStroke(
                            width = if (saveFormatsExpanded) 1.5.dp else 1.dp,
                            color = LapisBlue.copy(alpha = 0.45f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .bouncyPressScale(saveInteraction, pressedScale = 0.97f)
                            .testTag("settings_share_save_button"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = LapisBlue.copy(alpha = 0.18f),
                                modifier = Modifier.size(38.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Download,
                                        contentDescription = null,
                                        tint = LapisBlue,
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr(language, "ذخیره فایل", "Save File"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = tr(
                                        language,
                                        "انتخاب فرمت APK، XAPK یا AAB و ذخیره خودکار در پوشه دانلود",
                                        "Choose APK, XAPK, or AAB and auto-save to Downloads",
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = tr(language, "نمایش فرمت‌ها", "Toggle formats"),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.graphicsLayer { rotationZ = saveArrowRotation },
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = saveFormatsExpanded,
                        enter = expandVertically(animationSpec = tween(220)) + fadeIn(animationSpec = tween(180)),
                        exit = shrinkVertically(animationSpec = tween(180)) + fadeOut(animationSpec = tween(140)),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = tr(
                                    language,
                                    "فرمت دلخواه را انتخاب کنید (ذخیره خودکار در پوشه Download حافظه داخلی):",
                                    "Pick a format (automatically saved inside internal Download folder):",
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                listOf(
                                    Triple(AppExportFormat.APK, tr(language, "نصب مستقیم", "Standard APK"), Icons.Rounded.InstallMobile to EmeraldPlay),
                                    Triple(AppExportFormat.XAPK, tr(language, "پکیج کامل", "Split Bundle"), Icons.Rounded.FolderZip to LapisBlue),
                                    Triple(AppExportFormat.AAB, tr(language, "بسته باندل", "App Bundle"), Icons.Rounded.Inventory2 to RoyalGold),
                                ).forEach { (format, subtitle, iconAndColor) ->
                                    AppExportFormatChip(
                                        format = format,
                                        subtitle = subtitle,
                                        icon = iconAndColor.first,
                                        accentColor = iconAndColor.second,
                                        isLoading = exportingFormat == format,
                                        enabled = exportingFormat == null && !isPreparingDirectShare,
                                        onClick = {
                                            scope.launch {
                                                exportingFormat = format
                                                val result = AppShareExporter.exportToDownloads(
                                                    context = context,
                                                    format = format,
                                                    language = language,
                                                )
                                                exportingFormat = null
                                                result.onSuccess { exported ->
                                                    lastExportResult = exported
                                                    val sizeLabel = Formatter.formatShortFileSize(context, exported.bytesWritten)
                                                    val extra = if (exported.splitWarningAttached) {
                                                        tr(
                                                            language,
                                                            " (نکته: این گوشی نصب Split دارد؛ برای نصب در گوشی دیگر فرمت XAPK کامل‌تر است)",
                                                            " (Note: device uses Split install; XAPK is recommended for other phones)",
                                                        )
                                                    } else ""
                                                    onShowMessage(
                                                        tr(
                                                            language,
                                                            "فایل ${exported.fileName} ($sizeLabel) در پوشه دانلود ذخیره شد.$extra",
                                                            "Saved ${exported.fileName} ($sizeLabel) to Downloads.$extra",
                                                        ),
                                                    )
                                                }.onFailure { err ->
                                                    if (err is NeedsDocumentCreateException) {
                                                        pendingSafFormat = err.format
                                                        safCreateLauncher.launch(err.suggestedFileName)
                                                    } else {
                                                        onShowMessage(
                                                            err.localizedMessage ?: tr(
                                                                language,
                                                                "خطا در ذخیره فایل ${format.label}.",
                                                                "Failed to save ${format.label} file.",
                                                            ),
                                                        )
                                                    }
                                                }
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("settings_export_${format.name.lowercase()}"),
                                    )
                                }
                            }

                            lastExportResult?.let { saved ->
                                val sizeLabel = Formatter.formatShortFileSize(context, saved.bytesWritten)
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = EmeraldPlay.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, EmeraldPlay.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("settings_export_result_banner"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = EmeraldPlay,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = tr(
                                                language,
                                                "ذخیره شد (${saved.format.label} • $sizeLabel): ${saved.savedLocationLabel}",
                                                "Saved (${saved.format.label} • $sizeLabel): ${saved.savedLocationLabel}",
                                            ),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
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
}

@Composable
private fun AppExportFormatChip(
    format: AppExportFormat,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    isLoading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember(format) { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = MaterialTheme.shapes.medium,
        color = accentColor.copy(alpha = 0.12f),
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.45f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .bouncyPressScale(interaction, pressedScale = 0.94f),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    strokeWidth = 2.4.dp,
                    color = accentColor,
                    modifier = Modifier.size(22.dp),
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = format.label,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp),
                )
            }
            Text(
                text = format.label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun SettingsResetCard(
    language: AppLanguage,
    expanded: Boolean,
    onToggle: () -> Unit,
    onResetStats: () -> Unit,
    onResetCustomizationDefaults: () -> Unit,
) {
    var showResetStatsDialog by remember { mutableStateOf(false) }
    var showResetStyleDialog by remember { mutableStateOf(false) }

    SettingsAccordionCard(
        title = tr(language, "بازنشانی تنظیمات و داده‌ها", "Reset Settings & Data"),
        summary = tr(
            language,
            "بازگردانی ظاهر، فونت و صدا یا پاک‌سازی آمار و کارنامه",
            "Restore default appearance/audio or clear game report & stats",
        ),
        icon = Icons.Rounded.RestartAlt,
        accentColor = MaterialTheme.colorScheme.error,
        expanded = expanded,
        onToggle = onToggle,
        toggleTestTag = "settings_reset_toggle",
        cardTestTag = "settings_reset_card",
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { showResetStyleDialog = true },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_reset_customization_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(tr(language, "بازگردانی ظاهر، فونت و صدا به حالت پیش‌فرض", "Restore Default Look, Font & Audio"))
            }

            OutlinedButton(
                onClick = { showResetStatsDialog = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_reset_stats_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(tr(language, "بازنشانی آمار و کارنامه بازی", "Reset Game Report & Stats"))
            }
        }
    }

    if (showResetStatsDialog) {
        AlertDialog(
            onDismissRequest = { showResetStatsDialog = false },
            title = { Text(trTone(language, "بازنشانی آمار و کارنامه", "پاک کردن کلِ سابقه؟ 🧹😂", "Reset Report & Stats")) },
            text = {
                Text(
                    trTone(
                        language,
                        "آیا مطمئن هستید که می‌خواهید آمار برد، تساوی، باخت و تحلیل حروف کارنامه خود را صفر کنید؟",
                        "مطمئنی می‌خوای همه برد و باختا و کل کارنامتو بندازی تو سطل آشغال و از صفر شروع کنی؟ 🗑️",
                        "Are you sure you want to reset wins, draws, losses, scores, and your letter report card?",
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetStats()
                        showResetStatsDialog = false
                    },
                ) {
                    Text(trTone(language, "بله، پاک کن", "آره، بسوزون بره!", "Yes, Reset"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetStatsDialog = false }) {
                    Text(trTone(language, "انصراف", "دست نگه دار! 😅", "Cancel"))
                }
            },
        )
    }

    if (showResetStyleDialog) {
        AlertDialog(
            onDismissRequest = { showResetStyleDialog = false },
            title = { Text(trTone(language, "بازگردانی تنظیمات ظاهری", "برگشت به قیافه کارخونه 🎨", "Restore Appearance Defaults")) },
            text = {
                Text(
                    trTone(
                        language,
                        "فونت، اندازه متن، پالت رنگی، گوشه کارت‌ها و بلندی صدا به حالت پیش‌فرض بازمی‌گردند (آمار و کارنامه حفظ می‌شود).",
                        "رنگ و فونت و قیافه برنامه برمی‌گرده به روز اولِ کارخونه! (خیالت راحت، رکورد و کارنامه‌ات سر جاش می‌مونه 😎)",
                        "Font, text size, color palette, corner style, and audio levels will reset to defaults (game report & stats remain safe).",
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetCustomizationDefaults()
                        showResetStyleDialog = false
                    },
                ) {
                    Text(trTone(language, "بازگردانی", "برش گردون به کارخونه!", "Restore"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetStyleDialog = false }) {
                    Text(trTone(language, "انصراف", "بی‌خیال", "Cancel"))
                }
            },
        )
    }
}
