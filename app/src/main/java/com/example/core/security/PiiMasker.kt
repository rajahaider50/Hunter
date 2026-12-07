package com.example.core.security

/**
 * Enforces Blueprint v5.0 PII/PHI minimisation, Pakistani phone/CNIC validation,
 * and safe logging without exposing patient identifiers or diagnoses.
 */
object PiiMasker {
    private val pakistaniMobileRegex = Regex("^(\\+92|0)?3[0-9]{9}$")
    private val cnicDigitsRegex = Regex("^[0-9]{13}$")

    fun isValidPakistaniMobile(input: String): Boolean {
        val cleaned = input.replace(Regex("[\\s-]"), "")
        return pakistaniMobileRegex.matches(cleaned)
    }

    fun normalizePakistaniMobileE164(input: String): String? {
        val cleaned = input.replace(Regex("[\\s-]"), "")
        if (!pakistaniMobileRegex.matches(cleaned)) return null
        return when {
            cleaned.startsWith("+92") -> cleaned
            cleaned.startsWith("03") -> "+92${cleaned.drop(1)}"
            cleaned.startsWith("3") -> "+92$cleaned"
            else -> null
        }
    }

    fun isValidCnic(input: String): Boolean {
        val digits = input.replace("-", "").trim()
        return cnicDigitsRegex.matches(digits)
    }

    fun maskCnic(rawCnic: String): String {
        val digits = rawCnic.replace("-", "").trim()
        if (digits.length != 13) return "*****-*******-*"
        val lastFour = digits.takeLast(4)
        return "*****-****${lastFour.take(3)}-${lastFour.last()}"
    }

    fun maskPhone(phone: String): String {
        val trimmed = phone.trim()
        if (trimmed.length < 6) return "***"
        return "${trimmed.take(4)}****${trimmed.takeLast(3)}"
    }

    fun redactForLog(rawText: String): String {
        return rawText
            .replace(Regex("[0-9]{5}-?[0-9]{7}-?[0-9]"), "[CNIC_REDACTED]")
            .replace(Regex("(\\+92|0)3[0-9]{9}"), "[PHONE_REDACTED]")
    }
}
