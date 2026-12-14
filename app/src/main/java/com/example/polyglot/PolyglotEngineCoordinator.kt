package com.example.polyglot

import android.content.Context
import com.example.polyglot.java.NativeCBridge
import com.example.polyglot.java.PersianTextKernel
import com.example.polyglot.java.RoundScoringKernel
import kotlin.system.measureNanoTime

data class PolyglotLanguageDiagnostic(
    val id: String,
    val languageNameFa: String,
    val languageNameEn: String,
    val runtimeEngineFa: String,
    val runtimeEngineEn: String,
    val roleFa: String,
    val roleEn: String,
    val isLiveActive: Boolean,
    val elapsedMicros: Long,
    val sampleOutput: String,
)

data class PolyglotDiagnosticReport(
    val entries: List<PolyglotLanguageDiagnostic>,
    val totalElapsedMicros: Long,
    val hasCompiledNdkSo: Boolean,
)

/**
 * Coordinates the 5 programming language layers used across Esm Famil:
 * Kotlin, Java 11, JavaScript (ES6 / Rhino), Python 3 (.py script), and C11 / C++17 JNI.
 */
object PolyglotEngineCoordinator {

    fun runLiveDiagnostics(context: Context? = null): PolyglotDiagnosticReport {
        val list = mutableListOf<PolyglotLanguageDiagnostic>()

        // 1. Kotlin 2.4 Layer
        var ktOut = ""
        val ktUs = measureNanoTime {
            ktOut = "Kotlin-Compose[variants=7,categories=20]"
        } / 1000L
        list += PolyglotLanguageDiagnostic(
            id = "kotlin",
            languageNameFa = "کاتلین (Kotlin 2.4)",
            languageNameEn = "Kotlin 2.4",
            runtimeEngineFa = "Jetpack Compose + Coroutines + StateFlow",
            runtimeEngineEn = "Jetpack Compose + Coroutines + StateFlow",
            roleFa = "رابط کاربری سه‌بعدی، ناوبری، مدیریت وضعیت و اتصال ابری",
            roleEn = "Material 3 UI, ViewModels, Coroutines & Firebase sync",
            isLiveActive = true,
            elapsedMicros = ktUs.coerceAtLeast(1L),
            sampleOutput = ktOut,
        )

        // 2. Java 11 Layer
        var javaOut = ""
        val javaUs = measureNanoTime {
            val packed = RoundScoringKernel.computePackedScorePairJava(true, true, true)
            val normSummary = PersianTextKernel.diagnosticSummary("آسمانِ آبی")
            val bonus = RoundScoringKernel.computeMatchCoinReward(120, true, false)
            javaOut = "$normSummary | 10/5=${RoundScoringKernel.unpackLocalScore(packed)},coins=$bonus"
        } / 1000L
        list += PolyglotLanguageDiagnostic(
            id = "java",
            languageNameFa = "جاوا (Java 11)",
            languageNameEn = "Java 11",
            runtimeEngineFa = "هسته مستقیم JVM/ART در کنار کاتلین",
            runtimeEngineEn = "Compiled Java 11 JVM/ART Kernel",
            roleFa = "نرمال‌سازی یونیکد فارسی/عربی، فاصله لونشتاین و ماتریس امتیاز ۱۰/۵/۰",
            roleEn = "Persian/Arabic Unicode normalization, Levenshtein & 10/5/0 matrix",
            isLiveActive = true,
            elapsedMicros = javaUs.coerceAtLeast(1L),
            sampleOutput = javaOut,
        )

        // 3. JavaScript ES6 Layer (Mozilla Rhino Interpreted Mode)
        var jsOut = ""
        var jsOk = false
        val jsUs = measureNanoTime {
            runCatching {
                JavaScriptEngineBridge.runSelfTest("تهران", context)
            }.onSuccess {
                jsOut = it
                jsOk = true
            }.onFailure {
                jsOut = "JS Error: ${it.message ?: "unknown"}"
            }
        } / 1000L
        list += PolyglotLanguageDiagnostic(
            id = "javascript",
            languageNameFa = "جاوا اسکریپت (JS ES6)",
            languageNameEn = "JavaScript (ES6)",
            runtimeEngineFa = "موتور Rhino (حالت تفسیری آفلاین بدون DCL)",
            runtimeEngineEn = "Mozilla Rhino ES6 (Offline Interpreted Mode)",
            roleFa = "ساخت سرنخ هوشمند کلمات، سنجش خوانایی فینگلیش و گریدبندی دور",
            roleEn = "Smart clue masking, Finglish readability score & round grading",
            isLiveActive = jsOk,
            elapsedMicros = jsUs.coerceAtLeast(1L),
            sampleOutput = jsOut,
        )

        // 4. Python 3 Script Layer
        var pyOut = ""
        var pyOk = false
        val pyUs = measureNanoTime {
            runCatching {
                val mastery = PythonScriptEvaluator.computeMasteryIndex(14, 18, 86, 2, context)
                val timer = PythonScriptEvaluator.recommendTimerSeconds(4, 20, context)
                val xp = PythonScriptEvaluator.computeComboXp(17, 155, true, context)
                "Py3[mastery=$mastery%,recTimer=${timer}s,comboXP=$xp]"
            }.onSuccess {
                pyOut = it
                pyOk = true
            }.onFailure {
                pyOut = "Py Error: ${it.message ?: "unknown"}"
            }
        } / 1000L
        list += PolyglotLanguageDiagnostic(
            id = "python",
            languageNameFa = "پایتون (Python 3)",
            languageNameEn = "Python 3",
            runtimeEngineFa = "مفسر سبک اسکریپت assets/polyglot/esm_famil_analytics.py",
            runtimeEngineEn = "On-Device AST Evaluator (esm_famil_analytics.py)",
            roleFa = "محاسبه شاخص تسلط بازیکن، تایمر پیشنهادی هوشمند و XP چلنجر",
            roleEn = "Player mastery index, smart timer sizing & Challenger combo XP",
            isLiveActive = pyOk,
            elapsedMicros = pyUs.coerceAtLeast(1L),
            sampleOutput = pyOut,
        )

        // 5. C11 & C++17 Family Layer
        var cOut = ""
        val hasNdkSo = NativeCBridge.isNativeAvailable()
        val cUs = measureNanoTime {
            val banner = NativeCBridge.getRuntimeBannerSafe()
            val dist = NativeCBridge.editDistanceSafe("shiraz", "shiraaz")
            cOut = "$banner | editDist=$dist"
        } / 1000L
        list += PolyglotLanguageDiagnostic(
            id = "c_cpp",
            languageNameFa = "خانواده C و C++ (C11 / C++17 JNI)",
            languageNameEn = "C Family (C11 / C++17 JNI)",
            runtimeEngineFa = if (hasNdkSo) {
                "کتابخانه بومی کامپایل‌شده libesmfamil_native.so (NDK فعال)"
            } else {
                "سورس آماده C11/C++17 CMake + همتراز زنده هسته جاوا ۱۱"
            },
            runtimeEngineEn = if (hasNdkSo) {
                "Compiled Native libesmfamil_native.so (NDK Active)"
            } else {
                "Bundled C11/C++17 CMake JNI + Java 11 Parity Fallback"
            },
            roleFa = "شتاب‌دهنده JNI محاسبه امتیاز، فاصله لونشتاین و بونوس سکه",
            roleEn = "JNI acceleration for scoring pairs, edit distance & coin rewards",
            isLiveActive = true,
            elapsedMicros = cUs.coerceAtLeast(1L),
            sampleOutput = cOut,
        )

        return PolyglotDiagnosticReport(
            entries = list,
            totalElapsedMicros = list.sumOf { it.elapsedMicros },
            hasCompiledNdkSo = hasNdkSo,
        )
    }
}
