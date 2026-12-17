package com.rafiq.quran.adhkar

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.rafiq.quran.MainActivity
import com.rafiq.quran.R
import com.rafiq.quran.data.preferences.AppPreferencesDataStore
import com.rafiq.quran.prayer.NotificationAssets
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * مستقبل تنبيهات أذكار الصباح والمساء اليومية:
 * يعرض الإشعار في الموعد المحدد ويعيد جدولة اليوم التالي تلقائياً.
 */
@AndroidEntryPoint
class AdhkarReminderReceiver : BroadcastReceiver() {

    @Inject
    lateinit var preferencesDataStore: AppPreferencesDataStore

    @Inject
    lateinit var adhkarScheduler: AdhkarReminderScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != ACTION_MORNING_ADHKAR_REMINDER && action != ACTION_EVENING_ADHKAR_REMINDER) {
            return
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val config = preferencesDataStore.adhkarReminderFlow.first()
                when (action) {
                    ACTION_MORNING_ADHKAR_REMINDER -> {
                        if (config.morningEnabled) {
                            postAdhkarNotification(context, isMorning = true)
                            adhkarScheduler.scheduleMorningReminder(
                                config.morningHour,
                                config.morningMinute
                            )
                        }
                    }
                    ACTION_EVENING_ADHKAR_REMINDER -> {
                        if (config.eveningEnabled) {
                            postAdhkarNotification(context, isMorning = false)
                            adhkarScheduler.scheduleEveningReminder(
                                config.eveningHour,
                                config.eveningMinute
                            )
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_MORNING_ADHKAR_REMINDER = "com.rafiq.quran.action.MORNING_ADHKAR_REMINDER"
        const val ACTION_EVENING_ADHKAR_REMINDER = "com.rafiq.quran.action.EVENING_ADHKAR_REMINDER"
        const val ADHKAR_CHANNEL_ID = "rafiq_adhkar_daily_channel"
        const val MORNING_NOTIFICATION_ID = 4301
        const val EVENING_NOTIFICATION_ID = 4302
        const val EXTRA_NAV_TARGET = "open_target"
        const val NAV_TARGET_ADHKAR = "adhkar"

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    ADHKAR_CHANNEL_ID,
                    "تنبيهات أذكار الصباح والمساء",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "تذكير يومي بمواعيد أذكار الصباح والمساء من حصن المسلم"
                    enableVibration(true)
                }
                val manager = context.getSystemService(NotificationManager::class.java)
                manager?.createNotificationChannel(channel)
            }
        }

        fun postAdhkarNotification(
            context: Context,
            isMorning: Boolean
        ) {
            ensureChannel(context)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) return
            }

            val notificationId = if (isMorning) MORNING_NOTIFICATION_ID else EVENING_NOTIFICATION_ID
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_NAV_TARGET, NAV_TARGET_ADHKAR)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val title = if (isMorning) {
                "موعد أذكار الصباح"
            } else {
                "موعد أذكار المساء"
            }
            val body = if (isMorning) {
                "أصبحنا وأصبح الملك لله — لا تنسَ قراءة أذكار الصباح لتحصين يومك بالذكر والبركة."
            } else {
                "أمسينا وأمسى الملك لله — حافظ على أذكار المساء لتنعم بالسكينة والطمأنينة."
            }

            val builder = NotificationCompat.Builder(context, ADHKAR_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_rafiq)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)

            NotificationAssets.decodeNotificationLargeIcon(context)?.let { bmp ->
                builder.setLargeIcon(bmp)
            }

            runCatching {
                NotificationManagerCompat.from(context).notify(notificationId, builder.build())
            }
        }
    }
}
