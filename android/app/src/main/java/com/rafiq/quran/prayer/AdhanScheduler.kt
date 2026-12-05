package com.rafiq.quran.prayer

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.rafiq.quran.MainActivity
import com.rafiq.quran.data.model.PrayerCatalog
import com.rafiq.quran.data.model.PrayerSettings
import com.rafiq.quran.domain.prayer.PrayerTimeCalculator
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdhanScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val alarmManager: AlarmManager? =
        context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    fun scheduleNextPrayer(settings: PrayerSettings) {
        if (alarmManager == null) return
        if (settings.enabledPrayers.none { it.isAdhanEligible }) {
            cancelScheduledAdhan()
            return
        }
        val nextPrayer = PrayerTimeCalculator.findNextPrayer(
            latitude = settings.latitude,
            longitude = settings.longitude,
            method = settings.calculationMethod,
            offsetsMinutes = settings.manualOffsetsMinutes,
            enabledPrayers = settings.enabledPrayers
        )

        if (!nextPrayer.type.isAdhanEligible || !settings.enabledPrayers.contains(nextPrayer.type)) {
            cancelScheduledAdhan()
            return
        }

        val muezzinId = if (settings.shortTwoTakbirsOnly) {
            "two_takbirs_short"
        } else {
            settings.prayerMuezzinIds[nextPrayer.type] ?: "alafasy_adhan"
        }
        val muezzin = PrayerCatalog.muezzinVoices.firstOrNull { it.id == muezzinId }
            ?: PrayerCatalog.muezzinVoices.first()

        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = PrayerAlarmReceiver.ACTION_PRAYER_ALARM
            putExtra(EXTRA_PRAYER_NAME, nextPrayer.type.titleAr)
            putExtra(EXTRA_PRAYER_TIME_TEXT, "%02d:%02d".format(nextPrayer.dateTime.hour, nextPrayer.dateTime.minute))
            putExtra(EXTRA_MUEZZIN_NAME, muezzin.nameAr)
            putExtra(EXTRA_AUDIO_URL, muezzin.audioUrl)
            putExtra(EXTRA_SHORT_TAKBIRS, muezzin.isShortTakbirOnly)
            putExtra(EXTRA_FLIP_TO_SILENCE, settings.flipToSilenceEnabled)
            putExtra(EXTRA_FLASH_WITH_ADHAN, settings.flashWithAdhanEnabled)
            putExtra(EXTRA_VIBRATE_WITH_ADHAN, settings.vibrateWithAdhanEnabled)
            putExtra(EXTRA_IS_TEST_ALARM, false)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ADHAN_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerMillis = nextPrayer.dateTime
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        scheduleAlarmCompat(triggerMillis, pendingIntent)
    }

    /**
     * جدولة منبه تجريبي عبر AlarmManager لإطلاق إشعار Heads-up بعد بضع ثوانٍ.
     */
    fun scheduleTestPrayerAlarm(
        delaySeconds: Long = 3L,
        prayerName: String,
        prayerTimeText: String,
        muezzinName: String,
        audioUrl: String,
        shortTakbirs: Boolean,
        flipToSilence: Boolean,
        flashWithAdhan: Boolean = true,
        vibrateWithAdhan: Boolean = true
    ) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = PrayerAlarmReceiver.ACTION_PRAYER_ALARM
            putExtra(EXTRA_PRAYER_NAME, prayerName)
            putExtra(EXTRA_PRAYER_TIME_TEXT, prayerTimeText)
            putExtra(EXTRA_MUEZZIN_NAME, muezzinName)
            putExtra(EXTRA_AUDIO_URL, audioUrl)
            putExtra(EXTRA_SHORT_TAKBIRS, shortTakbirs)
            putExtra(EXTRA_FLIP_TO_SILENCE, flipToSilence)
            putExtra(EXTRA_FLASH_WITH_ADHAN, flashWithAdhan)
            putExtra(EXTRA_VIBRATE_WITH_ADHAN, vibrateWithAdhan)
            putExtra(EXTRA_IS_TEST_ALARM, true)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ADHAN_TEST_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerMillis = System.currentTimeMillis() + (delaySeconds * 1_000L)
        scheduleAlarmCompat(triggerMillis, pendingIntent)
    }

    private fun scheduleAlarmCompat(triggerMillis: Long, pendingIntent: PendingIntent) {
        val manager = alarmManager ?: return
        val showAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val showPendingIntent = PendingIntent.getActivity(
            context,
            ADHAN_SHOW_REQUEST_CODE,
            showAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        var scheduled = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (manager.canScheduleExactAlarms()) {
                runCatching {
                    val clockInfo = AlarmManager.AlarmClockInfo(triggerMillis, showPendingIntent)
                    manager.setAlarmClock(clockInfo, pendingIntent)
                    scheduled = true
                }
            }
        } else {
            runCatching {
                val clockInfo = AlarmManager.AlarmClockInfo(triggerMillis, showPendingIntent)
                manager.setAlarmClock(clockInfo, pendingIntent)
                scheduled = true
            }
        }

        if (!scheduled) {
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
                } else {
                    manager.setExact(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
                }
                scheduled = true
            }
        }

        if (!scheduled) {
            runCatching {
                manager.set(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
            }
        }
    }

    fun cancelScheduledAdhan() {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = PrayerAlarmReceiver.ACTION_PRAYER_ALARM
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ADHAN_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        pendingIntent?.let { alarmManager?.cancel(it) }
    }

    companion object {
        const val ADHAN_REQUEST_CODE = 3001
        const val ADHAN_TEST_REQUEST_CODE = 3002
        const val ADHAN_SHOW_REQUEST_CODE = 3003
        const val EXTRA_PRAYER_NAME = "extra_prayer_name"
        const val EXTRA_PRAYER_TIME_TEXT = "extra_prayer_time_text"
        const val EXTRA_MUEZZIN_NAME = "extra_muezzin_name"
        const val EXTRA_AUDIO_URL = "extra_audio_url"
        const val EXTRA_SHORT_TAKBIRS = "extra_short_takbirs"
        const val EXTRA_FLIP_TO_SILENCE = "extra_flip_to_silence"
        const val EXTRA_FLASH_WITH_ADHAN = "extra_flash_with_adhan"
        const val EXTRA_VIBRATE_WITH_ADHAN = "extra_vibrate_with_adhan"
        const val EXTRA_IS_TEST_ALARM = "extra_is_test_alarm"
    }
}
