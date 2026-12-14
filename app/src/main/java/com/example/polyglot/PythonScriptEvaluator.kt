package com.example.polyglot

import android.content.Context
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Pure-Kotlin lightweight Python 3 script evaluator that executes bundled `.py` analytics functions
 * from `assets/polyglot/esm_famil_analytics.py` without native NDK bloat or DCL violations.
 */
object PythonScriptEvaluator {

    private const val ASSET_PATH = "polyglot/esm_famil_analytics.py"

    private val defaultPythonFallback = """
        def compute_mastery_index(wins, games_played, avg_accuracy_pct, hint_count):
            safe_games = max(1, games_played)
            win_rate = (wins * 100) // safe_games
            penalty = min(25, hint_count * 2)
            raw = (win_rate * 45 + avg_accuracy_pct * 55) // 100 - penalty
            return max(0, min(100, raw))

        def recommend_timer_seconds(avg_seconds_per_word, category_count):
            estimated = avg_seconds_per_word * max(1, category_count) + 15
            if estimated <= 65:
                return 60
            elif estimated <= 105:
                return 90
            elif estimated <= 150:
                return 120
            else:
                return 180

        def compute_combo_xp(valid_count, round_score, is_challenger):
            base = valid_count * 5 + max(0, round_score) // 2
            if is_challenger:
                return base + 25
            return base
    """.trimIndent()

    data class PyFunctionDef(
        val name: String,
        val params: List<String>,
        val bodyLines: List<Pair<Int, String>>,
    )

    @Volatile
    private var cachedSource: String? = null

    fun loadScriptSource(context: Context?): String {
        cachedSource?.let { return it }
        val loaded = if (context != null) {
            runCatching {
                context.assets.open(ASSET_PATH).bufferedReader(Charsets.UTF_8).use { it.readText() }
            }.getOrNull()
        } else {
            PythonScriptEvaluator::class.java.classLoader
                ?.getResourceAsStream(ASSET_PATH)
                ?.bufferedReader(Charsets.UTF_8)
                ?.use { it.readText() }
        }
        val resolved = loaded?.takeIf { it.isNotBlank() } ?: defaultPythonFallback
        cachedSource = resolved
        return resolved
    }

    fun parseFunctions(source: String): Map<String, PyFunctionDef> {
        val result = linkedMapOf<String, PyFunctionDef>()
        val lines = source.lines()
        var i = 0
        while (i < lines.size) {
            val rawLine = lines[i]
            val trimmed = rawLine.trim()
            if (trimmed.startsWith("def ") && trimmed.endsWith(":")) {
                val signature = trimmed.removePrefix("def ").removeSuffix(":").trim()
                val parenIdx = signature.indexOf('(')
                val closeIdx = signature.lastIndexOf(')')
                if (parenIdx > 0 && closeIdx > parenIdx) {
                    val fnName = signature.substring(0, parenIdx).trim()
                    val params = signature.substring(parenIdx + 1, closeIdx)
                        .split(',')
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                    val body = mutableListOf<Pair<Int, String>>()
                    var j = i + 1
                    while (j < lines.size) {
                        val bRaw = lines[j]
                        val bTrim = bRaw.trim()
                        if (bTrim.isEmpty() || bTrim.startsWith("#")) {
                            j++
                            continue
                        }
                        val indent = bRaw.indexOfFirst { !it.isWhitespace() }.coerceAtLeast(0)
                        if (indent == 0) break
                        body.add(indent to bTrim)
                        j++
                    }
                    result[fnName] = PyFunctionDef(fnName, params, body)
                    i = j
                    continue
                }
            }
            i++
        }
        return result
    }

    fun invokeIntFunction(
        fnName: String,
        args: List<Any>,
        context: Context? = null,
    ): Int {
        val source = loadScriptSource(context)
        val functions = parseFunctions(source)
        val fn = functions[fnName] ?: error("Python function '$fnName' not found in $ASSET_PATH")
        require(args.size == fn.params.size) {
            "Expected ${fn.params.size} args for $fnName, got ${args.size}"
        }
        val env = mutableMapOf<String, Double>()
        fn.params.forEachIndexed { idx, param ->
            env[param] = when (val v = args[idx]) {
                is Boolean -> if (v) 1.0 else 0.0
                is Number -> v.toDouble()
                else -> v.toString().toDoubleOrNull() ?: 0.0
            }
        }
        val result = executeBlock(fn.bodyLines, 0, env)
        return result?.toInt() ?: 0
    }

    private fun executeBlock(
        lines: List<Pair<Int, String>>,
        startIdx: Int,
        env: MutableMap<String, Double>,
    ): Double? {
        if (startIdx >= lines.size) return null
        val blockIndent = lines[startIdx].first
        var idx = startIdx
        while (idx < lines.size) {
            val (indent, stmt) = lines[idx]
            if (indent < blockIndent) break
            if (indent > blockIndent) {
                idx++
                continue
            }
            when {
                stmt.startsWith("return ") -> {
                    val expr = stmt.removePrefix("return ").trim()
                    return evalExpr(expr, env)
                }
                stmt.startsWith("if ") && stmt.endsWith(":") -> {
                    var branchMatched = false
                    var cursor = idx
                    while (cursor < lines.size) {
                        val (cIndent, cStmt) = lines[cursor]
                        if (cIndent != blockIndent) break
                        val isIf = cursor == idx && cStmt.startsWith("if ") && cStmt.endsWith(":")
                        val isElif = cursor > idx && cStmt.startsWith("elif ") && cStmt.endsWith(":")
                        val isElse = cursor > idx && cStmt == "else:"
                        if (!isIf && !isElif && !isElse) break

                        val condTrue = when {
                            isIf -> evalExpr(cStmt.removePrefix("if ").removeSuffix(":").trim(), env) != 0.0
                            isElif -> !branchMatched && evalExpr(cStmt.removePrefix("elif ").removeSuffix(":").trim(), env) != 0.0
                            else -> !branchMatched
                        }
                        val childStart = cursor + 1
                        var childEnd = childStart
                        while (childEnd < lines.size && lines[childEnd].first > blockIndent) {
                            childEnd++
                        }
                        if (condTrue && !branchMatched) {
                            branchMatched = true
                            val sub = executeBlock(lines.subList(childStart, childEnd), 0, env)
                            if (sub != null) return sub
                        }
                        cursor = childEnd
                    }
                    idx = cursor
                }
                else -> {
                    val eqIdx = findAssignmentEquals(stmt)
                    if (eqIdx > 0) {
                        val varName = stmt.substring(0, eqIdx).trim()
                        val rhs = stmt.substring(eqIdx + 1).trim()
                        env[varName] = evalExpr(rhs, env)
                    }
                    idx++
                }
            }
        }
        return null
    }

    private fun findAssignmentEquals(stmt: String): Int {
        for (i in stmt.indices) {
            if (stmt[i] == '=') {
                val prev = stmt.getOrNull(i - 1)
                val next = stmt.getOrNull(i + 1)
                if ((prev == null || prev !in charArrayOf('<', '>', '!', '=')) && next != '=') {
                    return i
                }
            }
        }
        return -1
    }

    private enum class TokType { NUM, ID, OP, LPAREN, RPAREN, COMMA }
    private data class Tok(val type: TokType, val text: String)

    private fun tokenize(expr: String): List<Tok> {
        val tokens = mutableListOf<Tok>()
        var i = 0
        while (i < expr.length) {
            val ch = expr[i]
            when {
                ch.isWhitespace() -> i++
                ch == '(' -> { tokens.add(Tok(TokType.LPAREN, "(")); i++ }
                ch == ')' -> { tokens.add(Tok(TokType.RPAREN, ")")); i++ }
                ch == ',' -> { tokens.add(Tok(TokType.COMMA, ",")); i++ }
                ch.isDigit() || (ch == '.' && expr.getOrNull(i + 1)?.isDigit() == true) -> {
                    val start = i
                    while (i < expr.length && (expr[i].isDigit() || expr[i] == '.')) i++
                    tokens.add(Tok(TokType.NUM, expr.substring(start, i)))
                }
                ch.isLetter() || ch == '_' -> {
                    val start = i
                    while (i < expr.length && (expr[i].isLetterOrDigit() || expr[i] == '_')) i++
                    val word = expr.substring(start, i)
                    when (word) {
                        "and", "or", "not" -> tokens.add(Tok(TokType.OP, word))
                        "True" -> tokens.add(Tok(TokType.NUM, "1"))
                        "False" -> tokens.add(Tok(TokType.NUM, "0"))
                        else -> tokens.add(Tok(TokType.ID, word))
                    }
                }
                else -> {
                    val two = if (i + 1 < expr.length) expr.substring(i, i + 2) else ""
                    if (two in listOf("//", "<=", ">=", "==", "!=")) {
                        tokens.add(Tok(TokType.OP, two))
                        i += 2
                    } else {
                        tokens.add(Tok(TokType.OP, ch.toString()))
                        i++
                    }
                }
            }
        }
        return tokens
    }

    private fun evalExpr(expr: String, env: Map<String, Double>): Double {
        val parser = ExprParser(tokenize(expr), env)
        return parser.parseOr()
    }

    private class ExprParser(
        private val tokens: List<Tok>,
        private val env: Map<String, Double>,
    ) {
        private var pos = 0

        private fun peek(): Tok? = tokens.getOrNull(pos)
        private fun consume(): Tok = tokens[pos++]

        fun parseOr(): Double {
            var left = parseAnd()
            while (peek()?.let { it.type == TokType.OP && it.text == "or" } == true) {
                consume()
                val right = parseAnd()
                left = if (left != 0.0 || right != 0.0) 1.0 else 0.0
            }
            return left
        }

        private fun parseAnd(): Double {
            var left = parseNot()
            while (peek()?.let { it.type == TokType.OP && it.text == "and" } == true) {
                consume()
                val right = parseNot()
                left = if (left != 0.0 && right != 0.0) 1.0 else 0.0
            }
            return left
        }

        private fun parseNot(): Double {
            if (peek()?.let { it.type == TokType.OP && it.text == "not" } == true) {
                consume()
                return if (parseNot() == 0.0) 1.0 else 0.0
            }
            return parseCmp()
        }

        private fun parseCmp(): Double {
            var left = parseAdd()
            while (peek()?.let {
                    it.type == TokType.OP && it.text in listOf("<=", ">=", "==", "!=", "<", ">")
                } == true
            ) {
                val op = consume().text
                val right = parseAdd()
                val res = when (op) {
                    "<=" -> left <= right
                    ">=" -> left >= right
                    "==" -> left == right
                    "!=" -> left != right
                    "<" -> left < right
                    ">" -> left > right
                    else -> false
                }
                left = if (res) 1.0 else 0.0
            }
            return left
        }

        private fun parseAdd(): Double {
            var left = parseMul()
            while (peek()?.let { it.type == TokType.OP && (it.text == "+" || it.text == "-") } == true) {
                val op = consume().text
                val right = parseMul()
                left = if (op == "+") left + right else left - right
            }
            return left
        }

        private fun parseMul(): Double {
            var left = parseUnary()
            while (peek()?.let {
                    it.type == TokType.OP && it.text in listOf("*", "/", "//", "%")
                } == true
            ) {
                val op = consume().text
                val right = parseUnary()
                left = when (op) {
                    "*" -> left * right
                    "/" -> if (right == 0.0) 0.0 else left / right
                    "//" -> if (right == 0.0) 0.0 else kotlin.math.floor(left / right)
                    "%" -> if (right == 0.0) 0.0 else left % right
                    else -> left
                }
            }
            return left
        }

        private fun parseUnary(): Double {
            val tok = peek()
            if (tok != null && tok.type == TokType.OP && (tok.text == "-" || tok.text == "+")) {
                consume()
                val value = parseUnary()
                return if (tok.text == "-") -value else value
            }
            return parsePrimary()
        }

        private fun parsePrimary(): Double {
            val tok = consume()
            return when (tok.type) {
                TokType.NUM -> tok.text.toDouble()
                TokType.LPAREN -> {
                    val v = parseOr()
                    if (peek()?.type == TokType.RPAREN) consume()
                    v
                }
                TokType.ID -> {
                    if (peek()?.type == TokType.LPAREN) {
                        consume() // '('
                        val args = mutableListOf<Double>()
                        if (peek()?.type != TokType.RPAREN) {
                            args.add(parseOr())
                            while (peek()?.type == TokType.COMMA) {
                                consume()
                                args.add(parseOr())
                            }
                        }
                        if (peek()?.type == TokType.RPAREN) consume()
                        evalBuiltin(tok.text, args)
                    } else {
                        env[tok.text] ?: 0.0
                    }
                }
                else -> 0.0
            }
        }

        private fun evalBuiltin(name: String, args: List<Double>): Double = when (name) {
            "max" -> args.maxOrNull() ?: 0.0
            "min" -> args.minOrNull() ?: 0.0
            "abs" -> abs(args.firstOrNull() ?: 0.0)
            "round" -> (args.firstOrNull() ?: 0.0).roundToInt().toDouble()
            "int" -> kotlin.math.truncate(args.firstOrNull() ?: 0.0)
            "float" -> args.firstOrNull() ?: 0.0
            else -> 0.0
        }
    }

    fun computeMasteryIndex(
        wins: Int,
        gamesPlayed: Int,
        avgAccuracyPct: Int,
        hintCount: Int,
        context: Context? = null,
    ): Int = invokeIntFunction(
        fnName = "compute_mastery_index",
        args = listOf(wins, gamesPlayed, avgAccuracyPct, hintCount),
        context = context,
    )

    fun recommendTimerSeconds(
        avgSecondsPerWord: Int,
        categoryCount: Int = 20,
        context: Context? = null,
    ): Int = invokeIntFunction(
        fnName = "recommend_timer_seconds",
        args = listOf(avgSecondsPerWord, categoryCount),
        context = context,
    )

    fun computeComboXp(
        validCount: Int,
        roundScore: Int,
        isChallenger: Boolean,
        context: Context? = null,
    ): Int = invokeIntFunction(
        fnName = "compute_combo_xp",
        args = listOf(validCount, roundScore, isChallenger),
        context = context,
    )
}
