package com.rafiq.quran.prayer

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.rafiq.quran.data.model.PrayerCatalog
import com.rafiq.quran.data.preferences.PrayerPreferencesDataStore
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

/**
 * عامل دوري (WorkManager) لإعادة جدولة منبهات الصلوات الخمس وتحديث إشعار الصلاة القادمة
 * وحفظ ملفات المؤذنين المختارين محلياً حتى يعمل الأذان بثبات في وضع توفير الطاقة.
 */
class AdhanRescheduleWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface AdhanWorkerEntryPoint {
        fun prayerPreferences(): PrayerPreferencesDataStore
        fun adhanScheduler(): AdhanScheduler
    }

    override suspend fun doWork(): Result {
        val entryPoint = EntryPointAccessors.fromApplication(
            applicationContext,
            AdhanWorkerEntryPoint::class.java
        )
        val settings = entryPoint.prayerPreferences().prayerSettingsFlow.first()
        entryPoint.adhanScheduler().scheduleNextPrayer(settings)

        NextPrayerNotificationService.refresh(
            context = applicationContext,
            enabled = settings.showNextPrayerNotification,
            settings = settings,
            fromBackground = true
        )

        val client = OkHttpClient()
        val urls = settings.prayerMuezzinIds.values
            .distinct()
            .map { id -> PrayerCatalog.findMuezzinById(id).audioUrl }
            .distinct()
        urls.forEach { url ->
            runCatching {
                val target = AdhanPlaybackService.cachedFileForUrl(applicationContext, url)
                if (target.exists() && !AdhanPlaybackService.isValidMp3File(target)) {
                    target.delete()
                }
                if (!target.exists()) {
                    val temp = File(target.parentFile, "${target.name}.part")
                    val req = Request.Builder()
                        .url(url)
                        .header("User-Agent", "RafiqAlQuran-Android/2.6")
                        .build()
                    client.newCall(req).execute().use { resp ->
                        if (resp.isSuccessful) {
                            resp.body?.byteStream()?.use { input ->
                                FileOutputStream(temp).use { out -> input.copyTo(out) }
                            }
                            if (AdhanPlaybackService.isValidMp3File(temp)) {
                                temp.renameTo(target)
                            } else {
                                temp.delete()
                            }
                        }
                    }
                }
            }
        }

        return Result.success()
    }
}
