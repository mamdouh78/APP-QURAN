package com.rafiq.quran.ui.recitation

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafiq.quran.domain.recitation.AyahComparisonResult
import com.rafiq.quran.domain.recitation.RecitationSessionSummary
import com.rafiq.quran.ui.theme.LocalMushafTypography

@Composable
fun RecitationScreen(
    viewModel: RecitationViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val mushafTypography = LocalMushafTypography.current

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
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "تسميع القرآن الكريم",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "النص الأصلي مخفي أثناء التسميع، وتُكتب الكلمات لحظياً مع تلوين أي خطأ بالأحمر وتوضيح الصواب",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // اختيار أي سورة من ١١٤ سورة أو نطاق آيات أو صفحة
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                        RoundedCornerShape(14.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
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

                    when (state.targetMode) {
                        RecitationTargetMode.SURAH,
                        RecitationTargetMode.RANGE -> {
                            Text(
                                text = "اختر السورة (قائمة منسدلة — ١١٤ سورة)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))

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
                                            .padding(horizontal = 12.dp, vertical = 12.dp),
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
                                                text = "${state.selectedSurahNumber}. سورة ${state.selectedSurahNameAr} (${state.selectedSurahAyahCount} آية)",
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
                                        .heightIn(max = 380.dp)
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
                                                    text = "${surah.number}. سورة ${surah.nameAr} (${surah.ayahCount} آية)",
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

                            Spacer(modifier = Modifier.height(10.dp))

                            // اختيار نطاق الآيات (من الآية كذا إلى الآية كذا) بقوائم منسدلة + أزرار سريعة
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // من الآية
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
                                                text = "من الآية: ${state.startAyah}",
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
                                                        text = "الآية $ayahNum",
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

                                // إلى الآية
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
                                                text = "إلى الآية: ${state.endAyah}",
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
                                                        text = "الآية $ayahNum",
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
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "النطاق المختار: من الآية ${state.startAyah} إلى ${state.endAyah}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    TextButton(
                                        onClick = { viewModel.updateAyahRange(1, state.selectedSurahAyahCount) },
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                    ) {
                                        Text("تحديد السورة كاملة", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }

                        RecitationTargetMode.PAGE -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                state.availablePages.forEach { page ->
                                    FilterChip(
                                        selected = page == state.selectedPage,
                                        onClick = { viewModel.selectPage(page) },
                                        label = { Text("صفحة $page") }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (state.isLoadingTarget) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            }
                            Text(
                                text = if (state.targetMode == RecitationTargetMode.PAGE) {
                                    "صفحة ${state.selectedPage} · ${state.targetAyahs.size} آية"
                                } else {
                                    "سورة ${state.selectedSurahNameAr} · ${state.targetAyahs.size} آية"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = viewModel::toggleHideOriginalText) {
                            Icon(
                                imageVector = if (state.hideOriginalText) {
                                    Icons.Rounded.Visibility
                                } else {
                                    Icons.Rounded.VisibilityOff
                                },
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (state.hideOriginalText) "إظهار النص الأصلي" else "إخفاء النص للاختبار")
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

        // معاينة الآيات المستهدفة فقط إذا طلب المستخدم إظهارها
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
                                text = "${ayah.textUthmani} ﴿${ayah.numberInSurah}﴾",
                                fontFamily = mushafTypography.fontFamily,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "سورة $surahName · آية ${ayah.numberInSurah}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // مكون TarteelView المباشر كلمة بكلمة عبر SpeechRecognizer و AnnotatedString
        item {
            TarteelView(
                targetLabel = if (state.targetMode == RecitationTargetMode.PAGE) {
                    "صفحة ${state.selectedPage}"
                } else {
                    "سورة ${state.selectedSurahNameAr}"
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

@Composable
private fun RangeStepper(
    label: String,
    value: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        IconButton(onClick = onDecrement) {
            Icon(Icons.Rounded.Remove, contentDescription = "إنقاص")
        }
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        IconButton(onClick = onIncrement) {
            Icon(Icons.Rounded.Add, contentDescription = "زيادة")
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
