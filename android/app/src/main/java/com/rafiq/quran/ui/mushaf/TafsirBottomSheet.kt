package com.rafiq.quran.ui.mushaf

import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.rafiq.quran.audio.AudioBoostController
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafiq.quran.data.model.Ayah
import com.rafiq.quran.data.model.AyahTafsir
import com.rafiq.quran.data.model.TafsirBook
import com.rafiq.quran.data.offline.TafsirDownloadState
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TafsirBottomSheet(
    ayah: Ayah,
    tafsir: AyahTafsir,
    books: List<TafsirBook>,
    selectedBookId: String,
    surahNameAr: String = "",
    isLoading: Boolean = false,
    errorMessage: String? = null,
    tafsirDownloadState: TafsirDownloadState = TafsirDownloadState(),
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    isBookmarked: Boolean = false,
    onToggleBookmark: (() -> Unit)? = null,
    onSelectBook: (String) -> Unit,
    onRetry: () -> Unit = {},
    onDownloadBook: (String) -> Unit = {},
    onPlayAyah: (() -> Unit)? = null,
    onBeforeSpeak: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var ttsInitialized by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }
    var pendingSpeakAfterInit by remember { mutableStateOf(false) }
    var speechSpeed by remember { mutableFloatStateOf(1.0f) }
    var ttsError by remember { mutableStateOf<String?>(null) }

    val selectedBook = remember(books, selectedBookId) {
        books.firstOrNull { it.id == selectedBookId } ?: books.firstOrNull()
    }
    val isSelectedBookDownloaded = selectedBookId in tafsirDownloadState.downloadedBookIds
    val isDownloadingThisBook = tafsirDownloadState.downloadingBookId == selectedBookId

    val ttsHolder = remember { arrayOfNulls<TextToSpeech>(1) }
    val tts = remember(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context.applicationContext) { status ->
            mainHandler.post {
                val activeTts = ttsHolder[0] ?: engine
                if (status == TextToSpeech.SUCCESS && activeTts != null) {
                    val locales = listOf(
                        Locale("ar", "EG"),
                        Locale("ar", "SA"),
                        Locale("ar")
                    )
                    var supported = false
                    for (loc in locales) {
                        val res = activeTts.setLanguage(loc)
                        if (res != TextToSpeech.LANG_MISSING_DATA &&
                            res != TextToSpeech.LANG_NOT_SUPPORTED
                        ) {
                            supported = true
                            break
                        }
                    }
                    AudioBoostController.configureTtsAudio(activeTts)
                    try {
                        val availableVoices = activeTts.voices
                        val maleVoice = availableVoices?.firstOrNull { v ->
                            val locStr = v.locale?.language?.lowercase().orEmpty()
                            val nameStr = v.name?.lowercase().orEmpty()
                            locStr.startsWith("ar") && (nameStr.contains("male") || nameStr.contains("maged") || nameStr.contains("tarik") || nameStr.contains("hamed") || nameStr.contains("fahd") || nameStr.contains("naif") || nameStr.contains("salim") || nameStr.contains("mohamed") || nameStr.contains("zayd") || nameStr.contains("hussain") || !nameStr.contains("female"))
                        } ?: availableVoices?.firstOrNull { v -> v.locale?.language?.lowercase().orEmpty().startsWith("ar") }
                        if (maleVoice != null) {
                            activeTts.voice = maleVoice
                        }
                    } catch (_: Exception) {}
                    activeTts.setPitch(0.88f)
                    ttsInitialized = true
                    if (!supported) {
                        ttsError = "قد يتطلب النطق العربي تفعيل صوت عربي في إعدادات تحويل النص إلى كلام بالجهاز"
                    } else {
                        ttsError = null
                    }
                    if (pendingSpeakAfterInit && !isLoading && tafsir.textAr.isNotBlank()) {
                        pendingSpeakAfterInit = false
                        onBeforeSpeak()
                        AudioBoostController.ensureAudibleStreamFloor(context, AudioManager.STREAM_MUSIC, 0.90f)
                        activeTts.setSpeechRate(speechSpeed)
                        val speakRes = activeTts.speak(
                            tafsir.textAr,
                            TextToSpeech.QUEUE_FLUSH,
                            AudioBoostController.createTtsFullVolumeParams(),
                            "tafsir_${UUID.randomUUID()}"
                        )
                        isSpeaking = speakRes == TextToSpeech.SUCCESS
                    }
                } else {
                    ttsInitialized = false
                    pendingSpeakAfterInit = false
                    ttsError = "تعذر تهيئة محرك القراءة الصوتية للتفسير على هذا الجهاز"
                }
            }
        }
        ttsHolder[0] = engine
        engine
    }

    DisposableEffect(tts) {
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                mainHandler.post { isSpeaking = true }
            }

            override fun onDone(utteranceId: String?) {
                mainHandler.post { isSpeaking = false }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                mainHandler.post { isSpeaking = false }
            }
        })
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun startTafsirSpeech(rate: Float = speechSpeed) {
        if (isLoading || tafsir.textAr.isBlank()) return
        onBeforeSpeak()
        if (!ttsInitialized) {
            pendingSpeakAfterInit = true
            return
        }
        AudioBoostController.ensureAudibleStreamFloor(context, AudioManager.STREAM_MUSIC, 0.90f)
        tts.setSpeechRate(rate)
        val result = tts.speak(
            tafsir.textAr,
            TextToSpeech.QUEUE_FLUSH,
            AudioBoostController.createTtsFullVolumeParams(),
            "tafsir_${UUID.randomUUID()}"
        )
        if (result == TextToSpeech.SUCCESS) {
            isSpeaking = true
            ttsError = null
        } else {
            ttsError = "تعذر تشغيل التفسير المسموع حالياً"
        }
    }

    LaunchedEffect(tafsir.bookId, tafsir.ayahNumber, tafsir.surahNumber, tafsir.textAr) {
        if (isSpeaking && !isLoading && tafsir.textAr.isNotBlank()) {
            startTafsirSpeech(speechSpeed)
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            tts.stop()
            isSpeaking = false
            pendingSpeakAfterInit = false
            onDismiss()
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (surahNameAr.isNotBlank()) {
                            "تفسير $surahNameAr — الآية ${ayah.numberInSurah}"
                        } else {
                            "تفسير الآية ${ayah.numberInSurah}"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    selectedBook?.let {
                        Text(
                            text = "${it.titleAr} · ${it.authorAr}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onPlayAyah != null) {
                        OutlinedButton(
                            onClick = {
                                tts.stop()
                                isSpeaking = false
                                onPlayAyah()
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "تلاوة",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("تلاوة", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    if (onToggleBookmark != null) {
                        androidx.compose.material3.IconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = if (isBookmarked) "إزالة العلامة" else "حفظ علامة مرجعية",
                                tint = if (isBookmarked) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }

                    androidx.compose.material3.IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (isFavorite) "إزالة من المفضلة" else "حفظ في المفضلة",
                            tint = if (isFavorite) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = ayah.textUthmani,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            // اختيار كتاب التفسير
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                books.forEach { book ->
                    val downloaded = book.id in tafsirDownloadState.downloadedBookIds
                    FilterChip(
                        selected = book.id == selectedBookId,
                        onClick = { onSelectBook(book.id) },
                        leadingIcon = if (downloaded) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.CloudDone,
                                    contentDescription = "محمّل بدون نت",
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        } else null,
                        label = { Text(book.titleAr) }
                    )
                }
            }

            // شريط حالة تنزيل كتاب التفسير للعمل بدون إنترنت
            selectedBook?.let { book ->
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when {
                                    isSelectedBookDownloaded -> "كتاب (${book.titleAr}) محفوظ بالكامل ويعمل بدون إنترنت"
                                    isDownloadingThisBook -> "جاري تنزيل (${book.titleAr}) للعمل بدون نت... ${tafsirDownloadState.progressPercent}%"
                                    else -> "يمكنك تنزيل (${book.titleAr}) كاملاً (${book.approxSizeMb.ifBlank { "3.5 MB" }}) بدون نت"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            if (!isSelectedBookDownloaded) {
                                TextButton(
                                    onClick = { onDownloadBook(book.id) },
                                    enabled = tafsirDownloadState.downloadingBookId == null,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudDownload,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("تنزيل", fontSize = 12.sp)
                                }
                            }
                        }
                        if (isDownloadingThisBook) {
                            LinearProgressIndicator(
                                progress = { tafsirDownloadState.progressPercent / 100f },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // شريط التفسير المسموع
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        if (isSpeaking) {
                            tts.stop()
                            isSpeaking = false
                            pendingSpeakAfterInit = false
                        } else {
                            startTafsirSpeech()
                        }
                    },
                    enabled = !isLoading && errorMessage == null,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isSpeaking) "إيقاف التفسير" else "استماع للتفسير",
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(0.85f, 1.0f, 1.25f).forEach { speed ->
                        val selected = speechSpeed == speed
                        FilterChip(
                            selected = selected,
                            onClick = {
                                speechSpeed = speed
                                if (isSpeaking) {
                                    startTafsirSpeech(speed)
                                }
                            },
                            label = {
                                Text(
                                    text = "${speed}x",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        )
                    }
                }
            }

            ttsError?.let { errorMsg ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = errorMsg,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 100.dp, max = 280.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when {
                    isLoading -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(vertical = 12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = "جاري جلب التفسير المعتمد للآية...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    errorMessage != null -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = errorMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                                OutlinedButton(onClick = onRetry) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("إعادة المحاولة")
                                }
                            }
                        }
                    }

                    else -> {
                        Text(
                            text = tafsir.textAr,
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 26.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
