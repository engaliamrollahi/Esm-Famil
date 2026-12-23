package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.model.AppLanguage
import com.example.model.AppStats
import com.example.model.GameMode
import com.example.model.GameSettings
import com.example.model.LocalLobbyState
import com.example.ui.MainTab
import com.example.ui.components.HubMenuOverlay
import com.example.ui.components.SecondaryScreenHeader
import com.example.ui.screens.HomeSetupScreen
import com.example.ui.theme.EsmFamilTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TablessHubMenuTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `home screen replaces tabs with top hub menu button and quick access sections grid`() {
        var menuOpened = false
        var themeToggled = false
        var cheatOpened = false
        var profileOpened = false
        var guideOpened = false
        var settingsOpened = false
        var aboutOpened = false
        var trophiesOpened = false

        composeRule.setContent {
            EsmFamilTheme(language = AppLanguage.PERSIAN) {
                HomeSetupScreen(
                    settings = GameSettings(language = AppLanguage.PERSIAN),
                    stats = AppStats(),
                    selectedGameMode = GameMode.AI,
                    localLobbyState = LocalLobbyState(),
                    isBluetoothSupported = false,
                    isBluetoothEnabled = false,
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
                    onOpenProfile = { profileOpened = true },
                    onOpenSettings = { settingsOpened = true },
                    onOpenAchievements = { trophiesOpened = true },
                    onOpenHubMenu = { menuOpened = true },
                    onToggleTheme = { themeToggled = true },
                    onOpenCheatSheet = { cheatOpened = true },
                    onOpenGuide = { guideOpened = true },
                    onOpenAbout = { aboutOpened = true },
                )
            }
        }

        // Legacy tab bar/rail must not exist
        composeRule.onNodeWithTag("nav_tab_home").assertDoesNotExist()
        composeRule.onNodeWithTag("nav_rail_home").assertDoesNotExist()

        // Top Zaban-Eshareh-style controls exist and respond
        composeRule.onNodeWithTag("open_hub_menu_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("home_theme_toggle_button").assertIsDisplayed().performClick()
        assertTrue(menuOpened)
        assertTrue(themeToggled)

        // Clean Play Deck & all 4 collapsible per-section drawers exist
        composeRule.onNodeWithTag("home_play_deck").assertIsDisplayed()
        composeRule.onNodeWithTag("start_game_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("home_accordion_referee_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("solo_referee_card").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("home_accordion_variant_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("game_variant_classic").performScrollTo().assertIsDisplayed()

        // All 6 sections are neatly inside the App Sections drawer
        composeRule.onNodeWithTag("home_accordion_sections_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_sections_quick_grid").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("home_section_cheat_sheet").performScrollTo().performClick()
        composeRule.onNodeWithTag("home_section_profile").performScrollTo().performClick()
        composeRule.onNodeWithTag("home_section_guide").performScrollTo().performClick()
        composeRule.onNodeWithTag("home_section_settings").performScrollTo().performClick()
        composeRule.onNodeWithTag("home_section_about").performScrollTo().performClick()
        composeRule.onNodeWithTag("home_section_achievements").performScrollTo().performClick()

        assertTrue(cheatOpened)
        assertTrue(profileOpened)
        assertTrue(guideOpened)
        assertTrue(settingsOpened)
        assertTrue(aboutOpened)
        assertTrue(trophiesOpened)
    }

    @Test
    fun `hub menu overlay displays all six colorful tiles and quick actions`() {
        var closed = false
        var selectedTab: MainTab? = null
        var toggledTheme = false
        var openedTrophies = false

        composeRule.setContent {
            EsmFamilTheme(language = AppLanguage.PERSIAN) {
                HubMenuOverlay(
                    visible = true,
                    currentRoute = MainTab.HOME.route,
                    isDarkTheme = true,
                    language = AppLanguage.PERSIAN,
                    level = 5,
                    coins = 250,
                    achievementsUnlocked = 12,
                    achievementsTotal = 100,
                    onClose = { closed = true },
                    onSelectTab = { selectedTab = it },
                    onOpenAchievements = { openedTrophies = true },
                    onToggleTheme = { toggledTheme = true },
                )
            }
        }

        composeRule.onNodeWithTag("hub_menu_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("hub_progress_pill").assertIsDisplayed()
        composeRule.onNodeWithTag("hub_home").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("hub_cheat_sheet").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("hub_profile").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("hub_guide").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("hub_about").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("hub_settings").performScrollTo().assertIsDisplayed().performClick()
        assertEquals(MainTab.SETTINGS, selectedTab)

        composeRule.onNodeWithTag("hub_theme_toggle").assertIsDisplayed().performClick()
        assertTrue(toggledTheme)

        composeRule.onNodeWithTag("hub_achievements_button").assertIsDisplayed().performClick()
        assertTrue(openedTrophies)

        composeRule.onNodeWithTag("hub_close_button").assertIsDisplayed().performClick()
        assertTrue(closed)
    }

    @Test
    fun `secondary screen header fires back, theme toggle, and hub menu actions`() {
        var backClicked = false
        var themeClicked = false
        var menuClicked = false

        composeRule.setContent {
            EsmFamilTheme(language = AppLanguage.PERSIAN) {
                SecondaryScreenHeader(
                    title = "تنظیمات",
                    isDarkTheme = false,
                    language = AppLanguage.PERSIAN,
                    onBack = { backClicked = true },
                    onToggleTheme = { themeClicked = true },
                    onOpenHubMenu = { menuClicked = true },
                )
            }
        }

        composeRule.onNodeWithTag("secondary_screen_header").assertIsDisplayed()
        composeRule.onNodeWithTag("secondary_back_button").performClick()
        composeRule.onNodeWithTag("secondary_theme_toggle").performClick()
        composeRule.onNodeWithTag("secondary_open_hub_menu").performClick()

        assertTrue(backClicked)
        assertTrue(themeClicked)
        assertTrue(menuClicked)
    }
}
