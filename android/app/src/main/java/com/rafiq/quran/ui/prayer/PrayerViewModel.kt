package com.rafiq.quran.ui.prayer

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.annotation.OptIn
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.AudioAttributes as Media3AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.rafiq.quran.R
import com.rafiq.quran.audio.AudioBoostController
import com.rafiq.quran.data.model.CalculationMethod
import com.rafiq.quran.data.model.CityLocationPreset
import com.rafiq.quran.data.model.GeoAreaOption
import com.rafiq.quran.data.model.GeoLocationDirectory
import com.rafiq.quran.data.model.MuezzinVoice
import com.rafiq.quran.data.model.PrayerCatalog
import com.rafiq.quran.data.model.PrayerSettings
import com.rafiq.quran.data.model.PrayerTimeItem
import com.rafiq.quran.data.model.PrayerType
import com.rafiq.quran.data.model.QiblaCalibrationAlgorithm
import com.rafiq.quran.data.preferences.PrayerPreferencesDataStore
import com.rafiq.quran.domain.prayer.PrayerTimeCalculator
import com.rafiq.quran.prayer.AdhanPlaybackService
import com.rafiq.quran.prayer.AdhanScheduler
import com.rafiq.quran.prayer.NextPrayerNotificationService
import com.rafiq.quran.sensors.CompassReading
import com.rafiq.quran.sensors.QiblaCompassManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import javax.inject.Inject

enum class MuezzinDownloadPhase {
    NOT_DOWNLOADED,
    DOWNLOADING,
    DOWNLOADED,
    FAILED
}

data class MuezzinDownloadStatus(
    val phase: MuezzinDownloadPhase = MuezzinDownloadPhase.NOT_DOWNLOADED,
    val progressPercent: Int = 0,
    val sizeBytes: Long = 0L
)

private data class PrayerAuxiliaryMeta(
    val calibrationTapCount: Int = 0,
    val showCalibrationSheet: Boolean = false,
    val previewingMuezzinId: String? = null,
    val isLocatingGps: Boolean = false,
    val locationStatusMessage: String? = null,
    val locationSearchResults: List<GeoAreaOption> = emptyList(),
    val muezzinDownloadStates: Map<String, MuezzinDownloadStatus> = emptyMap()
)

private data class DailyPrayerScheduleKey(
    val latitude: Double,
    val longitude: Double,
    val method: CalculationMethod,
    val offsetsMinutes: Map<PrayerType, Int>,
    val date: LocalDate
)

private data class CachedScheduleSnapshot(
    val key: DailyPrayerScheduleKey,
    val dailyTimes: List<PrayerTimeItem>,
    val nextPrayer: PrayerTimeItem,
    val qiblaBearing: Float,
    val distanceKm: Double
)

data class PrayerUiState(
    val settings: PrayerSettings = PrayerSettings(),
    val dailyTimes: List<PrayerTimeItem> = emptyList(),
    val nextPrayer: PrayerTimeItem? = null,
    val countdownText: String = "00:00:00",
    val qiblaBearingDegrees: Float = 0f,
    val distanceToKaabaKm: Double = 0.0,
    val deviceAzimuthDegrees: Float = 0f,
    val declinationDegrees: Float = 0f,
    val pitchDegrees: Float = 0f,
    val rollDegrees: Float = 0f,
    val qiblaNeedleRotationDegrees: Float = 0f,
    val isAlignedToQibla: Boolean = false,
    val hasCompassSensor: Boolean = true,
    val isCompassSimulated: Boolean = false,
    val isCompassAutoSweep: Boolean = false,
    val compassAccuracyLabelAr: String = "دقة متوسطة",
    val compassSensorSourceAr: String = "مستشعر الدوران (SensorManager)",
    val magneticFieldMicroTesla: Float = 45.0f,
    val hasMagneticInterference: Boolean = false,
    val calibrationTapCount: Int = 0,
    val showCalibrationSheet: Boolean = false,
    val previewingMuezzinId: String? = null,
    val isLocatingGps: Boolean = false,
    val locationStatusMessage: String? = null,
    val locationSearchResults: List<GeoAreaOption> = emptyList(),
    val muezzinDownloadStates: Map<String, MuezzinDownloadStatus> = emptyMap(),
    val muezzins: List<MuezzinVoice> = PrayerCatalog.muezzinVoices,
    val cityPresets: List<CityLocationPreset> = PrayerCatalog.cityPresets
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PrayerViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val prayerPreferences: PrayerPreferencesDataStore,
    private val adhanScheduler: AdhanScheduler,
    private val compassManager: QiblaCompassManager
) : ViewModel() {

    private val _auxMeta = MutableStateFlow(PrayerAuxiliaryMeta())
    private val _isCompassAutoSweep = MutableStateFlow(false)

    private var previewPlayer: MediaPlayer? = null
    private var previewExoPlayer: ExoPlayer? = null
    private val previewHandler = Handler(Looper.getMainLooper())
    private var previewCutoffRunnable: Runnable? = null
    private var previewWatchdogRunnable: Runnable? = null
    private val previewAudioBoost = AudioBoostController(
        defaultGainMillibels = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            AudioBoostController.ADHAN_BOOST_GAIN_MB
        } else {
            AudioBoostController.ADHAN_SAFE_GAIN_MB
        },
        enableDynamicsProcessing = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P
    )
    private var locationSearchJob: Job? = null

    private val tickerFlow: Flow<LocalDateTime> = flow {
        while (true) {
            emit(LocalDateTime.now())
            delay(1_000L)
        }
    }

    private val compassFlow: Flow<CompassReading> = prayerPreferences.prayerSettingsFlow
        .map { Triple(it.qiblaAlgorithm, it.latitude, it.longitude) }
        .distinctUntilChanged()
        .flatMapLatest { (algo, lat, lng) ->
            compassManager.observeAzimuth(
                algorithm = algo,
                latitude = lat,
                longitude = lng
            )
        }

    private val compassStateFlow = combine(
        compassFlow,
        _isCompassAutoSweep
    ) { compass, autoSweep -> compass to autoSweep }

    private var cachedScheduleSnapshot: CachedScheduleSnapshot? = null

    val uiState: StateFlow<PrayerUiState> = combine(
        prayerPreferences.prayerSettingsFlow,
        tickerFlow,
        compassStateFlow,
        _auxMeta
    ) { settings, now, (compass, autoSweep), aux ->
        val today = now.toLocalDate()
        val key = DailyPrayerScheduleKey(
            latitude = settings.latitude,
            longitude = settings.longitude,
            method = settings.calculationMethod,
            offsetsMinutes = settings.manualOffsetsMinutes,
            date = today
        )
        val existing = cachedScheduleSnapshot
        val snapshot = if (
            existing != null &&
            existing.key == key &&
            now.isBefore(existing.nextPrayer.dateTime)
        ) {
            existing
        } else {
            val daily = PrayerTimeCalculator.calculateDailyTimes(
                date = today,
                latitude = settings.latitude,
                longitude = settings.longitude,
                method = settings.calculationMethod,
                offsetsMinutes = settings.manualOffsetsMinutes,
                now = now
            )
            val next = PrayerTimeCalculator.findNextPrayer(
                latitude = settings.latitude,
                longitude = settings.longitude,
                method = settings.calculationMethod,
                offsetsMinutes = settings.manualOffsetsMinutes,
                now = now
            )
            val qiblaBearing = PrayerTimeCalculator.calculateQiblaBearingDegrees(
                latitude = settings.latitude,
                longitude = settings.longitude
            )
            val distanceKm = PrayerTimeCalculator.calculateDistanceToKaabaKm(
                latitude = settings.latitude,
                longitude = settings.longitude
            )
            CachedScheduleSnapshot(
                key = key,
                dailyTimes = daily,
                nextPrayer = next,
                qiblaBearing = qiblaBearing,
                distanceKm = distanceKm
            ).also { cachedScheduleSnapshot = it }
        }

        val diff = Duration.between(now, snapshot.nextPrayer.dateTime).coerceAtLeast(Duration.ZERO)
        val hours = diff.toHours()
        val minutes = (diff.toMinutes() % 60)
        val seconds = (diff.seconds % 60)
        val countdown = "%02d:%02d:%02d".format(hours, minutes, seconds)

        val effectiveAzimuth = ((compass.azimuthDegrees + settings.qiblaManualOffsetDegrees) + 360f) % 360f
        val needleAngle = ((snapshot.qiblaBearing - effectiveAzimuth) + 360f) % 360f
        val deltaFromNorth = kotlin.math.min(needleAngle, 360f - needleAngle)

        PrayerUiState(
            settings = settings,
            dailyTimes = snapshot.dailyTimes,
            nextPrayer = snapshot.nextPrayer,
            countdownText = countdown,
            qiblaBearingDegrees = snapshot.qiblaBearing,
            distanceToKaabaKm = snapshot.distanceKm,
            deviceAzimuthDegrees = effectiveAzimuth,
            declinationDegrees = compass.declinationDegrees,
            pitchDegrees = compass.pitchDegrees,
            rollDegrees = compass.rollDegrees,
            qiblaNeedleRotationDegrees = needleAngle,
            isAlignedToQibla = (compass.hasSensor || compass.isSimulated) && deltaFromNorth <= 5f,
            hasCompassSensor = compass.hasSensor,
            isCompassSimulated = compass.isSimulated,
            isCompassAutoSweep = autoSweep,
            compassAccuracyLabelAr = compass.accuracyLabelAr,
            compassSensorSourceAr = compass.sensorSourceLabelAr,
            magneticFieldMicroTesla = compass.magneticFieldMicroTesla,
            hasMagneticInterference = compass.hasMagneticInterference,
            calibrationTapCount = aux.calibrationTapCount,
            showCalibrationSheet = aux.showCalibrationSheet,
            previewingMuezzinId = aux.previewingMuezzinId,
            isLocatingGps = aux.isLocatingGps,
            locationStatusMessage = aux.locationStatusMessage,
            locationSearchResults = aux.locationSearchResults,
            muezzinDownloadStates = aux.muezzinDownloadStates
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PrayerUiState()
    )

    private val adhanCacheHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val activeDownloadJobs = ConcurrentHashMap<String, Job>()

    init {
        scanCachedMuezzinFiles()
        viewModelScope.launch {
            if (prayerPreferences.prayerSettingsFlow.first().useGpsLocation) {
                refreshGpsLocation()
            }
        }
        viewModelScope.launch {
            prayerPreferences.prayerSettingsFlow
                .distinctUntilChanged { old, new ->
                    old.latitude == new.latitude &&
                        old.longitude == new.longitude &&
                        old.cityNameAr == new.cityNameAr &&
                        old.calculationMethod == new.calculationMethod &&
                        old.manualOffsetsMinutes == new.manualOffsetsMinutes &&
                        old.enabledPrayers == new.enabledPrayers &&
                        old.prayerMuezzinIds == new.prayerMuezzinIds &&
                        old.shortTwoTakbirsOnly == new.shortTwoTakbirsOnly &&
                        old.flipToSilenceEnabled == new.flipToSilenceEnabled &&
                        old.flashWithAdhanEnabled == new.flashWithAdhanEnabled &&
                        old.vibrateWithAdhanEnabled == new.vibrateWithAdhanEnabled &&
                        old.showNextPrayerNotification == new.showNextPrayerNotification
                }
                .collect { settings ->
                    adhanScheduler.scheduleNextPrayer(settings)
                    AdhanScheduler.enqueuePeriodicRescheduleWorker(context)
                    NextPrayerNotificationService.refresh(
                        context = context,
                        enabled = settings.showNextPrayerNotification,
                        settings = settings
                    )
                }
        }
        viewModelScope.launch {
            prayerPreferences.prayerSettingsFlow
                .map { it.prayerMuezzinIds.values.toSet() to it.shortTwoTakbirsOnly }
                .distinctUntilChanged()
                .collect {
                    preCacheConfiguredMuezzins(prayerPreferences.prayerSettingsFlow.first())
                }
        }
    }

    override fun onCleared() {
        stopMuezzinPreview()
        super.onCleared()
    }

    private fun updateMuezzinDownloadState(voiceId: String, status: MuezzinDownloadStatus) {
        _auxMeta.update { meta ->
            meta.copy(muezzinDownloadStates = meta.muezzinDownloadStates + (voiceId to status))
        }
    }

    private fun scanCachedMuezzinFiles() {
        viewModelScope.launch(Dispatchers.IO) {
            val scanned = mutableMapOf<String, MuezzinDownloadStatus>()
            PrayerCatalog.muezzinVoices.forEach { voice ->
                if (voice.isShortTakbirOnly) {
                    scanned[voice.id] = MuezzinDownloadStatus(
                        phase = MuezzinDownloadPhase.DOWNLOADED,
                        progressPercent = 100
                    )
                } else {
                    val file = AdhanPlaybackService.cachedFileForUrl(context, voice.audioUrl)
                    if (AdhanPlaybackService.isValidMp3File(file)) {
                        scanned[voice.id] = MuezzinDownloadStatus(
                            phase = MuezzinDownloadPhase.DOWNLOADED,
                            progressPercent = 100,
                            sizeBytes = file.length()
                        )
                    } else if (file.exists()) {
                        runCatching { file.delete() }
                    }
                }
            }
            if (scanned.isNotEmpty()) {
                _auxMeta.update { meta ->
                    meta.copy(muezzinDownloadStates = scanned + meta.muezzinDownloadStates)
                }
            }
        }
    }

    fun downloadMuezzinVoice(muezzinId: String, forceRedownload: Boolean = false) {
        val voice = PrayerCatalog.findMuezzinById(muezzinId)
        if (voice.isShortTakbirOnly) {
            updateMuezzinDownloadState(
                voice.id,
                MuezzinDownloadStatus(MuezzinDownloadPhase.DOWNLOADED, 100)
            )
            return
        }

        val target = AdhanPlaybackService.cachedFileForUrl(context, voice.audioUrl)
        if (!forceRedownload && AdhanPlaybackService.isValidMp3File(target)) {
            updateMuezzinDownloadState(
                voice.id,
                MuezzinDownloadStatus(
                    phase = MuezzinDownloadPhase.DOWNLOADED,
                    progressPercent = 100,
                    sizeBytes = target.length()
                )
            )
            return
        }

        if (activeDownloadJobs[voice.id]?.isActive == true) {
            return
        }

        val job = viewModelScope.launch(Dispatchers.IO) {
            try {
                updateMuezzinDownloadState(
                    voice.id,
                    MuezzinDownloadStatus(phase = MuezzinDownloadPhase.DOWNLOADING, progressPercent = 5)
                )
                if (target.exists() && !AdhanPlaybackService.isValidMp3File(target)) {
                    runCatching { target.delete() }
                }

                val temp = File(target.parentFile, "${target.name}.part")
                if (temp.exists()) {
                    runCatching { temp.delete() }
                }

                val req = Request.Builder()
                    .url(voice.audioUrl)
                    .header("User-Agent", "RafiqAlQuran-Android/2.6")
                    .build()

                var downloadedOk = false
                adhanCacheHttpClient.newCall(req).execute().use { resp ->
                    if (resp.isSuccessful) {
                        val body = resp.body
                        val totalBytes = body?.contentLength() ?: -1L
                        if (body != null) {
                            body.byteStream().use { input ->
                                FileOutputStream(temp).use { out ->
                                    val buffer = ByteArray(8192)
                                    var bytesReadTotal = 0L
                                    var lastReportedPct = 5
                                    var lastReportTime = System.currentTimeMillis()
                                    while (true) {
                                        val count = input.read(buffer)
                                        if (count == -1) break
                                        out.write(buffer, 0, count)
                                        bytesReadTotal += count
                                        val nowMs = System.currentTimeMillis()
                                        val pct = if (totalBytes > 0L) {
                                            ((bytesReadTotal * 95L) / totalBytes).toInt().coerceIn(8, 96)
                                        } else {
                                            (15 + (bytesReadTotal / 25_000L).toInt()).coerceIn(15, 92)
                                        }
                                        if (pct - lastReportedPct >= 6 || nowMs - lastReportTime >= 250L) {
                                            lastReportedPct = pct
                                            lastReportTime = nowMs
                                            updateMuezzinDownloadState(
                                                voice.id,
                                                MuezzinDownloadStatus(
                                                    phase = MuezzinDownloadPhase.DOWNLOADING,
                                                    progressPercent = pct,
                                                    sizeBytes = bytesReadTotal
                                                )
                                            )
                                        }
                                    }
                                    out.flush()
                                }
                            }
                            if (AdhanPlaybackService.isValidMp3File(temp)) {
                                if (target.exists()) {
                                    runCatching { target.delete() }
                                }
                                val moved = temp.renameTo(target) || runCatching {
                                    temp.copyTo(target, overwrite = true)
                                    temp.delete()
                                    true
                                }.getOrDefault(false)
                                downloadedOk = moved && AdhanPlaybackService.isValidMp3File(target)
                            } else {
                                runCatching { temp.delete() }
                            }
                        }
                    }
                }

                if (downloadedOk) {
                    updateMuezzinDownloadState(
                        voice.id,
                        MuezzinDownloadStatus(
                            phase = MuezzinDownloadPhase.DOWNLOADED,
                            progressPercent = 100,
                            sizeBytes = target.length()
                        )
                    )
                } else {
                    runCatching { temp.delete() }
                    updateMuezzinDownloadState(
                        voice.id,
                        MuezzinDownloadStatus(phase = MuezzinDownloadPhase.FAILED, progressPercent = 0)
                    )
                }
            } catch (_: Throwable) {
                updateMuezzinDownloadState(
                    voice.id,
                    MuezzinDownloadStatus(phase = MuezzinDownloadPhase.FAILED, progressPercent = 0)
                )
            } finally {
                activeDownloadJobs.remove(voice.id)
            }
        }
        activeDownloadJobs[voice.id] = job
    }

    private fun preCacheConfiguredMuezzins(settings: PrayerSettings) {
        val ids = if (settings.shortTwoTakbirsOnly) {
            listOf("two_takbirs_short")
        } else {
            settings.prayerMuezzinIds.values.distinct()
        }
        ids.forEach { id ->
            downloadMuezzinVoice(id, forceRedownload = false)
        }
    }

    fun setUseGpsLocationMode(useGps: Boolean) {
        viewModelScope.launch {
            prayerPreferences.setUseGpsLocation(useGps)
        }
    }

    @SuppressLint("MissingPermission")
    fun refreshGpsLocation() {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (lm == null) {
            _auxMeta.update { it.copy(locationStatusMessage = "خدمة الموقع غير متوفرة على هذا الجهاز") }
            return
        }

        _auxMeta.update {
            it.copy(
                isLocatingGps = true,
                locationStatusMessage = "جاري تحديد الموقع الجغرافي تلقائياً عبر GPS..."
            )
        }

        val lastKnown = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
            .mapNotNull { provider -> runCatching { lm.getLastKnownLocation(provider) }.getOrNull() }
            .maxByOrNull { it.time }

        if (lastKnown != null) {
            applyResolvedGpsLocation(lastKnown)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val activeProvider = when {
                runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false) ->
                    LocationManager.GPS_PROVIDER
                runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false) ->
                    LocationManager.NETWORK_PROVIDER
                else -> null
            }

            if (activeProvider != null) {
                runCatching {
                    lm.getCurrentLocation(
                        activeProvider,
                        null,
                        ContextCompat.getMainExecutor(context)
                    ) { fresh ->
                        if (fresh != null) {
                            applyResolvedGpsLocation(fresh)
                        } else if (lastKnown == null) {
                            _auxMeta.update {
                                it.copy(
                                    isLocatingGps = false,
                                    locationStatusMessage = "تعذر الحصول على إشارة GPS حالياً — فعّل الموقع أو اختر البلد والمحافظة يدوياً."
                                )
                            }
                        } else {
                            _auxMeta.update { it.copy(isLocatingGps = false) }
                        }
                    }
                }.onFailure {
                    if (lastKnown == null) {
                        _auxMeta.update {
                            it.copy(
                                isLocatingGps = false,
                                locationStatusMessage = "يرجى تفعيل خدمة الموقع (GPS) أو الاختيار اليدوي."
                            )
                        }
                    }
                }
                return
            }
        }

        if (lastKnown == null) {
            _auxMeta.update {
                it.copy(
                    isLocatingGps = false,
                    locationStatusMessage = "لا تتوفر إحداثيات GPS محفوظة بعد — تأكد من تفعيل الموقع أو اختر منطقتك يدوياً."
                )
            }
        }
    }

    private fun applyResolvedGpsLocation(location: Location) {
        viewModelScope.launch {
            val resolved = reverseGeocodeCoordinates(location.latitude, location.longitude)
            prayerPreferences.updateLocation(
                cityNameAr = resolved.fullDisplayNameAr,
                countryNameAr = resolved.countryAr,
                governorateNameAr = resolved.governorateAr,
                areaNameAr = resolved.areaAr,
                lat = location.latitude,
                lng = location.longitude,
                isGps = true,
                recommendedMethod = resolved.recommendedMethod
            )
            _auxMeta.update {
                it.copy(
                    isLocatingGps = false,
                    locationStatusMessage = "تم تحديد الموقع تلقائياً: ${resolved.fullDisplayNameAr}"
                )
            }
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun reverseGeocodeCoordinates(lat: Double, lng: Double): GeoAreaOption {
        return withContext(Dispatchers.IO) {
            val nearest = GeoLocationDirectory.nearestArea(lat, lng)
            val fromGeocoder = if (Geocoder.isPresent()) {
                runCatching {
                    val geocoder = Geocoder(context, Locale("ar"))
                    geocoder.getFromLocation(lat, lng, 1)?.firstOrNull()
                }.getOrNull()
            } else {
                null
            }

            if (fromGeocoder != null) {
                val country = fromGeocoder.countryName?.takeIf { it.isNotBlank() } ?: nearest.countryAr
                val gov = fromGeocoder.adminArea?.takeIf { it.isNotBlank() } ?: nearest.governorateAr
                val area = listOfNotNull(
                    fromGeocoder.subLocality?.takeIf { it.isNotBlank() },
                    fromGeocoder.locality?.takeIf { it.isNotBlank() },
                    fromGeocoder.subAdminArea?.takeIf { it.isNotBlank() }
                ).firstOrNull() ?: gov
                val method = inferCalculationMethod(country, fromGeocoder.countryCode, nearest.recommendedMethod)
                GeoAreaOption(
                    id = "gps_${"%.3f".format(lat)}_${"%.3f".format(lng)}",
                    countryAr = country,
                    governorateAr = gov,
                    areaAr = area,
                    latitude = lat,
                    longitude = lng,
                    recommendedMethod = method
                )
            } else {
                nearest.copy(latitude = lat, longitude = lng)
            }
        }
    }

    private fun inferCalculationMethod(
        countryName: String,
        countryCode: String?,
        fallback: CalculationMethod
    ): CalculationMethod {
        val code = countryCode?.uppercase(Locale.US)
        return when {
            code == "EG" || countryName.contains("مصر") -> CalculationMethod.EGYPTIAN
            code in setOf("SA", "AE", "KW", "QA", "BH", "OM", "YE") ||
                countryName.contains("السعودية") -> CalculationMethod.UMM_AL_QURA
            code in setOf("US", "CA") -> CalculationMethod.ISNA
            code != null -> CalculationMethod.MWL
            else -> fallback
        }
    }

    fun selectDirectoryArea(area: GeoAreaOption) {
        viewModelScope.launch {
            prayerPreferences.updateLocation(
                cityNameAr = area.fullDisplayNameAr,
                countryNameAr = area.countryAr,
                governorateNameAr = area.governorateAr,
                areaNameAr = area.areaAr,
                lat = area.latitude,
                lng = area.longitude,
                isGps = false,
                recommendedMethod = area.recommendedMethod
            )
            _auxMeta.update {
                it.copy(
                    locationStatusMessage = "تم ضبط المكان: ${area.fullDisplayNameAr}",
                    locationSearchResults = emptyList()
                )
            }
        }
    }

    @Suppress("DEPRECATION")
    fun searchLocationByName(query: String) {
        val trimmed = query.trim()
        val localMatches = GeoLocationDirectory.search(trimmed)
        _auxMeta.update { it.copy(locationSearchResults = localMatches) }

        locationSearchJob?.cancel()
        if (trimmed.length < 2) return

        locationSearchJob = viewModelScope.launch(Dispatchers.IO) {
            delay(250L)
            val geoMatches = if (Geocoder.isPresent()) {
                runCatching {
                    val geocoder = Geocoder(context, Locale("ar"))
                    geocoder.getFromLocationName(trimmed, 5).orEmpty().mapIndexed { idx, addr ->
                        val country = addr.countryName?.takeIf { it.isNotBlank() } ?: "موقع مخصص"
                        val gov = addr.adminArea?.takeIf { it.isNotBlank() }
                            ?: addr.subAdminArea?.takeIf { it.isNotBlank() }
                            ?: country
                        val area = listOfNotNull(
                            addr.subLocality?.takeIf { it.isNotBlank() },
                            addr.locality?.takeIf { it.isNotBlank() },
                            addr.featureName?.takeIf { it.isNotBlank() }
                        ).firstOrNull() ?: trimmed
                        GeoAreaOption(
                            id = "search_${idx}_${addr.latitude}",
                            countryAr = country,
                            governorateAr = gov,
                            areaAr = area,
                            latitude = addr.latitude,
                            longitude = addr.longitude,
                            recommendedMethod = inferCalculationMethod(
                                country,
                                addr.countryCode,
                                CalculationMethod.MWL
                            )
                        )
                    }
                }.getOrDefault(emptyList())
            } else {
                emptyList()
            }

            val combined = (localMatches + geoMatches)
                .distinctBy { "${it.countryAr}|${it.governorateAr}|${it.areaAr}" }
                .take(15)
            _auxMeta.update { it.copy(locationSearchResults = combined) }
        }
    }

    fun selectCityPreset(city: CityLocationPreset) {
        viewModelScope.launch {
            val matched = GeoLocationDirectory.nearestArea(city.latitude, city.longitude)
            prayerPreferences.updateLocation(
                cityNameAr = city.nameAr,
                countryNameAr = matched.countryAr,
                governorateNameAr = matched.governorateAr,
                areaNameAr = city.nameAr,
                lat = city.latitude,
                lng = city.longitude,
                isGps = false
            )
        }
    }

    fun selectCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch { prayerPreferences.setCalculationMethod(method) }
    }

    fun adjustManualOffset(type: PrayerType, deltaMinutes: Int) {
        val current = uiState.value.settings.manualOffsetsMinutes[type] ?: 0
        viewModelScope.launch { prayerPreferences.setManualOffset(type, current + deltaMinutes) }
    }

    fun togglePrayerEnabled(type: PrayerType, enabled: Boolean) {
        viewModelScope.launch { prayerPreferences.togglePrayerAdhanEnabled(type, enabled) }
    }

    fun setMuezzinForPrayer(type: PrayerType, muezzinId: String) {
        downloadMuezzinVoice(muezzinId, forceRedownload = false)
        viewModelScope.launch { prayerPreferences.setMuezzinForPrayer(type, muezzinId) }
    }

    fun applyMuezzinToAllPrayers(muezzinId: String) {
        downloadMuezzinVoice(muezzinId, forceRedownload = false)
        viewModelScope.launch { prayerPreferences.setMuezzinForAllPrayers(muezzinId) }
    }

    @androidx.annotation.OptIn(UnstableApi::class)
    fun previewMuezzinVoice(voice: MuezzinVoice) {
        if (_auxMeta.value.previewingMuezzinId == voice.id) {
            stopMuezzinPreview()
            return
        }
        stopMuezzinPreview()
        _auxMeta.update { it.copy(previewingMuezzinId = voice.id) }

        AudioBoostController.ensureAudibleStreamFloor(
            context = context,
            streamType = AudioManager.STREAM_MUSIC,
            minFraction = 0.98f
        )

        if (voice.isShortTakbirOnly) {
            playBundledPreviewAdhan(voice.id, shortTakbirs = true)
            return
        }

        val cached = AdhanPlaybackService.cachedFileForUrl(context, voice.audioUrl)
        val cachedValid = AdhanPlaybackService.isValidMp3File(cached)
        if (cached.exists() && !cachedValid) {
            runCatching { cached.delete() }
        }
        val mediaUri = if (cachedValid) {
            Uri.fromFile(cached)
        } else {
            Uri.parse(voice.audioUrl)
        }

        val exo = runCatching {
            val attrs = Media3AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .build()
            val httpFactory = DefaultHttpDataSource.Factory()
                .setAllowCrossProtocolRedirects(true)
                .setConnectTimeoutMs(6_000)
                .setReadTimeoutMs(8_000)
                .setUserAgent("RafiqAlQuran-Android/2.6")
            val dataSourceFactory = DefaultDataSource.Factory(context, httpFactory)
            ExoPlayer.Builder(context)
                .setMediaSourceFactory(DefaultMediaSourceFactory(context).setDataSourceFactory(dataSourceFactory))
                .setAudioAttributes(attrs, true)
                .build()
        }.getOrElse {
            playBundledPreviewAdhan(voice.id, shortTakbirs = voice.isShortTakbirOnly)
            return
        }

        var reachedReady = false
        var switchedFallback = false

        val watchdog = Runnable {
            if (!reachedReady && !switchedFallback && _auxMeta.value.previewingMuezzinId == voice.id) {
                switchedFallback = true
                playBundledPreviewAdhan(voice.id, shortTakbirs = voice.isShortTakbirOnly)
            }
        }
        previewWatchdogRunnable = watchdog
        previewHandler.postDelayed(watchdog, 4_500L)

        exo.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                if (audioSessionId > 0) {
                    previewAudioBoost.attachToSession(audioSessionId)
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    exo.volume = 1.0f
                    if (exo.audioSessionId > 0) {
                        previewAudioBoost.attachToSession(exo.audioSessionId)
                    }
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    reachedReady = true
                    previewWatchdogRunnable?.let { previewHandler.removeCallbacks(it) }
                    previewWatchdogRunnable = null
                    exo.volume = 1.0f
                    if (exo.audioSessionId > 0) {
                        previewAudioBoost.attachToSession(exo.audioSessionId)
                    }
                } else if (playbackState == Player.STATE_ENDED) {
                    stopMuezzinPreview()
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                if (!switchedFallback && _auxMeta.value.previewingMuezzinId == voice.id) {
                    switchedFallback = true
                    previewWatchdogRunnable?.let { previewHandler.removeCallbacks(it) }
                    previewWatchdogRunnable = null
                    playBundledPreviewAdhan(voice.id, shortTakbirs = voice.isShortTakbirOnly)
                }
            }
        })

        previewExoPlayer = exo
        runCatching {
            exo.volume = 1.0f
            exo.setMediaItem(MediaItem.fromUri(mediaUri))
            exo.prepare()
            exo.play()
        }.onFailure {
            playBundledPreviewAdhan(voice.id, shortTakbirs = voice.isShortTakbirOnly)
        }
    }

    private fun playBundledPreviewAdhan(voiceId: String, shortTakbirs: Boolean) {
        previewWatchdogRunnable?.let { previewHandler.removeCallbacks(it) }
        previewWatchdogRunnable = null
        previewCutoffRunnable?.let { previewHandler.removeCallbacks(it) }
        previewCutoffRunnable = null
        previewAudioBoost.release()
        runCatching {
            previewExoPlayer?.stop()
            previewExoPlayer?.release()
        }
        previewExoPlayer = null
        runCatching {
            previewPlayer?.let { mp ->
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        }
        previewPlayer = null
        _auxMeta.update { it.copy(previewingMuezzinId = voiceId) }

        val player = MediaPlayer()
        previewPlayer = player
        AudioBoostController.ensureAudibleStreamFloor(
            context = context,
            streamType = AudioManager.STREAM_MUSIC,
            minFraction = 0.98f
        )
        runCatching {
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            val afd = context.resources.openRawResourceFd(R.raw.adhan_makkah)
            player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            player.setVolume(1.0f, 1.0f)
            player.setOnCompletionListener {
                stopMuezzinPreview()
            }
            player.setOnErrorListener { _, _, _ ->
                stopMuezzinPreview()
                true
            }
            player.prepare()
            player.start()
            previewAudioBoost.attachToSession(player.audioSessionId)
            if (shortTakbirs) {
                val stopTask = Runnable { stopMuezzinPreview() }
                previewCutoffRunnable = stopTask
                previewHandler.postDelayed(stopTask, 21_200L)
            }
        }.onFailure {
            stopMuezzinPreview()
        }
    }

    fun stopMuezzinPreview() {
        previewWatchdogRunnable?.let { previewHandler.removeCallbacks(it) }
        previewWatchdogRunnable = null
        previewCutoffRunnable?.let { previewHandler.removeCallbacks(it) }
        previewCutoffRunnable = null
        previewAudioBoost.release()
        runCatching {
            previewExoPlayer?.stop()
            previewExoPlayer?.release()
        }
        previewExoPlayer = null
        runCatching {
            previewPlayer?.let { mp ->
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        }
        previewPlayer = null
        _auxMeta.update { it.copy(previewingMuezzinId = null) }
    }

    fun setShortTwoTakbirsOnly(enabled: Boolean) {
        viewModelScope.launch { prayerPreferences.setShortTwoTakbirsOnly(enabled) }
    }

    fun setFlipToSilenceEnabled(enabled: Boolean) {
        viewModelScope.launch { prayerPreferences.setFlipToSilenceEnabled(enabled) }
    }

    fun setFlashWithAdhanEnabled(enabled: Boolean) {
        viewModelScope.launch { prayerPreferences.setFlashWithAdhanEnabled(enabled) }
    }

    fun setVibrateWithAdhanEnabled(enabled: Boolean) {
        viewModelScope.launch { prayerPreferences.setVibrateWithAdhanEnabled(enabled) }
    }

    fun setShowNextPrayerNotification(enabled: Boolean) {
        viewModelScope.launch {
            prayerPreferences.setShowNextPrayerNotification(enabled)
            NextPrayerNotificationService.refresh(context, enabled, uiState.value.settings)
        }
    }

    fun openCalibrationSheet() {
        _auxMeta.update { it.copy(showCalibrationSheet = true) }
    }

    fun closeCalibrationSheet() {
        _auxMeta.update { it.copy(showCalibrationSheet = false) }
    }

    fun tapCalibrate() {
        _auxMeta.update { it.copy(calibrationTapCount = it.calibrationTapCount + 1) }
    }

    fun resetCalibration() {
        _auxMeta.update { it.copy(calibrationTapCount = 0) }
        viewModelScope.launch {
            prayerPreferences.setQiblaManualOffset(0f)
        }
    }

    fun selectQiblaAlgorithm(algorithm: QiblaCalibrationAlgorithm) {
        viewModelScope.launch {
            prayerPreferences.setQiblaAlgorithm(algorithm)
        }
    }

    fun setQiblaManualOffset(offsetDegrees: Float) {
        viewModelScope.launch {
            prayerPreferences.setQiblaManualOffset(offsetDegrees.coerceIn(-30f, 30f))
        }
    }

    fun toggleCompassSimulation(enabled: Boolean) {
        compassManager.setSimulationEnabled(enabled)
        if (!enabled) {
            _isCompassAutoSweep.value = false
        }
    }

    fun setSimulatedCompassAzimuth(degrees: Float) {
        compassManager.setSimulationEnabled(true)
        compassManager.setSimulatedAzimuth(degrees)
    }

    fun toggleCompassAutoSweep(enabled: Boolean) {
        _isCompassAutoSweep.value = enabled
        compassManager.setAutoSweepSimulation(enabled)
    }

    fun scheduleTestHeadsUpNotification() {
        val settings = uiState.value.settings
        val next = uiState.value.nextPrayer
        val prayerType = next?.type ?: PrayerType.DHUHR
        val muezzinId = if (settings.shortTwoTakbirsOnly) {
            "two_takbirs_short"
        } else {
            settings.prayerMuezzinIds[prayerType] ?: "alafasy_adhan"
        }
        val muezzin = PrayerCatalog.findMuezzinById(muezzinId)

        adhanScheduler.scheduleTestPrayerAlarm(
            delaySeconds = 3L,
            prayerName = prayerType.titleAr,
            prayerTimeText = next?.let { "%02d:%02d".format(it.dateTime.hour, it.dateTime.minute) } ?: "الآن",
            muezzinName = muezzin.nameAr,
            audioUrl = muezzin.audioUrl,
            shortTakbirs = muezzin.isShortTakbirOnly,
            flipToSilence = settings.flipToSilenceEnabled,
            flashWithAdhan = settings.flashWithAdhanEnabled,
            vibrateWithAdhan = settings.vibrateWithAdhanEnabled
        )
    }

    fun previewAdhanAlertPopup() {
        stopMuezzinPreview()
        val settings = uiState.value.settings
        val next = uiState.value.nextPrayer
        val prayerType = next?.type ?: PrayerType.DHUHR
        val muezzinId = if (settings.shortTwoTakbirsOnly) {
            "two_takbirs_short"
        } else {
            settings.prayerMuezzinIds[prayerType] ?: "alafasy_adhan"
        }
        val muezzin = PrayerCatalog.findMuezzinById(muezzinId)

        val intent = Intent(context, AdhanPlaybackService::class.java).apply {
            action = AdhanPlaybackService.ACTION_START_ADHAN
            putExtra(AdhanScheduler.EXTRA_PRAYER_NAME, prayerType.titleAr)
            putExtra(
                AdhanScheduler.EXTRA_PRAYER_TIME_TEXT,
                next?.let { "%02d:%02d".format(it.dateTime.hour, it.dateTime.minute) } ?: "الآن"
            )
            putExtra(AdhanScheduler.EXTRA_MUEZZIN_NAME, muezzin.nameAr)
            putExtra(AdhanScheduler.EXTRA_AUDIO_URL, muezzin.audioUrl)
            putExtra(AdhanScheduler.EXTRA_SHORT_TAKBIRS, muezzin.isShortTakbirOnly)
            putExtra(AdhanScheduler.EXTRA_FLIP_TO_SILENCE, settings.flipToSilenceEnabled)
            putExtra(AdhanScheduler.EXTRA_FLASH_WITH_ADHAN, settings.flashWithAdhanEnabled)
            putExtra(AdhanScheduler.EXTRA_VIBRATE_WITH_ADHAN, settings.vibrateWithAdhanEnabled)
            putExtra(AdhanPlaybackService.EXTRA_FORCE_FULLSCREEN_ACTIVITY, true)
        }
        runCatching { ContextCompat.startForegroundService(context, intent) }
            .onFailure {
                runCatching { context.startService(intent) }
            }
    }
}
