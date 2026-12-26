package com.rafiq.quran.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.rafiq.quran.data.model.AdhkarReminderConfig
import com.rafiq.quran.data.model.AppColorTheme
import com.rafiq.quran.data.model.AppThemeMode
import com.rafiq.quran.data.model.FavoriteAyah
import com.rafiq.quran.data.model.IslamicPatternStyle
import com.rafiq.quran.data.model.KhatmahPlan
import com.rafiq.quran.data.model.LastReadPosition
import com.rafiq.quran.data.model.MushafEdition
import com.rafiq.quran.data.model.QuranFontChoice
import com.rafiq.quran.data.model.UserPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "rafiq_preferences")

@Singleton
class AppPreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")
        val LAST_READ_PAGE = intPreferencesKey("last_read_page")
        val LAST_READ_UPDATED_AT = longPreferencesKey("last_read_updated_at")
        val LAST_LISTENED_SURAH = intPreferencesKey("last_listened_surah")
        val SELECTED_QARI_ID = stringPreferencesKey("selected_qari_id")
        val SELECTED_TAFSIR_ID = stringPreferencesKey("selected_tafsir_id")
        val WIFI_ONLY_DOWNLOAD = booleanPreferencesKey("wifi_only_download")
        val AUTO_CACHE_AFTER_LISTEN = booleanPreferencesKey("auto_cache_after_listen")
        val AUDIO_DATA_SAVER = booleanPreferencesKey("audio_data_saver")
        val AUTO_PLAY_BISMILLAH = booleanPreferencesKey("auto_play_bismillah")
        val AUTO_PLAY_ISTIADHAH = booleanPreferencesKey("auto_play_istiadhah")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val HAPTIC_PAGE_TURN = booleanPreferencesKey("haptic_page_turn")
        val AUTO_FULLSCREEN_READ = booleanPreferencesKey("auto_fullscreen_read")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val COLOR_THEME = stringPreferencesKey("color_theme")
        val FONT_CHOICE = stringPreferencesKey("font_choice")
        val ISLAMIC_PATTERN = booleanPreferencesKey("islamic_pattern")
        val ISLAMIC_PATTERN_STYLE = stringPreferencesKey("islamic_pattern_style")
        val MUSHAF_EDITION = stringPreferencesKey("mushaf_edition")
        val AUTO_NIGHT_MODE = booleanPreferencesKey("auto_night_mode")
        val AUTO_NIGHT_LUX_THRESHOLD = floatPreferencesKey("auto_night_lux_threshold")
        val KHATMAH_ENABLED = booleanPreferencesKey("khatmah_enabled")
        val KHATMAH_START_EPOCH_DAY = longPreferencesKey("khatmah_start_epoch_day")
        val KHATMAH_TARGET_EPOCH_DAY = longPreferencesKey("khatmah_target_epoch_day")
        val KHATMAH_START_PAGE = intPreferencesKey("khatmah_start_page")
        val KHATMAH_COMPLETED_TODAY = intPreferencesKey("khatmah_completed_today")
        val KHATMAH_LAST_LOG_EPOCH_DAY = longPreferencesKey("khatmah_last_log_epoch_day")
        val KHATMAH_REMINDER_ENABLED = booleanPreferencesKey("khatmah_reminder_enabled")
        val KHATMAH_REMINDER_HOUR = intPreferencesKey("khatmah_reminder_hour")
        val KHATMAH_REMINDER_MINUTE = intPreferencesKey("khatmah_reminder_minute")
        val KHATMAH_REMINDER_MESSAGE = stringPreferencesKey("khatmah_reminder_message")
        val KHATMAH_REMINDER_DAYS = stringSetPreferencesKey("khatmah_reminder_days")
        val MORNING_ADHKAR_ENABLED = booleanPreferencesKey("morning_adhkar_enabled")
        val MORNING_ADHKAR_HOUR = intPreferencesKey("morning_adhkar_hour")
        val MORNING_ADHKAR_MINUTE = intPreferencesKey("morning_adhkar_minute")
        val EVENING_ADHKAR_ENABLED = booleanPreferencesKey("evening_adhkar_enabled")
        val EVENING_ADHKAR_HOUR = intPreferencesKey("evening_adhkar_hour")
        val EVENING_ADHKAR_MINUTE = intPreferencesKey("evening_adhkar_minute")
        val FAVORITE_AYAHS_JSON = stringPreferencesKey("favorite_ayahs_json")
        val FAVORITE_QARI_IDS = stringSetPreferencesKey("favorite_qari_ids")
    }

    private val favoritesJson = Json { ignoreUnknownKeys = true }
    private val syncPrefs = context.getSharedPreferences("rafiq_preferences_sync", Context.MODE_PRIVATE)
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _mushafEditionSync = MutableStateFlow(
        MushafEdition.fromId(syncPrefs.getString("mushaf_edition", null))
    )

    fun getSavedMushafEditionSync(): MushafEdition = _mushafEditionSync.value

    fun getInitialPreferencesSync(): UserPreferences =
        DEFAULT_PREFERENCES.copy(mushafEdition = _mushafEditionSync.value)

    val lastReadPositionFlow: Flow<LastReadPosition> = context.dataStore.data.map { prefs ->
        LastReadPosition(
            surahNumber = (prefs[Keys.LAST_READ_SURAH] ?: 1).coerceIn(1, 114),
            ayahNumber = (prefs[Keys.LAST_READ_AYAH] ?: 1).coerceAtLeast(1),
            pageNumber = (prefs[Keys.LAST_READ_PAGE] ?: 1).coerceIn(1, 604),
            updatedAtMillis = prefs[Keys.LAST_READ_UPDATED_AT] ?: 0L
        )
    }

    val khatmahPlanFlow: Flow<KhatmahPlan> = context.dataStore.data.map { prefs ->
        val today = LocalDate.now().toEpochDay()
        KhatmahPlan(
            isEnabled = prefs[Keys.KHATMAH_ENABLED] ?: true,
            startDateEpochDay = prefs[Keys.KHATMAH_START_EPOCH_DAY] ?: today,
            targetDateEpochDay = prefs[Keys.KHATMAH_TARGET_EPOCH_DAY] ?: (today + 30L),
            startPage = (prefs[Keys.KHATMAH_START_PAGE] ?: 1).coerceIn(1, 604),
            completedPagesToday = (prefs[Keys.KHATMAH_COMPLETED_TODAY] ?: 0).coerceAtLeast(0),
            lastLogDateEpochDay = prefs[Keys.KHATMAH_LAST_LOG_EPOCH_DAY] ?: today,
            dailyReminderEnabled = prefs[Keys.KHATMAH_REMINDER_ENABLED] ?: true,
            reminderHour = (prefs[Keys.KHATMAH_REMINDER_HOUR] ?: 20).coerceIn(0, 23),
            reminderMinute = (prefs[Keys.KHATMAH_REMINDER_MINUTE] ?: 0).coerceIn(0, 59),
            reminderMessage = prefs[Keys.KHATMAH_REMINDER_MESSAGE]
                ?.takeIf { it.isNotBlank() }
                ?: KhatmahPlan.DEFAULT_REMINDER_MESSAGE,
            reminderDays = prefs[Keys.KHATMAH_REMINDER_DAYS]
                ?.mapNotNull { it.toIntOrNull() }
                ?.filter { it in 1..7 }
                ?.toSet()
                ?.takeIf { it.isNotEmpty() }
                ?: KhatmahPlan.ALL_WEEK_DAYS
        )
    }

    val adhkarReminderFlow: Flow<AdhkarReminderConfig> = context.dataStore.data.map { prefs ->
        AdhkarReminderConfig(
            morningEnabled = prefs[Keys.MORNING_ADHKAR_ENABLED] ?: false,
            morningHour = (prefs[Keys.MORNING_ADHKAR_HOUR] ?: 6).coerceIn(0, 23),
            morningMinute = (prefs[Keys.MORNING_ADHKAR_MINUTE] ?: 0).coerceIn(0, 59),
            eveningEnabled = prefs[Keys.EVENING_ADHKAR_ENABLED] ?: false,
            eveningHour = (prefs[Keys.EVENING_ADHKAR_HOUR] ?: 17).coerceIn(0, 23),
            eveningMinute = (prefs[Keys.EVENING_ADHKAR_MINUTE] ?: 0).coerceIn(0, 59)
        )
    }

    val userPreferencesFlow: Flow<UserPreferences> = combine(
        context.dataStore.data,
        _mushafEditionSync
    ) { prefs, syncEdition ->
        val dataStoreEditionId = prefs[Keys.MUSHAF_EDITION]
        val resolvedEdition = if (!dataStoreEditionId.isNullOrBlank()) {
            MushafEdition.fromId(dataStoreEditionId)
        } else {
            syncEdition
        }
        if (syncPrefs.getString("mushaf_edition", null) != resolvedEdition.id && !dataStoreEditionId.isNullOrBlank()) {
            syncPrefs.edit().putString("mushaf_edition", resolvedEdition.id).apply()
            _mushafEditionSync.value = resolvedEdition
        }
        UserPreferences(
            lastReadSurah = (prefs[Keys.LAST_READ_SURAH] ?: 1).coerceIn(1, 114),
            lastReadAyah = (prefs[Keys.LAST_READ_AYAH] ?: 1).coerceAtLeast(1),
            lastReadPage = (prefs[Keys.LAST_READ_PAGE] ?: 1).coerceIn(1, 604),
            lastReadUpdatedAt = prefs[Keys.LAST_READ_UPDATED_AT] ?: 0L,
            lastListenedSurah = prefs[Keys.LAST_LISTENED_SURAH] ?: 1,
            selectedQariId = prefs[Keys.SELECTED_QARI_ID] ?: "alafasy_hafs",
            selectedTafsirBookId = prefs[Keys.SELECTED_TAFSIR_ID] ?: "muyassar",
            wifiOnlyDownload = prefs[Keys.WIFI_ONLY_DOWNLOAD] ?: true,
            autoCacheAfterListen = prefs[Keys.AUTO_CACHE_AFTER_LISTEN] ?: true,
            audioDataSaverEnabled = prefs[Keys.AUDIO_DATA_SAVER] ?: false,
            autoPlayBismillah = prefs[Keys.AUTO_PLAY_BISMILLAH] ?: true,
            autoPlayIstiadhah = prefs[Keys.AUTO_PLAY_ISTIADHAH] ?: false,
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
            hapticPageTurn = prefs[Keys.HAPTIC_PAGE_TURN] ?: true,
            autoFullScreenOnRead = prefs[Keys.AUTO_FULLSCREEN_READ] ?: false,
            fontScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
            themeMode = prefs[Keys.THEME_MODE]?.let { name ->
                AppThemeMode.entries.firstOrNull { it.name == name }
            } ?: AppThemeMode.EYE_COMFORT,
            colorTheme = prefs[Keys.COLOR_THEME]?.let { name ->
                AppColorTheme.entries.firstOrNull { it.name == name }
            } ?: AppColorTheme.EMERALD_TEAL,
            fontChoice = prefs[Keys.FONT_CHOICE]?.let { name ->
                QuranFontChoice.entries.firstOrNull { it.name == name }
            } ?: QuranFontChoice.UTHMANI_SERIF,
            islamicPatternEnabled = prefs[Keys.ISLAMIC_PATTERN] ?: true,
            islamicPatternStyle = prefs[Keys.ISLAMIC_PATTERN_STYLE]?.let { name ->
                IslamicPatternStyle.entries.firstOrNull { it.name == name }
            } ?: IslamicPatternStyle.CLASSIC_GOLD,
            mushafEdition = resolvedEdition,
            autoNightModeEnabled = prefs[Keys.AUTO_NIGHT_MODE] ?: false,
            autoNightLuxThreshold = prefs[Keys.AUTO_NIGHT_LUX_THRESHOLD] ?: 25f,
            favoriteAyahs = decodeFavorites(prefs[Keys.FAVORITE_AYAHS_JSON]),
            favoriteQariIds = prefs[Keys.FAVORITE_QARI_IDS] ?: emptySet()
        )
    }

    private fun decodeFavorites(raw: String?): List<FavoriteAyah> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            favoritesJson.decodeFromString<List<FavoriteAyah>>(raw)
        }.getOrDefault(emptyList())
    }

    suspend fun saveLastReadPosition(surahNumber: Int, ayahNumber: Int, pageNumber: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_READ_SURAH] = surahNumber.coerceIn(1, 114)
            prefs[Keys.LAST_READ_AYAH] = ayahNumber.coerceAtLeast(1)
            prefs[Keys.LAST_READ_PAGE] = pageNumber.coerceIn(1, 604)
            prefs[Keys.LAST_READ_UPDATED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun saveLastListenedSurah(surahNumber: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_LISTENED_SURAH] = surahNumber
        }
    }

    suspend fun setSelectedQari(qariId: String) {
        context.dataStore.edit { prefs -> prefs[Keys.SELECTED_QARI_ID] = qariId }
    }

    suspend fun toggleFavoriteQari(qariId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_QARI_IDS] ?: emptySet()
            prefs[Keys.FAVORITE_QARI_IDS] = if (qariId in current) current - qariId else current + qariId
        }
    }

    suspend fun setSelectedTafsirBook(bookId: String) {
        context.dataStore.edit { prefs -> prefs[Keys.SELECTED_TAFSIR_ID] = bookId }
    }

    suspend fun setWifiOnlyDownload(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.WIFI_ONLY_DOWNLOAD] = enabled }
    }

    suspend fun setAutoCacheAfterListen(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.AUTO_CACHE_AFTER_LISTEN] = enabled }
    }

    suspend fun setAudioDataSaverEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.AUDIO_DATA_SAVER] = enabled }
    }

    suspend fun setAutoPlayBismillah(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.AUTO_PLAY_BISMILLAH] = enabled }
    }

    suspend fun setAutoPlayIstiadhah(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.AUTO_PLAY_ISTIADHAH] = enabled }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.KEEP_SCREEN_ON] = enabled }
    }

    suspend fun setHapticPageTurn(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.HAPTIC_PAGE_TURN] = enabled }
    }

    suspend fun setAutoFullScreenOnRead(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.AUTO_FULLSCREEN_READ] = enabled }
    }

    suspend fun setFontScale(scale: Float) {
        context.dataStore.edit { prefs ->
            prefs[Keys.FONT_SCALE] = scale.coerceIn(0.8f, 1.8f)
        }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { prefs -> prefs[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setColorTheme(colorTheme: AppColorTheme) {
        context.dataStore.edit { prefs -> prefs[Keys.COLOR_THEME] = colorTheme.name }
    }

    suspend fun setFontChoice(choice: QuranFontChoice) {
        context.dataStore.edit { prefs -> prefs[Keys.FONT_CHOICE] = choice.name }
    }

    suspend fun setIslamicPatternEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.ISLAMIC_PATTERN] = enabled }
    }

    suspend fun setIslamicPatternStyle(style: IslamicPatternStyle) {
        context.dataStore.edit { prefs -> prefs[Keys.ISLAMIC_PATTERN_STYLE] = style.name }
    }

    fun saveMushafEditionImmediately(edition: MushafEdition) {
        _mushafEditionSync.value = edition
        syncPrefs.edit().putString("mushaf_edition", edition.id).commit()
        appScope.launch {
            context.dataStore.edit { prefs -> prefs[Keys.MUSHAF_EDITION] = edition.id }
        }
    }

    suspend fun setMushafEdition(edition: MushafEdition) {
        _mushafEditionSync.value = edition
        syncPrefs.edit().putString("mushaf_edition", edition.id).commit()
        withContext(NonCancellable) {
            context.dataStore.edit { prefs -> prefs[Keys.MUSHAF_EDITION] = edition.id }
        }
    }

    suspend fun setAutoNightModeEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.AUTO_NIGHT_MODE] = enabled }
    }

    suspend fun setAutoNightLuxThreshold(lux: Float) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AUTO_NIGHT_LUX_THRESHOLD] = lux.coerceIn(5f, 120f)
        }
    }

    suspend fun setKhatmahEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.KHATMAH_ENABLED] = enabled
        }
    }

    suspend fun saveKhatmahTargetDate(targetEpochDay: Long, currentPage: Int) {
        val today = LocalDate.now().toEpochDay()
        context.dataStore.edit { prefs ->
            prefs[Keys.KHATMAH_ENABLED] = true
            prefs[Keys.KHATMAH_START_EPOCH_DAY] = prefs[Keys.KHATMAH_START_EPOCH_DAY] ?: today
            prefs[Keys.KHATMAH_TARGET_EPOCH_DAY] = targetEpochDay.coerceAtLeast(today + 1L)
            prefs[Keys.KHATMAH_START_PAGE] = currentPage.coerceIn(1, 604)
        }
    }

    suspend fun setKhatmahReminder(enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.KHATMAH_REMINDER_ENABLED] = enabled
            prefs[Keys.KHATMAH_REMINDER_HOUR] = hour.coerceIn(0, 23)
            prefs[Keys.KHATMAH_REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setKhatmahReminderConfig(
        enabled: Boolean,
        hour: Int,
        minute: Int,
        message: String,
        days: Set<Int>
    ) {
        val cleanDays = days.filter { it in 1..7 }.ifEmpty { KhatmahPlan.ALL_WEEK_DAYS.toList() }
        val cleanMsg = message.trim().ifBlank { KhatmahPlan.DEFAULT_REMINDER_MESSAGE }
        context.dataStore.edit { prefs ->
            prefs[Keys.KHATMAH_REMINDER_ENABLED] = enabled
            prefs[Keys.KHATMAH_REMINDER_HOUR] = hour.coerceIn(0, 23)
            prefs[Keys.KHATMAH_REMINDER_MINUTE] = minute.coerceIn(0, 59)
            prefs[Keys.KHATMAH_REMINDER_MESSAGE] = cleanMsg
            prefs[Keys.KHATMAH_REMINDER_DAYS] = cleanDays.map { it.toString() }.toSet()
        }
    }

    suspend fun setAdhkarReminderConfig(config: AdhkarReminderConfig) {
        context.dataStore.edit { prefs ->
            prefs[Keys.MORNING_ADHKAR_ENABLED] = config.morningEnabled
            prefs[Keys.MORNING_ADHKAR_HOUR] = config.morningHour.coerceIn(0, 23)
            prefs[Keys.MORNING_ADHKAR_MINUTE] = config.morningMinute.coerceIn(0, 59)
            prefs[Keys.EVENING_ADHKAR_ENABLED] = config.eveningEnabled
            prefs[Keys.EVENING_ADHKAR_HOUR] = config.eveningHour.coerceIn(0, 23)
            prefs[Keys.EVENING_ADHKAR_MINUTE] = config.eveningMinute.coerceIn(0, 59)
        }
    }

    suspend fun logKhatmahPagesCompleted(pagesCount: Int) {
        if (pagesCount <= 0) return
        val today = LocalDate.now().toEpochDay()
        context.dataStore.edit { prefs ->
            val lastDay = prefs[Keys.KHATMAH_LAST_LOG_EPOCH_DAY] ?: today
            val baseCount = if (lastDay == today) (prefs[Keys.KHATMAH_COMPLETED_TODAY] ?: 0) else 0
            prefs[Keys.KHATMAH_LAST_LOG_EPOCH_DAY] = today
            prefs[Keys.KHATMAH_COMPLETED_TODAY] = (baseCount + pagesCount).coerceAtMost(604)
        }
    }

    suspend fun toggleFavoriteAyah(ayah: FavoriteAyah): Boolean {
        var added = false
        context.dataStore.edit { prefs ->
            val current = decodeFavorites(prefs[Keys.FAVORITE_AYAHS_JSON]).toMutableList()
            val existingIdx = current.indexOfFirst {
                it.surahNumber == ayah.surahNumber && it.ayahNumber == ayah.ayahNumber
            }
            if (existingIdx >= 0) {
                current.removeAt(existingIdx)
                added = false
            } else {
                current.add(0, ayah)
                added = true
            }
            prefs[Keys.FAVORITE_AYAHS_JSON] = favoritesJson.encodeToString(current)
        }
        return added
    }

    suspend fun removeFavoriteAyah(surahNumber: Int, ayahNumber: Int) {
        context.dataStore.edit { prefs ->
            val current = decodeFavorites(prefs[Keys.FAVORITE_AYAHS_JSON]).filterNot {
                it.surahNumber == surahNumber && it.ayahNumber == ayahNumber
            }
            prefs[Keys.FAVORITE_AYAHS_JSON] = favoritesJson.encodeToString(current)
        }
    }

    companion object {
        val DEFAULT_PREFERENCES = UserPreferences()
    }
}
