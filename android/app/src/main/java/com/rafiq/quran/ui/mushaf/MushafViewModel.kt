package com.rafiq.quran.ui.mushaf

import android.content.ComponentName
import android.content.Context
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.rafiq.quran.audio.QuranAudioService
import com.rafiq.quran.data.db.BookmarkDao
import com.rafiq.quran.data.db.MushafBookmarkEntity
import com.rafiq.quran.adhkar.AdhkarReminderScheduler
import com.rafiq.quran.data.model.AdhkarReminderConfig
import com.rafiq.quran.data.model.AppThemeMode
import com.rafiq.quran.data.model.Ayah
import com.rafiq.quran.data.model.AyahTafsir
import com.rafiq.quran.data.model.DownloadedSurahFile
import com.rafiq.quran.data.model.FavoriteAyah
import com.rafiq.quran.data.model.KhatmahDailySummary
import com.rafiq.quran.data.model.KhatmahPlan
import com.rafiq.quran.data.model.MadinahPageLine
import com.rafiq.quran.data.model.MushafDownloadState
import com.rafiq.quran.data.model.MushafEdition
import com.rafiq.quran.data.model.MushafPageAyah
import com.rafiq.quran.data.model.MushafPageData
import com.rafiq.quran.data.model.Qari
import com.rafiq.quran.data.model.QuranFontChoice
import com.rafiq.quran.data.model.Riwayah
import com.rafiq.quran.data.model.SurahDirectoryItem
import com.rafiq.quran.data.model.TafsirBook
import com.rafiq.quran.data.model.UserPreferences
import com.rafiq.quran.data.offline.BatchDownloadProgress
import com.rafiq.quran.data.offline.DownloadOutcome
import com.rafiq.quran.data.offline.MushafDownloadManager
import com.rafiq.quran.data.offline.OfflineAudioManager
import com.rafiq.quran.data.offline.TafsirDownloadManager
import com.rafiq.quran.data.offline.TafsirDownloadState
import com.rafiq.quran.data.preferences.AppPreferencesDataStore
import com.rafiq.quran.data.repository.QuranRepository
import com.rafiq.quran.khatmah.KhatmahReminderScheduler
import com.rafiq.quran.sensors.AmbientLightMonitor
import com.rafiq.quran.sensors.AmbientLightReading
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class ScrollToPageRequest(
    val pageNumber: Int,
    val requestId: Long = System.nanoTime()
)

data class PageSurahPlayOption(
    val surahNumber: Int,
    val surahNameAr: String,
    val firstAyahOnPage: Int,
    val lastAyahOnPage: Int,
    val totalAyahsInSurah: Int
)

enum class RepeatMode {
    OFF,
    REPEAT_AYAH,
    REPEAT_SURAH
}

data class RepeatConfig(
    val isAutoPlayNextEnabled: Boolean = true,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val repeatSurahNumber: Int? = null,
    val repeatStartAyah: Int = 1,
    val repeatEndAyah: Int = 5,
    val repeatToSurahNumber: Int? = null,
    val repeatCountTarget: Int = 1,
    val currentRepeatCount: Int = 0,
    val repeatEachAyahCount: Int = 1,
    val playbackSpeed: Float = 1.0f,
    val playSelectedOnly: Boolean = false,
    val continueAfterRepeat: Boolean = true
)

data class MushafUiState(
    val currentPage: Int = 1,
    val totalPages: Int = 604,
    val currentSurahAyahCount: Int = 7,
    val surahDirectory: List<SurahDirectoryItem> = emptyList(),
    val lastReadSurahNameAr: String = "الفاتحة",
    val scrollToPageRequest: ScrollToPageRequest? = null,
    val mushafDownloadState: MushafDownloadState = MushafDownloadState(),
    val qaris: List<Qari> = emptyList(),
    val selectedRiwayahFilter: Riwayah? = null,
    val qariSearchQuery: String = "",
    val selectedQari: Qari? = null,
    val tafsirBooks: List<TafsirBook> = emptyList(),
    val activeTafsir: AyahTafsir? = null,
    val isTafsirLoading: Boolean = false,
    val tafsirError: String? = null,
    val tafsirDownloadState: TafsirDownloadState = TafsirDownloadState(),
    val favoriteTafsirs: Map<String, AyahTafsir> = emptyMap(),
    val selectedAyahForSheet: MushafPageAyah? = null,
    val isFullScreen: Boolean = false,
    val zoomScale: Float = 1.0f,
    val isPlaying: Boolean = false,
    val playingSurahNumber: Int? = null,
    val playingAyahNumber: Int? = null,
    val playingSurahNameAr: String? = null,
    val bringPlayingAyahIntoViewTick: Int = 0,
    val multiSurahPlayOptions: List<PageSurahPlayOption> = emptyList(),
    val currentPageSurahName: String = "الفاتحة",
    val isCurrentSurahCached: Boolean = false,
    val statusMessage: String? = null,
    val downloadedFiles: List<DownloadedSurahFile> = emptyList(),
    val activeDownloads: Set<String> = emptySet(),
    val batchDownloadProgress: BatchDownloadProgress? = null,
    val preferences: UserPreferences = AppPreferencesDataStore.DEFAULT_PREFERENCES,
    val repeatConfig: RepeatConfig = RepeatConfig(),
    val isAutoNightActive: Boolean = false,
    val ambientLux: Float = 150f,
    val khatmahPlan: KhatmahPlan = KhatmahPlan(),
    val khatmahSummary: KhatmahDailySummary = KhatmahDailySummary(),
    val bookmarks: List<MushafBookmarkEntity> = emptyList(),
    val latestBookmark: MushafBookmarkEntity? = null,
    val isCurrentPageBookmarked: Boolean = false,
    val bookmarkedAyahKeys: Set<Pair<Int, Int>> = emptySet(),
    val sleepTimerRemainingSeconds: Int = 0
) {
    val isAutoPlayNextEnabled: Boolean get() = repeatConfig.isAutoPlayNextEnabled
    val repeatMode: RepeatMode get() = repeatConfig.repeatMode
    val repeatStartAyah: Int get() = repeatConfig.repeatStartAyah
    val repeatEndAyah: Int get() = repeatConfig.repeatEndAyah
    val repeatToSurahNumber: Int? get() = repeatConfig.repeatToSurahNumber
    val repeatCountTarget: Int get() = repeatConfig.repeatCountTarget
    val currentRepeatCount: Int get() = repeatConfig.currentRepeatCount
    val repeatEachAyahCount: Int get() = repeatConfig.repeatEachAyahCount
    val playbackSpeed: Float get() = repeatConfig.playbackSpeed
    val playSelectedOnly: Boolean get() = repeatConfig.playSelectedOnly
    val continueAfterRepeat: Boolean get() = repeatConfig.continueAfterRepeat
}

@HiltViewModel
class MushafViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: QuranRepository,
    private val preferencesDataStore: AppPreferencesDataStore,
    private val offlineAudioManager: OfflineAudioManager,
    private val mushafDownloadManager: MushafDownloadManager,
    private val tafsirDownloadManager: TafsirDownloadManager,
    private val ambientLightMonitor: AmbientLightMonitor,
    private val khatmahReminderScheduler: KhatmahReminderScheduler,
    private val adhkarReminderScheduler: AdhkarReminderScheduler,
    private val bookmarkDao: BookmarkDao
) : ViewModel() {

    private val _currentPage = MutableStateFlow(1)
    private val _isFullScreen = MutableStateFlow(true)
    private val _zoomScale = MutableStateFlow(1.0f)
    private val _isPlaying = MutableStateFlow(false)
    private val _playingAyahTarget = MutableStateFlow<Pair<Int, Int>?>(null)
    private val _multiSurahPlayOptions = MutableStateFlow<List<PageSurahPlayOption>>(emptyList())
    private val _bringPlayingAyahIntoViewTick = MutableStateFlow(0)
    private val _sleepTimerRemainingSeconds = MutableStateFlow(0)
    private var sleepTimerJob: Job? = null
    private var bismillahPauseJob: Job? = null
    private var lastTransitionMediaId: String? = null
    private var sessionPlayedIstiadhah = false
    private val _selectedAyah = MutableStateFlow<MushafPageAyah?>(null)
    private val _loadedTafsir = MutableStateFlow<AyahTafsir?>(null)
    private val _isTafsirLoading = MutableStateFlow(false)
    private val _tafsirError = MutableStateFlow<String?>(null)
    private val _favoriteTafsirs = MutableStateFlow<Map<String, AyahTafsir>>(emptyMap())
    private var tafsirLoadJob: Job? = null
    private val _statusMessage = MutableStateFlow<String?>(null)
    private val _scrollRequest = MutableStateFlow<ScrollToPageRequest?>(null)
    private val _riwayahFilter = MutableStateFlow<Riwayah?>(null)
    private val _qariQuery = MutableStateFlow("")
    private val _repeatConfig = MutableStateFlow(RepeatConfig())
    private var isPlayingContinuationTail = false
    private var playbackGenerationId = 0L
    private var endedHandledGenerationId = -1L
    private var activePlaybackSurah: Int? = null
    private var activePlaybackRange: Pair<Int, Int>? = null
    private var lastPlayUsedDataSaver = false
    private var retriedHighQualityForAyahKey: String? = null

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null

    private val allSurahDirectory = repository.getSurahDirectory()
    private val allQaris = repository.getQaris()
    private val allTafsirBooks = repository.getTafsirBooks()

    val adhkarReminderConfig: StateFlow<AdhkarReminderConfig> =
        preferencesDataStore.adhkarReminderFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = AdhkarReminderConfig()
        )

    val uiState: StateFlow<MushafUiState> = combine(
        _currentPage,
        _isFullScreen,
        _zoomScale,
        _isPlaying,
        _selectedAyah,
        _statusMessage,
        _scrollRequest,
        _riwayahFilter,
        _qariQuery,
        preferencesDataStore.userPreferencesFlow,
        offlineAudioManager.downloadedFiles,
        offlineAudioManager.activeDownloads,
        offlineAudioManager.batchProgress,
        mushafDownloadManager.downloadState,
        _repeatConfig,
        ambientLightMonitor.observeAmbientLux(),
        preferencesDataStore.khatmahPlanFlow,
        _playingAyahTarget,
        _loadedTafsir,
        _isTafsirLoading,
        _tafsirError,
        tafsirDownloadManager.state,
        _favoriteTafsirs,
        bookmarkDao.observeAllBookmarks(),
        _multiSurahPlayOptions,
        _bringPlayingAyahIntoViewTick,
        _sleepTimerRemainingSeconds
    ) { values ->
        val page = (values[0] as Int).coerceIn(1, 604)
        val fullScreen = values[1] as Boolean
        val zoom = values[2] as Float
        val playing = values[3] as Boolean
        val selectedAyah = values[4] as MushafPageAyah?
        val status = values[5] as String?
        val scrollReq = values[6] as ScrollToPageRequest?
        val riwayahFilter = values[7] as Riwayah?
        val qariQuery = values[8] as String
        val prefs = values[9] as UserPreferences
        @Suppress("UNCHECKED_CAST")
        val downloaded = values[10] as List<DownloadedSurahFile>
        @Suppress("UNCHECKED_CAST")
        val activeDl = values[11] as Set<String>
        val batchProgress = values[12] as BatchDownloadProgress?
        val mushafDlState = values[13] as MushafDownloadState
        val repeatCfg = values[14] as RepeatConfig
        val lightReading = values[15] as AmbientLightReading
        val khatmahPlan = values[16] as KhatmahPlan
        @Suppress("UNCHECKED_CAST")
        val playingAyahPair = values[17] as Pair<Int, Int>?
        val loadedTafsir = values[18] as AyahTafsir?
        val isTafsirLoading = values[19] as Boolean
        val tafsirError = values[20] as String?
        val tafsirDlState = values[21] as TafsirDownloadState
        @Suppress("UNCHECKED_CAST")
        val favoriteTafsirs = values[22] as Map<String, AyahTafsir>
        @Suppress("UNCHECKED_CAST")
        val bookmarks = values[23] as List<MushafBookmarkEntity>
        @Suppress("UNCHECKED_CAST")
        val multiSurahOptions = values[24] as List<PageSurahPlayOption>
        val bringIntoViewTick = values[25] as Int
        val sleepTimerSec = values[26] as Int

        val qari = allQaris.firstOrNull { it.id == prefs.selectedQariId } ?: allQaris.first()
        val filteredQaris = allQaris
            .filter { item ->
                val matchesRiwayah = riwayahFilter == null || item.riwayah == riwayahFilter
                val matchesQuery = qariQuery.isBlank() || item.nameAr.contains(qariQuery.trim())
                matchesRiwayah && matchesQuery
            }
            .sortedByDescending { it.id in prefs.favoriteQariIds }

        val pageData = mushafDownloadManager.getPage(page)
        val currentSurahEntry = allSurahDirectory.firstOrNull { it.number == pageData.primarySurahNumber }
        val maxAyahs = currentSurahEntry?.ayahCount ?: 7

        val lastReadSurah = allSurahDirectory.firstOrNull { it.number == prefs.lastReadSurah }
            ?: allSurahDirectory.first()

        val tafsir = selectedAyah?.let { ayah ->
            if (loadedTafsir != null &&
                loadedTafsir.surahNumber == ayah.surahNumber &&
                loadedTafsir.ayahNumber == ayah.numberInSurah &&
                loadedTafsir.bookId == prefs.selectedTafsirBookId
            ) {
                loadedTafsir
            } else {
                val cached = tafsirDownloadManager.getCachedTafsirText(
                    ayah.surahNumber,
                    ayah.numberInSurah,
                    prefs.selectedTafsirBookId
                )
                if (cached != null) {
                    AyahTafsir(
                        surahNumber = ayah.surahNumber,
                        ayahNumber = ayah.numberInSurah,
                        bookId = prefs.selectedTafsirBookId,
                        textAr = cached
                    )
                } else {
                    repository.getTafsirForAyah(
                        ayah.surahNumber,
                        ayah.numberInSurah,
                        prefs.selectedTafsirBookId
                    )
                }
            }
        }

        val autoNight = prefs.autoNightModeEnabled &&
            lightReading.hasSensor &&
            lightReading.lux <= prefs.autoNightLuxThreshold

        val khatmahSummary = KhatmahDailySummary.calculate(khatmahPlan, page)
        val latestBookmark = bookmarks.firstOrNull()
        val isCurrentPageBookmarked = bookmarks.any { it.pageNumber == page }
        val bookmarkedAyahKeys = bookmarks.mapNotNull { b ->
            b.ayahNumber?.let { ayahNum -> b.surahNumber to ayahNum }
        }.toSet()

        val playingSurahNameAr = playingAyahPair?.first?.let { sNum ->
            allSurahDirectory.firstOrNull { it.number == sNum }?.nameAr
        }

        MushafUiState(
            currentPage = page,
            totalPages = 604,
            currentSurahAyahCount = maxAyahs,
            surahDirectory = allSurahDirectory,
            lastReadSurahNameAr = lastReadSurah.nameAr,
            scrollToPageRequest = scrollReq,
            mushafDownloadState = mushafDlState,
            qaris = filteredQaris,
            selectedRiwayahFilter = riwayahFilter,
            qariSearchQuery = qariQuery,
            selectedQari = qari,
            tafsirBooks = allTafsirBooks,
            activeTafsir = tafsir,
            isTafsirLoading = isTafsirLoading,
            tafsirError = tafsirError,
            tafsirDownloadState = tafsirDlState,
            favoriteTafsirs = favoriteTafsirs,
            selectedAyahForSheet = selectedAyah,
            isFullScreen = fullScreen,
            zoomScale = zoom,
            isPlaying = playing,
            playingSurahNumber = playingAyahPair?.first,
            playingAyahNumber = playingAyahPair?.second,
            playingSurahNameAr = playingSurahNameAr,
            bringPlayingAyahIntoViewTick = bringIntoViewTick,
            multiSurahPlayOptions = multiSurahOptions,
            currentPageSurahName = pageData.primarySurahNameAr,
            isCurrentSurahCached = offlineAudioManager.isSurahCached(qari.id, pageData.primarySurahNumber),
            statusMessage = status,
            downloadedFiles = downloaded,
            activeDownloads = activeDl,
            batchDownloadProgress = batchProgress,
            preferences = prefs,
            repeatConfig = repeatCfg,
            isAutoNightActive = autoNight,
            ambientLux = lightReading.lux,
            khatmahPlan = khatmahPlan,
            khatmahSummary = khatmahSummary,
            bookmarks = bookmarks,
            latestBookmark = latestBookmark,
            isCurrentPageBookmarked = isCurrentPageBookmarked,
            bookmarkedAyahKeys = bookmarkedAyahKeys,
            sleepTimerRemainingSeconds = sleepTimerSec
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = MushafUiState(
            preferences = preferencesDataStore.getInitialPreferencesSync(),
            surahDirectory = allSurahDirectory,
            qaris = allQaris,
            selectedQari = allQaris.firstOrNull(),
            tafsirBooks = allTafsirBooks
        )
    )

    init {
        restoreLastSession()
        connectMediaController()
    }

    private var prefetchJob: Job? = null
    private var saveReadPositionJob: Job? = null

    fun getPageData(pageNumber: Int): MushafPageData {
        return mushafDownloadManager.getPage(pageNumber)
    }

    fun getCachedPageForEditionSync(pageNumber: Int, edition: MushafEdition): MushafPageData? {
        return mushafDownloadManager.getCachedPageForEditionSync(pageNumber, edition)
    }

    fun getCachedMadinahLinesSync(pageNumber: Int): List<MadinahPageLine>? {
        return mushafDownloadManager.getCachedMadinah15LinesSync(pageNumber)
    }

    fun prefetchAdjacentPages(
        pageNumber: Int,
        edition: MushafEdition = uiState.value.preferences.mushafEdition
    ) {
        val targets = listOf(pageNumber + 1, pageNumber + 2, pageNumber - 1, pageNumber - 2)
            .filter { it in 1..604 }
            .distinct()
        if (targets.isEmpty()) return
        prefetchJob?.cancel()
        prefetchJob = viewModelScope.launch {
            mushafDownloadManager.prefetchPagesForEdition(targets, edition)
        }
    }

    suspend fun loadPageDataForEdition(
        pageNumber: Int,
        edition: MushafEdition
    ): MushafPageData {
        return mushafDownloadManager.getPageForEdition(pageNumber, edition)
    }

    suspend fun loadMadinah15Lines(pageNumber: Int): List<MadinahPageLine>? {
        return mushafDownloadManager.getMadinah15LinePage(pageNumber)
    }

    private fun restoreLastSession() {
        viewModelScope.launch {
            val saved = preferencesDataStore.lastReadPositionFlow.first()
            val edition = preferencesDataStore.userPreferencesFlow.first().mushafEdition
            _currentPage.value = saved.pageNumber
            _isFullScreen.value = true
            prefetchAdjacentPages(saved.pageNumber, edition)
            if (saved.pageNumber > 1) {
                _scrollRequest.value = ScrollToPageRequest(pageNumber = saved.pageNumber)
            }
        }
    }

    private fun connectMediaController() {
        val token = SessionToken(context, ComponentName(context, QuranAudioService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        controllerFuture = future
        future.addListener({
            val controller = runCatching { future.get() }.getOrNull() ?: return@addListener
            mediaController = controller
            controller.volume = 1.0f
            controller.repeatMode = Player.REPEAT_MODE_OFF
            controller.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    _isPlaying.value = isPlaying
                    if (isPlaying) {
                        val rem = _sleepTimerRemainingSeconds.value
                        if (rem <= 0 || rem > 15) {
                            controller.volume = 1.0f
                        }
                        updateActiveAyahFromMediaItem(controller.currentMediaItem)
                    }
                }

                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    val prevId = lastTransitionMediaId
                    val nextId = mediaItem?.mediaId
                    lastTransitionMediaId = nextId
                    if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO &&
                        prevId != null &&
                        nextId != null &&
                        (prevId.contains("_bismillah_") || prevId.contains("_istiadhah_")) &&
                        !nextId.contains("_bismillah_") &&
                        !nextId.contains("_istiadhah_")
                    ) {
                        val pauseMs = if (prevId.contains("_bismillah_")) 400L else 350L
                        val gen = playbackGenerationId
                        bismillahPauseJob?.cancel()
                        controller.pause()
                        bismillahPauseJob = viewModelScope.launch {
                            delay(pauseMs)
                            if (playbackGenerationId == gen && mediaController === controller) {
                                controller.play()
                            }
                        }
                    }
                    updateActiveAyahFromMediaItem(mediaItem)
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) {
                        val gen = playbackGenerationId
                        if (gen <= 0L || endedHandledGenerationId == gen) return
                        if (controller.playbackState != Player.STATE_ENDED) return
                        endedHandledGenerationId = gen
                        handlePlaybackEnded(gen)
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    val mediaItem = controller.currentMediaItem ?: return
                    val mediaId = mediaItem.mediaId
                    if (mediaId.contains("_bismillah_") || mediaId.contains("_istiadhah_")) {
                        if (controller.hasNextMediaItem()) {
                            controller.seekToNextMediaItem()
                            controller.prepare()
                            controller.play()
                        }
                        return
                    }
                    val parts = mediaId.split("_")
                    val sNum = parts.getOrNull(parts.size - 2)?.toIntOrNull()
                    val aNum = parts.lastOrNull()?.toIntOrNull()
                    if (lastPlayUsedDataSaver && retriedHighQualityForAyahKey != mediaId) {
                        retriedHighQualityForAyahKey = mediaId
                        if (sNum != null && aNum != null && parts.size >= 3) {
                            val maxAyahs = allSurahDirectory.firstOrNull { it.number == sNum }?.ayahCount ?: aNum
                            val endAyah = if (_repeatConfig.value.repeatMode == RepeatMode.REPEAT_AYAH) {
                                _repeatConfig.value.repeatEndAyah.coerceIn(aNum, maxAyahs)
                            } else {
                                maxAyahs
                            }
                            playAyahRange(sNum, aNum, endAyah, forceHighQuality = true)
                            return
                        }
                    }
                    val qari = uiState.value.selectedQari
                    if (sNum != null && qari != null && offlineAudioManager.isSurahCached(qari.id, sNum)) {
                        playCachedSurahFile(qari, sNum, aNum ?: 1)
                    }
                }
            })
        }, ContextCompat.getMainExecutor(context))
    }

    private fun updateActiveAyahFromMediaItem(mediaItem: MediaItem?) {
        val parts = mediaItem?.mediaId?.split("_") ?: return
        val surahNum = parts.getOrNull(parts.size - 2)?.toIntOrNull()
        val ayahNum = parts.lastOrNull()?.toIntOrNull()
        if (surahNum != null && ayahNum != null) {
            // إذا كان المعرّف يحتوي سورة وآية (مثل qari_surah_ayah)
            val pair = if (parts.size >= 3) surahNum to ayahNum else ayahNum to 1
            _playingAyahTarget.value = pair
            val syncPage = mushafDownloadManager.findPageForAyahSync(pair.first, pair.second)
            if (syncPage != null) {
                if (syncPage != _currentPage.value) {
                    jumpToPage(syncPage)
                }
            } else {
                viewModelScope.launch {
                    val resolvedPage = mushafDownloadManager.findPageForAyah(pair.first, pair.second)
                    if (_playingAyahTarget.value == pair && resolvedPage != _currentPage.value) {
                        jumpToPage(resolvedPage)
                    }
                }
            }
        }
    }

    private fun findPageForAyah(surahNumber: Int, ayahNumber: Int): Int {
        return mushafDownloadManager.findPageForAyahSync(surahNumber, ayahNumber)
            ?: repository.getSurahStartPage(surahNumber).coerceIn(1, 604)
    }

    private fun handlePlaybackEnded(endedGenId: Long) {
        if (endedGenId != playbackGenerationId) return
        val state = uiState.value
        val cfg = state.repeatConfig
        val pageData = getPageData(state.currentPage)
        val currentSurah = activePlaybackSurah ?: pageData.primarySurahNumber
        val maxAyahs = allSurahDirectory.firstOrNull { it.number == currentSurah }?.ayahCount
            ?: state.currentSurahAyahCount

        if (isPlayingContinuationTail) {
            isPlayingContinuationTail = false
            activePlaybackRange = null
            if (cfg.isAutoPlayNextEnabled && currentSurah < 114) {
                val nextSurah = currentSurah + 1
                val nextName = allSurahDirectory.firstOrNull { it.number == nextSurah }?.nameAr ?: "التالية"
                jumpToPage(repository.getSurahStartPage(nextSurah))
                _statusMessage.value = "الانتقال إلى سورة $nextName"
                playSurah(nextSurah, 1)
            } else {
                _playingAyahTarget.value = null
                _isPlaying.value = false
            }
            return
        }

        if (cfg.repeatMode != RepeatMode.OFF) {
            val repeatSurah = cfg.repeatSurahNumber ?: currentSurah
            val toSurah = cfg.repeatToSurahNumber ?: repeatSurah
            val repeatMaxAyahs = allSurahDirectory.firstOrNull { it.number == repeatSurah }?.ayahCount ?: maxAyahs
            val repeatSurahName = allSurahDirectory.firstOrNull { it.number == repeatSurah }?.nameAr ?: pageData.primarySurahNameAr

            if (cfg.repeatMode == RepeatMode.REPEAT_AYAH && cfg.repeatSurahNumber != null && currentSurah != cfg.repeatSurahNumber) {
                _playingAyahTarget.value = null
                _isPlaying.value = false
                return
            }

            if (cfg.repeatCountTarget == -1 || cfg.currentRepeatCount < cfg.repeatCountTarget - 1) {
                _repeatConfig.update { it.copy(currentRepeatCount = it.currentRepeatCount + 1) }
                if (cfg.repeatMode == RepeatMode.REPEAT_AYAH) {
                    val safeStart = cfg.repeatStartAyah.coerceIn(1, repeatMaxAyahs)
                    val safeEnd = cfg.repeatEndAyah.coerceIn(1, allSurahDirectory.firstOrNull { it.number == toSurah }?.ayahCount ?: safeStart)
                    playAyahRange(
                        surahNumber = repeatSurah,
                        startAyah = safeStart,
                        endAyah = safeEnd,
                        toSurahNumber = toSurah,
                        eachAyahRepeat = cfg.repeatEachAyahCount
                    )
                } else {
                    playSurah(repeatSurah, 1)
                }
                return
            } else {
                _repeatConfig.update { it.copy(currentRepeatCount = 0) }
                if (cfg.playSelectedOnly || !cfg.continueAfterRepeat) {
                    _playingAyahTarget.value = null
                    _isPlaying.value = false
                    return
                }
                // التكملة بعد انتهاء عدد التكرار في باقي آيات نفس السورة أولاً
                if (cfg.repeatMode == RepeatMode.REPEAT_AYAH) {
                    val finalSurahMax = allSurahDirectory.firstOrNull { it.number == toSurah }?.ayahCount ?: repeatMaxAyahs
                    val safeEnd = cfg.repeatEndAyah.coerceIn(1, finalSurahMax)
                    if (safeEnd < finalSurahMax) {
                        isPlayingContinuationTail = true
                        playAyahRange(toSurah, safeEnd + 1, finalSurahMax)
                        _statusMessage.value = "اكتمل التكرار — جاري إكمال باقي سورة $repeatSurahName"
                        return
                    }
                }
                if (cfg.isAutoPlayNextEnabled && toSurah < 114) {
                    val nextSurah = toSurah + 1
                    val nextName = allSurahDirectory.firstOrNull { it.number == nextSurah }?.nameAr ?: "التالية"
                    jumpToPage(repository.getSurahStartPage(nextSurah))
                    _statusMessage.value = "اكتمل التكرار — الانتقال إلى سورة $nextName"
                    playSurah(nextSurah, 1)
                    return
                }
                _playingAyahTarget.value = null
                _isPlaying.value = false
                return
            }
        }

        // الانتقال والتشغيل التلقائي للسورة التالية في المصحف وقلب الصفحة تلقائياً عند انتهاء السورة
        if (cfg.isAutoPlayNextEnabled && currentSurah < 114) {
            val nextSurah = currentSurah + 1
            val nextName = allSurahDirectory.firstOrNull { it.number == nextSurah }?.nameAr ?: "التالية"
            jumpToPage(repository.getSurahStartPage(nextSurah))
            _statusMessage.value = "الانتقال إلى سورة $nextName"
            playSurah(nextSurah, 1)
        } else {
            _playingAyahTarget.value = null
            _isPlaying.value = false
        }
    }

    fun setAutoPlayNextEnabled(enabled: Boolean) {
        _repeatConfig.update { it.copy(isAutoPlayNextEnabled = enabled) }
    }

    fun setContinueAfterRepeat(enabled: Boolean) {
        _repeatConfig.update { it.copy(continueAfterRepeat = enabled) }
    }

    fun setPlaySelectedOnly(enabled: Boolean) {
        _repeatConfig.update { it.copy(playSelectedOnly = enabled, continueAfterRepeat = !enabled) }
    }

    fun setRepeatEachAyahCount(count: Int) {
        _repeatConfig.update { it.copy(repeatEachAyahCount = count) }
    }

    fun setPlaybackSpeed(speed: Float) {
        val safeSpeed = speed.coerceIn(0.5f, 2.0f)
        _repeatConfig.update { it.copy(playbackSpeed = safeSpeed) }
        mediaController?.setPlaybackSpeed(safeSpeed)
    }

    fun cyclePlaybackSpeed() {
        val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f)
        val cur = _repeatConfig.value.playbackSpeed
        val nextIdx = (speeds.indexOfFirst { kotlin.math.abs(it - cur) < 0.05f } + 1).let {
            if (it in speeds.indices) it else 0
        }
        setPlaybackSpeed(speeds[nextIdx])
    }

    fun skipToNextAyah() {
        val controller = mediaController
        if (controller != null && controller.hasNextMediaItem()) {
            controller.seekToNextMediaItem()
            return
        }
        val currentPair = _playingAyahTarget.value ?: run {
            val p = getPageData(_currentPage.value)
            p.primarySurahNumber to (p.ayahs.firstOrNull()?.numberInSurah ?: 1)
        }
        val curSurah = currentPair.first
        val curAyah = currentPair.second
        val maxAyahs = allSurahDirectory.firstOrNull { it.number == curSurah }?.ayahCount ?: 7
        if (curAyah < maxAyahs) {
            playFromAyah(curSurah, curAyah + 1)
        } else if (curSurah < 114) {
            playSurah(curSurah + 1, 1)
        }
    }

    fun skipToPreviousAyah() {
        val controller = mediaController
        if (controller != null && controller.hasPreviousMediaItem()) {
            controller.seekToPreviousMediaItem()
            return
        }
        val currentPair = _playingAyahTarget.value ?: run {
            val p = getPageData(_currentPage.value)
            p.primarySurahNumber to (p.ayahs.firstOrNull()?.numberInSurah ?: 1)
        }
        val curSurah = currentPair.first
        val curAyah = currentPair.second
        if (curAyah > 1) {
            playFromAyah(curSurah, curAyah - 1)
        } else if (curSurah > 1) {
            val prevSurah = curSurah - 1
            val prevMax = allSurahDirectory.firstOrNull { it.number == prevSurah }?.ayahCount ?: 1
            playFromAyah(prevSurah, prevMax)
        }
    }

    fun prepareRepeatForAyah(ayah: MushafPageAyah) {
        isPlayingContinuationTail = false
        val maxAyahs = allSurahDirectory.firstOrNull { it.number == ayah.surahNumber }?.ayahCount ?: ayah.numberInSurah
        val safeAyah = ayah.numberInSurah.coerceIn(1, maxAyahs)
        _repeatConfig.update {
            it.copy(
                repeatMode = RepeatMode.REPEAT_AYAH,
                repeatSurahNumber = ayah.surahNumber,
                repeatToSurahNumber = ayah.surahNumber,
                repeatStartAyah = safeAyah,
                repeatEndAyah = safeAyah,
                currentRepeatCount = 0
            )
        }
    }

    fun setRepeatMode(mode: RepeatMode) {
        isPlayingContinuationTail = false
        val currentPageSurah = getPageData(_currentPage.value).primarySurahNumber
        val targetedSurah = if (mode == RepeatMode.OFF) {
            null
        } else {
            _repeatConfig.value.repeatSurahNumber ?: activePlaybackSurah ?: currentPageSurah
        }
        val maxAyahs = targetedSurah?.let { num ->
            allSurahDirectory.firstOrNull { it.number == num }?.ayahCount
        } ?: uiState.value.currentSurahAyahCount
        _repeatConfig.update {
            val clampedStart = it.repeatStartAyah.coerceIn(1, maxAyahs)
            it.copy(
                repeatMode = mode,
                repeatSurahNumber = targetedSurah,
                repeatToSurahNumber = it.repeatToSurahNumber ?: targetedSurah,
                currentRepeatCount = 0,
                repeatStartAyah = clampedStart,
                repeatEndAyah = it.repeatEndAyah.coerceIn(clampedStart, maxAyahs)
            )
        }
    }

    fun setRepeatCountTarget(target: Int) {
        _repeatConfig.update { it.copy(repeatCountTarget = target, currentRepeatCount = 0) }
    }

    fun setRepeatAyahRange(startAyah: Int, endAyah: Int) {
        val targetedSurah = _repeatConfig.value.repeatSurahNumber ?: activePlaybackSurah ?: getPageData(_currentPage.value).primarySurahNumber
        val maxAyahs = allSurahDirectory.firstOrNull { it.number == targetedSurah }?.ayahCount
            ?: uiState.value.currentSurahAyahCount
        val safeStart = startAyah.coerceIn(1, maxAyahs)
        val safeEnd = endAyah.coerceIn(safeStart, maxAyahs)
        _repeatConfig.update {
            it.copy(
                repeatSurahNumber = targetedSurah,
                repeatToSurahNumber = it.repeatToSurahNumber ?: targetedSurah,
                repeatStartAyah = safeStart,
                repeatEndAyah = safeEnd,
                currentRepeatCount = 0
            )
        }
    }

    fun setAyahCountFromStart(ayahCount: Int) {
        val start = _repeatConfig.value.repeatStartAyah
        setRepeatAyahRange(start, start + ayahCount - 1)
    }

    fun applyAdvancedRepeatConfig(
        fromSurah: Int,
        fromAyah: Int,
        toSurah: Int,
        toAyah: Int,
        groupRepeatCount: Int,
        eachAyahRepeatCount: Int,
        playbackSpeed: Float,
        playSelectedOnly: Boolean
    ) {
        isPlayingContinuationTail = false
        val safeSpeed = playbackSpeed.coerceIn(0.5f, 2.0f)
        _repeatConfig.update {
            it.copy(
                repeatMode = RepeatMode.REPEAT_AYAH,
                repeatSurahNumber = fromSurah,
                repeatStartAyah = fromAyah,
                repeatToSurahNumber = toSurah,
                repeatEndAyah = toAyah,
                repeatCountTarget = groupRepeatCount,
                repeatEachAyahCount = eachAyahRepeatCount,
                playbackSpeed = safeSpeed,
                playSelectedOnly = playSelectedOnly,
                continueAfterRepeat = !playSelectedOnly,
                currentRepeatCount = 0
            )
        }
        setPlaybackSpeed(safeSpeed)
        playAyahRange(
            surahNumber = fromSurah,
            startAyah = fromAyah,
            endAyah = toAyah,
            toSurahNumber = toSurah,
            eachAyahRepeat = eachAyahRepeatCount
        )
    }

    fun startRepeatPlayback() {
        val cfg = _repeatConfig.value
        val fallbackSurah = getPageData(_currentPage.value).primarySurahNumber
        val targetSurah = cfg.repeatSurahNumber ?: activePlaybackSurah ?: fallbackSurah
        val toSurah = cfg.repeatToSurahNumber ?: targetSurah
        isPlayingContinuationTail = false
        _repeatConfig.update { it.copy(repeatSurahNumber = targetSurah, currentRepeatCount = 0) }
        when (cfg.repeatMode) {
            RepeatMode.REPEAT_AYAH -> {
                val maxAyahs = allSurahDirectory.firstOrNull { it.number == targetSurah }?.ayahCount ?: cfg.repeatEndAyah
                val safeStart = cfg.repeatStartAyah.coerceIn(1, maxAyahs)
                val toMaxAyahs = allSurahDirectory.firstOrNull { it.number == toSurah }?.ayahCount ?: maxAyahs
                val safeEnd = if (toSurah == targetSurah) {
                    cfg.repeatEndAyah.coerceIn(safeStart, toMaxAyahs)
                } else {
                    cfg.repeatEndAyah.coerceIn(1, toMaxAyahs)
                }
                playAyahRange(
                    surahNumber = targetSurah,
                    startAyah = safeStart,
                    endAyah = safeEnd,
                    toSurahNumber = toSurah,
                    eachAyahRepeat = cfg.repeatEachAyahCount
                )
            }
            RepeatMode.REPEAT_SURAH -> playSurah(targetSurah, 1)
            RepeatMode.OFF -> playSurah(targetSurah, 1)
        }
    }

    private fun playCachedSurahFile(qari: Qari, surahNumber: Int, startAyah: Int = 1) {
        val controller = mediaController ?: return
        val surahEntry = allSurahDirectory.firstOrNull { it.number == surahNumber }
        val surahName = surahEntry?.nameAr ?: "السورة"
        playbackGenerationId += 1
        activePlaybackSurah = surahNumber
        activePlaybackRange = null
        val uri = offlineAudioManager.resolvePlayableUri(qari, surahNumber)
        val mediaItem = MediaItem.Builder()
            .setUri(uri)
            .setMediaId("${qari.id}_${surahNumber}_$startAyah")
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle("سورة $surahName")
                    .setArtist("${qari.nameAr} · ${qari.riwayah.titleAr}")
                    .build()
            )
            .build()
        _playingAyahTarget.value = surahNumber to startAyah
        controller.repeatMode = Player.REPEAT_MODE_OFF
        controller.stop()
        controller.clearMediaItems()
        controller.setMediaItem(mediaItem)
        controller.prepare()
        controller.play()
    }

    fun playSurah(surahNumber: Int, startAyah: Int = 1) {
        val state = uiState.value
        val qari = state.selectedQari ?: return
        val surahEntry = allSurahDirectory.firstOrNull { it.number == surahNumber }
        val maxAyahs = surahEntry?.ayahCount ?: 7
        val safeStart = startAyah.coerceIn(1, maxAyahs)
        isPlayingContinuationTail = false
        _multiSurahPlayOptions.value = emptyList()

        // تحميل أرقام صفحات آيات السورة مسبقاً لقلب الصفحات لحظياً أثناء التلاوة
        viewModelScope.launch {
            mushafDownloadManager.getSurahAyahs(surahNumber)
        }

        // عند توفر الاتصال بالإنترنت نستخدم التلاوة آية بآية لضمان تمييز كل آية وقلب الصفحة تلقائياً؛
        // وعند عدم الاتصال نستخدم الملف المحلي المحفوظ إذا كان متوفراً.
        val isCached = offlineAudioManager.isSurahCached(qari.id, surahNumber)
        if (!offlineAudioManager.isOnline() && isCached) {
            playCachedSurahFile(qari, surahNumber, safeStart)
        } else {
            playAyahRange(surahNumber, safeStart, maxAyahs)
        }

        viewModelScope.launch {
            preferencesDataStore.saveLastListenedSurah(surahNumber)
            if (state.preferences.autoCacheAfterListen) {
                cacheSurah(
                    qari = qari,
                    surahNumber = surahNumber,
                    wifiOnly = state.preferences.wifiOnlyDownload,
                    compressAudio = state.preferences.audioDataSaverEnabled
                )
            }
        }
    }

    fun playFromAyah(surahNumber: Int, ayahNumber: Int) {
        val surahEntry = allSurahDirectory.firstOrNull { it.number == surahNumber }
        val maxAyahs = surahEntry?.ayahCount ?: ayahNumber
        isPlayingContinuationTail = false
        _multiSurahPlayOptions.value = emptyList()
        playAyahRange(surahNumber, ayahNumber, maxAyahs)
    }

    fun playAyahRange(
        surahNumber: Int,
        startAyah: Int,
        endAyah: Int,
        forceHighQuality: Boolean = false,
        toSurahNumber: Int = surahNumber,
        eachAyahRepeat: Int = _repeatConfig.value.repeatEachAyahCount
    ) {
        val controller = mediaController ?: return
        val state = uiState.value
        val qari = state.selectedQari ?: return
        val useLowDataSaver = !forceHighQuality && state.preferences.audioDataSaverEnabled
        lastPlayUsedDataSaver = useLowDataSaver
        if (!forceHighQuality) {
            retriedHighQualityForAyahKey = null
        }

        viewModelScope.launch {
            mushafDownloadManager.getSurahAyahs(surahNumber)
            if (toSurahNumber != surahNumber) {
                mushafDownloadManager.getSurahAyahs(toSurahNumber)
            }
        }

        playbackGenerationId += 1
        activePlaybackSurah = surahNumber

        val ayahsInSequence = mutableListOf<Pair<Int, Int>>()
        if (toSurahNumber <= surahNumber) {
            val surahEntry = allSurahDirectory.firstOrNull { it.number == surahNumber }
            val maxAyahs = surahEntry?.ayahCount ?: endAyah
            val safeStart = startAyah.coerceIn(1, maxAyahs)
            val safeEnd = endAyah.coerceIn(safeStart, maxAyahs)
            activePlaybackRange = safeStart to safeEnd
            for (a in safeStart..safeEnd) {
                ayahsInSequence.add(surahNumber to a)
            }
        } else {
            val startSurahMax = allSurahDirectory.firstOrNull { it.number == surahNumber }?.ayahCount ?: 286
            val safeStart = startAyah.coerceIn(1, startSurahMax)
            activePlaybackRange = safeStart to startSurahMax
            for (a in safeStart..startSurahMax) {
                ayahsInSequence.add(surahNumber to a)
            }
            for (s in (surahNumber + 1) until toSurahNumber) {
                val sMax = allSurahDirectory.firstOrNull { it.number == s }?.ayahCount ?: 1
                for (a in 1..sMax) {
                    ayahsInSequence.add(s to a)
                }
            }
            val toSurahMax = allSurahDirectory.firstOrNull { it.number == toSurahNumber }?.ayahCount ?: endAyah
            val safeToAyah = endAyah.coerceIn(1, toSurahMax)
            for (a in 1..safeToAyah) {
                ayahsInSequence.add(toSurahNumber to a)
            }
        }

        val effectiveEach = if (eachAyahRepeat <= 0) 1 else eachAyahRepeat
        val repeatedPairs = if (effectiveEach > 1) {
            ayahsInSequence.flatMap { p -> List(effectiveEach) { p } }
        } else {
            ayahsInSequence
        }

        bismillahPauseJob?.cancel()
        bismillahPauseJob = null
        val autoBismillah = state.preferences.autoPlayBismillah
        val autoIstiadhah = state.preferences.autoPlayIstiadhah
        val istiadhahUrl = qari.buildIstiadhahAudioUrl()

        val items = buildList {
            if (autoIstiadhah && !sessionPlayedIstiadhah && eachAyahRepeat != -1) {
                sessionPlayedIstiadhah = true
                val firstSNum = repeatedPairs.firstOrNull()?.first ?: surahNumber
                val firstSName = allSurahDirectory.firstOrNull { it.number == firstSNum }?.nameAr ?: "السورة"
                add(
                    MediaItem.Builder()
                        .setUri(istiadhahUrl)
                        .setMediaId("${qari.id}_istiadhah_${firstSNum}_1")
                        .setMediaMetadata(
                            MediaMetadata.Builder()
                                .setTitle("أعوذ بالله من الشيطان الرجيم — سورة $firstSName")
                                .setArtist("${qari.nameAr} · ${qari.riwayah.titleAr}")
                                .build()
                        )
                        .build()
                )
            }
            var prevPair: Pair<Int, Int>? = null
            repeatedPairs.forEach { pair ->
                val (sNum, aNum) = pair
                val sName = allSurahDirectory.firstOrNull { it.number == sNum }?.nameAr ?: "السورة"
                // نطق البسملة بصوت نفس القارئ قبل الآية الأولى في جميع السور عدا الفاتحة (1) وبراءة/التوبة (9)
                if (autoBismillah && aNum == 1 && sNum != 1 && sNum != 9 && pair != prevPair && eachAyahRepeat != -1) {
                    add(
                        MediaItem.Builder()
                            .setUri(qari.buildAyahAudioUrl(1, 1, lowDataSaver = useLowDataSaver))
                            .setMediaId("${qari.id}_bismillah_${sNum}_1")
                            .setMediaMetadata(
                                MediaMetadata.Builder()
                                    .setTitle("بسم الله الرحمن الرحيم — سورة $sName")
                                    .setArtist("${qari.nameAr} · ${qari.riwayah.titleAr}")
                                    .build()
                            )
                            .build()
                    )
                }
                add(
                    MediaItem.Builder()
                        .setUri(qari.buildAyahAudioUrl(sNum, aNum, lowDataSaver = useLowDataSaver))
                        .setMediaId("${qari.id}_${sNum}_$aNum")
                        .setMediaMetadata(
                            MediaMetadata.Builder()
                                .setTitle("سورة $sName — آية $aNum")
                                .setArtist("${qari.nameAr} · ${qari.riwayah.titleAr}")
                                .build()
                        )
                        .build()
                )
                prevPair = pair
            }
        }

        val firstTarget = ayahsInSequence.firstOrNull() ?: (surahNumber to startAyah)
        _playingAyahTarget.value = firstTarget
        val targetPage = mushafDownloadManager.findPageForAyahSync(firstTarget.first, firstTarget.second)
        if (targetPage != null && targetPage != _currentPage.value) {
            jumpToPage(targetPage)
        }
        lastTransitionMediaId = items.firstOrNull()?.mediaId
        controller.repeatMode = if (eachAyahRepeat == -1) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
        controller.stop()
        controller.clearMediaItems()
        controller.setMediaItems(items, true)
        controller.setPlaybackSpeed(_repeatConfig.value.playbackSpeed)
        controller.prepare()
        controller.play()
    }

    fun onPageSettled(pageNumber: Int, saveToDataStore: Boolean = true) {
        val prevPage = _currentPage.value
        val safePage = pageNumber.coerceIn(1, 604)
        _currentPage.value = safePage
        val pageData = mushafDownloadManager.getPage(safePage)
        val firstAyah = pageData.ayahs.firstOrNull()
        val surahNum = firstAyah?.surahNumber ?: pageData.primarySurahNumber
        val ayahNum = firstAyah?.numberInSurah ?: 1
        val maxAyahs = allSurahDirectory.firstOrNull { it.number == surahNum }?.ayahCount ?: 7

        // مزامنة حدود الآيات المتاحة عند تغيير الصفحة
        _repeatConfig.update { cfg ->
            if (cfg.repeatMode != RepeatMode.OFF && cfg.repeatSurahNumber != null) {
                cfg
            } else {
                val clampedStart = cfg.repeatStartAyah.coerceIn(1, maxAyahs)
                val clampedEnd = cfg.repeatEndAyah.coerceIn(clampedStart, maxAyahs)
                cfg.copy(
                    repeatSurahNumber = null,
                    repeatStartAyah = clampedStart,
                    repeatEndAyah = clampedEnd
                )
            }
        }

        prefetchAdjacentPages(safePage)

        if (saveToDataStore) {
            saveReadPositionJob?.cancel()
            saveReadPositionJob = viewModelScope.launch {
                delay(200L)
                preferencesDataStore.saveLastReadPosition(surahNum, ayahNum, safePage)
                val delta = safePage - prevPage
                if (delta in 1..4) {
                    preferencesDataStore.logKhatmahPagesCompleted(delta)
                }
            }
        }
    }

    fun setKhatmahTargetDaysFromNow(days: Int) {
        val safeDays = days.coerceIn(1, 365)
        val targetEpoch = LocalDate.now().plusDays(safeDays.toLong()).toEpochDay()
        setKhatmahTargetEpochDay(targetEpoch)
    }

    fun setKhatmahTargetEpochDay(targetEpochDay: Long) {
        val currentPage = uiState.value.currentPage
        viewModelScope.launch {
            preferencesDataStore.saveKhatmahTargetDate(targetEpochDay, currentPage)
            val plan = preferencesDataStore.khatmahPlanFlow.first()
            if (plan.dailyReminderEnabled) {
                khatmahReminderScheduler.scheduleDailyReminder(
                    plan.reminderHour,
                    plan.reminderMinute,
                    plan.reminderDays
                )
            }
            val summary = KhatmahDailySummary.calculate(plan, currentPage)
            _statusMessage.value = "الورد المقترح يومياً: ${summary.suggestedDailyPages} صفحة (${summary.daysRemaining} يوماً)"
        }
    }

    fun setKhatmahReminder(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            preferencesDataStore.setKhatmahReminder(enabled, hour, minute)
            val plan = preferencesDataStore.khatmahPlanFlow.first()
            if (enabled) {
                khatmahReminderScheduler.scheduleDailyReminder(hour, minute, plan.reminderDays)
                _statusMessage.value = "تم ضبط تنبيه الختمة اليومي الساعة %02d:%02d".format(hour, minute)
            } else {
                khatmahReminderScheduler.cancelDailyReminder()
                _statusMessage.value = "تم إيقاف التنبيه اليومي للختمة"
            }
        }
    }

    fun updateKhatmahReminderConfig(
        enabled: Boolean,
        hour: Int,
        minute: Int,
        message: String,
        days: Set<Int>
    ) {
        viewModelScope.launch {
            preferencesDataStore.setKhatmahReminderConfig(enabled, hour, minute, message, days)
            if (enabled) {
                khatmahReminderScheduler.scheduleDailyReminder(hour, minute, days)
                _statusMessage.value = "تم حفظ إعدادات تذكير الورد اليومي بنجاح"
            } else {
                khatmahReminderScheduler.cancelDailyReminder()
                _statusMessage.value = "تم حفظ الإعدادات مع إيقاف التنبيه مؤقتاً"
            }
        }
    }

    fun logKhatmahDailyReading(pagesToAdd: Int) {
        if (pagesToAdd <= 0) return
        val currentPage = uiState.value.currentPage
        val nextPage = (currentPage + pagesToAdd).coerceAtMost(604)
        viewModelScope.launch {
            preferencesDataStore.logKhatmahPagesCompleted(pagesToAdd)
            jumpToPage(nextPage)
            _statusMessage.value = "بارك الله فيك! تم تسجيل قراءة $pagesToAdd صفحة"
        }
    }

    fun testKhatmahNotification() {
        val state = uiState.value
        khatmahReminderScheduler.triggerImmediateTestReminder(state.khatmahPlan, state.currentPage)
        _statusMessage.value = "تم إرسال تنبيه الختمة اليومي"
    }

    fun updateAdhkarReminderConfig(config: AdhkarReminderConfig) {
        viewModelScope.launch {
            preferencesDataStore.setAdhkarReminderConfig(config)
            adhkarReminderScheduler.syncSchedules(config)
            _statusMessage.value = "تم حفظ وجدولة تنبيهات أذكار الصباح والمساء بنجاح"
        }
    }

    fun testMorningAdhkarNotification() {
        adhkarReminderScheduler.triggerImmediateTestNotification(isMorning = true)
        _statusMessage.value = "تم إرسال إشعار أذكار الصباح التجريبي"
    }

    fun testEveningAdhkarNotification() {
        adhkarReminderScheduler.triggerImmediateTestNotification(isMorning = false)
        _statusMessage.value = "تم إرسال إشعار أذكار المساء التجريبي"
    }

    fun jumpToSurah(surahNumber: Int) {
        val targetPage = repository.getSurahStartPage(surahNumber)
        jumpToPage(targetPage)
    }

    fun jumpToPage(pageNumber: Int) {
        val safePage = pageNumber.coerceIn(1, 604)
        _currentPage.value = safePage
        prefetchAdjacentPages(safePage)
        _scrollRequest.value = ScrollToPageRequest(pageNumber = safePage)
    }

    fun jumpToLastReadPosition() {
        val prefs = uiState.value.preferences
        jumpToPage(prefs.lastReadPage)
    }

    fun consumeScrollRequest(requestId: Long) {
        if (_scrollRequest.value?.requestId == requestId) {
            _scrollRequest.value = null
        }
    }

    fun downloadFullMushaf() {
        viewModelScope.launch {
            val ok = mushafDownloadManager.downloadFullMushaf()
            _statusMessage.value = if (ok) {
                "تم تنزيل المصحف الشريف كاملاً (٦٠٤ صفحة) للعمل بدون إنترنت"
            } else {
                mushafDownloadManager.downloadState.value.errorMessage ?: "تعذر تنزيل المصحف"
            }
        }
    }

    fun deleteFullMushaf() {
        mushafDownloadManager.deleteFullMushaf()
        _statusMessage.value = "تم حذف نسخة المصحف الكامل المحفوظة"
    }

    fun bookmarkAyah(ayah: MushafPageAyah, note: String = "") {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val existing = bookmarkDao.getAyahBookmark(ayah.surahNumber, ayah.numberInSurah)
            val pageData = mushafDownloadManager.getPage(ayah.page)
            bookmarkDao.upsertBookmark(
                MushafBookmarkEntity(
                    id = existing?.id ?: 0L,
                    pageNumber = ayah.page,
                    surahNumber = ayah.surahNumber,
                    surahNameAr = ayah.surahNameAr,
                    ayahNumber = ayah.numberInSurah,
                    juzNumber = pageData.juz,
                    previewText = ayah.textUthmani.take(100),
                    note = note.trim().ifBlank { existing?.note ?: "" },
                    isPageBookmark = false,
                    createdAtMillis = existing?.createdAtMillis ?: now,
                    updatedAtMillis = now
                )
            )
            preferencesDataStore.saveLastReadPosition(ayah.surahNumber, ayah.numberInSurah, ayah.page)
            _statusMessage.value = "تم حفظ العلامة المرجعية: ${ayah.surahNameAr} ﴿${ayah.numberInSurah}﴾ (ص ${ayah.page})"
        }
    }

    fun toggleBookmarkAyah(ayah: MushafPageAyah) {
        viewModelScope.launch {
            val existing = bookmarkDao.getAyahBookmark(ayah.surahNumber, ayah.numberInSurah)
            if (existing != null) {
                bookmarkDao.deleteBookmarkById(existing.id)
                _statusMessage.value = "تمت إزالة علامة الآية ${ayah.numberInSurah} من سورة ${ayah.surahNameAr}"
            } else {
                val now = System.currentTimeMillis()
                val pageData = mushafDownloadManager.getPage(ayah.page)
                bookmarkDao.upsertBookmark(
                    MushafBookmarkEntity(
                        pageNumber = ayah.page,
                        surahNumber = ayah.surahNumber,
                        surahNameAr = ayah.surahNameAr,
                        ayahNumber = ayah.numberInSurah,
                        juzNumber = pageData.juz,
                        previewText = ayah.textUthmani.take(100),
                        isPageBookmark = false,
                        createdAtMillis = now,
                        updatedAtMillis = now
                    )
                )
                preferencesDataStore.saveLastReadPosition(ayah.surahNumber, ayah.numberInSurah, ayah.page)
                _statusMessage.value = "تم حفظ العلامة المرجعية: ${ayah.surahNameAr} ﴿${ayah.numberInSurah}﴾ (ص ${ayah.page})"
            }
        }
    }

    fun toggleBookmarkCurrentPage(note: String = "") {
        val page = uiState.value.currentPage
        viewModelScope.launch {
            val existingPageBookmark = bookmarkDao.getPageBookmark(page)
            if (existingPageBookmark != null && note.isBlank()) {
                bookmarkDao.deleteBookmarkById(existingPageBookmark.id)
                _statusMessage.value = "تمت إزالة العلامة المرجعية لصفحة $page"
            } else {
                savePageBookmarkInternal(page, note)
            }
        }
    }

    fun savePageBookmarkWithNote(pageNumber: Int, note: String) {
        viewModelScope.launch {
            savePageBookmarkInternal(pageNumber.coerceIn(1, 604), note)
        }
    }

    private suspend fun savePageBookmarkInternal(page: Int, note: String) {
        val now = System.currentTimeMillis()
        val existing = bookmarkDao.getPageBookmark(page)
        val pageData = mushafDownloadManager.getPage(page)
        val firstAyah = pageData.ayahs.firstOrNull()
        bookmarkDao.upsertBookmark(
            MushafBookmarkEntity(
                id = existing?.id ?: 0L,
                pageNumber = page,
                surahNumber = pageData.primarySurahNumber,
                surahNameAr = pageData.primarySurahNameAr,
                ayahNumber = null,
                juzNumber = pageData.juz,
                previewText = firstAyah?.textUthmani?.take(100)
                    ?: "صفحة $page — سورة ${pageData.primarySurahNameAr}",
                note = note.trim().ifBlank { existing?.note ?: "" },
                isPageBookmark = true,
                createdAtMillis = existing?.createdAtMillis ?: now,
                updatedAtMillis = now
            )
        )
        preferencesDataStore.saveLastReadPosition(
            pageData.primarySurahNumber,
            firstAyah?.numberInSurah ?: 1,
            page
        )
        _statusMessage.value = "تم حفظ العلامة المرجعية: صفحة $page · سورة ${pageData.primarySurahNameAr}"
    }

    fun updateBookmarkNote(bookmarkId: Long, note: String) {
        viewModelScope.launch {
            bookmarkDao.updateBookmarkNote(bookmarkId, note.trim())
            _statusMessage.value = "تم تحديث ملاحظة العلامة المرجعية"
        }
    }

    fun deleteBookmark(bookmarkId: Long) {
        viewModelScope.launch {
            bookmarkDao.deleteBookmarkById(bookmarkId)
            _statusMessage.value = "تم حذف العلامة المرجعية"
        }
    }

    fun clearAllBookmarks() {
        viewModelScope.launch {
            bookmarkDao.clearAllBookmarks()
            _statusMessage.value = "تم مسح جميع العلامات المرجعية"
        }
    }

    fun jumpToBookmark(bookmark: MushafBookmarkEntity) {
        viewModelScope.launch {
            preferencesDataStore.saveLastReadPosition(
                bookmark.surahNumber,
                bookmark.ayahNumber ?: 1,
                bookmark.pageNumber
            )
            jumpToPage(bookmark.pageNumber)
            _statusMessage.value = if (bookmark.ayahNumber != null) {
                "تم الانتقال إلى ${bookmark.surahNameAr} ﴿${bookmark.ayahNumber}﴾ · ص ${bookmark.pageNumber}"
            } else {
                "تم الانتقال إلى صفحة ${bookmark.pageNumber} · سورة ${bookmark.surahNameAr}"
            }
        }
    }

    fun openTafsirForAyah(ayah: MushafPageAyah) {
        _selectedAyah.value = ayah
        val bookId = uiState.value.preferences.selectedTafsirBookId
        loadTafsirInternal(ayah.surahNumber, ayah.numberInSurah, bookId)
        viewModelScope.launch {
            preferencesDataStore.saveLastReadPosition(ayah.surahNumber, ayah.numberInSurah, ayah.page)
        }
    }

    fun dismissTafsir() {
        tafsirLoadJob?.cancel()
        _selectedAyah.value = null
        _isTafsirLoading.value = false
        _tafsirError.value = null
    }

    fun selectTafsirBook(bookId: String) {
        viewModelScope.launch {
            preferencesDataStore.setSelectedTafsirBook(bookId)
        }
        _selectedAyah.value?.let { ayah ->
            loadTafsirInternal(ayah.surahNumber, ayah.numberInSurah, bookId)
        }
    }

    fun retryLoadTafsir() {
        val ayah = _selectedAyah.value ?: return
        val bookId = uiState.value.preferences.selectedTafsirBookId
        loadTafsirInternal(ayah.surahNumber, ayah.numberInSurah, bookId)
    }

    private fun loadTafsirInternal(surahNumber: Int, ayahNumber: Int, bookId: String) {
        tafsirLoadJob?.cancel()
        val cached = tafsirDownloadManager.getCachedTafsirText(surahNumber, ayahNumber, bookId)
        if (cached != null) {
            _loadedTafsir.value = AyahTafsir(surahNumber, ayahNumber, bookId, cached)
            _isTafsirLoading.value = false
            _tafsirError.value = null
            return
        }

        _isTafsirLoading.value = true
        _tafsirError.value = null
        tafsirLoadJob = viewModelScope.launch {
            val result = tafsirDownloadManager.fetchAyahTafsir(surahNumber, ayahNumber, bookId)
            result.onSuccess { text ->
                _loadedTafsir.value = AyahTafsir(surahNumber, ayahNumber, bookId, text)
                _tafsirError.value = null
            }.onFailure { err ->
                val builtIn = repository.getBuiltInTafsirEntry(surahNumber, ayahNumber, bookId)
                if (builtIn != null) {
                    _loadedTafsir.value = AyahTafsir(surahNumber, ayahNumber, bookId, builtIn)
                    _tafsirError.value = null
                } else {
                    _tafsirError.value = err.message ?: "تعذر تحميل التفسير"
                }
            }
            _isTafsirLoading.value = false
        }
    }

    fun downloadTafsirBook(bookId: String) {
        viewModelScope.launch {
            val ok = tafsirDownloadManager.downloadFullBook(bookId)
            val title = allTafsirBooks.firstOrNull { it.id == bookId }?.titleAr ?: "التفسير"
            _statusMessage.value = if (ok) {
                "تم تنزيل كتاب ($title) كاملاً للعمل بدون إنترنت"
            } else {
                tafsirDownloadManager.state.value.errorMessage ?: "تعذر تنزيل كتاب التفسير"
            }
            if (ok) {
                _selectedAyah.value?.let { ayah ->
                    loadTafsirInternal(ayah.surahNumber, ayah.numberInSurah, bookId)
                }
            }
        }
    }

    fun deleteTafsirBook(bookId: String) {
        tafsirDownloadManager.deleteBook(bookId)
        _statusMessage.value = "تم حذف نسخة التفسير المحلية"
    }

    fun toggleFavoriteAyah(ayah: MushafPageAyah) {
        viewModelScope.launch {
            val added = preferencesDataStore.toggleFavoriteAyah(
                FavoriteAyah(
                    surahNumber = ayah.surahNumber,
                    surahNameAr = ayah.surahNameAr,
                    ayahNumber = ayah.numberInSurah,
                    page = ayah.page,
                    textUthmani = ayah.textUthmani
                )
            )
            _statusMessage.value = if (added) {
                "تم حفظ الآية في قائمة المفضلة: ${ayah.surahNameAr} ﴿${ayah.numberInSurah}﴾"
            } else {
                "تمت إزالة الآية من المفضلة"
            }
        }
    }

    fun removeFavoriteAyah(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            preferencesDataStore.removeFavoriteAyah(surahNumber, ayahNumber)
            _statusMessage.value = "تمت إزالة الآية من المفضلة"
        }
    }

    fun loadTafsirForFavorite(surahNumber: Int, ayahNumber: Int, bookId: String) {
        val key = "${surahNumber}_${ayahNumber}_$bookId"
        if (_favoriteTafsirs.value.containsKey(key)) return
        val cached = tafsirDownloadManager.getCachedTafsirText(surahNumber, ayahNumber, bookId)
        if (cached != null) {
            _favoriteTafsirs.update { it + (key to AyahTafsir(surahNumber, ayahNumber, bookId, cached)) }
            return
        }
        viewModelScope.launch {
            tafsirDownloadManager.fetchAyahTafsir(surahNumber, ayahNumber, bookId).onSuccess { text ->
                _favoriteTafsirs.update { it + (key to AyahTafsir(surahNumber, ayahNumber, bookId, text)) }
            }
        }
    }

    fun getTafsirForFavorite(surahNumber: Int, ayahNumber: Int, bookId: String): AyahTafsir {
        val key = "${surahNumber}_${ayahNumber}_$bookId"
        _favoriteTafsirs.value[key]?.let { return it }
        tafsirDownloadManager.getCachedTafsirText(surahNumber, ayahNumber, bookId)?.let { cached ->
            return AyahTafsir(surahNumber, ayahNumber, bookId, cached)
        }
        return repository.getTafsirForAyah(surahNumber, ayahNumber, bookId)
    }

    fun pauseAudioForTafsir() {
        val controller = mediaController
        if (controller != null && controller.isPlaying) {
            controller.pause()
        }
    }

    fun showControls() {
        _isFullScreen.value = false
    }

    fun hideControls() {
        _isFullScreen.value = true
    }

    fun toggleFullScreen() {
        _isFullScreen.value = !_isFullScreen.value
    }

    fun updatePinchZoom(zoomChange: Float) {
        _zoomScale.value = (_zoomScale.value * zoomChange).coerceIn(0.85f, 3.0f)
    }

    fun setZoomScale(scale: Float) {
        _zoomScale.value = scale.coerceIn(0.85f, 3.0f)
    }

    fun resetZoom() {
        _zoomScale.value = 1.0f
    }

    fun setRiwayahFilter(riwayah: Riwayah?) {
        _riwayahFilter.value = riwayah
    }

    fun setQariSearchQuery(query: String) {
        _qariQuery.value = query
    }

    fun selectQari(qariId: String) {
        viewModelScope.launch {
            preferencesDataStore.setSelectedQari(qariId)
        }
    }

    fun toggleFavoriteQari(qariId: String) {
        viewModelScope.launch {
            preferencesDataStore.toggleFavoriteQari(qariId)
        }
    }

    fun downloadAllSurahsForQari(qari: Qari) {
        val prefs = uiState.value.preferences
        val wifiOnly = prefs.wifiOnlyDownload
        val compressAudio = prefs.audioDataSaverEnabled
        viewModelScope.launch {
            val count = offlineAudioManager.downloadAllSurahsForQari(qari, wifiOnly, compressAudio)
            _statusMessage.value = if (count > 0) {
                if (compressAudio) {
                    "تم تنزيل وضغط $count سورة بصوت ${qari.nameAr}"
                } else {
                    "تم تنزيل $count سورة بصوت ${qari.nameAr}"
                }
            } else if (wifiOnly && !offlineAudioManager.isOnWifi()) {
                "التنزيل مقيّد بشبكة Wi-Fi فقط من الإعدادات"
            } else {
                "تعذر إتمام تنزيل المصحف الصوتي"
            }
        }
    }

    fun getCachedCountForQari(qariId: String): Int = offlineAudioManager.getCachedCountForQari(qariId)

    fun togglePlayback() = togglePlayPause()

    fun togglePlayPause() {
        val controller = mediaController
        val state = uiState.value

        if (controller != null && controller.isPlaying) {
            controller.pause()
            return
        }

        val pageData = mushafDownloadManager.getCachedPageForEditionSync(
            state.currentPage,
            state.preferences.mushafEdition
        ) ?: getPageData(state.currentPage)
        val surahNumber = pageData.primarySurahNumber

        val repeatSurah = state.repeatConfig.repeatSurahNumber ?: surahNumber
        _repeatConfig.update { it.copy(currentRepeatCount = 0) }
        if (state.repeatMode == RepeatMode.REPEAT_AYAH) {
            isPlayingContinuationTail = false
            playAyahRange(repeatSurah, state.repeatStartAyah, state.repeatEndAyah)
            return
        } else if (state.repeatMode == RepeatMode.REPEAT_SURAH) {
            isPlayingContinuationTail = false
            playSurah(repeatSurah, 1)
            return
        }

        val options = pageData.ayahs
            .groupBy { it.surahNumber }
            .map { (sNum, ayahs) ->
                val meta = allSurahDirectory.firstOrNull { it.number == sNum }
                PageSurahPlayOption(
                    surahNumber = sNum,
                    surahNameAr = ayahs.firstOrNull()?.surahNameAr ?: meta?.nameAr ?: "سورة $sNum",
                    firstAyahOnPage = ayahs.minOfOrNull { it.numberInSurah } ?: 1,
                    lastAyahOnPage = ayahs.maxOfOrNull { it.numberInSurah } ?: (meta?.ayahCount ?: 1),
                    totalAyahsInSurah = meta?.ayahCount ?: ayahs.size
                )
            }

        if (options.size > 1) {
            _multiSurahPlayOptions.value = options
            return
        }

        val singleSurah = options.firstOrNull()?.surahNumber ?: surahNumber
        val singleStartAyah = options.firstOrNull()?.firstAyahOnPage ?: 1
        val pausedTarget = _playingAyahTarget.value
        val canResumeOnCurrentPage = controller != null &&
            controller.playbackState == Player.STATE_READY &&
            controller.currentMediaItem != null &&
            activePlaybackSurah == singleSurah &&
            pausedTarget != null &&
            pageData.ayahs.any { it.surahNumber == pausedTarget.first && it.numberInSurah == pausedTarget.second }

        if (canResumeOnCurrentPage) {
            controller?.play()
        } else {
            playSurah(singleSurah, singleStartAyah)
        }
    }

    fun playSurahFromChooser(surahNumber: Int, startAyah: Int = 1) {
        _multiSurahPlayOptions.value = emptyList()
        playSurah(surahNumber, startAyah)
    }

    fun resumePausedPlayback() {
        _multiSurahPlayOptions.value = emptyList()
        val controller = mediaController ?: return
        if (controller.playbackState == Player.STATE_READY && controller.currentMediaItem != null) {
            controller.play()
        } else {
            _playingAyahTarget.value?.let { (sNum, aNum) ->
                playSurah(sNum, aNum)
            }
        }
    }

    fun dismissMultiSurahChooser() {
        _multiSurahPlayOptions.value = emptyList()
    }

    fun stopPlayback() {
        playbackGenerationId += 1
        bismillahPauseJob?.cancel()
        bismillahPauseJob = null
        lastTransitionMediaId = null
        sessionPlayedIstiadhah = false
        isPlayingContinuationTail = false
        activePlaybackSurah = null
        activePlaybackRange = null
        _multiSurahPlayOptions.value = emptyList()
        mediaController?.apply {
            volume = 1.0f
            stop()
            clearMediaItems()
        }
        _isPlaying.value = false
        _playingAyahTarget.value = null
    }

    fun startSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            _sleepTimerRemainingSeconds.value = 0
            mediaController?.volume = 1.0f
            _statusMessage.value = "تم إلغاء مؤقت النوم"
            return
        }
        val totalSeconds = minutes * 60
        _sleepTimerRemainingSeconds.value = totalSeconds
        mediaController?.volume = 1.0f
        _statusMessage.value = "تم ضبط مؤقت النوم على $minutes دقيقة مع خفض تدريجي للصوت"
        sleepTimerJob = viewModelScope.launch {
            var remaining = totalSeconds
            while (remaining > 0) {
                delay(1000L)
                remaining -= 1
                _sleepTimerRemainingSeconds.value = remaining
                if (remaining in 1..15) {
                    mediaController?.volume = (remaining / 15f).coerceIn(0.05f, 1.0f)
                }
            }
            _sleepTimerRemainingSeconds.value = 0
            stopPlayback()
            _statusMessage.value = "تم إيقاف التلاوة تلقائياً بعد انتهاء مؤقت النوم"
        }
    }

    fun cancelSleepTimer() {
        startSleepTimer(0)
    }

    fun jumpToPlayingAyah() {
        val target = _playingAyahTarget.value ?: return
        viewModelScope.launch {
            val targetPage = mushafDownloadManager.findPageForAyah(target.first, target.second)
            if (targetPage != _currentPage.value) {
                jumpToPage(targetPage)
            }
            _bringPlayingAyahIntoViewTick.update { it + 1 }
        }
    }

    fun downloadCurrentSurahManually() {
        val state = uiState.value
        val pageData = getPageData(state.currentPage)
        val qari = state.selectedQari ?: return
        viewModelScope.launch {
            cacheSurah(
                qari = qari,
                surahNumber = pageData.primarySurahNumber,
                wifiOnly = state.preferences.wifiOnlyDownload,
                compressAudio = state.preferences.audioDataSaverEnabled
            )
        }
    }

    private suspend fun cacheSurah(
        qari: Qari,
        surahNumber: Int,
        wifiOnly: Boolean,
        compressAudio: Boolean = false
    ) {
        when (val outcome = offlineAudioManager.cacheSurahAudio(qari, surahNumber, wifiOnly, compressAudio)) {
            is DownloadOutcome.Cached -> {
                _statusMessage.value = if (compressAudio) {
                    "تم حفظ السورة وضغطها للاستماع بدون إنترنت"
                } else {
                    "تم حفظ السورة للاستماع بدون إنترنت"
                }
            }
            DownloadOutcome.SkippedWifiOnly -> {
                _statusMessage.value = "تم تأجيل التحميل: خيار Wi-Fi فقط مفعّل"
            }
            is DownloadOutcome.Failed -> {
                _statusMessage.value = "تعذر التحميل: ${outcome.reason}"
            }
        }
    }

    fun deleteCachedSurah(qariId: String, surahNumber: Int) {
        offlineAudioManager.deleteCachedSurah(qariId, surahNumber)
    }

    fun deleteAllCachedSurahs() {
        offlineAudioManager.deleteAllCachedSurahs()
    }

    fun setWifiOnlyDownload(enabled: Boolean) {
        viewModelScope.launch { preferencesDataStore.setWifiOnlyDownload(enabled) }
    }

    fun setAutoCacheAfterListen(enabled: Boolean) {
        viewModelScope.launch { preferencesDataStore.setAutoCacheAfterListen(enabled) }
    }

    fun setAudioDataSaverEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesDataStore.setAudioDataSaverEnabled(enabled) }
    }

    fun setAutoPlayBismillah(enabled: Boolean) {
        viewModelScope.launch { preferencesDataStore.setAutoPlayBismillah(enabled) }
    }

    fun setAutoPlayIstiadhah(enabled: Boolean) {
        viewModelScope.launch { preferencesDataStore.setAutoPlayIstiadhah(enabled) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { preferencesDataStore.setThemeMode(mode) }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { preferencesDataStore.setFontScale(scale) }
    }

    fun setFontChoice(choice: QuranFontChoice) {
        viewModelScope.launch { preferencesDataStore.setFontChoice(choice) }
    }

    fun setMushafEdition(edition: MushafEdition) {
        preferencesDataStore.saveMushafEditionImmediately(edition)
        prefetchAdjacentPages(_currentPage.value, edition)
        _statusMessage.value = "تم التبديل إلى: ${edition.titleAr}"
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun asLegacyAyah(ayah: MushafPageAyah): Ayah {
        return Ayah(
            numberInSurah = ayah.numberInSurah,
            textUthmani = ayah.textUthmani,
            page = ayah.page,
            juz = ayah.juz
        )
    }

    override fun onCleared() {
        sleepTimerJob?.cancel()
        bismillahPauseJob?.cancel()
        controllerFuture?.let { MediaController.releaseFuture(it) }
        super.onCleared()
    }
}
