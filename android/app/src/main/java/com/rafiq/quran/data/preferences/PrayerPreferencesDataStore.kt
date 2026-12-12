package com.rafiq.quran.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.rafiq.quran.data.model.CalculationMethod
import com.rafiq.quran.data.model.PrayerCatalog
import com.rafiq.quran.data.model.PrayerSettings
import com.rafiq.quran.data.model.PrayerType
import com.rafiq.quran.data.model.QiblaCalibrationAlgorithm
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.prayerDataStore: DataStore<Preferences> by preferencesDataStore(name = "rafiq_prayer_prefs")

@Singleton
class PrayerPreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val CITY_NAME = stringPreferencesKey("prayer_city_name")
        val COUNTRY_NAME = stringPreferencesKey("prayer_country_name")
        val GOVERNORATE_NAME = stringPreferencesKey("prayer_governorate_name")
        val AREA_NAME = stringPreferencesKey("prayer_area_name")
        val LATITUDE = doublePreferencesKey("prayer_lat")
        val LONGITUDE = doublePreferencesKey("prayer_lng")
        val USE_GPS = booleanPreferencesKey("prayer_use_gps")
        val CALC_METHOD = stringPreferencesKey("prayer_calc_method")
        val SHORT_TWO_TAKBIRS = booleanPreferencesKey("prayer_short_two_takbirs")
        val FLIP_TO_SILENCE = booleanPreferencesKey("prayer_flip_to_silence")
        val FLASH_WITH_ADHAN = booleanPreferencesKey("prayer_flash_with_adhan")
        val VIBRATE_WITH_ADHAN = booleanPreferencesKey("prayer_vibrate_with_adhan")
        val SHOW_NEXT_PRAYER_NOTIF = booleanPreferencesKey("prayer_show_next_notif")
        val QIBLA_ALGORITHM = stringPreferencesKey("prayer_qibla_algorithm")
        val QIBLA_MANUAL_OFFSET = floatPreferencesKey("prayer_qibla_manual_offset")
        val ENABLED_PRAYERS = stringSetPreferencesKey("prayer_enabled_set")
    }

    private fun muezzinKey(type: PrayerType) = stringPreferencesKey("muezzin_${type.name}")
    private fun offsetKey(type: PrayerType) = intPreferencesKey("offset_${type.name}")

    val prayerSettingsFlow: Flow<PrayerSettings> = context.prayerDataStore.data.map { prefs ->
        val default = PrayerSettings()
        val enabledSet = prefs[Keys.ENABLED_PRAYERS]
            ?.mapNotNull { name -> PrayerType.entries.firstOrNull { it.name == name } }
            ?.toSet()
            ?: default.enabledPrayers

        val muezzins = PrayerType.entries.filter { it.isAdhanEligible }.associateWith { type ->
            val rawId = prefs[muezzinKey(type)] ?: default.prayerMuezzinIds[type] ?: "alafasy_adhan"
            PrayerCatalog.findMuezzinById(rawId).id
        }

        val offsets = PrayerType.entries.associateWith { type ->
            prefs[offsetKey(type)] ?: 0
        }

        PrayerSettings(
            cityNameAr = prefs[Keys.CITY_NAME] ?: default.cityNameAr,
            countryNameAr = prefs[Keys.COUNTRY_NAME] ?: default.countryNameAr,
            governorateNameAr = prefs[Keys.GOVERNORATE_NAME] ?: default.governorateNameAr,
            areaNameAr = prefs[Keys.AREA_NAME] ?: default.areaNameAr,
            latitude = prefs[Keys.LATITUDE] ?: default.latitude,
            longitude = prefs[Keys.LONGITUDE] ?: default.longitude,
            useGpsLocation = prefs[Keys.USE_GPS] ?: default.useGpsLocation,
            calculationMethod = prefs[Keys.CALC_METHOD]?.let { name ->
                CalculationMethod.entries.firstOrNull { it.name == name }
            } ?: default.calculationMethod,
            shortTwoTakbirsOnly = prefs[Keys.SHORT_TWO_TAKBIRS] ?: false,
            flipToSilenceEnabled = prefs[Keys.FLIP_TO_SILENCE] ?: true,
            flashWithAdhanEnabled = prefs[Keys.FLASH_WITH_ADHAN] ?: true,
            vibrateWithAdhanEnabled = prefs[Keys.VIBRATE_WITH_ADHAN] ?: true,
            showNextPrayerNotification = prefs[Keys.SHOW_NEXT_PRAYER_NOTIF] ?: true,
            qiblaAlgorithm = prefs[Keys.QIBLA_ALGORITHM]?.let { name ->
                QiblaCalibrationAlgorithm.entries.firstOrNull { it.name == name }
            } ?: QiblaCalibrationAlgorithm.STANDARD,
            qiblaManualOffsetDegrees = (prefs[Keys.QIBLA_MANUAL_OFFSET] ?: 0f).coerceIn(-30f, 30f),
            enabledPrayers = enabledSet,
            prayerMuezzinIds = muezzins,
            manualOffsetsMinutes = offsets
        )
    }

    suspend fun updateLocation(
        cityNameAr: String,
        countryNameAr: String,
        governorateNameAr: String,
        areaNameAr: String,
        lat: Double,
        lng: Double,
        isGps: Boolean,
        recommendedMethod: CalculationMethod? = null
    ) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.CITY_NAME] = cityNameAr
            prefs[Keys.COUNTRY_NAME] = countryNameAr
            prefs[Keys.GOVERNORATE_NAME] = governorateNameAr
            prefs[Keys.AREA_NAME] = areaNameAr
            prefs[Keys.LATITUDE] = lat
            prefs[Keys.LONGITUDE] = lng
            prefs[Keys.USE_GPS] = isGps
            if (recommendedMethod != null) {
                prefs[Keys.CALC_METHOD] = recommendedMethod.name
            }
        }
    }

    suspend fun setUseGpsLocation(isGps: Boolean) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.USE_GPS] = isGps
        }
    }

    suspend fun setCalculationMethod(method: CalculationMethod) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.CALC_METHOD] = method.name
        }
    }

    suspend fun setShortTwoTakbirsOnly(enabled: Boolean) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.SHORT_TWO_TAKBIRS] = enabled
        }
    }

    suspend fun setFlipToSilenceEnabled(enabled: Boolean) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.FLIP_TO_SILENCE] = enabled
        }
    }

    suspend fun setFlashWithAdhanEnabled(enabled: Boolean) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.FLASH_WITH_ADHAN] = enabled
        }
    }

    suspend fun setVibrateWithAdhanEnabled(enabled: Boolean) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.VIBRATE_WITH_ADHAN] = enabled
        }
    }

    suspend fun setShowNextPrayerNotification(enabled: Boolean) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.SHOW_NEXT_PRAYER_NOTIF] = enabled
        }
    }

    suspend fun setQiblaAlgorithm(algorithm: QiblaCalibrationAlgorithm) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.QIBLA_ALGORITHM] = algorithm.name
        }
    }

    suspend fun setQiblaManualOffset(offsetDegrees: Float) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.QIBLA_MANUAL_OFFSET] = offsetDegrees.coerceIn(-30f, 30f)
        }
    }

    suspend fun togglePrayerAdhanEnabled(type: PrayerType, enabled: Boolean) {
        context.prayerDataStore.edit { prefs ->
            val current = prefs[Keys.ENABLED_PRAYERS]
                ?.mapNotNull { name -> PrayerType.entries.firstOrNull { it.name == name } }
                ?.toMutableSet()
                ?: PrayerSettings().enabledPrayers.toMutableSet()
            if (enabled) current.add(type) else current.remove(type)
            prefs[Keys.ENABLED_PRAYERS] = current.map { it.name }.toSet()
        }
    }

    suspend fun setMuezzinForPrayer(type: PrayerType, muezzinId: String) {
        context.prayerDataStore.edit { prefs ->
            prefs[muezzinKey(type)] = muezzinId
        }
    }

    suspend fun setMuezzinForAllPrayers(muezzinId: String) {
        context.prayerDataStore.edit { prefs ->
            PrayerType.entries.filter { it.isAdhanEligible }.forEach { type ->
                prefs[muezzinKey(type)] = muezzinId
            }
        }
    }

    suspend fun setManualOffset(type: PrayerType, offsetMinutes: Int) {
        context.prayerDataStore.edit { prefs ->
            prefs[offsetKey(type)] = offsetMinutes.coerceIn(-30, 30)
        }
    }
}
