package com.rafiq.quran.ui.home

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafiq.quran.R
import com.rafiq.quran.calendar.IslamicCalendarCatalog
import com.rafiq.quran.data.model.AppThemeMode
import com.rafiq.quran.data.model.DailyAyahCatalog
import com.rafiq.quran.data.model.MutashabihatCatalog
import com.rafiq.quran.ui.adhkar.AdhkarAndMoreViewModel
import com.rafiq.quran.ui.mushaf.AyahShareCardDialog
import com.rafiq.quran.ui.mushaf.MushafViewModel
import com.rafiq.quran.widget.RafiqHomeWidgetProvider
import com.rafiq.quran.ui.prayer.PrayerViewModel
import com.rafiq.quran.ui.radio.RadioViewModel
import com.rafiq.quran.ui.theme.BrandCalligraphyFontFamily
import com.rafiq.quran.ui.theme.LocalHomePalette
import com.rafiq.quran.ui.theme.LocalMushafTypography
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
    onOpenBooks: () -> Unit = {},
    onOpenMutashabihat: () -> Unit = {},
    onOpenFavorites: () -> Unit = {},
    onOpenWirdReminder: () -> Unit = {},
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
    val context = LocalContext.current
    var showMenuSheet by remember { mutableStateOf(false) }
    var showDeveloperDialog by remember { mutableStateOf(false) }
    var showShareAyahCard by remember { mutableStateOf(false) }
    val defaultDailyAyahIndex = remember { runCatching { DailyAyahCatalog.dailyIndex() }.getOrDefault(0) }
    var ayahIndex by remember { mutableIntStateOf(defaultDailyAyahIndex) }
    val currentDailyAyah = DailyAyahCatalog.entries[ayahIndex]

    val hijriTodayText = remember {
        runCatching {
            IslamicCalendarCatalog.formatDualTodaySummary()
        }.getOrDefault("رفيقك اليومي للقرآن الكريم والذكر والصلاة")
    }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }
    val nextPrayerTitle = prayerState.nextPrayer?.type?.titleAr ?: "الظهر"
    val nextPrayerTimeText = remember(prayerState.nextPrayer) {
        prayerState.nextPrayer?.dateTime?.format(timeFormatter) ?: "--:--"
    }
    val todayAdhkarCount = remember(adhkarState.dhikrCounts, adhkarState.tasbih.currentCount) {
        adhkarState.dhikrCounts.values.sum() + adhkarState.tasbih.currentCount
    }

    LaunchedEffect(
        nextPrayerTitle,
        nextPrayerTimeText,
        prayerState.countdownText,
        mushafState.lastReadSurahNameAr,
        mushafState.preferences.lastReadPage
    ) {
        runCatching {
            RafiqHomeWidgetProvider.saveSnapshot(
                context = context,
                nextPrayerText = "$nextPrayerTitle $nextPrayerTimeText · ${prayerState.countdownText}",
                lastReadText = "آخر موضع: سورة ${mushafState.lastReadSurahNameAr} · ص ${mushafState.preferences.lastReadPage.coerceIn(1, 604)}"
            )
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ١. واجهة البداية بالمحراب الإسلامي المذهّب والخط العربي المميز
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp))
                        .background(if (homePalette.isDark) Color(0xFF0F1722) else Color(0xFFFAF8F4))
                        .statusBarsPadding()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(463f / 261f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.home_arch_hero),
                            contentDescription = "واجهة رفيق القرآن الكريم",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (homePalette.isDark) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.08f))
                            )
                        }

                        IconButton(
                            onClick = { showMenuSheet = true },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.88f))
                                .border(
                                    1.dp,
                                    Color(0xFFC9A243).copy(alpha = 0.65f),
                                    RoundedCornerShape(12.dp)
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "القائمة الرئيسية",
                                tint = Color(0xFF0B4F44)
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .fillMaxWidth(0.56f)
                                .padding(top = 18.dp, bottom = 8.dp)
                                .clickable { showDeveloperDialog = true }
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.app_logo),
                                contentDescription = "أيقونة تطبيق رفيق القرآن - اضغط لعرض معلومات المعد والدعاء",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(
                                        1.dp,
                                        Color(0xFFC9A243).copy(alpha = 0.7f),
                                        RoundedCornerShape(10.dp)
                                    )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "رفيق القرآن",
                                fontFamily = BrandCalligraphyFontFamily,
                                fontSize = 27.sp,
                                lineHeight = 32.sp,
                                color = Color(0xFF0A4B40),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "الكريم الشامل",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF8A6118),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = hijriTodayText,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF1E3B34),
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // شريط ميعاد أقرب صلاة قادمة أسفل البانر مباشرة
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(
                            1.dp,
                            homePalette.goldBorder,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable(onClick = onOpenPrayer)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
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
                                tint = homePalette.goldAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "الصلاة القادمة: $nextPrayerTitle · $nextPrayerTimeText",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "متبقي ${prayerState.countdownText}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // ٢. شبكة أيقونات أقسام التطبيق بأسمائها ومحتواها
        item {
            val lastReadPage = mushafState.preferences.lastReadPage.coerceIn(1, 604)
            val sectionTiles = remember(
                mushafState.lastReadSurahNameAr,
                lastReadPage,
                todayAdhkarCount,
                radioState.isPlaying
            ) {
                listOf(
                    HomeSectionTile(
                        title = "المصحف الشريف",
                        subtitle = "القراءة والتفسير",
                        drawableRes = R.drawable.ic_sec_mushaf,
                        onClick = onOpenMushaf
                    ),
                    HomeSectionTile(
                        title = "التسميع الصوتي",
                        subtitle = "اختبار الحفظ",
                        drawableRes = R.drawable.ic_sec_recitation,
                        onClick = onOpenRecitation
                    ),
                    HomeSectionTile(
                        title = "أوقات الصلاة",
                        subtitle = "الأذان والقبلة",
                        drawableRes = R.drawable.ic_sec_prayer,
                        onClick = onOpenPrayer
                    ),
                    HomeSectionTile(
                        title = "حصن المسلم",
                        subtitle = "الأذكار والمسبحة",
                        drawableRes = R.drawable.ic_sec_adhkar,
                        onClick = onOpenAdhkar
                    ),
                    HomeSectionTile(
                        title = "إذاعة القرآن",
                        subtitle = if (radioState.isPlaying) "يعمل الآن" else "البث والتلاوات",
                        drawableRes = R.drawable.ic_sec_radio,
                        onClick = onOpenRadio
                    ),
                    HomeSectionTile(
                        title = "الورد اليومي",
                        subtitle = "أكمل ص $lastReadPage · ${mushafState.lastReadSurahNameAr}",
                        drawableRes = R.drawable.ic_sec_reminder,
                        onClick = { onOpenMushafPage(lastReadPage) }
                    ),
                    HomeSectionTile(
                        title = "متشابهات القرآن",
                        subtitle = "${MutashabihatCatalog.groups.size} موضوعاً موثقاً",
                        drawableRes = R.drawable.ic_sec_mutashabihat,
                        onClick = onOpenMutashabihat
                    ),
                    HomeSectionTile(
                        title = "الآيات المفضلة",
                        subtitle = "والتفسير المسموع",
                        drawableRes = R.drawable.ic_sec_favorites,
                        onClick = onOpenFavorites
                    ),
                    HomeSectionTile(
                        title = "التقويم الهجري",
                        subtitle = "المناسبات الدينية",
                        drawableRes = R.drawable.ic_sec_calendar,
                        onClick = onOpenCalendar
                    ),
                    HomeSectionTile(
                        title = "إحصائيات الختمة",
                        subtitle = "الورد والمنجز",
                        drawableRes = R.drawable.ic_sec_stats,
                        onClick = onOpenStats
                    ),
                    HomeSectionTile(
                        title = "الكتب الإسلامية",
                        subtitle = "الحديث والفقه",
                        drawableRes = R.drawable.ic_sec_books,
                        onClick = onOpenBooks
                    ),
                    HomeSectionTile(
                        title = "الإعدادات",
                        subtitle = "المظهر والتنزيلات",
                        drawableRes = R.drawable.ic_sec_settings,
                        onClick = onOpenSettings
                    )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "أقسام التطبيق",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "اضغط لفتح القسم مباشرة",
                        style = MaterialTheme.typography.labelSmall,
                        color = homePalette.goldAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                sectionTiles.chunked(3).forEach { rowTiles ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowTiles.forEach { tile ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .border(1.dp, homePalette.goldBorder, RoundedCornerShape(18.dp))
                                    .clickable(onClick = tile.onClick)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp, vertical = 11.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = tile.drawableRes),
                                        contentDescription = tile.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .border(
                                                1.dp,
                                                homePalette.goldBorder.copy(alpha = 0.65f),
                                                CircleShape
                                            )
                                    )
                                    Text(
                                        text = tile.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = tile.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ٣. بطاقة آية وتدبر اليوم فقط أسفل الأيقونات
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
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(
                                    1.dp,
                                    homePalette.goldBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { showShareAyahCard = true }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "مشاركة الآية كصورة",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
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
                        AppThemeMode.ALAZHAR to "مصحف الأزهر",
                        AppThemeMode.SHAMARLY to "الشمرلي",
                        AppThemeMode.ANDALUS to "الأندلسي",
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

    if (showShareAyahCard) {
        AyahShareCardDialog(
            ayahText = currentDailyAyah.ayahText,
            surahLabel = currentDailyAyah.surahLabel,
            reflection = currentDailyAyah.reflection,
            onDismiss = { showShareAyahCard = false }
        )
    }
}

private data class HomeSectionTile(
    val title: String,
    val subtitle: String,
    @DrawableRes val drawableRes: Int,
    val onClick: () -> Unit
)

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
