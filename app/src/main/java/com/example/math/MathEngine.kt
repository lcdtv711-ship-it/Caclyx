package com.example.math

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.*

enum class AngleMode { DEG, RAD }

sealed class MathResult {
    data class Success(val value: Double, val formatted: String) : MathResult()
    data class Error(val message: String) : MathResult()
}

object MathEngine {

    private sealed class Token {
        data class Number(val value: Double) : Token()
        data class Identifier(val name: String) : Token()
        data class Operator(val symbol: String) : Token()
        data object LeftParen : Token()
        data object RightParen : Token()
        data object Comma : Token()
        data object Factorial : Token()
        data object Percent : Token()
    }

    private val functions = setOf(
        "sin", "cos", "tan",
        "asin", "acos", "atan",
        "sinh", "cosh", "tanh",
        "log", "ln", "log2",
        "sqrt", "cbrt", "abs",
        "floor", "ceil", "round",
        "exp", "pow10", "root"
    )

    fun evaluate(
        expression: String,
        angleMode: AngleMode = AngleMode.DEG,
        variables: Map<String, Double> = emptyMap(),
        precision: Int = 10,
        scientificNotation: Boolean = false
    ): MathResult {
        val cleaned = normalizeExpression(expression)
        if (cleaned.isBlank()) {
            return MathResult.Error("Enter an expression")
        }

        val tokens = try {
            tokenize(cleaned)
        } catch (e: IllegalArgumentException) {
            return MathResult.Error(e.message ?: "Invalid syntax")
        }

        if (tokens.isEmpty()) {
            return MathResult.Error("Enter an expression")
        }

        val expanded = insertImplicitMultiplication(tokens)

        return try {
            val parser = Parser(expanded, angleMode, variables)
            val result = parser.parseExpression()
            if (!parser.isAtEnd()) {
                return MathResult.Error("Unexpected token near '${parser.peekLabel()}'")
            }
            if (result.isNaN()) {
                return MathResult.Error("Undefined mathematical result")
            }
            if (result.isInfinite()) {
                return MathResult.Error("Result overflow")
            }
            val cleanZero = if (abs(result) < 1e-15) 0.0 else result
            MathResult.Success(
                value = cleanZero,
                formatted = formatNumber(cleanZero, precision, scientificNotation)
            )
        } catch (e: ArithmeticException) {
            MathResult.Error(e.message ?: "Math error")
        } catch (e: IllegalArgumentException) {
            MathResult.Error(e.message ?: "Invalid expression")
        }
    }

    fun evaluateRaw(
        expression: String,
        angleMode: AngleMode = AngleMode.RAD,
        variables: Map<String, Double> = emptyMap()
    ): Double? {
        val cleaned = normalizeExpression(expression)
        if (cleaned.isBlank()) return null
        return try {
            val tokens = insertImplicitMultiplication(tokenize(cleaned))
            val parser = Parser(tokens, angleMode, variables)
            val value = parser.parseExpression()
            if (!parser.isAtEnd() || value.isNaN() || value.isInfinite()) null else value
        } catch (_: Exception) {
            null
        }
    }

    fun normalizeExpression(raw: String): String {
        return raw
            .replace("×", "*")
            .replace("·", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("–", "-")
            .replace("π", "pi")
            .replace("√(", "sqrt(")
            .replace("√", "sqrt")
            .replace("∛(", "cbrt(")
            .replace("∛", "cbrt")
            .replace("sin⁻¹", "asin")
            .replace("cos⁻¹", "acos")
            .replace("tan⁻¹", "atan")
            .replace("arcsin", "asin")
            .replace("arccos", "acos")
            .replace("arctan", "atan")
            .replace(",", "")
            .trim()
    }

    fun formatNumber(
        value: Double,
        precision: Int = 10,
        forceScientific: Boolean = false
    ): String {
        if (value.isNaN()) return "Error"
        if (value.isInfinite()) return if (value > 0) "Infinity" else "-Infinity"
        val clean = if (abs(value) < 1e-14) 0.0 else value
        val safePrecision = precision.coerceIn(1, 12)

        val absVal = abs(clean)
        if (forceScientific || (absVal != 0.0 && (absVal >= 1e12 || absVal < 1e-6))) {
            val pattern = "%.${min(safePrecision, 6)}E"
            val rawSci = String.format(java.util.Locale.US, pattern, clean)
            val parts = rawSci.split("E")
            if (parts.size == 2) {
                val mantissa = parts[0].trimEnd('0').trimEnd('.')
                val exp = parts[1].toIntOrNull() ?: 0
                return "${mantissa}×10^$exp"
            }
            return rawSci
        }

        val bd = BigDecimal.valueOf(clean)
            .round(MathContext(15, RoundingMode.HALF_UP))
            .setScale(safePrecision, RoundingMode.HALF_UP)
            .stripTrailingZeros()
        return bd.toPlainString()
    }

    fun toFractionString(value: Double, maxDenominator: Int = 10000): String? {
        if (value.isNaN() || value.isInfinite()) return null
        val sign = if (value < 0) -1 else 1
        val x = abs(value)
        if (abs(x - x.roundToLong()) < 1e-9) return null

        var h1 = 1L
        var h2 = 0L
        var k1 = 0L
        var k2 = 1L
        var b = x
        for (i in 0..32) {
            val a = floor(b).toLong()
            val auxH = a * h1 + h2
            h2 = h1
            h1 = auxH
            val auxK = a * k1 + k2
            k2 = k1
            k1 = auxK
            if (k1 > maxDenominator) break
            val approx = h1.toDouble() / k1.toDouble()
            if (abs(x - approx) < 1e-9) {
                return "${sign * h1}/$k1"
            }
            val frac = b - a
            if (frac < 1e-12) break
            b = 1.0 / frac
        }
        return null
    }

    fun findRoots(
        expression: String,
        xMin: Double,
        xMax: Double,
        angleMode: AngleMode = AngleMode.RAD,
        samples: Int = 400
    ): List<Double> {
        if (xMax <= xMin || samples < 10) return emptyList()
        val roots = mutableListOf<Double>()
        val step = (xMax - xMin) / samples
        var prevX = xMin
        var prevY = evaluateRaw(expression, angleMode, mapOf("x" to prevX))

        for (i in 1..samples) {
            val curX = xMin + i * step
            val curY = evaluateRaw(expression, angleMode, mapOf("x" to curX))
            if (prevY != null && curY != null) {
                if (abs(curY) < 1e-9) {
                    addUniqueRoot(roots, curX)
                } else if ((prevY < 0 && curY > 0) || (prevY > 0 && curY < 0)) {
                    // Guard against vertical asymptote jumps
                    if (abs(curY - prevY) < 100.0) {
                        val root = bisectRoot(expression, prevX, curX, angleMode)
                        if (root != null) {
                            val check = evaluateRaw(expression, angleMode, mapOf("x" to root))
                            if (check != null && abs(check) < 1e-3) {
                                addUniqueRoot(roots, root)
                            }
                        }
                    }
                }
            }
            prevX = curX
            prevY = curY
        }
        return roots
    }

    private fun addUniqueRoot(roots: MutableList<Double>, candidate: Double) {
        val clean = if (abs(candidate) < 1e-7) 0.0 else candidate
        if (roots.none { abs(it - clean) < 1e-3 }) {
            roots.add(clean)
        }
    }

    private fun bisectRoot(
        expression: String,
        leftStart: Double,
        rightStart: Double,
        angleMode: AngleMode
    ): Double? {
        var a = leftStart
        var b = rightStart
        var fa = evaluateRaw(expression, angleMode, mapOf("x" to a)) ?: return null
        repeat(40) {
            val mid = 0.5 * (a + b)
            val fm = evaluateRaw(expression, angleMode, mapOf("x" to mid)) ?: return null
            if (abs(fm) < 1e-10) return mid
            if ((fa < 0 && fm < 0) || (fa > 0 && fm > 0)) {
                a = mid
                fa = fm
            } else {
                b = mid
            }
        }
        return 0.5 * (a + b)
    }

    private fun tokenize(input: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        while (i < input.length) {
            val c = input[i]
            when {
                c.isWhitespace() -> i++
                c.isDigit() || c == '.' -> {
                    val start = i
                    var dotCount = 0
                    while (i < input.length && (input[i].isDigit() || input[i] == '.')) {
                        if (input[i] == '.') dotCount++
                        if (dotCount > 1) throw IllegalArgumentException("Invalid decimal number")
                        i++
                    }
                    // Support scientific notation like 1.5E-4 or 2e5
                    if (i < input.length && (input[i] == 'E' || input[i] == 'e')) {
                        val nextIdx = i + 1
                        if (nextIdx < input.length && (input[nextIdx].isDigit() ||
                                ((input[nextIdx] == '+' || input[nextIdx] == '-') &&
                                        nextIdx + 1 < input.length && input[nextIdx + 1].isDigit()))
                        ) {
                            i++
                            if (input[i] == '+' || input[i] == '-') i++
                            while (i < input.length && input[i].isDigit()) i++
                        }
                    }
                    val numStr = input.substring(start, i)
                    val value = numStr.toDoubleOrNull()
                        ?: throw IllegalArgumentException("Invalid number '$numStr'")
                    tokens.add(Token.Number(value))
                }
                c.isLetter() || c == '_' -> {
                    val start = i
                    while (i < input.length && (input[i].isLetterOrDigit() || input[i] == '_')) {
                        i++
                    }
                    val word = input.substring(start, i)
                    tokens.add(Token.Identifier(word))
                }
                c == '+' || c == '-' || c == '*' || c == '/' || c == '^' -> {
                    tokens.add(Token.Operator(c.toString()))
                    i++
                }
                c == '(' -> {
                    tokens.add(Token.LeftParen)
                    i++
                }
                c == ')' -> {
                    tokens.add(Token.RightParen)
                    i++
                }
                c == ';' -> {
                    tokens.add(Token.Comma)
                    i++
                }
                c == '!' -> {
                    tokens.add(Token.Factorial)
                    i++
                }
                c == '%' -> {
                    tokens.add(Token.Percent)
                    i++
                }
                else -> throw IllegalArgumentException("Unsupported symbol '$c'")
            }
        }
        return tokens
    }

    private fun insertImplicitMultiplication(tokens: List<Token>): List<Token> {
        if (tokens.size < 2) return tokens
        val out = mutableListOf<Token>()
        for (i in tokens.indices) {
            val cur = tokens[i]
            if (out.isNotEmpty()) {
                val prev = out.last()
                val prevCanMultiply = prev is Token.Number ||
                    prev is Token.RightParen ||
                    prev is Token.Factorial ||
                    prev is Token.Percent ||
                    (prev is Token.Identifier && prev.name !in functions)
                val curStartsFactor = cur is Token.Number ||
                    cur is Token.LeftParen ||
                    cur is Token.Identifier
                if (prevCanMultiply && curStartsFactor) {
                    out.add(Token.Operator("*"))
                }
            }
            out.add(cur)
        }
        return out
    }

    private class Parser(
        private val tokens: List<Token>,
        private val angleMode: AngleMode,
        private val variables: Map<String, Double>
    ) {
        private var pos = 0

        fun isAtEnd(): Boolean = pos >= tokens.size

        fun peekLabel(): String = tokens.getOrNull(pos)?.toString() ?: "end"

        fun parseExpression(): Double = parseAdditive()

        private fun parseAdditive(): Double {
            var left = parseMultiplicative()
            while (pos < tokens.size) {
                val op = (tokens[pos] as? Token.Operator)?.symbol
                if (op == "+" || op == "-") {
                    pos++
                    val right = parseMultiplicative()
                    left = if (op == "+") left + right else left - right
                } else {
                    break
                }
            }
            return left
        }

        private fun parseMultiplicative(): Double {
            var left = parseUnary()
            while (pos < tokens.size) {
                val op = (tokens[pos] as? Token.Operator)?.symbol
                if (op == "*" || op == "/") {
                    pos++
                    val right = parseUnary()
                    if (op == "/") {
                        if (abs(right) < 1e-18) throw ArithmeticException("Cannot divide by zero")
                        left /= right
                    } else {
                        left *= right
                    }
                } else {
                    break
                }
            }
            return left
        }

        private fun parseUnary(): Double {
            val op = (tokens.getOrNull(pos) as? Token.Operator)?.symbol
            if (op == "+" || op == "-") {
                pos++
                val value = parseUnary()
                return if (op == "-") -value else value
            }
            return parsePower()
        }

        private fun parsePower(): Double {
            val base = parsePostfix()
            val op = (tokens.getOrNull(pos) as? Token.Operator)?.symbol
            if (op == "^") {
                pos++
                val exponent = parseUnary()
                val res = base.pow(exponent)
                if (res.isNaN()) throw ArithmeticException("Invalid power domain")
                return res
            }
            return base
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (pos < tokens.size) {
                when (tokens[pos]) {
                    is Token.Factorial -> {
                        pos++
                        value = factorial(value)
                    }
                    is Token.Percent -> {
                        pos++
                        value /= 100.0
                    }
                    else -> break
                }
            }
            return value
        }

        private fun parsePrimary(): Double {
            if (pos >= tokens.size) {
                throw IllegalArgumentException("Unexpected end of expression")
            }
            return when (val token = tokens[pos]) {
                is Token.Number -> {
                    pos++
                    token.value
                }
                is Token.LeftParen -> {
                    pos++
                    val value = parseExpression()
                    if (tokens.getOrNull(pos) !is Token.RightParen) {
                        throw IllegalArgumentException("Missing closing parenthesis ')'")
                    }
                    pos++
                    value
                }
                is Token.Identifier -> {
                    pos++
                    val name = token.name
                    val lower = name.lowercase()
                    if (lower in functions) {
                        val arg = if (tokens.getOrNull(pos) is Token.LeftParen) {
                            pos++
                            val first = parseExpression()
                            if (lower == "root" && tokens.getOrNull(pos) is Token.Comma) {
                                pos++
                                val second = parseExpression()
                                if (tokens.getOrNull(pos) !is Token.RightParen) {
                                    throw IllegalArgumentException("Missing closing ')'")
                                }
                                pos++
                                return nthRoot(first, second)
                            }
                            if (tokens.getOrNull(pos) !is Token.RightParen) {
                                throw IllegalArgumentException("Missing closing ')' for $name")
                            }
                            pos++
                            first
                        } else {
                            parseUnary()
                        }
                        applyFunction(lower, arg)
                    } else {
                        resolveIdentifier(name)
                    }
                }
                else -> throw IllegalArgumentException("Unexpected token near '${peekLabel()}'")
            }
        }

        private fun resolveIdentifier(name: String): Double {
            variables[name]?.let { return it }
            variables[name.lowercase()]?.let { return it }
            return when (name.lowercase()) {
                "pi" -> Math.PI
                "e" -> Math.E
                else -> throw IllegalArgumentException("Unknown symbol '$name'")
            }
        }

        private fun applyFunction(fn: String, x: Double): Double {
            val rad = if (angleMode == AngleMode.DEG) Math.toRadians(x) else x
            return when (fn) {
                "sin" -> sin(rad)
                "cos" -> cos(rad)
                "tan" -> {
                    val c = cos(rad)
                    if (abs(c) < 1e-12) throw ArithmeticException("tan is undefined at this angle")
                    tan(rad)
                }
                "asin" -> {
                    if (x < -1.0 || x > 1.0) throw ArithmeticException("asin domain is [-1, 1]")
                    val res = asin(x)
                    if (angleMode == AngleMode.DEG) Math.toDegrees(res) else res
                }
                "acos" -> {
                    if (x < -1.0 || x > 1.0) throw ArithmeticException("acos domain is [-1, 1]")
                    val res = acos(x)
                    if (angleMode == AngleMode.DEG) Math.toDegrees(res) else res
                }
                "atan" -> {
                    val res = atan(x)
                    if (angleMode == AngleMode.DEG) Math.toDegrees(res) else res
                }
                "sinh" -> sinh(x)
                "cosh" -> cosh(x)
                "tanh" -> tanh(x)
                "log" -> {
                    if (x <= 0.0) throw ArithmeticException("log domain requires positive value")
                    log10(x)
                }
                "ln" -> {
                    if (x <= 0.0) throw ArithmeticException("ln domain requires positive value")
                    ln(x)
                }
                "log2" -> {
                    if (x <= 0.0) throw ArithmeticException("log2 domain requires positive value")
                    log2(x)
                }
                "sqrt" -> {
                    if (x < 0.0) throw ArithmeticException("Square root of negative number")
                    sqrt(x)
                }
                "cbrt" -> cbrt(x)
                "abs" -> abs(x)
                "floor" -> floor(x)
                "ceil" -> ceil(x)
                "round" -> x.roundToLong().toDouble()
                "exp" -> exp(x)
                "pow10" -> 10.0.pow(x)
                "root" -> sqrt(x)
                else -> throw IllegalArgumentException("Unknown function '$fn'")
            }
        }

        private fun nthRoot(n: Double, x: Double): Double {
            if (abs(n) < 1e-12) throw ArithmeticException("Root degree cannot be zero")
            if (x < 0) {
                val nInt = n.roundToLong()
                if (abs(n - nInt) < 1e-9 && nInt % 2 != 0L) {
                    return -((-x).pow(1.0 / n))
                }
                throw ArithmeticException("Even root of negative number")
            }
            return x.pow(1.0 / n)
        }

        private fun factorial(n: Double): Double {
            if (n < 0 || abs(n - n.roundToLong()) > 1e-9) {
                throw ArithmeticException("Factorial requires non-negative integer")
            }
            val k = n.roundToLong()
            if (k > 170) throw ArithmeticException("Factorial overflow (max 170!)")
            var acc = 1.0
            for (i in 2..k) {
                acc *= i
            }
            return acc
        }
    }
}
