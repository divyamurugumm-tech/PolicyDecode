package com.policydecode.android

import android.app.Application
import com.policydecode.android.data.local.PolicyRepository
import com.policydecode.android.data.remote.PolicyApiClient
import com.policydecode.android.notification.ReminderScheduler

class PolicyDecodeApp : Application() {
    lateinit var repository: PolicyRepository
        private set

    lateinit var apiClient: PolicyApiClient
        private set

    override fun onCreate() {
        super.onCreate()
        repository = PolicyRepository(this)
        apiClient = PolicyApiClient()
        ReminderScheduler.ensureChannel(this)
    }
}
