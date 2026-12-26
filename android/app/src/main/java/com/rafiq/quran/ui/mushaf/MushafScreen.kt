package com.rafiq.quran.ui.mushaf

import android.app.Activity
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FolderDelete
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafiq.quran.data.db.MushafBookmarkEntity
import com.rafiq.quran.data.model.IslamicPatternStyle
import com.rafiq.quran.data.model.MadinahLineKind
import com.rafiq.quran.data.model.MadinahPageLine
import com.rafiq.quran.data.model.MushafEdition
import com.rafiq.quran.data.model.MushafPageAyah
import com.rafiq.quran.data.model.MushafPageData
import com.rafiq.quran.data.model.MutashabihatCatalog
import com.rafiq.quran.data.model.QuranFontChoice
import com.rafiq.quran.data.model.Riwayah
import com.rafiq.quran.ui.theme.LocalHomePalette
import com.rafiq.quran.ui.theme.LocalMushafTypography
import com.rafiq.quran.ui.theme.fontFamilyForChoice
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MushafScreen(
    targetPageToOpen: Int? = null,
    openIndexTrigger: Int = 0,
    onTargetPageConsumed: () -> Unit = {},
    onFullScreenChanged: (Boolean) -> Unit = {},
    onOpenAllMutashabihat: () -> Unit = {},
    overlayBottomNavPadding: Dp = 0.dp,
    viewModel: MushafViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current

    var showQariSheet by remember { mutableStateOf(false) }
    var showIndexSheet by remember { mutableStateOf(targetPageToOpen == null) }
    var indexSheetTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        viewModel.hideControls()
    }

    LaunchedEffect(targetPageToOpen) {
        if (targetPageToOpen != null) {
            showIndexSheet = false
            viewModel.jumpToPage(targetPageToOpen)
            onTargetPageConsumed()
        }
    }

    LaunchedEffect(openIndexTrigger) {
        if (openIndexTrigger > 0 && targetPageToOpen == null) {
            showIndexSheet = true
        }
    }

    LaunchedEffect(state.isFullScreen) {
        onFullScreenChanged(state.isFullScreen)
    }

    DisposableEffect(Unit) {
        onDispose {
            onFullScreenChanged(false)
        }
    }

    var editingBookmarkTarget by remember { mutableStateOf<MushafBookmarkEntity?>(null) }
    var showOfflineSheet by remember { mutableStateOf(false) }
    var showRepeatSheet by remember { mutableStateOf(false) }
    var showKhatmahSheet by remember { mutableStateOf(false) }
    var pageActionTarget by remember { mutableStateOf<MushafPageData?>(null) }
    var quickActionAyah by remember { mutableStateOf<MushafPageAyah?>(null) }
    var mutashabihatTargetAyah by remember { mutableStateOf<MushafPageAyah?>(null) }
    var shareCardTargetAyah by remember { mutableStateOf<MushafPageAyah?>(null) }
    var controlsInteractionTick by remember { mutableIntStateOf(0) }
    var scrubberDragPage by remember { mutableStateOf<Float?>(null) }
    val activeEdition = state.preferences.mushafEdition
    val controlsVisible = !state.isFullScreen

    LaunchedEffect(state.currentPage) {
        quickActionAyah = null
    }

    fun bumpControlsTimer() {
        controlsInteractionTick++
    }

    fun revealControls() {
        viewModel.showControls()
        controlsInteractionTick++
    }

    val anyModalOpen = showQariSheet ||
        showIndexSheet ||
        editingBookmarkTarget != null ||
        showOfflineSheet ||
        showRepeatSheet ||
        showKhatmahSheet ||
        pageActionTarget != null ||
        quickActionAyah != null ||
        mutashabihatTargetAyah != null ||
        state.selectedAyahForSheet != null ||
        state.multiSurahPlayOptions.isNotEmpty() ||
        scrubberDragPage != null

    LaunchedEffect(controlsVisible, controlsInteractionTick, anyModalOpen) {
        if (controlsVisible && !anyModalOpen) {
            delay(4000L)
            viewModel.hideControls()
        }
    }

    val currentZoomScale by rememberUpdatedState(state.zoomScale)
    val animatedZoomScale by animateFloatAsState(
        targetValue = state.zoomScale,
        animationSpec = spring(stiffness = 700f, dampingRatio = 0.9f),
        label = "mushaf_zoom"
    )

    val pagerState = rememberPagerState(
        initialPage = (state.currentPage - 1).coerceIn(0, 603),
        pageCount = { state.totalPages }
    )

    // إبقاء الشاشة مضاءة أثناء قراءة المصحف حسب الإعدادات
    DisposableEffect(state.preferences.keepScreenOn) {
        val window = (view.context as? Activity)?.window
        if (window != null && state.preferences.keepScreenOn) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // التحكم في إخفاء أشرطة النظام عند تفعيل وضع ملء الشاشة
    DisposableEffect(state.isFullScreen) {
        val window = (view.context as? Activity)?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (state.isFullScreen) {
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
        onDispose {
            val windowRestore = (view.context as? Activity)?.window
            if (windowRestore != null) {
                WindowCompat.getInsetsController(windowRestore, view)
                    .show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    // الانتقال إلى الصفحة المستعادة من DataStore أو عند اختيار سورة أو شريط التمرير أو أثناء التلاوة
    val latestScrollRequest by rememberUpdatedState(state.scrollToPageRequest)
    LaunchedEffect(state.scrollToPageRequest) {
        val req = state.scrollToPageRequest ?: return@LaunchedEffect
        val targetIndex = (req.pageNumber - 1).coerceIn(0, 603)
        try {
            val distance = (pagerState.currentPage - targetIndex).absoluteValue
            if (distance > 3) {
                pagerState.scrollToPage(targetIndex)
            } else if (distance > 0) {
                pagerState.animateScrollToPage(targetIndex, animationSpec = tween(durationMillis = 220))
            }
        } finally {
            viewModel.consumeScrollRequest(req.requestId)
        }
    }

    // حفظ رقم الصفحة الحالية تلقائياً في DataStore عند التقليب بالإصبع
    LaunchedEffect(pagerState) {
        var settledOnce = false
        snapshotFlow { pagerState.isScrollInProgress to pagerState.currentPage }
            .distinctUntilChanged()
            .collect { (scrolling, pageIdx) ->
                if (!scrolling) {
                    val pageNum = pageIdx + 1
                    val pendingReq = latestScrollRequest
                    if (pendingReq != null && pendingReq.pageNumber != pageNum) {
                        return@collect
                    }
                    if (settledOnce && state.preferences.hapticPageTurn) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    viewModel.onPageSettled(pageNum, saveToDataStore = settledOnce)
                    settledOnce = true
                }
            }
    }

    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val mushafTypography = LocalMushafTypography.current
    val currentPageData = remember(state.currentPage, state.mushafDownloadState.isFullMushafDownloaded) {
        viewModel.getPageData(state.currentPage)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // عرض صفحة المصحف بملء الشاشة مع تقليب سريع وسلس عبر الصفحات المجلوبة مسبقاً
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            flingBehavior = PagerDefaults.flingBehavior(
                state = pagerState,
                pagerSnapDistance = PagerSnapDistance.atMost(1),
                snapAnimationSpec = tween(durationMillis = 180)
            ),
            userScrollEnabled = true,
            modifier = Modifier
                .fillMaxSize()
                .displayCutoutPadding()
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        var localScale = currentZoomScale
                        do {
                            val event = awaitPointerEvent()
                            val pressedCount = event.changes.count { it.pressed }
                            if (pressedCount >= 2) {
                                val zoomChange = event.calculateZoom()
                                val nextScale = (localScale * zoomChange).coerceIn(0.85f, 2.4f)
                                if (zoomChange != 1f || nextScale != localScale) {
                                    localScale = nextScale
                                    viewModel.setZoomScale(nextScale)
                                }
                                event.changes.forEach { change ->
                                    if (change.positionChanged()) change.consume()
                                }
                            }
                        } while (event.changes.any { it.pressed })

                        if (localScale in 0.96f..1.04f) {
                            viewModel.resetZoom()
                        }
                    }
                }
        ) { pageIndex ->
            val pageNumber = pageIndex + 1
            var pageData by remember(pageNumber, activeEdition, state.mushafDownloadState.isFullMushafDownloaded) {
                mutableStateOf(
                    viewModel.getCachedPageForEditionSync(pageNumber, activeEdition)
                        ?: viewModel.getPageData(pageNumber)
                )
            }
            var madinahLines by remember(pageNumber, activeEdition) {
                mutableStateOf(
                    if (activeEdition == MushafEdition.MADINAH_SCANNED) {
                        viewModel.getCachedMadinahLinesSync(pageNumber)
                    } else {
                        null
                    }
                )
            }
            var isEditionLoading by remember(pageNumber, activeEdition) {
                val hasCachedPage = viewModel.getCachedPageForEditionSync(pageNumber, activeEdition) != null
                val hasCachedLines = activeEdition != MushafEdition.MADINAH_SCANNED ||
                    viewModel.getCachedMadinahLinesSync(pageNumber) != null
                mutableStateOf(!(hasCachedPage && hasCachedLines))
            }

            LaunchedEffect(pageNumber, activeEdition, state.mushafDownloadState.isFullMushafDownloaded) {
                val cachedPage = viewModel.getCachedPageForEditionSync(pageNumber, activeEdition)
                val cachedLines = if (activeEdition == MushafEdition.MADINAH_SCANNED) {
                    viewModel.getCachedMadinahLinesSync(pageNumber)
                } else {
                    null
                }
                if (cachedPage != null && (activeEdition != MushafEdition.MADINAH_SCANNED || cachedLines != null)) {
                    pageData = cachedPage
                    madinahLines = cachedLines
                    isEditionLoading = false
                } else {
                    isEditionLoading = true
                    pageData = viewModel.loadPageDataForEdition(pageNumber, activeEdition)
                    madinahLines = if (activeEdition == MushafEdition.MADINAH_SCANNED) {
                        viewModel.loadMadinah15Lines(pageNumber)
                    } else {
                        null
                    }
                    isEditionLoading = false
                }
            }

            val pageOffset = ((pagerState.currentPage - pageIndex) +
                pagerState.currentPageOffsetFraction).coerceIn(-1f, 1f)
            val absOffset = pageOffset.absoluteValue

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (absOffset > 0.002f) {
                            val subtleScale = lerp(0.975f, 1f, 1f - absOffset)
                            scaleX = subtleScale
                            scaleY = subtleScale
                            alpha = lerp(0.88f, 1f, 1f - absOffset)
                        }
                    }
                    .padding(horizontal = 2.dp, vertical = 2.dp)
            ) {
                MushafPrintedPageView(
                    pageData = pageData,
                    edition = activeEdition,
                    madinahLines = madinahLines,
                    isEditionLoading = isEditionLoading,
                    fontScale = mushafTypography.fontScale,
                    zoomScale = animatedZoomScale,
                    fontFamily = mushafTypography.fontFamily,
                    savedSurah = state.preferences.lastReadSurah,
                    savedAyah = state.preferences.lastReadAyah,
                    isPageBookmarked = state.bookmarks.any { it.pageNumber == pageData.pageNumber },
                    bookmarkedAyahKeys = state.bookmarkedAyahKeys,
                    playingSurah = state.playingSurahNumber,
                    playingAyah = state.playingAyahNumber,
                    playingSurahName = state.playingSurahNameAr,
                    isPlaying = state.isPlaying,
                    bringPlayingAyahIntoViewTick = state.bringPlayingAyahIntoViewTick,
                    selectedAyahKey = quickActionAyah?.let { it.surahNumber to it.numberInSurah },
                    controlsVisible = controlsVisible,
                    islamicPatternEnabled = state.preferences.islamicPatternEnabled,
                    islamicPatternStyle = state.preferences.islamicPatternStyle,
                    onRevealControls = { revealControls() },
                    onHideControls = { viewModel.hideControls() },
                    onUserInteracted = { bumpControlsTimer() },
                    onDownloadFullMushaf = viewModel::downloadFullMushaf,
                    onTogglePageBookmark = {
                        bumpControlsTimer()
                        viewModel.toggleBookmarkCurrentPage()
                    },
                    onOpenSurahIndex = {
                        bumpControlsTimer()
                        indexSheetTab = 0
                        showIndexSheet = true
                    },
                    onAyahOptionsRequested = {
                        bumpControlsTimer()
                        pageActionTarget = pageData
                    },
                    onSelectAyahForQuickActions = { ayah ->
                        bumpControlsTimer()
                        quickActionAyah = ayah
                    },
                    onJumpToPlayingAyah = {
                        bumpControlsTimer()
                        viewModel.jumpToPlayingAyah()
                    }
                )

                if (controlsVisible && (state.zoomScale - 1f).absoluteValue > 0.04f) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        tonalElevation = 2.dp,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 10.dp, top = 74.dp)
                            .clickable {
                                bumpControlsTimer()
                                viewModel.resetZoom()
                            }
                    ) {
                        Text(
                            text = "${(state.zoomScale * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        
        // أزرار التنقل الجانبية السريعة بلمسة واحدة
        if (state.currentPage > 1) {
            Surface(
                shape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                tonalElevation = 3.dp,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .clip(RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp))
                    .clickable {
                        bumpControlsTimer()
                        viewModel.jumpToPage(state.currentPage - 1)
                    }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "الصفحة السابقة",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        if (state.currentPage < 604) {
            Surface(
                shape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                tonalElevation = 3.dp,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .clip(RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp))
                    .clickable {
                        bumpControlsTimer()
                        viewModel.jumpToPage(state.currentPage + 1)
                    }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronLeft,
                        contentDescription = "الصفحة التالية",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // الشريط العلوي العائم — يظهر عند الضغط على الصفحة ويختفي تلقائياً بعد ٤ ثوانٍ
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(10f)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
                shadowElevation = 8.dp,
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        bumpControlsTimer()
                                        indexSheetTab = 0
                                        showIndexSheet = true
                                    }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(
                                     text = "سورة ${currentPageData.primarySurahNameAr} · ص ${state.currentPage} ▾",
                                     style = MaterialTheme.typography.titleSmall,
                                     fontWeight = FontWeight.Bold,
                                     color = MaterialTheme.colorScheme.onSurface
                                 )
                                if (state.isAutoNightActive) {
                                    Icon(
                                        imageVector = Icons.Rounded.Brightness4,
                                        contentDescription = "الوضع الليلي التلقائي نشط",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .size(14.dp)
                                            .graphicsLayer { scaleX = -1f }
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable {
                                        bumpControlsTimer()
                                        showKhatmahSheet = true
                                    }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val khatmahPercent = ((state.currentPage * 100f) / 604f).coerceIn(0f, 100f)
                                LinearProgressIndicator(
                                    progress = { khatmahPercent / 100f },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                                Text(
                                    text = "الختمة ${khatmahPercent.toInt()}% · ورد ${state.khatmahSummary.todayRemainingPages} ص",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                val latestBm = state.latestBookmark
                                if (latestBm != null && state.currentPage != latestBm.pageNumber) {
                                    Text(
                                        text = "آخر علامة (ص ${latestBm.pageNumber})",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFD97706),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable {
                                                bumpControlsTimer()
                                                viewModel.jumpToBookmark(latestBm)
                                            }
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                } else if (state.currentPage != state.preferences.lastReadPage) {
                                    Text(
                                        text = "مكاني",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable {
                                                bumpControlsTimer()
                                                viewModel.jumpToLastReadPosition()
                                            }
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // زر حفظ / إزالة علامة الصفحة المرجعية
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (state.isCurrentPageBookmarked) {
                                    Color(0xFFD97706).copy(alpha = 0.22f)
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        bumpControlsTimer()
                                        viewModel.toggleBookmarkCurrentPage()
                                    }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                ) {
                                    Icon(
                                        imageVector = if (state.isCurrentPageBookmarked) {
                                            Icons.Rounded.Bookmark
                                        } else {
                                            Icons.Rounded.BookmarkAdd
                                        },
                                        contentDescription = if (state.isCurrentPageBookmarked) "إزالة علامة الصفحة" else "حفظ علامة الصفحة",
                                        tint = if (state.isCurrentPageBookmarked) Color(0xFFD97706) else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (state.isCurrentPageBookmarked) "مُعلّمة" else "حفظ علامة",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (state.isCurrentPageBookmarked) Color(0xFFB45309) else MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            // زر فتح فهرس السور والأجزاء والعلامات
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        bumpControlsTimer()
                                        indexSheetTab = 0
                                        showIndexSheet = true
                                    }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.List,
                                        contentDescription = "فهرس السور",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "الفهرس",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    // شريط تنزيل المصحف الكامل ٦٠٤ صفحة إن لم يُنزّل بعد
                    if (!state.mushafDownloadState.isFullMushafDownloaded) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (state.mushafDownloadState.isDownloading) {
                                            "جاري تنزيل المصحف (${state.mushafDownloadState.progressPercent}%)..."
                                        } else {
                                            "نزّل المصحف كاملاً (٦٠٤ صفحة) بالرسم العثماني"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (!state.mushafDownloadState.isDownloading) {
                                        TextButton(
                                            onClick = {
                                                bumpControlsTimer()
                                                viewModel.downloadFullMushaf()
                                            },
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                        ) {
                                            Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text("تنزيل الكل", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                                if (state.mushafDownloadState.isDownloading) {
                                    LinearProgressIndicator(
                                        progress = { state.mushafDownloadState.progressPercent / 100f },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                }
            }
        }

        // شريط مشغل التلاوة العائم فوق شريط التنقل — يظهر عند الضغط ويختفي تلقائياً بعد ٤ ثوانٍ
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = overlayBottomNavPadding)
                .zIndex(10f)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
                shadowElevation = 8.dp,
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    state.batchDownloadProgress?.let { progress ->
                        LinearProgressIndicator(
                            progress = { progress.completedSurahs / progress.totalSurahs.toFloat() },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "جاري تنزيل ${progress.qariNameAr}: ${progress.completedSurahs}/${progress.totalSurahs} سورة",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    // شريط التنقل السريع بين صفحات المصحف (السابقة / شريط ١–٦٠٤ / التالية)
                    val previewPageNum = (scrubberDragPage ?: state.currentPage.toFloat()).roundToInt().coerceIn(1, 604)
                    val previewPageMeta = remember(previewPageNum) { viewModel.getPageData(previewPageNum) }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "سورة ${previewPageMeta.primarySurahNameAr}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable {
                                        bumpControlsTimer()
                                        indexSheetTab = 0
                                        showIndexSheet = true
                                    }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        bumpControlsTimer()
                                        indexSheetTab = 0
                                        showIndexSheet = true
                                    }
                            ) {
                                Text(
                                    text = "صفحة $previewPageNum / ٦٠٤",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                enabled = state.currentPage > 1,
                                onClick = {
                                    bumpControlsTimer()
                                    viewModel.jumpToPage((state.currentPage - 1).coerceAtLeast(1))
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = "الصفحة السابقة",
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Slider(
                                value = scrubberDragPage ?: state.currentPage.toFloat(),
                                onValueChange = { raw ->
                                    bumpControlsTimer()
                                    scrubberDragPage = raw
                                },
                                onValueChangeFinished = {
                                    val target = (scrubberDragPage ?: state.currentPage.toFloat())
                                        .roundToInt()
                                        .coerceIn(1, 604)
                                    scrubberDragPage = null
                                    viewModel.jumpToPage(target)
                                },
                                valueRange = 1f..604f,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(28.dp)
                            )

                            IconButton(
                                enabled = state.currentPage < 604,
                                onClick = {
                                    bumpControlsTimer()
                                    viewModel.jumpToPage((state.currentPage + 1).coerceAtMost(604))
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ChevronLeft,
                                    contentDescription = "الصفحة التالية",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    // شريط التشغيل والتحكم الصوتي المتناسق مع ألوان التطبيق
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        bumpControlsTimer()
                                        showQariSheet = true
                                    }
                                    .padding(horizontal = 14.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${state.selectedQari?.nameAr ?: "اختر الشيخ"} · ${state.selectedQari?.riwayah?.titleAr ?: ""}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (state.playbackSpeed != 1.0f) {
                                    Text(
                                        text = "${state.playbackSpeed}x",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                // 1. Stop [■]
                                IconButton(
                                    onClick = {
                                        bumpControlsTimer()
                                        viewModel.stopPlayback()
                                    },
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Stop,
                                        contentDescription = "إيقاف",
                                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                // 2. Skip Previous [⏮]
                                IconButton(
                                    onClick = {
                                        bumpControlsTimer()
                                        viewModel.skipToPreviousAyah()
                                    },
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SkipPrevious,
                                        contentDescription = "الآية السابقة",
                                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                        modifier = Modifier.size(26.dp)
                                    )
                                }

                                // 3. Play / Pause [▶ / ⏸]
                                IconButton(
                                    onClick = {
                                        bumpControlsTimer()
                                        viewModel.togglePlayPause()
                                    },
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                ) {
                                    Icon(
                                        imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "تشغيل أو إيقاف",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }

                                // 4. Skip Next [⏭]
                                IconButton(
                                    onClick = {
                                        bumpControlsTimer()
                                        viewModel.skipToNextAyah()
                                    },
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SkipNext,
                                        contentDescription = "الآية التالية",
                                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                        modifier = Modifier.size(26.dp)
                                    )
                                }

                                // 5. Repeat [🔁]
                                IconButton(
                                    onClick = {
                                        bumpControlsTimer()
                                        showRepeatSheet = true
                                    },
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Repeat,
                                        contentDescription = "التشغيل والتكرار",
                                        tint = if (state.repeatMode != RepeatMode.OFF || state.repeatEachAyahCount > 1) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                                        },
                                        modifier = Modifier.size(23.dp)
                                    )
                                }

                                // 6. Playback Speed [🧭]
                                IconButton(
                                    onClick = {
                                        bumpControlsTimer()
                                        viewModel.cyclePlaybackSpeed()
                                    },
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Explore,
                                        contentDescription = "سرعة التشغيل",
                                        tint = if (state.playbackSpeed != 1.0f) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                                        },
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                // 7. Settings / Reciter [⚙]
                                IconButton(
                                    onClick = {
                                        bumpControlsTimer()
                                        showQariSheet = true
                                    },
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = "إعدادات الصوت والقارئ",
                                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (controlsVisible) overlayBottomNavPadding + 132.dp else 16.dp)
                .zIndex(12f)
        )

        // بطاقة خيارات الآية السريعة عند الضغط على أي آية (تشغيل | تكرار | تفسير)
        AnimatedVisibility(
            visible = quickActionAyah != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .fillMaxSize()
                .zIndex(20f)
        ) {
            quickActionAyah?.let { tappedAyah ->
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.36f))
                        .clickable { quickActionAyah = null }
                        .padding(horizontal = 24.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 12.dp,
                        tonalElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                Color(0xFF9E7B3A).copy(alpha = 0.45f),
                                RoundedCornerShape(22.dp)
                            )
                            .clickable(enabled = false) {}
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "سورة ${tappedAyah.surahNameAr} · الآية ${tappedAyah.numberInSurah}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                IconButton(
                                    onClick = { quickActionAyah = null },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "إغلاق",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = tappedAyah.textUthmani,
                                    fontFamily = mushafTypography.fontFamily,
                                    fontSize = 15.sp,
                                    lineHeight = 26.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        quickActionAyah = null
                                        viewModel.playFromAyah(tappedAyah.surahNumber, tappedAyah.numberInSurah)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = "تشغيل",
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "تشغيل",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        quickActionAyah = null
                                        viewModel.prepareRepeatForAyah(tappedAyah)
                                        showRepeatSheet = true
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Repeat,
                                            contentDescription = "تكرار",
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "تكرار",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        quickActionAyah = null
                                        viewModel.openTafsirForAyah(tappedAyah)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MenuBook,
                                            contentDescription = "تفسير",
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "تفسير",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            val linkedMutashabihatCount = remember(tappedAyah.surahNumber, tappedAyah.numberInSurah) {
                                MutashabihatCatalog.countLinkedVersesForAyah(
                                    tappedAyah.surahNumber,
                                    tappedAyah.numberInSurah
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    quickActionAyah = null
                                    mutashabihatTargetAyah = tappedAyah
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (linkedMutashabihatCount > 0) {
                                        "متشابهات هذه الآية ($linkedMutashabihatCount مواضع)"
                                    } else {
                                        "متشابهات هذه الآية"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    quickActionAyah = null
                                    shareCardTargetAyah = tappedAyah
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "مشاركة الآية كصورة (#رفيق_القرآن)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // نافذة اختيار السورة عند وجود أكثر من سورة في نفس الصفحة
    if (state.multiSurahPlayOptions.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = viewModel::dismissMultiSurahChooser,
            title = {
                Text(
                    text = "اختر السورة للتشغيل",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "تحتوي صفحة ${state.currentPage} على أكثر من سورة، اختر السورة التي تود الاستماع إليها:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (!state.isPlaying && state.playingSurahNumber != null && state.playingAyahNumber != null) {
                        Button(
                            onClick = viewModel::resumePausedPlayback,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "استكمال: سورة ${state.playingSurahNameAr ?: ""} ﴿${state.playingAyahNumber}﴾",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    state.multiSurahPlayOptions.forEach { option ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    viewModel.playSurahFromChooser(
                                        option.surahNumber,
                                        option.firstAyahOnPage
                                    )
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "سورة ${option.surahNameAr}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = if (option.firstAyahOnPage == 1) {
                                            "من بداية السورة (الآيات ١–${option.lastAyahOnPage} في هذه الصفحة)"
                                        } else {
                                            "من الآية ${option.firstAyahOnPage} في هذه الصفحة (الآيات ${option.firstAyahOnPage}–${option.lastAyahOnPage})"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (option.firstAyahOnPage > 1) {
                                    TextButton(
                                        onClick = {
                                            viewModel.playSurahFromChooser(option.surahNumber, 1)
                                        },
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                    ) {
                                        Text("من أولها", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "تشغيل سورة ${option.surahNameAr}",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = viewModel::dismissMultiSurahChooser) {
                    Text("إلغاء")
                }
            }
        )
    }

    // ورقة خيارات التكرار (الآيات أو السورة كاملة + التكملة بعد التكرار + التشغيل التلقائي للسورة التالية)
    // ورقة التشغيل والتكرار المتقدمة المطابقة تماماً لمصحف آية (الخيارات، المدى، تكرار المجموعة، تكرار كل آية، السرعة، تطبيق)
    if (showRepeatSheet) {
        var repeatSheetFromSurah by remember(state.repeatConfig, currentPageData) {
            mutableIntStateOf(state.repeatConfig.repeatSurahNumber ?: currentPageData.primarySurahNumber)
        }
        var repeatSheetFromAyah by remember(state.repeatConfig) {
            mutableIntStateOf(state.repeatConfig.repeatStartAyah)
        }
        var repeatSheetToSurah by remember(state.repeatConfig, currentPageData) {
            mutableIntStateOf(state.repeatConfig.repeatToSurahNumber ?: state.repeatConfig.repeatSurahNumber ?: currentPageData.primarySurahNumber)
        }
        var repeatSheetToAyah by remember(state.repeatConfig) {
            mutableIntStateOf(state.repeatConfig.repeatEndAyah)
        }
        var repeatSheetGroupCount by remember(state.repeatConfig) {
            mutableIntStateOf(state.repeatConfig.repeatCountTarget)
        }
        var repeatSheetEachAyahCount by remember(state.repeatConfig) {
            mutableIntStateOf(state.repeatConfig.repeatEachAyahCount)
        }
        var repeatSheetSpeed by remember(state.repeatConfig) {
            mutableFloatStateOf(state.repeatConfig.playbackSpeed)
        }
        var repeatSheetPlaySelectedOnly by remember(state.repeatConfig) {
            mutableStateOf(state.repeatConfig.playSelectedOnly)
        }

        var showFromSurahMenu by remember { mutableStateOf(false) }
        var showFromAyahMenu by remember { mutableStateOf(false) }
        var showToSurahMenu by remember { mutableStateOf(false) }
        var showToAyahMenu by remember { mutableStateOf(false) }

        ModalBottomSheet(
            onDismissRequest = { showRepeatSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            dragHandle = null
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // شريط التبويبات العلوي: إغلاق ⌵ | أيقونة الحفظ 🏷 | أيقونة التفسير 🌐 | أيقونة التشغيل والتكرار ▶ (نشط)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { showRepeatSheet = false },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "إغلاق النافذة",
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // تبويب العلامات والملاحظات
                        IconButton(
                            onClick = {
                                showRepeatSheet = false
                                indexSheetTab = 2
                                showIndexSheet = true
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Label,
                                contentDescription = "العلامات",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.70f),
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        // تبويب التفسير
                        IconButton(
                            onClick = {
                                showRepeatSheet = false
                                quickActionAyah = currentPageData.ayahs.firstOrNull()
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = "التفسير",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.70f),
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        // تبويب التشغيل والتكرار (النشط)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "التشغيل والتكرار",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(36.dp)
                                    .height(3.dp)
                                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp))
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                // اختيار المدى: "من" و "إلى"
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // سطر: من
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // قائمة اختيار آية البداية
                        Box {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .clickable { showFromAyahMenu = true }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "$repeatSheetFromAyah",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = showFromAyahMenu,
                                onDismissRequest = { showFromAyahMenu = false }
                            ) {
                                val fromMax = state.surahDirectory.firstOrNull { it.number == repeatSheetFromSurah }?.ayahCount ?: 7
                                (1..fromMax).forEach { aNum ->
                                    DropdownMenuItem(
                                        text = { Text("آية $aNum") },
                                        onClick = {
                                            repeatSheetFromAyah = aNum
                                            showFromAyahMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        // قائمة اختيار سورة البداية
                        Box {
                            val fromSurah = state.surahDirectory.firstOrNull { it.number == repeatSheetFromSurah }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .clickable { showFromSurahMenu = true }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${fromSurah?.number ?: 1}. ${fromSurah?.nameAr ?: "الفاتحة"}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = showFromSurahMenu,
                                onDismissRequest = { showFromSurahMenu = false }
                            ) {
                                state.surahDirectory.forEach { sItem ->
                                    DropdownMenuItem(
                                        text = { Text("${sItem.number}. ${sItem.nameAr}") },
                                        onClick = {
                                            repeatSheetFromSurah = sItem.number
                                            repeatSheetFromAyah = repeatSheetFromAyah.coerceIn(1, sItem.ayahCount)
                                            showFromSurahMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Text(
                            text = "من",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // سطر: إلى
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // قائمة اختيار آية النهاية
                        Box {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .clickable { showToAyahMenu = true }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "$repeatSheetToAyah",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = showToAyahMenu,
                                onDismissRequest = { showToAyahMenu = false }
                            ) {
                                val toMax = state.surahDirectory.firstOrNull { it.number == repeatSheetToSurah }?.ayahCount ?: 7
                                (1..toMax).forEach { aNum ->
                                    DropdownMenuItem(
                                        text = { Text("آية $aNum") },
                                        onClick = {
                                            repeatSheetToAyah = aNum
                                            showToAyahMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        // قائمة اختيار سورة النهاية
                        Box {
                            val toSurah = state.surahDirectory.firstOrNull { it.number == repeatSheetToSurah }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .clickable { showToSurahMenu = true }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${toSurah?.number ?: 1}. ${toSurah?.nameAr ?: "الفاتحة"}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = showToSurahMenu,
                                onDismissRequest = { showToSurahMenu = false }
                            ) {
                                state.surahDirectory.forEach { sItem ->
                                    DropdownMenuItem(
                                        text = { Text("${sItem.number}. ${sItem.nameAr}") },
                                        onClick = {
                                            repeatSheetToSurah = sItem.number
                                            repeatSheetToAyah = repeatSheetToAyah.coerceIn(1, sItem.ayahCount)
                                            showToSurahMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Text(
                            text = "إلى",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))

                // تشغيل مجموعة الآيات:
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val groupOptions = listOf(
                        -1 to "∞",
                        1 to "١",
                        2 to "٢",
                        3 to "٣",
                        5 to "٥",
                        10 to "١٠"
                    )
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        groupOptions.forEach { (value, label) ->
                            val isSelected = repeatSheetGroupCount == value
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable { repeatSheetGroupCount = value }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(22.dp)
                                        .height(2.5.dp)
                                        .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent, RoundedCornerShape(1.dp))
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "تشغيل مجموعة الآيات:",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // تشغيل كل آية:
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val eachOptions = listOf(
                        -1 to "∞",
                        1 to "١",
                        2 to "٢",
                        3 to "٣",
                        5 to "٥",
                        10 to "١٠"
                    )
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        eachOptions.forEach { (value, label) ->
                            val isSelected = repeatSheetEachAyahCount == value
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable { repeatSheetEachAyahCount = value }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(22.dp)
                                        .height(2.5.dp)
                                        .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent, RoundedCornerShape(1.dp))
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "تشغيل كل آية:",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // سرعة التشغيل:
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val speedOptions = listOf(
                        0.75f to "٠,٧٥",
                        1.0f to "١",
                        1.25f to "١,٢٥",
                        1.5f to "١,٥"
                    )
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        speedOptions.forEach { (speedVal, label) ->
                            val isSelected = kotlin.math.abs(repeatSheetSpeed - speedVal) < 0.05f
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable { repeatSheetSpeed = speedVal }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(26.dp)
                                        .height(2.5.dp)
                                        .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent, RoundedCornerShape(1.dp))
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "سرعة التشغيل:",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // مؤقت النوم (إيقاف التلاوة مع خفض تدريجي للصوت)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val timerSec = state.sleepTimerRemainingSeconds
                        if (timerSec > 0) {
                            Text(
                                text = "متبقٍ ${timerSec / 60}:${(timerSec % 60).toString().padStart(2, '0')}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }
                        Text(
                            text = "مؤقت النوم (خفض تدريجي):",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val timerOptions = listOf(0 to "إيقاف", 15 to "15 د", 30 to "30 د", 45 to "45 د", 60 to "60 د")
                        timerOptions.forEach { (minutes, label) ->
                            val isSelected = if (minutes == 0) {
                                state.sleepTimerRemainingSeconds <= 0
                            } else {
                                state.sleepTimerRemainingSeconds > 0 &&
                                    ((state.sleepTimerRemainingSeconds + 59) / 60) in (minutes - 14)..minutes &&
                                    minutes == timerOptions.firstOrNull { (m, _) ->
                                        m > 0 && state.sleepTimerRemainingSeconds <= m * 60
                                    }?.first
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { viewModel.startSleepTimer(minutes) }
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                // خيار: [✓] شغل ما تم اختياره من الآيات فقط
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { repeatSheetPlaySelectedOnly = !repeatSheetPlaySelectedOnly }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "شغل ما تم اختياره من الآيات فقط",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Checkbox(
                        checked = repeatSheetPlaySelectedOnly,
                        onCheckedChange = { repeatSheetPlaySelectedOnly = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = MaterialTheme.colorScheme.primary,
                            uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            checkmarkColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }

                // زر تطبيق
                Button(
                    onClick = {
                        viewModel.applyAdvancedRepeatConfig(
                            fromSurah = repeatSheetFromSurah,
                            fromAyah = repeatSheetFromAyah,
                            toSurah = repeatSheetToSurah,
                            toAyah = repeatSheetToAyah,
                            groupRepeatCount = repeatSheetGroupCount,
                            eachAyahRepeatCount = repeatSheetEachAyahCount,
                            playbackSpeed = repeatSheetSpeed,
                            playSelectedOnly = repeatSheetPlaySelectedOnly
                        )
                        showRepeatSheet = false
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = "تطبيق",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // ورقة فهرس السور والأجزاء والعلامات المرجعية (Room) والقفز السريع لرقم الصفحة (١–٦٠٤)
    if (showIndexSheet) {
        var indexQuery by remember { mutableStateOf("") }
        val indexSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val parsedPageJump = indexQuery.trim().toIntOrNull()?.takeIf { it in 1..604 }
        val normalizedIndexQuery = remember(indexQuery) { normalizeArabicForSearch(indexQuery) }
        val filteredSurahs = remember(state.surahDirectory, indexQuery, normalizedIndexQuery) {
            val raw = indexQuery.trim()
            if (raw.isEmpty()) {
                state.surahDirectory
            } else {
                state.surahDirectory.filter { item ->
                    item.number.toString() == raw ||
                        item.startPage.toString() == raw ||
                        (normalizedIndexQuery.isNotEmpty() &&
                            normalizeArabicForSearch(item.nameAr).contains(normalizedIndexQuery))
                }
            }
        }
        val dateFormatter = remember { SimpleDateFormat("yyyy/MM/dd · HH:mm", Locale("ar")) }
        val juzStartPages = remember {
            listOf(
                1, 22, 42, 62, 82, 102, 121, 142, 162, 182,
                201, 222, 242, 262, 282, 302, 322, 342, 362, 382,
                402, 422, 442, 462, 482, 502, 522, 542, 562, 582
            )
        }

        ModalBottomSheet(
            onDismissRequest = { showIndexSheet = false },
            sheetState = indexSheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .padding(bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "فهرس المصحف والعلامات المرجعية",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = { showIndexSheet = false },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "إغلاق الفهرس",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // شريط بحث والانتقال برقم الصفحة مدمج وصغير المساحة
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            RoundedCornerShape(12.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (indexQuery.isEmpty()) {
                                Text(
                                    text = "ابحث عن سورة أو رقم صفحة (١–٦٠٤)...",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = indexQuery,
                                onValueChange = { indexQuery = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (parsedPageJump != null) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.clickable {
                                    viewModel.jumpToPage(parsedPageJump)
                                    showIndexSheet = false
                                }
                            ) {
                                Text(
                                    text = "ص $parsedPageJump",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (indexQuery.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "مسح البحث",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { indexQuery = "" }
                            )
                        }
                    }
                }

                TabRow(selectedTabIndex = indexSheetTab) {
                    Tab(
                        selected = indexSheetTab == 0,
                        onClick = { indexSheetTab = 0 },
                        text = { Text("السور (${filteredSurahs.size})", maxLines = 1) }
                    )
                    Tab(
                        selected = indexSheetTab == 1,
                        onClick = { indexSheetTab = 1 },
                        text = { Text("الأجزاء (٣٠)", maxLines = 1) }
                    )
                    Tab(
                        selected = indexSheetTab == 2,
                        onClick = { indexSheetTab = 2 },
                        text = { Text("العلامات (${state.bookmarks.size})", maxLines = 1) }
                    )
                }

                when (indexSheetTab) {
                    0 -> {
                        LazyColumn(
                            modifier = Modifier.heightIn(min = 240.dp, max = 480.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(filteredSurahs, key = { it.number }) { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(
                                            1.dp,
                                            MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            viewModel.jumpToSurah(item.number)
                                            showIndexSheet = false
                                        }
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "${item.number}. سورة ${item.nameAr}",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "${item.revelationTypeAr} · ${item.ayahCount} آية",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "ص ${item.startPage}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    1 -> {
                        LazyColumn(
                            modifier = Modifier.heightIn(min = 240.dp, max = 480.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(juzStartPages.size) { idx ->
                                val juzNum = idx + 1
                                val startPage = juzStartPages[idx]
                                val pageInfo = viewModel.getPageData(startPage)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(
                                            1.dp,
                                            MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            viewModel.jumpToPage(startPage)
                                            showIndexSheet = false
                                        }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "الجزء $juzNum",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "يبدأ من سورة ${pageInfo.primarySurahNameAr}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "ص $startPage",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { viewModel.toggleBookmarkCurrentPage() },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = if (state.isCurrentPageBookmarked) {
                                        Icons.Rounded.Bookmark
                                    } else {
                                        Icons.Rounded.BookmarkAdd
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (state.isCurrentPageBookmarked) {
                                        "إزالة علامة الصفحة الحالية (ص ${state.currentPage})"
                                    } else {
                                        "حفظ الصفحة الحالية (ص ${state.currentPage} · ${currentPageData.primarySurahNameAr})"
                                    }
                                )
                            }

                            if (state.bookmarks.isEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(300.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.BookmarkBorder,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "لا توجد علامات مرجعية محفوظة بعد",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "اضغط على أيقونة العلامة أعلى الصفحة أو اختر آية لحفظ موضع قراءتك والعودة إليه في أي وقت",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 20.dp)
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "اضغط على أي علامة للانتقال المباشر",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    TextButton(
                                        onClick = viewModel::clearAllBookmarks,
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "مسح الكل",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }

                                LazyColumn(
                                    modifier = Modifier.height(320.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(state.bookmarks, key = { it.id }) { bm ->
                                        val isCurrent = bm.pageNumber == state.currentPage
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isCurrent) {
                                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .border(
                                                    1.dp,
                                                    if (isCurrent) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .clickable {
                                                    viewModel.jumpToBookmark(bm)
                                                    showIndexSheet = false
                                                }
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(
                                                        modifier = Modifier.weight(1f),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Bookmark,
                                                            contentDescription = null,
                                                            tint = Color(0xFFD97706),
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Column {
                                                            Text(
                                                                text = if (bm.ayahNumber != null) {
                                                                    "سورة ${bm.surahNameAr} · آية ﴿${bm.ayahNumber}﴾"
                                                                } else {
                                                                    "صفحة ${bm.pageNumber} · سورة ${bm.surahNameAr}"
                                                                },
                                                                style = MaterialTheme.typography.bodyMedium,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                            Text(
                                                                text = "ص ${bm.pageNumber} · الجزء ${bm.juzNumber} · ${dateFormatter.format(Date(bm.updatedAtMillis))}",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                    }

                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        IconButton(
                                                            onClick = { editingBookmarkTarget = bm },
                                                            modifier = Modifier.size(32.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.Edit,
                                                                contentDescription = "تعديل الملاحظة",
                                                                tint = MaterialTheme.colorScheme.primary,
                                                                modifier = Modifier.size(17.dp)
                                                            )
                                                        }
                                                        IconButton(
                                                            onClick = { viewModel.deleteBookmark(bm.id) },
                                                            modifier = Modifier.size(32.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.Delete,
                                                                contentDescription = "حذف العلامة",
                                                                tint = MaterialTheme.colorScheme.error,
                                                                modifier = Modifier.size(17.dp)
                                                            )
                                                        }
                                                    }
                                                }

                                                if (bm.previewText.isNotBlank()) {
                                                    Text(
                                                        text = bm.previewText,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }

                                                if (bm.note.isNotBlank()) {
                                                    Text(
                                                        text = "ملاحظة: ${bm.note}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingBookmarkTarget?.let { bm ->
        var noteDraft by remember(bm.id) { mutableStateOf(bm.note) }
        AlertDialog(
            onDismissRequest = { editingBookmarkTarget = null },
            title = {
                Text(
                    text = if (bm.ayahNumber != null) {
                        "ملاحظة — ${bm.surahNameAr} ﴿${bm.ayahNumber}﴾"
                    } else {
                        "ملاحظة — صفحة ${bm.pageNumber}"
                    }
                )
            },
            text = {
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    placeholder = { Text("مثال: ورد المراجعة اليومي أو موضع توقفي") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateBookmarkNote(bm.id, noteDraft)
                        editingBookmarkTarget = null
                    }
                ) {
                    Text("حفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingBookmarkTarget = null }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // ورقة اختيار وتنزيل مكتبة الشيوخ الكبيرة
    if (showQariSheet) {
        var showOnlyFavoriteQaris by remember { mutableStateOf(false) }
        val favoriteQariIds = state.preferences.favoriteQariIds
        val displayedQaris = if (showOnlyFavoriteQaris) {
            state.qaris.filter { it.id in favoriteQariIds }
        } else {
            state.qaris
        }
        ModalBottomSheet(
            onDismissRequest = { showQariSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "مكتبة الشيوخ والقراءات (${state.qaris.size} قارئاً · المفضلة: ${favoriteQariIds.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = state.qariSearchQuery,
                    onValueChange = viewModel::setQariSearchQuery,
                    placeholder = { Text("ابحث باسم الشيخ...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !showOnlyFavoriteQaris && state.selectedRiwayahFilter == null,
                        onClick = {
                            showOnlyFavoriteQaris = false
                            viewModel.setRiwayahFilter(null)
                        },
                        label = { Text("الكل") }
                    )
                    FilterChip(
                        selected = showOnlyFavoriteQaris,
                        onClick = { showOnlyFavoriteQaris = !showOnlyFavoriteQaris },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = Color(0xFFD4AF37),
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                if (favoriteQariIds.isNotEmpty()) "المفضلة (${favoriteQariIds.size})"
                                else "المفضلة"
                            )
                        }
                    )
                    Riwayah.entries.forEach { r ->
                        FilterChip(
                            selected = !showOnlyFavoriteQaris && state.selectedRiwayahFilter == r,
                            onClick = {
                                showOnlyFavoriteQaris = false
                                viewModel.setRiwayahFilter(r)
                            },
                            label = { Text(r.titleAr) }
                        )
                    }
                }

                if (displayedQaris.isEmpty() && showOnlyFavoriteQaris) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "اضغط على النجمة بجانب أي شيخ لإضافته إلى مفضلتك",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.height(380.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(displayedQaris, key = { it.id }) { qari ->
                            val isSelected = qari.id == state.selectedQari?.id
                            val isFavorite = qari.id in favoriteQariIds
                            val cachedCount = viewModel.getCachedCountForQari(qari.id)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        when {
                                            isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                            isFavorite -> Color(0xFFD4AF37).copy(alpha = 0.12f)
                                            else -> MaterialTheme.colorScheme.surface
                                        }
                                    )
                                    .border(
                                        1.dp,
                                        if (isFavorite) Color(0xFFD4AF37).copy(alpha = 0.55f)
                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        viewModel.selectQari(qari.id)
                                        showQariSheet = false
                                    }
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = qari.nameAr,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${qari.riwayah.titleAr} · ${qari.countryAr} · محفوظ $cachedCount/114",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.toggleFavoriteQari(qari.id) }
                                ) {
                                    Icon(
                                        imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                        contentDescription = if (isFavorite) "إزالة من المفضلة" else "إضافة إلى المفضلة",
                                        tint = if (isFavorite) Color(0xFFD4AF37) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                OutlinedButton(
                                    onClick = { viewModel.downloadAllSurahsForQari(qari) },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("تنزيل الكل")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ورقة اختيار آية من الصفحة للتفسير أو حفظ علامة القراءة
    pageActionTarget?.let { page ->
        val pageBookmarked = state.bookmarks.any { it.pageNumber == page.pageNumber && it.ayahNumber == null }
        ModalBottomSheet(
            onDismissRequest = { pageActionTarget = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "آيات صفحة ${page.pageNumber}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedButton(
                        onClick = {
                            viewModel.toggleBookmarkCurrentPage()
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = if (pageBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkAdd,
                            contentDescription = null,
                            tint = if (pageBookmarked) Color(0xFFD97706) else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (pageBookmarked) "مُعلّمة" else "حفظ الصفحة كعلامة",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                LazyColumn(
                    modifier = Modifier.height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(page.ayahs, key = { "${it.surahNumber}_${it.numberInSurah}" }) { ayah ->
                        val isAyahBookmarked = (ayah.surahNumber to ayah.numberInSurah) in state.bookmarkedAyahKeys
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${ayah.surahNameAr} ﴿${ayah.numberInSurah}﴾",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                val isFav = state.preferences.favoriteAyahs.any {
                                    it.surahNumber == ayah.surahNumber && it.ayahNumber == ayah.numberInSurah
                                }
                                IconButton(onClick = { viewModel.toggleFavoriteAyah(ayah) }) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = if (isFav) "إزالة من المفضلة" else "حفظ في المفضلة",
                                        tint = if (isFav) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = {
                                    viewModel.playFromAyah(ayah.surahNumber, ayah.numberInSurah)
                                    pageActionTarget = null
                                }) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = "تلاوة من هذه الآية",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = {
                                    viewModel.toggleBookmarkAyah(ayah)
                                }) {
                                    Icon(
                                        imageVector = if (isAyahBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = if (isAyahBookmarked) "إزالة علامة الآية" else "حفظ علامة للآية",
                                        tint = if (isAyahBookmarked) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = {
                                    viewModel.openTafsirForAyah(ayah)
                                    pageActionTarget = null
                                }) {
                                    Icon(Icons.Rounded.MenuBook, contentDescription = "تفسير")
                                }
                                IconButton(onClick = {
                                    mutashabihatTargetAyah = ayah
                                    pageActionTarget = null
                                }) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = "متشابهات الآية")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    mutashabihatTargetAyah?.let { targetAyah ->
        MutashabihatAyahModalSheet(
            ayah = targetAyah,
            onDismiss = { mutashabihatTargetAyah = null },
            onNavigateToPage = { page ->
                mutashabihatTargetAyah = null
                viewModel.jumpToPage(page)
            },
            onOpenAllMutashabihat = onOpenAllMutashabihat
        )
    }

    shareCardTargetAyah?.let { targetAyah ->
        AyahShareCardDialog(
            ayahText = targetAyah.textUthmani,
            surahLabel = "سورة ${targetAyah.surahNameAr} · آية ${targetAyah.numberInSurah}",
            onDismiss = { shareCardTargetAyah = null }
        )
    }

    if (state.selectedAyahForSheet != null && state.activeTafsir != null) {
        val selectedAyah = state.selectedAyahForSheet!!
        val isSelectedFav = state.preferences.favoriteAyahs.any {
            it.surahNumber == selectedAyah.surahNumber && it.ayahNumber == selectedAyah.numberInSurah
        }
        val isSelectedBookmarked = (selectedAyah.surahNumber to selectedAyah.numberInSurah) in state.bookmarkedAyahKeys
        TafsirBottomSheet(
            ayah = viewModel.asLegacyAyah(selectedAyah),
            tafsir = state.activeTafsir!!,
            books = state.tafsirBooks,
            selectedBookId = state.preferences.selectedTafsirBookId,
            surahNameAr = selectedAyah.surahNameAr,
            isLoading = state.isTafsirLoading,
            errorMessage = state.tafsirError,
            tafsirDownloadState = state.tafsirDownloadState,
            isFavorite = isSelectedFav,
            onToggleFavorite = { viewModel.toggleFavoriteAyah(selectedAyah) },
            isBookmarked = isSelectedBookmarked,
            onToggleBookmark = { viewModel.toggleBookmarkAyah(selectedAyah) },
            onSelectBook = viewModel::selectTafsirBook,
            onRetry = viewModel::retryLoadTafsir,
            onDownloadBook = viewModel::downloadTafsirBook,
            onPlayAyah = {
                viewModel.dismissTafsir()
                viewModel.playFromAyah(selectedAyah.surahNumber, selectedAyah.numberInSurah)
            },
            onBeforeSpeak = viewModel::pauseAudioForTafsir,
            onDismiss = viewModel::dismissTafsir
        )
    }

    if (showOfflineSheet) {
        OfflineDownloadsSheet(
            downloadedFiles = state.downloadedFiles,
            wifiOnly = state.preferences.wifiOnlyDownload,
            autoCache = state.preferences.autoCacheAfterListen,
            dataSaverAudio = state.preferences.audioDataSaverEnabled,
            onToggleWifiOnly = viewModel::setWifiOnlyDownload,
            onToggleAutoCache = viewModel::setAutoCacheAfterListen,
            onToggleDataSaverAudio = viewModel::setAudioDataSaverEnabled,
            onDeleteFile = { file ->
                viewModel.deleteCachedSurah(file.qariId, file.surahNumber)
            },
            onDeleteAll = viewModel::deleteAllCachedSurahs,
            onDismiss = { showOfflineSheet = false }
        )
    }

    if (showKhatmahSheet) {
        val summary = state.khatmahSummary
        val plan = state.khatmahPlan
        val targetDate = LocalDate.ofEpochDay(plan.targetDateEpochDay)
        val formattedDate = targetDate.format(
            DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale("ar"))
        )

        ModalBottomSheet(
            onDismissRequest = { showKhatmahSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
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
                            Icons.Rounded.EventAvailable,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "الختمة اليومية وخطة القراءة",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "${summary.progressPercent}%",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                LinearProgressIndicator(
                    progress = { summary.progressPercent / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "الورد المقترح يومياً: ${summary.suggestedDailyPages} صفحة",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "بمعدل ~${summary.pagesPerPrayer} صفحات بعد كل صلاة · المتبقي ${summary.remainingPages} صفحة خلال ${summary.daysRemaining} يوماً",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (summary.todayRemainingPages == 0) {
                                "أحسنت! أتممت ورد اليوم (${summary.todayCompletedPages} صفحة)"
                            } else {
                                "ورد اليوم المتبقي: ${summary.todayRemainingPages} صفحة (من ص ${summary.currentPage} إلى ص ${summary.todayTargetEndPage})"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Text(
                    text = "تاريخ الانتهاء المفضل",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(formattedDate, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text("المدة المتبقية: ${summary.daysRemaining} يوماً", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.setKhatmahTargetEpochDay(plan.targetDateEpochDay - 1L) },
                            enabled = summary.daysRemaining > 1L
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "تقليل يوم")
                        }
                        IconButton(
                            onClick = { viewModel.setKhatmahTargetEpochDay(plan.targetDateEpochDay + 1L) }
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "زيادة يوم")
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        7 to "٧ أيام",
                        15 to "١٥ يوماً",
                        30 to "٣٠ يوماً",
                        60 to "٦٠ يوماً",
                        90 to "٩٠ يوماً"
                    ).forEach { (days, label) ->
                        FilterChip(
                            selected = summary.daysRemaining == days.toLong(),
                            onClick = { viewModel.setKhatmahTargetDaysFromNow(days) },
                            label = { Text(label) }
                        )
                    }
                }

                if (summary.todayRemainingPages > 0) {
                    Button(
                        onClick = {
                            viewModel.logKhatmahDailyReading(summary.todayRemainingPages)
                            showKhatmahSheet = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("إتمام ورد اليوم (${summary.todayRemainingPages} صفحة)")
                    }
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("نظام التنبيهات اليومي", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "تذكير يومي الساعة %02d:%02d بعدد الصفحات المقترح".format(plan.reminderHour, plan.reminderMinute),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = plan.dailyReminderEnabled,
                        onCheckedChange = { enabled ->
                            viewModel.setKhatmahReminder(enabled, plan.reminderHour, plan.reminderMinute)
                        }
                    )
                }

                if (plan.dailyReminderEnabled) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("توقيت التنبيه اليومي", style = MaterialTheme.typography.bodyMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    val prevHour = (plan.reminderHour + 23) % 24
                                    viewModel.setKhatmahReminder(true, prevHour, plan.reminderMinute)
                                }
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "ساعة أقل")
                            }
                            Text(
                                text = "%02d:%02d".format(plan.reminderHour, plan.reminderMinute),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = {
                                    val nextHour = (plan.reminderHour + 1) % 24
                                    viewModel.setKhatmahReminder(true, nextHour, plan.reminderMinute)
                                }
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "ساعة أكثر")
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = viewModel::testKhatmahNotification,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تجربة تنبيه الختمة الآن")
                    }
                }
            }
        }
    }
}

private val JALALAH_BASES = setOf(
    "الله", "والله", "فالله", "بالله", "تالله",
    "لله", "ولله", "فلله", "اللهم", "واللهم", "فاللهم",
    "االله", "أالله", "ءالله", "ءاالله", "افالله", "أفالله", "وبالله"
)

private fun stripLeadingBismillahGuard(surahNumber: Int, numberInSurah: Int, text: String): String {
    if (surahNumber == 1 || surahNumber == 9 || numberInSurah != 1 || text.isBlank()) return text
    val normalized = text
        .replace(Regex("[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06EDـ]"), "")
        .replace(Regex("[\u0671\u0622\u0623\u0625]"), "ا")
        .trim()
    if (Regex("^بسم\\s+الله\\s+الرحمن\\s+الرحيم").containsMatchIn(normalized)) {
        val tokens = text.trim().split(Regex("\\s+"))
        if (tokens.size > 4) {
            val remainder = tokens.drop(4).joinToString(" ").trim()
            if (remainder.isNotEmpty()) return remainder
        }
    }
    val cleaned = text.replace(
        Regex("^(?:بِسۡمِ|بِسْمِ|بسم)\\s+(?:ٱللَّهِ|ٱللَّهِ|اللَّهِ|اللَّهِ|الله)\\s+(?:ٱلرَّحْمَٰنِ|ٱلرَّحۡمَٰنِ|ٱلرَّحْمَـٰنِ|ٱلرَّحْمَنِ|الرَّحْمَنِ|الرحمن)\\s+(?:ٱلرَّحِيمِ|ٱلرَّحِيمِ|ٱلرَّحِیمِ|الرَّحِيمِ|الرحيم)[\\sـ]*"),
        ""
    ).trim()
    return cleaned.ifEmpty { text }
}

private fun AnnotatedString.Builder.appendQuranTextWithJalalah(
    text: String,
    jalalahColor: Color,
    baseStyle: SpanStyle? = null
) {
    Regex("\\S+|\\s+").findAll(text).forEach { match ->
        val token = match.value
        if (token.isBlank()) {
            if (baseStyle != null) {
                withStyle(baseStyle) { append(token) }
            } else {
                append(token)
            }
        } else {
            val base = token
                .replace(Regex("[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06EDـ]"), "")
                .replace(Regex("[\u0671\u0622\u0623\u0625]"), "ا")
                .replace(Regex("[ۖۗۘۙۚۛۜ۞۝.,:;()«»\"'!؟،]"), "")
                .trim()
            if (base in JALALAH_BASES) {
                val jalalahStyle = (baseStyle ?: SpanStyle()).merge(
                    SpanStyle(
                        color = jalalahColor,
                        fontWeight = FontWeight.Bold
                    )
                )
                withStyle(jalalahStyle) { append(token) }
            } else if (baseStyle != null) {
                withStyle(baseStyle) { append(token) }
            } else {
                append(token)
            }
        }
    }
}

private fun normalizeArabicForSearch(input: String): String {
    return input
        .replace(Regex("[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06EDـ]"), "")
        .replace(Regex("[\u0671\u0622\u0623\u0625]"), "ا")
        .trim()
}

private fun tajweedRuleColor(code: String, isDark: Boolean): Color? {
    val c = code.lowercase()
    return when (c) {
        "m", "n", "o", "p", "a", "b", "d", "k" -> if (isDark) Color(0xFFFB7185) else Color(0xFFE11D48) // المدود - أحمر وردي
        "g", "c", "f", "i", "u", "w", "x" -> if (isDark) Color(0xFF34D399) else Color(0xFF059669) // الغنة والإخفاء والإدغام - أخضر
        "q" -> if (isDark) Color(0xFF60A5FA) else Color(0xFF2563EB) // القلقلة - أزرق
        "h", "s", "l", "r" -> if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B) // الوصل / صامت - رمادي
        else -> null
    }
}

private fun AnnotatedString.Builder.appendTajweedAnnotatedText(
    rawTajweed: String,
    jalalahColor: Color,
    isDark: Boolean,
    baseStyle: SpanStyle? = null
) {
    val pattern = Regex("\\[([a-zA-Z]+)(?::\\d+)?\\[([^\\[\\]]*)]")
    var lastIndex = 0
    for (match in pattern.findAll(rawTajweed)) {
        if (match.range.first > lastIndex) {
            val plainChunk = rawTajweed.substring(lastIndex, match.range.first)
            appendQuranTextWithJalalah(
                text = plainChunk,
                jalalahColor = jalalahColor,
                baseStyle = baseStyle
            )
        }
        val code = match.groupValues[1]
        val content = match.groupValues[2]
        val ruleColor = tajweedRuleColor(code, isDark)
        val mergedStyle = if (ruleColor != null) {
            (baseStyle ?: SpanStyle()).merge(
                SpanStyle(
                    color = ruleColor,
                    fontWeight = if (code.lowercase() in setOf("h", "s", "l")) FontWeight.Normal else FontWeight.SemiBold
                )
            )
        } else {
            baseStyle
        }
        if (mergedStyle != null) {
            withStyle(mergedStyle) { append(content) }
        } else {
            append(content)
        }
        lastIndex = match.range.last + 1
    }
    if (lastIndex < rawTajweed.length) {
        appendQuranTextWithJalalah(
            text = rawTajweed.substring(lastIndex),
            jalalahColor = jalalahColor,
            baseStyle = baseStyle
        )
    }
}

private fun AnnotatedString.Builder.appendQuranTextWithSearch(
    text: String,
    query: String,
    jalalahColor: Color,
    isDark: Boolean,
    baseStyle: SpanStyle? = null
) {
    val normQuery = normalizeArabicForSearch(query)
    if (normQuery.isBlank()) {
        appendQuranTextWithJalalah(text = text, jalalahColor = jalalahColor, baseStyle = baseStyle)
        return
    }
    val highlightStyle = (baseStyle ?: SpanStyle()).merge(
        SpanStyle(
            background = if (isDark) Color(0xFFD97706).copy(alpha = 0.45f) else Color(0xFFFDE047),
            color = if (isDark) Color.White else Color(0xFF1E293B),
            fontWeight = FontWeight.Bold
        )
    )
    Regex("\\S+|\\s+").findAll(text).forEach { match ->
        val token = match.value
        if (token.isBlank()) {
            if (baseStyle != null) withStyle(baseStyle) { append(token) } else append(token)
        } else {
            val normToken = normalizeArabicForSearch(token)
            if (normToken.contains(normQuery)) {
                withStyle(highlightStyle) { append(token) }
            } else {
                appendQuranTextWithJalalah(text = token, jalalahColor = jalalahColor, baseStyle = baseStyle)
            }
        }
    }
}

@Composable
private fun MushafPrintedPageView(
    pageData: MushafPageData,
    edition: MushafEdition,
    madinahLines: List<MadinahPageLine>?,
    isEditionLoading: Boolean,
    fontScale: Float,
    zoomScale: Float,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    savedSurah: Int,
    savedAyah: Int,
    isPageBookmarked: Boolean,
    bookmarkedAyahKeys: Set<Pair<Int, Int>>,
    playingSurah: Int?,
    playingAyah: Int?,
    playingSurahName: String?,
    isPlaying: Boolean,
    bringPlayingAyahIntoViewTick: Int,
    selectedAyahKey: Pair<Int, Int>?,
    controlsVisible: Boolean,
    islamicPatternEnabled: Boolean,
    islamicPatternStyle: IslamicPatternStyle,
    onRevealControls: () -> Unit,
    onHideControls: () -> Unit,
    onUserInteracted: () -> Unit,
    onDownloadFullMushaf: () -> Unit,
    onTogglePageBookmark: () -> Unit,
    onOpenSurahIndex: () -> Unit,
    onAyahOptionsRequested: () -> Unit,
    onSelectAyahForQuickActions: (MushafPageAyah) -> Unit,
    onJumpToPlayingAyah: () -> Unit
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val isDarkPalette = LocalHomePalette.current.isDark
    val jalalahColor = if (isDarkPalette) Color(0xFFFB7185) else Color(0xFFE11D48)

    val frameGold = when (edition) {
        MushafEdition.WARSH -> Color(0xFF1B6B52)
        MushafEdition.QALUN -> Color(0xFF1D4E78)
        MushafEdition.SHUBAH -> Color(0xFF7C4D1E)
        MushafEdition.DURI -> Color(0xFF5B3A6B)
        MushafEdition.SOOSI -> Color(0xFF285943)
        MushafEdition.BAZZI -> Color(0xFF8C3B2B)
        MushafEdition.QUNBUL -> Color(0xFF2F5D7C)
        MushafEdition.TAJWEED_COLORED -> Color(0xFF0F766E)
        MushafEdition.MADINAH_DIGITAL -> primaryColor
        MushafEdition.MADINAH_SCANNED -> Color(0xFF9E7B3A)
    }

    val paperColor = when {
        isDarkPalette -> MaterialTheme.colorScheme.surface
        edition == MushafEdition.WARSH -> Color(0xFFFAF2DB)
        edition == MushafEdition.QALUN -> Color(0xFFF3F8FA)
        edition == MushafEdition.SHUBAH -> Color(0xFFFAF1E4)
        edition == MushafEdition.DURI -> Color(0xFFF7F2FA)
        edition == MushafEdition.SOOSI -> Color(0xFFF2F8F4)
        edition == MushafEdition.BAZZI -> Color(0xFFFCF3EF)
        edition == MushafEdition.QUNBUL -> Color(0xFFF1F6FA)
        edition == MushafEdition.TAJWEED_COLORED -> Color(0xFFFDFBF5)
        edition == MushafEdition.MADINAH_DIGITAL -> Color(0xFFFFFFFF)
        else -> MaterialTheme.colorScheme.surface
    }

    val effectiveFontFamily = remember(edition, fontFamily) {
        when (edition) {
            MushafEdition.WARSH,
            MushafEdition.QALUN,
            MushafEdition.SHUBAH,
            MushafEdition.DURI,
            MushafEdition.SOOSI,
            MushafEdition.BAZZI,
            MushafEdition.QUNBUL -> fontFamilyForChoice(QuranFontChoice.AMIRI_CLASSIC)
            else -> fontFamily
        }
    }

    val textSize = (20f * fontScale * zoomScale).coerceIn(15f, 44f)
    val lineHeightMultiplier = (1.85f * (if (zoomScale > 1.2f) 0.92f else 1f)).coerceIn(1.55f, 2.0f)
    val showOrnateFrame = islamicPatternEnabled && islamicPatternStyle != IslamicPatternStyle.NONE
    val bodyScrollState = rememberScrollState()
    var digitalSearchQuery by remember(pageData.pageNumber, edition) { mutableStateOf("") }
    var localRecenterTick by remember { mutableIntStateOf(0) }
    val hasActiveRecitedAyahOnPage = playingSurah != null &&
        playingAyah != null &&
        pageData.ayahs.any { it.surahNumber == playingSurah && it.numberInSurah == playingAyah }

    // إطار المصحف الشريف المزدوج بطول الموبايل الكامل مع النقش الإسلامي الهندسي
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = paperColor,
        modifier = Modifier
            .fillMaxSize()
            .border(
                width = if (showOrnateFrame) 2.2.dp else 1.dp,
                color = if (showOrnateFrame) frameGold.copy(alpha = 0.72f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(if (showOrnateFrame) 3.dp else 1.5.dp)
            .border(
                width = 1.dp,
                color = if (showOrnateFrame) frameGold.copy(alpha = 0.38f) else Color.Transparent,
                shape = RoundedCornerShape(10.dp)
            )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (showOrnateFrame) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val accentCorner = if (islamicPatternStyle == IslamicPatternStyle.ANDALUSIAN) primaryColor else frameGold
                    val r = 14.dp.toPx()
                    val corners = listOf(
                        Offset(14.dp.toPx(), 14.dp.toPx()),
                        Offset(size.width - 14.dp.toPx(), 14.dp.toPx()),
                        Offset(14.dp.toPx(), size.height - 14.dp.toPx()),
                        Offset(size.width - 14.dp.toPx(), size.height - 14.dp.toPx())
                    )
                    corners.forEach { center ->
                        drawRect(
                            color = accentCorner.copy(alpha = 0.24f),
                            topLeft = Offset(center.x - r / 2f, center.y - r / 2f),
                            size = Size(r, r),
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                        if (islamicPatternStyle != IslamicPatternStyle.CLASSIC_GOLD) {
                            rotate(degrees = 45f, pivot = center) {
                                drawRect(
                                    color = accentCorner.copy(alpha = 0.26f),
                                    topLeft = Offset(center.x - r / 2f, center.y - r / 2f),
                                    size = Size(r, r),
                                    style = Stroke(width = 1.2.dp.toPx())
                                )
                            }
                        }
                        drawCircle(
                            color = accentCorner.copy(alpha = 0.16f),
                            radius = r * 0.28f,
                            center = center
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 3.dp)
            ) {
                // رأس الصفحة: اسم السورة والجزء أو مؤشر الآية المتلوة حالياً
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onOpenSurahIndex() }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "سُورَةُ ${pageData.primarySurahNameAr} ▾",
                            style = MaterialTheme.typography.labelMedium,
                            color = frameGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // شريحة العلامة المرجعية الدائمة أعلى كل صفحة — قابلة للنقر لحفظ موضع القراءة فوراً
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (isPageBookmarked) {
                                Color(0xFFD97706).copy(alpha = 0.22f)
                            } else {
                                frameGold.copy(alpha = 0.12f)
                            },
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { onTogglePageBookmark() }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = if (isPageBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = if (isPageBookmarked) "إزالة علامة الصفحة" else "حفظ علامة الصفحة",
                                    tint = if (isPageBookmarked) Color(0xFFD97706) else frameGold,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (isPageBookmarked) "علامة" else "حفظ علامة",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isPageBookmarked) Color(0xFFB45309) else frameGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (playingSurah != null && playingAyah != null) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFF59E0B).copy(alpha = if (isPlaying) 0.24f else 0.16f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        if (hasActiveRecitedAyahOnPage) {
                                            localRecenterTick++
                                        } else {
                                            onJumpToPlayingAyah()
                                        }
                                    }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VolumeUp,
                                        contentDescription = "الانتقال للآية المقروءة",
                                        tint = Color(0xFFB45309),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = if (hasActiveRecitedAyahOnPage) {
                                            if (isPlaying) "﴿$playingAyah﴾" else "متوقف"
                                        } else {
                                            "انتقال"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF92400E),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Text(
                            text = "الجزء ${pageData.juz} · الحزب ${pageData.hizb}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // شريط ألوان التجويد عند تفعيل مصحف التجويد الملون (يظهر بلطف داخل الطبعة أو عند إظهار الأشرطة)
                if (edition == MushafEdition.TAJWEED_COLORED && controlsVisible) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(
                            Color(0xFFE11D48) to "مدود",
                            Color(0xFF059669) to "غنة / إخفاء / إدغام",
                            Color(0xFF2563EB) to "قلقلة",
                            Color(0xFF64748B) to "لا يُنطق / وصل"
                        ).forEach { (dotColor, label) ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(dotColor)
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // شريط البحث السريع داخل الصفحة يظهر مع الأشرطة فقط في المصحف المبرمج لتبقى القراءة صافية
                if (edition == MushafEdition.MADINAH_DIGITAL && (controlsVisible || digitalSearchQuery.isNotEmpty())) {
                    OutlinedTextField(
                        value = digitalSearchQuery,
                        onValueChange = {
                            digitalSearchQuery = it
                            onUserInteracted()
                        },
                        placeholder = { Text("ابحث داخل هذه الصفحة...", style = MaterialTheme.typography.labelMedium) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        trailingIcon = {
                            if (digitalSearchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        digitalSearchQuery = ""
                                        onUserInteracted()
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "مسح البحث", modifier = Modifier.size(15.dp))
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    )
                }

                HorizontalDivider(
                    color = frameGold.copy(alpha = 0.35f),
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                if (isEditionLoading && pageData.ayahs.isEmpty()) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                // جسم الصفحة حسب الطبعة المختارة
                if (pageData.ayahs.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "صفحة ${pageData.pageNumber} — سورة ${pageData.primarySurahNameAr}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "هذه الصفحة ضمن المصحف الكامل (٦٠٤ صفحة). اضغط لتنزيل المصحف كاملاً ليعمل دائماً بدون إنترنت.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(onClick = onDownloadFullMushaf) {
                            Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تنزيل المصحف كاملاً (٦٠٤ صفحة)")
                        }
                    }
                } else if (edition == MushafEdition.MADINAH_SCANNED && !madinahLines.isNullOrEmpty()) {
                    // مصحف المدينة المنورة (طبعة مجمع الملك فهد): ١٥ سطراً ثابتة تماماً كالمصحف الورقي
                    val hScrollState = rememberScrollState()
                    val lineTopPositions = remember(pageData.pageNumber, zoomScale) {
                        mutableStateMapOf<Int, Int>()
                    }

                    LaunchedEffect(
                        playingSurah,
                        playingAyah,
                        madinahLines,
                        lineTopPositions.size,
                        zoomScale,
                        bringPlayingAyahIntoViewTick,
                        localRecenterTick
                    ) {
                        if (playingSurah != null && playingAyah != null) {
                            val targetLine = madinahLines.firstOrNull { l ->
                                l.kind == MadinahLineKind.WORDS &&
                                    l.words.any { it.surahNumber == playingSurah && it.ayahNumber == playingAyah }
                            }
                            val lineY = targetLine?.let { lineTopPositions[it.lineNumber] }
                            if (lineY != null) {
                                bodyScrollState.animateScrollTo((lineY - 140).coerceAtLeast(0))
                            }
                        }
                    }

                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        val baseWidth = maxWidth
                        val scaledWidth = baseWidth * zoomScale.coerceAtLeast(1f)
                        val fixedLineFontSize = (15.5f * zoomScale.coerceAtLeast(0.9f)).coerceIn(13f, 36f)
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(bodyScrollState)
                                .horizontalScroll(hScrollState),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Column(
                                modifier = Modifier.width(scaledWidth),
                                verticalArrangement = Arrangement.spacedBy(1.5.dp)
                            ) {
                                madinahLines.forEach { line ->
                                    when (line.kind) {
                                        MadinahLineKind.SURAH_HEADER -> {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(frameGold.copy(alpha = 0.14f))
                                                    .border(1.dp, frameGold.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                                    .padding(vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = "❁  سُورَةُ ${line.surahNameAr ?: ""}  ❁",
                                                    fontFamily = effectiveFontFamily,
                                                    fontSize = (fixedLineFontSize * 0.95f).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = primaryColor,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                        MadinahLineKind.BISMILLAH -> {
                                            Text(
                                                text = buildAnnotatedString {
                                                    appendQuranTextWithJalalah(
                                                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                                        jalalahColor = jalalahColor
                                                    )
                                                },
                                                fontFamily = effectiveFontFamily,
                                                fontSize = fixedLineFontSize.sp,
                                                textAlign = TextAlign.Center,
                                                color = onSurface,
                                                maxLines = 1,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                        MadinahLineKind.EMPTY -> {
                                            Spacer(modifier = Modifier.height(10.dp))
                                        }
                                        MadinahLineKind.WORDS -> {
                                            val isCenteredShort = pageData.pageNumber <= 2
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .onGloballyPositioned { coords ->
                                                        lineTopPositions[line.lineNumber] = coords.positionInParent().y.toInt()
                                                    },
                                                horizontalArrangement = if (isCenteredShort) {
                                                    Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                                                } else {
                                                    Arrangement.SpaceBetween
                                                },
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                line.words.forEach { w ->
                                                    val isPlayingWord = playingSurah == w.surahNumber &&
                                                        playingAyah == w.ayahNumber
                                                    val isQuickSelectedWord = selectedAyahKey == (w.surahNumber to w.ayahNumber)
                                                    val isWordBookmarked = (w.surahNumber to w.ayahNumber) in bookmarkedAyahKeys ||
                                                        (savedSurah == w.surahNumber && savedAyah == w.ayahNumber)

                                                    val wordBg = when {
                                                        isPlayingWord -> if (isDarkPalette) Color(0xFF1B4D3E).copy(alpha = 0.45f) else Color(0xFF2E7D32).copy(alpha = 0.22f)
                                                        isQuickSelectedWord -> Color(0xFF059669).copy(alpha = 0.22f)
                                                        isWordBookmarked -> Color(0xFFD97706).copy(alpha = 0.16f)
                                                        else -> Color.Transparent
                                                    }

                                                    Text(
                                                        text = buildAnnotatedString {
                                                            if (w.isAyahEnd) {
                                                                withStyle(
                                                                    SpanStyle(
                                                                        color = if (isPlayingWord) (if (isDarkPalette) Color(0xFF81C784) else Color(0xFF1B5E20)) else frameGold,
                                                                        fontWeight = FontWeight.Bold
                                                                    )
                                                                ) {
                                                                    append(w.text)
                                                                }
                                                            } else {
                                                                appendQuranTextWithJalalah(
                                                                    text = w.text,
                                                                    jalalahColor = jalalahColor
                                                                )
                                                            }
                                                        },
                                                        fontFamily = effectiveFontFamily,
                                                        fontSize = fixedLineFontSize.sp,
                                                        color = onSurface,
                                                        maxLines = 1,
                                                        softWrap = false,
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(4.dp))
                                                            .background(wordBg)
                                                            .pointerInput(w.surahNumber, w.ayahNumber, controlsVisible) {
                                                                detectTapGestures(
                                                                    onTap = {
                                                                        if (!controlsVisible) onRevealControls() else onHideControls()
                                                                    },
                                                                    onDoubleTap = {
                                                                        val matchAyah = pageData.ayahs.firstOrNull {
                                                                            it.surahNumber == w.surahNumber &&
                                                                                it.numberInSurah == w.ayahNumber
                                                                        }
                                                                        if (matchAyah != null) {
                                                                            onSelectAyahForQuickActions(matchAyah)
                                                                        } else {
                                                                            onAyahOptionsRequested()
                                                                        }
                                                                    }
                                                                )
                                                            }
                                                            .padding(horizontal = 1.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val groupedBySurah = remember(pageData) {
                        pageData.ayahs.groupBy { it.surahNumber }
                    }
                    val surahBlockTopMap = remember(pageData.pageNumber, zoomScale) {
                        mutableStateMapOf<Int, Int>()
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(bodyScrollState),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        groupedBySurah.forEach { (surahNum, surahAyahs) ->
                            val firstAyah = surahAyahs.first()
                            val startsAtAyahOne = firstAyah.numberInSurah == 1

                            if (startsAtAyahOne) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(frameGold.copy(alpha = 0.14f))
                                        .border(1.dp, frameGold.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                        .padding(vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "سُورَةُ ${firstAyah.surahNameAr} (${firstAyah.revelationTypeAr})",
                                        fontFamily = effectiveFontFamily,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = primaryColor
                                    )
                                }
                                if (surahNum != 1 && surahNum != 9) {
                                    Text(
                                        text = buildAnnotatedString {
                                            appendQuranTextWithJalalah(
                                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                                jalalahColor = jalalahColor
                                            )
                                        },
                                        fontFamily = effectiveFontFamily,
                                        fontSize = (textSize * 0.92f).coerceIn(15f, 36f).sp,
                                        textAlign = TextAlign.Center,
                                        color = onSurface,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            var activeStartOffset: Int? = null
                            val ayahTextRanges = mutableListOf<Triple<Int, Int, MushafPageAyah>>()
                            val pageAnnotatedText = buildAnnotatedString {
                                surahAyahs.forEach { ayah ->
                                    val ayahRangeStart = length
                                    val cleanText = stripLeadingBismillahGuard(
                                        ayah.surahNumber,
                                        ayah.numberInSurah,
                                        ayah.textUthmani
                                    )
                                    val isCurrentlyRecited = playingSurah == ayah.surahNumber &&
                                        playingAyah == ayah.numberInSurah
                                    val isQuickSelected = selectedAyahKey == (ayah.surahNumber to ayah.numberInSurah)
                                    val isExplicitlyBookmarked = (ayah.surahNumber to ayah.numberInSurah) in bookmarkedAyahKeys
                                    val isBookmarked = isExplicitlyBookmarked || (savedSurah == ayah.surahNumber && savedAyah == ayah.numberInSurah)
                                    val baseStyle = when {
                                        isCurrentlyRecited -> {
                                            activeStartOffset = length
                                            SpanStyle(
                                                background = Color(0xFFF59E0B).copy(alpha = if (isPlaying) 0.36f else 0.24f),
                                                color = onSurface,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        isQuickSelected -> SpanStyle(background = Color(0xFF059669).copy(alpha = 0.22f))
                                        isExplicitlyBookmarked -> SpanStyle(background = Color(0xFFD97706).copy(alpha = 0.18f))
                                        isBookmarked -> SpanStyle(background = primaryColor.copy(alpha = 0.14f))
                                        else -> null
                                    }

                                    when {
                                        edition == MushafEdition.TAJWEED_COLORED && !ayah.textTajweed.isNullOrBlank() -> {
                                            appendTajweedAnnotatedText(
                                                rawTajweed = ayah.textTajweed,
                                                jalalahColor = jalalahColor,
                                                isDark = isDarkPalette,
                                                baseStyle = baseStyle
                                            )
                                        }
                                        edition == MushafEdition.MADINAH_DIGITAL && digitalSearchQuery.isNotBlank() -> {
                                            appendQuranTextWithSearch(
                                                text = cleanText,
                                                query = digitalSearchQuery,
                                                jalalahColor = jalalahColor,
                                                isDark = isDarkPalette,
                                                baseStyle = baseStyle
                                            )
                                        }
                                        else -> {
                                            appendQuranTextWithJalalah(
                                                text = cleanText,
                                                jalalahColor = jalalahColor,
                                                baseStyle = baseStyle
                                            )
                                        }
                                    }

                                    append(" ")
                                    withStyle(
                                        SpanStyle(
                                            color = if (isCurrentlyRecited) Color(0xFFB45309) else frameGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                    ) {
                                        append("﴿${ayah.numberInSurah}﴾")
                                    }
                                    append(" ")
                                    ayahTextRanges.add(Triple(ayahRangeStart, length, ayah))
                                }
                            }

                            var textLayoutResult by remember(pageData.pageNumber, surahNum, edition) {
                                mutableStateOf<TextLayoutResult?>(null)
                            }

                            LaunchedEffect(
                                playingSurah,
                                playingAyah,
                                textLayoutResult,
                                surahBlockTopMap[surahNum],
                                bringPlayingAyahIntoViewTick,
                                localRecenterTick
                            ) {
                                val offset = activeStartOffset
                                val layout = textLayoutResult
                                if (playingSurah == surahNum && playingAyah != null && offset != null && layout != null) {
                                    val blockTop = surahBlockTopMap[surahNum] ?: 0
                                    val clamped = offset.coerceIn(0, (layout.layoutInput.text.length - 1).coerceAtLeast(0))
                                    val boxTop = blockTop + layout.getBoundingBox(clamped).top.toInt()
                                    bodyScrollState.animateScrollTo((boxTop - 140).coerceAtLeast(0))
                                }
                            }

                            Text(
                                text = pageAnnotatedText,
                                fontFamily = effectiveFontFamily,
                                fontSize = textSize.sp,
                                lineHeight = (textSize * lineHeightMultiplier).sp,
                                color = onSurface,
                                textAlign = TextAlign.Justify,
                                onTextLayout = { textLayoutResult = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onGloballyPositioned { coords ->
                                        surahBlockTopMap[surahNum] = coords.positionInParent().y.toInt()
                                    }
                                    .pointerInput(pageData.pageNumber, surahNum, ayahTextRanges.size, edition, controlsVisible) {
                                        detectTapGestures(
                                            onTap = {
                                                if (!controlsVisible) {
                                                    onRevealControls()
                                                } else {
                                                    onHideControls()
                                                }
                                            },
                                            onDoubleTap = { tapOffset ->
                                                val layout = textLayoutResult
                                                if (layout != null && ayahTextRanges.isNotEmpty()) {
                                                    val charIndex = layout.getOffsetForPosition(tapOffset)
                                                    val tappedAyah = ayahTextRanges.firstOrNull { (start, end, _) ->
                                                        charIndex in start until end
                                                    }?.third
                                                    if (tappedAyah != null) {
                                                        onSelectAyahForQuickActions(tappedAyah)
                                                        return@detectTapGestures
                                                    }
                                                }
                                                onAyahOptionsRequested()
                                            }
                                        )
                                    }
                            )
                        }
                    }
                }

                HorizontalDivider(
                    color = frameGold.copy(alpha = 0.35f),
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                )

                // تذييل الصفحة: رقم الصفحة دائماً، وأزرار التفسير والحفظ تظهر مع الأشرطة فقط
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                ) {
                    if (controlsVisible) {
                        TextButton(
                            onClick = onAyahOptionsRequested,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                            modifier = Modifier.align(Alignment.CenterStart)
                        ) {
                            Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("التفسير والحفظ", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Text(
                        text = "﴿ ${pageData.pageNumber} ﴾",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = frameGold,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    if (controlsVisible) {
                        TextButton(
                            onClick = onTogglePageBookmark,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                            modifier = Modifier.align(Alignment.CenterEnd)
                        ) {
                            Icon(
                                imageVector = if (isPageBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = null,
                                tint = if (isPageBookmarked) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (isPageBookmarked) "مُعلّمة" else "حفظ علامة",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isPageBookmarked) Color(0xFFB45309) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
