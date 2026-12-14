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
import java.util.concurrent.TimeUnit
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
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
    private val audioRootDir: File
        get() = File(context.filesDir, "offline_audio").apply { if (!exists()) mkdirs() }

    private val _downloadedFiles = MutableStateFlow<List<DownloadedSurahFile>>(emptyList())
    val downloadedFiles: StateFlow<List<DownloadedSurahFile>> = _downloadedFiles.asStateFlow()

    private val _activeDownloads = MutableStateFlow<Set<String>>(emptySet())
    val activeDownloads: StateFlow<Set<String>> = _activeDownloads.asStateFlow()

    private val _batchProgress = MutableStateFlow<BatchDownloadProgress?>(null)
    val batchProgress: StateFlow<BatchDownloadProgress?> = _batchProgress.asStateFlow()

    private val _isCompressing = MutableStateFlow(false)
    val isCompressing: StateFlow<Boolean> = _isCompressing.asStateFlow()

    private val _compressionProgressText = MutableStateFlow<String?>(null)
    val compressionProgressText: StateFlow<String?> = _compressionProgressText.asStateFlow()

    init {
        refreshDownloadedFiles()
    }

    private fun safeQariDir(qariId: String, createIfMissing: Boolean = false): File {
        val cleanId = qariId.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "default_qari" }
        return File(audioRootDir, cleanId).apply {
            if (createIfMissing && !exists()) mkdirs()
        }
    }

    private fun getMp3File(qariId: String, surahNumber: Int): File {
        val qariDir = safeQariDir(qariId, createIfMissing = true)
        val fileName = "${surahNumber.coerceIn(1, 114).toString().padStart(3, '0')}.mp3"
        return File(qariDir, fileName)
    }

    private fun getM4aFile(qariId: String, surahNumber: Int): File {
        val qariDir = safeQariDir(qariId, createIfMissing = true)
        val fileName = "${surahNumber.coerceIn(1, 114).toString().padStart(3, '0')}.m4a"
        return File(qariDir, fileName)
    }

    fun getLocalFile(qariId: String, surahNumber: Int): File {
        val m4a = getM4aFile(qariId, surahNumber)
        if (m4a.exists() && m4a.length() > 1024L) {
            return m4a
        }
        return getMp3File(qariId, surahNumber)
    }

    fun isSurahCached(qariId: String, surahNumber: Int): Boolean {
        val file = getLocalFile(qariId, surahNumber)
        return file.exists() && file.length() > 1024L
    }

    fun getCachedCountForQari(qariId: String): Int {
        val qariDir = safeQariDir(qariId)
        if (!qariDir.exists()) return 0
        return qariDir.listFiles()
            ?.filter { it.isFile && (it.extension == "mp3" || it.extension == "m4a") && it.length() > 1024L }
            ?.distinctBy { it.nameWithoutExtension }
            ?.size ?: 0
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

    fun isOnline(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN))
    }

    suspend fun cacheSurahAudio(
        qari: Qari,
        surahNumber: Int,
        wifiOnly: Boolean,
        compressAudio: Boolean = false
    ): DownloadOutcome = withContext(Dispatchers.IO) {
        val mp3File = getMp3File(qari.id, surahNumber)
        val m4aFile = getM4aFile(qari.id, surahNumber)

        if (m4aFile.exists() && m4aFile.length() > 1024L) {
            return@withContext DownloadOutcome.Cached(m4aFile)
        }
        if (mp3File.exists() && mp3File.length() > 1024L) {
            if (compressAudio) {
                val res = SurahAudioCompressor.compressMp3ToMonoAac(mp3File, m4aFile)
                if (res is CompressionResult.Compressed) {
                    mp3File.delete()
                    refreshDownloadedFiles()
                    return@withContext DownloadOutcome.Cached(m4aFile)
                }
            }
            return@withContext DownloadOutcome.Cached(mp3File)
        }
        if (wifiOnly && !isOnWifi()) {
            return@withContext DownloadOutcome.SkippedWifiOnly
        }

        val downloadKey = "${qari.id}_$surahNumber"
        _activeDownloads.value = _activeDownloads.value + downloadKey

        try {
            val tempFile = File(mp3File.parentFile, "${mp3File.name}.part")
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

            if (compressAudio) {
                val res = SurahAudioCompressor.compressMp3ToMonoAac(tempFile, m4aFile)
                if (res is CompressionResult.Compressed && m4aFile.exists() && m4aFile.length() > 1024L) {
                    tempFile.delete()
                    if (mp3File.exists()) mp3File.delete()
                    refreshDownloadedFiles()
                    return@withContext DownloadOutcome.Cached(m4aFile)
                }
            }

            if (tempFile.renameTo(mp3File)) {
                refreshDownloadedFiles()
                DownloadOutcome.Cached(mp3File)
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
        wifiOnly: Boolean,
        compressAudio: Boolean = false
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
            when (cacheSurahAudio(qari, surahNum, wifiOnly, compressAudio)) {
                is DownloadOutcome.Cached -> downloaded++
                DownloadOutcome.SkippedWifiOnly -> break
                is DownloadOutcome.Failed -> Unit
            }
        }
        _batchProgress.value = null
        downloaded
    }

    suspend fun compressExistingCachedSurahs(): Pair<Int, Double> = withContext(Dispatchers.IO) {
        if (_isCompressing.value) return@withContext (0 to 0.0)
        _isCompressing.value = true
        var compressedCount = 0
        var savedBytesTotal = 0L

        try {
            val mp3Targets = audioRootDir.listFiles()?.flatMap { qariFolder ->
                if (!qariFolder.isDirectory) return@flatMap emptyList()
                qariFolder.listFiles()
                    ?.filter { it.isFile && it.extension == "mp3" && it.length() > 4_096L }
                    ?: emptyList()
            }?.filter { mp3File ->
                val m4aCompanion = File(mp3File.parentFile, "${mp3File.nameWithoutExtension}.m4a")
                !(m4aCompanion.exists() && m4aCompanion.length() > 1024L)
            } ?: emptyList()

            if (mp3Targets.isEmpty()) {
                return@withContext (0 to 0.0)
            }

            mp3Targets.forEachIndexed { index, mp3File ->
                _compressionProgressText.value = "جاري ضغط ${index + 1} من ${mp3Targets.size} سورة..."
                val targetM4a = File(mp3File.parentFile, "${mp3File.nameWithoutExtension}.m4a")
                when (val result = SurahAudioCompressor.compressMp3ToMonoAac(mp3File, targetM4a)) {
                    is CompressionResult.Compressed -> {
                        mp3File.delete()
                        compressedCount++
                        savedBytesTotal += result.savedBytes
                    }
                    CompressionResult.AlreadyCompact,
                    is CompressionResult.Failed -> Unit
                }
            }
            compressedCount to (savedBytesTotal / (1024.0 * 1024.0))
        } finally {
            refreshDownloadedFiles()
            _compressionProgressText.value = null
            _isCompressing.value = false
        }
    }

    fun deleteCachedSurah(qariId: String, surahNumber: Int) {
        val mp3 = getMp3File(qariId, surahNumber)
        val m4a = getM4aFile(qariId, surahNumber)
        var changed = false
        if (mp3.exists() && mp3.delete()) changed = true
        if (m4a.exists() && m4a.delete()) changed = true
        if (changed) {
            refreshDownloadedFiles()
        }
    }

    fun deleteQariDownloads(qariId: String) {
        val dir = safeQariDir(qariId)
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
                ?.filter { it.isFile && (it.extension == "mp3" || it.extension == "m4a") && it.length() > 1024L }
                ?.sortedByDescending { it.extension == "m4a" }
                ?.distinctBy { it.nameWithoutExtension }
                ?.mapNotNull { audioFile ->
                    val surahNum = audioFile.nameWithoutExtension.toIntOrNull() ?: return@mapNotNull null
                    val surahName = surahDirectoryByNum[surahNum]?.nameAr ?: "سورة $surahNum"
                    DownloadedSurahFile(
                        qariId = qariId,
                        qariNameAr = qariName,
                        surahNumber = surahNum,
                        surahNameAr = surahName,
                        sizeBytes = audioFile.length(),
                        filePath = audioFile.absolutePath
                    )
                } ?: emptyList()
        }?.sortedWith(compareBy({ it.qariNameAr }, { it.surahNumber })) ?: emptyList()

        _downloadedFiles.value = files
    }
}
