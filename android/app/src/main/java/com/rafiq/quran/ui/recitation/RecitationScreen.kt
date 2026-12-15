package com.rafiq.quran.ui.recitation

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafiq.quran.data.model.MadinahLineKind
import com.rafiq.quran.data.model.MadinahPageLine
import com.rafiq.quran.domain.recitation.AyahComparisonResult
import com.rafiq.quran.domain.recitation.LiveRecitationProgress
import com.rafiq.quran.domain.recitation.RecitationSessionSummary
import com.rafiq.quran.domain.recitation.WordMatchStatus
import com.rafiq.quran.ui.theme.LocalMushafTypography

private fun toArabicDigits(value: Int): String =
    value.toString().map { ch ->
        if (ch in '0'..'9') ('٠' + (ch - '0')) else ch
    }.joinToString("")

@Composable
fun RecitationScreen(
    viewModel: RecitationViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val mushafTypography = LocalMushafTypography.current
    var showTypingPanel by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.setMicPermissionGranted(granted)
        if (granted) {
            viewModel.startVoiceRecitation()
        }
    }

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        viewModel.setMicPermissionGranted(granted)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // الترويسة + تبديل طريقة العرض (صفحة المصحف الغيبي / التحليل التفصيلي)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "التسميع والمراجعة",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "اختر صفحة أو سورة أو نطاق آيات، وتظهر الكلمات فور نطقها مع بقاء أرقام الآيات",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = viewModel::resetSession) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "إعادة التسميع",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // بطاقة اختيار النطاق: صفحة المصحف / سورة كاملة / نطاق آيات (من - إلى) + تبديل طريقة العرض
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                        RoundedCornerShape(14.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // شريط طريقة العرض: مصحف غيبي vs تحليل تفصيلي
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RecitationViewMode.entries.forEach { vMode ->
                            FilterChip(
                                selected = state.recitationViewMode == vMode,
                                onClick = { viewModel.setRecitationViewMode(vMode) },
                                label = { Text(vMode.titleAr, maxLines = 1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // شريط اختيار الهدف: صفحة / سورة كاملة / نطاق آيات
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RecitationTargetMode.entries.forEach { mode ->
                            FilterChip(
                                selected = state.targetMode == mode,
                                onClick = { viewModel.selectTargetMode(mode) },
                                label = { Text(mode.titleAr) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    var showSurahDropdown by remember { mutableStateOf(false) }
                    var showStartAyahDropdown by remember { mutableStateOf(false) }
                    var showEndAyahDropdown by remember { mutableStateOf(false) }
                    var pageInputText by remember(state.selectedPage) {
                        mutableStateOf(state.selectedPage.toString())
                    }

                    // اختيار السورة (متاح دائماً لسهولة القفز لأي سورة أو لتحديد الآيات)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { showSurahDropdown = true }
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
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MenuBook,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "${toArabicDigits(state.selectedSurahNumber)}. سورة ${state.selectedSurahNameAr} (${toArabicDigits(state.selectedSurahAyahCount)} آية)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDropDown,
                                    contentDescription = "فتح قائمة السور",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showSurahDropdown,
                            onDismissRequest = { showSurahDropdown = false },
                            modifier = Modifier
                                .fillMaxWidth(0.86f)
                                .heightIn(max = 360.dp)
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                OutlinedTextField(
                                    value = state.surahSearchQuery,
                                    onValueChange = viewModel::setSurahSearchQuery,
                                    placeholder = { Text("ابحث عن السورة بالاسم أو الرقم...") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                            state.surahDirectory.forEach { surah ->
                                val isSelected = surah.number == state.selectedSurahNumber
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "${surah.number}. سورة ${surah.nameAr} (${surah.ayahCount} آية · صـ ${surah.startPage})",
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    trailingIcon = if (isSelected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    } else null,
                                    onClick = {
                                        viewModel.selectSurah(surah.number)
                                        showSurahDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    when (state.targetMode) {
                        RecitationTargetMode.PAGE -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconButton(
                                    onClick = viewModel::nextPage,
                                    enabled = state.selectedPage < 604
                                ) {
                                    Icon(Icons.Rounded.ChevronRight, contentDescription = "الصفحة التالية")
                                }

                                OutlinedTextField(
                                    value = pageInputText,
                                    onValueChange = { raw ->
                                        val digits = raw.filter { it.isDigit() }.take(3)
                                        pageInputText = digits
                                        digits.toIntOrNull()?.let { p ->
                                            if (p in 1..604) viewModel.selectPage(p)
                                        }
                                    },
                                    label = { Text("رقم الصفحة (١–٦٠٤)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )

                                IconButton(
                                    onClick = viewModel::prevPage,
                                    enabled = state.selectedPage > 1
                                ) {
                                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "الصفحة السابقة")
                                }
                            }
                        }

                        RecitationTargetMode.SURAH,
                        RecitationTargetMode.RANGE -> {
                            // تحديد نطاق الآيات: من الآية ... إلى الآية ...
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .border(
                                                1.dp,
                                                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                                RoundedCornerShape(10.dp)
                                            )
                                            .clickable { showStartAyahDropdown = true }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "من الآية: ${toArabicDigits(state.startAyah)}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.ArrowDropDown,
                                                contentDescription = "من الآية",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    DropdownMenu(
                                        expanded = showStartAyahDropdown,
                                        onDismissRequest = { showStartAyahDropdown = false },
                                        modifier = Modifier.heightIn(max = 280.dp)
                                    ) {
                                        (1..state.selectedSurahAyahCount.coerceAtLeast(1)).forEach { ayahNum ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = "الآية ${toArabicDigits(ayahNum)}",
                                                        fontWeight = if (ayahNum == state.startAyah) FontWeight.Bold else FontWeight.Normal,
                                                        color = if (ayahNum == state.startAyah) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                    )
                                                },
                                                onClick = {
                                                    val newEnd = state.endAyah.coerceAtLeast(ayahNum)
                                                    viewModel.updateAyahRange(ayahNum, newEnd)
                                                    showStartAyahDropdown = false
                                                }
                                            )
                                        }
                                    }
                                }

                                Box(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .border(
                                                1.dp,
                                                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                                RoundedCornerShape(10.dp)
                                            )
                                            .clickable { showEndAyahDropdown = true }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "إلى الآية: ${toArabicDigits(state.endAyah)}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.ArrowDropDown,
                                                contentDescription = "إلى الآية",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    DropdownMenu(
                                        expanded = showEndAyahDropdown,
                                        onDismissRequest = { showEndAyahDropdown = false },
                                        modifier = Modifier.heightIn(max = 280.dp)
                                    ) {
                                        (state.startAyah..state.selectedSurahAyahCount.coerceAtLeast(state.startAyah)).forEach { ayahNum ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = "الآية ${toArabicDigits(ayahNum)}",
                                                        fontWeight = if (ayahNum == state.endAyah) FontWeight.Bold else FontWeight.Normal,
                                                        color = if (ayahNum == state.endAyah) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                    )
                                                },
                                                onClick = {
                                                    viewModel.updateAyahRange(state.startAyah, ayahNum)
                                                    showEndAyahDropdown = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            if (state.startAyah > 1 || state.endAyah < state.selectedSurahAyahCount) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "المحدد: من آية ${toArabicDigits(state.startAyah)} إلى ${toArabicDigits(state.endAyah)} (${toArabicDigits(state.targetAyahs.size)} آية)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    TextButton(
                                        onClick = { viewModel.updateAyahRange(1, state.selectedSurahAyahCount) },
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                    ) {
                                        Text("السورة كاملة", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (state.isLoadingTarget) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            }
                            Text(
                                text = when (state.targetMode) {
                                    RecitationTargetMode.PAGE -> "صفحة ${toArabicDigits(state.selectedPage)} · ${toArabicDigits(state.targetAyahs.size)} آية"
                                    RecitationTargetMode.SURAH -> "سورة ${state.selectedSurahNameAr} · ${toArabicDigits(state.targetAyahs.size)} آية"
                                    RecitationTargetMode.RANGE -> "سورة ${state.selectedSurahNameAr} (${toArabicDigits(state.startAyah)}–${toArabicDigits(state.endAyah)})"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        TextButton(onClick = viewModel::toggleHideOriginalText) {
                            Icon(
                                imageVector = if (state.hideOriginalText) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (state.hideOriginalText) "إظهار الآيات" else "إخفاء للاختبار")
                        }
                    }

                    state.targetErrorMessage?.let { err ->
                        Text(
                            text = err,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        // منطقة التسميع الرئيسية:
        // إما وضع "صفحة المصحف" الغيبي (الكلمات مخفية وأرقام الآيات ظاهرة، وتظهر كل كلمة فور نطقها)
        // أو وضع "التحليل التفصيلي"
        if (state.recitationViewMode == RecitationViewMode.MUSHAF_PAGE) {
            item {
                MushafRecitationPageCard(
                    state = state,
                    fontFamily = mushafTypography.fontFamily,
                    onToggleAyahHint = viewModel::toggleAyahHint
                )
            }

            // شريط الميكروفون والتحكم المباشر أسفل صفحة المصحف
            item {
                MushafVoiceControlsCard(
                    state = state,
                    showTypingPanel = showTypingPanel,
                    onToggleTypingPanel = { showTypingPanel = !showTypingPanel },
                    onStartVoiceOrRequestPermission = {
                        if (state.hasMicPermission) {
                            viewModel.startVoiceRecitation()
                        } else {
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    onStopVoice = viewModel::stopVoiceRecitation,
                    onRevealNextAyah = viewModel::revealNextAyah,
                    onTranscriptInputChange = viewModel::updateTranscriptInput,
                    onEvaluate = viewModel::evaluateRecitation,
                    onReset = viewModel::resetSession
                )
            }
        } else {
            if (!state.hideOriginalText && state.targetAyahs.isNotEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.targetAyahs.forEach { (surahName, ayah) ->
                                Text(
                                    text = "${ayah.textUthmani} ﴿${toArabicDigits(ayah.numberInSurah)}﴾",
                                    fontFamily = mushafTypography.fontFamily,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "سورة $surahName · آية ${toArabicDigits(ayah.numberInSurah)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item {
                TarteelView(
                    targetLabel = when (state.targetMode) {
                        RecitationTargetMode.PAGE -> "صفحة ${toArabicDigits(state.selectedPage)}"
                        RecitationTargetMode.SURAH -> "سورة ${state.selectedSurahNameAr}"
                        RecitationTargetMode.RANGE -> "سورة ${state.selectedSurahNameAr} (${toArabicDigits(state.startAyah)}–${toArabicDigits(state.endAyah)})"
                    },
                    progress = state.liveProgress,
                    inputMode = state.inputMode,
                    speechState = state.speechState,
                    transcriptInput = state.transcriptInput,
                    liveCombinedTranscript = state.liveCombinedTranscript,
                    hasMicPermission = state.hasMicPermission,
                    fontFamily = mushafTypography.fontFamily,
                    onSelectInputMode = viewModel::selectInputMode,
                    onStartVoiceOrRequestPermission = {
                        if (state.hasMicPermission) {
                            viewModel.startVoiceRecitation()
                        } else {
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    onStopVoice = viewModel::stopVoiceRecitation,
                    onTranscriptInputChange = viewModel::updateTranscriptInput,
                    onEvaluate = viewModel::evaluateRecitation,
                    onReset = viewModel::resetSession
                )
            }
        }

        // بطاقة الملخص النهائي ونتائج المقارنة كلمة بكلمة
        state.summary?.let { summary ->
            item {
                SessionSummaryCard(summary = summary)
            }

            items(summary.ayahResults, key = { "${it.surahNameAr}_${it.ayahNumber}" }) { result ->
                AyahDiffCard(
                    result = result,
                    fontFamily = mushafTypography.fontFamily
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MushafRecitationPageCard(
    state: RecitationUiState,
    fontFamily: FontFamily,
    onToggleAyahHint: (String) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.45f
    val parchmentBg = if (isDark) Color(0xFF131B1E) else Color(0xFFFAF7EE)
    val inkColor = if (isDark) Color(0xFFEAE6D9) else Color(0xFF1D242B)
    val goldColor = if (isDark) Color(0xFFD8B761) else Color(0xFF8F6B29)
    val emeraldColor = if (isDark) Color(0xFF34D399) else Color(0xFF0F766E)
    val progress = state.liveProgress
    val revealedCount = progress?.revealedCount ?: 0

    // حدود الكلمات لكل آية في الجلسة لتحديد حالة إتمام كل آية
    val ayahWordEndMap = remember(state.targetAyahs) {
        var cursor = 0
        state.targetAyahs.associate { (surahName, ayah) ->
            val words = ayah.textUthmani.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            cursor += words.size
            "${surahName}_${ayah.numberInSurah}" to cursor
        }
    }

    val headerLabel = when (state.targetMode) {
        RecitationTargetMode.PAGE -> "صفحة ${toArabicDigits(state.selectedPage)}"
        RecitationTargetMode.SURAH -> "سورة ${state.selectedSurahNameAr}"
        RecitationTargetMode.RANGE -> "آيات ${toArabicDigits(state.startAyah)}–${toArabicDigits(state.endAyah)}"
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = parchmentBg,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, goldColor.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // ترويسة صفحة المصحف
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(goldColor.copy(alpha = 0.12f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "سورة ${state.selectedSurahNameAr}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = goldColor
                )
                Text(
                    text = headerLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = inkColor
                )
                Text(
                    text = "اضغط رقم الآية لكشفها",
                    style = MaterialTheme.typography.labelSmall,
                    color = goldColor.copy(alpha = 0.9f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (state.targetMode == RecitationTargetMode.PAGE && !state.madinahLines.isNullOrEmpty()) {
                    var runningWordIndex = 0
                    val isShortPage = state.selectedPage <= 2
                    state.madinahLines.forEach { line: MadinahPageLine ->
                        when (line.kind) {
                            MadinahLineKind.SURAH_HEADER -> {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(goldColor.copy(alpha = 0.16f))
                                        .border(1.dp, goldColor.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                        .padding(vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "❁  سُورَةُ ${line.surahNameAr ?: ""}  ❁",
                                        fontFamily = fontFamily,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = emeraldColor
                                    )
                                }
                            }

                            MadinahLineKind.BISMILLAH -> {
                                Text(
                                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                    fontFamily = fontFamily,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = inkColor,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp)
                                )
                            }

                            MadinahLineKind.EMPTY -> {
                                Spacer(modifier = Modifier.height(10.dp))
                            }

                            MadinahLineKind.WORDS -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (isShortPage) {
                                        Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                                    } else {
                                        Arrangement.SpaceBetween
                                    },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    line.words.forEach { word ->
                                        val ayahKey = "${word.surahNumber}_${word.ayahNumber}"
                                        if (word.isAyahEnd) {
                                            val isCompleted = runningWordIndex > 0 && revealedCount >= runningWordIndex
                                            val isHinted = ayahKey in state.hintedAyahKeys
                                            Surface(
                                                shape = CircleShape,
                                                color = when {
                                                    isCompleted -> emeraldColor.copy(alpha = 0.18f)
                                                    isHinted -> goldColor.copy(alpha = 0.25f)
                                                    else -> goldColor.copy(alpha = 0.10f)
                                                },
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .clickable { onToggleAyahHint(ayahKey) }
                                            ) {
                                                Text(
                                                    text = "﴿${toArabicDigits(word.ayahNumber)}﴾",
                                                    fontFamily = fontFamily,
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isCompleted) emeraldColor else goldColor,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        } else {
                                            val wordIdx = runningWordIndex++
                                            val liveToken = progress?.liveWords?.getOrNull(wordIdx)
                                            val isMismatched = liveToken?.status == WordMatchStatus.MISMATCHED
                                            val isRevealed = wordIdx < revealedCount ||
                                                ayahKey in state.hintedAyahKeys ||
                                                !state.hideOriginalText
                                            val isNextTarget = wordIdx == revealedCount && state.speechState.isListening

                                            Text(
                                                text = word.text,
                                                fontFamily = fontFamily,
                                                fontSize = 15.sp,
                                                maxLines = 1,
                                                softWrap = false,
                                                color = when {
                                                    isMismatched -> Color(0xFFDC2626)
                                                    isRevealed -> inkColor
                                                    else -> Color.Transparent
                                                },
                                                textDecoration = if (isMismatched) TextDecoration.Underline else TextDecoration.None,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(
                                                        when {
                                                            isMismatched -> Color(0xFFFEE2E2).copy(alpha = 0.55f)
                                                            isNextTarget -> emeraldColor.copy(alpha = 0.16f)
                                                            else -> Color.Transparent
                                                        }
                                                    )
                                                    .padding(horizontal = 1.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // وضع السورة الكاملة أو نطاق الآيات المحدد (من الآية ... إلى الآية ...)
                    if (state.targetAyahs.isNotEmpty()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(goldColor.copy(alpha = 0.14f))
                                .border(1.dp, goldColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(vertical = 5.dp, horizontal = 10.dp)
                        ) {
                            Text(
                                text = "❁  سُورَةُ ${state.selectedSurahNameAr} · $headerLabel  ❁",
                                fontFamily = fontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = emeraldColor
                            )
                        }
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        var runningWordIdx = 0
                        state.targetAyahs.forEach { (surahName, ayah) ->
                            val ayahKey = "${state.selectedSurahNumber}_${ayah.numberInSurah}"
                            val words = ayah.textUthmani.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
                            words.forEach { w ->
                                val idx = runningWordIdx++
                                val liveToken = progress?.liveWords?.getOrNull(idx)
                                val isMismatched = liveToken?.status == WordMatchStatus.MISMATCHED
                                val isRevealed = idx < revealedCount ||
                                    ayahKey in state.hintedAyahKeys ||
                                    !state.hideOriginalText
                                val isNextTarget = idx == revealedCount && state.speechState.isListening

                                Text(
                                    text = w,
                                    fontFamily = fontFamily,
                                    fontSize = 18.sp,
                                    color = when {
                                        isMismatched -> Color(0xFFDC2626)
                                        isRevealed -> inkColor
                                        else -> Color.Transparent
                                    },
                                    textDecoration = if (isMismatched) TextDecoration.Underline else TextDecoration.None,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            when {
                                                isMismatched -> Color(0xFFFEE2E2).copy(alpha = 0.55f)
                                                isNextTarget -> emeraldColor.copy(alpha = 0.18f)
                                                else -> Color.Transparent
                                            }
                                        )
                                        .padding(horizontal = 2.dp)
                                )
                            }

                            val endOffset = ayahWordEndMap["${surahName}_${ayah.numberInSurah}"]
                            val isCompleted = endOffset != null && revealedCount >= endOffset
                            val isHinted = ayahKey in state.hintedAyahKeys
                            Surface(
                                shape = CircleShape,
                                color = when {
                                    isCompleted -> emeraldColor.copy(alpha = 0.2f)
                                    isHinted -> goldColor.copy(alpha = 0.25f)
                                    else -> goldColor.copy(alpha = 0.10f)
                                },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onToggleAyahHint(ayahKey) }
                            ) {
                                Text(
                                    text = "﴿${toArabicDigits(ayah.numberInSurah)}﴾",
                                    fontFamily = fontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCompleted) emeraldColor else goldColor,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }

            // شريط إحصائية التسميع أسفل الصفحة
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(goldColor.copy(alpha = 0.10f))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val totalWords = progress?.totalExpectedWords ?: 0
                Text(
                    text = "تم تسميع: ${toArabicDigits(revealedCount)} / ${toArabicDigits(totalWords)} كلمة",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = emeraldColor
                )
                if ((progress?.errorCount ?: 0) > 0) {
                    Text(
                        text = "${toArabicDigits(progress?.errorCount ?: 0)} أخطاء",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFDC2626)
                    )
                } else if (progress?.isCompleted == true) {
                    Text(
                        text = "✓ اكتمل التسميع",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = emeraldColor
                    )
                }
            }
        }
    }
}

@Composable
private fun MushafVoiceControlsCard(
    state: RecitationUiState,
    showTypingPanel: Boolean,
    onToggleTypingPanel: () -> Unit,
    onStartVoiceOrRequestPermission: () -> Unit,
    onStopVoice: () -> Unit,
    onRevealNextAyah: () -> Unit,
    onTranscriptInputChange: (String) -> Unit,
    onEvaluate: () -> Unit,
    onReset: () -> Unit
) {
    val isListening = state.speechState.isListening
    val animatedRms by animateFloatAsState(
        targetValue = if (isListening) (state.speechState.rmsDb / 12f).coerceIn(0.1f, 1f) else 0f,
        animationSpec = tween(durationMillis = 100),
        label = "mushaf_mic_rms"
    )
    val micBgColor by animateColorAsState(
        targetValue = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        label = "mic_btn_color"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                RoundedCornerShape(16.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isListening) {
                LinearProgressIndicator(
                    progress = { animatedRms },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            state.speechState.errorMessage?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }

            if (showTypingPanel) {
                OutlinedTextField(
                    value = state.transcriptInput,
                    onValueChange = onTranscriptInputChange,
                    label = { Text("اكتب التلاوة هنا كلمة بكلمة للمقارنة") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onRevealNextAyah,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Rounded.HelpOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("كشف آية", style = MaterialTheme.typography.labelMedium)
                }

                Button(
                    onClick = {
                        if (isListening) onStopVoice() else onStartVoiceOrRequestPermission()
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = micBgColor),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isListening) "إيقاف التسميع" else "ابدأ التسميع",
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onToggleTypingPanel,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Rounded.Keyboard, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onEvaluate,
                    enabled = state.liveCombinedTranscript.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تقييم وعرض الملخص")
                }
                OutlinedButton(onClick = onReset) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("إعادة")
                }
            }
        }
    }
}

@Composable
private fun SessionSummaryCard(summary: RecitationSessionSummary) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ملخص التسميع",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "نسبة التطابق: ${summary.accuracyPercent}%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "كلمات مطابقة: ${summary.matchedWords} من ${summary.totalExpectedWords} · غير مطابقة: ${summary.mismatchedWords} · ناقصة: ${summary.missingWords} · زائدة: ${summary.extraWords}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun AyahDiffCard(
    result: AyahComparisonResult,
    fontFamily: FontFamily
) {
    val diffAnnotated = remember(result.wordDiffs) {
        buildAyahDiffAnnotatedString(result.wordDiffs)
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (result.isFullyMatched) {
                    Color(0xFF16A34A).copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                },
                RoundedCornerShape(12.dp)
            )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "سورة ${result.surahNameAr} · الآية ${result.ayahNumber}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (result.isFullyMatched) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Rounded.ErrorOutline
                        },
                        contentDescription = null,
                        tint = if (result.isFullyMatched) Color(0xFF16A34A) else MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (result.isFullyMatched) "مطابقة تامة" else "تحتاج مراجعة",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (result.isFullyMatched) Color(0xFF16A34A) else MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = diffAnnotated,
                fontFamily = fontFamily,
                fontSize = 18.sp,
                lineHeight = 32.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
