package com.gucalculator.app

import kotlin.math.*

class CalculatorEngine {
    fun evaluate(expression: String, degrees: Boolean): Double =
        Parser(expression, degrees).parse()

    private class Parser(
        private val input: String,
        private val degrees: Boolean
    ) {
        private var pos = 0

        fun parse(): Double {
            val value = expression()
            skip()
            if (pos != input.length) error("Unexpected input")
            return value
        }

        private fun expression(): Double {
            var value = term()
            while (true) {
                skip()
                value = when {
                    match('+') -> value + term()
                    match('-') -> value - term()
                    else -> return value
                }
            }
        }

        private fun term(): Double {
            var value = power()
            while (true) {
                skip()
                value = when {
                    match('*') -> value * power()
                    match('/') -> value / power()
                    else -> return value
                }
            }
        }

        private fun power(): Double {
            val value = postfix()
            skip()
            return if (match('^')) value.pow(power()) else value
        }

        private fun postfix(): Double {
            var value = unary()
            while (true) {
                skip()
                value = when {
                    match('!') -> factorial(value)
                    match('%') -> value / 100.0
                    else -> return value
                }
            }
        }

        private fun unary(): Double {
            skip()
            return when {
                match('+') -> unary()
                match('-') -> -unary()
                else -> primary()
            }
        }

        private fun primary(): Double {
            skip()

            if (match('(')) {
                val value = expression()
                expect(')')
                return value
            }

            if (match('π')) return PI
            if (pos < input.length && input[pos] == 'e') {
                pos++
                return E
            }

            val name = readName()
            if (name != null) {
                val arg = if (match('(')) {
                    val v = expression()
                    expect(')')
                    v
                } else {
                    primary()
                }

                return when (name.lowercase()) {
                    "sin" -> sin(angle(arg))
                    "cos" -> cos(angle(arg))
                    "tan" -> tan(angle(arg))
                    "log" -> log10(arg)
                    "ln" -> ln(arg)
                    "sqrt" -> sqrt(arg)
                    "cbrt" -> cbrt(arg)
                    "abs" -> abs(arg)
                    else -> error("Unknown function: $name")
                }
            }

            val start = pos
            while (pos < input.length && (input[pos].isDigit() || input[pos] == '.')) pos++
            if (start == pos) error("Number expected")
            return input.substring(start, pos).toDouble()
        }

        private fun factorial(value: Double): Double {
            if (value < 0 || value != floor(value)) error("Factorial requires a non-negative integer")
            var result = 1.0
            for (i in 2..value.toInt()) result *= i
            return result
        }

        private fun angle(value: Double) =
            if (degrees) Math.toRadians(value) else value

        private fun readName(): String? {
            skip()
            val start = pos
            while (pos < input.length && input[pos].isLetter()) pos++
            return if (start == pos) null else input.substring(start, pos)
        }

        private fun skip() {
            while (pos < input.length && input[pos].isWhitespace()) pos++
        }

        private fun match(c: Char): Boolean {
            skip()
            if (pos < input.length && input[pos] == c) {
                pos++
                return true
            }
            return false
        }

        private fun expect(c: Char) {
            if (!match(c)) error("Expected $c")
        }
    }
}
