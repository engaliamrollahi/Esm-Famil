package com.example.data

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.model.AppLanguage
import com.example.ui.localization.tr
import java.io.File
import java.io.FileOutputStream

data class InstalledCustomFont(
    val filePath: String,
    val displayName: String,
)

object CustomFontManager {
    private const val CUSTOM_FONT_DIR = "custom_fonts"
    private const val CUSTOM_FONT_FILE = "user_custom_font.ttf"
    private const val MAX_FONT_BYTES = 20L * 1024L * 1024L

    fun installFromUri(
        context: Context,
        uri: Uri,
        language: AppLanguage,
    ): Result<InstalledCustomFont> {
        return runCatching {
            val resolver = context.contentResolver
            val rawName = resolveDisplayName(context, uri)
                ?.trim()
                ?.takeIf { it.isNotBlank() }
                ?: "custom_font.ttf"

            val dir = File(context.filesDir, CUSTOM_FONT_DIR).apply { mkdirs() }
            val tempFile = File(dir, "temp_import.font")
            var totalBytes = 0L

            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        totalBytes += read
                        if (totalBytes > MAX_FONT_BYTES) {
                            throw IllegalArgumentException(
                                tr(
                                    language,
                                    "حجم فایل فونت نباید بیشتر از ۲۰ مگابایت باشد.",
                                    "Font file must be smaller than 20 MB.",
                                ),
                            )
                        }
                        output.write(buffer, 0, read)
                    }
                    output.flush()
                }
            } ?: throw IllegalStateException(
                tr(
                    language,
                    "امکان خواندن فایل فونت انتخاب‌شده وجود ندارد.",
                    "Could not open selected font file.",
                ),
            )

            if (totalBytes < 128L || !hasValidFontSignature(tempFile)) {
                tempFile.delete()
                throw IllegalArgumentException(
                    tr(
                        language,
                        "فایل انتخاب‌شده یک فونت معتبر (TTF یا OTF) نیست.",
                        "Selected file is not a valid TTF or OTF font.",
                    ),
                )
            }

            // Validate system Typeface decoding when running on Android
            val typefaceLoaded = runCatching {
                Typeface.createFromFile(tempFile)
            }.getOrNull()
            if (typefaceLoaded == null && !isJvmTestRuntime()) {
                tempFile.delete()
                throw IllegalArgumentException(
                    tr(
                        language,
                        "فونت انتخاب‌شده قابل بارگذاری نیست.",
                        "Unable to decode the selected font file.",
                    ),
                )
            }

            val finalFile = File(dir, CUSTOM_FONT_FILE)
            if (finalFile.exists()) {
                finalFile.delete()
            }
            if (!tempFile.renameTo(finalFile)) {
                tempFile.copyTo(finalFile, overwrite = true)
                tempFile.delete()
            }

            InstalledCustomFont(
                filePath = finalFile.absolutePath,
                displayName = rawName.take(60),
            )
        }
    }

    fun loadComposeFontFamily(filePath: String): FontFamily? {
        if (filePath.isBlank()) return null
        val file = File(filePath)
        if (!file.exists() || !file.canRead() || file.length() < 128L) return null
        return runCatching {
            FontFamily(
                Font(file, FontWeight.Normal),
                Font(file, FontWeight.Medium),
                Font(file, FontWeight.SemiBold),
                Font(file, FontWeight.Bold),
            )
        }.getOrNull()
    }

    fun clearCustomFont(context: Context, currentPath: String = "") {
        runCatching {
            if (currentPath.isNotBlank()) {
                File(currentPath).delete()
            }
            File(File(context.filesDir, CUSTOM_FONT_DIR), CUSTOM_FONT_FILE).delete()
        }
    }

    fun hasValidFontSignature(file: File): Boolean {
        if (!file.exists() || file.length() < 4L) return false
        val header = ByteArray(4)
        val read = runCatching {
            file.inputStream().use { it.read(header) }
        }.getOrDefault(0)
        if (read < 4) return false

        val b0 = header[0].toInt() and 0xFF
        val b1 = header[1].toInt() and 0xFF
        val b2 = header[2].toInt() and 0xFF
        val b3 = header[3].toInt() and 0xFF

        val isTrueType = b0 == 0x00 && b1 == 0x01 && b2 == 0x00 && b3 == 0x00
        val tag = String(header, Charsets.US_ASCII)
        val isOpenType = tag == "OTTO" || tag == "true" || tag == "ttcf" || tag == "typ1"
        return isTrueType || isOpenType
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String? {
        if (uri.scheme == "file") {
            return uri.lastPathSegment
        }
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else {
                        null
                    }
                }
        }.getOrNull() ?: uri.lastPathSegment
    }

    private fun isJvmTestRuntime(): Boolean {
        val runtime = System.getProperty("java.runtime.name").orEmpty()
        val fingerprint = android.os.Build.FINGERPRINT.orEmpty()
        return runtime.contains("Java", ignoreCase = true) && fingerprint.equals("robolectric", ignoreCase = true)
    }
}
