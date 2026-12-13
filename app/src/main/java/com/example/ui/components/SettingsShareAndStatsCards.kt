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
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import kotlinx.coroutines.launch

private sealed interface ProtectedShareAction {
    data class DirectSend(val wrapAsSafeZip: Boolean) : ProtectedShareAction
    data class SaveFormat(val format: AppExportFormat) : ProtectedShareAction
}

@Composable
fun AppShareSettingsCard(
    language: AppLanguage,
    playPassiveMode: Boolean = true,
    onSetPlayPassiveMode: (Boolean) -> Unit = {},
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()

    var shareExpanded by rememberSaveable { mutableStateOf(false) }
    var saveFormatsExpanded by rememberSaveable { mutableStateOf(false) }
    var isPreparingDirectShare by remember { mutableStateOf(false) }
    var isPreparingZipShare by remember { mutableStateOf(false) }
    var isResolvingGitHubUrl by remember { mutableStateOf(false) }
    var exportingFormat by remember { mutableStateOf<AppExportFormat?>(null) }
    var pendingSafFormat by remember { mutableStateOf<AppExportFormat?>(null) }
    var pendingProtectedShareAction by remember { mutableStateOf<ProtectedShareAction?>(null) }
    var lastExportResult by remember { mutableStateOf<AppExportResult?>(null) }
    val compatibilityReport = remember(context) {
        AppShareExporter.inspectInstalledCompatibility(context).getOrNull()
    }

    fun shareCleanGitHubApkLink() {
        if (isResolvingGitHubUrl) return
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

    fun executeDirectSend(wrapAsSafeZip: Boolean) {
        if (isPreparingDirectShare || isPreparingZipShare || exportingFormat != null) return
        scope.launch {
            if (wrapAsSafeZip) isPreparingZipShare = true else isPreparingDirectShare = true
            val prepared = AppShareExporter.prepareSharePackage(context, wrapAsSafeZip = wrapAsSafeZip)
            if (wrapAsSafeZip) isPreparingZipShare = false else isPreparingDirectShare = false
            prepared.onSuccess { pkg ->
                if (!wrapAsSafeZip && pkg.compatibility.isSplitInstall) {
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
                    isZipWrapped = wrapAsSafeZip,
                )
                if (!AppShareExporter.launchChooserSafely(context, chooser)) {
                    onShowMessage(
                        tr(
                            language,
                            if (wrapAsSafeZip) "برنامه‌ای برای اشتراک‌گذاری فایل ZIP پیدا نشد." else "برنامه‌ای برای اشتراک‌گذاری مستقیم پیدا نشد.",
                            if (wrapAsSafeZip) "No app available to share ZIP file." else "No app available to handle direct sharing.",
                        ),
                    )
                }
            }.onFailure { err ->
                onShowMessage(
                    err.localizedMessage ?: tr(
                        language,
                        if (wrapAsSafeZip) "ساخت فایل ZIP امن برای ارسال ناموفق بود." else "آماده‌سازی فایل برنامه برای ارسال ناموفق بود.",
                        if (wrapAsSafeZip) "Failed to create safe-share ZIP." else "Failed to prepare app APK for sharing.",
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
        if (exportingFormat != null || isPreparingDirectShare || isPreparingZipShare) return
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
                        " (نکته: این گوشی نصب Split دارد؛ از XAPK یا APK آزاد گیت‌هاب استفاده کنید)",
                        " (Note: device has a Split install; use XAPK or a clean GitHub APK)",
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
            "ارسال مستقیم فایل کامل نصبی یا لینک به گوشی دوستان، ذخیره نسخه جامع All-CPU در پوشه دانلود، ساخت ZIP امن، و کنترل «حالت کاملاً منفعل گوگل‌پلی» برای اجرا بدون محدودیت روی گوشی‌های دیگر.",
            "Share complete installers or clean Store/GitHub links, export universal All-CPU APK/XAPK/AAB or Safe ZIP to Downloads, and manage Google Play Passive Mode to avoid second-phone Play restrictions.",
        ),
        infoHighlights = listOf(
            tr(language, "پشتیبانی کامل از تمام پردازنده‌ها و اندروید ۷ تا ۱۶", "Full All-CPU (ARMv7/64, x86/64) Android 7–16 compatibility"),
            tr(language, "تشخیص هوشمند قفل گوگل‌پلی و نسخه کافه‌بازار", "Detects Play Pairip lock & Cafe Bazaar clean packages"),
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
                                "ارسال و ذخیره امن در کافه‌بازار و گوگل‌پلی (حالت کاملاً منفعل، ZIP امن و لینک نسخه آزاد)",
                                "Safe Cafe Bazaar & Google Play sharing (Play-passive mode, Safe ZIP, APK/XAPK/AAB & clean links)",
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

                    // Google Play Passive Mode Toggle (independent from Play services & background restrictions)
                    val passiveAccent = cardSurfaceAccent(if (playPassiveMode) EmeraldPlay else LapisBlue)
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = cardInnerSurfaceColor(passiveAccent, 0.14f),
                        border = BorderStroke(1.dp, passiveAccent.copy(alpha = 0.48f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_play_passive_card"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Security,
                                    contentDescription = null,
                                    tint = passiveAccent,
                                    modifier = Modifier.size(22.dp),
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = tr(
                                            language,
                                            "حالت کاملاً منفعل و مستقل از گوگل‌پلی",
                                            "Google Play Passive Mode",
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = tr(
                                            language,
                                            "قطع تمام بررسی‌ها و همگام‌سازی‌های خودکار گوگل‌پلی در پس‌زمینه تا برنامه روی گوشی‌های کافه‌بازار، ارسال‌شده یا بدون سرویس گوگل بدون هیچ محدودیتی اجرا شود.",
                                            "Disables automatic background Google Play checks & sync so Bazaar, sideloaded, and Play-free phones run with zero Play dependencies.",
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Switch(
                                checked = playPassiveMode,
                                onCheckedChange = onSetPlayPassiveMode,
                                modifier = Modifier.testTag("settings_play_passive_toggle"),
                            )
                        }
                    }

                    compatibilityReport?.let { report ->
                        val isUniversal = report.isUniversalStandalone
                        val isPlayStore = report.isPlayStoreInstall
                        val isBazaar = report.isBazaarInstall
                        val hasIntegrityLock = report.hasPlayIntegrityLock
                        val pillColor = cardSurfaceAccent(
                            if (report.isCleanUniversalShareSafe && !isPlayStore) EmeraldPlay else RoyalGold,
                        )
                        val abiText = report.abiSummaryLabel(language)
                        val installedSizeLabel = Formatter.formatShortFileSize(context, report.apkBytes)
                        val statusText = when {
                            hasIntegrityLock -> tr(
                                language,
                                "هشدار قفل گوگل‌پلی (Pairip): درون فایل فعلی گوشی نشانگر محافظت یکپارچگی گوگل‌پلی وجود دارد ($abiText • $installedSizeLabel). ارسال یا ذخیره مستقیم این فایل روی گوشی نفر دوم خطای «دریافت این برنامه از Play» می‌دهد؛ برای ارسال تضمینی از «APK آزاد گیت‌هاب» یا «لینک بازار / گوگل‌پلی» استفاده کنید (توسعه‌دهنده در Play Console گزینه Automatic integrity protection را خاموش کند).",
                                "Play Pairip Lock Detected: This installed binary contains Google Play integrity protection ($abiText • $installedSizeLabel). Sending/saving it directly triggers 'Get this app from Play' on a second phone—share the Clean GitHub APK, Cafe Bazaar, or Play link below (or disable Automatic integrity protection in Play Console).",
                            )
                            !isUniversal && isPlayStore -> tr(
                                language,
                                "نصب چندبخشی گوگل‌پلی (${report.splitCount} پارت • $installedSizeLabel پایه): روی گوشی دوم فقط با لینک گوگل‌پلی، لینک کافه‌بازار یا APK آزاد گیت‌هاب بدون خطا اجرا می‌شود.",
                                "Split Google Play Install (${report.splitCount} parts • $installedSizeLabel base): Share the Clean GitHub APK, Bazaar, or Play link so the second phone runs without restrictions.",
                            )
                            !isUniversal && isBazaar -> tr(
                                language,
                                "نصب چندبخشی کافه‌بازار (${report.splitCount} پارت • $installedSizeLabel پایه): بدون قفل Pairip گوگل‌پلی است؛ ارسال مستقیم به‌صورت XAPK انجام می‌شود و یا لینک کافه‌بازار / APK آزاد گیت‌هاب را بفرستید.",
                                "Split Cafe Bazaar Install (${report.splitCount} parts • $installedSizeLabel base): No Play Pairip lock; Direct Send exports a complete XAPK or share the Bazaar / Clean GitHub APK link.",
                            )
                            !isUniversal -> tr(
                                language,
                                "نصب فعلی گوشی چندبخشی است (${report.splitCount} پارت • $installedSizeLabel پایه)؛ ارسال مستقیم به‌صورت پکیج کامل XAPK انجام می‌شود.",
                                "Split install detected (${report.splitCount} parts • $installedSizeLabel base); Direct Send exports a complete XAPK bundle.",
                            )
                            isPlayStore -> tr(
                                language,
                                "APK یکپارچه از گوگل‌پلی ($abiText • $installedSizeLabel): قفل صریح Pairip در فایل دیده نشد، اما اگر گوشی دوم از گوگل‌پلی خطای لایسنس گرفت از «APK آزاد گیت‌هاب» یا «لینک کافه‌بازار / گوگل‌پلی» زیر استفاده کنید.",
                                "Universal Google Play APK ($abiText • $installedSizeLabel): No explicit Pairip binary found, though sharing Clean GitHub APK or Store links guarantees zero Play blocks on all phones.",
                            )
                            isBazaar -> tr(
                                language,
                                "نسخه کامل کافه‌بازار ($abiText • $installedSizeLabel) • بدون قفل گوگل‌پلی (Pairip) و کاملاً آماده ارسال مستقیم و ذخیره روی اندروید ۷ تا ۱۶!",
                                "Clean Cafe Bazaar Universal APK ($abiText • $installedSizeLabel) • Zero Play Pairip lock; ready for Direct Send & Save on Android 7–16!",
                            )
                            else -> tr(
                                language,
                                "APK کامل و آزاد ($abiText • $installedSizeLabel) • کاملاً منفعل از گوگل‌پلی و آماده ارسال مستقیم و نصب بدون خطا روی اندروید ۷ تا ۱۶.",
                                "Full Clean Universal APK ($abiText • $installedSizeLabel) • Completely Play-passive and ready for Direct Send on Android 7–16.",
                            )
                        }
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = cardInnerSurfaceColor(pillColor, 0.15f),
                            border = BorderStroke(1.dp, pillColor.copy(alpha = 0.48f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_share_compatibility_badge"),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = { shareCleanGitHubApkLink() },
                                        enabled = !isResolvingGitHubUrl,
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                        border = BorderStroke(1.dp, cardSurfaceAccent(LapisBlue).copy(alpha = 0.65f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("settings_share_universal_github_button"),
                                    ) {
                                        if (isResolvingGitHubUrl) {
                                            CircularProgressIndicator(
                                                strokeWidth = 2.dp,
                                                color = cardSurfaceAccent(LapisBlue),
                                                modifier = Modifier.size(13.dp),
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Rounded.Public,
                                                contentDescription = null,
                                                tint = cardSurfaceAccent(LapisBlue),
                                                modifier = Modifier.size(14.dp),
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = tr(language, "APK گیت‌هاب", "GitHub APK"),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = cardSurfaceAccent(LapisBlue),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            val bazaarLinkChooser = AppShareExporter.buildCafeBazaarLinkShareIntent(
                                                context = context,
                                                language = language,
                                            )
                                            if (!AppShareExporter.launchChooserSafely(context, bazaarLinkChooser)) {
                                                onShowMessage(AppShareExporter.cafeBazaarAppUrl(context.packageName))
                                            }
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                        border = BorderStroke(1.dp, cardSurfaceAccent(EmeraldPlay).copy(alpha = 0.65f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("settings_share_bazaar_link_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Storefront,
                                            contentDescription = null,
                                            tint = cardSurfaceAccent(EmeraldPlay),
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = tr(language, "لینک بازار", "Bazaar"),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = cardSurfaceAccent(EmeraldPlay),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            val playLinkChooser = AppShareExporter.buildPlayStoreLinkShareIntent(
                                                context = context,
                                                language = language,
                                            )
                                            if (!AppShareExporter.launchChooserSafely(context, playLinkChooser)) {
                                                onShowMessage(AppShareExporter.playStoreAppUrl(context.packageName))
                                            }
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                        border = BorderStroke(1.dp, pillColor.copy(alpha = 0.65f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("settings_share_play_link_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Link,
                                            contentDescription = null,
                                            tint = pillColor,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = tr(language, "گوگل‌پلی", "Play"),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = pillColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Option 1: Direct Send (All-CPU APK / XAPK with */* MIME + URI grants)
                    val directInteraction = remember { MutableInteractionSource() }
                    val visibleEmerald = cardSurfaceAccent(EmeraldPlay)
                    val visibleLapis = cardSurfaceAccent(LapisBlue)
                    val visibleGold = cardSurfaceAccent(RoyalGold)
                    Surface(
                        onClick = {
                            if (compatibilityReport?.requiresShareGuardForSecondPhone == true) {
                                pendingProtectedShareAction = ProtectedShareAction.DirectSend(wrapAsSafeZip = false)
                            } else {
                                executeDirectSend(wrapAsSafeZip = false)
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

                    // Safe ZIP fallback button for messengers/Bluetooth blocking .apk files
                    val safeZipInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = {
                            if (compatibilityReport?.requiresShareGuardForSecondPhone == true) {
                                pendingProtectedShareAction = ProtectedShareAction.DirectSend(wrapAsSafeZip = true)
                            } else {
                                executeDirectSend(wrapAsSafeZip = true)
                            }
                        },
                        interactionSource = safeZipInteraction,
                        shape = MaterialTheme.shapes.medium,
                        color = cardInnerSurfaceColor(visibleGold, 0.12f),
                        border = BorderStroke(1.dp, visibleGold.copy(alpha = 0.50f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .bouncyPressScale(safeZipInteraction, pressedScale = 0.97f)
                            .testTag("settings_share_safe_zip_button"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = visibleGold.copy(alpha = 0.22f),
                                modifier = Modifier.size(34.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isPreparingZipShare) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.2.dp,
                                            color = visibleGold,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Archive,
                                            contentDescription = null,
                                            tint = visibleGold,
                                            modifier = Modifier.size(19.dp),
                                        )
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr(language, "ارسال به‌صورت ZIP امن (بدون مسدودی)", "Safe ZIP Send (Anti-Block)"),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = tr(
                                        language,
                                        "اگر بلوتوث یا پیام‌رسان ارسال مستقیم .apk را مسدود کرد، از این گزینه استفاده کنید",
                                        "Use if Bluetooth or a messenger blocks raw .apk attachments",
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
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
                                        "انتخاب فرمت APK (همه CPUها)، XAPK یا AAB و ذخیره خودکار در پوشه دانلود",
                                        "Choose Universal APK, XAPK, or AAB and auto-save to Downloads",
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
                                        enabled = exportingFormat == null && !isPreparingDirectShare && !isPreparingZipShare,
                                        onClick = {
                                            if (compatibilityReport?.requiresShareGuardForSecondPhone == true && format != AppExportFormat.AAB) {
                                                pendingProtectedShareAction = ProtectedShareAction.SaveFormat(format)
                                            } else {
                                                executeSaveFormat(format)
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
                        val action = pendingAction
                        pendingProtectedShareAction = null
                        when (action) {
                            is ProtectedShareAction.DirectSend -> executeDirectSend(action.wrapAsSafeZip)
                            is ProtectedShareAction.SaveFormat -> executeSaveFormat(action.format)
                        }
                    },
                    modifier = Modifier.testTag("share_guard_continue_local_button"),
                ) {
                    Text(
                        text = tr(
                            language,
                            if (isSplit) "ادامه به‌صورت فایل محلی" else "ادامه ارسال/ذخیره فایل فعلی",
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
