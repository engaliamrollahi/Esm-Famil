package com.example.polyglot

import android.content.Context
import org.mozilla.javascript.Function
import org.mozilla.javascript.Scriptable
import org.mozilla.javascript.Context as RhinoContext

/**
 * Offline JavaScript (ES6) script engine powered by Mozilla Rhino in interpreted mode
 * (`optimizationLevel = -1`, zero runtime bytecode emission — 100% Play DCL compliant).
 */
object JavaScriptEngineBridge {

    private const val ASSET_PATH = "polyglot/esm_famil_rules.js"

    private val defaultScriptFallback = """
        function buildSmartHintClue(word, revealCount) {
            if (!word) return "";
            var clean = String(word).trim();
            if (clean.length <= 2) return clean;
            var count = Math.max(1, Math.min(clean.length - 1, revealCount || 2));
            var visible = clean.substring(0, count);
            var masked = "";
            for (var i = count; i < clean.length; i++) {
                masked += (clean.charAt(i) === " ") ? " " : "•";
            }
            return visible + masked;
        }
        function scoreFinglishReadability(latinText) {
            if (!latinText) return 0;
            var cleaned = String(latinText).trim().toLowerCase().replace(/[^a-z]/g, "");
            if (cleaned.length < 2) return 0;
            var vowels = cleaned.match(/[aeiouy]/g);
            var vowelCount = vowels ? vowels.length : 0;
            var ratio = vowelCount / cleaned.length;
            var baseScore = Math.min(100, cleaned.length * 11 + Math.round(ratio * 45));
            if (/(sh|ch|kh|gh|zh)/.test(cleaned)) {
                baseScore = Math.min(100, baseScore + 10);
            }
            return baseScore;
        }
        function evaluateRoundGrade(validCount, totalCategories, elapsedSeconds) {
            var total = Math.max(1, Number(totalCategories) || 20);
            var valid = Math.max(0, Math.min(total, Number(validCount) || 0));
            var accuracy = Math.round((valid * 100) / total);
            var speedBonus = elapsedSeconds > 0 && elapsedSeconds <= 45 ? 10 : (elapsedSeconds <= 90 ? 5 : 0);
            var combined = Math.min(100, accuracy + speedBonus);
            if (combined >= 90) return "S";
            if (combined >= 75) return "A";
            if (combined >= 55) return "B";
            if (combined >= 35) return "C";
            return "D";
        }
        function runJsSelfTest(sampleWord) {
            var clue = buildSmartHintClue(sampleWord || "تهران", 2);
            var grade = evaluateRoundGrade(18, 20, 42);
            return "JS-ES6[clue=" + clue + ",grade=" + grade + ",fScore=" + scoreFinglishReadability("shiraz") + "]";
        }
    """.trimIndent()

    @Volatile
    private var cachedScriptSource: String? = null

    fun loadScriptSource(context: Context?): String {
        cachedScriptSource?.let { return it }
        val loaded = if (context != null) {
            runCatching {
                context.assets.open(ASSET_PATH).bufferedReader(Charsets.UTF_8).use { it.readText() }
            }.getOrNull()
        } else {
            val resStream = JavaScriptEngineBridge::class.java.classLoader
                ?.getResourceAsStream(ASSET_PATH)
            resStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
        }
        val resolved = loaded?.takeIf { it.isNotBlank() } ?: defaultScriptFallback
        cachedScriptSource = resolved
        return resolved
    }

    private fun <T> withEngine(
        context: Context?,
        block: (RhinoContext, Scriptable) -> T,
    ): T {
        val rhino = RhinoContext.enter()
        return try {
            rhino.optimizationLevel = -1
            rhino.languageVersion = RhinoContext.VERSION_ES6
            val scope: Scriptable = rhino.initStandardObjects()
            val script = loadScriptSource(context)
            rhino.evaluateString(scope, script, ASSET_PATH, 1, null)
            block(rhino, scope)
        } finally {
            RhinoContext.exit()
        }
    }

    private fun callJsFunction(
        context: Context?,
        fnName: String,
        vararg args: Any,
    ): Any? = withEngine(context) { rhino, scope ->
        val fn = scope.get(fnName, scope) as? Function
            ?: error("JS function '$fnName' not found in $ASSET_PATH")
        fn.call(rhino, scope, scope, args)
    }

    fun buildSmartHintClue(
        word: String,
        revealCount: Int = 2,
        context: Context? = null,
    ): String {
        val res = callJsFunction(context, "buildSmartHintClue", word, revealCount)
        return RhinoContext.toString(res)
    }

    fun scoreFinglishReadability(
        latinText: String,
        context: Context? = null,
    ): Int {
        val res = callJsFunction(context, "scoreFinglishReadability", latinText)
        return (res as? Number)?.toInt() ?: RhinoContext.toNumber(res).toInt()
    }

    fun evaluateRoundGrade(
        validCount: Int,
        totalCategories: Int = 20,
        elapsedSeconds: Int = 60,
        context: Context? = null,
    ): String {
        val res = callJsFunction(
            context,
            "evaluateRoundGrade",
            validCount,
            totalCategories,
            elapsedSeconds,
        )
        return RhinoContext.toString(res)
    }

    fun runSelfTest(
        sampleWord: String = "تهران",
        context: Context? = null,
    ): String {
        val res = callJsFunction(context, "runJsSelfTest", sampleWord)
        return RhinoContext.toString(res)
    }
}
