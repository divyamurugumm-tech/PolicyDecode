package com.policydecode.android.service

import java.security.MessageDigest

object PolicyTextExtractor {
    private const val MIN_RELEVANT_LENGTH = 200

    private val checkoutAndPolicyKeywords = listOf(
        "subscribe",
        "subscription",
        "auto-renew",
        "auto renew",
        "autopay",
        "upi autopay",
        "trial",
        "terms and conditions",
        "terms of use",
        "terms of service",
        "privacy policy",
        "non-refundable",
        "no refund",
        "cancel anytime",
        "cancel before",
        "billing cycle",
        "per month",
        "/month",
        "recurring"
    )

    private val amountRegex = Regex("""(?:Rs\.?|₹|INR)\s*\d+(?:,\d+)*(?:\.\d{1,2})?""", RegexOption.IGNORE_CASE)

    fun isRelevantCheckoutOrPolicyScreen(text: String): Boolean {
        val normalized = text.trim()
        if (normalized.length < MIN_RELEVANT_LENGTH) return false
        val lower = normalized.lowercase()
        val matches = checkoutAndPolicyKeywords.count { keyword -> lower.contains(keyword) }
        return matches >= 2
    }

    fun extractCheckoutAmount(text: String): String {
        val match = amountRegex.find(text)?.value ?: return "this plan"
        return match.replace("₹", "Rs ")
            .replace("INR", "Rs", ignoreCase = true)
            .replace(Regex("""Rs\.?\s*""", RegexOption.IGNORE_CASE), "Rs ")
            .trim()
    }

    fun hashContent(text: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(text.trim().toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
