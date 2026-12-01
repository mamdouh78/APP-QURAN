package com.rafiq.quran.khatmah

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.rafiq.quran.MainActivity
import com.rafiq.quran.R
import com.rafiq.quran.data.model.KhatmahDailySummary
import com.rafiq.quran.data.preferences.AppPreferencesDataStore
import com.rafiq.quran.prayer.NotificationAssets
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

/**
 * مستقبل التنبيه اليومي للختمة:
 * يحسب الورد اليومي المتبقي من DataStore ويعرض إشعاراً تحفيزياً،
 * ثم يعيد جدولة تنبيه اليوم التالي تلقائياً.
 */
@AndroidEntryPoint
class KhatmahReminderReceiver : BroadcastReceiver() {

    @Inject
    lateinit var preferencesDataStore: AppPreferencesDataStore

    @Inject
    lateinit var khatmahScheduler: KhatmahReminderScheduler

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_KHATMAH_DAILY_REMINDER) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val plan = preferencesDataStore.khatmahPlanFlow.first()
                val prefs = preferencesDataStore.userPreferencesFlow.first()
                if (plan.isEnabled && plan.dailyReminderEnabled) {
                    val todayValue = LocalDate.now().dayOfWeek.value
                    if (plan.reminderDays.contains(todayValue)) {
                        val summary = KhatmahDailySummary.calculate(plan, prefs.lastReadPage)
                        postKhatmahNotification(context, summary, plan.reminderMessage)
                    }
                    khatmahScheduler.scheduleDailyReminder(
                        plan.reminderHour,
                        plan.reminderMinute,
                        plan.reminderDays
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_KHATMAH_DAILY_REMINDER = "com.rafiq.quran.action.KHATMAH_DAILY_REMINDER"
        const val KHATMAH_CHANNEL_ID = "rafiq_khatmah_daily_channel"
        const val KHATMAH_NOTIFICATION_ID = 4201

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    KHATMAH_CHANNEL_ID,
                    "تنبيهات الختمة اليومية",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "تذكير يومي بعدد الصفحات المقترح لإتمام ختمة القرآن الكريم في موعدها"
                    enableVibration(true)
                }
                val manager = context.getSystemService(NotificationManager::class.java)
                manager.createNotificationChannel(channel)
            }
        }

        fun postKhatmahNotification(
            context: Context,
            summary: KhatmahDailySummary,
            customMessage: String = ""
        ) {
            ensureChannel(context)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) return
            }

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                KHATMAH_NOTIFICATION_ID,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val title = if (summary.todayRemainingPages == 0) {
                "بارك الله فيك! أتممت وردك اليومي"
            } else {
                "موعد ورد الختمة اليومي (${summary.todayRemainingPages} صفحة)"
            }

            val baseBody = if (summary.todayRemainingPages == 0) {
                "أنجزت ${summary.todayCompletedPages} صفحة اليوم · وصلت إلى صفحة ${summary.currentPage} (${summary.progressPercent}%)."
            } else {
                "وردك المقترح اليوم: ${summary.suggestedDailyPages} صفحة (من ص ${summary.currentPage} إلى ص ${summary.todayTargetEndPage})."
            }
            val body = if (customMessage.isNotBlank()) {
                "${customMessage.trim()}\n$baseBody"
            } else {
                baseBody
            }

            val notificationBuilder = NotificationCompat.Builder(context, KHATMAH_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_rafiq)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)

            NotificationAssets.decodeNotificationLargeIcon(context)?.let { bmp ->
                notificationBuilder.setLargeIcon(bmp)
            }

            runCatching {
                NotificationManagerCompat.from(context).notify(KHATMAH_NOTIFICATION_ID, notificationBuilder.build())
            }
        }
    }
}
