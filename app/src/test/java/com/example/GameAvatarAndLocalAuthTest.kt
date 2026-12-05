package com.example

import com.example.data.LocalAccountAuthManager
import com.example.data.OtpDeliveryChannel
import com.example.data.RegistrationValidationResult
import com.example.model.GameAvatarGenre
import com.example.model.GameCharacterCatalog
import com.example.model.GameFranchise
import com.example.model.PlayerAvatar
import com.example.ui.components.heroDrawableRes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameAvatarAndLocalAuthTest {

    @Test
    fun `every game avatar genre has famous franchises and 3 to 15 characters each`() {
        GameAvatarGenre.entries.forEach { genre ->
            val franchises = GameCharacterCatalog.franchisesFor(genre)
            assertTrue("Genre ${genre.name} should have franchises", franchises.isNotEmpty())
            franchises.forEach { franchise ->
                val heroes = GameCharacterCatalog.charactersFor(franchise)
                assertTrue(
                    "Franchise ${franchise.name} has ${heroes.size} heroes; expected 3..15",
                    heroes.size in 3..15,
                )
            }
        }
        val cod = GameCharacterCatalog.franchisesFor(GameAvatarGenre.ACTION)
            .firstOrNull { it == GameFranchise.CALL_OF_DUTY }
        assertNotNull(cod)
        assertTrue(GameCharacterCatalog.charactersFor(GameFranchise.CALL_OF_DUTY).size in 3..15)
    }

    @Test
    fun `all legacy GAME_ avatars from PlayerAvatar exist in GameCharacterCatalog`() {
        val legacyGameAvatars = PlayerAvatar.entries.filter { it.isGameCharacter }
        assertEquals(12, legacyGameAvatars.size)
        legacyGameAvatars.forEach { avatar ->
            val hero = GameCharacterCatalog.defaultHeroForLegacyAvatar(avatar)
            assertNotNull("Legacy avatar ${avatar.name} must map to a categorized hero", hero)
            assertTrue(hero!!.usesLegacyDrawable)
        }
    }

    @Test
    fun `all 93 game character heroes resolve to distinct studio portrait drawables`() {
        val heroes = GameCharacterCatalog.allCharacters
        assertEquals(93, heroes.size)
        val resolvedDrawables = heroes.mapNotNull { hero ->
            val resId = heroDrawableRes(hero)
            assertNotNull("Missing studio portrait drawable for ${hero.id}", resId)
            resId
        }
        assertEquals(93, resolvedDrawables.size)
        assertEquals("Every hero should have a distinct portrait drawable", 93, resolvedDrawables.toSet().size)
    }

    @Test
    fun `registration requires username, password, and at least one of mobile or email`() {
        val missingContact = LocalAccountAuthManager.validateRegistration(
            usernameRaw = "hero_player1",
            passwordRaw = "secret123",
            emailRaw = "",
            mobileRaw = "",
            existingAccounts = emptyList(),
        )
        assertTrue(missingContact is RegistrationValidationResult.Invalid)
        assertTrue((missingContact as RegistrationValidationResult.Invalid).messageFa.contains("حداقل یکی"))

        val mobileOnly = LocalAccountAuthManager.validateRegistration(
            usernameRaw = "hero_mobile",
            passwordRaw = "secret123",
            emailRaw = "",
            mobileRaw = "۰۹۱۲۳۴۵۶۷۸۹",
            existingAccounts = emptyList(),
        )
        assertTrue(mobileOnly is RegistrationValidationResult.Valid)
        assertEquals("+989123456789", (mobileOnly as RegistrationValidationResult.Valid).cleanMobile)

        val emailOnly = LocalAccountAuthManager.validateRegistration(
            usernameRaw = "hero_email",
            passwordRaw = "secret123",
            emailRaw = "Player@Example.COM",
            mobileRaw = "",
            existingAccounts = emptyList(),
        )
        assertTrue(emailOnly is RegistrationValidationResult.Valid)
        assertEquals("player@example.com", (emailOnly as RegistrationValidationResult.Valid).cleanEmail)

        val both = LocalAccountAuthManager.validateRegistration(
            usernameRaw = "hero_both",
            passwordRaw = "secret123",
            emailRaw = "hero@test.ir",
            mobileRaw = "09121112233",
            existingAccounts = emptyList(),
        )
        assertTrue(both is RegistrationValidationResult.Valid)
    }

    @Test
    fun `duplicate usernames and short passwords are rejected`() {
        val existing = listOf(
            LocalAccountAuthManager.createAccountRecord(
                username = "CaptainPrice",
                password = "password1",
                email = "price@tf141.org",
                mobile = "09120001122",
            )
        )
        val duplicate = LocalAccountAuthManager.validateRegistration(
            usernameRaw = "captainprice",
            passwordRaw = "anotherPass",
            emailRaw = "other@tf141.org",
            mobileRaw = "",
            existingAccounts = existing,
        )
        assertTrue(duplicate is RegistrationValidationResult.Invalid)

        val weakPass = LocalAccountAuthManager.validateRegistration(
            usernameRaw = "soap_mac",
            passwordRaw = "123",
            emailRaw = "soap@tf141.org",
            mobileRaw = "",
            existingAccounts = existing,
        )
        assertTrue(weakPass is RegistrationValidationResult.Invalid)
    }

    @Test
    fun `password hashing and 6-digit selectable 2FA OTP challenge work end to end`() {
        val account = LocalAccountAuthManager.createAccountRecord(
            username = "ghost_141",
            password = "StrongPass#40",
            email = "ghost@taskforce.io",
            mobile = "09129876543",
            twoFactorEnabled = true,
            nowMs = 1_000_000L,
        )
        assertTrue(LocalAccountAuthManager.verifyPassword("StrongPass#40", account))
        assertFalse(LocalAccountAuthManager.verifyPassword("wrong_pass", account))

        val emailChallenge = LocalAccountAuthManager.createTwoFactorChallenge(
            account = account,
            preferredChannel = OtpDeliveryChannel.EMAIL,
            nowMs = 1_000_000L,
        )
        assertEquals(OtpDeliveryChannel.EMAIL, emailChallenge.selectedChannel)
        assertEquals(6, emailChallenge.issuedCode.length)
        assertTrue(emailChallenge.issuedCode.all { it.isDigit() })
        assertTrue(emailChallenge.availableChannels.containsAll(listOf(OtpDeliveryChannel.EMAIL, OtpDeliveryChannel.MOBILE)))
        assertEquals("gh***@taskforce.io", emailChallenge.maskedEmail)
        assertEquals("+98 912****543", emailChallenge.maskedMobile)

        val mobileChallenge = LocalAccountAuthManager.createTwoFactorChallenge(
            account = account,
            preferredChannel = OtpDeliveryChannel.MOBILE,
            nowMs = 1_000_500L,
        )
        assertEquals(OtpDeliveryChannel.MOBILE, mobileChallenge.selectedChannel)
        assertEquals("+98 912****543", mobileChallenge.codeSentToDisplay)
        assertNotEquals(0L, mobileChallenge.expiresAtMs)

        val encoded = LocalAccountAuthManager.encodeAccounts(listOf(account))
        val decoded = LocalAccountAuthManager.decodeAccounts(encoded)
        assertEquals(1, decoded.size)
        assertEquals(account.username, decoded.first().username)
        assertEquals(account.passwordHashHex, decoded.first().passwordHashHex)
        assertEquals(account.email, decoded.first().email)
        assertEquals(account.mobile, decoded.first().mobile)
    }
}
