package com.rafiq.quran.ui.hub

import android.media.AudioManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.rafiq.quran.audio.AudioBoostController
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.text.input.KeyboardType
import androidx.core.content.ContextCompat
import com.rafiq.quran.calendar.IslamicCalendarCatalog
import com.rafiq.quran.data.model.AdhkarReminderConfig
import com.rafiq.quran.data.model.KhatmahPlan
import com.rafiq.quran.ui.adhkar.AdhkarAndMoreScreen
import com.rafiq.quran.ui.calendar.HijriCalendarScreen
import com.rafiq.quran.ui.mushaf.MushafViewModel
import com.rafiq.quran.ui.mushaf.MutashabihatExplorerScreen
import com.rafiq.quran.ui.prayer.PrayerScreen
import com.rafiq.quran.ui.radio.RadioScreen
import com.rafiq.quran.ui.radio.RadioViewModel
import com.rafiq.quran.ui.recitation.RecitationScreen
import com.rafiq.quran.ui.settings.SettingsScreen
import com.rafiq.quran.ui.settings.StorageManagementScreen
import com.rafiq.quran.ui.stats.ReadingStatsScreen
import com.rafiq.quran.ui.theme.LocalHomePalette
import java.time.DayOfWeek
import java.util.Locale
import java.util.UUID

enum class LibrarySubTab(val titleAr: String) {
    RADIO("الإذاعة"),
    BOOKS("الكتب"),
    RECITATION("التسميع"),
    ADHKAR("الأذكار"),
    FAVORITES("المفضلة")
}

enum class MoreSubTab(val titleAr: String) {
    MENU("المزيد"),
    PRAYER("أوقات الصلاة والقبلة"),
    CALENDAR("التقويم الهجري"),
    MUTASHABIHAT("متشابهات القرآن"),
    STATS("إحصائيات القراءة"),
    WIRD_REMINDER("تذكير الورد والأذكار"),
    SETTINGS("الإعدادات وعن التطبيق"),
    STORAGE_MANAGEMENT("إدارة التخزين")
}

@Composable
fun LibraryHubScreen(
    activeTab: LibrarySubTab,
    onSelectTab: (LibrarySubTab) -> Unit,
    onOpenMushafPage: (Int) -> Unit = {},
    onOpenReminderSettings: () -> Unit = {},
    radioViewModel: RadioViewModel = hiltViewModel()
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LibrarySubTab.entries.forEach { tab ->
                FilterChip(
                    selected = activeTab == tab,
                    onClick = { onSelectTab(tab) },
                    label = { Text(tab.titleAr, maxLines = 1, softWrap = false) }
                )
            }
        }
        HorizontalDivider()
        Box(modifier = Modifier.weight(1f)) {
            when (activeTab) {
                LibrarySubTab.RADIO -> RadioScreen(viewModel = radioViewModel)
                LibrarySubTab.BOOKS -> IslamicBooksScreen()
                LibrarySubTab.RECITATION -> RecitationScreen()
                LibrarySubTab.ADHKAR -> AdhkarAndMoreScreen(
                    onOpenReminderSettings = onOpenReminderSettings
                )
                LibrarySubTab.FAVORITES -> FavoritesLibraryScreen(
                    onOpenInMushaf = onOpenMushafPage
                )
            }
        }
    }
}

@Composable
fun FavoritesLibraryScreen(
    onOpenInMushaf: (Int) -> Unit,
    viewModel: MushafViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val favorites = state.preferences.favoriteAyahs
    val homePalette = LocalHomePalette.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var searchQuery by remember { mutableStateOf("") }
    var expandedKey by remember { mutableStateOf<String?>(null) }
    val selectedBookByKey = remember { mutableStateMapOf<String, String>() }
    var speakingKey by remember { mutableStateOf<String?>(null) }
    var speechSpeed by remember { mutableFloatStateOf(1.0f) }
    var ttsError by remember { mutableStateOf<String?>(null) }

    val tts = remember(context) {
        var engineRef: TextToSpeech? = null
        engineRef = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engineRef?.let {
                    val (supported, errMsg) = AudioBoostController.configureArabicMaleTts(it)
                    if (!supported) {
                        ttsError = errMsg
                    }
                }
            }
        }
        engineRef
    }

    DisposableEffect(tts) {
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) {
                speakingKey = null
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                speakingKey = null
            }
        })
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun speakTafsir(key: String, text: String, rate: Float = speechSpeed) {
        viewModel.pauseAudioForTafsir()
        AudioBoostController.ensureAudibleStreamFloor(context, AudioManager.STREAM_MUSIC, 0.90f)
        AudioBoostController.configureArabicMaleTts(tts)
        tts.setSpeechRate(rate)
        val speechText = AudioBoostController.prepareArabicSpeechText(text)
        val result = tts.speak(
            speechText,
            TextToSpeech.QUEUE_FLUSH,
            AudioBoostController.createTtsFullVolumeParams(),
            "fav_tafsir_${UUID.randomUUID()}"
        )
        if (result == TextToSpeech.SUCCESS) {
            speakingKey = key
            ttsError = null
        } else {
            ttsError = "تعذر تشغيل التفسير المسموع حالياً"
        }
    }

    val filteredFavorites = remember(favorites, searchQuery) {
        val q = searchQuery.trim()
        if (q.isBlank()) favorites
        else favorites.filter {
            it.surahNameAr.contains(q) ||
                it.textUthmani.contains(q) ||
                it.ayahNumber.toString().contains(q)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "الآيات المفضلة",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "آياتك المحفوظة مع التفسير المقروء والمسموع",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${favorites.size} آية",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (favorites.isNotEmpty()) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("ابحث باسم السورة أو نص الآية...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    shape = RoundedCornerShape(14.dp)
                )
            }
        }

        ttsError?.let { err ->
            item {
                Text(
                    text = err,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        if (favorites.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, homePalette.goldBorder, RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = Color(0xFFE11D48),
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "لا توجد آيات في المفضلة بعد",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "افتح المصحف واضغط على أي آية أو قائمة آيات الصفحة لحفظها هنا والاستماع لتفسيرها في أي وقت.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Button(onClick = { onOpenInMushaf(1) }) {
                            Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تصفح المصحف لحفظ آيات")
                        }
                    }
                }
            }
        } else {
            items(filteredFavorites, key = { "${it.surahNumber}_${it.ayahNumber}" }) { item ->
                val itemKey = "${item.surahNumber}_${item.ayahNumber}"
                val bookId = selectedBookByKey[itemKey] ?: state.preferences.selectedTafsirBookId
                val isSpeakingThis = speakingKey == itemKey
                val isExpanded = expandedKey == itemKey || isSpeakingThis
                LaunchedEffect(item.surahNumber, item.ayahNumber, bookId, isExpanded) {
                    if (isExpanded) {
                        viewModel.loadTafsirForFavorite(item.surahNumber, item.ayahNumber, bookId)
                    }
                }
                val tafsir = state.favoriteTafsirs["${item.surahNumber}_${item.ayahNumber}_$bookId"]
                    ?: viewModel.getTafsirForFavorite(item.surahNumber, item.ayahNumber, bookId)

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, homePalette.goldBorder, RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "سورة ${item.surahNameAr} · آية ${item.ayahNumber} · ص ${item.page}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(
                                onClick = {
                                    if (isSpeakingThis) {
                                        tts.stop()
                                        speakingKey = null
                                    }
                                    viewModel.removeFavoriteAyah(item.surahNumber, item.ayahNumber)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "إزالة من المفضلة",
                                    tint = Color(0xFFE11D48)
                                )
                            }
                        }

                        Text(
                            text = "${item.textUthmani} ﴿${item.ayahNumber}﴾",
                            style = MaterialTheme.typography.titleMedium,
                            lineHeight = MaterialTheme.typography.titleLarge.lineHeight
                        )

                        if (isExpanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.06f))
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    state.tafsirBooks.forEach { book ->
                                        FilterChip(
                                            selected = book.id == bookId,
                                            onClick = {
                                                selectedBookByKey[itemKey] = book.id
                                                if (isSpeakingThis) {
                                                    val nextTafsir = viewModel.getTafsirForFavorite(
                                                        item.surahNumber,
                                                        item.ayahNumber,
                                                        book.id
                                                    )
                                                    speakTafsir(itemKey, nextTafsir.textAr)
                                                }
                                            },
                                            label = { Text(book.titleAr, maxLines = 1) }
                                        )
                                    }
                                }

                                if (isSpeakingThis) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "جاري الاستماع للتفسير...",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            listOf(0.85f, 1.0f, 1.25f).forEach { speed ->
                                                FilterChip(
                                                    selected = speechSpeed == speed,
                                                    onClick = {
                                                        speechSpeed = speed
                                                        speakTafsir(itemKey, tafsir.textAr, speed)
                                                    },
                                                    label = { Text("${speed}x") }
                                                )
                                            }
                                        }
                                    }
                                }

                                Text(
                                    text = tafsir.textAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    expandedKey = itemKey
                                    if (isSpeakingThis) {
                                        tts.stop()
                                        speakingKey = null
                                    } else {
                                        speakTafsir(itemKey, tafsir.textAr)
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isSpeakingThis) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isSpeakingThis) "إيقاف التفسير" else "استماع للتفسير")
                            }

                            OutlinedButton(
                                onClick = {
                                    expandedKey = if (expandedKey == itemKey) null else itemKey
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(if (isExpanded) "إخفاء التفسير" else "التفسير")
                            }

                            OutlinedButton(
                                onClick = {
                                    tts.stop()
                                    speakingKey = null
                                    onOpenInMushaf(item.page)
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("المصحف")
                            }

                            IconButton(
                                onClick = {
                                    clipboard.setText(
                                        AnnotatedString("${item.textUthmani} ﴿${item.ayahNumber}﴾ — [سورة ${item.surahNameAr}]")
                                    )
                                }
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ الآية")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MoreHubScreen(
    activeTab: MoreSubTab,
    onSelectTab: (MoreSubTab) -> Unit,
    onOpenLibraryTab: (LibrarySubTab) -> Unit,
    onOpenMushafPage: (Int) -> Unit = {}
) {
    val homePalette = LocalHomePalette.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (activeTab != MoreSubTab.MENU) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(
                    onClick = {
                        if (activeTab == MoreSubTab.STORAGE_MANAGEMENT) {
                            onSelectTab(MoreSubTab.SETTINGS)
                        } else {
                            onSelectTab(MoreSubTab.MENU)
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "العودة",
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (activeTab == MoreSubTab.STORAGE_MANAGEMENT) "الإعدادات" else "المزيد",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
                Text(
                    text = activeTab.titleAr,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            HorizontalDivider()
        }

        Box(modifier = Modifier.weight(1f)) {
            when (activeTab) {
                MoreSubTab.MENU -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Column {
                                Text(
                                    text = "مركز الأقسام والأدوات",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "كل خدمات «رفيق القرآن» مرتبة لسهولة الوصول",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        item {
                            MoreGroupCard(
                                groupTitle = "العبادات والمواقيت",
                                borderColor = homePalette.goldBorder,
                                items = listOf(
                                    MoreMenuItem(
                                        title = "أوقات الصلاة والأذان والقبلة",
                                        subtitle = "المواقيت الخمسة، المؤذنون، وبوصلة القبلة",
                                        icon = Icons.Rounded.Explore,
                                        onClick = { onSelectTab(MoreSubTab.PRAYER) }
                                    ),
                                    MoreMenuItem(
                                        title = "التقويم الهجري والمناسبات",
                                        subtitle = IslamicCalendarCatalog.formatDualTodaySummary(),
                                        icon = Icons.Rounded.CalendarMonth,
                                        onClick = { onSelectTab(MoreSubTab.CALENDAR) }
                                    )
                                )
                            )
                        }

                        item {
                            MoreGroupCard(
                                groupTitle = "التدبر والمتابعة",
                                borderColor = homePalette.goldBorder,
                                items = listOf(
                                    MoreMenuItem(
                                        title = "متشابهات القرآن الكريم",
                                        subtitle = "ضبط الآيات المتشابهة بالرسم العثماني والانتقال لمواضعها",
                                        icon = Icons.Rounded.MenuBook,
                                        onClick = { onSelectTab(MoreSubTab.MUTASHABIHAT) }
                                    ),
                                    MoreMenuItem(
                                        title = "الآيات المفضلة والتفسير المسموع",
                                        subtitle = "عرض الآيات المحفوظة والاستماع لتفسيرها في المكتبة",
                                        icon = Icons.Rounded.Favorite,
                                        onClick = { onOpenLibraryTab(LibrarySubTab.FAVORITES) }
                                    ),
                                    MoreMenuItem(
                                        title = "تذكير الورد اليومي والأذكار",
                                        subtitle = "توقيت الورد بالساعة والدقيقة، وتنبيهات أذكار الصباح والمساء",
                                        icon = Icons.Rounded.NotificationsActive,
                                        onClick = { onSelectTab(MoreSubTab.WIRD_REMINDER) }
                                    ),
                                    MoreMenuItem(
                                        title = "إحصائيات القراءة والختمة",
                                        subtitle = "تتبع الصفحات المقروءة وجلسات التلاوة اليومية",
                                        icon = Icons.Rounded.TrendingUp,
                                        onClick = { onSelectTab(MoreSubTab.STATS) }
                                    ),
                                    MoreMenuItem(
                                        title = "حصن المسلم والمسبحة",
                                        subtitle = "الانتقال إلى قسم الأذكار والأدعية في المكتبة",
                                        icon = Icons.Rounded.AutoAwesome,
                                        onClick = { onOpenLibraryTab(LibrarySubTab.ADHKAR) }
                                    ),
                                    MoreMenuItem(
                                        title = "التسميع ومراجعة الحفظ",
                                        subtitle = "الانتقال إلى قسم التسميع الصوتي في المكتبة",
                                        icon = Icons.Rounded.Mic,
                                        onClick = { onOpenLibraryTab(LibrarySubTab.RECITATION) }
                                    ),
                                    MoreMenuItem(
                                        title = "إذاعة القرآن والتلاوات",
                                        subtitle = "الانتقال إلى البث المباشر والمحفوظات",
                                        icon = Icons.Rounded.Radio,
                                        onClick = { onOpenLibraryTab(LibrarySubTab.RADIO) }
                                    )
                                )
                            )
                        }

                        item {
                            MoreGroupCard(
                                groupTitle = "التخصيص والإعدادات",
                                borderColor = homePalette.goldBorder,
                                items = listOf(
                                    MoreMenuItem(
                                        title = "الإعدادات والمظهر والخطوط والتخزين",
                                        subtitle = "الألوان، الزخارف، إدارة التخزين والذاكرة المؤقتة، وعن التطبيق",
                                        icon = Icons.Rounded.Settings,
                                        onClick = { onSelectTab(MoreSubTab.SETTINGS) }
                                    )
                                )
                            )
                        }
                    }
                }
                MoreSubTab.PRAYER -> PrayerScreen()
                MoreSubTab.CALENDAR -> HijriCalendarScreen()
                MoreSubTab.MUTASHABIHAT -> MutashabihatExplorerScreen(onOpenMushafPage = onOpenMushafPage)
                MoreSubTab.STATS -> ReadingStatsScreen()
                MoreSubTab.WIRD_REMINDER -> WirdReminderSettingsScreen()
                MoreSubTab.SETTINGS -> SettingsScreen(
                    onOpenStorageManagement = { onSelectTab(MoreSubTab.STORAGE_MANAGEMENT) }
                )
                MoreSubTab.STORAGE_MANAGEMENT -> StorageManagementScreen()
            }
        }
    }
}

private data class WirdWeekDayOption(
    val isoDayOfWeek: Int,
    val labelAr: String
)

private val WIRD_WEEK_DAY_OPTIONS = listOf(
    WirdWeekDayOption(DayOfWeek.SATURDAY.value, "السبت"),
    WirdWeekDayOption(DayOfWeek.SUNDAY.value, "الأحد"),
    WirdWeekDayOption(DayOfWeek.MONDAY.value, "الإثنين"),
    WirdWeekDayOption(DayOfWeek.TUESDAY.value, "الثلاثاء"),
    WirdWeekDayOption(DayOfWeek.WEDNESDAY.value, "الأربعاء"),
    WirdWeekDayOption(DayOfWeek.THURSDAY.value, "الخميس"),
    WirdWeekDayOption(DayOfWeek.FRIDAY.value, "الجمعة")
)

private val WIRD_TIME_PRESETS_ANDROID = listOf(
    Triple(5, 30, "الفجر 5:30 ص"),
    Triple(9, 0, "الضحى 9:00 ص"),
    Triple(16, 0, "العصر 4:00 م"),
    Triple(20, 0, "المساء 8:00 م"),
    Triple(22, 0, "قبل النوم 10:00 م")
)

private val WIRD_MESSAGE_PRESETS_ANDROID = listOf(
    "الورد اليومي" to KhatmahPlan.DEFAULT_REMINDER_MESSAGE,
    "ربيع القلوب" to "اجعل القرآن ربيع قلبك اليوم؛ بضع صفحات تفتح لك أبواب السكينة والبركة.",
    "أدومها وإن قل" to "تذكير بوردك القرآني: قليلٌ دائم خيرٌ من كثير منقطع، لا تنسَ نصيبك اليوم.",
    "ورد السكينة" to "اقرأ ورتّل وردك اليومي الآن، فإن في كلام الله شفاءً للصدور ورفعة للدرجات."
)

@Composable
fun WirdReminderSettingsScreen(
    viewModel: MushafViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val plan = state.khatmahPlan
    val homePalette = LocalHomePalette.current

    var enabled by remember { mutableStateOf(plan.dailyReminderEnabled) }
    var hour by remember { mutableIntStateOf(plan.reminderHour) }
    var minute by remember { mutableIntStateOf(plan.reminderMinute) }
    var message by remember { mutableStateOf(plan.reminderMessage) }
    var selectedDays by remember { mutableStateOf(plan.reminderDays) }
    var savedBanner by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(
        plan.dailyReminderEnabled,
        plan.reminderHour,
        plan.reminderMinute,
        plan.reminderMessage,
        plan.reminderDays
    ) {
        enabled = plan.dailyReminderEnabled
        hour = plan.reminderHour
        minute = plan.reminderMinute
        message = plan.reminderMessage
        selectedDays = plan.reminderDays
    }

private val MORNING_ADHKAR_PRESETS = listOf(
    Triple(5, 0, "5:00 ص"),
    Triple(6, 0, "6:00 ص"),
    Triple(7, 30, "7:30 ص")
)

private val EVENING_ADHKAR_PRESETS = listOf(
    Triple(16, 0, "4:00 م"),
    Triple(17, 0, "5:00 م"),
    Triple(18, 30, "6:30 م")
)

private fun normalizeAsciiDigits(raw: String): String {
    val sb = StringBuilder(raw.length)
    for (ch in raw) {
        when (ch) {
            in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
            in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
            in '0'..'9' -> sb.append(ch)
        }
    }
    return sb.toString()
}

private fun formatArabicTime12(h: Int, m: Int): String {
    val suffix = if (h >= 12) "م" else "ص"
    val h12 = if (h % 12 == 0) 12 else h % 12
    return "%d:%02d %s".format(h12, m, suffix)
}

@Composable
private fun ManualHourMinuteEditor(
    hour24: Int,
    minute: Int,
    onTimeChange: (Int, Int) -> Unit
) {
    val isPm = hour24 >= 12
    val displayHour12 = if (hour24 % 12 == 0) 12 else hour24 % 12

    var hourText by remember(hour24) { mutableStateOf(displayHour12.toString()) }
    var minuteText by remember(minute) { mutableStateOf("%02d".format(minute)) }

    fun applyParsedHour(raw: String, currentIsPm: Boolean) {
        val clean = normalizeAsciiDigits(raw).take(2)
        hourText = clean
        val parsed = clean.toIntOrNull() ?: return
        val next24 = when {
            parsed in 13..23 -> parsed
            parsed == 0 -> 0
            parsed in 1..12 -> {
                val base = parsed % 12
                if (currentIsPm) base + 12 else base
            }
            else -> return
        }
        onTimeChange(next24, minute)
    }

    fun applyParsedMinute(raw: String) {
        val clean = normalizeAsciiDigits(raw).take(2)
        minuteText = clean
        val parsed = clean.toIntOrNull() ?: return
        if (parsed in 0..59) {
            onTimeChange(hour24, parsed)
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = hourText,
            onValueChange = { applyParsedHour(it, isPm) },
            label = { Text("الساعة") },
            placeholder = { Text("1-12") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f)
        )

        Text(
            text = ":",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        OutlinedTextField(
            value = minuteText,
            onValueChange = { applyParsedMinute(it) },
            label = { Text("الدقيقة") },
            placeholder = { Text("00-59") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f)
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            FilterChip(
                selected = !isPm,
                onClick = {
                    val h12 = displayHour12 % 12
                    onTimeChange(h12, minute)
                },
                label = { Text("ص") }
            )
            FilterChip(
                selected = isPm,
                onClick = {
                    val h12 = (displayHour12 % 12) + 12
                    onTimeChange(h12, minute)
                },
                label = { Text("م") }
            )
        }
    }
}

@Composable
fun WirdReminderSettingsScreen(
    viewModel: MushafViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val adhkarConfig by viewModel.adhkarReminderConfig.collectAsStateWithLifecycle()
    val plan = state.khatmahPlan
    val homePalette = LocalHomePalette.current

    var enabled by remember { mutableStateOf(plan.dailyReminderEnabled) }
    var hour by remember { mutableIntStateOf(plan.reminderHour) }
    var minute by remember { mutableIntStateOf(plan.reminderMinute) }
    var message by remember { mutableStateOf(plan.reminderMessage) }
    var selectedDays by remember { mutableStateOf(plan.reminderDays) }

    var morningAdhkarEnabled by remember { mutableStateOf(adhkarConfig.morningEnabled) }
    var morningAdhkarHour by remember { mutableIntStateOf(adhkarConfig.morningHour) }
    var morningAdhkarMinute by remember { mutableIntStateOf(adhkarConfig.morningMinute) }
    var eveningAdhkarEnabled by remember { mutableStateOf(adhkarConfig.eveningEnabled) }
    var eveningAdhkarHour by remember { mutableIntStateOf(adhkarConfig.eveningHour) }
    var eveningAdhkarMinute by remember { mutableIntStateOf(adhkarConfig.eveningMinute) }

    var savedBanner by remember { mutableStateOf<String?>(null) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            savedBanner = "يرجى السماح بصلاحية الإشعارات من إعدادات الجهاز لتصلك التنبيهات في موعدها"
        }
    }

    fun ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(
        plan.dailyReminderEnabled,
        plan.reminderHour,
        plan.reminderMinute,
        plan.reminderMessage,
        plan.reminderDays
    ) {
        enabled = plan.dailyReminderEnabled
        hour = plan.reminderHour
        minute = plan.reminderMinute
        message = plan.reminderMessage
        selectedDays = plan.reminderDays
    }

    LaunchedEffect(adhkarConfig) {
        morningAdhkarEnabled = adhkarConfig.morningEnabled
        morningAdhkarHour = adhkarConfig.morningHour
        morningAdhkarMinute = adhkarConfig.morningMinute
        eveningAdhkarEnabled = adhkarConfig.eveningEnabled
        eveningAdhkarHour = adhkarConfig.eveningHour
        eveningAdhkarMinute = adhkarConfig.eveningMinute
    }

    fun saveAllReminders() {
        ensureNotificationPermission()
        viewModel.updateKhatmahReminderConfig(
            enabled = enabled,
            hour = hour,
            minute = minute,
            message = message,
            days = selectedDays
        )
        viewModel.updateAdhkarReminderConfig(
            AdhkarReminderConfig(
                morningEnabled = morningAdhkarEnabled,
                morningHour = morningAdhkarHour,
                morningMinute = morningAdhkarMinute,
                eveningEnabled = eveningAdhkarEnabled,
                eveningHour = eveningAdhkarHour,
                eveningMinute = eveningAdhkarMinute
            )
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, homePalette.goldBorder, RoundedCornerShape(18.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = "تفعيل تذكير الورد اليومي",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (enabled) {
                                    "${formatArabicTime12(hour, minute)} · ${selectedDays.size} أيام بالأسبوع"
                                } else {
                                    "التنبيهات متوقفة حالياً"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = enabled,
                        onCheckedChange = {
                            enabled = it
                            savedBanner = null
                        }
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, homePalette.goldBorder, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "توقيت تذكير الورد (الساعة والدقيقة)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = formatArabicTime12(hour, minute),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    ManualHourMinuteEditor(
                        hour24 = hour,
                        minute = minute,
                        onTimeChange = { newH, newM ->
                            hour = newH
                            minute = newM
                            savedBanner = null
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val total = ((hour * 60 + minute - 15) + 1440) % 1440
                                hour = total / 60
                                minute = total % 60
                                savedBanner = null
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("-15 دقيقة")
                        }
                        OutlinedButton(
                            onClick = {
                                val total = (hour * 60 + minute + 15) % 1440
                                hour = total / 60
                                minute = total % 60
                                savedBanner = null
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("+15 دقيقة")
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WIRD_TIME_PRESETS_ANDROID.forEach { (h, m, label) ->
                            FilterChip(
                                selected = hour == h && minute == m,
                                onClick = {
                                    hour = h
                                    minute = m
                                    savedBanner = null
                                },
                                label = { Text(label, maxLines = 1) }
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, homePalette.goldBorder, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "أيام التنبيه المفضلة",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${selectedDays.size} / 7 أيام",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        WIRD_WEEK_DAY_OPTIONS.forEach { day ->
                            val isSelected = selectedDays.contains(day.isoDayOfWeek)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedDays = if (isSelected) {
                                        if (selectedDays.size > 1) selectedDays - day.isoDayOfWeek else selectedDays
                                    } else {
                                        selectedDays + day.isoDayOfWeek
                                    }
                                    savedBanner = null
                                },
                                label = { Text(day.labelAr, maxLines = 1) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedDays.size == 7,
                            onClick = {
                                selectedDays = KhatmahPlan.ALL_WEEK_DAYS
                                savedBanner = null
                            },
                            label = { Text("كل الأيام") }
                        )
                        val sunnahDays = setOf(
                            DayOfWeek.MONDAY.value,
                            DayOfWeek.THURSDAY.value,
                            DayOfWeek.FRIDAY.value
                        )
                        FilterChip(
                            selected = selectedDays == sunnahDays,
                            onClick = {
                                selectedDays = sunnahDays
                                savedBanner = null
                            },
                            label = { Text("الإثنين والخميس والجمعة") }
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, homePalette.goldBorder, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "تخصيص نص رسالة التذكير",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(
                            onClick = {
                                message = KhatmahPlan.DEFAULT_REMINDER_MESSAGE
                                savedBanner = null
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("النص الافتراضي")
                        }
                    }

                    OutlinedTextField(
                        value = message,
                        onValueChange = {
                            if (it.length <= 180) {
                                message = it
                                savedBanner = null
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4,
                        placeholder = { Text("اكتب نص الرسالة التي تود ظهورها في الإشعار...") },
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WIRD_MESSAGE_PRESETS_ANDROID.forEach { (label, text) ->
                            FilterChip(
                                selected = message.trim() == text,
                                onClick = {
                                    message = text
                                    savedBanner = null
                                },
                                label = { Text(label, maxLines = 1) }
                            )
                        }
                    }
                }
            }
        }

        // تنبيه أذكار الصباح
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, homePalette.goldBorder, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WbSunny,
                                contentDescription = null,
                                tint = Color(0xFFD97706)
                            )
                            Column {
                                Text(
                                    text = "تنبيه أذكار الصباح",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (morningAdhkarEnabled) {
                                        "موعد الإشعار يومياً: ${formatArabicTime12(morningAdhkarHour, morningAdhkarMinute)}"
                                    } else {
                                        "مطفأ — فعّله ليصلك إشعار يومي لأذكار الصباح"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = morningAdhkarEnabled,
                            onCheckedChange = {
                                morningAdhkarEnabled = it
                                savedBanner = null
                            }
                        )
                    }

                    ManualHourMinuteEditor(
                        hour24 = morningAdhkarHour,
                        minute = morningAdhkarMinute,
                        onTimeChange = { newH, newM ->
                            morningAdhkarHour = newH
                            morningAdhkarMinute = newM
                            savedBanner = null
                        }
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MORNING_ADHKAR_PRESETS.forEach { (h, m, label) ->
                            FilterChip(
                                selected = morningAdhkarHour == h && morningAdhkarMinute == m,
                                onClick = {
                                    morningAdhkarHour = h
                                    morningAdhkarMinute = m
                                    morningAdhkarEnabled = true
                                    savedBanner = null
                                },
                                label = { Text(label, maxLines = 1) }
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            ensureNotificationPermission()
                            viewModel.testMorningAdhkarNotification()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تجربة إشعار أذكار الصباح")
                    }
                }
            }
        }

        // تنبيه أذكار المساء
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, homePalette.goldBorder, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NightsStay,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = "تنبيه أذكار المساء",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (eveningAdhkarEnabled) {
                                        "موعد الإشعار يومياً: ${formatArabicTime12(eveningAdhkarHour, eveningAdhkarMinute)}"
                                    } else {
                                        "مطفأ — فعّله ليصلك إشعار يومي لأذكار المساء"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = eveningAdhkarEnabled,
                            onCheckedChange = {
                                eveningAdhkarEnabled = it
                                savedBanner = null
                            }
                        )
                    }

                    ManualHourMinuteEditor(
                        hour24 = eveningAdhkarHour,
                        minute = eveningAdhkarMinute,
                        onTimeChange = { newH, newM ->
                            eveningAdhkarHour = newH
                            eveningAdhkarMinute = newM
                            savedBanner = null
                        }
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EVENING_ADHKAR_PRESETS.forEach { (h, m, label) ->
                            FilterChip(
                                selected = eveningAdhkarHour == h && eveningAdhkarMinute == m,
                                onClick = {
                                    eveningAdhkarHour = h
                                    eveningAdhkarMinute = m
                                    eveningAdhkarEnabled = true
                                    savedBanner = null
                                },
                                label = { Text(label, maxLines = 1) }
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            ensureNotificationPermission()
                            viewModel.testEveningAdhkarNotification()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تجربة إشعار أذكار المساء")
                    }
                }
            }
        }

        savedBanner?.let { notice ->
            item {
                Text(
                    text = notice,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        saveAllReminders()
                        savedBanner = "تم حفظ مواعيد تذكير الورد اليومي وأذكار الصباح والمساء بنجاح"
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("حفظ الإعدادات")
                }

                OutlinedButton(
                    onClick = {
                        saveAllReminders()
                        viewModel.testKhatmahNotification()
                    }
                ) {
                    Text("تجربة الورد")
                }
            }
        }
    }
}

private data class MoreMenuItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
private fun MoreGroupCard(
    groupTitle: String,
    borderColor: Color,
    items: List<MoreMenuItem>
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = groupTitle,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(18.dp))
        ) {
            Column {
                items.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = item.onClick)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (index < items.lastIndex) {
                        HorizontalDivider(color = borderColor.copy(alpha = 0.35f))
                    }
                }
            }
        }
    }
}
