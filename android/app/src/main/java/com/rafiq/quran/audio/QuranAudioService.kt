package com.rafiq.quran.audio

import android.media.AudioManager
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

@OptIn(UnstableApi::class)
class QuranAudioService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private val audioBoostController = AudioBoostController(
        defaultGainMillibels = AudioBoostController.DEFAULT_MEDIA_GAIN_MB,
        enableDynamicsProcessing = true
    )

    override fun onCreate() {
        super.onCreate()
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()

        player.volume = 1.0f
        if (player.audioSessionId > 0) {
            audioBoostController.attachToSession(player.audioSessionId)
        }

        player.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                audioBoostController.attachToSession(audioSessionId)
            }

            override fun onMediaItemTransition(mediaItem: androidx.media3.common.MediaItem?, reason: Int) {
                player.volume = 1.0f
                if (player.audioSessionId > 0) {
                    audioBoostController.attachToSession(player.audioSessionId)
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    player.volume = 1.0f
                    if (player.audioSessionId > 0) {
                        audioBoostController.attachToSession(player.audioSessionId)
                    }
                    AudioBoostController.ensureAudibleStreamFloor(
                        context = this@QuranAudioService,
                        streamType = AudioManager.STREAM_MUSIC,
                        minFraction = 0.96f
                    )
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    player.volume = 1.0f
                    if (player.audioSessionId > 0) {
                        audioBoostController.attachToSession(player.audioSessionId)
                    }
                    AudioBoostController.ensureAudibleStreamFloor(
                        context = this@QuranAudioService,
                        streamType = AudioManager.STREAM_MUSIC,
                        minFraction = 0.96f
                    )
                }
            }
        })

        mediaSession = MediaSession.Builder(this, player).build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onDestroy() {
        audioBoostController.release()
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }
}
