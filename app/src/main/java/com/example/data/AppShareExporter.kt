package com.example.data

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

data class AppExportResult(
    val format: AppExportFormat,
    val fileName: String,
    val savedLocationLabel: String,
    val bytesWritten: Long,
    val contentUri: Uri? = null,
)

class NeedsDocumentCreateException(
    val format: AppExportFormat,
    val suggestedFileName: String,
    val mimeType: String,
) : Exception("Storage Access Framework document selection required on this Android version")

object AppShareExporter {

    private const val BUFFER_SIZE = 16 * 1024
    private const val SHARED_DIR_NAME = "shared_app"

    data class InstalledPackageSource(
        val packageName: String,
        val appLabel: String,
        val versionName: String,
        val versionCode: Long,
        val minSdkVersion: Int,
        val targetSdkVersion: Int,
        val baseApk: File,
        val splitApks: List<File>,
    )

    fun suggestedFileName(context: Context, format: AppExportFormat): String {
        val version = resolveVersionName(context).replace(Regex("[^A-Za-z0-9._-]"), "_")
        return "EsmFamil-v$version.${format.extension}"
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
        )
    }

    suspend fun prepareShareApkUri(context: Context): Result<Pair<Uri, String>> = withContext(Dispatchers.IO) {
        runCatching {
            val source = resolveInstalledSource(context).getOrThrow()
            val fileName = suggestedFileName(context, AppExportFormat.APK)
            val sharedDir = File(context.cacheDir, SHARED_DIR_NAME).apply { mkdirs() }
            sharedDir.listFiles()?.forEach { existing ->
                if (existing.name != fileName) {
                    existing.delete()
                }
            }
            val targetFile = File(sharedDir, fileName)
            if (!targetFile.exists() || targetFile.length() != source.baseApk.length()) {
                source.baseApk.inputStream().use { input ->
                    FileOutputStream(targetFile).use { output ->
                        copyStream(input, output)
                    }
                }
            }
            val authority = "${context.packageName}.fileprovider"
            val uri = FileProvider.getUriForFile(context, authority, targetFile)
            uri to fileName
        }
    }

    fun buildShareChooserIntent(
        context: Context,
        apkUri: Uri,
        fileName: String,
        language: AppLanguage,
    ): Intent {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = AppExportFormat.APK.mimeType
            putExtra(Intent.EXTRA_STREAM, apkUri)
            putExtra(
                Intent.EXTRA_SUBJECT,
                tr(language, "نصب بازی اسم فامیل ($fileName)", "Install Esm Famil ($fileName)"),
            )
            putExtra(
                Intent.EXTRA_TEXT,
                tr(
                    language,
                    "بازی اسم فامیل رو برات فرستادم! فایل APK پیوست‌شده رو نصب کن و بیا مسابقه بدیم.",
                    "Sending you the Esm Famil game! Install the attached APK and let's play.",
                ),
            )
            clipData = ClipData.newUri(context.contentResolver, fileName, apkUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(
            shareIntent,
            tr(language, "ارسال مستقیم برنامه با...", "Send app directly via..."),
        )
    }

    suspend fun exportToDownloads(
        context: Context,
        format: AppExportFormat,
        language: AppLanguage,
    ): Result<AppExportResult> = withContext(Dispatchers.IO) {
        runCatching {
            val source = resolveInstalledSource(context).getOrThrow()
            val fileName = suggestedFileName(context, format)
            val iconPng = extractAppIconPngBytes(context)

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
                    AppExportResult(
                        format = format,
                        fileName = targetFile.name,
                        savedLocationLabel = tr(
                            language,
                            "پوشه دانلود حافظه داخلی (${targetFile.absolutePath})",
                            "Downloads (${targetFile.absolutePath})",
                        ),
                        bytesWritten = bytesWritten,
                        contentUri = Uri.fromFile(targetFile),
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
            val fileName = suggestedFileName(context, format)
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
            )
        }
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
            val splitEntries = source.splitApks.mapIndexed { idx, file ->
                val cleanName = file.name.takeIf { it.endsWith(".apk") } ?: "split_$idx.apk"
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
