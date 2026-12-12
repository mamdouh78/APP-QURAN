package com.rafiq.quran.service

import android.content.Context
import android.os.StatFs
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * خدمة إدارة تنزيل السور في الخلفية (DownloadManagerService) باستخدام WorkManager:
 * - التحقق من توفر اتصال Wi-Fi (أو شبكة غير مقيدة حسب إعدادات المستخدم).
 * - التحقق من توفر مساحة تخزين كافية على الجهاز قبل البدء بالتحميل.
 * - تنزيل ملفات التلاوة وتخزينها محلياً للعمل بدون إنترنت (Offline).
 */
@Singleton
class DownloadManagerService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val workManager = WorkManager.getInstance(context)

    fun enqueueSurahDownload(
        surahNumber: Int,
        qariId: String,
        audioUrl: String,
        requireWifiOnly: Boolean = true
    ) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(if (requireWifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED)
            .setRequiresStorageNotLow(true)
            .build()

        val workRequest = OneTimeWorkRequestBuilder<SurahDownloadWorker>()
            .setConstraints(constraints)
            .setInputData(
                androidx.work.workDataOf(
                    SurahDownloadWorker.KEY_SURAH_NUMBER to surahNumber,
                    SurahDownloadWorker.KEY_QARI_ID to qariId,
                    SurahDownloadWorker.KEY_AUDIO_URL to audioUrl
                )
            )
            .build()

        workManager.enqueueUniqueWork(
            "surah_download_${qariId}_$surahNumber",
            ExistingWorkPolicy.KEEP,
            workRequest
        )
    }

    companion object {
        fun hasSufficientStorage(context: Context, requiredBytes: Long = 15 * 1024 * 1024L): Boolean {
            return runCatching {
                val stat = StatFs(context.filesDir.absolutePath)
                val availableBytes = stat.availableBlocksLong * stat.blockSizeLong
                availableBytes >= requiredBytes
            }.getOrDefault(true)
        }
    }
}

class SurahDownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val surahNumber = inputData.getInt(KEY_SURAH_NUMBER, 1).coerceIn(1, 114)
        val rawQariId = inputData.getString(KEY_QARI_ID) ?: "default_qari"
        val qariId = rawQariId.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "default_qari" }
        val audioUrl = inputData.getString(KEY_AUDIO_URL)?.trim() ?: return@withContext Result.failure()
        if (!audioUrl.startsWith("https://", ignoreCase = true)) {
            return@withContext Result.failure()
        }

        // 1) التحقق الإضافي من المساحة التخزينية قبل التنزيل الفعلي
        if (!DownloadManagerService.hasSufficientStorage(applicationContext, 8 * 1024 * 1024L)) {
            return@withContext Result.failure()
        }

        val qariDir = File(applicationContext.filesDir, "audio_cache/$qariId")
        if (!qariDir.exists()) {
            qariDir.mkdirs()
        }
        val targetFile = File(qariDir, "surah_$surahNumber.mp3")
        if (targetFile.exists() && targetFile.length() > 1024L) {
            return@withContext Result.success()
        }

        return@withContext runCatching {
            val request = Request.Builder().url(audioUrl).get().build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext Result.retry()
                val body = response.body ?: return@withContext Result.failure()
                FileOutputStream(targetFile).use { fos ->
                    body.byteStream().use { input ->
                        input.copyTo(fos)
                    }
                }
            }
            if (targetFile.exists() && targetFile.length() > 1024L) {
                Result.success()
            } else {
                Result.retry()
            }
        }.getOrDefault(Result.failure())
    }

    companion object {
        const val KEY_SURAH_NUMBER = "key_surah_number"
        const val KEY_QARI_ID = "key_qari_id"
        const val KEY_AUDIO_URL = "key_audio_url"
    }
}
