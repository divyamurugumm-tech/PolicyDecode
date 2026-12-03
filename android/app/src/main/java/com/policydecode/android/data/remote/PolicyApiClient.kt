package com.policydecode.android.data.remote

import com.policydecode.android.BuildConfig
import com.policydecode.android.data.model.AnalyzeResponse
import com.policydecode.android.data.model.AnalyzeTextRequest
import com.policydecode.android.data.model.AnalyzeUrlRequest
import com.policydecode.android.data.model.PolicyAnalysisAlert
import com.policydecode.android.data.model.RiskLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.UUID
import java.util.concurrent.TimeUnit

class PolicyApiClient(
    private val baseUrl: String = BuildConfig.API_BASE_URL,
    private val client: OkHttpClient = defaultClient()
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun analyzeText(text: String, appName: String): Result<AnalyzeResponse> =
        withContext(Dispatchers.IO) {
            val cleaned = text.trim()
            if (cleaned.length < MIN_TEXT_LENGTH) {
                return@withContext Result.failure(
                    IllegalArgumentException("Policy text must be at least $MIN_TEXT_LENGTH characters.")
                )
            }
            val payload = json.encodeToString(
                AnalyzeTextRequest.serializer(),
                AnalyzeTextRequest(text = cleaned, app = appName.ifBlank { "unknown" })
            )
            executeAnalyze(payload)
        }

    suspend fun analyzeUrl(url: String): Result<AnalyzeResponse> =
        withContext(Dispatchers.IO) {
            val cleaned = url.trim()
            if (!cleaned.startsWith("http://") && !cleaned.startsWith("https://")) {
                return@withContext Result.failure(
                    IllegalArgumentException("URL must start with http:// or https://")
                )
            }
            val payload = json.encodeToString(
                AnalyzeUrlRequest.serializer(),
                AnalyzeUrlRequest(url = cleaned)
            )
            executeAnalyze(payload)
        }

    private fun executeAnalyze(jsonPayload: String): Result<AnalyzeResponse> {
        val request = Request.Builder()
            .url("${baseUrl.trimEnd('/')}/analyze")
            .post(jsonPayload.toRequestBody(JSON_MEDIA_TYPE))
            .header("Accept", "application/json")
            .build()

        return try {
            client.newCall(request).execute().use { response ->
                val body = response.body.string()
                if (!response.isSuccessful) {
                    return Result.failure(
                        IOException("Analysis request failed (${response.code}): ${body.take(180)}")
                    )
                }
                val parsed = json.decodeFromString(AnalyzeResponse.serializer(), body)
                Result.success(parsed)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun toAlert(
        response: AnalyzeResponse,
        appName: String,
        packageName: String = "",
        checkoutAmountLabel: String = "this plan"
    ): PolicyAnalysisAlert {
        val riskLevel = RiskLevel.fromWire(response.risk)
        val trialDays = response.flags.firstNotNullOfOrNull { it.trialDays } ?: 30
        val headline = if (checkoutAmountLabel.startsWith("Rs", ignoreCase = true)) {
            "Before you pay $checkoutAmountLabel"
        } else {
            "Before you agree"
        }
        return PolicyAnalysisAlert(
            id = "alert-${UUID.randomUUID()}",
            appName = appName,
            packageName = packageName,
            headlineTitle = headline,
            checkoutAmountLabel = checkoutAmountLabel,
            riskLevel = riskLevel,
            flags = response.flags.take(3),
            trialDays = trialDays,
            remindDaysBefore = 2
        )
    }

    companion object {
        const val MIN_TEXT_LENGTH = 200
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

        fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .callTimeout(28, TimeUnit.SECONDS)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(28, TimeUnit.SECONDS)
            .build()
    }
}
