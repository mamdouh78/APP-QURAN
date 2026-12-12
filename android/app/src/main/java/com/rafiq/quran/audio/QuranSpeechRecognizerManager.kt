package com.rafiq.quran.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class SpeechRecognitionState(
    val isAvailable: Boolean = true,
    val isListening: Boolean = false,
    val partialTranscript: String = "",
    val rmsDb: Float = 0f,
    val errorMessage: String? = null
)

class QuranSpeechRecognizerManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var speechRecognizer: SpeechRecognizer? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var isContinuousSession = false
    private var partialCallback: ((String) -> Unit)? = null
    private var finalCallback: ((List<String>) -> Unit)? = null

    private val _state = MutableStateFlow(
        SpeechRecognitionState(isAvailable = SpeechRecognizer.isRecognitionAvailable(context))
    )
    val state: StateFlow<SpeechRecognitionState> = _state.asStateFlow()

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    fun startListening(
        onPartialResult: (String) -> Unit = {},
        onFinalResult: (List<String>) -> Unit
    ) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            _state.value = _state.value.copy(
                isAvailable = false,
                errorMessage = "خدمة التعرف الصوتي غير متوفرة على هذا الجهاز. يمكنك استخدام التسميع بالكتابة المباشرة."
            )
            return
        }

        isContinuousSession = true
        partialCallback = onPartialResult
        finalCallback = onFinalResult
        runOnMain { startRecognizerCycle() }
    }

    private fun startRecognizerCycle() {
        if (!isContinuousSession) return
        destroyRecognizerOnly()

        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        speechRecognizer = recognizer

        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _state.value = _state.value.copy(
                    isListening = true,
                    errorMessage = null
                )
            }

            override fun onBeginningOfSpeech() = Unit

            override fun onRmsChanged(rmsdB: Float) {
                val clamped = rmsdB.coerceAtLeast(0f)
                val prev = _state.value.rmsDb
                if (kotlin.math.abs(clamped - prev) >= 0.45f) {
                    _state.value = _state.value.copy(rmsDb = clamped)
                }
            }

            override fun onBufferReceived(buffer: ByteArray?) = Unit

            override fun onEndOfSpeech() {
                _state.value = _state.value.copy(rmsDb = 0f)
            }

            override fun onError(error: Int) {
                if (!isContinuousSession) {
                    _state.value = _state.value.copy(
                        isListening = false,
                        rmsDb = 0f,
                        partialTranscript = ""
                    )
                    return
                }
                // في الجلسة المستمرة لا نقطع التسميع عند الصمت المؤقت أو انشغال الميكروفون اللحظي بل نعيد التشغيل تلقائياً
                if (isContinuousSession && (
                        error == SpeechRecognizer.ERROR_NO_MATCH ||
                            error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT ||
                            error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY ||
                            error == SpeechRecognizer.ERROR_CLIENT
                        )
                ) {
                    // إذا التقط الجهاز كلمات جزئية قبل مهلة الصمت دون إرسال onResults نثبّتها بدلاً من ضياعها
                    val danglingPartial = _state.value.partialTranscript.trim()
                    _state.value = _state.value.copy(partialTranscript = "", rmsDb = 0f)
                    if (error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT && danglingPartial.isNotEmpty()) {
                        finalCallback?.invoke(listOf(danglingPartial))
                    }
                    scheduleRestart(delayMs = 140L)
                    return
                }

                val message = when (error) {
                    SpeechRecognizer.ERROR_AUDIO -> "تعذر التقاط الصوت من الميكروفون"
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "يرجى منح صلاحية الميكروفون للتسميع"
                    SpeechRecognizer.ERROR_NETWORK,
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "تحقق من اتصال الإنترنت لخدمة التعرف الصوتي"
                    else -> "تعذر إتمام التعرف الصوتي (رمز $error)"
                }
                isContinuousSession = false
                _state.value = _state.value.copy(
                    isListening = false,
                    rmsDb = 0f,
                    partialTranscript = "",
                    errorMessage = message
                )
            }

            override fun onResults(results: Bundle?) {
                val matches = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.map { it.trim() }
                    ?.filter { it.isNotEmpty() }
                    .orEmpty()
                _state.value = _state.value.copy(
                    partialTranscript = "",
                    rmsDb = 0f
                )
                if (matches.isNotEmpty()) {
                    finalCallback?.invoke(matches)
                }
                if (isContinuousSession) {
                    scheduleRestart(delayMs = 80L)
                } else {
                    _state.value = _state.value.copy(isListening = false)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                    .orEmpty()
                if (partial.isNotEmpty() && partial != _state.value.partialTranscript) {
                    _state.value = _state.value.copy(partialTranscript = partial)
                    partialCallback?.invoke(partial)
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-SA")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ar")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 900L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2400L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1500L)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }

        runCatching { recognizer.startListening(intent) }
            .onFailure {
                if (isContinuousSession) {
                    scheduleRestart(delayMs = 260L)
                }
            }
    }

    private fun scheduleRestart(delayMs: Long = 100L) {
        mainHandler.removeCallbacksAndMessages(null)
        mainHandler.postDelayed({
            if (isContinuousSession) {
                startRecognizerCycle()
            }
        }, delayMs)
    }

    fun stopListening() {
        isContinuousSession = false
        mainHandler.removeCallbacksAndMessages(null)
        runOnMain {
            runCatching { speechRecognizer?.stopListening() }
        }
        _state.value = _state.value.copy(isListening = false, rmsDb = 0f, partialTranscript = "")
    }

    fun clearError() {
        _state.value = _state.value.copy(errorMessage = null)
    }

    private fun destroyRecognizerOnly() {
        runCatching { speechRecognizer?.destroy() }
        speechRecognizer = null
    }

    fun destroy() {
        isContinuousSession = false
        mainHandler.removeCallbacksAndMessages(null)
        runOnMain { destroyRecognizerOnly() }
    }
}
