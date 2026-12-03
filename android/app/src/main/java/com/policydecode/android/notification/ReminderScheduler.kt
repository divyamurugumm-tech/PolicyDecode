package com.policydecode.android.notification

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.policydecode.android.MainActivity
import com.policydecode.android.R
import com.policydecode.android.data.model.UpcomingReminder

object ReminderScheduler {
    const val CHANNEL_ID = "trial_guard_reminders"
    const val EXTRA_REMINDER_ID = "extra_reminder_id"
    const val EXTRA_APP_NAME = "extra_app_name"
    const val EXTRA_AMOUNT_LABEL = "extra_amount_label"
    const val EXTRA_PACKAGE_NAME = "extra_package_name"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val existing = manager.getNotificationChannel(CHANNEL_ID)
        if (existing == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Trial Guard reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Quiet alerts before free trials or subscriptions renew"
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun schedule(context: Context, reminder: UpcomingReminder) {
        ensureChannel(context)
        val triggerAtMillis = reminder.remindAtMillis.takeIf { it > System.currentTimeMillis() }
            ?: (System.currentTimeMillis() + 60_000L)

        scheduleAt(
            context = context,
            triggerAtMillis = triggerAtMillis,
            reminderId = reminder.id,
            appName = reminder.appName,
            amountLabel = reminder.amountLabel,
            packageName = reminder.packageName
        )
    }

    fun scheduleSnooze(
        context: Context,
        reminderId: String,
        appName: String,
        amountLabel: String,
        packageName: String
    ) {
        val twoHoursMillis = System.currentTimeMillis() + 2 * 60 * 60 * 1000L
        scheduleAt(
            context = context,
            triggerAtMillis = twoHoursMillis,
            reminderId = reminderId,
            appName = appName,
            amountLabel = amountLabel,
            packageName = packageName
        )
    }

    private fun scheduleAt(
        context: Context,
        triggerAtMillis: Long,
        reminderId: String,
        appName: String,
        amountLabel: String,
        packageName: String
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, TrialReminderReceiver::class.java).apply {
            action = TrialReminderReceiver.ACTION_TRIAL_REMINDER
            putExtra(EXTRA_REMINDER_ID, reminderId)
            putExtra(EXTRA_APP_NAME, appName)
            putExtra(EXTRA_AMOUNT_LABEL, amountLabel)
            putExtra(EXTRA_PACKAGE_NAME, packageName)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminderId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    fun showTrialNotification(
        context: Context,
        reminderId: String,
        appName: String,
        amountLabel: String,
        packageName: String
    ) {
        ensureChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val notificationId = reminderId.hashCode()

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val cancelIntent = Intent(context, TrialReminderReceiver::class.java).apply {
            action = TrialReminderReceiver.ACTION_CANCEL_SUBSCRIPTION
            putExtra(EXTRA_REMINDER_ID, reminderId)
            putExtra(EXTRA_PACKAGE_NAME, packageName)
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
        }
        val cancelPendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId + 1,
            cancelIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, TrialReminderReceiver::class.java).apply {
            action = TrialReminderReceiver.ACTION_SNOOZE_REMINDER
            putExtra(EXTRA_REMINDER_ID, reminderId)
            putExtra(EXTRA_APP_NAME, appName)
            putExtra(EXTRA_AMOUNT_LABEL, amountLabel)
            putExtra(EXTRA_PACKAGE_NAME, packageName)
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId + 2,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_policy_shield)
            .setColor(0xFF0B5D4B.toInt())
            .setContentTitle("$appName renews tomorrow")
            .setContentText("$amountLabel will be charged. Cancel now?")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .addAction(0, "Open to cancel", cancelPendingIntent)
            .addAction(0, "Snooze", snoozePendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}
