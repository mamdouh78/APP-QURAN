package com.rafiq.quran.data.offline

import android.content.Context
import com.rafiq.quran.data.model.MadinahLineKind
import com.rafiq.quran.data.model.MadinahLineWord
import com.rafiq.quran.data.model.MadinahPageLine
import com.rafiq.quran.data.model.MushafDownloadState
import com.rafiq.quran.data.model.MushafEdition
import com.rafiq.quran.data.model.MushafPageAyah
import com.rafiq.quran.data.model.MushafPageData
import com.rafiq.quran.data.repository.QuranRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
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
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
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

    private val madinahLinesCache = ConcurrentHashMap<Int, List<MadinahPageLine>>()
    private val editionPagesCache = ConcurrentHashMap<String, MushafPageData>()
    private val onlineUthmaniPageCache = ConcurrentHashMap<Int, MushafPageData>()
    private val riwayahChapterCache = ConcurrentHashMap<String, Map<Int, String>>()
    private val inflightPrefetchKeys = ConcurrentHashMap.newKeySet<String>()

    fun getCachedMadinah15LinesSync(pageNumber: Int): List<MadinahPageLine>? {
        return madinahLinesCache[pageNumber.coerceIn(1, 604)]
    }

    fun getCachedPageForEditionSync(pageNumber: Int, edition: MushafEdition): MushafPageData? {
        val safePage = pageNumber.coerceIn(1, 604)
        val cacheKey = "${edition.id}_$safePage"
        editionPagesCache[cacheKey]?.let { return it }
        if (edition == MushafEdition.MADINAH_SCANNED || edition == MushafEdition.MADINAH_DIGITAL) {
            val local = getPage(safePage)
            if (local.ayahs.isNotEmpty()) return local
            onlineUthmaniPageCache[safePage]?.let { return it }
        }
        return null
    }

    suspend fun prefetchPagesForEdition(pages: List<Int>, edition: MushafEdition) = withContext(Dispatchers.IO) {
        val uniqueTargets = pages.map { it.coerceIn(1, 604) }.distinct()
        if (uniqueTargets.isEmpty()) return@withContext
        coroutineScope {
            uniqueTargets.map { targetPage ->
                async {
                    val key = "${edition.id}_$targetPage"
                    if (!inflightPrefetchKeys.add(key)) return@async
                    try {
                        if (getCachedPageForEditionSync(targetPage, edition) == null) {
                            getPageForEdition(targetPage, edition)
                        }
                        if (edition == MushafEdition.MADINAH_SCANNED && getCachedMadinah15LinesSync(targetPage) == null) {
                            getMadinah15LinePage(targetPage)
                        }
                    } finally {
                        inflightPrefetchKeys.remove(key)
                    }
                }
            }.awaitAll()
        }
    }

    fun stripTajweedTags(raw: String): String {
        return raw
            .replace(Regex("\\[[a-zA-Z]+(?::\\d+)?\\[([^\\[\\]]*)]"), "$1")
            .replace(Regex("\\s{2,}"), " ")
            .trim()
    }

    private fun fetchStringUrl(url: String): String? = runCatching {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "RafiqAlQuran-Android/2.6.3")
            .build()
        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@runCatching null
            response.body?.string()
        }
    }.getOrNull()

    private fun fetchOnlineUthmaniPage(safePage: Int): MushafPageData? {
        onlineUthmaniPageCache[safePage]?.let { return it }
        val body = fetchStringUrl("https://api.alquran.cloud/v1/page/$safePage/quran-uthmani") ?: return null
        return runCatching {
            val root = json.parseToJsonElement(body).jsonObject
            val dataObj = root["data"]?.jsonObject ?: return null
            val ayahsArr = dataObj["ayahs"]?.jsonArray ?: return null
            val mapped = ayahsArr.mapNotNull { elem ->
                val obj = elem.jsonObject
                val surahObj = obj["surah"]?.jsonObject ?: return@mapNotNull null
                val surahNum = surahObj["number"]?.jsonPrimitive?.intOrNull ?: return@mapNotNull null
                val surahNameRaw = surahObj["name"]?.jsonPrimitive?.contentOrNull ?: ""
                val cleanName = surahNameRaw.removePrefix("سُورَةُ ").removePrefix("سورة ").trim()
                val revType = surahObj["revelationType"]?.jsonPrimitive?.contentOrNull ?: "Meccan"
                val revAr = if (revType.equals("Medinan", ignoreCase = true)) "مدنية" else "مكية"
                val numberInSurah = obj["numberInSurah"]?.jsonPrimitive?.intOrNull ?: return@mapNotNull null
                val rawText = obj["text"]?.jsonPrimitive?.contentOrNull ?: ""
                val juz = obj["juz"]?.jsonPrimitive?.intOrNull ?: 1
                val hizbQuarter = obj["hizbQuarter"]?.jsonPrimitive?.intOrNull ?: 1
                MushafPageAyah(
                    surahNumber = surahNum,
                    surahNameAr = cleanName,
                    revelationTypeAr = revAr,
                    numberInSurah = numberInSurah,
                    textUthmani = stripLeadingBismillah(surahNum, numberInSurah, rawText),
                    page = safePage,
                    juz = juz,
                    hizbQuarter = hizbQuarter
                )
            }
            if (mapped.isEmpty()) return null
            val first = mapped.first()
            MushafPageData(
                pageNumber = safePage,
                juz = first.juz,
                hizb = ((first.hizbQuarter - 1) / 4) + 1,
                primarySurahNumber = first.surahNumber,
                primarySurahNameAr = first.surahNameAr,
                ayahs = mapped
            ).also { onlineUthmaniPageCache[safePage] = it }
        }.getOrNull()
    }

    suspend fun getMadinah15LinePage(pageNumber: Int): List<MadinahPageLine>? = withContext(Dispatchers.IO) {
        val safePage = pageNumber.coerceIn(1, 604)
        madinahLinesCache[safePage]?.let { return@withContext it }

        val body = fetchStringUrl(
            "https://api.quran.com/api/v4/verses/by_page/$safePage?words=true&word_fields=text_uthmani,line_number"
        ) ?: return@withContext null

        return@withContext runCatching {
            val root = json.parseToJsonElement(body).jsonObject
            val verses = root["verses"]?.jsonArray ?: return@runCatching null
            if (verses.isEmpty()) return@runCatching null

            val wordsByLine = mutableMapOf<Int, MutableList<MadinahLineWord>>()
            val surahStarts = mutableListOf<Pair<Int, Int>>()

            for (verseElem in verses) {
                val verseObj = verseElem.jsonObject
                val verseKey = verseObj["verse_key"]?.jsonPrimitive?.contentOrNull ?: continue
                val parts = verseKey.split(":")
                if (parts.size != 2) continue
                val surahNum = parts[0].toIntOrNull() ?: continue
                val ayahNum = parts[1].toIntOrNull() ?: continue
                val words = verseObj["words"]?.jsonArray ?: continue
                if (ayahNum == 1 && words.isNotEmpty()) {
                    val firstLine = words.first().jsonObject["line_number"]?.jsonPrimitive?.intOrNull
                    if (firstLine != null) {
                        surahStarts.add(surahNum to firstLine)
                    }
                }
                for (wElem in words) {
                    val wObj = wElem.jsonObject
                    val ln = wObj["line_number"]?.jsonPrimitive?.intOrNull ?: continue
                    val charType = wObj["char_type_name"]?.jsonPrimitive?.contentOrNull ?: "word"
                    val isEnd = charType == "end"
                    val txt = wObj["text_uthmani"]?.jsonPrimitive?.contentOrNull
                        ?: wObj["text"]?.jsonPrimitive?.contentOrNull
                        ?: ""
                    if (txt.isBlank()) continue
                    val cleanTok = if (isEnd && !txt.contains("﴿")) {
                        "﴿${txt.trim()}﴾"
                    } else {
                        txt.trim()
                    }
                    wordsByLine.getOrPut(ln) { mutableListOf() }.add(
                        MadinahLineWord(
                            text = cleanTok,
                            surahNumber = surahNum,
                            ayahNumber = ayahNum,
                            isAyahEnd = isEnd
                        )
                    )
                }
            }

            val dirByNum = repository.getSurahDirectory().associateBy { it.number }
            val lineSlots = linkedMapOf<Int, MadinahPageLine>()
            for ((surahNum, firstWordLine) in surahStarts) {
                val meta = dirByNum[surahNum]
                val sName = meta?.nameAr ?: "سورة $surahNum"
                val revType = meta?.revelationTypeAr ?: "مكية"
                if (surahNum != 1 && surahNum != 9 && firstWordLine >= 3) {
                    lineSlots[firstWordLine - 2] = MadinahPageLine(
                        lineNumber = firstWordLine - 2,
                        kind = MadinahLineKind.SURAH_HEADER,
                        surahNameAr = sName,
                        revelationTypeAr = revType,
                        surahNumber = surahNum
                    )
                    lineSlots[firstWordLine - 1] = MadinahPageLine(
                        lineNumber = firstWordLine - 1,
                        kind = MadinahLineKind.BISMILLAH,
                        surahNumber = surahNum
                    )
                } else if (firstWordLine >= 2) {
                    lineSlots[firstWordLine - 1] = MadinahPageLine(
                        lineNumber = firstWordLine - 1,
                        kind = MadinahLineKind.SURAH_HEADER,
                        surahNameAr = sName,
                        revelationTypeAr = revType,
                        surahNumber = surahNum
                    )
                }
            }

            val lines = (1..15).map { lineNum ->
                val lineWords = wordsByLine[lineNum]
                when {
                    !lineWords.isNullOrEmpty() -> MadinahPageLine(
                        lineNumber = lineNum,
                        kind = MadinahLineKind.WORDS,
                        words = lineWords
                    )
                    lineSlots.containsKey(lineNum) -> lineSlots[lineNum]!!
                    else -> MadinahPageLine(
                        lineNumber = lineNum,
                        kind = MadinahLineKind.EMPTY
                    )
                }
            }.toMutableList()
            while (lines.isNotEmpty() && lines.last().kind == MadinahLineKind.EMPTY) {
                lines.removeAt(lines.lastIndex)
            }
            madinahLinesCache[safePage] = lines
            lines
        }.getOrNull()
    }

    private fun stripLeadingBismillahTajweed(surahNumber: Int, numberInSurah: Int, rawTajweed: String): String {
        if (surahNumber == 1 || surahNumber == 9 || numberInSurah != 1) return rawTajweed
        val tokens = rawTajweed.trim().split(Regex("\\s+"))
        if (tokens.size <= 4) return rawTajweed
        val headPlain = stripTajweedTags(tokens.take(4).joinToString(" "))
            .replace(Regex("[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06EDـ]"), "")
            .replace(Regex("[\u0671\u0622\u0623\u0625]"), "ا")
            .trim()
        return if (Regex("^بسم\\s+الله\\s+الرحمن\\s+الرحيم").containsMatchIn(headPlain)) {
            tokens.drop(4).joinToString(" ").trim().ifEmpty { rawTajweed }
        } else {
            rawTajweed
        }
    }

    private fun fetchRiwayahChapter(slug: String, surahNumber: Int): Map<Int, String>? {
        val cacheKey = "${slug}_$surahNumber"
        riwayahChapterCache[cacheKey]?.let { return it }
        val body = fetchStringUrl(
            "https://cdn.jsdelivr.net/gh/fawazahmed0/quran-api@1/editions/$slug/$surahNumber.json"
        ) ?: return null
        return runCatching {
            val root = json.parseToJsonElement(body).jsonObject
            val chapter = root["chapter"]?.jsonArray ?: return@runCatching null
            val map = linkedMapOf<Int, String>()
            for (item in chapter) {
                val obj = item.jsonObject
                val vNum = obj["verse"]?.jsonPrimitive?.intOrNull ?: continue
                val txt = obj["text"]?.jsonPrimitive?.contentOrNull ?: continue
                map[vNum] = txt
            }
            if (map.isNotEmpty()) {
                riwayahChapterCache[cacheKey] = map
            }
            map
        }.getOrNull()
    }

    suspend fun getPageForEdition(pageNumber: Int, edition: MushafEdition): MushafPageData = withContext(Dispatchers.IO) {
        val safePage = pageNumber.coerceIn(1, 604)
        val cacheKey = "${edition.id}_$safePage"
        editionPagesCache[cacheKey]?.let { return@withContext it }

        var basePage = getPage(safePage)
        if (basePage.ayahs.isEmpty()) {
            basePage = fetchOnlineUthmaniPage(safePage) ?: basePage
        }

        if (edition == MushafEdition.MADINAH_SCANNED || edition == MushafEdition.MADINAH_DIGITAL) {
            if (basePage.ayahs.isNotEmpty()) {
                editionPagesCache[cacheKey] = basePage
            }
            return@withContext basePage
        }

        if (edition == MushafEdition.TAJWEED_COLORED) {
            val body = fetchStringUrl("https://api.alquran.cloud/v1/page/$safePage/quran-tajweed")
            if (body != null) {
                val tajweedPage = runCatching {
                    val root = json.parseToJsonElement(body).jsonObject
                    val dataObj = root["data"]?.jsonObject ?: return@runCatching null
                    val ayahsArr = dataObj["ayahs"]?.jsonArray ?: return@runCatching null
                    val mapped = ayahsArr.mapNotNull { elem ->
                        val obj = elem.jsonObject
                        val surahObj = obj["surah"]?.jsonObject ?: return@mapNotNull null
                        val surahNum = surahObj["number"]?.jsonPrimitive?.intOrNull ?: return@mapNotNull null
                        val surahNameRaw = surahObj["name"]?.jsonPrimitive?.contentOrNull ?: ""
                        val cleanName = surahNameRaw.removePrefix("سُورَةُ ").removePrefix("سورة ").trim()
                        val revType = surahObj["revelationType"]?.jsonPrimitive?.contentOrNull ?: "Meccan"
                        val revAr = if (revType.equals("Medinan", ignoreCase = true)) "مدنية" else "مكية"
                        val numberInSurah = obj["numberInSurah"]?.jsonPrimitive?.intOrNull ?: return@mapNotNull null
                        val rawTajweed = obj["text"]?.jsonPrimitive?.contentOrNull ?: ""
                        val cleanTajweed = stripLeadingBismillahTajweed(surahNum, numberInSurah, rawTajweed)
                        val plainClean = stripLeadingBismillah(
                            surahNum,
                            numberInSurah,
                            stripTajweedTags(cleanTajweed)
                        )
                        val juz = obj["juz"]?.jsonPrimitive?.intOrNull ?: 1
                        val hizbQuarter = obj["hizbQuarter"]?.jsonPrimitive?.intOrNull ?: 1
                        MushafPageAyah(
                            surahNumber = surahNum,
                            surahNameAr = cleanName,
                            revelationTypeAr = revAr,
                            numberInSurah = numberInSurah,
                            textUthmani = plainClean,
                            page = safePage,
                            juz = juz,
                            hizbQuarter = hizbQuarter,
                            textTajweed = cleanTajweed
                        )
                    }
                    if (mapped.isEmpty()) return@runCatching null
                    val first = mapped.first()
                    MushafPageData(
                        pageNumber = safePage,
                        juz = first.juz,
                        hizb = ((first.hizbQuarter - 1) / 4) + 1,
                        primarySurahNumber = first.surahNumber,
                        primarySurahNameAr = first.surahNameAr,
                        ayahs = mapped
                    )
                }.getOrNull()
                if (tajweedPage != null) {
                    editionPagesCache[cacheKey] = tajweedPage
                    return@withContext tajweedPage
                }
            }
            return@withContext basePage
        }

        val slug = when (edition) {
            MushafEdition.WARSH -> "ara-quranwarsh"
            MushafEdition.QALUN -> "ara-quranqaloon"
            MushafEdition.SHUBAH -> "ara-quranshouba"
            MushafEdition.DURI -> "ara-qurandoori"
            MushafEdition.SOOSI -> "ara-quransoosi"
            MushafEdition.BAZZI -> "ara-quranbazzi"
            MushafEdition.QUNBUL -> "ara-quranqumbul"
            else -> "ara-quranuthmanihaf"
        }
        if (basePage.ayahs.isNotEmpty()) {
            val surahNumbers = basePage.ayahs.map { it.surahNumber }.distinct()
            val chaptersMap = mutableMapOf<Int, Map<Int, String>>()
            for (sNum in surahNumbers) {
                fetchRiwayahChapter(slug, sNum)?.let { chaptersMap[sNum] = it }
            }
            if (chaptersMap.isNotEmpty()) {
                val updatedAyahs = basePage.ayahs.map { ayah ->
                    val riwayahText = chaptersMap[ayah.surahNumber]?.get(ayah.numberInSurah)
                    if (!riwayahText.isNullOrBlank()) {
                        ayah.copy(
                            textUthmani = stripLeadingBismillah(ayah.surahNumber, ayah.numberInSurah, riwayahText)
                        )
                    } else {
                        ayah
                    }
                }
                val result = basePage.copy(ayahs = updatedAyahs)
                editionPagesCache[cacheKey] = result
                return@withContext result
            }
        }

        return@withContext basePage
    }

    fun getPage(pageNumber: Int): MushafPageData {
        val safePage = pageNumber.coerceIn(1, 604)
        cachedPagesMap[safePage]?.let { return it }
        onlineUthmaniPageCache[safePage]?.let { return it }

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

    fun findPageForAyahSync(surahNumber: Int, ayahNumber: Int): Int? {
        val startPage = repository.getSurahStartPage(surahNumber).coerceIn(1, 604)
        if (cachedPagesMap.isNotEmpty()) {
            for (p in startPage..604) {
                val pageData = cachedPagesMap[p] ?: continue
                if (pageData.ayahs.any { it.surahNumber == surahNumber && it.numberInSurah == ayahNumber }) {
                    return p
                }
                if (pageData.ayahs.isNotEmpty() && pageData.ayahs.first().surahNumber > surahNumber) {
                    break
                }
            }
        }
        cachedSurahsMap[surahNumber]
            ?.firstOrNull { it.numberInSurah == ayahNumber }
            ?.page
            ?.takeIf { it in 1..604 }
            ?.let { return it }

        for (p in startPage..604) {
            val cachedOnline = onlineUthmaniPageCache[p] ?: continue
            if (cachedOnline.ayahs.any { it.surahNumber == surahNumber && it.numberInSurah == ayahNumber }) {
                return p
            }
        }
        repository.getSurahs()
            .firstOrNull { it.number == surahNumber }
            ?.ayahs
            ?.firstOrNull { it.numberInSurah == ayahNumber }
            ?.page
            ?.takeIf { it in 1..604 }
            ?.let { return it }

        return null
    }

    suspend fun findPageForAyah(surahNumber: Int, ayahNumber: Int): Int {
        findPageForAyahSync(surahNumber, ayahNumber)?.let { return it }
        val ayahs = getSurahAyahs(surahNumber)
        return ayahs.firstOrNull { it.numberInSurah == ayahNumber }
            ?.page
            ?.takeIf { it in 1..604 }
            ?: repository.getSurahStartPage(surahNumber).coerceIn(1, 604)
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
