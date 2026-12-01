package com.rafiq.quran.data.offline

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import com.rafiq.quran.data.model.DownloadedSurahFile
import com.rafiq.quran.data.model.Qari
import com.rafiq.quran.data.repository.QuranRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

sealed interface DownloadOutcome {
    data class Cached(val file: File) : DownloadOutcome
    data object SkippedWifiOnly : DownloadOutcome
    data class Failed(val reason: String) : DownloadOutcome
}

data class BatchDownloadProgress(
    val qariId: String,
    val qariNameAr: String,
    val completedSurahs: Int,
    val totalSurahs: Int = 114
)

@Singleton
class OfflineAudioManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: QuranRepository
) {
    private val httpClient = OkHttpClient()
    private val audioRootDir: File
        get() = File(context.filesDir, "offline_audio").apply { if (!exists()) mkdirs() }

    private val _downloadedFiles = MutableStateFlow<List<DownloadedSurahFile>>(emptyList())
    val downloadedFiles: StateFlow<List<DownloadedSurahFile>> = _downloadedFiles.asStateFlow()

    private val _activeDownloads = MutableStateFlow<Set<String>>(emptySet())
    val activeDownloads: StateFlow<Set<String>> = _activeDownloads.asStateFlow()

    private val _batchProgress = MutableStateFlow<BatchDownloadProgress?>(null)
    val batchProgress: StateFlow<BatchDownloadProgress?> = _batchProgress.asStateFlow()

    init {
        refreshDownloadedFiles()
    }

    fun getLocalFile(qariId: String, surahNumber: Int): File {
        val qariDir = File(audioRootDir, qariId).apply { if (!exists()) mkdirs() }
        val fileName = "${surahNumber.toString().padStart(3, '0')}.mp3"
        return File(qariDir, fileName)
    }

    fun isSurahCached(qariId: String, surahNumber: Int): Boolean {
        val file = getLocalFile(qariId, surahNumber)
        return file.exists() && file.length() > 1024L
    }

    fun getCachedCountForQari(qariId: String): Int {
        val qariDir = File(audioRootDir, qariId)
        if (!qariDir.exists()) return 0
        return qariDir.listFiles()?.count { it.isFile && it.extension == "mp3" && it.length() > 1024L } ?: 0
    }

    fun resolvePlayableUri(qari: Qari, surahNumber: Int): Uri {
        val localFile = getLocalFile(qari.id, surahNumber)
        return if (localFile.exists() && localFile.length() > 1024L) {
            Uri.fromFile(localFile)
        } else {
            Uri.parse(qari.buildSurahAudioUrl(surahNumber))
        }
    }

    fun isOnWifi(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }

    suspend fun cacheSurahAudio(
        qari: Qari,
        surahNumber: Int,
        wifiOnly: Boolean
    ): DownloadOutcome = withContext(Dispatchers.IO) {
        val targetFile = getLocalFile(qari.id, surahNumber)
        if (targetFile.exists() && targetFile.length() > 1024L) {
            return@withContext DownloadOutcome.Cached(targetFile)
        }
        if (wifiOnly && !isOnWifi()) {
            return@withContext DownloadOutcome.SkippedWifiOnly
        }

        val downloadKey = "${qari.id}_$surahNumber"
        _activeDownloads.value = _activeDownloads.value + downloadKey

        try {
            val tempFile = File(targetFile.parentFile, "${targetFile.name}.part")
            val request = Request.Builder()
                .url(qari.buildSurahAudioUrl(surahNumber))
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext DownloadOutcome.Failed("HTTP ${response.code}")
                }
                val body = response.body ?: return@withContext DownloadOutcome.Failed("Empty audio body")
                body.byteStream().use { input ->
                    FileOutputStream(tempFile).use { output ->
                        input.copyTo(output)
                    }
                }
            }

            if (tempFile.renameTo(targetFile)) {
                refreshDownloadedFiles()
                DownloadOutcome.Cached(targetFile)
            } else {
                tempFile.delete()
                DownloadOutcome.Failed("تعذر حفظ الملف الصوتي")
            }
        } catch (e: Exception) {
            DownloadOutcome.Failed(e.message ?: "خطأ في الشبكة")
        } finally {
            _activeDownloads.value = _activeDownloads.value - downloadKey
        }
    }

    suspend fun downloadAllSurahsForQari(
        qari: Qari,
        wifiOnly: Boolean
    ): Int = withContext(Dispatchers.IO) {
        if (wifiOnly && !isOnWifi()) return@withContext 0
        var downloaded = 0
        for (surahNum in 1..114) {
            _batchProgress.value = BatchDownloadProgress(
                qariId = qari.id,
                qariNameAr = qari.nameAr,
                completedSurahs = surahNum - 1,
                totalSurahs = 114
            )
            when (cacheSurahAudio(qari, surahNum, wifiOnly)) {
                is DownloadOutcome.Cached -> downloaded++
                DownloadOutcome.SkippedWifiOnly -> break
                is DownloadOutcome.Failed -> Unit
            }
        }
        _batchProgress.value = null
        downloaded
    }

    fun deleteCachedSurah(qariId: String, surahNumber: Int) {
        val file = getLocalFile(qariId, surahNumber)
        if (file.exists()) {
            file.delete()
            refreshDownloadedFiles()
        }
    }

    fun deleteQariDownloads(qariId: String) {
        val dir = File(audioRootDir, qariId)
        if (dir.exists()) {
            dir.deleteRecursively()
            refreshDownloadedFiles()
        }
    }

    fun deleteAllCachedSurahs() {
        audioRootDir.deleteRecursively()
        audioRootDir.mkdirs()
        refreshDownloadedFiles()
    }

    fun refreshDownloadedFiles() {
        val qarisById = repository.getQaris().associateBy { it.id }
        val surahDirectoryByNum = repository.getSurahDirectory().associateBy { it.number }

        val files = audioRootDir.listFiles()?.flatMap { qariFolder ->
            if (!qariFolder.isDirectory) return@flatMap emptyList()
            val qariId = qariFolder.name
            val qariName = qarisById[qariId]?.nameAr ?: qariId

            qariFolder.listFiles()
                ?.filter { it.isFile && it.extension == "mp3" && it.length() > 1024L }
                ?.mapNotNull { mp3File ->
                    val surahNum = mp3File.nameWithoutExtension.toIntOrNull() ?: return@mapNotNull null
                    val surahName = surahDirectoryByNum[surahNum]?.nameAr ?: "سورة $surahNum"
                    DownloadedSurahFile(
                        qariId = qariId,
                        qariNameAr = qariName,
                        surahNumber = surahNum,
                        surahNameAr = surahName,
                        sizeBytes = mp3File.length(),
                        filePath = mp3File.absolutePath
                    )
                } ?: emptyList()
        }?.sortedWith(compareBy({ it.qariNameAr }, { it.surahNumber })) ?: emptyList()

        _downloadedFiles.value = files
    }
}
