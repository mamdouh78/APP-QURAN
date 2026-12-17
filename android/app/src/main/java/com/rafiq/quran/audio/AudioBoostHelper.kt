package com.rafiq.quran.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.audiofx.DynamicsProcessing
import android.media.audiofx.LoudnessEnhancer
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import java.util.Locale
import kotlin.math.roundToInt

/**
 * أداة تحسين وضوح ونقاء الصوت في التطبيق (التلاوات، الراديو، الأذان، التفسير المسموع).
 * تستخدم DynamicsProcessing على أندرويد 9+ مع محدّد قمم حقيقي (0 dB post-gain) لمنع الخروشة والتشويش،
 * أو تعزيزاً معتدلاً (+3.5 إلى +4.5 dB) عبر LoudnessEnhancer عند عدم توفر DynamicsProcessing.
 */
class AudioBoostController(
    private val defaultGainMillibels: Int = DEFAULT_MEDIA_GAIN_MB,
    private val enableDynamicsProcessing: Boolean = true
) {
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var dynamicsProcessing: Any? = null
    private var attachedSessionId: Int = 0

    fun attachToSession(audioSessionId: Int, gainMillibels: Int = defaultGainMillibels) {
        if (audioSessionId <= 0) return
        val isAdhanProfile = gainMillibels >= ADHAN_BOOST_GAIN_MB

        if (attachedSessionId == audioSessionId && (loudnessEnhancer != null || dynamicsProcessing != null)) {
            if (dynamicsProcessing != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                runCatching {
                    (dynamicsProcessing as? DynamicsProcessing)?.enabled = true
                }
            } else {
                runCatching {
                    loudnessEnhancer?.setTargetGain(gainMillibels.coerceAtMost(MAX_SAFE_ENHANCER_MB))
                    loudnessEnhancer?.enabled = true
                }
            }
            return
        }

        release()
        attachedSessionId = audioSessionId

        var dynamicsAttached = false
        if (enableDynamicsProcessing && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            dynamicsAttached = runCatching {
                val inputGainDb = if (isAdhanProfile) 4.0f else 2.5f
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
                            3.0f,
                            160.0f,
                            20.0f,
                            -1.5f,
                            0.0f
                        )
                    )
                }.build()

                val dp = DynamicsProcessing(0, audioSessionId, config).apply {
                    enabled = true
                }
                if (dp.enabled) {
                    dynamicsProcessing = dp
                    true
                } else {
                    dp.release()
                    false
                }
            }.getOrDefault(false)
        }

        // عدم تكديس LoudnessEnhancer فوق DynamicsProcessing منعاً للتشويش والخروشة؛ يُفعّل فقط كبديل
        if (!dynamicsAttached) {
            runCatching {
                val enhancer = LoudnessEnhancer(audioSessionId)
                enhancer.setTargetGain(gainMillibels.coerceAtMost(MAX_SAFE_ENHANCER_MB))
                enhancer.enabled = true
                if (enhancer.enabled) {
                    loudnessEnhancer = enhancer
                } else {
                    enhancer.release()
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
        const val DEFAULT_MEDIA_GAIN_MB = 300 // +3.0 dB تعلية نقية وآمنة للتلاوات والراديو بدون تشويش
        const val ADHAN_SAFE_GAIN_MB = 350 // +3.5 dB تعلية صافية للأجهزة الأقدم من أندرويد 9
        const val ADHAN_BOOST_GAIN_MB = 450 // +4.5 dB حد آمن مع معالجة القمم الصافية
        const val MAX_SAFE_ENHANCER_MB = 500 // +5.0 dB سقف أقصى لمنع التشويش الرقمي (Clipping)

        private val MALE_ARABIC_VOICE_HINTS = listOf(
            "ard-local",
            "ard-network",
            "are-local",
            "are-network",
            "#male",
            "male_",
            "-male",
            "_male",
            "male",
            "maged",
            "majed",
            "tarik",
            "tariq",
            "hamed",
            "fahd",
            "naif",
            "nawwaf",
            "salim",
            "mohamed",
            "zayd",
            "hussain",
            "shakir",
            "hamdan",
            "jamal",
            "omar",
            "basil",
            "khalid"
        )

        private val FEMALE_ARABIC_VOICE_HINTS = listOf(
            "arc-local",
            "arc-network",
            "arz-local",
            "arz-network",
            "#female",
            "female_",
            "-female",
            "_female",
            "female",
            "woman",
            "girl",
            "laila",
            "layla",
            "zeina",
            "hoda",
            "salma",
            "amira",
            "fatima",
            "rana",
            "zariyah",
            "mariam",
            "noura",
            "sara",
            "nada",
            "maya",
            "farah"
        )

        fun ensureAudibleStreamFloor(
            context: Context,
            streamType: Int = AudioManager.STREAM_MUSIC,
            minFraction: Float = 0.88f
        ): Boolean {
            return runCatching {
                val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
                val maxVol = audioManager.getStreamMaxVolume(streamType)
                if (maxVol <= 0) return false
                val currentVol = audioManager.getStreamVolume(streamType)
                val targetMin = (maxVol * minFraction.coerceIn(0.1f, 1.0f)).roundToInt().coerceIn(1, maxVol)
                if (currentVol < targetMin) {
                    runCatching { audioManager.setStreamVolume(streamType, targetMin, 0) }
                }
                audioManager.getStreamVolume(streamType) > 0
            }.getOrDefault(false)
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

        fun prepareArabicSpeechText(rawText: String): String {
            if (rawText.isBlank()) return ""
            var text = rawText
                .replace("\uFDFA", " صلى الله عليه وسلم ")
                .replace("\uFDFB", " جل جلاله ")
                .replace(Regex("﴿\\s*[0-9٠-٩]+\\s*﴾"), " ، ")
                .replace("ٱ", "ا")
                .replace("ٲ", "ا")
                .replace("ٳ", "ا")
                .replace("ـ\u0670", "ا")
                .replace(Regex("ى[\u064E\u0670]+"), "ى")
                .replace(Regex("و\u0670"), "ا")
                .replace(Regex("([ءأ])\u064E?\u0670?ا"), "آ")
                .replace("\u0670", "ا")
                .replace('ـ', ' ')
                .replace('﴿', ' ')
                .replace('﴾', ' ')
                .replace('❁', ' ')
                .replace('«', ' ')
                .replace('»', ' ')
                .replace('•', ' ')
                .replace('۞', ' ')
                .replace('۩', ' ')
                .replace('—', '،')
                .replace('–', '،')

            val cleaned = buildString(text.length) {
                for (ch in text) {
                    if (ch in '\u06D6'..'\u06ED' || ch in '\u0653'..'\u065F') {
                        continue
                    }
                    append(ch)
                }
            }
            return cleaned
                .replace(Regex("[\\r\\n]+"), " . ")
                .replace(Regex("\\s+"), " ")
                .trim()
        }

        fun configureArabicMaleTts(tts: TextToSpeech): Pair<Boolean, String?> {
            configureTtsAudio(tts)
            val candidateLocales = listOf(
                Locale("ar", "SA"),
                Locale("ar", "EG"),
                Locale("ar", "AE"),
                Locale("ar")
            )
            var supportedLocale: Locale? = null
            for (loc in candidateLocales) {
                val res = runCatching { tts.setLanguage(loc) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
                if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                    supportedLocale = loc
                    break
                }
            }

            var isConfirmedMale = false
            runCatching {
                val arabicVoices = tts.voices
                    ?.filter { it.locale?.language?.lowercase()?.startsWith("ar") == true }
                    .orEmpty()

                fun scoreVoice(v: Voice): Int {
                    val features = v.features.orEmpty()
                    if (features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)) {
                        return -5000
                    }
                    val nameLower = v.name?.lowercase().orEmpty()
                    if (FEMALE_ARABIC_VOICE_HINTS.any { nameLower.contains(it) }) {
                        return -1000
                    }
                    var score = 0
                    if (MALE_ARABIC_VOICE_HINTS.any { nameLower.contains(it) }) {
                        score += 500
                    }
                    if (!v.isNetworkConnectionRequired) {
                        score += 100
                    }
                    when (v.locale?.country?.lowercase().orEmpty()) {
                        "sa", "xa" -> score += 45
                        "eg" -> score += 30
                    }
                    if (v.quality >= Voice.QUALITY_HIGH) {
                        score += 20
                    }
                    return score
                }

                val chosenVoice = arabicVoices
                    .filter { scoreVoice(it) > -1000 }
                    .maxByOrNull { scoreVoice(it) }
                    ?: arabicVoices
                        .filter { !it.features.orEmpty().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) }
                        .maxByOrNull { scoreVoice(it) }

                if (chosenVoice != null) {
                    chosenVoice.locale?.let { loc ->
                        val res = tts.setLanguage(loc)
                        if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                            supportedLocale = loc
                        }
                    }
                    tts.voice = chosenVoice
                    val chosenName = chosenVoice.name?.lowercase().orEmpty()
                    isConfirmedMale = MALE_ARABIC_VOICE_HINTS.any { chosenName.contains(it) }
                } else if (supportedLocale != null) {
                    tts.setLanguage(supportedLocale)
                }
            }

            runCatching {
                // عند توفر صوت رجالي حقيقي نحافظ على طبقة قريبة من الطبيعية لسلامة مخارج الحروف، وفي غيره نخفض الطبقة
                tts.setPitch(if (isConfirmedMale) 0.92f else 0.78f)
            }

            return if (supportedLocale != null) {
                true to null
            } else {
                false to "قد يتطلب النطق العربي السليم تفعيل حزمة اللغة العربية في إعدادات تحويل النص إلى كلام بالجهاز"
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
