package com.example

import com.example.model.AppLanguage
import com.example.model.PlayerAvatar
import com.example.ui.localization.title
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerAvatarCatalogTest {

    @Test
    fun avatarCatalog_hasRedesignedHumanAndAtLeastTenGameHeroes() {
        val humanAvatars = PlayerAvatar.entries.filter { it.isHumanCharacter }
        val gameAvatars = PlayerAvatar.entries.filter { it.isGameCharacter }
        val classicAvatars = PlayerAvatar.entries.filter { !it.isHumanCharacter && !it.isGameCharacter }

        assertEquals(8, humanAvatars.size)
        assertTrue(
            "Expected at least 10 famous game character avatars, got ${gameAvatars.size}",
            gameAvatars.size >= 10,
        )
        assertEquals(6, classicAvatars.size)
        assertTrue(PlayerAvatar.entries.all { it.isHumanCharacter != it.isGameCharacter || (!it.isHumanCharacter && !it.isGameCharacter) })
    }

    @Test
    fun avatarCatalog_idsFitProtocolLimitAndHaveLocalizedTitles() {
        val seenIds = mutableSetOf<String>()
        PlayerAvatar.entries.forEach { avatar ->
            assertTrue("Duplicate avatar id: ${avatar.id}", seenIds.add(avatar.id))
            assertTrue(
                "Avatar enum name ${avatar.name} must be <= 32 chars for network/Firestore serialization",
                avatar.name.length <= 32,
            )
            assertTrue(avatar.title(AppLanguage.PERSIAN).isNotBlank())
            assertTrue(avatar.title(AppLanguage.ENGLISH).isNotBlank())
        }
    }
}
