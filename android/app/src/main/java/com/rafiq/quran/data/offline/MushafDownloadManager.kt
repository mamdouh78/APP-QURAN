package com.rafiq.quran.data.offline

import android.content.Context
import com.rafiq.quran.data.model.MushafDownloadState
import com.rafiq.quran.data.model.MushafPageAyah
import com.rafiq.quran.data.model.MushafPageData
import com.rafiq.quran.data.repository.QuranRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
private data class AlQuranCloudResponse(
    val data: AlQuranCloudData? = null
)

@Serializable
private data class AlQuranCloudData(
    val surahs: List<AlQuranCloudSurah> = emptyList()
)

@Serializable
private data class AlQuranCloudSurah(
    val number: Int,
    val name: String,
    val revelationType: String = "Meccan",
    val ayahs: List<AlQuranCloudAyah> = emptyList()
)

@Serializable
private data class AlQuranCloudAyah(
    val numberInSurah: Int,
    val text: String,
    val page: Int,
    val juz: Int,
    val hizbQuarter: Int = 1
)

@Singleton
class MushafDownloadManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: QuranRepository
) {
    private val httpClient = OkHttpClient()
    private val json = Json { ignoreUnknownKeys = true }

    private val mushafFile: File
        get() {
            val dir = File(context.filesDir, "mushaf_pages").apply { if (!exists()) mkdirs() }
            return File(dir, "full_mushaf_604.json")
        }

    private var cachedPagesMap: Map<Int, MushafPageData> = emptyMap()

    private val _downloadState = MutableStateFlow(MushafDownloadState())
    val downloadState: StateFlow<MushafDownloadState> = _downloadState.asStateFlow()

    init {
        loadFromLocalStorageIfExists()
    }

    private fun loadFromLocalStorageIfExists() {
        if (!mushafFile.exists() || mushafFile.length() < 10_000L) {
            _downloadState.value = MushafDownloadState(
                isFullMushafDownloaded = false,
                downloadedPages = 0
            )
            return
        }
        runCatching {
            val pages = json.decodeFromString<List<MushafPageData>>(mushafFile.readText())
                .map { page ->
                    page.copy(
                        ayahs = page.ayahs.map { ayah ->
                            val cleanText = stripLeadingBismillah(
                                ayah.surahNumber,
                                ayah.numberInSurah,
                                ayah.textUthmani
                            )
                            if (cleanText != ayah.textUthmani) {
                                ayah.copy(textUthmani = cleanText)
                            } else {
                                ayah
                            }
                        }
                    )
                }
            cachedPagesMap = pages.associateBy { it.pageNumber }
            _downloadState.value = MushafDownloadState(
                isFullMushafDownloaded = cachedPagesMap.size >= 604,
                downloadedPages = cachedPagesMap.size,
                totalPages = 604,
                isDownloading = false,
                progressPercent = if (cachedPagesMap.isNotEmpty()) 100 else 0
            )
        }
    }

    fun stripLeadingBismillah(surahNumber: Int, numberInSurah: Int, text: String): String {
        if (surahNumber == 1 || surahNumber == 9 || numberInSurah != 1) return text
        if (text.isBlank()) return text
        val normalized = text
            .replace(Regex("[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06EDـ]"), "")
            .replace(Regex("[\u0671\u0622\u0623\u0625]"), "ا")
            .trim()
        if (Regex("^بسم\\s+الله\\s+الرحمن\\s+الرحيم").containsMatchIn(normalized)) {
            val tokens = text.trim().split(Regex("\\s+"))
            if (tokens.size > 4) {
                val remainder = tokens.drop(4).joinToString(" ").trim()
                if (remainder.isNotEmpty()) return remainder
            }
        }
        val cleaned = text.replace(
            Regex("^(?:بِسۡمِ|بِسْمِ|بسم)\\s+(?:ٱللَّهِ|ٱللَّهِ|اللَّهِ|اللَّهِ|الله)\\s+(?:ٱلرَّحْمَٰنِ|ٱلرَّحۡمَٰنِ|ٱلرَّحْمَـٰنِ|ٱلرَّحْمَنِ|الرَّحْمَنِ|الرحمن)\\s+(?:ٱلرَّحِيمِ|ٱلرَّحِيمِ|ٱلرَّحِیمِ|الرَّحِيمِ|الرحيم)[\\sـ]*"),
            ""
        ).trim()
        return cleaned.ifEmpty { text }
    }

    suspend fun downloadFullMushaf(): Boolean = withContext(Dispatchers.IO) {
        if (_downloadState.value.isDownloading) return@withContext false
        _downloadState.value = _downloadState.value.copy(
            isDownloading = true,
            progressPercent = 10,
            errorMessage = null
        )

        return@withContext try {
            val request = Request.Builder()
                .url("https://api.alquran.cloud/v1/quran/quran-uthmani")
                .build()

            val bodyText = httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("HTTP ${response.code}")
                }
                response.body?.string() ?: throw IllegalStateException("Empty Mushaf response")
            }

            _downloadState.value = _downloadState.value.copy(progressPercent = 55)

            val parsed = json.decodeFromString<AlQuranCloudResponse>(bodyText)
            val surahs = parsed.data?.surahs ?: emptyList()
            if (surahs.isEmpty()) throw IllegalStateException("بيانات المصحف غير مكتملة")

            val groupedByPage = linkedMapOf<Int, MutableList<MushafPageAyah>>()
            for (surah in surahs) {
                val cleanName = surah.name.removePrefix("سُورَةُ ").removePrefix("سورة ").trim()
                val revTypeAr = if (surah.revelationType.equals("Medinan", ignoreCase = true)) "مدنية" else "مكية"
                for (ayah in surah.ayahs) {
                    val cleanAyahText = stripLeadingBismillah(surah.number, ayah.numberInSurah, ayah.text)
                    groupedByPage.getOrPut(ayah.page) { mutableListOf() }.add(
                        MushafPageAyah(
                            surahNumber = surah.number,
                            surahNameAr = cleanName,
                            revelationTypeAr = revTypeAr,
                            numberInSurah = ayah.numberInSurah,
                            textUthmani = cleanAyahText,
                            page = ayah.page,
                            juz = ayah.juz,
                            hizbQuarter = ayah.hizbQuarter
                        )
                    )
                }
            }

            val pageList = groupedByPage.entries
                .sortedBy { it.key }
                .map { (pageNum, pageAyahs) ->
                    val first = pageAyahs.first()
                    MushafPageData(
                        pageNumber = pageNum,
                        juz = first.juz,
                        hizb = ((first.hizbQuarter - 1) / 4) + 1,
                        primarySurahNumber = first.surahNumber,
                        primarySurahNameAr = first.surahNameAr,
                        ayahs = pageAyahs
                    )
                }

            _downloadState.value = _downloadState.value.copy(progressPercent = 85)
            mushafFile.writeText(json.encodeToString(pageList))
            cachedPagesMap = pageList.associateBy { it.pageNumber }

            _downloadState.value = MushafDownloadState(
                isFullMushafDownloaded = true,
                downloadedPages = pageList.size,
                totalPages = 604,
                isDownloading = false,
                progressPercent = 100
            )
            true
        } catch (e: Exception) {
            _downloadState.value = _downloadState.value.copy(
                isDownloading = false,
                progressPercent = 0,
                errorMessage = e.message ?: "تعذر تنزيل المصحف الكامل"
            )
            false
        }
    }

    fun deleteFullMushaf() {
        if (mushafFile.exists()) {
            mushafFile.delete()
        }
        cachedPagesMap = emptyMap()
        _downloadState.value = MushafDownloadState(
            isFullMushafDownloaded = false,
            downloadedPages = 0
        )
    }

    private val cachedSurahsMap = mutableMapOf<Int, List<com.rafiq.quran.data.model.Ayah>>()

    fun getPage(pageNumber: Int): MushafPageData {
        val safePage = pageNumber.coerceIn(1, 604)
        cachedPagesMap[safePage]?.let { return it }

        val builtInAyahs = repository.getAyahsByPage(safePage)
        if (builtInAyahs.isNotEmpty()) {
            val firstSurah = builtInAyahs.first().first
            val firstAyah = builtInAyahs.first().second
            return MushafPageData(
                pageNumber = safePage,
                juz = firstAyah.juz,
                hizb = ((safePage - 1) / 10).coerceAtLeast(0) + 1,
                primarySurahNumber = firstSurah.number,
                primarySurahNameAr = firstSurah.nameAr,
                ayahs = builtInAyahs.map { (surah, ayah) ->
                    MushafPageAyah(
                        surahNumber = surah.number,
                        surahNameAr = surah.nameAr,
                        revelationTypeAr = surah.revelationTypeAr,
                        numberInSurah = ayah.numberInSurah,
                        textUthmani = stripLeadingBismillah(surah.number, ayah.numberInSurah, ayah.textUthmani),
                        page = ayah.page,
                        juz = ayah.juz
                    )
                }
            )
        }

        val nearestSurah = repository.getSurahDirectory().lastOrNull { it.startPage <= safePage }
            ?: repository.getSurahDirectory().first()
        return MushafPageData(
            pageNumber = safePage,
            juz = ((safePage - 2) / 20 + 1).coerceIn(1, 30),
            hizb = ((safePage - 2) / 10 + 1).coerceIn(1, 60),
            primarySurahNumber = nearestSurah.number,
            primarySurahNameAr = nearestSurah.nameAr,
            ayahs = emptyList()
        )
    }

    suspend fun getSurahAyahs(surahNumber: Int): List<com.rafiq.quran.data.model.Ayah> = withContext(Dispatchers.IO) {
        if (cachedPagesMap.isNotEmpty()) {
            val fromFullMushaf = cachedPagesMap.values
                .flatMap { it.ayahs }
                .filter { it.surahNumber == surahNumber }
                .sortedBy { it.numberInSurah }
                .map {
                    com.rafiq.quran.data.model.Ayah(
                        numberInSurah = it.numberInSurah,
                        textUthmani = it.textUthmani,
                        page = it.page,
                        juz = it.juz
                    )
                }
            if (fromFullMushaf.isNotEmpty()) return@withContext fromFullMushaf
        }

        cachedSurahsMap[surahNumber]?.let { return@withContext it }

        val builtIn = repository.getSurahs().firstOrNull { it.number == surahNumber }?.ayahs
        if (!builtIn.isNullOrEmpty()) {
            cachedSurahsMap[surahNumber] = builtIn
            return@withContext builtIn
        }

        return@withContext runCatching {
            val request = Request.Builder()
                .url("https://api.alquran.cloud/v1/surah/$surahNumber/quran-uthmani")
                .build()
            val bodyText = httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IllegalStateException("HTTP ${response.code}")
                response.body?.string() ?: throw IllegalStateException("Empty surah response")
            }
            val parsed = json.decodeFromString<SingleSurahResponse>(bodyText)
            val ayahs = parsed.data?.ayahs.orEmpty().map {
                val cleanText = stripLeadingBismillah(surahNumber, it.numberInSurah, it.text)
                com.rafiq.quran.data.model.Ayah(
                    numberInSurah = it.numberInSurah,
                    textUthmani = cleanText,
                    page = it.page,
                    juz = it.juz
                )
            }
            if (ayahs.isNotEmpty()) {
                cachedSurahsMap[surahNumber] = ayahs
            }
            ayahs
        }.getOrElse { emptyList() }
    }
}

@Serializable
private data class SingleSurahResponse(
    val data: AlQuranCloudSurah? = null
)
