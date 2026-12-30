package com.example.model

import kotlin.math.abs
import kotlin.math.roundToLong

object IndianFormatter {
  private const val RUPEE = "₹"

  /**
   * Formats a monetary amount strictly in Indian numbering style (e.g. ₹12,34,567).
   * Rounded to nearest whole rupee for clean valuation display.
   */
  fun formatRupees(amount: Double): String {
    val safe = if (amount.isNaN() || amount.isInfinite()) 0.0 else amount
    val rounded = safe.roundToLong()
    val sign = if (rounded < 0) "-" else ""
    return "$sign$RUPEE${groupIndian(abs(rounded))}"
  }

  /**
   * Formats a rate or formula amount in Indian style keeping 2 decimals if fractional
   * (e.g. ₹1,543.39 or ₹12,000).
   */
  fun formatRupeesExact(amount: Double): String {
    val safe = if (amount.isNaN() || amount.isInfinite()) 0.0 else amount
    val sign = if (safe < 0) "-" else ""
    val absVal = abs(safe)
    val scaled = (absVal * 100.0).roundToLong()
    val whole = scaled / 100L
    val frac = scaled % 100L
    return if (frac == 0L) {
      "$sign$RUPEE${groupIndian(whole)}"
    } else {
      val fracStr = frac.toString().padStart(2, '0')
      "$sign$RUPEE${groupIndian(whole)}.$fracStr"
    }
  }

  /**
   * Formats a plain number in Indian grouping with optional trimmed decimals.
   */
  fun formatNumber(value: Double, maxDecimals: Int = 2): String {
    val safe = if (value.isNaN() || value.isInfinite()) 0.0 else value
    val sign = if (safe < 0) "-" else ""
    val absVal = abs(safe)
    var factor = 1L
    repeat(maxDecimals.coerceIn(0, 6)) { factor *= 10L }
    val scaled = (absVal * factor).roundToLong()
    val whole = scaled / factor
    val frac = scaled % factor
    val wholeFormatted = groupIndian(whole)
    if (maxDecimals <= 0 || frac == 0L) return "$sign$wholeFormatted"
    val fracStr = frac.toString().padStart(maxDecimals, '0').trimEnd('0')
    return if (fracStr.isEmpty()) "$sign$wholeFormatted" else "$sign$wholeFormatted.$fracStr"
  }

  fun formatAreaUnitValue(value: Double, maxDecimals: Int = 4): String =
    formatNumber(value, maxDecimals = maxDecimals)

  /**
   * Formats a Double for pre-filling an editable TextField without scientific notation.
   */
  fun formatEditable(value: Double): String {
    val safe = if (value.isNaN() || value.isInfinite()) 0.0 else value
    val scaled = (safe * 100.0).roundToLong()
    val whole = scaled / 100L
    val frac = scaled % 100L
    return if (frac == 0L) {
      whole.toString()
    } else {
      "$whole.${frac.toString().padStart(2, '0').trimEnd('0')}"
    }
  }

  /**
   * Safely parses user-entered numeric text (tolerating commas, spaces, empty string, ".").
   * Returns null if non-empty and invalid.
   */
  fun parseNonNegativeOrNull(text: String): Double? {
    val cleaned = text.replace(",", "").trim()
    if (cleaned.isEmpty()) return 0.0
    val parsed = cleaned.toDoubleOrNull() ?: return null
    if (parsed.isNaN() || parsed.isInfinite() || parsed < 0.0) return null
    return parsed
  }

  /**
   * Filters text field input to digits and at most one decimal point.
   */
  fun sanitizeDecimalInput(input: String): String {
    val sb = StringBuilder()
    var hasDot = false
    for (ch in input) {
      when {
        ch.isDigit() -> sb.append(ch)
        ch == '.' && !hasDot -> {
          sb.append('.')
          hasDot = true
        }
      }
    }
    return sb.toString()
  }

  private fun groupIndian(value: Long): String {
    val digits = value.toString()
    if (digits.length <= 3) return digits
    val lastThree = digits.takeLast(3)
    var remaining = digits.dropLast(3)
    val parts = mutableListOf<String>()
    while (remaining.length > 2) {
      parts.add(0, remaining.takeLast(2))
      remaining = remaining.dropLast(2)
    }
    if (remaining.isNotEmpty()) {
      parts.add(0, remaining)
    }
    parts.add(lastThree)
    return parts.joinToString(",")
  }
}
