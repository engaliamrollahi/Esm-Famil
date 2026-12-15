package com.example

import com.example.ai.AiPromptBuilder
import com.example.data.AppShareExporter
import com.example.data.LocalAccountAuthManager
import com.example.data.RoundEvaluator
import com.example.data.VariantTextHelper
import com.example.games.PlayInAppUpdateManager
import com.example.games.PlayInAppUpdateState
import com.example.games.PlayInAppUpdateStatus
import com.example.model.AnimationLevel
import com.google.android.play.core.install.model.AppUpdateType
import com.example.model.AppColorPalette
import com.example.model.AppLanguage
import com.example.model.AppSpeedPreset
import com.example.model.BackgroundAtmosphere
import com.example.model.BotDifficulty
import com.example.model.Category
import com.example.model.DailyPromoTier
import com.example.model.EconomyAndEnergyEngine
import com.example.model.EnergyPurchaseStatus
import com.example.model.EnergyState
import com.example.model.GameSettings
import com.example.model.GameVariant
import com.example.model.GraphicsQuality
import com.example.model.ReleaseHistoryCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class V42FeaturesAndPoliciesTest {

    @Test
    fun `paid coffee costs 10 coins and paid energy drink costs 100 coins with orange 15 boost`() {
        val lowEnergy = EnergyState(
            currentEnergy = 4,
            lastResetDateKey = "2026-12-05",
            nextRecoveryAtMs = System.currentTimeMillis() + 180_000L,
        )

        // Insufficient coins rejected cleanly
        val insufficientCoffee = EconomyAndEnergyEngine.purchaseCoffeeEnergy(
            state = lowEnergy,
            currentCoins = 5,
            todayDateKey = "2026-12-05",
        )
        assertEquals(EnergyPurchaseStatus.INSUFFICIENT_COINS, insufficientCoffee.status)
        assertEquals(5, insufficientCoffee.remainingCoins)
        assertEquals(10, insufficientCoffee.requiredCoins)
        assertEquals(4, insufficientCoffee.energyState.currentEnergy)

        // Valid coffee purchase adds +1 energy and deducts 10 coins
        val coffeeOk = EconomyAndEnergyEngine.purchaseCoffeeEnergy(
            state = lowEnergy,
            currentCoins = 50,
            todayDateKey = "2026-12-05",
        )
        assertEquals(EnergyPurchaseStatus.SUCCESS, coffeeOk.status)
        assertEquals(40, coffeeOk.remainingCoins)
        assertEquals(5, coffeeOk.energyState.currentEnergy)

        // Full energy blocks coffee purchase without charging coins
        val fullEnergy = EnergyState(currentEnergy = 10, lastResetDateKey = "2026-12-05")
        val alreadyFull = EconomyAndEnergyEngine.purchaseCoffeeEnergy(
            state = fullEnergy,
            currentCoins = 50,
            todayDateKey = "2026-12-05",
        )
        assertEquals(EnergyPurchaseStatus.ALREADY_FULL, alreadyFull.status)
        assertEquals(50, alreadyFull.remainingCoins)

        // Exhausted energy drink insufficient vs success (100 coins -> 15 orange boost)
        val zeroEnergy = EnergyState(currentEnergy = 0, lastResetDateKey = "2026-12-05")
        val insufficientDrink = EconomyAndEnergyEngine.purchaseEnergyDrinkBoost(
            state = zeroEnergy,
            currentCoins = 99,
            todayDateKey = "2026-12-05",
        )
        assertEquals(EnergyPurchaseStatus.INSUFFICIENT_COINS, insufficientDrink.status)
        assertEquals(100, insufficientDrink.requiredCoins)

        val drinkOk = EconomyAndEnergyEngine.purchaseEnergyDrinkBoost(
            state = zeroEnergy,
            currentCoins = 160,
            todayDateKey = "2026-12-05",
        )
        assertEquals(EnergyPurchaseStatus.SUCCESS, drinkOk.status)
        assertEquals(60, drinkOk.remainingCoins)
        assertEquals(15, drinkOk.energyState.currentEnergy)
        assertTrue(drinkOk.energyState.isOrangeBoosted)
    }

    @Test
    fun `iranian plus 98 mobile normalization handles local and international inputs accurately`() {
        assertEquals("+989123456789", LocalAccountAuthManager.normalizeMobile("09123456789"))
        assertEquals("+989123456789", LocalAccountAuthManager.normalizeMobile("۰۹۱۲۳۴۵۶۷۸۹"))
        assertEquals("+989123456789", LocalAccountAuthManager.normalizeMobile("9123456789"))
        assertEquals("+989123456789", LocalAccountAuthManager.normalizeMobile("00989123456789"))
        assertEquals("+989123456789", LocalAccountAuthManager.normalizeMobile("+989123456789"))

        assertTrue(LocalAccountAuthManager.isValidMobile("09123456789"))
        assertTrue(LocalAccountAuthManager.isValidMobile("+989123456789"))
        assertFalse(LocalAccountAuthManager.isValidMobile("12345"))
    }

    @Test
    fun `ai bot fill rate, pace sliders, and unbeatable online-only behavior work without local fallback`() {
        assertEquals(0.1f, EconomyAndEnergyEngine.botFillRate(BotDifficulty.EASY, 1), 0.001f)
        assertEquals(0.8f, EconomyAndEnergyEngine.botFillRate(BotDifficulty.MEDIUM, 8), 0.001f)
        assertEquals(1.0f, EconomyAndEnergyEngine.botFillRate(BotDifficulty.HARD, 10), 0.001f)
        assertEquals(1.0f, EconomyAndEnergyEngine.botFillRate(BotDifficulty.UNBEATABLE, 2), 0.001f)

        assertEquals(600, EconomyAndEnergyEngine.botPaceSeconds(BotDifficulty.MEDIUM, 1))
        assertEquals(300, EconomyAndEnergyEngine.botPaceSeconds(BotDifficulty.MEDIUM, 6))
        assertEquals(60, EconomyAndEnergyEngine.botPaceSeconds(BotDifficulty.MEDIUM, 10))
        assertEquals(60, EconomyAndEnergyEngine.botPaceSeconds(BotDifficulty.UNBEATABLE, 1))

        // Unbeatable must NEVER pull from offline WordBank when preGeneratedBotAnswers is empty
        val offlineFallbackCheck = RoundEvaluator.evaluateAgainstBot(
            targetLetter = "س",
            playerAnswers = mapOf(Category.BOY_NAME to "سهراب"),
            difficulty = BotDifficulty.UNBEATABLE,
            gameVariant = GameVariant.CLASSIC,
            categories = listOf(Category.BOY_NAME, Category.GIRL_NAME, Category.CITY),
            preGeneratedBotAnswers = emptyMap(),
        )
        assertTrue(offlineFallbackCheck.all { it.botAnswer.isBlank() })

        // When online AI supplies answers, Unbeatable uses them directly
        val onlineSuppliedCheck = RoundEvaluator.evaluateAgainstBot(
            targetLetter = "س",
            playerAnswers = mapOf(Category.BOY_NAME to "سهراب"),
            difficulty = BotDifficulty.UNBEATABLE,
            gameVariant = GameVariant.CLASSIC,
            categories = listOf(Category.BOY_NAME, Category.CITY),
            preGeneratedBotAnswers = mapOf(
                Category.BOY_NAME to "سینا",
                Category.CITY to "ساری",
            ),
        )
        assertEquals("سینا", onlineSuppliedCheck[0].botAnswer)
        assertEquals("ساری", onlineSuppliedCheck[1].botAnswer)
    }

    @Test
    fun `bilingual local persian-english converter translates known entries in both directions`() {
        val faToEn = VariantTextHelper.translateLocalBilingual("سیب", toEnglish = true)
        assertNotNull(faToEn)
        assertEquals("Apple", faToEn)

        val enToFa = VariantTextHelper.translateLocalBilingual("Tehran", toEnglish = false)
        assertNotNull(enToFa)
        assertEquals("تهران", enToFa)

        val catFaToEn = VariantTextHelper.translateLocalBilingual("اسم پسر", toEnglish = true)
        assertEquals("Boy Name", catFaToEn)
    }

    @Test
    fun `customization studio palettes, animation levels, 3d surfaces, graphics quality, and speed presets are valid`() {
        assertEquals(11, AppColorPalette.entries.size)
        assertTrue(AppColorPalette.CUSTOM in AppColorPalette.entries)

        val defaults = GameSettings()
        assertTrue(defaults.enable3dSurfaces)
        val flatSettings = defaults.copy(enable3dSurfaces = false)
        assertFalse(flatSettings.enable3dSurfaces)

        val fastSettings = GameSettings(
            appSpeedPreset = AppSpeedPreset.FAST,
            animationLevel = AnimationLevel.REDUCED,
            graphicsQuality = GraphicsQuality.BALANCED,
        )
        assertTrue(fastSettings.appSpeedPreset.durationScale < 1f)
        assertTrue(fastSettings.effectiveReduceAnimations)
        assertFalse(fastSettings.effectiveAnimationsOff)

        val batterySaverSettings = GameSettings(batterySaverEnabled = true)
        assertTrue(batterySaverSettings.effectiveAnimationsOff)
        assertTrue(batterySaverSettings.effectiveReduceAnimations)
    }

    @Test
    fun `daily promo coin tiers define bronze silver gold rewards and valid midnight countdown`() {
        assertEquals(3, DailyPromoTier.entries.size)
        assertEquals(15, DailyPromoTier.BRONZE.coinReward)
        assertEquals(5, DailyPromoTier.BRONZE.watchSeconds)
        assertEquals(50, DailyPromoTier.SILVER.coinReward)
        assertEquals(10, DailyPromoTier.SILVER.watchSeconds)
        assertEquals(100, DailyPromoTier.GOLD.coinReward)
        assertEquals(15, DailyPromoTier.GOLD.watchSeconds)

        val msUntilMidnight = EconomyAndEnergyEngine.msUntilLocalMidnight()
        assertTrue(msUntilMidnight in 1L..86_400_000L)
    }

    @Test
    fun `release history starts on Azar 1 and ends on Azar 24 at version 73`() {
        val entries = ReleaseHistoryCatalog.entries
        assertEquals(73, entries.size)
        assertEquals("۱۴۰۵/۰۹/۰۱", entries.first().localizedDate(AppLanguage.PERSIAN))
        assertEquals("۱۴۰۵/۰۹/۲۴", entries.last().localizedDate(AppLanguage.PERSIAN))
        assertTrue(entries.zipWithNext().all { (a, b) -> b.releaseGregorianDate >= a.releaseGregorianDate })

        val defaults = GameSettings()
        assertTrue(defaults.playPassiveMode)
        assertEquals(BackgroundAtmosphere.MOONLIGHT, defaults.backgroundAtmosphere)
        assertEquals(com.example.model.AppCardStyle.THEME_MATCHED, defaults.cardStyle)
        assertEquals(5, com.example.model.AppCardStyle.entries.size)
        assertEquals(com.example.model.AppCardStyle.ROYAL_GOLD_BLUE, com.example.model.AppCardStyle.fromId("royal_gold_blue"))
        assertEquals(com.example.model.AppCardStyle.THEME_MATCHED, com.example.model.AppCardStyle.fromId("unknown_style"))
        assertEquals(6, BackgroundAtmosphere.entries.size)
        assertEquals(BackgroundAtmosphere.RAIN, BackgroundAtmosphere.fromId("rain"))
        assertEquals(BackgroundAtmosphere.SNOW, BackgroundAtmosphere.fromId("SNOW"))
        assertEquals(BackgroundAtmosphere.MOONLIGHT, BackgroundAtmosphere.fromId("moonlight"))
        assertEquals(BackgroundAtmosphere.MOONLIGHT, BackgroundAtmosphere.fromId("invalid_mode"))
    }

    @Test
    fun `english and finglish player names expand abbreviations and convert cleanly for voice welcome`() {
        assertEquals("مهندس علی امراللهی", VariantTextHelper.localizePlayerNameLocally("Eng Ali Amrollahi"))
        assertEquals("مهندس علی امراللهی", VariantTextHelper.localizePlayerNameLocally("EngAliAmrollahi"))
        assertEquals("مهندس علی امراللهی", VariantTextHelper.localizePlayerNameLocally("eng.ali_amrollahi"))
        assertEquals("دکتر سارا", VariantTextHelper.localizePlayerNameLocally("Dr. Sara"))
        assertEquals("توسعه‌دهنده رضا", VariantTextHelper.localizePlayerNameLocally("DevReza"))
        assertEquals("پروفسور کیان", VariantTextHelper.localizePlayerNameLocally("Prof. Kian"))
        assertEquals("آقای حسین", VariantTextHelper.localizePlayerNameLocally("Mr Hossein"))
        assertEquals("خانم مریم", VariantTextHelper.localizePlayerNameLocally("Mrs. Maryam"))

        val formalGreeting = VariantTextHelper.buildWelcomeGreetingMessage(
            localizedName = VariantTextHelper.localizePlayerNameLocally("Eng Ali Amrollahi"),
            language = AppLanguage.PERSIAN,
        )
        assertEquals("سلام مهندس علی امراللهی، خوش آمدید.", formalGreeting)

        val slangGreeting = VariantTextHelper.buildWelcomeGreetingMessage(
            localizedName = VariantTextHelper.localizePlayerNameLocally("Dr. Sara"),
            language = AppLanguage.PERSIAN_SLANG,
        )
        assertEquals("سلام دکتر سارا، خیلی خوش اومدی!", slangGreeting)

        assertTrue(VariantTextHelper.needsAiNameLocalization("Eng Ali Amrollahi"))
        assertFalse(VariantTextHelper.needsAiNameLocalization("علی امراللهی"))
        assertFalse(VariantTextHelper.needsAiNameLocalization("بازیکن"))

        val prompt = AiPromptBuilder.buildPlayerNameLocalizationPrompt(
            rawName = "Eng Ali Amrollahi",
            finglishBaseline = "مهندس علی امراللهی",
        )
        assertTrue(prompt.contains("Eng Ali Amrollahi"))
        assertTrue(prompt.contains("مهندس"))
        assertTrue(prompt.contains("دکتر"))
        assertTrue(prompt.contains("توسعه‌دهنده"))

        val sanitized = AiPromptBuilder.sanitizeLocalizedPlayerName(
            rawOutput = "\"سلام مهندس علی امراللهی خوش آمدید\"",
            fallbackBaseline = "مهندس علی امراللهی",
        )
        assertEquals("مهندس علی امراللهی", sanitized)

        val invalidFallback = AiPromptBuilder.sanitizeLocalizedPlayerName(
            rawOutput = "Eng Ali Amrollahi",
            fallbackBaseline = "مهندس علی امراللهی",
        )
        assertEquals("مهندس علی امراللهی", invalidFallback)
    }

    @Test
    fun `apk compatibility inspector validates ARM and x86 universal APKs vs split and broken packages`() {
        val tempDir = java.nio.file.Files.createTempDirectory("apk_compat_test").toFile()
        try {
            val universalApk = File(tempDir, "universal.apk")
            ZipOutputStream(FileOutputStream(universalApk)).use { zip ->
                listOf(
                    "AndroidManifest.xml",
                    "classes.dex",
                    "resources.arsc",
                    "lib/armeabi-v7a/libnative.so",
                    "lib/arm64-v8a/libnative.so",
                    "lib/x86/libnative.so",
                    "lib/x86_64/libnative.so",
                ).forEach { entry ->
                    zip.putNextEntry(ZipEntry(entry))
                    zip.write(byteArrayOf(1, 2, 3, 4))
                    zip.closeEntry()
                }
            }

            val universalReport = AppShareExporter.inspectApkArchiveCompatibility(
                apkFile = universalApk,
                splitCount = 0,
                installerPackageName = null,
            )
            assertTrue(universalReport.isValidArchive)
            assertTrue(universalReport.isUniversalStandalone)
            assertFalse(universalReport.isPlayStoreInstall)
            assertTrue(universalReport.hasAllFourCpuAbis)
            assertFalse(universalReport.isSplitInstall)
            assertEquals(setOf("armeabi-v7a", "arm64-v8a", "x86", "x86_64"), universalReport.nativeAbis)

            val playInstalledReport = AppShareExporter.inspectApkArchiveCompatibility(
                apkFile = universalApk,
                splitCount = 0,
                installerPackageName = com.example.data.ApkCompatibilityReport.PLAY_STORE_PACKAGE_NAME,
            )
            assertTrue(playInstalledReport.isPlayStoreInstall)
            assertTrue(AppShareExporter.isPlayStoreInstallerPackage("com.android.vending"))
            assertFalse(AppShareExporter.isPlayStoreInstallerPackage("com.sec.android.app.samsungapps"))
            assertEquals(
                "https://play.google.com/store/apps/details?id=com.aistudio.esmfamil.pzqmrk",
                AppShareExporter.playStoreAppUrl("com.aistudio.esmfamil.pzqmrk"),
            )

            // Direct share uses universal */* MIME for APK/XAPK and application/zip for Safe ZIP
            assertEquals("*/*", AppShareExporter.resolveShareIntentMimeType(com.example.data.AppExportFormat.APK, isZipWrapped = false))
            assertEquals("*/*", AppShareExporter.resolveShareIntentMimeType(com.example.data.AppExportFormat.XAPK, isZipWrapped = false))
            assertEquals("application/zip", AppShareExporter.resolveShareIntentMimeType(com.example.data.AppExportFormat.APK, isZipWrapped = true))
            assertEquals("EsmFamil-v67.0-b67-universal-safe-share.zip", AppShareExporter.buildSafeZipFileName("EsmFamil-v67.0-b67-universal.apk"))

            // Safe ZIP archive bundles README-INSTALL.txt + full universal APK cleanly
            val source = AppShareExporter.InstalledPackageSource(
                packageName = "com.aistudio.esmfamil.pzqmrk",
                appLabel = "اسم فامیل",
                versionName = "67.0",
                versionCode = 67L,
                minSdkVersion = 24,
                targetSdkVersion = 36,
                baseApk = universalApk,
                splitApks = emptyList(),
            )
            val safeZipBytes = java.io.ByteArrayOutputStream().use { out ->
                AppShareExporter.writeSafeZipShareArchive(
                    innerFormat = com.example.data.AppExportFormat.APK,
                    innerFileName = "EsmFamil-v67.0-b67-universal.apk",
                    source = source,
                    iconPngBytes = null,
                    output = out,
                )
                out.toByteArray()
            }
            val safeZipEntries = mutableSetOf<String>()
            java.util.zip.ZipInputStream(java.io.ByteArrayInputStream(safeZipBytes)).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    safeZipEntries.add(entry.name)
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
            assertEquals(setOf("README-INSTALL.txt", "EsmFamil-v67.0-b67-universal.apk"), safeZipEntries)

            val splitReport = AppShareExporter.inspectApkArchiveCompatibility(
                apkFile = universalApk,
                splitCount = 2,
            )
            assertTrue(splitReport.isValidArchive)
            assertTrue(splitReport.isSplitInstall)
            assertFalse(splitReport.isUniversalStandalone)

            val brokenApk = File(tempDir, "broken.apk")
            ZipOutputStream(FileOutputStream(brokenApk)).use { zip ->
                zip.putNextEntry(ZipEntry("AndroidManifest.xml"))
                zip.write(byteArrayOf(1, 2))
                zip.closeEntry()
            }
            val brokenReport = AppShareExporter.inspectApkArchiveCompatibility(brokenApk)
            assertFalse(brokenReport.isValidArchive)
            assertFalse(brokenReport.isUniversalStandalone)
            assertFalse(brokenReport.hasAllFourCpuAbis)

            // v69: Cafe Bazaar installer detection & zero-lock standalone share safety
            val bazaarReport = AppShareExporter.inspectApkArchiveCompatibility(
                apkFile = universalApk,
                splitCount = 0,
                installerPackageName = com.example.data.ApkCompatibilityReport.BAZAAR_PACKAGE_NAME,
            )
            assertTrue(bazaarReport.isBazaarInstall)
            assertFalse(bazaarReport.isPlayStoreInstall)
            assertFalse(bazaarReport.hasPlayIntegrityLock)
            assertTrue(bazaarReport.isCleanUniversalShareSafe)
            assertFalse(bazaarReport.requiresShareGuardForSecondPhone)
            assertTrue(AppShareExporter.isBazaarInstallerPackage("com.farsitel.bazaar"))
            assertTrue(AppShareExporter.isBazaarInstallerPackage("com.farsitel.bazaar.paid"))
            assertFalse(AppShareExporter.isBazaarInstallerPackage("com.android.vending"))
            assertEquals(
                "https://cafebazaar.ir/app/com.aistudio.esmfamil.pzqmrk",
                AppShareExporter.cafeBazaarAppUrl("com.aistudio.esmfamil.pzqmrk"),
            )

            // v69: Play Pairip integrity lock detection triggers second-phone Share Guard
            val pairipSoApk = File(tempDir, "pairip_lib.apk")
            ZipOutputStream(FileOutputStream(pairipSoApk)).use { zip ->
                listOf(
                    "AndroidManifest.xml",
                    "classes.dex",
                    "resources.arsc",
                    "lib/arm64-v8a/libpairipcore.so",
                ).forEach { entry ->
                    zip.putNextEntry(ZipEntry(entry))
                    zip.write(byteArrayOf(1, 2, 3, 4))
                    zip.closeEntry()
                }
            }
            val pairipLibReport = AppShareExporter.inspectApkArchiveCompatibility(
                apkFile = pairipSoApk,
                splitCount = 0,
                installerPackageName = com.example.data.ApkCompatibilityReport.PLAY_STORE_PACKAGE_NAME,
            )
            assertTrue(pairipLibReport.hasPlayIntegrityLock)
            assertFalse(pairipLibReport.isCleanUniversalShareSafe)
            assertTrue(pairipLibReport.requiresShareGuardForSecondPhone)

            val pairipManifestApk = File(tempDir, "pairip_manifest.apk")
            ZipOutputStream(FileOutputStream(pairipManifestApk)).use { zip ->
                zip.putNextEntry(ZipEntry("AndroidManifest.xml"))
                zip.write("com.pairip.application.Application".toByteArray(Charsets.UTF_8))
                zip.closeEntry()
                listOf("classes.dex", "resources.arsc").forEach { entry ->
                    zip.putNextEntry(ZipEntry(entry))
                    zip.write(byteArrayOf(1, 2, 3))
                    zip.closeEntry()
                }
            }
            val pairipManifestReport = AppShareExporter.inspectApkArchiveCompatibility(
                apkFile = pairipManifestApk,
                splitCount = 0,
                installerPackageName = com.example.data.ApkCompatibilityReport.PLAY_STORE_PACKAGE_NAME,
            )
            assertTrue(pairipManifestReport.hasPlayIntegrityLock)
            assertTrue(pairipManifestReport.requiresShareGuardForSecondPhone)
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `play delta update state formats patch progress and chooses flexible vs immediate update type`() {
        val downloading = PlayInAppUpdateState(
            status = PlayInAppUpdateStatus.DOWNLOADING,
            availableVersionCode = 64,
            bytesDownloaded = 15L * 1024L * 1024L,
            totalBytesToDownload = 30L * 1024L * 1024L,
            isFlexibleAllowed = true,
            isImmediateAllowed = true,
        )
        assertTrue(downloading.isBusy)
        assertTrue(downloading.hasPendingUpdate)
        assertFalse(downloading.isReadyToInstall)
        assertEquals(0.5f, downloading.downloadProgressFraction(), 0.01f)
        assertEquals(50, downloading.downloadProgressPercent())
        assertTrue(downloading.formattedPatchProgress(AppLanguage.ENGLISH).contains("15.0 / 30.0 MB (50%)"))
        assertTrue(downloading.formattedPatchProgress(AppLanguage.PERSIAN).contains("مگابایت"))

        val ready = downloading.copy(status = PlayInAppUpdateStatus.DOWNLOADED)
        assertFalse(ready.isBusy)
        assertTrue(ready.isReadyToInstall)
        assertEquals(1f, ready.downloadProgressFraction(), 0.001f)

        // Default low-priority fresh update prefers FLEXIBLE delta download
        assertEquals(
            AppUpdateType.FLEXIBLE,
            PlayInAppUpdateManager.choosePreferredUpdateType(
                isFlexibleAllowed = true,
                isImmediateAllowed = true,
                preferImmediate = false,
                updatePriority = 1,
                stalenessDays = 1,
            ),
        )
        // High-priority or stale (>=7 days) prefers IMMEDIATE
        assertEquals(
            AppUpdateType.IMMEDIATE,
            PlayInAppUpdateManager.choosePreferredUpdateType(
                isFlexibleAllowed = true,
                isImmediateAllowed = true,
                preferImmediate = false,
                updatePriority = 5,
                stalenessDays = 0,
            ),
        )
        assertEquals(
            AppUpdateType.IMMEDIATE,
            PlayInAppUpdateManager.choosePreferredUpdateType(
                isFlexibleAllowed = true,
                isImmediateAllowed = true,
                preferImmediate = false,
                updatePriority = 0,
                stalenessDays = 10,
            ),
        )
    }
}
