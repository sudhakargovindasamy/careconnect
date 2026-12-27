package com.careconnect.app.domain

/**
 * Flags messages asking for money, OTPs, bank/UPI details, or suspicious external links.
 * Protects elderly users per report §7.2.
 */
object ScamDetector {
    private val riskPatterns: List<Pair<Regex, String>> = listOf(
        Regex("""\b(otp|one[- ]time password|cvv|pin number|bank account|ifsc|upi|wire transfer|gift card|western union)\b""", RegexOption.IGNORE_CASE)
            to "Never share OTPs, PINs, bank, or UPI details.",
        Regex("""\b(send money|transfer \d+|loan me|urgent cash|need money|pay me)\b""", RegexOption.IGNORE_CASE)
            to "Possible money request detected. Report if suspicious.",
        Regex("""https?://\S+|www\.\S+|\b(whatsapp me|telegram me|text me on)\b""", RegexOption.IGNORE_CASE)
            to "External link or off-app contact request. Stay inside CareConnect for safety."
    )

    fun analyze(text: String): String? {
        if (text.isBlank()) return null
        val warnings = riskPatterns.mapNotNull { (regex, warning) ->
            if (regex.containsMatchIn(text)) warning else null
        }
        return if (warnings.isEmpty()) null else warnings.distinct().joinToString(" ")
    }
}
