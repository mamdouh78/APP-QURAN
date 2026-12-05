package com.rafiq.quran.prayer

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.rafiq.quran.MainActivity
import com.rafiq.quran.R
import com.rafiq.quran.RafiqApplication
import com.rafiq.quran.data.model.PrayerSettings
import com.rafiq.quran.data.preferences.PrayerPreferencesDataStore
import com.rafiq.quran.domain.prayer.PrayerTimeCalculator
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject

/**
 * خدمة إشعار شريط الحالة الدائم للصلاة القادمة مع العد التنازلي الحي (-HH:MM:SS)
 * تضمن بدء الإشعار فوراً عند onStartCommand دون أخطاء ForegroundServiceDidNotStartInTimeException
 * أو TransactionTooLargeException.
 */
@AndroidEntryPoint
class NextPrayerNotificationService : Service() {

    @Inject
    lateinit var prayerPreferences: PrayerPreferencesDataStore

    private val serviceJob = Job()
    private val scope = CoroutineScope(Dispatchers.IO + serviceJob)
    private var tickerJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            tickerJob?.cancel()
            runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
            stopSelf()
            return START_NOT_STICKY
        }

        ensureChannel(this)
        // استدعاء startForeground فوراً وبشكل متزامن لمنع ForegroundServiceDidNotStartInTimeException
        val quickNotification = buildNotification(this, cachedSettings ?: PrayerSettings())
        val started = startForegroundSafely(quickNotification)
        if (!started) {
            stopSelf()
            return START_NOT_STICKY
        }

        startNotificationLoop()
        return START_STICKY
    }

    private fun startForegroundSafely(notification: Notification): Boolean {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
            true
        }.getOrDefault(false)
    }

    private fun startNotificationLoop() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            prayerPreferences.prayerSettingsFlow.collectLatest { settings ->
                cachedSettings = settings
                if (!settings.showNextPrayerNotification) {
                    runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
                    stopSelf()
                    return@collectLatest
                }

                val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    ?: return@collectLatest

                while (isActive) {
                    val now = LocalDateTime.now()
                    runCatching {
                        val notification = buildNotification(this@NextPrayerNotificationService, settings, now)
                        notificationManager.notify(NOTIFICATION_ID, notification)
                    }
                    val msUntilNextMinute = ((60 - now.second) * 1_000L).coerceIn(5_000L, 60_000L)
                    delay(msUntilNextMinute)
                }
            }
        }
    }

    override fun onDestroy() {
        tickerJob?.cancel()
        serviceJob.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_REFRESH = "com.rafiq.quran.action.REFRESH_NEXT_PRAYER_NOTIF"
        const val ACTION_STOP = "com.rafiq.quran.action.STOP_NEXT_PRAYER_NOTIF"
        const val NEXT_PRAYER_CHANNEL_ID = "rafiq_next_prayer_ongoing_channel"
        const val NOTIFICATION_ID = 3105

        @Volatile
        var cachedSettings: PrayerSettings? = null

        fun refresh(
            context: Context,
            enabled: Boolean = true,
            settings: PrayerSettings? = null,
            fromBackground: Boolean = false
        ) {
            if (settings != null) {
                cachedSettings = settings
            }
            if (!enabled) {
                runCatching {
                    val stopIntent = Intent(context, NextPrayerNotificationService::class.java).apply {
                        action = ACTION_STOP
                    }
                    context.stopService(stopIntent)
                }
                runCatching { NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID) }
                return
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) return
            }

            val resolvedSettings = settings ?: cachedSettings ?: PrayerSettings()

            // من الخلفية (مثل BroadcastReceiver بعد الإقلاع) نحدّث الإشعار مباشرة دون تشغيل FGS محظور
            if (fromBackground || (!RafiqApplication.isMainActivityResumed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE)) {
                runCatching {
                    val notification = buildNotification(context, resolvedSettings)
                    NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
                }
                return
            }

            val intent = Intent(context, NextPrayerNotificationService::class.java).apply {
                action = ACTION_REFRESH
            }
            runCatching { ContextCompat.startForegroundService(context, intent) }
                .onFailure {
                    // بديل آمن إذا تعذر بدء Foreground Service
                    runCatching {
                        val notification = buildNotification(context, resolvedSettings)
                        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
                    }
                }
        }

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(NotificationManager::class.java) ?: return
                val channel = NotificationChannel(
                    NEXT_PRAYER_CHANNEL_ID,
                    "إشعار الصلاة القادمة المستمر",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "يعرض اسم الصلاة القادمة ووقتها والوقت المتبقي عليها في شريط الإشعارات"
                    setShowBadge(false)
                }
                manager.createNotificationChannel(channel)
            }
        }

        fun buildNotification(
            context: Context,
            settings: PrayerSettings,
            now: LocalDateTime = LocalDateTime.now()
        ): Notification {
            ensureChannel(context)
            val next = PrayerTimeCalculator.findNextPrayer(
                latitude = settings.latitude,
                longitude = settings.longitude,
                method = settings.calculationMethod,
                offsetsMinutes = settings.manualOffsetsMinutes,
                now = now
            )

            val nextEpochMillis = next.dateTime
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()

            val diff = Duration.between(now, next.dateTime).coerceAtLeast(Duration.ZERO)
            val h = diff.toHours()
            val m = (diff.toMinutes() % 60)
            val s = (diff.seconds % 60)
            val remainingText = if (h > 0) "%d س و %d د".format(h, m) else "%d د و %02d ث".format(m, s)

            val hour12 = ((next.dateTime.hour + 11) % 12) + 1
            val amPm = if (next.dateTime.hour < 12) "ص" else "م"
            val timeFormatted = "%d:%02d %s".format(hour12, next.dateTime.minute, amPm)

            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("extra_open_subtab", "prayer")
            }
            val openPendingIntent = PendingIntent.getActivity(
                context,
                3106,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val builder = NotificationCompat.Builder(context, NEXT_PRAYER_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_rafiq)
                .setContentTitle("التالي: صلاة ${next.type.titleAr} · $timeFormatted")
                .setContentText("متبقي: $remainingText · ${settings.cityNameAr}")
                .setSubText("مواقيت الصلاة")
                .setWhen(nextEpochMillis)
                .setShowWhen(true)
                .setUsesChronometer(true)
                .apply {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        setChronometerCountDown(true)
                    }
                }
                .setColor(0xFF047857.toInt())
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setSilent(true)
                .setCategory(NotificationCompat.CATEGORY_STATUS)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setContentIntent(openPendingIntent)

            NotificationAssets.decodeNotificationLargeIcon(context)?.let { bmp ->
                builder.setLargeIcon(bmp)
            }

            return builder.build()
        }
    }
}
