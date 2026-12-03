package com.policydecode.android.service

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PolicyTextExtractorTest {

    @Test
    fun `rejects short text under 200 characters`() {
        val shortText = "Pay Rs 1 trial and auto-renew at Rs 299 per month."
        assertFalse(PolicyTextExtractor.isRelevantCheckoutOrPolicyScreen(shortText))
    }

    @Test
    fun `detects checkout and subscription policy screen`() {
        val checkoutText = """
            Jio Hotstar Super Plan Trial. Pay Rs 1 today for 30-day introductory access.
            Following the 30-day Rs 1 trial, your plan automatically renews at Rs 299 per month
            via UPI Autopay unless cancelled at least 24 hours prior to renewal.
            All subscription charges are final and non-refundable under our Terms of Use.
        """.trimIndent()
        assertTrue(PolicyTextExtractor.isRelevantCheckoutOrPolicyScreen(checkoutText))
    }

    @Test
    fun `ignores non-policy general feed text`() {
        val feedText = """
            Good morning! Here are today's top cricket match highlights and behind-the-scenes
            interviews from Mumbai. Watch live commentary, player profiles, and match schedules
            throughout the weekend with friends and family across every stadium.
        """.trimIndent()
        assertFalse(PolicyTextExtractor.isRelevantCheckoutOrPolicyScreen(feedText))
    }

    @Test
    fun `extracts Indian rupee amounts cleanly`() {
        assertEquals("Rs 1", PolicyTextExtractor.extractCheckoutAmount("Pay ₹1 now"))
        assertEquals("Rs 299", PolicyTextExtractor.extractCheckoutAmount("Renews at Rs.299/month"))
        assertEquals("Rs 119", PolicyTextExtractor.extractCheckoutAmount("Plan price INR 119"))
        assertEquals("this plan", PolicyTextExtractor.extractCheckoutAmount("No price listed"))
    }

    @Test
    fun `hashContent is deterministic`() {
        val a = PolicyTextExtractor.hashContent("  Sample policy text  ")
        val b = PolicyTextExtractor.hashContent("Sample policy text")
        val c = PolicyTextExtractor.hashContent("Different text")
        assertEquals(a, b)
        assertNotEquals(a, c)
    }
}
