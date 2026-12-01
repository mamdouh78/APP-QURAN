package com.rafiq.quran.data.offline

import android.content.Context
import com.rafiq.quran.data.model.TafsirBook
import com.rafiq.quran.data.repository.QuranRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton

data class TafsirDownloadState(
    val downloadedBookIds: Set<String> = emptySet(),
    val bookSizesMb: Map<String, Double> = emptyMap(),
    val downloadingBookId: String? = null,
    val progressPercent: Int = 0,
    val errorMessage: String? = null
)

@Singleton
class TafsirDownloadManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: QuranRepository
) {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val booksDir: File
        get() = File(context.filesDir, "tafsir_books").apply { if (!exists()) mkdirs() }

    private val surahCacheDir: File
        get() = File(context.filesDir, "tafsir_cache").apply { if (!exists()) mkdirs() }

    // key = "${bookId}_${surah}_${ayah}" -> tafsir text
    private val memoryCache = ConcurrentHashMap<String, String>()
    private val loadedBookIds = ConcurrentHashMap.newKeySet<String>()
    private val loadedSurahKeys = ConcurrentHashMap.newKeySet<String>()

    private val _state = MutableStateFlow(TafsirDownloadState())
    val state: StateFlow<TafsirDownloadState> = _state.asStateFlow()

    init {
        refreshDownloadedBooksIndex()
    }

    private fun bookFile(bookId: String): File = File(booksDir, "$bookId.json")
    private fun surahCacheFile(bookId: String, surahNumber: Int): File =
        File(surahCacheDir, "${bookId}_$surahNumber.json")

    private fun refreshDownloadedBooksIndex() {
        val books = repository.getTafsirBooks()
        val ids = mutableSetOf<String>()
        val sizes = mutableMapOf<String, Double>()
        for (book in books) {
            val f = bookFile(book.id)
            if (f.exists() && f.length() > 50_000L) {
                ids.add(book.id)
                sizes[book.id] = f.length() / (1024.0 * 1024.0)
            }
        }
        _state.value = _state.value.copy(
            downloadedBookIds = ids,
            bookSizesMb = sizes
        )
    }

    private fun ensureBookLoadedInMemory(bookId: String) {
        if (loadedBookIds.contains(bookId)) return
        val file = bookFile(bookId)
        if (!file.exists() || file.length() < 50_000L) return
        runCatching {
            val root = JSONObject(file.readText())
            val keys = root.keys()
            while (keys.hasNext()) {
                val surahAyah = keys.next() // e.g. "2_255"
                val text = root.optString(surahAyah, "").trim()
                if (text.isNotEmpty()) {
                    memoryCache["${bookId}_$surahAyah"] = text
                }
            }
            loadedBookIds.add(bookId)
        }
    }

    private fun ensureSurahCacheLoadedInMemory(bookId: String, surahNumber: Int) {
        val sKey = "${bookId}_$surahNumber"
        if (loadedSurahKeys.contains(sKey)) return
        val file = surahCacheFile(bookId, surahNumber)
        if (!file.exists() || file.length() < 10L) return
        runCatching {
            val root = JSONObject(file.readText())
            val keys = root.keys()
            while (keys.hasNext()) {
                val ayahKey = keys.next()
                val text = root.optString(ayahKey, "").trim()
                if (text.isNotEmpty()) {
                    memoryCache["${bookId}_${surahNumber}_$ayahKey"] = text
                }
            }
            loadedSurahKeys.add(sKey)
        }
    }

    fun getCachedTafsirText(surahNumber: Int, ayahNumber: Int, bookId: String): String? {
        val key = "${bookId}_${surahNumber}_$ayahNumber"
        memoryCache[key]?.let { return it }

        ensureBookLoadedInMemory(bookId)
        memoryCache[key]?.let { return it }

        ensureSurahCacheLoadedInMemory(bookId, surahNumber)
        memoryCache[key]?.let { return it }

        return null
    }

    suspend fun fetchAyahTafsir(
        surahNumber: Int,
        ayahNumber: Int,
        bookId: String
    ): Result<String> = withContext(Dispatchers.IO) {
        getCachedTafsirText(surahNumber, ayahNumber, bookId)?.let {
            return@withContext Result.success(it)
        }

        val book = repository.getTafsirBooks().firstOrNull { it.id == bookId }
            ?: repository.getTafsirBooks().first()

        // ١. محاولة جلب السورة كاملة من CDN (أسرع وتخزن جميع آيات السورة محلياً)
        val slugCandidates = buildList {
            if (book.cdnSlug.isNotBlank()) add(book.cdnSlug)
            if (book.fallbackCdnSlug.isNotBlank()) add(book.fallbackCdnSlug)
        }
        for (slug in slugCandidates) {
            val surahMap = fetchSurahFromCdn(slug, surahNumber)
            if (surahMap.isNotEmpty()) {
                persistSurahMapToCache(book.id, surahNumber, surahMap)
                surahMap[ayahNumber]?.let { return@withContext Result.success(it) }
            }
        }

        // ٢. محاولة جلب الآية منفردة من CDN
        for (slug in slugCandidates) {
            val single = fetchSingleAyahFromCdn(slug, surahNumber, ayahNumber)
            if (!single.isNullOrBlank()) {
                memoryCache["${book.id}_${surahNumber}_$ayahNumber"] = single
                return@withContext Result.success(single)
            }
        }

        // ٣. محاولة الجلب من api.alquran.cloud
        book.alquranEdition?.let { edition ->
            val surahMap = fetchSurahFromAlQuranCloud(edition, surahNumber)
            if (surahMap.isNotEmpty()) {
                persistSurahMapToCache(book.id, surahNumber, surahMap)
                surahMap[ayahNumber]?.let { return@withContext Result.success(it) }
            }
            val single = fetchSingleAyahFromAlQuranCloud(edition, surahNumber, ayahNumber)
            if (!single.isNullOrBlank()) {
                memoryCache["${book.id}_${surahNumber}_$ayahNumber"] = single
                return@withContext Result.success(single)
            }
        }

        // ٤. التحقق من النصوص المدمجة في حال عدم توفر إنترنت
        repository.getBuiltInTafsirEntry(surahNumber, ayahNumber, bookId)?.let {
            return@withContext Result.success(it)
        }

        Result.failure(
            IllegalStateException(
                "تعذر تحميل التفسير حالياً. تأكد من اتصالك بالإنترنت أو حمّل كتاب (${book.titleAr}) من الإعدادات للعمل بدون نت."
            )
        )
    }

    suspend fun downloadFullBook(bookId: String): Boolean = withContext(Dispatchers.IO) {
        if (_state.value.downloadingBookId != null) return@withContext false
        val book = repository.getTafsirBooks().firstOrNull { it.id == bookId }
            ?: return@withContext false

        _state.value = _state.value.copy(
            downloadingBookId = book.id,
            progressPercent = 5,
            errorMessage = null
        )

        return@withContext try {
            val allVerses = ConcurrentHashMap<String, String>()

            // أ) إذا كان الكتاب متاحاً كملف واحد عبر api.alquran.cloud
            var fetchedWholeBook = false
            val edition = book.alquranEdition
            if (!edition.isNullOrBlank()) {
                runCatching {
                    val req = Request.Builder()
                        .url("https://api.alquran.cloud/v1/quran/$edition")
                        .build()
                    httpClient.newCall(req).execute().use { res ->
                        if (res.isSuccessful) {
                            val body = res.body?.string().orEmpty()
                            if (body.isNotBlank()) {
                                val root = JSONObject(body)
                                val surahs = root.optJSONObject("data")?.optJSONArray("surahs")
                                if (surahs != null && surahs.length() > 0) {
                                    _state.value = _state.value.copy(progressPercent = 55)
                                    for (i in 0 until surahs.length()) {
                                        val surahObj = surahs.optJSONObject(i) ?: continue
                                        val sNum = surahObj.optInt("number", 0)
                                        val ayahs = surahObj.optJSONArray("ayahs") ?: continue
                                        for (j in 0 until ayahs.length()) {
                                            val ayahObj = ayahs.optJSONObject(j) ?: continue
                                            val aNum = ayahObj.optInt("numberInSurah", 0)
                                            val text = cleanTafsirText(ayahObj.optString("text", ""))
                                            if (sNum > 0 && aNum > 0 && text.isNotEmpty()) {
                                                val k = "${sNum}_$aNum"
                                                allVerses[k] = text
                                            }
                                        }
                                    }
                                    if (allVerses.size >= 5000) {
                                        fetchedWholeBook = true
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ب) تنزيل جميع السور الـ 114 من CDN بالتوازي (مثال: السعدي وابن كثير)
            if (!fetchedWholeBook) {
                val slug = book.cdnSlug.ifBlank { book.fallbackCdnSlug }
                val completedCount = AtomicInteger(0)
                val semaphore = Semaphore(6)
                coroutineScope {
                    (1..114).map { surahNum ->
                        async {
                            semaphore.withPermit {
                                var map = fetchSurahFromCdn(slug, surahNum)
                                if (map.isEmpty() && book.fallbackCdnSlug.isNotBlank()) {
                                    map = fetchSurahFromCdn(book.fallbackCdnSlug, surahNum)
                                }
                                map.forEach { (ayahNum, text) ->
                                    allVerses["${surahNum}_$ayahNum"] = text
                                }
                                val done = completedCount.incrementAndGet()
                                val pct = 10 + ((done * 80) / 114)
                                _state.value = _state.value.copy(progressPercent = pct.coerceIn(10, 90))
                            }
                        }
                    }.awaitAll()
                }
            }

            if (allVerses.size < 1000) {
                throw IllegalStateException("البيانات المحملة غير مكتملة، يرجى المحاولة لاحقاً")
            }

            _state.value = _state.value.copy(progressPercent = 93)
            val jsonOut = JSONObject()
            allVerses.forEach { (k, v) ->
                jsonOut.put(k, v)
                memoryCache["${book.id}_$k"] = v
            }
            bookFile(book.id).writeText(jsonOut.toString())
            loadedBookIds.add(book.id)

            _state.value = _state.value.copy(
                downloadingBookId = null,
                progressPercent = 100,
                errorMessage = null
            )
            refreshDownloadedBooksIndex()
            true
        } catch (e: Exception) {
            _state.value = _state.value.copy(
                downloadingBookId = null,
                progressPercent = 0,
                errorMessage = e.message ?: "تعذر تنزيل كتاب التفسير"
            )
            false
        }
    }

    fun deleteBook(bookId: String) {
        val file = bookFile(bookId)
        if (file.exists()) file.delete()
        loadedBookIds.remove(bookId)
        memoryCache.keys.filter { it.startsWith("${bookId}_") }.forEach { memoryCache.remove(it) }
        surahCacheDir.listFiles()?.filter { it.name.startsWith("${bookId}_") }?.forEach { it.delete() }
        loadedSurahKeys.removeAll { it.startsWith("${bookId}_") }
        refreshDownloadedBooksIndex()
    }

    fun clearAllTafsirs() {
        booksDir.listFiles()?.forEach { it.delete() }
        surahCacheDir.listFiles()?.forEach { it.delete() }
        memoryCache.clear()
        loadedBookIds.clear()
        loadedSurahKeys.clear()
        refreshDownloadedBooksIndex()
    }

    fun totalDownloadedSizeBytes(): Long {
        val booksBytes = booksDir.listFiles()?.sumOf { it.length() } ?: 0L
        val cacheBytes = surahCacheDir.listFiles()?.sumOf { it.length() } ?: 0L
        return booksBytes + cacheBytes
    }

    private fun persistSurahMapToCache(
        bookId: String,
        surahNumber: Int,
        surahMap: Map<Int, String>
    ) {
        if (surahMap.isEmpty()) return
        val jsonOut = JSONObject()
        surahMap.forEach { (ayahNum, text) ->
            memoryCache["${bookId}_${surahNumber}_$ayahNum"] = text
            jsonOut.put(ayahNum.toString(), text)
        }
        runCatching {
            surahCacheFile(bookId, surahNumber).writeText(jsonOut.toString())
            loadedSurahKeys.add("${bookId}_$surahNumber")
        }
    }

    private fun fetchSurahFromCdn(slug: String, surahNumber: Int): Map<Int, String> {
        if (slug.isBlank()) return emptyMap()
        return runCatching {
            val req = Request.Builder()
                .url("https://cdn.jsdelivr.net/gh/spa5k/tafsir_api@main/tafsir/$slug/$surahNumber.json")
                .build()
            httpClient.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return@runCatching emptyMap()
                val body = res.body?.string().orEmpty()
                if (body.isBlank()) return@runCatching emptyMap()

                val trimmed = body.trim()
                val result = linkedMapOf<Int, String>()
                if (trimmed.startsWith("[")) {
                    val arr = JSONArray(trimmed)
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val ayahNum = obj.optInt("ayah", 0)
                        val text = cleanTafsirText(obj.optString("text", ""))
                        if (ayahNum > 0 && text.isNotEmpty()) {
                            result[ayahNum] = text
                        }
                    }
                } else if (trimmed.startsWith("{")) {
                    val obj = JSONObject(trimmed)
                    val arr = obj.optJSONArray("ayahs")
                    if (arr != null) {
                        for (i in 0 until arr.length()) {
                            val item = arr.optJSONObject(i) ?: continue
                            val ayahNum = item.optInt("ayah", item.optInt("numberInSurah", 0))
                            val text = cleanTafsirText(item.optString("text", ""))
                            if (ayahNum > 0 && text.isNotEmpty()) {
                                result[ayahNum] = text
                            }
                        }
                    }
                }
                result
            }
        }.getOrDefault(emptyMap())
    }

    private fun fetchSingleAyahFromCdn(slug: String, surahNumber: Int, ayahNumber: Int): String? {
        if (slug.isBlank()) return null
        return runCatching {
            val req = Request.Builder()
                .url("https://cdn.jsdelivr.net/gh/spa5k/tafsir_api@main/tafsir/$slug/$surahNumber/$ayahNumber.json")
                .build()
            httpClient.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return@runCatching null
                val body = res.body?.string().orEmpty()
                if (body.isBlank()) return@runCatching null
                val obj = JSONObject(body)
                cleanTafsirText(obj.optString("text", "")).ifBlank { null }
            }
        }.getOrNull()
    }

    private fun fetchSurahFromAlQuranCloud(edition: String, surahNumber: Int): Map<Int, String> {
        return runCatching {
            val req = Request.Builder()
                .url("https://api.alquran.cloud/v1/surah/$surahNumber/$edition")
                .build()
            httpClient.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return@runCatching emptyMap()
                val body = res.body?.string().orEmpty()
                if (body.isBlank()) return@runCatching emptyMap()
                val arr = JSONObject(body).optJSONObject("data")?.optJSONArray("ayahs")
                    ?: return@runCatching emptyMap()
                val result = linkedMapOf<Int, String>()
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val ayahNum = obj.optInt("numberInSurah", 0)
                    val text = cleanTafsirText(obj.optString("text", ""))
                    if (ayahNum > 0 && text.isNotEmpty()) {
                        result[ayahNum] = text
                    }
                }
                result
            }
        }.getOrDefault(emptyMap())
    }

    private fun fetchSingleAyahFromAlQuranCloud(
        edition: String,
        surahNumber: Int,
        ayahNumber: Int
    ): String? {
        return runCatching {
            val req = Request.Builder()
                .url("https://api.alquran.cloud/v1/ayah/$surahNumber:$ayahNumber/$edition")
                .build()
            httpClient.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return@runCatching null
                val body = res.body?.string().orEmpty()
                if (body.isBlank()) return@runCatching null
                val text = JSONObject(body).optJSONObject("data")?.optString("text", "").orEmpty()
                cleanTafsirText(text).ifBlank { null }
            }
        }.getOrNull()
    }

    private fun cleanTafsirText(raw: String): String {
        return raw
            .replace(Regex("<[^>]+>"), " ")
            .replace("&nbsp;", " ")
            .replace("&quot;", "\"")
            .replace(Regex("[ \\t]+"), " ")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()
    }

    fun getAvailableBooks(): List<TafsirBook> = repository.getTafsirBooks()
}
