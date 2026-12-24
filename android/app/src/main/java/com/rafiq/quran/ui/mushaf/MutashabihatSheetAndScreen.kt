package com.rafiq.quran.ui.mushaf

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafiq.quran.data.model.MushafPageAyah
import com.rafiq.quran.data.model.MutashabihGroup
import com.rafiq.quran.data.model.MutashabihatCatalog
import com.rafiq.quran.ui.theme.LocalHomePalette
import com.rafiq.quran.ui.theme.LocalMushafTypography

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MutashabihatAyahModalSheet(
    ayah: MushafPageAyah,
    onDismiss: () -> Unit,
    onNavigateToPage: (Int) -> Unit,
    onOpenAllMutashabihat: () -> Unit = {}
) {
    val mushafTypography = LocalMushafTypography.current
    val homePalette = LocalHomePalette.current
    val groups = remember(ayah.surahNumber, ayah.numberInSurah) {
        MutashabihatCatalog.findGroupsForAyah(ayah.surahNumber, ayah.numberInSurah)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "متشابهات الآية ${ayah.numberInSurah} · سورة ${ayah.surahNameAr}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "الضبط اللفظي والآيات المتناظرة في المصحف الشريف",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق")
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, homePalette.goldBorder, RoundedCornerShape(14.dp))
            ) {
                Text(
                    text = "${ayah.textUthmani} ﴿${ayah.numberInSurah}﴾",
                    fontFamily = mushafTypography.fontFamily,
                    fontSize = 18.sp,
                    lineHeight = 32.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(14.dp)
                )
            }

            if (groups.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = "لا توجد متشابهات مسجلة لهذه الآية في الفهرس المختصر",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "يمكنك استعراض دليل متشابهات القرآن الكريم الكامل للبحث في المواضع المتشابهة وضوابطها.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onOpenAllMutashabihat()
                            }
                        ) {
                            Text("فتح دليل المتشابهات الكامل")
                        }
                    }
                }
            } else {
                groups.forEach { group ->
                    MutashabihGroupCard(
                        group = group,
                        highlightedAyahKey = ayah.surahNumber to ayah.numberInSurah,
                        onOpenPage = { targetPage ->
                            onDismiss()
                            onNavigateToPage(targetPage)
                        }
                    )
                }
            }

            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("إغلاق")
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
fun MutashabihatExplorerScreen(
    onOpenMushafPage: (Int) -> Unit
) {
    val homePalette = LocalHomePalette.current
    var isQuizMode by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("الكل") }

    val filteredGroups = remember(searchQuery, selectedCategory) {
        val q = normalizeArabicForMutashabihatSearch(searchQuery)
        MutashabihatCatalog.groups.filter { group ->
            val catMatch = selectedCategory == "الكل" || group.categoryAr == selectedCategory
            val queryMatch = q.isBlank() ||
                normalizeArabicForMutashabihatSearch(group.titleAr).contains(q) ||
                normalizeArabicForMutashabihatSearch(group.hintAr).contains(q) ||
                normalizeArabicForMutashabihatSearch(group.categoryAr).contains(q) ||
                group.verses.any { v ->
                    normalizeArabicForMutashabihatSearch(v.surahNameAr).contains(q) ||
                        normalizeArabicForMutashabihatSearch(v.textUthmani).contains(q) ||
                        v.ayahNumber.toString() == q
                }
            catMatch && queryMatch
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, homePalette.goldBorder, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "متشابهات القرآن الكريم",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${MutashabihatCatalog.groups.size} موضوعاً",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = "مقارنة الآيات المتشابهة بالرسم العثماني وضوابط التفريق بينها على منهج أهل السنة والأزهر الشريف",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !isQuizMode,
                    onClick = { isQuizMode = false },
                    label = { Text("الدليل والمقارنة", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = isQuizMode,
                    onClick = { isQuizMode = true },
                    label = { Text("اختبار الحفظ السريع", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (isQuizMode) {
            item {
                MutashabihatQuickQuizSection(onOpenPage = onOpenMushafPage)
            }
        } else {
            item {
                OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("ابحث باسم السورة، رقم الآية، أو لفظة متشابهة...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                shape = RoundedCornerShape(14.dp)
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MutashabihatCatalog.categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, maxLines = 1) }
                    )
                }
            }
        }

        if (filteredGroups.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, homePalette.goldBorder, RoundedCornerShape(16.dp))
                ) {
                    Text(
                        text = "لا توجد نتائج مطابقة لبحثك حالياً.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            }
        } else {
            items(filteredGroups, key = { it.id }) { group ->
                MutashabihGroupCard(
                    group = group,
                    highlightedAyahKey = null,
                    onOpenPage = onOpenMushafPage
                )
            }
        }
    }
}

@Composable
private fun MutashabihGroupCard(
    group: MutashabihGroup,
    highlightedAyahKey: Pair<Int, Int>?,
    onOpenPage: (Int) -> Unit
) {
    val homePalette = LocalHomePalette.current
    val mushafTypography = LocalMushafTypography.current

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, homePalette.goldBorder, RoundedCornerShape(16.dp))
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
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = group.categoryAr,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = "${group.verses.size} مواضع",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = group.titleAr,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFD97706).copy(alpha = 0.08f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFD97706).copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            ) {
                Text(
                    text = "ضابط الحفظ: ${group.hintAr}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(10.dp)
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

            group.verses.forEach { verse ->
                val isCurrentAyah = highlightedAyahKey != null &&
                    highlightedAyahKey.first == verse.surahNumber &&
                    highlightedAyahKey.second == verse.ayahNumber

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isCurrentAyah) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                            width = if (isCurrentAyah) 1.5.dp else 1.dp,
                            color = if (isCurrentAyah) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                            },
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onOpenPage(verse.page) }
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "سورة ${verse.surahNameAr} · آية ${verse.ayahNumber} · ص ${verse.page}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = if (isCurrentAyah) "الموضع الحالي" else "فتح في المصحف",
                                    style = MaterialTheme.typography.labelSmall,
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
                        }

                        Text(
                            text = "${verse.textUthmani} ﴿${verse.ayahNumber}﴾",
                            fontFamily = mushafTypography.fontFamily,
                            fontSize = 16.sp,
                            lineHeight = 28.sp,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        }
    }
}

private fun normalizeArabicForMutashabihatSearch(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input.trim()) {
        when {
            ch in '\u0610'..'\u061A' ||
                ch in '\u064B'..'\u065F' ||
                ch == '\u0670' ||
                ch in '\u06D6'..'\u06ED' ||
                ch == '\u0640' -> Unit
            ch == '\u0671' || ch == 'أ' || ch == 'إ' || ch == 'آ' -> sb.append('ا')
            ch == 'ى' -> sb.append('ي')
            ch == 'ة' -> sb.append('ه')
            else -> sb.append(ch.lowercaseChar())
        }
    }
    return sb.toString()
}

@Composable
private fun MutashabihatQuickQuizSection(
    onOpenPage: (Int) -> Unit
) {
    val homePalette = LocalHomePalette.current
    val mushafTypography = LocalMushafTypography.current
    val allGroups = remember { MutashabihatCatalog.groups.filter { it.verses.size >= 2 } }
    val allSurahNames = remember { allGroups.flatMap { g -> g.verses.map { it.surahNameAr } }.distinct() }

    var roundSeed by remember { mutableStateOf(0) }
    var selectedAnswer by remember(roundSeed) { mutableStateOf<String?>(null) }
    var correctCount by remember { mutableStateOf(0) }
    var answeredCount by remember { mutableStateOf(0) }

    val question = remember(roundSeed) {
        val group = allGroups.randomOrNull() ?: MutashabihatCatalog.groups.first()
        val target = group.verses.random()
        val distractors = allSurahNames.filter { it != target.surahNameAr }.shuffled().take(3)
        Triple(group, target, (listOf(target.surahNameAr) + distractors).shuffled())
    }
    val (group, targetVerse, options) = question
    val isAnswered = selectedAnswer != null
    val isCorrect = selectedAnswer == targetVerse.surahNameAr

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, homePalette.goldBorder, RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "اختبار تمييز السور والمتشابهات",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "النتيجة: $correctCount / $answeredCount",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = homePalette.goldAccent
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, homePalette.goldBorder, RoundedCornerShape(14.dp))
            ) {
                Text(
                    text = "﴿${targetVerse.textUthmani}﴾",
                    fontFamily = mushafTypography.fontFamily,
                    fontSize = 18.sp,
                    lineHeight = 32.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Text(
                text = "في أي سورة ورد هذا الموضع؟",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )

            options.forEach { surahOption ->
                val isSelected = selectedAnswer == surahOption
                val isOptionCorrect = surahOption == targetVerse.surahNameAr
                val borderColor = when {
                    !isAnswered -> homePalette.goldBorder
                    isOptionCorrect -> Color(0xFF10B981)
                    isSelected -> Color(0xFFEF4444)
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                }
                val bgColor = when {
                    !isAnswered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    isOptionCorrect -> Color(0xFF10B981).copy(alpha = 0.16f)
                    isSelected -> Color(0xFFEF4444).copy(alpha = 0.14f)
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = bgColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.5.dp, borderColor, RoundedCornerShape(12.dp))
                        .clickable(enabled = !isAnswered) {
                            selectedAnswer = surahOption
                            answeredCount += 1
                            if (surahOption == targetVerse.surahNameAr) {
                                correctCount += 1
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "سورة $surahOption",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (isAnswered && isOptionCorrect) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (isAnswered) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFD97706).copy(alpha = 0.10f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFD97706).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isCorrect) {
                                "أحسنت! إجابة صحيحة — سورة ${targetVerse.surahNameAr} آية ${targetVerse.ayahNumber}"
                            } else {
                                "الصواب: سورة ${targetVerse.surahNameAr} · آية ${targetVerse.ayahNumber}"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (isCorrect) Color(0xFF047857) else Color(0xFFB91C1C)
                        )
                        Text(
                            text = "ضابط الحفظ: ${group.hintAr}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { roundSeed += 1 },
                        modifier = Modifier.weight(1.4f)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("السؤال التالي")
                    }
                    OutlinedButton(
                        onClick = { onOpenPage(targetVerse.page) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("ص ${targetVerse.page}")
                    }
                }
            }
        }
    }
}


