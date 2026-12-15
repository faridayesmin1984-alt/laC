package com.example.domain

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs

sealed interface CalculationResult {
  data object Empty : CalculationResult
  data class Success(val formatted: String, val value: Double) : CalculationResult
  data class Error(val reason: String) : CalculationResult
}

object CalculatorEngine {

  fun evaluate(expression: String, precision: Int = 4): CalculationResult {
    val cleaned = expression
      .replace("×", "*")
      .replace("÷", "/")
      .replace("−", "-")
      .replace(" ", "")

    if (cleaned.isBlank()) return CalculationResult.Empty

    return try {
      val parser = ExpressionParser(cleaned)
      val value = parser.parseExpression()
      if (!parser.isAtEnd()) {
        return CalculationResult.Error("Invalid expression")
      }
      if (value.isNaN() || value.isInfinite()) {
        return CalculationResult.Error("Cannot divide by zero")
      }
      CalculationResult.Success(
        formatted = formatNumber(value, precision),
        value = value,
      )
    } catch (e: IllegalArgumentException) {
      CalculationResult.Error(e.message ?: "Invalid expression")
    } catch (_: ArithmeticException) {
      CalculationResult.Error("Cannot divide by zero")
    }
  }

  fun formatNumber(value: Double, precision: Int = 4): String {
    if (value.isNaN() || value.isInfinite()) return "Error"
    val safeValue = if (abs(value) < 1e-12) 0.0 else value
    val bd = BigDecimal.valueOf(safeValue)
      .setScale(precision.coerceIn(1, 8), RoundingMode.HALF_UP)
      .stripTrailingZeros()
    val plain = bd.toPlainString()
    return if (plain == "-0") "0" else plain
  }

  private class ExpressionParser(private val input: String) {
    private var pos = 0

    fun isAtEnd(): Boolean = pos >= input.length

    private fun peek(): Char? = if (pos < input.length) input[pos] else null

    private fun consume(): Char = input[pos++]

    fun parseExpression(): Double {
      var result = parseTerm()
      while (true) {
        when (peek()) {
          '+' -> {
            consume()
            result += parseTerm()
          }
          '-' -> {
            consume()
            result -= parseTerm()
          }
          else -> return result
        }
      }
    }

    private fun parseTerm(): Double {
      var result = parseFactor()
      while (true) {
        when (peek()) {
          '*' -> {
            consume()
            result *= parseFactor()
          }
          '/' -> {
            consume()
            val divisor = parseFactor()
            if (divisor == 0.0) throw ArithmeticException("Division by zero")
            result /= divisor
          }
          '(' -> {
            // Implicit multiplication like 2(3+4) or (2)(3)
            result *= parseFactor()
          }
          else -> return result
        }
      }
    }

    private fun parseFactor(): Double {
      var result = parseUnary()
      while (peek() == '%') {
        consume()
        result /= 100.0
      }
      return result
    }

    private fun parseUnary(): Double {
      return when (peek()) {
        '+' -> {
          consume()
          parseUnary()
        }
        '-' -> {
          consume()
          -parseUnary()
        }
        else -> parsePrimary()
      }
    }

    private fun parsePrimary(): Double {
      val ch = peek() ?: throw IllegalArgumentException("Incomplete expression")
      if (ch == '(') {
        consume()
        val value = parseExpression()
        if (peek() != ')') throw IllegalArgumentException("Missing closing parenthesis")
        consume()
        return value
      }

      if (ch.isDigit() || ch == '.') {
        val start = pos
        var dotCount = 0
        while (true) {
          val c = peek() ?: break
          if (c.isDigit()) {
            consume()
          } else if (c == '.') {
            dotCount++
            if (dotCount > 1) throw IllegalArgumentException("Invalid decimal")
            consume()
          } else {
            break
          }
        }
        val numStr = input.substring(start, pos)
        if (numStr == ".") throw IllegalArgumentException("Invalid number")
        return numStr.toDoubleOrNull() ?: throw IllegalArgumentException("Invalid number")
      }

      throw IllegalArgumentException("Unexpected symbol")
    }
  }
}
