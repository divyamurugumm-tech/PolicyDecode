package com.policydecode.android.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.policydecode.android.PolicyDecodeApp
import com.policydecode.android.data.model.PermissionStatus
import com.policydecode.android.data.model.PolicyAnalysisAlert
import com.policydecode.android.data.model.PolicyPersistedState
import com.policydecode.android.data.model.RecentCheck
import com.policydecode.android.data.model.SampleData
import com.policydecode.android.data.model.UpcomingReminder
import com.policydecode.android.notification.ReminderScheduler
import com.policydecode.android.service.PolicyTextExtractor
import com.policydecode.android.util.PermissionChecker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as PolicyDecodeApp
    private val repository = app.repository
    private val apiClient = app.apiClient

    val persistedState: StateFlow<PolicyPersistedState> = repository.state
    val activeAlert: StateFlow<PolicyAnalysisAlert?> = repository.activeAlert

    private val _permissions = MutableStateFlow(PermissionChecker.getStatus(application))
    val permissions: StateFlow<PermissionStatus> = _permissions.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _analyzeError = MutableStateFlow<String?>(null)
    val analyzeError: StateFlow<String?> = _analyzeError.asStateFlow()

    fun refreshPermissions() {
        _permissions.value = PermissionChecker.getStatus(app)
    }

    fun completeOnboarding() {
        repository.completeOnboarding()
    }

    fun setProtectionEnabled(enabled: Boolean) {
        repository.setProtectionEnabled(enabled)
    }

    fun openHeroSampleAlert() {
        repository.openAlert(SampleData.jioHotstarAlert)
    }

    fun openRecentCheck(check: RecentCheck) {
        repository.openAlert(check.alert)
    }

    fun dismissActiveAlert() {
        repository.dismissActiveAlert()
    }

    fun setReminderFromAlert(
        alert: PolicyAnalysisAlert,
        trialGuardEnabled: Boolean,
        reminderDays: Int
    ) {
        if (trialGuardEnabled) {
            val reminder = repository.scheduleTrialGuardReminder(alert, reminderDays)
            ReminderScheduler.schedule(app, reminder)
        }
        repository.dismissActiveAlert()
    }

    fun cancelReminder(reminder: UpcomingReminder) {
        PermissionChecker.openSubscriptionCancelDestination(app, reminder.packageName)
        repository.markReminderCancelled(reminder.id)
    }

    fun triggerLiveNotificationPreview() {
        ReminderScheduler.showTrialNotification(
            context = app,
            reminderId = "preview-jio-hotstar",
            appName = "Jio Hotstar",
            amountLabel = "Rs 299",
            packageName = "in.startv.hotstar"
        )
    }

    fun snoozePreviewReminder() {
        ReminderScheduler.scheduleSnooze(
            context = app,
            reminderId = "preview-jio-hotstar",
            appName = "Jio Hotstar",
            amountLabel = "Rs 299",
            packageName = "in.startv.hotstar"
        )
    }

    fun analyzePolicyInput(appName: String, rawInput: String) {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return

        viewModelScope.launch {
            _isAnalyzing.value = true
            _analyzeError.value = null

            val isUrl = trimmed.startsWith("http://") || trimmed.startsWith("https://")
            val resolvedApp = appName.ifBlank { if (isUrl) "Policy URL" else "Custom App" }

            val result = if (isUrl) {
                apiClient.analyzeUrl(trimmed)
            } else {
                apiClient.analyzeText(trimmed, resolvedApp)
            }

            result.onSuccess { response ->
                val amountLabel = if (isUrl) "this plan" else PolicyTextExtractor.extractCheckoutAmount(trimmed)
                val alert = apiClient.toAlert(
                    response = response,
                    appName = resolvedApp,
                    checkoutAmountLabel = amountLabel
                )
                repository.recordAnalysis(alert)
                repository.openAlert(alert)
            }.onFailure { err ->
                _analyzeError.value = err.message ?: "Unable to analyze terms right now."
            }

            _isAnalyzing.value = false
        }
    }
}
