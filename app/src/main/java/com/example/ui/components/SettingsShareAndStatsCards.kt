package com.example.ui.components

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.SendToMobile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private sealed interface ProtectedShareAction {
    data object DirectSend : ProtectedShareAction
}

@Composable
fun AppShareSettingsCard(
    language: AppLanguage,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()

    var shareExpanded by rememberSaveable { mutableStateOf(false) }
    var saveFormatsExpanded by rememberSaveable { mutableStateOf(false) }
    var isPreparingDirectShare by remember { mutableStateOf(false) }
    var isResolvingGitHubUrl by remember { mutableStateOf(false) }
    var isDownloadingGitHubApk by remember { mutableStateOf(false) }
    var gitHubDownloadBytes by remember { mutableLongStateOf(0L) }
    var gitHubTotalBytes by remember { mutableLongStateOf(-1L) }
    var exportingFormat by remember { mutableStateOf<AppExportFormat?>(null) }
    var pendingSafFormat by remember { mutableStateOf<AppExportFormat?>(null) }
    var pendingProtectedShareAction by remember { mutableStateOf<ProtectedShareAction?>(null) }
    var lastExportResult by remember { mutableStateOf<AppExportResult?>(null) }
    val compatibilityReport = remember(context) {
        AppShareExporter.inspectInstalledCompatibility(context).getOrNull()
    }

    fun shareCleanGitHubApkLink() {
        if (isResolvingGitHubUrl || isDownloadingGitHubApk) return
        scope.launch {
            isResolvingGitHubUrl = true
            val url = AppShareExporter.resolveCleanGitHubApkUrl(BuildConfig.VERSION_NAME)
            isResolvingGitHubUrl = false
            val intent = AppShareExporter.buildGitHubApkLinkShareIntent(
                language = language,
                downloadUrl = url,
            )
            if (!AppShareExporter.launchChooserSafely(context, intent)) {
                runCatching { uriHandler.openUri(url) }.onFailure { onShowMessage(url) }
            }
        }
    }

    fun executeDownloadGitHubApk() {
        if (isDownloadingGitHubApk || isPreparingDirectShare || exportingFormat != null) return
        scope.launch {
            isDownloadingGitHubApk = true
            gitHubDownloadBytes = 0L
            gitHubTotalBytes = -1L
            val result = AppShareExporter.downloadCleanGitHubApkToDownloads(
                context = context,
                language = language,
                currentVersion = BuildConfig.VERSION_NAME,
                onProgress = { downloaded, total ->
                    scope.launch {
                        gitHubDownloadBytes = downloaded
                        gitHubTotalBytes = total
                    }
                },
            )
            withContext(Dispatchers.Main) {
                isDownloadingGitHubApk = false
                result.onSuccess { exported ->
                    lastExportResult = exported
                    val sizeLabel = Formatter.formatShortFileSize(context, exported.bytesWritten)
                    onShowMessage(
                        tr(
                            language,
                            "نسخه آزاد و منفعل گیت‌هاب (${exported.fileName} • $sizeLabel) در پوشه دانلود ذخیره شد.",
                            "Clean Play-passive GitHub APK (${exported.fileName} • $sizeLabel) saved to Downloads.",
                        ),
                    )
                }.onFailure { err ->
                    onShowMessage(
                        err.localizedMessage ?: tr(
                            language,
                            "دانلود نسخه آزاد گیت‌هاب ناموفق بود؛ صفحه Releases گیت‌هاب را بررسی کنید.",
                            "Failed to download clean GitHub APK; check GitHub Releases.",
                        ),
                    )
                }
            }
        }
    }

    fun executeDirectSend() {
        if (isPreparingDirectShare || isDownloadingGitHubApk || exportingFormat != null) return
        scope.launch {
            isPreparingDirectShare = true
            val prepared = AppShareExporter.prepareSharePackage(context, wrapAsSafeZip = false)
            isPreparingDirectShare = false
            prepared.onSuccess { pkg ->
                if (pkg.compatibility.isSplitInstall) {
                    onShowMessage(
                        tr(
                            language,
                            "چون نسخه فعلی این گوشی چندبخشی است، پکیج کامل XAPK جهت جلوگیری از خطای تجزیه آماده شد.",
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
                    isZipWrapped = false,
                )
                if (!AppShareExporter.launchChooserSafely(context, chooser)) {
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
    }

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

    fun executeSaveFormat(format: AppExportFormat) {
        if (exportingFormat != null || isPreparingDirectShare || isDownloadingGitHubApk) return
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
                        " (نکته: این گوشی نصب Split دارد؛ از XAPK یا بخش گیت‌هاب استفاده کنید)",
                        " (Note: device has a Split install; use XAPK or the GitHub section)",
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

    Game3DSurfaceCard(
        cornerRadius = 20.dp,
        lipHeight = if (shareExpanded) 4.dp else 3.dp,
        contentPadding = 14.dp,
        infoTitle = tr(language, "راهنمای اشتراک‌گذاری و خروجی نصبی", "App Share & Package Export Guide"),
        infoBody = tr(
            language,
            "ارسال مستقیم برنامه به گوشی دوستان و ذخیره فایل در دو نسخه مجزا: «گوگل‌پلی (نسخه اورجینال)» با فرمت‌های APK/XAPK/AAB و «گیت‌هاب (نسخه کاملاً منفعل از گوگل‌پلی)» برای نصب بدون خطا روی هر گوشی.",
            "Direct-send the app to nearby devices or save packages in two dedicated modes: Google Play (Original device APK/XAPK/AAB) and GitHub (Clean Play-Passive release for error-free installation on any phone).",
        ),
        infoHighlights = listOf(
            tr(language, "گوگل‌پلی: ذخیره مستقیم نسخه اورجینال دستگاه", "Google Play: original APK / XAPK / AAB export"),
            tr(language, "گیت‌هاب: نسخه کاملاً منفعل و بدون ارجاع به گوگل‌پلی", "GitHub: clean Play-passive APK download & share"),
        ),
        infoTestTag = "settings_share_info_btn",
        modifier = Modifier.testTag("settings_share_card"),
    ) {
            Surface(
                onClick = { shareExpanded = !shareExpanded },
                shape = MaterialTheme.shapes.medium,
                color = if (shareExpanded) cardInnerSurfaceColor(MaterialTheme.colorScheme.primary, 0.2f) else cardInnerSurfaceColor(),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("settings_share_toggle"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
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
                                "ارسال مستقیم یا ذخیره فایل در دو نسخه گوگل‌پلی (اورجینال) و گیت‌هاب (منفعل)",
                                "Direct send or save Google Play (Original) & GitHub (Play-Passive) builds",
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

                    // Option 1: Direct Send (All-CPU APK / XAPK with */* MIME + URI grants)
                    val directInteraction = remember { MutableInteractionSource() }
                    val visibleEmerald = cardSurfaceAccent(EmeraldPlay)
                    val visibleLapis = cardSurfaceAccent(LapisBlue)
                    val visibleGold = cardSurfaceAccent(RoyalGold)
                    Surface(
                        onClick = {
                            if (compatibilityReport?.requiresShareGuardForSecondPhone == true) {
                                pendingProtectedShareAction = ProtectedShareAction.DirectSend
                            } else {
                                executeDirectSend()
                            }
                        },
                        interactionSource = directInteraction,
                        shape = MaterialTheme.shapes.medium,
                        color = cardInnerSurfaceColor(visibleEmerald, 0.14f),
                        border = BorderStroke(1.dp, visibleEmerald.copy(alpha = 0.55f)),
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
                                color = visibleEmerald.copy(alpha = 0.22f),
                                modifier = Modifier.size(38.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isPreparingDirectShare) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.5.dp,
                                            color = visibleEmerald,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.SendToMobile,
                                            contentDescription = null,
                                            tint = visibleEmerald,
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
                                        "ارسال APK یکپارچه (همه پردازنده‌ها و اندروید ۷–۱۶) در SHAREit، Quick Share، بلوتوث و...",
                                        "Send All-CPU Universal APK (Android 7–16) via SHAREit, Quick Share, Bluetooth, etc.",
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    // Option 2: Save File (Splits into Google Play Original & GitHub Play-Passive)
                    val saveInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = { saveFormatsExpanded = !saveFormatsExpanded },
                        interactionSource = saveInteraction,
                        shape = MaterialTheme.shapes.medium,
                        color = cardInnerSurfaceColor(visibleLapis, if (saveFormatsExpanded) 0.18f else 0.12f),
                        border = BorderStroke(
                            width = if (saveFormatsExpanded) 1.5.dp else 1.dp,
                            color = visibleLapis.copy(alpha = 0.55f),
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
                                color = visibleLapis.copy(alpha = 0.22f),
                                modifier = Modifier.size(38.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Download,
                                        contentDescription = null,
                                        tint = visibleLapis,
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
                                        "انتخاب بین نسخه اورجینال گوگل‌پلی و نسخه منفعل گیت‌هاب",
                                        "Choose Google Play (Original) or GitHub (Play-Passive)",
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = tr(language, "نمایش بخش‌های ذخیره", "Toggle save sections"),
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
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            // Section 1: Google Play — Original Version
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = cardInnerSurfaceColor(visibleLapis, 0.14f),
                                border = BorderStroke(1.2.dp, visibleLapis.copy(alpha = 0.52f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_save_google_play_section"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        GooglePlayLogoBadge(size = 38.dp)
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Text(
                                                    text = tr(language, "گوگل‌پلی", "Google Play"),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = visibleLapis.copy(alpha = 0.22f),
                                                    border = BorderStroke(0.8.dp, visibleLapis.copy(alpha = 0.5f)),
                                                ) {
                                                    Text(
                                                        text = tr(language, "نسخه اورجینال", "Original"),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = visibleLapis,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                    )
                                                }
                                            }
                                            Text(
                                                text = tr(
                                                    language,
                                                    "ذخیره فایل نصبی فعلی دستگاه در پوشه Download حافظه داخلی",
                                                    "Save this device's original installed package directly to Downloads",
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
                                        listOf(
                                            Triple(AppExportFormat.APK, tr(language, "همه CPU و اندروید", "All-CPU APK"), Icons.Rounded.InstallMobile to EmeraldPlay),
                                            Triple(AppExportFormat.XAPK, tr(language, "پکیج XAPK", "XAPK Bundle"), Icons.Rounded.FolderZip to LapisBlue),
                                            Triple(AppExportFormat.AAB, tr(language, "بسته باندل", "App Bundle"), Icons.Rounded.Inventory2 to RoyalGold),
                                        ).forEach { (format, subtitle, iconAndColor) ->
                                            AppExportFormatChip(
                                                format = format,
                                                subtitle = subtitle,
                                                icon = iconAndColor.first,
                                                accentColor = iconAndColor.second,
                                                isLoading = exportingFormat == format,
                                                enabled = exportingFormat == null && !isPreparingDirectShare && !isDownloadingGitHubApk,
                                                onClick = { executeSaveFormat(format) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("settings_export_${format.name.lowercase()}"),
                                            )
                                        }
                                    }
                                }
                            }

                            // Section 2: GitHub — Fully Play-Passive Version
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = cardInnerSurfaceColor(visibleGold, 0.14f),
                                border = BorderStroke(1.2.dp, visibleGold.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_save_github_section"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        GitHubLogoBadge(size = 38.dp)
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Text(
                                                    text = tr(language, "گیت‌هاب", "GitHub"),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = visibleEmerald.copy(alpha = 0.22f),
                                                    border = BorderStroke(0.8.dp, visibleEmerald.copy(alpha = 0.5f)),
                                                ) {
                                                    Text(
                                                        text = tr(language, "کاملاً منفعل از گوگل‌پلی", "Play-Passive"),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = visibleEmerald,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                    )
                                                }
                                            }
                                            Text(
                                                text = tr(
                                                    language,
                                                    "نسخه آزاد بدون قفل و ارجاع به گوگل‌پلی برای نصب مطمئن در گوشی شخص دیگر",
                                                    "Clean Play-free universal APK from GitHub Releases for any second phone",
                                                ),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }

                                    Button(
                                        onClick = { executeDownloadGitHubApk() },
                                        enabled = !isDownloadingGitHubApk && exportingFormat == null && !isPreparingDirectShare,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = EmeraldPlay,
                                            contentColor = Color.White,
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .testTag("settings_export_github_apk"),
                                    ) {
                                        if (isDownloadingGitHubApk) {
                                            CircularProgressIndicator(
                                                strokeWidth = 2.2.dp,
                                                color = Color.White,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            val dlText = if (gitHubTotalBytes > 0L) {
                                                val done = Formatter.formatShortFileSize(context, gitHubDownloadBytes)
                                                val total = Formatter.formatShortFileSize(context, gitHubTotalBytes)
                                                tr(language, "در حال دانلود ($done / $total)...", "Downloading ($done / $total)...")
                                            } else if (gitHubDownloadBytes > 0L) {
                                                val done = Formatter.formatShortFileSize(context, gitHubDownloadBytes)
                                                tr(language, "در حال دانلود ($done)...", "Downloading ($done)...")
                                            } else {
                                                tr(language, "در حال دریافت APK آزاد از گیت‌هاب...", "Fetching clean GitHub APK...")
                                            }
                                            Text(
                                                text = dlText,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Rounded.Download,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = tr(
                                                    language,
                                                    "دانلود و ذخیره APK آزاد گیت‌هاب",
                                                    "Download & Save Play-Passive APK",
                                                ),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        OutlinedButton(
                                            onClick = { shareCleanGitHubApkLink() },
                                            enabled = !isResolvingGitHubUrl && !isDownloadingGitHubApk,
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                            border = BorderStroke(1.dp, visibleGold.copy(alpha = 0.65f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .testTag("settings_share_github_link_button"),
                                        ) {
                                            if (isResolvingGitHubUrl) {
                                                CircularProgressIndicator(
                                                    strokeWidth = 2.dp,
                                                    color = visibleGold,
                                                    modifier = Modifier.size(14.dp),
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Rounded.Share,
                                                    contentDescription = null,
                                                    tint = visibleGold,
                                                    modifier = Modifier.size(15.dp),
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = tr(language, "ارسال لینک گیت‌هاب", "Share GitHub Link"),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = visibleGold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }

                                        OutlinedButton(
                                            onClick = {
                                                runCatching { uriHandler.openUri(AppShareExporter.GITHUB_RELEASES_URL) }
                                                    .onFailure { onShowMessage(AppShareExporter.GITHUB_RELEASES_URL) }
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                            border = BorderStroke(1.dp, visibleLapis.copy(alpha = 0.65f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .testTag("settings_open_github_releases_button"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                                contentDescription = null,
                                                tint = visibleLapis,
                                                modifier = Modifier.size(15.dp),
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = tr(language, "صفحه Releases", "GitHub Releases"),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = visibleLapis,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }

                            lastExportResult?.let { saved ->
                                val sizeLabel = Formatter.formatShortFileSize(context, saved.bytesWritten)
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = cardInnerSurfaceColor(visibleEmerald, 0.16f),
                                    border = BorderStroke(1.dp, visibleEmerald.copy(alpha = 0.48f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("settings_export_result_banner"),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = visibleEmerald,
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

                                        if (saved.format == AppExportFormat.XAPK) {
                                            Text(
                                                text = tr(
                                                    language,
                                                    "طبق قوانین امنیتی گوگل‌پلی، فایل XAPK بدون نصب‌کننده پنهان ذخیره می‌شود. برای نصب فوری با ZArchiver یا SAI باز کنید (یا در گوشی‌هایی که نسخه ۶۷ به بعد دارند مستقیماً از APK جامع استفاده کنید).",
                                                    "Per Google Play safety rules, XAPK saves cleanly without an embedded dropper APK. Tap Open with XAPK Installer / Files below, or use Universal APK on v67+ installs.",
                                                ),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }

                                        saved.contentUri?.let { uri ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                OutlinedButton(
                                                    onClick = {
                                                        val openIntent = AppShareExporter.buildOpenExportedFileIntent(
                                                            context = context,
                                                            exported = saved,
                                                            language = language,
                                                        )
                                                        if (openIntent == null || !AppShareExporter.launchChooserSafely(context, openIntent)) {
                                                            onShowMessage(
                                                                tr(
                                                                    language,
                                                                    "برنامه‌ای برای باز کردن ${saved.format.label} پیدا نشد؛ از پوشه Download باز کنید.",
                                                                    "No viewer found for ${saved.format.label}; open it from your Downloads app.",
                                                                ),
                                                            )
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(10.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                    border = BorderStroke(1.dp, visibleEmerald.copy(alpha = 0.65f)),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("settings_export_open_button"),
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.InstallMobile,
                                                        contentDescription = null,
                                                        tint = visibleEmerald,
                                                        modifier = Modifier.size(16.dp),
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = tr(language, "باز کردن / نصب", "Open / Install"),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = visibleEmerald,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                }

                                                OutlinedButton(
                                                    onClick = {
                                                        val shareChooser = AppShareExporter.buildShareChooserIntent(
                                                            context = context,
                                                            apkUri = uri,
                                                            fileName = saved.fileName,
                                                            language = language,
                                                            format = saved.format,
                                                            isZipWrapped = false,
                                                        )
                                                        if (!AppShareExporter.launchChooserSafely(context, shareChooser)) {
                                                            onShowMessage(
                                                                tr(
                                                                    language,
                                                                    "برنامه‌ای برای ارسال فایل پیدا نشد.",
                                                                    "No app found to share this file.",
                                                                ),
                                                            )
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(10.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                    border = BorderStroke(1.dp, visibleLapis.copy(alpha = 0.65f)),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("settings_export_share_saved_button"),
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Share,
                                                        contentDescription = null,
                                                        tint = visibleLapis,
                                                        modifier = Modifier.size(16.dp),
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = tr(language, "ارسال فایل", "Share File"),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = visibleLapis,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                }
                                            }
                                        }

                                        if (saved.format == AppExportFormat.XAPK) {
                                            OutlinedButton(
                                                onClick = {
                                                    val intent = Intent(
                                                        Intent.ACTION_VIEW,
                                                        Uri.parse(AppShareExporter.XAPK_INSTALLER_PLAY_SEARCH_URL),
                                                    )
                                                    if (!AppShareExporter.launchChooserSafely(context, intent)) {
                                                        runCatching {
                                                            uriHandler.openUri(AppShareExporter.XAPK_INSTALLER_PLAY_SEARCH_URL)
                                                        }
                                                    }
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                border = BorderStroke(1.dp, visibleLapis.copy(alpha = 0.55f)),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("settings_export_get_xapk_installer_button"),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                                    contentDescription = null,
                                                    tint = visibleLapis,
                                                    modifier = Modifier.size(15.dp),
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = tr(
                                                        language,
                                                        "دریافت نصب‌کننده معتبر XAPK از گوگل‌پلی",
                                                        "Get Trusted XAPK Installer on Google Play",
                                                    ),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = visibleLapis,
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

    pendingProtectedShareAction?.let { pendingAction ->
        val hasLock = compatibilityReport?.hasPlayIntegrityLock == true
        val isSplit = compatibilityReport?.isSplitInstall == true
        AlertDialog(
            onDismissRequest = { pendingProtectedShareAction = null },
            modifier = Modifier.testTag("settings_share_guard_dialog"),
            title = {
                Text(
                    text = tr(
                        language,
                        if (hasLock) "محافظت یکپارچگی گوگل‌پلی (Pairip) شناسایی شد" else "نصب چندبخشی (Split) شناسایی شد",
                        if (hasLock) "Google Play Integrity Lock (Pairip) Detected" else "Split Package Detected",
                    ),
                    fontWeight = FontWeight.ExtraBold,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = tr(
                            language,
                            if (hasLock) {
                                "فایل نصبی فعلی این گوشی دارای محافظت خودکار گوگل‌پلی است؛ اگر مستقیم بفرستید یا ذخیره کنید، گوشی نفر دوم هنگام اجرا خطای «دریافت این برنامه از Play» می‌گیرد. برای اجرای تضمینی بدون هیچ محدودیتی روی گوشی دوم، یکی از لینک‌های آزاد یا فروشگاهی زیر را بفرستید:"
                            } else {
                                "نصب فعلی گوشی به‌صورت چندپارت (${compatibilityReport?.splitCount ?: 0} پارت) است. برای اجرای بدون خطا و کامل روی گوشی دوم، ارسال لینک APK آزاد گیت‌هاب یا فروشگاه را پیشنهاد می‌کنیم:"
                            },
                            if (hasLock) {
                                "This installed APK carries Google Play's Pairip protection. Sending/saving it directly will show 'Get this app from Play' on the receiver phone. Send a clean release or store link below for guaranteed install:"
                            } else {
                                "This device uses a Split install (${compatibilityReport?.splitCount ?: 0} parts). Sharing the Clean GitHub APK or Store link guarantees smooth installation on the receiver phone:"
                            },
                        ),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Button(
                        onClick = {
                            pendingProtectedShareAction = null
                            shareCleanGitHubApkLink()
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("share_guard_github_apk_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tr(language, "ارسال لینک APK آزاد گیت‌هاب (تضمین اجرا)", "Share Clean GitHub APK Link"),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                pendingProtectedShareAction = null
                                val intent = AppShareExporter.buildCafeBazaarLinkShareIntent(context, language)
                                if (!AppShareExporter.launchChooserSafely(context, intent)) {
                                    onShowMessage(AppShareExporter.cafeBazaarAppUrl(context.packageName))
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("share_guard_bazaar_button"),
                        ) {
                            Text(
                                text = tr(language, "لینک کافه‌بازار", "Cafe Bazaar"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                pendingProtectedShareAction = null
                                val intent = AppShareExporter.buildPlayStoreLinkShareIntent(context, language)
                                if (!AppShareExporter.launchChooserSafely(context, intent)) {
                                    onShowMessage(AppShareExporter.playStoreAppUrl(context.packageName))
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("share_guard_play_button"),
                        ) {
                            Text(
                                text = tr(language, "لینک گوگل‌پلی", "Google Play"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                            )
                        }
                    }
                }
            },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                pendingProtectedShareAction = null
                                executeDirectSend()
                            },
                            modifier = Modifier.testTag("share_guard_continue_local_button"),
                        ) {
                            Text(
                                text = tr(
                                    language,
                                    if (isSplit) "ادامه به‌صورت فایل محلی" else "ادامه ارسال فایل فعلی",
                                    "Continue with local file anyway",
                                ),
                            )
                        }
                    },
            dismissButton = {
                TextButton(
                    onClick = { pendingProtectedShareAction = null },
                    modifier = Modifier.testTag("share_guard_cancel_button"),
                ) {
                    Text(tr(language, "انصراف", "Cancel"))
                }
            },
        )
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
    val safeAccent = cardSurfaceAccent(accentColor)
    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = MaterialTheme.shapes.medium,
        color = cardInnerSurfaceColor(safeAccent, 0.16f),
        border = BorderStroke(1.2.dp, safeAccent.copy(alpha = 0.55f)),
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
                    color = safeAccent,
                    modifier = Modifier.size(22.dp),
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = format.label,
                    tint = safeAccent,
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
        infoTitle = tr(language, "راهنمای بازنشانی تنظیمات و آمار", "Reset Defaults & Stats Guide"),
        infoBody = tr(
            language,
            "می‌توانید فقط ظاهر، فونت و صدا را به حالت کارخانه برگردانید (بدون پاک شدن سابقه بازی) یا در صورت نیاز کل کارنامه و آمار برد و باخت خود را از صفر ریست کنید.",
            "Choose whether to restore default theme, font & audio (keeping your match history safe) or permanently wipe your stats & Report Card to start fresh.",
        ),
        infoHighlights = listOf(
            tr(language, "هر دو عملیات دارای پنجره تایید ایمنی هستند", "Both actions ask for confirmation before applying"),
        ),
        infoTestTag = "settings_reset_info_btn",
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
