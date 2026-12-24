package com.rafiq.quran.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.rafiq.quran.MainActivity
import com.rafiq.quran.R
import com.rafiq.quran.data.model.DailyAyahCatalog

class RafiqHomeWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        private const val PREFS_NAME = "rafiq_widget_prefs"
        private const val KEY_NEXT_PRAYER_TEXT = "next_prayer_text"
        private const val KEY_LAST_READ_TEXT = "last_read_text"

        fun saveSnapshot(
            context: Context,
            nextPrayerText: String? = null,
            lastReadText: String? = null
        ) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().apply {
                if (!nextPrayerText.isNullOrBlank()) putString(KEY_NEXT_PRAYER_TEXT, nextPrayerText)
                if (!lastReadText.isNullOrBlank()) putString(KEY_LAST_READ_TEXT, lastReadText)
                apply()
            }
            updateAllWidgets(context)
        }

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, RafiqHomeWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            for (id in ids) {
                updateWidget(context, manager, id)
            }
        }

        private fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val nextPrayer = prefs.getString(KEY_NEXT_PRAYER_TEXT, "أوقات الصلاة") ?: "أوقات الصلاة"
            val lastRead = prefs.getString(KEY_LAST_READ_TEXT, "آخر موضع: سورة الفاتحة · ص ١")
                ?: "آخر موضع: سورة الفاتحة · ص ١"

            val dailyEntry = DailyAyahCatalog.entries[DailyAyahCatalog.dailyIndex()]

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val views = RemoteViews(context.packageName, R.layout.widget_rafiq_home).apply {
                setTextViewText(R.id.widget_prayer_pill, nextPrayer)
                setTextViewText(R.id.widget_daily_ayah, "﴿${dailyEntry.ayahText}﴾")
                setTextViewText(R.id.widget_daily_surah, dailyEntry.surahLabel)
                setTextViewText(R.id.widget_last_read, lastRead)
                setOnClickPendingIntent(R.id.widget_root, pendingIntent)
                setOnClickPendingIntent(R.id.widget_open_btn, pendingIntent)
            }
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
