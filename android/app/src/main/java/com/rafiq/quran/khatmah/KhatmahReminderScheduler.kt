package com.rafiq.quran.khatmah

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.rafiq.quran.data.model.KhatmahDailySummary
import com.rafiq.quran.data.model.KhatmahPlan
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KhatmahReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val alarmManager: AlarmManager? =
        context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    fun scheduleDailyReminder(
        hour: Int,
        minute: Int,
        allowedDays: Set<Int> = KhatmahPlan.ALL_WEEK_DAYS
    ) {
        val manager = alarmManager ?: return
        val validDays = allowedDays.filter { it in 1..7 }.toSet()
        if (validDays.isEmpty()) {
            cancelDailyReminder()
            return
        }

        val now = LocalDateTime.now()
        var candidate = LocalDateTime.of(
            now.toLocalDate(),
            LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
        )
        if (!candidate.isAfter(now)) {
            candidate = candidate.plusDays(1L)
        }

        var guard = 0
        while (!validDays.contains(candidate.dayOfWeek.value) && guard < 7) {
            candidate = candidate.plusDays(1L)
            guard++
        }

        val triggerMillis = candidate
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val intent = Intent(context, KhatmahReminderReceiver::class.java).apply {
            action = KhatmahReminderReceiver.ACTION_KHATMAH_DAILY_REMINDER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            KHATMAH_ALARM_REQUEST_CODE,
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

    fun cancelDailyReminder() {
        val intent = Intent(context, KhatmahReminderReceiver::class.java).apply {
            action = KhatmahReminderReceiver.ACTION_KHATMAH_DAILY_REMINDER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            KHATMAH_ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        pendingIntent?.let { alarmManager?.cancel(it) }
    }

    fun triggerImmediateTestReminder(plan: KhatmahPlan, currentPage: Int) {
        val summary = KhatmahDailySummary.calculate(plan, currentPage)
        KhatmahReminderReceiver.postKhatmahNotification(
            context = context,
            summary = summary,
            customMessage = plan.reminderMessage
        )
    }

    companion object {
        const val KHATMAH_ALARM_REQUEST_CODE = 4205
    }
}
