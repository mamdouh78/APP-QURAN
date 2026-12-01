package com.rafiq.quran.calendar

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.rafiq.quran.MainActivity
import com.rafiq.quran.R
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import javax.inject.Inject
import javax.inject.Singleton

data class IslamicEvent(
    val hijriDay: Int,
    val hijriMonth: Int,
    val titleAr: String,
    val descriptionAr: String
)

object IslamicCalendarCatalog {
    val hijriMonthNames = listOf(
        "محرم",
        "صفر",
        "ربيع الأول",
        "ربيع الآخر",
        "جمادى الأولى",
        "جمادى الآخرة",
        "رجب",
        "شعبان",
        "رمضان",
        "شوال",
        "ذو القعدة",
        "ذو الحجة"
    )

    fun monthNameAr(month: Int): String =
        hijriMonthNames.getOrElse(month - 1) { month.toString() }

    fun formatHijriDate(date: HijrahDate = HijrahDate.now(), includeYear: Boolean = true): String {
        val day = date.get(ChronoField.DAY_OF_MONTH)
        val month = date.get(ChronoField.MONTH_OF_YEAR)
        val year = date.get(ChronoField.YEAR)
        val monthName = monthNameAr(month)
        return if (includeYear) "$day $monthName $year هـ" else "$day $monthName"
    }

    fun formatHijriDayMonth(day: Int, month: Int): String = "$day ${monthNameAr(month)}"

    val importantEvents = listOf(
        IslamicEvent(1, 1, "رأس السنة الهجرية", "بداية العام الهجري الجديد"),
        IslamicEvent(10, 1, "يوم عاشوراء", "يوم مبارك يُستحب صيامه"),
        IslamicEvent(12, 3, "المولد النبوي الشريف", "ذكرى مولد النبي محمد صلى الله عليه وسلم"),
        IslamicEvent(27, 7, "الإسراء والمعراج", "ذكرى ليلة الإسراء والمعراج"),
        IslamicEvent(1, 9, "بداية شهر رمضان المبارك", "شهر الصيام والقرآن والقيام"),
        IslamicEvent(27, 9, "ليلة القدر المباركة", "خير من ألف شهر"),
        IslamicEvent(1, 10, "عيد الفطر المبارك", "أعاده الله علينا باليمن والبركات"),
        IslamicEvent(9, 12, "يوم عرفة", "يوم الحج الأكبر وصيامه يكفر سنتين"),
        IslamicEvent(10, 12, "عيد الأضحى المبارك", "أيام أكل وشكر وذكر لله")
    )
}

@Singleton
class HijriCalendarManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    init {
        ensureChannel(context)
    }

    fun checkAndNotifyUpcomingEvents() {
        runCatching {
            val todayHijri = HijrahDate.now()
            val day = todayHijri.get(java.time.temporal.ChronoField.DAY_OF_MONTH)
            val month = todayHijri.get(java.time.temporal.ChronoField.MONTH_OF_YEAR)

            val matchingEvent = IslamicCalendarCatalog.importantEvents.firstOrNull {
                it.hijriDay == day && it.hijriMonth == month
            }

            if (matchingEvent != null) {
                postEventNotification(context, matchingEvent)
            }
        }
    }

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "المناسبات الدينية والتقويم الهجري",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تنبيهات المناسبات الدينية والأيام المباركة في التقويم الهجري"
                enableLights(true)
                enableVibration(true)
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun postEventNotification(context: Context, event: IslamicEvent) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            7001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_rafiq)
            .setLargeIcon(BitmapFactory.decodeResource(context.resources, R.drawable.app_logo))
            .setContentTitle("المناسبة الدينية: ${event.titleAr}")
            .setContentText(event.descriptionAr)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(7002, notification)
    }

    companion object {
        const val CHANNEL_ID = "rafiq_islamic_events_channel"
    }
}
