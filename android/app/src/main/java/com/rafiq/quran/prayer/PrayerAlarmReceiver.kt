package com.rafiq.quran.prayer

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.rafiq.quran.R
import com.rafiq.quran.RafiqApplication
import com.rafiq.quran.data.preferences.PrayerPreferencesDataStore
import com.rafiq.quran.ui.prayer.AdhanAlertActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * مستقبل منبهات الصلاة عبر AlarmManager:
 * يطلق إشعاراً منبثقاً عالي الأولوية (Heads-up Notification) لا يغلق تلقائياً حتى يضغط المستخدم «إغلاق الأذان»،
 * ويشغّل خدمة الأذان بالخلفية ويعيد جدولة الصلاة التالية تلقائياً.
 */
@AndroidEntryPoint
class PrayerAlarmReceiver : BroadcastReceiver() {

    @Inject
    lateinit var prayerPreferences: PrayerPreferencesDataStore

    @Inject
    lateinit var adhanScheduler: AdhanScheduler

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_DISMISS_HEADS_UP) {
            runCatching { NotificationManagerCompat.from(context).cancel(PRAYER_HEADS_UP_NOTIFICATION_ID) }
            AdhanPlaybackService.stop(context)
            context.sendBroadcast(
                Intent(AdhanAlertActivity.ACTION_CLOSE_ADHAN_SCREEN).setPackage(context.packageName)
            )
            return
        }

        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val wakeLock = runCatching {
            @Suppress("DEPRECATION")
            powerManager?.newWakeLock(
                PowerManager.SCREEN_BRIGHT_WAKE_LOCK or
                    PowerManager.ACQUIRE_CAUSES_WAKEUP or
                    PowerManager.ON_AFTER_RELEASE or
                    PowerManager.PARTIAL_WAKE_LOCK,
                "RafiqQuran::PrayerAlarmFullWakeLock"
            )?.apply {
                setReferenceCounted(false)
                acquire(30_000L)
            }
        }.getOrNull()

        try {
            val prayerName = intent.getStringExtra(AdhanScheduler.EXTRA_PRAYER_NAME) ?: "الصلاة"
            val prayerTimeText = intent.getStringExtra(AdhanScheduler.EXTRA_PRAYER_TIME_TEXT) ?: "الآن"
            val muezzinName = intent.getStringExtra(AdhanScheduler.EXTRA_MUEZZIN_NAME) ?: "المؤذن"
            val audioUrl = intent.getStringExtra(AdhanScheduler.EXTRA_AUDIO_URL)
            val shortTakbirs = intent.getBooleanExtra(AdhanScheduler.EXTRA_SHORT_TAKBIRS, false)
            val flipToSilence = intent.getBooleanExtra(AdhanScheduler.EXTRA_FLIP_TO_SILENCE, true)
            val flashWithAdhan = intent.getBooleanExtra(AdhanScheduler.EXTRA_FLASH_WITH_ADHAN, true)
            val vibrateWithAdhan = intent.getBooleanExtra(AdhanScheduler.EXTRA_VIBRATE_WITH_ADHAN, true)
            val isTestAlarm = intent.getBooleanExtra(AdhanScheduler.EXTRA_IS_TEST_ALARM, false)

            if (!isTestAlarm) {
                val nowMs = System.currentTimeMillis()
                val key = "$prayerName|$prayerTimeText"
                if (lastTriggeredKey == key && (nowMs - lastTriggeredEpochMs) < 45_000L) {
                    return
                }
                lastTriggeredKey = key
                lastTriggeredEpochMs = nowMs
            }

            // 1) بدء خدمة الأذان بالخلفية فوراً حتى لو أُغلقت الإشعارات، لضمان صدور الصوت في الموعد
            val serviceIntent = Intent(context, AdhanPlaybackService::class.java).apply {
                action = AdhanPlaybackService.ACTION_START_ADHAN
                putExtra(AdhanScheduler.EXTRA_PRAYER_NAME, prayerName)
                putExtra(AdhanScheduler.EXTRA_PRAYER_TIME_TEXT, prayerTimeText)
                putExtra(AdhanScheduler.EXTRA_MUEZZIN_NAME, muezzinName)
                putExtra(AdhanScheduler.EXTRA_AUDIO_URL, audioUrl)
                putExtra(AdhanScheduler.EXTRA_SHORT_TAKBIRS, shortTakbirs)
                putExtra(AdhanScheduler.EXTRA_FLIP_TO_SILENCE, flipToSilence)
                putExtra(AdhanScheduler.EXTRA_FLASH_WITH_ADHAN, flashWithAdhan)
                putExtra(AdhanScheduler.EXTRA_VIBRATE_WITH_ADHAN, vibrateWithAdhan)
            }
            runCatching { ContextCompat.startForegroundService(context, serviceIntent) }

            // 2) إطلاق الإشعار المنبثق المستمر (Heads-up) الذي لا يختفي حتى الضغط على «إغلاق الأذان»
            postHeadsUpPrayerNotification(
                context = context,
                prayerName = prayerName,
                prayerTimeText = prayerTimeText,
                muezzinName = muezzinName,
                shortTakbirs = shortTakbirs,
                flipToSilence = flipToSilence,
                includeFullScreenIntent = !RafiqApplication.isMainActivityResumed
            )

            // 3) إعادة جدولة الصلوات الخمس وتجديد العامل الدوري في الخلفية إذا لم يكن تنبيهاً تجريبياً
            if (!isTestAlarm) {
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
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        } finally {
            if (wakeLock?.isHeld == true) {
                runCatching { wakeLock.release() }
            }
        }
    }

    companion object {
        const val ACTION_PRAYER_ALARM = "com.rafiq.quran.action.PRAYER_ALARM"
        const val ACTION_DISMISS_HEADS_UP = "com.rafiq.quran.action.DISMISS_PRAYER_HEADS_UP"
        const val PRAYER_HEADS_UP_CHANNEL_ID = "rafiq_prayer_adhan_heads_up_v2"
        const val PRAYER_HEADS_UP_NOTIFICATION_ID = 3099

        @Volatile
        private var lastTriggeredKey: String? = null

        @Volatile
        private var lastTriggeredEpochMs: Long = 0L

        fun ensureHeadsUpChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(NotificationManager::class.java) ?: return
                val channel = NotificationChannel(
                    PRAYER_HEADS_UP_CHANNEL_ID,
                    "إشعارات دخول وقت الصلاة (Heads-up)",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "إشعار منبثق عالي الأولوية عند دخول وقت الأذان"
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                    enableLights(true)
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0L, 450L, 250L, 450L)
                    // نترك صوت القناة صامتاً لأن خدمة AdhanPlaybackService تتولى بث صوت المؤذن الكامل بدون تداخل
                    setSound(null, null)
                    setBypassDnd(true)
                }
                manager.createNotificationChannel(channel)
            }
        }

        fun postHeadsUpPrayerNotification(
            context: Context,
            prayerName: String,
            prayerTimeText: String,
            muezzinName: String,
            shortTakbirs: Boolean,
            flipToSilence: Boolean,
            includeFullScreenIntent: Boolean = true
        ) {
            ensureHeadsUpChannel(context)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) return
            }

            val fullScreenIntent = Intent(context, AdhanAlertActivity::class.java).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                )
                putExtra(AdhanScheduler.EXTRA_PRAYER_NAME, prayerName)
                putExtra(AdhanScheduler.EXTRA_PRAYER_TIME_TEXT, prayerTimeText)
                putExtra(AdhanScheduler.EXTRA_MUEZZIN_NAME, muezzinName)
                putExtra(AdhanScheduler.EXTRA_FLIP_TO_SILENCE, flipToSilence)
            }
            val fullScreenPendingIntent = PendingIntent.getActivity(
                context,
                4001,
                fullScreenIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val dismissIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                action = ACTION_DISMISS_HEADS_UP
            }
            val dismissPendingIntent = PendingIntent.getBroadcast(
                context,
                4003,
                dismissIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val subtitle = if (shortTakbirs) {
                "التكبيرات · $prayerTimeText"
            } else {
                "$muezzinName · $prayerTimeText"
            }

            val builder = NotificationCompat.Builder(context, PRAYER_HEADS_UP_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_rafiq)
                .setContentTitle("حان الآن موعد صلاة $prayerName")
                .setContentText(subtitle)
                .setSubText("إشعار أذان منفرد · لا يُغلق إلا بالضغط على إغلاق")
                .setStyle(
                    NotificationCompat.BigTextStyle().bigText(
                        "$subtitle\nاللهم رب هذه الدعوة التامة والصلاة القائمة آت محمداً الوسيلة والفضيلة."
                    )
                )
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setOngoing(true)
                .setAutoCancel(false)
                .addAction(0, "فتح شاشة الأذان", fullScreenPendingIntent)
                .addAction(0, "إغلاق الأذان", dismissPendingIntent)

            NotificationAssets.decodeNotificationLargeIcon(context)?.let { bmp ->
                builder.setLargeIcon(bmp)
            }

            if (includeFullScreenIntent) {
                builder
                    .setContentIntent(fullScreenPendingIntent)
                    .setFullScreenIntent(fullScreenPendingIntent, true)
            }

            runCatching {
                NotificationManagerCompat.from(context).notify(
                    PRAYER_HEADS_UP_NOTIFICATION_ID,
                    builder.build()
                )
            }
        }
    }
}
