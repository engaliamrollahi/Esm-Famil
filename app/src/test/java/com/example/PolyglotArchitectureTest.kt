package com.example

import com.example.data.RoundEvaluator
import com.example.model.PersianTextHelper
import com.example.polyglot.JavaScriptEngineBridge
import com.example.polyglot.PolyglotEngineCoordinator
import com.example.polyglot.PythonScriptEvaluator
import com.example.polyglot.java.NativeCBridge
import com.example.polyglot.java.PersianTextKernel
import com.example.polyglot.java.RoundScoringKernel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PolyglotArchitectureTest {

    @Test
    fun `java 11 persian text kernel and round scoring kernel match gameplay rules`() {
        assertEquals("ایران", PersianTextKernel.normalizePersian("  إیران\u200C  "))
        assertEquals("کباب", PersianTextKernel.normalizePersian("كبابِ"))
        assertEquals("۱۲۳۴", PersianTextKernel.toPersianDigits("1234"))
        assertTrue(PersianTextKernel.startsWithTargetLetter("آسمان", "ا"))
        assertTrue(PersianTextKernel.containsAllTargetLetters("آبتین", "ا", "ب"))
        assertFalse(PersianTextKernel.containsAllTargetLetters("آرمین", "ا", "ب"))
        assertTrue(PersianTextKernel.isRepeatedGibberish("سسسس"))

        // Kotlin delegates directly to Java 11 kernels
        assertEquals(
            PersianTextKernel.normalizePersian("آبتین‌خان"),
            PersianTextHelper.normalize("آبتین‌خان"),
        )
        assertEquals(10 to 0, RoundEvaluator.computeScores(localValid = true, opponentValid = false, isShared = false))
        assertEquals(5 to 5, RoundEvaluator.computeScores(localValid = true, opponentValid = true, isShared = true))
        assertEquals(10 to 10, RoundEvaluator.computeScores(localValid = true, opponentValid = true, isShared = false))
        assertEquals(220, RoundScoringKernel.computeMatchCoinReward(120, true, false))
    }

    @Test
    fun `offline javascript ES6 engine executes clue masking, finglish readability and round grading`() {
        val clue = JavaScriptEngineBridge.buildSmartHintClue("تهران", revealCount = 2)
        assertEquals("ته•••", clue)

        val finglishScore = JavaScriptEngineBridge.scoreFinglishReadability("shiraz")
        assertTrue("Expected positive Finglish readability score, got $finglishScore", finglishScore >= 70)

        assertEquals("S", JavaScriptEngineBridge.evaluateRoundGrade(18, 20, 40))
        assertEquals("A", JavaScriptEngineBridge.evaluateRoundGrade(16, 20, 120))
        assertEquals("D", JavaScriptEngineBridge.evaluateRoundGrade(3, 20, 180))

        val selfTest = JavaScriptEngineBridge.runSelfTest("اصفهان")
        assertTrue(selfTest.contains("JS-ES6["))
        assertTrue(selfTest.contains("اص••••"))
    }

    @Test
    fun `on device python 3 script evaluator computes mastery, timer recommendations and combo xp`() {
        val mastery = PythonScriptEvaluator.computeMasteryIndex(
            wins = 14,
            gamesPlayed = 18,
            avgAccuracyPct = 86,
            hintCount = 2,
        )
        // win_rate = 77; raw = (77*45 + 86*55)//100 - 4 = 81 - 4 = 77
        assertEquals(77, mastery)

        assertEquals(60, PythonScriptEvaluator.recommendTimerSeconds(avgSecondsPerWord = 2, categoryCount = 20))
        assertEquals(90, PythonScriptEvaluator.recommendTimerSeconds(avgSecondsPerWord = 4, categoryCount = 20))
        assertEquals(120, PythonScriptEvaluator.recommendTimerSeconds(avgSecondsPerWord = 6, categoryCount = 20))
        assertEquals(180, PythonScriptEvaluator.recommendTimerSeconds(avgSecondsPerWord = 8, categoryCount = 20))

        assertEquals(187, PythonScriptEvaluator.computeComboXp(17, 155, isChallenger = true))
        assertEquals(162, PythonScriptEvaluator.computeComboXp(17, 155, isChallenger = false))
    }

    @Test
    fun `c family native bridge fallback and live 5 language diagnostics run cleanly`() {
        assertEquals(1, NativeCBridge.editDistanceSafe("shiraz", "shiraaz"))
        assertEquals(0, NativeCBridge.editDistanceSafe("tehran", "tehran"))
        assertTrue(NativeCBridge.getRuntimeBannerSafe().isNotBlank())

        val report = PolyglotEngineCoordinator.runLiveDiagnostics(context = null)
        assertEquals(5, report.entries.size)
        assertTrue(report.entries.all { it.isLiveActive })
        assertTrue(report.totalElapsedMicros > 0L)
        assertEquals(
            setOf("kotlin", "java", "javascript", "python", "c_cpp"),
            report.entries.map { it.id }.toSet(),
        )
    }
}
