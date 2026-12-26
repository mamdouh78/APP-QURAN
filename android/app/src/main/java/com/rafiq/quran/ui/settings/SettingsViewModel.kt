package com.rafiq.quran.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rafiq.quran.data.model.AppColorTheme
import com.rafiq.quran.data.model.AppThemeMode
import com.rafiq.quran.data.model.CalculationMethod
import com.rafiq.quran.data.model.DownloadedSurahFile
import com.rafiq.quran.data.model.IslamicPatternStyle
import com.rafiq.quran.data.model.MushafDownloadState
import com.rafiq.quran.data.model.MushafEdition
import com.rafiq.quran.data.model.PrayerSettings
import com.rafiq.quran.data.model.QuranFontChoice
import com.rafiq.quran.data.model.TafsirBook
import com.rafiq.quran.data.model.UserPreferences
import com.rafiq.quran.data.offline.MushafDownloadManager
import com.rafiq.quran.data.offline.OfflineAudioManager
import com.rafiq.quran.data.offline.TafsirDownloadManager
import com.rafiq.quran.data.offline.TafsirDownloadState
import com.rafiq.quran.data.preferences.AppPreferencesDataStore
import com.rafiq.quran.data.preferences.PrayerPreferencesDataStore
import com.rafiq.quran.data.preferences.TasbihPreferencesDataStore
import com.rafiq.quran.data.repository.QuranRepository
import com.rafiq.quran.prayer.NextPrayerNotificationService
import com.rafiq.quran.sensors.AmbientLightMonitor
import com.rafiq.quran.sensors.AmbientLightReading
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

data class SettingsUiState(
    val userPrefs: UserPreferences = AppPreferencesDataStore.DEFAULT_PREFERENCES,
    val prayerSettings: PrayerSettings = PrayerSettings(),
    val mushafDownloadState: MushafDownloadState = MushafDownloadState(),
    val tafsirBooks: List<TafsirBook> = emptyList(),
    val tafsirDownloadState: TafsirDownloadState = TafsirDownloadState(),
    val downloadedAudioFiles: List<DownloadedSurahFile> = emptyList(),
    val totalAudioSizeMb: Double = 0.0,
    val mushafSizeMb: Double = 0.0,
    val tafsirSizeMb: Double = 0.0,
    val cacheSizeMb: Double = 0.0,
    val totalUsedStorageMb: Double = 0.0,
    val ambientLight: AmbientLightReading = AmbientLightReading(),
    val isCompressingAudio: Boolean = false,
    val compressionStatusText: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appPreferences: AppPreferencesDataStore,
    private val prayerPreferences: PrayerPreferencesDataStore,
    private val tasbihPreferences: TasbihPreferencesDataStore,
    private val repository: QuranRepository,
    private val mushafDownloadManager: MushafDownloadManager,
    private val offlineAudioManager: OfflineAudioManager,
    private val tafsirDownloadManager: TafsirDownloadManager,
    private val ambientLightMonitor: AmbientLightMonitor
) : ViewModel() {

    private val storageRefreshTick = MutableStateFlow(0L)
    private val compressionResultMessage = MutableStateFlow<String?>(null)

    private data class ExtraSettingsState(
        val isCompressing: Boolean,
        val progressText: String?,
        val resultText: String?,
        val tafsirDl: TafsirDownloadState
    )

    val uiState: StateFlow<SettingsUiState> = combine(
        combine(
            appPreferences.userPreferencesFlow,
            prayerPreferences.prayerSettingsFlow,
            mushafDownloadManager.downloadState,
            offlineAudioManager.downloadedFiles,
            ambientLightMonitor.observeAmbientLux()
        ) { userPrefs, prayerSettings, mushafDl, audioFiles, lightReading ->
            SettingsUiState(
                userPrefs = userPrefs,
                prayerSettings = prayerSettings,
                mushafDownloadState = mushafDl,
                downloadedAudioFiles = audioFiles,
                totalAudioSizeMb = audioFiles.sumOf { it.sizeBytes } / (1024.0 * 1024.0),
                ambientLight = lightReading
            )
        },
        combine(
            offlineAudioManager.isCompressing,
            offlineAudioManager.compressionProgressText,
            compressionResultMessage,
            tafsirDownloadManager.state,
            storageRefreshTick
        ) { isCompressing, progressText, resultText, tafsirDl, _ ->
            ExtraSettingsState(
                isCompressing = isCompressing,
                progressText = progressText,
                resultText = resultText,
                tafsirDl = tafsirDl
            )
        }
    ) { base, extra ->
        val mushafDir = File(context.filesDir, "mushaf_pages")
        val mushafMb = directorySizeBytes(mushafDir) / (1024.0 * 1024.0)
        val tafsirMb = tafsirDownloadManager.totalDownloadedSizeBytes() / (1024.0 * 1024.0)
        val cacheBytes = directorySizeBytes(context.cacheDir) +
            (context.externalCacheDir?.let { directorySizeBytes(it) } ?: 0L)
        val cacheMb = cacheBytes / (1024.0 * 1024.0)
        val totalMb = base.totalAudioSizeMb + mushafMb + tafsirMb + cacheMb
        base.copy(
            tafsirBooks = repository.getTafsirBooks(),
            tafsirDownloadState = extra.tafsirDl,
            mushafSizeMb = mushafMb,
            tafsirSizeMb = tafsirMb,
            cacheSizeMb = cacheMb,
            totalUsedStorageMb = totalMb,
            isCompressingAudio = extra.isCompressing,
            compressionStatusText = extra.progressText ?: extra.resultText
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = SettingsUiState(
            userPrefs = appPreferences.getInitialPreferencesSync(),
            tafsirBooks = repository.getTafsirBooks(),
            ambientLight = AmbientLightReading(hasSensor = ambientLightMonitor.hasLightSensor())
        )
    )

    private fun directorySizeBytes(dir: File): Long {
        if (!dir.exists()) return 0L
        if (dir.isFile) return dir.length()
        return dir.listFiles()?.sumOf { directorySizeBytes(it) } ?: 0L
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { appPreferences.setThemeMode(mode) }
    }

    fun setColorTheme(colorTheme: AppColorTheme) {
        viewModelScope.launch { appPreferences.setColorTheme(colorTheme) }
    }

    fun setFontChoice(choice: QuranFontChoice) {
        viewModelScope.launch { appPreferences.setFontChoice(choice) }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { appPreferences.setFontScale(scale) }
    }

    fun setIslamicPatternEnabled(enabled: Boolean) {
        viewModelScope.launch { appPreferences.setIslamicPatternEnabled(enabled) }
    }

    fun setIslamicPatternStyle(style: IslamicPatternStyle) {
        viewModelScope.launch { appPreferences.setIslamicPatternStyle(style) }
    }

    fun setMushafEdition(edition: MushafEdition) {
        appPreferences.saveMushafEditionImmediately(edition)
    }

    fun setAutoNightModeEnabled(enabled: Boolean) {
        viewModelScope.launch { appPreferences.setAutoNightModeEnabled(enabled) }
    }

    fun setAutoNightLuxThreshold(lux: Float) {
        viewModelScope.launch { appPreferences.setAutoNightLuxThreshold(lux) }
    }

    fun setKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch { appPreferences.setKeepScreenOn(enabled) }
    }

    fun setHapticPageTurn(enabled: Boolean) {
        viewModelScope.launch { appPreferences.setHapticPageTurn(enabled) }
    }

    fun setAutoFullScreenOnRead(enabled: Boolean) {
        viewModelScope.launch { appPreferences.setAutoFullScreenOnRead(enabled) }
    }

    fun setWifiOnlyDownload(enabled: Boolean) {
        viewModelScope.launch { appPreferences.setWifiOnlyDownload(enabled) }
    }

    fun setAutoCacheAfterListen(enabled: Boolean) {
        viewModelScope.launch { appPreferences.setAutoCacheAfterListen(enabled) }
    }

    fun setAudioDataSaverEnabled(enabled: Boolean) {
        viewModelScope.launch { appPreferences.setAudioDataSaverEnabled(enabled) }
    }

    fun setAutoPlayBismillah(enabled: Boolean) {
        viewModelScope.launch { appPreferences.setAutoPlayBismillah(enabled) }
    }

    fun setAutoPlayIstiadhah(enabled: Boolean) {
        viewModelScope.launch { appPreferences.setAutoPlayIstiadhah(enabled) }
    }

    fun compressSavedSurahsNow() {
        if (offlineAudioManager.isCompressing.value) return
        viewModelScope.launch {
            compressionResultMessage.value = null
            val (count, savedMb) = offlineAudioManager.compressExistingCachedSurahs()
            compressionResultMessage.value = if (count > 0) {
                "✓ تم ضغط $count سورة وتوفير ${"%.1f".format(savedMb)} ميجابايت بنجاح"
            } else {
                "✓ جميع التلاوات المحفوظة مضغوطة أو بالحجم الأمثل بالفعل"
            }
            storageRefreshTick.value += 1
        }
    }

    fun downloadFullMushaf() {
        viewModelScope.launch {
            mushafDownloadManager.downloadFullMushaf()
            storageRefreshTick.value += 1
        }
    }

    fun deleteFullMushaf() {
        mushafDownloadManager.deleteFullMushaf()
        storageRefreshTick.value += 1
    }

    fun deleteSurah(qariId: String, surahNumber: Int) {
        offlineAudioManager.deleteCachedSurah(qariId, surahNumber)
        storageRefreshTick.value += 1
    }

    fun deleteQariDownloads(qariId: String) {
        offlineAudioManager.deleteQariDownloads(qariId)
        storageRefreshTick.value += 1
    }

    fun deleteAllAudio() {
        offlineAudioManager.deleteAllCachedSurahs()
        storageRefreshTick.value += 1
    }

    fun selectTafsirBook(bookId: String) {
        viewModelScope.launch { appPreferences.setSelectedTafsirBook(bookId) }
    }

    fun downloadTafsirBook(bookId: String) {
        viewModelScope.launch {
            tafsirDownloadManager.downloadFullBook(bookId)
            storageRefreshTick.value += 1
        }
    }

    fun deleteTafsirBook(bookId: String) {
        tafsirDownloadManager.deleteBook(bookId)
        storageRefreshTick.value += 1
    }

    fun clearAllCache() {
        viewModelScope.launch(Dispatchers.IO) {
            offlineAudioManager.deleteAllCachedSurahs()
            mushafDownloadManager.deleteFullMushaf()
            tafsirDownloadManager.clearAllTafsirs()
            context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
            context.externalCacheDir?.listFiles()?.forEach { it.deleteRecursively() }
            storageRefreshTick.value += 1
        }
    }

    fun setFlipToSilence(enabled: Boolean) {
        viewModelScope.launch { prayerPreferences.setFlipToSilenceEnabled(enabled) }
    }

    fun setFlashWithAdhan(enabled: Boolean) {
        viewModelScope.launch { prayerPreferences.setFlashWithAdhanEnabled(enabled) }
    }

    fun setVibrateWithAdhan(enabled: Boolean) {
        viewModelScope.launch { prayerPreferences.setVibrateWithAdhanEnabled(enabled) }
    }

    fun setShortTwoTakbirs(enabled: Boolean) {
        viewModelScope.launch { prayerPreferences.setShortTwoTakbirsOnly(enabled) }
    }

    fun setShowNextPrayerNotification(enabled: Boolean) {
        viewModelScope.launch {
            prayerPreferences.setShowNextPrayerNotification(enabled)
            NextPrayerNotificationService.refresh(context, enabled)
        }
    }

    fun setCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch { prayerPreferences.setCalculationMethod(method) }
    }

    fun resetTasbihCounter() {
        viewModelScope.launch { tasbihPreferences.resetCurrentCount() }
    }
}
