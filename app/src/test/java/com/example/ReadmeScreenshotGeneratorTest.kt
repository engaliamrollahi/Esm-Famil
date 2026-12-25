package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.model.AppLanguage
import com.example.model.AppStats
import com.example.model.BackgroundAtmosphere
import com.example.model.EnergyState
import com.example.model.GameMode
import com.example.model.GameSettings
import com.example.model.LocalLobbyState
import com.example.model.ThemeMode
import com.example.ui.MainTab
import com.example.ui.components.HubMenuOverlay
import com.example.ui.components.PersianTileBackdrop
import com.example.ui.components.SecondaryScreenHeader
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CheatSheetScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.HomeSetupScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.EsmFamilTheme
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class ReadmeScreenshotGeneratorTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var outputDir: File

    @Before
    fun setUp() {
        assumeTrue(
            "Screenshot capture runs only when -DcaptureScreenshots=true is passed.",
            System.getProperty("captureScreenshots") == "true",
        )
        val userDir = File(System.getProperty("user.dir") ?: ".")
        val projectRoot = if (userDir.name == "app") userDir.parentFile ?: userDir else userDir
        outputDir = File(projectRoot, "docs/screenshots").apply { mkdirs() }
    }

    private fun defaultSettings() = GameSettings(
        language = AppLanguage.PERSIAN,
        themeMode = ThemeMode.DARK,
        backgroundAtmosphere = BackgroundAtmosphere.MOONLIGHT,
    )

    private fun defaultStats() = AppStats(
        playerName = "علی",
        totalGamesPlayed = 24,
        totalWins = 16,
        totalDraws = 4,
        totalLosses = 4,
        totalCareerScore = 2480,
        highScore = 185,
        coins = 640,
        hearts = 8,
        levelPoints = 1650,
    )

    private fun captureScreen(fileName: String, content: @Composable () -> Unit) {
        composeRule.mainClock.autoAdvance = false
        var rootView: View? = null
        composeRule.setContent {
            rootView = LocalView.current.rootView
            EsmFamilTheme(
                themeMode = ThemeMode.DARK,
                language = AppLanguage.PERSIAN,
                backgroundAtmosphere = BackgroundAtmosphere.MOONLIGHT,
                enable3dSurfaces = true,
            ) {
                PersianTileBackdrop(modifier = Modifier.fillMaxSize()) {
                    content()
                }
            }
        }
        composeRule.mainClock.advanceTimeBy(450L)
        composeRule.runOnIdle {
            val view = requireNotNull(rootView) { "Root view unavailable for $fileName" }
            val width = view.width.takeIf { it > 0 } ?: 1080
            val height = view.height.takeIf { it > 0 } ?: 2400
            view.measure(
                View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY),
            )
            view.layout(0, 0, width, height)
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            view.draw(canvas)
            val target = File(outputDir, fileName)
            FileOutputStream(target).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            bitmap.recycle()
        }
    }

    @Test
    fun `capture 01 home play deck`() {
        captureScreen("home.png") {
            HomeSetupScreen(
                settings = defaultSettings(),
                stats = defaultStats(),
                selectedGameMode = GameMode.AI,
                localLobbyState = LocalLobbyState(),
                isBluetoothSupported = true,
                isBluetoothEnabled = true,
                missingBluetoothHostPermissions = { emptyList() },
                missingBluetoothScanPermissions = { emptyList() },
                onSelectGameMode = {},
                onSelectLocalTransport = {},
                onStartLocalHosting = {},
                onStartLocalDiscovery = {},
                onConnectLocalPeer = {},
                onConnectDirectWifi = { _, _ -> },
                onDisconnectLocalLobby = {},
                onStartGame = {},
                onOpenProfile = {},
                onOpenSettings = {},
                achievementsUnlockedCount = 18,
                achievementsTotalCount = 100,
                energyState = EnergyState(currentEnergy = 8, maxEnergy = 10),
                isDarkTheme = true,
            )
        }
    }

    @Test
    fun `capture 02 hub menu overlay`() {
        captureScreen("menu.png") {
            HubMenuOverlay(
                visible = true,
                currentRoute = MainTab.HOME.route,
                isDarkTheme = true,
                language = AppLanguage.PERSIAN,
                level = 8,
                coins = 640,
                achievementsUnlocked = 18,
                achievementsTotal = 100,
                onClose = {},
                onSelectTab = {},
                onOpenAchievements = {},
                onToggleTheme = {},
            )
        }
    }

    @Test
    fun `capture 03 cheat sheet library`() {
        captureScreen("cheat_sheet.png") {
            Column(modifier = Modifier.fillMaxSize()) {
                SecondaryScreenHeader(
                    title = "کتابخانه کلمات",
                    isDarkTheme = true,
                    language = AppLanguage.PERSIAN,
                    onBack = {},
                    onToggleTheme = {},
                    onOpenHubMenu = {},
                )
                CheatSheetScreen(
                    onShowMessage = {},
                    onPlayTapSound = {},
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    @Test
    fun `capture 04 settings studio`() {
        captureScreen("settings.png") {
            Column(modifier = Modifier.fillMaxSize()) {
                SecondaryScreenHeader(
                    title = "تنظیمات",
                    isDarkTheme = true,
                    language = AppLanguage.PERSIAN,
                    onBack = {},
                    onToggleTheme = {},
                    onOpenHubMenu = {},
                )
                SettingsScreen(
                    settings = defaultSettings(),
                    stats = defaultStats(),
                    onSetSoundEnabled = {},
                    onSetThemeMode = {},
                    onSetTimerSeconds = {},
                    onSetBotDifficulty = {},
                    onResetStats = {},
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    @Test
    fun `capture 05 guide screen`() {
        captureScreen("guide.png") {
            Column(modifier = Modifier.fillMaxSize()) {
                SecondaryScreenHeader(
                    title = "راهنما",
                    isDarkTheme = true,
                    language = AppLanguage.PERSIAN,
                    onBack = {},
                    onToggleTheme = {},
                    onOpenHubMenu = {},
                )
                GuideScreen(modifier = Modifier.weight(1f))
            }
        }
    }

    @Test
    fun `capture 06 about screen`() {
        captureScreen("about.png") {
            Column(modifier = Modifier.fillMaxSize()) {
                SecondaryScreenHeader(
                    title = "درباره",
                    isDarkTheme = true,
                    language = AppLanguage.PERSIAN,
                    onBack = {},
                    onToggleTheme = {},
                    onOpenHubMenu = {},
                )
                AboutScreen(modifier = Modifier.weight(1f))
            }
        }
    }
}
