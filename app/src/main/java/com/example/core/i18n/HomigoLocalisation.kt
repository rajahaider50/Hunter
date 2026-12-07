package com.example.core.i18n

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class AppLanguage(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    URDU("ur", "اردو"),
}

data class BilingualText(
    val en: String,
    val ur: String,
) {
    fun resolve(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> en
        AppLanguage.URDU -> ur
    }
}

/**
 * Formats UTC epoch timestamps into displayed local Pakistan timezone (Asia/Karachi)
 * and bilingual numerals/date formatting as mandated by Blueprint v5.0.
 */
object HomigoDateTimeFormatter {
    private val pakistanTimeZone: TimeZone = TimeZone.getTimeZone("Asia/Karachi")

    fun formatLocalDateTime(utcMillis: Long, language: AppLanguage): String {
        val locale = if (language == AppLanguage.URDU) Locale.forLanguageTag("ur-PK") else Locale.ENGLISH
        val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm a z", locale).apply {
            timeZone = pakistanTimeZone
        }
        return formatter.format(Date(utcMillis))
    }

    fun formatCurrencyPkr(amountPkr: Double, language: AppLanguage): String {
        val locale = if (language == AppLanguage.URDU) Locale.forLanguageTag("ur-PK") else Locale("en", "PK")
        val numberFormat = NumberFormat.getNumberInstance(locale).apply {
            maximumFractionDigits = 0
        }
        val formatted = numberFormat.format(amountPkr)
        return if (language == AppLanguage.URDU) "روپے $formatted" else "PKR $formatted"
    }
}

/**
 * Blueprint rule: "no medical abbreviation without expansion in patient UI."
 * Ensures patient-facing labels expand clinical shorthand automatically.
 */
object ClinicalTermExpander {
    private val expansions = mapOf(
        "IV" to BilingualText("Intravenous (IV)", "انٹراوینس (IV)"),
        "IM" to BilingualText("Intramuscular (IM)", "عضلاتی انجیکشن (IM)"),
        "SC" to BilingualText("Subcutaneous (SC)", "جلد کے نیچے انجیکشن (SC)"),
        "BP" to BilingualText("Blood Pressure (BP)", "بلڈ پریشر (BP)"),
        "HR" to BilingualText("Heart Rate (HR)", "دل کی دھڑکن (HR)"),
        "SpO2" to BilingualText("Blood Oxygen Saturation (SpO2)", "خون میں آکسیجن (SpO2)"),
        "MAR" to BilingualText("Medication Administration Record", "ادویات دینے کا ریکارڈ"),
        "CBC" to BilingualText("Complete Blood Count (CBC)", "مکمل بلڈ کاؤنٹ (CBC)"),
        "NG" to BilingualText("Nasogastric (NG) Feeding Tube", "ناک سے معدے کی نالی (NG)"),
        "HCE" to BilingualText("Licensed Healthcare Establishment", "لائسنس یافتہ طبی ادارہ"),
        "CNIC" to BilingualText("Computerised National Identity Card (CNIC)", "قومی شناختی کارڈ (CNIC)"),
    )

    fun expandForPatient(term: String, language: AppLanguage): String {
        val match = expansions[term.trim()] ?: return term
        return match.resolve(language)
    }
}
