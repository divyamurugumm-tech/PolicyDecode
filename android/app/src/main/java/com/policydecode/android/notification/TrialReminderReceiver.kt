package com.policydecode.android.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.policydecode.android.PolicyDecodeApp
import com.policydecode.android.util.PermissionChecker

class TrialReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_TRIAL_REMINDER -> {
                val reminderId = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_ID) ?: return
                val appName = intent.getStringExtra(ReminderScheduler.EXTRA_APP_NAME) ?: "Subscription"
                val amountLabel = intent.getStringExtra(ReminderScheduler.EXTRA_AMOUNT_LABEL) ?: "Rs 299"
                val packageName = intent.getStringExtra(ReminderScheduler.EXTRA_PACKAGE_NAME).orEmpty()

                ReminderScheduler.showTrialNotification(
                    context = context,
                    reminderId = reminderId,
                    appName = appName,
                    amountLabel = amountLabel,
                    packageName = packageName
                )
            }

            ACTION_SNOOZE_REMINDER -> {
                val reminderId = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_ID) ?: return
                val appName = intent.getStringExtra(ReminderScheduler.EXTRA_APP_NAME) ?: "Subscription"
                val amountLabel = intent.getStringExtra(ReminderScheduler.EXTRA_AMOUNT_LABEL) ?: "Rs 299"
                val packageName = intent.getStringExtra(ReminderScheduler.EXTRA_PACKAGE_NAME).orEmpty()
                val notificationId = intent.getIntExtra(ReminderScheduler.EXTRA_NOTIFICATION_ID, reminderId.hashCode())

                NotificationManagerCompat.from(context).cancel(notificationId)
                ReminderScheduler.scheduleSnooze(
                    context = context,
                    reminderId = reminderId,
                    appName = appName,
                    amountLabel = amountLabel,
                    packageName = packageName
                )
            }

            ACTION_CANCEL_SUBSCRIPTION -> {
                val notificationId = intent.getIntExtra(ReminderScheduler.EXTRA_NOTIFICATION_ID, 0)
                if (notificationId != 0) {
                    NotificationManagerCompat.from(context).cancel(notificationId)
                }
                val packageName = intent.getStringExtra(ReminderScheduler.EXTRA_PACKAGE_NAME).orEmpty()
                PermissionChecker.openSubscriptionCancelDestination(context, packageName)
            }

            Intent.ACTION_BOOT_COMPLETED -> {
                val app = context.applicationContext as? PolicyDecodeApp ?: return
                app.repository.state.value.upcomingReminders
                    .filter { !it.cancelled && it.remindAtMillis > System.currentTimeMillis() }
                    .forEach { ReminderScheduler.schedule(context, it) }
            }
        }
    }

    companion object {
        const val ACTION_TRIAL_REMINDER = "com.policydecode.android.ACTION_TRIAL_REMINDER"
        const val ACTION_SNOOZE_REMINDER = "com.policydecode.android.ACTION_SNOOZE_REMINDER"
        const val ACTION_CANCEL_SUBSCRIPTION = "com.policydecode.android.ACTION_CANCEL_SUBSCRIPTION"
    }
}
