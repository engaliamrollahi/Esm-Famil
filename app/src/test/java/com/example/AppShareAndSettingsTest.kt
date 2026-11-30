package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.AppExportFormat
import com.example.data.AppShareExporter
import com.example.model.AppLanguage
import com.example.model.AppStats
import com.example.model.GameSettings
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.EsmFamilTheme
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "fa")
class AppShareAndSettingsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `settingsScreen share toggle reveals direct send and save file with APK XAPK AAB options`() {
        composeRule.setContent {
            EsmFamilTheme(language = AppLanguage.PERSIAN) {
                SettingsScreen(
                    settings = GameSettings(language = AppLanguage.PERSIAN),
                    stats = AppStats(),
                    onSetSoundEnabled = {},
                    onSetThemeMode = {},
                    onSetTimerSeconds = {},
                    onSetBotDifficulty = {},
                    onResetStats = {},
                )
            }
        }
        composeRule.waitForIdle()

        // Initially collapsed
        composeRule.onNodeWithTag("settings_share_direct_button").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_share_save_button").assertDoesNotExist()

        // Expand Share App section
        composeRule.onNodeWithTag("settings_share_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_share_direct_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ارسال مستقیم", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("settings_share_save_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ذخیره فایل", useUnmergedTree = true).assertIsDisplayed()

        // Formats stay collapsed until Save File is clicked
        composeRule.onNodeWithTag("settings_export_apk").assertDoesNotExist()

        // Click Save File to reveal APK, XAPK, AAB
        composeRule.onNodeWithTag("settings_share_save_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_export_apk").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_export_xapk").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_export_aab").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("APK", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("XAPK", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("AAB", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `appShareExporter packages valid APK XAPK and AAB archives`() {
        val tempApk = File.createTempFile("sample_base", ".apk")
        try {
            ZipOutputStream(FileOutputStream(tempApk)).use { zip ->
                zip.putNextEntry(ZipEntry("AndroidManifest.xml"))
                zip.write("<manifest/>".toByteArray())
                zip.closeEntry()

                zip.putNextEntry(ZipEntry("classes.dex"))
                zip.write("dex-bytes".toByteArray())
                zip.closeEntry()

                zip.putNextEntry(ZipEntry("resources.arsc"))
                zip.write("arsc-bytes".toByteArray())
                zip.closeEntry()

                zip.putNextEntry(ZipEntry("res/layout/activity_main.xml"))
                zip.write("<FrameLayout/>".toByteArray())
                zip.closeEntry()
            }

            val source = AppShareExporter.InstalledPackageSource(
                packageName = "com.aistudio.esmfamil.pzqmrk",
                appLabel = "اسم فامیل",
                versionName = "20.0",
                versionCode = 20L,
                minSdkVersion = 24,
                targetSdkVersion = 36,
                baseApk = tempApk,
                splitApks = emptyList(),
            )

            // 1. APK copy matches original bytes
            val apkOut = ByteArrayOutputStream()
            AppShareExporter.writePackageBytes(AppExportFormat.APK, source, iconPngBytes = null, output = apkOut)
            assertArrayEquals(tempApk.readBytes(), apkOut.toByteArray())

            // 2. XAPK contains manifest.json and base.apk
            val xapkOut = ByteArrayOutputStream()
            AppShareExporter.writePackageBytes(AppExportFormat.XAPK, source, iconPngBytes = byteArrayOf(1, 2, 3), output = xapkOut)
            val xapkEntries = readZipEntryNames(xapkOut.toByteArray())
            assertTrue("manifest.json" in xapkEntries)
            assertTrue("icon.png" in xapkEntries)
            assertTrue("base.apk" in xapkEntries)

            // 3. AAB contains BundleConfig.json and base module structure
            val aabOut = ByteArrayOutputStream()
            AppShareExporter.writePackageBytes(AppExportFormat.AAB, source, iconPngBytes = null, output = aabOut)
            val aabEntries = readZipEntryNames(aabOut.toByteArray())
            assertTrue("BundleConfig.json" in aabEntries)
            assertTrue("base/manifest/AndroidManifest.xml" in aabEntries)
            assertTrue("base/dex/classes.dex" in aabEntries)
            assertTrue("base/resources.arsc" in aabEntries)
            assertTrue("base/res/layout/activity_main.xml" in aabEntries)
        } finally {
            tempApk.delete()
        }
    }

    private fun readZipEntryNames(bytes: ByteArray): Set<String> {
        val names = mutableSetOf<String>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                names.add(entry.name)
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
        return names
    }
}
