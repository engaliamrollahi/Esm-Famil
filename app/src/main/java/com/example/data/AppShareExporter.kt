package com.example.data

import android.app.Activity
import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import com.example.model.AppLanguage
import com.example.ui.localization.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets
import java.util.zip.Deflater
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

enum class AppExportFormat(
    val extension: String,
    val label: String,
    val mimeType: String,
) {
    APK(
        extension = "apk",
        label = "APK",
        mimeType = "application/vnd.android.package-archive",
    ),
    XAPK(
        extension = "xapk",
        label = "XAPK",
        mimeType = "application/octet-stream",
    ),
    AAB(
        extension = "aab",
        label = "AAB",
        mimeType = "application/octet-stream",
    ),
}

data class ApkCompatibilityReport(
    val isValidArchive: Boolean,
    val hasManifest: Boolean,
    val hasDex: Boolean,
    val hasResources: Boolean,
    val isSplitInstall: Boolean,
    val splitCount: Int,
    val nativeAbis: Set<String>,
    val minSdkVersion: Int,
    val targetSdkVersion: Int,
    val apkBytes: Long,
    val installerPackageName: String? = null,
    val hasPlayIntegrityLock: Boolean = false,
) {
    val isUniversalStandalone: Boolean
        get() = isValidArchive && !isSplitInstall

    val isPlayStoreInstall: Boolean
        get() = installerPackageName == PLAY_STORE_PACKAGE_NAME

    val isBazaarInstall: Boolean
        get() = installerPackageName == BAZAAR_PACKAGE_NAME ||
            installerPackageName == BAZAAR_PAID_PACKAGE_NAME

    val isCleanUniversalShareSafe: Boolean
        get() = isValidArchive && !isSplitInstall && !hasPlayIntegrityLock

    val requiresShareGuardForSecondPhone: Boolean
        get() = hasPlayIntegrityLock || isSplitInstall

    val hasAllFourCpuAbis: Boolean
        get() = REQUIRED_UNIVERSAL_ABIS.all { it in nativeAbis }

    fun abiSummaryLabel(language: AppLanguage): String = when {
        hasAllFourCpuAbis -> tr(language, "ARM32 + ARM64 + x86 + x86_64", "ARM32 + ARM64 + x86 + x86_64")
        nativeAbis.isNotEmpty() -> nativeAbis.sorted().joinToString(" • ")
        else -> tr(language, "همه پردازنده‌ها (کد خالص)", "All CPUs (Pure Java/Kotlin)")
    }

    companion object {
        const val PLAY_STORE_PACKAGE_NAME = "com.android.vending"
        const val BAZAAR_PACKAGE_NAME = "com.farsitel.bazaar"
        const val BAZAAR_PAID_PACKAGE_NAME = "com.farsitel.bazaar.paid"
        val REQUIRED_UNIVERSAL_ABIS = setOf("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
    }
}

data class SharePreparedPackage(
    val uri: Uri,
    val fileName: String,
    val format: AppExportFormat,
    val bytesWritten: Long,
    val compatibility: ApkCompatibilityReport,
    val isZipWrapped: Boolean = false,
)

data class AppExportResult(
    val format: AppExportFormat,
    val fileName: String,
    val savedLocationLabel: String,
    val bytesWritten: Long,
    val contentUri: Uri? = null,
    val splitWarningAttached: Boolean = false,
)

data class GitHubReleaseApkAsset(
    val downloadUrl: String,
    val fileName: String,
    val tagName: String,
    val releaseHtmlUrl: String,
)

class NeedsDocumentCreateException(
    val format: AppExportFormat,
    val suggestedFileName: String,
    val mimeType: String,
) : Exception("Storage Access Framework document selection required on this Android version")

object AppShareExporter {

    private const val BUFFER_SIZE = 16 * 1024
    private const val SHARED_DIR_NAME = "shared_app"
    const val GITHUB_RELEASES_URL = "https://github.com/engaliamrollahi/Esm-Famil/releases"
    const val XAPK_INSTALLER_PLAY_SEARCH_URL =
        "https://play.google.com/store/search?q=split+apk+installer+xapk&c=apps"

    fun playStoreAppUrl(packageName: String): String =
        "https://play.google.com/store/apps/details?id=$packageName"

    fun cafeBazaarAppUrl(packageName: String): String =
        "https://cafebazaar.ir/app/$packageName"

    fun isPlayStoreInstallerPackage(installerPackageName: String?): Boolean =
        installerPackageName == ApkCompatibilityReport.PLAY_STORE_PACKAGE_NAME

    fun isBazaarInstallerPackage(installerPackageName: String?): Boolean =
        installerPackageName == ApkCompatibilityReport.BAZAAR_PACKAGE_NAME ||
            installerPackageName == ApkCompatibilityReport.BAZAAR_PAID_PACKAGE_NAME

    data class InstalledPackageSource(
        val packageName: String,
        val appLabel: String,
        val versionName: String,
        val versionCode: Long,
        val minSdkVersion: Int,
        val targetSdkVersion: Int,
        val baseApk: File,
        val splitApks: List<File>,
        val installerPackageName: String? = null,
    )

    fun suggestedFileName(
        context: Context,
        format: AppExportFormat,
        versionCode: Long? = null,
        universalTag: Boolean = false,
    ): String {
        val version = resolveVersionName(context).replace(Regex("[^A-Za-z0-9._-]"), "_")
        val buildSuffix = versionCode?.let { "-b$it" }.orEmpty()
        val archSuffix = if (universalTag && format == AppExportFormat.APK) "-universal" else ""
        return "EsmFamil-v$version$buildSuffix$archSuffix.${format.extension}"
    }

    internal fun buildSafeZipFileName(innerFileName: String): String {
        val stem = innerFileName.substringBeforeLast('.', innerFileName)
        return "$stem-safe-share.zip"
    }

    internal fun resolveShareIntentMimeType(
        format: AppExportFormat,
        isZipWrapped: Boolean,
    ): String = when {
        isZipWrapped -> "application/zip"
        format == AppExportFormat.APK || format == AppExportFormat.XAPK -> "*/*"
        else -> format.mimeType
    }

    private fun resolveVersionName(context: Context): String {
        return runCatching {
            val info = getPackageInfoCompat(context)
            info?.versionName?.takeIf { it.isNotBlank() }
        }.getOrNull() ?: "1.0"
    }

    private fun getPackageInfoCompat(context: Context) = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(0L),
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0)
        }
    }.getOrNull()

    fun resolveInstalledSource(context: Context): Result<InstalledPackageSource> = runCatching {
        val appInfo = context.applicationInfo
        val basePath = appInfo.publicSourceDir?.takeIf { it.isNotBlank() }
            ?: appInfo.sourceDir?.takeIf { it.isNotBlank() }
            ?: error("Application APK path is unavailable")
        val baseFile = File(basePath)
        require(baseFile.exists() && baseFile.isFile && baseFile.canRead()) {
            "Installed APK file cannot be read"
        }

        val splits = appInfo.splitSourceDirs
            ?.mapNotNull { path ->
                File(path).takeIf { it.exists() && it.isFile && it.canRead() }
            }
            .orEmpty()

        val pkgInfo = getPackageInfoCompat(context)
        val versionName = pkgInfo?.versionName?.takeIf { it.isNotBlank() } ?: "1.0"
        val versionCode = pkgInfo?.let { PackageInfoCompat.getLongVersionCode(it) } ?: 1L
        val appLabel = runCatching {
            appInfo.loadLabel(context.packageManager).toString()
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: "اسم فامیل"

        val minSdk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            appInfo.minSdkVersion
        } else {
            24
        }

        InstalledPackageSource(
            packageName = context.packageName,
            appLabel = appLabel,
            versionName = versionName,
            versionCode = versionCode,
            minSdkVersion = minSdk,
            targetSdkVersion = appInfo.targetSdkVersion,
            baseApk = baseFile,
            splitApks = splits,
            installerPackageName = resolveInstallerPackageName(context),
        )
    }

    private fun resolveInstallerPackageName(context: Context): String? = runCatching {
        val pm = context.packageManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            pm.getInstallSourceInfo(context.packageName).installingPackageName
        } else {
            @Suppress("DEPRECATION")
            pm.getInstallerPackageName(context.packageName)
        }
    }.getOrNull()

    fun inspectInstalledCompatibility(context: Context): Result<ApkCompatibilityReport> = runCatching {
        val source = resolveInstalledSource(context).getOrThrow()
        inspectApkArchiveCompatibility(
            apkFile = source.baseApk,
            splitCount = source.splitApks.size,
            minSdkVersion = source.minSdkVersion,
            targetSdkVersion = source.targetSdkVersion,
            installerPackageName = source.installerPackageName,
        )
    }

    fun inspectApkArchiveCompatibility(
        apkFile: File,
        splitCount: Int = 0,
        minSdkVersion: Int = 24,
        targetSdkVersion: Int = 36,
        installerPackageName: String? = null,
    ): ApkCompatibilityReport {
        if (!apkFile.exists() || !apkFile.isFile || apkFile.length() <= 0L) {
            return ApkCompatibilityReport(
                isValidArchive = false,
                hasManifest = false,
                hasDex = false,
                hasResources = false,
                isSplitInstall = splitCount > 0,
                splitCount = splitCount,
                nativeAbis = emptySet(),
                minSdkVersion = minSdkVersion,
                targetSdkVersion = targetSdkVersion,
                apkBytes = 0L,
            )
        }

        var hasManifest = false
        var hasDex = false
        var hasResources = false
        var hasPairipLock = false
        val nativeAbis = LinkedHashSet<String>()

        val parsedCleanly = runCatching {
            ZipInputStream(BufferedInputStream(apkFile.inputStream(), BUFFER_SIZE)).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    val name = entry.name
                    if (isPairipEntryName(name)) {
                        hasPairipLock = true
                    }
                    when {
                        name == "AndroidManifest.xml" -> {
                            hasManifest = true
                            val manifestBytes = readLimitedBytes(zip, maxBytes = 512 * 1024)
                            if (containsPairipManifestMarker(manifestBytes)) {
                                hasPairipLock = true
                            }
                        }
                        name == "resources.arsc" -> hasResources = true
                        name.startsWith("classes") && name.endsWith(".dex") -> hasDex = true
                        name.startsWith("lib/") -> {
                            val parts = name.split('/')
                            if (parts.size >= 3 && parts[1].isNotBlank()) {
                                nativeAbis.add(parts[1])
                            }
                        }
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
            }
            true
        }.getOrDefault(false)

        return ApkCompatibilityReport(
            isValidArchive = parsedCleanly && hasManifest && hasDex && hasResources,
            hasManifest = hasManifest,
            hasDex = hasDex,
            hasResources = hasResources,
            isSplitInstall = splitCount > 0,
            splitCount = splitCount,
            nativeAbis = nativeAbis,
            minSdkVersion = minSdkVersion,
            targetSdkVersion = targetSdkVersion,
            apkBytes = apkFile.length(),
            installerPackageName = installerPackageName,
            hasPlayIntegrityLock = hasPairipLock,
        )
    }

    internal fun isPairipEntryName(entryName: String): Boolean {
        val lower = entryName.lowercase()
        return lower.contains("libpairipcore") ||
            lower.startsWith("com/pairip/") ||
            lower.contains("/pairip") ||
            lower.contains("pairip.")
    }

    internal fun containsPairipManifestMarker(bytes: ByteArray): Boolean {
        if (bytes.isEmpty()) return false
        val ascii = String(bytes, Charsets.ISO_8859_1)
        if (ascii.contains("pairip", ignoreCase = true)) return true
        val utf16Le = String(bytes, StandardCharsets.UTF_16LE)
        return utf16Le.contains("pairip", ignoreCase = true)
    }

    private fun readLimitedBytes(input: InputStream, maxBytes: Int): ByteArray {
        val baos = ByteArrayOutputStream()
        val buf = ByteArray(4096)
        var total = 0
        while (total < maxBytes) {
            val read = input.read(buf, 0, minOf(buf.size, maxBytes - total))
            if (read <= 0) break
            baos.write(buf, 0, read)
            total += read
        }
        return baos.toByteArray()
    }

    suspend fun prepareShareApkUri(context: Context): Result<Pair<Uri, String>> =
        prepareSharePackage(context).map { it.uri to it.fileName }

    suspend fun prepareSharePackage(
        context: Context,
        wrapAsSafeZip: Boolean = false,
    ): Result<SharePreparedPackage> = withContext(Dispatchers.IO) {
        runCatching {
            val source = resolveInstalledSource(context).getOrThrow()
            val compatibility = inspectApkArchiveCompatibility(
                apkFile = source.baseApk,
                splitCount = source.splitApks.size,
                minSdkVersion = source.minSdkVersion,
                targetSdkVersion = source.targetSdkVersion,
                installerPackageName = source.installerPackageName,
            )
            require(compatibility.isValidArchive) {
                "Installed base package failed integrity verification"
            }

            val shareFormat = if (source.splitApks.isNotEmpty()) {
                AppExportFormat.XAPK
            } else {
                AppExportFormat.APK
            }
            val innerFileName = suggestedFileName(
                context = context,
                format = shareFormat,
                versionCode = source.versionCode,
                universalTag = shareFormat == AppExportFormat.APK,
            )
            val fileName = if (wrapAsSafeZip) {
                buildSafeZipFileName(innerFileName)
            } else {
                innerFileName
            }

            // Store inside persistent filesDir/shared_app (not cacheDir) so OEM cleaners
            // don't evict the APK mid-transfer during slow Bluetooth or Quick Share sessions.
            runCatching {
                File(context.cacheDir, SHARED_DIR_NAME).takeIf { it.exists() }?.deleteRecursively()
            }
            val sharedDir = File(context.filesDir, SHARED_DIR_NAME).apply { mkdirs() }
            sharedDir.listFiles()?.forEach { existing ->
                if (existing.name != fileName) {
                    existing.delete()
                }
            }

            val targetFile = File(sharedDir, fileName)
            val expectedBytes = if (!wrapAsSafeZip && shareFormat == AppExportFormat.APK) source.baseApk.length() else -1L
            val canReuseCachedApk = !wrapAsSafeZip &&
                shareFormat == AppExportFormat.APK &&
                targetFile.exists() &&
                targetFile.length() == expectedBytes &&
                targetFile.lastModified() >= source.baseApk.lastModified() &&
                inspectApkArchiveCompatibility(targetFile).isValidArchive

            val finalBytes = if (canReuseCachedApk) {
                targetFile.length()
            } else {
                val tempFile = File(sharedDir, ".tmp_${System.nanoTime()}_${fileName}")
                try {
                    val iconPng = if (shareFormat == AppExportFormat.XAPK) {
                        extractAppIconPngBytes(context)
                    } else null

                    val written = FileOutputStream(tempFile).use { output ->
                        if (wrapAsSafeZip) {
                            writeSafeZipShareArchive(
                                innerFormat = shareFormat,
                                innerFileName = innerFileName,
                                source = source,
                                iconPngBytes = iconPng,
                                output = output,
                            )
                        } else {
                            writePackageBytes(
                                format = shareFormat,
                                source = source,
                                iconPngBytes = iconPng,
                                output = output,
                            )
                        }
                    }

                    if (!wrapAsSafeZip && shareFormat == AppExportFormat.APK) {
                        val verified = inspectApkArchiveCompatibility(tempFile)
                        require(verified.isValidArchive && verified.apkBytes == source.baseApk.length()) {
                            "Prepared APK copy failed integrity check"
                        }
                    }

                    if (targetFile.exists()) {
                        targetFile.delete()
                    }
                    if (!tempFile.renameTo(targetFile)) {
                        tempFile.inputStream().use { input ->
                            FileOutputStream(targetFile).use { out -> copyStream(input, out) }
                        }
                        tempFile.delete()
                    }
                    written
                } catch (t: Throwable) {
                    tempFile.delete()
                    throw t
                }
            }

            val authority = "${context.packageName}.fileprovider"
            val uri = FileProvider.getUriForFile(context, authority, targetFile)
            SharePreparedPackage(
                uri = uri,
                fileName = fileName,
                format = shareFormat,
                bytesWritten = finalBytes,
                compatibility = compatibility,
                isZipWrapped = wrapAsSafeZip,
            )
        }
    }

    fun buildShareChooserIntent(
        context: Context,
        apkUri: Uri,
        fileName: String,
        language: AppLanguage,
        format: AppExportFormat = AppExportFormat.APK,
        isZipWrapped: Boolean = false,
    ): Intent {
        val clip = ClipData.newUri(context.contentResolver, fileName, apkUri)
        val effectiveMime = resolveShareIntentMimeType(format = format, isZipWrapped = isZipWrapped)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            // Using */* for APK/XAPK avoids Android Bluetooth/Quick Share/messenger filtering
            // that blocks "application/vnd.android.package-archive" from appearing in the chooser.
            type = effectiveMime
            putExtra(Intent.EXTRA_STREAM, apkUri)
            putExtra(
                Intent.EXTRA_SUBJECT,
                tr(language, "نصب بازی اسم فامیل ($fileName)", "Install Esm Famil ($fileName)"),
            )
            putExtra(
                Intent.EXTRA_TEXT,
                when {
                    isZipWrapped -> tr(
                        language,
                        "فایل زیپ امن بازی اسم فامیل ($fileName) پیوست شد. فایل را استخراج کرده و روی فایل داخل آن بزنید تا نصب شود.",
                        "Attached safe-share ZIP for Esm Famil ($fileName). Unzip and tap the package inside to install.",
                    )
                    format == AppExportFormat.XAPK -> tr(
                        language,
                        "پکیج کامل بازی اسم فامیل ($fileName) پیوست شد. برای نصب با یک فایل‌منیجر یا نصب‌کننده XAPK (مثل ZArchiver یا SAI) باز کنید.",
                        "Attached full Esm Famil XAPK bundle ($fileName). Open with an XAPK installer (e.g. SAI/ZArchiver).",
                    )
                    else -> tr(
                        language,
                        "نسخه یکپارچه بازی اسم فامیل ($fileName • قابل نصب روی تمام پردازنده‌ها و اندروید ۷ تا ۱۶) پیوست شد؛ مستقیماً نصب کنید.",
                        "Sending Esm Famil Universal APK ($fileName • All CPUs ARM32/ARM64/x86/x64, Android 7–16); install directly.",
                    )
                },
            )
            clipData = clip
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        grantUriPermissionToResolvers(context, shareIntent, apkUri)

        return Intent.createChooser(
            shareIntent,
            tr(language, "ارسال مستقیم برنامه با...", "Send app directly via..."),
        ).apply {
            clipData = clip
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun buildPlayStoreLinkShareIntent(
        context: Context,
        language: AppLanguage,
    ): Intent {
        val playUrl = playStoreAppUrl(context.packageName)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_SUBJECT,
                tr(language, "نصب رسمی بازی اسم فامیل از گوگل‌پلی", "Install Esm Famil from Google Play"),
            )
            putExtra(
                Intent.EXTRA_TEXT,
                tr(
                    language,
                    "بازی دفترچه اسم فامیل رو مستقیماً و بدون هیچ محدودیت امنیتی از گوگل‌پلی نصب کن:\n$playUrl",
                    "Install Esm Famil directly from Google Play with zero sideload warnings:\n$playUrl",
                ),
            )
        }
        return Intent.createChooser(
            shareIntent,
            tr(language, "ارسال لینک گوگل‌پلی با...", "Share Google Play link via..."),
        )
    }

    fun buildGitHubApkLinkShareIntent(
        language: AppLanguage,
        downloadUrl: String = GITHUB_RELEASES_URL,
    ): Intent {
        val targetUrl = downloadUrl.takeIf { it.isNotBlank() } ?: GITHUB_RELEASES_URL
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_SUBJECT,
                tr(language, "دانلود مستقیم APK کامل و آزاد اسم فامیل (بدون قفل گوگل‌پلی)", "Download Clean Esm Famil Universal APK (No Play Lock)"),
            )
            putExtra(
                Intent.EXTRA_TEXT,
                tr(
                    language,
                    "نسخه کامل و منفعل بازی اسم فامیل (بدون محدودیت گوگل‌پلی و خطای «دریافت این برنامه از Play» برای تمام گوشی‌ها):\n$targetUrl",
                    "Download the clean, Play-passive Universal APK for Esm Famil (runs on any phone with zero Play restrictions):\n$targetUrl",
                ),
            )
        }
        return Intent.createChooser(
            shareIntent,
            tr(language, "ارسال لینک دانلود نسخه آزاد با...", "Share clean APK link via..."),
        )
    }

    fun buildCafeBazaarLinkShareIntent(
        context: Context,
        language: AppLanguage,
    ): Intent {
        val bazaarUrl = cafeBazaarAppUrl(context.packageName)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_SUBJECT,
                tr(language, "نصب بازی اسم فامیل از کافه‌بازار", "Install Esm Famil from Cafe Bazaar"),
            )
            putExtra(
                Intent.EXTRA_TEXT,
                tr(
                    language,
                    "بازی دفترچه اسم فامیل را مستقیم و بدون نیاز به سرویس گوگل‌پلی از کافه‌بازار نصب کن:\n$bazaarUrl",
                    "Install Esm Famil directly from Cafe Bazaar (no Google Play dependency):\n$bazaarUrl",
                ),
            )
        }
        return Intent.createChooser(
            shareIntent,
            tr(language, "ارسال لینک کافه‌بازار با...", "Share Cafe Bazaar link via..."),
        )
    }

    suspend fun resolveCleanGitHubApkUrl(currentVersion: String = "73.0"): String = withContext(Dispatchers.IO) {
        resolveCleanGitHubApkAsset(currentVersion)?.downloadUrl ?: GITHUB_RELEASES_URL
    }

    suspend fun resolveCleanGitHubApkAsset(currentVersion: String = "73.0"): GitHubReleaseApkAsset? =
        withContext(Dispatchers.IO) {
            val endpoints = listOf(
                "https://api.github.com/repos/engaliamrollahi/Esm-Famil/releases/latest",
                "https://api.github.com/repos/engaliamrollahi/Esm-Famil/releases?per_page=1",
            )
            for (endpoint in endpoints) {
                val resolved = runCatching {
                    val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 5_000
                        readTimeout = 5_000
                        setRequestProperty("Accept", "application/vnd.github+json")
                        setRequestProperty("User-Agent", "EsmFamil-Android/$currentVersion")
                    }
                    try {
                        if (conn.responseCode !in 200..299) return@runCatching null
                        val body = conn.inputStream.bufferedReader(StandardCharsets.UTF_8).use { it.readText() }
                        extractCleanApkAssetFromReleaseJson(body)
                    } finally {
                        conn.disconnect()
                    }
                }.getOrNull()
                if (resolved != null) return@withContext resolved
            }
            null
        }

    internal fun extractCleanApkUrlFromReleaseJson(jsonBody: String): String? {
        extractCleanApkAssetFromReleaseJson(jsonBody)?.let { return it.downloadUrl }
        val trimmed = jsonBody.trim()
        if (trimmed.isEmpty()) return null
        val releaseObj = if (trimmed.startsWith("[")) {
            val arr = JSONArray(trimmed)
            if (arr.length() == 0) return null
            arr.optJSONObject(0) ?: return null
        } else {
            JSONObject(trimmed)
        }
        return releaseObj.optString("html_url").trim().takeIf { it.isNotBlank() }
    }

    internal fun extractCleanApkAssetFromReleaseJson(jsonBody: String): GitHubReleaseApkAsset? {
        val trimmed = jsonBody.trim()
        if (trimmed.isEmpty()) return null
        val releaseObj = if (trimmed.startsWith("[")) {
            val arr = JSONArray(trimmed)
            if (arr.length() == 0) return null
            arr.optJSONObject(0) ?: return null
        } else {
            JSONObject(trimmed)
        }
        val tagName = releaseObj.optString("tag_name").trim()
        val htmlUrl = releaseObj.optString("html_url").trim().ifBlank { GITHUB_RELEASES_URL }
        val assets = releaseObj.optJSONArray("assets") ?: return null
        val apkCandidates = mutableListOf<Pair<String, String>>()
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name").trim()
            val downloadUrl = asset.optString("browser_download_url").trim()
            if (downloadUrl.isNotBlank() && name.lowercase().endsWith(".apk")) {
                apkCandidates.add(name to downloadUrl)
            }
        }
        val preferred = apkCandidates.firstOrNull { (name, _) ->
            val lower = name.lowercase()
            lower.contains("universal") || lower.contains("passive") || lower.contains("github")
        } ?: apkCandidates.firstOrNull() ?: return null

        return GitHubReleaseApkAsset(
            downloadUrl = preferred.second,
            fileName = preferred.first,
            tagName = tagName,
            releaseHtmlUrl = htmlUrl,
        )
    }

    suspend fun downloadCleanGitHubApkToDownloads(
        context: Context,
        language: AppLanguage,
        currentVersion: String = "73.0",
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit = { _, _ -> },
    ): Result<AppExportResult> = withContext(Dispatchers.IO) {
        runCatching {
            val asset = resolveCleanGitHubApkAsset(currentVersion)
                ?: error(
                    tr(
                        language,
                        "هنوز فایل APK آماده‌ای در بخش Releases گیت‌هاب پیدا نشد. می‌توانید لینک صفحه Releases را باز کنید یا بفرستید.",
                        "No standalone .apk release asset was found on GitHub Releases yet. Open or share the GitHub Releases link instead.",
                    ),
                )

            val tempApk = File(context.cacheDir, "gh_passive_${System.nanoTime()}.apk")
            try {
                downloadUrlWithRedirects(
                    initialUrl = asset.downloadUrl,
                    destination = tempApk,
                    userAgent = "EsmFamil-Android/$currentVersion",
                    onProgress = onProgress,
                )
                val report = inspectApkArchiveCompatibility(tempApk)
                require(report.isValidArchive) {
                    tr(
                        language,
                        "فایل دانلودشده از گیت‌هاب یک APK معتبر نبود.",
                        "Downloaded GitHub file is not a valid APK package.",
                    )
                }
                require(!report.hasPlayIntegrityLock) {
                    tr(
                        language,
                        "نسخه گیت‌هاب هنوز دارای محافظت گوگل‌پلی است؛ نسخه بدون قفل را در GitHub Releases قرار دهید.",
                        "This GitHub release APK still contains Google Play Pairip protection.",
                    )
                }

                val safeFileName = asset.fileName
                    .replace(Regex("[^A-Za-z0-9._-]"), "_")
                    .ifBlank { "EsmFamil-GitHub-Passive-universal.apk" }
                saveLocalApkFileToDownloads(
                    context = context,
                    sourceApk = tempApk,
                    fileName = safeFileName,
                    language = language,
                )
            } finally {
                tempApk.delete()
            }
        }
    }

    private fun downloadUrlWithRedirects(
        initialUrl: String,
        destination: File,
        userAgent: String,
        onProgress: (Long, Long) -> Unit,
    ) {
        var currentUrl = initialUrl
        var redirects = 0
        while (redirects < 6) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 30_000
                setRequestProperty("User-Agent", userAgent)
                setRequestProperty("Accept", "application/octet-stream, application/vnd.android.package-archive, */*")
            }
            try {
                val code = conn.responseCode
                if (code in listOf(
                        HttpURLConnection.HTTP_MOVED_PERM,
                        HttpURLConnection.HTTP_MOVED_TEMP,
                        HttpURLConnection.HTTP_SEE_OTHER,
                        307,
                        308,
                    )
                ) {
                    val nextLocation = conn.getHeaderField("Location")?.trim()
                    require(!nextLocation.isNullOrBlank()) { "GitHub download redirect missing Location header" }
                    currentUrl = URL(URL(currentUrl), nextLocation).toString()
                    redirects++
                    continue
                }
                require(code in 200..299) { "HTTP $code while downloading APK from GitHub" }
                val totalBytes = conn.contentLengthLong
                val buffer = ByteArray(BUFFER_SIZE)
                var downloaded = 0L
                BufferedInputStream(conn.inputStream, BUFFER_SIZE).use { input ->
                    FileOutputStream(destination).use { out ->
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            out.write(buffer, 0, read)
                            downloaded += read
                            onProgress(downloaded, totalBytes)
                        }
                    }
                }
                return
            } finally {
                conn.disconnect()
            }
        }
        error("Too many redirects while downloading APK from GitHub")
    }

    private fun saveLocalApkFileToDownloads(
        context: Context,
        sourceApk: File,
        fileName: String,
        language: AppLanguage,
    ): AppExportResult {
        val mime = AppExportFormat.APK.mimeType
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, mime)
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val itemUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: error("Could not create APK file in Downloads")
            val bytesWritten = try {
                resolver.openOutputStream(itemUri, "w")?.use { output ->
                    sourceApk.inputStream().use { input -> copyStream(input, output) }
                } ?: error("Could not open Downloads output stream")
            } catch (t: Throwable) {
                runCatching { resolver.delete(itemUri, null, null) }
                throw t
            }
            resolver.update(
                itemUri,
                ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) },
                null,
                null,
            )
            return AppExportResult(
                format = AppExportFormat.APK,
                fileName = fileName,
                savedLocationLabel = tr(
                    language,
                    "پوشه دانلود حافظه داخلی (Download/$fileName)",
                    "Internal Storage Downloads (Download/$fileName)",
                ),
                bytesWritten = bytesWritten,
                contentUri = itemUri,
                splitWarningAttached = false,
            )
        } else {
            @Suppress("DEPRECATION")
            val publicDownloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val fallbackDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
            val targetDir = if (runCatching {
                    if (!publicDownloads.exists()) publicDownloads.mkdirs()
                    publicDownloads.canWrite()
                }.getOrDefault(false)
            ) {
                publicDownloads
            } else {
                fallbackDir.apply { mkdirs() }
            }
            val targetFile = uniqueFileInDirectory(targetDir, fileName)
            val bytesWritten = FileOutputStream(targetFile).use { output ->
                sourceApk.inputStream().use { input -> copyStream(input, output) }
            }
            val shareableUri = runCatching {
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", targetFile)
            }.getOrElse { Uri.fromFile(targetFile) }
            return AppExportResult(
                format = AppExportFormat.APK,
                fileName = targetFile.name,
                savedLocationLabel = tr(
                    language,
                    "پوشه دانلود (${targetFile.absolutePath})",
                    "Downloads (${targetFile.absolutePath})",
                ),
                bytesWritten = bytesWritten,
                contentUri = shareableUri,
                splitWarningAttached = false,
            )
        }
    }

    fun buildOpenExportedFileIntent(
        context: Context,
        exported: AppExportResult,
        language: AppLanguage,
    ): Intent? {
        val uri = exported.contentUri ?: return null
        val viewMime = when (exported.format) {
            AppExportFormat.APK -> "application/vnd.android.package-archive"
            AppExportFormat.XAPK, AppExportFormat.AAB -> "application/octet-stream"
        }
        val clip = ClipData.newUri(context.contentResolver, exported.fileName, uri)
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, viewMime)
            clipData = clip
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        grantUriPermissionToResolvers(context, viewIntent, uri)
        return Intent.createChooser(
            viewIntent,
            tr(
                language,
                "باز کردن فایل ${exported.format.label} با...",
                "Open ${exported.format.label} with...",
            ),
        ).apply {
            clipData = clip
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun launchChooserSafely(context: Context, chooserIntent: Intent): Boolean {
        val prepared = Intent(chooserIntent).apply {
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        return runCatching {
            context.startActivity(prepared)
            true
        }.getOrDefault(false)
    }

    private fun grantUriPermissionToResolvers(
        context: Context,
        intent: Intent,
        uri: Uri,
    ) {
        runCatching {
            val pm = context.packageManager
            val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(
                    intent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()),
                )
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
            }
            resolved.forEach { info ->
                val targetPkg = info.activityInfo?.packageName ?: return@forEach
                runCatching {
                    context.grantUriPermission(
                        targetPkg,
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION,
                    )
                }
            }
        }
    }

    suspend fun exportToDownloads(
        context: Context,
        format: AppExportFormat,
        language: AppLanguage,
    ): Result<AppExportResult> = withContext(Dispatchers.IO) {
        runCatching {
            val source = resolveInstalledSource(context).getOrThrow()
            val compatibility = inspectApkArchiveCompatibility(
                apkFile = source.baseApk,
                splitCount = source.splitApks.size,
                minSdkVersion = source.minSdkVersion,
                targetSdkVersion = source.targetSdkVersion,
            )
            require(compatibility.isValidArchive) {
                "Installed base package failed integrity check"
            }

            val fileName = suggestedFileName(
                context = context,
                format = format,
                versionCode = source.versionCode,
                universalTag = format == AppExportFormat.APK && source.splitApks.isEmpty(),
            )
            val iconPng = extractAppIconPngBytes(context)
            val splitWarning = format == AppExportFormat.APK && source.splitApks.isNotEmpty()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, format.mimeType)
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
                val itemUri = resolver.insert(collection, values)
                    ?: error("Could not create file in Downloads")

                val bytesWritten = try {
                    resolver.openOutputStream(itemUri, "w")?.use { output ->
                        writePackageBytes(
                            format = format,
                            source = source,
                            iconPngBytes = iconPng,
                            output = output,
                        )
                    } ?: error("Could not open Downloads output stream")
                } catch (t: Throwable) {
                    runCatching { resolver.delete(itemUri, null, null) }
                    throw t
                }

                val finalizeValues = ContentValues().apply {
                    put(MediaStore.Downloads.IS_PENDING, 0)
                }
                resolver.update(itemUri, finalizeValues, null, null)

                AppExportResult(
                    format = format,
                    fileName = fileName,
                    savedLocationLabel = tr(
                        language,
                        "پوشه دانلود حافظه داخلی (Download/$fileName)",
                        "Internal Storage Downloads (Download/$fileName)",
                    ),
                    bytesWritten = bytesWritten,
                    contentUri = itemUri,
                    splitWarningAttached = splitWarning,
                )
            } else {
                @Suppress("DEPRECATION")
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                try {
                    if (!downloadsDir.exists()) {
                        downloadsDir.mkdirs()
                    }
                    val targetFile = uniqueFileInDirectory(downloadsDir, fileName)
                    val bytesWritten = FileOutputStream(targetFile).use { output ->
                        writePackageBytes(
                            format = format,
                            source = source,
                            iconPngBytes = iconPng,
                            output = output,
                        )
                    }
                    val shareableUri = runCatching {
                        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", targetFile)
                    }.getOrElse { Uri.fromFile(targetFile) }
                    AppExportResult(
                        format = format,
                        fileName = targetFile.name,
                        savedLocationLabel = tr(
                            language,
                            "پوشه دانلود حافظه داخلی (${targetFile.absolutePath})",
                            "Downloads (${targetFile.absolutePath})",
                        ),
                        bytesWritten = bytesWritten,
                        contentUri = shareableUri,
                        splitWarningAttached = splitWarning,
                    )
                } catch (_: SecurityException) {
                    throw NeedsDocumentCreateException(
                        format = format,
                        suggestedFileName = fileName,
                        mimeType = format.mimeType,
                    )
                } catch (e: java.io.IOException) {
                    if (!downloadsDir.canWrite()) {
                        throw NeedsDocumentCreateException(
                            format = format,
                            suggestedFileName = fileName,
                            mimeType = format.mimeType,
                        )
                    }
                    throw e
                }
            }
        }
    }

    suspend fun exportToUri(
        context: Context,
        format: AppExportFormat,
        destinationUri: Uri,
        language: AppLanguage,
    ): Result<AppExportResult> = withContext(Dispatchers.IO) {
        runCatching {
            val source = resolveInstalledSource(context).getOrThrow()
            val compatibility = inspectApkArchiveCompatibility(
                apkFile = source.baseApk,
                splitCount = source.splitApks.size,
                minSdkVersion = source.minSdkVersion,
                targetSdkVersion = source.targetSdkVersion,
            )
            require(compatibility.isValidArchive) {
                "Installed base package failed integrity check"
            }
            val fileName = suggestedFileName(
                context = context,
                format = format,
                versionCode = source.versionCode,
                universalTag = format == AppExportFormat.APK && source.splitApks.isEmpty(),
            )
            val splitWarning = format == AppExportFormat.APK && source.splitApks.isNotEmpty()
            val iconPng = extractAppIconPngBytes(context)
            val bytesWritten = context.contentResolver.openOutputStream(destinationUri, "w")?.use { output ->
                writePackageBytes(
                    format = format,
                    source = source,
                    iconPngBytes = iconPng,
                    output = output,
                )
            } ?: error("Could not open selected destination")

            AppExportResult(
                format = format,
                fileName = fileName,
                savedLocationLabel = tr(
                    language,
                    "مسیر انتخاب‌شده ($fileName)",
                    "Selected location ($fileName)",
                ),
                bytesWritten = bytesWritten,
                contentUri = destinationUri,
                splitWarningAttached = splitWarning,
            )
        }
    }

    internal fun writeSafeZipShareArchive(
        innerFormat: AppExportFormat,
        innerFileName: String,
        source: InstalledPackageSource,
        iconPngBytes: ByteArray?,
        output: OutputStream,
    ): Long {
        val countingOut = CountingOutputStream(BufferedOutputStream(output, BUFFER_SIZE))
        ZipOutputStream(countingOut).apply {
            setLevel(Deflater.NO_COMPRESSION)
        }.use { zip ->
            val guideText = buildString {
                appendLine("=== Esm Famil Notebook (دفترچه اسم فامیل) ===")
                appendLine("Version: ${source.versionName} (Build ${source.versionCode})")
                appendLine("Min Android: API ${source.minSdkVersion} (Android 7.0+)")
                appendLine("Package inside: $innerFileName")
                appendLine()
                if (innerFormat == AppExportFormat.XAPK) {
                    appendLine("FA: پس از استخراج، فایل XAPK را با برنامه ZArchiver یا SAI نصب کنید.")
                    appendLine("EN: Extract and install the .xapk using ZArchiver or Split APKs Installer (SAI).")
                } else {
                    appendLine("FA: پس از استخراج (Extract)، روی فایل $innerFileName بزنید تا مستقیماً نصب شود.")
                    appendLine("EN: Extract this ZIP and tap $innerFileName to install directly on Android 7–16.")
                }
            }.toByteArray(Charsets.UTF_8)

            zip.putNextEntry(ZipEntry("README-INSTALL.txt"))
            zip.write(guideText)
            zip.closeEntry()

            zip.putNextEntry(ZipEntry(innerFileName))
            writePackageBytes(
                format = innerFormat,
                source = source,
                iconPngBytes = iconPngBytes,
                output = NonClosingOutputStream(zip),
            )
            zip.closeEntry()
            zip.finish()
        }
        countingOut.flush()
        return countingOut.bytesWritten
    }

    internal fun writePackageBytes(
        format: AppExportFormat,
        source: InstalledPackageSource,
        iconPngBytes: ByteArray?,
        output: OutputStream,
    ): Long {
        val countingOut = CountingOutputStream(BufferedOutputStream(output, BUFFER_SIZE))
        when (format) {
            AppExportFormat.APK -> {
                source.baseApk.inputStream().use { input ->
                    copyStream(input, countingOut)
                }
            }

            AppExportFormat.XAPK -> {
                writeXapkArchive(
                    source = source,
                    iconPngBytes = iconPngBytes,
                    output = countingOut,
                )
            }

            AppExportFormat.AAB -> {
                writeAabArchive(
                    source = source,
                    output = countingOut,
                )
            }
        }
        countingOut.flush()
        return countingOut.bytesWritten
    }

    private fun writeXapkArchive(
        source: InstalledPackageSource,
        iconPngBytes: ByteArray?,
        output: OutputStream,
    ) {
        ZipOutputStream(output).apply {
            setLevel(Deflater.NO_COMPRESSION)
        }.use { zip ->
            val splitList = JSONArray()
            splitList.put(
                JSONObject().apply {
                    put("file", "base.apk")
                    put("id", "base")
                }
            )
            val usedEntryNames = hashSetOf("base.apk", "manifest.json", "icon.png")
            val splitEntries = source.splitApks.mapIndexed { idx, file ->
                val baseName = file.name.takeIf { it.endsWith(".apk") } ?: "split_$idx.apk"
                val cleanName = if (usedEntryNames.add(baseName)) {
                    baseName
                } else {
                    val alt = "split_${idx}_$baseName"
                    usedEntryNames.add(alt)
                    alt
                }
                val splitId = cleanName.removeSuffix(".apk")
                splitList.put(
                    JSONObject().apply {
                        put("file", cleanName)
                        put("id", splitId)
                    }
                )
                cleanName to file
            }

            val totalSize = source.baseApk.length() + source.splitApks.sumOf { it.length() }
            val manifestJson = JSONObject().apply {
                put("xapk_version", 2)
                put("package_name", source.packageName)
                put("name", source.appLabel)
                put("version_code", source.versionCode.toString())
                put("version_name", source.versionName)
                put("min_sdk_version", source.minSdkVersion.toString())
                put("target_sdk_version", source.targetSdkVersion.toString())
                put("total_size", totalSize)
                if (iconPngBytes != null) {
                    put("icon", "icon.png")
                }
                put("split_apks", splitList)
                put("expansions", JSONArray())
            }.toString(2).toByteArray(Charsets.UTF_8)

            zip.putNextEntry(ZipEntry("manifest.json"))
            zip.write(manifestJson)
            zip.closeEntry()

            if (iconPngBytes != null && iconPngBytes.isNotEmpty()) {
                zip.putNextEntry(ZipEntry("icon.png"))
                zip.write(iconPngBytes)
                zip.closeEntry()
            }

            zip.putNextEntry(ZipEntry("base.apk"))
            source.baseApk.inputStream().use { input ->
                copyStream(input, zip)
            }
            zip.closeEntry()

            for ((entryName, splitFile) in splitEntries) {
                zip.putNextEntry(ZipEntry(entryName))
                splitFile.inputStream().use { input ->
                    copyStream(input, zip)
                }
                zip.closeEntry()
            }
            zip.finish()
        }
    }

    private fun writeAabArchive(
        source: InstalledPackageSource,
        output: OutputStream,
    ) {
        ZipOutputStream(output).apply {
            setLevel(Deflater.BEST_SPEED)
        }.use { aabZip ->
            val bundleConfigJson = JSONObject().apply {
                put("bundletool_format", "android-app-bundle")
                put("package_name", source.packageName)
                put("app_name", source.appLabel)
                put("version_name", source.versionName)
                put("version_code", source.versionCode)
                put("min_sdk_version", source.minSdkVersion)
                put("target_sdk_version", source.targetSdkVersion)
                put("modules", JSONArray().put("base"))
            }.toString(2).toByteArray(Charsets.UTF_8)

            aabZip.putNextEntry(ZipEntry("BundleConfig.json"))
            aabZip.write(bundleConfigJson)
            aabZip.closeEntry()

            val writtenEntries = HashSet<String>()
            ZipInputStream(BufferedInputStream(source.baseApk.inputStream(), BUFFER_SIZE)).use { apkIn ->
                var entry = apkIn.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory) {
                        val mappedName = mapApkEntryToBundleEntry(entry.name)
                        if (mappedName != null && writtenEntries.add(mappedName)) {
                            aabZip.putNextEntry(ZipEntry(mappedName))
                            copyStream(apkIn, aabZip)
                            aabZip.closeEntry()
                        }
                    }
                    apkIn.closeEntry()
                    entry = apkIn.nextEntry
                }
            }
            aabZip.finish()
        }
    }

    private class NonClosingOutputStream(
        private val delegate: OutputStream,
    ) : OutputStream() {
        override fun write(b: Int) = delegate.write(b)
        override fun write(b: ByteArray, off: Int, len: Int) = delegate.write(b, off, len)
        override fun flush() = delegate.flush()
        override fun close() {
            delegate.flush()
        }
    }

    internal fun mapApkEntryToBundleEntry(apkEntryName: String): String? {
        val clean = apkEntryName.trimStart('/')
        return when {
            clean.isEmpty() -> null
            clean.startsWith("META-INF/") &&
                (clean.endsWith(".SF") || clean.endsWith(".RSA") || clean.endsWith(".DSA") || clean.endsWith(".EC")) -> null
            clean == "AndroidManifest.xml" -> "base/manifest/AndroidManifest.xml"
            clean == "resources.arsc" -> "base/resources.arsc"
            clean.startsWith("classes") && clean.endsWith(".dex") -> "base/dex/$clean"
            clean.startsWith("res/") -> "base/$clean"
            clean.startsWith("assets/") -> "base/$clean"
            clean.startsWith("lib/") -> "base/$clean"
            else -> "base/root/$clean"
        }
    }

    private fun extractAppIconPngBytes(context: Context): ByteArray? = runCatching {
        val drawable = context.packageManager.getApplicationIcon(context.applicationInfo)
        val bitmap = if (drawable is BitmapDrawable && drawable.bitmap != null) {
            drawable.bitmap
        } else {
            val width = drawable.intrinsicWidth.coerceAtLeast(128).coerceAtMost(256)
            val height = drawable.intrinsicHeight.coerceAtLeast(128).coerceAtMost(256)
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also { bmp ->
                val canvas = Canvas(bmp)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
            }
        }
        ByteArrayOutputStream().use { baos ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, baos)
            baos.toByteArray()
        }
    }.getOrNull()

    private fun uniqueFileInDirectory(dir: File, desiredName: String): File {
        var candidate = File(dir, desiredName)
        if (!candidate.exists()) return candidate
        val dotIdx = desiredName.lastIndexOf('.')
        val stem = if (dotIdx > 0) desiredName.substring(0, dotIdx) else desiredName
        val ext = if (dotIdx > 0) desiredName.substring(dotIdx) else ""
        var counter = 1
        while (candidate.exists()) {
            candidate = File(dir, "$stem ($counter)$ext")
            counter++
        }
        return candidate
    }

    private fun copyStream(input: InputStream, output: OutputStream): Long {
        val buffer = ByteArray(BUFFER_SIZE)
        var total = 0L
        while (true) {
            val read = input.read(buffer)
            if (read <= 0) break
            output.write(buffer, 0, read)
            total += read
        }
        return total
    }

    private class CountingOutputStream(
        private val delegate: OutputStream,
    ) : OutputStream() {
        var bytesWritten: Long = 0L
            private set

        override fun write(b: Int) {
            delegate.write(b)
            bytesWritten += 1
        }

        override fun write(b: ByteArray, off: Int, len: Int) {
            delegate.write(b, off, len)
            bytesWritten += len
        }

        override fun flush() {
            delegate.flush()
        }

        override fun close() {
            delegate.close()
        }
    }
}
