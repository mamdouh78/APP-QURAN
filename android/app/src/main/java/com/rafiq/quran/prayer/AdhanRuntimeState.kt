package com.rafiq.quran.prayer

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * حالة الأذان النشطة المشتركة بين الخدمة وإشعار التطبيق المنفرد وشاشة القفل.
 * تبقى الحالة نشطة ولا تُغلق إلا عند ضغط المستخدم صراحةً على زر «إغلاق الأذان».
 */
data class ActiveAdhanAlert(
    val prayerName: String,
    val prayerTimeText: String,
    val muezzinName: String,
    val audioUrl: String?,
    val shortTakbirs: Boolean,
    val flipToSilence: Boolean,
    val flashWithAdhan: Boolean = true,
    val vibrateWithAdhan: Boolean = true,
    val isAudioPlaying: Boolean,
    val isAudioSilenced: Boolean,
    val fromLockScreen: Boolean,
    val triggeredAtMillis: Long = System.currentTimeMillis()
)

object AdhanRuntimeState {
    private val _activeAlert = MutableStateFlow<ActiveAdhanAlert?>(null)
    val activeAlert: StateFlow<ActiveAdhanAlert?> = _activeAlert.asStateFlow()

    fun setActive(alert: ActiveAdhanAlert) {
        _activeAlert.value = alert
    }

    fun updatePlayback(isPlaying: Boolean, isSilenced: Boolean? = null) {
        _activeAlert.update { current ->
            current?.copy(
                isAudioPlaying = isPlaying,
                isAudioSilenced = isSilenced ?: current.isAudioSilenced
            )
        }
    }

    fun clear() {
        _activeAlert.value = null
    }
}
