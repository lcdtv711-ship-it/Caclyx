package com.example.math

object SpokenMathParser {

    private val wordNumbers = mapOf(
        "zero" to "0", "oh" to "0",
        "one" to "1", "two" to "2", "three" to "3", "four" to "4",
        "five" to "5", "six" to "6", "seven" to "7", "eight" to "8", "nine" to "9",
        "ten" to "10", "eleven" to "11", "twelve" to "12", "thirteen" to "13",
        "fourteen" to "14", "fifteen" to "15", "sixteen" to "16",
        "seventeen" to "17", "eighteen" to "18", "nineteen" to "19",
        "twenty" to "20", "thirty" to "30", "forty" to "40", "fifty" to "50",
        "sixty" to "60", "seventy" to "70", "eighty" to "80", "ninety" to "90"
    )

    fun toMathExpression(spokenInput: String): String {
        var text = spokenInput.lowercase().trim()
        if (text.isEmpty()) return ""

        // Compound phrases first
        text = text
            .replace("what is ", "")
            .replace("calculate ", "")
            .replace("compute ", "")
            .replace("equals", "")
            .replace("square root of ", "sqrt(")
            .replace("cube root of ", "cbrt(")
            .replace("raised to the power of ", "^")
            .replace("to the power of ", "^")
            .replace("to the power ", "^")
            .replace("squared", "^2")
            .replace("cubed", "^3")
            .replace("divided by", "/")
            .replace("multiplied by", "*")
            .replace("percent of", "% *")
            .replace("percent", "%")
            .replace("open bracket", "(")
            .replace("open parenthesis", "(")
            .replace("close bracket", ")")
            .replace("close parenthesis", ")")
            .replace("sine of ", "sin(")
            .replace("cosine of ", "cos(")
            .replace("tangent of ", "tan(")
            .replace("log of ", "log(")
            .replace("natural log of ", "ln(")
            .replace("plus", "+")
            .replace("add", "+")
            .replace("minus", "-")
            .replace("subtract", "-")
            .replace("times", "*")
            .replace("into", "*")
            .replace("over", "/")
            .replace("power", "^")
            .replace("point", ".")
            .replace("pi", "pi")

        // Replace standalone number words (handle "twenty five" -> "25")
        val tokens = text.split(Regex("\\s+")).filter { it.isNotBlank() }
        val result = StringBuilder()
        var i = 0
        while (i < tokens.size) {
            val cur = tokens[i]
            val tensVal = wordNumbers[cur]?.toIntOrNull()
            val nextVal = if (i + 1 < tokens.size) wordNumbers[tokens[i + 1]]?.toIntOrNull() else null
            if (tensVal != null && tensVal in listOf(20, 30, 40, 50, 60, 70, 80, 90) &&
                nextVal != null && nextVal in 1..9
            ) {
                result.append(tensVal + nextVal).append(" ")
                i += 2
            } else if (wordNumbers.containsKey(cur)) {
                result.append(wordNumbers[cur]).append(" ")
                i++
            } else {
                result.append(cur).append(" ")
                i++
            }
        }

        var expr = result.toString()
            .replace(" )", ")")
            .replace("( ", "(")
            .replace(" . ", ".")
            .trim()

        // Auto-close unclosed parentheses opened by spoken functions like sqrt(
        val openCount = expr.count { it == '(' }
        val closeCount = expr.count { it == ')' }
        if (openCount > closeCount) {
            expr += ")".repeat(openCount - closeCount)
        }
        return expr
    }
}

object OcrMathNormalizer {
    fun extractMathExpression(rawOcrText: String): String {
        if (rawOcrText.isBlank()) return ""
        val lines = rawOcrText.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val candidate = lines.firstOrNull { line ->
            line.any { it.isDigit() } && line.any { it in "+-*/×÷=^()" }
        } ?: lines.firstOrNull { line ->
            line.any { it.isDigit() }
        } ?: rawOcrText

        var cleaned = candidate
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("–", "-")
            .replace("√", "sqrt")
            .replace("π", "pi")
            .replace(Regex("(?<=\\d)[xX](?=\\d|\\()"), "*")
            .replace(Regex("(?<=\\))[xX](?=\\d|\\()"), "*")
            .replace(Regex("(?<=\\d)[oO](?=\\d)"), "0")
            .replace(Regex("[=].*$"), "")
            .trim()

        // Keep only math-safe characters and known function words
        cleaned = cleaned.replace(Regex("\\s+"), " ")
        return cleaned
    }
}
