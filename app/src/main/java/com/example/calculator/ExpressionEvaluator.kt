package com.example.calculator

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.*

object ExpressionEvaluator {

    /**
     * Evaluates a mathematical expression string.
     * @param expr The expression string (e.g. "3 + 5 × sin(30)")
     * @param isDegreeMode Whether trig functions accept degrees or radians
     * @return Result string formatted cleanly, or "Error"
     */
    fun evaluate(expr: String, isDegreeMode: Boolean = true): String {
        if (expr.isBlank()) return "0"

        try {
            val sanitized = sanitize(expr)
            val rawTokens = tokenize(sanitized)
            val tokens = insertImplicitMultiplication(rawTokens)
            val postfix = infixToPostfix(tokens)
            val result = evaluatePostfix(postfix, isDegreeMode)

            if (result.isNaN() || result.isInfinite()) {
                return "Error"
            }
            return formatResult(result)
        } catch (e: Exception) {
            return "Error"
        }
    }

    private fun sanitize(expr: String): String {
        var s = expr
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")

        // Auto balance parentheses
        val openCount = s.count { it == '(' }
        val closeCount = s.count { it == ')' }
        if (openCount > closeCount) {
            s += ")".repeat(openCount - closeCount)
        }
        return s
    }

    private fun tokenize(expr: String): List<String> {
        val tokens = mutableListOf<String>()
        var i = 0
        var lastToken: String? = null

        while (i < expr.length) {
            val c = expr[i]

            when {
                c.isWhitespace() -> {
                    i++
                }
                c == '+' || c == '*' || c == '/' || c == '^' || c == '%' || c == '(' || c == ')' || c == '!' -> {
                    tokens.add(c.toString())
                    lastToken = tokens.last()
                    i++
                }
                c == '-' -> {
                    val isUnary = lastToken == null || lastToken in listOf("+", "-", "*", "/", "^", "%", "(")
                    if (isUnary) {
                        tokens.add("~")
                    } else {
                        tokens.add("-")
                    }
                    lastToken = tokens.last()
                    i++
                }
                c == 'π' -> {
                    tokens.add("π")
                    lastToken = "π"
                    i++
                }
                c == 'e' -> {
                    // Check if 'e' is part of scientific notation like 1e5
                    val prevIsDigit = lastToken != null && lastToken.toDoubleOrNull() != null
                    val nextChar = if (i + 1 < expr.length) expr[i + 1] else ' '
                    if (prevIsDigit && (nextChar.isDigit() || nextChar == '+' || nextChar == '-')) {
                        // Part of scientific notation; let digit parsing handle or combine with previous digit
                        // But if digit was already emitted as token, combine
                        val lastNum = tokens.removeAt(tokens.size - 1)
                        val sb = java.lang.StringBuilder(lastNum)
                        sb.append(c)
                        i++
                        if (i < expr.length && (expr[i] == '+' || expr[i] == '-')) {
                            sb.append(expr[i])
                            i++
                        }
                        while (i < expr.length && expr[i].isDigit()) {
                            sb.append(expr[i])
                            i++
                        }
                        tokens.add(sb.toString())
                        lastToken = tokens.last()
                    } else {
                        tokens.add("e")
                        lastToken = "e"
                        i++
                    }
                }
                c.isDigit() || c == '.' -> {
                    val sb = java.lang.StringBuilder()
                    while (i < expr.length && (expr[i].isDigit() || expr[i] == '.')) {
                        sb.append(expr[i])
                        i++
                    }
                    tokens.add(sb.toString())
                    lastToken = tokens.last()
                }
                c.isLetter() -> {
                    val sb = java.lang.StringBuilder()
                    while (i < expr.length && expr[i].isLetter()) {
                        sb.append(expr[i])
                        i++
                    }
                    val func = sb.toString().lowercase()
                    if (func == "e") {
                        tokens.add("e")
                    } else {
                        tokens.add(func)
                    }
                    lastToken = tokens.last()
                }
                else -> {
                    i++
                }
            }
        }
        return tokens
    }

    private fun insertImplicitMultiplication(tokens: List<String>): List<String> {
        if (tokens.isEmpty()) return tokens
        val result = mutableListOf<String>()

        for (i in tokens.indices) {
            val curr = tokens[i]
            result.add(curr)

            if (i < tokens.size - 1) {
                val next = tokens[i + 1]
                val currIsOperand = isOperand(curr) || curr == ")" || curr == "!"
                val nextIsOperand = isOperand(next) || next == "(" || isFunction(next)

                if (currIsOperand && nextIsOperand) {
                    result.add("*")
                }
            }
        }
        return result
    }

    private fun isOperand(token: String): Boolean {
        return token == "π" || token == "e" || token.toDoubleOrNull() != null
    }

    private fun precedence(op: String): Int {
        return when (op) {
            "~" -> 5
            "!", "^" -> 4
            "*", "/", "%" -> 3
            "+", "-" -> 2
            else -> 0
        }
    }

    private fun isFunction(token: String): Boolean {
        return token in listOf(
            "sin", "cos", "tan", "asin", "acos", "atan",
            "sinh", "cosh", "tanh", "log", "ln", "sqrt", "cbrt", "abs"
        )
    }

    private fun infixToPostfix(tokens: List<String>): List<String> {
        val output = mutableListOf<String>()
        val stack = java.util.ArrayDeque<String>()

        for (token in tokens) {
            when {
                isOperand(token) -> {
                    output.add(token)
                }
                isFunction(token) -> {
                    stack.push(token)
                }
                token == "(" -> {
                    stack.push(token)
                }
                token == ")" -> {
                    while (stack.isNotEmpty() && stack.peek() != "(") {
                        output.add(stack.pop())
                    }
                    if (stack.isNotEmpty() && stack.peek() == "(") {
                        stack.pop()
                    }
                    if (stack.isNotEmpty() && isFunction(stack.peek())) {
                        output.add(stack.pop())
                    }
                }
                token == "!" -> {
                    output.add(token)
                }
                else -> { // Operator
                    while (stack.isNotEmpty() && (
                            (precedence(stack.peek()) > precedence(token)) ||
                            (precedence(stack.peek()) == precedence(token) && token != "^" && token != "~")
                        ) && stack.peek() != "(") {
                        output.add(stack.pop())
                    }
                    stack.push(token)
                }
            }
        }

        while (stack.isNotEmpty()) {
            val top = stack.pop()
            if (top != "(" && top != ")") {
                output.add(top)
            }
        }

        return output
    }

    private fun evaluatePostfix(postfix: List<String>, isDegreeMode: Boolean): Double {
        val stack = java.util.ArrayDeque<Double>()

        for (token in postfix) {
            when {
                token == "π" -> stack.push(Math.PI)
                token == "e" -> stack.push(Math.E)
                token.toDoubleOrNull() != null -> stack.push(token.toDouble())
                token == "~" -> {
                    val a = if (stack.isNotEmpty()) stack.pop() else 0.0
                    stack.push(-a)
                }
                token == "!" -> {
                    val a = if (stack.isNotEmpty()) stack.pop() else 0.0
                    stack.push(factorial(a))
                }
                isFunction(token) -> {
                    val a = if (stack.isNotEmpty()) stack.pop() else 0.0
                    val result = when (token) {
                        "sin" -> evalSin(a, isDegreeMode)
                        "cos" -> evalCos(a, isDegreeMode)
                        "tan" -> evalTan(a, isDegreeMode)
                        "asin" -> {
                            val rad = asin(a)
                            if (isDegreeMode) Math.toDegrees(rad) else rad
                        }
                        "acos" -> {
                            val rad = acos(a)
                            if (isDegreeMode) Math.toDegrees(rad) else rad
                        }
                        "atan" -> {
                            val rad = atan(a)
                            if (isDegreeMode) Math.toDegrees(rad) else rad
                        }
                        "sinh" -> sinh(a)
                        "cosh" -> cosh(a)
                        "tanh" -> tanh(a)
                        "log" -> log10(a)
                        "ln" -> ln(a)
                        "sqrt" -> sqrt(a)
                        "cbrt" -> cbrt(a)
                        "abs" -> abs(a)
                        else -> 0.0
                    }
                    stack.push(result)
                }
                else -> { // Binary operator
                    val b = if (stack.isNotEmpty()) stack.pop() else 0.0
                    val a = if (stack.isNotEmpty()) stack.pop() else 0.0

                    val res = when (token) {
                        "+" -> a + b
                        "-" -> a - b
                        "*" -> a * b
                        "/" -> a / b
                        "%" -> a % b
                        "^" -> a.pow(b)
                        else -> 0.0
                    }
                    stack.push(res)
                }
            }
        }

        return if (stack.isNotEmpty()) stack.pop() else 0.0
    }

    private fun evalSin(a: Double, isDegreeMode: Boolean): Double {
        if (!isDegreeMode) return sin(a)
        val norm = (a % 360.0 + 360.0) % 360.0
        return when {
            norm == 0.0 || norm == 180.0 -> 0.0
            norm == 90.0 -> 1.0
            norm == 270.0 -> -1.0
            else -> sin(Math.toRadians(a))
        }
    }

    private fun evalCos(a: Double, isDegreeMode: Boolean): Double {
        if (!isDegreeMode) return cos(a)
        val norm = (a % 360.0 + 360.0) % 360.0
        return when {
            norm == 90.0 || norm == 270.0 -> 0.0
            norm == 0.0 -> 1.0
            norm == 180.0 -> -1.0
            else -> cos(Math.toRadians(a))
        }
    }

    private fun evalTan(a: Double, isDegreeMode: Boolean): Double {
        if (!isDegreeMode) return tan(a)
        val norm = (a % 360.0 + 360.0) % 360.0
        return when {
            norm == 90.0 || norm == 270.0 -> Double.NaN
            norm == 0.0 || norm == 180.0 -> 0.0
            norm == 45.0 || norm == 225.0 -> 1.0
            norm == 135.0 || norm == 315.0 -> -1.0
            else -> tan(Math.toRadians(a))
        }
    }

    private fun factorial(n: Double): Double {
        if (n < 0) return Double.NaN
        if (n == 0.0 || n == 1.0) return 1.0
        if (n == floor(n) && n <= 170) {
            var fact = 1.0
            for (i in 2..n.toInt()) {
                fact *= i
            }
            return fact
        }
        return sqrt(2 * Math.PI * n) * (n / Math.E).pow(n)
    }

    fun formatResult(value: Double): String {
        if (value.isNaN()) return "Error"
        if (value.isInfinite()) return "Infinity"
        if (value == 0.0 || abs(value) < 1e-12) return "0"

        val rounded = BigDecimal(value).setScale(10, RoundingMode.HALF_UP).stripTrailingZeros()

        val absVal = abs(value)
        return if (absVal >= 1e11 || (absVal < 1e-6 && absVal > 0)) {
            String.format("%.6e", value).replace("e+", "e")
        } else {
            val plain = rounded.toPlainString()
            if (plain.length > 14) {
                String.format("%.8g", value)
            } else {
                plain
            }
        }
    }
}
