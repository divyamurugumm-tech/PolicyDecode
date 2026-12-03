package com.policydecode.android.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class RiskLevel {
    @SerialName("red")
    RED,

    @SerialName("yellow")
    YELLOW,

    @SerialName("green")
    GREEN;

    val badgeLabel: String
        get() = when (this) {
            RED -> "HIGH RISK"
            YELLOW -> "MEDIUM RISK"
            GREEN -> "LOW RISK"
        }

    companion object {
        fun fromWire(value: String?): RiskLevel = when (value?.lowercase()) {
            "red" -> RED
            "yellow" -> YELLOW
            else -> GREEN
        }
    }
}

@Serializable
enum class FlagSeverity {
    @SerialName("high")
    HIGH,

    @SerialName("medium")
    MEDIUM,

    @SerialName("low")
    LOW;

    companion object {
        fun fromWire(value: String?): FlagSeverity = when (value?.lowercase()) {
            "high" -> HIGH
            "medium" -> MEDIUM
            else -> LOW
        }
    }
}

@Serializable
data class PolicyFlag(
    val category: String = "billing",
    val severity: FlagSeverity = FlagSeverity.MEDIUM,
    val title: String,
    val explanation: String = "",
    val quote: String = "",
    val verified: Boolean = false,
    @SerialName("trial_days")
    val trialDays: Int? = null
)

@Serializable
data class AnalyzeTextRequest(
    val text: String,
    val app: String
)

@Serializable
data class AnalyzeUrlRequest(
    val url: String
)

@Serializable
data class AnalyzeResponse(
    val risk: String,
    val flags: List<PolicyFlag> = emptyList()
)

@Serializable
data class PolicyAnalysisAlert(
    val id: String,
    val appName: String,
    val packageName: String = "",
    val headlineTitle: String,
    val checkoutAmountLabel: String = "Rs 1",
    val renewalAmountLabel: String = "Rs 299/mo",
    val riskLevel: RiskLevel,
    val flags: List<PolicyFlag>,
    val trialDays: Int = 30,
    val remindDaysBefore: Int = 2,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Serializable
data class UpcomingReminder(
    val id: String,
    val appName: String,
    val packageName: String = "",
    val amountLabel: String,
    val renewalDateLabel: String,
    val daysUntilRenewal: Int,
    val remindAtMillis: Long = 0L,
    val cancelled: Boolean = false
)

@Serializable
data class RecentCheck(
    val id: String,
    val appName: String,
    val summary: String,
    val riskLevel: RiskLevel,
    val timestampMillis: Long,
    val alert: PolicyAnalysisAlert
)

data class PermissionStatus(
    val accessibilityEnabled: Boolean = false,
    val overlayEnabled: Boolean = false,
    val notificationsEnabled: Boolean = false
) {
    val allGranted: Boolean
        get() = accessibilityEnabled && overlayEnabled && notificationsEnabled
}

@Serializable
data class PolicyPersistedState(
    val onboardingCompleted: Boolean = false,
    val protectionEnabled: Boolean = true,
    val termsCheckedCount: Int = 12,
    val risksCaughtCount: Int = 5,
    val defaultRemindDaysBefore: Int = 2,
    val upcomingReminders: List<UpcomingReminder> = SampleData.defaultReminders,
    val recentChecks: List<RecentCheck> = SampleData.defaultRecentChecks
)

object SampleData {
    val jioHotstarAlert = PolicyAnalysisAlert(
        id = "alert-jio-hotstar",
        appName = "Jio Hotstar",
        packageName = "in.startv.hotstar",
        headlineTitle = "Before you pay Rs 1",
        checkoutAmountLabel = "Rs 1",
        renewalAmountLabel = "Rs 299 per month",
        riskLevel = RiskLevel.RED,
        trialDays = 30,
        remindDaysBefore = 2,
        flags = listOf(
            PolicyFlag(
                category = "auto_renewal",
                severity = FlagSeverity.MEDIUM,
                title = "Auto-renews after 30 days",
                explanation = "Rs 299 per month",
                quote = "Following the 30-day Rs 1 trial, your plan automatically renews at Rs 299/month via UPI Autopay unless cancelled.",
                verified = true,
                trialDays = 30
            ),
            PolicyFlag(
                category = "refunds",
                severity = FlagSeverity.HIGH,
                title = "No refund",
                explanation = "Unused time is not returned",
                quote = "All subscription charges are final and non-refundable; no partial credits are issued for unused billing days.",
                verified = true
            ),
            PolicyFlag(
                category = "cancellation",
                severity = FlagSeverity.MEDIUM,
                title = "Cancel before trial ends",
                explanation = "At least 24 hours before renewal",
                quote = "Cancellation must be completed at least 24 hours prior to the end of the introductory period.",
                verified = true
            )
        )
    )

    val zomatoGoldAlert = PolicyAnalysisAlert(
        id = "alert-zomato-gold",
        appName = "Zomato Gold",
        packageName = "com.application.zomato",
        headlineTitle = "Before you subscribe",
        checkoutAmountLabel = "Rs 30",
        renewalAmountLabel = "Rs 149 / 3 months",
        riskLevel = RiskLevel.YELLOW,
        trialDays = 90,
        remindDaysBefore = 2,
        flags = listOf(
            PolicyFlag(
                category = "cancellation",
                severity = FlagSeverity.MEDIUM,
                title = "Cancel 24 hours before renewal",
                explanation = "3-month plan renews automatically",
                quote = "Membership renews automatically every 3 months unless turned off at least 24 hours prior to billing.",
                verified = true,
                trialDays = 90
            ),
            PolicyFlag(
                category = "refunds",
                severity = FlagSeverity.LOW,
                title = "No partial-term refund",
                explanation = "Benefits stay active until period ends",
                quote = "Once billed, membership fees are non-refundable for the remainder of the active billing cycle.",
                verified = true
            )
        )
    )

    val googleOneAlert = PolicyAnalysisAlert(
        id = "alert-google-one",
        appName = "Google One",
        packageName = "com.google.android.apps.subscriptions.red",
        headlineTitle = "Before you confirm",
        checkoutAmountLabel = "Rs 130",
        renewalAmountLabel = "Rs 130 per month",
        riskLevel = RiskLevel.GREEN,
        trialDays = 30,
        remindDaysBefore = 2,
        flags = listOf(
            PolicyFlag(
                category = "cancellation",
                severity = FlagSeverity.LOW,
                title = "Cancel anytime in Play Store",
                explanation = "Clear monthly billing terms",
                quote = "You can cancel your Google One plan at any time through Google Play with no cancellation fee.",
                verified = true,
                trialDays = 30
            )
        )
    )

    val defaultReminders: List<UpcomingReminder> = listOf(
        UpcomingReminder(
            id = "rem-jio-hotstar",
            appName = "Jio Hotstar",
            packageName = "in.startv.hotstar",
            amountLabel = "Rs 299",
            renewalDateLabel = "15 Dec",
            daysUntilRenewal = 12
        ),
        UpcomingReminder(
            id = "rem-spotify-india",
            appName = "Spotify India",
            packageName = "com.spotify.music",
            amountLabel = "Rs 119",
            renewalDateLabel = "22 Dec",
            daysUntilRenewal = 19
        )
    )

    val defaultRecentChecks: List<RecentCheck> = listOf(
        RecentCheck(
            id = "chk-jio-hotstar",
            appName = "Jio Hotstar",
            summary = "Auto-renews at Rs 299/mo, no refund",
            riskLevel = RiskLevel.RED,
            timestampMillis = 1733200000000L,
            alert = jioHotstarAlert
        ),
        RecentCheck(
            id = "chk-zomato-gold",
            appName = "Zomato Gold",
            summary = "Cancel 24 hours before 3-month renewal",
            riskLevel = RiskLevel.YELLOW,
            timestampMillis = 1733100000000L,
            alert = zomatoGoldAlert
        ),
        RecentCheck(
            id = "chk-google-one",
            appName = "Google One",
            summary = "Clear terms, cancel anytime",
            riskLevel = RiskLevel.GREEN,
            timestampMillis = 1733000000000L,
            alert = googleOneAlert
        )
    )
}
