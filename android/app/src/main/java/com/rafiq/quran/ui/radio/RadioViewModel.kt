package com.rafiq.quran.ui.radio

import android.content.ComponentName
import android.content.Context
import android.net.Uri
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
import com.rafiq.quran.data.model.DownloadedSurahFile
import com.rafiq.quran.data.model.LiveRadioStation
import com.rafiq.quran.data.model.OfflinePlayOrder
import com.rafiq.quran.data.model.OfflineRadioStation
import com.rafiq.quran.data.model.RadioCatalog
import com.rafiq.quran.data.model.RadioConnectionState
import com.rafiq.quran.data.model.RadioStationGroup
import com.rafiq.quran.data.offline.OfflineAudioManager
import com.rafiq.quran.network.NetworkConnectivityObserver
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

enum class RadioTabMode(val titleAr: String) {
    LIVE("بث مباشر"),
    OFFLINE("محطات بدون نت")
}

data class RadioUiState(
    val activeTab: RadioTabMode = RadioTabMode.LIVE,
    val selectedGroup: RadioStationGroup = RadioStationGroup.ALL,
    val liveStations: List<LiveRadioStation> = RadioCatalog.liveStations,
    val selectedLiveStation: LiveRadioStation = RadioCatalog.liveStations.first(),
    val connectionState: RadioConnectionState = RadioConnectionState.IDLE,
    val activeStreamUrlIndex: Int = 0,
    val reconnectAttempt: Int = 0,
    val isOnline: Boolean = true,
    val isPlaying: Boolean = false,
    val offlineStations: List<OfflineRadioStation> = emptyList(),
    val selectedOfflineStationId: String? = null,
    val offlinePlayOrder: OfflinePlayOrder = OfflinePlayOrder.SEQUENTIAL,
    val currentOfflineTrackTitle: String? = null
)

@HiltViewModel
class RadioViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val offlineAudioManager: OfflineAudioManager,
    private val connectivityObserver: NetworkConnectivityObserver
) : ViewModel() {

    private val _activeTab = MutableStateFlow(RadioTabMode.LIVE)
    private val _selectedGroup = MutableStateFlow(RadioStationGroup.ALL)
    private val _selectedLiveStation = MutableStateFlow(RadioCatalog.liveStations.first())
    private val _connectionState = MutableStateFlow(RadioConnectionState.IDLE)
    private val _streamUrlIndex = MutableStateFlow(0)
    private val _reconnectAttempt = MutableStateFlow(0)
    private val _isPlaying = MutableStateFlow(false)
    private val _selectedOfflineStationId = MutableStateFlow<String?>("all_saved")
    private val _offlinePlayOrder = MutableStateFlow(OfflinePlayOrder.SEQUENTIAL)
    private val _currentTrackTitle = MutableStateFlow<String?>(null)

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var reconnectJob: Job? = null
    private var userRequestedLivePlayback = false

    val uiState: StateFlow<RadioUiState> = combine(
        _activeTab,
        _selectedGroup,
        _selectedLiveStation,
        _connectionState,
        _streamUrlIndex,
        _reconnectAttempt,
        connectivityObserver.isOnlineFlow,
        _isPlaying,
        offlineAudioManager.downloadedFiles,
        _selectedOfflineStationId,
        _offlinePlayOrder,
        _currentTrackTitle
    ) { values ->
        val tab = values[0] as RadioTabMode
        val group = values[1] as RadioStationGroup
        val liveStation = values[2] as LiveRadioStation
        val connState = values[3] as RadioConnectionState
        val urlIdx = values[4] as Int
        val attempt = values[5] as Int
        val isOnline = values[6] as Boolean
        val playing = values[7] as Boolean
        @Suppress("UNCHECKED_CAST")
        val downloaded = values[8] as List<DownloadedSurahFile>
        val selectedOfflineId = values[9] as String?
        val playOrder = values[10] as OfflinePlayOrder
        val trackTitle = values[11] as String?

        val filteredLive = if (group == RadioStationGroup.ALL) {
            RadioCatalog.liveStations
        } else {
            RadioCatalog.liveStations.filter { it.group == group }
        }
        val offlineStations = buildOfflineStations(downloaded)
        val effectiveConnectionState = if (!isOnline && tab == RadioTabMode.LIVE) {
            RadioConnectionState.NO_INTERNET
        } else {
            connState
        }

        RadioUiState(
            activeTab = tab,
            selectedGroup = group,
            liveStations = filteredLive,
            selectedLiveStation = liveStation,
            connectionState = effectiveConnectionState,
            activeStreamUrlIndex = urlIdx,
            reconnectAttempt = attempt,
            isOnline = isOnline,
            isPlaying = playing,
            offlineStations = offlineStations,
            selectedOfflineStationId = selectedOfflineId ?: offlineStations.firstOrNull()?.id,
            offlinePlayOrder = playOrder,
            currentOfflineTrackTitle = trackTitle
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RadioUiState()
    )

    fun selectGroup(group: RadioStationGroup) {
        _selectedGroup.value = group
    }

    init {
        connectMediaController()
        observeNetworkRecovery()
    }

    private fun buildOfflineStations(files: List<DownloadedSurahFile>): List<OfflineRadioStation> {
        if (files.isEmpty()) return emptyList()
        val stations = mutableListOf<OfflineRadioStation>()
        stations.add(
            OfflineRadioStation(
                id = "all_saved",
                titleAr = "محطة التلاوات المحفوظة",
                subtitleAr = "${files.size} تلاوة جاهزة بدون إنترنت",
                tracks = files
            )
        )
        files.groupBy { it.qariId }.forEach { (qariId, qariFiles) ->
            val qariName = qariFiles.first().qariNameAr
            stations.add(
                OfflineRadioStation(
                    id = "qari_$qariId",
                    titleAr = "محطة $qariName",
                    subtitleAr = "${qariFiles.size} سورة محفوظة",
                    tracks = qariFiles
                )
            )
        }
        return stations
    }

    private fun connectMediaController() {
        val token = SessionToken(context, ComponentName(context, QuranAudioService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        controllerFuture = future
        future.addListener({
            val controller = runCatching { future.get() }.getOrNull() ?: return@addListener
            mediaController = controller
            controller.volume = 1.0f
            controller.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    _isPlaying.value = isPlaying
                    if (isPlaying) {
                        controller.volume = 1.0f
                    }
                    if (isPlaying && _activeTab.value == RadioTabMode.LIVE) {
                        _connectionState.value = RadioConnectionState.CONNECTED
                        _reconnectAttempt.value = 0
                    }
                }

                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    _currentTrackTitle.value = mediaItem?.mediaMetadata?.title?.toString()
                }

                override fun onPlayerError(error: PlaybackException) {
                    if (_activeTab.value == RadioTabMode.LIVE && userRequestedLivePlayback) {
                        handleLiveStreamDrop()
                    }
                }
            })
        }, ContextCompat.getMainExecutor(context))
    }

    private fun observeNetworkRecovery() {
        viewModelScope.launch {
            connectivityObserver.isOnlineFlow.collect { online ->
                if (!online && _activeTab.value == RadioTabMode.LIVE) {
                    _connectionState.value = RadioConnectionState.NO_INTERNET
                } else if (
                    online &&
                    userRequestedLivePlayback &&
                    _activeTab.value == RadioTabMode.LIVE &&
                    _connectionState.value != RadioConnectionState.CONNECTED
                ) {
                    playLiveStation(_selectedLiveStation.value, rotateUrl = true)
                }
            }
        }
    }

    fun selectTab(tab: RadioTabMode) {
        _activeTab.value = tab
    }

    fun selectLiveStation(station: LiveRadioStation) {
        _selectedLiveStation.value = station
        _streamUrlIndex.value = 0
        _reconnectAttempt.value = 0
        playLiveStation(station, rotateUrl = false)
    }

    fun togglePlayPause() {
        val controller = mediaController ?: return
        if (_activeTab.value == RadioTabMode.LIVE) {
            if (controller.isPlaying) {
                userRequestedLivePlayback = false
                reconnectJob?.cancel()
                controller.pause()
                _connectionState.value = RadioConnectionState.IDLE
            } else {
                playLiveStation(_selectedLiveStation.value, rotateUrl = false)
            }
        } else {
            if (controller.isPlaying) {
                controller.pause()
            } else {
                val selectedId = uiState.value.selectedOfflineStationId
                val station = uiState.value.offlineStations.firstOrNull { it.id == selectedId }
                    ?: uiState.value.offlineStations.firstOrNull()
                if (station != null) {
                    playOfflineStation(station)
                }
            }
        }
    }

    fun refreshLiveStreamLink() {
        playLiveStation(_selectedLiveStation.value, rotateUrl = true)
    }

    fun nextStation() {
        if (_activeTab.value == RadioTabMode.LIVE) {
            val list = RadioCatalog.liveStations
            val currIdx = list.indexOfFirst { it.id == _selectedLiveStation.value.id }
            val next = list[(currIdx + 1) % list.size]
            selectLiveStation(next)
        } else {
            val stations = uiState.value.offlineStations
            if (stations.isEmpty()) return
            val currIdx = stations.indexOfFirst { it.id == uiState.value.selectedOfflineStationId }
            val next = stations[(currIdx + 1) % stations.size]
            playOfflineStation(next)
        }
    }

    fun selectOfflineStation(station: OfflineRadioStation) {
        _selectedOfflineStationId.value = station.id
        playOfflineStation(station)
    }

    fun setOfflinePlayOrder(order: OfflinePlayOrder) {
        _offlinePlayOrder.value = order
        mediaController?.shuffleModeEnabled = (order == OfflinePlayOrder.SHUFFLE)
    }

    fun skipToNextOfflineTrack() {
        mediaController?.seekToNextMediaItem()
    }

    private fun playLiveStation(station: LiveRadioStation, rotateUrl: Boolean) {
        userRequestedLivePlayback = true
        reconnectJob?.cancel()

        if (!connectivityObserver.isCurrentlyOnline()) {
            _connectionState.value = RadioConnectionState.NO_INTERNET
            return
        }

        val nextUrlIndex = if (rotateUrl) (_streamUrlIndex.value + 1) % station.streamUrls.size else _streamUrlIndex.value
        _streamUrlIndex.value = nextUrlIndex
        _connectionState.value = RadioConnectionState.RECONNECTING

        val streamUrl = station.getStreamUrlAt(nextUrlIndex)
        val mediaItem = MediaItem.Builder()
            .setUri(streamUrl)
            .setMediaId("radio_${station.id}")
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(station.nameAr)
                    .setArtist("راديو المصحف — بث مباشر")
                    .build()
            )
            .build()

        mediaController?.apply {
            shuffleModeEnabled = false
            repeatMode = Player.REPEAT_MODE_OFF
            setMediaItem(mediaItem)
            prepare()
            play()
        }
    }

    private fun handleLiveStreamDrop() {
        if (!connectivityObserver.isCurrentlyOnline()) {
            _connectionState.value = RadioConnectionState.NO_INTERNET
            return
        }
        _connectionState.value = RadioConnectionState.RECONNECTING
        val attempt = _reconnectAttempt.value + 1
        _reconnectAttempt.value = attempt

        val delayMillis = when {
            attempt <= 1 -> 2_000L
            attempt == 2 -> 4_000L
            else -> 8_000L
        }

        reconnectJob?.cancel()
        reconnectJob = viewModelScope.launch {
            delay(delayMillis)
            if (userRequestedLivePlayback && _activeTab.value == RadioTabMode.LIVE) {
                playLiveStation(_selectedLiveStation.value, rotateUrl = true)
            }
        }
    }

    private fun playOfflineStation(station: OfflineRadioStation) {
        userRequestedLivePlayback = false
        reconnectJob?.cancel()
        _selectedOfflineStationId.value = station.id

        val mediaItems = station.tracks.map { track ->
            MediaItem.Builder()
                .setUri(Uri.fromFile(File(track.filePath)))
                .setMediaId("offline_${track.qariId}_${track.surahNumber}")
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle("سورة ${track.surahNameAr}")
                        .setArtist("${track.qariNameAr} · ${station.titleAr}")
                        .build()
                )
                .build()
        }

        if (mediaItems.isEmpty()) return

        _currentTrackTitle.value = mediaItems.first().mediaMetadata.title?.toString()
        mediaController?.apply {
            setMediaItems(mediaItems)
            repeatMode = Player.REPEAT_MODE_ALL
            shuffleModeEnabled = (_offlinePlayOrder.value == OfflinePlayOrder.SHUFFLE)
            prepare()
            play()
        }
    }

    override fun onCleared() {
        reconnectJob?.cancel()
        controllerFuture?.let { MediaController.releaseFuture(it) }
        super.onCleared()
    }

    fun prevStation() {
        if (_activeTab.value == RadioTabMode.LIVE) {
            val list = RadioCatalog.liveStations
            val currIdx = list.indexOfFirst { it.id == _selectedLiveStation.value.id }
            val prevIdx = if (currIdx - 1 < 0) list.size - 1 else currIdx - 1
            selectLiveStation(list[prevIdx])
        } else {
            val stations = uiState.value.offlineStations
            if (stations.isEmpty()) return
            val currIdx = stations.indexOfFirst { it.id == uiState.value.selectedOfflineStationId }
            val prevIdx = if (currIdx - 1 < 0) stations.size - 1 else currIdx - 1
            playOfflineStation(stations[prevIdx])
        }
    }

}
