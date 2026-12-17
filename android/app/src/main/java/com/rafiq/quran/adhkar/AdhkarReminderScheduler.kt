package com.rafiq.quran.adhkar

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.rafiq.quran.data.model.AdhkarReminderConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdhkarReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val alarmManager: AlarmManager? =
        context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    fun syncSchedules(config: AdhkarReminderConfig) {
        if (config.morningEnabled) {
            scheduleMorningReminder(config.morningHour, config.morningMinute)
        } else {
            cancelMorningReminder()
        }
        if (config.eveningEnabled) {
            scheduleEveningReminder(config.eveningHour, config.eveningMinute)
        } else {
            cancelEveningReminder()
        }
    }

    fun scheduleMorningReminder(hour: Int, minute: Int) {
        scheduleReminderInternal(
            action = AdhkarReminderReceiver.ACTION_MORNING_ADHKAR_REMINDER,
            requestCode = MORNING_ALARM_REQUEST_CODE,
            hour = hour,
            minute = minute
        )
    }

    fun scheduleEveningReminder(hour: Int, minute: Int) {
        scheduleReminderInternal(
            action = AdhkarReminderReceiver.ACTION_EVENING_ADHKAR_REMINDER,
            requestCode = EVENING_ALARM_REQUEST_CODE,
            hour = hour,
            minute = minute
        )
    }

    fun cancelMorningReminder() {
        cancelReminderInternal(
            action = AdhkarReminderReceiver.ACTION_MORNING_ADHKAR_REMINDER,
            requestCode = MORNING_ALARM_REQUEST_CODE
        )
    }

    fun cancelEveningReminder() {
        cancelReminderInternal(
            action = AdhkarReminderReceiver.ACTION_EVENING_ADHKAR_REMINDER,
            requestCode = EVENING_ALARM_REQUEST_CODE
        )
    }

    fun triggerImmediateTestNotification(isMorning: Boolean) {
        AdhkarReminderReceiver.postAdhkarNotification(
            context = context,
            isMorning = isMorning
        )
    }

    private fun scheduleReminderInternal(
        action: String,
        requestCode: Int,
        hour: Int,
        minute: Int
    ) {
        val manager = alarmManager ?: return
        val now = LocalDateTime.now()
        var candidate = LocalDateTime.of(
            now.toLocalDate(),
            LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
        )
        if (!candidate.isAfter(now)) {
            candidate = candidate.plusDays(1L)
        }

        val triggerMillis = candidate
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val intent = Intent(context, AdhkarReminderReceiver::class.java).apply {
            this.action = action
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val scheduledExact = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !manager.canScheduleExactAlarms()) {
                false
            } else {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
                true
            }
        }.getOrDefault(false)

        if (!scheduledExact) {
            runCatching {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
            }
        }
    }

    private fun cancelReminderInternal(action: String, requestCode: Int) {
        val intent = Intent(context, AdhkarReminderReceiver::class.java).apply {
            this.action = action
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        pendingIntent?.let { alarmManager?.cancel(it) }
    }

    companion object {
        const val MORNING_ALARM_REQUEST_CODE = 4301
        const val EVENING_ALARM_REQUEST_CODE = 4302
    }
}
