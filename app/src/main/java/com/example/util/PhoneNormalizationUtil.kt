package com.example.util

/**
 * Universal canonical phone normalization utility for OLIVE.
 * Ensures that "+92 300 1234567" and "03001234567" are normalized consistently
 * and matched reliably between registration, storage, and login.
 */
object PhoneNormalizationUtil {

  /**
   * Normalizes a raw phone number input into a consistent E.164 format.
   * Handles:
   *  "+92 300 1234567" -> "+923001234567"
   *  "03001234567" with dialCode "+92" -> "+923001234567"
   *  "0300 1234567" -> "+923001234567"
   *  "+92923001234567" (duplicate prefix recovery) -> "+923001234567"
   *  "3001234567" with dialCode "+92" -> "+923001234567"
   *  "00923001234567" -> "+923001234567"
   */
  fun normalize(rawInput: String, defaultDialCode: String = "+92"): String {
    val trimmed = rawInput.trim()
    if (trimmed.isEmpty()) return ""

    val cleanDial = defaultDialCode.replace(Regex("[^0-9+]"), "").let { if (!it.startsWith("+")) "+$it" else it }
    val dialDigits = cleanDial.filter { it.isDigit() } // e.g. "92"

    // If starts with '+'
    if (trimmed.startsWith("+")) {
      val digits = trimmed.drop(1).filter { it.isDigit() }
      // Check for duplicate dialCode e.g. "92923001234567"
      if (dialDigits.isNotEmpty() && digits.startsWith(dialDigits + dialDigits)) {
        return "+$dialDigits" + digits.drop(dialDigits.length * 2)
      }
      return "+$digits"
    }

    // If starts with "00"
    if (trimmed.startsWith("00")) {
      val digits = trimmed.drop(2).filter { it.isDigit() }
      if (dialDigits.isNotEmpty() && digits.startsWith(dialDigits + dialDigits)) {
        return "+$dialDigits" + digits.drop(dialDigits.length * 2)
      }
      return "+$digits"
    }

    val digitsOnly = trimmed.filter { it.isDigit() }
    if (digitsOnly.isEmpty()) return ""

    // Check if duplicate dial code digits e.g. "92923001234567"
    if (dialDigits.isNotEmpty() && digitsOnly.startsWith(dialDigits + dialDigits)) {
      return "+$dialDigits" + digitsOnly.drop(dialDigits.length * 2)
    }

    // Check if already starts with dialDigits (e.g. "923001234567")
    if (dialDigits.isNotEmpty() && digitsOnly.startsWith(dialDigits) && digitsOnly.length > dialDigits.length + 5) {
      return "+$digitsOnly"
    }

    // If starts with national trunk prefix '0' (e.g. "03001234567")
    val nationalDigits = if (digitsOnly.startsWith("0")) digitsOnly.drop(1) else digitsOnly

    return "$cleanDial$nationalDigits"
  }

  /**
   * Extracts clean subscriber digits (typically last 7 to 10 digits) without trunk prefixes.
   */
  fun extractSubscriberDigits(phone: String): String {
    val digits = phone.filter { it.isDigit() }
    val withoutLeadingZero = if (digits.startsWith("0")) digits.drop(1) else digits
    return if (withoutLeadingZero.length >= 7) {
      withoutLeadingZero.takeLast(10.coerceAtMost(withoutLeadingZero.length))
    } else {
      withoutLeadingZero
    }
  }

  /**
   * Returns true if two phone number strings refer to the same user.
   */
  fun isPhoneMatch(queryPhone: String, storedPhone: String, defaultDialCode: String = "+92"): Boolean {
    if (queryPhone.isBlank() || storedPhone.isBlank()) return false

    // 1. Direct normalization match
    val normA = normalize(queryPhone, defaultDialCode)
    val normB = normalize(storedPhone, defaultDialCode)
    if (normA.isNotEmpty() && normA == normB) return true

    // 2. Exact digit match
    val digitsA = queryPhone.filter { it.isDigit() }
    val digitsB = storedPhone.filter { it.isDigit() }
    if (digitsA.isNotEmpty() && digitsA == digitsB) return true

    // 3. Subscriber core match (last 7 to 10 digits)
    val subA = extractSubscriberDigits(queryPhone)
    val subB = extractSubscriberDigits(storedPhone)
    if (subA.length >= 7 && subB.length >= 7) {
      if (subA == subB) return true
      if (subA.endsWith(subB) || subB.endsWith(subA)) return true
      if (subA.takeLast(7) == subB.takeLast(7)) return true
    }

    return false
  }
}
