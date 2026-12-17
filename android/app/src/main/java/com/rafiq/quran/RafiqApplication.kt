package com.rafiq.quran

import android.app.Activity
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.os.Bundle
import com.rafiq.quran.adhkar.AdhkarReminderReceiver
import com.rafiq.quran.khatmah.KhatmahReminderReceiver
import com.rafiq.quran.prayer.AdhanScheduler
import com.rafiq.quran.prayer.NextPrayerNotificationService
import com.rafiq.quran.prayer.PrayerAlarmReceiver
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class RafiqApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        runCatching { createAudioNotificationChannel() }
        runCatching { NextPrayerNotificationService.ensureChannel(this) }
        runCatching { PrayerAlarmReceiver.ensureHeadsUpChannel(this) }
        runCatching { KhatmahReminderReceiver.ensureChannel(this) }
        runCatching { AdhkarReminderReceiver.ensureChannel(this) }
        runCatching { AdhanScheduler.enqueuePeriodicRescheduleWorker(this) }

        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityStarted(activity: Activity) {}
            override fun onActivityResumed(activity: Activity) {
                if (activity is MainActivity) {
                    isMainActivityResumed = true
                }
            }
            override fun onActivityPaused(activity: Activity) {
                if (activity is MainActivity) {
                    isMainActivityResumed = false
                }
            }
            override fun onActivityStopped(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {
                if (activity is MainActivity) {
                    isMainActivityResumed = false
                }
            }
        })
    }

    private fun createAudioNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                AUDIO_CHANNEL_ID,
                getString(R.string.audio_notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.audio_notification_channel_desc)
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java) ?: return
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val AUDIO_CHANNEL_ID = "rafiq_quran_audio_channel"

        @Volatile
        var isMainActivityResumed: Boolean = false
            private set
    }
}
