package com.rafiq.quran.prayer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.rafiq.quran.adhkar.AdhkarReminderScheduler
import com.rafiq.quran.data.preferences.AppPreferencesDataStore
import com.rafiq.quran.data.preferences.PrayerPreferencesDataStore
import com.rafiq.quran.khatmah.KhatmahReminderScheduler
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class AdhanBootReceiver : BroadcastReceiver() {

    @Inject
    lateinit var prayerPreferences: PrayerPreferencesDataStore

    @Inject
    lateinit var adhanScheduler: AdhanScheduler

    @Inject
    lateinit var appPreferences: AppPreferencesDataStore

    @Inject
    lateinit var khatmahScheduler: KhatmahReminderScheduler

    @Inject
    lateinit var adhkarScheduler: AdhkarReminderScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (
            action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            AdhanScheduler.enqueuePeriodicRescheduleWorker(context)
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val settings = prayerPreferences.prayerSettingsFlow.first()
                    adhanScheduler.scheduleNextPrayer(settings)
                    NextPrayerNotificationService.refresh(
                        context = context,
                        enabled = settings.showNextPrayerNotification,
                        settings = settings,
                        fromBackground = true
                    )

                    val khatmahPlan = appPreferences.khatmahPlanFlow.first()
                    if (khatmahPlan.isEnabled && khatmahPlan.dailyReminderEnabled) {
                        khatmahScheduler.scheduleDailyReminder(
                            khatmahPlan.reminderHour,
                            khatmahPlan.reminderMinute,
                            khatmahPlan.reminderDays
                        )
                    }

                    val adhkarConfig = appPreferences.adhkarReminderFlow.first()
                    adhkarScheduler.syncSchedules(adhkarConfig)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
