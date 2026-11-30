package com.example

import com.example.data.RoundEvaluator
import com.example.data.VariantTextHelper
import com.example.model.Category
import com.example.model.GameVariant
import com.example.model.MAX_MULTIPLAYER_PLAYERS
import com.example.model.MultiplayerParticipant
import com.example.model.PlayerAvatar
import com.example.network.SyncMessage
import com.example.network.SyncProtocol
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MultiplayerAndConverterTest {

    @Test
    fun `persian reverse and finglish converters work bidirectionally`() {
        assertEquals("یلع", VariantTextHelper.reverseText("علی"))
        assertEquals("علی", VariantTextHelper.reverseText("یلع"))

        val finglish = VariantTextHelper.persianToFinglish("سیب")
        assertTrue(finglish.contains("sib"))

        val backToPersian = VariantTextHelper.finglishToPersianAnyLetter("sara")
        assertEquals("سارا", backToPersian)

        val fruitToPersian = VariantTextHelper.finglishToPersian("sib", "س", Category.FRUIT)
        assertEquals("سیب", fruitToPersian)
    }

    @Test
    fun `evaluateMultiPlayer handles 10 players with shared unique wrong start and referee verdicts`() {
        val participants = (1..10).map { i ->
            MultiplayerParticipant(
                id = "p$i",
                name = "بازیکن $i",
                avatar = PlayerAvatar.ADULT_MAN,
                isHost = i == 1,
                isReferee = i == 2,
            )
        }

        val answersByPlayer = mapOf(
            "p1" to mapOf(Category.BOY_NAME to "سینا", Category.FRUIT to "سیب"),
            "p2" to mapOf(Category.BOY_NAME to "سهیل", Category.FRUIT to "سنجد"),
            "p3" to mapOf(Category.BOY_NAME to "سینا", Category.FRUIT to "سیب"),
            "p4" to mapOf(Category.BOY_NAME to "علی"), // wrong letter for س
            "p5" to mapOf(Category.BOY_NAME to "سعید"),
            "p6" to mapOf(Category.BOY_NAME to "سامان"),
            "p7" to mapOf(Category.BOY_NAME to "سروش"),
            "p8" to mapOf(Category.BOY_NAME to "سیاوش"),
            "p9" to mapOf(Category.BOY_NAME to "سپهر"),
            "p10" to emptyMap(),
        )

        val output = RoundEvaluator.evaluateMultiPlayer(
            targetLetter = "س",
            gameVariant = GameVariant.CLASSIC,
            participants = participants,
            answersByPlayerId = answersByPlayer,
            localPlayerId = "p1",
        )

        val boyEval = output.evaluations.first { it.category == Category.BOY_NAME }
        assertEquals(10, boyEval.peerAnswers.size)

        val p1Boy = boyEval.peerAnswers.first { it.playerId == "p1" }
        val p2Boy = boyEval.peerAnswers.first { it.playerId == "p2" }
        val p3Boy = boyEval.peerAnswers.first { it.playerId == "p3" }
        val p4Boy = boyEval.peerAnswers.first { it.playerId == "p4" }
        val p10Boy = boyEval.peerAnswers.first { it.playerId == "p10" }

        assertTrue(p1Boy.isShared)
        assertEquals(5, p1Boy.score)
        assertEquals(5, p3Boy.score)
        assertFalse(p2Boy.isShared)
        assertEquals(10, p2Boy.score)
        assertFalse(p4Boy.startsWithCorrectLetter)
        assertEquals(0, p4Boy.score)
        assertEquals(0, p10Boy.score)

        assertEquals(10, output.roundScoresByPlayerId["p1"])
        assertEquals(20, output.roundScoresByPlayerId["p2"])
        assertEquals(0, output.roundScoresByPlayerId["p4"])

        // Referee rejects p3's shared BOY_NAME -> p1 becomes unique and jumps from 5 to 10!
        val verdicts = mapOf(
            RoundEvaluator.verdictKey("p3", Category.BOY_NAME) to false,
        )
        val reEvaluated = RoundEvaluator.evaluateMultiPlayer(
            targetLetter = "س",
            gameVariant = GameVariant.CLASSIC,
            participants = participants,
            answersByPlayerId = answersByPlayer,
            localPlayerId = "p1",
            verdicts = verdicts,
        )
        val updatedBoy = reEvaluated.evaluations.first { it.category == Category.BOY_NAME }
        assertEquals(10, updatedBoy.peerAnswers.first { it.playerId == "p1" }.score)
        assertEquals(0, updatedBoy.peerAnswers.first { it.playerId == "p3" }.score)
        assertEquals(15, reEvaluated.roundScoresByPlayerId["p1"])
    }

    @Test
    fun `sync protocol round trips 12 player roster round start all answers stop and verdicts`() {
        assertEquals(12, MAX_MULTIPLAYER_PLAYERS)
        val roster = (1..12).map { i ->
            MultiplayerParticipant(
                id = "p$i",
                name = "Player $i",
                avatar = PlayerAvatar.TEEN_GIRL,
                photoBase64 = if (i == 1) "YWJjMTIz" else "",
                isHost = i == 1,
                isReferee = i == 5,
            )
        }

        val startMsg = SyncMessage.RoundStart(
            roundNumber = 2,
            totalRounds = 3,
            targetLetter = "م",
            timerSeconds = 90,
            isNewMatch = false,
            gameVariant = GameVariant.FINGLISH,
            selectedRefereeId = "p5",
            refereeName = "Player 5",
            participants = roster,
        )
        val decodedStart = SyncProtocol.decode(SyncProtocol.encode(startMsg)) as? SyncMessage.RoundStart
        assertNotNull(decodedStart)
        assertEquals(12, decodedStart?.participants?.size)
        assertEquals("p5", decodedStart?.selectedRefereeId)
        assertEquals(GameVariant.FINGLISH, decodedStart?.gameVariant)
        assertEquals("YWJjMTIz", decodedStart?.participants?.first()?.photoBase64)

        val stopMsg = SyncMessage.StopPressed(roundNumber = 2, byPlayerId = "p9", byPlayerName = "Player 9")
        val decodedStop = SyncProtocol.decode(SyncProtocol.encode(stopMsg)) as? SyncMessage.StopPressed
        assertEquals("p9", decodedStop?.byPlayerId)
        assertEquals("Player 9", decodedStop?.byPlayerName)

        val allSubmissions = roster.associate { p ->
            p.id to mapOf(Category.BOY_NAME to "mohammad", Category.CITY to "mashhad")
        }
        val allAnsMsg = SyncMessage.AllRoundAnswers(
            roundNumber = 2,
            submissions = allSubmissions,
            participants = roster,
        )
        val decodedAll = SyncProtocol.decode(SyncProtocol.encode(allAnsMsg)) as? SyncMessage.AllRoundAnswers
        assertNotNull(decodedAll)
        assertEquals(12, decodedAll?.submissions?.size)
        assertEquals("mohammad", decodedAll?.submissions?.get("p12")?.get(Category.BOY_NAME))

        val verdictsMsg = SyncMessage.RefereeVerdicts(
            roundNumber = 2,
            verdicts = mapOf("p4|BOY_NAME" to false),
        )
        val decodedVerdicts = SyncProtocol.decode(SyncProtocol.encode(verdictsMsg)) as? SyncMessage.RefereeVerdicts
        assertEquals(false, decodedVerdicts?.verdicts?.get("p4|BOY_NAME"))
    }
}
