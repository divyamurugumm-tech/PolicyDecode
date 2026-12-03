package com.policydecode.android.data.local

import android.content.Context
import android.content.SharedPreferences
import com.policydecode.android.data.model.PolicyAnalysisAlert
import com.policydecode.android.data.model.PolicyPersistedState
import com.policydecode.android.data.model.RecentCheck
import com.policydecode.android.data.model.RiskLevel
import com.policydecode.android.data.model.UpcomingReminder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

class PolicyRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val _state = MutableStateFlow(loadState())
    val state: StateFlow<PolicyPersistedState> = _state.asStateFlow()

    private val _activeAlert = MutableStateFlow<PolicyAnalysisAlert?>(null)
    val activeAlert: StateFlow<PolicyAnalysisAlert?> = _activeAlert.asStateFlow()

    private fun loadState(): PolicyPersistedState {
        val raw = prefs.getString(KEY_STATE, null) ?: return PolicyPersistedState()
        return try {
            json.decodeFromString(PolicyPersistedState.serializer(), raw)
        } catch (_: Exception) {
            PolicyPersistedState()
        }
    }

    private fun persist(newState: PolicyPersistedState) {
        prefs.edit()
            .putString(KEY_STATE, json.encodeToString(PolicyPersistedState.serializer(), newState))
            .apply()
    }

    private fun updateAndPersist(transform: (PolicyPersistedState) -> PolicyPersistedState) {
        _state.update { current ->
            val updated = transform(current)
            persist(updated)
            updated
        }
    }

    fun completeOnboarding() {
        updateAndPersist { it.copy(onboardingCompleted = true, protectionEnabled = true) }
    }

    fun setProtectionEnabled(enabled: Boolean) {
        updateAndPersist { it.copy(protectionEnabled = enabled) }
    }

    fun setDefaultRemindDaysBefore(days: Int) {
        val clamped = days.coerceIn(1, 7)
        updateAndPersist { it.copy(defaultRemindDaysBefore = clamped) }
    }

    fun openAlert(alert: PolicyAnalysisAlert) {
        _activeAlert.value = alert
    }

    fun dismissActiveAlert() {
        _activeAlert.value = null
    }

    fun recordAnalysis(alert: PolicyAnalysisAlert) {
        val summary = alert.flags.firstOrNull()?.let { first ->
            if (first.explanation.isNotBlank()) "${first.title}, ${first.explanation}" else first.title
        } ?: "Reviewed terms and billing clauses"

        val newCheck = RecentCheck(
            id = "chk-${UUID.randomUUID()}",
            appName = alert.appName,
            summary = summary,
            riskLevel = alert.riskLevel,
            timestampMillis = alert.timestampMillis,
            alert = alert
        )

        val addedRisks = if (alert.riskLevel != RiskLevel.GREEN) {
            alert.flags.size.coerceAtLeast(1)
        } else {
            0
        }

        updateAndPersist { current ->
            current.copy(
                termsCheckedCount = current.termsCheckedCount + 1,
                risksCaughtCount = current.risksCaughtCount + addedRisks,
                recentChecks = (listOf(newCheck) + current.recentChecks).take(25)
            )
        }
    }

    fun scheduleTrialGuardReminder(
        alert: PolicyAnalysisAlert,
        reminderDaysFromNow: Int
    ): UpcomingReminder {
        val days = reminderDaysFromNow.coerceIn(1, 90)
        val calendar = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, days)
        }
        val dateLabel = SimpleDateFormat("dd MMM", Locale.ENGLISH).format(calendar.time)
        val reminder = UpcomingReminder(
            id = "rem-${UUID.randomUUID()}",
            appName = alert.appName,
            packageName = alert.packageName,
            amountLabel = alert.renewalAmountLabel.substringBefore(" per").substringBefore(" /"),
            renewalDateLabel = dateLabel,
            daysUntilRenewal = days,
            remindAtMillis = calendar.timeInMillis,
            cancelled = false
        )

        updateAndPersist { current ->
            val filtered = current.upcomingReminders.filterNot {
                it.appName.equals(alert.appName, ignoreCase = true) && !it.cancelled
            }
            current.copy(upcomingReminders = listOf(reminder) + filtered)
        }
        return reminder
    }

    fun markReminderCancelled(reminderId: String) {
        updateAndPersist { current ->
            current.copy(
                upcomingReminders = current.upcomingReminders.filterNot { it.id == reminderId }
            )
        }
    }

    fun getReminderById(reminderId: String): UpcomingReminder? =
        _state.value.upcomingReminders.firstOrNull { it.id == reminderId }

    companion object {
        private const val PREFS_NAME = "policy_decode_prefs"
        private const val KEY_STATE = "persisted_state_v1"
    }
}
