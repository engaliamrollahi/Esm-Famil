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
import org.junit.Assert.assertEquals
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
    fun `settingsScreen share toggle reveals Google Play and GitHub save sections and removes flagged cards`() {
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

        // Removed Polyglot Settings card must not appear
        composeRule.onNodeWithTag("settings_polyglot_card").assertDoesNotExist()

        // Initially collapsed
        composeRule.onNodeWithTag("settings_share_direct_button").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_share_save_button").assertDoesNotExist()

        // Expand Share App section
        composeRule.onNodeWithTag("settings_share_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Flagged red-outlined cards/buttons must not exist
        composeRule.onNodeWithTag("settings_play_passive_card").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_share_compatibility_badge").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_share_safe_zip_button").assertDoesNotExist()

        composeRule.onNodeWithTag("settings_share_direct_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ارسال مستقیم", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("settings_share_save_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ذخیره فایل", useUnmergedTree = true).assertIsDisplayed()

        // Save sections stay collapsed until Save File is clicked
        composeRule.onNodeWithTag("settings_save_google_play_section").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_save_github_section").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_export_apk").assertDoesNotExist()

        // Click Save File to reveal branded Google Play (Original) & GitHub (Play-Passive) sections
        composeRule.onNodeWithTag("settings_share_save_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_save_google_play_section").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_export_apk").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_export_xapk").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_export_aab").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("گوگل‌پلی", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("APK", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("XAPK", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("AAB", useUnmergedTree = true).assertIsDisplayed()

        composeRule.onNodeWithTag("settings_save_github_section").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_export_github_apk").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_share_github_link_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_open_github_releases_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("گیت‌هاب", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `appShareExporter extracts preferred universal APK asset from GitHub release JSON`() {
        val sampleJson = """
            {
              "tag_name": "v72.0",
              "html_url": "https://github.com/engaliamrollahi/Esm-Famil/releases/tag/v72.0",
              "assets": [
                {
                  "name": "EsmFamil-notes.txt",
                  "browser_download_url": "https://example.com/notes.txt"
                },
                {
                  "name": "EsmFamil-arm64.apk",
                  "browser_download_url": "https://github.com/engaliamrollahi/Esm-Famil/releases/download/v72.0/EsmFamil-arm64.apk"
                },
                {
                  "name": "EsmFamil-v72.0-universal.apk",
                  "browser_download_url": "https://github.com/engaliamrollahi/Esm-Famil/releases/download/v72.0/EsmFamil-v72.0-universal.apk"
                }
              ]
            }
        """.trimIndent()
        val parsed = AppShareExporter.extractCleanApkAssetFromReleaseJson(sampleJson)
        assertTrue(parsed != null)
        assertEquals("EsmFamil-v72.0-universal.apk", parsed!!.fileName)
        assertEquals(
            "https://github.com/engaliamrollahi/Esm-Famil/releases/download/v72.0/EsmFamil-v72.0-universal.apk",
            parsed.downloadUrl,
        )
        assertEquals("v72.0", parsed.tagName)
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

    @Test
    fun `settingsScreen category filters expand appearance and custom file manager font controls`() {
        var selectedPalette = com.example.model.AppColorPalette.ROYAL_PERSIAN
        var selectedFont = com.example.model.AppFontPreset.VAZIRMATN
        composeRule.setContent {
            EsmFamilTheme(language = AppLanguage.PERSIAN) {
                SettingsScreen(
                    settings = GameSettings(language = AppLanguage.PERSIAN),
                    stats = AppStats(),
                    onSetSoundEnabled = {},
                    onSetThemeMode = {},
                    onSetColorPalette = { selectedPalette = it },
                    onSetFontPreset = { selectedFont = it },
                    onSetTimerSeconds = {},
                    onSetBotDifficulty = {},
                    onResetStats = {},
                )
            }
        }
        composeRule.waitForIdle()

        // Initially in ALL filter, accordion cards stay collapsed to prevent scroll overload
        composeRule.onNodeWithTag("settings_filter_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_font_pick_file_button").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_palette_emerald_jardin").assertDoesNotExist()

        // Switch to Appearance & Font filter -> expands Appearance and Typography cards automatically
        composeRule.onNodeWithTag("settings_filter_appearance").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_palette_emerald_jardin").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(selectedPalette == com.example.model.AppColorPalette.EMERALD_JARDIN)

        composeRule.onNodeWithTag("settings_font_lalezar").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(selectedFont == com.example.model.AppFontPreset.LALEZAR)

        composeRule.onNodeWithTag("settings_font_pick_file_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_font_scale_large").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `customFontManager validates TTF and OTF binary signatures and rejects non-font files`() {
        val validTtf = File.createTempFile("valid_ttf", ".ttf")
        val validOtf = File.createTempFile("valid_otf", ".otf")
        val invalidFile = File.createTempFile("bad_font", ".txt")
        try {
            validTtf.writeBytes(byteArrayOf(0x00, 0x01, 0x00, 0x00, 0x00, 0x0F))
            validOtf.writeBytes("OTTO\u0000\u000C".toByteArray(Charsets.US_ASCII))
            invalidFile.writeBytes("PK\u0003\u0004not-a-font".toByteArray(Charsets.US_ASCII))

            assertTrue(com.example.data.CustomFontManager.hasValidFontSignature(validTtf))
            assertTrue(com.example.data.CustomFontManager.hasValidFontSignature(validOtf))
            assertTrue(!com.example.data.CustomFontManager.hasValidFontSignature(invalidFile))
        } finally {
            validTtf.delete()
            validOtf.delete()
            invalidFile.delete()
        }
    }

    @Test
    fun `settingsScreen separates player report card from reset settings card`() {
        composeRule.setContent {
            EsmFamilTheme(language = AppLanguage.PERSIAN) {
                SettingsScreen(
                    settings = GameSettings(language = AppLanguage.PERSIAN),
                    stats = AppStats(totalGamesPlayed = 6, totalWins = 4, totalDraws = 1, totalLosses = 1, highScore = 170),
                    onSetSoundEnabled = {},
                    onSetThemeMode = {},
                    onSetTimerSeconds = {},
                    onSetBotDifficulty = {},
                    onResetStats = {},
                )
            }
        }
        composeRule.waitForIdle()

        // Report Card was moved into ProfileScreen in v42
        composeRule.onNodeWithTag("settings_stats_toggle").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_reset_stats_button").assertDoesNotExist()

        // Expand Reset Card -> displays reset customization & reset stats buttons
        composeRule.onNodeWithTag("settings_reset_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_reset_customization_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_reset_stats_button").performScrollTo().assertIsDisplayed()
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
