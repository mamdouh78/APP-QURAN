package com.rafiq.quran.ui.home

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafiq.quran.R
import com.rafiq.quran.calendar.IslamicCalendarCatalog
import com.rafiq.quran.data.model.AdhkarCatalog
import com.rafiq.quran.data.model.AppThemeMode
import com.rafiq.quran.data.model.DailyAyahCatalog
import com.rafiq.quran.data.model.PrayerType
import com.rafiq.quran.ui.adhkar.AdhkarAndMoreViewModel
import com.rafiq.quran.ui.mushaf.MushafViewModel
import com.rafiq.quran.ui.prayer.PrayerViewModel
import com.rafiq.quran.ui.radio.RadioViewModel
import com.rafiq.quran.ui.theme.LocalHomePalette
import com.rafiq.quran.ui.theme.LocalMushafTypography
import kotlinx.coroutines.delay
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenMushaf: () -> Unit,
    onOpenMushafPage: (Int) -> Unit = { onOpenMushaf() },
    onOpenPrayer: () -> Unit,
    onOpenAdhkar: () -> Unit,
    onOpenRadio: () -> Unit,
    onOpenRecitation: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit,
    mushafViewModel: MushafViewModel = hiltViewModel(),
    prayerViewModel: PrayerViewModel = hiltViewModel(),
    adhkarViewModel: AdhkarAndMoreViewModel = hiltViewModel(),
    radioViewModel: RadioViewModel = hiltViewModel()
) {
    val mushafState by mushafViewModel.uiState.collectAsStateWithLifecycle()
    val prayerState by prayerViewModel.uiState.collectAsStateWithLifecycle()
    val adhkarState by adhkarViewModel.uiState.collectAsStateWithLifecycle()
    val radioState by radioViewModel.uiState.collectAsStateWithLifecycle()

    val homePalette = LocalHomePalette.current
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    var showMenuSheet by remember { mutableStateOf(false) }
    var showDeveloperDialog by remember { mutableStateOf(false) }
    val defaultDailyAyahIndex = remember { runCatching { DailyAyahCatalog.dailyIndex() }.getOrDefault(0) }
    var ayahIndex by remember { mutableIntStateOf(defaultDailyAyahIndex) }
    var copiedDailyAyah by remember { mutableStateOf(false) }
    val currentDailyAyah = DailyAyahCatalog.entries[ayahIndex]

    LaunchedEffect(copiedDailyAyah) {
        if (copiedDailyAyah) {
            delay(2000L)
            copiedDailyAyah = false
        }
    }

    val hijriTodayText = remember {
        runCatching {
            IslamicCalendarCatalog.formatDualTodaySummary()
        }.getOrDefault("رفيقك اليومي للقرآن الكريم والذكر والصلاة")
    }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }
    val fivePrayers = remember(prayerState.dailyTimes) {
        prayerState.dailyTimes.filter { it.type != PrayerType.SUNRISE }
    }
    val todayAdhkarCount = remember(adhkarState.dhikrCounts, adhkarState.tasbih.currentCount) {
        adhkarState.dhikrCounts.values.sum() + adhkarState.tasbih.currentCount
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ١. رأس علوي أخضر زمردي داكن مع زخارف إسلامية هادئة وزر قائمة
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp))
                    .background(homePalette.emeraldHeaderBg)
            ) {
                IslamicHeaderRosettePattern(
                    strokeColor = homePalette.emeraldHeaderBorder,
                    modifier = Modifier.matchParentSize()
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.app_logo),
                                contentDescription = "أيقونة تطبيق رفيق القرآن - اضغط لعرض معلومات المعد والدعاء",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        1.dp,
                                        homePalette.emeraldHeaderBorder.copy(alpha = 0.6f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { showDeveloperDialog = true }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "رفيق القرآن",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = homePalette.onEmeraldHeader,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = hijriTodayText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = homePalette.onEmeraldHeader.copy(alpha = 0.88f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        IconButton(
                            onClick = { showMenuSheet = true },
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(homePalette.onEmeraldHeader.copy(alpha = 0.12f))
                                .border(
                                    1.dp,
                                    homePalette.emeraldHeaderBorder.copy(alpha = 0.45f),
                                    RoundedCornerShape(14.dp)
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "القائمة الرئيسية",
                                tint = homePalette.onEmeraldHeader
                            )
                        }
                    }
                }
            }
        }

        // ٢. بطاقة «الورد اليومي»
        item {
            GoldOutlinedIslamicCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                onClick = onOpenMushaf
            ) {
                val summary = mushafState.khatmahSummary
                val prefs = mushafState.preferences
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "الورد اليومي",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "${summary.progressPercent}% · ورد اليوم ${summary.todayRemainingPages} ص",
                        style = MaterialTheme.typography.labelMedium,
                        color = homePalette.goldAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                LinearProgressIndicator(
                    progress = { (summary.progressPercent / 100f).coerceIn(0.02f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(99.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = homePalette.goldBorder.copy(alpha = 0.28f)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "آخر موضع: سورة ${mushafState.lastReadSurahNameAr} · آية ${prefs.lastReadAyah} · صفحة ${prefs.lastReadPage} من ٦٠٤",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                mushafState.latestBookmark?.let { bm ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = homePalette.goldBorder.copy(alpha = 0.14f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                1.dp,
                                homePalette.goldBorder.copy(alpha = 0.45f),
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onOpenMushafPage(bm.pageNumber) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bookmark,
                                    contentDescription = null,
                                    tint = homePalette.goldAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (bm.ayahNumber != null) {
                                        "آخر علامة: سورة ${bm.surahNameAr} ﴿${bm.ayahNumber}﴾ · ص ${bm.pageNumber}"
                                    } else {
                                        "آخر علامة: صفحة ${bm.pageNumber} · سورة ${bm.surahNameAr}"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "عودة",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = homePalette.goldAccent
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onOpenMushaf,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = homePalette.emeraldHeaderBg,
                        contentColor = homePalette.onEmeraldHeader
                    )
                ) {
                    Text(
                        text = "متابعة القراءة",
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.ChevronLeft,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // ٣. بطاقة «أوقات الصلاة»
        item {
            GoldOutlinedIslamicCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                onClick = onOpenPrayer
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "أوقات الصلاة",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (prayerState.settings.areaNameAr == prayerState.settings.governorateNameAr) {
                            "${prayerState.settings.areaNameAr}، ${prayerState.settings.countryNameAr}"
                        } else {
                            "${prayerState.settings.areaNameAr}، ${prayerState.settings.governorateNameAr}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    fivePrayers.forEach { item ->
                        val isNext = prayerState.nextPrayer?.type == item.type
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isNext) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                )
                                .then(
                                    if (isNext) {
                                        Modifier.border(
                                            1.dp,
                                            homePalette.goldBorder,
                                            RoundedCornerShape(12.dp)
                                        )
                                    } else Modifier
                                )
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = item.type.titleAr,
                                style = MaterialTheme.typography.labelMedium,
                                fontSize = 11.sp,
                                color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = item.dateTime.format(timeFormatter),
                                style = MaterialTheme.typography.labelMedium,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = homePalette.goldBorder.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "الصلاة القادمة: ${prayerState.nextPrayer?.type?.titleAr ?: "الظهر"}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "متبقي ${prayerState.countdownText}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = homePalette.goldAccent
                    )
                }
            }
        }

        // ٤. بطاقة «حصن المسلم»
        item {
            GoldOutlinedIslamicCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                onClick = onOpenAdhkar
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "حصن المسلم",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "قراءة اليوم: $todayAdhkarCount ذكراً",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = homePalette.goldAccent
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "أذكار الصباح والمساء والأدعية الجامعة · ${AdhkarCatalog.categories.size} أقسام متكاملة مع المسبحة الإلكترونية",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ٥. بطاقة «إذاعة القرآن»
        item {
            GoldOutlinedIslamicCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                onClick = onOpenRadio
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Radio,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "إذاعة القرآن",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        val currentBroadcast = radioState.currentOfflineTrackTitle
                            ?: radioState.selectedLiveStation.nameAr
                        Text(
                            text = currentBroadcast,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (radioState.isPlaying) "يعمل الآن · اضغط للإيقاف أو التبديل" else "متوقف حالياً · بث قرآني متواصل",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    FilledIconButton(
                        onClick = radioViewModel::togglePlayPause,
                        modifier = Modifier.size(48.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = homePalette.emeraldHeaderBg,
                            contentColor = homePalette.onEmeraldHeader
                        )
                    ) {
                        Icon(
                            imageVector = if (radioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (radioState.isPlaying) "إيقاف" else "تشغيل"
                        )
                    }
                }
            }
        }

        // ٦. صف الوصول السريع
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple("التسميع", Icons.Rounded.Mic, onOpenRecitation),
                    Triple("التقويم", Icons.Rounded.CalendarMonth, onOpenCalendar),
                    Triple("الإحصائيات", Icons.Rounded.TrendingUp, onOpenStats),
                    Triple("الإعدادات", Icons.Rounded.Settings, onOpenSettings)
                ).forEach { (label, icon, action) ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, homePalette.goldBorder, RoundedCornerShape(14.dp))
                            .clickable(onClick = action)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // ٧. بطاقة آية وتدبر اليوم
        item {
            GoldOutlinedIslamicCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                onClick = { onOpenMushafPage(currentDailyAyah.mushafPage) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "آية وتدبر اليوم",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = currentDailyAyah.surahLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = homePalette.goldAccent
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "﴿${currentDailyAyah.ayahText}﴾",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = LocalMushafTypography.current.fontFamily,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = currentDailyAyah.reflection,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenMushafPage(currentDailyAyah.mushafPage) }
                            .padding(vertical = 4.dp, horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "اقرأها في المصحف",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            modifier = Modifier
                                .height(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(
                                    1.dp,
                                    homePalette.goldBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    clipboardManager.setText(
                                        AnnotatedString("﴿${currentDailyAyah.ayahText}﴾ — ${currentDailyAyah.surahLabel}")
                                    )
                                    copiedDailyAyah = true
                                    Toast.makeText(context, "تم نسخ الآية الكريمة", Toast.LENGTH_SHORT).show()
                                }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 10.dp)
                            ) {
                                Icon(
                                    imageVector = if (copiedDailyAyah) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                    contentDescription = "نسخ الآية",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (copiedDailyAyah) "تم النسخ" else "نسخ",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(
                                    1.dp,
                                    homePalette.goldBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    copiedDailyAyah = false
                                    ayahIndex = DailyAyahCatalog.randomIndex(ayahIndex)
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Shuffle,
                                    contentDescription = "آية أخرى",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showMenuSheet) {
        ModalBottomSheet(onDismissRequest = { showMenuSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.app_logo),
                        contentDescription = "أيقونة رفيق القرآن",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                showMenuSheet = false
                                showDeveloperDialog = true
                            }
                    )
                    Text(
                        text = "قائمة «رفيق القرآن» السريعة",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "مظهر التطبيق",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        AppThemeMode.EYE_COMFORT to "ورق المصحف",
                        AppThemeMode.PARCHMENT to "رق عتيق",
                        AppThemeMode.MINT to "زمردي هادئ",
                        AppThemeMode.LIGHT to "نهاري",
                        AppThemeMode.DARK to "ليلي",
                        AppThemeMode.AMOLED to "داكن جداً"
                    ).forEach { (mode, label) ->
                        FilterChip(
                            selected = mushafState.preferences.themeMode == mode,
                            onClick = { mushafViewModel.setThemeMode(mode) },
                            label = { Text(label) }
                        )
                    }
                }

                HorizontalDivider()

                QuickMenuRow("المصحف الشريف والختمة اليومية", Icons.Rounded.MenuBook) {
                    showMenuSheet = false
                    onOpenMushaf()
                }
                QuickMenuRow("التسميع ومراجعة الحفظ", Icons.Rounded.Mic) {
                    showMenuSheet = false
                    onOpenRecitation()
                }
                QuickMenuRow("أوقات الصلاة والقبلة", Icons.Rounded.Explore) {
                    showMenuSheet = false
                    onOpenPrayer()
                }
                QuickMenuRow("حصن المسلم والمسبحة", Icons.Rounded.AutoAwesome) {
                    showMenuSheet = false
                    onOpenAdhkar()
                }
                QuickMenuRow("إذاعة القرآن الكريم", Icons.Rounded.Radio) {
                    showMenuSheet = false
                    onOpenRadio()
                }
                QuickMenuRow("التقويم الهجري والمناسبات", Icons.Rounded.CalendarMonth) {
                    showMenuSheet = false
                    onOpenCalendar()
                }
                QuickMenuRow("إحصائيات القراءة والختمة", Icons.Rounded.TrendingUp) {
                    showMenuSheet = false
                    onOpenStats()
                }
                QuickMenuRow("الإعدادات والخطوط وعن التطبيق", Icons.Rounded.Settings) {
                    showMenuSheet = false
                    onOpenSettings()
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showDeveloperDialog) {
        DeveloperDuaaDialog(onDismiss = { showDeveloperDialog = false })
    }
}

@Composable
private fun QuickMenuRow(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Icon(
            Icons.Rounded.ChevronLeft,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun GoldOutlinedIslamicCard(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val homePalette = LocalHomePalette.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, homePalette.goldBorder, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(52.dp)
            ) {
                val c = homePalette.goldBorder.copy(alpha = 0.35f)
                drawCircle(color = c, radius = size.minDimension * 0.42f, style = Stroke(width = 1.2f))
                rotate(45f, pivot = Offset(size.width / 2f, size.height / 2f)) {
                    drawRect(
                        color = c,
                        topLeft = Offset(size.width * 0.25f, size.height * 0.25f),
                        size = Size(size.width * 0.5f, size.height * 0.5f),
                        style = Stroke(width = 1.1f)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun IslamicHeaderRosettePattern(
    strokeColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val color = strokeColor.copy(alpha = 0.16f)
        val step = 64.dp.toPx()
        var x = step / 2f
        while (x < size.width + step) {
            var y = step / 2f
            while (y < size.height + step) {
                drawCircle(
                    color = color,
                    radius = step * 0.28f,
                    center = Offset(x, y),
                    style = Stroke(width = 1.1f)
                )
                rotate(45f, pivot = Offset(x, y)) {
                    drawRect(
                        color = color,
                        topLeft = Offset(x - step * 0.18f, y - step * 0.18f),
                        size = Size(step * 0.36f, step * 0.36f),
                        style = Stroke(width = 1.1f)
                    )
                }
                y += step
            }
            x += step
        }
    }
}
