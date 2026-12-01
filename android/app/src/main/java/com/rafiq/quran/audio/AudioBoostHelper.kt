package com.rafiq.quran.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.audiofx.DynamicsProcessing
import android.media.audiofx.LoudnessEnhancer
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import kotlin.math.roundToInt

/**
 * أداة رفع وتعزيز وضوح الصوت في التطبيق (التلاوات، الراديو، الأذان، التفسير المسموع).
 * تدمج LoudnessEnhancer (+17.5 إلى +24 dB) مع DynamicsProcessing (مكبر وضابط قمم رقمي بدون تشويش)
 * على أندرويد 9+، بالإضافة لرفع حد قناة الصوت لضمان خروج صوت قوي ومرتفع ونقي.
 */
class AudioBoostController(
    private val defaultGainMillibels: Int = DEFAULT_MEDIA_GAIN_MB
) {
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var dynamicsProcessing: Any? = null
    private var attachedSessionId: Int = 0

    fun attachToSession(audioSessionId: Int, gainMillibels: Int = defaultGainMillibels) {
        if (audioSessionId <= 0) return
        val isAdhanProfile = gainMillibels >= ADHAN_BOOST_GAIN_MB

        if (attachedSessionId == audioSessionId && (loudnessEnhancer != null || dynamicsProcessing != null)) {
            runCatching {
                loudnessEnhancer?.setTargetGain(gainMillibels)
                loudnessEnhancer?.enabled = true
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                runCatching {
                    (dynamicsProcessing as? DynamicsProcessing)?.enabled = true
                }
            }
            return
        }

        release()
        attachedSessionId = audioSessionId

        runCatching {
            loudnessEnhancer = LoudnessEnhancer(audioSessionId).apply {
                setTargetGain(gainMillibels)
                enabled = true
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            runCatching {
                val inputGainDb = if (isAdhanProfile) 7.0f else 5.0f
                val postGainDb = if (isAdhanProfile) 6.0f else 4.5f
                val config = DynamicsProcessing.Config.Builder(
                    DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                    2,
                    false,
                    0,
                    false,
                    0,
                    false,
                    0,
                    true
                ).apply {
                    setInputGainAllChannelsTo(inputGainDb)
                    setLimiterAllChannelsTo(
                        DynamicsProcessing.Limiter(
                            true,
                            true,
                            0,
                            2.0f,
                            75.0f,
                            6.0f,
                            -2.0f,
                            postGainDb
                        )
                    )
                }.build()

                dynamicsProcessing = DynamicsProcessing(0, audioSessionId, config).apply {
                    enabled = true
                }
            }
        }
    }

    fun release() {
        runCatching {
            loudnessEnhancer?.enabled = false
            loudnessEnhancer?.release()
        }
        loudnessEnhancer = null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            runCatching {
                (dynamicsProcessing as? DynamicsProcessing)?.apply {
                    enabled = false
                    release()
                }
            }
        }
        dynamicsProcessing = null
        attachedSessionId = 0
    }

    companion object {
        const val DEFAULT_MEDIA_GAIN_MB = 1750 // +17.5 dB تعلية قوية ونقية للتلاوات والراديو والمعاينة
        const val ADHAN_BOOST_GAIN_MB = 2400 // +24.0 dB تعلية قصوى للأذان مع حامي منع التشويش

        fun ensureAudibleStreamFloor(
            context: Context,
            streamType: Int = AudioManager.STREAM_MUSIC,
            minFraction: Float = 0.88f
        ) {
            runCatching {
                val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
                val maxVol = audioManager.getStreamMaxVolume(streamType)
                if (maxVol <= 0) return
                val currentVol = audioManager.getStreamVolume(streamType)
                val targetMin = (maxVol * minFraction.coerceIn(0.1f, 1.0f)).roundToInt().coerceIn(1, maxVol)
                if (currentVol < targetMin) {
                    audioManager.setStreamVolume(streamType, targetMin, 0)
                }
            }
        }

        fun configureTtsAudio(tts: TextToSpeech) {
            runCatching {
                tts.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
            }
        }

        fun createTtsFullVolumeParams(): Bundle {
            return Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
                putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC)
            }
        }
    }
}
