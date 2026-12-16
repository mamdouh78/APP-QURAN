package com.rafiq.quran.ui.recitation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rafiq.quran.audio.QuranSpeechRecognizerManager
import com.rafiq.quran.audio.SpeechRecognitionState
import com.rafiq.quran.data.model.Ayah
import com.rafiq.quran.data.model.MadinahPageLine
import com.rafiq.quran.data.model.SurahDirectoryItem
import com.rafiq.quran.data.offline.MushafDownloadManager
import com.rafiq.quran.data.repository.QuranRepository
import com.rafiq.quran.domain.recitation.LiveRecitationProgress
import com.rafiq.quran.domain.recitation.QuranTextComparator
import com.rafiq.quran.domain.recitation.RecitationSessionSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

enum class RecitationTargetMode(val titleAr: String) {
    PAGE("صفحة من المصحف"),
    SURAH("سورة كاملة"),
    RANGE("نطاق آيات")
}

enum class RecitationInputMode(val titleAr: String) {
    VOICE("التسميع بالصوت"),
    TYPING("التسميع بالكتابة")
}

enum class RecitationViewMode(val titleAr: String) {
    MUSHAF_PAGE("صفحة المصحف"),
    DETAILED_DIFF("التحليل التفصيلي")
}

data class RecitationUiState(
    val surahDirectory: List<SurahDirectoryItem> = emptyList(),
    val surahSearchQuery: String = "",
    val availablePages: List<Int> = emptyList(),
    val targetMode: RecitationTargetMode = RecitationTargetMode.PAGE,
    val inputMode: RecitationInputMode = RecitationInputMode.VOICE,
    val recitationViewMode: RecitationViewMode = RecitationViewMode.MUSHAF_PAGE,
    val selectedSurahNumber: Int = 53,
    val selectedSurahNameAr: String = "النجم",
    val selectedSurahAyahCount: Int = 62,
    val startAyah: Int = 1,
    val endAyah: Int = 62,
    val selectedPage: Int = 526,
    val targetAyahs: List<Pair<String, Ayah>> = emptyList(),
    val madinahLines: List<MadinahPageLine>? = null,
    val hintedAyahKeys: Set<String> = emptySet(),
    val isLoadingTarget: Boolean = false,
    val targetErrorMessage: String? = null,
    val hideOriginalText: Boolean = true,
    val transcriptInput: String = "",
    val liveCombinedTranscript: String = "",
    val liveProgress: LiveRecitationProgress? = null,
    val speechState: SpeechRecognitionState = SpeechRecognitionState(),
    val summary: RecitationSessionSummary? = null,
    val hasMicPermission: Boolean = false
)

@HiltViewModel
class RecitationViewModel @Inject constructor(
    private val repository: QuranRepository,
    private val mushafDownloadManager: MushafDownloadManager,
    private val speechManager: QuranSpeechRecognizerManager
) : ViewModel() {

    private val allSurahDirectory = repository.getSurahDirectory()
    private val allPages = repository.getAvailablePages()

    private val _surahSearchQuery = MutableStateFlow("")
    private val _targetMode = MutableStateFlow(RecitationTargetMode.PAGE)
    private val _inputMode = MutableStateFlow(RecitationInputMode.VOICE)
    private val _recitationViewMode = MutableStateFlow(RecitationViewMode.MUSHAF_PAGE)
    private val _selectedSurahNumber = MutableStateFlow(53)
    private val _startAyah = MutableStateFlow(1)
    private val _endAyah = MutableStateFlow(62)
    private val _selectedPage = MutableStateFlow(526)
    private val _targetAyahs = MutableStateFlow<List<Pair<String, Ayah>>>(emptyList())
    private val _madinahLines = MutableStateFlow<List<MadinahPageLine>?>(null)
    private val _hintedAyahKeys = MutableStateFlow<Set<String>>(emptySet())
    private val _isLoadingTarget = MutableStateFlow(false)
    private val _targetErrorMessage = MutableStateFlow<String?>(null)
    private val _hideOriginalText = MutableStateFlow(true)
    private val _transcriptInput = MutableStateFlow("")
    private val _summary = MutableStateFlow<RecitationSessionSummary?>(null)
    private val _hasMicPermission = MutableStateFlow(false)

    init {
        loadTargetAyahs()
    }

    private val partialTranscriptFlow: Flow<String> = speechManager.state
        .map { it.partialTranscript }
        .distinctUntilChanged()

    private val liveComparisonFlow: Flow<Pair<String, LiveRecitationProgress?>> = combine(
        _targetAyahs,
        _transcriptInput,
        partialTranscriptFlow
    ) { targets, transcript, partial ->
        val combined = buildString {
            if (transcript.isNotBlank()) append(transcript.trim())
            if (partial.isNotBlank()) {
                if (isNotEmpty()) append(" ")
                append(partial.trim())
            }
        }
        Triple(targets, combined, targets.isNotEmpty())
    }
        .distinctUntilChanged()
        .map { (targets, combined, hasTargets) ->
            val progress = if (hasTargets) {
                QuranTextComparator.compareLiveWordByWord(targets, combined)
            } else {
                null
            }
            combined to progress
        }
        .flowOn(Dispatchers.Default)

    private val filteredDirectoryFlow: Flow<List<SurahDirectoryItem>> = _surahSearchQuery
        .map { query ->
            val clean = query.trim()
            if (clean.isBlank()) {
                allSurahDirectory
            } else {
                allSurahDirectory.filter {
                    it.nameAr.contains(clean) || it.number.toString() == clean
                }
            }
        }
        .distinctUntilChanged()

    val uiState: StateFlow<RecitationUiState> = combine(
        _surahSearchQuery,
        filteredDirectoryFlow,
        _targetMode,
        _inputMode,
        _selectedSurahNumber,
        _startAyah,
        _endAyah
    ) { searchQuery, filteredDirectory, targetMode, inputMode, surahNum, startAyah, endAyah ->
        Triple(searchQuery, filteredDirectory, Triple(targetMode, inputMode, Triple(surahNum, startAyah, endAyah)))
    }.combine(_selectedPage) { t3, page ->
        t3 to page
    }.combine(_targetAyahs) { pair, targets ->
        pair to targets
    }.combine(_isLoadingTarget) { pair, isLoading ->
        pair to isLoading
    }.combine(_targetErrorMessage) { pair, targetError ->
        pair to targetError
    }.combine(_hideOriginalText) { pair, hideOriginal ->
        pair to hideOriginal
    }.combine(liveComparisonFlow) { pair, comparison ->
        pair to comparison
    }.combine(speechManager.state) { pair, speechState ->
        pair to speechState
    }.combine(_summary) { pair, summary ->
        pair to summary
    }.combine(_hasMicPermission) { pair, hasPerm ->
        pair to hasPerm
    }.combine(_madinahLines) { pair, lines ->
        pair to lines
    }.combine(_recitationViewMode) { pair, viewMode ->
        pair to viewMode
    }.combine(_hintedAyahKeys) { nested, hintedKeys ->
        val part1 = nested.first
        val viewMode = nested.second

        val part2 = part1.first
        val lines = part1.second

        val part3 = part2.first
        val hasPerm = part2.second

        val part4 = part3.first
        val summary = part3.second

        val part5 = part4.first
        val speechState = part4.second

        val part6 = part5.first
        val comparison = part5.second

        val part7 = part6.first
        val hideOriginal = part6.second

        val part8 = part7.first
        val targetError = part7.second

        val part9 = part8.first
        val isLoading = part8.second

        val part10 = part9.first
        val targets = part9.second

        val part11 = part10.first
        val page = part10.second

        val q = part11.first
        val filteredDir = part11.second.first
        val tMode = part11.second.second.first
        val iMode = part11.second.second.second.first
        val sNum = part11.second.second.second.second.first
        val sAyah = part11.second.second.second.second.second.first
        val eAyah = part11.second.second.second.second.second.second

        val surahEntry = allSurahDirectory.firstOrNull { it.number == sNum } ?: allSurahDirectory.first()

        RecitationUiState(
            surahDirectory = filteredDir,
            surahSearchQuery = q,
            availablePages = allPages,
            targetMode = tMode,
            inputMode = iMode,
            recitationViewMode = viewMode,
            selectedSurahNumber = sNum,
            selectedSurahNameAr = surahEntry.nameAr,
            selectedSurahAyahCount = surahEntry.ayahCount,
            startAyah = sAyah,
            endAyah = eAyah,
            selectedPage = page,
            targetAyahs = targets,
            madinahLines = lines,
            hintedAyahKeys = hintedKeys,
            isLoadingTarget = isLoading,
            targetErrorMessage = targetError,
            hideOriginalText = hideOriginal,
            transcriptInput = comparison.first,
            liveCombinedTranscript = comparison.first,
            liveProgress = comparison.second,
            speechState = speechState,
            summary = summary,
            hasMicPermission = hasPerm
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RecitationUiState(
            surahDirectory = allSurahDirectory,
            availablePages = allPages
        )
    )

    private fun loadTargetAyahs() {
        val mode = _targetMode.value
        val surahNum = _selectedSurahNumber.value
        val pageNum = _selectedPage.value

        viewModelScope.launch {
            _isLoadingTarget.value = true
            _targetErrorMessage.value = null

            val resolved: List<Pair<String, Ayah>> = when (mode) {
                RecitationTargetMode.SURAH,
                RecitationTargetMode.RANGE -> {
                    _madinahLines.value = null
                    val surahEntry = allSurahDirectory.firstOrNull { it.number == surahNum }
                    val ayahs = mushafDownloadManager.getSurahAyahs(surahNum)
                    val safeStart = _startAyah.value.coerceIn(1, ayahs.size.coerceAtLeast(1))
                    val safeEnd = _endAyah.value.coerceIn(safeStart, ayahs.size.coerceAtLeast(safeStart))
                    _startAyah.value = safeStart
                    _endAyah.value = safeEnd
                    val surahName = surahEntry?.nameAr ?: "سورة $surahNum"
                    ayahs.filter { it.numberInSurah in safeStart..safeEnd }.map { surahName to it }
                }

                RecitationTargetMode.PAGE -> {
                    val lines = mushafDownloadManager.getCachedMadinah15LinesSync(pageNum)
                        ?: mushafDownloadManager.getMadinah15LinePage(pageNum)
                    _madinahLines.value = lines

                    val pageData = mushafDownloadManager.getPage(pageNum)
                    val primarySurahNum = pageData.ayahs.firstOrNull()?.surahNumber ?: pageData.primarySurahNumber
                    if (primarySurahNum in 1..114) {
                        _selectedSurahNumber.value = primarySurahNum
                    }

                    if (pageData.ayahs.isNotEmpty()) {
                        pageData.ayahs.map {
                            it.surahNameAr to Ayah(
                                numberInSurah = it.numberInSurah,
                                textUthmani = it.textUthmani,
                                page = it.page,
                                juz = it.juz
                            )
                        }
                    } else {
                        val fallbackSurah = mushafDownloadManager.getSurahAyahs(pageData.primarySurahNumber)
                        val surahName = pageData.primarySurahNameAr
                        fallbackSurah.filter { it.page == pageNum }.map { surahName to it }
                    }
                }
            }

            if (resolved.isEmpty()) {
                _targetErrorMessage.value = "تعذر تحميل آيات هذا النطاق. تأكد من الاتصال بالإنترنت أو نزّل المصحف الكامل."
            }
            _targetAyahs.value = resolved
            _isLoadingTarget.value = false
        }
    }

    fun setSurahSearchQuery(query: String) {
        _surahSearchQuery.value = query
    }

    fun setMicPermissionGranted(granted: Boolean) {
        _hasMicPermission.value = granted
    }

    fun selectTargetMode(mode: RecitationTargetMode) {
        _targetMode.value = mode
        if (mode == RecitationTargetMode.SURAH) {
            val entry = allSurahDirectory.firstOrNull { it.number == _selectedSurahNumber.value }
            _startAyah.value = 1
            _endAyah.value = entry?.ayahCount ?: 1
        }
        resetSession()
        loadTargetAyahs()
    }

    fun selectInputMode(mode: RecitationInputMode) {
        _inputMode.value = mode
        if (mode == RecitationInputMode.TYPING && uiState.value.speechState.isListening) {
            speechManager.stopListening()
        }
    }

    fun selectSurah(surahNumber: Int) {
        val entry = allSurahDirectory.firstOrNull { it.number == surahNumber } ?: return
        _selectedSurahNumber.value = entry.number
        _startAyah.value = 1
        _endAyah.value = entry.ayahCount
        if (_targetMode.value == RecitationTargetMode.PAGE) {
            _selectedPage.value = entry.startPage
        }
        resetSession()
        loadTargetAyahs()
    }

    fun updateAyahRange(start: Int, end: Int) {
        val entry = allSurahDirectory.firstOrNull { it.number == _selectedSurahNumber.value }
        val maxAyah = entry?.ayahCount ?: 1
        val safeStart = start.coerceIn(1, maxAyah)
        val safeEnd = end.coerceIn(safeStart, maxAyah)
        _startAyah.value = safeStart
        _endAyah.value = safeEnd
        _targetMode.value = if (safeStart == 1 && safeEnd == maxAyah) {
            RecitationTargetMode.SURAH
        } else {
            RecitationTargetMode.RANGE
        }
        resetSession()
        loadTargetAyahs()
    }

    fun selectPage(page: Int) {
        _targetMode.value = RecitationTargetMode.PAGE
        _selectedPage.value = page.coerceIn(1, 604)
        resetSession()
        loadTargetAyahs()
    }

    fun toggleHideOriginalText() {
        _hideOriginalText.value = !_hideOriginalText.value
    }

    fun updateTranscriptInput(value: String) {
        _transcriptInput.value = value
    }

    fun startVoiceRecitation() {
        speechManager.clearError()
        speechManager.startListening(
            onPartialResult = {},
            onFinalResult = { candidates ->
                val targets = _targetAyahs.value
                val revealed = uiState.value.liveProgress?.revealedCount ?: 0
                val chosen = QuranTextComparator.pickBestHypothesis(
                    targets = targets,
                    candidates = candidates,
                    alreadyRevealedCount = revealed
                )
                if (chosen.isNotBlank()) {
                    val combined = buildString {
                        if (_transcriptInput.value.isNotBlank()) {
                            append(_transcriptInput.value.trim())
                            append(" ")
                        }
                        append(chosen.trim())
                    }
                    _transcriptInput.value = combined
                }
            }
        )
    }

    fun stopVoiceRecitation() {
        val partial = speechManager.state.value.partialTranscript.trim()
        if (partial.isNotBlank()) {
            _transcriptInput.value = buildString {
                if (_transcriptInput.value.isNotBlank()) {
                    append(_transcriptInput.value.trim())
                    append(" ")
                }
                append(partial)
            }
        }
        speechManager.stopListening()
        evaluateRecitation()
    }

    fun evaluateRecitation() {
        val state = uiState.value
        val candidateText = state.liveCombinedTranscript
        if (candidateText.isBlank() || state.targetAyahs.isEmpty()) return

        val targets = state.targetAyahs
        viewModelScope.launch {
            val result = withContext(Dispatchers.Default) {
                QuranTextComparator.compareSession(
                    targets = targets,
                    userTranscript = candidateText
                )
            }
            _summary.value = result
        }
    }

    fun resetSession() {
        if (uiState.value.speechState.isListening) {
            speechManager.stopListening()
        }
        speechManager.clearError()
        _transcriptInput.value = ""
        _hintedAyahKeys.value = emptySet()
        _summary.value = null
    }

    fun setRecitationViewMode(mode: RecitationViewMode) {
        _recitationViewMode.value = mode
    }

    fun nextPage() {
        val next = (_selectedPage.value + 1).coerceAtMost(604)
        selectPage(next)
    }

    fun prevPage() {
        val prev = (_selectedPage.value - 1).coerceAtLeast(1)
        selectPage(prev)
    }

    fun revealNextAyah() {
        val targets = _targetAyahs.value
        val progress = uiState.value.liveProgress
        val revealedWords = progress?.revealedCount ?: 0
        var wordCounter = 0
        for ((_, ayah) in targets) {
            val words = ayah.textUthmani.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            val nextCounter = wordCounter + words.size
            if (nextCounter > revealedWords) {
                val remaining = words.drop((revealedWords - wordCounter).coerceAtLeast(0))
                if (remaining.isNotEmpty()) {
                    val added = remaining.joinToString(" ")
                    val cur = _transcriptInput.value.trim()
                    _transcriptInput.value = if (cur.isBlank()) added else "$cur $added"
                }
                break
            }
            wordCounter = nextCounter
        }
    }

    fun toggleAyahHint(ayahKey: String) {
        val current = _hintedAyahKeys.value
        _hintedAyahKeys.value = if (ayahKey in current) current - ayahKey else current + ayahKey
    }

    override fun onCleared() {
        speechManager.destroy()
        super.onCleared()
    }
}
