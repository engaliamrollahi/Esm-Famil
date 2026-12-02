package com.example

import android.app.Activity
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.audio.SoundManager
import com.example.games.PlayGamesManager
import com.example.model.AppLanguage
import com.example.model.MusicTrack
import com.example.model.SoundEffectPack
import com.example.ui.screens.AboutScreen
import com.example.ui.theme.EsmFamilTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "fa")
class LifecycleAndBinderSafetyTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `soundManager foreground background and release are safe`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val soundManager = SoundManager(context)
        soundManager.setSoundEnabled(false)
        soundManager.setSoundEffectPack(SoundEffectPack.PERSIAN_DAF)
        soundManager.setMusicTrack(MusicTrack.PERSIAN_LUTE)
        soundManager.setMusicEnabled(true)
        soundManager.setAppForeground(true)
        soundManager.setSoundEnabled(true)
        soundManager.playTap()
        soundManager.setAppForeground(false)
        soundManager.setMusicEnabled(false)
        soundManager.setSoundEnabled(false)
        soundManager.release()
        // Idempotent second release
        soundManager.release()
        assertTrue(true)
    }

    @Test
    fun `playGamesManager checkSignInStatus skips IPC when Play Games app is absent`() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        val manager = PlayGamesManager()
        manager.checkSignInStatus(activity, language = AppLanguage.PERSIAN, force = false)

        // Allow IO coroutine to update state
        val deadline = System.currentTimeMillis() + 3_000L
        while (System.currentTimeMillis() < deadline && manager.state.value.isPlayGamesAppInstalled) {
            Thread.sleep(25L)
        }

        val state = manager.state.value
        assertFalse(state.isPlayGamesAppInstalled)
        assertFalse(state.isSignedIn)
        assertFalse(state.isChecking)
        manager.close()
    }

    @Test
    fun `aboutScreen shows telegram handle, expandable features & changelog, and bottom store links`() {
        composeRule.setContent {
            EsmFamilTheme(language = AppLanguage.PERSIAN) {
                AboutScreen()
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("about_telegram_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("about_telegram_handle", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("@EngAliAmr", useUnmergedTree = true).assertIsDisplayed()

        // Changelog starts collapsed
        composeRule.onNodeWithTag("changelog_v20").assertDoesNotExist()

        // Expand Features dropdown
        composeRule.onNodeWithTag("about_features_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("پوشش کامل ۲۰ دسته‌بندی و ۳۲ حرف", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()

        // Expand Changelog dropdown
        composeRule.onNodeWithTag("about_changelog_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("changelog_v29").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("changelog_v28").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("changelog_v27").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("changelog_v26").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("changelog_v25").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("changelog_v24").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("changelog_v23").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("changelog_v22").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("changelog_v21").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("changelog_v20").performScrollTo().assertIsDisplayed()

        // Expand Permissions dropdown
        composeRule.onNodeWithTag("about_permissions_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("حافظه داخلی (پوشه دانلود)", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()

        // Google Play Rate & Review Card + Bottom Official Links
        composeRule.onNodeWithTag("about_rate_review_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("about_google_play_link").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("about_github_link").performScrollTo().assertIsDisplayed()
    }
}
