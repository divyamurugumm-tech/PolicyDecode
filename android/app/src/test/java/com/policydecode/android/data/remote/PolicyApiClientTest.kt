package com.policydecode.android.data.remote

import com.policydecode.android.data.model.FlagSeverity
import com.policydecode.android.data.model.RiskLevel
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class PolicyApiClientTest {

    private lateinit var server: MockWebServer
    private lateinit var apiClient: PolicyApiClient

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        apiClient = PolicyApiClient(baseUrl = server.url("/").toString())
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `analyzeText posts to analyze endpoint and maps alert`() = runTest {
        val jsonBody = """
            {
              "risk": "red",
              "flags": [
                {
                  "category": "auto_renewal",
                  "severity": "medium",
                  "title": "Auto-renews after 30 days",
                  "explanation": "Rs 299 per month",
                  "quote": "Automatically renews at Rs 299/month via UPI Autopay.",
                  "verified": true,
                  "trial_days": 30
                },
                {
                  "category": "refunds",
                  "severity": "high",
                  "title": "No refund",
                  "explanation": "Unused time is not returned",
                  "quote": "All subscription charges are final and non-refundable.",
                  "verified": true,
                  "trial_days": null
                }
              ]
            }
        """.trimIndent()

        server.enqueue(MockResponse().setResponseCode(200).setBody(jsonBody))

        val longPolicy = "A".repeat(220)
        val result = apiClient.analyzeText(longPolicy, "Jio Hotstar")

        assertTrue(result.isSuccess)
        val recorded = server.takeRequest()
        assertEquals("/analyze", recorded.path)
        assertEquals("POST", recorded.method)

        val response = result.getOrThrow()
        val alert = apiClient.toAlert(
            response = response,
            appName = "Jio Hotstar",
            checkoutAmountLabel = "Rs 1"
        )
        assertEquals(RiskLevel.RED, alert.riskLevel)
        assertEquals("Before you pay Rs 1", alert.headlineTitle)
        assertEquals(30, alert.trialDays)
        assertEquals(2, alert.flags.size)
        assertEquals(FlagSeverity.HIGH, alert.flags[1].severity)
    }

    @Test
    fun `analyzeText rejects text shorter than 200 characters without calling network`() = runTest {
        val result = apiClient.analyzeText("Too short", "TestApp")
        assertTrue(result.isFailure)
        assertEquals(0, server.requestCount)
    }
}
