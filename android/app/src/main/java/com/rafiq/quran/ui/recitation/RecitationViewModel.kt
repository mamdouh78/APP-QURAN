package com.rafiq.quran.ui.recitation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rafiq.quran.audio.QuranSpeechRecognizerManager
import com.rafiq.quran.audio.SpeechRecognitionState
import com.rafiq.quran.data.model.Ayah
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
    SURAH("سورة كاملة"),
    RANGE("نطاق آيات"),
    PAGE("صفحة من المصحف")
}

enum class RecitationInputMode(val titleAr: String) {
    VOICE("التسميع بالصوت"),
    TYPING("التسميع بالكتابة")
}

data class RecitationUiState(
    val surahDirectory: List<SurahDirectoryItem> = emptyList(),
    val surahSearchQuery: String = "",
    val availablePages: List<Int> = emptyList(),
    val targetMode: RecitationTargetMode = RecitationTargetMode.SURAH,
    val inputMode: RecitationInputMode = RecitationInputMode.VOICE,
    val selectedSurahNumber: Int = 112,
    val selectedSurahNameAr: String = "الإخلاص",
    val selectedSurahAyahCount: Int = 4,
    val startAyah: Int = 1,
    val endAyah: Int = 4,
    val selectedPage: Int = 604,
    val targetAyahs: List<Pair<String, Ayah>> = emptyList(),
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
    private val _targetMode = MutableStateFlow(RecitationTargetMode.SURAH)
    private val _inputMode = MutableStateFlow(RecitationInputMode.VOICE)
    private val _selectedSurahNumber = MutableStateFlow(112)
    private val _startAyah = MutableStateFlow(1)
    private val _endAyah = MutableStateFlow(4)
    private val _selectedPage = MutableStateFlow(604)
    private val _targetAyahs = MutableStateFlow<List<Pair<String, Ayah>>>(emptyList())
    private val _isLoadingTarget = MutableStateFlow(false)
    private val _targetErrorMessage = MutableStateFlow<String?>(null)
    private val _hideOriginalText = MutableStateFlow(true)
    private val _transcriptInput = MutableStateFlow("")
    private val _summary = MutableStateFlow<RecitationSessionSummary?>(null)
    private val _hasMicPermission = MutableStateFlow(false)

    init {
        loadTargetAyahs()
    }

    // عزل حساب المقارنة عن اهتزازات مستوى الصوت rmsDb وتشغيله على Dispatchers.Default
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
        _endAyah,
        _selectedPage,
        _targetAyahs,
        _isLoadingTarget,
        _targetErrorMessage,
        _hideOriginalText,
        _transcriptInput,
        liveComparisonFlow,
        speechManager.state,
        _summary,
        _hasMicPermission
    ) { values ->
        val searchQuery = values[0] as String
        @Suppress("UNCHECKED_CAST")
        val filteredDirectory = values[1] as List<SurahDirectoryItem>
        val targetMode = values[2] as RecitationTargetMode
        val inputMode = values[3] as RecitationInputMode
        val surahNum = values[4] as Int
        val startAyah = values[5] as Int
        val endAyah = values[6] as Int
        val page = values[7] as Int
        @Suppress("UNCHECKED_CAST")
        val targets = values[8] as List<Pair<String, Ayah>>
        val isLoading = values[9] as Boolean
        val targetError = values[10] as String?
        val hideOriginal = values[11] as Boolean
        val transcript = values[12] as String
        @Suppress("UNCHECKED_CAST")
        val comparison = values[13] as Pair<String, LiveRecitationProgress?>
        val speechState = values[14] as SpeechRecognitionState
        val summary = values[15] as RecitationSessionSummary?
        val hasPerm = values[16] as Boolean

        val surahEntry = allSurahDirectory.firstOrNull { it.number == surahNum } ?: allSurahDirectory.first()

        RecitationUiState(
            surahDirectory = filteredDirectory,
            surahSearchQuery = searchQuery,
            availablePages = allPages,
            targetMode = targetMode,
            inputMode = inputMode,
            selectedSurahNumber = surahNum,
            selectedSurahNameAr = surahEntry.nameAr,
            selectedSurahAyahCount = surahEntry.ayahCount,
            startAyah = startAyah,
            endAyah = endAyah,
            selectedPage = page,
            targetAyahs = targets,
            isLoadingTarget = isLoading,
            targetErrorMessage = targetError,
            hideOriginalText = hideOriginal,
            transcriptInput = transcript,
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
                    val pageData = mushafDownloadManager.getPage(pageNum)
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
            onPartialResult = {
                // التحديث اللحظي يمر عبر partialTranscriptFlow المحسّن مباشرة
            },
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
        _summary.value = null
    }

    override fun onCleared() {
        speechManager.destroy()
        super.onCleared()
    }
}
